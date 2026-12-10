package app.clubfootsteps.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import app.clubfootsteps.data.ColorPalette
import java.util.concurrent.ConcurrentHashMap

/**
 * The colours that change with the palette: the palette's own colour (braces on, buttons, links) and the
 * backgrounds, text and outlines tinted with it. Braces off, over the limit and errors look the same in
 * every palette, so they always mean the same thing.
 *
 * Forest is the original design. Every other palette is derived from it in OKLCH (see [PaletteSpec]): its
 * brand colours take the palette's hue and its neutrals the palette's tint, keeping Forest's lightness,
 * so text keeps the same contrast (PaletteTest checks it). Mint, Ocean, Lavender and Raspberry were
 * derived that way once and are kept as they were.
 */
internal class Tones(
    /** Braces on, filled buttons, links and switches. */
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    /** Snackbar actions. */
    val inversePrimary: Color,
    /** Chip and widget background while the braces are on. */
    val onStateContainer: Color,
    /** Text on [onStateContainer]. */
    val onStateContent: Color,
    /** The widget’s “Put braces on” button, under white text. */
    val widgetButton: Color,
    /** Screens and the surface of most components. */
    val background: Color,
    val onBackground: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val surfaceBright: Color,
    val surfaceDim: Color,
    /** Paused tracking in the timeline and chart. */
    val paused: Color,
    val pausedContainer: Color,
    /** The empty part of the ring, timeline and chart bars. */
    val track: Color,
)

internal fun tonesOf(palette: ColorPalette, dark: Boolean): Tones = when (palette) {
    ColorPalette.FOREST -> if (dark) ForestDark else ForestLight
    ColorPalette.MINT -> if (dark) MintDark else MintLight
    ColorPalette.OCEAN -> if (dark) OceanDark else OceanLight
    ColorPalette.LAVENDER -> if (dark) LavenderDark else LavenderLight
    ColorPalette.RASPBERRY -> if (dark) RaspberryDark else RaspberryLight
    else -> derived.getOrPut(palette to dark) { derive(specOf(palette), dark) }
}

private val derived = ConcurrentHashMap<Pair<ColorPalette, Boolean>, Tones>()

/** Forest's colours in the palette's hues: brand colours in [PaletteSpec.hue], neutrals in its tint. */
private fun derive(spec: PaletteSpec, dark: Boolean): Tones {
    val f = if (dark) ForestDark else ForestLight
    fun brand(color: Color) = recolor(color, spec.hue, spec.chroma)
    fun neutral(color: Color) = recolor(color, spec.tintHue, spec.tint)
    // Over a light picture, links and headings need a little more contrast than over a plain background,
    // so the palette's own colour is a shade darker there; the picture's inks can then be stronger.
    fun deeper(color: Color) = if (spec.pattern != null && !dark) recolor(color, spec.hue, spec.chroma, lighter = -0.035) else brand(color)
    return Tones(
        primary = deeper(f.primary),
        onPrimary = brand(f.onPrimary),
        primaryContainer = brand(f.primaryContainer),
        onPrimaryContainer = brand(f.onPrimaryContainer),
        inversePrimary = brand(f.inversePrimary),
        onStateContainer = brand(f.onStateContainer),
        onStateContent = brand(f.onStateContent),
        widgetButton = deeper(f.widgetButton),
        background = neutral(f.background),
        onBackground = neutral(f.onBackground),
        surfaceVariant = neutral(f.surfaceVariant),
        onSurfaceVariant = neutral(f.onSurfaceVariant),
        surfaceContainerLowest = neutral(f.surfaceContainerLowest),
        surfaceContainerLow = neutral(f.surfaceContainerLow),
        surfaceContainer = neutral(f.surfaceContainer),
        surfaceContainerHigh = neutral(f.surfaceContainerHigh),
        surfaceContainerHighest = neutral(f.surfaceContainerHighest),
        outline = neutral(f.outline),
        outlineVariant = neutral(f.outlineVariant),
        inverseSurface = neutral(f.inverseSurface),
        inverseOnSurface = neutral(f.inverseOnSurface),
        surfaceBright = neutral(f.surfaceBright),
        surfaceDim = neutral(f.surfaceDim),
        paused = neutral(f.paused),
        pausedContainer = neutral(f.pausedContainer),
        track = neutral(f.track),
    )
}

