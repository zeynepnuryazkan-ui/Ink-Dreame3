package com.example.data.model

import kotlin.math.hypot

enum class NpcShopState(val label: String) {
    WALKING("Yürüyüşte"),
    BROWSING("Vitrinde Bakıyor"),
    SHOPPING("Alışverişte"),
    CARRYING_BAG("Poşetle Dönüyor")
}

enum class ShopProductIcon {
    BREAD,
    TEA,
    MILK,
    FRUIT,
    SNACK,
    NOTEBOOK,
    SPECIALTY
}

data class ShopProduct(
    val id: String,
    val title: String,
    val subtitle: String,
    val price: Long,
    val category: InventoryCategory,
    val hungerGain: Int = 0,
    val energyGain: Int = 0,
    val funGain: Int = 0,
    val inspirationGain: Int = 0,
    val icon: ShopProductIcon = ShopProductIcon.BREAD
)

data class ResidentShopStop(
    val waypointIndex: Int,
    val shopId: String,
    val shopTitle: String,
    val faceX: Float,
    val faceZ: Float,
    val pauseSec: Float,
    val boughtText: String,
    val tipText: String,
    val bagColorHex: String = "#D49B54"
)

data class ActiveBakkalShop(
    val shopId: String,
    val title: String,
    val subtitle: String,
    val districtLabel: String,
    val products: List<ShopProduct>,
    val shopkeeper: ShopkeeperSpec? = null
)

fun modaBakkalProducts(): List<ShopProduct> = listOf(
    ShopProduct(
        id = "bakkal_bread",
        title = "Sıcak Fırın Ekmeği",
        subtitle = "Yeni çıkmış çıtır köy ekmeği",
        price = 18L,
        category = InventoryCategory.MEAL,
        hungerGain = 26,
        energyGain = 10,
        icon = ShopProductIcon.BREAD
    ),
    ShopProduct(
        id = "bakkal_simit_cheese",
        title = "Simit & Beyaz Peynir",
        subtitle = "İstanbul sabahlarının klasiği",
        price = 32L,
        category = InventoryCategory.MEAL,
        hungerGain = 34,
        energyGain = 16,
        funGain = 8,
        icon = ShopProductIcon.SNACK
    ),
    ShopProduct(
        id = "bakkal_tea",
        title = "Demlik Rize Çayı",
        subtitle = "Uzun yazı geceleri için 250g",
        price = 55L,
        category = InventoryCategory.MEAL,
        energyGain = 22,
        inspirationGain = 12,
        icon = ShopProductIcon.TEA
    ),
    ShopProduct(
        id = "bakkal_milk",
        title = "Taze Süt & Yumurta",
        subtitle = "Evde kahvaltı için günlük paket",
        price = 48L,
        category = InventoryCategory.MEAL,
        hungerGain = 28,
        energyGain = 20,
        icon = ShopProductIcon.MILK
    ),
    ShopProduct(
        id = "bakkal_fruit",
        title = "Mevsim Meyve Sepeti",
        subtitle = "Elma, portakal ve taze üzüm",
        price = 64L,
        category = InventoryCategory.MEAL,
        hungerGain = 24,
        energyGain = 18,
        funGain = 10,
        icon = ShopProductIcon.FRUIT
    ),
    ShopProduct(
        id = "bakkal_notebook",
        title = "Çizgili Bakkal Defteri",
        subtitle = "Ani hikâye notları için cep defteri",
        price = 45L,
        category = InventoryCategory.GIFT,
        inspirationGain = 16,
        funGain = 6,
        icon = ShopProductIcon.NOTEBOOK
    )
)

