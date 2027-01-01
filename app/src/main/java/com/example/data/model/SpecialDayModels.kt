package com.example.data.model

import java.util.Calendar

/**
 * Special days and holidays for Ink & Dreams (Kadıköy–Moda).
 * Deliberately excludes New Year / Christmas themes.
 */
enum class SpecialDayTheme(
    val shortLabel: String,
    val title: String,
    val dateLabel: String,
    val description: String,
    val accentHex: String,
    val secondaryHex: String,
    val writingMultiplier: Float,
    val salesMultiplier: Float,
    val reputationBonus: Int,
    val treatActionLabel: String,
    val treatResultMessage: String,
    val greetActionLabel: String,
    val giftLabel: String,
    val giftMoney: Long,
    val giftReputation: Int,
    val giftReaders: Int,
    val isNationalHoliday: Boolean = false,
    val isReligiousEid: Boolean = false,
    val isRomanticDay: Boolean = false
) {
    NONE(
        shortLabel = "Normal",
        title = "Sıradan İstanbul Günü",
        dateLabel = "Günlük Akış",
        description = "Moda sokakları her zamanki sakinliğinde. Özel günlerden birini seçerek önizleyebilirsin.",
        accentHex = "#C99A4E",
        secondaryHex = "#2F6E7E",
        writingMultiplier = 1.0f,
        salesMultiplier = 1.0f,
        reputationBonus = 0,
        treatActionLabel = "",
        treatResultMessage = "",
        greetActionLabel = "",
        giftLabel = "",
        giftMoney = 0L,
        giftReputation = 0,
        giftReaders = 0
    ),
    REPUBLIC_DAY(
        shortLabel = "29 Ekim",
        title = "29 Ekim Cumhuriyet Bayramı",
        dateLabel = "29 Ekim",
        description = "Moda Meydanı kırmızı-beyaz bayraklar ve fenerlerle donatıldı! Tarih ve edebiyat eserlerinde ekstra itibar ve okur kazan.",
        accentHex = "#C82333",
        secondaryHex = "#F8F4EC",
        writingMultiplier = 1.25f,
        salesMultiplier = 1.20f,
        reputationBonus = 18,
        treatActionLabel = "Fener Alayı & Kutlama",
        treatResultMessage = "Moda sahilinde kırmızı-beyaz fener alayına katıldın! +Mutluluk +İtibar",
        greetActionLabel = "Bayramı Kutla",
        giftLabel = "Cumhuriyet Rozeti & Ödenek",
        giftMoney = 650L,
        giftReputation = 20,
        giftReaders = 45,
        isNationalHoliday = true
    ),
    CHILDREN_AND_BOOK_DAY(
        shortLabel = "23 Nisan",
        title = "23 Nisan & Dünya Kitap Günü",
        dateLabel = "23 Nisan",
        description = "Meydan bayraklarla ve kitap stantlarıyla şenlendi! İmza gününde yüksek satış ve okur bonusu aktif.",
        accentHex = "#D62839",
        secondaryHex = "#FFD166",
        writingMultiplier = 1.30f,
        salesMultiplier = 1.45f,
        reputationBonus = 22,
        treatActionLabel = "İmza Günü & Kitap Fuarı",
        treatResultMessage = "Moda Kitap Fuarı'nda okurlarınla buluştun! Kitapların yoğun ilgi gördü.",
        greetActionLabel = "Bayramı & Kitap Gününü Kutla",
        giftLabel = "Kitap Fuarı Destek Paketi",
        giftMoney = 750L,
        giftReputation = 24,
        giftReaders = 90,
        isNationalHoliday = true
    ),
    YOUTH_DAY(
        shortLabel = "19 Mayıs",
        title = "19 Mayıs Gençlik ve Spor Bayramı",
        dateLabel = "19 Mayıs",
        description = "Sahilde gençlik coşkusu ve kırmızı-beyaz süslemeler var! Enerji ve yazım ilhamı yüksek.",
        accentHex = "#B8293D",
        secondaryHex = "#F5EFE6",
        writingMultiplier = 1.25f,
        salesMultiplier = 1.15f,
        reputationBonus = 16,
        treatActionLabel = "Sahil Yürüyüşü & Şenlik",
        treatResultMessage = "Moda sahilinde gençlik şenliğine katıldın! +Enerji +İlham",
        greetActionLabel = "Bayramı Kutla",
        giftLabel = "Gençlik & Edebiyat Hediyesi",
        giftMoney = 550L,
        giftReputation = 16,
        giftReaders = 40,
        isNationalHoliday = true
    ),
    VICTORY_DAY(
        shortLabel = "30 Ağustos",
        title = "30 Ağustos Zafer Bayramı",
        dateLabel = "30 Ağustos",
        description = "Tüm balkonlarda ay-yıldızlı bayraklar dalgalanıyor. Akşam Marmara üstünde havai fişekler yükseliyor!",
        accentHex = "#C02430",
        secondaryHex = "#E6BE68",
        writingMultiplier = 1.20f,
        salesMultiplier = 1.20f,
        reputationBonus = 20,
        treatActionLabel = "Zafer Feneri & Kutlama",
        treatResultMessage = "Marmara üstünde havai fişekleri izleyip bayramı kutladın! +Sosyal +İtibar",
        greetActionLabel = "Zafer Bayramını Kutla",
        giftLabel = "Bayram İkramiyesi",
        giftMoney = 700L,
        giftReputation = 20,
        giftReaders = 50,
        isNationalHoliday = true
    ),
    RAMADAN_EID(
        shortLabel = "Ramazan B.",
        title = "Ramazan Bayramı",
        dateLabel = "Bayram Günleri",
        description = "Sokaklarda sıcak amber fenerler yanıyor! Evde baklava, lokum ve Türk kahvesi ikram et; komşularla bayramlaş.",
        accentHex = "#D49B35",
        secondaryHex = "#2F7A5E",
        writingMultiplier = 1.15f,
        salesMultiplier = 1.20f,
        reputationBonus = 15,
        treatActionLabel = "Baklava, Lokum & Kahve İkramı",
        treatResultMessage = "Fıstıklı baklava, lokum ve Türk kahvesi ikram ettin! +Açlık +Sosyal +Eğlence",
        greetActionLabel = "Bayramlaş / El Öp",
        giftLabel = "Bayram Harçlığı & Şekerlik",
        giftMoney = 800L,
        giftReputation = 14,
        giftReaders = 35,
        isReligiousEid = true
    ),
    SACRIFICE_EID(
        shortLabel = "Kurban B.",
        title = "Kurban Bayramı",
        dateLabel = "Bayram Günleri",
        description = "Mahallede bereket ve dayanışma havası var! Bayram sofrası kurup eşin ve komşularınla bayramlaşabilirsin.",
        accentHex = "#2A7B62",
        secondaryHex = "#E0B354",
        writingMultiplier = 1.15f,
        salesMultiplier = 1.15f,
        reputationBonus = 16,
        treatActionLabel = "Bayram Sofrası & Kahve",
        treatResultMessage = "Geniş bayram sofrası kuruldu, herkesin yüzü güldü! +Açlık +Sosyal +Enerji",
        greetActionLabel = "Bayramlaş / El Öp",
        giftLabel = "Bayram Bereket Hediyesi",
        giftMoney = 850L,
        giftReputation = 18,
        giftReaders = 35,
        isReligiousEid = true
    ),
    VALENTINES_DAY(
        shortLabel = "Sevgililer",
        title = "Sevgililer Günü",
        dateLabel = "14 Şubat",
        description = "Sahil pembe-altın fenerlerle aydınlandı! Romantik etkileşimler ve hediyeler ekstra bağ kazandırıyor.",
        accentHex = "#C85A7C",
        secondaryHex = "#F4C99B",
        writingMultiplier = 1.20f,
        salesMultiplier = 1.25f,
        reputationBonus = 12,
        treatActionLabel = "Sahilde Romantik Yemek",
        treatResultMessage = "Mum ışığında romantik akşam yemeği! +Romantizm +Eğlence +İlham",
        greetActionLabel = "Çiçek & Kutlama",
        giftLabel = "Gül Buketi & Romantik Kart",
        giftMoney = 500L,
        giftReputation = 12,
        giftReaders = 45,
        isRomanticDay = true
    ),
    WEDDING_ANNIVERSARY(
        shortLabel = "Yıldönümü",
        title = "Evlilik Yıldönümü",
        dateLabel = "Özel Gün",
        description = "Eşinle ortak hayatınızın özel kutlaması! Birlikte romantik yemek yiyip yüzük veya çiçek hediye edebilirsin.",
        accentHex = "#B84C6E",
        secondaryHex = "#E8C374",
        writingMultiplier = 1.20f,
        salesMultiplier = 1.15f,
        reputationBonus = 15,
        treatActionLabel = "Yıldönümü Yemeği & Dans",
        treatResultMessage = "Eşinle yıldönümünü Moda sahilinde kutladın! +Romantizm +Sosyal",
        greetActionLabel = "Yıldönümünü Kutla ♥",
        giftLabel = "Hatıra Yüzüğü & Kutlama",
        giftMoney = 600L,
        giftReputation = 18,
        giftReaders = 30,
        isRomanticDay = true
    ),
    BIRTHDAY(
        shortLabel = "Doğum Günü",
        title = "Doğum Günü Kutlaması",
        dateLabel = "Özel Gün",
        description = "İyi ki doğdun! Evin renkli fenerlerle süslendi. Pastanı kes ve komşularının tebriklerini kabul et.",
        accentHex = "#D96B43",
        secondaryHex = "#F4C860",
        writingMultiplier = 1.25f,
        salesMultiplier = 1.20f,
        reputationBonus = 18,
        treatActionLabel = "Pasta Kes & Dilek Tut",
        treatResultMessage = "Mumları üfleyip pastanı kestin! Komşulardan tebrikler yağdı. +Eğlence +Enerji",
        greetActionLabel = "Doğum Gününü Kutla",
        giftLabel = "Doğum Günü Zarfları & Hediye",
        giftMoney = 900L,
        giftReputation = 15,
        giftReaders = 50
    );

    val hasFireworks: Boolean
        get() = this == REPUBLIC_DAY || this == CHILDREN_AND_BOOK_DAY || this == VICTORY_DAY || this == YOUTH_DAY
}