/**
 * The same lightness (plus [lighter]) in another hue, with [chroma] times the colour's own chroma.
 * White stays white.
 */
private fun recolor(color: Color, hue: Double, chroma: Double, lighter: Double = 0.0): Color {
    val o = color.toOklch()
    if (o.c < 0.002) return color
    return Oklch(o.l + lighter, o.c * chroma, hue).toColor()
}

/** Secondary colours (the navigation bar's highlight, tonal chips): Forest's warm ones, or in the accent. */
private class Secondaries(val secondary: Color, val onSecondary: Color, val container: Color, val onContainer: Color)

private val ForestSecondaryLight = Secondaries(Color(0xFF9A5B22), Color.White, Color(0xFFFBE3CC), Color(0xFF3A1E05))
private val ForestSecondaryDark = Secondaries(Color(0xFFF2B67C), Color(0xFF4A2706), Color(0xFF6B3F14), Color(0xFFFFDCBE))

private fun secondariesOf(palette: ColorPalette, dark: Boolean): Secondaries {
    val forest = if (dark) ForestSecondaryDark else ForestSecondaryLight
    val spec = specOf(palette)
    val hue = spec.accentHue ?: return forest
    fun accent(color: Color) = recolor(color, hue, spec.accentChroma)
    return Secondaries(accent(forest.secondary), accent(forest.onSecondary), accent(forest.container), accent(forest.onContainer))
}

/** The screen background: the palette's colour and, in palettes with a picture, its pattern and inks. */
@Immutable
internal class Backdrop(val color: Color, val pattern: Pattern?, val inks: List<Color>)

private val backdrops = ConcurrentHashMap<Pair<ColorPalette, Boolean>, Backdrop>()

internal fun backdropOf(palette: ColorPalette, dark: Boolean): Backdrop = backdrops.getOrPut(palette to dark) {
    val tones = tonesOf(palette, dark)
    val pattern = specOf(palette).pattern
    Backdrop(tones.background, pattern, pattern?.inks?.map { inkColor(it, tones, dark) }.orEmpty())
}

/**
 * An ink as far from the background as text over it allows: secondary text and links keep 4.5:1 and
 * body text 7:1, as on the plain background. Inks are a little darker than the background in light
 * palettes and lighter in dark ones.
 */
private fun inkColor(ink: Ink, tones: Tones, dark: Boolean): Color {
    val background = tones.background.toOklch().l
    fun readable(color: Color) = contrast(tones.onSurfaceVariant, color) >= 4.6 &&
        contrast(tones.primary, color) >= 4.6 &&
        contrast(tones.onBackground, color) >= 7.2
    var lightness = if (dark) background + 0.08 else background - 0.065
    // Dark colours look stronger than light ones of the same chroma: a little less keeps them calm.
    val chroma = if (dark) ink.chroma * 0.75 else ink.chroma
    while (true) {
        val color = Oklch(lightness, chroma, ink.hue).toColor()
        val closest = if (dark) lightness <= background + 0.01 else lightness >= background - 0.01
        if (readable(color) || closest) return color
        lightness += if (dark) -0.005 else 0.005
    }
}

/** WCAG 2 contrast ratio. */
internal fun contrast(a: Color, b: Color): Double {
    val la = a.luminance().toDouble()
    val lb = b.luminance().toDouble()
    return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
}

