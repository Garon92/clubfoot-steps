package app.clubfootsteps.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * The shapes the themes give cards, buttons and the badges behind icons: waves for the sea, a cloud's
 * bumps, leaves, cut gems, a ticket for the party, a bear's head with its ears, …
 */

/** A shape drawn by [build] at the size it is given. */
internal class PathShape(private val build: Path.(Size, Density) -> Unit) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        Outline.Generic(Path().apply { build(size, density) })
}

/** A [RoundedPolygon] (Material's shapes, stars, hexagons) stretched to the size it is given. */
internal class PolygonShape(polygon: RoundedPolygon) : Shape {
    private val unit = polygon.normalized()

    /** How far the outline comes to the centre at its nearest, the box being 1 wide. */
    val inner: Float = unit.cubics.minOf { c ->
        (0..8).minOf { k ->
            val t = k / 8f
            val u = 1 - t
            val x = u * u * u * c.anchor0X + 3 * u * u * t * c.control0X + 3 * u * t * t * c.control1X + t * t * t * c.anchor1X
            val y = u * u * u * c.anchor0Y + 3 * u * u * t * c.control0Y + 3 * u * t * t * c.control1Y + t * t * t * c.anchor1Y
            hypot(x - 0.5f, y - 0.5f)
        }
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        unit.cubics.forEachIndexed { i, c ->
            if (i == 0) path.moveTo(c.anchor0X * size.width, c.anchor0Y * size.height)
            path.cubicTo(
                c.control0X * size.width, c.control0Y * size.height,
                c.control1X * size.width, c.control1Y * size.height,
                c.anchor1X * size.width, c.anchor1Y * size.height,
            )
        }
        path.close()
        return Outline.Generic(path)
    }
}

/** A rounded rectangle whose top and bottom edges are gentle waves, [amplitude] high. */
internal fun wavyShape(amplitude: Dp = 3.dp, length: Dp = 46.dp, corner: Dp = 18.dp) = PathShape { size, density ->
    val a = with(density) { amplitude.toPx() }
    val l = with(density) { length.toPx() }
    val r = with(density) { corner.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2)
    // Whole waves only, so both ends of an edge sit at the same height.
    val waves = max(1, ((size.width - 2 * r) / l).roundToInt())
    val wave = (size.width - 2 * r) / waves
    fun top(x: Float) = a - a * sin(((x - r) / wave * 2 * PI).toFloat())
    fun bottom(x: Float) = size.height - a + a * sin(((x - r) / wave * 2 * PI).toFloat())
    moveTo(0f, a + r)
    quadraticTo(0f, a, r, top(r))
    var x = r
    val step = wave / 16
    while (x < size.width - r) {
        x = minOf(x + step, size.width - r)
        lineTo(x, top(x))
    }
    quadraticTo(size.width, a, size.width, a + r)
    lineTo(size.width, size.height - a - r)
    quadraticTo(size.width, size.height - a, size.width - r, bottom(size.width - r))
    while (x > r) {
        x = maxOf(x - step, r)
        lineTo(x, bottom(x))
    }
    quadraticTo(0f, size.height - a, 0f, size.height - a - r)
    close()
}

/** A rectangle edged all round with little half-circles, like a cloud or a doily. */
internal fun scallopShape(bump: Dp = 9.dp) = PathShape { size, density ->
    val d = with(density) { (bump * 2).toPx() }
    val b = d / 2
    fun edge(from: Offset, to: Offset, start: Float) {
        val length = (to - from).getDistance()
        val count = max(1, (length / d).roundToInt())
        val step = (to - from) / count.toFloat()
        val radius = step.getDistance() / 2
        for (i in 0 until count) {
            val center = from + step * (i + 0.5f)
            arcTo(Rect(center, radius), start, 180f, false)
        }
    }
    moveTo(b, b)
    edge(Offset(b, b), Offset(size.width - b, b), 180f)
    edge(Offset(size.width - b, b), Offset(size.width - b, size.height - b), 270f)
    edge(Offset(size.width - b, size.height - b), Offset(b, size.height - b), 0f)
    edge(Offset(b, size.height - b), Offset(b, b), 90f)
    close()
}

/** A leaf: two corners round, two almost sharp. */
internal fun leafShape(big: Dp = 30.dp, small: Dp = 6.dp) =
    RoundedCornerShape(topStart = big, topEnd = small, bottomEnd = big, bottomStart = small)

