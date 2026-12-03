package app.clubfootsteps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.clubfootsteps.system.SystemSync
import app.clubfootsteps.ui.ClubfootRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { ClubfootRoot(app) }
    }

    override fun onResume() {
        super.onResume()
        // Permissions or the clock may have changed while the app was in the background.
        SystemSync.refresh(this)
    }
}
