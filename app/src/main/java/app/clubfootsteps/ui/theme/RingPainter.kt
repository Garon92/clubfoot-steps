package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StampedPathEffectStyle
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/*
 * Draws the day's ring in a theme's skin (see RingSkin): along a circle, a wave, a zigzag or a hexagon; as a
 * band, a chain of bubbles or hearts, footprints, a vine, a rope, a rainbow; with a boat, a bee or a bear at
 * the tip of the part done.
 */

/** A line of the ring and how to measure along it. */
internal class RingLine(val path: Path) {
    private val measure = PathMeasure().apply { setPath(path, false) }
    val length = measure.length

    /** The part from the start to [part] (0 to 1) of the way round. */
    fun upTo(part: Float): Path {
        val out = Path()
        if (part > 0f) measure.getSegment(0f, length * part.coerceAtMost(1f), out, true)
        return out
    }

    fun position(distance: Float) = measure.getPosition(distance.coerceIn(0f, length))
    fun tangent(distance: Float) = measure.getTangent(distance.coerceIn(0f, length))
}

/** The day's ring at one size: its line, and lines beside it for the skins drawn with more than one. */
internal class RingGeometry(val skin: RingSkin, size: Size, val stroke: Float) {
    val center = Offset(size.width / 2, size.height / 2)
    private val amplitude = when (skin.path) {
        RingPath.WAVE -> stroke * 0.32f
        RingPath.ZIGZAG -> stroke * 0.36f
        RingPath.SCALLOP -> stroke * 0.3f
        RingPath.WOBBLE -> stroke * 0.3f
        else -> 0f
    }
    val radius = minOf(size.width, size.height) / 2 - stroke / 2 - amplitude
    private val lines = HashMap<Float, RingLine>()

    /** The ring's line [offset] further out (negative: in). */
    fun line(offset: Float = 0f): RingLine = lines.getOrPut(offset) { RingLine(ringPath(offset)) }

