package com.sirdeku.mikasa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sirdeku.mikasa.ui.MikasaRoot
import com.sirdeku.mikasa.ui.theme.MikasaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MikasaTheme {
                MikasaRoot()
            }
        }
    }
}
