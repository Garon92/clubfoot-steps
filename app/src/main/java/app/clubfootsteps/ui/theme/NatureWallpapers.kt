package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

// The wallpapers of the gallery's "Nature" and "Fruit" groups.

internal fun DrawScope.forestScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.025, 110.0), ground(0.9, 0.045, 150.0))
    val sunX = size.width * 0.8f
    val sunY = size.height * 0.11f
    halo(sunX, sunY, dp(150f), glow(0.97, 0.09, 95.0, 0.8f).c)
    drawCircle(glow(0.96, 0.1, 95.0).c, dp(30f), Offset(sunX, sunY))
    repeat(4) {
        at(size.width * rnd(0.1f, 0.6f), size.height * rnd(0.08f, 0.2f), dp(rnd(14f, 22f))) { seagull(ink(0.5, 0.03, 160.0).c) }
    }
    hill(s, tone(0.86, 0.26, 0.035, 175.0), 0.6f, 26f, 320f)
    val rows = listOf(
        Triple(0.7f, tone(0.8, 0.23, 0.05, 168.0), 64f),
        Triple(0.8f, tone(0.7, 0.2, 0.07, 160.0), 96f),
        Triple(0.92f, tone(0.58, 0.17, 0.09, 152.0), 140f),
    )
    for ((y, tone, high) in rows) {
        val base = size.height * y
        var x = -dp(rnd(0f, 30f))
        while (x < size.width + dp(30f)) {
            val h = dp(high) * rnd(0.7f, 1.2f)
            val b = base + dp(rnd(-8f, 8f))
            if (chance(0.25f)) {
                at(x, b - h * 0.42f, h * 0.85f) { roundTree(tone.c, tone.c) }
            } else {
                at(x, b - h * 0.5f + h * 0.04f, h) { pine(tone.c, tone.c) }
            }
            x += h * rnd(0.3f, 0.55f)
        }
        drawRect(tone.c, Offset(0f, base), Size(size.width, size.height - base))
    }
}

internal fun DrawScope.mintScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 175.0), ground(0.93, 0.04, 185.0))
    val leaves = listOf(ink(0.72, 0.11, 160.0), ink(0.66, 0.12, 155.0), ink(0.78, 0.1, 170.0))
    val stem = ink(0.6, 0.09, 150.0)
    val vein = glow(0.95, 0.04, 160.0, 0.7f)
    val candy = glow(0.995, 0.005, 180.0, night = 0.7)
    val stripe = ink(0.64, 0.14, 165.0)
    val wrapper = ink(0.86, 0.06, 175.0, 0.9f)
    for (p in spread(dp(34f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(12f, 18f)), rnd(0f, 360f)) { leaf(pick(leaves).c, vein.c) }
    }
    for (p in spread(dp(104f))) {
        if (chance(0.25f)) {
            at(p.x, p.y, dp(rnd(34f, 46f)), rnd(0f, 360f)) { mintCandy(candy.c, stripe.c, Shine.c, wrapper.c) }
        } else {
            at(p.x, p.y, dp(rnd(60f, 100f)), rnd(-40f, 40f)) { sprig(stem.c, pick(leaves).c, vein.c, slender = false) }
        }
    }
}

internal fun DrawScope.lavenderScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.025, 300.0), ground(0.92, 0.045, 290.0))
    val stem = ink(0.66, 0.06, 140.0)
    val buds = listOf(ink(0.62, 0.13, 300.0), ink(0.7, 0.11, 292.0), ink(0.56, 0.14, 305.0))
    // Sprigs drifting over the upper part.
    for (p in spread(dp(120f), bottom = size.height * 0.62f)) {
        at(p.x, p.y, dp(rnd(46f, 70f)), rnd(-50f, 50f)) { lavender(stem.c, pick(buds).c, pick(buds).c) }
    }
    // The field: rows of sprigs, smaller and paler further back.
    for ((y, near) in listOf(0.72f to 0.45f, 0.8f to 0.6f, 0.88f to 0.8f, 0.97f to 1f)) {
        var x = -dp(10f)
        while (x < size.width + dp(10f)) {
            val h = dp(110f) * near * rnd(0.8f, 1.1f)
            at(x, size.height * y - h * 0.42f, h, rnd(-8f, 8f)) {
                lavender(stem.c, pick(buds).c.copy(alpha = 0.55f + 0.45f * near), pick(buds).c)
            }
            x += dp(16f) * near * rnd(0.7f, 1.2f)
        }
    }
    repeat(3) {
        at(size.width * rnd(0.1f, 0.9f), size.height * rnd(0.6f, 0.75f), dp(26f), rnd(-20f, 20f), chance(0.5f)) {
            bee(glow(0.86, 0.15, 92.0).c, Eye.c, glow(1.0, 0.0, 0.0, 0.75f).c)
        }
    }
}

