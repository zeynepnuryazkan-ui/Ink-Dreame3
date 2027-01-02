package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bathtub
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Shower
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Wash
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DistrictVenue
import com.example.data.model.FurnitureKind
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.PlayerProfile
import com.example.data.model.PublishingStage
import com.example.data.model.SpecialDayTheme
import com.example.data.model.TrainCarArea
import com.example.data.model.computeSimMood
import com.example.data.model.computeWritingMoodBonus
import com.example.data.model.CAFE_MENU_ITEMS
import com.example.data.model.HomeRecipe
import com.example.data.model.WeatherKind
import com.example.data.model.homeRoomLabelAtWorld
import com.example.data.model.isInsideHouse
import com.example.ui.panels.CafeMenuSheet
import com.example.ui.panels.HomeKitchenSheet
import com.example.ui.gl.SimsGLSurfaceView
import com.example.ui.gl.WorldRenderSnapshot
import androidx.compose.material.icons.rounded.LocalTaxi
import com.example.ui.hud.ActiveVehicleHud
import com.example.ui.hud.CompactMiniMapOverlay
import com.example.ui.hud.ExpandedMiniMapDialog
import com.example.ui.hud.SimsBottomControlBar
import com.example.ui.hud.SimsDrawerPanel
import com.example.ui.hud.VehicleProximityPill
import com.example.ui.panels.BuildBuyDock
import com.example.ui.panels.CarriedBagHudPill
import com.example.ui.panels.CinemaSheet
import com.example.ui.panels.CourthouseSheet
import com.example.ui.panels.DockedFerryDistrictHud
import com.example.ui.panels.DockedForeignPlazaHud
import com.example.ui.panels.DockedInteriorHud
import com.example.ui.panels.FerryVenuePromptPill
import com.example.ui.panels.FerryVenueSheet
import com.example.ui.panels.ForeignPublisherSheet
import com.example.ui.panels.ForeignStopPromptDialog
import com.example.ui.panels.ForeignVenuePromptPill
import com.example.ui.panels.BakkalShopSheet
import com.example.ui.panels.ForeignVenueSheet
import com.example.ui.panels.HospitalSheet
import com.example.ui.panels.IstanbulDistrictMapSheet
import com.example.ui.panels.ResidentInteractionCard
import com.example.ui.panels.NpcChatSheet
import com.example.ui.panels.ShopkeeperCard
import com.example.ui.panels.WorkShiftDecisionDialog
import com.example.ui.panels.OfflineWelcomeDialog
import com.example.ui.panels.PharmacySheet
import com.example.ui.panels.PoliticsSheet
import com.example.ui.panels.PublisherMeetingSheet
import com.example.ui.panels.PublishingSheet
import com.example.ui.panels.ShowcaseSheet
import com.example.ui.panels.SimsPieActionCard
import com.example.ui.panels.SocialSheet
import com.example.ui.hud.ActiveVehicleHudHost
import com.example.ui.panels.HomeWorkHubHost
import com.example.ui.panels.TrainTicketSheet
import com.example.ui.panels.VehicleHubHost
import com.example.ui.panels.VisualNovelSheet
import com.example.ui.panels.WritingDeskOverlay
import com.example.ui.creator.CharacterCreatorScreen
import com.example.ui.panels.ExpansionSheet
import com.example.ui.panels.SpecialDaysSheet
import com.example.ui.panels.specialDayIcon
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GameWorldScreen(
    viewModel: GameViewModel,
    profile: PlayerProfile,
    onSignOut: () -> Unit,
    onManageRecoveryCode: (() -> Unit)? = null,
    onOpenBackupDialog: (() -> Unit)? = null
) {
    val playerX by viewModel.playerX.collectAsStateWithLifecycle()
    val playerZ by viewModel.playerZ.collectAsStateWithLifecycle()
    val playerFacing by viewModel.playerFacing.collectAsStateWithLifecycle()
    val walkPhase by viewModel.walkPhase.collectAsStateWithLifecycle()
    val isMoving by viewModel.isMoving.collectAsStateWithLifecycle()
    val isSprinting by viewModel.isSprinting.collectAsStateWithLifecycle()
    val isSeated by viewModel.isSeated.collectAsStateWithLifecycle()
    val isSleeping by viewModel.isSleeping.collectAsStateWithLifecycle()
    val isBathing by viewModel.isBathing.collectAsStateWithLifecycle()
    val activeHomeActivity by viewModel.activeHomeActivity.collectAsStateWithLifecycle()
    val activeActionLabel by viewModel.activeActionLabel.collectAsStateWithLifecycle()

    val cameraMode by viewModel.cameraMode.collectAsStateWithLifecycle()
    val cameraYaw by viewModel.cameraYaw.collectAsStateWithLifecycle()
    val cameraPitchOffset by viewModel.cameraPitchOffset.collectAsStateWithLifecycle()
    val cameraZoom by viewModel.cameraZoom.collectAsStateWithLifecycle()
    val wallVisibility by viewModel.wallVisibility.collectAsStateWithLifecycle()

    val worldTime by viewModel.worldTime.collectAsStateWithLifecycle()
    val simDay by viewModel.simDay.collectAsStateWithLifecycle()
    val simMinuteOfDay by viewModel.simMinuteOfDay.collectAsStateWithLifecycle()
    val timeMood by viewModel.timeMood.collectAsStateWithLifecycle()
    val simSpeed by viewModel.simSpeed.collectAsStateWithLifecycle()

    val homeFurniture by viewModel.homeFurniture.collectAsStateWithLifecycle()
    val homeWalls by viewModel.homeWalls.collectAsStateWithLifecycle()
    val simNpcs by viewModel.liveNpcs.collectAsStateWithLifecycle()
    val liveCats by viewModel.liveCats.collectAsStateWithLifecycle()
    val inventory by viewModel.inventoryItems.collectAsStateWithLifecycle()
    val satietyShieldTicks by viewModel.satietyShieldTicks.collectAsStateWithLifecycle()
    val energyShieldTicks by viewModel.energyShieldTicks.collectAsStateWithLifecycle()

    val activeDrawer by viewModel.activeDrawer.collectAsStateWithLifecycle()
    val isBuildMode by viewModel.isBuildMode.collectAsStateWithLifecycle()
    val buildTool by viewModel.buildTool.collectAsStateWithLifecycle()
    val selectedBuildKind by viewModel.selectedBuildKind.collectAsStateWithLifecycle()
    val selectedRoomPreset by viewModel.selectedRoomPreset.collectAsStateWithLifecycle()
    val buildRotation by viewModel.buildRotation.collectAsStateWithLifecycle()
    val selectedFurnitureId by viewModel.selectedFurnitureId.collectAsStateWithLifecycle()
    val movingFurnitureId by viewModel.movingFurnitureId.collectAsStateWithLifecycle()

    val worldTapTarget by viewModel.worldTapTarget.collectAsStateWithLifecycle()
    val activePanel by viewModel.activePanel.collectAsStateWithLifecycle()
    val manuscripts by viewModel.manuscripts.collectAsStateWithLifecycle()
    val onlinePlayers by viewModel.onlinePlayers.collectAsStateWithLifecycle()
    val lanEndpoint by viewModel.lanEndpoint.collectAsStateWithLifecycle()
    val lanPeerCount by viewModel.lanPeerCount.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val socialEvents by viewModel.socialEvents.collectAsStateWithLifecycle()
    val showcaseBooks by viewModel.showcaseBooks.collectAsStateWithLifecycle()
    val activeDeskVenue by viewModel.activeDeskVenue.collectAsStateWithLifecycle()
    val activeManuscript by viewModel.activeManuscript.collectAsStateWithLifecycle()
    val publisherMeeting by viewModel.publisherMeeting.collectAsStateWithLifecycle()
    val offlineSummary by viewModel.offlineSummary.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()
    val activeVehicleSession by viewModel.activeVehicleSession.collectAsStateWithLifecycle()
    val dockedForeignRoute by viewModel.dockedForeignRoute.collectAsStateWithLifecycle()
    val foreignStopPrompt by viewModel.foreignStopPrompt.collectAsStateWithLifecycle()
    val dockedFerryRoute by viewModel.dockedFerryRoute.collectAsStateWithLifecycle()
    val discoveredFerrySpots by viewModel.discoveredFerrySpots.collectAsStateWithLifecycle()
    val activeFerryVenueSpot by viewModel.activeFerryVenueSpot.collectAsStateWithLifecycle()
    val nearbyFerrySpot by viewModel.nearbyFerrySpot.collectAsStateWithLifecycle()
    val discoveredForeignSpots by viewModel.discoveredForeignSpots.collectAsStateWithLifecycle()
    val activeForeignVenueSpot by viewModel.activeForeignVenueSpot.collectAsStateWithLifecycle()
    val nearbyForeignSpot by viewModel.nearbyForeignSpot.collectAsStateWithLifecycle()
    val showExpandedMiniMap by viewModel.showExpandedMiniMap.collectAsStateWithLifecycle()
    val activeBakkalShop by viewModel.activeBakkalShop.collectAsStateWithLifecycle()
    val selectedResident by viewModel.selectedResident.collectAsStateWithLifecycle()
    val selectedShopkeeper by viewModel.selectedShopkeeper.collectAsStateWithLifecycle()
    val activeNpcChat by viewModel.activeNpcChat.collectAsStateWithLifecycle()
    val shopkeeperLoyalty by viewModel.shopkeeperLoyalty.collectAsStateWithLifecycle()
    val claimedShopkeeperTreats by viewModel.claimedShopkeeperTreats.collectAsStateWithLifecycle()
    val activeWorkShiftEvent by viewModel.activeWorkShiftEvent.collectAsStateWithLifecycle()
    val workStreak by viewModel.workStreak.collectAsStateWithLifecycle()
    val activeInterior by viewModel.activeInterior.collectAsStateWithLifecycle()
    val nearbyInteriorStation by viewModel.nearbyInteriorStation.collectAsStateWithLifecycle()
    val playerCarryingBag by viewModel.playerCarryingBag.collectAsStateWithLifecycle()
    val playerBagColorHex by viewModel.playerBagColorHex.collectAsStateWithLifecycle()
    val cartQuantities by viewModel.cartQuantities.collectAsStateWithLifecycle()
    val shopPurchasedToday by viewModel.shopPurchasedToday.collectAsStateWithLifecycle()
    val lastShoppingReceipt by viewModel.lastShoppingReceipt.collectAsStateWithLifecycle()
    val vehiclePrompt by viewModel.vehiclePrompt.collectAsStateWithLifecycle()
    val courthouseSession by viewModel.courthouseSession.collectAsStateWithLifecycle()
    val politicsState by viewModel.politicsState.collectAsStateWithLifecycle()
    val politicsInitialTab by viewModel.politicsInitialTab.collectAsStateWithLifecycle()
    val gameSeason by viewModel.gameSeason.collectAsStateWithLifecycle()
    val weatherKind by viewModel.weatherKind.collectAsStateWithLifecycle()
    val openDoorIds by viewModel.openDoorIds.collectAsStateWithLifecycle()
    val activeCafeMenu by viewModel.activeCafeMenu.collectAsStateWithLifecycle()
    val visualNovelState by viewModel.visualNovelState.collectAsStateWithLifecycle()
    val savedCharacters by viewModel.savedCharacters.collectAsStateWithLifecycle()
    val isSavingCharacter by viewModel.isCreatingCharacter.collectAsStateWithLifecycle()
    val creatorError by viewModel.creatorError.collectAsStateWithLifecycle()
    val activeSpecialDay by viewModel.activeSpecialDay.collectAsStateWithLifecycle()
    val specialDayOverride by viewModel.specialDayOverride.collectAsStateWithLifecycle()
    val claimedSpecialDayGifts by viewModel.claimedSpecialDayGifts.collectAsStateWithLifecycle()
    val treatedSpecialDayKeys by viewModel.treatedSpecialDayKeys.collectAsStateWithLifecycle()

    val simMood = remember(profile, activeActionLabel) { computeSimMood(profile, activeActionLabel) }
    val (moodBonusPct, moodBonusLabel) = remember(simMood, simMinuteOfDay) {
        computeWritingMoodBonus(simMood, simMinuteOfDay)
    }
    val selectedFurniture = remember(homeFurniture, selectedFurnitureId) {
        homeFurniture.firstOrNull { it.id == selectedFurnitureId }
    }
    val activeVehicleObj = activeVehicleSession?.let { sess ->
        viewModel.vehicles.firstOrNull { it.id == sess.vehicleId }
    }

    val renderSnapshot = WorldRenderSnapshot(
        profile = profile,
        playerX = playerX,
        playerZ = playerZ,
        playerFacing = playerFacing,
        walkPhase = walkPhase,
        isMoving = isMoving,
        isRunning = isSprinting,
        isSeated = isSeated,
        isSleeping = isSleeping,
        isBathing = isBathing,
        simMood = simMood,
        simNpcs = simNpcs,
        onlineOthers = onlinePlayers,
        cats = liveCats,
        walls = homeWalls,
        furniture = homeFurniture,
        vehicles = viewModel.vehicles,
        cameraMode = cameraMode,
        cameraYaw = cameraYaw,
        cameraPitchOffset = cameraPitchOffset,
        cameraZoom = cameraZoom,
        wallVisibility = wallVisibility,
        isBuildMode = isBuildMode,
        selectedFurnitureId = selectedFurnitureId,
        timeMood = timeMood,
        timeSec = worldTime,
        activeVehicleId = activeVehicleSession?.vehicleId,
        activeVehicleKind = activeVehicleSession?.kind,
        activeVehicleBob = activeVehicleObj?.bobOffset ?: 0f,
        specialDay = activeSpecialDay,
        ferrySeatArea = activeVehicleSession?.ferrySeatArea ?: com.example.data.model.FerrySeatArea.OPEN_DECK,
        ferryTeaSimitServed = activeVehicleSession?.teaSimitEnjoyed == true,
        trainCarArea = activeVehicleSession?.trainCarArea ?: TrainCarArea.COMPARTMENT,
        trainRoute = activeVehicleSession?.trainRoute,
        trainPhase = activeVehicleSession?.trainPhase,
        trainDiningServed = activeVehicleSession?.diningCarEnjoyed == true,
        dockedForeignRoute = dockedForeignRoute,
        dockedFerryRoute = dockedFerryRoute,
        activeInterior = activeInterior,
        playerCarryingBag = playerCarryingBag,
        playerBagColorHex = playerBagColorHex,
        openDoorIds = openDoorIds,
        weatherKind = weatherKind,
        isPlayerTalking = activeNpcChat != null,
        talkingNpcId = activeNpcChat?.npcId
    )
    val currentHomeRoomLabel = remember(playerX, playerZ, dockedFerryRoute, dockedForeignRoute, activeInterior) {
        if (dockedFerryRoute == null && dockedForeignRoute == null && activeInterior == null) {
            homeRoomLabelAtWorld(playerX, playerZ)
        } else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // True OpenGL ES 2.0 3D World Engine with 360° camera orbit, pinch zoom, and 3D raycasting
        SimsGLSurfaceView(
            snapshot = renderSnapshot,
            onOrbitDrag = viewModel::onOrbitDrag,
            onPinchZoom = viewModel::onPinchZoom,
            onRayPick = viewModel::onRayPick,
            modifier = Modifier.fillMaxSize()
        )

        // Responsive Two-Row Top-Bar Controls (hidden when inside vehicle cockpit/ferry deck)
        if (activePanel == ActivePanel.NONE && activeVehicleSession == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: Primary World Entry Points + Sign-out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isBuildMode) {
                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.WORLD_MAP) },
                                shape = RoundedCornerShape(50),
                                color = InkNavy.copy(alpha = 0.94f),
                                border = BorderStroke(1.2.dp, BrassGold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_istanbul_map_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Map, contentDescription = "İstanbul Haritası", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("İstanbul", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (dockedForeignRoute == null && dockedFerryRoute == null) {
                                Surface(
                                    onClick = viewModel::openTrainTicketOffice,
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF7B3B28),
                                    border = BorderStroke(1.2.dp, BrassGold),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("top_bar_express_train_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Train, contentDescription = "Ekspres Gar ve Yurtdışı Trenleri", tint = BrassGold, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Ekspres Gar", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.PUBLISHING) },
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_publishing_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = "Yayıncılık ve Dosyalar", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Yayıncılık", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.SHOWCASE) },
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_bookstore_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = "Kitapçı ve Ortak Vitrin", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Kitapçı", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openWritingDesk(com.example.data.model.VenueId.STUDIO, null) },
                                shape = RoundedCornerShape(50),
                                color = Terracotta,
                                border = BorderStroke(1.dp, BrassGold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_writing_desk_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoStories, contentDescription = "Yazı Masası", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Yazı Masası", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.SOCIAL) },
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_social_chat_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Forum, contentDescription = "Sohbet ve Çevrimiçi", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Sohbet", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = viewModel::openVisualNovel,
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF7C3E4F),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_visual_novel_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Görsel Roman", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Görsel Roman", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = viewModel::openCourthouse,
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF5A431B),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_courthouse_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Gavel, contentDescription = "İstanbul Adliyesi", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Adliye", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openPolitics(0) },
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF245C73),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_politics_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AccountBalance, contentDescription = "Moda Meclisi ve Siyaset", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Meclis", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                             Surface(
                                 onClick = { viewModel.openPanel(ActivePanel.EXPANSION) },
                                 shape = RoundedCornerShape(50),
                                 color = Color(0xFF2E7D43),
                                 border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                                 modifier = Modifier
                                     .height(48.dp)
                                     .testTag("top_bar_expansion_button")
                             ) {
                                 Row(
                                     modifier = Modifier.padding(horizontal = 12.dp),
                                     verticalAlignment = Alignment.CenterVertically
                                 ) {
                                     Icon(Icons.Rounded.Business, contentDescription = "İş & Emlak", tint = BrassGold, modifier = Modifier.size(18.dp))
                                     Spacer(modifier = Modifier.width(5.dp))
                                     Text("İş & Emlak", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                 }
                             }

                             Surface(
                                 onClick = { viewModel.openPanel(ActivePanel.CHARACTER_STUDIO) },
                                 shape = RoundedCornerShape(50),
                                 color = Color(0xFF4B3759),
                                 border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.8f)),
                                 modifier = Modifier
                                     .height(48.dp)
                                     .testTag("top_bar_character_studio_button")
                             ) {
                                 Row(
                                     modifier = Modifier.padding(horizontal = 12.dp),
                                     verticalAlignment = Alignment.CenterVertically
                                 ) {
                                     Icon(Icons.Rounded.Face, contentDescription = "Karakter Stüdyosu", tint = BrassGold, modifier = Modifier.size(18.dp))
                                     Spacer(modifier = Modifier.width(5.dp))
                                     Text("Stüdyo", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                 }
                             }

                             val seasonColor = parseHexColor(gameSeason.accentHex, Terracotta)
                             Surface(
                                 onClick = viewModel::cycleSeason,
                                 shape = RoundedCornerShape(50),
                                 color = seasonColor.copy(alpha = 0.92f),
                                 border = BorderStroke(1.2.dp, BrassGold),
                                 modifier = Modifier
                                     .height(48.dp)
                                     .testTag("top_bar_season_button")
                             ) {
                                 Row(
                                     modifier = Modifier.padding(horizontal = 12.dp),
                                     verticalAlignment = Alignment.CenterVertically
                                 ) {
                                     Icon(Icons.Rounded.WbSunny, contentDescription = "Mevsimler", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                                     Spacer(modifier = Modifier.width(5.dp))
                                     Text(gameSeason.label.split(" ").first(), style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                 }
                             }

                             val holidayAccent = parseHexColor(activeSpecialDay.accentHex, BrassGold)
                             Surface(
                                 onClick = { viewModel.openPanel(ActivePanel.SPECIAL_DAYS) },
                                 shape = RoundedCornerShape(50),
                                 color = if (activeSpecialDay != SpecialDayTheme.NONE) holidayAccent.copy(alpha = 0.90f) else InkNavyDeep.copy(alpha = 0.92f),
                                 border = BorderStroke(1.2.dp, if (activeSpecialDay != SpecialDayTheme.NONE) ParchmentLight else BrassGold.copy(alpha = 0.75f)),
                                 modifier = Modifier
                                     .height(48.dp)
                                     .testTag("top_bar_special_days_button")
                             ) {
                                 Row(
                                     modifier = Modifier.padding(horizontal = 12.dp),
                                     verticalAlignment = Alignment.CenterVertically
                                 ) {
                                     Icon(
                                         imageVector = specialDayIcon(activeSpecialDay),
                                         contentDescription = "Özel Günler ve Bayramlar",
                                         tint = if (activeSpecialDay != SpecialDayTheme.NONE) ParchmentLight else BrassGold,
                                         modifier = Modifier.size(18.dp)
                                     )
                                     Spacer(modifier = Modifier.width(5.dp))
                                     Text(
                                         text = if (activeSpecialDay != SpecialDayTheme.NONE) activeSpecialDay.shortLabel else "Özel Gün",
                                         style = MaterialTheme.typography.labelMedium,
                                         color = ParchmentLight,
                                         fontWeight = FontWeight.Bold
                                     )
                                 }
                             }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.86f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ev İnşası · 360° Döndür", style = MaterialTheme.typography.labelMedium, color = ParchmentLight)
                                }
                            }
                        }
                    }

                    if (onOpenBackupDialog != null) {
                        Surface(
                            shape = CircleShape,
                            color = InkNavyDeep.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f))
                        ) {
                            IconButton(
                                onClick = onOpenBackupDialog,
                                modifier = Modifier.testTag("account_backup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Backup,
                                    contentDescription = "Yedekle ve Geri Yükle",
                                    tint = BrassGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (onManageRecoveryCode != null) {
                        Surface(
                            shape = CircleShape,
                            color = InkNavyDeep.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f))
                        ) {
                            IconButton(
                                onClick = onManageRecoveryCode,
                                modifier = Modifier.testTag("manage_recovery_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = "Kurtarma Kodu Oluştur veya Yenile",
                                    tint = BrassGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = InkNavyDeep.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.35f))
                    ) {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Çıkış", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Row 2: Movement, Wall Cutaway & Camera Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isBuildMode) {
                        Surface(
                            onClick = viewModel::toggleSprint,
                            shape = RoundedCornerShape(50),
                            color = if (isSprinting) Terracotta else InkNavyDeep.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, if (isSprinting) BrassGold else ParchmentBorder.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sprint_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = "Koş", tint = ParchmentLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSprinting) "Koşuyor" else "Yürü / Koş", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                            }
                        }

                        Surface(
                            onClick = viewModel::openVehicleHub,
                            shape = RoundedCornerShape(50),
                            color = InkNavyDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_vehicle_hub_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.LocalTaxi, contentDescription = "Ulaşım & Araçlar", tint = BrassGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ulaşım & Garaj", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                            }
                        }

                        Surface(
                            onClick = { viewModel.openHomeWorkHub(0) },
                            shape = RoundedCornerShape(50),
                            color = InkNavyDeep.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color(0xFF4F6F61)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_home_work_hub_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = "Ev ve İş Yaşam Merkezi", tint = BrassGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ev & İş", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                            }
                        }
                    }

                    Surface(
                        onClick = viewModel::cycleWallVisibility,
                        shape = RoundedCornerShape(50),
                        color = InkNavyDeep.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("wall_visibility_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Layers, contentDescription = "Duvar görünümü", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(wallVisibility.label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                        }
                    }

                    Surface(
                        onClick = viewModel::cycleTimeMood,
                        shape = RoundedCornerShape(50),
                        color = InkNavyDeep.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("time_mood_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WbSunny, contentDescription = "Gündüz/Gece döngüsü", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(timeMood.label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                        }
                    }

                    Surface(
                        onClick = viewModel::cycleWeather,
                        shape = RoundedCornerShape(50),
                        color = when (weatherKind) {
                            WeatherKind.RAIN -> Color(0xFF28485C).copy(alpha = 0.90f)
                            WeatherKind.CLOUDY -> Color(0xFF475461).copy(alpha = 0.88f)
                            WeatherKind.CLEAR -> InkNavyDeep.copy(alpha = 0.78f)
                        },
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.40f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("weather_toggle_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            val weatherIcon = when (weatherKind) {
                                WeatherKind.CLEAR -> Icons.Rounded.WbSunny
                                WeatherKind.CLOUDY -> Icons.Rounded.Cloud
                                WeatherKind.RAIN -> Icons.Rounded.Umbrella
                            }
                            Icon(weatherIcon, contentDescription = "Hava durumu", tint = Color(0xFF9ED8F5), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(weatherKind.label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                        }
                    }

                    if (currentHomeRoomLabel != null && !isBuildMode) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF245C73).copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("current_room_badge")
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Home, contentDescription = "Bulunduğun oda", tint = BrassGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(currentHomeRoomLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ParchmentLight)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InkNavyDeep.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.3f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.rotateCamera(-0.42f) }) {
                                Icon(Icons.Rounded.RotateLeft, contentDescription = "Sola döndür", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.rotateCamera(0.42f) }) {
                                Icon(Icons.Rounded.RotateRight, contentDescription = "Sağa döndür", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.adjustZoom(0.22f) }) {
                                Icon(Icons.Rounded.ZoomIn, contentDescription = "Yakınlaş", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.adjustZoom(-0.22f) }) {
                                Icon(Icons.Rounded.ZoomOut, contentDescription = "Uzaklaş", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Live Interactive Mini-Map (Moda, Karaköy / opposite shores & all 4 countries)
            if (!isBuildMode && activeDrawer == HudDrawerTab.NONE) {
                CompactMiniMapOverlay(
                    dockedFerryRoute = dockedFerryRoute,
                    dockedForeignRoute = dockedForeignRoute,
                    playerX = playerX,
                    playerZ = playerZ,
                    playerFacing = playerFacing,
                    simNpcs = simNpcs,
                    onlinePlayers = onlinePlayers,
                    discoveredSpotIds = discoveredFerrySpots,
                    discoveredForeignSpotIds = discoveredForeignSpots,
                    timeSec = worldTime,
                    onOpenExpanded = viewModel::toggleExpandedMiniMap,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 122.dp, end = 10.dp)
                )
            }
        }

        // Active Driving Cockpit / Ferry Deck HUD vs Normal Sims 4 Bottom HUD
        if (activePanel == ActivePanel.NONE) {
            val currentVehicleSession = activeVehicleSession
            if (currentVehicleSession != null) {
                ActiveVehicleHudHost(
                    viewModel = viewModel,
                    session = currentVehicleSession,
                    timeMood = timeMood,
                    weatherKind = weatherKind,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (isBuildMode) {
                BuildBuyDock(
                    profile = profile,
                    placedFurniture = homeFurniture,
                    buildTool = buildTool,
                    selectedKind = selectedBuildKind,
                    selectedRoomPreset = selectedRoomPreset,
                    buildRotation = buildRotation,
                    selectedItem = selectedFurniture,
                    isMovingSelected = movingFurnitureId != null && movingFurnitureId == selectedFurnitureId,
                    onSelectTool = viewModel::selectBuildTool,
                    onSelectKind = viewModel::selectBuildKind,
                    onSelectRoomPreset = viewModel::selectRoomPreset,
                    onRotateBuild = viewModel::rotateBuild,
                    onStartMoveSelected = viewModel::startMovingSelectedFurniture,
                    onRotateSelectedItem = viewModel::rotateSelectedItem,
                    onStoreSelectedItem = viewModel::storeFurnitureToInventory,
                    onSellSelectedItem = viewModel::sellSelectedItem,
                    onClearSelectedItem = viewModel::clearSelectedFurniture,
                    onApplyFloor = viewModel::applyHomeFloor,
                    onApplyWall = viewModel::applyHomeWall,
                    onUpgradeHomeTier = viewModel::upgradeHomeTier,
                    onApplyModernStarterHome = viewModel::upgradeToModernStarterHome,
                    onExitBuildMode = viewModel::exitBuildMode,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeDrawer == HudDrawerTab.NONE) {
                        val currentInterior = activeInterior
                        if (currentInterior != null) {
                            DockedInteriorHud(
                                interior = currentInterior,
                                nearestStation = nearbyInteriorStation,
                                onInteractStation = viewModel::interactWithInteriorStation,
                                onExitInterior = viewModel::exitBuildingInterior
                            )
                        } else {
                            dockedForeignRoute?.let { foreignRoute ->
                                DockedForeignPlazaHud(
                                    route = foreignRoute,
                                    onExplore = { viewModel.exploreForeignCityLandmark(foreignRoute) },
                                    onWriteCafe = { viewModel.writeAtForeignCityCafe(foreignRoute) },
                                    onOpenPublisher = viewModel::openForeignPublisherPanel,
                                    onBoardReturnTrain = { viewModel.reboardTrainForReturn(foreignRoute) }
                                )
                            }
                            dockedFerryRoute?.let { ferryRoute ->
                                DockedFerryDistrictHud(
                                    route = ferryRoute,
                                    onExplore = { viewModel.exploreRemoteFerryLandmark(ferryRoute) },
                                    onWriteCafe = { viewModel.writeAtRemoteFerryCafe(ferryRoute) },
                                    onOpenPublisher = { viewModel.openRemoteFerryPublisher(ferryRoute) },
                                    onBoardReturnFerry = { viewModel.reboardFerryForReturn(ferryRoute) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            VirtualJoystick(onMove = viewModel::setJoystick)
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (playerCarryingBag && currentInterior == null && dockedFerryRoute == null && dockedForeignRoute == null) {
                                    CarriedBagHudPill(
                                        isNearHome = isInsideHouse(playerX, playerZ),
                                        onStoreAtHome = viewModel::storeCarriedBagAtHome
                                    )
                                }
                                nearbyFerrySpot?.let { nearSpot ->
                                    FerryVenuePromptPill(
                                        spot = nearSpot,
                                        discovered = nearSpot.id in discoveredFerrySpots,
                                        onEnter = { viewModel.openFerrySpotInteraction(nearSpot) }
                                    )
                                }
                                nearbyForeignSpot?.let { nearSpot ->
                                    ForeignVenuePromptPill(
                                        spot = nearSpot,
                                        discovered = nearSpot.id in discoveredForeignSpots,
                                        onEnter = { viewModel.openForeignSpotInteraction(nearSpot) }
                                    )
                                }
                                vehiclePrompt?.let { prompt ->
                                    VehicleProximityPill(
                                        prompt = prompt,
                                        onBoard = viewModel::boardVehicleById
                                    )
                                }
                            }
                        }
                    } else {
                        SimsDrawerPanel(
                            tab = activeDrawer,
                            profile = profile,
                            simMood = simMood,
                            simNpcs = simNpcs,
                            inventory = inventory,
                            onClose = viewModel::closeDrawer,
                            onGoHome = viewModel::goHome,
                            onSelectCareer = viewModel::selectCareer,
                            onGoToWork = viewModel::goToWork,
                            onSelectSimForPie = { sim ->
                                viewModel.onRayPick(com.example.ui.gl.RayPickResult.PickedSim(sim))
                            },
                            onChatWithSim = viewModel::openNpcChat,
                            onHaveChild = { sim ->
                                viewModel.interactWithNpc(sim, SimInteraction.HAVE_CHILD)
                            },
                            onUseInventoryItem = viewModel::useInventoryItem,
                            onOpenWritingDesk = { viewModel.openWritingDesk(com.example.data.model.VenueId.STUDIO, null) },
                            onOpenPublishing = { viewModel.openPanel(ActivePanel.PUBLISHING) },
                            onOpenCourthouse = viewModel::openCourthouse,
                            onOpenPolitics = { viewModel.openPolitics(0) },
                            onOpenExpansion = { viewModel.openPanel(ActivePanel.EXPANSION) },
                            onSignPrenup = viewModel::signPrenupAgreement,
                            onUpgradeHomeTier = viewModel::upgradeHomeTier,
                            satietyShieldTicks = satietyShieldTicks,
                            energyShieldTicks = energyShieldTicks
                        )
                    }

                    SimsBottomControlBar(
                        profile = profile,
                        simMood = simMood,
                        simDay = simDay,
                        simMinuteOfDay = simMinuteOfDay,
                        simSpeed = simSpeed,
                        cameraMode = cameraMode,
                        activeActionLabel = activeActionLabel,
                        activeDrawer = activeDrawer,
                        onToggleDrawer = viewModel::toggleDrawer,
                        onCycleSpeed = viewModel::cycleSimSpeed,
                        onCycleCameraMode = viewModel::cycleCameraMode
                    )
                }
            }

            // World Ray-Picked Pie Action Card
            worldTapTarget?.let { target ->
                SimsPieActionCard(
                    target = target,
                    profile = profile,
                    onDismiss = viewModel::dismissTapTarget,
                    onUseFurniture = viewModel::useFurniture,
                    onUseFurnitureWithSpouse = viewModel::useFurnitureWithSpouse,
                    onEditFurnitureInBuild = { item -> viewModel.enterBuildMode(item.id) },
                    onStoreFurniture = viewModel::storeFurnitureToInventory,
                    onSimInteraction = viewModel::interactWithNpc,
                    onVenueInteract = viewModel::walkToVenueAndUse,
                    onPetCat = viewModel::petCat,
                    onBoardVehicle = { vehicle -> viewModel.boardVehicleById(vehicle.id) },
                    onSwimInPool = viewModel::swimInPool,
                    onChatOnlinePlayer = viewModel::interactWithOnlinePlayerChat,
                    onBuyCoffeeOnlinePlayer = viewModel::buyCoffeeFor,
                    onVisitOnlinePlayerHome = viewModel::visitOnlinePlayerHome,
                    onAddFriendOnlinePlayer = viewModel::sendFriendRequest,
                    onChatPolitician = viewModel::chatWithPolitician,
                    onDebatePolitician = viewModel::debateWithPolitician,
                    onEndorsePolitician = viewModel::askPoliticianEndorsement,
                    onOpenPolitics = { viewModel.openPolitics(0) },
                    activeSpecialDay = activeSpecialDay,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                )
            }

            if (isSleeping) {
                SleepNightAtmosphereOverlay(modifier = Modifier.fillMaxSize())
            }

            if (showExpandedMiniMap) {
                ExpandedMiniMapDialog(
                    dockedFerryRoute = dockedFerryRoute,
                    dockedForeignRoute = dockedForeignRoute,
                    playerX = playerX,
                    playerZ = playerZ,
                    playerFacing = playerFacing,
                    simNpcs = simNpcs,
                    onlinePlayers = onlinePlayers,
                    discoveredSpotIds = discoveredFerrySpots,
                    discoveredForeignSpotIds = discoveredForeignSpots,
                    timeSec = worldTime,
                    onClose = viewModel::closeExpandedMiniMap,
                    onWalkToFerrySpot = viewModel::walkToFerrySpot,
                    onTravelToFerryRoute = viewModel::travelToDistrictFromMiniMap,
                    onWalkToForeignSpot = viewModel::walkToForeignSpot,
                    onTravelToForeignRoute = viewModel::travelToForeignFromMiniMap,
                    onWalkToModaVenue = viewModel::walkToModaVenueFromMiniMap
                )
            }

            VehicleHubHost(
                viewModel = viewModel,
                money = profile.money,
                playerX = playerX,
                playerZ = playerZ,
                timeMood = timeMood
            )

            HomeWorkHubHost(
                viewModel = viewModel,
                profile = profile,
                simDay = simDay,
                simMinuteOfDay = simMinuteOfDay
            )

            activeFerryVenueSpot?.let { venueSpot ->
                FerryVenueSheet(
                    spot = venueSpot,
                    playerMoney = profile.money,
                    discovered = venueSpot.id in discoveredFerrySpots,
                    onClose = viewModel::closeFerrySpotSheet,
                    onPrimaryAction = { viewModel.performFerrySpotAction(venueSpot, secondary = false) },
                    onSecondaryAction = { viewModel.performFerrySpotAction(venueSpot, secondary = true) },
                    onEnterInterior = { viewModel.enterFerrySpotInterior(venueSpot) }
                )
            }

            activeForeignVenueSpot?.let { foreignSpot ->
                ForeignVenueSheet(
                    spot = foreignSpot,
                    playerMoney = profile.money,
                    discovered = foreignSpot.id in discoveredForeignSpots,
                    onClose = viewModel::closeForeignSpotSheet,
                    onPrimaryAction = { viewModel.performForeignSpotAction(foreignSpot, secondary = false) },
                    onSecondaryAction = { viewModel.performForeignSpotAction(foreignSpot, secondary = true) },
                    onEnterInterior = { viewModel.enterForeignSpotInterior(foreignSpot) }
                )
            }

            activeBakkalShop?.let { shop ->
                val loyalty = shop.shopkeeper?.let { shopkeeperLoyalty[it.id] ?: 0 } ?: 0
                BakkalShopSheet(
                    shop = shop,
                    playerMoney = profile.money,
                    loyaltyPoints = loyalty,
                    minuteOfDay = simMinuteOfDay,
                    purchasedTodayCounts = shopPurchasedToday[shop.shopId].orEmpty(),
                    cartQuantities = cartQuantities,
                    lastReceipt = lastShoppingReceipt,
                    onClose = viewModel::closeBakkalShop,
                    onBuyConsume = { product -> viewModel.buyShopProduct(product, consumeNow = true) },
                    onAddToCart = viewModel::addToCart,
                    onRemoveFromCart = viewModel::removeFromCart,
                    onCheckoutCart = viewModel::checkoutCart,
                    onClearReceipt = viewModel::clearShoppingReceipt
                )
            }

            selectedShopkeeper?.let { keeper ->
                ShopkeeperCard(
                    shopkeeper = keeper,
                    loyaltyPoints = shopkeeperLoyalty[keeper.id] ?: 0,
                    treatClaimed = keeper.id in claimedShopkeeperTreats,
                    onClose = viewModel::closeShopkeeperCard,
                    onOpenCounter = { viewModel.openShopFromShopkeeper(keeper) },
                    onChat = { viewModel.chatWithShopkeeper(keeper) },
                    onClaimTreat = { viewModel.claimShopkeeperTreat(keeper) }
                )
            }

            selectedResident?.let { resident ->
                ResidentInteractionCard(
                    resident = resident,
                    onClose = viewModel::closeResidentCard,
                    onGreet = { viewModel.greetResident(resident) },
                    onAskTip = { viewModel.askResidentTip(resident) },
                    onGoToShop = viewModel::visitResidentShop
                )
            }

            activeNpcChat?.let { sim ->
                NpcChatSheet(
                    sim = sim,
                    profile = profile,
                    onClose = viewModel::closeNpcChat,
                    onTopicSelected = { topicKey, cost ->
                        viewModel.conductNpcChatTopic(topicKey, cost)
                    }
                )
            }

            activeWorkShiftEvent?.let { event ->
                WorkShiftDecisionDialog(
                    event = event,
                    workStreak = workStreak,
                    onSelectChoice = viewModel::resolveWorkShiftEvent,
                    onDismiss = viewModel::dismissWorkShiftEvent
                )
            }

            val currentActivity = activeHomeActivity
            if (currentActivity != null) {
                ActiveHomeActivityCard(
                    activity = currentActivity,
                    onCancel = viewModel::wakeUp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 112.dp)
                )
            } else if (isSleeping) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 120.dp)
                ) {
                    Surface(
                        onClick = viewModel::wakeUp,
                        shape = RoundedCornerShape(50),
                        color = Terracotta,
                        border = BorderStroke(1.5.dp, BrassGold),
                        shadowElevation = 8.dp,
                        modifier = Modifier.testTag("wake_up_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Face, contentDescription = null, tint = ParchmentLight, modifier = Modifier.size(20.dp))
                            Text("Uyan / Yataktan Kalk", style = MaterialTheme.typography.titleMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            val pendingIncome by viewModel.pendingBulkIncome.collectAsStateWithLifecycle()
            if (activePanel == ActivePanel.NONE && activeVehicleSession == null && pendingIncome > 0L) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 120.dp)
                ) {
                    Surface(
                        onClick = viewModel::collectAllPendingIncome,
                        shape = RoundedCornerShape(50),
                        color = BrassGold,
                        border = BorderStroke(1.5.dp, InkNavy),
                        shadowElevation = 8.dp,
                        modifier = Modifier.testTag("fab_collect_all_income")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Business, contentDescription = null, tint = InkNavy, modifier = Modifier.size(20.dp))
                            Text("Hepsini Topla (₺$pendingIncome)", style = MaterialTheme.typography.labelLarge, color = InkNavy, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Toast notification
        AnimatedVisibility(
            visible = toast != null && activePanel == ActivePanel.NONE,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 118.dp, start = 20.dp, end = 20.dp)
        ) {
            toast?.let { t ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = parseHexColor(t.accentHex, InkNavy).copy(alpha = 0.94f),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = t.text,
                        color = ParchmentLight,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // Optional Deep Overlay Panels (Writing Desk, Publishing, Social, Showcase, Jeweler)
        when (activePanel) {
            ActivePanel.WRITING_DESK -> {
                activeManuscript?.let { ms ->
                    WritingDeskOverlay(
                        venue = activeDeskVenue,
                        manuscript = ms,
                        backgroundBonus = viewModel.backgroundQualityBonus(profile.background),
                        onTypingPulse = { },
                        onSaveText = viewModel::saveManuscriptText,
                        onStandUp = viewModel::standUpFromDesk,
                        onOpenPublishing = { viewModel.openPanel(ActivePanel.PUBLISHING) },
                        moodBonusPct = moodBonusPct,
                        moodBonusLabel = moodBonusLabel
                    )
                }
            }
            ActivePanel.PUBLISHING -> {
                PublishingSheet(
                    money = profile.money,
                    manuscripts = manuscripts,
                    initialTab = 0,
                    onClose = viewModel::closePanel,
                    onCreateDraft = viewModel::createNewDraft,
                    onOpenWritingDesk = { ms -> viewModel.openWritingDesk(activeDeskVenue, ms) },
                    onSubmitToPublisher = viewModel::submitToPublisher,
                    onStartSelfPublish = viewModel::startSelfPublish,
                    onAdvanceStage = viewModel::advanceManuscriptStage,
                    onFastForwardStage = viewModel::fastForwardManuscriptStage,
                    onCompleteRevision = viewModel::completeManuscriptRevision,
                    onHostSigning = viewModel::hostBookSigningEvent,
                    onCollectRoyalty = viewModel::collectRoyaltyPayout,
                    onOrderReprint = viewModel::orderReprint,
                    onSignAuthor = viewModel::signAuthor
                )
            }
            ActivePanel.SOCIAL -> {
                SocialSheet(
                    profile = profile,
                    onlinePlayers = onlinePlayers,
                    chatMessages = chatMessages,
                    socialEvents = socialEvents,
                    isCloudConnected = viewModel.isCloudConnected,
                    lanEndpoint = lanEndpoint,
                    lanPeerCount = lanPeerCount,
                    onConnectManualPeer = viewModel::connectManualLanPeer,
                    onClose = viewModel::closePanel,
                    onSendChat = viewModel::sendChat,
                    onSendFriendRequest = viewModel::sendFriendRequest,
                    onSendFriendRequestByCode = viewModel::sendFriendRequestByCode,
                    onBuyCoffee = viewModel::buyCoffeeFor,
                    onSendMarriageProposal = viewModel::sendMarriageProposal,
                    onRespondEvent = viewModel::respondToSocialEvent,
                    onMeetPlayer = viewModel::meetOnlinePlayer,
                    onVisitHome = viewModel::visitOnlinePlayerHome,
                    onSendMeetupInvite = viewModel::sendMeetupInvite
                )
            }
            ActivePanel.SHOWCASE -> {
                val ownedBookIds = remember(inventory) {
                    inventory.asSequence()
                        .filter { it.refKey.startsWith("book_") }
                        .map { it.refKey.removePrefix("book_") }
                        .toSet()
                }
                ShowcaseSheet(
                    books = showcaseBooks,
                    currentUserId = profile.userId,
                    money = profile.money,
                    ownedBookIds = ownedBookIds,
                    onBuyBook = viewModel::buyShowcaseBook,
                    onReadBook = viewModel::readShowcaseBook,
                    onPromoteBook = viewModel::promoteMyShowcaseBook,
                    onOpenLibraryDesk = {
                        viewModel.openWritingDesk(com.example.data.model.VenueId.LIBRARY, null)
                    },
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.WORLD_MAP -> {
                IstanbulDistrictMapSheet(
                    venues = DistrictVenue.entries,
                    money = profile.money,
                    onClose = viewModel::closePanel,
                    onWalkTo = { venue ->
                        viewModel.closePanel()
                        viewModel.walkToVenueAndUse(venue)
                    },
                    onFastTravel = { venue ->
                        viewModel.closePanel()
                        viewModel.travelToVenue(venue)
                    }
                )
            }
            ActivePanel.PUBLISHER_MEETING -> {
                publisherMeeting?.let { meeting ->
                    PublisherMeetingSheet(
                        meeting = meeting,
                        manuscripts = manuscripts,
                        writerName = profile.penName.ifBlank { profile.fullName },
                        onClose = viewModel::closePanel,
                        onSelectManuscript = viewModel::selectMeetingManuscript,
                        onSelectContractYears = viewModel::selectMeetingContractYears,
                        onAnswerChoice = viewModel::answerMeetingChoice,
                        onAcceptRevision = viewModel::acceptRevisionOffer,
                        onFinalizeDeal = viewModel::finalizePublisherDeal,
                        onOpenWritingDesk = { viewModel.openWritingDesk(activeDeskVenue, null) }
                    )
                }
            }
            ActivePanel.COURTHOUSE -> {
                courthouseSession?.let { session ->
                    CourthouseSheet(
                        profile = profile,
                        session = session,
                        onClose = viewModel::closePanel,
                        onSelectCase = viewModel::selectCourtCase,
                        onAdvanceStage = viewModel::advanceTrialStage,
                        onInspectEvidence = viewModel::inspectCourtEvidence,
                        onAskQuestion = viewModel::askWitnessQuestion,
                        onHireLawyer = viewModel::hireCourtLawyer,
                        onSubmitVerdict = viewModel::submitCourtVerdict,
                        onNextCase = viewModel::nextCourtCase,
                        onSignPrenup = viewModel::signPrenupAgreement
                    )
                }
            }
            ActivePanel.HOSPITAL -> {
                HospitalSheet(
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onTreatStandard = { viewModel.treatAtHospital(false) },
                    onTreatVip = { viewModel.treatAtHospital(true) }
                )
            }
            ActivePanel.PHARMACY -> {
                PharmacySheet(
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onBuyItem = viewModel::buyPharmacyItem
                )
            }
            ActivePanel.CINEMA -> {
                CinemaSheet(
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onWatchMovie = viewModel::watchCinemaMovie
                )
            }
            ActivePanel.VISUAL_NOVEL -> {
                VisualNovelSheet(
                    state = visualNovelState,
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onSelectStory = viewModel::selectVnStory,
                    onChooseOption = viewModel::chooseVnOption,
                    onRestart = viewModel::resetVnStory
                )
            }
            ActivePanel.EXPANSION -> {
                val gameSeason by viewModel.gameSeason.collectAsStateWithLifecycle()
                val ownedRealEstate by viewModel.ownedRealEstate.collectAsStateWithLifecycle()
                val ownedVehicles by viewModel.ownedVehicles.collectAsStateWithLifecycle()
                val ownedBusinesses by viewModel.ownedBusinesses.collectAsStateWithLifecycle()
                val pendingIncome by viewModel.pendingBulkIncome.collectAsStateWithLifecycle()
                val homeBills by viewModel.homeBills.collectAsStateWithLifecycle()
                val creditScore by viewModel.creditScore.collectAsStateWithLifecycle()
                val tenantLeases by viewModel.tenantLeases.collectAsStateWithLifecycle()
                ExpansionSheet(
                    viewModel = viewModel,
                    season = gameSeason,
                    ownedRealEstate = ownedRealEstate,
                    ownedVehicles = ownedVehicles,
                    ownedBusinesses = ownedBusinesses,
                    pendingIncome = pendingIncome,
                    playerMoney = profile.money,
                    playerEnergy = profile.energy,
                    bills = homeBills,
                    creditScore = creditScore,
                    tenantLeases = tenantLeases,
                    shopkeeperLoyalty = shopkeeperLoyalty,
                    workStreak = workStreak,
                    currentHomeRegionId = profile.homeRegionId,
                    onOpenCourthouse = viewModel::openCourthouse,
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.CHARACTER_STUDIO -> {
                CharacterCreatorScreen(
                    currentUserId = profile.userId,
                    initialDisplayName = profile.fullName,
                    isSaving = isSavingCharacter,
                    errorText = creatorError,
                    onCreateProfile = viewModel::saveEditedCharacter,
                    editingProfile = profile,
                    isEditMode = true,
                    savedCharacters = savedCharacters,
                    onCancelEdit = viewModel::closePanel,
                    onSwitchCharacter = viewModel::switchCharacterSlot,
                    onCreateNewSlot = viewModel::createNewCharacterSlot,
                    onDeleteCharacterSlot = viewModel::deleteCharacterSlot
                )
            }
            ActivePanel.SPECIAL_DAYS -> {
                val dayKey = "${activeSpecialDay.name}_$simDay"
                SpecialDaysSheet(
                    activeDay = activeSpecialDay,
                    selectedOverride = specialDayOverride,
                    giftClaimed = dayKey in claimedSpecialDayGifts,
                    treatDoneToday = dayKey in treatedSpecialDayKeys,
                    simDay = simDay,
                    onSelectOverride = viewModel::selectSpecialDayOverride,
                    onClaimGift = viewModel::claimSpecialDayGift,
                    onPerformTreat = viewModel::performSpecialDayTreat,
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.TRAIN_TICKET -> {
                TrainTicketSheet(
                    profile = profile,
                    onSelectRoute = viewModel::boardExpressTrain,
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.FOREIGN_PUBLISHER -> {
                val activeRoute = activeVehicleSession?.trainRoute
                    ?: dockedForeignRoute
                    ?: InternationalTrainRoute.SOFIA_BUCHAREST
                ForeignPublisherSheet(
                    route = activeRoute,
                    profile = profile,
                    manuscripts = manuscripts,
                    onSignTranslation = viewModel::signForeignTranslationContract,
                    onOpenDirectPitch = { viewModel.openForeignPublisherMeeting(activeRoute) },
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.POLITICS -> {
                PoliticsSheet(
                    profile = profile,
                    politicsState = politicsState,
                    initialTab = politicsInitialTab,
                    simDay = simDay,
                    onClose = viewModel::closePanel,
                    onSwitchToPoliticianCareer = viewModel::switchToPoliticianCareer,
                    onSelectPledge = viewModel::selectCampaignPledge,
                    onHoldRally = viewModel::holdCampaignRally,
                    onRunElection = viewModel::runMayorElection,
                    onBroadcastCampaign = viewModel::broadcastCampaignAnnouncement,
                    onTogglePolicy = viewModel::toggleCityPolicy,
                    onCertifyPolicyAtCourthouse = viewModel::certifyPolicyAtCourthouse,
                    onOpenCourthouse = viewModel::openCourthouse,
                    onChatPolitician = viewModel::chatWithPolitician,
                    onDebatePolitician = viewModel::debateWithPolitician,
                    onEndorsePolitician = viewModel::askPoliticianEndorsement,
                    onVoteReferendum = viewModel::castReferendumVote,
                    onSignSisterCity = viewModel::signSisterCityPact
                )
            }
            ActivePanel.JEWELER -> Unit
            ActivePanel.NONE -> Unit
        }

        if (activeCafeMenu) {
            val cafe = activeInterior
            CafeMenuSheet(
                cafeTitle = cafe?.title ?: "Moda Kafe & Sahir Kıraathanesi",
                cafeSubtitle = "Taze demleme kahveler, kruvasanlar ve barista sohbeti",
                playerMoney = profile.money,
                menuItems = CAFE_MENU_ITEMS,
                onClose = viewModel::closeCafeMenu,
                onOrderCoffee = viewModel::orderCafeCoffee,
                onChatBarista = viewModel::chatWithBarista
            )
        }

        val activeKitchenFurn by viewModel.activeKitchenFurniture.collectAsStateWithLifecycle()
        if (activeKitchenFurn != null) {
            val kind = activeKitchenFurn!!.kind
            val recipes = if (kind == FurnitureKind.STOVE) {
                listOf(
                    HomeRecipe("s_sarma", "Zeytinyağlı Yaprak Sarması", "Geleneksel ev yapımı nefis sarma tabağı", "🫓", "#5A9E6F", 52, 18, 20, 4.0f, true),
                    HomeRecipe("s_manti", "Anadolu Mantısı (Sarımsaklı Yoğurtlu)", "Bol soslu ve tereyağlı ev mantısı", "🫕", "#D9777F", 68, 24, 22, 4.5f, true),
                    HomeRecipe("s_imam", "İmam Bayıldı & Pilav", "Köz patlıcan ve zeytinyağlı harika lezzet", "🍆", "#7B52AE", 58, 20, 20, 4.2f, true),
                    HomeRecipe("s_coffee", "Demleme Türk Kahvesi & Lokum", "Köpüklü Türk kahvesi ve mis kokulu lokum", "☕", "#C99A4E", 15, 38, 28, 2.6f, true),
                    HomeRecipe("s_fasulye", "İspir Fasulyesi & Pirinç Pilavı", "Dumanı üstünde taze geleneksel ev yemeği", "🍲", "#D67D3E", 60, 22, 18, 4.0f, true)
                )
            } else {
                listOf(
                    HomeRecipe("f_ayran", "Ev Yapımı Yayık Ayranı & Zeytin", "Ferahlatıcı soğuk ayran ve zeytin tabağı", "🥛", "#4F93A8", 22, 18, 5, 2.2f, false),
                    HomeRecipe("f_cheese", "Moda Peyniri & Çıtır Ekmek", "Ezine peyniri, domates ve kızarmış ekmek", "🧀", "#F0B865", 35, 12, 8, 2.8f, false),
                    HomeRecipe("f_cake", "Kadıköy Pastanesi Dilim Pasta", "Çikolatalı nefis ev pastası", "🍰", "#D9777F", 30, 22, 16, 3.0f, false),
                    HomeRecipe("f_salad", "Zeytinyağlı Akdeniz Salatası", "Taze yeşillikler, zeytinyağı ve limon", "🥗", "#5A9E6F", 28, 15, 12, 2.5f, false)
                )
            }
            HomeKitchenSheet(
                kind = kind,
                recipes = recipes,
                onClose = viewModel::closeKitchenSheet,
                onSelectRecipe = { recipe ->
                    viewModel.startCookingRecipe(recipe, activeKitchenFurn!!)
                }
            )
        }

        offlineSummary?.let { summary ->
            OfflineWelcomeDialog(summary = summary, onDismiss = viewModel::dismissOfflineSummary)
        }

        foreignStopPrompt?.let { stopPrompt ->
            val activeDraftTitle = remember(manuscripts) {
                manuscripts.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }?.title
            }
            ForeignStopPromptDialog(
                prompt = stopPrompt,
                profile = profile,
                activeDraftTitle = activeDraftTitle,
                onSelectTheme = viewModel::completeForeignLandmarkObservation,
                onCafeAction = viewModel::completeForeignCafeStop,
                onDismiss = viewModel::dismissForeignStopPrompt
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = with(LocalDensity.current) { 28.dp.toPx() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(InkNavyDeep.copy(alpha = 0.56f))
            .border(1.5.dp, BrassGold.copy(alpha = 0.6f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knob + dragAmount
                        val len = hypot(next.x, next.y)
                        knob = if (len > maxRadius) next * (maxRadius / len) else next
                        onMove(knob.x / maxRadius, knob.y / maxRadius)
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                .size(40.dp)
                .clip(CircleShape)
                .background(ParchmentLight.copy(alpha = 0.94f))
                .border(2.dp, Terracotta, CircleShape)
        )
    }
}

@Composable
private fun SleepNightAtmosphereOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sleep_zzz")
    val drift1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "zzz1"
    )
    val drift2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, delayMillis = 800, easing = LinearEasing), RepeatMode.Restart),
        label = "zzz2"
    )
    val drift3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, delayMillis = 1600, easing = LinearEasing), RepeatMode.Restart),
        label = "zzz3"
    )

    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                colors = listOf(
                    Color(0x0D0A1024),
                    Color(0x450A1024),
                    Color(0x66060916)
                )
            )
        )
    ) {
        val particles = listOf(
            Triple(drift1, -18f, 22),
            Triple(drift2, 16f, 28),
            Triple(drift3, -4f, 18)
        )
        particles.forEach { (p, xOff, fontSp) ->
            Text(
                text = "Z",
                color = BrassGold,
                fontSize = fontSp.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = (xOff + p * 18f).dp, y = (-50f - p * 95f).dp)
                    .alpha((1f - p).coerceIn(0f, 1f) * 0.92f)
            )
        }
    }
}

@Composable
private fun ActiveHomeActivityCard(
    activity: ActiveHomeActivity,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (activity.kind) {
        FurnitureKind.BED -> Icons.Rounded.Bed
        FurnitureKind.SHOWER -> Icons.Rounded.Shower
        FurnitureKind.BATHTUB -> Icons.Rounded.Bathtub
        FurnitureKind.STOVE -> Icons.Rounded.Restaurant
        FurnitureKind.DINING_TABLE -> Icons.Rounded.LocalDining
        FurnitureKind.FRIDGE -> Icons.Rounded.Kitchen
        FurnitureKind.ESPRESSO -> Icons.Rounded.LocalCafe
        FurnitureKind.TOILET -> Icons.Rounded.Wash
        FurnitureKind.SOFA -> Icons.Rounded.Chair
        FurnitureKind.TV_UNIT -> Icons.Rounded.Tv
        FurnitureKind.BOOKCASE -> Icons.Rounded.MenuBook
        FurnitureKind.EASEL -> Icons.Rounded.Brush
        FurnitureKind.PIANO -> Icons.Rounded.MusicNote
        FurnitureKind.CRIB -> Icons.Rounded.ChildCare
        FurnitureKind.PLANT -> Icons.Rounded.Spa
        else -> Icons.Rounded.AutoAwesome
    }
    val accentCol = when (activity.kind) {
        FurnitureKind.BED -> BrassGold
        FurnitureKind.SHOWER, FurnitureKind.BATHTUB, FurnitureKind.TOILET -> Color(0xFF6BC5D2)
        FurnitureKind.STOVE, FurnitureKind.DINING_TABLE, FurnitureKind.FRIDGE -> Color(0xFFF0B865)
        else -> Color(0xFF7FD18B)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = InkNavyDeep.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, accentCol.copy(alpha = 0.78f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth()
            .testTag("active_home_activity_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentCol.copy(alpha = 0.2f))
                ) {
                    Icon(icon, contentDescription = null, tint = accentCol, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentLight,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${activity.needLabel}: %${activity.currentValue}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accentCol,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (activity.isSleepSpeedBoosted) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrassGold.copy(alpha = 0.2f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Rounded.FastForward, contentDescription = null, tint = BrassGold, modifier = Modifier.size(12.dp))
                                    Text("Hızlı Zaman", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accentCol.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ParchmentLight),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag(if (activity.kind == FurnitureKind.BED) "wake_up_button" else "cancel_activity_button")
                ) {
                    Icon(
                        if (activity.kind == FurnitureKind.BED) Icons.Rounded.Face else Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (activity.kind == FurnitureKind.BED) "Uyan" else "Kalk", fontWeight = FontWeight.Bold)
                }
            }
            LinearProgressIndicator(
                progress = { activity.progress },
                color = accentCol,
                trackColor = ParchmentLight.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

