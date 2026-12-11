package app.clubfootsteps.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import app.clubfootsteps.data.ColorPalette
import java.util.concurrent.ConcurrentHashMap

/*
 * How a theme dresses its buttons, the day's ring, its cards and its titles, beyond their colours and the
 * shapes in Look: a button like a soap bubble with bubbles around it, a wrapped mint, a felt one with a
 * teddy's ears or one with a crown; the ring as a chain of bubbles, a vine with leaves, footprints going
 * round, a rainbow or a rope, with a boat, a bee or a bear at its tip; cards edged with hearts, stars or a
 * seam, a sticker on their corner, snow on top. ButtonPainter, RingPainter and FramePainter draw them.
 */

/** The outline of a theme's main buttons. */
internal enum class ButtonOutline { PILL, LEAF, WAVE, CLOUD, BUBBLES, SCALLOP, TICKET, GEM, HEX, SKETCH, ZIGZAG }

/** What a button or a card is filled with besides its colour. Under text, each keeps the text as readable as on the plain colour. */
internal enum class Pattern {
    NONE, GLOSS, STRIPES, BRETON, CANDY, DOTS, SPOTS, CHECKS, ZIGZAG, WAVES, SCALES, HONEYCOMB, FACETS, ARGYLE,
    HATCH, IRIDESCENT, STARRY, GLITTER, VEINS, BUMPS, RAINBOW, RULED, FELT, CONFETTI,
}

/** The edge of a button: a seam, a pencil line, a shiny rim, a rope. */
internal enum class Trim { NONE, STITCH, PENCIL, RIM, ROPE }

/** Something that sticks out of a button or a title: ears, a mint's wrapper, a fish's tail, a crown, honey dripping, … */
internal enum class Extra(
    /** How far it sticks out above what wears it, as a part of that's height. */
    val above: Float = 0f,
    /** How far it sticks out below. */
    val below: Float = 0f,
) {
    NONE, BEAR_EARS(0.17f), CAT_EARS(0.25f), BUNNY_EARS(0.32f), CANDY_ENDS, FISH(0.24f), CROWN(0.34f), DRIPS(below = 0.36f),
    BONE(0.03f, 0.03f), STEM(0.44f), RAYS(0.22f, 0.22f), SNOW(0.1f), GRASS(below = 0.14f),
}

/** The little things drawn on buttons, along the ring, on cards' corners and edges. */
internal enum class Motif {
    BUBBLE, HEART, STAR, SPARKLE, LEAF, MAPLE, FLOWER, DAISY, LAVENDER, FUCHSIA, SPRIG, PAW, FOOT, SNOWFLAKE,
    DROP, CLOUD, SUN, MOON, BALLOON, BUTTERFLY, BEE, BIRD, DUCK, FISH, BOAT, SEAGULL, ANCHOR, LIFEBUOY, CROWN,
    GEM, MUSHROOM, CHERRY, APPLE, RASPBERRY, BLUEBERRY, PLUM, MINT, CONFETTI, NOTE, BONE, CARROT, YARN, BEAR,
    BUNNY, PINE, TREE, SHELL, UMBRELLA, PEBBLE, BERRY, DOT, TRIANGLE, DIAMOND, BUTTON, PENCIL, DOODLE,
    BAUBLE, GINGERBREAD, SNOWMAN, EGG, CATKIN, WILLOW, TULIP, PUMPKIN, ARCH, MOUNTAIN, PLANET, ROCKET, WHALE,
    DANDELION, CACTUS, LEMON, FOX,
}

/** The line the ring runs along. */
internal enum class RingPath { CIRCLE, WAVE, ZIGZAG, SCALLOP, HEXAGON, OCTAGON, WOBBLE }

/** How the ring is drawn along its line. */
internal enum class RingStroke { SOLID, CANDY, BEADS, DOTTED, ROPE, DOUBLE, STITCHED, RAINBOW, STEPS, VINE, YARN, RAYS, SPARKLY, CONFETTI, BEVEL }

