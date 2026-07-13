package com.nytc.app.data

import com.nytc.app.domain.session.ConversationProvider
import com.nytc.app.domain.session.MessageAuthor
import com.nytc.app.domain.session.ProviderRequest
import com.nytc.app.domain.session.ProviderTurn
import com.nytc.app.domain.session.SessionPhase

class LocalGuidedProvider : ConversationProvider {
    override suspend fun respond(request: ProviderRequest): ProviderTurn {
        val userMessages = request.messages.count { it.author == MessageAuthor.USER }
        val italian = request.localeTag.startsWith("it")
        val latest = request.messages.last { it.author == MessageAuthor.USER }.text
        return when (userMessages) {
            1 -> ProviderTurn(
                reply = if (italian)
                    "Quale momento di questa giornata ti è rimasto più impresso?"
                else
                    "Which moment from today stayed with you most?",
                nextPhase = SessionPhase.DEEPEN,
                journalMaterial = latest,
            )
            2 -> ProviderTurn(
                reply = if (italian)
                    "Che cosa hai provato in quel momento?"
                else
                    "What did you feel in that moment?",
                nextPhase = SessionPhase.REFLECT,
                journalMaterial = latest,
            )
            else -> ProviderTurn(
                reply = if (italian)
                    "Mi sembra di avere abbastanza per il diario. Vuoi prepararlo ora?"
                else
                    "I think we're ready to prepare your diary. Shall we do that now?",
                nextPhase = SessionPhase.CONCLUDE,
                journalMaterial = latest,
            )
        }
    }
}
