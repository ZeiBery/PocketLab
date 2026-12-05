package com.example.domain.calculator

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.core.units.PowerUnit
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator

// 1. Energy Calculator
enum class DurationUnit(val labelId: String, val labelEn: String, val symbol: String, val toHours: Double) {
    MINUTES("Menit (min)", "Minutes (min)", "min", 1.0 / 60.0),
    HOURS("Jam (h)", "Hours (h)", "h", 1.0);

    fun label(locale: AppLocale = AppLocale.EN): String = tr(locale, labelId, labelEn)
}

data class EnergyOutput(
    val wattHours: Double,
    val kilowattHours: Double,
    val joules: Double,
    val kilojoules: Double
)

object EnergyCalculator {
    fun calculate(
        powerRaw: String,
        powerUnit: PowerUnit,
        durationRaw: String,
        durationUnit: DurationUnit,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<EnergyOutput> {
        val pVal = when (val r = InputValidator.parseFiniteDouble(powerRaw, tr(locale, "Daya", "Power"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val dVal = when (val r = InputValidator.parseFiniteDouble(durationRaw, tr(locale, "Durasi", "Duration"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        if (pVal < 0.0) return DomainResult.Error(tr(locale, "Daya tidak boleh negatif.", "Power cannot be negative."))
        if (dVal < 0.0) return DomainResult.Error(tr(locale, "Durasi tidak boleh negatif.", "Duration cannot be negative."))

        val watts = pVal * powerUnit.toWatts
        val hours = dVal * durationUnit.toHours
        val wh = watts * hours
        val kwh = wh / 1000.0
        val joules = watts * hours * 3600.0
        val kj = joules / 1000.0

        if (!wh.isFinite() || !joules.isFinite()) {
            return DomainResult.Error(tr(locale, "Nilai energi melebihi batas numerik.", "Energy value exceeds finite range."))
        }
        return DomainResult.Success(EnergyOutput(wh, kwh, joules, kj))
    }
}

// 2. Electricity Cost Calculator
data class ElectricityCostOutput(
    val dailyKwh: Double,
    val totalKwh: Double,
    val estimatedCost: Double,
    val currencyLabel: String
)

object ElectricityCostCalculator {
    fun calculate(
        powerWattsRaw: String,
        hoursPerDayRaw: String,
        daysRaw: String,
        tariffPerKwhRaw: String,
        currencyLabel: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<ElectricityCostOutput> {
        val watts = when (val r = InputValidator.parseFiniteDouble(powerWattsRaw, tr(locale, "Daya (W)", "Power (W)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val hoursPerDay = when (val r = InputValidator.parseFiniteDouble(hoursPerDayRaw, tr(locale, "Jam per hari", "Hours per day"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val days = when (val r = InputValidator.parseFiniteDouble(daysRaw, tr(locale, "Jumlah hari", "Number of days"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val tariff = when (val r = InputValidator.parseFiniteDouble(tariffPerKwhRaw, tr(locale, "Tarif per kWh", "Tariff per kWh"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (watts < 0.0) return DomainResult.Error(tr(locale, "Daya tidak boleh negatif.", "Power cannot be negative."))
        if (hoursPerDay !in 0.0..24.0) return DomainResult.Error(tr(locale, "Jam per hari harus antara 0 hingga 24.", "Hours per day must be between 0 and 24."))
        if (days < 0.0) return DomainResult.Error(tr(locale, "Jumlah hari tidak boleh negatif.", "Number of days cannot be negative."))
        if (tariff < 0.0) return DomainResult.Error(tr(locale, "Tarif tidak boleh negatif.", "Tariff cannot be negative."))

        val dailyKwh = (watts * hoursPerDay) / 1000.0
        val totalKwh = dailyKwh * days
        val cost = totalKwh * tariff
        if (!cost.isFinite()) return DomainResult.Error(tr(locale, "Hasil biaya melebihi batas numerik.", "Calculated cost exceeds finite range."))

        return DomainResult.Success(
            ElectricityCostOutput(
                dailyKwh = dailyKwh,
                totalKwh = totalKwh,
                estimatedCost = cost,
                currencyLabel = currencyLabel.ifBlank { tr(locale, "Mata Uang", "Currency") }
            )
        )
    }
}

// 3. Battery Runtime Estimator
enum class BatteryCapacityUnit(val symbol: String, val toMah: Double) {
    MAH("mAh", 1.0),
    AH("Ah", 1000.0)
}

enum class LoadCurrentUnit(val symbol: String, val toMa: Double) {
    MA("mA", 1.0),
    A("A", 1000.0)
}

data class BatteryRuntimeOutput(
    val idealHours: Double,
    val estimatedHours: Double,
    val formattedDuration: String,
    val efficiencyPercent: Double,
    val assumptions: String
)

object BatteryRuntimeCalculator {
    fun calculate(
        capacityRaw: String,
        capacityUnit: BatteryCapacityUnit,
        loadCurrentRaw: String,
        loadUnit: LoadCurrentUnit,
        efficiencyPercentRaw: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<BatteryRuntimeOutput> {
        val cap = when (val r = InputValidator.parseFiniteDouble(capacityRaw, tr(locale, "Kapasitas Baterai", "Battery Capacity"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val load = when (val r = InputValidator.parseFiniteDouble(loadCurrentRaw, tr(locale, "Arus Beban", "Load Current"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val eff = when (val r = InputValidator.parseFiniteDouble(efficiencyPercentRaw, tr(locale, "Efisiensi Terpakai (%)", "Usable Efficiency (%)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (cap <= 0.0) return DomainResult.Error(tr(locale, "Kapasitas baterai harus lebih besar dari nol.", "Battery capacity must be greater than zero."))
        if (load <= 0.0) return DomainResult.Error(tr(locale, "Arus beban harus lebih besar dari nol.", "Load current must be greater than zero."))
        if (eff <= 0.0 || eff > 100.0) {
            return DomainResult.Error(tr(locale, "Efisiensi terpakai harus antara 1% dan 100%.", "Usable efficiency must be between 1% and 100%."))
        }

        val capMah = cap * capacityUnit.toMah
        val loadMa = load * loadUnit.toMa
        val idealHours = capMah / loadMa
        val estimatedHours = idealHours * (eff / 100.0)

        val totalMinutes = (estimatedHours * 60.0).toLong()
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val mins = totalMinutes % 60
        val readable = buildString {
            if (days > 0) append(if (locale == AppLocale.ID) "${days}h " else "${days}d ")
            append(if (locale == AppLocale.ID) "${hours}j ${mins}m" else "${hours}h ${mins}m")
        }

        return DomainResult.Success(
            BatteryRuntimeOutput(
                idealHours = idealHours,
                estimatedHours = estimatedHours,
                formattedDuration = readable,
                efficiencyPercent = eff,
                assumptions = tr(
                    locale,
                    "Mengasumsikan arus beban DC konstan, tegangan sel nominal, dan faktor kapasitas terpakai ${eff.toInt()}% untuk rugi konverter dan batas cutoff tegangan.",
                    "Assumes constant DC load current, nominal cell voltage, and ${eff.toInt()}% usable capacity factor accounting for Peukert/converter losses and cutoff voltage."
                )
            )
        )
    }
}

// 4. Voltage Drop Calculator
enum class ConductorMaterial(val labelId: String, val labelEn: String, val resistivityOhmMm2PerM: Double) {
    COPPER("Tembaga (Cu)", "Copper (Cu)", 0.01724),
    ALUMINUM("Aluminium (Al)", "Aluminum (Al)", 0.02826);

    fun label(locale: AppLocale = AppLocale.EN): String = tr(locale, labelId, labelEn)
}

data class VoltageDropOutput(
    val voltageDropVolts: Double,
    val dropPercent: Double,
    val loadVoltageVolts: Double,
    val wireResistanceOhms: Double,
    val isHighDropWarning: Boolean,
    val assumptions: String
)

object VoltageDropCalculator {
    fun calculate(
        systemVoltageRaw: String,
        currentRaw: String,
        oneWayLengthMetersRaw: String,
        crossSectionMm2Raw: String,
        material: ConductorMaterial,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<VoltageDropOutput> {
        val vSys = when (val r = InputValidator.parseFiniteDouble(systemVoltageRaw, tr(locale, "Tegangan Sistem (V)", "System Voltage (V)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val current = when (val r = InputValidator.parseFiniteDouble(currentRaw, tr(locale, "Arus Beban (A)", "Load Current (A)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val lengthM = when (val r = InputValidator.parseFiniteDouble(oneWayLengthMetersRaw, tr(locale, "Panjang Kabel Satu Arah (m)", "One-Way Cable Length (m)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val areaMm2 = when (val r = InputValidator.parseFiniteDouble(crossSectionMm2Raw, tr(locale, "Luas Penampang Kabel (mm²)", "Wire Cross-Section (mm²)"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (vSys <= 0.0) return DomainResult.Error(tr(locale, "Tegangan sistem harus lebih besar dari nol.", "System voltage must be greater than zero."))
        if (current < 0.0) return DomainResult.Error(tr(locale, "Arus beban tidak boleh negatif.", "Load current cannot be negative."))
        if (lengthM < 0.0) return DomainResult.Error(tr(locale, "Panjang kabel tidak boleh negatif.", "Cable length cannot be negative."))
        if (areaMm2 <= 0.0) return DomainResult.Error(tr(locale, "Luas penampang kabel harus lebih besar dari nol.", "Wire cross-section must be greater than zero."))

        val loopResistance = (2.0 * lengthM * material.resistivityOhmMm2PerM) / areaMm2
        val vDrop = current * loopResistance
        val dropPct = (vDrop / vSys) * 100.0
        val vLoad = (vSys - vDrop).coerceAtLeast(0.0)

        return DomainResult.Success(
            VoltageDropOutput(
                voltageDropVolts = vDrop,
                dropPercent = dropPct,
                loadVoltageVolts = vLoad,
                wireResistanceOhms = loopResistance,
                isHighDropWarning = dropPct > 3.0,
                assumptions = tr(
                    locale,
                    "Loop DC 2-kawat (2 × panjang) memakai resistivitas ${material.label(locale)} ρ = ${material.resistivityOhmMm2PerM} Ω·mm²/m pada 20°C. Batas aman umum ≤ 3% (cabang) / ≤ 5% (total).",
                    "2-wire DC loop (2 × length) using ${material.label(locale)} resistivity ρ = ${material.resistivityOhmMm2PerM} Ω·mm²/m at 20°C. Recommended drop is ≤ 3% (branch) / ≤ 5% (total)."
                )
            )
        )
    }
}
