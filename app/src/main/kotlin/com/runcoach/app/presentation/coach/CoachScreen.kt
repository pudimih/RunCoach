package com.runcoach.app.presentation.coach

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runcoach.app.R
import com.runcoach.app.presentation.components.ContentMaxWidth
import com.runcoach.app.presentation.components.EmptyState
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenHeader
import com.runcoach.app.presentation.components.StatusChip
import com.runcoach.app.presentation.theme.RunCoachTheme
import com.runcoach.app.presentation.theme.Spacing

private val Suggestions = listOf(
    R.string.coach_suggestion_start,
    R.string.coach_suggestion_pace,
    R.string.coach_suggestion_rest,
)

@Composable
fun CoachScreen(viewModel: CoachViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CoachContent(uiState, viewModel::send)
}

@Composable
private fun CoachContent(uiState: CoachUiState, onSend: (String) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = ContentMaxWidth)) {
            ScreenHeader(
                title = stringResource(R.string.coach_title),
                modifier = Modifier.padding(
                    start = Spacing.md,
                    top = Spacing.lg,
                    end = Spacing.md,
                    bottom = Spacing.sm,
                ),
                subtitle = stringResource(R.string.coach_subtitle),
                action = { StatusChip(text = stringResource(R.string.coach_offline)) },
            )
            Conversation(
                uiState = uiState,
                onSuggestionClick = { draft = it },
                modifier = Modifier.weight(1f),
            )
            MessageInput(
                draft = draft,
                onDraftChange = { draft = it },
                canSend = draft.isNotBlank() && uiState.status != CoachStatus.RESPONDING,
                onSend = {
                    onSend(draft)
                    draft = ""
                },
            )
        }
    }
}

@Composable
private fun Conversation(
    uiState: CoachUiState,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(uiState) {
        // Mensagens seguidas do aviso de status, quando houver.
        val itemCount = uiState.messages.size + if (uiState.status == CoachStatus.IDLE) 0 else 1
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        contentPadding = PaddingValues(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        if (uiState.messages.isEmpty()) {
            item {
                EmptyState(
                    title = stringResource(R.string.coach_intro_title),
                    description = stringResource(R.string.coach_intro_description),
                    icon = R.drawable.ic_coach,
                )
            }
            items(Suggestions) { suggestion ->
                val text = stringResource(suggestion)
                RunCoachCard(onClick = { onSuggestionClick(text) }) {
                    Text(text = text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        items(uiState.messages) { MessageBubble(it) }
        when (uiState.status) {
            CoachStatus.IDLE -> Unit
            CoachStatus.RESPONDING -> item { StatusNotice(stringResource(R.string.coach_typing)) }
            CoachStatus.UNAVAILABLE -> item {
                StatusNotice(stringResource(R.string.coach_unavailable))
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val colors = MaterialTheme.colorScheme
    val isUser = message.author == MessageAuthor.USER
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 300.dp),
            shape = MaterialTheme.shapes.large,
            color = if (isUser) colors.primary else colors.surface,
            contentColor = if (isUser) colors.onPrimary else colors.onSurface,
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun StatusNotice(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.sm)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun MessageInput(
    draft: String,
    onDraftChange: (String) -> Unit,
    canSend: Boolean,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.coach_input)) },
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            maxLines = 4,
        )
        FilledIconButton(
            onClick = onSend,
            modifier = Modifier.size(52.dp),
            enabled = canSend,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_send),
                contentDescription = stringResource(R.string.coach_send),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoachConversationPreview() {
    RunCoachTheme {
        CoachContent(
            uiState = CoachUiState(
                messages = listOf(
                    ChatMessage(MessageAuthor.USER, "Mensagem do usuário"),
                    ChatMessage(MessageAuthor.COACH, "Mensagem do Coach"),
                ),
                status = CoachStatus.RESPONDING,
            ),
            onSend = {},
        )
    }
}
