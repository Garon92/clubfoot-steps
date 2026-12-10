package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.atan2
import kotlin.math.sin

// The wallpapers of the gallery's "Animals" group.

internal fun DrawScope.littleFeetScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 60.0), ground(0.94, 0.035, 40.0))
    val inks = listOf(ink(0.74, 0.08, 185.0), ink(0.76, 0.1, 30.0), ink(0.8, 0.1, 85.0), ink(0.72, 0.09, 300.0))
    for (p in spread(dp(44f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(8f, 12f)), rnd(-20f, 20f)) { heart(pick(inks).c) }
    }
    repeat(4) {
        val color = inks[it % inks.size]
        footsteps(s, trail(wander()), 34f, 9f, 30f) { foot(color.c) }
    }
}

internal fun DrawScope.butterfliesScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 300.0), ground(0.94, 0.04, 140.0))
    val wings = listOf(glow(0.7, 0.15, 300.0), glow(0.76, 0.14, 350.0), glow(0.84, 0.15, 90.0), glow(0.66, 0.12, 240.0), glow(0.74, 0.15, 50.0))
    val spot = glow(0.97, 0.02, 90.0, 0.9f)
    val body = glow(0.36, 0.03, 300.0)
    val flight = ink(0.62, 0.05, 300.0, 0.5f)
    repeat(4) {
        // A flight from the edge to the butterfly.
        val points = trail(wander(5)).points
        val end = (points.size * rnd(0.45f, 0.75f)).toInt()
        dashes(s, Trail(points.take(end)), flight, 5f, 7f)
        val here = points[end]
        val before = points[end - 4]
        val angle = Math.toDegrees(atan2((here.y - before.y).toDouble(), (here.x - before.x).toDouble())).toFloat()
        at(here.x, here.y, dp(rnd(44f, 58f)), angle + 90f) { butterfly(pick(wings).c, spot.c, body.c) }
    }
    for (p in spread(dp(104f), bottom = size.height * 0.82f)) {
        at(p.x, p.y, dp(rnd(30f, 52f)), rnd(-30f, 30f)) { butterfly(pick(wings).c, spot.c, body.c) }
    }
    hill(s, tone(0.88, 0.24, 0.06, 140.0), 0.9f, 8f, 200f)
    val petals = listOf(ink(0.78, 0.12, 350.0), ink(0.84, 0.13, 95.0), ink(0.72, 0.1, 290.0))
    val centre = ink(0.84, 0.15, 85.0)
    val stem = ink(0.6, 0.1, 145.0)
    var x = dp(6f)
    while (x < size.width) {
        val h = dp(rnd(44f, 80f))
        at(x, size.height - h * 0.5f, h) { flowerOnStem(random.nextInt(3), pick(petals).c, centre.c, stem.c) }
        x += dp(rnd(30f, 50f))
    }
    grass(s, listOf(ink(0.7, 0.11, 140.0), ink(0.64, 0.12, 145.0)), 26f)
}

internal fun DrawScope.teddyBearsScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 80.0), ground(0.93, 0.04, 65.0))
    val small = listOf(ink(0.8, 0.09, 10.0), ink(0.84, 0.1, 85.0), ink(0.78, 0.07, 200.0))
    for (p in spread(dp(42f))) {
        at(p.x, p.y, dp(rnd(9f, 15f)), rnd(-25f, 25f)) { if (chance(0.5f)) heart(pick(small).c) else star(pick(small).c) }
    }
    val furs = listOf(glow(0.62, 0.07, 55.0), glow(0.72, 0.09, 70.0), glow(0.55, 0.05, 45.0))
    val muzzle = glow(0.88, 0.04, 75.0)
    val inner = glow(0.8, 0.07, 40.0)
    val cheek = glow(0.78, 0.1, 15.0, 0.5f)
    for (p in spread(dp(116f))) {
        at(p.x, p.y, dp(rnd(56f, 84f)), rnd(-18f, 18f)) { bear(pick(furs).c, muzzle.c, inner.c, Eye.c, cheek.c) }
    }
}

