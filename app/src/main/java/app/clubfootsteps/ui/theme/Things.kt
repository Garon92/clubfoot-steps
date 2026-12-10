package app.clubfootsteps.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/*
 * The things the wallpapers are made of, each drawn in a box from -0.5 to 0.5 (y down) that [at] places,
 * sizes and turns. Most of them fill a little beyond the box here and there (a balloon's string).
 */

// ---- Paths in the box ----

internal fun circle(x: Float, y: Float, r: Float) = oval(x, y, r, r)

internal fun oval(x: Float, y: Float, rx: Float, ry: Float) = Path().apply { addOval(Rect(x - rx, y - ry, x + rx, y + ry)) }

internal fun roundRect(left: Float, top: Float, right: Float, bottom: Float, r: Float) =
    Path().apply { addRoundRect(RoundRect(left, top, right, bottom, CornerRadius(r))) }

internal fun polygon(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
    close()
}

internal fun polyline(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
}

internal fun path(block: Path.() -> Unit) = Path().apply(block)

/** A leaf from ([x1], [y1]) to ([x2], [y2]), [width] times its length wide in the middle. */
internal fun leafPath(x1: Float, y1: Float, x2: Float, y2: Float, width: Float) = path {
    val mx = (x1 + x2) / 2
    val my = (y1 + y2) / 2
    val dx = -(y2 - y1) * width
    val dy = (x2 - x1) * width
    moveTo(x1, y1)
    quadraticTo(mx + dx, my + dy, x2, y2)
    quadraticTo(mx - dx, my - dy, x1, y1)
    close()
}

