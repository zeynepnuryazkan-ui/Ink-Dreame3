package com.example.data.model

import kotlin.math.roundToLong

enum class LoyaltyTier(val label: String, val minPoints: Int, val discountPct: Int) {
    NEW("Yeni Müşteri", 0, 0),
    FAMILIAR("Tanıdık", 2, 10),
    REGULAR("Müdavim", 4, 15),
    FAMILY("Aileden", 7, 20)
}

data class ShopkeeperSpec(
    val id: String,
    val shopId: String,
    val shopTitle: String,
    val name: String,
    val roleLabel: String,
    val districtLabel: String,
    val ferryRoute: FerryRoute?, // null = Kadıköy–Moda
    val x: Float,
    val z: Float,
    val facing: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String,
    val apronColorHex: String,
    val genderFrame: String,
    val facialHair: String,
    val greeting: String,
    val gossipTip: String,
    val specialTreatName: String,
    val specialTreatHunger: Int,
    val specialTreatEnergy: Int,
    val specialTreatInspiration: Int
)

fun shopkeeperLoyaltyTier(points: Int): LoyaltyTier = when {
    points >= LoyaltyTier.FAMILY.minPoints -> LoyaltyTier.FAMILY
    points >= LoyaltyTier.REGULAR.minPoints -> LoyaltyTier.REGULAR
    points >= LoyaltyTier.FAMILIAR.minPoints -> LoyaltyTier.FAMILIAR
    else -> LoyaltyTier.NEW
}

fun nextLoyaltyThreshold(points: Int): Int? = when {
    points < LoyaltyTier.FAMILIAR.minPoints -> LoyaltyTier.FAMILIAR.minPoints
    points < LoyaltyTier.REGULAR.minPoints -> LoyaltyTier.REGULAR.minPoints
    points < LoyaltyTier.FAMILY.minPoints -> LoyaltyTier.FAMILY.minPoints
    else -> null
}

fun discountedShopPrice(basePrice: Long, discountPct: Int): Long {
    if (discountPct <= 0) return basePrice
    return ((basePrice * (100 - discountPct)).toDouble() / 100.0).roundToLong().coerceAtLeast(1L)
}

