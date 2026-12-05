package com.example.core.units

import com.example.core.localization.AppLocale
import com.example.core.localization.tr

enum class SiPrefix(
    val symbol: String,
    val label: String,
    val factor: Double,
    val exponent: Int
) {
    PICO("p", "Pico (10⁻¹²)", 1e-12, -12),
    NANO("n", "Nano (10⁻⁹)", 1e-9, -9),
    MICRO("µ", "Micro (10⁻⁶)", 1e-6, -6),
    MILLI("m", "Milli (10⁻³)", 1e-3, -3),
    BASE("", "Base (10⁰)", 1.0, 0),
    KILO("k", "Kilo (10³)", 1e3, 3),
    MEGA("M", "Mega (10⁶)", 1e6, 6),
    GIGA("G", "Giga (10⁹)", 1e9, 9)
}

enum class VoltageUnit(val symbol: String, val toVolts: Double) {
    MILLIVOLT("mV", 1e-3),
    VOLT("V", 1.0),
    KILOVOLT("kV", 1e3)
}

enum class CurrentUnit(val symbol: String, val toAmps: Double) {
    MICROAMP("µA", 1e-6),
    MILLIAMP("mA", 1e-3),
    AMP("A", 1.0)
}

enum class ResistanceUnit(val symbol: String, val toOhms: Double) {
    MILLIOHM("mΩ", 1e-3),
    OHM("Ω", 1.0),
    KILOOHM("kΩ", 1e3),
    MEGAOHM("MΩ", 1e6)
}

enum class PowerUnit(val symbol: String, val toWatts: Double) {
    MILLIWATT("mW", 1e-3),
    WATT("W", 1.0),
    KILOWATT("kW", 1e3)
}

enum class UnitCategory(val id: String, val titleId: String, val titleEn: String) {
    LENGTH("length", "Panjang", "Length"),
    MASS("mass", "Massa", "Mass"),
    TIME("time", "Waktu", "Time"),
    TEMPERATURE("temperature", "Suhu", "Temperature"),
    PRESSURE("pressure", "Tekanan", "Pressure"),
    ELECTRICAL("electrical", "Besaran Listrik", "Electrical Quantities");

    fun title(locale: AppLocale): String = tr(locale, titleId, titleEn)
}

data class UnitDef(
    val id: String,
    val symbol: String,
    val nameId: String,
    val nameEn: String,
    val category: UnitCategory,
    val toBaseFactor: Double = 1.0,
    val subGroupId: String = "",
    val subGroupEn: String = ""
) {
    fun name(locale: AppLocale): String = tr(locale, nameId, nameEn)
    fun subGroup(locale: AppLocale): String = tr(locale, subGroupId, subGroupEn)
}
