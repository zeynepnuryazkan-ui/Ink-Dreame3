package com.example.data.model

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Walkable international destination venue model — mirrors [FerryDistrictSpot] so all 4
 * express-train cities (Sofya & Bükreş, Viyana & Budapeşte, Paris & Milano, Tiflis & Bakü)
 * share a single source of truth for 3D rendering, solid collision, ray-picking, mini-map,
 * door prompts, discovery rewards, and strolling locals.
 */
data class ForeignDistrictSpot(
    val id: String,
    val route: InternationalTrainRoute,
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
    val giftRefKey: String? = null,
    val giftTitle: String? = null,
    val artRefKey: String? = null,
    val artTitle: String? = null,
    val discoveryInspiration: Int = 14,
    val discoveryReputation: Int = 6
)

private data class ForeignResidentSpec(
    val id: String,
    val name: String,
    val route: InternationalTrainRoute,
    val waypoints: List<Pair<Float, Float>>,
    val speed: Float,
    val phaseOffset: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String
)

private data class CountryPaletteSpec(
    val route: InternationalTrainRoute,
    val cityShort: String,
    val code: String,
    val bakeryTitle: String,
    val bakeryShort: String,
    val bakerySub: String,
    val bakeryDesc: String,
    val bakeryEatLabel: String,
    val bakeryEatCost: Long,
    val bakeryGiftLabel: String,
    val bakeryGiftCost: Long,
    val bakeryGiftKey: String,
    val bakeryGiftTitle: String,
    val cafeDesc: String,
    val passageTitle: String,
    val passageShort: String,
    val passageSub: String,
    val passageDesc: String,
    val passageAction: String,
    val shopTitle: String,
    val shopShort: String,
    val shopSub: String,
    val shopDesc: String,
    val shopGiftLabel: String,
    val shopGiftCost: Long,
    val shopGiftKey: String,
    val shopGiftTitle: String,
    val bookstoreTitle: String,
    val bookstoreShort: String,
    val bookstoreSub: String,
    val bookstoreDesc: String,
    val galleryTitle: String,
    val galleryShort: String,
    val gallerySub: String,
    val galleryDesc: String,
    val galleryArtLabel: String,
    val galleryArtCost: Long,
    val galleryArtKey: String,
    val galleryArtTitle: String,
    val landmarkDesc: String,
    val wallHex: String,
    val roofHex: String,
    val secondaryRoofHex: String,
    val awningHex: String
)

