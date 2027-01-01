package com.example.ui.hud

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DistrictVenue
import com.example.data.model.FerryDistrictSpot
import com.example.data.model.FerryRoute
import com.example.data.model.FerrySpotCategory
import com.example.data.model.ForeignDistrictSpot
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.PlayerPresence
import com.example.data.model.RoutineActivity
import com.example.data.model.SimNpcState
import com.example.data.model.ferryDistrictBounds
import com.example.data.model.ferryDistrictResidentsAt
import com.example.data.model.ferrySpotsForRoute
import com.example.data.model.foreignDistrictBounds
import com.example.data.model.foreignDistrictResidentsAt
import com.example.data.model.foreignSpotsForRoute
import com.example.data.model.modaShopkeeper
import com.example.data.model.shopkeepersForFerryRoute
import com.example.data.model.shopkeepersForForeignRoute
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor
import kotlin.math.cos
import kotlin.math.sin

private sealed interface MiniMapTab {
    data object Moda : MiniMapTab
    data class Ferry(val route: FerryRoute) : MiniMapTab
    data class Foreign(val route: InternationalTrainRoute) : MiniMapTab
}

private fun InternationalTrainRoute.shortChipLabel(): String = when (this) {
    InternationalTrainRoute.SOFIA_BUCHAREST -> "Sofya"
    InternationalTrainRoute.VIENNA_BUDAPEST -> "Viyana"
    InternationalTrainRoute.PARIS_MILAN -> "Paris"
    InternationalTrainRoute.TBILISI_BAKU -> "Tiflis"
}

