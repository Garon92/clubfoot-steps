package app.clubfootsteps.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/*
 * The themes' wallpapers are drawn, not pictures from files: each is a little scene (the sea with its
 * waves, a meadow, soap bubbles, …) made of the things in Things.kt with the helpers here, at any size
 * (the gallery draws them small). ThemedBackground draws one into a layer of its own, once.
 */

/** A colour of the light theme and the one that takes its place in the dark theme. */
@Immutable
internal class Tone(val light: Color, val dark: Color)

internal fun oklch(l: Double, c: Double, h: Double, alpha: Float = 1f): Color =
    Oklch(l.coerceIn(0.0, 1.0), c, h).toColor().copy(alpha = alpha)

/** A background colour: at night as far above black as it is below white by day, and calmer. */
internal fun ground(l: Double, c: Double, h: Double) =
    Tone(oklch(l, c, h), oklch((1.15 - l).coerceIn(0.13, 0.36), minOf(c, 0.05), h))

/** A thing in the picture: darker than the background by day, as much lighter than it at night. */
internal fun ink(l: Double, c: Double, h: Double, alpha: Float = 1f) =
    Tone(oklch(l, c, h, alpha), oklch((1.15 - l).coerceIn(0.26, 0.82), c * 0.85, h, alpha))

/** A light thing (a cloud, the moon, snow, a daisy) that stays light at night, at [night] of its lightness. */
internal fun glow(l: Double, c: Double, h: Double, alpha: Float = 1f, night: Double = 0.62) =
    Tone(oklch(l, c, h, alpha), oklch(l * night, c * 0.8, h, alpha))

/** The same colour by day and at night. */
internal fun same(color: Color) = Tone(color, color)

internal fun same(l: Double, c: Double, h: Double, alpha: Float = 1f) = same(oklch(l, c, h, alpha))

/** A colour by day and another, [nightL] light, at night: for silhouettes, which stay dark at night. */
internal fun tone(l: Double, nightL: Double, c: Double, h: Double, alpha: Float = 1f) =
    Tone(oklch(l, c, h, alpha), oklch(nightL, c * 0.6, h, alpha))

internal val Shine = Tone(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.3f))
internal val Eye = Tone(Color(0xFF2B2522), Color(0xFF2B2522))

/**
 * What a wallpaper is drawn with: day or night, [u] pixels a dp, the area, and random numbers of its
 * own, so the picture comes out the same every time.
 */
internal class Scene(val dark: Boolean, val u: Float, val width: Float, val height: Float, seed: Int) {
    val random = Random(seed)

    /** The tone's colour by day or at night. */
    val Tone.c: Color get() = if (this@Scene.dark) this.dark else this.light

    fun dp(value: Float) = value * u
    fun rnd(from: Float, to: Float) = from + random.nextFloat() * (to - from)
    fun chance(p: Float) = random.nextFloat() < p
    fun <T> pick(items: List<T>): T = items[random.nextInt(items.size)]
    fun sign() = if (random.nextBoolean()) 1f else -1f
}

/** Draws [block] in a box from -0.5 to 0.5 centred on ([x], [y]), [size] wide, turned by [turn] degrees. */
internal inline fun DrawScope.at(
    x: Float,
    y: Float,
    size: Float,
    turn: Float = 0f,
    flip: Boolean = false,
    block: DrawScope.() -> Unit,
) = withTransform({
    translate(x, y)
    if (turn != 0f) rotate(turn, pivot = Offset.Zero)
    scale(if (flip) -size else size, size, pivot = Offset.Zero)
}, block)

/** The whole area, from [top] down to [bottom] (through [middle], if given). */
internal fun DrawScope.sky(s: Scene, top: Tone, bottom: Tone, middle: Tone? = null) = with(s) {
    val colors = listOfNotNull(top.c, middle?.c, bottom.c)
    drawRect(Brush.verticalGradient(colors, 0f, size.height))
}

/** A soft round light (the sun's glow, the moon's). */
internal fun DrawScope.halo(x: Float, y: Float, radius: Float, color: Color) {
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), Offset(x, y), radius), radius, Offset(x, y))
}

/**
 * Points spread evenly but at random over the area (and [overhang] beyond its edges, so things can be cut by
 * them), none closer than [spacing] to another: Bridson's Poisson-disc sampling. [keep] can leave places out.
 */
