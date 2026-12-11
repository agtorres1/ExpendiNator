package ar.edu.utn.frba.expendinator.utils

import ar.edu.utn.frba.expendinator.models.Expense

/** Primero la fecha más nueva; si es el mismo día, el último cargado. */
internal fun newestFirst(expenses: List<Expense>): List<Expense> =
    expenses.sortedWith(
        compareByDescending<Expense> { it.date.take(10) }
            .thenByDescending { it.id.toIntOrNull() ?: 0 }
    )

/** Un renglón del widget. El título se acorta para que el monto siempre se vea. */
internal fun widgetLine(date: String, title: String, amount: String): String {
    val day = runCatching {
        java.time.LocalDate.parse(date.take(10)).format(
            java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.forLanguageTag("es-AR"))
        )
    }.getOrNull()
    val shortTitle = if (title.length > 14) title.take(13).trimEnd() + "…" else title
    return listOfNotNull(day, shortTitle, amount).joinToString(" · ")
}
