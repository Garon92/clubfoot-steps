package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/*
 * The patterns buttons and cards are filled with, and the shades they are drawn in. Text on a button must read
 * as well as on its plain colour, so what lies under the text is only ever a shade further from the text's
 * colour (darker under white text, lighter under dark text); brighter things fade out towards the text.
 */

/** [color] [dl] lighter (negative: darker) in OKLCH. */
internal fun shiftL(color: Color, dl: Double): Color {
    val o = color.toOklch()
    return Oklch((o.l + dl).coerceIn(0.0, 1.0), o.c, o.h).toColor().copy(alpha = color.alpha)
}

/** Which way is away from [label] for [color]: -1 darker, 1 lighter. */
private fun away(color: Color, label: Color) = if (label.toOklch().l > color.toOklch().l) -1.0 else 1.0

/**
 * A shade of [base] for a pattern under text of [label]: [amount] of lightness away from the text (darker under
 * light text, lighter under dark text); where there is no room that way, towards it, but only so far that the
 * text keeps three quarters of its contrast, and never less than 4.5:1.
 */
internal fun patternShade(base: Color, label: Color, amount: Double): Color {
    val o = base.toOklch()
    val away = away(base, label)
    val room = if (away < 0) o.l else 1.0 - o.l
    if (room >= amount * 0.7) return shiftL(base, away * minOf(amount, room))
    val least = maxOf(4.5, contrast(base, label) * 0.75)
    var step = amount
    while (step > 0.004) {
        val shade = shiftL(base, -away * step)
        if (contrast(shade, label) >= least) return shade
        step *= 0.7
    }
    return base
}

/** [color], moved away from [label] in lightness just as far as it takes for the text to have [target] contrast on it. */
internal fun keepContrast(color: Color, label: Color, target: Double): Color {
    if (contrast(color, label) >= target) return color
    val away = away(color, label)
    var low = 0.0
    var high = 1.0
    repeat(22) {
        val mid = (low + high) / 2
        if (contrast(shiftL(color, away * mid), label) >= target) high = mid else low = mid
    }
    return shiftL(color, away * high)
}

/** [color] at [alpha] over [under], as it shows. */
internal fun over(color: Color, alpha: Float, under: Color) = Color(
    red = color.red * alpha + under.red * (1 - alpha),
    green = color.green * alpha + under.green * (1 - alpha),
    blue = color.blue * alpha + under.blue * (1 - alpha),
)

/** The wallpaper under a see-through colour that would take most from text of [label]: white under light text, black under dark. */
internal fun worstUnder(color: Color, label: Color) = if (away(color, label) < 0) Color.White else Color.Black

/**
 * [color] to be laid [alpha] see-through over any wallpaper under text of [label]: moved away from the text
 * until, even over the wallpaper that takes most from it, the text has [target] contrast.
 */
internal fun glass(color: Color, label: Color, target: Double, alpha: Float): Color {
    val under = worstUnder(color, label)
    val away = away(color, label)
    var low = 0.0
    var high = 1.0
    if (contrast(over(color, alpha, under), label) >= target) return color.copy(alpha = alpha)
    repeat(22) {
        val mid = (low + high) / 2
        if (contrast(over(shiftL(color, away * mid), alpha, under), label) >= target) high = mid else low = mid
    }
    return shiftL(color, away * high).copy(alpha = alpha)
}

/** How many steps a pattern fades out in beside text. */
private const val FadeSteps = 5

/**
 * Draws [block] only away from [clear] (where text is): fully at the ends of [area], fading out in steps over
 * [fade] towards the text, not at all beside it. [block] gets how strong to draw, 1 being fully.
 *
 * In strips side by side, not through an offscreen layer with the fade wiped in: such a layer, under the
 * sketched outline that reaches a little past a button's edges, brought the emulator's graphics to a halt.
 */