internal fun Scene.spread(
    spacing: Float,
    top: Float = 0f,
    bottom: Float = height,
    overhang: Float = spacing * 0.3f,
    keep: (Offset) -> Boolean = { true },
): List<Offset> {
    val left = -overhang
    val right = width + overhang
    val upper = top - overhang
    val lower = bottom + overhang
    val cell = spacing / sqrt(2f)
    val columns = ceil((right - left) / cell).toInt() + 1
    val rows = ceil((lower - upper) / cell).toInt() + 1
    val grid = arrayOfNulls<Offset>(columns * rows)
    val points = mutableListOf<Offset>()
    val active = mutableListOf<Offset>()
    fun slot(p: Offset) = floor((p.x - left) / cell).toInt() + floor((p.y - upper) / cell).toInt() * columns
    fun free(p: Offset): Boolean {
        val cx = floor((p.x - left) / cell).toInt()
        val cy = floor((p.y - upper) / cell).toInt()
        for (y in cy - 2..cy + 2) for (x in cx - 2..cx + 2) {
            if (x !in 0 until columns || y !in 0 until rows) continue
            val q = grid[x + y * columns] ?: continue
            if (hypot(q.x - p.x, q.y - p.y) < spacing) return false
        }
        return true
    }
    fun add(p: Offset) {
        grid[slot(p)] = p
        active += p
        points += p
    }
    add(Offset(rnd(left, right), rnd(upper, lower)))
    while (active.isNotEmpty()) {
        val i = random.nextInt(active.size)
        val p = active[i]
        var found = false
        for (attempt in 0 until 24) {
            val angle = random.nextFloat() * 2 * PI
            val distance = spacing * (1 + random.nextFloat())
            val q = Offset(p.x + (distance * cos(angle)).toFloat(), p.y + (distance * sin(angle)).toFloat())
            if (q.x < left || q.x >= right || q.y < upper || q.y >= lower || !free(q)) continue
            add(q)
            found = true
            break
        }
        if (!found) active.removeAt(i)
    }
    return points.filter(keep)
}

/** The y of a gentle wave line at [x]: a sum of sines with random phases from [phases]. */
private fun waveY(x: Float, base: Float, amplitude: Float, length: Float, phases: FloatArray): Float {
    val t = x / length * 2 * PI.toFloat()
    return base + amplitude * (0.62f * sin(t + phases[0]) + 0.26f * sin(2.3f * t + phases[1]) + 0.12f * sin(4.1f * t + phases[2]))
}

/** A wavy line across the area at [base] (a fraction of the height): its y at any x. */
internal fun Scene.waveLine(base: Float, amplitude: Float, length: Float): (Float) -> Float {
    val phases = FloatArray(3) { rnd(0f, 6.28f) }
    val y0 = height * base
    val a = dp(amplitude)
    val l = dp(length)
    return { x -> waveY(x, y0, a, l, phases) }
}

/** Everything below [line] in [color]. */
internal fun DrawScope.fillBelow(s: Scene, line: (Float) -> Float, color: Tone) = with(s) {
    val step = dp(6f)
    val path = Path()
    path.moveTo(-step, size.height)
    var x = -step
    while (x <= size.width + step) {
        path.lineTo(x, line(x))
        x += step
    }
    path.lineTo(x, size.height)
    path.close()
    drawPath(path, color.c)
}

