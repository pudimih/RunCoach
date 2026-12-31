package com.runcoach.app.presentation.coach

import org.junit.Assert.assertEquals
import org.junit.Test

class CoachViewModelTest {
    private val viewModel = CoachViewModel()

    @Test
    fun `mensagem em branco e ignorada`() {
        viewModel.send("   ")

        assertEquals(CoachUiState(), viewModel.uiState.value)
    }

    @Test
    fun `mensagem fica na conversa e informa indisponibilidade sem inventar resposta`() {
        viewModel.send(" Olá ")

        assertEquals(
            CoachUiState(
                messages = listOf(ChatMessage(MessageAuthor.USER, "Olá")),
                status = CoachStatus.UNAVAILABLE,
            ),
            viewModel.uiState.value,
        )
    }
}
