package com.example.data.model

import org.json.JSONObject

// --- Detailed Face, Hair, Body, Outfit & Accessory Customization Enums ---

enum class EyeShape(val label: String) {
    ALMOND("Badem"),
    ROUND("Yuvarlak"),
    UPTURNED("Çekik / Yukarı"),
    HOODED("Düşük Kapak"),
    DEEP_SET("Derin Bakış")
}

enum class NoseShape(val label: String) {
    STRAIGHT("Düz Klasik"),
    BUTTON("Hafif Kalkık"),
    AQUILINE("Kemik / Belirgin"),
    WIDE("Geniş Doğal")
}

enum class LipShape(val label: String) {
    HEART("Kalp / Belirgin Yay"),
    FULL("Dolgun"),
    NATURAL("Doğal"),
    THIN("İnce Zarif")
}

enum class EyebrowShape(val label: String) {
    ARCHED("Kavisli"),
    STRAIGHT("Düz Doğal"),
    FEATHERED("Doğal Gür"),
    SLIM("İnce Kesim")
}

enum class JawShape(val label: String) {
    OVAL("Oval"),
    HEART("Kalp / V-Çene"),
    SQUARE("Keskin Köşeli"),
    ROUND("Yumuşak"),
    DIAMOND("Elmas")
}

enum class SkinDetail(val label: String) {
    NATURAL("Pürüzsüz Doğal"),
    FRECKLES("Çil & Allık"),
    BLUSH_CONTOUR("Sıcak Kontür"),
    BEAUTY_MARK("Güzellik Beni")
}

enum class HairLength(val label: String) {
    SHORT("Kısa"),
    MEDIUM("Orta"),
    LONG("Uzun")
}

enum class HairTexture(val label: String) {
    STRAIGHT("Düz"),
    WAVY("Dalgalı"),
    CURLY("Kıvırcık")
}

enum class BodyTypePreset(
    val label: String,
    val build: Float,
    val waist: Float,
    val hip: Float,
    val shoulder: Float,
    val chest: Float
) {
    SLIM("İnce", 0.90f, 0.88f, 0.94f, 0.94f, 0.92f),
    ATHLETIC("Atletik", 1.02f, 0.94f, 0.96f, 1.08f, 1.04f),
    CURVY("Kıvrımlı", 1.03f, 0.86f, 1.15f, 0.96f, 1.12f),
    MUSCULAR("Kaslı", 1.12f, 0.96f, 0.98f, 1.16f, 1.14f),
    AVERAGE("Dengeli", 1.00f, 1.00f, 1.00f, 1.00f, 1.00f),
    PLUS("Dolgun", 1.16f, 1.14f, 1.16f, 1.06f, 1.12f)
}

enum class TopStyle(val label: String, val legacyOutfit: String) {
    CARDIGAN_LAYER("Hırka + Crop", "TRENCH"),
    CROP_TOP("Crop Top", "CASUAL"),
    SWEATER("Kazak", "SWEATER"),
    TSHIRT("Tişört", "CASUAL"),
    BLAZER("Ceket / Blazer", "BLAZER"),
    TRENCH("Trençkot", "TRENCH"),
    DRESS_TOP("Elbise", "DRESS"),
    BOHEMIAN("Bohem Tunik", "BOHEMIAN"),
    VEST("Yelek & Gömlek", "VEST"),
    SPORT_TOP("Spor Üst", "SPORT")
}

enum class BottomStyle(val label: String) {
    WIDE_JEANS("Bol Paça Jean"),
    SLIM_JEANS("Dar Kesim Jean"),
    MINI_SKIRT("Mini Etek"),
    MIDI_SKIRT("Midi Etek"),
    TROUSERS("Kumaş Pantolon"),
    JOGGERS("Eşofman")
}

enum class ShoeStyle(val label: String) {
    PLATFORM_SNEAKER("Platform Sneaker"),
    SNEAKER("Sneaker"),
    BOOTS("Bot"),
    LOAFER("Klasik Ayakkabı")
}

enum class BagStyle(val label: String) {
    NONE("Yok"),
    CROSSBODY("Çapraz Çanta"),
    TOTE("Omuz Çantası")
}

