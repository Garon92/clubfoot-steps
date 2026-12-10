package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

// The wallpapers of the gallery's "Sparkle and party" and "Patterns" groups.

internal fun DrawScope.emeraldScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 165.0), ground(0.92, 0.045, 170.0))
    val gems = listOf(
        Triple(glow(0.6, 0.14, 160.0), glow(0.8, 0.12, 160.0), glow(0.45, 0.11, 165.0)),
        Triple(glow(0.66, 0.15, 150.0), glow(0.85, 0.1, 150.0), glow(0.5, 0.12, 155.0)),
        Triple(glow(0.55, 0.12, 170.0), glow(0.76, 0.1, 168.0), glow(0.42, 0.1, 172.0)),
    )
    val glint = ink(0.8, 0.1, 160.0)
    val white = glow(0.995, 0.02, 160.0, night = 0.8)
    for (p in spread(dp(30f))) {
        if (chance(0.45f)) at(p.x, p.y, dp(rnd(6f, 12f)), rnd(0f, 45f)) { sparkle(glint.c) }
    }
    for (p in spread(dp(96f))) {
        val (base, light, deep) = pick(gems)
        at(p.x, p.y, dp(rnd(34f, 64f)), rnd(-40f, 40f)) { gem(base.c, light.c, deep.c) }
        if (chance(0.4f)) at(p.x + dp(rnd(12f, 22f)), p.y - dp(rnd(12f, 22f)), dp(rnd(12f, 18f))) { sparkle(white.c) }
    }
}

internal fun DrawScope.heartsScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.025, 10.0), ground(0.92, 0.045, 355.0))
    val pinks = listOf(ink(0.72, 0.14, 5.0), ink(0.8, 0.1, 355.0), ink(0.66, 0.17, 20.0), ink(0.86, 0.07, 350.0), ink(0.76, 0.12, 330.0))
    for (p in spread(dp(34f))) {
        if (chance(0.55f)) at(p.x, p.y, dp(rnd(8f, 15f)), rnd(-25f, 25f)) { heart(pick(pinks).c) }
    }
    for (p in spread(dp(92f))) {
        at(p.x, p.y, dp(rnd(28f, 84f)), rnd(-22f, 22f)) {
            if (chance(0.2f)) heartOutline(pick(pinks).c, 0.08f) else heart(pick(pinks).c, Shine.c)
        }
    }
}

internal fun DrawScope.sparklesScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.04, 345.0), ground(0.93, 0.05, 300.0))
    val colors = listOf(glow(0.84, 0.14, 88.0), ink(0.74, 0.14, 340.0), ink(0.7, 0.13, 300.0), glow(0.995, 0.01, 330.0, night = 0.8))
    for (p in spread(dp(14f))) if (chance(0.5f)) drawCircle(pick(colors).c, dp(rnd(0.8f, 1.8f)), p)
    for (p in spread(dp(56f))) {
        val c = pick(colors)
        val sz = dp(rnd(12f, 46f))
        if (sz > dp(30f)) halo(p.x, p.y, sz * 0.8f, c.c.copy(alpha = 0.35f))
        at(p.x, p.y, sz, rnd(0f, 45f)) { sparkle(c.c) }
    }
}

internal fun DrawScope.confettiScene(s: Scene) = with(s) {
    sky(s, ground(0.98, 0.015, 300.0), ground(0.96, 0.02, 250.0))
    val colors = listOf(
        ink(0.68, 0.18, 25.0), ink(0.84, 0.16, 90.0), ink(0.66, 0.14, 250.0), ink(0.74, 0.16, 150.0),
        ink(0.7, 0.18, 340.0), ink(0.72, 0.13, 300.0), ink(0.78, 0.12, 200.0),
    )
    repeat(5) { ribbon(s, trail(wander()), pick(colors), 4f, 7f, 34f) }
    for (p in spread(dp(28f))) {
        val kind = random.nextInt(4)
        at(p.x, p.y, dp(rnd(10f, 20f)), rnd(0f, 360f)) { confetti(pick(colors).c, kind) }
    }
}

