package com.example.data.model

import kotlin.math.hypot
import kotlin.math.roundToLong

enum class InteriorKind(val label: String) {
    BAKKAL("Mahalle Bakkalı"),
    CAFE_BAKERY("Kafe & Fırın"),
    BOOKSTORE_PUBLISHER("Kitabevi & Yayınevi"),
    GALLERY_MUSIC("Galeri & Müzik Dükkânı"),
    CIVIC_SERVICE("Şehir Mekânı"),
    CITY_COUNCIL("Moda Meclis Konağı"),
    PLAYER_HOME("Yazar Evi")
}

enum class InteriorStationKind(val defaultAction: String) {
    COUNTER("Tezgâha Git"),
    SHELF_PRODUCE("Taze Reyona Bak"),
    FRIDGE("Soğuk Dolabı Aç"),
    ESPRESSO_BAR("Kahve & Fırın Tezgâhı"),
    BOOK_RACK("Kitap Raflarını İncele"),
    SEATING_TABLE("Masaya Otur / Yaz"),
    HOME_SOFA("Koltukta Sohbet Et"),
    HOME_COFFEE_TABLE("Kahve / Çay İkramı"),
    HOME_PIANO_BOOK("Kitaplık & Müzik"),
    COUNCIL_PODIUM("Meclis Kürsüsünü Aç"),
    CAMPAIGN_DESK("Kampanya & Vaat Masası"),
    PRESS_CORNER("Basın & Referandum Köşesi"),
    EXIT_DOOR("Kapıdan Dışarı Çık")
}

data class InteriorStation(
    val id: String,
    val kind: InteriorStationKind,
    val title: String,
    val actionLabel: String = kind.defaultAction,
    val x: Float,
    val z: Float,
    val interactRadius: Float = 1.85f
)

data class InteriorCollider(
    val minX: Float,
    val minZ: Float,
    val maxX: Float,
    val maxZ: Float
)

data class ActiveBuildingInterior(
    val id: String,
    val title: String,
    val subtitle: String,
    val kind: InteriorKind,
    val districtLabel: String,
    val floorHex: String,
    val wallHex: String,
    val accentHex: String,
    val shopkeeper: ShopkeeperSpec? = null,
    val modaVenue: DistrictVenue? = null,
    val ferrySpot: FerryDistrictSpot? = null,
    val foreignSpot: ForeignDistrictSpot? = null,
    val hostPresence: PlayerPresence? = null,
    val hostHomeRegion: HomeRegionSpec? = null,
    val stations: List<InteriorStation>,
    val colliders: List<InteriorCollider>,
    val returnX: Float,
    val returnZ: Float,
    val returnFacing: Float
)

const val INTERIOR_MIN_X = -4.45f
const val INTERIOR_MAX_X = 4.45f
const val INTERIOR_MIN_Z = -3.65f
const val INTERIOR_MAX_Z = 3.95f
const val INTERIOR_SPAWN_X = 0.0f
const val INTERIOR_SPAWN_Z = 3.05f

fun canEnterModaVenueInterior(venue: DistrictVenue): Boolean = when (venue) {
    DistrictVenue.BAKKAL,
    DistrictVenue.CAFE,
    DistrictVenue.BOOKSTORE,
    DistrictVenue.MARKET,
    DistrictVenue.HOSPITAL,
    DistrictVenue.PHARMACY,
    DistrictVenue.CINEMA,
    DistrictVenue.WORKPLACE,
    DistrictVenue.COURTHOUSE,
    DistrictVenue.CITY_COUNCIL -> true
    else -> venue.isPublisher
}

fun canEnterFerrySpotInterior(spot: FerryDistrictSpot): Boolean =
    spot.category != FerrySpotCategory.STEPS && spot.category != FerrySpotCategory.LANDMARK

fun canEnterForeignSpotInterior(spot: ForeignDistrictSpot): Boolean =
    spot.category != FerrySpotCategory.STEPS && spot.category != FerrySpotCategory.LANDMARK