internal fun DrawScope.sageScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 100.0), ground(0.94, 0.03, 120.0))
    val leaves = listOf(ink(0.74, 0.05, 140.0), ink(0.68, 0.055, 135.0), ink(0.8, 0.045, 145.0))
    val stem = ink(0.64, 0.05, 135.0)
    val vein = glow(0.95, 0.02, 130.0, 0.6f)
    val blossoms = listOf(ink(0.74, 0.08, 300.0), ink(0.8, 0.06, 290.0))
    for (p in spread(dp(28f))) if (chance(0.3f)) drawCircle(ink(0.84, 0.04, 120.0).c, dp(rnd(1.5f, 3f)), p)
    for (p in spread(dp(112f))) {
        if (chance(0.2f)) {
            at(p.x, p.y, dp(rnd(60f, 90f)), rnd(-25f, 25f)) { lavender(stem.c, pick(blossoms).c, pick(blossoms).c) }
        } else {
            at(p.x, p.y, dp(rnd(72f, 112f)), rnd(-35f, 35f)) { sprig(stem.c, pick(leaves).c, vein.c, slender = true) }
        }
    }
}

internal fun DrawScope.fuchsiaScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 340.0), ground(0.94, 0.035, 350.0))
    val sepals = listOf(glow(0.62, 0.2, 355.0), glow(0.68, 0.18, 2.0), glow(0.58, 0.2, 348.0))
    val petals = listOf(glow(0.48, 0.17, 312.0), glow(0.55, 0.17, 302.0), glow(0.96, 0.03, 330.0))
    val stamen = glow(0.62, 0.18, 350.0)
    val leaves = listOf(ink(0.64, 0.11, 145.0), ink(0.7, 0.1, 140.0))
    val vein = glow(0.9, 0.05, 140.0, 0.6f)
    for (p in spread(dp(44f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(18f, 26f)), rnd(-30f, 30f)) { fuchsiaFlower(pick(sepals).c, pick(petals).c, stamen.c) }
    }
    for (p in spread(dp(118f), top = size.height * 0.24f)) {
        at(p.x, p.y, dp(rnd(56f, 84f)), rnd(-35f, 35f)) { fuchsiaFlower(pick(sepals).c, pick(petals).c, stamen.c) }
    }
    // A branch along the top with flowers hanging from it.
    val t = trail(listOf(Offset(-0.05f, 0.035f), Offset(0.35f, 0.075f), Offset(0.7f, 0.045f), Offset(1.05f, 0.08f)))
    branch(s, t, ink(0.52, 0.05, 50.0), 7f)
    for ((i, step) in t.steps(dp(30f)).withIndex()) {
        val (p, angle) = step
        if (i % 2 == 0) {
            val up = (i / 2) % 2 == 0
            at(p.x, p.y + (if (up) -1 else 1) * dp(13f), dp(30f), angle + (if (up) 0f else 180f) + rnd(-25f, 25f)) {
                leaf(pick(leaves).c, vein.c)
            }
        } else if (chance(0.75f)) {
            val sz = dp(rnd(60f, 80f))
            at(p.x, p.y + sz * 0.5f, sz, rnd(-8f, 8f)) { fuchsiaFlower(pick(sepals).c, pick(petals).c, stamen.c) }
        }
    }
}

internal fun DrawScope.flowersScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 100.0), ground(0.93, 0.045, 130.0))
    val petals = listOf(
        ink(0.78, 0.12, 350.0), ink(0.68, 0.14, 305.0), ink(0.86, 0.14, 95.0),
        glow(0.99, 0.01, 100.0), ink(0.72, 0.1, 250.0), ink(0.74, 0.14, 30.0),
    )
    val centers = listOf(ink(0.84, 0.15, 85.0), ink(0.72, 0.15, 60.0))
    for (p in spread(dp(64f), bottom = size.height * 0.75f)) {
        at(p.x, p.y, dp(rnd(16f, 34f)), rnd(0f, 72f)) {
            if (chance(0.3f)) daisy(pick(petals).c, pick(centers).c) else flower(pick(petals).c, pick(centers).c)
        }
    }
    bands(s, listOf(ink(0.88, 0.06, 130.0), ink(0.82, 0.08, 138.0)), 0.8f, 0.87f, 10f, 220f)
    val stem = ink(0.6, 0.1, 145.0)
    var x = dp(8f)
    while (x < size.width) {
        val h = dp(rnd(56f, 120f))
        at(x, size.height - h * 0.5f, h) { flowerOnStem(random.nextInt(3), pick(petals).c, pick(centers).c, stem.c) }
        x += dp(rnd(24f, 40f))
    }
    grass(s, listOf(ink(0.7, 0.11, 140.0), ink(0.64, 0.12, 145.0)), 34f)
    repeat(2) {
        at(size.width * rnd(0.15f, 0.85f), size.height * rnd(0.55f, 0.7f), dp(24f), rnd(-15f, 15f), chance(0.5f)) {
            bee(glow(0.86, 0.15, 92.0).c, Eye.c, glow(1.0, 0.0, 0.0, 0.75f).c)
        }
    }
}

