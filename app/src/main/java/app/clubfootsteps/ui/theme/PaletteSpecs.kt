package app.clubfootsteps.ui.theme

import app.clubfootsteps.R
import app.clubfootsteps.data.ColorPalette

/**
 * How a palette is made from Forest (see [tonesOf]). Hues are OKLCH degrees; chroma and tint multiply
 * Forest's own. The palette's own colour stays clear of the orange of a break (about 65°) and the red of
 * "over the limit" (about 30°), so neither can be taken for braces on: hues from 100° to 358°.
 *
 * @param hue the palette's own colour: braces on, buttons, links.
 * @param tintHue the backgrounds, cards and outlines.
 * @param accentHue the navigation bar's highlight and other secondary colours; null keeps Forest's.
 * @param pattern the picture on the background, if any.
 */
internal class PaletteSpec(
    val name: Int,
    val hue: Double,
    val chroma: Double = 1.0,
    val tintHue: Double = hue,
    val tint: Double = 1.0,
    val accentHue: Double? = null,
    val accentChroma: Double = 1.0,
    val pattern: Pattern? = null,
)

private fun scatter(cell: Float, vararg inks: Ink, motifs: List<Motif>) = Pattern(inks.toList(), motifs, cell)

private fun scatter(cell: Float, motif: Motif, vararg inks: Ink) = Pattern(inks.toList(), listOf(motif), cell)

private fun lines(lines: Lines, vararg inks: Ink) = Pattern(inks.toList(), lines = lines)

