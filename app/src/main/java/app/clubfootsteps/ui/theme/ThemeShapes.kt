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
    val r = with(density) { corner.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2 - a)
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
    val w = size.width
    val h = size.height
    // On something small (a dot) the corners must not reach past each other: the sides would cross.
    val least = minOf(w, h)
    val r = with(density) { corner.toPx() }.coerceAtMost(least / 2)
    val j = with(density) { 1.6.dp.toPx() }.coerceAtMost(least * 0.06f)
    // Points along the straight part of the top and bottom (x) and of the sides (y), 0 to 1.
    fun x(f: Float) = r + (w - 2 * r) * f
    fun y(f: Float) = r + (h - 2 * r) * f
    moveTo(r, j)
    cubicTo(x(0.3f), -j, x(0.7f), j * 1.5f, w - r, 0f)
    quadraticTo(w + j * 0.5f, j * 0.5f, w - j * 0.4f, r)
    cubicTo(w + j, y(0.3f), w - j, y(0.7f), w, h - r)
    quadraticTo(w - j * 0.3f, h + j * 0.3f, w - r, h - j * 0.5f)
    cubicTo(x(0.7f), h + j, x(0.3f), h - j * 0.8f, r, h)
    quadraticTo(-j * 0.4f, h - j * 0.2f, j * 0.6f, h - r)
    cubicTo(-j, y(0.7f), j, y(0.3f), 0f, r)
    quadraticTo(j * 0.3f, j * 0.5f, r, j)
    close()
}

/** A path through [points] with its corners rounded [radius] (less where the sides are short). */
internal fun Path.roundedPolygon(points: List<Offset>, radius: Float) {
    val n = points.size
    for (i in 0 until n) {
        val cur = points[i]
        val toPrev = points[(i + n - 1) % n] - cur
        val toNext = points[(i + 1) % n] - cur
        val r = minOf(radius, toPrev.getDistance() / 2, toNext.getDistance() / 2)
        val a = cur + toPrev * (r / toPrev.getDistance())
        val b = cur + toNext * (r / toNext.getDistance())
        if (i == 0) moveTo(a.x, a.y) else lineTo(a.x, a.y)
        quadraticTo(cur.x, cur.y, b.x, b.y)
    }
    close()
}

/** Where a [bubblyShape]'s bubbles are at [size]: their centres and radii. */
internal fun bubblesOn(size: Size, corner: Float, bubble: Float): List<Pair<Offset, Float>> {
    val w = size.width
    val h = size.height
    val inset = bubble * 0.45f
    val r = corner.coerceAtMost(minOf(w, h) / 2 - inset).coerceAtLeast(0f)
    val bubbles = ArrayList<Pair<Offset, Float>>()
    for ((edge, t, s) in BubbleSpots) {
        val radius = bubble * s
        val across = edge % 2 == 0
        val from = inset + r + radius
        val to = (if (across) w else h) - inset - r - radius
        if (to <= from) continue
        val along = from + (to - from) * t
        bubbles += when (edge) {
            0 -> Offset(along, radius)
            1 -> Offset(w - radius, along)
            2 -> Offset(along, h - radius)
            else -> Offset(radius, along)
        } to radius
    }
    return bubbles
}

// Which edge (top, right, bottom, left), where along it and how big, as a part of the biggest.
private val BubbleSpots = listOf(
    Triple(0, 0.04f, 1f), Triple(0, 0.16f, 0.62f), Triple(0, 0.84f, 0.8f), Triple(1, 0.55f, 0.7f),
    Triple(2, 0.3f, 0.85f), Triple(2, 0.96f, 0.6f), Triple(3, 0.35f, 0.62f),
)

/** A rounded rectangle with soap bubbles on its edges, the biggest [bubble] across. */
internal fun bubblyShape(corner: Dp, bubble: Dp) = PathShape { size, density ->
    val b = with(density) { bubble.toPx() }
    val c = with(density) { corner.toPx() }
    val inset = b * 0.45f
    val r = c.coerceAtMost(minOf(size.width, size.height) / 2 - inset).coerceAtLeast(0f)
    val body = Path().apply { addRoundRect(RoundRect(inset, inset, size.width - inset, size.height - inset, CornerRadius(r))) }
    val bubbles = Path().apply { for ((center, radius) in bubblesOn(size, c, b)) addOval(Rect(center, radius)) }
    addPath(Path.combine(PathOperation.Union, body, bubbles))
}

