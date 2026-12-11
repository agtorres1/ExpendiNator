package ar.edu.utn.frba.expendinator.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Qué símbolo separa los miles y cuál los decimales. */
data class AmountFormat(val thousands: Char, val decimal: Char) {
    companion object {
        val ARGENTINA = AmountFormat('.', ',')
        val ESTADOS_UNIDOS = AmountFormat(',', '.')
    }
}

/** Formato en uso. Más adelante saldrá del país que elija el usuario. */
object AmountSettings {
    var format: AmountFormat = AmountFormat.ARGENTINA
}

/**
 * Deja en el campo solo lo que se puede escribir en un monto: dígitos, un separador decimal
 * (siempre una coma por dentro; se muestra según el formato) y hasta 2 decimales.
 * Los separadores de miles no se escriben: los pone [AmountVisualTransformation].
 */
internal fun cleanAmountInput(text: String, allowNegative: Boolean = false): String {
    var input = text
    val negative = allowNegative && input.trimStart().startsWith("-")
    // Un monto pegado como "1.500,50" trae los dos símbolos: el último es el decimal.
    if ('.' in input && ',' in input) {
        val decimal = input[input.lastIndexOfAny(charArrayOf('.', ','))]
        input = input.replace(if (decimal == '.') "," else ".", "")
    }
    val out = StringBuilder(if (negative) "-" else "")
    var hasDecimal = false
    var decimals = 0
    for (ch in input) {
        when {
            ch.isDigit() -> if (!hasDecimal) out.append(ch) else if (decimals < 2) { out.append(ch); decimals++ }
            (ch == '.' || ch == ',') && !hasDecimal -> { out.append(','); hasDecimal = true }
        }
    }
    return out.toString()
}

/** Muestra el monto con separador de miles (1500 se ve 1.500) sin tocar lo que hay guardado. */
internal class AmountVisualTransformation(
    private val format: AmountFormat = AmountSettings.format
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val sign = if (raw.startsWith("-")) 1 else 0
        val decimalAt = raw.indexOf(',').let { if (it < 0) raw.length else it }

        val shown = StringBuilder()
        val isSeparator = ArrayList<Boolean>()
        val toShown = IntArray(raw.length + 1)
        for (i in raw.indices) {
            if (i > sign && i < decimalAt && (decimalAt - i) % 3 == 0) {
                shown.append(format.thousands)
                isSeparator.add(true)
            }
            toShown[i] = shown.length
            shown.append(if (raw[i] == ',') format.decimal else raw[i])
            isSeparator.add(false)
        }
        toShown[raw.length] = shown.length

        val toRaw = IntArray(shown.length + 1)
        for (t in shown.indices) toRaw[t + 1] = toRaw[t] + if (isSeparator[t]) 0 else 1

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = toShown[offset.coerceIn(0, raw.length)]
            override fun transformedToOriginal(offset: Int) = toRaw[offset.coerceIn(0, shown.length)]
        }
        return TransformedText(AnnotatedString(shown.toString()), mapping)
    }
}
