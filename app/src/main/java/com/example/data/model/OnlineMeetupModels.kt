package com.example.data.model

import org.json.JSONObject

enum class RegionTransportKind(val label: String) {
    HOME_MODA("Kadıköy · Moda"),
    FERRY("Şehir Hatları Vapuru"),
    EXPRESS_TRAIN("Ekspres Tren")
}

data class HomeRegionSpec(
    val id: String,
    val label: String,
    val shortLabel: String,
    val countryBadge: String,
    val transportKind: RegionTransportKind,
    val ferryRoute: FerryRoute? = null,
    val trainRoute: InternationalTrainRoute? = null,
    val spawnX: Float,
    val spawnZ: Float,
    val homeDoorX: Float,
    val homeDoorZ: Float,
    val relocateCost: Long,
    val wallHex: String,
    val roofHex: String,
    val description: String
)

val ALL_HOME_REGIONS: List<HomeRegionSpec> = listOf(
    HomeRegionSpec(
        id = "MODA",
        label = "Kadıköy · Moda",
        shortLabel = "Moda",
        countryBadge = "Türkiye · İstanbul",
        transportKind = RegionTransportKind.HOME_MODA,
        spawnX = 0.0f,
        spawnZ = 4.0f,
        homeDoorX = 0.0f,
        homeDoorZ = 4.2f,
        relocateCost = 0L,
        wallHex = "#ECE2D0",
        roofHex = "#A84A35",
        description = "Marmara kıyısında çınar gölgeli merkez mahalle ve bahçeli müstakil yazar evi."
    ),
    HomeRegionSpec(
        id = "FERRY_KARAKOY",
        label = "Karaköy & Galata",
        shortLabel = "Karaköy",
        countryBadge = "Türkiye · İstanbul",
        transportKind = RegionTransportKind.FERRY,
        ferryRoute = FerryRoute.KARAKOY,
        spawnX = -14.0f,
        spawnZ = 60.2f,
        homeDoorX = -14.0f,
        homeDoorZ = 63.0f,
        relocateCost = 550L,
        wallHex = "#EDE3D3",
        roofHex = "#8E4B35",
        description = "Galata Kulesi manzaralı taş apartman dairesi ve üçüncü nesil kahve kokulu sokaklar."
    ),
    HomeRegionSpec(
        id = "FERRY_BESIKTAS",
        label = "Beşiktaş & Çınaraltı",
        shortLabel = "Beşiktaş",
        countryBadge = "Türkiye · İstanbul",
        transportKind = RegionTransportKind.FERRY,
        ferryRoute = FerryRoute.BESIKTAS,
        spawnX = 18.0f,
        spawnZ = 60.2f,
        homeDoorX = 18.0f,
        homeDoorZ = 63.0f,
        relocateCost = 500L,
        wallHex = "#EFE7D8",
        roofHex = "#3E6B5C",
        description = "Boğaz esintili cumbalı köşe dairesi, sahil kitapçıları ve hareketli çarşı meydanı."
    ),
    HomeRegionSpec(
        id = "FERRY_USKUDAR",
        label = "Üsküdar & Salacak",
        shortLabel = "Üsküdar",
        countryBadge = "Türkiye · İstanbul",
        transportKind = RegionTransportKind.FERRY,
        ferryRoute = FerryRoute.USKUDAR,
        spawnX = 4.0f,
        spawnZ = 60.2f,
        homeDoorX = 4.0f,
        homeDoorZ = 62.8f,
        relocateCost = 450L,
        wallHex = "#EFE4CF",
        roofHex = "#2F6E7E",
        description = "Kız Kulesi gün batımına bakan ahşap cumbalı konak odası ve dingin çay bahçeleri."
    ),
    HomeRegionSpec(
        id = "FERRY_EMINONU",
        label = "Eminönü & Sirkeci",
        shortLabel = "Eminönü",
        countryBadge = "Türkiye · İstanbul",
        transportKind = RegionTransportKind.FERRY,
        ferryRoute = FerryRoute.EMINONU,
        spawnX = -32.0f,
        spawnZ = 60.2f,
        homeDoorX = -32.0f,
        homeDoorZ = 63.0f,
        relocateCost = 480L,
        wallHex = "#E9D9BF",
        roofHex = "#A94F35",
        description = "Tarihi Sirkeci garı yakınında baharat ve kahve kokularıyla çevrili taş konak."
    ),
    HomeRegionSpec(
        id = "FERRY_ADALAR",
        label = "Büyükada Köşkleri",
        shortLabel = "Büyükada",
        countryBadge = "Türkiye · Prens Adaları",
        transportKind = RegionTransportKind.FERRY,
        ferryRoute = FerryRoute.ADALAR,
        spawnX = 38.0f,
        spawnZ = 45.2f,
        homeDoorX = 38.0f,
        homeDoorZ = 47.4f,
        relocateCost = 850L,
        wallHex = "#F7F3EA",
        roofHex = "#7C3E4F",
        description = "Çam kokulu verandası ve beyaz ahşap oymalarıyla ada köşkünde huzurlu yazar yaşamı."
    ),
    HomeRegionSpec(
        id = "TRAIN_SOFIA",
        label = "Sofya & Bükreş",
        shortLabel = "Sofya",
        countryBadge = "Bulgaristan · Romanya",
        transportKind = RegionTransportKind.EXPRESS_TRAIN,
        trainRoute = InternationalTrainRoute.SOFIA_BUCHAREST,
        spawnX = 0.0f,
        spawnZ = -69.5f,
        homeDoorX = 0.0f,
        homeDoorZ = -71.5f,
        relocateCost = 1200L,
        wallHex = "#E4D3B8",
        roofHex = "#B55238",
        description = "Sarı tuğlalı Balkan bulvarında kitaplık duvarlı sıcak stüdyo ev."
    ),
    HomeRegionSpec(
        id = "TRAIN_VIENNA",
        label = "Viyana & Budapeşte",
        shortLabel = "Viyana",
        countryBadge = "Avusturya · Macaristan",
        transportKind = RegionTransportKind.EXPRESS_TRAIN,
        trainRoute = InternationalTrainRoute.VIENNA_BUDAPEST,
        spawnX = 0.0f,
        spawnZ = -69.5f,
        homeDoorX = 0.0f,
        homeDoorZ = -71.5f,
        relocateCost = 1500L,
        wallHex = "#EEE7D7",
        roofHex = "#3E7F70",
        description = "Ringstrasse yakınında yüksek tavanlı, kuyruklu piyanolu klasik edebiyat dairesi."
    ),
    HomeRegionSpec(
        id = "TRAIN_PARIS",
        label = "Paris & Milano",
        shortLabel = "Paris",
        countryBadge = "Fransa · İtalya",
        transportKind = RegionTransportKind.EXPRESS_TRAIN,
        trainRoute = InternationalTrainRoute.PARIS_MILAN,
        spawnX = 0.0f,
        spawnZ = -69.5f,
        homeDoorX = 0.0f,
        homeDoorZ = -71.5f,
        relocateCost = 1800L,
        wallHex = "#ECE7DC",
        roofHex = "#3C424F",
        description = "Saint-Germain çatı katında ferforje balkonlu, sanat eserleriyle süslü yazar atölyesi."
    ),
    HomeRegionSpec(
        id = "TRAIN_TBILISI",
        label = "Tiflis & Bakü",
        shortLabel = "Tiflis",
        countryBadge = "Gürcistan · Azerbaycan",
        transportKind = RegionTransportKind.EXPRESS_TRAIN,
        trainRoute = InternationalTrainRoute.TBILISI_BAKU,
        spawnX = 0.0f,
        spawnZ = -69.5f,
        homeDoorX = 0.0f,
        homeDoorZ = -71.5f,
        relocateCost = 1350L,
        wallHex = "#EEE1CC",
        roofHex = "#2F6E7E",
        description = "Turkuaz oymalı ahşap balkonu ve halı dokulu salonuyla Kafkas yazar evi."
    )
)

