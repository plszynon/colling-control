package com.collingstudio.control

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.collingstudio.control.core.navigation.ColApp
import com.collingstudio.control.core.ui.theme.ColTheme
import com.collingstudio.control.domain.model.AppSettings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        val store = (application as ColApplication).settingsStore
        setContent {
            val settings by store.settings.collectAsStateWithLifecycle(AppSettings())
            ColTheme(settings) { ColApp() }
        }
    }
}
