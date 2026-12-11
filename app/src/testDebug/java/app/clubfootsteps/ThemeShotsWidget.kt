package app.clubfootsteps

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.test.core.app.ApplicationProvider
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.ui.theme.colorSchemeOf
import app.clubfootsteps.widget.Mood
import app.clubfootsteps.widget.WidgetArt
import app.clubfootsteps.widget.WidgetText
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Not a test: draws the themed widget (WidgetArt) into app/build/themeShots, like ThemeShots: at a few sizes
 * (the home screen's 2×2, the lock screen's, low, one row) with the braces off and on, the live countdown
 * drawn where the Chronometer would be. -PthemeShots="themes|sizes|modes", sizes e.g. "180x200,350x260".
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "cs-w411dp-h891dp-xhdpi")
class ThemeShotsWidget {
    @Test
    fun drawWidgets() {
        val parts = (System.getProperty("themeShots") ?: "").split("|")
        fun part(i: Int) = parts.getOrNull(i).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val themes = part(0).map { ColorPalette.valueOf(it) }.ifEmpty { ColorPalette.entries }
        val sizes = part(1).map { it.split("x").let { (w, h) -> w.toFloat() to h.toFloat() } }
            .ifEmpty { listOf(180f to 200f, 350f to 260f, 180f to 110f, 300f to 70f) }
        val modes = part(2).map { it == "dark" }.ifEmpty { listOf(false) }
        val rtl = part(3).contains("rtl")
        val plain = part(3).contains("plain")
        val out = File("build/themeShots").apply { mkdirs() }
        val context = ApplicationProvider.getApplicationContext<ClubfootApplication>()
        val art = WidgetArt(context)
        val off = WidgetText("Bez dlah", Mood.OFF, null, System.currentTimeMillis() - 5_099_000L, "nasadit do 11:35", "Nasadit" to true)
        val on = WidgetText("Ema má dlahy", Mood.ON, "5 h 21 min", null, "ještě může být bez dlah", "Sundat" to false)
        val d = 2f
        for (dark in modes) for (theme in themes) {
            val tiles = mutableListOf<Bitmap>()
            for ((w, h) in sizes) for (text in listOf(off, on)) {
                val plan = art.plan(w, h, text, theme, plain)
                val bitmap = art.draw(plan, text, theme, dark, d, rtl).copy(Bitmap.Config.ARGB_8888, true)
                if (text.countFrom != null) {
                    // Where the Chronometer goes, as BraceWidget puts it.
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                        textSize = plan.numberSize * d
                        color = colorSchemeOf(theme, dark).secondary.toArgb()
                        fontFeatureSettings = "tnum"
                    }
                    val value = "1:24:59"
                    val start = if (plan.numberAtEnd) (plan.width - plan.numberEndInset) * d - paint.measureText(value) else plan.textStart * d
                    val x = if (rtl) plan.width * d - start - paint.measureText(value) else start
                    Canvas(bitmap).drawText(value, x, plan.numberBaseline * d, paint)
                }
                tiles += bitmap
            }
            // All of a theme's widgets side by side on a grey ground, like a home screen.
            val gap = 16
            val width = tiles.chunked(2).sumOf { (a, b) -> a.width + b.width + gap * 2 } + gap
            val height = tiles.maxOf { it.height } + gap * 2
            val sheet = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(sheet)
            canvas.drawColor(if (dark) 0xFF202124.toInt() else 0xFF8A9BA8.toInt())
            var x = gap
            for (tile in tiles) {
                canvas.drawBitmap(tile, x.toFloat(), gap.toFloat(), null)
                x += tile.width + gap
            }
            File(out, "${theme.name.lowercase()}-widget-${if (dark) "dark" else "light"}${if (rtl) "-rtl" else ""}${if (plain) "-plain" else ""}.png").outputStream().use {
                sheet.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
