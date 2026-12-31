package dev.nien.effects

import java.time.LocalDate
import java.time.Month

internal enum class Season { Snow, Fireworks, Easter }

/** The season on a day, or null when nothing is shown. */
internal fun seasonOn(date: LocalDate): Season? {
    val easter = easterSunday(date.year)
    return when {
        date.month == Month.DECEMBER && date.dayOfMonth == 31 -> Season.Fireworks
        date.month == Month.JANUARY && date.dayOfMonth == 1 -> Season.Fireworks
        date.month in listOf(Month.DECEMBER, Month.JANUARY, Month.FEBRUARY) -> Season.Snow
        // Good Friday to Easter Monday.
        date in easter.minusDays(2)..easter.plusDays(1) -> Season.Easter
        else -> null
    }
}

/** Western Easter by the anonymous Gregorian algorithm. */
internal fun easterSunday(year: Int): LocalDate {
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = (19 * a + b - b / 4 - (b - (b + 8) / 25 + 1) / 3 + 15) % 30
    val e = (32 + 2 * (b % 4) + 2 * (c / 4) - d - c % 4) % 7
    val f = d + e - 7 * ((a + 11 * d + 22 * e) / 451) + 114
    return LocalDate.of(year, f / 31, f % 31 + 1)
}