fun groceryProductsForFerrySpot(spot: FerryDistrictSpot): List<ShopProduct> {
    val specialty = when (spot.route) {
        FerryRoute.KARAKOY -> ShopProduct(
            id = "karakoy_croissant",
            title = "Karaköy Kruvasan & Poğaça",
            subtitle = "Liman fırınından tereyağlı sıcak seçki",
            price = 46L,
            category = InventoryCategory.MEAL,
            hungerGain = 36,
            energyGain = 18,
            inspirationGain = 10,
            icon = ShopProductIcon.SPECIALTY
        )
        FerryRoute.BESIKTAS -> ShopProduct(
            id = "besiktas_simit",
            title = "Beşiktaş Susamlı Simit",
            subtitle = "Çıtır susamlı Boğaz simidi paketi",
            price = 30L,
            category = InventoryCategory.MEAL,
            hungerGain = 32,
            energyGain = 16,
            funGain = 8,
            icon = ShopProductIcon.SPECIALTY
        )
        FerryRoute.USKUDAR -> ShopProduct(
            id = "uskudar_samovar_tea",
            title = "Salacak Semaver Çay Harmanı",
            subtitle = "Kız Kulesi esintili özel harman",
            price = 62L,
            category = InventoryCategory.GIFT,
            energyGain = 24,
            inspirationGain = 18,
            icon = ShopProductIcon.SPECIALTY
        )
        FerryRoute.EMINONU -> ShopProduct(
            id = "eminonu_lokum",
            title = "Mısır Çarşısı Lokum & Baharat",
            subtitle = "Güllü lokum ve taze Türk kahvesi",
            price = 78L,
            category = InventoryCategory.GIFT,
            hungerGain = 22,
            funGain = 18,
            inspirationGain = 14,
            icon = ShopProductIcon.SPECIALTY
        )
        FerryRoute.ADALAR -> ShopProduct(
            id = "adalar_lemonade",
            title = "Büyükada Ev Limonata & Kurabiye",
            subtitle = "Naneli soğuk limonata şişesi",
            price = 44L,
            category = InventoryCategory.MEAL,
            hungerGain = 24,
            energyGain = 22,
            funGain = 14,
            icon = ShopProductIcon.SPECIALTY
        )
    }
    return listOf(specialty) + listOf(
        ShopProduct(
            id = "${spot.id}_bread",
            title = "Taze Ekmek",
            subtitle = "Günlük sıcak mahalle ekmeği",
            price = 18L,
            category = InventoryCategory.MEAL,
            hungerGain = 26,
            energyGain = 10,
            icon = ShopProductIcon.BREAD
        ),
        ShopProduct(
            id = "${spot.id}_cheese",
            title = "Ezine Peyniri & Zeytin",
            subtitle = "Kahvaltılık küçük kese",
            price = 52L,
            category = InventoryCategory.MEAL,
            hungerGain = 34,
            energyGain = 16,
            icon = ShopProductIcon.MILK
        ),
        ShopProduct(
            id = "${spot.id}_gazoz",
            title = "Soğuk Cam Şişe Gazoz",
            subtitle = "Ferahlatici klasik mahalle gazozu",
            price = 25L,
            category = InventoryCategory.MEAL,
            energyGain = 14,
            funGain = 16,
            icon = ShopProductIcon.SNACK
        ),
        ShopProduct(
            id = "${spot.id}_fruit",
            title = "Taze Meyve Kesesi",
            subtitle = "Mevsiminden seçme mandalina & elma",
            price = 48L,
            category = InventoryCategory.MEAL,
            hungerGain = 22,
            energyGain = 18,
            icon = ShopProductIcon.FRUIT
        ),
        ShopProduct(
            id = "${spot.id}_notebook",
            title = "Cep Not Defteri",
            subtitle = "Vapurda ve sokakta not almak için",
            price = 42L,
            category = InventoryCategory.GIFT,
            inspirationGain = 16,
            funGain = 6,
            icon = ShopProductIcon.NOTEBOOK
        )
    )
}

/**
 * Pure deterministic helper that advances a strolling/shopping resident along a closed loop
 * of waypoints, pausing at any [ResidentShopStop] to browse/shop and carry a visible bag afterward.
 */
