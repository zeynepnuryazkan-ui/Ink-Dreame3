package com.example.ui.world

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun parseHexColor(hex: String, fallback: Color = Color(0xFFA84A35)): Color = try {
    Color(AndroidColor.parseColor(hex))
} catch (_: Exception) {
    fallback
}

fun shadeColor(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

@Composable
fun CharacterPreviewCanvas(
    skinToneHex: String,
    hairStyle: String,
    hairColorHex: String,
    eyeColorHex: String,
    outfitStyle: String,
    outfitColorHex: String,
    glassesOn: Boolean,
    modifier: Modifier = Modifier
) {
    var rotation by remember { mutableFloatStateOf(0.28f) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectHorizontalDragGestures { _, dragAmount ->
                    rotation += dragAmount * 0.014f
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // Warm sunlit Moda terrace backdrop inside preview
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE7D6BD),
                    Color(0xFFF4EAD8),
                    Color(0xFFBFD4D6)
                )
            )
        )

        // Subtle Marmara sea horizon & arched window silhouette
        val horizonY = h * 0.62f
        drawRect(
            color = Color(0xFF7FAAB5).copy(alpha = 0.55f),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h * 0.14f)
        )
        drawRect(
            color = Color(0xFFDCCBB0),
            topLeft = Offset(0f, h * 0.74f),
            size = Size(w, h * 0.26f)
        )

        // Wooden pedestal disc
        val cx = w * 0.5f
        val baseY = h * 0.85f
        val scale = (h / 280f).coerceIn(0.65f, 1.8f)

        drawOval(
            color = Color(0xFF1B2A38).copy(alpha = 0.16f),
            topLeft = Offset(cx - 58f * scale, baseY - 12f * scale),
            size = Size(116f * scale, 26f * scale)
        )
        drawOval(
            color = Color(0xFF9C7A54),
            topLeft = Offset(cx - 48f * scale, baseY - 9f * scale),
            size = Size(96f * scale, 20f * scale)
        )
        drawOval(
            color = Color(0xFFE8D8BD),
            topLeft = Offset(cx - 44f * scale, baseY - 13f * scale),
            size = Size(88f * scale, 18f * scale)
        )

        // Draw rotatable realistic proportioned human figure
        drawStudioPortraitHuman(
            cx = cx,
            feetY = baseY - 4f * scale,
            scale = scale * 1.12f,
            yaw = rotation,
            skinColor = parseHexColor(skinToneHex, Color(0xFFE4B896)),
            hairStyle = hairStyle,
            hairColor = parseHexColor(hairColorHex, Color(0xFF2C1E1A)),
            eyeColor = parseHexColor(eyeColorHex, Color(0xFF3B2D22)),
            outfitStyle = outfitStyle,
            outfitColor = parseHexColor(outfitColorHex, Color(0xFFA84A35)),
            glassesOn = glassesOn
        )
    }
}

