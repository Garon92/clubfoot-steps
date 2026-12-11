package app.clubfootsteps.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * The little things of the wallpapers (Things.kt) as the themes' buttons, rings and cards use them: in their
 * own colours or all in one, as stickers with an edge round them, and placed along a line.
 */

/** How a motif is coloured: in its own colours (a little dimmer at night), or all in [mono]. */
@Immutable
internal class MotifInk private constructor(val mono: Color?, private val dark: Boolean, private val strength: Float = 1f) {
    /** A colour of its own, given in OKLCH. */
    fun c(l: Double, c: Double, h: Double, alpha: Float = 1f): Color = mono ?: oklch(if (dark) l * 0.9 else l, c, h, alpha * strength)

    val white: Color get() = mono ?: (if (dark) Color(0xFFE6E6EC) else Color.White).copy(alpha = strength)
    val shine: Color get() = mono ?: Color.White.copy(alpha = 0.6f * strength)
    val eye: Color get() = mono ?: Color(0xFF2B2522).copy(alpha = strength)

    /** The same colours, [part] as strong (see-through). */
    fun faded(part: Float): MotifInk =
        if (part >= 1f) this else MotifInk(mono?.let { it.copy(alpha = it.alpha * part) }, dark, strength * part)

    companion object {
        private val day = MotifInk(null, false)
        private val night = MotifInk(null, true)
        fun natural(dark: Boolean) = if (dark) night else day
        fun mono(color: Color) = MotifInk(color, false)
    }
}

private val BalloonHues = doubleArrayOf(25.0, 95.0, 250.0, 150.0, 335.0)
private val ConfettiHues = doubleArrayOf(25.0, 90.0, 210.0, 320.0, 150.0)
private val MapleHues = doubleArrayOf(48.0, 30.0, 75.0, 60.0)
private val FlowerHues = doubleArrayOf(350.0, 300.0, 25.0, 250.0)
private val ButterflyHues = doubleArrayOf(60.0, 240.0, 330.0)
private val BaubleHues = doubleArrayOf(25.0, 88.0, 158.0, 250.0)
private val EggHues = doubleArrayOf(350.0, 240.0, 95.0, 150.0, 300.0)
private val TulipHues = doubleArrayOf(350.0, 25.0, 95.0, 320.0)
private val PlanetHues = doubleArrayOf(300.0, 60.0, 195.0)

