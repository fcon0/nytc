package com.nytc.app.data

import com.nytc.app.domain.session.ConversationMessage
import com.nytc.app.domain.session.MessageAuthor
import com.nytc.app.domain.session.ProviderRequest
import com.nytc.app.domain.session.SessionPhase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalGuidedProviderTest {
    @Test
    fun `first Italian turn acknowledges before asking about a detail`() = runTest {
        val turn = LocalGuidedProvider().respond(request("it", 1, SessionPhase.RECONSTRUCT))
        assertTrue(turn.reply.contains("ti seguo"))
        assertTrue(turn.reply.contains("dettaglio"))
        assertEquals(SessionPhase.DEEPEN, turn.nextPhase)
        assertTrue(turn.journalMaterial!!.contains("message 1"))
    }

    @Test
    fun `third English turn offers to prepare the diary without ending abruptly`() = runTest {
        val turn = LocalGuidedProvider().respond(request("en", 3, SessionPhase.REFLECT))
        assertTrue(turn.reply.contains("ready", ignoreCase = true))
        assertTrue(turn.reply.contains("kept light", ignoreCase = true))
        assertEquals(SessionPhase.CONCLUDE, turn.nextPhase)
        assertTrue(turn.journalMaterial!!.contains("message 3"))
    }

    private fun request(locale: String, userMessages: Int, phase: SessionPhase): ProviderRequest {
        val messages = (1..userMessages).map {
            ConversationMessage("$it", MessageAuthor.USER, "message $it", it.toLong())
        }
        return ProviderRequest("session", locale, phase, messages)
    }
}
