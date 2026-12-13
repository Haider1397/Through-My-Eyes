package com.example.engine3d

import android.graphics.Color
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.AvatarAppearance
import com.example.model.ChapterId
import com.example.model.HairStyle
import com.example.model.OutfitStyle
import com.example.model.SceneId
import com.example.ui.theme.EmotionalPalettePreset
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.*

class WorldRenderer(private val sim: WorldSimulation) : GLSurfaceView.Renderer {

    private var feltProgram = 0
    private var skyProgram = 0

    // Uniform locations
    private var uMvpLoc = 0
    private var uModelLoc = 0
    private var uTimeLoc = 0
    private var uWindLoc = 0
    private var uBaseColorLoc = 0
    private var uSunDirLoc = 0
    private var uSunColorLoc = 0
    private var uAmbientLoc = 0
    private var uCameraPosLoc = 0
    private var uFogColorLoc = 0
    private var uFogDensityLoc = 0
    private var uAlphaLoc = 0
    private var uFuzzyRimLoc = 0
    private var uEmissiveLoc = 0
    private var uObserverGlowLoc = 0

    private var uSkyTopLoc = 0
    private var uSkyBottomLoc = 0
    private var uSkySunColorLoc = 0
    private var uSkySunGlowLoc = 0

    // Meshes
    private lateinit var terrainMesh: GlMesh
    private lateinit var pathMesh: GlMesh
    private lateinit var sphereMesh: GlMesh
    private lateinit var cylinderMesh: GlMesh
    private lateinit var boxMesh: GlMesh
    private lateinit var roofMesh: GlMesh
    private lateinit var petalMesh: GlMesh
    private var skyQuadVbo = 0

    // Matrices
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var lastFrameNanos = System.nanoTime()
    private var elapsedSec = 0f

