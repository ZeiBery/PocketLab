package com.example.ui.tools.calculators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.core.units.NumberFormatter
import com.example.core.units.PowerUnit
import com.example.core.validation.DomainResult
import com.example.data.models.CalculationFieldItem
import com.example.domain.calculator.BatteryCapacityUnit
import com.example.domain.calculator.BatteryRuntimeCalculator
import com.example.domain.calculator.BatteryRuntimeOutput
import com.example.domain.calculator.ConductorMaterial
import com.example.domain.calculator.DurationUnit
import com.example.domain.calculator.ElectricityCostCalculator
import com.example.domain.calculator.ElectricityCostOutput
import com.example.domain.calculator.EnergyCalculator
import com.example.domain.calculator.EnergyOutput
import com.example.domain.calculator.LoadCurrentUnit
import com.example.domain.calculator.VoltageDropCalculator
import com.example.domain.calculator.VoltageDropOutput
import com.example.ui.components.BannerTone
import com.example.ui.components.CalculatorActionBar
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner
import com.example.ui.components.UnitDropdownChip

@Composable
fun EnergyCalculatorScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var power by remember { mutableStateOf("") }
    var powerUnit by remember { mutableStateOf(PowerUnit.WATT) }
    var duration by remember { mutableStateOf("") }
    var durationUnit by remember { mutableStateOf(DurationUnit.HOURS) }
    var resultState by remember { mutableStateOf<DomainResult<EnergyOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Hitung konsumsi energi listrik selama durasi pemakaian.", "Calculate electrical energy consumed over time."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(tr(locale, "Daya (P)", "Power (P)"), power, { power = it }, tr(locale, "mis. 120", "e.g. 120"), testTag = "energy_p_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(powerUnit, PowerUnit.entries, { it.symbol }, { powerUnit = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(tr(locale, "Durasi (t)", "Duration (t)"), duration, { duration = it }, tr(locale, "mis. 5", "e.g. 5"), testTag = "energy_t_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(durationUnit, DurationUnit.entries, { it.label(locale) }, { durationUnit = it })
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = EnergyCalculator.calculate(power, powerUnit, duration, durationUnit, locale)
            },
            onReset = { power = ""; duration = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem(tr(locale, "Daya", "Power"), power.trim(), powerUnit.symbol),
                            CalculationFieldItem(tr(locale, "Durasi", "Duration"), duration.trim(), durationUnit.label(locale))
                        ),
                        listOf(
                            CalculationFieldItem(tr(locale, "Energi (Wh)", "Energy (Wh)"), NumberFormatter.formatGeneral(out.wattHours, locale), "Wh"),
                            CalculationFieldItem(tr(locale, "Energi (kWh)", "Energy (kWh)"), NumberFormatter.formatGeneral(out.kilowattHours, locale), "kWh")
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Energi Listrik", "Electrical Energy"),
                    formulaText = "E(Wh) = P(W) × t(h),  1 kWh = 3.600 kJ",
                    assumptionText = tr(locale, "Mengasumsikan daya rata-rata konstan sepanjang durasi.", "Assumes constant average power over the duration."),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Kilowatt-hours (kWh)", NumberFormatter.formatGeneral(out.kilowattHours, locale), "kWh", highlight = true)
                    ResultMetricRow("Watt-hours (Wh)", NumberFormatter.formatGeneral(out.wattHours, locale), "Wh")
                    ResultMetricRow("Kilojoules", NumberFormatter.formatGeneral(out.kilojoules, locale), "kJ")
                    ResultMetricRow("Joules", NumberFormatter.formatGeneral(out.joules, locale), "J")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun ElectricityCostScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var powerWatts by remember { mutableStateOf("") }
    var hoursPerDay by remember { mutableStateOf("8") }
    var days by remember { mutableStateOf("30") }
    var tariff by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("IDR") }
    var resultState by remember { mutableStateOf<DomainResult<ElectricityCostOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Perkirakan biaya listrik dari daya perangkat, jadwal pemakaian, dan tarif lokal.", "Estimate electricity cost from appliance wattage, usage schedule, and your local tariff."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(tr(locale, "Daya Perangkat (W)", "Appliance Power (W)"), powerWatts, { powerWatts = it }, tr(locale, "mis. 450", "e.g. 450"), "W", testTag = "cost_power_input")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField(tr(locale, "Jam / Hari", "Hours / Day"), hoursPerDay, { hoursPerDay = it }, "0–24", tr(locale, "j/hari", "h/day"), testTag = "cost_hours_input", modifier = Modifier.weight(1f))
            LabeledNumberField(tr(locale, "Hari", "Days"), days, { days = it }, tr(locale, "mis. 30", "e.g. 30"), tr(locale, "hari", "days"), testTag = "cost_days_input", modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField(tr(locale, "Tarif per kWh", "Tariff per kWh"), tariff, { tariff = it }, tr(locale, "mis. 1444,70", "e.g. 1444.70"), testTag = "cost_tariff_input", modifier = Modifier.weight(1f))
            LabeledNumberField(tr(locale, "Mata Uang", "Currency"), currency, { currency = it }, "IDR / USD", keyboardType = KeyboardType.Text, testTag = "cost_currency_input", modifier = Modifier.weight(0.6f))
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = ElectricityCostCalculator.calculate(powerWatts, hoursPerDay, days, tariff, currency, locale)
            },
            onReset = {
                powerWatts = ""; hoursPerDay = "8"; days = "30"; tariff = ""; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem(tr(locale, "Daya", "Power"), powerWatts.trim(), "W"),
                            CalculationFieldItem(tr(locale, "Pemakaian", "Usage"), "${hoursPerDay.trim()}h × ${days.trim()}d", ""),
                            CalculationFieldItem(tr(locale, "Tarif", "Tariff"), tariff.trim(), "${out.currencyLabel}/kWh")
                        ),
                        listOf(
                            CalculationFieldItem(tr(locale, "Total Energi", "Total Energy"), NumberFormatter.formatGeneral(out.totalKwh, locale), "kWh"),
                            CalculationFieldItem(tr(locale, "Estimasi Biaya", "Estimated Cost"), NumberFormatter.formatTwoDecimals(out.estimatedCost, locale = locale), out.currencyLabel)
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Estimasi Biaya Listrik", "Estimated Electricity Cost"),
                    formulaText = "Cost = ((Power_W × Hours/day × Days) / 1000) × Tariff",
                    assumptionText = tr(locale, "Belum termasuk biaya beban tetap bulanan, tarif progresif, atau pajak.", "Excludes fixed monthly meter fees, tiered tariff brackets, or taxes."),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Estimasi Biaya", "Estimated Cost"), NumberFormatter.formatTwoDecimals(out.estimatedCost, locale = locale), out.currencyLabel, highlight = true)
                    ResultMetricRow(tr(locale, "Total Energi", "Total Energy"), NumberFormatter.formatGeneral(out.totalKwh, locale), "kWh")
                    ResultMetricRow(tr(locale, "Energi Harian", "Daily Energy"), NumberFormatter.formatGeneral(out.dailyKwh, locale), tr(locale, "kWh/hari", "kWh/day"))
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun BatteryRuntimeScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var capacity by remember { mutableStateOf("") }
    var capUnit by remember { mutableStateOf(BatteryCapacityUnit.MAH) }
    var loadCurrent by remember { mutableStateOf("") }
    var loadUnit by remember { mutableStateOf(LoadCurrentUnit.MA) }
    var efficiency by remember { mutableStateOf("85") }
    var resultState by remember { mutableStateOf<DomainResult<BatteryRuntimeOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Perkirakan durasi pakai baterai dengan memperhitungkan efisiensi realistis.", "Estimate usable battery operating duration with realistic efficiency derating."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(tr(locale, "Kapasitas Baterai", "Battery Capacity"), capacity, { capacity = it }, tr(locale, "mis. 2500", "e.g. 2500"), testTag = "bat_cap_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(capUnit, BatteryCapacityUnit.entries, { it.symbol }, { capUnit = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(tr(locale, "Arus Beban", "Load Current"), loadCurrent, { loadCurrent = it }, tr(locale, "mis. 250", "e.g. 250"), testTag = "bat_load_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(loadUnit, LoadCurrentUnit.entries, { it.symbol }, { loadUnit = it })
        }
        LabeledNumberField(
            label = tr(locale, "Efisiensi Terpakai (%)", "Usable Efficiency (%)"),
            value = efficiency,
            onValueChange = { efficiency = it },
            placeholder = tr(locale, "Default 85%", "Default 85%"),
            unitLabel = "%",
            supportingText = tr(locale, "Derating umum Li-ion / regulator adalah 80–90%.", "Typical Li-ion / regulator derating is 80–90%."),
            testTag = "bat_eff_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = BatteryRuntimeCalculator.calculate(capacity, capUnit, loadCurrent, loadUnit, efficiency, locale)
            },
            onReset = {
                capacity = ""; loadCurrent = ""; efficiency = "85"; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem(tr(locale, "Kapasitas", "Capacity"), capacity.trim(), capUnit.symbol),
                            CalculationFieldItem(tr(locale, "Arus Beban", "Load Current"), loadCurrent.trim(), loadUnit.symbol),
                            CalculationFieldItem(tr(locale, "Efisiensi", "Efficiency"), efficiency.trim(), "%")
                        ),
                        listOf(
                            CalculationFieldItem(tr(locale, "Estimasi Durasi", "Estimated Runtime"), out.formattedDuration, "(${NumberFormatter.formatGeneral(out.estimatedHours, locale)} h)"),
                            CalculationFieldItem(tr(locale, "Durasi Ideal (100%)", "Ideal Runtime (100%)"), NumberFormatter.formatGeneral(out.idealHours, locale), "h")
                        ),
                        out.assumptions
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Estimasi Durasi Baterai", "Battery Runtime Estimate"),
                    formulaText = "t_est = (Capacity / Load_Current) × (Efficiency / 100)",
                    assumptionText = out.assumptions,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Estimasi Durasi", "Estimated Runtime"), out.formattedDuration, "", highlight = true)
                    ResultMetricRow(tr(locale, "Estimasi Jam", "Estimated Hours"), NumberFormatter.formatGeneral(out.estimatedHours, locale), "h")
                    ResultMetricRow(tr(locale, "Batas Ideal (100%)", "Ideal Ceiling (100%)"), NumberFormatter.formatGeneral(out.idealHours, locale), "h")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun VoltageDropScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var systemV by remember { mutableStateOf("12") }
    var current by remember { mutableStateOf("") }
    var lengthM by remember { mutableStateOf("") }
    var areaMm2 by remember { mutableStateOf("2.5") }
    var material by remember { mutableStateOf(ConductorMaterial.COPPER) }
    var resultState by remember { mutableStateOf<DomainResult<VoltageDropOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Perkirakan jatuh tegangan kabel DC 2-kawat berdasarkan bahan konduktor dan luas penampang.", "Estimate 2-wire DC cable voltage drop based on conductor material and cross-section."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ConductorMaterial.entries.forEachIndexed { idx, mat ->
                SegmentedButton(
                    selected = material == mat,
                    onClick = { material = mat },
                    shape = SegmentedButtonDefaults.itemShape(idx, ConductorMaterial.entries.size)
                ) {
                    Text(mat.label(locale))
                }
            }
        }
        LabeledNumberField(tr(locale, "Tegangan Sistem (V)", "System Voltage (V)"), systemV, { systemV = it }, tr(locale, "mis. 12 atau 24", "e.g. 12 or 24"), "V", testTag = "vdrop_sys_input")
        LabeledNumberField(tr(locale, "Arus Beban (I)", "Load Current (I)"), current, { current = it }, tr(locale, "mis. 10", "e.g. 10"), "A", testTag = "vdrop_i_input")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField(tr(locale, "Panjang Satu Arah", "One-Way Length"), lengthM, { lengthM = it }, tr(locale, "mis. 15", "e.g. 15"), "m", testTag = "vdrop_len_input", modifier = Modifier.weight(1f))
            LabeledNumberField(tr(locale, "Penampang Kabel", "Wire Area"), areaMm2, { areaMm2 = it }, tr(locale, "mis. 2.5", "e.g. 2.5"), "mm²", testTag = "vdrop_area_input", modifier = Modifier.weight(1f))
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = VoltageDropCalculator.calculate(systemV, current, lengthM, areaMm2, material, locale)
            },
            onReset = {
                systemV = "12"; current = ""; lengthM = ""; areaMm2 = "2.5"; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem(tr(locale, "Sistem", "System"), systemV.trim(), "V"),
                            CalculationFieldItem(tr(locale, "Arus", "Current"), current.trim(), "A"),
                            CalculationFieldItem(tr(locale, "Panjang (${material.label(locale)})", "Length (${material.label(locale)})"), lengthM.trim(), "m @ ${areaMm2.trim()} mm²")
                        ),
                        listOf(
                            CalculationFieldItem(tr(locale, "Jatuh Tegangan", "Voltage Drop"), NumberFormatter.formatGeneral(out.voltageDropVolts, locale), "V (${NumberFormatter.formatTwoDecimals(out.dropPercent, locale = locale)}%)"),
                            CalculationFieldItem(tr(locale, "Tegangan di Beban", "Voltage at Load"), NumberFormatter.formatGeneral(out.loadVoltageVolts, locale), "V")
                        ),
                        out.assumptions
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                if (out.isHighDropWarning) {
                    StatusBanner(
                        tone = BannerTone.WARNING,
                        title = tr(locale, "Jatuh Tegangan Tinggi (> 3%)", "High Voltage Drop (> 3%)"),
                        message = tr(
                            locale,
                            "Jatuh tegangan ${NumberFormatter.formatTwoDecimals(out.dropPercent, locale = locale)}%. Pertimbangkan penampang kabel lebih besar atau perpendek jalur kabel.",
                            "Drop is ${NumberFormatter.formatTwoDecimals(out.dropPercent, locale = locale)}%. Consider using a thicker conductor or shortening the cable run."
                        )
                    )
                }
                ResultCard(
                    title = tr(locale, "Jatuh Tegangan Kabel", "Cable Voltage Drop"),
                    formulaText = "V_drop = I × (2 × L × ρ / A)",
                    assumptionText = out.assumptions,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Jatuh Tegangan", "Voltage Drop"), NumberFormatter.formatGeneral(out.voltageDropVolts, locale), "V", highlight = true)
                    ResultMetricRow(tr(locale, "Persentase Jatuh", "Percentage Drop"), NumberFormatter.formatTwoDecimals(out.dropPercent, locale = locale), "%")
                    ResultMetricRow(tr(locale, "Tegangan di Beban", "Voltage at Load"), NumberFormatter.formatGeneral(out.loadVoltageVolts, locale), "V")
                    ResultMetricRow(tr(locale, "Resistansi Loop Kabel", "Loop Wire Resistance"), NumberFormatter.formatGeneral(out.wireResistanceOhms, locale), "Ω")
                }
            }
            null -> Unit
        }
    }
}