fun resolveHomeRegion(regionId: String?): HomeRegionSpec {
    if (regionId.isNullOrBlank()) return ALL_HOME_REGIONS.first()
    return ALL_HOME_REGIONS.firstOrNull { it.id == regionId }
        ?: ALL_HOME_REGIONS.firstOrNull { it.ferryRoute?.name == regionId }
        ?: ALL_HOME_REGIONS.firstOrNull { it.trainRoute?.name == regionId }
        ?: ALL_HOME_REGIONS.first()
}

fun resolveActiveRegion(
    dockedFerry: FerryRoute?,
    dockedForeign: InternationalTrainRoute?
): HomeRegionSpec = when {
    dockedForeign != null -> ALL_HOME_REGIONS.firstOrNull { it.trainRoute == dockedForeign } ?: ALL_HOME_REGIONS.first()
    dockedFerry != null -> ALL_HOME_REGIONS.firstOrNull { it.ferryRoute == dockedFerry } ?: ALL_HOME_REGIONS.first()
    else -> ALL_HOME_REGIONS.first()
}

data class PresenceWorldMeta(
    val activeRegionId: String = "MODA",
    val homeRegionId: String = "MODA",
    val homeTier: Int = 1,
    val homeFloorStyle: String = HomeFloorStyle.OAK_PARQUET.name,
    val homeWallStyle: String = HomeWallStyle.WARM_PLASTER.name,
    val furnitureSummary: String = "",
    val civicRoleLabel: String = ""
)

