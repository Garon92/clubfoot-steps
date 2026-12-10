package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

// The wallpapers of the gallery's "Water and the sea" and "Sky" groups.

internal fun DrawScope.oceanScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.02, 230.0), ground(0.9, 0.045, 225.0))
    halo(size.width * 0.2f, size.height * 0.12f, dp(130f), glow(0.98, 0.08, 95.0, 0.8f).c)
    drawCircle(glow(0.96, 0.1, 92.0).c, dp(28f), Offset(size.width * 0.2f, size.height * 0.12f))
    repeat(5) {
        at(size.width * rnd(0.35f, 0.95f), size.height * rnd(0.06f, 0.3f), dp(rnd(14f, 24f))) { seagull(ink(0.5, 0.03, 240.0).c) }
    }
    hill(s, tone(0.84, 0.3, 0.05, 228.0), 0.5f, 1.5f, 400f)
    at(size.width * 0.72f, size.height * 0.485f, dp(42f)) {
        sailboat(glow(0.6, 0.12, 25.0).c, glow(0.99, 0.0, 0.0).c, glow(0.95, 0.03, 230.0).c, Eye.c, glow(0.65, 0.16, 25.0).c)
    }
    seaWaves(
        s,
        listOf(tone(0.8, 0.28, 0.07, 230.0), tone(0.74, 0.25, 0.09, 235.0), tone(0.68, 0.22, 0.1, 240.0), tone(0.62, 0.19, 0.11, 246.0)),
        glow(0.99, 0.01, 220.0, 0.9f),
        0.58f, 0.9f, 130f,
    )
}

internal fun DrawScope.turquoiseScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 195.0), ground(0.93, 0.04, 200.0))
    val stones = listOf(glow(0.76, 0.11, 192.0), glow(0.7, 0.12, 188.0), glow(0.8, 0.09, 182.0), glow(0.66, 0.11, 200.0))
    val vein = glow(0.42, 0.04, 60.0, 0.5f)
    val glint = ink(0.8, 0.08, 195.0)
    for (p in spread(dp(30f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(6f, 10f)), rnd(0f, 45f)) { sparkle(glint.c) }
    }
    for (p in spread(dp(86f))) {
        val seed = random.nextInt()
        at(p.x, p.y, dp(rnd(38f, 76f)), rnd(0f, 360f)) { pebble(pick(stones).c, vein.c, Shine.c, seed) }
    }
}

internal fun DrawScope.raindropsScene(s: Scene) = with(s) {
    sky(s, ground(0.9, 0.04, 255.0), ground(0.95, 0.03, 235.0))
    val drops = listOf(ink(0.66, 0.11, 245.0), ink(0.72, 0.1, 235.0), ink(0.6, 0.12, 255.0))
    val white = glow(0.99, 0.005, 250.0, night = 0.45)
    val shade = ink(0.82, 0.04, 250.0)
    val umbrellas = listOf(
        glow(0.66, 0.18, 25.0) to glow(0.86, 0.15, 90.0),
        glow(0.6, 0.13, 250.0) to glow(0.8, 0.11, 200.0),
        glow(0.68, 0.16, 340.0) to glow(0.93, 0.04, 340.0),
    )
    val handle = glow(0.4, 0.03, 50.0)
    for (p in spread(dp(40f), top = dp(50f))) at(p.x, p.y, dp(rnd(10f, 22f)), 10f) { drop(pick(drops).c, Shine.c) }
    for (p in spread(dp(170f), top = size.height * 0.22f, bottom = size.height * 0.86f)) {
        if (chance(0.6f)) {
            val (canopy, stripe) = pick(umbrellas)
            at(p.x, p.y, dp(rnd(64f, 90f)), rnd(-15f, 15f)) { umbrella(canopy.c, stripe.c, handle.c) }
        }
    }
    // Puddles with rings.
    repeat(3) {
        val x = size.width * rnd(0.1f, 0.9f)
        val y = size.height * rnd(0.9f, 0.97f)
        val w = dp(rnd(60f, 110f))
        drawOval(ink(0.84, 0.05, 240.0).c, Offset(x - w / 2, y - w * 0.12f), Size(w, w * 0.24f))
        drawOval(ink(0.7, 0.08, 240.0).c, Offset(x - w * 0.3f, y - w * 0.06f), Size(w * 0.6f, w * 0.12f), style = Stroke(dp(1.5f)))
    }
    // Clouds along the top.
    var x = -dp(30f)
    while (x < size.width + dp(30f)) {
        val w = dp(rnd(110f, 170f))
        at(x, dp(rnd(10f, 44f)), w) { cloud(white.c, shade.c) }
        x += w * 0.55f
    }
}