@Composable
fun CompactMiniMapOverlay(
    dockedFerryRoute: FerryRoute?,
    dockedForeignRoute: InternationalTrainRoute?,
    playerX: Float,
    playerZ: Float,
    playerFacing: Float,
    simNpcs: List<SimNpcState>,
    onlinePlayers: List<PlayerPresence>,
    discoveredSpotIds: Set<String>,
    discoveredForeignSpotIds: Set<String>,
    timeSec: Float,
    onOpenExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    var collapsed by remember { mutableStateOf(false) }

    if (collapsed) {
        Surface(
            onClick = { collapsed = false },
            shape = RoundedCornerShape(50),
            color = InkNavyDeep.copy(alpha = 0.90f),
            border = BorderStroke(1.2.dp, BrassGold),
            shadowElevation = 6.dp,
            modifier = modifier
                .height(48.dp)
                .testTag("minimap_expand_chip")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.Map, contentDescription = "Mini Haritayı Aç", tint = BrassGold, modifier = Modifier.size(18.dp))
                Text(
                    text = dockedForeignRoute?.shortChipLabel() ?: dockedFerryRoute?.label ?: "Harita",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentLight,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        return
    }

    val title = dockedForeignRoute?.cityTitle ?: dockedFerryRoute?.label ?: "Moda & İstanbul"
    val subtitle = when {
        dockedForeignRoute != null -> {
            val allSpots = foreignSpotsForRoute(dockedForeignRoute)
            val found = allSpots.count { it.id in discoveredForeignSpotIds }
            "$found/${allSpots.size} mekan"
        }
        dockedFerryRoute != null -> {
            val allSpots = ferrySpotsForRoute(dockedFerryRoute)
            val found = allSpots.count { it.id in discoveredSpotIds }
            "$found/${allSpots.size} mekan"
        }
        else -> "Karaköy ↑ Vapur"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InkNavyDeep.copy(alpha = 0.92f),
        border = BorderStroke(1.4.dp, BrassGold.copy(alpha = 0.85f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .width(126.dp)
            .testTag("compact_minimap_card")
    ) {
        Column {
            // Header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkNavy)
                    .clickable(onClick = onOpenExpanded)
                    .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontSize = 8.sp,
                        color = BrassGold,
                        maxLines = 1
                    )
                }
                Icon(
                    Icons.Rounded.OpenInFull,
                    contentDescription = "Haritayı büyüt",
                    tint = BrassGold,
                    modifier = Modifier.size(14.dp)
                )
            }

            // Live Radar Canvas (tap opens expanded district map)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenExpanded)
                    .testTag("compact_minimap_canvas")
            ) {
                when {
                    dockedForeignRoute != null -> {
                        ForeignDistrictMapCanvas(
                            route = dockedForeignRoute,
                            playerX = playerX,
                            playerZ = playerZ,
                            playerFacing = playerFacing,
                            showPlayer = true,
                            discoveredSpotIds = discoveredForeignSpotIds,
                            timeSec = timeSec,
                            showLabels = false,
                            compact = true
                        )
                    }
                    dockedFerryRoute != null -> {
                        FerryDistrictMapCanvas(
                            route = dockedFerryRoute,
                            playerX = playerX,
                            playerZ = playerZ,
                            playerFacing = playerFacing,
                            showPlayer = true,
                            discoveredSpotIds = discoveredSpotIds,
                            timeSec = timeSec,
                            showLabels = dockedFerryRoute == FerryRoute.KARAKOY,
                            compact = true
                        )
                    }
                    else -> {
                        ModaNeighborhoodMapCanvas(
                            playerX = playerX,
                            playerZ = playerZ,
                            playerFacing = playerFacing,
                            simNpcs = simNpcs,
                            onlinePlayers = onlinePlayers,
                            showLabels = false
                        )
                    }
                }
            }

            // Compact footer toggle to collapse
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InkNavy.copy(alpha = 0.7f))
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .clickable(onClick = onOpenExpanded)
                        .testTag("minimap_open_expanded_button")
                ) {
                    Text("Büyüt", fontSize = 10.sp, color = BrassGold, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(ParchmentBorder.copy(alpha = 0.3f))
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .height(48.dp)
                        .weight(1f)
                        .clickable { collapsed = true }
                        .testTag("minimap_collapse_button")
                ) {
                    Icon(
                        Icons.Rounded.VisibilityOff,
                        contentDescription = "Haritayı gizle",
                        tint = ParchmentLight.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandedMiniMapDialog(
    dockedFerryRoute: FerryRoute?,
    dockedForeignRoute: InternationalTrainRoute?,
    playerX: Float,
    playerZ: Float,
    playerFacing: Float,
    simNpcs: List<SimNpcState>,
    onlinePlayers: List<PlayerPresence>,
    discoveredSpotIds: Set<String>,
    discoveredForeignSpotIds: Set<String>,
    timeSec: Float,
    onClose: () -> Unit,
    onWalkToFerrySpot: (FerryDistrictSpot) -> Unit,
    onTravelToFerryRoute: (FerryRoute) -> Unit,
    onWalkToForeignSpot: (ForeignDistrictSpot) -> Unit,
    onTravelToForeignRoute: (InternationalTrainRoute) -> Unit,
    onWalkToModaVenue: (DistrictVenue) -> Unit
) {
    BackHandler { onClose() }

    var selectedTab by remember(dockedFerryRoute, dockedForeignRoute) {
        mutableStateOf<MiniMapTab>(
            when {
                dockedForeignRoute != null -> MiniMapTab.Foreign(dockedForeignRoute)
                dockedFerryRoute != null -> MiniMapTab.Ferry(dockedFerryRoute)
                else -> MiniMapTab.Ferry(FerryRoute.KARAKOY)
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 22.dp,
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("expanded_minimap_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val headerTitle = when (val tab = selectedTab) {
                            MiniMapTab.Moda -> "Kadıköy–Moda & İstanbul"
                            is MiniMapTab.Ferry -> tab.route.districtTitle
                            is MiniMapTab.Foreign -> "${tab.route.cityTitle} · ${tab.route.countryLabel}"
                        }
                        val headerSub = when (val tab = selectedTab) {
                            MiniMapTab.Moda -> "Ev, kafe, hastane, adliye & vapur iskelesi"
                            is MiniMapTab.Ferry -> if (tab.route == dockedFerryRoute) "Buradasın · Mekana dokunup yürüyebilirsin"
                            else "Vapur iskelesinden gidip tüm sokakları gezebilirsin"
                            is MiniMapTab.Foreign -> if (tab.route == dockedForeignRoute) "Buradasın · Kemerden geçip tüm mekanları gezebilirsin"
                            else "Uluslararası tren bileti alıp tüm caddeleri gezebilirsin"
                        }
                        Text(
                            text = headerTitle,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = ParchmentLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = headerSub,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_expanded_minimap_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Mini haritayı kapat", tint = ParchmentLight)
                    }
                }

                // District switcher tabs: Moda + 5 ferry districts + Ülkeler (4 international train cities)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = selectedTab == MiniMapTab.Moda,
                        onClick = { selectedTab = MiniMapTab.Moda },
                        label = { Text("Moda (Ev)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceWhite,
                            labelColor = InkNavy
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("minimap_tab_moda")
                    )
                    FerryRoute.entries.forEach { route ->
                        val isHere = route == dockedFerryRoute
                        val tabVal = MiniMapTab.Ferry(route)
                        FilterChip(
                            selected = selectedTab == tabVal,
                            onClick = { selectedTab = tabVal },
                            label = {
                                Text(if (isHere) "${route.label} •" else route.label)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MarmaraTeal,
                                selectedLabelColor = SurfaceWhite,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavy
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("minimap_tab_${route.name.lowercase()}")
                        )
                    }
                    Text(
                        text = "· Ülkeler ·",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    InternationalTrainRoute.entries.forEach { route ->
                        val isHere = route == dockedForeignRoute
                        val tabVal = MiniMapTab.Foreign(route)
                        val routeCol = parseHexColor(route.accentHex, Terracotta)
                        FilterChip(
                            selected = selectedTab == tabVal,
                            onClick = { selectedTab = tabVal },
                            label = {
                                Text(if (isHere) "${route.shortChipLabel()} •" else route.shortChipLabel())
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Train,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = routeCol,
                                selectedLabelColor = SurfaceWhite,
                                selectedLeadingIconColor = SurfaceWhite,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavy,
                                iconColor = routeCol
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("minimap_tab_country_${route.name.lowercase()}")
                        )
                    }
                }

                // Live Big Interactive Canvas Map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(InkNavyDeep)
                ) {
                    when (val tab = selectedTab) {
                        is MiniMapTab.Foreign -> {
                            ForeignDistrictMapCanvas(
                                route = tab.route,
                                playerX = playerX,
                                playerZ = playerZ,
                                playerFacing = playerFacing,
                                showPlayer = dockedForeignRoute == tab.route,
                                discoveredSpotIds = discoveredForeignSpotIds,
                                timeSec = timeSec,
                                showLabels = true,
                                compact = false
                            )
                        }
                        is MiniMapTab.Ferry -> {
                            FerryDistrictMapCanvas(
                                route = tab.route,
                                playerX = playerX,
                                playerZ = playerZ,
                                playerFacing = playerFacing,
                                showPlayer = dockedFerryRoute == tab.route,
                                discoveredSpotIds = discoveredSpotIds,
                                timeSec = timeSec,
                                showLabels = true,
                                compact = false
                            )
                        }
                        MiniMapTab.Moda -> {
                            ModaNeighborhoodMapCanvas(
                                playerX = playerX,
                                playerZ = playerZ,
                                playerFacing = playerFacing,
                                simNpcs = simNpcs,
                                onlinePlayers = onlinePlayers,
                                showLabels = true
                            )
                        }
                    }
                }

                // Venue List + Quick Travel/Walk button
                when (val currentTab = selectedTab) {
                    is MiniMapTab.Foreign -> {
                        val route = currentTab.route
                        val spots = remember(route) { foreignSpotsForRoute(route) }
                        val isHere = dockedForeignRoute == route
                        val routeCol = parseHexColor(route.accentHex, Terracotta)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${route.shortChipLabel()} (${spots.count { it.id in discoveredForeignSpotIds }}/${spots.size} keşfedildi)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkNavy
                            )
                            if (!isHere) {
                                Button(
                                    onClick = { onTravelToForeignRoute(route) },
                                    colors = ButtonDefaults.buttonColors(containerColor = routeCol, contentColor = SurfaceWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("minimap_train_ticket_${route.name.lowercase()}")
                                ) {
                                    Icon(Icons.Rounded.Train, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tren Bileti (${route.fare} ₺)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(spots, key = { it.id }) { spot ->
                                val discovered = spot.id in discoveredForeignSpotIds
                                val badgeCol = parseHexColor(spot.category.badgeHex, Terracotta)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, if (discovered) ModaSage.copy(alpha = 0.6f) else ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(badgeCol.copy(alpha = 0.16f))
                                        ) {
                                            Icon(
                                                if (discovered) Icons.Rounded.CheckCircle else Icons.Rounded.Place,
                                                contentDescription = null,
                                                tint = if (discovered) ModaSage else badgeCol,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spot.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkNavy,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${spot.category.label} · ${spot.subtitle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onWalkToForeignSpot(spot) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, badgeCol),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("minimap_go_${spot.id}")
                                        ) {
                                            Icon(
                                                if (isHere) Icons.Rounded.DirectionsWalk else Icons.Rounded.Train,
                                                contentDescription = null,
                                                tint = badgeCol,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isHere) "Yürü" else "Bilet",
                                                fontSize = 12.sp,
                                                color = InkNavy,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is MiniMapTab.Ferry -> {
                        val ferryRoute = currentTab.route
                        val spots = remember(ferryRoute) { ferrySpotsForRoute(ferryRoute) }
                        val isHere = dockedFerryRoute == ferryRoute
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ferryRoute.label} Mekanları (${spots.count { it.id in discoveredSpotIds }}/${spots.size} keşfedildi)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkNavy
                            )
                            if (!isHere) {
                                Button(
                                    onClick = { onTravelToFerryRoute(ferryRoute) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal, contentColor = SurfaceWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("minimap_board_ferry_${ferryRoute.name.lowercase()}")
                                ) {
                                    Icon(Icons.Rounded.DirectionsBoat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Vapura Bin (${ferryRoute.fare} ₺)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(spots, key = { it.id }) { spot ->
                                val discovered = spot.id in discoveredSpotIds
                                val badgeCol = parseHexColor(spot.category.badgeHex, Terracotta)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, if (discovered) ModaSage.copy(alpha = 0.6f) else ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(badgeCol.copy(alpha = 0.16f))
                                        ) {
                                            Icon(
                                                if (discovered) Icons.Rounded.CheckCircle else Icons.Rounded.Place,
                                                contentDescription = null,
                                                tint = if (discovered) ModaSage else badgeCol,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spot.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkNavy,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${spot.category.label} · ${spot.subtitle}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onWalkToFerrySpot(spot) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, badgeCol),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("minimap_go_${spot.id}")
                                        ) {
                                            Icon(
                                                if (isHere) Icons.Rounded.DirectionsWalk else Icons.Rounded.DirectionsBoat,
                                                contentDescription = null,
                                                tint = badgeCol,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isHere) "Yürü" else "Git",
                                                fontSize = 12.sp,
                                                color = InkNavy,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    MiniMapTab.Moda -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(DistrictVenue.entries, key = { it.name }) { venue ->
                                val badgeCol = parseHexColor(venue.roofHex, Terracotta)
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(badgeCol)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(venue.title, fontWeight = FontWeight.Bold, color = InkNavy, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(venue.districtLabel, color = InkMuted, fontSize = 11.sp, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = { onWalkToModaVenue(venue) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Yürü", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkNavy)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForeignDistrictMapCanvas(
    route: InternationalTrainRoute,
    playerX: Float,
    playerZ: Float,
    playerFacing: Float,
    showPlayer: Boolean,
    discoveredSpotIds: Set<String>,
    timeSec: Float,
    showLabels: Boolean,
    compact: Boolean
) {
    val textMeasurer = rememberTextMeasurer()
    val bounds = remember(route) { foreignDistrictBounds(route) }
    val spots = remember(route) { foreignSpotsForRoute(route) }
    val residents = foreignDistrictResidentsAt(route, timeSec)
    val groundTone = when (route) {
        InternationalTrainRoute.SOFIA_BUCHAREST -> Color(0xFFDCC896)
        InternationalTrainRoute.PARIS_MILAN -> Color(0xFFBDC0C6)
        InternationalTrainRoute.TBILISI_BAKU -> Color(0xFFD2C1A8)
        InternationalTrainRoute.VIENNA_BUDAPEST -> Color(0xFFDDD8CC)
    }

    val minX = bounds.minX - 1.5f
    val maxX = bounds.maxX + 1.5f
    val minZ = bounds.minZ - 3.6f
    val maxZ = -64.5f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        fun toScreen(wx: Float, wz: Float): Offset = Offset(
            ((wx - minX) / (maxX - minX)) * w,
            ((wz - minZ) / (maxZ - minZ)) * h
        )

        fun toSize(ww: Float, wd: Float): Size = Size(
            (ww / (maxX - minX)) * w,
            (wd / (maxZ - minZ)) * h
        )

        // Background stone / river strip behind back monuments
        drawRect(color = if (route != InternationalTrainRoute.SOFIA_BUCHAREST) Color(0xFF1F6C82) else Color(0xFF6B8F60))

        // Main city square ground
        drawRoundRect(
            color = groundTone,
            topLeft = toScreen(bounds.minX - 0.5f, bounds.minZ - 0.2f),
            size = toSize(bounds.maxX - bounds.minX + 1.0f, (-67.4f) - (bounds.minZ - 0.2f)),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Railway tracks at bottom (z = -66.2)
        drawRect(
            color = Color(0xFF4A433E),
            topLeft = toScreen(minX, -67.3f),
            size = toSize(maxX - minX, 2.8f)
        )
        drawRect(
            color = Color(0xFFC99A4E),
            topLeft = toScreen(-5.5f, -66.8f),
            size = toSize(11.0f, 1.4f)
        )

        // Walkable cobblestone avenues (station promenade, upper boulevard, central arch avenue)
        drawRect(
            color = Color(0xFFF3ECE0).copy(alpha = 0.72f),
            topLeft = toScreen(-23.5f, -72.4f),
            size = toSize(47.0f, 3.0f)
        )
        drawRect(
            color = Color(0xFFF3ECE0).copy(alpha = 0.72f),
            topLeft = toScreen(-22.5f, -80.1f),
            size = toSize(45.0f, 3.4f)
        )
        drawRect(
            color = Color(0xFFF3ECE0).copy(alpha = 0.72f),
            topLeft = toScreen(-2.8f, -80.2f),
            size = toSize(5.6f, 10.8f)
        )

        // Draw every venue footprint
        for (spot in spots) {
            val tl = toScreen(spot.x - spot.width * 0.5f, spot.z - spot.depth * 0.5f)
            val sz = toSize(spot.width, spot.depth)
            val fill = parseHexColor(spot.category.badgeHex, Terracotta)
            val discovered = spot.id in discoveredSpotIds

            drawRoundRect(
                color = if (spot.isWalkable) Color(0xFFD5B87A).copy(alpha = 0.85f) else fill,
                topLeft = tl,
                size = sz,
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = if (discovered) Color(0xFF56C24A) else Color.White.copy(alpha = 0.85f),
                topLeft = tl,
                size = sz,
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = if (discovered) 2.2f else 1.2f)
            )

            // Door marker
            drawCircle(
                color = Color(0xFFFBF6EC),
                radius = if (compact) 2.2f else 4f,
                center = toScreen(spot.doorX, spot.doorZ)
            )

            if (showLabels) {
                drawTinyLabel(
                    textMeasurer = textMeasurer,
                    label = spot.shortLabel,
                    center = Offset(tl.x + sz.width * 0.5f, tl.y - if (compact) 7f else 12f),
                    fontSize = if (compact) 6.5f else 9f,
                    bgAlpha = 0.8f
                )
            }
        }

        // Strolling & shopping locals (gold badge when carrying a shopping bag)
        for (res in residents) {
            val rp = toScreen(res.x, res.z)
            val dotColor = if (res.carryingBag) Color(0xFFD4882A) else Color(0xFF3B7E34)
            val radius = if (compact) {
                if (res.carryingBag) 2.8f else 2.2f
            } else {
                if (res.carryingBag) 4.8f else 4.0f
            }
            drawCircle(color = dotColor, radius = radius, center = rp)
            drawCircle(color = Color.White, radius = radius, center = rp, style = Stroke(1f))
        }

        // Named local baker / shopkeeper apron badge
        for (keeper in shopkeepersForForeignRoute(route)) {
            val kp = toScreen(keeper.x, keeper.z)
            val s = if (compact) 5.6f else 8.8f
            drawRect(
                color = Color(0xFF2E8B57),
                topLeft = Offset(kp.x - s * 0.5f, kp.y - s * 0.5f),
                size = Size(s, s)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(kp.x - s * 0.5f, kp.y - s * 0.5f),
                size = Size(s, s),
                style = Stroke(1.2f)
            )
        }

        if (showPlayer) {
            drawPlayerArrow(toScreen(playerX, playerZ), playerFacing, if (compact) 5.8f else 9f)
        }
    }
}

@Composable
private fun FerryDistrictMapCanvas(
    route: FerryRoute,
    playerX: Float,
    playerZ: Float,
    playerFacing: Float,
    showPlayer: Boolean,
    discoveredSpotIds: Set<String>,
    timeSec: Float,
    showLabels: Boolean,
    compact: Boolean
) {
    val textMeasurer = rememberTextMeasurer()
    val bounds = remember(route) { ferryDistrictBounds(route) }
    val spots = remember(route) { ferrySpotsForRoute(route) }
    val residents = ferryDistrictResidentsAt(route, timeSec)

    // Pad slightly so water + piers show clearly
    val minX = bounds.minX - 1.5f
    val maxX = bounds.maxX + 1.5f
    val minZ = bounds.minZ - 3.6f
    val maxZ = bounds.maxZ + 1.6f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        fun toScreen(wx: Float, wz: Float): Offset {
            val sx = ((wx - minX) / (maxX - minX)) * w
            val sy = ((wz - minZ) / (maxZ - minZ)) * h
            return Offset(sx, sy)
        }

        fun toSize(ww: Float, wd: Float): Size = Size(
            (ww / (maxX - minX)) * w,
            (wd / (maxZ - minZ)) * h
        )

        // Sea background
        drawRect(color = Color(0xFF1F6C82))

        // Land ground block
        val landTopLeft = toScreen(bounds.minX - 0.5f, bounds.minZ + 0.4f)
        val landSize = toSize(bounds.maxX - bounds.minX + 1.0f, bounds.maxZ - bounds.minZ + 1.2f)
        drawRoundRect(
            color = Color(0xFFE7DEC9),
            topLeft = landTopLeft,
            size = landSize,
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Pier wood strip
        val pierX = when (route) {
            FerryRoute.KARAKOY -> -14.0f
            FerryRoute.BESIKTAS -> 18.0f
            FerryRoute.USKUDAR -> 4.0f
            FerryRoute.EMINONU -> -32.0f
            FerryRoute.ADALAR -> 38.0f
        }
        val pierZ = if (route == FerryRoute.ADALAR) 43.5f else 59.0f
        val pierPos = toScreen(pierX - 3.6f, pierZ - 2.0f)
        drawRect(color = Color(0xFF8A6240), topLeft = pierPos, size = toSize(7.2f, 4.0f))

        // Streets for Karaköy (2-tier street grid + central avenue)
        if (route == FerryRoute.KARAKOY) {
            // Lower promenade
            drawRect(
                color = Color(0xFFCBBFAD),
                topLeft = toScreen(-28.0f, 59.8f),
                size = toSize(27.8f, 3.8f)
            )
            // Upper boulevard
            drawRect(
                color = Color(0xFFCBBFAD),
                topLeft = toScreen(-28.0f, 71.2f),
                size = toSize(27.8f, 4.0f)
            )
            // Central Kamondo Avenue
            drawRect(
                color = Color(0xFFCBBFAD),
                topLeft = toScreen(-16.8f, 59.8f),
                size = toSize(5.6f, 19.2f)
            )
        } else {
            // Single wide coastal promenade
            drawRect(
                color = Color(0xFFCBBFAD),
                topLeft = toScreen(bounds.minX, bounds.minZ + 1.4f),
                size = toSize(bounds.maxX - bounds.minX, 3.6f)
            )
        }

        // Draw every venue footprint
        for (spot in spots) {
            val tl = toScreen(spot.x - spot.width * 0.5f, spot.z - spot.depth * 0.5f)
            val sz = toSize(spot.width, spot.depth)
            val fill = parseHexColor(spot.category.badgeHex, Terracotta)
            val discovered = spot.id in discoveredSpotIds

            drawRoundRect(
                color = if (spot.isWalkable) Color(0xFFD5B87A).copy(alpha = 0.85f) else fill,
                topLeft = tl,
                size = sz,
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = if (discovered) Color(0xFF56C24A) else Color.White.copy(alpha = 0.8f),
                topLeft = tl,
                size = sz,
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = if (discovered) 2.2f else 1.2f)
            )

            // Door dot
            val doorPos = toScreen(spot.doorX, spot.doorZ)
            drawCircle(color = Color(0xFFFBF6EC), radius = if (compact) 2.5f else 4f, center = doorPos)

            if (showLabels) {
                drawTinyLabel(
                    textMeasurer = textMeasurer,
                    label = spot.shortLabel,
                    center = Offset(tl.x + sz.width * 0.5f, tl.y - if (compact) 8f else 13f),
                    fontSize = if (compact) 7f else 9.5f,
                    bgAlpha = 0.78f
                )
            }
        }

        // Ambient strolling & shopping locals (gold badge when carrying a shopping bag)
        for (res in residents) {
            val rp = toScreen(res.x, res.z)
            val dotColor = if (res.carryingBag) Color(0xFFD4882A) else Color(0xFF3B7E34)
            val radius = if (compact) {
                if (res.carryingBag) 3.1f else 2.5f
            } else {
                if (res.carryingBag) 5.0f else 4.2f
            }
            drawCircle(color = dotColor, radius = radius, center = rp)
            drawCircle(color = Color.White, radius = radius, center = rp, style = Stroke(1f))
        }

        // Named shopkeeper (Bakkal Amca / Esnaf) apron badge
        for (keeper in shopkeepersForFerryRoute(route)) {
            val kp = toScreen(keeper.x, keeper.z)
            val s = if (compact) 5.6f else 8.8f
            drawRect(
                color = Color(0xFF2E8B57),
                topLeft = Offset(kp.x - s * 0.5f, kp.y - s * 0.5f),
                size = Size(s, s)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(kp.x - s * 0.5f, kp.y - s * 0.5f),
                size = Size(s, s),
                style = Stroke(1.2f)
            )
        }

        // Player dot + facing triangle
        if (showPlayer) {
            val pp = toScreen(playerX, playerZ)
            drawPlayerArrow(pp, playerFacing, if (compact) 6f else 9f)
        }
    }
}

@Composable
private fun ModaNeighborhoodMapCanvas(
    playerX: Float,
    playerZ: Float,
    playerFacing: Float,
    simNpcs: List<SimNpcState>,
    onlinePlayers: List<PlayerPresence>,
    showLabels: Boolean
) {
    val textMeasurer = rememberTextMeasurer()
    val minX = -48f
    val maxX = 48f
    val minZ = -42f
    val maxZ = 66f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        fun toScreen(wx: Float, wz: Float): Offset = Offset(
            ((wx - minX) / (maxX - minX)) * w,
            ((wz - minZ) / (maxZ - minZ)) * h
        )

        fun toSize(ww: Float, wd: Float): Size = Size(
            (ww / (maxX - minX)) * w,
            (wd / (maxZ - minZ)) * h
        )

        // Sea bottom strip (z > 21)
        drawRect(color = Color(0xFF1F6C82))
        // Moda land mass (north)
        drawRect(
            color = Color(0xFF6B8F60),
            topLeft = toScreen(minX, minZ),
            size = toSize(maxX - minX, 21.5f - minZ)
        )
        // Opposite shoreline silhouette (Karaköy, Üsküdar, Eminönü, Beşiktaş)
        drawRect(
            color = Color(0xFFD9CDBA),
            topLeft = toScreen(minX, 55.5f),
            size = toSize(maxX - minX, maxZ - 55.5f)
        )
        if (showLabels) {
            drawTinyLabel(textMeasurer, "Eminönü", toScreen(-32f, 59.5f), 8.5f, 0.8f)
            drawTinyLabel(textMeasurer, "Karaköy", toScreen(-14f, 59.5f), 9.0f, 0.9f)
            drawTinyLabel(textMeasurer, "Üsküdar", toScreen(4f, 59.5f), 8.5f, 0.8f)
            drawTinyLabel(textMeasurer, "Beşiktaş", toScreen(18f, 59.5f), 8.5f, 0.8f)
            drawTinyLabel(textMeasurer, "Adalar", toScreen(38f, 47.0f), 8.5f, 0.8f)
        }

        // Main avenue crossroad
        drawRect(color = Color(0xFF45494F), topLeft = toScreen(minX, -12.5f), size = toSize(maxX - minX, 3.6f))
        drawRect(color = Color(0xFF45494F), topLeft = toScreen(minX, 8.8f), size = toSize(maxX - minX, 3.4f))
        drawRect(color = Color(0xFF45494F), topLeft = toScreen(-12.5f, minZ), size = toSize(3.0f, 21.5f - minZ))
        drawRect(color = Color(0xFF45494F), topLeft = toScreen(10.0f, minZ), size = toSize(3.0f, 21.5f - minZ))

        // Home lot center
        drawRoundRect(
            color = Color(0xFFF3E6CF),
            topLeft = toScreen(-8.2f, -6.6f),
            size = toSize(16.4f, 13.2f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFFA84A35),
            topLeft = toScreen(-5.8f, -4.5f),
            size = toSize(11.6f, 9.0f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(2f)
        )

        // District venues on Moda map
        for (v in DistrictVenue.entries) {
            if (v.z > 35f) continue // opposite shore labels already drawn above
            val pos = toScreen(v.x, v.z)
            drawCircle(color = parseHexColor(v.roofHex, Terracotta), radius = 4.2f, center = pos)
        }

        // NPC dots (green outline when heading to/from Moda Bakkalı)
        for (npc in simNpcs) {
            val isShopping = npc.routine == RoutineActivity.SHOPPING
            val center = toScreen(npc.posX, npc.posZ)
            drawCircle(
                color = if (isShopping) Color(0xFFD4882A) else Color(0xFFE5B96B),
                radius = if (isShopping) 3.6f else 2.6f,
                center = center
            )
            if (isShopping) {
                drawCircle(color = Color(0xFF2E8B57), radius = 3.8f, center = center, style = Stroke(1.2f))
            }
        }
        // Online player dots
        for (other in onlinePlayers) {
            drawCircle(color = Color(0xFF35B5C4), radius = 3.2f, center = toScreen(other.posX.toFloat(), other.posZ.toFloat()))
        }

        // Moda Bakkalı shopkeeper (Rıza Amca) marker
        val modaKeeper = modaShopkeeper()
        val mkp = toScreen(modaKeeper.x, modaKeeper.z)
        drawRect(color = Color(0xFF2E8B57), topLeft = Offset(mkp.x - 4.0f, mkp.y - 4.0f), size = Size(8.0f, 8.0f))
        drawRect(color = Color.White, topLeft = Offset(mkp.x - 4.0f, mkp.y - 4.0f), size = Size(8.0f, 8.0f), style = Stroke(1.1f))

        drawPlayerArrow(toScreen(playerX, playerZ), playerFacing, if (showLabels) 8.5f else 6.5f)
    }
}

private fun DrawScope.drawPlayerArrow(center: Offset, facingRad: Float, radius: Float) {
    val fx = sin(facingRad)
    val fz = cos(facingRad)
    val tip = Offset(center.x + fx * radius, center.y + fz * radius)
    val left = Offset(center.x - fz * radius * 0.62f - fx * radius * 0.55f, center.y + fx * radius * 0.62f - fz * radius * 0.55f)
    val right = Offset(center.x + fz * radius * 0.62f - fx * radius * 0.55f, center.y - fx * radius * 0.62f - fz * radius * 0.55f)
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(left.x, left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawCircle(color = Color(0xFF56C24A).copy(alpha = 0.25f), radius = radius * 1.45f, center = center)
    drawPath(path = path, color = Color(0xFF56C24A))
    drawPath(path = path, color = Color.White, style = Stroke(width = 1.5f))
}

private fun DrawScope.drawTinyLabel(
    textMeasurer: TextMeasurer,
    label: String,
    center: Offset,
    fontSize: Float,
    bgAlpha: Float
) {
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(color = Color.White, fontSize = fontSize.sp, fontWeight = FontWeight.Bold)
    )
    val padX = 4f
    val padY = 1.5f
    val tw = measured.size.width.toFloat()
    val th = measured.size.height.toFloat()
    val tx = (center.x - tw * 0.5f).coerceIn(2f, (size.width - tw - 2f).coerceAtLeast(2f))
    val ty = (center.y - th * 0.5f).coerceIn(2f, (size.height - th - 2f).coerceAtLeast(2f))
    drawRoundRect(
        color = Color(0xFF14202B).copy(alpha = bgAlpha),
        topLeft = Offset(tx - padX, ty - padY),
        size = Size(tw + padX * 2f, th + padY * 2f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawText(textLayoutResult = measured, topLeft = Offset(tx, ty))
}