private fun stationsForInteriorKind(
    idPrefix: String,
    kind: InteriorKind,
    shopkeeper: ShopkeeperSpec?
): Pair<List<InteriorStation>, List<InteriorCollider>> {
    val keeperLabel = shopkeeper?.name?.let { "$it Tezgâhı" } ?: "Kasa Tezgâhı"
    val exitStation = InteriorStation(
        id = "${idPrefix}_exit",
        kind = InteriorStationKind.EXIT_DOOR,
        title = "Çıkış Kapısı",
        actionLabel = "Sokağa Çık",
        x = 0.0f,
        z = 3.72f,
        interactRadius = 1.15f
    )
    return when (kind) {
        InteriorKind.BAKKAL -> listOf(
            InteriorStation("${idPrefix}_counter", InteriorStationKind.COUNTER, keeperLabel, "Alışveriş Tezgâhı", -2.1f, -1.25f, 2.0f),
            InteriorStation("${idPrefix}_produce", InteriorStationKind.SHELF_PRODUCE, "Manav & Fırın Reyonu", "Ürünleri Seç", 1.1f, 0.25f, 1.8f),
            InteriorStation("${idPrefix}_fridge", InteriorStationKind.FRIDGE, "Soğutucu Meşrubat Dolabı", "Soğuk İçecekler", 3.55f, -1.2f, 1.8f),
            exitStation
        ) to listOf(
            // L-counter desk at (-2.2, -1.8)
            InteriorCollider(-3.55f, -2.55f, -0.75f, -1.45f),
            // Back wall wooden shelf
            InteriorCollider(-1.8f, -4.1f, 2.5f, -3.25f),
            // Right wall fridge
            InteriorCollider(3.85f, -2.35f, 4.75f, -0.05f),
            // Central fruit island display
            InteriorCollider(0.35f, -0.42f, 1.85f, 0.88f)
        )

        InteriorKind.CAFE_BAKERY -> listOf(
            InteriorStation("${idPrefix}_bar", InteriorStationKind.ESPRESSO_BAR, keeperLabel, "Sipariş Ver / Fırın", -2.1f, -1.25f, 2.0f),
            InteriorStation("${idPrefix}_table1", InteriorStationKind.SEATING_TABLE, "Pencere Kenarı Masası", "Otur & Keyif Yap", 2.45f, 0.85f, 1.85f),
            InteriorStation("${idPrefix}_table2", InteriorStationKind.SEATING_TABLE, "Köşe Okuma Masası", "Kahve & Yazı", 2.45f, -1.45f, 1.85f),
            exitStation
        ) to listOf(
            InteriorCollider(-3.65f, -2.55f, -0.65f, -1.45f),
            InteriorCollider(1.85f, 0.25f, 3.05f, 1.45f),
            InteriorCollider(1.85f, -2.05f, 3.05f, -0.85f)
        )

        InteriorKind.BOOKSTORE_PUBLISHER -> listOf(
            InteriorStation("${idPrefix}_desk", InteriorStationKind.COUNTER, "Editör & Kitaplık Masası", "Yayın / Kitap İşlemi", -2.0f, -1.25f, 2.0f),
            InteriorStation("${idPrefix}_racks", InteriorStationKind.BOOK_RACK, "Nadir Baskı Rafları", "Vitrine Bak", 1.25f, -0.2f, 1.95f),
            exitStation
        ) to listOf(
            InteriorCollider(-3.45f, -2.55f, -0.65f, -1.45f),
            InteriorCollider(-2.2f, -4.1f, 2.8f, -3.2f),
            InteriorCollider(0.45f, -0.75f, 2.05f, 0.55f)
        )

        InteriorKind.GALLERY_MUSIC -> listOf(
            InteriorStation("${idPrefix}_counter", InteriorStationKind.COUNTER, keeperLabel, "Sergi & Koleksiyon", -2.0f, -1.25f, 2.0f),
            InteriorStation("${idPrefix}_pedestal", InteriorStationKind.BOOK_RACK, "Sanat & Plak Standı", "Eserleri İncele", 1.45f, -0.2f, 2.0f),
            exitStation
        ) to listOf(
            InteriorCollider(-3.45f, -2.55f, -0.65f, -1.45f),
            InteriorCollider(0.75f, -0.85f, 2.15f, 0.45f)
        )

        InteriorKind.CIVIC_SERVICE -> listOf(
            InteriorStation("${idPrefix}_desk", InteriorStationKind.COUNTER, "Hizmet & Gişe Masası", "İşlem Başlat", -1.9f, -1.25f, 2.1f),
            InteriorStation("${idPrefix}_bench", InteriorStationKind.SEATING_TABLE, "Bekleme & Dinlenme Alanı", "Soluklan", 2.3f, 0.25f, 1.85f),
            exitStation
        ) to listOf(
            InteriorCollider(-3.35f, -2.55f, -0.55f, -1.45f),
            InteriorCollider(1.75f, -0.45f, 2.95f, 0.95f)
        )

        InteriorKind.PLAYER_HOME -> listOf(
            InteriorStation("${idPrefix}_sofa", InteriorStationKind.HOME_SOFA, "Salon Koltuğu", "Otur & Sohbet Et", -2.15f, -0.75f, 2.0f),
            InteriorStation("${idPrefix}_coffee", InteriorStationKind.HOME_COFFEE_TABLE, "Misafir Kahve Köşesi", "Birlikte Kahve İç", 2.25f, 0.35f, 1.9f),
            InteriorStation("${idPrefix}_library", InteriorStationKind.HOME_PIANO_BOOK, "Kitaplık & Çalışma Köşesi", "Eserlere Göz At", 0.35f, -2.35f, 2.0f),
            exitStation
        ) to listOf(
            InteriorCollider(-3.55f, -2.55f, -0.95f, -1.35f),
            InteriorCollider(-1.8f, -4.1f, 2.6f, -3.2f),
            InteriorCollider(1.65f, -0.25f, 2.95f, 0.95f)
        )

        InteriorKind.CITY_COUNCIL -> listOf(
            InteriorStation("${idPrefix}_podium", InteriorStationKind.COUNCIL_PODIUM, "Meclis Kürsüsü", "Yasalar & Oylama", -1.95f, -1.15f, 2.05f),
            InteriorStation("${idPrefix}_campaign", InteriorStationKind.CAMPAIGN_DESK, "Seçim & Vaat Masası", "Kampanya Yönet", 2.20f, -0.80f, 1.95f),
            InteriorStation("${idPrefix}_press", InteriorStationKind.PRESS_CORNER, "Basın & Referandum Köşesi", "Manşet & Referandum", 2.15f, 1.45f, 1.95f),
            exitStation
        ) to listOf(
            InteriorCollider(-3.35f, -2.65f, -0.60f, -1.45f),
            InteriorCollider(1.55f, -1.45f, 2.95f, -0.15f),
            InteriorCollider(1.55f, 0.85f, 2.85f, 2.05f)
        )
    }
}

