package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// The wallpapers of the gallery's "Holidays and seasons" and "Simple" groups: fewer things and more room
// than the others, in quieter colours.

internal fun DrawScope.christmasScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 85.0), ground(0.94, 0.03, 70.0))
    for (p in spread(dp(30f))) if (chance(0.35f)) drawCircle(ink(0.86, 0.02, 240.0, 0.8f).c, dp(rnd(1.2f, 2.4f)), p)
    // Baubles hanging from the top on strings of different lengths.
    val baubles = listOf(ink(0.58, 0.16, 25.0), ink(0.78, 0.12, 88.0), ink(0.55, 0.1, 158.0), ink(0.62, 0.08, 250.0))
    val cap = ink(0.76, 0.1, 85.0)
    val string = ink(0.62, 0.04, 60.0)
    val dots = glow(0.96, 0.03, 90.0)
    var x = dp(rnd(16f, 40f))
    while (x < size.width) {
        val sz = dp(rnd(24f, 38f))
        val y = size.height * rnd(0.04f, 0.2f) + sz
        drawLine(string.c, Offset(x, 0f), Offset(x, y - sz * 0.45f), dp(1.2f))
        val band = if (chance(0.5f)) dots.c else null
        at(x, y, sz, rnd(-6f, 6f)) { bauble(pick(baubles).c, cap.c, Shine.c, band) }
        x += dp(rnd(56f, 90f))
    }
    // Little fir trees on the snow.
    val firs = listOf(tone(0.55, 0.24, 0.08, 158.0), tone(0.62, 0.27, 0.07, 150.0), tone(0.48, 0.21, 0.07, 165.0))
    val trunk = tone(0.45, 0.2, 0.05, 50.0)
    val back = hill(s, glow(0.95, 0.015, 240.0, night = 0.32), 0.84f, 8f, 280f)
    var tx = dp(rnd(-10f, 20f))
    while (tx < size.width + dp(20f)) {
        val h = dp(rnd(36f, 70f))
        at(tx, back(tx) - h * 0.44f, h) { pine(pick(firs).c, trunk.c) }
        tx += h * rnd(0.7f, 1.6f)
    }
    hill(s, glow(0.995, 0.005, 240.0, night = 0.37), 0.9f, 6f, 240f)
}

internal fun DrawScope.gingerbreadScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.03, 70.0), ground(0.92, 0.04, 60.0))
    val doughs = listOf(ink(0.6, 0.1, 55.0), ink(0.55, 0.09, 50.0), ink(0.65, 0.1, 62.0))
    val icing = glow(0.98, 0.01, 85.0, night = 0.85)
    for (p in spread(dp(28f))) if (chance(0.25f)) drawCircle(ink(0.86, 0.04, 70.0).c, dp(rnd(1.5f, 3f)), p)
    for (p in spread(dp(80f))) {
        if (!chance(0.55f)) continue
        val dough = pick(doughs).c
        val turn = rnd(-25f, 25f)
        if (chance(0.5f)) {
            at(p.x, p.y, dp(rnd(36f, 52f)), turn) { gingerbreadMan(dough, icing.c) }
        } else {
            val kind = random.nextInt(2)
            at(p.x, p.y, dp(rnd(26f, 38f)), turn) { gingerbreadCookie(dough, icing.c, kind) }
        }
    }
}