internal fun DrawScope.leavesScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.03, 85.0), ground(0.94, 0.04, 65.0))
    val colors = listOf(ink(0.72, 0.15, 55.0), ink(0.66, 0.17, 38.0), ink(0.82, 0.15, 88.0), ink(0.68, 0.12, 130.0), ink(0.6, 0.16, 28.0))
    val vein = glow(0.96, 0.05, 80.0, 0.55f)
    for (p in spread(dp(30f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(10f, 16f)), rnd(0f, 360f)) { leaf(pick(colors).c, vein.c) }
    }
    for (p in spread(dp(74f))) {
        val c = pick(colors)
        val maple = chance(0.45f)
        val width = rnd(0.36f, 0.5f)
        at(p.x, p.y, dp(rnd(30f, 60f)), rnd(0f, 360f)) { if (maple) mapleLeaf(c.c, vein.c) else leaf(c.c, vein.c, width) }
    }
    // A heap at the bottom.
    for (p in spread(dp(15f), top = size.height * 0.94f)) {
        val c = pick(colors)
        val maple = chance(0.45f)
        at(p.x, p.y, dp(rnd(22f, 32f)), rnd(0f, 360f)) { if (maple) mapleLeaf(c.c, vein.c) else leaf(c.c, vein.c) }
    }
}

internal fun DrawScope.treesScene(s: Scene) = with(s) {
    sky(s, ground(0.95, 0.035, 225.0), ground(0.96, 0.03, 120.0))
    val white = glow(0.995, 0.0, 0.0, night = 0.42)
    for (p in spread(dp(160f), bottom = size.height * 0.4f)) at(p.x, p.y, dp(rnd(60f, 100f))) { cloud(white.c) }
    val greens = listOf(glow(0.72, 0.13, 140.0), glow(0.66, 0.14, 148.0), glow(0.78, 0.13, 125.0), glow(0.62, 0.12, 160.0))
    val trunk = glow(0.5, 0.06, 55.0)
    val light = glow(0.92, 0.1, 120.0, 0.45f)
    val hills = listOf(
        Triple(0.58f, tone(0.9, 0.24, 0.06, 135.0), 0.55f),
        Triple(0.7f, tone(0.85, 0.21, 0.08, 140.0), 0.75f),
        Triple(0.84f, tone(0.8, 0.18, 0.1, 145.0), 1f),
    )
    for ((base, color, near) in hills) {
        val line = hill(s, color, base, 26f, 300f)
        var x = dp(rnd(0f, 40f))
        while (x < size.width + dp(20f)) {
            val h = dp(rnd(70f, 110f)) * near
            val y = line(x) + h * 0.08f
            val green = pick(greens)
            if (chance(0.35f)) {
                at(x, y - h * 0.5f, h) { pine(green.c, trunk.c) }
            } else {
                at(x, y - h * 0.5f, h) { roundTree(green.c, trunk.c, light.c) }
            }
            x += dp(rnd(50f, 110f)) * near
        }
    }
}

