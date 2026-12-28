package com.bschorno.remind_me.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.bschorno.remind_me.R

// Chivo and Chivo Mono (SIL OFL 1.1, see assets/licenses/OFL-Chivo.txt) are bundled as variable
// fonts. The weight axis applies on API 26+; older devices draw the default instance.
@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

/** Headings and reading text. */
val Chivo = FontFamily(
    variableFont(R.font.chivo, FontWeight.Normal),
    variableFont(R.font.chivo, FontWeight.Medium),
    variableFont(R.font.chivo, FontWeight.SemiBold),
    variableFont(R.font.chivo, FontWeight.Bold)
)

/** Numbers, units, timestamps, IDs and small labels. */
val ChivoMono = FontFamily(
    variableFont(R.font.chivo_mono, FontWeight.Normal),
    variableFont(R.font.chivo_mono, FontWeight.Medium)
)

// Digits are tabular everywhere so they line up.
private const val TABULAR = "tnum"

/** The Personal Style type scale (tokens.json, "type"). */
object PsType {
    /** At most once per screen: onboarding, empty states. */
    val display = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 48.sp,
        letterSpacing = (-0.03).em, fontFeatureSettings = TABULAR
    )

    /** Page title. */
    val title1 = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp,
        letterSpacing = (-0.02).em, fontFeatureSettings = TABULAR
    )

    /** Section heading inside a page. */
    val title2 = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp,
        letterSpacing = (-0.01).em, fontFeatureSettings = TABULAR
    )

    /** Card titles, dialog titles, list group headers. */
    val title3 = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp,
        letterSpacing = (-0.005).em, fontFeatureSettings = TABULAR
    )

    /** Reading text and input values. */
    val body = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp,
        letterSpacing = 0.sp, fontFeatureSettings = TABULAR
    )

    /** Everything you click: buttons, tabs, field labels, menu items. */
    val label = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp,
        letterSpacing = 0.sp, fontFeatureSettings = TABULAR
    )

    /** Descriptions, hints, secondary lines in lists. */
    val small = TextStyle(
        fontFamily = Chivo, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp,
        letterSpacing = 0.sp, fontFeatureSettings = TABULAR
    )

    /** Mono, set in uppercase: overlines, badges, timestamps. Never for text needed to act. */
    val caption = TextStyle(
        fontFamily = ChivoMono, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp,
        letterSpacing = 0.06.em, fontFeatureSettings = TABULAR
    )

    /** Inline code, keys and IDs. */
    val code = TextStyle(
        fontFamily = ChivoMono, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp,
        letterSpacing = 0.sp, fontFeatureSettings = TABULAR
    )

    /** Numbers people compare: dates, durations, counts. */
    val data = TextStyle(
        fontFamily = ChivoMono, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp,
        letterSpacing = 0.sp, fontFeatureSettings = TABULAR
    )

    /** The one big number on a stat tile. */
    val metric = TextStyle(
        fontFamily = ChivoMono, fontWeight = FontWeight.Medium, fontSize = 32.sp, lineHeight = 36.sp,
        letterSpacing = (-0.02).em, fontFeatureSettings = TABULAR
    )
}

// Material components read these roles; each maps onto a Personal Style token.
val Typography = Typography(
    displayLarge = PsType.display,
    displayMedium = PsType.display,
    displaySmall = PsType.display,
    headlineLarge = PsType.title1,
    headlineMedium = PsType.title1,
    headlineSmall = PsType.title2,
    titleLarge = PsType.title3,
    titleMedium = PsType.title3,
    titleSmall = PsType.label,
    bodyLarge = PsType.body,
    bodyMedium = PsType.small,
    bodySmall = PsType.small,
    labelLarge = PsType.label,
    labelMedium = PsType.caption,
    labelSmall = PsType.caption
)