val ALL_SHOPKEEPERS: List<ShopkeeperSpec> = listOf(
    ShopkeeperSpec(
        id = "keeper_moda",
        shopId = "moda_bakkal",
        shopTitle = DistrictVenue.BAKKAL.title,
        name = "Rıza Amca",
        roleLabel = "Moda Bakkalı",
        districtLabel = DistrictVenue.BAKKAL.districtLabel,
        ferryRoute = null,
        x = 11.3f,
        z = 19.6f,
        facing = 0f,
        skinTone = "#D9AE8C",
        hairStyle = "SHORT",
        hairColor = "#8C8C8C",
        outfitStyle = "SWEATER",
        outfitColor = "#4B5D6B",
        apronColorHex = "#2E8B57",
        genderFrame = "MASCULINE",
        facialHair = "MUSTACHE",
        greeting = "Hoş geldin evladım! Sabah ekmeği sıcak, çay yeni demlendi.",
        gossipTip = "Sahil parkında akşamüstü defterini açanlar hep güzel bir cümleyle dönüyor.",
        specialTreatName = "İnce Belli Tavşankanı Çay",
        specialTreatHunger = 10,
        specialTreatEnergy = 24,
        specialTreatInspiration = 16
    ),
    ShopkeeperSpec(
        id = "keeper_karakoy",
        shopId = "karakoy_bakkal",
        shopTitle = "Karaköy Köşe Bakkalı",
        name = "Hayri Usta",
        roleLabel = "Köşe Bakkalı",
        districtLabel = "Karaköy & Galata",
        ferryRoute = FerryRoute.KARAKOY,
        x = -1.2f,
        z = 63.3f,
        facing = 3.14f,
        skinTone = "#D7A983",
        hairStyle = "SHORT",
        hairColor = "#6F6A66",
        outfitStyle = "CARDIGAN_LAYER",
        outfitColor = "#5B4A3C",
        apronColorHex = "#2E8B57",
        genderFrame = "MASCULINE",
        facialHair = "MUSTACHE",
        greeting = "İskeleden yeni mi indin? Fırından tereyağlı kruvasan taze çıktı!",
        gossipTip = "Kamondo merdivenlerini çıkarken üst sokaktaki sahafa mutlaka uğra, eski baskılar var.",
        specialTreatName = "Sıcak Karaköy Poğaçası",
        specialTreatHunger = 24,
        specialTreatEnergy = 18,
        specialTreatInspiration = 14
    ),
    ShopkeeperSpec(
        id = "keeper_besiktas",
        shopId = "besiktas_bakkal",
        shopTitle = "Beşiktaş Köşe Bakkalı",
        name = "Sema Teyze",
        roleLabel = "Mahalle Esnafı",
        districtLabel = "Beşiktaş Çarşı",
        ferryRoute = FerryRoute.BESIKTAS,
        x = 27.7f,
        z = 63.4f,
        facing = 3.14f,
        skinTone = "#E4BC99",
        hairStyle = "BUN",
        hairColor = "#5E4335",
        outfitStyle = "CARDIGAN_LAYER",
        outfitColor = "#8C4C5B",
        apronColorHex = "#3E8E5A",
        genderFrame = "FEMININE",
        facialHair = "NONE",
        greeting = "Gel bakalım canım, susamlı simitlerin en çıtırlarını senin için ayırdım!",
        gossipTip = "Çınarların altındaki çay bahçesinde sabahları yazarlar toplanıyor, kulak misafiri ol.",
        specialTreatName = "Taze Susamlı Simit",
        specialTreatHunger = 22,
        specialTreatEnergy = 16,
        specialTreatInspiration = 12
    ),
    ShopkeeperSpec(
        id = "keeper_uskudar",
        shopId = "uskudar_bakkal",
        shopTitle = "Salacak Bakkal & Manav",
        name = "Kâmil Amca",
        roleLabel = "Salacak Bakkalı",
        districtLabel = "Üsküdar & Salacak",
        ferryRoute = FerryRoute.USKUDAR,
        x = -5.5f,
        z = 62.8f,
        facing = 3.14f,
        skinTone = "#CFA17C",
        hairStyle = "SHORT",
        hairColor = "#A3A09A",
        outfitStyle = "VEST",
        outfitColor = "#3B4A58",
        apronColorHex = "#2A7A58",
        genderFrame = "MASCULINE",
        facialHair = "MUSTACHE",
        greeting = "Selamün aleyküm komşu! Kız Kulesi’ne karşı çay içmek istersen harman hazır.",
        gossipTip = "Gün batımında Salacak sahilinden bakınca hikâyenin sonu kendiliğinden gelir.",
        specialTreatName = "Salacak Semaver Çayı",
        specialTreatHunger = 8,
        specialTreatEnergy = 26,
        specialTreatInspiration = 20
    ),
    ShopkeeperSpec(
        id = "keeper_eminonu",
        shopId = "eminonu_bakkal",
        shopTitle = "Eminönü Çarşı Bakkalı",
        name = "Nuri Efendi",
        roleLabel = "Çarşı Esnafı",
        districtLabel = "Eminönü & Sirkeci",
        ferryRoute = FerryRoute.EMINONU,
        x = -42.9f,
        z = 62.8f,
        facing = 3.14f,
        skinTone = "#C99870",
        hairStyle = "SHORT",
        hairColor = "#4C443D",
        outfitStyle = "VEST",
        outfitColor = "#5E3D28",
        apronColorHex = "#D4882A",
        genderFrame = "MASCULINE",
        facialHair = "BEARD",
        greeting = "Buyurun efendim! Yeni çekilmiş Türk kahvesi ve güllü lokum taze geldi.",
        gossipTip = "Çarşının arka sokaklarında eski matbaacıların anıları hâlâ konuşuluyor.",
        specialTreatName = "Güllü Lokum & Kahve",
        specialTreatHunger = 16,
        specialTreatEnergy = 24,
        specialTreatInspiration = 18
    ),
    ShopkeeperSpec(
        id = "keeper_adalar",
        shopId = "adalar_bakkal",
        shopTitle = "Büyükada Bakkalı",
        name = "Eleni Hanım",
        roleLabel = "Ada Marketçisi",
        districtLabel = "Büyükada",
        ferryRoute = FerryRoute.ADALAR,
        x = 46.9f,
        z = 46.6f,
        facing = 3.14f,
        skinTone = "#EAC5A8",
        hairStyle = "BOB",
        hairColor = "#6B4F3B",
        outfitStyle = "DRESS_TOP",
        outfitColor = "#3B7A8C",
        apronColorHex = "#F2EDE1",
        genderFrame = "FEMININE",
        facialHair = "NONE",
        greeting = "Kalimera! Ev yapımı naneli limonatam buz gibi, ada esintisine birebir.",
        gossipTip = "Saat kulesinin arkasındaki sessiz yokuşta yazılan sayfalar hep bambaşka olur.",
        specialTreatName = "Naneli Ada Limonata",
        specialTreatHunger = 12,
        specialTreatEnergy = 28,
        specialTreatInspiration = 16
    )
)

fun modaShopkeeper(): ShopkeeperSpec = ALL_SHOPKEEPERS.first { it.ferryRoute == null }

fun shopkeepersForFerryRoute(route: FerryRoute): List<ShopkeeperSpec> =
    ALL_SHOPKEEPERS.filter { it.ferryRoute == route }

fun shopkeeperForShopId(shopId: String): ShopkeeperSpec? =
    ALL_SHOPKEEPERS.firstOrNull { it.shopId == shopId }
