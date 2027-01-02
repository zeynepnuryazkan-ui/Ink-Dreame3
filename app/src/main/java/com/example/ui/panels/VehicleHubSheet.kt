package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LuxuryVehicleType
import com.example.data.model.ROAD_VEHICLE_SPECS
import com.example.data.model.TimeMood
import com.example.data.model.TrafficDensity
import com.example.data.model.TransitCalculator
import com.example.data.model.TransitStop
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
fun VehicleHubSheet(
    money: Long,
    playerX: Float,
    playerZ: Float,
    timeMood: TimeMood,
    minibusFare: Long,
    ownedVehicles: List<String>,
    activeOwnCarType: LuxuryVehicleType,
    fuelPercent: Int,
    maintenancePercent: Int,
    onBoardMinibus: (TransitStop?) -> Unit,
    onSummonTaxiRide: (TransitStop) -> Unit,
    onDriveTaxiSelf: () -> Unit,
    onDriveOwnCar: (LuxuryVehicleType) -> Unit,
    onBuyVehicle: (LuxuryVehicleType) -> Unit,
    onRefuel: () -> Unit,
    onMaintain: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val traffic = TransitCalculator.trafficForTimeMood(timeMood)
    val trafficColor = when (traffic) {
        TrafficDensity.CALM -> ModaSage
        TrafficDensity.MODERATE -> BrassGold
        TrafficDensity.RUSH_HOUR -> Terracotta
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = InkNavyDeep,
            border = BorderStroke(1.5.dp, BrassGold),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .navigationBarsPadding()
                .padding(vertical = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ulaşım & Garaj",
                            style = MaterialTheme.typography.titleLarge,
                            color = ParchmentLight,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Bakiye: $money ₺",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrassGold,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = trafficColor.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, trafficColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Traffic,
                                        contentDescription = "Trafik durumu",
                                        tint = trafficColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = traffic.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ParchmentLight
                                    )
                                }
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_vehicle_hub_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                    }
                }

                SecondaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = InkNavy,
                    contentColor = BrassGold
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("transit_tab_minibus"),
                        text = { Text("Dolmuş", maxLines = 1) },
                        icon = { Icon(Icons.Rounded.DirectionsBus, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("transit_tab_taxi"),
                        text = { Text("Taksi", maxLines = 1) },
                        icon = { Icon(Icons.Rounded.LocalTaxi, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("transit_tab_garage"),
                        text = { Text("Garajım", maxLines = 1) },
                        icon = { Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(410.dp),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = InkNavy,
                                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Sarı Dolmuş · Kadıköy–Moda Hattı",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ParchmentLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Ücret: $minibusFare ₺ · İstediğin durakta \"İnecek Var!\" diyerek inebilir, camdan izleyip ilham alabilirsin.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ParchmentLight.copy(alpha = 0.85f)
                                        )
                                        Button(
                                            onClick = { onBoardMinibus(null) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("hub_board_minibus_button")
                                        ) {
                                            Icon(Icons.Rounded.DirectionsBus, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Hemen Dolmuşa Bin ($minibusFare ₺)", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            items(TransitStop.MINIBUS_LOOP) { stop ->
                                Surface(
                                    onClick = { onBoardMinibus(stop) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = InkNavy.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("minibus_stop_${stop.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(stop.label, style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                            Text(stop.districtHint, style = MaterialTheme.typography.bodySmall, color = ParchmentLight.copy(alpha = 0.75f))
                                        }
                                        Text("$minibusFare ₺ · İn", style = MaterialTheme.typography.labelMedium, color = BrassGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        1 -> {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = InkNavy,
                                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "İstanbul Sarı Taksi",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ParchmentLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Açılış: ${TransitCalculator.TAXI_OPENING_FARE} ₺ · Taksimetre mesafe ve trafik yoğunluğuna (${traffic.label}) göre yazar.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ParchmentLight.copy(alpha = 0.85f)
                                        )
                                        OutlinedButton(
                                            onClick = onDriveTaxiSelf,
                                            border = BorderStroke(1.dp, BrassGold),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("summon_taxi_button")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Direksiyona Kendin Geç", color = ParchmentLight)
                                        }
                                    }
                                }
                            }
                            items(TransitStop.entries) { stop ->
                                val (low, high) = TransitCalculator.estimateTaxiFareRange(playerX, playerZ, stop, traffic)
                                Surface(
                                    onClick = { onSummonTaxiRide(stop) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = InkNavy.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("taxi_stop_${stop.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(stop.label, style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                            Text(stop.districtHint, style = MaterialTheme.typography.bodySmall, color = ParchmentLight.copy(alpha = 0.75f))
                                        }
                                        Text("~$low–$high ₺", style = MaterialTheme.typography.labelLarge, color = BrassGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        else -> {
                            item {
                                val refuelFee = TransitCalculator.refuelCost(fuelPercent)
                                val maintFee = TransitCalculator.maintenanceCost(maintenancePercent)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = InkNavy,
                                    border = BorderStroke(1.dp, MarmaraTeal)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Aktif Araç Durumu · ${activeOwnCarType.label}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ParchmentLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        // Fuel gauge
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Yakıt", style = MaterialTheme.typography.labelMedium, color = ParchmentLight)
                                                Text("%$fuelPercent", style = MaterialTheme.typography.labelMedium, color = if (fuelPercent <= 20) ErrorCrimson else BrassGold, fontWeight = FontWeight.Bold)
                                            }
                                            LinearProgressIndicator(
                                                progress = { (fuelPercent / 100f).coerceIn(0f, 1f) },
                                                color = if (fuelPercent <= 20) ErrorCrimson else BrassGold,
                                                trackColor = InkNavyDeep,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                            )
                                        }
                                        // Maintenance gauge
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Bakım", style = MaterialTheme.typography.labelMedium, color = ParchmentLight)
                                                Text("%$maintenancePercent", style = MaterialTheme.typography.labelMedium, color = ModaSage, fontWeight = FontWeight.Bold)
                                            }
                                            LinearProgressIndicator(
                                                progress = { (maintenancePercent / 100f).coerceIn(0f, 1f) },
                                                color = ModaSage,
                                                trackColor = InkNavyDeep,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(7.dp)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = onRefuel,
                                                enabled = refuelFee > 0L,
                                                border = BorderStroke(1.dp, BrassGold),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("garage_refuel_button")
                                            ) {
                                                Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (refuelFee == 0L) "Dolu" else "Yakıt ($refuelFee₺)", maxLines = 1, color = ParchmentLight)
                                            }
                                            OutlinedButton(
                                                onClick = onMaintain,
                                                enabled = maintFee > 0L,
                                                border = BorderStroke(1.dp, ModaSage),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("garage_maintain_button")
                                            ) {
                                                Icon(Icons.Rounded.Build, contentDescription = null, tint = ModaSage, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (maintFee == 0L) "İyi" else "Bakım ($maintFee₺)", maxLines = 1, color = ParchmentLight)
                                            }
                                        }
                                    }
                                }
                            }

                            items(LuxuryVehicleType.entries) { vehicle ->
                                val owned = ownedVehicles.contains(vehicle.name)
                                val isDrivable = vehicle in ROAD_VEHICLE_SPECS
                                val spec = ROAD_VEHICLE_SPECS[vehicle]
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = InkNavy.copy(alpha = 0.88f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (owned && vehicle == activeOwnCarType) BrassGold else ParchmentBorder.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(vehicle.label, style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = spec?.let { "${it.subtitle} · ${it.topSpeedKmh} km/s" }
                                                    ?: "${vehicle.category} · +${vehicle.prestigeBonus} Prestij",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ParchmentLight.copy(alpha = 0.78f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        when {
                                            owned && isDrivable -> Button(
                                                onClick = { onDriveOwnCar(vehicle) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal, contentColor = ParchmentLight),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("drive_own_${vehicle.name.lowercase()}")
                                            ) {
                                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Sür", fontWeight = FontWeight.Bold)
                                            }
                                            owned -> Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = ModaSage.copy(alpha = 0.25f)
                                            ) {
                                                Text(
                                                    "Garajda",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFFB5E6C0),
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                            else -> Button(
                                                onClick = { onBuyVehicle(vehicle) },
                                                enabled = money >= vehicle.price,
                                                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("buy_vehicle_${vehicle.name.lowercase()}")
                                            ) {
                                                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${vehicle.price} ₺", fontWeight = FontWeight.Bold)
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
}

@Composable
fun VehicleHubHost(
    viewModel: com.example.ui.GameViewModel,
    money: Long,
    playerX: Float,
    playerZ: Float,
    timeMood: TimeMood
) {
    val showVehicleHub by viewModel.showVehicleHub.collectAsStateWithLifecycle()
    if (!showVehicleHub) return
    val activeOwnCarType by viewModel.activeOwnCarType.collectAsStateWithLifecycle()
    val carFuelPercent by viewModel.carFuelPercent.collectAsStateWithLifecycle()
    val carMaintenancePercent by viewModel.carMaintenancePercent.collectAsStateWithLifecycle()
    val ownedVehicles by viewModel.ownedVehicles.collectAsStateWithLifecycle()

    VehicleHubSheet(
        money = money,
        playerX = playerX,
        playerZ = playerZ,
        timeMood = timeMood,
        minibusFare = TransitCalculator.MINIBUS_BASE_FARE,
        ownedVehicles = ownedVehicles,
        activeOwnCarType = activeOwnCarType,
        fuelPercent = carFuelPercent,
        maintenancePercent = carMaintenancePercent,
        onBoardMinibus = viewModel::boardMinibus,
        onSummonTaxiRide = viewModel::summonTaxiToStop,
        onDriveTaxiSelf = viewModel::summonAndBoardTaxi,
        onDriveOwnCar = viewModel::summonAndDriveOwnCar,
        onBuyVehicle = viewModel::buyVehicle,
        onRefuel = viewModel::refuelCar,
        onMaintain = viewModel::maintainCar,
        onDismiss = viewModel::closeVehicleHub
    )
}

