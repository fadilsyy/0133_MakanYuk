package com.example.makanyuk.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.makanyuk.R

object WarnaMakanYuk {
    val backgroundEnd: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.background_end)

    val surfaceSolid: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.surface_solid)

    val glassSurface: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glass_surface)

    val glassSurfaceStrong: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glass_surface_strong)

    val glassBorder: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glass_border)

    val glassBorderHighlight: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glass_border_highlight)

    val glassField: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glass_field)

    val fluteLine: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.flute_line)

    val fluteShade: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.flute_shade)

    val glowPrimary: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glow_primary)

    val glowSecondary: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.glow_secondary)

    val divider: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.divider)

    val transparent: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.transparent)

    val primaryText: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.primary_text)

    val secondaryText: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.secondary_text)

    val errorText: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.error_text)

    val statusSuccess: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_success)

    val statusPending: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_pending)

    val statusError: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.status_error)

    val stateDisabledContent: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.state_disabled_content)

    val stateDisabledContainer: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.state_disabled_container)

    val stateReadonlyContainer: Color
        @Composable @ReadOnlyComposable get() = colorResource(R.color.state_readonly_container)
}
