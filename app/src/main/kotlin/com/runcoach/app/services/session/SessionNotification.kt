package com.runcoach.app.services.session

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.runcoach.app.MainActivity
import com.runcoach.app.R
import com.runcoach.app.domain.session.SessionSnapshot
import com.runcoach.app.domain.session.SessionStatus
import com.runcoach.app.presentation.format.label
import com.runcoach.app.presentation.format.toClockText

private const val ChannelId = "running_session"

class SessionNotification(private val context: Context) {
    init {
        // Importância baixa: a notificação fica visível, mas não toca som a cada etapa.
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat.Builder(ChannelId, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(context.getString(R.string.notification_channel))
                .build(),
        )
    }

    /** Exibida no instante em que o serviço sobe, antes de a sessão ser lida do banco. */
    fun preparing(): Notification = base()
        .setContentTitle(context.getString(R.string.notification_preparing))
        .build()

    /**
     * Em andamento, o próprio Android desenha a contagem regressiva a partir do horário de término
     * da etapa. Basta republicar quando a etapa ou o estado mudam.
     */
    fun of(snapshot: SessionSnapshot): Notification {
        val progress = snapshot.progress
        val builder = base().setContentTitle(
            context.getString(
                R.string.notification_step,
                context.getString(progress.step.kind.label),
                progress.stepIndex + 1,
                snapshot.session.steps.size,
            ),
        )
        when (snapshot.session.status) {
            SessionStatus.RUNNING -> builder
                .setContentText(
                    progress.nextStep?.let {
                        context.getString(R.string.session_next, context.getString(it.kind.label))
                    } ?: context.getString(R.string.session_last_step),
                )
                .setWhen(System.currentTimeMillis() + progress.stepRemaining.inWholeMilliseconds)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .addAction(action(R.string.session_pause, SessionService.ActionPause))
            SessionStatus.PAUSED -> builder
                .setContentText(
                    context.getString(
                        R.string.notification_paused,
                        progress.stepRemaining.toClockText(),
                    ),
                )
                .addAction(action(R.string.session_resume, SessionService.ActionResume))
            SessionStatus.COMPLETED, SessionStatus.CANCELLED ->
                builder.setContentTitle(context.getString(R.string.session_completed))
        }
        return builder.build()
    }

    private fun base() = NotificationCompat.Builder(context, ChannelId)
        .setSmallIcon(R.drawable.ic_running)
        .setColor(context.getColor(R.color.brand_green))
        .setCategory(NotificationCompat.CATEGORY_WORKOUT)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setShowWhen(false)
        .setContentIntent(
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java)
                    .setAction(MainActivity.ActionOpenSession)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            ),
        )

    private fun action(label: Int, action: String) = NotificationCompat.Action(
        null,
        context.getString(label),
        PendingIntent.getForegroundService(
            context,
            0,
            SessionService.intent(context, action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        ),
    )
}
