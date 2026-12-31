package com.runcoach.app.services.session

import android.content.Context
import com.runcoach.app.R
import com.runcoach.app.domain.model.WorkoutStep
import com.runcoach.app.domain.session.EndingWarning
import com.runcoach.app.domain.session.SessionCue
import com.runcoach.app.presentation.format.label
import com.runcoach.app.services.VoiceGuide
import kotlin.time.Duration

/** Transforma os avisos da sessão em fala e vibração. */
class SessionAnnouncer(
    private val context: Context,
    private val voice: VoiceGuide,
    private val haptics: SessionHaptics,
) {
    fun announce(cue: SessionCue, isVoiceEnabled: Boolean) {
        when (cue) {
            is SessionCue.StepStarted -> haptics.stepChanged()
            SessionCue.Completed -> haptics.completed()
            else -> Unit
        }
        if (isVoiceEnabled) voice.speak(messageFor(cue), interrupt = cue.isCommandReply())
    }

    private fun messageFor(cue: SessionCue): String = when (cue) {
        is SessionCue.Started -> context.getString(R.string.voice_started, describe(cue.step))
        is SessionCue.StepStarted -> describe(cue.step)
        is SessionCue.StepEnding -> {
            val warning = spoken(EndingWarning)
            if (cue.next == null) {
                context.getString(R.string.voice_ending_last, warning)
            } else {
                context.getString(
                    R.string.voice_ending,
                    warning,
                    context.getString(cue.next.kind.label),
                )
            }
        }
        SessionCue.Paused -> context.getString(R.string.voice_paused)
        SessionCue.Resumed -> context.getString(R.string.voice_resumed)
        SessionCue.Completed -> context.getString(R.string.voice_completed)
        SessionCue.Cancelled -> context.getString(R.string.voice_cancelled)
    }

    private fun SessionCue.isCommandReply() =
        this == SessionCue.Paused || this == SessionCue.Resumed || this == SessionCue.Cancelled

    private fun describe(step: WorkoutStep): String =
        context.getString(R.string.voice_step, context.getString(step.kind.label), spoken(step.duration))

    /** Por extenso, porque a voz lê "1 min 30 s" de forma imprevisível. */
    private fun spoken(duration: Duration): String =
        duration.toComponents { minutes, seconds, _ ->
            val minutesText = quantity(R.plurals.voice_minutes, minutes.toInt())
            val secondsText = quantity(R.plurals.voice_seconds, seconds)
            when {
                seconds == 0 -> minutesText
                minutes == 0L -> secondsText
                else -> context.getString(R.string.voice_minutes_and_seconds, minutesText, secondsText)
            }
        }

    private fun quantity(id: Int, count: Int) = context.resources.getQuantityString(id, count, count)
}
