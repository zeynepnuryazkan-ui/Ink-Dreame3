package com.example.ui.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.ActiveBuildingInterior
import com.example.data.model.CameraMode
import com.example.data.model.DistrictVenue
import com.example.data.model.FICTIONAL_POLITICIANS
import com.example.data.model.FictionalPolitician
import com.example.data.model.FerryDistrictSpot
import com.example.data.model.FerryResidentSnapshot
import com.example.data.model.FerryRoute
import com.example.data.model.FerrySeatArea
import com.example.data.model.ForeignDistrictSpot
import com.example.data.model.INTERIOR_MAX_X
import com.example.data.model.INTERIOR_MAX_Z
import com.example.data.model.INTERIOR_MIN_X
import com.example.data.model.INTERIOR_MIN_Z
import com.example.data.model.InteriorKind
import com.example.data.model.InteriorStation
import com.example.data.model.InteriorStationKind
import com.example.data.model.ferryDistrictResidentsAt
import com.example.data.model.ferrySpotsForRoute
import com.example.data.model.foreignDistrictResidentsAt
import com.example.data.model.foreignSpotsForRoute
import com.example.data.model.isPresenceVisibleInZone
import com.example.data.model.ShopkeeperSpec
import com.example.data.model.modaShopkeeper
import com.example.data.model.shopkeepersForFerryRoute
import com.example.data.model.shopkeepersForForeignRoute
import com.example.data.model.HOME_GRID_COLS
import com.example.data.model.HOME_GRID_ROWS
import com.example.data.model.HOME_LOT_CENTER_X
import com.example.data.model.HOME_LOT_CENTER_Z
import com.example.data.model.HOME_LOT_DEPTH
import com.example.data.model.HOME_LOT_WIDTH
import com.example.data.model.HOME_TILE_SIZE
import com.example.data.model.HomeFloorStyle
import com.example.data.model.HomeWallSegment
import com.example.data.model.HomeWallStyle
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.POOL_CENTER_X
import com.example.data.model.POOL_CENTER_Z
import com.example.data.model.POOL_HALF_D
import com.example.data.model.POOL_HALF_W
import com.example.data.model.PlacedFurniture
import com.example.data.model.PlayerPresence
import com.example.data.model.PlayerProfile
import com.example.data.model.RoutineActivity
import com.example.data.model.SimMood
import com.example.data.model.SimNpcState
import com.example.data.model.SpecialDayTheme
import com.example.data.model.StreetCatState
import com.example.data.model.TimeMood
import com.example.data.model.TrainCarArea
import com.example.data.model.TrainPhase
import com.example.data.model.VehicleKind
import com.example.data.model.VehicleState
import com.example.data.model.WallKind
import com.example.data.model.WallOrientation
import com.example.data.model.WallVisibilityMode
import com.example.data.model.WeatherKind
import com.example.data.model.homeGridToWorld
import com.example.data.model.isInsideHouse
import com.example.data.model.toAppearanceParams
import com.example.data.model.wallEdgeWorldCenter
import com.example.data.model.worldToHomeGrid
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class WorldRenderSnapshot(
    val profile: PlayerProfile,
    val playerX: Float,
    val playerZ: Float,
    val playerFacing: Float,
    val walkPhase: Float,
    val isMoving: Boolean,
    val isRunning: Boolean,
    val isSeated: Boolean,
    val isSleeping: Boolean,
    val isBathing: Boolean = false,
    val simMood: SimMood,
    val simNpcs: List<SimNpcState>,
    val onlineOthers: List<PlayerPresence> = emptyList(),
    val walls: List<HomeWallSegment>,
    val furniture: List<PlacedFurniture>,
    val vehicles: List<VehicleState>,
    val cats: List<StreetCatState> = emptyList(),
    val cameraMode: CameraMode,
    val cameraYaw: Float,
    val cameraPitchOffset: Float,
    val cameraZoom: Float,
    val wallVisibility: WallVisibilityMode,
    val isBuildMode: Boolean,
    val selectedFurnitureId: String?,
    val timeMood: TimeMood,
    val timeSec: Float,
    val activeVehicleId: Int? = null,
    val activeVehicleKind: VehicleKind? = null,
    val activeVehicleBob: Float = 0f,
    val specialDay: SpecialDayTheme = SpecialDayTheme.NONE,
    val ferrySeatArea: FerrySeatArea = FerrySeatArea.OPEN_DECK,
    val ferryTeaSimitServed: Boolean = false,
    val trainCarArea: TrainCarArea = TrainCarArea.COMPARTMENT,
    val trainRoute: InternationalTrainRoute? = null,
    val trainPhase: TrainPhase? = null,
    val trainDiningServed: Boolean = false,
    val dockedForeignRoute: InternationalTrainRoute? = null,
    val dockedFerryRoute: FerryRoute? = null,
    val activeInterior: ActiveBuildingInterior? = null,
    val playerCarryingBag: Boolean = false,
    val playerBagColorHex: String = "#D4882A",
    val openDoorIds: Set<String> = emptySet(),
    val weatherKind: WeatherKind = WeatherKind.CLEAR,
    val isPlayerTalking: Boolean = false,
    val talkingNpcId: String? = null
)

enum class ForeignPlazaSpot {
    LANDMARK, CAFE, PUBLISHER
}

sealed interface RayPickResult {
    data class PickedSim(val sim: SimNpcState) : RayPickResult
    data class PickedCat(val cat: StreetCatState) : RayPickResult
    data class PickedFurniture(val item: PlacedFurniture) : RayPickResult
    data class PickedDoor(val wall: HomeWallSegment) : RayPickResult
    data class PickedWallEdge(val gx: Int, val gz: Int, val orientation: WallOrientation, val existing: HomeWallSegment?) : RayPickResult
    data class PickedHomeTile(val gx: Int, val gz: Int) : RayPickResult
    data class PickedVenue(val venue: DistrictVenue) : RayPickResult
    data class PickedVehicle(val vehicle: VehicleState) : RayPickResult
    data class PickedForeignSpot(val spot: ForeignPlazaSpot) : RayPickResult
    data class PickedFerrySpot(val spot: ForeignPlazaSpot) : RayPickResult
    data class PickedFerryVenueSpot(val spot: FerryDistrictSpot) : RayPickResult
    data class PickedForeignVenueSpot(val spot: ForeignDistrictSpot) : RayPickResult
    data class PickedResident(val resident: FerryResidentSnapshot) : RayPickResult
    data class PickedShopkeeper(val shopkeeper: ShopkeeperSpec) : RayPickResult
    data class PickedInteriorStation(val station: InteriorStation) : RayPickResult
    data class PickedOnlinePlayer(val player: PlayerPresence) : RayPickResult
    data class PickedPolitician(val politician: FictionalPolitician) : RayPickResult
    data object PickedPool : RayPickResult
    data class PickedGround(val x: Float, val z: Float) : RayPickResult
}

class World3DSceneRenderer : GLSurfaceView.Renderer {
    @Volatile
    var snapshot: WorldRenderSnapshot? = null

