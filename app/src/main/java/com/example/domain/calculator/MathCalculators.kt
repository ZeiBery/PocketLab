package com.example.domain.calculator

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.core.units.NumberFormatter
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

// 1. Scientific Expression Calculator
enum class AngleUnit(val label: String) { DEG("DEG"), RAD("RAD") }

data class ScientificOutput(
    val expression: String,
    val result: Double,
    val angleUnit: AngleUnit
)

object ScientificCalculator {

    fun evaluate(
        rawExpression: String,
        angleUnit: AngleUnit,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<ScientificOutput> {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("√", "sqrt")
            .replace("π", "pi")
            .replace(",", ".")
            .trim()
        if (cleaned.isEmpty()) {
            return DomainResult.Error(tr(locale, "Masukkan ekspresi matematika.", "Enter a mathematical expression."))
        }

        return try {
            val parser = ExpressionParser(cleaned, angleUnit, locale)
            val result = parser.parse()
            if (!result.isFinite()) {
                DomainResult.Error(tr(locale, "Hasil tidak terdefinisi atau tidak berhingga.", "Result is undefined or non-finite."))
            } else {
                DomainResult.Success(ScientificOutput(rawExpression, result, angleUnit))
            }
        } catch (e: IllegalArgumentException) {
            DomainResult.Error(e.message ?: tr(locale, "Ekspresi matematika tidak valid.", "Invalid mathematical expression."))
        }
    }

    private class ExpressionParser(
        private val input: String,
        private val angleUnit: AngleUnit,
        private val locale: AppLocale
    ) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < input.length) input[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            while (ch == ' '.code) nextChar()
            if (pos < input.length) {
                throw IllegalArgumentException(
                    tr(
                        locale,
                        "Karakter tidak terduga '${ch.toChar()}' dalam ekspresi.",
                        "Unexpected character '${ch.toChar()}' in expression."
                    )
                )
            }
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                when {
                    eat('*'.code) -> x *= parsePower()
                    eat('/'.code) -> {
                        val divisor = parsePower()
                        if (abs(divisor) < 1e-15) {
                            throw IllegalArgumentException(tr(locale, "Pembagian dengan nol tidak diizinkan.", "Division by zero is not allowed."))
                        }
                        x /= divisor
                    }
                    eat('%'.code) -> {
                        val divisor = parsePower()
                        if (abs(divisor) < 1e-15) {
                            throw IllegalArgumentException(tr(locale, "Modulo dengan nol tidak diizinkan.", "Modulo by zero is not allowed."))
                        }
                        x %= divisor
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseFactor()
            return if (eat('^'.code)) {
                val exp = parsePower()
                val res = base.pow(exp)
                if (!res.isFinite()) throw IllegalArgumentException(tr(locale, "Operasi pangkat menghasilkan nilai tak terhingga.", "Power operation produced a non-finite result."))
                res
            } else {
                base
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            val startPos = pos
            val x: Double
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException(tr(locale, "Tanda kurung tutup ')' hilang.", "Missing closing parenthesis ')'."))
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                val token = input.substring(startPos, pos)
                x = token.toDoubleOrNull()
                    ?: throw IllegalArgumentException(tr(locale, "Angka tidak valid '$token'.", "Invalid number '$token'."))
            } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                val name = input.substring(startPos, pos).lowercase()
                x = when (name) {
                    "pi" -> PI
                    "e" -> kotlin.math.E
                    else -> {
                        val arg = if (eat('('.code)) {
                            val inside = parseExpression()
                            if (!eat(')'.code)) throw IllegalArgumentException(tr(locale, "Kurung tutup ')' hilang setelah $name.", "Missing ')' after $name."))
                            inside
                        } else {
                            parseFactor()
                        }
                        applyFunction(name, arg)
                    }
                }
            } else {
                throw IllegalArgumentException(
                    tr(
                        locale,
                        "Token tidak dikenal di dekat '${if (ch == -1) "akhir" else ch.toChar()}'.",
                        "Unexpected token near '${if (ch == -1) "end" else ch.toChar()}'."
                    )
                )
            }
            return x
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(arg) else arg
            return when (name) {
                "sqrt" -> {
                    if (arg < 0.0) throw IllegalArgumentException(tr(locale, "Akar kuadrat dari bilangan negatif tidak terdefinisi pada bilangan real.", "Square root of negative number is undefined in real domain."))
                    sqrt(arg)
                }
                "abs" -> abs(arg)
                "sin" -> sin(rad)
                "cos" -> cos(rad)
                "tan" -> {
                    val c = cos(rad)
                    if (abs(c) < 1e-12) throw IllegalArgumentException(tr(locale, "Tangen tidak terdefinisi pada sudut ini.", "Tangent is undefined at this angle."))
                    tan(rad)
                }
                "log" -> {
                    if (arg <= 0.0) throw IllegalArgumentException(tr(locale, "Logaritma basis 10 memerlukan masukan positif.", "Logarithm base 10 requires a positive input."))
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw IllegalArgumentException(tr(locale, "Logaritma natural memerlukan masukan positif.", "Natural logarithm requires a positive input."))
                    ln(arg)
                }
                else -> throw IllegalArgumentException(tr(locale, "Fungsi tidak dikenal '$name'.", "Unknown function '$name'."))
            }
        }
    }
}

// 2. Number Base Converter
enum class NumberBase(val labelId: String, val labelEn: String, val radix: Int, val prefix: String) {
    BINARY("Biner (Basis 2)", "Binary (Base 2)", 2, "0b"),
    OCTAL("Oktal (Basis 8)", "Octal (Base 8)", 8, "0o"),
    DECIMAL("Desimal (Basis 10)", "Decimal (Base 10)", 10, ""),
    HEX("Heksadesimal (Basis 16)", "Hexadecimal (Base 16)", 16, "0x");

