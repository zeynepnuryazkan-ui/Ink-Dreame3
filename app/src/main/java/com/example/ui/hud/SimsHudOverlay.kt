package com.example.ui.hud

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalPrintshop
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Villa
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CameraMode
import com.example.data.model.InventoryCategory
import com.example.data.model.InventoryItem
import com.example.data.model.PlayerProfile
import com.example.data.model.SimCareer
import com.example.data.model.SimMood
import com.example.data.model.SimNpcState
import com.example.data.model.SimRole
import com.example.data.model.SimSpeed
import com.example.data.model.homeTierSpecFor
import com.example.ui.HudDrawerTab
import com.example.ui.SimInteraction
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.RoseWedding
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun SimsBottomControlBar(
    profile: PlayerProfile,
    simMood: SimMood,
    simDay: Int,
    simMinuteOfDay: Int,
    simSpeed: SimSpeed,
    cameraMode: CameraMode,
    activeActionLabel: String?,
    activeDrawer: HudDrawerTab,
    onToggleDrawer: (HudDrawerTab) -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleCameraMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val moodColor = parseHexColor(simMood.plumbobHex, ModaSage)
    val hour = (simMinuteOfDay / 60) % 24
    val min = simMinuteOfDay % 60
    val clockStr = "Gün $simDay · %02d:%02d".format(hour, min)

    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, moodColor.copy(alpha = 0.65f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            if (!activeActionLabel.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = moodColor.copy(alpha = 0.22f),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 6.dp)
                ) {
                    Text(
                        text = activeActionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentLight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                    )
                }
            }

            // Top row inside control bar: Sim Portrait + Clock/Speed/Camera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sim Portrait + Mood + Cash
                Surface(
                    onClick = { onToggleDrawer(HudDrawerTab.NEEDS) },
                    shape = RoundedCornerShape(14.dp),
                    color = InkNavy,
                    border = BorderStroke(1.dp, moodColor),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("hud_sim_portrait")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(moodColor)
                        ) {
                            Text(
                                text = profile.penName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkNavyDeep
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${profile.penName} · ${simMood.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ParchmentLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${profile.money} ₺",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Sim Clock & Speed
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(14.dp),
                    color = InkNavy,
                    border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("sim_speed_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = when (simSpeed) {
                                SimSpeed.PAUSED -> Icons.Rounded.Pause
                                SimSpeed.NORMAL -> Icons.Rounded.PlayArrow
                                SimSpeed.FAST, SimSpeed.ULTRA -> Icons.Rounded.FastForward
                            },
                            contentDescription = "Hız",
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(clockStr, fontSize = 10.sp, color = ParchmentLight, fontWeight = FontWeight.SemiBold)
                            Text("Hız: ${simSpeed.label}", fontSize = 9.sp, color = BrassGold)
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Camera Mode Switcher (Isometric / TPS / Closeup)
                Surface(
                    onClick = onCycleCameraMode,
                    shape = RoundedCornerShape(14.dp),
                    color = MarmaraTeal.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MarmaraTeal),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("camera_mode_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Kamera modu", tint = Color(0xFF8CD5DE), modifier = Modifier.size(16.dp))
                        Text(cameraMode.label, fontSize = 10.sp, color = ParchmentLight, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 5 Sims 4 Bottom Panel Tabs: İhtiyaçlar, Kariyer, İlişkiler, Envanter, İnşa & Al
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HudTabButton(Icons.Rounded.Mood, "İhtiyaç", activeDrawer == HudDrawerTab.NEEDS, Modifier.weight(1f), "tab_needs") {
                    onToggleDrawer(HudDrawerTab.NEEDS)
                }
                HudTabButton(Icons.Rounded.Work, "Kariyer", activeDrawer == HudDrawerTab.CAREER, Modifier.weight(1f), "tab_career") {
                    onToggleDrawer(HudDrawerTab.CAREER)
                }
                HudTabButton(Icons.Rounded.People, "İlişki", activeDrawer == HudDrawerTab.RELATIONS, Modifier.weight(1f), "tab_relations") {
                    onToggleDrawer(HudDrawerTab.RELATIONS)
                }
                HudTabButton(Icons.Rounded.Backpack, "Çanta", activeDrawer == HudDrawerTab.INVENTORY, Modifier.weight(1f), "tab_inventory") {
                    onToggleDrawer(HudDrawerTab.INVENTORY)
                }
                HudTabButton(Icons.Rounded.Build, "İnşa", activeDrawer == HudDrawerTab.BUILD, Modifier.weight(1f), "build_mode_pill") {
                    onToggleDrawer(HudDrawerTab.BUILD)
                }
            }
        }
    }
}

