package com.example.data.model

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

enum class FerrySpotCategory(val label: String, val badgeHex: String) {
    CAFE("Kafe", "#B96A42"),
    BAKERY("Tatlı & Fırın", "#D4882A"),
    GALLERY("Sanat Galerisi", "#7C3E4F"),
    BOOKSTORE("Sahaf & Kitapçı", "#2F6E7E"),
    MUSIC_SHOP("Plak & Hediye", "#4B3759"),
    STEPS("Tarihi Geçit", "#C99A4E"),
    LANDMARK("Seyir Noktası", "#1B2A38"),
    PUBLISHER("Yayınevi", "#3B7E34")
}

data class FerryDistrictSpot(
    val id: String,
    val route: FerryRoute,
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val description: String,
    val category: FerrySpotCategory,
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val doorX: Float,
    val doorZ: Float,
    val roofHex: String,
    val wallHex: String,
    val awningHex: String? = null,
    val isWalkable: Boolean = false,
    val primaryActionLabel: String = "İçeri Gir",
    val secondaryActionLabel: String? = null,
    val primaryCost: Long = 0L,
    val secondaryCost: Long = 0L,
    val discoveryInspiration: Int = 10,
    val discoveryReputation: Int = 4
)

data class FerryDistrictWalkBounds(
    val minX: Float,
    val maxX: Float,
    val minZ: Float,
    val maxZ: Float
)

data class FerryResidentSnapshot(
    val id: String,
    val name: String,
    val x: Float,
    val z: Float,
    val facing: Float,
    val isMoving: Boolean,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String
)

private data class ResidentSpec(
    val id: String,
    val name: String,
    val route: FerryRoute,
    val waypoints: List<Pair<Float, Float>>,
    val speed: Float,
    val phaseOffset: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String
)

