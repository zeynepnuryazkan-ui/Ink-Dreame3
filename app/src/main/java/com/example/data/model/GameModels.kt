package com.example.data.model

import kotlin.math.min
import kotlin.math.roundToInt

// --- Character Traits, Aspirations & Careers ---

enum class SimTrait(
    val label: String,
    val description: String,
    val hex: String
) {
    CREATIVE("Yaratıcı", "İlham daha hızlı dolar, resim & kitap geliri +%20.", "#35B5C4"),
    SOCIAL_BUTTERFLY("Sosyal Kelebek", "Arkadaşlık & romantik bağlar %30 daha hızlı gelişir.", "#E59535"),
    AMBITIOUS("Hırslı", "Kariyer terfileri ve iş maaşı +%20 artar.", "#4675D8"),
    ROMANTIC("Romantik", "Flört ve evlilik etkileşimleri ekstra mutlu eder.", "#C86475"),
    NEAT("Titiz", "Hijyen daha yavaş düşer, temiz ev ekstra keyif verir.", "#56C24A"),
    CHEERFUL("Neşeli", "Eğlence ve ruh hali her zaman daha pozitif kalır.", "#E7BE68"),
    FOODIE("Gurme", "Evde yemek pişirmek ekstra enerji & eğlence verir.", "#A84A35"),
    ACTIVE("Enerjik", "Koşarken daha az yorulur, enerji geç tükenir.", "#2E7D43")
}

enum class SimAspiration(
    val label: String,
    val subtitle: String,
    val bonusHint: String
) {
    BESTSELLER("Çok Satan Yazar", "Romanlar yazıp edebiyat dünyasında parlamak.", "+%15 kitap & yazı geliri"),
    SOULMATE("Ruh Eşi & Aile", "Büyük aşkı bulup sıcak bir yuva ve çocuk büyütmek.", "+%25 romantik & aile bonusu"),
    TYCOON("Kariyer Lideri", "Mesleğinde zirveye ulaşıp lüks bir malikâne kurmak.", "+%20 iş maaşı bonusu"),
    ARCHITECT("Usta Mimar", "Kendi elleriyle odalar, bahçe ve tasarım evler inşa etmek.", "İnşa & mobilya indirimi")
}

enum class SimCareer(
    val title: String,
    val venueName: String,
    val baseSalary: Long,
    val startHour: Int,
    val endHour: Int,
    val accentHex: String
) {
    WRITER("Yazar & Editör", "Moda Yayın Merkezi", 620L, 9, 16, "#A84A35"),
    DEVELOPER("Yazılım Mühendisi", "Teknopark Stüdyo", 880L, 9, 17, "#2F6E7E"),
    ARCHITECT("İç Mimar", "Karaköy Tasarım Ofisi", 790L, 10, 17, "#C99A4E"),
    CHEF("Baş Aşçı", "Sahil Bistro", 690L, 11, 18, "#4F6F61"),
    MUSICIAN("Sahne Müzisyeni", "Moda Konser Salonu", 740L, 14, 21, "#7C3E4F"),
    WORKER("Şantiye & Atölye İşçisi", "İş & Teknoloji Plazası", 640L, 8, 17, "#D4882A"),
    GAMER("Gamer & Esporcu", "İş & Teknoloji Plazası", 760L, 13, 22, "#7A42D8"),
    JUDGE("Hakim (Mahkeme)", "İstanbul Adliyesi", 1180L, 9, 17, "#8C6B32"),
    POLITICIAN("Halk Temsilcisi & Başkan", "Moda Meclis Konağı", 840L, 9, 18, "#245C73")
}

data class HomeTierSpec(
    val tier: Int,
    val title: String,
    val subtitle: String,
    val upgradeCost: Long,
    val hasPool: Boolean
)

val HOME_TIER_SPECS = listOf(
    HomeTierSpec(1, "Başlangıç Stüdyosu", "Moda'da sıcak 1+1 giriş katı", 0L, false),
    HomeTierSpec(2, "Moda Tasarım Evi", "Geniş salon & üst korniş detayı", 2400L, false),
    HomeTierSpec(3, "Köşe Teraslı Konak", "Zarif cephe & yüksek prestij", 5500L, false),
    HomeTierSpec(4, "Havuzlu Modern Villa", "Özel yüzme havuzu, şezlong & bahçe terası", 14500L, true),
    HomeTierSpec(5, "Havuzlu Boğaz Yalısı", "Mermer sütunlar, Boğaz terası & büyük havuz", 32000L, true)
)

fun homeTierSpecFor(tier: Int): HomeTierSpec =
    HOME_TIER_SPECS.firstOrNull { it.tier == tier } ?: HOME_TIER_SPECS.first()

enum class LiteraryBackground(
    val label: String,
    val description: String,
    val startMoney: Long,
    val startReputation: Int,
    val qualityBonus: Int
) {
    ROMANCI("Romancı", "Moda'da kendi hayatını ve hikâyesini kuran yazar.", 9500L, 12, 8),
    SAIR("Şair & Sanatçı", "Sanat, müzik ve estetik tutkunu duyarlı ruh.", 8200L, 18, 10),
    EDITOR("Tasarımcı & Editör", "Düzenli, bağlantıları güçlü şehir profesyoneli.", 13500L, 25, 6),
    GAZETECI("Kültür Gezgini", "İnsan ilişkileri güçlü, meraklı şehir kâşifi.", 11000L, 20, 5)
}

// --- Camera & Wall Cutaway Modes (Sims 4 Style) ---

enum class CameraMode(val label: String, val pitchRad: Float, val defaultDistance: Float) {
    ISOMETRIC("İzometrik", 0.56f, 20.5f),
    TPS("Üçüncü Şahıs", 0.30f, 9.2f),
    CLOSEUP("Yakın Plan", 0.20f, 5.4f);

    fun next(): CameraMode = entries[(ordinal + 1) % entries.size]
}

enum class WallVisibilityMode(val label: String) {
    CUTAWAY("Kesit Duvar"),
    FULL("Tam Duvar"),
    DOWN("Duvarlar İnik");

    fun next(): WallVisibilityMode = entries[(ordinal + 1) % entries.size]
}

// --- Sims 4 Needs, Moods & Speeds ---

enum class SimMood(
    val label: String,
    val plumbobHex: String,
    val badgeHex: String,
    val subtitle: String
) {
    INSPIRED("İlhamlı", "#35B5C4", "#1F6D78", "Yaratıcı fikirler akıyor"),
    ENERGIZED("Enerjik", "#62C370", "#2E7D43", "Hayatı keşfetmeye hazır"),
    FLIRTY("Romantik", "#E06D94", "#9E3B61", "Aşk ve yakınlık havası"),
    HAPPY("Mutlu", "#56C24A", "#3B7E34", "Her şey harika gidiyor"),
    FOCUSED("Odaklı", "#4675D8", "#2B4C8C", "İşine ve hedefine kilitlendi"),
    UNCOMFORTABLE("Rahatsız", "#E59535", "#9C5A16", "Bir ihtiyacı karşılanmayı bekliyor"),
    STRESSED("Tükenmiş", "#D64545", "#8F2626", "Açlık, uyku veya hijyen kritik!")
}

fun computeSimMood(profile: PlayerProfile, activeAction: String? = null): SimMood {
    val lowest = minOf(profile.hunger, profile.energy, profile.hygiene, profile.funNeed, profile.socialNeed)
    return when {
        lowest < 16 -> SimMood.STRESSED
        lowest < 34 -> SimMood.UNCOMFORTABLE
        activeAction?.contains("Flört", ignoreCase = true) == true || activeAction?.contains("Öp", ignoreCase = true) == true -> SimMood.FLIRTY
        profile.isWorking || activeAction?.contains("Yaz", ignoreCase = true) == true -> SimMood.FOCUSED
        profile.inspiration >= 78 -> SimMood.INSPIRED
        profile.energy >= 78 && profile.funNeed >= 70 -> SimMood.ENERGIZED
        else -> SimMood.HAPPY
    }
}

enum class SimSpeed(val label: String, val multiplier: Float) {
    PAUSED("Duraklat", 0f),
    NORMAL("1x", 1f),
    FAST("2x", 2.5f),
    ULTRA("3x", 5.0f)
}

enum class TimeMood(val label: String, val displayHour: Int) {
    MORNING("Güneşli", 11),
    GOLDEN("Altın Saat", 18),
    NIGHT("Gece", 22);

    fun next(): TimeMood = entries[(ordinal + 1) % entries.size]
}

enum class WeatherKind(val label: String) {
    CLEAR("Güneşli"),
    CLOUDY("Bulutlu"),
    RAIN("Yağmurlu");

    fun next(): WeatherKind = entries[(ordinal + 1) % entries.size]
}

// --- Sims 4 Grid House Architecture (Walls, Doors, Windows, Rooms, Floors) ---

const val HOME_GRID_COLS = 10
const val HOME_GRID_ROWS = 8
const val HOME_TILE_SIZE = 1.65f
const val HOME_LOT_CENTER_X = 0f
const val HOME_LOT_CENTER_Z = 0f
const val HOME_LOT_WIDTH = HOME_GRID_COLS * HOME_TILE_SIZE
const val HOME_LOT_DEPTH = HOME_GRID_ROWS * HOME_TILE_SIZE

enum class WallOrientation {
    NORTH, // Horizontal edge at top of tile (gx, gz) -> runs along X
    WEST   // Vertical edge at left of tile (gx, gz) -> runs along Z
}

enum class WallKind(val label: String, val price: Long) {
    SOLID("Dolu Duvar", 120L),
    DOOR("Kapılı Duvar", 240L),
    WINDOW("Pencereli Duvar", 210L)
}

data class HomeWallSegment(
    val id: String,
    val userId: String,
    val gridX: Int,
    val gridZ: Int,
    val orientation: WallOrientation,
    val kind: WallKind = WallKind.SOLID
)

enum class RoomPreset(val label: String, val wTiles: Int, val dTiles: Int, val price: Long, val desc: String) {
    BEDROOM("Yatak Odası", 4, 3, 950L, "4x3 duvar, kapı, pencere ve yatak"),
    KITCHEN("Mutfak", 4, 3, 1100L, "4x3 duvar, buzdolabı ve ocak"),
    BATHROOM("Banyo", 3, 3, 850L, "3x3 duvar, duş ve klozet"),
    STUDY("Çalışma Odası", 3, 3, 900L, "3x3 duvar, masa ve kitaplık")
}

enum class HomeFloorStyle(
    val label: String,
    val primaryHex: String,
    val altHex: String,
    val price: Long
) {
    OAK_PARQUET("Meşe Parke", "#C49A6C", "#B68C5E", 0L),
    VINTAGE_TILE("Moda Karo", "#DDD3BE", "#C4B79E", 350L),
    MARBLE_MOSAIC("Mermer", "#EAE8E3", "#CFD7DD", 650L),
    ANATOLIAN_RUG("Sıcak Halı", "#9F4D3A", "#C99A4E", 500L)
}

enum class HomeWallStyle(
    val label: String,
    val wallHex: String,
    val trimHex: String,
    val price: Long
) {
    WARM_PLASTER("Krem Sıva", "#F3E9D8", "#D4C6AF", 0L),
    SAGE_PAINT("Adaçayı", "#C4D5C7", "#92AB97", 300L),
    LOFT_BRICK("Tuğla Loft", "#B06552", "#7D4436", 550L),
    NAVY_SALON("Gece Mavisi", "#394D63", "#C99A4E", 750L)
}

enum class FurnitureCategory(val label: String) {
    COMFORT("Konfor"),
    KITCHEN("Mutfak"),
    BATH("Banyo"),
    SKILL("Hobi & İş"),
    DECOR("Dekor")
}