/** Draws [m] in the box from -0.5 to 0.5 (see [at]); [index] varies it: a balloon's colour, a snowflake's kind. */
internal fun DrawScope.motif(m: Motif, ink: MotifInk, index: Int = 0) {
    val mono = ink.mono
    when (m) {
        Motif.BUBBLE ->
            if (mono != null) {
                drawCircle(mono, 0.48f, Offset.Zero)
            } else {
                bubble(
                    ink.c(0.85, 0.06, 220.0),
                    listOf(ink.c(0.82, 0.13, 350.0), ink.c(0.9, 0.13, 95.0), ink.c(0.84, 0.11, 200.0), ink.c(0.78, 0.13, 290.0)),
                    Color.White.copy(alpha = 0.9f),
                )
            }
        Motif.HEART -> heart(ink.c(0.63, 0.21, 12.0), ink.shine)
        Motif.STAR -> star(ink.c(0.86, 0.16, 92.0))
        Motif.SPARKLE -> sparkle(ink.c(0.93, 0.12, 95.0))
        Motif.LEAF -> leaf(ink.c(0.6, 0.15, 140.0), ink.c(0.46, 0.11, 140.0))
        Motif.MAPLE -> MapleHues[index % MapleHues.size].let { hue -> mapleLeaf(ink.c(0.68, 0.17, hue), ink.c(0.52, 0.14, hue)) }
        Motif.FLOWER -> flower(ink.c(0.76, 0.14, FlowerHues[index % FlowerHues.size]), ink.c(0.87, 0.15, 90.0))
        Motif.DAISY -> daisy(ink.white, ink.c(0.85, 0.16, 85.0))
        Motif.LAVENDER -> lavender(ink.c(0.55, 0.1, 140.0), ink.c(0.58, 0.15, 300.0), ink.c(0.7, 0.12, 300.0))
        Motif.FUCHSIA -> fuchsiaFlower(ink.c(0.58, 0.22, 355.0), ink.c(0.48, 0.18, 310.0), ink.c(0.75, 0.15, 350.0))
        Motif.SPRIG -> sprig(ink.c(0.5, 0.06, 130.0), ink.c(0.66, 0.08, 135.0), ink.c(0.52, 0.06, 135.0), slender = false)
        Motif.PAW -> paw(ink.c(0.48, 0.06, 50.0))
        Motif.FOOT -> foot(ink.c(0.78, 0.07, 40.0))
        Motif.SNOWFLAKE -> snowflake(ink.c(0.95, 0.03, 230.0), index % 3)
        Motif.DROP -> drop(ink.c(0.64, 0.13, 240.0), ink.shine)
        Motif.CLOUD -> cloud(ink.white, ink.c(0.86, 0.025, 240.0))
        Motif.SUN -> sun(ink.c(0.87, 0.16, 90.0), ink.c(0.78, 0.16, 65.0), ink.eye, ink.c(0.75, 0.12, 25.0))
        Motif.MOON -> moon(ink.c(0.93, 0.09, 95.0))
        Motif.BALLOON ->
            balloon(ink.c(0.66, 0.19, BalloonHues[index % BalloonHues.size]), ink.shine, ink.c(0.45, 0.0, 0.0))
        Motif.BUTTERFLY ->
            butterfly(ink.c(0.74, 0.15, ButterflyHues[index % ButterflyHues.size]), ink.c(0.45, 0.1, 280.0), ink.eye)
        Motif.BEE -> bee(ink.c(0.85, 0.16, 90.0), ink.c(0.3, 0.03, 60.0), ink.white.copy(alpha = if (mono != null) 1f else 0.85f))
        Motif.BIRD -> bird(ink.c(0.62, 0.13, 240.0), ink.c(0.92, 0.04, 80.0), ink.c(0.75, 0.15, 60.0), ink.eye)
        Motif.DUCK -> duck(ink.c(0.88, 0.16, 95.0), ink.c(0.72, 0.17, 55.0), ink.c(0.8, 0.15, 90.0), ink.eye)
        Motif.FISH -> fish(ink.c(0.72, 0.16, 55.0), ink.c(0.62, 0.17, 45.0), ink.eye)
        Motif.BOAT -> sailboat(
            ink.c(0.55, 0.15, 30.0), ink.white, ink.c(0.93, 0.03, 90.0), ink.c(0.45, 0.06, 60.0), ink.c(0.62, 0.2, 25.0),
        )
        Motif.SEAGULL -> seagull(ink.c(0.4, 0.02, 250.0))
        Motif.ANCHOR -> anchor(ink.c(0.4, 0.09, 262.0))
        Motif.LIFEBUOY -> lifebuoy(ink.white, ink.c(0.6, 0.2, 28.0), ink.c(0.5, 0.05, 250.0))
        Motif.CROWN -> crown(
            ink.c(0.84, 0.15, 88.0), ink.c(0.72, 0.14, 80.0),
            listOf(ink.c(0.6, 0.2, 25.0), ink.c(0.6, 0.15, 250.0), ink.c(0.65, 0.15, 150.0)),
        )
        Motif.GEM -> gem(ink.c(0.62, 0.16, 160.0), ink.c(0.82, 0.11, 160.0), ink.c(0.45, 0.12, 160.0))
        Motif.MUSHROOM -> flyAgaric(ink.c(0.6, 0.2, 28.0), ink.white, ink.c(0.93, 0.03, 85.0))
        Motif.CHERRY -> cherries(ink.c(0.55, 0.2, 20.0), ink.c(0.5, 0.08, 120.0), ink.c(0.6, 0.15, 140.0), ink.shine)
        Motif.APPLE -> apple(ink.c(0.6, 0.2, 28.0), ink.c(0.6, 0.15, 140.0), ink.c(0.4, 0.05, 60.0), ink.shine)
        Motif.RASPBERRY -> raspberry(ink.c(0.56, 0.2, 5.0), ink.c(0.7, 0.16, 5.0), ink.c(0.6, 0.13, 140.0))
        Motif.BLUEBERRY -> blueberry(ink.c(0.45, 0.13, 275.0), ink.c(0.66, 0.07, 260.0), ink.c(0.35, 0.08, 280.0))
        Motif.PLUM -> plum(ink.c(0.45, 0.14, 320.0), ink.c(0.6, 0.08, 310.0), ink.c(0.4, 0.05, 60.0), ink.c(0.6, 0.14, 140.0))
        Motif.MINT -> mintCandy(ink.white, ink.c(0.62, 0.15, 165.0), ink.shine)
        Motif.CONFETTI -> confetti(ink.c(0.72, 0.17, ConfettiHues[index % ConfettiHues.size]), index)
        Motif.NOTE -> note(ink.c(0.4, 0.05, 260.0))
        Motif.BONE -> bone(ink.c(0.95, 0.03, 85.0))
        Motif.CARROT -> carrot(ink.c(0.7, 0.17, 50.0), ink.c(0.62, 0.16, 140.0))
        Motif.YARN -> yarn(ink.c(0.66, 0.15, 340.0), ink.c(0.8, 0.1, 340.0))
        Motif.BEAR -> bear(ink.c(0.6, 0.08, 60.0), ink.c(0.86, 0.05, 75.0), ink.c(0.78, 0.08, 20.0), ink.eye, ink.c(0.76, 0.1, 15.0))
        Motif.BUNNY -> bunny(ink.c(0.96, 0.01, 300.0), ink.c(0.82, 0.08, 0.0), ink.eye)
        Motif.PINE -> pine(ink.c(0.5, 0.12, 155.0), ink.c(0.45, 0.06, 60.0))
        Motif.TREE ->
            if (index % 2 == 0) {
                roundTree(ink.c(0.6, 0.15, 140.0), ink.c(0.45, 0.06, 60.0), ink.c(0.7, 0.15, 135.0))
            } else {
                pine(ink.c(0.5, 0.12, 155.0), ink.c(0.45, 0.06, 60.0))
            }
        Motif.SHELL -> shell(ink.c(0.85, 0.07, 50.0), ink.c(0.7, 0.09, 45.0))
        Motif.UMBRELLA -> umbrella(ink.c(0.62, 0.2, 28.0), ink.c(0.88, 0.14, 90.0), ink.c(0.4, 0.04, 60.0))
        Motif.PEBBLE -> pebble(ink.c(0.7, 0.11, 190.0), ink.c(0.4, 0.05, 190.0), ink.shine, index)
        Motif.BERRY -> {
            drawCircle(ink.c(0.55, 0.2, 15.0), 0.36f, Offset(0f, 0.04f))
            if (mono == null) drawCircle(Color.White.copy(alpha = 0.55f), 0.08f, Offset(-0.12f, -0.08f))
        }
        Motif.DOT -> drawCircle(ink.c(0.6, 0.1, 250.0), 0.36f, Offset.Zero)
        Motif.TRIANGLE -> drawPath(polygon(0f, -0.4f, 0.42f, 0.32f, -0.42f, 0.32f), ink.c(0.6, 0.1, 250.0))
        Motif.DIAMOND -> drawPath(polygon(0f, -0.48f, 0.32f, 0f, 0f, 0.48f, -0.32f, 0f), ink.c(0.6, 0.1, 250.0))
        Motif.BUTTON -> sewingButton(ink.c(0.8, 0.12, 25.0), ink.c(0.62, 0.14, 25.0))
        Motif.PENCIL -> pencil(ink.c(0.85, 0.15, 90.0), ink.c(0.85, 0.06, 70.0), ink.c(0.3, 0.02, 260.0), ink.c(0.75, 0.1, 10.0))
        Motif.DOODLE -> doodle(ink.c(0.38, 0.02, 255.0), index, 0.06f)
        Motif.BAUBLE -> BaubleHues[index % BaubleHues.size].let { hue ->
            bauble(ink.c(0.6, 0.16, hue), ink.c(0.8, 0.12, 85.0), ink.shine, ink.c(0.93, 0.05, 90.0))
        }
        Motif.GINGERBREAD -> gingerbreadMan(ink.c(0.6, 0.1, 55.0), ink.white)
        Motif.SNOWMAN -> snowman(
            ink.c(0.98, 0.005, 240.0), ink.c(0.8, 0.03, 240.0), ink.eye, ink.c(0.72, 0.16, 50.0), ink.c(0.6, 0.17, 20.0),
            ink.c(0.45, 0.05, 60.0),
        )
        Motif.EGG -> EggHues[index % EggHues.size].let { hue -> egg(ink.c(0.82, 0.09, hue), ink.c(0.58, 0.13, hue), index, ink.shine) }
        Motif.CATKIN -> catkin(ink.c(0.84, 0.015, 280.0), ink.c(0.95, 0.01, 280.0), ink.c(0.45, 0.07, 40.0))
        Motif.WILLOW -> willowTwig(ink.c(0.42, 0.06, 30.0), ink.c(0.84, 0.015, 280.0), ink.c(0.95, 0.01, 280.0), ink.c(0.45, 0.07, 40.0))
        Motif.TULIP -> TulipHues[index % TulipHues.size].let { hue ->
            tulipOnStem(ink.c(0.64, 0.17, hue), ink.c(0.74, 0.14, hue), ink.c(0.6, 0.12, 145.0))
        }
        Motif.PUMPKIN -> pumpkin(ink.c(0.72, 0.16, 55.0), ink.c(0.6, 0.15, 50.0), ink.c(0.5, 0.08, 120.0))
        Motif.ARCH -> bohoRainbow(listOf(ink.c(0.62, 0.1, 40.0), ink.c(0.78, 0.08, 75.0), ink.c(0.7, 0.06, 140.0), ink.c(0.74, 0.07, 15.0)))
        Motif.MOUNTAIN -> mountains(ink.c(0.6, 0.05, 240.0), ink.c(0.52, 0.05, 245.0), ink.white, ink.c(0.76, 0.03, 230.0))
        Motif.PLANET -> PlanetHues[index % PlanetHues.size].let { hue ->
            planet(ink.c(0.7, 0.12, hue), ink.c(0.84, 0.09, 90.0), ink.c(0.62, 0.12, hue))
        }
        Motif.ROCKET -> rocket(ink.white, ink.c(0.7, 0.1, 220.0), ink.c(0.6, 0.18, 25.0), ink.c(0.85, 0.15, 80.0))
        Motif.WHALE -> whale(ink.c(0.58, 0.1, 240.0), ink.c(0.88, 0.03, 220.0), ink.eye, ink.c(0.8, 0.07, 220.0))
        Motif.DANDELION -> dandelion(ink.c(0.6, 0.1, 140.0), ink.c(0.78, 0.015, 100.0), ink.c(0.62, 0.1, 90.0))
        Motif.CACTUS -> cactus(
            ink.c(0.58, 0.11, 150.0), ink.c(0.9, 0.04, 120.0), ink.c(0.72, 0.15, 350.0), index, ink.c(0.62, 0.12, 45.0),
            ink.c(0.68, 0.12, 45.0),
        )
        Motif.LEMON -> lemon(ink.c(0.88, 0.16, 100.0), ink.c(0.6, 0.13, 145.0), ink.shine)
        Motif.FOX -> foxHead(ink.c(0.68, 0.16, 50.0), ink.white, ink.c(0.3, 0.03, 40.0))
    }
}

