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

private val KathaLightColorScheme = lightColorScheme(
    primary = BrandCoral,
    onPrimary = Color.White,
    primaryContainer = BrandCoralSoft,
    onPrimaryContainer = BrandCoralPressed,
    secondary = BrandIndigo,
    onSecondary = Color.White,
    secondaryContainer = BrandIndigoSoft,
    onSecondaryContainer = BrandIndigoDeep,
    tertiary = AmberGold,
    onTertiary = Color.White,
    background = CanvasWhite,
    onBackground = TextPrimary,
    surface = CanvasWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSoft,
    onSurfaceVariant = TextSecondary,
    outline = CardBorderSoft,
    outlineVariant = SurfaceMuted
)

private val KathaDarkColorScheme = darkColorScheme(
    primary = BrandCoral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3E2118),
    onPrimaryContainer = BrandCoralTint,
    secondary = BrandIndigo,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2B2848),
    onSecondaryContainer = BrandIndigoSoft,
    tertiary = AmberGold,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF343848),
    outlineVariant = Color(0xFF282B38)
)

val KathaBoxShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun KathaBoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KathaDarkColorScheme else KathaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KathaBoxTypography,
        shapes = KathaBoxShapes,
        content = content
    )
}
