package com.nytc.app.domain.session

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionOrchestratorTest {
    private val provider = object : ConversationProvider {
        override suspend fun respond(request: ProviderRequest) = ProviderTurn(
            reply = "What mattered most?",
            nextPhase = SessionPhase.DEEPEN,
            journalMaterial = "A demanding afternoon.",
        )
    }

    @Test
    fun `start creates one assistant message in reconstruct phase`() = runTest {
        val snapshot = SessionOrchestrator(provider, now = { 10L }).start("en")
        assertEquals(SessionPhase.RECONSTRUCT, snapshot.phase)
        assertEquals(MessageAuthor.ASSISTANT, snapshot.messages.single().author)
        assertTrue(snapshot.messages.single().text.contains("Where would you like to start?"))
    }

    @Test
    fun `start includes imported context as uncertain clues`() = runTest {
        val context = SessionContext(
            calendarEvents = listOf(CalendarEvent("1", "Design review", "16:30", "17:15", "Work")),
            movementStops = listOf(MovementStop("2", "Brera", "13:05", "14:25")),
        )
        val snapshot = SessionOrchestrator(provider, now = { 10L }).start("en", context)
        assertEquals(context, snapshot.context)
        assertTrue(snapshot.messages.single().text.contains("clues"))
        assertTrue(snapshot.messages.single().text.contains("not facts"))
    }

    @Test
    fun `send appends user and provider messages and advances phase`() = runTest {
        val orchestrator = SessionOrchestrator(provider, now = { 10L })
        orchestrator.start("en")
        val snapshot = orchestrator.send("Work was intense")
        assertEquals(SessionPhase.DEEPEN, snapshot.phase)
        assertEquals(3, snapshot.messages.size)
        assertEquals("A demanding afternoon.", snapshot.journalMaterial.single())
    }

    @Test
    fun `blank messages are rejected without calling provider`() = runTest {
        val rejectingProvider = ConversationProvider { error("Provider should not be called") }
        val orchestrator = SessionOrchestrator(rejectingProvider)
        orchestrator.start("en")
        var rejected = false
        try {
            orchestrator.send("   ")
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue(rejected)
    }

    @Test
    fun `finish creates a separate editable diary draft`() = runTest {
        val orchestrator = SessionOrchestrator(provider)
        orchestrator.start("en")
        orchestrator.send("Work was intense")
        val snapshot = orchestrator.finish()
        assertEquals(SessionPhase.COMPLETE, snapshot.phase)
        assertEquals("A demanding afternoon.", snapshot.draft?.body)
    }
}