val FERRY_DISTRICT_SPOTS: List<FerryDistrictSpot> = listOf(
    // --- KARAKÖY & GALATA (Expanded 2-street walkable district: x in -28.0..-0.2, z in 58.5..83.8) ---
    FerryDistrictSpot(
        id = "karakoy_cafe",
        route = FerryRoute.KARAKOY,
        title = "Karaköy Art Café",
        shortLabel = "Art Café",
        subtitle = "3. nesil kahve, eskiz & yazı masası",
        description = "Liman manzaralı yüksek tavanlı kafe. Sıcak kahve eşliğinde sakin bir köşede yazabilir ya da sohbet edebilirsin.",
        category = FerrySpotCategory.CAFE,
        x = -20.2f, z = 66.0f, width = 4.4f, depth = 4.0f, height = 3.5f,
        doorX = -20.2f, doorZ = 62.7f,
        roofHex = "#8E4B35", wallHex = "#ECE2D0", awningHex = "#C24A38",
        primaryActionLabel = "Masada Yaz (+İlham)",
        secondaryActionLabel = "Kahve & Kruvasan",
        primaryCost = 0L, secondaryCost = 45L,
        discoveryInspiration = 12, discoveryReputation = 4
    ),
    FerryDistrictSpot(
        id = "karakoy_publisher",
        route = FerryRoute.KARAKOY,
        title = "Bosphorus Kitap",
        shortLabel = "Bosphorus",
        subtitle = "Tarihi Kurgu & Anı Yayınevi",
        description = "Tarık Aksoy yönetiminde Karaköy'ün köklü yayınevi. Taslağını doğrudan editörle görüşebilirsin.",
        category = FerrySpotCategory.PUBLISHER,
        x = -7.8f, z = 66.0f, width = 4.6f, depth = 4.2f, height = 4.4f,
        doorX = -7.8f, doorZ = 62.6f,
        roofHex = "#244354", wallHex = "#DFD6C5", awningHex = "#C99A4E",
        primaryActionLabel = "Editörle Görüş",
        discoveryInspiration = 10, discoveryReputation = 6
    ),
    FerryDistrictSpot(
        id = "karakoy_kamondo",
        route = FerryRoute.KARAKOY,
        title = "Kamondo Merdivenleri",
        shortLabel = "Kamondo",
        subtitle = "Kıvrımlı tarihi geçit · Üst sokağa yürü",
        description = "İçinden doğrudan yürüyerek rıhtımdan Galata üst sokağına çıkabilir, fotoğraf ve notlar alabilirsin.",
        category = FerrySpotCategory.STEPS,
        x = -14.0f, z = 71.2f, width = 3.8f, depth = 3.8f, height = 0.7f,
        doorX = -14.0f, doorZ = 69.2f,
        roofHex = "#D4C9B6", wallHex = "#BFB29E",
        isWalkable = true,
        primaryActionLabel = "Hatıra & Fotoğraf Çek",
        discoveryInspiration = 14, discoveryReputation = 6
    ),
    FerryDistrictSpot(
        id = "karakoy_baklava",
        route = FerryRoute.KARAKOY,
        title = "Karaköy Baklava & Çay Evi",
        shortLabel = "Baklavacı",
        subtitle = "Fıstıklı baklava, demli çay & paket hediye",
        description = "Rıhtım arkasındaki klasik tatlıcı. Hızlıca enerji ve açlığını doldurabilir, sevdiklerine kutu alabilirsin.",
        category = FerrySpotCategory.BAKERY,
        x = -25.2f, z = 77.5f, width = 4.0f, depth = 4.0f, height = 3.6f,
        doorX = -25.2f, doorZ = 74.2f,
        roofHex = "#3E6B5C", wallHex = "#F3EADF", awningHex = "#D4882A",
        primaryActionLabel = "Baklava & Çay",
        secondaryActionLabel = "Hediye Kutusu Al",
        primaryCost = 55L, secondaryCost = 140L,
        discoveryInspiration = 8, discoveryReputation = 3
    ),
    FerryDistrictSpot(
        id = "karakoy_gallery",
        route = FerryRoute.KARAKOY,
        title = "Karaköy Modern Galeri",
        shortLabel = "Galeri",
        subtitle = "Çağdaş sanat sergisi & özgün baskılar",
        description = "Liman deposundan dönüştürülmüş galeri. Sergiyi gezerek ilham toplayabilir veya evin için tablo alabilirsin.",
        category = FerrySpotCategory.GALLERY,
        x = -19.4f, z = 77.5f, width = 4.2f, depth = 4.0f, height = 4.0f,
        doorX = -19.4f, doorZ = 74.2f,
        roofHex = "#7C3E4F", wallHex = "#F2EFEA", awningHex = "#1B2A38",
        primaryActionLabel = "Sergiyi Gez (+İlham)",
        secondaryActionLabel = "Sanat Baskısı Al",
        primaryCost = 0L, secondaryCost = 340L,
        discoveryInspiration = 18, discoveryReputation = 8
    ),
    FerryDistrictSpot(
        id = "karakoy_galata",
        route = FerryRoute.KARAKOY,
        title = "Galata Kulesi Terası",
        shortLabel = "Galata",
        subtitle = "Panoramik Haliç & Boğaz seyir noktası",
        description = "Karaköy arka meydanının tacı! Terastan İstanbul'u seyredip ilham ve itibar kazanabilirsin.",
        category = FerrySpotCategory.LANDMARK,
        x = -14.0f, z = 80.6f, width = 4.0f, depth = 4.0f, height = 7.4f,
        doorX = -14.0f, doorZ = 77.3f,
        roofHex = "#344654", wallHex = "#C9BEA9",
        primaryActionLabel = "Teras Manzarası",
        secondaryActionLabel = "Gün Batımı Notu",
        primaryCost = 40L, secondaryCost = 0L,
        discoveryInspiration = 22, discoveryReputation = 12
    ),
    FerryDistrictSpot(
        id = "karakoy_bookstore",
        route = FerryRoute.KARAKOY,
        title = "Kamondo Sahaf & Kitapçı",
        shortLabel = "Sahaf",
        subtitle = "Oyuncu kitapları & nadir İstanbul baskıları",
        description = "Diğer oyuncuların yayınladığı kitapları ve klasik seçkiyi raflarda inceleyip satın alabilirsin.",
        category = FerrySpotCategory.BOOKSTORE,
        x = -8.6f, z = 77.5f, width = 4.2f, depth = 4.0f, height = 3.8f,
        doorX = -8.6f, doorZ = 74.2f,
        roofHex = "#2F6E7E", wallHex = "#EDE4D4", awningHex = "#2F6E7E",
        primaryActionLabel = "Rafları Aç (Ortak Vitrin)",
        discoveryInspiration = 14, discoveryReputation = 6
    ),
    FerryDistrictSpot(
        id = "karakoy_records",
        route = FerryRoute.KARAKOY,
        title = "Tersane Plak & Hediye",
        shortLabel = "Plakçı",
        subtitle = "Eski 45'likler, defter & tasarım hediyeler",
        description = "Loş ışıklı arka sokak plakçısı. Plak dinleyip eğlenceni artırabilir ya da hediyelik defter alabilirsin.",
        category = FerrySpotCategory.MUSIC_SHOP,
        x = -2.8f, z = 77.5f, width = 4.0f, depth = 4.0f, height = 3.5f,
        doorX = -2.8f, doorZ = 74.2f,
        roofHex = "#4B3759", wallHex = "#E5DDD2", awningHex = "#7C3E4F",
        primaryActionLabel = "Plak Dinle (+Eğlence)",
        secondaryActionLabel = "Deri Defter Al",
        primaryCost = 0L, secondaryCost = 180L,
        discoveryInspiration = 12, discoveryReputation = 5
    ),

    // --- BEŞİKTAŞ (x in 9.5..26.5, z in 58.5..72.5) ---
    FerryDistrictSpot(
        id = "besiktas_cafe",
        route = FerryRoute.BESIKTAS,
        title = "Çınaraltı Sahil Kafesi",
        shortLabel = "Çınaraltı",
        subtitle = "Boğaz rüzgârında kahve & yazı",
        description = "İskele yanındaki tarihi çınarların altında keyifle yazı yazıp kahve içebilirsin.",
        category = FerrySpotCategory.CAFE,
        x = 12.8f, z = 66.2f, width = 4.6f, depth = 4.2f, height = 3.4f,
        doorX = 12.8f, doorZ = 62.6f,
        roofHex = "#2E6D82", wallHex = "#F0E8D8", awningHex = "#2E6D82",
        primaryActionLabel = "Masada Yaz (+İlham)",
        secondaryActionLabel = "Çay & Tost",
        primaryCost = 0L, secondaryCost = 45L
    ),
    FerryDistrictSpot(
        id = "besiktas_clock",
        route = FerryRoute.BESIKTAS,
        title = "Dolmabahçe Saat Kulesi",
        shortLabel = "Saat Kulesi",
        subtitle = "Meydan seyir noktası & fotoğraf",
        description = "Beşiktaş sahilinin görkemli saat kulesi çevresinde yürüyüş ve ilham molası.",
        category = FerrySpotCategory.LANDMARK,
        x = 18.0f, z = 68.8f, width = 2.8f, depth = 2.8f, height = 7.6f,
        doorX = 18.0f, doorZ = 65.8f,
        roofHex = "#C99A4E", wallHex = "#F5F2EB",
        primaryActionLabel = "Meydanı Seyret",
        discoveryInspiration = 16, discoveryReputation = 8
    ),
    FerryDistrictSpot(
        id = "besiktas_publisher",
        route = FerryRoute.BESIKTAS,
        title = "Marmara Prestige",
        shortLabel = "Marmara Pr.",
        subtitle = "Çok Satan & Çeviri Yayınevi",
        description = "Boğaz'ın prestijli yayıneviyle tanışıp büyük tiraj anlaşması müzakere edebilirsin.",
        category = FerrySpotCategory.PUBLISHER,
        x = 23.4f, z = 66.2f, width = 5.0f, depth = 4.4f, height = 4.6f,
        doorX = 23.4f, doorZ = 62.6f,
        roofHex = "#1B2A38", wallHex = "#CBD6DF", awningHex = "#C99A4E",
        primaryActionLabel = "Editörle Görüş"
    ),

    // --- ÜSKÜDAR / SALACAK (x in -5.0..13.0, z in 58.2..72.0) ---
    FerryDistrictSpot(
        id = "uskudar_cafe",
        route = FerryRoute.USKUDAR,
        title = "Salacak Çay Bahçesi",
        shortLabel = "Salacak Çay",
        subtitle = "Kız Kulesi karşısında semaver çayı",
        description = "Marmara dalgalarının yanında yazı yazıp Kız Kulesi manzarasında dinlen.",
        category = FerrySpotCategory.CAFE,
        x = -1.2f, z = 65.5f, width = 4.6f, depth = 4.0f, height = 3.2f,
        doorX = -1.2f, doorZ = 62.2f,
        roofHex = "#C24A38", wallHex = "#F6F1E6", awningHex = "#C24A38",
        primaryActionLabel = "Masada Yaz (+İlham)",
        secondaryActionLabel = "Semaver & Simit",
        primaryCost = 0L, secondaryCost = 35L
    ),
    FerryDistrictSpot(
        id = "uskudar_kizkulesi",
        route = FerryRoute.USKUDAR,
        title = "Kız Kulesi Seyir İskelesi",
        shortLabel = "Kız Kulesi",
        subtitle = "Ahşap iskeleden denize doğru yürü",
        description = "Salacak'tan Kız Kulesi'ne uzanan ahşap iskeleden gün batımını izleyip şiirsel notlar tut.",
        category = FerrySpotCategory.LANDMARK,
        x = 5.6f, z = 53.5f, width = 3.2f, depth = 9.0f, height = 0.4f,
        doorX = 5.6f, doorZ = 58.4f,
        roofHex = "#9E7048", wallHex = "#B38458",
        isWalkable = true,
        primaryActionLabel = "Kız Kulesi'ni Seyret",
        discoveryInspiration = 20, discoveryReputation = 10
    ),
    FerryDistrictSpot(
        id = "uskudar_publisher",
        route = FerryRoute.USKUDAR,
        title = "Dergâh & Şehir Monografileri",
        shortLabel = "Dergâh Yay.",
        subtitle = "Tarih, Şiir & Şehir Kültürü",
        description = "Şinasi Efendi ile tarih ve şehir kültürü üzerine dosyanı paylaşabilirsin.",
        category = FerrySpotCategory.PUBLISHER,
        x = 9.6f, z = 65.5f, width = 5.2f, depth = 4.2f, height = 3.8f,
        doorX = 9.6f, doorZ = 62.4f,
        roofHex = "#2A6E55", wallHex = "#F5F2EA", awningHex = "#C99A4E",
        primaryActionLabel = "Editörle Görüş"
    ),

    // --- EMİNÖNÜ / SİRKECİ (x in -41.5..-23.0, z in 58.5..72.5) ---
    FerryDistrictSpot(
        id = "eminonu_cafe",
        route = FerryRoute.EMINONU,
        title = "Mısır Çarşısı Kafesi",
        shortLabel = "Çarşı Kafe",
        subtitle = "Baharat kokuları içinde Türk kahvesi",
        description = "Tarihi revakların gölgesinde Türk kahvesi eşliğinde tarihi roman taslakları yaz.",
        category = FerrySpotCategory.CAFE,
        x = -38.2f, z = 65.5f, width = 5.0f, depth = 4.2f, height = 3.6f,
        doorX = -38.2f, doorZ = 62.2f,
        roofHex = "#B5563B", wallHex = "#EFE4D1", awningHex = "#C99A4E",
        primaryActionLabel = "Masada Yaz (+İlham)",
        secondaryActionLabel = "Lokum & Kahve",
        primaryCost = 0L, secondaryCost = 45L
    ),
    FerryDistrictSpot(
        id = "eminonu_sirkeci",
        route = FerryRoute.EMINONU,
        title = "Tarihi Sirkeci Garı",
        shortLabel = "Sirkeci Gar",
        subtitle = "Doğu Ekspresi'nin tarihi kemerleri",
        description = "Tarihi vitrayların önünde dolaşıp unutulmaz yolculuk ilhamı yakala.",
        category = FerrySpotCategory.LANDMARK,
        x = -32.0f, z = 68.5f, width = 7.0f, depth = 4.2f, height = 4.2f,
        doorX = -32.0f, doorZ = 64.8f,
        roofHex = "#3F7858", wallHex = "#B5563B",
        primaryActionLabel = "Garı İncele",
        discoveryInspiration = 18, discoveryReputation = 9
    ),
    FerryDistrictSpot(
        id = "eminonu_publisher",
        route = FerryRoute.EMINONU,
        title = "Babıâli Çınar Yayınları",
        shortLabel = "Babıâli",
        subtitle = "Büyük Dağıtım & Tarihi Roman",
        description = "Babıâli yokuşunun en köklü yayıneviyle görüşüp geniş okur kitlesine ulaş.",
        category = FerrySpotCategory.PUBLISHER,
        x = -25.8f, z = 65.5f, width = 5.2f, depth = 4.2f, height = 4.0f,
        doorX = -25.8f, doorZ = 62.2f,
        roofHex = "#8A4E28", wallHex = "#EFECE6", awningHex = "#C99A4E",
        primaryActionLabel = "Editörle Görüş"
    ),

    // --- BÜYÜKADA (x in 29.5..46.5, z in 43.2..55.5) ---
    FerryDistrictSpot(
        id = "adalar_cafe",
        route = FerryRoute.ADALAR,
        title = "Ada Sahil Kafesi",
        shortLabel = "Ada Kafesi",
        subtitle = "Çam kokulu sakin veranda",
        description = "Arabasız adanın sessizliğinde derin odaklanma ve bol ilham.",
        category = FerrySpotCategory.CAFE,
        x = 32.8f, z = 49.0f, width = 4.2f, depth = 3.8f, height = 2.8f,
        doorX = 32.8f, doorZ = 46.2f,
        roofHex = "#3B7A8C", wallHex = "#F7F5EE", awningHex = "#3B7A8C",
        primaryActionLabel = "Masada Yaz (+İlham)",
        secondaryActionLabel = "Limonata & Poğaça",
        primaryCost = 0L, secondaryCost = 40L
    ),
    FerryDistrictSpot(
        id = "adalar_mansion",
        route = FerryRoute.ADALAR,
        title = "Tarihi Ahşap Köşk",
        shortLabel = "Ada Köşkü",
        subtitle = "Beyaz ahşap veranda & begonviller",
        description = "Eski ada hikâyelerinin doğduğu köşk bahçesinde nefes al.",
        category = FerrySpotCategory.LANDMARK,
        x = 38.0f, z = 51.2f, width = 4.6f, depth = 3.4f, height = 3.6f,
        doorX = 38.0f, doorZ = 48.2f,
        roofHex = "#C2593B", wallHex = "#FAF8F3",
        primaryActionLabel = "Köşk Bahçesini Gez",
        discoveryInspiration = 24, discoveryReputation = 8
    ),
    FerryDistrictSpot(
        id = "adalar_publisher",
        route = FerryRoute.ADALAR,
        title = "Ada Esintisi Yayınları",
        shortLabel = "Ada Esintisi",
        subtitle = "Ada Hikâyeleri & Doğa Edebiyatı",
        description = "Reşat Nuri Bey'le huzurlu ada atmosferinde kitap anlaşması görüş.",
        category = FerrySpotCategory.PUBLISHER,
        x = 43.2f, z = 49.0f, width = 4.4f, depth = 3.8f, height = 3.4f,
        doorX = 43.2f, doorZ = 46.2f,
        roofHex = "#3B7A8C", wallHex = "#F2EDE1", awningHex = "#C99A4E",
        primaryActionLabel = "Editörle Görüş"
    )
)