internal fun DrawScope.bubblesScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.03, 225.0), ground(0.93, 0.045, 300.0))
    val rim = listOf(ink(0.76, 0.12, 350.0), ink(0.86, 0.12, 95.0), ink(0.8, 0.1, 190.0), ink(0.72, 0.12, 290.0)).map { it.c }
    val tint = ink(0.8, 0.08, 230.0).c
    val shine = Shine.c.copy(alpha = if (dark) 0.45f else 0.9f)
    for (p in spread(dp(26f))) {
        if (chance(0.5f)) at(p.x, p.y, dp(rnd(6f, 16f))) { bubble(tint, rim, shine) }
    }
    for (p in spread(dp(118f))) {
        at(p.x, p.y, dp(rnd(36f, 150f)), rnd(0f, 360f)) { bubble(tint, rim, shine) }
    }
}

internal fun DrawScope.sailboatScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.025, 225.0), ground(0.93, 0.035, 210.0))
    val sunX = size.width * 0.84f
    val sunY = size.height * 0.1f
    halo(sunX, sunY, dp(120f), glow(0.97, 0.09, 95.0, 0.8f).c)
    drawCircle(glow(0.95, 0.11, 92.0).c, dp(24f), Offset(sunX, sunY))
    val white = glow(0.995, 0.0, 0.0, night = 0.42)
    for (p in spread(dp(150f), bottom = size.height * 0.3f)) {
        if (chance(0.6f)) at(p.x, p.y, dp(rnd(50f, 80f))) { cloud(white.c) }
    }
    repeat(4) {
        at(size.width * rnd(0.05f, 0.7f), size.height * rnd(0.05f, 0.3f), dp(rnd(12f, 20f))) { seagull(ink(0.5, 0.03, 240.0).c) }
    }
    val seas = listOf(
        tone(0.86, 0.3, 0.05, 225.0), tone(0.8, 0.27, 0.07, 228.0), tone(0.74, 0.24, 0.09, 232.0),
        tone(0.68, 0.21, 0.1, 236.0), tone(0.62, 0.18, 0.11, 240.0),
    )
    val hulls = listOf(glow(0.6, 0.15, 25.0), glow(0.5, 0.1, 255.0), glow(0.72, 0.13, 60.0), glow(0.6, 0.12, 160.0), glow(0.98, 0.01, 90.0))
    val sails = listOf(glow(0.99, 0.0, 0.0, night = 0.6), glow(0.9, 0.09, 95.0), glow(0.86, 0.07, 20.0), glow(0.88, 0.05, 230.0))
    val flags = listOf(glow(0.62, 0.19, 25.0), glow(0.84, 0.15, 90.0), glow(0.6, 0.12, 250.0))
    val foam = glow(0.99, 0.01, 220.0, 0.8f)
    seas.forEachIndexed { i, sea ->
        val line = waveLine(0.38f + i * 0.13f, 5f + 2f * i, 150f + 40f * i)
        val boat = dp(34f + 14f * i)
        var x = rnd(-0.1f, 0.4f) * size.width
        while (x < size.width + boat) {
            if (chance(0.7f)) {
                at(x, line(x) - boat * 0.3f, boat, rnd(-6f, 6f), chance(0.5f)) {
                    sailboat(pick(hulls).c, pick(sails).c, pick(sails).c, Eye.c, pick(flags).c)
                }
            }
            x += boat * rnd(2f, 4f)
        }
        fillBelow(s, line, sea)
        strokeLine(s, line, foam, 2f)
    }
}

