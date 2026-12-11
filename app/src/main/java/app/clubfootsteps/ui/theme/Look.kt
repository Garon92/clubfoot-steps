package app.clubfootsteps.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import app.clubfootsteps.R
import app.clubfootsteps.data.ColorPalette
import java.util.concurrent.ConcurrentHashMap

/** The gallery's groups of themes. */
internal enum class ThemeGroup(val title: Int) {
    SEASONS(R.string.theme_group_seasons),
    CALM(R.string.theme_group_calm),
    NATURE(R.string.theme_group_nature),
    FRUIT(R.string.theme_group_fruit),
    WATER(R.string.theme_group_water),
    SKY(R.string.theme_group_sky),
    ANIMALS(R.string.theme_group_animals),
    SPARKLE(R.string.theme_group_sparkle),
    PATTERNS(R.string.theme_group_patterns),
}

/**
 * A font from Google Fonts for a theme's headings and buttons ([name] in [weight]), and one for its
 * numbers (the countdown, the tiles), which a flowing script would make hard to read. The phone downloads
 * them through Google Play services and keeps them; until then, and on phones without it, the text shows
 * in the phone's own font.
 */
@Immutable
internal class ThemeFont(
    val name: String,
    val weight: FontWeight = FontWeight.SemiBold,
    val numbers: String = name,
    val numbersWeight: FontWeight = weight,
    /** How much bigger to write in it: handwriting comes out small at the usual sizes. */
    val scale: Float = 1f,
)

/**
 * What a theme changes besides its colours (see [PaletteSpec]) and wallpaper (see [drawWallpaper]): how its
 * cards and buttons are cut, the [badge] behind icons, the [plate] under the day's ring, the font.
 */
@Immutable
internal class Look(
    val group: ThemeGroup,
    val corners: Corners,
    val badge: Shape,
    val font: ThemeFont,
    val plate: Shape = CircleShape,
) {
    /** How far down an icon sits on the [badge], as a part of its size: on a bear's head, below the ears. */
    val badgeDrop: Float
        get() = when (badge) {
            BearShape -> 0.06f
            BunnyShape -> 0.14f
            KittenShape -> 0.1f
            DropShape -> 0.13f
            else -> 0f
        }
}

private val Lora = ThemeFont("Lora", FontWeight.SemiBold)
private val Comfortaa = ThemeFont("Comfortaa", FontWeight.Bold)
private val Quicksand = ThemeFont("Quicksand", FontWeight.Bold)
private val Playfair = ThemeFont("Playfair Display", FontWeight.SemiBold, "Quicksand", FontWeight.Bold)
private val Pacifico = ThemeFont("Pacifico", FontWeight.Normal, "Fredoka", FontWeight.Medium)
private val Lobster = ThemeFont("Lobster", FontWeight.Normal, "Fredoka", FontWeight.Medium)
private val Courgette = ThemeFont("Courgette", FontWeight.Normal, "Baloo 2", FontWeight.SemiBold)
private val Baloo = ThemeFont("Baloo 2", FontWeight.SemiBold)
private val Fredoka = ThemeFont("Fredoka", FontWeight.Medium)
private val Caveat = ThemeFont("Caveat", FontWeight.Bold, scale = 1.2f)
private val PatrickHand = ThemeFont("Patrick Hand", FontWeight.Normal)
private val Sniglet = ThemeFont("Sniglet", FontWeight.ExtraBold, "Fredoka", FontWeight.Medium)
private val Josefin = ThemeFont("Josefin Sans", FontWeight.SemiBold)
private val Grandstander = ThemeFont("Grandstander", FontWeight.Bold)
private val Righteous = ThemeFont("Righteous", FontWeight.Normal)
private val Yeseva = ThemeFont("Yeseva One", FontWeight.Normal, "Josefin Sans", FontWeight.SemiBold)
private val Nunito = ThemeFont("Nunito", FontWeight.Bold)

internal fun lookOf(palette: ColorPalette): Look = looks.getOrPut(palette) { makeLook(palette) }

private val looks = ConcurrentHashMap<ColorPalette, Look>()

