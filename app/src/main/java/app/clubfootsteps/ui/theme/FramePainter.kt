package app.clubfootsteps.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StampedPathEffectStyle
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Draws what frames (cards, tiles, titles, the navigation bar, the ring's plate, dialogs) wear besides their
 * shape and colour (see Skin): their edge, a sticker on their corner, snow on top, and a title's ears,
 * crown or stem.
 */

/** What a frame is: the smaller ones get smaller things on their edges, and titles plainer edges. */
internal enum class FramePart { CARD, TILE, TAG, BAR, PLATE, DIALOG }

/** The colours of a frame's decorations. */
@Immutable
internal class FrameInk(
    /** A fine line round it. */
    val line: Color,
    /** Seams, stamps and the like, in the theme's colour. */
    val accent: Color,
    /** A pencil's line. */
    val pencil: Color,
    /** Its own colour, opaque: the edge round stickers. */
    val surface: Color,
    /** The insides of ears. */
    val detail: Color,
    val dark: Boolean,
)

/** How big a title's ears, crown or stem are: as for a title of one line, however many it has. */
internal fun tagExtraSize(height: Float, density: Float) = minOf(height, 44f * density)

/** [base] with the parts of [extra] that are of its colour: a title's ears, a fish's tail, a bone's knobs, dripping honey. */
internal data class WithExtraShape(val base: Shape, val extra: Extra) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val body = Path().apply { addOutline(base.createOutline(size, layoutDirection, density)) }
        val more = extraSilhouette(extra, Rect(Offset.Zero, size), tagExtraSize(size.height, density.density))
            ?: return Outline.Generic(body)
        return Outline.Generic(Path.combine(PathOperation.Union, body, more))
    }
}

/** Motifs set along edges turned the way the edge goes. */
private val Along = setOf(Motif.FOOT, Motif.PAW, Motif.LEAF, Motif.TRIANGLE)

/**
 * A frame's decorations at one size. Its edge, pattern and snow are drawn [inside] it, over its colour and
 * under what is on it; a title's crown [behind] it; its ornament and a title's ears' insides [over] all.
 */
internal class FrameDecor(val skin: Skin, val part: FramePart, val shape: Shape, val size: Size, density: Density) {
    val k = density.density
    val outline by lazy(LazyThreadSafetyMode.NONE) { Path().apply { addOutline(shape.createOutline(size, LayoutDirection.Ltr, density)) } }

    /** Titles are small: their edge is a line or a seam, never a row of things. */
    val edge: Edge = if (part == FramePart.TAG && (skin.edge.stamp != null || skin.edge in setOf(Edge.DOUBLE, Edge.ROPE, Edge.RICRAC, Edge.RAINBOW))) Edge.LINE else skin.edge

    private val small = part == FramePart.TILE || part == FramePart.TAG

    /** How far in from the edge seams and stamps go. */
    private val inset = when {
        edge == Edge.STITCH -> if (small) 4f * k else 5f * k
        edge == Edge.DOUBLE -> 4f * k
        edge == Edge.ROPE -> 3.5f * k
        edge == Edge.RAINBOW -> 2f * k
        edge.stamp != null -> when (part) {
            FramePart.TILE, FramePart.TAG, FramePart.PLATE -> 4.5f * k
            FramePart.BAR -> 5f * k
            else -> 6.5f * k
        }
        edge == Edge.RICRAC -> 6f * k
        else -> 0f
    }

    private val inner: Path? by lazy(LazyThreadSafetyMode.NONE) {
        if (inset <= 0f || size.width <= inset * 4 || size.height <= inset * 4) null else Path().apply {
            addOutline(shape.createOutline(Size(size.width - inset * 2, size.height - inset * 2), LayoutDirection.Ltr, density))
            translate(Offset(inset, inset))
        }
    }

    private val stampSize = when (part) {
        FramePart.TILE, FramePart.PLATE -> 5.5f * k
        FramePart.BAR -> 6.5f * k
        else -> 7f * k
    }

