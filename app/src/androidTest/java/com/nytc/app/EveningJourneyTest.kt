package com.nytc.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test

class EveningJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun conversationCreatesEditableDiary() {
        compose.onNodeWithText("Start conversation").performClick()
        listOf("Work was intense", "The afternoon meeting", "I felt proud").forEach { answer ->
            compose.onNodeWithText("Message").performTextInput(answer)
            compose.onNodeWithContentDescription("Send").performClick()
            compose.waitForIdle()
        }
        compose.onNodeWithText("Prepare diary").performClick()
        compose.onNodeWithText("Diary text").assertIsDisplayed().performTextReplacement("A demanding but satisfying afternoon.")
        compose.onNodeWithTag("nav_ARCHIVE").performClick()
        compose.onNodeWithText("A demanding but satisfying afternoon.").assertIsDisplayed()
    }
}
