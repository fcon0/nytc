package com.nytc.app.domain.session

import java.util.UUID

class SessionOrchestrator(
    private val provider: ConversationProvider,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private var current: SessionSnapshot? = null

    suspend fun start(localeTag: String): SessionSnapshot {
        val greeting = if (localeTag.startsWith("it"))
            "Com'e andata la tua giornata?"
        else
            "How did your day go?"
        return SessionSnapshot(
            sessionId = newId(),
            localeTag = localeTag,
            phase = SessionPhase.RECONSTRUCT,
            messages = listOf(message(MessageAuthor.ASSISTANT, greeting)),
            journalMaterial = emptyList(),
        ).also { current = it }
    }

    suspend fun send(text: String): SessionSnapshot {
        require(text.isNotBlank()) { "Message must not be blank" }
        val active = checkNotNull(current) { "Session has not started" }
        check(active.phase != SessionPhase.COMPLETE) { "Session is complete" }
        val withUser = active.copy(
            messages = active.messages + message(MessageAuthor.USER, text.trim()),
        )
        val turn = provider.respond(
            ProviderRequest(
                sessionId = withUser.sessionId,
                localeTag = withUser.localeTag,
                phase = withUser.phase,
                messages = withUser.messages,
            ),
        )
        return withUser.copy(
            phase = turn.nextPhase,
            messages = withUser.messages + message(MessageAuthor.ASSISTANT, turn.reply),
            journalMaterial = withUser.journalMaterial + listOfNotNull(turn.journalMaterial),
        ).also { current = it }
    }

    fun finish(): SessionSnapshot {
        val active = checkNotNull(current) { "Session has not started" }
        val fallback = active.messages
            .filter { it.author == MessageAuthor.USER }
            .joinToString(" ") { it.text }
        val body = active.journalMaterial.joinToString(" ").ifBlank { fallback }
        return active.copy(
            phase = SessionPhase.COMPLETE,
            draft = JournalDraft(body = body, localeTag = active.localeTag),
        ).also { current = it }
    }

    fun snapshot(): SessionSnapshot? = current

    private fun message(author: MessageAuthor, text: String) = ConversationMessage(
        id = newId(),
        author = author,
        text = text,
        createdAtEpochMillis = now(),
    )
}
