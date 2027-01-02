package com.example.ui.gl

import android.opengl.Matrix
import android.view.Choreographer
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.StudioCameraPreset
import com.example.data.model.StudioLightingMode
import com.google.android.filament.IndirectLight
import com.google.android.filament.Skybox
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object FilamentInitializer {
    @Volatile
    private var initialized: Boolean = false

    fun ensureInitialized(): Result<Unit> = runCatching {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    Utils.init()
                    initialized = true
                }
            }
        }
    }
}

private data class GlbBasePlacement(
    val transform: FloatArray,
    val pivotX: Float,
    val pivotY: Float,
    val pivotZ: Float,
    val halfHeight: Float
)

/**
 * Google Filament PBR viewer for real rigged human `.glb` (glTF 2.0) models.
 * Renders via TextureView so Compose Studio controls float cleanly on top.
 */
@Composable
fun FilamentGlbCharacterView(
    modelId: String,
    cameraPreset: StudioCameraPreset,
    cameraPresetTick: Int,
    cameraZoom: Float,
    lightingMode: StudioLightingMode,
    selectedAnimationIndex: Int,
    onAnimationsLoaded: (List<String>) -> Unit,
    onLoadingChanged: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val choreographer = remember { Choreographer.getInstance() }

    var viewerRef by remember { mutableStateOf<ModelViewer?>(null) }
    var basePlacement by remember { mutableStateOf<GlbBasePlacement?>(null) }
    var isPaused by remember { mutableStateOf(false) }

    val initError = remember {
        FilamentInitializer.ensureInitialized().exceptionOrNull()?.message
    }

    LaunchedEffect(initError) {
        if (initError != null) {
            onLoadingChanged(false)
            onError("Filament 3D motoru başlatılamadı: $initError")
        }
    }

    // Load the selected .glb model asynchronously into a direct ByteBuffer
    LaunchedEffect(modelId, viewerRef, initError) {
        val viewer = viewerRef ?: return@LaunchedEffect
        if (initError != null) return@LaunchedEffect
        if (modelId.isBlank()) return@LaunchedEffect

        onLoadingChanged(true)
        onError(null)
        basePlacement = null

        val bufferResult = withContext(Dispatchers.IO) {
            GlbCharacterStorage.loadGlbDirectBuffer(context, modelId)
        }
        bufferResult.onSuccess { buffer ->
            val loadRes = runCatching {
                viewer.destroyModel()
                viewer.loadModelGlb(buffer)
                viewer.transformToUnitCube()

                val asset = viewer.asset
                val anim = viewer.animator
                // Evaluate first animation frame immediately so skinned rigs never collapse on frame 0
                if (anim != null && anim.animationCount > 0) {
                    val idx = selectedAnimationIndex.coerceIn(0, anim.animationCount - 1)
                    anim.applyAnimation(idx, 0f)
                    anim.updateBoneMatrices()
                }

                if (asset != null) {
                    val tm = viewer.engine.transformManager
                    val rootInst = tm.getInstance(asset.root)
                    if (rootInst != 0) {
                        val baseMat = FloatArray(16)
                        tm.getTransform(rootInst, baseMat)

                        // Compute the ACTUAL world-space center of the normalized model
                        // (ModelViewer.transformToUnitCube centers the model at z = -4.0, NOT origin!)
                        val bbox = asset.boundingBox
                        val c = bbox.center
                        val h = bbox.halfExtent
                        val worldCenter = FloatArray(4)
                        Matrix.multiplyMV(worldCenter, 0, baseMat, 0, floatArrayOf(c[0], c[1], c[2], 1f), 0)
                        val px = if (worldCenter[0].isFinite()) worldCenter[0] else 0f
                        val py = if (worldCenter[1].isFinite()) worldCenter[1] else 0f
                        val pz = if (worldCenter[2].isFinite()) worldCenter[2] else -4f

                        // Estimate vertical half-height after uniform scaling
                        val scaleY = kotlin.math.sqrt(
                            baseMat[4] * baseMat[4] + baseMat[5] * baseMat[5] + baseMat[6] * baseMat[6]
                        ).coerceAtLeast(1e-4f)
                        val halfH = (h[1] * scaleY).coerceIn(0.35f, 1.15f)

                        val placement = GlbBasePlacement(baseMat, px, py, pz, halfH)
                        basePlacement = placement
                        applyModelPresetTransform(viewer, placement, cameraPreset, cameraZoom)
                    }
                }

                val names = if (anim != null && anim.animationCount > 0) {
                    (0 until anim.animationCount).map { idx ->
                        anim.getAnimationName(idx).ifBlank { "Animasyon ${idx + 1}" }
                    }
                } else {
                    emptyList()
                }
                onAnimationsLoaded(names)
                applyFilamentLighting(viewer, lightingMode)
            }
            loadRes.onFailure { err ->
                onAnimationsLoaded(emptyList())
                onError(err.message ?: "3D model yüklenirken hata oluştu.")
            }
            onLoadingChanged(false)
        }.onFailure { err ->
            onAnimationsLoaded(emptyList())
            onLoadingChanged(false)
            onError(err.message ?: "Model dosyası açılamadı.")
        }
    }

    // React to StudioLightingMode changes live
    LaunchedEffect(lightingMode, viewerRef) {
        val viewer = viewerRef ?: return@LaunchedEffect
        runCatching { applyFilamentLighting(viewer, lightingMode) }
    }

    // Orbit, scale & vertically frame AROUND the model's true world pivot (so it never flies off-screen!)
    LaunchedEffect(cameraPreset, cameraPresetTick, cameraZoom, basePlacement, viewerRef) {
        val viewer = viewerRef ?: return@LaunchedEffect
        val placement = basePlacement ?: return@LaunchedEffect
        runCatching {
            applyModelPresetTransform(viewer, placement, cameraPreset, cameraZoom)
        }
    }

    // Lifecycle & Choreographer frame loop
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isPaused = false
                Lifecycle.Event.ON_PAUSE -> isPaused = true
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(choreographer, viewerRef) {
        val startNs = System.nanoTime()
        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!isPaused) {
                    viewerRef?.let { viewer ->
                        val animator = viewer.animator
                        if (animator != null && animator.animationCount > 0) {
                            val idx = selectedAnimationIndex.coerceIn(0, animator.animationCount - 1)
                            val dur = animator.getAnimationDuration(idx)
                            val elapsed = ((frameTimeNanos - startNs) / 1_000_000_000.0).toFloat()
                            val t = if (dur > 0.001f) elapsed % dur else 0f
                            animator.applyAnimation(idx, t)
                            animator.updateBoneMatrices()
                        }
                        viewer.render(frameTimeNanos)
                    }
                }
                choreographer.postFrameCallback(this)
            }
        }
        choreographer.postFrameCallback(callback)
        onDispose {
            choreographer.removeFrameCallback(callback)
            viewerRef?.let { viewer ->
                runCatching {
                    viewer.destroyModel()
                    viewer.scene.skybox?.let { sb ->
                        viewer.scene.skybox = null
                        viewer.engine.destroySkybox(sb)
                    }
                    viewer.scene.indirectLight?.let { il ->
                        viewer.scene.indirectLight = null
                        viewer.engine.destroyIndirectLight(il)
                    }
                }
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = true
                if (initError == null) {
                    val viewer = runCatching { ModelViewer(this) }.getOrNull()
                    if (viewer != null) {
                        viewerRef = viewer
                        setOnTouchListener { _, event ->
                            viewer.onTouchEvent(event)
                            true
                        }
                        runCatching { applyFilamentLighting(viewer, lightingMode) }
                    } else {
                        onLoadingChanged(false)
                        onError("Bu cihazda Filament görünümü oluşturulamadı.")
                    }
                }
            }
        }
    )
}

