/*
 * Google Sans Flex type scale, after the ii-tools design language.
 * The bundled font is © Google LLC, licensed under the SIL Open Font License 1.1
 * (see assets/OFL-GoogleSansFlex.txt).
 */

package com.tachibana.downloader.ui.compose.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.tachibana.downloader.R

private val families = HashMap<String, FontFamily>()

/** The face at one point of its variable axes; each point is built once. */
fun flex(weight: Int, width: Float = 100f, round: Float = 100f, slant: Float = 0f): FontFamily =
    synchronized(families) {
        families.getOrPut("$weight/$width/$round/$slant") {
            FontFamily(
                Font(
                    R.font.google_sans_flex,
                    weight = FontWeight(weight.coerceIn(1, 1000)),
                    variationSettings = FontVariation.Settings(
                        FontVariation.weight(weight),
                        FontVariation.width(width),
                        FontVariation.Setting("ROND", round),
                        FontVariation.slant(slant),
                    ),
                ),
            )
        }
    }

/** Extra styles beyond the M3 scale, used for heroes and section labels. */
object NaviType {
    private val tight = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both)

    /** The one number of a screen: tall, condensed, rounded. */
    fun digits(size: TextUnit) = TextStyle(
        fontFamily = flex(760, width = 40f),
        fontSize = size,
        lineHeight = size * 0.96f,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = "tnum",
        lineHeightStyle = tight,
    )

    /** Page titles and hero names: wide and bold. */
    fun xwide(size: TextUnit) = TextStyle(
        fontFamily = flex(840, width = 151f),
        fontSize = size,
        lineHeight = size * 1.1f,
        letterSpacing = (-0.02).em,
    )

    /** Card titles in the rounded title face. */
    fun wide(size: TextUnit) = TextStyle(
        fontFamily = flex(720, width = 125f),
        fontSize = size,
        lineHeight = size * 1.18f,
        letterSpacing = (-0.01).em,
    )

    /** A small bold caption over a value, in capitals. */
    val caption = TextStyle(
        fontFamily = flex(700, width = 112f),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.06.em,
    )
}

private val body = flex(400)
private val medium = flex(500)
private val title = flex(650)
private val heading = flex(700)

val NaviTypography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = heading),
        displayMedium = t.displayMedium.copy(fontFamily = heading),
        displaySmall = t.displaySmall.copy(fontFamily = heading),
        headlineLarge = t.headlineLarge.copy(fontFamily = title),
        headlineMedium = t.headlineMedium.copy(fontFamily = title),
        headlineSmall = t.headlineSmall.copy(fontFamily = title),
        titleLarge = t.titleLarge.copy(fontFamily = title),
        titleMedium = t.titleMedium.copy(fontFamily = title),
        titleSmall = t.titleSmall.copy(fontFamily = title),
        bodyLarge = t.bodyLarge.copy(fontFamily = body),
        bodyMedium = t.bodyMedium.copy(fontFamily = body),
        bodySmall = t.bodySmall.copy(fontFamily = body),
        labelLarge = t.labelLarge.copy(fontFamily = medium),
        labelMedium = t.labelMedium.copy(fontFamily = medium),
        labelSmall = t.labelSmall.copy(fontFamily = medium),
    )
}
