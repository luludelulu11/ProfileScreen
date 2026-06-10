package com.example.profilescreen.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary               = TealPrimary,
    onPrimary             = TealOnPrimary,
    primaryContainer      = TealPrimaryContainer,
    onPrimaryContainer    = TealOnPrimaryContainer,
    secondary             = TealSecondary,
    onSecondary           = TealOnSecondary,
    secondaryContainer    = TealSecondaryContainer,
    onSecondaryContainer  = TealOnSecondaryContainer,
    tertiary              = TealTertiary,
    onTertiary            = TealOnTertiary,
    tertiaryContainer     = TealTertiaryContainer,
    onTertiaryContainer   = TealOnTertiaryContainer,
    error                 = TealError,
    onError               = TealOnError,
    errorContainer        = TealErrorContainer,
    onErrorContainer      = TealOnErrorContainer,
    background            = TealBackground,
    onBackground          = TealOnBackground,
    surface               = TealSurface,
    onSurface             = TealOnSurface,
    surfaceVariant        = TealSurfaceVariant,
    onSurfaceVariant      = TealOnSurfaceVariant,
    outline               = TealOutline,
    outlineVariant        = TealOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary               = TealPrimaryDark,
    onPrimary             = TealOnPrimaryDark,
    primaryContainer      = TealPrimaryContainerDark,
    onPrimaryContainer    = TealOnPrimaryContainerDark,
    secondary             = TealSecondaryDark,
    onSecondary           = TealOnSecondaryDark,
    secondaryContainer    = TealSecondaryContainerDark,
    onSecondaryContainer  = TealOnSecondaryContainerDark,
    tertiary              = TealTertiaryDark,
    onTertiary            = TealOnTertiaryDark,
    tertiaryContainer     = TealTertiaryContainerDark,
    onTertiaryContainer   = TealOnTertiaryContainerDark,
    error                 = TealErrorDark,
    onError               = TealOnErrorDark,
    errorContainer        = TealErrorContainerDark,
    onErrorContainer      = TealOnErrorContainerDark,
    background            = TealBackgroundDark,
    onBackground          = TealOnBackgroundDark,
    surface               = TealSurfaceDark,
    onSurface             = TealOnSurfaceDark,
    surfaceVariant        = TealSurfaceVariantDark,
    onSurfaceVariant      = TealOnSurfaceVariantDark,
    outline               = TealOutlineDark,
    outlineVariant        = TealOutlineVariantDark,
)

@Composable
fun ProfileScreenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disabled to prioritize the Teal palette
    content: @Composable () -> Unit
) {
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