/**
 * A rectangle whose edges are rows of bumps standing out [bump] at most, about [spacing] times that apart:
 * round ones of the [sizes] given for a cloud, small pointed ones for the sun.
 */
internal fun bumpyShape(bump: Dp, spacing: Float, sizes: FloatArray, round: Boolean) = PathShape { size, density ->
    val b = with(density) { bump.toPx() }
    val corners = listOf(Offset(b, b), Offset(size.width - b, b), Offset(size.width - b, size.height - b), Offset(b, size.height - b))
    var k = 0
    moveTo(b, b)
    for (side in 0 until 4) {
        val from = corners[side]
        val to = corners[(side + 1) % 4]
        val n = max(1, ((to - from).getDistance() / (b * spacing)).roundToInt())
        val step = (to - from) / n.toFloat()
        val dir = step / step.getDistance()
        // Going round clockwise, outward is to the left.
        val out = Offset(dir.y, -dir.x)
        for (i in 0 until n) {
            val p0 = from + step * i.toFloat()
            val p1 = p0 + step
            val bulge = b * sizes[k++ % sizes.size]
            if (round) {
                val d = out * (bulge / 0.75f)
                cubicTo(p0.x + d.x, p0.y + d.y, p1.x + d.x, p1.y + d.y, p1.x, p1.y)
            } else {
                val tip = (p0 + p1) / 2f + out * (bulge * 2f)
                quadraticTo(tip.x, tip.y, p1.x, p1.y)
            }
        }
    }
    close()
}

internal val CloudBumps = floatArrayOf(1f, 0.74f, 0.92f, 0.68f, 0.96f, 0.8f)

/**
 * A rounded shape whose edges bow outward a little, like a pebble or a plump fruit: [radii] are its
 * corners' (top left first, clockwise) as parts of its shorter side, at most [maxRadius]; [bows] how far each
 * edge (the top first) bows out, as parts of its length, at most [maxBow].
 */
internal fun blobShape(radii: FloatArray, maxRadius: Dp, bows: FloatArray, maxBow: Dp) = PathShape { size, density ->
    val w = size.width
    val h = size.height
    val mb = with(density) { maxBow.toPx() }
    val mr = with(density) { maxRadius.toPx() }
    val bow = FloatArray(4) { i -> minOf(mb, bows[i] * (if (i % 2 == 0) w else h)) }
    // Straight, the edges would lie this far in, so that bowed they stay inside.
    val l = bow[3]
    val t = bow[0]
    val r = w - bow[1]
    val b = h - bow[2]
    val short = minOf(r - l, b - t)
    val cr = FloatArray(4) { i -> minOf(mr, radii[i] * short, short / 2) }
    moveTo(l + cr[0], t)
    quadraticTo((l + cr[0] + r - cr[1]) / 2, t - 2 * bow[0], r - cr[1], t)
    arcTo(Rect(r - 2 * cr[1], t, r, t + 2 * cr[1]), -90f, 90f, false)
    quadraticTo(r + 2 * bow[1], (t + cr[1] + b - cr[2]) / 2, r, b - cr[2])
    arcTo(Rect(r - 2 * cr[2], b - 2 * cr[2], r, b), 0f, 90f, false)
    quadraticTo((l + cr[3] + r - cr[2]) / 2, b + 2 * bow[2], l + cr[3], b)
    arcTo(Rect(l, b - 2 * cr[3], l + 2 * cr[3], b), 90f, 90f, false)
    quadraticTo(l - 2 * bow[3], (t + cr[0] + b - cr[3]) / 2, l, t + cr[0])
    arcTo(Rect(l, t, l + 2 * cr[0], t + 2 * cr[0]), 180f, 90f, false)
    close()
}

/** A rounded rectangle with drops hanging from its bottom edge, the longest [drip] long. */
internal fun dripShape(corner: Dp, drip: Dp) = PathShape { size, density ->
    val d = with(density) { drip.toPx() }
    val w = size.width
    val h = size.height - d
    val r = with(density) { corner.toPx() }.coerceAtMost(minOf(w, h) / 2)
    moveTo(r, 0f)
    lineTo(w - r, 0f)
    arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
    lineTo(w, h - r)
    arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
    val half = d * 0.55f
    for ((t, length) in DripSpots) {
        val x = w * t
        if (x - half * 1.6f < r || x + half * 1.6f > w - r) continue
        val depth = d * length
        lineTo(x + half * 1.6f, h)
        cubicTo(x + half, h, x + half, h + depth, x, h + depth)
        cubicTo(x - half, h + depth, x - half, h, x - half * 1.6f, h)
    }
    lineTo(r, h)
    arcTo(Rect(0f, h - 2 * r, 2 * r, h), 90f, 90f, false)
    lineTo(0f, r)
    arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
    close()
}