enum class PiercingStyle(val label: String) {
    NONE("Yok"),
    EYEBROW_SEPTUM_LIP("Kaş + Septum + Dudak"),
    SEPTUM("Septum"),
    LIP_RING("Dudak Halkası"),
    NOSE_STUD("Burun Hızması")
}

enum class NecklaceStyle(val label: String) {
    NONE("Yok"),
    CHOKER_CROSS("Choker & Haç Kolye"),
    GOLD_CHAIN("Altın Zincir"),
    PEARL("İnci Kolye")
}

enum class EarringStyle(val label: String) {
    NONE("Yok"),
    HOOPS("Halka Küpe"),
    STUDS("Taşlı Küpe")
}

enum class RingAccessory(val label: String) {
    NONE("Yok"),
    SILVER_RINGS("Gümüş Yüzükler"),
    GOLD_RINGS("Altın Yüzükler")
}

enum class StudioPoseAnimation(val label: String) {
    IDLE("Duruş"),
    WALK("Yürüme"),
    RUN("Koşma"),
    SIT("Oturma"),
    TALK_LAUGH("Konuş & Gül")
}

enum class StudioCameraPreset(
    val label: String,
    val yawDeg: Float,
    val pitchDeg: Float,
    val zoom: Float,
    val focusHead: Boolean
) {
    FRONT("Ön", 0f, 6f, 1.0f, false),
    BACK("Arka", 180f, 6f, 1.0f, false),
    SIDE("Yan", 76f, 5f, 1.0f, false),
    FACE("Yüz", 8f, 4f, 2.25f, true),
    FULL_BODY("Tam Boy", 18f, 8f, 0.92f, false)
}

// Expanded Realistic Palettes
val EXTENDED_SKIN_TONES = listOf(
    "#F7E3D8", // Porselen fildişi
    "#F6DFD2", // Soğuk fildişi (referans)
    "#F2CCB4", // Ilık şeftali buğday
    "#E8BA9A", // Akdeniz buğdayı
    "#E4B490", // Nötr açık kumral
    "#D89E76", // Sıcak bal esmer
    "#D1976E", // Altın bronz
    "#B67850", // Sıcak karamel
    "#8D5538", // Derin bronz
    "#5E3824"  // Zengin espresso
)

val EXTENDED_HAIR_COLORS = listOf(
    "#4A1F23", // Koyu bordo / maun (referans)
    "#1B1717", // Kuzguni siyah
    "#2C201C", // Koyu kahve
    "#35231B", // Espresso kahve
    "#4D3325", // Çikolata kestane
    "#6B432A", // Sıcak fındık
    "#8E3A2E", // Bakır kızıl
    "#A66838", // Sıcak kumral
    "#C49354", // Bal sarısı
    "#DFD2BA", // Platin sarısı
    "#7C7D82", // Gümüş kül
    "#223348"  // Gece mavisi yansımalı
)

val EXTENDED_EYE_COLORS = listOf(
    "#523E28", // Sıcak ela kehribar (referans)
    "#3B2D22", // Derin kahverengi
    "#1E1B18", // Kömür siyahı
    "#2F6E5D", // Zümrüt yeşili
    "#3B6B9B", // Ege mavisi
    "#4F8A8B", // Turkuaz deniz
    "#6B7C88", // Duman grisi
    "#7A5A38"  // Altın bal
)

val LIP_COLORS = listOf(
    "#7A2E2E", // Deep brick / berry gloss (referans)
    "#B46260", // Doğal gül kurusu
    "#C97E6B", // Sıcak şeftali nude
    "#9C6A5B", // Terracotta nude
    "#6B2C3B", // Koyu erik
    "#D6948A"  // Duru pembe
)

val EXTENDED_OUTFIT_COLORS = listOf(
    "#3B3E31", // Zeytin yeşili triko (referans)
    "#EAE5DD", // Kırık beyaz fildişi
    "#2D3B4E", // Yıkanmış indigo denim
    "#1A222E", // Gece mavisi
    "#A84A35", // Kadıköy kiremit
    "#8B3A4A", // Bordo şarap
    "#2F6E7E", // Marmara turkuaz
    "#4F6F61", // Moda adaçayı
    "#5A4D41", // Sıcak vizon
    "#D4A373", // Sıcak karamel camel
    "#1D1D22", // Asil siyah
    "#7D6B8D"  // Lavanta külü
)

