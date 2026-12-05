package com.example.domain.calculator

import com.example.core.units.UnitCategory
import com.example.core.units.UnitDef
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator

data class UnitConversionOutput(
    val inputValue: Double,
    val fromUnit: UnitDef,
    val toUnit: UnitDef,
    val outputValue: Double,
    val formulaHint: String
)

object UnitConverterCalculator {

    val unitsByCategory: Map<UnitCategory, List<UnitDef>> = mapOf(
        UnitCategory.LENGTH to listOf(
            UnitDef("len_mm", "mm", "Millimeter", UnitCategory.LENGTH, 0.001),
            UnitDef("len_cm", "cm", "Centimeter", UnitCategory.LENGTH, 0.01),
            UnitDef("len_m", "m", "Meter", UnitCategory.LENGTH, 1.0),
            UnitDef("len_km", "km", "Kilometer", UnitCategory.LENGTH, 1000.0),
            UnitDef("len_in", "in", "Inch", UnitCategory.LENGTH, 0.0254),
            UnitDef("len_ft", "ft", "Foot", UnitCategory.LENGTH, 0.3048),
            UnitDef("len_yd", "yd", "Yard", UnitCategory.LENGTH, 0.9144),
            UnitDef("len_mi", "mi", "Mile", UnitCategory.LENGTH, 1609.344)
        ),
        UnitCategory.MASS to listOf(
            UnitDef("mass_mg", "mg", "Milligram", UnitCategory.MASS, 1e-6),
            UnitDef("mass_g", "g", "Gram", UnitCategory.MASS, 0.001),
            UnitDef("mass_kg", "kg", "Kilogram", UnitCategory.MASS, 1.0),
            UnitDef("mass_t", "t", "Metric Ton", UnitCategory.MASS, 1000.0),
            UnitDef("mass_oz", "oz", "Ounce", UnitCategory.MASS, 0.028349523125),
            UnitDef("mass_lb", "lb", "Pound", UnitCategory.MASS, 0.45359237)
        ),
        UnitCategory.TIME to listOf(
            UnitDef("time_ms", "ms", "Millisecond", UnitCategory.TIME, 0.001),
            UnitDef("time_s", "s", "Second", UnitCategory.TIME, 1.0),
            UnitDef("time_min", "min", "Minute", UnitCategory.TIME, 60.0),
            UnitDef("time_h", "h", "Hour", UnitCategory.TIME, 3600.0),
            UnitDef("time_d", "d", "Day", UnitCategory.TIME, 86400.0)
        ),
        UnitCategory.TEMPERATURE to listOf(
            UnitDef("temp_c", "°C", "Celsius", UnitCategory.TEMPERATURE, 1.0),
            UnitDef("temp_f", "°F", "Fahrenheit", UnitCategory.TEMPERATURE, 1.0),
            UnitDef("temp_k", "K", "Kelvin", UnitCategory.TEMPERATURE, 1.0)
        ),
        UnitCategory.PRESSURE to listOf(
            UnitDef("pres_pa", "Pa", "Pascal", UnitCategory.PRESSURE, 1.0),
            UnitDef("pres_kpa", "kPa", "Kilopascal", UnitCategory.PRESSURE, 1_000.0),
            UnitDef("pres_bar", "bar", "Bar", UnitCategory.PRESSURE, 100_000.0),
            UnitDef("pres_atm", "atm", "Atmosphere", UnitCategory.PRESSURE, 101_325.0),
            UnitDef("pres_psi", "psi", "PSI (lbf/in²)", UnitCategory.PRESSURE, 6894.757293168)
        ),
        UnitCategory.ELECTRICAL to listOf(
            // Capacitance
            UnitDef("cap_pf", "pF", "Picofarad", UnitCategory.ELECTRICAL, 1e-12, "Capacitance"),
            UnitDef("cap_nf", "nF", "Nanofarad", UnitCategory.ELECTRICAL, 1e-9, "Capacitance"),
            UnitDef("cap_uf", "µF", "Microfarad", UnitCategory.ELECTRICAL, 1e-6, "Capacitance"),
            UnitDef("cap_mf", "mF", "Millifarad", UnitCategory.ELECTRICAL, 1e-3, "Capacitance"),
            UnitDef("cap_f", "F", "Farad", UnitCategory.ELECTRICAL, 1.0, "Capacitance"),
            // Frequency
            UnitDef("freq_hz", "Hz", "Hertz", UnitCategory.ELECTRICAL, 1.0, "Frequency"),
            UnitDef("freq_khz", "kHz", "Kilohertz", UnitCategory.ELECTRICAL, 1e3, "Frequency"),
            UnitDef("freq_mhz", "MHz", "Megahertz", UnitCategory.ELECTRICAL, 1e6, "Frequency"),
            UnitDef("freq_ghz", "GHz", "Gigahertz", UnitCategory.ELECTRICAL, 1e9, "Frequency"),
            // Inductance
            UnitDef("ind_uh", "µH", "Microhenry", UnitCategory.ELECTRICAL, 1e-6, "Inductance"),
            UnitDef("ind_mh", "mH", "Millihenry", UnitCategory.ELECTRICAL, 1e-3, "Inductance"),
            UnitDef("ind_h", "H", "Henry", UnitCategory.ELECTRICAL, 1.0, "Inductance"),
            // Charge
            UnitDef("chg_c", "C", "Coulomb", UnitCategory.ELECTRICAL, 1.0, "Charge"),
            UnitDef("chg_mah", "mAh", "Milliampere-hour", UnitCategory.ELECTRICAL, 3.6, "Charge"),
            UnitDef("chg_ah", "Ah", "Ampere-hour", UnitCategory.ELECTRICAL, 3600.0, "Charge")
        )
    )