fun summarizeHomeFurnitureForPresence(furniture: List<PlacedFurniture>): String {
    if (furniture.isEmpty()) return ""
    return furniture
        .asSequence()
        .map { it.kind.label }
        .distinct()
        .take(5)
        .joinToString(", ")
        .take(120)
}

fun embedWorldMetaInAppearanceJson(
    baseAppearanceJson: String,
    meta: PresenceWorldMeta
): String {
    val root = runCatching {
        if (baseAppearanceJson.isNotBlank()) JSONObject(baseAppearanceJson) else JSONObject()
    }.getOrElse { JSONObject() }

    val metaObj = JSONObject().apply {
        put("ar", meta.activeRegionId.take(32))
        put("hr", meta.homeRegionId.take(32))
        put("ht", meta.homeTier.coerceIn(1, 5))
        put("fl", meta.homeFloorStyle.take(32))
        put("wl", meta.homeWallStyle.take(32))
        put("fs", meta.furnitureSummary.take(120))
        if (meta.civicRoleLabel.isNotBlank()) {
            put("cr", meta.civicRoleLabel.take(40))
        }
    }
    root.put("worldMeta", metaObj)
    return root.toString().take(2500)
}

fun parseWorldMetaFromAppearanceJson(appearanceJson: String): PresenceWorldMeta? {
    if (appearanceJson.isBlank()) return null
    return runCatching {
        val root = JSONObject(appearanceJson)
        val wm = root.optJSONObject("worldMeta") ?: return null
        PresenceWorldMeta(
            activeRegionId = wm.optString("ar", "MODA").ifBlank { "MODA" },
            homeRegionId = wm.optString("hr", "MODA").ifBlank { "MODA" },
            homeTier = wm.optInt("ht", 1).coerceIn(1, 5),
            homeFloorStyle = wm.optString("fl", HomeFloorStyle.OAK_PARQUET.name).ifBlank { HomeFloorStyle.OAK_PARQUET.name },
            homeWallStyle = wm.optString("wl", HomeWallStyle.WARM_PLASTER.name).ifBlank { HomeWallStyle.WARM_PLASTER.name },
            furnitureSummary = wm.optString("fs", "").take(120),
            civicRoleLabel = wm.optString("cr", "").take(40)
        )
    }.getOrNull()
}

fun PlayerPresence.resolvedWorldMeta(): PresenceWorldMeta {
    val parsed = parseWorldMetaFromAppearanceJson(appearanceJson)
    return PresenceWorldMeta(
        activeRegionId = (parsed?.activeRegionId ?: activeRegionId).ifBlank { "MODA" },
        homeRegionId = (parsed?.homeRegionId ?: homeRegionId).ifBlank { "MODA" },
        homeTier = (parsed?.homeTier ?: homeTier).coerceIn(1, 5),
        homeFloorStyle = (parsed?.homeFloorStyle ?: homeFloorStyle).ifBlank { HomeFloorStyle.OAK_PARQUET.name },
        homeWallStyle = (parsed?.homeWallStyle ?: homeWallStyle).ifBlank { HomeWallStyle.WARM_PLASTER.name },
        furnitureSummary = (parsed?.furnitureSummary ?: homeFurnitureSummary).ifBlank { "" },
        civicRoleLabel = parsed?.civicRoleLabel.orEmpty()
    )
}

fun PlayerPresence.resolvedActiveRegion(): HomeRegionSpec =
    resolveHomeRegion(resolvedWorldMeta().activeRegionId)

fun PlayerPresence.resolvedHomeRegion(): HomeRegionSpec =
    resolveHomeRegion(resolvedWorldMeta().homeRegionId)

fun isPresenceVisibleInZone(
    presence: PlayerPresence,
    viewerDockedFerry: FerryRoute?,
    viewerDockedForeign: InternationalTrainRoute?
): Boolean {
    val viewerRegion = resolveActiveRegion(viewerDockedFerry, viewerDockedForeign)
    val peerRegion = presence.resolvedActiveRegion()
    return peerRegion.id == viewerRegion.id
}

enum class MeetupInviteMode(val code: String, val label: String) {
    AT_MY_LOCATION("HERE", "Bulunduğum Yerde Buluş"),
    AT_MY_HOME("HOME", "Evime Davet Et")
}

fun buildMeetupInviteVenueToken(regionId: String, mode: MeetupInviteMode): String =
    "${regionId.take(28)}|${mode.code}".take(60)

fun parseMeetupInviteVenueToken(token: String): Pair<HomeRegionSpec, MeetupInviteMode> {
    val parts = token.split("|")
    val region = resolveHomeRegion(parts.getOrNull(0))
    val mode = if (parts.getOrNull(1) == MeetupInviteMode.AT_MY_HOME.code) {
        MeetupInviteMode.AT_MY_HOME
    } else {
        MeetupInviteMode.AT_MY_LOCATION
    }
    return region to mode
}