internal fun DrawScope.sailorScene(s: Scene) = with(s) {
    drawRect(ground(0.985, 0.008, 250.0).c)
    val navy = ink(0.42, 0.1, 262.0)
    var y = dp(10f)
    while (y < size.height) {
        drawRect(navy.c.copy(alpha = 0.13f), Offset(0f, y), Size(size.width, dp(8f)))
        y += dp(28f)
    }
    val red = glow(0.58, 0.19, 25.0)
    val white = glow(0.99, 0.0, 0.0, night = 0.65)
    val gold = glow(0.78, 0.13, 85.0)
    for (p in spread(dp(100f))) {
        val sz = dp(rnd(40f, 64f))
        val turn = rnd(-25f, 25f)
        when (random.nextInt(4)) {
            0 -> at(p.x, p.y, sz, turn) { anchor(navy.c) }
            1 -> at(p.x, p.y, sz, turn) { lifebuoy(white.c, red.c, navy.c.copy(alpha = 0.6f)) }
            2 -> at(p.x, p.y, sz, turn) { shipWheel(gold.c) }
            else -> at(p.x, p.y, sz * 0.55f, turn) { star(red.c) }
        }
    }
}

internal fun DrawScope.wavesScene(s: Scene) = with(s) {
    val paper = ground(0.97, 0.02, 230.0)
    drawRect(paper.c)
    val rings = listOf(ink(0.86, 0.05, 230.0), ink(0.8, 0.07, 236.0), ink(0.74, 0.08, 242.0))
    // Seigaiha: rows of scales of rings, each row half a scale lower and covering the one above.
    val r = dp(32f)
    var row = 0
    var y = -r
    while (y < size.height * 0.84f + r) {
        var x = if (row % 2 == 0) 0f else r
        while (x < size.width + r) {
            drawCircle(paper.c, r, Offset(x, y))
            for (k in 0 until 4) drawCircle(rings[k % rings.size].c, r * (0.9f - k * 0.22f), Offset(x, y), style = Stroke(dp(3.2f)))
            x += 2 * r
        }
        y += r * 0.5f
        row++
    }
    seaWaves(
        s,
        listOf(tone(0.78, 0.28, 0.08, 232.0), tone(0.7, 0.24, 0.1, 238.0), tone(0.62, 0.2, 0.11, 244.0)),
        glow(0.99, 0.01, 220.0, 0.9f),
        0.8f, 0.92f, 150f,
    )
}

// ---- Sky ----

internal fun DrawScope.starsScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.035, 280.0), ground(0.93, 0.04, 250.0))
    val golds = listOf(glow(0.84, 0.16, 88.0), glow(0.8, 0.16, 78.0), glow(0.88, 0.14, 98.0))
    val dots = listOf(ink(0.8, 0.08, 280.0), ink(0.84, 0.07, 250.0), ink(0.82, 0.08, 330.0))
    for (p in spread(dp(26f))) if (chance(0.5f)) drawCircle(pick(dots).c, dp(rnd(1.5f, 3f)), p)
    repeat(2) {
        val x = size.width * rnd(0.3f, 0.9f)
        val y = size.height * rnd(0.15f, 0.8f)
        shootingStar(s, x, y, dp(rnd(90f, 150f)), rnd(20f, 40f), pick(golds))
    }
    for (p in spread(dp(72f))) {
        val gold = pick(golds)
        at(p.x, p.y, dp(rnd(16f, 44f)), rnd(-25f, 25f)) { if (chance(0.75f)) star(gold.c) else sparkle(gold.c) }
    }
}

