package cc.starrytea.horologium.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import cc.starrytea.horologium.R

private val GoogleFontsProvider =
    GoogleFont.Provider(
        providerAuthority = "com.google.android.gms.fonts",
        providerPackage = "com.google.android.gms",
        certificates = R.array.com_google_android_gms_fonts_certs,
    )

private fun googleFamily(
    name: String,
    vararg weights: FontWeight,
): FontFamily {
    val font = GoogleFont(name)
    return FontFamily(
        weights.map { Font(googleFont = font, fontProvider = GoogleFontsProvider, weight = it) },
    )
}

object MagnoliaFonts {
    val Display =
        FontFamily(
            Font(R.font.fredoka_regular, FontWeight.Normal),
            Font(R.font.fredoka_medium, FontWeight.Medium),
            Font(R.font.fredoka_semibold, FontWeight.SemiBold),
        )
    val Body = googleFamily("Nunito", FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold)
    val Mono =
        FontFamily(
            Font(R.font.monaspace_neon_regular, FontWeight.Normal),
        )
}

object TextSize {
    val xs = 12.sp
    val sm = 14.sp
    val base = 16.sp
    val lg = 20.sp
    val xl = 25.sp
    val x2l = 31.25.sp
    val x3l = 39.06.sp
}

object Leading {
    val heading = 1.2.em
    val body = 1.6.em
    val small = 1.5.em
}

private fun display(
    size: TextUnit,
    weight: FontWeight,
) = TextStyle(
    fontFamily = MagnoliaFonts.Display,
    fontWeight = weight,
    fontSize = size,
    lineHeight = Leading.heading,
)

private fun body(
    size: TextUnit,
    weight: FontWeight,
    leading: TextUnit,
) = TextStyle(
    fontFamily = MagnoliaFonts.Body,
    fontWeight = weight,
    fontSize = size,
    lineHeight = leading,
)

@Immutable
data class MagnoliaType(
    val display3xl: TextStyle = display(TextSize.x3l, FontWeight.SemiBold),
    val display2xl: TextStyle = display(TextSize.x2l, FontWeight.SemiBold),
    val displayXl: TextStyle = display(TextSize.xl, FontWeight.Medium),
    val displayLg: TextStyle = display(TextSize.lg, FontWeight.Medium),
    val body: TextStyle = body(TextSize.base, FontWeight.Normal, Leading.body),
    val bodyStrong: TextStyle = body(TextSize.base, FontWeight.SemiBold, Leading.body),
    val small: TextStyle = body(TextSize.sm, FontWeight.Normal, Leading.small),
    val caption: TextStyle = body(TextSize.xs, FontWeight.Medium, Leading.small),
    val mono: TextStyle =
        TextStyle(
            fontFamily = MagnoliaFonts.Mono,
            fontWeight = FontWeight.Normal,
            fontSize = TextSize.sm,
            lineHeight = Leading.small,
        ),
)