    private val shader = GlShaderProgram()
    private val meshes = MeshLibrary()
    private val simRenderer = Sim3DRenderer(shader, meshes)
    private val envRenderer = FurnitureAndCity3DRenderer(shader, meshes)

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val invVpMatrix = FloatArray(16)
    private val camPos = FloatArray(3)
    private var viewW = 1
    private var viewH = 1
    private val doorOpenAngles = mutableMapOf<String, Float>()
    private var lastFrameTimeSec = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        shader.compile()
        meshes.uploadAll()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewW = width.coerceAtLeast(1)
        viewH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewW, viewH)
        val aspect = viewW.toFloat() / viewH.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 44f, aspect, 0.5f, 190f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val snap = snapshot ?: return
        val interior = snap.activeInterior
        if (interior != null) {
            drawInteriorScene(snap, interior)
            return
        }

        val activeForeignEnv = when {
            snap.dockedForeignRoute != null -> snap.dockedForeignRoute
            snap.activeVehicleKind == VehicleKind.EXPRESS_TRAIN &&
                (snap.trainPhase == TrainPhase.CROSSING_BORDERS || snap.trainPhase == TrainPhase.ARRIVING_FOREIGN || snap.trainPhase == TrainPhase.DOCKED_FOREIGN) ->
                snap.trainRoute
            else -> null
        }
        val (skyR, skyG, skyB, sunDir, sunCol, skyAmb, gndAmb) = lightingForTime(
            mood = snap.timeMood,
            specialDay = snap.specialDay,
            foreignRoute = activeForeignEnv,
            weatherKind = snap.weatherKind
        )

        val frameDt = if (lastFrameTimeSec == 0f) 0.016f else (snap.timeSec - lastFrameTimeSec).coerceIn(0.001f, 0.1f)
        lastFrameTimeSec = snap.timeSec
        val activeDoorIds = snap.walls.asSequence().filter { it.kind == WallKind.DOOR }.map { it.id }.toSet()
        for (id in activeDoorIds) {
            val target = if (id in snap.openDoorIds) 1f else 0f
            val cur = doorOpenAngles[id] ?: 0f
            val step = (frameDt * 5.2f).coerceAtMost(1f)
            doorOpenAngles[id] = cur + (target - cur) * step
        }
        doorOpenAngles.keys.retainAll(activeDoorIds)

        GLES20.glClearColor(skyR, skyG, skyB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Compute 360° orbit camera around player (or house center in build mode, or cinematic vehicle/train view)
        val onFerry = snap.activeVehicleKind == VehicleKind.FERRY
        val onTrain = snap.activeVehicleKind == VehicleKind.EXPRESS_TRAIN
        val inCar = snap.activeVehicleKind == VehicleKind.CAR ||
            snap.activeVehicleKind == VehicleKind.TAXI ||
            snap.activeVehicleKind == VehicleKind.MINIBUS
        val isMinibus = snap.activeVehicleKind == VehicleKind.MINIBUS
        val waveSwayX = if (onFerry) sin(snap.timeSec * 0.9f) * 0.25f else 0f
        val waveSwayY = when {
            onFerry -> sin(snap.timeSec * 1.4f) * 0.16f
            onTrain && (snap.trainPhase == TrainPhase.CROSSING_BORDERS || snap.trainPhase == TrainPhase.RETURNING_ISTANBUL) ->
                sin(snap.timeSec * 14f) * 0.025f
            isMinibus -> sin(snap.timeSec * 9f) * 0.02f
            else -> 0f
        }

        val targetX = if (snap.isBuildMode) HOME_LOT_CENTER_X else snap.playerX + waveSwayX
        val targetY = when {
            snap.isBuildMode -> 0.5f
            onFerry && snap.ferrySeatArea == FerrySeatArea.SALOON -> 1.32f + snap.activeVehicleBob
            onFerry -> 1.48f + snap.activeVehicleBob
            onTrain -> 1.42f
            isMinibus -> 1.35f
            inCar -> 1.1f
            snap.cameraMode == CameraMode.CLOSEUP -> 1.35f
            else -> 1.05f
        }
        val targetZ = if (snap.isBuildMode) HOME_LOT_CENTER_Z else snap.playerZ

        val baseDist = when {
            snap.isBuildMode -> 19.5f
            onFerry && snap.ferrySeatArea == FerrySeatArea.SALOON -> 10.6f
            onFerry -> 12.2f
            onTrain && snap.trainCarArea == TrainCarArea.PANORAMA_LOUNGE -> 12.4f
            onTrain -> 10.8f
            isMinibus -> 12.8f
            inCar -> 11.2f
            else -> snap.cameraMode.defaultDistance
        }
        val dist = (baseDist / snap.cameraZoom.coerceIn(0.45f, 2.4f)).coerceIn(3.4f, 44f)
        val basePitch = when {
            onFerry && snap.ferrySeatArea == FerrySeatArea.SALOON -> 0.56f
            onFerry -> 0.30f
            onTrain -> 0.44f
            inCar -> 0.36f
            else -> snap.cameraMode.pitchRad
        }
        val pitch = (basePitch + snap.cameraPitchOffset).coerceIn(0.14f, 1.25f)
        val yaw = snap.cameraYaw

        val horiz = dist * cos(pitch)
        val camX = targetX + sin(yaw) * horiz
        val camY = targetY + dist * sin(pitch) + waveSwayY
        val camZ = targetZ + cos(yaw) * horiz

        camPos[0] = camX; camPos[1] = camY; camPos[2] = camZ

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)

        shader.use()
        shader.setEnvironment(
            sunDir = sunDir,
            sunColor = sunCol,
            skyColor = skyAmb,
            groundColor = gndAmb,
            camPos = camPos,
            fogColor = floatArrayOf(skyR, skyG, skyB),
            fogStart = 64f,
            fogEnd = 152f
        )

        // 1. Open world city, bay, beach, streets, venues, railway, Galata Tower, foreign plaza & vehicles
        envRenderer.drawEnvironment(
            vpMatrix = vpMatrix,
            vehicles = snap.vehicles,
            cats = snap.cats,
            timeSec = snap.timeSec,
            specialDay = snap.specialDay,
            activeFerrySeatArea = snap.ferrySeatArea,
            ferryTeaSimitServed = snap.ferryTeaSimitServed,
            activeTrainCarArea = snap.trainCarArea,
            trainDiningServed = snap.trainDiningServed,
            activeForeignRoute = snap.dockedForeignRoute ?: snap.trainRoute,
            showForeignPlaza = snap.dockedForeignRoute != null ||
                (snap.activeVehicleKind == VehicleKind.EXPRESS_TRAIN &&
                    (snap.trainPhase == TrainPhase.ARRIVING_FOREIGN || snap.trainPhase == TrainPhase.DOCKED_FOREIGN))
        )

        // 2. Player's 10x8 Sims 4 lot, floor tiles, walls, hinged doors, windows & exterior roof
        val floorStyle = HomeFloorStyle.entries.firstOrNull { it.name == snap.profile.homeFloorStyle } ?: HomeFloorStyle.OAK_PARQUET
        val wallStyle = HomeWallStyle.entries.firstOrNull { it.name == snap.profile.homeWallStyle } ?: HomeWallStyle.WARM_PLASTER
        val playerInsideHome = !snap.isBuildMode && snap.dockedFerryRoute == null && snap.dockedForeignRoute == null &&
            isInsideHouse(snap.playerX, snap.playerZ, margin = 0.02f)
        val effectiveWallVisibility = if (playerInsideHome && snap.wallVisibility == WallVisibilityMode.FULL) {
            WallVisibilityMode.CUTAWAY
        } else {
            snap.wallVisibility
        }
        val showExteriorRoof = !snap.isBuildMode && snap.wallVisibility == WallVisibilityMode.FULL &&
            !playerInsideHome && dist > 11.5f
        envRenderer.drawHomeLotAndArchitecture(
            vpMatrix = vpMatrix,
            floorStyle = floorStyle,
            wallStyle = wallStyle,
            walls = snap.walls,
            wallVisibility = effectiveWallVisibility,
            isBuildMode = snap.isBuildMode,
            camX = camX,
            camZ = camZ,
            homeTier = snap.profile.homeTier,
            timeSec = snap.timeSec,
            timeMood = snap.timeMood,
            doorOpenAngles = doorOpenAngles,
            showExteriorRoof = showExteriorRoof
        )

        // 3. Detailed 3D Furniture
        for (item in snap.furniture) {
            envRenderer.drawFurnitureItem(
                vpMatrix = vpMatrix,
                item = item,
                isSelected = snap.selectedFurnitureId == item.id,
                isHoveredMove = false,
                timeSec = snap.timeSec
            )
        }

        // 4. Autonomous NPC Sims + Spouse + Child
        for (npc in snap.simNpcs) {
            val npcGenderFrame = when {
                npc.isChild -> "FEMININE"
                npc.npcId in listOf("npc_defne", "npc_zeynep") -> "FEMININE"
                npc.npcId in listOf("npc_mert", "npc_caner") -> "MASCULINE"
                npc.npcId == "npc_emre" -> "MASCULINE"
                npc.outfitStyle == "DRESS" -> "FEMININE"
                else -> "MASCULINE"
            }
            val npcFacialHair = when (npc.npcId) {
                "npc_mert" -> "BEARD"
                "npc_caner" -> "STUBBLE"
                "npc_emre" -> "MUSTACHE"
                else -> "NONE"
            }
            val npcAppear = SimAppearanceParams(
                skinTone = npc.skinTone,
                hairStyle = npc.hairStyle,
                hairColor = npc.hairColor,
                eyeColor = "#3B2D22",
                outfitStyle = npc.outfitStyle,
                outfitColor = npc.outfitColor,
                glassesOn = npc.npcId == "npc_defne" || npc.npcId == "npc_zeynep",
                bodyHeight = if (npc.isChild) 0.68f else npc.bodyHeight,
                bodyBuild = npc.bodyBuild,
                shoulderWidth = 1.0f,
                faceRoundness = 1.0f,
                genderFrame = npcGenderFrame,
                facialHair = npcFacialHair
            )
            val moving = npc.routine == RoutineActivity.STROLL ||
                npc.routine == RoutineActivity.PLAY ||
                npc.routine == RoutineActivity.SHOPPING
            val sleeping = npc.routine == RoutineActivity.SLEEP
            val seated = npc.routine == RoutineActivity.COFFEE || npc.routine == RoutineActivity.WORK
            val npcMood = when {
                npc.romance >= 55 -> com.example.data.model.SimMood.FLIRTY
                npc.routine == RoutineActivity.WORK -> com.example.data.model.SimMood.FOCUSED
                npc.routine == RoutineActivity.PLAY -> com.example.data.model.SimMood.ENERGIZED
                else -> com.example.data.model.SimMood.HAPPY
            }
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = npc.posX,
                y = 0.05f,
                z = npc.posZ,
                facingRad = npc.facing,
                appearance = npcAppear,
                walkPhase = snap.timeSec * 5.2f + npc.posX,
                isMoving = moving,
                isRunning = npc.routine == RoutineActivity.PLAY,
                isSeated = seated,
                isSleeping = sleeping,
                isTalking = snap.talkingNpcId == npc.npcId,
                timeSec = snap.timeSec,
                plumbobColorHex = null,
                mood = npcMood,
                carryingShoppingBag = npc.routine == RoutineActivity.SHOPPING,
                shoppingBagHex = "#2E8B57"
            )
        }

        // 4b. Live Other Writers & Players matching the active district / country (Real-time 3D Presence)
        val peerGroundY = if (snap.dockedFerryRoute != null || snap.dockedForeignRoute != null) 0.08f else 0.05f
        for (other in snap.onlineOthers) {
            if (other.userId == snap.profile.userId ||
                other.userId.trim().equals(snap.profile.userId.trim(), ignoreCase = true) ||
                other.userId.startsWith("npc_") ||
                !isPresenceVisibleInZone(other, snap.dockedFerryRoute, snap.dockedForeignRoute) ||
                (abs(other.posX - snap.playerX) < 0.15f && abs(other.posZ - snap.playerZ) < 0.15f)) continue
            val otherAppear = other.toAppearanceParams()
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = other.posX.toFloat(),
                y = peerGroundY,
                z = other.posZ.toFloat(),
                facingRad = other.facing.toFloat(),
                appearance = otherAppear,
                walkPhase = snap.timeSec * 4.6f + other.posX.toFloat(),
                isMoving = false,
                isRunning = false,
                isSeated = other.seatedTyping,
                isSleeping = false,
                isTalking = false,
                timeSec = snap.timeSec,
                plumbobColorHex = "#2F6E7E", // Signature turquoise plumbob for fellow writers
                mood = SimMood.HAPPY
            )
        }

        // 4c. Animated strolling locals in docked ferry districts (Karaköy, Beşiktaş, Üsküdar, Eminönü, Büyükada)
        snap.dockedFerryRoute?.let { dockedRoute ->
            for (res in ferryDistrictResidentsAt(dockedRoute, snap.timeSec)) {
                val resAppear = SimAppearanceParams(
                    skinTone = res.skinTone,
                    hairStyle = res.hairStyle,
                    hairColor = res.hairColor,
                    eyeColor = "#3B2D22",
                    outfitStyle = res.outfitStyle,
                    outfitColor = res.outfitColor,
                    glassesOn = false,
                    bodyHeight = 0.98f,
                    bodyBuild = 1.0f,
                    shoulderWidth = 1.0f,
                    faceRoundness = 1.0f,
                    genderFrame = if (res.outfitStyle == "DRESS") "FEMININE" else "MASCULINE",
                    facialHair = "NONE"
                )
                simRenderer.drawSim(
                    vpMatrix = vpMatrix,
                    x = res.x,
                    y = 0.08f,
                    z = res.z,
                    facingRad = res.facing,
                    appearance = resAppear,
                    walkPhase = snap.timeSec * 6.4f + res.x,
                    isMoving = res.isMoving,
                    isRunning = false,
                    isSeated = false,
                    isSleeping = false,
                    isTalking = false,
                    timeSec = snap.timeSec,
                    plumbobColorHex = null,
                    mood = SimMood.HAPPY,
                    carryingShoppingBag = res.carryingBag,
                    shoppingBagHex = res.bagColorHex
                )
            }
        }

        // 4d. Animated strolling locals in docked international train destinations
        snap.dockedForeignRoute?.let { foreignRoute ->
            for (res in foreignDistrictResidentsAt(foreignRoute, snap.timeSec)) {
                val resAppear = SimAppearanceParams(
                    skinTone = res.skinTone,
                    hairStyle = res.hairStyle,
                    hairColor = res.hairColor,
                    eyeColor = "#3B2D22",
                    outfitStyle = res.outfitStyle,
                    outfitColor = res.outfitColor,
                    glassesOn = false,
                    bodyHeight = 0.98f,
                    bodyBuild = 1.0f,
                    shoulderWidth = 1.0f,
                    faceRoundness = 1.0f,
                    genderFrame = if (res.outfitStyle == "DRESS") "FEMININE" else "MASCULINE",
                    facialHair = "NONE"
                )
                simRenderer.drawSim(
                    vpMatrix = vpMatrix,
                    x = res.x,
                    y = 0.08f,
                    z = res.z,
                    facingRad = res.facing,
                    appearance = resAppear,
                    walkPhase = snap.timeSec * 6.4f + res.x,
                    isMoving = res.isMoving,
                    isRunning = false,
                    isSeated = false,
                    isSleeping = false,
                    isTalking = false,
                    timeSec = snap.timeSec,
                    plumbobColorHex = null,
                    mood = SimMood.HAPPY,
                    carryingShoppingBag = res.carryingBag,
                    shoppingBagHex = res.bagColorHex
                )
            }
        }

        // 4e. Named Bakkal Amca & Esnaf shopkeepers standing beside produce crates / bakeries with bib aprons
        val visibleShopkeepers = when {
            snap.dockedForeignRoute != null -> shopkeepersForForeignRoute(snap.dockedForeignRoute)
            snap.dockedFerryRoute != null -> shopkeepersForFerryRoute(snap.dockedFerryRoute)
            else -> listOf(modaShopkeeper())
        }
        val currentResidents = when {
            snap.dockedForeignRoute != null -> foreignDistrictResidentsAt(snap.dockedForeignRoute, snap.timeSec)
            snap.dockedFerryRoute != null -> ferryDistrictResidentsAt(snap.dockedFerryRoute, snap.timeSec)
            else -> emptyList()
        }
        for (keeper in visibleShopkeepers) {
            val playerNear = hypot(snap.playerX - keeper.x, snap.playerZ - keeper.z) < 4.2f
            val npcNear = snap.simNpcs.any { hypot(it.posX - keeper.x, it.posZ - keeper.z) < 3.6f }
            val residentNear = currentResidents.any {
                (it.currentShopId == keeper.shopId || hypot(it.x - keeper.x, it.z - keeper.z) < 3.4f) &&
                    hypot(it.x - keeper.x, it.z - keeper.z) < 3.6f
            }
            val isGreeting = playerNear || npcNear || residentNear
            val keeperAppear = SimAppearanceParams(
                skinTone = keeper.skinTone,
                hairStyle = keeper.hairStyle,
                hairColor = keeper.hairColor,
                eyeColor = "#3B2D22",
                outfitStyle = keeper.outfitStyle,
                outfitColor = keeper.outfitColor,
                glassesOn = keeper.id == "keeper_moda" || keeper.id == "keeper_eminonu",
                bodyHeight = 0.99f,
                bodyBuild = 1.06f,
                shoulderWidth = 1.02f,
                faceRoundness = 1.05f,
                genderFrame = keeper.genderFrame,
                facialHair = keeper.facialHair
            )
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = keeper.x,
                y = if (snap.dockedFerryRoute != null || snap.dockedForeignRoute != null) 0.08f else 0.05f,
                z = keeper.z,
                facingRad = keeper.facing,
                appearance = keeperAppear,
                walkPhase = snap.timeSec * 1.4f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = isGreeting,
                timeSec = snap.timeSec,
                plumbobColorHex = if (playerNear) "#D4882A" else null,
                mood = SimMood.HAPPY,
                apronColorHex = keeper.apronColorHex
            )
        }

        // 4f. Fictional City Council politicians outside Moda Meclis Konağı plaza
        if (snap.dockedFerryRoute == null && snap.dockedForeignRoute == null) {
            for (pol in FICTIONAL_POLITICIANS) {
                val playerNear = hypot(snap.playerX - pol.worldX, snap.playerZ - pol.worldZ) < 3.4f
                val polAppear = SimAppearanceParams(
                    skinTone = pol.skinTone,
                    hairStyle = pol.hairStyle,
                    hairColor = pol.hairColor,
                    eyeColor = "#2E241C",
                    outfitStyle = pol.outfitStyle,
                    outfitColor = pol.outfitColor,
                    glassesOn = pol.glassesOn,
                    genderFrame = pol.genderFrame,
                    facialHair = pol.facialHair
                )
                simRenderer.drawSim(
                    vpMatrix = vpMatrix,
                    x = pol.worldX,
                    y = 0.05f,
                    z = pol.worldZ,
                    facingRad = pol.facing,
                    appearance = polAppear,
                    walkPhase = snap.timeSec * 1.2f + pol.worldX,
                    isMoving = false,
                    isRunning = false,
                    isSeated = false,
                    isSleeping = false,
                    isTalking = playerNear,
                    timeSec = snap.timeSec,
                    plumbobColorHex = if (playerNear) "#245C73" else null,
                    mood = SimMood.INSPIRED
                )
            }
        }

        // 5. Active Player Sim with anatomical customization + floating Plumbob
        // (Hidden inside car/taxi cabin; shown standing on upper deck when riding the ferry!)
        val inCarCabin = snap.activeVehicleKind == VehicleKind.CAR ||
            snap.activeVehicleKind == VehicleKind.TAXI ||
            snap.activeVehicleKind == VehicleKind.MINIBUS
        if (!snap.isBuildMode && !inCarCabin) {
            val p = snap.profile
            val playerAppear = p.toAppearanceParams()
            val playerY = when (snap.activeVehicleKind) {
                VehicleKind.FERRY -> 0.72f + snap.activeVehicleBob
                VehicleKind.EXPRESS_TRAIN -> 0.78f + snap.activeVehicleBob
                else -> 0.05f
            }
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = snap.playerX,
                y = playerY,
                z = snap.playerZ,
                facingRad = snap.playerFacing,
                appearance = playerAppear,
                walkPhase = snap.walkPhase,
                isMoving = snap.isMoving,
                isRunning = snap.isRunning,
                isSeated = snap.isSeated,
                isSleeping = snap.isSleeping,
                isTalking = snap.isPlayerTalking,
                timeSec = snap.timeSec,
                plumbobColorHex = snap.simMood.plumbobHex,
                mood = snap.simMood,
                isBathing = snap.isBathing,
                carryingShoppingBag = snap.playerCarryingBag && !inCarCabin,
                shoppingBagHex = snap.playerBagColorHex
            )
        }

        // 6. Lightweight 3D rain streaks around the active camera focus when WeatherKind.RAIN
        if (snap.weatherKind == WeatherKind.RAIN) {
            drawRainEffect(targetX, targetZ, snap.timeSec)
        }
    }

    private fun drawRainEffect(centerX: Float, centerZ: Float, timeSec: Float) {
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(false)
        val rainColor = floatArrayOf(0.76f, 0.86f, 0.96f, 0.36f)
        for (i in 0 until 44) {
            val seedA = (i * 37.3f) % 19.0f - 9.5f
            val seedB = (i * 53.7f) % 19.0f - 9.5f
            val speed = 11.5f + (i % 5) * 1.4f
            val fall = (timeSec * speed + i * 1.7f) % 11.0f
            val rx = centerX + seedA + sin(timeSec * 0.6f + i) * 0.25f
            val rz = centerZ + seedB
            val ry = 10.5f - fall
            val m = shader.buildModelMatrix(
                tx = rx,
                ty = ry,
                tz = rz,
                rotZDeg = 8f,
                sx = 0.022f,
                sy = 0.62f,
                sz = 0.022f
            )
            shader.drawMesh(meshes.cube, vpMatrix, m, rainColor, specular = 0.1f, emission = 0.18f)
        }
        GLES20.glDepthMask(true)
        GLES20.glDisable(GLES20.GL_BLEND)
    }

    private fun drawInteriorScene(snap: WorldRenderSnapshot, interior: ActiveBuildingInterior) {
        GLES20.glClearColor(0.16f, 0.14f, 0.12f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val targetX = snap.playerX * 0.45f
        val targetY = 1.15f
        val targetZ = snap.playerZ * 0.45f
        val dist = (9.6f / snap.cameraZoom.coerceIn(0.65f, 1.85f)).coerceIn(5.4f, 13.8f)
        val pitch = (0.62f + snap.cameraPitchOffset * 0.6f).coerceIn(0.42f, 1.05f)
        val yaw = (snap.cameraYaw).coerceIn(-0.95f, 0.95f)
        val horiz = dist * cos(pitch)
        val camX = targetX + sin(yaw) * horiz
        val camY = targetY + dist * sin(pitch)
        val camZ = targetZ + cos(yaw) * horiz
        camPos[0] = camX; camPos[1] = camY; camPos[2] = camZ

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invVpMatrix, 0, vpMatrix, 0)

        shader.use()
        shader.setEnvironment(
            sunDir = floatArrayOf(0.25f, 0.92f, 0.30f),
            sunColor = floatArrayOf(1.00f, 0.93f, 0.80f),
            skyColor = floatArrayOf(0.95f, 0.86f, 0.72f),
            groundColor = floatArrayOf(0.46f, 0.38f, 0.30f),
            camPos = camPos,
            fogColor = floatArrayOf(0.16f, 0.14f, 0.12f),
            fogStart = 24f,
            fogEnd = 52f
        )

        // 1. Cutaway room architecture, shelves, counter, fridge & lamps
        envRenderer.drawBuildingInterior(
            vpMatrix = vpMatrix,
            interior = interior,
            playerX = snap.playerX,
            playerZ = snap.playerZ,
            timeSec = snap.timeSec
        )

        // 2. Indoor Shopkeeper behind counter
        interior.shopkeeper?.let { keeper ->
            val playerNear = hypot(snap.playerX + 2.1f, snap.playerZ + 1.3f) < 2.8f
            val keeperAppear = SimAppearanceParams(
                skinTone = keeper.skinTone,
                hairStyle = keeper.hairStyle,
                hairColor = keeper.hairColor,
                eyeColor = "#3B2D22",
                outfitStyle = keeper.outfitStyle,
                outfitColor = keeper.outfitColor,
                glassesOn = keeper.id == "keeper_moda" || keeper.id == "keeper_eminonu",
                bodyHeight = 0.99f,
                bodyBuild = 1.06f,
                shoulderWidth = 1.02f,
                faceRoundness = 1.05f,
                genderFrame = keeper.genderFrame,
                facialHair = keeper.facialHair
            )
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -2.15f,
                y = 0.04f,
                z = -2.68f,
                facingRad = 0f,
                appearance = keeperAppear,
                walkPhase = snap.timeSec * 1.4f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = playerNear,
                timeSec = snap.timeSec,
                plumbobColorHex = if (playerNear) "#D4882A" else null,
                mood = SimMood.HAPPY,
                apronColorHex = keeper.apronColorHex
            )
        }

        // 3. Host Sim inside visited PLAYER_HOME, councilor inside CITY_COUNCIL, or one cozy indoor browsing patron
        val host = interior.hostPresence
        if (interior.kind == InteriorKind.PLAYER_HOME && host != null) {
            val hostNear = hypot(snap.playerX + 1.35f, snap.playerZ + 1.15f) < 2.6f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -1.35f,
                y = 0.04f,
                z = -1.25f,
                facingRad = 0.25f,
                appearance = host.toAppearanceParams(),
                walkPhase = snap.timeSec * 1.5f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = hostNear,
                timeSec = snap.timeSec,
                plumbobColorHex = "#2F6E7E",
                mood = SimMood.HAPPY
            )
        } else if (interior.kind == InteriorKind.CITY_COUNCIL) {
            val speaker = FICTIONAL_POLITICIANS.first()
            val nearSpeaker = hypot(snap.playerX + 1.95f, snap.playerZ + 1.25f) < 2.7f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -1.95f,
                y = 0.04f,
                z = -2.75f,
                facingRad = 0f,
                appearance = SimAppearanceParams(
                    skinTone = speaker.skinTone,
                    hairStyle = speaker.hairStyle,
                    hairColor = speaker.hairColor,
                    outfitStyle = speaker.outfitStyle,
                    outfitColor = speaker.outfitColor,
                    glassesOn = speaker.glassesOn,
                    genderFrame = speaker.genderFrame
                ),
                walkPhase = snap.timeSec * 1.3f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = nearSpeaker,
                timeSec = snap.timeSec,
                plumbobColorHex = if (nearSpeaker) "#245C73" else null,
                mood = SimMood.INSPIRED
            )
        } else if (interior.kind == InteriorKind.APARTMENT_LOBBY) {
            val nearConcierge = hypot(snap.playerX + 0.35f, snap.playerZ + 1.85f) < 2.8f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -1.65f,
                y = 0.04f,
                z = -1.25f,
                facingRad = 0.35f,
                appearance = SimAppearanceParams(
                    skinTone = "#D9AC8B",
                    hairStyle = "SHORT",
                    hairColor = "#4A4644",
                    outfitStyle = "CARDIGAN",
                    outfitColor = "#2E5468",
                    glassesOn = true,
                    genderFrame = "MASCULINE",
                    facialHair = "MUSTACHE"
                ),
                walkPhase = snap.timeSec * 1.2f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = nearConcierge,
                timeSec = snap.timeSec,
                plumbobColorHex = if (nearConcierge) "#D4882A" else null,
                mood = SimMood.HAPPY
            )
        } else if (interior.kind == InteriorKind.LIBRARY) {
            val nearLibrarian = hypot(snap.playerX + 2.15f, snap.playerZ + 1.25f) < 2.8f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -2.15f,
                y = 0.04f,
                z = -2.75f,
                facingRad = 0f,
                appearance = SimAppearanceParams(
                    skinTone = "#EAC4A6",
                    hairStyle = "BUN",
                    hairColor = "#3B2820",
                    outfitStyle = "CARDIGAN",
                    outfitColor = "#2E5468",
                    glassesOn = true,
                    genderFrame = "FEMININE"
                ),
                walkPhase = snap.timeSec * 1.1f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = nearLibrarian,
                timeSec = snap.timeSec,
                plumbobColorHex = if (nearLibrarian) "#2F6E7E" else null,
                mood = SimMood.FOCUSED
            )
        } else if (interior.kind == InteriorKind.RESTAURANT) {
            val nearChef = hypot(snap.playerX + 1.95f, snap.playerZ + 1.25f) < 2.8f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -2.05f,
                y = 0.04f,
                z = -2.75f,
                facingRad = 0f,
                appearance = SimAppearanceParams(
                    skinTone = "#D5A07E",
                    hairStyle = "SHORT",
                    hairColor = "#261E19",
                    outfitStyle = "SHIRT",
                    outfitColor = "#F8F6F2",
                    genderFrame = "MASCULINE",
                    facialHair = "BEARD"
                ),
                walkPhase = snap.timeSec * 1.8f,
                isMoving = false,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = nearChef,
                timeSec = snap.timeSec,
                plumbobColorHex = if (nearChef) "#C99A4E" else null,
                mood = SimMood.INSPIRED,
                apronColorHex = "#8D342E"
            )
        } else {
            val patronOffset = sin(snap.timeSec * 0.55f) * 0.45f
            simRenderer.drawSim(
                vpMatrix = vpMatrix,
                x = -0.35f + patronOffset,
                y = 0.04f,
                z = -2.35f,
                facingRad = 3.14f,
                appearance = SimAppearanceParams(
                    skinTone = "#EAC4A6",
                    hairStyle = "WAVY",
                    hairColor = "#3E2723",
                    outfitStyle = "CARDIGAN",
                    outfitColor = "#2F6E7E"
                ),
                walkPhase = snap.timeSec * 2.1f,
                isMoving = abs(cos(snap.timeSec * 0.55f)) > 0.35f,
                isRunning = false,
                isSeated = false,
                isSleeping = false,
                isTalking = false,
                timeSec = snap.timeSec,
                plumbobColorHex = null,
                mood = SimMood.HAPPY,
                carryingShoppingBag = true,
                shoppingBagHex = "#2E8B57"
            )
        }

        // 4. Active Player inside the building (carries shopping bag once bought!)
        simRenderer.drawSim(
            vpMatrix = vpMatrix,
            x = snap.playerX,
            y = 0.04f,
            z = snap.playerZ,
            facingRad = snap.playerFacing,
            appearance = snap.profile.toAppearanceParams(),
            walkPhase = snap.walkPhase,
            isMoving = snap.isMoving,
            isRunning = snap.isRunning,
            isSeated = snap.isSeated,
            isSleeping = false,
            isTalking = false,
            timeSec = snap.timeSec,
            plumbobColorHex = snap.simMood.plumbobHex,
            mood = snap.simMood,
            isBathing = false,
            carryingShoppingBag = snap.playerCarryingBag,
            shoppingBagHex = snap.playerBagColorHex
        )
    }

    fun pickWorldTarget(screenX: Float, screenY: Float): RayPickResult? {
        val snap = snapshot ?: return null
        val inv = invVpMatrix.copyOf()
        val ray = GlMath.unprojectRay(screenX, screenY, viewW, viewH, inv) ?: return null

        // Indoor walkable interior picking: host / shopkeeper -> interactive stations -> indoor floor walk
        val activeInterior = snap.activeInterior
        if (activeInterior != null) {
            if (activeInterior.kind == InteriorKind.PLAYER_HOME && activeInterior.hostPresence != null) {
                val ht = GlMath.rayIntersectBox(ray, -1.95f, 0f, -1.85f, -0.75f, 2.05f, -0.65f)
                if (ht != null) return RayPickResult.PickedOnlinePlayer(activeInterior.hostPresence)
            }
            if (activeInterior.kind == InteriorKind.CITY_COUNCIL) {
                val pt = GlMath.rayIntersectBox(ray, -2.55f, 0f, -3.35f, -1.35f, 2.05f, -2.15f)
                if (pt != null) return RayPickResult.PickedPolitician(FICTIONAL_POLITICIANS.first())
            }
            activeInterior.shopkeeper?.let { keeper ->
                val kt = GlMath.rayIntersectBox(ray, -2.75f, 0f, -3.25f, -1.55f, 2.05f, -2.05f)
                if (kt != null) return RayPickResult.PickedShopkeeper(keeper)
            }
            var bestStT = Float.MAX_VALUE
            var bestSt: InteriorStation? = null
            for (st in activeInterior.stations) {
                val r = if (st.kind == InteriorStationKind.EXIT_DOOR) 0.95f else 0.92f
                val t = GlMath.rayIntersectBox(ray, st.x - r, 0f, st.z - r, st.x + r, 2.1f, st.z + r)
                if (t != null && t < bestStT) {
                    bestStT = t
                    bestSt = st
                }
            }
            if (bestSt != null) return RayPickResult.PickedInteriorStation(bestSt)
            val ground = GlMath.rayIntersectGround(ray, 0.04f) ?: return null
            return RayPickResult.PickedGround(
                ground.first.coerceIn(INTERIOR_MIN_X, INTERIOR_MAX_X),
                ground.second.coerceIn(INTERIOR_MIN_Z, INTERIOR_MAX_Z)
            )
        }

        // In Build Mode: ray-pick standing 3D wall segments AND furniture by closest ray distance, then fallback to floor grid edges/tiles
        if (snap.isBuildMode) {
            val wallRayHit = pickStandingWallSegment(ray, snap.walls, snap.wallVisibility, camPos[0], camPos[2])
            val furnRayHit = pickFurnitureWithDist(ray, snap.furniture)
            when {
                wallRayHit != null && furnRayHit != null -> {
                    return if (wallRayHit.first <= furnRayHit.first) wallRayHit.second else RayPickResult.PickedFurniture(furnRayHit.second)
                }
                wallRayHit != null -> return wallRayHit.second
                furnRayHit != null -> return RayPickResult.PickedFurniture(furnRayHit.second)
            }

            val groundHit = GlMath.rayIntersectGround(ray, 0.05f)
            if (groundHit != null) {
                val (gxWorld, gzWorld) = groundHit
                val wallPick = findClosestWallEdge(gxWorld, gzWorld, snap.walls)
                if (wallPick != null) return wallPick
                val tile = worldToHomeGrid(gxWorld, gzWorld)
                if (tile != null) return RayPickResult.PickedHomeTile(tile.first, tile.second)
            }
            return null
        }

        // Live Mode: check Sims, then Furniture, then Venues, then Ground walk point
        var bestT = Float.MAX_VALUE
        var bestNpc: SimNpcState? = null
        for (npc in snap.simNpcs) {
            val t = GlMath.rayIntersectBox(
                ray,
                npc.posX - 0.55f, 0f, npc.posZ - 0.55f,
                npc.posX + 0.55f, 2.0f, npc.posZ + 0.55f
            )
            if (t != null && t < bestT) {
                bestT = t
                bestNpc = npc
            }
        }
        if (bestNpc != null) return RayPickResult.PickedSim(bestNpc)

        // Online players visible in the current district / country
        var bestOnlineT = Float.MAX_VALUE
        var bestOnline: PlayerPresence? = null
        for (other in snap.onlineOthers) {
            if (other.userId == snap.profile.userId ||
                other.userId.startsWith("npc_") ||
                !isPresenceVisibleInZone(other, snap.dockedFerryRoute, snap.dockedForeignRoute)) continue
            val ox = other.posX.toFloat()
            val oz = other.posZ.toFloat()
            val t = GlMath.rayIntersectBox(
                ray,
                ox - 0.62f, 0f, oz - 0.62f,
                ox + 0.62f, 2.1f, oz + 0.62f
            )
            if (t != null && t < bestOnlineT) {
                bestOnlineT = t
                bestOnline = other
            }
        }
        if (bestOnline != null) return RayPickResult.PickedOnlinePlayer(bestOnline)

        // Named Bakkal Amca & Esnaf shopkeepers (Moda, ferry districts, and foreign cities)
        val shopkeepersForPick = when {
            snap.dockedForeignRoute != null -> shopkeepersForForeignRoute(snap.dockedForeignRoute)
            snap.dockedFerryRoute != null -> shopkeepersForFerryRoute(snap.dockedFerryRoute)
            else -> listOf(modaShopkeeper())
        }
        var bestKeeperT = Float.MAX_VALUE
        var bestKeeper: ShopkeeperSpec? = null
        for (keeper in shopkeepersForPick) {
            val t = GlMath.rayIntersectBox(
                ray,
                keeper.x - 0.65f, 0f, keeper.z - 0.65f,
                keeper.x + 0.65f, 2.1f, keeper.z + 0.65f
            )
            if (t != null && t < bestKeeperT) {
                bestKeeperT = t
                bestKeeper = keeper
            }
        }
        if (bestKeeper != null) return RayPickResult.PickedShopkeeper(bestKeeper)

        // Fictional council politicians in Moda
        if (snap.dockedFerryRoute == null && snap.dockedForeignRoute == null) {
            var bestPolT = Float.MAX_VALUE
            var bestPol: FictionalPolitician? = null
            for (pol in FICTIONAL_POLITICIANS) {
                val t = GlMath.rayIntersectBox(
                    ray,
                    pol.worldX - 0.62f, 0f, pol.worldZ - 0.62f,
                    pol.worldX + 0.62f, 2.1f, pol.worldZ + 0.62f
                )
                if (t != null && t < bestPolT) {
                    bestPolT = t
                    bestPol = pol
                }
            }
            if (bestPol != null) return RayPickResult.PickedPolitician(bestPol)
        }

        // Docked ferry / foreign district strolling & shopping locals
        val residentsForPick = when {
            snap.dockedForeignRoute != null -> foreignDistrictResidentsAt(snap.dockedForeignRoute, snap.timeSec)
            snap.dockedFerryRoute != null -> ferryDistrictResidentsAt(snap.dockedFerryRoute, snap.timeSec)
            else -> emptyList()
        }
        var bestResT = Float.MAX_VALUE
        var bestResident: FerryResidentSnapshot? = null
        for (res in residentsForPick) {
            val t = GlMath.rayIntersectBox(
                ray,
                res.x - 0.60f, 0f, res.z - 0.60f,
                res.x + 0.60f, 2.0f, res.z + 0.60f
            )
            if (t != null && t < bestResT) {
                bestResT = t
                bestResident = res
            }
        }
        if (bestResident != null) return RayPickResult.PickedResident(bestResident)

        // Street cats
        for (cat in snap.cats) {
            val t = GlMath.rayIntersectBox(
                ray,
                cat.posX - 0.50f, 0f, cat.posZ - 0.50f,
                cat.posX + 0.50f, 0.85f, cat.posZ + 0.50f
            )
            if (t != null) return RayPickResult.PickedCat(cat)
        }

        // Driveable cars, taxis, rideable ferries & express train
        for (v in snap.vehicles) {
            if (v.kind == VehicleKind.TRAM) continue
            val half = when (v.kind) {
                VehicleKind.FERRY -> 3.8f
                VehicleKind.EXPRESS_TRAIN -> 5.6f
                else -> 1.8f
            }
            val hMax = when (v.kind) {
                VehicleKind.FERRY -> 3.2f
                VehicleKind.EXPRESS_TRAIN -> 2.8f
                else -> 1.9f
            }
            val t = GlMath.rayIntersectBox(
                ray,
                v.x - half, 0f, v.z - half,
                v.x + half, hMax, v.z + half
            )
            if (t != null) return RayPickResult.PickedVehicle(v)
        }

        if (snap.dockedForeignRoute != null) {
            var bestT = Float.MAX_VALUE
            var bestSpot: ForeignDistrictSpot? = null
            for (spot in foreignSpotsForRoute(snap.dockedForeignRoute)) {
                val hitT = GlMath.rayIntersectBox(
                    ray,
                    spot.x - spot.width * 0.52f, 0f, spot.z - spot.depth * 0.52f,
                    spot.x + spot.width * 0.52f, (spot.height + 0.8f).coerceAtLeast(2.2f), spot.z + spot.depth * 0.52f
                )
                if (hitT != null && hitT < bestT) {
                    bestT = hitT
                    bestSpot = spot
                }
            }
            if (bestSpot != null) return RayPickResult.PickedForeignVenueSpot(bestSpot)
        } else if (snap.dockedFerryRoute != null) {
            var bestT = Float.MAX_VALUE
            var bestSpot: FerryDistrictSpot? = null
            for (spot in ferrySpotsForRoute(snap.dockedFerryRoute)) {
                val hitT = GlMath.rayIntersectBox(
                    ray,
                    spot.x - spot.width * 0.52f, 0f, spot.z - spot.depth * 0.52f,
                    spot.x + spot.width * 0.52f, (spot.height + 0.8f).coerceAtLeast(1.8f), spot.z + spot.depth * 0.52f
                )
                if (hitT != null && hitT < bestT) {
                    bestT = hitT
                    bestSpot = spot
                }
            }
            if (bestSpot != null) return RayPickResult.PickedFerryVenueSpot(bestSpot)
        } else {
            val doorHit = pickLiveDoor(ray, snap.walls)
            val furnHit = pickFurnitureWithDist(ray, snap.furniture)
            when {
                doorHit != null && furnHit != null -> {
                    return if (doorHit.first <= furnHit.first) RayPickResult.PickedDoor(doorHit.second)
                    else RayPickResult.PickedFurniture(furnHit.second)
                }
                doorHit != null -> return RayPickResult.PickedDoor(doorHit.second)
                furnHit != null -> return RayPickResult.PickedFurniture(furnHit.second)
            }

            if (snap.profile.homeTier >= 4) {
                val poolT = GlMath.rayIntersectBox(
                    ray,
                    POOL_CENTER_X - POOL_HALF_W - 0.35f, 0f, POOL_CENTER_Z - POOL_HALF_D - 0.35f,
                    POOL_CENTER_X + POOL_HALF_W + 0.35f, 0.9f, POOL_CENTER_Z + POOL_HALF_D + 0.35f
                )
                if (poolT != null) return RayPickResult.PickedPool
            }

            for (venue in DistrictVenue.entries) {
                val t = GlMath.rayIntersectBox(
                    ray,
                    venue.x - venue.width * 0.5f, 0f, venue.z - venue.depth * 0.5f,
                    venue.x + venue.width * 0.5f, venue.height + 0.8f, venue.z + venue.depth * 0.5f
                )
                if (t != null) return RayPickResult.PickedVenue(venue)
            }
        }

        val ground = GlMath.rayIntersectGround(ray, 0.05f) ?: return null
        return RayPickResult.PickedGround(ground.first, ground.second)
    }

    private fun pickLiveDoor(ray: Ray3D, walls: List<HomeWallSegment>): Pair<Float, HomeWallSegment>? {
        var bestT = Float.MAX_VALUE
        var bestDoor: HomeWallSegment? = null
        val halfSpan = HOME_TILE_SIZE * 0.48f
        val halfThick = 0.28f
        for (w in walls) {
            if (w.kind != WallKind.DOOR) continue
            val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
            val hx = if (w.orientation == WallOrientation.NORTH) halfSpan else halfThick
            val hz = if (w.orientation == WallOrientation.NORTH) halfThick else halfSpan
            val t = GlMath.rayIntersectBox(ray, wx - hx, 0f, wz - hz, wx + hx, 2.35f, wz + hz)
            if (t != null && t < bestT) {
                bestT = t
                bestDoor = w
            }
        }
        return bestDoor?.let { bestT to it }
    }

    private fun pickStandingWallSegment(
        ray: Ray3D,
        walls: List<HomeWallSegment>,
        wallVisibility: WallVisibilityMode,
        camX: Float,
        camZ: Float
    ): Pair<Float, RayPickResult.PickedWallEdge>? {
        var bestT = Float.MAX_VALUE
        var bestHit: RayPickResult.PickedWallEdge? = null
        val camVecX = camX - HOME_LOT_CENTER_X
        val camVecZ = camZ - HOME_LOT_CENTER_Z
        val halfSpan = HOME_TILE_SIZE * 0.5f + 0.08f
        val halfThick = 0.24f // generous touch margin for tapping walls
        for (w in walls) {
            val (wx, wz) = wallEdgeWorldCenter(w.gridX, w.gridZ, w.orientation)
            val dot = (wx - HOME_LOT_CENTER_X) * camVecX + (wz - HOME_LOT_CENTER_Z) * camVecZ
            val isFrontFacing = dot > 10.5f
            val wallH = when (wallVisibility) {
                WallVisibilityMode.FULL -> 2.75f
                WallVisibilityMode.DOWN -> 0.48f
                WallVisibilityMode.CUTAWAY -> if (isFrontFacing) 0.58f else 2.75f
            }
            val hx = if (w.orientation == WallOrientation.NORTH) halfSpan else halfThick
            val hz = if (w.orientation == WallOrientation.NORTH) halfThick else halfSpan
            val t = GlMath.rayIntersectBox(ray, wx - hx, 0f, wz - hz, wx + hx, wallH, wz + hz)
            if (t != null && t < bestT) {
                bestT = t
                bestHit = RayPickResult.PickedWallEdge(w.gridX, w.gridZ, w.orientation, w)
            }
        }
        return bestHit?.let { bestT to it }
    }

    private fun pickFurnitureWithDist(ray: Ray3D, items: List<PlacedFurniture>): Pair<Float, PlacedFurniture>? {
        var bestT = Float.MAX_VALUE
        var best: PlacedFurniture? = null
        for (item in items) {
            val (fx, fz) = homeGridToWorld(item.gridX, item.gridZ)
            val half = HOME_TILE_SIZE * 0.44f
            val t = GlMath.rayIntersectBox(
                ray,
                fx - half, 0f, fz - half,
                fx + half, 1.65f, fz + half
            )
            if (t != null && t < bestT) {
                bestT = t
                best = item
            }
        }
        return best?.let { bestT to it }
    }

    private fun pickFurniture(ray: Ray3D, items: List<PlacedFurniture>): PlacedFurniture? {
        var bestT = Float.MAX_VALUE
        var best: PlacedFurniture? = null
        for (item in items) {
            val (fx, fz) = homeGridToWorld(item.gridX, item.gridZ)
            val half = HOME_TILE_SIZE * 0.44f
            val t = GlMath.rayIntersectBox(
                ray,
                fx - half, 0f, fz - half,
                fx + half, 1.65f, fz + half
            )
            if (t != null && t < bestT) {
                bestT = t
                best = item
            }
        }
        return best
    }

    private fun findClosestWallEdge(wx: Float, wz: Float, walls: List<HomeWallSegment>): RayPickResult.PickedWallEdge? {
        val minX = HOME_LOT_CENTER_X - HOME_LOT_WIDTH * 0.5f
        val minZ = HOME_LOT_CENTER_Z - HOME_LOT_DEPTH * 0.5f
        val maxX = minX + HOME_LOT_WIDTH
        val maxZ = minZ + HOME_LOT_DEPTH
        if (wx < minX - 0.5f || wx > maxX + 0.5f || wz < minZ - 0.5f || wz > maxZ + 0.5f) return null

        val fx = (wx - minX) / HOME_TILE_SIZE
        val fz = (wz - minZ) / HOME_TILE_SIZE
        val nearXLine = kotlin.math.round(fx).toInt().coerceIn(0, HOME_GRID_COLS)
        val nearZLine = kotlin.math.round(fz).toInt().coerceIn(0, HOME_GRID_ROWS)
        val distToVertical = abs(fx - nearXLine)
        val distToHorizontal = abs(fz - nearZLine)

        val threshold = 0.24f
        if (distToHorizontal < threshold && distToHorizontal <= distToVertical) {
            val gx = fx.toInt().coerceIn(0, HOME_GRID_COLS - 1)
            val existing = walls.firstOrNull { it.orientation == WallOrientation.NORTH && it.gridX == gx && it.gridZ == nearZLine }
            return RayPickResult.PickedWallEdge(gx, nearZLine, WallOrientation.NORTH, existing)
        }
        if (distToVertical < threshold) {
            val gz = fz.toInt().coerceIn(0, HOME_GRID_ROWS - 1)
            val existing = walls.firstOrNull { it.orientation == WallOrientation.WEST && it.gridX == nearXLine && it.gridZ == gz }
            return RayPickResult.PickedWallEdge(nearXLine, gz, WallOrientation.WEST, existing)
        }
        return null
    }

    private data class LightEnv(
        val r: Float, val g: Float, val b: Float,
        val sunDir: FloatArray, val sunCol: FloatArray,
        val skyAmb: FloatArray, val gndAmb: FloatArray
    )

    private fun lightingForTime(
        mood: TimeMood,
        specialDay: SpecialDayTheme = SpecialDayTheme.NONE,
        foreignRoute: InternationalTrainRoute? = null,
        weatherKind: WeatherKind = WeatherKind.CLEAR
    ): LightEnv {
        val base = when (mood) {
            TimeMood.MORNING -> LightEnv(
                0.60f, 0.80f, 0.94f,
                floatArrayOf(0.55f, 0.82f, 0.42f),
                floatArrayOf(1.00f, 0.97f, 0.90f),
                floatArrayOf(0.68f, 0.82f, 0.98f),
                floatArrayOf(0.46f, 0.42f, 0.36f)
            )
            TimeMood.GOLDEN -> LightEnv(
                0.86f, 0.64f, 0.50f,
                floatArrayOf(-0.68f, 0.45f, 0.58f),
                floatArrayOf(1.00f, 0.74f, 0.48f),
                floatArrayOf(0.84f, 0.64f, 0.68f),
                floatArrayOf(0.42f, 0.32f, 0.28f)
            )
            TimeMood.NIGHT -> LightEnv(
                0.10f, 0.14f, 0.24f,
                floatArrayOf(0.35f, 0.76f, -0.52f),
                floatArrayOf(0.46f, 0.54f, 0.76f),
                floatArrayOf(0.24f, 0.30f, 0.46f),
                floatArrayOf(0.16f, 0.16f, 0.22f)
            )
        }
        val weatherAdjusted = when (weatherKind) {
            WeatherKind.CLEAR -> base
            WeatherKind.CLOUDY -> base.copy(
                r = base.r * 0.82f + 0.12f,
                g = base.g * 0.82f + 0.13f,
                b = base.b * 0.84f + 0.14f,
                sunCol = floatArrayOf(base.sunCol[0] * 0.76f, base.sunCol[1] * 0.78f, base.sunCol[2] * 0.82f)
            )
            WeatherKind.RAIN -> base.copy(
                r = (base.r * 0.58f + 0.08f).coerceIn(0.06f, 0.55f),
                g = (base.g * 0.62f + 0.10f).coerceIn(0.08f, 0.60f),
                b = (base.b * 0.70f + 0.14f).coerceIn(0.14f, 0.68f),
                sunCol = floatArrayOf(base.sunCol[0] * 0.58f, base.sunCol[1] * 0.64f, base.sunCol[2] * 0.74f),
                skyAmb = floatArrayOf(base.skyAmb[0] * 0.78f, base.skyAmb[1] * 0.82f, base.skyAmb[2] * 0.90f)
            )
        }
        if (foreignRoute != null && mood != TimeMood.NIGHT) {
            return when (foreignRoute) {
                InternationalTrainRoute.PARIS_MILAN -> weatherAdjusted.copy(r = (weatherAdjusted.r + 0.08f).coerceAtMost(1f), g = (weatherAdjusted.g - 0.02f).coerceAtLeast(0f), b = (weatherAdjusted.b + 0.06f).coerceAtMost(1f))
                InternationalTrainRoute.VIENNA_BUDAPEST -> weatherAdjusted.copy(r = (weatherAdjusted.r + 0.06f).coerceAtMost(1f), g = (weatherAdjusted.g + 0.03f).coerceAtMost(1f))
                InternationalTrainRoute.SOFIA_BUCHAREST -> weatherAdjusted.copy(g = (weatherAdjusted.g + 0.05f).coerceAtMost(1f), b = (weatherAdjusted.b + 0.04f).coerceAtMost(1f))
                InternationalTrainRoute.TBILISI_BAKU -> weatherAdjusted.copy(r = (weatherAdjusted.r + 0.04f).coerceAtMost(1f), b = (weatherAdjusted.b + 0.05f).coerceAtMost(1f))
            }
        }
        return when {
            specialDay.isRomanticDay && mood != TimeMood.NIGHT ->
                weatherAdjusted.copy(r = (weatherAdjusted.r + 0.08f).coerceAtMost(1f), g = (weatherAdjusted.g - 0.02f).coerceAtLeast(0f), b = (weatherAdjusted.b + 0.03f).coerceAtMost(1f))
            specialDay.isReligiousEid && mood == TimeMood.GOLDEN ->
                weatherAdjusted.copy(r = (weatherAdjusted.r + 0.05f).coerceAtMost(1f), g = (weatherAdjusted.g + 0.04f).coerceAtMost(1f))
            specialDay.isNationalHoliday && mood == TimeMood.NIGHT ->
                weatherAdjusted.copy(r = (weatherAdjusted.r + 0.05f).coerceAtMost(1f), g = (weatherAdjusted.g + 0.02f).coerceAtMost(1f), b = (weatherAdjusted.b + 0.04f).coerceAtMost(1f))
            else -> weatherAdjusted
        }
    }
}
