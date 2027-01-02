package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HomeBreakdownKind
import com.example.data.model.HomeLifeState
import com.example.data.model.HomeWorkLifeCalculator
import com.example.data.model.HouseholdChore
import com.example.data.model.PlayerProfile
import com.example.data.model.ROAD_VEHICLE_SPECS
import com.example.data.model.WorkLifeState
import com.example.ui.GameViewModel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta

private val SageGreen = Color(0xFF4F6F61)
private val TealAccent = Color(0xFF2F6E7E)

@Composable
fun HomeWorkHubHost(
    viewModel: GameViewModel,
    profile: PlayerProfile,
    simDay: Int,
    simMinuteOfDay: Int
) {
    val showHub by viewModel.showHomeWorkHub.collectAsStateWithLifecycle()
    if (!showHub) return

    val initialTab by viewModel.homeWorkHubInitialTab.collectAsStateWithLifecycle()
    val home by viewModel.homeLifeState.collectAsStateWithLifecycle()
    val work by viewModel.workLifeState.collectAsStateWithLifecycle()
    val ownedVehicles by viewModel.ownedVehicles.collectAsStateWithLifecycle()
    val carFuelPercent by viewModel.carFuelPercent.collectAsStateWithLifecycle()
    val hasOwnCar = ownedVehicles.any { name -> ROAD_VEHICLE_SPECS.keys.any { it.name == name } }
    val hasChild = profile.childName.isNotBlank()

    HomeWorkHubDialog(
        initialTab = initialTab,
        profile = profile,
        home = home,
        work = work,
        simDay = simDay,
        simMinuteOfDay = simMinuteOfDay,
        hasOwnCar = hasOwnCar,
        carFuelPercent = carFuelPercent,
        hasChild = hasChild,
        onClose = viewModel::closeHomeWorkHub,
        onPerformChore = viewModel::performHomeChore,
        onFixBreakdownSelf = viewModel::fixHomeBreakdownSelf,
        onHirePlumber = viewModel::hirePlumberForBreakdown,
        onToggleAlarm = viewModel::toggleMorningAlarm,
        onCycleAlarmHour = viewModel::cycleAlarmHour,
        onMorningPrep = viewModel::completeMorningPrep,
        onInviteGuest = viewModel::inviteGuestForDinner,
        onTendBaby = viewModel::tendBabyRoutine,
        onToggleAutoPay = viewModel::toggleAutoPayBills,
        onBuyIngredient = viewModel::buyPantryIngredient,
        onBuyBundle = viewModel::buyFullPantryBundle,
        onCookRecipe = viewModel::cookHomeKitchenRecipe,
        onCommute = viewModel::commuteToWork,
        onCompleteDailyTask = viewModel::completeDailyCareerTask,
        onWorkRemote = viewModel::workRemoteFromHome,
        onOvertime = viewModel::doOvertimeShift,
        onTakeLeave = viewModel::takePaidLeaveDay,
        onRequestRaise = viewModel::requestSalaryRaise,
        onSocializeCoworker = viewModel::socializeWithCoworker
    )
}

