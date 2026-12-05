package com.example.core.units

import com.example.core.localization.AppLocale
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object NumberFormatter {

    /**
     * Formats general engineering values:
     * - Full Double precision is maintained before display.
     * - Up to 4 decimal places without excess trailing zeros (BR-CALC-005).
     * - Decimal separator follows active locale (',' for ID, '.' for EN) per UI/UX 5.4.
     */
    fun formatGeneral(value: Double, locale: AppLocale = AppLocale.EN): String {
        if (!value.isFinite()) return if (locale == AppLocale.ID) "Tidak valid" else "Invalid"
        if (value == 0.0 || abs(value) < 1e-15) return "0"

        val decimalSep = if (locale == AppLocale.ID) ',' else '.'
        val absVal = abs(value)
        if (absVal < 1e-4 || absVal >= 1e9) {
            val raw = String.format(Locale.US, "%.4E", value)
                .replace(Regex("0+E"), "E")
                .replace(Regex("\\.E"), "E")
            return if (decimalSep == ',') raw.replace('.', ',') else raw
        }

        val bd = BigDecimal.valueOf(value)
            .setScale(4, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        val plain = bd.toPlainString()
        val normalized = if (plain == "-0") "0" else plain
        return if (decimalSep == ',') normalized.replace('.', ',') else normalized
    }

    /**
     * Formats currency/cost or percentage values to 2 decimal places (BR-CALC-006)
     * with locale-sensitive decimal separator.
     */
    fun formatTwoDecimals(
        value: Double,
        stripZeros: Boolean = false,
        locale: AppLocale = AppLocale.EN
    ): String {
        if (!value.isFinite()) return if (locale == AppLocale.ID) "Tidak valid" else "Invalid"
        val decimalSep = if (locale == AppLocale.ID) ',' else '.'
        if (abs(value) < 1e-12) {
            return if (stripZeros) "0" else "0${decimalSep}00"
        }
        val bd = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP)
        val raw = if (stripZeros) bd.stripTrailingZeros().toPlainString() else bd.toPlainString()
        val normalized = if (raw == "-0" || raw == "-0.00") "0.00" else raw
        return if (decimalSep == ',') normalized.replace('.', ',') else normalized
    }

    /**
     * Formats integer counts with locale grouping (e.g., 1.024 in ID vs 1,024 in EN).
     */
    fun formatInteger(value: Long, locale: AppLocale = AppLocale.EN): String {
        val symbols = DecimalFormatSymbols(locale.toJavaLocale())
        val df = DecimalFormat("#,###", symbols)
        return df.format(value)
    }

    fun formatResistance(ohms: Double, locale: AppLocale = AppLocale.EN): Pair<String, String> {
        if (!ohms.isFinite() || ohms < 0) return formatGeneral(Double.NaN, locale) to "Ω"
        return when {
            ohms == 0.0 -> "0" to "Ω"
            ohms >= 1_000_000.0 -> formatGeneral(ohms / 1_000_000.0, locale) to "MΩ"
            ohms >= 1_000.0 -> formatGeneral(ohms / 1_000.0, locale) to "kΩ"
            ohms < 1.0 -> formatGeneral(ohms * 1_000.0, locale) to "mΩ"
            else -> formatGeneral(ohms, locale) to "Ω"
        }
    }

    fun formatCurrent(amps: Double, locale: AppLocale = AppLocale.EN): Pair<String, String> {
        if (!amps.isFinite()) return formatGeneral(Double.NaN, locale) to "A"
        val absVal = abs(amps)
        return when {
            absVal == 0.0 -> "0" to "A"
            absVal < 1e-3 -> formatGeneral(amps * 1_000_000.0, locale) to "µA"
            absVal < 1.0 -> formatGeneral(amps * 1_000.0, locale) to "mA"
            else -> formatGeneral(amps, locale) to "A"
        }
    }
}
