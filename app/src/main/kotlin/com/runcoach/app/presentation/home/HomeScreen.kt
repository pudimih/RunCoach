package com.runcoach.app.presentation.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.runcoach.app.R
import com.runcoach.app.presentation.components.RunCoachCard
import com.runcoach.app.presentation.components.ScreenLayout
import com.runcoach.app.presentation.theme.RunCoachTheme

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(uiState)
}

@Composable
private fun HomeContent(uiState: HomeUiState) {
    ScreenLayout(title = stringResource(R.string.home_today)) {
        when (uiState) {
            // Leitura local e rápida: um indicador de progresso só causaria uma piscada.
            HomeUiState.Loading -> Unit
            is HomeUiState.Ready -> RunCoachCard {
                if (uiState.todayWorkouts.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    uiState.todayWorkouts.forEach { workout ->
                        Text(text = workout.title, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeEmptyPreview() {
    RunCoachTheme {
        HomeContent(HomeUiState.Ready(emptyList()))
    }
}