fun buildInteriorForModaVenue(
    venue: DistrictVenue,
    returnX: Float,
    returnZ: Float,
    returnFacing: Float
): ActiveBuildingInterior {
    val kind = when {
        venue == DistrictVenue.BAKKAL || venue == DistrictVenue.MARKET -> InteriorKind.BAKKAL
        venue == DistrictVenue.CAFE -> InteriorKind.CAFE_BAKERY
        venue == DistrictVenue.BOOKSTORE || venue.isPublisher -> InteriorKind.BOOKSTORE_PUBLISHER
        venue == DistrictVenue.CITY_COUNCIL -> InteriorKind.CITY_COUNCIL
        else -> InteriorKind.CIVIC_SERVICE
    }
    val keeper = if (venue == DistrictVenue.BAKKAL) modaShopkeeper() else null
    val (stations, colliders) = stationsForInteriorKind("moda_${venue.name.lowercase()}", kind, keeper)
    return ActiveBuildingInterior(
        id = "interior_${venue.name.lowercase()}",
        title = venue.title,
        subtitle = venue.subtitle,
        kind = kind,
        districtLabel = venue.districtLabel,
        floorHex = if (kind == InteriorKind.BAKKAL) "#E5D3B3" else "#D5BA92",
        wallHex = venue.wallHex,
        accentHex = venue.roofHex,
        shopkeeper = keeper,
        modaVenue = venue,
        stations = stations,
        colliders = colliders,
        returnX = returnX,
        returnZ = returnZ,
        returnFacing = returnFacing
    )
}

fun buildInteriorForOnlinePlayerHome(
    host: PlayerPresence,
    returnX: Float,
    returnZ: Float,
    returnFacing: Float
): ActiveBuildingInterior {
    val meta = host.resolvedWorldMeta()
    val homeRegion = resolveHomeRegion(meta.homeRegionId)
    val floorEnum = HomeFloorStyle.entries.firstOrNull { it.name == meta.homeFloorStyle } ?: HomeFloorStyle.OAK_PARQUET
    val wallEnum = HomeWallStyle.entries.firstOrNull { it.name == meta.homeWallStyle } ?: HomeWallStyle.WARM_PLASTER
    val (stations, colliders) = stationsForInteriorKind("home_${host.userId}", InteriorKind.PLAYER_HOME, null)
    val furnNote = if (meta.furnitureSummary.isNotBlank()) meta.furnitureSummary else "Koltuk, Çalışma Masası, Kitaplık"
    return ActiveBuildingInterior(
        id = "interior_player_home_${host.userId}",
        title = "${host.penName} · ${homeRegion.shortLabel} Evi (Sv.${meta.homeTier})",
        subtitle = "${homeRegion.countryBadge} · $furnNote",
        kind = InteriorKind.PLAYER_HOME,
        districtLabel = homeRegion.label,
        floorHex = floorEnum.primaryHex,
        wallHex = wallEnum.wallHex,
        accentHex = homeRegion.roofHex,
        hostPresence = host,
        hostHomeRegion = homeRegion,
        stations = stations,
        colliders = colliders,
        returnX = returnX,
        returnZ = returnZ,
        returnFacing = returnFacing
    )
}