private fun makeLook(palette: ColorPalette): Look = when (palette) {
    ColorPalette.FOREST -> Look(ThemeGroup.NATURE, Corners.LEAF, LeafBadgeShape, Lora, Material.Cookie9)
    ColorPalette.MINT -> Look(ThemeGroup.NATURE, Corners.PLUMP, LeafBadgeShape, Comfortaa)
    ColorPalette.OCEAN -> Look(ThemeGroup.WATER, Corners.WAVY, Material.Cookie12, Quicksand, Material.Cookie12)
    ColorPalette.LAVENDER -> Look(ThemeGroup.NATURE, Corners.LEAF, Material.Flower, Playfair, Material.Flower)
    ColorPalette.RASPBERRY -> Look(ThemeGroup.FRUIT, Corners.BERRY, Material.Cookie9, Pacifico, Material.Cookie12)
    ColorPalette.SAGE -> Look(ThemeGroup.NATURE, Corners.LEAF, LeafBadgeShape, Lora)
    ColorPalette.TURQUOISE -> Look(ThemeGroup.WATER, Corners.PEBBLE, Material.Puffy, Comfortaa)
    ColorPalette.BLUEBERRY -> Look(ThemeGroup.FRUIT, Corners.PLUMP, CircleShape, Baloo)
    ColorPalette.PLUM -> Look(ThemeGroup.FRUIT, Corners.PLUMP, Material.Oval, Playfair)
    ColorPalette.FUCHSIA -> Look(ThemeGroup.NATURE, Corners.LEAF, Material.Flower, Pacifico, Material.Flower)
    ColorPalette.GRAPHITE -> Look(ThemeGroup.PATTERNS, Corners.SKETCH, sketchShape(12.dp), Caveat)
    ColorPalette.EMERALD -> Look(ThemeGroup.SPARKLE, Corners.CUT, Material.Gem, Playfair, OctagonShape)
    ColorPalette.LITTLE_FEET -> Look(ThemeGroup.ANIMALS, Corners.PEBBLE, Material.Oval, Baloo)
    ColorPalette.HEARTS -> Look(ThemeGroup.SPARKLE, Corners.SOFT, Material.Heart, Pacifico, Material.Cookie9)
    ColorPalette.STARS -> Look(ThemeGroup.SKY, Corners.SOFT, StarShape, Sniglet, Material.SoftBurst)
    ColorPalette.NIGHT_SKY -> Look(ThemeGroup.SKY, Corners.ROUND, StarShape, Josefin)
    ColorPalette.CLOUDS -> Look(ThemeGroup.SKY, Corners.PUFFY, Material.Puffy, Comfortaa, Material.Puffy)
    ColorPalette.BALLOONS -> Look(ThemeGroup.SKY, Corners.PLUMP, Material.Oval, Fredoka)
    ColorPalette.RAINBOW -> Look(ThemeGroup.SKY, Corners.ARCH, Material.Arch, Sniglet)
    ColorPalette.BUTTERFLIES -> Look(ThemeGroup.ANIMALS, Corners.LEAF, Material.Clover, Courgette, Material.Flower)
    ColorPalette.FLOWERS -> Look(ThemeGroup.NATURE, Corners.SCALLOP, Material.Flower, Pacifico, Material.Flower)
    ColorPalette.TEDDY_BEARS -> Look(ThemeGroup.ANIMALS, Corners.STITCHED, BearShape, Fredoka)
    ColorPalette.BUNNIES -> Look(ThemeGroup.ANIMALS, Corners.PLUMP, BunnyShape, Fredoka)
    ColorPalette.KITTENS -> Look(ThemeGroup.ANIMALS, Corners.SOFT, KittenShape, Baloo)
    ColorPalette.DUCKS -> Look(ThemeGroup.ANIMALS, Corners.WAVY, CircleShape, Fredoka)
    ColorPalette.FISH -> Look(ThemeGroup.ANIMALS, Corners.WAVY, Material.Cookie12, Baloo)
    ColorPalette.BIRDS -> Look(ThemeGroup.ANIMALS, Corners.LEAF, Material.Bun, Baloo)
    ColorPalette.PAWS -> Look(ThemeGroup.ANIMALS, Corners.SOFT, Material.Clover, Baloo)
    ColorPalette.SUNSHINE -> Look(ThemeGroup.SKY, Corners.SUNNY, Material.Sunny, Grandstander, Material.VerySunny)
    ColorPalette.RAINDROPS -> Look(ThemeGroup.WATER, Corners.DRIP, DropShape, Comfortaa)
    ColorPalette.SNOWFLAKES -> Look(ThemeGroup.SKY, Corners.SCALLOP, Material.Clover8, Comfortaa, Material.Cookie12)
    ColorPalette.SPARKLES -> Look(ThemeGroup.SPARKLE, Corners.SOFT, Material.SoftBurst, Grandstander, Material.SoftBurst)
    ColorPalette.CONFETTI -> Look(ThemeGroup.SPARKLE, Corners.TICKET, Material.Boom, Grandstander)
    ColorPalette.BUBBLES -> Look(ThemeGroup.WATER, Corners.BUBBLY, CircleShape, Fredoka)
    ColorPalette.POLKA_DOTS -> Look(ThemeGroup.PATTERNS, Corners.STITCHED, CircleShape, Fredoka)
    ColorPalette.LEAVES -> Look(ThemeGroup.NATURE, Corners.LEAF, LeafBadgeShape, PatrickHand)
    ColorPalette.TREES -> Look(ThemeGroup.NATURE, Corners.LEAF, Material.Clover, PatrickHand, Material.Cookie9)
    ColorPalette.MUSHROOMS -> Look(ThemeGroup.NATURE, Corners.ARCH, Material.Arch, PatrickHand)
    ColorPalette.CHERRIES -> Look(ThemeGroup.FRUIT, Corners.PLUMP, Material.Cookie7, Lobster)
    ColorPalette.APPLES -> Look(ThemeGroup.FRUIT, Corners.PLUMP, Material.Cookie4, Baloo)
    ColorPalette.CROWNS -> Look(ThemeGroup.SPARKLE, Corners.CUT, Material.Gem, Yeseva, OctagonShape)
    ColorPalette.SAILBOATS -> Look(ThemeGroup.WATER, Corners.WAVY, CircleShape, Lobster)
    ColorPalette.SAILOR -> Look(ThemeGroup.WATER, Corners.STITCHED, CircleShape, Lobster)
    ColorPalette.WAVES -> Look(ThemeGroup.WATER, Corners.WAVY, Material.Cookie12, Quicksand, Material.Cookie12)
    ColorPalette.ZIGZAG -> Look(ThemeGroup.PATTERNS, Corners.PINKED, Material.Boom, Righteous, Material.SoftBurst)
    ColorPalette.STRIPES -> Look(ThemeGroup.PATTERNS, Corners.SLANT, Material.Slanted, Righteous)
    ColorPalette.GINGHAM -> Look(ThemeGroup.PATTERNS, Corners.STITCHED, Material.Square, Fredoka)
    ColorPalette.TRIANGLES -> Look(ThemeGroup.PATTERNS, Corners.CUT, Material.Triangle, Righteous, OctagonShape)
    ColorPalette.DIAMONDS -> Look(ThemeGroup.PATTERNS, Corners.HEX, Material.Diamond, Yeseva, OctagonShape)
    ColorPalette.HONEYCOMB -> Look(ThemeGroup.PATTERNS, Corners.HEX, HexagonShape, Baloo, HexagonShape)
    ColorPalette.CHRISTMAS -> Look(ThemeGroup.SEASONS, Corners.ROUND, StarShape, Lora, Material.Cookie12)
    ColorPalette.GINGERBREAD -> Look(ThemeGroup.SEASONS, Corners.STITCHED, Material.Cookie9, Fredoka, Material.Cookie9)
    ColorPalette.SNOWMEN -> Look(ThemeGroup.SEASONS, Corners.SOFT, CircleShape, Nunito)
    ColorPalette.EASTER -> Look(ThemeGroup.SEASONS, Corners.PLUMP, Material.Oval, Baloo)
    ColorPalette.PUSSY_WILLOW -> Look(ThemeGroup.SEASONS, Corners.LEAF, LeafBadgeShape, Playfair)
    ColorPalette.TULIPS -> Look(ThemeGroup.SEASONS, Corners.SOFT, Material.Flower, Comfortaa)
    ColorPalette.PUMPKINS -> Look(ThemeGroup.SEASONS, Corners.PLUMP, Material.Cookie9, PatrickHand)
    ColorPalette.BOHO -> Look(ThemeGroup.CALM, Corners.ARCH, Material.Arch, Josefin)
    ColorPalette.MOUNTAINS -> Look(ThemeGroup.CALM, Corners.ROUND, Material.Triangle, Quicksand)
    ColorPalette.SPACE -> Look(ThemeGroup.CALM, Corners.SOFT, CircleShape, Righteous)
    ColorPalette.WHALES -> Look(ThemeGroup.CALM, Corners.WAVY, Material.Cookie12, Nunito)
    ColorPalette.DANDELIONS -> Look(ThemeGroup.CALM, Corners.ROUND, Material.SoftBurst, Quicksand)
    ColorPalette.CACTI -> Look(ThemeGroup.CALM, Corners.SOFT, Material.Pill, Comfortaa)
    ColorPalette.LEMONS -> Look(ThemeGroup.CALM, Corners.PLUMP, Material.Oval, Fredoka)
    ColorPalette.FOXES -> Look(ThemeGroup.CALM, Corners.LEAF, KittenShape, Baloo)
}

