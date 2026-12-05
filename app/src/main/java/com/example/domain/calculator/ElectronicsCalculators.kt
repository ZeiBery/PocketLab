package com.example.domain.calculator

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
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
        resistanceUnit: ResistanceUnit,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<OhmsLawOutput> {
        val vOpt = when (val res = InputValidator.parseOptionalDouble(voltageRaw, tr(locale, "Tegangan (V)", "Voltage (V)"), locale)) {
            is DomainResult.Error -> return res
            is DomainResult.Success -> res.data
        }
        val iOpt = when (val res = InputValidator.parseOptionalDouble(currentRaw, tr(locale, "Arus (I)", "Current (I)"), locale)) {
            is DomainResult.Error -> return res
            is DomainResult.Success -> res.data
        }
        val rOpt = when (val res = InputValidator.parseOptionalDouble(resistanceRaw, tr(locale, "Resistansi (R)", "Resistance (R)"), locale)) {
            is DomainResult.Error -> return res
            is DomainResult.Success -> res.data
        }

        val providedCount = listOfNotNull(vOpt, iOpt, rOpt).size
        if (providedCount != 2) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Masukkan tepat dua nilai yang diketahui dan kosongkan satu kolom yang ingin dicari.",
                    "Enter exactly two known values and leave the unknown field empty."
                )
            )
        }

        return when {
            vOpt == null && iOpt != null && rOpt != null -> {
                if (iOpt < 0.0) return DomainResult.Error(tr(locale, "Arus (I) tidak boleh negatif pada Hukum Ohm DC pasif.", "Current (I) cannot be negative for passive DC Ohm's Law."))
                if (rOpt < 0.0) return DomainResult.Error(tr(locale, "Resistansi (R) tidak boleh negatif.", "Resistance (R) cannot be negative."))
                val i = iOpt * currentUnit.toAmps
                val r = rOpt * resistanceUnit.toOhms
                val v = i * r
                val p = v * i
                if (!v.isFinite() || !p.isFinite()) return DomainResult.Error(tr(locale, "Hasil kalkulasi melebihi batas numerik.", "Calculated value exceeds finite range."))
                DomainResult.Success(
                    OhmsLawOutput(
                        voltageVolts = v,
                        currentAmps = i,
                        resistanceOhms = r,
                        powerWatts = p,
                        solvedTarget = tr(locale, "Tegangan (V)", "Voltage (V)"),
                        formulaUsed = "V = I × R",
                        explanation = tr(locale, "Diasumsikan beban resistif linear ideal (R konstan terhadap suhu).", "Ideal linear resistive load assumed (constant R regardless of temperature).")
                    )
                )
            }
            iOpt == null && vOpt != null && rOpt != null -> {
                if (vOpt < 0.0) return DomainResult.Error(tr(locale, "Tegangan (V) tidak boleh negatif.", "Voltage (V) cannot be negative here."))
                if (rOpt <= 0.0) return DomainResult.Error(tr(locale, "Resistansi (R) harus lebih besar dari nol untuk menghindari pembagian dengan nol.", "Resistance (R) must be greater than zero to avoid division by zero."))
                val v = vOpt * voltageUnit.toVolts
                val r = rOpt * resistanceUnit.toOhms
                val i = v / r
                val p = v * i
                if (!i.isFinite() || !p.isFinite()) return DomainResult.Error(tr(locale, "Hasil kalkulasi melebihi batas numerik.", "Calculated value exceeds finite range."))
                DomainResult.Success(
                    OhmsLawOutput(
                        voltageVolts = v,
                        currentAmps = i,
                        resistanceOhms = r,
                        powerWatts = p,
                        solvedTarget = tr(locale, "Arus (I)", "Current (I)"),
                        formulaUsed = "I = V / R",
                        explanation = tr(locale, "Diasumsikan rangkaian DC ideal tanpa resistansi internal sumber.", "Ideal DC circuit assumed without internal source resistance.")
                    )
                )
            }
            rOpt == null && vOpt != null && iOpt != null -> {
                if (vOpt < 0.0) return DomainResult.Error(tr(locale, "Tegangan (V) tidak boleh negatif.", "Voltage (V) cannot be negative here."))
                if (iOpt <= 0.0) return DomainResult.Error(tr(locale, "Arus (I) harus lebih besar dari nol untuk menghitung Resistansi.", "Current (I) must be greater than zero to compute Resistance."))
                val v = vOpt * voltageUnit.toVolts
                val i = iOpt * currentUnit.toAmps
                val r = v / i
                val p = v * i
                if (!r.isFinite() || !p.isFinite()) return DomainResult.Error(tr(locale, "Hasil kalkulasi melebihi batas numerik.", "Calculated value exceeds finite range."))
                DomainResult.Success(
                    OhmsLawOutput(
                        voltageVolts = v,
                        currentAmps = i,
                        resistanceOhms = r,
                        powerWatts = p,
                        solvedTarget = tr(locale, "Resistansi (R)", "Resistance (R)"),
                        formulaUsed = "R = V / I",
                        explanation = tr(
                            locale,
                            "Merepresentasikan resistansi DC ekuivalen yang menarik arus ${NumberFormatter.formatGeneral(i, locale)} A pada ${NumberFormatter.formatGeneral(v, locale)} V.",
                            "Represents the equivalent DC resistance drawing ${NumberFormatter.formatGeneral(i, locale)} A at ${NumberFormatter.formatGeneral(v, locale)} V."
                        )
                    )
                )
            }
            else -> DomainResult.Error(tr(locale, "Kosongkan satu kolom untuk dihitung.", "Leave one field empty to solve for it."))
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
        resistanceRaw: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<ElectricalPowerOutput> {
        val pOpt = when (val r = InputValidator.parseOptionalDouble(powerRaw, tr(locale, "Daya (P)", "Power (P)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val vOpt = when (val r = InputValidator.parseOptionalDouble(voltageRaw, tr(locale, "Tegangan (V)", "Voltage (V)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val iOpt = when (val r = InputValidator.parseOptionalDouble(currentRaw, tr(locale, "Arus (I)", "Current (I)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val rOpt = when (val r = InputValidator.parseOptionalDouble(resistanceRaw, tr(locale, "Resistansi (R)", "Resistance (R)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        val count = listOfNotNull(pOpt, vOpt, iOpt, rOpt).size
        if (count != 2) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Masukkan tepat dua nilai yang diketahui (dalam W, V, A, atau Ω) dan kosongkan dua lainnya.",
                    "Enter exactly two known values (in W, V, A, or Ω) and leave the other two empty."
                )
            )
        }
        listOfNotNull(pOpt, vOpt, iOpt, rOpt).forEach {
            if (it < 0.0) return DomainResult.Error(tr(locale, "Nilai daya DC tidak boleh negatif.", "DC power values cannot be negative."))
        }

        return when {
            vOpt != null && iOpt != null -> {
                if (iOpt == 0.0 && vOpt > 0.0) return DomainResult.Error(tr(locale, "Arus tidak boleh nol ketika tegangan bernilai positif pada resistor berhingga.", "Current cannot be zero when voltage is positive across a finite resistor."))
                val p = vOpt * iOpt
                val r = if (iOpt == 0.0) 0.0 else vOpt / iOpt
                DomainResult.Success(ElectricalPowerOutput(p, vOpt, iOpt, r, "P = V × I,  R = V / I", tr(locale, "Relasi daya DC langsung (faktor daya 1).", "Direct DC power relationship (unity power factor).")))
            }
            pOpt != null && vOpt != null -> {
                if (vOpt <= 0.0) return DomainResult.Error(tr(locale, "Tegangan (V) harus lebih besar dari nol.", "Voltage (V) must be greater than zero."))
                if (pOpt == 0.0) return DomainResult.Error(tr(locale, "Daya (P) harus lebih besar dari nol untuk menentukan resistansi berhingga.", "Power (P) must be greater than zero to determine finite resistance."))
                val i = pOpt / vOpt
                val r = (vOpt * vOpt) / pOpt
                DomainResult.Success(ElectricalPowerOutput(pOpt, vOpt, i, r, "I = P / V,  R = V² / P", tr(locale, "Dihitung dari Daya dan Tegangan.", "Solved from Power and Voltage.")))
            }
            pOpt != null && iOpt != null -> {
                if (iOpt <= 0.0) return DomainResult.Error(tr(locale, "Arus (I) harus lebih besar dari nol.", "Current (I) must be greater than zero."))
                val v = pOpt / iOpt
                val r = pOpt / (iOpt * iOpt)
                DomainResult.Success(ElectricalPowerOutput(pOpt, v, iOpt, r, "V = P / I,  R = P / I²", tr(locale, "Dihitung dari Daya dan Arus.", "Solved from Power and Current.")))
            }
            pOpt != null && rOpt != null -> {
                if (rOpt <= 0.0) return DomainResult.Error(tr(locale, "Resistansi (R) harus lebih besar dari nol.", "Resistance (R) must be greater than zero."))
                val v = kotlin.math.sqrt(pOpt * rOpt)
                val i = kotlin.math.sqrt(pOpt / rOpt)
                DomainResult.Success(ElectricalPowerOutput(pOpt, v, i, rOpt, "V = √(P × R),  I = √(P / R)", tr(locale, "Dihitung dari Daya dan Resistansi.", "Solved from Power and Resistance.")))
            }
            vOpt != null && rOpt != null -> {
                if (rOpt <= 0.0) return DomainResult.Error(tr(locale, "Resistansi (R) harus lebih besar dari nol.", "Resistance (R) must be greater than zero."))
                val i = vOpt / rOpt
                val p = (vOpt * vOpt) / rOpt
                DomainResult.Success(ElectricalPowerOutput(p, vOpt, i, rOpt, "P = V² / R,  I = V / R", tr(locale, "Dihitung dari Tegangan dan Resistansi.", "Solved from Voltage and Resistance.")))
            }
            iOpt != null && rOpt != null -> {
                if (rOpt <= 0.0) return DomainResult.Error(tr(locale, "Resistansi (R) harus lebih besar dari nol.", "Resistance (R) must be greater than zero."))
                val v = iOpt * rOpt
                val p = iOpt * iOpt * rOpt
                DomainResult.Success(ElectricalPowerOutput(p, v, iOpt, rOpt, "P = I² × R,  V = I × R", tr(locale, "Dihitung dari Arus dan Resistansi.", "Solved from Current and Resistance.")))
            }
            else -> DomainResult.Error(tr(locale, "Kombinasi input tidak didukung.", "Unsupported input combination."))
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
        r2Unit: ResistanceUnit,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<VoltageDividerOutput> {
        val vIn = when (val r = InputValidator.parseFiniteDouble(vInRaw, tr(locale, "Tegangan Masukan (Vin)", "Input Voltage (Vin)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val r1Val = when (val r = InputValidator.parseFiniteDouble(r1Raw, "R1", locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val r2Val = when (val r = InputValidator.parseFiniteDouble(r2Raw, "R2", locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        if (r1Val < 0.0 || r2Val < 0.0) {
            return DomainResult.Error(tr(locale, "Nilai resistor R1 dan R2 tidak boleh negatif.", "Resistor values R1 and R2 cannot be negative."))
        }
        val r1 = r1Val * r1Unit.toOhms
        val r2 = r2Val * r2Unit.toOhms
        val totalR = r1 + r2
        if (totalR <= 0.0) {
            return DomainResult.Error(tr(locale, "R1 + R2 harus lebih besar dari nol.", "R1 + R2 must be greater than zero."))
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
        valuesWithUnits: List<Pair<String, ResistanceUnit>>,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<ResistorNetworkOutput> {
        if (valuesWithUnits.size < 2) {
            return DomainResult.Error(tr(locale, "Masukkan minimal 2 resistor.", "Provide at least 2 resistors."))
        }
        val ohmsList = mutableListOf<Double>()
        valuesWithUnits.forEachIndexed { idx, (raw, unit) ->
            val parsed = when (val res = InputValidator.parseFiniteDouble(raw, "Resistor R${idx + 1}", locale)) {
                is DomainResult.Error -> return res
                is DomainResult.Success -> res.data
            }
            if (mode == ResistorNetworkMode.PARALLEL && parsed <= 0.0) {
                return DomainResult.Error(tr(locale, "R${idx + 1} harus lebih besar dari nol untuk rangkaian paralel.", "R${idx + 1} must be greater than zero for parallel calculation."))
            }
            if (mode == ResistorNetworkMode.SERIES && parsed < 0.0) {
                return DomainResult.Error(tr(locale, "R${idx + 1} tidak boleh negatif.", "R${idx + 1} cannot be negative."))
            }
            ohmsList.add(parsed * unit.toOhms)
        }

        val total = when (mode) {
            ResistorNetworkMode.SERIES -> ohmsList.sum()
            ResistorNetworkMode.PARALLEL -> {
                val reciprocalSum = ohmsList.sumOf { 1.0 / it }
                if (reciprocalSum <= 0.0 || !reciprocalSum.isFinite()) {
                    return DomainResult.Error(tr(locale, "Jumlah konduktansi paralel tidak valid.", "Invalid parallel conductance sum."))
                }
                1.0 / reciprocalSum
            }
        }
        if (!total.isFinite()) {
            return DomainResult.Error(tr(locale, "Hasil melebihi jangkauan numerik.", "Result exceeds finite range."))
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
        ledCurrentMaRaw: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<LedResistorOutput> {
        val vs = when (val r = InputValidator.parseFiniteDouble(supplyVoltageRaw, tr(locale, "Tegangan Sumber (Vs)", "Supply Voltage (Vs)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val vf = when (val r = InputValidator.parseFiniteDouble(forwardVoltageRaw, tr(locale, "Tegangan Maju LED (Vf)", "LED Forward Voltage (Vf)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val ifMa = when (val r = InputValidator.parseFiniteDouble(ledCurrentMaRaw, tr(locale, "Arus LED Target (If)", "LED Current (If)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (vs <= 0.0) return DomainResult.Error(tr(locale, "Tegangan sumber harus lebih besar dari nol.", "Supply voltage must be greater than zero."))
        if (vf < 0.0) return DomainResult.Error(tr(locale, "Tegangan maju LED tidak boleh negatif.", "LED forward voltage cannot be negative."))
        if (ifMa <= 0.0) return DomainResult.Error(tr(locale, "Arus target LED harus lebih besar dari nol.", "Target LED current must be greater than zero."))
        if (vs <= vf) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Tegangan sumber ($vs V) harus lebih besar dari tegangan maju LED ($vf V).",
                    "Supply voltage ($vs V) must be greater than LED forward voltage ($vf V)."
                )
            )
        }

        val iAmps = ifMa / 1000.0
        val rExact = (vs - vf) / iAmps
        val e24 = findNearestE24UpOrClosest(rExact)
        val actualI = ((vs - vf) / e24) * 1000.0
        val powerW = (vs - vf) * ((vs - vf) / e24)

        val wattageRec = when {
            powerW <= 0.06 -> tr(locale, "1/8 W (0,125 W) atau lebih tinggi", "1/8 W (0.125 W) or higher")
            powerW <= 0.125 -> tr(locale, "1/4 W (0,25 W) standar", "1/4 W (0.25 W) standard")
            powerW <= 0.25 -> tr(locale, "Disarankan 1/2 W (0,5 W)", "1/2 W (0.5 W) recommended")
            powerW <= 0.5 -> tr(locale, "Resistor daya 1 W", "1 W power resistor")
            else -> tr(locale, "Resistor daya 2 W+", "2 W+ power resistor")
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
    val labelId: String,
    val labelEn: String,
    val digit: Int?,
    val multiplier: Double?,
    val tolerancePercent: Double?,
    val colorHex: Long
) {
    BLACK("Hitam", "Black", 0, 1.0, null, 0xFF1E1E1E),
    BROWN("Coklat", "Brown", 1, 10.0, 1.0, 0xFF795548),
    RED("Merah", "Red", 2, 100.0, 2.0, 0xFFD32F2F),
    ORANGE("Oranye", "Orange", 3, 1_000.0, null, 0xFFF57C00),
    YELLOW("Kuning", "Yellow", 4, 10_000.0, null, 0xFFFBC02D),
    GREEN("Hijau", "Green", 5, 100_000.0, 0.5, 0xFF388E3C),
    BLUE("Biru", "Blue", 6, 1_000_000.0, 0.25, 0xFF1976D2),
    VIOLET("Ungu", "Violet", 7, 10_000_000.0, 0.1, 0xFF7B1FA2),
    GREY("Abu-abu", "Grey", 8, 100_000_000.0, 0.05, 0xFF757575),
    WHITE("Putih", "White", 9, 1_000_000_000.0, null, 0xFFF5F5F5),
    GOLD("Emas", "Gold", null, 0.1, 5.0, 0xFFD4AF37),
    SILVER("Perak", "Silver", null, 0.01, 10.0, 0xFFB0BEC5);

    fun label(locale: AppLocale = AppLocale.EN): String = tr(locale, labelId, labelEn)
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
        tolerance: ResistorColor,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<ResistorColorCodeOutput> {
        val d1 = band1.digit ?: return DomainResult.Error(tr(locale, "Warna pita pertama tidak valid.", "Invalid first band color."))
        val d2 = band2.digit ?: return DomainResult.Error(tr(locale, "Warna pita kedua tidak valid.", "Invalid second band color."))
        val mult = multiplier.multiplier ?: return DomainResult.Error(tr(locale, "Pita pengali tidak valid.", "Invalid multiplier band."))
        val tol = tolerance.tolerancePercent ?: return DomainResult.Error(tr(locale, "Pita toleransi tidak valid.", "Invalid tolerance band."))

        val ohms = (d1 * 10 + d2) * mult
        val minOhms = ohms * (1.0 - tol / 100.0)
        val maxOhms = ohms * (1.0 + tol / 100.0)
        return DomainResult.Success(
            ResistorColorCodeOutput(
                resistanceOhms = ohms,
                tolerancePercent = tol,
                minOhms = minOhms,
                maxOhms = maxOhms,
                bandSummary = "${band1.label(locale)} ($d1) • ${band2.label(locale)} ($d2) × ${multiplier.label(locale)} (±$tol%)"
            )
        )
    }

    fun calculate5Band(
        band1: ResistorColor,
        band2: ResistorColor,
        band3: ResistorColor,
        multiplier: ResistorColor,
        tolerance: ResistorColor,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<ResistorColorCodeOutput> {
        val d1 = band1.digit ?: return DomainResult.Error(tr(locale, "Warna pita pertama tidak valid.", "Invalid first band color."))
        val d2 = band2.digit ?: return DomainResult.Error(tr(locale, "Warna pita kedua tidak valid.", "Invalid second band color."))
        val d3 = band3.digit ?: return DomainResult.Error(tr(locale, "Warna pita ketiga tidak valid.", "Invalid third band color."))
        val mult = multiplier.multiplier ?: return DomainResult.Error(tr(locale, "Pita pengali tidak valid.", "Invalid multiplier band."))
        val tol = tolerance.tolerancePercent ?: return DomainResult.Error(tr(locale, "Pita toleransi tidak valid.", "Invalid tolerance band."))

        val ohms = (d1 * 100 + d2 * 10 + d3) * mult
        val minOhms = ohms * (1.0 - tol / 100.0)
        val maxOhms = ohms * (1.0 + tol / 100.0)
        return DomainResult.Success(
            ResistorColorCodeOutput(
                resistanceOhms = ohms,
                tolerancePercent = tol,
                minOhms = minOhms,
                maxOhms = maxOhms,
                bandSummary = "${band1.label(locale)} ($d1) • ${band2.label(locale)} ($d2) • ${band3.label(locale)} ($d3) × ${multiplier.label(locale)} (±$tol%)"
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
    fun decode(rawCode: String, locale: AppLocale = AppLocale.EN): DomainResult<SmdResistorOutput> {
        val code = rawCode.trim().uppercase()
        if (code.isEmpty()) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Masukkan kode resistor SMD (mis. 472, 1002, 4R7, R47).",
                    "Enter an SMD resistor code (e.g. 472, 1002, 4R7, R47)."
                )
            )
        }

        if (code.contains('R')) {
            if (code.count { it == 'R' } > 1) {
                return DomainResult.Error(tr(locale, "Notasi R tidak valid: hanya boleh ada satu penanda desimal 'R'.", "Invalid R-notation: only one 'R' decimal marker is allowed."))
            }
            val normalized = if (code.startsWith("R")) "0.$code".replace("R", "") else code.replace('R', '.')
            if (normalized.endsWith(".")) {
                return DomainResult.Error(tr(locale, "Notasi R tidak valid: tambahkan angka setelah 'R' (mis. 4R7 atau R47).", "Invalid R-notation: add digits after 'R' (e.g. 4R7 or R47)."))
            }
            val ohms = normalized.toDoubleOrNull()
                ?: return DomainResult.Error(tr(locale, "Kode notasi R '$code' tidak valid. Gunakan angka dan 'R' (mis. 4R7 = 4,7 Ω).", "Invalid R-notation code '$code'. Use digits and 'R' (e.g. 4R7 = 4.7 Ω)."))
            if (ohms < 0.0 || !ohms.isFinite()) {
                return DomainResult.Error(tr(locale, "Nilai resistansi di luar jangkauan.", "Resistance value out of range."))
            }
            return DomainResult.Success(
                SmdResistorOutput(
                    code = code,
                    resistanceOhms = ohms,
                    notationType = tr(locale, "Notasi R (Penanda Desimal)", "R-Notation (Decimal Marker)"),
                    breakdown = tr(
                        locale,
                        "'R' menandai titik desimal: $code → $normalized Ω",
                        "'R' represents the decimal point: $code → $normalized Ω"
                    )
                )
            )
        }

        if (code.length == 3 && code.all { it.isDigit() }) {
            val sig = code.substring(0, 2).toInt()
            val exp = code[2].digitToInt()
            val ohms = sig * 10.0.pow(exp)
            return DomainResult.Success(
                SmdResistorOutput(
                    code = code,
                    resistanceOhms = ohms,
                    notationType = tr(locale, "Standar 3-Digit (±5%)", "3-Digit Standard (±5%)"),
                    breakdown = tr(
                        locale,
                        "Digit signifikan = $sig, Pengali = 10^$exp → $sig × ${NumberFormatter.formatGeneral(10.0.pow(exp), locale)} Ω",
                        "Significant digits = $sig, Multiplier = 10^$exp → $sig × ${NumberFormatter.formatGeneral(10.0.pow(exp), locale)} Ω"
                    )
                )
            )
        }

        if (code.length == 4 && code.all { it.isDigit() }) {
            val sig = code.substring(0, 3).toInt()
            val exp = code[3].digitToInt()
            val ohms = sig * 10.0.pow(exp)
            return DomainResult.Success(
                SmdResistorOutput(
                    code = code,
                    resistanceOhms = ohms,
                    notationType = tr(locale, "Presisi 4-Digit (±1%)", "4-Digit Precision (±1%)"),
                    breakdown = tr(
                        locale,
                        "Digit signifikan = $sig, Pengali = 10^$exp → $sig × ${NumberFormatter.formatGeneral(10.0.pow(exp), locale)} Ω",
                        "Significant digits = $sig, Multiplier = 10^$exp → $sig × ${NumberFormatter.formatGeneral(10.0.pow(exp), locale)} Ω"
                    )
                )
            )
        }

        return DomainResult.Error(
            tr(
                locale,
                "Kode SMD '$code' tidak didukung. Masukkan 3 digit (472), 4 digit (1002), atau notasi R (4R7, R22).",
                "Unsupported SMD code '$code'. Enter 3 digits (472), 4 digits (1002), or R-notation (4R7, R22)."
            )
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
        toPrefix: SiPrefix,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<SiPrefixOutput> {
        val value = when (val r = InputValidator.parseFiniteDouble(rawValue, tr(locale, "Nilai", "Value"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val baseValue = value * fromPrefix.factor
        val converted = baseValue / toPrefix.factor
        if (!converted.isFinite()) {
            return DomainResult.Error(tr(locale, "Nilai hasil konversi melebihi batas numerik.", "Converted value exceeds finite range."))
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