// Where along the bottom edge (from the right) drops hang, and how long, as a part of the longest.
private val DripSpots = listOf(0.82f to 0.6f, 0.6f to 1f, 0.24f to 0.75f)

/** A rectangle cut all round with pinking shears, its teeth [tooth] deep. */
internal fun pinkedShape(tooth: Dp) = PathShape { size, density ->
    val d = with(density) { tooth.toPx() }
    val corners = listOf(Offset(d, d), Offset(size.width - d, d), Offset(size.width - d, size.height - d), Offset(d, size.height - d))
    moveTo(d, d)
    for (side in 0 until 4) {
        val from = corners[side]
        val to = corners[(side + 1) % 4]
        val n = max(1, ((to - from).getDistance() / (d * 2.6f)).roundToInt())
        val step = (to - from) / n.toFloat()
        val dir = step / step.getDistance()
        val out = Offset(dir.y, -dir.x)
        for (i in 0 until n) {
            val tip = from + step * (i + 0.5f) + out * d
            val next = from + step * (i + 1f)
            lineTo(tip.x, tip.y)
            lineTo(next.x, next.y)
        }
    }
    close()
}

/** A long hexagon, pointed at its sides [point] deep, its corners rounded [corner]. */
internal fun hexShape(point: Dp, corner: Dp) = PathShape { size, density ->
    val w = size.width
    val h = size.height
    val p = minOf(with(density) { point.toPx() }, w / 4, h * 0.6f)
    roundedPolygon(
        listOf(Offset(p, 0f), Offset(w - p, 0f), Offset(w, h / 2), Offset(w - p, h), Offset(p, h), Offset(0f, h / 2)),
        with(density) { corner.toPx() },
    )
}

