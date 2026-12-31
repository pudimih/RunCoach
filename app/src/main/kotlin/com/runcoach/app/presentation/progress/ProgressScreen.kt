package com.runcoach.app.presentation.progress

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runcoach.app.R
import com.runcoach.app.presentation.components.EmptyState
import com.runcoach.app.presentation.components.LoadingIndicator
import com.runcoach.app.presentation.components.MetricCard
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenLayout
import com.runcoach.app.presentation.components.SectionHeader
import com.runcoach.app.presentation.components.WeekStrip
import com.runcoach.app.presentation.components.WorkoutListCard
import com.runcoach.app.presentation.components.workoutMetadata
import com.runcoach.app.presentation.format.durationText
import com.runcoach.app.presentation.format.relativeDateText
import com.runcoach.app.presentation.theme.RunCoachTheme

@Composable
fun ProgressScreen(viewModel: ProgressViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProgressContent(uiState)
}

@Composable
private fun ProgressContent(uiState: ProgressUiState) {
    ScreenLayout(title = stringResource(R.string.progress_title)) {
        when (uiState) {
            ProgressUiState.Loading -> LoadingIndicator()
            ProgressUiState.Empty -> RunCoachCard {
                EmptyState(
                    title = stringResource(R.string.progress_empty_title),
                    description = stringResource(R.string.progress_empty_description),
                    icon = R.drawable.ic_progress,
                )
            }
            is ProgressUiState.Ready -> ProgressDetails(uiState)
        }
    }
}

@Composable
private fun ProgressDetails(state: ProgressUiState.Ready) {
    val currentWeek = state.weeks.last()

    MetricCard(
        label = stringResource(R.string.progress_total_duration),
        value = durationText(state.totalDuration),
    )
    MetricCard(
        label = stringResource(R.string.progress_total_workouts),
        value = state.completedCount.toString(),
    )
    Text(
        text = stringResource(R.string.progress_duration_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    SectionHeader(title = stringResource(R.string.progress_frequency))
    RunCoachCard {
        Text(
            text = pluralStringResource(
                R.plurals.progress_active_days,
                currentWeek.activeDays,
                currentWeek.activeDays,
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        WeekStrip(week = currentWeek, today = state.today)
    }

    SectionHeader(title = stringResource(R.string.progress_chart))
    RunCoachCard { WeeklyDurationChart(state.weeks) }

    SectionHeader(title = stringResource(R.string.progress_recent))
    state.recentWorkouts.forEach { workout ->
        WorkoutListCard(
            workout = workout,
            description = relativeDateText(workout.scheduledDate, state.today) +
                "\n" + workoutMetadata(workout),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProgressEmptyPreview() {
    RunCoachTheme { ProgressContent(ProgressUiState.Empty) }
}