/**
 * The theme's look, or with [plain] its ordinary shapes: rounded corners, round badges and plates. Its
 * group and fonts stay either way.
 */
internal fun lookOf(palette: ColorPalette, plain: Boolean): Look {
    if (!plain) return lookOf(palette)
    // Kept, as the look is a key: the same one each time spares the screens redrawing.
    return plainLooks.getOrPut(palette) {
        val look = lookOf(palette)
        Look(look.group, Corners.ROUND, CircleShape, look.font)
    }
}

private val plainLooks = ConcurrentHashMap<ColorPalette, Look>()

/** The look of the theme in use. */
internal val LocalLook = staticCompositionLocalOf { lookOf(ColorPalette.FOREST) }

/** How much bigger than the day's ring its [Look.plate] is drawn, so the ring fits inside the shape. */
internal val Look.plateFactor: Float
    get() = when (val shape = plate) {
        is PolygonShape -> 1.05f / (2 * shape.inner)
        else -> 1.09f
    }

private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.font_provider_certs,
)

private val families = ConcurrentHashMap<Pair<String, FontWeight>, FontFamily>()

/** A Google font in one weight; until it is there, the phone's own font in that weight. */
internal fun googleFamily(name: String, weight: FontWeight): FontFamily = families.getOrPut(name to weight) {
    FontFamily(Font(GoogleFont(name, bestEffort = true), fontProvider, weight))
}

