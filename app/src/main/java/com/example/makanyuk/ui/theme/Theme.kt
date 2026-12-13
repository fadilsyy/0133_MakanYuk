package com.example.makanyuk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.makanyuk.R

@Composable
fun MakanYukTheme(
    content: @Composable () -> Unit
) {
    val surfaceSolid = colorResource(R.color.surface_solid)
    val textPrimary = colorResource(R.color.text_primary)
    val primary = colorResource(R.color.primary)

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = colorResource(R.color.on_primary),
        primaryContainer = colorResource(R.color.primary_container),
        onPrimaryContainer = colorResource(R.color.on_primary_container),
        secondary = colorResource(R.color.secondary),
        onSecondary = colorResource(R.color.on_secondary),
        secondaryContainer = colorResource(R.color.secondary_container),
        onSecondaryContainer = colorResource(R.color.on_secondary_container),
        tertiary = colorResource(R.color.action),
        onTertiary = colorResource(R.color.on_action),
        tertiaryContainer = colorResource(R.color.action_container),
        onTertiaryContainer = colorResource(R.color.on_action_container),
        error = colorResource(R.color.error),
        onError = colorResource(R.color.on_error),
        errorContainer = colorResource(R.color.error_container),
        onErrorContainer = colorResource(R.color.on_error_container),
        background = colorResource(R.color.background),
        onBackground = textPrimary,
        surface = surfaceSolid,
        onSurface = textPrimary,
        surfaceVariant = surfaceSolid,
        onSurfaceVariant = colorResource(R.color.text_secondary),
        surfaceTint = colorResource(R.color.transparent),
        inverseSurface = surfaceSolid,
        inverseOnSurface = textPrimary,
        inversePrimary = primary,
        outline = colorResource(R.color.outline_strong),
        outlineVariant = colorResource(R.color.outline),
        scrim = colorResource(R.color.scrim),
        surfaceBright = surfaceSolid,
        surfaceDim = surfaceSolid,
        surfaceContainer = surfaceSolid,
        surfaceContainerHigh = surfaceSolid,
        surfaceContainerHighest = surfaceSolid,
        surfaceContainerLow = surfaceSolid,
        surfaceContainerLowest = surfaceSolid
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = rememberTipografi(),
        content = content
    )
}
