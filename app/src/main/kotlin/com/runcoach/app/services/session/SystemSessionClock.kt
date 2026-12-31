package com.runcoach.app.services.session

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.runcoach.app.domain.session.SessionClock

class SystemSessionClock(private val context: Context) : SessionClock {
    override fun elapsedRealtimeMs(): Long = SystemClock.elapsedRealtime()

    override fun bootCount(): Int =
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)
}