val EXTENDED_HAIR_STYLES = listOf(
    "Katlı Dalgalı" to "WAVY",
    "Perçemli Uzun" to "BANGS",
    "Uzun Katlı" to "LONG",
    "İpek Düz" to "STRAIGHT",
    "Zarif Dalgalı Bob" to "WAVY_BOB",
    "Modern Pompadour" to "POMPADOUR",
    "Örgü" to "BRAIDS",
    "Yüksek Topuz" to "BUN",
    "Kıvırcık" to "CURLY",
    "At Kuyruğu" to "PONYTAIL",
    "Küt / Bob" to "BOB",
    "Kısa Klasik" to "SHORT",
    "Modern Fade" to "FADE",
    "Hacimli Afro" to "AFRO"
)

data class SavedCharacter(
    val id: String,
    val userId: String,
    val slotName: String,
    val fullName: String,
    val penName: String,
    val gender: String = GenderIdentity.WOMAN.name,
    val bodyFrame: String = BodyFrame.FEMININE.name,
    val clothingPreference: String = ClothingPreference.EVERYTHING.name,
    val background: String = LiteraryBackground.ROMANCI.name,
    val aspiration: String = SimAspiration.BESTSELLER.name,
    val careerId: String = SimCareer.WRITER.name,
    val personalityTraits: String = "${SimTrait.CREATIVE.name},${SimTrait.SOCIAL_BUTTERFLY.name},${SimTrait.ROMANTIC.name}",
    val appearanceJson: String = "",
    val isActive: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class CharacterPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val gender: GenderIdentity,
    val bodyFrame: BodyFrame,
    val appearance: com.example.ui.gl.SimAppearanceParams
)

fun buildReferenceFashionIconAppearance(): com.example.ui.gl.SimAppearanceParams =
    com.example.ui.gl.SimAppearanceParams(
        skinTone = "#F6DFD2",
        hairStyle = "WAVY",
        hairColor = "#4A1F23",
        eyeColor = "#523E28",
        outfitStyle = "TRENCH",
        outfitColor = "#3B3E31",
        glassesOn = false,
        bodyHeight = 1.01f,
        bodyBuild = 0.96f,
        shoulderWidth = 0.95f,
        faceRoundness = 0.98f,
        genderFrame = BodyFrame.FEMININE.name,
        facialHair = "NONE",
        eyeShape = EyeShape.ALMOND.name,
        noseShape = NoseShape.STRAIGHT.name,
        noseSize = 0.95f,
        lipShape = LipShape.HEART.name,
        lipColor = "#7A2E2E",
        eyebrowShape = EyebrowShape.ARCHED.name,
        jawShape = JawShape.HEART.name,
        cheekboneProminence = 1.12f,
        skinDetail = SkinDetail.FRECKLES.name,
        hairLength = HairLength.LONG.name,
        hairTexture = HairTexture.WAVY.name,
        waistWidth = 0.88f,
        hipWidth = 1.04f,
        armLength = 1.02f,
        legLength = 1.05f,
        chestSize = 1.05f,
        topStyle = TopStyle.CARDIGAN_LAYER.name,
        topColor = "#EAE5DD",
        bottomStyle = BottomStyle.WIDE_JEANS.name,
        bottomColor = "#2A3648",
        shoeStyle = ShoeStyle.PLATFORM_SNEAKER.name,
        bagStyle = BagStyle.NONE.name,
        piercingStyle = PiercingStyle.EYEBROW_SEPTUM_LIP.name,
        necklaceStyle = NecklaceStyle.CHOKER_CROSS.name,
        earringStyle = EarringStyle.STUDS.name,
        ringAccessory = RingAccessory.SILVER_RINGS.name
    )