    fun label(locale: AppLocale = AppLocale.EN): String = tr(locale, labelId, labelEn)
}

data class BaseConversionOutput(
    val decimalValue: Long,
    val binary: String,
    val octal: String,
    val decimal: String,
    val hex: String
)

object BaseConverter {
    fun convert(
        rawInput: String,
        sourceBase: NumberBase,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<BaseConversionOutput> {
        val cleaned = rawInput.trim()
            .removePrefix("0b").removePrefix("0B")
            .removePrefix("0o").removePrefix("0O")
            .removePrefix("0x").removePrefix("0X")
            .replace(" ", "")
        if (cleaned.isEmpty()) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Masukkan bilangan bulat dalam ${sourceBase.label(locale)}.",
                    "Enter an integer in ${sourceBase.label(locale)}."
                )
            )
        }
        val parsed = cleaned.toLongOrNull(sourceBase.radix)
            ?: return DomainResult.Error(
                tr(
                    locale,
                    "'$rawInput' bukan bilangan bulat ${sourceBase.label(locale)} yang valid (atau melebihi 64-bit).",
                    "'$rawInput' is not a valid ${sourceBase.label(locale)} integer (or exceeds 64-bit range)."
                )
            )
        if (parsed < 0) {
            return DomainResult.Error(tr(locale, "Masukkan bilangan bulat non-negatif untuk konversi basis.", "Enter a non-negative integer for base conversion."))
        }

        val binRaw = parsed.toString(2)
        val groupedBin = binRaw.reversed().chunked(4).joinToString(" ").reversed()

        return DomainResult.Success(
            BaseConversionOutput(
                decimalValue = parsed,
                binary = groupedBin,
                octal = parsed.toString(8),
                decimal = parsed.toString(10),
                hex = parsed.toString(16).uppercase()
            )
        )
    }
}

// 3. Percentage Calculator
enum class PercentageMode(val labelId: String, val labelEn: String, val formulaHint: String) {
    PERCENT_OF("X% dari Y", "X% of Y", "Result = (X / 100) × Y"),
    IS_WHAT_PERCENT("X berapa % dari Y", "X is what % of Y", "Result = (X / Y) × 100%"),
    PERCENT_CHANGE("% Perubahan X ke Y", "% Change from X to Y", "Result = ((Y − X) / |X|) × 100%");

    fun label(locale: AppLocale = AppLocale.EN): String = tr(locale, labelId, labelEn)
}

data class PercentageOutput(
    val mode: PercentageMode,
    val resultValue: Double,
    val isPercentageResult: Boolean,
    val explanation: String
)

object PercentageCalculator {
    fun calculate(
        mode: PercentageMode,
        xRaw: String,
        yRaw: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<PercentageOutput> {
        val x = when (val r = InputValidator.parseFiniteDouble(xRaw, tr(locale, "Nilai X", "Value X"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val y = when (val r = InputValidator.parseFiniteDouble(yRaw, tr(locale, "Nilai Y", "Value Y"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        return when (mode) {
            PercentageMode.PERCENT_OF -> {
                val res = (x / 100.0) * y
                DomainResult.Success(
                    PercentageOutput(
                        mode,
                        res,
                        false,
                        tr(
                            locale,
                            "${NumberFormatter.formatGeneral(x, locale)}% dari ${NumberFormatter.formatGeneral(y, locale)} = ${NumberFormatter.formatGeneral(res, locale)}",
                            "${NumberFormatter.formatGeneral(x, locale)}% of ${NumberFormatter.formatGeneral(y, locale)} = ${NumberFormatter.formatGeneral(res, locale)}"
                        )
                    )
                )
            }
            PercentageMode.IS_WHAT_PERCENT -> {
                if (abs(y) < 1e-15) return DomainResult.Error(tr(locale, "Nilai Y tidak boleh nol saat menghitung rasio persentase.", "Value Y cannot be zero when computing percentage ratio."))
                val res = (x / y) * 100.0
                DomainResult.Success(
                    PercentageOutput(
                        mode,
                        res,
                        true,
                        tr(
                            locale,
                            "${NumberFormatter.formatGeneral(x, locale)} adalah ${NumberFormatter.formatTwoDecimals(res, locale = locale)}% dari ${NumberFormatter.formatGeneral(y, locale)}",
                            "${NumberFormatter.formatGeneral(x, locale)} is ${NumberFormatter.formatTwoDecimals(res, locale = locale)}% of ${NumberFormatter.formatGeneral(y, locale)}"
                        )
                    )
                )
            }
            PercentageMode.PERCENT_CHANGE -> {
                if (abs(x) < 1e-15) return DomainResult.Error(tr(locale, "Nilai awal X tidak boleh nol saat menghitung persentase perubahan.", "Initial value X cannot be zero when computing percentage change."))
                val res = ((y - x) / abs(x)) * 100.0
                val direction = if (res >= 0) tr(locale, "kenaikan", "increase") else tr(locale, "penurunan", "decrease")
                DomainResult.Success(
                    PercentageOutput(
                        mode,
                        res,
                        true,
                        tr(
                            locale,
                            "Perubahan dari ${NumberFormatter.formatGeneral(x, locale)} ke ${NumberFormatter.formatGeneral(y, locale)} adalah ${NumberFormatter.formatTwoDecimals(res, locale = locale)}% ($direction).",
                            "Change from ${NumberFormatter.formatGeneral(x, locale)} to ${NumberFormatter.formatGeneral(y, locale)} is ${NumberFormatter.formatTwoDecimals(res, locale = locale)}% ($direction)."
                        )
                    )
                )
            }
        }
    }
}