/** A ticket: rounded, with a half-circle bitten out of either side. */
internal fun ticketShape(corner: Dp = 16.dp, notch: Dp = 9.dp) = PathShape { size, density ->
    val r = with(density) { corner.toPx() }
    val n = with(density) { notch.toPx() }
    val card = Path().apply { addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(r))) }
    val bites = Path().apply {
        addOval(Rect(Offset(0f, size.height / 2), n))
        addOval(Rect(Offset(size.width, size.height / 2), n))
    }
    addPath(Path.combine(PathOperation.Difference, card, bites))
}

/** A rounded rectangle drawn a little unevenly, as by hand. */
internal fun sketchShape(corner: Dp = 14.dp) = PathShape { size, density ->
    val r = with(density) { corner.toPx() }
    val j = with(density) { 1.6.dp.toPx() }
    val w = size.width
    val h = size.height
    moveTo(r, j)
    cubicTo(w * 0.35f, -j, w * 0.65f, j * 1.5f, w - r, 0f)
    quadraticTo(w + j * 0.5f, j * 0.5f, w - j * 0.4f, r)
    cubicTo(w + j, h * 0.4f, w - j, h * 0.6f, w, h - r)
    quadraticTo(w - j * 0.3f, h + j * 0.3f, w - r, h - j * 0.5f)
    cubicTo(w * 0.6f, h + j, w * 0.3f, h - j * 0.8f, r, h)
    quadraticTo(-j * 0.4f, h - j * 0.2f, j * 0.6f, h - r)
    cubicTo(-j, h * 0.6f, j, h * 0.35f, 0f, r)
    quadraticTo(j * 0.3f, j * 0.5f, r, j)
    close()
}

/** A head with two round ears on top (a teddy bear). */
internal val BearShape = PathShape { size, _ ->
    val w = size.width
    val h = size.height
    addPath(
        Path.combine(
            PathOperation.Union,
            Path().apply { addOval(Rect(Offset(w * 0.5f, h * 0.56f), w * 0.43f)) },
            Path().apply {
                addOval(Rect(Offset(w * 0.18f, h * 0.2f), w * 0.17f))
                addOval(Rect(Offset(w * 0.82f, h * 0.2f), w * 0.17f))
            },
        ),
    )
}

/** A head with two long ears (a bunny). */
internal val BunnyShape = PathShape { size, _ ->
    val w = size.width
    val h = size.height
    addPath(
        Path.combine(
            PathOperation.Union,
            Path().apply { addOval(Rect(Offset(w * 0.5f, h * 0.64f), w * 0.36f)) },
            Path().apply {
                addOval(Rect(w * 0.2f, 0f, w * 0.42f, h * 0.6f))
                addOval(Rect(w * 0.58f, 0f, w * 0.8f, h * 0.6f))
            },
        ),
    )
}

/** A head with two pointed ears (a kitten). */
internal val KittenShape = PathShape { size, _ ->
    val w = size.width
    val h = size.height
    addPath(
        Path.combine(
            PathOperation.Union,
            Path().apply { addOval(Rect(w * 0.06f, h * 0.22f, w * 0.94f, h * 0.98f)) },
            Path().apply {
                moveTo(w * 0.08f, h * 0.5f); lineTo(w * 0.14f, 0f); lineTo(w * 0.46f, h * 0.28f); close()
                moveTo(w * 0.92f, h * 0.5f); lineTo(w * 0.86f, 0f); lineTo(w * 0.54f, h * 0.28f); close()
            },
        ),
    )
}

/** A raindrop, its point up. */
internal val DropShape = PathShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    cubicTo(w * 0.62f, h * 0.2f, w, h * 0.42f, w, h * 0.66f)
    cubicTo(w, h * 0.88f, w * 0.78f, h, w * 0.5f, h)
    cubicTo(w * 0.22f, h, 0f, h * 0.88f, 0f, h * 0.66f)
    cubicTo(0f, h * 0.42f, w * 0.38f, h * 0.2f, w * 0.5f, 0f)
    close()
}

/** A leaf from the bottom left corner to the top right one. */
internal val LeafBadgeShape = PathShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, h)
    cubicTo(0f, h * 0.35f, w * 0.35f, 0f, w, 0f)
    cubicTo(w, h * 0.65f, w * 0.65f, h, 0f, h)
    close()
}

