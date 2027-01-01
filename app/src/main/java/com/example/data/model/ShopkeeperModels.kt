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
    val ferryRoute: FerryRoute?, // null = Kadıköy–Moda (or foreignRoute != null)
    val foreignRoute: InternationalTrainRoute? = null,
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
    ),
    // --- International Train Destinations ---
    ShopkeeperSpec(
        id = "keeper_sofia",
        shopId = "sofia_bakery",
        shopTitle = "Vitoşa Börek & Pastanesi",
        name = "Bay Georgi",
        roleLabel = "Balkan Fırıncısı",
        districtLabel = "Sofya & Bükreş",
        ferryRoute = null,
        foreignRoute = InternationalTrainRoute.SOFIA_BUCHAREST,
        x = -16.4f,
        z = -71.7f,
        facing = 0f,
        skinTone = "#DFB594",
        hairStyle = "SHORT",
        hairColor = "#5E5248",
        outfitStyle = "CARDIGAN_LAYER",
        outfitColor = "#5E4B3B",
        apronColorHex = "#3E6B5C",
        genderFrame = "MASCULINE",
        facialHair = "MUSTACHE",
        greeting = "Dobre doşli! Fırından sıcak banitsa ve tatlı boza yeni çıktı.",
        gossipTip = "Sarı Tuğlalı Kemer’den geçip sanat galerisine bakarsan gün batımı ışığı harika!",
        specialTreatName = "Sıcak Banitsa & Boza",
        specialTreatHunger = 26,
        specialTreatEnergy = 18,
        specialTreatInspiration = 14
    ),
    ShopkeeperSpec(
        id = "keeper_vienna",
        shopId = "vienna_bakery",
        shopTitle = "Kaffeehaus Strudel Evi",
        name = "Frau Klara",
        roleLabel = "Kaffeehaus Ustası",
        districtLabel = "Viyana & Budapeşte",
        ferryRoute = null,
        foreignRoute = InternationalTrainRoute.VIENNA_BUDAPEST,
        x = -16.4f,
        z = -71.7f,
        facing = 0f,
        skinTone = "#ECD0BA",
        hairStyle = "BUN",
        hairColor = "#7A6A5B",
        outfitStyle = "CARDIGAN_LAYER",
        outfitColor = "#3B4A58",
        apronColorHex = "#7C3E4F",
        genderFrame = "FEMININE",
        facialHair = "NONE",
        greeting = "Grüß Gott! Tarçınlı elmalı strudel tam kıvamında, buyur otur.",
        gossipTip = "Café Central’in köşe masasında oturan şairlerin notları hep en iyi bölümleri çıkarır.",
        specialTreatName = "Elmalı Strudel & Melange",
        specialTreatHunger = 24,
        specialTreatEnergy = 22,
        specialTreatInspiration = 18
    ),
    ShopkeeperSpec(
        id = "keeper_paris",
        shopId = "paris_bakery",
        shopTitle = "Boulangerie & Patisserie",
        name = "Monsieur Henri",
        roleLabel = "Boulangerie Ustası",
        districtLabel = "Paris & Milano",
        ferryRoute = null,
        foreignRoute = InternationalTrainRoute.PARIS_MILAN,
        x = -16.4f,
        z = -71.7f,
        facing = 0f,
        skinTone = "#E7C5A8",
        hairStyle = "SHORT",
        hairColor = "#8E847C",
        outfitStyle = "SWEATER",
        outfitColor = "#2E3A48",
        apronColorHex = "#F2EDE1",
        genderFrame = "MASCULINE",
        facialHair = "MUSTACHE",
        greeting = "Bonjour mon ami! Tereyağlı kruvasanların kokusu bütün bulvara yayıldı.",
        gossipTip = "Kemerden arka sokağa geçince kitapçıda eski Fransız romanlarının ilk baskılarını bulabilirsin.",
        specialTreatName = "Sıcak Kruvasan & Café au Lait",
        specialTreatHunger = 26,
        specialTreatEnergy = 20,
        specialTreatInspiration = 20
    ),
    ShopkeeperSpec(
        id = "keeper_tbilisi",
        shopId = "tbilisi_bakery",
        shopTitle = "Kafkas Fırını & Çarşısı",
        name = "Nino Teyze",
        roleLabel = "Kafkas Fırıncısı",
        districtLabel = "Tiflis & Bakü",
        ferryRoute = null,
        foreignRoute = InternationalTrainRoute.TBILISI_BAKU,
        x = -16.4f,
        z = -71.7f,
        facing = 0f,
        skinTone = "#DDA982",
        hairStyle = "BUN",
        hairColor = "#3B2820",
        outfitStyle = "DRESS_TOP",
        outfitColor = "#6E3538",
        apronColorHex = "#D4882A",
        genderFrame = "FEMININE",
        facialHair = "NONE",
        greeting = "Gamarcoba canım! Tandır ekmeği ve sıcak haçapuri seni bekliyor.",
        gossipTip = "Eski balkonlu sokaklardan yukarı çıkınca rüzgâr bile hikâye fısıldar.",
        specialTreatName = "Sıcak Haçapuri & Demli Çay",
        specialTreatHunger = 30,
        specialTreatEnergy = 22,
        specialTreatInspiration = 16
    )
)

