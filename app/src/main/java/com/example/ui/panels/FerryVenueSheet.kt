package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Stairs
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.model.ActiveBuildingInterior
import com.example.data.model.FerryDistrictSpot
import com.example.data.model.FerrySpotCategory
import com.example.data.model.ForeignDistrictSpot
import com.example.data.model.InteriorStation
import com.example.data.model.InteriorStationKind
import com.example.data.model.canEnterFerrySpotInterior
import com.example.data.model.canEnterForeignSpotInterior
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun FerryVenuePromptPill(
    spot: FerryDistrictSpot,
    discovered: Boolean,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExploreVenuePromptPill(
        shortLabel = spot.shortLabel,
        badgeHex = spot.category.badgeHex,
        discovered = discovered,
        testTag = "ferry_venue_door_prompt_${spot.id}",
        onEnter = onEnter,
        modifier = modifier
    )
}

@Composable
fun ForeignVenuePromptPill(
    spot: ForeignDistrictSpot,
    discovered: Boolean,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExploreVenuePromptPill(
        shortLabel = spot.shortLabel,
        badgeHex = spot.category.badgeHex,
        discovered = discovered,
        testTag = "foreign_venue_door_prompt_${spot.id}",
        onEnter = onEnter,
        modifier = modifier
    )
}

