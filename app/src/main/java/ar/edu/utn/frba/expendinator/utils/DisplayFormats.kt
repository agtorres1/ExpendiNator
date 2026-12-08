package ar.edu.utn.frba.expendinator.utils

import java.text.NumberFormat
import java.util.Locale

internal fun peso(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR")).format(amount)

internal fun monthName(month: java.time.YearMonth): String =
    month.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR")))
        .replaceFirstChar { it.titlecase(Locale.forLanguageTag("es-AR")) }

internal fun shortDate(value: String): String = runCatching {
    java.time.LocalDate.parse(value.take(10)).format(
        java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-AR"))
    )
}.getOrDefault(value)

/**
 * Lee un monto escrito a la argentina: "1.500" es mil quinientos y "1.500,50" lleva decimales.
 * También acepta el punto como decimal cuando no puede ser de miles ("1500.5").
 */
internal fun parseAmount(text: String): Double? {
    val clean = text.trim()
    val normalized = when {
        ',' in clean -> clean.replace(".", "").replace(',', '.')
        Regex("""-?[1-9]\d{0,2}(\.\d{3})+""").matches(clean) -> clean.replace(".", "")
        else -> clean
    }
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

/** El monto como texto editable, con coma decimal y sin separador de miles. */
internal fun amountToText(amount: Double): String =
    java.math.BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString().replace('.', ',')
