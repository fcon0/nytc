package com.nytc.app.domain.session

fun interface ConversationProvider {
    suspend fun respond(request: ProviderRequest): ProviderTurn
}
