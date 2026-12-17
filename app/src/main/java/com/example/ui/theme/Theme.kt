package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BujjiLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftContainerMint,
    onPrimaryContainer = Color(0xFF063B36),
    secondary = MintSecondary,
    onSecondary = Color.White,
    secondaryContainer = SoftContainerMint,
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = PastelBlueTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SoftContainerBlue,
    onTertiaryContainer = Color(0xFF1E3A8A),
    background = WarmWhiteBackground,
    onBackground = TextPrimaryLight,
    surface = SoftCreamSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    outlineVariant = Color(0xFFE5ECEB),
    error = StatusAlert,
    onError = Color.White,
    errorContainer = StatusAlertBgLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val BujjiDarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = DarkOnTeal,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = DarkMintSecondary,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF0D4236),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = DarkBlueTertiary,
    onTertiary = Color(0xFF0F2547),
    tertiaryContainer = DarkBlueContainer,
    onTertiaryContainer = Color(0xFFDBEAFE),
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1F353A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = StatusAlertBgDark,
    onErrorContainer = Color(0xFFFEE2E2)
)

val BujjiShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun BujjiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BujjiDarkColorScheme else BujjiLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BujjiTypography,
        shapes = BujjiShapes,
        content = content
    )
}
