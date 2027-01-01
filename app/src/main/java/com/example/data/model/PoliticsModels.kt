package com.example.data.model

import kotlin.math.roundToInt
import kotlin.math.roundToLong

// --- Fictional Civic Council, Politicians, Elections, Policies & Referendums ---

enum class CivicRank(
    val title: String,
    val minSupport: Int,
    val dailyStipend: Long,
    val badgeHex: String
) {
    VOLUNTEER("Semt Gönüllüsü", 0, 0L, "#4F6F61"),
    NEIGHBORHOOD_REP("Mahalle Temsilcisi", 30, 140L, "#2F6E7E"),
    COUNCIL_MEMBER("Meclis Üyesi", 75, 290L, "#245C73"),
    MAYOR("Belediye Başkanı", 140, 520L, "#C99A4E"),
    CULTURE_ENVOY("Uluslararası Kültür Elçisi", 220, 780L, "#8C4A32");

    companion object {
        fun forSupport(supportPoints: Int, wonMayorElection: Boolean): CivicRank {
            val base = entries.lastOrNull { supportPoints >= it.minSupport } ?: VOLUNTEER
            return if (!wonMayorElection && (base == MAYOR || base == CULTURE_ENVOY)) {
                COUNCIL_MEMBER
            } else {
                base
            }
        }
    }
}

enum class CivicFocusArea(val label: String, val badgeHex: String) {
    CULTURE("Kültür & Yazarlık", "#A84A35"),
    TRANSIT("Vapur & Ulaşım", "#2F6E7E"),
    ESNAF("Esnaf & Fatura Dengesi", "#2E8B57"),
    GREEN("Park & Çevre", "#4F6F61"),
    DIPLOMACY("Kardeş Şehirler", "#8C6B32")
}

data class DebatePrompt(
    val topic: String,
    val politicianLine: String,
    val warmArgLabel: String,
    val warmArgReply: String,
    val dataArgLabel: String,
    val dataArgReply: String
)

data class FictionalPolitician(
    val id: String,
    val name: String,
    val roleTitle: String,
    val factionLabel: String,
    val focusArea: CivicFocusArea,
    val bio: String,
    val worldX: Float,
    val worldZ: Float,
    val facing: Float,
    val skinTone: String,
    val hairStyle: String,
    val hairColor: String,
    val outfitStyle: String,
    val outfitColor: String,
    val genderFrame: String = BodyFrame.FEMININE.name,
    val facialHair: String = "NONE",
    val glassesOn: Boolean = false,
    val debate: DebatePrompt
)

