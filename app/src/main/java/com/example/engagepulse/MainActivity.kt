package com.example.engagepulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.engagepulse.ui.EngagePulseApp
import com.example.engagepulse.ui.theme.EngagePulseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_EngagePulse)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EngagePulseTheme { EngagePulseApp() }
        }
    }
}
