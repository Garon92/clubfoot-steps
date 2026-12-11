package app.clubfootsteps.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.ui.components.cardAlpha
import app.clubfootsteps.ui.components.cardPatternColor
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
                check("tonal button label, section title", scheme.onPrimaryContainer, scheme.primaryContainer, 4.5)
                check("secondary tonal button label, icon on a badge", scheme.onSecondaryContainer, scheme.secondaryContainer, 4.5)
                check("unselected icon in the bar", scheme.onSurfaceVariant, scheme.surfaceContainer, 4.5)
                check("braces on chip", status.onContent, status.onContainer, 4.5)
                check("braces off chip", status.offContent, status.offContainer, 4.5)
                check("widget button label", Color.White, tonesOf(palette, dark).widgetButton, 3.0)
            }
        }
    }

    @Test
    fun textStaysReadableOnCardsOverTheWallpaper() {
        // Cards, tags and plates let a little of the wallpaper through. By day the wallpapers are no darker
        // than this grey (the eyes of the animals, the darkest fruit), but the night sky is dark all day; at
        // night, they may be anything from black to white.
        val darkestByDay = oklch(0.3, 0.0, 0.0)
        val failures = mutableListOf<String>()
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val scheme = colorSchemeOf(palette, dark)
                val darkest = if (dark || palette.darkWallpaper) "black" to Color.Black else "the darkest grey" to darkestByDay
                for ((name, under) in listOf(darkest, "white" to Color.White)) {
                    val card = scheme.surfaceContainerLow.copy(alpha = cardAlpha(dark)).compositeOver(under)
                    for ((what, text) in listOf("text" to scheme.onSurface, "secondary text" to scheme.onSurfaceVariant)) {
                        val ratio = contrast(text, card)
                        if (ratio < 4.5) failures += "$palette ${if (dark) "dark" else "light"} over $name, $what: %.2f".format(ratio)
                    }
                }
            }
        }
        assertTrue("Contrast below 4.5:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun textStaysReadableOnTheThemesButtons() {
        // Whatever lies under a button's text (its pattern there, a soap bubble's film over any wallpaper)
        // keeps the text at 4.5:1 at least.
        val failures = mutableListOf<String>()
        for (palette in ColorPalette.entries) {
            val glassy = skinOf(palette).button.outline == ButtonOutline.BUBBLES
            for (dark in listOf(false, true)) {
                val scheme = colorSchemeOf(palette, dark)
                val status = statusColorsOf(palette, dark)
                val kinds = listOf(
                    "main" to (scheme.primary to scheme.onPrimary),
                    "off" to (status.offContainer to status.offContent),
                    "soft" to (scheme.primaryContainer to scheme.onPrimaryContainer),
                    "accent" to (scheme.secondaryContainer to scheme.onSecondaryContainer),
                )
                for ((kind, colors) in kinds) {
                    val (base, label) = colors
                    for (under in ButtonInk(base, label, dark, glassy).underText) {
                        val ratio = contrast(label, under)
                        if (ratio < 4.5) failures += "$palette ${if (dark) "dark" else "light"}, $kind button: %.2f".format(ratio)
                    }
                }
            }
        }
        assertTrue("Contrast below 4.5:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun textStaysReadableOnPatternedCards() {
        // A card's pattern (ruled paper, gingham, stripes) over the card over the wallpaper, where two of its
        // stripes cross, under its text; and on dialogs.
        val darkestByDay = oklch(0.3, 0.0, 0.0)
        val failures = mutableListOf<String>()
        for (palette in ColorPalette.entries.filter { skinOf(it).card != Pattern.NONE }) {
            for (dark in listOf(false, true)) {
                val scheme = colorSchemeOf(palette, dark)
                val pattern = cardPatternColor(palette, dark)
                val darkest = if (dark || palette.darkWallpaper) Color.Black else darkestByDay
                val cards = listOf(darkest, Color.White).map { scheme.surfaceContainerLow.copy(alpha = cardAlpha(dark)).compositeOver(it) } +
                    scheme.surfaceContainerHigh
                for (card in cards) {
                    val patterned = pattern.compositeOver(pattern.compositeOver(card))
                    for ((what, text) in listOf("text" to scheme.onSurface, "secondary text" to scheme.onSurfaceVariant)) {
                        val ratio = contrast(text, patterned)
                        if (ratio < 4.5) failures += "$palette ${if (dark) "dark" else "light"}, $what: %.2f".format(ratio)
                    }
                }
            }
        }
        assertTrue("Contrast below 4.5:\n" + failures.joinToString("\n"), failures.isEmpty())
        // By day there is some pattern to see, in every theme with one.
        for (palette in ColorPalette.entries.filter { skinOf(it).card != Pattern.NONE }) {
            assertTrue("$palette: pattern", cardPatternColor(palette, dark = false).alpha >= 0.03f)
        }
    }

    @Test
    fun everyThemeHasItsSkin() {
        for (palette in ColorPalette.entries) {
            val skin = skinOf(palette)
            // What sticks out of a title is reckoned with above and below it.
            assertTrue("$palette: tag", skin.tag.above in 0f..0.5f && skin.tag.below in 0f..0.5f)
        }
    }

    @Test
    fun plainControlsKeepTheFontsButNotTheShapesAndPictures() {
        for (palette in ColorPalette.entries) {
            val own = lookOf(palette)
            val look = lookOf(palette, plain = true)
            assertEquals("$palette: corners", Corners.ROUND, look.corners)
            assertEquals("$palette: font", own.font, look.font)
            assertEquals("$palette: group", own.group, look.group)
            assertEquals("$palette: own look", own, lookOf(palette, plain = false))

            val skin = skinOf(palette, plain = true)
            val button = skin.button
            assertTrue(
                "$palette: button",
                button.outline == ButtonOutline.PILL && button.pattern == Pattern.NONE && button.trim == Trim.NONE &&
                    button.ends == null && button.extra == Extra.NONE && button.floaters == null && !button.depth && !button.gleam,
            )
            assertTrue(
                "$palette: ring",
                skin.ring.path == RingPath.CIRCLE && skin.ring.stroke == RingStroke.SOLID && skin.ring.bead == null && skin.ring.head == null,
            )
            assertTrue(
                "$palette: cards",
                skin.card == Pattern.NONE && skin.edge == Edge.LINE && skin.ornament == null && skin.tag == Extra.NONE && !skin.snow,
            )
            assertTrue("$palette: own skin", skinOf(palette) === skinOf(palette, plain = false))
        }
    }

    @Test
    fun everyThemeHasItsLookAndEveryGroupItsThemes() {
        val groups = ColorPalette.entries.groupBy { lookOf(it).group }
        for (group in ThemeGroup.entries) assertTrue("$group has no theme", groups[group].orEmpty().isNotEmpty())
        for (palette in ColorPalette.entries) assertTrue("$palette: plate", lookOf(palette).plateFactor in 1.0f..1.6f)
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
    fun sixtyFiveThemesEachWithItsOwnName() {
        assertEquals(65, ColorPalette.entries.size)
        assertEquals(65, ColorPalette.entries.map { specOf(it).name }.toSet().size)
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
