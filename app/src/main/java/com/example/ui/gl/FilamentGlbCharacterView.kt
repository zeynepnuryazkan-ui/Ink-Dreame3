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
    var baseTransform by remember { mutableStateOf<FloatArray?>(null) }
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
        val bufferResult = withContext(Dispatchers.IO) {
            GlbCharacterStorage.loadGlbDirectBuffer(context, modelId)
        }
        bufferResult.onSuccess { buffer ->
            val loadRes = runCatching {
                viewer.destroyModel()
                viewer.loadModelGlb(buffer)
                viewer.transformToUnitCube()
                val asset = viewer.asset
                if (asset != null) {
                    val tm = viewer.engine.transformManager
                    val rootInst = tm.getInstance(asset.root)
                    if (rootInst != 0) {
                        val m = FloatArray(16)
                        tm.getTransform(rootInst, m)
                        baseTransform = m
                    }
                }
                val anim = viewer.animator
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

    // Apply camera preset orientation + focus zoom directly on the asset root transform
    LaunchedEffect(cameraPreset, cameraPresetTick, cameraZoom, baseTransform, viewerRef) {
        val viewer = viewerRef ?: return@LaunchedEffect
        val base = baseTransform ?: return@LaunchedEffect
        val asset = viewer.asset ?: return@LaunchedEffect
        val tm = viewer.engine.transformManager
        val rootInst = tm.getInstance(asset.root)
        if (rootInst == 0) return@LaunchedEffect

        val outMat = FloatArray(16)
        val modMat = FloatArray(16)
        Matrix.setIdentityM(modMat, 0)

        val focusShiftY = when {
            cameraPreset.focusHead -> -0.54f
            cameraPreset.focusFeet -> 0.56f
            else -> 0.0f
        }
        val zoomScale = (cameraZoom / 1.0f).coerceIn(0.65f, 2.75f)
        // Model yaw faces +Z at FRONT; presets match Studio yaw convention
        Matrix.translateM(modMat, 0, 0f, focusShiftY * zoomScale.coerceAtMost(1.8f), 0f)
        Matrix.scaleM(modMat, 0, zoomScale, zoomScale, zoomScale)
        Matrix.rotateM(modMat, 0, cameraPreset.yawDeg, 0f, 1f, 0f)
        Matrix.multiplyMM(outMat, 0, modMat, 0, base, 0)
        tm.setTransform(rootInst, outMat)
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
                    viewer.scene.skybox?.let { viewer.engine.destroySkybox(it) }
                    viewer.scene.indirectLight?.let { viewer.engine.destroyIndirectLight(it) }
                }
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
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

private fun applyFilamentLighting(viewer: ModelViewer, mode: StudioLightingMode) {
    val engine = viewer.engine
    val scene = viewer.scene

    val (bgR, bgG, bgB, sunR, sunG, sunB, sunLux, dirX, dirY, dirZ, ambLux, ambR, ambG, ambB) = when (mode) {
        StudioLightingMode.STUDIO -> LightingSpec(
            0.91f, 0.89f, 0.86f,
            1.00f, 0.97f, 0.93f, 88_000f,
            -0.35f, -0.72f, -0.60f,
            32_000f, 0.92f, 0.91f, 0.90f
        )
        StudioLightingMode.MORNING -> LightingSpec(
            0.80f, 0.88f, 0.96f,
            1.00f, 0.98f, 0.92f, 98_000f,
            -0.55f, -0.68f, -0.48f,
            36_000f, 0.86f, 0.92f, 1.00f
        )
        StudioLightingMode.GOLDEN -> LightingSpec(
            0.93f, 0.79f, 0.65f,
            1.00f, 0.74f, 0.50f, 82_000f,
            0.62f, -0.42f, -0.66f,
            26_000f, 0.98f, 0.80f, 0.64f
        )
        StudioLightingMode.NIGHT -> LightingSpec(
            0.10f, 0.13f, 0.21f,
            0.62f, 0.72f, 0.96f, 38_000f,
            -0.28f, -0.74f, -0.60f,
            14_000f, 0.35f, 0.42f, 0.62f
        )
    }

    scene.skybox?.let { engine.destroySkybox(it) }
    scene.skybox = Skybox.Builder()
        .color(bgR, bgG, bgB, 1.0f)
        .build(engine)

    scene.indirectLight?.let { engine.destroyIndirectLight(it) }
    scene.indirectLight = IndirectLight.Builder()
        .irradiance(1, floatArrayOf(ambR, ambG, ambB))
        .intensity(ambLux)
        .build(engine)

    val lm = engine.lightManager
    val lightInst = lm.getInstance(viewer.light)
    if (lightInst != 0) {
        lm.setColor(lightInst, sunR, sunG, sunB)
        lm.setIntensity(lightInst, sunLux)
        lm.setDirection(lightInst, dirX, dirY, dirZ)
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
