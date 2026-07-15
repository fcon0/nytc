package com.nytc.app.data

import com.nytc.app.domain.session.ConversationProvider
import com.nytc.app.domain.session.MessageAuthor
import com.nytc.app.domain.session.ProviderRequest
import com.nytc.app.domain.session.ProviderTurn
import com.nytc.app.domain.session.SessionPhase

class LocalGuidedProvider : ConversationProvider {
    override suspend fun respond(request: ProviderRequest): ProviderTurn {
        val userMessages = request.messages.filter { it.author == MessageAuthor.USER }
        val turnNumber = userMessages.size
        val italian = request.localeTag.startsWith("it")
        val latest = userMessages.last().text
        return when (turnNumber) {
            1 -> ProviderTurn(
                reply = if (italian) {
                    "Ok, ti seguo. Lo tengo per come lo racconti tu, senza trasformarlo in una morale. Quale dettaglio di quel momento ti è rimasto addosso?"
                } else {
                    "Okay, I'm with you. I'll hold it the way you're telling it, without turning it into a lesson. What detail from that moment stayed with you?"
                },
                nextPhase = SessionPhase.DEEPEN,
                journalMaterial = diaryLine(italian, turnNumber, latest),
            )
            2 -> ProviderTurn(
                reply = if (italian) {
                    "Capito. Restiamo lì un secondo, piano. Che tono aveva dentro di te: stanchezza, sollievo, nervoso, o qualcos'altro?"
                } else {
                    "Got it. Let's stay there for a second, gently. What did it feel like inside: tired, relieved, tense, or something else?"
                },
                nextPhase = SessionPhase.REFLECT,
                journalMaterial = diaryLine(italian, turnNumber, latest),
            )
            else -> ProviderTurn(
                reply = if (italian) {
                    "Mi sembra che ci sia un filo abbastanza chiaro e sono pronto a preparare il diario. Prima, c'è qualcosa che vuoi tenere leggero o non mettere troppo al centro?"
                } else {
                    "I think there's a clear enough thread now, and I'm ready to prepare the diary. Before I do, is there anything you want kept light or not made too central?"
                },
                nextPhase = SessionPhase.CONCLUDE,
                journalMaterial = diaryLine(italian, turnNumber, latest),
            )
        }
    }

    private fun diaryLine(italian: Boolean, turnNumber: Int, latest: String): String = when (turnNumber) {
        1 -> if (italian) {
            "La giornata è partita da qui: $latest."
        } else {
            "The day begins here: $latest."
        }
        2 -> if (italian) {
            "Il dettaglio rimasto più presente è stato questo: $latest."
        } else {
            "The detail that stayed present was this: $latest."
        }
        else -> if (italian) {
            "Il tono emotivo che è emerso alla fine: $latest."
        } else {
            "The emotional tone that emerged by the end: $latest."
        }
    }
}