fun ferrySpotsForRoute(route: FerryRoute): List<FerryDistrictSpot> =
    FERRY_DISTRICT_SPOTS.filter { it.route == route }

fun ferryDistrictBounds(route: FerryRoute): FerryDistrictWalkBounds = when (route) {
    FerryRoute.KARAKOY -> FerryDistrictWalkBounds(-28.0f, -0.2f, 58.5f, 83.8f)
    FerryRoute.BESIKTAS -> FerryDistrictWalkBounds(9.5f, 26.5f, 58.5f, 72.5f)
    FerryRoute.USKUDAR -> FerryDistrictWalkBounds(-5.0f, 13.0f, 58.2f, 72.0f)
    FerryRoute.EMINONU -> FerryDistrictWalkBounds(-41.5f, -23.0f, 58.5f, 72.5f)
    FerryRoute.ADALAR -> FerryDistrictWalkBounds(29.5f, 46.5f, 43.2f, 55.5f)
}

fun clampAndResolveFerryWalk(
    route: FerryRoute,
    oldX: Float,
    oldZ: Float,
    targetX: Float,
    targetZ: Float,
    radius: Float = 0.28f
): Pair<Float, Float> {
    val b = ferryDistrictBounds(route)
    var rx: Float
    var rz: Float
    if (route == FerryRoute.USKUDAR && targetZ < b.minZ) {
        if (oldZ >= b.minZ && targetX !in 4.0f..7.2f) {
            rx = targetX.coerceIn(b.minX, b.maxX)
            rz = b.minZ
        } else {
            rx = targetX.coerceIn(4.1f, 7.1f)
            rz = targetZ.coerceIn(49.2f, b.minZ)
        }
    } else {
        rx = targetX.coerceIn(b.minX, b.maxX)
        rz = targetZ.coerceIn(b.minZ, b.maxZ)
    }

    val solidSpots = ferrySpotsForRoute(route).filter { !it.isWalkable }
    for (spot in solidSpots) {
        val minX = spot.x - spot.width * 0.5f - radius
        val maxX = spot.x + spot.width * 0.5f + radius
        val minZ = spot.z - spot.depth * 0.5f - radius
        val maxZ = spot.z + spot.depth * 0.5f + radius
        if (rx in minX..maxX && rz in minZ..maxZ) {
            val wasInside = oldX in minX..maxX && oldZ in minZ..maxZ
            if (wasInside) {
                val dLeft = abs(rx - minX)
                val dRight = abs(maxX - rx)
                val dTop = abs(rz - minZ)
                val dBot = abs(maxZ - rz)
                when (minOf(dLeft, dRight, dTop, dBot)) {
                    dLeft -> rx = minX - 0.04f
                    dRight -> rx = maxX + 0.04f
                    dTop -> rz = minZ - 0.04f
                    else -> rz = maxZ + 0.04f
                }
            } else {
                val prevXClear = oldX !in minX..maxX
                val prevZClear = oldZ !in minZ..maxZ
                if (prevXClear && !prevZClear) {
                    rx = if (oldX < spot.x) minX - 0.01f else maxX + 0.01f
                } else if (prevZClear && !prevXClear) {
                    rz = if (oldZ < spot.z) minZ - 0.01f else maxZ + 0.01f
                } else {
                    if (abs(rx - spot.x) > abs(rz - spot.z)) {
                        rx = if (oldX < spot.x) minX - 0.01f else maxX + 0.01f
                    } else {
                        rz = if (oldZ < spot.z) minZ - 0.01f else maxZ + 0.01f
                    }
                }
            }
        }
    }
    return rx to rz
}

