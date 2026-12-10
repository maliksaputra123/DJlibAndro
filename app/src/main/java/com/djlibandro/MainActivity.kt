package com.djlibandro

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.djlibandro.ui.theme.BgBlack
import com.djlibandro.ui.theme.DjlibandroTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val app = application as? DjLibAndroApplication
        app?.container?.audioPreviewPlayer?.ensureSession()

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
