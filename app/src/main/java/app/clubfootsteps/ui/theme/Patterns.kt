package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * The pictures on the background of the themes that have one: small motifs (hearts, little feet, …)
 * scattered over the screen, or lines (waves, stripes, …) across it. They are drawn in "inks", pale
 * colours close to the background (see [backdropOf]), so text over them stays as readable as on the
 * plain background.
 */

/** A pattern ink: its hue (degrees, OKLCH) and chroma; the lightness comes from the background. */
internal class Ink(val hue: Double, val chroma: Double = 0.05)

/** Lines across the whole background instead of scattered motifs. */
internal enum class Lines { WAVES, ZIGZAG, STRIPES, GINGHAM, HONEYCOMB }

/**
 * A theme's picture: [motifs] scattered in cells of [cell] dp (a regular grid when [regular]), or [lines];
 * in [inks].
 */
internal class Pattern(
    val inks: List<Ink>,
    val motifs: List<Motif> = emptyList(),
    val cell: Float = 64f,
    val regular: Boolean = false,
    val lines: Lines? = null,
)

/**
 * One part of a motif, drawn in a box from -0.5 to 0.5: filled, or a line [stroke] wide. Its colour is the
 * motif's ink moved by [shift] in the pattern's inks, ink number [fixed], or the background ([hole]).
 */
internal class Part(
    val path: Path,
    val stroke: Float = 0f,
    val shift: Int = 0,
    val fixed: Int? = null,
    val hole: Boolean = false,
) {
    val style = if (stroke > 0f) Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round) else null
}

/**
 * A motif, [size] dp across at most, turned by up to [spin] degrees either way, flipped at random
 * when [mirror] (left and right feet, fish swimming both ways).
 */
internal enum class Motif(val size: Float, val spin: Float = 20f, val mirror: Boolean = false) {
    DOT(16f, 0f),
    SMALL_DOT(7f, 0f),
    BUBBLE(22f, 0f),
    HEART(26f),
    STAR(26f, 25f),
    SPARKLE(18f, 15f),
    MOON(30f, 20f),
    CLOUD(40f, 4f),
    BALLOON(32f, 12f),
    CONFETTI(18f, 180f),
    SQUIGGLE(20f, 180f),
    FLOWER(28f, 36f),
    LEAF(26f, 70f),
    FOOT(30f, 18f, mirror = true),
    PAW(26f, 30f),
    BUTTERFLY(30f, 25f),
    FISH(32f, 10f, mirror = true),
    RAINBOW(36f, 8f),
    SNOWFLAKE(26f, 30f),
    SUN(30f, 20f),
    DROP(18f, 10f),
    BEAR(32f, 14f),
    BUNNY(32f, 12f),
    CAT(32f, 14f),
    CHERRY(30f, 15f),
    MUSHROOM(30f, 12f),
    TREE(32f, 5f),
    CROWN(30f, 14f),
    TRIANGLE(20f, 60f),
    DIAMOND(18f, 0f),
    APPLE(28f, 15f),
    ANCHOR(30f, 15f),
    BIRD(30f, 12f, mirror = true),
    DUCK(32f, 8f, mirror = true),
    BOAT(34f, 7f),
    ;

    /** Built once, in the box from -0.5 to 0.5. */
    val parts: List<Part> by lazy { build(this) }
}

/** Draws [pattern] in [inks] over [background], the size of the drawing area. [scale] shrinks it (previews). */
internal fun DrawScope.drawPattern(pattern: Pattern, inks: List<Color>, background: Color, scale: Float = 1f) {
    if (inks.isEmpty()) return
    val unit = density * scale
    when (pattern.lines) {
        null -> drawMotifs(pattern, inks, background, unit)
        Lines.WAVES -> drawWaves(inks, unit, zigzag = false)
        Lines.ZIGZAG -> drawWaves(inks, unit, zigzag = true)
        Lines.STRIPES -> drawStripes(inks, unit)
        Lines.GINGHAM -> drawGingham(inks, unit)
        Lines.HONEYCOMB -> drawHoneycomb(inks, unit)
    }
}