fun buildPresetAppearances(): List<CharacterPreset> = listOf(
    CharacterPreset(
        id = "fashion_icon",
        title = "Moda İkonu (Referans)",
        subtitle = "Bordo dalgalı saç, hırka, crop top, bol paça jean & piercing",
        gender = GenderIdentity.WOMAN,
        bodyFrame = BodyFrame.FEMININE,
        appearance = buildReferenceFashionIconAppearance()
    ),
    CharacterPreset(
        id = "istanbul_gentleman",
        title = "Edebiyatçı Bey (Kerem)",
        subtitle = "Keskin çene, modern fade, blazer & kumaş pantolon",
        gender = GenderIdentity.MAN,
        bodyFrame = BodyFrame.MASCULINE,
        appearance = com.example.ui.gl.SimAppearanceParams(
            skinTone = "#E4B490",
            hairStyle = "FADE",
            hairColor = "#1B1717",
            eyeColor = "#3B2D22",
            outfitStyle = "BLAZER",
            outfitColor = "#1E2D3D",
            glassesOn = false,
            bodyHeight = 1.05f,
            bodyBuild = 1.04f,
            shoulderWidth = 1.12f,
            faceRoundness = 0.96f,
            genderFrame = BodyFrame.MASCULINE.name,
            facialHair = "STUBBLE",
            eyeShape = EyeShape.DEEP_SET.name,
            noseShape = NoseShape.AQUILINE.name,
            noseSize = 1.04f,
            lipShape = LipShape.NATURAL.name,
            lipColor = "#B46260",
            eyebrowShape = EyebrowShape.STRAIGHT.name,
            jawShape = JawShape.SQUARE.name,
            cheekboneProminence = 1.08f,
            skinDetail = SkinDetail.NATURAL.name,
            hairLength = HairLength.SHORT.name,
            hairTexture = HairTexture.STRAIGHT.name,
            waistWidth = 0.96f,
            hipWidth = 0.94f,
            armLength = 1.02f,
            legLength = 1.02f,
            chestSize = 1.06f,
            topStyle = TopStyle.BLAZER.name,
            topColor = "#EAE5DD",
            bottomStyle = BottomStyle.TROUSERS.name,
            bottomColor = "#1F242D",
            shoeStyle = ShoeStyle.LOAFER.name,
            bagStyle = BagStyle.CROSSBODY.name,
            piercingStyle = PiercingStyle.NONE.name,
            necklaceStyle = NecklaceStyle.GOLD_CHAIN.name,
            earringStyle = EarringStyle.NONE.name,
            ringAccessory = RingAccessory.SILVER_RINGS.name
        )
    ),
    CharacterPreset(
        id = "bohem_artist",
        title = "Moda Ressamı (Defne)",
        subtitle = "Perçemli kestane saç, bohem kazak, midi etek & çanta",
        gender = GenderIdentity.WOMAN,
        bodyFrame = BodyFrame.FEMININE,
        appearance = com.example.ui.gl.SimAppearanceParams(
            skinTone = "#F2CCB4",
            hairStyle = "BANGS",
            hairColor = "#6B432A",
            eyeColor = "#2F6E5D",
            outfitStyle = "SWEATER",
            outfitColor = "#A84A35",
            glassesOn = true,
            bodyHeight = 0.98f,
            bodyBuild = 0.95f,
            shoulderWidth = 0.95f,
            faceRoundness = 1.0f,
            genderFrame = BodyFrame.FEMININE.name,
            facialHair = "NONE",
            eyeShape = EyeShape.ROUND.name,
            noseShape = NoseShape.BUTTON.name,
            noseSize = 0.92f,
            lipShape = LipShape.FULL.name,
            lipColor = "#B46260",
            eyebrowShape = EyebrowShape.FEATHERED.name,
            jawShape = JawShape.OVAL.name,
            cheekboneProminence = 1.02f,
            skinDetail = SkinDetail.BLUSH_CONTOUR.name,
            hairLength = HairLength.MEDIUM.name,
            hairTexture = HairTexture.WAVY.name,
            waistWidth = 0.90f,
            hipWidth = 1.03f,
            armLength = 1.0f,
            legLength = 1.0f,
            chestSize = 0.98f,
            topStyle = TopStyle.SWEATER.name,
            topColor = "#A84A35",
            bottomStyle = BottomStyle.MIDI_SKIRT.name,
            bottomColor = "#2D3B4E",
            shoeStyle = ShoeStyle.BOOTS.name,
            bagStyle = BagStyle.TOTE.name,
            piercingStyle = PiercingStyle.NOSE_STUD.name,
            necklaceStyle = NecklaceStyle.PEARL.name,
            earringStyle = EarringStyle.HOOPS.name,
            ringAccessory = RingAccessory.GOLD_RINGS.name
        )
    ),
    CharacterPreset(
        id = "kadikoy_writer",
        title = "Kadıköy Yazarı (Barista)",
        subtitle = "Pompadour fındık saç, kirli sakal, vizon hırka & vintage jean",
        gender = GenderIdentity.MAN,
        bodyFrame = BodyFrame.MASCULINE,
        appearance = com.example.ui.gl.SimAppearanceParams(
            skinTone = "#E8BA9A",
            hairStyle = "POMPADOUR",
            hairColor = "#6B432A",
            eyeColor = "#523E28",
            outfitStyle = "TRENCH",
            outfitColor = "#5A4D41",
            glassesOn = false,
            bodyHeight = 1.03f,
            bodyBuild = 1.02f,
            shoulderWidth = 1.08f,
            faceRoundness = 0.98f,
            genderFrame = BodyFrame.MASCULINE.name,
            facialHair = "STUBBLE",
            eyeShape = EyeShape.ALMOND.name,
            noseShape = NoseShape.STRAIGHT.name,
            noseSize = 0.98f,
            lipShape = LipShape.NATURAL.name,
            lipColor = "#B46260",
            eyebrowShape = EyebrowShape.FEATHERED.name,
            jawShape = JawShape.DIAMOND.name,
            cheekboneProminence = 1.10f,
            skinDetail = SkinDetail.NATURAL.name,
            hairLength = HairLength.SHORT.name,
            hairTexture = HairTexture.WAVY.name,
            waistWidth = 0.94f,
            hipWidth = 0.96f,
            armLength = 1.02f,
            legLength = 1.02f,
            chestSize = 1.04f,
            topStyle = TopStyle.CARDIGAN_LAYER.name,
            topColor = "#5A4D41",
            bottomStyle = BottomStyle.SLIM_JEANS.name,
            bottomColor = "#2D3B4E",
            shoeStyle = ShoeStyle.BOOTS.name,
            bagStyle = BagStyle.CROSSBODY.name,
            piercingStyle = PiercingStyle.NONE.name,
            necklaceStyle = NecklaceStyle.GOLD_CHAIN.name,
            earringStyle = EarringStyle.NONE.name,
            ringAccessory = RingAccessory.SILVER_RINGS.name
        )
    ),
    CharacterPreset(
        id = "nisantasi_chic",
        title = "Nişantaşı Zarafeti (Zeynep)",
        subtitle = "İpek düz kuzguni saç, zarif blazer, inci kolye & altın küpeler",
        gender = GenderIdentity.WOMAN,
        bodyFrame = BodyFrame.FEMININE,
        appearance = com.example.ui.gl.SimAppearanceParams(
            skinTone = "#F7E3D8",
            hairStyle = "STRAIGHT",
            hairColor = "#1B1717",
            eyeColor = "#3B2D22",
            outfitStyle = "BLAZER",
            outfitColor = "#1D1D22",
            glassesOn = false,
            bodyHeight = 1.02f,
            bodyBuild = 0.94f,
            shoulderWidth = 0.94f,
            faceRoundness = 0.97f,
            genderFrame = BodyFrame.FEMININE.name,
            facialHair = "NONE",
            eyeShape = EyeShape.UPTURNED.name,
            noseShape = NoseShape.BUTTON.name,
            noseSize = 0.94f,
            lipShape = LipShape.HEART.name,
            lipColor = "#7A2E2E",
            eyebrowShape = EyebrowShape.ARCHED.name,
            jawShape = JawShape.HEART.name,
            cheekboneProminence = 1.14f,
            skinDetail = SkinDetail.BLUSH_CONTOUR.name,
            hairLength = HairLength.LONG.name,
            hairTexture = HairTexture.STRAIGHT.name,
            waistWidth = 0.86f,
            hipWidth = 1.02f,
            armLength = 1.0f,
            legLength = 1.06f,
            chestSize = 1.02f,
            topStyle = TopStyle.BLAZER.name,
            topColor = "#1D1D22",
            bottomStyle = BottomStyle.TROUSERS.name,
            bottomColor = "#EAE5DD",
            shoeStyle = ShoeStyle.LOAFER.name,
            bagStyle = BagStyle.TOTE.name,
            piercingStyle = PiercingStyle.NONE.name,
            necklaceStyle = NecklaceStyle.PEARL.name,
            earringStyle = EarringStyle.HOOPS.name,
            ringAccessory = RingAccessory.GOLD_RINGS.name
        )
    ),
    CharacterPreset(
        id = "bosphorus_poet",
        title = "Boğaziçi Şairi (Caner)",
        subtitle = "Dalgalı çikolata saç, trençkot, entelektüel gözlük & deri bot",
        gender = GenderIdentity.MAN,
        bodyFrame = BodyFrame.MASCULINE,
        appearance = com.example.ui.gl.SimAppearanceParams(
            skinTone = "#E4B490",
            hairStyle = "WAVY",
            hairColor = "#4D3325",
            eyeColor = "#2F6E5D",
            outfitStyle = "TRENCH",
            outfitColor = "#A84A35",
            glassesOn = true,
            bodyHeight = 1.04f,
            bodyBuild = 1.0f,
            shoulderWidth = 1.08f,
            faceRoundness = 0.98f,
            genderFrame = BodyFrame.MASCULINE.name,
            facialHair = "STUBBLE",
            eyeShape = EyeShape.DEEP_SET.name,
            noseShape = NoseShape.STRAIGHT.name,
            noseSize = 1.0f,
            lipShape = LipShape.NATURAL.name,
            lipColor = "#B46260",
            eyebrowShape = EyebrowShape.STRAIGHT.name,
            jawShape = JawShape.OVAL.name,
            cheekboneProminence = 1.06f,
            skinDetail = SkinDetail.NATURAL.name,
            hairLength = HairLength.MEDIUM.name,
            hairTexture = HairTexture.WAVY.name,
            waistWidth = 0.96f,
            hipWidth = 0.96f,
            armLength = 1.0f,
            legLength = 1.02f,
            chestSize = 1.02f,
            topStyle = TopStyle.TRENCH.name,
            topColor = "#A84A35",
            bottomStyle = BottomStyle.WIDE_JEANS.name,
            bottomColor = "#2D3B4E",
            shoeStyle = ShoeStyle.BOOTS.name,
            bagStyle = BagStyle.CROSSBODY.name,
            piercingStyle = PiercingStyle.NONE.name,
            necklaceStyle = NecklaceStyle.NONE.name,
            earringStyle = EarringStyle.NONE.name,
            ringAccessory = RingAccessory.SILVER_RINGS.name
        )
    )
)

