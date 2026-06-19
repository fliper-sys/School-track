package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ElegantTeal,
    onPrimary = Color(0xFF0C191E),
    primaryContainer = TealAccentMuted,
    onPrimaryContainer = SoftTextWhite,
    secondary = SoftTextGray,
    onSecondary = Color(0xFF0C191E),
    secondaryContainer = DarkSlateMuted,
    onSecondaryContainer = SoftTextWhite,
    background = DarkMidnightTeal,
    onBackground = SoftTextWhite,
    surface = DarkSlateTeal,
    onSurface = SoftTextWhite,
    surfaceVariant = DarkSlateMuted,
    onSurfaceVariant = SoftTextGray,
    outline = Color(0xFF233E4A),
    error = Color(0xFFE57373),
    onError = Color(0xFF0C191E)
)

private val LightColorScheme = lightColorScheme(
    primary = LightTealBrand,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = LightTealContainer,
    onPrimaryContainer = LightOnTealContainer,
    secondary = LightTextMuted,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5ECEB),
    onSecondaryContainer = LightTextDark,
    background = LightCozySageBg,
    onBackground = LightTextDark,
    surface = LightCleanWhite,
    onSurface = LightTextDark,
    surfaceVariant = Color(0xFFE4ECEB),
    onSurfaceVariant = LightTextMuted,
    outline = Color(0xFFCBDCDA),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun MyApplicationTheme(
    themeMode: String = "system",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
