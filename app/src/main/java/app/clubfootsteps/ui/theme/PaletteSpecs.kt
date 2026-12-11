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
 */
internal class PaletteSpec(
    val name: Int,
    val hue: Double,
    val chroma: Double = 1.0,
    val tintHue: Double = hue,
    val tint: Double = 1.0,
    val accentHue: Double? = null,
    val accentChroma: Double = 1.0,
)

internal fun specOf(palette: ColorPalette): PaletteSpec = when (palette) {
    // The first five are kept as they were (see tonesOf).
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

    ColorPalette.LITTLE_FEET -> PaletteSpec(
        R.string.palette_little_feet, 185.0, chroma = 1.1, tintHue = 50.0, tint = 1.6,
    )
    ColorPalette.HEARTS -> PaletteSpec(
        R.string.palette_hearts, 352.0, chroma = 1.25, tintHue = 8.0, tint = 1.9, accentHue = 160.0,
    )
    ColorPalette.STARS -> PaletteSpec(
        R.string.palette_stars, 275.0, chroma = 1.3, tintHue = 260.0, tint = 1.4, accentHue = 100.0,
    )
    ColorPalette.NIGHT_SKY -> PaletteSpec(
        R.string.palette_night_sky, 262.0, chroma = 1.15, tintHue = 265.0, tint = 2.6, accentHue = 100.0,
    )
    ColorPalette.CLOUDS -> PaletteSpec(
        R.string.palette_clouds, 238.0, chroma = 1.25, tintHue = 232.0, tint = 2.4, accentHue = 100.0,
    )
    ColorPalette.BALLOONS -> PaletteSpec(
        R.string.palette_balloons, 255.0, chroma = 1.3, tintHue = 90.0, tint = 1.6, accentHue = 350.0,
    )
    ColorPalette.RAINBOW -> PaletteSpec(
        R.string.palette_rainbow, 290.0, chroma = 1.2, tintHue = 95.0, tint = 1.0, accentHue = 195.0,
    )
    ColorPalette.BUTTERFLIES -> PaletteSpec(
        R.string.palette_butterflies, 295.0, chroma = 1.3, tintHue = 305.0, tint = 1.4, accentHue = 200.0,
    )
    ColorPalette.FLOWERS -> PaletteSpec(
        R.string.palette_flowers, 312.0, chroma = 1.2, tintHue = 130.0, tint = 1.4, accentHue = 140.0,
    )
    ColorPalette.TEDDY_BEARS -> PaletteSpec(
        R.string.palette_teddy_bears, 200.0, chroma = 1.15, tintHue = 80.0, tint = 1.5, accentHue = 350.0,
    )
    ColorPalette.BUNNIES -> PaletteSpec(
        R.string.palette_bunnies, 345.0, chroma = 1.1, tintHue = 140.0, tint = 1.3, accentHue = 140.0,
    )
    ColorPalette.KITTENS -> PaletteSpec(
        R.string.palette_kittens, 280.0, chroma = 1.2, tintHue = 270.0, tint = 1.3, accentHue = 350.0,
    )
    ColorPalette.DUCKS -> PaletteSpec(
        R.string.palette_ducks, 235.0, chroma = 1.3, tintHue = 215.0, tint = 1.6, accentHue = 100.0,
    )
    ColorPalette.FISH -> PaletteSpec(
        R.string.palette_fish, 200.0, chroma = 1.25, tintHue = 210.0, tint = 2.0, accentHue = 300.0,
    )
    ColorPalette.BIRDS -> PaletteSpec(
        R.string.palette_birds, 160.0, chroma = 1.2, tintHue = 95.0, tint = 1.3, accentHue = 210.0,
    )
    ColorPalette.PAWS -> PaletteSpec(
        R.string.palette_paws, 170.0, chroma = 1.2, tintHue = 75.0, tint = 1.5,
    )
    ColorPalette.SUNSHINE -> PaletteSpec(
        R.string.palette_sunshine, 195.0, chroma = 1.2, tintHue = 95.0, tint = 2.6, accentHue = 100.0,
    )
    ColorPalette.RAINDROPS -> PaletteSpec(
        R.string.palette_raindrops, 268.0, chroma = 1.25, tintHue = 240.0, tint = 1.3, accentHue = 195.0,
    )
    ColorPalette.SNOWFLAKES -> PaletteSpec(
        R.string.palette_snowflakes, 228.0, chroma = 1.0, tintHue = 230.0, tint = 1.4, accentHue = 300.0,
    )
    ColorPalette.SPARKLES -> PaletteSpec(
        R.string.palette_sparkles, 322.0, chroma = 1.4, tintHue = 320.0, tint = 1.2, accentHue = 100.0,
    )
    ColorPalette.CONFETTI -> PaletteSpec(
        R.string.palette_confetti, 300.0, chroma = 1.3, tintHue = 300.0, tint = 0.9, accentHue = 195.0,
    )
    ColorPalette.BUBBLES -> PaletteSpec(
        R.string.palette_bubbles, 210.0, chroma = 1.4, tintHue = 205.0, tint = 1.6, accentHue = 300.0,
    )
    ColorPalette.POLKA_DOTS -> PaletteSpec(
        R.string.palette_polka_dots, 195.0, chroma = 1.3, tintHue = 95.0, tint = 2.2, accentHue = 350.0,
    )
    ColorPalette.LEAVES -> PaletteSpec(
        R.string.palette_leaves, 150.0, chroma = 1.2, tintHue = 85.0, tint = 1.3,
    )
    ColorPalette.TREES -> PaletteSpec(
        R.string.palette_trees, 155.0, chroma = 1.3, tintHue = 150.0, tint = 1.0, accentHue = 100.0,
    )
    ColorPalette.MUSHROOMS -> PaletteSpec(
        R.string.palette_mushrooms, 145.0, chroma = 1.2, tintHue = 90.0, tint = 1.5,
    )
    ColorPalette.CHERRIES -> PaletteSpec(
        R.string.palette_cherries, 355.0, chroma = 1.3, tintHue = 95.0, tint = 1.2, accentHue = 140.0,
    )
    ColorPalette.APPLES -> PaletteSpec(
        R.string.palette_apples, 140.0, chroma = 1.25, tintHue = 100.0, tint = 1.3, accentHue = 350.0,
    )
    ColorPalette.CROWNS -> PaletteSpec(
        R.string.palette_crowns, 348.0, chroma = 1.2, tintHue = 330.0, tint = 1.2, accentHue = 100.0,
    )
    ColorPalette.SAILBOATS -> PaletteSpec(
        R.string.palette_sailboats, 225.0, chroma = 1.2, tintHue = 220.0, tint = 1.5, accentHue = 350.0,
    )
    ColorPalette.SAILOR -> PaletteSpec(
        R.string.palette_sailor, 262.0, chroma = 1.0, tintHue = 85.0, tint = 1.2, accentHue = 195.0,
    )
    ColorPalette.WAVES -> PaletteSpec(
        R.string.palette_waves, 242.0, chroma = 1.3, tintHue = 220.0, tint = 1.7, accentHue = 195.0,
    )
    ColorPalette.ZIGZAG -> PaletteSpec(
        R.string.palette_zigzag, 330.0, chroma = 1.2, tintHue = 330.0, tint = 1.2, accentHue = 195.0,
    )
    ColorPalette.STRIPES -> PaletteSpec(
        R.string.palette_stripes, 170.0, chroma = 1.1, tintHue = 170.0, tint = 1.0, accentHue = 340.0,
    )
    ColorPalette.GINGHAM -> PaletteSpec(
        R.string.palette_gingham, 200.0, chroma = 1.2, tintHue = 350.0, tint = 1.2, accentHue = 350.0,
    )
    ColorPalette.TRIANGLES -> PaletteSpec(
        R.string.palette_triangles, 192.0, chroma = 1.2, tintHue = 60.0, tint = 1.0, accentHue = 350.0,
    )
    ColorPalette.DIAMONDS -> PaletteSpec(
        R.string.palette_diamonds, 302.0, chroma = 1.0, tintHue = 300.0, tint = 1.0, accentHue = 200.0,
    )
    ColorPalette.HONEYCOMB -> PaletteSpec(
        R.string.palette_honeycomb, 110.0, chroma = 1.0, tintHue = 88.0, tint = 2.2,
    )

    // Holidays and seasons, and the simple ones: quieter colours.
    ColorPalette.CHRISTMAS -> PaletteSpec(
        R.string.palette_christmas, 158.0, chroma = 1.1, tintHue = 80.0, tint = 1.1, accentHue = 95.0,
    )
    ColorPalette.GINGERBREAD -> PaletteSpec(
        R.string.palette_gingerbread, 350.0, chroma = 0.9, tintHue = 60.0, tint = 1.5, accentHue = 140.0,
    )
    ColorPalette.SNOWMEN -> PaletteSpec(
        R.string.palette_snowmen, 240.0, chroma = 1.0, tintHue = 230.0, tint = 1.2, accentHue = 345.0,
    )
    ColorPalette.EASTER -> PaletteSpec(
        R.string.palette_easter, 315.0, chroma = 0.95, tintHue = 100.0, tint = 1.4, accentHue = 150.0,
    )
    ColorPalette.PUSSY_WILLOW -> PaletteSpec(
        R.string.palette_pussy_willow, 290.0, chroma = 0.5, tintHue = 85.0, tint = 0.9, accentHue = 120.0, accentChroma = 0.8,
    )
    ColorPalette.TULIPS -> PaletteSpec(
        R.string.palette_tulips, 345.0, chroma = 1.0, tintHue = 120.0, tint = 1.0, accentHue = 150.0,
    )
    ColorPalette.PUMPKINS -> PaletteSpec(
        R.string.palette_pumpkins, 305.0, chroma = 0.75, tintHue = 70.0, tint = 1.5, accentHue = 100.0,
    )
    ColorPalette.BOHO -> PaletteSpec(
        R.string.palette_boho, 140.0, chroma = 0.6, tintHue = 60.0, tint = 1.3, accentHue = 355.0, accentChroma = 0.7,
    )
    ColorPalette.MOUNTAINS -> PaletteSpec(
        R.string.palette_mountains, 225.0, chroma = 0.85, tintHue = 215.0, tint = 1.0, accentHue = 150.0,
    )
    ColorPalette.SPACE -> PaletteSpec(
        R.string.palette_space, 280.0, chroma = 1.1, tintHue = 270.0, tint = 1.3, accentHue = 195.0,
    )
    ColorPalette.WHALES -> PaletteSpec(
        R.string.palette_whales, 215.0, chroma = 1.0, tintHue = 205.0, tint = 1.3, accentHue = 175.0,
    )
    ColorPalette.DANDELIONS -> PaletteSpec(
        R.string.palette_dandelions, 235.0, chroma = 0.8, tintHue = 110.0, tint = 0.9, accentHue = 100.0,
    )
    ColorPalette.CACTI -> PaletteSpec(
        R.string.palette_cacti, 165.0, chroma = 0.9, tintHue = 70.0, tint = 1.3, accentHue = 345.0,
    )
    ColorPalette.LEMONS -> PaletteSpec(
        R.string.palette_lemons, 250.0, chroma = 0.9, tintHue = 100.0, tint = 1.8, accentHue = 100.0,
    )
    ColorPalette.FOXES -> PaletteSpec(
        R.string.palette_foxes, 200.0, chroma = 0.85, tintHue = 65.0, tint = 1.3, accentHue = 100.0,
    )
}