internal fun specOf(palette: ColorPalette): PaletteSpec = when (palette) {
    // Plain colours. The first five are kept as they were (see tonesOf).
    ColorPalette.FOREST -> PaletteSpec(R.string.palette_forest, 159.0)
    ColorPalette.MINT -> PaletteSpec(R.string.palette_mint, 193.0)
    ColorPalette.OCEAN -> PaletteSpec(R.string.palette_ocean, 252.0)
    ColorPalette.LAVENDER -> PaletteSpec(R.string.palette_lavender, 302.0)
    ColorPalette.RASPBERRY -> PaletteSpec(R.string.palette_raspberry, 354.0)
    ColorPalette.SAGE -> PaletteSpec(R.string.palette_sage, 135.0, chroma = 0.65, tintHue = 100.0, tint = 1.3)
    ColorPalette.TURQUOISE -> PaletteSpec(R.string.palette_turquoise, 205.0, chroma = 1.45, tint = 1.3, accentHue = 350.0)
    ColorPalette.BLUEBERRY -> PaletteSpec(R.string.palette_blueberry, 272.0, chroma = 1.5, tintHue = 275.0, tint = 1.3, accentHue = 200.0)
    ColorPalette.PLUM -> PaletteSpec(R.string.palette_plum, 330.0, chroma = 1.15, tintHue = 320.0, tint = 1.2, accentHue = 140.0)
    ColorPalette.FUCHSIA -> PaletteSpec(R.string.palette_fuchsia, 340.0, chroma = 1.6, tint = 1.3, accentHue = 195.0)
    ColorPalette.GRAPHITE -> PaletteSpec(R.string.palette_graphite, 255.0, chroma = 0.3, tint = 0.5, accentHue = 255.0, accentChroma = 0.3)
    ColorPalette.EMERALD -> PaletteSpec(R.string.palette_emerald, 165.0, chroma = 1.55, tintHue = 160.0, accentHue = 100.0)

    // With a picture.
    ColorPalette.LITTLE_FEET -> PaletteSpec(
        R.string.palette_little_feet, 185.0, chroma = 1.1, tintHue = 50.0, tint = 1.6,
        pattern = scatter(72f, Motif.FOOT, Ink(20.0, 0.05), Ink(185.0, 0.045)),
    )
    ColorPalette.HEARTS -> PaletteSpec(
        R.string.palette_hearts, 352.0, chroma = 1.25, tintHue = 8.0, tint = 1.9, accentHue = 160.0,
        pattern = scatter(62f, Motif.HEART, Ink(355.0, 0.06), Ink(15.0, 0.05)),
    )
    ColorPalette.STARS -> PaletteSpec(
        R.string.palette_stars, 275.0, chroma = 1.3, tintHue = 260.0, tint = 1.4, accentHue = 100.0,
        pattern = scatter(60f, Ink(95.0, 0.07), Ink(275.0, 0.05), motifs = listOf(Motif.STAR, Motif.STAR, Motif.SPARKLE)),
    )
    ColorPalette.NIGHT_SKY -> PaletteSpec(
        R.string.palette_night_sky, 262.0, chroma = 1.15, tintHue = 265.0, tint = 2.6, accentHue = 100.0,
        pattern = scatter(58f, Ink(95.0, 0.06), Ink(250.0, 0.05), motifs = listOf(Motif.MOON, Motif.STAR, Motif.SPARKLE, Motif.SMALL_DOT)),
    )
    ColorPalette.CLOUDS -> PaletteSpec(
        R.string.palette_clouds, 238.0, chroma = 1.25, tintHue = 232.0, tint = 2.4, accentHue = 100.0,
        pattern = scatter(80f, Motif.CLOUD, Ink(232.0, 0.045), Ink(245.0, 0.03)),
    )
    ColorPalette.BALLOONS -> PaletteSpec(
        R.string.palette_balloons, 255.0, chroma = 1.3, tintHue = 90.0, tint = 1.6, accentHue = 350.0,
        pattern = scatter(70f, Motif.BALLOON, Ink(10.0, 0.06), Ink(95.0, 0.07), Ink(195.0, 0.05)),
    )
    ColorPalette.RAINBOW -> PaletteSpec(
        R.string.palette_rainbow, 290.0, chroma = 1.2, tintHue = 95.0, tint = 1.0, accentHue = 195.0,
        pattern = scatter(78f, Motif.RAINBOW, Ink(10.0, 0.06), Ink(95.0, 0.07), Ink(220.0, 0.05)),
    )
    ColorPalette.BUTTERFLIES -> PaletteSpec(
        R.string.palette_butterflies, 295.0, chroma = 1.3, tintHue = 305.0, tint = 1.4, accentHue = 200.0,
        pattern = scatter(70f, Motif.BUTTERFLY, Ink(330.0, 0.06), Ink(200.0, 0.05)),
    )
    ColorPalette.FLOWERS -> PaletteSpec(
        R.string.palette_flowers, 312.0, chroma = 1.2, tintHue = 130.0, tint = 1.4, accentHue = 140.0,
        pattern = scatter(62f, Motif.FLOWER, Ink(345.0, 0.06), Ink(95.0, 0.07)),
    )
    ColorPalette.TEDDY_BEARS -> PaletteSpec(
        R.string.palette_teddy_bears, 200.0, chroma = 1.15, tintHue = 80.0, tint = 1.5, accentHue = 350.0,
        pattern = scatter(72f, Motif.BEAR, Ink(60.0, 0.045), Ink(75.0, 0.025)),
    )
    ColorPalette.BUNNIES -> PaletteSpec(
        R.string.palette_bunnies, 345.0, chroma = 1.1, tintHue = 140.0, tint = 1.3, accentHue = 140.0,
        pattern = scatter(72f, Motif.BUNNY, Ink(345.0, 0.045), Ink(10.0, 0.02)),
    )
    ColorPalette.KITTENS -> PaletteSpec(
        R.string.palette_kittens, 280.0, chroma = 1.2, tintHue = 270.0, tint = 1.3, accentHue = 350.0,
        pattern = scatter(72f, Motif.CAT, Ink(280.0, 0.045), Ink(350.0, 0.04)),
    )
    ColorPalette.DUCKS -> PaletteSpec(
        R.string.palette_ducks, 235.0, chroma = 1.3, tintHue = 215.0, tint = 1.6, accentHue = 100.0,
        pattern = scatter(74f, Motif.DUCK, Ink(95.0, 0.08), Ink(65.0, 0.07)),
    )
    ColorPalette.FISH -> PaletteSpec(
        R.string.palette_fish, 200.0, chroma = 1.25, tintHue = 210.0, tint = 2.0, accentHue = 300.0,
        pattern = scatter(64f, Ink(60.0, 0.06), Ink(200.0, 0.05), motifs = listOf(Motif.FISH, Motif.FISH, Motif.BUBBLE)),
    )
    ColorPalette.BIRDS -> PaletteSpec(
        R.string.palette_birds, 160.0, chroma = 1.2, tintHue = 95.0, tint = 1.3, accentHue = 210.0,
        pattern = scatter(70f, Motif.BIRD, Ink(215.0, 0.05), Ink(350.0, 0.05)),
    )
    ColorPalette.PAWS -> PaletteSpec(
        R.string.palette_paws, 170.0, chroma = 1.2, tintHue = 75.0, tint = 1.5,
        pattern = scatter(64f, Motif.PAW, Ink(60.0, 0.045)),
    )
    ColorPalette.SUNSHINE -> PaletteSpec(
        R.string.palette_sunshine, 195.0, chroma = 1.2, tintHue = 95.0, tint = 2.6, accentHue = 100.0,
        pattern = scatter(74f, Motif.SUN, Ink(88.0, 0.08)),
    )
    ColorPalette.RAINDROPS -> PaletteSpec(
        R.string.palette_raindrops, 268.0, chroma = 1.25, tintHue = 240.0, tint = 1.3, accentHue = 195.0,
        pattern = scatter(52f, Motif.DROP, Ink(240.0, 0.05), Ink(200.0, 0.04)),
    )
    ColorPalette.SNOWFLAKES -> PaletteSpec(
        R.string.palette_snowflakes, 228.0, chroma = 1.0, tintHue = 230.0, tint = 1.4, accentHue = 300.0,
        pattern = scatter(66f, Motif.SNOWFLAKE, Ink(230.0, 0.04)),
    )
    ColorPalette.SPARKLES -> PaletteSpec(
        R.string.palette_sparkles, 322.0, chroma = 1.4, tintHue = 320.0, tint = 1.2, accentHue = 100.0,
        pattern = scatter(56f, Ink(90.0, 0.07), Ink(320.0, 0.05), motifs = listOf(Motif.SPARKLE, Motif.SPARKLE, Motif.SMALL_DOT)),
    )
    ColorPalette.CONFETTI -> PaletteSpec(
        R.string.palette_confetti, 300.0, chroma = 1.3, tintHue = 300.0, tint = 0.9, accentHue = 195.0,
        pattern = scatter(
            48f, Ink(350.0, 0.06), Ink(95.0, 0.07), Ink(195.0, 0.05), Ink(255.0, 0.05),
            motifs = listOf(Motif.CONFETTI, Motif.SQUIGGLE, Motif.SMALL_DOT),
        ),
    )
    ColorPalette.BUBBLES -> PaletteSpec(
        R.string.palette_bubbles, 210.0, chroma = 1.4, tintHue = 205.0, tint = 1.6, accentHue = 300.0,
        pattern = scatter(58f, Ink(205.0, 0.05), Ink(240.0, 0.04), motifs = listOf(Motif.BUBBLE, Motif.BUBBLE, Motif.SMALL_DOT)),
    )
    ColorPalette.POLKA_DOTS -> PaletteSpec(
        R.string.palette_polka_dots, 195.0, chroma = 1.3, tintHue = 95.0, tint = 2.2, accentHue = 350.0,
        pattern = Pattern(listOf(Ink(350.0, 0.06), Ink(195.0, 0.05)), listOf(Motif.DOT), cell = 44f, regular = true),
    )
    ColorPalette.LEAVES -> PaletteSpec(
        R.string.palette_leaves, 150.0, chroma = 1.2, tintHue = 85.0, tint = 1.3,
        pattern = scatter(60f, Motif.LEAF, Ink(145.0, 0.05), Ink(120.0, 0.05)),
    )
    ColorPalette.TREES -> PaletteSpec(
        R.string.palette_trees, 155.0, chroma = 1.3, tintHue = 150.0, tint = 1.0, accentHue = 100.0,
        pattern = scatter(66f, Motif.TREE, Ink(150.0, 0.05), Ink(60.0, 0.035)),
    )
    ColorPalette.MUSHROOMS -> PaletteSpec(
        R.string.palette_mushrooms, 145.0, chroma = 1.2, tintHue = 90.0, tint = 1.5,
        pattern = scatter(70f, Motif.MUSHROOM, Ink(25.0, 0.06), Ink(85.0, 0.03)),
    )
    ColorPalette.CHERRIES -> PaletteSpec(
        R.string.palette_cherries, 355.0, chroma = 1.3, tintHue = 95.0, tint = 1.2, accentHue = 140.0,
        pattern = scatter(70f, Motif.CHERRY, Ink(15.0, 0.06), Ink(140.0, 0.05)),
    )
    ColorPalette.APPLES -> PaletteSpec(
        R.string.palette_apples, 140.0, chroma = 1.25, tintHue = 100.0, tint = 1.3, accentHue = 350.0,
        pattern = scatter(66f, Motif.APPLE, Ink(20.0, 0.06), Ink(130.0, 0.05)),
    )
    ColorPalette.CROWNS -> PaletteSpec(
        R.string.palette_crowns, 348.0, chroma = 1.2, tintHue = 330.0, tint = 1.2, accentHue = 100.0,
        pattern = scatter(66f, Motif.CROWN, Ink(90.0, 0.07), Ink(340.0, 0.05)),
    )
    ColorPalette.SAILBOATS -> PaletteSpec(
        R.string.palette_sailboats, 225.0, chroma = 1.2, tintHue = 220.0, tint = 1.5, accentHue = 350.0,
        pattern = scatter(74f, Motif.BOAT, Ink(250.0, 0.045), Ink(15.0, 0.05)),
    )
    ColorPalette.SAILOR -> PaletteSpec(
        R.string.palette_sailor, 262.0, chroma = 1.0, tintHue = 85.0, tint = 1.2, accentHue = 195.0,
        pattern = scatter(66f, Motif.ANCHOR, Ink(258.0, 0.045), Ink(15.0, 0.05)),
    )
    ColorPalette.WAVES -> PaletteSpec(
        R.string.palette_waves, 242.0, chroma = 1.3, tintHue = 220.0, tint = 1.7, accentHue = 195.0,
        pattern = lines(Lines.WAVES, Ink(225.0, 0.05), Ink(200.0, 0.04)),
    )
    ColorPalette.ZIGZAG -> PaletteSpec(
        R.string.palette_zigzag, 330.0, chroma = 1.2, tintHue = 330.0, tint = 1.2, accentHue = 195.0,
        pattern = lines(Lines.ZIGZAG, Ink(330.0, 0.045), Ink(95.0, 0.06)),
    )
    ColorPalette.STRIPES -> PaletteSpec(
        R.string.palette_stripes, 170.0, chroma = 1.1, tintHue = 170.0, tint = 1.0, accentHue = 340.0,
        pattern = lines(Lines.STRIPES, Ink(170.0, 0.035)),
    )
    ColorPalette.GINGHAM -> PaletteSpec(
        R.string.palette_gingham, 200.0, chroma = 1.2, tintHue = 350.0, tint = 1.2, accentHue = 350.0,
        pattern = lines(Lines.GINGHAM, Ink(350.0, 0.03), Ink(350.0, 0.07)),
    )
    ColorPalette.TRIANGLES -> PaletteSpec(
        R.string.palette_triangles, 192.0, chroma = 1.2, tintHue = 60.0, tint = 1.0, accentHue = 350.0,
        pattern = scatter(54f, Motif.TRIANGLE, Ink(192.0, 0.05), Ink(350.0, 0.05), Ink(90.0, 0.06)),
    )
    ColorPalette.DIAMONDS -> PaletteSpec(
        R.string.palette_diamonds, 302.0, chroma = 1.0, tintHue = 300.0, tint = 1.0, accentHue = 200.0,
        pattern = Pattern(listOf(Ink(300.0, 0.04), Ink(330.0, 0.035)), listOf(Motif.DIAMOND), cell = 46f, regular = true),
    )
    ColorPalette.HONEYCOMB -> PaletteSpec(
        R.string.palette_honeycomb, 110.0, chroma = 1.0, tintHue = 88.0, tint = 2.2,
        pattern = lines(Lines.HONEYCOMB, Ink(85.0, 0.06)),
    )
}

/** Plain colours first, then the ones with a picture; the gallery shows them in two groups. */
internal val ColorPalette.hasPicture: Boolean get() = specOf(this).pattern != null
