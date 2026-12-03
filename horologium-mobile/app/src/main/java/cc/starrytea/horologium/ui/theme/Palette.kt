package cc.starrytea.horologium.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

object Hues {
    val Strawberry = Color(0xFFCF8282)
    val Orange = Color(0xFFD4A266)
    val Lemon = Color(0xFFE3CD7F)
    val Leaf = Color(0xFF9CCC96)
    val Mint = Color(0xFF99CFAC)
    val Sky = Color(0xFF90CDDE)
    val Blueberry = Color(0xFF9BB0DE)
    val Grape = Color(0xFF9B98D6)
    val Plum = Color(0xFFAA99D1)
    val Lavender = Color(0xFFCCA3D6)
    val Lilac = Color(0xFFDBB4D3)
    val Pink = Color(0xFFEDB7CA)
}

@Immutable
data class Neutrals(
    val foam: Color,
    val cream: Color,
    val base: Color,
    val tea: Color,
    val subtext2: Color,
    val subtext1: Color,
    val text: Color,
    val highlight: Color,
)

val MilkTea =
    Neutrals(
        foam = Color(0xFFF8F4E9),
        cream = Color(0xFFF0E8DA),
        base = Color(0xFFE6D9C8),
        tea = Color(0xFFDECEC1),
        subtext2 = Color(0xFF6B564B),
        subtext1 = Color(0xFF4F453F),
        text = Color(0xFF403732),
        highlight = Color(0xFF383029),
    )

val Tiramisu =
    Neutrals(
        foam = Color(0xFF6B564B),
        cream = Color(0xFF4F453F),
        base = Color(0xFF403732),
        tea = Color(0xFF383029),
        subtext2 = Color(0xFFDECEC1),
        subtext1 = Color(0xFFE6D9C8),
        text = Color(0xFFF0E8DA),
        highlight = Color(0xFFF8F4E9),
    )

object Mix {
    const val S1 = 0.04f
    const val S2 = 0.08f
    const val S3 = 0.15f
    const val S4 = 0.25f
    const val S5 = 0.40f
    const val S6 = 0.60f
}

@Immutable
data class Tints(
    val full: Color,
    val t4: Color,
    val t8: Color,
    val t15: Color,
    val t25: Color,
    val t40: Color,
    val t60: Color,
) {
    companion object {
        fun of(
            color: Color,
            base: Color,
        ) = Tints(
            full = color,
            t4 = mixOklch(color, Mix.S1, base),
            t8 = mixOklch(color, Mix.S2, base),
            t15 = mixOklch(color, Mix.S3, base),
            t25 = mixOklch(color, Mix.S4, base),
            t40 = mixOklch(color, Mix.S5, base),
            t60 = mixOklch(color, Mix.S6, base),
        )
    }
}

@Immutable
data class MagnoliaColors(
    val neutrals: Neutrals,
    val accent: Tints,
    val success: Tints,
    val warning: Tints,
    val error: Tints,
    val isDark: Boolean,
) {
    val border get() = neutrals.tea
    val textMuted get() = neutrals.subtext1
    val textSubtle get() = neutrals.subtext2
    val floatShadow get() = neutrals.subtext2.copy(alpha = 0.15f)
}

fun magnoliaColors(
    dark: Boolean,
    accent: Color = if (dark) Hues.Pink else Hues.Strawberry,
    success: Color = Hues.Leaf,
    warning: Color = Hues.Orange,
    error: Color = Hues.Strawberry,
): MagnoliaColors {
    val neutrals = if (dark) Tiramisu else MilkTea
    return MagnoliaColors(
        neutrals = neutrals,
        accent = Tints.of(accent, neutrals.base),
        success = Tints.of(success, neutrals.base),
        warning = Tints.of(warning, neutrals.base),
        error = Tints.of(error, neutrals.base),
        isDark = dark,
    )
}
