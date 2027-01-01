package com.example.ui.panels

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Desk
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wash
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.FurnitureCategory
import com.example.data.model.FurnitureKind
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallStyle
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerProfile
import com.example.data.model.RoomPreset
import com.example.data.model.homeTierSpecFor
import com.example.ui.BuildTool
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun BuildBuyDock(
    profile: PlayerProfile,
    placedFurniture: List<PlacedFurniture>,
    buildTool: BuildTool,
    selectedKind: FurnitureKind,
    selectedRoomPreset: RoomPreset,
    buildRotation: Int,
    selectedItem: PlacedFurniture?,
    isMovingSelected: Boolean,
    onSelectTool: (BuildTool) -> Unit,
    onSelectKind: (FurnitureKind) -> Unit,
    onSelectRoomPreset: (RoomPreset) -> Unit,
    onRotateBuild: () -> Unit,
    onStartMoveSelected: (PlacedFurniture) -> Unit,
    onRotateSelectedItem: (PlacedFurniture) -> Unit,
    onStoreSelectedItem: (PlacedFurniture) -> Unit,
    onSellSelectedItem: (PlacedFurniture) -> Unit,
    onClearSelectedItem: () -> Unit,
    onApplyFloor: (HomeFloorStyle) -> Unit,
    onApplyWall: (HomeWallStyle) -> Unit,
    onUpgradeHomeTier: () -> Unit = {},
    onApplyModernStarterHome: () -> Unit = {},
    onExitBuildMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExitBuildMode() }
    var tab by remember { mutableIntStateOf(0) } // 0=Mobilya, 1=Duvar & Oda, 2=Zemin & Boya
    var furnCategory by remember { mutableStateOf<FurnitureCategory?>(null) }
    val comfortScore = remember(placedFurniture) { placedFurniture.sumOf { it.kind.comfortScore } }
    val filteredFurniture = remember(furnCategory) {
        if (furnCategory == null) FurnitureKind.entries
        else FurnitureKind.entries.filter { it.category == furnCategory }
    }

    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = InkNavyDeep.copy(alpha = 0.95f),
        border = BorderStroke(1.5.dp, BrassGold.copy(alpha = 0.55f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "İNŞA & SATIN AL MODU",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrassGold,
                        letterSpacing = 0.7.sp
                    )
                    Text(
                        text = "${profile.money} ₺ · Konfor +$comfortScore · ${placedFurniture.size} eşya",
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentLight.copy(alpha = 0.82f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onRotateBuild,
                        shape = RoundedCornerShape(12.dp),
                        color = InkNavy,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("build_rotate_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = "90° Döndür", tint = BrassGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${(buildRotation % 4) * 90}°", style = MaterialTheme.typography.labelMedium, color = ParchmentLight)
                        }
                    }

                    Button(
                        onClick = onExitBuildMode,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("exit_build_mode_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Canlı Mod", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Selected Placed Item Controls (Move / Rotate / Store / Sell)
            if (selectedItem != null) {
                val refund = (selectedItem.kind.price * 0.7f).toLong()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MarmaraTeal.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, if (isMovingSelected) BrassGold else Color(0xFF6EF560)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(selectedItem.kind.label, style = MaterialTheme.typography.labelLarge, color = ParchmentLight, maxLines = 1)
                            Text(
                                if (isMovingSelected) "Yeni kareye dokun!" else "Konum (${selectedItem.gridX + 1},${selectedItem.gridZ + 1})",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                        }
                        IconButton(onClick = { onStartMoveSelected(selectedItem) }) {
                            Icon(Icons.Rounded.OpenWith, contentDescription = "Taşı", tint = if (isMovingSelected) BrassGold else ParchmentLight)
                        }
                        IconButton(onClick = { onRotateSelectedItem(selectedItem) }) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = "Döndür", tint = ParchmentLight)
                        }
                        IconButton(onClick = { onStoreSelectedItem(selectedItem) }) {
                            Icon(Icons.Rounded.Backpack, contentDescription = "Envantere kaldır", tint = Color(0xFF8CD5DE))
                        }
                        IconButton(onClick = { onSellSelectedItem(selectedItem) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sat (+${refund}₺)", tint = Color(0xFFFF8F85))
                        }
                        IconButton(onClick = onClearSelectedItem) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                }
            }

            // Main Dock Tabs
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DockTabChip("Mobilya", tab == 0, Modifier.weight(1f)) {
                    tab = 0
                    onSelectTool(BuildTool.FURNITURE)
                }
                DockTabChip("Duvar & Oda", tab == 1, Modifier.weight(1f)) {
                    tab = 1
                    if (buildTool == BuildTool.FURNITURE) onSelectTool(BuildTool.WALL_SOLID)
                }
                DockTabChip("Zemin & Boya", tab == 2, Modifier.weight(1f)) {
                    tab = 2
                }
            }

            when (tab) {
                0 -> {
                    // Furniture Category Filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = furnCategory == null,
                            onClick = { furnCategory = null },
                            label = { Text("Tümü") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrassGold, selectedLabelColor = InkNavyDeep)
                        )
                        FurnitureCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = furnCategory == cat,
                                onClick = { furnCategory = cat },
                                label = { Text(cat.label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Terracotta, selectedLabelColor = SurfaceWhite)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredFurniture.forEach { kind ->
                            val isSel = buildTool == BuildTool.FURNITURE && selectedKind == kind && selectedItem == null
                            val canAfford = profile.money >= kind.price
                            Surface(
                                onClick = {
                                    onClearSelectedItem()
                                    onSelectKind(kind)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) Terracotta else InkNavy,
                                border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) BrassGold else ParchmentBorder.copy(alpha = 0.3f)),
                                modifier = Modifier.width(132.dp)
                            ) {
                                Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(furnitureIcon(kind), contentDescription = null, tint = if (isSel) ParchmentLight else BrassGold, modifier = Modifier.size(18.dp))
                                        Text("${kind.price} ₺", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (canAfford) BrassGold else Color(0xFFFF8F85))
                                    }
                                    Text(kind.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ParchmentLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(kind.needHint, style = MaterialTheme.typography.labelSmall, color = ParchmentLight.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Wall / Door / Window / Room Preset / Bulldoze
                    val wallTools = listOf(
                        Triple(BuildTool.WALL_SOLID, "Duvar (120₺)", Icons.Rounded.Wallpaper),
                        Triple(BuildTool.WALL_DOOR, "Kapı (240₺)", Icons.Rounded.DoorFront),
                        Triple(BuildTool.WALL_WINDOW, "Pencere (210₺)", Icons.Rounded.Window),
                        Triple(BuildTool.ROOM_PRESET, "Hazır Oda", Icons.Rounded.MeetingRoom),
                        Triple(BuildTool.BULLDOZE, "Yık / Kaldır", Icons.Rounded.DeleteOutline)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        wallTools.forEach { (tool, label, icon) ->
                            val isSel = buildTool == tool
                            Surface(
                                onClick = { onSelectTool(tool) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) Terracotta else InkNavy,
                                border = BorderStroke(1.dp, if (isSel) BrassGold else ParchmentBorder.copy(alpha = 0.35f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(icon, contentDescription = null, tint = if (isSel) SurfaceWhite else BrassGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                                }
                            }
                        }
                    }

                    if (buildTool == BuildTool.ROOM_PRESET) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoomPreset.entries.forEach { preset ->
                                val active = selectedRoomPreset == preset
                                Surface(
                                    onClick = { onSelectRoomPreset(preset) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) MarmaraTeal else InkNavy,
                                    border = BorderStroke(1.dp, if (active) BrassGold else ParchmentBorder.copy(alpha = 0.3f)),
                                    modifier = Modifier.width(164.dp)
                                ) {
                                    Column(modifier = Modifier.padding(9.dp)) {
                                        Text("${preset.label} · ${preset.price}₺", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                        Text(preset.desc, style = MaterialTheme.typography.labelSmall, color = ParchmentLight.copy(alpha = 0.78f), maxLines = 2)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "İpucu: Kapı veya Pencere seçip duvara dokunarak dönüştür. Canlı modda kapıya dokunup aç/kapat.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF7BE8C6),
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = onApplyModernStarterHome,
                                shape = RoundedCornerShape(12.dp),
                                color = MarmaraTeal,
                                border = BorderStroke(1.dp, BrassGold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("build_modern_starter_home_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.MeetingRoom, contentDescription = "Modern Ev Planı", tint = BrassGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Modern Ev Planı", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ParchmentLight)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val currentSpec = homeTierSpecFor(profile.homeTier)
                    val nextSpec = if (profile.homeTier < 5) homeTierSpecFor(profile.homeTier + 1) else null
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = InkNavy,
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Mülk: ${currentSpec.title} (Sv.${currentSpec.tier}/5)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BrassGold
                                    )
                                    Text(
                                        text = currentSpec.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ParchmentLight.copy(alpha = 0.8f)
                                    )
                                }
                                if (nextSpec != null) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = onUpgradeHomeTier,
                                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("build_upgrade_home_button")
                                    ) {
                                        Text("${nextSpec.title} (${nextSpec.upgradeCost}₺)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Text("Zemin Kaplaması", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeFloorStyle.entries.forEach { style ->
                                val active = profile.homeFloorStyle == style.name
                                Surface(
                                    onClick = { onApplyFloor(style) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) Terracotta else InkNavy,
                                    border = BorderStroke(1.dp, if (active) BrassGold else ParchmentBorder.copy(alpha = 0.35f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(parseHexColor(style.primaryHex)))
                                        Text("${style.label} (${if (active) "Seçili" else "${style.price}₺"})", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                                    }
                                }
                            }
                        }

                        Text("Duvar Boyası", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HomeWallStyle.entries.forEach { wall ->
                                val active = profile.homeWallStyle == wall.name
                                Surface(
                                    onClick = { onApplyWall(wall) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) Terracotta else InkNavy,
                                    border = BorderStroke(1.dp, if (active) BrassGold else ParchmentBorder.copy(alpha = 0.35f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(parseHexColor(wall.wallHex)))
                                        Text("${wall.label} (${if (active) "Seçili" else "${wall.price}₺"})", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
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
private fun DockTabChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ParchmentLight else InkNavy,
        border = BorderStroke(1.dp, if (selected) BrassGold else ParchmentBorder.copy(alpha = 0.25f)),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (selected) InkNavyDeep else ParchmentLight)
        }
    }
}

internal fun furnitureIcon(kind: FurnitureKind): ImageVector = when (kind) {
    FurnitureKind.BED -> Icons.Rounded.Bed
    FurnitureKind.CRIB -> Icons.Rounded.ChildCare
    FurnitureKind.SOFA -> Icons.Rounded.Chair
    FurnitureKind.TV_UNIT -> Icons.Rounded.Tv
    FurnitureKind.FRIDGE -> Icons.Rounded.Kitchen
    FurnitureKind.STOVE -> Icons.Rounded.LocalDining
    FurnitureKind.DINING_TABLE -> Icons.Rounded.LocalDining
    FurnitureKind.ESPRESSO -> Icons.Rounded.Coffee
    FurnitureKind.SHOWER -> Icons.Rounded.Shower
    FurnitureKind.BATHTUB -> Icons.Rounded.Bathtub
    FurnitureKind.TOILET -> Icons.Rounded.Wash
    FurnitureKind.DESK -> Icons.Rounded.Desk
    FurnitureKind.BOOKCASE -> Icons.Rounded.AutoStories
    FurnitureKind.EASEL -> Icons.Rounded.Brush
    FurnitureKind.PIANO -> Icons.Rounded.MusicNote
    FurnitureKind.PLANT -> Icons.Rounded.LocalFlorist
    FurnitureKind.LAMP -> Icons.Rounded.Lightbulb
    FurnitureKind.RUG -> Icons.Rounded.Wallpaper
}