    private fun ringPath(offset: Float): Path {
        val r = radius + offset
        val a = amplitude
        val cx = center.x
        val cy = center.y
        fun polar(f: (Double) -> Double): Path = Path().apply {
            val n = 360
            for (i in 0..n) {
                val t = -PI / 2 + 2 * PI * i / n
                val rr = f(t)
                val x = cx + (rr * cos(t)).toFloat()
                val y = cy + (rr * sin(t)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        fun polygon(sides: Int): Path = Path().apply {
            // Flat on top, starting at the middle of the top side and going round clockwise.
            val apothem = r
            val corner = apothem / cos(PI / sides)
            val top = -PI / 2
            moveTo(cx, cy + (apothem * sin(top)).toFloat())
            for (i in 0..sides) {
                val t = top + PI / sides + 2 * PI / sides * i
                if (i == sides) lineTo(cx, cy + (apothem * sin(top)).toFloat())
                else lineTo(cx + (corner * cos(t)).toFloat(), cy + (corner * sin(t)).toFloat())
            }
            close()
        }
        return when (skin.path) {
            RingPath.CIRCLE -> polar { r.toDouble() }
            RingPath.WAVE -> polar { r + a * sin(14 * it) }
            RingPath.ZIGZAG -> polar { t ->
                val u = ((t + PI / 2) / (2 * PI) * 22) % 1.0
                r + a * (1 - 4 * abs(u - 0.5))
            }
            RingPath.SCALLOP -> polar { r - a + 2 * a * sqrt(abs(sin(9 * (it + PI / 2)))) }
            RingPath.HEXAGON -> polygon(6)
            RingPath.OCTAGON -> polygon(8)
            RingPath.WOBBLE -> polar { r + a * (0.55 * sin(3 * it + 0.7) + 0.35 * sin(5 * it + 2.1) + 0.1 * sin(11 * it)) }
        }
    }
}

private fun band(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

/** Motifs that look the way they go, turned with the line, rather than standing up. */
private val Turning = setOf(
    Motif.PENCIL, Motif.BONE, Motif.LEAF, Motif.FOOT, Motif.PAW, Motif.SPRIG, Motif.TRIANGLE, Motif.DIAMOND, Motif.ROCKET,
)

/** Motifs drawn facing right, turned round when the ring goes left. */
private val FacingRight = setOf(Motif.DUCK, Motif.BIRD, Motif.BEE, Motif.BOAT, Motif.WHALE)

/**
 * Draws the ring of [g]: [progress] (0 to 1) of it done in [color] and the rest in [track]; [plate] is the
 * colour it lies on, the edge round the stickers at its tip.
 */
internal fun DrawScope.drawRing(g: RingGeometry, progress: Float, color: Color, track: Color, plate: Color, dark: Boolean) {
    val skin = g.skin
    val s = g.stroke
    val p = progress.coerceIn(0f, 1f)
    val line = g.line()
    val natural = MotifInk.natural(dark)
    val ink = MotifInk.mono(color)
    val trackInk = MotifInk.mono(track)
    when (skin.stroke) {
        RingStroke.SOLID -> {
            if (skin.dashedTrack) {
                drawPath(line.path, track, style = Stroke(s * 0.3f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(s * 0.01f, s * 0.75f))))
            } else {
                drawPath(line.path, track, style = band(s))
            }
            if (p > 0f) drawPath(line.upTo(p), color, style = band(s))
        }
        RingStroke.CANDY -> {
            drawPath(line.path, track, style = band(s))
            if (p > 0f) {
                val done = line.upTo(p)
                drawPath(done, color, style = band(s))
                val stripe = Path().apply { addPath(polygon(-s * 0.42f, -s * 0.5f, s * 0.02f, -s * 0.5f, s * 0.42f, s * 0.5f, -s * 0.02f, s * 0.5f)) }
                val inner = g.line().let { if (it.length * p > s) innerPart(it, s * 0.5f, it.length * p - s * 0.5f) else null }
                if (inner != null) {
                    drawPath(inner, plate, style = Stroke(s, pathEffect = PathEffect.stampedPathEffect(stripe, s * 1.15f, 0f, StampedPathEffectStyle.Rotate)))
                }
            }
        }
        RingStroke.BEADS, RingStroke.DOTTED -> {
            val bead = skin.bead ?: Motif.DOT
            val size = if (skin.stroke == RingStroke.DOTTED) s * 0.95f else s * 1.75f
            val n = max(8, (line.length / (size * if (skin.stroke == RingStroke.DOTTED) 1.5f else 1.16f)).roundToInt())
            val filled = (n * p + 0.5f).toInt()
            if (skin.stroke == RingStroke.BEADS) {
                drawPath(line.path, track, style = band(s * 0.22f))
                if (p > 0f) drawPath(line.upTo(p), color, style = band(s * 0.22f))
            }
            for (i in 0 until n) {
                val d = (i + 0.5f) * line.length / n
                val at = line.position(d)
                val turn = if (bead in Turning) angle(line.tangent(d)) + 90f else 0f
                if (i < filled) {
                    at(at.x, at.y, size, turn) { motif(bead, if (skin.natural) natural else ink, i) }
                } else {
                    at(at.x, at.y, size * 0.78f, turn) { motif(bead, trackInk, i) }
                }
            }
        }
        RingStroke.ROPE -> {
            val twist = Path().apply { addPath(polygon(-s * 0.3f, -s * 0.5f, s * 0.06f, -s * 0.5f, s * 0.3f, s * 0.5f, -s * 0.06f, s * 0.5f)) }
            val effect = PathEffect.stampedPathEffect(twist, s * 0.62f, 0f, StampedPathEffectStyle.Rotate)
            drawPath(line.path, track, style = band(s * 0.8f))
            drawPath(line.path, shiftL(track, -0.08), style = Stroke(s * 0.8f, pathEffect = effect))
            if (p > 0f) {
                val done = line.upTo(p)
                drawPath(done, color, style = band(s))
                drawPath(done, shiftL(color, if (dark) 0.12 else -0.12), style = Stroke(s, pathEffect = effect))
            }
        }
        RingStroke.DOUBLE -> for (offset in listOf(-s * 0.3f, s * 0.3f)) {
            val l = g.line(offset)
            drawPath(l.path, track, style = band(s * 0.3f))
            if (p > 0f) drawPath(l.upTo(p), color, style = band(s * 0.32f))
        }
        RingStroke.STITCHED -> {
            val seam = PathEffect.dashPathEffect(floatArrayOf(s * 0.42f, s * 0.32f))
            drawPath(line.path, track, style = band(s))
            if (p > 0f) drawPath(line.upTo(p), color, style = band(s))
            for (offset in listOf(-s * 0.28f, s * 0.28f)) {
                val l = g.line(offset)
                drawPath(l.path, shiftL(track, if (dark) 0.12 else -0.12), style = Stroke(s * 0.1f, pathEffect = seam))
                if (p > 0f) drawPath(l.upTo(p), plate, style = Stroke(s * 0.1f, pathEffect = seam))
            }
        }
        RingStroke.RAINBOW -> {
            drawPath(line.path, track, style = band(s))
            if (p > 0f) {
                val colors = rainbow(dark)
                val w = s / colors.size
                colors.forEachIndexed { i, c ->
                    val l = g.line(s / 2 - w * (i + 0.5f))
                    drawPath(l.upTo(p), c, style = Stroke(w * 1.08f, cap = StrokeCap.Round))
                }
            }
        }
        RingStroke.STEPS -> {
            drawPath(line.path, track, style = Stroke(s * 0.16f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(s * 0.4f, s * 0.45f))))
            val bead = skin.bead ?: Motif.FOOT
            val step = s * 1.25f
            val n = (line.length * p / step).toInt()
            for (i in 0 until n) {
                val d = (i + 0.5f) * step
                val at = line.position(d)
                val t = line.tangent(d)
                val side = if (i % 2 == 0) -1f else 1f
                val x = at.x - t.y * side * s * 0.3f
                val y = at.y + t.x * side * s * 0.3f
                at(x, y, s * 1.3f, angle(t) + 90f, flip = side > 0) { motif(bead, ink) }
            }
        }
        RingStroke.VINE -> {
            drawPath(line.path, track, style = band(s * 0.22f))
            if (p > 0f) {
                drawPath(line.upTo(p), color, style = band(s * 0.26f))
                val bead = skin.bead ?: Motif.LEAF
                val step = s * 1.3f
                val n = (line.length * p / step).toInt()
                for (i in 0 until n) {
                    val d = (i + 0.6f) * step
                    val at = line.position(d)
                    val t = line.tangent(d)
                    val side = if (i % 2 == 0) -1f else 1f
                    val x = at.x - t.y * side * s * 0.42f
                    val y = at.y + t.x * side * s * 0.42f
                    at(x, y, s * 1.35f, angle(t) + 90f + side * 55f) { motif(bead, if (skin.natural) natural else ink, i) }
                }
            }
        }
        RingStroke.YARN -> {
            drawPath(line.path, track, style = band(s * 0.3f))
            if (p > 0f) {
                val done = line.upTo(p)
                drawPath(done, color, style = band(s * 0.85f))
                val twist = Path().apply { addPath(polygon(-s * 0.06f, -s * 0.42f, s * 0.06f, -s * 0.42f, s * 0.2f, s * 0.42f, s * 0.08f, s * 0.42f)) }
                drawPath(done, shiftL(color, if (dark) 0.14 else -0.12), style = Stroke(s * 0.85f, pathEffect = PathEffect.stampedPathEffect(twist, s * 0.45f, 0f, StampedPathEffectStyle.Rotate)))
            }
        }
        RingStroke.RAYS -> {
            drawPath(line.path, track, style = band(s))
            if (p > 0f) {
                val done = line.upTo(p)
                val ray = oklch(if (dark) 0.74 else 0.84, 0.16, 80.0)
                val step = s * 1.25f
                val n = (line.length * p / step).toInt()
                for (i in 0 until n) {
                    val d = (i + 0.5f) * step
                    val at = line.position(d)
                    val out = (at - g.center).let { it / it.getDistance() }
                    val t = line.tangent(d)
                    val base = at + out * (s * 0.4f)
                    drawPath(
                        polygon(
                            base.x + t.x * s * 0.28f, base.y + t.y * s * 0.28f,
                            base.x + out.x * s * 0.7f, base.y + out.y * s * 0.7f,
                            base.x - t.x * s * 0.28f, base.y - t.y * s * 0.28f,
                        ),
                        ray,
                    )
                }
                drawPath(done, color, style = band(s))
            }
        }
        RingStroke.SPARKLY -> {
            drawPath(line.path, track, style = band(s))
            if (p > 0f) {
                drawPath(line.upTo(p), color, style = band(s))
                val random = Random(7)
                val step = s * 1.7f
                val n = (line.length * p / step).toInt()
                val light = if (dark) Color(0xFFFFF2B8) else Color.White
                for (i in 0 until n) {
                    val d = (i + random.nextFloat()) * step
                    val at = line.position(d)
                    val out = (at - g.center).let { it / it.getDistance() }
                    val shift = (random.nextFloat() - 0.5f) * s * 0.9f
                    at(at.x + out.x * shift, at.y + out.y * shift, s * (0.55f + random.nextFloat() * 0.5f)) { sparkle(light) }
                }
            }
        }
        RingStroke.CONFETTI -> {
            drawPath(line.path, track, style = Stroke(s * 0.25f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(s * 0.5f, s * 0.5f))))
            val random = Random(3)
            val step = s * 0.7f
            val n = (line.length * p / step).toInt()
            for (i in 0 until n) {
                val d = (i + 0.5f) * step
                val at = line.position(d)
                val out = (at - g.center).let { it / it.getDistance() }
                val shift = (random.nextFloat() - 0.5f) * s * 0.6f
                at(at.x + out.x * shift, at.y + out.y * shift, s * 0.95f, random.nextFloat() * 360f) { motif(Motif.CONFETTI, natural, i) }
            }
        }
        RingStroke.BEVEL -> {
            drawPath(line.path, track, style = band(s))
            if (p > 0f) {
                drawPath(line.upTo(p), color, style = band(s))
                drawPath(g.line(-s * 0.3f).upTo(p), shiftL(color, 0.14).copy(alpha = 0.8f), style = band(s * 0.16f))
                drawPath(g.line(s * 0.32f).upTo(p), shiftL(color, -0.14).copy(alpha = 0.8f), style = band(s * 0.14f))
            }
        }
    }
    val head = skin.head ?: return
    val d = line.length * p
    val at = line.position(d)
    val t = line.tangent(d)
    val turn = if (head in Turning) angle(t) else 0f
    val flip = when (head) {
        in FacingRight -> t.x < 0f
        Motif.FISH -> t.x > 0f
        else -> false
    }
    sticker(head, at.x, at.y, s * 2.5f, plate, s * 0.12f, dark, turn = turn, flip = flip)
}

private fun angle(t: Offset) = Math.toDegrees(atan2(t.y.toDouble(), t.x.toDouble())).toFloat()

/** The part of [line] between [from] and [to] along it. */
private fun innerPart(line: RingLine, from: Float, to: Float): Path? {
    if (to <= from) return null
    val measure = PathMeasure().apply { setPath(line.path, false) }
    val out = Path()
    measure.getSegment(from, to, out, true)
    return out
}
