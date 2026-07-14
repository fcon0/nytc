package com.nytc.app.domain.session

import java.util.UUID

class SessionOrchestrator(
    private val provider: ConversationProvider,
    private val now: () -> Long = System::currentTimeMillis,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private var current: SessionSnapshot? = null

    suspend fun start(localeTag: String, context: SessionContext = SessionContext()): SessionSnapshot {
        return SessionSnapshot(
            sessionId = newId(),
            localeTag = localeTag,
            phase = SessionPhase.RECONSTRUCT,
            messages = listOf(message(MessageAuthor.ASSISTANT, openingMessage(localeTag, context))),
            journalMaterial = emptyList(),
            context = context,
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
                context = withUser.context,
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
        val body = active.journalMaterial.joinToString(separator = "\n\n").ifBlank { fallback }
        return active.copy(
            phase = SessionPhase.COMPLETE,
            draft = JournalDraft(body = body, localeTag = active.localeTag),
        ).also { current = it }
    }

    fun snapshot(): SessionSnapshot? = current

    private fun openingMessage(localeTag: String, context: SessionContext): String {
        val italian = localeTag.startsWith("it")
        if (!context.hasClues) {
            return if (italian) {
                "Ciao. Sono qui: raccontami pure la giornata come ti viene. Da dove vuoi partire?"
            } else {
                "Hi. I'm here: tell me the day in whatever order it comes back to you. Where would you like to start?"
            }
        }
        val hint = context.openingHint(localeTag)
        return if (italian) {
            "Ciao. Ho preparato qualche indizio della giornata, tipo $hint. Li tratto come appunti da verificare, non come certezze. Da dove ti va di partire?"
        } else {
            "Hi. I pulled together a few clues from the day, like $hint. I'll treat them as notes to check with you, not facts. Where would you like to start?"
        }
    }

    private fun message(author: MessageAuthor, text: String) = ConversationMessage(
        id = newId(),
        author = author,
        text = text,
        createdAtEpochMillis = now(),
    )
}
