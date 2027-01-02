package com.example.ui.hud

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveVehicleSession
import com.example.data.model.TimeMood
import com.example.data.model.TrafficDensity
import com.example.data.model.TransitStop
import com.example.data.model.VehicleKind
import com.example.data.model.WeatherKind
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TransitRideHud(
    session: ActiveVehicleSession,
    timeMood: TimeMood,
    weatherKind: WeatherKind,
    onRequestStop: () -> Unit,
    onPassFare: () -> Unit,
    onChat: () -> Unit,
    onWindowView: () -> Unit,
    onTakeNote: () -> Unit,
    onToggleWipers: () -> Unit,
    onToggleCabinWindow: () -> Unit,
    onHonk: () -> Unit,
    onSkipToDestination: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMinibus = session.kind == VehicleKind.MINIBUS
    val trafficColor = when (session.trafficDensity) {
        TrafficDensity.CALM -> ModaSage
        TrafficDensity.MODERATE -> BrassGold
        TrafficDensity.RUSH_HOUR -> Terracotta
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Route & Meter Card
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
                        Icon(
                            imageVector = if (isMinibus) Icons.Rounded.DirectionsBus else Icons.Rounded.LocalTaxi,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = session.vehicleTitle.ifBlank { if (isMinibus) "Sarı Dolmuş" else "İstanbul Sarı Taksi" },
                                style = MaterialTheme.typography.titleSmall,
                                color = ParchmentLight,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = session.statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isMinibus) "${session.taxiMeterFare} ₺" else "${session.taxiMeterFare} ₺",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrassGold,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = trafficColor.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "${session.trafficDensity.label} · ${session.speedDisplay} km/s",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { session.routeProgress.coerceIn(0f, 1f) },
                    color = BrassGold,
                    trackColor = InkNavy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )

                if (isMinibus) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransitStop.MINIBUS_LOOP.forEachIndexed { idx, stop ->
                            val isCurrent = idx == session.currentStopIndex
                            val isNext = idx == session.nextStopIndex
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when {
                                    isNext && session.stopRequested -> Terracotta
                                    isNext -> MarmaraTeal
                                    isCurrent -> BrassGold.copy(alpha = 0.25f)
                                    else -> InkNavy
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isNext || isCurrent) BrassGold else ParchmentBorder.copy(alpha = 0.25f)
                                )
                            ) {
                                Text(
                                    text = stop.label.substringBefore(" Durağı"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentLight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated Live Cabin Window View (optional toggle)
        AnimatedVisibility(
            visible = session.showCabinWindow,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            CabinWindowViewCard(
                isMinibus = isMinibus,
                speedKmh = session.speedDisplay,
                timeMood = timeMood,
                raining = weatherKind == WeatherKind.RAIN || session.wipersOn,
                wipersOn = session.wipersOn,
                meterLabel = if (isMinibus) "DOLMUŞ · KADIKÖY–MODA" else "TAKSİMETRE · ${session.taxiMeterFare} ₺"
            )
        }

        // Bottom Interactive Action Bar
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isMinibus) {
                    TransitPill(
                        icon = Icons.Rounded.NotificationsActive,
                        label = if (session.stopRequested) "Durak İstendi ✓" else "İnecek Var!",
                        active = true,
                        activeColor = if (session.stopRequested) ModaSage else Terracotta,
                        testTag = "minibus_stop_request_button",
                        onClick = onRequestStop
                    )
                    TransitPill(
                        icon = Icons.Rounded.Payments,
                        label = if (session.farePaid) "Ücret Ödendi" else "Ücreti Uzat",
                        active = !session.farePaid,
                        activeColor = BrassGold,
                        darkContent = true,
                        testTag = "minibus_pass_fare_button",
                        onClick = onPassFare
                    )
                }
                TransitPill(
                    icon = Icons.Rounded.ChatBubble,
                    label = if (session.chattedOnRide) "Sohbet Edildi" else if (isMinibus) "Yolcuyla Sohbet" else "Şoförle Sohbet",
                    active = !session.chattedOnRide,
                    activeColor = MarmaraTeal,
                    testTag = "ride_chat_button",
                    onClick = onChat
                )
                TransitPill(
                    icon = Icons.Rounded.Visibility,
                    label = if (session.inspiredOnRide) "İlham Alındı" else "Camdan İzle",
                    active = !session.inspiredOnRide,
                    activeColor = BrassGold,
                    darkContent = true,
                    testTag = "ride_window_inspire_button",
                    onClick = onWindowView
                )
                TransitPill(
                    icon = Icons.Rounded.AutoStories,
                    label = if (session.wroteNoteOnRide) "Not Alındı" else "Not Al",
                    active = !session.wroteNoteOnRide,
                    activeColor = ModaSage,
                    darkContent = true,
                    testTag = "ride_take_note_button",
                    onClick = onTakeNote
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransitPill(
                    icon = Icons.Rounded.Window,
                    label = if (session.showCabinWindow) "Dış Kamera" else "Pencere Görünümü",
                    active = session.showCabinWindow,
                    activeColor = MarmaraTeal,
                    testTag = "ride_toggle_window_button",
                    onClick = onToggleCabinWindow
                )
                TransitPill(
                    icon = Icons.Rounded.WaterDrop,
                    label = if (session.wipersOn) "Silecek Açık" else "Silecek",
                    active = session.wipersOn,
                    activeColor = MarmaraTeal,
                    testTag = "ride_wipers_button",
                    onClick = onToggleWipers
                )
                TransitPill(
                    icon = Icons.Rounded.NotificationsActive,
                    label = "Korna",
                    active = false,
                    testTag = "ride_horn_button",
                    onClick = onHonk
                )
                TransitPill(
                    icon = Icons.Rounded.FastForward,
                    label = "Varışa Atla",
                    active = true,
                    activeColor = BrassGold,
                    darkContent = true,
                    testTag = "ride_skip_button",
                    onClick = onSkipToDestination
                )
                TransitPill(
                    icon = Icons.Rounded.ExitToApp,
                    label = "Şimdi İn",
                    active = true,
                    activeColor = Terracotta,
                    testTag = "ride_exit_button",
                    onClick = onExit
                )
            }
        }
    }
}

