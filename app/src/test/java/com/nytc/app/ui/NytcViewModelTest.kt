package com.nytc.app.ui

import com.nytc.app.data.InMemoryJournalRepository
import com.nytc.app.data.LocalGuidedProvider
import com.nytc.app.domain.session.ConversationProvider
import com.nytc.app.domain.session.SessionOrchestrator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NytcViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `conversation produces an editable archive entry`() = runTest(dispatcher) {
        val repository = InMemoryJournalRepository(newId = { "entry" })
        val viewModel = NytcViewModel(
            orchestrator = SessionOrchestrator(LocalGuidedProvider()),
            repository = repository,
        )
        viewModel.startSession("it")
        advanceUntilIdle()
        viewModel.sendMessage("Ho lavorato molto")
        advanceUntilIdle()
        viewModel.sendMessage("La riunione del pomeriggio")
        advanceUntilIdle()
        viewModel.sendMessage("Ero soddisfatto")
        advanceUntilIdle()
        viewModel.finishSession()
        viewModel.updateDiary("Un pomeriggio impegnativo ma soddisfacente.")
        assertEquals("Un pomeriggio impegnativo ma soddisfacente.", viewModel.state.value.entries.single().body)
    }

    @Test
    fun `finishing an already completed session does not duplicate the archive entry`() = runTest(dispatcher) {
        var nextId = 0
        val repository = InMemoryJournalRepository(newId = { "entry-${++nextId}" })
        val viewModel = NytcViewModel(
            orchestrator = SessionOrchestrator(LocalGuidedProvider()),
            repository = repository,
        )
        viewModel.startSession("en")
        advanceUntilIdle()
        viewModel.sendMessage("Work was intense")
        advanceUntilIdle()
        viewModel.finishSession()
        viewModel.finishSession()
        assertEquals(1, viewModel.state.value.entries.size)
        assertEquals("entry-1", viewModel.state.value.entries.single().id)
    }

    @Test
    fun `sample context import is used when starting a session`() = runTest(dispatcher) {
        val viewModel = NytcViewModel()
        viewModel.importSampleContext()
        viewModel.startSession("en")
        advanceUntilIdle()
        val state = viewModel.state.value
        assertEquals(3, state.context.calendarEvents.size)
        assertEquals(4, state.session?.context?.movementStops?.size)
        assertEquals(true, state.session?.messages?.single()?.text?.contains("clues"))
    }

    @Test
    fun `provider errors can be consumed after presentation`() = runTest(dispatcher) {
        val provider = ConversationProvider { error("Provider unavailable") }
        val viewModel = NytcViewModel(
            orchestrator = SessionOrchestrator(provider),
            repository = InMemoryJournalRepository(),
        )
        viewModel.startSession("en")
        advanceUntilIdle()
        viewModel.sendMessage("A long day")
        advanceUntilIdle()
        assertEquals("Provider unavailable", viewModel.state.value.error)
        viewModel.dismissError()
        assertNull(viewModel.state.value.error)
    }
}
