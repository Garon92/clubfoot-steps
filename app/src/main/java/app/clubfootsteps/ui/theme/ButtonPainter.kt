package app.clubfootsteps.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StampedPathEffectStyle
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Draws the themes' buttons (see ButtonSkin): a body of the theme's outline with what is part of it (a
 * teddy's ears, a fish's tail), a darker ledge under it, its pattern, its edge, stickers at its ends, and
 * things floating around it.
 */

/** How see-through a soap-bubble button is. */
internal const val GlassAlpha = 0.82f

/** The ledge under a button, as a part of its height. */
internal const val LedgePart = 0.065f

/** The room at either end of a wide button kept for its stickers, as a part of its body's height. */
internal const val SlotPart = 0.78f

/** The colours of a skinned button: its own, its text's, and those of its pattern and ledge. */
@Immutable
internal class ButtonInk(val base: Color, val label: Color, val dark: Boolean, glassy: Boolean) {
    private val target = contrast(base, label)

    /** The pattern where it may lie under the text. */
    val quiet: Color = patternShade(base, label, 0.085)

    /** Away from the text, the pattern in a colour of its own: the text's. */
    val bold: Color = label.copy(alpha = 0.42f)

    /** The darker edge under it. */
    val ledge: Color = shiftL(base, if (dark) -0.22 else -0.14)

    /** The fine line round it: darker by day, lighter at night, away from the wallpaper behind. */
    val rim: Color = shiftL(base, if (dark) 0.16 else -0.16)

    /** Its body: a soap bubble's a little see-through, and so further from the text to make up for it. */
    val body: Color = if (glassy) glass(base, label, target, GlassAlpha) else base

    /** A soap film's colours, hues round the button's own, each keeping the text's contrast. */
    val film: List<Color> = if (!glassy) emptyList() else {
        val o = base.toOklch()
        listOf(-55.0, -20.0, 20.0, 60.0, 100.0).map { turn ->
            glass(Oklch(o.l, o.c * 1.15, (o.h + turn + 360) % 360).toColor(), label, target, GlassAlpha)
        }
    }

    /** Every colour that can lie under the text, as it shows over the wallpaper that takes most from the text. */
    val underText: List<Color>
        get() = (listOf(body, quiet) + film).map { if (it.alpha < 1f) over(it.copy(alpha = 1f), it.alpha, worstUnder(it, label)) else it }
}

/** A Shape of a skinned button's body (for its ripple), with what is part of it. */
internal data class ButtonShape(val skin: ButtonSkin, val decor: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(ButtonGeometry(skin, decor, size).outline)
}

/** A skinned button's shapes at one size. */
internal class ButtonGeometry(val skin: ButtonSkin, val decor: Boolean, size: Size) {
    /** Pixels to a dp of a button 64 dp high: the skin's sizes grow and shrink with the button. */
    val k = size.height / 64f
    val ledge = if (skin.depth) size.height * LedgePart else 0f
    val body = Rect(0f, 0f, size.width, size.height - ledge)
    val h = body.height
    val extra = if (decor) skin.extra else Extra.NONE

    /** The room at either end, clear of the text, for stickers. */
    val slot = if (decor && body.width > h * 3.5f) h * SlotPart else 0f

    val outline: Path = run {
        val own = buttonOutline(skin.outline, body, k)
        val more = extraSilhouette(extra, body, h)
        if (more == null) own else Path.combine(PathOperation.Union, own, more)
    }
}

private fun shapePath(shape: Shape, body: Rect, k: Float) = Path().apply {
    addOutline(shape.createOutline(body.size, LayoutDirection.Ltr, Density(k)))
    translate(body.topLeft)
}

