package com.runcoach.app.presentation.navigation

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp

@Composable
fun RunCoachBottomBar(
    currentRoute: String?,
    onNavigate: (TopLevelDestination) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        TopLevelDestination.entries.forEach { destination ->
            val isSelected = currentRoute == destination.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (isSelected) destination.selectedIcon else destination.icon,
                        ),
                        contentDescription = null,
                    )
                },
                label = {
                    // Reduz o rótulo em vez de cortá-lo em telas estreitas com fonte grande.
                    Text(
                        text = stringResource(destination.label),
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 7.sp,
                            maxFontSize = MaterialTheme.typography.labelMedium.fontSize,
                        ),
                        maxLines = 1,
                    )
                },
            )
        }
    }
}