/** A shooting star coming down to ([x], [y]) at [angle] degrees, with a fading tail [length] long. */
private fun DrawScope.shootingStar(s: Scene, x: Float, y: Float, length: Float, angle: Float, color: Tone) = with(s) {
    val a = Math.toRadians(angle.toDouble())
    val tail = Offset(x - (length * cos(a)).toFloat(), y - (length * sin(a)).toFloat())
    drawLine(Brush.linearGradient(listOf(color.c.copy(alpha = 0f), color.c), tail, Offset(x, y)), tail, Offset(x, y), dp(5f), StrokeCap.Round)
    at(x, y, dp(30f), rnd(-10f, 10f)) { star(color.c) }
}

internal fun DrawScope.nightSkyScene(s: Scene) = with(s) {
    sky(s, Tone(oklch(0.3, 0.08, 275.0), oklch(0.16, 0.05, 275.0)), Tone(oklch(0.44, 0.1, 292.0), oklch(0.23, 0.06, 292.0)))
    val starTone = Tone(oklch(0.94, 0.08, 95.0), oklch(0.86, 0.07, 95.0))
    val faint = Tone(oklch(0.9, 0.03, 260.0, 0.7f), oklch(0.78, 0.03, 260.0, 0.6f))
    for (p in spread(dp(22f))) if (chance(0.6f)) drawCircle(faint.c, dp(rnd(0.8f, 1.8f)), p)
    for (p in spread(dp(64f))) {
        at(p.x, p.y, dp(rnd(8f, 20f)), rnd(-20f, 20f)) { if (chance(0.6f)) star(starTone.c) else sparkle(starTone.c) }
    }
    shootingStar(s, size.width * 0.3f, size.height * 0.22f, dp(110f), 28f, starTone)
    val mx = size.width * 0.78f
    val my = size.height * 0.1f
    halo(mx, my, dp(120f), Tone(oklch(0.9, 0.06, 95.0, 0.5f), oklch(0.8, 0.05, 95.0, 0.3f)).c)
    at(mx, my, dp(76f), -15f) { moon(Tone(oklch(0.95, 0.07, 95.0), oklch(0.88, 0.06, 95.0)).c) }
    bands(s, listOf(Tone(oklch(0.36, 0.07, 285.0), oklch(0.2, 0.05, 285.0)), Tone(oklch(0.28, 0.06, 275.0), oklch(0.15, 0.04, 275.0))), 0.86f, 0.92f, 16f, 260f)
}

internal fun DrawScope.cloudsScene(s: Scene) = with(s) {
    sky(s, ground(0.88, 0.07, 238.0), ground(0.95, 0.03, 220.0))
    val white = glow(0.995, 0.0, 0.0, night = 0.42)
    val far = glow(0.97, 0.01, 230.0, 0.75f, night = 0.36)
    val shade = ink(0.86, 0.04, 235.0)
    for (p in spread(dp(70f))) if (chance(0.5f)) at(p.x, p.y, dp(rnd(30f, 50f))) { cloud(far.c) }
    for (p in spread(dp(150f), bottom = size.height * 0.8f)) at(p.x, p.y, dp(rnd(80f, 140f))) { cloud(white.c, shade.c) }
    repeat(3) {
        at(size.width * rnd(0.1f, 0.9f), size.height * rnd(0.1f, 0.6f), dp(rnd(12f, 18f))) { seagull(ink(0.55, 0.04, 240.0).c) }
    }
    // A bank of clouds along the bottom.
    var x = -dp(30f)
    while (x < size.width + dp(30f)) {
        val w = dp(rnd(120f, 180f))
        at(x, size.height - dp(rnd(10f, 40f)), w) { cloud(white.c, shade.c) }
        x += w * 0.5f
    }
}

