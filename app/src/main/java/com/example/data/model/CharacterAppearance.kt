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

enum class GlassesStyle(val label: String) {
    NONE("Yok"),
    ROUND_BRASS("Yuvarlak"),
    RECT_FRAME("Kalın Çerçeve"),
    SUNGLASSES("Güneş Gözlüğü"),
    CAT_EYE("Kedi Gözü")
}

enum class StudioLightingMode(val label: String) {
    STUDIO("Stüdyo"),
    MORNING("Güneşli"),
    GOLDEN("Altın Saat"),
    NIGHT("Gece")
}

enum class StudioExpressionPreview(val label: String) {
    NEUTRAL("Doğal"),
    SMILE("Gülümse"),
    SERIOUS("Ciddi"),
    SURPRISED("Şaşkın")
}

enum class OutfitPresetSlot(val label: String) {
    CASUAL("Günlük"),
    WORK("İş / Ofis"),
    HOME("Ev / Rahat"),
    PARTY("Gece / Davet"),
    SPORT("Spor")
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
    val focusHead: Boolean,
    val focusFeet: Boolean = false
) {
    FRONT("Ön", 0f, 6f, 1.0f, false, false),
    BACK("Arka", 180f, 6f, 1.0f, false, false),
    SIDE("Yan", 76f, 5f, 1.0f, false, false),
    FACE("Yüz", 6f, 4f, 2.35f, true, false),
    SHOES("Ayakkabı", 24f, -4f, 1.95f, false, true),
    FULL_BODY("Tam Boy", 16f, 8f, 0.96f, false, false)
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

val HAIR_HIGHLIGHT_COLORS = listOf(
    "",        // Tek ton (yok)
    "#D6A96E", // Bal röfle
    "#A65D41", // Bakır ışıltı
    "#E4DAC7", // Platin ombre
    "#8E3A54", // Bordo uçlar
    "#4B7394", // Gece mavisi uçlar
    "#A8ABB2"  // Gümüş geçiş
)

val ACCESSORY_COLORS = listOf(
    "#1F2024", // Siyah
    "#C99A4E", // Pirinç / Altın
    "#8D949E", // Gümüş
    "#5C3B28", // Kestane deri
    "#F0ECE6", // Krem / Beyaz
    "#7C2E35", // Bordo
    "#2F5568", // Lacivert teal
    "#4E6352"  // Adaçayı yeşili
)

fun applyOutfitPreset(
    base: com.example.ui.gl.SimAppearanceParams,
    slot: OutfitPresetSlot
): com.example.ui.gl.SimAppearanceParams = when (slot) {
    OutfitPresetSlot.CASUAL -> base.copy(
        topStyle = TopStyle.CARDIGAN_LAYER.name,
        outfitStyle = TopStyle.CARDIGAN_LAYER.legacyOutfit,
        outfitColor = "#3B4A3F",
        topColor = "#EFE9DF",
        bottomStyle = BottomStyle.WIDE_JEANS.name,
        bottomColor = "#2A3648",
        shoeStyle = ShoeStyle.PLATFORM_SNEAKER.name,
        shoeColor = "#1F2024",
        bagStyle = BagStyle.CROSSBODY.name,
        bagColor = "#5C3B28"
    )
    OutfitPresetSlot.WORK -> base.copy(
        topStyle = TopStyle.BLAZER.name,
        outfitStyle = TopStyle.BLAZER.legacyOutfit,
        outfitColor = "#223041",
        topColor = "#F4F0E8",
        bottomStyle = BottomStyle.TROUSERS.name,
        bottomColor = "#1E252E",
        shoeStyle = ShoeStyle.LOAFER.name,
        shoeColor = "#3D2A20",
        bagStyle = BagStyle.TOTE.name,
        bagColor = "#3D2A20"
    )
    OutfitPresetSlot.HOME -> base.copy(
        topStyle = TopStyle.SWEATER.name,
        outfitStyle = TopStyle.SWEATER.legacyOutfit,
        outfitColor = "#C9B9A6",
        topColor = "#EFE9DF",
        bottomStyle = BottomStyle.JOGGERS.name,
        bottomColor = "#5E6973",
        shoeStyle = ShoeStyle.LOAFER.name,
        shoeColor = "#8C7B6A",
        bagStyle = BagStyle.NONE.name
    )
    OutfitPresetSlot.PARTY -> base.copy(
        topStyle = if (base.genderFrame == "MASCULINE") TopStyle.BLAZER.name else TopStyle.DRESS_TOP.name,
        outfitStyle = if (base.genderFrame == "MASCULINE") TopStyle.BLAZER.legacyOutfit else TopStyle.DRESS_TOP.legacyOutfit,
        outfitColor = "#6A2334",
        topColor = "#1A181D",
        bottomStyle = if (base.genderFrame == "MASCULINE") BottomStyle.TROUSERS.name else BottomStyle.MINI_SKIRT.name,
        bottomColor = "#1A181D",
        shoeStyle = ShoeStyle.BOOTS.name,
        shoeColor = "#1C1B1E",
        bagStyle = BagStyle.CROSSBODY.name,
        bagColor = "#C99A4E"
    )
    OutfitPresetSlot.SPORT -> base.copy(
        topStyle = TopStyle.SPORT_TOP.name,
        outfitStyle = TopStyle.SPORT_TOP.legacyOutfit,
        outfitColor = "#2E6F7E",
        topColor = "#EBF2F4",
        bottomStyle = BottomStyle.JOGGERS.name,
        bottomColor = "#272D35",
        shoeStyle = ShoeStyle.SNEAKER.name,
        shoeColor = "#F0ECE6",
        bagStyle = BagStyle.NONE.name
    )
}

fun randomizeAppearance(
    base: com.example.ui.gl.SimAppearanceParams,
    seed: Int
): com.example.ui.gl.SimAppearanceParams {
    val r = kotlin.random.Random(seed)
    val hairStyles = if (base.genderFrame == "MASCULINE") {
        listOf("SHORT", "CURLY", "WAVY", "SLICK", "PONYTAIL")
    } else {
        listOf("WAVY", "LONG", "STRAIGHT", "BANGS", "BUN", "PONYTAIL", "BRAIDS")
    }
    val chosenHair = EXTENDED_HAIR_COLORS[r.nextInt(EXTENDED_HAIR_COLORS.size)]
    val chosenTop = TopStyle.entries[r.nextInt(TopStyle.entries.size)]
    val chosenGlasses = GlassesStyle.entries[r.nextInt(GlassesStyle.entries.size)]
    val useHighlight = r.nextInt(4) == 0
    return base.copy(
        skinTone = EXTENDED_SKIN_TONES[r.nextInt(EXTENDED_SKIN_TONES.size)],
        hairStyle = hairStyles[r.nextInt(hairStyles.size)],
        hairColor = chosenHair,
        eyebrowColor = "",
        hairHighlightColor = if (useHighlight) HAIR_HIGHLIGHT_COLORS[r.nextInt(1, HAIR_HIGHLIGHT_COLORS.size)] else "",
        eyeColor = EXTENDED_EYE_COLORS[r.nextInt(EXTENDED_EYE_COLORS.size)],
        eyeShape = EyeShape.entries[r.nextInt(EyeShape.entries.size)].name,
        eyebrowShape = EyebrowShape.entries[r.nextInt(EyebrowShape.entries.size)].name,
        noseShape = NoseShape.entries[r.nextInt(NoseShape.entries.size)].name,
        lipShape = LipShape.entries[r.nextInt(LipShape.entries.size)].name,
        lipColor = LIP_COLORS[r.nextInt(LIP_COLORS.size)],
        jawShape = JawShape.entries[r.nextInt(JawShape.entries.size)].name,
        skinDetail = SkinDetail.entries[r.nextInt(SkinDetail.entries.size)].name,
        hairLength = HairLength.entries[r.nextInt(HairLength.entries.size)].name,
        hairTexture = HairTexture.entries[r.nextInt(HairTexture.entries.size)].name,
        topStyle = chosenTop.name,
        outfitStyle = chosenTop.legacyOutfit,
        outfitColor = EXTENDED_OUTFIT_COLORS[r.nextInt(EXTENDED_OUTFIT_COLORS.size)],
        topColor = EXTENDED_OUTFIT_COLORS[r.nextInt(EXTENDED_OUTFIT_COLORS.size)],
        bottomStyle = BottomStyle.entries[r.nextInt(BottomStyle.entries.size)].name,
        bottomColor = EXTENDED_OUTFIT_COLORS[r.nextInt(EXTENDED_OUTFIT_COLORS.size)],
        shoeStyle = ShoeStyle.entries[r.nextInt(ShoeStyle.entries.size)].name,
        shoeColor = ACCESSORY_COLORS[r.nextInt(ACCESSORY_COLORS.size)],
        bagStyle = BagStyle.entries[r.nextInt(BagStyle.entries.size)].name,
        bagColor = ACCESSORY_COLORS[r.nextInt(ACCESSORY_COLORS.size)],
        glassesOn = chosenGlasses != GlassesStyle.NONE,
        glassesStyle = chosenGlasses.name,
        glassesColor = ACCESSORY_COLORS[r.nextInt(ACCESSORY_COLORS.size)],
        blushOn = base.genderFrame == "FEMININE" && r.nextBoolean(),
        eyelinerOn = base.genderFrame == "FEMININE" && r.nextBoolean(),
        lipGloss = r.nextBoolean(),
        facialHair = if (base.genderFrame == "MASCULINE") FACIAL_HAIR_STYLES.map { it.second }[r.nextInt(FACIAL_HAIR_STYLES.size)] else "NONE"
    )
}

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
            ringAccessory = s("ringAccessory", fallback.ringAccessory),
            glassesStyle = s("glassesStyle", fallback.glassesStyle),
            glassesColor = s("glassesColor", fallback.glassesColor),
            shoeColor = s("shoeColor", fallback.shoeColor),
            bagColor = s("bagColor", fallback.bagColor),
            hairHighlightColor = obj.optString("hairHighlightColor", fallback.hairHighlightColor),
            eyebrowColor = obj.optString("eyebrowColor", fallback.eyebrowColor),
            lipGloss = b("lipGloss", fallback.lipGloss),
            eyelinerOn = b("eyelinerOn", fallback.eyelinerOn),
            blushOn = b("blushOn", fallback.blushOn),
            glbModelId = obj.optString("glbModelId", fallback.glbModelId)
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