    private val stamps: List<Station> by lazy(LazyThreadSafetyMode.NONE) {
        val path = inner
        if (edge.stamp == null || path == null) emptyList() else stations(path, stampSize * 2f)
    }

    private val ricrac: Path? by lazy(LazyThreadSafetyMode.NONE) { inner?.takeIf { edge == Edge.RICRAC }?.let { wavy(it, 1.8f * k, 9f * k) } }

    private val extra = if (part == FramePart.TAG) skin.tag else Extra.NONE

    /** Snow lying on top, for frames big enough, and on a snowy theme's titles. */
    private val snowy = (skin.snow && part != FramePart.PLATE && part != FramePart.BAR && size.height > 30f * k) || extra == Extra.SNOW
    private val snowSize = if (part == FramePart.TAG) tagExtraSize(size.height, k) * 0.8f else minOf(size.height, 46f * k)

    /** A sticker on the top corner of the bigger cards. */
    private val ornament = if (part == FramePart.CARD && size.width > 150f * k) skin.ornament else null

    private val body = Rect(Offset.Zero, size)
    private val extraSize = tagExtraSize(size.height, k)

    /** What is drawn behind the frame: a title's crown, rays or wrapper. */
    fun DrawScope.behind(ink: FrameInk) {
        if (extra != Extra.NONE) extraBehind(extra, body, extraSize, outline, ink.surface, ink.dark)
    }

    /** What is drawn on the frame under what is on it, cut to its shape: its [pattern] in [patternColor], edge and snow. */
    fun DrawScope.inside(ink: FrameInk, pattern: Pattern = Pattern.NONE, patternColor: Color = Color.Transparent) {
        if (pattern != Pattern.NONE) patternShapes(pattern, body, patternColor, k, bold = false, dark = ink.dark)
        drawEdge(ink)
        if (snowy) snowCap(body, snowSize, outline, ink.dark)
    }

    /** What is drawn over the frame and what is on it: snow sticking out, the insides of a title's ears, the ornament. */
    fun DrawScope.over(ink: FrameInk) {
        if (snowy) snowLumps(body, snowSize, ink.dark)
        if (extra != Extra.NONE && extra != Extra.SNOW) extraOver(extra, body, extraSize, outline, ink.detail, ink.dark, small = true)
        val motif = ornament
        if (motif != null) sticker(motif, size.width - 30f * k, 1f * k, 26f * k, ink.surface, 2f * k, ink.dark, turn = 12f)
    }

    // Inside a frame, half of a line along its outline is cut away: such lines are drawn twice as wide.
    private fun DrawScope.drawEdge(ink: FrameInk) {
        when (edge) {
            Edge.LINE -> drawPath(outline, ink.line, style = Stroke(2f * k))
            Edge.STITCH -> inner?.let {
                drawPath(it, ink.accent, style = Stroke(1.6f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * k, 4f * k))))
            }
            Edge.PENCIL -> {
                drawPath(outline, ink.pencil, style = roundStroke(3f * k))
                translate(1.6f * k, 1.2f * k) { drawPath(outline, ink.pencil.copy(alpha = ink.pencil.alpha * 0.5f), style = roundStroke(1.2f * k)) }
            }
            Edge.DOUBLE -> {
                drawPath(outline, ink.accent, style = Stroke(2.4f * k))
                inner?.let { drawPath(it, ink.accent.copy(alpha = ink.accent.alpha * 0.7f), style = Stroke(1f * k)) }
            }
            Edge.ROPE -> inner?.let {
                val rope = oklch(if (ink.dark) 0.62 else 0.76, 0.07, 75.0)
                drawPath(it, rope, style = Stroke(3f * k))
                val twist = Path().apply { addPath(polygon(-1f * k, -1.5f * k, 0.3f * k, -1.5f * k, 1f * k, 1.5f * k, -0.3f * k, 1.5f * k)) }
                drawPath(it, shiftL(rope, -0.2), style = Stroke(3f * k, pathEffect = PathEffect.stampedPathEffect(twist, 2.8f * k, 0f, StampedPathEffectStyle.Rotate)))
            }
            Edge.RICRAC -> {
                drawPath(outline, ink.line, style = Stroke(2f * k))
                ricrac?.let { drawPath(it, ink.accent, style = roundStroke(1.4f * k)) }
            }
            Edge.RAINBOW -> {
                drawPath(outline, ink.line, style = Stroke(2f * k))
                val colors = rainbow(ink.dark)
                clipRect(bottom = 16f * k) {
                    colors.forEachIndexed { i, c ->
                        val inset = (1.5f + 2f * i) * k
                        val band = Path().apply {
                            addOutline(shape.createOutline(Size(size.width - inset * 2, size.height - inset * 2), LayoutDirection.Ltr, Density(k)))
                            translate(Offset(inset, inset))
                        }
                        drawPath(band, c.copy(alpha = 0.85f), style = Stroke(2.1f * k))
                    }
                }
            }
            else -> {
                drawPath(outline, ink.line, style = Stroke(2f * k))
                val stamp = edge.stamp ?: return
                val natural = stamp == Motif.BUBBLE || stamp == Motif.CONFETTI
                val motifInk = if (natural) MotifInk.natural(ink.dark) else MotifInk.mono(ink.accent)
                stamps.forEachIndexed { i, st ->
                    val turn = when (stamp) {
                        in Along -> st.angle + 90f
                        Motif.CONFETTI -> i * 53f
                        else -> 0f
                    }
                    at(st.x, st.y, stampSize, turn, flip = stamp == Motif.FOOT && i % 2 == 1) { motif(stamp, motifInk, i) }
                }
            }
        }
    }
}