internal fun DrawScope.mushroomsScene(s: Scene) = with(s) {
    sky(s, ground(0.96, 0.03, 115.0), ground(0.93, 0.04, 95.0))
    val red = glow(0.6, 0.19, 28.0)
    val spots = glow(0.98, 0.01, 90.0, night = 0.7)
    val stem = glow(0.95, 0.025, 90.0, night = 0.6)
    val browns = listOf(glow(0.55, 0.08, 55.0), glow(0.62, 0.09, 65.0), glow(0.5, 0.07, 45.0))
    val leaves = listOf(ink(0.7, 0.12, 60.0), ink(0.75, 0.12, 85.0), ink(0.66, 0.11, 135.0))
    val vein = glow(0.95, 0.04, 80.0, 0.5f)
    for (p in spread(dp(34f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(12f, 18f)), rnd(0f, 360f)) { leaf(pick(leaves).c, vein.c) }
    }
    for (p in spread(dp(104f), bottom = size.height * 0.8f)) {
        val agaric = chance(0.55f)
        val brown = pick(browns)
        at(p.x, p.y, dp(rnd(44f, 70f)), rnd(-15f, 15f)) { if (agaric) flyAgaric(red.c, spots.c, stem.c) else bolete(brown.c, stem.c) }
    }
    // The forest floor.
    val line = hill(s, tone(0.84, 0.22, 0.07, 130.0), 0.88f, 10f, 200f)
    var x = dp(rnd(0f, 30f))
    while (x < size.width) {
        val h = dp(rnd(40f, 64f))
        val agaric = chance(0.5f)
        val brown = pick(browns)
        at(x, line(x) - h * 0.42f, h, rnd(-6f, 6f)) { if (agaric) flyAgaric(red.c, spots.c, stem.c) else bolete(brown.c, stem.c) }
        x += dp(rnd(40f, 80f))
    }
    grass(s, listOf(ink(0.7, 0.11, 135.0), ink(0.64, 0.12, 140.0)), 26f)
}

// ---- Fruit ----

internal fun DrawScope.raspberryScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 10.0), ground(0.93, 0.04, 355.0))
    val fruit = listOf(glow(0.6, 0.18, 10.0), glow(0.55, 0.19, 5.0), glow(0.64, 0.17, 15.0))
    val light = glow(0.85, 0.08, 10.0, 0.8f)
    val sepal = glow(0.6, 0.1, 140.0)
    val leaves = listOf(ink(0.68, 0.11, 140.0), ink(0.62, 0.12, 145.0))
    val vein = glow(0.9, 0.05, 140.0, 0.7f)
    val blossom = ink(0.88, 0.05, 350.0)
    val centre = ink(0.84, 0.12, 95.0)
    for (p in spread(dp(40f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(14f, 20f)), rnd(0f, 72f)) { flower(blossom.c, centre.c) }
    }
    for (p in spread(dp(100f))) {
        if (chance(0.3f)) {
            at(p.x, p.y, dp(rnd(40f, 60f)), rnd(-60f, 60f)) { leaf(pick(leaves).c, vein.c, 0.5f) }
        } else {
            at(p.x, p.y, dp(rnd(44f, 70f)), rnd(-30f, 30f)) { raspberry(pick(fruit).c, light.c, sepal.c) }
        }
    }
}

internal fun DrawScope.blueberryScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 270.0), ground(0.93, 0.04, 275.0))
    val fruit = listOf(glow(0.48, 0.12, 275.0), glow(0.54, 0.12, 268.0), glow(0.44, 0.11, 280.0))
    val bloom = glow(0.85, 0.04, 250.0, 0.55f)
    val crown = glow(0.36, 0.08, 285.0)
    val leaves = listOf(ink(0.7, 0.1, 150.0), ink(0.64, 0.1, 145.0))
    val vein = glow(0.92, 0.04, 140.0, 0.6f)
    for (p in spread(dp(36f))) {
        if (chance(0.25f)) at(p.x, p.y, dp(rnd(10f, 15f))) { blueberry(pick(fruit).c, bloom.c, crown.c) }
    }
    for (p in spread(dp(120f))) {
        // A little bunch: leaves around, berries in the middle.
        val turn = rnd(0f, 360f)
        val bunch = dp(rnd(26f, 40f))
        repeat(3) { k ->
            val a = Math.toRadians((turn + 120f * k + rnd(-20f, 20f)).toDouble())
            val x = p.x + (bunch * 0.75f * cos(a)).toFloat()
            val y = p.y + (bunch * 0.75f * sin(a)).toFloat()
            at(x, y, bunch * 1.4f, Math.toDegrees(a).toFloat() + 90f) { leaf(pick(leaves).c, vein.c) }
        }
        repeat(random.nextInt(2, 5)) {
            val a = rnd(0f, 6.28f)
            val d = bunch * rnd(0f, 0.6f)
            at(p.x + d * cos(a), p.y + d * sin(a), bunch * rnd(0.8f, 1.1f), rnd(0f, 360f)) {
                blueberry(pick(fruit).c, bloom.c, crown.c)
            }
        }
    }
}