    // Pre-placed decorative diorama clusters
    private val staticFlowers = List(38) { idx ->
        val angle = idx * 2.399f
        val radius = 2.6f + (idx % 7) * 1.45f
        val z = -9.5f + idx * 0.48f
        val x = if (idx % 2 == 0) -(2.3f + (idx % 4) * 1.3f) else (2.3f + (idx % 4) * 1.3f)
        val paletteCols = listOf(
            floatArrayOf(0.85f, 0.61f, 0.67f),
            floatArrayOf(0.96f, 0.90f, 0.79f),
            floatArrayOf(0.95f, 0.71f, 0.63f),
            floatArrayOf(0.74f, 0.69f, 0.87f)
        )
        WorldFlower(x, z, paletteCols[idx % paletteCols.size], 0.8f + (idx % 3) * 0.2f, 1f)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        feltProgram = FeltShaders.compileProgram(FeltShaders.FELT_VERTEX_SHADER, FeltShaders.FELT_FRAGMENT_SHADER)
        skyProgram = FeltShaders.compileProgram(FeltShaders.SKY_VERTEX_SHADER, FeltShaders.SKY_FRAGMENT_SHADER)

        uMvpLoc = GLES30.glGetUniformLocation(feltProgram, "uMVP")
        uModelLoc = GLES30.glGetUniformLocation(feltProgram, "uModel")
        uTimeLoc = GLES30.glGetUniformLocation(feltProgram, "uTime")
        uWindLoc = GLES30.glGetUniformLocation(feltProgram, "uWindStrength")
        uBaseColorLoc = GLES30.glGetUniformLocation(feltProgram, "uBaseColor")
        uSunDirLoc = GLES30.glGetUniformLocation(feltProgram, "uSunDir")
        uSunColorLoc = GLES30.glGetUniformLocation(feltProgram, "uSunColor")
        uAmbientLoc = GLES30.glGetUniformLocation(feltProgram, "uAmbient")
        uCameraPosLoc = GLES30.glGetUniformLocation(feltProgram, "uCameraPos")
        uFogColorLoc = GLES30.glGetUniformLocation(feltProgram, "uFogColor")
        uFogDensityLoc = GLES30.glGetUniformLocation(feltProgram, "uFogDensity")
        uAlphaLoc = GLES30.glGetUniformLocation(feltProgram, "uAlpha")
        uFuzzyRimLoc = GLES30.glGetUniformLocation(feltProgram, "uFuzzyRim")
        uEmissiveLoc = GLES30.glGetUniformLocation(feltProgram, "uEmissive")
        uObserverGlowLoc = GLES30.glGetUniformLocation(feltProgram, "uObserverGlow")

        uSkyTopLoc = GLES30.glGetUniformLocation(skyProgram, "uSkyTop")
        uSkyBottomLoc = GLES30.glGetUniformLocation(skyProgram, "uSkyBottom")
        uSkySunColorLoc = GLES30.glGetUniformLocation(skyProgram, "uSunColor")
        uSkySunGlowLoc = GLES30.glGetUniformLocation(skyProgram, "uSunGlow")

        terrainMesh = MeshBuilder.buildFeltTerrain()
        pathMesh = MeshBuilder.buildStitchedPath()
        sphereMesh = MeshBuilder.buildSphere(1f, 12, 16)
        cylinderMesh = MeshBuilder.buildCylinder(1f, 1f, 1f, 14)
        boxMesh = MeshBuilder.buildBox(1f, 1f, 1f)
        roofMesh = MeshBuilder.buildPitchedRoof(1f, 1f, 1f)
        petalMesh = MeshBuilder.buildChenillePetalLoop()

        val quad = floatArrayOf(-1f, -1f, 1f, -1f, 1f, 1f, -1f, -1f, 1f, 1f, -1f, 1f)
        val qBuf = ByteBuffer.allocateDirect(quad.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(quad)
        qBuf.position(0)
        val ids = IntArray(1)
        GLES30.glGenBuffers(1, ids, 0)
        skyQuadVbo = ids[0]
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, skyQuadVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, quad.size * 4, qBuf, GLES30.GL_STATIC_DRAW)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1)
        Matrix.perspectiveM(projMatrix, 0, 56f, ratio, 0.2f, 95f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
        lastFrameNanos = now
        elapsedSec += dt
        sim.step(dt)

        val theme = sim.visualTheme
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        // 1. Draw Felt Gradient Sky Backdrop
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glUseProgram(skyProgram)
        GLES30.glUniform3fv(uSkyTopLoc, 1, theme.skyTop, 0)
        GLES30.glUniform3fv(uSkyBottomLoc, 1, theme.skyBottom, 0)
        GLES30.glUniform3fv(uSkySunColorLoc, 1, theme.sunColor, 0)
        GLES30.glUniform1f(uSkySunGlowLoc, if (theme.preset == EmotionalPalettePreset.WAITING_COOL) 0.35f else 1.0f)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, skyQuadVbo)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 0, 0)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 6)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)

        // 2. Elevated third-person camera (distance 4.5, height 2.7 per GDD)
        val camDist = 4.6f
        val camHeight = 2.75f + sin(sim.camPitch) * 1.2f
        val camX = sim.camFocusX + sin(sim.camYaw) * camDist
        val camZ = sim.camFocusZ + cos(sim.camYaw) * camDist
        val camY = MeshBuilder.terrainHeightAt(sim.camFocusX, sim.camFocusZ) + camHeight

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            sim.camFocusX, MeshBuilder.terrainHeightAt(sim.camFocusX, sim.camFocusZ) + 0.9f, sim.camFocusZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // 3. Configure Felt Shader Globals
        GLES30.glUseProgram(feltProgram)
        GLES30.glUniform1f(uTimeLoc, elapsedSec)
        GLES30.glUniform1f(uWindLoc, if (sim.reducedMotion) 0.15f else 1.0f)
        GLES30.glUniform3f(uSunDirLoc, 0.55f, 0.85f, 0.42f)
        GLES30.glUniform3fv(uSunColorLoc, 1, theme.sunColor, 0)
        GLES30.glUniform1f(uAmbientLoc, theme.ambientStrength)
        GLES30.glUniform3f(uCameraPosLoc, camX, camY, camZ)
        GLES30.glUniform3fv(uFogColorLoc, 1, theme.skyBottom, 0)
        GLES30.glUniform1f(uFogDensityLoc, theme.fogDensity)

        if (sim.currentScene == SceneId.INTRO_FIRST_FLOWER && !sim.prologueUnfolded) {
            drawPrologueSpace()
        } else {
            drawMainDioramaWorld(theme)
        }
    }

    private fun drawPrologueSpace() {
        val groundY = MeshBuilder.terrainHeightAt(0f, 0f)
        // Small sage felt island under the first flower
        drawMesh(cylinderMesh, 0f, groundY + 0.04f, 3.2f, 2.2f, 0.08f, 2.2f, 0f, floatArrayOf(0.45f, 0.58f, 0.42f), fuzzyRim = 0.45f)
        // Glowing golden embroidery thread rings
        val pulse = 0.85f + 0.15f * sin(elapsedSec * 2.5f)
        drawMesh(cylinderMesh, 0f, groundY + 0.05f, 3.2f, 1.3f * pulse, 0.02f, 1.3f * pulse, 0f, floatArrayOf(0.96f, 0.82f, 0.54f), emissive = 0.45f)
        // Hero Cream Chenille Flower
        drawChenilleFlower(0f, 3.2f, floatArrayOf(0.98f, 0.92f, 0.80f), 1.9f, 1.0f, emissive = 0.25f)
        // Player W on felt island
        drawFeltDoll(sim.playerX, sim.playerZ, sim.playerYaw, sim.wifeAppearance, sim.playerWalkPhase, sim.playerSpeed, isObserver = false, waving = false, seated = false, fingerHeart = false)
    }

    private fun drawMainDioramaWorld(theme: com.example.ui.theme.EmotionalVisualTheme) {
        // Felt Terrain & Stitched Path
        drawMesh(terrainMesh, 0f, 0f, 0f, 1f, 1f, 1f, 0f, theme.groundFelt, fuzzyRim = 0.25f)
        drawMesh(pathMesh, 0f, 0f, 0f, 1f, 1f, 1f, 0f, theme.pathFelt, fuzzyRim = 0.18f)

        // Embroidered stitch dashes along path edges
        for (i in -10..10) {
            val z = i * 1.3f
            val cx = sin(z * 0.14f) * 1.6f
            val y = MeshBuilder.terrainHeightAt(cx, z) + 0.06f
            drawMesh(boxMesh, cx - 1.25f, y, z, 0.08f, 0.03f, 0.32f, 0f, floatArrayOf(0.77f, 0.66f, 0.55f))
            drawMesh(boxMesh, cx + 1.25f, y, z, 0.08f, 0.03f, 0.32f, 0f, floatArrayOf(0.77f, 0.66f, 0.55f))
        }

        // Tuition Building / Celebration Pavilion at end of path (z = -8.5)
        drawTuitionBuilding(theme)

        // Wooden Felt Bench (x = -2.3, z = -0.5)
        drawWoodenBench(-2.3f, -0.5f, 0.35f)

        // Shadow Wall + Warm Lamp (x = 3.5, z = -3.5)
        drawShadowWallAndLamp(3.5f, -3.5f, theme)

        // Noticeboard (x = -3.4, z = -6.5)
        drawNoticeboard(-3.4f, -6.5f)

        // Red Hands Cloth Mat (x = 2.4, z = 1.5)
        if (sim.currentScene.chapter == ChapterId.SCHOOL || sim.currentScene == SceneId.III_06_YEAR_OF_MOMENTS) {
            val matY = MeshBuilder.terrainHeightAt(2.4f, 1.5f) + 0.05f
            drawMesh(cylinderMesh, 2.4f, matY, 1.5f, 1.15f, 0.06f, 0.85f, 0.2f, floatArrayOf(0.85f, 0.61f, 0.67f), fuzzyRim = 0.45f)
        }

        // Celebration Drapes & Golden Lanterns in Reunion / Finale / Tuition Party
        if (sim.currentScene.chapter == ChapterId.REUNION ||
            sim.currentScene.chapter == ChapterId.FINALE ||
            sim.currentScene == SceneId.I_07_TUITION_PARTY
        ) {
            drawCelebrationLanternsAndStage(theme)
        }

        // Layered Wool Trees
        drawWoolTree(-6.2f, 4.0f, 1.15f, theme.treeCanopy)
        drawWoolTree(-7.5f, -3.8f, 1.35f, theme.treeCanopy)
        drawWoolTree(6.5f, 2.5f, 1.25f, theme.treeCanopy)
        drawWoolTree(7.2f, -6.2f, 1.45f, theme.treeCanopy)
        if (sim.currentScene == SceneId.END_FINALE) {
            // Memory Hill Flowering Tree
            drawWoolTree(0.4f, -6.8f, 1.85f, floatArrayOf(0.91f, 0.65f, 0.74f))
        }

        // Cotton Clouds drifting overhead
        val cloudOffset = sin(elapsedSec * 0.08f) * 1.5f
        drawCottonCloud(-6f + cloudOffset, 8.2f, -11f)
        drawCottonCloud(5.5f - cloudOffset, 9.0f, -12f)

        // Decorative & Trail Chenille Flowers (bloom ratio driven by emotional preset!)
        for (f in staticFlowers) {
            val distFromCenter = hypot(f.x, f.z)
            val bloom = if (sim.confessionWaveActive && distFromCenter < sim.confessionBloomWaveRadius) {
                1.0f
            } else {
                theme.bloomRatio
            }
            drawChenilleFlower(f.x, f.z, f.colorRgb, f.scale, bloom)
        }
        for (tf in sim.trailFlowers) {
            drawChenilleFlower(tf.x, tf.z, tf.colorRgb, tf.scale, 1.0f)
        }

        // Glowing Hotspot Stitched Ring Indicator
        drawHotspotMarker(sim.activeHotspot.x, sim.activeHotspot.z)

        // Wife (W) & Husband (H) 3D Felt Dolls
        drawFeltDoll(
            x = sim.playerX,
            z = sim.playerZ,
            yaw = sim.playerYaw,
            appearance = sim.wifeAppearance,
            walkPhase = sim.playerWalkPhase,
            speed = sim.playerSpeed,
            isObserver = sim.isObserverMode,
            waving = false,
            seated = sim.currentScene == SceneId.END_FINALE && hypot(sim.playerX - sim.activeHotspot.x, sim.playerZ - sim.activeHotspot.z) < 2.2f,
            fingerHeart = sim.currentScene == SceneId.END_FINALE
        )

        if (sim.currentScene != SceneId.INTRO_FIRST_FLOWER) {
            drawFeltDoll(
                x = sim.companionX,
                z = sim.companionZ,
                yaw = sim.companionYaw,
                appearance = sim.husbandAppearance,
                walkPhase = sim.companionWalkPhase,
                speed = sim.companionSpeed,
                isObserver = false,
                waving = sim.companionWaving,
                seated = sim.companionSeated,
                fingerHeart = sim.companionFingerHeart
            )
        }
    }

    private fun drawTuitionBuilding(theme: com.example.ui.theme.EmotionalVisualTheme) {
        val bx = 0f; val bz = -8.6f
        val by = MeshBuilder.terrainHeightAt(bx, bz)
        val wallCol = if (theme.preset == EmotionalPalettePreset.WAITING_COOL) {
            floatArrayOf(0.75f, 0.78f, 0.82f)
        } else {
            floatArrayOf(0.95f, 0.89f, 0.78f)
        }
        val roofCol = if (theme.preset == EmotionalPalettePreset.WAITING_COOL) {
            floatArrayOf(0.45f, 0.50f, 0.56f)
        } else {
            floatArrayOf(0.72f, 0.43f, 0.48f)
        }
        drawMesh(boxMesh, bx, by + 1.35f, bz, 4.4f, 2.7f, 3.0f, 0f, wallCol, fuzzyRim = 0.25f)
        drawMesh(roofMesh, bx, by + 2.7f, bz, 4.9f, 1.55f, 3.4f, 0f, roofCol, fuzzyRim = 0.30f)
        // Warm doorway & window glow
        drawMesh(boxMesh, bx, by + 0.85f, bz + 1.52f, 1.15f, 1.7f, 0.1f, 0f, floatArrayOf(0.44f, 0.30f, 0.24f))
        val winGlow = if (theme.preset == EmotionalPalettePreset.WAITING_COOL) floatArrayOf(0.85f, 0.66f, 0.42f) else floatArrayOf(1.0f, 0.88f, 0.63f)
        drawMesh(boxMesh, bx - 1.35f, by + 1.45f, bz + 1.52f, 0.75f, 0.75f, 0.1f, 0f, winGlow, emissive = 0.5f)
        drawMesh(boxMesh, bx + 1.35f, by + 1.45f, bz + 1.52f, 0.75f, 0.75f, 0.1f, 0f, winGlow, emissive = 0.5f)
    }

    private fun drawWoodenBench(x: Float, z: Float, yaw: Float) {
        val y = MeshBuilder.terrainHeightAt(x, z)
        val wood = floatArrayOf(0.62f, 0.46f, 0.36f)
        drawMesh(boxMesh, x, y + 0.38f, z, 1.65f, 0.12f, 0.58f, yaw, wood)
        drawMesh(boxMesh, x, y + 0.72f, z - 0.22f, 1.65f, 0.48f, 0.10f, yaw, wood)
        drawMesh(boxMesh, x - 0.65f, y + 0.19f, z, 0.12f, 0.38f, 0.48f, yaw, wood)
        drawMesh(boxMesh, x + 0.65f, y + 0.19f, z, 0.12f, 0.38f, 0.48f, yaw, wood)
    }

    private fun drawShadowWallAndLamp(x: Float, z: Float, theme: com.example.ui.theme.EmotionalVisualTheme) {
        val y = MeshBuilder.terrainHeightAt(x, z)
        val wallCol = if (theme.preset == EmotionalPalettePreset.WAITING_COOL) floatArrayOf(0.70f, 0.74f, 0.79f) else floatArrayOf(0.97f, 0.93f, 0.85f)
        drawMesh(boxMesh, x, y + 1.25f, z, 2.5f, 2.5f, 0.28f, -0.45f, wallCol, fuzzyRim = 0.2f)
        // Warm lamp post
        drawMesh(cylinderMesh, x - 1.35f, y + 0.75f, z + 0.85f, 0.06f, 1.5f, 0.06f, 0f, floatArrayOf(0.45f, 0.35f, 0.28f))
        drawMesh(sphereMesh, x - 1.35f, y + 1.52f, z + 0.85f, 0.18f, 0.18f, 0.18f, 0f, floatArrayOf(1.0f, 0.84f, 0.48f), emissive = 0.75f)
    }

    private fun drawNoticeboard(x: Float, z: Float) {
        val y = MeshBuilder.terrainHeightAt(x, z)
        val wood = floatArrayOf(0.55f, 0.39f, 0.29f)
        drawMesh(cylinderMesh, x - 0.55f, y + 0.75f, z, 0.06f, 1.5f, 0.06f, 0f, wood)
        drawMesh(cylinderMesh, x + 0.55f, y + 0.75f, z, 0.06f, 1.5f, 0.06f, 0f, wood)
        drawMesh(boxMesh, x, y + 1.25f, z, 1.45f, 0.95f, 0.12f, 0.3f, floatArrayOf(0.84f, 0.73f, 0.59f))
        // Two tiny paper result cards
        drawMesh(boxMesh, x - 0.28f, y + 1.26f, z + 0.08f, 0.36f, 0.48f, 0.03f, 0.3f, floatArrayOf(0.98f, 0.96f, 0.91f))
        drawMesh(boxMesh, x + 0.28f, y + 1.26f, z + 0.08f, 0.36f, 0.48f, 0.03f, 0.3f, floatArrayOf(0.98f, 0.96f, 0.91f))
    }

    private fun drawCelebrationLanternsAndStage(theme: com.example.ui.theme.EmotionalVisualTheme) {
        val lanternGlow = floatArrayOf(0.96f, 0.82f, 0.54f)
        val drapePeach = floatArrayOf(0.95f, 0.71f, 0.63f)
        val drapePink = floatArrayOf(0.91f, 0.65f, 0.74f)
        val posts = listOf(Pair(-2.8f, -3.5f), Pair(2.8f, -3.5f), Pair(-2.6f, 1.5f), Pair(2.6f, 1.5f))
        for ((idx, pos) in posts.withIndex()) {
            val y = MeshBuilder.terrainHeightAt(pos.first, pos.second)
            drawMesh(cylinderMesh, pos.first, y + 1.3f, pos.second, 0.06f, 2.6f, 0.06f, 0f, floatArrayOf(0.60f, 0.45f, 0.34f))
            val bob = sin(elapsedSec * 2.0f + idx) * 0.06f
            drawMesh(sphereMesh, pos.first, y + 2.55f + bob, pos.second, 0.22f, 0.26f, 0.22f, 0f, lanternGlow, emissive = 0.75f)
            drawMesh(boxMesh, pos.first, y + 2.15f, pos.second, 0.45f, 0.85f, 0.12f, 0f, if (idx % 2 == 0) drapePeach else drapePink, fuzzyRim = 0.4f)
        }
    }

    private fun drawWoolTree(x: Float, z: Float, scale: Float, canopyColor: FloatArray) {
        val y = MeshBuilder.terrainHeightAt(x, z)
        drawMesh(cylinderMesh, x, y + 0.75f * scale, z, 0.20f * scale, 1.5f * scale, 0.20f * scale, 0f, floatArrayOf(0.52f, 0.37f, 0.28f), fuzzyRim = 0.2f)
        drawMesh(sphereMesh, x, y + 1.9f * scale, z, 0.95f * scale, 0.85f * scale, 0.95f * scale, 0f, canopyColor, fuzzyRim = 0.45f)
        drawMesh(sphereMesh, x - 0.48f * scale, y + 1.65f * scale, z + 0.25f * scale, 0.62f * scale, 0.58f * scale, 0.62f * scale, 0f, canopyColor, fuzzyRim = 0.45f)
        drawMesh(sphereMesh, x + 0.48f * scale, y + 1.70f * scale, z - 0.2f * scale, 0.58f * scale, 0.55f * scale, 0.58f * scale, 0f, canopyColor, fuzzyRim = 0.45f)
    }

    private fun drawCottonCloud(x: Float, y: Float, z: Float) {
        val col = floatArrayOf(0.98f, 0.96f, 0.93f)
        drawMesh(sphereMesh, x, y, z, 1.3f, 0.75f, 0.85f, 0f, col, fuzzyRim = 0.5f)
        drawMesh(sphereMesh, x - 0.9f, y - 0.15f, z, 0.9f, 0.60f, 0.70f, 0f, col, fuzzyRim = 0.5f)
        drawMesh(sphereMesh, x + 0.95f, y - 0.12f, z, 0.95f, 0.62f, 0.72f, 0f, col, fuzzyRim = 0.5f)
    }

    private fun drawChenilleFlower(x: Float, z: Float, color: FloatArray, scale: Float, bloom: Float, emissive: Float = 0f) {
        val y = MeshBuilder.terrainHeightAt(x, z)
        val stemH = 0.38f * scale
        // Fuzzy sage stem
        drawMesh(cylinderMesh, x, y + stemH * 0.5f, z, 0.032f * scale, stemH, 0.032f * scale, 0f, floatArrayOf(0.49f, 0.64f, 0.45f), fuzzyRim = 0.5f)
        val headY = y + stemH
        val petalScale = (0.28f + 0.72f * bloom) * scale
        // Coiled golden center disc
        drawMesh(sphereMesh, x, headY, z, 0.09f * scale, 0.07f * scale, 0.09f * scale, 0f, floatArrayOf(0.96f, 0.82f, 0.54f), fuzzyRim = 0.6f, emissive = emissive)
        // 5 Looped Chenille Petals
        if (bloom > 0.12f) {
            for (p in 0 until 5) {
                val angle = p * (2f * PI.toFloat() / 5f)
                drawMesh(petalMesh, x, headY, z, petalScale, petalScale, petalScale, angle, color, fuzzyRim = 0.68f, emissive = emissive)
            }
        }
    }

    private fun drawHotspotMarker(x: Float, z: Float) {
        val y = MeshBuilder.terrainHeightAt(x, z) + 0.08f
        val pulse = 1.0f + 0.14f * sin(elapsedSec * 3.2f)
        drawMesh(cylinderMesh, x, y, z, 0.85f * pulse, 0.03f, 0.85f * pulse, 0f, floatArrayOf(0.96f, 0.82f, 0.54f), alpha = 0.65f, emissive = 0.6f)
        val floatY = y + 1.55f + sin(elapsedSec * 2.5f) * 0.12f
        drawMesh(sphereMesh, x, floatY, z, 0.12f, 0.12f, 0.12f, 0f, floatArrayOf(0.98f, 0.86f, 0.55f), emissive = 0.85f)
    }

    private fun drawFeltDoll(
        x: Float,
        z: Float,
        yaw: Float,
        appearance: AvatarAppearance,
        walkPhase: Float,
        speed: Float,
        isObserver: Boolean,
        waving: Boolean,
        seated: Boolean,
        fingerHeart: Boolean
    ) {
        val groundY = MeshBuilder.terrainHeightAt(x, z)
        val bob = if (speed > 0.2f && !seated) abs(sin(walkPhase)) * 0.06f else 0f
        val baseY = groundY + (if (seated) -0.18f else 0f) + bob
        val alpha = if (isObserver) 0.56f else 1.0f
        val obsGlow = if (isObserver) 1.0f else 0.0f

        val skin = hexToRgb(appearance.skinColorHex)
        val hair = hexToRgb(appearance.hairColorHex)
        val outfit = outfitColor(appearance.outfitAccentHex, appearance.schoolOutfit, sim.currentScene.chapter)

        val legSwing = if (speed > 0.2f && !seated) sin(walkPhase) * 0.25f else 0f
        val armSwing = if (speed > 0.2f && !seated) -sin(walkPhase) * 0.22f else 0f

        // Legs
        if (!seated) {
            drawMesh(cylinderMesh, x - cos(yaw) * 0.11f, baseY + 0.22f, z + sin(yaw) * 0.11f + legSwing * 0.2f, 0.075f, 0.44f, 0.075f, yaw, floatArrayOf(0.28f, 0.24f, 0.28f), alpha = alpha, observerGlow = obsGlow)
            drawMesh(cylinderMesh, x + cos(yaw) * 0.11f, baseY + 0.22f, z - sin(yaw) * 0.11f - legSwing * 0.2f, 0.075f, 0.44f, 0.075f, yaw, floatArrayOf(0.28f, 0.24f, 0.28f), alpha = alpha, observerGlow = obsGlow)
        }

        // Felt Torso / Tunic
        drawMesh(cylinderMesh, x, baseY + 0.68f, z, 0.23f, 0.56f, 0.18f, yaw, outfit, alpha = alpha, fuzzyRim = 0.5f, observerGlow = obsGlow)

        // Arms (with wave or finger-heart raise!)
        val rightArmRaise = when {
            fingerHeart -> 0.34f
            waving -> 0.42f + sin(elapsedSec * 6f) * 0.12f
            else -> armSwing * 0.15f
        }
        drawMesh(cylinderMesh, x - cos(yaw) * 0.27f, baseY + 0.68f - armSwing * 0.15f, z + sin(yaw) * 0.27f, 0.068f, 0.42f, 0.068f, yaw, outfit, alpha = alpha, fuzzyRim = 0.45f, observerGlow = obsGlow)
        drawMesh(cylinderMesh, x + cos(yaw) * 0.27f, baseY + 0.68f + rightArmRaise, z - sin(yaw) * 0.27f, 0.068f, 0.42f, 0.068f, yaw, outfit, alpha = alpha, fuzzyRim = 0.45f, observerGlow = obsGlow)

        // Tiny glowing heart sparkle when forming Korean finger heart
        if (fingerHeart) {
            drawMesh(sphereMesh, x + cos(yaw) * 0.27f, baseY + 1.24f, z - sin(yaw) * 0.27f, 0.08f, 0.08f, 0.08f, 0f, floatArrayOf(0.96f, 0.60f, 0.68f), emissive = 0.9f)
        }

        // Head
        drawMesh(sphereMesh, x, baseY + 1.18f, z, 0.24f, 0.26f, 0.24f, yaw, skin, alpha = alpha, fuzzyRim = 0.35f, observerGlow = obsGlow)

        // Hair cap & silhouette variant
        drawMesh(sphereMesh, x, baseY + 1.25f, z - cos(yaw) * 0.03f, 0.255f, 0.23f, 0.255f, yaw, hair, alpha = alpha, fuzzyRim = 0.4f, observerGlow = obsGlow)
        if (appearance.hairStyle == HairStyle.LONG_FLOWING || appearance.hairStyle == HairStyle.BRAIDED_HALF) {
            drawMesh(cylinderMesh, x - sin(yaw) * 0.16f, baseY + 0.95f, z - cos(yaw) * 0.16f, 0.19f, 0.46f, 0.11f, yaw, hair, alpha = alpha, fuzzyRim = 0.4f, observerGlow = obsGlow)
        }

        // Optional Glasses
        if (appearance.hasGlasses) {
            drawMesh(boxMesh, x + sin(yaw) * 0.22f, baseY + 1.19f, z + cos(yaw) * 0.22f, 0.24f, 0.05f, 0.04f, yaw, floatArrayOf(0.22f, 0.18f, 0.20f), alpha = alpha)
        }
    }

    private fun outfitColor(hex: String, outfit: OutfitStyle, chapter: ChapterId): FloatArray {
        return when (chapter) {
            ChapterId.REUNION, ChapterId.FINALE -> when (outfit) {
                OutfitStyle.FESTIVE_SHERWANI_GOLD -> floatArrayOf(0.90f, 0.78f, 0.56f)
                OutfitStyle.FESTIVE_SHALWAR_PEACH -> floatArrayOf(0.95f, 0.71f, 0.63f)
                else -> hexToRgb(hex)
            }
            else -> hexToRgb(hex)
        }
    }

    private fun hexToRgb(hex: String): FloatArray {
        return runCatching {
            val c = Color.parseColor(hex)
            floatArrayOf(Color.red(c) / 255f, Color.green(c) / 255f, Color.blue(c) / 255f)
        }.getOrDefault(floatArrayOf(0.85f, 0.61f, 0.67f))
    }

    private fun drawMesh(
        mesh: GlMesh,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float,
        color: FloatArray,
        alpha: Float = 1.0f,
        fuzzyRim: Float = 0.32f,
        emissive: Float = 0.0f,
        observerGlow: Float = 0.0f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.rotateM(modelMatrix, 0, Math.toDegrees(yawRad.toDouble()).toFloat(), 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniform3fv(uBaseColorLoc, 1, color, 0)
        GLES30.glUniform1f(uAlphaLoc, alpha)
        GLES30.glUniform1f(uFuzzyRimLoc, fuzzyRim)
        GLES30.glUniform1f(uEmissiveLoc, emissive)
        GLES30.glUniform1f(uObserverGlowLoc, observerGlow)
        mesh.draw(0, 1, 2)
    }
}