enum class FurnitureKind(
    val label: String,
    val category: FurnitureCategory,
    val price: Long,
    val actionLabel: String,
    val needHint: String,
    val primaryHex: String,
    val accentHex: String,
    val comfortScore: Int
) {
    BED("Çift Kişilik Yatak", FurnitureCategory.COMFORT, 900L, "Uyu & Dinlen", "+50 Enerji", "#2F6E7E", "#FBF6EC", 16),
    CRIB("Bebek / Çocuk Yatağı", FurnitureCategory.COMFORT, 650L, "Çocukla İlgilen", "Çocuk bakımı & neşe", "#E5B96B", "#FFF8ED", 14),
    SOFA("Lüks Kanepe", FurnitureCategory.COMFORT, 750L, "Kestir & Dinlen", "+24 Enerji, +20 Eğlence", "#A84A35", "#E2B862", 14),
    TV_UNIT("Akıllı TV & Konsol", FurnitureCategory.COMFORT, 1100L, "Film İzle", "+36 Eğlence", "#232830", "#63C6E8", 15),
    FRIDGE("Buzdolabı", FurnitureCategory.KITCHEN, 850L, "Atıştırmalık Al", "+38 Açlık", "#E7ECEF", "#9AA5AE", 10),
    STOVE("Fırın & Ocak", FurnitureCategory.KITCHEN, 950L, "Yemek Pişir", "+60 Açlık & Yemek Üret", "#3D444C", "#E07A48", 12),
    DINING_TABLE("Yemek Masası", FurnitureCategory.KITCHEN, 620L, "Keyifle Yemek Ye", "+32 Açlık, +14 Sosyal", "#7A4E2F", "#F2E6D0", 11),
    ESPRESSO("Espresso Barı", FurnitureCategory.KITCHEN, 550L, "Kahve Hazırla", "+26 Enerji, +14 İlham", "#353C42", "#C99A4E", 10),
    SHOWER("Cam Duşakabin", FurnitureCategory.BATH, 780L, "Duş Al", "+60 Hijyen", "#D8EFF5", "#86B5C4", 12),
    BATHTUB("Köpüklü Küvet", FurnitureCategory.BATH, 980L, "Köpüklü Banyo", "+65 Hijyen, +18 Eğlence", "#F7F5F0", "#8CD5DE", 16),
    TOILET("Porselen Lavabo", FurnitureCategory.BATH, 420L, "El Yüz Yıka", "+28 Hijyen", "#FAF9F5", "#B5C2C9", 8),
    DESK("Bilgisayarlı Masa", FurnitureCategory.SKILL, 650L, "Yazı / İş Çalış", "+İlham, +Para & Taslak", "#7A4E2F", "#87C4DE", 12),
    BOOKCASE("Ceviz Kitaplık", FurnitureCategory.SKILL, 620L, "Kitap Oku", "+26 İlham, +20 Eğlence", "#5C3A21", "#C99A4E", 12),
    EASEL("Ressam Şövalesi", FurnitureCategory.SKILL, 580L, "Tablo Çiz", "+28 İlham, Envantere Tablo", "#8C5E3C", "#E89B4E", 13),
    PIANO("Kuyruklu Piyano", FurnitureCategory.SKILL, 1550L, "Piyano Çal", "+40 Eğlence, +22 İlham", "#1E2228", "#FBF6EC", 24),
    PLANT("Monstera Saksı", FurnitureCategory.DECOR, 220L, "Bitkiyi Sula", "+12 İlham & Oda Huzuru", "#4F6F61", "#A84A35", 7),
    LAMP("Pirinç Lambader", FurnitureCategory.DECOR, 260L, "Işığı Aç/Kıs", "+10 Konfor", "#C99A4E", "#FFF2C2", 6),
    RUG("El Dokuma Halı", FurnitureCategory.DECOR, 340L, "Odayı Güzelleştir", "+14 Konfor", "#9E3B33", "#E5B96B", 14)
}

data class PlacedFurniture(
    val id: String,
    val userId: String,
    val kind: FurnitureKind,
    val gridX: Int,
    val gridZ: Int,
    val rotationQuarter: Int = 0
)

fun homeGridToWorld(gridX: Int, gridZ: Int): Pair<Float, Float> {
    val wx = HOME_LOT_CENTER_X + (gridX.coerceIn(0, HOME_GRID_COLS - 1) - (HOME_GRID_COLS - 1) * 0.5f) * HOME_TILE_SIZE
    val wz = HOME_LOT_CENTER_Z + (gridZ.coerceIn(0, HOME_GRID_ROWS - 1) - (HOME_GRID_ROWS - 1) * 0.5f) * HOME_TILE_SIZE
    return wx to wz
}

fun worldToHomeGrid(wx: Float, wz: Float): Pair<Int, Int>? {
    val minX = HOME_LOT_CENTER_X - HOME_LOT_WIDTH * 0.5f
    val maxX = HOME_LOT_CENTER_X + HOME_LOT_WIDTH * 0.5f
    val minZ = HOME_LOT_CENTER_Z - HOME_LOT_DEPTH * 0.5f
    val maxZ = HOME_LOT_CENTER_Z + HOME_LOT_DEPTH * 0.5f
    if (wx < minX || wx > maxX || wz < minZ || wz > maxZ) return null
    val gx = ((wx - minX) / HOME_TILE_SIZE).toInt().coerceIn(0, HOME_GRID_COLS - 1)
    val gz = ((wz - minZ) / HOME_TILE_SIZE).toInt().coerceIn(0, HOME_GRID_ROWS - 1)
    return gx to gz
}

fun wallEdgeWorldCenter(gridX: Int, gridZ: Int, orientation: WallOrientation): Pair<Float, Float> {
    val minX = HOME_LOT_CENTER_X - HOME_LOT_WIDTH * 0.5f
    val minZ = HOME_LOT_CENTER_Z - HOME_LOT_DEPTH * 0.5f
    return when (orientation) {
        WallOrientation.NORTH -> (minX + (gridX + 0.5f) * HOME_TILE_SIZE) to (minZ + gridZ * HOME_TILE_SIZE)
        WallOrientation.WEST -> (minX + gridX * HOME_TILE_SIZE) to (minZ + (gridZ + 0.5f) * HOME_TILE_SIZE)
    }
}

const val HOUSE_INTERIOR_MIN_X = -6.60f
const val HOUSE_INTERIOR_MAX_X = 6.60f
const val HOUSE_INTERIOR_MIN_Z = -4.95f
const val HOUSE_INTERIOR_MAX_Z = 4.95f

const val POOL_CENTER_X = 8.05f
const val POOL_CENTER_Z = -0.80f
const val POOL_HALF_W = 1.25f
const val POOL_HALF_D = 2.75f

const val FRONT_DOOR_X = -0.825f
const val FRONT_DOOR_Z = 4.95f
const val FRONT_PORCH_X = -0.825f
const val FRONT_PORCH_Z = 6.4f
const val FRONT_SIDEWALK_Z = 8.5f

fun isInsideHouse(x: Float, z: Float, margin: Float = 0.05f): Boolean {
    return x >= (HOUSE_INTERIOR_MIN_X + margin) &&
           x <= (HOUSE_INTERIOR_MAX_X - margin) &&
           z >= (HOUSE_INTERIOR_MIN_Z + margin) &&
           z <= (HOUSE_INTERIOR_MAX_Z - margin)
}

enum class HomeRoomZone(
    val label: String,
    val floorPrimaryHex: String,
    val floorAltHex: String,
    val floorSpec: Float
) {
    LIVING("Salon", "#C69D70", "#B78C5F", 0.24f),
    HALLWAY("Koridor", "#DED5C5", "#CEC4B1", 0.28f),
    KITCHEN("Mutfak", "#ECE6DB", "#D9D0C2", 0.38f),
    BEDROOM("Yatak Odası", "#BC9165", "#AE8357", 0.22f),
    BATHROOM("Banyo", "#EBF1F3", "#D2DFE4", 0.54f),
    BALCONY("Balkon", "#CBB39B", "#B79E86", 0.16f),
    PORCH("Giriş Verandası", "#CDC4B6", "#B9AFA1", 0.14f),
    YARD("Bahçe", "#69905C", "#577A4C", 0.03f)
}

fun homeRoomZoneAt(gx: Int, gz: Int): HomeRoomZone = when {
    gx in 1..4 && gz in 1..3 -> HomeRoomZone.BEDROOM
    gx in 5..8 && gz in 1..3 -> HomeRoomZone.BATHROOM
    gx in 1..3 && gz in 4..6 -> HomeRoomZone.LIVING
    gx in 4..5 && gz in 4..6 -> HomeRoomZone.HALLWAY
    gx in 6..8 && gz in 4..6 -> HomeRoomZone.KITCHEN
    gx in 1..3 && gz == 7 -> HomeRoomZone.BALCONY
    gx in 4..5 && gz == 7 -> HomeRoomZone.PORCH
    else -> HomeRoomZone.YARD
}

fun homeRoomLabelAtWorld(x: Float, z: Float): String? {
    val grid = worldToHomeGrid(x, z) ?: return null
    val zone = homeRoomZoneAt(grid.first, grid.second)
    return if (zone == HomeRoomZone.YARD) null else zone.label
}

/**
 * Full 6-zone walkable starter house:
 * - Yatak Odası (gx 1..4, gz 1..3)
 * - Banyo (gx 5..8, gz 1..3)
 * - Salon (gx 1..3, gz 4..6)
 * - Koridor (gx 4..5, gz 4..6)
 * - Mutfak (gx 6..8, gz 4..6)
 * - Balkon (gx 1..3, gz 7) + Giriş Verandası (gx 4..5, gz 7)
 * Every room connects through hinged interactive doors with clear walking lanes.
 */
fun buildStarterHouseWalls(userId: String): List<HomeWallSegment> {
    val walls = mutableListOf<HomeWallSegment>()
    fun addWall(gx: Int, gz: Int, o: WallOrientation, kind: WallKind = WallKind.SOLID) {
        val id = "w_${userId}_${o.name}_${gx}_${gz}"
        walls += HomeWallSegment(id, userId, gx, gz, o, kind)
    }
    // Outer north wall (gz=1) & south wall (gz=7)
    for (gx in 1..8) {
        val northKind = if (gx == 2 || gx == 7) WallKind.WINDOW else WallKind.SOLID
        addWall(gx, 1, WallOrientation.NORTH, northKind)
        val southKind = when (gx) {
            2 -> WallKind.DOOR     // Salon -> Balkon door
            4 -> WallKind.DOOR     // Giriş Verandası -> Koridor main front door
            1, 3, 6, 8 -> WallKind.WINDOW
            else -> WallKind.SOLID
        }
        addWall(gx, 7, WallOrientation.NORTH, southKind)
    }
    // Outer west wall (gx=1) & east wall (gx=9)
    for (gz in 1..6) {
        val westKind = if (gz == 2 || gz == 5) WallKind.WINDOW else WallKind.SOLID
        addWall(1, gz, WallOrientation.WEST, westKind)
        val eastKind = if (gz == 2 || gz == 5) WallKind.WINDOW else WallKind.SOLID
        addWall(9, gz, WallOrientation.WEST, eastKind)
    }
    // Upper divider: Yatak Odası (1..4) | Banyo (5..8)
    for (gz in 1..3) {
        addWall(5, gz, WallOrientation.WEST, WallKind.SOLID)
    }
    // Horizontal divider between Upper (Bedroom/Bathroom) & Lower (Salon/Koridor/Mutfak)
    for (gx in 1..8) {
        val kind = when (gx) {
            4 -> WallKind.DOOR // Koridor -> Yatak Odası
            5 -> WallKind.DOOR // Koridor -> Banyo
            else -> WallKind.SOLID
        }
        addWall(gx, 4, WallOrientation.NORTH, kind)
    }
    // Lower dividers framing Koridor (gx 4..5, gz 4..6)
    for (gz in 4..6) {
        val salonWallKind = if (gz == 4) WallKind.DOOR else WallKind.SOLID // Koridor -> Salon
        addWall(4, gz, WallOrientation.WEST, salonWallKind)
        val kitchenWallKind = if (gz == 4) WallKind.DOOR else WallKind.SOLID // Koridor -> Mutfak
        addWall(6, gz, WallOrientation.WEST, kitchenWallKind)
    }
    return walls
}

