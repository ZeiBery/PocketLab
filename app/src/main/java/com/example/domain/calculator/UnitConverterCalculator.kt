package com.example.domain.calculator

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.core.units.NumberFormatter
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
            UnitDef("len_mm", "mm", "Milimeter", "Millimeter", UnitCategory.LENGTH, 0.001),
            UnitDef("len_cm", "cm", "Sentimeter", "Centimeter", UnitCategory.LENGTH, 0.01),
            UnitDef("len_m", "m", "Meter", "Meter", UnitCategory.LENGTH, 1.0),
            UnitDef("len_km", "km", "Kilometer", "Kilometer", UnitCategory.LENGTH, 1000.0),
            UnitDef("len_in", "in", "Inci", "Inch", UnitCategory.LENGTH, 0.0254),
            UnitDef("len_ft", "ft", "Kaki", "Foot", UnitCategory.LENGTH, 0.3048),
            UnitDef("len_yd", "yd", "Yard", "Yard", UnitCategory.LENGTH, 0.9144),
            UnitDef("len_mi", "mi", "Mil", "Mile", UnitCategory.LENGTH, 1609.344)
        ),
        UnitCategory.MASS to listOf(
            UnitDef("mass_mg", "mg", "Miligram", "Milligram", UnitCategory.MASS, 1e-6),
            UnitDef("mass_g", "g", "Gram", "Gram", UnitCategory.MASS, 0.001),
            UnitDef("mass_kg", "kg", "Kilogram", "Kilogram", UnitCategory.MASS, 1.0),
            UnitDef("mass_t", "t", "Ton Metrik", "Metric Ton", UnitCategory.MASS, 1000.0),
            UnitDef("mass_oz", "oz", "Ons (oz)", "Ounce", UnitCategory.MASS, 0.028349523125),
            UnitDef("mass_lb", "lb", "Pon (lb)", "Pound", UnitCategory.MASS, 0.45359237)
        ),
        UnitCategory.TIME to listOf(
            UnitDef("time_ms", "ms", "Milidetik", "Millisecond", UnitCategory.TIME, 0.001),
            UnitDef("time_s", "s", "Detik", "Second", UnitCategory.TIME, 1.0),
            UnitDef("time_min", "min", "Menit", "Minute", UnitCategory.TIME, 60.0),
            UnitDef("time_h", "h", "Jam", "Hour", UnitCategory.TIME, 3600.0),
            UnitDef("time_d", "d", "Hari", "Day", UnitCategory.TIME, 86400.0)
        ),
        UnitCategory.TEMPERATURE to listOf(
            UnitDef("temp_c", "°C", "Celcius", "Celsius", UnitCategory.TEMPERATURE, 1.0),
            UnitDef("temp_f", "°F", "Fahrenheit", "Fahrenheit", UnitCategory.TEMPERATURE, 1.0),
            UnitDef("temp_k", "K", "Kelvin", "Kelvin", UnitCategory.TEMPERATURE, 1.0)
        ),
        UnitCategory.PRESSURE to listOf(
            UnitDef("pres_pa", "Pa", "Pascal", "Pascal", UnitCategory.PRESSURE, 1.0),
            UnitDef("pres_kpa", "kPa", "Kilopascal", "Kilopascal", UnitCategory.PRESSURE, 1_000.0),
            UnitDef("pres_bar", "bar", "Bar", "Bar", UnitCategory.PRESSURE, 100_000.0),
            UnitDef("pres_atm", "atm", "Atmosfer", "Atmosphere", UnitCategory.PRESSURE, 101_325.0),
            UnitDef("pres_psi", "psi", "PSI (lbf/in²)", "PSI (lbf/in²)", UnitCategory.PRESSURE, 6894.757293168)
        ),
        UnitCategory.ELECTRICAL to listOf(
            UnitDef("cap_pf", "pF", "Pikofarad", "Picofarad", UnitCategory.ELECTRICAL, 1e-12, "Kapasitansi", "Capacitance"),
            UnitDef("cap_nf", "nF", "Nanofarad", "Nanofarad", UnitCategory.ELECTRICAL, 1e-9, "Kapasitansi", "Capacitance"),
            UnitDef("cap_uf", "µF", "Mikrofarad", "Microfarad", UnitCategory.ELECTRICAL, 1e-6, "Kapasitansi", "Capacitance"),
            UnitDef("cap_mf", "mF", "Milifarad", "Millifarad", UnitCategory.ELECTRICAL, 1e-3, "Kapasitansi", "Capacitance"),
            UnitDef("cap_f", "F", "Farad", "Farad", UnitCategory.ELECTRICAL, 1.0, "Kapasitansi", "Capacitance"),
            UnitDef("freq_hz", "Hz", "Hertz", "Hertz", UnitCategory.ELECTRICAL, 1.0, "Frekuensi", "Frequency"),
            UnitDef("freq_khz", "kHz", "Kilohertz", "Kilohertz", UnitCategory.ELECTRICAL, 1e3, "Frekuensi", "Frequency"),
            UnitDef("freq_mhz", "MHz", "Megahertz", "Megahertz", UnitCategory.ELECTRICAL, 1e6, "Frekuensi", "Frequency"),
            UnitDef("freq_ghz", "GHz", "Gigahertz", "Gigahertz", UnitCategory.ELECTRICAL, 1e9, "Frekuensi", "Frequency"),
            UnitDef("ind_uh", "µH", "Mikrohenry", "Microhenry", UnitCategory.ELECTRICAL, 1e-6, "Induktansi", "Inductance"),
            UnitDef("ind_mh", "mH", "Milihenry", "Millihenry", UnitCategory.ELECTRICAL, 1e-3, "Induktansi", "Inductance"),
            UnitDef("ind_h", "H", "Henry", "Henry", UnitCategory.ELECTRICAL, 1.0, "Induktansi", "Inductance"),
            UnitDef("chg_c", "C", "Coulomb", "Coulomb", UnitCategory.ELECTRICAL, 1.0, "Muatan", "Charge"),
            UnitDef("chg_mah", "mAh", "Miliampere-jam", "Milliampere-hour", UnitCategory.ELECTRICAL, 3.6, "Muatan", "Charge"),
            UnitDef("chg_ah", "Ah", "Ampere-jam", "Ampere-hour", UnitCategory.ELECTRICAL, 3600.0, "Muatan", "Charge")
        )
    )

    fun compatibleTargets(source: UnitDef): List<UnitDef> {
        val all = unitsByCategory[source.category].orEmpty()
        return if (source.subGroupEn.isNotEmpty()) {
            all.filter { it.subGroupEn == source.subGroupEn }
        } else {
            all
        }
    }

    fun convert(
        rawValue: String,
        fromUnit: UnitDef,
        toUnit: UnitDef,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<UnitConversionOutput> {
        if (fromUnit.category != toUnit.category || fromUnit.subGroupEn != toUnit.subGroupEn) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Tidak dapat mengonversi satuan yang tidak kompatibel (${fromUnit.symbol} ke ${toUnit.symbol}).",
                    "Cannot convert incompatible units (${fromUnit.symbol} to ${toUnit.symbol})."
                )
            )
        }

        val value = when (val r = InputValidator.parseFiniteDouble(rawValue, tr(locale, "Nilai", "Value"), locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (fromUnit.category == UnitCategory.TEMPERATURE) {
            val celsius = when (fromUnit.id) {
                "temp_c" -> value
                "temp_f" -> (value - 32.0) * 5.0 / 9.0
                "temp_k" -> value - 273.15
                else -> return DomainResult.Error(tr(locale, "Satuan suhu tidak didukung.", "Unsupported temperature unit."))
            }
            if (celsius < -273.15) {
                return DomainResult.Error(
                    tr(
                        locale,
                        "Suhu tidak boleh berada di bawah nol mutlak (-273,15 °C / 0 K).",
                        "Temperature cannot be below absolute zero (-273.15 °C / 0 K)."
                    )
                )
            }
            val result = when (toUnit.id) {
                "temp_c" -> celsius
                "temp_f" -> (celsius * 9.0 / 5.0) + 32.0
                "temp_k" -> celsius + 273.15
                else -> return DomainResult.Error(tr(locale, "Satuan tujuan suhu tidak didukung.", "Unsupported temperature target unit."))
            }
            val hint = when (fromUnit.id to toUnit.id) {
                "temp_c" to "temp_f" -> "°F = (°C × 9/5) + 32"
                "temp_f" to "temp_c" -> "°C = (°F − 32) × 5/9"
                "temp_c" to "temp_k" -> "K = °C + 273.15"
                "temp_k" to "temp_c" -> "°C = K − 273.15"
                "temp_f" to "temp_k" -> "K = (°F − 32) × 5/9 + 273.15"
                "temp_k" to "temp_f" -> "°F = (K − 273.15) × 9/5 + 32"
                else -> tr(locale, "Konversi identitas (1:1)", "Identity conversion (1:1)")
            }
            return DomainResult.Success(UnitConversionOutput(value, fromUnit, toUnit, result, hint))
        }

        val baseValue = value * fromUnit.toBaseFactor
        val result = baseValue / toUnit.toBaseFactor
        if (!result.isFinite()) {
            return DomainResult.Error(tr(locale, "Nilai hasil konversi melebihi batas numerik.", "Converted value exceeds finite range."))
        }
        val factor = fromUnit.toBaseFactor / toUnit.toBaseFactor
        val hint = "1 ${fromUnit.symbol} = ${NumberFormatter.formatGeneral(factor, locale)} ${toUnit.symbol}"
        return DomainResult.Success(UnitConversionOutput(value, fromUnit, toUnit, result, hint))
    }
}