internal fun starPath(points: Int, outer: Float, inner: Float, cx: Float = 0f, cy: Float = 0f) = path {
    for (k in 0 until points * 2) {
        val r = if (k % 2 == 0) outer else inner
        val angle = -PI / 2 + PI / points * k
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun union(vararg paths: Path) = paths.reduce { a, b -> Path.combine(PathOperation.Union, a, b) }

private fun round(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.dot(x: Float, y: Float, r: Float, color: Color) = drawCircle(color, r, Offset(x, y))

private fun DrawScope.line(color: Color, width: Float, vararg xy: Float) = drawPath(polyline(*xy), color, style = round(width))

/** A shape filled and outlined in its own colour, so its corners come out round. */
private fun DrawScope.soft(path: Path, color: Color, rounding: Float) {
    drawPath(path, color)
    drawPath(path, color, style = round(rounding))
}

/** A little white gleam, as on something round and shiny. */
private fun DrawScope.gleam(x: Float, y: Float, rx: Float, ry: Float, color: Color, turn: Float = -35f) =
    rotate(turn, Offset(x, y)) { drawOval(color, Offset(x - rx, y - ry), Size(rx * 2, ry * 2)) }

// ---- Hearts, stars, sky ----

private val HeartPath = path {
    moveTo(0f, 0.42f)
    cubicTo(-0.6f, 0.02f, -0.38f, -0.56f, 0f, -0.2f)
    cubicTo(0.38f, -0.56f, 0.6f, 0.02f, 0f, 0.42f)
    close()
}

internal fun DrawScope.heart(color: Color, shine: Color? = null) {
    drawPath(HeartPath, color)
    if (shine != null) gleam(-0.21f, -0.2f, 0.09f, 0.05f, shine, -40f)
}

internal fun DrawScope.heartOutline(color: Color, width: Float = 0.07f) = drawPath(HeartPath, color, style = round(width))

private val StarPath = starPath(5, 0.5f, 0.23f, cy = 0.04f)

internal fun DrawScope.star(color: Color) = soft(StarPath, color, 0.09f)

private val SparklePath = path {
    moveTo(0f, -0.5f)
    quadraticTo(0.07f, -0.07f, 0.5f, 0f)
    quadraticTo(0.07f, 0.07f, 0f, 0.5f)
    quadraticTo(-0.07f, 0.07f, -0.5f, 0f)
    quadraticTo(-0.07f, -0.07f, 0f, -0.5f)
    close()
}

internal fun DrawScope.sparkle(color: Color) = drawPath(SparklePath, color)

private val MoonPath = Path.combine(PathOperation.Difference, circle(0f, 0f, 0.42f), circle(0.2f, -0.14f, 0.36f))

internal fun DrawScope.moon(color: Color) = drawPath(MoonPath, color)

private val CloudPath = union(
    circle(-0.24f, 0.06f, 0.17f),
    circle(-0.03f, -0.08f, 0.25f),
    circle(0.21f, 0f, 0.19f),
    circle(0.34f, 0.1f, 0.12f),
    roundRect(-0.42f, 0.04f, 0.46f, 0.24f, 0.1f),
)

internal fun DrawScope.cloud(color: Color, shadow: Color? = null) {
    if (shadow != null) {
        translate(0f, 0.05f) { drawPath(CloudPath, shadow) }
    }
    drawPath(CloudPath, color)
}

/** The sun with [rays] around it, and a smile when [face] is given (the eyes' colour). */
internal fun DrawScope.sun(color: Color, ray: Color, face: Color? = null, cheek: Color? = null, rays: Int = 12) {
    for (k in 0 until rays) {
        rotate(360f / rays * k, Offset.Zero) {
            soft(polygon(-0.06f, -0.34f, 0.06f, -0.34f, 0f, -0.5f), ray, 0.05f)
        }
    }
    dot(0f, 0f, 0.31f, color)
    if (face != null) {
        dot(-0.1f, -0.05f, 0.03f, face)
        dot(0.1f, -0.05f, 0.03f, face)
        drawArc(face, 30f, 120f, false, Offset(-0.12f, -0.1f), Size(0.24f, 0.24f), style = round(0.03f))
        if (cheek != null) {
            dot(-0.18f, 0.06f, 0.045f, cheek)
            dot(0.18f, 0.06f, 0.045f, cheek)
        }
    }
}

internal fun DrawScope.drop(color: Color, shine: Color? = null) {
    drawPath(
        path {
            moveTo(0f, -0.48f)
            cubicTo(0.1f, -0.3f, 0.32f, -0.06f, 0.32f, 0.14f)
            cubicTo(0.32f, 0.34f, 0.17f, 0.48f, 0f, 0.48f)
            cubicTo(-0.17f, 0.48f, -0.32f, 0.34f, -0.32f, 0.14f)
            cubicTo(-0.32f, -0.06f, -0.1f, -0.3f, 0f, -0.48f)
            close()
        },
        color,
    )
    if (shine != null) gleam(-0.12f, 0.12f, 0.05f, 0.1f, shine, 15f)
}

/** A snowflake; [kind] 0 to 2 picks one of three. */
internal fun DrawScope.snowflake(color: Color, kind: Int = 0) {
    val width = if (kind == 2) 0.045f else 0.055f
    val p = path {
        for (k in 0 until 6) {
            val a = -PI / 2 + PI / 3 * k
            fun x(r: Double, angle: Double = a) = (r * cos(angle)).toFloat()
            fun y(r: Double, angle: Double = a) = (r * sin(angle)).toFloat()
            moveTo(0f, 0f)
            lineTo(x(0.46), y(0.46))
            val branches = when (kind) {
                1 -> listOf(0.3 to 0.12)
                2 -> listOf(0.2 to 0.1, 0.33 to 0.1)
                else -> listOf(0.27 to 0.13)
            }
            for ((at, length) in branches) {
                for (side in listOf(-1, 1)) {
                    val b = a + side * PI / 4
                    moveTo(x(at), y(at))
                    lineTo(x(at) + (length * cos(b)).toFloat(), y(at) + (length * sin(b)).toFloat())
                }
            }
        }
    }
    drawPath(p, color, style = round(width))
    if (kind == 1) for (k in 0 until 6) {
        val a = -PI / 2 + PI / 3 * k
        dot((0.46 * cos(a)).toFloat(), (0.46 * sin(a)).toFloat(), 0.05f, color)
    }
    if (kind == 2) dot(0f, 0f, 0.08f, color)
}

/** A soap bubble: almost clear, a rainbow rim, and gleams of light. */
internal fun DrawScope.bubble(tint: Color, rim: List<Color>, shine: Color) {
    drawCircle(
        Brush.radialGradient(listOf(tint.copy(alpha = 0.04f), tint.copy(alpha = 0.2f)), Offset(-0.12f, -0.12f), 0.6f),
        0.48f,
        Offset.Zero,
    )
    drawCircle(Brush.sweepGradient(rim + rim.first(), Offset.Zero), 0.47f, Offset.Zero, style = Stroke(0.035f))
    drawArc(shine, 195f, 60f, false, Offset(-0.36f, -0.36f), Size(0.72f, 0.72f), style = round(0.055f))
    drawArc(shine.copy(alpha = shine.alpha * 0.6f), 20f, 25f, false, Offset(-0.37f, -0.37f), Size(0.74f, 0.74f), style = round(0.04f))
}

internal fun DrawScope.balloon(color: Color, shine: Color, string: Color) {
    drawPath(
        path {
            moveTo(0f, 0.3f)
            quadraticTo(0.09f, 0.42f, 0f, 0.52f)
            quadraticTo(-0.09f, 0.62f, 0.02f, 0.74f)
        },
        string,
        style = round(0.018f),
    )
    soft(polygon(-0.055f, 0.31f, 0.055f, 0.31f, 0f, 0.24f), color, 0.03f)
    drawPath(oval(0f, -0.1f, 0.3f, 0.37f), color)
    gleam(-0.14f, -0.25f, 0.05f, 0.1f, shine, 25f)
}

internal fun DrawScope.rainbowArc(colors: List<Color>, band: Float) {
    colors.forEachIndexed { i, color ->
        val r = 0.5f - band * (i + 0.5f)
        drawArc(color, 180f, 180f, false, Offset(-r, -r), Size(r * 2, r * 2), style = Stroke(band * 1.02f))
    }
}

internal fun DrawScope.seagull(color: Color) = drawPath(
    path {
        moveTo(-0.5f, 0f)
        quadraticTo(-0.25f, -0.32f, 0f, 0.02f)
        quadraticTo(0.25f, -0.32f, 0.5f, 0f)
    },
    color,
    style = round(0.07f),
)

// ---- Plants ----

/** A flower of [petals] round petals around a [center]. */
internal fun DrawScope.flower(petal: Color, center: Color, petals: Int = 5) {
    for (k in 0 until petals) {
        rotate(360f / petals * k, Offset.Zero) { drawOval(petal, Offset(-0.15f, -0.5f), Size(0.3f, 0.38f)) }
    }
    dot(0f, 0f, 0.15f, center)
}

internal fun DrawScope.daisy(petal: Color, center: Color) {
    for (k in 0 until 12) {
        rotate(30f * k, Offset.Zero) { drawOval(petal, Offset(-0.06f, -0.5f), Size(0.12f, 0.36f)) }
    }
    dot(0f, 0f, 0.15f, center)
}

internal fun DrawScope.tulip(color: Color, inner: Color) {
    drawPath(
        path {
            moveTo(-0.3f, -0.26f)
            cubicTo(-0.34f, 0.15f, -0.2f, 0.32f, 0f, 0.32f)
            cubicTo(0.2f, 0.32f, 0.34f, 0.15f, 0.3f, -0.26f)
            lineTo(0.15f, -0.08f)
            lineTo(0f, -0.34f)
            lineTo(-0.15f, -0.08f)
            close()
        },
        color,
    )
    drawPath(
        path {
            moveTo(-0.12f, 0.3f)
            quadraticTo(-0.2f, -0.06f, 0f, -0.34f)
            quadraticTo(0.2f, -0.06f, 0.12f, 0.3f)
            close()
        },
        inner,
    )
}

/** A flower on a stem with two leaves; the flower at the top, the stem down to the box's bottom. */
internal fun DrawScope.flowerOnStem(kind: Int, petal: Color, center: Color, stem: Color) {
    drawPath(path { moveTo(0f, -0.3f); quadraticTo(0.04f, 0.1f, 0f, 0.5f) }, stem, style = round(0.03f))
    drawPath(leafPath(0.01f, 0.25f, -0.2f, 0.08f, 0.3f), stem)
    drawPath(leafPath(0.02f, 0.12f, 0.2f, -0.02f, 0.3f), stem)
    at(0f, -0.3f, 0.34f) {
        when (kind % 3) {
            0 -> flower(petal, center)
            1 -> daisy(petal, center)
            else -> tulip(petal, center)
        }
    }
}

/** An oval leaf with its veins, pointing up. */
internal fun DrawScope.leaf(color: Color, vein: Color, width: Float = 0.42f) {
    drawPath(leafPath(0f, -0.5f, 0f, 0.44f, width), color)
    line(vein, 0.03f, 0f, -0.36f, 0f, 0.5f)
    for (y in listOf(-0.18f, 0.02f, 0.2f)) {
        line(vein, 0.02f, 0f, y + 0.06f, -0.15f * width / 0.42f, y - 0.06f)
        line(vein, 0.02f, 0f, y + 0.06f, 0.15f * width / 0.42f, y - 0.06f)
    }
}

/** A maple-like leaf with five points. */
internal fun DrawScope.mapleLeaf(color: Color, vein: Color) {
    soft(
        polygon(
            0f, -0.5f, 0.1f, -0.25f, 0.24f, -0.34f, 0.2f, -0.12f, 0.46f, -0.16f, 0.32f, 0.04f,
            0.4f, 0.14f, 0.14f, 0.16f, 0.06f, 0.3f, 0f, 0.2f, -0.06f, 0.3f, -0.14f, 0.16f,
            -0.4f, 0.14f, -0.32f, 0.04f, -0.46f, -0.16f, -0.2f, -0.12f, -0.24f, -0.34f, -0.1f, -0.25f,
        ),
        color,
        0.06f,
    )
    line(vein, 0.025f, 0f, 0.48f, 0f, -0.36f)
    line(vein, 0.02f, 0f, 0.08f, -0.3f, -0.1f)
    line(vein, 0.02f, 0f, 0.08f, 0.3f, -0.1f)
}

internal fun DrawScope.pine(color: Color, trunk: Color) {
    drawPath(roundRect(-0.06f, 0.28f, 0.06f, 0.5f, 0.02f), trunk)
    soft(polygon(0f, -0.5f, 0.22f, -0.18f, -0.22f, -0.18f), color, 0.04f)
    soft(polygon(0f, -0.33f, 0.31f, 0.06f, -0.31f, 0.06f), color, 0.04f)
    soft(polygon(0f, -0.12f, 0.41f, 0.31f, -0.41f, 0.31f), color, 0.04f)
}

private val CanopyPath = union(circle(0f, -0.16f, 0.29f), circle(-0.2f, 0f, 0.21f), circle(0.2f, 0f, 0.21f), circle(0f, 0.04f, 0.24f))

internal fun DrawScope.roundTree(color: Color, trunk: Color, light: Color? = null) {
    drawPath(roundRect(-0.05f, 0f, 0.05f, 0.5f, 0.02f), trunk)
    drawPath(CanopyPath, color)
    if (light != null) {
        dot(-0.1f, -0.2f, 0.1f, light)
        dot(0.12f, -0.02f, 0.07f, light)
    }
}

internal fun DrawScope.grassTuft(color: Color) {
    for ((x, h) in listOf(-0.3f to 0.55f, -0.15f to 0.85f, 0f to 1f, 0.15f to 0.8f, 0.3f to 0.5f)) {
        drawPath(leafPath(x * 0.4f, 0.5f, x, 0.5f - h * 0.9f, 0.12f), color)
    }
}

/** A sprig of lavender: a stem and a spike of buds at the top. */
internal fun DrawScope.lavender(stem: Color, bud: Color, bud2: Color) {
    line(stem, 0.03f, 0f, 0.5f, 0f, -0.3f)
    drawPath(leafPath(0f, 0.42f, -0.16f, 0.12f, 0.14f), stem)
    drawPath(leafPath(0f, 0.36f, 0.15f, 0.06f, 0.14f), stem)
    for (i in 0 until 10) {
        val y = -0.46f + i * 0.055f
        val side = if (i % 2 == 0) -1f else 1f
        val x = side * (0.03f + i * 0.003f)
        rotate(side * 25f, Offset(x, y)) {
            drawOval(if (i % 3 == 0) bud2 else bud, Offset(x - 0.04f, y - 0.055f), Size(0.08f, 0.11f))
        }
    }
    drawOval(bud2, Offset(-0.035f, -0.53f), Size(0.07f, 0.1f))
}

/** A sprig with pairs of leaves (mint, sage), up the box. */
internal fun DrawScope.sprig(stem: Color, leaf: Color, vein: Color, slender: Boolean) {
    line(stem, 0.03f, 0f, 0.5f, 0f, -0.42f)
    val pairs = listOf(0.28f to 0.3f, 0.02f to 0.26f, -0.22f to 0.2f)
    for ((y, length) in pairs) {
        for (side in listOf(-1f, 1f)) {
            val tipX = side * length
            val tipY = y - (if (slender) 0.16f else 0.1f)
            drawPath(leafPath(0f, y, tipX, tipY, if (slender) 0.2f else 0.34f), leaf)
            line(vein, 0.015f, 0f, y, tipX * 0.8f, y + (tipY - y) * 0.8f)
        }
    }
    drawPath(leafPath(0f, -0.4f, 0f, -0.56f, 0.35f), leaf)
}

/** A fuchsia flower hanging from the top of the box: sepals flaring out over a skirt of petals. */
internal fun DrawScope.fuchsiaFlower(sepal: Color, petal: Color, stamen: Color) {
    line(sepal, 0.025f, 0f, -0.5f, 0.01f, -0.3f)
    for (x in listOf(-0.08f, -0.03f, 0.03f, 0.08f)) {
        val end = 0.4f + kotlin.math.abs(x)
        line(stamen, 0.012f, 0f, 0.05f, x * 1.4f, end)
        dot(x * 1.4f, end, 0.022f, stamen)
    }
    drawPath(
        path {
            moveTo(-0.12f, -0.16f)
            cubicTo(-0.2f, -0.02f, -0.19f, 0.16f, -0.15f, 0.24f)
            quadraticTo(-0.08f, 0.17f, 0f, 0.26f)
            quadraticTo(0.08f, 0.17f, 0.15f, 0.24f)
            cubicTo(0.19f, 0.16f, 0.2f, -0.02f, 0.12f, -0.16f)
            close()
        },
        petal,
    )
    drawPath(leafPath(0f, -0.18f, -0.4f, -0.07f, 0.3f), sepal)
    drawPath(leafPath(0f, -0.18f, 0.4f, -0.07f, 0.3f), sepal)
    drawPath(leafPath(0f, -0.18f, -0.17f, 0.04f, 0.28f), sepal)
    drawPath(leafPath(0f, -0.18f, 0.17f, 0.04f, 0.28f), sepal)
    drawPath(roundRect(-0.05f, -0.34f, 0.05f, -0.14f, 0.04f), sepal)
}

/** A peppermint: a round sweet with a swirl of stripes, in a twisted [wrapper] if given. */
internal fun DrawScope.mintCandy(color: Color, stripe: Color, shine: Color, wrapper: Color? = null) {
    if (wrapper != null) {
        soft(polygon(-0.36f, 0f, -0.62f, -0.2f, -0.58f, 0f, -0.62f, 0.2f), wrapper, 0.05f)
        soft(polygon(0.36f, 0f, 0.62f, -0.2f, 0.58f, 0f, 0.62f, 0.2f), wrapper, 0.05f)
    }
    val body = circle(0f, 0f, 0.4f)
    drawPath(body, color)
    clipPath(body) {
        for (k in 0 until 6) {
            rotate(60f * k, Offset.Zero) {
                drawPath(
                    path {
                        moveTo(0f, 0f)
                        quadraticTo(0.3f, -0.02f, 0.46f, -0.2f)
                        lineTo(0.46f, 0.1f)
                        quadraticTo(0.22f, 0.12f, 0f, 0f)
                        close()
                    },
                    stripe,
                )
            }
        }
    }
    drawPath(body, stripe, style = Stroke(0.025f))
    dot(0f, 0f, 0.06f, color)
    gleam(-0.16f, -0.2f, 0.08f, 0.035f, shine)
}

// ---- Fruit ----

internal fun DrawScope.cherries(fruit: Color, stem: Color, leaf: Color, shine: Color) {
    drawPath(path { moveTo(-0.17f, 0.1f); quadraticTo(-0.05f, -0.18f, 0.08f, -0.42f) }, stem, style = round(0.035f))
    drawPath(path { moveTo(0.18f, 0.14f); quadraticTo(0.12f, -0.15f, 0.08f, -0.42f) }, stem, style = round(0.035f))
    drawPath(leafPath(0.08f, -0.42f, 0.38f, -0.47f, 0.32f), leaf)
    dot(-0.17f, 0.24f, 0.17f, fruit)
    dot(0.18f, 0.28f, 0.17f, fruit)
    gleam(-0.23f, 0.17f, 0.045f, 0.03f, shine)
    gleam(0.12f, 0.21f, 0.045f, 0.03f, shine)
}

internal fun DrawScope.apple(fruit: Color, leaf: Color, stem: Color, shine: Color) {
    line(stem, 0.05f, 0f, -0.2f, 0.04f, -0.42f)
    drawPath(leafPath(0.05f, -0.36f, 0.33f, -0.43f, 0.3f), leaf)
    drawPath(
        path {
            moveTo(0f, -0.2f)
            cubicTo(0.2f, -0.38f, 0.48f, -0.25f, 0.46f, 0.06f)
            cubicTo(0.44f, 0.34f, 0.22f, 0.48f, 0f, 0.4f)
            cubicTo(-0.22f, 0.48f, -0.44f, 0.34f, -0.46f, 0.06f)
            cubicTo(-0.48f, -0.25f, -0.2f, -0.38f, 0f, -0.2f)
            close()
        },
        fruit,
    )
    gleam(-0.24f, -0.08f, 0.05f, 0.1f, shine, 20f)
}

internal fun DrawScope.raspberry(fruit: Color, light: Color, sepal: Color) {
    val rows = listOf(
        -0.17f to listOf(-0.15f, -0.05f, 0.05f, 0.15f),
        -0.04f to listOf(-0.2f, -0.1f, 0f, 0.1f, 0.2f),
        0.09f to listOf(-0.18f, -0.06f, 0.06f, 0.18f),
        0.21f to listOf(-0.12f, 0f, 0.12f),
        0.32f to listOf(-0.05f, 0.05f),
    )
    for ((y, xs) in rows) for (x in xs) {
        dot(x, y, 0.078f, fruit)
        dot(x - 0.025f, y - 0.025f, 0.022f, light)
    }
    soft(starPath(5, 0.2f, 0.07f, cy = -0.27f), sepal, 0.03f)
    line(sepal, 0.035f, 0f, -0.3f, 0.02f, -0.46f)
}

internal fun DrawScope.blueberry(fruit: Color, bloom: Color, crown: Color) {
    dot(0f, 0.04f, 0.42f, fruit)
    drawCircle(Brush.radialGradient(listOf(bloom, bloom.copy(alpha = 0f)), Offset(-0.12f, -0.1f), 0.42f), 0.42f, Offset(0f, 0.04f))
    soft(starPath(5, 0.13f, 0.06f, cy = -0.24f), crown, 0.02f)
    dot(0f, -0.24f, 0.04f, fruit)
}

internal fun DrawScope.plum(fruit: Color, bloom: Color, stem: Color, leaf: Color) {
    line(stem, 0.04f, 0f, -0.32f, 0.05f, -0.48f)
    drawPath(leafPath(0.04f, -0.42f, 0.38f, -0.34f, 0.3f), leaf)
    drawPath(oval(0f, 0.06f, 0.34f, 0.4f), fruit)
    drawCircle(Brush.radialGradient(listOf(bloom, bloom.copy(alpha = 0f)), Offset(-0.14f, -0.08f), 0.38f), 0.38f, Offset(-0.02f, 0.04f))
    drawPath(path { moveTo(0.02f, -0.3f); quadraticTo(0.14f, 0.05f, 0.04f, 0.44f) }, fruit.copy(alpha = 0.5f), style = round(0.025f))
}

internal fun DrawScope.carrot(body: Color, leaf: Color) {
    for ((x, y) in listOf(-0.13f to -0.5f, 0f to -0.54f, 0.13f to -0.5f)) drawPath(leafPath(0f, -0.24f, x, y, 0.28f), leaf)
    drawPath(path { moveTo(-0.15f, -0.25f); quadraticTo(-0.16f, 0.12f, 0f, 0.5f); quadraticTo(0.16f, 0.12f, 0.15f, -0.25f); close() }, body)
    val groove = body.copy(red = body.red * 0.85f, green = body.green * 0.8f, blue = body.blue * 0.8f)
    line(groove, 0.022f, -0.1f, -0.1f, -0.02f, -0.1f)
    line(groove, 0.022f, 0.08f, 0.04f, 0.01f, 0.04f)
    line(groove, 0.022f, -0.07f, 0.18f, -0.01f, 0.18f)
}

// ---- The sea ----

internal fun DrawScope.fish(body: Color, fin: Color, eye: Color) {
    soft(polygon(0.2f, 0f, 0.5f, -0.22f, 0.44f, 0f, 0.5f, 0.22f), fin, 0.06f)
    drawPath(path { moveTo(-0.16f, -0.17f); quadraticTo(0.02f, -0.4f, 0.14f, -0.16f); close() }, fin)
    drawPath(oval(-0.05f, 0f, 0.34f, 0.22f), body)
    clipPath(oval(-0.05f, 0f, 0.34f, 0.22f)) {
        drawRect(fin, Offset(-0.02f, -0.3f), Size(0.07f, 0.6f))
        drawRect(fin, Offset(0.14f, -0.3f), Size(0.05f, 0.6f))
    }
    dot(-0.22f, -0.04f, 0.065f, Color.White)
    dot(-0.235f, -0.04f, 0.035f, eye)
}

internal fun DrawScope.sailboat(hull: Color, sail: Color, jib: Color, mast: Color, flag: Color) {
    line(mast, 0.03f, 0f, -0.46f, 0f, 0.2f)
    soft(polygon(0.03f, -0.44f, 0.03f, 0.12f, 0.38f, 0.12f), sail, 0.03f)
    soft(polygon(-0.03f, -0.3f, -0.03f, 0.12f, -0.3f, 0.12f), jib, 0.03f)
    soft(polygon(0f, -0.48f, 0.15f, -0.43f, 0f, -0.38f), flag, 0.02f)
    soft(polygon(-0.44f, 0.18f, 0.44f, 0.18f, 0.32f, 0.38f, -0.32f, 0.38f), hull, 0.05f)
}

internal fun DrawScope.anchor(color: Color) {
    drawPath(circle(0f, -0.38f, 0.085f), color, style = Stroke(0.07f))
    line(color, 0.08f, 0f, -0.29f, 0f, 0.43f)
    line(color, 0.07f, -0.18f, -0.17f, 0.18f, -0.17f)
    drawPath(path { moveTo(-0.36f, 0.12f); quadraticTo(-0.32f, 0.44f, 0f, 0.44f); quadraticTo(0.32f, 0.44f, 0.36f, 0.12f) }, color, style = round(0.08f))
    soft(polygon(-0.43f, 0.2f, -0.36f, 0.04f, -0.27f, 0.17f), color, 0.03f)
    soft(polygon(0.43f, 0.2f, 0.36f, 0.04f, 0.27f, 0.17f), color, 0.03f)
}

internal fun DrawScope.lifebuoy(ring: Color, stripe: Color, edge: Color? = null) {
    drawCircle(ring, 0.34f, Offset.Zero, style = Stroke(0.2f))
    for (k in 0 until 4) {
        drawArc(stripe, -22.5f + 90f * k, 45f, false, Offset(-0.34f, -0.34f), Size(0.68f, 0.68f), style = Stroke(0.2f))
    }
    if (edge != null) {
        drawCircle(edge, 0.44f, Offset.Zero, style = Stroke(0.025f))
        drawCircle(edge, 0.24f, Offset.Zero, style = Stroke(0.025f))
    }
}

internal fun DrawScope.shipWheel(color: Color) {
    for (k in 0 until 8) {
        rotate(45f * k, Offset.Zero) {
            line(color, 0.055f, 0f, -0.08f, 0f, -0.44f)
            dot(0f, -0.45f, 0.055f, color)
        }
    }
    drawCircle(color, 0.3f, Offset.Zero, style = Stroke(0.07f))
    dot(0f, 0f, 0.09f, color)
}

internal fun DrawScope.starfish(color: Color, spots: Color) {
    soft(starPath(5, 0.46f, 0.2f, cy = 0.03f), color, 0.12f)
    for (k in 0 until 5) {
        val a = -PI / 2 + 2 * PI / 5 * k
        for (r in listOf(0.14, 0.27)) dot((r * cos(a)).toFloat(), 0.03f + (r * sin(a)).toFloat(), 0.025f, spots)
    }
}

internal fun DrawScope.shell(color: Color, ridge: Color) {
    drawPath(path { moveTo(0f, 0.4f); lineTo(-0.4f, -0.04f); cubicTo(-0.4f, -0.48f, 0.4f, -0.48f, 0.4f, -0.04f); close() }, color)
    for (k in -3..3) line(ridge, 0.025f, 0f, 0.36f, k * 0.1f, -0.3f + kotlin.math.abs(k) * 0.03f)
    drawPath(roundRect(-0.12f, 0.34f, 0.12f, 0.46f, 0.04f), color)
}

// ---- Animals ----

/** A right foot from below, the big toe on the left; flipped, a left one. */
internal fun DrawScope.foot(color: Color) {
    drawPath(oval(0.02f, -0.04f, 0.19f, 0.18f), color)
    drawPath(oval(0f, 0.1f, 0.16f, 0.2f), color)
    drawPath(oval(-0.01f, 0.24f, 0.14f, 0.2f), color)
    dot(-0.12f, -0.38f, 0.08f, color)
    dot(0.01f, -0.43f, 0.062f, color)
    dot(0.11f, -0.4f, 0.052f, color)
    dot(0.19f, -0.34f, 0.045f, color)
    dot(0.255f, -0.265f, 0.04f, color)
}

internal fun DrawScope.paw(color: Color) {
    drawPath(
        path {
            moveTo(-0.26f, 0.22f)
            cubicTo(-0.3f, -0.02f, -0.12f, -0.06f, 0f, -0.06f)
            cubicTo(0.12f, -0.06f, 0.3f, -0.02f, 0.26f, 0.22f)
            cubicTo(0.22f, 0.4f, -0.22f, 0.4f, -0.26f, 0.22f)
            close()
        },
        color,
    )
    drawPath(oval(-0.33f, -0.12f, 0.1f, 0.13f), color)
    drawPath(oval(-0.12f, -0.31f, 0.1f, 0.13f), color)
    drawPath(oval(0.12f, -0.31f, 0.1f, 0.13f), color)
    drawPath(oval(0.33f, -0.12f, 0.1f, 0.13f), color)
}

internal fun DrawScope.bear(fur: Color, muzzle: Color, inner: Color, eye: Color, cheek: Color?) {
    dot(-0.28f, -0.27f, 0.15f, fur)
    dot(0.28f, -0.27f, 0.15f, fur)
    dot(-0.28f, -0.27f, 0.075f, inner)
    dot(0.28f, -0.27f, 0.075f, inner)
    dot(0f, 0.04f, 0.37f, fur)
    drawPath(oval(0f, 0.16f, 0.17f, 0.12f), muzzle)
    drawPath(oval(0f, 0.1f, 0.065f, 0.045f), eye)
    line(eye, 0.025f, 0f, 0.13f, 0f, 0.19f)
    dot(-0.14f, -0.04f, 0.04f, eye)
    dot(0.14f, -0.04f, 0.04f, eye)
    if (cheek != null) {
        dot(-0.24f, 0.1f, 0.055f, cheek)
        dot(0.24f, 0.1f, 0.055f, cheek)
    }
}

internal fun DrawScope.bunny(fur: Color, inner: Color, eye: Color) {
    for (side in listOf(-1f, 1f)) {
        rotate(side * 12f, Offset(side * 0.12f, -0.08f)) {
            drawPath(oval(side * 0.12f, -0.26f, 0.09f, 0.25f), fur)
            drawPath(oval(side * 0.12f, -0.24f, 0.045f, 0.17f), inner)
        }
    }
    dot(0f, 0.18f, 0.29f, fur)
    dot(-0.11f, 0.13f, 0.033f, eye)
    dot(0.11f, 0.13f, 0.033f, eye)
    soft(polygon(-0.035f, 0.21f, 0.035f, 0.21f, 0f, 0.25f), inner, 0.02f)
    dot(-0.18f, 0.24f, 0.045f, inner.copy(alpha = 0.6f))
    dot(0.18f, 0.24f, 0.045f, inner.copy(alpha = 0.6f))
}

internal fun DrawScope.kitten(fur: Color, inner: Color, stripe: Color?, eye: Color, whisker: Color) {
    soft(polygon(-0.36f, -0.04f, -0.3f, -0.44f, -0.06f, -0.22f), fur, 0.05f)
    soft(polygon(0.36f, -0.04f, 0.3f, -0.44f, 0.06f, -0.22f), fur, 0.05f)
    soft(polygon(-0.3f, -0.1f, -0.27f, -0.34f, -0.13f, -0.21f), inner, 0.03f)
    soft(polygon(0.3f, -0.1f, 0.27f, -0.34f, 0.13f, -0.21f), inner, 0.03f)
    drawPath(oval(0f, 0.09f, 0.38f, 0.3f), fur)
    if (stripe != null) {
        line(stripe, 0.035f, 0f, -0.2f, 0f, -0.1f)
        line(stripe, 0.035f, -0.09f, -0.18f, -0.07f, -0.1f)
        line(stripe, 0.035f, 0.09f, -0.18f, 0.07f, -0.1f)
    }
    drawPath(oval(-0.14f, 0.05f, 0.035f, 0.05f), eye)
    drawPath(oval(0.14f, 0.05f, 0.035f, 0.05f), eye)
    soft(polygon(-0.035f, 0.13f, 0.035f, 0.13f, 0f, 0.17f), inner, 0.02f)
    for (side in listOf(-1f, 1f)) {
        line(whisker, 0.014f, side * 0.18f, 0.15f, side * 0.46f, 0.1f)
        line(whisker, 0.014f, side * 0.18f, 0.18f, side * 0.46f, 0.21f)
    }
}

internal fun DrawScope.yarn(color: Color, thread: Color) {
    drawPath(path { moveTo(0.3f, 0.26f); cubicTo(0.45f, 0.42f, 0.6f, 0.3f, 0.62f, 0.5f) }, color, style = round(0.03f))
    dot(0f, 0f, 0.38f, color)
    clipPath(circle(0f, 0f, 0.38f)) {
        for ((dx, dy, r) in listOf(Triple(-0.3f, -0.25f, 0.42f), Triple(0.32f, 0.18f, 0.4f), Triple(-0.1f, 0.42f, 0.35f))) {
            drawCircle(thread, r, Offset(dx, dy), style = Stroke(0.025f))
            drawCircle(thread, r - 0.09f, Offset(dx, dy), style = Stroke(0.025f))
        }
    }
}

internal fun DrawScope.duck(body: Color, beak: Color, wing: Color, eye: Color) {
    soft(polygon(-0.3f, 0.06f, -0.5f, -0.1f, -0.36f, 0.16f), body, 0.06f)
    drawPath(oval(-0.02f, 0.15f, 0.41f, 0.22f), body)
    dot(0.15f, -0.17f, 0.2f, body)
    drawPath(oval(0.37f, -0.12f, 0.13f, 0.055f), beak)
    drawPath(leafPath(-0.24f, 0.12f, 0.14f, 0.1f, 0.32f), wing)
    dot(0.2f, -0.22f, 0.033f, eye)
    dot(0.21f, -0.23f, 0.011f, Color.White)
}

internal fun DrawScope.bird(body: Color, belly: Color, beak: Color, eye: Color) {
    line(beak, 0.025f, -0.05f, 0.33f, -0.05f, 0.46f)
    line(beak, 0.025f, 0.07f, 0.33f, 0.07f, 0.46f)
    soft(polygon(-0.26f, 0f, -0.48f, -0.12f, -0.44f, 0.1f), body, 0.06f)
    dot(0f, 0.04f, 0.31f, body)
    drawPath(oval(0.08f, 0.12f, 0.19f, 0.18f), belly)
    drawPath(leafPath(-0.2f, 0.04f, 0.1f, 0.13f, 0.34f), body.copy(red = body.red * 0.85f, green = body.green * 0.85f, blue = body.blue * 0.85f))
    soft(polygon(0.28f, -0.07f, 0.44f, -0.01f, 0.28f, 0.04f), beak, 0.03f)
    dot(0.14f, -0.07f, 0.035f, eye)
}

internal fun DrawScope.butterfly(wing: Color, spot: Color, body: Color) {
    for (side in listOf(-1f, 1f)) {
        rotate(side * -24f, Offset(side * 0.21f, -0.12f)) { drawOval(wing, Offset(side * 0.21f - 0.19f, -0.37f), Size(0.38f, 0.5f)) }
        rotate(side * 22f, Offset(side * 0.16f, 0.18f)) { drawOval(wing, Offset(side * 0.16f - 0.13f, 0.02f), Size(0.26f, 0.32f)) }
        dot(side * 0.24f, -0.15f, 0.07f, spot)
        dot(side * 0.17f, 0.2f, 0.05f, spot)
        drawPath(path { moveTo(0f, -0.26f); quadraticTo(side * 0.05f, -0.42f, side * 0.14f, -0.46f) }, body, style = round(0.025f))
    }
    drawPath(roundRect(-0.04f, -0.27f, 0.04f, 0.3f, 0.04f), body)
}

internal fun DrawScope.bee(body: Color, stripe: Color, wing: Color) {
    drawPath(oval(-0.1f, -0.24f, 0.13f, 0.17f), wing)
    drawPath(oval(0.1f, -0.26f, 0.12f, 0.16f), wing)
    soft(polygon(-0.36f, 0.04f, -0.46f, 0.08f, -0.36f, 0.12f), stripe, 0.02f)
    val bodyPath = oval(-0.02f, 0.06f, 0.33f, 0.23f)
    drawPath(bodyPath, body)
    clipPath(bodyPath) {
        drawRect(stripe, Offset(-0.18f, -0.3f), Size(0.09f, 0.7f))
        drawRect(stripe, Offset(0.02f, -0.3f), Size(0.09f, 0.7f))
    }
    dot(0.3f, 0.02f, 0.14f, stripe)
    dot(0.35f, -0.01f, 0.035f, Color.White)
    drawPath(path { moveTo(0.34f, -0.1f); quadraticTo(0.38f, -0.26f, 0.48f, -0.28f) }, stripe, style = round(0.02f))
}

/** A note of birdsong. */
internal fun DrawScope.note(color: Color) {
    rotate(-20f, Offset(-0.14f, 0.3f)) { drawOval(color, Offset(-0.29f, 0.2f), Size(0.3f, 0.2f)) }
    line(color, 0.06f, 0f, 0.27f, 0f, -0.42f)
    drawPath(
        path {
            moveTo(-0.03f, -0.44f)
            quadraticTo(0.3f, -0.32f, 0.27f, -0.04f)
            quadraticTo(0.21f, -0.22f, -0.03f, -0.25f)
            close()
        },
        color,
    )
}

/** A dog's bone. */
internal fun DrawScope.bone(color: Color) {
    drawPath(roundRect(-0.32f, -0.075f, 0.32f, 0.075f, 0.04f), color)
    for (x in listOf(-0.34f, 0.34f)) for (y in listOf(-0.08f, 0.08f)) dot(x, y, 0.1f, color)
}

// ---- Treasures ----

internal fun DrawScope.crown(gold: Color, band: Color, gems: List<Color>) {
    soft(polygon(-0.42f, 0.28f, -0.46f, -0.18f, -0.2f, 0.02f, 0f, -0.32f, 0.2f, 0.02f, 0.46f, -0.18f, 0.42f, 0.28f), gold, 0.05f)
    drawPath(roundRect(-0.43f, 0.14f, 0.43f, 0.3f, 0.03f), band)
    dot(-0.46f, -0.22f, 0.065f, gold)
    dot(0f, -0.37f, 0.07f, gold)
    dot(0.46f, -0.22f, 0.065f, gold)
    for ((i, x) in listOf(-0.25f, 0f, 0.25f).withIndex()) dot(x, 0.22f, if (i == 1) 0.06f else 0.048f, gems[i % gems.size])
}

/** An emerald-cut gem: a table in the middle and facets around it. */
internal fun DrawScope.gem(base: Color, light: Color, deep: Color) {
    val outer = floatArrayOf(-0.22f, -0.48f, 0.22f, -0.48f, 0.34f, -0.36f, 0.34f, 0.36f, 0.22f, 0.48f, -0.22f, 0.48f, -0.34f, 0.36f, -0.34f, -0.36f)
    val inner = floatArrayOf(-0.11f, -0.3f, 0.11f, -0.3f, 0.17f, -0.24f, 0.17f, 0.24f, 0.11f, 0.3f, -0.11f, 0.3f, -0.17f, 0.24f, -0.17f, -0.24f)
    val shades = listOf(light, light, deep, deep, deep, base, base, light)
    for (k in 0 until 8) {
        val a = k * 2
        val b = (k * 2 + 2) % 16
        soft(polygon(outer[a], outer[a + 1], outer[b], outer[b + 1], inner[b], inner[b + 1], inner[a], inner[a + 1]), shades[k], 0.01f)
    }
    drawPath(polygon(*inner), base)
    line(light, 0.025f, -0.08f, -0.22f, -0.08f, 0.0f)
}

/** A smooth pebble of turquoise with dark veins; [seed] shapes it. */
internal fun DrawScope.pebble(color: Color, vein: Color, shine: Color, seed: Int) {
    val r = Random(seed)
    val points = (0 until 8).map { k ->
        val a = 2 * PI * k / 8
        val radius = 0.4f + r.nextFloat() * 0.1f
        Offset((radius * cos(a)).toFloat() * 1.05f, (radius * sin(a)).toFloat() * 0.82f)
    }
    val outline = path {
        val mid = { i: Int -> Offset((points[i].x + points[(i + 1) % 8].x) / 2, (points[i].y + points[(i + 1) % 8].y) / 2) }
        moveTo(mid(7).x, mid(7).y)
        for (i in 0 until 8) quadraticTo(points[i].x, points[i].y, mid(i).x, mid(i).y)
        close()
    }
    drawPath(outline, color)
    clipPath(outline) {
        repeat(3) {
            var x = -0.5f + r.nextFloat()
            var y = -0.5f
            val p = Path().apply { moveTo(x, y) }
            while (y < 0.5f) {
                x += (r.nextFloat() - 0.5f) * 0.25f
                y += 0.08f + r.nextFloat() * 0.08f
                p.lineTo(x, y)
                if (r.nextFloat() < 0.25f) p.relativeLineTo(0.08f * (r.nextFloat() - 0.5f) * 3, 0.06f)
            }
            drawPath(p, vein, style = Stroke(0.022f, join = StrokeJoin.Round))
        }
    }
    gleam(-0.18f, -0.18f, 0.1f, 0.05f, shine, -20f)
}

// ---- Woods ----

internal fun DrawScope.flyAgaric(cap: Color, spots: Color, stem: Color) {
    drawPath(path { moveTo(-0.11f, 0.48f); lineTo(-0.09f, 0.02f); lineTo(0.09f, 0.02f); lineTo(0.11f, 0.48f); close() }, stem)
    drawPath(roundRect(-0.15f, 0.12f, 0.15f, 0.18f, 0.03f), stem)
    drawPath(path { moveTo(-0.46f, 0.06f); cubicTo(-0.46f, -0.46f, 0.46f, -0.46f, 0.46f, 0.06f); quadraticTo(0f, 0.14f, -0.46f, 0.06f); close() }, cap)
    for ((x, y, r) in listOf(Triple(-0.25f, -0.06f, 0.055f), Triple(-0.05f, -0.2f, 0.07f), Triple(0.18f, -0.12f, 0.06f), Triple(0.32f, 0.0f, 0.04f), Triple(0.02f, -0.02f, 0.04f))) {
        dot(x, y, r, spots)
    }
}

internal fun DrawScope.bolete(cap: Color, stem: Color) {
    drawPath(path { moveTo(-0.14f, 0.48f); cubicTo(-0.24f, 0.3f, -0.16f, 0.06f, -0.1f, 0.0f); lineTo(0.1f, 0.0f); cubicTo(0.16f, 0.06f, 0.24f, 0.3f, 0.14f, 0.48f); close() }, stem)
    drawPath(path { moveTo(-0.42f, 0.06f); cubicTo(-0.44f, -0.36f, 0.44f, -0.36f, 0.42f, 0.06f); quadraticTo(0f, 0.12f, -0.42f, 0.06f); close() }, cap)
}

// ---- Weather ----

/** An open umbrella, its handle down. */
internal fun DrawScope.umbrella(canopy: Color, stripe: Color, handle: Color) {
    line(handle, 0.035f, 0f, -0.1f, 0f, 0.34f)
    drawPath(path { moveTo(0f, 0.34f); quadraticTo(0f, 0.46f, -0.09f, 0.44f); quadraticTo(-0.14f, 0.42f, -0.14f, 0.36f) }, handle, style = round(0.035f))
    val top = path {
        moveTo(-0.48f, 0.02f)
        cubicTo(-0.46f, -0.42f, 0.46f, -0.42f, 0.48f, 0.02f)
        quadraticTo(0.36f, -0.07f, 0.24f, 0.02f)
        quadraticTo(0.12f, -0.07f, 0f, 0.02f)
        quadraticTo(-0.12f, -0.07f, -0.24f, 0.02f)
        quadraticTo(-0.36f, -0.07f, -0.48f, 0.02f)
        close()
    }
    drawPath(top, canopy)
    clipPath(top) {
        drawPath(path { moveTo(0f, -0.31f); quadraticTo(-0.12f, -0.2f, -0.24f, 0.06f); lineTo(0f, 0.06f); close() }, stripe)
        drawPath(path { moveTo(0f, -0.31f); quadraticTo(0.36f, -0.26f, 0.5f, 0.06f); lineTo(0.24f, 0.06f); quadraticTo(0.15f, -0.2f, 0f, -0.31f); close() }, stripe)
    }
    dot(0f, -0.32f, 0.03f, handle)
}

// ---- Party ----

/** A piece of confetti: [kind] 0 a strip, 1 a dot, 2 a triangle, 3 a squiggle. */
internal fun DrawScope.confetti(color: Color, kind: Int) {
    when (kind % 4) {
        0 -> drawPath(roundRect(-0.4f, -0.13f, 0.4f, 0.13f, 0.05f), color)
        1 -> dot(0f, 0f, 0.3f, color)
        2 -> soft(polygon(0f, -0.38f, 0.36f, 0.26f, -0.36f, 0.26f), color, 0.06f)
        else -> drawPath(
            path { moveTo(-0.42f, 0.05f); quadraticTo(-0.21f, -0.3f, 0f, 0.05f); quadraticTo(0.21f, 0.4f, 0.42f, 0.05f) },
            color,
            style = round(0.13f),
        )
    }
}

// ---- Drawn by hand (Graphite) ----

/** A pencil doodle, [kind] 0 to 8, drawn twice a little apart, as by hand. */
internal fun DrawScope.doodle(color: Color, kind: Int, width: Float = 0.035f) {
    val p = when (kind % 9) {
        0 -> path {
            moveTo(0f, 0f)
            var a = 0.0
            var r = 0.0
            while (r < 0.45) {
                a += 0.3
                r += 0.012
                lineTo((r * cos(a)).toFloat(), (r * sin(a)).toFloat())
            }
        }
        1 -> starPath(5, 0.46f, 0.2f, cy = 0.04f)
        2 -> HeartPath
        3 -> path {
            addOval(Rect(-0.42f, -0.42f, 0.42f, 0.42f))
            addOval(Rect(-0.18f, -0.17f, -0.1f, -0.07f))
            addOval(Rect(0.1f, -0.17f, 0.18f, -0.07f))
            moveTo(-0.22f, 0.08f)
            quadraticTo(0f, 0.32f, 0.22f, 0.08f)
        }
        4 -> path {
            addOval(Rect(-0.2f, -0.2f, 0.2f, 0.2f))
            for (k in 0 until 8) {
                val a = PI / 4 * k
                moveTo((0.28 * cos(a)).toFloat(), (0.28 * sin(a)).toFloat())
                lineTo((0.46 * cos(a)).toFloat(), (0.46 * sin(a)).toFloat())
            }
        }
        5 -> path {
            moveTo(-0.34f, 0.42f); lineTo(-0.34f, -0.06f); lineTo(0f, -0.4f); lineTo(0.34f, -0.06f); lineTo(0.34f, 0.42f); close()
            moveTo(-0.08f, 0.42f); lineTo(-0.08f, 0.16f); lineTo(0.08f, 0.16f); lineTo(0.08f, 0.42f)
        }
        6 -> path {
            moveTo(-0.45f, 0.3f); quadraticTo(-0.1f, -0.3f, 0.36f, -0.2f)
            moveTo(0.18f, -0.34f); lineTo(0.38f, -0.2f); lineTo(0.2f, -0.04f)
        }
        7 -> CloudPath
        else -> path {
            moveTo(-0.46f, 0f)
            var x = -0.46f
            var up = true
            while (x < 0.46f) {
                x += 0.115f
                lineTo(x, if (up) -0.18f else 0.18f)
                up = !up
            }
        }
    }
    drawPath(p, color, style = round(width))
    translate(0.012f, 0.01f) { drawPath(p, color.copy(alpha = color.alpha * 0.45f), style = round(width * 0.7f)) }
}