fun buildStarterHouseFurniture(userId: String): List<PlacedFurniture> = listOf(
    // Yatak Odası (gx 1..4, gz 1..3) — clear lane at (4,3) for Bedroom door (4,4,N)
    PlacedFurniture("home_bed_$userId", userId, FurnitureKind.BED, gridX = 2, gridZ = 1, rotationQuarter = 0),
    PlacedFurniture("home_lamp_$userId", userId, FurnitureKind.LAMP, gridX = 1, gridZ = 1, rotationQuarter = 0),
    PlacedFurniture("home_book_$userId", userId, FurnitureKind.BOOKCASE, gridX = 3, gridZ = 1, rotationQuarter = 0),
    PlacedFurniture("home_desk_$userId", userId, FurnitureKind.DESK, gridX = 1, gridZ = 3, rotationQuarter = 1),
    PlacedFurniture("home_rug_bed_$userId", userId, FurnitureKind.RUG, gridX = 2, gridZ = 2, rotationQuarter = 0),
    // Banyo (gx 5..8, gz 1..3) — clear lane at (5,3) for Bathroom door (5,4,N)
    PlacedFurniture("home_shower_$userId", userId, FurnitureKind.SHOWER, gridX = 8, gridZ = 1, rotationQuarter = 0),
    PlacedFurniture("home_tub_$userId", userId, FurnitureKind.BATHTUB, gridX = 7, gridZ = 2, rotationQuarter = 0),
    PlacedFurniture("home_toilet_$userId", userId, FurnitureKind.TOILET, gridX = 6, gridZ = 1, rotationQuarter = 0),
    PlacedFurniture("home_bath_plant_$userId", userId, FurnitureKind.PLANT, gridX = 8, gridZ = 3, rotationQuarter = 0),
    // Salon (gx 1..3, gz 4..6) — clear lane at (3,4) for Salon door and (2,6) for Balcony door
    PlacedFurniture("home_sofa_$userId", userId, FurnitureKind.SOFA, gridX = 1, gridZ = 5, rotationQuarter = 1),
    PlacedFurniture("home_tv_$userId", userId, FurnitureKind.TV_UNIT, gridX = 3, gridZ = 5, rotationQuarter = 3),
    PlacedFurniture("home_rug_living_$userId", userId, FurnitureKind.RUG, gridX = 2, gridZ = 5, rotationQuarter = 0),
    PlacedFurniture("home_living_plant_$userId", userId, FurnitureKind.PLANT, gridX = 1, gridZ = 6, rotationQuarter = 0),
    // Koridor (gx 4..5, gz 4..6) — central walkway unobstructed
    PlacedFurniture("home_hall_rug_$userId", userId, FurnitureKind.RUG, gridX = 4, gridZ = 5, rotationQuarter = 0),
    PlacedFurniture("home_hall_plant_$userId", userId, FurnitureKind.PLANT, gridX = 5, gridZ = 6, rotationQuarter = 0),
    // Mutfak (gx 6..8, gz 4..6) — clear lane at (6,4) for Kitchen door
    PlacedFurniture("home_stove_$userId", userId, FurnitureKind.STOVE, gridX = 7, gridZ = 4, rotationQuarter = 0),
    PlacedFurniture("home_fridge_$userId", userId, FurnitureKind.FRIDGE, gridX = 8, gridZ = 4, rotationQuarter = 0),
    PlacedFurniture("home_espresso_$userId", userId, FurnitureKind.ESPRESSO, gridX = 8, gridZ = 5, rotationQuarter = 3),
    PlacedFurniture("home_dining_$userId", userId, FurnitureKind.DINING_TABLE, gridX = 7, gridZ = 6, rotationQuarter = 0),
    // Balkon (gx 1..3, gz 7) — clear exit at (2,7)
    PlacedFurniture("home_balcony_plant_$userId", userId, FurnitureKind.PLANT, gridX = 1, gridZ = 7, rotationQuarter = 0),
    PlacedFurniture("home_balcony_lamp_$userId", userId, FurnitureKind.LAMP, gridX = 3, gridZ = 7, rotationQuarter = 0)
)

fun furnitureHalfExtents(kind: FurnitureKind): Pair<Float, Float> = when (kind) {
    FurnitureKind.RUG -> 0f to 0f // Walkable carpet
    FurnitureKind.FRIDGE -> 0.46f to 0.42f
    FurnitureKind.STOVE -> 0.48f to 0.40f
    FurnitureKind.BED -> 0.70f to 0.74f
    FurnitureKind.CRIB -> 0.54f to 0.44f
    FurnitureKind.SOFA -> 0.72f to 0.40f
    FurnitureKind.TV_UNIT -> 0.68f to 0.28f
    FurnitureKind.DINING_TABLE -> 0.62f to 0.52f
    FurnitureKind.ESPRESSO -> 0.46f to 0.34f
    FurnitureKind.SHOWER -> 0.56f to 0.56f
    FurnitureKind.BATHTUB -> 0.68f to 0.40f
    FurnitureKind.TOILET -> 0.38f to 0.32f
    FurnitureKind.DESK -> 0.66f to 0.42f
    FurnitureKind.BOOKCASE -> 0.62f to 0.24f
    FurnitureKind.EASEL -> 0.40f to 0.40f
    FurnitureKind.PIANO -> 0.70f to 0.50f
    FurnitureKind.PLANT -> 0.26f to 0.26f
    FurnitureKind.LAMP -> 0.22f to 0.22f
}

fun furnitureRotatedExtents(kind: FurnitureKind, rotationQuarter: Int): Pair<Float, Float> {
    val (hx, hz) = furnitureHalfExtents(kind)
    return if (rotationQuarter % 2 == 1) hz to hx else hx to hz
}

fun furnitureFrontSpot(item: PlacedFurniture): Pair<Float, Float> {
    val (fx, fz) = homeGridToWorld(item.gridX, item.gridZ)
    val (_, extZ) = furnitureHalfExtents(item.kind)
    val standDist = (extZ + 0.46f).coerceAtLeast(0.68f)
    val rad = ((item.rotationQuarter % 4) * kotlin.math.PI / 2.0).toFloat()
    val dx = kotlin.math.sin(rad) * standDist
    val dz = kotlin.math.cos(rad) * standDist
    return (fx + dx) to (fz + dz)
}

fun resolveFurnitureCollision(
    oldX: Float,
    oldZ: Float,
    targetX: Float,
    targetZ: Float,
    furniture: List<PlacedFurniture>,
    radius: Float = 0.26f
): Pair<Float, Float> {
    if (furniture.isEmpty()) return targetX to targetZ
    var rx = targetX
    var rz = targetZ
    for (item in furniture) {
        val (hx, hz) = furnitureRotatedExtents(item.kind, item.rotationQuarter)
        if (hx <= 0.01f || hz <= 0.01f) continue
        val (fx, fz) = homeGridToWorld(item.gridX, item.gridZ)
        val minX = fx - hx - radius
        val maxX = fx + hx + radius
        val minZ = fz - hz - radius
        val maxZ = fz + hz + radius
        if (rx in minX..maxX && rz in minZ..maxZ) {
            val wasInside = oldX in minX..maxX && oldZ in minZ..maxZ
            if (wasInside) {
                // Escape toward nearest outside face so Sim never stays trapped inside an appliance
                val dLeft = kotlin.math.abs(rx - minX)
                val dRight = kotlin.math.abs(maxX - rx)
                val dTop = kotlin.math.abs(rz - minZ)
                val dBot = kotlin.math.abs(maxZ - rz)
                when (minOf(dLeft, dRight, dTop, dBot)) {
                    dLeft -> rx = minX - 0.03f
                    dRight -> rx = maxX + 0.03f
                    dTop -> rz = minZ - 0.03f
                    else -> rz = maxZ + 0.03f
                }
            } else {
                val prevXClear = oldX !in minX..maxX
                val prevZClear = oldZ !in minZ..maxZ
                if (prevXClear && !prevZClear) {
                    rx = if (oldX < fx) minX - 0.01f else maxX + 0.01f
                } else if (prevZClear && !prevXClear) {
                    rz = if (oldZ < fz) minZ - 0.01f else maxZ + 0.01f
                } else {
                    if (kotlin.math.abs(rx - fx) > kotlin.math.abs(rz - fz)) {
                        rx = if (oldX < fx) minX - 0.01f else maxX + 0.01f
                    } else {
                        rz = if (oldZ < fz) minZ - 0.01f else maxZ + 0.01f
                    }
                }
            }
        }
    }
    return rx to rz
}

fun doesLineCrossBox(
    x1: Float, z1: Float,
    x2: Float, z2: Float,
    minX: Float, maxX: Float,
    minZ: Float, maxZ: Float
): Boolean {
    if (x1 in minX..maxX && z1 in minZ..maxZ) return true
    if (x2 in minX..maxX && z2 in minZ..maxZ) return true

    val dx = x2 - x1
    val dz = z2 - z1
    if (kotlin.math.abs(dx) < 1e-5f && kotlin.math.abs(dz) < 1e-5f) return false

    var t0 = 0f
    var t1 = 1f
    val p = floatArrayOf(-dx, dx, -dz, dz)
    val q = floatArrayOf(x1 - minX, maxX - x1, z1 - minZ, maxZ - z1)

    for (i in 0..3) {
        if (kotlin.math.abs(p[i]) < 1e-6f) {
            if (q[i] < 0f) return false
        } else {
            val t = q[i] / p[i]
            if (p[i] < 0f) {
                if (t > t1) return false
                if (t > t0) t0 = t
            } else {
                if (t < t0) return false
                if (t < t1) t1 = t
            }
        }
    }
    return t0 <= t1 && t1 >= 0f && t0 <= 1f
}

