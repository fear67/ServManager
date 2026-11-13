package com.example.servmanager.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class ExtendedColors(
    val textBrand: Color,
    val bgField: Color,
    val borderCard: Color,
    val bgSuccess: Color,
    val textSuccess: Color,
    val bgError: Color,
    val textError: Color,
    val bgWarning: Color,
    val textWarning: Color,
    val bgNeutral: Color,
    val textNeutral: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        textBrand = Color.Unspecified,
        bgField = Color.Unspecified,
        borderCard = Color.Unspecified,
        bgSuccess = Color.Unspecified,
        textSuccess = Color.Unspecified,
        bgError = Color.Unspecified,
        textError = Color.Unspecified,
        bgWarning = Color.Unspecified,
        textWarning = Color.Unspecified,
        bgNeutral = Color.Unspecified,
        textNeutral = Color.Unspecified
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Color.White,
    onBackground = DarkTextMain,
    onSurface = DarkTextMain,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorderCard
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = Color.White,
    onBackground = LightTextMain,
    onSurface = LightTextMain,
    onSurfaceVariant = LightTextMuted,
    outline = LightBorderCard
)

private val DarkExtendedColors = ExtendedColors(
    textBrand = DarkTextBrand,
    bgField = DarkBgField,
    borderCard = DarkBorderCard,
    bgSuccess = DarkBgSuccess,
    textSuccess = DarkTextSuccess,
    bgError = DarkBgError,
    textError = DarkTextError,
    bgWarning = DarkBgWarning,
    textWarning = DarkTextWarning,
    bgNeutral = DarkBgNeutral,
    textNeutral = DarkTextNeutral
)

private val LightExtendedColors = ExtendedColors(
    textBrand = LightTextBrand,
    bgField = LightBgField,
    borderCard = LightBorderCard,
    bgSuccess = LightBgSuccess,
    textSuccess = LightTextSuccess,
    bgError = LightBgError,
    textError = LightTextError,
    bgWarning = LightBgWarning,
    textWarning = LightTextWarning,
    bgNeutral = LightBgNeutral,
    textNeutral = LightTextNeutral
)

@Composable
fun ServManagerTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object ServManagerTheme {
    val colors: ExtendedColors
        @Composable
        get() = LocalExtendedColors.current
}