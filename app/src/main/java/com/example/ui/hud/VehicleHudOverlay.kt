package com.example.ui.hud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Deck
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KingBed
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Panorama
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveVehicleSession
import com.example.data.model.DistrictVenue
import com.example.data.model.FerryPhase
import com.example.data.model.FerryRoute
import com.example.data.model.FerrySeatArea
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.TimeMood
import com.example.data.model.TrainCarArea
import com.example.data.model.TrainPhase
import com.example.data.model.VehicleKind
import com.example.data.model.VehiclePrompt
import com.example.data.model.VehicleRideMode
import com.example.data.model.WeatherKind
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta

@Composable
fun VehicleProximityPill(
    prompt: VehiclePrompt,
    onBoard: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFerry = prompt.kind == VehicleKind.FERRY
    val isTrain = prompt.kind == VehicleKind.EXPRESS_TRAIN
    val icon = when (prompt.kind) {
        VehicleKind.FERRY -> Icons.Rounded.DirectionsBoat
        VehicleKind.EXPRESS_TRAIN -> Icons.Rounded.Train
        VehicleKind.TAXI -> Icons.Rounded.LocalTaxi
        VehicleKind.MINIBUS -> Icons.Rounded.DirectionsBus
        else -> Icons.Rounded.DirectionsCar
    }
    Surface(
        onClick = { onBoard(prompt.vehicleId) },
        shape = RoundedCornerShape(50),
        color = when {
            isFerry -> MarmaraTeal
            isTrain -> Terracotta
            else -> InkNavy
        },
        border = BorderStroke(1.5.dp, BrassGold),
        shadowElevation = 8.dp,
        modifier = modifier
            .height(52.dp)
            .testTag("vehicle_proximity_board_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = prompt.label, tint = BrassGold, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = prompt.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = ParchmentLight,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = prompt.subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrassGold
                )
            }
        }
    }
}