/** A sewing button with four holes. */
private fun DrawScope.sewingButton(color: Color, deep: Color) {
    drawCircle(color, 0.44f, Offset.Zero)
    drawCircle(deep, 0.32f, Offset.Zero, style = Stroke(0.05f))
    for ((x, y) in listOf(-0.1f to -0.1f, 0.1f to -0.1f, -0.1f to 0.1f, 0.1f to 0.1f)) drawCircle(deep, 0.06f, Offset(x, y))
}

/** A pencil lying along x, its point at the right. */
private fun DrawScope.pencil(body: Color, wood: Color, lead: Color, eraser: Color) {
    drawPath(roundRect(-0.5f, -0.11f, -0.36f, 0.11f, 0.04f), eraser)
    drawPath(polygon(-0.38f, -0.11f, 0.2f, -0.11f, 0.2f, 0.11f, -0.38f, 0.11f), body)
    drawLine(wood.copy(alpha = 0.6f), Offset(-0.36f, 0f), Offset(0.2f, 0f), 0.025f)
    drawPath(polygon(0.2f, -0.11f, 0.42f, -0.02f, 0.42f, 0.02f, 0.2f, 0.11f), wood)
    drawPath(polygon(0.38f, -0.035f, 0.5f, 0f, 0.38f, 0.035f), lead)
}