/** The outline of a button's [body], [k] pixels to its dp. */
internal fun buttonOutline(kind: ButtonOutline, body: Rect, k: Float): Path {
    val w = body.width
    val h = body.height
    val l = body.left
    val t = body.top
    return when (kind) {
        ButtonOutline.PILL -> Path().apply { addRoundRect(RoundRect(body, CornerRadius(h / 2))) }
        ButtonOutline.LEAF -> Path().apply {
            addRoundRect(
                RoundRect(body, topLeft = CornerRadius(h * 0.5f), topRight = CornerRadius(7f * k), bottomRight = CornerRadius(h * 0.5f), bottomLeft = CornerRadius(7f * k)),
            )
        }
        ButtonOutline.WAVE -> shapePath(wavyShape(3.2.dp, 34.dp, 40.dp), body, k)
        ButtonOutline.CLOUD -> shapePath(bumpyShape(7.dp, 2.4f, CloudBumps, round = true), body, k)
        ButtonOutline.BUBBLES -> {
            val pill = Path().apply { addRoundRect(RoundRect(l, t + h * 0.06f, l + w, t + h * 0.94f, CornerRadius(h * 0.44f))) }
            val bubbles = Path().apply { for ((c, r) in buttonBubbles(body)) addOval(Rect(c, r)) }
            Path.combine(PathOperation.Union, pill, bubbles)
        }
        ButtonOutline.SCALLOP -> shapePath(scallopShape(6.5.dp), body, k)
        ButtonOutline.TICKET -> shapePath(ticketShape(16.dp, 9.dp), body, k)
        ButtonOutline.GEM -> shapePath(CutCornerShape(30), body, k)
        ButtonOutline.HEX -> Path().apply {
            val p = h * 0.34f
            roundedPolygon(
                listOf(Offset(l + p, t), Offset(l + w - p, t), Offset(l + w, t + h / 2), Offset(l + w - p, t + h), Offset(l + p, t + h), Offset(l, t + h / 2)),
                4f * k,
            )
        }
        ButtonOutline.SKETCH -> shapePath(sketchShape(20.dp), body, k)
        ButtonOutline.ZIGZAG -> shapePath(pinkedShape(3.5.dp), body, k)
    }
}

/** The bubbles a soap-bubble button is made of besides its body: their centres and radii. */
internal fun buttonBubbles(body: Rect): List<Pair<Offset, Float>> {
    val h = body.height
    val from = body.left + h * 0.5f
    val span = body.width - h
    return listOf(
        Triple(0.04f, true, 0.27f), Triple(0.17f, true, 0.17f), Triple(0.8f, true, 0.22f), Triple(0.95f, true, 0.3f),
        Triple(0.12f, false, 0.22f), Triple(0.88f, false, 0.18f),
    ).map { (t, top, r) ->
        val radius = h * r
        Offset(from + span * t, if (top) body.top + radius * 0.9f else body.bottom - radius * 0.9f) to radius
    }
}

private fun ovalPath(cx: Float, cy: Float, rx: Float, ry: Float, turn: Float) = Path().apply {
    addOval(Rect(-rx, -ry, rx, ry))
    transform(Matrix().apply { translate(cx, cy); rotateZ(turn) })
}

/** The parts of [extra] of the thing's own colour, and so of its outline: ears, a tail, a bone's knobs, dripping honey. [s] is its height. */
internal fun extraSilhouette(extra: Extra, b: Rect, s: Float): Path? = when (extra) {
    Extra.BEAR_EARS -> Path().apply {
        addOval(Rect(Offset(b.left + 0.6f * s, b.top + 0.06f * s), 0.22f * s))
        addOval(Rect(Offset(b.right - 0.6f * s, b.top + 0.06f * s), 0.22f * s))
    }
    Extra.CAT_EARS -> Path().apply {
        for (side in listOf(1f, -1f)) {
            val x = if (side > 0) b.left else b.right
            roundedPolygon(
                listOf(Offset(x + side * 0.26f * s, b.top + 0.26f * s), Offset(x + side * 0.38f * s, b.top - 0.24f * s), Offset(x + side * 0.82f * s, b.top + 0.12f * s)),
                0.07f * s,
            )
        }
    }
    Extra.BUNNY_EARS -> Path().apply {
        addPath(ovalPath(b.left + 0.56f * s, b.top - 0.04f * s, 0.1f * s, 0.27f * s, -14f))
        addPath(ovalPath(b.left + 0.86f * s, b.top - 0.03f * s, 0.1f * s, 0.27f * s, 12f))
    }
    Extra.FISH -> Path().apply {
        val cy = b.center.y
        roundedPolygon(
            listOf(Offset(b.right - 0.12f * s, cy), Offset(b.right + 0.3f * s, b.top + 0.04f * s), Offset(b.right + 0.18f * s, cy), Offset(b.right + 0.3f * s, b.bottom - 0.04f * s)),
            0.05f * s,
        )
        val cx = b.center.x
        moveTo(cx - 0.45f * s, b.top + 0.15f * s)
        quadraticTo(cx - 0.1f * s, b.top - 0.28f * s, cx + 0.38f * s, b.top - 0.14f * s)
        quadraticTo(cx + 0.22f * s, b.top + 0.02f * s, cx + 0.32f * s, b.top + 0.15f * s)
        close()
    }
    Extra.BONE -> Path().apply {
        for (x in listOf(b.left + 0.02f * s, b.right - 0.02f * s)) {
            addOval(Rect(Offset(x, b.top + 0.25f * s), 0.27f * s))
            addOval(Rect(Offset(x, b.bottom - 0.25f * s), 0.27f * s))
        }
    }
    Extra.DRIPS -> Path().apply {
        for ((x, length) in dripsOn(b, s)) {
            val half = 0.1f * s
            moveTo(x - half * 1.5f, b.bottom - 0.14f * s)
            lineTo(x + half * 1.5f, b.bottom - 0.14f * s)
            cubicTo(x + half, b.bottom, x + half, b.bottom + length, x, b.bottom + length)
            cubicTo(x - half, b.bottom + length, x - half, b.bottom, x - half * 1.5f, b.bottom - 0.14f * s)
            close()
        }
    }
    else -> null
}

