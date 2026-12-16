package com.example.makanyuk.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import com.example.makanyuk.R

private val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

@Composable
private fun sp(@DimenRes id: Int): TextUnit =
    with(LocalDensity.current) { LocalContext.current.resources.getDimension(id).toSp() }

@Composable
fun rememberTipografi(): Typography {
    val displaySmallSize = sp(R.dimen.text_display_small)
    val displaySmallLine = sp(R.dimen.line_display_small)
    val headlineMediumSize = sp(R.dimen.text_headline_medium)
    val headlineMediumLine = sp(R.dimen.line_headline_medium)
    val headlineSmallSize = sp(R.dimen.text_headline_small)
    val headlineSmallLine = sp(R.dimen.line_headline_small)
    val titleLargeSize = sp(R.dimen.text_title_large)
    val titleLargeLine = sp(R.dimen.line_title_large)
    val titleMediumSize = sp(R.dimen.text_title_medium)
    val titleMediumLine = sp(R.dimen.line_title_medium)
    val titleSmallSize = sp(R.dimen.text_title_small)
    val titleSmallLine = sp(R.dimen.line_title_small)
    val bodyLargeSize = sp(R.dimen.text_body_large)
    val bodyLargeLine = sp(R.dimen.line_body_large)
    val bodyMediumSize = sp(R.dimen.text_body_medium)
    val bodyMediumLine = sp(R.dimen.line_body_medium)
    val bodySmallSize = sp(R.dimen.text_body_small)
    val bodySmallLine = sp(R.dimen.line_body_small)
    val labelLargeSize = sp(R.dimen.text_label_large)
    val labelLargeLine = sp(R.dimen.line_label_large)
    val labelMediumSize = sp(R.dimen.text_label_medium)
    val labelMediumLine = sp(R.dimen.line_label_medium)
    val labelSmallSize = sp(R.dimen.text_label_small)
    val labelSmallLine = sp(R.dimen.line_label_small)

    return remember(
        displaySmallSize,
        bodyLargeSize,
        labelSmallSize
    ) {
        Typography(
            displaySmall = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = displaySmallSize,
                lineHeight = displaySmallLine,
                letterSpacing = (-0.03f).em,
                fontFeatureSettings = "tnum"
            ),
            headlineMedium = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = headlineMediumSize,
                lineHeight = headlineMediumLine,
                letterSpacing = (-0.02f).em
            ),
            headlineSmall = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = headlineSmallSize,
                lineHeight = headlineSmallLine,
                letterSpacing = (-0.02f).em
            ),
            titleLarge = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = titleLargeSize,
                lineHeight = titleLargeLine
            ),
            titleMedium = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = titleMediumSize,
                lineHeight = titleMediumLine
            ),
            titleSmall = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = titleSmallSize,
                lineHeight = titleSmallLine
            ),
            bodyLarge = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodyLargeSize,
                lineHeight = bodyLargeLine
            ),
            bodyMedium = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodyMediumSize,
                lineHeight = bodyMediumLine
            ),
            bodySmall = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodySmallSize,
                lineHeight = bodySmallLine
            ),
            labelLarge = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = labelLargeSize,
                lineHeight = labelLargeLine
            ),
            labelMedium = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelMediumSize,
                lineHeight = labelMediumLine
            ),
            labelSmall = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelSmallSize,
                lineHeight = labelSmallLine
            )
        )
    }
}
