package com.example.data.model

import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class PantryIngredient(
    val title: String,
    val emoji: String,
    val price: Long,
    val packSize: Int,
    val refKey: String
) {
    MILK("Süt", "🥛", 45L, 2, "hw_pantry_milk"),
    EGGS("Yumurta", "🥚", 55L, 2, "hw_pantry_eggs"),
    COFFEE("Türk Kahvesi", "☕", 85L, 2, "hw_pantry_coffee"),
    VEGGIES("Taze Sebze", "🥦", 70L, 2, "hw_pantry_veggies"),
    PASTA_FLOUR("Un & Mantı", "🌾", 60L, 2, "hw_pantry_flour"),
    CHEESE_BREAD("Peynir & Ekmek", "🧀", 65L, 2, "hw_pantry_cheese")
}

data class KitchenCookRecipe(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val ingredients: Map<PantryIngredient, Int>,
    val hungerGain: Int,
    val energyGain: Int,
    val funGain: Int,
    val stressDelta: Int,
    val dishDirtyCost: Int
)

val KITCHEN_COOK_RECIPES: List<KitchenCookRecipe> = listOf(
    KitchenCookRecipe(
        id = "cook_menemen",
        title = "Ev Usulü Menemen",
        subtitle = "Domates, biber ve sıcak ekmekle kahvaltı",
        emoji = "🍳",
        ingredients = mapOf(PantryIngredient.EGGS to 1, PantryIngredient.VEGGIES to 1),
        hungerGain = 42,
        energyGain = 18,
        funGain = 14,
        stressDelta = -10,
        dishDirtyCost = 10
    ),
    KitchenCookRecipe(
        id = "cook_breakfast_plate",
        title = "Moda Kahvaltı Tabağı",
        subtitle = "Peynir, çıtır ekmek ve taze süt",
        emoji = "🧀",
        ingredients = mapOf(PantryIngredient.CHEESE_BREAD to 1, PantryIngredient.MILK to 1),
        hungerGain = 38,
        energyGain = 16,
        funGain = 12,
        stressDelta = -8,
        dishDirtyCost = 7
    ),
    KitchenCookRecipe(
        id = "cook_veggie_pot",
        title = "Zeytinyağlı Sebze & Pilav",
        subtitle = "Hafif ve besleyici akşam yemeği",
        emoji = "🥘",
        ingredients = mapOf(PantryIngredient.VEGGIES to 1, PantryIngredient.PASTA_FLOUR to 1),
        hungerGain = 54,
        energyGain = 22,
        funGain = 16,
        stressDelta = -12,
        dishDirtyCost = 14
    ),
    KitchenCookRecipe(
        id = "cook_manti",
        title = "Ev Yapımı Mantı",
        subtitle = "Tereyağlı ve doyurucu geleneksel sofra",
        emoji = "🥟",
        ingredients = mapOf(PantryIngredient.PASTA_FLOUR to 1, PantryIngredient.EGGS to 1),
        hungerGain = 62,
        energyGain = 24,
        funGain = 22,
        stressDelta = -14,
        dishDirtyCost = 16
    ),
    KitchenCookRecipe(
        id = "cook_turkish_coffee",
        title = "Köpüklü Türk Kahvesi",
        subtitle = "Sütlü veya sade, zihni açan mola",
        emoji = "☕",
        ingredients = mapOf(PantryIngredient.COFFEE to 1),
        hungerGain = 8,
        energyGain = 30,
        funGain = 16,
        stressDelta = -15,
        dishDirtyCost = 5
    ),
    KitchenCookRecipe(
        id = "cook_borek",
        title = "Peynirli Ev Böreği",
        subtitle = "Fırından yeni çıkmış sıcak dilimler",
        emoji = "🥐",
        ingredients = mapOf(
            PantryIngredient.PASTA_FLOUR to 1,
            PantryIngredient.CHEESE_BREAD to 1,
            PantryIngredient.EGGS to 1
        ),
        hungerGain = 58,
        energyGain = 20,
        funGain = 20,
        stressDelta = -12,
        dishDirtyCost = 15
    )
)

