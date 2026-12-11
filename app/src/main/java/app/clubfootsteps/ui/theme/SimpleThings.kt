package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/*
 * The things of the holiday themes and the simple ones (see SimpleWallpapers.kt), drawn like those in
 * Things.kt, each in a box from -0.5 to 0.5 (y down) that [at] places, sizes and turns: flat shapes with
 * few details, so the pictures stay calm.
 */

private fun rounded(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.spot(x: Float, y: Float, r: Float, color: Color) = drawCircle(color, r, Offset(x, y))

private fun DrawScope.stroke(color: Color, width: Float, vararg xy: Float) = drawPath(polyline(*xy), color, style = rounded(width))

private fun DrawScope.shiny(x: Float, y: Float, rx: Float, ry: Float, color: Color, turn: Float = -35f) =
    rotate(turn, Offset(x, y)) { drawOval(color, Offset(x - rx, y - ry), Size(rx * 2, ry * 2)) }

// ---- Christmas ----

/** A Christmas bauble hanging from its loop; [band] a row of dots round it. */
internal fun DrawScope.bauble(color: Color, cap: Color, shine: Color?, band: Color? = null) {
    drawCircle(cap, 0.055f, Offset(0f, -0.4f), style = Stroke(0.03f))
    drawPath(roundRect(-0.09f, -0.36f, 0.09f, -0.24f, 0.025f), cap)
    spot(0f, 0.09f, 0.37f, color)
    if (band != null) for (x in floatArrayOf(-0.22f, 0f, 0.22f)) spot(x, 0.09f, 0.05f, band)
    if (shine != null) shiny(-0.15f, -0.04f, 0.09f, 0.05f, shine)
}

/** A gingerbread man with white icing. */
internal fun DrawScope.gingerbreadMan(dough: Color, icing: Color) {
    stroke(dough, 0.15f, -0.34f, -0.07f, 0.34f, -0.07f)
    stroke(dough, 0.17f, -0.06f, 0.08f, -0.2f, 0.4f)
    stroke(dough, 0.17f, 0.06f, 0.08f, 0.2f, 0.4f)
    drawPath(oval(0f, 0.03f, 0.18f, 0.22f), dough)
    spot(0f, -0.3f, 0.16f, dough)
    spot(-0.055f, -0.33f, 0.024f, icing)
    spot(0.055f, -0.33f, 0.024f, icing)
    drawPath(path { moveTo(-0.06f, -0.27f); quadraticTo(0f, -0.22f, 0.06f, -0.27f) }, icing, style = rounded(0.022f))
    for (y in floatArrayOf(-0.06f, 0.04f, 0.14f)) spot(0f, y, 0.028f, icing)
    // A wavy line of icing on the hands and the feet.
    for (side in floatArrayOf(-1f, 1f)) {
        drawPath(path { moveTo(side * 0.28f, -0.13f); quadraticTo(side * 0.24f, -0.07f, side * 0.28f, -0.01f) }, icing, style = rounded(0.022f))
        drawPath(path { moveTo(side * 0.1f, 0.36f); quadraticTo(side * 0.17f, 0.36f, side * 0.24f, 0.3f) }, icing, style = rounded(0.022f))
    }
}

/** A gingerbread cookie, a heart ([kind] even) or a star, with a line of icing round it. */
internal fun DrawScope.gingerbreadCookie(dough: Color, icing: Color, kind: Int) {
    if (kind % 2 == 0) {
        heart(dough)
        at(0f, 0.01f, 0.72f) { heartOutline(icing, 0.06f) }
        spot(0f, -0.04f, 0.04f, icing)
    } else {
        star(dough)
        at(0f, 0.03f, 0.64f) { drawPath(starPath(5, 0.5f, 0.23f, cy = 0.04f), icing, style = rounded(0.07f)) }
        spot(0f, 0.05f, 0.045f, icing)
    }
}

/** A snowman in a knitted cap and a scarf, with a carrot for a nose and twigs for arms. */
internal fun DrawScope.snowman(snow: Color, shadow: Color, coal: Color, carrot: Color, wool: Color, twig: Color) {
    drawOval(shadow.copy(alpha = shadow.alpha * 0.5f), Offset(-0.3f, 0.44f), Size(0.6f, 0.07f))
    stroke(twig, 0.03f, -0.2f, 0.1f, -0.42f, -0.06f)
    stroke(twig, 0.025f, -0.36f, -0.02f, -0.41f, 0.05f)
    stroke(twig, 0.03f, 0.2f, 0.1f, 0.42f, -0.06f)
    stroke(twig, 0.025f, 0.36f, -0.02f, 0.38f, -0.12f)
    spot(0f, 0.22f, 0.26f, snow)
    spot(0f, -0.16f, 0.18f, snow)
    drawCircle(shadow, 0.26f, Offset(0f, 0.22f), style = Stroke(0.025f))
    drawCircle(shadow, 0.18f, Offset(0f, -0.16f), style = Stroke(0.025f))
    // The cap over the top of the head, with a turned-up brim and a bobble.
    drawArc(wool, 195f, 150f, false, Offset(-0.18f, -0.34f), Size(0.36f, 0.36f))
    drawPath(roundRect(-0.17f, -0.27f, 0.17f, -0.21f, 0.03f), wool)
    spot(0f, -0.36f, 0.05f, wool)
    spot(-0.06f, -0.15f, 0.024f, coal)
    spot(0.06f, -0.15f, 0.024f, coal)
    drawPath(polygon(0f, -0.11f, 0.19f, -0.075f, 0f, -0.05f), carrot)
    drawPath(roundRect(-0.17f, 0f, 0.17f, 0.07f, 0.035f), wool)
    drawPath(roundRect(0.05f, 0.02f, 0.13f, 0.21f, 0.03f), wool)
    spot(0f, 0.17f, 0.024f, coal)
    spot(0f, 0.28f, 0.024f, coal)
}

// ---- Easter and spring ----

private val EggPath = path {
    moveTo(0f, -0.46f)
    cubicTo(0.24f, -0.46f, 0.36f, -0.08f, 0.35f, 0.12f)
    cubicTo(0.34f, 0.34f, 0.19f, 0.46f, 0f, 0.46f)
    cubicTo(-0.19f, 0.46f, -0.34f, 0.34f, -0.35f, 0.12f)
    cubicTo(-0.36f, -0.08f, -0.24f, -0.46f, 0f, -0.46f)
    close()
}

/** A painted Easter egg; [kind] picks its pattern: bands and dots, a zigzag, dots all over, a flower. */
internal fun DrawScope.egg(color: Color, paint: Color, kind: Int, shine: Color? = null) {
    drawPath(EggPath, color)
    clipPath(EggPath) {
        when (kind % 4) {
            0 -> {
                drawRect(paint, Offset(-0.5f, -0.11f), Size(1f, 0.06f))
                drawRect(paint, Offset(-0.5f, 0.21f), Size(1f, 0.06f))
                for (i in -2..2) spot(i * 0.13f, 0.08f, 0.032f, paint)
            }
            1 -> {
                drawPath(
                    polyline(-0.42f, 0.08f, -0.28f, -0.05f, -0.14f, 0.08f, 0f, -0.05f, 0.14f, 0.08f, 0.28f, -0.05f, 0.42f, 0.08f),
                    paint,
                    style = Stroke(0.05f, join = StrokeJoin.Round),
                )
                drawRect(paint, Offset(-0.5f, -0.22f), Size(1f, 0.04f))
                drawRect(paint, Offset(-0.5f, 0.2f), Size(1f, 0.04f))
            }
            2 -> for ((x, y) in EggDots) spot(x, y, 0.045f, paint)
            else -> {
                drawRect(paint.copy(alpha = paint.alpha * 0.35f), Offset(-0.5f, -0.07f), Size(1f, 0.3f))
                at(0f, 0.08f, 0.26f) { flower(paint, color) }
                for (x in floatArrayOf(-0.25f, 0.25f)) spot(x, 0.08f, 0.035f, paint)
            }
        }
    }
    if (shine != null) shiny(-0.15f, -0.2f, 0.05f, 0.1f, shine, 20f)
}

private val EggDots = listOf(
    0f to -0.3f, -0.14f to -0.12f, 0.14f to -0.12f, 0f to 0.06f, -0.27f to 0.06f, 0.27f to 0.06f,
    -0.15f to 0.24f, 0.15f to 0.24f, 0f to 0.38f,
)

/** A pussy willow's catkin pointing up, soft and silvery, on its brown scale. */
internal fun DrawScope.catkin(fur: Color, light: Color, scale: Color) {
    drawPath(oval(0f, -0.06f, 0.2f, 0.36f), fur)
    drawPath(oval(-0.05f, -0.12f, 0.08f, 0.2f), light)
    drawPath(
        path {
            moveTo(-0.16f, 0.2f)
            quadraticTo(0f, 0.36f, 0.16f, 0.2f)
            lineTo(0.06f, 0.44f)
            lineTo(-0.06f, 0.44f)
            close()
        },
        scale,
    )
}

/** A twig of pussy willow from the bottom left up to the right, catkins along it. */
internal fun DrawScope.willowTwig(wood: Color, fur: Color, light: Color, scale: Color) {
    val x0 = -0.42f
    val y0 = 0.46f
    val x1 = -0.05f
    val y1 = 0.1f
    val x2 = 0.3f
    val y2 = -0.46f
    drawPath(path { moveTo(x0, y0); quadraticTo(x1, y1, x2, y2) }, wood, style = rounded(0.035f))
    for ((t, side) in listOf(0.22f to -1f, 0.42f to 1f, 0.62f to -1f, 0.84f to 1f)) {
        val u = 1 - t
        val x = u * u * x0 + 2 * u * t * x1 + t * t * x2
        val y = u * u * y0 + 2 * u * t * y1 + t * t * y2
        val dx = 2 * u * (x1 - x0) + 2 * t * (x2 - x1)
        val dy = 2 * u * (y1 - y0) + 2 * t * (y2 - y1)
        val turn = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat() + 90f + side * 40f
        val a = Math.toRadians(turn.toDouble())
        val size = 0.3f
        at(x + (sin(a) * size * 0.38).toFloat(), y - (cos(a) * size * 0.38).toFloat(), size, turn) { catkin(fur, light, scale) }
    }
}

/** A tulip on its stem, with a leaf. */
internal fun DrawScope.tulipOnStem(petal: Color, inner: Color, stem: Color) {
    stroke(stem, 0.045f, 0f, 0.02f, 0.02f, 0.48f)
    drawPath(leafPath(0.02f, 0.46f, -0.22f, 0.1f, 0.28f), stem)
    at(0f, -0.16f, 0.66f) { tulip(petal, inner) }
}

/** A dandelion gone to seed: a white puff on a stem. */
internal fun DrawScope.dandelion(stem: Color, puff: Color, heart: Color) {
    drawPath(path { moveTo(0f, -0.15f); quadraticTo(0.05f, 0.2f, -0.02f, 0.5f) }, stem, style = rounded(0.03f))
    spot(0f, -0.15f, 0.31f, puff.copy(alpha = puff.alpha * 0.22f))
    for (k in 0 until 18) {
        val a = 2 * PI * k / 18 + 0.1
        val x = (0.27 * cos(a)).toFloat()
        val y = -0.15f + (0.27 * sin(a)).toFloat()
        stroke(puff, 0.012f, 0f, -0.15f, x, y)
        spot(x, y, 0.035f, puff)
    }
    spot(0f, -0.15f, 0.06f, heart)
}

/** A dandelion's seed flying, its hairs up. */
internal fun DrawScope.dandelionSeed(color: Color) {
    stroke(color, 0.03f, 0f, 0.42f, 0f, -0.1f)
    drawPath(oval(0f, 0.42f, 0.035f, 0.07f), color)
    for (k in -3..3) stroke(color, 0.02f, 0f, -0.1f, k * 0.11f, -0.38f + abs(k) * 0.05f)
}

// ---- Autumn ----

/** A pumpkin with its ribs and a curly stalk. */
internal fun DrawScope.pumpkin(body: Color, rib: Color, stalk: Color) {
    drawPath(oval(-0.19f, 0.08f, 0.24f, 0.3f), body)
    drawPath(oval(0.19f, 0.08f, 0.24f, 0.3f), body)
    drawPath(oval(0f, 0.08f, 0.21f, 0.33f), body)
    for (side in floatArrayOf(-1f, 1f)) {
        drawPath(path { moveTo(side * 0.1f, -0.2f); quadraticTo(side * 0.17f, 0.08f, side * 0.1f, 0.38f) }, rib, style = rounded(0.03f))
        drawPath(path { moveTo(side * 0.27f, -0.16f); quadraticTo(side * 0.38f, 0.08f, side * 0.27f, 0.33f) }, rib, style = rounded(0.025f))
    }
    drawPath(
        path {
            moveTo(-0.035f, -0.2f)
            lineTo(-0.045f, -0.36f)
            quadraticTo(0.02f, -0.42f, 0.07f, -0.36f)
            lineTo(0.04f, -0.2f)
            close()
        },
        stalk,
    )
    drawPath(path { moveTo(0.05f, -0.33f); cubicTo(0.16f, -0.42f, 0.27f, -0.31f, 0.18f, -0.25f) }, stalk, style = rounded(0.02f))
}

/** A fox's face: pointed ears, a white muzzle and a dark nose. */
internal fun DrawScope.foxHead(fur: Color, white: Color, dark: Color) {
    for (side in floatArrayOf(-1f, 1f)) {
        drawPath(polygon(side * 0.38f, -0.1f, side * 0.31f, -0.46f, side * 0.07f, -0.25f), fur)
        drawPath(polygon(side * 0.31f, -0.16f, side * 0.29f, -0.37f, side * 0.15f, -0.25f), dark)
    }
    drawPath(
        path {
            moveTo(-0.42f, -0.1f)
            quadraticTo(0f, -0.4f, 0.42f, -0.1f)
            cubicTo(0.38f, 0.1f, 0.13f, 0.3f, 0f, 0.38f)
            cubicTo(-0.13f, 0.3f, -0.38f, 0.1f, -0.42f, -0.1f)
            close()
        },
        fur,
    )
    drawPath(
        path {
            moveTo(-0.42f, -0.1f)
            quadraticTo(-0.15f, -0.04f, 0f, 0.12f)
            quadraticTo(0.15f, -0.04f, 0.42f, -0.1f)
            cubicTo(0.38f, 0.1f, 0.13f, 0.3f, 0f, 0.38f)
            cubicTo(-0.13f, 0.3f, -0.38f, 0.1f, -0.42f, -0.1f)
            close()
        },
        white,
    )
    spot(-0.14f, -0.08f, 0.035f, dark)
    spot(0.14f, -0.08f, 0.035f, dark)
    drawPath(oval(0f, 0.34f, 0.055f, 0.04f), dark)
}

/** A fox sitting, facing right, its tail round its feet. */
internal fun DrawScope.sittingFox(fur: Color, white: Color, dark: Color) {
    drawPath(leafPath(-0.44f, 0.1f, 0.28f, 0.46f, 0.24f), fur)
    drawPath(leafPath(0.1f, 0.43f, 0.28f, 0.46f, 0.4f), white)
    drawPath(oval(-0.02f, 0.17f, 0.2f, 0.27f), fur)
    drawPath(oval(0.09f, 0.1f, 0.09f, 0.16f), white)
    stroke(dark, 0.06f, 0.08f, 0.3f, 0.1f, 0.45f)
    stroke(dark, 0.06f, -0.04f, 0.32f, -0.04f, 0.45f)
    // The head: ears up, a pointed muzzle to the right.
    drawPath(polygon(0.01f, -0.28f, 0.04f, -0.49f, 0.15f, -0.33f), fur)
    drawPath(polygon(0.12f, -0.33f, 0.21f, -0.5f, 0.26f, -0.3f), fur)
    drawPath(polygon(0.15f, -0.33f, 0.2f, -0.44f, 0.23f, -0.32f), dark)
    spot(0.11f, -0.2f, 0.15f, fur)
    drawPath(polygon(0.18f, -0.28f, 0.44f, -0.15f, 0.2f, -0.1f), fur)
    drawPath(polygon(0.2f, -0.16f, 0.44f, -0.15f, 0.12f, -0.07f), white)
    spot(0.42f, -0.16f, 0.028f, dark)
    spot(0.2f, -0.22f, 0.022f, dark)
}

// ---- Simple shapes ----

/** A boho rainbow: arches in muted colours with gaps between them, on a flat bottom. */
internal fun DrawScope.bohoRainbow(colors: List<Color>) {
    val band = 0.36f / (colors.size * 1.3f)
    colors.forEachIndexed { i, color ->
        val r = 0.46f - band * 0.5f - i * band * 1.3f
        drawArc(color, 180f, 180f, false, Offset(-r, 0.22f - r), Size(r * 2, r * 2), style = Stroke(band, cap = StrokeCap.Butt))
    }
}

/** A mountain with snow on its peak and one side in shadow. */
internal fun DrawScope.mountain(rock: Color, shade: Color, snow: Color?) {
    drawPath(polygon(-0.5f, 0.4f, 0.02f, -0.42f, 0.5f, 0.4f), rock)
    drawPath(polygon(0.02f, -0.42f, 0.5f, 0.4f, 0.14f, 0.4f, 0.1f, 0.06f), shade)
    if (snow != null) drawPath(polygon(0.02f, -0.42f, 0.15f, -0.2f, 0.08f, -0.16f, 0.02f, -0.22f, -0.05f, -0.15f, -0.11f, -0.21f), snow)
}

/** Two snowy peaks, a small one behind. */
internal fun DrawScope.mountains(rock: Color, shade: Color, snow: Color, back: Color) {
    at(-0.2f, 0.12f, 0.6f) { mountain(back, back, snow) }
    at(0.08f, 0.02f, 0.84f) { mountain(rock, shade, snow) }
}

/** A planet, with a tilted [ring] round it if given; [band] stripes across it. */
internal fun DrawScope.planet(body: Color, ring: Color?, band: Color? = null) {
    rotate(-18f, Offset.Zero) {
        if (ring != null) drawArc(ring, 180f, 180f, false, Offset(-0.48f, -0.11f), Size(0.96f, 0.22f), style = Stroke(0.045f))
        spot(0f, 0f, 0.28f, body)
        if (band != null) {
            clipPath(circle(0f, 0f, 0.28f)) {
                drawRect(band, Offset(-0.3f, -0.11f), Size(0.6f, 0.07f))
                drawRect(band, Offset(-0.3f, 0.07f), Size(0.6f, 0.04f))
            }
        }
        if (ring != null) drawArc(ring, 0f, 180f, false, Offset(-0.48f, -0.11f), Size(0.96f, 0.22f), style = Stroke(0.045f))
    }
}

/** A little rocket flying right, a flame behind it. */
internal fun DrawScope.rocket(body: Color, window: Color, fin: Color, flame: Color) {
    drawPath(path { moveTo(-0.26f, -0.08f); quadraticTo(-0.54f, 0f, -0.26f, 0.08f); close() }, flame)
    drawPath(polygon(-0.2f, -0.1f, -0.34f, -0.27f, -0.06f, -0.12f), fin)
    drawPath(polygon(-0.2f, 0.1f, -0.34f, 0.27f, -0.06f, 0.12f), fin)
    drawPath(
        path {
            moveTo(0.46f, 0f)
            cubicTo(0.34f, -0.16f, 0.08f, -0.17f, -0.27f, -0.13f)
            lineTo(-0.27f, 0.13f)
            cubicTo(0.08f, 0.17f, 0.34f, 0.16f, 0.46f, 0f)
            close()
        },
        body,
    )
    spot(0.1f, 0f, 0.075f, fin)
    spot(0.1f, 0f, 0.05f, window)
}

private val WhalePath = path {
    moveTo(0.45f, 0.04f)
    cubicTo(0.45f, -0.2f, 0.25f, -0.25f, 0.04f, -0.22f)
    cubicTo(-0.18f, -0.19f, -0.3f, -0.06f, -0.34f, 0.02f)
    cubicTo(-0.26f, 0.12f, -0.1f, 0.2f, 0.12f, 0.2f)
    cubicTo(0.32f, 0.2f, 0.45f, 0.16f, 0.45f, 0.04f)
    close()
}

/** A whale swimming right, with a little spout. */
internal fun DrawScope.whale(body: Color, belly: Color, eye: Color, spout: Color?) {
    drawPath(path { moveTo(-0.28f, 0.02f); quadraticTo(-0.42f, 0f, -0.42f, -0.15f) }, body, style = rounded(0.1f))
    drawPath(leafPath(-0.42f, -0.14f, -0.5f, -0.36f, 0.32f), body)
    drawPath(leafPath(-0.42f, -0.14f, -0.27f, -0.33f, 0.32f), body)
    drawPath(WhalePath, body)
    clipPath(WhalePath) { drawOval(belly, Offset(-0.16f, 0.07f), Size(0.66f, 0.3f)) }
    drawPath(leafPath(0.1f, 0.12f, -0.04f, 0.27f, 0.35f), body)
    spot(0.27f, -0.04f, 0.03f, eye)
    stroke(eye, 0.018f, 0.31f, 0.07f, 0.39f, 0.06f)
    if (spout != null) {
        drawPath(path { moveTo(0.2f, -0.25f); quadraticTo(0.18f, -0.38f, 0.08f, -0.42f) }, spout, style = rounded(0.03f))
        drawPath(path { moveTo(0.22f, -0.25f); quadraticTo(0.25f, -0.38f, 0.35f, -0.42f) }, spout, style = rounded(0.03f))
        stroke(spout, 0.03f, 0.21f, -0.25f, 0.21f, -0.44f)
    }
}

/** A cactus: tall with two arms ([kind] 0), round (1) or of flat pads (2); in a clay pot if [pot] is given. */
internal fun DrawScope.cactus(green: Color, spine: Color, flower: Color?, kind: Int, pot: Color? = null, rim: Color? = null) {
    val ground = if (pot != null) 0.24f else 0.48f
    when (kind % 3) {
        0 -> {
            drawPath(roundRect(-0.1f, -0.42f, 0.1f, ground + 0.02f, 0.1f), green)
            drawPath(path { moveTo(-0.08f, -0.02f); lineTo(-0.24f, -0.02f); lineTo(-0.24f, -0.2f) }, green, style = rounded(0.11f))
            drawPath(path { moveTo(0.08f, -0.1f); lineTo(0.23f, -0.1f); lineTo(0.23f, -0.28f) }, green, style = rounded(0.11f))
            for (y in floatArrayOf(-0.32f, -0.18f, -0.04f, 0.1f)) {
                stroke(spine, 0.016f, -0.045f, y, -0.025f, y + 0.03f)
                stroke(spine, 0.016f, 0.045f, y + 0.06f, 0.025f, y + 0.09f)
            }
            if (flower != null) at(0f, -0.43f, 0.16f) { flower(flower, spine) }
        }
        1 -> {
            drawPath(oval(0f, ground - 0.23f, 0.26f, 0.25f), green)
            for (x in floatArrayOf(-0.13f, 0f, 0.13f)) {
                drawPath(path { moveTo(x, ground - 0.46f); quadraticTo(x * 1.9f, ground - 0.23f, x, ground) }, spine, style = rounded(0.014f))
            }
            if (flower != null) at(0f, ground - 0.47f, 0.18f) { flower(flower, spine) }
        }
        else -> {
            drawPath(oval(0f, ground - 0.18f, 0.15f, 0.21f), green)
            rotate(-30f, Offset(-0.13f, ground - 0.38f)) { drawPath(oval(-0.13f, ground - 0.38f, 0.1f, 0.15f), green) }
            rotate(25f, Offset(0.13f, ground - 0.42f)) { drawPath(oval(0.13f, ground - 0.42f, 0.1f, 0.15f), green) }
            for ((x, y) in listOf(-0.05f to -0.22f, 0.06f to -0.12f, -0.04f to -0.06f, -0.14f to -0.4f, 0.14f to -0.44f)) {
                spot(x, ground + y, 0.016f, spine)
            }
            if (flower != null) at(0.15f, ground - 0.58f, 0.15f) { flower(flower, spine) }
        }
    }
    if (pot != null && rim != null) {
        drawPath(polygon(-0.21f, 0.26f, 0.21f, 0.26f, 0.16f, 0.5f, -0.16f, 0.5f), pot)
        drawPath(roundRect(-0.25f, 0.2f, 0.25f, 0.3f, 0.025f), rim)
    }
}

/** A lemon with a leaf. */
internal fun DrawScope.lemon(fruit: Color, leaf: Color, shine: Color?) {
    rotate(-20f, Offset.Zero) {
        drawPath(oval(0f, 0.04f, 0.36f, 0.27f), fruit)
        drawPath(polygon(0.32f, -0.04f, 0.45f, 0.04f, 0.32f, 0.12f), fruit)
        drawPath(polygon(-0.32f, -0.04f, -0.45f, 0.04f, -0.32f, 0.12f), fruit)
        if (shine != null) shiny(-0.14f, -0.08f, 0.1f, 0.04f, shine, -10f)
    }
    drawPath(leafPath(0.06f, -0.2f, 0.36f, -0.44f, 0.3f), leaf)
}

private val SegmentPath = path {
    moveTo(0f, -0.05f)
    lineTo(-0.11f, -0.33f)
    quadraticTo(0f, -0.38f, 0.11f, -0.33f)
    close()
}

/** A slice of lemon. */
internal fun DrawScope.lemonSlice(rind: Color, flesh: Color, pith: Color) {
    spot(0f, 0f, 0.46f, rind)
    spot(0f, 0f, 0.4f, pith)
    for (k in 0 until 8) rotate(45f * k, Offset.Zero) { drawPath(SegmentPath, flesh) }
}