/** Where honey drips from a body [b] [s] high, and how long. */
private fun dripsOn(b: Rect, s: Float): List<Pair<Float, Float>> {
    val from = b.left + s * 0.6f
    val span = b.width - s * 1.2f
    if (span <= 0f) return emptyList()
    val spots = if (span < s * 2.5f) listOf(0.2f to 0.3f, 0.75f to 0.22f) else listOf(0.08f to 0.24f, 0.32f to 0.34f, 0.63f to 0.2f, 0.9f to 0.3f)
    return spots.map { (t, length) -> from + span * t to s * length }
}

private fun gold(dark: Boolean) = oklch(if (dark) 0.74 else 0.84, 0.15, 88.0)

/** What of [extra] is drawn behind its thing, in colours of its own: a crown, the sun's rays, a sweet's wrapper. */
internal fun DrawScope.extraBehind(extra: Extra, b: Rect, s: Float, outline: Path, fill: Color, dark: Boolean) {
    when (extra) {
        Extra.CROWN -> {
            val gold = gold(dark)
            val n = max(2, ((b.width - s * 0.8f) / (s * 0.7f)).roundToInt())
            val left = b.left + s * 0.4f
            val step = (b.width - s * 0.8f) / n
            val crown = Path().apply {
                moveTo(left, b.top + s * 0.3f)
                for (i in 0..n) {
                    val x = left + step * i
                    lineTo(x, b.top - s * 0.26f)
                    if (i < n) lineTo(x + step / 2, b.top + s * 0.02f)
                }
                lineTo(left + step * n, b.top + s * 0.3f)
                close()
            }
            drawPath(crown, gold)
            drawPath(crown, shiftL(gold, -0.16), style = roundStroke(s * 0.025f))
            for (i in 0..n) drawCircle(if (i % 2 == 0) oklch(0.6, 0.2, 25.0) else oklch(0.6, 0.16, 250.0), s * 0.07f, Offset(left + step * i, b.top - s * 0.27f))
        }
        Extra.RAYS -> {
            val ray = oklch(if (dark) 0.72 else 0.84, 0.16, 80.0)
            val c = b.center
            for (st in stations(outline, s * 0.4f)) {
                val a = Math.toRadians(st.angle.toDouble())
                var nx = -sin(a).toFloat()
                var ny = kotlin.math.cos(a).toFloat()
                if (nx * (st.x - c.x) + ny * (st.y - c.y) < 0) {
                    nx = -nx
                    ny = -ny
                }
                val tx = -ny
                val half = s * 0.08f
                drawPath(
                    polygon(
                        st.x + tx * half - nx * s * 0.04f, st.y + nx * half - ny * s * 0.04f,
                        st.x + nx * s * 0.2f, st.y + ny * s * 0.2f,
                        st.x - tx * half - nx * s * 0.04f, st.y - nx * half - ny * s * 0.04f,
                    ),
                    ray,
                )
            }
        }
        Extra.CANDY_ENDS -> {
            // A sweet's wrapper, twisted at either end and crinkled at its edge.
            val wrapper = if (dark) shiftL(fill, 0.12).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.88f)
            val line = shiftL(fill, if (dark) 0.2 else -0.06).copy(alpha = 0.8f)
            val cy = b.center.y
            val top = b.top + 0.02f * s
            val bottom = b.bottom - 0.02f * s
            for (side in listOf(-1f, 1f)) {
                val x = if (side < 0) b.left else b.right
                val fan = Path().apply {
                    moveTo(x - side * 0.1f * s, cy - 0.1f * s)
                    lineTo(x + side * 0.4f * s, top)
                    val teeth = 6
                    for (i in 1..teeth) {
                        val y = top + (bottom - top) * i / teeth
                        lineTo(x + side * (if (i % 2 == 1) 0.31f else 0.4f) * s, y)
                    }
                    lineTo(x - side * 0.1f * s, cy + 0.1f * s)
                    close()
                }
                drawPath(fan, wrapper)
                drawPath(fan, line, style = roundStroke(0.025f * s))
                for (f in listOf(0.18f, 0.5f, 0.82f)) {
                    drawLine(line.copy(alpha = 0.45f), Offset(x + side * 0.06f * s, cy), Offset(x + side * 0.34f * s, top + (bottom - top) * f), s * 0.02f)
                }
                drawRoundRect(shiftL(fill, -0.1), Offset(x + side * 0.03f * s - 0.06f * s, cy - 0.15f * s), Size(0.12f * s, 0.3f * s), CornerRadius(0.05f * s))
            }
        }
        else -> Unit
    }
}