enum class HomeBreakdownKind(
    val title: String,
    val description: String,
    val selfFixEnergyCost: Int,
    val plumberCost: Long,
    val stressPenalty: Int
) {
    NONE("", "", 0, 0L, 0),
    FAUCET_LEAK(
        "Mutfak Musluğu Sızdırıyor",
        "Alt dolap ıslanmadan contayı sık veya tesisatçı çağır.",
        14,
        420L,
        10
    ),
    FUSE_TRIP(
        "Elektrik Sigortası Attı",
        "Salon ışıkları kesildi; panoyu kontrol et ya da elektrikçi çağır.",
        10,
        300L,
        12
    ),
    BOILER_ISSUE(
        "Kombi Basıncı Düştü",
        "Sıcak su azaldı; basıncı dengele veya teknik servis çağır.",
        16,
        580L,
        14
    )
}

enum class HouseholdChore(
    val title: String,
    val subtitle: String,
    val energyCost: Int,
    val cleanlinessGain: Int,
    val dishesGain: Int,
    val laundryGain: Int,
    val stressDelta: Int
) {
    SWEEP_FLOORS(
        "Evi Süpür & Havalandır",
        "Tozları temizle, salonu ferahlat",
        9,
        28,
        0,
        0,
        -12
    ),
    DO_DISHES(
        "Bulaşıkları Yıka",
        "Mutfak tezgâhını pırıl pırıl yap",
        6,
        6,
        32,
        0,
        -8
    ),
    DO_LAUNDRY(
        "Çamaşır Yıka & As",
        "Sepeti boşalt, temiz çamaşır düzeni",
        10,
        6,
        0,
        36,
        -10
    ),
    MAKE_BED(
        "Yatağı Topla & Düzenle",
        "Güne düzenli ve hafif başla",
        4,
        16,
        0,
        8,
        -6
    )
}

enum class CommuteMethod(
    val label: String,
    val baseFare: Long,
    val travelMinutes: Int,
    val stressDelta: Int,
    val fuelCostPct: Int
) {
    WALK("Yürüyerek", 0L, 28, 6, 0),
    MINIBUS("Sarı Dolmuş", 22L, 14, 2, 0),
    TAXI("Taksi", 110L, 7, -3, 0),
    OWN_CAR("Özel Araba", 0L, 6, -5, 10)
}

data class CommuteOutcome(
    val allowed: Boolean,
    val blockReason: String? = null,
    val fare: Long = 0L,
    val fuelUsedPct: Int = 0,
    val arrivedMinutesAfterStart: Int = 0,
    val onTime: Boolean = true,
    val statusLabel: String = "",
    val stressDelta: Int = 0,
    val performanceDelta: Int = 0
)

data class CareerDailyTask(
    val id: String,
    val title: String,
    val description: String,
    val energyCost: Int,
    val payBonus: Long,
    val progressGain: Int,
    val stressDelta: Int
)

data class HomeLifeState(
    val cleanliness: Int = 82,
    val dishesClean: Int = 78,
    val laundryClean: Int = 80,
    val stress: Int = 18,
    val activeBreakdown: HomeBreakdownKind = HomeBreakdownKind.NONE,
    val alarmHour: Int = 8,
    val alarmEnabled: Boolean = true,
    val morningPrepDone: Boolean = false,
    val guestInvitedToday: Boolean = false,
    val autoPayBills: Boolean = false,
    val pantry: Map<PantryIngredient, Int> = PantryIngredient.entries.associateWith { 2 }
)

data class WorkLifeState(
    val commuteStatus: String = "Henüz yola çıkılmadı",
    val commutedOnTime: Boolean = false,
    val arrivedLateMinutes: Int = 0,
    val dailyTaskCompleted: Boolean = false,
    val overtimeDoneToday: Boolean = false,
    val remoteWorkToday: Boolean = false,
    val paidLeaveDaysLeft: Int = 3,
    val onLeaveToday: Boolean = false,
    val daysUntilPayday: Int = 5,
    val pendingPaycheck: Long = 0L,
    val performanceScore: Int = 78,
    val raiseRequestedDay: Int = 0,
    val salaryBonusPct: Int = 0,
    val coworkerBond: Int = 35,
    val lastCommuteDay: Int = 0
)

object HomeWorkLifeCalculator {
    const val PAYDAY_CYCLE_DAYS = 5
    const val FULL_PANTRY_BUNDLE_COST = 310L
    const val GUEST_DINNER_COST = 160L
    const val MAX_INGREDIENT_STOCK = 20

