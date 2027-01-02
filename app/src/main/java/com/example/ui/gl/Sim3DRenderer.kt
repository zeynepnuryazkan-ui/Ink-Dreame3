package com.example.ui.gl

import android.opengl.Matrix
import com.example.data.model.BagStyle
import com.example.data.model.BottomStyle
import com.example.data.model.EyeShape
import com.example.data.model.EyebrowShape
import com.example.data.model.HairLength
import com.example.data.model.HairTexture
import com.example.data.model.JawShape
import com.example.data.model.LipShape
import com.example.data.model.NecklaceStyle
import com.example.data.model.NoseShape
import com.example.data.model.PiercingStyle
import com.example.data.model.RingAccessory
import com.example.data.model.ShoeStyle
import com.example.data.model.SimMood
import com.example.data.model.SkinDetail
import com.example.data.model.TopStyle
import com.example.data.model.EarringStyle
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class SimAppearanceParams(
    val skinTone: String = "#F6DFD2",
    val hairStyle: String = "WAVY",
    val hairColor: String = "#4A1F23",
    val eyeColor: String = "#523E28",
    val outfitStyle: String = "TRENCH",
    val outfitColor: String = "#3B3E31",
    val glassesOn: Boolean = false,
    val bodyHeight: Float = 1.0f,
    val bodyBuild: Float = 0.98f,
    val shoulderWidth: Float = 1.0f,
    val faceRoundness: Float = 1.0f,
    val genderFrame: String = "FEMININE",
    val facialHair: String = "NONE",
    // Detailed Face Customization
    val eyeShape: String = EyeShape.ALMOND.name,
    val noseShape: String = NoseShape.STRAIGHT.name,
    val noseSize: Float = 1.0f,
    val lipShape: String = LipShape.HEART.name,
    val lipColor: String = "#7A2E2E",
    val eyebrowShape: String = EyebrowShape.ARCHED.name,
    val jawShape: String = JawShape.HEART.name,
    val cheekboneProminence: Float = 1.08f,
    val skinDetail: String = SkinDetail.NATURAL.name,
    // Hair & Body Proportions
    val hairLength: String = HairLength.LONG.name,
    val hairTexture: String = HairTexture.WAVY.name,
    val waistWidth: Float = 0.94f,
    val hipWidth: Float = 1.02f,
    val armLength: Float = 1.0f,
    val legLength: Float = 1.02f,
    val chestSize: Float = 1.02f,
    // Layered Outfit, Footwear & Accessories
    val topStyle: String = TopStyle.CARDIGAN_LAYER.name,
    val topColor: String = "#EAE5DD",
    val bottomStyle: String = BottomStyle.WIDE_JEANS.name,
    val bottomColor: String = "#2A3648",
    val shoeStyle: String = ShoeStyle.PLATFORM_SNEAKER.name,
    val bagStyle: String = BagStyle.NONE.name,
    val piercingStyle: String = PiercingStyle.NONE.name,
    val necklaceStyle: String = NecklaceStyle.NONE.name,
    val earringStyle: String = EarringStyle.NONE.name,
    val ringAccessory: String = RingAccessory.NONE.name,
    // Studio Polish & Extra Details
    val glassesStyle: String = com.example.data.model.GlassesStyle.NONE.name,
    val glassesColor: String = "#C99A4E",
    val shoeColor: String = "#1F2024",
    val bagColor: String = "#5C3B28",
    val hairHighlightColor: String = "",
    val eyebrowColor: String = "",
    val lipGloss: Boolean = true,
    val eyelinerOn: Boolean = false,
    val blushOn: Boolean = false,
    val glbModelId: String = ""
) {
    fun toJsonString(): String {
        val obj = JSONObject()
        obj.put("skinTone", skinTone)
        obj.put("hairStyle", hairStyle)
        obj.put("hairColor", hairColor)
        obj.put("eyeColor", eyeColor)
        obj.put("outfitStyle", outfitStyle)
        obj.put("outfitColor", outfitColor)
        obj.put("glassesOn", glassesOn)
        obj.put("bodyHeight", bodyHeight.toDouble())
        obj.put("bodyBuild", bodyBuild.toDouble())
        obj.put("shoulderWidth", shoulderWidth.toDouble())
        obj.put("faceRoundness", faceRoundness.toDouble())
        obj.put("genderFrame", genderFrame)
        obj.put("facialHair", facialHair)
        obj.put("eyeShape", eyeShape)
        obj.put("noseShape", noseShape)
        obj.put("noseSize", noseSize.toDouble())
        obj.put("lipShape", lipShape)
        obj.put("lipColor", lipColor)
        obj.put("eyebrowShape", eyebrowShape)
        obj.put("jawShape", jawShape)
        obj.put("cheekboneProminence", cheekboneProminence.toDouble())
        obj.put("skinDetail", skinDetail)
        obj.put("hairLength", hairLength)
        obj.put("hairTexture", hairTexture)
        obj.put("waistWidth", waistWidth.toDouble())
        obj.put("hipWidth", hipWidth.toDouble())
        obj.put("armLength", armLength.toDouble())
        obj.put("legLength", legLength.toDouble())
        obj.put("chestSize", chestSize.toDouble())
        obj.put("topStyle", topStyle)
        obj.put("topColor", topColor)
        obj.put("bottomStyle", bottomStyle)
        obj.put("bottomColor", bottomColor)
        obj.put("shoeStyle", shoeStyle)
        obj.put("bagStyle", bagStyle)
        obj.put("piercingStyle", piercingStyle)
        obj.put("necklaceStyle", necklaceStyle)
        obj.put("earringStyle", earringStyle)
        obj.put("ringAccessory", ringAccessory)
        obj.put("glassesStyle", glassesStyle)
        obj.put("glassesColor", glassesColor)
        obj.put("shoeColor", shoeColor)
        obj.put("bagColor", bagColor)
        obj.put("hairHighlightColor", hairHighlightColor)
        obj.put("eyebrowColor", eyebrowColor)
        obj.put("lipGloss", lipGloss)
        obj.put("eyelinerOn", eyelinerOn)
        obj.put("blushOn", blushOn)
        obj.put("glbModelId", glbModelId)
        return obj.toString()
    }
}

/**
 * Realistic Sims 4-quality anatomical 3D character renderer (~7.6 adult head-heights).
 * Uses true parent-child skeletal joint transforms (root -> pelvis -> spine -> neck/head + limbs + cloth/hair sway)
 * and sculpted parametric OpenGL meshes with skin subsurface wrap lighting and rim highlights.
 */
