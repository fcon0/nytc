package com.nytc.app.data

import com.nytc.app.domain.session.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalGuidedProviderTest {
    @Test
    fun `first Italian turn asks about a meaningful moment`() = runTest {
        val turn = LocalGuidedProvider().respond(request("it", 1, SessionPhase.RECONSTRUCT))
        assertTrue(turn.reply.contains("momento"))
        assertEquals(SessionPhase.DEEPEN, turn.nextPhase)
        assertEquals("message 1", turn.journalMaterial)
    }

    @Test
    fun `third English turn offers to prepare the diary`() = runTest {
        val turn = LocalGuidedProvider().respond(request("en", 3, SessionPhase.REFLECT))
        assertTrue(turn.reply.contains("ready", ignoreCase = true))
        assertEquals(SessionPhase.CONCLUDE, turn.nextPhase)
        assertEquals("message 3", turn.journalMaterial)
    }

    private fun request(locale: String, userMessages: Int, phase: SessionPhase): ProviderRequest {
        val messages = (1..userMessages).map {
            ConversationMessage("$it", MessageAuthor.USER, "message $it", it.toLong())
        }
        return ProviderRequest("session", locale, phase, messages)
    }
}