@Composable
fun HomeWorkHubDialog(
    initialTab: Int,
    profile: PlayerProfile,
    home: HomeLifeState,
    work: WorkLifeState,
    simDay: Int,
    simMinuteOfDay: Int,
    hasOwnCar: Boolean,
    carFuelPercent: Int,
    hasChild: Boolean,
    onClose: () -> Unit,
    onPerformChore: (HouseholdChore) -> Unit,
    onFixBreakdownSelf: () -> Unit,
    onHirePlumber: () -> Unit,
    onToggleAlarm: () -> Unit,
    onCycleAlarmHour: () -> Unit,
    onMorningPrep: () -> Unit,
    onInviteGuest: () -> Unit,
    onTendBaby: () -> Unit,
    onToggleAutoPay: () -> Unit,
    onBuyIngredient: (com.example.data.model.PantryIngredient) -> Unit,
    onBuyBundle: () -> Unit,
    onCookRecipe: (com.example.data.model.KitchenCookRecipe) -> Unit,
    onCommute: (com.example.data.model.CommuteMethod) -> Unit,
    onCompleteDailyTask: () -> Unit,
    onWorkRemote: () -> Unit,
    onOvertime: () -> Unit,
    onTakeLeave: () -> Unit,
    onRequestRaise: () -> Unit,
    onSocializeCoworker: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val comfort = HomeWorkLifeCalculator.comfortScore(home)

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 690.dp),
            shape = RoundedCornerShape(24.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            tonalElevation = 8.dp
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(InkNavyDeep, InkNavy, Color(0xFF284357)))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ev & İş Yaşam Merkezi",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ParchmentLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Gün $simDay · Bakiye: ${profile.money} ₺ · Enerji: %${profile.energy}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrassGold
                                )
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("close_home_work_hub_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Ev ve İş panelini kapat",
                                    tint = ParchmentLight
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CompactStatusPill("Konfor", "%$comfort", if (comfort >= 65) SageGreen else Terracotta, Modifier.weight(1f))
                            CompactStatusPill("Stres", "%${home.stress}", if (home.stress <= 45) TealAccent else Terracotta, Modifier.weight(1f))
                            CompactStatusPill("Performans", "%${work.performanceScore}", BrassGold, Modifier.weight(1f))
                            CompactStatusPill("Maaş", "${work.daysUntilPayday} gün", Color(0xFF6B8E7A), Modifier.weight(1f))
                        }
                    }
                }

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEDE4D2))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HubTabButton(
                        label = "Evim",
                        icon = Icons.Rounded.Home,
                        selected = selectedTab == 0,
                        testTag = "hw_tab_home",
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    HubTabButton(
                        label = "Mutfak",
                        icon = Icons.Rounded.Kitchen,
                        selected = selectedTab == 1,
                        testTag = "hw_tab_kitchen",
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    HubTabButton(
                        label = "İş & Kariyer",
                        icon = Icons.Rounded.Work,
                        selected = selectedTab == 2,
                        testTag = "hw_tab_career",
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> HomeLifeTab(
                            home = home,
                            money = profile.money,
                            hasChild = hasChild,
                            onPerformChore = onPerformChore,
                            onFixBreakdownSelf = onFixBreakdownSelf,
                            onHirePlumber = onHirePlumber,
                            onToggleAlarm = onToggleAlarm,
                            onCycleAlarmHour = onCycleAlarmHour,
                            onMorningPrep = onMorningPrep,
                            onInviteGuest = onInviteGuest,
                            onTendBaby = onTendBaby,
                            onToggleAutoPay = onToggleAutoPay
                        )
                        1 -> KitchenPantryTab(
                            home = home,
                            money = profile.money,
                            onBuyIngredient = onBuyIngredient,
                            onBuyBundle = onBuyBundle,
                            onCookRecipe = onCookRecipe
                        )
                        else -> CareerWorkTab(
                            profile = profile,
                            work = work,
                            home = home,
                            simDay = simDay,
                            simMinuteOfDay = simMinuteOfDay,
                            hasOwnCar = hasOwnCar,
                            carFuelPercent = carFuelPercent,
                            onCommute = onCommute,
                            onCompleteDailyTask = onCompleteDailyTask,
                            onWorkRemote = onWorkRemote,
                            onOvertime = onOvertime,
                            onTakeLeave = onTakeLeave,
                            onRequestRaise = onRequestRaise,
                            onSocializeCoworker = onSocializeCoworker
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatusPill(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, color = ParchmentLight, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight.copy(alpha = 0.78f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HubTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) InkNavy else Color.White.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, if (selected) BrassGold else ParchmentBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) BrassGold else InkNavy,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) ParchmentLight else InkNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeLifeTab(
    home: HomeLifeState,
    money: Long,
    hasChild: Boolean,
    onPerformChore: (HouseholdChore) -> Unit,
    onFixBreakdownSelf: () -> Unit,
    onHirePlumber: () -> Unit,
    onToggleAlarm: () -> Unit,
    onCycleAlarmHour: () -> Unit,
    onMorningPrep: () -> Unit,
    onInviteGuest: () -> Unit,
    onTendBaby: () -> Unit,
    onToggleAutoPay: () -> Unit
) {
    // Breakdown alert banner
    if (home.activeBreakdown != HomeBreakdownKind.NONE) {
        val bd = home.activeBreakdown
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Terracotta.copy(alpha = 0.14f),
            border = BorderStroke(1.2.dp, Terracotta)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Warning, contentDescription = "Arıza uyarısı", tint = Terracotta)
                    Text(bd.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                }
                Text(bd.description, style = MaterialTheme.typography.bodySmall, color = InkNavy.copy(alpha = 0.85f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onFixBreakdownSelf,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hw_fix_self_button")
                    ) {
                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tamir (-${bd.selfFixEnergyCost}E)", maxLines = 1)
                    }
                    Button(
                        onClick = onHirePlumber,
                        enabled = money >= bd.plumberCost,
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hw_hire_plumber_button")
                    ) {
                        Text("Usta (${bd.plumberCost} ₺)", maxLines = 1)
                    }
                }
            }
        }
    }

    // Home condition meters
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Ev Düzeni & Ferahlık", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
            MeterRow("Genel Temizlik", home.cleanliness, SageGreen)
            MeterRow("Bulaşık Düzeni", home.dishesClean, TealAccent)
            MeterRow("Çamaşır & Dolap", home.laundryClean, Color(0xFF5D76A9))
            MeterRow("Stres Düzeyi", home.stress, if (home.stress > 55) Terracotta else BrassGold)
        }
    }

    // Chores grid
    Text("Günlük Ev İşleri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HouseholdChore.entries.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { chore ->
                    Surface(
                        onClick = { onPerformChore(chore) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 68.dp)
                            .testTag("hw_chore_${chore.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, ParchmentBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = SageGreen, modifier = Modifier.size(16.dp))
                                Text(chore.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text("${chore.subtitle} · -${chore.energyCost} Enerji", style = MaterialTheme.typography.labelSmall, color = InkNavy.copy(alpha = 0.7f), maxLines = 2)
                        }
                    }
                }
            }
        }
    }

    // Morning Routine & Alarm
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Alarm, contentDescription = "Sabah alarmı", tint = BrassGold)
                    Column {
                        Text("Sabah Alarmı: ${home.alarmHour}:00", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkNavy)
                        Text(if (home.alarmEnabled) "Aktif · İşe hazırlık hatırlatıcısı" else "Kapalı", style = MaterialTheme.typography.labelSmall, color = InkNavy.copy(alpha = 0.7f))
                    }
                }
                Switch(
                    checked = home.alarmEnabled,
                    onCheckedChange = { onToggleAlarm() },
                    colors = SwitchDefaults.colors(checkedTrackColor = SageGreen),
                    modifier = Modifier.testTag("hw_alarm_switch")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onCycleAlarmHour,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hw_alarm_hour_button")
                ) {
                    Text("Saati Değiştir", maxLines = 1)
                }
                Button(
                    onClick = onMorningPrep,
                    enabled = !home.morningPrepDone,
                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hw_morning_prep_button")
                ) {
                    Text(if (home.morningPrepDone) "Hazırlık Tamam" else "Sabah Hazırlığı", maxLines = 1)
                }
            }
        }
    }

    // Guest dinner, baby routine & auto-pay bills
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, ParchmentBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Aile, Misafir & Faturalar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onInviteGuest,
                    enabled = !home.guestInvitedToday,
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hw_invite_guest_button")
                ) {
                    Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (home.guestInvitedToday) "Misafir Geldi" else "Misafir (${HomeWorkLifeCalculator.GUEST_DINNER_COST} ₺)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (hasChild) {
                    OutlinedButton(
                        onClick = onTendBaby,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hw_baby_routine_button")
                    ) {
                        Icon(Icons.Rounded.ChildCare, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bebek Rutini", maxLines = 1)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = TealAccent)
                    Column {
                        Text("Otomatik Fatura Ödeme", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkNavy)
                        Text("Gün değişiminde ödenmemiş faturalar otomatik kesilir", style = MaterialTheme.typography.labelSmall, color = InkNavy.copy(alpha = 0.7f))
                    }
                }
                Switch(
                    checked = home.autoPayBills,
                    onCheckedChange = { onToggleAutoPay() },
                    colors = SwitchDefaults.colors(checkedTrackColor = TealAccent),
                    modifier = Modifier.testTag("hw_autopay_switch")
                )
            }
        }
    }
}

@Composable
internal fun MeterRow(label: String, value: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = InkNavy, fontWeight = FontWeight.Medium)
            Text("%$value", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            color = color,
            trackColor = ParchmentBorder.copy(alpha = 0.35f)
        )
    }
}
