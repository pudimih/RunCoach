package com.runcoach.app.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.runcoach.app.R
import com.runcoach.app.domain.model.TrainingDay
import com.runcoach.app.domain.model.TrainingWeek
import com.runcoach.app.domain.model.Workout
import com.runcoach.app.domain.model.toTrainingWeek
import com.runcoach.app.presentation.format.toLongText
import com.runcoach.app.presentation.format.toNarrowText
import com.runcoach.app.presentation.theme.RunCoachTheme
import com.runcoach.app.presentation.theme.Spacing
import java.time.LocalDate

/**
 * Os sete dias da semana: check nos concluídos e ponto nos que têm treino pendente.
 * Os dias só podem ser selecionados quando [onDayClick] é informado.
 */
@Composable
fun WeekStrip(
    week: TrainingWeek,
    today: LocalDate,
    modifier: Modifier = Modifier,
    selectedDate: LocalDate? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        week.days.forEach { day ->
            WeekDay(
                day = day,
                isToday = day.date == today,
                isSelected = day.date == selectedDate,
                onClick = onDayClick?.let { { it(day.date) } },
            )
        }
    }
}

@Composable
private fun RowScope.WeekDay(
    day: TrainingDay,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    val status = stringResource(
        when {
            day.isCompleted -> R.string.day_completed
            day.hasPending -> R.string.day_pending
            else -> R.string.day_empty
        },
    )
    val description = "${day.date.toLongText()}, $status"

    Column(
        modifier = Modifier
            .weight(1f)
            .clip(MaterialTheme.shapes.medium)
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier.selectable(selected = isSelected, role = Role.Tab, onClick = onClick)
                },
            )
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(vertical = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Text(
            text = day.date.dayOfWeek.toNarrowText(),
            modifier = Modifier.clearAndSetSemantics {},
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = if (isSelected) colors.primary else Color.Transparent,
            contentColor = when {
                isSelected -> colors.onPrimary
                isToday -> colors.primary
                else -> colors.onSurface
            },
            border = if (isToday && !isSelected) BorderStroke(1.5.dp, colors.primary) else null,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = day.date.dayOfMonth.toString(),
                    modifier = Modifier.clearAndSetSemantics {},
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
        DayMarker(day)
    }
}

@Composable
private fun DayMarker(day: TrainingDay) {
    val colors = MaterialTheme.colorScheme
    Box(modifier = Modifier.size(18.dp), contentAlignment = Alignment.Center) {
        if (day.isCompleted) {
            Surface(shape = CircleShape, color = colors.primaryContainer) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.padding(2.dp),
                    tint = colors.onPrimaryContainer,
                )
            }
        } else if (day.hasPending) {
            Surface(modifier = Modifier.size(6.dp), shape = CircleShape, color = colors.primary) {}
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeekStripPreview() {
    val monday = LocalDate.of(2030, 1, 7)
    RunCoachTheme {
        WeekStrip(
            week = emptyList<Workout>().toTrainingWeek(monday),
            today = monday,
            selectedDate = monday.plusDays(2),
            onDayClick = {},
        )
    }
}
