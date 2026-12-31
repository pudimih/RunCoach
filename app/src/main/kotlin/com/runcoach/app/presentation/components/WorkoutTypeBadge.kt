package com.runcoach.app.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.runcoach.app.R
import com.runcoach.app.domain.model.WorkoutType
import com.runcoach.app.presentation.theme.RunCoachTheme
import com.runcoach.app.presentation.theme.Spacing

@get:StringRes
val WorkoutType.label: Int
    get() = when (this) {
        WorkoutType.RUN -> R.string.workout_type_run
        WorkoutType.WALK -> R.string.workout_type_walk
        WorkoutType.INTERVAL -> R.string.workout_type_interval
        WorkoutType.REST -> R.string.workout_type_rest
    }

@get:DrawableRes
private val WorkoutType.icon: Int
    get() = when (this) {
        WorkoutType.RUN -> R.drawable.ic_running
        WorkoutType.WALK -> R.drawable.ic_walk
        WorkoutType.INTERVAL -> R.drawable.ic_interval
        WorkoutType.REST -> R.drawable.ic_rest
    }

/** Ícone e cor de cada tipo de treino. Decorativo: o nome do tipo deve aparecer em texto. */
@Composable
fun WorkoutTypeBadge(type: WorkoutType, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (type) {
        WorkoutType.RUN -> colors.primary to colors.onPrimary
        WorkoutType.INTERVAL -> colors.tertiary to colors.onTertiary
        WorkoutType.WALK -> colors.primaryContainer to colors.onPrimaryContainer
        WorkoutType.REST -> colors.surfaceVariant to colors.onSurfaceVariant
    }
    Surface(
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = container,
        contentColor = content,
    ) {
        Icon(
            painter = painterResource(type.icon),
            contentDescription = null,
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WorkoutTypeBadgePreview() {
    RunCoachTheme {
        Row(
            modifier = Modifier.padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            WorkoutType.entries.forEach { WorkoutTypeBadge(it) }
        }
    }
}
