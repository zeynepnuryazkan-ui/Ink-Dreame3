package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CEREMONY_VENUES
import com.example.data.model.ChatMessage
import com.example.data.model.MeetupInviteMode
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.RING_OPTIONS
import com.example.data.model.RegionTransportKind
import com.example.data.model.SocialEvent
import com.example.data.model.parseMeetupInviteVenueToken
import com.example.data.model.resolvedActiveRegion
import com.example.data.model.resolvedHomeRegion
import com.example.data.model.resolvedWorldMeta
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.RoseWedding
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun SocialSheet(
    profile: PlayerProfile,
    onlinePlayers: List<PlayerPresence>,
    chatMessages: List<ChatMessage>,
    socialEvents: List<SocialEvent>,
    isCloudConnected: Boolean = false,
    lanEndpoint: String = "",
    lanPeerCount: Int = 0,
    onConnectManualPeer: (String, (Result<String>) -> Unit) -> Unit = { _, _ -> },
    initialTab: Int = 0,
    onClose: () -> Unit,
    onSendChat: (String) -> Unit,
    onSendFriendRequest: (PlayerPresence) -> Unit,
    onSendFriendRequestByCode: (String, (Result<String>) -> Unit) -> Unit = { _, cb ->
        cb(Result.failure(IllegalStateException("Çevrimiçi ekleme şu an kullanılamıyor.")))
    },
    onBuyCoffee: (PlayerPresence) -> Unit,
    onSendMarriageProposal: (target: PlayerPresence, ringName: String, venueName: String, note: String) -> Unit,
    onRespondEvent: (SocialEvent, Boolean) -> Unit,
    onMeetPlayer: (PlayerPresence) -> Unit = {},
    onVisitHome: (PlayerPresence) -> Unit = {},
    onSendMeetupInvite: (PlayerPresence, MeetupInviteMode) -> Unit = { _, _ -> }
) {
    BackHandler { onClose() }
    var tabIndex by remember { mutableIntStateOf(initialTab) }
    var draftMessage by remember { mutableStateOf("") }
    var proposeTarget by remember { mutableStateOf<PlayerPresence?>(null) }
    var selectedVenue by remember { mutableStateOf(CEREMONY_VENUES.first()) }
    var proposalNote by remember { mutableStateOf("Marmara'ya karşı ömür boyu aynı masada yazmaya var mısın?") }
    var showNetworkSetup by remember { mutableStateOf(false) }
    var manualAddress by remember { mutableStateOf("") }
    var networkFeedback by remember { mutableStateOf<String?>(null) }
    var onlyRealPlayers by remember { mutableStateOf(false) }

    val others = onlinePlayers.filter { it.userId != profile.userId }
    val realPlayerCount = others.count { !it.userId.startsWith("npc_") }
    val displayedPlayers = if (onlyRealPlayers) others.filter { !it.userId.startsWith("npc_") } else others
    val pendingIncoming = socialEvents.filter { it.toUid == profile.userId && it.status == "PENDING" }
    val friends = socialEvents.filter { it.eventType == "FRIEND_REQUEST" && it.status == "ACCEPTED" }
    val ownedRingObj = RING_OPTIONS.firstOrNull { it.name == profile.ownedRing || it.id == profile.ownedRing }

    Surface(
        color = ParchmentLight,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Moda Meydanı · Sosyal", style = MaterialTheme.typography.headlineSmall, color = InkNavy)
                    Text(
                        if (profile.spouseName.isNotBlank()) "Eşin: ${profile.spouseName} ♥ (${profile.weddingVenue})"
                        else "${others.size} çevrimiçi yazar · ${friends.size} arkadaş",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (profile.spouseName.isNotBlank()) RoseWedding else MarmaraTeal
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_social_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                }
            }

            // Multiplayer Status & Wi-Fi/Hotspot Direct Connect Bar
            Surface(
                color = ParchmentWarm,
                border = BorderStroke(1.dp, ParchmentBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isCloudConnected) Icons.Rounded.Public else Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = if (isCloudConnected || lanPeerCount > 0) ModaSage else MarmaraTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isCloudConnected) {
                                    "Küresel Bulut + Wi-Fi Aktif ($lanPeerCount yakın)"
                                } else {
                                    "Wi-Fi / Hotspot: $lanPeerCount gerçek oyuncu"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = InkNavy
                            )
                        }
                        OutlinedButton(
                            onClick = { showNetworkSetup = !showNetworkSetup },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("toggle_lan_connect_button")
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showNetworkSetup) "Gizle" else "IP Bağlan")
                        }
                    }

                    if (showNetworkSetup) {
                        if (lanEndpoint.isNotBlank()) {
                            Text(
                                text = "Senin Ağ Adresin: $lanEndpoint (Arkadaşın bunu girebilir)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MarmaraTeal
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = manualAddress,
                                onValueChange = { manualAddress = it },
                                placeholder = { Text("192.168.43.1:49210") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lan_ip_input")
                            )
                            Button(
                                onClick = {
                                    onConnectManualPeer(manualAddress) { res ->
                                        networkFeedback = res.fold(
                                            onSuccess = { it },
                                            onFailure = { it.localizedMessage ?: "Bağlanılamadı." }
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                                modifier = Modifier.testTag("lan_ip_connect_button")
                            ) {
                                Text("Bağlan")
                            }
                        }
                        Text(
                            text = "Aynı Wi-Fi veya Hotspot'ta Google olmadan otomatik eşleşir; görünmezse IP:Port gir. Farklı şehirler için girişte Google ile bağlan.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        if (networkFeedback != null) {
                            Text(
                                text = networkFeedback ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkNavy
                            )
                        }
                    }
                    if (isCloudConnected) {
                        CloudWriterInviteCard(
                            writerCode = profile.userId,
                            penName = profile.penName
                        )
                    }
                }
            }

            TabRow(selectedTabIndex = tabIndex, containerColor = SurfaceWhite, contentColor = Terracotta) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Sohbet") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Yazarlar (${others.size})") })
                Tab(
                    selected = tabIndex == 2,
                    onClick = { tabIndex = 2 },
                    text = { Text(if (pendingIncoming.isNotEmpty()) "İstekler (${pendingIncoming.size})" else "Bağlar") }
                )
            }

            when (tabIndex) {
                0 -> {
                    Column(modifier = Modifier.weight(1f)) {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (chatMessages.isEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ParchmentWarm,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "Moda Meydanı sohbeti henüz sessiz. İlk selamı sen gönder!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkMuted,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else {
                                items(chatMessages, key = { it.id }) { msg ->
                                    val isMe = msg.senderId == profile.userId
                                    val isSpecial = msg.messageKind != "CHAT"
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            isSpecial -> RoseSoft
                                            isMe -> InkNavy
                                            else -> SurfaceWhite
                                        },
                                        border = if (isMe) null else BorderStroke(1.dp, ParchmentBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = msg.senderName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = when {
                                                        isSpecial -> RoseWedding
                                                        isMe -> BrassGold
                                                        else -> Terracotta
                                                    }
                                                )
                                                if (msg.senderPlatform.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (msg.senderPlatform == "ANDROID") ModaSage.copy(alpha = 0.22f) else MarmaraTeal.copy(alpha = 0.22f)
                                                    ) {
                                                        Text(
                                                            text = when (msg.senderPlatform) {
                                                                "WEB" -> "Web/iPhone"
                                                                "IOS" -> "iOS"
                                                                "WIFI" -> "Wi-Fi"
                                                                else -> "APK"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isMe && !isSpecial) ParchmentLight else InkNavy,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isMe && !isSpecial) ParchmentLight else InkNavy
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceWhite)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = draftMessage,
                                onValueChange = { if (it.length <= 280) draftMessage = it },
                                placeholder = { Text("Meydana yaz...") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_message_input")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Terracotta
                            ) {
                                IconButton(
                                    onClick = {
                                        if (draftMessage.isNotBlank()) {
                                            onSendChat(draftMessage)
                                            draftMessage = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("send_chat_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Gönder", tint = SurfaceWhite)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "add_friend_by_code") {
                            AddFriendByCodeCard(
                                isCloudConnected = isCloudConnected,
                                onSendFriendRequestByCode = onSendFriendRequestByCode
                            )
                        }
                        item(key = "player_filter_row") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FilterChip(
                                    selected = !onlyRealPlayers,
                                    onClick = { onlyRealPlayers = false },
                                    label = { Text("Tümü (${others.size})") },
                                    modifier = Modifier.testTag("filter_all_players_chip")
                                )
                                FilterChip(
                                    selected = onlyRealPlayers,
                                    onClick = { onlyRealPlayers = true },
                                    label = { Text("Gerçek Oyuncular ($realPlayerCount)") },
                                    modifier = Modifier.testTag("filter_real_players_chip")
                                )
                            }
                        }
                        if (displayedPlayers.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        if (onlyRealPlayers) {
                                            "Şu an başka çevrimiçi gerçek oyuncu görünmüyor. Üstten Davet Paylaş'a basıp arkadaşını çağırabilir veya yazar kodunu girebilirsin."
                                        } else {
                                            "Şu an Kadıköy–Moda'da başka yazar görünmüyor. Birazdan sokaktaki yazarlar burada ve 3D dünyada belirecek."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(displayedPlayers, key = { it.userId }) { player ->
                                val activeReg = player.resolvedActiveRegion()
                                val homeReg = player.resolvedHomeRegion()
                                val worldMeta = player.resolvedWorldMeta()
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (player.spouseName.isNotBlank()) "${player.penName} ♥" else player.penName,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = InkNavy
                                                    )
                                                    if (player.platform.isNotBlank()) {
                                                        Surface(
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = if (player.platform == "ANDROID") ModaSage.copy(alpha = 0.2f) else MarmaraTeal.copy(alpha = 0.2f)
                                                        ) {
                                                            Text(
                                                                text = when (player.platform) {
                                                                    "WEB" -> "Web/iPhone"
                                                                    "IOS" -> "iOS"
                                                                    "WIFI" -> "Wi-Fi"
                                                                    else -> "APK"
                                                                },
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = InkNavy,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "Konum: ${activeReg.shortLabel} (${player.venueName})${if (player.seatedTyping) " · Yazıyor" else ""}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MarmaraTeal
                                                )
                                                Text(
                                                    text = "Evi: ${homeReg.label} · Sv.${worldMeta.homeTier}${if (worldMeta.furnitureSummary.isNotBlank()) " · ${worldMeta.furnitureSummary}" else ""}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkMuted
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onMeetPlayer(player) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f).testTag("meet_player_${player.userId}")
                                            ) {
                                                Icon(
                                                    imageVector = when (activeReg.transportKind) {
                                                        RegionTransportKind.EXPRESS_TRAIN -> Icons.Rounded.Train
                                                        RegionTransportKind.FERRY -> Icons.Rounded.DirectionsBoat
                                                        RegionTransportKind.HOME_MODA -> Icons.Rounded.LocationOn
                                                    },
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Yanına Git (${activeReg.shortLabel})")
                                            }
                                            Button(
                                                onClick = { onVisitHome(player) },
                                                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavy),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f).testTag("visit_home_${player.userId}")
                                            ) {
                                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Evini Ziyaret Et")
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onSendMeetupInvite(player, MeetupInviteMode.AT_MY_LOCATION) },
                                                modifier = Modifier.weight(1f).testTag("invite_here_${player.userId}")
                                            ) {
                                                Text("Buraya Çağır")
                                            }
                                            OutlinedButton(
                                                onClick = { onSendMeetupInvite(player, MeetupInviteMode.AT_MY_HOME) },
                                                modifier = Modifier.weight(1f).testTag("invite_home_${player.userId}")
                                            ) {
                                                Text("Evime Davet Et")
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onSendFriendRequest(player) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Arkadaş Ekle")
                                            }
                                            OutlinedButton(
                                                onClick = { onBuyCoffee(player) },
                                                enabled = profile.money >= 90L,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.Coffee, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Kahve (90₺)")
                                            }
                                        }
                                        Button(
                                            onClick = { proposeTarget = player },
                                            enabled = profile.spouseName.isBlank() && player.spouseName.isBlank(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = RoseWedding),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (ownedRingObj != null) "Evlilik Teklif Et (${ownedRingObj.name})" else "Önce Lale Kuyumculuk'tan Yüzük Al")
                                        }
                                    }
                                }
                            }
                        }

                        proposeTarget?.let { target ->
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = RoseSoft,
                                    border = BorderStroke(1.5.dp, RoseWedding),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${target.penName} için Evlilik Teklifi", style = MaterialTheme.typography.titleLarge, color = InkNavy)
                                        Text(
                                            "Yüzük: ${ownedRingObj?.name ?: "Gümüş Dalga Alyans"} · Tören Mekânı:",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoseWedding
                                        )
                                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            CEREMONY_VENUES.forEach { venue ->
                                                FilterChip(
                                                    selected = selectedVenue == venue,
                                                    onClick = { selectedVenue = venue },
                                                    label = { Text(venue) }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = proposalNote,
                                            onValueChange = { if (it.length <= 200) proposalNote = it },
                                            label = { Text("Teklif Notu") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { proposeTarget = null }, modifier = Modifier.weight(1f)) { Text("Vazgeç") }
                                            Button(
                                                onClick = {
                                                    onSendMarriageProposal(
                                                        target,
                                                        ownedRingObj?.name ?: "Gümüş Dalga Alyans",
                                                        selectedVenue,
                                                        proposalNote
                                                    )
                                                    proposeTarget = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = RoseWedding),
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Teklifi Gönder") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (socialEvents.isEmpty()) {
                            item {
                                Text(
                                    "Henüz arkadaşlık isteği, kahve ikramı veya evlilik teklifi yok.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            items(socialEvents, key = { it.id }) { ev ->
                                val isIncomingPending = ev.toUid == profile.userId && ev.status == "PENDING"
                                val typeLabel = when (ev.eventType) {
                                    "MARRIAGE_PROPOSAL" -> "Evlilik Teklifi ♥"
                                    "COFFEE_GIFT" -> "Kahve İkramı"
                                    "MEETUP_INVITE" -> "Buluşma & Ev Daveti 🚆⛴️"
                                    else -> "Arkadaşlık İsteği"
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (ev.eventType == "MARRIAGE_PROPOSAL") RoseSoft else SurfaceWhite,
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("$typeLabel · ${ev.fromName} → ${ev.toName}", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                        if (ev.eventType == "MEETUP_INVITE" && ev.venueName.isNotBlank()) {
                                            val (region, mode) = parseMeetupInviteVenueToken(ev.venueName)
                                            Text("Hedef: ${region.label} (${mode.label})", style = MaterialTheme.typography.labelMedium, color = MarmaraTeal)
                                        }
                                        if (ev.ringName.isNotBlank()) {
                                            Text("Yüzük: ${ev.ringName} · Mekân: ${ev.venueName}", style = MaterialTheme.typography.labelMedium, color = RoseWedding)
                                        }
                                        if (ev.note.isNotBlank()) {
                                            Text(ev.note, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                                        }
                                        if (isIncomingPending) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedButton(onClick = { onRespondEvent(ev, false) }, modifier = Modifier.weight(1f)) {
                                                    Text("Reddet")
                                                }
                                                Button(
                                                    onClick = { onRespondEvent(ev, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (ev.eventType == "MEETUP_INVITE") "Kabul Et & Git" else "Kabul Et")
                                                }
                                            }
                                        } else {
                                            Text(
                                                when (ev.status) {
                                                    "ACCEPTED" -> "Kabul edildi ✓"
                                                    "DECLINED" -> "Reddedildi"
                                                    else -> "Yanıt bekleniyor..."
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (ev.status == "ACCEPTED") ModaSage else InkMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