    fun compatibleTargets(source: UnitDef): List<UnitDef> {
        val all = unitsByCategory[source.category].orEmpty()
        return if (source.subGroup.isNotEmpty()) {
            all.filter { it.subGroup == source.subGroup }
        } else {
            all
        }
    }

    fun convert(
        rawValue: String,
        fromUnit: UnitDef,
        toUnit: UnitDef
    ): DomainResult<UnitConversionOutput> {
        if (fromUnit.category != toUnit.category || fromUnit.subGroup != toUnit.subGroup) {
            return DomainResult.Error("Cannot convert incompatible units (${fromUnit.symbol} to ${toUnit.symbol}).")
        }

        val value = when (val r = InputValidator.parseFiniteDouble(rawValue, "Value")) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (fromUnit.category == UnitCategory.TEMPERATURE) {
            // BR-UNIT-002: Temperature conversion with proper offsets
            val celsius = when (fromUnit.id) {
                "temp_c" -> value
                "temp_f" -> (value - 32.0) * 5.0 / 9.0
                "temp_k" -> value - 273.15
                else -> return DomainResult.Error("Unsupported temperature unit.")
            }
            if (celsius < -273.15) {
                return DomainResult.Error("Temperature cannot be below absolute zero (-273.15 °C / 0 K).")
            }
            val result = when (toUnit.id) {
                "temp_c" -> celsius
                "temp_f" -> (celsius * 9.0 / 5.0) + 32.0
                "temp_k" -> celsius + 273.15
                else -> return DomainResult.Error("Unsupported temperature target unit.")
            }
            val hint = when (fromUnit.id to toUnit.id) {
                "temp_c" to "temp_f" -> "°F = (°C × 9/5) + 32"
                "temp_f" to "temp_c" -> "°C = (°F − 32) × 5/9"
                "temp_c" to "temp_k" -> "K = °C + 273.15"
                "temp_k" to "temp_c" -> "°C = K − 273.15"
                "temp_f" to "temp_k" -> "K = (°F − 32) × 5/9 + 273.15"
                "temp_k" to "temp_f" -> "°F = (K − 273.15) × 9/5 + 32"
                else -> "Identity conversion (1:1)"
            }
            return DomainResult.Success(UnitConversionOutput(value, fromUnit, toUnit, result, hint))
        }

        val baseValue = value * fromUnit.toBaseFactor
        val result = baseValue / toUnit.toBaseFactor
        if (!result.isFinite()) {
            return DomainResult.Error("Converted value exceeds finite range.")
        }
        val factor = fromUnit.toBaseFactor / toUnit.toBaseFactor
        val hint = "1 ${fromUnit.symbol} = ${com.example.core.units.NumberFormatter.formatGeneral(factor)} ${toUnit.symbol}"
        return DomainResult.Success(UnitConversionOutput(value, fromUnit, toUnit, result, hint))
    }
}