/**
 * Decorations of a frame of [shape] drawn round it: a title's crown behind it, before it is drawn; snow
 * sticking out, ears' insides and a sticker on its corner over it and what is on it. See [frameInside].
 * The frame gets a layer of its own: a countdown ticking next to it doesn't draw its decorations again.
 */
internal fun Modifier.frameOutside(skin: Skin, part: FramePart, shape: Shape, ink: FrameInk): Modifier = graphicsLayer().drawWithCache {
    val decor = FrameDecor(skin, part, shape, size, this)
    onDrawWithContent {
        with(decor) { behind(ink) }
        drawContent()
        with(decor) { over(ink) }
    }
}

/** Decorations of a frame of [shape] drawn inside it, behind what is on it: its edge, [pattern] and snow. */
internal fun Modifier.frameInside(
    skin: Skin,
    part: FramePart,
    shape: Shape,
    ink: FrameInk,
    pattern: Pattern = Pattern.NONE,
    patternColor: Color = Color.Transparent,
): Modifier = drawWithCache {
    val decor = FrameDecor(skin, part, shape, size, this)
    onDrawBehind { with(decor) { inside(ink, pattern, patternColor) } }
}

/**
 * Draws [shape] in [color], [factor] times the size of what it is behind and centred on it, with the
 * theme's edge: the plate under the day's ring.
 */
internal fun Modifier.plate(shape: Shape, factor: Float, color: Color, skin: Skin, ink: FrameInk): Modifier = drawWithCache {
    val box = Size(size.width * factor, size.height * factor)
    val decor = FrameDecor(skin, FramePart.PLATE, shape, box, this)
    val outline = shape.createOutline(box, layoutDirection, this)
    onDrawBehind {
        translate((size.width - box.width) / 2, (size.height - box.height) / 2) {
            drawOutline(outline, color)
            clipPath(decor.outline) { with(decor) { inside(ink) } }
        }
    }
}

/** [path] made wavy: [amplitude] to either side of it, a wave every [length]. */
private fun wavy(path: Path, amplitude: Float, length: Float): Path {
    val measure = PathMeasure().apply { setPath(path, false) }
    val total = measure.length
    val waves = max(1, (total / length).roundToInt())
    val n = waves * 12
    return Path().apply {
        for (i in 0..n) {
            val d = total * i / n
            val p = measure.getPosition(d.coerceAtMost(total))
            val t = measure.getTangent(d.coerceAtMost(total))
            val off = amplitude * sin(2 * PI * waves * i / n).toFloat()
            val x = p.x - t.y * off
            val y = p.y + t.x * off
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
