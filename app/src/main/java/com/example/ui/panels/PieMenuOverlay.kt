package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.WavingHand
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
import androidx.compose.ui.unit.dp
import com.example.data.model.DistrictVenue
import com.example.data.model.FictionalPolitician
import com.example.data.model.FurnitureKind
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.SimNpcState
import com.example.data.model.SimRole
import com.example.data.model.SpecialDayTheme
import com.example.data.model.StreetCatState
import com.example.data.model.VehicleKind
import com.example.data.model.VehicleState
import com.example.data.model.WorldTapTarget
import com.example.data.model.resolvedActiveRegion
import com.example.data.model.resolvedHomeRegion
import com.example.data.model.resolvedWorldMeta
import com.example.ui.SimInteraction
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.RoseWedding
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun SimsPieActionCard(
    target: WorldTapTarget,
    profile: PlayerProfile,
    onDismiss: () -> Unit,
    onUseFurniture: (PlacedFurniture) -> Unit,
    onUseFurnitureWithSpouse: (PlacedFurniture) -> Unit = {},
    onEditFurnitureInBuild: (PlacedFurniture) -> Unit,
    onStoreFurniture: (PlacedFurniture) -> Unit,
    onSimInteraction: (SimNpcState, SimInteraction) -> Unit,
    onVenueInteract: (DistrictVenue) -> Unit,
    onPetCat: (StreetCatState) -> Unit = {},
    onBoardVehicle: (VehicleState) -> Unit = {},
    onSwimInPool: () -> Unit = {},
    onChatOnlinePlayer: (PlayerPresence) -> Unit = {},
    onBuyCoffeeOnlinePlayer: (PlayerPresence) -> Unit = {},
    onVisitOnlinePlayerHome: (PlayerPresence) -> Unit = {},
    onAddFriendOnlinePlayer: (PlayerPresence) -> Unit = {},
    onChatPolitician: (FictionalPolitician) -> Unit = {},
    onDebatePolitician: (FictionalPolitician, Boolean) -> Unit = { _, _ -> },
    onEndorsePolitician: (FictionalPolitician) -> Unit = {},
    onOpenPolitics: () -> Unit = {},
    activeSpecialDay: SpecialDayTheme = SpecialDayTheme.NONE,
    modifier: Modifier = Modifier
) {
    BackHandler { onDismiss() }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = InkNavyDeep.copy(alpha = 0.95f),
        border = BorderStroke(1.5.dp, BrassGold.copy(alpha = 0.75f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 370.dp)
            .fillMaxWidth()
            .testTag("sims_pie_action_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (target) {
                is WorldTapTarget.HomeFurniture -> {
                    val item = target.item
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Terracotta)
                            ) {
                                Icon(furnitureIcon(item.kind), contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(item.kind.label, style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                                Text(item.kind.needHint, style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }

                    Button(
                        onClick = { onUseFurniture(item) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ModaSage),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pie_use_furniture_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(item.kind.actionLabel, style = MaterialTheme.typography.titleSmall)
                    }

                    if ((item.kind == FurnitureKind.BED || item.kind == FurnitureKind.SOFA) && profile.spouseName.isNotBlank()) {
                        Button(
                            onClick = { onUseFurnitureWithSpouse(item) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoseWedding),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pie_use_furniture_spouse_button")
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${profile.spouseName} ile Birlikte ${if (item.kind == FurnitureKind.BED) "Uyu" else "Dinlen"}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onEditFurnitureInBuild(item) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrassGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Taşı / Döndür")
                        }
                        OutlinedButton(
                            onClick = { onStoreFurniture(item) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFF8CD5DE).copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8CD5DE)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Backpack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Çantaya Koy")
                        }
                    }
                }

                is WorldTapTarget.NpcSim -> {
                    val sim = target.sim
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${sim.name} · ${sim.statusBadge}", style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                            Text("${sim.traitLabel} · ${sim.routine.label}", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            if (!sim.isChild) {
                                Text("Dostluk %${sim.friendship}  •  Romantizm %${sim.romance}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF6C2CB))
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieButton(Icons.Rounded.WavingHand, "Selam Ver", MarmaraTeal, Modifier.weight(1f)) {
                            onSimInteraction(sim, SimInteraction.GREET)
                        }
                        PieButton(Icons.Rounded.Forum, "Sohbet Et", ModaSage, Modifier.weight(1f)) {
                            onSimInteraction(sim, SimInteraction.CHAT)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieButton(Icons.Rounded.SentimentVerySatisfied, "Şaka Yap", BrassGold, Modifier.weight(1f), textDark = true) {
                            onSimInteraction(sim, SimInteraction.JOKE)
                        }
                        PieButton(Icons.Rounded.ThumbUp, "İltifat Et", Terracotta, Modifier.weight(1f)) {
                            onSimInteraction(sim, SimInteraction.COMPLIMENT)
                        }
                    }

                    if (activeSpecialDay != SpecialDayTheme.NONE) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PieButton(
                                Icons.Rounded.Celebration,
                                activeSpecialDay.greetActionLabel,
                                Color(0xFFD49B35),
                                Modifier.weight(1f),
                                textDark = true
                            ) {
                                onSimInteraction(sim, SimInteraction.HOLIDAY_GREET)
                            }
                            PieButton(
                                Icons.Rounded.CardGiftcard,
                                "Özel Hediye",
                                RoseWedding,
                                Modifier.weight(1f)
                            ) {
                                onSimInteraction(sim, SimInteraction.HOLIDAY_GIFT)
                            }
                        }
                    }

                    if (!sim.isChild) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PieButton(Icons.Rounded.Favorite, "Flört Et", RoseWedding, Modifier.weight(1f)) {
                                onSimInteraction(sim, SimInteraction.FLIRT)
                            }
                            PieButton(Icons.Rounded.Favorite, "Öp ♥", Color(0xFFB3385D), Modifier.weight(1f)) {
                                onSimInteraction(sim, SimInteraction.KISS)
                            }
                        }
                        if (sim.role == SimRole.SPOUSE && profile.childName.isBlank()) {
                            Button(
                                onClick = { onSimInteraction(sim, SimInteraction.HAVE_CHILD) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.ChildCare, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Çocuk Sahibi Ol!", fontWeight = FontWeight.Bold)
                            }
                        } else if (profile.spouseName.isBlank()) {
                            Button(
                                onClick = { onSimInteraction(sim, SimInteraction.MARRY) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoseWedding),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (sim.romance >= 55) "Evlen ♥" else "Evlilik Teklifi (%55 Aşk gerekir)")
                            }
                        }
                    }
                }

                is WorldTapTarget.NeighborhoodVenue -> {
                    val v = target.venue
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.title, style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                            Text("${v.districtLabel} · ${v.subtitle}", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                    Button(
                        onClick = { onVenueInteract(v) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (v.isPublisher) BrassGold else Terracotta,
                            contentColor = if (v.isPublisher) InkNavyDeep else SurfaceWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pie_venue_action_button")
                    ) {
                        Icon(
                            if (v.isPublisher) Icons.Rounded.Handshake else Icons.Rounded.DirectionsWalk,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (v.isPublisher) "Yürü & Kurulla Görüş" else "Yürü & Ziyaret Et",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                is WorldTapTarget.StreetCat -> {
                    val cat = target.cat
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(BrassGold)
                            ) {
                                Icon(Icons.Rounded.Pets, contentDescription = null, tint = InkNavyDeep, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(cat.name, style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                                Text("İstanbul Sokak Kedisi", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                    Button(
                        onClick = { onPetCat(cat) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ModaSage, contentColor = SurfaceWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pie_pet_cat_button")
                    ) {
                        Icon(Icons.Rounded.Pets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sev (+Mutluluk & +İlham)", fontWeight = FontWeight.Bold)
                    }
                }

                is WorldTapTarget.Vehicle -> {
                    val vehicle = target.vehicle
                    val isFerry = vehicle.kind == VehicleKind.FERRY
                    val isTrain = vehicle.kind == VehicleKind.EXPRESS_TRAIN
                    val isTaxi = vehicle.kind == VehicleKind.TAXI
                    val icon = when (vehicle.kind) {
                        VehicleKind.FERRY -> Icons.Rounded.DirectionsBoat
                        VehicleKind.EXPRESS_TRAIN -> Icons.Rounded.Train
                        VehicleKind.TAXI -> Icons.Rounded.LocalTaxi
                        else -> Icons.Rounded.DirectionsCar
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isFerry) MarmaraTeal else if (isTrain) Terracotta else BrassGold)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (isFerry || isTrain) SurfaceWhite else InkNavyDeep, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when {
                                        isFerry -> "Şehir Hatları Vapuru"
                                        isTrain -> "Uluslararası Ekspres Tren"
                                        isTaxi -> "İstanbul Sarı Taksi"
                                        else -> "Otomobil"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ParchmentLight
                                )
                                Text(
                                    text = when {
                                        isFerry -> "Karaköy / Beşiktaş seferi · Çay & simit"
                                        isTrain -> "Sofya · Viyana · Paris · Tiflis ekspresi"
                                        else -> "Gaz, fren, direksiyon & otomatik park"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassGold
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                    Button(
                        onClick = { onBoardVehicle(vehicle) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFerry) MarmaraTeal else if (isTrain) Terracotta else BrassGold,
                            contentColor = if (isFerry || isTrain) SurfaceWhite else InkNavyDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pie_board_vehicle_button")
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isFerry -> "Vapura Bin (35 ₺)"
                                isTrain -> "Bilet Gişesi & Ekspres"
                                isTaxi -> "Taksiye Bin & Sür"
                                else -> "Arabayı Sür"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                is WorldTapTarget.SwimmingPool -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MarmaraTeal)
                            ) {
                                Icon(Icons.Rounded.Pool, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Villa & Yalı Yüzme Havuzu", style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                                Text("+35 Hijyen, +34 Eğlence, +12 Enerji", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                    Button(
                        onClick = onSwimInPool,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal, contentColor = SurfaceWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("pie_swim_pool_button")
                    ) {
                        Icon(Icons.Rounded.Pool, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Havuzda Yüz & Serinle", fontWeight = FontWeight.Bold)
                    }
                }

                is WorldTapTarget.OnlinePlayer -> {
                    val peer = target.player
                    val worldMeta = peer.resolvedWorldMeta()
                    val activeRegion = peer.resolvedActiveRegion()
                    val homeRegion = peer.resolvedHomeRegion()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (peer.spouseName.isNotBlank()) "${peer.penName} ♥" else peer.penName,
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentLight
                            )
                            Text(
                                text = "Konum: ${activeRegion.shortLabel} · Evi: ${homeRegion.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                            if (worldMeta.civicRoleLabel.isNotBlank()) {
                                Text(
                                    text = "Meclis Unvanı: ${worldMeta.civicRoleLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF8CD5DE)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieButton(Icons.Rounded.Forum, "Sohbet Et", MarmaraTeal, Modifier.weight(1f).testTag("online_player_chat_button")) {
                            onChatOnlinePlayer(peer)
                        }
                        PieButton(Icons.Rounded.Home, "Evine Gir", BrassGold, Modifier.weight(1f).testTag("online_player_visit_home_button"), textDark = true) {
                            onVisitOnlinePlayerHome(peer)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieButton(Icons.Rounded.Coffee, "Kahve (90₺)", Terracotta, Modifier.weight(1f).testTag("online_player_coffee_button")) {
                            onBuyCoffeeOnlinePlayer(peer)
                            onDismiss()
                        }
                        PieButton(Icons.Rounded.PersonAdd, "Arkadaş Ekle", ModaSage, Modifier.weight(1f).testTag("online_player_friend_button")) {
                            onAddFriendOnlinePlayer(peer)
                            onDismiss()
                        }
                    }
                }

                is WorldTapTarget.Politician -> {
                    val pol = target.politician
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pol.name, style = MaterialTheme.typography.titleMedium, color = ParchmentLight)
                            Text("${pol.roleTitle} · ${pol.factionLabel}", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            Text(pol.bio, style = MaterialTheme.typography.labelSmall, color = ParchmentLight.copy(alpha = 0.85f))
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieButton(Icons.Rounded.Forum, "Sohbet Et", MarmaraTeal, Modifier.weight(1f).testTag("pie_politician_chat_button")) {
                            onChatPolitician(pol)
                            onDismiss()
                        }
                        PieButton(Icons.Rounded.Handshake, "Destek İste", ModaSage, Modifier.weight(1f).testTag("pie_politician_endorse_button")) {
                            onEndorsePolitician(pol)
                            onDismiss()
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PieButton(Icons.Rounded.Campaign, "İnsani Münazara", Terracotta, Modifier.weight(1f).testTag("pie_politician_warm_debate_button")) {
                            onDebatePolitician(pol, false)
                            onDismiss()
                        }
                        PieButton(Icons.Rounded.AccountBalance, "Veriyle Münazara", BrassGold, Modifier.weight(1f).testTag("pie_politician_data_debate_button"), textDark = true) {
                            onDebatePolitician(pol, true)
                            onDismiss()
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenPolitics()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrassGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrassGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pie_politician_open_council_button")
                    ) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Meclis Konağını Aç", fontWeight = FontWeight.Bold)
                    }
                }

                is WorldTapTarget.WallEdge -> Unit
            }
        }
    }
}

@Composable
private fun PieButton(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    modifier: Modifier = Modifier,
    textDark: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = if (textDark) InkNavyDeep else SurfaceWhite
        ),
        modifier = modifier.height(48.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}
