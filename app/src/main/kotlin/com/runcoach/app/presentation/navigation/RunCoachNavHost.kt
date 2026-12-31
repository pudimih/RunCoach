package com.runcoach.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.runcoach.app.di.AppContainer
import com.runcoach.app.presentation.coach.CoachScreen
import com.runcoach.app.presentation.coach.CoachViewModel
import com.runcoach.app.presentation.home.HomeScreen
import com.runcoach.app.presentation.home.HomeViewModel
import com.runcoach.app.presentation.progress.ProgressScreen
import com.runcoach.app.presentation.progress.ProgressViewModel
import com.runcoach.app.presentation.running.RunningScreen
import com.runcoach.app.presentation.running.RunningViewModel
import com.runcoach.app.presentation.trainingplan.TrainingPlanScreen
import com.runcoach.app.presentation.trainingplan.TrainingPlanViewModel

private const val WorkoutIdArg = "workoutId"

/** Preparação de um treino específico, aberta sobre a aba atual e sem barra inferior. */
const val WorkoutRoute = "workout/{$WorkoutIdArg}"

/** Troca de aba preservando o estado de cada uma. */
fun NavHostController.navigateToTab(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.navigateToWorkout(id: Long) {
    navigate("workout/$id") { launchSingleTop = true }
}

@Composable
fun RunCoachNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val openPlan = { navController.navigateToTab(TopLevelDestination.TRAINING_PLAN) }

    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
    ) {
        composable(TopLevelDestination.HOME.route) {
            HomeScreen(
                viewModel = viewModel {
                    HomeViewModel(container.workoutRepository, container.userPreferencesRepository)
                },
                onOpenPlan = openPlan,
                onOpenWorkout = navController::navigateToWorkout,
            )
        }
        composable(TopLevelDestination.TRAINING_PLAN.route) {
            TrainingPlanScreen(
                viewModel = viewModel { TrainingPlanViewModel(container.workoutRepository) },
                onOpenWorkout = navController::navigateToWorkout,
            )
        }
        composable(TopLevelDestination.RUNNING.route) {
            RunningScreen(
                viewModel = viewModel {
                    RunningViewModel(container.workoutRepository, container.sessionController)
                },
                onOpenPlan = openPlan,
            )
        }
        composable(TopLevelDestination.PROGRESS.route) {
            ProgressScreen(viewModel { ProgressViewModel(container.workoutRepository) })
        }
        composable(TopLevelDestination.COACH.route) {
            CoachScreen(viewModel { CoachViewModel() })
        }
        composable(
            route = WorkoutRoute,
            arguments = listOf(navArgument(WorkoutIdArg) { type = NavType.LongType }),
        ) { entry ->
            val workoutId = entry.arguments?.getLong(WorkoutIdArg)
            RunningScreen(
                viewModel = viewModel {
                    RunningViewModel(
                        workoutRepository = container.workoutRepository,
                        sessionController = container.sessionController,
                        workoutId = workoutId,
                    )
                },
                onOpenPlan = openPlan,
                // Só remove esta tela, mesmo que o botão receba dois toques seguidos.
                onBack = { navController.popBackStack(WorkoutRoute, inclusive = true) },
            )
        }
    }
}