fun appearanceFromJson(json: String?, fallback: com.example.ui.gl.SimAppearanceParams = com.example.ui.gl.SimAppearanceParams()): com.example.ui.gl.SimAppearanceParams {
    if (json.isNullOrBlank()) return fallback
    return runCatching {
        val obj = JSONObject(json)
        fun f(key: String, def: Float): Float = if (obj.has(key)) obj.optDouble(key, def.toDouble()).toFloat() else def
        fun s(key: String, def: String): String = obj.optString(key, def).ifBlank { def }
        fun b(key: String, def: Boolean): Boolean = if (obj.has(key)) obj.optBoolean(key, def) else def

        fallback.copy(
            skinTone = s("skinTone", fallback.skinTone),
            hairStyle = s("hairStyle", fallback.hairStyle),
            hairColor = s("hairColor", fallback.hairColor),
            eyeColor = s("eyeColor", fallback.eyeColor),
            outfitStyle = s("outfitStyle", fallback.outfitStyle),
            outfitColor = s("outfitColor", fallback.outfitColor),
            glassesOn = b("glassesOn", fallback.glassesOn),
            bodyHeight = f("bodyHeight", fallback.bodyHeight).coerceIn(0.68f, 1.16f),
            bodyBuild = f("bodyBuild", fallback.bodyBuild).coerceIn(0.82f, 1.24f),
            shoulderWidth = f("shoulderWidth", fallback.shoulderWidth).coerceIn(0.84f, 1.24f),
            faceRoundness = f("faceRoundness", fallback.faceRoundness).coerceIn(0.86f, 1.16f),
            genderFrame = s("genderFrame", fallback.genderFrame),
            facialHair = s("facialHair", fallback.facialHair),
            eyeShape = s("eyeShape", fallback.eyeShape),
            noseShape = s("noseShape", fallback.noseShape),
            noseSize = f("noseSize", fallback.noseSize).coerceIn(0.80f, 1.25f),
            lipShape = s("lipShape", fallback.lipShape),
            lipColor = s("lipColor", fallback.lipColor),
            eyebrowShape = s("eyebrowShape", fallback.eyebrowShape),
            jawShape = s("jawShape", fallback.jawShape),
            cheekboneProminence = f("cheekboneProminence", fallback.cheekboneProminence).coerceIn(0.85f, 1.25f),
            skinDetail = s("skinDetail", fallback.skinDetail),
            hairLength = s("hairLength", fallback.hairLength),
            hairTexture = s("hairTexture", fallback.hairTexture),
            waistWidth = f("waistWidth", fallback.waistWidth).coerceIn(0.78f, 1.22f),
            hipWidth = f("hipWidth", fallback.hipWidth).coerceIn(0.84f, 1.24f),
            armLength = f("armLength", fallback.armLength).coerceIn(0.88f, 1.14f),
            legLength = f("legLength", fallback.legLength).coerceIn(0.88f, 1.16f),
            chestSize = f("chestSize", fallback.chestSize).coerceIn(0.84f, 1.22f),
            topStyle = s("topStyle", fallback.topStyle),
            topColor = s("topColor", fallback.topColor),
            bottomStyle = s("bottomStyle", fallback.bottomStyle),
            bottomColor = s("bottomColor", fallback.bottomColor),
            shoeStyle = s("shoeStyle", fallback.shoeStyle),
            bagStyle = s("bagStyle", fallback.bagStyle),
            piercingStyle = s("piercingStyle", fallback.piercingStyle),
            necklaceStyle = s("necklaceStyle", fallback.necklaceStyle),
            earringStyle = s("earringStyle", fallback.earringStyle),
            ringAccessory = s("ringAccessory", fallback.ringAccessory)
        )
    }.getOrDefault(fallback)
}

