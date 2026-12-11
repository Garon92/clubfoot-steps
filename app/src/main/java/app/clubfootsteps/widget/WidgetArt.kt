package app.clubfootsteps.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.ui.components.cardAlpha
import app.clubfootsteps.ui.components.cardPatternColor
import app.clubfootsteps.ui.components.frameInkOf
import app.clubfootsteps.ui.theme.ButtonGeometry
import app.clubfootsteps.ui.theme.ButtonInk
import app.clubfootsteps.ui.theme.ButtonOutline
import app.clubfootsteps.ui.theme.FrameDecor
import app.clubfootsteps.ui.theme.FramePart
import app.clubfootsteps.ui.theme.LedgePart
import app.clubfootsteps.ui.theme.Look
import app.clubfootsteps.ui.theme.Skin
import app.clubfootsteps.ui.theme.StatusColors
import app.clubfootsteps.ui.theme.colorSchemeOf
import app.clubfootsteps.ui.theme.drawButton
import app.clubfootsteps.ui.theme.drawWallpaper
import app.clubfootsteps.ui.theme.googleFamily
import app.clubfootsteps.ui.theme.lookOf
import app.clubfootsteps.ui.theme.skinOf
import app.clubfootsteps.ui.theme.statusColorsOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/*
 * The widget dressed like the app (Android 12 and later): the theme's wallpaper, a see-through card of the
 * theme's shape and edge with the text on it, and the theme's button, drawn into a picture of the widget's
 * exact size. Only the live clock (how long the braces have been off) is a real Chronometer over it (it
 * ticks by itself), and the button's touch area; BraceWidget puts both where WidgetPlan says.
 */

/** What the widget's dot and numbers say about the braces. */
internal enum class Mood { ON, OFF, OVER, PAUSED }

/** What the widget says, at any size. */
internal class WidgetText(
    val state: String,
    val mood: Mood,
    /** A number that stands still (the time left while the braces are on); null for none or the live clock. */
    val number: String?,
    /** When the braces came off: a Chronometer counts up from it, live; null when nothing counts. */
    val countFrom: Long?,
    val caption: String,
    /** The button's label and whether it puts the braces on; null for no button. */
    val button: Pair<String, Boolean>?,
) {
    /** For TalkBack: the picture's text. */
    val description: String get() = listOfNotNull(state, number, caption.ifBlank { null }).joinToString(". ")
}

/**
 * Where the widget's parts go at [width] × [height] dp: in dp from its top and from its start (its left,
 * or its right in a right-to-left language). One row, a card with the text, or the card and a button.
 * [numberWidth] says how wide the number is at a size, in dp (see WidgetArt.plan).
 */