fun findNearestFerrySpot(route: FerryRoute, px: Float, pz: Float, maxDist: Float = 2.8f): FerryDistrictSpot? {
    return ferrySpotsForRoute(route)
        .map { it to hypot(it.doorX - px, it.doorZ - pz) }
        .filter { it.second <= maxDist }
        .minByOrNull { it.second }
        ?.first
}

private val DISTRICT_RESIDENT_SPECS: List<ResidentSpec> = listOf(
    // Karaköy & Galata lively street walkers (stay strictly on clear corridors & Kamondo Steps!)
    ResidentSpec(
        "res_k_1", "Melis", FerryRoute.KARAKOY,
        listOf(-23.5f to 62.0f, -14.0f to 62.0f, -5.0f to 62.0f, -14.0f to 62.0f),
        1.15f, 0.0f, "#ECC6A8", "LONG", "#3B281E", "TRENCH", "#A84A35"
    ),
    ResidentSpec(
        "res_k_2", "Kerem", FerryRoute.KARAKOY,
        listOf(-14.0f to 62.2f, -14.0f to 70.6f, -14.0f to 76.2f, -14.0f to 70.6f),
        1.05f, 0.4f, "#D9A47C", "SHORT", "#1E1A18", "BLAZER", "#2F6E7E"
    ),
    ResidentSpec(
        "res_k_3", "Aslı", FerryRoute.KARAKOY,
        listOf(-25.0f to 72.4f, -19.0f to 72.4f, -8.5f to 72.4f, -3.0f to 72.4f, -14.0f to 72.4f),
        1.25f, 0.25f, "#F4DBC5", "BOB", "#8E3A2E", "CASUAL", "#4F6F61"
    ),
    ResidentSpec(
        "res_k_4", "Deniz", FerryRoute.KARAKOY,
        listOf(-16.2f to 76.4f, -11.6f to 76.4f, -11.6f to 73.2f, -16.2f to 73.2f),
        0.95f, 0.65f, "#E2B594", "WAVY", "#6B432A", "SWEATER", "#7C3E4F"
    ),
    // Beşiktaş
    ResidentSpec(
        "res_b_1", "Cem", FerryRoute.BESIKTAS,
        listOf(12.2f to 62.4f, 18.0f to 62.4f, 24.0f to 62.4f, 18.0f to 62.4f),
        1.05f, 0.1f, "#E8BFA0", "FADE", "#2A1F1A", "CASUAL", "#1B2A38"
    ),
    // Üsküdar
    ResidentSpec(
        "res_u_1", "Nisa", FerryRoute.USKUDAR,
        listOf(-1.2f to 61.8f, 5.6f to 61.8f, 9.8f to 61.8f, 5.6f to 61.8f),
        1.0f, 0.3f, "#F0CEB0", "PONYTAIL", "#3B281E", "DRESS", "#2A6E55"
    ),
    // Eminönü
    ResidentSpec(
        "res_e_1", "Hakan", FerryRoute.EMINONU,
        listOf(-38.5f to 61.8f, -32.0f to 61.8f, -25.8f to 61.8f, -32.0f to 61.8f),
        1.1f, 0.5f, "#D9A47C", "SHORT", "#1E1A18", "VEST", "#8A4E28"
    ),
    // Büyükada
    ResidentSpec(
        "res_a_1", "Selin", FerryRoute.ADALAR,
        listOf(32.5f to 46.2f, 38.0f to 46.2f, 43.2f to 46.2f, 38.0f to 46.2f),
        0.95f, 0.2f, "#F4DBC5", "WAVY", "#B27A43", "DRESS", "#3B7A8C"
    )
)