val FICTIONAL_POLITICIANS: List<FictionalPolitician> = listOf(
    FictionalPolitician(
        id = "pol_leyla",
        name = "Leyla Soylu",
        roleTitle = "Kültür & Kütüphane Sözcüsü",
        factionLabel = "Moda Kültür İnisiyatifi",
        focusArea = CivicFocusArea.CULTURE,
        bio = "Sahaflar, semt kütüphaneleri ve bağımsız yazar bursları için kurgusal meclis raporları hazırlar.",
        worldX = 39.2f,
        worldZ = 4.2f,
        facing = 0.25f,
        skinTone = "#F4D9C2",
        hairStyle = "BUN",
        hairColor = "#3B281E",
        outfitStyle = "BLAZER",
        outfitColor = "#245C73",
        genderFrame = BodyFrame.FEMININE.name,
        glassesOn = true,
        debate = DebatePrompt(
            topic = "Sahil Kütüphanesi & Yazar Bursu",
            politicianLine = "“Moda sokaklarında her yeni kitabın baskısı desteklenmeli; açık okuma parkları kurmalıyız.”",
            warmArgLabel = "Mahalle Okuma Günleri Öner",
            warmArgReply = "“Harika fikir! Çocuklar ve yazarlar haftada bir iskelede buluşabilir.” (+8 Destek)",
            dataArgLabel = "Telif Fonu Planı Sun",
            dataArgReply = "“Rakamların çok ikna edici, bütçe komisyonunda bunu oylamaya sunacağım.” (+10 Destek)"
        )
    ),
    FictionalPolitician(
        id = "pol_kerem",
        name = "Kerem Akıncı",
        roleTitle = "Ulaşım & Vapur Temsilcisi",
        factionLabel = "Deniz & Ray Birliği",
        focusArea = CivicFocusArea.TRANSIT,
        bio = "Şehir hatları vapurları, tramvay hatları ve Haydarpaşa ekspres bağlantılarını savunur.",
        worldX = 43.8f,
        worldZ = 4.4f,
        facing = -0.35f,
        skinTone = "#E8BFA0",
        hairStyle = "SHORT",
        hairColor = "#26211F",
        outfitStyle = "TRENCH",
        outfitColor = "#2F6E7E",
        genderFrame = BodyFrame.MASCULINE.name,
        facialHair = "GOATEE",
        debate = DebatePrompt(
            topic = "Akşam Vapur Seferleri & Bilet İndirimi",
            politicianLine = "“Karaköy, Beşiktaş ve Adalar arası geç saat vapurları komşuları buluşturur.”",
            warmArgLabel = "İskelede Çay-Simit Saati Öner",
            warmArgReply = "“Güvertede sosyal buluşmalar yolcu sayısını artırır, çok yerinde!” (+8 Destek)",
            dataArgLabel = "Ortak Bilet İndirimi Hesapla",
            dataArgReply = "“Yüzde 30 sübvansiyon bütçeyi sarsmadan her semti canlandırır.” (+10 Destek)"
        )
    ),
    FictionalPolitician(
        id = "pol_nermin",
        name = "Nermin Taşkın",
        roleTitle = "Esnaf & Kira Dengesi Üyesi",
        factionLabel = "Mahalle Dayanışma Grubu",
        focusArea = CivicFocusArea.ESNAF,
        bio = "Küçük bakkalları, taze ürün tezgâhlarını ve adil fatura-kira dengesini gözetir.",
        worldX = 36.2f,
        worldZ = 4.8f,
        facing = 0.45f,
        skinTone = "#EBC8AC",
        hairStyle = "BOB",
        hairColor = "#5B3B2B",
        outfitStyle = "CARDIGAN",
        outfitColor = "#2E8B57",
        genderFrame = BodyFrame.FEMININE.name,
        glassesOn = true,
        debate = DebatePrompt(
            topic = "Bakkal Teşviki & Fatura Desteği",
            politicianLine = "“Mahalle bakkalı ayakta kalırsa semtin sıcaklığı da korunur.”",
            warmArgLabel = "Müdavim Kartı Destekle",
            warmArgReply = "“Komşuluk bağı güçlü olunca esnaf da kazanır, evler de rahatlar.” (+8 Destek)",
            dataArgLabel = "Kış Fatura İndirimi Teklif Et",
            dataArgReply = "“Mevsimsel fatura desteği aile bütçesine hemen nefes aldırır.” (+10 Destek)"
        )
    ),
    FictionalPolitician(
        id = "pol_ozan",
        name = "Ozan Bilgin",
        roleTitle = "Çevre & Parklar Temsilcisi",
        factionLabel = "Yeşil Kıyı Hareketi",
        focusArea = CivicFocusArea.GREEN,
        bio = "Sahil parkları, ağaçlandırma, bisiklet yolları ve temiz deniz projeleriyle tanınır.",
        worldX = 46.0f,
        worldZ = 3.8f,
        facing = -0.6f,
        skinTone = "#D9A882",
        hairStyle = "CURLY",
        hairColor = "#2E221D",
        outfitStyle = "SWEATER",
        outfitColor = "#4F6F61",
        genderFrame = BodyFrame.MASCULINE.name,
        debate = DebatePrompt(
            topic = "Sahil Parkı & Güneş Enerjisi",
            politicianLine = "“Daha çok çınar ağacı ve güneş panelli park lambası şehir stresini yarıya indirir.”",
            warmArgLabel = "Gönüllü Bahçe Günü Öner",
            warmArgReply = "“Komşular el ele verince parklar bambaşka parlıyor!” (+8 Destek)",
            dataArgLabel = "Enerji Tasarruf Raporu Paylaş",
            dataArgReply = "“Güneş enerjili lambalar belediye kasasına da tasarruf sağlar.” (+10 Destek)"
        )
    ),
    FictionalPolitician(
        id = "pol_selin",
        name = "Selin Vardar",
        roleTitle = "Kardeş Şehirler & Gençlik Elçisi",
        factionLabel = "Açık Ufuklar Platformu",
        focusArea = CivicFocusArea.DIPLOMACY,
        bio = "Viyana, Paris, Sofya ve Tiflis ile kültürel öğrenci ve yazar değişim programlarını yürütür.",
        worldX = 41.2f,
        worldZ = 4.6f,
        facing = 0.0f,
        skinTone = "#F6DEC8",
        hairStyle = "LONG",
        hairColor = "#6A3E2B",
        outfitStyle = "TRENCH",
        outfitColor = "#8C4A32",
        genderFrame = BodyFrame.FEMININE.name,
        debate = DebatePrompt(
            topic = "Ekspres Tren & Kardeş Şehir Festivali",
            politicianLine = "“Haydarpaşa'dan kalkan her tren farklı kültürlerden dostluklar getiriyor.”",
            warmArgLabel = "Sokak Müzik & Kitap Festivali Öner",
            warmArgReply = "“Viyana ve Karaköy sanatçılarını aynı sahnede ağırlamak harika olur!” (+8 Destek)",
            dataArgLabel = "Çeviri & Seyahat Harcırahı Sun",
            dataArgReply = "“Genç yazarlara seyahat desteği şehrimizi dünya haritasında öne çıkarır.” (+10 Destek)"
        )
    )
)