fun evaluateResidentTimeline(
    id: String,
    name: String,
    waypoints: List<Pair<Float, Float>>,
    shopStops: List<ResidentShopStop>,
    speed: Float,
    phaseOffset: Float,
    timeSec: Float,
    skinTone: String,
    hairStyle: String,
    hairColor: String,
    outfitStyle: String,
    outfitColor: String,
    defaultActivityText: String = "Semtte yürüyüşte",
    defaultTipText: String = "Buralarda gezerken güzel fikirler yakalayabilirsin."
): FerryResidentSnapshot {
    val count = waypoints.size
    if (count < 2) {
        val (px, pz) = waypoints.firstOrNull() ?: (0f to 0f)
        return FerryResidentSnapshot(
            id = id,
            name = name,
            x = px,
            z = pz,
            facing = 0f,
            isMoving = false,
            skinTone = skinTone,
            hairStyle = hairStyle,
            hairColor = hairColor,
            outfitStyle = outfitStyle,
            outfitColor = outfitColor,
            activityText = defaultActivityText,
            tipText = defaultTipText
        )
    }

    val stopsByIndex = shopStops.associateBy { it.waypointIndex }
    val walkTimes = FloatArray(count) { i ->
        val a = waypoints[i]
        val b = waypoints[(i + 1) % count]
        (hypot(b.first - a.first, b.second - a.second) / speed.coerceAtLeast(0.2f)).coerceAtLeast(0.2f)
    }
    val pauseTimes = FloatArray(count) { i -> stopsByIndex[i]?.pauseSec ?: 0f }
    val totalCycle = (0 until count).sumOf { (walkTimes[it] + pauseTimes[it]).toDouble() }.toFloat().coerceAtLeast(0.5f)

    var t = ((timeSec + phaseOffset * totalCycle) % totalCycle)
    if (t < 0f) t += totalCycle

    var lastBoughtStop: ResidentShopStop? = shopStops.lastOrNull()
    for (i in 0 until count) {
        val stop = stopsByIndex[i]
        val pause = pauseTimes[i]
        if (stop != null && pause > 0f) {
            if (t < pause) {
                val pos = waypoints[i]
                val facing = kotlin.math.atan2(stop.faceX - pos.first, stop.faceZ - pos.second)
                val shoppingPhase = t >= pause * 0.42f
                val state = if (shoppingPhase) NpcShopState.SHOPPING else NpcShopState.BROWSING
                val activity = if (shoppingPhase) {
                    "${stop.shopTitle}: ${stop.boughtText}"
                } else {
                    "${stop.shopTitle} vitrinine bakıyor"
                }
                return FerryResidentSnapshot(
                    id = id,
                    name = name,
                    x = pos.first,
                    z = pos.second,
                    facing = facing,
                    isMoving = false,
                    skinTone = skinTone,
                    hairStyle = hairStyle,
                    hairColor = hairColor,
                    outfitStyle = outfitStyle,
                    outfitColor = outfitColor,
                    shopState = state,
                    carryingBag = shoppingPhase,
                    bagColorHex = stop.bagColorHex,
                    activityText = activity,
                    currentShopId = stop.shopId,
                    currentShopTitle = stop.shopTitle,
                    tipText = stop.tipText
                )
            }
            t -= pause
            lastBoughtStop = stop
        }

        val walkDur = walkTimes[i]
        if (t <= walkDur) {
            val a = waypoints[i]
            val b = waypoints[(i + 1) % count]
            val frac = (t / walkDur).coerceIn(0f, 1f)
            val x = a.first + (b.first - a.first) * frac
            val z = a.second + (b.second - a.second) * frac
            val facing = kotlin.math.atan2(b.first - a.first, b.second - a.second)
            val hasBag = lastBoughtStop != null && shopStops.isNotEmpty()
            val wobble = kotlin.math.sin(timeSec * 0.4f + phaseOffset) * 0.02f
            return FerryResidentSnapshot(
                id = id,
                name = name,
                x = x + wobble,
                z = z,
                facing = facing,
                isMoving = true,
                skinTone = skinTone,
                hairStyle = hairStyle,
                hairColor = hairColor,
                outfitStyle = outfitStyle,
                outfitColor = outfitColor,
                shopState = if (hasBag) NpcShopState.CARRYING_BAG else NpcShopState.WALKING,
                carryingBag = hasBag,
                bagColorHex = lastBoughtStop?.bagColorHex ?: "#D49B54",
                activityText = if (hasBag) "${lastBoughtStop?.shopTitle}'dan dönüyor (${lastBoughtStop?.boughtText})" else defaultActivityText,
                currentShopId = lastBoughtStop?.shopId,
                currentShopTitle = lastBoughtStop?.shopTitle,
                tipText = lastBoughtStop?.tipText ?: defaultTipText
            )
        }
        t -= walkDur
    }

    val fallback = waypoints.first()
    return FerryResidentSnapshot(
        id = id, name = name, x = fallback.first, z = fallback.second, facing = 0f, isMoving = false,
        skinTone = skinTone, hairStyle = hairStyle, hairColor = hairColor, outfitStyle = outfitStyle, outfitColor = outfitColor,
        activityText = defaultActivityText, tipText = defaultTipText
    )
}