private val COUNTRY_SPECS = listOf(
    CountryPaletteSpec(
        route = InternationalTrainRoute.SOFIA_BUCHAREST,
        cityShort = "Sofya",
        code = "sofia",
        bakeryTitle = "Vitoşa Börek & Pastanesi",
        bakeryShort = "Fırın",
        bakerySub = "Banitsa, sıcak boza & Balkan kurabiyesi",
        bakeryDesc = "Sarı tuğlalı sokağın fırınında taze banitsa ve tatlı papanasi tadabilir, sevdiklerine hediye paketi alabilirsin.",
        bakeryEatLabel = "Banitsa & Sıcak Kahve",
        bakeryEatCost = 48L,
        bakeryGiftLabel = "Balkan Tatlı Kutusu Al",
        bakeryGiftCost = 145L,
        bakeryGiftKey = "gift_balkan_pastry_box",
        bakeryGiftTitle = "Sofya Tatlı Kutusu",
        cafeDesc = "Neo-Gotik vitraylı Caru' cu Bere terasında Balkan kahvesi eşliğinde sakin notlar alabilirsin.",
        passageTitle = "Sarı Tuğlalı Kemer Geçidi",
        passageShort = "Kemer",
        passageSub = "İçinden yürüyerek arka kültür meydanına geç",
        passageDesc = "İstasyon meydanını Nevski ve sanat galerisine bağlayan geniş tarihi kemer. Doğrudan yürüyüp geçebilirsin.",
        passageAction = "Kemer Altında Not Al",
        shopTitle = "Balkan Plak & Gül Atölyesi",
        shopShort = "Atölye",
        shopSub = "Bulgar gül yağı, plak & el yapımı defter",
        shopDesc = "Eski caz plaklarını dinleyip eğlenebilir, Bulgar gülü esanslı özel yazar hediyesi alabilirsin.",
        shopGiftLabel = "Gül Yağlı Defter Seti Al",
        shopGiftCost = 195L,
        shopGiftKey = "gift_bulgarian_rose_set",
        shopGiftTitle = "Bulgar Gül & Defter Seti",
        bookstoreTitle = "Cărturești Sahaf & Kitapçı",
        bookstoreShort = "Kitapçı",
        bookstoreSub = "Uluslararası seçki & oyuncu kitapları",
        bookstoreDesc = "Ahşap balkonlu aydınlık kitapçıda ortak vitrindeki eserleri inceleyip satın alabilirsin.",
        galleryTitle = "Balkan Çağdaş Sanat Galerisi",
        galleryShort = "Galeri",
        gallerySub = "Bükreş & Sofya suluboya koleksiyonu",
        galleryDesc = "Sarı meydan ışıklarını yansıtan sergiyi gezerek ilham toplayabilir veya evine özgün baskı alabilirsin.",
        galleryArtLabel = "Balkan Baskısı Al",
        galleryArtCost = 360L,
        galleryArtKey = "art_sofia_print",
        galleryArtTitle = "Sofya Altın Kubbe Baskısı",
        landmarkDesc = "Altın kubbeleri ve tarihi Zafer Takı ile Balkan başkentlerinin kalbi. Gözlem notu ekleyip ilk ziyaret ödülü kazan.",
        wallHex = "#E4D3B8",
        roofHex = "#B55238",
        secondaryRoofHex = "#3E6B5C",
        awningHex = "#3E6B5C"
    ),
    CountryPaletteSpec(
        route = InternationalTrainRoute.VIENNA_BUDAPEST,
        cityShort = "Viyana",
        code = "vienna",
        bakeryTitle = "Kaffeehaus Strudel Evi",
        bakeryShort = "Strudel",
        bakerySub = "Elmalı strudel, Sacher dilimi & melange",
        bakeryDesc = "İmparatorluk fırınında sıcak tarçınlı strudel yiyebilir ya da şık Sacher kutusunu çantana ekleyebilirsin.",
        bakeryEatLabel = "Strudel & Melange",
        bakeryEatCost = 62L,
        bakeryGiftLabel = "Sacher Hediye Kutusu Al",
        bakeryGiftCost = 185L,
        bakeryGiftKey = "gift_vienna_sacher_box",
        bakeryGiftTitle = "Viyana Sacher Kutusu",
        cafeDesc = "Mermer masalı ve kristal avizeli Café Central'da psikolojik derinlikli bölümler kaleme al.",
        passageTitle = "Ringstrasse Revaklı Geçidi",
        passageShort = "Geçit",
        passageSub = "İstasyon önünden Opera meydanına açık yol",
        passageDesc = "Bakır tonlu sütunların altından yürüyerek Opera, kitapçı ve galeri bulvarına geç.",
        passageAction = "Revak Altında Dinlen",
        shopTitle = "Tuna Nota & Plak Butiği",
        shopShort = "Müzik",
        shopSub = "Klasik plaklar, nota defteri & dolma kalem",
        shopDesc = "Viyana valsleri ve oda müziği eşliğinde keyiflen, koleksiyonluk nota defteri satın al.",
        shopGiftLabel = "İmparatorluk Dolma Kalemi Al",
        shopGiftCost = 240L,
        shopGiftKey = "gift_vienna_fountain_pen",
        shopGiftTitle = "Viyana Dolma Kalem Seti",
        bookstoreTitle = "Donau Edebiyat Kitabevi",
        bookstoreShort = "Kitabevi",
        bookstoreSub = "Orta Avrupa klasikleri & ortak vitrin",
        bookstoreDesc = "Tuna kıyısındaki zarif kitabevinde diğer yazarların kitaplarına ulaşabilirsin.",
        galleryTitle = "Belvedere Sanat Salonu",
        galleryShort = "Galeri",
        gallerySub = "Altın varaklı modern & klasik sergiler",
        galleryDesc = "Viyana Seçkisi sergilerinde derin ilham yakala ve evinin duvarı için altın varak baskı al.",
        galleryArtLabel = "Belvedere Baskısı Al",
        galleryArtCost = 420L,
        galleryArtKey = "art_vienna_gold_print",
        galleryArtTitle = "Viyana Altın Varak Baskısı",
        landmarkDesc = "Viyana Devlet Operası sütunları ve Balıkçı Tabyası terasından Orta Avrupa notları tut.",
        wallHex = "#EEE7D7",
        roofHex = "#3E7F70",
        secondaryRoofHex = "#8E5C3E",
        awningHex = "#8E5C3E"
    ),
    CountryPaletteSpec(
        route = InternationalTrainRoute.PARIS_MILAN,
        cityShort = "Paris",
        code = "paris",
        bakeryTitle = "Boulangerie Saint-Germain",
        bakeryShort = "Fırın",
        bakerySub = "Taze kruvasan, makaron & café au lait",
        bakeryDesc = "Kaldırıma taşan tereyağlı kruvasan kokuları eşliğinde karnını doyur, renkli makaron kutusu al.",
        bakeryEatLabel = "Kruvasan & Café au Lait",
        bakeryEatCost = 75L,
        bakeryGiftLabel = "Paris Makaron Kutusu Al",
        bakeryGiftCost = 220L,
        bakeryGiftKey = "gift_paris_macaron_box",
        bakeryGiftTitle = "Paris Makaron Kutusu",
        cafeDesc = "Café de Flore'un hasır sandalyelerinde Paris ve Milano gözlemlerini ölümsüzleştir.",
        passageTitle = "Passage des Arts Kemeri",
        passageShort = "Pasaj",
        passageSub = "İçinden doğrudan Eyfel Meydanı'na yürü",
        passageDesc = "Demir işlemeli cam pasajın altından yürüyüp Seine kitapçılarına ve Eyfel önüne çık.",
        passageAction = "Pasajda Işık Yakala",
        shopTitle = "Bouquiniste & Chanson Plakçısı",
        shopShort = "Plakçı",
        shopSub = "Fransız chanson plakları & deri cep defteri",
        shopDesc = "Eski plakları çevirip moral kazan, şık bir Paris keten defterini çantana ekle.",
        shopGiftLabel = "Saint-Germain Defter Al",
        shopGiftCost = 260L,
        shopGiftKey = "gift_paris_linen_journal",
        shopGiftTitle = "Paris Keten Kaplı Defter",
        bookstoreTitle = "Shakespeare & Co. Sahaf",
        bookstoreShort = "Sahaf",
        bookstoreSub = "İngilizce, Fransızca & oyuncu kitapları",
        bookstoreDesc = "Dar raflar ve yüksek tavanlar arasında diğer oyuncuların yayınladığı kitapları keşfet.",
        galleryTitle = "Orsay & Milano Galeri",
        galleryShort = "Galeri",
        gallerySub = "Empresyonist tablolar & tasarım afişleri",
        galleryDesc = "Işığın ve rengin peşinde sergiyi gez, Şark Ekspresi ruhunu yansıtan afiş baskısı al.",
        galleryArtLabel = "Paris Sergi Baskısı Al",
        galleryArtCost = 490L,
        galleryArtKey = "art_paris_impression_print",
        galleryArtTitle = "Paris Seine Işığı Baskısı",
        landmarkDesc = "Parlayan Eyfel silüeti ve Seine kıyısındaki kitapçılar seni bekliyor. İlk keşif bonusunu kap.",
        wallHex = "#ECE7DC",
        roofHex = "#3C424F",
        secondaryRoofHex = "#245C46",
        awningHex = "#7C3E4F"
    ),
    CountryPaletteSpec(
        route = InternationalTrainRoute.TBILISI_BAKU,
        cityShort = "Tiflis",
        code = "tbilisi",
        bakeryTitle = "Haçapuri & Baklava Fırını",
        bakeryShort = "Fırın",
        bakerySub = "Sıcak haçapuri, nar çayı & cevizli tatlı",
        bakeryDesc = "Taş fırından yeni çıkmış haçapuri ile enerji topla, Kafkas lokumu ve çay paketi satın al.",
        bakeryEatLabel = "Haçapuri & Nar Çayı",
        bakeryEatCost = 52L,
        bakeryGiftLabel = "Kafkas İkram Kutusu Al",
        bakeryGiftCost = 155L,
        bakeryGiftKey = "gift_caucasus_tea_box",
        bakeryGiftTitle = "Tiflis & Bakü Çay Kutusu",
        cafeDesc = "Oymalı turkuaz balkonlu Café Littera'da Puşkin ve Dumas'ın izinden satırlar yaz.",
        passageTitle = "Turkuaz Balkonlu Kervan Kemeri",
        passageShort = "Kemer",
        passageSub = "İstasyon önünden Narikala Meydanı'na yürü",
        passageDesc = "Kafkas taşından oyma kemerin içinden yürüyüp Kura kıyısındaki kaleye ve galeriye ulaş.",
        passageAction = "Kemerden Meydanı İzle",
        shopTitle = "İpek Yolu Halı & Plak Evi",
        shopShort = "Çarşı",
        shopSub = "Muğam plakları, bakır fincan & hediyelik",
        shopDesc = "Hazar ezgileriyle ruhunu tazele, el işi Kafkas çay bardağı setini çantana ekle.",
        shopGiftLabel = "Bakır Çay Takımı Al",
        shopGiftCost = 210L,
        shopGiftKey = "gift_baku_armudu_set",
        shopGiftTitle = "Bakü Armudu Çay Seti",
        bookstoreTitle = "Kafkas Yazarlar Sahafı",
        bookstoreShort = "Sahaf",
        bookstoreSub = "Şiir, seyahatname & ortak kitap vitrini",
        bookstoreDesc = "Tiflis'in tarihi sokağındaki sahafta diğer yazarların yayınladığı eserleri incele.",
        galleryTitle = "Kura & Hazar Sanat Evi",
        galleryShort = "Galeri",
        gallerySub = "Minyatür, yağlıboya & modern Kafkas sanatı",
        galleryDesc = "Sıcak toprak tonlu eserleri gezerek ilham kazan, evin için özgün bir tablo baskısı al.",
        galleryArtLabel = "Kafkas Tablo Baskısı Al",
        galleryArtCost = 380L,
        galleryArtKey = "art_tbilisi_caucasus_print",
        galleryArtTitle = "Tiflis Balkonları Baskısı",
        landmarkDesc = "Narikala Kalesi burçları, kükürt hamamları ve Bakü Kız Kulesi manzarasıyla ilham dolu bir meydan.",
        wallHex = "#EEE1CC",
        roofHex = "#A94F35",
        secondaryRoofHex = "#2F6E7E",
        awningHex = "#2F6E7E"
    )
)

