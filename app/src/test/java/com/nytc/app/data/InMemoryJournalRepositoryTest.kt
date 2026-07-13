package com.nytc.app.data

import com.nytc.app.domain.session.JournalDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryJournalRepositoryTest {
    @Test
    fun `saved drafts can be edited without changing their id`() {
        val repository = InMemoryJournalRepository(now = { 42L }, newId = { "entry-1" })
        val saved = repository.save(JournalDraft("First", "en"))
        repository.update(saved.id, "Revised")
        assertEquals("entry-1", repository.entries().single().id)
        assertEquals("Revised", repository.entries().single().body)
    }
}