/** [line] drawn as a stroke (the crest of a wave). */
internal fun DrawScope.strokeLine(s: Scene, line: (Float) -> Float, color: Tone, width: Float) = with(s) {
    val step = dp(6f)
    val path = Path()
    var x = -step
    path.moveTo(x, line(x))
    while (x <= size.width + step) {
        x += step
        path.lineTo(x, line(x))
    }
    drawPath(path, color.c, style = Stroke(dp(width), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** A band from a wavy line at [base] down to the bottom (a hill, the sea); returns the line, to put things on. */
internal fun DrawScope.hill(s: Scene, color: Tone, base: Float, amplitude: Float, length: Float): (Float) -> Float =
    s.waveLine(base, amplitude, length).also { fillBelow(s, it, color) }

/**
 * Bands from wavy lines down to the bottom, one per colour in [colors], the first highest: hills, the sea,
 * snowdrifts. [from] and [to] are the first and last band's line as fractions of the height.
 */
internal fun DrawScope.bands(
    s: Scene,
    colors: List<Tone>,
    from: Float,
    to: Float,
    amplitude: Float,
    length: Float,
    crest: Tone? = null,
) {
    colors.forEachIndexed { i, tone ->
        val line = hill(s, tone, from + (to - from) * i / (colors.size - 1).coerceAtLeast(1), amplitude, length)
        if (crest != null) strokeLine(s, line, crest, 2.5f)
    }
}

/** Real sea waves: rows of rounded crests with a curl of foam, from [from] to [to] of the height. */
internal fun DrawScope.seaWaves(s: Scene, colors: List<Tone>, foam: Tone, from: Float, to: Float, length: Float) = with(s) {
    colors.forEachIndexed { i, tone ->
        val base = size.height * (from + (to - from) * i / (colors.size - 1).coerceAtLeast(1))
        val wave = dp(length * (0.8f + 0.25f * i))
        val rise = wave * 0.22f
        val shift = rnd(0f, wave)
        val path = Path()
        path.moveTo(-wave, size.height)
        var x = -wave + shift
        path.lineTo(x, base)
        val crests = mutableListOf<Float>()
        while (x < size.width + wave) {
            // A crest: up steeply, a round top, and down gently to the next one.
            path.cubicTo(x + wave * 0.25f, base, x + wave * 0.35f, base - rise, x + wave * 0.55f, base - rise)
            path.cubicTo(x + wave * 0.78f, base - rise, x + wave * 0.8f, base - rise * 0.35f, x + wave * 0.68f, base - rise * 0.2f)
            path.cubicTo(x + wave * 0.78f, base + rise * 0.05f, x + wave * 0.9f, base, x + wave, base)
            crests += x
            x += wave
        }
        path.lineTo(size.width + wave * 2, size.height)
        path.close()
        drawPath(path, tone.c)
        // Foam on each crest.
        for (cx in crests) {
            val foamPath = Path().apply {
                moveTo(cx + wave * 0.36f, base - rise * 0.78f)
                cubicTo(cx + wave * 0.42f, base - rise * 1.02f, cx + wave * 0.7f, base - rise * 1.05f, cx + wave * 0.76f, base - rise * 0.62f)
            }
            drawPath(foamPath, foam.c, style = Stroke(dp(3f), cap = StrokeCap.Round))
        }
    }
}

/** Blades of grass along the bottom edge, [high] dp tall, in [colors]. */
internal fun DrawScope.grass(s: Scene, colors: List<Tone>, high: Float, baseline: Float = size.height) = with(s) {
    var x = -dp(4f)
    while (x < size.width + dp(4f)) {
        val h = dp(high) * rnd(0.55f, 1.1f)
        val w = dp(rnd(3f, 5.5f))
        val lean = dp(rnd(-7f, 7f))
        val blade = Path().apply {
            moveTo(x - w, baseline + dp(2f))
            quadraticTo(x - w * 0.2f + lean * 0.3f, baseline - h * 0.5f, x + lean, baseline - h)
            quadraticTo(x + w * 0.4f + lean * 0.3f, baseline - h * 0.5f, x + w, baseline + dp(2f))
            close()
        }
        drawPath(blade, pick(colors).c)
        x += dp(rnd(3f, 7f))
    }
}

/** A curved line through the area from one side to the other, for trails of steps and flight paths. */
internal class Trail(val points: List<Offset>) {
    /** Points [step] apart along the trail with the direction there, in degrees. */
    fun steps(step: Float): List<Pair<Offset, Float>> {
        val result = mutableListOf<Pair<Offset, Float>>()
        var carry = 0f
        for (i in 1 until points.size) {
            val a = points[i - 1]
            val b = points[i]
            val length = hypot(b.x - a.x, b.y - a.y)
            val angle = Math.toDegrees(kotlin.math.atan2((b.y - a.y).toDouble(), (b.x - a.x).toDouble())).toFloat()
            var t = carry
            while (t < length) {
                result += Offset(a.x + (b.x - a.x) * t / length, a.y + (b.y - a.y) * t / length) to angle
                t += step
            }
            carry = t - length
        }
        return result
    }
}

/** A smooth trail through [through] (fractions of the area), sampled finely. */
internal fun DrawScope.trail(through: List<Offset>): Trail {
    val p = through.map { Offset(it.x * size.width, it.y * size.height) }
    val points = mutableListOf<Offset>()
    for (i in 0 until p.size - 1) {
        val p0 = p[maxOf(i - 1, 0)]
        val p1 = p[i]
        val p2 = p[i + 1]
        val p3 = p[minOf(i + 2, p.size - 1)]
        for (k in 0 until 24) {
            val t = k / 24f
            val t2 = t * t
            val t3 = t2 * t
            fun cr(a: Float, b: Float, c: Float, d: Float) =
                0.5f * (2 * b + (-a + c) * t + (2 * a - 5 * b + 4 * c - d) * t2 + (-a + 3 * b - 3 * c + d) * t3)
            points += Offset(cr(p0.x, p1.x, p2.x, p3.x), cr(p0.y, p1.y, p2.y, p3.y))
        }
    }
    points += p.last()
    return Trail(points)
}

/** A dashed line along [trail] (a bee's or a butterfly's flight). */
internal fun DrawScope.dashes(s: Scene, trail: Trail, color: Tone, dash: Float = 7f, gap: Float = 7f) = with(s) {
    val path = Path()
    trail.points.forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
    drawPath(
        path,
        color.c,
        style = Stroke(
            dp(2f),
            cap = StrokeCap.Round,
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(dp(dash), dp(gap))),
        ),
    )
}

/** Where on the area a thing of [radius] would stick out of it entirely. */
internal fun DrawScope.outside(p: Offset, radius: Float) =
    p.x < -radius || p.y < -radius || p.x > size.width + radius || p.y > size.height + radius

internal fun Rect.contains(p: Offset, margin: Float) =
    p.x > left - margin && p.x < right + margin && p.y > top - margin && p.y < bottom + margin

/** A branch along [trail], [width] dp thick at its start and thinner towards its end. */
internal fun DrawScope.branch(s: Scene, trail: Trail, color: Tone, width: Float) = with(s) {
    val points = trail.points
    for (i in 1 until points.size) {
        val t = i.toFloat() / points.size
        drawLine(color.c, points[i - 1], points[i], dp(width) * (1f - 0.6f * t), StrokeCap.Round)
    }
}

/** A curly ribbon along [trail]: a party streamer. */
internal fun DrawScope.ribbon(s: Scene, trail: Trail, color: Tone, width: Float, wiggle: Float, wave: Float) = with(s) {
    val path = Path()
    val step = dp(2f)
    trail.steps(step).forEachIndexed { i, (p, angle) ->
        val a = Math.toRadians(angle.toDouble())
        val off = sin(i * step / dp(wave) * 2 * PI).toFloat() * dp(wiggle)
        val x = p.x - (sin(a) * off).toFloat()
        val y = p.y + (cos(a) * off).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, color.c, style = Stroke(dp(width), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * Prints along [trail], [stride] dp apart and [apart] dp to the left and right of it by turns, each [size]
 * dp and drawn by [print], its toes up; it is flipped for the left foot.
 */
internal fun DrawScope.footsteps(
    s: Scene,
    trail: Trail,
    stride: Float,
    apart: Float,
    size: Float,
    print: DrawScope.() -> Unit,
) = with(s) {
    var left = random.nextBoolean()
    for ((p, angle) in trail.steps(dp(stride))) {
        val side = if (left) -1f else 1f
        val a = Math.toRadians(angle + 90.0)
        val x = p.x + (dp(apart) * side * cos(a)).toFloat()
        val y = p.y + (dp(apart) * side * sin(a)).toFloat()
        at(x, y, dp(size), angle + 90f, left) { print() }
        left = !left
    }
}

/** A path for a trail from one edge of the area to another, wandering through the middle. */
internal fun Scene.wander(points: Int = 4): List<Offset> {
    val fromLeft = random.nextBoolean()
    val start = Offset(if (fromLeft) -0.08f else 1.08f, rnd(0.05f, 0.95f))
    val end = Offset(if (fromLeft) 1.08f else -0.08f, rnd(0.05f, 0.95f))
    val middle = (1 until points - 1).map { k ->
        val t = k / (points - 1f)
        Offset(start.x + (end.x - start.x) * t + rnd(-0.12f, 0.12f), rnd(0.05f, 0.95f))
    }
    return listOf(start) + middle + end
}
