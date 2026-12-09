package ar.edu.utn.frba.expendinator.utils

import ar.edu.utn.frba.expendinator.models.Expense

/** Primero la fecha más nueva; si es el mismo día, el último cargado. */
internal fun newestFirst(expenses: List<Expense>): List<Expense> =
    expenses.sortedWith(
        compareByDescending<Expense> { it.date.take(10) }
            .thenByDescending { it.id.toIntOrNull() ?: 0 }
    )