internal fun DrawScope.crownsScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 330.0), ground(0.95, 0.035, 300.0))
    val gold = glow(0.84, 0.14, 85.0)
    val band = glow(0.74, 0.14, 72.0)
    val gems = listOf(glow(0.58, 0.2, 20.0), glow(0.58, 0.15, 255.0), glow(0.66, 0.15, 150.0), glow(0.62, 0.17, 330.0))
    val glint = glow(0.86, 0.14, 88.0)
    for (p in spread(dp(34f))) {
        if (chance(0.4f)) at(p.x, p.y, dp(rnd(8f, 14f)), rnd(0f, 45f)) { sparkle(glint.c) }
    }
    for (p in spread(dp(100f))) {
        val stones = gems.shuffled(random).map { it.c }
        at(p.x, p.y, dp(rnd(44f, 72f)), rnd(-20f, 20f)) { crown(gold.c, band.c, stones) }
    }
}

// ---- Patterns ----

internal fun DrawScope.graphiteScene(s: Scene) = with(s) {
    drawRect(ground(0.98, 0.005, 250.0).c)
    val rule = ink(0.85, 0.035, 245.0)
    var y = dp(92f)
    while (y < size.height) {
        drawLine(rule.c, Offset(0f, y), Offset(size.width, y), dp(1.2f))
        y += dp(28f)
    }
    drawLine(ink(0.72, 0.1, 20.0, 0.55f).c, Offset(dp(34f), 0f), Offset(dp(34f), size.height), dp(1.5f))
    val pencil = ink(0.48, 0.012, 260.0, 0.8f)
    for (p in spread(dp(100f))) {
        val kind = random.nextInt(9)
        at(p.x, p.y, dp(rnd(34f, 60f)), rnd(-20f, 20f)) { doodle(pencil.c, kind) }
    }
}

internal fun DrawScope.polkaDotsScene(s: Scene) = with(s) {
    drawRect(ground(0.97, 0.025, 95.0).c)
    val dots = listOf(ink(0.78, 0.11, 195.0), ink(0.8, 0.11, 350.0))
    val stepX = dp(46f)
    val stepY = dp(40f)
    var row = 0
    var y = stepY / 2
    while (y < size.height + stepY) {
        var x = if (row % 2 == 0) stepX / 2 else 0f
        while (x < size.width + stepX) {
            drawCircle(dots[row % 2].c, dp(10f), Offset(x, y))
            x += stepX
        }
        y += stepY
        row++
    }
}

internal fun DrawScope.zigzagScene(s: Scene) = with(s) {
    drawRect(ground(0.98, 0.015, 330.0).c)
    val colors = listOf(ink(0.8, 0.1, 330.0), ink(0.84, 0.09, 195.0), ink(0.88, 0.1, 95.0))
    val half = dp(26f)
    val rise = dp(16f)
    var row = 0
    var y = dp(24f)
    while (y < size.height + rise) {
        val path = Path()
        var x = -half
        var up = true
        path.moveTo(x, y)
        while (x < size.width + half) {
            x += half
            path.lineTo(x, if (up) y - rise else y)
            up = !up
        }
        drawPath(path, colors[row % colors.size].c, style = Stroke(dp(12f), miter = 4f, join = StrokeJoin.Miter))
        y += dp(40f)
        row++
    }
}

internal fun DrawScope.stripesScene(s: Scene) = with(s) {
    drawRect(ground(0.98, 0.012, 170.0).c)
    val colors = listOf(ink(0.84, 0.08, 170.0), ink(0.86, 0.08, 340.0), ink(0.9, 0.09, 95.0))
    val diagonal = hypot(size.width, size.height)
    val center = Offset(size.width / 2, size.height / 2)
    rotate(-35f, center) {
        var x = center.x - diagonal / 2
        var i = 0
        while (x < center.x + diagonal / 2) {
            drawRect(colors[i % colors.size].c, Offset(x, center.y - diagonal / 2), Size(dp(22f), diagonal))
            x += dp(38f)
            i++
        }
    }
}

internal fun DrawScope.ginghamScene(s: Scene) = with(s) {
    drawRect(ground(0.98, 0.01, 20.0).c)
    val band = ink(0.66, 0.16, 22.0, 0.36f).c
    val period = dp(36f)
    val width = dp(18f)
    var x = 0f
    while (x < size.width) {
        drawRect(band, Offset(x, 0f), Size(width, size.height))
        x += period
    }
    var y = 0f
    while (y < size.height) {
        drawRect(band, Offset(0f, y), Size(size.width, width))
        y += period
    }
}

