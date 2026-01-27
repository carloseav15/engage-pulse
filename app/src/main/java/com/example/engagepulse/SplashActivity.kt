package com.example.engagepulse

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.example.engagepulse.ui.system.foundations.SpacingTokens
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpText
import com.example.engagepulse.ui.theme.EngagePulseTheme
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_EngagePulse)
        super.onCreate(savedInstanceState)
        setContent {
            EngagePulseTheme {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(colorResource(id = R.color.splash_background)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(SpacingTokens.homePagePadding),
                    ) {
                        EpText(
                            text = "EngagePulse",
                            style = TypeTokens.displaySmall,
                            color = Color.White,
                        )
                    }
                }
                LaunchedEffect(Unit) {
                    delay(500)
                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
                    finish()
                }
            }
        }
    }
}
