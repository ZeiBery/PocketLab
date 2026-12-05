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
    var power by remember { mutableStateOf("") }
    var powerUnit by remember { mutableStateOf(PowerUnit.WATT) }
    var duration by remember { mutableStateOf("") }
    var durationUnit by remember { mutableStateOf(DurationUnit.HOURS) }
    var resultState by remember { mutableStateOf<DomainResult<EnergyOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Calculate electrical energy consumed over time.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField("Power (P)", power, { power = it }, "e.g. 120", testTag = "energy_p_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(powerUnit, PowerUnit.entries, { it.symbol }, { powerUnit = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField("Duration (t)", duration, { duration = it }, "e.g. 5", testTag = "energy_t_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(durationUnit, DurationUnit.entries, { it.label }, { durationUnit = it })
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = EnergyCalculator.calculate(power, powerUnit, duration, durationUnit)
            },
            onReset = { power = ""; duration = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem("Power", power.trim(), powerUnit.symbol),
                            CalculationFieldItem("Duration", duration.trim(), durationUnit.label)
                        ),
                        listOf(
                            CalculationFieldItem("Energy (Wh)", NumberFormatter.formatGeneral(out.wattHours), "Wh"),
                            CalculationFieldItem("Energy (kWh)", NumberFormatter.formatGeneral(out.kilowattHours), "kWh")
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "Electrical Energy",
                    formulaText = "E(Wh) = P(W) × t(h),  1 kWh = 3,600 kJ",
                    assumptionText = "Assumes constant average power over the duration.",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Kilowatt-hours", NumberFormatter.formatGeneral(out.kilowattHours), "kWh", highlight = true)
                    ResultMetricRow("Watt-hours", NumberFormatter.formatGeneral(out.wattHours), "Wh")
                    ResultMetricRow("Kilojoules", NumberFormatter.formatGeneral(out.kilojoules), "kJ")
                    ResultMetricRow("Joules", NumberFormatter.formatGeneral(out.joules), "J")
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
    var powerWatts by remember { mutableStateOf("") }
    var hoursPerDay by remember { mutableStateOf("8") }
    var days by remember { mutableStateOf("30") }
    var tariff by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("IDR") }
    var resultState by remember { mutableStateOf<DomainResult<ElectricityCostOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Estimate electricity cost from appliance wattage, usage schedule, and your local tariff.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField("Appliance Power (W)", powerWatts, { powerWatts = it }, "e.g. 450", "W", testTag = "cost_power_input")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField("Hours / Day", hoursPerDay, { hoursPerDay = it }, "0–24", "h/day", testTag = "cost_hours_input", modifier = Modifier.weight(1f))
            LabeledNumberField("Days", days, { days = it }, "e.g. 30", "days", testTag = "cost_days_input", modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField("Tariff per kWh", tariff, { tariff = it }, "e.g. 1444.70", testTag = "cost_tariff_input", modifier = Modifier.weight(1f))
            LabeledNumberField("Currency", currency, { currency = it }, "USD / IDR", keyboardType = KeyboardType.Text, testTag = "cost_currency_input", modifier = Modifier.weight(0.6f))
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = ElectricityCostCalculator.calculate(powerWatts, hoursPerDay, days, tariff, currency)
            },
            onReset = {
                powerWatts = ""; hoursPerDay = "8"; days = "30"; tariff = ""; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem("Power", powerWatts.trim(), "W"),
                            CalculationFieldItem("Usage", "${hoursPerDay.trim()}h × ${days.trim()}d", ""),
                            CalculationFieldItem("Tariff", tariff.trim(), "${out.currencyLabel}/kWh")
                        ),
                        listOf(
                            CalculationFieldItem("Total Energy", NumberFormatter.formatGeneral(out.totalKwh), "kWh"),
                            CalculationFieldItem("Estimated Cost", NumberFormatter.formatTwoDecimals(out.estimatedCost), out.currencyLabel)
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "Estimated Electricity Cost",
                    formulaText = "Cost = ((Power_W × Hours/day × Days) / 1000) × Tariff",
                    assumptionText = "Excludes fixed monthly meter fees, tiered tariff brackets, or taxes.",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Estimated Cost", NumberFormatter.formatTwoDecimals(out.estimatedCost), out.currencyLabel, highlight = true)
                    ResultMetricRow("Total Energy", NumberFormatter.formatGeneral(out.totalKwh), "kWh")
                    ResultMetricRow("Daily Energy", NumberFormatter.formatGeneral(out.dailyKwh), "kWh/day")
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
    var capacity by remember { mutableStateOf("") }
    var capUnit by remember { mutableStateOf(BatteryCapacityUnit.MAH) }
    var loadCurrent by remember { mutableStateOf("") }
    var loadUnit by remember { mutableStateOf(LoadCurrentUnit.MA) }
    var efficiency by remember { mutableStateOf("85") }
    var resultState by remember { mutableStateOf<DomainResult<BatteryRuntimeOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Estimate usable battery operating duration with realistic efficiency derating.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField("Battery Capacity", capacity, { capacity = it }, "e.g. 2500", testTag = "bat_cap_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(capUnit, BatteryCapacityUnit.entries, { it.symbol }, { capUnit = it })
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabeledNumberField("Load Current", loadCurrent, { loadCurrent = it }, "e.g. 250", testTag = "bat_load_input", modifier = Modifier.weight(1f))
            UnitDropdownChip(loadUnit, LoadCurrentUnit.entries, { it.symbol }, { loadUnit = it })
        }
        LabeledNumberField(
            label = "Usable Efficiency (%)",
            value = efficiency,
            onValueChange = { efficiency = it },
            placeholder = "Default 85%",
            unitLabel = "%",
            supportingText = "Typical Li-ion / regulator derating is 80–90%.",
            testTag = "bat_eff_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = BatteryRuntimeCalculator.calculate(capacity, capUnit, loadCurrent, loadUnit, efficiency)
            },
            onReset = {
                capacity = ""; loadCurrent = ""; efficiency = "85"; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem("Capacity", capacity.trim(), capUnit.symbol),
                            CalculationFieldItem("Load Current", loadCurrent.trim(), loadUnit.symbol),
                            CalculationFieldItem("Efficiency", efficiency.trim(), "%")
                        ),
                        listOf(
                            CalculationFieldItem("Estimated Runtime", out.formattedDuration, "(${NumberFormatter.formatGeneral(out.estimatedHours)} h)"),
                            CalculationFieldItem("Ideal Runtime (100%)", NumberFormatter.formatGeneral(out.idealHours), "h")
                        ),
                        out.assumptions
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "Battery Runtime Estimate",
                    formulaText = "t_est = (Capacity / Load_Current) × (Efficiency / 100)",
                    assumptionText = out.assumptions,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Estimated Runtime", out.formattedDuration, "", highlight = true)
                    ResultMetricRow("Estimated Hours", NumberFormatter.formatGeneral(out.estimatedHours), "h")
                    ResultMetricRow("Ideal Ceiling (100%)", NumberFormatter.formatGeneral(out.idealHours), "h")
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
    var systemV by remember { mutableStateOf("12") }
    var current by remember { mutableStateOf("") }
    var lengthM by remember { mutableStateOf("") }
    var areaMm2 by remember { mutableStateOf("2.5") }
    var material by remember { mutableStateOf(ConductorMaterial.COPPER) }
    var resultState by remember { mutableStateOf<DomainResult<VoltageDropOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Estimate 2-wire DC cable voltage drop based on conductor material and cross-section.",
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
                    Text(mat.label)
                }
            }
        }
        LabeledNumberField("System Voltage (V)", systemV, { systemV = it }, "e.g. 12 or 24", "V", testTag = "vdrop_sys_input")
        LabeledNumberField("Load Current (I)", current, { current = it }, "e.g. 10", "A", testTag = "vdrop_i_input")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField("One-Way Length", lengthM, { lengthM = it }, "e.g. 15", "m", testTag = "vdrop_len_input", modifier = Modifier.weight(1f))
            LabeledNumberField("Wire Area", areaMm2, { areaMm2 = it }, "e.g. 2.5", "mm²", testTag = "vdrop_area_input", modifier = Modifier.weight(1f))
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = VoltageDropCalculator.calculate(systemV, current, lengthM, areaMm2, material)
            },
            onReset = {
                systemV = "12"; current = ""; lengthM = ""; areaMm2 = "2.5"; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem("System", systemV.trim(), "V"),
                            CalculationFieldItem("Current", current.trim(), "A"),
                            CalculationFieldItem("Length (${material.label})", lengthM.trim(), "m @ ${areaMm2.trim()} mm²")
                        ),
                        listOf(
                            CalculationFieldItem("Voltage Drop", NumberFormatter.formatGeneral(out.voltageDropVolts), "V (${NumberFormatter.formatTwoDecimals(out.dropPercent)}%)"),
                            CalculationFieldItem("Voltage at Load", NumberFormatter.formatGeneral(out.loadVoltageVolts), "V")
                        ),
                        out.assumptions
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                if (out.isHighDropWarning) {
                    StatusBanner(
                        tone = BannerTone.WARNING,
                        title = "High Voltage Drop (> 3%)",
                        message = "Drop is ${NumberFormatter.formatTwoDecimals(out.dropPercent)}%. Consider using a thicker conductor or shortening the cable run."
                    )
                }
                ResultCard(
                    title = "Cable Voltage Drop",
                    formulaText = "V_drop = I × (2 × L × ρ / A)",
                    assumptionText = out.assumptions,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Voltage Drop", NumberFormatter.formatGeneral(out.voltageDropVolts), "V", highlight = true)
                    ResultMetricRow("Percentage Drop", NumberFormatter.formatTwoDecimals(out.dropPercent), "%")
                    ResultMetricRow("Voltage at Load", NumberFormatter.formatGeneral(out.loadVoltageVolts), "V")
                    ResultMetricRow("Loop Wire Resistance", NumberFormatter.formatGeneral(out.wireResistanceOhms), "Ω")
                }
            }
            null -> Unit
        }
    }
}
