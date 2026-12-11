package ar.edu.utn.frba.expendinator.utils

import java.time.LocalDate

/** El orden de los valores es el orden en que se listan los presupuestos. */
internal enum class BudgetTiming { CURRENT, FUTURE, EXPIRED }

/** Las fechas empiezan con AAAA-MM-DD. El primer y el último día cuentan como vigentes. */
internal fun budgetTiming(startDate: String, endDate: String, today: LocalDate): BudgetTiming {
    val day = today.toString()
    return when {
        startDate.take(10) > day -> BudgetTiming.FUTURE
        endDate.take(10) < day -> BudgetTiming.EXPIRED
        else -> BudgetTiming.CURRENT
    }
}
