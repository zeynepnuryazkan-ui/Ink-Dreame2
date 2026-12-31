package com.example.ui.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class CreatorStudioRenderer : GLSurfaceView.Renderer {
    @Volatile
    var appearance: SimAppearanceParams = SimAppearanceParams()
    @Volatile
    var turntableYawDeg: Float = 20f
    @Volatile
    var closeupFace: Boolean = false

    private val shader = GlShaderProgram()
    private val meshes = MeshLibrary()
    private val simRenderer = Sim3DRenderer(shader, meshes)

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val pedestalMat = FloatArray(16)
    private val camPos = FloatArray(3)
    private var animTime = 0f
    private var lastNs = System.nanoTime()

    private val pedestalCol = floatArrayOf(0.88f, 0.83f, 0.75f, 1f)
    private val ringCol = floatArrayOf(0.79f, 0.60f, 0.31f, 1f)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        shader.compile()
        meshes.uploadAll()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, w, h)
        Matrix.perspectiveM(projMatrix, 0, 36f, w.toFloat() / h.toFloat(), 0.2f, 40f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastNs = now
        animTime += dt

        GLES20.glClearColor(0.95f, 0.92f, 0.86f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val focusY = if (closeupFace) 1.54f * appearance.bodyHeight else 1.02f * appearance.bodyHeight
        val camDist = if (closeupFace) 1.55f else 3.35f
        val camY = focusY + (if (closeupFace) 0.10f else 0.32f)

        camPos[0] = 0f; camPos[1] = camY; camPos[2] = camDist
        Matrix.setLookAtM(viewMatrix, 0, 0f, camY, camDist, 0f, focusY, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        shader.use()
        shader.setEnvironment(
            sunDir = floatArrayOf(0.5f, 0.72f, 0.78f),
            sunColor = floatArrayOf(1.0f, 0.96f, 0.91f),
            skyColor = floatArrayOf(0.84f, 0.88f, 0.95f),
            groundColor = floatArrayOf(0.62f, 0.56f, 0.48f),
            camPos = camPos,
            fogColor = floatArrayOf(0.95f, 0.92f, 0.86f),
            fogStart = 12f,
            fogEnd = 28f
        )

        // Studio pedestal
        Matrix.setIdentityM(pedestalMat, 0)
        Matrix.translateM(pedestalMat, 0, 0f, -0.08f, 0f)
        Matrix.scaleM(pedestalMat, 0, 1.45f, 0.14f, 1.45f)
        shader.drawMesh(meshes.cylinder, vpMatrix, pedestalMat, pedestalCol, specular = 0.25f)

        Matrix.setIdentityM(pedestalMat, 0)
        Matrix.translateM(pedestalMat, 0, 0f, 0.0f, 0f)
        Matrix.rotateM(pedestalMat, 0, 90f, 1f, 0f, 0f)
        Matrix.scaleM(pedestalMat, 0, 1.50f, 1.50f, 0.08f)
        shader.drawMesh(meshes.ring, vpMatrix, pedestalMat, ringCol, specular = 0.65f)

        val yawRad = (turntableYawDeg * Math.PI / 180.0).toFloat()
        simRenderer.drawSim(
            vpMatrix = vpMatrix,
            x = 0f,
            y = 0f,
            z = 0f,
            facingRad = yawRad,
            appearance = appearance,
            walkPhase = 0f,
            isMoving = false,
            isRunning = false,
            isSeated = false,
            isSleeping = false,
            isTalking = false,
            timeSec = animTime,
            plumbobColorHex = "#56C24A"
        )
    }
}

@Composable
fun CharacterCreatorGLView(
    appearance: SimAppearanceParams,
    closeupFace: Boolean,
    modifier: Modifier = Modifier
) {
    val renderer = remember { CreatorStudioRenderer() }
    renderer.appearance = appearance
    renderer.closeupFace = closeupFace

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
            GLSurfaceView(ctx).apply {
                setEGLContextClientVersion(2)
                setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                setOnTouchListener { _, ev ->
                    when (ev.actionMasked) {
                        MotionEvent.ACTION_DOWN -> lastX = ev.x
                        MotionEvent.ACTION_MOVE -> {
                            val dx = ev.x - lastX
                            lastX = ev.x
                            renderer.turntableYawDeg += dx * 0.55f
                        }
                    }
                    true
                }
            }.also { glViewHolder[0] = it }
        },
        update = {
            renderer.appearance = appearance
            renderer.closeupFace = closeupFace
        }
    )
}
