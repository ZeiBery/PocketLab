package com.example.domain.calculator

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

    fun evaluate(rawExpression: String, angleUnit: AngleUnit): DomainResult<ScientificOutput> {
        val cleaned = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("√", "sqrt")
            .replace("π", "pi")
            .trim()
        if (cleaned.isEmpty()) {
            return DomainResult.Error("Enter a mathematical expression.")
        }

        return try {
            val parser = ExpressionParser(cleaned, angleUnit)
            val result = parser.parse()
            if (!result.isFinite()) {
                DomainResult.Error("Result is undefined or non-finite.")
            } else {
                DomainResult.Success(ScientificOutput(rawExpression, result, angleUnit))
            }
        } catch (e: IllegalArgumentException) {
            DomainResult.Error(e.message ?: "Invalid mathematical expression.")
        }
    }

    private class ExpressionParser(private val input: String, private val angleUnit: AngleUnit) {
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
                throw IllegalArgumentException("Unexpected character '${ch.toChar()}' in expression.")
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
                            throw IllegalArgumentException("Division by zero is not allowed.")
                        }
                        x /= divisor
                    }
                    eat('%'.code) -> {
                        val divisor = parsePower()
                        if (abs(divisor) < 1e-15) {
                            throw IllegalArgumentException("Modulo by zero is not allowed.")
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
                if (!res.isFinite()) throw IllegalArgumentException("Power operation produced a non-finite result.")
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
                if (!eat(')'.code)) throw IllegalArgumentException("Missing closing parenthesis ')'.")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                val token = input.substring(startPos, pos)
                x = token.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid number '$token'.")
            } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                val name = input.substring(startPos, pos).lowercase()
                x = when (name) {
                    "pi" -> PI
                    "e" -> kotlin.math.E
                    else -> {
                        val arg = if (eat('('.code)) {
                            val inside = parseExpression()
                            if (!eat(')'.code)) throw IllegalArgumentException("Missing ')' after $name.")
                            inside
                        } else {
                            parseFactor()
                        }
                        applyFunction(name, arg)
                    }
                }
            } else {
                throw IllegalArgumentException("Unexpected token near '${if (ch == -1) "end" else ch.toChar()}'.")
            }
            return x
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val rad = if (angleUnit == AngleUnit.DEG) Math.toRadians(arg) else arg
            return when (name) {
                "sqrt" -> {
                    if (arg < 0.0) throw IllegalArgumentException("Square root of negative number is undefined in real domain.")
                    sqrt(arg)
                }
                "abs" -> abs(arg)
                "sin" -> sin(rad)
                "cos" -> cos(rad)
                "tan" -> {
                    val c = cos(rad)
                    if (abs(c) < 1e-12) throw IllegalArgumentException("Tangent is undefined at this angle.")
                    tan(rad)
                }
                "log" -> {
                    if (arg <= 0.0) throw IllegalArgumentException("Logarithm base 10 requires a positive input.")
                    log10(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw IllegalArgumentException("Natural logarithm requires a positive input.")
                    ln(arg)
                }
                else -> throw IllegalArgumentException("Unknown function '$name'.")
            }
        }
    }
}

// 2. Number Base Converter
enum class NumberBase(val label: String, val radix: Int, val prefix: String) {
    BINARY("Binary (Base 2)", 2, "0b"),
    OCTAL("Octal (Base 8)", 8, "0o"),
    DECIMAL("Decimal (Base 10)", 10, ""),
    HEX("Hexadecimal (Base 16)", 16, "0x")
}

data class BaseConversionOutput(
    val decimalValue: Long,
    val binary: String,
    val octal: String,
    val decimal: String,
    val hex: String
)

object BaseConverter {
    fun convert(rawInput: String, sourceBase: NumberBase): DomainResult<BaseConversionOutput> {
        val cleaned = rawInput.trim()
            .removePrefix("0b").removePrefix("0B")
            .removePrefix("0o").removePrefix("0O")
            .removePrefix("0x").removePrefix("0X")
            .replace(" ", "")
        if (cleaned.isEmpty()) {
            return DomainResult.Error("Enter an integer in ${sourceBase.label}.")
        }
        val parsed = cleaned.toLongOrNull(sourceBase.radix)
            ?: return DomainResult.Error("'$rawInput' is not a valid ${sourceBase.label} integer (or exceeds 64-bit range).")
        if (parsed < 0) {
            return DomainResult.Error("Enter a non-negative integer for base conversion.")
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
enum class PercentageMode(val label: String, val formulaHint: String) {
    PERCENT_OF("X% of Y", "Result = (X / 100) × Y"),
    IS_WHAT_PERCENT("X is what % of Y", "Result = (X / Y) × 100%"),
    PERCENT_CHANGE("% Change from X to Y", "Result = ((Y − X) / X) × 100%")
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
        yRaw: String
    ): DomainResult<PercentageOutput> {
        val x = when (val r = InputValidator.parseFiniteDouble(xRaw, "Value X")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val y = when (val r = InputValidator.parseFiniteDouble(yRaw, "Value Y")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        return when (mode) {
            PercentageMode.PERCENT_OF -> {
                val res = (x / 100.0) * y
                DomainResult.Success(PercentageOutput(mode, res, false, "$x% of $y = $res"))
            }
            PercentageMode.IS_WHAT_PERCENT -> {
                if (abs(y) < 1e-15) return DomainResult.Error("Value Y cannot be zero when computing percentage ratio.")
                val res = (x / y) * 100.0
                DomainResult.Success(PercentageOutput(mode, res, true, "$x is ${com.example.core.units.NumberFormatter.formatTwoDecimals(res)}% of $y"))
            }
            PercentageMode.PERCENT_CHANGE -> {
                if (abs(x) < 1e-15) return DomainResult.Error("Initial value X cannot be zero when computing percentage change.")
                val res = ((y - x) / abs(x)) * 100.0
                val direction = if (res >= 0) "increase" else "decrease"
                DomainResult.Success(PercentageOutput(mode, res, true, "Change from $x to $y is ${com.example.core.units.NumberFormatter.formatTwoDecimals(res)}% ($direction)."))
            }
        }
    }
}
