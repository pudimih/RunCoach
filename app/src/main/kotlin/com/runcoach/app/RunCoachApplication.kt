package com.runcoach.app

import android.app.Application
import com.runcoach.app.di.AppContainer

class RunCoachApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
