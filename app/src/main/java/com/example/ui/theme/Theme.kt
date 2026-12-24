package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = SoftGlowRose,
    onPrimary = DarkWine,
    primaryContainer = VelvetRoseContainer,
    onPrimaryContainer = PetalBlush,
    secondary = LuminousGold,
    onSecondary = DarkBronze,
    secondaryContainer = VelvetGoldContainer,
    onSecondaryContainer = GoldParchment,
    tertiary = SoftTwilightPlum,
    onTertiary = DarkPlum,
    tertiaryContainer = VelvetPlumContainer,
    onTertiaryContainer = SoftLavender,
    background = VelvetBackground,
    onBackground = IvoryText,
    surface = VelvetSurface,
    onSurface = IvoryText,
    surfaceVariant = VelvetContainerHigh,
    onSurfaceVariant = RoseMutedText,
    surfaceContainerLowest = VelvetBackground,
    surfaceContainerLow = VelvetContainerLow,
    surfaceContainer = VelvetContainer,
    surfaceContainerHigh = VelvetContainerHigh,
    surfaceContainerHighest = VelvetContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = SoftErrorContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = BurgundyRose,
    onPrimary = Color.White,
    primaryContainer = PetalBlush,
    onPrimaryContainer = DeepWine,
    secondary = ChampagneGold,
    onSecondary = Color.White,
    secondaryContainer = GoldParchment,
    onSecondaryContainer = DeepAmber,
    tertiary = DustyPlum,
    onTertiary = Color.White,
    tertiaryContainer = SoftLavender,
    onTertiaryContainer = DeepPlumInk,
    background = CreamLinen,
    onBackground = EspressoPlum,
    surface = PureIvory,
    onSurface = EspressoPlum,
    surfaceVariant = ChampagneMist,
    onSurfaceVariant = WarmTaupe,
    surfaceContainerLowest = PureIvory,
    surfaceContainerLow = BlushSilkLow,
    surfaceContainer = BlushSilk,
    surfaceContainerHigh = BlushSilkHigh,
    surfaceContainerHighest = BlushSilkHighest,
    outline = RoseOutline,
    outlineVariant = RoseOutlineVariant,
    error = CrimsonError,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = OnSoftErrorContainer,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun BizimHikayeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
