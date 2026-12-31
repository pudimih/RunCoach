package com.runcoach.app.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.runcoach.app.R

/** Abas da barra inferior. Correr e Evolução usam ícones de traço, sem variante preenchida. */
enum class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    HOME("home", R.string.nav_home, R.drawable.ic_home, R.drawable.ic_home_filled),
    TRAINING_PLAN(
        "training_plan",
        R.string.nav_training_plan,
        R.drawable.ic_training_plan,
        R.drawable.ic_training_plan_filled,
    ),
    RUNNING("running", R.string.nav_running, R.drawable.ic_running, R.drawable.ic_running),
    PROGRESS("progress", R.string.nav_progress, R.drawable.ic_progress, R.drawable.ic_progress),
    COACH("coach", R.string.nav_coach, R.drawable.ic_coach, R.drawable.ic_coach_filled),
}
