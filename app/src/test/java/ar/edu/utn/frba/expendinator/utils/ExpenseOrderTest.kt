package ar.edu.utn.frba.expendinator.utils

import ar.edu.utn.frba.expendinator.models.Expense
import org.junit.Assert.assertEquals
import org.junit.Test

class ExpenseOrderTest {
    private fun expense(id: String, date: String) =
        Expense(id = id, title = id, amount = 1.0, category = null, date = date)

    @Test
    fun ordenaPorFechaYDespuesPorOrdenDeCarga() {
        val loaded = listOf(
            expense("1", "2026-03-03T03:00:00.000Z"),
            expense("2", "2026-02-25"),
            expense("3", "2026-02-24"),
            expense("4", "2026-03-03"),
        )
        assertEquals(listOf("4", "1", "2", "3"), newestFirst(loaded).map { it.id })
    }

    @Test
    fun elRenglonDelWidgetMuestraLaFechaYNoPierdeElMonto() {
        assertEquals("9 dic · Pan · $ 10", widgetLine("2026-12-09T03:00:00.000Z", "Pan", "$ 10"))
        assertEquals("9 dic · Supermercado… · $ 10", widgetLine("2026-12-09", "Supermercado del barrio", "$ 10"))
    }
}
