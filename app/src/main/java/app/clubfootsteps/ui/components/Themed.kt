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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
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
import app.clubfootsteps.ui.theme.Corners
import app.clubfootsteps.ui.theme.LocalDarkTheme
import app.clubfootsteps.ui.theme.LocalLook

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

/** The colour of the edge a theme gives its cards (see [edge]). */
@Composable
internal fun edgeColor(corners: Corners = LocalLook.current.corners): Color {
    val scheme = MaterialTheme.colorScheme
    return when (corners) {
        Corners.STITCHED -> scheme.primary.copy(alpha = 0.6f)
        Corners.SKETCH -> scheme.onSurfaceVariant.copy(alpha = 0.75f)
        else -> scheme.outlineVariant.copy(alpha = if (LocalDarkTheme.current) 0.5f else 0.7f)
    }
}

/** The edge of a card of [shape]: a stitched seam inside it for fabric themes, a pencil line, or a fine line. */
internal fun Modifier.edge(corners: Corners, shape: Shape, color: Color): Modifier = drawWithContent {
    drawContent()
    val stitched = corners == Corners.STITCHED
    val inset = (if (stitched) 5.dp else 0.5.dp).toPx()
    val width = when (corners) {
        Corners.STITCHED -> 1.6.dp
        Corners.SKETCH -> 1.5.dp
        else -> 1.dp
    }.toPx()
    val outline = shape.createOutline(Size(size.width - inset * 2, size.height - inset * 2), layoutDirection, this)
    val dashes = if (stitched) PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())) else null
    translate(inset, inset) { drawOutline(outline, color, style = Stroke(width, pathEffect = dashes)) }
}

/** A card cut to the theme's shape ([small] for tiles), a little see-through over the wallpaper. */
@Composable
fun ThemedCard(
    modifier: Modifier = Modifier,
    small: Boolean = false,
    onClick: (() -> Unit)? = null,
    color: Color = cardColor(),
    content: @Composable () -> Unit,
) {
    val corners = LocalLook.current.corners
    val shape = if (small) corners.tile else corners.card
    val edged = modifier.edge(corners, shape, edgeColor(corners))
    if (onClick != null) {
        Surface(onClick = onClick, modifier = edged, shape = shape, color = color, content = content)
    } else {
        Surface(modifier = edged, shape = shape, color = color, content = content)
    }
}

/** A small label or a title on a tag of the theme's shape, so it reads over the wallpaper. */
@Composable
fun Tag(
    modifier: Modifier = Modifier,
    padding: Dp = 12.dp,
    color: Color = cardColor(),
    content: @Composable () -> Unit,
) {
    val corners = LocalLook.current.corners
    Surface(
        modifier = modifier.edge(corners, corners.tag, edgeColor(corners)),
        shape = corners.tag,
        color = color,
    ) {
        Box(Modifier.padding(horizontal = padding, vertical = 6.dp)) { content() }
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

/** Draws [shape], [factor] times the size of what it is behind, centred on it: the plate under the day's ring. */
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
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 8.dp)
            .fillMaxWidth()
            .edge(look.corners, shape, edgeColor(look.corners)),
        shape = shape,
        color = scheme.surfaceContainer.copy(alpha = 0.95f),
        shadowElevation = 2.dp,
    ) {
        Row(
            Modifier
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
