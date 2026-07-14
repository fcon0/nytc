package com.nytc.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.nytc.app.data.InMemoryJournalRepository
import com.nytc.app.domain.session.ConversationProvider
import com.nytc.app.domain.session.SessionOrchestrator
import com.nytc.app.ui.NytcApp
import com.nytc.app.ui.NytcViewModel
import com.nytc.app.ui.theme.NytcTheme
import org.junit.Rule
import org.junit.Test

class ErrorPresentationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun providerFailureAppearsInSnackbar() {
        val provider = ConversationProvider { error("Provider unavailable") }
        val viewModel = NytcViewModel(
            orchestrator = SessionOrchestrator(provider),
            repository = InMemoryJournalRepository(),
        )
        compose.setContent { NytcTheme { NytcApp(viewModel) } }
        compose.onNodeWithText("Start conversation").performClick()
        compose.waitUntil { compose.onAllNodesWithText("Message").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("messageField").performTextInput("A long day")
        compose.onNodeWithContentDescription("Send").performClick()
        compose.waitUntil { compose.onAllNodesWithText("Provider unavailable").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Provider unavailable").assertIsDisplayed()
    }
}
