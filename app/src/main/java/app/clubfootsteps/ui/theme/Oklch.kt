package app.clubfootsteps.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * A colour in OKLCH, the perceptual space the palettes are made in: [l] lightness 0–1, [c] chroma,
 * [h] hue in degrees. Colours with the same lightness look equally light whatever their hue, which is
 * what keeps text contrast the same from palette to palette.
 */
internal data class Oklch(val l: Double, val c: Double, val h: Double)

internal fun Color.toOklch(): Oklch {
    val r = linear(red.toDouble())
    val g = linear(green.toDouble())
    val b = linear(blue.toDouble())
    val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
    val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
    val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
    val lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
    val a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
    val bb = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
    val hue = Math.toDegrees(atan2(bb, a)).let { if (it < 0) it + 360 else it }
    return Oklch(lightness, hypot(a, bb), hue)
}

/** The sRGB colour; one outside the sRGB gamut loses chroma (lightness and hue stay) until it fits. */
internal fun Oklch.toColor(): Color {
    var rgb = toLinearRgb(l, c, h)
    if (!rgb.inGamut()) {
        var low = 0.0
        var high = c
        repeat(24) {
            val mid = (low + high) / 2
            if (toLinearRgb(l, mid, h).inGamut()) low = mid else high = mid
        }
        rgb = toLinearRgb(l, low, h)
    }
    return Color(
        red = gamma(rgb[0]).toFloat(),
        green = gamma(rgb[1]).toFloat(),
        blue = gamma(rgb[2]).toFloat(),
    )
}

private fun toLinearRgb(l: Double, c: Double, h: Double): DoubleArray {
    val a = c * cos(Math.toRadians(h))
    val b = c * sin(Math.toRadians(h))
    val l1 = (l + 0.3963377774 * a + 0.2158037573 * b).pow(3)
    val m1 = (l - 0.1055613458 * a - 0.0638541728 * b).pow(3)
    val s1 = (l - 0.0894841775 * a - 1.2914855480 * b).pow(3)
    return doubleArrayOf(
        4.0767416621 * l1 - 3.3077115913 * m1 + 0.2309699292 * s1,
        -1.2684380046 * l1 + 2.6097574011 * m1 - 0.3413193965 * s1,
        -0.0041960863 * l1 - 0.7034186147 * m1 + 1.7076147010 * s1,
    )
}

private fun DoubleArray.inGamut() = all { it >= -1e-7 && it <= 1 + 1e-7 }

private fun linear(channel: Double) =
    if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

private fun gamma(channel: Double): Double {
    val c = channel.coerceIn(0.0, 1.0)
    return if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1 / 2.4) - 0.055
}
