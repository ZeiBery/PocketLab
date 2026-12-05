package com.example.domain.calculator

import com.example.core.units.CurrentUnit
import com.example.core.units.NumberFormatter
import com.example.core.units.ResistanceUnit
import com.example.core.units.SiPrefix
import com.example.core.units.VoltageUnit
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator
import kotlin.math.abs
import kotlin.math.pow

// 1. Ohm's Law Calculator (V = I * R)
data class OhmsLawOutput(
    val voltageVolts: Double,
    val currentAmps: Double,
    val resistanceOhms: Double,
    val powerWatts: Double,
    val solvedTarget: String,
    val formulaUsed: String,
    val explanation: String
)

object OhmsLawCalculator {
    fun calculate(
        voltageRaw: String,
        voltageUnit: VoltageUnit,
        currentRaw: String,
        currentUnit: CurrentUnit,
        resistanceRaw: String,
        resistanceUnit: ResistanceUnit
    ): DomainResult<OhmsLawOutput> {
        val vOpt = when (val res = InputValidator.parseOptionalDouble(voltageRaw, "Voltage (V)")) {
            is DomainResult.Error -> return res
            is DomainResult.Success -> res.data
        }
        val iOpt = when (val res = InputValidator.parseOptionalDouble(currentRaw, "Current (I)")) {
            is DomainResult.Error -> return res
            is DomainResult.Success -> res.data
        }
        val rOpt = when (val res = InputValidator.parseOptionalDouble(resistanceRaw, "Resistance (R)")) {
            is DomainResult.Error -> return res
            is DomainResult.Success -> res.data
        }

        val providedCount = listOfNotNull(vOpt, iOpt, rOpt).size
        if (providedCount != 2) {
            return DomainResult.Error("Enter exactly two known values and leave the unknown field empty.")
        }

        return when {
            vOpt == null && iOpt != null && rOpt != null -> {
                if (iOpt < 0.0) return DomainResult.Error("Current (I) cannot be negative for passive DC Ohm's Law.")
                if (rOpt < 0.0) return DomainResult.Error("Resistance (R) cannot be negative.")
                val i = iOpt * currentUnit.toAmps
                val r = rOpt * resistanceUnit.toOhms
                val v = i * r
                val p = v * i
                if (!v.isFinite() || !p.isFinite()) return DomainResult.Error("Calculated value exceeds finite range.")
                DomainResult.Success(
                    OhmsLawOutput(
                        voltageVolts = v,
                        currentAmps = i,
                        resistanceOhms = r,
                        powerWatts = p,
                        solvedTarget = "Voltage (V)",
                        formulaUsed = "V = I × R",
                        explanation = "Ideal linear resistive load assumed (constant R regardless of temperature)."
                    )
                )
            }
            iOpt == null && vOpt != null && rOpt != null -> {
                if (vOpt < 0.0) return DomainResult.Error("Voltage (V) cannot be negative here.")
                if (rOpt <= 0.0) return DomainResult.Error("Resistance (R) must be greater than zero to avoid division by zero.")
                val v = vOpt * voltageUnit.toVolts
                val r = rOpt * resistanceUnit.toOhms
                val i = v / r
                val p = v * i
                if (!i.isFinite() || !p.isFinite()) return DomainResult.Error("Calculated value exceeds finite range.")
                DomainResult.Success(
                    OhmsLawOutput(
                        voltageVolts = v,
                        currentAmps = i,
                        resistanceOhms = r,
                        powerWatts = p,
                        solvedTarget = "Current (I)",
                        formulaUsed = "I = V / R",
                        explanation = "Ideal DC circuit assumed without internal source resistance."
                    )
                )
            }
            rOpt == null && vOpt != null && iOpt != null -> {
                if (vOpt < 0.0) return DomainResult.Error("Voltage (V) cannot be negative here.")
                if (iOpt <= 0.0) return DomainResult.Error("Current (I) must be greater than zero to compute Resistance.")
                val v = vOpt * voltageUnit.toVolts
                val i = iOpt * currentUnit.toAmps
                val r = v / i
                val p = v * i
                if (!r.isFinite() || !p.isFinite()) return DomainResult.Error("Calculated value exceeds finite range.")
                DomainResult.Success(
                    OhmsLawOutput(
                        voltageVolts = v,
                        currentAmps = i,
                        resistanceOhms = r,
                        powerWatts = p,
                        solvedTarget = "Resistance (R)",
                        formulaUsed = "R = V / I",
                        explanation = "Represents the equivalent DC resistance drawing ${NumberFormatter.formatGeneral(i)} A at ${NumberFormatter.formatGeneral(v)} V."
                    )
                )
            }
            else -> DomainResult.Error("Leave one field empty to solve for it.")
        }
    }
}