    fun comfortScore(home: HomeLifeState): Int {
        val avg = (home.cleanliness + home.dishesClean + home.laundryClean) / 3f
        val breakdownPenalty = if (home.activeBreakdown != HomeBreakdownKind.NONE) 18 else 0
        val prepBonus = if (home.morningPrepDone) 6 else 0
        return (avg - breakdownPenalty + prepBonus).roundToInt().coerceIn(0, 100)
    }

    fun computeWorkPerformanceModifier(
        home: HomeLifeState,
        work: WorkLifeState,
        energy: Int,
        hunger: Int
    ): Int {
        var mod = 0
        val comfort = comfortScore(home)
        if (comfort >= 75) mod += 8
        else if (comfort < 45) mod -= 10
        if (home.stress >= 65) mod -= 12
        else if (home.stress <= 25) mod += 6
        if (home.morningPrepDone) mod += 5
        if (work.commutedOnTime) mod += 8
        if (work.arrivedLateMinutes > 0) mod -= 8
        if (energy < 30) mod -= 10
        if (hunger < 30) mod -= 8
        return mod.coerceIn(-35, 30)
    }

    fun applyChore(home: HomeLifeState, chore: HouseholdChore): HomeLifeState {
        return home.copy(
            cleanliness = (home.cleanliness + chore.cleanlinessGain).coerceIn(0, 100),
            dishesClean = (home.dishesClean + chore.dishesGain).coerceIn(0, 100),
            laundryClean = (home.laundryClean + chore.laundryGain).coerceIn(0, 100),
            stress = (home.stress + chore.stressDelta).coerceIn(0, 100)
        )
    }

    fun canCook(pantry: Map<PantryIngredient, Int>, recipe: KitchenCookRecipe): Boolean {
        return recipe.ingredients.all { (ing, needed) -> (pantry[ing] ?: 0) >= needed }
    }

    fun consumeIngredients(
        pantry: Map<PantryIngredient, Int>,
        recipe: KitchenCookRecipe
    ): Map<PantryIngredient, Int> {
        val next = pantry.toMutableMap()
        for ((ing, needed) in recipe.ingredients) {
            next[ing] = ((next[ing] ?: 0) - needed).coerceAtLeast(0)
        }
        return next
    }

    fun addIngredientStock(
        pantry: Map<PantryIngredient, Int>,
        ingredient: PantryIngredient,
        amount: Int
    ): Map<PantryIngredient, Int> {
        val next = pantry.toMutableMap()
        next[ingredient] = ((next[ingredient] ?: 0) + amount).coerceIn(0, MAX_INGREDIENT_STOCK)
        return next
    }

    fun breakdownProbabilityPct(cleanliness: Int): Int = when {
        cleanliness < 40 -> 45
        cleanliness < 65 -> 25
        else -> 12
    }

    fun advanceHomeForNewDay(home: HomeLifeState, dayNumber: Int): HomeLifeState {
        val nextClean = (home.cleanliness - 14).coerceIn(0, 100)
        val nextDishes = (home.dishesClean - 18).coerceIn(0, 100)
        val nextLaundry = (home.laundryClean - 16).coerceIn(0, 100)
        val decayStress = (if (nextClean < 50) 8 else 3) +
            (if (home.activeBreakdown != HomeBreakdownKind.NONE) home.activeBreakdown.stressPenalty else 0)
        val nextBreakdown = if (home.activeBreakdown == HomeBreakdownKind.NONE) {
            val roll = ((dayNumber * 37) + nextClean * 3) % 100
            if (roll < breakdownProbabilityPct(nextClean)) {
                val options = listOf(
                    HomeBreakdownKind.FAUCET_LEAK,
                    HomeBreakdownKind.FUSE_TRIP,
                    HomeBreakdownKind.BOILER_ISSUE
                )
                options[dayNumber % options.size]
            } else HomeBreakdownKind.NONE
        } else {
            home.activeBreakdown
        }
        return home.copy(
            cleanliness = nextClean,
            dishesClean = nextDishes,
            laundryClean = nextLaundry,
            stress = (home.stress + decayStress).coerceIn(0, 100),
            activeBreakdown = nextBreakdown,
            morningPrepDone = false,
            guestInvitedToday = false
        )
    }