@Composable
private fun ExploreVenuePromptPill(
    shortLabel: String,
    badgeHex: String,
    discovered: Boolean,
    testTag: String,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(badgeHex, Terracotta)
    Surface(
        onClick = onEnter,
        shape = RoundedCornerShape(50),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, BrassGold),
        shadowElevation = 8.dp,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (discovered) Icons.Rounded.DoorFront else Icons.Rounded.Place,
                contentDescription = null,
                tint = if (discovered) BrassGold else accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "$shortLabel · İçeri Gir",
                style = MaterialTheme.typography.labelMedium,
                color = ParchmentLight,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FerryVenueSheet(
    spot: FerryDistrictSpot,
    playerMoney: Long,
    discovered: Boolean,
    onClose: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onEnterInterior: (() -> Unit)? = null
) {
    ExploreVenueSheetBody(
        title = spot.title,
        locationLabel = "${spot.route.districtTitle} · ${spot.category.label}",
        subtitle = spot.subtitle,
        description = spot.description,
        category = spot.category,
        discoveryInspiration = spot.discoveryInspiration,
        primaryActionLabel = spot.primaryActionLabel,
        primaryCost = spot.primaryCost,
        secondaryActionLabel = spot.secondaryActionLabel,
        secondaryCost = spot.secondaryCost,
        sheetTestTag = "ferry_venue_sheet_${spot.id}",
        playerMoney = playerMoney,
        discovered = discovered,
        canWalkInside = canEnterFerrySpotInterior(spot) && onEnterInterior != null,
        onClose = onClose,
        onPrimaryAction = onPrimaryAction,
        onSecondaryAction = onSecondaryAction,
        onEnterInterior = onEnterInterior
    )
}

@Composable
fun ForeignVenueSheet(
    spot: ForeignDistrictSpot,
    playerMoney: Long,
    discovered: Boolean,
    onClose: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onEnterInterior: (() -> Unit)? = null
) {
    ExploreVenueSheetBody(
        title = spot.title,
        locationLabel = "${spot.route.cityTitle} (${spot.route.countryLabel}) · ${spot.category.label}",
        subtitle = spot.subtitle,
        description = spot.description,
        category = spot.category,
        discoveryInspiration = spot.discoveryInspiration,
        primaryActionLabel = spot.primaryActionLabel,
        primaryCost = spot.primaryCost,
        secondaryActionLabel = spot.secondaryActionLabel,
        secondaryCost = spot.secondaryCost,
        sheetTestTag = "foreign_venue_sheet_${spot.id}",
        playerMoney = playerMoney,
        discovered = discovered,
        canWalkInside = canEnterForeignSpotInterior(spot) && onEnterInterior != null,
        onClose = onClose,
        onPrimaryAction = onPrimaryAction,
        onSecondaryAction = onSecondaryAction,
        onEnterInterior = onEnterInterior
    )
}

@Composable
private fun ExploreVenueSheetBody(
    title: String,
    locationLabel: String,
    subtitle: String,
    description: String,
    category: FerrySpotCategory,
    discoveryInspiration: Int,
    primaryActionLabel: String,
    primaryCost: Long,
    secondaryActionLabel: String?,
    secondaryCost: Long,
    sheetTestTag: String,
    playerMoney: Long,
    discovered: Boolean,
    canWalkInside: Boolean,
    onClose: () -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onEnterInterior: (() -> Unit)?
) {
    BackHandler { onClose() }
    val accent = parseHexColor(category.badgeHex, Terracotta)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.4.dp, BrassGold),
            shadowElevation = 20.dp,
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .testTag(sheetTestTag)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent)
                    ) {
                        Icon(
                            imageVector = venueIconFor(category),
                            contentDescription = category.label,
                            tint = SurfaceWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = ParchmentLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = locationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("close_ferry_venue_sheet")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Mekanı kapat", tint = ParchmentLight)
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status badges + Balance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (discovered) ModaSage.copy(alpha = 0.2f) else BrassGold.copy(alpha = 0.22f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (discovered) Icons.Rounded.CheckCircle else Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    tint = if (discovered) ModaSage else InkNavyDeep,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (discovered) "Keşfedildi" else "İlk Keşif +$discoveryInspiration İlham",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavyDeep
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ParchmentWarm,
                            border = BorderStroke(1.dp, ParchmentBorder)
                        ) {
                            Text(
                                text = "Bakiye: $playerMoney ₺",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkNavy,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkNavy
                    )

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted
                    )

                    // Action Buttons
                    Button(
                        onClick = onPrimaryAction,
                        enabled = primaryCost == 0L || playerMoney >= primaryCost,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = SurfaceWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ferry_venue_primary_action")
                    ) {
                        val costSuffix = if (primaryCost > 0L) " ($primaryCost ₺)" else ""
                        Text(
                            text = "$primaryActionLabel$costSuffix",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    if (secondaryActionLabel != null) {
                        OutlinedButton(
                            onClick = onSecondaryAction,
                            enabled = secondaryCost == 0L || playerMoney >= secondaryCost,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ferry_venue_secondary_action")
                        ) {
                            val secSuffix = if (secondaryCost > 0L) " ($secondaryCost ₺)" else ""
                            Text(
                                text = "$secondaryActionLabel$secSuffix",
                                fontWeight = FontWeight.SemiBold,
                                color = InkNavy
                            )
                        }
                    }

                    if (canWalkInside && onEnterInterior != null) {
                        OutlinedButton(
                            onClick = onEnterInterior,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, BrassGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ferry_venue_enter_3d_interior")
                        ) {
                            Icon(Icons.Rounded.DoorFront, contentDescription = null, tint = InkNavy, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "İçeri Gir & 3D Dükkânı Gez",
                                fontWeight = FontWeight.Bold,
                                color = InkNavy
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}

@Composable
fun DockedInteriorHud(
    interior: ActiveBuildingInterior,
    nearestStation: InteriorStation?,
    onInteractStation: (InteriorStation) -> Unit,
    onExitInterior: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(interior.accentHex, BrassGold)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.3.dp, BrassGold),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("docked_interior_hud")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = interior.title,
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = ParchmentLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${interior.districtLabel} · ${interior.kind.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onExitInterior,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, BrassGold),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("exit_interior_button")
                ) {
                    Icon(Icons.Rounded.DoorFront, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sokağa Çık", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ParchmentLight)
                }
            }

            if (nearestStation != null && nearestStation.kind != InteriorStationKind.EXIT_DOOR) {
                Button(
                    onClick = { onInteractStation(nearestStation) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = SurfaceWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("interior_station_action_${nearestStation.id}")
                ) {
                    Text(
                        text = "${nearestStation.title} · ${nearestStation.actionLabel}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CarriedBagHudPill(
    isNearHome: Boolean,
    onStoreAtHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onStoreAtHome,
        shape = RoundedCornerShape(50),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.4.dp, if (isNearHome) ModaSage else BrassGold),
        shadowElevation = 8.dp,
        modifier = modifier
            .height(48.dp)
            .testTag("carried_bag_hud_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ShoppingBag,
                contentDescription = "Alışveriş poşeti",
                tint = BrassGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isNearHome) "Poşetleri Evde Dolaba Kaldır" else "Elimde Bakkal Poşeti Var",
                style = MaterialTheme.typography.labelMedium,
                color = ParchmentLight,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun venueIconFor(category: FerrySpotCategory): ImageVector = when (category) {
    FerrySpotCategory.CAFE -> Icons.Rounded.LocalCafe
    FerrySpotCategory.BAKERY -> Icons.Rounded.BakeryDining
    FerrySpotCategory.GALLERY -> Icons.Rounded.Palette
    FerrySpotCategory.BOOKSTORE -> Icons.Rounded.Storefront
    FerrySpotCategory.MUSIC_SHOP -> Icons.Rounded.MusicNote
    FerrySpotCategory.STEPS -> Icons.Rounded.Stairs
    FerrySpotCategory.LANDMARK -> Icons.Rounded.Place
    FerrySpotCategory.PUBLISHER -> Icons.Rounded.AutoStories
    FerrySpotCategory.GROCERY -> Icons.Rounded.ShoppingBasket
}
