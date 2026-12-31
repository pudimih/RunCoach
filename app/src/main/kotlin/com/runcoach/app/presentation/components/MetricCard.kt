package com.runcoach.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.runcoach.app.presentation.theme.RunCoachTheme
import com.runcoach.app.presentation.theme.Spacing

/** Métrica em destaque. [value] já deve vir formatado para o idioma do usuário. */
@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
) {
    val unitStyle = MaterialTheme.typography.titleMedium.toSpanStyle()
        .copy(color = MaterialTheme.colorScheme.onSurfaceVariant)

    // Rótulo, valor e unidade são lidos juntos pelo leitor de tela.
    RunCoachCard(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = buildAnnotatedString {
                append(value)
                if (unit != null) withStyle(unitStyle) { append(" $unit") }
            },
            style = MaterialTheme.typography.displaySmall,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MetricCardPreview() {
    RunCoachTheme {
        Row(
            modifier = Modifier.padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            MetricCard(label = "Rótulo", value = "0,0", modifier = Modifier.weight(1f), unit = "un")
            MetricCard(label = "Rótulo", value = "00:00", modifier = Modifier.weight(1f))
        }
    }
}
