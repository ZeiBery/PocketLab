package com.example.domain.calculator

import com.example.core.units.PowerUnit
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator

// 1. Energy Calculator
enum class DurationUnit(val label: String, val toHours: Double) {
    MINUTES("min", 1.0 / 60.0),
    HOURS("h", 1.0)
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
        durationUnit: DurationUnit
    ): DomainResult<EnergyOutput> {
        val pVal = when (val r = InputValidator.parseFiniteDouble(powerRaw, "Power")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val dVal = when (val r = InputValidator.parseFiniteDouble(durationRaw, "Duration")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        if (pVal < 0.0) return DomainResult.Error("Power cannot be negative.")
        if (dVal < 0.0) return DomainResult.Error("Duration cannot be negative.")

        val watts = pVal * powerUnit.toWatts
        val hours = dVal * durationUnit.toHours
        val wh = watts * hours
        val kwh = wh / 1000.0
        val joules = watts * hours * 3600.0
        val kj = joules / 1000.0

        if (!wh.isFinite() || !joules.isFinite()) {
            return DomainResult.Error("Energy value exceeds finite range.")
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
        currencyLabel: String
    ): DomainResult<ElectricityCostOutput> {
        val watts = when (val r = InputValidator.parseFiniteDouble(powerWattsRaw, "Power (W)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val hoursPerDay = when (val r = InputValidator.parseFiniteDouble(hoursPerDayRaw, "Hours per day")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val days = when (val r = InputValidator.parseFiniteDouble(daysRaw, "Number of days")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val tariff = when (val r = InputValidator.parseFiniteDouble(tariffPerKwhRaw, "Tariff per kWh")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (watts < 0.0) return DomainResult.Error("Power cannot be negative.")
        if (hoursPerDay !in 0.0..24.0) return DomainResult.Error("Hours per day must be between 0 and 24.")
        if (days < 0.0) return DomainResult.Error("Number of days cannot be negative.")
        if (tariff < 0.0) return DomainResult.Error("Tariff cannot be negative.")

        val dailyKwh = (watts * hoursPerDay) / 1000.0
        val totalKwh = dailyKwh * days
        val cost = totalKwh * tariff
        if (!cost.isFinite()) return DomainResult.Error("Calculated cost exceeds finite range.")

        return DomainResult.Success(
            ElectricityCostOutput(
                dailyKwh = dailyKwh,
                totalKwh = totalKwh,
                estimatedCost = cost,
                currencyLabel = currencyLabel.ifBlank { "Currency" }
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
        efficiencyPercentRaw: String
    ): DomainResult<BatteryRuntimeOutput> {
        val cap = when (val r = InputValidator.parseFiniteDouble(capacityRaw, "Battery Capacity")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val load = when (val r = InputValidator.parseFiniteDouble(loadCurrentRaw, "Load Current")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val eff = when (val r = InputValidator.parseFiniteDouble(efficiencyPercentRaw, "Usable Efficiency (%)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (cap <= 0.0) return DomainResult.Error("Battery capacity must be greater than zero.")
        if (load <= 0.0) return DomainResult.Error("Load current must be greater than zero.")
        if (eff <= 0.0 || eff > 100.0) {
            return DomainResult.Error("Usable efficiency must be between 1% and 100%.")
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
            if (days > 0) append("${days}d ")
            append("${hours}h ${mins}m")
        }

        return DomainResult.Success(
            BatteryRuntimeOutput(
                idealHours = idealHours,
                estimatedHours = estimatedHours,
                formattedDuration = readable,
                efficiencyPercent = eff,
                assumptions = "Assumes constant DC load current, nominal cell voltage, and ${eff.toInt()}% usable capacity factor accounting for Peukert/converter losses and cutoff voltage."
            )
        )
    }
}

// 4. Voltage Drop Calculator
enum class ConductorMaterial(val label: String, val resistivityOhmMm2PerM: Double) {
    COPPER("Copper (Cu)", 0.01724),
    ALUMINUM("Aluminum (Al)", 0.02826)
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
        material: ConductorMaterial
    ): DomainResult<VoltageDropOutput> {
        val vSys = when (val r = InputValidator.parseFiniteDouble(systemVoltageRaw, "System Voltage (V)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val current = when (val r = InputValidator.parseFiniteDouble(currentRaw, "Load Current (A)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val lengthM = when (val r = InputValidator.parseFiniteDouble(oneWayLengthMetersRaw, "One-Way Cable Length (m)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val areaMm2 = when (val r = InputValidator.parseFiniteDouble(crossSectionMm2Raw, "Wire Cross-Section (mm²)")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (vSys <= 0.0) return DomainResult.Error("System voltage must be greater than zero.")
        if (current < 0.0) return DomainResult.Error("Load current cannot be negative.")
        if (lengthM < 0.0) return DomainResult.Error("Cable length cannot be negative.")
        if (areaMm2 <= 0.0) return DomainResult.Error("Wire cross-section must be greater than zero.")

        // DC 2-wire loop length = 2 * oneWayLength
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
                assumptions = "2-wire DC loop (2 × length) using ${material.label} resistivity ρ = ${material.resistivityOhmMm2PerM} Ω·mm²/m at 20°C. Recommended drop is ≤ 3% (branch) / ≤ 5% (total)."
            )
        )
    }
}