internal fun DrawScope.bunniesScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.035, 220.0), ground(0.95, 0.04, 130.0))
    val furs = listOf(glow(0.84, 0.035, 75.0), glow(0.74, 0.05, 60.0), glow(0.8, 0.02, 260.0), glow(0.66, 0.06, 55.0))
    val inner = glow(0.84, 0.08, 10.0)
    val orange = glow(0.72, 0.16, 50.0)
    val greens = glow(0.66, 0.13, 140.0)
    val blossom = ink(0.88, 0.06, 350.0)
    val centre = ink(0.86, 0.12, 95.0)
    for (p in spread(dp(40f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(10f, 14f)), rnd(0f, 72f)) { flower(blossom.c, centre.c) }
    }
    for (p in spread(dp(110f), bottom = size.height * 0.8f)) {
        if (chance(0.3f)) {
            at(p.x, p.y, dp(rnd(36f, 50f)), rnd(-40f, 40f)) { carrot(orange.c, greens.c) }
        } else {
            at(p.x, p.y, dp(rnd(56f, 80f)), rnd(-12f, 12f)) { bunny(pick(furs).c, inner.c, Eye.c) }
        }
    }
    bands(s, listOf(tone(0.88, 0.26, 0.07, 135.0), tone(0.82, 0.22, 0.09, 140.0)), 0.84f, 0.9f, 14f, 260f)
    grass(s, listOf(ink(0.7, 0.11, 140.0), ink(0.64, 0.12, 145.0)), 26f)
}

private class Kitty(val fur: Tone, val stripe: Tone?, val eye: Tone, val whisker: Tone)

internal fun DrawScope.kittensScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 50.0), ground(0.94, 0.035, 300.0))
    val kitties = listOf(
        Kitty(glow(0.78, 0.11, 60.0), glow(0.66, 0.12, 55.0), Eye, glow(0.4, 0.02, 60.0)),
        Kitty(glow(0.66, 0.015, 260.0), glow(0.54, 0.015, 260.0), Eye, glow(0.35, 0.01, 260.0)),
        Kitty(glow(0.9, 0.035, 80.0), null, Eye, glow(0.55, 0.02, 60.0)),
        Kitty(glow(0.4, 0.015, 280.0), null, glow(0.85, 0.15, 120.0), glow(0.8, 0.01, 280.0)),
    )
    val inner = glow(0.84, 0.08, 10.0)
    val yarns = listOf(
        glow(0.7, 0.15, 350.0) to glow(0.84, 0.09, 350.0),
        glow(0.66, 0.12, 250.0) to glow(0.82, 0.07, 250.0),
        glow(0.76, 0.13, 150.0) to glow(0.88, 0.08, 150.0),
    )
    val prints = ink(0.84, 0.05, 30.0)
    for (p in spread(dp(40f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(10f, 16f)), rnd(-30f, 30f)) { paw(prints.c) }
    }
    for (p in spread(dp(112f))) {
        if (chance(0.28f)) {
            val (ball, thread) = pick(yarns)
            at(p.x, p.y, dp(rnd(36f, 50f)), rnd(0f, 360f)) { yarn(ball.c, thread.c) }
        } else {
            val k = pick(kitties)
            at(p.x, p.y, dp(rnd(60f, 84f)), rnd(-14f, 14f)) { kitten(k.fur.c, inner.c, k.stripe?.c, k.eye.c, k.whisker.c) }
        }
    }
}

internal fun DrawScope.ducksScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 215.0), ground(0.9, 0.055, 220.0))
    val body = glow(0.9, 0.15, 95.0)
    val beak = glow(0.72, 0.17, 50.0)
    val wing = glow(0.84, 0.16, 85.0)
    val ripple = ink(0.76, 0.07, 220.0)
    val rim = listOf(ink(0.8, 0.08, 200.0), ink(0.84, 0.06, 250.0)).map { it.c }
    val tint = ink(0.82, 0.06, 220.0).c
    for (p in spread(dp(34f))) {
        if (chance(0.4f)) at(p.x, p.y, dp(rnd(6f, 14f))) { bubble(tint, rim, Shine.c) }
    }
    for (p in spread(dp(104f), bottom = size.height * 0.84f)) {
        val sz = dp(rnd(54f, 76f))
        val y = p.y + sz * 0.36f
        for (k in 0..1) {
            val w = sz * (0.62f + 0.2f * k)
            drawArc(
                ripple.c, 20f, 140f, false, Offset(p.x - w / 2, y - w * 0.12f + k * dp(4f)), Size(w, w * 0.24f),
                style = Stroke(dp(1.8f), cap = StrokeCap.Round),
            )
        }
        at(p.x, p.y, sz, rnd(-8f, 8f), chance(0.5f)) { duck(body.c, beak.c, wing.c, Eye.c) }
    }
    seaWaves(s, listOf(tone(0.84, 0.28, 0.06, 215.0), tone(0.78, 0.24, 0.08, 220.0)), glow(0.99, 0.01, 220.0, 0.9f), 0.88f, 0.94f, 110f)
}