internal val StarShape = PolygonShape(
    RoundedPolygon.star(5, radius = 1f, innerRadius = 0.56f, rounding = CornerRounding(0.18f), innerRounding = CornerRounding(0.1f)),
)
internal val HexagonShape = PolygonShape(RoundedPolygon(6, rounding = CornerRounding(0.22f)))
internal val OctagonShape = PolygonShape(RoundedPolygon(8, rounding = CornerRounding(0.12f)))

/** Material's own playful shapes. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal object Material {
    val Heart = PolygonShape(MaterialShapes.Heart)
    val Flower = PolygonShape(MaterialShapes.Flower)
    val Clover = PolygonShape(MaterialShapes.Clover4Leaf)
    val Clover8 = PolygonShape(MaterialShapes.Clover8Leaf)
    val Sunny = PolygonShape(MaterialShapes.Sunny)
    val VerySunny = PolygonShape(MaterialShapes.VerySunny)
    val Puffy = PolygonShape(MaterialShapes.Puffy)
    val Cookie4 = PolygonShape(MaterialShapes.Cookie4Sided)
    val Cookie7 = PolygonShape(MaterialShapes.Cookie7Sided)
    val Cookie9 = PolygonShape(MaterialShapes.Cookie9Sided)
    val Cookie12 = PolygonShape(MaterialShapes.Cookie12Sided)
    val SoftBurst = PolygonShape(MaterialShapes.SoftBurst)
    val Boom = PolygonShape(MaterialShapes.SoftBoom)
    val Gem = PolygonShape(MaterialShapes.Gem)
    val Diamond = PolygonShape(MaterialShapes.PuffyDiamond)
    val Triangle = PolygonShape(MaterialShapes.Triangle)
    val Slanted = PolygonShape(MaterialShapes.Slanted)
    val Arch = PolygonShape(MaterialShapes.Arch)
    val Bun = PolygonShape(MaterialShapes.Bun)
    val Pill = PolygonShape(MaterialShapes.Pill)
    val Oval = PolygonShape(MaterialShapes.Oval)
    val Square = PolygonShape(MaterialShapes.Square)
}

/** How a theme's cards, tiles, tags and buttons are cut. */
internal enum class Corners {
    /** Rounded rectangles. */
    ROUND,

    /** Very round, bubbly. */
    SOFT,

    /** Cut corners, like a gem. */
    CUT,

    /** Two corners round and two sharp, like a leaf. */
    LEAF,

    /** Wavy edges, like water. */
    WAVY,

    /** Little bumps all round, like a cloud. */
    SCALLOP,

    /** A ticket with notches in its sides. */
    TICKET,

    /** Rounded, with a stitched seam inside the edge (fabric). */
    STITCHED,

    /** Drawn by hand with a pencil. */
    SKETCH,
    ;

    // Made once each: a new shape on every recomposition would make the cards draw their outline again.

    val card: Shape by lazy {
        when (this) {
            ROUND, STITCHED -> RoundedCornerShape(24.dp)
            SOFT -> RoundedCornerShape(32.dp)
            CUT -> CutCornerShape(16.dp)
            LEAF -> leafShape()
            WAVY -> wavyShape()
            SCALLOP -> scallopShape()
            TICKET -> ticketShape()
            SKETCH -> sketchShape()
        }
    }

    val tile: Shape by lazy {
        when (this) {
            ROUND, STITCHED -> RoundedCornerShape(20.dp)
            SOFT -> RoundedCornerShape(26.dp)
            CUT -> CutCornerShape(12.dp)
            LEAF -> leafShape(24.dp, 5.dp)
            WAVY -> wavyShape(2.5.dp, 30.dp, 14.dp)
            SCALLOP -> scallopShape(7.dp)
            TICKET -> ticketShape(14.dp, 7.dp)
            SKETCH -> sketchShape(12.dp)
        }
    }

    /** Small labels and the main buttons. */
    val tag: Shape by lazy {
        when (this) {
            CUT -> CutCornerShape(12.dp)
            LEAF -> leafShape(22.dp, 4.dp)
            SKETCH -> sketchShape(18.dp)
            else -> CircleShape
        }
    }

    /** The navigation bar. */
    val bar: Shape by lazy {
        when (this) {
            CUT -> CutCornerShape(16.dp)
            LEAF -> leafShape(30.dp, 8.dp)
            WAVY -> wavyShape(3.dp, 46.dp, 24.dp)
            SCALLOP -> scallopShape(8.dp)
            TICKET -> ticketShape(22.dp, 9.dp)
            SKETCH -> sketchShape(22.dp)
            else -> CircleShape
        }
    }
}
