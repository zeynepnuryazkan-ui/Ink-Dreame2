package com.example.ui.gl

import android.opengl.Matrix
import com.example.data.model.SimMood
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class SimAppearanceParams(
    val skinTone: String = "#E8BFA0",
    val hairStyle: String = "WAVY",
    val hairColor: String = "#3B281E",
    val eyeColor: String = "#3B2D22",
    val outfitStyle: String = "TRENCH",
    val outfitColor: String = "#A84A35",
    val glassesOn: Boolean = false,
    val bodyHeight: Float = 1.0f,
    val bodyBuild: Float = 1.0f,
    val shoulderWidth: Float = 1.0f,
    val faceRoundness: Float = 1.0f,
    val genderFrame: String = "FEMININE",
    val facialHair: String = "NONE"
)

/**
 * Stylized, well-proportioned Sims 4-inspired 3D character renderer.
 * Uses a true parent-child joint hierarchy (root -> pelvis -> spine -> shoulders/neck/head;
 * root -> hip -> knee -> ankle -> foot) so joints remain tightly aligned across every pose,
 * with balanced leg-to-torso ratios, healthy waist proportions, natural motion, and crisp,
 * mood-driven facial expressions with readable eyes, blinking, and gender diversity.
 */
class Sim3DRenderer(
    private val shader: GlShaderProgram,
    private val meshes: MeshLibrary
) {
    private val rootMat = FloatArray(16)
    private val pelvisMat = FloatArray(16)
    private val spineMat = FloatArray(16)
    private val neckMat = FloatArray(16)
    private val headMat = FloatArray(16)
    private val limbMat = FloatArray(16)
    private val midJointMat = FloatArray(16)
    private val endJointMat = FloatArray(16)
    private val partMat = FloatArray(16)

    private val darkShoeCol = floatArrayOf(0.15f, 0.14f, 0.16f, 1f)
    private val soleCol = floatArrayOf(0.88f, 0.86f, 0.82f, 1f)
    private val whiteCol = floatArrayOf(0.98f, 0.98f, 0.99f, 1f)
    private val lashCol = floatArrayOf(0.12f, 0.10f, 0.09f, 1f)
    private val pupilCol = floatArrayOf(0.05f, 0.05f, 0.07f, 1f)
    private val lipCol = floatArrayOf(0.76f, 0.40f, 0.40f, 1f)
    private val mouthDarkCol = floatArrayOf(0.40f, 0.17f, 0.18f, 1f)
    private val brassCol = floatArrayOf(0.84f, 0.68f, 0.34f, 1f)
    private val pantsCol = floatArrayOf(0.20f, 0.24f, 0.31f, 1f)
    private val sportPantsCol = floatArrayOf(0.16f, 0.19f, 0.24f, 1f)
    private val shadowCol = floatArrayOf(0.05f, 0.07f, 0.10f, 0.32f)

    fun drawSim(
        vpMatrix: FloatArray,
        x: Float,
        y: Float,
        z: Float,
        facingRad: Float,
        appearance: SimAppearanceParams,
        walkPhase: Float,
        isMoving: Boolean,
        isRunning: Boolean,
        isSeated: Boolean,
        isSleeping: Boolean,
        isTalking: Boolean,
        timeSec: Float,
        plumbobColorHex: String? = null,
        mood: SimMood = SimMood.HAPPY
    ) {
        val skin = GlMath.parseHexToRgba(appearance.skinTone, 1f, 0xFFE8BFA0.toInt())
        val hair = GlMath.parseHexToRgba(appearance.hairColor, 1f, 0xFF3B281E.toInt())
        val eye = GlMath.parseHexToRgba(appearance.eyeColor, 1f, 0xFF3B2D22.toInt())
        val outfit = GlMath.parseHexToRgba(appearance.outfitColor, 1f, 0xFFA84A35.toInt())
        val outfitDark = GlMath.shadeRgba(outfit, 0.76f)
        val outfitLight = GlMath.shadeRgba(outfit, 1.15f)
        val skinShadow = GlMath.shadeRgba(skin, 0.88f)
        val blushCol = floatArrayOf(
            (skin[0] * 0.78f + 0.22f * 0.96f).coerceIn(0f, 1f),
            (skin[1] * 0.80f + 0.20f * 0.48f).coerceIn(0f, 1f),
            (skin[2] * 0.82f + 0.18f * 0.48f).coerceIn(0f, 1f),
            1f
        )
        val trousers = if (appearance.outfitStyle == "SPORT") sportPantsCol else pantsCol
        val trouserDark = GlMath.shadeRgba(trousers, 0.82f)

        // Balanced stylized proportions according to chosen gender frame
        val isFem = appearance.genderFrame == "FEMININE"
        val isMasc = appearance.genderFrame == "MASCULINE"
        val hScale = appearance.bodyHeight.coerceIn(0.68f, 1.12f)
        val build = appearance.bodyBuild.coerceIn(0.88f, 1.18f)
        val shW = (appearance.shoulderWidth * if (isMasc) 1.13f else if (isFem) 0.92f else 1.0f).coerceIn(0.88f, 1.24f)
        val faceR = appearance.faceRoundness.coerceIn(0.90f, 1.12f)
        val chestW = (if (isMasc) 0.40f else 0.365f) * build * shW
        val hipW = 0.365f * build * (if (isFem) 1.06f else if (isMasc) 0.92f else 1.0f)
        val waistW = maxOf(0.295f * build, minOf(chestW, hipW) * (if (isFem) 0.79f else if (isMasc) 0.93f else 0.88f))

        // Soft grounded contact shadow beneath feet
        if (!isSleeping) {
            Matrix.setIdentityM(rootMat, 0)
            Matrix.translateM(rootMat, 0, x, y + 0.018f, z)
            Matrix.scaleM(rootMat, 0, 0.54f * build, 0.018f, 0.48f * build)
            shader.drawMesh(meshes.cylinder, vpMatrix, rootMat, shadowCol, specular = 0f)
        }

        val facingDeg = (facingRad * 180f / PI.toFloat())
        val isActiveWalk = isMoving && !isSeated && !isSleeping
        val strideAmp = when {
            !isActiveWalk -> 0f
            isRunning -> 42f
            else -> 28f
        }
        val bobY = if (isActiveWalk) abs(sin(walkPhase)) * (if (isRunning) 0.055f else 0.028f) else 0f
        val breath = sin(timeSec * (if (isSleeping) 1.3f else 2.2f)) * (if (isSleeping) 0.010f else 0.008f)
        val idleSwayX = if (!isActiveWalk && !isSeated && !isSleeping) sin(timeSec * 0.95f) * 0.012f else 0f
        val hipTwistY = if (isActiveWalk) sin(walkPhase) * (if (isRunning) 6.5f else 4.2f) else 0f
        val spineCounterTwistY = if (isActiveWalk) -hipTwistY * 1.45f else sin(timeSec * 0.7f) * 1.5f

        // --- ROOT TRANSFORM ---
        Matrix.setIdentityM(rootMat, 0)
        if (isSleeping) {
            Matrix.translateM(rootMat, 0, x, y + 0.42f, z)
            Matrix.rotateM(rootMat, 0, facingDeg, 0f, 1f, 0f)
            Matrix.rotateM(rootMat, 0, -90f, 1f, 0f, 0f)
        } else {
            val seatDrop = if (isSeated) -0.32f else 0f
            Matrix.translateM(rootMat, 0, x, y + bobY + seatDrop, z)
            Matrix.rotateM(rootMat, 0, facingDeg, 0f, 1f, 0f)
        }
        Matrix.scaleM(rootMat, 0, 1f, hScale, 1f)

        // --- PELVIS (Hip pivot at y = 0.76 — balanced ~45% leg ratio, never overly long) ---
        val hipY = 0.76f
        val hipSpacing = 0.105f * build
        Matrix.translateM(pelvisMat, 0, rootMat, 0, idleSwayX, hipY, 0f)
        Matrix.rotateM(pelvisMat, 0, hipTwistY, 0f, 1f, 0f)

        // Rounded pelvic volume (seamlessly bridges thighs and lower torso)
        copyMat(partMat, pelvisMat)
        Matrix.translateM(partMat, 0, 0f, 0.055f, 0f)
        Matrix.scaleM(partMat, 0, hipW, 0.21f, 0.245f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, trousers, specular = 0.10f)

        // Waistband / belt connector (smooth transition to torso)
        copyMat(partMat, pelvisMat)
        Matrix.translateM(partMat, 0, 0f, 0.115f, 0f)
        Matrix.scaleM(partMat, 0, waistW * 1.02f, 0.085f, 0.23f * build)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, if (appearance.outfitStyle == "TRENCH") darkShoeCol else trouserDark, specular = 0.18f)

        // --- LEGS (children of pelvisMat — exact thigh 0.35 + shin 0.34 + ankle/foot 0.07 = 0.76) ---
        val legSwingL = when {
            isSeated -> -86f
            isSleeping -> -3f
            else -> sin(walkPhase) * strideAmp
        }
        val legSwingR = when {
            isSeated -> -86f
            isSleeping -> 3f
            else -> -sin(walkPhase) * strideAmp
        }
        val kneeBendL = when {
            isSeated -> 86f
            isSleeping -> 6f
            isActiveWalk -> (sin(walkPhase + 1.15f) * (if (isRunning) 32f else 19f) + (if (isRunning) 26f else 16f)).coerceIn(3f, 68f)
            else -> 3f
        }
        val kneeBendR = when {
            isSeated -> 86f
            isSleeping -> 6f
            isActiveWalk -> (-sin(walkPhase + 1.15f) * (if (isRunning) 32f else 19f) + (if (isRunning) 26f else 16f)).coerceIn(3f, 68f)
            else -> 3f
        }
        val anklePitchL = when {
            isSeated -> 0f
            isActiveWalk -> (-legSwingL * 0.30f).coerceIn(-16f, 16f)
            else -> 0f
        }
        val anklePitchR = when {
            isSeated -> 0f
            isActiveWalk -> (-legSwingR * 0.30f).coerceIn(-16f, 16f)
            else -> 0f
        }
        val isSportShoe = appearance.outfitStyle == "SPORT"
        drawLeg(vpMatrix, -hipSpacing, legSwingL, kneeBendL, anklePitchL, build, trousers, darkShoeCol, soleCol, isSportShoe, whiteCol)
        drawLeg(vpMatrix, hipSpacing, legSwingR, kneeBendR, anklePitchR, build, trousers, darkShoeCol, soleCol, isSportShoe, whiteCol)

        // --- SPINE / TORSO (true child of pelvisMat so arms, neck & head ALWAYS follow torso tilt/twist!) ---
        val torsoTilt = when {
            isSleeping -> 0f
            isActiveWalk && isRunning -> 8.5f
            isActiveWalk -> 3.0f
            isSeated -> 3.5f
            mood == SimMood.STRESSED -> 5.5f
            mood == SimMood.UNCOMFORTABLE -> 3.5f
            else -> 0f
        }
        Matrix.translateM(spineMat, 0, pelvisMat, 0, 0f, 0.12f, 0f)
        Matrix.rotateM(spineMat, 0, spineCounterTwistY, 0f, 1f, 0f)
        Matrix.rotateM(spineMat, 0, torsoTilt, 1f, 0f, 0f)

        // Lower abdomen (healthy natural taper from pelvis into chest)
        copyMat(partMat, spineMat)
        Matrix.translateM(partMat, 0, 0f, 0.11f + breath * 0.3f, 0f)
        Matrix.scaleM(partMat, 0, waistW, 0.24f, 0.225f * build)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, outfit, specular = 0.15f)

        // Upper ribcage / chest (child of spineMat)
        copyMat(partMat, spineMat)
        Matrix.translateM(partMat, 0, 0f, 0.27f + breath, 0f)
        Matrix.scaleM(partMat, 0, chestW, 0.34f, 0.24f * build)
        shader.drawMesh(meshes.torsoMesh, vpMatrix, partMat, outfit, specular = 0.16f)

        // Soft collarbone / trapezius bridge so shoulders & neck connect smoothly
        copyMat(partMat, spineMat)
        Matrix.translateM(partMat, 0, 0f, 0.415f + breath, -0.004f)
        Matrix.scaleM(partMat, 0, chestW * 0.94f, 0.115f, 0.195f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, outfit, specular = 0.14f)

        // Outfit Detail Layer (attached strictly to spineMat/pelvisMat!)
        when (appearance.outfitStyle) {
            "TRENCH" -> {
                // Lower coat skirt overlapping hips naturally
                copyMat(partMat, pelvisMat)
                Matrix.translateM(partMat, 0, 0f, -0.04f, 0f)
                Matrix.scaleM(partMat, 0, hipW * 1.08f, 0.29f, 0.27f * build)
                shader.drawMesh(meshes.torsoMesh, vpMatrix, partMat, outfitDark, specular = 0.14f)
                // Coat collar lapels
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, spineMat)
                    Matrix.translateM(partMat, 0, side * 0.055f, 0.37f + breath, 0.098f * build)
                    Matrix.rotateM(partMat, 0, side * -18f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.055f, 0.16f, 0.032f)
                    shader.drawMesh(meshes.cube, vpMatrix, partMat, outfitLight, specular = 0.15f)
                }
            }
            "BLAZER" -> {
                // Crisp inner shirt V-front
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.29f + breath, 0.106f * build)
                Matrix.scaleM(partMat, 0, 0.105f * build, 0.24f, 0.036f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, whiteCol, specular = 0.1f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, spineMat)
                    Matrix.translateM(partMat, 0, side * 0.068f, 0.31f + breath, 0.102f * build)
                    Matrix.rotateM(partMat, 0, side * -12f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.042f, 0.22f, 0.028f)
                    shader.drawMesh(meshes.cube, vpMatrix, partMat, outfitDark, specular = 0.15f)
                }
            }
            "SWEATER" -> {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.44f + breath, 0f)
                Matrix.scaleM(partMat, 0, 0.165f * build, 0.085f, 0.155f * build)
                shader.drawMesh(meshes.cylinder, vpMatrix, partMat, outfitLight, specular = 0.08f)
            }
            "SPORT" -> {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.27f + breath, 0.112f * build)
                Matrix.scaleM(partMat, 0, chestW * 0.90f, 0.055f, 0.028f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, whiteCol, specular = 0.15f)
            }
            "DRESS" -> {
                // Elegant flowing dress/skirt over pelvis down past thighs
                copyMat(partMat, pelvisMat)
                Matrix.translateM(partMat, 0, 0f, -0.14f, 0f)
                Matrix.scaleM(partMat, 0, hipW * 1.16f, 0.42f, 0.28f * build)
                shader.drawMesh(meshes.cylinder, vpMatrix, partMat, outfitDark, specular = 0.16f)
                // Feminine neckline & bodice accent
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.36f + breath, 0.088f * build)
                Matrix.scaleM(partMat, 0, chestW * 0.72f, 0.045f, 0.024f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, outfitLight, specular = 0.22f)
            }
            "VEST" -> {
                // White inner shirt body
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.28f + breath, 0.104f * build)
                Matrix.scaleM(partMat, 0, chestW * 0.88f, 0.28f, 0.034f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, whiteCol, specular = 0.1f)
                // Tailored dark vest overlay
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.25f + breath, 0.098f * build)
                Matrix.scaleM(partMat, 0, chestW * 0.96f, 0.22f, 0.036f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, outfitDark, specular = 0.20f)
                // Silk necktie / cravat
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.33f + breath, 0.118f * build)
                Matrix.scaleM(partMat, 0, 0.032f, 0.14f, 0.016f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, brassCol, specular = 0.35f)
            }
            "BOHEMIAN" -> {
                // Artistic draped scarf & tunic
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.39f + breath, 0.012f)
                Matrix.scaleM(partMat, 0, chestW * 1.10f, 0.14f, 0.23f * build)
                shader.drawMesh(meshes.torsoMesh, vpMatrix, partMat, outfitLight, specular = 0.15f)
                // Scarf sash hanging across chest
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0.065f, 0.22f + breath, 0.108f * build)
                Matrix.rotateM(partMat, 0, -14f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, 0.048f, 0.26f, 0.022f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, brassCol, specular = 0.18f)
            }
        }

        // --- ARMS (children of spineMat — tucked right into upper torso shoulder sockets!) ---
        val shoulderX = chestW * 0.485f
        val shoulderY = 0.39f + breath
        val armSwingL = when {
            isSleeping -> 4f
            isSeated -> -22f
            isTalking -> -24f + sin(timeSec * 5.2f) * 14f
            isActiveWalk -> -sin(walkPhase) * strideAmp * 0.78f
            else -> sin(timeSec * 1.1f) * 2.5f + 2f
        }
        val armSwingR = when {
            isSleeping -> 4f
            isSeated -> -22f
            isTalking -> -18f + cos(timeSec * 4.8f) * 12f
            isActiveWalk -> sin(walkPhase) * strideAmp * 0.78f
            else -> -sin(timeSec * 1.1f) * 2.5f + 2f
        }
        val elbowBendL = when {
            isSleeping -> -14f
            isSeated -> -60f
            isTalking -> -44f - abs(sin(timeSec * 3.8f)) * 12f
            isActiveWalk && isRunning -> -58f
            isActiveWalk -> -16f - (cos(walkPhase) * 8f).coerceAtLeast(0f)
            else -> -13f
        }
        val elbowBendR = when {
            isSleeping -> -14f
            isSeated -> -60f
            isTalking -> -40f - abs(cos(timeSec * 3.5f)) * 12f
            isActiveWalk && isRunning -> -58f
            isActiveWalk -> -16f - (-cos(walkPhase) * 8f).coerceAtLeast(0f)
            else -> -13f
        }
        val outArmDeg = if (isSleeping) 10f else if (isSeated) 11f else 9f
        drawArm(vpMatrix, -shoulderX, shoulderY, armSwingL, elbowBendL, -outArmDeg, build, outfit, outfitDark, skin)
        drawArm(vpMatrix, shoulderX, shoulderY, armSwingR, elbowBendR, outArmDeg, build, outfit, outfitDark, skin)

        // --- NECK & EXPRESSIVE HEAD (children of spineMat — locked straight to shoulders!) ---
        val neckR = if (isMasc) 0.132f else if (isFem) 0.108f else 0.118f
        Matrix.translateM(neckMat, 0, spineMat, 0, 0f, 0.44f + breath, 0f)
        copyMat(partMat, neckMat)
        Matrix.translateM(partMat, 0, 0f, 0.055f, 0f)
        Matrix.scaleM(partMat, 0, neckR * build, 0.145f, (neckR * 0.95f) * build)
        shader.drawMesh(meshes.cylinder, vpMatrix, partMat, skinShadow, specular = 0.12f)

        val headNodX = when {
            isTalking -> sin(timeSec * 4.5f) * 3.5f
            mood == SimMood.STRESSED || mood == SimMood.UNCOMFORTABLE -> 5f
            isSeated -> 2f
            else -> sin(timeSec * 1.15f) * 1.2f
        }
        val headTurnY = when {
            isTalking -> sin(timeSec * 2.8f) * 4.5f
            isActiveWalk -> 0f
            else -> sin(timeSec * 0.72f) * 3.0f
        }
        // Keep head upright even when torso leans slightly forward while running
        val headCounterPitch = -torsoTilt * 0.6f + headNodX
        Matrix.translateM(headMat, 0, neckMat, 0, 0f, 0.205f, 0.008f)
        Matrix.rotateM(headMat, 0, headTurnY, 0f, 1f, 0f)
        Matrix.rotateM(headMat, 0, headCounterPitch, 1f, 0f, 0f)

        // Stylized Sims 4 head silhouette (cleanly readable ~6.0 head-heights!)
        val craniumW = (if (isMasc) 0.292f else 0.282f) * faceR
        val craniumH = if (isMasc) 0.322f else 0.312f
        val craniumD = 0.275f
        copyMat(partMat, headMat)
        Matrix.scaleM(partMat, 0, craniumW, craniumH, craniumD)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skin, specular = 0.16f)

        // Soft cheek & jaw fullness (more angular/squared jaw for masculine frame)
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, -0.072f, 0.022f)
        Matrix.scaleM(partMat, 0, (if (isMasc) 0.215f else 0.198f) * faceR, if (isMasc) 0.165f else 0.150f, if (isMasc) 0.215f else 0.200f)
        shader.drawMesh(if (isMasc) meshes.capsule else meshes.sphere, vpMatrix, partMat, skin, specular = 0.14f)

        if (isMasc) {
            // Subtle squared chin contour for masculine silhouette
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, -0.105f, 0.078f)
            Matrix.scaleM(partMat, 0, 0.115f * faceR, 0.068f, 0.088f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, skin, specular = 0.12f)
        }

        // Gentle warm blush on cheeks (feminine/androgynous or Flirty mood)
        val showBlush = (!isMasc && (mood == SimMood.FLIRTY || mood == SimMood.HAPPY || mood == SimMood.INSPIRED || mood == SimMood.ENERGIZED)) ||
            (isMasc && mood == SimMood.FLIRTY)
        if (showBlush) {
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * 0.078f * faceR, -0.024f, 0.098f)
                Matrix.scaleM(partMat, 0, 0.048f, 0.026f, 0.022f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, blushCol, specular = 0.06f)
            }
        }

        // Rounded ears with subtle recess positioning
        for (side in floatArrayOf(-1f, 1f)) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * (craniumW * 0.495f), 0.002f, -0.008f)
            Matrix.scaleM(partMat, 0, 0.046f, 0.072f, 0.036f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinShadow, specular = 0.10f)
        }

        // Sculpted cute stylized nose (protruding cleanly from front of face)
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, -0.014f, 0.138f)
        Matrix.rotateM(partMat, 0, -14f, 1f, 0f, 0f)
        Matrix.scaleM(partMat, 0, 0.034f, 0.058f, 0.044f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, skinShadow, specular = 0.18f)
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, -0.028f, 0.152f)
        Matrix.scaleM(partMat, 0, 0.032f, 0.028f, 0.030f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skin, specular = 0.22f)

        // --- CLEAR, READABLE, EXPRESSIVE EYES (positioned on outer front surface — ZERO clipping!) ---
        val blinkCycle = (timeSec + appearance.hairStyle.hashCode() * 0.17f) % 4.1f
        val isBlinking = isSleeping || (blinkCycle > 3.92f)
        val eyeX = 0.055f * faceR
        val eyeY = 0.024f
        val eyeZ = 0.129f // cleanly proud of cranium Z radius (0.1375f curved down at eyeX)

        // Mood-driven brow angle & height
        val (browYOffset, browTiltInner) = when {
            isSleeping -> 0.036f to -2f
            mood == SimMood.STRESSED -> 0.034f to 16f        // worried raised inner brows
            mood == SimMood.UNCOMFORTABLE -> 0.035f to 10f
            mood == SimMood.FOCUSED -> 0.033f to -8f         // determined gentle furrow
            mood == SimMood.FLIRTY -> 0.044f to -6f          // playful lifted arch
            mood == SimMood.INSPIRED || mood == SimMood.ENERGIZED -> 0.046f to -5f
            else -> 0.042f to -4f                            // warm open happy brows
        }

        for (side in floatArrayOf(-1f, 1f)) {
            if (isBlinking) {
                // Peaceful curved closed eyelid lash line
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY - 0.004f, eyeZ + 0.008f)
                Matrix.rotateM(partMat, 0, side * 5f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, 0.052f, 0.011f, 0.016f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, lashCol, specular = 0.05f)
            } else {
                // Crisp bright Sclera
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY, eyeZ)
                Matrix.scaleM(partMat, 0, 0.058f, 0.048f, 0.024f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, whiteCol, specular = 0.45f)

                // Vivid colored Iris
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY - 0.001f, eyeZ + 0.011f)
                Matrix.scaleM(partMat, 0, 0.036f, 0.038f, 0.014f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, eye, specular = 0.65f)

                // Deep centered Pupil
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY - 0.001f, eyeZ + 0.016f)
                Matrix.scaleM(partMat, 0, 0.019f, 0.020f, 0.010f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, pupilCol, specular = 0.9f)

                // Bright white Catchlight sparkle (brings eyes to life!)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX + 0.008f, eyeY + 0.009f, eyeZ + 0.021f)
                Matrix.scaleM(partMat, 0, 0.011f, 0.011f, 0.008f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, whiteCol, specular = 1.0f, emission = 0.65f)

                // Upper eyelid / lash arch for crisp contrast
                if (!isMasc) {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, side * eyeX, eyeY + 0.020f, eyeZ + 0.008f)
                    Matrix.rotateM(partMat, 0, side * -6f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.056f, 0.012f, 0.018f)
                    shader.drawMesh(meshes.cube, vpMatrix, partMat, lashCol, specular = 0.1f)
                }
            }

            // Expressive arched Eyebrow (thicker & straighter for masculine frame)
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * eyeX, eyeY + (if (isMasc) browYOffset - 0.004f else browYOffset), eyeZ + 0.009f)
            Matrix.rotateM(partMat, 0, side * (if (isMasc) browTiltInner * 0.45f else browTiltInner), 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, if (isMasc) 0.062f else 0.056f, if (isMasc) 0.018f else 0.013f, 0.018f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, hair, specular = 0.05f)
        }

        // --- EXPRESSIVE MOUTH (synced to mood, talking & sleeping!) ---
        val activeLipCol = if (isMasc) skinShadow else lipCol
        val mouthW = when {
            mood == SimMood.HAPPY || mood == SimMood.INSPIRED || mood == SimMood.ENERGIZED -> 0.072f
            mood == SimMood.FLIRTY -> 0.064f
            mood == SimMood.STRESSED || mood == SimMood.UNCOMFORTABLE -> 0.052f
            isSleeping -> 0.044f
            else -> 0.060f
        }
        val mouthH = if (isTalking) 0.022f + abs(sin(timeSec * 11f)) * 0.018f else if (isMasc) 0.015f else 0.018f
        val mouthTiltZ = if (mood == SimMood.FLIRTY) -6f else 0f
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, -0.074f, 0.123f)
        if (mouthTiltZ != 0f) Matrix.rotateM(partMat, 0, mouthTiltZ, 0f, 0f, 1f)
        Matrix.scaleM(partMat, 0, mouthW, mouthH, 0.022f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, if (isTalking && mouthH > 0.026f) mouthDarkCol else activeLipCol, specular = 0.28f)

        // Subtle smile corners for happy / inspired / energetic / flirty moods
        if (!isTalking && (mood == SimMood.HAPPY || mood == SimMood.INSPIRED || mood == SimMood.ENERGIZED || mood == SimMood.FLIRTY)) {
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * (mouthW * 0.42f), -0.067f, 0.121f)
                Matrix.rotateM(partMat, 0, side * 26f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, 0.022f, 0.012f, 0.016f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, activeLipCol, specular = 0.2f)
            }
        } else if (!isTalking && (mood == SimMood.STRESSED || mood == SimMood.UNCOMFORTABLE)) {
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * (mouthW * 0.42f), -0.082f, 0.121f)
                Matrix.rotateM(partMat, 0, side * -24f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, 0.020f, 0.011f, 0.015f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, activeLipCol, specular = 0.2f)
            }
        }

        // Optional Brass Literary Glasses (aligned cleanly around larger expressive eyes)
        if (appearance.glassesOn) {
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY, eyeZ + 0.028f)
                Matrix.rotateM(partMat, 0, 90f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.072f, 0.016f, 0.064f)
                shader.drawMesh(meshes.ring, vpMatrix, partMat, brassCol, specular = 0.78f)
            }
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, eyeY + 0.005f, eyeZ + 0.029f)
            Matrix.scaleM(partMat, 0, 0.044f, 0.010f, 0.010f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, brassCol, specular = 0.75f)
        }

        // --- 3D FACIAL HAIR ---
        drawFacialHair(vpMatrix, appearance.facialHair, hair, faceR)

        // --- 9 SCULPTED 3D HAIRSTYLES ---
        drawHairstyle(vpMatrix, appearance.hairStyle, hair, faceR)

        // --- FLOATING 3D SIMS PLUMBOB ---
        if (!plumbobColorHex.isNullOrBlank()) {
            val plumbobCol = GlMath.parseHexToRgba(plumbobColorHex, 0.92f, 0xFF56C24A.toInt())
            val floatY = 1.94f * hScale + sin(timeSec * 3.0f) * 0.05f
            Matrix.setIdentityM(partMat, 0)
            Matrix.translateM(partMat, 0, x, y + floatY, z)
            Matrix.rotateM(partMat, 0, timeSec * 72f, 0f, 1f, 0f)
            Matrix.scaleM(partMat, 0, 0.22f, 0.32f, 0.22f)
            shader.drawMesh(meshes.octahedron, vpMatrix, partMat, plumbobCol, specular = 0.9f, emission = 0.35f)
        }
    }

    private fun drawLeg(
        vpMatrix: FloatArray,
        offsetX: Float,
        swingXDeg: Float,
        kneeBendDeg: Float,
        anklePitchDeg: Float,
        build: Float,
        trousersCol: FloatArray,
        shoeCol: FloatArray,
        soleCol: FloatArray,
        isSportShoe: Boolean,
        whiteCol: FloatArray
    ) {
        // Hip pivot (child of pelvisMat)
        Matrix.translateM(limbMat, 0, pelvisMat, 0, offsetX, 0.0f, 0f)
        Matrix.rotateM(limbMat, 0, swingXDeg, 1f, 0f, 0f)

        // Hip joint ball for gap-free rotation
        copyMat(partMat, limbMat)
        Matrix.scaleM(partMat, 0, 0.145f * build, 0.14f, 0.145f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Thigh (length 0.35, centered at -0.175)
        copyMat(partMat, limbMat)
        Matrix.translateM(partMat, 0, 0f, -0.175f, 0f)
        Matrix.scaleM(partMat, 0, 0.155f * build, 0.36f, 0.155f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Knee joint ball (at -0.35)
        Matrix.translateM(midJointMat, 0, limbMat, 0, 0f, -0.35f, 0f)
        copyMat(partMat, midJointMat)
        Matrix.scaleM(partMat, 0, 0.118f * build, 0.118f, 0.118f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Calf / Shin (length 0.34, centered at -0.17 below knee)
        Matrix.rotateM(midJointMat, 0, kneeBendDeg, 1f, 0f, 0f)
        copyMat(partMat, midJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.17f, 0f)
        Matrix.scaleM(partMat, 0, 0.125f * build, 0.35f, 0.125f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, trousersCol, specular = 0.10f)

        // Ankle joint (at -0.34 below knee -> world y ≈ 0.07)
        Matrix.translateM(endJointMat, 0, midJointMat, 0, 0f, -0.34f, 0f)
        Matrix.rotateM(endJointMat, 0, anklePitchDeg, 1f, 0f, 0f)
        copyMat(partMat, endJointMat)
        Matrix.scaleM(partMat, 0, 0.088f * build, 0.082f, 0.088f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, if (isSportShoe) whiteCol else shoeCol, specular = 0.2f)

        // Sculpted Shoe + Sole (grounded cleanly at y = 0.00!)
        val mainShoe = if (isSportShoe) whiteCol else shoeCol
        copyMat(partMat, endJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.030f, 0.045f)
        Matrix.scaleM(partMat, 0, 0.118f * build, 0.072f, 0.21f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, mainShoe, specular = 0.26f)
        copyMat(partMat, endJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.056f, 0.045f)
        Matrix.scaleM(partMat, 0, 0.122f * build, 0.028f, 0.215f)
        shader.drawMesh(meshes.cube, vpMatrix, partMat, soleCol, specular = 0.12f)
    }

    private fun drawArm(
        vpMatrix: FloatArray,
        offsetX: Float,
        shoulderY: Float,
        swingXDeg: Float,
        elbowDeg: Float,
        outZDeg: Float,
        build: Float,
        sleeveCol: FloatArray,
        cuffCol: FloatArray,
        skinCol: FloatArray
    ) {
        // Shoulder pivot (child of spineMat — NEVER detaches when torso bends!)
        Matrix.translateM(limbMat, 0, spineMat, 0, offsetX, shoulderY, 0f)
        Matrix.rotateM(limbMat, 0, outZDeg, 0f, 0f, 1f)
        Matrix.rotateM(limbMat, 0, swingXDeg, 1f, 0f, 0f)

        // Smooth rounded shoulder cap
        copyMat(partMat, limbMat)
        Matrix.scaleM(partMat, 0, 0.124f * build, 0.122f, 0.120f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, sleeveCol, specular = 0.14f)

        // Upper arm (length 0.25)
        copyMat(partMat, limbMat)
        Matrix.translateM(partMat, 0, 0f, -0.125f, 0f)
        Matrix.scaleM(partMat, 0, 0.106f * build, 0.26f, 0.106f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, sleeveCol, specular = 0.14f)

        // Elbow joint ball (at -0.25)
        Matrix.translateM(midJointMat, 0, limbMat, 0, 0f, -0.25f, 0f)
        copyMat(partMat, midJointMat)
        Matrix.scaleM(partMat, 0, 0.088f * build, 0.088f, 0.088f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, cuffCol, specular = 0.14f)

        // Forearm (length 0.23)
        Matrix.rotateM(midJointMat, 0, elbowDeg, 1f, 0f, 0f)
        copyMat(partMat, midJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.115f, 0f)
        Matrix.scaleM(partMat, 0, 0.090f * build, 0.24f, 0.090f * build)
        shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, cuffCol, specular = 0.14f)

        // Wrist cuff + Sculpted Hand (at -0.24 below elbow)
        Matrix.translateM(endJointMat, 0, midJointMat, 0, 0f, -0.24f, 0.006f)
        copyMat(partMat, endJointMat)
        Matrix.scaleM(partMat, 0, 0.068f * build, 0.056f, 0.060f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinCol, specular = 0.14f)
        copyMat(partMat, endJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.025f, 0.008f)
        Matrix.scaleM(partMat, 0, 0.072f * build, 0.086f, 0.056f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinCol, specular = 0.16f)
    }

    private fun drawHairstyle(
        vpMatrix: FloatArray,
        style: String,
        hair: FloatArray,
        faceR: Float
    ) {
        val hairDark = GlMath.shadeRgba(hair, 0.85f)
        // Base scalp cap tailored tightly to the fuller cranium
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, 0.060f, -0.016f)
        Matrix.scaleM(partMat, 0, 0.300f * faceR, 0.268f, 0.292f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.22f)

        when (style) {
            "SHORT" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.132f, 0.044f)
                Matrix.scaleM(partMat, 0, 0.225f * faceR, 0.115f, 0.195f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.22f)
            }
            "LONG" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.15f, -0.095f)
                Matrix.scaleM(partMat, 0, 0.29f * faceR, 0.38f, 0.16f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, hair, specular = 0.22f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, side * 0.130f * faceR, -0.095f, 0.016f)
                    Matrix.scaleM(partMat, 0, 0.078f, 0.25f, 0.098f)
                    shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairDark, specular = 0.2f)
                }
            }
            "BUN" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.175f, -0.105f)
                Matrix.scaleM(partMat, 0, 0.155f, 0.145f, 0.155f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.24f)
            }
            "CURLY" -> {
                val offsets = arrayOf(
                    floatArrayOf(-0.12f, 0.10f, 0.02f),
                    floatArrayOf(0.12f, 0.10f, 0.02f),
                    floatArrayOf(-0.14f, 0.0f, -0.04f),
                    floatArrayOf(0.14f, 0.0f, -0.04f),
                    floatArrayOf(0f, 0.165f, 0.01f),
                    floatArrayOf(0f, 0.065f, -0.13f),
                    floatArrayOf(-0.09f, -0.04f, -0.12f),
                    floatArrayOf(0.09f, -0.04f, -0.12f)
                )
                for (o in offsets) {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, o[0] * faceR, o[1], o[2])
                    Matrix.scaleM(partMat, 0, 0.138f, 0.138f, 0.138f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.18f)
                }
            }
            "PONYTAIL" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.025f, -0.152f)
                Matrix.rotateM(partMat, 0, 26f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.105f, 0.27f, 0.105f)
                shader.drawMesh(meshes.limbTapered, vpMatrix, partMat, hairDark, specular = 0.22f)
            }
            "FADE" -> {
                // Modern textured fade — close-cropped sides with textured top
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.142f, 0.028f)
                Matrix.scaleM(partMat, 0, 0.205f * faceR, 0.118f, 0.205f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairDark, specular = 0.25f)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.165f, 0.052f)
                Matrix.scaleM(partMat, 0, 0.165f * faceR, 0.065f, 0.145f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.28f)
            }
            "BOB" -> {
                // Classic clean chin-length bob
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.045f, -0.065f)
                Matrix.scaleM(partMat, 0, 0.315f * faceR, 0.27f, 0.225f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.22f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, side * 0.138f * faceR, -0.055f, 0.022f)
                    Matrix.scaleM(partMat, 0, 0.075f, 0.21f, 0.095f)
                    shader.drawMesh(meshes.capsule, vpMatrix, partMat, hair, specular = 0.2f)
                }
            }
            "AFRO" -> {
                // Voluminous rich artistic curls
                val offsets = arrayOf(
                    floatArrayOf(-0.14f, 0.12f, 0.02f),
                    floatArrayOf(0.14f, 0.12f, 0.02f),
                    floatArrayOf(-0.16f, 0.02f, -0.04f),
                    floatArrayOf(0.16f, 0.02f, -0.04f),
                    floatArrayOf(0f, 0.190f, 0.0f),
                    floatArrayOf(0f, 0.095f, -0.15f),
                    floatArrayOf(-0.11f, -0.02f, -0.13f),
                    floatArrayOf(0.11f, -0.02f, -0.13f),
                    floatArrayOf(0f, 0.145f, 0.09f)
                )
                for (o in offsets) {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, o[0] * faceR, o[1], o[2])
                    Matrix.scaleM(partMat, 0, 0.155f, 0.155f, 0.155f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.14f)
                }
            }
            else -> {
                // WAVY: fuller balanced side + back waves framing face nicely
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.06f, -0.095f)
                Matrix.scaleM(partMat, 0, 0.305f * faceR, 0.24f, 0.168f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hair, specular = 0.22f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, side * 0.132f * faceR, -0.03f, 0.008f)
                    Matrix.scaleM(partMat, 0, 0.090f, 0.18f, 0.115f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.2f)
                }
            }
        }
    }

    private fun drawFacialHair(
        vpMatrix: FloatArray,
        style: String,
        hairColor: FloatArray,
        faceR: Float
    ) {
        if (style == "NONE") return
        val beardCol = GlMath.shadeRgba(hairColor, 0.88f)
        when (style) {
            "STUBBLE" -> {
                // Soft 5 o'clock shadow on chin and jaw
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.088f, 0.075f)
                Matrix.scaleM(partMat, 0, 0.185f * faceR, 0.095f, 0.135f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, beardCol, specular = 0.02f)
            }
            "MUSTACHE" -> {
                // Crisp styled mustache above upper lip
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.052f, 0.136f)
                Matrix.scaleM(partMat, 0, 0.092f, 0.018f, 0.024f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.12f)
            }
            "BEARD" -> {
                // Full sculpted beard around jaw and chin
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.096f, 0.082f)
                Matrix.scaleM(partMat, 0, 0.205f * faceR, 0.125f, 0.155f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, beardCol, specular = 0.08f)
                // Mustache connector
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.052f, 0.136f)
                Matrix.scaleM(partMat, 0, 0.095f, 0.020f, 0.024f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.10f)
            }
            "GOATEE" -> {
                // Neat goatee on chin and under lip
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.098f, 0.122f)
                Matrix.scaleM(partMat, 0, 0.065f, 0.055f, 0.038f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.10f)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.052f, 0.136f)
                Matrix.scaleM(partMat, 0, 0.078f, 0.018f, 0.022f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.10f)
            }
        }
    }

    private fun copyMat(dst: FloatArray, src: FloatArray) {
        System.arraycopy(src, 0, dst, 0, 16)
    }
}