internal fun DrawScope.snowmenScene(s: Scene) = with(s) {
    sky(s, ground(0.92, 0.035, 240.0), ground(0.97, 0.015, 230.0))
    val flakes = glow(0.995, 0.005, 240.0, 0.9f, night = 0.7)
    for (p in spread(dp(24f))) if (chance(0.5f)) drawCircle(flakes.c, dp(rnd(1.5f, 3.2f)), p)
    val far = hill(s, glow(0.96, 0.015, 235.0, night = 0.3), 0.72f, 16f, 320f)
    val firs = tone(0.62, 0.26, 0.05, 200.0)
    val trunk = tone(0.5, 0.22, 0.04, 50.0)
    repeat(4) {
        val x = size.width * rnd(0f, 1f)
        val h = dp(rnd(26f, 40f))
        at(x, far(x) - h * 0.44f, h) { pine(firs.c, trunk.c) }
    }
    val snow = glow(0.995, 0.005, 240.0, night = 0.78)
    val shade = ink(0.84, 0.03, 240.0)
    val carrot = glow(0.7, 0.15, 50.0)
    val wools = listOf(glow(0.6, 0.16, 20.0), glow(0.55, 0.1, 250.0), glow(0.62, 0.1, 160.0))
    val twig = ink(0.45, 0.05, 50.0)
    val x1 = size.width * rnd(0.1f, 0.3f)
    val h1 = dp(56f)
    val wool1 = pick(wools).c
    at(x1, far(x1) - h1 * 0.44f, h1) { snowman(snow.c, shade.c, Eye.c, carrot.c, wool1, twig.c) }
    val near = hill(s, glow(0.99, 0.008, 235.0, night = 0.36), 0.84f, 10f, 260f)
    val x2 = size.width * rnd(0.6f, 0.85f)
    val h2 = dp(84f)
    val wool2 = pick(wools).c
    at(x2, near(x2) - h2 * 0.44f, h2) { snowman(snow.c, shade.c, Eye.c, carrot.c, wool2, twig.c) }
}

internal fun DrawScope.easterScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.03, 100.0), ground(0.95, 0.035, 130.0))
    val hues = listOf(350.0, 240.0, 95.0, 150.0, 300.0)
    fun placeEgg(x: Float, y: Float, sz: Float, turn: Float) {
        val hue = pick(hues)
        val kind = random.nextInt(4)
        at(x, y, sz, turn) { egg(ink(0.84, 0.08, hue).c, ink(0.62, 0.12, hue).c, kind, Shine.c) }
    }
    for (p in spread(dp(96f), bottom = size.height * 0.72f)) if (chance(0.5f)) placeEgg(p.x, p.y, dp(rnd(26f, 38f)), rnd(-20f, 20f))
    val meadow = hill(s, tone(0.88, 0.3, 0.07, 135.0), 0.86f, 8f, 260f)
    var x = dp(rnd(10f, 30f))
    while (x < size.width) {
        val sz = dp(rnd(30f, 42f))
        placeEgg(x, meadow(x), sz, rnd(-12f, 12f))
        x += dp(rnd(64f, 110f))
    }
    grass(s, listOf(tone(0.7, 0.32, 0.1, 140.0), tone(0.76, 0.36, 0.09, 130.0)), 26f, size.height * 0.86f + dp(14f))
    for (p in spread(dp(40f), top = size.height * 0.88f)) {
        if (chance(0.25f)) at(p.x, p.y, dp(rnd(8f, 12f))) { daisy(glow(0.99, 0.005, 100.0, night = 0.8).c, glow(0.85, 0.14, 90.0).c) }
    }
}

internal fun DrawScope.pussyWillowScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.012, 80.0), ground(0.95, 0.02, 70.0))
    val wood = ink(0.46, 0.06, 35.0)
    val fur = glow(0.84, 0.012, 280.0, night = 0.72)
    val light = glow(0.96, 0.006, 280.0, night = 0.78)
    val scale = ink(0.5, 0.07, 40.0)
    val twigs = listOf(
        listOf(Offset(-0.06f, 0.96f), Offset(0.2f, 0.72f), Offset(0.38f, 0.5f), Offset(0.5f, 0.3f)),
        listOf(Offset(1.06f, 0.8f), Offset(0.86f, 0.62f), Offset(0.74f, 0.44f), Offset(0.7f, 0.24f)),
        listOf(Offset(1.06f, 0.08f), Offset(0.85f, 0.13f), Offset(0.64f, 0.11f)),
    )
    for (points in twigs) {
        val t = trail(points.map { Offset(it.x + rnd(-0.03f, 0.03f), it.y + rnd(-0.03f, 0.03f)) })
        branch(s, t, wood, 3.5f)
        var side = if (chance(0.5f)) 1f else -1f
        for ((i, step) in t.steps(dp(24f)).withIndex()) {
            if (i == 0) continue
            val (p, angle) = step
            val turn = angle + 90f + side * 38f
            val a = Math.toRadians(turn.toDouble())
            val sz = dp(rnd(14f, 20f))
            at(p.x + (sin(a) * sz * 0.38).toFloat(), p.y - (cos(a) * sz * 0.38).toFloat(), sz, turn) { catkin(fur.c, light.c, scale.c) }
            side = -side
        }
    }
}