internal fun colorSchemeOf(palette: ColorPalette, dark: Boolean): ColorScheme {
    val t = tonesOf(palette, dark)
    val s = secondariesOf(palette, dark)
    return if (dark) {
        darkColorScheme(
            primary = t.primary,
            onPrimary = t.onPrimary,
            primaryContainer = t.primaryContainer,
            onPrimaryContainer = t.onPrimaryContainer,
            secondary = s.secondary,
            onSecondary = s.onSecondary,
            secondaryContainer = s.container,
            onSecondaryContainer = s.onContainer,
            tertiary = Color(0xFFE2B6CC),
            onTertiary = Color(0xFF432A39),
            tertiaryContainer = Color(0xFF5B3F4F),
            onTertiaryContainer = Color(0xFFFFD8E8),
            background = t.background,
            onBackground = t.onBackground,
            surface = t.background,
            onSurface = t.onBackground,
            surfaceVariant = t.surfaceVariant,
            onSurfaceVariant = t.onSurfaceVariant,
            surfaceContainerLowest = t.surfaceContainerLowest,
            surfaceContainerLow = t.surfaceContainerLow,
            surfaceContainer = t.surfaceContainer,
            surfaceContainerHigh = t.surfaceContainerHigh,
            surfaceContainerHighest = t.surfaceContainerHighest,
            outline = t.outline,
            outlineVariant = t.outlineVariant,
            inverseSurface = t.inverseSurface,
            inverseOnSurface = t.inverseOnSurface,
            inversePrimary = t.inversePrimary,
            surfaceTint = t.primary,
            surfaceBright = t.surfaceBright,
            surfaceDim = t.surfaceDim,
            error = Color(0xFFF2B8B5),
            onError = Color(0xFF601410),
            errorContainer = Color(0xFF8C1D18),
            onErrorContainer = Color(0xFFF9DEDC),
            scrim = Color.Black,
        )
    } else {
        lightColorScheme(
            primary = t.primary,
            onPrimary = t.onPrimary,
            primaryContainer = t.primaryContainer,
            onPrimaryContainer = t.onPrimaryContainer,
            secondary = s.secondary,
            onSecondary = s.onSecondary,
            secondaryContainer = s.container,
            onSecondaryContainer = s.onContainer,
            tertiary = Color(0xFF8A5A73),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFF6DDEA),
            onTertiaryContainer = Color(0xFF3A1A2C),
            background = t.background,
            onBackground = t.onBackground,
            surface = t.background,
            onSurface = t.onBackground,
            surfaceVariant = t.surfaceVariant,
            onSurfaceVariant = t.onSurfaceVariant,
            surfaceContainerLowest = t.surfaceContainerLowest,
            surfaceContainerLow = t.surfaceContainerLow,
            surfaceContainer = t.surfaceContainer,
            surfaceContainerHigh = t.surfaceContainerHigh,
            surfaceContainerHighest = t.surfaceContainerHighest,
            outline = t.outline,
            outlineVariant = t.outlineVariant,
            inverseSurface = t.inverseSurface,
            inverseOnSurface = t.inverseOnSurface,
            inversePrimary = t.inversePrimary,
            surfaceTint = t.primary,
            surfaceBright = t.surfaceBright,
            surfaceDim = t.surfaceDim,
            error = Color(0xFFB3261E),
            onError = Color.White,
            errorContainer = Color(0xFFF9DEDC),
            onErrorContainer = Color(0xFF410E0B),
            scrim = Color.Black,
        )
    }
}

internal fun statusColorsOf(palette: ColorPalette, dark: Boolean): StatusColors {
    val t = tonesOf(palette, dark)
    return if (dark) {
        StatusColors(
            on = t.primary,
            onContainer = t.onStateContainer,
            onContent = t.onStateContent,
            off = Color(0xFFF2B67C),
            offContainer = Color(0xFF45301B),
            offContent = Color(0xFFFFDDBF),
            over = Color(0xFFF2A193),
            overContainer = Color(0xFF4A231D),
            overContent = Color(0xFFFFDAD3),
            paused = t.paused,
            pausedContainer = t.pausedContainer,
            track = t.track,
        )
    } else {
        StatusColors(
            on = t.primary,
            onContainer = t.onStateContainer,
            onContent = t.onStateContent,
            off = Color(0xFFD08A3E),
            offContainer = Color(0xFFFBE7D3),
            offContent = Color(0xFF5A3208),
            over = Color(0xFFC24A3A),
            overContainer = Color(0xFFF9DCD6),
            overContent = Color(0xFF5C150C),
            paused = t.paused,
            pausedContainer = t.pausedContainer,
            track = t.track,
        )
    }
}

/** The widget's “Take braces off” button keeps the same orange in every palette. */
internal val WidgetButtonOff = Color(0xFFB4652A)

