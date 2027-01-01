package com.example.data.model

import kotlin.math.roundToLong

data class WorkShiftEvent(
    val id: String,
    val title: String,
    val prompt: String,
    val choiceALabel: String,
    val choiceADetail: String,
    val choiceABonusPay: Long,
    val choiceAInspiration: Int,
    val choiceAEnergyDelta: Int,
    val choiceBLabel: String,
    val choiceBDetail: String,
    val choiceBBonusPay: Long,
    val choiceBInspiration: Int,
    val choiceBEnergyDelta: Int
)

data class NeighborhoodGig(
    val id: String,
    val title: String,
    val locationLabel: String,
    val employerName: String,
    val requiredShopkeeperId: String?,
    val minLoyalty: Int,
    val pay: Long,
    val energyCost: Int,
    val inspirationGain: Int,
    val funGain: Int,
    val description: String
)

enum class BillKind(val label: String, val baseAmount: Long) {
    RENT("Ev Kirası & Aidat", 650L),
    ELECTRIC_WATER("Elektrik & Su", 240L),
    INTERNET_BOOKS("İnternet & Dergi", 160L)
}

data class HomeBillItem(
    val id: String,
    val kind: BillKind,
    val title: String,
    val amount: Long,
    val dueDaysLeft: Int,
    val isPaid: Boolean = false,
    val isDeferred: Boolean = false
)

enum class TenantProfile(
    val label: String,
    val rentMultiplier: Float,
    val satisfactionDecay: Int,
    val disputeRiskPct: Int,
    val description: String
) {
    CIVIL_SERVANT("Düzenli Memur", 1.0f, 3, 5, "Kirasını aksatmaz, düşük uyuşmazlık riski."),
    STUDENT_GROUP("Öğrenci Evi", 1.15f, 8, 22, "Daha yüksek kira, sık bakım talebi."),
    ARTIST_COLLECTIVE("Sanatçı Atölyesi", 1.25f, 6, 15, "Yüksek kira ve +İlham katkısı.")
}

data class TenantLeaseState(
    val estateName: String,
    val tenantName: String,
    val profile: TenantProfile,
    val satisfaction: Int = 82,
    val maintenanceNeeded: Boolean = false,
    val maintenanceCost: Long = 350L,
    val overdueRent: Long = 0L,
    val rentRaisedPct: Int = 0,
    val leaseDaysLeft: Int = 14
)

val WORK_SHIFT_EVENTS: List<WorkShiftEvent> = listOf(
    WorkShiftEvent(
        id = "evt_urgent_edit",
        title = "Acil Redaksiyon Talebi",
        prompt = "Başeditör masana son dakika baskıya girecek 12 sayfalık dosyayı bıraktı. Nasıl ilerlersin?",
        choiceALabel = "Hızlıca Bitir (+240 ₺)",
        choiceADetail = "Ekstra ücret al, biraz yorul",
        choiceABonusPay = 240L,
        choiceAInspiration = 8,
        choiceAEnergyDelta = -10,
        choiceBLabel = "Detaylı İncele (+18 İlham)",
        choiceBDetail = "Daha az ücret, daha yüksek kalite",
        choiceBBonusPay = 90L,
        choiceBInspiration = 18,
        choiceBEnergyDelta = -4
    ),
    WorkShiftEvent(
        id = "evt_client_pitch",
        title = "Toplantıda Ani Fırsat",
        prompt = "Yönetici senden yeni proje için kısa bir fikir özeti istiyor.",
        choiceALabel = "Cesur Sunum (+300 ₺)",
        choiceADetail = "Risk al, büyük ikramiye kap",
        choiceABonusPay = 300L,
        choiceAInspiration = 10,
        choiceAEnergyDelta = -12,
        choiceBLabel = "Sakin Analiz (+14 İlham)",
        choiceBDetail = "Enerjini koru, güven kazan",
        choiceBBonusPay = 130L,
        choiceBInspiration = 14,
        choiceBEnergyDelta = -3
    ),
    WorkShiftEvent(
        id = "evt_team_help",
        title = "Stajyerin Yardım Çağrısı",
        prompt = "Yeni başlayan ekip arkadaşı teslim saatine yetişemiyor.",
        choiceALabel = "Birlikte Kapat (+180 ₺)",
        choiceADetail = "Takım bonusu ve +İlham",
        choiceABonusPay = 180L,
        choiceAInspiration = 14,
        choiceAEnergyDelta = -8,
        choiceBLabel = "Kendi İşine Odaklan (+260 ₺)",
        choiceBDetail = "Yüksek mesai ücreti",
        choiceBBonusPay = 260L,
        choiceBInspiration = 4,
        choiceBEnergyDelta = -6
    ),
    WorkShiftEvent(
        id = "evt_coffee_break",
        title = "Öğleden Sonra Molası",
        prompt = "Yoğun mesai ortasında ekip Moda’dan sıcak çay söyledi.",
        choiceALabel = "Mola Ver (+10 Enerji)",
        choiceADetail = "Dinlen ve yeni fikir kap",
        choiceABonusPay = 60L,
        choiceAInspiration = 16,
        choiceAEnergyDelta = 10,
        choiceBLabel = "Mesaiye Devam (+220 ₺)",
        choiceBDetail = "İşi erken teslim et",
        choiceBBonusPay = 220L,
        choiceBInspiration = 6,
        choiceBEnergyDelta = -8
    )
)

