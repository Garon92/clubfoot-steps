package app.clubfootsteps.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.Extra
import app.clubfootsteps.ui.theme.FrameInk
import app.clubfootsteps.ui.theme.FramePart
import app.clubfootsteps.ui.theme.LocalLook
import app.clubfootsteps.ui.theme.LocalPalette
import app.clubfootsteps.ui.theme.LocalSkin
import app.clubfootsteps.ui.theme.WithExtraShape
import app.clubfootsteps.ui.theme.colorSchemeOf
import app.clubfootsteps.ui.theme.contrast
import app.clubfootsteps.ui.theme.darkWallpaper
import app.clubfootsteps.ui.theme.frameInside
import app.clubfootsteps.ui.theme.frameOutside
import app.clubfootsteps.ui.theme.oklch
import java.util.concurrent.ConcurrentHashMap

/*
 * Cards, tags and the navigation bar in the theme's shapes, over its wallpaper. No text sits on the
 * wallpaper itself: it is always on one of these, a little see-through, so it reads as well as on a plain
 * background.
 */

/**
 * How opaque cards, tags and plates are: the wallpaper shows a little through them. By day less, as dark
 * spots of the wallpaper under a light card would take from its text's contrast.
 */
fun cardAlpha(dark: Boolean): Float = if (dark) 0.88f else 0.94f

/** The colour of cards, tags and plates over the wallpaper. */
@Composable
fun cardColor(): Color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = cardAlpha(LocalDarkTheme.current))

/** The colours of the decorations of the theme's frames: their edges, seams, stamps and stickers. */
@Composable
internal fun frameInk(): FrameInk {
    val scheme = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    return remember(scheme, dark) { frameInkOf(scheme, dark) }
}

/** [frameInk] outside the app's screens: the widget's card. */
internal fun frameInkOf(scheme: ColorScheme, dark: Boolean) = FrameInk(
    line = scheme.outlineVariant.copy(alpha = if (dark) 0.5f else 0.7f),
    accent = scheme.primary.copy(alpha = 0.6f),
    pencil = scheme.onSurfaceVariant.copy(alpha = 0.75f),
    surface = scheme.surfaceContainerLow,
    detail = scheme.primary.copy(alpha = 0.3f),
    dark = dark,
)

/**
 * The colour of a card's faint pattern (ruled paper, gingham, stripes): at night a little darker than the
 * card, which only helps its light text; by day a touch of the theme's colour, as much as leaves its text,
 * where two stripes cross, 4.5:1 on any card (over the darkest wallpaper, over white, a dialog).
 */
internal fun cardPatternColor(palette: ColorPalette, dark: Boolean): Color = patternColors.getOrPut(palette to dark) {
    if (dark) return@getOrPut Color.Black.copy(alpha = CardPatternNight)
    val scheme = colorSchemeOf(palette, false)
    val darkest = if (palette.darkWallpaper) Color.Black else oklch(0.3, 0.0, 0.0)
    val cards = listOf(darkest, Color.White).map { scheme.surfaceContainerLow.copy(alpha = cardAlpha(false)).compositeOver(it) } +
        scheme.surfaceContainerHigh
    fun readable(alpha: Float): Boolean {
        val pattern = scheme.primary.copy(alpha = alpha)
        return cards.all { card ->
            val crossed = pattern.compositeOver(pattern.compositeOver(card))
            contrast(scheme.onSurfaceVariant, crossed) >= 4.52 && contrast(scheme.onSurface, crossed) >= 4.52
        }
    }
    var low = 0f
    var high = CardPatternDay
    if (readable(high)) {
        low = high
    } else {
        repeat(14) {
            val mid = (low + high) / 2
            if (readable(mid)) low = mid else high = mid
        }
    }
    scheme.primary.copy(alpha = low)
}

private val patternColors = ConcurrentHashMap<Pair<ColorPalette, Boolean>, Color>()

private const val CardPatternDay = 0.07f
private const val CardPatternNight = 0.2f

/**
 * A card cut to the theme's shape ([small] for tiles), a little see-through over the wallpaper, edged the
 * theme's way (a seam, hearts, a rope), with its pattern, snow on top or a sticker on its corner.
 */
@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    small: Boolean = false,
    onClick: (() -> Unit)? = null,
    color: Color = cardColor(),
    content: @Composable () -> Unit,
) {
    val look = LocalLook.current
    val skin = LocalSkin.current
    val shape = if (small) look.corners.tile else look.corners.card
    val part = if (small) FramePart.TILE else FramePart.CARD
    val ink = frameInk()
    val pattern = cardPatternColor(LocalPalette.current, ink.dark)
    val framed = modifier.frameOutside(skin, part, shape, ink)
    val inside: @Composable () -> Unit = {
        Box(Modifier.frameInside(skin, part, shape, ink, skin.card, pattern), propagateMinConstraints = true) { content() }
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = framed, shape = shape, color = color, content = inside)
    } else {
        Surface(modifier = framed, shape = shape, color = color, content = inside)
    }
}