class Sim3DRenderer(
    private val shader: GlShaderProgram,
    private val meshes: MeshLibrary
) {
    private val headRenderer = SimHeadAndHairRenderer(shader, meshes)

    private val rootMat = FloatArray(16)
    private val pelvisMat = FloatArray(16)
    private val spineMat = FloatArray(16)
    private val neckMat = FloatArray(16)
    private val headMat = FloatArray(16)
    private val limbMat = FloatArray(16)
    private val midJointMat = FloatArray(16)
    private val endJointMat = FloatArray(16)
    private val partMat = FloatArray(16)

    private val darkShoeCol = floatArrayOf(0.13f, 0.13f, 0.15f, 1f)
    private val brownBootCol = floatArrayOf(0.28f, 0.18f, 0.14f, 1f)
    private val soleCol = floatArrayOf(0.92f, 0.90f, 0.87f, 1f)
    private val whiteCol = floatArrayOf(0.96f, 0.95f, 0.94f, 1f)
    private val silverCol = floatArrayOf(0.84f, 0.87f, 0.91f, 1f)
    private val goldCol = floatArrayOf(0.88f, 0.72f, 0.36f, 1f)
    private val chokerCol = floatArrayOf(0.10f, 0.10f, 0.12f, 1f)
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
        mood: SimMood = SimMood.HAPPY,
        isLaughing: Boolean = false,
        isBathing: Boolean = false,
        carryingShoppingBag: Boolean = false,
        shoppingBagHex: String = "#D49B54",
        apronColorHex: String? = null,
        expressionPreview: com.example.data.model.StudioExpressionPreview = com.example.data.model.StudioExpressionPreview.NEUTRAL
    ) {
        val skin = GlMath.parseHexToRgba(appearance.skinTone, 1f, 0xFFF6DFD2.toInt())
        val skinShadow = GlMath.shadeRgba(skin, 0.89f)
        val hair = GlMath.parseHexToRgba(appearance.hairColor, 1f, 0xFF4A1F23.toInt())
        val eye = GlMath.parseHexToRgba(appearance.eyeColor, 1f, 0xFF523E28.toInt())
        val pajamaTopCol = floatArrayOf(0.76f, 0.84f, 0.91f, 1f)
        val pajamaBotCol = floatArrayOf(0.37f, 0.46f, 0.56f, 1f)
        val towelCol = floatArrayOf(0.95f, 0.93f, 0.90f, 1f)
        val baseOuterCol = GlMath.parseHexToRgba(appearance.outfitColor, 1f, 0xFF3B3E31.toInt())
        val outerCol = when {
            isBathing -> towelCol
            isSleeping -> pajamaTopCol
            else -> baseOuterCol
        }
        val outerDark = GlMath.shadeRgba(outerCol, 0.78f)
        val outerLight = GlMath.shadeRgba(outerCol, 1.15f)
        val topCol = when {
            isBathing -> towelCol
            isSleeping -> pajamaTopCol
            else -> GlMath.parseHexToRgba(appearance.topColor, 1f, 0xFFEAE5DD.toInt())
        }
        val bottomCol = when {
            isBathing -> towelCol
            isSleeping -> pajamaBotCol
            else -> GlMath.parseHexToRgba(appearance.bottomColor, 1f, 0xFF2A3648.toInt())
        }
        val bottomDark = GlMath.shadeRgba(bottomCol, 0.82f)

        val resolvedTop = when {
            isBathing -> TopStyle.CROP_TOP
            isSleeping -> TopStyle.SWEATER
            else -> resolveTopStyle(appearance)
        }
        val bottomEnum = when {
            isBathing -> BottomStyle.MINI_SKIRT
            isSleeping -> BottomStyle.WIDE_JEANS
            else -> BottomStyle.entries.firstOrNull { it.name == appearance.bottomStyle } ?: BottomStyle.WIDE_JEANS
        }
        val shoeEnum = if (isSleeping || isBathing) ShoeStyle.LOAFER else {
            ShoeStyle.entries.firstOrNull { it.name == appearance.shoeStyle } ?: ShoeStyle.PLATFORM_SNEAKER
        }
        val effectiveAppearance = if (isSleeping || isBathing) {
            appearance.copy(glassesOn = false, bagStyle = BagStyle.NONE.name)
        } else appearance
        val ringEnum = RingAccessory.entries.firstOrNull { it.name == appearance.ringAccessory } ?: RingAccessory.NONE
        val bagEnum = BagStyle.entries.firstOrNull { it.name == effectiveAppearance.bagStyle } ?: BagStyle.NONE
        val neckEnum = if (isBathing || isSleeping) NecklaceStyle.NONE else {
            NecklaceStyle.entries.firstOrNull { it.name == appearance.necklaceStyle } ?: NecklaceStyle.NONE
        }

        val isFem = appearance.genderFrame == "FEMININE"
        val isMasc = appearance.genderFrame == "MASCULINE"
        val hScale = appearance.bodyHeight.coerceIn(0.68f, 1.16f)
        val build = appearance.bodyBuild.coerceIn(0.82f, 1.24f)
        val legLen = appearance.legLength.coerceIn(0.88f, 1.16f)
        val armLen = appearance.armLength.coerceIn(0.88f, 1.14f)
        val shW = (appearance.shoulderWidth * if (isMasc) 1.11f else if (isFem) 0.93f else 1.0f).coerceIn(0.84f, 1.28f)
        val waistMult = appearance.waistWidth.coerceIn(0.78f, 1.22f)
        val hipMult = appearance.hipWidth.coerceIn(0.84f, 1.24f)
        val chestMult = appearance.chestSize.coerceIn(0.84f, 1.22f)

        val chestW = (if (isMasc) 0.36f else 0.32f) * build * shW
        val chestD = (if (isMasc) 0.22f else 0.21f) * build * (0.85f + 0.15f * chestMult)
        val hipW = (if (isFem) 0.35f else 0.31f) * build * hipMult
        val waistW = (if (isFem) 0.255f else 0.295f) * build * waistMult

        // Soft contact shadow on ground
        if (!isSleeping) {
            Matrix.setIdentityM(rootMat, 0)
            Matrix.translateM(rootMat, 0, x, y + 0.015f, z)
            Matrix.scaleM(rootMat, 0, 0.46f * build, 0.014f, 0.42f * build)
            shader.drawMesh(meshes.cylinder, vpMatrix, rootMat, shadowCol, specular = 0f)
        }

        val facingDeg = (facingRad * 180f / PI.toFloat())
        val isActiveWalk = isMoving && !isSeated && !isSleeping
        val strideAmp = when {
            !isActiveWalk -> 0f
            isRunning -> 42f
            else -> 26f
        }
        val bobY = if (isActiveWalk) abs(sin(walkPhase)) * (if (isRunning) 0.048f else 0.022f) else 0f
        val breath = sin(timeSec * (if (isSleeping) 1.3f else 2.1f)) * (if (isSleeping) 0.008f else 0.006f)
        val laughBounce = if (isLaughing) abs(sin(timeSec * 8.2f)) * 0.014f else 0f
        val idleSwayX = if (!isActiveWalk && !isSeated && !isSleeping) sin(timeSec * 0.9f) * 0.009f else 0f
        val hipTwistY = if (isActiveWalk) sin(walkPhase) * (if (isRunning) 7.5f else 4.8f) else 0f
        val spineCounterTwistY = if (isActiveWalk) -hipTwistY * 1.35f else sin(timeSec * 0.65f) * 1.4f
        val motionSway = if (isActiveWalk) -sin(walkPhase) * (if (isRunning) 5.5f else 2.5f) else 0f

        // --- ROOT TRANSFORM ---
        Matrix.setIdentityM(rootMat, 0)
        if (isSleeping) {
            // Lie flat on top of bed duvet (~0.55m) with head aligned squarely onto the pillows (-Z)
            Matrix.translateM(rootMat, 0, x, y + 0.62f, z)
            Matrix.rotateM(rootMat, 0, facingDeg, 0f, 1f, 0f)
            Matrix.translateM(rootMat, 0, 0f, 0f, 0.96f)
            Matrix.rotateM(rootMat, 0, -90f, 1f, 0f, 0f)
        } else {
            val seatDrop = if (isSeated) -0.40f * legLen else 0f
            Matrix.translateM(rootMat, 0, x, y + bobY + laughBounce + seatDrop, z)
            Matrix.rotateM(rootMat, 0, facingDeg, 0f, 1f, 0f)
        }
        Matrix.scaleM(rootMat, 0, 1f, hScale, 1f)

        // --- PELVIS (Exact IK hip height = thigh + shin + shoe/ground so shoes sit cleanly at y=0) ---
        val thighLen = 0.42f * legLen
        val shinLen = 0.40f * legLen
        val hipY = thighLen + shinLen + 0.07f
        val hipSpacing = (if (isFem) 0.088f else 0.084f) * build * (0.6f + 0.4f * hipMult)
        Matrix.translateM(pelvisMat, 0, rootMat, 0, idleSwayX, hipY, 0f)
        Matrix.rotateM(pelvisMat, 0, hipTwistY, 0f, 1f, 0f)

        // High-waisted jeans / trousers / skirt or bare hip volume
        val showSkirt = bottomEnum == BottomStyle.MINI_SKIRT || bottomEnum == BottomStyle.MIDI_SKIRT || resolvedTop == TopStyle.DRESS_TOP
        val pelvisCol = if (showSkirt) bottomDark else bottomCol
        copyMat(partMat, pelvisMat)
        Matrix.translateM(partMat, 0, 0f, 0.045f, 0f)
        Matrix.scaleM(partMat, 0, hipW, 0.22f, 0.22f * build)
        shader.drawMesh(meshes.sculptedPelvis, vpMatrix, partMat, pelvisCol, specular = 0.10f)

        // High-waisted jean waistband / belt seam
        if (!showSkirt) {
            copyMat(partMat, pelvisMat)
            Matrix.translateM(partMat, 0, 0f, 0.132f, 0f)
            Matrix.scaleM(partMat, 0, waistW * 1.03f, 0.055f, 0.195f * build)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, bottomDark, specular = 0.14f)
            // Tiny metallic jean button at front waist
            copyMat(partMat, pelvisMat)
            Matrix.translateM(partMat, 0, 0f, 0.138f, 0.095f * build)
            Matrix.scaleM(partMat, 0, 0.014f, 0.014f, 0.008f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, silverCol, specular = 0.90f)
        }

        // --- LEGS & FOOTWEAR ---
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
            isSleeping -> 5f
            isActiveWalk -> (sin(walkPhase + 1.15f) * (if (isRunning) 34f else 20f) + (if (isRunning) 26f else 15f)).coerceIn(2f, 70f)
            else -> 2f
        }
        val kneeBendR = when {
            isSeated -> 86f
            isSleeping -> 5f
            isActiveWalk -> (-sin(walkPhase + 1.15f) * (if (isRunning) 34f else 20f) + (if (isRunning) 26f else 15f)).coerceIn(2f, 70f)
            else -> 2f
        }
        val anklePitchL = if (!isSeated && isActiveWalk) (-legSwingL * 0.28f).coerceIn(-16f, 16f) else 0f
        val anklePitchR = if (!isSeated && isActiveWalk) (-legSwingR * 0.28f).coerceIn(-16f, 16f) else 0f

        val footShoeCol = if (isSleeping || isBathing) skin else null
        val customShoeCol = GlMath.parseHexToRgba(appearance.shoeColor, 1f, 0xFF1F2024.toInt())
        drawLeg(vpMatrix, -hipSpacing, legSwingL, kneeBendL, anklePitchL, thighLen, shinLen, build, bottomCol, bottomEnum, shoeEnum, skin, footShoeCol, customShoeCol)
        drawLeg(vpMatrix, hipSpacing, legSwingR, kneeBendR, anklePitchR, thighLen, shinLen, build, bottomCol, bottomEnum, shoeEnum, skin, footShoeCol, customShoeCol)

        // Optional Pleated Skirt / Dress skirt draping from pelvis
        if (showSkirt) {
            val skirtH = when {
                resolvedTop == TopStyle.DRESS_TOP || bottomEnum == BottomStyle.MIDI_SKIRT -> 0.44f
                else -> 0.27f
            }
            val skirtSway = if (isActiveWalk) sin(walkPhase) * 3.5f else sin(timeSec * 1.6f) * 1.0f
            copyMat(partMat, pelvisMat)
            Matrix.translateM(partMat, 0, 0f, 0.12f - skirtH * 0.50f, 0f)
            Matrix.rotateM(partMat, 0, skirtSway, 1f, 0f, 0f)
            Matrix.scaleM(partMat, 0, hipW * 1.16f, skirtH, 0.24f * build)
            shader.drawMesh(meshes.pleatedSkirt, vpMatrix, partMat, if (resolvedTop == TopStyle.DRESS_TOP) outerCol else bottomCol, specular = 0.14f)
        }

        // --- SPINE & SCULPTED ANATOMICAL TORSO ---
        val torsoTilt = when {
            isSleeping -> 0f
            isLaughing -> -7.5f + sin(timeSec * 9f) * 2.5f
            isActiveWalk && isRunning -> 8.0f
            isActiveWalk -> 2.8f
            isSeated -> 3.0f
            mood == SimMood.STRESSED -> 5.0f
            else -> 0f
        }
        Matrix.translateM(spineMat, 0, pelvisMat, 0, 0f, 0.08f, 0f)
        Matrix.rotateM(spineMat, 0, spineCounterTwistY, 0f, 1f, 0f)
        Matrix.rotateM(spineMat, 0, torsoTilt, 1f, 0f, 0f)

        val torsoMesh = if (isMasc) meshes.sculptedTorsoMasc else meshes.sculptedTorsoFem
        val isMidriff = resolvedTop == TopStyle.CARDIGAN_LAYER || resolvedTop == TopStyle.CROP_TOP

        // Skin collarbones, shoulders & midriff base (natural anatomy beneath layered garments)
        if (isMidriff) {
            // Single continuous anatomical skin torso with soft natural lighting
            copyMat(partMat, spineMat)
            Matrix.translateM(partMat, 0, 0f, 0.235f + breath * 0.5f, 0f)
            Matrix.scaleM(partMat, 0, chestW, 0.49f, chestD)
            shader.drawMesh(torsoMesh, vpMatrix, partMat, skin, specular = 0.06f, skinSubsurface = 0.36f, rimStrength = 0.10f)

            // Fitted crop top wrapping smoothly over bust & ribs (matte cotton feel)
            copyMat(partMat, spineMat)
            Matrix.translateM(partMat, 0, 0f, 0.305f + breath * 0.6f, 0.002f)
            Matrix.scaleM(partMat, 0, chestW * 1.022f, 0.245f, chestD * 1.045f)
            shader.drawMesh(torsoMesh, vpMatrix, partMat, topCol, specular = 0.05f)
        } else {
            val baseGarmentCol = if (resolvedTop == TopStyle.BLAZER || resolvedTop == TopStyle.VEST) topCol else outerCol
            // Full anatomical torso in primary shirt/sweater/dress color
            copyMat(partMat, spineMat)
            Matrix.translateM(partMat, 0, 0f, 0.235f + breath * 0.5f, 0f)
            Matrix.scaleM(partMat, 0, chestW, 0.49f, chestD)
            shader.drawMesh(torsoMesh, vpMatrix, partMat, baseGarmentCol, specular = 0.14f)

            // Subtle upper chest/collarbone skin V-neck if not sweater
            if (resolvedTop != TopStyle.SWEATER) {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.435f + breath * 0.6f, 0.015f)
                Matrix.scaleM(partMat, 0, chestW * 0.42f, 0.095f, chestD * 0.46f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, skin, specular = 0.14f, skinSubsurface = 0.32f)
            }
        }

        // Outer Layer (Open Cardigan, Trench Coat, Blazer, Vest, Sweater collar, Sport trim)
        drawOuterLayerDetails(vpMatrix, resolvedTop, chestW, chestD, waistW, hipW, build, outerCol, outerDark, outerLight, breath)

        // Optional Shopkeeper / Bakkal Amca Bib Apron
        if (!apronColorHex.isNullOrBlank()) {
            val apronCol = GlMath.parseHexToRgba(apronColorHex, 1f, 0xFF2E8B57.toInt())
            val apronDark = GlMath.shadeRgba(apronCol, 0.78f)
            val apronLight = GlMath.shadeRgba(apronCol, 1.14f)
            // Chest bib
            copyMat(partMat, spineMat)
            Matrix.translateM(partMat, 0, 0f, 0.28f + breath * 0.6f, chestD * 0.50f + 0.014f)
            Matrix.scaleM(partMat, 0, chestW * 0.66f, 0.28f, 0.022f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, apronCol, specular = 0.08f)
            // Waist apron skirt
            copyMat(partMat, pelvisMat)
            Matrix.translateM(partMat, 0, 0f, -0.05f, 0.105f * build)
            Matrix.scaleM(partMat, 0, hipW * 0.88f, 0.36f, 0.028f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, apronCol, specular = 0.08f)
            // Waist tie band
            copyMat(partMat, pelvisMat)
            Matrix.translateM(partMat, 0, 0f, 0.125f, 0.01f)
            Matrix.scaleM(partMat, 0, waistW * 1.07f, 0.036f, 0.21f * build)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, apronDark, specular = 0.10f)
            // Front pocket for pen & receipt notebook
            copyMat(partMat, pelvisMat)
            Matrix.translateM(partMat, 0, 0f, -0.02f, 0.124f * build)
            Matrix.scaleM(partMat, 0, hipW * 0.42f, 0.12f, 0.018f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, apronLight, specular = 0.09f)
            // Neck straps
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, side * chestW * 0.24f, 0.44f + breath * 0.6f, chestD * 0.34f)
                Matrix.scaleM(partMat, 0, 0.024f, 0.09f, 0.022f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, apronDark, specular = 0.08f)
            }
        }

        // Jewelry: Necklaces (Choker + Cross pendant, Gold Chain, Pearl)
        drawNecklace(vpMatrix, neckEnum, chestD, breath, build)

        // Bag Accessory (Crossbody strap + pouch or Tote bag)
        val customBagCol = GlMath.parseHexToRgba(appearance.bagColor, 1f, 0xFF5C3B28.toInt())
        drawBagAccessory(vpMatrix, bagEnum, chestW, chestD, hipW, customBagCol, breath, motionSway)

        // --- ARMS & SCULPTED HANDS WITH FINGERS + RINGS ---
        val shoulderX = chestW * 0.425f
        val shoulderY = 0.425f + breath
        val armSwingL = when {
            isSleeping -> 4f
            isSeated -> -22f
            isLaughing -> -28f + sin(timeSec * 7.5f) * 14f
            isTalking -> -22f + sin(timeSec * 5.2f) * 13f
            isActiveWalk -> -sin(walkPhase) * strideAmp * 0.72f
            else -> sin(timeSec * 1.1f) * 2.0f + 2f
        }
        val armSwingR = when {
            isSleeping -> 4f
            isSeated -> -22f
            isLaughing -> -26f + cos(timeSec * 7.1f) * 14f
            isTalking -> -18f + cos(timeSec * 4.8f) * 12f
            isActiveWalk -> sin(walkPhase) * strideAmp * 0.72f
            else -> -sin(timeSec * 1.1f) * 2.0f + 2f
        }
        val elbowBendL = when {
            isSleeping -> -14f
            isSeated -> -58f
            isLaughing -> -54f - abs(sin(timeSec * 6.5f)) * 12f
            isTalking -> -44f - abs(sin(timeSec * 3.8f)) * 12f
            isActiveWalk && isRunning -> -58f
            isActiveWalk -> -16f - (cos(walkPhase) * 8f).coerceAtLeast(0f)
            else -> -12f
        }
        val elbowBendR = when {
            isSleeping -> -14f
            isSeated -> -58f
            isLaughing -> -52f - abs(cos(timeSec * 6.2f)) * 12f
            isTalking -> -40f - abs(cos(timeSec * 3.5f)) * 12f
            isActiveWalk && isRunning -> -58f
            isActiveWalk -> -16f - (-cos(walkPhase) * 8f).coerceAtLeast(0f)
            else -> -12f
        }
        val outArmDeg = if (isSleeping) 10f else if (isSeated) 11f else 8f
        val longSleeves = resolvedTop in listOf(
            TopStyle.CARDIGAN_LAYER, TopStyle.SWEATER, TopStyle.BLAZER, TopStyle.TRENCH, TopStyle.BOHEMIAN
        )
        val sleeveColor = when (resolvedTop) {
            TopStyle.CROP_TOP, TopStyle.DRESS_TOP -> skin
            TopStyle.TSHIRT, TopStyle.SPORT_TOP -> topCol
            TopStyle.VEST -> topCol
            else -> outerCol
        }
        val cuffColor = if (longSleeves) outerCol else skin

        drawArm(vpMatrix, -shoulderX, shoulderY, armSwingL, elbowBendL, -outArmDeg, armLen, build, sleeveColor, cuffColor, skin, ringEnum)
        drawArm(
            vpMatrix, shoulderX, shoulderY,
            if (carryingShoppingBag && !isSeated && !isSleeping) armSwingR * 0.45f - 8f else armSwingR,
            if (carryingShoppingBag && !isSeated && !isSleeping) -28f else elbowBendR,
            outArmDeg, armLen, build, sleeveColor, cuffColor, skin, ringEnum,
            carryingShoppingBag = carryingShoppingBag && !isSleeping && !isBathing,
            shoppingBagHex = shoppingBagHex
        )

        // --- NECK & EXPRESSIVE SCULPTED HEAD ---
        val neckW = (if (isMasc) 0.108f else 0.088f) * build
        Matrix.translateM(neckMat, 0, spineMat, 0, 0f, 0.475f + breath, 0f)
        copyMat(partMat, neckMat)
        Matrix.translateM(partMat, 0, 0f, 0.056f, 0f)
        Matrix.scaleM(partMat, 0, neckW, 0.128f, neckW * 0.96f)
        shader.drawMesh(meshes.sculptedNeck, vpMatrix, partMat, skinShadow, specular = 0.12f, skinSubsurface = 0.34f)

        val headNodX = when {
            isLaughing -> -10f + sin(timeSec * 8.5f) * 5.5f
            isTalking -> sin(timeSec * 4.5f) * 3.2f
            mood == SimMood.STRESSED || mood == SimMood.UNCOMFORTABLE -> 5f
            isSeated -> 2f
            else -> sin(timeSec * 1.1f) * 1.1f
        }
        val headTurnY = when {
            isLaughing -> sin(timeSec * 3.5f) * 5.5f
            isTalking -> sin(timeSec * 2.8f) * 4.2f
            isActiveWalk -> 0f
            else -> sin(timeSec * 0.7f) * 2.6f
        }
        val headCounterPitch = -torsoTilt * 0.55f + headNodX
        // Seat head solidly onto neck so adult proportions feel grounded and natural
        Matrix.translateM(headMat, 0, neckMat, 0, 0f, 0.158f, 0.006f)
        Matrix.rotateM(headMat, 0, headTurnY, 0f, 1f, 0f)
        Matrix.rotateM(headMat, 0, headCounterPitch, 1f, 0f, 0f)

        headRenderer.drawHeadAndHair(
            vpMatrix = vpMatrix,
            headMat = headMat,
            appearance = effectiveAppearance,
            skin = skin,
            skinShadow = skinShadow,
            hair = hair,
            eye = eye,
            isMasc = isMasc,
            isSleeping = isSleeping,
            isTalking = isTalking,
            isLaughing = isLaughing,
            isMoving = isMoving,
            isRunning = isRunning,
            walkPhase = walkPhase,
            timeSec = timeSec,
            mood = mood,
            motionSway = motionSway,
            expressionPreview = expressionPreview
        )

        // Subtle floating translucent steam puffs around Sim when showering / bathing
        if (isBathing) {
            android.opengl.GLES20.glEnable(android.opengl.GLES20.GL_BLEND)
            android.opengl.GLES20.glBlendFunc(android.opengl.GLES20.GL_SRC_ALPHA, android.opengl.GLES20.GL_ONE_MINUS_SRC_ALPHA)
            val steamCol = floatArrayOf(0.95f, 0.97f, 0.99f, 0.44f)
            for (i in 0..5) {
                val ph = (timeSec * 0.9f + i * 0.72f) % 1.4f
                val ang = i * 1.05f + timeSec * 0.6f
                val r = 0.28f + (i % 2) * 0.14f
                val sx = x + cos(ang) * r
                val sz = z + sin(ang) * r
                val sy = y + 0.55f + ph * 0.85f
                val puff = (0.16f + ph * 0.14f) * (1f - (ph / 1.8f))
                Matrix.setIdentityM(partMat, 0)
                Matrix.translateM(partMat, 0, sx, sy, sz)
                Matrix.scaleM(partMat, 0, puff, puff * 0.85f, puff)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, steamCol, specular = 0.1f, emission = 0.28f)
            }
            android.opengl.GLES20.glDisable(android.opengl.GLES20.GL_BLEND)
        }

        // --- FLOATING 3D SIMS PLUMBOB ---
        if (!plumbobColorHex.isNullOrBlank()) {
            val plumbobCol = GlMath.parseHexToRgba(plumbobColorHex, 0.92f, 0xFF56C24A.toInt())
            val floatY = if (isSleeping) 1.32f else (1.88f + 0.10f * legLen) * hScale + sin(timeSec * 3.0f) * 0.045f
            Matrix.setIdentityM(partMat, 0)
            Matrix.translateM(partMat, 0, x, y + floatY, z)
            Matrix.rotateM(partMat, 0, timeSec * 72f, 0f, 1f, 0f)
            Matrix.scaleM(partMat, 0, 0.20f, 0.29f, 0.20f)
            shader.drawMesh(meshes.octahedron, vpMatrix, partMat, plumbobCol, specular = 0.9f, emission = 0.35f)
        }
    }

    private fun resolveTopStyle(appearance: SimAppearanceParams): TopStyle {
        val explicit = TopStyle.entries.firstOrNull { it.name == appearance.topStyle }
        if (explicit != null) return explicit
        return TopStyle.entries.firstOrNull { it.legacyOutfit == appearance.outfitStyle } ?: TopStyle.CARDIGAN_LAYER
    }

    private fun drawOuterLayerDetails(
        vpMatrix: FloatArray,
        topStyle: TopStyle,
        chestW: Float,
        chestD: Float,
        waistW: Float,
        hipW: Float,
        build: Float,
        outerCol: FloatArray,
        outerDark: FloatArray,
        outerLight: FloatArray,
        breath: Float
    ) {
        when (topStyle) {
            TopStyle.CARDIGAN_LAYER -> {
                // Fitted open knit cardigan draped cleanly around shoulders & ribs
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.228f + breath * 0.5f, -0.012f)
                Matrix.scaleM(partMat, 0, chestW * 1.09f, 0.44f, chestD * 1.09f)
                shader.drawMesh(meshes.openCardigan, vpMatrix, partMat, outerCol, specular = 0.05f)
            }
            TopStyle.TRENCH -> {
                copyMat(partMat, pelvisMat)
                Matrix.translateM(partMat, 0, 0f, -0.08f, 0f)
                Matrix.scaleM(partMat, 0, hipW * 1.12f, 0.36f, 0.25f * build)
                shader.drawMesh(meshes.openCardigan, vpMatrix, partMat, outerDark, specular = 0.14f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, spineMat)
                    Matrix.translateM(partMat, 0, side * 0.048f, 0.40f + breath, 0.088f * build)
                    Matrix.rotateM(partMat, 0, side * -16f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.048f, 0.14f, 0.026f)
                    shader.drawMesh(meshes.cube, vpMatrix, partMat, outerLight, specular = 0.15f)
                }
            }
            TopStyle.BLAZER -> {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.225f + breath * 0.5f, -0.010f)
                Matrix.scaleM(partMat, 0, chestW * 1.14f, 0.44f, chestD * 1.16f)
                shader.drawMesh(meshes.openCardigan, vpMatrix, partMat, outerCol, specular = 0.16f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, spineMat)
                    Matrix.translateM(partMat, 0, side * 0.056f, 0.33f + breath, 0.092f * build)
                    Matrix.rotateM(partMat, 0, side * -11f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.036f, 0.21f, 0.024f)
                    shader.drawMesh(meshes.cube, vpMatrix, partMat, outerDark, specular = 0.16f)
                }
            }
            TopStyle.SWEATER -> {
                // Ribbed turtleneck / crewneck collar
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.46f + breath, 0f)
                Matrix.scaleM(partMat, 0, 0.125f * build, 0.068f, 0.122f * build)
                shader.drawMesh(meshes.cylinder, vpMatrix, partMat, outerLight, specular = 0.08f)
            }
            TopStyle.VEST -> {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.23f + breath, -0.005f)
                Matrix.scaleM(partMat, 0, chestW * 1.03f, 0.38f, chestD * 1.04f)
                shader.drawMesh(meshes.openCardigan, vpMatrix, partMat, outerDark, specular = 0.20f)
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.34f + breath, 0.098f * build)
                Matrix.scaleM(partMat, 0, 0.026f, 0.15f, 0.014f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, goldCol, specular = 0.38f)
            }
            TopStyle.BOHEMIAN -> {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0.055f, 0.24f + breath, 0.096f * build)
                Matrix.rotateM(partMat, 0, -14f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, 0.044f, 0.28f, 0.020f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, goldCol, specular = 0.18f)
            }
            else -> Unit
        }
    }

    private fun drawNecklace(
        vpMatrix: FloatArray,
        necklace: NecklaceStyle,
        chestD: Float,
        breath: Float,
        build: Float
    ) {
        when (necklace) {
            NecklaceStyle.NONE -> Unit
            NecklaceStyle.CHOKER_CROSS -> {
                // Black velvet choker lying FLAT around mid-neck (meshes.ring is already in XZ plane!)
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.525f + breath, 0.002f)
                Matrix.scaleM(partMat, 0, 0.106f * build, 0.044f, 0.100f * build)
                shader.drawMesh(meshes.ring, vpMatrix, partMat, chokerCol, specular = 0.12f)

                // Delicate silver cross pendant resting on sternum
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.456f + breath, 0.058f * (chestD / 0.21f))
                Matrix.scaleM(partMat, 0, 0.009f, 0.042f, 0.007f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, silverCol, specular = 0.90f)

                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.466f + breath, 0.059f * (chestD / 0.21f))
                Matrix.scaleM(partMat, 0, 0.028f, 0.008f, 0.007f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, silverCol, specular = 0.90f)
            }
            NecklaceStyle.GOLD_CHAIN -> {
                // Gold chain draped gently across collarbone (no vertical torus flip!)
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.468f + breath, 0.018f)
                Matrix.rotateM(partMat, 0, 14f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.132f * build, 0.024f, 0.126f * build)
                shader.drawMesh(meshes.ring, vpMatrix, partMat, goldCol, specular = 0.88f)
            }
            NecklaceStyle.PEARL -> {
                for (i in -3..3) {
                    val ang = i * 0.28f
                    copyMat(partMat, spineMat)
                    Matrix.translateM(
                        partMat, 0,
                        sin(ang) * 0.056f * build,
                        0.482f + breath - cos(ang) * 0.024f,
                        cos(ang) * 0.052f * build
                    )
                    Matrix.scaleM(partMat, 0, 0.011f, 0.011f, 0.011f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, whiteCol, specular = 0.85f)
                }
            }
        }
    }

    private fun drawBagAccessory(
        vpMatrix: FloatArray,
        bag: BagStyle,
        chestW: Float,
        chestD: Float,
        hipW: Float,
        strapCol: FloatArray,
        breath: Float,
        motionSway: Float
    ) {
        when (bag) {
            BagStyle.NONE -> Unit
            BagStyle.CROSSBODY -> {
                // Diagonal strap across torso
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, 0f, 0.25f + breath, 0f)
                Matrix.rotateM(partMat, 0, 38f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, 0.024f, 0.56f, chestD * 1.10f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, darkShoeCol, specular = 0.22f)
                // Crossbody bag resting at right hip
                copyMat(partMat, pelvisMat)
                Matrix.translateM(partMat, 0, hipW * 0.56f, -0.02f, 0.03f)
                Matrix.rotateM(partMat, 0, motionSway * 1.2f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.09f, 0.16f, 0.17f)
                shader.drawMesh(meshes.crossbodyBag, vpMatrix, partMat, strapCol, specular = 0.26f)
            }
            BagStyle.TOTE -> {
                copyMat(partMat, spineMat)
                Matrix.translateM(partMat, 0, -chestW * 0.52f, 0.06f + breath, 0.02f)
                Matrix.rotateM(partMat, 0, motionSway, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.08f, 0.22f, 0.22f)
                shader.drawMesh(meshes.crossbodyBag, vpMatrix, partMat, strapCol, specular = 0.16f)
            }
        }
    }

    private fun drawLeg(
        vpMatrix: FloatArray,
        offsetX: Float,
        swingXDeg: Float,
        kneeBendDeg: Float,
        anklePitchDeg: Float,
        thighLen: Float,
        shinLen: Float,
        build: Float,
        bottomCol: FloatArray,
        bottomStyle: BottomStyle,
        shoeStyle: ShoeStyle,
        skin: FloatArray,
        barefootOverrideCol: FloatArray? = null,
        customShoeCol: FloatArray = darkShoeCol
    ) {
        val isWidePant = bottomStyle == BottomStyle.WIDE_JEANS
        val isSkirt = bottomStyle == BottomStyle.MINI_SKIRT || bottomStyle == BottomStyle.MIDI_SKIRT
        val legThighCol = if (isSkirt) skin else bottomCol
        val legShinCol = if (isSkirt) skin else bottomCol
        val thighMesh = if (isWidePant) meshes.wideLegPant else meshes.anatomicalLimb
        val shinMesh = if (isWidePant) meshes.wideLegPant else meshes.anatomicalLimb
        val thighWidth = (if (isWidePant) 0.175f else 0.138f) * build
        val shinWidth = (if (isWidePant) 0.188f else 0.108f) * build

        Matrix.translateM(limbMat, 0, pelvisMat, 0, offsetX, 0f, 0f)
        Matrix.rotateM(limbMat, 0, swingXDeg, 1f, 0f, 0f)

        // Hip socket ball
        copyMat(partMat, limbMat)
        Matrix.scaleM(partMat, 0, thighWidth * 0.88f, 0.115f, thighWidth * 0.88f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, legThighCol, specular = if (isSkirt) 0.14f else 0.10f, skinSubsurface = if (isSkirt) 0.30f else 0f)

        // Thigh
        copyMat(partMat, limbMat)
        Matrix.translateM(partMat, 0, 0f, -thighLen * 0.5f, 0f)
        Matrix.scaleM(partMat, 0, thighWidth, thighLen + 0.02f, thighWidth)
        shader.drawMesh(thighMesh, vpMatrix, partMat, legThighCol, specular = if (isSkirt) 0.14f else 0.10f, skinSubsurface = if (isSkirt) 0.30f else 0f)

        // Knee
        Matrix.translateM(midJointMat, 0, limbMat, 0, 0f, -thighLen, 0f)
        copyMat(partMat, midJointMat)
        Matrix.scaleM(partMat, 0, thighWidth * 0.78f, 0.095f, thighWidth * 0.78f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, legShinCol, specular = if (isSkirt) 0.14f else 0.10f)

        // Shin / Calf (plus wide-leg pant flare reaching shoe tops)
        Matrix.rotateM(midJointMat, 0, kneeBendDeg, 1f, 0f, 0f)
        copyMat(partMat, midJointMat)
        val shinVisH = if (isWidePant) shinLen + 0.035f else shinLen + 0.01f
        Matrix.translateM(partMat, 0, 0f, -shinLen * 0.5f, 0f)
        Matrix.scaleM(partMat, 0, shinWidth, shinVisH, shinWidth)
        shader.drawMesh(shinMesh, vpMatrix, partMat, legShinCol, specular = if (isSkirt) 0.14f else 0.10f, skinSubsurface = if (isSkirt) 0.30f else 0f)

        // Ankle pivot (at -shinLen -> world height 0.07 above ground)
        Matrix.translateM(endJointMat, 0, midJointMat, 0, 0f, -shinLen, 0f)
        Matrix.rotateM(endJointMat, 0, anklePitchDeg, 1f, 0f, 0f)

        // Footwear (barefoot when sleeping or bathing)
        val shoeUpper = barefootOverrideCol ?: customShoeCol
        val shoeH = if (barefootOverrideCol != null) 0.056f else if (shoeStyle == ShoeStyle.BOOTS) 0.12f else 0.068f
        if (barefootOverrideCol == null && shoeStyle == ShoeStyle.BOOTS) {
            copyMat(partMat, endJointMat)
            Matrix.translateM(partMat, 0, 0f, 0.045f, 0f)
            Matrix.scaleM(partMat, 0, 0.108f * build, 0.13f, 0.108f * build)
            shader.drawMesh(meshes.cylinder, vpMatrix, partMat, shoeUpper, specular = 0.24f)
        }
        copyMat(partMat, endJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.028f, 0.042f)
        Matrix.scaleM(partMat, 0, 0.108f * build, shoeH, 0.215f)
        shader.drawMesh(meshes.sculptedShoe, vpMatrix, partMat, shoeUpper, specular = if (barefootOverrideCol != null) 0.14f else 0.28f, skinSubsurface = if (barefootOverrideCol != null) 0.32f else 0f)

        // White platform/sneaker sole & cream rubber toe cap
        if (barefootOverrideCol == null && (shoeStyle == ShoeStyle.PLATFORM_SNEAKER || shoeStyle == ShoeStyle.SNEAKER)) {
            val soleH = if (shoeStyle == ShoeStyle.PLATFORM_SNEAKER) 0.030f else 0.020f
            copyMat(partMat, endJointMat)
            Matrix.translateM(partMat, 0, 0f, -0.056f, 0.044f)
            Matrix.scaleM(partMat, 0, 0.106f * build, soleH, 0.212f)
            shader.drawMesh(meshes.sculptedShoe, vpMatrix, partMat, soleCol, specular = 0.14f)

            copyMat(partMat, endJointMat)
            Matrix.translateM(partMat, 0, 0f, -0.034f, 0.125f)
            Matrix.scaleM(partMat, 0, 0.072f * build, 0.034f, 0.042f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, soleCol, specular = 0.18f)
        }
    }

    private fun drawArm(
        vpMatrix: FloatArray,
        offsetX: Float,
        shoulderY: Float,
        swingXDeg: Float,
        elbowDeg: Float,
        outZDeg: Float,
        armLen: Float,
        build: Float,
        sleeveCol: FloatArray,
        cuffCol: FloatArray,
        skinCol: FloatArray,
        ringAccessory: RingAccessory,
        carryingShoppingBag: Boolean = false,
        shoppingBagHex: String = "#D49B54"
    ) {
        val upperLen = 0.27f * armLen
        val foreLen = 0.24f * armLen
        val isKnittedSleeve = cuffCol !== skinCol

        Matrix.translateM(limbMat, 0, spineMat, 0, offsetX, shoulderY, 0f)
        Matrix.rotateM(limbMat, 0, outZDeg, 0f, 0f, 1f)
        Matrix.rotateM(limbMat, 0, swingXDeg, 1f, 0f, 0f)

        // Rounded shoulder joint blended tightly into torso
        copyMat(partMat, limbMat)
        Matrix.scaleM(partMat, 0, 0.082f * build, 0.084f, 0.080f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, sleeveCol, specular = 0.06f, skinSubsurface = if (sleeveCol === skinCol) 0.32f else 0f)

        // Upper arm
        copyMat(partMat, limbMat)
        Matrix.translateM(partMat, 0, 0f, -upperLen * 0.5f, 0f)
        val armRad = (if (isKnittedSleeve) 0.084f else 0.072f) * build
        Matrix.scaleM(partMat, 0, armRad, upperLen + 0.015f, armRad)
        shader.drawMesh(meshes.anatomicalLimb, vpMatrix, partMat, sleeveCol, specular = 0.06f, skinSubsurface = if (sleeveCol === skinCol) 0.32f else 0f)

        // Elbow joint
        Matrix.translateM(midJointMat, 0, limbMat, 0, 0f, -upperLen, 0f)
        copyMat(partMat, midJointMat)
        Matrix.scaleM(partMat, 0, armRad * 0.84f, 0.070f, armRad * 0.84f)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, cuffCol, specular = 0.06f)

        // Forearm (tapered naturally toward wrist)
        Matrix.rotateM(midJointMat, 0, elbowDeg, 1f, 0f, 0f)
        copyMat(partMat, midJointMat)
        Matrix.translateM(partMat, 0, 0f, -foreLen * 0.5f, 0f)
        val foreRad = (if (isKnittedSleeve) 0.078f else 0.064f) * build
        Matrix.scaleM(partMat, 0, foreRad, foreLen + 0.015f, foreRad)
        shader.drawMesh(meshes.anatomicalLimb, vpMatrix, partMat, cuffCol, specular = 0.06f, skinSubsurface = if (cuffCol === skinCol) 0.32f else 0f)

        if (isKnittedSleeve) {
            // Ribbed knit sleeve cuff near wrist
            copyMat(partMat, midJointMat)
            Matrix.translateM(partMat, 0, 0f, -foreLen + 0.018f, 0f)
            Matrix.scaleM(partMat, 0, 0.078f * build, 0.044f, 0.078f * build)
            shader.drawMesh(meshes.cylinder, vpMatrix, partMat, GlMath.shadeRgba(cuffCol, 0.86f), specular = 0.10f)
        }

        // Wrist + Sculpted Hand with Fingers & Thumb
        Matrix.translateM(endJointMat, 0, midJointMat, 0, 0f, -foreLen, 0.004f)
        copyMat(partMat, endJointMat)
        Matrix.scaleM(partMat, 0, 0.050f * build, 0.042f, 0.045f * build)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinCol, specular = 0.14f, skinSubsurface = 0.32f)

        copyMat(partMat, endJointMat)
        Matrix.translateM(partMat, 0, 0f, -0.048f, 0.004f)
        // Mirror thumb side nicely per left/right arm
        if (offsetX > 0f) Matrix.scaleM(partMat, 0, -0.092f * build, 0.118f, 0.088f * build)
        else Matrix.scaleM(partMat, 0, 0.092f * build, 0.118f, 0.088f * build)
        shader.drawMesh(meshes.sculptedHand, vpMatrix, partMat, skinCol, specular = 0.15f, skinSubsurface = 0.32f)

        // Held 3D shopping bag / kraft paper grocery bag (kese kâğıdı)
        if (carryingShoppingBag) {
            val bagCol = GlMath.parseHexToRgba(shoppingBagHex, 1f, 0xFFD49B54.toInt())
            val bagDark = GlMath.shadeRgba(bagCol, 0.78f)
            // Twin paper handles attached to fingers
            for (hx in floatArrayOf(-0.045f, 0.045f)) {
                copyMat(partMat, endJointMat)
                Matrix.translateM(partMat, 0, hx, -0.095f, 0.004f)
                Matrix.scaleM(partMat, 0, 0.016f, 0.095f, 0.018f)
                shader.drawMesh(meshes.cube, vpMatrix, partMat, bagDark, specular = 0.10f)
            }
            // Bag main body
            copyMat(partMat, endJointMat)
            Matrix.translateM(partMat, 0, 0f, -0.23f, 0.008f)
            Matrix.scaleM(partMat, 0, 0.15f, 0.24f, 0.10f)
            shader.drawMesh(meshes.cube, vpMatrix, partMat, bagCol, specular = 0.12f)
            // Crisp baguette / fresh greens peeking from top
            copyMat(partMat, endJointMat)
            Matrix.translateM(partMat, 0, -0.032f, -0.105f, 0.01f)
            Matrix.rotateM(partMat, 0, 14f, 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, 0.038f, 0.09f, 0.038f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, floatArrayOf(0.84f, 0.64f, 0.36f, 1f), specular = 0.08f)
            copyMat(partMat, endJointMat)
            Matrix.translateM(partMat, 0, 0.036f, -0.105f, 0.006f)
            Matrix.scaleM(partMat, 0, 0.045f, 0.055f, 0.04f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, floatArrayOf(0.24f, 0.62f, 0.30f, 1f), specular = 0.08f)
        }

        // Finger rings (Silver or Gold)
        if (ringAccessory != RingAccessory.NONE) {
            val rCol = if (ringAccessory == RingAccessory.GOLD_RINGS) goldCol else silverCol
            for (fx in floatArrayOf(-0.008f, 0.008f)) {
                copyMat(partMat, endJointMat)
                Matrix.translateM(partMat, 0, fx * build, -0.080f, 0.008f)
                Matrix.scaleM(partMat, 0, 0.011f * build, 0.006f, 0.011f * build)
                shader.drawMesh(meshes.ring, vpMatrix, partMat, rCol, specular = 0.94f)
            }
        }
    }

    private fun copyMat(dst: FloatArray, src: FloatArray) {
        System.arraycopy(src, 0, dst, 0, 16)
    }
}