val NEIGHBORHOOD_GIGS: List<NeighborhoodGig> = listOf(
    NeighborhoodGig(
        id = "gig_moda_bakkal",
        title = "Moda Bakkalı Kasa Yardımı",
        locationLabel = "Kadıköy–Moda",
        employerName = "Rıza Amca",
        requiredShopkeeperId = "keeper_moda",
        minLoyalty = 1,
        pay = 320L,
        energyCost = 12,
        inspirationGain = 8,
        funGain = 6,
        description = "Sabah yoğunluğunda ekmek ve süt raflarını düzenleyip kasaya yardım et."
    ),
    NeighborhoodGig(
        id = "gig_karakoy_proof",
        title = "Karaköy Dizgi & Prova Düzeltme",
        locationLabel = "Karaköy & Galata",
        employerName = "Hayri Usta",
        requiredShopkeeperId = "keeper_karakoy",
        minLoyalty = 0,
        pay = 460L,
        energyCost = 16,
        inspirationGain = 16,
        funGain = 4,
        description = "Limandaki matbaa için hızlı prova düzeltme ve kitap paketi kontrolü."
    ),
    NeighborhoodGig(
        id = "gig_besiktas_barista",
        title = "Beşiktaş Sabah Baristalığı",
        locationLabel = "Beşiktaş Çarşı",
        employerName = "Sema Teyze",
        requiredShopkeeperId = "keeper_besiktas",
        minLoyalty = 0,
        pay = 390L,
        energyCost = 14,
        inspirationGain = 10,
        funGain = 12,
        description = "Çınarların altındaki sabah kalabalığına sıcak çay ve kahve servisi yap."
    ),
    NeighborhoodGig(
        id = "gig_adalar_guide",
        title = "Büyükada Edebiyat Turu Rehberliği",
        locationLabel = "Büyükada",
        employerName = "Eleni Hanım",
        requiredShopkeeperId = "keeper_adalar",
        minLoyalty = 1,
        pay = 540L,
        energyCost = 18,
        inspirationGain = 20,
        funGain = 14,
        description = "Ziyaretçilere adanın eski köşklerini ve yazarların uğradığı durakları tanıt."
    )
)

fun workStreakBonusPct(streak: Int): Int = when {
    streak >= 6 -> 30
    streak >= 4 -> 20
    streak >= 2 -> 10
    else -> 0
}

fun workStreakLabel(streak: Int): String = when {
    streak >= 6 -> "Ayın Çalışanı (+%30)"
    streak >= 4 -> "Yıldız Performans (+%20)"
    streak >= 2 -> "Düzenli Seri (+%10)"
    else -> "Seri Başlangıcı"
}