@Composable
fun ActiveVehicleHud(
    session: ActiveVehicleSession,
    onDriveInput: (throttle: Float, steer: Float) -> Unit,
    onToggleHeadlights: () -> Unit,
    onToggleLaneAssist: () -> Unit,
    onHonkOrWhistle: () -> Unit,
    onAutoDriveTo: (DistrictVenue) -> Unit,
    onSelectFerryRoute: (FerryRoute) -> Unit,
    onSelectFerrySeatArea: (FerrySeatArea) -> Unit = {},
    onStartFerryNow: () -> Unit,
    onEnjoyTeaSimit: () -> Unit,
    onExploreRemoteLandmark: () -> Unit = {},
    onOpenRemotePublisher: () -> Unit = {},
    onWriteAtRemoteCafe: () -> Unit = {},
    onDisembarkFerry: () -> Unit = {},
    onSelectTrainCarArea: (TrainCarArea) -> Unit = {},
    onStartTrainNow: () -> Unit = {},
    onEnjoyTrainDiningCar: () -> Unit = {},
    onWriteOnTrain: () -> Unit = {},
    onExploreForeignLandmark: () -> Unit = {},
    onOpenForeignPublisher: () -> Unit = {},
    onWriteAtForeignCafe: () -> Unit = {},
    onDisembarkForeign: () -> Unit = {},
    timeMood: TimeMood = TimeMood.MORNING,
    weatherKind: WeatherKind = WeatherKind.CLEAR,
    onRequestMinibusStop: () -> Unit = {},
    onPassMinibusFare: () -> Unit = {},
    onChatOnRide: () -> Unit = {},
    onWindowViewOnRide: () -> Unit = {},
    onTakeNoteOnRide: () -> Unit = {},
    onToggleWipers: () -> Unit = {},
    onToggleCabinWindow: () -> Unit = {},
    onSkipToDestination: () -> Unit = {},
    onRefuelCar: () -> Unit = {},
    onExitVehicle: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        session.kind == VehicleKind.FERRY -> {
            FerryDeckHud(
                session = session,
                onHonkOrWhistle = onHonkOrWhistle,
                onSelectRoute = onSelectFerryRoute,
                onSelectSeatArea = onSelectFerrySeatArea,
                onStartNow = onStartFerryNow,
                onEnjoyTeaSimit = onEnjoyTeaSimit,
                onExploreRemoteLandmark = onExploreRemoteLandmark,
                onOpenRemotePublisher = onOpenRemotePublisher,
                onWriteAtRemoteCafe = onWriteAtRemoteCafe,
                onDisembarkFerry = onDisembarkFerry,
                onExit = onExitVehicle,
                modifier = modifier
            )
        }
        session.kind == VehicleKind.EXPRESS_TRAIN -> {
            TrainJourneyHud(
                session = session,
                onHonkOrWhistle = onHonkOrWhistle,
                onSelectCarArea = onSelectTrainCarArea,
                onStartNow = onStartTrainNow,
                onEnjoyDiningCar = onEnjoyTrainDiningCar,
                onWriteOnTrain = onWriteOnTrain,
                onExploreForeignLandmark = onExploreForeignLandmark,
                onOpenForeignPublisher = onOpenForeignPublisher,
                onWriteAtForeignCafe = onWriteAtForeignCafe,
                onDisembarkForeign = onDisembarkForeign,
                onExit = onExitVehicle,
                modifier = modifier
            )
        }
        session.kind == VehicleKind.MINIBUS || (session.kind == VehicleKind.TAXI && session.rideMode == VehicleRideMode.PASSENGER) -> {
            TransitRideHud(
                session = session,
                timeMood = timeMood,
                weatherKind = weatherKind,
                onRequestStop = onRequestMinibusStop,
                onPassFare = onPassMinibusFare,
                onChat = onChatOnRide,
                onWindowView = onWindowViewOnRide,
                onTakeNote = onTakeNoteOnRide,
                onToggleWipers = onToggleWipers,
                onToggleCabinWindow = onToggleCabinWindow,
                onHonk = onHonkOrWhistle,
                onSkipToDestination = onSkipToDestination,
                onExit = onExitVehicle,
                modifier = modifier
            )
        }
        else -> {
            CarCockpitHud(
                session = session,
                onDriveInput = onDriveInput,
                onToggleHeadlights = onToggleHeadlights,
                onToggleLaneAssist = onToggleLaneAssist,
                onToggleWipers = onToggleWipers,
                onRefuelCar = onRefuelCar,
                onHonk = onHonkOrWhistle,
                onAutoDriveTo = onAutoDriveTo,
                onExit = onExitVehicle,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun CarCockpitHud(
    session: ActiveVehicleSession,
    onDriveInput: (Float, Float) -> Unit,
    onToggleHeadlights: () -> Unit,
    onToggleLaneAssist: () -> Unit,
    onToggleWipers: () -> Unit,
    onRefuelCar: () -> Unit,
    onHonk: () -> Unit,
    onAutoDriveTo: (DistrictVenue) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var steerLeft by remember { mutableStateOf(false) }
    var steerRight by remember { mutableStateOf(false) }
    var gasPressed by remember { mutableStateOf(false) }
    var brakePressed by remember { mutableStateOf(false) }

    fun pushInputs() {
        val throttle = when {
            gasPressed && !brakePressed -> 1f
            brakePressed && !gasPressed -> -1f
            else -> 0f
        }
        val steer = when {
            steerLeft && !steerRight -> -1f
            steerRight && !steerLeft -> 1f
            else -> 0f
        }
        onDriveInput(throttle, steer)
    }

    DisposableEffect(Unit) {
        onDispose { onDriveInput(0f, 0f) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Driving Telemetry Bar
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = InkNavyDeep.copy(alpha = 0.92f),
                border = BorderStroke(
                    1.2.dp,
                    if (session.nearCollisionWarning || session.pedestrianWarning) ErrorCrimson else BrassGold
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = when {
                                session.nearCollisionWarning || session.pedestrianWarning -> Icons.Rounded.Warning
                                session.kind == VehicleKind.TAXI -> Icons.Rounded.LocalTaxi
                                else -> Icons.Rounded.DirectionsCar
                            },
                            contentDescription = null,
                            tint = if (session.nearCollisionWarning || session.pedestrianWarning) Color(0xFFFFB4AB) else BrassGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = session.vehicleTitle.ifBlank { if (session.kind == VehicleKind.TAXI) "İstanbul Sarı Taksi" else "Otomobil Sürüşü" },
                                style = MaterialTheme.typography.labelLarge,
                                color = ParchmentLight,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = buildString {
                                    append(session.statusText)
                                    if (session.kind == VehicleKind.TAXI && session.taxiMeterFare > 0L) {
                                        append(" · ${session.taxiMeterFare} ₺")
                                    } else if (session.kind == VehicleKind.CAR) {
                                        append(" · Yakıt %${session.fuelPercent} · Bakım %${session.maintenancePercent}")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (session.nearCollisionWarning || session.pedestrianWarning || (session.kind == VehicleKind.CAR && session.fuelPercent <= 20)) Color(0xFFFFB4AB) else BrassGold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = InkNavy,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = "Hız", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${session.speedDisplay} km/s",
                                style = MaterialTheme.typography.labelLarge,
                                color = ParchmentLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Quick utility pills: Far, Şerit Takip, Korna, Park Et
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DriveTogglePill(
                    icon = Icons.Rounded.LightMode,
                    label = if (session.headlightsOn) "Far Açık" else "Far",
                    active = session.headlightsOn,
                    testTag = "drive_headlights_button",
                    onClick = onToggleHeadlights
                )
                DriveTogglePill(
                    icon = Icons.Rounded.TrackChanges,
                    label = if (session.laneAssist) "Şerit Açık" else "Serbest",
                    active = session.laneAssist,
                    testTag = "drive_lane_assist_button",
                    onClick = onToggleLaneAssist
                )
                DriveTogglePill(
                    icon = Icons.Rounded.WaterDrop,
                    label = if (session.wipersOn) "Silecek Açık" else "Silecek",
                    active = session.wipersOn,
                    testTag = "drive_wipers_button",
                    onClick = onToggleWipers
                )
                if (session.kind == VehicleKind.CAR && session.fuelPercent < 80) {
                    DriveTogglePill(
                        icon = Icons.Rounded.LocalGasStation,
                        label = "Yakıt Al (%${session.fuelPercent})",
                        active = true,
                        activeColor = if (session.fuelPercent <= 20) ErrorCrimson else BrassGold,
                        darkContentWhenActive = session.fuelPercent > 20,
                        testTag = "drive_refuel_button",
                        onClick = onRefuelCar
                    )
                }
                DriveTogglePill(
                    icon = Icons.Rounded.NotificationsActive,
                    label = "Korna",
                    active = false,
                    testTag = "drive_horn_button",
                    onClick = onHonk
                )
                DriveTogglePill(
                    icon = Icons.Rounded.ExitToApp,
                    label = "Park Et & İn",
                    active = true,
                    activeColor = Terracotta,
                    testTag = "drive_exit_button",
                    onClick = onExit
                )
            }

            // Auto-drive & Auto-park Destination chips
            val quickDestinations = listOf(
                DistrictVenue.CAFE,
                DistrictVenue.TEA_GARDEN,
                DistrictVenue.BOOKSTORE,
                DistrictVenue.PUB_MODA_CIZGI,
                DistrictVenue.PIER
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickDestinations.forEach { venue ->
                    val selected = session.autoDriveTarget == venue
                    Surface(
                        onClick = { onAutoDriveTo(venue) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MarmaraTeal else InkNavyDeep.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, if (selected) BrassGold else ParchmentBorder.copy(alpha = 0.35f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Navigation, contentDescription = null, tint = BrassGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(venue.title, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                        }
                    }
                }
            }
        }

        // Bottom ergonomic steering + Gas/Brake pedals
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HoldControlButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    label = "SOL",
                    active = steerLeft,
                    baseColor = InkNavyDeep.copy(alpha = 0.88f),
                    activeColor = BrassGold,
                    sizeDp = 64,
                    testTag = "drive_steer_left"
                ) { pressed ->
                    steerLeft = pressed
                    pushInputs()
                }
                HoldControlButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    label = "SAĞ",
                    active = steerRight,
                    baseColor = InkNavyDeep.copy(alpha = 0.88f),
                    activeColor = BrassGold,
                    sizeDp = 64,
                    testTag = "drive_steer_right"
                ) { pressed ->
                    steerRight = pressed
                    pushInputs()
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HoldControlButton(
                    icon = Icons.Rounded.Warning,
                    label = "FREN",
                    active = brakePressed,
                    baseColor = Terracotta.copy(alpha = 0.88f),
                    activeColor = ErrorCrimson,
                    sizeDp = 60,
                    testTag = "drive_brake_pedal"
                ) { pressed ->
                    brakePressed = pressed
                    pushInputs()
                }
                HoldControlButton(
                    icon = Icons.Rounded.PlayArrow,
                    label = "GAZ",
                    active = gasPressed,
                    baseColor = ModaSage.copy(alpha = 0.92f),
                    activeColor = BrassGold,
                    sizeDp = 72,
                    testTag = "drive_gas_pedal"
                ) { pressed ->
                    gasPressed = pressed
                    pushInputs()
                }
            }
        }
    }
}

@Composable
private fun FerryDeckHud(
    session: ActiveVehicleSession,
    onHonkOrWhistle: () -> Unit,
    onSelectRoute: (FerryRoute) -> Unit,
    onSelectSeatArea: (FerrySeatArea) -> Unit = {},
    onStartNow: () -> Unit,
    onEnjoyTeaSimit: () -> Unit,
    onExploreRemoteLandmark: () -> Unit = {},
    onOpenRemotePublisher: () -> Unit = {},
    onWriteAtRemoteCafe: () -> Unit = {},
    onDisembarkFerry: () -> Unit = {},
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val route = session.ferryRoute ?: FerryRoute.KARAKOY
    val phase = session.ferryPhase ?: FerryPhase.BOARDING
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = InkNavyDeep.copy(alpha = 0.92f),
            border = BorderStroke(1.3.dp, BrassGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DirectionsBoat, contentDescription = null, tint = BrassGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Kadıköy–Moda ⇄ ${route.label}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ParchmentLight,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${phase.label} · ${session.statusText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                        }
                    }
                    Text(
                        text = "${session.speedDisplay} kt",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentLight,
                        fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { session.ferryProgress.coerceIn(0f, 1f) },
                    color = BrassGold,
                    trackColor = InkNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (phase == FerryPhase.BOARDING || phase == FerryPhase.DOCKED_REMOTE) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FerryRoute.entries.forEach { r ->
                        val active = r == route
                        Surface(
                            onClick = { onSelectRoute(r) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) MarmaraTeal else InkNavyDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.2.dp, if (active) BrassGold else ParchmentBorder.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("ferry_route_${r.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = r.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ParchmentLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${r.fare} ₺",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrassGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = r.landmarkName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentLight.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            if (phase == FerryPhase.DOCKED_REMOTE) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InkNavyDeep.copy(alpha = 0.94f),
                    border = BorderStroke(1.3.dp, BrassGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "⚓ ${route.destinationPier} (${route.districtTitle})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ParchmentLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "📍 ${route.landmarkName} · 🏛 ${route.publisherHouseName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassGold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DriveTogglePill(
                                icon = Icons.Rounded.Explore,
                                label = "Gez: ${route.landmarkName}",
                                active = true,
                                activeColor = BrassGold,
                                darkContentWhenActive = true,
                                testTag = "ferry_explore_landmark_button",
                                onClick = onExploreRemoteLandmark
                            )
                            DriveTogglePill(
                                icon = Icons.Rounded.AutoStories,
                                label = "Yayınevi: ${route.publisherHouseName}",
                                active = true,
                                activeColor = ModaSage,
                                darkContentWhenActive = true,
                                testTag = "ferry_remote_publisher_button",
                                onClick = onOpenRemotePublisher
                            )
                            DriveTogglePill(
                                icon = Icons.Rounded.Edit,
                                label = "Sahil Kafesinde Yaz",
                                active = true,
                                activeColor = MarmaraTeal,
                                testTag = "ferry_write_remote_cafe_button",
                                onClick = onWriteAtRemoteCafe
                            )
                            DriveTogglePill(
                                icon = Icons.Rounded.Public,
                                label = "Rıhtıma İn (3D Gez)",
                                active = true,
                                activeColor = Terracotta,
                                testTag = "ferry_disembark_remote_button",
                                onClick = onDisembarkFerry
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DriveTogglePill(
                    icon = Icons.Rounded.Deck,
                    label = FerrySeatArea.OPEN_DECK.label,
                    active = session.ferrySeatArea == FerrySeatArea.OPEN_DECK,
                    activeColor = MarmaraTeal,
                    testTag = "ferry_seat_open_deck_button",
                    onClick = { onSelectSeatArea(FerrySeatArea.OPEN_DECK) }
                )
                DriveTogglePill(
                    icon = Icons.Rounded.Chair,
                    label = FerrySeatArea.SALOON.label,
                    active = session.ferrySeatArea == FerrySeatArea.SALOON,
                    activeColor = MarmaraTeal,
                    testTag = "ferry_seat_saloon_button",
                    onClick = { onSelectSeatArea(FerrySeatArea.SALOON) }
                )
                DriveTogglePill(
                    icon = Icons.Rounded.LocalCafe,
                    label = if (session.teaSimitEnjoyed) "Çay İçildi" else "Çay & Simit (+İlham)",
                    active = !session.teaSimitEnjoyed,
                    activeColor = BrassGold,
                    darkContentWhenActive = true,
                    testTag = "ferry_tea_simit_button",
                    onClick = onEnjoyTeaSimit
                )
                DriveTogglePill(
                    icon = Icons.Rounded.NotificationsActive,
                    label = "Düdük Çal",
                    active = false,
                    testTag = "ferry_horn_button",
                    onClick = onHonkOrWhistle
                )
                if (phase == FerryPhase.BOARDING || phase == FerryPhase.DOCKED_REMOTE) {
                    DriveTogglePill(
                        icon = Icons.Rounded.PlayArrow,
                        label = if (phase == FerryPhase.DOCKED_REMOTE) "Moda'ya Dön" else "Şimdi Kalk",
                        active = true,
                        activeColor = MarmaraTeal,
                        testTag = "ferry_depart_button",
                        onClick = onStartNow
                    )
                }
                DriveTogglePill(
                    icon = Icons.Rounded.ExitToApp,
                    label = if (phase == FerryPhase.DOCKED_REMOTE) "Rıhtıma İn" else "İskelede İn",
                    active = true,
                    activeColor = Terracotta,
                    testTag = "ferry_exit_button",
                    onClick = onExit
                )
            }
        }
    }
}

@Composable
private fun TrainJourneyHud(
    session: ActiveVehicleSession,
    onHonkOrWhistle: () -> Unit,
    onSelectCarArea: (TrainCarArea) -> Unit,
    onStartNow: () -> Unit,
    onEnjoyDiningCar: () -> Unit,
    onWriteOnTrain: () -> Unit,
    onExploreForeignLandmark: () -> Unit,
    onOpenForeignPublisher: () -> Unit,
    onWriteAtForeignCafe: () -> Unit,
    onDisembarkForeign: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val route = session.trainRoute ?: InternationalTrainRoute.SOFIA_BUCHAREST
    val phase = session.trainPhase ?: TrainPhase.AT_TERMINAL
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = InkNavyDeep.copy(alpha = 0.94f),
            border = BorderStroke(1.3.dp, BrassGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Train, contentDescription = null, tint = BrassGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "İstanbul ⇄ ${route.cityTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ParchmentLight,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${phase.label} · ${session.statusText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${session.speedDisplay} km/s",
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (session.borderStamped) "Pasaport: Damgalı ✓" else "Hat: ${route.countryCodes}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (session.borderStamped) Color(0xFF7FD18B) else BrassGold
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { session.trainProgress.coerceIn(0f, 1f) },
                    color = BrassGold,
                    trackColor = InkNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (phase == TrainPhase.DOCKED_FOREIGN) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = InkNavyDeep.copy(alpha = 0.95f),
                    border = BorderStroke(1.3.dp, BrassGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${route.destinationStation} (${route.countryLabel})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ParchmentLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${route.landmarkName} · ${route.publisherHouseName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassGold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DriveTogglePill(
                                icon = Icons.Rounded.Explore,
                                label = "Gez: ${route.landmarkName}",
                                active = true,
                                activeColor = BrassGold,
                                darkContentWhenActive = true,
                                testTag = "train_explore_landmark_button",
                                onClick = onExploreForeignLandmark
                            )
                            DriveTogglePill(
                                icon = Icons.Rounded.Translate,
                                label = "Çeviri & Yayınevi",
                                active = true,
                                activeColor = ModaSage,
                                darkContentWhenActive = true,
                                testTag = "train_foreign_publisher_button",
                                onClick = onOpenForeignPublisher
                            )
                            DriveTogglePill(
                                icon = Icons.Rounded.Edit,
                                label = "Kafede Yaz",
                                active = true,
                                activeColor = MarmaraTeal,
                                testTag = "train_write_foreign_cafe_button",
                                onClick = onWriteAtForeignCafe
                            )
                            DriveTogglePill(
                                icon = Icons.Rounded.Public,
                                label = "Perondan İn (3D Gez)",
                                active = true,
                                activeColor = Terracotta,
                                testTag = "train_disembark_foreign_button",
                                onClick = onDisembarkForeign
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DriveTogglePill(
                    icon = Icons.Rounded.KingBed,
                    label = TrainCarArea.COMPARTMENT.label,
                    active = session.trainCarArea == TrainCarArea.COMPARTMENT,
                    activeColor = MarmaraTeal,
                    testTag = "train_area_compartment_button",
                    onClick = { onSelectCarArea(TrainCarArea.COMPARTMENT) }
                )
                DriveTogglePill(
                    icon = Icons.Rounded.Restaurant,
                    label = TrainCarArea.DINING_CAR.label,
                    active = session.trainCarArea == TrainCarArea.DINING_CAR,
                    activeColor = MarmaraTeal,
                    testTag = "train_area_dining_button",
                    onClick = { onSelectCarArea(TrainCarArea.DINING_CAR) }
                )
                DriveTogglePill(
                    icon = Icons.Rounded.Panorama,
                    label = TrainCarArea.PANORAMA_LOUNGE.label,
                    active = session.trainCarArea == TrainCarArea.PANORAMA_LOUNGE,
                    activeColor = MarmaraTeal,
                    testTag = "train_area_panorama_button",
                    onClick = { onSelectCarArea(TrainCarArea.PANORAMA_LOUNGE) }
                )
                DriveTogglePill(
                    icon = Icons.Rounded.LocalCafe,
                    label = if (session.diningCarEnjoyed) "Servis Yapıldı" else "Restoran İkramı (+Açlık)",
                    active = !session.diningCarEnjoyed,
                    activeColor = BrassGold,
                    darkContentWhenActive = true,
                    testTag = "train_dining_service_button",
                    onClick = onEnjoyDiningCar
                )
                DriveTogglePill(
                    icon = Icons.Rounded.AutoStories,
                    label = "Kompartımanda Yaz",
                    active = true,
                    activeColor = ModaSage,
                    darkContentWhenActive = true,
                    testTag = "train_write_aboard_button",
                    onClick = onWriteOnTrain
                )
                DriveTogglePill(
                    icon = Icons.Rounded.NotificationsActive,
                    label = "Düdük Çal",
                    active = false,
                    testTag = "train_whistle_button",
                    onClick = onHonkOrWhistle
                )
                if (phase == TrainPhase.AT_TERMINAL || phase == TrainPhase.DOCKED_FOREIGN) {
                    DriveTogglePill(
                        icon = Icons.Rounded.PlayArrow,
                        label = if (phase == TrainPhase.DOCKED_FOREIGN) "İstanbul'a Dön" else "Şimdi Kalk",
                        active = true,
                        activeColor = MarmaraTeal,
                        testTag = "train_depart_button",
                        onClick = onStartNow
                    )
                }
                DriveTogglePill(
                    icon = Icons.Rounded.ExitToApp,
                    label = if (phase == TrainPhase.DOCKED_FOREIGN) "Perona İn" else "Garda İn",
                    active = true,
                    activeColor = Terracotta,
                    testTag = "train_exit_button",
                    onClick = onExit
                )
            }
        }
    }
}

@Composable
private fun DriveTogglePill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color = MarmaraTeal,
    darkContentWhenActive: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val contentColor = if (active && darkContentWhenActive) InkNavyDeep else ParchmentLight
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (active) activeColor else InkNavyDeep.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, if (active) BrassGold else ParchmentBorder.copy(alpha = 0.4f)),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = if (active && darkContentWhenActive) InkNavyDeep else BrassGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = contentColor, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HoldControlButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    baseColor: Color,
    activeColor: Color,
    sizeDp: Int,
    testTag: String,
    onPressChanged: (Boolean) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (active) activeColor else baseColor,
        border = BorderStroke(1.5.dp, BrassGold.copy(alpha = 0.85f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .size(sizeDp.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChanged(true)
                    waitForUpOrCancellation()
                    onPressChanged(false)
                }
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) InkNavyDeep else ParchmentLight,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) InkNavyDeep else ParchmentLight,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ActiveVehicleHudHost(
    viewModel: com.example.ui.GameViewModel,
    session: ActiveVehicleSession,
    timeMood: TimeMood,
    weatherKind: WeatherKind,
    modifier: Modifier = Modifier
) {
    ActiveVehicleHud(
        session = session,
        onDriveInput = viewModel::setDriveControls,
        onToggleHeadlights = viewModel::toggleHeadlights,
        onToggleLaneAssist = viewModel::toggleLaneAssist,
        onHonkOrWhistle = viewModel::honkOrWhistle,
        onAutoDriveTo = viewModel::autoDriveToVenue,
        onSelectFerryRoute = viewModel::selectFerryRoute,
        onSelectFerrySeatArea = viewModel::selectFerrySeatArea,
        onStartFerryNow = viewModel::startFerryVoyageNow,
        onEnjoyTeaSimit = viewModel::enjoyFerryTeaAndSimit,
        onExploreRemoteLandmark = { viewModel.exploreRemoteFerryLandmark() },
        onOpenRemotePublisher = { viewModel.openRemoteFerryPublisher() },
        onWriteAtRemoteCafe = { viewModel.writeAtRemoteFerryCafe() },
        onDisembarkFerry = viewModel::disembarkOntoFerryDistrict,
        onSelectTrainCarArea = viewModel::selectTrainCarArea,
        onStartTrainNow = viewModel::startTrainVoyageNow,
        onEnjoyTrainDiningCar = viewModel::enjoyTrainDiningCar,
        onWriteOnTrain = viewModel::writeOnExpressTrain,
        onExploreForeignLandmark = { viewModel.exploreForeignCityLandmark() },
        onOpenForeignPublisher = viewModel::openForeignPublisherPanel,
        onWriteAtForeignCafe = { viewModel.writeAtForeignCityCafe() },
        onDisembarkForeign = viewModel::disembarkOntoForeignPlatform,
        timeMood = timeMood,
        weatherKind = weatherKind,
        onRequestMinibusStop = viewModel::requestMinibusStop,
        onPassMinibusFare = viewModel::passMinibusFare,
        onChatOnRide = viewModel::chatDuringRide,
        onWindowViewOnRide = viewModel::enjoyRideWindowView,
        onTakeNoteOnRide = viewModel::takeRideNote,
        onToggleWipers = viewModel::toggleWipers,
        onToggleCabinWindow = viewModel::toggleCabinWindow,
        onSkipToDestination = viewModel::skipToDestination,
        onRefuelCar = viewModel::refuelCar,
        onExitVehicle = viewModel::exitVehicle,
        modifier = modifier
    )
}