@Composable
private fun HudTabButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Terracotta else InkNavy,
        border = BorderStroke(1.dp, if (selected) BrassGold else ParchmentBorder.copy(alpha = 0.25f)),
        modifier = modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) SurfaceWhite else BrassGold, modifier = Modifier.size(18.dp))
            Text(label, fontSize = 10.sp, color = ParchmentLight, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
fun SimsDrawerPanel(
    tab: HudDrawerTab,
    profile: PlayerProfile,
    simMood: SimMood,
    simNpcs: List<SimNpcState>,
    inventory: List<InventoryItem>,
    onClose: () -> Unit,
    onGoHome: () -> Unit,
    onSelectCareer: (SimCareer) -> Unit,
    onGoToWork: () -> Unit,
    onSelectSimForPie: (SimNpcState) -> Unit,
    onChatWithSim: (SimNpcState) -> Unit = {},
    onHaveChild: (SimNpcState) -> Unit,
    onUseInventoryItem: (InventoryItem) -> Unit,
    onOpenWritingDesk: () -> Unit = {},
    onOpenPublishing: () -> Unit = {},
    onOpenCourthouse: () -> Unit = {},
    onOpenPolitics: () -> Unit = {},
    onOpenExpansion: () -> Unit = {},
    onSignPrenup: () -> Unit = {},
    onUpgradeHomeTier: () -> Unit = {},
    satietyShieldTicks: Int = 0,
    energyShieldTicks: Int = 0,
    modifier: Modifier = Modifier
) {
    if (tab == HudDrawerTab.NONE || tab == HudDrawerTab.BUILD) return
    BackHandler { onClose() }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ParchmentLight,
        border = BorderStroke(1.5.dp, BrassGold),
        shadowElevation = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .heightIn(max = 380.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tab.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                }
            }

            when (tab) {
                HudDrawerTab.NEEDS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ruh Hali: ${simMood.label} · ${profile.aspirationEnum().label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Terracotta
                        )
                        DrawerNeedBar("Açlık", profile.hunger, Color(0xFFE07A48))
                        DrawerNeedBar("Enerji", profile.energy, ModaSage)
                        DrawerNeedBar("Hijyen", profile.hygiene, Color(0xFF4F93A8))
                        DrawerNeedBar("Eğlence", profile.funNeed, BrassGold)
                        DrawerNeedBar("Sosyal", profile.socialNeed, RoseWedding)
                        DrawerNeedBar("İlham", profile.inspiration, MarmaraTeal)

                        if (satietyShieldTicks > 0 || energyShieldTicks > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (satietyShieldTicks > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFE07A48).copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, Color(0xFFE07A48).copy(alpha = 0.55f))
                                    ) {
                                        Text(
                                            text = "Tokluk Koruması ($satietyShieldTicks tur)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkNavy,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (energyShieldTicks > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ModaSage.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, ModaSage.copy(alpha = 0.55f))
                                    ) {
                                        Text(
                                            text = "Dinçlik Koruması ($energyShieldTicks tur)",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkNavy,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        val firstMeal = inventory.firstOrNull { it.category == InventoryCategory.MEAL }
                        if (firstMeal != null && (profile.hunger < 85 || profile.energy < 85)) {
                            OutlinedButton(
                                onClick = { onUseInventoryItem(firstMeal) },
                                border = BorderStroke(1.dp, ModaSage),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("needs_quick_eat_button")
                            ) {
                                Text(
                                    text = "Çantadan Atıştır: ${firstMeal.title} (+48 Açlık)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Text(
                            text = "Özellikler: " + profile.traitList().joinToString(" · ") { it.label },
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        val tierSpec = homeTierSpecFor(profile.homeTier)
                        val nextSpec = if (profile.homeTier < 5) homeTierSpecFor(profile.homeTier + 1) else null
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onGoHome(); onClose() },
                                colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Eve Dön")
                            }
                            if (nextSpec != null) {
                                OutlinedButton(
                                    onClick = onUpgradeHomeTier,
                                    border = BorderStroke(1.dp, BrassGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("needs_upgrade_home_button")
                                ) {
                                    Icon(Icons.Rounded.Villa, contentDescription = null, tint = Terracotta, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${nextSpec.title.split(" ").last()} (${nextSpec.upgradeCost}₺)", fontSize = 11.sp, maxLines = 1)
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrassGold.copy(alpha = 0.25f),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${tierSpec.title} ★", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                                    }
                                }
                            }
                        }
                    }
                }

                HudDrawerTab.CAREER -> {
                    val career = profile.careerEnum()
                    val salary = career.baseSalary + (profile.careerLevel - 1) * 260L
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${career.title} (Sv. ${profile.careerLevel}/5)", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                    Text("$salary ₺/gün", style = MaterialTheme.typography.labelLarge, color = ModaSage, fontWeight = FontWeight.Bold)
                                }
                                Text(career.venueName, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                if (profile.isWorking) {
                                    LinearProgressIndicator(
                                        progress = { (profile.workProgress / 100f).coerceIn(0f, 1f) },
                                        color = MarmaraTeal,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Text("Mesai devam ediyor (%${profile.workProgress})", style = MaterialTheme.typography.labelSmall, color = MarmaraTeal)
                                } else {
                                    Button(
                                        onClick = onGoToWork,
                                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("go_to_work_button")
                                    ) {
                                        Text("İşe Git & Maaş Kazan (+$salary ₺)")
                                    }
                                }
                                if (career == SimCareer.JUDGE) {
                                    OutlinedButton(
                                        onClick = { onClose(); onOpenCourthouse() },
                                        border = BorderStroke(1.dp, Color(0xFF8C6B32)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("career_open_courthouse_button")
                                    ) {
                                        Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("İstanbul Adliyesi · Dava Gör & Karar Ver", fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onClose(); onOpenPolitics() },
                                    border = BorderStroke(1.dp, Color(0xFF245C73)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("career_open_politics_button")
                                ) {
                                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF245C73))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Moda Meclisi · Kampanya & Yasalar", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onClose(); onOpenExpansion() },
                                    border = BorderStroke(1.dp, ModaSage),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkNavy),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("career_open_expansion_button")
                                ) {
                                    Text("Ek İşler, Kira & Faturalar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Authoring Studio & Publishing shortcut card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = InkNavy,
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                        Text("Yazarlık Stüdyosu & Matbaa", style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                    }
                                    Text("İlham %${profile.inspiration}", style = MaterialTheme.typography.labelSmall, color = MarmaraTeal, fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    text = "Moda'daki yazı masanda romanını yaz, kelime hedeflerine ulaş veya Cağaloğlu Matbaası'nda kitabını yayınla.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentLight.copy(alpha = 0.85f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onClose()
                                            onOpenWritingDesk()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("drawer_open_editor_button")
                                    ) {
                                        Icon(Icons.Rounded.HistoryEdu, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Yazı Masası", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onClose()
                                            onOpenPublishing()
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrassGold),
                                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("drawer_open_publishing_button")
                                    ) {
                                        Icon(Icons.Rounded.LocalPrintshop, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Yayıncılık", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        Text("Kariyer Değiştir", style = MaterialTheme.typography.labelMedium, color = InkNavy)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SimCareer.entries.forEach { c ->
                                val active = career == c
                                FilterChip(
                                    selected = active,
                                    onClick = { onSelectCareer(c) },
                                    label = { Text("${c.title} (${c.baseSalary}₺)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = InkNavy,
                                        selectedLabelColor = ParchmentLight
                                    )
                                )
                            }
                        }
                    }
                }

                HudDrawerTab.RELATIONS -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (profile.spouseName.isNotBlank()) {
                            item(key = "marriage_prenup_card") {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = InkNavy,
                                    border = BorderStroke(1.2.dp, BrassGold),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Rounded.Balance, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                                Text("Evlilik & Mal Rejimi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ParchmentLight)
                                            }
                                            Text(
                                                text = if (profile.prenupSigned) "Mal Ayrılığı ✓" else "Ortak Rejim",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (profile.prenupSigned) Color(0xFF9DE6B8) else BrassGold
                                            )
                                        }
                                        Text(
                                            text = "Sen: ${profile.money} ₺  •  Eşin (${profile.spouseName}): ${profile.spouseMoney} ₺",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrassGold
                                        )
                                        if (!profile.prenupSigned) {
                                            val feeLabel = if (profile.careerEnum() == SimCareer.JUDGE) "Ücretsiz" else "650 ₺"
                                            Button(
                                                onClick = onSignPrenup,
                                                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("sign_prenup_button")
                                            ) {
                                                Text("Mal Ayrılığı Sözleşmesi İmzala ($feeLabel)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        items(simNpcs, key = { it.id }) { sim ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, if (sim.role == SimRole.SPOUSE) RoseWedding else ParchmentBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${sim.name} · ${sim.statusBadge}", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                        Text("${sim.traitLabel} · ${sim.routine.label}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        Text("Dostluk %${sim.friendship}  •  Aşk %${sim.romance}", style = MaterialTheme.typography.labelSmall, color = RoseWedding)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (sim.role == SimRole.SPOUSE && profile.childName.isBlank()) {
                                            OutlinedButton(
                                                onClick = { onHaveChild(sim) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Icon(Icons.Rounded.ChildCare, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Çocuk", fontSize = 11.sp, maxLines = 1)
                                            }
                                        }
                                        Button(
                                            onClick = { onChatWithSim(sim); onClose() },
                                            colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("relation_chat_button_${sim.npcId}")
                                        ) {
                                            Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(15.dp), tint = ParchmentLight)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Sohbet", fontSize = 11.sp, color = ParchmentLight, maxLines = 1)
                                        }
                                        Button(
                                            onClick = { onSelectSimForPie(sim); onClose() },
                                            colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("relation_interact_button_${sim.npcId}")
                                        ) {
                                            Text("Etkileş", fontSize = 11.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HudDrawerTab.INVENTORY -> {
                    if (inventory.isEmpty()) {
                        Text(
                            text = "Envanterin boş. Evde yemek pişirebilir, resim çizebilir veya mobilyalarını envantere kaldırabilirsin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(inventory, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${item.title} (x${item.quantity})", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                            Text("${item.category.label} · ${item.value} ₺", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                        }
                                        val isOwnedBook = item.refKey.startsWith("book_")
                                        Button(
                                            onClick = { onUseInventoryItem(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isOwnedBook) MarmaraTeal else Terracotta
                                            ),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            val btnText = when {
                                                isOwnedBook -> "Oku (+İlham)"
                                                item.category == InventoryCategory.MEAL -> "Ye (+Açlık)"
                                                item.category == InventoryCategory.FURNITURE -> "Eve Koy"
                                                else -> "Sat (+${item.value}₺)"
                                            }
                                            Text(btnText, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun DrawerNeedBar(label: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkNavy, modifier = Modifier.width(60.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(ParchmentBorder.copy(alpha = 0.65f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value.coerceIn(0, 100) / 100f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (value < 22) Color(0xFFD64545) else color)
            )
        }
        Text("${value}%", style = MaterialTheme.typography.labelSmall, color = InkMuted, modifier = Modifier.width(36.dp))
    }
}