/**
 * What of [extra] is drawn over its thing: the inside of ears, a fish's eye, snow lying on top, a stem with
 * a leaf, grass. [detail] is the colour of the insides of ears; on a title ([small]) the fish has no eye.
 */
internal fun DrawScope.extraOver(extra: Extra, b: Rect, s: Float, outline: Path, detail: Color, dark: Boolean, small: Boolean) {
    when (extra) {
        Extra.BEAR_EARS -> {
            drawCircle(detail, 0.11f * s, Offset(b.left + 0.6f * s, b.top + 0.03f * s))
            drawCircle(detail, 0.11f * s, Offset(b.right - 0.6f * s, b.top + 0.03f * s))
        }
        Extra.CAT_EARS -> for (side in listOf(1f, -1f)) {
            val x = if (side > 0) b.left else b.right
            drawPath(
                Path().apply {
                    roundedPolygon(
                        listOf(Offset(x + side * 0.36f * s, b.top + 0.06f * s), Offset(x + side * 0.4f * s, b.top - 0.13f * s), Offset(x + side * 0.62f * s, b.top + 0.04f * s)),
                        0.03f * s,
                    )
                },
                detail,
            )
        }
        Extra.BUNNY_EARS -> {
            drawPath(ovalPath(b.left + 0.56f * s, b.top - 0.08f * s, 0.045f * s, 0.17f * s, -14f), detail)
            drawPath(ovalPath(b.left + 0.86f * s, b.top - 0.07f * s, 0.045f * s, 0.17f * s, 12f), detail)
        }
        Extra.FISH -> if (!small) {
            val eye = Offset(b.left + 0.42f * s, b.top + 0.4f * s)
            drawCircle(Color.White, 0.11f * s, eye)
            drawCircle(Color(0xFF2B2522), 0.055f * s, eye + Offset(-0.02f * s, 0f))
            drawArc(detail, -60f, 120f, false, Offset(b.left + 0.5f * s, b.top + 0.18f * s), Size(0.36f * s, 0.64f * s), style = roundStroke(0.04f * s))
        }
        Extra.STEM -> {
            val x = b.left + 0.95f * s
            val stem = Path().apply {
                moveTo(x, b.top + 0.08f * s)
                quadraticTo(x + 0.02f * s, b.top - 0.18f * s, x + 0.14f * s, b.top - 0.3f * s)
            }
            drawPath(stem, oklch(if (dark) 0.42 else 0.45, 0.06, 70.0), style = roundStroke(0.06f * s))
            val leaf = leafPath(x + 0.12f * s, b.top - 0.28f * s, x + 0.55f * s, b.top - 0.36f * s, 0.32f)
            drawPath(leaf, oklch(if (dark) 0.55 else 0.62, 0.15, 140.0))
            drawLine(oklch(if (dark) 0.42 else 0.47, 0.11, 140.0), Offset(x + 0.14f * s, b.top - 0.29f * s), Offset(x + 0.5f * s, b.top - 0.35f * s), 0.02f * s)
        }
        Extra.GRASS -> {
            val green = oklch(if (dark) 0.5 else 0.6, 0.15, 140.0)
            at(b.left + 0.36f * s, b.bottom - 0.12f * s, 0.5f * s) { grassTuft(green) }
            at(b.right - 0.4f * s, b.bottom - 0.12f * s, 0.46f * s, flip = true) { grassTuft(green) }
            at(b.right - 0.62f * s, b.bottom - 0.16f * s, 0.24f * s) { flower(oklch(0.85, 0.08, 90.0), oklch(0.8, 0.15, 75.0)) }
        }
        Extra.SNOW -> {
            snowCap(b, s, outline, dark)
            snowLumps(b, s, dark)
        }
        Extra.DRIPS -> for ((x, length) in dripsOn(b, s)) {
            drawCircle(Color.White.copy(alpha = 0.45f), 0.035f * s, Offset(x - 0.03f * s, b.bottom + length * 0.55f))
        }
        else -> Unit
    }
}

