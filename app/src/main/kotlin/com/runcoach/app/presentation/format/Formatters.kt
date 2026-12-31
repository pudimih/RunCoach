package com.runcoach.app.presentation.format

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.runcoach.app.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.time.Duration

// Os textos do app só existem em português; as datas acompanham os textos, não o aparelho.
private val AppLocale: Locale = Locale.forLanguageTag("pt-BR")
private val LongDate = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", AppLocale)
private val DayMonth = DateTimeFormatter.ofPattern("d/M", AppLocale)

/** Exemplo: "Quinta-feira, 10 de janeiro". */
fun LocalDate.toLongText(): String = format(LongDate).replaceFirstChar { it.titlecase(AppLocale) }

/** Exemplo: "10/1". */
fun LocalDate.toDayMonthText(): String = format(DayMonth)

/** Exemplo: "S" para segunda-feira. */
fun DayOfWeek.toNarrowText(): String = getDisplayName(TextStyle.NARROW, AppLocale)

@Composable
fun relativeDateText(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.today)
    today.plusDays(1) -> stringResource(R.string.tomorrow)
    else -> date.toLongText()
}

@Composable
fun durationText(duration: Duration): String =
    duration.toComponents { hours, minutes, seconds, _ ->
        when {
            hours > 0 && minutes == 0 -> stringResource(R.string.duration_hours, hours)
            hours > 0 -> stringResource(R.string.duration_hours_minutes, hours, minutes)
            seconds == 0 -> stringResource(R.string.duration_minutes, minutes)
            minutes == 0 -> stringResource(R.string.duration_seconds, seconds)
            else -> stringResource(R.string.duration_minutes_seconds, minutes, seconds)
        }
    }
