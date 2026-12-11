package app.clubfootsteps

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import app.clubfootsteps.data.ColorPalette
import app.clubfootsteps.data.ThemeMode
import app.clubfootsteps.debug.DemoDataReceiver
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Not a test: draws the app in every theme into app/build/themeShots, to look at the themes without a phone.
 * Runs only with -PthemeShots (see app/build.gradle.kts), whose value picks what to draw:
 * "themes|screens|modes|plain", each a comma-separated list, e.g. "OCEAN,BUBBLES|today,settings|light".
 * Empty parts mean all themes, the Today screen and both light and dark; "plain" at the end draws the
 * ordinary buttons and frames.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "cs-w411dp-h891dp-xhdpi")
class ThemeShots {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun drawEveryTheme() {
        val parts = (System.getProperty("themeShots") ?: "").split("|")
        fun part(i: Int) = parts.getOrNull(i).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val themes = part(0).map { ColorPalette.valueOf(it) }.ifEmpty { ColorPalette.entries }
        val screens = part(1).ifEmpty { listOf("today") }
        val modes = part(2).map { ThemeMode.valueOf(it.uppercase()) }.ifEmpty { listOf(ThemeMode.LIGHT, ThemeMode.DARK) }
        val plain = part(3).contains("plain")
        val out = File("build/themeShots").apply { mkdirs() }

        val app = ApplicationProvider.getApplicationContext<ClubfootApplication>()
        DemoDataReceiver().onReceive(app, Intent().putExtra("name", "Ema").putExtra("offAgoMinutes", 35))
        ActivityScenario.launch(MainActivity::class.java).use {
            for (screen in screens) {
                // Out of the day's detail first, back to the tabs.
                val back = compose.onAllNodesWithContentDescription("Zpět")
                if (back.fetchSemanticsNodes().isNotEmpty()) back.onFirst().performClick()
                when (screen) {
                    "history" -> compose.onNodeWithText("Historie").performClick()
                    "settings" -> compose.onNodeWithText("Nastavení").performClick()
                    // Yesterday's detail, from the history.
                    "day" -> {
                        compose.onNodeWithText("Historie").performClick()
                        compose.onNodeWithText("Včera").performClick()
                    }
                    // The first screen of a new install (last: the tabs are gone after it).
                    "onboarding" -> app.settings.update { it.copy(onboardingDone = false) }
                    // "Forgot to switch?", a dialog over the day (last: it stays open).
                    "forgot" -> {
                        compose.onNodeWithText("Dnes").performClick()
                        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Zapomněli jste přepnout?"))
                        compose.onNodeWithText("Zapomněli jste přepnout?").performClick()
                    }
                    // The gallery of themes, a dialog over the settings (last: it stays open).
                    "gallery" -> {
                        compose.onNodeWithText("Nastavení").performClick()
                        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Motiv"))
                        compose.onNodeWithText("Motiv").performClick()
                    }
                    else -> compose.onNodeWithText("Dnes").performClick()
                }
                for (mode in modes) {
                    for (theme in themes) {
                        app.settings.update { it.copy(palette = theme, theme = mode, plainControls = plain) }
                        compose.waitForIdle()
                        // A dialog (the gallery) if one is open, else the screen.
                        val dialog = compose.onAllNodes(isDialog())
                        val node = if (dialog.fetchSemanticsNodes().isNotEmpty()) dialog.onFirst() else compose.onAllNodes(isRoot()).onFirst()
                        val bitmap = node.captureToImage().asAndroidBitmap()
                        File(out, "${theme.name.lowercase()}-$screen-${mode.name.lowercase()}${if (plain) "-plain" else ""}.png").outputStream().use {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                        }
                    }
                }
            }
        }
    }
}
