package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val KholoudDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF231D4E),
    onPrimaryContainer = ElectricVioletSoft,
    secondary = NeonCyan,
    onSecondary = Color(0xFF041C24),
    secondaryContainer = Color(0xFF0D2D38),
    onSecondaryContainer = NeonCyan,
    tertiary = EmeraldSuccess,
    onTertiary = Color(0xFF042018),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldSuccess,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = Color(0xFF273156),
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderSubtle,
    error = CoralError,
    onError = Color(0xFF2C0811),
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val KholoudShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun KholoudSaveTheme(
    content: @Composable () -> Unit
) {
    // تطبيق الاتجاه من اليمين إلى اليسار (RTL) لجميع واجهات التطبيق العربية
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = KholoudDarkColorScheme,
            typography = KholoudTypography,
            shapes = KholoudShapes,
            content = content
        )
    }
}