@Composable
private fun CabinWindowViewCard(
    isMinibus: Boolean,
    speedKmh: Int,
    timeMood: TimeMood,
    raining: Boolean,
    wipersOn: Boolean,
    meterLabel: String
) {
    var scrollPhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(speedKmh, raining, wipersOn) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs != 0L) {
                    val dt = ((ns - lastNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val factor = (speedKmh / 42f).coerceIn(0.25f, 2.2f)
                    scrollPhase += dt * factor
                }
                lastNs = ns
            }
        }
    }

    val skyColors = when (timeMood) {
        TimeMood.NIGHT -> listOf(Color(0xFF0A1424), Color(0xFF1A2A42))
        TimeMood.GOLDEN -> listOf(Color(0xFF42304C), Color(0xFFD68952))
        TimeMood.MORNING -> listOf(Color(0xFF5D92B6), Color(0xFFDDECF4))
    }
    val buildingColor = when (timeMood) {
        TimeMood.NIGHT -> Color(0xFF151E2E)
        TimeMood.GOLDEN -> Color(0xFF3E2D3D)
        else -> Color(0xFF6B7987)
    }
    val windowGlow = if (timeMood == TimeMood.NIGHT || timeMood == TimeMood.GOLDEN) {
        Color(0xFFFFD584)
    } else {
        Color(0xFFE3EEF5).copy(alpha = 0.7f)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = InkNavyDeep.copy(alpha = 0.90f),
        border = BorderStroke(2.dp, BrassGold.copy(alpha = 0.85f)),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .testTag("cabin_window_view")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Sky backdrop
                drawRect(brush = Brush.verticalGradient(skyColors), size = Size(w, h * 0.72f))

                // Distant Istanbul buildings parallax
                val bSpacing = w / 6f
                val bOffset = (scrollPhase * 90f) % bSpacing
                for (i in -1..7) {
                    val bx = i * bSpacing - bOffset
                    val bh = 42f + ((i * 29 + 13) % 42).coerceAtLeast(10)
                    val bw = bSpacing * 0.82f
                    drawRect(
                        color = buildingColor,
                        topLeft = Offset(bx, h * 0.72f - bh),
                        size = Size(bw, bh)
                    )
                    // Building windows
                    var wy = h * 0.72f - bh + 8f
                    while (wy < h * 0.66f) {
                        drawRect(
                            color = windowGlow.copy(alpha = if (((i + wy.toInt()) % 3) == 0) 0.85f else 0.25f),
                            topLeft = Offset(bx + 10f, wy),
                            size = Size(10f, 8f)
                        )
                        drawRect(
                            color = windowGlow.copy(alpha = if (((i + wy.toInt()) % 2) == 0) 0.75f else 0.2f),
                            topLeft = Offset(bx + bw - 22f, wy),
                            size = Size(10f, 8f)
                        )
                        wy += 16f
                    }
                }

                // Wet asphalt / curb strip
                drawRect(
                    color = if (raining) Color(0xFF1F2730) else Color(0xFF343B42),
                    topLeft = Offset(0f, h * 0.72f),
                    size = Size(w, h * 0.28f)
                )

                // Passing streetlamps
                val lSpacing = w / 2.2f
                val lOffset = (scrollPhase * 210f) % lSpacing
                for (i in -1..3) {
                    val lx = i * lSpacing - lOffset
                    drawLine(
                        color = Color(0xFF1D2228),
                        start = Offset(lx, h * 0.72f),
                        end = Offset(lx, h * 0.22f),
                        strokeWidth = 5f
                    )
                    if (timeMood == TimeMood.NIGHT || timeMood == TimeMood.GOLDEN) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFFFE59D).copy(alpha = 0.75f), Color.Transparent),
                                center = Offset(lx, h * 0.22f),
                                radius = 44f
                            ),
                            center = Offset(lx, h * 0.22f),
                            radius = 44f
                        )
                    }
                    drawCircle(color = Color(0xFFFFE8A6), radius = 5f, center = Offset(lx, h * 0.22f))
                }

                // Road lane dashes
                val dSpacing = 90f
                val dOffset = (scrollPhase * 320f) % dSpacing
                var dx = -dOffset
                while (dx < w + dSpacing) {
                    drawRoundRect(
                        color = BrassGold.copy(alpha = 0.75f),
                        topLeft = Offset(dx, h * 0.85f),
                        size = Size(44f, 6f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    dx += dSpacing
                }

                // Passenger silhouettes on minibus seats
                if (isMinibus) {
                    for (px in floatArrayOf(w * 0.20f, w * 0.78f)) {
                        drawCircle(color = Color(0xFF0E141C).copy(alpha = 0.78f), radius = 16f, center = Offset(px, h * 0.62f))
                        drawRoundRect(
                            color = Color(0xFF0E141C).copy(alpha = 0.78f),
                            topLeft = Offset(px - 24f, h * 0.71f),
                            size = Size(48f, h * 0.30f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }
                }

                // Rain streaks
                if (raining) {
                    for (r in 0..24) {
                        val rx = ((r * 57f + scrollPhase * 120f) % w)
                        val ry = ((r * 37f + scrollPhase * 420f) % h)
                        drawLine(
                            color = Color(0xFFCDE9FF).copy(alpha = 0.55f),
                            start = Offset(rx, ry),
                            end = Offset(rx - 10f, ry + 20f),
                            strokeWidth = 2f
                        )
                    }
                }

                // Animated windshield wipers
                if (wipersOn) {
                    val angle = -0.35f + sin(scrollPhase * 5.2f) * 0.9f
                    for (pivotX in floatArrayOf(w * 0.30f, w * 0.72f)) {
                        val pivot = Offset(pivotX, h * 0.98f)
                        val tip = Offset(
                            pivotX + sin(angle) * (h * 0.78f),
                            h * 0.98f - cos(angle) * (h * 0.78f)
                        )
                        drawLine(
                            color = Color(0xFF0D1117),
                            start = pivot,
                            end = tip,
                            strokeWidth = 7f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Cabin window frame bar
                drawLine(
                    color = Color(0xFF0F1722),
                    start = Offset(w * 0.5f, 0f),
                    end = Offset(w * 0.5f, h),
                    strokeWidth = if (isMinibus) 8f else 0f
                )
            }

            // Glowing top meter / destination badge
            Surface(
                shape = CircleShape,
                color = InkNavyDeep.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = meterLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrassGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TransitPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color = MarmaraTeal,
    darkContent: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val contentColor = if (active && darkContent) InkNavyDeep else ParchmentLight
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (active) activeColor else InkNavyDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, if (active) BrassGold else ParchmentBorder.copy(alpha = 0.4f)),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active && darkContent) InkNavyDeep else BrassGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = contentColor, fontWeight = FontWeight.Bold)
        }
    }
}
