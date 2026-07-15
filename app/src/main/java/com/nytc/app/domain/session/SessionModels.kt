package com.nytc.app.domain.session

enum class SessionPhase { RECONSTRUCT, DEEPEN, REFLECT, CONCLUDE, COMPLETE }
enum class MessageAuthor { USER, ASSISTANT }

data class ConversationMessage(
    val id: String,
    val author: MessageAuthor,
    val text: String,
    val createdAtEpochMillis: Long,
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val startLocalTime: String,
    val endLocalTime: String,
    val calendarName: String,
)

data class MovementStop(
    val id: String,
    val label: String,
    val startLocalTime: String,
    val endLocalTime: String,
)

data class MovementLeg(
    val id: String,
    val fromLabel: String,
    val toLabel: String,
    val startLocalTime: String,
    val endLocalTime: String,
    val mode: String,
)

data class SessionContext(
    val sourceLabel: String? = null,
    val importedAtLabel: String? = null,
    val calendarEvents: List<CalendarEvent> = emptyList(),
    val movementStops: List<MovementStop> = emptyList(),
    val movementLegs: List<MovementLeg> = emptyList(),
) {
    val hasClues: Boolean
        get() = calendarEvents.isNotEmpty() || movementStops.isNotEmpty() || movementLegs.isNotEmpty()

    fun openingHint(localeTag: String): String {
        val italian = localeTag.startsWith("it")
        val eventHint = calendarEvents.firstOrNull()?.let { event ->
            if (italian) "${event.title} verso le ${event.startLocalTime}" else "${event.title} around ${event.startLocalTime}"
        }
        val stopHint = movementStops.firstOrNull { it.label.lowercase() != "home" }?.let { stop ->
            if (italian) "una sosta a ${stop.label}" else "a stop at ${stop.label}"
        }
        return listOfNotNull(eventHint, stopHint).joinToString(if (italian) " e " else " and ")
    }

    fun settingsSummary(localeTag: String): String {
        val italian = localeTag.startsWith("it")
        val eventCount = calendarEvents.size
        val stopCount = movementStops.size
        val legCount = movementLegs.size
        return if (italian) {
            "Import sample attivo: $eventCount eventi calendario, $stopCount soste, $legCount spostamenti. Gli indizi restano in memoria e vanno confermati in conversazione."
        } else {
            "Sample import active: $eventCount calendar events, $stopCount stops, $legCount movements. Clues stay in memory and should be confirmed in conversation."
        }
    }
}

data class JournalDraft(val body: String, val localeTag: String)

data class SessionSnapshot(
    val sessionId: String,
    val localeTag: String,
    val phase: SessionPhase,
    val messages: List<ConversationMessage>,
    val journalMaterial: List<String>,
    val context: SessionContext = SessionContext(),
    val draft: JournalDraft? = null,
)

data class ProviderRequest(
    val sessionId: String,
    val localeTag: String,
    val phase: SessionPhase,
    val messages: List<ConversationMessage>,
    val context: SessionContext = SessionContext(),
)

data class ProviderTurn(
    val reply: String,
    val nextPhase: SessionPhase,
    val journalMaterial: String? = null,
)