fun computeSeasonBillAmount(kind: BillKind, homeTier: Int, season: GameSeason): Long {
    val tierMult = 1.0f + ((homeTier - 1).coerceAtLeast(0) * 0.25f)
    return (kind.baseAmount * tierMult * season.taxRateMultiplier).roundToLong().coerceAtLeast(kind.baseAmount)
}

fun buildCycleHomeBills(cycleNumber: Int, homeTier: Int, season: GameSeason): List<HomeBillItem> =
    BillKind.entries.map { kind ->
        HomeBillItem(
            id = "bill_${cycleNumber}_${kind.name.lowercase()}",
            kind = kind,
            title = kind.label,
            amount = computeSeasonBillAmount(kind, homeTier, season),
            dueDaysLeft = if (kind == BillKind.RENT) 5 else 4
        )
    }

private fun defaultTenantNameFor(estate: RealEstateType, profile: TenantProfile): String = when (profile) {
    TenantProfile.CIVIL_SERVANT -> when (estate) {
        RealEstateType.VILLA -> "Kerem & Selin Kaya"
        RealEstateType.MANSION -> "Hakan Yılmaz"
        RealEstateType.SKYSCRAPER -> "Mavi Danışmanlık"
        RealEstateType.HOTEL -> "Ada Konuk Evi"
        RealEstateType.FARM -> "Hasan Çiftçi"
    }
    TenantProfile.STUDENT_GROUP -> "Moda Öğrenci Evi"
    TenantProfile.ARTIST_COLLECTIVE -> "Pera Sanat Atölyesi"
}

fun createDefaultTenantLease(
    estate: RealEstateType,
    profile: TenantProfile = TenantProfile.CIVIL_SERVANT
): TenantLeaseState = TenantLeaseState(
    estateName = estate.name,
    tenantName = defaultTenantNameFor(estate, profile),
    profile = profile,
    satisfaction = 82,
    maintenanceNeeded = false,
    maintenanceCost = (estate.dailyRentalIncome * 0.28f).roundToLong().coerceAtLeast(250L),
    overdueRent = 0L,
    rentRaisedPct = 0,
    leaseDaysLeft = 14
)

fun computeTenantDailyRent(
    estate: RealEstateType,
    lease: TenantLeaseState,
    season: GameSeason
): Long {
    val satMult = when {
        lease.satisfaction >= 70 -> 1.0f
        lease.satisfaction >= 45 -> 0.90f
        else -> 0.75f
    }
    val raiseMult = 1.0f + (lease.rentRaisedPct / 100f)
    return (estate.dailyRentalIncome * lease.profile.rentMultiplier * raiseMult * satMult * season.bonusMultiplier)
        .roundToLong()
        .coerceAtLeast(100L)
}

fun applyRentRaiseToLease(lease: TenantLeaseState): TenantLeaseState =
    lease.copy(
        rentRaisedPct = (lease.rentRaisedPct + 10).coerceAtMost(40),
        satisfaction = (lease.satisfaction - 10).coerceAtLeast(15)
    )

fun applyMaintenanceToLease(lease: TenantLeaseState): TenantLeaseState =
    lease.copy(
        maintenanceNeeded = false,
        satisfaction = (lease.satisfaction + 26).coerceAtMost(100),
        overdueRent = 0L
    )

fun advanceTenantLeaseCycle(lease: TenantLeaseState): TenantLeaseState {
    val nextSat = (lease.satisfaction - lease.profile.satisfactionDecay).coerceAtLeast(10)
    val needsFix = lease.maintenanceNeeded || nextSat <= 68
    val days = (lease.leaseDaysLeft - 1).coerceAtLeast(0)
    return lease.copy(
        satisfaction = nextSat,
        maintenanceNeeded = needsFix,
        overdueRent = if (nextSat < 35 && lease.overdueRent == 0L) lease.maintenanceCost * 2 else lease.overdueRent,
        leaseDaysLeft = if (days == 0) 14 else days
    )
}
