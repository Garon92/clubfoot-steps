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

    @Test
    fun textStaysReadableOverThePictures() {
        for (palette in ColorPalette.entries.filter { it.hasPicture }) {
            for (dark in listOf(false, true)) {
                val scheme = colorSchemeOf(palette, dark)
                val backdrop = backdropOf(palette, dark)
                assertEquals(scheme.background, backdrop.color)
                assertTrue("$palette has no inks", backdrop.inks.isNotEmpty())
                for (ink in backdrop.inks) {
                    val where = "$palette ${if (dark) "dark" else "light"}, ink $ink"
                    fun check(what: String, text: Color, minimum: Double) {
                        val ratio = contrast(text, ink)
                        assertTrue("$where, $what: contrast %.2f is below $minimum".format(ratio), ratio >= minimum)
                    }
                    check("text", scheme.onBackground, 7.0)
                    check("secondary text", scheme.onSurfaceVariant, 4.5)
                    check("link", scheme.primary, 4.5)
                    // Still a picture: the ink differs from the background.
                    assertTrue("$where is the background", contrast(ink, backdrop.color) > 1.04)
                }
            }
        }
    }

    @Test
    fun bracesOnNeverLooksLikeABreakOrOverTheLimit() {
        // The orange of a break is at about 65° and the red of over the limit at about 30°.
        for (palette in ColorPalette.entries.filter { it != ColorPalette.GRAPHITE }) {
            for (dark in listOf(false, true)) {
                val hue = statusColorsOf(palette, dark).on.toOklch().h
                assertTrue("$palette ${if (dark) "dark" else "light"}: hue %.0f".format(hue), hue !in 5.0..100.0)
            }
        }
    }

    @Test
    fun fiftyThemesEachWithItsOwnName() {
        assertEquals(50, ColorPalette.entries.size)
        assertEquals(50, ColorPalette.entries.map { specOf(it).name }.toSet().size)
        assertEquals(ColorPalette.LITTLE_FEET, ColorPalette.entries.first { it.hasPicture })
        // Plain colours first, then the ones with a picture, as the gallery shows them.
        val firstPicture = ColorPalette.entries.indexOfFirst { it.hasPicture }
        assertTrue(ColorPalette.entries.drop(firstPicture).all { it.hasPicture })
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
