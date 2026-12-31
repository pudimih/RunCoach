package com.runcoach.app.presentation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.runcoach.app.di.AppContainer
import com.runcoach.app.presentation.navigation.RunCoachBottomBar
import com.runcoach.app.presentation.navigation.RunCoachNavHost
import com.runcoach.app.presentation.navigation.WorkoutRoute
import com.runcoach.app.presentation.navigation.navigateToTab

@Composable
fun RunCoachApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != WorkoutRoute) {
                RunCoachBottomBar(currentRoute, onNavigate = navController::navigateToTab)
            }
        },
    ) { innerPadding ->
        RunCoachNavHost(
            navController = navController,
            container = container,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        )
    }
}