internal fun DrawScope.plumScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.02, 320.0), ground(0.93, 0.035, 330.0))
    val fruit = listOf(glow(0.48, 0.13, 320.0), glow(0.54, 0.14, 330.0), glow(0.44, 0.12, 310.0))
    val bloom = glow(0.85, 0.04, 290.0, 0.5f)
    val stem = glow(0.5, 0.06, 60.0)
    val green = glow(0.66, 0.1, 140.0)
    val blossom = ink(0.9, 0.04, 350.0)
    val centre = ink(0.82, 0.1, 80.0)
    for (p in spread(dp(36f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(10f, 16f)), rnd(0f, 72f)) { flower(blossom.c, centre.c) }
    }
    for (p in spread(dp(96f), top = size.height * 0.16f)) {
        at(p.x, p.y, dp(rnd(46f, 72f)), rnd(-30f, 30f)) { plum(pick(fruit).c, bloom.c, stem.c, green.c) }
    }
    val t = trail(listOf(Offset(1.05f, 0.04f), Offset(0.62f, 0.08f), Offset(0.3f, 0.04f), Offset(-0.05f, 0.08f)))
    branch(s, t, ink(0.48, 0.05, 50.0), 8f)
    for ((i, step) in t.steps(dp(34f)).withIndex()) {
        val p = step.first
        if (i % 2 == 1) {
            val sz = dp(rnd(50f, 62f))
            at(p.x, p.y + sz * 0.46f, sz, rnd(-8f, 8f)) { plum(pick(fruit).c, bloom.c, stem.c, green.c) }
        }
    }
}

internal fun DrawScope.cherryScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 10.0), ground(0.95, 0.03, 90.0))
    val fruit = listOf(glow(0.58, 0.2, 22.0), glow(0.52, 0.19, 15.0), glow(0.62, 0.2, 25.0))
    val stem = glow(0.55, 0.1, 130.0)
    val green = glow(0.66, 0.13, 140.0)
    val blossom = ink(0.88, 0.06, 355.0)
    val centre = ink(0.82, 0.12, 90.0)
    for (p in spread(dp(40f))) {
        if (chance(0.35f)) at(p.x, p.y, dp(rnd(12f, 20f)), rnd(0f, 72f)) { flower(blossom.c, centre.c) }
    }
    for (p in spread(dp(96f))) {
        at(p.x, p.y, dp(rnd(52f, 80f)), rnd(-30f, 30f)) { cherries(pick(fruit).c, stem.c, green.c, Shine.c) }
    }
}

internal fun DrawScope.appleScene(s: Scene) = with(s) {
    sky(s, ground(0.97, 0.025, 110.0), ground(0.94, 0.035, 130.0))
    val fruit = listOf(glow(0.6, 0.19, 25.0), glow(0.78, 0.16, 125.0), glow(0.84, 0.14, 95.0), glow(0.56, 0.18, 18.0))
    val green = glow(0.64, 0.13, 140.0)
    val stem = glow(0.45, 0.05, 55.0)
    val vein = glow(0.9, 0.05, 140.0, 0.6f)
    val blossom = ink(0.88, 0.05, 350.0)
    val centre = ink(0.84, 0.12, 95.0)
    for (p in spread(dp(40f))) {
        if (chance(0.3f)) at(p.x, p.y, dp(rnd(10f, 16f)), rnd(0f, 72f)) { flower(blossom.c, centre.c) }
    }
    for (p in spread(dp(100f), top = size.height * 0.2f)) {
        at(p.x, p.y, dp(rnd(46f, 70f)), rnd(-20f, 20f)) { apple(pick(fruit).c, green.c, stem.c, Shine.c) }
    }
    // A branch along the top with apples on it.
    val t = trail(listOf(Offset(1.05f, 0.03f), Offset(0.6f, 0.08f), Offset(0.25f, 0.05f), Offset(-0.05f, 0.09f)))
    branch(s, t, ink(0.5, 0.05, 55.0), 8f)
    for ((i, step) in t.steps(dp(28f)).withIndex()) {
        val p = step.first
        if (i % 3 == 1) {
            val sz = dp(rnd(46f, 58f))
            at(p.x, p.y + sz * 0.42f, sz, rnd(-8f, 8f)) { apple(pick(fruit).c, green.c, stem.c, Shine.c) }
        } else {
            val up = chance(0.5f)
            at(p.x, p.y + (if (up) -1 else 1) * dp(12f), dp(28f), (if (up) 0f else 180f) + rnd(-50f, 50f)) { leaf(green.c, vein.c) }
        }
    }
}
