package com.runcoach.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.runcoach.app.di.AppContainer
import com.runcoach.app.presentation.coach.CoachScreen
import com.runcoach.app.presentation.home.HomeScreen
import com.runcoach.app.presentation.home.HomeViewModel
import com.runcoach.app.presentation.progress.ProgressScreen
import com.runcoach.app.presentation.running.RunningScreen
import com.runcoach.app.presentation.trainingplan.TrainingPlanScreen

@Composable
fun RunCoachNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
    ) {
        composable(TopLevelDestination.HOME.route) {
            HomeScreen(viewModel = viewModel { HomeViewModel(container.workoutRepository) })
        }
        composable(TopLevelDestination.TRAINING_PLAN.route) { TrainingPlanScreen() }
        composable(TopLevelDestination.RUNNING.route) { RunningScreen() }
        composable(TopLevelDestination.PROGRESS.route) { ProgressScreen() }
        composable(TopLevelDestination.COACH.route) { CoachScreen() }
    }
}
