package com.runcoach.app.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runcoach.app.R
import com.runcoach.app.domain.model.TrainingWeek
import com.runcoach.app.presentation.components.EmptyState
import com.runcoach.app.presentation.components.LoadingIndicator
import com.runcoach.app.presentation.components.PrimaryButton
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenLayout
import com.runcoach.app.presentation.components.SectionHeader
import com.runcoach.app.presentation.components.WeekStrip
import com.runcoach.app.presentation.components.WorkoutHighlightCard
import com.runcoach.app.presentation.components.WorkoutListCard
import com.runcoach.app.presentation.components.workoutMetadata
import com.runcoach.app.presentation.format.durationText
import com.runcoach.app.presentation.format.relativeDateText
import com.runcoach.app.presentation.format.toLongText
import com.runcoach.app.presentation.theme.RunCoachTheme
import java.time.LocalDate

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenPlan: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    when (val state = uiState) {
        HomeUiState.Loading -> LoadingIndicator()
        is HomeUiState.Ready -> HomeContent(
            state = state,
            onOpenPlan = onOpenPlan,
            onOpenWorkout = onOpenWorkout,
            onSaveName = viewModel::setDisplayName,
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState.Ready,
    onOpenPlan: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
    onSaveName: (String) -> Unit,
) {
    var isEditingName by rememberSaveable { mutableStateOf(false) }

    ScreenLayout(
        title = greetingText(state.dayPeriod, state.displayName),
        subtitle = state.today.toLongText(),
        action = { NameAvatar(state.displayName, onClick = { isEditingName = true }) },
    ) {
        if (state.plan == null) {
            RunCoachCard {
                EmptyState(
                    title = stringResource(R.string.home_empty_title),
                    description = stringResource(R.string.home_empty_description),
                    icon = R.drawable.ic_running,
                    action = {
                        PrimaryButton(
                            text = stringResource(R.string.open_plan),
                            onClick = onOpenPlan,
                        )
                    },
                )
            }
        } else {
            PlanContent(state.plan, state.today, onOpenPlan, onOpenWorkout)
        }
    }

    if (isEditingName) {
        NameDialog(
            currentName = state.displayName.orEmpty(),
            onDismiss = { isEditingName = false },
            onSave = { name ->
                onSaveName(name)
                isEditingName = false
            },
        )
    }
}

@Composable
private fun PlanContent(
    plan: HomePlan,
    today: LocalDate,
    onOpenPlan: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
) {
    SectionHeader(title = stringResource(R.string.home_today))
    if (plan.todayWorkouts.isEmpty()) {
        RunCoachCard {
            Text(
                text = stringResource(R.string.home_today_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    plan.todayWorkouts.forEach { workout ->
        WorkoutHighlightCard(
            workout = workout,
            action = if (workout.isPending) {
                {
                    PrimaryButton(
                        text = stringResource(R.string.home_start),
                        onClick = { onOpenWorkout(workout.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                null
            },
        )
    }

    SectionHeader(
        title = stringResource(R.string.home_week),
        actionLabel = stringResource(R.string.open_plan),
        onActionClick = onOpenPlan,
    )
    RunCoachCard { WeekStrip(week = plan.week, today = today) }

    if (plan.nextWorkout != null) {
        SectionHeader(title = stringResource(R.string.home_next))
        WorkoutListCard(
            workout = plan.nextWorkout,
            description = relativeDateText(plan.nextWorkout.scheduledDate, today) +
                "\n" + workoutMetadata(plan.nextWorkout),
            onClick = { onOpenWorkout(plan.nextWorkout.id) },
        )
    }

    SectionHeader(title = stringResource(R.string.home_week_progress))
    WeekProgressCard(plan.week)
}

@Composable
private fun WeekProgressCard(week: TrainingWeek) {
    val planned = week.sessions.size
    val completed = week.completedSessions.size
    RunCoachCard {
        if (planned == 0) {
            Text(
                text = stringResource(R.string.home_week_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@RunCoachCard
        }
        Text(
            text = stringResource(R.string.home_week_sessions, completed, planned),
            style = MaterialTheme.typography.titleMedium,
        )
        LinearProgressIndicator(
            progress = { completed / planned.toFloat() },
            // O texto acima já informa o progresso ao leitor de tela.
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {},
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            drawStopIndicator = {},
        )
        Text(
            text = stringResource(R.string.home_week_duration, durationText(week.completedDuration)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun greetingText(period: DayPeriod, name: String?): String {
    val greeting = stringResource(
        when (period) {
            DayPeriod.MORNING -> R.string.greeting_morning
            DayPeriod.AFTERNOON -> R.string.greeting_afternoon
            DayPeriod.EVENING -> R.string.greeting_evening
        },
    )
    return if (name == null) greeting else stringResource(R.string.greeting_with_name, greeting, name)
}

@Composable
private fun NameAvatar(name: String?, onClick: () -> Unit) {
    val description = stringResource(R.string.home_edit_name)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (name == null) {
                Icon(painterResource(R.drawable.ic_person), contentDescription = null)
            } else {
                Text(
                    text = name.take(1).uppercase(),
                    modifier = Modifier
                        .padding(4.dp)
                        .clearAndSetSemantics {},
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeEmptyPreview() {
    RunCoachTheme {
        HomeContent(
            state = HomeUiState.Ready(
                today = LocalDate.of(2030, 1, 10),
                dayPeriod = DayPeriod.MORNING,
                displayName = null,
                plan = null,
            ),
            onOpenPlan = {},
            onOpenWorkout = {},
            onSaveName = {},
        )
    }
}