internal fun DrawScope.awayFrom(clear: Rect, area: Rect, fade: Float, block: DrawScope.(strength: Float) -> Unit) {
    if (clear.isEmpty) {
        block(1f)
        return
    }
    // The whole height of what is drawn, a teddy's ears and all.
    val outer = area.inflate(area.height)
    clipRect(outer.left, outer.top, clear.left - fade, outer.bottom) { block(1f) }
    clipRect(clear.right + fade, outer.top, outer.right, outer.bottom) { block(1f) }
    val step = fade / FadeSteps
    for (i in 0 until FadeSteps) {
        val strength = 1f - (i + 0.5f) / FadeSteps
        val left = clear.left - fade + step * i
        clipRect(left, outer.top, left + step, outer.bottom) { block(strength) }
        val right = clear.right + fade - step * i
        clipRect(right - step, outer.top, right, outer.bottom) { block(strength) }
    }
}

private val RainbowHues = doubleArrayOf(25.0, 60.0, 95.0, 150.0, 235.0, 300.0)

/** A rainbow's colours, red first. */
internal fun rainbow(dark: Boolean): List<Color> = RainbowHues.map { oklch(if (dark) 0.68 else 0.74, 0.16, it) }

/**
 * Draws [pattern] over [a] (clipped to its shape already) in [color], [k] pixels to a dp. [bold] is the
 * stronger version shown away from text: some patterns then take colours of their own (gold stars, confetti),
 * drawn [strength] as strong ([color] comes as it is to be drawn).
 */