internal class WidgetPlan(
    val width: Float,
    val height: Float,
    text: WidgetText,
    /** The theme's shapes and fonts the widget is drawn in (ordinary ones with plain controls). */
    val look: Look,
    val skin: Skin,
    numberWidth: (Float) -> Float,
) {
    enum class Tier { ROW, COMPACT, FULL }

    val tier = when {
        height < 84f -> Tier.ROW
        height < 130f || width < 110f || text.button == null -> Tier.COMPACT
        else -> Tier.FULL
    }

    val pad = when (tier) {
        Tier.ROW -> 5f
        Tier.COMPACT -> 7f
        Tier.FULL -> 8f
    }

    /** Whether the card gets the theme's sticker on its corner: FrameDecor puts one on cards over 150 dp wide. */
    val ornament = tier != Tier.ROW && skin.ornament != null && width - pad * 2 > 150f

    /** The button with its ledge. */
    val button: Rect?

    /** Where the card may go: the whole widget, or above the button. */
    private val space: Rect

    init {
        val top = pad + if (ornament) 5f else 0f
        if (tier == Tier.FULL) {
            val box = (height * 0.21f).coerceIn(40f, 50f)
            val body = box * (1f - if (skin.button.depth) LedgePart else 0f)
            val bottom = height - maxOf(pad, skin.button.extra.below * body + 3f)
            button = Rect(pad, bottom - box, width - pad, bottom)
            space = Rect(pad, top, width - pad, button.top - maxOf(7f, skin.button.extra.above * body + 4f))
        } else {
            button = null
            space = Rect(pad, top, width - pad, height - pad)
        }
    }

    private val inner = if (space.width < 150f) 11f else 14f
    val textStart = space.left + inner
    val textWidth = space.width - inner * 2
    val numberAtEnd = tier == Tier.ROW
    val showNumber = text.number != null || text.countFrom != null
    val showCaption = text.caption.isNotBlank() && (tier != Tier.ROW || space.height >= 46f)

    val stateSize: Float
    val numberSize: Float
    val captionSize: Float
    val stateBaseline: Float
    val numberBaseline: Float
    val captionBaseline: Float

    /** How wide the number is: in one row, what the text beside it leaves out. */
    val numberRoom: Float

    /** In one row: how far the number's end is from the widget's end. */
    val numberEndInset = width - (space.right - inner)

    /** The card the text is on, a little lower with a sticker sticking out of its top. */
    val card: Rect

    init {
        val scale = look.font.scale
        if (tier == Tier.ROW) {
            card = space
            // The number at the end, at most a little over half the row; made smaller first if it is longer.
            val natural = minOf(card.height * 0.5f, 30f)
            val most = textWidth * 0.55f
            val wide = if (showNumber) numberWidth(natural) else 0f
            numberSize = if (wide > most) maxOf(natural * most / wide * 0.97f, natural * 0.6f) else natural
            numberRoom = if (showNumber) minOf(numberWidth(numberSize) + 1f, most) else 0f
            stateSize = minOf(card.height * 0.27f, 15f) * scale
            captionSize = minOf(stateSize / scale * 0.84f, 12.5f)
            val middle = card.center.y
            numberBaseline = middle + numberSize * 0.36f
            if (showCaption) {
                val block = stateSize * 1.3f + captionSize * 1.35f
                val top = middle - block / 2
                stateBaseline = top + stateSize * 1.02f
                captionBaseline = top + stateSize * 1.3f + captionSize * 1.05f
            } else {
                stateBaseline = middle + stateSize * 0.36f
                captionBaseline = Float.NaN
            }
        } else {
            stateSize = (space.height * 0.11f).coerceIn(13f, 17f) * scale
            // The number as big as the card allows, smaller if it is wider than the card.
            val natural = minOf(space.height * 0.3f, 46f).coerceAtLeast(18f)
            val wide = if (showNumber) numberWidth(natural) else 0f
            numberSize = if (wide > textWidth) maxOf(natural * textWidth / wide * 0.97f, 14f) else natural
            numberRoom = textWidth
            captionSize = (space.height * 0.085f).coerceIn(11.5f, 14f)
            val stateBox = stateSize * 1.32f
            val numberBox = if (showNumber) numberSize * 1.2f + 2f else 0f
            val captionBox = if (showCaption) captionSize * 1.4f + 2f else 0f
            val content = stateBox + numberBox + captionBox
            // Above a button, the card only as tall as its text needs: the wallpaper shows below it.
            card = if (tier == Tier.FULL) {
                val margin = (space.height * 0.1f).coerceIn(12f, 22f)
                Rect(space.left, space.top, space.right, minOf(space.bottom, space.top + content + margin * 2))
            } else {
                space
            }
            val top = card.top + (card.height - content) / 2
            stateBaseline = top + stateSize * 1.02f
            numberBaseline = top + stateBox + 2f + numberSize * 0.96f
            captionBaseline = top + stateBox + numberBox + 2f + captionSize * 1.05f
        }
    }

    /** The sticker FrameDecor puts on the card's corner: 30 dp from its end, about 28 dp tall. */
    private val sticker = if (ornament && stateBaseline - stateSize < card.top + 28f) 30f + 4f - inner else 0f

    /** Beside the number in one row. */
    private val besideNumber = if (numberAtEnd && showNumber) numberRoom + 10f else 0f

    /** Room for the state: less beside the sticker on the card's corner, or the number in a row. */
    val stateWidth = textWidth - sticker - besideNumber

    val captionWidth = textWidth - besideNumber
}