internal fun DrawScope.trianglesScene(s: Scene) = with(s) {
    val side = dp(58f)
    val h = side * sqrt(3f) / 2
    var row = 0
    var y = 0f
    while (y < size.height) {
        var col = -1
        while (col * side / 2 < size.width + side) {
            val x = col * side / 2
            val up = (col + row) % 2 == 0
            val path = if (up) polygon(x, y + h, x + side / 2, y, x + side, y + h) else polygon(x, y, x + side, y, x + side / 2, y + h)
            val t = ((x + side / 2) / size.width * 0.45f + y / size.height * 0.55f).coerceIn(0f, 1f)
            val tone = ground(0.89 + rnd(-0.035f, 0.035f), 0.065, 192.0 - 132.0 * t)
            drawPath(path, tone.c)
            drawPath(path, tone.c, style = Stroke(dp(0.8f)))
            col++
        }
        y += h
        row++
    }
}

internal fun DrawScope.diamondsScene(s: Scene) = with(s) {
    drawRect(ground(0.97, 0.02, 300.0).c)
    val w = dp(64f)
    val h = dp(92f)
    val colors = listOf(ink(0.84, 0.065, 300.0), ink(0.88, 0.06, 200.0))
    var row = 0
    var y = 0f
    while (y < size.height + h) {
        var x = if (row % 2 == 0) 0f else w / 2
        while (x < size.width + w) {
            drawPath(polygon(x, y - h / 2, x + w / 2, y, x, y + h / 2, x - w / 2, y), colors[row % 2].c)
            x += w
        }
        y += h / 2
        row++
    }
    // The dashed lines across the diamonds.
    val line = ink(0.7, 0.11, 340.0)
    val dash = PathEffect.dashPathEffect(floatArrayOf(dp(6f), dp(5f)))
    val run = size.height / h * w
    val first = floor(-run / w).toInt() - 1
    val last = ceil((size.width + run) / w).toInt() + 1
    for (i in first..last) {
        val x0 = i * w
        drawLine(line.c, Offset(x0, 0f), Offset(x0 + run, size.height), dp(1.5f), pathEffect = dash)
        drawLine(line.c, Offset(x0, 0f), Offset(x0 - run, size.height), dp(1.5f), pathEffect = dash)
    }
}

internal fun DrawScope.honeycombScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.05, 92.0), ground(0.93, 0.06, 82.0))
    val r = dp(26f)
    val wax = ink(0.8, 0.1, 82.0).c
    val honey = listOf(ink(0.84, 0.14, 82.0), ink(0.78, 0.15, 72.0), ink(0.88, 0.13, 92.0))
    val hexagon = Path().apply {
        for (k in 0 until 6) {
            val a = PI / 3 * k
            val px = (r * 0.94f * cos(a)).toFloat()
            val py = (r * 0.94f * sin(a)).toFloat()
            if (k == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    val stepX = r * 1.5f
    val stepY = r * sqrt(3f)
    var column = 0
    var cx = 0f
    while (cx < size.width + r) {
        var cy = if (column % 2 == 0) 0f else stepY / 2
        while (cy < size.height + r) {
            val edge = minOf(cy, size.height - cy) / size.height
            val filled = chance(0.55f - edge * 1.2f)
            val color = pick(honey)
            translate(cx, cy) {
                if (filled) {
                    drawPath(hexagon, color.c)
                    drawCircle(Shine.c, r * 0.18f, Offset(-r * 0.3f, -r * 0.3f))
                }
                drawPath(hexagon, wax, style = Stroke(dp(3f)))
            }
            cy += stepY
        }
        column++
        cx += stepX
    }
    repeat(4) {
        val t = trail(listOf(Offset(rnd(0f, 1f), rnd(0.1f, 0.9f)), Offset(rnd(0f, 1f), rnd(0.1f, 0.9f)), Offset(rnd(0f, 1f), rnd(0.1f, 0.9f))))
        dashes(s, t, ink(0.55, 0.06, 70.0, 0.6f), 5f, 6f)
        val end = t.points.last()
        at(end.x, end.y, dp(30f), rnd(-15f, 15f), chance(0.5f)) { bee(glow(0.86, 0.15, 92.0).c, Eye.c, glow(1.0, 0.0, 0.0, 0.8f).c) }
    }
}
