package com.example.data.remote

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.model.PlayerPresence
import com.example.data.model.ShowcaseBook
import com.example.data.model.SocialEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap

data class LanBookSale(
    val saleId: String,
    val bookId: String,
    val bookTitle: String,
    val authorUserId: String,
    val buyerUserId: String,
    val buyerName: String,
    val royaltyAmount: Long,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Zero-Google local-network (Wi-Fi / Mobile Hotspot) multiplayer transport using
 * Android NSD (mDNS) discovery + lightweight TCP JSON packets, with manual IP:Port
 * fallback for restrictive mobile hotspots.
 */
class LanMultiplayerManager(
    context: Context,
    private val localUserId: String
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val nsdManager: NsdManager? =
        runCatching { appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager }.getOrNull()
    private val wifiManager: WifiManager? =
        runCatching { appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager }.getOrNull()

    private var multicastLock: WifiManager.MulticastLock? = null
    private var serverSocket: ServerSocket? = null
    private var localPort: Int = 0
    private var started = false

    private val knownPeers = ConcurrentHashMap<String, InetSocketAddress>()
    private val peerMap = ConcurrentHashMap<String, PlayerPresence>()
    private val chatMap = ConcurrentHashMap<String, ChatMessage>()
    private val eventMap = ConcurrentHashMap<String, SocialEvent>()
    private val showcaseBookMap = ConcurrentHashMap<String, ShowcaseBook>()
    private val bookSaleMap = ConcurrentHashMap<String, LanBookSale>()

    private val _localEndpoint = MutableStateFlow("")
    val localEndpoint: StateFlow<String> = _localEndpoint.asStateFlow()

    private val _peerPresences = MutableStateFlow<List<PlayerPresence>>(emptyList())
    val peerPresences: StateFlow<List<PlayerPresence>> = _peerPresences.asStateFlow()

    private val _peerChatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val peerChatMessages: StateFlow<List<ChatMessage>> = _peerChatMessages.asStateFlow()

    private val _peerSocialEvents = MutableStateFlow<List<SocialEvent>>(emptyList())
    val peerSocialEvents: StateFlow<List<SocialEvent>> = _peerSocialEvents.asStateFlow()

    private val _peerShowcaseBooks = MutableStateFlow<List<ShowcaseBook>>(emptyList())
    val peerShowcaseBooks: StateFlow<List<ShowcaseBook>> = _peerShowcaseBooks.asStateFlow()

    private val _peerBookSales = MutableStateFlow<List<LanBookSale>>(emptyList())
    val peerBookSales: StateFlow<List<LanBookSale>> = _peerBookSales.asStateFlow()

    private val _connectedPeerCount = MutableStateFlow(0)
    val connectedPeerCount: StateFlow<Int> = _connectedPeerCount.asStateFlow()

    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var registeredServiceName: String = ""

    fun start() {
        if (started) return
        started = true
        scope.launch {
            acquireMulticastLock()
            startTcpServer()
            refreshEndpointString()
            if (localPort > 0) {
                registerNsdService(localPort)
                startNsdDiscovery()
            }
            // Periodic cleanup of stale offline peers & endpoint refresh
            while (isActive) {
                delay(3500L)
                pruneStalePeers()
                refreshEndpointString()
            }
        }
    }

    fun stop() {
        if (!started) return
        started = false
        runCatching {
            discoveryListener?.let { nsdManager?.stopServiceDiscovery(it) }
        }
        runCatching {
            registrationListener?.let { nsdManager?.unregisterService(it) }
        }
        runCatching { serverSocket?.close() }
        serverSocket = null
        releaseMulticastLock()
        scope.cancel()
    }

    suspend fun connectManualPeer(rawAddress: String): Result<String> {
        val cleaned = rawAddress.trim()
        if (cleaned.isBlank()) {
            return Result.failure(IllegalArgumentException("Geçerli bir IP:Port adresi gir (örn: 192.168.43.1:49210)."))
        }
        val parts = cleaned.split(":")
        if (parts.size != 2) {
            return Result.failure(IllegalArgumentException("Adres 'IP:Port' biçiminde olmalı (örn: 192.168.1.25:49210)."))
        }
        val host = parts[0].trim()
        val port = parts[1].trim().toIntOrNull()
        if (host.isBlank() || port == null || port !in 1024..65535) {
            return Result.failure(IllegalArgumentException("Port 1024 ile 65535 arasında geçerli bir sayı olmalı."))
        }
        return try {
            val addr = InetSocketAddress(host, port)
            val helloJson = JSONObject().apply {
                put("type", "HELLO")
                put("userId", localUserId)
                put("listenPort", localPort)
            }.toString()
            sendTcpPayload(addr, helloJson)
            knownPeers["manual_${host}_$port"] = addr
            Result.success("$host:$port ağına bağlanıldı!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Ağa ulaşılamadı (${e.localizedMessage ?: "Zaman aşımı"}). Aynı Wi-Fi veya Hotspot'ta olduğunuzdan emin olun."))
        }
    }

    fun broadcastPresence(presence: PlayerPresence) {
        if (!started || knownPeers.isEmpty()) return
        val json = JSONObject().apply {
            put("type", "PRESENCE")
            put("userId", localUserId)
            put("listenPort", localPort)
            put("penName", presence.penName.take(60))
            put("posX", presence.posX)
            put("posZ", presence.posZ)
            put("facing", presence.facing)
            put("venueName", presence.venueName.take(60))
            put("seatedTyping", presence.seatedTyping)
            put("skinTone", presence.skinTone.take(12))
            put("hairStyle", presence.hairStyle.take(30))
            put("hairColor", presence.hairColor.take(12))
            put("outfitStyle", presence.outfitStyle.take(30))
            put("outfitColor", presence.outfitColor.take(12))
            put("glassesOn", presence.glassesOn)
            put("spouseName", presence.spouseName.take(60))
            put("genderFrame", presence.genderFrame.take(24))
            put("facialHair", presence.facialHair.take(24))
            put("appearanceJson", presence.appearanceJson.take(2500))
            put("activeRegionId", presence.activeRegionId.take(32))
            put("homeRegionId", presence.homeRegionId.take(32))
            put("homeTier", presence.homeTier.coerceIn(1, 5))
            put("homeFloorStyle", presence.homeFloorStyle.take(32))
            put("homeWallStyle", presence.homeWallStyle.take(32))
            put("homeFurnitureSummary", presence.homeFurnitureSummary.take(120))
        }.toString()
        broadcastRaw(json)
    }

    fun broadcastChat(msg: ChatMessage) {
        if (!started || knownPeers.isEmpty()) return
        val json = JSONObject().apply {
            put("type", "CHAT")
            put("id", msg.id)
            put("senderId", localUserId)
            put("senderName", msg.senderName.take(60))
            put("text", msg.text.take(280))
            put("messageKind", msg.messageKind)
            put("createdAtMs", msg.createdAtMs)
        }.toString()
        broadcastRaw(json)
    }

    fun broadcastSocialEvent(event: SocialEvent) {
        if (!started || knownPeers.isEmpty()) return
        val json = JSONObject().apply {
            put("type", "SOCIAL_EVENT")
            put("id", event.id)
            put("fromUid", event.fromUid)
            put("fromName", event.fromName.take(60))
            put("toUid", event.toUid)
            put("toName", event.toName.take(60))
            put("eventType", event.eventType)
            put("status", event.status)
            put("ringName", event.ringName.take(60))
            put("venueName", event.venueName.take(60))
            put("note", event.note.take(200))
            put("createdAtMs", event.createdAtMs)
            put("updatedAtMs", event.updatedAtMs)
        }.toString()
        broadcastRaw(json)
    }

    fun broadcastShowcaseBook(book: ShowcaseBook) {
        if (!started || knownPeers.isEmpty()) return
        val json = JSONObject().apply {
            put("type", "SHOWCASE_BOOK")
            put("userId", localUserId)
            put("listenPort", localPort)
            put("id", book.id.take(120))
            put("authorUserId", book.userId.take(128))
            put("title", book.title.take(120))
            put("authorName", book.authorName.take(60))
            put("publisherName", book.publisherName.take(80))
            put("genre", book.genre.take(40))
            put("synopsis", book.synopsis.take(500))
            put("isbn", book.isbn.take(40))
            put("quality", book.quality.coerceIn(0, 100))
            put("unitPrice", book.unitPrice.coerceIn(0, 10_000))
            put("copiesSold", book.copiesSold.coerceAtLeast(0))
            put("listedActive", book.listedActive)
            put("coverHex", book.coverHex.take(12))
            put("createdAtMs", book.createdAtMs)
            put("updatedAtMs", book.updatedAtMs)
        }.toString()
        broadcastRaw(json)
    }

    fun broadcastBookSale(sale: LanBookSale) {
        if (!started || knownPeers.isEmpty()) return
        val json = JSONObject().apply {
            put("type", "BOOK_SALE")
            put("userId", localUserId)
            put("listenPort", localPort)
            put("saleId", sale.saleId.take(120))
            put("bookId", sale.bookId.take(120))
            put("bookTitle", sale.bookTitle.take(120))
            put("authorUserId", sale.authorUserId.take(128))
            put("buyerUserId", sale.buyerUserId.take(128))
            put("buyerName", sale.buyerName.take(60))
            put("royaltyAmount", sale.royaltyAmount.coerceAtLeast(0L))
            put("timestampMs", sale.timestampMs)
        }.toString()
        broadcastRaw(json)
    }

    private fun broadcastRaw(payload: String) {
        val targets = knownPeers.entries.toList()
        if (targets.isEmpty()) return
        scope.launch {
            for ((key, addr) in targets) {
                runCatching {
                    sendTcpPayload(addr, payload)
                }.onFailure {
                    Log.d(TAG, "LAN peer send failed for $key: ${it.message}")
                }
            }
        }
    }

    private fun sendTcpPayload(addr: InetSocketAddress, line: String) {
        Socket().use { socket ->
            socket.connect(addr, 1500)
            socket.soTimeout = 1500
            val writer = PrintWriter(socket.getOutputStream(), true)
            writer.println(line)
            writer.flush()
        }
    }

    private fun startTcpServer() {
        runCatching {
            val ss = ServerSocket(0)
            serverSocket = ss
            localPort = ss.localPort
            scope.launch {
                while (isActive && !ss.isClosed) {
                    try {
                        val client = ss.accept()
                        scope.launch {
                            handleClient(client)
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        if (ss.isClosed) break
                    }
                }
            }
        }.onFailure {
            Log.w(TAG, "Could not start LAN TCP server: ${it.message}")
        }
    }

    private fun handleClient(client: Socket) {
        client.use { sock ->
            sock.soTimeout = 2000
            val remoteIp = sock.inetAddress?.hostAddress
            val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
            val line = reader.readLine() ?: return
            val json = runCatching { JSONObject(line) }.getOrNull() ?: return
            val type = json.optString("type", "")
            val remoteUserId = json.optString("userId", json.optString("senderId", ""))
            if (remoteUserId == localUserId) return

            val remotePort = json.optInt("listenPort", 0)
            if (!remoteIp.isNullOrBlank() && remotePort in 1024..65535 && remoteUserId.isNotBlank()) {
                val peerKey = "peer_$remoteUserId"
                val prev = knownPeers[peerKey]
                if (prev == null || prev.hostString != remoteIp || prev.port != remotePort) {
                    knownPeers[peerKey] = InetSocketAddress(remoteIp, remotePort)
                }
            }

            when (type) {
                "HELLO" -> {
                    // Handshake acknowledged; knownPeers updated above
                }
                "PRESENCE" -> {
                    if (remoteUserId.isBlank()) return
                    val now = System.currentTimeMillis()
                    val presence = PlayerPresence(
                        id = remoteUserId,
                        userId = remoteUserId,
                        penName = json.optString("penName", "Misafir Yazar").take(60),
                        onlineActive = true,
                        posX = json.optDouble("posX", 0.0).coerceIn(-200.0, 200.0),
                        posZ = json.optDouble("posZ", 0.0).coerceIn(-200.0, 200.0),
                        facing = json.optDouble("facing", 0.0).coerceIn(-200.0, 200.0),
                        venueName = json.optString("venueName", "Moda").take(60),
                        seatedTyping = json.optBoolean("seatedTyping", false),
                        skinTone = json.optString("skinTone", "#E4B896").take(12),
                        hairStyle = json.optString("hairStyle", "WAVY").take(30),
                        hairColor = json.optString("hairColor", "#2C1E1A").take(12),
                        outfitStyle = json.optString("outfitStyle", "TRENCH").take(30),
                        outfitColor = json.optString("outfitColor", "#2F6E7E").take(12),
                        glassesOn = json.optBoolean("glassesOn", false),
                        spouseName = json.optString("spouseName", "").take(60),
                        platform = PLATFORM_WIFI,
                        genderFrame = json.optString("genderFrame", "FEMININE").take(24),
                        facialHair = json.optString("facialHair", "NONE").take(24),
                        appearanceJson = json.optString("appearanceJson", "").take(2500),
                        activeRegionId = json.optString("activeRegionId", "MODA").take(32).ifBlank { "MODA" },
                        homeRegionId = json.optString("homeRegionId", "MODA").take(32).ifBlank { "MODA" },
                        homeTier = json.optInt("homeTier", 1).coerceIn(1, 5),
                        homeFloorStyle = json.optString("homeFloorStyle", "OAK_PARQUET").take(32).ifBlank { "OAK_PARQUET" },
                        homeWallStyle = json.optString("homeWallStyle", "WARM_PLASTER").take(32).ifBlank { "WARM_PLASTER" },
                        homeFurnitureSummary = json.optString("homeFurnitureSummary", "").take(120),
                        updatedAtMs = now
                    )
                    peerMap[remoteUserId] = presence
                    emitPresences()
                }
                "CHAT" -> {
                    val id = json.optString("id", "").ifBlank { "lan_${System.currentTimeMillis()}" }
                    val text = json.optString("text", "").trim().take(280)
                    if (text.isBlank()) return
                    val msg = ChatMessage(
                        id = id,
                        channelId = "moda_square",
                        senderId = json.optString("senderId", remoteUserId),
                        senderName = json.optString("senderName", "Yazar").take(60),
                        text = text,
                        messageKind = if (json.optString("messageKind") == "EVENT") "EVENT" else "CHAT",
                        senderPlatform = PLATFORM_WIFI,
                        createdAtMs = json.optLong("createdAtMs", System.currentTimeMillis())
                    )
                    chatMap[id] = msg
                    _peerChatMessages.value = chatMap.values.sortedBy { it.createdAtMs }.takeLast(60)
                }
                "SOCIAL_EVENT" -> {
                    val toUid = json.optString("toUid", "")
                    val fromUid = json.optString("fromUid", "")
                    if (toUid != localUserId && fromUid != localUserId) return
                    val evId = json.optString("id", "")
                    if (evId.isBlank()) return
                    val ev = SocialEvent(
                        id = evId,
                        fromUid = fromUid,
                        fromName = json.optString("fromName", "Yazar").take(60),
                        toUid = toUid,
                        toName = json.optString("toName", "Yazar").take(60),
                        eventType = json.optString("eventType", "FRIEND_REQUEST"),
                        status = json.optString("status", "PENDING"),
                        ringName = json.optString("ringName", "").take(60),
                        venueName = json.optString("venueName", "").take(60),
                        note = json.optString("note", "").take(200),
                        createdAtMs = json.optLong("createdAtMs", System.currentTimeMillis()),
                        updatedAtMs = json.optLong("updatedAtMs", System.currentTimeMillis())
                    )
                    eventMap[evId] = ev
                    _peerSocialEvents.value = eventMap.values.sortedByDescending { it.updatedAtMs }
                }
                "SHOWCASE_BOOK" -> {
                    val bookId = json.optString("id", "").take(120)
                    val authorUid = json.optString("authorUserId", remoteUserId).take(128)
                    val title = json.optString("title", "").trim().take(120)
                    if (bookId.isBlank() || authorUid.isBlank() || title.isBlank()) return
                    val book = ShowcaseBook(
                        id = bookId,
                        userId = authorUid,
                        title = title,
                        authorName = json.optString("authorName", "Yazar").take(60),
                        publisherName = json.optString("publisherName", "Bağımsız Basım").take(80),
                        genre = json.optString("genre", "Roman").take(40),
                        synopsis = json.optString("synopsis", "").take(500),
                        isbn = json.optString("isbn", "").take(40),
                        quality = json.optInt("quality", 60).coerceIn(0, 100),
                        unitPrice = json.optInt("unitPrice", 210).coerceIn(0, 10_000),
                        copiesSold = json.optInt("copiesSold", 0).coerceAtLeast(0),
                        listedActive = json.optBoolean("listedActive", true),
                        coverHex = json.optString("coverHex", "#A84A35").take(12),
                        authorPlatform = PLATFORM_WIFI,
                        createdAtMs = json.optLong("createdAtMs", System.currentTimeMillis()),
                        updatedAtMs = json.optLong("updatedAtMs", System.currentTimeMillis())
                    )
                    showcaseBookMap[bookId] = book
                    _peerShowcaseBooks.value = showcaseBookMap.values.sortedByDescending { it.copiesSold }
                }
                "BOOK_SALE" -> {
                    val saleId = json.optString("saleId", "").take(120)
                    val bookId = json.optString("bookId", "").take(120)
                    val authorUid = json.optString("authorUserId", "").take(128)
                    if (saleId.isBlank() || bookId.isBlank() || authorUid.isBlank()) return
                    val sale = LanBookSale(
                        saleId = saleId,
                        bookId = bookId,
                        bookTitle = json.optString("bookTitle", "Kitap").take(120),
                        authorUserId = authorUid,
                        buyerUserId = json.optString("buyerUserId", remoteUserId).take(128),
                        buyerName = json.optString("buyerName", "Bir Okur").take(60),
                        royaltyAmount = json.optLong("royaltyAmount", 0L).coerceIn(0L, 10_000L),
                        timestampMs = json.optLong("timestampMs", System.currentTimeMillis())
                    )
                    bookSaleMap[saleId] = sale
                    _peerBookSales.value = bookSaleMap.values.sortedByDescending { it.timestampMs }.take(80)
                }
            }
        }
    }

    private fun pruneStalePeers() {
        val cutoff = System.currentTimeMillis() - 14_000L
        var removed = false
        val iter = peerMap.entries.iterator()
        while (iter.hasNext()) {
            val entry = iter.next()
            if (entry.value.updatedAtMs < cutoff) {
                iter.remove()
                removed = true
            }
        }
        if (removed) emitPresences()
    }

    private fun emitPresences() {
        val list = peerMap.values.toList()
        _peerPresences.value = list
        _connectedPeerCount.value = list.size
    }

    private fun registerNsdService(port: Int) {
        val mgr = nsdManager ?: return
        val shortTag = localUserId.replace(Regex("[^a-zA-Z0-9]"), "").take(10).ifBlank { "sim" }
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = "InkDreams_$shortTag"
            serviceType = SERVICE_TYPE
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                registeredServiceName = info.serviceName
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, errorCode: Int) {
                Log.d(TAG, "NSD registration failed: $errorCode")
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) {}
            override fun onUnregistrationFailed(info: NsdServiceInfo, errorCode: Int) {}
        }
        registrationListener = listener
        runCatching {
            mgr.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun startNsdDiscovery() {
        val mgr = nsdManager ?: return
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) {
                if (!service.serviceType.contains("inkdreams")) return
                if (service.serviceName == registeredServiceName) return
                resolveServiceCompat(mgr, service)
            }
            override fun onServiceLost(service: NsdServiceInfo) {
                knownPeers.remove("nsd_${service.serviceName}")
            }
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                runCatching { mgr.stopServiceDiscovery(this) }
            }
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                runCatching { mgr.stopServiceDiscovery(this) }
            }
        }
        discoveryListener = listener
        runCatching {
            mgr.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveServiceCompat(mgr: NsdManager, service: NsdServiceInfo) {
        runCatching {
            mgr.resolveService(service, object : NsdManager.ResolveListener {
                override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                    val host: InetAddress? = serviceInfo.host
                    val port = serviceInfo.port
                    if (host != null && port in 1024..65535 && port != localPort) {
                        val ip = host.hostAddress ?: return
                        val addr = InetSocketAddress(ip, port)
                        knownPeers["nsd_${serviceInfo.serviceName}"] = addr
                        scope.launch {
                            runCatching {
                                val hello = JSONObject().apply {
                                    put("type", "HELLO")
                                    put("userId", localUserId)
                                    put("listenPort", localPort)
                                }.toString()
                                sendTcpPayload(addr, hello)
                            }
                        }
                    }
                }
            })
        }
    }

    private fun refreshEndpointString() {
        if (localPort <= 0) return
        val ip = findLocalIpv4()
        _localEndpoint.value = if (ip != null) "$ip:$localPort" else ""
    }

    private fun findLocalIpv4(): String? {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching null
            var candidate: String? = null
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                for (addr in iface.inetAddresses) {
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        val ip = addr.hostAddress ?: continue
                        if (!ip.startsWith("127.") && !ip.startsWith("169.254.")) {
                            if (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172.")) {
                                return@runCatching ip
                            }
                            candidate = ip
                        }
                    }
                }
            }
            candidate
        }.getOrNull()
    }

    private fun acquireMulticastLock() {
        runCatching {
            val lock = wifiManager?.createMulticastLock("inkdreams_nsd_lock")
            lock?.setReferenceCounted(false)
            lock?.acquire()
            multicastLock = lock
        }
    }

    private fun releaseMulticastLock() {
        runCatching {
            if (multicastLock?.isHeld == true) multicastLock?.release()
        }
        multicastLock = null
    }

    companion object {
        private const val TAG = "LanMultiplayer"
        private const val SERVICE_TYPE = "_inkdreams._tcp."
        const val PLATFORM_WIFI = "WIFI"
    }
}
