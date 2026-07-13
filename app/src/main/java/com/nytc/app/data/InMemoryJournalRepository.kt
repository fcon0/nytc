package com.nytc.app.data

import com.nytc.app.domain.session.JournalDraft
import java.util.UUID

data class JournalEntry(
    val id: String,
    val body: String,
    val localeTag: String,
    val updatedAtEpochMillis: Long,
)

class InMemoryJournalRepository(
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val stored = linkedMapOf<String, JournalEntry>()

    fun save(draft: JournalDraft): JournalEntry = JournalEntry(
        id = newId(),
        body = draft.body,
        localeTag = draft.localeTag,
        updatedAtEpochMillis = now(),
    ).also { stored[it.id] = it }

    fun update(id: String, body: String): JournalEntry {
        val current = checkNotNull(stored[id]) { "Unknown journal entry: $id" }
        return current.copy(body = body, updatedAtEpochMillis = now())
            .also { stored[id] = it }
    }

    fun entry(id: String): JournalEntry? = stored[id]

    fun entries(): List<JournalEntry> = stored.values.sortedByDescending { it.updatedAtEpochMillis }
}