private val ForestLight = Tones(
    primary = Color(0xFF3D7A5A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EBDD),
    onPrimaryContainer = Color(0xFF0F2E1D),
    inversePrimary = Color(0xFF8FD1AA),
    onStateContainer = Color(0xFFDDEFE4),
    onStateContent = Color(0xFF123524),
    widgetButton = Color(0xFF3D7A5A),
    background = Color(0xFFFAF6F1),
    onBackground = Color(0xFF2A2420),
    surfaceVariant = Color(0xFFEFE7DF),
    onSurfaceVariant = Color(0xFF665C55),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F0E9),
    surfaceContainer = Color(0xFFF2EBE3),
    surfaceContainerHigh = Color(0xFFECE4DB),
    surfaceContainerHighest = Color(0xFFE6DDD3),
    outline = Color(0xFF9C918A),
    outlineVariant = Color(0xFFDDD3CA),
    inverseSurface = Color(0xFF352F2B),
    inverseOnSurface = Color(0xFFF7EFE8),
    surfaceBright = Color(0xFFFFFBF7),
    surfaceDim = Color(0xFFE2D9CF),
    paused = Color(0xFFCFC6BE),
    pausedContainer = Color(0xFFF1EAE2),
    track = Color(0xFFECE4DB),
)

private val ForestDark = Tones(
    primary = Color(0xFF8FD1AA),
    onPrimary = Color(0xFF003920),
    primaryContainer = Color(0xFF1F5238),
    onPrimaryContainer = Color(0xFFABEEC5),
    inversePrimary = Color(0xFF3D7A5A),
    onStateContainer = Color(0xFF1F3A2B),
    onStateContent = Color(0xFFC6F0D6),
    widgetButton = Color(0xFF3F8A63),
    background = Color(0xFF15120F),
    onBackground = Color(0xFFECE5DE),
    surfaceVariant = Color(0xFF3A3430),
    onSurfaceVariant = Color(0xFFCFC5BD),
    surfaceContainerLowest = Color(0xFF100D0B),
    surfaceContainerLow = Color(0xFF1D1916),
    surfaceContainer = Color(0xFF221E1A),
    surfaceContainerHigh = Color(0xFF2C2723),
    surfaceContainerHighest = Color(0xFF37312C),
    outline = Color(0xFF998F88),
    outlineVariant = Color(0xFF4C4540),
    inverseSurface = Color(0xFFECE5DE),
    inverseOnSurface = Color(0xFF2A2420),
    surfaceBright = Color(0xFF3B3531),
    surfaceDim = Color(0xFF15120F),
    paused = Color(0xFF5E5650),
    pausedContainer = Color(0xFF2C2723),
    track = Color(0xFF2E2925),
)

private val MintLight = Tones(
    primary = Color(0xFF1F7A78),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFEBE9),
    onPrimaryContainer = Color(0xFF002E2C),
    inversePrimary = Color(0xFF78D2CD),
    onStateContainer = Color(0xFFD8EFEE),
    onStateContent = Color(0xFF003534),
    widgetButton = Color(0xFF1F7A78),
    background = Color(0xFFF1F8F8),
    onBackground = Color(0xFF1F2727),
    surfaceVariant = Color(0xFFDFECEB),
    onSurfaceVariant = Color(0xFF546161),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFE9F4F3),
    surfaceContainer = Color(0xFFE3EFEF),
    surfaceContainerHigh = Color(0xFFDBE9E8),
    surfaceContainerHighest = Color(0xFFD3E2E2),
    outline = Color(0xFF889796),
    outlineVariant = Color(0xFFC9D9D8),
    inverseSurface = Color(0xFF2A3232),
    inverseOnSurface = Color(0xFFE7F3F3),
    surfaceBright = Color(0xFFF7FDFD),
    surfaceDim = Color(0xFFCFDEDE),
    paused = Color(0xFFBDCBCB),
    pausedContainer = Color(0xFFE2EEEE),
    track = Color(0xFFDBE9E8),
)

private val MintDark = Tones(
    primary = Color(0xFF78D2CD),
    onPrimary = Color(0xFF003735),
    primaryContainer = Color(0xFF005250),
    onPrimaryContainer = Color(0xFF94EFE9),
    inversePrimary = Color(0xFF107472),
    onStateContainer = Color(0xFF143A39),
    onStateContent = Color(0xFFBAF1ED),
    widgetButton = Color(0xFF0B8A87),
    background = Color(0xFF0F1414),
    onBackground = Color(0xFFDEE9E9),
    surfaceVariant = Color(0xFF2F3737),
    onSurfaceVariant = Color(0xFFBCCACA),
    surfaceContainerLowest = Color(0xFF0B0F0F),
    surfaceContainerLow = Color(0xFF151B1B),
    surfaceContainer = Color(0xFF1A2020),
    surfaceContainerHigh = Color(0xFF222A2A),
    surfaceContainerHighest = Color(0xFF2B3434),
    outline = Color(0xFF879494),
    outlineVariant = Color(0xFF3F4949),
    inverseSurface = Color(0xFFDEE9E9),
    inverseOnSurface = Color(0xFF1F2727),
    surfaceBright = Color(0xFF303838),
    surfaceDim = Color(0xFF0F1414),
    paused = Color(0xFF4F5A5A),
    pausedContainer = Color(0xFF222A2A),
    track = Color(0xFF242C2C),
)

