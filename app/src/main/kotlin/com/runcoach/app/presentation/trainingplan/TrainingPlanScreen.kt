package com.runcoach.app.presentation.trainingplan

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runcoach.app.R
import com.runcoach.app.presentation.components.EmptyState
import com.runcoach.app.presentation.components.LoadingIndicator
import com.runcoach.app.presentation.components.PrimaryButton
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenLayout
import com.runcoach.app.presentation.components.SectionHeader
import com.runcoach.app.presentation.components.WeekStrip
import com.runcoach.app.presentation.components.WorkoutHighlightCard
import com.runcoach.app.presentation.components.WorkoutListCard
import com.runcoach.app.presentation.format.relativeDateText
import com.runcoach.app.presentation.theme.RunCoachTheme
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun TrainingPlanScreen(viewModel: TrainingPlanViewModel, onOpenWorkout: (Long) -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TrainingPlanContent(uiState, viewModel::selectDate, onOpenWorkout)
}

@Composable
private fun TrainingPlanContent(
    uiState: TrainingPlanUiState,
    onSelectDate: (LocalDate) -> Unit,
    onOpenWorkout: (Long) -> Unit,
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    ScreenLayout(title = stringResource(R.string.training_plan_title), scrollState = scrollState) {
        when (uiState) {
            TrainingPlanUiState.Loading -> LoadingIndicator()
            TrainingPlanUiState.Empty -> RunCoachCard {
                EmptyState(
                    title = stringResource(R.string.training_plan_empty_title),
                    description = stringResource(R.string.training_plan_empty_description),
                    icon = R.drawable.ic_training_plan,
                )
            }
            is TrainingPlanUiState.Ready -> {
                RunCoachCard {
                    WeekStrip(
                        week = uiState.week,
                        today = uiState.today,
                        selectedDate = uiState.selectedDay.date,
                        onDayClick = onSelectDate,
                    )
                }
                SelectedDay(uiState, onOpenWorkout)
                WeekList(
                    uiState = uiState,
                    onSelectDate = { date ->
                        onSelectDate(date)
                        // Os detalhes ficam no topo da tela.
                        scope.launch { scrollState.animateScrollTo(0) }
                    },
                )
            }
        }
    }
}

@Composable
private fun SelectedDay(uiState: TrainingPlanUiState.Ready, onOpenWorkout: (Long) -> Unit) {
    SectionHeader(title = relativeDateText(uiState.selectedDay.date, uiState.today))
    if (uiState.selectedDay.workouts.isEmpty()) {
        RunCoachCard {
            Text(
                text = stringResource(R.string.training_plan_day_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    uiState.selectedDay.workouts.forEach { workout ->
        WorkoutHighlightCard(
            workout = workout,
            action = if (workout.isPending) {
                {
                    PrimaryButton(
                        text = stringResource(R.string.training_plan_prepare),
                        onClick = { onOpenWorkout(workout.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun WeekList(uiState: TrainingPlanUiState.Ready, onSelectDate: (LocalDate) -> Unit) {
    val days = uiState.week.days.filter { it.workouts.isNotEmpty() }
    if (days.isEmpty()) return

    SectionHeader(title = stringResource(R.string.training_plan_week))
    days.forEach { day ->
        Text(
            text = relativeDateText(day.date, uiState.today),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        day.workouts.forEach { workout ->
            WorkoutListCard(workout = workout, onClick = { onSelectDate(day.date) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainingPlanEmptyPreview() {
    RunCoachTheme { TrainingPlanContent(TrainingPlanUiState.Empty, {}, {}) }
}
