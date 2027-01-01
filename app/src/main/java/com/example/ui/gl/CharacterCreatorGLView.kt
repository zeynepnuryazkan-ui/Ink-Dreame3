package com.example.ui.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.StudioCameraPreset
import com.example.data.model.StudioPoseAnimation
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class CreatorStudioRenderer : GLSurfaceView.Renderer {
    @Volatile
    var appearance: SimAppearanceParams = SimAppearanceParams()

    @Volatile
    var turntableYawDeg: Float = 14f

    @Volatile
    var cameraPitchDeg: Float = 6f

    @Volatile
    var cameraZoom: Float = 1.0f

    @Volatile
    var focusHead: Boolean = false

    @Volatile
    var poseAnimation: StudioPoseAnimation = StudioPoseAnimation.IDLE

    private val shader = GlShaderProgram()
    private val meshes = MeshLibrary()
    private val simRenderer = Sim3DRenderer(shader, meshes)

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val pedestalMat = FloatArray(16)
    private val camPos = FloatArray(3)
    private var animTime = 0f
    private var walkPhase = 0f
    private var lastNs = System.nanoTime()

    private val pedestalCol = floatArrayOf(0.84f, 0.81f, 0.76f, 1f)
    private val ringCol = floatArrayOf(0.76f, 0.58f, 0.30f, 1f)
    private val stoolCol = floatArrayOf(0.24f, 0.23f, 0.25f, 1f)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        shader.compile()
        meshes.uploadAll()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, w, h)
        Matrix.perspectiveM(projMatrix, 0, 34f, w.toFloat() / h.toFloat(), 0.2f, 45f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastNs = now
        animTime += dt

        val pose = poseAnimation
        when (pose) {
            StudioPoseAnimation.WALK -> walkPhase += dt * 5.6f
            StudioPoseAnimation.RUN -> walkPhase += dt * 9.8f
            else -> walkPhase = 0f
        }

        // Studio neutral warm gray-ivory backdrop (inspired by modern Sims 4 CAS studio lighting)
        GLES20.glClearColor(0.92f, 0.90f, 0.87f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val hScale = appearance.bodyHeight.coerceIn(0.68f, 1.16f)
        val legScale = appearance.legLength.coerceIn(0.88f, 1.16f)
        val totalHeight = (1.62f + 0.14f * legScale) * hScale
        val zoomClamped = cameraZoom.coerceIn(0.65f, 2.75f)
        val zoomHeadBlend = if (focusHead) 1f else ((zoomClamped - 1.35f) / 0.95f).coerceIn(0f, 1f)

        val targetFullY = if (pose == StudioPoseAnimation.SIT) 0.72f * hScale else 0.92f * hScale
        val targetHeadY = (totalHeight - 0.17f) - (if (pose == StudioPoseAnimation.SIT) 0.38f * legScale else 0f)
        val focusY = targetFullY * (1f - zoomHeadBlend) + targetHeadY * zoomHeadBlend

        val camDist = (3.95f / zoomClamped).coerceIn(0.95f, 5.5f)
        val pitchRad = (cameraPitchDeg.coerceIn(-16f, 34f) * PI / 180.0).toFloat()
        val camY = focusY + camDist * sin(pitchRad)
        val camZ = camDist * cos(pitchRad)

        camPos[0] = 0f; camPos[1] = camY; camPos[2] = camZ
        Matrix.setLookAtM(viewMatrix, 0, 0f, camY, camZ, 0f, focusY, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        shader.use()
        shader.setEnvironment(
            sunDir = floatArrayOf(0.46f, 0.74f, 0.76f),
            sunColor = floatArrayOf(1.0f, 0.97f, 0.93f),
            skyColor = floatArrayOf(0.86f, 0.89f, 0.95f),
            groundColor = floatArrayOf(0.64f, 0.59f, 0.53f),
            camPos = camPos,
            fogColor = floatArrayOf(0.92f, 0.90f, 0.87f),
            fogStart = 12f,
            fogEnd = 30f
        )

        // Studio turntable pedestal
        Matrix.setIdentityM(pedestalMat, 0)
        Matrix.translateM(pedestalMat, 0, 0f, -0.07f, 0f)
        Matrix.scaleM(pedestalMat, 0, 1.38f, 0.14f, 1.38f)
        shader.drawMesh(meshes.cylinder, vpMatrix, pedestalMat, pedestalCol, specular = 0.22f)

        Matrix.setIdentityM(pedestalMat, 0)
        Matrix.translateM(pedestalMat, 0, 0f, 0.002f, 0f)
        Matrix.rotateM(pedestalMat, 0, 90f, 1f, 0f, 0f)
        Matrix.scaleM(pedestalMat, 0, 1.42f, 1.42f, 0.06f)
        shader.drawMesh(meshes.ring, vpMatrix, pedestalMat, ringCol, specular = 0.65f)

        // Minimal studio stool when Sit animation is active
        if (pose == StudioPoseAnimation.SIT) {
            Matrix.setIdentityM(pedestalMat, 0)
            Matrix.translateM(pedestalMat, 0, 0f, 0.23f, -0.08f)
            Matrix.scaleM(pedestalMat, 0, 0.36f, 0.45f, 0.36f)
            shader.drawMesh(meshes.cylinder, vpMatrix, pedestalMat, stoolCol, specular = 0.25f)
        }

        val yawRad = (turntableYawDeg * PI / 180.0).toFloat()
        simRenderer.drawSim(
            vpMatrix = vpMatrix,
            x = 0f,
            y = 0f,
            z = 0f,
            facingRad = yawRad,
            appearance = appearance,
            walkPhase = walkPhase,
            isMoving = pose == StudioPoseAnimation.WALK || pose == StudioPoseAnimation.RUN,
            isRunning = pose == StudioPoseAnimation.RUN,
            isSeated = pose == StudioPoseAnimation.SIT,
            isSleeping = false,
            isTalking = pose == StudioPoseAnimation.TALK_LAUGH,
            timeSec = animTime,
            plumbobColorHex = null,
            isLaughing = pose == StudioPoseAnimation.TALK_LAUGH
        )
    }
}

@Composable
fun CharacterCreatorGLView(
    appearance: SimAppearanceParams,
    cameraPreset: StudioCameraPreset,
    cameraPresetTick: Int,
    cameraZoom: Float,
    poseAnimation: StudioPoseAnimation,
    onZoomChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val renderer = remember { CreatorStudioRenderer() }
    renderer.appearance = appearance
    renderer.cameraZoom = cameraZoom
    renderer.focusHead = cameraPreset.focusHead
    renderer.poseAnimation = poseAnimation

    LaunchedEffect(cameraPreset, cameraPresetTick) {
        renderer.turntableYawDeg = cameraPreset.yawDeg
        renderer.cameraPitchDeg = cameraPreset.pitchDeg
        renderer.focusHead = cameraPreset.focusHead
        renderer.cameraZoom = cameraPreset.zoom
    }

    val glViewHolder = remember { arrayOfNulls<GLSurfaceView>(1) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewHolder[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewHolder[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            var lastX = 0f
            var lastY = 0f
            var isScaling = false
            val scaleDetector = ScaleGestureDetector(
                ctx,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                        isScaling = true
                        return true
                    }

                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        val nextZoom = (renderer.cameraZoom * detector.scaleFactor).coerceIn(0.65f, 2.75f)
                        renderer.cameraZoom = nextZoom
                        onZoomChanged(nextZoom)
                        return true
                    }

                    override fun onScaleEnd(detector: ScaleGestureDetector) {
                        isScaling = false
                    }
                }
            )

            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                setOnTouchListener { _, ev ->
                    scaleDetector.onTouchEvent(ev)
                    when (ev.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            lastX = ev.x
                            lastY = ev.y
                        }
                        MotionEvent.ACTION_MOVE -> {
                            if (!isScaling && ev.pointerCount == 1) {
                                val dx = ev.x - lastX
                                val dy = ev.y - lastY
                                lastX = ev.x
                                lastY = ev.y
                                renderer.turntableYawDeg += dx * 0.55f
                                renderer.cameraPitchDeg = (renderer.cameraPitchDeg + dy * 0.22f).coerceIn(-16f, 34f)
                            }
                        }
                    }
                    true
                }
            }.also { glViewHolder[0] = it }
        },
        update = {
            renderer.appearance = appearance
            renderer.cameraZoom = cameraZoom
            renderer.focusHead = cameraPreset.focusHead
            renderer.poseAnimation = poseAnimation
        }
    )
}

@Composable
fun CharacterCreatorGLView(
    appearance: SimAppearanceParams,
    closeupFace: Boolean,
    modifier: Modifier = Modifier
) {
    CharacterCreatorGLView(
        appearance = appearance,
        cameraPreset = if (closeupFace) StudioCameraPreset.FACE else StudioCameraPreset.FRONT,
        cameraPresetTick = if (closeupFace) 1 else 0,
        cameraZoom = if (closeupFace) 2.25f else 1.0f,
        poseAnimation = StudioPoseAnimation.IDLE,
        onZoomChanged = {},
        modifier = modifier
    )
}