/**
 * Automatically detects the active holiday based on device date and in-game milestones.
 * Deliberately excludes New Year / Christmas.
 */
fun detectSpecialDayForDate(
    calendar: Calendar = Calendar.getInstance(),
    simDay: Int = 1,
    hasSpouse: Boolean = false
): SpecialDayTheme {
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1 // 1..12
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    // Fixed national & special days
    if (month == 10 && day in 28..30) return SpecialDayTheme.REPUBLIC_DAY
    if (month == 4 && day in 22..24) return SpecialDayTheme.CHILDREN_AND_BOOK_DAY
    if (month == 5 && day in 18..20) return SpecialDayTheme.YOUTH_DAY
    if (month == 8 && day in 29..31) return SpecialDayTheme.VICTORY_DAY
    if (month == 2 && day == 14) return SpecialDayTheme.VALENTINES_DAY

    // Religious Eid dates (2026–2028)
    val isRamadanEid = when (year) {
        2026 -> month == 3 && day in 20..22
        2027 -> month == 3 && day in 9..11
        2028 -> month == 2 && day in 26..28
        else -> false
    }
    if (isRamadanEid) return SpecialDayTheme.RAMADAN_EID

    val isSacrificeEid = when (year) {
        2026 -> month == 5 && day in 27..30
        2027 -> month == 5 && day in 16..19
        2028 -> month == 5 && day in 5..8
        else -> false
    }
    if (isSacrificeEid) return SpecialDayTheme.SACRIFICE_EID

    // In-game personal milestones
    if (hasSpouse && simDay > 1 && simDay % 45 == 0) return SpecialDayTheme.WEDDING_ANNIVERSARY
    if (simDay > 1 && simDay % 30 == 0) return SpecialDayTheme.BIRTHDAY

    return SpecialDayTheme.NONE
}