// Where things float around a button: which end (0 left, 1 right), how far from it and from its top (parts of
// its height), and how big.
private val FloaterSpots = listOf(
    floatArrayOf(0f, -0.04f, -0.12f, 0.36f),
    floatArrayOf(0f, 0.66f, -0.2f, 0.2f),
    floatArrayOf(1f, -0.6f, -0.2f, 0.28f),
    floatArrayOf(1f, 0.08f, 0.2f, 0.26f),
    floatArrayOf(1f, -0.18f, 1.04f, 0.2f),
    floatArrayOf(0f, 0.16f, 1.02f, 0.17f),
)

/**
 * Draws a button of [g]'s skin in [ink]. [clear] is where its text is, kept free of anything bright;
 * [press] (0 to 1) how far it is pressed down onto its ledge; [floaters] whether things float around it.
 */
internal fun DrawScope.drawButton(g: ButtonGeometry, ink: ButtonInk, clear: Rect, press: Float, floaters: Boolean = true) {
    val skin = g.skin
    val b = g.body
    val h = g.h
    val k = g.k
    val drop = g.ledge * press
    val dark = ink.dark
    translate(0f, drop) { extraBehind(g.extra, b, h, g.outline, ink.base, dark) }
    if (g.ledge > 0f) translate(0f, g.ledge) { drawPath(g.outline, ink.ledge) }
    translate(0f, drop) {
        // The body
        if (ink.film.isNotEmpty()) {
            drawPath(g.outline, Brush.linearGradient(ink.film, Offset(b.left, b.top), Offset(b.right, b.bottom)))
        } else {
            drawPath(g.outline, ink.body)
        }
        val keep = if (clear.isEmpty) Rect.Zero else clear.inflate(5f * k)
        clipPath(g.outline) {
            patternShapes(skin.pattern, b, ink.quiet, k, bold = false, dark = dark)
            if (skin.pattern != Pattern.NONE) {
                awayFrom(keep, b, 12f * k) { strength ->
                    patternShapes(skin.pattern, b, ink.bold.copy(alpha = ink.bold.alpha * strength), k, bold = true, dark = dark, strength = strength)
                }
            }
            // A gleam along the top, above the text.
            if (skin.gleam && skin.pattern != Pattern.HATCH) {
                val bottom = minOf(b.top + h * 0.34f, if (keep.isEmpty) b.bottom else keep.top)
                if (bottom - b.top > 4f * k) {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = if (dark) 0.3f else 0.34f), Color.White.copy(alpha = 0f)), b.top + 2f * k, bottom),
                        Offset(b.left + h * 0.32f, b.top + 2.5f * k),
                        Size(b.width - h * 0.64f, bottom - b.top - 2.5f * k),
                        CornerRadius(h * 0.2f),
                    )
                }
            }
            // Half of it is clipped away: the line lies just inside the edge.
            if (skin.rim) drawPath(g.outline, ink.rim, style = Stroke(width = 2.4f * k))
            if (skin.outline == ButtonOutline.BUBBLES) {
                // Each bubble with its gleam.
                for ((c, r) in buttonBubbles(b)) {
                    drawArc(Color.White.copy(alpha = 0.7f), 200f, 70f, false, c - Offset(r * 0.7f, r * 0.7f), Size(r * 1.4f, r * 1.4f), style = roundStroke(r * 0.16f))
                }
            }
        }
        trim(skin.trim, g, ink)
        if (g.slot > 0f && skin.ends != null) {
            val size = h * 0.56f
            val y = b.center.y
            sticker(skin.ends, b.left + g.slot / 2 + h * 0.04f, y, size, ink.label, 2.2f * k, dark, index = 0)
            sticker(skin.ends, b.right - g.slot / 2 - h * 0.04f, y, size, ink.label, 2.2f * k, dark, index = 1, flip = true)
        }
        extraOver(g.extra, b, h, g.outline, ink.label.copy(alpha = 0.35f), dark, small = false)
    }
    val floater = skin.floaters
    if (floaters && g.decor && floater != null && b.width > h * 3.5f) {
        FloaterSpots.forEachIndexed { i, (end, dx, dy, size) ->
            val x = (if (end == 0f) b.left else b.right) + dx * h
            at(x, b.top + dy * h, size * h, turn = if (floater == Motif.CONFETTI || floater == Motif.MAPLE) i * 47f else 0f) {
                motif(floater, MotifInk.natural(dark), i)
            }
        }
    }
}

