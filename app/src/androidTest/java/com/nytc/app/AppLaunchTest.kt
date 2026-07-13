package com.nytc.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class AppLaunchTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchesOnToday() {
        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithText("Start conversation").assertIsDisplayed()
    }
}
