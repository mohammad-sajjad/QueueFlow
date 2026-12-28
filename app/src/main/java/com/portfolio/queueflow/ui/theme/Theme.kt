package com.portfolio.queueflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueContainer,
    onPrimaryContainer = OnBrandBlueDark,
    secondary = SuccessLight,
    onSecondary = Color.White,
    secondaryContainer = SuccessContainerLight,
    onSecondaryContainer = SuccessLight,
    background = BackgroundLight,
    onBackground = TextLight,
    surface = SurfaceLight,
    onSurface = TextLight,
    surfaceVariant = BrandBlueContainer,
    onSurfaceVariant = TextMutedLight,
    outline = BorderLight,
    error = ErrorLight,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = BrandBlueDark,
    onPrimary = OnBrandBlueDark,
    primaryContainer = BrandBlueContainerDark,
    onPrimaryContainer = BrandBlueDark,
    secondary = SuccessDark,
    onSecondary = SuccessContainerDark,
    secondaryContainer = SuccessContainerDark,
    onSecondaryContainer = SuccessDark,
    background = BackgroundDark,
    onBackground = TextDark,
    surface = SurfaceDark,
    onSurface = TextDark,
    surfaceVariant = BrandBlueContainerDark,
    onSurfaceVariant = TextMutedDark,
    outline = BorderDark,
    error = ErrorDark,
    onError = Color(0xFF601410),
)

object ThemeSettings {
    val dark = mutableStateOf(false)
}

@Composable
fun QueueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (ThemeSettings.dark.value) DarkColors else LightColors,
        typography = QueueFlowTypography,
        content = content,
    )
}