private fun DrawScope.drawStudioPortraitHuman(
    cx: Float,
    feetY: Float,
    scale: Float,
    yaw: Float,
    skinColor: Color,
    hairStyle: String,
    hairColor: Color,
    eyeColor: Color,
    outfitStyle: String,
    outfitColor: Color,
    glassesOn: Boolean
) {
    val cosY = cos(yaw)
    val sinY = sin(yaw)
    val facingFront = cosY >= -0.1f
    val shoulderSpan = (20f * cosY.coerceIn(-1f, 1f)).let { if (kotlin.math.abs(it) < 6f) (if (it >= 0) 6f else -6f) else it }
    val hipSpan = shoulderSpan * 0.56f
    val sideShift = sinY * 4f

    val pantsColor = Color(0xFF2A3440)
    val shoeColor = Color(0xFF422C1F)
    val shirtColor = Color(0xFFFBF6EC)

    // Back hair layer for long / wavy hair when facing front
    if (facingFront && (hairStyle == "LONG" || hairStyle == "WAVY")) {
        drawRoundRect(
            color = shadeColor(hairColor, 0.85f),
            topLeft = Offset(cx - 19f * scale - sideShift * 0.6f * scale, feetY - 175f * scale),
            size = Size(38f * scale, 56f * scale),
            cornerRadius = CornerRadius(16f * scale, 16f * scale)
        )
    }

    // Legs
    for (dir in listOf(-1f, 1f)) {
        val lx = cx + dir * hipSpan * scale
        drawRoundRect(
            color = if (dir < 0) shadeColor(pantsColor, 0.92f) else pantsColor,
            topLeft = Offset(lx - 7f * scale, feetY - 82f * scale),
            size = Size(14f * scale, 74f * scale),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )
        // Shoes
        drawRoundRect(
            color = shoeColor,
            topLeft = Offset(lx - 7.5f * scale + sinY * 2f * scale, feetY - 11f * scale),
            size = Size(15f * scale, 10f * scale),
            cornerRadius = CornerRadius(5f * scale, 5f * scale)
        )
    }

    // Arms behind/along torso
    for (dir in listOf(-1f, 1f)) {
        val armX = cx + dir * (shoulderSpan + 6f * (if (cosY >= 0) 1f else -1f)) * scale
        drawRoundRect(
            color = if (dir < 0) shadeColor(outfitColor, 0.86f) else outfitColor,
            topLeft = Offset(armX - 6f * scale, feetY - 134f * scale),
            size = Size(12f * scale, 52f * scale),
            cornerRadius = CornerRadius(6f * scale, 6f * scale)
        )
        // Hands
        drawCircle(
            color = skinColor,
            radius = 5.5f * scale,
            center = Offset(armX, feetY - 80f * scale)
        )
    }

    // Torso / Coat / Sweater
    val torsoW = (24f + kotlin.math.abs(cosY) * 18f) * scale
    val coatLen = when (outfitStyle) {
        "TRENCH" -> 76f
        "BLAZER" -> 60f
        "JACKET" -> 54f
        else -> 56f
    } * scale

    val torsoTop = feetY - 138f * scale
    if (outfitStyle == "TRENCH") {
        val trenchPath = Path().apply {
            moveTo(cx - torsoW * 0.45f, torsoTop)
            lineTo(cx + torsoW * 0.45f, torsoTop)
            lineTo(cx + torsoW * 0.62f, torsoTop + coatLen)
            lineTo(cx - torsoW * 0.62f, torsoTop + coatLen)
            close()
        }
        drawPath(trenchPath, outfitColor)
        // Belt
        drawRect(
            color = shadeColor(outfitColor, 0.7f),
            topLeft = Offset(cx - torsoW * 0.49f, torsoTop + 34f * scale),
            size = Size(torsoW * 0.98f, 6f * scale)
        )
    } else {
        drawRoundRect(
            color = outfitColor,
            topLeft = Offset(cx - torsoW * 0.5f, torsoTop),
            size = Size(torsoW, coatLen),
            cornerRadius = CornerRadius(12f * scale, 12f * scale)
        )
    }

    // Inner shirt / collar V-neck when facing front
    if (facingFront && outfitStyle != "SWEATER") {
        val collarPath = Path().apply {
            moveTo(cx - 7f * scale + sideShift * scale, torsoTop)
            lineTo(cx + 7f * scale + sideShift * scale, torsoTop)
            lineTo(cx + sideShift * scale, torsoTop + 22f * scale)
            close()
        }
        drawPath(collarPath, shirtColor)
    }

    // Subtle coat button accents
    if (facingFront && (outfitStyle == "TRENCH" || outfitStyle == "BLAZER" || outfitStyle == "JACKET")) {
        for (i in 0..2) {
            drawCircle(
                color = Color(0xFFDFC48F),
                radius = 2f * scale,
                center = Offset(cx + sideShift * scale + 3f * scale, torsoTop + (28f + i * 12f) * scale)
            )
        }
    }

    // Neck
    drawRoundRect(
        color = shadeColor(skinColor, 0.92f),
        topLeft = Offset(cx - 5.5f * scale, feetY - 148f * scale),
        size = Size(11f * scale, 14f * scale),
        cornerRadius = CornerRadius(4f * scale, 4f * scale)
    )

    // Head
    val headCenter = Offset(cx, feetY - 163f * scale)
    drawCircle(
        color = skinColor,
        radius = 16.5f * scale,
        center = headCenter
    )

    // Face features when facing front/side
    if (cosY > -0.35f) {
        val faceShift = sinY * 8.5f * scale
        val eyeY = headCenter.y - 1f * scale
        val eyeGap = (5.5f * cosY.coerceAtLeast(0.25f)) * scale
        // Eyes
        drawCircle(eyeColor, 2.2f * scale, Offset(headCenter.x + faceShift - eyeGap, eyeY))
        drawCircle(eyeColor, 2.2f * scale, Offset(headCenter.x + faceShift + eyeGap, eyeY))
        // Subtle smile
        drawArc(
            color = shadeColor(skinColor, 0.62f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(headCenter.x + faceShift - 5f * scale, headCenter.y + 4f * scale),
            size = Size(10f * scale, 5.5f * scale),
            style = Stroke(width = 1.6f * scale)
        )
        // Optional literary round glasses
        if (glassesOn) {
            val gStroke = Stroke(width = 1.5f * scale)
            val gColor = Color(0xFF2B2219)
            drawCircle(gColor, 4.8f * scale, Offset(headCenter.x + faceShift - eyeGap, eyeY), style = gStroke)
            drawCircle(gColor, 4.8f * scale, Offset(headCenter.x + faceShift + eyeGap, eyeY), style = gStroke)
            drawLine(
                gColor,
                Offset(headCenter.x + faceShift - eyeGap + 4.8f * scale, eyeY),
                Offset(headCenter.x + faceShift + eyeGap - 4.8f * scale, eyeY),
                strokeWidth = 1.3f * scale
            )
        }
    }

    // Hair cap & styles
    val hairTop = headCenter.y - 18.5f * scale
    when (hairStyle) {
        "BUN" -> {
            drawCircle(
                color = shadeColor(hairColor, 0.88f),
                radius = 9f * scale,
                center = Offset(headCenter.x - sinY * 10f * scale, hairTop - 1f * scale)
            )
            drawArc(
                color = hairColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headCenter.x - 17.5f * scale, hairTop),
                size = Size(35f * scale, 26f * scale)
            )
        }
        "CURLY" -> {
            for (angleDeg in 160..380 step 28) {
                val rad = angleDeg * PI / 180.0
                drawCircle(
                    color = hairColor,
                    radius = 7.2f * scale,
                    center = Offset(
                        headCenter.x + (cos(rad) * 14.5f).toFloat() * scale,
                        headCenter.y + (sin(rad) * 14.5f).toFloat() * scale
                    )
                )
            }
        }
        else -> {
            drawArc(
                color = hairColor,
                startAngle = 175f,
                sweepAngle = 190f,
                useCenter = true,
                topLeft = Offset(headCenter.x - 18f * scale, hairTop),
                size = Size(36f * scale, 26f * scale)
            )
        }
    }
    // Back full hair coverage when turned away
    if (!facingFront) {
        drawCircle(
            color = hairColor,
            radius = 16.5f * scale,
            center = headCenter
        )
        if (hairStyle == "LONG" || hairStyle == "WAVY") {
            drawRoundRect(
                color = hairColor,
                topLeft = Offset(cx - 17f * scale, headCenter.y - 2f * scale),
                size = Size(34f * scale, 42f * scale),
                cornerRadius = CornerRadius(12f * scale, 12f * scale)
            )
        }
    }
}
