package com.example.engagepulse

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SmokeLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app launches to onboarding or home`() {
        val onboardingVisible =
            composeRule
                .onAllNodesWithText("Build your daily brief")
                .fetchSemanticsNodes()
                .isNotEmpty()
        val homeVisible =
            composeRule
                .onAllNodesWithText("Daily brief")
                .fetchSemanticsNodes()
                .isNotEmpty()

        assertTrue(onboardingVisible || homeVisible)
    }
}
