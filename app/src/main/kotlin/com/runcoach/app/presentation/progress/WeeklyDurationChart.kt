package com.runcoach.app.presentation.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.runcoach.app.R
import com.runcoach.app.domain.model.TrainingWeek
import com.runcoach.app.presentation.format.durationText
import com.runcoach.app.presentation.format.toDayMonthText
import com.runcoach.app.presentation.theme.Spacing
import kotlin.time.Duration

private val BarShape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)

/** Tempo concluído por semana. Tocar em uma barra mostra o valor dela no alto do gráfico. */
@Composable
fun WeeklyDurationChart(weeks: List<TrainingWeek>, modifier: Modifier = Modifier) {
    val longest = weeks.maxOf { it.completedDuration }
    if (longest == Duration.ZERO) {
        Text(
            text = stringResource(R.string.progress_chart_empty),
            modifier = modifier,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    var selectedIndex by rememberSaveable { mutableIntStateOf(weeks.lastIndex) }
    val selected = weeks[selectedIndex]

    Column(modifier = modifier.fillMaxWidth()) {
        // Cada barra já anuncia semana e valor, então este resumo é só visual.
        Column(modifier = Modifier.clearAndSetSemantics {}) {
            Text(
                text = durationText(selected.completedDuration),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(
                    R.string.progress_chart_week,
                    selected.start.toDayMonthText(),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.md)
                .height(140.dp)
                .selectableGroup(),
        ) {
            weeks.forEachIndexed { index, week ->
                Bar(
                    week = week,
                    fraction = (week.completedDuration / longest).toFloat(),
                    isSelected = index == selectedIndex,
                    onClick = { selectedIndex = index },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xs)
                .clearAndSetSemantics {},
        ) {
            weeks.forEachIndexed { index, week ->
                // Rótulos alternados, para caberem com fontes maiores.
                val isLabeled = (weeks.lastIndex - index) % 2 == 0
                Text(
                    text = if (isLabeled) week.start.toDayMonthText() else "",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                )
            }
        }
    }
}

@Composable
private fun Bar(
    week: TrainingWeek,
    fraction: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(
        R.string.progress_chart_bar,
        week.start.toDayMonthText(),
        durationText(week.completedDuration),
    )
    // A área de toque ocupa a coluna inteira, mesmo quando a barra é baixa ou nula.
    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = isSelected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = Spacing.xs)
                .widthIn(max = 24.dp)
                .fillMaxWidth()
                .fillMaxHeight(fraction)
                .background(if (isSelected) colors.primary else colors.inversePrimary, BarShape),
        )
    }
}
