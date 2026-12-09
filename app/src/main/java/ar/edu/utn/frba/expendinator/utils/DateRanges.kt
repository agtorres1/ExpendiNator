package ar.edu.utn.frba.expendinator.utils

import java.time.LocalDate

/** Los últimos 7 días son hoy y los 6 anteriores. `date` empieza con AAAA-MM-DD. */
fun isInLastSevenDays(date: String, today: LocalDate): Boolean {
    val parsed = runCatching { LocalDate.parse(date.take(10)) }.getOrNull() ?: return false
    return parsed in today.minusDays(6)..today
}
