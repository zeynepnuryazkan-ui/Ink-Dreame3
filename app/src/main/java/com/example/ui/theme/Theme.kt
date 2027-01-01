package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val InkLightScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = SurfaceWhite,
    primaryContainer = TerracottaSoft,
    onPrimaryContainer = TerracottaDark,
    secondary = MarmaraTeal,
    onSecondary = SurfaceWhite,
    secondaryContainer = MarmaraTealSoft,
    onSecondaryContainer = InkNavy,
    tertiary = BrassGold,
    onTertiary = InkNavyDeep,
    tertiaryContainer = BrassGoldSoft,
    onTertiaryContainer = InkText,
    background = ParchmentLight,
    onBackground = InkText,
    surface = SurfaceWhite,
    onSurface = InkText,
    surfaceVariant = ParchmentWarm,
    onSurfaceVariant = InkMuted,
    outline = ParchmentBorder,
    error = ErrorCrimson,
    onError = SurfaceWhite
)

private val InkShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun InkAndDreamsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = InkLightScheme,
        typography = InkTypography,
        shapes = InkShapes,
        content = content
    )
}