internal fun DrawScope.tulipsScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 110.0), ground(0.95, 0.03, 125.0))
    val hues = listOf(350.0, 25.0, 95.0, 320.0)
    // A row of paler tulips behind, a row of brighter ones in front.
    for ((row, back) in listOf(0.9f to true, 1.03f to false)) {
        val high = if (back) 70f else 104f
        val stem = if (back) ink(0.76, 0.07, 145.0) else ink(0.6, 0.1, 145.0)
        var x = dp(rnd(-10f, 10f))
        while (x < size.width + dp(20f)) {
            val h = dp(high * rnd(0.75f, 1.15f))
            val hue = pick(hues)
            val petal = if (back) ink(0.82, 0.08, hue) else ink(0.68, 0.15, hue)
            val inner = if (back) ink(0.88, 0.06, hue) else ink(0.78, 0.12, hue)
            at(x, size.height * row - h * 0.5f, h, rnd(-6f, 6f)) { tulipOnStem(petal.c, inner.c, stem.c) }
            x += h * rnd(0.32f, 0.5f)
        }
    }
}

internal fun DrawScope.pumpkinsScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 75.0), ground(0.93, 0.04, 60.0))
    val hues = listOf(48.0, 30.0, 75.0, 60.0)
    for (p in spread(dp(96f), bottom = size.height * 0.7f)) {
        if (!chance(0.45f)) continue
        val hue = pick(hues)
        at(p.x, p.y, dp(rnd(16f, 26f)), rnd(0f, 360f)) { mapleLeaf(ink(0.7, 0.13, hue).c, ink(0.56, 0.11, hue).c) }
    }
    val field = hill(s, tone(0.86, 0.3, 0.05, 80.0), 0.82f, 10f, 300f)
    val bodies = listOf(Triple(0.72, 0.15, 55.0), Triple(0.88, 0.06, 85.0), Triple(0.7, 0.05, 140.0))
    val stalk = ink(0.5, 0.08, 120.0)
    var x = dp(rnd(10f, 40f))
    while (x < size.width + dp(20f)) {
        val sz = dp(rnd(44f, 80f))
        val (l, c, h) = pick(bodies)
        at(x, field(x) - sz * 0.38f, sz) { pumpkin(ink(l, c, h).c, ink(l - 0.12, c, h).c, stalk.c) }
        x += sz * rnd(0.9f, 1.8f)
    }
}

internal fun DrawScope.bohoScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.025, 70.0), ground(0.94, 0.03, 60.0))
    val colors = listOf(ink(0.64, 0.09, 40.0), ink(0.8, 0.07, 75.0), ink(0.72, 0.05, 140.0), ink(0.76, 0.06, 15.0), ink(0.7, 0.06, 55.0))
    for (p in spread(dp(36f))) if (chance(0.2f)) drawCircle(pick(colors).c, dp(rnd(1.5f, 2.5f)), p)
    for (p in spread(dp(120f))) {
        if (!chance(0.6f)) continue
        val arches = colors.shuffled(random).take(3 + random.nextInt(2)).map { it.c }
        at(p.x, p.y, dp(rnd(54f, 92f))) { bohoRainbow(arches) }
    }
}

