package cc.starrytea.horologium.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val ACHROMATIC_CHROMA = 1e-4f

private class Oklch(
    val lightness: Float,
    val chroma: Float,
    val hue: Float,
)

fun mixOklch(
    a: Color,
    amountA: Float,
    b: Color,
): Color {
    val from = a.toOklch()
    val to = b.toOklch()
    val t = 1f - amountA

    val lightness = lerp(from.lightness, to.lightness, t)
    val chroma = lerp(from.chroma, to.chroma, t)
    val hue = lerpHue(from, to, t)
    val alpha = lerp(a.alpha, b.alpha, t)

    return oklchToColor(Oklch(lightness, chroma, hue), alpha)
}

private fun lerp(
    from: Float,
    to: Float,
    t: Float,
) = from + (to - from) * t

private fun lerpHue(
    from: Oklch,
    to: Oklch,
    t: Float,
): Float {
    val fromHue = if (from.chroma < ACHROMATIC_CHROMA) to.hue else from.hue
    val toHue = if (to.chroma < ACHROMATIC_CHROMA) from.hue else to.hue

    var delta = toHue - fromHue
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f

    return fromHue + delta * t
}

private fun Color.toOklch(): Oklch {
    val r = toLinear(red)
    val g = toLinear(green)
    val b = toLinear(blue)

    val l = cbrt(0.4122214708f * r + 0.5363325363f * g + 0.0514459929f * b)
    val m = cbrt(0.2119034982f * r + 0.6806995451f * g + 0.1073969566f * b)
    val s = cbrt(0.0883024619f * r + 0.2817188376f * g + 0.6299787005f * b)

    val lightness = 0.2104542553f * l + 0.7936177850f * m - 0.0040720468f * s
    val a = 1.9779984951f * l - 2.4285922050f * m + 0.4505937099f * s
    val bb = 0.0259040371f * l + 0.7827717662f * m - 0.8086757660f * s

    val chroma = sqrt(a * a + bb * bb)
    val hue = (atan2(bb, a) * 180f / PI.toFloat()).let { if (it < 0f) it + 360f else it }

    return Oklch(lightness, chroma, hue)
}

private fun oklchToColor(
    oklch: Oklch,
    alpha: Float,
): Color {
    val radians = oklch.hue * PI.toFloat() / 180f
    val a = oklch.chroma * cos(radians)
    val b = oklch.chroma * sin(radians)

    val l = (oklch.lightness + 0.3963377774f * a + 0.2158037573f * b).pow(3)
    val m = (oklch.lightness - 0.1055613458f * a - 0.0638541728f * b).pow(3)
    val s = (oklch.lightness - 0.0894841775f * a - 1.2914855480f * b).pow(3)

    val red = 4.0767416621f * l - 3.3077115913f * m + 0.2309699292f * s
    val green = -1.2684380046f * l + 2.6097574011f * m - 0.3413193965f * s
    val blue = -0.0041960863f * l - 0.7034186147f * m + 1.7076147010f * s

    return Color(
        toGamma(red).coerceIn(0f, 1f),
        toGamma(green).coerceIn(0f, 1f),
        toGamma(blue).coerceIn(0f, 1f),
        alpha.coerceIn(0f, 1f),
    )
}

private fun toLinear(channel: Float): Float = if (channel <= 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)

private fun toGamma(channel: Float): Float = if (channel <= 0.0031308f) channel * 12.92f else 1.055f * channel.pow(1f / 2.4f) - 0.055f