fun ferryDistrictResidentsAt(route: FerryRoute, timeSec: Float): List<FerryResidentSnapshot> {
    val specs = DISTRICT_RESIDENT_SPECS.filter { it.route == route }
    return specs.map { spec ->
        val pts = spec.waypoints
        val count = pts.size
        if (count < 2) {
            val (px, pz) = pts.firstOrNull() ?: (0f to 0f)
            return@map FerryResidentSnapshot(
                spec.id, spec.name, px, pz, 0f, false,
                spec.skinTone, spec.hairStyle, spec.hairColor, spec.outfitStyle, spec.outfitColor
            )
        }
        val segmentLengths = FloatArray(count) { i ->
            val a = pts[i]
            val b = pts[(i + 1) % count]
            hypot(b.first - a.first, b.second - a.second).coerceAtLeast(0.01f)
        }
        val totalLen = segmentLengths.sum().coerceAtLeast(0.01f)
        var d = ((timeSec * spec.speed) + spec.phaseOffset * totalLen) % totalLen
        if (d < 0f) d += totalLen
        var idx = 0
        while (idx < count - 1 && d > segmentLengths[idx]) {
            d -= segmentLengths[idx]
            idx++
        }
        val a = pts[idx]
        val b = pts[(idx + 1) % count]
        val t = (d / segmentLengths[idx]).coerceIn(0f, 1f)
        val x = a.first + (b.first - a.first) * t
        val z = a.second + (b.second - a.second) * t
        val facing = kotlin.math.atan2(b.first - a.first, b.second - a.second)
        val wobble = sin(timeSec * 0.4f + spec.phaseOffset) * 0.03f
        FerryResidentSnapshot(
            spec.id, spec.name, x + wobble, z, facing, true,
            spec.skinTone, spec.hairStyle, spec.hairColor, spec.outfitStyle, spec.outfitColor
        )
    }
}
