package ar.edu.utn.frba.expendinator.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AmountParseTest {
    @Test
    fun montosEscritosALaArgentina() {
        assertEquals(1500.0, parseAmount("1.500")!!, 0.0)
        assertEquals(1500000.0, parseAmount("1.500.000")!!, 0.0)
        assertEquals(1500.5, parseAmount("1.500,50")!!, 0.0)
        assertEquals(1500.5, parseAmount("1500.5")!!, 0.0)
        assertEquals(0.5, parseAmount("0.500")!!, 0.0)
        assertEquals(-200.0, parseAmount("-200")!!, 0.0)
        assertNull(parseAmount(""))
        assertNull(parseAmount("abc"))
    }

    @Test
    fun elTextoEditableSeVuelveALeerIgual() {
        listOf(1500.0, 8600.8, 1.125, 12_000_000.0).forEach {
            assertEquals(it, parseAmount(amountToText(it))!!, 0.0)
        }
    }
}
