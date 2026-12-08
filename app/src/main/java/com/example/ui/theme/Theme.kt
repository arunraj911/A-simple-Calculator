package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AppPalette(
    val displayName: String,
    val previewPrimary: Color,
    val previewAccent: Color
) {
    DYNAMIC("Dynamic", CobaltLightPrimary, CobaltLightSecondary),
    COBALT("Cobalt", CobaltLightPrimary, CobaltLightSecondary),
    EMERALD("Emerald", EmeraldLightPrimary, EmeraldLightSecondary),
    CLAY("Terracotta", ClayLightPrimary, ClayLightSecondary),
    ROSE("Rose", RoseLightPrimary, RoseLightSecondary),
    MONOCHROME("Mono Ink", MonoLightPrimary, MonoLightSecondary)
}

enum class KeypadShape(val label: String) {
    PILL("Pill"),
    SQUIRCLE("Squircle"),
    CIRCLE("Circle")
}

data class ThemeConfig(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val palette: AppPalette = AppPalette.COBALT,
    val keyShape: KeypadShape = KeypadShape.SQUIRCLE,
    val hapticsEnabled: Boolean = true
)

@Composable
fun CalqTheme(
    themeConfig: ThemeConfig = ThemeConfig(),
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeConfig.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = resolveColorScheme(
        palette = themeConfig.palette,
        darkTheme = darkTheme
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CalqTypography,
        content = content
    )
}