internal fun DrawScope.mountainsScene(s: Scene) = with(s) {
    sky(s, ground(0.94, 0.03, 230.0), ground(0.97, 0.02, 200.0))
    val sunX = size.width * 0.74f
    val sunY = size.height * 0.16f
    halo(sunX, sunY, dp(110f), glow(0.97, 0.06, 90.0, 0.7f).c)
    drawCircle(glow(0.95, 0.08, 90.0).c, dp(24f), Offset(sunX, sunY))
    repeat(3) { at(size.width * rnd(0.1f, 0.6f), size.height * rnd(0.1f, 0.3f), dp(rnd(12f, 18f))) { seagull(ink(0.5, 0.03, 230.0).c) } }
    val snow = glow(0.98, 0.01, 230.0, night = 0.7)
    // Three ranges, the far one with snow on its peaks.
    val ranges = listOf(
        Triple(0.62f, tone(0.82, 0.32, 0.03, 235.0) to tone(0.76, 0.29, 0.03, 235.0), 1.4f),
        Triple(0.75f, tone(0.72, 0.27, 0.04, 220.0) to tone(0.66, 0.24, 0.04, 220.0), 1.0f),
        Triple(0.88f, tone(0.6, 0.22, 0.05, 190.0) to tone(0.55, 0.2, 0.05, 190.0), 0.6f),
    )
    for ((i, range) in ranges.withIndex()) {
        val (base, tones, high) = range
        val (rock, shade) = tones
        val y0 = size.height * base
        val outline = Path().apply {
            moveTo(-dp(20f), size.height)
            lineTo(-dp(20f), y0)
        }
        val peaks = mutableListOf<Triple<Float, Float, Float>>()
        var x = -dp(rnd(20f, 70f))
        while (x < size.width + dp(20f)) {
            val half = dp(rnd(50f, 90f))
            val top = y0 - dp(rnd(45f, 85f)) * high
            outline.lineTo(x + half, top)
            outline.lineTo(x + half * 2, y0 + dp(rnd(-4f, 4f)))
            peaks += Triple(x + half, top, half)
            x += half * 2
        }
        outline.lineTo(x, size.height)
        outline.close()
        drawPath(outline, rock.c)
        for ((px, py, half) in peaks) {
            drawPath(polygon(px, py, px + half, y0, px + half * 0.25f, y0), shade.c)
            if (i == 0) {
                val d = y0 - py
                drawPath(
                    polygon(
                        px, py, px + half * 0.28f, py + d * 0.28f, px + half * 0.12f, py + d * 0.21f, px, py + d * 0.27f,
                        px - half * 0.12f, py + d * 0.19f, px - half * 0.28f, py + d * 0.28f,
                    ),
                    snow.c,
                )
            }
        }
    }
}

internal fun DrawScope.spaceScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.03, 280.0), ground(0.91, 0.045, 265.0))
    val stars = glow(0.85, 0.09, 95.0)
    for (p in spread(dp(26f))) if (chance(0.45f)) drawCircle(ink(0.78, 0.05, 270.0).c, dp(rnd(1f, 2f)), p)
    for (p in spread(dp(70f))) if (chance(0.35f)) at(p.x, p.y, dp(rnd(8f, 14f))) { sparkle(stars.c) }
    // A big planet at the top corner, smaller ones well away from it, and a rocket.
    val big = Offset(size.width * 0.1f, size.height * 0.12f)
    at(big.x, big.y, dp(170f), -6f) { planet(ink(0.76, 0.07, 300.0).c, ink(0.84, 0.07, 90.0).c, ink(0.69, 0.08, 300.0).c) }
    val colors = listOf(ink(0.78, 0.09, 60.0), ink(0.74, 0.08, 195.0), ink(0.72, 0.1, 20.0), ink(0.76, 0.06, 140.0))
    for (p in spread(dp(150f), keep = { hypot(it.x - big.x, it.y - big.y) > dp(150f) })) {
        if (!chance(0.45f)) continue
        val body = pick(colors).c
        val ring = if (chance(0.5f)) ink(0.86, 0.05, 90.0).c else null
        at(p.x, p.y, dp(rnd(30f, 54f)), rnd(-20f, 20f)) { planet(body, ring) }
    }
    at(size.width * 0.72f, size.height * 0.64f, dp(58f), -40f) {
        rocket(glow(0.97, 0.01, 260.0, night = 0.8).c, ink(0.7, 0.08, 220.0).c, ink(0.62, 0.15, 25.0).c, glow(0.85, 0.14, 80.0).c)
    }
}