    fun computeCommuteOutcome(
        method: CommuteMethod,
        minuteOfDay: Int,
        shiftStartHour: Int,
        hasOwnCar: Boolean,
        carFuelPercent: Int,
        fareOverride: Long? = null
    ): CommuteOutcome {
        if (method == CommuteMethod.OWN_CAR) {
            if (!hasOwnCar) {
                return CommuteOutcome(
                    allowed = false,
                    blockReason = "Garajında sürülebilir özel araba yok."
                )
            }
            if (carFuelPercent < method.fuelCostPct) {
                return CommuteOutcome(
                    allowed = false,
                    blockReason = "Yakıt yetersiz (%$carFuelPercent). Önce yakıt almalısın."
                )
            }
        }
        val actualFare = fareOverride ?: method.baseFare
        val arrivalMin = minuteOfDay + method.travelMinutes
        val shiftStartMin = shiftStartHour * 60
        val lateBy = (arrivalMin - shiftStartMin).coerceAtLeast(0)
        // If player is commuting well after shift ended, still treat it as a normal evening shift arrival
        val isBeforeOrEarly = arrivalMin <= shiftStartMin + 10
        val lateCount = if (isBeforeOrEarly || minuteOfDay > (shiftStartHour + 6) * 60) 0 else lateBy
        val onTime = lateCount == 0
        val status = if (onTime) {
            "${method.label} ile zamanında iş yerindesin (${method.travelMinutes} dk)"
        } else {
            "${method.label} ile $lateCount dk geç kaldın"
        }
        val perfDelta = if (onTime) 6 else -8
        val stressDelta = method.stressDelta + if (onTime) -2 else 8
        return CommuteOutcome(
            allowed = true,
            fare = actualFare,
            fuelUsedPct = method.fuelCostPct,
            arrivedMinutesAfterStart = lateCount,
            onTime = onTime,
            statusLabel = status,
            stressDelta = stressDelta,
            performanceDelta = perfDelta
        )
    }

    fun careerRankTitle(career: SimCareer, level: Int): String {
        val clamped = level.coerceIn(1, 5)
        val ranks = when (career) {
            SimCareer.WRITER -> listOf("Stajyer Muhabir", "İçerik Yazarı", "Editör", "Kıdemli Editör", "Genel Yayın Yönetmeni")
            SimCareer.DEVELOPER -> listOf("Junior Geliştirici", "Yazılım Uzmanı", "Kıdemli Mühendis", "Teknik Lider", "Mühendislik Direktörü")
            SimCareer.ARCHITECT -> listOf("Tasarım Asistanı", "İç Mimar", "Proje Mimarı", "Baş Mimar", "Tasarım Ortağı")
            SimCareer.CHEF -> listOf("Mutfak Stajyeri", "Hazırlık Şefi", "İstasyon Şefi", "Sous Chef", "Baş Aşçı")
            SimCareer.MUSICIAN -> listOf("Sahne Çırağı", "Solist Adayı", "Grup Üyesi", "Baş Solist", "Sahne Direktörü")
            SimCareer.WORKER -> listOf("Usta Yardımcısı", "Atölye Teknisyeni", "Saha Ustası", "Şef Formen", "Saha Koordinatörü")
            SimCareer.GAMER -> listOf("Yedek Oyuncu", "Lig Oyuncusu", "Takım Ası", "Takım Kaptanı", "Şampiyon Koç")
            SimCareer.JUDGE -> listOf("Hakim Adayı", "Sulh Hakimi", "Asliye Hakimi", "Ağır Ceza Hakimi", "Daire Başkanı")
            SimCareer.POLITICIAN -> listOf("Mahalle Temsilcisi", "Meclis Üyesi", "Komisyon Başkanı", "Başkan Yardımcısı", "Belediye Başkanı")
        }
        return ranks[clamped - 1]
    }