private val OceanLight = Tones(
    primary = Color(0xFF436E9E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5E7FA),
    onPrimaryContainer = Color(0xFF102840),
    inversePrimary = Color(0xFF91C4FC),
    onStateContainer = Color(0xFFDEEBFC),
    onStateContent = Color(0xFF172E49),
    widgetButton = Color(0xFF436E9E),
    background = Color(0xFFF3F7FC),
    onBackground = Color(0xFF21262B),
    surfaceVariant = Color(0xFFE2E9F2),
    onSurfaceVariant = Color(0xFF575F68),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFECF2F9),
    surfaceContainer = Color(0xFFE6EDF5),
    surfaceContainerHigh = Color(0xFFDEE6EF),
    surfaceContainerHighest = Color(0xFFD7E0EA),
    outline = Color(0xFF8C949E),
    outlineVariant = Color(0xFFCDD6E0),
    inverseSurface = Color(0xFF2C3136),
    inverseOnSurface = Color(0xFFEAF1F9),
    surfaceBright = Color(0xFFF9FCFF),
    surfaceDim = Color(0xFFD3DCE6),
    paused = Color(0xFFC1C9D1),
    pausedContainer = Color(0xFFE5ECF4),
    track = Color(0xFFDEE6EF),
)

private val OceanDark = Tones(
    primary = Color(0xFF91C4FC),
    onPrimary = Color(0xFF083054),
    primaryContainer = Color(0xFF24496F),
    onPrimaryContainer = Color(0xFFC2DFFF),
    inversePrimary = Color(0xFF3F6A96),
    onStateContainer = Color(0xFF21354B),
    onStateContent = Color(0xFFD1E7FF),
    widgetButton = Color(0xFF467CB6),
    background = Color(0xFF101316),
    onBackground = Color(0xFFE0E7EE),
    surfaceVariant = Color(0xFF31363B),
    onSurfaceVariant = Color(0xFFC0C8D1),
    surfaceContainerLowest = Color(0xFF0C0E10),
    surfaceContainerLow = Color(0xFF171A1E),
    surfaceContainer = Color(0xFF1B1F23),
    surfaceContainerHigh = Color(0xFF24292D),
    surfaceContainerHighest = Color(0xFF2E3338),
    outline = Color(0xFF8A929B),
    outlineVariant = Color(0xFF42474D),
    inverseSurface = Color(0xFFE0E7EE),
    inverseOnSurface = Color(0xFF21262B),
    surfaceBright = Color(0xFF32373C),
    surfaceDim = Color(0xFF101316),
    paused = Color(0xFF525960),
    pausedContainer = Color(0xFF24292D),
    track = Color(0xFF262B2F),
)

private val LavenderLight = Tones(
    primary = Color(0xFF755F95),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8E0F7),
    onPrimaryContainer = Color(0xFF2B213C),
    inversePrimary = Color(0xFFC9B2F2),
    onStateContainer = Color(0xFFEDE6F8),
    onStateContent = Color(0xFF332643),
    widgetButton = Color(0xFF755F95),
    background = Color(0xFFF8F5FB),
    onBackground = Color(0xFF27242A),
    surfaceVariant = Color(0xFFEAE6F0),
    onSurfaceVariant = Color(0xFF605C66),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3EFF7),
    surfaceContainer = Color(0xFFEEEAF4),
    surfaceContainerHigh = Color(0xFFE8E3EE),
    surfaceContainerHighest = Color(0xFFE1DCE8),
    outline = Color(0xFF96919C),
    outlineVariant = Color(0xFFD7D2DE),
    inverseSurface = Color(0xFF322F35),
    inverseOnSurface = Color(0xFFF2EFF8),
    surfaceBright = Color(0xFFFDFBFF),
    surfaceDim = Color(0xFFDDD8E4),
    paused = Color(0xFFCAC6D0),
    pausedContainer = Color(0xFFEDE9F3),
    track = Color(0xFFE8E3EE),
)