enum class CityPolicyId(
    val title: String,
    val summary: String,
    val effectBadge: String,
    val focusArea: CivicFocusArea,
    val minSupportToPropose: Int,
    val treasuryCost: Long
) {
    POLICY_TRANSIT_SUBSIDY(
        title = "Kültür Vapuru & Tren İndirimi",
        summary = "Tüm şehir hatları vapuru ve Haydarpaşa ekspres tren biletlerinde %30 belediye indirimi uygular.",
        effectBadge = "-%30 Vapur & Tren Bileti",
        focusArea = CivicFocusArea.TRANSIT,
        minSupportToPropose = 0,
        treasuryCost = 300L
    ),
    POLICY_ESNAF_SUPPORT(
        title = "Mahalle Esnafı & Taze Gıda Teşviki",
        summary = "Moda Bakkalı ve semt dükkânlarındaki ürünlerde %15 belediye indirimi ve ekstra müdavimlik sağlar.",
        effectBadge = "-%15 Bakkal Fiyatı",
        focusArea = CivicFocusArea.ESNAF,
        minSupportToPropose = 0,
        treasuryCost = 280L
    ),
    POLICY_UTILITY_RELIEF(
        title = "Adil Fatura & Kira Dengesi Yasası",
        summary = "Konut su/elektrik/aidat faturalarını %20 düşürür ve kiracı güven skorunu artırır.",
        effectBadge = "-%20 Ev Faturası",
        focusArea = CivicFocusArea.ESNAF,
        minSupportToPropose = 25,
        treasuryCost = 340L
    ),
    POLICY_WRITER_GRANT(
        title = "Yazarlık & Matbaa Kültür Bursu",
        summary = "Kitap satışlarından ve telif tahsilatlarından %20 ekstra kültür fonu primi kazandırır.",
        effectBadge = "+%20 Telif Geliri",
        focusArea = CivicFocusArea.CULTURE,
        minSupportToPropose = 20,
        treasuryCost = 320L
    ),
    POLICY_GREEN_PARKS(
        title = "Yeşil Sahil Parkı & Çay Yasası",
        summary = "Sahil Parkı ve Çay Bahçesi dinlenmelerine +%30 ekstra ilham, enerji ve tokluk kalkanı ekler.",
        effectBadge = "+%30 Park & Çay Bonusu",
        focusArea = CivicFocusArea.GREEN,
        minSupportToPropose = 15,
        treasuryCost = 260L
    ),
    POLICY_SISTER_CITIES(
        title = "Kardeş Şehirler Kültür Harcırahı",
        summary = "Başka semtlere veya yabancı şehirlere inildiğinde +50 ₺ kültür harcırahı ve ekstra itibar verir.",
        effectBadge = "+50 ₺ Ziyaret Harcırahı",
        focusArea = CivicFocusArea.DIPLOMACY,
        minSupportToPropose = 45,
        treasuryCost = 380L
    )
}

enum class CampaignPledge(
    val title: String,
    val slogan: String,
    val focusArea: CivicFocusArea,
    val starterPolicy: CityPolicyId
) {
    TRANSIT_FIRST(
        title = "Hızlı & Ucuz Vapur Ağı",
        slogan = "“Her iskeleden kolay ulaşım, öğrencilere ve yazarlara indirimli bilet!”",
        focusArea = CivicFocusArea.TRANSIT,
        starterPolicy = CityPolicyId.POLICY_TRANSIT_SUBSIDY
    ),
    ESNAF_AND_HOME(
        title = "Esnaf & Ev Ekonomisi Kalkanı",
        slogan = "“Bakkalda uygun fiyat, evlerde hafif faturalar ve şeffaf kira!”",
        focusArea = CivicFocusArea.ESNAF,
        starterPolicy = CityPolicyId.POLICY_UTILITY_RELIEF
    ),
    CULTURE_AND_PARKS(
        title = "Sanat, Kitap & Yeşil Kıyı",
        slogan = "“Çınarların altında kitap okuyan, üretken ve mutlu bir sahil kenti!”",
        focusArea = CivicFocusArea.CULTURE,
        starterPolicy = CityPolicyId.POLICY_WRITER_GRANT
    )
}

data class CivicReferendumOption(
    val id: String,
    val label: String,
    val description: String,
    val policyHint: CityPolicyId
)

