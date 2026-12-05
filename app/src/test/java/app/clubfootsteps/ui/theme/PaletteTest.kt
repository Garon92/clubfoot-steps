package app.clubfootsteps.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import app.clubfootsteps.data.ColorPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class PaletteTest {

    @Test
    fun textStaysReadableInEveryPalette() {
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val scheme = colorSchemeOf(palette, dark)
                val status = statusColorsOf(palette, dark)
                val where = "$palette ${if (dark) "dark" else "light"}"
                fun check(what: String, text: Color, background: Color, minimum: Double) {
                    val ratio = contrast(text, background)
                    assertTrue("$where, $what: contrast %.2f is below $minimum".format(ratio), ratio >= minimum)
                }
                check("text", scheme.onBackground, scheme.background, 7.0)
                check("secondary text", scheme.onSurfaceVariant, scheme.background, 4.5)
                check("secondary text on cards", scheme.onSurfaceVariant, scheme.surfaceContainerHigh, 4.5)
                check("button label", scheme.onPrimary, scheme.primary, 4.5)
                check("link", scheme.primary, scheme.background, 4.5)
                check("tonal button label", scheme.onPrimaryContainer, scheme.primaryContainer, 4.5)
                check("braces on chip", status.onContent, status.onContainer, 4.5)
                check("braces off chip", status.offContent, status.offContainer, 4.5)
                check("widget button label", Color.White, tonesOf(palette, dark).widgetButton, 3.0)
            }
        }
    }

    @Test
    fun forestKeepsTheOriginalColours() {
        assertEquals(Color(0xFF3D7A5A), colorSchemeOf(ColorPalette.FOREST, dark = false).primary)
        assertEquals(Color(0xFFFAF6F1), colorSchemeOf(ColorPalette.FOREST, dark = false).background)
        assertEquals(Color(0xFF8FD1AA), statusColorsOf(ColorPalette.FOREST, dark = true).on)
        assertEquals(Color(0xFF15120F), colorSchemeOf(ColorPalette.FOREST, dark = true).background)
    }

    @Test
    fun breaksLookTheSameInEveryPalette() {
        for (dark in listOf(false, true)) {
            val forest = statusColorsOf(ColorPalette.FOREST, dark)
            for (palette in ColorPalette.entries) {
                val status = statusColorsOf(palette, dark)
                assertEquals(forest.off, status.off)
                assertEquals(forest.over, status.over)
            }
        }
    }

    /** WCAG 2 contrast ratio. */
    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun luminance(color: Color): Double {
        val argb = color.toArgb()
        fun channel(value: Int): Double {
            val c = value / 255.0
            return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(argb shr 16 and 0xFF) + 0.7152 * channel(argb shr 8 and 0xFF) + 0.0722 * channel(argb and 0xFF)
    }
}
