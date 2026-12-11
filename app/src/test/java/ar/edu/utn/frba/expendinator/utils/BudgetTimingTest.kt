package ar.edu.utn.frba.expendinator.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BudgetTimingTest {
    private val today = LocalDate.parse("2026-03-15")

    @Test
    fun distingueVigenteFuturoYVencido() {
        assertEquals(BudgetTiming.CURRENT, budgetTiming("2026-03-15", "2026-03-15", today))
        assertEquals(BudgetTiming.FUTURE, budgetTiming("2026-03-16", "2026-04-15", today))
        assertEquals(BudgetTiming.EXPIRED, budgetTiming("2026-02-01", "2026-03-14", today))
    }
}
