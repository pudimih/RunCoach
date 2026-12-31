package com.runcoach.app.ai

/**
 * Contrato independente de fornecedor para geração de texto por IA.
 *
 * Implementações não devem conter chaves de API: a credencial do fornecedor precisa ficar em um
 * servidor intermediário, nunca no aplicativo.
 */
interface AiProvider {
    suspend fun generate(request: AiRequest): AiResult
}

data class AiRequest(
    val instructions: String,
    val input: String,
)

sealed interface AiResult {
    data class Success(val text: String) : AiResult

    data class Failure(val reason: AiFailureReason) : AiResult
}

enum class AiFailureReason { OFFLINE, UNAVAILABLE, INVALID_RESPONSE }