@Composable
private fun resolveColorScheme(palette: AppPalette, darkTheme: Boolean): ColorScheme {
    if (palette == AppPalette.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }

    val effectivePalette = if (palette == AppPalette.DYNAMIC) AppPalette.COBALT else palette

    return when (effectivePalette) {
        AppPalette.COBALT, AppPalette.DYNAMIC -> if (darkTheme) {
            darkColorScheme(
                primary = CobaltDarkPrimary,
                onPrimary = CobaltDarkOnPrimary,
                primaryContainer = CobaltDarkPrimaryContainer,
                onPrimaryContainer = CobaltDarkOnPrimaryContainer,
                secondary = CobaltDarkSecondary,
                onSecondary = CobaltDarkOnSecondary,
                secondaryContainer = CobaltDarkSecondaryContainer,
                onSecondaryContainer = CobaltDarkOnSecondaryContainer,
                background = CobaltDarkBackground,
                surface = CobaltDarkSurface,
                surfaceVariant = CobaltDarkSurfaceVariant,
                surfaceContainerLow = Color(0xFF0F172A),
                surfaceContainer = Color(0xFF172033),
                surfaceContainerHigh = Color(0xFF1E293B)
            )
        } else {
            lightColorScheme(
                primary = CobaltLightPrimary,
                onPrimary = CobaltLightOnPrimary,
                primaryContainer = CobaltLightPrimaryContainer,
                onPrimaryContainer = CobaltLightOnPrimaryContainer,
                secondary = CobaltLightSecondary,
                onSecondary = CobaltLightOnSecondary,
                secondaryContainer = CobaltLightSecondaryContainer,
                onSecondaryContainer = CobaltLightOnSecondaryContainer,
                background = CobaltLightBackground,
                surface = CobaltLightSurface,
                surfaceVariant = CobaltLightSurfaceVariant,
                surfaceContainerLow = Color(0xFFF1F5F9),
                surfaceContainer = Color(0xFFE9EFF6),
                surfaceContainerHigh = Color(0xFFE2E8F0)
            )
        }

        AppPalette.EMERALD -> if (darkTheme) {
            darkColorScheme(
                primary = EmeraldDarkPrimary,
                onPrimary = Color(0xFF042F2E),
                primaryContainer = EmeraldDarkPrimaryContainer,
                onPrimaryContainer = EmeraldDarkOnPrimaryContainer,
                secondary = EmeraldDarkSecondary,
                onSecondary = Color(0xFF451A03),
                secondaryContainer = EmeraldDarkSecondaryContainer,
                onSecondaryContainer = EmeraldDarkOnSecondaryContainer,
                background = EmeraldDarkBackground,
                surface = EmeraldDarkSurface,
                surfaceVariant = EmeraldDarkSurfaceVariant,
                surfaceContainerLow = Color(0xFF0B1917),
                surfaceContainer = Color(0xFF112623),
                surfaceContainerHigh = Color(0xFF18332F)
            )
        } else {
            lightColorScheme(
                primary = EmeraldLightPrimary,
                onPrimary = Color.White,
                primaryContainer = EmeraldLightPrimaryContainer,
                onPrimaryContainer = EmeraldLightOnPrimaryContainer,
                secondary = EmeraldLightSecondary,
                onSecondary = Color.White,
                secondaryContainer = EmeraldLightSecondaryContainer,
                onSecondaryContainer = EmeraldLightOnSecondaryContainer,
                background = EmeraldLightBackground,
                surface = EmeraldLightSurface,
                surfaceVariant = EmeraldLightSurfaceVariant,
                surfaceContainerLow = Color(0xFFECF7F4),
                surfaceContainer = Color(0xFFE3F2EE),
                surfaceContainerHigh = Color(0xFFDCEEE9)
            )
        }

        AppPalette.CLAY -> if (darkTheme) {
            darkColorScheme(
                primary = ClayDarkPrimary,
                onPrimary = Color(0xFF431407),
                primaryContainer = ClayDarkPrimaryContainer,
                onPrimaryContainer = ClayDarkOnPrimaryContainer,
                secondary = ClayDarkSecondary,
                onSecondary = Color(0xFF2E1065),
                secondaryContainer = ClayDarkSecondaryContainer,
                onSecondaryContainer = ClayDarkOnSecondaryContainer,
                background = ClayDarkBackground,
                surface = ClayDarkSurface,
                surfaceVariant = ClayDarkSurfaceVariant,
                surfaceContainerLow = Color(0xFF1A110C),
                surfaceContainer = Color(0xFF261912),
                surfaceContainerHigh = Color(0xFF2F2017)
            )
        } else {
            lightColorScheme(
                primary = ClayLightPrimary,
                onPrimary = Color.White,
                primaryContainer = ClayLightPrimaryContainer,
                onPrimaryContainer = ClayLightOnPrimaryContainer,
                secondary = ClayLightSecondary,
                onSecondary = Color.White,
                secondaryContainer = ClayLightSecondaryContainer,
                onSecondaryContainer = ClayLightOnSecondaryContainer,
                background = ClayLightBackground,
                surface = ClayLightSurface,
                surfaceVariant = ClayLightSurfaceVariant,
                surfaceContainerLow = Color(0xFFFAF2EB),
                surfaceContainer = Color(0xFFF6EBE1),
                surfaceContainerHigh = Color(0xFFF5E6DA)
            )
        }

        AppPalette.ROSE -> if (darkTheme) {
            darkColorScheme(
                primary = RoseDarkPrimary,
                onPrimary = Color(0xFF4C0519),
                primaryContainer = RoseDarkPrimaryContainer,
                onPrimaryContainer = RoseDarkOnPrimaryContainer,
                secondary = RoseDarkSecondary,
                onSecondary = Color(0xFF0F172A),
                secondaryContainer = RoseDarkSecondaryContainer,
                onSecondaryContainer = RoseDarkOnSecondaryContainer,
                background = RoseDarkBackground,
                surface = RoseDarkSurface,
                surfaceVariant = RoseDarkSurfaceVariant,
                surfaceContainerLow = Color(0xFF1A0C11),
                surfaceContainer = Color(0xFF26131A),
                surfaceContainerHigh = Color(0xFF311922)
            )
        } else {
            lightColorScheme(
                primary = RoseLightPrimary,
                onPrimary = Color.White,
                primaryContainer = RoseLightPrimaryContainer,
                onPrimaryContainer = RoseLightOnPrimaryContainer,
                secondary = RoseLightSecondary,
                onSecondary = Color.White,
                secondaryContainer = RoseLightSecondaryContainer,
                onSecondaryContainer = RoseLightOnSecondaryContainer,
                background = RoseLightBackground,
                surface = RoseLightSurface,
                surfaceVariant = RoseLightSurfaceVariant,
                surfaceContainerLow = Color(0xFFFDF0F2),
                surfaceContainer = Color(0xFFF9E6EA),
                surfaceContainerHigh = Color(0xFFF6E1E5)
            )
        }

        AppPalette.MONOCHROME -> if (darkTheme) {
            darkColorScheme(
                primary = MonoDarkPrimary,
                onPrimary = MonoDarkOnPrimary,
                primaryContainer = MonoDarkPrimaryContainer,
                onPrimaryContainer = MonoDarkOnPrimaryContainer,
                secondary = MonoDarkSecondary,
                onSecondary = Color(0xFF09090B),
                secondaryContainer = MonoDarkSecondaryContainer,
                onSecondaryContainer = MonoDarkOnSecondaryContainer,
                background = MonoDarkBackground,
                surface = MonoDarkSurface,
                surfaceVariant = MonoDarkSurfaceVariant,
                surfaceContainerLow = Color(0xFF121215),
                surfaceContainer = Color(0xFF1A1A1E),
                surfaceContainerHigh = Color(0xFF27272A)
            )
        } else {
            lightColorScheme(
                primary = MonoLightPrimary,
                onPrimary = Color.White,
                primaryContainer = MonoLightPrimaryContainer,
                onPrimaryContainer = MonoLightOnPrimaryContainer,
                secondary = MonoLightSecondary,
                onSecondary = Color.White,
                secondaryContainer = MonoLightSecondaryContainer,
                onSecondaryContainer = MonoLightOnSecondaryContainer,
                background = MonoLightBackground,
                surface = MonoLightSurface,
                surfaceVariant = MonoLightSurfaceVariant,
                surfaceContainerLow = Color(0xFFF4F4F5),
                surfaceContainer = Color(0xFFECEEEF),
                surfaceContainerHigh = Color(0xFFE5E7EB)
            )
        }
    }
}