fun resolveWallCollision(
    oldX: Float,
    oldZ: Float,
    targetX: Float,
    targetZ: Float,
    walls: List<HomeWallSegment>,
    radius: Float = 0.30f,
    openDoorIds: Set<String> = emptySet(),
    blockClosedDoors: Boolean = false
): Pair<Float, Float> {
    if (walls.isEmpty()) return targetX.coerceIn(-58f, 58f) to targetZ.coerceIn(-58f, 58f)

    val solidWalls = walls.filter { w ->
        if (w.kind != WallKind.DOOR) true
        else blockClosedDoors && w.id !in openDoorIds
    }
    if (solidWalls.isEmpty()) return targetX.coerceIn(-58f, 58f) to targetZ.coerceIn(-58f, 58f)

    val halfTile = HOME_TILE_SIZE * 0.5f
    val halfThick = 0.08f + radius

    // 1. Resolve X movement
    var resolvedX = targetX
    val dx = targetX - oldX
    if (kotlin.math.abs(dx) > 1e-4f) {
        for (w in solidWalls) {
            val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
            if (w.orientation == WallOrientation.WEST) {
                val zMin = wz - halfTile + 0.02f
                val zMax = wz + halfTile - 0.02f
                if (oldZ in zMin..zMax) {
                    val stopX = if (dx > 0f) wx - halfThick else wx + halfThick
                    if (dx > 0f && oldX <= wx && targetX > stopX) {
                        resolvedX = minOf(resolvedX, stopX)
                    } else if (dx < 0f && oldX >= wx && targetX < stopX) {
                        resolvedX = maxOf(resolvedX, stopX)
                    }
                }
            }
        }
    }

    // 2. Resolve Z movement
    var resolvedZ = targetZ
    val dz = targetZ - oldZ
    if (kotlin.math.abs(dz) > 1e-4f) {
        for (w in solidWalls) {
            val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
            if (w.orientation == WallOrientation.NORTH) {
                val xMin = wx - halfTile + 0.02f
                val xMax = wx + halfTile - 0.02f
                if (resolvedX in xMin..xMax) {
                    val stopZ = if (dz > 0f) wz - halfThick else wz + halfThick
                    if (dz > 0f && oldZ <= wz && targetZ > stopZ) {
                        resolvedZ = minOf(resolvedZ, stopZ)
                    } else if (dz < 0f && oldZ >= wz && targetZ < stopZ) {
                        resolvedZ = maxOf(resolvedZ, stopZ)
                    }
                }
            }
        }
    }

    // 3. Anti-stick escape check
    for (w in solidWalls) {
        val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
        if (w.orientation == WallOrientation.NORTH) {
            val xMin = wx - halfTile
            val xMax = wx + halfTile
            val zMin = wz - halfThick
            val zMax = wz + halfThick
            if (resolvedX in xMin..xMax && resolvedZ in zMin..zMax) {
                resolvedZ = if (oldZ < wz) wz - halfThick - 0.05f else wz + halfThick + 0.05f
            }
        } else {
            val zMin = wz - halfTile
            val zMax = wz + halfTile
            val xMin = wx - halfThick
            val xMax = wx + halfThick
            if (resolvedX in xMin..xMax && resolvedZ in zMin..zMax) {
                resolvedX = if (oldX < wx) wx - halfThick - 0.05f else wx + halfThick + 0.05f
            }
        }
    }

    return resolvedX.coerceIn(-58f, 58f) to resolvedZ.coerceIn(-58f, 58f)
}

// --- Neighborhood Places around the Home Lot ---

enum class DistrictVenue(
    val title: String,
    val subtitle: String,
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val roofHex: String,
    val wallHex: String,
    val districtLabel: String = "Kadıköy–Moda",
    val isPublisher: Boolean = false,
    val publisherHouseName: String = ""
) {
    CAFE("Moda Kafe", "Kahve, kruvasan & sosyalleşme", -18.2f, -16.8f, 7.6f, 6.0f, 4.8f, "#A84A35", "#F3E8D4", "Kadıköy–Moda"),
    TEA_GARDEN("Moda Çay Bahçesi", "Semaver çayı, deniz havası & ilham", -18.5f, 16.8f, 8.2f, 5.6f, 1.4f, "#2F6E7E", "#EFE6D2", "Kadıköy Sahil"),
    PARK("Sahil Parkı", "Yürüyüş, koşu & temiz hava", -28.6f, 16.9f, 8.2f, 5.8f, 2.2f, "#4F6F61", "#DCE8D5", "Kadıköy Sahil"),
    BOOKSTORE("Sahaflar Kitapçısı", "Nadir kitaplar & +%25 yazı bonusu", -28.2f, -16.8f, 7.8f, 6.2f, 5.4f, "#3A5A6B", "#ECE5D5", "Cağaloğlu"),
    APARTMENT("Moda Apartmanı", "Çok katlı İstanbul apartmanı, lobi & komşular", -39.4f, 0.0f, 7.4f, 6.2f, 11.2f, "#7A4B3C", "#F0E4D2", "Kadıköy–Moda"),
    LIBRARY("Moda Kütüphanesi", "Sessiz okuma salonu & +%30 ilham bonusu", 42.4f, -17.0f, 8.0f, 6.2f, 6.8f, "#2E5468", "#EFECE4", "Merkez Bulvar"),
    RESTAURANT("Sahil Restoranı", "Akşam yemeği, şef mutfağı & sohbet", -41.4f, 16.8f, 7.8f, 5.8f, 5.2f, "#8D342E", "#F6ECE0", "Kadıköy Sahil"),
    OFFICE("Kariyer Merkezi", "İşe git, toplantı & terfi", 18.2f, -17.0f, 7.8f, 6.4f, 9.2f, "#2F4E68", "#E3E7EC", "Merkez Bulvar"),
    MARKET("Tasarım & Kuyumcu", "Yüzük, hediye & taze gıda", 18.2f, 16.6f, 7.2f, 5.4f, 5.2f, "#C99A4E", "#F5EFE2", "Bahariye"),
    BAKKAL("Moda Bakkalı", "Ekmek, çay, süt, meyve & günlük ihtiyaç", 9.8f, 16.6f, 5.4f, 4.6f, 3.8f, "#2E8B57", "#FAF3E3", "Kadıköy–Moda"),
    PIER("Marmara İskelesi", "Vapur, gün batımı & evlilik teklifi", 0.0f, 25.8f, 6.6f, 9.2f, 0.8f, "#8A6240", "#A67C52", "Marmara Kıyısı"),
    PUB_MODA_CIZGI("Moda Çizgi Yayınları", "Yayınevi · Modern Şehir Edebiyatı", 28.5f, 16.7f, 7.4f, 5.6f, 6.0f, "#A84A35", "#F4ECE0", "Kadıköy–Moda", true, "Moda Çizgi Yayınları"),
    PUB_ANADOLU("Anadolu Kültür", "Yayınevi · Şiir, Deneme & Felsefe", -38.8f, -17.0f, 7.8f, 6.4f, 6.8f, "#4F6F61", "#EDE6D8", "Cağaloğlu / Babıâli", true, "Anadolu Kültür"),
    PUB_PERA("Pera Edebiyat", "Yayınevi · Çağdaş Roman & Öykü", -24.0f, -31.0f, 8.6f, 6.8f, 8.4f, "#7C3E4F", "#F2E9DF", "Beyoğlu / Pera", true, "Pera Edebiyat"),
    PUB_BOSPHORUS("Bosphorus Kitap", "Yayınevi · Tarihi Kurgu & Anı", 28.5f, -17.0f, 7.8f, 6.4f, 7.8f, "#2F6E7E", "#E7ECF0", "Karaköy / Galata", true, "Bosphorus Kitap"),
    PUB_MARMARA("Marmara Prestige", "Yayınevi · Çok Satan & Çeviri", 22.0f, -31.0f, 9.0f, 7.0f, 10.6f, "#1B2A38", "#EFE8D6", "Beşiktaş / Boğaz", true, "Marmara Prestige"),
    PUB_DERGAH("Dergâh & Şehir Monografileri", "Yayınevi · Tarih, Şiir & Şehir Kültürü", 4.0f, 62.0f, 7.8f, 6.2f, 7.4f, "#2A6E55", "#EDEAE2", "Üsküdar / Salacak", true, "Dergâh & Şehir Monografileri"),
    PUB_BABIALI_CINAR("Babıâli Çınar Yayınları", "Yayınevi · Büyük Dağıtım & Tarihi Roman", -32.0f, 63.0f, 8.4f, 6.6f, 8.8f, "#8A4E28", "#EFECE6", "Eminönü / Babıâli", true, "Babıâli Çınar Yayınları"),
    PUB_ADA_ESINTISI("Ada Esintisi Yayınları", "Yayınevi · Ada Hikâyeleri & Doğa Edebiyatı", 38.0f, 48.0f, 8.0f, 6.4f, 6.6f, "#3B7A8C", "#F4F7F8", "Büyükada / Adalar", true, "Ada Esintisi Yayınları"),
    HOSPITAL("Moda Hastanesi", "Muayene, enerji & acil şifa", -20.0f, 0.0f, 8.2f, 6.6f, 7.6f, "#D64545", "#F7F9FB", "Kadıköy–Moda"),
    PHARMACY("Moda Eczanesi", "İlaç, vitamin & hijyen seti", -31.5f, 0.0f, 6.4f, 5.4f, 4.6f, "#2E8B57", "#F6FAF7", "Kadıköy–Moda"),
    WORKPLACE("İş & Teknoloji Plazası", "İşçi, Gamer & Mühendis çalışma ofisleri", 20.0f, 0.0f, 7.8f, 6.4f, 11.2f, "#2B4C7E", "#DCE4EC", "Merkez Bulvar"),
    COURTHOUSE("İstanbul Adliyesi", "Hakim davaları & Mal Ayrılığı sözleşmesi", 30.0f, 0.0f, 8.2f, 6.8f, 8.4f, "#8C6B32", "#EFECE6", "Merkez Bulvar"),
    CITY_COUNCIL("Moda Meclis Konağı", "Seçimler, kurgusal meclis üyeleri & şehir kararları", 42.4f, 0.0f, 8.0f, 6.4f, 8.8f, "#245C73", "#F4EFE2", "Merkez Bulvar"),
    CINEMA("Moda Sineması", "Vizyon filmleri, patlamış mısır & eğlence", 43.2f, 16.6f, 8.0f, 6.2f, 6.4f, "#8F2438", "#2B2330", "Kadıköy Sahil"),
    HAYDARPASA_STATION("Haydarpaşa & Sirkeci Garı", "Uluslararası ekspres trenler & yurtdışı bilet gişesi", 0.0f, -31.5f, 12.8f, 5.8f, 9.6f, "#8C4A32", "#EFE6D4", "Tarihi Gar")
}

// Compatibility alias for existing panels referencing VenueId/IstanbulDistrict
enum class IstanbulDistrict(
    val title: String,
    val subtitle: String,
    val shortTitle: String,
    val accentHex: String,
    val groundHex: String
) {
    MODA_BAHARIYE("Moda & Sahil", "Yaşam, Ev & Sosyalleşme", "Moda", "#A84A35", "#E5D8C0"),
    KADIKOY_SAHIL("Marmara Kıyısı", "İskele, Park & Kafe", "Sahil", "#2F6E7E", "#DDD2BD"),
    CAGALOGLU("Merkez Bulvar", "Kariyer & Yayıncılık", "Merkez", "#6E3B33", "#CFC6B8"),
    GALATA_KARAKOY("Üst Mahalle", "Tasarım & Kültür", "Üst", "#C99A4E", "#D8D2C5")
}

enum class VenueId(
    val title: String,
    val subtitle: String,
    val district: IstanbulDistrict,
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val roofHex: String,
    val wallHex: String,
    val qualityBonus: Int = 12,
    val hasDesk: Boolean = true
) {
    STUDIO("Evim", "Kişisel 3D yaşam alanın", IstanbulDistrict.MODA_BAHARIYE, 0f, 0f, HOME_LOT_WIDTH, HOME_LOT_DEPTH, 3.6f, "#9F4D3A", "#F2E6D0", 14, true),
    LIBRARY("Kütüphane", "+%25 yazı kalitesi", IstanbulDistrict.MODA_BAHARIYE, -16.5f, -15.5f, 7.6f, 6.2f, 4.8f, "#3A5A6B", "#ECE5D5", 25, true),
    COFFEE("Moda Kafe", "Sıcak kahve & sohbet", IstanbulDistrict.MODA_BAHARIYE, -16.5f, -15.5f, 7.6f, 6.2f, 4.8f, "#B96A42", "#F5E9D6", 12, true),
    PUBLISHERS("Kariyer Merkezi", "İş & yayıncılık", IstanbulDistrict.CAGALOGLU, 17.5f, -15.5f, 8.8f, 7.0f, 9.6f, "#2A3E4C", "#DFD7C8", 10, false),
    PIER("Marmara İskelesi", "Romantik buluşma & teklif", IstanbulDistrict.KADIKOY_SAHIL, 0f, 22f, 6.2f, 9f, 0.8f, "#8A6240", "#A67C52", 0, false)
}