private fun applyModelPresetTransform(
    viewer: ModelViewer,
    placement: GlbBasePlacement,
    cameraPreset: StudioCameraPreset,
    cameraZoom: Float
) {
    val asset = viewer.asset ?: return
    val tm = viewer.engine.transformManager
    val rootInst = tm.getInstance(asset.root)
    if (rootInst == 0) return

    val zoomScale = cameraZoom.coerceIn(0.65f, 2.25f)
    val shiftY = when {
        cameraPreset.focusHead -> -placement.halfHeight * 0.68f * zoomScale.coerceAtMost(1.75f)
        cameraPreset.focusFeet -> placement.halfHeight * 0.72f * zoomScale.coerceAtMost(1.75f)
        else -> 0f
    }

    // Pivot cleanly around (px, py, pz): T(px, py + shiftY, pz) * S(zoom) * R_y(yaw) * T(-px, -py, -pz) * base
    val modMat = FloatArray(16)
    val outMat = FloatArray(16)
    Matrix.setIdentityM(modMat, 0)
    Matrix.translateM(modMat, 0, placement.pivotX, placement.pivotY + shiftY, placement.pivotZ)
    Matrix.scaleM(modMat, 0, zoomScale, zoomScale, zoomScale)
    Matrix.rotateM(modMat, 0, cameraPreset.yawDeg, 0f, 1f, 0f)
    Matrix.translateM(modMat, 0, -placement.pivotX, -placement.pivotY, -placement.pivotZ)
    Matrix.multiplyMM(outMat, 0, modMat, 0, placement.transform, 0)
    tm.setTransform(rootInst, outMat)
}