val FOREIGN_DISTRICT_SPOTS: List<ForeignDistrictSpot> = COUNTRY_SPECS.flatMap { spec ->
    val r = spec.route
    listOf(
        // Front row (facing +Z toward station platform at z = -69.5)
        ForeignDistrictSpot(
            id = "${spec.code}_bakery",
            route = r,
            title = spec.bakeryTitle,
            shortLabel = spec.bakeryShort,
            subtitle = spec.bakerySub,
            description = spec.bakeryDesc,
            category = FerrySpotCategory.BAKERY,
            x = -17.8f, z = -74.5f, width = 4.4f, depth = 4.0f, height = 3.6f,
            doorX = -17.8f, doorZ = -71.3f,
            roofHex = spec.secondaryRoofHex, wallHex = spec.wallHex, awningHex = spec.awningHex,
            primaryActionLabel = spec.bakeryEatLabel,
            secondaryActionLabel = spec.bakeryGiftLabel,
            primaryCost = spec.bakeryEatCost, secondaryCost = spec.bakeryGiftCost,
            giftRefKey = spec.bakeryGiftKey, giftTitle = spec.bakeryGiftTitle,
            discoveryInspiration = 10, discoveryReputation = 4
        ),
        ForeignDistrictSpot(
            id = "${spec.code}_cafe",
            route = r,
            title = r.literaryCafeName,
            shortLabel = "Kafe",
            subtitle = "${r.cafeTreatName} · Yazı masası",
            description = spec.cafeDesc,
            category = FerrySpotCategory.CAFE,
            x = -9.5f, z = -74.5f, width = 5.4f, depth = 4.2f, height = 4.4f,
            doorX = -9.5f, doorZ = -71.2f,
            roofHex = spec.roofHex, wallHex = spec.wallHex, awningHex = r.accentHex,
            primaryActionLabel = "Masada Yaz (${r.writingMultiplierLabel})",
            secondaryActionLabel = r.cafeTreatName,
            primaryCost = 0L, secondaryCost = r.cafeTreatPrice,
            discoveryInspiration = 14, discoveryReputation = 6
        ),
        ForeignDistrictSpot(
            id = "${spec.code}_passage",
            route = r,
            title = spec.passageTitle,
            shortLabel = spec.passageShort,
            subtitle = spec.passageSub,
            description = spec.passageDesc,
            category = FerrySpotCategory.STEPS,
            x = 0.0f, z = -74.5f, width = 4.8f, depth = 4.0f, height = 4.2f,
            doorX = 0.0f, doorZ = -71.8f,
            roofHex = spec.roofHex, wallHex = spec.wallHex,
            isWalkable = true,
            primaryActionLabel = spec.passageAction,
            discoveryInspiration = 15, discoveryReputation = 6
        ),
        ForeignDistrictSpot(
            id = "${spec.code}_publisher",
            route = r,
            title = r.publisherHouseName,
            shortLabel = "Yayınevi",
            subtitle = "${r.languageName} · Uluslararası Basım",
            description = "${r.cityTitle} edebiyat piyasasının önde gelen yayınevi. Taslağını doğrudan editörle görüşüp çeviri sözleşmesi imzalayabilirsin.",
            category = FerrySpotCategory.PUBLISHER,
            x = 9.5f, z = -74.5f, width = 5.6f, depth = 4.4f, height = 5.6f,
            doorX = 9.5f, doorZ = -71.1f,
            roofHex = spec.secondaryRoofHex, wallHex = "#F0EADF", awningHex = "#C99A4E",
            primaryActionLabel = "Editörle Görüş (Çeviri Teklifi)",
            discoveryInspiration = 12, discoveryReputation = 8
        ),
        ForeignDistrictSpot(
            id = "${spec.code}_shop",
            route = r,
            title = spec.shopTitle,
            shortLabel = spec.shopShort,
            subtitle = spec.shopSub,
            description = spec.shopDesc,
            category = FerrySpotCategory.MUSIC_SHOP,
            x = 17.8f, z = -74.5f, width = 4.4f, depth = 4.0f, height = 3.7f,
            doorX = 17.8f, doorZ = -71.3f,
            roofHex = "#4B3759", wallHex = spec.wallHex, awningHex = spec.awningHex,
            primaryActionLabel = "Plak Dinle (+Eğlence)",
            secondaryActionLabel = spec.shopGiftLabel,
            primaryCost = 0L, secondaryCost = spec.shopGiftCost,
            giftRefKey = spec.shopGiftKey, giftTitle = spec.shopGiftTitle,
            discoveryInspiration = 12, discoveryReputation = 5
        ),
        // Back row (facing +Z across the 3.4m wide cultural boulevard)
        ForeignDistrictSpot(
            id = "${spec.code}_bookstore",
            route = r,
            title = spec.bookstoreTitle,
            shortLabel = spec.bookstoreShort,
            subtitle = spec.bookstoreSub,
            description = spec.bookstoreDesc,
            category = FerrySpotCategory.BOOKSTORE,
            x = -14.8f, z = -82.4f, width = 4.8f, depth = 3.8f, height = 3.9f,
            doorX = -14.8f, doorZ = -79.2f,
            roofHex = "#2F6E7E", wallHex = spec.wallHex, awningHex = "#2F6E7E",
            primaryActionLabel = "Rafları Aç (Ortak Vitrin)",
            discoveryInspiration = 16, discoveryReputation = 7
        ),
        ForeignDistrictSpot(
            id = "${spec.code}_landmark",
            route = r,
            title = r.landmarkName,
            shortLabel = spec.cityShort,
            subtitle = r.secondLandmarkName,
            description = spec.landmarkDesc,
            category = FerrySpotCategory.LANDMARK,
            x = 0.0f, z = -82.2f, width = 6.2f, depth = 4.4f, height = 8.4f,
            doorX = 0.0f, doorZ = -78.6f,
            roofHex = spec.roofHex, wallHex = spec.wallHex,
            primaryActionLabel = "Gözlem Notu Turu",
            secondaryActionLabel = "Anı Fotoğrafı Çek (+İlham)",
            primaryCost = 0L, secondaryCost = 35L,
            discoveryInspiration = 24, discoveryReputation = 12
        ),
        ForeignDistrictSpot(
            id = "${spec.code}_gallery",
            route = r,
            title = spec.galleryTitle,
            shortLabel = spec.galleryShort,
            subtitle = spec.gallerySub,
            description = spec.galleryDesc,
            category = FerrySpotCategory.GALLERY,
            x = 14.8f, z = -82.4f, width = 4.8f, depth = 3.8f, height = 4.1f,
            doorX = 14.8f, doorZ = -79.2f,
            roofHex = "#7C3E4F", wallHex = "#F4EFE6", awningHex = spec.awningHex,
            primaryActionLabel = "Sergiyi Gez (+İlham)",
            secondaryActionLabel = spec.galleryArtLabel,
            primaryCost = 0L, secondaryCost = spec.galleryArtCost,
            artRefKey = spec.galleryArtKey, artTitle = spec.galleryArtTitle,
            discoveryInspiration = 18, discoveryReputation = 9
        )
    )
}