/** How far what the theme's titles wear (ears, a crown, a stem) sticks out above them: room to leave above a title at the top of a screen. */
@Composable
fun tagReach(): Dp = 44.dp * LocalSkin.current.tag.above

/** How far what the theme's titles wear (dripping honey, grass) sticks out below them. */
@Composable
fun tagReachBelow(): Dp = 44.dp * LocalSkin.current.tag.below

/** The shape of the theme's titles: with a bear's ears, a crown's place, a fish's tail, … */
@Composable
internal fun tagShape(): Shape {
    val look = LocalLook.current
    val skin = LocalSkin.current
    return remember(look, skin) { if (skin.tag == Extra.NONE) look.corners.tag else WithExtraShape(look.corners.tag, skin.tag) }
}

/** A small label or a title on a tag of the theme's shape, so it reads over the wallpaper. */
@Composable
fun Tag(
    modifier: Modifier = Modifier,
    padding: Dp = 12.dp,
    color: Color = cardColor(),
    content: @Composable () -> Unit,
) {
    val skin = LocalSkin.current
    val shape = tagShape()
    val ink = frameInk()
    Surface(modifier = modifier.frameOutside(skin, FramePart.TAG, shape, ink), shape = shape, color = color) {
        Box(
            Modifier
                .frameInside(skin, FramePart.TAG, shape, ink)
                .padding(horizontal = padding, vertical = 6.dp),
        ) { content() }
    }
}

/** A short call to act ("Allow") on a tag in the theme's colour. */
@Composable
fun ActionTag(text: String, modifier: Modifier = Modifier) {
    Tag(modifier, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

/** A short explanation on a small card, so it reads over the wallpaper. */
@Composable
fun Note(text: String, modifier: Modifier = Modifier) {
    ThemedCard(modifier.fillMaxWidth(), small = true) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

/** A screen's title on a tag. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Tag(modifier, padding = 16.dp) {
        Text(text, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Draws [shape], [factor] times the size of what it is behind, centred on it: a small plate under a ring, edged with a line. */
fun Modifier.plate(shape: Shape, factor: Float, color: Color, edge: Color): Modifier = drawBehind {
    val box = Size(size.width * factor, size.height * factor)
    val outline = shape.createOutline(box, layoutDirection, this)
    translate((size.width - box.width) / 2, (size.height - box.height) / 2) {
        drawOutline(outline, color)
        drawOutline(outline, edge, style = Stroke(1.dp.toPx()))
    }
}

/** An icon on the theme's badge: a flower, a heart, a bear's head, a drop, … */
@Composable
fun IconBadge(icon: Int, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val look = LocalLook.current
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier
            .size(size)
            .background(scheme.secondaryContainer, look.badge),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = scheme.onSecondaryContainer,
            modifier = Modifier
                .offset(y = size * look.badgeDrop)
                .size(size * 0.55f),
        )
    }
}

/** One place of the [ThemedNavBar]. */
class NavPlace(val label: String, val icon: Int)

/**
 * The navigation bar: floating over the wallpaper in the theme's shape, the place you are at marked with the
 * theme's badge (a heart, a star, a bear's head) behind its icon.
 */
@Composable
fun ThemedNavBar(places: List<NavPlace>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val look = LocalLook.current
    val scheme = MaterialTheme.colorScheme
    val shape = look.corners.bar
    val skin = LocalSkin.current
    val ink = frameInk()
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp)
            .fillMaxWidth()
            .frameOutside(skin, FramePart.BAR, shape, ink),
        shape = shape,
        color = scheme.surfaceContainer.copy(alpha = 0.95f),
        shadowElevation = 2.dp,
    ) {
        Row(
            Modifier
                .frameInside(skin, FramePart.BAR, shape, ink)
                .selectableGroup()
                .height(68.dp),
        ) {
            places.forEachIndexed { i, place ->
                val isSelected = i == selected
                val shown by animateFloatAsState(if (isSelected) 1f else 0f, label = "indicator")
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = isSelected,
                            interactionSource = null,
                            // A round ripple around the icon, not a box across the bar.
                            indication = ripple(bounded = false, radius = 36.dp),
                            role = Role.Tab,
                            onClick = { onSelect(i) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .graphicsLayer {
                                    scaleX = 0.6f + 0.4f * shown
                                    scaleY = 0.6f + 0.4f * shown
                                    alpha = shown
                                }
                                .background(scheme.secondaryContainer, look.badge),
                        )
                        Icon(
                            painterResource(place.icon),
                            contentDescription = null,
                            tint = if (isSelected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier
                                .offset { IntOffset(0, (40.dp * look.badgeDrop * shown).roundToPx()) }
                                .size(22.dp),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        place.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) scheme.onSurface else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