private fun applyFilamentLighting(viewer: ModelViewer, mode: StudioLightingMode) {
    val engine = viewer.engine
    val scene = viewer.scene

    // Filament Skybox expects linear RGB (convert softly from sRGB tones for warm, rich backdrops)
    val spec = when (mode) {
        StudioLightingMode.STUDIO -> LightingSpec(
            0.76f, 0.73f, 0.68f,
            1.00f, 0.97f, 0.93f, 92_000f,
            -0.30f, -0.58f, -0.75f,
            34_000f, 0.95f, 0.94f, 0.92f
        )
        StudioLightingMode.MORNING -> LightingSpec(
            0.60f, 0.74f, 0.88f,
            1.00f, 0.98f, 0.92f, 102_000f,
            -0.50f, -0.60f, -0.62f,
            38_000f, 0.86f, 0.92f, 1.00f
        )
        StudioLightingMode.GOLDEN -> LightingSpec(
            0.82f, 0.56f, 0.36f,
            1.00f, 0.74f, 0.50f, 88_000f,
            0.55f, -0.40f, -0.73f,
            28_000f, 0.98f, 0.80f, 0.64f
        )
        StudioLightingMode.NIGHT -> LightingSpec(
            0.02f, 0.03f, 0.06f,
            0.66f, 0.76f, 1.00f, 46_000f,
            -0.25f, -0.62f, -0.74f,
            18_000f, 0.38f, 0.45f, 0.66f
        )
    }

    scene.skybox?.let { sb ->
        scene.skybox = null
        engine.destroySkybox(sb)
    }
    scene.skybox = Skybox.Builder()
        .color(spec.bgR, spec.bgG, spec.bgB, 1.0f)
        .build(engine)

    scene.indirectLight?.let { il ->
        scene.indirectLight = null
        engine.destroyIndirectLight(il)
    }
    scene.indirectLight = IndirectLight.Builder()
        .irradiance(1, floatArrayOf(spec.ambR, spec.ambG, spec.ambB))
        .intensity(spec.ambLux)
        .build(engine)

    val lm = engine.lightManager
    val lightInst = lm.getInstance(viewer.light)
    if (lightInst != 0) {
        lm.setColor(lightInst, spec.sunR, spec.sunG, spec.sunB)
        lm.setIntensity(lightInst, spec.sunLux)
        lm.setDirection(lightInst, spec.dirX, spec.dirY, spec.dirZ)
        lm.setShadowCaster(lightInst, true)
    }
}

private data class LightingSpec(
    val bgR: Float,
    val bgG: Float,
    val bgB: Float,
    val sunR: Float,
    val sunG: Float,
    val sunB: Float,
    val sunLux: Float,
    val dirX: Float,
    val dirY: Float,
    val dirZ: Float,
    val ambLux: Float,
    val ambR: Float,
    val ambG: Float,
    val ambB: Float
)
