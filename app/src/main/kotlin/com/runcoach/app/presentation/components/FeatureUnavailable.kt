package com.runcoach.app.presentation.components

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.runcoach.app.R

/** Tela provisória das áreas ainda não implementadas. Remover quando não houver mais usos. */
@Composable
fun FeatureUnavailable(@StringRes title: Int) {
    ScreenLayout(title = stringResource(title)) {
        Text(
            text = stringResource(R.string.feature_unavailable),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
