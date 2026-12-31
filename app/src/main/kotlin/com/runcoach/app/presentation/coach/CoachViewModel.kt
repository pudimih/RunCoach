package com.runcoach.app.presentation.coach

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class MessageAuthor { USER, COACH }

data class ChatMessage(val author: MessageAuthor, val text: String)

enum class CoachStatus { IDLE, RESPONDING, UNAVAILABLE }

data class CoachUiState(
    val messages: List<ChatMessage> = emptyList(),
    val status: CoachStatus = CoachStatus.IDLE,
)

/**
 * Conversa mantida só em memória. Enquanto não houver um AiProvider, toda mensagem termina em
 * [CoachStatus.UNAVAILABLE]; nenhuma resposta é simulada.
 */
class CoachViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CoachUiState())
    val uiState: StateFlow<CoachUiState> = _uiState.asStateFlow()

    fun send(text: String) {
        val message = text.trim()
        if (message.isEmpty()) return
        _uiState.update {
            CoachUiState(
                messages = it.messages + ChatMessage(MessageAuthor.USER, message),
                status = CoachStatus.UNAVAILABLE,
            )
        }
    }
}