private fun DrawScope.drawMotifs(pattern: Pattern, inks: List<Color>, background: Color, unit: Float) {
    val motifs = pattern.motifs.ifEmpty { return }
    val cell = pattern.cell * unit
    val rowHeight = if (pattern.regular) cell * 0.5f else cell * 0.87f
    val columns = ceil(size.width / cell).toInt() + 1
    val rows = ceil(size.height / rowHeight).toInt() + 1
    for (row in -1..rows) {
        for (column in -1..columns) {
            // Every other row moves half a cell, like bricks.
            val x = (column + if (row % 2 != 0) 0.5f else 0f) * cell
            val y = row * rowHeight
            if (pattern.regular) {
                val motif = motifs[Math.floorMod(row, motifs.size)]
                drawMotif(motif, Offset(x, y), motif.size * unit, 0f, false, Math.floorMod(row, inks.size), inks, background)
                continue
            }
            if (noise(column, row, 1) < 0.12f) continue
            val motif = motifs[(noise(column, row, 2) * motifs.size).toInt().coerceAtMost(motifs.size - 1)]
            val jitter = cell * 0.36f
            val at = Offset(x + (noise(column, row, 3) - 0.5f) * jitter, y + (noise(column, row, 4) - 0.5f) * jitter)
            val size = motif.size * unit * (0.78f + 0.22f * noise(column, row, 5))
            val turn = (noise(column, row, 6) - 0.5f) * 2f * motif.spin
            val flip = motif.mirror && noise(column, row, 7) < 0.5f
            val ink = (noise(column, row, 8) * inks.size).toInt().coerceAtMost(inks.size - 1)
            drawMotif(motif, at, size, turn, flip, ink, inks, background)
        }
    }
}

/**
 * A sign of the pattern for a small preview, in one [color]: its first motif filling most of the area, or,
 * for lines and for dots and confetti that say little alone, the pattern itself at [scale].
 */
internal fun DrawScope.drawPatternSign(pattern: Pattern, color: Color, background: Color, scale: Float) {
    val motif = pattern.motifs.firstOrNull()
    when {
        // Solid bands would fill the whole preview: lighter bands, deeper crossings, as on the fabric.
        pattern.lines == Lines.GINGHAM ->
            drawPattern(pattern, listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0.6f)), background, scale)
        pattern.lines != null || motif == null || (motif in SaysLittleAlone && pattern.regular) ->
            drawPattern(pattern, listOf(color, color), background, scale)
        // A little heap of the pattern's motifs, each in its own size, turned this way and that.
        motif in SaysLittleAlone -> {
            val largest = pattern.motifs.maxOf { it.size }
            HeapSpots.forEachIndexed { i, (x, y, turn) ->
                val each = pattern.motifs[i % pattern.motifs.size]
                val at = Offset(size.width * x, size.height * y)
                drawMotif(each, at, size.minDimension * 0.34f * each.size / largest, turn, false, 0, listOf(color), background)
            }
        }
        else -> drawMotif(motif, center, size.minDimension * 0.62f, 0f, false, 0, listOf(color), background)
    }
}

private val SaysLittleAlone = setOf(Motif.DOT, Motif.SMALL_DOT, Motif.CONFETTI)

/** Where the heap's motifs go, as fractions of the preview, and how far each is turned. */
private val HeapSpots = listOf(
    Triple(0.3f, 0.3f, 35f),
    Triple(0.72f, 0.3f, -40f),
    Triple(0.52f, 0.52f, 0f),
    Triple(0.28f, 0.72f, -70f),
    Triple(0.7f, 0.72f, 20f),
)

private fun DrawScope.drawMotif(
    motif: Motif,
    at: Offset,
    size: Float,
    turn: Float,
    flip: Boolean,
    ink: Int,
    inks: List<Color>,
    background: Color,
) {
    withTransform({
        translate(at.x, at.y)
        rotate(turn, pivot = Offset.Zero)
        scale(if (flip) -size else size, size, pivot = Offset.Zero)
    }) {
        for (part in motif.parts) {
            val color = when {
                part.hole -> background
                part.fixed != null -> inks[part.fixed % inks.size]
                else -> inks[(ink + part.shift) % inks.size]
            }
            if (part.style != null) drawPath(part.path, color, style = part.style) else drawPath(part.path, color)
        }
    }
}

