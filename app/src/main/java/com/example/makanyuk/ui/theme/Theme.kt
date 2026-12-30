package com.example.makanyuk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.res.colorResource
import com.example.makanyuk.R

val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun MakanYukTheme(
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val background = colorResource(R.color.background)
    val surfaceContainerLowest = colorResource(R.color.surface_container_lowest)
    val surfaceContainer = colorResource(R.color.surface_container)
    val surfaceContainerHigh = colorResource(R.color.surface_container_high)
    val textPrimary = colorResource(R.color.text_primary)
    val primary = colorResource(R.color.primary)

    val colorScheme = lightColorScheme(
        primary = primary,
        onPrimary = colorResource(R.color.on_primary),
        primaryContainer = colorResource(R.color.primary_container),
        onPrimaryContainer = colorResource(R.color.on_primary_container),
        secondary = colorResource(R.color.secondary),
        onSecondary = colorResource(R.color.on_secondary),
        secondaryContainer = colorResource(R.color.secondary_container),
        onSecondaryContainer = colorResource(R.color.on_secondary_container),
        tertiary = colorResource(R.color.tertiary),
        onTertiary = colorResource(R.color.on_tertiary),
        tertiaryContainer = colorResource(R.color.tertiary_container),
        onTertiaryContainer = colorResource(R.color.on_tertiary_container),
        error = colorResource(R.color.error),
        onError = colorResource(R.color.on_error),
        errorContainer = colorResource(R.color.error_container),
        onErrorContainer = colorResource(R.color.on_error_container),
        background = background,
        onBackground = textPrimary,
        surface = background,
        onSurface = textPrimary,
        surfaceVariant = surfaceContainer,
        onSurfaceVariant = colorResource(R.color.text_secondary),
        surfaceTint = colorResource(R.color.transparent),
        inverseSurface = colorResource(R.color.inverse_surface),
        inverseOnSurface = colorResource(R.color.inverse_on_surface),
        inversePrimary = colorResource(R.color.inverse_primary),
        outline = colorResource(R.color.outline_strong),
        outlineVariant = colorResource(R.color.outline),
        scrim = colorResource(R.color.scrim),
        surfaceBright = surfaceContainerLowest,
        surfaceDim = surfaceContainerHigh,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = colorResource(R.color.surface_container_highest),
        surfaceContainerLow = colorResource(R.color.surface_container_low),
        surfaceContainerLowest = surfaceContainerLowest
    )

    CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = rememberTipografi(),
            content = content
        )
    }
}
