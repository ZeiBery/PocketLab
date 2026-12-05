package com.example.ui.tools.calculators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.core.units.CurrentUnit
import com.example.core.units.NumberFormatter
import com.example.core.units.ResistanceUnit
import com.example.core.units.VoltageUnit
import com.example.core.validation.DomainResult
import com.example.data.models.CalculationFieldItem
import com.example.domain.calculator.ElectricalPowerCalculator
import com.example.domain.calculator.ElectricalPowerOutput
import com.example.domain.calculator.OhmsLawCalculator
import com.example.domain.calculator.OhmsLawOutput
import com.example.domain.calculator.ResistorNetworkCalculator
import com.example.domain.calculator.ResistorNetworkMode
import com.example.domain.calculator.ResistorNetworkOutput
import com.example.domain.calculator.VoltageDividerCalculator
import com.example.domain.calculator.VoltageDividerOutput
import com.example.ui.components.BannerTone
import com.example.ui.components.CalculatorActionBar
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner
import com.example.ui.components.UnitDropdownChip

typealias SaveHistoryCallback = (
    inputs: List<CalculationFieldItem>,
    results: List<CalculationFieldItem>,
    notes: String?
) -> Unit

@Composable
fun OhmsLawScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var voltage by remember { mutableStateOf("") }
    var voltageUnit by remember { mutableStateOf(VoltageUnit.VOLT) }
    var current by remember { mutableStateOf("") }
    var currentUnit by remember { mutableStateOf(CurrentUnit.AMP) }
    var resistance by remember { mutableStateOf("") }
    var resistanceUnit by remember { mutableStateOf(ResistanceUnit.OHM) }
    var resultState by remember { mutableStateOf<DomainResult<OhmsLawOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(
                locale,
                "Masukkan dua nilai yang diketahui dan kosongkan satu kolom yang ingin dihitung.",
                "Enter any two known values and leave the unknown field blank."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(
                label = tr(locale, "Tegangan (V)", "Voltage (V)"),
                value = voltage,
                onValueChange = { voltage = it },
                placeholder = tr(locale, "mis. 12", "e.g. 12"),
                testTag = "ohm_voltage_input",
                modifier = Modifier.weight(1f)
            )
            UnitDropdownChip(
                selected = voltageUnit,
                options = VoltageUnit.entries,
                labelProvider = { it.symbol },
                onSelected = { voltageUnit = it },
                testTag = "ohm_voltage_unit"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(
                label = tr(locale, "Arus (I)", "Current (I)"),
                value = current,
                onValueChange = { current = it },
                placeholder = tr(locale, "mis. 2", "e.g. 2"),
                testTag = "ohm_current_input",
                modifier = Modifier.weight(1f)
            )
            UnitDropdownChip(
                selected = currentUnit,
                options = CurrentUnit.entries,
                labelProvider = { it.symbol },
                onSelected = { currentUnit = it },
                testTag = "ohm_current_unit"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(
                label = tr(locale, "Resistansi (R)", "Resistance (R)"),
                value = resistance,
                onValueChange = { resistance = it },
                placeholder = tr(locale, "mis. 5", "e.g. 5"),
                testTag = "ohm_resistance_input",
                modifier = Modifier.weight(1f)
            )
            UnitDropdownChip(
                selected = resistanceUnit,
                options = ResistanceUnit.entries,
                labelProvider = { it.symbol },
                onSelected = { resistanceUnit = it },
                testTag = "ohm_resistance_unit"
            )
        }

        val currentSuccess = (resultState as? DomainResult.Success)?.data

        CalculatorActionBar(
            onCalculate = {
                resultState = OhmsLawCalculator.calculate(
                    voltage, voltageUnit, current, currentUnit, resistance, resistanceUnit, locale
                )
            },
            onReset = {
                voltage = ""
                current = ""
                resistance = ""
                resultState = null
            },
            canSave = currentSuccess != null,
            onSaveToHistory = {
                currentSuccess?.let { out ->
                    val inputs = buildList {
                        if (voltage.isNotBlank()) add(CalculationFieldItem(tr(locale, "Tegangan (V)", "Voltage (V)"), voltage.trim(), voltageUnit.symbol))
                        if (current.isNotBlank()) add(CalculationFieldItem(tr(locale, "Arus (I)", "Current (I)"), current.trim(), currentUnit.symbol))
                        if (resistance.isNotBlank()) add(CalculationFieldItem(tr(locale, "Resistansi (R)", "Resistance (R)"), resistance.trim(), resistanceUnit.symbol))
                    }
                    val (rFormatted, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms, locale)
                    val (iFormatted, iUnit) = NumberFormatter.formatCurrent(out.currentAmps, locale)
                    val results = listOf(
                        CalculationFieldItem(tr(locale, "Tegangan (V)", "Voltage (V)"), NumberFormatter.formatGeneral(out.voltageVolts, locale), "V"),
                        CalculationFieldItem(tr(locale, "Arus (I)", "Current (I)"), iFormatted, iUnit),
                        CalculationFieldItem(tr(locale, "Resistansi (R)", "Resistance (R)"), rFormatted, rUnit),
                        CalculationFieldItem(tr(locale, "Daya (P)", "Power (P)"), NumberFormatter.formatGeneral(out.powerWatts, locale), "W")
                    )
                    onSaveHistory(inputs, results, "${tr(locale, "Hasil", "Solved")}: ${out.solvedTarget}")
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> {
                StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            }
            is DomainResult.Success -> {
                val out = state.data
                val (rStr, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms, locale)
                val (iStr, iUnit) = NumberFormatter.formatCurrent(out.currentAmps, locale)
                ResultCard(
                    title = "${tr(locale, "Terhitung", "Solved")}: ${out.solvedTarget}",
                    formulaText = out.formulaUsed,
                    assumptionText = out.explanation,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(
                        tr(locale, "Tegangan (V)", "Voltage (V)"),
                        NumberFormatter.formatGeneral(out.voltageVolts, locale),
                        "V",
                        highlight = out.solvedTarget.startsWith("Voltage") || out.solvedTarget.startsWith("Tegangan")
                    )
                    ResultMetricRow(
                        tr(locale, "Arus (I)", "Current (I)"),
                        iStr,
                        iUnit,
                        highlight = out.solvedTarget.startsWith("Current") || out.solvedTarget.startsWith("Arus")
                    )
                    ResultMetricRow(
                        tr(locale, "Resistansi (R)", "Resistance (R)"),
                        rStr,
                        rUnit,
                        highlight = out.solvedTarget.startsWith("Resistance") || out.solvedTarget.startsWith("Resistansi")
                    )
                    ResultMetricRow(tr(locale, "Daya (P)", "Power (P)"), NumberFormatter.formatGeneral(out.powerWatts, locale), "W")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun ElectricalPowerScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var power by remember { mutableStateOf("") }
    var voltage by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var resistance by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<ElectricalPowerOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Masukkan dua besaran DC yang diketahui untuk menghitung dua lainnya.", "Enter any two known DC quantities to solve the remaining two."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(tr(locale, "Daya (P)", "Power (P)"), power, { power = it }, tr(locale, "mis. 24", "e.g. 24"), "W", testTag = "pwr_p_input")
        LabeledNumberField(tr(locale, "Tegangan (V)", "Voltage (V)"), voltage, { voltage = it }, tr(locale, "mis. 12", "e.g. 12"), "V", testTag = "pwr_v_input")
        LabeledNumberField(tr(locale, "Arus (I)", "Current (I)"), current, { current = it }, tr(locale, "mis. 2", "e.g. 2"), "A", testTag = "pwr_i_input")
        LabeledNumberField(tr(locale, "Resistansi (R)", "Resistance (R)"), resistance, { resistance = it }, tr(locale, "mis. 6", "e.g. 6"), "Ω", testTag = "pwr_r_input")

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = ElectricalPowerCalculator.calculate(power, voltage, current, resistance, locale)
            },
            onReset = {
                power = ""; voltage = ""; current = ""; resistance = ""; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = buildList {
                        if (power.isNotBlank()) add(CalculationFieldItem(tr(locale, "Daya (P)", "Power (P)"), power.trim(), "W"))
                        if (voltage.isNotBlank()) add(CalculationFieldItem(tr(locale, "Tegangan (V)", "Voltage (V)"), voltage.trim(), "V"))
                        if (current.isNotBlank()) add(CalculationFieldItem(tr(locale, "Arus (I)", "Current (I)"), current.trim(), "A"))
                        if (resistance.isNotBlank()) add(CalculationFieldItem(tr(locale, "Resistansi (R)", "Resistance (R)"), resistance.trim(), "Ω"))
                    }
                    val results = listOf(
                        CalculationFieldItem(tr(locale, "Daya (P)", "Power (P)"), NumberFormatter.formatGeneral(out.powerWatts, locale), "W"),
                        CalculationFieldItem(tr(locale, "Tegangan (V)", "Voltage (V)"), NumberFormatter.formatGeneral(out.voltageVolts, locale), "V"),
                        CalculationFieldItem(tr(locale, "Arus (I)", "Current (I)"), NumberFormatter.formatGeneral(out.currentAmps, locale), "A"),
                        CalculationFieldItem(tr(locale, "Resistansi (R)", "Resistance (R)"), NumberFormatter.formatGeneral(out.resistanceOhms, locale), "Ω")
                    )
                    onSaveHistory(inputs, results, null)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Parameter Daya & Rangkaian DC", "DC Power & Circuit Parameters"),
                    formulaText = out.formulaUsed,
                    assumptionText = out.explanation,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Daya (P)", "Power (P)"), NumberFormatter.formatGeneral(out.powerWatts, locale), "W", highlight = true)
                    ResultMetricRow(tr(locale, "Tegangan (V)", "Voltage (V)"), NumberFormatter.formatGeneral(out.voltageVolts, locale), "V")
                    ResultMetricRow(tr(locale, "Arus (I)", "Current (I)"), NumberFormatter.formatGeneral(out.currentAmps, locale), "A")
                    ResultMetricRow(tr(locale, "Resistansi (R)", "Resistance (R)"), NumberFormatter.formatGeneral(out.resistanceOhms, locale), "Ω")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun VoltageDividerScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var vIn by remember { mutableStateOf("") }
    var r1 by remember { mutableStateOf("") }
    var r1Unit by remember { mutableStateOf(ResistanceUnit.KILOOHM) }
    var r2 by remember { mutableStateOf("") }
    var r2Unit by remember { mutableStateOf(ResistanceUnit.KILOOHM) }
    var resultState by remember { mutableStateOf<DomainResult<VoltageDividerOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Hitung tegangan keluaran Vout pada resistor bawah R2.", "Compute output voltage Vout across bottom resistor R2."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(tr(locale, "Tegangan Masukan (Vin)", "Input Voltage (Vin)"), vIn, { vIn = it }, tr(locale, "mis. 5", "e.g. 5"), "V", testTag = "vd_vin_input")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(tr(locale, "Resistor Atas (R1)", "Top Resistor (R1)"), r1, { r1 = it }, tr(locale, "mis. 10", "e.g. 10"), testTag = "vd_r1_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(r1Unit, ResistanceUnit.entries, { it.symbol }, { r1Unit = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(tr(locale, "Resistor Bawah (R2)", "Bottom Resistor (R2)"), r2, { r2 = it }, tr(locale, "mis. 10", "e.g. 10"), testTag = "vd_r2_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(r2Unit, ResistanceUnit.entries, { it.symbol }, { r2Unit = it })
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = VoltageDividerCalculator.calculate(vIn, r1, r1Unit, r2, r2Unit, locale)
            },
            onReset = {
                vIn = ""; r1 = ""; r2 = ""; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = listOf(
                        CalculationFieldItem("Vin", vIn.trim(), "V"),
                        CalculationFieldItem("R1", r1.trim(), r1Unit.symbol),
                        CalculationFieldItem("R2", r2.trim(), r2Unit.symbol)
                    )
                    val (iVal, iUnit) = NumberFormatter.formatCurrent(out.totalCurrentAmps, locale)
                    val results = listOf(
                        CalculationFieldItem("Vout", NumberFormatter.formatGeneral(out.vOutVolts, locale), "V"),
                        CalculationFieldItem(tr(locale, "Arus Pembagi", "Divider Current"), iVal, iUnit),
                        CalculationFieldItem(tr(locale, "Rasio (Vout/Vin)", "Ratio (Vout/Vin)"), NumberFormatter.formatGeneral(out.attenuationRatio, locale), "×")
                    )
                    onSaveHistory(inputs, results, null)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (iVal, iUnit) = NumberFormatter.formatCurrent(out.totalCurrentAmps, locale)
                ResultCard(
                    title = tr(locale, "Keluaran Pembagi Tegangan", "Divider Output"),
                    formulaText = "Vout = Vin × R2 / (R1 + R2)",
                    assumptionText = tr(
                        locale,
                        "Mengasumsikan keluaran ideal tanpa beban. Menghubungkan beban impedansi rendah paralel terhadap R2 akan menurunkan Vout.",
                        "Ideal unloaded output assumed. Connecting a low-impedance load in parallel with R2 will lower Vout."
                    ),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Tegangan Keluaran (Vout)", "Output Voltage (Vout)"), NumberFormatter.formatGeneral(out.vOutVolts, locale), "V", highlight = true)
                    ResultMetricRow(tr(locale, "Arus Pembagi", "Divider Current"), iVal, iUnit)
                    ResultMetricRow(tr(locale, "Rasio Atenuasi", "Attenuation Ratio"), NumberFormatter.formatGeneral(out.attenuationRatio, locale), "×")
                    ResultMetricRow(tr(locale, "Daya pada R1 / R2", "Power in R1 / R2"), "${NumberFormatter.formatGeneral(out.powerR1Watts * 1000, locale)} / ${NumberFormatter.formatGeneral(out.powerR2Watts * 1000, locale)}", "mW")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun ResistorNetworkScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var mode by remember { mutableStateOf(ResistorNetworkMode.SERIES) }
    val values = remember { mutableStateListOf("", "") }
    val units = remember { mutableStateListOf(ResistanceUnit.OHM, ResistanceUnit.OHM) }
    var resultState by remember { mutableStateOf<DomainResult<ResistorNetworkOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ResistorNetworkMode.entries.forEachIndexed { idx, entry ->
                SegmentedButton(
                    selected = mode == entry,
                    onClick = { mode = entry },
                    shape = SegmentedButtonDefaults.itemShape(idx, ResistorNetworkMode.entries.size)
                ) {
                    Text(
                        if (entry == ResistorNetworkMode.SERIES) tr(locale, "Seri", "Series")
                        else tr(locale, "Paralel", "Parallel")
                    )
                }
            }
        }

        values.forEachIndexed { idx, text ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LabeledNumberField(
                    label = "R${idx + 1}",
                    value = text,
                    onValueChange = { values[idx] = it },
                    placeholder = tr(locale, "mis. 100", "e.g. 100"),
                    testTag = "rnet_input_$idx",
                    modifier = Modifier.weight(1f)
                )
                UnitDropdownChip(units[idx], ResistanceUnit.entries, { it.symbol }, { units[idx] = it })
                if (values.size > 2) {
                    FilledTonalIconButton(
                        onClick = {
                            values.removeAt(idx)
                            units.removeAt(idx)
                        }
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = tr(locale, "Hapus R${idx + 1}", "Remove R${idx + 1}"))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            FilledTonalIconButton(
                onClick = {
                    if (values.size < 10) {
                        values.add("")
                        units.add(units.lastOrNull() ?: ResistanceUnit.OHM)
                    }
                },
                enabled = values.size < 10
            ) {
                Icon(Icons.Filled.Add, contentDescription = tr(locale, "Tambah resistor", "Add resistor"))
            }
            Text(
                text = tr(locale, "Tambah resistor (${values.size}/10)", "Add resistor (${values.size}/10)"),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(start = 8.dp)
            )
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = ResistorNetworkCalculator.calculate(mode, values.zip(units), locale)
            },
            onReset = {
                values.clear(); values.addAll(listOf("", ""))
                units.clear(); units.addAll(listOf(ResistanceUnit.OHM, ResistanceUnit.OHM))
                resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = values.mapIndexed { idx, v ->
                        CalculationFieldItem("R${idx + 1}", v.trim(), units[idx].symbol)
                    }
                    val (fmt, u) = NumberFormatter.formatResistance(out.totalOhms, locale)
                    val modeText = if (out.mode == ResistorNetworkMode.SERIES) tr(locale, "Seri", "Series") else tr(locale, "Paralel", "Parallel")
                    val results = listOf(
                        CalculationFieldItem(tr(locale, "Resistansi Total ($modeText)", "Total Resistance ($modeText)"), fmt, u)
                    )
                    onSaveHistory(inputs, results, null)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (fmt, u) = NumberFormatter.formatResistance(out.totalOhms, locale)
                val modeText = if (out.mode == ResistorNetworkMode.SERIES) tr(locale, "Seri", "Series") else tr(locale, "Paralel", "Parallel")
                ResultCard(
                    title = tr(locale, "Resistansi Ekuivalen ($modeText)", "Equivalent Resistance ($modeText)"),
                    formulaText = out.formulaUsed,
                    assumptionText = tr(locale, "Resistor linear ideal pada suhu seragam.", "Ideal linear resistors at uniform temperature."),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("R_total", fmt, u, highlight = true)
                    ResultMetricRow(tr(locale, "Dalam Satuan Ohm", "In Base Ohms"), NumberFormatter.formatGeneral(out.totalOhms, locale), "Ω")
                }
            }
            null -> Unit
        }
    }
}
