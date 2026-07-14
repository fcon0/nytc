package com.nytc.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nytc.app.data.InMemoryJournalRepository
import com.nytc.app.data.JournalEntry
import com.nytc.app.data.LocalGuidedProvider
import com.nytc.app.data.context.InMemoryContextRepository
import com.nytc.app.domain.session.SessionContext
import com.nytc.app.domain.session.SessionOrchestrator
import com.nytc.app.domain.session.SessionPhase
import com.nytc.app.domain.session.SessionSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class NytcUiState(
    val session: SessionSnapshot? = null,
    val activeEntry: JournalEntry? = null,
    val entries: List<JournalEntry> = emptyList(),
    val context: SessionContext = SessionContext(),
    val isWorking: Boolean = false,
    val error: String? = null,
)

class NytcViewModel(
    private val orchestrator: SessionOrchestrator = SessionOrchestrator(LocalGuidedProvider()),
    private val repository: InMemoryJournalRepository = InMemoryJournalRepository(),
    private val contextRepository: InMemoryContextRepository = InMemoryContextRepository(),
) : ViewModel() {
    private val mutableState = MutableStateFlow(NytcUiState(context = contextRepository.activeContext()))
    val state: StateFlow<NytcUiState> = mutableState.asStateFlow()

    fun importSampleContext() {
        val context = contextRepository.importSampleDay()
        mutableState.value = mutableState.value.copy(context = context, error = null)
    }

    fun startSession(localeTag: String) = launchAction {
        mutableState.value = mutableState.value.copy(
            session = orchestrator.start(localeTag, contextRepository.activeContext()),
        )
    }

    fun sendMessage(text: String) = launchAction {
        mutableState.value = mutableState.value.copy(session = orchestrator.send(text))
    }

    fun finishSession() {
        runCatching {
            val existing = mutableState.value
            if (existing.activeEntry != null && existing.session?.phase == SessionPhase.COMPLETE) return
            val snapshot = orchestrator.finish()
            val entry = repository.save(checkNotNull(snapshot.draft))
            mutableState.value = mutableState.value.copy(
                session = snapshot,
                activeEntry = entry,
                entries = repository.entries(),
                error = null,
            )
        }.onFailure { mutableState.value = mutableState.value.copy(error = it.message) }
    }

    fun openEntry(id: String) {
        mutableState.value = mutableState.value.copy(activeEntry = repository.entry(id))
    }

    fun updateDiary(body: String) {
        runCatching {
            val active = checkNotNull(mutableState.value.activeEntry)
            val updated = repository.update(active.id, body)
            mutableState.value = mutableState.value.copy(
                activeEntry = updated,
                entries = repository.entries(),
                error = null,
            )
        }.onFailure { mutableState.value = mutableState.value.copy(error = it.message) }
    }

    fun dismissError() {
        mutableState.value = mutableState.value.copy(error = null)
    }

    private fun launchAction(block: suspend () -> Unit) {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(isWorking = true, error = null)
            runCatching { block() }
                .onFailure { mutableState.value = mutableState.value.copy(error = it.message) }
            mutableState.value = mutableState.value.copy(isWorking = false)
        }
    }
}
