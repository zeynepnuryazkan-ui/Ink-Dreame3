package com.example.ui.gl

import android.opengl.GLSurfaceView
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun SimsGLSurfaceView(
    snapshot: WorldRenderSnapshot,
    onOrbitDrag: (deltaYaw: Float, deltaPitch: Float) -> Unit,
    onPinchZoom: (scaleFactor: Float) -> Unit,
    onRayPick: (RayPickResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val renderer = remember { World3DSceneRenderer() }
    renderer.snapshot = snapshot

    val latestOrbit = rememberUpdatedState(onOrbitDrag)
    val latestZoom = rememberUpdatedState(onPinchZoom)
    val latestPick = rememberUpdatedState(onRayPick)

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
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val glView = GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
            }
            glViewHolder[0] = glView

            val scaleDetector = ScaleGestureDetector(
                ctx,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        latestZoom.value(detector.scaleFactor)
                        return true
                    }
                }
            )

            val gestureDetector = GestureDetector(
                ctx,
                object : GestureDetector.SimpleOnGestureListener() {
                    override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                        renderer.pickWorldTarget(e.x, e.y)?.let { result ->
                            latestPick.value(result)
                        }
                        return true
                    }

                    override fun onScroll(
                        e1: MotionEvent?,
                        e2: MotionEvent,
                        distanceX: Float,
                        distanceY: Float
                    ): Boolean {
                        if (!scaleDetector.isInProgress) {
                            latestOrbit.value(distanceX * 0.0065f, -distanceY * 0.0042f)
                        }
                        return true
                    }
                }
            )

            glView.setOnTouchListener { _, event ->
                scaleDetector.onTouchEvent(event)
                gestureDetector.onTouchEvent(event)
                true
            }
            glView
        },
        update = {
            renderer.snapshot = snapshot
        }
    )
}