private val LavenderDark = Tones(
    primary = Color(0xFFC9B2F2),
    onPrimary = Color(0xFF35244E),
    primaryContainer = Color(0xFF4E3C68),
    onPrimaryContainer = Color(0xFFE2D3FF),
    inversePrimary = Color(0xFF735D91),
    onStateContainer = Color(0xFF372E47),
    onStateContent = Color(0xFFE9DDFF),
    widgetButton = Color(0xFF846AAB),
    background = Color(0xFF131215),
    onBackground = Color(0xFFE8E4ED),
    surfaceVariant = Color(0xFF37343A),
    onSurfaceVariant = Color(0xFFC9C5D0),
    surfaceContainerLowest = Color(0xFF0E0D10),
    surfaceContainerLow = Color(0xFF1B191D),
    surfaceContainer = Color(0xFF201E23),
    surfaceContainerHigh = Color(0xFF29272C),
    surfaceContainerHighest = Color(0xFF343137),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF48454C),
    inverseSurface = Color(0xFFE8E4ED),
    inverseOnSurface = Color(0xFF27242A),
    surfaceBright = Color(0xFF38353B),
    surfaceDim = Color(0xFF131215),
    paused = Color(0xFF59565E),
    pausedContainer = Color(0xFF29272C),
    track = Color(0xFF2B292E),
)

private val RaspberryLight = Tones(
    primary = Color(0xFF9C4E70),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBDAE7),
    onPrimaryContainer = Color(0xFF3E172A),
    inversePrimary = Color(0xFFFA9FC6),
    onStateContainer = Color(0xFFFDE1EB),
    onStateContent = Color(0xFF471C2F),
    widgetButton = Color(0xFF9C4E70),
    background = Color(0xFFFCF5F6),
    onBackground = Color(0xFF2B2324),
    surfaceVariant = Color(0xFFF1E5E7),
    onSurfaceVariant = Color(0xFF675A5C),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8EEEF),
    surfaceContainer = Color(0xFFF5E9EA),
    surfaceContainerHigh = Color(0xFFEFE2E3),
    surfaceContainerHighest = Color(0xFFE9DADC),
    outline = Color(0xFF9D8F91),
    outlineVariant = Color(0xFFDFD1D3),
    inverseSurface = Color(0xFF362E2F),
    inverseOnSurface = Color(0xFFF9EDEF),
    surfaceBright = Color(0xFFFFFAFB),
    surfaceDim = Color(0xFFE5D6D8),
    paused = Color(0xFFD1C4C6),
    pausedContainer = Color(0xFFF4E8E9),
    track = Color(0xFFEFE2E3),
)

private val RaspberryDark = Tones(
    primary = Color(0xFFFA9FC6),
    onPrimary = Color(0xFF501433),
    primaryContainer = Color(0xFF6C2E4B),
    onPrimaryContainer = Color(0xFFFFCBE0),
    inversePrimary = Color(0xFF9A4D6F),
    onStateContainer = Color(0xFF4A2635),
    onStateContent = Color(0xFFFFD8E7),
    widgetButton = Color(0xFFB2547F),
    background = Color(0xFF161112),
    onBackground = Color(0xFFEEE3E5),
    surfaceVariant = Color(0xFF3B3334),
    onSurfaceVariant = Color(0xFFD1C3C5),
    surfaceContainerLowest = Color(0xFF100D0D),
    surfaceContainerLow = Color(0xFF1E1819),
    surfaceContainer = Color(0xFF231D1E),
    surfaceContainerHigh = Color(0xFF2D2627),
    surfaceContainerHighest = Color(0xFF383031),
    outline = Color(0xFF9A8D8F),
    outlineVariant = Color(0xFF4D4445),
    inverseSurface = Color(0xFFEEE3E5),
    inverseOnSurface = Color(0xFF2B2324),
    surfaceBright = Color(0xFF3C3435),
    surfaceDim = Color(0xFF161112),
    paused = Color(0xFF5F5556),
    pausedContainer = Color(0xFF2D2627),
    track = Color(0xFF2F2829),
)