// --- Relationships, Family & Autonomous Routines ---

enum class SimRole(val label: String) {
    NEIGHBOR("Komşu"),
    FRIEND("Arkadaş"),
    PARTNER("Sevgili"),
    SPOUSE("Eş"),
    CHILD("Çocuk")
}

enum class RoutineActivity(val label: String) {
    STROLL("Mahallede Yürüyor"),
    COFFEE("Kafede Dinleniyor"),
    WORK("İşte Çalışıyor"),
    HOME_RELAX("Evde Vakit Geçiriyor"),
    PLAY("Oyun Oynuyor"),
    SHOPPING("Alışveriş Yapıyor"),
    SLEEP("Uyuyor")
}

data class SimNpcState(
    val id: String,
    val userId: String,
    val npcId: String,
    val name: String,
    val traitLabel: String,
    val role: SimRole,
    val friendship: Int,
    val romance: Int,
    val routine: RoutineActivity,
    var posX: Float,
    var posZ: Float,
    var facing: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String,
    val bodyBuild: Float = 1.0f,
    val bodyHeight: Float = 1.0f,
    val isChild: Boolean = false
) {
    val statusBadge: String
        get() = when {
            role == SimRole.CHILD -> "Çocuğun"
            role == SimRole.SPOUSE -> "Eşin ♥"
            romance >= 70 -> "Aşık"
            romance >= 35 -> "Flört"
            friendship >= 70 -> "En İyi Arkadaş"
            friendship >= 35 -> "Arkadaş"
            else -> "Tanıdık"
        }
}

// --- Inventory ---

enum class InventoryCategory(val label: String) {
    MEAL("Yemek"),
    FURNITURE("Eşya"),
    ART("Eser & Kitap"),
    GIFT("Hediye")
}

data class InventoryItem(
    val id: String,
    val userId: String,
    val category: InventoryCategory,
    val refKey: String,
    val title: String,
    val value: Long,
    val quantity: Int
)

// --- Player Profile & Core World Entities ---

data class LocalAccountSummary(
    val userId: String,
    val username: String,
    val displayName: String,
    val penName: String = "",
    val backgroundLabel: String = "",
    val money: Long = 0L,
    val reputation: Int = 0,
    val hasProfile: Boolean = false,
    val isQuickGuest: Boolean = false,
    val preferredGender: String = GenderIdentity.WOMAN.name
)

enum class GenderIdentity(val label: String, val icon: String, val pronoun: String) {
    WOMAN("Kadın", "♀", "O (Kadın)"),
    MAN("Erkek", "♂", "O (Erkek)")
}

enum class BodyFrame(val label: String, val desc: String) {
    FEMININE("Kadınsı Hatlar", "Zarif omuzlar ve kavisli bel"),
    MASCULINE("Erkeksi Hatlar", "Geniş omuzlar ve düz gövde")
}

enum class ClothingPreference(val label: String) {
    FEMININE("Feminen"),
    MASCULINE("Maskülen"),
    EVERYTHING("Özgür Tarz (Tümü)")
}

val FACIAL_HAIR_STYLES = listOf(
    "Yok" to "NONE",
    "Kirli Sakal" to "STUBBLE",
    "Bıyık" to "MUSTACHE",
    "Klasik Sakal" to "BEARD",
    "Keçi Sakal" to "GOATEE"
)

data class PlayerProfile(
    val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val penName: String = "",
    val gender: String = GenderIdentity.WOMAN.name,
    val bodyFrame: String = BodyFrame.FEMININE.name,
    val clothingPreference: String = ClothingPreference.EVERYTHING.name,
    val facialHair: String = "NONE",
    val background: String = LiteraryBackground.ROMANCI.name,
    val aspiration: String = SimAspiration.BESTSELLER.name,
    val personalityTraits: String = "${SimTrait.CREATIVE.name},${SimTrait.SOCIAL_BUTTERFLY.name},${SimTrait.AMBITIOUS.name}",
    val careerId: String = SimCareer.WRITER.name,
    val careerLevel: Int = 1,
    val workProgress: Int = 0,
    val isWorking: Boolean = false,
    val money: Long = 9500L,
    val hunger: Int = 86,
    val energy: Int = 92,
    val inspiration: Int = 82,
    val hygiene: Int = 88,
    val funNeed: Int = 80,
    val socialNeed: Int = 78,
    val reputation: Int = 12,
    val readers: Int = 25,
    val posX: Double = 0.0,
    val posZ: Double = 2.8,
    val facing: Double = 0.0,
    val bodyHeight: Float = 1.0f,
    val bodyBuild: Float = 1.0f,
    val shoulderWidth: Float = 1.0f,
    val faceRoundness: Float = 1.0f,
    val skinTone: String = "#E4B896",
    val hairStyle: String = "WAVY",
    val hairColor: String = "#2C1E1A",
    val eyeColor: String = "#3B2D22",
    val outfitStyle: String = "TRENCH",
    val outfitColor: String = "#A84A35",
    val glassesOn: Boolean = false,
    val ownedRing: String = "",
    val spouseName: String = "",
    val spouseUid: String = "",
    val weddingVenue: String = "",
    val spouseMoney: Long = 0L,
    val prenupSigned: Boolean = false,
    val childName: String = "",
    val childAgeStage: String = "",
    val homeFloorStyle: String = HomeFloorStyle.OAK_PARQUET.name,
    val homeWallStyle: String = HomeWallStyle.WARM_PLASTER.name,
    val homeTier: Int = 1,
    val homeRegionId: String = "MODA",
    val appearanceJson: String = "",
    val visitedCountries: String = "",
    val lastSeenMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    fun traitList(): List<SimTrait> = personalityTraits
        .split(",")
        .mapNotNull { code -> SimTrait.entries.firstOrNull { it.name == code.trim() } }

    fun visitedCountryList(): List<String> = visitedCountries
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }

    fun careerEnum(): SimCareer =
        SimCareer.entries.firstOrNull { it.name == careerId } ?: SimCareer.WRITER

    fun aspirationEnum(): SimAspiration =
        SimAspiration.entries.firstOrNull { it.name == aspiration } ?: SimAspiration.BESTSELLER
}

// --- Existing Publishing / Social Models Kept Intact for Panels ---

enum class PublishingStage(
    val label: String,
    val shortLabel: String,
    val durationSec: Int,
    val description: String
) {
    DRAFT("Taslak Yazımı", "Taslak", 0, "Masana oturup bölümleri kaleme al."),
    BETA_READER("Ön Okuma & Beta", "Ön Okuma", 22, "Ön okurlar tempo ve karakter derinliğini inceliyor."),
    BOARD_REVIEW("Yayın Kurulu", "Kurul", 26, "Yayın kurulu edebi değer ve satış potansiyelini oyluyor."),
    CONTRACT("Sözleşme", "Sözleşme", 16, "Telif oranı, avans, süre ve baskı adedi kesinleşiyor."),
    EDITING("Editörlük & Redaksiyon", "Redaksiyon", 24, "Gelişim editörlüğü, dil ve üslup düzeltmeleri yapılıyor."),
    COVER_LAYOUT("Kapak & Mizanpaj", "Kapak", 22, "İç tasarım, kapak ve son prova okuma hazırlanıyor."),
    PRINT_SPEC("Baskı & Cilt Ayarı", "Baskı", 14, "Kâğıt gramajı ve cilt türü onaylanıyor."),
    ISBN_BANDROL("ISBN & Bandrol", "Bandrol", 18, "ISBN kaydı ve Kültür Bakanlığı bandrolü alınıyor."),
    PRINTING("Matbaa", "Matbaa", 30, "Ofset baskı ve ciltleme sürüyor."),
    DISTRIBUTION("Dağıtım & Kitapçılar", "Dağıtım", 20, "Kitaplar dağıtımcılara ve vitrinlere ulaştırılıyor."),
    PUBLISHED("Yayımlandı", "Yayında", 0, "Kitapçılarda ve vitrinde satışta.");

    fun nextStage(): PublishingStage? {
        val all = entries
        return if (ordinal + 1 < all.size) all[ordinal + 1] else null
    }
}

enum class PublisherMode(val label: String) {
    TRADITIONAL("Yayınevi"),
    SELF("Kendi Yayınevim"),
    SIGNED_AUTHOR("İmzalı Yazar")
}

data class PublisherHouse(
    val name: String,
    val specialty: String,
    val minQuality: Int,
    val royaltyRate: Int,
    val advanceBase: Int,
    val editorName: String = "Selin Hanım",
    val districtLabel: String = "Cağaloğlu",
    val accentHex: String = "#A84A35"
)

val TURKISH_PUBLISHERS = listOf(
    PublisherHouse("Pera Edebiyat", "Çağdaş Roman & Öykü", 45, 12, 12000, "Leyla Demirkan", "Beyoğlu / Pera", "#7C3E4F"),
    PublisherHouse("Bosphorus Kitap", "Tarihi Kurgu & Anı", 60, 15, 22000, "Tarık Aksoy", "Karaköy / Galata", "#2F6E7E"),
    PublisherHouse("Anadolu Kültür", "Şiir, Deneme & Felsefe", 40, 10, 8500, "Hüseyin Bey", "Cağaloğlu / Babıâli", "#4F6F61"),
    PublisherHouse("Moda Çizgi Yayınları", "Modern Şehir Edebiyatı", 30, 11, 7000, "Ece Yılmaz", "Kadıköy–Moda", "#A84A35"),
    PublisherHouse("Marmara Prestige", "Çok Satan & Çeviri Adayı", 72, 18, 38000, "Kemal Soylu", "Beşiktaş / Boğaz", "#1B2A38"),
    PublisherHouse("Dergâh & Şehir Monografileri", "Tarih, Şiir & Şehir Kültürü", 50, 14, 16000, "Şinasi Efendi", "Üsküdar / Salacak", "#2A6E55"),
    PublisherHouse("Babıâli Çınar Yayınları", "Büyük Dağıtım & Tarihi Roman", 65, 17, 32000, "Server Bey", "Eminönü / Babıâli", "#8A4E28"),
    PublisherHouse("Ada Esintisi Yayınları", "Ada Hikâyeleri & Doğa Edebiyatı", 42, 13, 14000, "Reşat Nuri Bey", "Büyükada / Adalar", "#3B7A8C"),
    PublisherHouse("Balkan Folio Press", "Balkan Edebiyatı & Çeviri Seçkisi", 45, 16, 28000, "Elena Petrova", "Sofya & Bükreş", "#3E6B5C"),
    PublisherHouse("Donau Literaturhaus", "Orta Avrupa Klasikleri & Deneme", 58, 18, 44000, "Lukas Weber", "Viyana & Budapeşte", "#8E5C3E"),
    PublisherHouse("Éditions Lumière Paris", "Dünya Edebiyatı & Ödüllü Roman", 68, 22, 68000, "Claire Moreau", "Paris & Milano", "#7C3E4F"),
    PublisherHouse("Caucasus İpek Yolu Yayınları", "Doğu-Batı Köprüsü & Şehir Anıları", 50, 17, 34000, "Nino Beridze", "Tiflis & Bakü", "#2F6E7E")
)

data class RingOption(
    val id: String,
    val name: String,
    val price: Long,
    val description: String,
    val hex: String
)

