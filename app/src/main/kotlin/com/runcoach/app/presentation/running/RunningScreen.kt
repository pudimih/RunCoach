package com.runcoach.app.presentation.running

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runcoach.app.R
import com.runcoach.app.domain.model.StepKind
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.presentation.components.EmptyState
import com.runcoach.app.presentation.components.LoadingIndicator
import com.runcoach.app.presentation.components.MetricCard
import com.runcoach.app.presentation.components.PrimaryButton
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenLayout
import com.runcoach.app.presentation.components.SecondaryButton
import com.runcoach.app.presentation.components.SectionHeader
import com.runcoach.app.presentation.components.WorkoutHighlightCard
import com.runcoach.app.presentation.format.durationText
import com.runcoach.app.presentation.format.label
import com.runcoach.app.presentation.format.relativeDateText
import com.runcoach.app.presentation.theme.RunCoachTheme
import com.runcoach.app.presentation.theme.Spacing

@Composable
fun RunningScreen(
    viewModel: RunningViewModel,
    onOpenPlan: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    when (val state = uiState) {
        is RunningUiState.Session -> SessionContent(
            snapshot = state.snapshot,
            onPause = viewModel::pause,
            onResume = viewModel::resume,
            onCancel = viewModel::cancel,
            onDone = viewModel::dismissCompleted,
            onBack = onBack,
        )
        else -> RunningContent(
            uiState = state,
            onStart = rememberStartWithNotifications(viewModel::start),
            onOpenPlan = onOpenPlan,
            onBack = onBack,
        )
    }
}

/**
 * Pede a permissão de notificações no primeiro início (Android 13+). O treino começa mesmo se ela
 * for negada: o serviço continua funcionando, só sem a notificação visível.
 */
@Composable
private fun rememberStartWithNotifications(onStart: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(RequestPermission()) { onStart() }
    return {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) launcher.launch(Manifest.permission.POST_NOTIFICATIONS) else onStart()
    }
}

@Composable
private fun RunningContent(
    uiState: RunningUiState,
    onStart: () -> Unit,
    onOpenPlan: () -> Unit,
    onBack: (() -> Unit)?,
) {
    ScreenLayout(
        title = stringResource(R.string.running_title),
        subtitle = (uiState as? RunningUiState.Ready)?.let {
            relativeDateText(it.workout.scheduledDate, it.today)
        },
        onBack = onBack,
    ) {
        when (uiState) {
            RunningUiState.Loading -> LoadingIndicator()
            RunningUiState.Empty -> RunCoachCard {
                EmptyState(
                    title = stringResource(R.string.running_empty_title),
                    description = stringResource(R.string.running_empty_description),
                    icon = R.drawable.ic_running,
                    action = {
                        SecondaryButton(
                            text = stringResource(R.string.open_plan),
                            onClick = onOpenPlan,
                        )
                    },
                )
            }
            is RunningUiState.Ready -> WorkoutPreparation(uiState.workout, onStart)
            is RunningUiState.Session -> Unit
        }
    }
}

@Composable
private fun WorkoutPreparation(workout: Workout, onStart: () -> Unit) {
    WorkoutHighlightCard(workout)

    if (workout.isPending) {
        PrimaryButton(
            text = stringResource(R.string.running_start),
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            enabled = workout.steps.isNotEmpty(),
        )
    }

    if (workout.steps.isNotEmpty()) {
        MetricCard(
            label = stringResource(R.string.running_duration),
            value = durationText(workout.plannedDuration),
        )
    }
    if (workout.intervalCount > 0) {
        MetricCard(
            label = stringResource(R.string.running_intervals),
            value = workout.intervalCount.toString(),
        )
    }

    SectionHeader(title = stringResource(R.string.running_steps))
    RunCoachCard {
        if (workout.steps.isEmpty()) {
            Text(
                text = stringResource(R.string.running_steps_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        workout.steps.forEachIndexed { index, step ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            StepRow(step)
        }
    }
}

@Composable
private fun StepRow(step: WorkoutStep) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xs)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(10.dp),
            shape = CircleShape,
            color = if (step.kind == StepKind.RUN) colors.primary else colors.outlineVariant,
        ) {}
        Text(
            text = stringResource(step.kind.label),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = durationText(step.duration),
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RunningEmptyPreview() {
    RunCoachTheme { RunningContent(RunningUiState.Empty, onStart = {}, onOpenPlan = {}, onBack = null) }
}