internal fun DrawScope.balloonsScene(s: Scene) = with(s) {
    sky(s, ground(0.94, 0.045, 240.0), ground(0.97, 0.03, 90.0))
    val colors = listOf(
        glow(0.66, 0.19, 25.0), glow(0.84, 0.16, 90.0), glow(0.62, 0.15, 250.0),
        glow(0.72, 0.15, 150.0), glow(0.7, 0.17, 340.0), glow(0.72, 0.14, 300.0),
    )
    val string = ink(0.55, 0.02, 250.0, 0.7f)
    val white = glow(0.995, 0.0, 0.0, night = 0.42)
    for (p in spread(dp(130f))) if (chance(0.45f)) at(p.x, p.y, dp(rnd(50f, 80f))) { cloud(white.c) }
    for (p in spread(dp(96f))) {
        at(p.x, p.y, dp(rnd(60f, 100f)), rnd(-12f, 12f)) { balloon(pick(colors).c, Shine.c, string.c) }
    }
}

internal fun DrawScope.rainbowScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.035, 240.0), ground(0.97, 0.03, 300.0))
    val arcs = listOf(ink(0.68, 0.17, 25.0), ink(0.78, 0.15, 60.0), ink(0.88, 0.15, 95.0), ink(0.75, 0.15, 145.0), ink(0.68, 0.12, 240.0), ink(0.6, 0.13, 295.0))
    val colors = arcs.map { it.c }
    val white = glow(0.995, 0.0, 0.0, night = 0.45)
    val shade = ink(0.88, 0.03, 260.0)
    for (p in spread(dp(40f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(8f, 14f)), rnd(0f, 45f)) { sparkle(pick(arcs).c) }
    }
    for (p in spread(dp(170f), top = size.height * 0.05f, bottom = size.height * 0.55f)) {
        at(p.x, p.y, dp(rnd(80f, 120f))) {
            rainbowArc(colors, 0.06f)
            at(-0.38f, 0f, 0.4f) { cloud(white.c, shade.c) }
            at(0.38f, 0f, 0.4f) { cloud(white.c, shade.c) }
        }
    }
    // The big one at the bottom.
    at(size.width * 0.5f, size.height * 0.99f, size.width * 1.3f) { rainbowArc(colors, 0.04f) }
    at(size.width * 0.06f, size.height * 0.96f, dp(150f)) { cloud(white.c, shade.c) }
    at(size.width * 0.94f, size.height * 0.96f, dp(150f)) { cloud(white.c, shade.c) }
}

internal fun DrawScope.sunshineScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.05, 95.0), ground(0.93, 0.04, 220.0))
    val x = size.width * 0.78f
    val y = size.height * 0.11f
    halo(x, y, dp(220f), glow(0.97, 0.12, 95.0, 0.9f).c)
    at(x, y, dp(190f), 8f) { sun(glow(0.88, 0.16, 92.0).c, glow(0.82, 0.15, 75.0).c, Eye.c, glow(0.78, 0.12, 25.0, 0.6f).c) }
    val white = glow(1.0, 0.0, 0.0, 0.95f, night = 0.45)
    val shade = ink(0.9, 0.03, 230.0)
    for (p in spread(dp(150f), top = size.height * 0.2f)) at(p.x, p.y, dp(rnd(60f, 120f))) { cloud(white.c, shade.c) }
    bands(s, listOf(ink(0.86, 0.09, 120.0), ink(0.8, 0.1, 130.0)), 0.86f, 0.92f, 12f, 240f)
}

internal fun DrawScope.snowflakesScene(s: Scene) = with(s) {
    sky(s, ground(0.86, 0.05, 245.0), ground(0.91, 0.035, 230.0))
    val white = glow(0.995, 0.005, 240.0, night = 0.78)
    val ice = glow(0.93, 0.03, 230.0, 0.85f, night = 0.6)
    for (p in spread(dp(18f))) if (chance(0.5f)) drawCircle(ice.c, dp(rnd(1.5f, 3f)), p)
    for (p in spread(dp(62f))) {
        val kind = random.nextInt(3)
        at(p.x, p.y, dp(rnd(18f, 52f)), rnd(0f, 60f)) { snowflake(if (chance(0.7f)) white.c else ice.c, kind) }
    }
    bands(s, listOf(glow(0.97, 0.015, 240.0, night = 0.5), glow(0.995, 0.005, 240.0, night = 0.56)), 0.88f, 0.93f, 12f, 220f)
}