/** Rows of waves, or of zigzags, in turn in each ink. */
private fun DrawScope.drawWaves(inks: List<Color>, unit: Float, zigzag: Boolean) {
    val gap = 30f * unit
    val length = (if (zigzag) 18f else 56f) * unit
    val height = (if (zigzag) 7f else 5f) * unit
    val stroke = Stroke(2.5f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
    var row = 0
    var y = gap / 2
    while (y < size.height + gap) {
        val path = Path()
        var x = -length
        path.moveTo(x, y)
        while (x < size.width + length) {
            if (zigzag) {
                path.lineTo(x + length / 2, y - height)
                path.lineTo(x + length, y)
            } else {
                path.cubicTo(x + length / 4, y - height * 1.3f, x + length / 4, y - height * 1.3f, x + length / 2, y)
                path.cubicTo(x + length * 3 / 4, y + height * 1.3f, x + length * 3 / 4, y + height * 1.3f, x + length, y)
            }
            x += length
        }
        drawPath(path, inks[row % inks.size], style = stroke)
        row++
        y += gap
    }
}

private fun DrawScope.drawStripes(inks: List<Color>, unit: Float) {
    val period = 26f * unit
    val width = 9f * unit
    val reach = size.width + size.height
    rotate(-35f, pivot = Offset.Zero) {
        var i = 0
        var x = -reach
        while (x < reach) {
            drawRect(inks[i % inks.size], topLeft = Offset(x, -reach), size = Size(width, reach * 3))
            i++
            x += period
        }
    }
}

/** Gingham: bands both ways in the first ink, a deeper shade of it where they cross. */
private fun DrawScope.drawGingham(inks: List<Color>, unit: Float) {
    val period = 28f * unit
    val band = 14f * unit
    val light = inks.first()
    val deep = inks.getOrElse(1) { light }
    var x = 0f
    while (x < size.width) {
        drawRect(light, topLeft = Offset(x, 0f), size = Size(band, size.height))
        x += period
    }
    var y = 0f
    while (y < size.height) {
        drawRect(light, topLeft = Offset(0f, y), size = Size(size.width, band))
        var cross = 0f
        while (cross < size.width) {
            drawRect(deep, topLeft = Offset(cross, y), size = Size(band, band))
            cross += period
        }
        y += period
    }
}

private fun DrawScope.drawHoneycomb(inks: List<Color>, unit: Float) {
    val radius = 17f * unit
    val stroke = Stroke(2f * unit, join = StrokeJoin.Round)
    val hexagon = Path().apply {
        for (k in 0 until 6) {
            val angle = PI / 3 * k
            val x = (radius * cos(angle)).toFloat()
            val y = (radius * sin(angle)).toFloat()
            if (k == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    val stepX = radius * 1.5f
    val stepY = radius * sqrt(3f)
    var column = 0
    var x = 0f
    while (x < size.width + radius) {
        var y = if (column % 2 == 0) 0f else stepY / 2
        while (y < size.height + radius) {
            withTransform({ translate(x, y) }) {
                drawPath(hexagon, inks[(column / 2) % inks.size], style = stroke)
            }
            y += stepY
        }
        column++
        x += stepX
    }
}

/** A repeatable number from 0 to 1 for a cell and a purpose, so the picture is the same every time. */
private fun noise(column: Int, row: Int, salt: Int): Float {
    var h = column * 374761393 + row * 668265263 + salt * 1274126177
    h = (h xor (h ushr 13)) * 1274126177
    h = h xor (h ushr 16)
    return (h and 0xFFFFFF) / 16777216f
}

// ---- The motifs, each in a box from -0.5 to 0.5, y down ----

private fun circle(x: Float, y: Float, r: Float) = oval(x, y, r, r)

private fun oval(x: Float, y: Float, rx: Float, ry: Float) = Path().apply { addOval(Rect(x - rx, y - ry, x + rx, y + ry)) }

private fun roundRect(left: Float, top: Float, right: Float, bottom: Float, r: Float) =
    Path().apply { addRoundRect(RoundRect(left, top, right, bottom, CornerRadius(r))) }

private fun polygon(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
    close()
}

private fun line(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
}

private fun path(block: Path.() -> Unit) = Path().apply(block)

/** A leaf from ([x1], [y1]) to ([x2], [y2]), [width] wide in the middle. */
private fun leaf(x1: Float, y1: Float, x2: Float, y2: Float, width: Float) = path {
    val mx = (x1 + x2) / 2
    val my = (y1 + y2) / 2
    val dx = -(y2 - y1) * width
    val dy = (x2 - x1) * width
    moveTo(x1, y1)
    quadraticTo(mx + dx, my + dy, x2, y2)
    quadraticTo(mx - dx, my - dy, x1, y1)
    close()
}

/** The upper half of a ring around ([x], [y]). */
private fun arch(x: Float, y: Float, outer: Float, inner: Float) = path {
    moveTo(x - outer, y)
    arcTo(Rect(x - outer, y - outer, x + outer, y + outer), 180f, 180f, false)
    lineTo(x + inner, y)
    arcTo(Rect(x - inner, y - inner, x + inner, y + inner), 0f, -180f, false)
    close()
}

private fun star(points: Int, outer: Float, inner: Float) = path {
    for (k in 0 until points * 2) {
        val r = if (k % 2 == 0) outer else inner
        val angle = -PI / 2 + PI / points * k
        val x = (r * cos(angle)).toFloat()
        val y = (r * sin(angle)).toFloat()
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun build(motif: Motif): List<Part> = when (motif) {
    Motif.DOT, Motif.SMALL_DOT -> listOf(Part(circle(0f, 0f, 0.5f)))
    Motif.BUBBLE -> listOf(Part(circle(0f, 0f, 0.42f), stroke = 0.12f), Part(circle(-0.17f, -0.17f, 0.07f)))
    Motif.HEART -> listOf(
        Part(
            path {
                moveTo(0f, 0.45f)
                cubicTo(-0.62f, 0.05f, -0.42f, -0.55f, 0f, -0.22f)
                cubicTo(0.42f, -0.55f, 0.62f, 0.05f, 0f, 0.45f)
                close()
            },
        ),
    )
    Motif.STAR -> listOf(Part(star(5, 0.5f, 0.22f)))
    Motif.SPARKLE -> listOf(
        Part(
            path {
                moveTo(0f, -0.5f)
                quadraticTo(0.07f, -0.07f, 0.5f, 0f)
                quadraticTo(0.07f, 0.07f, 0f, 0.5f)
                quadraticTo(-0.07f, 0.07f, -0.5f, 0f)
                quadraticTo(-0.07f, -0.07f, 0f, -0.5f)
                close()
            },
        ),
    )
    Motif.MOON -> listOf(Part(Path.combine(PathOperation.Difference, circle(0f, 0f, 0.42f), circle(0.2f, -0.12f, 0.36f))))
    Motif.CLOUD -> listOf(
        Part(circle(-0.2f, 0.06f, 0.19f)),
        Part(circle(0.02f, -0.08f, 0.25f)),
        Part(circle(0.24f, 0.07f, 0.17f)),
        Part(roundRect(-0.42f, 0.02f, 0.42f, 0.24f, 0.11f)),
    )
    Motif.BALLOON -> listOf(
        Part(oval(0f, -0.1f, 0.3f, 0.36f)),
        Part(polygon(-0.06f, 0.31f, 0.06f, 0.31f, 0f, 0.24f)),
        Part(path { moveTo(0f, 0.3f); quadraticTo(0.1f, 0.38f, 0f, 0.44f); quadraticTo(-0.09f, 0.5f, 0.02f, 0.56f) }, stroke = 0.03f),
    )
    Motif.CONFETTI -> listOf(Part(roundRect(-0.42f, -0.14f, 0.42f, 0.14f, 0.05f)))
    Motif.SQUIGGLE -> listOf(
        Part(path { moveTo(-0.42f, 0.05f); quadraticTo(-0.21f, -0.3f, 0f, 0.05f); quadraticTo(0.21f, 0.4f, 0.42f, 0.05f) }, stroke = 0.12f),
    )
    Motif.FLOWER -> (0 until 5).map { k ->
        val angle = -PI / 2 + 2 * PI / 5 * k
        Part(circle((0.26 * cos(angle)).toFloat(), (0.26 * sin(angle)).toFloat(), 0.2f))
    } + Part(circle(0f, 0f, 0.14f), shift = 1)
    Motif.LEAF -> listOf(
        Part(leaf(0f, -0.48f, 0f, 0.42f, 0.42f)),
        Part(line(0f, 0.4f, 0f, 0.52f), stroke = 0.05f),
        Part(line(0f, -0.3f, 0f, 0.3f), stroke = 0.035f, hole = true),
    )
    // A right foot from below: the big toe on the left. Flipped, it is a left one.
    Motif.FOOT -> listOf(
        Part(oval(0.02f, -0.04f, 0.19f, 0.18f)),
        Part(oval(0f, 0.1f, 0.16f, 0.2f)),
        Part(oval(-0.01f, 0.24f, 0.14f, 0.2f)),
        Part(circle(-0.12f, -0.38f, 0.08f)),
        Part(circle(0.01f, -0.43f, 0.062f)),
        Part(circle(0.11f, -0.4f, 0.052f)),
        Part(circle(0.19f, -0.34f, 0.045f)),
        Part(circle(0.255f, -0.265f, 0.04f)),
    )
    Motif.PAW -> listOf(
        Part(oval(0f, 0.16f, 0.26f, 0.21f)),
        Part(oval(-0.31f, -0.1f, 0.1f, 0.13f)),
        Part(oval(-0.11f, -0.29f, 0.1f, 0.13f)),
        Part(oval(0.11f, -0.29f, 0.1f, 0.13f)),
        Part(oval(0.31f, -0.1f, 0.1f, 0.13f)),
    )
    Motif.BUTTERFLY -> listOf(
        Part(oval(-0.2f, -0.14f, 0.19f, 0.22f)),
        Part(oval(0.2f, -0.14f, 0.19f, 0.22f)),
        Part(oval(-0.15f, 0.17f, 0.13f, 0.15f)),
        Part(oval(0.15f, 0.17f, 0.13f, 0.15f)),
        Part(line(0f, -0.26f, 0f, 0.3f), stroke = 0.08f, shift = 1),
        Part(path { moveTo(0f, -0.28f); quadraticTo(-0.05f, -0.42f, -0.14f, -0.46f) }, stroke = 0.03f, shift = 1),
        Part(path { moveTo(0f, -0.28f); quadraticTo(0.05f, -0.42f, 0.14f, -0.46f) }, stroke = 0.03f, shift = 1),
    )
    Motif.FISH -> listOf(
        Part(oval(-0.06f, 0f, 0.33f, 0.21f)),
        Part(polygon(0.2f, 0f, 0.48f, -0.2f, 0.48f, 0.2f)),
        Part(circle(-0.22f, -0.04f, 0.045f), hole = true),
    )
    Motif.RAINBOW -> listOf(
        Part(arch(0f, 0.22f, 0.5f, 0.38f), fixed = 0),
        Part(arch(0f, 0.22f, 0.38f, 0.26f), fixed = 1),
        Part(arch(0f, 0.22f, 0.26f, 0.14f), fixed = 2),
    )
    Motif.SNOWFLAKE -> listOf(
        Part(
            path {
                for (k in 0 until 6) {
                    val a = -PI / 2 + PI / 3 * k
                    moveTo(0f, 0f)
                    lineTo((0.46 * cos(a)).toFloat(), (0.46 * sin(a)).toFloat())
                    val bx = (0.27 * cos(a)).toFloat()
                    val by = (0.27 * sin(a)).toFloat()
                    for (side in listOf(-1, 1)) {
                        val b = a + side * PI / 4
                        moveTo(bx, by)
                        lineTo(bx + (0.13 * cos(b)).toFloat(), by + (0.13 * sin(b)).toFloat())
                    }
                }
            },
            stroke = 0.055f,
        ),
    )
    Motif.SUN -> listOf(
        Part(circle(0f, 0f, 0.22f)),
        Part(
            path {
                for (k in 0 until 8) {
                    val a = PI / 4 * k
                    moveTo((0.31 * cos(a)).toFloat(), (0.31 * sin(a)).toFloat())
                    lineTo((0.46 * cos(a)).toFloat(), (0.46 * sin(a)).toFloat())
                }
            },
            stroke = 0.075f,
        ),
    )
    Motif.DROP -> listOf(
        Part(
            path {
                moveTo(0f, -0.48f)
                cubicTo(0.1f, -0.3f, 0.32f, -0.06f, 0.32f, 0.14f)
                cubicTo(0.32f, 0.34f, 0.17f, 0.48f, 0f, 0.48f)
                cubicTo(-0.17f, 0.48f, -0.32f, 0.34f, -0.32f, 0.14f)
                cubicTo(-0.32f, -0.06f, -0.1f, -0.3f, 0f, -0.48f)
                close()
            },
        ),
    )
    Motif.BEAR -> listOf(
        Part(circle(-0.27f, -0.25f, 0.14f)),
        Part(circle(0.27f, -0.25f, 0.14f)),
        Part(circle(0f, 0.04f, 0.36f)),
        Part(circle(-0.27f, -0.25f, 0.065f), shift = 1),
        Part(circle(0.27f, -0.25f, 0.065f), shift = 1),
        Part(oval(0f, 0.17f, 0.15f, 0.11f), shift = 1),
        Part(circle(-0.13f, -0.03f, 0.035f), hole = true),
        Part(circle(0.13f, -0.03f, 0.035f), hole = true),
        Part(oval(0f, 0.12f, 0.05f, 0.035f), hole = true),
    )
    Motif.BUNNY -> listOf(
        Part(oval(-0.13f, -0.22f, 0.085f, 0.25f)),
        Part(oval(0.13f, -0.22f, 0.085f, 0.25f)),
        Part(circle(0f, 0.2f, 0.28f)),
        Part(oval(-0.13f, -0.22f, 0.04f, 0.17f), shift = 1),
        Part(oval(0.13f, -0.22f, 0.04f, 0.17f), shift = 1),
        Part(circle(-0.1f, 0.15f, 0.032f), hole = true),
        Part(circle(0.1f, 0.15f, 0.032f), hole = true),
        Part(oval(0f, 0.25f, 0.04f, 0.028f), shift = 1),
    )
    Motif.CAT -> listOf(
        Part(polygon(-0.36f, -0.02f, -0.3f, -0.44f, -0.05f, -0.2f)),
        Part(polygon(0.36f, -0.02f, 0.3f, -0.44f, 0.05f, -0.2f)),
        Part(oval(0f, 0.1f, 0.36f, 0.3f)),
        Part(circle(-0.13f, 0.05f, 0.04f), hole = true),
        Part(circle(0.13f, 0.05f, 0.04f), hole = true),
        Part(polygon(-0.04f, 0.15f, 0.04f, 0.15f, 0f, 0.2f), shift = 1),
    )
    Motif.CHERRY -> listOf(
        Part(path { moveTo(-0.17f, 0.12f); quadraticTo(-0.05f, -0.15f, 0.08f, -0.38f) }, stroke = 0.04f, fixed = 1),
        Part(path { moveTo(0.17f, 0.16f); quadraticTo(0.12f, -0.12f, 0.08f, -0.38f) }, stroke = 0.04f, fixed = 1),
        Part(leaf(0.08f, -0.38f, 0.4f, -0.42f, 0.32f), fixed = 1),
        Part(circle(-0.17f, 0.26f, 0.17f), fixed = 0),
        Part(circle(0.17f, 0.3f, 0.17f), fixed = 0),
    )
    Motif.MUSHROOM -> listOf(
        Part(roundRect(-0.12f, -0.02f, 0.12f, 0.42f, 0.08f), fixed = 1),
        Part(path { moveTo(-0.46f, 0.04f); cubicTo(-0.46f, -0.5f, 0.46f, -0.5f, 0.46f, 0.04f); close() }, fixed = 0),
        Part(circle(-0.2f, -0.13f, 0.06f), fixed = 1),
        Part(circle(0.05f, -0.24f, 0.07f), fixed = 1),
        Part(circle(0.23f, -0.06f, 0.05f), fixed = 1),
    )
    Motif.TREE -> listOf(
        Part(roundRect(-0.06f, 0.28f, 0.06f, 0.47f, 0.02f), fixed = 1),
        Part(polygon(0f, -0.5f, 0.24f, -0.17f, -0.24f, -0.17f), fixed = 0),
        Part(polygon(0f, -0.32f, 0.33f, 0.06f, -0.33f, 0.06f), fixed = 0),
        Part(polygon(0f, -0.1f, 0.42f, 0.3f, -0.42f, 0.3f), fixed = 0),
    )
    Motif.CROWN -> listOf(
        Part(polygon(-0.42f, 0.28f, -0.46f, -0.18f, -0.2f, 0.02f, 0f, -0.32f, 0.2f, 0.02f, 0.46f, -0.18f, 0.42f, 0.28f)),
        Part(circle(-0.46f, -0.23f, 0.065f), shift = 1),
        Part(circle(0f, -0.38f, 0.07f), shift = 1),
        Part(circle(0.46f, -0.23f, 0.065f), shift = 1),
    )
    Motif.TRIANGLE -> listOf(Part(polygon(0f, -0.45f, 0.42f, 0.3f, -0.42f, 0.3f)))
    Motif.DIAMOND -> listOf(Part(polygon(0f, -0.5f, 0.3f, 0f, 0f, 0.5f, -0.3f, 0f)))
    Motif.APPLE -> listOf(
        Part(line(0f, -0.2f, 0.04f, -0.42f), stroke = 0.05f, fixed = 1),
        Part(leaf(0.05f, -0.36f, 0.33f, -0.43f, 0.3f), fixed = 1),
        Part(
            path {
                moveTo(0f, -0.2f)
                cubicTo(0.2f, -0.38f, 0.48f, -0.25f, 0.46f, 0.06f)
                cubicTo(0.44f, 0.34f, 0.22f, 0.48f, 0f, 0.4f)
                cubicTo(-0.22f, 0.48f, -0.44f, 0.34f, -0.46f, 0.06f)
                cubicTo(-0.48f, -0.25f, -0.2f, -0.38f, 0f, -0.2f)
                close()
            },
            fixed = 0,
        ),
    )
    Motif.ANCHOR -> listOf(
        Part(circle(0f, -0.38f, 0.085f), stroke = 0.07f),
        Part(line(0f, -0.29f, 0f, 0.43f), stroke = 0.08f),
        Part(line(-0.18f, -0.17f, 0.18f, -0.17f), stroke = 0.07f),
        Part(path { moveTo(-0.36f, 0.12f); quadraticTo(-0.32f, 0.44f, 0f, 0.44f); quadraticTo(0.32f, 0.44f, 0.36f, 0.12f) }, stroke = 0.08f),
        Part(polygon(-0.43f, 0.2f, -0.36f, 0.04f, -0.27f, 0.17f)),
        Part(polygon(0.43f, 0.2f, 0.36f, 0.04f, 0.27f, 0.17f)),
    )
    Motif.BIRD -> listOf(
        Part(polygon(-0.28f, 0.02f, -0.5f, -0.12f, -0.46f, 0.14f)),
        Part(oval(-0.04f, 0.06f, 0.3f, 0.2f)),
        Part(circle(0.2f, -0.1f, 0.16f)),
        Part(polygon(0.34f, -0.14f, 0.48f, -0.08f, 0.34f, -0.03f), shift = 1),
        Part(leaf(-0.2f, 0.02f, 0.12f, 0.06f, 0.3f), shift = 1),
        Part(circle(0.24f, -0.13f, 0.03f), hole = true),
    )
    Motif.DUCK -> listOf(
        Part(polygon(-0.3f, 0.02f, -0.5f, -0.1f, -0.42f, 0.16f), fixed = 0),
        Part(oval(-0.02f, 0.16f, 0.4f, 0.22f), fixed = 0),
        Part(circle(0.14f, -0.17f, 0.19f), fixed = 0),
        Part(oval(0.36f, -0.13f, 0.13f, 0.055f), fixed = 1),
        Part(leaf(-0.22f, 0.12f, 0.12f, 0.16f, 0.3f), fixed = 1),
        Part(circle(0.18f, -0.21f, 0.03f), hole = true),
    )
    Motif.BOAT -> listOf(
        Part(line(0f, -0.48f, 0f, 0.16f), stroke = 0.04f),
        Part(polygon(0.04f, -0.46f, 0.04f, 0.1f, 0.38f, 0.1f)),
        Part(polygon(-0.04f, -0.3f, -0.04f, 0.1f, -0.3f, 0.1f)),
        Part(polygon(-0.46f, 0.16f, 0.46f, 0.16f, 0.32f, 0.4f, -0.32f, 0.4f), shift = 1),
    )
}
