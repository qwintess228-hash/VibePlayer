package com.vibeplayer.app.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vibeplayer.app.data.AppSettings
import com.vibeplayer.app.data.THEME_AMOLED
import com.vibeplayer.app.data.THEME_DARK
import com.vibeplayer.app.data.THEME_LIGHT

private fun accentScheme(accent: Color, dark: Boolean): ColorScheme {
    val onAccent = if (accent.luminance() > 0.5f) Color.Black else Color.White
    val secondary = lerp(accent, Color.Gray, 0.5f)
    val tertiary = lerp(accent, Color(0xFFFF4081), 0.5f)
    return if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = lerp(accent, Color.Black, 0.6f),
            onPrimaryContainer = Color.White,
            secondary = secondary,
            tertiary = tertiary
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = lerp(accent, Color.White, 0.8f),
            onPrimaryContainer = Color.Black,
            secondary = secondary,
            tertiary = tertiary
        )
    }
}

@Composable
fun VibeTheme(s: AppSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (s.theme) {
        THEME_LIGHT -> false
        THEME_DARK, THEME_AMOLED -> true
        else -> systemDark
    }
    val ctx = LocalContext.current
    var scheme: ColorScheme =
        if (s.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        } else {
            accentScheme(Color(s.accent), dark)
        }

    if (s.theme == THEME_AMOLED) {
        scheme = scheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF121212),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF050505),
            surfaceContainer = Color(0xFF0C0C0C),
            surfaceContainerHigh = Color(0xFF141414),
            surfaceContainerHighest = Color(0xFF1C1C1C)
        )
    }
    val r = s.radius
    val shapes = Shapes(
        extraSmall = RoundedCornerShape((r / 3).dp),
        small = RoundedCornerShape((r / 2).dp),
        medium = RoundedCornerShape(r.dp),
        large = RoundedCornerShape((r * 5 / 4).dp),
        extraLarge = RoundedCornerShape((r * 3 / 2).dp)
    )
    MaterialTheme(colorScheme = scheme, shapes = shapes, content = content)
}