internal fun DrawScope.whalesScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.025, 210.0), ground(0.9, 0.045, 222.0))
    val line = ink(0.86, 0.035, 215.0)
    for (p in spread(dp(70f))) {
        if (!chance(0.45f)) continue
        val w = dp(rnd(18f, 34f))
        val wave = path {
            moveTo(p.x - w, p.y)
            quadraticTo(p.x - w / 2, p.y - dp(5f), p.x, p.y)
            quadraticTo(p.x + w / 2, p.y + dp(5f), p.x + w, p.y)
        }
        drawPath(wave, line.c, style = Stroke(dp(2f), cap = StrokeCap.Round))
    }
    for (p in spread(dp(44f))) if (chance(0.15f)) drawCircle(line.c, dp(rnd(2f, 4f)), p, style = Stroke(dp(1.2f)))
    val bodies = listOf(ink(0.6, 0.09, 240.0), ink(0.66, 0.08, 225.0), ink(0.56, 0.08, 255.0))
    val belly = glow(0.9, 0.03, 220.0, night = 0.55)
    val spout = glow(0.88, 0.05, 210.0)
    for (p in spread(dp(150f))) {
        if (!chance(0.5f)) continue
        val body = pick(bodies).c
        at(p.x, p.y, dp(rnd(44f, 76f)), rnd(-8f, 8f), chance(0.5f)) { whale(body, belly.c, Eye.c, spout.c) }
    }
}

internal fun DrawScope.dandelionsScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 200.0), ground(0.95, 0.03, 120.0))
    val seed = Tone(oklch(0.7, 0.012, 100.0), oklch(0.56, 0.01, 100.0))
    for (p in spread(dp(64f), bottom = size.height * 0.75f)) {
        if (chance(0.4f)) at(p.x, p.y, dp(rnd(10f, 16f)), rnd(-40f, 40f)) { dandelionSeed(seed.c) }
    }
    val stem = ink(0.62, 0.08, 140.0)
    val puff = Tone(oklch(0.8, 0.012, 100.0), oklch(0.5, 0.01, 100.0))
    val heart = ink(0.62, 0.08, 90.0)
    var x = dp(rnd(10f, 40f))
    while (x < size.width) {
        val h = dp(rnd(100f, 170f))
        at(x, size.height - h * 0.5f + dp(12f), h, rnd(-6f, 6f)) { dandelion(stem.c, puff.c, heart.c) }
        x += dp(rnd(64f, 120f))
    }
    grass(s, listOf(tone(0.72, 0.32, 0.09, 140.0), tone(0.78, 0.36, 0.08, 130.0)), 24f)
    val flower = glow(0.86, 0.15, 95.0)
    val middle = glow(0.76, 0.15, 85.0)
    for (p in spread(dp(56f), top = size.height - dp(26f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(12f, 18f))) { daisy(flower.c, middle.c) }
    }
}

internal fun DrawScope.cactiScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 80.0), ground(0.93, 0.04, 60.0))
    drawCircle(glow(0.93, 0.05, 80.0).c, dp(30f), Offset(size.width * 0.8f, size.height * 0.12f))
    val green = ink(0.58, 0.1, 150.0)
    val pale = ink(0.68, 0.08, 150.0)
    val spine = glow(0.92, 0.04, 110.0)
    val flower = ink(0.72, 0.14, 350.0)
    val back = hill(s, tone(0.88, 0.32, 0.05, 70.0), 0.74f, 14f, 340f)
    repeat(3) {
        val x = size.width * rnd(0f, 1f)
        val h = dp(rnd(44f, 64f))
        at(x, back(x) - h * 0.46f, h) { cactus(pale.c, spine.c, null, 0) }
    }
    val front = hill(s, tone(0.82, 0.28, 0.06, 65.0), 0.86f, 10f, 280f)
    var x = dp(rnd(20f, 60f))
    while (x < size.width) {
        val h = dp(rnd(60f, 96f))
        val kind = random.nextInt(3)
        val bloom = if (chance(0.5f)) flower.c else null
        at(x, front(x) - h * 0.46f, h) { cactus(green.c, spine.c, bloom, kind) }
        x += h * rnd(1.1f, 2f)
    }
}

