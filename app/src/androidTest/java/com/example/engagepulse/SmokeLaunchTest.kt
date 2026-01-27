package com.example.engagepulse

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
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
    fun appLaunchesToOnboardingOrHome() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            hasTag("home_root") || hasTag("onboarding_root")
        }

        // Nav host should always be present once the app is composed.
        composeRule.onNodeWithTag("nav_host").assertExists()

        val onboardingVisible = hasTag("onboarding_root")
        val homeVisible = hasTag("home_root")
        assertTrue(onboardingVisible || homeVisible)

        if (homeVisible) {
            // Bottom nav is only expected on the main destinations.
            composeRule.onNodeWithTag("bottom_nav").assertExists()
        }
    }

    private fun hasTag(tag: String): Boolean {
        return composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    }
}