    fun dailyTaskForCareer(career: SimCareer, simDay: Int): CareerDailyTask {
        val idx = (simDay.coerceAtLeast(1)) % 2
        return when (career) {
            SimCareer.WRITER -> if (idx == 0)
                CareerDailyTask("t_wr_1", "Günlük Dosya Teslimi", "800 kelimelik editöryal taslağı teslim et", 10, 260L, 28, 4)
            else
                CareerDailyTask("t_wr_2", "Röportaj Notlarını Derle", "Yeni sayının kapak dosyasını hazırla", 8, 220L, 24, 2)
            SimCareer.DEVELOPER -> if (idx == 0)
                CareerDailyTask("t_dv_1", "Kritik Hata Düzelt", "Canlı sürümdeki performans sorununu gider", 12, 340L, 30, 6)
            else
                CareerDailyTask("t_dv_2", "Kod İncelemesi & Test", "Ekip PR'larını inceleyip testleri geçir", 9, 280L, 26, 3)
            SimCareer.ARCHITECT -> if (idx == 0)
                CareerDailyTask("t_ar_1", "Salon Planı Revizyonu", "Müşterinin ışıklandırma talebini çizime işle", 10, 310L, 28, 4)
            else
                CareerDailyTask("t_ar_2", "Malzeme Numunesi Seçimi", "Ahşap ve mermer paletini onayla", 8, 250L, 22, 2)
            SimCareer.CHEF -> if (idx == 0)
                CareerDailyTask("t_ch_1", "Akşam Servisi Hazırlığı", "Tadım menüsü soslarını zamanında hazırla", 12, 290L, 30, 5)
            else
                CareerDailyTask("t_ch_2", "Tedarik & Hijyen Kontrolü", "Taze sebze ve soğuk dolap düzenini denetle", 8, 220L, 24, 2)
            SimCareer.MUSICIAN -> if (idx == 0)
                CareerDailyTask("t_mu_1", "Ses Provası Tamamla", "Akşam konseri öncesi akor ve ritim ayarı yap", 10, 280L, 28, 2)
            else
                CareerDailyTask("t_mu_2", "Yeni Beste Kaydı", "Stüdyoda demo kaydını al", 9, 250L, 25, 1)
            SimCareer.WORKER -> if (idx == 0)
                CareerDailyTask("t_wk_1", "Atölye Montaj Hedefi", "Günün üretim partisini eksiksiz teslim et", 13, 270L, 30, 6)
            else
                CareerDailyTask("t_wk_2", "Güvenlik & Ekipman Kontrolü", "Saha ekipmanlarını kontrol edip raporla", 8, 210L, 24, 2)
            SimCareer.GAMER -> if (idx == 0)
                CareerDailyTask("t_gm_1", "Turnuva Antrenmanı", "Takımla 3 dereceli maç analizi tamamla", 10, 300L, 28, 4)
            else
                CareerDailyTask("t_gm_2", "Canlı Yayın Etkinliği", "Topluluk yayını açıp etkileşim topla", 9, 260L, 24, 1)
            SimCareer.JUDGE -> if (idx == 0)
                CareerDailyTask("t_jd_1", "Duruşma Dosyası Özeti", "Delil listesini inceleyip karar taslağı yaz", 11, 380L, 30, 5)
            else
                CareerDailyTask("t_jd_2", "Bilirkişi Raporu Onayı", "Bekleyen dosya incelemelerini sonuçlandır", 9, 320L, 26, 3)
            SimCareer.POLITICIAN -> if (idx == 0)
                CareerDailyTask("t_po_1", "Mahalle Buluşması Notu", "Sakinlerin taleplerini meclis gündemine taşı", 10, 300L, 28, 4)
            else
                CareerDailyTask("t_po_2", "Bütçe Komisyonu Raporu", "Ulaşım ve park projesi özetini onayla", 9, 270L, 26, 3)
        }
    }

    fun computePaydayPayout(
        career: SimCareer,
        careerLevel: Int,
        salaryBonusPct: Int,
        performanceScore: Int,
        pendingPaycheck: Long
    ): Long {
        val baseWeekly = (career.baseSalary + (careerLevel - 1) * 260L) * 1.4f
        val perfMult = (0.80f + (performanceScore / 250f)).coerceIn(0.80f, 1.25f)
        val raiseMult = 1.0f + (salaryBonusPct.coerceIn(0, 40) / 100f)
        return (baseWeekly * perfMult * raiseMult).roundToLong() + pendingPaycheck.coerceAtLeast(0L)
    }

    fun evaluateRaiseChance(performanceScore: Int, coworkerBond: Int): Boolean {
        return performanceScore >= 72 || (performanceScore >= 60 && coworkerBond >= 65)
    }
}