/**
 * How the edges of cards, titles, the navigation bar and the ring's plate are drawn: a fine line, a seam, a
 * pencil line, two lines, a rope, a wavy line, a rainbow, or a row of little things ([stamp]) just inside it.
 */
internal enum class Edge(val stamp: Motif? = null) {
    LINE, STITCH, PENCIL, DOUBLE, ROPE, RICRAC, RAINBOW,
    DOTS(Motif.DOT), HEARTS(Motif.HEART), STARS(Motif.STAR), SPARKLES(Motif.SPARKLE), PAWS(Motif.PAW),
    FEET(Motif.FOOT), FLOWERS(Motif.FLOWER), SNOWFLAKES(Motif.SNOWFLAKE), LEAVES(Motif.LEAF), DROPS(Motif.DROP),
    NOTES(Motif.NOTE), TRIANGLES(Motif.TRIANGLE), DIAMONDS(Motif.DIAMOND), BUBBLES(Motif.BUBBLE), CONFETTI(Motif.CONFETTI),
}

@Immutable
internal class ButtonSkin(
    val outline: ButtonOutline = ButtonOutline.PILL,
    val pattern: Pattern = Pattern.GLOSS,
    val trim: Trim = Trim.NONE,
    /** Drawn at either end of a wide button, clear of its text. */
    val ends: Motif? = null,
    val extra: Extra = Extra.NONE,
    /** Floating around the button: bubbles, hearts, stars, raindrops, … */
    val floaters: Motif? = null,
    /** A darker edge below it, so it stands out like a sweet or a sticker. */
    val depth: Boolean = true,
    /** A soft light along its top. */
    val gleam: Boolean = true,
    /** A fine line round it, a shade off its colour, so a pale button still shows on a pale wallpaper. */
    val rim: Boolean = false,
)

@Immutable
internal class RingSkin(
    val path: RingPath = RingPath.CIRCLE,
    val stroke: RingStroke = RingStroke.SOLID,
    /** What BEADS, STEPS and VINE are made of. */
    val bead: Motif? = null,
    /** At the tip of the part done. */
    val head: Motif? = null,
    /** Beads in their own colours (autumn leaves, balloons, daisies) rather than the ring's. */
    val natural: Boolean = false,
    /** The part still to go only dashed, like a path to walk. */
    val dashedTrack: Boolean = false,
)

@Immutable
internal class Skin(
    val button: ButtonSkin,
    val ring: RingSkin,
    /** A faint pattern on the cards: ruled paper, gingham, stripes, … */
    val card: Pattern = Pattern.NONE,
    val edge: Edge = Edge.LINE,
    /** A sticker on the top corner of the bigger cards. */
    val ornament: Motif? = null,
    /** What titles wear: a bear's ears, a crown, snow, a cherry's stem. */
    val tag: Extra = Extra.NONE,
    /** Snow lying on top of the cards. */
    val snow: Boolean = false,
)

/** Ordinary controls in the theme's colours: flat round-ended buttons, a plain ring, cards with a fine edge, no pictures. */
private val PlainSkin = Skin(ButtonSkin(pattern = Pattern.NONE, depth = false, gleam = false, rim = true), RingSkin())

/** The theme's skin, or with [plain] the ordinary one. */
internal fun skinOf(palette: ColorPalette, plain: Boolean): Skin = if (plain) PlainSkin else skinOf(palette)

/** The skin of the theme in use. */
internal val LocalSkin = staticCompositionLocalOf { skinOf(ColorPalette.FOREST) }

private val skins = ConcurrentHashMap<ColorPalette, Skin>()

internal fun skinOf(palette: ColorPalette): Skin = skins.getOrPut(palette) { makeSkin(palette) }