private val FOREIGN_RESIDENT_SPECS: List<ForeignResidentSpec> = listOf(
    // Sofia & Bucharest
    ForeignResidentSpec("fr_s1", "Elena", InternationalTrainRoute.SOFIA_BUCHAREST,
        listOf(-19.5f to -70.6f, 0.0f to -70.6f, 19.5f to -70.6f, 0.0f to -70.6f),
        1.15f, 0.0f, "#F2D7BE", "LONG", "#4A2E1D", "TRENCH", "#3E6B5C"),
    ForeignResidentSpec("fr_s2", "Mihai", InternationalTrainRoute.SOFIA_BUCHAREST,
        listOf(0.0f to -70.2f, 0.0f to -74.5f, 0.0f to -78.4f, 0.0f to -74.5f),
        1.05f, 0.35f, "#E2B594", "SHORT", "#241B15", "BLAZER", "#8E5C3E"),
    ForeignResidentSpec("fr_s3", "Desi", InternationalTrainRoute.SOFIA_BUCHAREST,
        listOf(-18.2f to -78.4f, -6.0f to -78.4f, 14.0f to -78.4f, -6.0f to -78.4f),
        1.20f, 0.6f, "#ECC6A8", "BOB", "#6B3820", "CASUAL", "#B55238"),
    ForeignResidentSpec("fr_s4", "Radu", InternationalTrainRoute.SOFIA_BUCHAREST,
        listOf(13.9f to -70.8f, 13.9f to -78.2f, 5.2f to -78.2f, 13.9f to -78.2f),
        0.95f, 0.15f, "#D9A47C", "FADE", "#1E1A18", "SWEATER", "#2F6E7E"),
    // Vienna & Budapest
    ForeignResidentSpec("fr_v1", "Hannah", InternationalTrainRoute.VIENNA_BUDAPEST,
        listOf(-19.5f to -70.6f, 0.0f to -70.6f, 19.5f to -70.6f, 0.0f to -70.6f),
        1.10f, 0.1f, "#F4DBC5", "WAVY", "#A06D3E", "TRENCH", "#8E5C3E"),
    ForeignResidentSpec("fr_v2", "Lukas", InternationalTrainRoute.VIENNA_BUDAPEST,
        listOf(0.0f to -70.2f, 0.0f to -74.5f, 0.0f to -78.4f, 0.0f to -74.5f),
        1.0f, 0.45f, "#ECC6A8", "SHORT", "#3D2C1E", "BLAZER", "#1B2A38"),
    ForeignResidentSpec("fr_v3", "Eszter", InternationalTrainRoute.VIENNA_BUDAPEST,
        listOf(-18.2f to -78.4f, -5.0f to -78.4f, 16.0f to -78.4f, -5.0f to -78.4f),
        1.22f, 0.7f, "#F0CEB0", "PONYTAIL", "#5A3320", "DRESS", "#3E7F70"),
    ForeignResidentSpec("fr_v4", "Bence", InternationalTrainRoute.VIENNA_BUDAPEST,
        listOf(-13.9f to -70.8f, -13.9f to -78.2f, -4.8f to -78.2f, -13.9f to -78.2f),
        0.92f, 0.25f, "#E2B594", "SHORT", "#2C2017", "VEST", "#7C3E4F"),
    // Paris & Milan
    ForeignResidentSpec("fr_p1", "Camille", InternationalTrainRoute.PARIS_MILAN,
        listOf(-19.5f to -70.6f, 0.0f to -70.6f, 19.5f to -70.6f, 0.0f to -70.6f),
        1.18f, 0.05f, "#F4DBC5", "BOB", "#2D1E17", "TRENCH", "#7C3E4F"),
    ForeignResidentSpec("fr_p2", "Matteo", InternationalTrainRoute.PARIS_MILAN,
        listOf(0.0f to -70.2f, 0.0f to -74.5f, 0.0f to -78.4f, 0.0f to -74.5f),
        1.08f, 0.4f, "#E6BA96", "FADE", "#1E1917", "BLAZER", "#245C46"),
    ForeignResidentSpec("fr_p3", "Chloé", InternationalTrainRoute.PARIS_MILAN,
        listOf(-18.2f to -78.4f, -4.0f to -78.4f, 15.5f to -78.4f, -4.0f to -78.4f),
        1.15f, 0.65f, "#F7E2CE", "LONG", "#9C6B3B", "CASUAL", "#3C424F"),
    ForeignResidentSpec("fr_p4", "Louis", InternationalTrainRoute.PARIS_MILAN,
        listOf(13.9f to -70.8f, 13.9f to -78.2f, 4.8f to -78.2f, 13.9f to -78.2f),
        0.96f, 0.3f, "#ECC6A8", "WAVY", "#4B3524", "SWEATER", "#A84A35"),
    // Tbilisi & Baku
    ForeignResidentSpec("fr_t1", "Nino", InternationalTrainRoute.TBILISI_BAKU,
        listOf(-19.5f to -70.6f, 0.0f to -70.6f, 19.5f to -70.6f, 0.0f to -70.6f),
        1.12f, 0.0f, "#EBC4A6", "LONG", "#1F1713", "DRESS", "#2F6E7E"),
    ForeignResidentSpec("fr_t2", "Elchin", InternationalTrainRoute.TBILISI_BAKU,
        listOf(0.0f to -70.2f, 0.0f to -74.5f, 0.0f to -78.4f, 0.0f to -74.5f),
        1.04f, 0.5f, "#DCA67E", "SHORT", "#1A1614", "BLAZER", "#A94F35"),
    ForeignResidentSpec("fr_t3", "Tamari", InternationalTrainRoute.TBILISI_BAKU,
        listOf(-18.2f to -78.4f, -5.0f to -78.4f, 14.8f to -78.4f, -5.0f to -78.4f),
        1.20f, 0.2f, "#F0CEB0", "PONYTAIL", "#3A2318", "CASUAL", "#4B3759"),
    ForeignResidentSpec("fr_t4", "Kamran", InternationalTrainRoute.TBILISI_BAKU,
        listOf(-13.9f to -70.8f, -13.9f to -78.2f, -4.8f to -78.2f, -13.9f to -78.2f),
        0.98f, 0.72f, "#D9A47C", "FADE", "#231B16", "VEST", "#3E6B5C")
)

