package ru.bizradar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import ru.bizradar.app.ui.BizRadarApp
import ru.bizradar.app.ui.theme.BizRadarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BizRadarTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BizRadarApp()
                }
            }
        }
    }
}
