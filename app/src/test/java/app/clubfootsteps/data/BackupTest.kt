package app.clubfootsteps.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** On Robolectric for the real org.json. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupTest {

    @Test
    fun theLookComesBackFromABackup() {
        val saved = AppSettings(
            childName = "Ema",
            theme = ThemeMode.DARK,
            palette = ColorPalette.CHRISTMAS,
            plainControls = true,
            widgetTextOn = "nosí",
            widgetTextOff = "bez",
        )
        val json = Backup.toJson(TrackerData(emptyList(), emptyList()), saved)
        val restored = Backup.fromJson(json, AppSettings()).settings
        assertEquals(saved.copy(onboardingDone = true), restored)
    }

    @Test
    fun anOlderBackupKeepsTheLookInUse() {
        val older = """{"format":"${formatOf()}","version":1,"settings":{"palette":"OCEAN"}}"""
        val restored = Backup.fromJson(older, AppSettings(plainControls = true)).settings
        assertEquals(ColorPalette.OCEAN, restored.palette)
        assertEquals(true, restored.plainControls)
    }

    private fun formatOf(): String =
        org.json.JSONObject(Backup.toJson(TrackerData(emptyList(), emptyList()), AppSettings())).getString("format")
}
