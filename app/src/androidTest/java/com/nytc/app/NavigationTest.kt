package com.nytc.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationReachesPrimaryDestinations() {
        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithContentDescription("Conversation").performClick()
        compose.onNodeWithTag("messageField").assertIsNotEnabled()
        compose.onAllNodesWithText("Prepare diary").assertCountEquals(0)
        compose.onNodeWithContentDescription("Diary").performClick()
        compose.onNodeWithText("Complete a conversation to create today's diary.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Archive").performClick()
        compose.onNodeWithText("Your diary").assertIsDisplayed()
        compose.onNodeWithContentDescription("Settings").performClick()
        compose.onNodeWithText("Settings and data").assertIsDisplayed()
    }
}