internal fun DrawScope.patternShapes(pattern: Pattern, a: Rect, color: Color, k: Float, bold: Boolean, dark: Boolean, strength: Float = 1f) {
    val random = Random((a.width.toInt() * 31 + a.height.toInt()) * 7 + pattern.ordinal)
    fun rnd(from: Float, to: Float) = from + random.nextFloat() * (to - from)
    fun Color.own() = if (strength >= 1f) this else copy(alpha = alpha * strength)
    when (pattern) {
        Pattern.NONE, Pattern.GLOSS, Pattern.IRIDESCENT -> Unit
        Pattern.STRIPES, Pattern.CANDY, Pattern.RAINBOW -> {
            if (pattern == Pattern.RAINBOW && !bold) return
            val band = (if (pattern == Pattern.STRIPES) 6f else 8f) * k
            val gap = if (pattern == Pattern.RAINBOW) band else band * 1.2f
            val slant = min(a.height, 64f * k) * 0.75f
            val colors = if (pattern == Pattern.RAINBOW) rainbow(dark).map { it.own() } else listOf(color)
            var x = a.left - slant - band
            var i = 0
            while (x < a.right + band) {
                drawPath(polygon(x + slant, a.top, x + slant + band, a.top, x + band, a.bottom, x, a.bottom), colors[i++ % colors.size])
                x += band + gap
            }
        }
        Pattern.BRETON -> {
            var y = a.top + 4f * k
            while (y < a.bottom) {
                drawRect(color, Offset(a.left, y), Size(a.width, 4.5f * k))
                y += 11f * k
            }
        }
        Pattern.DOTS -> {
            val step = 15f * k
            var row = 0
            var y = a.top + step * 0.4f
            while (y < a.bottom + step) {
                var x = a.left + if (row % 2 == 0) step * 0.25f else step * 0.75f
                while (x < a.right + step) {
                    drawCircle(color, 3.4f * k, Offset(x, y))
                    x += step
                }
                y += step * 0.6f
                row++
            }
        }
        Pattern.SPOTS -> {
            val n = (a.width * a.height / (26f * k * 26f * k)).toInt().coerceIn(4, 80)
            repeat(n) { drawCircle(color, rnd(2.2f, 5.5f) * k, Offset(rnd(a.left, a.right), rnd(a.top, a.bottom))) }
        }
        Pattern.CHECKS -> {
            val band = 7f * k
            val c = color.copy(alpha = color.alpha * 0.6f)
            var x = a.left
            while (x < a.right) {
                drawRect(c, Offset(x, a.top), Size(band, a.height))
                x += band * 2
            }
            var y = a.top
            while (y < a.bottom) {
                drawRect(c, Offset(a.left, y), Size(a.width, band))
                y += band * 2
            }
        }
        Pattern.ZIGZAG -> {
            val period = 13f * k
            val amp = 3.4f * k
            var y = a.top + 6f * k
            while (y < a.bottom + amp) {
                val p = Path()
                var x = a.left - period
                p.moveTo(x, y)
                var up = true
                while (x < a.right + period) {
                    x += period / 2
                    p.lineTo(x, if (up) y - amp else y + amp)
                    up = !up
                }
                drawPath(p, color, style = roundStroke(2.4f * k))
                y += 13f * k
            }
        }
        Pattern.WAVES -> {
            val length = 26f * k
            val amp = 2.6f * k
            var y = a.top + 8f * k
            var row = 0
            while (y < a.bottom + amp) {
                val p = Path()
                var x = a.left - length
                p.moveTo(x, y)
                val shift = if (row % 2 == 0) 0f else length / 2
                while (x < a.right + length) {
                    x += length / 12
                    p.lineTo(x, y + amp * sin(((x + shift) / length * 2 * PI)).toFloat())
                }
                drawPath(p, color, style = roundStroke(2f * k))
                y += 14f * k
                row++
            }
        }
        Pattern.SCALES -> {
            val r = 7f * k
            var row = 0
            var y = a.top
            while (y < a.bottom + r) {
                var x = a.left + if (row % 2 == 0) 0f else r
                while (x < a.right + r) {
                    drawArc(color, 0f, 180f, false, Offset(x - r, y - r), Size(r * 2, r * 2), style = Stroke(1.5f * k))
                    x += r * 2
                }
                y += r * 0.9f
                row++
            }
        }
        Pattern.HONEYCOMB -> {
            val r = 7.5f * k
            val w = r * sqrt(3f)
            var row = 0
            var y = a.top
            while (y < a.bottom + r) {
                var x = a.left + if (row % 2 == 0) 0f else w / 2
                while (x < a.right + w) {
                    val hex = Path()
                    for (i in 0 until 6) {
                        val angle = PI / 3 * i + PI / 6
                        val px = x + r * kotlin.math.cos(angle).toFloat()
                        val py = y + r * sin(angle).toFloat()
                        if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                    }
                    hex.close()
                    drawPath(hex, color, style = Stroke(1.4f * k))
                    x += w
                }
                y += r * 1.5f
                row++
            }
        }
        Pattern.FACETS -> {
            val s = min(a.height, 40f * k)
            var row = 0
            var y = a.top
            while (y < a.bottom) {
                var x = a.left - s / 2 + if (row % 2 == 0) 0f else s / 2
                var i = 0
                while (x < a.right) {
                    val up = i % 2 == 0
                    val tri = if (up) polygon(x, y + s, x + s / 2, y, x + s, y + s) else polygon(x, y, x + s, y, x + s / 2, y + s)
                    val shade = (i + row) % 3
                    if (shade != 2) drawPath(tri, if (shade == 0) color else color.copy(alpha = color.alpha * 0.45f))
                    x += s / 2
                    i++
                }
                y += s
                row++
            }
        }
        Pattern.ARGYLE -> {
            val w = 22f * k
            val h = 30f * k
            var row = 0
            var y = a.top - h / 2
            while (y < a.bottom + h / 2) {
                var x = a.left + if (row % 2 == 0) 0f else w / 2
                while (x < a.right + w) {
                    drawPath(polygon(x, y - h / 2, x + w / 2, y, x, y + h / 2, x - w / 2, y), color.copy(alpha = color.alpha * if (row % 2 == 0) 1f else 0.5f))
                    x += w
                }
                y += h / 2
                row++
            }
        }
        Pattern.HATCH -> {
            val step = 5f * k
            var x = a.left - a.height
            while (x < a.right) {
                val j = rnd(-0.8f, 0.8f) * k
                drawLine(color, Offset(x + j, a.bottom), Offset(x + a.height * 0.6f, a.top), 1.1f * k)
                x += step
            }
        }
        Pattern.STARRY -> {
            val n = (a.width * a.height / (24f * k * 24f * k)).toInt().coerceIn(4, 70)
            val ink = if (bold) MotifInk.natural(dark).faded(strength) else MotifInk.mono(color)
            repeat(n) { i ->
                val x = rnd(a.left, a.right)
                val y = rnd(a.top, a.bottom)
                if (i % 3 == 0) {
                    at(x, y, rnd(6f, 9f) * k, rnd(-20f, 20f)) { motif(Motif.STAR, ink) }
                } else {
                    drawCircle(if (bold) Color.White.copy(alpha = 0.85f).own() else color, rnd(0.8f, 1.6f) * k, Offset(x, y))
                }
            }
        }
        Pattern.GLITTER -> {
            val n = (a.width * a.height / (14f * k * 14f * k)).toInt().coerceIn(8, 160)
            val colors = if (bold) listOf(Color.White, oklch(0.9, 0.12, 90.0), oklch(0.85, 0.1, 340.0), oklch(0.88, 0.08, 200.0)).map { it.own() } else listOf(color)
            repeat(n) { i ->
                val x = rnd(a.left, a.right)
                val y = rnd(a.top, a.bottom)
                val c = colors[i % colors.size]
                if (i % 9 == 0) at(x, y, rnd(6f, 9f) * k) { sparkle(c) } else drawCircle(c, rnd(0.7f, 1.7f) * k, Offset(x, y))
            }
        }
        Pattern.VEINS -> {
            val n = max(2, (a.width * a.height / (60f * k * 60f * k)).toInt().coerceAtMost(14))
            repeat(n) {
                val x0 = rnd(a.left, a.right)
                val y0 = rnd(a.top, a.bottom)
                val p = Path()
                p.moveTo(x0, y0)
                p.cubicTo(
                    x0 + rnd(-30f, 30f) * k, y0 + rnd(-20f, 20f) * k,
                    x0 + rnd(-30f, 30f) * k, y0 + rnd(-20f, 20f) * k,
                    x0 + rnd(-50f, 50f) * k, y0 + rnd(-30f, 30f) * k,
                )
                drawPath(p, color, style = roundStroke(rnd(0.8f, 1.6f) * k))
            }
        }
        Pattern.BUMPS -> {
            val r = 6f * k
            var row = 0
            var y = a.top + r * 0.6f
            while (y < a.bottom + r) {
                var x = a.left + if (row % 2 == 0) 0f else r
                while (x < a.right + r) {
                    if (bold) drawCircle(Color.White.copy(alpha = 0.5f).own(), r * 0.22f, Offset(x - r * 0.3f, y - r * 0.3f))
                    else drawCircle(color, r * 0.9f, Offset(x, y), style = Stroke(1.3f * k))
                    x += r * 2
                }
                y += r * 1.7f
                row++
            }
        }
        Pattern.RULED -> {
            var y = a.top + 22f * k
            while (y < a.bottom) {
                drawLine(color, Offset(a.left, y), Offset(a.right, y), 1f * k)
                y += 22f * k
            }
            drawLine(color, Offset(a.left + 26f * k, a.top), Offset(a.left + 26f * k, a.bottom), 1.2f * k)
        }
        Pattern.FELT -> {
            val n = (a.width * a.height / (7f * k * 7f * k)).toInt().coerceIn(20, 320)
            repeat(n) { drawCircle(color, rnd(0.5f, 1.1f) * k, Offset(rnd(a.left, a.right), rnd(a.top, a.bottom))) }
        }
        Pattern.CONFETTI -> {
            val n = (a.width * a.height / (22f * k * 22f * k)).toInt().coerceIn(5, 90)
            val ink = if (bold) MotifInk.natural(dark).faded(strength) else MotifInk.mono(color)
            repeat(n) { i -> at(rnd(a.left, a.right), rnd(a.top, a.bottom), rnd(5f, 8f) * k, rnd(0f, 360f)) { motif(Motif.CONFETTI, ink, i) } }
        }
    }
}