/**
 * [m] as a sticker at ([x], [y]), [size] across: an edge [rim] wide in [edge] all round it, so it shows on any
 * colour, and itself in its own colours.
 */
internal fun DrawScope.sticker(
    m: Motif,
    x: Float,
    y: Float,
    size: Float,
    edge: Color,
    rim: Float,
    dark: Boolean,
    index: Int = 0,
    turn: Float = 0f,
    flip: Boolean = false,
) {
    val outline = MotifInk.mono(edge)
    // A soap bubble is see-through: no edge round it.
    if (m != Motif.BUBBLE) for (k in 0 until 8) {
        val a = k * PI / 4
        at(x + rim * cos(a).toFloat(), y + rim * sin(a).toFloat(), size, turn, flip) { motif(m, outline, index) }
    }
    at(x, y, size, turn, flip) { motif(m, MotifInk.natural(dark), index) }
}

/** A place on a line and the line's direction there, in degrees. */
@Immutable
internal class Station(val x: Float, val y: Float, val angle: Float) {
    val position get() = Offset(x, y)
}

/** Places about [spacing] apart, evenly, along [path] (its first contour), the first half a step in. */
internal fun stations(path: Path, spacing: Float): List<Station> {
    val measure = PathMeasure()
    measure.setPath(path, false)
    val length = measure.length
    if (length <= 0f || spacing <= 0f) return emptyList()
    val n = max(1, (length / spacing).roundToInt())
    val step = length / n
    return List(n) { i ->
        val d = (i + 0.5f) * step
        val p = measure.getPosition(d)
        val t = measure.getTangent(d)
        Station(p.x, p.y, Math.toDegrees(atan2(t.y, t.x).toDouble()).toFloat())
    }
}

internal fun roundStroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
