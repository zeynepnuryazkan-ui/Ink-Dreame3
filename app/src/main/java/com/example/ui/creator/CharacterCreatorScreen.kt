package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import com.example.data.model.BodyFrame
import com.example.data.model.ClothingPreference
import com.example.data.model.GenderIdentity
import com.example.data.model.LiteraryBackground
import com.example.data.model.PlayerProfile
import com.example.data.model.SavedCharacter
import com.example.data.model.SimAspiration
import com.example.data.model.SimCareer
import com.example.data.model.SimTrait
import com.example.data.model.StudioCameraPreset
import com.example.data.model.StudioExpressionPreview
import com.example.data.model.StudioLightingMode
import com.example.data.model.StudioPoseAnimation
import com.example.data.model.buildPresetAppearances
import com.example.data.model.buildReferenceFashionIconAppearance
import com.example.data.model.randomizeAppearance
import com.example.data.model.toAppearanceParams
import com.example.ui.gl.CharacterCreatorGLView
import com.example.ui.gl.FilamentGlbCharacterView
import com.example.ui.gl.GlbCharacterStorage
import com.example.ui.gl.SimAppearanceParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

private enum class StudioTab(val title: String) {
    IDENTITY("Kimlik"),
    FACE("Yüz"),
    HAIR("Saç"),
    BODY("Vücut"),
    WARDROBE("Kıyafet & Takı")
}