fun modaShopkeeper(): ShopkeeperSpec = ALL_SHOPKEEPERS.first { it.ferryRoute == null && it.foreignRoute == null }

fun shopkeepersForFerryRoute(route: FerryRoute): List<ShopkeeperSpec> =
    ALL_SHOPKEEPERS.filter { it.ferryRoute == route }

fun shopkeepersForForeignRoute(route: InternationalTrainRoute): List<ShopkeeperSpec> =
    ALL_SHOPKEEPERS.filter { it.foreignRoute == route }

fun shopkeeperForShopId(shopId: String): ShopkeeperSpec? =
    ALL_SHOPKEEPERS.firstOrNull { it.shopId == shopId }

fun productsForForeignShopkeeper(keeper: ShopkeeperSpec): List<ShopProduct> = when (keeper.foreignRoute) {
    InternationalTrainRoute.SOFIA_BUCHAREST -> listOf(
        ShopProduct("sofia_banitsa", "Sıcak Peynirli Banitsa", "Çıtır yufkalı Balkan böreği", 42L, InventoryCategory.MEAL, hungerGain = 34, energyGain = 16, inspirationGain = 10, icon = ShopProductIcon.SPECIALTY),
        ShopProduct("sofia_boza", "Geleneksel Boza & Leblebi", "Tarçınlı koyu Balkan bozası", 28L, InventoryCategory.MEAL, hungerGain = 16, energyGain = 18, funGain = 10, icon = ShopProductIcon.TEA),
        ShopProduct("sofia_cheese", "Balkan Koyun Peyniri", "Taze köy ekmeği eşliğinde", 54L, InventoryCategory.MEAL, hungerGain = 32, energyGain = 14, icon = ShopProductIcon.MILK),
        ShopProduct("sofia_rose_lokum", "Gül Aromalı Lokum", "Sofya gül vadisinden seçme kutu", 64L, InventoryCategory.GIFT, funGain = 18, inspirationGain = 14, icon = ShopProductIcon.SNACK),
        ShopProduct("sofia_fruit", "Mevsim Erik & Elma", "Taze dağ meyvesi kesesi", 38L, InventoryCategory.MEAL, hungerGain = 20, energyGain = 16, icon = ShopProductIcon.FRUIT),
        ShopProduct("sofia_notebook", "Sarı Tuğla Cep Defteri", "Balkan yolculuğu notları için", 48L, InventoryCategory.GIFT, inspirationGain = 18, funGain = 8, icon = ShopProductIcon.NOTEBOOK)
    )
    InternationalTrainRoute.VIENNA_BUDAPEST -> listOf(
        ShopProduct("vienna_strudel", "Sıcak Elmalı Strudel", "Tarçınlı klasik Viyana tatlısı", 56L, InventoryCategory.MEAL, hungerGain = 32, energyGain = 20, inspirationGain = 14, icon = ShopProductIcon.SPECIALTY),
        ShopProduct("vienna_melange", "Viyana Melange Kahve", "Kadife süt köpüklü kafe klasiği", 48L, InventoryCategory.MEAL, energyGain = 28, inspirationGain = 16, icon = ShopProductIcon.TEA),
        ShopProduct("vienna_brezel", "Tereyağlı Taze Brezel", "Fırından sıcak tuzlu simit", 32L, InventoryCategory.MEAL, hungerGain = 26, energyGain = 12, icon = ShopProductIcon.BREAD),
        ShopProduct("vienna_sacher", "Sacher Çikolata Dilimi", "Kayısı reçelli özel pasta", 72L, InventoryCategory.GIFT, hungerGain = 24, funGain = 22, inspirationGain = 10, icon = ShopProductIcon.SNACK),
        ShopProduct("vienna_berries", "Tuna Orman Meyveleri", "Yaban mersini ve frambuaz", 52L, InventoryCategory.MEAL, hungerGain = 18, energyGain = 18, icon = ShopProductIcon.FRUIT),
        ShopProduct("vienna_notebook", "Nota Çizgili Defter", "Kafe masası için zarif defter", 58L, InventoryCategory.GIFT, inspirationGain = 22, funGain = 8, icon = ShopProductIcon.NOTEBOOK)
    )
    InternationalTrainRoute.PARIS_MILAN -> listOf(
        ShopProduct("paris_croissant", "Tereyağlı Sıcak Kruvasan", "Altın çıtır katmanlı sabah klasiği", 48L, InventoryCategory.MEAL, hungerGain = 32, energyGain = 18, inspirationGain = 16, icon = ShopProductIcon.SPECIALTY),
        ShopProduct("paris_baguette", "Baguette & Brie Peyniri", "Piknik sepeti için taze ikili", 62L, InventoryCategory.MEAL, hungerGain = 38, energyGain = 16, icon = ShopProductIcon.BREAD),
        ShopProduct("paris_espresso", "Milano Espresso Çekirdeği", "Yoğun aromalı kavrulmuş kahve", 54L, InventoryCategory.MEAL, energyGain = 30, inspirationGain = 18, icon = ShopProductIcon.TEA),
        ShopProduct("paris_macaron", "Renkli Makaron Kutusu", "Antep fıstıklı ve frambuazlı seçki", 78L, InventoryCategory.GIFT, funGain = 24, inspirationGain = 14, icon = ShopProductIcon.SNACK),
        ShopProduct("paris_strawberries", "Taze Çilek & Üzüm", "Pazar tezgâhından günlük seçki", 46L, InventoryCategory.MEAL, hungerGain = 20, energyGain = 16, icon = ShopProductIcon.FRUIT),
        ShopProduct("paris_notebook", "Sol Yaka Eskiz Defteri", "Sen Nehri kıyısında yazmak için", 60L, InventoryCategory.GIFT, inspirationGain = 24, funGain = 10, icon = ShopProductIcon.NOTEBOOK)
    )
    InternationalTrainRoute.TBILISI_BAKU -> listOf(
        ShopProduct("tbilisi_khachapuri", "Sıcak Peynirli Haçapuri", "Tereyağlı geleneksel Gürcü ekmeği", 50L, InventoryCategory.MEAL, hungerGain = 40, energyGain = 20, inspirationGain = 12, icon = ShopProductIcon.SPECIALTY),
        ShopProduct("tbilisi_tea", "Azerbaycan Kekikli Çay", "İnce belli bardakta sıcak harman", 36L, InventoryCategory.MEAL, energyGain = 24, inspirationGain = 18, icon = ShopProductIcon.TEA),
        ShopProduct("tbilisi_tonis", "Taze Tandır Ekmeği", "Kömür ateşinde sıcak pişmiş", 26L, InventoryCategory.MEAL, hungerGain = 28, energyGain = 12, icon = ShopProductIcon.BREAD),
        ShopProduct("tbilisi_churchkhela", "Cevizli Çurçhela", "Doğal üzüm şıralı enerji tatlısı", 44L, InventoryCategory.GIFT, hungerGain = 22, funGain = 16, icon = ShopProductIcon.SNACK),
        ShopProduct("tbilisi_pomegranate", "Taze Nar & İncir", "Kafkas bahçelerinden seçme meyve", 42L, InventoryCategory.MEAL, hungerGain = 20, energyGain = 18, icon = ShopProductIcon.FRUIT),
        ShopProduct("tbilisi_notebook", "Balkon Seyahat Defteri", "Tiflis akşamları için ciltli defter", 52L, InventoryCategory.GIFT, inspirationGain = 20, funGain = 8, icon = ShopProductIcon.NOTEBOOK)
    )
    null -> modaBakkalProducts()
}