internal fun DrawScope.lemonsScene(s: Scene) = with(s) {
    sky(s, ground(0.98, 0.02, 100.0), ground(0.96, 0.03, 110.0))
    val fruit = glow(0.88, 0.15, 100.0)
    val green = ink(0.6, 0.12, 145.0)
    val vein = glow(0.85, 0.06, 140.0, 0.6f)
    val rind = glow(0.86, 0.15, 98.0)
    val flesh = glow(0.93, 0.11, 102.0)
    val pith = glow(0.98, 0.03, 100.0)
    for (p in spread(dp(72f))) {
        if (!chance(0.6f)) continue
        when {
            chance(0.6f) -> at(p.x, p.y, dp(rnd(40f, 56f)), rnd(-40f, 40f)) { lemon(fruit.c, green.c, Shine.c) }
            chance(0.6f) -> at(p.x, p.y, dp(rnd(30f, 40f))) { lemonSlice(rind.c, flesh.c, pith.c) }
            else -> at(p.x, p.y, dp(rnd(22f, 30f)), rnd(0f, 360f)) { leaf(green.c, vein.c) }
        }
    }
}

internal fun DrawScope.foxesScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 80.0), ground(0.93, 0.035, 120.0))
    val sunX = size.width * 0.8f
    val sunY = size.height * 0.13f
    halo(sunX, sunY, dp(100f), glow(0.97, 0.07, 85.0, 0.7f).c)
    drawCircle(glow(0.95, 0.09, 85.0).c, dp(22f), Offset(sunX, sunY))
    val hues = listOf(48.0, 30.0, 75.0)
    for (p in spread(dp(100f), bottom = size.height * 0.6f)) {
        if (!chance(0.35f)) continue
        val hue = pick(hues)
        at(p.x, p.y, dp(rnd(14f, 22f)), rnd(0f, 360f)) { mapleLeaf(ink(0.72, 0.12, hue).c, ink(0.58, 0.1, hue).c) }
    }
    // Trees on a hill behind, foxes sitting in the meadow in front.
    val hillLine = hill(s, tone(0.84, 0.3, 0.05, 140.0), 0.7f, 18f, 320f)
    val trees = listOf(tone(0.66, 0.26, 0.07, 150.0), tone(0.72, 0.28, 0.06, 140.0))
    val trunk = tone(0.5, 0.22, 0.05, 50.0)
    var tx = dp(rnd(-10f, 30f))
    while (tx < size.width + dp(20f)) {
        val h = dp(rnd(40f, 70f))
        val tree = pick(trees).c
        if (chance(0.5f)) {
            at(tx, hillLine(tx) - h * 0.4f, h * 0.85f) { roundTree(tree, trunk.c) }
        } else {
            at(tx, hillLine(tx) - h * 0.44f, h) { pine(tree, trunk.c) }
        }
        tx += h * rnd(0.8f, 1.7f)
    }
    val meadow = hill(s, tone(0.8, 0.27, 0.06, 130.0), 0.84f, 10f, 280f)
    val fur = ink(0.68, 0.15, 50.0)
    val white = glow(0.97, 0.01, 80.0, night = 0.8)
    val dark = same(0.32, 0.03, 40.0)
    for ((place, flip) in listOf(rnd(0.15f, 0.35f) to false, rnd(0.6f, 0.85f) to true)) {
        val x = size.width * place
        val h = dp(rnd(64f, 84f))
        at(x, meadow(x) - h * 0.44f, h, flip = flip) { sittingFox(fur.c, white.c, dark.c) }
    }
}