@Composable
fun CharacterCreatorScreen(
    currentUserId: String,
    initialDisplayName: String,
    initialGender: GenderIdentity = GenderIdentity.WOMAN,
    isSaving: Boolean,
    errorText: String?,
    onCreateProfile: (PlayerProfile) -> Unit,
    editingProfile: PlayerProfile? = null,
    isEditMode: Boolean = false,
    savedCharacters: List<SavedCharacter> = emptyList(),
    onCancelEdit: (() -> Unit)? = null,
    onSwitchCharacter: ((String) -> Unit)? = null,
    onCreateNewSlot: ((PlayerProfile) -> Unit)? = null,
    onDeleteCharacterSlot: ((String) -> Unit)? = null
) {
    if (isEditMode && onCancelEdit != null) {
        BackHandler { onCancelEdit() }
    }

    val presets = remember { buildPresetAppearances() }
    val initGender = remember(editingProfile, initialGender) {
        editingProfile?.let { p ->
            GenderIdentity.entries.firstOrNull { it.name == p.gender } ?: initialGender
        } ?: initialGender
    }
    val isInitialMan = initGender == GenderIdentity.MAN
    val defaultName = remember(editingProfile, initialDisplayName, initGender) {
        when {
            editingProfile != null && editingProfile.fullName.isNotBlank() -> editingProfile.fullName
            initialDisplayName.isNotBlank() && initialDisplayName != "Yazar" -> initialDisplayName.take(40)
            isInitialMan -> "Kerem Kaya"
            else -> "Elif Yılmaz"
        }
    }

    var fullName by remember(editingProfile?.id, initGender) { mutableStateOf(defaultName) }
    var penName by remember(editingProfile?.id, initGender) {
        mutableStateOf(
            editingProfile?.penName?.ifBlank { defaultName }
                ?: fullName.split(" ").firstOrNull().orEmpty().ifBlank { if (isInitialMan) "Kerem" else "Elif" }
        )
    }
    var gender by remember(editingProfile?.id, initGender) { mutableStateOf(initGender) }
    var clothingPreference by remember(editingProfile?.id, initGender) {
        mutableStateOf(
            editingProfile?.let { p ->
                ClothingPreference.entries.firstOrNull { it.name == p.clothingPreference }
            } ?: when (initGender) {
                GenderIdentity.MAN -> ClothingPreference.MASCULINE
                GenderIdentity.WOMAN -> ClothingPreference.FEMININE
                else -> ClothingPreference.EVERYTHING
            }
        )
    }
    var background by remember(editingProfile?.id) {
        mutableStateOf(
            editingProfile?.let { p -> LiteraryBackground.entries.firstOrNull { it.name == p.background } }
                ?: LiteraryBackground.ROMANCI
        )
    }
    var aspiration by remember(editingProfile?.id) {
        mutableStateOf(
            editingProfile?.let { p -> SimAspiration.entries.firstOrNull { it.name == p.aspiration } }
                ?: SimAspiration.BESTSELLER
        )
    }
    var career by remember(editingProfile?.id) {
        mutableStateOf(
            editingProfile?.let { p -> SimCareer.entries.firstOrNull { it.name == p.careerId } }
                ?: SimCareer.WRITER
        )
    }
    var selectedTraits by remember(editingProfile?.id) {
        mutableStateOf(
            editingProfile?.traitList()?.ifEmpty { null }
                ?: listOf(SimTrait.CREATIVE, SimTrait.SOCIAL_BUTTERFLY, SimTrait.ROMANTIC)
        )
    }

    var appear by remember(editingProfile?.id, initGender) {
        mutableStateOf(
            editingProfile?.toAppearanceParams() ?: when (initGender) {
                GenderIdentity.MAN -> presets.firstOrNull { it.gender == GenderIdentity.MAN }?.appearance ?: presets[1].appearance
                GenderIdentity.WOMAN -> buildReferenceFashionIconAppearance()
            }
        )
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(StudioTab.IDENTITY) }
    var cameraPreset by remember { mutableStateOf(StudioCameraPreset.FULL_BODY) }
    var cameraPresetTick by remember { mutableIntStateOf(0) }
    var cameraZoom by remember { mutableFloatStateOf(1.0f) }
    var poseAnimation by remember { mutableStateOf(StudioPoseAnimation.IDLE) }
    var lightingMode by remember { mutableStateOf(StudioLightingMode.STUDIO) }
    var expressionPreview by remember { mutableStateOf(StudioExpressionPreview.NEUTRAL) }
    var expandedPreview by remember { mutableStateOf(false) }
    var undoStack by remember { mutableStateOf(emptyList<SimAppearanceParams>()) }
    var randomSeed by remember { mutableIntStateOf(100) }

    var availableGlbModels by remember { mutableStateOf(GlbCharacterStorage.listAllGlbModels(context)) }
    var glbAnimations by remember { mutableStateOf(emptyList<String>()) }
    var selectedGlbAnimIdx by remember { mutableIntStateOf(0) }
    var glbLoading by remember { mutableStateOf(false) }
    var glbStatusMsg by remember { mutableStateOf<String?>(null) }
    var glbErrorMsg by remember { mutableStateOf<String?>(null) }

    fun updateAppear(next: SimAppearanceParams) {
        if (next == appear) return
        undoStack = (undoStack + appear).takeLast(16)
        appear = next
    }

    val glbPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            glbLoading = true
            glbErrorMsg = null
            glbStatusMsg = "Model doğrulanıyor..."
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    GlbCharacterStorage.importGlbFromUri(context, uri)
                }
                res.onSuccess { entry ->
                    availableGlbModels = GlbCharacterStorage.listAllGlbModels(context)
                    selectedGlbAnimIdx = 0
                    cameraPreset = StudioCameraPreset.FULL_BODY
                    cameraZoom = 1.0f
                    cameraPresetTick++
                    glbStatusMsg = "\"${entry.displayName}\" yüklendi ve Filament PBR ile aktif edildi."
                    updateAppear(appear.copy(glbModelId = entry.id))
                }.onFailure { err ->
                    glbLoading = false
                    glbStatusMsg = null
                    glbErrorMsg = err.message ?: "Seçilen dosya yüklenemedi."
                }
            }
        }
    }

    fun focusShoesCamera() {
        cameraPreset = StudioCameraPreset.SHOES
        cameraZoom = StudioCameraPreset.SHOES.zoom
        cameraPresetTick++
    }

    fun buildResultProfile(): PlayerProfile {
        val base = editingProfile ?: PlayerProfile(
            userId = currentUserId,
            careerLevel = 1,
            money = background.startMoney,
            hunger = 90,
            energy = 94,
            inspiration = 84,
            hygiene = 90,
            funNeed = 82,
            socialNeed = 80,
            reputation = background.startReputation,
            readers = 30,
            posX = 0.0,
            posZ = 5.5,
            facing = 0.0
        )
        val cleanFull = fullName.trim().ifBlank { "Elif Yılmaz" }
        val cleanPen = penName.trim().ifBlank { cleanFull }
        return base.copy(
            userId = currentUserId,
            fullName = cleanFull,
            penName = cleanPen,
            gender = gender.name,
            bodyFrame = appear.genderFrame,
            clothingPreference = clothingPreference.name,
            facialHair = appear.facialHair,
            background = background.name,
            aspiration = aspiration.name,
            personalityTraits = selectedTraits.joinToString(",") { it.name },
            careerId = career.name,
            bodyHeight = appear.bodyHeight,
            bodyBuild = appear.bodyBuild,
            shoulderWidth = appear.shoulderWidth,
            faceRoundness = appear.faceRoundness,
            skinTone = appear.skinTone,
            hairStyle = appear.hairStyle,
            hairColor = appear.hairColor,
            eyeColor = appear.eyeColor,
            outfitStyle = appear.outfitStyle,
            outfitColor = appear.outfitColor,
            glassesOn = appear.glassesOn,
            appearanceJson = appear.toJsonString(),
            updatedAtMs = System.currentTimeMillis()
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentLight)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Real OpenGL ES 3D Sims 4 Character Studio Viewport (360° orbit + pitch + pinch zoom + animations)
        val isNightBackdrop = lightingMode == StudioLightingMode.NIGHT
        val headerTextColor = if (isNightBackdrop) ParchmentLight else InkNavy
        val headerSubColor = if (isNightBackdrop) ParchmentLight.copy(alpha = 0.78f) else InkNavy.copy(alpha = 0.78f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (expandedPreview) 410.dp else 320.dp)
        ) {
            if (appear.glbModelId.isNotBlank()) {
                FilamentGlbCharacterView(
                    modelId = appear.glbModelId,
                    cameraPreset = cameraPreset,
                    cameraPresetTick = cameraPresetTick,
                    cameraZoom = cameraZoom,
                    lightingMode = lightingMode,
                    selectedAnimationIndex = selectedGlbAnimIdx,
                    onAnimationsLoaded = { list ->
                        glbAnimations = list
                        if (selectedGlbAnimIdx >= list.size) selectedGlbAnimIdx = 0
                    },
                    onLoadingChanged = { glbLoading = it },
                    onError = { err -> glbErrorMsg = err },
                    modifier = Modifier.fillMaxSize()
                )
                if (glbLoading) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InkNavy.copy(alpha = 0.88f),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = BrassGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Filament .glb yükleniyor...",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (!glbErrorMsg.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InkNavy.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, Terracotta),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = glbErrorMsg.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentLight,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            } else {
                CharacterCreatorGLView(
                    appearance = appear,
                    cameraPreset = cameraPreset,
                    cameraPresetTick = cameraPresetTick,
                    cameraZoom = cameraZoom,
                    poseAnimation = poseAnimation,
                    lightingMode = lightingMode,
                    expressionPreview = expressionPreview,
                    onZoomChanged = { cameraZoom = it },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Header bar (Title + optional Back button in edit mode)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                if (isEditMode && onCancelEdit != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InkNavy.copy(alpha = 0.85f),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        IconButton(
                            onClick = onCancelEdit,
                            modifier = Modifier.testTag("studio_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Geri",
                                tint = ParchmentLight
                            )
                        }
                    }
                }
                Column {
                    Text(
                        text = if (isEditMode) "3D Karakter Stüdyosu" else "3D Sim Stüdyosu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = headerTextColor
                    )
                    Text(
                        text = "Sürükle: 360° • İki parmak: Yakınlaştır",
                        style = MaterialTheme.typography.labelSmall,
                        color = headerSubColor
                    )
                }
            }

            // Zoom +/- Controls at top-right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = InkNavy.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.65f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { cameraZoom = (cameraZoom - 0.28f).coerceIn(0.65f, 2.75f) },
                            modifier = Modifier.testTag("studio_zoom_out")
                        ) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Uzaklaş", tint = ParchmentLight, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = { cameraZoom = (cameraZoom + 0.28f).coerceIn(0.65f, 2.75f) },
                            modifier = Modifier.testTag("studio_zoom_in")
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Yakınlaş", tint = BrassGold, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Quick Lighting & Expression cycling pills at bottom-left
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Surface(
                    onClick = {
                        val all = StudioLightingMode.entries
                        lightingMode = all[(all.indexOf(lightingMode) + 1) % all.size]
                    },
                    shape = RoundedCornerShape(50),
                    color = InkNavy.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("studio_lighting_cycle")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = "Işık Modu", tint = BrassGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(lightingMode.label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = {
                        val all = StudioExpressionPreview.entries
                        expressionPreview = all[(all.indexOf(expressionPreview) + 1) % all.size]
                    },
                    shape = RoundedCornerShape(50),
                    color = InkNavy.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("studio_expression_cycle")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Rounded.Mood, contentDescription = "Yüz İfadesi", tint = BrassGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(expressionPreview.label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Studio action toolbar (Undo / Randomize / Expand) at bottom-right
            Surface(
                shape = RoundedCornerShape(50),
                color = InkNavy.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (undoStack.isNotEmpty()) {
                                appear = undoStack.last()
                                undoStack = undoStack.dropLast(1)
                            }
                        },
                        enabled = undoStack.isNotEmpty(),
                        modifier = Modifier.testTag("studio_undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Geri Al",
                            tint = if (undoStack.isNotEmpty()) ParchmentLight else ParchmentLight.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            randomSeed++
                            updateAppear(randomizeAppearance(appear, randomSeed * 97 + System.nanoTime().toInt()))
                        },
                        modifier = Modifier.testTag("studio_randomize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = "Rastgele Tasarla",
                            tint = BrassGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { expandedPreview = !expandedPreview },
                        modifier = Modifier.testTag("studio_expand_button")
                    ) {
                        Icon(
                            imageVector = if (expandedPreview) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                            contentDescription = if (expandedPreview) "Sahneyi Küçült" else "Sahneyi Genişlet",
                            tint = ParchmentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Camera Angle Presets + Live Pose Animation strip cleanly below 3D viewport
        Surface(
            color = ParchmentWarm,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    StudioCameraPreset.entries.forEach { preset ->
                        val isSel = cameraPreset == preset
                        Surface(
                            onClick = {
                                cameraPreset = preset
                                cameraZoom = preset.zoom
                                cameraPresetTick++
                            },
                            shape = RoundedCornerShape(50),
                            color = if (isSel) InkNavy else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSel) BrassGold else ParchmentBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("camera_preset_${preset.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Icon(Icons.Rounded.RotateRight, contentDescription = null, tint = if (isSel) BrassGold else InkNavy, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(preset.label, style = MaterialTheme.typography.labelSmall, color = if (isSel) ParchmentLight else InkNavy, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    StudioPoseAnimation.entries.forEach { pose ->
                        val isSel = poseAnimation == pose
                        Surface(
                            onClick = { poseAnimation = pose },
                            shape = RoundedCornerShape(50),
                            color = if (isSel) Terracotta else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSel) Terracotta else ParchmentBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pose_anim_${pose.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    text = pose.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) ParchmentLight else InkNavy,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Studio Category Tabs
        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = ParchmentWarm,
            contentColor = InkNavy,
            edgePadding = 12.dp
        ) {
            StudioTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = {
                        selectedTab = tab
                        when (tab) {
                            StudioTab.FACE, StudioTab.HAIR -> {
                                cameraPreset = StudioCameraPreset.FACE
                                cameraZoom = StudioCameraPreset.FACE.zoom
                                cameraPresetTick++
                            }
                            StudioTab.BODY, StudioTab.WARDROBE -> {
                                cameraPreset = StudioCameraPreset.FULL_BODY
                                cameraZoom = StudioCameraPreset.FULL_BODY.zoom
                                cameraPresetTick++
                            }
                            StudioTab.IDENTITY -> Unit
                        }
                    },
                    text = {
                        Text(
                            text = tab.title,
                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}")
                )
            }
        }

        // Scrollable Category Editor Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                StudioTab.IDENTITY -> {
                    GlbModelSelectorCard(
                        activeGlbModelId = appear.glbModelId,
                        availableModels = availableGlbModels,
                        animations = glbAnimations,
                        selectedAnimationIndex = selectedGlbAnimIdx,
                        statusMessage = glbStatusMsg,
                        errorMessage = glbErrorMsg,
                        onImportGlbClick = {
                            glbPickerLauncher.launch(arrayOf("model/gltf-binary", "application/octet-stream", "*/*"))
                        },
                        onSelectModel = { modelId ->
                            selectedGlbAnimIdx = 0
                            cameraPreset = StudioCameraPreset.FULL_BODY
                            cameraZoom = 1.0f
                            cameraPresetTick++
                            glbErrorMsg = null
                            glbStatusMsg = "Filament PBR modeli değiştirildi."
                            updateAppear(appear.copy(glbModelId = modelId))
                        },
                        onDeleteImportedModel = { modelId ->
                            GlbCharacterStorage.deleteImportedGlb(context, modelId)
                            availableGlbModels = GlbCharacterStorage.listAllGlbModels(context)
                            if (appear.glbModelId == modelId) {
                                glbAnimations = emptyList()
                                updateAppear(appear.copy(glbModelId = ""))
                            }
                            glbStatusMsg = "İçe aktarılan model silindi."
                        },
                        onSelectAnimation = { selectedGlbAnimIdx = it },
                        onUseBuiltIn3D = {
                            glbErrorMsg = null
                            glbStatusMsg = "Yerleşik 3D karaktere dönüldü."
                            glbAnimations = emptyList()
                            updateAppear(appear.copy(glbModelId = ""))
                        }
                    )

                    // Saved Characters Manager when multiple characters exist or in edit mode
                    if (isEditMode && savedCharacters.isNotEmpty()) {
                        StudioSectionTitle("Kayıtlı Karakterlerin (${savedCharacters.size})")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            savedCharacters.forEach { ch ->
                                Surface(
                                    onClick = { onSwitchCharacter?.invoke(ch.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (ch.isActive) InkNavy else SurfaceWhite,
                                    border = BorderStroke(1.dp, if (ch.isActive) BrassGold else ParchmentBorder),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = ch.fullName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (ch.isActive) ParchmentLight else InkNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (ch.isActive) "Aktif" else ch.slotName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (ch.isActive) BrassGold else InkMuted
                                            )
                                        }
                                        if (!ch.isActive && savedCharacters.size > 1 && onDeleteCharacterSlot != null) {
                                            IconButton(onClick = { onDeleteCharacterSlot(ch.id) }) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Karakteri Sil",
                                                    tint = Terracotta,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quick 3D Sims 4 Realistic Presets
                    StudioSectionTitle("Hazır 3D Karakter Şablonları")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        presets.forEach { preset ->
                            val isSel = appear == preset.appearance
                            Surface(
                                onClick = {
                                    gender = preset.gender
                                    clothingPreference = if (preset.gender == GenderIdentity.MAN) {
                                        ClothingPreference.MASCULINE
                                    } else {
                                        ClothingPreference.FEMININE
                                    }
                                    appear = preset.appearance.also { undoStack = (undoStack + appear).takeLast(16) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) ParchmentWarm else SurfaceWhite,
                                border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) Terracotta else BrassGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .width(215.dp)
                                    .testTag("preset_${preset.id}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = preset.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = InkNavy,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (preset.gender == GenderIdentity.WOMAN) Terracotta.copy(alpha = 0.14f) else MarmaraTeal.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "${preset.gender.icon} ${preset.gender.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (preset.gender == GenderIdentity.WOMAN) Terracotta else MarmaraTeal,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(preset.subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 2)
                                }
                            }
                        }
                    }

                    StudioSectionTitle("Ortam Işığı Önizleme")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        StudioLightingMode.entries.forEach { mode ->
                            FilterChip(
                                selected = lightingMode == mode,
                                onClick = { lightingMode = mode },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrassGold,
                                    selectedLabelColor = InkNavy
                                ),
                                modifier = Modifier.testTag("studio_lighting_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { if (it.length <= 50) fullName = it },
                            label = { Text("Ad Soyad") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_full_name")
                        )
                        OutlinedTextField(
                            value = penName,
                            onValueChange = { if (it.length <= 50) penName = it },
                            label = { Text("Görünen Ad") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("creator_pen_name")
                        )
                    }

                    StudioSectionTitle("Cinsiyet Kimliği")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        GenderIdentity.entries.forEach { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = {
                                    gender = g
                                    when (g) {
                                        GenderIdentity.WOMAN -> {
                                            clothingPreference = ClothingPreference.FEMININE
                                            updateAppear(
                                                appear.copy(
                                                    genderFrame = BodyFrame.FEMININE.name,
                                                    facialHair = "NONE",
                                                    bodyHeight = 0.99f,
                                                    shoulderWidth = 0.95f
                                                )
                                            )
                                            if (fullName == "Kerem Kaya" || fullName == "Yazar") {
                                                fullName = "Elif Yılmaz"; penName = "Elif"
                                            }
                                        }
                                        GenderIdentity.MAN -> {
                                            clothingPreference = ClothingPreference.MASCULINE
                                            updateAppear(
                                                appear.copy(
                                                    genderFrame = BodyFrame.MASCULINE.name,
                                                    facialHair = if (appear.facialHair == "NONE") "STUBBLE" else appear.facialHair,
                                                    bodyHeight = 1.05f,
                                                    shoulderWidth = 1.10f,
                                                    hairStyle = if (appear.hairStyle in setOf("WAVY", "LONG", "BUN", "BOB")) "POMPADOUR" else appear.hairStyle
                                                )
                                            )
                                            if (fullName == "Elif Yılmaz" || fullName == "Yazar") {
                                                fullName = "Kerem Kaya"; penName = "Kerem"
                                            }
                                        }
                                    }
                                },
                                label = { Text("${g.icon} ${g.label}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = InkNavy,
                                    selectedLabelColor = ParchmentLight
                                ),
                                modifier = Modifier.testTag("gender_chip_${g.name.lowercase()}")
                            )
                        }
                    }

                    StudioSectionTitle("Fiziksel Beden Hatları")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        BodyFrame.entries.forEach { frame ->
                            FilterChip(
                                selected = appear.genderFrame == frame.name,
                                onClick = { updateAppear(appear.copy(genderFrame = frame.name)) },
                                label = { Text(frame.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Terracotta,
                                    selectedLabelColor = ParchmentLight
                                )
                            )
                        }
                    }

                    StudioSectionTitle("Kıyafet Tercihi")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        ClothingPreference.entries.forEach { pref ->
                            FilterChip(
                                selected = clothingPreference == pref,
                                onClick = { clothingPreference = pref },
                                label = { Text(pref.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MarmaraTeal,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("clothing_pref_${pref.name.lowercase()}")
                            )
                        }
                    }

                    StudioSectionTitle("Kişilik Özellikleri (${selectedTraits.size}/3)")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        SimTrait.entries.forEach { trait ->
                            val isSel = selectedTraits.contains(trait)
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedTraits = when {
                                        isSel && selectedTraits.size > 1 -> selectedTraits - trait
                                        !isSel && selectedTraits.size < 3 -> selectedTraits + trait
                                        !isSel -> selectedTraits.drop(1) + trait
                                        else -> selectedTraits
                                    }
                                },
                                label = { Text(trait.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = parseHexColor(trait.hex, ModaSage),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    if (!isEditMode) {
                        StudioSectionTitle("Hayat Amacı & Başlangıç Kariyeri")
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            SimAspiration.entries.forEach { asp ->
                                val isSel = aspiration == asp
                                Surface(
                                    onClick = { aspiration = asp },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) Terracotta.copy(alpha = 0.12f) else SurfaceWhite,
                                    border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) Terracotta else ParchmentBorder),
                                    modifier = Modifier.width(184.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(asp.label, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                        Text(asp.subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 2)
                                    }
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            SimCareer.entries.forEach { c ->
                                FilterChip(
                                    selected = career == c,
                                    onClick = { career = c },
                                    label = { Text("${c.title} (${c.baseSalary}₺)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MarmaraTeal,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                StudioTab.FACE -> FaceCustomizationTab(
                    appear = appear,
                    expressionPreview = expressionPreview,
                    onExpressionChange = { expressionPreview = it },
                    onUpdate = ::updateAppear
                )
                StudioTab.HAIR -> HairCustomizationTab(appear, ::updateAppear)
                StudioTab.BODY -> BodyCustomizationTab(appear, ::updateAppear)
                StudioTab.WARDROBE -> WardrobeCustomizationTab(
                    appear = appear,
                    onFocusShoes = ::focusShoesCamera,
                    onUpdate = ::updateAppear
                )
            }

            if (errorText != null) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Bottom CTA Bar
        Surface(
            color = ParchmentWarm,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (isEditMode && onCreateNewSlot != null) {
                    OutlinedButton(
                        onClick = { onCreateNewSlot(buildResultProfile()) },
                        enabled = !isSaving && fullName.isNotBlank() && penName.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("studio_save_new_slot_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Yeni Slota Kaydet")
                    }
                }
                Button(
                    onClick = { onCreateProfile(buildResultProfile()) },
                    enabled = !isSaving && fullName.isNotBlank() && penName.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("start_game_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = SurfaceWhite,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = if (isEditMode) "Görünümü Kaydet" else "3D Yaşamı Başlat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }
}
