package com.runcoach.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.runcoach.app.R
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.presentation.format.durationText
import com.runcoach.app.presentation.theme.Spacing
import kotlin.time.Duration

/** Tipo e duração prevista, como "Corrida · 30 min". */
@Composable
fun workoutMetadata(workout: Workout): String {
    val type = stringResource(workout.type.label)
    return if (workout.plannedDuration > Duration.ZERO) {
        "$type · ${durationText(workout.plannedDuration)}"
    } else {
        type
    }
}

/** Treino em destaque: tipo, nome, descrição e, se houver, uma ação. */
@Composable
fun WorkoutHighlightCard(
    workout: Workout,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    RunCoachCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WorkoutTypeBadge(workout.type)
            Text(
                text = workoutMetadata(workout),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CompletedChip(workout)
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(text = workout.title, style = MaterialTheme.typography.headlineSmall)
            if (workout.description.isNotBlank()) {
                Text(
                    text = workout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        action?.invoke()
    }
}

/** Treino em lista, baseado em [TrainingCard]. */
@Composable
fun WorkoutListCard(
    workout: Workout,
    modifier: Modifier = Modifier,
    description: String = workoutMetadata(workout),
    onClick: (() -> Unit)? = null,
) {
    TrainingCard(
        title = workout.title,
        modifier = modifier,
        description = description,
        onClick = onClick,
        leading = { WorkoutTypeBadge(workout.type) },
        status = { CompletedChip(workout) },
    )
}

@Composable
private fun CompletedChip(workout: Workout) {
    if (workout.isSession && workout.isCompleted) {
        StatusChip(text = stringResource(R.string.workout_completed), tone = StatusTone.POSITIVE)
    }
}
