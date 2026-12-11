package ar.edu.utn.frba.expendinator.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DateRangesTest {
    private val today = LocalDate.parse("2026-03-03")

    @Test
    fun incluyeHoyYLosSeisDiasAnteriores() {
        assertTrue(isInLastSevenDays("2026-03-03", today))
        assertTrue(isInLastSevenDays("2026-02-25T03:00:00.000Z", today))
    }

    @Test
    fun dejaAfueraElOctavoDiaYElFuturo() {
        assertFalse(isInLastSevenDays("2026-02-24", today))
        assertFalse(isInLastSevenDays("2026-03-04", today))
        assertFalse(isInLastSevenDays("sin fecha", today))
    }
}