/** A parallelogram leaning [slant] to the right, its corners rounded [corner]. */
internal fun slantShape(slant: Dp, corner: Dp) = PathShape { size, density ->
    val w = size.width
    val h = size.height
    val s = minOf(with(density) { slant.toPx() }, w / 4, h * 0.5f)
    roundedPolygon(listOf(Offset(s, 0f), Offset(w, 0f), Offset(w - s, h), Offset(0f, h)), with(density) { corner.toPx() })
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

    /** Soap bubbles on the edges. */
    BUBBLY,

    /** A cloud's big round bumps. */
    PUFFY,

    /** The sun's small points all round. */
    SUNNY,

    /** A raspberry's small bumps. */
    BERRY,

    /** An uneven smooth pebble. */
    PEBBLE,

    /** Round and plump, like a fruit or a balloon. */
    PLUMP,

    /** A dome on top, like a mushroom's cap or a rainbow. */
    ARCH,

    /** Drops hanging from the bottom. */
    DRIP,

    /** Cut with pinking shears. */
    PINKED,

    /** Long hexagons, like honeycomb cells. */
    HEX,

    /** Leaning, like stripes. */
    SLANT,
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
            BUBBLY -> bubblyShape(24.dp, 11.dp)
            PUFFY -> bumpyShape(10.dp, 2.2f, CloudBumps, round = true)
            SUNNY -> bumpyShape(3.5.dp, 2.6f, floatArrayOf(1f), round = false)
            BERRY -> scallopShape(5.dp)
            PEBBLE -> blobShape(floatArrayOf(0.42f, 0.24f, 0.38f, 0.28f), 40.dp, floatArrayOf(0.02f, 0.015f, 0.025f, 0.018f), 4.dp)
            PLUMP -> blobShape(floatArrayOf(0.36f, 0.36f, 0.36f, 0.36f), 40.dp, floatArrayOf(0.03f, 0.03f, 0.03f, 0.03f), 5.dp)
            ARCH -> blobShape(floatArrayOf(0.5f, 0.5f, 0.12f, 0.12f), 40.dp, floatArrayOf(0.045f, 0f, 0f, 0f), 10.dp)
            DRIP -> dripShape(24.dp, 9.dp)
            PINKED -> pinkedShape(4.dp)
            HEX -> hexShape(16.dp, 5.dp)
            SLANT -> slantShape(14.dp, 10.dp)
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
            BUBBLY -> bubblyShape(20.dp, 8.dp)
            PUFFY -> bumpyShape(8.dp, 2.2f, CloudBumps, round = true)
            SUNNY -> bumpyShape(3.dp, 2.6f, floatArrayOf(1f), round = false)
            BERRY -> scallopShape(4.5.dp)
            PEBBLE -> blobShape(floatArrayOf(0.42f, 0.24f, 0.38f, 0.28f), 30.dp, floatArrayOf(0.02f, 0.015f, 0.025f, 0.018f), 3.dp)
            PLUMP -> blobShape(floatArrayOf(0.36f, 0.36f, 0.36f, 0.36f), 30.dp, floatArrayOf(0.03f, 0.03f, 0.03f, 0.03f), 3.dp)
            ARCH -> blobShape(floatArrayOf(0.5f, 0.5f, 0.15f, 0.15f), 30.dp, floatArrayOf(0.05f, 0f, 0f, 0f), 6.dp)
            DRIP -> dripShape(18.dp, 7.dp)
            PINKED -> pinkedShape(3.5.dp)
            HEX -> hexShape(12.dp, 4.dp)
            SLANT -> slantShape(10.dp, 8.dp)
        }
    }

    /** Small labels and the main buttons. */
    val tag: Shape by lazy {
        when (this) {
            ROUND, SOFT, STITCHED -> CircleShape
            CUT -> CutCornerShape(12.dp)
            LEAF -> leafShape(22.dp, 4.dp)
            WAVY -> wavyShape(2.dp, 20.dp, 14.dp)
            SCALLOP -> scallopShape(4.5.dp)
            TICKET -> ticketShape(10.dp, 6.dp)
            SKETCH -> sketchShape(18.dp)
            BUBBLY -> bubblyShape(30.dp, 6.dp)
            PUFFY -> bumpyShape(4.5.dp, 2.2f, CloudBumps, round = true)
            SUNNY -> bumpyShape(2.5.dp, 2.6f, floatArrayOf(1f), round = false)
            BERRY -> scallopShape(3.5.dp)
            PEBBLE -> blobShape(floatArrayOf(0.5f, 0.38f, 0.5f, 0.32f), 40.dp, floatArrayOf(0.02f, 0.05f, 0.025f, 0.05f), 3.dp)
            PLUMP -> blobShape(floatArrayOf(0.5f, 0.5f, 0.5f, 0.5f), 40.dp, floatArrayOf(0.03f, 0.06f, 0.03f, 0.06f), 3.dp)
            ARCH -> blobShape(floatArrayOf(0.5f, 0.5f, 0.25f, 0.25f), 30.dp, floatArrayOf(0.06f, 0f, 0f, 0f), 4.dp)
            DRIP -> dripShape(18.dp, 5.dp)
            PINKED -> pinkedShape(3.dp)
            HEX -> hexShape(14.dp, 3.dp)
            SLANT -> slantShape(12.dp, 6.dp)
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
            BUBBLY -> bubblyShape(34.dp, 8.dp)
            PUFFY -> bumpyShape(7.dp, 2.2f, CloudBumps, round = true)
            SUNNY -> bumpyShape(3.dp, 2.6f, floatArrayOf(1f), round = false)
            BERRY -> scallopShape(4.5.dp)
            PEBBLE -> blobShape(floatArrayOf(0.5f, 0.36f, 0.5f, 0.3f), 34.dp, floatArrayOf(0.012f, 0.03f, 0.015f, 0.03f), 4.dp)
            PLUMP -> blobShape(floatArrayOf(0.5f, 0.5f, 0.5f, 0.5f), 40.dp, floatArrayOf(0.02f, 0.04f, 0.02f, 0.04f), 4.dp)
            ARCH -> blobShape(floatArrayOf(0.5f, 0.5f, 0.5f, 0.5f), 40.dp, floatArrayOf(0.03f, 0f, 0f, 0f), 6.dp)
            PINKED -> pinkedShape(3.5.dp)
            HEX -> hexShape(22.dp, 6.dp)
            SLANT -> slantShape(18.dp, 14.dp)
            ROUND, SOFT, STITCHED, DRIP -> CircleShape
        }
    }
}
