package com.runcoach.app.presentation.running

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import com.runcoach.app.R
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.session.SessionSnapshot
import com.runcoach.app.domain.session.SessionStatus
import com.runcoach.app.domain.session.WorkoutSession
import com.runcoach.app.presentation.components.EmptyState
import com.runcoach.app.presentation.components.PrimaryButton
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenLayout
import com.runcoach.app.presentation.components.SecondaryButton
import com.runcoach.app.presentation.components.StatusChip
import com.runcoach.app.presentation.format.durationText
import com.runcoach.app.presentation.format.label
import com.runcoach.app.presentation.format.toClockText
import com.runcoach.app.presentation.theme.RunCoachTheme
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Composable
fun SessionContent(
    snapshot: SessionSnapshot,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onDone: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val session = snapshot.session
    val progress = snapshot.progress

    if (session.status == SessionStatus.COMPLETED) {
        ScreenLayout(title = session.title, onBack = onBack) {
            RunCoachCard {
                EmptyState(
                    title = stringResource(R.string.session_completed),
                    description = durationText(progress.totalElapsed),
                    icon = R.drawable.ic_check,
                    action = {
                        PrimaryButton(text = stringResource(R.string.session_done), onClick = onDone)
                    },
                )
            }
        }
        return
    }

    val isPaused = session.status == SessionStatus.PAUSED
    ScreenLayout(
        title = session.title,
        subtitle = stringResource(
            R.string.session_step,
            progress.stepIndex + 1,
            session.steps.size,
        ),
        onBack = onBack,
        action = if (isPaused) {
            { StatusChip(text = stringResource(R.string.session_paused)) }
        } else {
            null
        },
    ) {
        RunCoachCard {
            Text(
                text = stringResource(progress.step.kind.label),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = progress.stepRemaining.toClockText(),
                style = MaterialTheme.typography.displayLarge,
            )
            Text(
                text = stringResource(R.string.session_step_remaining),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SessionProgressBar(progress.stepFraction)
            Text(
                text = progress.nextStep?.let {
                    stringResource(
                        R.string.session_next,
                        "${stringResource(it.kind.label)} · ${durationText(it.duration)}",
                    )
                } ?: stringResource(R.string.session_last_step),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (isPaused) {
            PrimaryButton(
                text = stringResource(R.string.session_resume),
                onClick = onResume,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            PrimaryButton(
                text = stringResource(R.string.session_pause),
                onClick = onPause,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        CancelButton(onCancel)

        RunCoachCard {
            Text(
                text = stringResource(R.string.session_overall),
                style = MaterialTheme.typography.titleMedium,
            )
            SessionProgressBar(progress.totalFraction)
            Text(
                text = stringResource(
                    R.string.session_overall_remaining,
                    progress.totalRemaining.toClockText(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Pede confirmação: um toque acidental não pode acabar com a corrida. */
@Composable
private fun CancelButton(onCancel: () -> Unit) {
    var isConfirming by rememberSaveable { mutableStateOf(false) }
    SecondaryButton(
        text = stringResource(R.string.session_cancel),
        onClick = { isConfirming = true },
        modifier = Modifier.fillMaxWidth(),
    )
    if (!isConfirming) return

    AlertDialog(
        onDismissRequest = { isConfirming = false },
        confirmButton = {
            TextButton(
                onClick = {
                    isConfirming = false
                    onCancel()
                },
            ) {
                Text(
                    text = stringResource(R.string.session_cancel),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { isConfirming = false }) {
                Text(stringResource(R.string.session_cancel_dismiss))
            }
        },
        title = {
            Text(
                text = stringResource(R.string.session_cancel_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = { Text(stringResource(R.string.session_cancel_text)) },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

/** Decorativa para o leitor de tela: o tempo restante já aparece em texto. */
@Composable
private fun SessionProgressBar(fraction: Float) {
    LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {},
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        drawStopIndicator = {},
    )
}

@Preview(showBackground = true)
@Composable
private fun SessionContentPreview() {
    val session = WorkoutSession(
        workoutId = 0,
        title = "Título do treino",
        steps = listOf(
            WorkoutStep(StepKind.RUN, 90.seconds),
            WorkoutStep(StepKind.WALK, 2.minutes),
        ),
        status = SessionStatus.PAUSED,
        elapsedAtAnchor = 30.seconds,
        anchorMs = 0,
        bootCount = 0,
    )
    RunCoachTheme {
        SessionContent(
            snapshot = SessionSnapshot(session, session.progressAt(0)),
            onPause = {},
            onResume = {},
            onCancel = {},
            onDone = {},
        )
    }
}