fun buildInteriorForFerrySpot(
    spot: FerryDistrictSpot,
    returnX: Float,
    returnZ: Float,
    returnFacing: Float
): ActiveBuildingInterior {
    val kind = when (spot.category) {
        FerrySpotCategory.GROCERY -> InteriorKind.BAKKAL
        FerrySpotCategory.CAFE, FerrySpotCategory.BAKERY -> InteriorKind.CAFE_BAKERY
        FerrySpotCategory.BOOKSTORE, FerrySpotCategory.PUBLISHER -> InteriorKind.BOOKSTORE_PUBLISHER
        FerrySpotCategory.GALLERY, FerrySpotCategory.MUSIC_SHOP -> InteriorKind.GALLERY_MUSIC
        else -> InteriorKind.CIVIC_SERVICE
    }
    val keeper = shopkeeperForShopId(spot.id)
    val (stations, colliders) = stationsForInteriorKind(spot.id, kind, keeper)
    return ActiveBuildingInterior(
        id = "interior_${spot.id}",
        title = spot.title,
        subtitle = spot.subtitle,
        kind = kind,
        districtLabel = spot.route.districtTitle,
        floorHex = if (kind == InteriorKind.BAKKAL) "#EADCC3" else "#D9C29C",
        wallHex = spot.wallHex,
        accentHex = spot.awningHex ?: spot.roofHex,
        shopkeeper = keeper,
        ferrySpot = spot,
        stations = stations,
        colliders = colliders,
        returnX = returnX,
        returnZ = returnZ,
        returnFacing = returnFacing
    )
}

fun buildInteriorForForeignSpot(
    spot: ForeignDistrictSpot,
    returnX: Float,
    returnZ: Float,
    returnFacing: Float
): ActiveBuildingInterior {
    val kind = when (spot.category) {
        FerrySpotCategory.GROCERY -> InteriorKind.BAKKAL
        FerrySpotCategory.CAFE, FerrySpotCategory.BAKERY -> InteriorKind.CAFE_BAKERY
        FerrySpotCategory.BOOKSTORE, FerrySpotCategory.PUBLISHER -> InteriorKind.BOOKSTORE_PUBLISHER
        FerrySpotCategory.GALLERY, FerrySpotCategory.MUSIC_SHOP -> InteriorKind.GALLERY_MUSIC
        else -> InteriorKind.CIVIC_SERVICE
    }
    val keeper = shopkeeperForShopId(spot.id)
    val (stations, colliders) = stationsForInteriorKind(spot.id, kind, keeper)
    return ActiveBuildingInterior(
        id = "interior_${spot.id}",
        title = spot.title,
        subtitle = spot.subtitle,
        kind = kind,
        districtLabel = "${spot.route.cityTitle} · ${spot.route.countryLabel}",
        floorHex = "#E4D3B6",
        wallHex = spot.wallHex,
        accentHex = spot.awningHex ?: spot.roofHex,
        shopkeeper = keeper,
        foreignSpot = spot,
        stations = stations,
        colliders = colliders,
        returnX = returnX,
        returnZ = returnZ,
        returnFacing = returnFacing
    )
}

fun clampAndResolveInteriorWalk(
    interior: ActiveBuildingInterior,
    oldX: Float,
    oldZ: Float,
    targetX: Float,
    targetZ: Float,
    radius: Float = 0.34f
): Pair<Float, Float> {
    var rx = targetX.coerceIn(INTERIOR_MIN_X, INTERIOR_MAX_X)
    var rz = targetZ.coerceIn(INTERIOR_MIN_Z, INTERIOR_MAX_Z)

    fun hitsAny(cx: Float, cz: Float): Boolean = interior.colliders.any { box ->
        cx > box.minX - radius && cx < box.maxX + radius &&
            cz > box.minZ - radius && cz < box.maxZ + radius
    }

    if (hitsAny(rx, rz)) {
        val tryX = rx to oldZ.coerceIn(INTERIOR_MIN_Z, INTERIOR_MAX_Z)
        val tryZ = oldX.coerceIn(INTERIOR_MIN_X, INTERIOR_MAX_X) to rz
        when {
            !hitsAny(tryX.first, tryX.second) -> {
                rx = tryX.first
                rz = tryX.second
            }
            !hitsAny(tryZ.first, tryZ.second) -> {
                rx = tryZ.first
                rz = tryZ.second
            }
            else -> {
                rx = oldX.coerceIn(INTERIOR_MIN_X, INTERIOR_MAX_X)
                rz = oldZ.coerceIn(INTERIOR_MIN_Z, INTERIOR_MAX_Z)
            }
        }
    }
    return rx to rz
}