internal fun DrawScope.fishScene(s: Scene) = with(s) {
    sky(s, ground(0.9, 0.06, 210.0), ground(0.8, 0.09, 232.0))
    // Light from above.
    for (i in 0 until 4) {
        val x = size.width * (0.1f + 0.25f * i + rnd(-0.05f, 0.05f))
        val beam = Path().apply {
            moveTo(x, 0f)
            lineTo(x + dp(46f), 0f)
            lineTo(x + dp(150f), size.height * 0.7f)
            lineTo(x + dp(70f), size.height * 0.7f)
            close()
        }
        val light = Color.White.copy(alpha = if (dark) 0.06f else 0.22f)
        drawPath(beam, Brush.verticalGradient(listOf(light, light.copy(alpha = 0f)), 0f, size.height * 0.7f))
    }
    val bodies = listOf(
        glow(0.76, 0.15, 60.0), glow(0.86, 0.15, 95.0), glow(0.72, 0.14, 20.0),
        glow(0.66, 0.13, 320.0), glow(0.8, 0.12, 350.0), glow(0.7, 0.1, 160.0),
    )
    for (p in spread(dp(96f), bottom = size.height * 0.8f)) {
        at(p.x, p.y, dp(rnd(34f, 62f)), rnd(-10f, 10f), chance(0.5f)) { fish(pick(bodies).c, pick(bodies).c, Eye.c) }
    }
    // Strings of bubbles.
    val bubbleTone = Color.White.copy(alpha = if (dark) 0.35f else 0.7f)
    repeat(5) {
        val x = size.width * rnd(0f, 1f)
        var y = size.height * rnd(0.5f, 0.95f)
        var r = dp(rnd(3f, 5f))
        repeat(6) {
            drawCircle(bubbleTone, r, Offset(x + dp(rnd(-5f, 5f)), y), style = Stroke(dp(1.5f)))
            y -= r * 3f + dp(rnd(4f, 12f))
            r *= 1.12f
        }
    }
    val sandTop = size.height * 0.93f
    hill(s, ink(0.86, 0.05, 85.0), 0.93f, 6f, 160f)
    val weeds = listOf(ink(0.6, 0.11, 150.0), ink(0.55, 0.1, 165.0), ink(0.66, 0.1, 135.0))
    var x = dp(rnd(0f, 30f))
    while (x < size.width) {
        val h = dp(rnd(70f, 170f))
        repeat(random.nextInt(2, 4)) {
            seaweed(pick(weeds).c, x + dp(rnd(-10f, 10f)), sandTop + dp(6f), h * rnd(0.6f, 1f), dp(rnd(5f, 8f)), rnd(0f, 6f))
        }
        x += dp(rnd(70f, 130f))
    }
    repeat(3) {
        at(size.width * rnd(0.05f, 0.95f), sandTop + dp(rnd(16f, 40f)), dp(rnd(20f, 28f)), rnd(-30f, 30f)) {
            starfish(glow(0.7, 0.14, 40.0).c, glow(0.82, 0.1, 60.0).c)
        }
    }
    repeat(2) {
        at(size.width * rnd(0.05f, 0.95f), sandTop + dp(rnd(20f, 40f)), dp(rnd(18f, 24f)), rnd(-20f, 20f)) {
            shell(glow(0.86, 0.05, 30.0).c, glow(0.74, 0.07, 30.0).c)
        }
    }
}

