package app.clubfootsteps.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Bundle
import android.util.SizeF
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import app.clubfootsteps.R
import app.clubfootsteps.data.AppSettings
import app.clubfootsteps.data.ColorPalette
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The themed widget's views come out of their layouts and RemoteViews as a launcher would make them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class WidgetViewsTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun dayAndNightPicturesSwapAtNight() {
        for (night in listOf(false, true)) {
            RuntimeEnvironment.setQualifiers(if (night) "night" else "notnight")
            for (layout in listOf(R.layout.widget_themed, R.layout.widget_preview_themed)) {
                val root = LayoutInflater.from(context).inflate(layout, FrameLayout(context), false)
                assertEquals(if (night) View.GONE else View.VISIBLE, root.findViewById<View>(R.id.widget_art).visibility)
                assertEquals(if (night) View.VISIBLE else View.GONE, root.findViewById<View>(R.id.widget_art_night).visibility)
            }
        }
    }

    @Test
    fun themedWidgetAppliesAtEverySize() {
        val art = WidgetArt(context)
        val off = WidgetText("Bez dlah", Mood.OFF, null, System.currentTimeMillis() - 3_600_000L, "nasadit do 11:35", "Nasadit" to true)
        val on = WidgetText("S dlahami", Mood.ON, "5 h 21 min", null, "ještě může být bez dlah", "Sundat" to false)
        val rest = WidgetText("S dlahami", Mood.ON, null, null, "odpočet zase od 7:00", null)
        val sizes = arrayListOf(SizeF(180f, 200f), SizeF(350f, 260f), SizeF(180f, 110f), SizeF(300f, 70f))
        val options = Bundle().apply { putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, sizes) }
        for (palette in listOf(ColorPalette.FOREST, ColorPalette.GRAPHITE, ColorPalette.ZIGZAG)) {
            for (text in listOf(off, on, rest)) {
                val views = BraceWidget.themed(context, art, options, text, AppSettings(palette = palette))
                for (size in sizes) {
                    val root = views.apply(context, FrameLayout(context))
                    // The clock shows only while the braces are off, the button only where there is room.
                    val counting = listOf(R.id.widget_chrono, R.id.widget_chrono_end).count { root.findViewById<View>(it).visibility == View.VISIBLE }
                    assertEquals("$palette $size", if (text.countFrom != null) 1 else 0, counting)
                    assertEquals(View.VISIBLE, root.findViewById<View>(R.id.widget_art).visibility)
                }
            }
        }
    }
}
