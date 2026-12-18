package com.djlibandro

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.djlibandro.share.ShareImporter
import com.djlibandro.share.ShareIntentParser
import kotlinx.coroutines.launch
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val app = application as? DjLibAndroApplication
        app?.container?.audioPreviewPlayer?.ensureSession()

        // Only the first delivery: a rotation recreates the activity with the same intent.
        if (savedInstanceState == null) handleShare(intent)

        setContent {
            DjlibandroTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgBlack
                ) {
                    MainNavigation()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    /** "Share > djlibandro" from SoundCloud, a browser or a file manager (R1 saran H1). */
    private fun handleShare(intent: Intent?) {
        val item = ShareIntentParser.parse(intent) ?: return
        val repo = (application as? DjLibAndroApplication)?.container?.localLibraryRepository ?: return
        lifecycleScope.launch {
            val msg = runCatching { ShareImporter(repo).import(item, contentResolver) }
                .getOrElse { it.message ?: "Could not save what was shared" }
            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (keyCode == android.view.KeyEvent.KEYCODE_MEDIA_NEXT) {
            val app = application as? DjLibAndroApplication
            app?.container?.audioPreviewPlayer?.playNext()
            return true
        }
        if (keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS) {
            val app = application as? DjLibAndroApplication
            app?.container?.audioPreviewPlayer?.playPrevious()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