val RING_OPTIONS = listOf(
    RingOption("silver_wave", "Gümüş Dalga Alyans", 1800L, "Zarif gümüş işlemeli alyans.", "#B8C4CC"),
    RingOption("lale_gold", "Lale Altın Tektaş", 4800L, "Klasik altın zarafeti.", "#E2B862"),
    RingOption("sapphire_moda", "Safir Yüzük", 9500L, "Gece mavisi safir & beyaz altın.", "#4675A8"),
    RingOption("pera_diamond", "Pera Pırlanta Set", 18000L, "Unutulmaz evlilik teklifi için.", "#F0EAE0")
)

val CEREMONY_VENUES = listOf("Marmara İskelesi", "Ev Bahçesi", "Moda Sahil Parkı", "Moda Kafe Terası")

data class SignableAuthor(
    val name: String,
    val bookTitle: String,
    val genre: String,
    val signingCost: Long,
    val quality: Int,
    val synopsis: String,
    val coverHex: String
)

val SIGNABLE_AUTHORS = listOf(
    SignableAuthor("Defne Karahan", "Vapur Dumanında Mektuplar", "Roman", 4200L, 74, "Kadıköy'de iki sahafta saklanan mektupların hikâyesi.", "#2F6E7E"),
    SignableAuthor("Mert Özdemir", "Çatı Katı Notları", "Öykü", 2800L, 66, "Yağmurlu akşamları anlatan kısa öyküler.", "#A84A35"),
    SignableAuthor("Zeynep Arslan", "Marmara'ya Karşı Uyumak", "Şiir", 2100L, 71, "Deniz feneri ve yalnızlık üzerine şiirler.", "#4F6F61")
)

val COVER_COLORS = listOf("#A84A35", "#2F6E7E", "#1B2A38", "#4F6F61", "#8E5C3E", "#7C3E4F")
val PAPER_TYPES = listOf("İvory 80gr" to 12, "Enzo 70gr" to 9, "Kuşe 115gr" to 18)
val BINDING_TYPES = listOf("Karton Kapak" to 14, "İplik Dikiş" to 26, "Bez Cilt (Özel)" to 48)
val GENRES = listOf("Roman", "Öykü", "Şiir", "Deneme", "Tarihi Kurgu", "Polisiye")

val SKIN_TONES = listOf("#F6DEC8", "#E8BFA0", "#D49B72", "#B87A52", "#8D5538", "#5E3824")
val HAIR_STYLES = listOf(
    "Kısa" to "SHORT",
    "Uzun" to "LONG",
    "Topuz" to "BUN",
    "Dalgalı" to "WAVY",
    "Kıvırcık" to "CURLY",
    "At Kuyruğu" to "PONYTAIL",
    "Modern Fade" to "FADE",
    "Küt / Bob" to "BOB",
    "Bohem Hacimli" to "AFRO"
)
val HAIR_COLORS = listOf("#1E1A18", "#3B281E", "#6B432A", "#B27A43", "#8E3A2E", "#7C7D82")
val EYE_COLORS = listOf("#3B2D22", "#5D4631", "#2F6E5D", "#3B6B9B", "#6B7C88")
val OUTFIT_STYLES = listOf(
    "Gündelik" to "CASUAL",
    "Trençkot" to "TRENCH",
    "Blazer" to "BLAZER",
    "Elbise / Etek" to "DRESS",
    "Yelek & Gömlek" to "VEST",
    "Bohem Tunik" to "BOHEMIAN",
    "Kazak" to "SWEATER",
    "Spor" to "SPORT"
)
val OUTFIT_COLORS = listOf("#A84A35", "#2F6E7E", "#1E2D3D", "#4F6F61", "#8A6D4F", "#7A4A5C", "#D49B38")

data class Manuscript(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val genre: String = "Roman",
    val synopsis: String = "",
    val chapterText: String = "",
    val wordCount: Int = 0,
    val quality: Int = 40,
    val stage: String = PublishingStage.DRAFT.name,
    val stageProgress: Int = 0,
    val publisherMode: String = PublisherMode.TRADITIONAL.name,
    val publisherName: String = "",
    val authorName: String = "",
    val royaltyRate: Int = 12,
    val advanceAmount: Int = 0,
    val paperType: String = "İvory 80gr",
    val bindingType: String = "Karton Kapak",
    val printRun: Int = 1000,
    val unitPrice: Int = 210,
    val isbn: String = "",
    val bandrolCode: String = "",
    val copiesSold: Int = 0,
    val totalRevenue: Int = 0,
    val venueBonus: Int = 8,
    val coverHex: String = "#A84A35",
    val contractYears: Int = 3,
    val edition: Int = 1,
    val revisionRequired: Boolean = false,
    val revisionNote: String = "",
    val signingEventDone: Boolean = false,
    val pendingRoyalty: Int = 0,
    val translatedLanguages: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    fun stageEnum(): PublishingStage =
        PublishingStage.entries.firstOrNull { it.name == stage } ?: PublishingStage.DRAFT

    fun modeEnum(): PublisherMode =
        PublisherMode.entries.firstOrNull { it.name == publisherMode } ?: PublisherMode.TRADITIONAL

    fun translatedLanguageList(): List<String> = translatedLanguages
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
}