/** The edge of a button: a seam, a pencil line, a shiny rim, a rope. */
private fun DrawScope.trim(trim: Trim, g: ButtonGeometry, ink: ButtonInk) {
    val k = g.k
    val b = g.body
    when (trim) {
        Trim.NONE -> Unit
        Trim.STITCH -> {
            val inset = 4.5f * k
            val inner = Path().apply {
                addPath(g.outline)
                transform(
                    Matrix().apply {
                        translate(b.center.x, b.center.y)
                        scale((b.width - inset * 2) / b.width, (b.height - inset * 2) / b.height)
                        translate(-b.center.x, -b.center.y)
                    },
                )
            }
            drawPath(inner, ink.label.copy(alpha = 0.7f), style = Stroke(1.6f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * k, 4f * k))))
        }
        Trim.PENCIL -> {
            val pencil = if (ink.dark) Color(0xFFE4E6EA) else Color(0xFF3A3D44)
            drawPath(g.outline, pencil, style = roundStroke(1.5f * k))
            translate(1.2f * k, 0.8f * k) { drawPath(g.outline, pencil.copy(alpha = 0.45f), style = roundStroke(1f * k)) }
        }
        Trim.RIM -> if (ink.film.isNotEmpty()) {
            drawPath(g.outline, Brush.sweepGradient(rainbow(ink.dark).map { it.copy(alpha = 0.85f) } + rainbow(ink.dark).first().copy(alpha = 0.85f), b.center), style = Stroke(2.4f * k))
        } else {
            drawPath(
                g.outline,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0f), Color.Black.copy(alpha = 0.22f)), b.top, b.bottom),
                style = Stroke(2.6f * k),
            )
        }
        Trim.ROPE -> {
            val rope = oklch(if (ink.dark) 0.66 else 0.78, 0.07, 75.0)
            drawPath(g.outline, rope, style = Stroke(3.6f * k))
            val twist = Path().apply { addPath(polygon(-1.2f * k, -1.8f * k, 0.4f * k, -1.8f * k, 1.2f * k, 1.8f * k, -0.4f * k, 1.8f * k)) }
            drawPath(
                g.outline,
                shiftL(rope, -0.2),
                style = Stroke(3.6f * k, pathEffect = PathEffect.stampedPathEffect(twist, 3.4f * k, 0f, StampedPathEffectStyle.Rotate)),
            )
        }
    }
}

private fun snowColor(dark: Boolean) = if (dark) Color(0xFFDDE4EE) else Color.White

/** Snow lying on top of [outline], [s] being the height of what it lies on (or the most it is reckoned with). */
internal fun DrawScope.snowCap(b: Rect, s: Float, outline: Path, dark: Boolean) {
    val snow = snowColor(dark)
    val shade = oklch(if (dark) 0.7 else 0.86, 0.03, 240.0)
    clipPath(outline) {
        val cap = Path().apply {
            moveTo(b.left - 1f, b.top - s)
            lineTo(b.right + 1f, b.top - s)
            var x = b.right
            lineTo(x, b.top + 0.16f * s)
            while (x > b.left) {
                x -= s * 0.08f
                val dip = 0.17f * s + 0.04f * s * sin(x / (0.31f * s)) + 0.03f * s * sin(x / (0.13f * s))
                lineTo(x, b.top + dip)
            }
            close()
        }
        translate(0f, 0.025f * s) { drawPath(cap, shade) }
        drawPath(cap, snow)
    }
}

/** Lumps of snow along the top of the snow cap, sticking out a little. */
internal fun DrawScope.snowLumps(b: Rect, s: Float, dark: Boolean) {
    val snow = snowColor(dark)
    var x = b.left + 0.7f * s
    var i = 0
    while (x < b.right - 0.7f * s) {
        drawCircle(snow, (0.07f + 0.03f * (i % 3)) * s, Offset(x, b.top + 0.04f * s))
        x += 0.5f * s + 0.2f * s * (i % 2)
        i++
    }
}