data class CivicReferendum(
    val id: String,
    val title: String,
    val question: String,
    val options: List<CivicReferendumOption>
)

val ACTIVE_CIVIC_REFERENDUMS: List<CivicReferendum> = listOf(
    CivicReferendum(
        id = "ref_sea_culture",
        title = "Moda Sahili & Ulaşım Referandumu",
        question = "Bu sezon belediye bütçesinde öncelik hangi projeye verilsin?",
        options = listOf(
            CivicReferendumOption(
                id = "opt_ferry",
                label = "İndirimli Kültür Vapurları",
                description = "Vapur ve tren biletlerini herkes için %30 ucuzlatır.",
                policyHint = CityPolicyId.POLICY_TRANSIT_SUBSIDY
            ),
            CivicReferendumOption(
                id = "opt_parks",
                label = "Sahil Parkı & Okuma Köşeleri",
                description = "Park ve çay bahçelerinde enerji/ilham yenilenmesini güçlendirir.",
                policyHint = CityPolicyId.POLICY_GREEN_PARKS
            ),
            CivicReferendumOption(
                id = "opt_esnaf",
                label = "Bakkal & Fatura Desteği",
                description = "Temel alışveriş ve ev giderlerini hafifletir.",
                policyHint = CityPolicyId.POLICY_ESNAF_SUPPORT
            )
        )
    )
)

data class CivicPressHeadline(
    val id: String,
    val title: String,
    val subtitle: String,
    val dayNumber: Int,
    val accentHex: String = "#245C73"
)

data class CivicPoliticsState(
    val supportPoints: Int = 12,
    val treasuryBalance: Long = 1850L,
    val mayorElected: Boolean = false,
    val lastElectionWinPct: Int = 0,
    val campaignActive: Boolean = false,
    val selectedPledge: CampaignPledge = CampaignPledge.CULTURE_AND_PARKS,
    val activePolicies: Set<CityPolicyId> = emptySet(),
    val courthouseCertifiedPolicies: Set<CityPolicyId> = emptySet(),
    val politicianApprovals: Map<String, Int> = FICTIONAL_POLITICIANS.associate { it.id to 25 },
    val debatedPoliticiansToday: Set<String> = emptySet(),
    val referendumVotes: Map<String, String> = mapOf("opt_ferry" to "4", "opt_parks" to "3", "opt_esnaf" to "3"),
    val playerReferendumChoice: String? = null,
    val sisterCityRegionIds: Set<String> = emptySet(),
    val headlines: List<CivicPressHeadline> = listOf(
        CivicPressHeadline(
            id = "init_1",
            title = "Moda Meclis Konağı Yeni Döneme Açıldı",
            subtitle = "Beş kurgusal meclis üyesi mahalle önerilerini ve halk oylamalarını dinliyor.",
            dayNumber = 1,
            accentHex = "#245C73"
        )
    )
) {
    val civicRank: CivicRank
        get() = CivicRank.forSupport(supportPoints, mayorElected)
}

fun discountedTransportFare(baseFare: Long, activePolicies: Set<CityPolicyId>): Long =
    if (CityPolicyId.POLICY_TRANSIT_SUBSIDY in activePolicies) {
        (baseFare * 0.70).roundToLong().coerceAtLeast(10L)
    } else {
        baseFare
    }

fun discountedPolicyGroceryPrice(basePrice: Long, activePolicies: Set<CityPolicyId>): Long =
    if (CityPolicyId.POLICY_ESNAF_SUPPORT in activePolicies) {
        (basePrice * 0.85).roundToLong().coerceAtLeast(1L)
    } else {
        basePrice
    }

fun adjustedPolicyBillAmount(baseAmount: Long, activePolicies: Set<CityPolicyId>): Long =
    if (CityPolicyId.POLICY_UTILITY_RELIEF in activePolicies) {
        (baseAmount * 0.80).roundToLong().coerceAtLeast(25L)
    } else {
        baseAmount
    }

fun policyRoyaltyMultiplier(activePolicies: Set<CityPolicyId>): Double =
    if (CityPolicyId.POLICY_WRITER_GRANT in activePolicies) 1.20 else 1.0

fun evaluateMayorElection(
    supportPoints: Int,
    approvals: Map<String, Int>,
    endorsementsCount: Int
): Pair<Boolean, Int> {
    val avgApproval = if (approvals.isEmpty()) 25 else approvals.values.sum() / approvals.size
    val score = (supportPoints * 0.42f + avgApproval * 0.38f + endorsementsCount * 4.5f).roundToInt()
    val voteShare = (34 + (score * 0.32f).roundToInt()).coerceIn(32, 76)
    return (voteShare >= 51) to voteShare
}
