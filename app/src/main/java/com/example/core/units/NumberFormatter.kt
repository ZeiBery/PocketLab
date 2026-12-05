package com.example.core.units

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object NumberFormatter {

    /**
     * Formats general engineering values:
     * - Full Double precision is maintained before display.
     * - Up to 4 decimal places without excess trailing zeros (BR-CALC-005).
     * - Uses clean scientific notation if magnitude is extremely small (< 1e-4) or very large (>= 1e9)
     *   so significant digits are never lost to "0".
     */
    fun formatGeneral(value: Double): String {
        if (!value.isFinite()) return "Invalid"
        if (value == 0.0 || abs(value) < 1e-15) return "0"

        val absVal = abs(value)
        if (absVal < 1e-4 || absVal >= 1e9) {
            return String.format(java.util.Locale.US, "%.4E", value)
                .replace(Regex("0+E"), "E")
                .replace(Regex("\\.E"), "E")
        }

        val bd = BigDecimal.valueOf(value)
            .setScale(4, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    /**
     * Formats currency/cost or percentage values to 2 decimal places (BR-CALC-006).
     */
    fun formatTwoDecimals(value: Double, stripZeros: Boolean = false): String {
        if (!value.isFinite()) return "Invalid"
        if (abs(value) < 1e-12) return if (stripZeros) "0" else "0.00"
        val bd = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
        val result = if (stripZeros) bd.stripTrailingZeros().toPlainString() else bd.toPlainString()
        return if (result == "-0" || result == "-0.00") "0.00" else result
    }

    /**
     * Formats resistance in ohms into readable SI unit (Ω, kΩ, MΩ, mΩ).
     */
    fun formatResistance(ohms: Double): Pair<String, String> {
        if (!ohms.isFinite() || ohms < 0) return "Invalid" to "Ω"
        return when {
            ohms == 0.0 -> "0" to "Ω"
            ohms >= 1_000_000.0 -> formatGeneral(ohms / 1_000_000.0) to "MΩ"
            ohms >= 1_000.0 -> formatGeneral(ohms / 1_000.0) to "kΩ"
            ohms < 1.0 -> formatGeneral(ohms * 1_000.0) to "mΩ"
            else -> formatGeneral(ohms) to "Ω"
        }
    }

    /**
     * Formats capacitance in Farads into readable SI unit (pF, nF, µF, mF, F).
     */
    fun formatCurrent(amps: Double): Pair<String, String> {
        if (!amps.isFinite()) return "Invalid" to "A"
        val absVal = abs(amps)
        return when {
            absVal == 0.0 -> "0" to "A"
            absVal < 1e-3 -> formatGeneral(amps * 1_000_000.0) to "µA"
            absVal < 1.0 -> formatGeneral(amps * 1_000.0) to "mA"
            else -> formatGeneral(amps) to "A"
        }
    }
}