/** A swaying strand of seaweed from ([x], [bottom]) up, [high] tall. */
private fun DrawScope.seaweed(color: Color, x: Float, bottom: Float, high: Float, width: Float, phase: Float) {
    val left = mutableListOf<Offset>()
    val right = mutableListOf<Offset>()
    val steps = 16
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val y = bottom - high * t
        val cx = x + sin(t * 7f + phase) * width * 1.6f * t
        val half = width * (1f - t * 0.85f)
        left += Offset(cx - half, y)
        right += Offset(cx + half, y)
    }
    val path = Path()
    path.moveTo(left.first().x, left.first().y)
    for (p in left.drop(1)) path.lineTo(p.x, p.y)
    for (p in right.reversed()) path.lineTo(p.x, p.y)
    path.close()
    drawPath(path, color)
}

internal fun DrawScope.birdsScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.035, 205.0), ground(0.96, 0.03, 100.0))
    val birds = listOf(
        glow(0.66, 0.12, 245.0) to glow(0.92, 0.09, 95.0),
        glow(0.62, 0.15, 35.0) to glow(0.84, 0.11, 55.0),
        glow(0.84, 0.15, 95.0) to glow(0.95, 0.05, 95.0),
        glow(0.64, 0.12, 155.0) to glow(0.9, 0.07, 120.0),
    )
    val beak = glow(0.74, 0.15, 65.0)
    val wood = ink(0.5, 0.05, 55.0)
    val leaves = listOf(ink(0.7, 0.12, 140.0), ink(0.64, 0.12, 150.0))
    val vein = glow(0.9, 0.05, 140.0, 0.6f)
    val notes = listOf(ink(0.68, 0.08, 250.0), ink(0.7, 0.1, 340.0))
    val gull = ink(0.6, 0.03, 230.0, 0.7f)
    for (p in spread(dp(64f))) {
        when (random.nextInt(4)) {
            0 -> at(p.x, p.y, dp(rnd(12f, 20f))) { seagull(gull.c) }
            1 -> at(p.x, p.y, dp(rnd(14f, 22f)), rnd(-20f, 20f)) { note(pick(notes).c) }
            else -> {}
        }
    }
    val branches = listOf(
        listOf(Offset(-0.05f, 0.21f), Offset(0.22f, 0.17f), Offset(0.5f, 0.2f)),
        listOf(Offset(1.05f, 0.5f), Offset(0.78f, 0.47f), Offset(0.52f, 0.52f)),
        listOf(Offset(-0.05f, 0.82f), Offset(0.25f, 0.79f), Offset(0.55f, 0.83f)),
    )
    for (way in branches) {
        val t = trail(way)
        branch(s, t, wood, 9f)
        val steps = t.steps(dp(20f))
        steps.forEachIndexed { i, (p, angle) ->
            if (i % 2 == 1) {
                val up = (i / 2) % 2 == 0
                at(p.x, p.y + (if (up) -1 else 1) * dp(11f), dp(26f), angle + (if (up) 0f else 180f) + rnd(-30f, 30f)) {
                    leaf(pick(leaves).c, vein.c)
                }
            }
        }
        for (k in listOf(steps.size / 4, steps.size * 3 / 4)) {
            val p = steps[k].first
            val sz = dp(rnd(48f, 62f))
            val (feathers, belly) = pick(birds)
            at(p.x, p.y - sz * 0.44f, sz, 0f, chance(0.5f)) { bird(feathers.c, belly.c, beak.c, Eye.c) }
        }
    }
}

internal fun DrawScope.pawsScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.03, 75.0), ground(0.94, 0.04, 60.0))
    val inks = listOf(ink(0.7, 0.07, 55.0), ink(0.74, 0.08, 170.0), ink(0.72, 0.09, 30.0))
    val bones = ink(0.84, 0.05, 70.0)
    for (p in spread(dp(44f))) {
        if (chance(0.25f)) at(p.x, p.y, dp(rnd(10f, 14f)), rnd(-30f, 30f)) { heart(pick(inks).c) }
    }
    for (p in spread(dp(96f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(36f, 50f)), rnd(0f, 360f)) { bone(bones.c) }
    }
    repeat(4) {
        val color = inks[it % inks.size]
        footsteps(s, trail(wander()), 30f, 8f, 24f) { paw(color.c) }
    }
}
