package com.nytc.app.domain.session

enum class SessionPhase { RECONSTRUCT, DEEPEN, REFLECT, CONCLUDE, COMPLETE }
enum class MessageAuthor { USER, ASSISTANT }

data class ConversationMessage(
    val id: String,
    val author: MessageAuthor,
    val text: String,
    val createdAtEpochMillis: Long,
)

data class JournalDraft(val body: String, val localeTag: String)

data class SessionSnapshot(
    val sessionId: String,
    val localeTag: String,
    val phase: SessionPhase,
    val messages: List<ConversationMessage>,
    val journalMaterial: List<String>,
    val draft: JournalDraft? = null,
)

data class ProviderRequest(
    val sessionId: String,
    val localeTag: String,
    val phase: SessionPhase,
    val messages: List<ConversationMessage>,
)

data class ProviderTurn(
    val reply: String,
    val nextPhase: SessionPhase,
    val journalMaterial: String? = null,
)
