package com.runcoach.app.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.runcoach.app.R

enum class TopLevelDestination(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    HOME("home", R.string.nav_home, R.drawable.ic_home),
    TRAINING_PLAN("training_plan", R.string.nav_training_plan, R.drawable.ic_training_plan),
    RUNNING("running", R.string.nav_running, R.drawable.ic_running),
    PROGRESS("progress", R.string.nav_progress, R.drawable.ic_progress),
    COACH("coach", R.string.nav_coach, R.drawable.ic_coach),
}
