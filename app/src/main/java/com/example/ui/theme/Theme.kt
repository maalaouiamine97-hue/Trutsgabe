package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TrustGabeColorScheme =
  darkColorScheme(
    primary = GabeGold,
    onPrimary = InkDeep,
    primaryContainer = InkSurfaceHigh,
    onPrimaryContainer = GabeGold,
    secondary = PortalMint,
    onSecondary = InkDeep,
    secondaryContainer = InkSurface,
    onSecondaryContainer = PortalMint,
    tertiary = HazardRed,
    onTertiary = ChalkWhite,
    background = InkDeep,
    onBackground = ChalkWhite,
    surface = InkDark,
    onSurface = ChalkWhite,
    surfaceVariant = InkSurface,
    onSurfaceVariant = ChalkMuted,
    outline = InkOutline,
    error = HazardRed,
    onError = ChalkWhite,
  )

private val TrustGabeShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun TrustGabeTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = TrustGabeColorScheme,
    typography = TrustGabeTypography,
    shapes = TrustGabeShapes,
    content = content,
  )
}
