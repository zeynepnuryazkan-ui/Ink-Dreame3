package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.remote.LanMultiplayerManager
import com.example.data.model.CameraMode
import com.example.data.model.ChatMessage
import com.example.data.model.DistrictVenue
import com.example.data.model.EditorPersonality
import com.example.data.model.FurnitureKind
import com.example.data.model.GameToast
import com.example.data.model.GameSeason
import com.example.data.model.RealEstateType
import com.example.data.model.LuxuryVehicleType
import com.example.data.model.ROAD_VEHICLE_SPECS
import com.example.data.model.TrafficDensity
import com.example.data.model.TransitCalculator
import com.example.data.model.TransitStop
import com.example.data.model.VehicleRideMode
import com.example.data.model.BusinessIndustry
import com.example.data.model.MeetingChoice
import com.example.data.model.MeetingDialogueLine
import com.example.data.model.MeetingStep
import com.example.data.model.HOME_GRID_COLS
import com.example.data.model.HOME_GRID_ROWS
import com.example.data.model.HOME_LOT_CENTER_X
import com.example.data.model.HOME_LOT_CENTER_Z
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.InventoryCategory
import com.example.data.model.InventoryItem
import com.example.data.model.LiteraryBackground
import com.example.data.model.Manuscript
import com.example.data.model.OfflineSummary
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.PublisherHouse
import com.example.data.model.PublisherMode
import com.example.data.model.PublishingStage
import com.example.data.model.RingOption
import com.example.data.model.RoomPreset
import com.example.data.model.RoutineActivity
import com.example.data.model.SavedCharacter
import com.example.data.model.ShowcaseBook
import com.example.data.model.SignableAuthor
import com.example.data.model.SimAspiration
import com.example.data.model.SimCareer
import com.example.data.model.SimNpcState
import com.example.data.model.SimRole
import com.example.data.model.SimSpeed
import com.example.data.model.SimTrait
import com.example.data.model.SocialEvent
import com.example.data.model.StreetCatState
import com.example.data.model.TURKISH_PUBLISHERS
import com.example.data.model.TimeMood
import com.example.data.model.ActiveVehicleSession
import com.example.data.model.FerryPhase
import com.example.data.model.FerryRoute
import com.example.data.model.FerrySeatArea
import com.example.data.model.ForeignStopKind
import com.example.data.model.ForeignStopPrompt
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.TrainCarArea
import com.example.data.model.TrainPhase
import com.example.data.model.VehicleKind
import com.example.data.model.VehiclePrompt
import com.example.data.model.VehicleState
import com.example.data.model.PublisherMeetingState
import com.example.data.model.AppellateOutcome
import com.example.data.model.CourtCase
import com.example.data.model.CourtCaseChoice
import com.example.data.model.CourtMinutesEntry
import com.example.data.model.CourthouseRole
import com.example.data.model.CourthouseSessionState
import com.example.data.model.FRONT_DOOR_X
import com.example.data.model.FRONT_PORCH_X
import com.example.data.model.FRONT_PORCH_Z
import com.example.data.model.FRONT_SIDEWALK_Z
import com.example.data.model.ISTANBUL_COURT_CASES
import com.example.data.model.JudicialRank
import com.example.data.model.POOL_CENTER_X
import com.example.data.model.POOL_CENTER_Z
import com.example.data.model.TrialStage
import com.example.data.model.WitnessQuestion
import com.example.data.model.buildDynamicCourtCases
import com.example.data.model.VISUAL_NOVEL_STORIES
import com.example.data.model.VenueId
import com.example.data.model.VisualNovelUiState
import com.example.data.model.VnChoice
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.WallVisibilityMode
import com.example.data.model.WeatherKind
import com.example.data.model.SpecialDayTheme
import com.example.data.model.WorldTapTarget
import com.example.data.model.computeSimMood
import com.example.data.model.computeWritingMoodBonus
import com.example.data.model.detectSpecialDayForDate
import com.example.data.model.doesLineCrossBox
import com.example.data.model.furnitureFrontSpot
import com.example.data.model.homeGridToWorld
import com.example.data.model.homeTierSpecFor
import com.example.data.model.HomeRecipe
import com.example.data.model.CommuteMethod
import com.example.data.model.HomeBreakdownKind
import com.example.data.model.HomeLifeState
import com.example.data.model.HomeWorkLifeCalculator
import com.example.data.model.HouseholdChore
import com.example.data.model.KitchenCookRecipe
import com.example.data.model.PantryIngredient
import com.example.data.model.WorkLifeState
import com.example.data.model.isInsideHouse
import com.example.data.model.ActiveBakkalShop
import com.example.data.model.FerryDistrictSpot
import com.example.data.model.FerryResidentSnapshot
import com.example.data.model.FerrySpotCategory
import com.example.data.model.ForeignDistrictSpot
import com.example.data.model.ShopProduct
import com.example.data.model.ShopkeeperSpec
import com.example.data.model.clampAndResolveFerryWalk
import com.example.data.model.clampAndResolveForeignWalk
import com.example.data.model.discountedShopPrice
import com.example.data.model.ferryDistrictBounds
import com.example.data.model.ferrySpotsForRoute
import com.example.data.model.findNearestFerrySpot
import com.example.data.model.findNearestForeignSpot
import com.example.data.model.foreignSpotsForRoute
import com.example.data.model.groceryProductsForFerrySpot
import com.example.data.model.modaBakkalProducts
import com.example.data.model.modaShopkeeper
import com.example.data.model.HomeBillItem
import com.example.data.model.NEIGHBORHOOD_GIGS
import com.example.data.model.NeighborhoodGig
import com.example.data.model.TenantLeaseState
import com.example.data.model.TenantProfile
import com.example.data.model.WORK_SHIFT_EVENTS
import com.example.data.model.ActiveBuildingInterior
import com.example.data.model.CartLineItem
import com.example.data.model.CheckoutPaymentMethod
import com.example.data.model.INTERIOR_MAX_X
import com.example.data.model.INTERIOR_MAX_Z
import com.example.data.model.INTERIOR_MIN_X
import com.example.data.model.INTERIOR_MIN_Z
import com.example.data.model.INTERIOR_SPAWN_X
import com.example.data.model.INTERIOR_SPAWN_Z
import com.example.data.model.InteriorKind
import com.example.data.model.InteriorStation
import com.example.data.model.InteriorStationKind
import com.example.data.model.NeedsDecayContext
import com.example.data.model.ShopProductIcon
import com.example.data.model.ShoppingReceipt
import com.example.data.model.ALL_HOME_REGIONS
import com.example.data.model.HomeRegionSpec
import com.example.data.model.MeetupInviteMode
import com.example.data.model.PresenceWorldMeta
import com.example.data.model.RegionTransportKind
import com.example.data.model.buildInteriorForOnlinePlayerHome
import com.example.data.model.buildMeetupInviteVenueToken
import com.example.data.model.embedWorldMetaInAppearanceJson
import com.example.data.model.parseMeetupInviteVenueToken
import com.example.data.model.resolveActiveRegion
import com.example.data.model.resolveHomeRegion
import com.example.data.model.resolvedActiveRegion
import com.example.data.model.resolvedHomeRegion
import com.example.data.model.resolvedWorldMeta
import com.example.data.model.summarizeHomeFurnitureForPresence
import com.example.data.model.buildInteriorForFerrySpot
import com.example.data.model.buildInteriorForForeignSpot
import com.example.data.model.buildInteriorForModaVenue
import com.example.data.model.canEnterModaVenueInterior
import com.example.data.model.clampAndResolveInteriorWalk
import com.example.data.model.computeCartPricing
import com.example.data.model.computeNeedsDecay
import com.example.data.model.computeNeedsTickIntervalMs
import com.example.data.model.dailyStockLimitForProduct
import com.example.data.model.effectiveUnitShopPrice
import com.example.data.model.findNearestInteriorStation
import com.example.data.model.isEveningFreshnessDiscount
import com.example.data.model.WorkShiftEvent
import com.example.data.model.advanceTenantLeaseCycle
import com.example.data.model.applyMaintenanceToLease
import com.example.data.model.applyRentRaiseToLease
import com.example.data.model.buildCycleHomeBills
import com.example.data.model.computeTenantDailyRent
import com.example.data.model.createDefaultTenantLease
import com.example.data.model.productsForForeignShopkeeper
import com.example.data.model.shopkeeperForShopId
import com.example.data.model.shopkeeperLoyaltyTier
import com.example.data.model.workStreakBonusPct
import com.example.data.model.workStreakLabel
import com.example.data.model.resolveFurnitureCollision
import com.example.data.model.resolveWallCollision
import com.example.data.model.wallEdgeWorldCenter
import com.example.data.model.CampaignPledge
import com.example.data.model.CityPolicyId
import com.example.data.model.CivicPoliticsState
import com.example.data.model.CivicPressHeadline
import com.example.data.model.FICTIONAL_POLITICIANS
import com.example.data.model.FictionalPolitician
import com.example.data.model.adjustedPolicyBillAmount
import com.example.data.model.discountedPolicyGroceryPrice
import com.example.data.model.discountedTransportFare
import com.example.data.model.evaluateMayorElection
import com.example.data.model.policyRoyaltyMultiplier
import com.example.data.remote.CloudMultiplayerRepository
import com.example.data.remote.ExistingCloudAccountException
import com.example.data.remote.LanBookSale
import com.example.ui.panels.NpcDialogueTopicKey
import com.example.ui.audio.VehicleAudioPlayer
import com.example.ui.gl.ForeignPlazaSpot
import com.example.ui.gl.RayPickResult
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object NeedsCharacterCreation : ProfileUiState
    data class Ready(val profile: PlayerProfile) : ProfileUiState
    data class Error(
        val message: String,
        val requiresGoogleSignIn: Boolean = false,
        val canRetry: Boolean = true
    ) : ProfileUiState
}

sealed interface CloudGateState {
    data object Checking : CloudGateState
    data object Verified : CloudGateState
    data class OfflineFallback(val notice: String) : CloudGateState
    data class BlockedError(
        val message: String,
        val requiresGoogleSignIn: Boolean
    ) : CloudGateState
}

enum class ActivePanel {
    NONE,
    WRITING_DESK,
    PUBLISHING,
    SOCIAL,
    SHOWCASE,
    JEWELER,
    WORLD_MAP,
    PUBLISHER_MEETING,
    COURTHOUSE,
    HOSPITAL,
    PHARMACY,
    CINEMA,
    VISUAL_NOVEL,
    EXPANSION,
    CHARACTER_STUDIO,
    SPECIAL_DAYS,
    TRAIN_TICKET,
    FOREIGN_PUBLISHER,
    POLITICS
}

enum class HudDrawerTab(val label: String) {
    NONE(""),
    NEEDS("İhtiyaçlar"),
    CAREER("Kariyer"),
    RELATIONS("İlişkiler"),
    INVENTORY("Envanter"),
    BUILD("İnşa & Al")
}

enum class BuildTool(val label: String) {
    FURNITURE("Mobilya"),
    WALL_SOLID("Duvar"),
    WALL_DOOR("Kapı"),
    WALL_WINDOW("Pencere"),
    ROOM_PRESET("Hazır Oda"),
    BULLDOZE("Kaldır")
}

enum class SimInteraction(val label: String) {
    GREET("Selam Ver"),
    CHAT("Sohbet Et"),
    JOKE("Şaka Yap"),
    COMPLIMENT("İltifat Et"),
    FLIRT("Flört Et"),
    KISS("Öp"),
    MARRY("Evlen ♥"),
    HAVE_CHILD("Çocuk Sahibi Ol"),
    HOLIDAY_GREET("Bayramlaş / Kutla"),
    HOLIDAY_GIFT("Özel Hediye Ver")
}

data class ActiveHomeActivity(
    val furnitureId: String,
    val kind: FurnitureKind,
    val title: String,
    val needLabel: String,
    val needField: String,
    val secondaryNeedField: String? = null,
    val elapsedSec: Float = 0f,
    val durationSec: Float = 4f,
    val startValue: Int = 50,
    val targetValue: Int = 100,
    val currentValue: Int = 50,
    val secondaryStartValue: Int = 0,
    val secondaryTargetValue: Int = 0,
    val withSpouseName: String = "",
    val followUpDiningId: String? = null,
    val isEatingServedMeal: Boolean = false,
    val isSleepSpeedBoosted: Boolean = false
) {
    val progress: Float
        get() = if (durationSec <= 0f) 1f else (elapsedSec / durationSec).coerceIn(0f, 1f)
}

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModel(
    private val repository: LocalInkDreamsRepository,
    val currentUserId: String,
    initialCloudRepository: CloudMultiplayerRepository? = null,
    private val lanManager: LanMultiplayerManager? = null,
    private val isCloudAccount: Boolean = false
) : ViewModel() {

    private val TAG = "GameViewModel"

    private val _cloudRepositoryFlow = MutableStateFlow(initialCloudRepository)
    private val cloudRepository: CloudMultiplayerRepository?
        get() = _cloudRepositoryFlow.value

    val isCloudConnected: Boolean
        get() = cloudRepository != null

    val lanEndpoint: StateFlow<String> = lanManager?.localEndpoint ?: MutableStateFlow("")
    val lanPeerCount: StateFlow<Int> = lanManager?.connectedPeerCount ?: MutableStateFlow(0)

    private var isSigningOut = false
    private var cloudVerifiedWritable = !isCloudAccount
    private var lastCloudPresenceSyncMs = 0L
    private var lastCloudProfileSyncMs = 0L
    private var lastCloudPosX = Float.NaN
    private var lastCloudPosZ = Float.NaN
    private var lastLanPresenceSyncMs = 0L
    private var lastLanPosX = Float.NaN
    private var lastLanPosZ = Float.NaN
    private var cloudSyncJob: Job? = null
    private var cloudVerifyJob: Job? = null
    private var lastCloudEconomySyncMs = 0L
    private var lastCloudInventoryDigest = ""
    private var lastCloudFurnitureDigest = ""
    private var lastCloudWallsDigest = ""
    private val seenLanEventKeys = HashSet<String>()
    private val seenLanBookSaleKeys = HashSet<String>()
    private val seenCloudEventKeys = HashSet<String>()
    private val promotedBookCooldowns = HashMap<String, Long>()

    private val _cloudGateState = MutableStateFlow<CloudGateState>(
        if (isCloudAccount) CloudGateState.Checking else CloudGateState.Verified
    )
    val cloudGateState: StateFlow<CloudGateState> = _cloudGateState.asStateFlow()

    val profileState: StateFlow<ProfileUiState> = combine(
        repository.observeProfile(currentUserId),
        _cloudGateState
    ) { profile, gate ->
        when (gate) {
            is CloudGateState.Checking -> ProfileUiState.Loading
            is CloudGateState.BlockedError -> ProfileUiState.Error(
                message = gate.message,
                requiresGoogleSignIn = gate.requiresGoogleSignIn,
                canRetry = true
            )
            is CloudGateState.OfflineFallback, is CloudGateState.Verified -> {
                if (profile == null) {
                    if (isCloudAccount && gate is CloudGateState.OfflineFallback) {
                        ProfileUiState.Error(
                            message = gate.notice,
                            requiresGoogleSignIn = cloudRepository == null,
                            canRetry = true
                        )
                    } else {
                        ProfileUiState.NeedsCharacterCreation
                    }
                } else {
                    ProfileUiState.Ready(profile)
                }
            }
        }
    }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Profile flow error", error)
            emit(ProfileUiState.Error(error.message ?: "Profil yüklenemedi."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ProfileUiState.Loading)

    val homeFurniture: StateFlow<List<PlacedFurniture>> = repository.observeHomeFurniture(currentUserId)
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val homeWalls: StateFlow<List<HomeWallSegment>> = repository.observeHomeWalls(currentUserId)
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val simRelationships: StateFlow<List<SimNpcState>> = repository.observeSimRelationships(currentUserId)
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val inventoryItems: StateFlow<List<InventoryItem>> = repository.observeInventory(currentUserId)
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val manuscripts: StateFlow<List<Manuscript>> = repository.observeManuscripts(currentUserId)
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val savedCharacters: StateFlow<List<SavedCharacter>> = repository.observeSavedCharacters(currentUserId)
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val remotePlayersFlow = _cloudRepositoryFlow.flatMapLatest { cloud ->
        (cloud?.observeOnlinePlayers() ?: flowOf(emptyList()))
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Cloud presence stream warning", firestoreError ?: error)
                emit(emptyList())
            }
    }

    private val remoteChatFlow = _cloudRepositoryFlow.flatMapLatest { cloud ->
        (cloud?.observeChatMessages() ?: flowOf(emptyList()))
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Cloud chat stream warning", firestoreError ?: error)
                emit(emptyList())
            }
    }

    private val remoteShowcaseFlow = _cloudRepositoryFlow.flatMapLatest { cloud ->
        (cloud?.observeShowcaseBooks() ?: flowOf(emptyList()))
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Cloud showcase stream warning", firestoreError ?: error)
                emit(emptyList())
            }
    }

    private val remoteSocialEventsFlow = _cloudRepositoryFlow.flatMapLatest { cloud ->
        (cloud?.observeSocialEvents() ?: flowOf(emptyList()))
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Cloud social events stream warning", firestoreError ?: error)
                emit(emptyList())
            }
    }

    private val lanPlayersFlow = lanManager?.peerPresences ?: flowOf(emptyList())
    private val lanChatFlow = lanManager?.peerChatMessages ?: flowOf(emptyList())
    private val lanEventsFlow = lanManager?.peerSocialEvents ?: flowOf(emptyList())
    private val lanBooksFlow = lanManager?.peerShowcaseBooks ?: flowOf(emptyList())
    private val lanBookSalesFlow = lanManager?.peerBookSales ?: flowOf(emptyList())

    val onlinePlayers: StateFlow<List<PlayerPresence>> = combine(
        repository.observeOnlinePresence(),
        remotePlayersFlow,
        lanPlayersFlow
    ) { local, remote, lanPeers ->
        val merged = LinkedHashMap<String, PlayerPresence>()
        remote.forEach { if (it.userId.isNotBlank() && it.userId != currentUserId) merged[it.userId] = it }
        lanPeers.forEach { if (it.userId.isNotBlank() && it.userId != currentUserId && !merged.containsKey(it.userId)) merged[it.userId] = it }
        local.forEach { if (it.userId.isNotBlank() && it.userId != currentUserId && !merged.containsKey(it.userId)) merged[it.userId] = it }
        merged.values.toList()
    }
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = combine(
        repository.observeChatMessages(),
        remoteChatFlow,
        lanChatFlow
    ) { local, remote, lanChat ->
        val merged = LinkedHashMap<String, ChatMessage>()
        local.forEach { merged[it.id] = it }
        remote.forEach { merged[it.id] = it }
        lanChat.forEach { merged[it.id] = it }
        merged.values.sortedBy { it.createdAtMs }.takeLast(60)
    }
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val socialEvents: StateFlow<List<SocialEvent>> = combine(
        repository.observeSocialEvents(currentUserId),
        lanEventsFlow,
        remoteSocialEventsFlow
    ) { local, lanEvents, cloudEvents ->
        val merged = LinkedHashMap<String, SocialEvent>()
        local.forEach { merged[it.id] = it }
        lanEvents.forEach { ev ->
            val existing = merged[ev.id]
            if (existing == null || ev.updatedAtMs >= existing.updatedAtMs) {
                merged[ev.id] = ev
            }
        }
        cloudEvents.forEach { ev ->
            val existing = merged[ev.id]
            if (existing == null || ev.updatedAtMs >= existing.updatedAtMs) {
                merged[ev.id] = ev
            }
        }
        merged.values.sortedByDescending { it.updatedAtMs }
    }
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val showcaseBooks: StateFlow<List<ShowcaseBook>> = combine(
        repository.observeShowcaseBooks(),
        remoteShowcaseFlow,
        lanBooksFlow
    ) { local, remote, lanBooks ->
        val merged = LinkedHashMap<String, ShowcaseBook>()
        local.forEach { merged[it.id] = it }
        remote.forEach { book ->
            val existing = merged[book.id]
            if (existing == null || book.copiesSold >= existing.copiesSold || book.updatedAtMs >= existing.updatedAtMs) {
                merged[book.id] = book
            }
        }
        lanBooks.forEach { book ->
            val existing = merged[book.id]
            if (existing == null || book.copiesSold > existing.copiesSold || book.updatedAtMs > existing.updatedAtMs) {
                merged[book.id] = book
            }
        }
        merged.values.sortedByDescending { it.copiesSold }
    }
        .catch { e -> if (e is CancellationException) throw e; emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _isCreatingCharacter = MutableStateFlow(false)
    val isCreatingCharacter = _isCreatingCharacter.asStateFlow()

    private val _creatorError = MutableStateFlow<String?>(null)
    val creatorError = _creatorError.asStateFlow()

    // Live 3D Player Transform & Pose
    private val _playerX = MutableStateFlow(0f)
    val playerX = _playerX.asStateFlow()

    private val _playerZ = MutableStateFlow(5.5f)
    val playerZ = _playerZ.asStateFlow()

    private val _playerFacing = MutableStateFlow(0f)
    val playerFacing = _playerFacing.asStateFlow()

    private val _walkPhase = MutableStateFlow(0f)
    val walkPhase = _walkPhase.asStateFlow()

    private val _isMoving = MutableStateFlow(false)
    val isMoving = _isMoving.asStateFlow()

    private val _isSprinting = MutableStateFlow(false)
    val isSprinting = _isSprinting.asStateFlow()

    private val _isSeated = MutableStateFlow(false)
    val isSeated = _isSeated.asStateFlow()

    private val _isSleeping = MutableStateFlow(false)
    val isSleeping = _isSleeping.asStateFlow()

    private val _isBathing = MutableStateFlow(false)
    val isBathing = _isBathing.asStateFlow()

    private val _activeHomeActivity = MutableStateFlow<ActiveHomeActivity?>(null)
    val activeHomeActivity = _activeHomeActivity.asStateFlow()

    private val _activeActionLabel = MutableStateFlow<String?>(null)
    val activeActionLabel = _activeActionLabel.asStateFlow()

    private val _activeKitchenFurniture = MutableStateFlow<PlacedFurniture?>(null)
    val activeKitchenFurniture = _activeKitchenFurniture.asStateFlow()

    fun closeKitchenSheet() {
        _activeKitchenFurniture.value = null
    }

    fun startCookingRecipe(recipe: HomeRecipe, furniture: PlacedFurniture) {
        _activeKitchenFurniture.value = null
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val (standX, standZ) = furnitureFrontSpot(furniture)
        val fx = furniture.gridX.toFloat()
        val fz = furniture.gridZ.toFloat()

        _playerX.value = standX
        _playerZ.value = standZ
        _playerFacing.value = atan2(fx - standX, fz - standZ)

        _activeHomeActivity.value = ActiveHomeActivity(
            furnitureId = furniture.id,
            kind = furniture.kind,
            title = if (furniture.kind == FurnitureKind.STOVE) "${recipe.title} pişiyor..." else "${recipe.title} yeniyor...",
            needLabel = "Açlık",
            needField = "hunger",
            secondaryNeedField = "energy",
            durationSec = recipe.durationSec,
            startValue = profile.hunger,
            targetValue = (profile.hunger + recipe.hungerGain).coerceAtMost(100),
            currentValue = profile.hunger,
            secondaryStartValue = profile.energy,
            secondaryTargetValue = (profile.energy + recipe.energyGain).coerceAtMost(100)
        )
        _activeActionLabel.value = if (furniture.kind == FurnitureKind.STOVE) "Yemek Pişiriyor" else "Atıştırıyor"
    }

    // 3D Camera (Isometric / TPS / CloseUp + 360° Yaw + Pitch + Zoom)
    private val _cameraMode = MutableStateFlow(CameraMode.ISOMETRIC)
    val cameraMode = _cameraMode.asStateFlow()

    private val _cameraYaw = MutableStateFlow(0.45f)
    val cameraYaw = _cameraYaw.asStateFlow()

    private val _cameraPitchOffset = MutableStateFlow(0f)
    val cameraPitchOffset = _cameraPitchOffset.asStateFlow()

    private val _cameraZoom = MutableStateFlow(1.0f)
    val cameraZoom = _cameraZoom.asStateFlow()

    private val _wallVisibility = MutableStateFlow(WallVisibilityMode.CUTAWAY)
    val wallVisibility = _wallVisibility.asStateFlow()

    // Sim Clock & World Time
    private val _worldTime = MutableStateFlow(0f)
    val worldTime = _worldTime.asStateFlow()

    private val _simDay = MutableStateFlow(1)
    val simDay = _simDay.asStateFlow()

    private val _simMinuteOfDay = MutableStateFlow(9 * 60 + 30)
    val simMinuteOfDay = _simMinuteOfDay.asStateFlow()

    private val _timeMood = MutableStateFlow(TimeMood.MORNING)
    val timeMood = _timeMood.asStateFlow()

    private val _weatherKind = MutableStateFlow(WeatherKind.CLEAR)
    val weatherKind = _weatherKind.asStateFlow()

    private val _openDoorIds = MutableStateFlow<Set<String>>(emptySet())
    val openDoorIds = _openDoorIds.asStateFlow()

    private val _simSpeed = MutableStateFlow(SimSpeed.NORMAL)
    val simSpeed = _simSpeed.asStateFlow()

    // Autonomous Live NPC Positions (cloned and animated smoothly each frame)
    private val _liveNpcs = MutableStateFlow<List<SimNpcState>>(emptyList())
    val liveNpcs = _liveNpcs.asStateFlow()

    // Roaming 3D Istanbul Street Cats
    private val _liveCats = MutableStateFlow(
        listOf(
            StreetCatState("cat_tarçın", "Tarçın", "#D88A42", -15.0f, -11.2f),
            StreetCatState("cat_pamuk", "Pamuk", "#F3EFE8", -17.5f, 12.2f),
            StreetCatState("cat_duman", "Duman", "#6C727A", -2.2f, 6.8f),
            StreetCatState("cat_zeytin", "Zeytin", "#26282C", 1.8f, 18.2f)
        )
    )
    val liveCats = _liveCats.asStateFlow()

    // Publisher Boardroom Meeting & Royalty Negotiation State
    private val _publisherMeeting = MutableStateFlow<PublisherMeetingState?>(null)
    val publisherMeeting = _publisherMeeting.asStateFlow()

    // Sims 4 Bottom HUD Drawer & Build Mode States
    private val _activeDrawer = MutableStateFlow(HudDrawerTab.NONE)
    val activeDrawer = _activeDrawer.asStateFlow()

    private val _isBuildMode = MutableStateFlow(false)
    val isBuildMode = _isBuildMode.asStateFlow()

    private val _buildTool = MutableStateFlow(BuildTool.FURNITURE)
    val buildTool = _buildTool.asStateFlow()

    private val _selectedBuildKind = MutableStateFlow(FurnitureKind.SOFA)
    val selectedBuildKind = _selectedBuildKind.asStateFlow()

    private val _selectedRoomPreset = MutableStateFlow(RoomPreset.BEDROOM)
    val selectedRoomPreset = _selectedRoomPreset.asStateFlow()

    private val _buildRotation = MutableStateFlow(0)
    val buildRotation = _buildRotation.asStateFlow()

    private val _selectedFurnitureId = MutableStateFlow<String?>(null)
    val selectedFurnitureId = _selectedFurnitureId.asStateFlow()

    private val _movingFurnitureId = MutableStateFlow<String?>(null)
    val movingFurnitureId = _movingFurnitureId.asStateFlow()

    private val _pendingInventoryPlace = MutableStateFlow<InventoryItem?>(null)
    val pendingInventoryPlace = _pendingInventoryPlace.asStateFlow()

    // Interactive World Popups & Panels
    private val _worldTapTarget = MutableStateFlow<WorldTapTarget?>(null)
    val worldTapTarget = _worldTapTarget.asStateFlow()

    private val _activePanel = MutableStateFlow(ActivePanel.NONE)
    val activePanel = _activePanel.asStateFlow()

    private val _activeDeskVenue = MutableStateFlow(VenueId.STUDIO)
    val activeDeskVenue = _activeDeskVenue.asStateFlow()

    private val _activeManuscript = MutableStateFlow<Manuscript?>(null)
    val activeManuscript = _activeManuscript.asStateFlow()

    private val _offlineSummary = MutableStateFlow<OfflineSummary?>(null)
    val offlineSummary = _offlineSummary.asStateFlow()

    private val _toast = MutableStateFlow<GameToast?>(null)
    val toast = _toast.asStateFlow()

    private val _activeVehicleSession = MutableStateFlow<ActiveVehicleSession?>(null)
    val activeVehicleSession = _activeVehicleSession.asStateFlow()

    private val _vehiclePrompt = MutableStateFlow<VehiclePrompt?>(null)
    val vehiclePrompt = _vehiclePrompt.asStateFlow()

    // Continuous Istanbul Traffic: Taxis, Cars, Nostalgic Kadıköy–Moda Tram & 2 Bosphorus Ferries
    // All road/rail lanes are strictly outside HOME_LOT (X ∈ [-8.25, 8.25], Z ∈ [-6.6, 6.6]) and all venues.
    val vehicles = listOf(
        VehicleState(1, VehicleKind.TAXI, -24f, 9.6f, -62f, 62f, 1f, 7.6f, "#F2BE22"),
        VehicleState(2, VehicleKind.CAR, 8f, 9.6f, -62f, 62f, 1f, 9.2f, "#F4F5F7"),
        VehicleState(3, VehicleKind.CAR, 32f, -24.5f, -62f, 62f, -1f, 8.4f, "#C83E3B"),
        VehicleState(4, VehicleKind.TAXI, -12f, -10.8f, -62f, 62f, -1f, 8.8f, "#F2BE22"),
        VehicleState(5, VehicleKind.CAR, -11.4f, -14f, -33.5f, 10.2f, 1f, 7.2f, "#2F6E7E", axisZ = true),
        VehicleState(6, VehicleKind.CAR, 11.4f, 6f, -33.5f, 10.2f, -1f, 8.0f, "#EAECEF", axisZ = true),
        VehicleState(7, VehicleKind.TRAM, -18f, 11.7f, -60f, 60f, 1f, 5.4f, "#B8292F"),
        VehicleState(8, VehicleKind.FERRY, 0f, 30.8f, -68f, 68f, 1f, 3.6f, "#FAF6EE"),
        VehicleState(9, VehicleKind.FERRY, 28f, 44.0f, -68f, 68f, -1f, 4.1f, "#EBF2F5"),
        VehicleState(10, VehicleKind.EXPRESS_TRAIN, 0f, -37.8f, -68f, 68f, 1f, 0f, "#1B2A38"),
        VehicleState(11, VehicleKind.MINIBUS, -8f, 9.6f, -62f, 62f, 1f, 6.2f, "#F4C430"),
        VehicleState(12, VehicleKind.MINIBUS, 18f, -10.8f, -62f, 62f, -1f, 6.2f, "#E8BA2A")
    )

    private val _showVehicleHub = MutableStateFlow(false)
    val showVehicleHub = _showVehicleHub.asStateFlow()

    private val _activeOwnCarType = MutableStateFlow(LuxuryVehicleType.SPORTS_CAR)
    val activeOwnCarType = _activeOwnCarType.asStateFlow()

    private val _carFuelPercent = MutableStateFlow(85)
    val carFuelPercent = _carFuelPercent.asStateFlow()

    private val _carMaintenancePercent = MutableStateFlow(94)
    val carMaintenancePercent = _carMaintenancePercent.asStateFlow()

    private var transitStopPauseSec = 0f
    private var transitStateHydrated = false
    private var carDistanceSinceSave = 0f
    private var rideStartX = 0f
    private var rideStartZ = 0f
    private var rideTotalDist = 1f

    // Realistic Home Life & Work Life Simulation
    private val _homeLifeState = MutableStateFlow(HomeLifeState())
    val homeLifeState = _homeLifeState.asStateFlow()

    private val _workLifeState = MutableStateFlow(WorkLifeState())
    val workLifeState = _workLifeState.asStateFlow()

    private val _showHomeWorkHub = MutableStateFlow(false)
    val showHomeWorkHub = _showHomeWorkHub.asStateFlow()

    private val _homeWorkHubInitialTab = MutableStateFlow(0)
    val homeWorkHubInitialTab = _homeWorkHubInitialTab.asStateFlow()

    private var homeWorkLifeHydrated = false

    // Courthouse Judge Trials & Branching Visual Novel Engine
    private val _courthouseSession = MutableStateFlow<CourthouseSessionState?>(null)
    val courthouseSession = _courthouseSession.asStateFlow()

    private val _solvedCasesCount = MutableStateFlow(0)
    val solvedCasesCount = _solvedCasesCount.asStateFlow()

    private val _judgePoints = MutableStateFlow(0)
    private val _appealsAffirmed = MutableStateFlow(0)
    private val _appealsOverturned = MutableStateFlow(0)
    private val _courtMinutesArchive = MutableStateFlow<List<CourtMinutesEntry>>(emptyList())

    private val _visualNovelState = MutableStateFlow(
        VisualNovelUiState(
            selectedStoryId = VISUAL_NOVEL_STORIES.first().id,
            currentNodeId = VISUAL_NOVEL_STORIES.first().startNodeId
        )
    )
    val visualNovelState = _visualNovelState.asStateFlow()

    private val _gameSeason = MutableStateFlow(com.example.data.model.GameSeason.SPRING)
    val gameSeason = _gameSeason.asStateFlow()

    private val _activeCafeMenu = MutableStateFlow(false)
    val activeCafeMenu = _activeCafeMenu.asStateFlow()

    private val _ownedRealEstate = MutableStateFlow<List<String>>(listOf("VILLA"))
    val ownedRealEstate = _ownedRealEstate.asStateFlow()

    private val _ownedVehicles = MutableStateFlow<List<String>>(listOf("SPORTS_CAR"))
    val ownedVehicles = _ownedVehicles.asStateFlow()

    private val _ownedBusinesses = MutableStateFlow<List<String>>(listOf("HOTELIER"))
    val ownedBusinesses = _ownedBusinesses.asStateFlow()

    private val _pendingBulkIncome = MutableStateFlow(4200L)
    val pendingBulkIncome = _pendingBulkIncome.asStateFlow()

    private val _specialDayOverride = MutableStateFlow<SpecialDayTheme?>(null)
    val specialDayOverride = _specialDayOverride.asStateFlow()

    private val _claimedSpecialDayGifts = MutableStateFlow<Set<String>>(emptySet())
    val claimedSpecialDayGifts = _claimedSpecialDayGifts.asStateFlow()

    private val _treatedSpecialDayKeys = MutableStateFlow<Set<String>>(emptySet())
    val treatedSpecialDayKeys = _treatedSpecialDayKeys.asStateFlow()

    val activeSpecialDay: StateFlow<SpecialDayTheme> = combine(
        _specialDayOverride,
        _simDay,
        profileState
    ) { overrideTheme, day, pState ->
        if (overrideTheme != null) {
            overrideTheme
        } else {
            val hasSpouse = (pState as? ProfileUiState.Ready)?.profile?.spouseName?.isNotBlank() == true
            detectSpecialDayForDate(simDay = day, hasSpouse = hasSpouse)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, detectSpecialDayForDate())


    private val _dockedForeignRoute = MutableStateFlow<InternationalTrainRoute?>(null)
    val dockedForeignRoute = _dockedForeignRoute.asStateFlow()

    private val _foreignStopPrompt = MutableStateFlow<ForeignStopPrompt?>(null)
    val foreignStopPrompt = _foreignStopPrompt.asStateFlow()

    private val _dockedFerryRoute = MutableStateFlow<FerryRoute?>(null)
    val dockedFerryRoute = _dockedFerryRoute.asStateFlow()

    private val _discoveredFerrySpots = MutableStateFlow<Set<String>>(emptySet())
    val discoveredFerrySpots = _discoveredFerrySpots.asStateFlow()

    private val _activeFerryVenueSpot = MutableStateFlow<FerryDistrictSpot?>(null)
    val activeFerryVenueSpot = _activeFerryVenueSpot.asStateFlow()

    private val _nearbyFerrySpot = MutableStateFlow<FerryDistrictSpot?>(null)
    val nearbyFerrySpot = _nearbyFerrySpot.asStateFlow()

    private val _discoveredForeignSpots = MutableStateFlow<Set<String>>(emptySet())
    val discoveredForeignSpots = _discoveredForeignSpots.asStateFlow()

    private val _activeForeignVenueSpot = MutableStateFlow<ForeignDistrictSpot?>(null)
    val activeForeignVenueSpot = _activeForeignVenueSpot.asStateFlow()

    private val _nearbyForeignSpot = MutableStateFlow<ForeignDistrictSpot?>(null)
    val nearbyForeignSpot = _nearbyForeignSpot.asStateFlow()

    private val _showExpandedMiniMap = MutableStateFlow(false)
    val showExpandedMiniMap = _showExpandedMiniMap.asStateFlow()

    private val _activeBakkalShop = MutableStateFlow<ActiveBakkalShop?>(null)
    val activeBakkalShop = _activeBakkalShop.asStateFlow()

    private val _selectedResident = MutableStateFlow<FerryResidentSnapshot?>(null)
    val selectedResident = _selectedResident.asStateFlow()

    private val _selectedShopkeeper = MutableStateFlow<ShopkeeperSpec?>(null)
    val selectedShopkeeper = _selectedShopkeeper.asStateFlow()

    private val _activeNpcChat = MutableStateFlow<SimNpcState?>(null)
    val activeNpcChat = _activeNpcChat.asStateFlow()

    private val _shopkeeperLoyalty = MutableStateFlow<Map<String, Int>>(emptyMap())
    val shopkeeperLoyalty = _shopkeeperLoyalty.asStateFlow()

    private val _claimedShopkeeperTreats = MutableStateFlow<Set<String>>(emptySet())
    val claimedShopkeeperTreats = _claimedShopkeeperTreats.asStateFlow()

    private val _activeWorkShiftEvent = MutableStateFlow<WorkShiftEvent?>(null)
    val activeWorkShiftEvent = _activeWorkShiftEvent.asStateFlow()

    private val _workStreak = MutableStateFlow(0)
    val workStreak = _workStreak.asStateFlow()

    private val _homeBills = MutableStateFlow<List<HomeBillItem>>(buildCycleHomeBills(1, 1, GameSeason.SPRING))
    val homeBills = _homeBills.asStateFlow()

    private val _creditScore = MutableStateFlow(70)
    val creditScore = _creditScore.asStateFlow()

    private val _tenantLeases = MutableStateFlow<Map<String, TenantLeaseState>>(emptyMap())
    val tenantLeases = _tenantLeases.asStateFlow()

    private val _politicsState = MutableStateFlow(CivicPoliticsState())
    val politicsState = _politicsState.asStateFlow()

    private val _politicsInitialTab = MutableStateFlow(0)
    val politicsInitialTab = _politicsInitialTab.asStateFlow()

    private var shiftEventShownThisShift = false
    private var billCycleNumber = 1

    private val _activeInterior = MutableStateFlow<ActiveBuildingInterior?>(null)
    val activeInterior = _activeInterior.asStateFlow()

    private val _nearbyInteriorStation = MutableStateFlow<InteriorStation?>(null)
    val nearbyInteriorStation = _nearbyInteriorStation.asStateFlow()

    // Satiety & Energy protection ticks ("Tokluk" & "Dinçlik" koruması)
    private val _satietyShieldTicks = MutableStateFlow(0)
    val satietyShieldTicks = _satietyShieldTicks.asStateFlow()

    private val _energyShieldTicks = MutableStateFlow(0)
    val energyShieldTicks = _energyShieldTicks.asStateFlow()

    private fun grantNeedsShields(satietyTicks: Int = 0, energyTicks: Int = 0) {
        if (satietyTicks > 0) {
            _satietyShieldTicks.value = (_satietyShieldTicks.value + satietyTicks).coerceAtMost(8)
        }
        if (energyTicks > 0) {
            _energyShieldTicks.value = (_energyShieldTicks.value + energyTicks).coerceAtMost(8)
        }
    }

    private val _playerCarryingBag = MutableStateFlow(false)
    val playerCarryingBag = _playerCarryingBag.asStateFlow()

    private val _playerBagColorHex = MutableStateFlow("#D4882A")
    val playerBagColorHex = _playerBagColorHex.asStateFlow()

    private val _cartQuantities = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cartQuantities = _cartQuantities.asStateFlow()

    private val _shopPurchasedToday = MutableStateFlow<Map<String, Map<String, Int>>>(emptyMap())
    val shopPurchasedToday = _shopPurchasedToday.asStateFlow()

    private val _lastShoppingReceipt = MutableStateFlow<ShoppingReceipt?>(null)
    val lastShoppingReceipt = _lastShoppingReceipt.asStateFlow()

    private var interiorEntryGraceSec = 0f
    private var pendingInteriorStation: InteriorStation? = null

    private data class TourWaypoint(
        val x: Float,
        val z: Float,
        val label: String,
        val inspectSec: Float = 2.0f,
        val faceX: Float? = null,
        val faceZ: Float? = null
    )

    private var joystickX = 0f
    private var joystickY = 0f
    private var driveThrottleInput = 0f   // -1f (brake/reverse) .. +1f (gas)
    private var driveSteerInput = 0f      // -1f (left) .. +1f (right)
    private var ferryPhaseElapsed = 0f
    private var ferrySeagullCooldown = 0f
    private var trainPhaseElapsed = 0f
    private var lastAutoHornMs = 0L
    private var taxiDistanceAccum = 0f
    private var walkTarget: Pair<Float, Float>? = null
    private var pendingSubWaypoint: Pair<Float, Float>? = null
    private var pendingFurnitureUse: PlacedFurniture? = null
    private var pendingFurnitureWithSpouse: Boolean = false
    private var pendingSimInteract: Pair<SimNpcState, SimInteraction>? = null
    private var pendingVenueInteract: DistrictVenue? = null
    private var pendingForeignSpot: ForeignPlazaSpot? = null
    private var pendingFerrySpot: ForeignPlazaSpot? = null
    private var pendingFerryVenueSpot: FerryDistrictSpot? = null
    private var pendingForeignVenueSpot: ForeignDistrictSpot? = null
    private val pendingTourQueue = ArrayDeque<TourWaypoint>()
    private var pendingNextTourStop: TourWaypoint? = null
    private var activeTourInspect: TourWaypoint? = null
    private var activeTourInspectTimer = 0f
    private var activeTourFinishAction: (() -> Unit)? = null
    private var playerStuckTimer = 0f
    private var publishingTickAccum = 0f
    private var savedSpeedBeforeSleep: SimSpeed? = null
    private var activeSpouseRestTarget: Pair<Float, Float>? = null
    private var activityDbSyncAccum = 0f
    private var lastPositionSynced = false
    private var spouseWealthHydrated = false
    private var needsTickCounter = 0
    private var lastNeedsDecayMs = System.currentTimeMillis()
    private var lastWorkTickMs = System.currentTimeMillis()
    private var lastClockTickMs = System.currentTimeMillis()
    private var actionResetMs = 0L

    init {
        lanManager?.start()
        viewModelScope.launch {
            repository.ensureWorldSeeded()
            if (!isCloudAccount) {
                repository.ensureStarterHomeSeeded(currentUserId)
                repository.ensureSimRelationshipsSeeded(currentUserId)
            }
        }
        viewModelScope.launch {
            simRelationships.collect { dbNpcs ->
                val currentById = _liveNpcs.value.associateBy { it.npcId }
                _liveNpcs.value = dbNpcs.map { db ->
                    val existing = currentById[db.npcId]
                    if (existing != null) {
                        db.copy(posX = existing.posX, posZ = existing.posZ, facing = existing.facing)
                    } else db
                }
            }
        }
        viewModelScope.launch {
            lanEventsFlow.collect { events ->
                for (ev in events) {
                    val key = "${ev.id}:${ev.status}"
                    if (!seenLanEventKeys.add(key)) continue
                    repository.upsertSocialEvent(ev)
                    if (ev.toUid == currentUserId && ev.status == "PENDING") {
                        val label = when (ev.eventType) {
                            "MARRIAGE_PROPOSAL" -> "evlilik teklifi gönderdi ♥"
                            "COFFEE_GIFT" -> "sana kahve ikram etti ☕"
                            else -> "arkadaşlık isteği gönderdi"
                        }
                        showToast("${ev.fromName} $label", "#2F6E7E")
                    } else if (ev.fromUid == currentUserId && ev.status == "ACCEPTED" && ev.eventType == "MARRIAGE_PROPOSAL") {
                        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                        if (profile != null && profile.spouseName.isBlank()) {
                            repository.updateProfileFields(
                                currentUserId,
                                mapOf(
                                    "spouseName" to ev.toName,
                                    "spouseUid" to ev.toUid,
                                    "weddingVenue" to ev.venueName,
                                    "reputation" to (profile.reputation + 15)
                                )
                            )
                            showToast("${ev.toName} evlilik teklifini kabul etti! ♥", "#C86475")
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            lanBookSalesFlow.collect { sales ->
                for (sale in sales) {
                    if (!seenLanBookSaleKeys.add(sale.saleId)) continue
                    if (sale.authorUserId != currentUserId || sale.buyerUserId == currentUserId) continue
                    val royalty = sale.royaltyAmount.coerceAtLeast(10L)
                    repository.incrementShowcaseCopiesSold(sale.bookId, 1)
                    val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                    if (profile != null) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "money" to (profile.money + royalty),
                                "readers" to (profile.readers + 1),
                                "reputation" to (profile.reputation + 2)
                            )
                        )
                    }
                    val msId = sale.bookId.removePrefix("bk_")
                    val matchingMs = manuscripts.value.firstOrNull { it.id == msId }
                    if (matchingMs != null) {
                        repository.updateManuscript(
                            matchingMs.id,
                            mapOf(
                                "copiesSold" to (matchingMs.copiesSold + 1),
                                "totalRevenue" to (matchingMs.totalRevenue + royalty.toInt())
                            )
                        )
                    }
                    showToast("“${sale.bookTitle}” ${sale.buyerName} tarafından satın alındı! (+$royalty ₺ telif)", "#C99A4E")
                }
            }
        }
        lanManager?.let { lan ->
            viewModelScope.launch {
                var prevPeerCount = 0
                lan.connectedPeerCount.collect { count ->
                    if (count > prevPeerCount) {
                        broadcastOwnShowcaseBooksOverLan()
                    }
                    prevPeerCount = count
                }
            }
        }
        viewModelScope.launch {
            remoteSocialEventsFlow.collect { events ->
                for (ev in events) {
                    val key = "${ev.id}:${ev.status}"
                    if (!seenCloudEventKeys.add(key)) continue
                    repository.upsertSocialEvent(ev)
                    if (ev.toUid == currentUserId && ev.status == "PENDING") {
                        val label = when (ev.eventType) {
                            "MARRIAGE_PROPOSAL" -> "evlilik teklifi gönderdi ♥"
                            "COFFEE_GIFT" -> "sana kahve ikram etti ☕"
                            else -> "arkadaşlık isteği gönderdi"
                        }
                        showToast("${ev.fromName} $label", "#2F6E7E")
                    } else if (ev.fromUid == currentUserId && ev.status == "ACCEPTED" && ev.eventType == "MARRIAGE_PROPOSAL") {
                        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                        if (profile != null && profile.spouseName.isBlank()) {
                            repository.updateProfileFields(
                                currentUserId,
                                mapOf(
                                    "spouseName" to ev.toName,
                                    "spouseUid" to ev.toUid,
                                    "weddingVenue" to ev.venueName,
                                    "reputation" to (profile.reputation + 15)
                                )
                            )
                            showToast("${ev.toName} evlilik teklifini kabul etti! ♥", "#C86475")
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            _cloudRepositoryFlow.flatMapLatest { cloud ->
                (cloud?.observeSavedCharacters() ?: flowOf(emptyList()))
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Cloud saved characters stream warning", firestoreError ?: error)
                        emit(emptyList())
                    }
            }.collect { cloudChars ->
                for (ch in cloudChars) {
                    repository.upsertSavedCharacterFromCloud(ch.copy(userId = currentUserId))
                }
            }
        }
        observeInitialProfileLoad()
        verifyAndHydrateCloudAccount(force = true)
        startWorldLoop()
    }

    fun onSessionActivated(newCloudRepository: CloudMultiplayerRepository?) {
        isSigningOut = false
        lanManager?.start()
        val prevCloud = _cloudRepositoryFlow.value
        if (prevCloud !== newCloudRepository) {
            _cloudRepositoryFlow.value = newCloudRepository
        }
        val gate = _cloudGateState.value
        val alreadyVerifyingSameRepo = cloudVerifyJob?.isActive == true && prevCloud === newCloudRepository
        val needsVerify = isCloudAccount && !alreadyVerifyingSameRepo && (
            !cloudVerifiedWritable ||
                gate !is CloudGateState.Verified ||
                (prevCloud == null && newCloudRepository != null)
            )
        if (needsVerify) {
            verifyAndHydrateCloudAccount(force = true)
        }
    }

    fun retryCloudAccountLoad() {
        verifyAndHydrateCloudAccount(force = true)
    }

    private fun observeInitialProfileLoad() {
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is ProfileUiState.Ready) {
                    if (!lastPositionSynced) {
                        _playerX.value = state.profile.posX.toFloat()
                        _playerZ.value = state.profile.posZ.toFloat()
                        _playerFacing.value = state.profile.facing.toFloat()
                        lastPositionSynced = true
                    }
                    if (!spouseWealthHydrated && state.profile.spouseName.isNotBlank() && state.profile.spouseMoney == 0L) {
                        spouseWealthHydrated = true
                        val seedWealth = defaultSpouseWealthFor(state.profile.spouseUid, state.profile.spouseName)
                        repository.updateProfileFields(currentUserId, mapOf("spouseMoney" to seedWealth))
                    }
                }
            }
        }
    }

    private data class CloudHydrationSnapshot(
        val profileRes: Result<com.example.data.remote.CloudUserProfileDoc?>,
        val charsRes: Result<List<SavedCharacter>>,
        val invRes: Result<List<InventoryItem>>,
        val furnRes: Result<List<PlacedFurniture>>,
        val wallsRes: Result<List<HomeWallSegment>>,
        val msRes: Result<List<Manuscript>>
    ) {
        fun firstFailure(): Throwable? = listOf(
            profileRes,
            charsRes,
            invRes,
            furnRes,
            wallsRes,
            msRes
        ).firstOrNull { it.isFailure }?.exceptionOrNull()
    }

    private suspend fun fetchCloudHydrationSnapshot(
        cloud: CloudMultiplayerRepository
    ): CloudHydrationSnapshot = coroutineScope {
        val p = async { cloud.fetchUserProfile() }
        val c = async { cloud.fetchSavedCharacters() }
        val i = async { cloud.fetchInventoryItems() }
        val f = async { cloud.fetchHomeFurniture() }
        val w = async { cloud.fetchHomeWalls() }
        val m = async { cloud.fetchManuscripts() }
        CloudHydrationSnapshot(
            profileRes = p.await(),
            charsRes = c.await(),
            invRes = i.await(),
            furnRes = f.await(),
            wallsRes = w.await(),
            msRes = m.await()
        )
    }

    private fun friendlyCloudError(err: Throwable): String {
        val fsErr = generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        return when (fsErr?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Firestore erişim izni reddedildi (PERMISSION_DENIED)."
            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Google oturum doğrulaması yenilenmeli (UNAUTHENTICATED)."
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                "İnternet veya sunucu bağlantısı geçici olarak kurulamadı (${fsErr.code.name})."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Bulut veritabanı bulunamadı (${fsErr.code.name})."
            else -> err.localizedMessage ?: fsErr?.code?.name ?: "Sunucu yanıt vermedi."
        }
    }

    private fun verifyAndHydrateCloudAccount(force: Boolean = false) {
        if (!force && cloudVerifyJob?.isActive == true) return
        cloudVerifyJob?.cancel()
        cloudVerifyJob = viewModelScope.launch {
            if (!isCloudAccount) {
                cloudVerifiedWritable = true
                _cloudGateState.value = CloudGateState.Verified
                return@launch
            }
            cloudVerifiedWritable = false
            _cloudGateState.value = CloudGateState.Checking
            try {
                val cloud = cloudRepository
                val hasLocal = repository.hasLocalProfile(currentUserId)
                if (cloud == null) {
                    if (hasLocal) {
                        _cloudGateState.value = CloudGateState.OfflineFallback(
                            "Google oturumu geçici olarak doğrulanamadı; yerel kayıtların korunuyor."
                        )
                        showToast(
                            "Google oturumu geçici olarak kapalı. Yerel kayıtların silinmeden devam ediliyor.",
                            "#C99A4E"
                        )
                    } else {
                        _cloudGateState.value = CloudGateState.BlockedError(
                            message = "Google oturumu geçici olarak açılamadı. Mevcut hesabının üzerine boş profil oluşturulmaması için giriş bekletiliyor.",
                            requiresGoogleSignIn = true
                        )
                    }
                    return@launch
                }

                cloud.warmAuthSession(forceRefresh = false)
                var snapshot = fetchCloudHydrationSnapshot(cloud)
                var firstFailure = snapshot.firstFailure()
                if (firstFailure != null) {
                    Log.w(TAG, "Initial cloud fetch failed, refreshing token and retrying once: ${firstFailure.localizedMessage}")
                    cloud.warmAuthSession(forceRefresh = true)
                    delay(850L)
                    snapshot = fetchCloudHydrationSnapshot(cloud)
                    firstFailure = snapshot.firstFailure()
                }

                if (firstFailure != null) {
                    val errText = friendlyCloudError(firstFailure)
                    val fsCode = generateSequence(firstFailure) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                        ?.code
                    val needsReauth = fsCode == FirebaseFirestoreException.Code.UNAUTHENTICATED
                    Log.w(TAG, "Cloud verification fetch failed: $errText", firstFailure)
                    if (hasLocal) {
                        _cloudGateState.value = CloudGateState.OfflineFallback(
                            "Bulut bağlantısı kurulamadı: $errText Mevcut yerel verilerin korunuyor (üzerine yazma kapalı)."
                        )
                        showToast(
                            "Bulut eşitleme uyarısı: $errText Yerel verilerin korunuyor.",
                            "#C99A4E"
                        )
                    } else {
                        _cloudGateState.value = CloudGateState.BlockedError(
                            message = "Firebase verileri yüklenemedi ($errText). Mevcut hesabının korunması için yeni profil oluşturulmadı.",
                            requiresGoogleSignIn = needsReauth
                        )
                    }
                    return@launch
                }

                val restoreRes = repository.restoreFullAccountFromCloud(
                    userId = currentUserId,
                    cloudProfile = snapshot.profileRes.getOrNull(),
                    cloudCharacters = snapshot.charsRes.getOrNull().orEmpty(),
                    cloudInventory = snapshot.invRes.getOrNull().orEmpty(),
                    cloudFurniture = snapshot.furnRes.getOrNull().orEmpty(),
                    cloudWalls = snapshot.wallsRes.getOrNull().orEmpty(),
                    cloudManuscripts = snapshot.msRes.getOrNull().orEmpty()
                )
                if (restoreRes.isFailure) {
                    val err = restoreRes.exceptionOrNull()
                    Log.e(TAG, "Local restore from cloud failed", err)
                    _cloudGateState.value = CloudGateState.BlockedError(
                        message = "Bulut verileri yerel kasaya aktarılırken hata oluştu: ${err?.localizedMessage ?: "bilinmeyen hata"}.",
                        requiresGoogleSignIn = false
                    )
                    return@launch
                }

                val restoredCount = restoreRes.getOrDefault(0)
                cloudVerifiedWritable = true
                _cloudGateState.value = CloudGateState.Verified
                if (restoredCount > 0) {
                    showToast("Google hesabından $restoredCount kayıt yüklendi! Verilerin güvende.", "#2F6E7E")
                }

                val localAfterRestore = repository.observeProfile(currentUserId).first()
                if (localAfterRestore != null) {
                    syncCloudEconomyNow(force = true, fallbackProfile = localAfterRestore)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cloud verification error", e)
                cloudVerifiedWritable = false
                if (repository.hasLocalProfile(currentUserId)) {
                    _cloudGateState.value = CloudGateState.OfflineFallback(
                        "Bulut doğrulaması başarısız (${e.localizedMessage ?: "hata"}). Yerel kayıtların korunuyor."
                    )
                } else {
                    _cloudGateState.value = CloudGateState.BlockedError(
                        message = "Hesap doğrulaması tamamlanamadı: ${e.localizedMessage ?: "Bağlantı hatası"}.",
                        requiresGoogleSignIn = false
                    )
                }
            }
        }
    }

    fun syncCloudBackupNow() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (isCloudAccount && !cloudVerifiedWritable) {
            showToast("Bulut bağlantısı yeniden doğrulanıyor...", "#2F6E7E")
            verifyAndHydrateCloudAccount(force = true)
            return
        }
        viewModelScope.launch {
            syncCloudEconomyNow(force = true, fallbackProfile = profile)
            showToast("Bulut yedeklemesi güncellendi.", "#2F6E7E")
        }
    }

    private fun profileWithEmbeddedWorldMeta(profile: PlayerProfile): PlayerProfile {
        val mergedJson = embedWorldMetaInAppearanceJson(
            baseAppearanceJson = profile.appearanceJson,
            meta = PresenceWorldMeta(
                activeRegionId = currentActiveRegion().id,
                homeRegionId = resolveHomeRegion(profile.homeRegionId).id,
                homeTier = profile.homeTier,
                homeFloorStyle = profile.homeFloorStyle,
                homeWallStyle = profile.homeWallStyle,
                furnitureSummary = summarizeHomeFurnitureForPresence(homeFurniture.value)
            )
        )
        return profile.copy(appearanceJson = mergedJson)
    }

    private suspend fun syncCloudEconomyNow(force: Boolean = false, fallbackProfile: PlayerProfile? = null) {
        val cloud = cloudRepository ?: return
        if (isSigningOut) return
        if (isCloudAccount && !cloudVerifiedWritable) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: fallbackProfile ?: return
        val nowMs = System.currentTimeMillis()
        if (!force && nowMs - lastCloudEconomySyncMs < 25_000L) return

        val inv = repository.getInventorySnapshot(currentUserId)
        val furn = repository.getHomeFurnitureSnapshot(currentUserId)
        val walls = repository.getHomeWallsSnapshot(currentUserId)
        val invDigest = inv.joinToString("|") { "${it.id}:${it.refKey}:${it.quantity}:${it.value}" }
        val furnDigest = furn.joinToString("|") { "${it.id}:${it.kind.name}:${it.gridX}:${it.gridZ}:${it.rotationQuarter}" }
        val wallsDigest = walls.joinToString("|") { "${it.id}:${it.orientation.name}:${it.kind.name}:${it.gridX}:${it.gridZ}" }

        if (!force && invDigest == lastCloudInventoryDigest && furnDigest == lastCloudFurnitureDigest && wallsDigest == lastCloudWallsDigest) {
            return
        }

        lastCloudEconomySyncMs = nowMs
        if (force) {
            cloud.syncUserProfile(
                profileWithEmbeddedWorldMeta(profile),
                _playerX.value,
                _playerZ.value,
                _playerFacing.value
            ).onFailure { err ->
                Log.w(TAG, "Cloud profile sync warning: ${err.localizedMessage}")
            }
        }
        if (force || invDigest != lastCloudInventoryDigest) {
            var invOk = true
            inv.take(150).forEach { item ->
                cloud.syncInventoryItem(item).onFailure { invOk = false }
            }
            if (invOk) lastCloudInventoryDigest = invDigest
        }
        if (force || furnDigest != lastCloudFurnitureDigest) {
            var furnOk = true
            furn.take(150).forEach { item ->
                cloud.syncHomeFurniture(item).onFailure { furnOk = false }
            }
            if (furnOk) lastCloudFurnitureDigest = furnDigest
        }
        if (force || wallsDigest != lastCloudWallsDigest) {
            var wallsOk = true
            walls.take(150).forEach { wall ->
                cloud.syncHomeWall(wall).onFailure { wallsOk = false }
            }
            if (wallsOk) lastCloudWallsDigest = wallsDigest
        }
        if (force) {
            repository.getManuscriptsSnapshot(currentUserId).take(50).forEach { ms ->
                cloud.syncManuscript(ms).onFailure { err ->
                    Log.w(TAG, "Cloud manuscript sync warning: ${err.localizedMessage}")
                }
            }
        }
    }

    private fun startWorldLoop() {
        viewModelScope.launch {
            var lastFrameMs = System.currentTimeMillis()
            while (true) {
                val now = System.currentTimeMillis()
                val rawDt = ((now - lastFrameMs) / 1000f).coerceIn(0.01f, 0.08f)
                lastFrameMs = now
                val speedMul = _simSpeed.value.multiplier
                val simDt = rawDt * speedMul
                _worldTime.value += rawDt

                stepActiveHomeActivity(rawDt)

                if (actionResetMs > 0L && now >= actionResetMs && _activeHomeActivity.value == null) {
                    actionResetMs = 0L
                    _isSleeping.value = false
                    _isBathing.value = false
                    _activeActionLabel.value = null
                    if (_activePanel.value != ActivePanel.WRITING_DESK) {
                        _isSeated.value = false
                    }
                }

                // Sim Clock (1 Sim minute every ~0.85s at 1x)
                val clockStepMs = (850f / speedMul.coerceAtLeast(0.5f)).toLong()
                if (speedMul > 0f && now - lastClockTickMs > clockStepMs) {
                    lastClockTickMs = now
                    val nextMin = _simMinuteOfDay.value + 1
                    if (nextMin >= 1440) {
                        _simMinuteOfDay.value = 0
                        val nextDay = _simDay.value + 1
                        _simDay.value = nextDay
                        onNewSimDay(nextDay)
                    } else {
                        _simMinuteOfDay.value = nextMin
                    }
                    val hour = _simMinuteOfDay.value / 60
                    _timeMood.value = when (hour) {
                        in 6..16 -> TimeMood.MORNING
                        in 17..20 -> TimeMood.GOLDEN
                        else -> TimeMood.NIGHT
                    }
                }

                // Vehicles, Active Driving / Ferry Session & Autonomous NPC Daily Routines
                if (speedMul > 0f) {
                    val activeSession = _activeVehicleSession.value
                    val isNightNow = _timeMood.value == TimeMood.NIGHT || _timeMood.value == TimeMood.GOLDEN
                    for (v in vehicles) {
                        if (v.kind == VehicleKind.FERRY) {
                            v.bobOffset = kotlin.math.sin(_worldTime.value * 1.6f + v.id * 1.3f) * 0.14f
                            v.rollDeg = kotlin.math.sin(_worldTime.value * 1.15f + v.id) * 2.4f
                            v.pitchDeg = kotlin.math.cos(_worldTime.value * 0.95f + v.id * 0.8f) * 1.2f
                        }
                        if (activeSession != null && activeSession.vehicleId == v.id) {
                            continue // stepped cleanly by stepPlayerVehicle below
                        }
                        if (v.kind == VehicleKind.CAR || v.kind == VehicleKind.TAXI || v.kind == VehicleKind.MINIBUS) {
                            v.headlightsOn = isNightNow
                            v.steerAngleDeg = 0f
                            v.braking = false
                        }
                        // Yield softly to the player's car or nearby pedestrians on the same lane
                        var yieldStop = false
                        if (v.kind == VehicleKind.CAR || v.kind == VehicleKind.TAXI || v.kind == VehicleKind.MINIBUS) {
                            val aheadX = if (v.axisZ) 0f else v.dir
                            val aheadZ = if (v.axisZ) v.dir else 0f
                            for (other in vehicles) {
                                if (other.id == v.id || other.kind == VehicleKind.FERRY || other.kind == VehicleKind.TRAM) continue
                                val dx = other.x - v.x
                                val dz = other.z - v.z
                                val proj = dx * aheadX + dz * aheadZ
                                val lateral = kotlin.math.abs(dx * aheadZ - dz * aheadX)
                                if (proj in 0.8f..4.9f && lateral < 1.8f) {
                                    yieldStop = true
                                    v.braking = true
                                    break
                                }
                            }
                            // Yield gently to player walking right in front of an AI car
                            if (activeSession == null) {
                                val pdx = _playerX.value - v.x
                                val pdz = _playerZ.value - v.z
                                val pProj = pdx * aheadX + pdz * aheadZ
                                val pLat = kotlin.math.abs(pdx * aheadZ - pdz * aheadX)
                                if (pProj in 0.5f..4.2f && pLat < 1.5f) {
                                    yieldStop = true
                                    v.braking = true
                                }
                            }
                        }
                        if (yieldStop) continue

                        if (v.kind == VehicleKind.EXPRESS_TRAIN) {
                            // Keep International Express Train parked cleanly at terminal when idle
                            continue
                        }
                        var nextX = v.x
                        var nextZ = v.z
                        if (v.axisZ) {
                            nextZ += v.dir * v.speed * simDt
                            if (v.dir > 0f && nextZ > v.maxPos) nextZ = v.minPos
                            if (v.dir < 0f && nextZ < v.minPos) nextZ = v.maxPos
                            v.headingRad = if (v.dir >= 0f) 0f else kotlin.math.PI.toFloat()
                        } else {
                            nextX += v.dir * v.speed * simDt
                            if (v.dir > 0f && nextX > v.maxPos) nextX = v.minPos
                            if (v.dir < 0f && nextX < v.minPos) nextX = v.maxPos
                            v.headingRad = if (v.dir >= 0f) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
                        }
                        if (v.kind == VehicleKind.FERRY) {
                            v.rampOpen = (v.rampOpen - rawDt * 1.4f).coerceAtLeast(0f)
                        }
                        if (!isVehicleBlockedByStructure(nextX, nextZ, v)) {
                            v.x = nextX
                            v.z = nextZ
                            v.currentSpeed = v.speed
                        }
                    }
                    stepAutonomousNpcs(simDt)
                    stepStreetCats(simDt)
                    publishingTickAccum += simDt
                    if (publishingTickAccum >= 2.5f) {
                        publishingTickAccum = 0f
                        stepPublishingPipeline()
                    }
                    syncCloudPresenceIfNeeded(now)
                    syncLanPresenceIfNeeded(now)
                }

                // Hydrate persistent owned cars, fuel, and maintenance from inventory_items once loaded
                if (!transitStateHydrated) {
                    val inv = inventoryItems.value
                    if (inv.isNotEmpty()) {
                        hydrateVehicleStateFromInventory(inv)
                        transitStateHydrated = true
                    }
                }
                if (!homeWorkLifeHydrated) {
                    val inv = inventoryItems.value
                    if (inv.isNotEmpty()) {
                        hydrateHomeWorkLifeFromInventory(inv)
                        homeWorkLifeHydrated = true
                    }
                }

                // Player Vehicle Mode (Driving Car/Taxi or Riding Minibüs/Ferry/Train) vs On-Foot Locomotion
                val riding = _activeVehicleSession.value
                if (riding != null) {
                    _vehiclePrompt.value = null
                    _isMoving.value = false
                    stepPlayerVehicle(riding, rawDt, now)
                } else if (!_isBuildMode.value) {
                    val joyMag = hypot(joystickX, joystickY)
                    if (joyMag >= 0.08f && (_isSleeping.value || _isSeated.value || _isBathing.value || _activeHomeActivity.value != null)) {
                        cancelActiveActivity(silent = true)
                    }
                    if (!_isSeated.value && !_isSleeping.value && !_isBathing.value) {
                        val target = walkTarget
                    var worldMx = 0f
                    var worldMz = 0f
                    var usingAutoWalk = false

                    if (joyMag >= 0.08f) {
                        // Joystick input rotated relative to camera yaw so "Up" always walks away from camera
                        val sinY = kotlin.math.sin(_cameraYaw.value)
                        val cosY = kotlin.math.cos(_cameraYaw.value)
                        worldMx = joystickX * cosY + joystickY * sinY
                        worldMz = -joystickX * sinY + joystickY * cosY
                        walkTarget = null
                        pendingSubWaypoint = null
                        pendingFurnitureUse = null
                        pendingSimInteract = null
                        pendingVenueInteract = null
                        pendingForeignSpot = null
                        pendingFerrySpot = null
                        pendingFerryVenueSpot = null
                        pendingForeignVenueSpot = null
                        pendingInteriorStation = null
                        clearTourState()
                        playerStuckTimer = 0f
                    } else if (activeTourInspect != null) {
                        val insp = activeTourInspect!!
                        if (insp.faceX != null && insp.faceZ != null) {
                            val fdx = insp.faceX - _playerX.value
                            val fdz = insp.faceZ - _playerZ.value
                            if (hypot(fdx, fdz) > 0.1f) {
                                _playerFacing.value = atan2(fdx, fdz)
                            }
                        }
                        _activeActionLabel.value = insp.label
                        activeTourInspectTimer -= rawDt
                        if (activeTourInspectTimer <= 0f) {
                            activeTourInspect = null
                            val nextStop = pendingTourQueue.removeFirstOrNull()
                            if (nextStop != null) {
                                pendingNextTourStop = nextStop
                                setPlayerWalkDestination(nextStop.x, nextStop.z)
                                _activeActionLabel.value = nextStop.label
                            } else {
                                _activeActionLabel.value = null
                                val finish = activeTourFinishAction
                                activeTourFinishAction = null
                                finish?.invoke()
                            }
                        }
                    } else if (target != null) {
                        usingAutoWalk = true
                        val (steerX, steerZ) = getSteerTarget(
                            simX = _playerX.value,
                            simZ = _playerZ.value,
                            goalX = target.first,
                            goalZ = target.second,
                            isHousehold = true
                        )
                        val dx = steerX - _playerX.value
                        val dz = steerZ - _playerZ.value
                        val goalDist = hypot(target.first - _playerX.value, target.second - _playerZ.value)
                        val dist = hypot(dx, dz)
                        if (goalDist > 0.65f && dist > 0.05f) {
                            // World-space direction — DO NOT rotate by cameraYaw!
                            worldMx = dx / dist
                            worldMz = dz / dist
                        } else {
                            playerStuckTimer = 0f
                            if (pendingSubWaypoint != null) {
                                val nextWp = pendingSubWaypoint!!
                                pendingSubWaypoint = null
                                walkTarget = nextWp
                            } else if (pendingNextTourStop != null) {
                                walkTarget = null
                                val stop = pendingNextTourStop!!
                                pendingNextTourStop = null
                                activeTourInspect = stop
                                activeTourInspectTimer = stop.inspectSec
                                _activeActionLabel.value = stop.label
                            } else {
                                walkTarget = null
                                pendingFurnitureUse?.let { item ->
                                    val withSp = pendingFurnitureWithSpouse
                                    pendingFurnitureUse = null
                                    pendingFurnitureWithSpouse = false
                                    executeFurnitureEffect(item, withSpouse = withSp)
                                }
                                pendingSimInteract?.let { (sim, act) ->
                                    pendingSimInteract = null
                                    executeSimInteraction(sim, act)
                                }
                                pendingVenueInteract?.let { venue ->
                                    pendingVenueInteract = null
                                    val ferryRoute = ferryRouteForVenue(venue)
                                    if (ferryRoute != null) {
                                        boardFerry(ferryRoute)
                                    } else {
                                        executeVenueInteraction(venue)
                                    }
                                }
                                pendingForeignSpot?.let { spot ->
                                    pendingForeignSpot = null
                                    when (spot) {
                                        ForeignPlazaSpot.CAFE -> writeAtForeignCityCafe()
                                        ForeignPlazaSpot.PUBLISHER -> openForeignPublisherPanel()
                                        ForeignPlazaSpot.LANDMARK -> exploreForeignCityLandmark()
                                    }
                                }
                                pendingFerrySpot?.let { spot ->
                                    pendingFerrySpot = null
                                    val route = _dockedFerryRoute.value
                                    if (route != null) {
                                        when (spot) {
                                            ForeignPlazaSpot.CAFE -> writeAtRemoteFerryCafe(route)
                                            ForeignPlazaSpot.PUBLISHER -> openRemoteFerryPublisher(route)
                                            ForeignPlazaSpot.LANDMARK -> exploreRemoteFerryLandmark(route)
                                        }
                                    }
                                }
                                pendingFerryVenueSpot?.let { spot ->
                                    pendingFerryVenueSpot = null
                                    openFerrySpotInteraction(spot)
                                }
                                pendingForeignVenueSpot?.let { spot ->
                                    pendingForeignVenueSpot = null
                                    openForeignSpotInteraction(spot)
                                }
                                pendingInteriorStation?.let { station ->
                                    pendingInteriorStation = null
                                    interactWithInteriorStation(station)
                                }
                            }
                        }
                    }

                    val mag = hypot(worldMx, worldMz)
                    val currentInterior = _activeInterior.value
                    if (interiorEntryGraceSec > 0f) {
                        interiorEntryGraceSec = (interiorEntryGraceSec - rawDt).coerceAtLeast(0f)
                    }
                    if (mag > 0.08f) {
                        val dockedForeign = _dockedForeignRoute.value
                        val dockedFerry = _dockedFerryRoute.value
                        val moveSpeed = (if (_isSprinting.value) 7.4f else 4.2f) * speedMul.coerceAtLeast(1f)
                        val proposedX = _playerX.value + worldMx * moveSpeed * rawDt
                        val proposedZ = _playerZ.value + worldMz * moveSpeed * rawDt
                        val (resolvedX, resolvedZ) = when {
                            currentInterior != null -> clampAndResolveInteriorWalk(
                                currentInterior, _playerX.value, _playerZ.value, proposedX, proposedZ
                            )
                            dockedForeign != null -> clampAndResolveForeignWalk(
                                dockedForeign, _playerX.value, _playerZ.value, proposedX, proposedZ
                            )
                            dockedFerry != null -> ferryWalkBounds(
                                dockedFerry, _playerX.value, _playerZ.value, proposedX, proposedZ
                            )
                            else -> {
                                val (clampedX, clampedZ) = proposedX.coerceIn(-56f, 56f) to proposedZ.coerceIn(-40f, 29f)
                                val (wallResolvedX, wallResolvedZ) = resolveWallCollision(
                                    oldX = _playerX.value,
                                    oldZ = _playerZ.value,
                                    targetX = clampedX,
                                    targetZ = clampedZ,
                                    walls = homeWalls.value,
                                    radius = 0.28f,
                                    openDoorIds = _openDoorIds.value,
                                    blockClosedDoors = true
                                )
                                resolveFurnitureCollision(
                                    oldX = _playerX.value,
                                    oldZ = _playerZ.value,
                                    targetX = wallResolvedX,
                                    targetZ = wallResolvedZ,
                                    furniture = homeFurniture.value,
                                    radius = 0.25f
                                )
                            }
                        }
                        val moved = hypot(resolvedX - _playerX.value, resolvedZ - _playerZ.value)
                        if (usingAutoWalk && moved < 0.015f) {
                            playerStuckTimer += rawDt
                            if (playerStuckTimer > 0.45f) {
                                val nudgeX = _playerX.value - worldMz * 0.55f
                                val nudgeZ = _playerZ.value + worldMx * 0.55f
                                val (clampedX, clampedZ) = when {
                                    currentInterior != null -> clampAndResolveInteriorWalk(currentInterior, _playerX.value, _playerZ.value, nudgeX, nudgeZ)
                                    dockedForeign != null -> clampAndResolveForeignWalk(dockedForeign, _playerX.value, _playerZ.value, nudgeX, nudgeZ)
                                    dockedFerry != null -> ferryWalkBounds(dockedFerry, _playerX.value, _playerZ.value, nudgeX, nudgeZ)
                                    else -> nudgeX.coerceIn(-56f, 56f) to nudgeZ.coerceIn(-40f, 29f)
                                }
                                _playerX.value = clampedX
                                _playerZ.value = clampedZ
                                playerStuckTimer = 0f
                            }
                        } else {
                            playerStuckTimer = 0f
                            _playerX.value = resolvedX
                            _playerZ.value = resolvedZ
                        }
                        _playerFacing.value = atan2(worldMx, worldMz)
                        _walkPhase.value += rawDt * (if (_isSprinting.value) 13f else 8.5f)
                        _isMoving.value = true

                        // Stepping right onto the glowing exit doormat exits cleanly back outdoors
                        if (currentInterior != null && interiorEntryGraceSec <= 0f &&
                            _playerZ.value > 3.68f && kotlin.math.abs(_playerX.value) < 0.85f && worldMz > 0.1f
                        ) {
                            exitBuildingInterior()
                        }
                    } else {
                        _isMoving.value = false
                    }
                    }
                    val interiorNow = _activeInterior.value
                    _nearbyInteriorStation.value = if (interiorNow != null) {
                        findNearestInteriorStation(interiorNow, _playerX.value, _playerZ.value)
                    } else null
                    if (interiorNow == null) {
                        updateVehicleProximityPrompt()
                        val currentDocked = _dockedFerryRoute.value
                        _nearbyFerrySpot.value = if (currentDocked != null) {
                            findNearestFerrySpot(currentDocked, _playerX.value, _playerZ.value, maxDist = 2.9f)
                        } else null
                        val currentForeign = _dockedForeignRoute.value
                        _nearbyForeignSpot.value = if (currentForeign != null) {
                            findNearestForeignSpot(currentForeign, _playerX.value, _playerZ.value, maxDist = 3.0f)
                        } else null
                    } else {
                        _vehiclePrompt.value = null
                        _nearbyFerrySpot.value = null
                        _nearbyForeignSpot.value = null
                    }
                } else {
                    _isMoving.value = false
                    _vehiclePrompt.value = null
                    _nearbyFerrySpot.value = null
                    _nearbyForeignSpot.value = null
                    _nearbyInteriorStation.value = null
                }

                val currentProfile = (profileState.value as? ProfileUiState.Ready)?.profile
                val needsInterval = computeNeedsTickIntervalMs(speedMul)
                if (currentProfile != null && speedMul > 0f && now - lastNeedsDecayMs > needsInterval) {
                    lastNeedsDecayMs = now
                    tickSimNeeds(currentProfile)
                }

                val workInterval = (2200f / speedMul.coerceAtLeast(0.5f)).toLong()
                if (currentProfile != null && currentProfile.isWorking && speedMul > 0f && now - lastWorkTickMs > workInterval) {
                    lastWorkTickMs = now
                    tickCareerShift(currentProfile)
                }

                delay(28L)
            }
        }
    }

    private fun stepAutonomousNpcs(simDt: Float) {
        val hour = _simMinuteOfDay.value / 60
        val current = _liveNpcs.value
        if (current.isEmpty()) return

        val walls = homeWalls.value
        val updated = current.mapIndexed { idx, sim ->
            val isChatting = _activeNpcChat.value?.npcId == sim.npcId
            val isPending = pendingSimInteract?.first?.npcId == sim.npcId
            if (isChatting || isPending) {
                val dxP = _playerX.value - sim.posX
                val dzP = _playerZ.value - sim.posZ
                val face = if (hypot(dxP, dzP) > 0.01f) atan2(dxP, dzP) else sim.facing
                return@mapIndexed sim.copy(facing = face, routine = RoutineActivity.STROLL)
            }

            val (goalX, goalZ, routine) = routineTargetFor(sim, hour, idx)
            val isHousehold = sim.role == SimRole.SPOUSE || sim.role == SimRole.CHILD

            val (steerX, steerZ) = getSteerTarget(
                simX = sim.posX,
                simZ = sim.posZ,
                goalX = goalX,
                goalZ = goalZ,
                isHousehold = isHousehold
            )

            val dx = steerX - sim.posX
            val dz = steerZ - sim.posZ
            val dist = hypot(dx, dz)
            if (dist > 0.35f) {
                val speed = if (sim.isChild) 1.5f else 1.85f
                val step = (speed * simDt).coerceAtMost(dist)
                val desiredX = sim.posX + (dx / dist) * step
                val desiredZ = sim.posZ + (dz / dist) * step

                // Apply solid wall & furniture collision
                val (collidedX, collidedZ) = resolveWallCollision(
                    oldX = sim.posX,
                    oldZ = sim.posZ,
                    targetX = desiredX,
                    targetZ = desiredZ,
                    walls = walls,
                    radius = 0.30f
                )
                val (furnSafeX, furnSafeZ) = resolveFurnitureCollision(
                    oldX = sim.posX,
                    oldZ = sim.posZ,
                    targetX = collidedX,
                    targetZ = collidedZ,
                    furniture = homeFurniture.value,
                    radius = 0.24f
                )

                // Non-household townspeople are strictly clamped outside the house footprint
                val (finalX, finalZ) = if (!isHousehold) {
                    clampOutsideHouse(furnSafeX, furnSafeZ)
                } else {
                    furnSafeX to furnSafeZ
                }

                val moveDist = hypot(finalX - sim.posX, finalZ - sim.posZ)
                val face = if (moveDist > 0.01f) atan2(finalX - sim.posX, finalZ - sim.posZ) else sim.facing
                val isMoving = moveDist > 0.005f
                val safeRoutine = if (routine == RoutineActivity.SLEEP && !isInsideHouse(finalX, finalZ)) {
                    RoutineActivity.STROLL
                } else routine
                val act = if (isMoving) {
                    when {
                        routine == RoutineActivity.SHOPPING -> RoutineActivity.SHOPPING
                        sim.routine == RoutineActivity.PLAY -> RoutineActivity.PLAY
                        else -> RoutineActivity.STROLL
                    }
                } else {
                    safeRoutine
                }
                sim.copy(posX = finalX, posZ = finalZ, facing = face, routine = act)
            } else {
                val safeRoutine = if (routine == RoutineActivity.SLEEP && !isInsideHouse(sim.posX, sim.posZ)) {
                    RoutineActivity.STROLL
                } else routine
                sim.copy(routine = safeRoutine)
            }
        }
        _liveNpcs.value = updated
    }

    private fun stepStreetCats(simDt: Float) {
        val t = _worldTime.value
        _liveCats.value = _liveCats.value.mapIndexed { idx, cat ->
            val phase = t * 0.42f + idx * 1.9f
            val targetX = cat.homeX + sin(phase) * 2.1f
            val targetZ = cat.homeZ + kotlin.math.cos(phase * 0.8f) * 1.4f
            val dx = targetX - cat.posX
            val dz = targetZ - cat.posZ
            val dist = hypot(dx, dz)
            if (dist > 0.08f) {
                val step = (0.75f * simDt).coerceAtMost(dist)
                cat.copy(
                    posX = cat.posX + (dx / dist) * step,
                    posZ = cat.posZ + (dz / dist) * step,
                    facing = atan2(dx, dz)
                )
            } else cat
        }
    }

    private fun getSteerTarget(
        simX: Float,
        simZ: Float,
        goalX: Float,
        goalZ: Float,
        isHousehold: Boolean
    ): Pair<Float, Float> {
        val houseBoxMinX = -7.6f
        val houseBoxMaxX = 7.6f
        val houseBoxMinZ = -5.9f
        val houseBoxMaxZ = 6.0f

        fun routeAroundOutside(x: Float, z: Float, gx: Float, gz: Float): Pair<Float, Float> {
            val crosses = doesLineCrossBox(x, z, gx, gz, houseBoxMinX, houseBoxMaxX, houseBoxMinZ, houseBoxMaxZ)
            if (!crosses) return gx to gz
            // Safe street perimeter corners well clear of exterior walls
            val nw = -10.2f to -9.6f
            val ne = 10.2f to -9.6f
            val sw = -10.2f to 9.2f
            val se = 10.2f to 9.2f
            val candidates = listOf(nw, ne, sw, se).filter { c ->
                !doesLineCrossBox(x, z, c.first, c.second, houseBoxMinX, houseBoxMaxX, houseBoxMinZ, houseBoxMaxZ)
            }
            return candidates.minByOrNull { c ->
                hypot(c.first - gx, c.second - gz) + hypot(c.first - x, c.second - z) * 0.4f
            } ?: (FRONT_PORCH_X to FRONT_SIDEWALK_Z)
        }

        if (!isHousehold) {
            return if (isInsideHouse(simX, simZ)) {
                FRONT_PORCH_X to FRONT_SIDEWALK_Z
            } else {
                routeAroundOutside(simX, simZ, goalX, goalZ)
            }
        } else {
            val doors = homeWalls.value.filter { it.kind == WallKind.DOOR }
            val extDoor = doors.firstOrNull { it.orientation == WallOrientation.NORTH && it.gridZ >= HOME_GRID_ROWS - 2 }
                ?: doors.maxByOrNull { it.gridZ }
            val (extDoorX, extDoorZ) = extDoor?.let { wallEdgeWorldCenter(it.gridX, it.gridZ, it.orientation) }
                ?: (FRONT_DOOR_X to FRONT_PORCH_Z)
            val porchX = extDoorX
            val porchZ = (extDoorZ + 0.85f).coerceAtLeast(FRONT_PORCH_Z)
            val sidewalkZ = (extDoorZ + 2.3f).coerceAtLeast(FRONT_SIDEWALK_Z)

            val leftInteriorDoor = doors.firstOrNull {
                it.orientation == WallOrientation.NORTH && it.gridZ in 2..4 &&
                    wallEdgeWorldCenter(it.gridX, it.gridZ, it.orientation).first < 0f
            }
            val rightInteriorDoor = doors.firstOrNull {
                it.orientation == WallOrientation.NORTH && it.gridZ in 2..4 &&
                    wallEdgeWorldCenter(it.gridX, it.gridZ, it.orientation).first >= 0f
            }
            val leftDoorCenter = leftInteriorDoor?.let { wallEdgeWorldCenter(it.gridX, it.gridZ, it.orientation) } ?: (-2.475f to 0f)
            val rightDoorCenter = rightInteriorDoor?.let { wallEdgeWorldCenter(it.gridX, it.gridZ, it.orientation) } ?: (2.475f to 0f)

            val simInside = isInsideHouse(simX, simZ)
            val goalInside = isInsideHouse(goalX, goalZ)

            if (simInside && !goalInside) {
                if (simZ < leftDoorCenter.second - 0.2f) {
                    val doorSpot = if (simX < 0f) leftDoorCenter else rightDoorCenter
                    if (hypot(simX - doorSpot.first, simZ - (doorSpot.second + 0.55f)) > 0.45f) {
                        return doorSpot.first to (doorSpot.second + 0.55f)
                    }
                }
                return when {
                    simZ < extDoorZ - 0.9f -> extDoorX to (extDoorZ - 0.9f)
                    simZ <= extDoorZ + 0.7f -> porchX to porchZ
                    else -> porchX to sidewalkZ
                }
            } else if (!simInside && goalInside) {
                val nearFront = kotlin.math.abs(simX - porchX) < 1.9f && simZ in (extDoorZ - 0.3f)..(sidewalkZ + 2.2f)
                return when {
                    !nearFront -> routeAroundOutside(simX, simZ, porchX, sidewalkZ)
                    simZ > extDoorZ + 1.1f -> porchX to porchZ
                    simZ in (extDoorZ - 0.3f)..(extDoorZ + 1.1f) -> extDoorX to (extDoorZ - 1.0f)
                    else -> goalX to goalZ
                }
            } else if (simInside && goalInside) {
                val simRoom = when {
                    simZ < leftDoorCenter.second && simX < 0f -> 1 // Bedroom
                    simZ < rightDoorCenter.second && simX >= 0f -> 2 // Bathroom
                    else -> 0 // Living / Kitchen
                }
                val goalRoom = when {
                    goalZ < leftDoorCenter.second && goalX < 0f -> 1
                    goalZ < rightDoorCenter.second && goalX >= 0f -> 2
                    else -> 0
                }
                if (simRoom != goalRoom) {
                    val doorSpot = when {
                        simRoom == 1 || goalRoom == 1 -> leftDoorCenter
                        else -> rightDoorCenter
                    }
                    val targetDoorZ = if (simRoom != 0) doorSpot.second + 0.65f else doorSpot.second - 0.65f
                    if (hypot(simX - doorSpot.first, simZ - targetDoorZ) > 0.5f) {
                        return doorSpot.first to targetDoorZ
                    }
                }
                return goalX to goalZ
            } else {
                return routeAroundOutside(simX, simZ, goalX, goalZ)
            }
        }
    }

    private fun clampOutsideHouse(x: Float, z: Float): Pair<Float, Float> {
        val minX = -7.2f
        val maxX = 7.2f
        val minZ = -5.4f
        val maxZ = 5.4f
        if (x in minX..maxX && z in minZ..maxZ) {
            return if (z >= 0f) {
                x to 8.2f
            } else {
                x to -9.5f
            }
        }
        return x to z
    }

    fun setPlayerWalkDestination(destX: Float, destZ: Float) {
        val playerInside = isInsideHouse(_playerX.value, _playerZ.value)
        val destInside = isInsideHouse(destX, destZ)

        if (playerInside && !destInside) {
            pendingSubWaypoint = destX to destZ
            walkTarget = FRONT_PORCH_X to FRONT_PORCH_Z
        } else if (!playerInside && destInside) {
            pendingSubWaypoint = destX to destZ
            walkTarget = FRONT_PORCH_X to FRONT_PORCH_Z
        } else {
            pendingSubWaypoint = null
            walkTarget = destX to destZ
        }
    }

    private fun routineTargetFor(sim: SimNpcState, hour: Int, idx: Int): Triple<Float, Float, RoutineActivity> {
        if (sim.role == SimRole.CHILD) {
            val crib = homeFurniture.value.firstOrNull { it.kind == FurnitureKind.CRIB }
            return if (hour >= 22 || hour < 7) {
                val (cx, cz) = crib?.let { homeGridToWorld(it.gridX, it.gridZ) } ?: (-3.0f to -2.5f)
                Triple(cx, cz, RoutineActivity.SLEEP)
            } else Triple(1.5f, 2.0f, RoutineActivity.PLAY)
        }
        if (sim.role == SimRole.SPOUSE) {
            val pairedTarget = activeSpouseRestTarget
            if (pairedTarget != null) {
                val act = if (_isSleeping.value) RoutineActivity.SLEEP else RoutineActivity.HOME_RELAX
                return Triple(pairedTarget.first, pairedTarget.second, act)
            }
            val bed = homeFurniture.value.firstOrNull { it.kind == FurnitureKind.BED }
            val (bedX, bedZ) = bed?.let {
                val (bx, bz) = homeGridToWorld(it.gridX, it.gridZ)
                // Stand right beside the bed inside the house rather than sleeping outside
                bx.coerceIn(-5.6f, 5.6f) to bz.coerceIn(-4.2f, 4.2f)
            } ?: (-4.1f to -3.3f)
            return when {
                hour >= 23 || hour < 7 -> Triple(bedX, bedZ, RoutineActivity.SLEEP)
                hour in 9..16 -> Triple(DistrictVenue.WORKPLACE.x, DistrictVenue.WORKPLACE.z + DistrictVenue.WORKPLACE.depth * 0.5f + 1.4f, RoutineActivity.WORK)
                else -> Triple(1.2f, 2.2f, RoutineActivity.HOME_RELAX)
            }
        }
        val bakkalDoorX = DistrictVenue.BAKKAL.x
        val bakkalDoorZ = DistrictVenue.BAKKAL.z + DistrictVenue.BAKKAL.depth * 0.5f + 1.4f
        return when (idx % 5) {
            0 -> when { // Defne
                hour in 8..13 -> Triple(-15.5f, -11.5f, RoutineActivity.COFFEE)
                hour in 14..16 -> Triple(bakkalDoorX, bakkalDoorZ, RoutineActivity.SHOPPING)
                hour in 17..19 -> Triple(-16.0f, 9.5f, RoutineActivity.STROLL)
                else -> Triple(-15.5f, -8.0f, RoutineActivity.HOME_RELAX)
            }
            1 -> when { // Mert
                hour in 9..17 -> Triple(16.2f, -11.2f, RoutineActivity.WORK)
                hour in 18..20 -> Triple(bakkalDoorX, bakkalDoorZ, RoutineActivity.SHOPPING)
                else -> Triple(15.5f, 8.2f, RoutineActivity.STROLL)
            }
            2 -> when { // Zeynep
                hour in 10..12 -> Triple(bakkalDoorX, bakkalDoorZ, RoutineActivity.SHOPPING)
                hour in 13..18 -> Triple(-1.2f, 16.5f, RoutineActivity.STROLL)
                else -> Triple(-15.0f, -12.0f, RoutineActivity.COFFEE)
            }
            3 -> Triple(-14.5f + sin(_worldTime.value * 0.14f) * 3.5f, 11.2f, RoutineActivity.STROLL)
            else -> Triple(14.5f + sin(_worldTime.value * 0.12f) * 2.5f, 10.5f, RoutineActivity.STROLL)
        }
    }

    private fun tickSimNeeds(profile: PlayerProfile) {
        needsTickCounter++
        val decay = computeNeedsDecay(
            NeedsDecayContext(
                tickNumber = needsTickCounter,
                traits = profile.traitList().toSet(),
                isSleeping = _isSleeping.value,
                isBathing = _isBathing.value,
                isSeated = _isSeated.value,
                hasActiveHomeActivity = _activeHomeActivity.value != null,
                isInsideHouse = isInsideHouse(_playerX.value, _playerZ.value),
                isInsideBuildingInterior = _activeInterior.value != null,
                isWorking = profile.isWorking,
                satietyShieldTicks = _satietyShieldTicks.value,
                energyShieldTicks = _energyShieldTicks.value
            )
        )
        if (decay.consumeSatietyShield && _satietyShieldTicks.value > 0) {
            _satietyShieldTicks.value = (_satietyShieldTicks.value - 1).coerceAtLeast(0)
        }
        if (decay.consumeEnergyShield && _energyShieldTicks.value > 0) {
            _energyShieldTicks.value = (_energyShieldTicks.value - 1).coerceAtLeast(0)
        }

        if (decay.hungerDelta == 0 && decay.energyDelta == 0 && decay.hygieneDelta == 0 &&
            decay.funDelta == 0 && decay.socialDelta == 0
        ) {
            return
        }

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "hunger" to (profile.hunger + decay.hungerDelta).coerceIn(0, 100),
                    "energy" to (profile.energy + decay.energyDelta).coerceIn(0, 100),
                    "hygiene" to (profile.hygiene + decay.hygieneDelta).coerceIn(0, 100),
                    "funNeed" to (profile.funNeed + decay.funDelta).coerceIn(0, 100),
                    "socialNeed" to (profile.socialNeed + decay.socialDelta).coerceIn(0, 100)
                )
            )
        }
    }

    private fun onNewSimDay(dayNumber: Int) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val scheduledCase = buildDynamicCourtCases(
            profile = profile,
            manuscripts = manuscripts.value,
            ownedRealEstate = _ownedRealEstate.value,
            ownedBusinesses = _ownedBusinesses.value,
            simDay = dayNumber
        ).firstOrNull()
        viewModelScope.launch {
            if (profile.spouseName.isNotBlank()) {
                val dailySpouseIncome = 2200L
                if (profile.prenupSigned) {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf("spouseMoney" to (profile.spouseMoney + dailySpouseIncome))
                    )
                } else {
                    val half = dailySpouseIncome / 2L
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "spouseMoney" to (profile.spouseMoney + half),
                            "money" to (profile.money + half)
                        )
                    )
                    showToast("Gün $dayNumber · ${profile.spouseName} maaş katkısı: +$half ₺", "#4F6F61")
                }
            }
            if (scheduledCase != null && (profile.careerEnum() == SimCareer.JUDGE || scheduledCase.isPersonalPlayerCase)) {
                showToast(
                    "Gün $dayNumber Adliye Celbi: ${scheduledCase.scheduledTimeLabel} · ${scheduledCase.title}",
                    "#8C6B32"
                )
            }
        }
        advanceHomeWorkLifeForNewDay(dayNumber)
    }

    private fun tickCareerShift(profile: PlayerProfile) {
        val career = profile.careerEnum()
        val traits = profile.traitList()
        val ambitiousBonus = if (traits.contains(SimTrait.AMBITIOUS) || profile.aspirationEnum() == SimAspiration.TYCOON) 1.22f else 1.0f
        val nextProg = (profile.workProgress + 16).coerceAtMost(100)
        if (nextProg >= 48 && !shiftEventShownThisShift && _activeWorkShiftEvent.value == null) {
            shiftEventShownThisShift = true
            val event = WORK_SHIFT_EVENTS[(_workStreak.value + profile.careerLevel) % WORK_SHIFT_EVENTS.size]
            _activeWorkShiftEvent.value = event
        }
        viewModelScope.launch {
            if (nextProg >= 100) {
                val newStreak = _workStreak.value + 1
                _workStreak.value = newStreak
                val streakMult = 1.0f + (workStreakBonusPct(newStreak) / 100f)
                val hwWork = _workLifeState.value
                val hwHome = _homeLifeState.value
                val perfMod = HomeWorkLifeCalculator.computeWorkPerformanceModifier(
                    home = hwHome,
                    work = hwWork,
                    energy = profile.energy,
                    hunger = profile.hunger
                )
                val nextPerf = (hwWork.performanceScore + (perfMod / 3).coerceIn(-6, 8)).coerceIn(20, 100)
                val raiseMult = 1.0f + (hwWork.salaryBonusPct / 100f)
                val perfMult = (0.85f + (nextPerf / 320f)).coerceIn(0.85f, 1.18f)
                val pay = ((career.baseSalary + (profile.careerLevel - 1) * 260L) * ambitiousBonus * streakMult * raiseMult * perfMult).toLong()
                val nextLevel = (profile.careerLevel + 1).coerceAtMost(5)
                val promoted = nextLevel > profile.careerLevel
                shiftEventShownThisShift = false
                val shiftEnergyCost = if (traits.contains(SimTrait.ACTIVE)) 5 else 7
                _workLifeState.value = hwWork.copy(
                    performanceScore = nextPerf,
                    pendingPaycheck = hwWork.pendingPaycheck + (pay / 3L).coerceAtLeast(150L)
                )
                _homeLifeState.value = hwHome.copy(stress = (hwHome.stress + 6).coerceIn(0, 100))
                persistHomeWorkLifeState()
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "isWorking" to false,
                        "workProgress" to 0,
                        "careerLevel" to nextLevel,
                        "money" to (profile.money + pay),
                        "energy" to (profile.energy - shiftEnergyCost).coerceAtLeast(15),
                        "reputation" to (profile.reputation + if (promoted) 15 else 5)
                    )
                )
                _activeActionLabel.value = null
                val streakNote = if (workStreakBonusPct(newStreak) > 0) " · ${workStreakLabel(newStreak)}" else ""
                val msg = if (promoted) "Terfi aldın! Seviye $nextLevel · +$pay ₺ maaş$streakNote" else "Mesai bitti! +$pay ₺ maaş$streakNote"
                showToast(msg, "#4F6F61")
            } else {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf("workProgress" to nextProg)
                )
            }
        }
    }

    fun resolveWorkShiftEvent(chooseA: Boolean) {
        val event = _activeWorkShiftEvent.value ?: return
        _activeWorkShiftEvent.value = null
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val bonusPay = if (chooseA) event.choiceABonusPay else event.choiceBBonusPay
        val inspGain = if (chooseA) event.choiceAInspiration else event.choiceBInspiration
        val energyDelta = if (chooseA) event.choiceAEnergyDelta else event.choiceBEnergyDelta
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + bonusPay),
                    "inspiration" to (profile.inspiration + inspGain).coerceAtMost(100),
                    "energy" to (profile.energy + energyDelta).coerceIn(5, 100)
                )
            )
        }
        val label = if (chooseA) event.choiceALabel else event.choiceBLabel
        showToast("Mesai kararı: $label (+$inspGain İlham)", "#2E8B57")
    }

    fun dismissWorkShiftEvent() {
        _activeWorkShiftEvent.value = null
    }

    fun runNeighborhoodGig(gig: NeighborhoodGig) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val reqId = gig.requiredShopkeeperId
        if (reqId != null && (_shopkeeperLoyalty.value[reqId] ?: 0) < gig.minLoyalty) {
            showToast("${gig.employerName} ile ${gig.minLoyalty} müdavimlik puanı gerekiyor.", "#A84A35")
            return
        }
        if (profile.energy < gig.energyCost) {
            showToast("Ek iş için biraz dinlenmen gerekiyor (${gig.energyCost} enerji).", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + gig.pay),
                    "energy" to (profile.energy - gig.energyCost).coerceAtLeast(5),
                    "inspiration" to (profile.inspiration + gig.inspirationGain).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + gig.funGain).coerceAtMost(100),
                    "reputation" to (profile.reputation + 4)
                )
            )
        }
        _workStreak.value = _workStreak.value + 1
        if (reqId != null) {
            val keeper = com.example.data.model.ALL_SHOPKEEPERS.firstOrNull { it.id == reqId }
            keeper?.let { bumpShopkeeperLoyalty(it, 1) }
        }
        showToast("${gig.title} tamamlandı! +${gig.pay} ₺ · +${gig.inspirationGain} İlham", "#2E8B57")
    }

    fun payHomeBill(bill: HomeBillItem) {
        if (bill.isPaid) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < bill.amount) {
            showToast("Bu faturayı ödemek için ₺${bill.amount} gerekiyor.", "#A84A35")
            return
        }
        val updated = _homeBills.value.map { if (it.id == bill.id) it.copy(isPaid = true) else it }
        _homeBills.value = updated
        val allPaid = updated.all { it.isPaid }
        val creditGain = if (allPaid) 5 else 2
        _creditScore.value = (_creditScore.value + creditGain).coerceAtMost(100)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - bill.amount).coerceAtLeast(0L),
                    "reputation" to (profile.reputation + if (allPaid) 10 else 3)
                )
            )
        }
        val msg = if (allPaid) {
            "Süleyman Bey: “Tüm ödemeler tamam, eline sağlık!” (+10 İtibar, +$creditGain Kredi)"
        } else {
            "${bill.title} ödendi! (₺${bill.amount})"
        }
        showToast(msg, "#2E8B57")
    }

    fun deferHomeBill(bill: HomeBillItem) {
        if (bill.isPaid || bill.isDeferred) return
        _homeBills.value = _homeBills.value.map {
            if (it.id == bill.id) it.copy(isDeferred = true, dueDaysLeft = it.dueDaysLeft + 2, amount = it.amount + 20L) else it
        }
        _creditScore.value = (_creditScore.value - 2).coerceAtLeast(20)
        showToast("Süleyman Bey: “Olur evladım, 2 gün erteledim (+20 ₺).”", "#D4882A")
    }

    fun payAllHomeBills() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val total = _homeBills.value.filter { !it.isPaid }.sumOf { it.amount }
        if (total <= 0L) return
        if (profile.money < total) {
            showToast("Tümünü ödemek için ₺$total gerekiyor.", "#A84A35")
            return
        }
        _homeBills.value = _homeBills.value.map { it.copy(isPaid = true) }
        _creditScore.value = (_creditScore.value + 6).coerceAtMost(100)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - total).coerceAtLeast(0L),
                    "reputation" to (profile.reputation + 10)
                )
            )
        }
        showToast("Tüm kira & faturalar ödendi! (-₺$total · +10 İtibar)", "#2E8B57")
    }

    fun changeTenantProfile(estate: RealEstateType, newProfile: TenantProfile) {
        val current = _tenantLeases.value[estate.name] ?: createDefaultTenantLease(estate)
        val fresh = createDefaultTenantLease(estate, newProfile).copy(
            rentRaisedPct = current.rentRaisedPct
        )
        _tenantLeases.value = _tenantLeases.value + (estate.name to fresh)
        showToast("${estate.label} yeni kiracısı: ${fresh.tenantName} (${newProfile.label})", "#2F6E7E")
    }

    fun repairTenantProperty(estate: RealEstateType) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val lease = _tenantLeases.value[estate.name] ?: return
        if (profile.money < lease.maintenanceCost) {
            showToast("Bakım için ₺${lease.maintenanceCost} gerekiyor.", "#A84A35")
            return
        }
        _tenantLeases.value = _tenantLeases.value + (estate.name to applyMaintenanceToLease(lease))
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money - lease.maintenanceCost).coerceAtLeast(0L))
            )
        }
        showToast("${estate.label} bakımı yapıldı! Kiracı memnuniyeti arttı.", "#2E8B57")
    }

    fun raiseTenantRent(estate: RealEstateType) {
        val lease = _tenantLeases.value[estate.name] ?: return
        val updated = applyRentRaiseToLease(lease)
        _tenantLeases.value = _tenantLeases.value + (estate.name to updated)
        val warn = if (updated.satisfaction < 45) " Kiracı şikâyetçi!" else ""
        showToast("${estate.label} kirası +%10 güncellendi (Memnuniyet %${updated.satisfaction}).$warn", "#D4882A")
    }

    // --- 3D Touch, Orbit, Zoom & Ray Picking ---

    fun onOrbitDrag(deltaYaw: Float, deltaPitch: Float) {
        _cameraYaw.value += deltaYaw
        _cameraPitchOffset.value = (_cameraPitchOffset.value + deltaPitch).coerceIn(-0.35f, 0.55f)
    }

    fun onPinchZoom(scaleFactor: Float) {
        _cameraZoom.value = (_cameraZoom.value * scaleFactor).coerceIn(0.48f, 2.35f)
    }

    fun cycleCameraMode() {
        val next = _cameraMode.value.next()
        _cameraMode.value = next
        _cameraPitchOffset.value = 0f
        _cameraZoom.value = 1.0f
        showToast("Kamera: ${next.label}", "#2F6E7E")
    }

    fun cycleWallVisibility() {
        val next = _wallVisibility.value.next()
        _wallVisibility.value = next
        showToast("Duvar Görünümü: ${next.label}", "#1B2A38")
    }

    fun rotateCamera(delta: Float) {
        _cameraYaw.value += delta
    }

    fun rotatePlayer(delta: Float) {
        _playerFacing.value += delta
    }

    fun adjustZoom(delta: Float) {
        _cameraZoom.value = (_cameraZoom.value + delta).coerceIn(0.48f, 2.35f)
    }

    fun setJoystick(dx: Float, dy: Float) {
        joystickX = dx.coerceIn(-1f, 1f)
        joystickY = dy.coerceIn(-1f, 1f)
    }

    fun toggleSprint() {
        _isSprinting.value = !_isSprinting.value
    }

    fun cycleSimSpeed() {
        val all = SimSpeed.entries
        val next = all[(_simSpeed.value.ordinal + 1) % all.size]
        _simSpeed.value = next
        showToast("Simülasyon Hızı: ${next.label}", "#2F6E7E")
    }

    fun cycleTimeMood() {
        val next = _timeMood.value.next()
        _timeMood.value = next
        _simMinuteOfDay.value = next.displayHour * 60
        showToast("Saat: ${next.displayHour}:00 · ${next.label}", "#1B2A38")
    }

    fun cycleWeather() {
        val next = _weatherKind.value.next()
        _weatherKind.value = next
        showToast("Hava durumu: ${next.label}", "#2F6E7E")
    }

    fun toggleDoor(wall: HomeWallSegment) {
        if (wall.kind != WallKind.DOOR) return
        val current = _openDoorIds.value
        val opening = wall.id !in current
        _openDoorIds.value = if (opening) current + wall.id else current - wall.id
        showToast(if (opening) "Kapı açıldı." else "Kapı kapatıldı.", if (opening) "#4F6F61" else "#1B2A38")
    }

    fun onRayPick(result: RayPickResult) {
        if (_isBuildMode.value) {
            handleBuildPick(result)
            return
        }
        when (result) {
            is RayPickResult.PickedSim -> {
                _selectedResident.value = null
                _selectedShopkeeper.value = null
                _worldTapTarget.value = WorldTapTarget.NpcSim(result.sim)
            }
            is RayPickResult.PickedOnlinePlayer -> {
                _selectedResident.value = null
                _selectedShopkeeper.value = null
                _worldTapTarget.value = WorldTapTarget.OnlinePlayer(result.player)
            }
            is RayPickResult.PickedPolitician -> {
                _selectedResident.value = null
                _selectedShopkeeper.value = null
                _worldTapTarget.value = WorldTapTarget.Politician(result.politician)
            }
            is RayPickResult.PickedShopkeeper -> {
                _worldTapTarget.value = null
                _activeBakkalShop.value = null
                _selectedResident.value = null
                _selectedShopkeeper.value = result.shopkeeper
            }
            is RayPickResult.PickedResident -> {
                _worldTapTarget.value = null
                _activeBakkalShop.value = null
                _selectedShopkeeper.value = null
                _selectedResident.value = result.resident
            }
            is RayPickResult.PickedCat -> {
                _worldTapTarget.value = WorldTapTarget.StreetCat(result.cat)
            }
            is RayPickResult.PickedDoor -> {
                toggleDoor(result.wall)
            }
            is RayPickResult.PickedFurniture -> {
                _worldTapTarget.value = WorldTapTarget.HomeFurniture(result.item)
            }
            is RayPickResult.PickedVenue -> {
                _worldTapTarget.value = WorldTapTarget.NeighborhoodVenue(result.venue)
            }
            is RayPickResult.PickedVehicle -> {
                _worldTapTarget.value = WorldTapTarget.Vehicle(result.vehicle)
            }
            is RayPickResult.PickedForeignSpot -> {
                val foreignRoute = _dockedForeignRoute.value ?: return
                clearTourState()
                _foreignStopPrompt.value = null
                _worldTapTarget.value = null
                pendingFurnitureUse = null
                pendingSimInteract = null
                pendingVenueInteract = null
                pendingFerrySpot = null
                when (result.spot) {
                    ForeignPlazaSpot.CAFE -> writeAtForeignCityCafe(foreignRoute)
                    ForeignPlazaSpot.PUBLISHER -> {
                        pendingForeignSpot = ForeignPlazaSpot.PUBLISHER
                        setPlayerWalkDestination(9.5f, -70.8f)
                        _activeActionLabel.value = "${foreignRoute.publisherHouseName} binasına yürünüyor"
                    }
                    ForeignPlazaSpot.LANDMARK -> exploreForeignCityLandmark(foreignRoute)
                }
            }
            is RayPickResult.PickedFerrySpot -> {
                val ferryRoute = _dockedFerryRoute.value ?: return
                clearTourState()
                _worldTapTarget.value = null
                pendingFurnitureUse = null
                pendingSimInteract = null
                pendingVenueInteract = null
                pendingForeignSpot = null
                when (result.spot) {
                    ForeignPlazaSpot.LANDMARK -> exploreRemoteFerryLandmark(ferryRoute)
                    ForeignPlazaSpot.CAFE -> writeAtRemoteFerryCafe(ferryRoute)
                    ForeignPlazaSpot.PUBLISHER -> {
                        val (px, pz) = ferryPublisherSpotFor(ferryRoute)
                        pendingFerrySpot = ForeignPlazaSpot.PUBLISHER
                        setPlayerWalkDestination(px, pz)
                        _activeActionLabel.value = "${ferryRoute.publisherHouseName} binasına yürünüyor"
                    }
                }
            }
            is RayPickResult.PickedFerryVenueSpot -> {
                walkToFerrySpot(result.spot)
            }
            is RayPickResult.PickedForeignVenueSpot -> {
                walkToForeignSpot(result.spot)
            }
            is RayPickResult.PickedInteriorStation -> {
                walkToInteriorStation(result.station)
            }
            is RayPickResult.PickedPool -> {
                _worldTapTarget.value = WorldTapTarget.SwimmingPool
            }
            is RayPickResult.PickedGround -> {
                _worldTapTarget.value = null
                _foreignStopPrompt.value = null
                pendingFurnitureUse = null
                pendingSimInteract = null
                pendingVenueInteract = null
                pendingForeignSpot = null
                pendingFerrySpot = null
                pendingFerryVenueSpot = null
                pendingForeignVenueSpot = null
                pendingInteriorStation = null
                clearTourState()
                val interior = _activeInterior.value
                val dockedForeign = _dockedForeignRoute.value
                val dockedFerry = _dockedFerryRoute.value
                val (targetX, targetZ) = when {
                    interior != null -> result.x.coerceIn(INTERIOR_MIN_X, INTERIOR_MAX_X) to result.z.coerceIn(INTERIOR_MIN_Z, INTERIOR_MAX_Z)
                    dockedForeign != null -> clampAndResolveForeignWalk(dockedForeign, _playerX.value, _playerZ.value, result.x, result.z)
                    dockedFerry != null -> ferryWalkBounds(dockedFerry, _playerX.value, _playerZ.value, result.x, result.z)
                    else -> result.x.coerceIn(-55f, 55f) to result.z.coerceIn(-39f, 28f)
                }
                setPlayerWalkDestination(targetX, targetZ)
            }
            else -> Unit
        }
    }

    private fun handleBuildPick(result: RayPickResult) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        when (result) {
            is RayPickResult.PickedFurniture -> {
                if (_buildTool.value == BuildTool.BULLDOZE) {
                    sellSelectedItem(result.item)
                } else {
                    _selectedFurnitureId.value = result.item.id
                    _movingFurnitureId.value = null
                }
            }
            is RayPickResult.PickedWallEdge -> {
                when (_buildTool.value) {
                    BuildTool.WALL_SOLID, BuildTool.WALL_DOOR, BuildTool.WALL_WINDOW -> {
                        val kind = when (_buildTool.value) {
                            BuildTool.WALL_DOOR -> WallKind.DOOR
                            BuildTool.WALL_WINDOW -> WallKind.WINDOW
                            else -> WallKind.SOLID
                        }
                        placeOrUpgradeWall(profile, result.gx, result.gz, result.orientation, kind, result.existing)
                    }
                    BuildTool.BULLDOZE -> {
                        result.existing?.let { wall ->
                            viewModelScope.launch {
                                repository.deleteHomeWall(wall.id)
                                repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money + 70L)))
                                showToast("Duvar kaldırıldı (+70 ₺)", "#C99A4E")
                            }
                        }
                    }
                    else -> Unit
                }
            }
            is RayPickResult.PickedHomeTile -> {
                val movingId = _movingFurnitureId.value
                if (movingId != null) {
                    moveFurnitureToTile(movingId, result.gx, result.gz)
                    return
                }
                val invPlace = _pendingInventoryPlace.value
                if (invPlace != null) {
                    placeInventoryFurnitureAt(invPlace, result.gx, result.gz)
                    return
                }
                when (_buildTool.value) {
                    BuildTool.FURNITURE -> placeNewFurnitureAt(profile, result.gx, result.gz)
                    BuildTool.ROOM_PRESET -> placeRoomPresetAt(profile, result.gx, result.gz)
                    else -> Unit
                }
            }
            else -> Unit
        }
    }

    // --- Build Mode: Walls, Doors, Windows, Room Presets & Furniture ---

    fun enterBuildMode(selectedItemId: String? = null) {
        _worldTapTarget.value = null
        _isSeated.value = false
        _isSleeping.value = false
        _activePanel.value = ActivePanel.NONE
        _activeDrawer.value = HudDrawerTab.BUILD
        _isBuildMode.value = true
        _selectedFurnitureId.value = selectedItemId
        _movingFurnitureId.value = null
        _pendingInventoryPlace.value = null
        walkTarget = null
        pendingSubWaypoint = null
    }

    fun exitBuildMode() {
        _isBuildMode.value = false
        _selectedFurnitureId.value = null
        _movingFurnitureId.value = null
        _pendingInventoryPlace.value = null
        if (_activeDrawer.value == HudDrawerTab.BUILD) {
            _activeDrawer.value = HudDrawerTab.NONE
        }
    }

    fun selectBuildTool(tool: BuildTool) {
        _buildTool.value = tool
        _movingFurnitureId.value = null
        _pendingInventoryPlace.value = null
    }

    fun selectBuildKind(kind: FurnitureKind) {
        _buildTool.value = BuildTool.FURNITURE
        _selectedBuildKind.value = kind
        _selectedFurnitureId.value = null
        _movingFurnitureId.value = null
        _pendingInventoryPlace.value = null
    }

    fun selectRoomPreset(preset: RoomPreset) {
        _buildTool.value = BuildTool.ROOM_PRESET
        _selectedRoomPreset.value = preset
    }

    fun rotateBuild() {
        _buildRotation.value = (_buildRotation.value + 1) % 4
    }

    fun startMovingSelectedFurniture(item: PlacedFurniture) {
        _selectedFurnitureId.value = item.id
        _movingFurnitureId.value = item.id
        _buildTool.value = BuildTool.FURNITURE
        showToast("Yeni konuma yerleştirmek için boş bir kareye dokun.", "#2F6E7E")
    }

    fun clearSelectedFurniture() {
        _selectedFurnitureId.value = null
        _movingFurnitureId.value = null
    }

    private fun moveFurnitureToTile(itemId: String, gx: Int, gz: Int) {
        val item = homeFurniture.value.firstOrNull { it.id == itemId } ?: return
        val occupied = homeFurniture.value.any { it.id != itemId && it.gridX == gx && it.gridZ == gz }
        if (occupied) {
            showToast("Bu karede başka bir eşya var.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.upsertHomeFurniture(item.copy(gridX = gx, gridZ = gz))
            _movingFurnitureId.value = null
            showToast("${item.kind.label} taşındı!", "#4F6F61")
        }
    }

    private fun placeNewFurnitureAt(profile: PlayerProfile, gx: Int, gz: Int) {
        val existing = homeFurniture.value.firstOrNull { it.gridX == gx && it.gridZ == gz }
        if (existing != null) {
            _selectedFurnitureId.value = existing.id
            return
        }
        val kind = _selectedBuildKind.value
        val discount = if (profile.aspirationEnum() == SimAspiration.ARCHITECT) 0.85f else 1.0f
        val cost = (kind.price * discount).toLong()
        if (profile.money < cost) {
            showToast("${kind.label} için $cost ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            val newId = "furn_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - cost)))
            repository.upsertHomeFurniture(
                PlacedFurniture(
                    id = newId,
                    userId = currentUserId,
                    kind = kind,
                    gridX = gx,
                    gridZ = gz,
                    rotationQuarter = _buildRotation.value
                )
            )
            showToast("${kind.label} yerleştirildi!", "#4F6F61")
        }
    }

    private fun placeInventoryFurnitureAt(invItem: InventoryItem, gx: Int, gz: Int) {
        val occupied = homeFurniture.value.any { it.gridX == gx && it.gridZ == gz }
        if (occupied) {
            showToast("Bu kare dolu, boş bir kareye dokun.", "#A84A35")
            return
        }
        val kind = FurnitureKind.entries.firstOrNull { it.name == invItem.refKey } ?: return
        viewModelScope.launch {
            val newId = "furn_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}"
            repository.upsertHomeFurniture(
                PlacedFurniture(
                    id = newId,
                    userId = currentUserId,
                    kind = kind,
                    gridX = gx,
                    gridZ = gz,
                    rotationQuarter = _buildRotation.value
                )
            )
            repository.consumeInventoryItem(invItem)
            _pendingInventoryPlace.value = null
            showToast("Envanterden ${kind.label} yerleştirildi!", "#4F6F61")
        }
    }

    private fun placeOrUpgradeWall(
        profile: PlayerProfile,
        gx: Int,
        gz: Int,
        orientation: WallOrientation,
        kind: WallKind,
        existing: HomeWallSegment?
    ) {
        if (existing?.kind == kind) return
        val netCost = (kind.price - (existing?.kind?.price ?: 0L)).coerceAtLeast(0L)
        if (profile.money < netCost) {
            showToast("${kind.label} için $netCost ₺ gerekli.", "#A84A35")
            return
        }
        val wallId = existing?.id ?: "w_${currentUserId}_${orientation.name}_${gx}_${gz}"
        viewModelScope.launch {
            if (netCost > 0L) {
                repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - netCost)))
            }
            repository.upsertHomeWall(HomeWallSegment(wallId, currentUserId, gx, gz, orientation, kind))
            val toastText = if (existing != null) {
                "${existing.kind.label} -> ${kind.label} dönüştürüldü!"
            } else {
                "${kind.label} eklendi!"
            }
            showToast(toastText, "#4F6F61")
        }
    }

    private fun placeRoomPresetAt(profile: PlayerProfile, startX: Int, startZ: Int) {
        val preset = _selectedRoomPreset.value
        val gx0 = startX.coerceIn(0, HOME_GRID_COLS - preset.wTiles)
        val gz0 = startZ.coerceIn(0, HOME_GRID_ROWS - preset.dTiles)
        if (profile.money < preset.price) {
            showToast("${preset.label} için ${preset.price} ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - preset.price)))
            for (x in gx0 until (gx0 + preset.wTiles)) {
                val nKind = if (x == gx0 + 1) WallKind.WINDOW else WallKind.SOLID
                val sKind = if (x == gx0 + 1) WallKind.DOOR else WallKind.SOLID
                repository.upsertHomeWall(HomeWallSegment("w_${currentUserId}_N_${x}_${gz0}", currentUserId, x, gz0, WallOrientation.NORTH, nKind))
                repository.upsertHomeWall(HomeWallSegment("w_${currentUserId}_N_${x}_${gz0 + preset.dTiles}", currentUserId, x, gz0 + preset.dTiles, WallOrientation.NORTH, sKind))
            }
            for (z in gz0 until (gz0 + preset.dTiles)) {
                repository.upsertHomeWall(HomeWallSegment("w_${currentUserId}_W_${gx0}_${z}", currentUserId, gx0, z, WallOrientation.WEST, WallKind.SOLID))
                repository.upsertHomeWall(HomeWallSegment("w_${currentUserId}_W_${gx0 + preset.wTiles}_${z}", currentUserId, gx0 + preset.wTiles, z, WallOrientation.WEST, WallKind.SOLID))
            }
            val furnList = when (preset) {
                RoomPreset.BEDROOM -> listOf(FurnitureKind.BED to (gx0 to gz0), FurnitureKind.LAMP to (gx0 + 1 to gz0))
                RoomPreset.KITCHEN -> listOf(FurnitureKind.FRIDGE to (gx0 to gz0), FurnitureKind.STOVE to (gx0 + 1 to gz0))
                RoomPreset.BATHROOM -> listOf(FurnitureKind.SHOWER to (gx0 to gz0), FurnitureKind.TOILET to (gx0 + 1 to gz0))
                RoomPreset.STUDY -> listOf(FurnitureKind.DESK to (gx0 to gz0), FurnitureKind.BOOKCASE to (gx0 + 1 to gz0))
            }
            for ((kind, pos) in furnList) {
                val occupied = homeFurniture.value.any { it.gridX == pos.first && it.gridZ == pos.second }
                if (!occupied) {
                    repository.upsertHomeFurniture(
                        PlacedFurniture("furn_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}", currentUserId, kind, pos.first, pos.second, 0)
                    )
                }
            }
            showToast("${preset.label} inşa edildi!", "#4F6F61")
        }
    }

    fun rotateSelectedItem(item: PlacedFurniture) {
        viewModelScope.launch {
            repository.upsertHomeFurniture(item.copy(rotationQuarter = (item.rotationQuarter + 1) % 4))
        }
    }

    fun storeFurnitureToInventory(item: PlacedFurniture) {
        viewModelScope.launch {
            repository.deleteHomeFurniture(item.id)
            repository.addInventoryItem(
                userId = currentUserId,
                category = InventoryCategory.FURNITURE,
                refKey = item.kind.name,
                title = item.kind.label,
                value = item.kind.price
            )
            _selectedFurnitureId.value = null
            _worldTapTarget.value = null
            showToast("${item.kind.label} envantere kaldırıldı.", "#2F6E7E")
        }
    }

    fun sellSelectedItem(item: PlacedFurniture) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val refund = (item.kind.price * 0.7f).toLong()
        viewModelScope.launch {
            repository.deleteHomeFurniture(item.id)
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money + refund)))
            _selectedFurnitureId.value = null
            showToast("${item.kind.label} satıldı (+${refund} ₺).", "#C99A4E")
        }
    }

    fun applyHomeFloor(style: HomeFloorStyle) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.homeFloorStyle == style.name) return
        if (profile.money < style.price) {
            showToast("${style.label} için ${style.price} ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - style.price), "homeFloorStyle" to style.name))
            showToast("Zemin ${style.label} olarak güncellendi!", "#4F6F61")
        }
    }

    fun applyHomeWall(style: HomeWallStyle) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.homeWallStyle == style.name) return
        if (profile.money < style.price) {
            showToast("${style.label} için ${style.price} ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - style.price), "homeWallStyle" to style.name))
            showToast("Duvar ${style.label} olarak boyandı!", "#4F6F61")
        }
    }

    fun upgradeHomeTier() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.homeTier >= 5) {
            showToast("Evin zaten en görkemli Boğaz Yalısı seviyesinde!", "#C99A4E")
            return
        }
        val nextTier = profile.homeTier + 1
        val nextSpec = homeTierSpecFor(nextTier)
        val cost = nextSpec.upgradeCost
        if (profile.money < cost) {
            showToast("${nextSpec.title} yükseltmesi için $cost ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - cost),
                    "homeTier" to nextTier,
                    "reputation" to (profile.reputation + if (nextTier >= 4) 35 else 18)
                )
            )
            val msg = if (nextSpec.hasPool) {
                "Tebrikler! ${nextSpec.title} & Havuz açıldı! 🏊"
            } else {
                "Evin ${nextSpec.title} seviyesine yükseldi!"
            }
            showToast(msg, "#C99A4E")
        }
    }

    fun upgradeToModernStarterHome() {
        viewModelScope.launch {
            val result = repository.resetToModernStarterHome(currentUserId)
            if (result.isSuccess) {
                _openDoorIds.value = emptySet()
                _selectedFurnitureId.value = null
                _movingFurnitureId.value = null
                _playerX.value = FRONT_PORCH_X
                _playerZ.value = FRONT_PORCH_Z
                _playerFacing.value = kotlin.math.PI.toFloat()
                walkTarget = null
                pendingSubWaypoint = null
                showToast("Modern 6 bölümlü ev planı yüklendi! Kapılara dokunarak açıp kapatabilirsin.", "#4F6F61")
            } else {
                showToast("Ev planı güncellenemedi.", "#A84A35")
            }
        }
    }

    // --- Interactive Sims 4 Furniture, Venues, Career & Inventory ---

    fun useFurniture(item: PlacedFurniture) {
        useFurnitureInternal(item, withSpouse = false)
    }

    fun useFurnitureWithSpouse(item: PlacedFurniture) {
        useFurnitureInternal(item, withSpouse = true)
    }

    private fun useFurnitureInternal(item: PlacedFurniture, withSpouse: Boolean) {
        _worldTapTarget.value = null
        cancelActiveActivity(silent = true)
        val (standX, standZ) = furnitureFrontSpot(item)
        val dist = hypot(_playerX.value - standX, _playerZ.value - standZ)
        if (dist > 2.2f) {
            pendingFurnitureUse = item
            pendingFurnitureWithSpouse = withSpouse
            setPlayerWalkDestination(standX, standZ)
            _activeActionLabel.value = "${item.kind.label} yanına gidiliyor"
        } else {
            executeFurnitureEffect(item, withSpouse = withSpouse)
        }
    }

    private fun executeFurnitureEffect(
        item: PlacedFurniture,
        withSpouse: Boolean = false,
        eatingServedMeal: Boolean = false
    ) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (item.kind == FurnitureKind.DESK) {
            openWritingDesk(VenueId.STUDIO, null)
            return
        }
        val (fx, fz) = homeGridToWorld(item.gridX, item.gridZ)
        val (standX, standZ) = furnitureFrontSpot(item)
        val rotRad = (item.rotationQuarter * (PI / 2.0)).toFloat()
        val cosR = kotlin.math.cos(rotRad)
        val sinR = kotlin.math.sin(rotRad)
        val hasSpouse = withSpouse && profile.spouseName.isNotBlank()
        val spouseLabel = if (hasSpouse) profile.spouseName else ""

        _isSleeping.value = false
        _isBathing.value = false
        _isSeated.value = false
        activeSpouseRestTarget = null
        activityDbSyncAccum = 0f
        actionResetMs = 0L

        when (item.kind) {
            FurnitureKind.BED -> {
                val playerOffsetX = if (hasSpouse) -0.30f else 0f
                _playerX.value = fx + playerOffsetX * cosR
                _playerZ.value = fz - playerOffsetX * sinR
                _playerFacing.value = rotRad
                _isSleeping.value = true
                if (hasSpouse) {
                    val spouseOffsetX = 0.30f
                    activeSpouseRestTarget = (fx + spouseOffsetX * cosR) to (fz - spouseOffsetX * sinR)
                }
                val prevSpeed = _simSpeed.value
                savedSpeedBeforeSleep = prevSpeed
                val targetSpeed = if (profile.energy < 60) SimSpeed.ULTRA else SimSpeed.FAST
                _simSpeed.value = targetSpeed
                val missing = (100 - profile.energy).coerceAtLeast(15)
                val duration = (missing / (if (hasSpouse) 14f else 11.5f)).coerceIn(3.5f, 8.5f)
                val secTarget = if (hasSpouse) (profile.socialNeed + 28).coerceAtMost(100) else profile.socialNeed
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = if (hasSpouse) "$spouseLabel ile uyuyorsun" else "Uyuyorsun",
                    needLabel = "Enerji",
                    needField = "energy",
                    secondaryNeedField = if (hasSpouse) "socialNeed" else null,
                    durationSec = duration,
                    startValue = profile.energy,
                    targetValue = 100,
                    currentValue = profile.energy,
                    secondaryStartValue = profile.socialNeed,
                    secondaryTargetValue = secTarget,
                    withSpouseName = spouseLabel,
                    isSleepSpeedBoosted = true
                )
                _activeActionLabel.value = if (hasSpouse) "$spouseLabel ile Uyku" else "Uyuyor"
                showToast(
                    if (hasSpouse) "$spouseLabel ile uyuyorsun. Zaman hızlandırıldı ♥"
                    else "Yatağa uzandın. Zaman hızlandırıldı, enerji dolunca uyanacaksın.",
                    "#4F6F61"
                )
            }
            FurnitureKind.SOFA -> {
                val playerOffsetX = if (hasSpouse) -0.34f else 0f
                _playerX.value = fx + playerOffsetX * cosR
                _playerZ.value = fz - playerOffsetX * sinR
                _playerFacing.value = rotRad
                _isSeated.value = true
                if (hasSpouse) {
                    val spouseOffsetX = 0.34f
                    activeSpouseRestTarget = (fx + spouseOffsetX * cosR) to (fz - spouseOffsetX * sinR)
                }
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = if (hasSpouse) "$spouseLabel ile dinleniyorsun" else "Kanepede dinleniyorsun",
                    needLabel = "Enerji",
                    needField = "energy",
                    secondaryNeedField = if (hasSpouse) "socialNeed" else "funNeed",
                    durationSec = 4.0f,
                    startValue = profile.energy,
                    targetValue = (profile.energy + 28).coerceAtMost(100),
                    currentValue = profile.energy,
                    secondaryStartValue = if (hasSpouse) profile.socialNeed else profile.funNeed,
                    secondaryTargetValue = if (hasSpouse) (profile.socialNeed + 28).coerceAtMost(100) else (profile.funNeed + 22).coerceAtMost(100),
                    withSpouseName = spouseLabel
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.TV_UNIT -> {
                // Sit on nearest sofa facing TV if one is nearby!
                val nearestSofa = homeFurniture.value
                    .filter { it.kind == FurnitureKind.SOFA }
                    .minByOrNull { sofa ->
                        val (sx, sz) = homeGridToWorld(sofa.gridX, sofa.gridZ)
                        hypot(sx - fx, sz - fz)
                    }
                    ?.takeIf { sofa ->
                        val (sx, sz) = homeGridToWorld(sofa.gridX, sofa.gridZ)
                        hypot(sx - fx, sz - fz) <= 4.8f
                    }
                if (nearestSofa != null) {
                    val (sx, sz) = homeGridToWorld(nearestSofa.gridX, nearestSofa.gridZ)
                    _playerX.value = sx
                    _playerZ.value = sz
                    _playerFacing.value = atan2(fx - sx, fz - sz)
                    _isSeated.value = true
                } else {
                    _playerX.value = standX
                    _playerZ.value = standZ
                    _playerFacing.value = atan2(fx - standX, fz - standZ)
                }
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "Film izliyorsun",
                    needLabel = "Eğlence",
                    needField = "funNeed",
                    durationSec = 4.5f,
                    startValue = profile.funNeed,
                    targetValue = (profile.funNeed + 36).coerceAtMost(100),
                    currentValue = profile.funNeed
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.SHOWER, FurnitureKind.BATHTUB -> {
                _playerX.value = fx
                _playerZ.value = fz
                _playerFacing.value = rotRad
                _isBathing.value = true
                val isTub = item.kind == FurnitureKind.BATHTUB
                val targetHygiene = (profile.hygiene + if (isTub) 70 else 65).coerceAtMost(100)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = if (isTub) "Köpüklü banyo yapıyorsun" else "Duş alıyorsun",
                    needLabel = "Hijyen",
                    needField = "hygiene",
                    secondaryNeedField = if (isTub) "funNeed" else null,
                    durationSec = if (isTub) 5.2f else 4.6f,
                    startValue = profile.hygiene,
                    targetValue = targetHygiene,
                    currentValue = profile.hygiene,
                    secondaryStartValue = profile.funNeed,
                    secondaryTargetValue = (profile.funNeed + 20).coerceAtMost(100)
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.STOVE, FurnitureKind.FRIDGE -> {
                _activeKitchenFurniture.value = item
            }
            FurnitureKind.ESPRESSO -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "Taze espresso hazırlanıyor",
                    needLabel = "Enerji",
                    needField = "energy",
                    secondaryNeedField = "inspiration",
                    durationSec = 3.0f,
                    startValue = profile.energy,
                    targetValue = (profile.energy + 26).coerceAtMost(100),
                    currentValue = profile.energy,
                    secondaryStartValue = profile.inspiration,
                    secondaryTargetValue = (profile.inspiration + 14).coerceAtMost(100)
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.TOILET -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "El yüz yıkıyorsun",
                    needLabel = "Hijyen",
                    needField = "hygiene",
                    durationSec = 2.6f,
                    startValue = profile.hygiene,
                    targetValue = (profile.hygiene + 30).coerceAtMost(100),
                    currentValue = profile.hygiene
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.BOOKCASE -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "Kitap okuyorsun",
                    needLabel = "İlham",
                    needField = "inspiration",
                    secondaryNeedField = "funNeed",
                    durationSec = 4.2f,
                    startValue = profile.inspiration,
                    targetValue = (profile.inspiration + 26).coerceAtMost(100),
                    currentValue = profile.inspiration,
                    secondaryStartValue = profile.funNeed,
                    secondaryTargetValue = (profile.funNeed + 20).coerceAtMost(100)
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.EASEL -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "Tablo çiziyorsun",
                    needLabel = "İlham",
                    needField = "inspiration",
                    secondaryNeedField = "funNeed",
                    durationSec = 4.6f,
                    startValue = profile.inspiration,
                    targetValue = (profile.inspiration + 28).coerceAtMost(100),
                    currentValue = profile.inspiration,
                    secondaryStartValue = profile.funNeed,
                    secondaryTargetValue = (profile.funNeed + 20).coerceAtMost(100)
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.PIANO -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "Piyano çalıyorsun",
                    needLabel = "Eğlence",
                    needField = "funNeed",
                    secondaryNeedField = "inspiration",
                    durationSec = 4.5f,
                    startValue = profile.funNeed,
                    targetValue = (profile.funNeed + 40).coerceAtMost(100),
                    currentValue = profile.funNeed,
                    secondaryStartValue = profile.inspiration,
                    secondaryTargetValue = (profile.inspiration + 22).coerceAtMost(100)
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.CRIB -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                if (profile.childName.isNotBlank()) {
                    _activeHomeActivity.value = ActiveHomeActivity(
                        furnitureId = item.id,
                        kind = item.kind,
                        title = "${profile.childName} ile ilgileniyorsun",
                        needLabel = "Sosyal",
                        needField = "socialNeed",
                        secondaryNeedField = "funNeed",
                        durationSec = 3.6f,
                        startValue = profile.socialNeed,
                        targetValue = (profile.socialNeed + 26).coerceAtMost(100),
                        currentValue = profile.socialNeed,
                        secondaryStartValue = profile.funNeed,
                        secondaryTargetValue = (profile.funNeed + 24).coerceAtMost(100)
                    )
                    _activeActionLabel.value = item.kind.actionLabel
                } else {
                    showToast("Çocuğun olduğunda beşiği kullanabilirsin.", "#2F6E7E")
                }
            }
            FurnitureKind.PLANT -> {
                _playerX.value = standX
                _playerZ.value = standZ
                _playerFacing.value = atan2(fx - standX, fz - standZ)
                _activeHomeActivity.value = ActiveHomeActivity(
                    furnitureId = item.id,
                    kind = item.kind,
                    title = "Bitkiyi suluyorsun",
                    needLabel = "İlham",
                    needField = "inspiration",
                    durationSec = 2.4f,
                    startValue = profile.inspiration,
                    targetValue = (profile.inspiration + 12).coerceAtMost(100),
                    currentValue = profile.inspiration
                )
                _activeActionLabel.value = item.kind.actionLabel
            }
            FurnitureKind.LAMP -> {
                _playerX.value = standX
                _playerZ.value = standZ
                viewModelScope.launch {
                    repository.updateProfileFields(currentUserId, mapOf("funNeed" to (profile.funNeed + 10).coerceAtMost(100)))
                    showToast("Sıcak oda aydınlatması açıldı!", "#C99A4E")
                }
            }
            FurnitureKind.RUG -> {
                _playerX.value = fx
                _playerZ.value = fz
                viewModelScope.launch {
                    repository.updateProfileFields(currentUserId, mapOf("funNeed" to (profile.funNeed + 14).coerceAtMost(100)))
                    showToast("Evin havası değişti! +14 Eğlence", "#C99A4E")
                }
            }
            FurnitureKind.DESK -> Unit
            else -> Unit
        }
    }

    private fun stepActiveHomeActivity(rawDt: Float) {
        val act = _activeHomeActivity.value ?: return
        val nextElapsed = (act.elapsedSec + rawDt).coerceAtMost(act.durationSec)
        val p = (nextElapsed / act.durationSec).coerceIn(0f, 1f)
        val interpVal = (act.startValue + (act.targetValue - act.startValue) * p).roundToInt().coerceIn(0, 100)
        val updated = act.copy(elapsedSec = nextElapsed, currentValue = interpVal)
        _activeHomeActivity.value = updated

        activityDbSyncAccum += rawDt
        if (activityDbSyncAccum >= 0.45f || p >= 1f) {
            activityDbSyncAccum = 0f
            val fields = mutableMapOf<String, Any>(act.needField to interpVal)
            if (act.secondaryNeedField != null) {
                val secVal = (act.secondaryStartValue + (act.secondaryTargetValue - act.secondaryStartValue) * p).roundToInt().coerceIn(0, 100)
                fields[act.secondaryNeedField] = secVal
            }
            viewModelScope.launch {
                repository.updateProfileFields(currentUserId, fields)
            }
        }

        if (p >= 1f) {
            completeActiveHomeActivity(updated)
        }
    }

    private fun completeActiveHomeActivity(act: ActiveHomeActivity) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        val prevSpeed = savedSpeedBeforeSleep
        savedSpeedBeforeSleep = null
        if (act.isSleepSpeedBoosted && prevSpeed != null) {
            _simSpeed.value = prevSpeed
        }
        _isSleeping.value = false
        _isBathing.value = false
        _isSeated.value = false
        activeSpouseRestTarget = null
        _activeHomeActivity.value = null
        _activeActionLabel.value = null

        viewModelScope.launch {
            when (act.kind) {
                FurnitureKind.BED -> {
                    grantNeedsShields(energyTicks = 5)
                    showToast(
                        if (act.withSpouseName.isNotBlank()) "Günaydın! ${act.withSpouseName} ile harika uyudun ♥ (5 tur Dinçlik Koruması)"
                        else "İyi uyudun! Enerjin %100 doldu · 5 tur Dinçlik Koruması ☀",
                        "#4F6F61"
                    )
                }
                FurnitureKind.SHOWER -> showToast("Ferahlatıcı duş tamamlandı! Hijyen yenilendi.", "#4F93A8")
                FurnitureKind.BATHTUB -> {
                    grantNeedsShields(energyTicks = 2)
                    showToast("Köpüklü banyo keyfi bitti! Tertemiz ve dinçsin.", "#4F93A8")
                }
                FurnitureKind.STOVE -> {
                    grantNeedsShields(satietyTicks = 5, energyTicks = 3)
                    showToast("Ocakta pişirdiğin sıcak ev yemeğini afiyetle yedin! (Tokluk Koruması)", "#C99A4E")
                }
                FurnitureKind.EASEL -> {
                    val creativeBonus = if (profile?.traitList()?.contains(SimTrait.CREATIVE) == true) 14 else 0
                    repository.addInventoryItem(currentUserId, InventoryCategory.ART, "painting_${System.currentTimeMillis()}", "Moda Manzarası Tablosu", 340L + creativeBonus * 10L)
                    showToast("Yeni tablo tamamlandı! Envanterden satabilirsin.", "#C99A4E")
                }
                FurnitureKind.PIANO -> {
                    if (profile != null) {
                        repository.updateProfileFields(currentUserId, mapOf("reputation" to (profile.reputation + 4)))
                    }
                    showToast("Piyano resitali bitti! +4 İtibar", "#C99A4E")
                }
                FurnitureKind.DINING_TABLE -> {
                    grantNeedsShields(satietyTicks = if (act.isEatingServedMeal) 6 else 4, energyTicks = 2)
                    showToast(
                        if (act.isEatingServedMeal) "Afiyet olsun! Taze pişmiş yemeğini bitirdin (Tokluk Koruması)."
                        else "Masada keyifle yemek yedin! (Tokluk Koruması)",
                        "#4F6F61"
                    )
                }
                FurnitureKind.SOFA -> {
                    grantNeedsShields(energyTicks = 3)
                    showToast(
                        if (act.withSpouseName.isNotBlank()) "${act.withSpouseName} ile harika dinlendin ♥"
                        else "Kanepede dinlendin, enerjin ve direncin tazelendi!",
                        "#4F6F61"
                    )
                }
                FurnitureKind.TV_UNIT -> showToast("Film bitti, çok eğlendin!", "#4675D8")
                FurnitureKind.FRIDGE -> {
                    grantNeedsShields(satietyTicks = 4)
                    showToast("Atıştırmalık yedin! (4 tur Tokluk Koruması)", "#4F6F61")
                }
                FurnitureKind.ESPRESSO -> {
                    grantNeedsShields(energyTicks = 5)
                    showToast("Taze espresso içtin! +Enerji & 5 tur Dinçlik Koruması", "#C99A4E")
                }
                FurnitureKind.TOILET -> showToast("El yüz yıkandı, ferahladın!", "#4F93A8")
                FurnitureKind.BOOKCASE -> showToast("Keyifli okuma tamamlandı! +İlham", "#2F6E7E")
                FurnitureKind.CRIB -> showToast("Bebeğinle ilgilendin, çok mutlu oldu!", "#E5B96B")
                FurnitureKind.PLANT -> showToast("Bitkiyi suladın, yapraklar canlandı!", "#4F6F61")
                else -> Unit
            }
        }
    }

    fun cancelActiveActivity(silent: Boolean = false) {
        val act = _activeHomeActivity.value
        val wasSleeping = _isSleeping.value
        val prevSpeed = savedSpeedBeforeSleep
        savedSpeedBeforeSleep = null
        if (prevSpeed != null) {
            _simSpeed.value = prevSpeed
        }
        _isSleeping.value = false
        _isBathing.value = false
        _isSeated.value = false
        activeSpouseRestTarget = null
        _activeHomeActivity.value = null
        _activeActionLabel.value = null
        if (!silent && (act != null || wasSleeping)) {
            showToast(if (wasSleeping) "Yataktan kalktın." else "Aktivite sonlandırıldı.", "#2F6E7E")
        }
    }

    fun petCat(cat: StreetCatState) {
        _worldTapTarget.value = null
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val purrUntil = System.currentTimeMillis() + 5000L
        _liveCats.value = _liveCats.value.map {
            if (it.id == cat.id) it.copy(purringUntilMs = purrUntil) else it
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "funNeed" to (profile.funNeed + 14).coerceAtMost(100),
                    "inspiration" to (profile.inspiration + 10).coerceAtMost(100),
                    "socialNeed" to (profile.socialNeed + 8).coerceAtMost(100)
                )
            )
            showToast("${cat.name} mırlayarak kucağına sürtündü! +14 Eğlence, +10 İlham", "#C99A4E")
        }
    }

    private fun ferryRouteForVenue(venue: DistrictVenue): FerryRoute? = when (venue) {
        DistrictVenue.PUB_DERGAH -> FerryRoute.USKUDAR
        DistrictVenue.PUB_BABIALI_CINAR -> FerryRoute.EMINONU
        DistrictVenue.PUB_ADA_ESINTISI -> FerryRoute.ADALAR
        else -> null
    }

    fun walkToVenueAndUse(venue: DistrictVenue) {
        _worldTapTarget.value = null
        if (_activePanel.value == ActivePanel.WORLD_MAP) {
            _activePanel.value = ActivePanel.NONE
        }
        if (_dockedForeignRoute.value != null) {
            showToast("Önce trene dönerek İstanbul'a geçmelisin.", "#C99A4E")
            return
        }
        if (_dockedFerryRoute.value != null) {
            showToast("Önce vapura binip Moda İskelesi'ne dönmelisin.", "#2F6E7E")
            return
        }
        val ferryRoute = ferryRouteForVenue(venue)
        if (ferryRoute != null) {
            pendingVenueInteract = venue
            setPlayerWalkDestination(DistrictVenue.PIER.x, DistrictVenue.PIER.z - 2f)
            _activeActionLabel.value = "${ferryRoute.destinationPier} vapuru için İskele'ye yürünüyor"
            return
        }
        pendingVenueInteract = venue
        val doorZ = if (venue == DistrictVenue.PIER) venue.z - 2f else venue.z + venue.depth * 0.5f + 1.4f
        setPlayerWalkDestination(venue.x, doorZ)
        _activeActionLabel.value = "${venue.title} (${venue.districtLabel}) yönüne yürünüyor"
    }

    fun travelToVenue(venue: DistrictVenue) {
        _worldTapTarget.value = null
        _activePanel.value = ActivePanel.NONE
        clearTourState()
        _foreignStopPrompt.value = null
        _dockedForeignRoute.value = null
        if (_dockedFerryRoute.value != null) {
            _dockedFerryRoute.value = null
            vehicles.firstOrNull { it.kind == VehicleKind.FERRY }?.let { ferry ->
                ferry.x = 0.0f
                ferry.z = 30.8f
                ferry.headingRad = (kotlin.math.PI * 0.5).toFloat()
                ferry.currentSpeed = 0f
                ferry.isPlayerControlled = false
            }
        }
        val ferryRoute = ferryRouteForVenue(venue)
        if (ferryRoute != null) {
            boardFerry(ferryRoute)
            showToast("${ferryRoute.destinationPier} · ${venue.title} için vapur seferi başlatılıyor!", "#2F6E7E")
            return
        }
        val doorZ = if (venue == DistrictVenue.PIER) venue.z - 2f else venue.z + venue.depth * 0.5f + 1.4f
        _playerX.value = venue.x
        _playerZ.value = doorZ
        walkTarget = null
        pendingSubWaypoint = null
        pendingVenueInteract = null
        _activeActionLabel.value = null
        showToast("${venue.districtLabel} · ${venue.title} önüne geldin!", "#2F6E7E")
        executeVenueInteraction(venue)
    }

    private fun executeVenueInteraction(venue: DistrictVenue) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (venue.isPublisher) {
            openPublisherMeeting(venue)
            return
        }
        when (venue) {
            DistrictVenue.CAFE,
            DistrictVenue.BOOKSTORE,
            DistrictVenue.BAKKAL,
            DistrictVenue.APARTMENT,
            DistrictVenue.LIBRARY,
            DistrictVenue.RESTAURANT -> {
                enterModaVenueInterior(venue)
            }
            DistrictVenue.TEA_GARDEN -> {
                val greenActive = CityPolicyId.POLICY_GREEN_PARKS in _politicsState.value.activePolicies
                val inspGain = if (greenActive) 32 else 24
                val funGain = if (greenActive) 26 else 20
                viewModelScope.launch {
                    val cost = if (profile.money >= 40L) 40L else 0L
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money - cost),
                            "inspiration" to (profile.inspiration + inspGain).coerceAtMost(100),
                            "funNeed" to (profile.funNeed + funGain).coerceAtMost(100),
                            "socialNeed" to (profile.socialNeed + 18).coerceAtMost(100)
                        )
                    )
                    if (greenActive) grantNeedsShields(energyTicks = 2)
                    showToast("Moda Çay Bahçesi'nde semaver çayı! +$inspGain İlham${if (greenActive) " (Yeşil Yasa +)" else ""}", "#2F6E7E")
                }
            }
            DistrictVenue.OFFICE -> goToWork()
            DistrictVenue.PARK -> {
                val greenActive = CityPolicyId.POLICY_GREEN_PARKS in _politicsState.value.activePolicies
                val funGain = if (greenActive) 36 else 28
                val engGain = if (greenActive) 22 else 14
                viewModelScope.launch {
                    repository.updateProfileFields(currentUserId, mapOf("funNeed" to (profile.funNeed + funGain).coerceAtMost(100), "energy" to (profile.energy + engGain).coerceAtMost(100)))
                    if (greenActive) grantNeedsShields(energyTicks = 2)
                    showToast("Sahil Parkı'nda temiz hava! +$funGain Eğlence${if (greenActive) " (Yeşil Yasa +)" else ""}", "#4F6F61")
                }
            }
            DistrictVenue.MARKET -> {
                viewModelScope.launch {
                    if (profile.money >= 160L) {
                        repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - 160L)))
                        repository.addInventoryItem(currentUserId, InventoryCategory.GIFT, "gift_flowers_${System.currentTimeMillis()}", "Kırmızı Gül Buketi", 160L)
                        showToast("Envantere hediye gül buketi eklendi!", "#C86475")
                    } else showToast("Market hediyesi için 160 ₺ gerekli.", "#A84A35")
                }
            }
            DistrictVenue.PIER -> {
                viewModelScope.launch {
                    repository.updateProfileFields(currentUserId, mapOf("inspiration" to (profile.inspiration + 26).coerceAtMost(100), "funNeed" to (profile.funNeed + 20).coerceAtMost(100)))
                    showToast("Marmara İskelesi'nde gün batımı & vapur sesi! +26 İlham", "#2F6E7E")
                }
            }
            DistrictVenue.WORKPLACE -> goToWork()
            DistrictVenue.COURTHOUSE -> openCourthouse()
            DistrictVenue.CITY_COUNCIL -> openPolitics(0)
            DistrictVenue.HOSPITAL -> _activePanel.value = ActivePanel.HOSPITAL
            DistrictVenue.PHARMACY -> _activePanel.value = ActivePanel.PHARMACY
            DistrictVenue.CINEMA -> _activePanel.value = ActivePanel.CINEMA
            DistrictVenue.HAYDARPASA_STATION -> _activePanel.value = ActivePanel.TRAIN_TICKET
            else -> Unit
        }
    }

    // --- Live In-Person Publisher Interview (5-Step Branching Dialogue Engine) ---

    private fun personalityForHouse(house: PublisherHouse): EditorPersonality = when {
        house.name.contains("Pera", ignoreCase = true) -> EditorPersonality.LITERARY
        house.name.contains("Bosphorus", ignoreCase = true) -> EditorPersonality.HISTORICAL
        house.name.contains("Anadolu", ignoreCase = true) -> EditorPersonality.INTELLECTUAL
        house.name.contains("Marmara", ignoreCase = true) -> EditorPersonality.COMMERCIAL
        house.name.contains("Dergâh", ignoreCase = true) || house.name.contains("Dergah", ignoreCase = true) -> EditorPersonality.HISTORICAL
        house.name.contains("Babıâli", ignoreCase = true) || house.name.contains("Babiali", ignoreCase = true) || house.name.contains("Çınar", ignoreCase = true) -> EditorPersonality.COMMERCIAL
        house.name.contains("Ada", ignoreCase = true) -> EditorPersonality.LITERARY
        house.name.contains("Balkan", ignoreCase = true) || house.name.contains("Lumière", ignoreCase = true) -> EditorPersonality.LITERARY
        house.name.contains("Donau", ignoreCase = true) -> EditorPersonality.INTELLECTUAL
        house.name.contains("Caucasus", ignoreCase = true) -> EditorPersonality.HISTORICAL
        else -> EditorPersonality.MODERN_URBAN
    }

    private fun buildChoicesForStep(
        step: MeetingStep,
        house: PublisherHouse,
        personality: EditorPersonality,
        ms: Manuscript?,
        trust: Int,
        persuasion: Int,
        promoGranted: Boolean
    ): List<MeetingChoice> {
        val title = ms?.title?.ifBlank { "dosyanız" } ?: "taslağınız"
        return when (step) {
            MeetingStep.GREETING -> listOf(
                MeetingChoice(
                    id = "greet_warm",
                    label = "Samimi & Mütevazı Giriş",
                    subtitle = "Çay için teşekkür edip kitaba duyduğun heyecanı paylaş",
                    toneTag = "Samimi",
                    spokenText = "Çayınız için teşekkürler ${house.editorName}. Yıllardır ${house.name} kitaplarıyla büyüdüm; burada olmak benim için çok özel.",
                    trustDelta = if (personality == EditorPersonality.MODERN_URBAN || personality == EditorPersonality.LITERARY) 12 else 7,
                    persuasionDelta = 4,
                    editorReply = "Ne güzel söylediniz! Yazarlarımızla uzun soluklu dostluklar kurmayı severiz. Hadi dosyanıza geçelim: “$title” tek cümlede neyi anlatıyor ve okurda nasıl bir iz bırakacak?"
                ),
                MeetingChoice(
                    id = "greet_confident",
                    label = "Profesyonel & İddialı Giriş",
                    subtitle = "Piyasa hedefi ve eserinin potansiyeliyle masaya otur",
                    toneTag = "Profesyonel",
                    spokenText = "Zaman ayırdığınız için teşekkürler. “$title” bu sezon ${house.specialty.lowercase()} rafında ciddi bir boşluğu dolduracak.",
                    trustDelta = if (personality == EditorPersonality.COMMERCIAL || personality == EditorPersonality.HISTORICAL) 10 else 2,
                    persuasionDelta = if (personality == EditorPersonality.COMMERCIAL) 12 else 7,
                    editorReply = "Kendinize güvenmeniz hoşuma gitti. Yayın kurulu da tam bu netliği arıyor. Peki söyleyin: “$title” okura nasıl bir dünya vaat ediyor, hedef kitleniz kim?"
                ),
                MeetingChoice(
                    id = "greet_artistic",
                    label = "Edebi & Düşünsel Giriş",
                    subtitle = "İstanbul sokaklarından doğan ilham hikâyesini anlat",
                    toneTag = "Edebi",
                    spokenText = "Bu metni gece yarıları Moda sahilinde ve Cağaloğlu notlarında demledim; aceleye gelmiş bir hikâye değil.",
                    trustDelta = if (personality == EditorPersonality.LITERARY || personality == EditorPersonality.INTELLECTUAL) 13 else 5,
                    persuasionDelta = 8,
                    editorReply = "Demlenmiş metinlerin kokusu ilk sayfadan anlaşılır. Dinlemeye hazırım: “$title” benzer kitaplardan hangi yönüyle ayrılıyor?"
                )
            )

            MeetingStep.PITCH -> listOf(
                MeetingChoice(
                    id = "pitch_literary",
                    label = "Karakter & İnsan Ruhunu Vurgula",
                    subtitle = "İç dünyalar, dil işçiliği ve kalıcı edebiyat iddiası",
                    toneTag = "Edebi Derinlik",
                    spokenText = "“$title”, olaydan çok karakterlerin iç çatışmasını ve İstanbul'un sessiz hafızasını anlatıyor; yıllar sonra da okunsun istedim.",
                    trustDelta = if (personality == EditorPersonality.LITERARY || personality == EditorPersonality.INTELLECTUAL) 14 else 4,
                    persuasionDelta = if (personality == EditorPersonality.LITERARY || personality == EditorPersonality.INTELLECTUAL) 15 else 5,
                    editorReply = when (personality) {
                        EditorPersonality.LITERARY, EditorPersonality.INTELLECTUAL ->
                            "Tam da bizim okurumuzun aradığı şey bu! Yine de açık konuşayım: dosyayı okurken birkaç kritik not aldım."
                        else ->
                            "Üslubunuz kıymetli. Ticari ritmi biraz konuşmamız gerekecek ama dürüst eleştirilerimi paylaşayım."
                    }
                ),
                MeetingChoice(
                    id = "pitch_commercial",
                    label = "Tempo, Merak & Okur Kitlesini Anlat",
                    subtitle = "Sayfa çevirten kurgu, geniş genç okur ve seri potansiyeli",
                    toneTag = "Ticari Güç",
                    spokenText = "İlk bölümde okuru yakalayan güçlü bir düğüm var. Sosyal medyada ve kitap kulüplerinde hızla konuşulacak bir ritim kurdum.",
                    trustDelta = if (personality == EditorPersonality.COMMERCIAL) 12 else 3,
                    persuasionDelta = if (personality == EditorPersonality.COMMERCIAL) 16 else 6,
                    editorReply = when (personality) {
                        EditorPersonality.COMMERCIAL ->
                            "Harika! Satış ekibimiz böyle net bir vizyonu sever. Şimdi editörlük masasında gördüğüm notlara bakalım."
                        else ->
                            "Ritmi düşünmeniz iyi; ama biz sadece hızlı tüketilen değil, iz bırakan metin isteriz. Dosya notlarıma geçelim."
                    }
                ),
                MeetingChoice(
                    id = "pitch_atmosphere",
                    label = "Dönem, Mekân & Araştırma Derinliğini Sun",
                    subtitle = "Gerçek mekânlar, titiz gözlem ve özgün atmosfer",
                    toneTag = "Atmosfer",
                    spokenText = "Her sahneyi yerinde gözlemleyerek yazdım; vapurlardan sahaflara kadar İstanbul'un dokusu hikâyenin yaşayan bir karakteri.",
                    trustDelta = if (personality == EditorPersonality.HISTORICAL || personality == EditorPersonality.MODERN_URBAN) 14 else 6,
                    persuasionDelta = if (personality == EditorPersonality.HISTORICAL || personality == EditorPersonality.MODERN_URBAN) 14 else 7,
                    editorReply = "Mekân duygusu gerçekten canlı! Şimdi samimi bir dosya değerlendirmesi yapıp ardından şartları konuşalım."
                )
            )

            MeetingStep.CRITIQUE -> {
                val wordInfo = if ((ms?.wordCount ?: 0) < 120) {
                    "Metnin hacmi henüz biraz kısa ama özü sağlam."
                } else {
                    "Anlatı hacmi ve sahne geçişleri oturmuş görünüyor."
                }
                listOf(
                    MeetingChoice(
                        id = "crit_open",
                        label = "Eleştiriye Açık & İşbirlikçi Ol",
                        subtitle = "Editörle ortak çalışmaya ve gerekirse revizyona sıcak bak",
                        toneTag = "İşbirlikçi",
                        spokenText = "Çok haklı bir gözlem. $wordInfo İyi bir editörün dokunuşuyla metnin çok daha güçleneceğine inanıyorum.",
                        trustDelta = 15,
                        persuasionDelta = 10,
                        editorReply = "Bir yazarın eleştiriye bu kadar açık olması bizim için en büyük güvence! Şimdi sözleşme şartlarını ve karşılıklı teklifleri masaya yatıralım."
                    ),
                    MeetingChoice(
                        id = "crit_defend",
                        label = "Sanatsal Tercihini Saygıyla Savun",
                        subtitle = "Neden bu tempoyu seçtiğini güçlü gerekçeyle açıkla",
                        toneTag = "Kararlı",
                        spokenText = "O sessiz bölümleri bilerek bıraktım; okurun nefes alıp karakterle bağ kurması finaldeki kırılmayı büyütüyor.",
                        trustDelta = if (personality == EditorPersonality.LITERARY || personality == EditorPersonality.INTELLECTUAL) 10 else 2,
                        persuasionDelta = 13,
                        editorReply = "Gerekçeniz güçlü; ne yaptığını bilen yazarla tartışmak keyifli. Haydi telif, avans ve baskı koşullarını konuşalım."
                    ),
                    MeetingChoice(
                        id = "crit_plan",
                        label = "Somut Revizyon & Lansman Planı Öner",
                        subtitle = "Hem editör notlarını uygula hem de tanıtım takvimini sor",
                        toneTag = "Stratejik",
                        spokenText = "Notlarınızı maddeler halinde alıp hızlıca dönebilirim; aynı anda kapak ve lansman sürecini de planlamamız harika olur.",
                        trustDelta = 11,
                        persuasionDelta = 12,
                        editorReply = "Profesyonel yaklaşımınız kurulumuzu etkiledi. Şimdi teklif ve karşı teklif aşamasına geçiyoruz!"
                    )
                )
            }

            MeetingStep.NEGOTIATION -> buildList {
                add(
                    MeetingChoice(
                        id = "neg_royalty",
                        label = "Telif Oranında Artış İste",
                        subtitle = if (persuasion >= 52 && trust >= 48) "Güçlü şans · +%2–3 telif" else "Riskli · İkna biraz düşük",
                        toneTag = "Karşı Teklif",
                        spokenText = "Uzun vadeli motivasyon için telif oranımızda birkaç puanlık iyileştirme yapabilir miyiz?",
                        trustDelta = if (persuasion >= 52 && trust >= 48) -2 else -9,
                        persuasionDelta = -4,
                        royaltyDelta = if (persuasion >= 52 && trust >= 48) (if (persuasion >= 75) 3 else 2) else 0,
                        editorReply = if (persuasion >= 52 && trust >= 48) {
                            "Emeğinize saygı duyuyoruz; telif oranınızı yukarı çekelim."
                        } else {
                            "Bu aşamada ilk baskı riskini biz taşıyoruz, telifte bu kadar esneyemiyoruz."
                        }
                    )
                )
                add(
                    MeetingChoice(
                        id = "neg_advance",
                        label = "Avans Güvencesi Talep Et",
                        subtitle = if (persuasion >= 56) "Yüksek şans · +%25 avans" else "Orta risk · Güven önemli",
                        toneTag = "Finansal",
                        spokenText = "Yazım ve tanıtım sürecine tamamen odaklanabilmem için avans tutarında artış talep ediyorum.",
                        trustDelta = if (persuasion >= 56) -3 else -10,
                        persuasionDelta = -5,
                        advanceFactor = if (persuasion >= 56) 1.25f else 1f,
                        editorReply = if (persuasion >= 56) {
                            "Dosyanıza inanıyoruz; bütçeyi zorlayıp avansınızı artırabiliriz."
                        } else {
                            "Bu bütçe artışı için önce ilk baskının satış performansını görmemiz gerekiyor."
                        }
                    )
                )
                add(
                    MeetingChoice(
                        id = "neg_printrun",
                        label = "Daha Geniş İlk Baskı & Dağıtım",
                        subtitle = if (persuasion >= 52) "İlk baskı +1000 adet" else "Önce küçük baskı önerilir",
                        toneTag = "Tiraj",
                        spokenText = "Kitabın tüm bağımsız ve zincir kitapçılarda görünür olması için ilk baskıyı artırabilir miyiz?",
                        trustDelta = if (persuasion >= 52) 1 else -6,
                        persuasionDelta = -3,
                        printRunDelta = if (persuasion >= 52) 1000 else 0,
                        editorReply = if (persuasion >= 52) {
                            "Dağıtım ağımızla görüştük; ilk baskıyı 1000 adet yükseltmeye onay veriyoruz!"
                        } else {
                            "İlk baskıda temkinli başlayıp tükenirse hızla 2. baskıya gitmek daha sağlıklı."
                        }
                    )
                )
                if (!promoGranted) {
                    add(
                        MeetingChoice(
                            id = "neg_promo",
                            label = "İmza Günü & Vitrin Tanıtım Desteği",
                            subtitle = "Kabul edilirse çıkışta +İtibar & +Okur bonusu",
                            toneTag = "Tanıtım",
                            spokenText = "Teliften çok okurla buluşmak benim için önemli; lansman, vitrin ve imza günü desteği alabilir miyim?",
                            trustDelta = 6,
                            persuasionDelta = 4,
                            grantsPromoSupport = true,
                            editorReply = "Harika bir öncelik! Çıkış haftasında Moda ve Beyoğlu kitapçılarında imza günü ile vitrin desteği sözü veriyoruz."
                        )
                    )
                }
            }

            MeetingStep.DECISION -> emptyList()
        }
    }

    fun openPublisherMeeting(venue: DistrictVenue, houseOverride: PublisherHouse? = null) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val house = houseOverride
            ?: TURKISH_PUBLISHERS.firstOrNull { it.name.equals(venue.publisherHouseName, ignoreCase = true) }
            ?: TURKISH_PUBLISHERS.first()
        val personality = personalityForHouse(house)
        val firstDraft = manuscripts.value.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }
            ?: manuscripts.value.firstOrNull()
        val mood = computeSimMood(profile, _activeActionLabel.value)
        val (bonusPct, bonusLabel) = computeWritingMoodBonus(mood, _simMinuteOfDay.value)
        val baseTrust = (50 + (profile.reputation / 4) + (bonusPct.coerceAtLeast(0) / 2)).coerceIn(30, 88)
        val basePersuasion = ((firstDraft?.quality ?: 40) + (profile.reputation / 3) + bonusPct).coerceIn(22, 92)
        val openingLine = "Hoş geldiniz ${profile.penName}! Ben ${house.editorName} (${house.name}). Çayınız sıcakken rahatça konuşalım; dosyanızı heyecanla bekliyoruz."

        _publisherMeeting.value = PublisherMeetingState(
            venue = venue,
            house = house,
            editorPersonality = personality,
            step = MeetingStep.GREETING,
            selectedManuscriptId = firstDraft?.id ?: "",
            offeredRoyalty = house.royaltyRate,
            offeredAdvance = house.advanceBase,
            offeredContractYears = 3,
            offeredPrintRun = 1000,
            trustScore = baseTrust,
            persuasionScore = basePersuasion,
            promoSupportGranted = false,
            roundsLeft = 3,
            moodBonusPct = bonusPct,
            moodBonusLabel = bonusLabel,
            decision = "NEGOTIATING",
            lastEditorReply = openingLine,
            transcript = listOf(
                MeetingDialogueLine(
                    speaker = house.editorName,
                    text = openingLine,
                    isEditor = true,
                    toneTag = personality.label
                )
            ),
            currentChoices = buildChoicesForStep(
                step = MeetingStep.GREETING,
                house = house,
                personality = personality,
                ms = firstDraft,
                trust = baseTrust,
                persuasion = basePersuasion,
                promoGranted = false
            )
        )
        _activePanel.value = ActivePanel.PUBLISHER_MEETING
    }

    fun selectMeetingManuscript(ms: Manuscript) {
        val cur = _publisherMeeting.value ?: return
        if (cur.decision != "NEGOTIATING") return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val contractDelta = when (cur.offeredContractYears) {
            2 -> -6
            5 -> 6
            else -> 0
        }
        val basePersuasion = (ms.quality + (profile.reputation / 3) + cur.moodBonusPct + contractDelta).coerceIn(20, 95)
        val note = "“${ms.title}” (${ms.genre} · ${ms.wordCount} kelime · Kalite ${ms.quality}) dosyasını masaya aldık."
        _publisherMeeting.value = cur.copy(
            selectedManuscriptId = ms.id,
            persuasionScore = basePersuasion,
            lastEditorReply = note,
            transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, note, isEditor = true, toneTag = "Dosya"),
            currentChoices = buildChoicesForStep(cur.step, cur.house, cur.editorPersonality, ms, cur.trustScore, basePersuasion, cur.promoSupportGranted)
        )
    }

    fun selectMeetingContractYears(years: Int) {
        val cur = _publisherMeeting.value ?: return
        if (cur.decision != "NEGOTIATING") return
        val oldDelta = when (cur.offeredContractYears) {
            2 -> -6
            5 -> 6
            else -> 0
        }
        val newDelta = when (years) {
            2 -> -6
            5 -> 6
            else -> 0
        }
        val adjusted = (cur.persuasionScore - oldDelta + newDelta).coerceIn(15, 100)
        val trustAdjust = when (years) {
            5 -> 4
            2 -> -3
            else -> 0
        }
        val nextTrust = (cur.trustScore + trustAdjust).coerceIn(10, 100)
        val note = when (years) {
            2 -> "2 yıllık kısa sözleşme istediniz; yatırım riski nedeniyle biraz daha güven bekliyoruz."
            5 -> "5 yıllık uzun vadeli ortaklık yayın kurulumuzu çok memnun etti."
            else -> "Standart 3 yıllık yayın hakkı sözleşmesi masada."
        }
        val ms = manuscripts.value.firstOrNull { it.id == cur.selectedManuscriptId }
        _publisherMeeting.value = cur.copy(
            offeredContractYears = years,
            persuasionScore = adjusted,
            trustScore = nextTrust,
            lastEditorReply = note,
            transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, note, isEditor = true, toneTag = "$years Yıl"),
            currentChoices = buildChoicesForStep(cur.step, cur.house, cur.editorPersonality, ms, nextTrust, adjusted, cur.promoSupportGranted)
        )
    }

    fun answerMeetingChoice(choice: MeetingChoice) {
        val cur = _publisherMeeting.value ?: return
        if (cur.decision != "NEGOTIATING") return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val ms = manuscripts.value.firstOrNull { it.id == cur.selectedManuscriptId }

        val nextTrust = (cur.trustScore + choice.trustDelta).coerceIn(10, 100)
        val nextPersuasion = (cur.persuasionScore + choice.persuasionDelta).coerceIn(10, 100)
        val nextRoyalty = (cur.offeredRoyalty + choice.royaltyDelta).coerceIn(6, 28)
        val nextAdvance = (cur.offeredAdvance * choice.advanceFactor).toInt().coerceAtLeast(cur.house.advanceBase)
        val nextPrintRun = (cur.offeredPrintRun + choice.printRunDelta).coerceIn(500, 5000)
        val nextPromo = cur.promoSupportGranted || choice.grantsPromoSupport

        val nextTranscript = cur.transcript + listOf(
            MeetingDialogueLine(profile.penName.ifBlank { "Yazar" }, choice.spokenText, isEditor = false, toneTag = choice.toneTag),
            MeetingDialogueLine(cur.house.editorName, choice.editorReply, isEditor = true, toneTag = cur.editorPersonality.label)
        )

        val nextStep: MeetingStep
        val nextRoundsLeft: Int
        when (cur.step) {
            MeetingStep.GREETING -> {
                nextStep = MeetingStep.PITCH
                nextRoundsLeft = cur.roundsLeft
            }
            MeetingStep.PITCH -> {
                nextStep = MeetingStep.CRITIQUE
                nextRoundsLeft = cur.roundsLeft
            }
            MeetingStep.CRITIQUE -> {
                nextStep = MeetingStep.NEGOTIATION
                nextRoundsLeft = 3
            }
            MeetingStep.NEGOTIATION -> {
                nextRoundsLeft = (cur.roundsLeft - 1).coerceAtLeast(0)
                nextStep = if (nextRoundsLeft <= 0) MeetingStep.DECISION else MeetingStep.NEGOTIATION
            }
            MeetingStep.DECISION -> {
                nextStep = MeetingStep.DECISION
                nextRoundsLeft = 0
            }
        }

        _publisherMeeting.value = cur.copy(
            step = nextStep,
            trustScore = nextTrust,
            persuasionScore = nextPersuasion,
            offeredRoyalty = nextRoyalty,
            offeredAdvance = nextAdvance,
            offeredPrintRun = nextPrintRun,
            promoSupportGranted = nextPromo,
            roundsLeft = nextRoundsLeft,
            lastEditorReply = choice.editorReply,
            transcript = nextTranscript,
            currentChoices = buildChoicesForStep(
                step = nextStep,
                house = cur.house,
                personality = cur.editorPersonality,
                ms = ms,
                trust = nextTrust,
                persuasion = nextPersuasion,
                promoGranted = nextPromo
            )
        )
    }

    fun finalizePublisherDeal() {
        val cur = _publisherMeeting.value ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val ms = manuscripts.value.firstOrNull { it.id == cur.selectedManuscriptId }
        if (ms == null) {
            val reply = "Önce masaya koyacağımız bir taslak dosya seçmelisiniz (veya Yazı Masası'nda yeni bir dosya oluşturun)."
            _publisherMeeting.value = cur.copy(
                lastEditorReply = reply,
                transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, reply, isEditor = true, toneTag = "Not")
            )
            return
        }
        val effectiveQuality = ms.quality + cur.moodBonusPct
        val combinedScore = (cur.persuasionScore * 0.6f + cur.trustScore * 0.4f).toInt()
        val directAccept = combinedScore >= 56 || effectiveQuality >= cur.house.minQuality
        val conditionalRevision = !directAccept && (combinedScore >= 40 || effectiveQuality >= cur.house.minQuality - 14)

        if (conditionalRevision) {
            val reply = "Sesinizi ve samimiyetinizi beğendik; fakat 1. ve 3. bölümlerde tempo ile karakter derinliği revizyonu istiyoruz. Revizyon listesini kabul ederseniz ikinci randevuda imzalayalım!"
            _publisherMeeting.value = cur.copy(
                step = MeetingStep.DECISION,
                decision = "REVISION",
                lastEditorReply = reply,
                transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, reply, isEditor = true, toneTag = "Revizyon Şartlı"),
                currentChoices = emptyList()
            )
            return
        }

        if (!directAccept) {
            val reply = "Şimdilik dosya olgunlaşmamış görünüyor ama tanıştığımıza çok memnun oldum. Dosyayı güçlendirip tekrar çayımıza bekleriz."
            _publisherMeeting.value = cur.copy(
                step = MeetingStep.DECISION,
                decision = "REJECTED",
                lastEditorReply = reply,
                transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, reply, isEditor = true, toneTag = "Kapanış"),
                currentChoices = emptyList()
            )
            return
        }

        viewModelScope.launch {
            val advancePaid = cur.offeredAdvance / 2L
            val promoBonusRep = if (cur.promoSupportGranted) 12 else 0
            val promoBonusReaders = if (cur.promoSupportGranted) 30 else 0
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "publisherMode" to PublisherMode.TRADITIONAL.name,
                    "publisherName" to cur.house.name,
                    "royaltyRate" to cur.offeredRoyalty,
                    "advanceAmount" to cur.offeredAdvance,
                    "contractYears" to cur.offeredContractYears,
                    "printRun" to cur.offeredPrintRun,
                    "revisionRequired" to false,
                    "revisionNote" to "",
                    "stage" to PublishingStage.CONTRACT.name,
                    "stageProgress" to 60
                )
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + advancePaid),
                    "reputation" to (profile.reputation + 28 + promoBonusRep),
                    "readers" to (profile.readers + 40 + promoBonusReaders),
                    "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                )
            )
            val promoLine = if (cur.promoSupportGranted) " Ayrıca vitrin ve imza günü desteği sözleşmede yer aldı!" else ""
            val reply = "El sıkışalım! “${ms.title}” için ${cur.offeredContractYears} yıllık sözleşmeyi imzaladık. %${cur.offeredRoyalty} telif, ${cur.offeredPrintRun} adet ilk baskı ve +$advancePaid ₺ avans hesabınızda!$promoLine"
            _publisherMeeting.value = cur.copy(
                step = MeetingStep.DECISION,
                decision = "ACCEPTED",
                lastEditorReply = reply,
                transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, reply, isEditor = true, toneTag = "İmzalandı ✓"),
                currentChoices = emptyList()
            )
            showToast("${cur.house.name} ile sözleşme imzalandı! (+$advancePaid ₺ avans)", "#C99A4E")
        }
    }

    fun acceptRevisionOffer() {
        val cur = _publisherMeeting.value ?: return
        val ms = manuscripts.value.firstOrNull { it.id == cur.selectedManuscriptId } ?: return
        viewModelScope.launch {
            val note = "${cur.house.editorName}: 1. ve 3. bölümlerde tempo, diyalog ritmi ve karakter motivasyonunu güçlendir."
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "publisherMode" to PublisherMode.TRADITIONAL.name,
                    "publisherName" to cur.house.name,
                    "royaltyRate" to cur.offeredRoyalty,
                    "advanceAmount" to cur.offeredAdvance,
                    "contractYears" to cur.offeredContractYears,
                    "printRun" to cur.offeredPrintRun,
                    "revisionRequired" to true,
                    "revisionNote" to note,
                    "stage" to PublishingStage.BOARD_REVIEW.name,
                    "stageProgress" to 70
                )
            )
            val reply = "Çok profesyonel bir duruş! Revizyon notlarını Dosyalarım panelinden tamamladığınızda doğrudan sözleşmeye geçeceğiz."
            _publisherMeeting.value = cur.copy(
                decision = "ACCEPTED",
                lastEditorReply = reply,
                transcript = cur.transcript + MeetingDialogueLine(cur.house.editorName, reply, isEditor = true, toneTag = "2. Randevu"),
                currentChoices = emptyList()
            )
            showToast("Revizyon şartlı kabul alındı! Dosyalarım'dan tamamla.", "#E59535")
        }
    }

    // --- Career Actions ---

    fun selectCareer(career: SimCareer) {
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "careerId" to career.name,
                    "careerLevel" to 1,
                    "workProgress" to 0,
                    "isWorking" to false
                )
            )
            showToast("Yeni mesleğin: ${career.title}!", "#2F6E7E")
        }
    }

    fun goToWork() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.isWorking) return
        val career = profile.careerEnum()
        shiftEventShownThisShift = false
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("isWorking" to true))
            _activeActionLabel.value = "${career.title} mesaisinde"
            val tiredNote = if (profile.energy < 22) " (Yorgunsun, mola almayı unutma!)" else ""
            showToast("${career.venueName} mesaisi başladı!$tiredNote", "#4675D8")
        }
    }

    // --- Social, Romance, Marriage & Children ---

    fun interactWithNpc(sim: SimNpcState, interaction: SimInteraction) {
        _worldTapTarget.value = null
        if (interaction == SimInteraction.CHAT) {
            openNpcChat(sim)
            return
        }
        val dist = hypot(_playerX.value - sim.posX, _playerZ.value - sim.posZ)
        if (dist > 2.6f) {
            pendingSimInteract = sim to interaction
            setPlayerWalkDestination(sim.posX - 1.1f, sim.posZ)
            _activeActionLabel.value = "${sim.name} yanına gidiliyor"
        } else {
            executeSimInteraction(sim, interaction)
        }
    }

    private fun executeSimInteraction(sim: SimNpcState, interaction: SimInteraction) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val traits = profile.traitList()
        val socialMult = if (traits.contains(SimTrait.SOCIAL_BUTTERFLY)) 1.3f else 1.0f
        val romanticMult = if (traits.contains(SimTrait.ROMANTIC) || profile.aspirationEnum() == SimAspiration.SOULMATE) 1.3f else 1.0f

        var fGain = 0
        var rGain = 0
        var socialGain = 16
        var funGain = 8
        var msg = ""

        when (interaction) {
            SimInteraction.GREET -> {
                fGain = (8 * socialMult).roundToInt()
                msg = "${sim.name} ile içten selamlaştın!"
            }
            SimInteraction.CHAT -> {
                openNpcChat(sim)
                return
            }
            SimInteraction.JOKE -> {
                fGain = (14 * socialMult).roundToInt()
                funGain = 26
                msg = "${sim.name} şakana kahkahalarla güldü!"
            }
            SimInteraction.COMPLIMENT -> {
                fGain = (10 * socialMult).roundToInt()
                rGain = (10 * romanticMult).roundToInt()
                msg = "${sim.name} iltifatına çok sevindi!"
            }
            SimInteraction.FLIRT -> {
                rGain = (16 * romanticMult).roundToInt()
                funGain = 16
                msg = "${sim.name} ile romantik kıvılcımlar! ♥"
            }
            SimInteraction.KISS -> {
                if (sim.romance < 30 && sim.role != SimRole.SPOUSE) {
                    showToast("Önce flört ederek romantik bağı (%30+) güçlendir.", "#C86475")
                    return
                }
                rGain = (22 * romanticMult).roundToInt()
                funGain = 26
                msg = "${sim.name} ile romantik öpücük! ♥♥"
            }
            SimInteraction.HOLIDAY_GREET -> {
                val day = activeSpecialDay.value
                fGain = if (day.isReligiousEid) 20 else 16
                rGain = if (day.isRomanticDay && !sim.isChild) 24 else 0
                socialGain = 30
                funGain = 20
                msg = when {
                    day.isReligiousEid -> "${sim.name} ile bayramlaştın! İyi bayramlar!"
                    day.isNationalHoliday -> "${sim.name} ile ${day.shortLabel} coşkusunu kutladın!"
                    day.isRomanticDay -> "${sim.name}: ${day.shortLabel} kutlu olsun! ♥"
                    day == SpecialDayTheme.BIRTHDAY -> "${sim.name} doğum gününü kutlayıp sarıldı!"
                    else -> "${sim.name} ile özel günü kutladın!"
                }
            }
            SimInteraction.HOLIDAY_GIFT -> {
                val day = activeSpecialDay.value
                val giftCost = 120L
                if (profile.money < giftCost) {
                    showToast("Özel hediye için $giftCost ₺ gerekli.", "#A84A35")
                    return
                }
                fGain = 24
                rGain = if (day.isRomanticDay && !sim.isChild) 28 else if (!sim.isChild) 8 else 0
                socialGain = 32
                funGain = 26
                msg = when {
                    day.isReligiousEid -> "${sim.name} adlı kişiye lokum ve bayram hediyesi verdin!"
                    day.isRomanticDay -> "${sim.name} güllere ve hediyene bayıldı! ♥"
                    day == SpecialDayTheme.BIRTHDAY -> "${sim.name} hediyen için teşekkür etti!"
                    else -> "${sim.name} özel gün hediyeni çok beğendi!"
                }
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money - giftCost).coerceAtLeast(0L),
                            "reputation" to (profile.reputation + 8)
                        )
                    )
                }
            }
            SimInteraction.MARRY -> {
                if (profile.spouseName.isNotBlank()) {
                    showToast("Zaten ${profile.spouseName} ile evlisin!", "#A84A35")
                    return
                }
                if (sim.romance < 55) {
                    showToast("Evlenmek için romantik bağ en az %55 olmalı.", "#C86475")
                    return
                }
                viewModelScope.launch {
                    val spouseWealth = defaultSpouseWealthFor(sim.npcId, sim.name)
                    val updatedSim = sim.copy(
                        role = SimRole.SPOUSE,
                        friendship = (sim.friendship + 15).coerceAtMost(100),
                        romance = 100,
                        routine = RoutineActivity.HOME_RELAX,
                        posX = 1.5f,
                        posZ = 2.0f
                    )
                    repository.upsertSimRelationship(updatedSim)
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "spouseName" to sim.name,
                            "spouseUid" to sim.npcId,
                            "weddingVenue" to "Marmara İskelesi",
                            "spouseMoney" to spouseWealth,
                            "socialNeed" to 100,
                            "funNeed" to 100,
                            "reputation" to (profile.reputation + 20)
                        )
                    )
                    showToast("Tebrikler! ${sim.name} ($spouseWealth ₺ birikimli) evine taşındı! 💍", "#C86475")
                }
                return
            }
            SimInteraction.HAVE_CHILD -> {
                if (profile.spouseName.isBlank()) {
                    showToast("Çocuk sahibi olmak için önce bir Sim ile evlenmelisin.", "#A84A35")
                    return
                }
                if (profile.childName.isNotBlank()) {
                    showToast("${profile.childName} zaten evinde büyüyor!", "#2F6E7E")
                    return
                }
                val childNames = listOf("Mina", "Atlas", "Can", "Maya")
                val childName = childNames.random()
                viewModelScope.launch {
                    val childNpc = SimNpcState(
                        id = "rel_${currentUserId}_child",
                        userId = currentUserId,
                        npcId = "npc_child_$currentUserId",
                        name = childName,
                        traitLabel = "Meraklı · Neşeli",
                        role = SimRole.CHILD,
                        friendship = 100,
                        romance = 0,
                        routine = RoutineActivity.PLAY,
                        posX = -2.2f,
                        posZ = 2.4f,
                        facing = 0f,
                        skinTone = profile.skinTone,
                        hairStyle = "CURLY",
                        hairColor = profile.hairColor,
                        outfitStyle = "SPORT",
                        outfitColor = "#E5B96B",
                        bodyBuild = 0.88f,
                        bodyHeight = 0.68f,
                        isChild = true
                    )
                    repository.upsertSimRelationship(childNpc)
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "childName" to childName,
                            "childAgeStage" to "Çocuk",
                            "funNeed" to 100,
                            "socialNeed" to 100
                        )
                    )
                    showToast("Ailene hoş geldin $childName! 3D evinde yaşamaya başladı!", "#E5B96B")
                }
                return
            }
        }

        val newFriend = (sim.friendship + fGain).coerceIn(0, 100)
        val newRomance = (sim.romance + rGain).coerceIn(0, 100)
        val newRole = when {
            sim.role == SimRole.SPOUSE || sim.role == SimRole.CHILD -> sim.role
            newRomance >= 50 -> SimRole.PARTNER
            newFriend >= 35 -> SimRole.FRIEND
            else -> SimRole.NEIGHBOR
        }
        val dx = _playerX.value - sim.posX
        val dz = _playerZ.value - sim.posZ
        val updatedSim = sim.copy(
            friendship = newFriend,
            romance = newRomance,
            role = newRole,
            facing = atan2(dx, dz)
        )
        _activeActionLabel.value = "${sim.name}: ${interaction.label}"
        actionResetMs = System.currentTimeMillis() + 2000L

        viewModelScope.launch {
            repository.upsertSimRelationship(updatedSim)
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + socialGain).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + funGain).coerceAtMost(100)
                )
            )
            showToast(msg, if (rGain > 0) "#C86475" else "#2F6E7E")
        }
    }

    fun openNpcChat(sim: SimNpcState) {
        _worldTapTarget.value = null
        walkTarget = null
        pendingSimInteract = null

        val liveSim = _liveNpcs.value.firstOrNull { it.npcId == sim.npcId } ?: sim
        if (_activeInterior.value == null) {
            val dist = hypot(_playerX.value - liveSim.posX, _playerZ.value - liveSim.posZ)
            if (dist > 3.0f) {
                _playerX.value = liveSim.posX - 1.1f
                _playerZ.value = liveSim.posZ
            }
            val dx = liveSim.posX - _playerX.value
            val dz = liveSim.posZ - _playerZ.value
            _playerFacing.value = atan2(dx, dz)

            _liveNpcs.value = _liveNpcs.value.map {
                if (it.npcId == liveSim.npcId) {
                    it.copy(facing = atan2(-dx, -dz))
                } else it
            }
        }

        _activeActionLabel.value = "${liveSim.name} ile sohbette"
        _activeNpcChat.value = liveSim
    }

    fun closeNpcChat() {
        _activeNpcChat.value = null
        _activeActionLabel.value = ""
    }

    fun conductNpcChatTopic(topicKey: NpcDialogueTopicKey, cost: Long) {
        val activeSim = _activeNpcChat.value ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return

        if (cost > 0 && profile.money < cost) {
            showToast("Bunun için $cost ₺ gerekli.", "#A84A35")
            return
        }

        val traits = profile.traitList()
        val socialMult = if (traits.contains(SimTrait.SOCIAL_BUTTERFLY)) 1.3f else 1.0f
        val romanticMult = if (traits.contains(SimTrait.ROMANTIC) || profile.aspirationEnum() == SimAspiration.SOULMATE) 1.3f else 1.0f

        var fGain = 0
        var rGain = 0
        var socialGain = 20
        var funGain = 12
        var inspirationGain = 0

        when (topicKey) {
            NpcDialogueTopicKey.LITERATURE -> {
                fGain = (15 * socialMult).roundToInt()
                socialGain = 22
                funGain = 14
                inspirationGain = 20
            }
            NpcDialogueTopicKey.NEIGHBORHOOD -> {
                fGain = (12 * socialMult).roundToInt()
                socialGain = 24
                funGain = 20
            }
            NpcDialogueTopicKey.DEEP_TALK -> {
                fGain = (18 * socialMult).roundToInt()
                socialGain = 20
                funGain = 12
                inspirationGain = 14
            }
            NpcDialogueTopicKey.ROMANCE -> {
                fGain = (10 * socialMult).roundToInt()
                rGain = (16 * romanticMult).roundToInt()
                socialGain = 22
                funGain = 18
            }
            NpcDialogueTopicKey.TREAT -> {
                fGain = (22 * socialMult).roundToInt()
                socialGain = 28
                funGain = 22
            }
        }

        val newFriend = (activeSim.friendship + fGain).coerceIn(0, 100)
        val newRomance = (activeSim.romance + rGain).coerceIn(0, 100)
        val newRole = when {
            activeSim.role == SimRole.SPOUSE || activeSim.role == SimRole.CHILD -> activeSim.role
            newRomance >= 50 -> SimRole.PARTNER
            newFriend >= 35 -> SimRole.FRIEND
            else -> SimRole.NEIGHBOR
        }

        val updatedSim = activeSim.copy(
            friendship = newFriend,
            romance = newRomance,
            role = newRole
        )

        _activeNpcChat.value = updatedSim
        _liveNpcs.value = _liveNpcs.value.map { if (it.npcId == updatedSim.npcId) updatedSim else it }

        viewModelScope.launch {
            repository.upsertSimRelationship(updatedSim)
            val updates = mutableMapOf<String, Any>(
                "socialNeed" to (profile.socialNeed + socialGain).coerceAtMost(100),
                "funNeed" to (profile.funNeed + funGain).coerceAtMost(100)
            )
            if (cost > 0) {
                updates["money"] = (profile.money - cost).coerceAtLeast(0L)
            }
            if (inspirationGain > 0) {
                updates["inspiration"] = (profile.inspiration + inspirationGain).coerceAtMost(100)
            }
            repository.updateProfileFields(currentUserId, updates)
        }
    }

    // --- Inventory Actions ---

    fun useInventoryItem(item: InventoryItem) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        when (item.category) {
            InventoryCategory.MEAL -> {
                viewModelScope.launch {
                    repository.consumeInventoryItem(item)
                    repository.updateProfileFields(currentUserId, mapOf("hunger" to (profile.hunger + 48).coerceAtMost(100), "energy" to (profile.energy + 18).coerceAtMost(100)))
                    grantNeedsShields(satietyTicks = 5, energyTicks = 2)
                    showToast("${item.title} yendi! +48 Açlık · Tokluk Koruması", "#4F6F61")
                }
            }
            InventoryCategory.FURNITURE -> {
                enterBuildMode()
                _pendingInventoryPlace.value = item
                showToast("Evin içinde boş bir kareye dokunarak ${item.title} yerleştir.", "#2F6E7E")
            }
            InventoryCategory.ART, InventoryCategory.GIFT -> {
                if (item.refKey.startsWith("book_")) {
                    readOwnedBook(item)
                } else {
                    viewModelScope.launch {
                        repository.consumeInventoryItem(item)
                        repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money + item.value)))
                        showToast("${item.title} satıldı (+${item.value} ₺)!", "#C99A4E")
                    }
                }
            }
        }
    }

    fun buyShowcaseBook(book: ShowcaseBook) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (book.userId == currentUserId) {
            showToast("Bu senin kendi eserin! Satışları ve imza gününü yönetebilirsin.", "#2F6E7E")
            return
        }
        val refKey = "book_${book.id}"
        if (inventoryItems.value.any { it.refKey == refKey }) {
            showToast("“${book.title}” zaten kütüphanende mevcut.", "#2F6E7E")
            return
        }
        val price = book.unitPrice.coerceAtLeast(10).toLong()
        if (profile.money < price) {
            showToast("Bu kitabı almak için $price ₺ gerekli.", "#A84A35")
            return
        }
        val royalty = (price * 0.65).toLong().coerceAtLeast(15L)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - price),
                    "funNeed" to (profile.funNeed + 8).coerceAtMost(100)
                )
            )
            repository.addInventoryItem(
                userId = currentUserId,
                category = InventoryCategory.ART,
                refKey = refKey,
                title = "📚 ${book.title}".take(80),
                value = price
            )
            val newSold = repository.incrementShowcaseCopiesSold(
                bookId = book.id,
                delta = 1,
                fallbackBook = book
            ).getOrDefault(book.copiesSold + 1)
            val updatedBook = book.copy(copiesSold = newSold, updatedAtMs = System.currentTimeMillis())

            // Credit another local account on the same device if applicable
            repository.creditLocalAuthorRoyalty(
                authorUserId = book.userId,
                bookId = book.id,
                royaltyAmount = royalty,
                copiesDelta = 1
            )

            // Broadcast sale & updated book count to LAN peers on the same Wi-Fi
            if (book.userId.isNotBlank() && !book.userId.startsWith("npc_")) {
                lanManager?.broadcastBookSale(
                    LanBookSale(
                        saleId = "sale_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(8)}",
                        bookId = book.id,
                        bookTitle = book.title,
                        authorUserId = book.userId,
                        buyerUserId = currentUserId,
                        buyerName = profile.penName.ifBlank { profile.fullName },
                        royaltyAmount = royalty
                    )
                )
                lanManager?.broadcastShowcaseBook(updatedBook)
            }

            showToast("“${book.title}” kütüphanene eklendi! (-$price ₺)", "#4F6F61")
        }
    }

    fun readShowcaseBook(book: ShowcaseBook) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val inspBonus = (18 + (book.quality / 5)).coerceIn(18, 38)
        val funBonus = (14 + (book.quality / 10)).coerceIn(14, 24)
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "inspiration" to (profile.inspiration + inspBonus).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + funBonus).coerceAtMost(100)
                )
            )
            showToast("“${book.title}” okundu · +$inspBonus İlham, +$funBonus Eğlence", "#2F6E7E")
        }
    }

    fun readOwnedBook(item: InventoryItem) {
        val bookId = item.refKey.removePrefix("book_")
        val match = showcaseBooks.value.firstOrNull { it.id == bookId }
        if (match != null) {
            readShowcaseBook(match)
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "inspiration" to (profile.inspiration + 24).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                )
            )
            showToast("${item.title} okundu · +24 İlham, +16 Eğlence", "#2F6E7E")
        }
    }

    fun promoteMyShowcaseBook(book: ShowcaseBook) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (book.userId != currentUserId) return
        val now = System.currentTimeMillis()
        val lastPromo = promotedBookCooldowns[book.id] ?: 0L
        val remainingSec = ((lastPromo + 60_000L) - now) / 1000L
        if (remainingSec > 0) {
            showToast("Yeni imza günü için $remainingSec saniye bekle.", "#2F6E7E")
            return
        }
        val cost = 150L
        if (profile.money < cost) {
            showToast("İmza günü ve vitrin tanıtımı için $cost ₺ gerekli.", "#A84A35")
            return
        }
        promotedBookCooldowns[book.id] = now
        val extraCopies = kotlin.random.Random.nextInt(3, 8)
        val unitRoyalty = (book.unitPrice * 0.60).toLong().coerceAtLeast(30L)
        val grossRoyalty = extraCopies * unitRoyalty
        viewModelScope.launch {
            val newSold = repository.incrementShowcaseCopiesSold(
                bookId = book.id,
                delta = extraCopies,
                fallbackBook = book
            ).getOrDefault(book.copiesSold + extraCopies)
            val netDelta = grossRoyalty - cost
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + netDelta).coerceAtLeast(0L),
                    "readers" to (profile.readers + extraCopies),
                    "reputation" to (profile.reputation + 8),
                    "socialNeed" to (profile.socialNeed + 14).coerceAtMost(100)
                )
            )
            val msId = book.id.removePrefix("bk_")
            val ms = manuscripts.value.firstOrNull { it.id == msId }
            val updatedMs = ms?.copy(copiesSold = newSold, totalRevenue = ms.totalRevenue + grossRoyalty.toInt())
            if (updatedMs != null) {
                repository.updateManuscript(
                    updatedMs.id,
                    mapOf("copiesSold" to newSold, "totalRevenue" to updatedMs.totalRevenue)
                )
                cloudRepository?.publishShowcaseBook(updatedMs)
            }
            val updatedBook = book.copy(copiesSold = newSold, updatedAtMs = now)
            lanManager?.broadcastShowcaseBook(updatedBook)
            showToast("İmza günü harika geçti! +$extraCopies satış, +$grossRoyalty ₺ telif (+8 İtibar)", "#C99A4E")
        }
    }

    fun broadcastOwnShowcaseBooksOverLan() {
        val ownBooks = showcaseBooks.value.filter { it.userId == currentUserId }
        ownBooks.forEach { lanManager?.broadcastShowcaseBook(it) }
    }

    // --- HUD Drawer & Helpers ---

    fun toggleDrawer(tab: HudDrawerTab) {
        if (tab == HudDrawerTab.BUILD) {
            if (_isBuildMode.value) exitBuildMode() else enterBuildMode()
            return
        }
        if (_isBuildMode.value) exitBuildMode()
        _activeDrawer.value = if (_activeDrawer.value == tab) HudDrawerTab.NONE else tab
    }

    fun closeDrawer() {
        _activeDrawer.value = HudDrawerTab.NONE
    }

    fun goHome() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        val homeRegion = resolveHomeRegion(profile?.homeRegionId)
        _activeInterior.value = null
        _nearbyInteriorStation.value = null
        _worldTapTarget.value = null
        _isSeated.value = false
        _isSleeping.value = false
        clearTourState()
        _foreignStopPrompt.value = null
        _activeActionLabel.value = null
        _activePanel.value = ActivePanel.NONE
        if (homeRegion.transportKind != RegionTransportKind.HOME_MODA) {
            travelToRegionInstant(
                region = homeRegion,
                targetX = homeRegion.homeDoorX,
                targetZ = homeRegion.homeDoorZ,
                arrivalToast = "${homeRegion.label} evine döndün!"
            )
            return
        }
        _dockedForeignRoute.value = null
        _dockedFerryRoute.value = null
        vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN }?.let { train ->
            train.x = 0f
            train.z = -37.8f
            train.headingRad = (kotlin.math.PI * 0.5).toFloat()
            train.currentSpeed = 0f
            train.isPlayerControlled = false
        }
        vehicles.firstOrNull { it.kind == VehicleKind.FERRY }?.let { ferry ->
            ferry.x = 0.0f
            ferry.z = 30.8f
            ferry.headingRad = (kotlin.math.PI * 0.5).toFloat()
            ferry.currentSpeed = 0f
            ferry.isPlayerControlled = false
        }
        _playerX.value = FRONT_DOOR_X
        _playerZ.value = 4.0f
        walkTarget = null
        pendingSubWaypoint = null
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
        showToast("Kadıköy–Moda evine döndün!", "#4F6F61")
    }

    fun dismissTapTarget() {
        _worldTapTarget.value = null
    }

    // --- Character Creator ---

    fun createProfile(profile: PlayerProfile) {
        viewModelScope.launch {
            if (_isCreatingCharacter.value) return@launch
            _isCreatingCharacter.value = true
            _creatorError.value = null

            val cloud = cloudRepository
            if (isCloudAccount && cloud == null) {
                _isCreatingCharacter.value = false
                _creatorError.value = "Google oturumu doğrulanmadan yeni karakter oluşturulamaz. Mevcut hesabın korunuyor."
                return@launch
            }

            val profileWithUid = profile.copy(
                id = currentUserId,
                userId = currentUserId
            )

            if (isCloudAccount && cloud != null) {
                val charsProbe = cloud.fetchSavedCharacters()
                if (charsProbe.isFailure) {
                    _isCreatingCharacter.value = false
                    _creatorError.value = "Bulut hesabı doğrulanamadı (${charsProbe.exceptionOrNull()?.localizedMessage ?: "bağlantı hatası"}). Tekrar dene."
                    return@launch
                }
                if (charsProbe.getOrNull().orEmpty().isNotEmpty()) {
                    _isCreatingCharacter.value = false
                    showToast("Bu Google hesabında zaten kayıtlı karakterin var! Eski hesabın yükleniyor...", "#2F6E7E")
                    verifyAndHydrateCloudAccount(force = true)
                    return@launch
                }

                val cloudCreateRes = cloud.createInitialUserProfileIfAbsent(
                    profileWithEmbeddedWorldMeta(profileWithUid),
                    _playerX.value,
                    _playerZ.value,
                    _playerFacing.value
                )
                if (cloudCreateRes.isFailure) {
                    val err = cloudCreateRes.exceptionOrNull()
                    _isCreatingCharacter.value = false
                    if (err is ExistingCloudAccountException) {
                        showToast("Bu Google hesabında zaten kayıtlı hesap bulundu! Eski verilerin yükleniyor...", "#2F6E7E")
                        verifyAndHydrateCloudAccount(force = true)
                    } else {
                        _creatorError.value = "Bulut profili oluşturulamadı: ${err?.localizedMessage ?: "bağlantı hatası"}. Lütfen tekrar dene."
                    }
                    return@launch
                }
                cloudVerifiedWritable = true
            }

            val res = repository.createProfile(profileWithUid)
            _isCreatingCharacter.value = false
            res.onFailure {
                _creatorError.value = it.localizedMessage ?: "Profil oluşturulamadı."
            }.onSuccess {
                showToast("Yeni hayatına hoş geldin, ${profileWithUid.penName}!", "#4F6F61")
                repository.observeSavedCharacters(currentUserId).first().forEach { ch ->
                    cloudRepository?.syncSavedCharacter(ch)?.onFailure { err ->
                        Log.w(TAG, "Initial saved character cloud sync warning: ${err.localizedMessage}")
                    }
                }
                val msRes = repository.createManuscript(
                    Manuscript(
                        userId = currentUserId,
                        title = "Moda Günlükleri",
                        genre = "Roman",
                        synopsis = "Yeni taşındığım mahallede başlayan hikâyem.",
                        chapterText = "Sabah güneşi pencereden içeri süzülürken kahvemi aldım ve ilk satırları yazdım.",
                        wordCount = 13,
                        quality = 54,
                        stage = PublishingStage.DRAFT.name,
                        authorName = profileWithUid.penName,
                        coverHex = "#A84A35"
                    )
                )
                msRes.onSuccess {
                    repository.getManuscriptsSnapshot(currentUserId).forEach { ms ->
                        cloudRepository?.syncManuscript(ms)
                    }
                }
                syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
                syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
            }
        }
    }

    fun saveEditedCharacter(edited: PlayerProfile) {
        viewModelScope.launch {
            _isCreatingCharacter.value = true
            _creatorError.value = null
            val res = repository.updateCharacterAppearance(currentUserId, edited)
            _isCreatingCharacter.value = false
            res.onFailure {
                _creatorError.value = it.localizedMessage ?: "Karakter kaydedilemedi."
                showToast(_creatorError.value ?: "Hata", "#B34B3D")
            }.onSuccess { savedChar ->
                _activePanel.value = ActivePanel.NONE
                showToast("${savedChar.penName} görünümü kaydedildi!", "#4F6F61")
                val latestProfile = repository.observeProfile(currentUserId).first() ?: edited
                cloudRepository?.syncSavedCharacter(savedChar)
                cloudRepository?.syncUserProfile(latestProfile, _playerX.value, _playerZ.value, _playerFacing.value)
                syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
                syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
            }
        }
    }

    fun createNewCharacterSlot(newProfile: PlayerProfile) {
        viewModelScope.launch {
            _isCreatingCharacter.value = true
            _creatorError.value = null
            val res = repository.createNewCharacterSlot(currentUserId, newProfile)
            _isCreatingCharacter.value = false
            res.onFailure {
                _creatorError.value = it.localizedMessage ?: "Yeni karakter oluşturulamadı."
                showToast(_creatorError.value ?: "Hata", "#B34B3D")
            }.onSuccess { newChar ->
                _activePanel.value = ActivePanel.NONE
                showToast("${newChar.penName} (${newChar.slotName}) oluşturuldu!", "#2F6E7E")
                val latestProfile = repository.observeProfile(currentUserId).first() ?: newProfile
                repository.observeSavedCharacters(currentUserId).first().forEach { ch ->
                    cloudRepository?.syncSavedCharacter(ch)
                }
                cloudRepository?.syncUserProfile(latestProfile, _playerX.value, _playerZ.value, _playerFacing.value)
                syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
                syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
            }
        }
    }

    fun switchCharacterSlot(characterId: String) {
        viewModelScope.launch {
            val res = repository.switchActiveCharacter(currentUserId, characterId)
            res.onFailure {
                showToast(it.localizedMessage ?: "Karaktere geçilemedi.", "#B34B3D")
            }.onSuccess { switched ->
                _activePanel.value = ActivePanel.NONE
                showToast("${switched.penName} karakterine geçildi!", "#2F6E7E")
                val latestProfile = repository.observeProfile(currentUserId).first()
                repository.observeSavedCharacters(currentUserId).first().forEach { ch ->
                    cloudRepository?.syncSavedCharacter(ch)
                }
                if (latestProfile != null) {
                    cloudRepository?.syncUserProfile(latestProfile, _playerX.value, _playerZ.value, _playerFacing.value)
                }
                syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
                syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
            }
        }
    }

    fun deleteCharacterSlot(characterId: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedCharacter(currentUserId, characterId)
            res.onFailure {
                showToast(it.localizedMessage ?: "Karakter silinemedi.", "#B34B3D")
            }.onSuccess {
                showToast("Karakter yuvası silindi.", "#9E5146")
                cloudRepository?.deleteSavedCharacter(characterId)
                repository.observeSavedCharacters(currentUserId).first().forEach { ch ->
                    cloudRepository?.syncSavedCharacter(ch)
                }
                val latestProfile = repository.observeProfile(currentUserId).first()
                if (latestProfile != null) {
                    cloudRepository?.syncUserProfile(latestProfile, _playerX.value, _playerZ.value, _playerFacing.value)
                }
                syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
                syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
            }
        }
    }

    // --- Publishing / Writing Desk / Social Sheet Actions ---

    fun openWritingDesk(venue: VenueId = VenueId.STUDIO, specific: Manuscript? = null) {
        val penName = (profileState.value as? ProfileUiState.Ready)?.profile?.penName ?: "Yazar"
        val draft = specific
            ?: manuscripts.value.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }
            ?: Manuscript(
                userId = currentUserId,
                title = "Kadıköy Rüzgârı",
                genre = "Edebi Roman",
                synopsis = "Moda sahilinde başlayan, edebiyat ve hatıralarla örülü bir yaşam anlatısı.",
                chapterText = "Moda İskelesi'nde akşam güneşi denize kavuşurken, sararmış defterimin kapağını açtım...",
                authorName = penName,
                quality = 46
            )
        val desk = homeFurniture.value.firstOrNull { it.kind == FurnitureKind.DESK }
        if (desk != null) {
            val (fx, fz) = homeGridToWorld(desk.gridX, desk.gridZ)
            _playerX.value = fx
            _playerZ.value = fz
            _playerFacing.value = 0f
        }
        _activeDeskVenue.value = venue
        _activeManuscript.value = draft
        _isSeated.value = true
        _activePanel.value = ActivePanel.WRITING_DESK
    }

    fun standUpFromDesk() {
        _isSeated.value = false
        _activePanel.value = ActivePanel.NONE
    }

    fun wakeUp() {
        cancelActiveActivity(silent = false)
    }

    fun saveManuscriptText(title: String, chapterText: String, wordCount: Int, quality: Int) {
        val current = _activeManuscript.value ?: return
        val venue = _activeDeskVenue.value
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val mood = computeSimMood(profile, _activeActionLabel.value)
        val (moodBonusPct, moodLabel) = computeWritingMoodBonus(mood, _simMinuteOfDay.value)
        val holidayMult = activeSpecialDay.value.writingMultiplier
        val boostedQuality = (quality * (1f + moodBonusPct / 100f) * holidayMult).toInt().coerceIn(10, 100)
        viewModelScope.launch {
            if (current.id.isBlank()) {
                repository.createManuscript(
                    current.copy(title = title, chapterText = chapterText, wordCount = wordCount, quality = boostedQuality, venueBonus = venue.qualityBonus, authorName = profile.penName)
                ).onSuccess { newId ->
                    val savedMs = current.copy(id = newId, title = title, chapterText = chapterText, wordCount = wordCount, quality = boostedQuality, venueBonus = venue.qualityBonus, authorName = profile.penName)
                    _activeManuscript.value = savedMs
                    cloudRepository?.syncManuscript(savedMs)
                }
            } else {
                repository.updateManuscript(
                    current.id,
                    mapOf("title" to title, "chapterText" to chapterText, "wordCount" to wordCount, "quality" to boostedQuality, "venueBonus" to venue.qualityBonus)
                ).onSuccess {
                    val savedMs = current.copy(title = title, chapterText = chapterText, wordCount = wordCount, quality = boostedQuality, venueBonus = venue.qualityBonus)
                    _activeManuscript.value = savedMs
                    cloudRepository?.syncManuscript(savedMs)
                }
            }

            // Real author career progress, inspiration, and mood-coupled reputation gain:
            val careerShiftProg = (wordCount / 10).coerceIn(5, 35)
            val repBoost = if (boostedQuality >= 75) 8 else if (boostedQuality >= 58) 5 else 2
            val energyDelta = if (wordCount > 120) -4 else -2
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "workProgress" to (profile.workProgress + careerShiftProg).coerceAtMost(100),
                    "reputation" to (profile.reputation + repBoost),
                    "inspiration" to (profile.inspiration + 16).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 10).coerceAtMost(100),
                    "energy" to (profile.energy + energyDelta).coerceIn(8, 100)
                )
            )
            showToast("“$title” kaydedildi · Kalite $boostedQuality ($moodLabel)", "#4F6F61")
        }
    }

    fun createNewDraft(title: String, genre: String, synopsis: String, coverHex: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            repository.createManuscript(
                Manuscript(userId = currentUserId, title = title, genre = genre, synopsis = synopsis, authorName = profile.penName, coverHex = coverHex, quality = 38)
            ).onSuccess { showToast("“$title” taslağı açıldı.", "#4F6F61") }
        }
    }

    private fun stepPublishingPipeline() {
        val currentList = manuscripts.value
        if (currentList.isEmpty()) return
        viewModelScope.launch {
            for (ms in currentList) {
                val stage = ms.stageEnum()
                if (stage != PublishingStage.DRAFT && stage != PublishingStage.PUBLISHED) {
                    if (!ms.revisionRequired && ms.stageProgress < 100) {
                        val step = when (stage) {
                            PublishingStage.PRINTING, PublishingStage.BOARD_REVIEW -> 14
                            PublishingStage.CONTRACT, PublishingStage.PRINT_SPEC -> 22
                            else -> 18
                        }
                        val nextProgress = (ms.stageProgress + step).coerceAtMost(100)
                        repository.updateManuscript(ms.id, mapOf("stageProgress" to nextProgress))
                    }
                } else if (stage == PublishingStage.PUBLISHED) {
                    val capacity = (ms.printRun.coerceAtLeast(250)) * ms.edition.coerceAtLeast(1)
                    if (ms.copiesSold < capacity) {
                        val batch = ((ms.quality / 14) + if (ms.signingEventDone) 9 else 4).coerceIn(2, 22)
                        val newSold = (ms.copiesSold + batch).coerceAtMost(capacity)
                        val actualDelta = newSold - ms.copiesSold
                        if (actualDelta > 0) {
                            val rate = if (ms.modeEnum() == PublisherMode.SELF) 0.70f else (ms.royaltyRate / 100f)
                            val earned = (actualDelta * ms.unitPrice * rate).toInt().coerceAtLeast(15)
                            repository.updateManuscript(
                                ms.id,
                                mapOf(
                                    "copiesSold" to newSold,
                                    "pendingRoyalty" to (ms.pendingRoyalty + earned)
                                )
                            )
                            if (newSold >= capacity) {
                                showToast("“${ms.title}” ${ms.edition}. baskıyı tüketti! Yeni baskı alabilirsin.", "#C99A4E")
                            }
                        }
                    }
                }
            }
        }
    }

    fun submitToPublisher(ms: Manuscript, house: PublisherHouse) {
        viewModelScope.launch {
            val needsRevision = ms.quality in (house.minQuality - 14) until house.minQuality
            val note = if (needsRevision) {
                "${house.editorName}: Ön okuma sonrası tempo ve diyaloglarda revizyon gerekebilir."
            } else {
                ""
            }
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "publisherMode" to PublisherMode.TRADITIONAL.name,
                    "publisherName" to house.name,
                    "royaltyRate" to house.royaltyRate,
                    "advanceAmount" to house.advanceBase,
                    "contractYears" to 3,
                    "printRun" to 1000,
                    "revisionRequired" to false,
                    "revisionNote" to note,
                    "stage" to PublishingStage.BETA_READER.name,
                    "stageProgress" to 20
                )
            ).onSuccess {
                showToast("“${ms.title}” ${house.name} ön okuma sırasına alındı!", "#2F6E7E")
            }
        }
    }

    fun startSelfPublish(ms: Manuscript, paper: String, binding: String, printRun: Int, unitPrice: Int) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val printCost = (printRun * 14L).coerceAtLeast(1200L)
        if (profile.money < printCost) {
            showToast("Matbaa baskı maliyeti için $printCost ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            val isbnCode = "978-625-${kotlin.random.Random.nextInt(100, 999)}-${kotlin.random.Random.nextInt(10, 99)}"
            val bandrol = "THG-${kotlin.random.Random.nextInt(10000, 99999)}"
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - printCost),
                    "reputation" to (profile.reputation + 20),
                    "workProgress" to (profile.workProgress + 25).coerceAtMost(100)
                )
            )
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "publisherMode" to PublisherMode.SELF.name,
                    "publisherName" to "${profile.penName} Yayınları",
                    "paperType" to paper,
                    "bindingType" to binding,
                    "printRun" to printRun,
                    "unitPrice" to unitPrice,
                    "stage" to PublishingStage.PRINTING.name,
                    "stageProgress" to 35,
                    "isbn" to isbnCode,
                    "bandrolCode" to bandrol,
                    "royaltyRate" to 75
                )
            )
            showToast("Cağaloğlu Matbaası'nda $printRun adet baskı başladı! (-$printCost ₺)", "#C99A4E")
        }
    }

    fun fastForwardManuscriptStage(ms: Manuscript) {
        if (ms.revisionRequired) {
            showToast("Önce editörün istediği revizyonu tamamlamalısın.", "#E59535")
            return
        }
        viewModelScope.launch {
            repository.updateManuscript(ms.id, mapOf("stageProgress" to 100))
            showToast("“${ms.title}” bu aşamayı tamamladı! Sonraki adıma geçebilirsin.", "#4F6F61")
        }
    }

    fun completeManuscriptRevision(ms: Manuscript) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            val nextStage = if (ms.stageEnum() == PublishingStage.BOARD_REVIEW) {
                PublishingStage.CONTRACT.name
            } else {
                ms.stage
            }
            val nextQuality = (ms.quality + 10).coerceAtMost(100)
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "revisionRequired" to false,
                    "revisionNote" to "",
                    "quality" to nextQuality,
                    "stage" to nextStage,
                    "stageProgress" to 100
                )
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - 4).coerceAtLeast(10),
                    "inspiration" to (profile.inspiration + 10).coerceAtMost(100),
                    "reputation" to (profile.reputation + 8)
                )
            )
            showToast("Revizyon tamamlandı! Kalite +10 ($nextQuality) · Sözleşme hazır.", "#4F6F61")
        }
    }

    fun hostBookSigningEvent(ms: Manuscript) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (ms.signingEventDone) return
        viewModelScope.launch {
            val holiday = activeSpecialDay.value
            val capacity = (ms.printRun.coerceAtLeast(250)) * ms.edition.coerceAtLeast(1)
            val bonusSales = ((75 + ms.quality * 2) * holiday.salesMultiplier).roundToInt().coerceAtLeast(60)
            val newSold = (ms.copiesSold + bonusSales).coerceAtMost(capacity)
            val rate = if (ms.modeEnum() == PublisherMode.SELF) 0.70f else (ms.royaltyRate / 100f)
            val eventBonus = (bonusSales * ms.unitPrice * rate).toLong().coerceAtLeast(600L)
            val repAdd = 18 + holiday.reputationBonus
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "signingEventDone" to true,
                    "copiesSold" to newSold,
                    "totalRevenue" to (ms.totalRevenue + eventBonus.toInt())
                )
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + eventBonus),
                    "reputation" to (profile.reputation + repAdd),
                    "readers" to (profile.readers + (65 * holiday.salesMultiplier).roundToInt()),
                    "socialNeed" to (profile.socialNeed + 22).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                )
            )
            val holidaySuffix = if (holiday != SpecialDayTheme.NONE) " (${holiday.shortLabel} bonusu!)" else ""
            showToast("Moda imza günü büyük ilgi gördü$holidaySuffix! +$bonusSales satış · +$eventBonus ₺", "#C99A4E")
        }
    }

    fun collectRoyaltyPayout(ms: Manuscript) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.careerEnum() != SimCareer.WRITER) {
            showToast("Yazarlık dışındaki meslekler (Yazılım Mühendisliği vb.) telif geliri kazanamaz. Yalnızca mesai maaşı alırsınız!", "#D64545")
            return
        }
        val basePayout = ms.pendingRoyalty.toLong()
        if (basePayout <= 0L) return
        val grantMult = policyRoyaltyMultiplier(_politicsState.value.activePolicies)
        val payout = (basePayout * grantMult).toLong().coerceAtLeast(basePayout)
        viewModelScope.launch {
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "pendingRoyalty" to 0,
                    "totalRevenue" to (ms.totalRevenue + payout.toInt())
                )
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money + payout))
            )
            val bonusTag = if (grantMult > 1.0) " (+%20 Kültür Bursu dahil)" else ""
            showToast("6 aylık telif hakedişi hesabına yattı$bonusTag: +$payout ₺", "#4F6F61")
        }
    }

    fun orderReprint(ms: Manuscript) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val nextEdition = ms.edition + 1
        val isSelf = ms.modeEnum() == PublisherMode.SELF
        val selfCost = if (isSelf) (ms.printRun.coerceAtLeast(250) * 8L) else 0L
        if (isSelf && profile.money < selfCost) {
            showToast("${nextEdition}. baskı matbaa maliyeti için $selfCost ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            val reprintBonus = if (isSelf) 0L else (ms.advanceAmount / 4L).coerceAtLeast(1500L)
            repository.updateManuscript(
                ms.id,
                mapOf(
                    "edition" to nextEdition,
                    "signingEventDone" to false,
                    "stageProgress" to 100
                )
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - selfCost + reprintBonus),
                    "reputation" to (profile.reputation + 22),
                    "readers" to (profile.readers + 50)
                )
            )
            val msg = if (isSelf) {
                "“${ms.title}” $nextEdition. baskıya girdi! (-$selfCost ₺)"
            } else {
                "“${ms.title}” $nextEdition. baskıya girdi! (+$reprintBonus ₺ yeni baskı primi)"
            }
            showToast(msg, "#C99A4E")
        }
    }

    fun advanceManuscriptStage(ms: Manuscript) {
        if (ms.revisionRequired) {
            showToast("Önce editör revizyonunu tamamlamalısın.", "#E59535")
            return
        }
        val currentStage = ms.stageEnum()
        val next = currentStage.nextStage() ?: return
        viewModelScope.launch {
            val isNowPublished = next == PublishingStage.PUBLISHED
            val now = System.currentTimeMillis()
            val updates = mutableMapOf<String, Any>(
                "stage" to next.name,
                "stageProgress" to if (isNowPublished) 100 else 30,
                "quality" to (ms.quality + 3).coerceAtMost(100),
                "updatedAtMs" to now
            )

            // Realistic editorial gate: Board review can trigger a revision note for borderline manuscripts
            if (currentStage == PublishingStage.BOARD_REVIEW && next == PublishingStage.CONTRACT && ms.publisherMode == PublisherMode.TRADITIONAL.name) {
                val house = TURKISH_PUBLISHERS.firstOrNull { it.name.equals(ms.publisherName, ignoreCase = true) }
                if (house != null && ms.quality < house.minQuality && ms.revisionNote.isNotBlank()) {
                    updates["stage"] = PublishingStage.BOARD_REVIEW.name
                    updates["stageProgress"] = 70
                    updates["revisionRequired"] = true
                    repository.updateManuscript(ms.id, updates)
                    showToast("${house.name} revizyon talep etti! Notu inceleyip tamamla.", "#E59535")
                    return@launch
                }
            }

            if (next == PublishingStage.ISBN_BANDROL && ms.isbn.isBlank()) {
                updates["isbn"] = "978-625-${kotlin.random.Random.nextInt(100, 999)}-${kotlin.random.Random.nextInt(10, 99)}"
                updates["bandrolCode"] = "THG-${kotlin.random.Random.nextInt(10000, 99999)}"
            }

            if (isNowPublished) {
                val isbnCode = ms.isbn.ifBlank { "978-625-${kotlin.random.Random.nextInt(100, 999)}-${kotlin.random.Random.nextInt(10, 99)}" }
                val bandrolCode = ms.bandrolCode.ifBlank { "THG-${kotlin.random.Random.nextInt(10000, 99999)}" }
                val capacity = ms.printRun.coerceAtLeast(250)
                val initialSales = (ms.quality * 6 + kotlin.random.Random.nextInt(25, 70)).coerceIn(40, capacity)
                val rate = if (ms.modeEnum() == PublisherMode.SELF) 0.70f else (ms.royaltyRate / 100f)
                val bookRevenue = (initialSales * ms.unitPrice * rate).toLong()
                updates["isbn"] = isbnCode
                updates["bandrolCode"] = bandrolCode
                updates["copiesSold"] = initialSales
                updates["totalRevenue"] = bookRevenue.toInt()

                val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                if (profile != null) {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money + bookRevenue),
                            "reputation" to (profile.reputation + 30),
                            "workProgress" to (profile.workProgress + 40).coerceAtMost(100)
                        )
                    )
                }
                val publishedMs = ms.copy(isbn = isbnCode, stage = next.name, copiesSold = initialSales)
                repository.publishToShowcase(publishedMs)
                cloudRepository?.publishShowcaseBook(publishedMs)
                cloudRepository?.syncManuscript(publishedMs)
                lanManager?.broadcastShowcaseBook(
                    ShowcaseBook(
                        id = "bk_${publishedMs.id}",
                        userId = publishedMs.userId,
                        title = publishedMs.title,
                        authorName = publishedMs.authorName,
                        publisherName = publishedMs.publisherName,
                        genre = publishedMs.genre,
                        synopsis = publishedMs.synopsis,
                        isbn = isbnCode,
                        quality = publishedMs.quality,
                        unitPrice = publishedMs.unitPrice,
                        copiesSold = initialSales,
                        listedActive = true,
                        coverHex = publishedMs.coverHex,
                        authorPlatform = "WIFI",
                        createdAtMs = System.currentTimeMillis(),
                        updatedAtMs = System.currentTimeMillis()
                    )
                )
                showToast("“${ms.title}” kitapçılarda satışta! (+$bookRevenue ₺ ilk telif)", "#C99A4E")
            } else {
                showToast("“${ms.title}”: ${next.label} aşamasına ilerledi.", "#4F6F61")
            }
            repository.updateManuscript(ms.id, updates)
        }
    }

    fun signAuthor(author: SignableAuthor) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val advance = (author.signingCost * 0.65f).toLong()
        if (profile.money < advance) {
            showToast("Yazar sözleşmesi için $advance ₺ avans bütçesi gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - advance),
                    "reputation" to (profile.reputation + 25)
                )
            )
            repository.createManuscript(
                Manuscript(
                    userId = currentUserId,
                    title = author.bookTitle,
                    authorName = author.name,
                    genre = author.genre,
                    synopsis = author.synopsis,
                    quality = author.quality,
                    stage = PublishingStage.PUBLISHED.name,
                    stageProgress = 100,
                    publisherMode = PublisherMode.SIGNED_AUTHOR.name,
                    publisherName = "${profile.penName} Yayın Evi",
                    copiesSold = 150,
                    unitPrice = 215,
                    royaltyRate = 14,
                    coverHex = author.coverHex
                )
            )
            showToast("${author.name} ile yayın sözleşmesi imzalandı!", "#4F6F61")
        }
    }

    fun sendChat(text: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            val hasHumanPeers = cloudRepository != null || (lanManager?.connectedPeerCount?.value ?: 0) > 0
            val cloud = cloudRepository
            if (cloud != null) {
                val res = cloud.sendChatMessage(profile.penName, text, "CHAT")
                if (res.isFailure) {
                    val saved = repository.sendChatMessage(currentUserId, profile.penName, text, "CHAT", triggerNpcReply = !hasHumanPeers)
                    saved.onSuccess { msg -> lanManager?.broadcastChat(msg) }
                }
            } else {
                val saved = repository.sendChatMessage(currentUserId, profile.penName, text, "CHAT", triggerNpcReply = !hasHumanPeers)
                saved.onSuccess { msg -> lanManager?.broadcastChat(msg) }
            }
        }
    }

    fun connectManualLanPeer(rawAddress: String, onResult: (Result<String>) -> Unit) {
        val lan = lanManager ?: run {
            onResult(Result.failure(IllegalStateException("Yerel ağ yöneticisi aktif değil.")))
            return
        }
        viewModelScope.launch {
            val res = lan.connectManualPeer(rawAddress)
            if (res.isSuccess) {
                lastLanPresenceSyncMs = 0L
                syncLanPresenceIfNeeded(System.currentTimeMillis())
            }
            onResult(res)
        }
    }

    fun prepareForSignOut() {
        isSigningOut = true
        cloudSyncJob?.cancel()
        cloudSyncJob = null
        cloudVerifyJob?.cancel()
        cloudVerifyJob = null
        lanManager?.stop()
    }

    override fun onCleared() {
        super.onCleared()
        lanManager?.stop()
    }

    private fun isVehicleBlockedByStructure(nx: Float, nz: Float, v: VehicleState): Boolean {
        if (v.kind == VehicleKind.FERRY || v.kind == VehicleKind.EXPRESS_TRAIN) return false
        val halfX = if (v.axisZ) 0.85f else if (v.kind == VehicleKind.TRAM) 2.65f else 1.45f
        val halfZ = if (v.axisZ) 1.45f else 0.85f
        // Protect home lot & yard + Villa/Yali east swimming pool (X ∈ [-8.85, 9.55], Z ∈ [-7.2, 7.2])
        if (nx + halfX > -8.85f && nx - halfX < 9.55f && nz + halfZ > -7.2f && nz - halfZ < 7.2f) {
            return true
        }
        // Protect every city venue building footprint
        for (venue in DistrictVenue.entries) {
            val vw = venue.width * 0.5f + 0.15f
            val vd = venue.depth * 0.5f + 0.15f
            if (nx + halfX > venue.x - vw && nx - halfX < venue.x + vw &&
                nz + halfZ > venue.z - vd && nz - halfZ < venue.z + vd
            ) {
                return true
            }
        }
        return false
    }

    private fun nearestDistrictVenueName(): String {
        val px = _playerX.value
        val pz = _playerZ.value
        val nearest = DistrictVenue.entries.minByOrNull { hypot(it.x - px, it.z - pz) }
        return if (nearest != null && hypot(nearest.x - px, nearest.z - pz) <= 18f) {
            nearest.title
        } else "Kadıköy · Moda"
    }

    private fun currentActiveRegion(): HomeRegionSpec =
        resolveActiveRegion(_dockedFerryRoute.value, _dockedForeignRoute.value)

    private fun buildCurrentPresencePayload(
        profile: PlayerProfile,
        nowMs: Long,
        platform: String
    ): PlayerPresence {
        val activeRegion = currentActiveRegion()
        val homeRegion = resolveHomeRegion(profile.homeRegionId)
        val furnitureSummary = summarizeHomeFurnitureForPresence(homeFurniture.value)
        val polState = _politicsState.value
        val civicTitle = if (profile.careerEnum() == SimCareer.POLITICIAN || polState.mayorElected || polState.supportPoints >= 30) {
            polState.civicRank.title
        } else {
            ""
        }
        val worldMeta = PresenceWorldMeta(
            activeRegionId = activeRegion.id,
            homeRegionId = homeRegion.id,
            homeTier = profile.homeTier,
            homeFloorStyle = profile.homeFloorStyle,
            homeWallStyle = profile.homeWallStyle,
            furnitureSummary = furnitureSummary,
            civicRoleLabel = civicTitle
        )
        val mergedAppearance = embedWorldMetaInAppearanceJson(profile.appearanceJson, worldMeta)
        val venueLabel = when {
            _dockedForeignRoute.value != null -> "${activeRegion.shortLabel} · ${_dockedForeignRoute.value!!.countryLabel}"
            _dockedFerryRoute.value != null -> "${activeRegion.shortLabel} İskelesi"
            else -> nearestDistrictVenueName()
        }.take(60)
        return PlayerPresence(
            id = currentUserId,
            userId = currentUserId,
            penName = profile.penName,
            onlineActive = true,
            posX = _playerX.value.toDouble(),
            posZ = _playerZ.value.toDouble(),
            facing = _playerFacing.value.toDouble(),
            venueName = venueLabel,
            seatedTyping = _activePanel.value == ActivePanel.WRITING_DESK,
            skinTone = profile.skinTone,
            hairStyle = profile.hairStyle,
            hairColor = profile.hairColor,
            outfitStyle = profile.outfitStyle,
            outfitColor = profile.outfitColor,
            glassesOn = profile.glassesOn,
            spouseName = profile.spouseName,
            platform = platform,
            genderFrame = profile.bodyFrame,
            facialHair = profile.facialHair,
            appearanceJson = mergedAppearance,
            activeRegionId = activeRegion.id,
            homeRegionId = homeRegion.id,
            homeTier = profile.homeTier,
            homeFloorStyle = profile.homeFloorStyle,
            homeWallStyle = profile.homeWallStyle,
            homeFurnitureSummary = furnitureSummary,
            updatedAtMs = nowMs
        )
    }

    private fun syncCloudPresenceIfNeeded(nowMs: Long, force: Boolean = false) {
        val cloud = cloudRepository ?: return
        if (isSigningOut) return
        if (isCloudAccount && !cloudVerifiedWritable) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val px = _playerX.value
        val pz = _playerZ.value
        val moved = lastCloudPosX.isNaN() || hypot(px - lastCloudPosX, pz - lastCloudPosZ) >= 0.9f
        val elapsed = nowMs - lastCloudPresenceSyncMs
        if (force || (elapsed >= 4500L && (moved || elapsed >= 18_000L))) {
            lastCloudPresenceSyncMs = nowMs
            lastCloudPosX = px
            lastCloudPosZ = pz
            val facing = _playerFacing.value
            val payload = buildCurrentPresencePayload(profile, nowMs, CloudMultiplayerRepository.PLATFORM_ANDROID)
            cloudSyncJob?.cancel()
            cloudSyncJob = viewModelScope.launch {
                cloud.upsertPresence(payload)
                if (force || nowMs - lastCloudProfileSyncMs >= 45_000L) {
                    lastCloudProfileSyncMs = nowMs
                    cloud.syncUserProfile(profileWithEmbeddedWorldMeta(profile), px, pz, facing)
                    syncCloudEconomyNow(force = force, fallbackProfile = profile)
                }
            }
        }
    }

    private fun syncLanPresenceIfNeeded(nowMs: Long, force: Boolean = false) {
        val lan = lanManager ?: return
        if (isSigningOut) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val px = _playerX.value
        val pz = _playerZ.value
        val moved = lastLanPosX.isNaN() || hypot(px - lastLanPosX, pz - lastLanPosZ) >= 0.45f
        val elapsed = nowMs - lastLanPresenceSyncMs
        if (force || (elapsed >= 1200L && (moved || elapsed >= 3500L))) {
            lastLanPresenceSyncMs = nowMs
            lastLanPosX = px
            lastLanPosZ = pz
            lan.broadcastPresence(
                buildCurrentPresencePayload(profile, nowMs, LanMultiplayerManager.PLATFORM_WIFI)
            )
        }
    }

    fun buyRing(ring: RingOption) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < ring.price) return
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - ring.price), "ownedRing" to ring.name))
            showToast("${ring.name} satın alındı!", "#C99A4E")
            _activePanel.value = ActivePanel.NONE
        }
    }

    fun sendFriendRequest(target: PlayerPresence) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            val res = repository.createSocialEvent(
                fromUid = currentUserId,
                fromName = profile.penName,
                toUid = target.userId,
                toName = target.penName,
                eventType = "FRIEND_REQUEST",
                note = "Kadıköy–Moda'da kalem arkadaşı olmak ister misin?"
            )
            res.onSuccess { ev ->
                lanManager?.broadcastSocialEvent(ev)
                cloudRepository?.sendSocialEvent(ev)
                showToast("${target.penName} yazarına arkadaşlık isteği gönderildi!", "#2F6E7E")
            }
        }
    }

    fun sendFriendRequestByCode(rawQuery: String, onResult: (Result<String>) -> Unit) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: run {
            onResult(Result.failure(IllegalStateException("Profil henüz hazır değil.")))
            return
        }
        val query = rawQuery.trim()
        if (query.isEmpty()) {
            onResult(Result.failure(IllegalArgumentException("Lütfen bir yazar kodu veya mahlas gir.")))
            return
        }
        if (query.equals(currentUserId, ignoreCase = true) || query.equals(profile.penName, ignoreCase = true)) {
            onResult(Result.failure(IllegalArgumentException("Kendini arkadaş olarak ekleyemezsin.")))
            return
        }
        viewModelScope.launch {
            val localMatch = onlinePlayers.value.firstOrNull {
                it.userId != currentUserId &&
                    (it.userId.equals(query, ignoreCase = true) || it.penName.equals(query, ignoreCase = true))
            }
            val resolvedTarget: PlayerPresence? = localMatch ?: run {
                val cloud = cloudRepository
                if (cloud == null) null
                else cloud.findOnlinePlayerByUid(query).getOrNull()
            }
            if (resolvedTarget == null) {
                onResult(
                    Result.failure(
                        IllegalStateException(
                            if (cloudRepository == null) {
                                "Bu mahlas şu an listede yok. Farklı şehirlerden kodla eklemek için Google ile giriş yap."
                            } else {
                                "Bu yazar şu an çevrimiçi görünmüyor. Arkadaşının oyuna girdiğinden emin olup kodu kontrol et."
                            }
                        )
                    )
                )
                return@launch
            }
            val res = repository.createSocialEvent(
                fromUid = currentUserId,
                fromName = profile.penName,
                toUid = resolvedTarget.userId,
                toName = resolvedTarget.penName,
                eventType = "FRIEND_REQUEST",
                note = "Kadıköy–Moda'da kalem arkadaşı olmak ister misin?"
            )
            res.onSuccess { ev ->
                lanManager?.broadcastSocialEvent(ev)
                cloudRepository?.sendSocialEvent(ev)
                val msg = "${resolvedTarget.penName} yazarına arkadaşlık isteği gönderildi!"
                showToast(msg, "#2F6E7E")
                onResult(Result.success(msg))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun buyCoffeeFor(target: PlayerPresence) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < 90L) {
            showToast("Kahve ikramı için 90₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - 90L),
                    "socialNeed" to (profile.socialNeed + 14).coerceAtMost(100)
                )
            )
            val res = repository.createSocialEvent(
                fromUid = currentUserId,
                fromName = profile.penName,
                toUid = target.userId,
                toName = target.penName,
                eventType = "COFFEE_GIFT",
                note = "Moda Kafe'den sıcak bir Türk kahvesi ısmarladı ☕"
            )
            res.onSuccess { ev ->
                lanManager?.broadcastSocialEvent(ev)
                cloudRepository?.sendSocialEvent(ev)
            }
            val chatNote = "${profile.penName}, ${target.penName} için Moda Kafe'den kahve ısmarladı ☕"
            val chatRes = repository.sendChatMessage(currentUserId, profile.penName, chatNote, kind = "EVENT", triggerNpcReply = false)
            chatRes.onSuccess { msg -> lanManager?.broadcastChat(msg) }
            cloudRepository?.sendChatMessage(profile.penName, chatNote, kind = "EVENT")
            showToast("${target.penName} için kahve ısmarlandı ☕", "#4F6F61")
        }
    }

    fun sendMarriageProposal(target: PlayerPresence, ringName: String, venueName: String, note: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            val res = repository.createSocialEvent(
                fromUid = currentUserId,
                fromName = profile.penName,
                toUid = target.userId,
                toName = target.penName,
                eventType = "MARRIAGE_PROPOSAL",
                ringName = ringName,
                venueName = venueName,
                note = note.trim()
            )
            res.onSuccess { ev ->
                lanManager?.broadcastSocialEvent(ev)
                cloudRepository?.sendSocialEvent(ev)
                val chatNote = "${profile.penName}, ${target.penName} yazarına $venueName mekanında evlilik teklif etti ♥"
                val chatRes = repository.sendChatMessage(currentUserId, profile.penName, chatNote, kind = "EVENT", triggerNpcReply = false)
                chatRes.onSuccess { msg -> lanManager?.broadcastChat(msg) }
                cloudRepository?.sendChatMessage(profile.penName, chatNote, kind = "EVENT")
                showToast("${target.penName} için evlilik teklifi gönderildi ♥", "#C86475")
            }
        }
    }

    fun relocateHomeRegion(regionId: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val region = resolveHomeRegion(regionId)
        if (profile.homeRegionId == region.id) {
            showToast("Evin zaten ${region.label} bölgesinde.", "#2F6E7E")
            return
        }
        if (profile.money < region.relocateCost) {
            showToast("${region.label} taşınma bedeli için ${region.relocateCost} ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - region.relocateCost).coerceAtLeast(0L),
                    "homeRegionId" to region.id
                )
            )
            syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
            syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
            showToast("Yeni evin artık ${region.label} (${region.countryBadge})!", "#2E8B57")
        }
    }

    fun travelToRegionInstant(
        region: HomeRegionSpec,
        targetX: Float? = null,
        targetZ: Float? = null,
        arrivalToast: String? = null
    ) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.NONE
        _activeInterior.value = null
        _nearbyInteriorStation.value = null
        _activeBakkalShop.value = null
        _selectedResident.value = null
        _selectedShopkeeper.value = null
        _foreignStopPrompt.value = null
        _activeVehicleSession.value = null
        _showExpandedMiniMap.value = false
        clearTourState()
        walkTarget = null
        pendingSubWaypoint = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        pendingForeignSpot = null
        pendingFerrySpot = null
        pendingFerryVenueSpot = null
        pendingForeignVenueSpot = null
        pendingInteriorStation = null
        _isSeated.value = false
        _isSleeping.value = false

        when (region.transportKind) {
            RegionTransportKind.HOME_MODA -> {
                _dockedFerryRoute.value = null
                _dockedForeignRoute.value = null
                vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN }?.let { train ->
                    train.x = 0f; train.z = -37.8f; train.currentSpeed = 0f; train.isPlayerControlled = false
                }
                vehicles.firstOrNull { it.kind == VehicleKind.FERRY }?.let { ferry ->
                    ferry.x = 0f; ferry.z = 30.8f; ferry.currentSpeed = 0f; ferry.isPlayerControlled = false
                }
                _playerX.value = (targetX ?: region.spawnX).coerceIn(-55f, 55f)
                _playerZ.value = (targetZ ?: region.spawnZ).coerceIn(-39f, 28f)
                _playerFacing.value = 0f
                _activeActionLabel.value = "Kadıköy · Moda"
            }

            RegionTransportKind.FERRY -> {
                val route = region.ferryRoute ?: FerryRoute.KARAKOY
                _dockedForeignRoute.value = null
                _dockedFerryRoute.value = route
                vehicles.firstOrNull { it.kind == VehicleKind.FERRY }?.let { ferry ->
                    ferry.x = route.targetX
                    ferry.z = route.targetZ
                    ferry.headingRad = (kotlin.math.PI * 0.5).toFloat()
                    ferry.currentSpeed = 0f
                    ferry.rampOpen = 1f
                    ferry.isPlayerControlled = false
                }
                val rawX = targetX ?: region.spawnX
                val rawZ = targetZ ?: region.spawnZ
                val clamped = clampAndResolveFerryWalk(route, region.spawnX, region.spawnZ, rawX, rawZ, radius = 0.28f)
                _playerX.value = clamped.first
                _playerZ.value = clamped.second
                _playerFacing.value = 0f
                _cameraYaw.value = if (route == FerryRoute.ADALAR) 0.25f else kotlin.math.PI.toFloat() * 0.92f
                _activeActionLabel.value = "${route.districtTitle} Kıyısı"
                VehicleAudioPlayer.playFerryHorn()
            }

            RegionTransportKind.EXPRESS_TRAIN -> {
                val route = region.trainRoute ?: InternationalTrainRoute.SOFIA_BUCHAREST
                _dockedFerryRoute.value = null
                _dockedForeignRoute.value = route
                vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN }?.let { train ->
                    train.x = 0f
                    train.z = -66.2f
                    train.headingRad = (kotlin.math.PI * 0.5).toFloat()
                    train.currentSpeed = 0f
                    train.isPlayerControlled = false
                }
                val rawX = targetX ?: region.spawnX
                val rawZ = targetZ ?: region.spawnZ
                val clamped = clampAndResolveForeignWalk(route, region.spawnX, region.spawnZ, rawX, rawZ, radius = 0.28f)
                _playerX.value = clamped.first
                _playerZ.value = clamped.second
                _playerFacing.value = kotlin.math.PI.toFloat()
                _cameraYaw.value = 0.25f
                _activeActionLabel.value = "${route.cityTitle} Meydanı"
                VehicleAudioPlayer.playTrainWhistle()
                if (profile != null && route.countryLabel !in profile.visitedCountryList()) {
                    val updatedVisited = (profile.visitedCountryList() + route.countryLabel).distinct().joinToString(",")
                    viewModelScope.launch {
                        repository.updateProfileFields(currentUserId, mapOf("visitedCountries" to updatedVisited))
                    }
                }
            }
        }
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
        showToast(arrivalToast ?: "${region.label} bölgesine ulaştın!", "#2F6E7E")
    }

    fun meetOnlinePlayer(target: PlayerPresence) {
        val targetRegion = target.resolvedActiveRegion()
        travelToRegionInstant(
            region = targetRegion,
            targetX = target.posX.toFloat(),
            targetZ = target.posZ.toFloat() + 1.35f,
            arrivalToast = "${target.penName} ile buluşmak için ${targetRegion.label} konumuna geldin!"
        )
    }

    fun visitOnlinePlayerHome(host: PlayerPresence) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        val homeRegion = host.resolvedHomeRegion()
        travelToRegionInstant(
            region = homeRegion,
            targetX = homeRegion.homeDoorX,
            targetZ = homeRegion.homeDoorZ,
            arrivalToast = "${host.penName} yazarının ${homeRegion.shortLabel} evine kapı çalındı!"
        )
        val interior = buildInteriorForOnlinePlayerHome(
            host = host,
            returnX = homeRegion.homeDoorX,
            returnZ = homeRegion.homeDoorZ,
            returnFacing = 0f
        )
        _activeInterior.value = interior
        _playerX.value = INTERIOR_SPAWN_X
        _playerZ.value = INTERIOR_SPAWN_Z
        _playerFacing.value = kotlin.math.PI.toFloat()
        walkTarget = null
        pendingInteriorStation = null
        interiorEntryGraceSec = 0.9f
        _cameraYaw.value = 0.0f
        if (profile != null) {
            viewModelScope.launch {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "socialNeed" to (profile.socialNeed + 12).coerceAtMost(100),
                        "inspiration" to (profile.inspiration + 10).coerceAtMost(100)
                    )
                )
            }
        }
        showToast("${host.penName} yazarının ${homeRegion.shortLabel} evine hoş geldin!", interior.accentHex)
    }

    fun interactWithOnlinePlayerChat(target: PlayerPresence) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        _worldTapTarget.value = null
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + 16).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 10).coerceAtMost(100)
                )
            )
            val msgText = "${profile.penName}, ${target.penName} ile ${currentActiveRegion().shortLabel} sokaklarında keyifle sohbet etti!"
            val chatRes = repository.sendChatMessage(currentUserId, profile.penName, msgText, kind = "EVENT", triggerNpcReply = false)
            chatRes.onSuccess { msg -> lanManager?.broadcastChat(msg) }
            cloudRepository?.sendChatMessage(profile.penName, msgText, kind = "EVENT")
        }
        showToast("${target.penName} ile edebiyat sohbeti! (+16 Sosyal, +10 Eğlence)", "#2F6E7E")
    }

    fun sendMeetupInvite(target: PlayerPresence, mode: MeetupInviteMode = MeetupInviteMode.AT_MY_LOCATION) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val inviteRegion = if (mode == MeetupInviteMode.AT_MY_HOME) {
            resolveHomeRegion(profile.homeRegionId)
        } else {
            currentActiveRegion()
        }
        val token = buildMeetupInviteVenueToken(inviteRegion.id, mode)
        val noteText = if (mode == MeetupInviteMode.AT_MY_HOME) {
            "${profile.penName} seni ${inviteRegion.label} (${inviteRegion.countryBadge}) evine çay/kahveye davet ediyor!"
        } else {
            "${profile.penName} seni ${inviteRegion.label} konumunda buluşmaya çağırıyor!"
        }
        viewModelScope.launch {
            val res = repository.createSocialEvent(
                fromUid = currentUserId,
                fromName = profile.penName,
                toUid = target.userId,
                toName = target.penName,
                eventType = "MEETUP_INVITE",
                venueName = token,
                note = noteText
            )
            res.onSuccess { ev ->
                lanManager?.broadcastSocialEvent(ev)
                cloudRepository?.sendSocialEvent(ev)
                val chatNote = "${profile.penName}, ${target.penName} yazarına ${inviteRegion.shortLabel} buluşma daveti gönderdi!"
                val chatRes = repository.sendChatMessage(currentUserId, profile.penName, chatNote, kind = "EVENT", triggerNpcReply = false)
                chatRes.onSuccess { msg -> lanManager?.broadcastChat(msg) }
                cloudRepository?.sendChatMessage(profile.penName, chatNote, kind = "EVENT")
                showToast("${target.penName} yazarına ${inviteRegion.shortLabel} buluşma daveti gitti!", "#2F6E7E")
            }
        }
    }

    fun respondToSocialEvent(ev: SocialEvent, accept: Boolean) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            val res = repository.respondToSocialEvent(ev, accept)
            res.onSuccess { updated ->
                lanManager?.broadcastSocialEvent(updated)
                cloudRepository?.respondToSocialEvent(ev.id, accept)
                if (accept && ev.eventType == "MEETUP_INVITE") {
                    val (region, mode) = parseMeetupInviteVenueToken(ev.venueName)
                    val host = onlinePlayers.value.firstOrNull { it.userId == ev.fromUid }
                    if (mode == MeetupInviteMode.AT_MY_HOME && host != null) {
                        visitOnlinePlayerHome(host)
                    } else if (mode == MeetupInviteMode.AT_MY_HOME) {
                        val fallbackHost = PlayerPresence(
                            id = ev.fromUid,
                            userId = ev.fromUid,
                            penName = ev.fromName,
                            activeRegionId = region.id,
                            homeRegionId = region.id
                        )
                        visitOnlinePlayerHome(fallbackHost)
                    } else {
                        travelToRegionInstant(
                            region = region,
                            targetX = host?.posX?.toFloat() ?: region.spawnX,
                            targetZ = (host?.posZ?.toFloat() ?: region.spawnZ) + 1.2f,
                            arrivalToast = "${ev.fromName} ile ${region.label} buluşmasına ulaştın!"
                        )
                    }
                } else if (accept && ev.eventType == "MARRIAGE_PROPOSAL" && profile.spouseName.isBlank()) {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "spouseName" to ev.fromName,
                            "spouseUid" to ev.fromUid,
                            "weddingVenue" to ev.venueName,
                            "reputation" to (profile.reputation + 15)
                        )
                    )
                    showToast("${ev.fromName} ile evlendin! ♥", "#C86475")
                } else if (accept) {
                    showToast("${ev.fromName} ile bağ kuruldu ✓", "#4F6F61")
                } else {
                    showToast("İstek reddedildi.", "#1B2A38")
                }
            }
        }
    }

    fun openPanel(panel: ActivePanel) {
        _activePanel.value = panel
        if (panel == ActivePanel.SHOWCASE) {
            broadcastOwnShowcaseBooksOverLan()
        }
    }

    fun closePanel() {
        if (_activePanel.value == ActivePanel.WRITING_DESK) standUpFromDesk()
        else _activePanel.value = ActivePanel.NONE
    }

    fun dismissOfflineSummary() {
        _offlineSummary.value = null
    }

    fun backgroundQualityBonus(bgName: String): Int =
        LiteraryBackground.entries.firstOrNull { it.name == bgName }?.qualityBonus ?: 6

    // --- Rideable Ferry & Drivable Car / Taxi Engine ---

    fun setDriveControls(throttle: Float, steer: Float) {
        driveThrottleInput = throttle.coerceIn(-1f, 1f)
        driveSteerInput = steer.coerceIn(-1f, 1f)
    }

    fun boardVehicleById(vehicleId: Int) {
        val v = vehicles.firstOrNull { it.id == vehicleId } ?: return
        when (v.kind) {
            VehicleKind.FERRY -> {
                val dockedFerry = _dockedFerryRoute.value
                if (dockedFerry != null) {
                    reboardFerryForReturn(dockedFerry)
                } else {
                    boardFerry(FerryRoute.KARAKOY)
                }
            }
            VehicleKind.EXPRESS_TRAIN -> {
                val foreign = _dockedForeignRoute.value
                if (foreign != null) {
                    reboardTrainForReturn(foreign)
                } else {
                    _activePanel.value = ActivePanel.TRAIN_TICKET
                }
            }
            VehicleKind.MINIBUS -> boardMinibus()
            else -> boardCarOrTaxi(v)
        }
    }

    fun openVehicleHub() {
        _showVehicleHub.value = true
    }

    fun closeVehicleHub() {
        _showVehicleHub.value = false
    }

    private fun hydrateVehicleStateFromInventory(items: List<InventoryItem>) {
        val owned = _ownedVehicles.value.toMutableSet()
        for (item in items) {
            when {
                item.refKey.startsWith("vehicle_own_") -> {
                    val name = item.refKey.removePrefix("vehicle_own_")
                    if (LuxuryVehicleType.entries.any { it.name == name }) {
                        owned.add(name)
                    }
                }
                item.refKey == "vehicle_fuel_state" -> {
                    _carFuelPercent.value = item.value.toInt().coerceIn(0, 100)
                }
                item.refKey == "vehicle_maint_state" -> {
                    _carMaintenancePercent.value = item.value.toInt().coerceIn(10, 100)
                }
            }
        }
        _ownedVehicles.value = owned.toList()
        if (_activeOwnCarType.value.name !in owned) {
            LuxuryVehicleType.entries.firstOrNull { it.name in owned && it in ROAD_VEHICLE_SPECS }
                ?.let { _activeOwnCarType.value = it }
        }
    }

    private fun persistVehicleStats() {
        val fuel = _carFuelPercent.value.coerceIn(0, 100).toLong()
        val maint = _carMaintenancePercent.value.coerceIn(10, 100).toLong()
        viewModelScope.launch {
            repository.setInventoryStateValue(
                userId = currentUserId,
                category = InventoryCategory.FURNITURE,
                refKey = "vehicle_fuel_state",
                title = "Araç Yakıt Durumu",
                value = fuel
            )
            repository.setInventoryStateValue(
                userId = currentUserId,
                category = InventoryCategory.FURNITURE,
                refKey = "vehicle_maint_state",
                title = "Araç Bakım Durumu",
                value = maint
            )
        }
    }

    fun boardMinibus(initialTarget: TransitStop? = null) {
        val minibus = vehicles.firstOrNull { it.kind == VehicleKind.MINIBUS } ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        val actualFare = discountedTransportFare(TransitCalculator.MINIBUS_BASE_FARE, _politicsState.value.activePolicies)
        if (profile != null && profile.money < actualFare) {
            showToast("Dolmuş biniş ücreti için $actualFare ₺ gerekli.", "#A84A35")
            return
        }
        if (profile != null) {
            viewModelScope.launch {
                repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - actualFare)))
            }
        }
        val startStop = TransitCalculator.nearestStop(_playerX.value, _playerZ.value)
        val startIdx = TransitStop.MINIBUS_LOOP.indexOf(startStop).coerceAtLeast(0)
        val nextIdx = TransitCalculator.nextLoopStopIndex(startIdx)
        val traffic = TransitCalculator.trafficForTimeMood(_timeMood.value)
        val raining = _weatherKind.value == WeatherKind.RAIN
        _showVehicleHub.value = false
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.NONE
        _activeInterior.value = null
        walkTarget = null
        pendingSubWaypoint = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        _isSeated.value = true
        _isSleeping.value = false
        minibus.isPlayerControlled = true
        minibus.x = startStop.roadX
        minibus.z = startStop.roadZ
        minibus.headingRad = if (startStop.roadZ >= 0f) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
        minibus.currentSpeed = 0f
        minibus.headlightsOn = _timeMood.value == TimeMood.NIGHT || _timeMood.value == TimeMood.GOLDEN || raining
        transitStopPauseSec = 1.4f
        rideStartX = startStop.roadX
        rideStartZ = startStop.roadZ
        val destStop = initialTarget ?: TransitStop.MINIBUS_LOOP[nextIdx]
        rideTotalDist = kotlin.math.abs(destStop.roadX - startStop.roadX).coerceAtLeast(8f)
        _playerX.value = minibus.x
        _playerZ.value = minibus.z
        _playerFacing.value = minibus.headingRad
        _cameraYaw.value = minibus.headingRad + kotlin.math.PI.toFloat()
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = minibus.id,
            kind = VehicleKind.MINIBUS,
            speedDisplay = 0,
            headlightsOn = minibus.headlightsOn,
            rideMode = VehicleRideMode.PASSENGER,
            wipersOn = raining,
            trafficDensity = traffic,
            currentStopIndex = startIdx,
            nextStopIndex = nextIdx,
            targetStop = initialTarget,
            farePaid = true,
            vehicleTitle = "Sarı Dolmuş · Kadıköy–Moda",
            statusText = "${startStop.label} kalkıyor · Sonraki: ${TransitStop.MINIBUS_LOOP[nextIdx].label}",
            showCabinWindow = true,
            taxiMeterFare = actualFare
        )
        _activeActionLabel.value = "Sarı Dolmuş Yolcusu"
        VehicleAudioPlayer.playBoardChime()
        showToast("Dolmuşa bindin ($actualFare ₺). İstediğinde \"İnecek Var!\"a bas.", "#C99A4E")
    }

    fun summonTaxiToStop(targetStop: TransitStop) {
        val taxi = vehicles.firstOrNull { it.kind == VehicleKind.TAXI } ?: return
        val traffic = TransitCalculator.trafficForTimeMood(_timeMood.value)
        val raining = _weatherKind.value == WeatherKind.RAIN
        _showVehicleHub.value = false
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.NONE
        _activeInterior.value = null
        walkTarget = null
        pendingSubWaypoint = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        _isSeated.value = true
        _isSleeping.value = false
        taxi.x = _playerX.value.coerceIn(-42f, 42f)
        taxi.z = if (_playerZ.value < -6f) -10.8f else 9.6f
        taxi.headingRad = if (targetStop.roadX >= taxi.x) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
        taxi.isPlayerControlled = true
        taxi.currentSpeed = 0f
        taxi.headlightsOn = _timeMood.value == TimeMood.NIGHT || _timeMood.value == TimeMood.GOLDEN || raining
        taxiDistanceAccum = 0f
        rideStartX = taxi.x
        rideStartZ = taxi.z
        rideTotalDist = kotlin.math.hypot(targetStop.roadX - taxi.x, targetStop.roadZ - taxi.z).coerceAtLeast(6f)
        _playerX.value = taxi.x
        _playerZ.value = taxi.z
        _playerFacing.value = taxi.headingRad
        _cameraYaw.value = taxi.headingRad + kotlin.math.PI.toFloat()
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = taxi.id,
            kind = VehicleKind.TAXI,
            speedDisplay = 0,
            headlightsOn = taxi.headlightsOn,
            rideMode = VehicleRideMode.PASSENGER,
            wipersOn = raining,
            trafficDensity = traffic,
            targetStop = targetStop,
            vehicleTitle = "İstanbul Sarı Taksi",
            statusText = "${targetStop.label} yönüne gidiliyor...",
            taxiMeterFare = TransitCalculator.TAXI_OPENING_FARE,
            showCabinWindow = true
        )
        _activeActionLabel.value = "Taksi Yolculuğu"
        VehicleAudioPlayer.playBoardChime()
        showToast("Taksi geldi! Taksimetre ${TransitCalculator.TAXI_OPENING_FARE} ₺ açıldı.", "#C99A4E")
    }

    fun summonAndDriveOwnCar(type: LuxuryVehicleType? = null) {
        val chosen = type ?: _activeOwnCarType.value
        if (chosen !in ROAD_VEHICLE_SPECS) {
            showToast("Bu araç karada sürülmek için uygun değil.", "#A84A35")
            return
        }
        if (!_ownedVehicles.value.contains(chosen.name)) {
            showToast("Önce galeriden ${chosen.label} satın almalısın.", "#A84A35")
            return
        }
        _activeOwnCarType.value = chosen
        val car = vehicles.firstOrNull { it.kind == VehicleKind.CAR } ?: return
        car.x = _playerX.value.coerceIn(-42f, 42f)
        car.z = if (_playerZ.value < -6f) -10.8f else 9.6f
        car.headingRad = (kotlin.math.PI * 0.5).toFloat()
        car.currentSpeed = 0f
        _showVehicleHub.value = false
        boardCarOrTaxi(car)
    }

    fun summonAndBoardTaxi() {
        val taxi = vehicles.firstOrNull { it.kind == VehicleKind.TAXI } ?: return
        _showVehicleHub.value = false
        // Bring taxi gently onto the closest open Sahil Caddesi roadside spot outside home lot
        taxi.x = _playerX.value.coerceIn(-42f, 42f)
        taxi.z = if (_playerZ.value < -6f) -10.8f else 9.6f
        taxi.headingRad = (kotlin.math.PI * 0.5).toFloat()
        taxi.currentSpeed = 0f
        boardCarOrTaxi(taxi)
    }

    fun boardCarOrTaxi(v: VehicleState) {
        if (v.kind != VehicleKind.CAR && v.kind != VehicleKind.TAXI) return
        val raining = _weatherKind.value == WeatherKind.RAIN
        val traffic = TransitCalculator.trafficForTimeMood(_timeMood.value)
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.NONE
        _activeInterior.value = null
        walkTarget = null
        pendingSubWaypoint = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        _isSeated.value = true
        _isSleeping.value = false
        v.isPlayerControlled = true
        v.currentSpeed = 0f
        v.headlightsOn = _timeMood.value == TimeMood.NIGHT || _timeMood.value == TimeMood.GOLDEN || raining
        taxiDistanceAccum = 0f
        carDistanceSinceSave = 0f
        _playerX.value = v.x
        _playerZ.value = v.z
        _playerFacing.value = v.headingRad
        _cameraYaw.value = v.headingRad + kotlin.math.PI.toFloat()
        val ownLabel = _activeOwnCarType.value.label
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = v.id,
            kind = v.kind,
            speedDisplay = 0,
            headlightsOn = v.headlightsOn,
            laneAssist = true,
            rideMode = VehicleRideMode.DRIVE,
            wipersOn = raining,
            fuelPercent = _carFuelPercent.value,
            maintenancePercent = _carMaintenancePercent.value,
            trafficDensity = traffic,
            vehicleTitle = if (v.kind == VehicleKind.TAXI) "İstanbul Sarı Taksi" else ownLabel,
            taxiMeterFare = if (v.kind == VehicleKind.TAXI) TransitCalculator.TAXI_OPENING_FARE else 0L,
            statusText = when {
                v.kind == VehicleKind.CAR && _carFuelPercent.value <= 0 -> "Depo boş! Yakıt doldur."
                v.kind == VehicleKind.TAXI -> "Taksi sürüşe hazır"
                else -> "$ownLabel sürüşe hazır"
            }
        )
        _activeActionLabel.value = if (v.kind == VehicleKind.TAXI) "Sarı Taksi Sürüyor" else "$ownLabel Sürüyor"
        VehicleAudioPlayer.playBoardChime()
        showToast(
            if (v.kind == VehicleKind.TAXI) "Taksiye bindin! Gaz/fren ve direksiyonla sür ya da hedef seç."
            else "$ownLabel direksiyonundasın! Yakıt: %${_carFuelPercent.value}",
            "#C99A4E"
        )
    }

    fun requestMinibusStop() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.MINIBUS) return
        val nextStop = TransitStop.MINIBUS_LOOP.getOrNull(session.nextStopIndex) ?: TransitStop.MODA_EV
        _activeVehicleSession.value = session.copy(
            stopRequested = true,
            targetStop = nextStop,
            statusText = "İnecek var! ${nextStop.label} durağında duracak."
        )
        VehicleAudioPlayer.playBoardChime()
        showToast("Şoföre iletildi: \"İnecek var!\" (${nextStop.label})", "#C99A4E")
    }

    fun passMinibusFare() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.MINIBUS) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        if (session.farePaid) {
            showToast("Ücret zaten uzatıldı, teşekkürler!", "#4F6F61")
            return
        }
        val actualFare = discountedTransportFare(TransitCalculator.MINIBUS_BASE_FARE, _politicsState.value.activePolicies)
        if (profile != null && profile.money >= actualFare) {
            viewModelScope.launch {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf("money" to (profile.money - actualFare), "socialNeed" to (profile.socialNeed + 6).coerceAtMost(100))
                )
            }
        }
        _activeVehicleSession.value = session.copy(farePaid = true, statusText = "Şoför: 'Para üstü geldi, sağ olasın!'")
        showToast("Arka koltuktan ücret uzatıldı! +6 Sosyal", "#4F6F61")
    }

    fun chatDuringRide() {
        val session = _activeVehicleSession.value ?: return
        if (session.chattedOnRide) {
            showToast("Bu yolculukta zaten sohbet ettin.", "#2F6E7E")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val bonus = if (session.kind == VehicleKind.MINIBUS) 16 else 14
        val line = if (session.kind == VehicleKind.MINIBUS) {
            "Yolcuyla Moda sahilinin eski yazlıklarını konuştun! +$bonus Sosyal"
        } else {
            "Taksici abi trafikteki hikâyelerini anlattı! +$bonus Sosyal"
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("socialNeed" to (profile.socialNeed + bonus).coerceAtMost(100), "funNeed" to (profile.funNeed + 8).coerceAtMost(100))
            )
        }
        _activeVehicleSession.value = session.copy(chattedOnRide = true)
        showToast(line, "#4F6F61")
    }

    fun enjoyRideWindowView() {
        val session = _activeVehicleSession.value ?: return
        if (session.inspiredOnRide) {
            showToast("Bu yolculukta manzaradan ilhamını aldın.", "#2F6E7E")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val bonus = if (_weatherKind.value == WeatherKind.RAIN || _timeMood.value == TimeMood.NIGHT) 22 else 16
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("inspiration" to (profile.inspiration + bonus).coerceAtMost(100), "funNeed" to (profile.funNeed + 6).coerceAtMost(100))
            )
        }
        _activeVehicleSession.value = session.copy(inspiredOnRide = true)
        val desc = when {
            _weatherKind.value == WeatherKind.RAIN -> "Yağmurlu camlardan İstanbul ışıklarına baktın! +$bonus İlham"
            _timeMood.value == TimeMood.NIGHT -> "Gece sokak lambaları ve farlar harika görünüyor! +$bonus İlham"
            else -> "Sahil şeridi ve vitrinlerden ilham aldın! +$bonus İlham"
        }
        showToast(desc, "#2F6E7E")
    }

    fun takeRideNote() {
        val session = _activeVehicleSession.value ?: return
        if (session.wroteNoteOnRide) {
            showToast("Bu yolculuk için notunu zaten aldın.", "#C99A4E")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "inspiration" to (profile.inspiration + 12).coerceAtMost(100),
                    "reputation" to (profile.reputation + 1)
                )
            )
        }
        _activeVehicleSession.value = session.copy(wroteNoteOnRide = true)
        showToast("Yolculuk gözlemini defterine not düştün! +12 İlham, +1 İtibar", "#C99A4E")
    }

    fun toggleWipers() {
        val session = _activeVehicleSession.value ?: return
        val next = !session.wipersOn
        _activeVehicleSession.value = session.copy(wipersOn = next)
        showToast(if (next) "Silecekler çalıştırıldı" else "Silecekler kapatıldı", "#2F6E7E")
    }

    fun toggleCabinWindow() {
        val session = _activeVehicleSession.value ?: return
        val next = !session.showCabinWindow
        _activeVehicleSession.value = session.copy(showCabinWindow = next)
    }

    fun skipToDestination() {
        val session = _activeVehicleSession.value ?: return
        val v = vehicles.firstOrNull { it.id == session.vehicleId } ?: return
        val dest = session.targetStop ?: TransitStop.MINIBUS_LOOP.getOrNull(session.nextStopIndex) ?: TransitStop.MODA_EV
        val remainDist = kotlin.math.hypot(dest.roadX - v.x, dest.roadZ - v.z)
        if (v.kind == VehicleKind.TAXI && session.rideMode == VehicleRideMode.PASSENGER) {
            taxiDistanceAccum += remainDist
            val finalFare = TransitCalculator.computeTaxiFare(taxiDistanceAccum, session.trafficDensity)
            _activeVehicleSession.value = session.copy(taxiMeterFare = finalFare, routeProgress = 1f, routeEtaSec = 0)
        }
        v.x = dest.roadX
        v.z = dest.roadZ
        v.currentSpeed = 0f
        _playerX.value = dest.roadX
        _playerZ.value = dest.exitZ
        exitVehicle()
        showToast("${dest.label} durağına hızlıca ulaşıldı!", "#4F6F61")
    }

    fun refuelCar() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = TransitCalculator.refuelCost(_carFuelPercent.value)
        if (cost <= 0L) {
            showToast("Yakıt deposu zaten %100 dolu!", "#4F6F61")
            return
        }
        if (profile.money < cost) {
            showToast("Yakıt doldurmak için $cost ₺ gerekiyor.", "#A84A35")
            return
        }
        _carFuelPercent.value = 100
        persistVehicleStats()
        _activeVehicleSession.value?.let { s ->
            if (s.kind == VehicleKind.CAR) {
                _activeVehicleSession.value = s.copy(fuelPercent = 100, statusText = "Depo tamamen dolduruldu")
            }
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - cost)))
        }
        showToast("Yakıt deposu dolduruldu (-$cost ₺) · %100", "#4F6F61")
    }

    fun maintainCar() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = TransitCalculator.maintenanceCost(_carMaintenancePercent.value)
        if (cost <= 0L) {
            showToast("Araç bakımı zaten kusursuz durumda (%100)!", "#4F6F61")
            return
        }
        if (profile.money < cost) {
            showToast("Oto servis bakımı için $cost ₺ gerekiyor.", "#A84A35")
            return
        }
        _carMaintenancePercent.value = 100
        persistVehicleStats()
        _activeVehicleSession.value?.let { s ->
            if (s.kind == VehicleKind.CAR) {
                _activeVehicleSession.value = s.copy(maintenancePercent = 100, statusText = "Bakım tamamlandı")
            }
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - cost)))
        }
        showToast("Oto bakım tamamlandı (-$cost ₺) · %100", "#2F6E7E")
    }

    fun toggleHeadlights() {
        val session = _activeVehicleSession.value ?: return
        val v = vehicles.firstOrNull { it.id == session.vehicleId } ?: return
        val next = !session.headlightsOn
        v.headlightsOn = next
        _activeVehicleSession.value = session.copy(headlightsOn = next)
        showToast(if (next) "Farlar açıldı" else "Farlar kapatıldı", "#C99A4E")
    }

    fun toggleLaneAssist() {
        val session = _activeVehicleSession.value ?: return
        val next = !session.laneAssist
        _activeVehicleSession.value = session.copy(laneAssist = next)
        showToast(if (next) "Şerit takip yardımı açık" else "Serbest direksiyon modu", "#2F6E7E")
    }

    fun honkOrWhistle() {
        val session = _activeVehicleSession.value ?: return
        when (session.kind) {
            VehicleKind.FERRY -> {
                VehicleAudioPlayer.playFerryHorn()
                showToast("Vapur düdüğü Marmara'da yankılandı!", "#2F6E7E")
            }
            VehicleKind.EXPRESS_TRAIN -> {
                VehicleAudioPlayer.playTrainWhistle()
                showToast("Ekspres tren düdüğü raylarda çınladı!", "#C99A4E")
            }
            else -> {
                VehicleAudioPlayer.playCarHorn()
                showToast("Düt düt!", "#C99A4E")
            }
        }
    }

    fun autoDriveToVenue(venue: DistrictVenue) {
        val session = _activeVehicleSession.value ?: return
        if (session.kind == VehicleKind.FERRY) return
        _activeVehicleSession.value = session.copy(
            autoDriveTarget = venue,
            statusText = "${venue.title} hedefine gidiliyor..."
        )
        showToast("${venue.title} önüne otomatik sürüş başladı.", "#2F6E7E")
    }

    fun boardFerry(route: FerryRoute = FerryRoute.KARAKOY) {
        val ferry = vehicles.firstOrNull { it.kind == VehicleKind.FERRY } ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        val actualFare = discountedTransportFare(route.fare, _politicsState.value.activePolicies)
        if (profile != null && profile.money < actualFare) {
            showToast("${route.label} vapur bileti için $actualFare ₺ gerekli.", "#A84A35")
            return
        }
        if (profile != null) {
            viewModelScope.launch {
                repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - actualFare)))
            }
        }
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.NONE
        _activeInterior.value = null
        _nearbyInteriorStation.value = null
        _dockedFerryRoute.value = null
        clearTourState()
        walkTarget = null
        pendingSubWaypoint = null
        pendingVenueInteract = null
        _isSeated.value = false
        _isSleeping.value = false
        ferry.isPlayerControlled = true
        ferry.x = 0.0f
        ferry.z = 30.8f
        ferry.headingRad = (kotlin.math.PI * 0.5).toFloat()
        ferry.currentSpeed = 0f
        ferry.rampOpen = 1f
        ferryPhaseElapsed = 0f
        ferrySeagullCooldown = 2.4f
        updateFerryPlayerSeat(ferry, FerrySeatArea.OPEN_DECK)
        _cameraYaw.value = 0.65f
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = ferry.id,
            kind = VehicleKind.FERRY,
            speedDisplay = 0,
            ferryPhase = FerryPhase.BOARDING,
            ferryRoute = route,
            ferryProgress = 0f,
            ferrySeatArea = FerrySeatArea.OPEN_DECK,
            teaSimitEnjoyed = false,
            statusText = "Biniş rampası açık · ${route.destinationPier}"
        )
        _activeActionLabel.value = "${route.label} Vapuru"
        VehicleAudioPlayer.playFerryHorn()
        showToast("${route.label} vapuruna bindin! Bilet: ${route.fare} ₺", "#2F6E7E")
    }

    private fun updateFerryPlayerSeat(v: VehicleState, area: FerrySeatArea) {
        val rad = v.headingRad
        val fwdX = kotlin.math.sin(rad)
        val fwdZ = kotlin.math.cos(rad)
        val rightX = kotlin.math.cos(rad)
        val rightZ = -kotlin.math.sin(rad)
        val localRight = if (area == FerrySeatArea.OPEN_DECK) 0.84f else 0.88f
        val localFwd = if (area == FerrySeatArea.OPEN_DECK) 2.85f else 0.45f
        val facingOffset = if (area == FerrySeatArea.OPEN_DECK) -1.35f else -(kotlin.math.PI.toFloat() * 0.5f)
        _playerX.value = v.x + fwdX * localFwd + rightX * localRight
        _playerZ.value = v.z + fwdZ * localFwd + rightZ * localRight
        _playerFacing.value = rad + facingOffset
        _isSeated.value = true
    }

    fun selectFerrySeatArea(area: FerrySeatArea) {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.FERRY || session.ferrySeatArea == area) return
        val ferry = vehicles.firstOrNull { it.id == session.vehicleId } ?: return
        updateFerryPlayerSeat(ferry, area)
        _activeVehicleSession.value = session.copy(ferrySeatArea = area)
        showToast(
            if (area == FerrySeatArea.SALOON) "İç salonda pencere kenarına oturdun"
            else "Açık güvertede deniz manzarasına geçtin",
            "#2F6E7E"
        )
    }

    fun selectFerryRoute(route: FerryRoute) {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.FERRY) return
        if (session.ferryPhase != FerryPhase.BOARDING && session.ferryPhase != FerryPhase.DOCKED_REMOTE) return
        ferryPhaseElapsed = 0f
        _dockedFerryRoute.value = null
        val nextPhase = if (session.ferryPhase == FerryPhase.DOCKED_REMOTE) FerryPhase.RETURN_SAILING else FerryPhase.DEPARTING
        _activeVehicleSession.value = session.copy(
            ferryRoute = route,
            ferryPhase = nextPhase,
            statusText = if (nextPhase == FerryPhase.RETURN_SAILING) "Moda İskelesi'ne dönüş başladı" else "${route.destinationPier} için hareket ediliyor"
        )
        VehicleAudioPlayer.playFerryHorn()
    }

    fun startFerryVoyageNow() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.FERRY) return
        val nextPhase = when (session.ferryPhase) {
            FerryPhase.BOARDING -> FerryPhase.DEPARTING
            FerryPhase.DOCKED_REMOTE -> FerryPhase.RETURN_SAILING
            else -> return
        }
        ferryPhaseElapsed = 0f
        _dockedFerryRoute.value = null
        _activeVehicleSession.value = session.copy(
            ferryPhase = nextPhase,
            statusText = if (nextPhase == FerryPhase.RETURN_SAILING) "Kadıköy–Moda'ya dönüş başladı" else "İskeleden ayrılıyor..."
        )
        VehicleAudioPlayer.playFerryHorn()
    }

    fun enjoyFerryTeaAndSimit() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.FERRY || session.teaSimitEnjoyed) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = if (profile.money >= 25L) 25L else 0L
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - cost),
                    "inspiration" to (profile.inspiration + 24).coerceAtMost(100),
                    "hunger" to (profile.hunger + 18).coerceAtMost(100),
                    "energy" to (profile.energy + 14).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 18).coerceAtMost(100)
                )
            )
        }
        _activeVehicleSession.value = session.copy(teaSimitEnjoyed = true)
        VehicleAudioPlayer.playSeagullCry()
        showToast("Güvertede çay & simit! +24 İlham, +18 Açlık", "#C99A4E")
    }

    fun disembarkOntoFerryDistrict() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.FERRY) return
        val route = session.ferryRoute ?: FerryRoute.KARAKOY
        val ferry = vehicles.firstOrNull { it.id == session.vehicleId }
        if (ferry != null) {
            ferry.x = route.targetX
            ferry.z = route.targetZ
            ferry.headingRad = (kotlin.math.PI * 0.5).toFloat()
            ferry.currentSpeed = 0f
            ferry.rampOpen = 1f
            ferry.isPlayerControlled = false
        }
        val (spawnX, spawnZ) = when (route) {
            FerryRoute.KARAKOY -> -14.0f to 60.2f
            FerryRoute.BESIKTAS -> 18.0f to 60.2f
            FerryRoute.USKUDAR -> 4.0f to 60.2f
            FerryRoute.EMINONU -> -32.0f to 60.2f
            FerryRoute.ADALAR -> 38.0f to 45.2f
        }
        clearTourState()
        walkTarget = null
        pendingSubWaypoint = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        pendingForeignSpot = null
        pendingFerrySpot = null
        pendingFerryVenueSpot = null
        pendingForeignVenueSpot = null
        _worldTapTarget.value = null
        _dockedFerryRoute.value = route
        _activeFerryVenueSpot.value = null
        _activeBakkalShop.value = null
        _selectedResident.value = null
        _selectedShopkeeper.value = null
        _showExpandedMiniMap.value = false
        _activeVehicleSession.value = null
        _isSeated.value = false
        _playerX.value = spawnX
        _playerZ.value = spawnZ
        _playerFacing.value = 0f
        _cameraYaw.value = if (route == FerryRoute.ADALAR) 0.25f else kotlin.math.PI.toFloat() * 0.92f
        _activeActionLabel.value = "${route.districtTitle} Kıyısı"
        VehicleAudioPlayer.playBoardChime()
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
        if (CityPolicyId.POLICY_SISTER_CITIES in _politicsState.value.activePolicies) {
            (profileState.value as? ProfileUiState.Ready)?.profile?.let { prof ->
                viewModelScope.launch {
                    repository.updateProfileFields(currentUserId, mapOf("money" to (prof.money + 50L), "reputation" to (prof.reputation + 4)))
                }
            }
            showToast("${route.destinationPier} rıhtımına indin! Kardeş Şehir Harcırahı: +50 ₺", "#2F6E7E")
        } else {
            showToast("${route.destinationPier} rıhtımına indin! Meydanı yürüyerek gezebilirsin.", "#2F6E7E")
        }
    }

    fun reboardFerryForReturn(route: FerryRoute) {
        val ferry = vehicles.firstOrNull { it.kind == VehicleKind.FERRY } ?: return
        _worldTapTarget.value = null
        _activeFerryVenueSpot.value = null
        _activeBakkalShop.value = null
        _selectedResident.value = null
        _selectedShopkeeper.value = null
        _nearbyFerrySpot.value = null
        _showExpandedMiniMap.value = false
        _activePanel.value = ActivePanel.NONE
        clearTourState()
        _dockedFerryRoute.value = null
        walkTarget = null
        ferry.isPlayerControlled = true
        ferry.x = route.targetX
        ferry.z = route.targetZ
        ferry.headingRad = (kotlin.math.PI * 0.5).toFloat()
        ferry.currentSpeed = 0f
        ferry.rampOpen = 1f
        ferryPhaseElapsed = 0f
        updateFerryPlayerSeat(ferry, FerrySeatArea.OPEN_DECK)
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = ferry.id,
            kind = VehicleKind.FERRY,
            speedDisplay = 0,
            ferryPhase = FerryPhase.DOCKED_REMOTE,
            ferryRoute = route,
            ferryProgress = 1f,
            ferrySeatArea = FerrySeatArea.OPEN_DECK,
            teaSimitEnjoyed = true,
            statusText = "${route.destinationPier} · Moda'ya dönüşe hazır"
        )
        _activeActionLabel.value = "${route.label} Vapuru"
        VehicleAudioPlayer.playFerryHorn()
    }

    private fun tourWaypointsForFerry(route: FerryRoute): List<TourWaypoint> = when (route) {
        FerryRoute.USKUDAR -> listOf(
            TourWaypoint(4.0f, 60.6f, "Salacak sahil yolunda yürünüyor...", 1.4f, 5.6f, 53.5f),
            TourWaypoint(5.6f, 57.6f, "Kız Kulesi ahşap iskelesine adım atılıyor...", 1.6f, 6.0f, 46.5f),
            TourWaypoint(5.6f, 49.6f, "Kız Kulesi feneri ve Boğaz izleniyor...", 2.8f, 6.0f, 46.5f)
        )
        FerryRoute.EMINONU -> listOf(
            TourWaypoint(-36.4f, 61.8f, "Mısır Çarşısı revakları geziliyor...", 1.9f, -38.2f, 65.5f),
            TourWaypoint(-32.0f, 64.2f, "Tarihi Sirkeci Garı cephesi inceleniyor...", 2.1f, -32.0f, 68.5f),
            TourWaypoint(-29.2f, 66.8f, "Kubbe ve minarelerin gölgesinde notlar alınıyor...", 2.4f, -32.0f, 72.5f)
        )
        FerryRoute.ADALAR -> listOf(
            TourWaypoint(38.0f, 44.8f, "Büyükada Saat Kulesi meydanından yürünüyor...", 1.6f, 38.0f, 46.2f),
            TourWaypoint(38.0f, 48.2f, "Tarihi beyaz ahşap köşklerin verandası geziliyor...", 2.3f, 38.0f, 51.2f),
            TourWaypoint(41.6f, 51.6f, "Çam korusunda Sait Faik havası solunuyor...", 2.5f, 40.0f, 54.0f)
        )
        FerryRoute.BESIKTAS -> listOf(
            TourWaypoint(18.0f, 61.2f, "Beşiktaş rıhtımından meydana çıkılıyor...", 1.5f, 18.0f, 68.8f),
            TourWaypoint(18.0f, 65.4f, "Dolmabahçe Saat Kulesi seyrediliyor...", 2.6f, 18.0f, 68.8f),
            TourWaypoint(14.2f, 62.6f, "Çınaraltı sahilinde Boğaz akıntısı izleniyor...", 2.0f, 12.8f, 66.2f)
        )
        FerryRoute.KARAKOY -> listOf(
            TourWaypoint(-20.2f, 62.7f, "Karaköy Art Café önünden geçiliyor...", 1.5f, -20.2f, 66.0f),
            TourWaypoint(-14.0f, 69.2f, "Kamondo Merdivenleri'nden üst sokağa çıkılıyor...", 1.9f, -14.0f, 72.0f),
            TourWaypoint(-19.4f, 74.2f, "Karaköy Modern Galeri sergisi izleniyor...", 2.0f, -19.4f, 77.5f),
            TourWaypoint(-14.0f, 77.3f, "Galata Kulesi Terası manzarası seyrediliyor...", 2.4f, -14.0f, 80.6f),
            TourWaypoint(-8.6f, 74.2f, "Kamondo Sahaf raflarına göz atılıyor...", 1.9f, -8.6f, 77.5f)
        )
    }

    private fun ferryCafeSpotFor(route: FerryRoute): TourWaypoint = when (route) {
        FerryRoute.USKUDAR -> TourWaypoint(-1.2f, 62.2f, "Salacak Çay Bahçesi'nde yazılıp çay içiliyor...", 2.5f, -1.2f, 65.5f)
        FerryRoute.EMINONU -> TourWaypoint(-38.2f, 62.0f, "Mısır Çarşısı Kafesi'nde yazı yazılıyor...", 2.5f, -38.2f, 65.5f)
        FerryRoute.ADALAR -> TourWaypoint(32.8f, 46.2f, "Ada Sahil Kafesi'nde dingin yazım...", 2.5f, 32.8f, 49.0f)
        FerryRoute.BESIKTAS -> TourWaypoint(12.8f, 62.4f, "Çınaraltı Kafesi'nde satırlar dökülüyor...", 2.5f, 12.8f, 66.2f)
        FerryRoute.KARAKOY -> TourWaypoint(-20.2f, 62.7f, "Karaköy Art Café'de eskiz & yazı...", 2.5f, -20.2f, 66.0f)
    }

    private fun ferryPublisherSpotFor(route: FerryRoute): Pair<Float, Float> = when (route) {
        FerryRoute.USKUDAR -> 9.6f to 62.4f
        FerryRoute.EMINONU -> -25.8f to 62.2f
        FerryRoute.ADALAR -> 43.2f to 46.4f
        FerryRoute.BESIKTAS -> 23.4f to 62.4f
        FerryRoute.KARAKOY -> -7.8f to 62.6f
    }

    private fun ferryWalkBounds(
        route: FerryRoute,
        curX: Float,
        curZ: Float,
        nextX: Float,
        nextZ: Float
    ): Pair<Float, Float> = clampAndResolveFerryWalk(route, curX, curZ, nextX, nextZ, radius = 0.28f)

    fun toggleExpandedMiniMap() {
        _showExpandedMiniMap.value = !_showExpandedMiniMap.value
    }

    fun closeExpandedMiniMap() {
        _showExpandedMiniMap.value = false
    }

    fun walkToFerrySpot(spot: FerryDistrictSpot) {
        if (_dockedFerryRoute.value != spot.route) {
            boardFerry(spot.route)
            _showExpandedMiniMap.value = false
            return
        }
        clearTourState()
        _showExpandedMiniMap.value = false
        _worldTapTarget.value = null
        _activeFerryVenueSpot.value = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        pendingForeignSpot = null
        pendingFerrySpot = null
        pendingFerryVenueSpot = spot
        val dist = hypot(spot.doorX - _playerX.value, spot.doorZ - _playerZ.value)
        if (dist <= 1.8f) {
            pendingFerryVenueSpot = null
            openFerrySpotInteraction(spot)
        } else {
            // Route via wide central Kamondo avenue when walking between lower quay and upper Karaköy boulevard
            if (spot.route == FerryRoute.KARAKOY &&
                ((_playerZ.value < 69.0f && spot.doorZ > 72.0f) || (_playerZ.value > 72.0f && spot.doorZ < 69.0f))
            ) {
                pendingSubWaypoint = spot.doorX to spot.doorZ
                setPlayerWalkDestination(-14.0f, 71.2f)
            } else {
                pendingSubWaypoint = null
                setPlayerWalkDestination(spot.doorX, spot.doorZ)
            }
            _activeActionLabel.value = "${spot.title} mekanına yürünüyor"
        }
    }

    fun openFerrySpotInteraction(spot: FerryDistrictSpot) {
        if (spot.id !in _discoveredFerrySpots.value) {
            _discoveredFerrySpots.value = _discoveredFerrySpots.value + spot.id
            val profile = (profileState.value as? ProfileUiState.Ready)?.profile
            if (profile != null) {
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "inspiration" to (profile.inspiration + spot.discoveryInspiration).coerceAtMost(100),
                            "reputation" to (profile.reputation + spot.discoveryReputation)
                        )
                    )
                }
                showToast("Yeni mekan keşfedildi: ${spot.title}! (+${spot.discoveryInspiration} İlham, +${spot.discoveryReputation} İtibar)", "#C99A4E")
            }
        }
        _activeFerryVenueSpot.value = spot
    }

    fun closeFerrySpotSheet() {
        _activeFerryVenueSpot.value = null
    }

    private fun bumpShopkeeperLoyalty(keeper: ShopkeeperSpec, delta: Int = 1) {
        val oldPts = _shopkeeperLoyalty.value[keeper.id] ?: 0
        val newPts = oldPts + delta
        val oldTier = shopkeeperLoyaltyTier(oldPts)
        val newTier = shopkeeperLoyaltyTier(newPts)
        _shopkeeperLoyalty.value = _shopkeeperLoyalty.value + (keeper.id to newPts)
        if (newTier != oldTier) {
            showToast("${keeper.name} ile '${newTier.label}' oldun! (%${newTier.discountPct} indirim)", "#C99A4E")
        }
    }

    fun openModaBakkal() {
        _selectedResident.value = null
        _selectedShopkeeper.value = null
        _activeBakkalShop.value = ActiveBakkalShop(
            shopId = "moda_bakkal",
            title = DistrictVenue.BAKKAL.title,
            subtitle = DistrictVenue.BAKKAL.subtitle,
            districtLabel = DistrictVenue.BAKKAL.districtLabel,
            products = modaBakkalProducts(),
            shopkeeper = modaShopkeeper()
        )
    }

    fun openFerryBakkal(spot: FerryDistrictSpot) {
        _selectedResident.value = null
        _selectedShopkeeper.value = null
        _activeBakkalShop.value = ActiveBakkalShop(
            shopId = spot.id,
            title = spot.title,
            subtitle = spot.subtitle,
            districtLabel = spot.route.districtTitle,
            products = groceryProductsForFerrySpot(spot),
            shopkeeper = shopkeeperForShopId(spot.id)
        )
    }

    fun closeBakkalShop() {
        _activeBakkalShop.value = null
    }

    fun closeShopkeeperCard() {
        _selectedShopkeeper.value = null
    }

    fun openShopFromShopkeeper(keeper: ShopkeeperSpec) {
        _selectedShopkeeper.value = null
        val fRoute = keeper.foreignRoute
        val route = keeper.ferryRoute
        when {
            fRoute != null -> {
                val spot = foreignSpotsForRoute(fRoute).firstOrNull { it.id == keeper.shopId }
                _activeBakkalShop.value = ActiveBakkalShop(
                    shopId = keeper.shopId,
                    title = spot?.title ?: keeper.shopTitle,
                    subtitle = spot?.subtitle ?: "${fRoute.cityTitle} · ${fRoute.countryLabel}",
                    districtLabel = keeper.districtLabel,
                    products = productsForForeignShopkeeper(keeper),
                    shopkeeper = keeper
                )
            }
            route != null -> {
                val spot = ferrySpotsForRoute(route).firstOrNull { it.id == keeper.shopId }
                if (spot != null) {
                    openFerryBakkal(spot)
                }
            }
            else -> openModaBakkal()
        }
    }

    fun chatWithShopkeeper(keeper: ShopkeeperSpec) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        _selectedShopkeeper.value = null
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + 16).coerceAtMost(100),
                    "inspiration" to (profile.inspiration + 14).coerceAtMost(100)
                )
            )
        }
        bumpShopkeeperLoyalty(keeper, 1)
        showToast("${keeper.name}: “${keeper.gossipTip}” (+14 İlham)", "#2E8B57")
    }

    fun claimShopkeeperTreat(keeper: ShopkeeperSpec) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val pts = _shopkeeperLoyalty.value[keeper.id] ?: 0
        if (pts < 2 || keeper.id in _claimedShopkeeperTreats.value) return
        _claimedShopkeeperTreats.value = _claimedShopkeeperTreats.value + keeper.id
        _selectedShopkeeper.value = null
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "hunger" to (profile.hunger + keeper.specialTreatHunger).coerceAtMost(100),
                    "energy" to (profile.energy + keeper.specialTreatEnergy).coerceAtMost(100),
                    "inspiration" to (profile.inspiration + keeper.specialTreatInspiration).coerceAtMost(100)
                )
            )
            grantNeedsShields(
                satietyTicks = if (keeper.specialTreatHunger >= 10) 3 else 0,
                energyTicks = if (keeper.specialTreatEnergy >= 10) 3 else 0
            )
        }
        showToast("${keeper.name} ikram etti: ${keeper.specialTreatName}! (Ücretsiz)", "#C99A4E")
    }

    fun buyShopProduct(product: ShopProduct, consumeNow: Boolean) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val shop = _activeBakkalShop.value ?: return
        val keeper = shop.shopkeeper
        val discountPct = keeper?.let { shopkeeperLoyaltyTier(_shopkeeperLoyalty.value[it.id] ?: 0).discountPct } ?: 0
        val policyPrice = discountedPolicyGroceryPrice(product.price, _politicsState.value.activePolicies)
        val finalPrice = effectiveUnitShopPrice(policyPrice, discountPct, _simMinuteOfDay.value, product.icon)
        val maxStock = dailyStockLimitForProduct(product, shop.shopId)
        val alreadyBought = _shopPurchasedToday.value[shop.shopId]?.get(product.id) ?: 0
        if (alreadyBought >= maxStock) {
            showToast("${product.title} bugünkü stoğu tükendi!", "#A84A35")
            return
        }
        if (profile.money < finalPrice) {
            showToast("Yeterli bakiye yok ($finalPrice ₺ gerekli).", "#A84A35")
            return
        }
        val shopMap = _shopPurchasedToday.value[shop.shopId]?.toMutableMap() ?: mutableMapOf()
        shopMap[product.id] = alreadyBought + 1
        _shopPurchasedToday.value = _shopPurchasedToday.value + (shop.shopId to shopMap)

        viewModelScope.launch {
            if (consumeNow) {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "money" to (profile.money - finalPrice).coerceAtLeast(0L),
                        "hunger" to (profile.hunger + product.hungerGain).coerceAtMost(100),
                        "energy" to (profile.energy + product.energyGain).coerceAtMost(100),
                        "funNeed" to (profile.funNeed + product.funGain).coerceAtMost(100),
                        "inspiration" to (profile.inspiration + product.inspirationGain).coerceAtMost(100)
                    )
                )
                val sTicks = if (product.hungerGain >= 14) (product.hungerGain / 8).coerceIn(2, 6) else 0
                val eTicks = if (product.energyGain >= 14 || product.icon == ShopProductIcon.TEA) (product.energyGain / 7).coerceIn(2, 5) else 0
                grantNeedsShields(satietyTicks = sTicks, energyTicks = eTicks)
                val effects = buildList {
                    if (product.hungerGain > 0) add("+${product.hungerGain} Açlık")
                    if (product.energyGain > 0) add("+${product.energyGain} Enerji")
                    if (product.inspirationGain > 0) add("+${product.inspirationGain} İlham")
                    if (product.funGain > 0) add("+${product.funGain} Eğlence")
                    if (sTicks > 0 || eTicks > 0) add("Koruma")
                }.joinToString(", ")
                val discNote = if (discountPct > 0) " · %$discountPct müdavim indirimi" else ""
                showToast("${product.title} alındı ($finalPrice ₺$discNote)! ($effects)", "#2E8B57")
            } else {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf("money" to (profile.money - finalPrice).coerceAtLeast(0L))
                )
                repository.addInventoryItem(
                    userId = currentUserId,
                    category = product.category,
                    refKey = "${product.id}_${System.currentTimeMillis()}",
                    title = product.title,
                    value = finalPrice
                )
                _playerCarryingBag.value = true
                _playerBagColorHex.value = keeper?.apronColorHex ?: "#2E8B57"
                showToast("${product.title} poşete eklendi! ($finalPrice ₺)", "#2E8B57")
            }
        }
        keeper?.let { bumpShopkeeperLoyalty(it, 1) }
    }

    fun addToCart(product: ShopProduct) {
        val shop = _activeBakkalShop.value ?: return
        val maxStock = dailyStockLimitForProduct(product, shop.shopId)
        val boughtToday = _shopPurchasedToday.value[shop.shopId]?.get(product.id) ?: 0
        val currentQty = _cartQuantities.value[product.id] ?: 0
        if (boughtToday + currentQty >= maxStock) {
            showToast("Bu ürünün tezgâhtaki stoğu bu kadar (${maxStock} adet).", "#D4882A")
            return
        }
        _cartQuantities.value = _cartQuantities.value + (product.id to (currentQty + 1))
    }

    fun removeFromCart(product: ShopProduct) {
        val currentQty = _cartQuantities.value[product.id] ?: 0
        if (currentQty <= 1) {
            _cartQuantities.value = _cartQuantities.value - product.id
        } else {
            _cartQuantities.value = _cartQuantities.value + (product.id to (currentQty - 1))
        }
    }

    fun clearShoppingReceipt() {
        _lastShoppingReceipt.value = null
    }

    fun checkoutCart(paymentMethod: CheckoutPaymentMethod) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val shop = _activeBakkalShop.value ?: return
        val keeper = shop.shopkeeper
        val pts = keeper?.let { _shopkeeperLoyalty.value[it.id] ?: 0 } ?: 0
        val discountPct = keeper?.let { shopkeeperLoyaltyTier(pts).discountPct } ?: 0

        val cartItems = shop.products.mapNotNull { prod ->
            val q = _cartQuantities.value[prod.id] ?: 0
            if (q > 0) {
                val adjProd = prod.copy(price = discountedPolicyGroceryPrice(prod.price, _politicsState.value.activePolicies))
                CartLineItem(adjProd, q)
            } else null
        }
        if (cartItems.isEmpty()) return

        val summary = computeCartPricing(cartItems, discountPct, _simMinuteOfDay.value)
        if (paymentMethod == CheckoutPaymentMethod.VERESIYE) {
            if (keeper == null || pts < 3 || summary.totalToPay > 180L) {
                showToast("Veresiye defteri yalnızca müdavim esnaf & 180 ₺ altı sepetlerde açılır.", "#D4882A")
                return
            }
        } else if (profile.money < summary.totalToPay) {
            showToast("Yetersiz bakiye (${summary.totalToPay} ₺ gerekiyor).", "#A84A35")
            return
        }

        val updatedStockMap = (_shopPurchasedToday.value[shop.shopId]?.toMutableMap() ?: mutableMapOf())
        cartItems.forEach { line ->
            updatedStockMap[line.product.id] = (updatedStockMap[line.product.id] ?: 0) + line.quantity
        }
        _shopPurchasedToday.value = _shopPurchasedToday.value + (shop.shopId to updatedStockMap)
        _cartQuantities.value = emptyMap()

        viewModelScope.launch {
            if (paymentMethod != CheckoutPaymentMethod.VERESIYE) {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf("money" to (profile.money - summary.totalToPay).coerceAtLeast(0L))
                )
            }
            for (line in cartItems) {
                val unitPaid = effectiveUnitShopPrice(line.product.price, discountPct, _simMinuteOfDay.value, line.product.icon)
                repeat(line.quantity) {
                    repository.addInventoryItem(
                        userId = currentUserId,
                        category = line.product.category,
                        refKey = "${line.product.id}_${System.currentTimeMillis()}_$it",
                        title = line.product.title,
                        value = unitPaid
                    )
                }
            }
        }

        val totalHour = (_simMinuteOfDay.value / 60) % 24
        val totalMin = _simMinuteOfDay.value % 60
        val receipt = ShoppingReceipt(
            receiptId = (1000..9999).random().toString(),
            shopTitle = shop.title,
            shopkeeperName = keeper?.name,
            items = cartItems,
            subtotal = summary.subtotal,
            totalDiscount = summary.loyaltyDiscountAmount + summary.eveningDiscountAmount,
            totalPaid = summary.totalToPay,
            paymentMethod = paymentMethod,
            eveningDiscountApplied = summary.eveningDiscountActive,
            timestampLabel = String.format("%02d:%02d", totalHour, totalMin)
        )
        _lastShoppingReceipt.value = receipt
        _playerCarryingBag.value = true
        _playerBagColorHex.value = keeper?.apronColorHex ?: "#2E8B57"
        keeper?.let { bumpShopkeeperLoyalty(it, cartItems.sumOf { l -> l.quantity }.coerceIn(1, 3)) }
        showToast("${summary.itemCount} ürün poşetlendi ve fiş kesildi!", "#2E8B57")
    }

    fun storeCarriedBagAtHome() {
        if (!_playerCarryingBag.value) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (_activeInterior.value != null || _dockedFerryRoute.value != null || _dockedForeignRoute.value != null) {
            showToast("Poşeti yerleştirmek için önce Moda'daki evine dönmelisin.", "#2F6E7E")
            return
        }
        if (!isInsideHouse(_playerX.value, _playerZ.value)) {
            goHome()
            showToast("Eve yürünüyor; içeri girince poşetleri dolaba koyabilirsin.", "#2F6E7E")
            return
        }
        _playerCarryingBag.value = false
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "funNeed" to (profile.funNeed + 10).coerceAtMost(100),
                    "energy" to (profile.energy + 6).coerceAtMost(100)
                )
            )
        }
        showToast("Bakkal poşetleri mutfak dolabına yerleştirildi! (+10 Huzur, +6 Enerji)", "#2E8B57")
    }

    // --- Walkable 3D Building Interiors ---

    fun enterModaVenueInterior(venue: DistrictVenue) {
        if (!canEnterModaVenueInterior(venue)) {
            executeVenueInteraction(venue)
            return
        }
        _worldTapTarget.value = null
        _activeBakkalShop.value = null
        _selectedShopkeeper.value = null
        _selectedResident.value = null
        val retX = venue.x
        val retZ = venue.z + venue.depth * 0.5f + 1.55f
        val interior = buildInteriorForModaVenue(venue, retX, retZ, 0f)
        _activeInterior.value = interior
        _playerX.value = INTERIOR_SPAWN_X
        _playerZ.value = INTERIOR_SPAWN_Z
        _playerFacing.value = kotlin.math.PI.toFloat()
        walkTarget = null
        pendingInteriorStation = null
        interiorEntryGraceSec = 0.9f
        _cameraYaw.value = 0.0f
        showToast("${interior.title} içine girdin! Tezgâha veya reyonlara yürü.", interior.accentHex)
    }

    fun enterFerrySpotInterior(spot: FerryDistrictSpot) {
        _activeFerryVenueSpot.value = null
        _worldTapTarget.value = null
        val interior = buildInteriorForFerrySpot(spot, spot.doorX, spot.doorZ, 0f)
        _activeInterior.value = interior
        _playerX.value = INTERIOR_SPAWN_X
        _playerZ.value = INTERIOR_SPAWN_Z
        _playerFacing.value = kotlin.math.PI.toFloat()
        walkTarget = null
        pendingInteriorStation = null
        interiorEntryGraceSec = 0.9f
        _cameraYaw.value = 0.0f
        showToast("${interior.title} içine girdin! Tezgâha veya masalara yürüyebilirsin.", interior.accentHex)
    }

    fun enterForeignSpotInterior(spot: ForeignDistrictSpot) {
        _activeForeignVenueSpot.value = null
        _worldTapTarget.value = null
        val interior = buildInteriorForForeignSpot(spot, spot.doorX, spot.doorZ, 0f)
        _activeInterior.value = interior
        _playerX.value = INTERIOR_SPAWN_X
        _playerZ.value = INTERIOR_SPAWN_Z
        _playerFacing.value = kotlin.math.PI.toFloat()
        walkTarget = null
        pendingInteriorStation = null
        interiorEntryGraceSec = 0.9f
        _cameraYaw.value = 0.0f
        showToast("${interior.title} içine girdin! Dükkânı keşfet.", interior.accentHex)
    }

    fun exitBuildingInterior() {
        val interior = _activeInterior.value ?: return
        _activeInterior.value = null
        _nearbyInteriorStation.value = null
        pendingInteriorStation = null
        walkTarget = null
        _playerX.value = interior.returnX
        _playerZ.value = interior.returnZ
        _playerFacing.value = interior.returnFacing
        _activeActionLabel.value = null
        showToast("${interior.title} kapısından sokağa çıktın.", "#2F6E7E")
    }

    fun walkToInteriorStation(station: InteriorStation) {
        val interior = _activeInterior.value ?: return
        if (station.kind == InteriorStationKind.EXIT_DOOR) {
            val d = hypot(station.x - _playerX.value, station.z - _playerZ.value)
            if (d <= 1.3f) {
                exitBuildingInterior()
            } else {
                pendingInteriorStation = station
                setPlayerWalkDestination(station.x, station.z)
                _activeActionLabel.value = "Çıkış kapısına yürünüyor"
            }
            return
        }
        val d = hypot(station.x - _playerX.value, station.z - _playerZ.value)
        if (d <= station.interactRadius) {
            interactWithInteriorStation(station)
        } else {
            pendingInteriorStation = station
            setPlayerWalkDestination(station.x, station.z)
            _activeActionLabel.value = "${station.title} noktasına yürünüyor"
        }
    }

    fun interactWithInteriorStation(station: InteriorStation) {
        val interior = _activeInterior.value ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        if (station.kind == InteriorStationKind.EXIT_DOOR) {
            exitBuildingInterior()
            return
        }
        when (interior.kind) {
            InteriorKind.BAKKAL -> {
                when {
                    interior.modaVenue == DistrictVenue.BAKKAL -> openModaBakkal()
                    interior.ferrySpot != null -> openFerryBakkal(interior.ferrySpot)
                    interior.foreignSpot != null -> {
                        val fSpot = interior.foreignSpot
                        _activeBakkalShop.value = ActiveBakkalShop(
                            shopId = fSpot.id,
                            title = fSpot.title,
                            subtitle = fSpot.subtitle,
                            districtLabel = "${fSpot.route.cityTitle} · ${fSpot.route.countryLabel}",
                            products = interior.shopkeeper?.let { productsForForeignShopkeeper(it) } ?: modaBakkalProducts(),
                            shopkeeper = interior.shopkeeper
                        )
                    }
                    else -> openModaBakkal()
                }
            }
            InteriorKind.CAFE_BAKERY -> {
                if (station.kind == InteriorStationKind.SEATING_TABLE) {
                    if (profile != null) {
                        _isSeated.value = true
                        _activeHomeActivity.value = ActiveHomeActivity(
                            furnitureId = station.id,
                            kind = FurnitureKind.SOFA,
                            title = "${station.title} — Oturuyorsun ☕",
                            needLabel = "İlham & Enerji",
                            needField = "inspiration"
                        )
                        viewModelScope.launch {
                            repository.updateProfileFields(
                                currentUserId,
                                mapOf(
                                    "inspiration" to (profile.inspiration + 20).coerceAtMost(100),
                                    "energy" to (profile.energy + 18).coerceAtMost(100),
                                    "funNeed" to (profile.funNeed + 14).coerceAtMost(100)
                                )
                            )
                            grantNeedsShields(energyTicks = 3)
                        }
                        showToast("Masaya oturdun! Pencere kenarında kahve & yazı keyfi (+20 İlham, +18 Enerji)", "#C99A4E")
                    }
                } else if (station.kind == InteriorStationKind.ESPRESSO_BAR) {
                    openCafeMenu()
                } else if (interior.ferrySpot != null) {
                    performFerrySpotAction(interior.ferrySpot, secondary = false)
                } else if (interior.foreignSpot != null) {
                    performForeignSpotAction(interior.foreignSpot, secondary = false)
                } else {
                    openCafeMenu()
                }
            }
            InteriorKind.BOOKSTORE_PUBLISHER -> {
                when {
                    interior.modaVenue?.isPublisher == true -> openPublisherMeeting(interior.modaVenue)
                    interior.modaVenue == DistrictVenue.BOOKSTORE -> openPanel(ActivePanel.SHOWCASE)
                    interior.ferrySpot != null -> performFerrySpotAction(interior.ferrySpot, secondary = false)
                    interior.foreignSpot != null -> performForeignSpotAction(interior.foreignSpot, secondary = false)
                }
            }
            InteriorKind.GALLERY_MUSIC -> {
                when {
                    interior.ferrySpot != null -> performFerrySpotAction(interior.ferrySpot, secondary = false)
                    interior.foreignSpot != null -> performForeignSpotAction(interior.foreignSpot, secondary = false)
                }
            }
            InteriorKind.CIVIC_SERVICE -> {
                when (interior.modaVenue) {
                    DistrictVenue.HOSPITAL -> _activePanel.value = ActivePanel.HOSPITAL
                    DistrictVenue.PHARMACY -> _activePanel.value = ActivePanel.PHARMACY
                    DistrictVenue.CINEMA -> _activePanel.value = ActivePanel.CINEMA
                    DistrictVenue.COURTHOUSE -> openCourthouse()
                    DistrictVenue.WORKPLACE -> goToWork()
                    else -> Unit
                }
            }
            InteriorKind.PLAYER_HOME -> {
                if (profile != null) {
                    val hostName = interior.hostPresence?.penName ?: "Ev Sahibi"
                    when (station.kind) {
                        InteriorStationKind.HOME_SOFA -> {
                            _isSeated.value = true
                            _activeHomeActivity.value = ActiveHomeActivity(
                                furnitureId = station.id,
                                kind = FurnitureKind.SOFA,
                                title = "$hostName ile Koltukta Oturuyorsun 🛋️",
                                needLabel = "Sosyal & Eğlence",
                                needField = "socialNeed"
                            )
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "socialNeed" to (profile.socialNeed + 18).coerceAtMost(100),
                                        "funNeed" to (profile.funNeed + 14).coerceAtMost(100),
                                        "energy" to (profile.energy + 10).coerceAtMost(100)
                                    )
                                )
                            }
                            showToast("$hostName ile salon koltuğunda oturdun & sohbet ediyorsun! (+18 Sosyal)", "#2F6E7E")
                        }
                        InteriorStationKind.HOME_COFFEE_TABLE -> {
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "hunger" to (profile.hunger + 22).coerceAtMost(100),
                                        "energy" to (profile.energy + 22).coerceAtMost(100),
                                        "socialNeed" to (profile.socialNeed + 16).coerceAtMost(100)
                                    )
                                )
                                grantNeedsShields(satietyTicks = 3, energyTicks = 4)
                            }
                            showToast("$hostName sıcak kahve & kurabiye ikram etti! (+22 Açlık, +22 Enerji)", "#C99A4E")
                        }
                        InteriorStationKind.HOME_PIANO_BOOK -> {
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "inspiration" to (profile.inspiration + 24).coerceAtMost(100),
                                        "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                                    )
                                )
                            }
                            showToast("$hostName kitaplığı & müziğinden ilham aldın! (+24 İlham, +16 Eğlence)", "#4F6F61")
                        }
                        else -> Unit
                    }
                }
            }
            InteriorKind.CITY_COUNCIL -> {
                when (station.kind) {
                    InteriorStationKind.COUNCIL_PODIUM -> openPolitics(2)
                    InteriorStationKind.CAMPAIGN_DESK -> openPolitics(0)
                    InteriorStationKind.PRESS_CORNER -> openPolitics(3)
                    else -> Unit
                }
            }
            InteriorKind.APARTMENT_LOBBY -> {
                if (profile != null) {
                    when (station.kind) {
                        InteriorStationKind.MAILBOX_LOBBY -> {
                            val unpaid = _homeBills.value.count { !it.isPaid }
                            if (unpaid > 0) {
                                _activePanel.value = ActivePanel.EXPANSION
                                showToast("$unpaid ödenmemiş fatura var! Faturalar sekmesi açıldı.", "#C99A4E")
                            } else {
                                viewModelScope.launch {
                                    repository.updateProfileFields(
                                        currentUserId,
                                        mapOf("socialNeed" to (profile.socialNeed + 10).coerceAtMost(100))
                                    )
                                }
                                showToast("Apartman posta kutusunda okur mektupları buldun! (+10 Sosyal)", "#4F6F61")
                            }
                        }
                        InteriorStationKind.ELEVATOR -> {
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "socialNeed" to (profile.socialNeed + 20).coerceAtMost(100),
                                        "funNeed" to (profile.funNeed + 14).coerceAtMost(100),
                                        "inspiration" to (profile.inspiration + 12).coerceAtMost(100)
                                    )
                                )
                            }
                            showToast("Üst kattaki komşularla çay içip sohbet ettin! (+20 Sosyal, +12 İlham)", "#2F6E7E")
                        }
                        InteriorStationKind.HOME_SOFA -> {
                            _isSeated.value = true
                            _activeHomeActivity.value = ActiveHomeActivity(
                                furnitureId = station.id,
                                kind = FurnitureKind.SOFA,
                                title = "Moda Apartmanı Lobisinde Dinleniyorsun",
                                needLabel = "Enerji & Sosyal",
                                needField = "energy"
                            )
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "energy" to (profile.energy + 18).coerceAtMost(100),
                                        "socialNeed" to (profile.socialNeed + 12).coerceAtMost(100)
                                    )
                                )
                            }
                            showToast("Apartman lobisinde soluklandın! (+18 Enerji, +12 Sosyal)", "#4F6F61")
                        }
                        else -> Unit
                    }
                }
            }
            InteriorKind.LIBRARY -> {
                if (profile != null) {
                    when (station.kind) {
                        InteriorStationKind.READING_DESK -> {
                            _isSeated.value = true
                            _activeHomeActivity.value = ActiveHomeActivity(
                                furnitureId = station.id,
                                kind = FurnitureKind.DESK,
                                title = "${station.title} — Sessiz Çalışıyorsun",
                                needLabel = "İlham & Odak",
                                needField = "inspiration"
                            )
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "inspiration" to (profile.inspiration + 30).coerceAtMost(100),
                                        "energy" to (profile.energy + 8).coerceAtMost(100)
                                    )
                                )
                                grantNeedsShields(energyTicks = 3)
                            }
                            showToast("Kütüphanede sessiz araştırma yaptın! (+30 İlham, odak bonusu aktif)", "#2E5468")
                        }
                        InteriorStationKind.BOOK_RACK -> {
                            viewModelScope.launch {
                                repository.updateProfileFields(
                                    currentUserId,
                                    mapOf(
                                        "inspiration" to (profile.inspiration + 24).coerceAtMost(100),
                                        "funNeed" to (profile.funNeed + 12).coerceAtMost(100)
                                    )
                                )
                            }
                            showToast("Nadir İstanbul arşivlerini inceledin! (+24 İlham)", "#2F6E7E")
                        }
                        else -> openPanel(ActivePanel.SHOWCASE)
                    }
                }
            }
            InteriorKind.RESTAURANT -> {
                if (profile != null) {
                    val mealCost = 140L
                    when (station.kind) {
                        InteriorStationKind.CHEF_PASS, InteriorStationKind.SEATING_TABLE -> {
                            if (profile.money < mealCost) {
                                showToast("Akşam yemeği için $mealCost ₺ gerekli.", "#A84A35")
                            } else {
                                _isSeated.value = true
                                _activeHomeActivity.value = ActiveHomeActivity(
                                    furnitureId = station.id,
                                    kind = FurnitureKind.DINING_TABLE,
                                    title = "${station.title} — Akşam Yemeği",
                                    needLabel = "Açlık & Sosyal",
                                    needField = "hunger"
                                )
                                viewModelScope.launch {
                                    repository.updateProfileFields(
                                        currentUserId,
                                        mapOf(
                                            "money" to (profile.money - mealCost),
                                            "hunger" to (profile.hunger + 48).coerceAtMost(100),
                                            "energy" to (profile.energy + 24).coerceAtMost(100),
                                            "socialNeed" to (profile.socialNeed + 20).coerceAtMost(100),
                                            "funNeed" to (profile.funNeed + 18).coerceAtMost(100)
                                        )
                                    )
                                    grantNeedsShields(satietyTicks = 5, energyTicks = 3)
                                }
                                showToast("Sahil Restoranı'nda şef menüsü! (+48 Açlık, +24 Enerji, +20 Sosyal)", "#8D342E")
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    fun closeResidentCard() {
        _selectedResident.value = null
    }

    fun greetResident(resident: FerryResidentSnapshot) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        _selectedResident.value = null
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + 16).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 8).coerceAtMost(100)
                )
            )
        }
        showToast("${resident.name} gülümseyip selam verdi! (+16 Sosyal)", "#2E8B57")
    }

    fun askResidentTip(resident: FerryResidentSnapshot) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        _selectedResident.value = null
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "inspiration" to (profile.inspiration + 14).coerceAtMost(100),
                    "socialNeed" to (profile.socialNeed + 8).coerceAtMost(100)
                )
            )
        }
        showToast("${resident.name}: “${resident.tipText}” (+14 İlham)", "#C99A4E")
    }

    fun visitResidentShop(shopId: String) {
        _selectedResident.value = null
        val ferryRoute = _dockedFerryRoute.value
        if (ferryRoute != null) {
            ferrySpotsForRoute(ferryRoute).firstOrNull { it.id == shopId }?.let {
                walkToFerrySpot(it)
                return
            }
        }
        val foreignRoute = _dockedForeignRoute.value
        if (foreignRoute != null) {
            foreignSpotsForRoute(foreignRoute).firstOrNull { it.id == shopId }?.let {
                walkToForeignSpot(it)
                return
            }
        }
    }

    fun performFerrySpotAction(spot: FerryDistrictSpot, secondary: Boolean = false) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = if (secondary) spot.secondaryCost else spot.primaryCost
        if (cost > 0L && profile.money < cost) {
            showToast("Yeterli bakiye yok ($cost ₺ gerekiyor).", "#D64545")
            return
        }
        _activeFerryVenueSpot.value = null

        when (spot.category) {
            FerrySpotCategory.GROCERY -> {
                openFerryBakkal(spot)
            }
            FerrySpotCategory.BOOKSTORE -> {
                openPanel(ActivePanel.SHOWCASE)
            }
            FerrySpotCategory.PUBLISHER -> {
                openRemoteFerryPublisher(spot.route)
            }
            FerrySpotCategory.CAFE -> {
                if (!secondary) {
                    writeAtRemoteFerryCafe(spot.route)
                } else {
                    viewModelScope.launch {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "money" to (profile.money - cost).coerceAtLeast(0L),
                                "hunger" to (profile.hunger + 34).coerceAtMost(100),
                                "energy" to (profile.energy + 24).coerceAtMost(100),
                                "inspiration" to (profile.inspiration + 14).coerceAtMost(100)
                            )
                        )
                        grantNeedsShields(satietyTicks = 4, energyTicks = 4)
                    }
                    showToast("${spot.title}: Sıcak kahve & atıştırmalık! (+34 Açlık, +24 Enerji)", "#B96A42")
                }
            }
            FerrySpotCategory.BAKERY -> {
                viewModelScope.launch {
                    if (!secondary) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "money" to (profile.money - cost).coerceAtLeast(0L),
                                "hunger" to (profile.hunger + 44).coerceAtMost(100),
                                "energy" to (profile.energy + 28).coerceAtMost(100),
                                "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                            )
                        )
                        grantNeedsShields(satietyTicks = 5, energyTicks = 3)
                        showToast("${spot.title}: Fıstıklı baklava & çay! (+44 Açlık, +28 Enerji)", "#D4882A")
                    } else {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
                        )
                        repository.addInventoryItem(
                            currentUserId, InventoryCategory.GIFT, "gift_baklava_box", "Karaköy Baklava Kutusu", cost
                        )
                        showToast("Çantana Karaköy Baklava Kutusu eklendi!", "#D4882A")
                    }
                }
            }
            FerrySpotCategory.GALLERY -> {
                viewModelScope.launch {
                    if (!secondary) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "inspiration" to (profile.inspiration + 28).coerceAtMost(100),
                                "funNeed" to (profile.funNeed + 18).coerceAtMost(100),
                                "reputation" to (profile.reputation + 5)
                            )
                        )
                        showToast("Sergiyi gezdin! (+28 İlham, +18 Eğlence, +5 İtibar)", "#7C3E4F")
                    } else {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
                        )
                        repository.addInventoryItem(
                            currentUserId, InventoryCategory.ART, "art_karakoy_print", "Karaköy Galeri Baskısı", cost
                        )
                        showToast("Özgün sanat baskısı çantana eklendi!", "#7C3E4F")
                    }
                }
            }
            FerrySpotCategory.MUSIC_SHOP -> {
                viewModelScope.launch {
                    if (!secondary) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "funNeed" to (profile.funNeed + 30).coerceAtMost(100),
                                "inspiration" to (profile.inspiration + 16).coerceAtMost(100)
                            )
                        )
                        showToast("45'lik plak dinledin! (+30 Eğlence, +16 İlham)", "#4B3759")
                    } else {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
                        )
                        repository.addInventoryItem(
                            currentUserId, InventoryCategory.GIFT, "gift_leather_journal", "Deri Kaplı Yazar Defteri", cost
                        )
                        showToast("Deri kaplı defter çantana eklendi!", "#4B3759")
                    }
                }
            }
            FerrySpotCategory.STEPS -> {
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "inspiration" to (profile.inspiration + 20).coerceAtMost(100),
                            "funNeed" to (profile.funNeed + 14).coerceAtMost(100),
                            "reputation" to (profile.reputation + 6)
                        )
                    )
                }
                showToast("Kamondo Merdivenleri'nde hatıra fotoğrafı çektin! (+20 İlham, +6 İtibar)", "#C99A4E")
            }
            FerrySpotCategory.LANDMARK -> {
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money - cost).coerceAtLeast(0L),
                            "inspiration" to (profile.inspiration + if (secondary) 24 else 32).coerceAtMost(100),
                            "reputation" to (profile.reputation + if (secondary) 6 else 10),
                            "funNeed" to (profile.funNeed + 20).coerceAtMost(100)
                        )
                    )
                }
                VehicleAudioPlayer.playSeagullCry()
                showToast("${spot.title}: Harika İstanbul manzarası! (+İlham, +İtibar)", "#2F6E7E")
            }
        }
    }

    fun travelToDistrictFromMiniMap(route: FerryRoute) {
        _showExpandedMiniMap.value = false
        if (_dockedFerryRoute.value == route) return
        boardFerry(route)
    }

    fun travelToForeignFromMiniMap(route: InternationalTrainRoute) {
        _showExpandedMiniMap.value = false
        if (_dockedForeignRoute.value == route) return
        openTrainTicketOffice()
    }

    fun walkToForeignSpot(spot: ForeignDistrictSpot) {
        if (_dockedForeignRoute.value != spot.route) {
            _showExpandedMiniMap.value = false
            openTrainTicketOffice()
            return
        }
        clearTourState()
        _showExpandedMiniMap.value = false
        _worldTapTarget.value = null
        _foreignStopPrompt.value = null
        _activeForeignVenueSpot.value = null
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        pendingForeignSpot = null
        pendingFerrySpot = null
        pendingFerryVenueSpot = null
        pendingForeignVenueSpot = spot
        val dist = hypot(spot.doorX - _playerX.value, spot.doorZ - _playerZ.value)
        if (dist <= 1.8f) {
            pendingForeignVenueSpot = null
            openForeignSpotInteraction(spot)
        } else {
            // Route smoothly through central open arch passage (x=0, z=-74.5) when crossing front/back rows
            val crossingRows = (_playerZ.value > -72.8f && spot.doorZ < -77.0f) ||
                (_playerZ.value < -77.0f && spot.doorZ > -72.8f)
            if (crossingRows && kotlin.math.abs(_playerX.value) > 2.2f) {
                pendingSubWaypoint = spot.doorX to spot.doorZ
                setPlayerWalkDestination(0.0f, -74.5f)
            } else {
                pendingSubWaypoint = null
                setPlayerWalkDestination(spot.doorX, spot.doorZ)
            }
            _activeActionLabel.value = "${spot.title} mekanına yürünüyor"
        }
    }

    fun openForeignSpotInteraction(spot: ForeignDistrictSpot) {
        if (spot.id !in _discoveredForeignSpots.value) {
            _discoveredForeignSpots.value = _discoveredForeignSpots.value + spot.id
            val profile = (profileState.value as? ProfileUiState.Ready)?.profile
            if (profile != null) {
                val updatedCountries = profile.visitedCountryList().toMutableSet().apply { add(spot.route.name) }
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "visitedCountries" to updatedCountries.joinToString(","),
                            "inspiration" to (profile.inspiration + spot.discoveryInspiration).coerceAtMost(100),
                            "reputation" to (profile.reputation + spot.discoveryReputation)
                        )
                    )
                }
                showToast("Yeni keşif (${spot.route.cityTitle}): ${spot.title}! (+${spot.discoveryInspiration} İlham, +${spot.discoveryReputation} İtibar)", "#C99A4E")
            }
        }
        _activeForeignVenueSpot.value = spot
    }

    fun closeForeignSpotSheet() {
        _activeForeignVenueSpot.value = null
    }

    fun performForeignSpotAction(spot: ForeignDistrictSpot, secondary: Boolean = false) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = if (secondary) spot.secondaryCost else spot.primaryCost
        if (cost > 0L && profile.money < cost) {
            showToast("Yeterli bakiye yok ($cost ₺ gerekiyor).", "#D64545")
            return
        }
        _activeForeignVenueSpot.value = null

        when (spot.category) {
            FerrySpotCategory.GROCERY -> {
                _activeBakkalShop.value = ActiveBakkalShop(
                    shopId = spot.id,
                    title = spot.title,
                    subtitle = spot.subtitle,
                    districtLabel = "${spot.route.cityTitle} · ${spot.route.countryLabel}",
                    products = modaBakkalProducts()
                )
            }
            FerrySpotCategory.BOOKSTORE -> {
                openPanel(ActivePanel.SHOWCASE)
            }
            FerrySpotCategory.PUBLISHER -> {
                openForeignPublisherPanel()
            }
            FerrySpotCategory.CAFE -> {
                if (!secondary) {
                    writeAtForeignCityCafe(spot.route)
                } else {
                    viewModelScope.launch {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "money" to (profile.money - cost).coerceAtLeast(0L),
                                "hunger" to (profile.hunger + 36).coerceAtMost(100),
                                "energy" to (profile.energy + 24).coerceAtMost(100),
                                "inspiration" to (profile.inspiration + 18).coerceAtMost(100)
                            )
                        )
                        grantNeedsShields(satietyTicks = 4, energyTicks = 4)
                    }
                    showToast("${spot.title}: ${spot.route.cafeTreatName}! (+36 Açlık, +24 Enerji, +18 İlham)", spot.route.accentHex)
                }
            }
            FerrySpotCategory.BAKERY -> {
                viewModelScope.launch {
                    if (!secondary) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "money" to (profile.money - cost).coerceAtLeast(0L),
                                "hunger" to (profile.hunger + 46).coerceAtMost(100),
                                "energy" to (profile.energy + 28).coerceAtMost(100),
                                "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                            )
                        )
                        grantNeedsShields(satietyTicks = 5, energyTicks = 3)
                        showToast("${spot.title}: Yöresel lezzet! (+46 Açlık, +28 Enerji)", "#D4882A")
                    } else {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
                        )
                        repository.addInventoryItem(
                            currentUserId,
                            InventoryCategory.GIFT,
                            spot.giftRefKey ?: "gift_${spot.id}",
                            spot.giftTitle ?: spot.title,
                            cost
                        )
                        showToast("Çantana ${spot.giftTitle ?: spot.title} eklendi!", "#D4882A")
                    }
                }
            }
            FerrySpotCategory.GALLERY -> {
                viewModelScope.launch {
                    if (!secondary) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "inspiration" to (profile.inspiration + 32).coerceAtMost(100),
                                "funNeed" to (profile.funNeed + 18).coerceAtMost(100),
                                "reputation" to (profile.reputation + 7)
                            )
                        )
                        showToast("${spot.title} sergisini gezdin! (+32 İlham, +18 Eğlence, +7 İtibar)", "#7C3E4F")
                    } else {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
                        )
                        repository.addInventoryItem(
                            currentUserId,
                            InventoryCategory.ART,
                            spot.artRefKey ?: "art_${spot.id}",
                            spot.artTitle ?: spot.title,
                            cost
                        )
                        showToast("Çantana ${spot.artTitle ?: spot.title} eklendi!", "#7C3E4F")
                    }
                }
            }
            FerrySpotCategory.MUSIC_SHOP -> {
                viewModelScope.launch {
                    if (!secondary) {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "funNeed" to (profile.funNeed + 34).coerceAtMost(100),
                                "inspiration" to (profile.inspiration + 18).coerceAtMost(100)
                            )
                        )
                        showToast("${spot.title}: Yerel ezgiler dinledin! (+34 Eğlence, +18 İlham)", "#4B3759")
                    } else {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
                        )
                        repository.addInventoryItem(
                            currentUserId,
                            InventoryCategory.GIFT,
                            spot.giftRefKey ?: "gift_${spot.id}",
                            spot.giftTitle ?: spot.title,
                            cost
                        )
                        showToast("Çantana ${spot.giftTitle ?: spot.title} eklendi!", "#4B3759")
                    }
                }
            }
            FerrySpotCategory.STEPS -> {
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "inspiration" to (profile.inspiration + 24).coerceAtMost(100),
                            "funNeed" to (profile.funNeed + 16).coerceAtMost(100),
                            "reputation" to (profile.reputation + 6)
                        )
                    )
                }
                showToast("${spot.title}: Şehir notlarını kaydettin! (+24 İlham, +6 İtibar)", "#C99A4E")
            }
            FerrySpotCategory.LANDMARK -> {
                if (!secondary) {
                    exploreForeignCityLandmark(spot.route)
                } else {
                    viewModelScope.launch {
                        repository.updateProfileFields(
                            currentUserId,
                            mapOf(
                                "money" to (profile.money - cost).coerceAtLeast(0L),
                                "inspiration" to (profile.inspiration + 28).coerceAtMost(100),
                                "reputation" to (profile.reputation + 10),
                                "funNeed" to (profile.funNeed + 20).coerceAtMost(100)
                            )
                        )
                    }
                    showToast("${spot.title}: Harika anı fotoğrafı! (+28 İlham, +10 İtibar)", spot.route.accentHex)
                }
            }
        }
    }

    fun walkToModaVenueFromMiniMap(venue: DistrictVenue) {
        _showExpandedMiniMap.value = false
        if (_dockedFerryRoute.value != null) {
            _dockedFerryRoute.value = null
            _playerX.value = 0f
            _playerZ.value = 8.5f
        }
        walkToVenueAndUse(venue)
    }

    private fun clearTourState() {
        pendingTourQueue.clear()
        pendingNextTourStop = null
        activeTourInspect = null
        activeTourInspectTimer = 0f
        activeTourFinishAction = null
    }

    private fun startWalkingTour(waypoints: List<TourWaypoint>, onComplete: () -> Unit) {
        if (waypoints.isEmpty()) {
            onComplete()
            return
        }
        clearTourState()
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _isSeated.value = false
        _isSleeping.value = false
        _isBathing.value = false
        pendingFurnitureUse = null
        pendingSimInteract = null
        pendingVenueInteract = null
        pendingForeignSpot = null
        pendingFerrySpot = null

        val first = waypoints.first()
        for (i in 1 until waypoints.size) {
            pendingTourQueue.addLast(waypoints[i])
        }
        pendingNextTourStop = first
        activeTourFinishAction = onComplete
        setPlayerWalkDestination(first.x, first.z)
        _activeActionLabel.value = first.label
    }

    fun exploreRemoteFerryLandmark(routeOverride: FerryRoute? = null) {
        val session = _activeVehicleSession.value
        val route = routeOverride ?: session?.ferryRoute ?: _dockedFerryRoute.value ?: return
        if (session?.kind == VehicleKind.FERRY) {
            if (session.ferryPhase != FerryPhase.DOCKED_REMOTE) {
                showToast("Önce karşı iskeleye yanaşmalısın.", "#2F6E7E")
                return
            }
            disembarkOntoFerryDistrict()
        }
        val stops = tourWaypointsForFerry(route)
        startWalkingTour(stops) {
            val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return@startWalkingTour
            val bonusInsp: Int
            val bonusRep: Int
            val bonusFun: Int
            val message: String
            when (route) {
                FerryRoute.USKUDAR -> {
                    bonusInsp = 28; bonusRep = 14; bonusFun = 16
                    message = "Salacak Sahili & Kız Kulesi'ni adım adım gezdin! (+28 İlham, +14 İtibar)"
                }
                FerryRoute.EMINONU -> {
                    bonusInsp = 26; bonusRep = 20; bonusFun = 14
                    message = "Mısır Çarşısı, Sirkeci Garı ve kubbeleri gezdin! (+26 İlham, +20 İtibar)"
                }
                FerryRoute.ADALAR -> {
                    bonusInsp = 38; bonusRep = 12; bonusFun = 26
                    message = "Büyükada köşkleri ve çam korusunda yürüdün! (+38 İlham, +26 Eğlence)"
                }
                FerryRoute.BESIKTAS -> {
                    bonusInsp = 22; bonusRep = 14; bonusFun = 16
                    message = "Beşiktaş meydanı ve Dolmabahçe Saat Kulesi'ni gezdin! (+22 İlham, +14 İtibar)"
                }
                FerryRoute.KARAKOY -> {
                    bonusInsp = 22; bonusRep = 12; bonusFun = 18
                    message = "Karaköy rıhtımı ve Galata kıyılarını keşfettin! (+22 İlham, +18 Eğlence)"
                }
            }
            viewModelScope.launch {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "inspiration" to (profile.inspiration + bonusInsp).coerceAtMost(100),
                        "reputation" to (profile.reputation + bonusRep),
                        "funNeed" to (profile.funNeed + bonusFun).coerceAtMost(100)
                    )
                )
            }
            VehicleAudioPlayer.playSeagullCry()
            showToast(message, "#2F6E7E")
        }
    }

    fun openRemoteFerryPublisher(routeOverride: FerryRoute? = null) {
        val route = routeOverride ?: _activeVehicleSession.value?.ferryRoute ?: _dockedFerryRoute.value ?: return
        val targetVenue = DistrictVenue.entries.firstOrNull { it.publisherHouseName.equals(route.publisherHouseName, ignoreCase = true) }
            ?: when (route) {
                FerryRoute.USKUDAR -> DistrictVenue.PUB_DERGAH
                FerryRoute.EMINONU -> DistrictVenue.PUB_BABIALI_CINAR
                FerryRoute.ADALAR -> DistrictVenue.PUB_ADA_ESINTISI
                FerryRoute.BESIKTAS -> DistrictVenue.PUB_BOSPHORUS
                FerryRoute.KARAKOY -> DistrictVenue.PUB_PERA
            }
        openPublisherMeeting(targetVenue)
    }

    fun writeAtRemoteFerryCafe(routeOverride: FerryRoute? = null) {
        val session = _activeVehicleSession.value
        val route = routeOverride ?: session?.ferryRoute ?: _dockedFerryRoute.value ?: return
        if (session?.kind == VehicleKind.FERRY) {
            if (session.ferryPhase != FerryPhase.DOCKED_REMOTE) {
                showToast("Önce karşı iskeleye yanaşmalısın.", "#2F6E7E")
                return
            }
            disembarkOntoFerryDistrict()
        }
        startWalkingTour(listOf(ferryCafeSpotFor(route))) {
            val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return@startWalkingTour
            val ms = manuscripts.value.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }
            if (ms != null) {
                val nextProgress = (ms.stageProgress + 18).coerceAtMost(100)
                val nextQuality = (ms.quality + 4).coerceAtMost(100)
                viewModelScope.launch {
                    repository.updateManuscript(ms.id, mapOf("stageProgress" to nextProgress, "quality" to nextQuality))
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "inspiration" to (profile.inspiration + 22).coerceAtMost(100),
                            "energy" to (profile.energy - 4).coerceAtLeast(10),
                            "funNeed" to (profile.funNeed + 14).coerceAtMost(100)
                        )
                    )
                }
                showToast("${route.districtTitle} sahil kafesinde yazdın! “${ms.title}” +%18 ilerleme, +22 İlham", "#C99A4E")
            } else {
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "inspiration" to (profile.inspiration + 30).coerceAtMost(100),
                            "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                        )
                    )
                }
                showToast("${route.districtTitle} sahil kafesinde yeni notlar aldın! +30 İlham", "#C99A4E")
            }
        }
    }

    fun openTrainTicketOffice() {
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.TRAIN_TICKET
    }

    fun boardExpressTrain(route: InternationalTrainRoute) {
        val train = vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN } ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.reputation < route.minReputation) {
            showToast("${route.cityTitle} seferi için en az ${route.minReputation} İtibar gerekli.", "#A84A35")
            return
        }
        val actualFare = discountedTransportFare(route.fare, _politicsState.value.activePolicies)
        if (profile.money < actualFare) {
            showToast("${route.cityTitle} tren bileti için $actualFare ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - actualFare)))
        }
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _activePanel.value = ActivePanel.NONE
        _foreignStopPrompt.value = null
        _dockedForeignRoute.value = null
        walkTarget = null
        pendingSubWaypoint = null
        pendingVenueInteract = null
        _isSeated.value = true
        _isSleeping.value = false
        train.isPlayerControlled = true
        train.x = 0f
        train.z = -37.8f
        train.headingRad = if (route == InternationalTrainRoute.TBILISI_BAKU) {
            (kotlin.math.PI * 0.5).toFloat()
        } else {
            -(kotlin.math.PI * 0.5).toFloat()
        }
        train.currentSpeed = 0f
        trainPhaseElapsed = 0f
        _activeInterior.value = null
        _nearbyInteriorStation.value = null
        updateTrainPlayerSeat(train, TrainCarArea.COMPARTMENT)
        _cameraYaw.value = 0.48f
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = train.id,
            kind = VehicleKind.EXPRESS_TRAIN,
            speedDisplay = 0,
            trainPhase = TrainPhase.AT_TERMINAL,
            trainRoute = route,
            trainProgress = 0f,
            trainCarArea = TrainCarArea.COMPARTMENT,
            diningCarEnjoyed = false,
            borderStamped = false,
            statusText = "${route.departureTerminal} · Peron 1 binişe hazır"
        )
        _activeActionLabel.value = "${route.cityTitle} Ekspresi"
        VehicleAudioPlayer.playTrainWhistle()
        showToast("${route.cityTitle} Ekspresi'ne bindin! Bilet: ${route.fare} ₺", "#C99A4E")
    }

    private fun updateTrainPlayerSeat(v: VehicleState, area: TrainCarArea) {
        val rad = v.headingRad
        val fwdX = kotlin.math.sin(rad)
        val fwdZ = kotlin.math.cos(rad)
        val rightX = kotlin.math.cos(rad)
        val rightZ = -kotlin.math.sin(rad)
        val (localRight, localFwd, facingOffset) = when (area) {
            TrainCarArea.COMPARTMENT -> Triple(0.68f, 1.55f, -(kotlin.math.PI.toFloat() * 0.5f))
            TrainCarArea.DINING_CAR -> Triple(-0.62f, -1.45f, (kotlin.math.PI.toFloat() * 0.5f))
            TrainCarArea.PANORAMA_LOUNGE -> Triple(0f, -4.45f, kotlin.math.PI.toFloat())
        }
        _playerX.value = v.x + fwdX * localFwd + rightX * localRight
        _playerZ.value = v.z + fwdZ * localFwd + rightZ * localRight
        _playerFacing.value = rad + facingOffset
        _isSeated.value = true
    }

    fun selectTrainCarArea(area: TrainCarArea) {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.EXPRESS_TRAIN || session.trainCarArea == area) return
        val train = vehicles.firstOrNull { it.id == session.vehicleId } ?: return
        updateTrainPlayerSeat(train, area)
        _activeVehicleSession.value = session.copy(trainCarArea = area)
        showToast("${area.label} bölümüne geçtin.", "#2F6E7E")
    }

    fun startTrainVoyageNow() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.EXPRESS_TRAIN) return
        val nextPhase = when (session.trainPhase) {
            TrainPhase.AT_TERMINAL -> TrainPhase.DEPARTING_ISTANBUL
            TrainPhase.DOCKED_FOREIGN -> TrainPhase.RETURNING_ISTANBUL
            else -> return
        }
        trainPhaseElapsed = 0f
        _foreignStopPrompt.value = null
        _dockedForeignRoute.value = null
        _activeVehicleSession.value = session.copy(
            trainPhase = nextPhase,
            statusText = if (nextPhase == TrainPhase.RETURNING_ISTANBUL) "İstanbul'a dönüş seferi başladı" else "Gar kemerlerinden ayrılıyor..."
        )
        VehicleAudioPlayer.playTrainWhistle()
    }

    fun enjoyTrainDiningCar() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.EXPRESS_TRAIN || session.diningCarEnjoyed) return
        val route = session.trainRoute ?: InternationalTrainRoute.SOFIA_BUCHAREST
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = if (profile.money >= 65L) 65L else 0L
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - cost),
                    "hunger" to (profile.hunger + 34).coerceAtMost(100),
                    "inspiration" to (profile.inspiration + 26).coerceAtMost(100),
                    "energy" to (profile.energy + 20).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 20).coerceAtMost(100)
                )
            )
            grantNeedsShields(satietyTicks = 4, energyTicks = 3)
        }
        _activeVehicleSession.value = session.copy(diningCarEnjoyed = true)
        VehicleAudioPlayer.playBoardChime()
        showToast("${route.cityTitle} Restoran Vagonu ikramı! +34 Açlık, +26 İlham", "#C99A4E")
    }

    fun writeOnExpressTrain() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.EXPRESS_TRAIN) return
        val route = session.trainRoute ?: InternationalTrainRoute.SOFIA_BUCHAREST
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val ms = manuscripts.value.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }
        val inspBonus = when (route) {
            InternationalTrainRoute.PARIS_MILAN -> 34
            InternationalTrainRoute.VIENNA_BUDAPEST -> 28
            InternationalTrainRoute.TBILISI_BAKU -> 24
            InternationalTrainRoute.SOFIA_BUCHAREST -> 22
        }
        if (ms != null) {
            val nextProgress = (ms.stageProgress + 22).coerceAtMost(100)
            val nextQuality = (ms.quality + 6).coerceAtMost(100)
            viewModelScope.launch {
                repository.updateManuscript(ms.id, mapOf("stageProgress" to nextProgress, "quality" to nextQuality))
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "inspiration" to (profile.inspiration + inspBonus).coerceAtMost(100),
                        "energy" to (profile.energy - 3).coerceAtLeast(10),
                        "funNeed" to (profile.funNeed + 14).coerceAtMost(100)
                    )
                )
            }
            showToast("Ekspres kompartımanında yazdın! “${ms.title}” +%22 ilerleme, +6 Kalite", "#C99A4E")
        } else {
            viewModelScope.launch {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "inspiration" to (profile.inspiration + inspBonus).coerceAtMost(100),
                        "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                    )
                )
            }
            showToast("${route.cityTitle} manzarasında seyahat defterine notlar aldın! +$inspBonus İlham", "#C99A4E")
        }
    }

    fun disembarkOntoForeignPlatform() {
        val session = _activeVehicleSession.value ?: return
        if (session.kind != VehicleKind.EXPRESS_TRAIN) return
        val route = session.trainRoute ?: InternationalTrainRoute.SOFIA_BUCHAREST
        val train = vehicles.firstOrNull { it.id == session.vehicleId }
        if (train != null) {
            train.x = 0f
            train.z = -66.2f
            train.headingRad = (kotlin.math.PI * 0.5).toFloat()
            train.currentSpeed = 0f
            train.isPlayerControlled = false
        }
        _dockedForeignRoute.value = route
        _activeVehicleSession.value = null
        _isSeated.value = false
        _playerX.value = 0f
        _playerZ.value = -69.5f
        _playerFacing.value = kotlin.math.PI.toFloat()
        _cameraYaw.value = 0.25f
        _activeActionLabel.value = "${route.cityTitle} Keşfi"
        VehicleAudioPlayer.playBoardChime()
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        syncLanPresenceIfNeeded(System.currentTimeMillis(), force = true)
        if (CityPolicyId.POLICY_SISTER_CITIES in _politicsState.value.activePolicies) {
            (profileState.value as? ProfileUiState.Ready)?.profile?.let { prof ->
                viewModelScope.launch {
                    repository.updateProfileFields(currentUserId, mapOf("money" to (prof.money + 50L), "reputation" to (prof.reputation + 5)))
                }
            }
            showToast("${route.destinationStation} peronuna indin! Kardeş Şehir Kültür Harcırahı: +50 ₺", "#2F6E7E")
        } else {
            showToast("${route.destinationStation} peronuna indin! Meydanı gezebilir, yayınevine girebilirsin.", "#2F6E7E")
        }
    }

    fun reboardTrainForReturn(route: InternationalTrainRoute) {
        val train = vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN } ?: return
        _worldTapTarget.value = null
        _activePanel.value = ActivePanel.NONE
        _foreignStopPrompt.value = null
        _activeForeignVenueSpot.value = null
        _activeBakkalShop.value = null
        _selectedResident.value = null
        _selectedShopkeeper.value = null
        _nearbyForeignSpot.value = null
        pendingForeignVenueSpot = null
        _dockedForeignRoute.value = null
        walkTarget = null
        train.isPlayerControlled = true
        train.x = 0f
        train.z = -66.2f
        train.headingRad = (kotlin.math.PI * 0.5).toFloat()
        train.currentSpeed = 0f
        trainPhaseElapsed = 0f
        updateTrainPlayerSeat(train, TrainCarArea.COMPARTMENT)
        _activeVehicleSession.value = ActiveVehicleSession(
            vehicleId = train.id,
            kind = VehicleKind.EXPRESS_TRAIN,
            speedDisplay = 0,
            trainPhase = TrainPhase.DOCKED_FOREIGN,
            trainRoute = route,
            trainProgress = 1f,
            trainCarArea = TrainCarArea.COMPARTMENT,
            diningCarEnjoyed = true,
            borderStamped = true,
            statusText = "${route.destinationStation} · Dönüşe hazır"
        )
        _activeActionLabel.value = "${route.cityTitle} Ekspresi"
        VehicleAudioPlayer.playTrainWhistle()
    }

    private fun tourWaypointsForForeignRoute(route: InternationalTrainRoute): List<TourWaypoint> = when (route) {
        InternationalTrainRoute.PARIS_MILAN -> listOf(
            TourWaypoint(-14.8f, -79.2f, "Shakespeare & Co. kitapçısı ve Seine sokağı...", 1.8f, -14.8f, -82.4f),
            TourWaypoint(0.0f, -74.5f, "Passage des Arts kemerinden Eyfel Meydanı'na yürünüyor...", 1.4f, 0f, -82.2f),
            TourWaypoint(0.0f, -78.6f, "Eyfel Silüeti ve Paris meydanı inceleniyor...", 2.4f, 0f, -82.2f),
            TourWaypoint(14.8f, -79.2f, "Orsay & Milano Galeri cephesi not ediliyor...", 2.0f, 14.8f, -82.4f)
        )
        InternationalTrainRoute.VIENNA_BUDAPEST -> listOf(
            TourWaypoint(-14.8f, -79.2f, "Donau Edebiyat Kitabevi önü...", 1.8f, -14.8f, -82.4f),
            TourWaypoint(0.0f, -74.5f, "Ringstrasse revaklı geçidinden yürünüyor...", 1.4f, 0f, -82.2f),
            TourWaypoint(0.0f, -78.6f, "Viyana Devlet Operası cephesi geziliyor...", 2.4f, 0f, -82.2f),
            TourWaypoint(14.8f, -79.2f, "Belvedere Sanat Salonu ışıkları...", 2.0f, 14.8f, -82.4f)
        )
        InternationalTrainRoute.SOFIA_BUCHAREST -> listOf(
            TourWaypoint(-14.8f, -79.2f, "Cărturești kitapçısı ve sarı meydan...", 1.8f, -14.8f, -82.4f),
            TourWaypoint(0.0f, -74.5f, "Sarı tuğlalı kemerden geçiliyor...", 1.4f, 0f, -82.2f),
            TourWaypoint(0.0f, -78.6f, "Aleksandr Nevski altın kubbeleri inceleniyor...", 2.4f, 0f, -82.2f),
            TourWaypoint(14.8f, -79.2f, "Balkan Çağdaş Sanat Galerisi...", 2.0f, 14.8f, -82.4f)
        )
        InternationalTrainRoute.TBILISI_BAKU -> listOf(
            TourWaypoint(-14.8f, -79.2f, "Kafkas Yazarlar Sahafı önü...", 1.8f, -14.8f, -82.4f),
            TourWaypoint(0.0f, -74.5f, "Turkuaz balkonlu kervan kemerinden geçiliyor...", 1.4f, 0f, -82.2f),
            TourWaypoint(0.0f, -78.6f, "Narikala Kalesi ve oymalı balkonlar...", 2.4f, 0f, -82.2f),
            TourWaypoint(14.8f, -79.2f, "Kura & Hazar Sanat Evi silüeti...", 2.0f, 14.8f, -82.4f)
        )
    }

    fun exploreForeignCityLandmark(routeOverride: InternationalTrainRoute? = null) {
        val session = _activeVehicleSession.value
        val route = routeOverride ?: session?.trainRoute ?: _dockedForeignRoute.value ?: return
        if (session?.kind == VehicleKind.EXPRESS_TRAIN) {
            if (session.trainPhase != TrainPhase.DOCKED_FOREIGN) {
                showToast("Önce varış garına ulaşmalısın.", "#C99A4E")
                return
            }
            disembarkOntoForeignPlatform()
        }
        val stops = tourWaypointsForForeignRoute(route)
        startWalkingTour(stops) {
            val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return@startWalkingTour
            val firstVisit = route.name !in profile.visitedCountryList()
            _foreignStopPrompt.value = ForeignStopPrompt(
                route = route,
                kind = ForeignStopKind.LANDMARK_OBSERVATION,
                firstTimeVisit = firstVisit
            )
            _activeActionLabel.value = "${route.cityTitle} Gözlem Notu"
        }
    }

    fun writeAtForeignCityCafe(routeOverride: InternationalTrainRoute? = null) {
        val session = _activeVehicleSession.value
        val route = routeOverride ?: session?.trainRoute ?: _dockedForeignRoute.value ?: return
        if (session?.kind == VehicleKind.EXPRESS_TRAIN) {
            if (session.trainPhase != TrainPhase.DOCKED_FOREIGN) {
                showToast("Önce varış garına ulaşmalısın.", "#C99A4E")
                return
            }
            disembarkOntoForeignPlatform()
        }
        val cafeStop = TourWaypoint(
            x = -9.5f,
            z = -70.6f,
            label = "${route.literaryCafeName} terasında masaya geçiliyor...",
            inspectSec = 2.2f,
            faceX = -9.5f,
            faceZ = -74.5f
        )
        startWalkingTour(listOf(cafeStop)) {
            _foreignStopPrompt.value = ForeignStopPrompt(
                route = route,
                kind = ForeignStopKind.LITERARY_CAFE,
                firstTimeVisit = false
            )
            _activeActionLabel.value = route.literaryCafeName
        }
    }

    fun dismissForeignStopPrompt() {
        _foreignStopPrompt.value = null
        _activeActionLabel.value = _dockedForeignRoute.value?.let { "${it.cityTitle} Keşfi" }
    }

    fun completeForeignLandmarkObservation(themeIndex: Int) {
        val prompt = _foreignStopPrompt.value ?: return
        if (prompt.kind != ForeignStopKind.LANDMARK_OBSERVATION) return
        val route = prompt.route
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val chosenTheme = route.localThemeOptions.getOrElse(themeIndex) { route.localThemeOptions.first() }
        val currentCountries = profile.visitedCountryList().toMutableSet()
        val firstVisit = currentCountries.add(route.name)
        val extraInsp = if (firstVisit) 35 else 24
        val extraRep = if (firstVisit) 22 else 10
        val draft = manuscripts.value.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "visitedCountries" to currentCountries.joinToString(","),
                    "inspiration" to (profile.inspiration + extraInsp).coerceAtMost(100),
                    "reputation" to (profile.reputation + extraRep),
                    "funNeed" to (profile.funNeed + 24).coerceAtMost(100)
                )
            )
            if (draft != null) {
                repository.updateManuscript(
                    draft.id,
                    mapOf("quality" to (draft.quality + 5).coerceAtMost(100))
                )
            }
        }
        _foreignStopPrompt.value = null
        _activeActionLabel.value = "${route.cityTitle} Keşfi"
        VehicleAudioPlayer.playPassportStamp()
        val draftNote = if (draft != null) " · “${draft.title}” +5 Kalite" else ""
        val stampNote = if (firstVisit) " (Yeni Pasaport Damgası!)" else ""
        showToast(
            "Not: “$chosenTheme” · +$extraInsp İlham, +$extraRep İtibar$draftNote$stampNote",
            "#C99A4E"
        )
    }

    fun completeForeignCafeStop(orderTreat: Boolean) {
        val prompt = _foreignStopPrompt.value ?: return
        if (prompt.kind != ForeignStopKind.LITERARY_CAFE) return
        val route = prompt.route
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (orderTreat && profile.money < route.cafeTreatPrice) {
            showToast("${route.cafeTreatName} için ${route.cafeTreatPrice} ₺ gerekli.", "#A84A35")
            return
        }
        val cost = if (orderTreat) route.cafeTreatPrice else 0L
        val hungerGain = if (orderTreat) 28 else 0
        val energyGain = if (orderTreat) 18 else -6
        val inspGain = if (orderTreat) 34 else 22
        val draft = manuscripts.value.firstOrNull { it.stageEnum() == PublishingStage.DRAFT }

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - cost),
                    "hunger" to (profile.hunger + hungerGain).coerceAtMost(100),
                    "energy" to (profile.energy + energyGain).coerceIn(10, 100),
                    "inspiration" to (profile.inspiration + inspGain).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 18).coerceAtMost(100)
                )
            )
            if (draft != null) {
                val progGain = if (orderTreat) 26 else 18
                val qualGain = if (orderTreat) 7 else 4
                repository.updateManuscript(
                    draft.id,
                    mapOf(
                        "stageProgress" to (draft.stageProgress + progGain).coerceAtMost(100),
                        "quality" to (draft.quality + qualGain).coerceAtMost(100)
                    )
                )
            }
        }
        _foreignStopPrompt.value = null
        _activeActionLabel.value = "${route.cityTitle} Keşfi"
        VehicleAudioPlayer.playBoardChime()
        val msg = when {
            orderTreat && draft != null -> "${route.literaryCafeName}: ${route.cafeTreatName} eşliğinde “${draft.title}” +%26 ilerledi!"
            orderTreat -> "${route.literaryCafeName}: ${route.cafeTreatName} keyfi! +$hungerGain Açlık, +$inspGain İlham"
            draft != null -> "${route.literaryCafeName} masasında yazdın! “${draft.title}” +%18 ilerleme"
            else -> "${route.literaryCafeName} defterine gözlemlerini yazdın! +$inspGain İlham"
        }
        showToast(msg, "#C99A4E")
    }

    fun openForeignPublisherPanel() {
        _activePanel.value = ActivePanel.FOREIGN_PUBLISHER
    }

    fun openForeignPublisherMeeting(route: InternationalTrainRoute) {
        val house = TURKISH_PUBLISHERS.firstOrNull {
            it.name.equals(route.publisherHouseName, ignoreCase = true)
        } ?: TURKISH_PUBLISHERS.first()
        openPublisherMeeting(DistrictVenue.HAYDARPASA_STATION, houseOverride = house)
    }

    fun signForeignTranslationContract(manuscript: Manuscript, route: InternationalTrainRoute) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val existingLangs = manuscript.translatedLanguageList().toMutableList()
        if (existingLangs.any { it.equals(route.languageName, ignoreCase = true) }) {
            showToast("“${manuscript.title}” zaten ${route.languageName} diline çevrildi.", "#A84A35")
            return
        }
        val house = TURKISH_PUBLISHERS.firstOrNull { it.name.equals(route.publisherHouseName, ignoreCase = true) }
            ?: TURKISH_PUBLISHERS.first()
        if (manuscript.quality < house.minQuality) {
            showToast("${house.name} çeviri için en az ${house.minQuality} kalite istiyor.", "#A84A35")
            return
        }
        val advance = ((house.advanceBase * (manuscript.quality / 70f)) + profile.reputation * 60L).toLong().coerceAtLeast(18_000L)
        val repBoost = 24
        val readerBoost = (320 + manuscript.quality * 6)
        existingLangs.add(route.languageName)
        val updatedLangs = existingLangs.joinToString(",")
        val visited = profile.visitedCountryList().toMutableSet().apply { add(route.name) }.joinToString(",")

        viewModelScope.launch {
            repository.updateManuscript(
                manuscript.id,
                mapOf(
                    "translatedLanguages" to updatedLangs,
                    "edition" to (manuscript.edition + 1),
                    "totalRevenue" to (manuscript.totalRevenue + advance.toInt()),
                    "royaltyRate" to (manuscript.royaltyRate.coerceAtLeast(house.royaltyRate))
                )
            )
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + advance),
                    "reputation" to (profile.reputation + repBoost),
                    "readers" to (profile.readers + readerBoost),
                    "visitedCountries" to visited
                )
            )
        }
        VehicleAudioPlayer.playPassportStamp()
        showToast(
            "${house.name} ile ${route.languageName} çeviri imzalandı! +$advance ₺ avans, +$readerBoost okur",
            "#4F6F61"
        )
    }

    fun exitVehicle() {
        val session = _activeVehicleSession.value ?: return
        val v = vehicles.firstOrNull { it.id == session.vehicleId }
        driveThrottleInput = 0f
        driveSteerInput = 0f
        if (v != null) {
            v.isPlayerControlled = false
            v.braking = false
            v.steerAngleDeg = 0f
            if (v.kind == VehicleKind.FERRY) {
                if (session.ferryPhase == FerryPhase.DOCKED_REMOTE) {
                    disembarkOntoFerryDistrict()
                    return
                }
                // Always return player safely onto Moda Pier planks
                v.x = 0.0f
                v.z = 30.8f
                v.headingRad = (kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 0f
                v.rampOpen = 0f
                _dockedFerryRoute.value = null
                _playerX.value = 0.0f
                _playerZ.value = 24.4f
                _playerFacing.value = kotlin.math.PI.toFloat()
                showToast("Marmara İskelesi'nde indin. Keyifli yolculuktu!", "#2F6E7E")
            } else if (v.kind == VehicleKind.EXPRESS_TRAIN) {
                if (session.trainPhase == TrainPhase.DOCKED_FOREIGN) {
                    disembarkOntoForeignPlatform()
                    return
                }
                v.x = 0.0f
                v.z = -37.8f
                v.headingRad = (kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 0f
                _foreignStopPrompt.value = null
                _dockedForeignRoute.value = null
                _playerX.value = 0.0f
                _playerZ.value = -34.2f
                _playerFacing.value = 0f
                showToast("Haydarpaşa & Sirkeci Garı peronuna indin.", "#C99A4E")
            } else {
                v.currentSpeed = 0f
                if (v.kind == VehicleKind.CAR) {
                    persistVehicleStats()
                }
                // Charge taxi fare if player rode a taxi
                if (v.kind == VehicleKind.TAXI && session.taxiMeterFare > 0L) {
                    val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                    if (profile != null) {
                        val fare = session.taxiMeterFare.coerceAtMost(profile.money)
                        viewModelScope.launch {
                            repository.updateProfileFields(currentUserId, mapOf("money" to (profile.money - fare)))
                        }
                        showToast("Taksiden indin · Taksimetre: ${fare} ₺", "#C99A4E")
                    }
                } else if (v.kind == VehicleKind.MINIBUS) {
                    val stopName = TransitStop.MINIBUS_LOOP.getOrNull(session.currentStopIndex)?.label ?: "durak"
                    showToast("Dolmuştan indin ($stopName).", "#4F6F61")
                } else {
                    showToast("Araç güvenle park edildi.", "#4F6F61")
                }
                // Step cleanly onto sidewalk/side clear of road
                val exitZ = when {
                    v.z < -6f -> -12.8f
                    v.z > 8.5f && v.z < 13f -> 7.9f
                    else -> (v.z - 1.5f).coerceIn(-34f, 20.5f)
                }
                _playerX.value = v.x.coerceIn(-52f, 52f)
                _playerZ.value = exitZ
            }
        }
        _isSeated.value = false
        _activeVehicleSession.value = null
        _activeActionLabel.value = null
        VehicleAudioPlayer.playBoardChime()
    }

    private fun updateVehicleProximityPrompt() {
        val px = _playerX.value
        val pz = _playerZ.value
        val dockedForeign = _dockedForeignRoute.value
        if (dockedForeign != null) {
            val train = vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN }
            if (train != null && hypot(train.x - px, train.z - pz) <= 6.2f) {
                _vehiclePrompt.value = VehiclePrompt(
                    vehicleId = train.id,
                    kind = VehicleKind.EXPRESS_TRAIN,
                    label = "Trene Bin (${dockedForeign.cityTitle})",
                    subLabel = "İstanbul'a dönüş seferi için"
                )
                return
            }
            _vehiclePrompt.value = null
            return
        }
        val dockedFerry = _dockedFerryRoute.value
        if (dockedFerry != null) {
            val ferry = vehicles.firstOrNull { it.kind == VehicleKind.FERRY }
            if (ferry != null && hypot(ferry.x - px, ferry.z - pz) <= 7.5f) {
                _vehiclePrompt.value = VehiclePrompt(
                    vehicleId = ferry.id,
                    kind = VehicleKind.FERRY,
                    label = "Vapura Bin (${dockedFerry.label})",
                    subLabel = "Kadıköy–Moda'ya dönüş için"
                )
                return
            }
            _vehiclePrompt.value = null
            return
        }
        // Check Pier for ferry boarding first
        val pierDist = hypot(DistrictVenue.PIER.x - px, (DistrictVenue.PIER.z - 0.5f) - pz)
        if (pierDist <= 5.2f) {
            val ferry = vehicles.firstOrNull { it.kind == VehicleKind.FERRY }
            if (ferry != null) {
                _vehiclePrompt.value = VehiclePrompt(
                    vehicleId = ferry.id,
                    kind = VehicleKind.FERRY,
                    label = "Vapura Bin",
                    subLabel = "Karaköy / Üsküdar / Adalar"
                )
                return
            }
        }
        // Check Haydarpaşa & Sirkeci Garı platform for Express Train
        val stationDist = hypot(DistrictVenue.HAYDARPASA_STATION.x - px, -35.0f - pz)
        if (stationDist <= 6.8f) {
            val train = vehicles.firstOrNull { it.kind == VehicleKind.EXPRESS_TRAIN }
            if (train != null) {
                _vehiclePrompt.value = VehiclePrompt(
                    vehicleId = train.id,
                    kind = VehicleKind.EXPRESS_TRAIN,
                    label = "Ekspres Tren Gişesi",
                    subLabel = "Sofya · Viyana · Paris · Tiflis"
                )
                return
            }
        }
        // Check nearest car, taxi, or dolmuş/minibüs within walking reach
        val nearCar = vehicles
            .filter { it.kind == VehicleKind.CAR || it.kind == VehicleKind.TAXI || it.kind == VehicleKind.MINIBUS }
            .minByOrNull { hypot(it.x - px, it.z - pz) }
        if (nearCar != null && hypot(nearCar.x - px, nearCar.z - pz) <= 4.8f) {
            _vehiclePrompt.value = VehiclePrompt(
                vehicleId = nearCar.id,
                kind = nearCar.kind,
                label = when (nearCar.kind) {
                    VehicleKind.TAXI -> "Taksiye Bin"
                    VehicleKind.MINIBUS -> "Dolmuşa Bin (22 ₺)"
                    else -> "Arabayı Sür"
                },
                subLabel = when (nearCar.kind) {
                    VehicleKind.MINIBUS -> "Kadıköy–Moda · İnecek var!"
                    VehicleKind.TAXI -> "Taksimetre & şoförlü rota"
                    else -> "Direksiyon & otomatik park"
                }
            )
            return
        }
        _vehiclePrompt.value = null
    }

    private fun stepPlayerVehicle(session: ActiveVehicleSession, rawDt: Float, nowMs: Long) {
        val v = vehicles.firstOrNull { it.id == session.vehicleId } ?: run {
            _activeVehicleSession.value = null
            return
        }
        when (v.kind) {
            VehicleKind.FERRY -> stepFerrySession(v, session, rawDt)
            VehicleKind.EXPRESS_TRAIN -> stepTrainSession(v, session, rawDt)
            VehicleKind.MINIBUS -> stepMinibusPassengerSession(v, session, rawDt)
            VehicleKind.TAXI -> if (session.rideMode == VehicleRideMode.PASSENGER) {
                stepTaxiPassengerSession(v, session, rawDt)
            } else {
                stepCarDrivingSession(v, session, rawDt, nowMs)
            }
            else -> stepCarDrivingSession(v, session, rawDt, nowMs)
        }
    }

    private fun stepMinibusPassengerSession(v: VehicleState, session: ActiveVehicleSession, rawDt: Float) {
        val stops = TransitStop.MINIBUS_LOOP
        val currentIdx = session.currentStopIndex.coerceIn(0, stops.lastIndex)
        val nextIdx = session.nextStopIndex.coerceIn(0, stops.lastIndex)
        val target = stops[nextIdx]
        val traffic = TransitCalculator.trafficForTimeMood(_timeMood.value)

        if (transitStopPauseSec > 0f) {
            transitStopPauseSec -= rawDt
            v.currentSpeed = 0f
            v.braking = true
            _activeVehicleSession.value = session.copy(
                speedDisplay = 0,
                trafficDensity = traffic,
                statusText = "${stops[currentIdx].label} durağında yolcu alınıyor..."
            )
            return
        }

        val dx = target.roadX - v.x
        val dz = target.roadZ - v.z
        val dist = hypot(dx, dz)
        val baseSpeed = 6.8f * traffic.speedMultiplier
        val moveStep = baseSpeed * rawDt

        if (dist <= moveStep + 0.8f) {
            v.x = target.roadX
            v.z = target.roadZ
            v.currentSpeed = 0f
            v.braking = true
            _playerX.value = v.x
            _playerZ.value = v.z
            if (session.stopRequested || session.targetStop == target) {
                _activeVehicleSession.value = session.copy(
                    currentStopIndex = nextIdx,
                    routeProgress = 1f,
                    routeEtaSec = 0,
                    speedDisplay = 0
                )
                showToast("${target.label} durağına gelindi, iniliyor!", "#4F6F61")
                exitVehicle()
                return
            }
            val followingIdx = TransitCalculator.nextLoopStopIndex(nextIdx)
            val followingStop = stops[followingIdx]
            rideStartX = v.x
            rideStartZ = v.z
            rideTotalDist = hypot(followingStop.roadX - v.x, followingStop.roadZ - v.z).coerceAtLeast(8f)
            transitStopPauseSec = 2.0f
            _activeVehicleSession.value = session.copy(
                currentStopIndex = nextIdx,
                nextStopIndex = followingIdx,
                speedDisplay = 0,
                routeProgress = 0f,
                routeEtaSec = (rideTotalDist / baseSpeed.coerceAtLeast(1f)).toInt().coerceAtLeast(2),
                trafficDensity = traffic,
                statusText = "${target.label} · Sonraki durak: ${followingStop.label}"
            )
            return
        }

        val nx = dx / dist
        val nz = dz / dist
        v.x += nx * moveStep
        v.z += nz * moveStep
        v.headingRad = atan2(nx, nz)
        v.currentSpeed = baseSpeed
        v.braking = false
        v.pitchDeg = 0f
        v.rollDeg = 0f
        _playerX.value = v.x
        _playerZ.value = v.z
        _playerFacing.value = v.headingRad
        val camYaw = v.headingRad + kotlin.math.PI.toFloat()
        _cameraYaw.value += normalizeAngleRad(camYaw - _cameraYaw.value) * (rawDt * 2.8f).coerceAtMost(0.45f)

        val progress = (1f - (dist / rideTotalDist)).coerceIn(0f, 1f)
        val etaSec = (dist / baseSpeed.coerceAtLeast(1f)).toInt().coerceAtLeast(1)
        _activeVehicleSession.value = session.copy(
            speedDisplay = (baseSpeed * 5.0f).toInt(),
            trafficDensity = traffic,
            routeProgress = progress,
            routeEtaSec = etaSec,
            statusText = if (session.stopRequested) {
                "İnecek var! ${target.label} durağına $etaSec sn"
            } else {
                "${target.label} yönünde · $etaSec sn"
            }
        )
    }

    private fun stepTaxiPassengerSession(v: VehicleState, session: ActiveVehicleSession, rawDt: Float) {
        val target = session.targetStop ?: TransitStop.MODA_EV
        val traffic = TransitCalculator.trafficForTimeMood(_timeMood.value)
        val dx = target.roadX - v.x
        val dz = target.roadZ - v.z
        val dist = hypot(dx, dz)
        val cruiseSpeed = 9.4f * traffic.speedMultiplier
        val moveStep = cruiseSpeed * rawDt

        if (dist <= moveStep + 0.8f) {
            v.x = target.roadX
            v.z = target.roadZ
            v.currentSpeed = 0f
            v.braking = true
            taxiDistanceAccum += dist
            val finalFare = TransitCalculator.computeTaxiFare(taxiDistanceAccum, traffic)
            _activeVehicleSession.value = session.copy(
                taxiMeterFare = finalFare,
                routeProgress = 1f,
                routeEtaSec = 0,
                speedDisplay = 0
            )
            exitVehicle()
            return
        }

        val nx = dx / dist
        val nz = dz / dist
        v.x += nx * moveStep
        v.z += nz * moveStep
        v.headingRad = atan2(nx, nz)
        v.currentSpeed = cruiseSpeed
        v.braking = false
        taxiDistanceAccum += moveStep
        _playerX.value = v.x
        _playerZ.value = v.z
        _playerFacing.value = v.headingRad
        val camYaw = v.headingRad + kotlin.math.PI.toFloat()
        _cameraYaw.value += normalizeAngleRad(camYaw - _cameraYaw.value) * (rawDt * 3.0f).coerceAtMost(0.45f)

        val progress = (1f - (dist / rideTotalDist)).coerceIn(0f, 1f)
        val etaSec = (dist / cruiseSpeed.coerceAtLeast(1f)).toInt().coerceAtLeast(1)
        val meterFare = TransitCalculator.computeTaxiFare(taxiDistanceAccum, traffic)
        _activeVehicleSession.value = session.copy(
            speedDisplay = (cruiseSpeed * 5.2f).toInt(),
            trafficDensity = traffic,
            routeProgress = progress,
            routeEtaSec = etaSec,
            taxiMeterFare = meterFare,
            statusText = "${target.label} · $etaSec sn · Taksimetre: $meterFare ₺"
        )
    }

    private fun stepCarDrivingSession(
        v: VehicleState,
        session: ActiveVehicleSession,
        rawDt: Float,
        nowMs: Long
    ) {
        val traffic = TransitCalculator.trafficForTimeMood(_timeMood.value)
        val ownSpec = ROAD_VEHICLE_SPECS[_activeOwnCarType.value] ?: ROAD_VEHICLE_SPECS[LuxuryVehicleType.SPORTS_CAR]!!
        var throttle = driveThrottleInput
        var steer = driveSteerInput
        var autoTarget = session.autoDriveTarget
        var status = session.statusText

        // Prevent driving own car when tank is completely empty
        if (v.kind == VehicleKind.CAR && _carFuelPercent.value <= 0 && throttle > 0.05f) {
            throttle = 0f
            autoTarget = null
            status = "Yakıt bitti! Yakıt doldur."
        }

        // Auto-drive toward chosen venue roadside drop-off and auto-park
        if (autoTarget != null) {
            if (kotlin.math.abs(driveThrottleInput) > 0.25f || kotlin.math.abs(driveSteerInput) > 0.25f) {
                autoTarget = null
                status = "Manuel sürüş"
            } else {
                val parkX = autoTarget.x
                val parkZ = when {
                    autoTarget == DistrictVenue.PIER -> 10.2f
                    autoTarget.z >= 13f -> 9.6f
                    autoTarget.z <= -13f -> -10.8f
                    else -> -10.8f
                }
                val dx = parkX - v.x
                val dz = parkZ - v.z
                val dist = hypot(dx, dz)
                if (dist < 1.8f) {
                    v.currentSpeed = 0f
                    v.braking = true
                    _activeVehicleSession.value = session.copy(
                        autoDriveTarget = null,
                        speedDisplay = 0,
                        statusText = "${autoTarget.title} önünde park edildi"
                    )
                    showToast("${autoTarget.title} önüne otomatik park edildi!", "#4F6F61")
                    exitVehicle()
                    return
                }
                val desiredAngle = atan2(dx, dz)
                val angleDiff = normalizeAngleRad(desiredAngle - v.headingRad)
                steer = (angleDiff * 1.9f).coerceIn(-1f, 1f)
                throttle = if (dist < 6f) 0.42f else 0.85f
                status = "${autoTarget.title} • ${dist.toInt()} m"
            }
        }

        // Smooth acceleration, engine drag & braking physics
        val maxFwd = if (v.kind == VehicleKind.CAR) {
            (ownSpec.topSpeedKmh / 6.2f).coerceIn(10f, 19f) * traffic.speedMultiplier
        } else {
            13.5f * traffic.speedMultiplier
        }
        val maxRev = -4.8f
        val accelRate = 8.2f
        val brakeRate = 15.0f
        var speed = v.currentSpeed
        v.braking = false

        when {
            throttle > 0.05f -> {
                if (speed < 0f) {
                    speed = (speed + brakeRate * rawDt).coerceAtMost(0f)
                    v.braking = true
                } else {
                    speed = (speed + accelRate * throttle * rawDt).coerceAtMost(maxFwd)
                }
            }
            throttle < -0.05f -> {
                if (speed > 0.35f) {
                    speed = (speed - brakeRate * rawDt).coerceAtLeast(0f)
                    v.braking = true
                } else {
                    speed = (speed + accelRate * throttle * 0.7f * rawDt).coerceAtLeast(maxRev)
                    v.braking = true
                }
            }
            else -> {
                val drag = 4.6f * rawDt
                speed = when {
                    speed > drag -> speed - drag
                    speed < -drag -> speed + drag
                    else -> 0f
                }
            }
        }

        // Velocity-scaled steering + optional gentle lane assist
        val speedFactor = (kotlin.math.abs(speed) / 4.2f).coerceIn(0f, 1f)
        val turnDir = if (speed >= -0.1f) 1f else -1f
        val turnRate = 2.05f
        if (kotlin.math.abs(steer) > 0.05f && kotlin.math.abs(speed) > 0.15f) {
            v.headingRad = normalizeAngleRad(v.headingRad - steer * turnRate * speedFactor * turnDir * rawDt)
        } else if (session.laneAssist && kotlin.math.abs(speed) > 1.2f && autoTarget == null) {
            val step = (kotlin.math.PI * 0.5).toFloat()
            val nearest = kotlin.math.round(v.headingRad / step) * step
            val diff = normalizeAngleRad(nearest - v.headingRad)
            if (kotlin.math.abs(diff) < 0.42f) {
                v.headingRad = normalizeAngleRad(v.headingRad + diff * rawDt * 2.2f)
            }
        }
        v.steerAngleDeg = -steer * 28f
        v.pitchDeg = when {
            v.braking && speed > 0.4f -> -1.8f
            throttle > 0.4f -> 1.2f
            else -> 0f
        }
        v.rollDeg = steer * speedFactor * 2.4f

        // Pedestrian / Street Cat proximity safety guard
        var pedWarn = false
        val fwdX = kotlin.math.sin(v.headingRad)
        val fwdZ = kotlin.math.cos(v.headingRad)
        for (npc in _liveNpcs.value) {
            val dx = npc.posX - v.x
            val dz = npc.posZ - v.z
            val proj = dx * fwdX + dz * fwdZ
            val lat = kotlin.math.abs(dx * fwdZ - dz * fwdX)
            if (proj in 0.4f..4.0f && lat < 1.35f) {
                pedWarn = true
                break
            }
        }
        if (!pedWarn) {
            for (cat in _liveCats.value) {
                val dx = cat.posX - v.x
                val dz = cat.posZ - v.z
                val proj = dx * fwdX + dz * fwdZ
                val lat = kotlin.math.abs(dx * fwdZ - dz * fwdX)
                if (proj in 0.4f..3.6f && lat < 1.1f) {
                    pedWarn = true
                    break
                }
            }
        }
        if (pedWarn && speed > 2.2f) {
            speed = (speed - brakeRate * 0.85f * rawDt).coerceAtLeast(0f)
            v.braking = true
            if (nowMs - lastAutoHornMs > 3200L) {
                lastAutoHornMs = nowMs
                VehicleAudioPlayer.playCarHorn()
            }
        }

        // Propose next position with strict house, venue & shoreline collision guard
        val nextX = (v.x + fwdX * speed * rawDt).coerceIn(-56f, 56f)
        val nextZ = (v.z + fwdZ * speed * rawDt).coerceIn(-34f, 19.6f)
        val blocked = isVehicleBlockedByStructure(nextX, nextZ, v) || nextZ >= 19.5f
        if (!blocked) {
            val stepDist = hypot(nextX - v.x, nextZ - v.z)
            if (v.kind == VehicleKind.TAXI) taxiDistanceAccum += stepDist
            if (v.kind == VehicleKind.CAR && stepDist > 0f) {
                carDistanceSinceSave += stepDist
                if (carDistanceSinceSave >= 18f) {
                    val prevFuel = _carFuelPercent.value
                    _carFuelPercent.value = TransitCalculator.computeFuelAfterTrip(prevFuel, carDistanceSinceSave * 2.5f, ownSpec)
                    _carMaintenancePercent.value = TransitCalculator.computeMaintenanceAfterTrip(_carMaintenancePercent.value, carDistanceSinceSave * 1.4f, ownSpec)
                    carDistanceSinceSave = 0f
                    if (prevFuel > 20 && _carFuelPercent.value <= 20) {
                        showToast("Yakıt azalıyor (%${_carFuelPercent.value})! Yakıt doldurmayı unutma.", "#A84A35")
                    }
                    persistVehicleStats()
                }
            }
            v.x = nextX
            v.z = nextZ
            v.currentSpeed = speed
        } else {
            v.currentSpeed = 0f
            v.braking = true
        }

        // Keep player seated inside vehicle & smoothly follow with camera
        _playerX.value = v.x
        _playerZ.value = v.z
        _playerFacing.value = v.headingRad
        if (kotlin.math.abs(speed) > 0.35f) {
            val desiredCamYaw = v.headingRad + kotlin.math.PI.toFloat()
            val camDiff = normalizeAngleRad(desiredCamYaw - _cameraYaw.value)
            _cameraYaw.value += camDiff * (rawDt * 3.0f).coerceAtMost(0.45f)
        }

        val kmh = (kotlin.math.abs(v.currentSpeed) * 5.2f).toInt()
        val fare = if (v.kind == VehicleKind.TAXI) TransitCalculator.computeTaxiFare(taxiDistanceAccum, traffic) else 0L
        _activeVehicleSession.value = session.copy(
            speedDisplay = kmh,
            autoDriveTarget = autoTarget,
            nearCollisionWarning = blocked,
            pedestrianWarning = pedWarn,
            fuelPercent = _carFuelPercent.value,
            maintenancePercent = _carMaintenancePercent.value,
            trafficDensity = traffic,
            statusText = when {
                v.kind == VehicleKind.CAR && _carFuelPercent.value <= 0 -> "Yakıt bitti! Yakıt doldur."
                pedWarn -> "Yaya / kedi için yavaşlandı"
                blocked -> "Bina / ev koruma sınırı"
                else -> status
            },
            taxiMeterFare = fare
        )
    }

    private fun stepFerrySession(v: VehicleState, session: ActiveVehicleSession, rawDt: Float) {
        val route = session.ferryRoute ?: FerryRoute.KARAKOY
        val phase = session.ferryPhase ?: FerryPhase.BOARDING
        ferryPhaseElapsed += rawDt

        // Periodic gentle seagull ambience over Marmara Sea
        ferrySeagullCooldown -= rawDt
        if (ferrySeagullCooldown <= 0f) {
            ferrySeagullCooldown = 7.5f
            if (phase == FerryPhase.SAILING || phase == FerryPhase.RETURN_SAILING) {
                VehicleAudioPlayer.playSeagullCry()
            }
        }

        val dockX = 0.0f
        val dockZ = 30.8f
        val destX = route.targetX
        val destZ = route.targetZ

        var nextPhase = phase
        var progress = session.ferryProgress
        var status = session.statusText

        when (phase) {
            FerryPhase.BOARDING -> {
                v.rampOpen = (v.rampOpen + rawDt * 1.4f).coerceAtMost(1f)
                v.currentSpeed = 0f
                v.x = dockX
                v.z = dockZ
                progress = 0f
                status = "Rampa açık · ${route.destinationPier} için hazır"
                if (ferryPhaseElapsed >= 4.2f) {
                    nextPhase = FerryPhase.DEPARTING
                    ferryPhaseElapsed = 0f
                    VehicleAudioPlayer.playFerryHorn()
                }
            }
            FerryPhase.DEPARTING -> {
                v.rampOpen = (v.rampOpen - rawDt * 1.6f).coerceAtLeast(0f)
                v.currentSpeed = (v.currentSpeed + rawDt * 2.2f).coerceAtMost(3.2f)
                val t = (ferryPhaseElapsed / 3.0f).coerceIn(0f, 1f)
                v.z = dockZ + t * 4.5f
                v.headingRad = atan2(destX - dockX, destZ - dockZ)
                progress = t * 0.14f
                status = "Kadıköy–Moda İskelesi'nden ayrılıyor"
                if (t >= 1f) {
                    nextPhase = FerryPhase.SAILING
                    ferryPhaseElapsed = 0f
                }
            }
            FerryPhase.SAILING -> {
                val sailDur = (route.voyageDurationSec * 0.65f).coerceAtLeast(10f)
                val t = (ferryPhaseElapsed / sailDur).coerceIn(0f, 1f)
                val startZ = dockZ + 4.5f
                val endZ = destZ - 4.0f
                val arcMag = when (route) {
                    FerryRoute.KARAKOY -> -3.8f
                    FerryRoute.BESIKTAS -> 3.5f
                    FerryRoute.USKUDAR -> 2.2f
                    FerryRoute.EMINONU -> -4.5f
                    FerryRoute.ADALAR -> 4.8f
                }
                val arc = kotlin.math.sin(t * kotlin.math.PI.toFloat()) * arcMag
                val tx = dockX + (destX - dockX) * t + arc
                val tz = startZ + (endZ - startZ) * t
                v.headingRad = atan2(tx - v.x, tz - v.z)
                v.x = tx
                v.z = tz
                v.currentSpeed = 5.4f
                progress = 0.14f + t * 0.72f
                status = "Marmara'da seyirde · ${route.label} yönü"
                if (t >= 1f) {
                    nextPhase = FerryPhase.ARRIVING
                    ferryPhaseElapsed = 0f
                    VehicleAudioPlayer.playFerryHorn()
                }
            }
            FerryPhase.ARRIVING -> {
                val t = (ferryPhaseElapsed / 3.2f).coerceIn(0f, 1f)
                val ease = 1f - (1f - t) * (1f - t)
                v.x = destX
                v.z = (destZ - 4.0f) + ease * 4.0f
                v.currentSpeed = (1f - t) * 4.0f
                v.rampOpen = if (t > 0.65f) ((t - 0.65f) / 0.35f).coerceIn(0f, 1f) else 0f
                progress = 0.86f + t * 0.14f
                status = "${route.destinationPier} yaklaşıyor..."
                if (t >= 1f) {
                    nextPhase = FerryPhase.DOCKED_REMOTE
                    ferryPhaseElapsed = 0f
                    val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                    if (profile != null) {
                        val (bonusInsp, bonusRep, bonusFun) = when (route) {
                            FerryRoute.USKUDAR -> Triple(24, 12, 10)
                            FerryRoute.EMINONU -> Triple(22, 16, 8)
                            FerryRoute.ADALAR -> Triple(35, 10, 24)
                            FerryRoute.BESIKTAS -> Triple(20, 14, 12)
                            FerryRoute.KARAKOY -> Triple(18, 8, 14)
                        }
                        viewModelScope.launch {
                            repository.updateProfileFields(
                                currentUserId,
                                mapOf(
                                    "inspiration" to (profile.inspiration + bonusInsp).coerceAtMost(100),
                                    "reputation" to (profile.reputation + bonusRep),
                                    "funNeed" to (profile.funNeed + bonusFun).coerceAtMost(100)
                                )
                            )
                        }
                    }
                    showToast("${route.destinationPier}'ne yanaşıldı! (${route.perkDescription})", "#2F6E7E")
                }
            }
            FerryPhase.DOCKED_REMOTE -> {
                v.x = destX
                v.z = destZ
                v.currentSpeed = 0f
                v.rampOpen = 1f
                progress = 1f
                status = "${route.destinationPier} · Dönüşe hazır"
            }
            FerryPhase.RETURN_SAILING -> {
                v.rampOpen = (v.rampOpen - rawDt * 1.6f).coerceAtLeast(0f)
                val sailDur = (route.voyageDurationSec * 0.6f).coerceAtLeast(10f)
                val t = (ferryPhaseElapsed / sailDur).coerceIn(0f, 1f)
                val arcMag = when (route) {
                    FerryRoute.KARAKOY -> 3.8f
                    FerryRoute.BESIKTAS -> -3.5f
                    FerryRoute.USKUDAR -> -2.2f
                    FerryRoute.EMINONU -> 4.5f
                    FerryRoute.ADALAR -> -4.8f
                }
                val arc = kotlin.math.sin(t * kotlin.math.PI.toFloat()) * arcMag
                val tx = destX + (dockX - destX) * t + arc
                val tz = destZ + (dockZ - destZ) * t
                v.headingRad = atan2(tx - v.x, tz - v.z)
                v.x = tx
                v.z = tz
                v.currentSpeed = 5.4f
                progress = 1f - t
                status = "Kadıköy–Moda İskelesi'ne dönülüyor"
                if (t >= 1f) {
                    nextPhase = FerryPhase.BOARDING
                    ferryPhaseElapsed = 0f
                    v.x = dockX
                    v.z = dockZ
                    v.currentSpeed = 0f
                    v.rampOpen = 1f
                    VehicleAudioPlayer.playFerryHorn()
                    showToast("Kadıköy–Moda İskelesi'ne döndün!", "#2F6E7E")
                }
            }
        }

        // Keep player seated cleanly on either the open bow bench or the saloon window bench
        updateFerryPlayerSeat(v, session.ferrySeatArea)

        val knots = (v.currentSpeed * 2.4f).toInt()
        _activeVehicleSession.value = session.copy(
            speedDisplay = knots,
            ferryPhase = nextPhase,
            ferryProgress = progress,
            statusText = status
        )
    }

    private fun stepTrainSession(v: VehicleState, session: ActiveVehicleSession, rawDt: Float) {
        val route = session.trainRoute ?: InternationalTrainRoute.SOFIA_BUCHAREST
        val phase = session.trainPhase ?: TrainPhase.AT_TERMINAL
        trainPhaseElapsed += rawDt

        val eastBound = route == InternationalTrainRoute.TBILISI_BAKU
        val dirSign = if (eastBound) 1f else -1f
        val istTrackZ = -37.8f
        val foreignTrackZ = -66.2f

        var nextPhase = phase
        var progress = session.trainProgress
        var status = session.statusText
        var stamped = session.borderStamped

        when (phase) {
            TrainPhase.AT_TERMINAL -> {
                v.x = 0f
                v.z = istTrackZ
                v.headingRad = if (eastBound) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 0f
                v.bobOffset = 0f
                progress = 0f
                status = "${route.departureTerminal} · Hareket bekleniyor"
                if (trainPhaseElapsed >= 4.0f) {
                    nextPhase = TrainPhase.DEPARTING_ISTANBUL
                    trainPhaseElapsed = 0f
                    VehicleAudioPlayer.playTrainWhistle()
                }
            }
            TrainPhase.DEPARTING_ISTANBUL -> {
                val t = (trainPhaseElapsed / 3.0f).coerceIn(0f, 1f)
                v.x = dirSign * (t * 28f)
                v.z = istTrackZ
                v.headingRad = if (eastBound) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 6.5f + t * 5.0f
                v.bobOffset = kotlin.math.sin(trainPhaseElapsed * 16f) * 0.015f
                progress = t * 0.16f
                status = "${route.departureTerminal}'ndan yola çıkıldı"
                if (t >= 1f) {
                    nextPhase = TrainPhase.CROSSING_BORDERS
                    trainPhaseElapsed = 0f
                }
            }
            TrainPhase.CROSSING_BORDERS -> {
                val dur = (route.voyageDurationSec * 0.55f).coerceAtLeast(8.5f)
                val t = (trainPhaseElapsed / dur).coerceIn(0f, 1f)
                v.x = dirSign * (28f + t * 34f)
                v.z = istTrackZ + t * (foreignTrackZ - istTrackZ)
                v.headingRad = if (eastBound) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 14.0f
                v.bobOffset = kotlin.math.sin(trainPhaseElapsed * 20f) * 0.02f
                progress = 0.16f + t * 0.68f
                if (!stamped && t >= 0.5f) {
                    stamped = true
                    VehicleAudioPlayer.playPassportStamp()
                    showToast("${route.countryCodes} sınır kapısı geçildi! Pasaport damgalandı.", "#C99A4E")
                }
                status = if (!stamped) "Sınır hattında ilerliyor · ${route.cityTitle}" else "${route.countryLabel} topraklarında · ${route.writingMultiplierLabel}"
                if (t >= 1f) {
                    nextPhase = TrainPhase.ARRIVING_FOREIGN
                    trainPhaseElapsed = 0f
                    v.x = -dirSign * 26f
                    v.z = foreignTrackZ
                    VehicleAudioPlayer.playTrainWhistle()
                }
            }
            TrainPhase.ARRIVING_FOREIGN -> {
                val t = (trainPhaseElapsed / 3.0f).coerceIn(0f, 1f)
                val ease = 1f - (1f - t) * (1f - t)
                v.x = -dirSign * 26f * (1f - ease)
                v.z = foreignTrackZ
                v.headingRad = if (eastBound) (kotlin.math.PI * 0.5).toFloat() else -(kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = (1f - t) * 11.0f
                v.bobOffset = 0f
                progress = 0.84f + t * 0.16f
                status = "${route.destinationStation} peronuna yanaşıyor..."
                if (t >= 1f) {
                    nextPhase = TrainPhase.DOCKED_FOREIGN
                    trainPhaseElapsed = 0f
                    val profile = (profileState.value as? ProfileUiState.Ready)?.profile
                    if (profile != null) {
                        val visited = profile.visitedCountryList().toMutableSet()
                        val isNew = visited.add(route.name)
                        viewModelScope.launch {
                            repository.updateProfileFields(
                                currentUserId,
                                mapOf(
                                    "visitedCountries" to visited.joinToString(","),
                                    "inspiration" to (profile.inspiration + if (isNew) 28 else 18).coerceAtMost(100),
                                    "reputation" to (profile.reputation + if (isNew) 14 else 6)
                                )
                            )
                        }
                    }
                    showToast("${route.destinationStation} garına varıldı! Perona inebilir veya şehir aktivitelerine katılabilirsin.", "#2F6E7E")
                }
            }
            TrainPhase.DOCKED_FOREIGN -> {
                v.x = 0f
                v.z = foreignTrackZ
                v.headingRad = (kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 0f
                v.bobOffset = 0f
                progress = 1f
                status = "${route.destinationStation} · Keşfe veya dönüşe hazır"
            }
            TrainPhase.RETURNING_ISTANBUL -> {
                val dur = (route.voyageDurationSec * 0.45f).coerceAtLeast(7f)
                val t = (trainPhaseElapsed / dur).coerceIn(0f, 1f)
                v.x = -dirSign * (t * 28f)
                v.z = foreignTrackZ + t * (istTrackZ - foreignTrackZ)
                v.headingRad = if (eastBound) -(kotlin.math.PI * 0.5).toFloat() else (kotlin.math.PI * 0.5).toFloat()
                v.currentSpeed = 13.5f
                v.bobOffset = kotlin.math.sin(trainPhaseElapsed * 18f) * 0.018f
                progress = 1f - t
                status = "İstanbul · Haydarpaşa & Sirkeci Garı'na dönülüyor"
                if (t >= 1f) {
                    nextPhase = TrainPhase.AT_TERMINAL
                    trainPhaseElapsed = 0f
                    v.x = 0f
                    v.z = istTrackZ
                    v.headingRad = (kotlin.math.PI * 0.5).toFloat()
                    v.currentSpeed = 0f
                    v.bobOffset = 0f
                    VehicleAudioPlayer.playTrainWhistle()
                    showToast("İstanbul Garı'na hoş geldin!", "#2F6E7E")
                }
            }
        }

        updateTrainPlayerSeat(v, session.trainCarArea)

        val kmh = (v.currentSpeed * 8.5f).toInt()
        _activeVehicleSession.value = session.copy(
            speedDisplay = kmh,
            trainPhase = nextPhase,
            trainProgress = progress,
            borderStamped = stamped,
            statusText = status
        )
    }

    // --- Villa Pool, Prenup Agreement, Courthouse, Hospital, Pharmacy, Cinema & Visual Novel ---

    private fun defaultSpouseWealthFor(spouseUid: String, spouseName: String): Long {
        return when {
            spouseUid.contains("defne", ignoreCase = true) || spouseName.contains("Defne", ignoreCase = true) -> 34_000L
            spouseUid.contains("mert", ignoreCase = true) || spouseName.contains("Mert", ignoreCase = true) -> 42_500L
            spouseUid.contains("zeynep", ignoreCase = true) || spouseName.contains("Zeynep", ignoreCase = true) -> 29_500L
            spouseUid.contains("emre", ignoreCase = true) || spouseName.contains("Emre", ignoreCase = true) -> 37_000L
            spouseUid.contains("caner", ignoreCase = true) || spouseName.contains("Caner", ignoreCase = true) -> 48_000L
            else -> 32_000L
        }
    }

    fun swimInPool() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.homeTier < 4) {
            showToast("Yüzme havuzu için evini En az Havuzlu Modern Villa'ya yükselt!", "#2F6E7E")
            return
        }
        _worldTapTarget.value = null
        _playerX.value = POOL_CENTER_X
        _playerZ.value = POOL_CENTER_Z
        _activeActionLabel.value = "Havuzda yüzüyor"
        actionResetMs = System.currentTimeMillis() + 3000L
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "hygiene" to (profile.hygiene + 35).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 34).coerceAtMost(100),
                    "energy" to (profile.energy + 12).coerceAtMost(100)
                )
            )
            showToast("Villa havuzunda yüzüp serinledin! +35 Hijyen, +34 Eğlence", "#2F6E7E")
        }
    }

    fun signPrenupAgreement() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.spouseName.isBlank()) {
            showToast("Mal Ayrılığı Sözleşmesi için önce bir evlilik yapmış olmalısın.", "#A84A35")
            return
        }
        if (profile.prenupSigned) {
            showToast("Mal Ayrılığı Sözleşmesi zaten yürürlükte ✓", "#4F6F61")
            return
        }
        val notaryFee = if (profile.careerEnum() == SimCareer.JUDGE) 0L else 650L
        if (profile.money < notaryFee) {
            showToast("Noter onay harcı için $notaryFee ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            val currentSpouseMoney = if (profile.spouseMoney > 0L) profile.spouseMoney else defaultSpouseWealthFor(profile.spouseUid, profile.spouseName)
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "prenupSigned" to true,
                    "spouseMoney" to currentSpouseMoney,
                    "money" to (profile.money - notaryFee)
                )
            )
            showToast("Mal Ayrılığı Sözleşmesi imzalandı! Mal varlıkların güvende.", "#4F6F61")
        }
    }

    private fun resolveCourthouseRole(profile: PlayerProfile, courtCase: CourtCase): CourthouseRole = when {
        profile.careerEnum() == SimCareer.JUDGE -> CourthouseRole.HAKIM
        courtCase.isPersonalPlayerCase -> CourthouseRole.DAVACI
        else -> CourthouseRole.DANISMAN
    }

    private fun buildCourthouseSession(
        profile: PlayerProfile,
        docket: List<CourtCase>,
        targetCase: CourtCase
    ): CourthouseSessionState {
        val role = resolveCourthouseRole(profile, targetCase)
        return CourthouseSessionState(
            docketCases = docket,
            currentCase = targetCase,
            role = role,
            trialStage = TrialStage.DOCKET_OPENING,
            activeSpeakerName = targetCase.plaintiff,
            casesSolved = _solvedCasesCount.value,
            judgePoints = _judgePoints.value,
            appealsAffirmed = _appealsAffirmed.value,
            appealsOverturned = _appealsOverturned.value,
            scheduledDay = _simDay.value,
            scheduledTimeLabel = targetCase.scheduledTimeLabel,
            minutesArchive = _courtMinutesArchive.value
        )
    }

    fun openCourthouse() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: PlayerProfile()
        val docket = buildDynamicCourtCases(
            profile = profile,
            manuscripts = manuscripts.value,
            ownedRealEstate = _ownedRealEstate.value,
            ownedBusinesses = _ownedBusinesses.value,
            simDay = _simDay.value
        )
        val existingId = _courthouseSession.value?.currentCase?.id
        val activeCase = docket.firstOrNull { it.id == existingId }
            ?: docket[_solvedCasesCount.value % docket.size]
        _courthouseSession.value = buildCourthouseSession(profile, docket, activeCase)
        _activePanel.value = ActivePanel.COURTHOUSE
    }

    fun selectCourtCase(caseId: String) {
        val session = _courthouseSession.value ?: return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: PlayerProfile()
        val target = session.docketCases.firstOrNull { it.id == caseId } ?: return
        _courthouseSession.value = buildCourthouseSession(profile, session.docketCases, target)
    }

    fun advanceTrialStage(stage: TrialStage) {
        val session = _courthouseSession.value ?: return
        val speaker = when (stage) {
            TrialStage.DOCKET_OPENING -> session.currentCase.plaintiff
            TrialStage.EVIDENCE_EXAM -> "Bilirkişi & Zabıt"
            TrialStage.WITNESS_EXAM -> session.currentCase.witnesses.firstOrNull()?.name ?: session.currentCase.defendant
            TrialStage.VERDICT -> if (session.role == CourthouseRole.HAKIM) "Hakim Kürsüsü" else "Mahkeme Heyeti"
        }
        _courthouseSession.value = session.copy(
            trialStage = stage,
            activeSpeakerName = speaker
        )
    }

    fun inspectCourtEvidence(evidenceId: String) {
        val session = _courthouseSession.value ?: return
        if (session.selectedChoice != null) return
        val ev = session.currentCase.evidenceItems.firstOrNull { it.id == evidenceId } ?: return
        val updatedIds = session.inspectedEvidenceIds + evidenceId
        _courthouseSession.value = session.copy(
            inspectedEvidenceIds = updatedIds,
            activeSpeakerName = ev.documentType,
            lastTestimonyReply = ev.inspectionNote
        )
        if (ev.isContradiction && !session.inspectedEvidenceIds.contains(evidenceId)) {
            showToast("Delilde çelişki yakalandı! (+${ev.weightPoints} hazırlık puanı)", "#C99A4E")
        }
    }

    fun askWitnessQuestion(witnessName: String, question: WitnessQuestion) {
        val session = _courthouseSession.value ?: return
        if (session.selectedChoice != null) return
        val updatedIds = session.askedQuestionIds + question.id
        _courthouseSession.value = session.copy(
            askedQuestionIds = updatedIds,
            activeSpeakerName = witnessName,
            lastTestimonyReply = "“${question.answer}”"
        )
        if (question.isBreakthrough && !session.askedQuestionIds.contains(question.id)) {
            showToast("$witnessName kritik ifade verdi!", "#2F6E7E")
        }
    }

    fun hireCourtLawyer() {
        val session = _courthouseSession.value ?: return
        if (session.lawyerHired || session.selectedChoice != null) return
        if (session.role == CourthouseRole.HAKIM) {
            showToast("Hakim kürsüsünde avukat tutmana gerek yok.", "#8C6B32")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = session.currentCase.lawyerRetainerCost
        if (profile.money < cost) {
            showToast("Avukat vekalet ücreti için $cost ₺ gerekli.", "#A84A35")
            return
        }
        _courthouseSession.value = session.copy(
            lawyerHired = true,
            activeSpeakerName = "Av. Selim Erdem",
            lastTestimonyReply = "Av. Selim Erdem dosyaya dahil oldu (+20 Hazırlık Puanı ve %25 ek tazminat güvencesi)."
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money - cost))
            )
            showToast("Av. Selim Erdem vekaleti üstlendi (-$cost ₺)", "#2F6E7E")
        }
    }

    fun submitCourtVerdict(choice: CourtCaseChoice) {
        val session = _courthouseSession.value ?: return
        if (session.selectedChoice != null) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return

        VehicleAudioPlayer.playGavelStrike()

        val appellateOutcome = when {
            choice.isFairVerdict && session.preparationScore >= 45 -> AppellateOutcome.ONANDI
            choice.isFairVerdict -> AppellateOutcome.KESINLESTI
            else -> AppellateOutcome.BOZULDU
        }
        val roleMultiplier = when (session.role) {
            CourthouseRole.HAKIM -> 1.0f
            CourthouseRole.DAVACI -> if (session.lawyerHired) 1.15f else 0.90f
            CourthouseRole.DAVALI -> if (session.lawyerHired) 1.05f else 0.80f
            CourthouseRole.DANISMAN -> if (session.lawyerHired) 0.72f else 0.58f
        }
        val appealMultiplier = when (appellateOutcome) {
            AppellateOutcome.ONANDI -> 1.18f
            AppellateOutcome.KESINLESTI -> 1.0f
            AppellateOutcome.BOZULDU -> 0.45f
        }
        val prepBonus = 1f + (session.preparationScore / 250f)
        val reward = (choice.rewardMoney * roleMultiplier * appealMultiplier * prepBonus)
            .toLong()
            .coerceAtLeast(250L)

        val repDelta = when (appellateOutcome) {
            AppellateOutcome.ONANDI -> choice.reputationDelta + 5
            AppellateOutcome.KESINLESTI -> choice.reputationDelta
            AppellateOutcome.BOZULDU -> -6
        }
        val earnedJudgePoints = when {
            appellateOutcome == AppellateOutcome.ONANDI -> 22 + session.discoveredContradictions * 4
            appellateOutcome == AppellateOutcome.KESINLESTI -> 12
            else -> 2
        }

        val nextSolved = _solvedCasesCount.value + 1
        val nextJudgePoints = _judgePoints.value + earnedJudgePoints
        val nextAffirmed = _appealsAffirmed.value + if (appellateOutcome != AppellateOutcome.BOZULDU) 1 else 0
        val nextOverturned = _appealsOverturned.value + if (appellateOutcome == AppellateOutcome.BOZULDU) 1 else 0

        _solvedCasesCount.value = nextSolved
        _judgePoints.value = nextJudgePoints
        _appealsAffirmed.value = nextAffirmed
        _appealsOverturned.value = nextOverturned

        val minutesEntry = CourtMinutesEntry(
            docketNumber = session.currentCase.docketNumber,
            caseTitle = session.currentCase.title,
            courtDivision = session.currentCase.courtDivision,
            roleLabel = session.role.label,
            verdictLabel = choice.label,
            legalBasis = choice.legalBasis.ifBlank { session.currentCase.lawReference },
            appellateOutcome = appellateOutcome,
            netMoneyDelta = reward,
            reputationDelta = repDelta,
            simDay = _simDay.value
        )
        val updatedArchive = (listOf(minutesEntry) + _courtMinutesArchive.value).take(12)
        _courtMinutesArchive.value = updatedArchive

        if (choice.worldIncomeDelta > 0L && appellateOutcome != AppellateOutcome.BOZULDU) {
            _pendingBulkIncome.value += choice.worldIncomeDelta
        }

        val worldDeltaNote = if (choice.worldIncomeDelta > 0L && appellateOutcome != AppellateOutcome.BOZULDU) {
            " · +${choice.worldIncomeDelta} ₺ pasif gelir kasasına işlendi"
        } else ""
        val feedbackText = "${choice.outcomeNote} [${appellateOutcome.label}: +$reward ₺ · ${if (repDelta >= 0) "+$repDelta" else "$repDelta"} İtibar$worldDeltaNote]"

        _courthouseSession.value = session.copy(
            trialStage = TrialStage.VERDICT,
            selectedChoice = choice,
            lastAppellateOutcome = appellateOutcome,
            casesSolved = nextSolved,
            judgePoints = nextJudgePoints,
            appealsAffirmed = nextAffirmed,
            appealsOverturned = nextOverturned,
            verdictFeedback = feedbackText,
            minutesArchive = updatedArchive
        )

        val previousRank = JudicialRank.forPoints(nextJudgePoints - earnedJudgePoints)
        val newRank = JudicialRank.forPoints(nextJudgePoints)

        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + reward),
                    "reputation" to (profile.reputation + repDelta).coerceAtLeast(0),
                    "workProgress" to (profile.workProgress + 28).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 12).coerceAtMost(100)
                )
            )
            if (newRank != previousRank && session.role == CourthouseRole.HAKIM) {
                showToast("Kürsü Terfisi: ${newRank.title}! ⚖️", "#8C6B32")
            } else {
                showToast(
                    "${appellateOutcome.label} · +$reward ₺ duruşma zaptına işlendi",
                    if (appellateOutcome == AppellateOutcome.BOZULDU) "#C83E3B" else "#4F6F61"
                )
            }
        }
    }

    fun nextCourtCase() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: PlayerProfile()
        val docket = buildDynamicCourtCases(
            profile = profile,
            manuscripts = manuscripts.value,
            ownedRealEstate = _ownedRealEstate.value,
            ownedBusinesses = _ownedBusinesses.value,
            simDay = _simDay.value
        )
        val currentId = _courthouseSession.value?.currentCase?.id
        val currentIdx = docket.indexOfFirst { it.id == currentId }
        val nextCase = if (currentIdx >= 0) docket[(currentIdx + 1) % docket.size] else docket[_solvedCasesCount.value % docket.size]
        _courthouseSession.value = buildCourthouseSession(profile, docket, nextCase)
    }

    fun treatAtHospital(isPremium: Boolean) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = if (isPremium) 420L else 160L
        if (profile.money < cost) {
            showToast("Muayene ücreti için $cost ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            val updates = if (isPremium) {
                mapOf(
                    "money" to (profile.money - cost),
                    "energy" to 100,
                    "hunger" to 100,
                    "hygiene" to 100
                )
            } else {
                mapOf(
                    "money" to (profile.money - cost),
                    "energy" to (profile.energy + 48).coerceAtMost(100),
                    "hygiene" to (profile.hygiene + 30).coerceAtMost(100)
                )
            }
            repository.updateProfileFields(currentUserId, updates)
            showToast(
                if (isPremium) "VIP Check-Up tamamlandı! Tüm temel değerler yenilendi." else "Doktor muayenesi tamam! +48 Enerji, +30 Hijyen",
                "#4F6F61"
            )
        }
    }

    fun buyPharmacyItem(itemId: String) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        when (itemId) {
            "vitamin" -> {
                if (profile.money < 110L) { showToast("Multivitamin için 110 ₺ gerekli.", "#A84A35"); return }
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money - 110L),
                            "energy" to (profile.energy + 34).coerceAtMost(100),
                            "inspiration" to (profile.inspiration + 18).coerceAtMost(100)
                        )
                    )
                    showToast("Vitamin kompleksi alındı! +34 Enerji, +18 İlham", "#2E8B57")
                }
            }
            "hygiene_kit" -> {
                if (profile.money < 95L) { showToast("Bakım seti için 95 ₺ gerekli.", "#A84A35"); return }
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money - 95L),
                            "hygiene" to 100
                        )
                    )
                    showToast("Eczane hijyen & kolonya setiyle tertemiz oldun!", "#2E8B57")
                }
            }
            else -> {
                if (profile.money < 145L) { showToast("Şifa kürü için 145 ₺ gerekli.", "#A84A35"); return }
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf(
                            "money" to (profile.money - 145L),
                            "energy" to (profile.energy + 45).coerceAtMost(100),
                            "hunger" to (profile.hunger + 16).coerceAtMost(100)
                        )
                    )
                    showToast("Enerji & bağışıklık şurubu alındı! +45 Enerji", "#2E8B57")
                }
            }
        }
    }

    fun watchCinemaMovie(title: String, genreLabel: String, buyPopcorn: Boolean) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = 150L + if (buyPopcorn) 65L else 0L
        if (profile.money < cost) {
            showToast("Sinema bileti için $cost ₺ gerekli.", "#A84A35")
            return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - cost),
                    "funNeed" to 100,
                    "inspiration" to (profile.inspiration + 28).coerceAtMost(100),
                    "socialNeed" to (profile.socialNeed + 16).coerceAtMost(100),
                    "hunger" to if (buyPopcorn) (profile.hunger + 24).coerceAtMost(100) else profile.hunger
                )
            )
            val snackMsg = if (buyPopcorn) " & patlamış mısır" else ""
            showToast("“$title” ($genreLabel)$snackMsg harikaydı! +Eğlence, +28 İlham", "#8F2438")
        }
    }

    fun openVisualNovel() {
        _activePanel.value = ActivePanel.VISUAL_NOVEL
    }

    fun selectVnStory(storyId: String) {
        val story = VISUAL_NOVEL_STORIES.firstOrNull { it.id == storyId } ?: return
        _visualNovelState.value = _visualNovelState.value.copy(
            selectedStoryId = story.id,
            currentNodeId = story.startNodeId
        )
    }

    fun chooseVnOption(choice: VnChoice) {
        val state = _visualNovelState.value
        val story = VISUAL_NOVEL_STORIES.firstOrNull { it.id == state.selectedStoryId } ?: return
        val nextNode = story.nodes[choice.nextNodeId]
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        val earnedRep = if (nextNode?.isEnding == true) 10 else 0
        val completed = if (nextNode?.isEnding == true) state.completedStories + story.id else state.completedStories

        _visualNovelState.value = state.copy(
            currentNodeId = choice.nextNodeId,
            completedStories = completed
        )

        if (profile != null && (choice.inspirationDelta != 0 || choice.romanceDelta != 0 || earnedRep != 0)) {
            viewModelScope.launch {
                repository.updateProfileFields(
                    currentUserId,
                    mapOf(
                        "inspiration" to (profile.inspiration + choice.inspirationDelta).coerceIn(0, 100),
                        "funNeed" to (profile.funNeed + 12).coerceAtMost(100),
                        "reputation" to (profile.reputation + earnedRep)
                    )
                )
                if (nextNode?.isEnding == true) {
                    showToast("“${story.title}” bölümü tamamlandı! +10 İtibar", "#C99A4E")
                }
            }
        }
    }

    fun resetVnStory() {
        val story = VISUAL_NOVEL_STORIES.firstOrNull { it.id == _visualNovelState.value.selectedStoryId } ?: return
        _visualNovelState.value = _visualNovelState.value.copy(currentNodeId = story.startNodeId)
    }

    private fun normalizeAngleRad(angle: Float): Float {
        var a = angle
        val twoPi = (kotlin.math.PI * 2.0).toFloat()
        while (a > kotlin.math.PI) a -= twoPi
        while (a < -kotlin.math.PI) a += twoPi
        return a
    }

    fun collectAllPendingIncome() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val season = _gameSeason.value
        val leaseRentTotal = _ownedRealEstate.value.sumOf { name ->
            val estate = RealEstateType.entries.firstOrNull { it.name == name } ?: return@sumOf 0L
            val lease = _tenantLeases.value[name] ?: createDefaultTenantLease(estate)
            computeTenantDailyRent(estate, lease, season)
        }
        val pending = _pendingBulkIncome.value + leaseRentTotal
        if (pending <= 0L) {
            showToast("Toplanacak bekleyen gelir bulunmuyor.", "#8E5C3E")
            return
        }
        // Advance each owned estate's tenant satisfaction & maintenance cycle on collection
        if (_ownedRealEstate.value.isNotEmpty()) {
            val nextLeases = _tenantLeases.value.toMutableMap()
            for (name in _ownedRealEstate.value) {
                val estate = RealEstateType.entries.firstOrNull { it.name == name } ?: continue
                val current = nextLeases[name] ?: createDefaultTenantLease(estate)
                nextLeases[name] = advanceTenantLeaseCycle(current)
            }
            _tenantLeases.value = nextLeases
        }
        // Refresh home bills cycle if all current bills were paid
        if (_homeBills.value.all { it.isPaid }) {
            billCycleNumber++
            val pols = _politicsState.value.activePolicies
            _homeBills.value = buildCycleHomeBills(billCycleNumber, profile.homeTier, season).map { bill ->
                bill.copy(amount = adjustedPolicyBillAmount(bill.amount, pols))
            }
        }
        viewModelScope.launch {
            val newMoney = profile.money + pending
            repository.updateProfileFields(currentUserId, mapOf("money" to newMoney))
            _pendingBulkIncome.value = 0L
            showToast("Kiralar, tarım ve işletme gelirleri toplandı! +₺$pending", "#35B5C4")
        }
    }

    fun buyRealEstate(type: RealEstateType) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < type.purchaseCost) {
            showToast("Yetersiz bakiye! ${type.label} için ₺${type.purchaseCost} gerekiyor.", "#D64545")
            return
        }
        viewModelScope.launch {
            val newMoney = profile.money - type.purchaseCost
            val list = _ownedRealEstate.value.toMutableList()
            if (!list.contains(type.name)) {
                list.add(type.name)
                _ownedRealEstate.value = list
                _tenantLeases.value = _tenantLeases.value + (type.name to createDefaultTenantLease(type))
            }
            repository.updateProfileFields(currentUserId, mapOf("money" to newMoney, "reputation" to (profile.reputation + 8)))
            showToast("${type.label} satın alındı ve ilk kiracı yerleşti! +8 İtibar", "#56C24A")
        }
    }

    fun buyVehicle(vehicle: LuxuryVehicleType) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (_ownedVehicles.value.contains(vehicle.name)) {
            if (vehicle in ROAD_VEHICLE_SPECS) {
                _activeOwnCarType.value = vehicle
                showToast("${vehicle.label} garajdan seçildi!", "#2F6E7E")
            }
            return
        }
        if (profile.money < vehicle.price) {
            showToast("Yetersiz bakiye! ${vehicle.label} için ₺${vehicle.price} gerekiyor.", "#D64545")
            return
        }
        viewModelScope.launch {
            val newMoney = profile.money - vehicle.price
            val list = _ownedVehicles.value.toMutableList()
            if (!list.contains(vehicle.name)) {
                list.add(vehicle.name)
                _ownedVehicles.value = list
            }
            if (vehicle in ROAD_VEHICLE_SPECS) {
                _activeOwnCarType.value = vehicle
            }
            repository.setInventoryStateValue(
                userId = currentUserId,
                category = InventoryCategory.FURNITURE,
                refKey = "vehicle_own_${vehicle.name}",
                title = vehicle.label,
                value = vehicle.price
            )
            repository.updateProfileFields(currentUserId, mapOf("money" to newMoney, "reputation" to (profile.reputation + vehicle.prestigeBonus / 5)))
            showToast("${vehicle.label} garaja eklendi ve buluta kaydedildi! Prestij arttı.", "#C99A4E")
        }
    }

    fun buyBusiness(industry: BusinessIndustry) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < industry.setupCost) {
            showToast("Yetersiz bakiye! ${industry.label} kurmak için ₺${industry.setupCost} gerekiyor.", "#D64545")
            return
        }
        viewModelScope.launch {
            val newMoney = profile.money - industry.setupCost
            val list = _ownedBusinesses.value.toMutableList()
            if (!list.contains(industry.name)) {
                list.add(industry.name)
                _ownedBusinesses.value = list
            }
            repository.updateProfileFields(currentUserId, mapOf("money" to newMoney, "reputation" to (profile.reputation + 12)))
            showToast("${industry.label} faaliyete geçti! Düzenli pasif gelir eklendi.", "#2F6E7E")
        }
    }

    fun cycleSeason() {
        val next = _gameSeason.value.next()
        _gameSeason.value = next
        showToast("Mevsim değişti: ${next.label}", next.accentHex)
    }

    fun selectSpecialDayOverride(theme: SpecialDayTheme?) {
        _specialDayOverride.value = theme
        val hasSpouse = (profileState.value as? ProfileUiState.Ready)?.profile?.spouseName?.isNotBlank() == true
        val effective = theme ?: detectSpecialDayForDate(simDay = _simDay.value, hasSpouse = hasSpouse)
        val label = when {
            theme == null -> "Otomatik takvim modu: ${effective.shortLabel}"
            theme == SpecialDayTheme.NONE -> "Özel gün süslemeleri kapatıldı."
            else -> "${theme.title} önizlemesi aktif!"
        }
        showToast(label, effective.accentHex)
    }

    fun claimSpecialDayGift() {
        val day = activeSpecialDay.value
        if (day == SpecialDayTheme.NONE) return
        val key = "${day.name}_${_simDay.value}"
        if (key in _claimedSpecialDayGifts.value) {
            showToast("Bu özel gün hediyesi zaten alındı.", "#2F6E7E")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        _claimedSpecialDayGifts.value = _claimedSpecialDayGifts.value + key
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + day.giftMoney),
                    "reputation" to (profile.reputation + day.giftReputation),
                    "readers" to (profile.readers + day.giftReaders),
                    "funNeed" to (profile.funNeed + 18).coerceAtMost(100)
                )
            )
            showToast("${day.giftLabel}: +${day.giftMoney} ₺ · +${day.giftReputation} İtibar · +${day.giftReaders} Okur", day.accentHex)
        }
    }

    fun performSpecialDayTreat() {
        val day = activeSpecialDay.value
        if (day == SpecialDayTheme.NONE) return
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val key = "${day.name}_${_simDay.value}"
        _treatedSpecialDayKeys.value = _treatedSpecialDayKeys.value + key
        _activeActionLabel.value = day.treatActionLabel
        actionResetMs = System.currentTimeMillis() + 3000L
        viewModelScope.launch {
            val updates = mutableMapOf<String, Any>(
                "socialNeed" to (profile.socialNeed + 28).coerceAtMost(100),
                "funNeed" to (profile.funNeed + 30).coerceAtMost(100),
                "energy" to (profile.energy + (if (day.isReligiousEid || day == SpecialDayTheme.YOUTH_DAY) 20 else 12)).coerceAtMost(100),
                "hunger" to (profile.hunger + (if (day.isReligiousEid || day == SpecialDayTheme.BIRTHDAY || day.isRomanticDay) 30 else 8)).coerceAtMost(100),
                "reputation" to (profile.reputation + (day.reputationBonus / 2).coerceAtLeast(6))
            )
            if (day == SpecialDayTheme.CHILDREN_AND_BOOK_DAY) {
                val bookBonus = 450L
                updates["money"] = profile.money + bookBonus
                updates["readers"] = profile.readers + 55
            }
            repository.updateProfileFields(currentUserId, updates)
            if (day.isRomanticDay && profile.spouseName.isNotBlank()) {
                val spouse = liveNpcs.value.firstOrNull { it.role == SimRole.SPOUSE }
                if (spouse != null) {
                    repository.upsertSimRelationship(
                        spouse.copy(
                            romance = (spouse.romance + 18).coerceAtMost(100),
                            friendship = (spouse.friendship + 10).coerceAtMost(100)
                        )
                    )
                }
            }
            showToast(day.treatResultMessage, day.accentHex)
        }
    }

    // --- Fictional Civic Council, Politicians, Elections, Laws & Referendums ---

    fun openPolitics(initialTab: Int = 0) {
        _worldTapTarget.value = null
        _activeDrawer.value = HudDrawerTab.NONE
        _politicsInitialTab.value = initialTab.coerceIn(0, 3)
        _activePanel.value = ActivePanel.POLITICS
    }

    fun switchToPoliticianCareer() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("careerId" to SimCareer.POLITICIAN.name)
            )
            syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
            showToast("Yeni kariyer: ${SimCareer.POLITICIAN.title}! Moda Meclis Konağı seni bekliyor.", "#245C73")
        }
    }

    fun selectCampaignPledge(pledge: CampaignPledge) {
        _politicsState.value = _politicsState.value.copy(selectedPledge = pledge)
        showToast("Seçim vaadin belirlendi: ${pledge.title}", "#245C73")
    }

    fun holdCampaignRally() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.energy < 14) {
            showToast("Meydan buluşması için biraz dinlenmen gerekiyor (14 Enerji).", "#A84A35")
            return
        }
        val cur = _politicsState.value
        val nextSupport = (cur.supportPoints + 16).coerceAtMost(300)
        val pledge = cur.selectedPledge
        val headline = CivicPressHeadline(
            id = "rally_${System.currentTimeMillis()}",
            title = "${profile.penName}: “${pledge.title}” İle Meydanda!",
            subtitle = "Moda Sahil Meydanı'nda yapılan kurgusal halk buluşması yoğun ilgi gördü (+16 Destek).",
            dayNumber = _simDay.value,
            accentHex = pledge.focusArea.badgeHex
        )
        _politicsState.value = cur.copy(
            supportPoints = nextSupport,
            treasuryBalance = cur.treasuryBalance + 90L,
            campaignActive = true,
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - 14).coerceAtLeast(5),
                    "socialNeed" to (profile.socialNeed + 16).coerceAtMost(100),
                    "reputation" to (profile.reputation + 8)
                )
            )
        }
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        showToast("Meydan buluşması tamamlandı! +16 Halk Desteği, +8 İtibar", "#245C73")
    }

    fun runMayorElection() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cur = _politicsState.value
        val endorsements = cur.politicianApprovals.values.count { it >= 45 }
        val (won, voteShare) = evaluateMayorElection(
            supportPoints = cur.supportPoints,
            approvals = cur.politicianApprovals,
            endorsementsCount = endorsements
        )
        val starter = cur.selectedPledge.starterPolicy
        val nextPolicies = if (won && cur.activePolicies.size < 3) cur.activePolicies + starter else cur.activePolicies
        val nextSupport = (cur.supportPoints + if (won) 24 else 8).coerceAtMost(300)
        val headline = CivicPressHeadline(
            id = "elec_${System.currentTimeMillis()}",
            title = if (won) {
                "Seçim Sonucu: ${profile.penName} %$voteShare Oyla Belediye Başkanı!"
            } else {
                "Seçim Yarışı: ${profile.penName} %$voteShare Oy Aldı"
            },
            subtitle = if (won) {
                "“${cur.selectedPledge.title}” vaadi meclis çoğunluğunu kazandı; kültür ödeneği açıldı."
            } else {
                "Meclis üyelerinden onay ve meydan buluşmasıyla %51 barajına biraz daha yaklaşabilirsin."
            },
            dayNumber = _simDay.value,
            accentHex = if (won) "#C99A4E" else "#A84A35"
        )
        _politicsState.value = cur.copy(
            supportPoints = nextSupport,
            mayorElected = won || cur.mayorElected,
            lastElectionWinPct = voteShare,
            campaignActive = false,
            activePolicies = nextPolicies,
            treasuryBalance = cur.treasuryBalance + if (won) 450L else 100L,
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money + if (won) 600L else 120L),
                    "reputation" to (profile.reputation + if (won) 25 else 8)
                )
            )
        }
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        showToast(
            if (won) "Tebrikler! %$voteShare oyla Moda Belediye Başkanı seçildin (+600 ₺)!" else "Seçimde %$voteShare oy aldın; destek toplayıp tekrar aday ol!",
            if (won) "#C99A4E" else "#245C73"
        )
    }

    fun toggleCityPolicy(policy: CityPolicyId) {
        val cur = _politicsState.value
        val active = policy in cur.activePolicies
        if (active) {
            _politicsState.value = cur.copy(activePolicies = cur.activePolicies - policy)
            showToast("${policy.title} yürürlükten kaldırıldı.", "#8E5C3E")
            return
        }
        if (cur.activePolicies.size >= 3) {
            showToast("Dengeli bütçe için aynı anda en fazla 3 yasa aktif olabilir. Önce birini kaldır.", "#A84A35")
            return
        }
        if (cur.supportPoints < policy.minSupportToPropose && !cur.mayorElected) {
            showToast("Bu yasa için en az ${policy.minSupportToPropose} Halk Desteği veya Başkanlık gerekiyor.", "#A84A35")
            return
        }
        if (cur.treasuryBalance < policy.treasuryCost) {
            showToast("Meclis bütçesi yetersiz (Gereken: ${policy.treasuryCost} ₺).", "#A84A35")
            return
        }
        val nextPolicies = cur.activePolicies + policy
        val headline = CivicPressHeadline(
            id = "pol_${policy.name}_${System.currentTimeMillis()}",
            title = "Meclis Kararı: ${policy.title} Kabul Edildi",
            subtitle = "${policy.effectBadge} etkisi tüm semtte yürürlüğe girdi.",
            dayNumber = _simDay.value,
            accentHex = policy.focusArea.badgeHex
        )
        _politicsState.value = cur.copy(
            activePolicies = nextPolicies,
            treasuryBalance = (cur.treasuryBalance - policy.treasuryCost).coerceAtLeast(0L),
            supportPoints = (cur.supportPoints + 8).coerceAtMost(300),
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        if (policy == CityPolicyId.POLICY_UTILITY_RELIEF) {
            _homeBills.value = _homeBills.value.map { bill ->
                if (!bill.isPaid) bill.copy(amount = adjustedPolicyBillAmount(bill.amount, nextPolicies)) else bill
            }
            _creditScore.value = (_creditScore.value + 3).coerceAtMost(100)
        }
        showToast("Yasa geçti: ${policy.title} (${policy.effectBadge})!", "#2E8B57")
    }

    fun certifyPolicyAtCourthouse(policy: CityPolicyId) {
        val cur = _politicsState.value
        if (policy in cur.courthouseCertifiedPolicies) {
            showToast("${policy.title} zaten İstanbul Adliyesi emsal onayına sahip.", "#8C6B32")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val headline = CivicPressHeadline(
            id = "court_pol_${System.currentTimeMillis()}",
            title = "Adliye İncelemesi Tamam: ${policy.title} Hukuka Uygun",
            subtitle = "İstanbul Adliyesi kurgusal norm denetimi kararı onayladı (+12 Halk Desteği).",
            dayNumber = _simDay.value,
            accentHex = "#8C6B32"
        )
        _politicsState.value = cur.copy(
            courthouseCertifiedPolicies = cur.courthouseCertifiedPolicies + policy,
            supportPoints = (cur.supportPoints + 12).coerceAtMost(300),
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("reputation" to (profile.reputation + 8)))
        }
        showToast("İstanbul Adliyesi kararı onayladı! +12 Destek, +8 İtibar", "#8C6B32")
    }

    fun chatWithPolitician(politician: FictionalPolitician) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cur = _politicsState.value
        val curApp = cur.politicianApprovals[politician.id] ?: 25
        _politicsState.value = cur.copy(
            politicianApprovals = cur.politicianApprovals + (politician.id to (curApp + 8).coerceAtMost(100)),
            supportPoints = (cur.supportPoints + 5).coerceAtMost(300)
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + 14).coerceAtMost(100),
                    "inspiration" to (profile.inspiration + 8).coerceAtMost(100)
                )
            )
        }
        showToast("${politician.name}: “${politician.bio}” (+8 Uyum, +5 Destek)", "#245C73")
    }

    fun debateWithPolitician(politician: FictionalPolitician, useDataArg: Boolean) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cur = _politicsState.value
        val gainApp = if (useDataArg) 14 else 10
        val gainSup = if (useDataArg) 10 else 8
        val reply = if (useDataArg) politician.debate.dataArgReply else politician.debate.warmArgReply
        val curApp = cur.politicianApprovals[politician.id] ?: 25
        val headline = CivicPressHeadline(
            id = "deb_${politician.id}_${System.currentTimeMillis()}",
            title = "Meclis Münazarası: ${politician.debate.topic}",
            subtitle = "${profile.penName} ile ${politician.name} yapıcı fikir alışverişinde bulundu.",
            dayNumber = _simDay.value,
            accentHex = politician.focusArea.badgeHex
        )
        _politicsState.value = cur.copy(
            politicianApprovals = cur.politicianApprovals + (politician.id to (curApp + gainApp).coerceAtMost(100)),
            debatedPoliticiansToday = cur.debatedPoliticiansToday + politician.id,
            supportPoints = (cur.supportPoints + gainSup).coerceAtMost(300),
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "inspiration" to (profile.inspiration + 14).coerceAtMost(100),
                    "reputation" to (profile.reputation + 6)
                )
            )
        }
        showToast("${politician.name}: $reply", politician.focusArea.badgeHex)
    }

    fun askPoliticianEndorsement(politician: FictionalPolitician) {
        val cur = _politicsState.value
        val curApp = cur.politicianApprovals[politician.id] ?: 25
        if (curApp < 40) {
            showToast("${politician.name} ile önce sohbet veya münazara yap (%40 uyum gerekli).", "#A84A35")
            return
        }
        _politicsState.value = cur.copy(
            supportPoints = (cur.supportPoints + 14).coerceAtMost(300),
            treasuryBalance = cur.treasuryBalance + 140L
        )
        syncCloudPresenceIfNeeded(System.currentTimeMillis(), force = true)
        showToast("${politician.name} seçim kampanyana tam destek verdi! (+14 Destek, +140 ₺ Bütçe)", "#2E8B57")
    }

    fun castReferendumVote(optionId: String) {
        val cur = _politicsState.value
        val prev = cur.playerReferendumChoice
        val votes = cur.referendumVotes.toMutableMap()
        if (prev != null) {
            val prevCnt = (votes[prev]?.toIntOrNull() ?: 1) - 1
            votes[prev] = prevCnt.coerceAtLeast(0).toString()
        }
        val nextCnt = (votes[optionId]?.toIntOrNull() ?: 0) + 1
        votes[optionId] = nextCnt.toString()
        val opt = com.example.data.model.ACTIVE_CIVIC_REFERENDUMS.first().options.firstOrNull { it.id == optionId }
        val headline = CivicPressHeadline(
            id = "ref_${System.currentTimeMillis()}",
            title = "Semt Referandumu Oyu Kullanıldı: ${opt?.label ?: "Proje"}",
            subtitle = "Halk sandığı güncel tercihleri meclis gündemine taşıyor.",
            dayNumber = _simDay.value,
            accentHex = "#2F6E7E"
        )
        _politicsState.value = cur.copy(
            referendumVotes = votes,
            playerReferendumChoice = optionId,
            supportPoints = (cur.supportPoints + if (prev == null) 6 else 0).coerceAtMost(300),
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        showToast("Referandum oyun kaydedildi: ${opt?.label ?: optionId}", "#2F6E7E")
    }

    fun signSisterCityPact(regionId: String) {
        val cur = _politicsState.value
        val region = resolveHomeRegion(regionId)
        if (region.id in cur.sisterCityRegionIds) {
            showToast("${region.label} ile kardeş şehir anlaşması zaten imzalandı!", "#2F6E7E")
            return
        }
        if (cur.treasuryBalance < 120L) {
            showToast("Kardeş şehir protokolü için 120 ₺ meclis bütçesi gerekli.", "#A84A35")
            return
        }
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val headline = CivicPressHeadline(
            id = "sis_${region.id}_${System.currentTimeMillis()}",
            title = "Kardeş Şehir Protokolü: Moda × ${region.shortLabel}",
            subtitle = "${region.countryBadge} ile ortak kültür festivali ve yazar değişimi başladı.",
            dayNumber = _simDay.value,
            accentHex = region.roofHex
        )
        _politicsState.value = cur.copy(
            sisterCityRegionIds = cur.sisterCityRegionIds + region.id,
            treasuryBalance = cur.treasuryBalance - 120L,
            supportPoints = (cur.supportPoints + 10).coerceAtMost(300),
            headlines = (listOf(headline) + cur.headlines).take(12)
        )
        viewModelScope.launch {
            repository.updateProfileFields(currentUserId, mapOf("reputation" to (profile.reputation + 8)))
        }
        showToast("${region.label} Kardeş Şehir oldu! (+10 Destek, +8 İtibar)", "#245C73")
    }

    fun broadcastCampaignAnnouncement() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cur = _politicsState.value
        val msgText = "[MECLİS İLANI] ${profile.penName} (${cur.civicRank.title}): “${cur.selectedPledge.slogan}”"
        sendChat(msgText)
        showToast("Kampanya çağrın Moda Meydanı & çevrim içi sohbete duyuruldu!", "#245C73")
    }

    fun openCafeMenu() {
        _activeCafeMenu.value = true
    }

    fun closeCafeMenu() {
        _activeCafeMenu.value = false
    }

    fun orderCafeCoffee(item: com.example.data.model.CoffeeMenuItem) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < item.price) {
            showToast("${item.title} için ${item.price} ₺ gerekli.", "#A84A35")
            return
        }
        _activeCafeMenu.value = false
        _isSeated.value = true
        _activeHomeActivity.value = ActiveHomeActivity(
            furnitureId = "cafe_bar",
            kind = FurnitureKind.ESPRESSO,
            title = "${item.title} Keyfi ${item.iconEmoji}",
            needLabel = "İlham & Enerji",
            needField = "inspiration"
        )
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - item.price),
                    "hunger" to (profile.hunger + item.hungerDelta).coerceAtMost(100),
                    "energy" to (profile.energy + item.energyDelta).coerceAtMost(100),
                    "socialNeed" to (profile.socialNeed + item.socialDelta).coerceAtMost(100),
                    "inspiration" to (profile.inspiration + item.inspirationDelta).coerceAtMost(100)
                )
            )
            grantNeedsShields(satietyTicks = 3, energyTicks = 3)
        }
        showToast("${item.title} sipariş edildi ve masaya oturuldu! +${item.inspirationDelta} İlham, +${item.energyDelta} Enerji ☕", item.accentHex)
    }

    fun chatWithBarista() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "inspiration" to (profile.inspiration + 15).coerceAtMost(100),
                    "socialNeed" to (profile.socialNeed + 14).coerceAtMost(100)
                )
            )
        }
        showToast("Barista Can: “Günün tavsiyesi: Etiyopya %100 Arabica çekirdeği zihni açar, romanda harika bölümler yazdırırsın!” (+15 İlham)", "#C99A4E")
    }

    // --- Realistic Home Life & Work Life Simulation ---

    fun openHomeWorkHub(initialTab: Int = 0) {
        _homeWorkHubInitialTab.value = initialTab.coerceIn(0, 2)
        _showHomeWorkHub.value = true
    }

    fun closeHomeWorkHub() {
        _showHomeWorkHub.value = false
    }

    private fun hydrateHomeWorkLifeFromInventory(items: List<InventoryItem>) {
        var home = _homeLifeState.value
        var work = _workLifeState.value
        val pantry = home.pantry.toMutableMap()
        for (item in items) {
            val v = item.value.toInt()
            when {
                item.refKey == "hw_cleanliness" -> home = home.copy(cleanliness = v.coerceIn(0, 100))
                item.refKey == "hw_dishes" -> home = home.copy(dishesClean = v.coerceIn(0, 100))
                item.refKey == "hw_laundry" -> home = home.copy(laundryClean = v.coerceIn(0, 100))
                item.refKey == "hw_stress" -> home = home.copy(stress = v.coerceIn(0, 100))
                item.refKey == "hw_breakdown" -> {
                    val bd = HomeBreakdownKind.entries.getOrNull(v) ?: HomeBreakdownKind.NONE
                    home = home.copy(activeBreakdown = bd)
                }
                item.refKey == "hw_alarm_hour" -> home = home.copy(alarmHour = v.coerceIn(6, 11))
                item.refKey == "hw_alarm_on" -> home = home.copy(alarmEnabled = v == 1)
                item.refKey == "hw_autopay" -> home = home.copy(autoPayBills = v == 1)
                item.refKey == "hw_perf" -> work = work.copy(performanceScore = v.coerceIn(0, 100))
                item.refKey == "hw_leave_days" -> work = work.copy(paidLeaveDaysLeft = v.coerceIn(0, 10))
                item.refKey == "hw_payday_days" -> work = work.copy(daysUntilPayday = v.coerceIn(1, HomeWorkLifeCalculator.PAYDAY_CYCLE_DAYS))
                item.refKey == "hw_pending_pay" -> work = work.copy(pendingPaycheck = item.value.coerceAtLeast(0L))
                item.refKey == "hw_salary_bonus" -> work = work.copy(salaryBonusPct = v.coerceIn(0, 40))
                item.refKey == "hw_coworker_bond" -> work = work.copy(coworkerBond = v.coerceIn(0, 100))
                item.refKey.startsWith("hw_pantry_") -> {
                    PantryIngredient.entries.firstOrNull { it.refKey == item.refKey }?.let { ing ->
                        pantry[ing] = v.coerceIn(0, HomeWorkLifeCalculator.MAX_INGREDIENT_STOCK)
                    }
                }
            }
        }
        _homeLifeState.value = home.copy(pantry = pantry)
        _workLifeState.value = work
    }

    private fun persistHomeWorkLifeState() {
        val home = _homeLifeState.value
        val work = _workLifeState.value
        viewModelScope.launch {
            val entries = listOf(
                Triple("hw_cleanliness", "Ev Temizliği", home.cleanliness.toLong()),
                Triple("hw_dishes", "Bulaşık Düzeni", home.dishesClean.toLong()),
                Triple("hw_laundry", "Çamaşır Düzeni", home.laundryClean.toLong()),
                Triple("hw_stress", "Stres Seviyesi", home.stress.toLong()),
                Triple("hw_breakdown", "Ev Arıza Durumu", home.activeBreakdown.ordinal.toLong()),
                Triple("hw_alarm_hour", "Sabah Alarm Saati", home.alarmHour.toLong()),
                Triple("hw_alarm_on", "Sabah Alarmı", if (home.alarmEnabled) 1L else 0L),
                Triple("hw_autopay", "Otomatik Fatura", if (home.autoPayBills) 1L else 0L),
                Triple("hw_perf", "İş Performansı", work.performanceScore.toLong()),
                Triple("hw_leave_days", "Yıllık İzin Hakkı", work.paidLeaveDaysLeft.toLong()),
                Triple("hw_payday_days", "Maaş Günü Sayacı", work.daysUntilPayday.toLong()),
                Triple("hw_pending_pay", "Biriken Maaş Bordrosu", work.pendingPaycheck.coerceIn(0L, 100_000_000L)),
                Triple("hw_salary_bonus", "Zam Oranı", work.salaryBonusPct.toLong()),
                Triple("hw_coworker_bond", "İş Arkadaşı Bağı", work.coworkerBond.toLong())
            )
            for ((key, title, value) in entries) {
                repository.setInventoryStateValue(
                    userId = currentUserId,
                    category = InventoryCategory.FURNITURE,
                    refKey = key,
                    title = title,
                    value = value
                )
            }
            for (ing in PantryIngredient.entries) {
                repository.setInventoryStateValue(
                    userId = currentUserId,
                    category = InventoryCategory.MEAL,
                    refKey = ing.refKey,
                    title = ing.title,
                    value = (home.pantry[ing] ?: 0).toLong()
                )
            }
        }
    }

    private fun advanceHomeWorkLifeForNewDay(dayNumber: Int) {
        val nextHome = HomeWorkLifeCalculator.advanceHomeForNewDay(_homeLifeState.value, dayNumber)
        _homeLifeState.value = nextHome

        val profile = (profileState.value as? ProfileUiState.Ready)?.profile
        var nextWork = _workLifeState.value.copy(
            commuteStatus = "Yeni gün · Henüz yola çıkılmadı",
            commutedOnTime = false,
            arrivedLateMinutes = 0,
            dailyTaskCompleted = false,
            overtimeDoneToday = false,
            remoteWorkToday = false,
            onLeaveToday = false
        )

        var paidOutPayday = 0L
        if (nextWork.daysUntilPayday <= 1) {
            if (profile != null) {
                paidOutPayday = HomeWorkLifeCalculator.computePaydayPayout(
                    career = profile.careerEnum(),
                    careerLevel = profile.careerLevel,
                    salaryBonusPct = nextWork.salaryBonusPct,
                    performanceScore = nextWork.performanceScore,
                    pendingPaycheck = nextWork.pendingPaycheck
                )
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf("money" to (profile.money + paidOutPayday))
                    )
                }
            }
            nextWork = nextWork.copy(
                daysUntilPayday = HomeWorkLifeCalculator.PAYDAY_CYCLE_DAYS,
                pendingPaycheck = 0L
            )
        } else {
            nextWork = nextWork.copy(daysUntilPayday = nextWork.daysUntilPayday - 1)
        }
        _workLifeState.value = nextWork

        // Auto-pay unpaid home bills when enabled
        if (nextHome.autoPayBills && profile != null) {
            val unpaid = _homeBills.value.filter { !it.isPaid }
            var remainingMoney = profile.money + paidOutPayday
            var paidCount = 0
            val updatedBills = _homeBills.value.map { bill ->
                if (!bill.isPaid && remainingMoney >= bill.amount) {
                    remainingMoney -= bill.amount
                    paidCount++
                    bill.copy(isPaid = true)
                } else bill
            }
            if (paidCount > 0) {
                val spent = (profile.money + paidOutPayday) - remainingMoney
                _homeBills.value = updatedBills
                viewModelScope.launch {
                    repository.updateProfileFields(
                        currentUserId,
                        mapOf("money" to (profile.money + paidOutPayday - spent).coerceAtLeast(0L))
                    )
                }
                showToast("Otomatik ödeme: $paidCount fatura ödendi (-$spent ₺)", "#2E8B57")
            }
        }

        persistHomeWorkLifeState()

        if (paidOutPayday > 0L) {
            showToast("Maaş günü! Hesabına +$paidOutPayday ₺ yattı.", "#2E8B57")
        } else if (nextHome.activeBreakdown != HomeBreakdownKind.NONE) {
            showToast("Ev uyarısı: ${nextHome.activeBreakdown.title}!", "#A84A35")
        } else if (nextHome.alarmEnabled) {
            showToast("Günaydın! Alarm ${nextHome.alarmHour}:00 · Ev & İş paneli hazır.", "#C99A4E")
        }
    }

    fun buyPantryIngredient(ingredient: PantryIngredient) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.money < ingredient.price) {
            showToast("${ingredient.title} almak için ${ingredient.price} ₺ gerekli.", "#A84A35")
            return
        }
        val home = _homeLifeState.value
        val currentCount = home.pantry[ingredient] ?: 0
        if (currentCount >= HomeWorkLifeCalculator.MAX_INGREDIENT_STOCK) {
            showToast("Dolapta ${ingredient.title} stoğu zaten dolu.", "#4F6F61")
            return
        }
        _homeLifeState.value = home.copy(
            pantry = HomeWorkLifeCalculator.addIngredientStock(home.pantry, ingredient, ingredient.packSize)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money - ingredient.price).coerceAtLeast(0L))
            )
        }
        showToast("${ingredient.emoji} ${ingredient.title} (+${ingredient.packSize}) dolaba eklendi!", "#2E8B57")
    }

    fun buyFullPantryBundle() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val cost = HomeWorkLifeCalculator.FULL_PANTRY_BUNDLE_COST
        if (profile.money < cost) {
            showToast("Haftalık mutfak paketi için $cost ₺ gerekli.", "#A84A35")
            return
        }
        val home = _homeLifeState.value
        var nextPantry = home.pantry
        for (ing in PantryIngredient.entries) {
            nextPantry = HomeWorkLifeCalculator.addIngredientStock(nextPantry, ing, 2)
        }
        _homeLifeState.value = home.copy(pantry = nextPantry)
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money - cost).coerceAtLeast(0L))
            )
        }
        showToast("Haftalık mutfak alışverişi dolaba yerleştirildi! (-$cost ₺)", "#2E8B57")
    }

    fun cookHomeKitchenRecipe(recipe: KitchenCookRecipe) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val home = _homeLifeState.value
        if (!HomeWorkLifeCalculator.canCook(home.pantry, recipe)) {
            showToast("Eksik malzeme var! Önce dolabı doldur.", "#A84A35")
            return
        }
        val nextPantry = HomeWorkLifeCalculator.consumeIngredients(home.pantry, recipe)
        _homeLifeState.value = home.copy(
            pantry = nextPantry,
            dishesClean = (home.dishesClean - recipe.dishDirtyCost).coerceIn(0, 100),
            stress = (home.stress + recipe.stressDelta).coerceIn(0, 100)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "hunger" to (profile.hunger + recipe.hungerGain).coerceIn(0, 100),
                    "energy" to (profile.energy + recipe.energyGain).coerceIn(0, 100),
                    "funNeed" to (profile.funNeed + recipe.funGain).coerceIn(0, 100)
                )
            )
        }
        showToast("${recipe.emoji} ${recipe.title} hazır! Afiyet olsun.", "#4F6F61")
    }

    fun performHomeChore(chore: HouseholdChore) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        if (profile.energy < chore.energyCost) {
            showToast("Bu iş için en az ${chore.energyCost} enerji gerekiyor.", "#A84A35")
            return
        }
        _homeLifeState.value = HomeWorkLifeCalculator.applyChore(_homeLifeState.value, chore)
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - chore.energyCost).coerceAtLeast(5),
                    "hygiene" to (profile.hygiene - 2).coerceAtLeast(10),
                    "inspiration" to (profile.inspiration + 4).coerceAtMost(100)
                )
            )
        }
        showToast("${chore.title} tamamlandı! Ev çok daha ferah.", "#4F6F61")
    }

    fun fixHomeBreakdownSelf() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val home = _homeLifeState.value
        val bd = home.activeBreakdown
        if (bd == HomeBreakdownKind.NONE) return
        if (profile.energy < bd.selfFixEnergyCost) {
            showToast("Tamir için ${bd.selfFixEnergyCost} enerji gerekli veya usta çağırabilirsin.", "#A84A35")
            return
        }
        _homeLifeState.value = home.copy(
            activeBreakdown = HomeBreakdownKind.NONE,
            stress = (home.stress - 12).coerceIn(0, 100)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - bd.selfFixEnergyCost).coerceAtLeast(5),
                    "reputation" to (profile.reputation + 4)
                )
            )
        }
        showToast("${bd.title} sorununu kendin çözdün! (+4 İtibar)", "#2E8B57")
    }

    fun hirePlumberForBreakdown() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val home = _homeLifeState.value
        val bd = home.activeBreakdown
        if (bd == HomeBreakdownKind.NONE) return
        if (profile.money < bd.plumberCost) {
            showToast("Usta ücreti için ${bd.plumberCost} ₺ gerekli.", "#A84A35")
            return
        }
        _homeLifeState.value = home.copy(
            activeBreakdown = HomeBreakdownKind.NONE,
            stress = (home.stress - 16).coerceIn(0, 100)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf("money" to (profile.money - bd.plumberCost).coerceAtLeast(0L))
            )
        }
        showToast("Usta geldi ve ${bd.title} sorununu çözdü! (-${bd.plumberCost} ₺)", "#2E8B57")
    }

    fun toggleMorningAlarm() {
        val home = _homeLifeState.value
        _homeLifeState.value = home.copy(alarmEnabled = !home.alarmEnabled)
        persistHomeWorkLifeState()
        val msg = if (!home.alarmEnabled) "Sabah alarmı ${home.alarmHour}:00 olarak açıldı." else "Sabah alarmı kapatıldı."
        showToast(msg, "#C99A4E")
    }

    fun cycleAlarmHour() {
        val home = _homeLifeState.value
        val nextHour = if (home.alarmHour >= 11) 6 else home.alarmHour + 1
        _homeLifeState.value = home.copy(alarmHour = nextHour)
        persistHomeWorkLifeState()
        showToast("Sabah alarmı $nextHour:00 olarak ayarlandı.", "#C99A4E")
    }

    fun completeMorningPrep() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val home = _homeLifeState.value
        if (home.morningPrepDone) {
            showToast("Bugünkü sabah hazırlığını zaten tamamladın.", "#4F6F61")
            return
        }
        _homeLifeState.value = home.copy(
            morningPrepDone = true,
            stress = (home.stress - 8).coerceIn(0, 100),
            cleanliness = (home.cleanliness + 4).coerceAtMost(100)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "hygiene" to (profile.hygiene + 22).coerceAtMost(100),
                    "energy" to (profile.energy + 12).coerceAtMost(100)
                )
            )
        }
        showToast("Sabah hazırlığı tamam! Güne hazır ve dinç başladın.", "#2E8B57")
    }

    fun inviteGuestForDinner() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val home = _homeLifeState.value
        if (home.guestInvitedToday) {
            showToast("Bugün zaten misafir ağırladın.", "#C99A4E")
            return
        }
        val cost = HomeWorkLifeCalculator.GUEST_DINNER_COST
        if (profile.money < cost) {
            showToast("Akşam yemeği ikramı için $cost ₺ gerekli.", "#A84A35")
            return
        }
        _homeLifeState.value = home.copy(
            guestInvitedToday = true,
            dishesClean = (home.dishesClean - 18).coerceIn(0, 100),
            stress = (home.stress - 14).coerceIn(0, 100)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - cost).coerceAtLeast(0L),
                    "socialNeed" to (profile.socialNeed + 34).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 20).coerceAtMost(100),
                    "reputation" to (profile.reputation + 6)
                )
            )
        }
        showToast("Komşularla sıcak bir akşam yemeği yendi! (+34 Sosyal, +6 İtibar)", "#2E8B57")
    }

    fun tendBabyRoutine() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val home = _homeLifeState.value
        _homeLifeState.value = home.copy(
            stress = (home.stress - 10).coerceIn(0, 100),
            laundryClean = (home.laundryClean - 6).coerceIn(0, 100)
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + 20).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 16).coerceAtMost(100)
                )
            )
        }
        showToast("Mama ve uyku rutini tamamlandı, bebek huzurla uyuyor.", "#E5B96B")
    }

    fun toggleAutoPayBills() {
        val home = _homeLifeState.value
        val next = !home.autoPayBills
        _homeLifeState.value = home.copy(autoPayBills = next)
        persistHomeWorkLifeState()
        showToast(if (next) "Otomatik fatura ödeme açıldı." else "Otomatik fatura ödeme kapatıldı.", "#2F6E7E")
    }

    fun commuteToWork(method: CommuteMethod) {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val career = profile.careerEnum()
        val hasOwnCar = _ownedVehicles.value.any { name ->
            ROAD_VEHICLE_SPECS.keys.any { it.name == name }
        }
        val actualFare = when (method) {
            CommuteMethod.MINIBUS -> discountedTransportFare(method.baseFare, _politicsState.value.activePolicies)
            CommuteMethod.TAXI -> discountedTransportFare(method.baseFare, _politicsState.value.activePolicies)
            else -> method.baseFare
        }
        val outcome = HomeWorkLifeCalculator.computeCommuteOutcome(
            method = method,
            minuteOfDay = _simMinuteOfDay.value,
            shiftStartHour = career.startHour,
            hasOwnCar = hasOwnCar,
            carFuelPercent = _carFuelPercent.value,
            fareOverride = actualFare
        )
        if (!outcome.allowed) {
            showToast(outcome.blockReason ?: "Bu ulaşım aracı kullanılamıyor.", "#A84A35")
            return
        }
        if (profile.money < outcome.fare) {
            showToast("${method.label} için ${outcome.fare} ₺ gerekli.", "#A84A35")
            return
        }
        if (outcome.fuelUsedPct > 0) {
            _carFuelPercent.value = (_carFuelPercent.value - outcome.fuelUsedPct).coerceIn(0, 100)
            persistVehicleStats()
        }
        _simMinuteOfDay.value = (_simMinuteOfDay.value + method.travelMinutes) % 1440
        val home = _homeLifeState.value
        val work = _workLifeState.value
        _homeLifeState.value = home.copy(stress = (home.stress + outcome.stressDelta).coerceIn(0, 100))
        _workLifeState.value = work.copy(
            commuteStatus = outcome.statusLabel,
            commutedOnTime = outcome.onTime,
            arrivedLateMinutes = outcome.arrivedMinutesAfterStart,
            performanceScore = (work.performanceScore + outcome.performanceDelta).coerceIn(10, 100),
            lastCommuteDay = _simDay.value,
            onLeaveToday = false
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "money" to (profile.money - outcome.fare).coerceAtLeast(0L),
                    "isWorking" to true
                )
            )
        }
        _activeActionLabel.value = "${career.title} mesaisinde"
        showToast(outcome.statusLabel, if (outcome.onTime) "#2E8B57" else "#A84A35")
    }

    fun completeDailyCareerTask() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val work = _workLifeState.value
        if (work.dailyTaskCompleted) {
            showToast("Bugünkü mesai görevini zaten tamamladın.", "#4F6F61")
            return
        }
        val task = HomeWorkLifeCalculator.dailyTaskForCareer(profile.careerEnum(), _simDay.value)
        if (profile.energy < task.energyCost) {
            showToast("Görev için en az ${task.energyCost} enerji gerekiyor.", "#A84A35")
            return
        }
        val home = _homeLifeState.value
        _homeLifeState.value = home.copy(stress = (home.stress + task.stressDelta).coerceIn(0, 100))
        _workLifeState.value = work.copy(
            dailyTaskCompleted = true,
            performanceScore = (work.performanceScore + 9).coerceIn(10, 100),
            pendingPaycheck = work.pendingPaycheck + task.payBonus
        )
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - task.energyCost).coerceAtLeast(5),
                    "workProgress" to (profile.workProgress + task.progressGain).coerceAtMost(100),
                    "money" to (profile.money + task.payBonus / 2L),
                    "reputation" to (profile.reputation + 5)
                )
            )
        }
        showToast("Görev tamamlandı: ${task.title} (+${task.payBonus} ₺ bordro/avans)", "#2E8B57")
    }

    fun workRemoteFromHome() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val work = _workLifeState.value
        if (work.remoteWorkToday) {
            showToast("Bugün zaten evden çalışma yaptın.", "#4F6F61")
            return
        }
        val home = _homeLifeState.value
        if (home.activeBreakdown == HomeBreakdownKind.FUSE_TRIP) {
            showToast("Elektrik sigortası atmışken evden çalışılamaz! Önce sigortayı onar.", "#A84A35")
            return
        }
        val comfort = HomeWorkLifeCalculator.comfortScore(home)
        val earn = (260L + comfort * 2L)
        _workLifeState.value = work.copy(
            remoteWorkToday = true,
            commuteStatus = "Evden çalışıldı (Home-Office)",
            performanceScore = (work.performanceScore + 4).coerceIn(10, 100),
            pendingPaycheck = work.pendingPaycheck + earn
        )
        _homeLifeState.value = home.copy(stress = (home.stress - 4).coerceIn(0, 100))
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - 8).coerceAtLeast(10),
                    "inspiration" to (profile.inspiration + 10).coerceAtMost(100)
                )
            )
        }
        showToast("Home-office mesaisi tamamlandı! +$earn ₺ maaş bordrosuna eklendi.", "#2F6E7E")
    }

    fun doOvertimeShift() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val work = _workLifeState.value
        if (work.overtimeDoneToday) {
            showToast("Bugün fazla mesai kotanı doldurdun.", "#C99A4E")
            return
        }
        if (profile.energy < 18) {
            showToast("Fazla mesai için en az 18 enerji gerekiyor.", "#A84A35")
            return
        }
        val bonus = (380L + profile.careerLevel * 110L)
        _workLifeState.value = work.copy(
            overtimeDoneToday = true,
            performanceScore = (work.performanceScore + 6).coerceIn(10, 100),
            pendingPaycheck = work.pendingPaycheck + bonus
        )
        val home = _homeLifeState.value
        _homeLifeState.value = home.copy(stress = (home.stress + 11).coerceIn(0, 100))
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "energy" to (profile.energy - 14).coerceAtLeast(5),
                    "money" to (profile.money + bonus / 2L)
                )
            )
        }
        showToast("Fazla mesai tamamlandı! +$bonus ₺ toplam kazanç (+%6 Performans)", "#2E8B57")
    }

    fun takePaidLeaveDay() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val work = _workLifeState.value
        if (work.onLeaveToday) {
            showToast("Bugün zaten yıllık izindesin.", "#4F6F61")
            return
        }
        if (work.paidLeaveDaysLeft <= 0) {
            showToast("Kalan ücretli izin hakkın yok.", "#A84A35")
            return
        }
        _workLifeState.value = work.copy(
            paidLeaveDaysLeft = work.paidLeaveDaysLeft - 1,
            onLeaveToday = true,
            commuteStatus = "Bugün ücretli izinde"
        )
        val home = _homeLifeState.value
        _homeLifeState.value = home.copy(stress = (home.stress - 22).coerceIn(0, 100))
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "isWorking" to false,
                    "energy" to (profile.energy + 30).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 24).coerceAtMost(100)
                )
            )
        }
        _activeActionLabel.value = null
        showToast("Ücretli izin onaylandı! Stresin azaldı, iyi dinlenmeler.", "#4F6F61")
    }

    fun requestSalaryRaise() {
        val work = _workLifeState.value
        if (work.raiseRequestedDay == _simDay.value) {
            showToast("Bugün zaten zam görüşmesi yaptın, yarın tekrar dene.", "#C99A4E")
            return
        }
        if (work.salaryBonusPct >= 40) {
            showToast("Zaten en yüksek zam kademesindesin (+%40)!", "#2E8B57")
            return
        }
        val approved = HomeWorkLifeCalculator.evaluateRaiseChance(work.performanceScore, work.coworkerBond)
        if (approved) {
            val nextBonus = (work.salaryBonusPct + 8).coerceAtMost(40)
            _workLifeState.value = work.copy(
                salaryBonusPct = nextBonus,
                raiseRequestedDay = _simDay.value
            )
            persistHomeWorkLifeState()
            showToast("Tebrikler! Yönetici zam talebini onayladı (Toplam +$nextBonus% maaş).", "#2E8B57")
        } else {
            _workLifeState.value = work.copy(raiseRequestedDay = _simDay.value)
            persistHomeWorkLifeState()
            showToast("Zam ertelendi. Performansı %72 üstüne çıkar veya ekip bağını güçlendir.", "#A84A35")
        }
    }

    fun socializeWithCoworker() {
        val profile = (profileState.value as? ProfileUiState.Ready)?.profile ?: return
        val work = _workLifeState.value
        _workLifeState.value = work.copy(
            coworkerBond = (work.coworkerBond + 12).coerceIn(0, 100),
            performanceScore = (work.performanceScore + 2).coerceIn(10, 100)
        )
        val home = _homeLifeState.value
        _homeLifeState.value = home.copy(stress = (home.stress - 6).coerceIn(0, 100))
        persistHomeWorkLifeState()
        viewModelScope.launch {
            repository.updateProfileFields(
                currentUserId,
                mapOf(
                    "socialNeed" to (profile.socialNeed + 18).coerceAtMost(100),
                    "funNeed" to (profile.funNeed + 10).coerceAtMost(100)
                )
            )
        }
        showToast("İş arkadaşıyla kahve molası verildi! (+12 Ekip Bağı, -6 Stres)", "#C99A4E")
    }

    private fun showToast(text: String, hex: String = "#1B2A38") {

        val toastObj = GameToast(System.currentTimeMillis(), text, hex)
        _toast.value = toastObj
        viewModelScope.launch {
            delay(3000L)
            if (_toast.value?.id == toastObj.id) _toast.value = null
        }
    }

    companion object {
        const val TAG = "GameViewModel"
    }
}