/**
 * The app's type with the theme's fonts: its own in headings, titles and buttons, the one for numbers in
 * the countdown, the tiles and other short labels; body text keeps the phone's font.
 */
internal fun typographyOf(look: Look, base: Typography): Typography {
    val title = googleFamily(look.font.name, look.font.weight)
    val numbers = googleFamily(look.font.numbers, look.font.numbersWeight)
    val font = look.font
    fun TextUnit.scaled(scale: Float) = if (isSpecified) this * scale else this
    fun TextStyle.scaled(scale: Float) = if (scale == 1f) this else copy(fontSize = fontSize.scaled(scale), lineHeight = lineHeight.scaled(scale))
    fun TextStyle.titled() = copy(fontFamily = title, fontWeight = font.weight).scaled(font.scale)
    // The numbers' own font, when there is one, keeps its size.
    fun TextStyle.counted() = copy(fontFamily = numbers, fontWeight = font.numbersWeight).scaled(if (font.numbers == font.name) font.scale else 1f)
    return base.copy(
        displayLarge = base.displayLarge.counted(),
        displayMedium = base.displayMedium.counted(),
        displaySmall = base.displaySmall.counted(),
        headlineLarge = base.headlineLarge.titled(),
        headlineMedium = base.headlineMedium.titled(),
        headlineSmall = base.headlineSmall.titled(),
        titleLarge = base.titleLarge.titled(),
        titleMedium = base.titleMedium.counted(),
        titleSmall = base.titleSmall.counted(),
        labelLarge = base.labelLarge.titled(),
    )
}

/** Material's shapes (dialogs, menus, the button that adds a change): only round or cut corners fit there. */
internal fun materialShapesOf(corners: Corners): Shapes = when (corners) {
    Corners.CUT, Corners.HEX, Corners.PINKED, Corners.SLANT -> Shapes(
        extraSmall = CutCornerShape(4.dp),
        small = CutCornerShape(8.dp),
        medium = CutCornerShape(12.dp),
        large = CutCornerShape(16.dp),
        extraLarge = CutCornerShape(22.dp),
    )
    Corners.LEAF -> Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(topStart = 22.dp, topEnd = 6.dp, bottomEnd = 22.dp, bottomStart = 6.dp),
        large = RoundedCornerShape(topStart = 28.dp, topEnd = 8.dp, bottomEnd = 28.dp, bottomStart = 8.dp),
        extraLarge = RoundedCornerShape(topStart = 36.dp, topEnd = 10.dp, bottomEnd = 36.dp, bottomStart = 10.dp),
    )
    Corners.SOFT, Corners.SCALLOP, Corners.BUBBLY, Corners.PUFFY, Corners.SUNNY, Corners.BERRY, Corners.PLUMP, Corners.ARCH -> Shapes(
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(32.dp),
        extraLarge = RoundedCornerShape(36.dp),
    )
    else -> Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(28.dp),
    )
}
