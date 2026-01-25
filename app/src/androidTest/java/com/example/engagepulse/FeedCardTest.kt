package com.example.engagepulse

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.ui.components.FeedCard
import com.example.engagepulse.ui.theme.EngagePulseTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedCardTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `shows saved and read chips when item is marked`() {
        val item =
            ContentItem(
                id = "id1",
                title = "Test Title",
                body = "Body",
                source = "Source",
                section = "science",
                author = "Author",
                publishedAt = "Jan 1, 2026",
                imageUrl = "https://example.com/1.jpg",
                linkUrl = "https://example.com/1",
                isFavorite = true,
                isRead = true,
                lastReadAt = 0L,
            )

        composeRule.setContent {
            EngagePulseTheme {
                FeedCard(
                    item = item,
                    variant = Variant.A,
                    onRead = {},
                    onToggleFavorite = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Read").assertIsDisplayed()
        composeRule.onNodeWithText("Saved").assertIsDisplayed()
    }

    @Test
    fun `variant B uses like label`() {
        val item =
            ContentItem(
                id = "id2",
                title = "Test Title",
                body = "Body",
                source = "Source",
                section = "science",
                author = "Author",
                publishedAt = "Jan 1, 2026",
                imageUrl = "https://example.com/1.jpg",
                linkUrl = "https://example.com/1",
                isFavorite = false,
            )

        composeRule.setContent {
            EngagePulseTheme {
                FeedCard(
                    item = item,
                    variant = Variant.B,
                    onRead = {},
                    onToggleFavorite = { _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Like").assertIsDisplayed()
    }
}