fun PlayerProfile.toAppearanceParams(): com.example.ui.gl.SimAppearanceParams {
    val base = com.example.ui.gl.SimAppearanceParams(
        skinTone = skinTone,
        hairStyle = hairStyle,
        hairColor = hairColor,
        eyeColor = eyeColor,
        outfitStyle = outfitStyle,
        outfitColor = outfitColor,
        glassesOn = glassesOn,
        bodyHeight = bodyHeight,
        bodyBuild = bodyBuild,
        shoulderWidth = shoulderWidth,
        faceRoundness = faceRoundness,
        genderFrame = bodyFrame,
        facialHair = facialHair
    )
    return appearanceFromJson(appearanceJson, base)
}

fun PlayerPresence.toAppearanceParams(): com.example.ui.gl.SimAppearanceParams {
    val base = com.example.ui.gl.SimAppearanceParams(
        skinTone = skinTone,
        hairStyle = hairStyle,
        hairColor = hairColor,
        eyeColor = "#3B2D22",
        outfitStyle = outfitStyle,
        outfitColor = outfitColor,
        glassesOn = glassesOn,
        bodyHeight = 1.0f,
        bodyBuild = 1.0f,
        shoulderWidth = 1.0f,
        faceRoundness = 1.0f,
        genderFrame = genderFrame,
        facialHair = facialHair
    )
    return appearanceFromJson(appearanceJson, base)
}