fun foreignSpotsForRoute(route: InternationalTrainRoute): List<ForeignDistrictSpot> =
    FOREIGN_DISTRICT_SPOTS.filter { it.route == route }

fun foreignDistrictBounds(route: InternationalTrainRoute): FerryDistrictWalkBounds =
    FerryDistrictWalkBounds(minX = -23.5f, maxX = 23.5f, minZ = -86.0f, maxZ = -67.6f)

fun clampAndResolveForeignWalk(
    route: InternationalTrainRoute,
    oldX: Float,
    oldZ: Float,
    targetX: Float,
    targetZ: Float,
    radius: Float = 0.28f
): Pair<Float, Float> {
    val b = foreignDistrictBounds(route)
    var rx = targetX.coerceIn(b.minX, b.maxX)
    var rz = targetZ.coerceIn(b.minZ, b.maxZ)

    val solidSpots = foreignSpotsForRoute(route).filter { !it.isWalkable }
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

fun findNearestForeignSpot(
    route: InternationalTrainRoute,
    px: Float,
    pz: Float,
    maxDist: Float = 3.0f
): ForeignDistrictSpot? {
    return foreignSpotsForRoute(route)
        .map { it to hypot(it.doorX - px, it.doorZ - pz) }
        .filter { it.second <= maxDist }
        .minByOrNull { it.second }
        ?.first
}

fun foreignDistrictResidentsAt(route: InternationalTrainRoute, timeSec: Float): List<FerryResidentSnapshot> {
    val spots = foreignSpotsForRoute(route)
    val bakery = spots.firstOrNull { it.category == FerrySpotCategory.BAKERY }
    val bookstore = spots.firstOrNull { it.category == FerrySpotCategory.BOOKSTORE }
    val cafe = spots.firstOrNull { it.category == FerrySpotCategory.CAFE }
    return FOREIGN_RESIDENT_SPECS
        .filter { it.route == route }
        .mapIndexed { idx, spec ->
            val stops = when (idx % 3) {
                0 -> bakery?.let {
                    listOf(
                        ResidentShopStop(
                            waypointIndex = 0,
                            shopId = it.id,
                            shopTitle = it.title,
                            faceX = it.x,
                            faceZ = it.z,
                            pauseSec = 4.2f,
                            boughtText = "Yöresel taze lezzet aldı",
                            tipText = "${it.title} fırından yeni çıkanlarla dolu!",
                            bagColorHex = "#D4882A"
                        )
                    )
                }.orEmpty()
                1 -> cafe?.let {
                    listOf(
                        ResidentShopStop(
                            waypointIndex = 0,
                            shopId = it.id,
                            shopTitle = it.title,
                            faceX = it.x,
                            faceZ = it.z,
                            pauseSec = 3.8f,
                            boughtText = "Paket kahve aldı",
                            tipText = "${it.title} sakin bir yazı molası için birebir.",
                            bagColorHex = "#B96A42"
                        )
                    )
                }.orEmpty()
                else -> bookstore?.let {
                    listOf(
                        ResidentShopStop(
                            waypointIndex = 0,
                            shopId = it.id,
                            shopTitle = it.title,
                            faceX = it.x,
                            faceZ = it.z,
                            pauseSec = 4.4f,
                            boughtText = "Yeni bir roman seçti",
                            tipText = "${it.title} raflarına mutlaka göz at!",
                            bagColorHex = "#2F6E7E"
                        )
                    )
                }.orEmpty()
            }
            evaluateResidentTimeline(
                id = spec.id,
                name = spec.name,
                waypoints = spec.waypoints,
                shopStops = stops,
                speed = spec.speed,
                phaseOffset = spec.phaseOffset,
                timeSec = timeSec,
                skinTone = spec.skinTone,
                hairStyle = spec.hairStyle,
                hairColor = spec.hairColor,
                outfitStyle = spec.outfitStyle,
                outfitColor = spec.outfitColor,
                defaultActivityText = "${route.cityTitle} sokaklarında yürüyüşte",
                defaultTipText = "${route.cityTitle} meydanındaki pasajdan üst sokağa geçebilirsin!"
            )
        }
}