fun findNearestInteriorStation(
    interior: ActiveBuildingInterior,
    px: Float,
    pz: Float
): InteriorStation? {
    return interior.stations
        .map { st -> st to hypot(st.x - px, st.z - pz) }
        .filter { (st, dist) -> dist <= st.interactRadius }
        .minByOrNull { it.second }
        ?.first
}

// --- Realistic Shopping Experience: Cart, Limited Daily Stock, Evening Freshness Discounts & Receipts ---

enum class CheckoutPaymentMethod(val label: String) {
    CASH("Nakit"),
    CARD("Kart"),
    VERESIYE("Veresiye")
}

data class CartLineItem(
    val product: ShopProduct,
    val quantity: Int
)

data class CartPricingSummary(
    val itemCount: Int,
    val subtotal: Long,
    val loyaltyDiscountAmount: Long,
    val eveningDiscountAmount: Long,
    val totalToPay: Long,
    val eveningDiscountActive: Boolean
)

data class ShoppingReceipt(
    val receiptId: String,
    val shopTitle: String,
    val shopkeeperName: String?,
    val items: List<CartLineItem>,
    val subtotal: Long,
    val totalDiscount: Long,
    val totalPaid: Long,
    val paymentMethod: CheckoutPaymentMethod,
    val eveningDiscountApplied: Boolean,
    val timestampLabel: String
)

fun isEveningFreshnessDiscount(minuteOfDay: Int): Boolean =
    minuteOfDay >= 19 * 60 || minuteOfDay < 5 * 60

fun dailyStockLimitForProduct(product: ShopProduct, shopId: String): Int {
    val base = when (product.icon) {
        ShopProductIcon.SPECIALTY -> 3
        ShopProductIcon.BREAD -> 6
        ShopProductIcon.MILK -> 4
        ShopProductIcon.FRUIT -> 5
        ShopProductIcon.TEA -> 4
        ShopProductIcon.SNACK -> 6
        ShopProductIcon.NOTEBOOK -> 3
    }
    val hashShift = kotlin.math.abs((shopId.hashCode() + product.id.hashCode())) % 2
    return (base + hashShift).coerceIn(2, 8)
}

fun effectiveUnitShopPrice(
    basePrice: Long,
    loyaltyDiscountPct: Int,
    minuteOfDay: Int,
    productIcon: ShopProductIcon
): Long {
    val afterLoyalty = discountedShopPrice(basePrice, loyaltyDiscountPct)
    val eveningApplies = isEveningFreshnessDiscount(minuteOfDay) &&
        (productIcon == ShopProductIcon.BREAD || productIcon == ShopProductIcon.FRUIT || productIcon == ShopProductIcon.SPECIALTY)
    return if (eveningApplies) {
        (afterLoyalty * 0.85).roundToLong().coerceAtLeast(1L)
    } else {
        afterLoyalty
    }
}

fun computeCartPricing(
    cart: List<CartLineItem>,
    loyaltyDiscountPct: Int,
    minuteOfDay: Int
): CartPricingSummary {
    var subtotal = 0L
    var afterLoyaltyTotal = 0L
    var finalTotal = 0L
    var totalCount = 0
    var eveningUsed = false
    for (line in cart) {
        if (line.quantity <= 0) continue
        val qty = line.quantity.toLong()
        totalCount += line.quantity
        subtotal += line.product.price * qty
        val loyalUnit = discountedShopPrice(line.product.price, loyaltyDiscountPct)
        afterLoyaltyTotal += loyalUnit * qty
        val finalUnit = effectiveUnitShopPrice(line.product.price, loyaltyDiscountPct, minuteOfDay, line.product.icon)
        if (finalUnit < loyalUnit) eveningUsed = true
        finalTotal += finalUnit * qty
    }
    return CartPricingSummary(
        itemCount = totalCount,
        subtotal = subtotal,
        loyaltyDiscountAmount = (subtotal - afterLoyaltyTotal).coerceAtLeast(0L),
        eveningDiscountAmount = (afterLoyaltyTotal - finalTotal).coerceAtLeast(0L),
        totalToPay = finalTotal,
        eveningDiscountActive = eveningUsed
    )
}