// 2. Electrical Power Calculator (any 2 of P, V, I, R)
data class ElectricalPowerOutput(
    val powerWatts: Double,
    val voltageVolts: Double,
    val currentAmps: Double,
    val resistanceOhms: Double,
    val formulaUsed: String,
    val explanation: String
)

object ElectricalPowerCalculator {
    fun calculate(
        powerRaw: String,
        voltageRaw: String,
        currentRaw: String,
        resistanceRaw: String
    ): DomainResult<ElectricalPowerOutput> {
        val pOpt = when (val r = InputValidator.parseOptionalDouble(powerRaw, "Power (P)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val vOpt = when (val r = InputValidator.parseOptionalDouble(voltageRaw, "Voltage (V)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val iOpt = when (val r = InputValidator.parseOptionalDouble(currentRaw, "Current (I)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val rOpt = when (val r = InputValidator.parseOptionalDouble(resistanceRaw, "Resistance (R)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        val count = listOfNotNull(pOpt, vOpt, iOpt, rOpt).size
        if (count != 2) {
            return DomainResult.Error("Enter exactly two known values (in W, V, A, or Ω) and leave the other two empty.")
        }
        listOfNotNull(pOpt, vOpt, iOpt, rOpt).forEach {
            if (it < 0.0) return DomainResult.Error("DC power values cannot be negative.")
        }

        return when {
            vOpt != null && iOpt != null -> {
                if (iOpt == 0.0 && vOpt > 0.0) return DomainResult.Error("Current cannot be zero when voltage is positive across a finite resistor.")
                val p = vOpt * iOpt
                val r = if (iOpt == 0.0) 0.0 else vOpt / iOpt
                DomainResult.Success(ElectricalPowerOutput(p, vOpt, iOpt, r, "P = V × I,  R = V / I", "Direct DC power relationship (unity power factor)."))
            }
            pOpt != null && vOpt != null -> {
                if (vOpt <= 0.0) return DomainResult.Error("Voltage (V) must be greater than zero.")
                val i = pOpt / vOpt
                val r = if (pOpt == 0.0) 0.0 else (vOpt * vOpt) / pOpt
                if (pOpt == 0.0) return DomainResult.Error("Power (P) must be greater than zero to determine finite resistance.")
                DomainResult.Success(ElectricalPowerOutput(pOpt, vOpt, i, r, "I = P / V,  R = V² / P", "Solved from Power and Voltage."))
            }
            pOpt != null && iOpt != null -> {
                if (iOpt <= 0.0) return DomainResult.Error("Current (I) must be greater than zero.")
                val v = pOpt / iOpt
                val r = pOpt / (iOpt * iOpt)
                DomainResult.Success(ElectricalPowerOutput(pOpt, v, iOpt, r, "V = P / I,  R = P / I²", "Solved from Power and Current."))
            }
            pOpt != null && rOpt != null -> {
                if (rOpt <= 0.0) return DomainResult.Error("Resistance (R) must be greater than zero.")
                val v = kotlin.math.sqrt(pOpt * rOpt)
                val i = kotlin.math.sqrt(pOpt / rOpt)
                DomainResult.Success(ElectricalPowerOutput(pOpt, v, i, rOpt, "V = √(P × R),  I = √(P / R)", "Solved from Power and Resistance."))
            }
            vOpt != null && rOpt != null -> {
                if (rOpt <= 0.0) return DomainResult.Error("Resistance (R) must be greater than zero.")
                val i = vOpt / rOpt
                val p = (vOpt * vOpt) / rOpt
                DomainResult.Success(ElectricalPowerOutput(p, vOpt, i, rOpt, "P = V² / R,  I = V / R", "Solved from Voltage and Resistance."))
            }
            iOpt != null && rOpt != null -> {
                if (rOpt <= 0.0) return DomainResult.Error("Resistance (R) must be greater than zero.")
                val v = iOpt * rOpt
                val p = iOpt * iOpt * rOpt
                DomainResult.Success(ElectricalPowerOutput(p, v, iOpt, rOpt, "P = I² × R,  V = I × R", "Solved from Current and Resistance."))
            }
            else -> DomainResult.Error("Unsupported input combination.")
        }
    }
}

// 3. Voltage Divider Calculator
data class VoltageDividerOutput(
    val vOutVolts: Double,
    val totalCurrentAmps: Double,
    val attenuationRatio: Double,
    val powerR1Watts: Double,
    val powerR2Watts: Double
)

object VoltageDividerCalculator {
    fun calculate(
        vInRaw: String,
        r1Raw: String,
        r1Unit: ResistanceUnit,
        r2Raw: String,
        r2Unit: ResistanceUnit
    ): DomainResult<VoltageDividerOutput> {
        val vIn = when (val r = InputValidator.parseFiniteDouble(vInRaw, "Input Voltage (Vin)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val r1Val = when (val r = InputValidator.parseFiniteDouble(r1Raw, "R1")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val r2Val = when (val r = InputValidator.parseFiniteDouble(r2Raw, "R2")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        if (r1Val < 0.0 || r2Val < 0.0) {
            return DomainResult.Error("Resistor values R1 and R2 cannot be negative.")
        }
        val r1 = r1Val * r1Unit.toOhms
        val r2 = r2Val * r2Unit.toOhms
        val totalR = r1 + r2
        if (totalR <= 0.0) {
            return DomainResult.Error("R1 + R2 must be greater than zero.")
        }

        val ratio = r2 / totalR
        val vOut = vIn * ratio
        val current = vIn / totalR
        val p1 = current * current * r1
        val p2 = current * current * r2

        return DomainResult.Success(
            VoltageDividerOutput(
                vOutVolts = vOut,
                totalCurrentAmps = current,
                attenuationRatio = ratio,
                powerR1Watts = p1,
                powerR2Watts = p2
            )
        )
    }
}

// 4. Resistor Series & Parallel Calculator
enum class ResistorNetworkMode { SERIES, PARALLEL }

data class ResistorNetworkOutput(
    val totalOhms: Double,
    val mode: ResistorNetworkMode,
    val resistorValuesOhms: List<Double>,
    val formulaUsed: String
)

object ResistorNetworkCalculator {
    fun calculate(
        mode: ResistorNetworkMode,
        valuesWithUnits: List<Pair<String, ResistanceUnit>>
    ): DomainResult<ResistorNetworkOutput> {
        if (valuesWithUnits.size < 2) {
            return DomainResult.Error("Provide at least 2 resistors.")
        }
        val ohmsList = mutableListOf<Double>()
        valuesWithUnits.forEachIndexed { idx, (raw, unit) ->
            val parsed = when (val res = InputValidator.parseFiniteDouble(raw, "Resistor R${idx + 1}")) {
                is DomainResult.Error -> return res
                is DomainResult.Success -> res.data
            }
            if (mode == ResistorNetworkMode.PARALLEL && parsed <= 0.0) {
                return DomainResult.Error("R${idx + 1} must be greater than zero for parallel calculation.")
            }
            if (mode == ResistorNetworkMode.SERIES && parsed < 0.0) {
                return DomainResult.Error("R${idx + 1} cannot be negative.")
            }
            ohmsList.add(parsed * unit.toOhms)
        }

        val total = when (mode) {
            ResistorNetworkMode.SERIES -> ohmsList.sum()
            ResistorNetworkMode.PARALLEL -> {
                val reciprocalSum = ohmsList.sumOf { 1.0 / it }
                if (reciprocalSum <= 0.0 || !reciprocalSum.isFinite()) {
                    return DomainResult.Error("Invalid parallel conductance sum.")
                }
                1.0 / reciprocalSum
            }
        }
        if (!total.isFinite()) {
            return DomainResult.Error("Result exceeds finite range.")
        }

        val formula = if (mode == ResistorNetworkMode.SERIES) {
            "R_total = R1 + R2 + ... + Rn"
        } else {
            "1 / R_total = 1/R1 + 1/R2 + ... + 1/Rn"
        }
        return DomainResult.Success(ResistorNetworkOutput(total, mode, ohmsList, formula))
    }
}

// 5. LED Resistor Calculator
data class LedResistorOutput(
    val exactOhms: Double,
    val nearestE24Ohms: Double,
    val actualCurrentMa: Double,
    val resistorPowerWatts: Double,
    val recommendedWattageRating: String
)

object LedResistorCalculator {
    private val e24Base = listOf(
        1.0, 1.1, 1.2, 1.3, 1.5, 1.6, 1.8, 2.0, 2.2, 2.4, 2.7, 3.0,
        3.3, 3.6, 3.9, 4.3, 4.7, 5.1, 5.6, 6.2, 6.8, 7.5, 8.2, 9.1
    )

    fun calculate(
        supplyVoltageRaw: String,
        forwardVoltageRaw: String,
        ledCurrentMaRaw: String
    ): DomainResult<LedResistorOutput> {
        val vs = when (val r = InputValidator.parseFiniteDouble(supplyVoltageRaw, "Supply Voltage (Vs)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val vf = when (val r = InputValidator.parseFiniteDouble(forwardVoltageRaw, "LED Forward Voltage (Vf)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val ifMa = when (val r = InputValidator.parseFiniteDouble(ledCurrentMaRaw, "LED Current (If)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (vs <= 0.0) return DomainResult.Error("Supply voltage must be greater than zero.")
        if (vf < 0.0) return DomainResult.Error("LED forward voltage cannot be negative.")
        if (ifMa <= 0.0) return DomainResult.Error("Target LED current must be greater than zero.")
        if (vs <= vf) {
            return DomainResult.Error("Supply voltage ($vs V) must be greater than LED forward voltage ($vf V).")
        }

        val iAmps = ifMa / 1000.0
        val rExact = (vs - vf) / iAmps
        val e24 = findNearestE24UpOrClosest(rExact)
        val actualI = ((vs - vf) / e24) * 1000.0
        val powerW = (vs - vf) * ((vs - vf) / e24)

        val wattageRec = when {
            powerW <= 0.06 -> "1/8 W (0.125 W) or higher"
            powerW <= 0.125 -> "1/4 W (0.25 W) standard"
            powerW <= 0.25 -> "1/2 W (0.5 W) recommended"
            powerW <= 0.5 -> "1 W power resistor"
            else -> "2 W+ power resistor"
        }

        return DomainResult.Success(
            LedResistorOutput(
                exactOhms = rExact,
                nearestE24Ohms = e24,
                actualCurrentMa = actualI,
                resistorPowerWatts = powerW,
                recommendedWattageRating = wattageRec
            )
        )
    }

    private fun findNearestE24UpOrClosest(target: Double): Double {
        if (target <= 0.0) return 1.0
        var best = e24Base.first()
        var bestDiff = Double.MAX_VALUE
        for (exp in -1..6) {
            val scale = 10.0.pow(exp)
            for (base in e24Base) {
                val candidate = base * scale
                val diff = abs(candidate - target)
                if (diff < bestDiff) {
                    bestDiff = diff
                    best = candidate
                }
            }
        }
        return best
    }
}

// 6. Resistor Color Code (4-band and 5-band)
enum class ResistorColor(
    val label: String,
    val digit: Int?,
    val multiplier: Double?,
    val tolerancePercent: Double?,
    val colorHex: Long
) {
    BLACK("Black", 0, 1.0, null, 0xFF1E1E1E),
    BROWN("Brown", 1, 10.0, 1.0, 0xFF795548),
    RED("Red", 2, 100.0, 2.0, 0xFFD32F2F),
    ORANGE("Orange", 3, 1_000.0, null, 0xFFF57C00),
    YELLOW("Yellow", 4, 10_000.0, null, 0xFFFBC02D),
    GREEN("Green", 5, 100_000.0, 0.5, 0xFF388E3C),
    BLUE("Blue", 6, 1_000_000.0, 0.25, 0xFF1976D2),
    VIOLET("Violet", 7, 10_000_000.0, 0.1, 0xFF7B1FA2),
    GREY("Grey", 8, 100_000_000.0, 0.05, 0xFF757575),
    WHITE("White", 9, 1_000_000_000.0, null, 0xFFF5F5F5),
    GOLD("Gold", null, 0.1, 5.0, 0xFFD4AF37),
    SILVER("Silver", null, 0.01, 10.0, 0xFFB0BEC5)
}

data class ResistorColorCodeOutput(
    val resistanceOhms: Double,
    val tolerancePercent: Double,
    val minOhms: Double,
    val maxOhms: Double,
    val bandSummary: String
)

object ResistorColorCodeCalculator {
    val firstDigitColors = ResistorColor.entries.filter { it.digit != null && it.digit in 1..9 }
    val digitColors = ResistorColor.entries.filter { it.digit != null }
    val multiplierColors = ResistorColor.entries.filter { it.multiplier != null }
    val toleranceColors = ResistorColor.entries.filter { it.tolerancePercent != null }

    fun calculate4Band(
        band1: ResistorColor,
        band2: ResistorColor,
        multiplier: ResistorColor,
        tolerance: ResistorColor
    ): DomainResult<ResistorColorCodeOutput> {
        val d1 = band1.digit ?: return DomainResult.Error("Invalid first band color.")
        val d2 = band2.digit ?: return DomainResult.Error("Invalid second band color.")
        val mult = multiplier.multiplier ?: return DomainResult.Error("Invalid multiplier band.")
        val tol = tolerance.tolerancePercent ?: return DomainResult.Error("Invalid tolerance band.")

        val ohms = (d1 * 10 + d2) * mult
        val minOhms = ohms * (1.0 - tol / 100.0)
        val maxOhms = ohms * (1.0 + tol / 100.0)
        return DomainResult.Success(
            ResistorColorCodeOutput(
                resistanceOhms = ohms,
                tolerancePercent = tol,
                minOhms = minOhms,
                maxOhms = maxOhms,
                bandSummary = "${band1.label} ($d1) • ${band2.label} ($d2) × ${multiplier.label} (±$tol%)"
            )
        )
    }

    fun calculate5Band(
        band1: ResistorColor,
        band2: ResistorColor,
        band3: ResistorColor,
        multiplier: ResistorColor,
        tolerance: ResistorColor
    ): DomainResult<ResistorColorCodeOutput> {
        val d1 = band1.digit ?: return DomainResult.Error("Invalid first band color.")
        val d2 = band2.digit ?: return DomainResult.Error("Invalid second band color.")
        val d3 = band3.digit ?: return DomainResult.Error("Invalid third band color.")
        val mult = multiplier.multiplier ?: return DomainResult.Error("Invalid multiplier band.")
        val tol = tolerance.tolerancePercent ?: return DomainResult.Error("Invalid tolerance band.")

        val ohms = (d1 * 100 + d2 * 10 + d3) * mult
        val minOhms = ohms * (1.0 - tol / 100.0)
        val maxOhms = ohms * (1.0 + tol / 100.0)
        return DomainResult.Success(
            ResistorColorCodeOutput(
                resistanceOhms = ohms,
                tolerancePercent = tol,
                minOhms = minOhms,
                maxOhms = maxOhms,
                bandSummary = "${band1.label} ($d1) • ${band2.label} ($d2) • ${band3.label} ($d3) × ${multiplier.label} (±$tol%)"
            )
        )
    }
}

// 7. SMD Resistor Decoder (3-digit, 4-digit, and R-notation)
data class SmdResistorOutput(
    val code: String,
    val resistanceOhms: Double,
    val notationType: String,
    val breakdown: String
)

object SmdResistorDecoder {
    fun decode(rawCode: String): DomainResult<SmdResistorOutput> {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            return DomainResult.Error("Enter an SMD resistor code (e.g. 472, 1002, 4R7, R47).")
        }

        // Case 1: R-notation (e.g. 4R7, 0R22, R47, 10R5)
        if (code.contains('R')) {
            if (code.count { it == 'R' } > 1) {
                return DomainResult.Error("Invalid R-notation: only one 'R' decimal marker is allowed.")
            }
            val normalized = if (code.startsWith("R")) "0.$code".replace("R", "") else code.replace('R', '.')
            if (normalized.endsWith(".")) {
                return DomainResult.Error("Invalid R-notation: add digits after 'R' (e.g. 4R7 or R47).")
            }
            val ohms = normalized.toDoubleOrNull()
                ?: return DomainResult.Error("Invalid R-notation code '$code'. Use digits and 'R' (e.g. 4R7 = 4.7 Ω).")
            if (ohms < 0.0 || !ohms.isFinite()) {
                return DomainResult.Error("Resistance value out of range.")
            }
            return DomainResult.Success(
                SmdResistorOutput(
                    code = code,
                    resistanceOhms = ohms,
                    notationType = "R-Notation (Decimal Marker)",
                    breakdown = "'R' represents the decimal point: $code → $normalized Ω"
                )
            )
        }

        // Case 2: 3-digit (e.g. 472 -> 47 * 10^2 = 4.7 kΩ)
        if (code.length == 3 && code.all { it.isDigit() }) {
            val sig = code.substring(0, 2).toInt()
            val exp = code[2].digitToInt()
            val ohms = sig * 10.0.pow(exp)
            return DomainResult.Success(
                SmdResistorOutput(
                    code = code,
                    resistanceOhms = ohms,
                    notationType = "3-Digit Standard (±5%)",
                    breakdown = "Significant digits = $sig, Multiplier = 10^$exp → $sig × ${NumberFormatter.formatGeneral(10.0.pow(exp))} Ω"
                )
            )
        }

        // Case 3: 4-digit (e.g. 1002 -> 100 * 10^2 = 10 kΩ)
        if (code.length == 4 && code.all { it.isDigit() }) {
            val sig = code.substring(0, 3).toInt()
            val exp = code[3].digitToInt()
            val ohms = sig * 10.0.pow(exp)
            return DomainResult.Success(
                SmdResistorOutput(
                    code = code,
                    resistanceOhms = ohms,
                    notationType = "4-Digit Precision (±1%)",
                    breakdown = "Significant digits = $sig, Multiplier = 10^$exp → $sig × ${NumberFormatter.formatGeneral(10.0.pow(exp))} Ω"
                )
            )
        }

        return DomainResult.Error(
            "Unsupported SMD code '$code'. Enter 3 digits (472), 4 digits (1002), or R-notation (4R7, R22)."
        )
    }
}

// 8. SI Prefix Converter
data class SiPrefixOutput(
    val inputValue: Double,
    val fromPrefix: SiPrefix,
    val toPrefix: SiPrefix,
    val convertedValue: Double,
    val allPrefixes: List<Pair<SiPrefix, Double>>
)

object SiPrefixCalculator {
    fun convert(
        rawValue: String,
        fromPrefix: SiPrefix,
        toPrefix: SiPrefix
    ): DomainResult<SiPrefixOutput> {
        val value = when (val r = InputValidator.parseFiniteDouble(rawValue, "Value")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val baseValue = value * fromPrefix.factor
        val converted = baseValue / toPrefix.factor
        if (!converted.isFinite()) {
            return DomainResult.Error("Converted value exceeds finite range.")
        }
        val table = SiPrefix.entries.map { prefix ->
            prefix to (baseValue / prefix.factor)
        }
        return DomainResult.Success(
            SiPrefixOutput(
                inputValue = value,
                fromPrefix = fromPrefix,
                toPrefix = toPrefix,
                convertedValue = converted,
                allPrefixes = table
            )
        )
    }
}