data class PlayerPresence(
    val id: String = "",
    val userId: String = "",
    val penName: String = "",
    val onlineActive: Boolean = true,
    val posX: Double = 0.0,
    val posZ: Double = 0.0,
    val facing: Double = 0.0,
    val venueName: String = "Moda",
    val seatedTyping: Boolean = false,
    val skinTone: String = "#E4B896",
    val hairStyle: String = "WAVY",
    val hairColor: String = "#2C1E1A",
    val outfitStyle: String = "TRENCH",
    val outfitColor: String = "#2F6E7E",
    val glassesOn: Boolean = false,
    val spouseName: String = "",
    val platform: String = "",
    val genderFrame: String = "FEMININE",
    val facialHair: String = "NONE",
    val appearanceJson: String = "",
    val activeRegionId: String = "MODA",
    val homeRegionId: String = "MODA",
    val homeTier: Int = 1,
    val homeFloorStyle: String = HomeFloorStyle.OAK_PARQUET.name,
    val homeWallStyle: String = HomeWallStyle.WARM_PLASTER.name,
    val homeFurnitureSummary: String = "",
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String = "",
    val channelId: String = "moda_square",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageKind: String = "CHAT",
    val senderPlatform: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

data class SocialEvent(
    val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toName: String = "",
    val participantUids: List<String> = emptyList(),
    val eventType: String = "FRIEND_REQUEST",
    val status: String = "PENDING",
    val ringName: String = "",
    val venueName: String = "",
    val note: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class ShowcaseBook(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val authorName: String = "",
    val publisherName: String = "",
    val genre: String = "Roman",
    val synopsis: String = "",
    val isbn: String = "",
    val quality: Int = 60,
    val unitPrice: Int = 210,
    val copiesSold: Int = 0,
    val listedActive: Boolean = true,
    val coverHex: String = "#A84A35",
    val authorPlatform: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class TextQualityReport(
    val wordCount: Int,
    val lexicalDiversityPct: Int,
    val paragraphCount: Int,
    val dialogueCount: Int,
    val venueBonusPct: Int,
    val totalQuality: Int
)

fun analyzeManuscriptText(text: String, venueBonusPct: Int, backgroundBonus: Int = 0): TextQualityReport {
    val cleanWords = text.lowercase()
        .split(Regex("[^a-zçğıöşü0-9]+"))
        .filter { it.isNotBlank() }
    val wordCount = cleanWords.size
    val uniqueCount = cleanWords.toSet().size
    val diversityPct = if (wordCount > 0) ((uniqueCount.toFloat() / wordCount) * 100f).roundToInt().coerceIn(0, 100) else 0
    val paragraphs = text.split(Regex("\\n\\s*\\n")).count { it.trim().isNotEmpty() }
        .coerceAtLeast(if (text.isNotBlank()) 1 else 0)
    val dialogues = Regex("[\"\u201C\u201D\u2014]").findAll(text).count() / 2 +
        text.lines().count { it.trimStart().startsWith("-") || it.trimStart().startsWith("—") }

    val baseLengthScore = min(38, (wordCount / 3))
    val diversityScore = (diversityPct * 0.28f).roundToInt()
    val structureScore = min(14, paragraphs * 4)
    val dialogueScore = min(14, dialogues * 4)
    val rawQuality = (baseLengthScore + diversityScore + structureScore + dialogueScore + backgroundBonus).coerceIn(0, 90)
    val boosted = (rawQuality * (1f + venueBonusPct / 100f)).roundToInt().coerceIn(10, 100)

    return TextQualityReport(
        wordCount = wordCount,
        lexicalDiversityPct = diversityPct,
        paragraphCount = paragraphs,
        dialogueCount = dialogues,
        venueBonusPct = venueBonusPct,
        totalQuality = boosted
    )
}

data class OfflineSummary(
    val elapsedMinutes: Long,
    val copiesSold: Int,
    val royaltyEarned: Long,
    val advancedStages: List<String>,
    val energyRestored: Int
)

data class GameToast(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val accentHex: String = "#1B2A38"
)

enum class VehicleKind {
    CAR, TAXI, MINIBUS, TRAM, VAN, FERRY, EXPRESS_TRAIN
}

data class VehicleState(
    val id: Int,
    val kind: VehicleKind,
    var x: Float,
    var z: Float,
    val minPos: Float,
    val maxPos: Float,
    val dir: Float,
    val speed: Float,
    val bodyHex: String,
    val axisZ: Boolean = false,
    var headingRad: Float = when {
        axisZ && dir >= 0f -> 0f
        axisZ && dir < 0f -> kotlin.math.PI.toFloat()
        !axisZ && dir >= 0f -> (kotlin.math.PI * 0.5).toFloat()
        else -> -(kotlin.math.PI * 0.5).toFloat()
    },
    var currentSpeed: Float = 0f,
    var isPlayerControlled: Boolean = false,
    var headlightsOn: Boolean = false,
    var braking: Boolean = false,
    var steerAngleDeg: Float = 0f,
    var bobOffset: Float = 0f,
    var rollDeg: Float = 0f,
    var pitchDeg: Float = 0f,
    var rampOpen: Float = 0f,
    var homeX: Float = x,
    var homeZ: Float = z
)

enum class FerryPhase(val label: String) {
    BOARDING("İskelede · Biniş"),
    DEPARTING("İskeleden Ayrılıyor"),
    SAILING("Marmara'da Seyirde"),
    ARRIVING("Karşı Kıyıya Yanaşıyor"),
    DOCKED_REMOTE("Karşı İskelede"),
    RETURN_SAILING("Moda'ya Dönüş")
}

enum class FerryRoute(
    val label: String,
    val destinationPier: String,
    val districtTitle: String,
    val targetX: Float,
    val targetZ: Float,
    val fare: Long,
    val voyageDurationSec: Float,
    val landmarkName: String,
    val publisherHouseName: String,
    val perkDescription: String
) {
    KARAKOY(
        "Karaköy", "Karaköy İskelesi", "Karaköy & Galata",
        -14.0f, 56.0f, 35L, 16f,
        "Galata Kulesi & Kamondo Merdivenleri",
        "Bosphorus Kitap",
        "Tarihi kurgu, anı & bohem sanat kafeleri (+İlham)"
    ),
    BESIKTAS(
        "Beşiktaş", "Beşiktaş İskelesi", "Beşiktaş / Boğaz",
        18.0f, 56.0f, 45L, 18f,
        "Dolmabahçe Sarayı & Çınaraltı Sahili",
        "Marmara Prestige",
        "Popüler çok satanlar, Boğaz havası & geniş okur kitlesi"
    ),
    USKUDAR(
        "Üsküdar", "Salacak İskelesi", "Üsküdar & Salacak",
        4.0f, 55.0f, 30L, 14f,
        "Kız Kulesi & Salacak Sahil Yolu",
        "Dergâh & Şehir Monografileri",
        "Tarih, tasavvuf, şiir & Kız Kulesi manzarası (+İtibar)"
    ),
    EMINONU(
        "Eminönü", "Sirkeci İskelesi", "Tarihi Yarımada / Babıâli",
        -32.0f, 56.5f, 40L, 20f,
        "Mısır Çarşısı & Tarihi Sirkeci Garı",
        "Babıâli Çınar Yayınları",
        "Büyük dağıtım ağı, yüksek tiraj & polisiye/tarihi roman (+Okur)"
    ),
    ADALAR(
        "Büyükada", "Büyükada İskelesi", "Prens Adaları",
        38.0f, 43.5f, 65L, 24f,
        "Tarihi Ahşap Köşkler & Çam Ormanı",
        "Ada Esintisi Yayınları",
        "Ada hikâyeleri, sessizlik, sahil bisikleti & derin odak (+%40 İlham)"
    )
}

enum class FerrySeatArea(val label: String) {
    OPEN_DECK("Açık Güverte"),
    SALOON("İç Salon")
}

enum class TrainPhase(val label: String) {
    AT_TERMINAL("Garda · Biniş"),
    DEPARTING_ISTANBUL("İstanbul'dan Ayrılıyor"),
    CROSSING_BORDERS("Sınırlar Aşılıyor"),
    ARRIVING_FOREIGN("Yabancı Gara Yaklaşıyor"),
    DOCKED_FOREIGN("Yurtdışı Garında"),
    RETURNING_ISTANBUL("İstanbul'a Dönüş")
}

enum class TrainCarArea(val label: String) {
    COMPARTMENT("Yataklı Kompartıman"),
    DINING_CAR("Restoran Vagonu"),
    PANORAMA_LOUNGE("Panoramik Salon")
}

enum class InternationalTrainRoute(
    val cityTitle: String,
    val countryLabel: String,
    val countryCodes: String,
    val departureTerminal: String,
    val destinationStation: String,
    val languageName: String,
    val fare: Long,
    val minReputation: Int,
    val voyageDurationSec: Float,
    val landmarkName: String,
    val secondLandmarkName: String,
    val literaryCafeName: String,
    val cafeTreatName: String,
    val cafeTreatPrice: Long,
    val localThemeOptions: List<String>,
    val publisherHouseName: String,
    val writingMultiplierLabel: String,
    val accentHex: String
) {
    SOFIA_BUCHAREST(
        cityTitle = "Sofya & Bükreş",
        countryLabel = "Bulgaristan · Romanya",
        countryCodes = "BG · RO",
        departureTerminal = "Sirkeci Garı (Avrupa)",
        destinationStation = "Sofya Merkez & Bükreş Nord",
        languageName = "Bulgarca & Rumence",
        fare = 420L,
        minReputation = 10,
        voyageDurationSec = 16f,
        landmarkName = "Aleksandr Nevski & Sarı Meydan",
        secondLandmarkName = "Bükreş Zafer Takı",
        literaryCafeName = "Caru’ cu Bere",
        cafeTreatName = "Papanasi & Balkan Kahvesi",
        cafeTreatPrice = 55L,
        localThemeOptions = listOf(
            "Altın Kubbe & Balkan Melankolisi",
            "Sarı Tuğlalı Bulvarların İzleri",
            "Belle Époque Gar Hikâyeleri"
        ),
        publisherHouseName = "Balkan Folio Press",
        writingMultiplierLabel = "+%30 Balkan İlhamı",
        accentHex = "#3E6B5C"
    ),
    VIENNA_BUDAPEST(
        cityTitle = "Viyana & Budapeşte",
        countryLabel = "Avusturya · Macaristan",
        countryCodes = "AT · HU",
        departureTerminal = "Sirkeci Garı (Avrupa)",
        destinationStation = "Wien Hauptbahnhof",
        languageName = "Almanca & Macarca",
        fare = 680L,
        minReputation = 25,
        voyageDurationSec = 20f,
        landmarkName = "Viyana Devlet Operası & Stephansdom",
        secondLandmarkName = "Balıkçı Tabyası (Tuna)",
        literaryCafeName = "Café Central & New York Café",
        cafeTreatName = "Viyana Melange & Elmalı Strudel",
        cafeTreatPrice = 75L,
        localThemeOptions = listOf(
            "Avizeler Altında Psikolojik Derinlik",
            "Tuna Kıyısında İki Başkent Romanı",
            "Klasik Müzik & Zarafet Çağı"
        ),
        publisherHouseName = "Donau Literaturhaus",
        writingMultiplierLabel = "+%45 Orta Avrupa İlhamı",
        accentHex = "#8E5C3E"
    ),
    PARIS_MILAN(
        cityTitle = "Paris & Milano",
        countryLabel = "Fransa · İtalya",
        countryCodes = "FR · IT",
        departureTerminal = "Sirkeci Garı (Şark Ekspresi)",
        destinationStation = "Paris Gare de Lyon",
        languageName = "Fransızca & İtalyanca",
        fare = 1150L,
        minReputation = 55,
        voyageDurationSec = 24f,
        landmarkName = "Eyfel Silüeti & Seine Kitapçıları",
        secondLandmarkName = "Saint-Germain & Metro Kemeri",
        literaryCafeName = "Café de Flore",
        cafeTreatName = "Taze Kruvasan & Çift Espresso",
        cafeTreatPrice = 95L,
        localThemeOptions = listOf(
            "Saint-Germain Varoluşçu Sohbeti",
            "Seine Kıyısı Bouquinistes Notları",
            "Şark Ekspresi'nde Gece Gizemi"
        ),
        publisherHouseName = "Éditions Lumière Paris",
        writingMultiplierLabel = "+%65 Şark Ekspresi İlhamı",
        accentHex = "#7C3E4F"
    ),
    TBILISI_BAKU(
        cityTitle = "Tiflis & Bakü",
        countryLabel = "Gürcistan · Azerbaycan",
        countryCodes = "GE · AZ",
        departureTerminal = "Haydarpaşa Garı (Anadolu)",
        destinationStation = "Tiflis Merkez & Bakü Garı",
        languageName = "Gürcüce & Azerbaycanca",
        fare = 540L,
        minReputation = 15,
        voyageDurationSec = 18f,
        landmarkName = "Narikala Kalesi & Abanotubani Hamamları",
        secondLandmarkName = "Bakü Kız Kulesi (Qız Qalası)",
        literaryCafeName = "Café Littera (Yazarlar Evi)",
        cafeTreatName = "Sıcak Haçapuri & Demli Çay",
        cafeTreatPrice = 60L,
        localThemeOptions = listOf(
            "Oymalı Ahşap Balkonların Hafızası",
            "Kafkas Surlarında Puşkin & Dumas İzleri",
            "Hazar Efsanesi ve Kız Kulesi"
        ),
        publisherHouseName = "Caucasus İpek Yolu Yayınları",
        writingMultiplierLabel = "+%38 Kafkas İlhamı",
        accentHex = "#2F6E7E"
    )
}

enum class ForeignStopKind {
    LANDMARK_OBSERVATION,
    LITERARY_CAFE
}

data class ForeignStopPrompt(
    val route: InternationalTrainRoute,
    val kind: ForeignStopKind,
    val firstTimeVisit: Boolean
)

data class ActiveVehicleSession(
    val vehicleId: Int,
    val kind: VehicleKind,
    val speedDisplay: Int = 0,
    val headlightsOn: Boolean = false,
    val laneAssist: Boolean = true,
    val autoDriveTarget: DistrictVenue? = null,
    val nearCollisionWarning: Boolean = false,
    val pedestrianWarning: Boolean = false,
    val ferryPhase: FerryPhase? = null,
    val ferryRoute: FerryRoute? = null,
    val ferryProgress: Float = 0f,
    val ferrySeatArea: FerrySeatArea = FerrySeatArea.OPEN_DECK,
    val teaSimitEnjoyed: Boolean = false,
    val trainPhase: TrainPhase? = null,
    val trainRoute: InternationalTrainRoute? = null,
    val trainProgress: Float = 0f,
    val trainCarArea: TrainCarArea = TrainCarArea.COMPARTMENT,
    val diningCarEnjoyed: Boolean = false,
    val borderStamped: Boolean = false,
    val statusText: String = "",
    val taxiMeterFare: Long = 0L,
    val rideMode: VehicleRideMode = VehicleRideMode.DRIVE,
    val wipersOn: Boolean = false,
    val fuelPercent: Int = 100,
    val maintenancePercent: Int = 100,
    val trafficDensity: TrafficDensity = TrafficDensity.MODERATE,
    val currentStopIndex: Int = 0,
    val nextStopIndex: Int = 1,
    val targetStop: TransitStop? = null,
    val stopRequested: Boolean = false,
    val farePaid: Boolean = false,
    val chattedOnRide: Boolean = false,
    val inspiredOnRide: Boolean = false,
    val wroteNoteOnRide: Boolean = false,
    val routeProgress: Float = 0f,
    val routeEtaSec: Int = 0,
    val vehicleTitle: String = "",
    val showCabinWindow: Boolean = false
)

data class VehiclePrompt(
    val vehicleId: Int,
    val kind: VehicleKind,
    val label: String,
    val subLabel: String
)

fun reputationToStars(reputation: Int): Int = when {
    reputation >= 160 -> 5
    reputation >= 100 -> 4
    reputation >= 55 -> 3
    reputation >= 25 -> 2
    reputation >= 10 -> 1
    else -> 0
}

sealed interface WorldTapTarget {
    data class NpcSim(val sim: SimNpcState) : WorldTapTarget
    data class HomeFurniture(val item: PlacedFurniture) : WorldTapTarget
    data class WallEdge(val wall: HomeWallSegment) : WorldTapTarget
    data class NeighborhoodVenue(val venue: DistrictVenue) : WorldTapTarget
    data class StreetCat(val cat: StreetCatState) : WorldTapTarget
    data class Vehicle(val vehicle: VehicleState) : WorldTapTarget
    data class OnlinePlayer(val player: PlayerPresence) : WorldTapTarget
    data class Politician(val politician: FictionalPolitician) : WorldTapTarget
    data object SwimmingPool : WorldTapTarget
}

data class StreetCatState(
    val id: String,
    val name: String,
    val coatHex: String,
    val homeX: Float,
    val homeZ: Float,
    var posX: Float = homeX,
    var posZ: Float = homeZ,
    var facing: Float = 0f,
    var purringUntilMs: Long = 0L
)

enum class EditorPersonality(val label: String, val hint: String) {
    LITERARY("Edebi & Derin", "Üslup ve karakter derinliğini önemser"),
    HISTORICAL("Tarihsel & Titiz", "Araştırma ve atmosfer bütünlüğü arar"),
    INTELLECTUAL("Felsefi & Özgün", "Yeni fikirler ve özgün ses sever"),
    MODERN_URBAN("Modern & Sıcak", "Şehir ruhu ve samimi anlatıma bayılır"),
    COMMERCIAL("Ticari & Vizyoner", "Tempo, satış gücü ve geniş kitle hedefler")
}

enum class MeetingStep(val label: String, val orderNumber: Int) {
    GREETING("Karşılama", 1),
    PITCH("Sunum", 2),
    CRITIQUE("Eleştiri", 3),
    NEGOTIATION("Pazarlık", 4),
    DECISION("Karar", 5)
}

data class MeetingDialogueLine(
    val speaker: String,
    val text: String,
    val isEditor: Boolean,
    val toneTag: String = ""
)

data class MeetingChoice(
    val id: String,
    val label: String,
    val subtitle: String = "",
    val toneTag: String = "",
    val spokenText: String = label,
    val trustDelta: Int = 0,
    val persuasionDelta: Int = 0,
    val royaltyDelta: Int = 0,
    val advanceFactor: Float = 1f,
    val printRunDelta: Int = 0,
    val grantsPromoSupport: Boolean = false,
    val editorReply: String = ""
)

data class PublisherMeetingState(
    val venue: DistrictVenue,
    val house: PublisherHouse,
    val selectedManuscriptId: String = "",
    val editorPersonality: EditorPersonality = EditorPersonality.MODERN_URBAN,
    val step: MeetingStep = MeetingStep.GREETING,
    val offeredRoyalty: Int = house.royaltyRate,
    val offeredAdvance: Int = house.advanceBase,
    val offeredContractYears: Int = 3,
    val offeredPrintRun: Int = 1000,
    val trustScore: Int = 55,
    val persuasionScore: Int = 50,
    val promoSupportGranted: Boolean = false,
    val roundsLeft: Int = 3,
    val moodBonusPct: Int = 0,
    val moodBonusLabel: String = "",
    val decision: String = "NEGOTIATING", // NEGOTIATING, REVISION, ACCEPTED, REJECTED
    val lastEditorReply: String = "Hoş geldiniz! Çayınız hazır. Yayın kurulumuz dosyanızı dinlemeye hazır.",
    val transcript: List<MeetingDialogueLine> = emptyList(),
    val currentChoices: List<MeetingChoice> = emptyList()
)

fun computeWritingMoodBonus(mood: SimMood, minuteOfDay: Int): Pair<Int, String> {
    val hour = (minuteOfDay / 60) % 24
    val isLateNight = hour >= 23 || hour < 5
    val moodPct = when (mood) {
        SimMood.INSPIRED -> 15
        SimMood.FOCUSED -> 10
        SimMood.FLIRTY -> 8
        SimMood.HAPPY -> 6
        SimMood.ENERGIZED -> 5
        SimMood.UNCOMFORTABLE -> -5
        SimMood.STRESSED -> -12
    }
    val nightPct = if (isLateNight) 12 else 0
    val total = moodPct + nightPct
    val label = buildString {
        if (isLateNight) append("Gece Yarısı İlhamı (+%12)")
        if (moodPct != 0) {
            if (isNotEmpty()) append(" · ")
            val sign = if (moodPct > 0) "+" else ""
            append("${mood.label} ($sign%$moodPct)")
        }
    }.ifBlank { "Sakin Zihin (+%0)" }
    return total to label
}

// --- Expansion Models: Real Estate, Luxury Vehicles, Industries & Seasons ---

enum class GameSeason(val label: String, val bonusMultiplier: Float, val taxRateMultiplier: Float, val accentHex: String) {
    SPRING("İlkbahar (Bahar & Tarım Bereket)", 1.15f, 1.0f, "#56C24A"),
    SUMMER("Yaz (Turizm & Otel Kazancı)", 1.30f, 1.1f, "#E59535"),
    AUTUMN("Sonbahar (Edebiyat & Satış Sezonu)", 1.25f, 1.0f, "#C99A4E"),
    WINTER("Kış (Isınma & Sabit Gider)", 1.0f, 1.25f, "#2F6E7E");

    fun next(): GameSeason = entries[(ordinal + 1) % entries.size]
}

enum class RealEstateType(
    val label: String,
    val description: String,
    val purchaseCost: Long,
    val dailyRentalIncome: Long,
    val icon: String
) {
    VILLA("Havuzlu Villa", "Özel yüzme havuzu ve geniş bahçe. Yüksek konfor.", 45000L, 1800L, "🏡"),
    MANSION("Boğaz Malikanesi", "Boğaz manzaralı tarihi malikane. VIP prestij.", 120000L, 4800L, "🏰"),
    SKYSCRAPER("Gökdelen Rezidans Katı", "Maslak/Levent iş kulelerinde rezidans katı. Dev kira.", 280000L, 11500L, "🏙️"),
    HOTEL("Butik Otel İşletmesi", "Moda ve Kadıköy'de turistik otel. Otelcilik geliri.", 190000L, 8500L, "🏨"),
    FARM("Tarım & Hayvancılık Çiftliği", "Organik tarım ve büyükbaş/küçükbaş hayvancılık.", 75000L, 3200L, "🌾")
}

enum class LuxuryVehicleType(
    val label: String,
    val category: String,
    val price: Long,
    val prestigeBonus: Int
) {
    MOTORCYCLE("Moda Scooter / Motor", "Ulaşım", 12000L, 15),
    FAMILY_SEDAN("Şehir Sedanı", "Ulaşım", 38000L, 28),
    SPORTS_CAR("Lüks Spor Araba", "Ulaşım", 85000L, 45),
    YACHT("Marmara Lüks Yat", "Deniz", 250000L, 85),
    PRIVATE_JET("Özel Jet", "Havacılık", 950000L, 200)
}

enum class LuxuryOutfit(
    val label: String,
    val price: Long,
    val inspirationBonus: Int
) {
    DESIGNER_SUIT("İtalyan Kesim Takım", 14000L, 20),
    HAUTE_COUTURE_DRESS("Haute Couture Abiye", 22000L, 30),
    GOLD_WATCH("Lüks İsviçre Saati", 35000L, 40)
}

enum class BusinessIndustry(
    val label: String,
    val setupCost: Long,
    val baseProfit: Long,
    val description: String
) {
    AGRICULTURE("Tarım (Seracılık)", 25000L, 1200L, "Moda çevresinde taze organik meyve ve sebze üretimi."),
    ANIMAL_FARM("Hayvancılık", 32000L, 1600L, "Süt ve et üretimi ile çiftlik işletmeciliği."),
    HOTELIER("Otelcilik", 95000L, 4200L, "Şehir merkezinde lüks konaklama ve turizm hizmeti."),
    CIVIL_SERVICE("Memuriyet & Bürokrasi", 15000L, 1800L, "Devlet kurumlarında düzenli maaşlı kadro."),
    POLITICS("Siyaset & Meclis", 150000L, 7500L, "Kadıköy belediye meclisi ve vergi politikaları yönetimi.")
}

data class NeedsDecayContext(
    val tickNumber: Int,
    val traits: Set<SimTrait>,
    val isSleeping: Boolean,
    val isBathing: Boolean,
    val isSeated: Boolean,
    val hasActiveHomeActivity: Boolean,
    val isInsideHouse: Boolean,
    val isInsideBuildingInterior: Boolean,
    val isWorking: Boolean,
    val satietyShieldTicks: Int,
    val energyShieldTicks: Int
)

data class NeedsDecayResult(
    val hungerDelta: Int,
    val energyDelta: Int,
    val hygieneDelta: Int,
    val funDelta: Int,
    val socialDelta: Int,
    val consumeSatietyShield: Boolean,
    val consumeEnergyShield: Boolean
)

fun computeNeedsTickIntervalMs(speedMul: Float): Long {
    // Base interval 72s at 1x speed, with fast-forward decay capped at 1.45x (~49.6s minimum)
    return (72_000f / speedMul.coerceIn(0.6f, 1.45f)).toLong()
}

fun computeNeedsDecay(ctx: NeedsDecayContext): NeedsDecayResult {
    // Actively sleeping, bathing, or performing a home furniture activity pauses bar drain
    if (ctx.isSleeping || ctx.isBathing || ctx.hasActiveHomeActivity) {
        return NeedsDecayResult(
            hungerDelta = 0,
            energyDelta = 0,
            hygieneDelta = 0,
            funDelta = 0,
            socialDelta = 0,
            consumeSatietyShield = false,
            consumeEnergyShield = false
        )
    }

    val indoorsOrSeated = ctx.isSeated || ctx.isInsideHouse || ctx.isInsideBuildingInterior

    val consumeSatiety = ctx.satietyShieldTicks > 0
    val hungerDelta = when {
        consumeSatiety -> 0
        indoorsOrSeated || ctx.traits.contains(SimTrait.FOODIE) -> if (ctx.tickNumber % 2 == 0) -1 else 0
        else -> -1
    }

    val consumeEnergy = ctx.energyShieldTicks > 0
    val energyDelta = when {
        consumeEnergy -> 0
        ctx.isSeated || ctx.isWorking -> 0
        ctx.isInsideHouse || ctx.isInsideBuildingInterior || ctx.traits.contains(SimTrait.ACTIVE) ->
            if (ctx.tickNumber % 2 == 0) -1 else 0
        else -> -1
    }

    val hygieneMod = if (ctx.traits.contains(SimTrait.NEAT)) 4 else 3
    val hygieneDelta = if (ctx.tickNumber % hygieneMod == 0) -1 else 0

    val funDelta = when {
        ctx.isInsideHouse || ctx.isInsideBuildingInterior -> if (ctx.tickNumber % 2 == 0) 1 else 0
        ctx.traits.contains(SimTrait.CHEERFUL) -> 0
        ctx.tickNumber % 3 == 0 -> -1
        else -> 0
    }

    val socialMod = if (ctx.traits.contains(SimTrait.SOCIAL_BUTTERFLY)) 4 else 3
    val socialDelta = when {
        ctx.isInsideBuildingInterior -> 0
        ctx.tickNumber % socialMod == 0 -> -1
        else -> 0
    }

    return NeedsDecayResult(
        hungerDelta = hungerDelta,
        energyDelta = energyDelta,
        hygieneDelta = hygieneDelta,
        funDelta = funDelta,
        socialDelta = socialDelta,
        consumeSatietyShield = consumeSatiety,
        consumeEnergyShield = consumeEnergy
    )
}

data class CoffeeMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val price: Long,
    val hungerDelta: Int,
    val energyDelta: Int,
    val inspirationDelta: Int,
    val socialDelta: Int,
    val iconEmoji: String,
    val accentHex: String
)

val CAFE_MENU_ITEMS: List<CoffeeMenuItem> = listOf(
    CoffeeMenuItem(
        id = "tuerk_kahvesi",
        title = "Türk Kahvesi & Lokum",
        subtitle = "Fincanda köpüklü, orta şekerli geleneksel tat",
        price = 60L,
        hungerDelta = 12,
        energyDelta = 18,
        inspirationDelta = 22,
        socialDelta = 10,
        iconEmoji = "☕",
        accentHex = "#8E5C3E"
    ),
    CoffeeMenuItem(
        id = "filtre_kruvasan",
        title = "Filtre Kahve & Taze Kruvasan",
        subtitle = "Yazı masası eşlikçisi, mis kokulu kahve",
        price = 90L,
        hungerDelta = 36,
        energyDelta = 26,
        inspirationDelta = 16,
        socialDelta = 14,
        iconEmoji = "🥐",
        accentHex = "#C99A4E"
    ),
    CoffeeMenuItem(
        id = "cay_simit",
        title = "Moda Çay Bahçesi Demleme Çay & Simit",
        subtitle = "Boğaz manzarasına karşı çıtır simit ve çay",
        price = 45L,
        hungerDelta = 28,
        energyDelta = 14,
        inspirationDelta = 10,
        socialDelta = 22,
        iconEmoji = "🫖",
        accentHex = "#2F6E7E"
    ),
    CoffeeMenuItem(
        id = "sicak_cikolata",
        title = "Sıcak Çikolata & Kurabiye",
        subtitle = "Yoğun kıvamlı çikolata ve tarçınlı ev kurabiyesi",
        price = 75L,
        hungerDelta = 30,
        energyDelta = 20,
        inspirationDelta = 18,
        socialDelta = 16,
        iconEmoji = "🍫",
        accentHex = "#A84A35"
    )
)

data class HomeRecipe(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val accentHex: String,
    val hungerGain: Int,
    val energyGain: Int,
    val inspirationGain: Int,
    val durationSec: Float,
    val isStove: Boolean
)


