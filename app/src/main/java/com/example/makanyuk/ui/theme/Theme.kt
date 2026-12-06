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
    val colorScheme = darkColorScheme(
        background = colorResource(R.color.background),
        surface = colorResource(R.color.surface),
        primary = colorResource(R.color.primary),
        onPrimary = colorResource(R.color.on_primary),
        onBackground = colorResource(R.color.text_primary),
        onSurface = colorResource(R.color.text_primary),
        onSurfaceVariant = colorResource(R.color.text_secondary),
        error = colorResource(R.color.error)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}