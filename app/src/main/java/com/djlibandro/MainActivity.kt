package com.djlibandro

import android.os.Bundle
import androidx.activity.ComponentActivity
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
        if (BuildConfig.PLAYER_DIAG) {
            com.djlibandro.ui.diag.PlayerDiag.init(this)
        }
        enableEdgeToEdge()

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
}
