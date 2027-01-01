package com.example.ui.gl

import android.opengl.Matrix
import com.example.data.model.EarringStyle
import com.example.data.model.EyeShape
import com.example.data.model.EyebrowShape
import com.example.data.model.HairLength
import com.example.data.model.HairTexture
import com.example.data.model.JawShape
import com.example.data.model.LipShape
import com.example.data.model.NoseShape
import com.example.data.model.PiercingStyle
import com.example.data.model.SimMood
import com.example.data.model.SkinDetail
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the sculpted adult human head, anatomical facial features, mood/speech/laugh expressions,
 * facial hair, piercings, earrings, glasses, and multi-layered dynamic 3D hairstyles.
 */
internal class SimHeadAndHairRenderer(
    private val shader: GlShaderProgram,
    private val meshes: MeshLibrary
) {
    private val partMat = FloatArray(16)
    private val swayMat = FloatArray(16)

    private val whiteCol = floatArrayOf(0.98f, 0.98f, 0.99f, 1f)
    private val lashCol = floatArrayOf(0.11f, 0.09f, 0.09f, 1f)
    private val linerCol = floatArrayOf(0.15f, 0.11f, 0.10f, 1f)
    private val pupilCol = floatArrayOf(0.04f, 0.04f, 0.06f, 1f)
    private val mouthDarkCol = floatArrayOf(0.32f, 0.12f, 0.14f, 1f)
    private val teethCol = floatArrayOf(0.95f, 0.94f, 0.91f, 1f)
    private val silverCol = floatArrayOf(0.84f, 0.87f, 0.91f, 1f)
    private val brassCol = floatArrayOf(0.86f, 0.70f, 0.36f, 1f)

    fun drawHeadAndHair(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        appearance: SimAppearanceParams,
        skin: FloatArray,
        skinShadow: FloatArray,
        hair: FloatArray,
        eye: FloatArray,
        isMasc: Boolean,
        isSleeping: Boolean,
        isTalking: Boolean,
        isLaughing: Boolean,
        isMoving: Boolean,
        isRunning: Boolean,
        walkPhase: Float,
        timeSec: Float,
        mood: SimMood,
        motionSway: Float
    ) {
        val faceR = appearance.faceRoundness.coerceIn(0.86f, 1.16f)
        val cheekProm = appearance.cheekboneProminence.coerceIn(0.85f, 1.25f)
        val jawShape = JawShape.entries.firstOrNull { it.name == appearance.jawShape } ?: JawShape.OVAL

        // Realistic adult cranium dimensions (~0.228m height -> 7.6-head adult figure)
        val jawScaleX = when (jawShape) {
            JawShape.HEART -> 0.91f
            JawShape.SQUARE -> 1.07f
            JawShape.ROUND -> 1.06f
            JawShape.DIAMOND -> 0.96f
            JawShape.OVAL -> 1.0f
        }
        val craniumW = (if (isMasc) 0.162f else 0.154f) * faceR * (0.94f + 0.06f * cheekProm)
        val craniumH = if (isMasc) 0.232f else 0.225f
        val craniumD = 0.184f

        // Sculpted main head mesh with subsurface skin wrap lighting
        val headWidthMod = when (jawShape) {
            JawShape.HEART -> 0.96f
            JawShape.SQUARE -> 1.04f
            JawShape.ROUND -> 1.05f
            JawShape.DIAMOND -> 0.98f
            JawShape.OVAL -> 1.0f
        }
        copyMat(partMat, headMat)
        Matrix.scaleM(partMat, 0, craniumW * headWidthMod, craniumH, craniumD)
        shader.drawMesh(meshes.sculptedHead, vpMatrix, partMat, skin, specular = 0.14f, skinSubsurface = 0.34f, rimStrength = 0.16f)

        // Add subtle squared mandible contour only when SQUARE jaw is selected
        if (jawShape == JawShape.SQUARE) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, -0.056f, 0.006f)
            val jawW = (if (isMasc) 0.130f else 0.116f) * faceR * jawScaleX
            Matrix.scaleM(partMat, 0, jawW, 0.088f, 0.122f)
            shader.drawMesh(
                meshes.capsule,
                vpMatrix, partMat, skin, specular = 0.12f, skinSubsurface = 0.32f, rimStrength = 0.14f
            )
        }

        // Skin details: Blush contour, Freckles across nose/cheeks, Beauty mark
        drawSkinDetails(vpMatrix, headMat, appearance.skinDetail, skin, faceR, isMasc, mood)

        // Anatomical ears + Earrings
        drawEarsAndEarrings(
            vpMatrix = vpMatrix,
            headMat = headMat,
            craniumW = craniumW,
            skinShadow = skinShadow,
            earringStyle = EarringStyle.entries.firstOrNull { it.name == appearance.earringStyle } ?: EarringStyle.NONE
        )

        // Sculpted Nose (bridge + tip + alar wings)
        drawNose(
            vpMatrix = vpMatrix,
            headMat = headMat,
            noseShape = NoseShape.entries.firstOrNull { it.name == appearance.noseShape } ?: NoseShape.STRAIGHT,
            noseSize = appearance.noseSize.coerceIn(0.80f, 1.25f),
            skin = skin,
            skinShadow = skinShadow
        )

        // Expressive Realistic Eyes & Eyebrows
        val blinkCycle = (timeSec + appearance.hairStyle.hashCode() * 0.17f) % 4.2f
        val isBlinking = isSleeping || (blinkCycle > 4.02f)
        val eyeX = 0.033f * faceR
        val eyeY = 0.015f
        val eyeZ = 0.079f
        drawEyesAndBrows(
            vpMatrix = vpMatrix,
            headMat = headMat,
            eyeX = eyeX,
            eyeY = eyeY,
            eyeZ = eyeZ,
            eyeColor = eye,
            hairColor = hair,
            eyeShape = EyeShape.entries.firstOrNull { it.name == appearance.eyeShape } ?: EyeShape.ALMOND,
            eyebrowShape = EyebrowShape.entries.firstOrNull { it.name == appearance.eyebrowShape } ?: EyebrowShape.ARCHED,
            isMasc = isMasc,
            isBlinking = isBlinking,
            isSleeping = isSleeping,
            isLaughing = isLaughing,
            mood = mood,
            timeSec = timeSec
        )

        // Sculpted Cupid's-bow Lips & Talking / Laughing Mouth
        drawMouth(
            vpMatrix = vpMatrix,
            headMat = headMat,
            appearance = appearance,
            skinShadow = skinShadow,
            isMasc = isMasc,
            isSleeping = isSleeping,
            isTalking = isTalking,
            isLaughing = isLaughing,
            mood = mood,
            timeSec = timeSec
        )

        // Facial Piercings (eyebrow stud, septum ring, lower lip ring, nose stud)
        drawPiercings(
            vpMatrix = vpMatrix,
            headMat = headMat,
            piercing = PiercingStyle.entries.firstOrNull { it.name == appearance.piercingStyle } ?: PiercingStyle.NONE,
            eyeX = eyeX,
            eyeY = eyeY,
            eyeZ = eyeZ,
            noseSize = appearance.noseSize.coerceIn(0.80f, 1.25f)
        )

        // Optional Glasses
        if (appearance.glassesOn) {
            drawGlasses(vpMatrix, headMat, eyeX, eyeY, eyeZ)
        }

        // Facial Hair
        drawFacialHair(vpMatrix, headMat, appearance.facialHair, hair, faceR)

        // Voluminous Multi-Layer Hair with Length, Texture & Physics Sway
        drawHairstyle(
            vpMatrix = vpMatrix,
            headMat = headMat,
            appearance = appearance,
            hair = hair,
            faceR = faceR,
            isMoving = isMoving,
            isRunning = isRunning,
            walkPhase = walkPhase,
            timeSec = timeSec,
            motionSway = motionSway
        )
    }

    private fun drawSkinDetails(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        detailCode: String,
        skin: FloatArray,
        faceR: Float,
        isMasc: Boolean,
        mood: SimMood
    ) {
        val detail = SkinDetail.entries.firstOrNull { it.name == detailCode } ?: SkinDetail.NATURAL
        val roseTint = floatArrayOf(0.88f, 0.42f, 0.40f, 1f)
        val blushStrength = when {
            detail == SkinDetail.BLUSH_CONTOUR -> 0.26f
            detail == SkinDetail.FRECKLES -> 0.22f
            mood == SimMood.FLIRTY -> 0.22f
            !isMasc -> 0.14f
            else -> 0f
        }
        if (blushStrength > 0f) {
            val blushCol = blendRgba(skin, roseTint, blushStrength)
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * 0.043f * faceR, -0.013f, 0.066f)
                Matrix.scaleM(partMat, 0, 0.032f, 0.018f, 0.016f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, blushCol, specular = 0.08f, skinSubsurface = 0.28f)
            }
        }
        if (detail == SkinDetail.FRECKLES) {
            val freckleCol = GlMath.shadeRgba(skin, 0.68f)
            val spots = arrayOf(
                floatArrayOf(-0.018f, -0.008f, 0.088f),
                floatArrayOf(0.019f, -0.007f, 0.088f),
                floatArrayOf(-0.032f, -0.013f, 0.079f),
                floatArrayOf(0.031f, -0.014f, 0.079f),
                floatArrayOf(-0.008f, -0.005f, 0.092f),
                floatArrayOf(0.009f, -0.004f, 0.092f)
            )
            for (sp in spots) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, sp[0] * faceR, sp[1], sp[2])
                Matrix.scaleM(partMat, 0, 0.0045f, 0.0038f, 0.004f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, freckleCol, specular = 0.02f)
            }
        } else if (detail == SkinDetail.BEAUTY_MARK) {
            val markCol = floatArrayOf(0.24f, 0.14f, 0.12f, 1f)
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0.034f * faceR, -0.026f, 0.076f)
            Matrix.scaleM(partMat, 0, 0.0052f, 0.0052f, 0.0045f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, markCol, specular = 0.04f)
        }
    }

    private fun drawEarsAndEarrings(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        craniumW: Float,
        skinShadow: FloatArray,
        earringStyle: EarringStyle
    ) {
        for (side in floatArrayOf(-1f, 1f)) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * (craniumW * 0.46f), -0.002f, -0.006f)
            Matrix.rotateM(partMat, 0, side * 12f, 0f, 1f, 0f)
            Matrix.scaleM(partMat, 0, 0.020f, 0.046f, 0.024f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinShadow, specular = 0.10f, skinSubsurface = 0.30f)

            when (earringStyle) {
                EarringStyle.HOOPS -> {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, side * (craniumW * 0.47f), -0.028f, -0.004f)
                    Matrix.rotateM(partMat, 0, 90f, 0f, 1f, 0f)
                    Matrix.scaleM(partMat, 0, 0.022f, 0.022f, 0.010f)
                    shader.drawMesh(meshes.ring, vpMatrix, partMat, silverCol, specular = 0.85f)
                }
                EarringStyle.STUDS -> {
                    copyMat(partMat, headMat)
                    Matrix.translateM(partMat, 0, side * (craniumW * 0.48f), -0.019f, -0.002f)
                    Matrix.scaleM(partMat, 0, 0.008f, 0.008f, 0.008f)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, silverCol, specular = 0.95f, emission = 0.18f)
                }
                EarringStyle.NONE -> Unit
            }
        }
    }

    private fun drawNose(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        noseShape: NoseShape,
        noseSize: Float,
        skin: FloatArray,
        skinShadow: FloatArray
    ) {
        val bridgeW = when (noseShape) {
            NoseShape.WIDE -> 0.020f
            NoseShape.AQUILINE -> 0.014f
            NoseShape.BUTTON -> 0.013f
            NoseShape.STRAIGHT -> 0.014f
        } * noseSize
        val tipW = when (noseShape) {
            NoseShape.WIDE -> 0.024f
            NoseShape.BUTTON -> 0.017f
            else -> 0.018f
        } * noseSize
        val bridgeTilt = when (noseShape) {
            NoseShape.BUTTON -> -19f
            NoseShape.AQUILINE -> -8f
            else -> -13f
        }
        val tipLiftY = if (noseShape == NoseShape.BUTTON) -0.012f else -0.016f
        val tipProjZ = (if (noseShape == NoseShape.AQUILINE) 0.100f else 0.096f) * (0.94f + 0.06f * noseSize)

        // Nasal bridge
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, -0.002f, 0.086f)
        Matrix.rotateM(partMat, 0, bridgeTilt, 1f, 0f, 0f)
        Matrix.scaleM(partMat, 0, bridgeW, 0.044f * noseSize, 0.024f * noseSize)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, skinShadow, specular = 0.14f, skinSubsurface = 0.30f)

        // Nasal tip
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, tipLiftY, tipProjZ)
        Matrix.scaleM(partMat, 0, tipW, 0.017f * noseSize, 0.019f * noseSize)
        shader.drawMesh(meshes.sphere, vpMatrix, partMat, skin, specular = 0.22f, skinSubsurface = 0.32f)

        // Alar wings (subtle realistic nostrils width)
        val alaSpread = if (noseShape == NoseShape.WIDE) 0.011f else 0.0085f
        for (side in floatArrayOf(-1f, 1f)) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * alaSpread * noseSize, -0.019f, tipProjZ - 0.006f)
            Matrix.scaleM(partMat, 0, 0.012f * noseSize, 0.011f, 0.012f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, skinShadow, specular = 0.14f, skinSubsurface = 0.26f)
        }
    }

    private fun drawEyesAndBrows(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        eyeX: Float,
        eyeY: Float,
        eyeZ: Float,
        eyeColor: FloatArray,
        hairColor: FloatArray,
        eyeShape: EyeShape,
        eyebrowShape: EyebrowShape,
        isMasc: Boolean,
        isBlinking: Boolean,
        isSleeping: Boolean,
        isLaughing: Boolean,
        mood: SimMood,
        timeSec: Float
    ) {
        val eyeScaleX = when (eyeShape) {
            EyeShape.ALMOND -> 0.032f
            EyeShape.ROUND -> 0.029f
            EyeShape.UPTURNED -> 0.033f
            EyeShape.HOODED -> 0.031f
            EyeShape.DEEP_SET -> 0.029f
        }
        val eyeScaleY = when (eyeShape) {
            EyeShape.ROUND -> 0.023f
            EyeShape.ALMOND -> 0.018f
            EyeShape.UPTURNED -> 0.017f
            EyeShape.HOODED -> 0.016f
            EyeShape.DEEP_SET -> 0.017f
        }
        val eyeCantDeg = when (eyeShape) {
            EyeShape.UPTURNED -> 11f
            EyeShape.ALMOND -> 5f
            EyeShape.HOODED -> -2f
            else -> 0f
        }
        val browBaseY = when {
            isSleeping -> 0.020f
            isLaughing -> 0.027f + abs(sin(timeSec * 6.5f)) * 0.003f
            mood == SimMood.STRESSED -> 0.019f
            mood == SimMood.FOCUSED -> 0.018f
            mood == SimMood.FLIRTY -> 0.025f
            else -> 0.023f
        }
        val browMoodAngle = when {
            isSleeping -> -2f
            mood == SimMood.STRESSED -> 14f
            mood == SimMood.FOCUSED -> -8f
            mood == SimMood.FLIRTY -> -6f
            else -> -4f
        }

        for (side in floatArrayOf(-1f, 1f)) {
            if (isBlinking) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY - 0.003f, eyeZ + 0.004f)
                Matrix.rotateM(partMat, 0, side * 4f, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, eyeScaleX, 0.0045f, 0.009f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, lashCol, specular = 0.08f)
            } else {
                // Soft warm shadow crease above lid
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY + 0.0085f, eyeZ + 0.001f)
                Matrix.rotateM(partMat, 0, side * eyeCantDeg, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, eyeScaleX * 1.05f, 0.007f, 0.010f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, linerCol, specular = 0.08f)

                // Sclera
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY, eyeZ)
                Matrix.rotateM(partMat, 0, side * eyeCantDeg, 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, eyeScaleX, eyeScaleY, 0.013f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, whiteCol, specular = 0.42f)

                // Colored Iris
                val irisSize = if (eyeShape == EyeShape.ROUND) 0.019f else 0.0175f
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY, eyeZ + 0.0055f)
                Matrix.scaleM(partMat, 0, irisSize, irisSize * 1.04f, 0.008f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, eyeColor, specular = 0.65f)

                // Pupil
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX, eyeY, eyeZ + 0.0085f)
                Matrix.scaleM(partMat, 0, 0.0092f, 0.0096f, 0.006f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, pupilCol, specular = 0.9f)

                // Realistic corneal catchlight
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * eyeX + 0.0042f, eyeY + 0.0042f, eyeZ + 0.0108f)
                Matrix.scaleM(partMat, 0, 0.0045f, 0.0045f, 0.004f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, whiteCol, specular = 1.0f, emission = 0.55f)

                // Crisp upper lash line (stronger/winged on feminine or almond/upturned eyes)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * (eyeX + 0.002f), eyeY + eyeScaleY * 0.42f, eyeZ + 0.0055f)
                Matrix.rotateM(partMat, 0, side * (eyeCantDeg + if (!isMasc) 5f else 0f), 0f, 0f, 1f)
                Matrix.scaleM(partMat, 0, eyeScaleX * (if (!isMasc) 1.10f else 0.98f), if (!isMasc) 0.0052f else 0.0040f, 0.009f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, lashCol, specular = 0.14f)
            }

            // Sculpted Two-Segment Eyebrow (inner body + tapered outer arch tail)
            val browThick = when (eyebrowShape) {
                EyebrowShape.FEATHERED -> 0.0085f
                EyebrowShape.SLIM -> 0.0052f
                EyebrowShape.STRAIGHT -> 0.0076f
                EyebrowShape.ARCHED -> 0.0066f
            } * (if (isMasc) 1.18f else 1.0f)
            val browArchLift = when (eyebrowShape) {
                EyebrowShape.ARCHED -> 0.0045f
                EyebrowShape.SLIM -> 0.0035f
                EyebrowShape.FEATHERED -> 0.0025f
                EyebrowShape.STRAIGHT -> 0.0005f
            }
            val browTailAngle = when (eyebrowShape) {
                EyebrowShape.ARCHED -> -16f
                EyebrowShape.SLIM -> -14f
                EyebrowShape.FEATHERED -> -10f
                EyebrowShape.STRAIGHT -> -3f
            }
            // Inner half of brow
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * (eyeX - 0.005f), eyeY + browBaseY, eyeZ + 0.0045f)
            Matrix.rotateM(partMat, 0, side * (browMoodAngle + if (eyebrowShape == EyebrowShape.ARCHED) 10f else 4f), 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, 0.023f, browThick, 0.009f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairColor, specular = 0.06f)
            // Outer tapered arch tail
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * (eyeX + 0.011f), eyeY + browBaseY + browArchLift, eyeZ + 0.002f)
            Matrix.rotateM(partMat, 0, side * (browTailAngle + browMoodAngle * 0.4f), 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, 0.019f, browThick * 0.72f, 0.008f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairColor, specular = 0.06f)
        }
    }

    private fun drawMouth(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        appearance: SimAppearanceParams,
        skinShadow: FloatArray,
        isMasc: Boolean,
        isSleeping: Boolean,
        isTalking: Boolean,
        isLaughing: Boolean,
        mood: SimMood,
        timeSec: Float
    ) {
        val parsedLip = GlMath.parseHexToRgba(appearance.lipColor, 1f, 0xFFB46260.toInt())
        val activeLip = if (isMasc) blendRgba(skinShadow, parsedLip, 0.35f) else parsedLip
        val upperLipCol = GlMath.shadeRgba(activeLip, 0.90f)
        val lipShape = LipShape.entries.firstOrNull { it.name == appearance.lipShape } ?: LipShape.NATURAL

        val lipW = when (lipShape) {
            LipShape.FULL -> 0.044f
            LipShape.HEART -> 0.041f
            LipShape.THIN -> 0.036f
            LipShape.NATURAL -> 0.040f
        }
        val lipFullness = when (lipShape) {
            LipShape.FULL -> 1.25f
            LipShape.HEART -> 1.14f
            LipShape.THIN -> 0.76f
            LipShape.NATURAL -> 1.0f
        }

        val mouthOpen = when {
            isLaughing -> 0.013f + abs(sin(timeSec * 8.5f)) * 0.011f
            isTalking -> 0.008f + abs(sin(timeSec * 11.2f)) * 0.010f
            else -> 0f
        }
        val mouthY = -0.048f
        val mouthZ = 0.082f

        // Open mouth cavity + subtle teeth during speech or laughter
        if (mouthOpen > 0.004f) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, mouthY - 0.001f, mouthZ - 0.002f)
            Matrix.scaleM(partMat, 0, lipW * 0.80f, mouthOpen, 0.012f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, mouthDarkCol, specular = 0.08f)

            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, mouthY + mouthOpen * 0.25f, mouthZ + 0.001f)
            Matrix.scaleM(partMat, 0, lipW * 0.62f, mouthOpen * 0.36f, 0.008f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, teethCol, specular = 0.45f)
        }

        // Upper lip Cupid's bow (two sculpted lobes)
        val upperY = mouthY + 0.0038f * lipFullness + mouthOpen * 0.42f
        for (side in floatArrayOf(-1f, 1f)) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * lipW * 0.22f, upperY, mouthZ)
            Matrix.rotateM(partMat, 0, side * -8f, 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, lipW * 0.56f, 0.0072f * lipFullness, 0.014f)
            shader.drawMesh(meshes.capsule, vpMatrix, partMat, upperLipCol, specular = 0.34f)
        }

        // Lower fuller lip
        val lowerY = mouthY - 0.0042f * lipFullness - mouthOpen * 0.48f
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, lowerY, mouthZ + 0.001f)
        Matrix.scaleM(partMat, 0, lipW * 0.88f, 0.0088f * lipFullness, 0.015f)
        shader.drawMesh(meshes.capsule, vpMatrix, partMat, activeLip, specular = 0.42f)

        // Subtle mouth corner expression
        val cornerLift = when {
            isLaughing -> 0.005f
            mood == SimMood.HAPPY || mood == SimMood.INSPIRED || mood == SimMood.FLIRTY || mood == SimMood.ENERGIZED -> 0.0028f
            mood == SimMood.STRESSED || mood == SimMood.UNCOMFORTABLE -> -0.0035f
            isSleeping -> 0f
            else -> 0.0012f
        }
        if (abs(cornerLift) > 0.0005f) {
            for (side in floatArrayOf(-1f, 1f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, side * lipW * 0.48f, mouthY + cornerLift, mouthZ - 0.004f)
                Matrix.scaleM(partMat, 0, 0.007f, 0.005f, 0.008f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, activeLip, specular = 0.25f)
            }
        }
    }

    private fun drawPiercings(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        piercing: PiercingStyle,
        eyeX: Float,
        eyeY: Float,
        eyeZ: Float,
        noseSize: Float
    ) {
        if (piercing == PiercingStyle.NONE) return

        // Eyebrow stud (left outer brow arch)
        if (piercing == PiercingStyle.EYEBROW_SEPTUM_LIP) {
            for (dy in floatArrayOf(0.0035f, -0.0035f)) {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, (eyeX + 0.016f), eyeY + 0.028f + dy, eyeZ + 0.005f)
                Matrix.scaleM(partMat, 0, 0.0042f, 0.0042f, 0.0042f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, silverCol, specular = 0.96f, emission = 0.20f)
            }
        }

        // Septum ring at base of nose
        if (piercing == PiercingStyle.EYEBROW_SEPTUM_LIP || piercing == PiercingStyle.SEPTUM) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, -0.024f, 0.095f * (0.94f + 0.06f * noseSize))
            Matrix.scaleM(partMat, 0, 0.011f, 0.011f, 0.007f)
            shader.drawMesh(meshes.ring, vpMatrix, partMat, silverCol, specular = 0.95f)
        }

        // Lower central lip ring
        if (piercing == PiercingStyle.EYEBROW_SEPTUM_LIP || piercing == PiercingStyle.LIP_RING) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, 0f, -0.055f, 0.090f)
            Matrix.rotateM(partMat, 0, 90f, 0f, 1f, 0f)
            Matrix.scaleM(partMat, 0, 0.009f, 0.010f, 0.007f)
            shader.drawMesh(meshes.ring, vpMatrix, partMat, silverCol, specular = 0.95f)
        }

        // Side nostril stud
        if (piercing == PiercingStyle.NOSE_STUD) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, -0.011f * noseSize, -0.016f, 0.093f * (0.94f + 0.06f * noseSize))
            Matrix.scaleM(partMat, 0, 0.0042f, 0.0042f, 0.0042f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, silverCol, specular = 0.96f, emission = 0.2f)
        }
    }

    private fun drawGlasses(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        eyeX: Float,
        eyeY: Float,
        eyeZ: Float
    ) {
        for (side in floatArrayOf(-1f, 1f)) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * eyeX, eyeY, eyeZ + 0.017f)
            Matrix.rotateM(partMat, 0, 90f, 1f, 0f, 0f)
            Matrix.scaleM(partMat, 0, 0.044f, 0.009f, 0.038f)
            shader.drawMesh(meshes.ring, vpMatrix, partMat, brassCol, specular = 0.85f)
        }
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, eyeY + 0.003f, eyeZ + 0.018f)
        Matrix.scaleM(partMat, 0, 0.024f, 0.005f, 0.006f)
        shader.drawMesh(meshes.cube, vpMatrix, partMat, brassCol, specular = 0.82f)
    }

    private fun drawFacialHair(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        style: String,
        hairColor: FloatArray,
        faceR: Float
    ) {
        if (style == "NONE") return
        val beardCol = GlMath.shadeRgba(hairColor, 0.88f)
        when (style) {
            "STUBBLE" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.056f, 0.044f)
                Matrix.scaleM(partMat, 0, 0.115f * faceR, 0.062f, 0.088f)
                shader.drawMesh(meshes.sculptedJaw, vpMatrix, partMat, beardCol, specular = 0.03f)
            }
            "MUSTACHE" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.033f, 0.087f)
                Matrix.scaleM(partMat, 0, 0.054f, 0.011f, 0.016f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.12f)
            }
            "BEARD" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.064f, 0.048f)
                Matrix.scaleM(partMat, 0, 0.128f * faceR, 0.086f, 0.104f)
                shader.drawMesh(meshes.sculptedJaw, vpMatrix, partMat, beardCol, specular = 0.08f)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.033f, 0.087f)
                Matrix.scaleM(partMat, 0, 0.056f, 0.012f, 0.016f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.10f)
            }
            "GOATEE" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, -0.065f, 0.074f)
                Matrix.scaleM(partMat, 0, 0.042f, 0.040f, 0.028f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, beardCol, specular = 0.10f)
            }
        }
    }

    private fun drawHairstyle(
        vpMatrix: FloatArray,
        headMat: FloatArray,
        appearance: SimAppearanceParams,
        hair: FloatArray,
        faceR: Float,
        isMoving: Boolean,
        isRunning: Boolean,
        walkPhase: Float,
        timeSec: Float,
        motionSway: Float
    ) {
        val hairDark = GlMath.shadeRgba(hair, 0.80f)
        val hairHi = GlMath.shadeRgba(hair, 1.14f)
        val lenEnum = HairLength.entries.firstOrNull { it.name == appearance.hairLength } ?: HairLength.MEDIUM
        val texEnum = HairTexture.entries.firstOrNull { it.name == appearance.hairTexture } ?: HairTexture.WAVY
        val lenMult = when (lenEnum) {
            HairLength.SHORT -> 0.72f
            HairLength.MEDIUM -> 1.0f
            HairLength.LONG -> 1.32f
        }
        val volumeMult = if (texEnum == HairTexture.CURLY) 1.16f else if (texEnum == HairTexture.WAVY) 1.07f else 0.98f

        // Dynamic hair bounce/lag transform relative to head
        val strideLag = if (isMoving) sin(walkPhase) * (if (isRunning) 7.5f else 4.0f) else 0f
        val breezeSway = sin(timeSec * 1.9f) * 1.6f + motionSway
        copyMat(swayMat, headMat)
        Matrix.rotateM(swayMat, 0, strideLag + breezeSway * 0.5f, 1f, 0f, 0f)
        Matrix.rotateM(swayMat, 0, breezeSway, 0f, 0f, 1f)

        // Fitted crown & hairline cap hugging skull cleanly
        copyMat(partMat, headMat)
        Matrix.translateM(partMat, 0, 0f, 0.036f, -0.012f)
        Matrix.scaleM(partMat, 0, 0.168f * faceR * volumeMult, 0.172f, 0.194f * volumeMult)
        shader.drawMesh(meshes.sculptedHead, vpMatrix, partMat, hair, specular = 0.28f, rimStrength = 0.22f)

        // Parted top crown volume (middle-parted realistic lift)
        for (side in floatArrayOf(-1f, 1f)) {
            copyMat(partMat, headMat)
            Matrix.translateM(partMat, 0, side * 0.044f * faceR, 0.088f, 0.010f)
            Matrix.rotateM(partMat, 0, side * -12f, 0f, 0f, 1f)
            Matrix.scaleM(partMat, 0, 0.088f * faceR * volumeMult, 0.068f, 0.162f)
            shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairHi, specular = 0.34f, rimStrength = 0.20f)
        }

        when (appearance.hairStyle) {
            "WAVY", "BANGS", "LONG", "STRAIGHT" -> {
                val isCurlyLike = texEnum == HairTexture.CURLY
                val isStraight = appearance.hairStyle == "STRAIGHT" || texEnum == HairTexture.STRAIGHT
                val drapeH = (if (appearance.hairStyle == "LONG" || appearance.hairStyle == "WAVY") 0.35f else 0.30f) * lenMult
                val sideLockH = 0.28f * lenMult

                // Flowing back cascade (follows swayMat for natural movement!)
                copyMat(partMat, swayMat)
                Matrix.translateM(partMat, 0, 0f, 0.03f - drapeH * 0.42f, -0.066f)
                Matrix.scaleM(
                    partMat, 0,
                    0.225f * faceR * volumeMult,
                    drapeH,
                    if (isStraight) 0.115f else 0.145f * volumeMult
                )
                shader.drawMesh(meshes.hairCurtainWave, vpMatrix, partMat, hairDark, specular = 0.26f, rimStrength = 0.22f)

                // Secondary layered back locks for Sims 4 strand silhouette
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, swayMat)
                    Matrix.translateM(partMat, 0, side * 0.082f * faceR * volumeMult, -0.02f - drapeH * 0.34f, -0.038f)
                    Matrix.rotateM(partMat, 0, side * 6f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.072f * volumeMult, drapeH * 0.92f, 0.086f * volumeMult)
                    shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hair, specular = 0.32f, rimStrength = 0.24f)

                    // Rich face-framing front/shoulder wavy locks (signature look!)
                    copyMat(partMat, swayMat)
                    Matrix.translateM(partMat, 0, side * 0.078f * faceR, 0.015f - sideLockH * 0.40f, 0.038f)
                    Matrix.rotateM(partMat, 0, side * -5f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, if (isCurlyLike) 0.068f else 0.056f, sideLockH, 0.064f)
                    shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hairHi, specular = 0.34f, rimStrength = 0.24f)
                }

                // Curtain bangs or Wispy forehead curls
                if (appearance.hairStyle == "BANGS") {
                    for (side in floatArrayOf(-1f, 1f)) {
                        copyMat(partMat, headMat)
                        Matrix.translateM(partMat, 0, side * 0.038f * faceR, 0.052f, 0.076f)
                        Matrix.rotateM(partMat, 0, side * -18f, 0f, 0f, 1f)
                        Matrix.scaleM(partMat, 0, 0.048f, 0.068f, 0.026f)
                        shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hairHi, specular = 0.32f)
                    }
                }
            }
            "BRAIDS" -> {
                val braidH = 0.34f * lenMult
                for (side in floatArrayOf(-1f, 1f)) {
                    for (seg in 0..4) {
                        val t = seg / 4f
                        copyMat(partMat, swayMat)
                        Matrix.translateM(
                            partMat, 0,
                            side * (0.082f + t * 0.016f) * faceR,
                            0.010f - t * braidH,
                            0.025f - t * 0.018f
                        )
                        val r = 0.046f * (1f - 0.28f * t)
                        Matrix.scaleM(partMat, 0, r, r * 1.35f, r)
                        shader.drawMesh(meshes.sphere, vpMatrix, partMat, if (seg % 2 == 0) hair else hairDark, specular = 0.28f)
                    }
                }
            }
            "BUN" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.125f, -0.055f)
                Matrix.scaleM(partMat, 0, 0.095f * volumeMult, 0.090f * volumeMult, 0.095f * volumeMult)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.30f, rimStrength = 0.2f)
                // Loose front tendrils
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, swayMat)
                    Matrix.translateM(partMat, 0, side * 0.072f * faceR, -0.018f, 0.052f)
                    Matrix.scaleM(partMat, 0, 0.022f, 0.11f, 0.024f)
                    shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hairHi, specular = 0.32f)
                }
            }
            "PONYTAIL" -> {
                copyMat(partMat, swayMat)
                Matrix.translateM(partMat, 0, 0f, 0.020f - 0.08f * lenMult, -0.105f)
                Matrix.rotateM(partMat, 0, 22f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.072f * volumeMult, 0.26f * lenMult, 0.075f * volumeMult)
                shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hairDark, specular = 0.32f, rimStrength = 0.24f)
            }
            "BOB" -> {
                copyMat(partMat, swayMat)
                Matrix.translateM(partMat, 0, 0f, -0.036f, -0.036f)
                Matrix.scaleM(partMat, 0, 0.205f * faceR * volumeMult, 0.175f, 0.150f)
                shader.drawMesh(meshes.hairCurtainWave, vpMatrix, partMat, hairDark, specular = 0.28f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, swayMat)
                    Matrix.translateM(partMat, 0, side * 0.076f * faceR, -0.042f, 0.022f)
                    Matrix.scaleM(partMat, 0, 0.048f, 0.155f, 0.062f)
                    shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hair, specular = 0.30f)
                }
            }
            "CURLY", "AFRO" -> {
                val spread = if (appearance.hairStyle == "AFRO") 1.18f else 1.0f
                val clusters = arrayOf(
                    floatArrayOf(-0.078f, 0.072f, 0.014f),
                    floatArrayOf(0.078f, 0.072f, 0.014f),
                    floatArrayOf(-0.092f, 0.010f, -0.022f),
                    floatArrayOf(0.092f, 0.010f, -0.022f),
                    floatArrayOf(0f, 0.115f, -0.005f),
                    floatArrayOf(0f, 0.045f, -0.085f),
                    floatArrayOf(-0.062f, -0.030f, -0.075f),
                    floatArrayOf(0.062f, -0.030f, -0.075f)
                )
                for (c in clusters) {
                    copyMat(partMat, swayMat)
                    Matrix.translateM(partMat, 0, c[0] * faceR * spread, c[1] * spread, c[2] * spread)
                    val s = 0.088f * spread * volumeMult
                    Matrix.scaleM(partMat, 0, s, s, s)
                    shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.20f, rimStrength = 0.20f)
                }
            }
            "FADE" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.092f, 0.018f)
                Matrix.scaleM(partMat, 0, 0.125f * faceR, 0.066f, 0.132f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairDark, specular = 0.28f)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.106f, 0.034f)
                Matrix.scaleM(partMat, 0, 0.102f * faceR, 0.042f, 0.095f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairHi, specular = 0.30f)
            }
            "POMPADOUR" -> {
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.088f, 0.010f)
                Matrix.scaleM(partMat, 0, 0.126f * faceR, 0.062f, 0.136f)
                shader.drawMesh(meshes.capsule, vpMatrix, partMat, hairDark, specular = 0.28f)
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.122f, 0.046f)
                Matrix.rotateM(partMat, 0, -14f, 1f, 0f, 0f)
                Matrix.scaleM(partMat, 0, 0.106f * faceR * volumeMult, 0.056f, 0.112f * volumeMult)
                shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hairHi, specular = 0.34f, rimStrength = 0.22f)
            }
            "WAVY_BOB" -> {
                copyMat(partMat, swayMat)
                Matrix.translateM(partMat, 0, 0f, -0.018f, -0.040f)
                Matrix.scaleM(partMat, 0, 0.215f * faceR * volumeMult, 0.21f * lenMult, 0.148f)
                shader.drawMesh(meshes.hairCurtainWave, vpMatrix, partMat, hairDark, specular = 0.30f, rimStrength = 0.22f)
                for (side in floatArrayOf(-1f, 1f)) {
                    copyMat(partMat, swayMat)
                    Matrix.translateM(partMat, 0, side * 0.078f * faceR, -0.024f, 0.030f)
                    Matrix.rotateM(partMat, 0, side * -7f, 0f, 0f, 1f)
                    Matrix.scaleM(partMat, 0, 0.056f, 0.18f * lenMult, 0.068f)
                    shader.drawMesh(meshes.hairLock, vpMatrix, partMat, hairHi, specular = 0.34f, rimStrength = 0.24f)
                }
            }
            else -> { // SHORT
                copyMat(partMat, headMat)
                Matrix.translateM(partMat, 0, 0f, 0.086f, 0.024f)
                Matrix.scaleM(partMat, 0, 0.138f * faceR, 0.072f, 0.128f)
                shader.drawMesh(meshes.sphere, vpMatrix, partMat, hairDark, specular = 0.26f)
            }
        }
    }

    private fun blendRgba(a: FloatArray, b: FloatArray, t: Float): FloatArray {
        val k = t.coerceIn(0f, 1f)
        return floatArrayOf(
            a[0] * (1f - k) + b[0] * k,
            a[1] * (1f - k) + b[1] * k,
            a[2] * (1f - k) + b[2] * k,
            1f
        )
    }

    private fun copyMat(dst: FloatArray, src: FloatArray) {
        System.arraycopy(src, 0, dst, 0, 16)
    }
}