/** Draws the widget's picture; keeps its wallpapers, which take longest, for the next time. */
internal class WidgetArt(context: Context) {
    private val app = context.applicationContext
    private val fonts = createFontFamilyResolver(app)
    private val wallpapers = object : LinkedHashMap<String, ImageBitmap>(8, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?) = size > 4
    }

    /** The theme's fonts, downloaded if need be; at most a few seconds, else the phone's own font for now. */
    fun loadFonts(look: Look) {
        runBlocking {
            withTimeoutOrNull(3000L) {
                for (family in listOf(titleFamily(look), numbersFamily(look))) runCatching { fonts.preload(family) }
            }
        }
    }

    fun draw(plan: WidgetPlan, text: WidgetText, palette: ColorPalette, dark: Boolean, density: Float, rtl: Boolean): Bitmap {
        val w = (plan.width * density).roundToInt().coerceAtLeast(1)
        val h = (plan.height * density).roundToInt().coerceAtLeast(1)
        val image = ImageBitmap(w, h)
        val scope = CanvasDrawScope()
        val units = Density(density, 1f)
        scope.draw(units, LayoutDirection.Ltr, Canvas(image), Size(w.toFloat(), h.toFloat())) {
            Painter(this, plan, text, palette, dark, density, rtl).paint()
        }
        return image.asAndroidBitmap()
    }

    /**
     * Where [text]'s parts go at [width] × [height] dp, its number measured in the font it is shown in; in
     * the theme's own shapes, or ordinary ones if [plain].
     */
    fun plan(width: Float, height: Float, text: WidgetText, palette: ColorPalette, plain: Boolean = false): WidgetPlan {
        val look = lookOf(palette, plain)
        val number = text.number
        val countFrom = text.countFrom
        val numberWidth: (Float) -> Float = when {
            countFrom != null -> {
                // The widest the clock gets until the next update: hours, two digits of them once past nine.
                val off = System.currentTimeMillis() - countFrom
                val sample = if (off >= 9 * 3_600_000L) "00:00:00" else "0:00:00"
                val paint = chronometerPaint(1f)
                ({ size -> paint.apply { textSize = size }.measureText(sample) })
            }
            number != null -> {
                val measurer = TextMeasurer(fonts, Density(4f, 1f), LayoutDirection.Ltr)
                val style = TextStyle(fontFamily = numbersFamily(look), fontWeight = look.font.numbersWeight, fontFeatureSettings = "tnum")
                ({ size -> measurer.measure(AnnotatedString(number), style.copy(fontSize = size.sp), softWrap = false, maxLines = 1).size.width / 4f })
            }
            else -> ({ 0f })
        }
        return WidgetPlan(width, height, text, look, skinOf(palette, plain), numberWidth)
    }

    /** Where the Chronometer's text starts above its baseline, in dp: the phone's medium sans-serif. */
    fun chronometerAscent(size: Float): Float = -chronometerPaint(size).fontMetrics.ascent

    private fun chronometerPaint(size: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textSize = size
        fontFeatureSettings = "tnum"
    }

    private fun wallpaper(palette: ColorPalette, dark: Boolean, w: Int, h: Int, density: Float, scale: Float): ImageBitmap {
        val key = "${palette.name}|$dark|$w|$h"
        synchronized(wallpapers) { wallpapers[key]?.let { return it } }
        val image = ImageBitmap(w, h)
        CanvasDrawScope().draw(Density(density, 1f), LayoutDirection.Ltr, Canvas(image), Size(w.toFloat(), h.toFloat())) {
            drawWallpaper(palette, dark, scale)
        }
        synchronized(wallpapers) { wallpapers[key] = image }
        return image
    }

    private inner class Painter(
        val scope: DrawScope,
        val plan: WidgetPlan,
        val text: WidgetText,
        val palette: ColorPalette,
        val dark: Boolean,
        val d: Float,
        val rtl: Boolean,
    ) {
        val look = plan.look
        val skin = plan.skin
        val scheme: ColorScheme = colorSchemeOf(palette, dark)
        val status: StatusColors = statusColorsOf(palette, dark)
        val measurer = TextMeasurer(fonts, Density(d, 1f), LayoutDirection.Ltr)

        /** A box in dp, from the start, as pixels from the left. */
        fun Rect.px(): Rect {
            val left = if (rtl) plan.width - right else left
            return Rect(left * d, top * d, (left + width) * d, bottom * d)
        }

        fun paint() = with(scope) {
            // The wallpaper, its corners as round as the phone's other widgets'.
            val corner = 22f * d
            val outer = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(corner))) }
            val scale = (minOf(plan.width, plan.height) / 330f).coerceIn(0.5f, 0.8f)
            clipPath(outer) {
                drawImage(wallpaper(palette, dark, size.width.roundToInt(), size.height.roundToInt(), d, scale))
            }
            drawCard()
            plan.button?.let { box -> text.button?.let { (label, putOn) -> drawThemedButton(box.px(), label, putOn) } }
        }

        fun DrawScope.drawCard() {
            val box = plan.card.px()
            val part = if (plan.tier == WidgetPlan.Tier.ROW) FramePart.TILE else FramePart.CARD
            val shape = if (part == FramePart.TILE) look.corners.tile else look.corners.card
            val ink = frameInkOf(scheme, dark)
            val decor = FrameDecor(skin, part, shape, box.size, this)
            // Right to left, the card's sticker goes on its other corner, away from the start of the text.
            fun DrawScope.decorated(block: DrawScope.() -> Unit) = translate(box.left, box.top) {
                if (rtl) scale(-1f, 1f, pivot = Offset(box.width / 2, 0f)) { block() } else block()
            }
            decorated {
                drawPath(decor.outline, scheme.surfaceContainerLow.copy(alpha = cardAlpha(dark)))
                clipPath(decor.outline) { with(decor) { inside(ink, skin.card, cardPatternColor(palette, dark)) } }
            }
            drawWords()
            decorated { with(decor) { over(ink) } }
        }

        fun DrawScope.drawWords() {
            val title = titleFamily(look)
            val numbers = numbersFamily(look)
            // The state, after a dot in the theme's badge shape and the braces' colour.
            val dot = plan.stateSize / look.font.scale * 0.62f
            val dotTop = plan.stateBaseline - plan.stateSize / look.font.scale * 0.36f - dot / 2
            val dotBox = Rect(plan.textStart, dotTop, plan.textStart + dot, dotTop + dot).px()
            translate(dotBox.left, dotBox.top) {
                drawOutline(look.badge.createOutline(dotBox.size, LayoutDirection.Ltr, this), moodColor())
            }
            val stateStart = plan.textStart + dot + 6f
            write(text.state, title, look.font.weight, plan.stateSize, scheme.onSurface, stateStart, plan.stateBaseline, plan.stateWidth - dot - 6f, least = 0.85f)
            // A number that stands still is written in the theme's font; the clock ticks in the Chronometer.
            val number = text.number
            if (number != null && text.countFrom == null) {
                val color = if (text.mood == Mood.PAUSED) scheme.onSurfaceVariant else scheme.primary
                if (plan.numberAtEnd) {
                    write(number, numbers, look.font.numbersWeight, plan.numberSize, color, plan.width - plan.numberEndInset, plan.numberBaseline, plan.numberRoom, end = true)
                } else {
                    write(number, numbers, look.font.numbersWeight, plan.numberSize, color, plan.textStart, plan.numberBaseline, plan.textWidth, least = 0.6f)
                }
            }
            if (plan.showCaption) {
                val color = if (text.mood == Mood.OVER) status.over else scheme.onSurfaceVariant
                write(
                    text.caption, FontFamily.Default, FontWeight.Normal, plan.captionSize, color, plan.textStart, plan.captionBaseline,
                    plan.captionWidth, least = 0.85f,
                )
            }
        }

        fun moodColor(): Color = when (text.mood) {
            Mood.ON -> status.on
            Mood.OFF -> status.off
            Mood.OVER -> status.over
            Mood.PAUSED -> status.paused
        }

        /**
         * [value] with its baseline at [baseline] dp, from [x] dp from the start ([end]: ending there), at most
         * [room] dp long: first made smaller, down to [least] of its size, then cut short with "…".
         */
        fun DrawScope.write(
            value: String,
            family: FontFamily,
            weight: FontWeight,
            size: Float,
            color: Color,
            x: Float,
            baseline: Float,
            room: Float,
            end: Boolean = false,
            least: Float = 1f,
        ) {
            if (value.isBlank() || room <= 4f) return
            val roomPx = (room * d).roundToInt()
            fun style(s: Float) = TextStyle(color = color, fontSize = s.sp, fontFamily = family, fontWeight = weight, fontFeatureSettings = "tnum")
            var fontSize = size
            if (least < 1f) {
                val natural = measurer.measure(AnnotatedString(value), style(size), softWrap = false, maxLines = 1).size.width
                if (natural > roomPx) fontSize = (size * roomPx / natural * 0.98f).coerceAtLeast(size * least)
            }
            val result = measurer.measure(
                AnnotatedString(value),
                style(fontSize),
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                maxLines = 1,
                constraints = Constraints(maxWidth = roomPx),
            )
            val startPx = if (end) x * d - result.size.width else x * d
            val left = if (rtl) plan.width * d - startPx - result.size.width else startPx
            drawText(result, topLeft = Offset(left, baseline * d - result.firstBaseline))
        }

        fun DrawScope.drawThemedButton(box: Rect, label: String, putOn: Boolean) {
            val (base, onBase) = if (putOn) scheme.primary to scheme.onPrimary else status.offContainer to status.offContent
            val ink = ButtonInk(base, onBase, dark, glassy = skin.button.outline == ButtonOutline.BUBBLES)
            val g = ButtonGeometry(skin.button, decor = true, box.size)
            val labelSize = (g.h / d * 0.36f).coerceIn(14f, 17f) * look.font.scale
            val room = if (g.slot > 0f) g.body.width - g.slot * 2 else g.body.width - g.h * 0.6f
            val result = measurer.measure(
                AnnotatedString(label),
                TextStyle(color = onBase, fontSize = labelSize.sp, fontFamily = titleFamily(look), fontWeight = look.font.weight),
                overflow = TextOverflow.Ellipsis,
                softWrap = false,
                maxLines = 1,
                constraints = Constraints(maxWidth = room.roundToInt().coerceAtLeast(1)),
            )
            val textBox = Rect(g.body.center - Offset(result.size.width / 2f, result.size.height / 2f), Size(result.size.width.toFloat(), result.size.height.toFloat()))
            translate(box.left, box.top) {
                drawButton(g, ink, textBox, press = 0f, floaters = false)
                drawText(result, topLeft = textBox.topLeft)
            }
        }
    }

    private fun titleFamily(look: Look) = googleFamily(look.font.name, look.font.weight)

    private fun numbersFamily(look: Look) = googleFamily(look.font.numbers, look.font.numbersWeight)
}