private fun makeSkin(palette: ColorPalette): Skin = when (palette) {
    // Nature
    ColorPalette.FOREST -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.PINE, extra = Extra.GRASS),
        RingSkin(stroke = RingStroke.VINE, bead = Motif.LEAF, head = Motif.PINE),
        edge = Edge.LEAVES, ornament = Motif.PINE,
    )
    ColorPalette.MINT -> Skin(
        ButtonSkin(pattern = Pattern.CANDY, extra = Extra.CANDY_ENDS),
        RingSkin(stroke = RingStroke.CANDY, head = Motif.MINT),
        edge = Edge.DOTS, ornament = Motif.MINT, tag = Extra.CANDY_ENDS,
    )
    ColorPalette.LAVENDER -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.LAVENDER, floaters = Motif.BEE),
        RingSkin(RingPath.SCALLOP, head = Motif.BEE),
        edge = Edge.DOTS, ornament = Motif.LAVENDER,
    )
    ColorPalette.SAGE -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.SPRIG),
        RingSkin(stroke = RingStroke.VINE, bead = Motif.SPRIG, head = Motif.BUTTERFLY),
        edge = Edge.LEAVES, ornament = Motif.SPRIG,
    )
    ColorPalette.FUCHSIA -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.FUCHSIA),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.FLOWER, head = Motif.FUCHSIA),
        edge = Edge.FLOWERS, ornament = Motif.FUCHSIA,
    )
    ColorPalette.FLOWERS -> Skin(
        ButtonSkin(ButtonOutline.SCALLOP, Pattern.DOTS, ends = Motif.DAISY, extra = Extra.GRASS),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.DAISY, head = Motif.BEE, natural = true),
        edge = Edge.FLOWERS, ornament = Motif.DAISY,
    )
    ColorPalette.LEAVES -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.MAPLE, floaters = Motif.MAPLE),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.MAPLE, natural = true),
        edge = Edge.LEAVES, ornament = Motif.MAPLE,
    )
    ColorPalette.TREES -> Skin(
        ButtonSkin(ends = Motif.TREE, extra = Extra.GRASS),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.TREE, natural = true),
        edge = Edge.DOTS, ornament = Motif.TREE, tag = Extra.GRASS,
    )
    ColorPalette.MUSHROOMS -> Skin(
        ButtonSkin(pattern = Pattern.SPOTS, ends = Motif.MUSHROOM, extra = Extra.GRASS),
        RingSkin(stroke = RingStroke.DOTTED, head = Motif.MUSHROOM),
        card = Pattern.SPOTS, edge = Edge.DOTS, ornament = Motif.MUSHROOM,
    )
    // Fruit
    ColorPalette.RASPBERRY -> Skin(
        ButtonSkin(ButtonOutline.SCALLOP, Pattern.BUMPS, ends = Motif.RASPBERRY),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.BERRY, head = Motif.RASPBERRY),
        edge = Edge.DOTS, ornament = Motif.RASPBERRY,
    )
    ColorPalette.BLUEBERRY -> Skin(
        ButtonSkin(ends = Motif.BLUEBERRY),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.BLUEBERRY, head = Motif.LEAF),
        edge = Edge.DOTS, ornament = Motif.BLUEBERRY,
    )
    ColorPalette.PLUM -> Skin(
        ButtonSkin(ends = Motif.PLUM, extra = Extra.STEM),
        RingSkin(stroke = RingStroke.BEVEL, head = Motif.PLUM),
        edge = Edge.DOUBLE, ornament = Motif.PLUM, tag = Extra.STEM,
    )
    ColorPalette.CHERRIES -> Skin(
        ButtonSkin(ends = Motif.CHERRY, extra = Extra.STEM),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.BERRY, head = Motif.CHERRY),
        edge = Edge.HEARTS, ornament = Motif.CHERRY, tag = Extra.STEM,
    )
    ColorPalette.APPLES -> Skin(
        ButtonSkin(ends = Motif.APPLE, extra = Extra.STEM),
        RingSkin(stroke = RingStroke.VINE, bead = Motif.LEAF, head = Motif.APPLE),
        edge = Edge.LEAVES, ornament = Motif.APPLE, tag = Extra.STEM,
    )
    // Water and the sea
    ColorPalette.OCEAN -> Skin(
        ButtonSkin(ButtonOutline.WAVE, Pattern.WAVES, ends = Motif.SHELL),
        RingSkin(RingPath.WAVE, head = Motif.SEAGULL),
        card = Pattern.WAVES, edge = Edge.RICRAC, ornament = Motif.SHELL,
    )
    ColorPalette.TURQUOISE -> Skin(
        ButtonSkin(pattern = Pattern.VEINS, trim = Trim.RIM, ends = Motif.PEBBLE),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.PEBBLE, head = Motif.SHELL),
        card = Pattern.VEINS, edge = Edge.DOUBLE, ornament = Motif.PEBBLE,
    )
    ColorPalette.RAINDROPS -> Skin(
        ButtonSkin(ButtonOutline.CLOUD, floaters = Motif.DROP),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.DROP, head = Motif.UMBRELLA),
        edge = Edge.DROPS, ornament = Motif.UMBRELLA,
    )
    ColorPalette.BUBBLES -> Skin(
        ButtonSkin(ButtonOutline.BUBBLES, Pattern.IRIDESCENT, Trim.RIM, ends = Motif.BUBBLE, floaters = Motif.BUBBLE, depth = false),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.BUBBLE, head = Motif.BUBBLE, natural = true),
        edge = Edge.BUBBLES, ornament = Motif.BUBBLE,
    )
    ColorPalette.SAILBOATS -> Skin(
        ButtonSkin(ButtonOutline.WAVE, Pattern.WAVES, ends = Motif.BOAT),
        RingSkin(RingPath.WAVE, head = Motif.BOAT),
        card = Pattern.WAVES, edge = Edge.RICRAC, ornament = Motif.BOAT,
    )
    ColorPalette.SAILOR -> Skin(
        ButtonSkin(pattern = Pattern.BRETON, trim = Trim.ROPE, ends = Motif.ANCHOR),
        RingSkin(stroke = RingStroke.ROPE, head = Motif.LIFEBUOY),
        card = Pattern.BRETON, edge = Edge.ROPE, ornament = Motif.ANCHOR,
    )
    ColorPalette.WAVES -> Skin(
        ButtonSkin(ButtonOutline.WAVE, Pattern.SCALES, ends = Motif.SHELL),
        RingSkin(RingPath.WAVE, RingStroke.DOUBLE),
        card = Pattern.SCALES, edge = Edge.RICRAC,
    )
    // Sky
    ColorPalette.STARS -> Skin(
        ButtonSkin(pattern = Pattern.STARRY, ends = Motif.STAR, floaters = Motif.STAR),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.STAR, head = Motif.STAR, natural = true),
        card = Pattern.STARRY, edge = Edge.STARS, ornament = Motif.STAR,
    )
    ColorPalette.NIGHT_SKY -> Skin(
        ButtonSkin(pattern = Pattern.STARRY, ends = Motif.MOON, floaters = Motif.SPARKLE),
        RingSkin(stroke = RingStroke.SPARKLY, head = Motif.MOON),
        card = Pattern.STARRY, edge = Edge.SPARKLES, ornament = Motif.MOON,
    )
    ColorPalette.CLOUDS -> Skin(
        ButtonSkin(ButtonOutline.CLOUD, floaters = Motif.CLOUD),
        RingSkin(RingPath.SCALLOP, head = Motif.SUN),
        ornament = Motif.SUN,
    )
    ColorPalette.BALLOONS -> Skin(
        ButtonSkin(ends = Motif.BALLOON, floaters = Motif.BALLOON),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.BALLOON, natural = true),
        edge = Edge.DOTS, ornament = Motif.BALLOON,
    )
    ColorPalette.RAINBOW -> Skin(
        ButtonSkin(pattern = Pattern.RAINBOW, ends = Motif.CLOUD),
        RingSkin(stroke = RingStroke.RAINBOW, head = Motif.CLOUD),
        edge = Edge.RAINBOW, ornament = Motif.CLOUD,
    )
    ColorPalette.SUNSHINE -> Skin(
        ButtonSkin(ends = Motif.SUN, extra = Extra.RAYS),
        RingSkin(stroke = RingStroke.RAYS, head = Motif.SUN),
        edge = Edge.DOTS, ornament = Motif.SUN, tag = Extra.RAYS,
    )
    ColorPalette.SNOWFLAKES -> Skin(
        ButtonSkin(pattern = Pattern.GLITTER, ends = Motif.SNOWFLAKE, extra = Extra.SNOW, floaters = Motif.SNOWFLAKE),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.SNOWFLAKE),
        edge = Edge.SNOWFLAKES, tag = Extra.SNOW, snow = true,
    )
    // Animals
    ColorPalette.LITTLE_FEET -> Skin(
        ButtonSkin(ends = Motif.FOOT),
        RingSkin(stroke = RingStroke.STEPS, bead = Motif.FOOT, dashedTrack = true),
        edge = Edge.FEET, ornament = Motif.FOOT,
    )
    ColorPalette.BUTTERFLIES -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.FLOWER, floaters = Motif.BUTTERFLY),
        RingSkin(head = Motif.BUTTERFLY, dashedTrack = true),
        edge = Edge.FLOWERS, ornament = Motif.BUTTERFLY,
    )
    ColorPalette.TEDDY_BEARS -> Skin(
        ButtonSkin(pattern = Pattern.FELT, trim = Trim.STITCH, extra = Extra.BEAR_EARS),
        RingSkin(stroke = RingStroke.STITCHED, head = Motif.BEAR),
        card = Pattern.FELT, edge = Edge.STITCH, tag = Extra.BEAR_EARS,
    )
    ColorPalette.BUNNIES -> Skin(
        ButtonSkin(ends = Motif.CARROT, extra = Extra.BUNNY_EARS),
        RingSkin(stroke = RingStroke.STEPS, bead = Motif.PAW, head = Motif.BUNNY, dashedTrack = true),
        edge = Edge.DOTS, ornament = Motif.CARROT, tag = Extra.BUNNY_EARS,
    )
    ColorPalette.KITTENS -> Skin(
        ButtonSkin(ends = Motif.PAW, extra = Extra.CAT_EARS),
        RingSkin(stroke = RingStroke.YARN, head = Motif.YARN),
        edge = Edge.PAWS, ornament = Motif.YARN, tag = Extra.CAT_EARS,
    )
    ColorPalette.DUCKS -> Skin(
        ButtonSkin(ButtonOutline.WAVE, Pattern.WAVES, ends = Motif.DUCK),
        RingSkin(RingPath.WAVE, head = Motif.DUCK),
        card = Pattern.WAVES, edge = Edge.RICRAC, ornament = Motif.DUCK,
    )
    ColorPalette.FISH -> Skin(
        ButtonSkin(pattern = Pattern.SCALES, extra = Extra.FISH, floaters = Motif.BUBBLE),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.BUBBLE, head = Motif.FISH, natural = true),
        card = Pattern.SCALES, edge = Edge.BUBBLES, ornament = Motif.FISH, tag = Extra.FISH,
    )
    ColorPalette.BIRDS -> Skin(
        ButtonSkin(ButtonOutline.LEAF, ends = Motif.BIRD, floaters = Motif.NOTE),
        RingSkin(stroke = RingStroke.VINE, bead = Motif.LEAF, head = Motif.BIRD),
        edge = Edge.NOTES, ornament = Motif.BIRD,
    )
    ColorPalette.PAWS -> Skin(
        ButtonSkin(ends = Motif.PAW, extra = Extra.BONE),
        RingSkin(stroke = RingStroke.STEPS, bead = Motif.PAW, head = Motif.BONE, dashedTrack = true),
        edge = Edge.PAWS, ornament = Motif.BONE, tag = Extra.BONE,
    )
    // Sparkle and party
    ColorPalette.EMERALD -> Skin(
        ButtonSkin(ButtonOutline.GEM, Pattern.FACETS, Trim.RIM, ends = Motif.GEM),
        RingSkin(RingPath.OCTAGON, RingStroke.BEVEL, head = Motif.GEM),
        card = Pattern.FACETS, edge = Edge.DOUBLE, ornament = Motif.GEM,
    )
    ColorPalette.HEARTS -> Skin(
        ButtonSkin(ends = Motif.HEART, floaters = Motif.HEART),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.HEART, head = Motif.HEART),
        edge = Edge.HEARTS, ornament = Motif.HEART,
    )
    ColorPalette.SPARKLES -> Skin(
        ButtonSkin(pattern = Pattern.GLITTER, ends = Motif.SPARKLE, floaters = Motif.SPARKLE),
        RingSkin(stroke = RingStroke.SPARKLY, head = Motif.SPARKLE),
        card = Pattern.GLITTER, edge = Edge.SPARKLES, ornament = Motif.SPARKLE,
    )
    ColorPalette.CONFETTI -> Skin(
        ButtonSkin(ButtonOutline.TICKET, Pattern.CONFETTI, floaters = Motif.CONFETTI),
        RingSkin(stroke = RingStroke.CONFETTI),
        card = Pattern.CONFETTI, edge = Edge.CONFETTI,
    )
    ColorPalette.CROWNS -> Skin(
        ButtonSkin(ButtonOutline.GEM, trim = Trim.RIM, ends = Motif.GEM, extra = Extra.CROWN),
        RingSkin(stroke = RingStroke.BEVEL, head = Motif.CROWN),
        edge = Edge.DOUBLE, ornament = Motif.GEM, tag = Extra.CROWN,
    )
    // Patterns
    ColorPalette.GRAPHITE -> Skin(
        ButtonSkin(ButtonOutline.SKETCH, Pattern.HATCH, Trim.PENCIL, ends = Motif.DOODLE, depth = false),
        RingSkin(RingPath.WOBBLE, RingStroke.DOUBLE, head = Motif.PENCIL),
        card = Pattern.RULED, edge = Edge.PENCIL, ornament = Motif.DOODLE,
    )
    ColorPalette.POLKA_DOTS -> Skin(
        ButtonSkin(pattern = Pattern.DOTS, trim = Trim.STITCH),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.DOT),
        card = Pattern.DOTS, edge = Edge.STITCH,
    )
    ColorPalette.ZIGZAG -> Skin(
        ButtonSkin(ButtonOutline.ZIGZAG, Pattern.ZIGZAG),
        RingSkin(RingPath.ZIGZAG),
        card = Pattern.ZIGZAG,
    )
    ColorPalette.STRIPES -> Skin(
        ButtonSkin(pattern = Pattern.STRIPES),
        RingSkin(stroke = RingStroke.CANDY),
        card = Pattern.STRIPES,
    )
    ColorPalette.GINGHAM -> Skin(
        ButtonSkin(pattern = Pattern.CHECKS, trim = Trim.STITCH),
        RingSkin(stroke = RingStroke.STITCHED, head = Motif.BUTTON),
        card = Pattern.CHECKS, edge = Edge.STITCH, ornament = Motif.BUTTON,
    )
    ColorPalette.TRIANGLES -> Skin(
        ButtonSkin(ButtonOutline.GEM, Pattern.FACETS),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.TRIANGLE),
        card = Pattern.FACETS, edge = Edge.TRIANGLES,
    )
    ColorPalette.DIAMONDS -> Skin(
        ButtonSkin(ButtonOutline.HEX, Pattern.ARGYLE),
        RingSkin(stroke = RingStroke.BEADS, bead = Motif.DIAMOND),
        card = Pattern.ARGYLE, edge = Edge.DIAMONDS,
    )
    ColorPalette.HONEYCOMB -> Skin(
        ButtonSkin(ButtonOutline.HEX, Pattern.HONEYCOMB, extra = Extra.DRIPS),
        RingSkin(RingPath.HEXAGON, head = Motif.BEE),
        card = Pattern.HONEYCOMB, ornament = Motif.BEE, tag = Extra.DRIPS,
    )
    // Holidays and seasons: one thing of each, on the buttons' ends, at the ring's tip and on the cards.
    ColorPalette.CHRISTMAS -> Skin(
        ButtonSkin(ends = Motif.BAUBLE),
        RingSkin(stroke = RingStroke.DOTTED, head = Motif.STAR),
        ornament = Motif.BAUBLE,
    )
    ColorPalette.GINGERBREAD -> Skin(
        ButtonSkin(trim = Trim.STITCH, ends = Motif.GINGERBREAD),
        RingSkin(stroke = RingStroke.STITCHED, head = Motif.GINGERBREAD),
        edge = Edge.STITCH, ornament = Motif.GINGERBREAD,
    )
    ColorPalette.SNOWMEN -> Skin(
        ButtonSkin(ends = Motif.SNOWMAN, extra = Extra.SNOW),
        RingSkin(stroke = RingStroke.DOTTED, head = Motif.SNOWMAN),
        ornament = Motif.SNOWMAN,
    )
    ColorPalette.EASTER -> Skin(
        ButtonSkin(ends = Motif.EGG),
        RingSkin(stroke = RingStroke.DOTTED, head = Motif.EGG),
        ornament = Motif.EGG,
    )
    ColorPalette.PUSSY_WILLOW -> Skin(
        ButtonSkin(ButtonOutline.LEAF, Pattern.NONE, ends = Motif.WILLOW, depth = false),
        RingSkin(stroke = RingStroke.VINE, bead = Motif.CATKIN, natural = true),
        ornament = Motif.WILLOW,
    )
    ColorPalette.TULIPS -> Skin(
        ButtonSkin(pattern = Pattern.NONE, ends = Motif.TULIP),
        RingSkin(head = Motif.TULIP),
        ornament = Motif.TULIP,
    )
    ColorPalette.PUMPKINS -> Skin(
        ButtonSkin(ends = Motif.PUMPKIN),
        RingSkin(head = Motif.PUMPKIN),
        ornament = Motif.PUMPKIN,
    )
    // Simple: flat buttons, a plain ring.
    ColorPalette.BOHO -> Skin(
        ButtonSkin(pattern = Pattern.NONE, ends = Motif.ARCH, depth = false),
        RingSkin(stroke = RingStroke.DOUBLE),
        ornament = Motif.ARCH,
    )
    ColorPalette.MOUNTAINS -> Skin(
        ButtonSkin(pattern = Pattern.NONE, ends = Motif.MOUNTAIN, depth = false),
        RingSkin(dashedTrack = true),
        ornament = Motif.MOUNTAIN,
    )
    ColorPalette.SPACE -> Skin(
        ButtonSkin(ends = Motif.PLANET),
        RingSkin(stroke = RingStroke.DOTTED, head = Motif.ROCKET),
        ornament = Motif.PLANET,
    )
    ColorPalette.WHALES -> Skin(
        ButtonSkin(ButtonOutline.WAVE, Pattern.NONE, ends = Motif.WHALE, depth = false),
        RingSkin(head = Motif.WHALE),
        ornament = Motif.WHALE,
    )
    ColorPalette.DANDELIONS -> Skin(
        ButtonSkin(pattern = Pattern.NONE, ends = Motif.DANDELION, depth = false),
        RingSkin(stroke = RingStroke.DOTTED, head = Motif.DANDELION),
        ornament = Motif.DANDELION,
    )
    ColorPalette.CACTI -> Skin(
        ButtonSkin(ends = Motif.CACTUS),
        RingSkin(head = Motif.CACTUS),
        ornament = Motif.CACTUS,
    )
    ColorPalette.LEMONS -> Skin(
        ButtonSkin(ends = Motif.LEMON),
        RingSkin(head = Motif.LEMON),
        ornament = Motif.LEMON,
    )
    ColorPalette.FOXES -> Skin(
        ButtonSkin(ends = Motif.FOX),
        RingSkin(stroke = RingStroke.STEPS, bead = Motif.PAW, head = Motif.FOX),
        ornament = Motif.FOX,
    )
}
