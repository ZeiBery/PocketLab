package com.example.ui.tools.calculators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    var voltage by remember { mutableStateOf("") }
    var voltageUnit by remember { mutableStateOf(VoltageUnit.VOLT) }
    var current by remember { mutableStateOf("") }
    var currentUnit by remember { mutableStateOf(CurrentUnit.AMP) }
    var resistance by remember { mutableStateOf("") }
    var resistanceUnit by remember { mutableStateOf(ResistanceUnit.OHM) }
    var resultState by remember { mutableStateOf<DomainResult<OhmsLawOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Enter any two known values and leave the unknown field blank.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField(
                label = "Voltage (V)",
                value = voltage,
                onValueChange = { voltage = it },
                placeholder = "e.g. 12",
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
                label = "Current (I)",
                value = current,
                onValueChange = { current = it },
                placeholder = "e.g. 2",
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
                label = "Resistance (R)",
                value = resistance,
                onValueChange = { resistance = it },
                placeholder = "e.g. 5",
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
                    voltage, voltageUnit, current, currentUnit, resistance, resistanceUnit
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
                        if (voltage.isNotBlank()) add(CalculationFieldItem("Voltage (V)", voltage.trim(), voltageUnit.symbol))
                        if (current.isNotBlank()) add(CalculationFieldItem("Current (I)", current.trim(), currentUnit.symbol))
                        if (resistance.isNotBlank()) add(CalculationFieldItem("Resistance (R)", resistance.trim(), resistanceUnit.symbol))
                    }
                    val (rFormatted, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms)
                    val (iFormatted, iUnit) = NumberFormatter.formatCurrent(out.currentAmps)
                    val results = listOf(
                        CalculationFieldItem("Voltage (V)", NumberFormatter.formatGeneral(out.voltageVolts), "V"),
                        CalculationFieldItem("Current (I)", iFormatted, iUnit),
                        CalculationFieldItem("Resistance (R)", rFormatted, rUnit),
                        CalculationFieldItem("Power (P)", NumberFormatter.formatGeneral(out.powerWatts), "W")
                    )
                    onSaveHistory(inputs, results, "Solved: ${out.solvedTarget}")
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> {
                StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            }
            is DomainResult.Success -> {
                val out = state.data
                val (rStr, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms)
                val (iStr, iUnit) = NumberFormatter.formatCurrent(out.currentAmps)
                ResultCard(
                    title = "Solved: ${out.solvedTarget}",
                    formulaText = out.formulaUsed,
                    assumptionText = out.explanation,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Voltage (V)", NumberFormatter.formatGeneral(out.voltageVolts), "V", highlight = out.solvedTarget.startsWith("Voltage"))
                    ResultMetricRow("Current (I)", iStr, iUnit, highlight = out.solvedTarget.startsWith("Current"))
                    ResultMetricRow("Resistance (R)", rStr, rUnit, highlight = out.solvedTarget.startsWith("Resistance"))
                    ResultMetricRow("Power (P)", NumberFormatter.formatGeneral(out.powerWatts), "W")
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
    var power by remember { mutableStateOf("") }
    var voltage by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var resistance by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<ElectricalPowerOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Enter any two known DC quantities to solve the remaining two.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField("Power (P)", power, { power = it }, "e.g. 24", "W", testTag = "pwr_p_input")
        LabeledNumberField("Voltage (V)", voltage, { voltage = it }, "e.g. 12", "V", testTag = "pwr_v_input")
        LabeledNumberField("Current (I)", current, { current = it }, "e.g. 2", "A", testTag = "pwr_i_input")
        LabeledNumberField("Resistance (R)", resistance, { resistance = it }, "e.g. 6", "Ω", testTag = "pwr_r_input")

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = ElectricalPowerCalculator.calculate(power, voltage, current, resistance)
            },
            onReset = {
                power = ""; voltage = ""; current = ""; resistance = ""; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = buildList {
                        if (power.isNotBlank()) add(CalculationFieldItem("Power (P)", power.trim(), "W"))
                        if (voltage.isNotBlank()) add(CalculationFieldItem("Voltage (V)", voltage.trim(), "V"))
                        if (current.isNotBlank()) add(CalculationFieldItem("Current (I)", current.trim(), "A"))
                        if (resistance.isNotBlank()) add(CalculationFieldItem("Resistance (R)", resistance.trim(), "Ω"))
                    }
                    val results = listOf(
                        CalculationFieldItem("Power (P)", NumberFormatter.formatGeneral(out.powerWatts), "W"),
                        CalculationFieldItem("Voltage (V)", NumberFormatter.formatGeneral(out.voltageVolts), "V"),
                        CalculationFieldItem("Current (I)", NumberFormatter.formatGeneral(out.currentAmps), "A"),
                        CalculationFieldItem("Resistance (R)", NumberFormatter.formatGeneral(out.resistanceOhms), "Ω")
                    )
                    onSaveHistory(inputs, results, null)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "DC Power & Circuit Parameters",
                    formulaText = out.formulaUsed,
                    assumptionText = out.explanation,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Power (P)", NumberFormatter.formatGeneral(out.powerWatts), "W", highlight = true)
                    ResultMetricRow("Voltage (V)", NumberFormatter.formatGeneral(out.voltageVolts), "V")
                    ResultMetricRow("Current (I)", NumberFormatter.formatGeneral(out.currentAmps), "A")
                    ResultMetricRow("Resistance (R)", NumberFormatter.formatGeneral(out.resistanceOhms), "Ω")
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
    var vIn by remember { mutableStateOf("") }
    var r1 by remember { mutableStateOf("") }
    var r1Unit by remember { mutableStateOf(ResistanceUnit.KILOOHM) }
    var r2 by remember { mutableStateOf("") }
    var r2Unit by remember { mutableStateOf(ResistanceUnit.KILOOHM) }
    var resultState by remember { mutableStateOf<DomainResult<VoltageDividerOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Compute output voltage Vout across bottom resistor R2.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField("Input Voltage (Vin)", vIn, { vIn = it }, "e.g. 5", "V", testTag = "vd_vin_input")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField("Top Resistor (R1)", r1, { r1 = it }, "e.g. 10", testTag = "vd_r1_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(r1Unit, ResistanceUnit.entries, { it.symbol }, { r1Unit = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField("Bottom Resistor (R2)", r2, { r2 = it }, "e.g. 10", testTag = "vd_r2_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(r2Unit, ResistanceUnit.entries, { it.symbol }, { r2Unit = it })
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = VoltageDividerCalculator.calculate(vIn, r1, r1Unit, r2, r2Unit)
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
                    val (iVal, iUnit) = NumberFormatter.formatCurrent(out.totalCurrentAmps)
                    val results = listOf(
                        CalculationFieldItem("Vout", NumberFormatter.formatGeneral(out.vOutVolts), "V"),
                        CalculationFieldItem("Divider Current", iVal, iUnit),
                        CalculationFieldItem("Ratio (Vout/Vin)", NumberFormatter.formatGeneral(out.attenuationRatio), "x")
                    )
                    onSaveHistory(inputs, results, null)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (iVal, iUnit) = NumberFormatter.formatCurrent(out.totalCurrentAmps)
                ResultCard(
                    title = "Divider Output",
                    formulaText = "Vout = Vin × R2 / (R1 + R2)",
                    assumptionText = "Ideal unloaded output assumed. Connecting a low-impedance load in parallel with R2 will lower Vout.",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Output Voltage (Vout)", NumberFormatter.formatGeneral(out.vOutVolts), "V", highlight = true)
                    ResultMetricRow("Divider Current", iVal, iUnit)
                    ResultMetricRow("Attenuation Ratio", NumberFormatter.formatGeneral(out.attenuationRatio), "×")
                    ResultMetricRow("Power in R1 / R2", "${NumberFormatter.formatGeneral(out.powerR1Watts * 1000)} / ${NumberFormatter.formatGeneral(out.powerR2Watts * 1000)}", "mW")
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
                    Text(if (entry == ResistorNetworkMode.SERIES) "Series" else "Parallel")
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
                    placeholder = "e.g. 100",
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
                        Icon(Icons.Filled.Remove, contentDescription = "Remove R${idx + 1}")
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
                Icon(Icons.Filled.Add, contentDescription = "Add resistor")
            }
            Text(
                text = "Add resistor (${values.size}/10)",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(start = 8.dp)
            )
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = ResistorNetworkCalculator.calculate(mode, values.zip(units))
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
                    val (fmt, u) = NumberFormatter.formatResistance(out.totalOhms)
                    val results = listOf(
                        CalculationFieldItem("Total Resistance (${out.mode.name})", fmt, u)
                    )
                    onSaveHistory(inputs, results, null)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (fmt, u) = NumberFormatter.formatResistance(out.totalOhms)
                ResultCard(
                    title = "Equivalent Resistance (${out.mode.name.lowercase().replaceFirstChar { it.uppercase() }})",
                    formulaText = out.formulaUsed,
                    assumptionText = "Ideal linear resistors at uniform temperature.",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("R_total", fmt, u, highlight = true)
                    ResultMetricRow("In Base Ohms", NumberFormatter.formatGeneral(out.totalOhms), "Ω")
                }
            }
            null -> Unit
        }
    }
}
