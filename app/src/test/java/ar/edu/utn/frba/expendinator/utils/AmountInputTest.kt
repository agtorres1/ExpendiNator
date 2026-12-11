package ar.edu.utn.frba.expendinator.utils

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class AmountInputTest {
    private fun shown(raw: String, format: AmountFormat = AmountFormat.ARGENTINA) =
        AmountVisualTransformation(format).filter(AnnotatedString(raw)).text.text

    @Test
    fun ponePuntosDeMilesSolo() {
        assertEquals("500", shown("500"))
        assertEquals("1.500", shown("1500"))
        assertEquals("1.234.567", shown("1234567"))
        assertEquals("1.500,5", shown("1500,5"))
        assertEquals("-1.500", shown("-1500"))
        assertEquals("1,500.50", shown("1500,50", AmountFormat.ESTADOS_UNIDOS))
    }

    @Test
    fun elCursorSeMueveConLosSeparadores() {
        val result = AmountVisualTransformation().filter(AnnotatedString("1500"))
        assertEquals(5, result.offsetMapping.originalToTransformed(4))
        assertEquals(4, result.offsetMapping.transformedToOriginal(5))
        assertEquals(1, result.offsetMapping.transformedToOriginal(1))
        assertEquals(1, result.offsetMapping.transformedToOriginal(2))
    }

    @Test
    fun limpiaLoQueSeEscribe() {
        assertEquals("1500,5", cleanAmountInput("1500.5"))
        assertEquals("1500,55", cleanAmountInput("1500,555"))
        assertEquals("1500,53", cleanAmountInput("1500,5,3"))
        assertEquals("1500,50", cleanAmountInput("1.500,50"))
        assertEquals("1500,50", cleanAmountInput("1,500.50"))
        assertEquals("1500", cleanAmountInput("1500abc"))
        assertEquals("1500", cleanAmountInput("-1500"))
        assertEquals("-200", cleanAmountInput("-200", allowNegative = true))
    }
}
