package com.example.ui.tools.calculators

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.units.NumberFormatter
import com.example.core.units.SiPrefix
import com.example.core.validation.DomainResult
import com.example.data.models.CalculationFieldItem
import com.example.domain.calculator.LedResistorCalculator
import com.example.domain.calculator.LedResistorOutput
import com.example.domain.calculator.ResistorColor
import com.example.domain.calculator.ResistorColorCodeCalculator
import com.example.domain.calculator.SiPrefixCalculator
import com.example.domain.calculator.SiPrefixOutput
import com.example.domain.calculator.SmdResistorDecoder
import com.example.domain.calculator.SmdResistorOutput
import com.example.ui.components.BannerTone
import com.example.ui.components.CalculatorActionBar
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner
import com.example.ui.components.UnitDropdownChip

@Composable
fun LedResistorScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var supplyV by remember { mutableStateOf("") }
    var forwardV by remember { mutableStateOf("2.0") }
    var currentMa by remember { mutableStateOf("20") }
    var resultState by remember { mutableStateOf<DomainResult<LedResistorOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Calculate the series current-limiting resistor for a single LED.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField("Supply Voltage (Vs)", supplyV, { supplyV = it }, "e.g. 5", "V", testTag = "led_vs_input")
        LabeledNumberField("LED Forward Voltage (Vf)", forwardV, { forwardV = it }, "Red ~2.0, Blue/White ~3.2", "V", testTag = "led_vf_input")
        LabeledNumberField("Target LED Current (If)", currentMa, { currentMa = it }, "Typical 10–20", "mA", testTag = "led_if_input")

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = LedResistorCalculator.calculate(supplyV, forwardV, currentMa)
            },
            onReset = {
                supplyV = ""; forwardV = "2.0"; currentMa = "20"; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = listOf(
                        CalculationFieldItem("Supply Voltage (Vs)", supplyV.trim(), "V"),
                        CalculationFieldItem("Forward Voltage (Vf)", forwardV.trim(), "V"),
                        CalculationFieldItem("Target Current (If)", currentMa.trim(), "mA")
                    )
                    val (exactVal, exactUnit) = NumberFormatter.formatResistance(out.exactOhms)
                    val (e24Val, e24Unit) = NumberFormatter.formatResistance(out.nearestE24Ohms)
                    val results = listOf(
                        CalculationFieldItem("Exact Resistance", exactVal, exactUnit),
                        CalculationFieldItem("Nearest E24 Standard", e24Val, e24Unit),
                        CalculationFieldItem("Actual Current", NumberFormatter.formatGeneral(out.actualCurrentMa), "mA")
                    )
                    onSaveHistory(inputs, results, out.recommendedWattageRating)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (exactVal, exactUnit) = NumberFormatter.formatResistance(out.exactOhms)
                val (e24Val, e24Unit) = NumberFormatter.formatResistance(out.nearestE24Ohms)
                ResultCard(
                    title = "LED Limiting Resistor",
                    formulaText = "R = (Vs − Vf) / If",
                    assumptionText = "Recommended rating: ${out.recommendedWattageRating}. Always derate resistor power by at least 2× for long-term reliability.",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Exact Resistance", exactVal, exactUnit)
                    ResultMetricRow("Nearest Standard (E24)", e24Val, e24Unit, highlight = true)
                    ResultMetricRow("Actual LED Current (E24)", NumberFormatter.formatGeneral(out.actualCurrentMa), "mA")
                    ResultMetricRow("Resistor Power Dissipation", NumberFormatter.formatGeneral(out.resistorPowerWatts * 1000.0), "mW")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun ResistorColorCodeScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var bandCount by remember { mutableIntStateOf(4) }
    var band1 by remember { mutableStateOf(ResistorColor.BROWN) }
    var band2 by remember { mutableStateOf(ResistorColor.BLACK) }
    var band3 by remember { mutableStateOf(ResistorColor.BLACK) }
    var multiplier by remember { mutableStateOf(ResistorColor.RED) }
    var tolerance by remember { mutableStateOf(ResistorColor.GOLD) }

    val calcResult = remember(bandCount, band1, band2, band3, multiplier, tolerance) {
        if (bandCount == 4) {
            ResistorColorCodeCalculator.calculate4Band(band1, band2, multiplier, tolerance)
        } else {
            ResistorColorCodeCalculator.calculate5Band(band1, band2, band3, multiplier, tolerance)
        }
    }

    val bandsForPreview = remember(bandCount, band1, band2, band3, multiplier, tolerance) {
        if (bandCount == 4) listOf(band1, band2, multiplier, tolerance)
        else listOf(band1, band2, band3, multiplier, tolerance)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(4, 5).forEachIndexed { idx, count ->
                SegmentedButton(
                    selected = bandCount == count,
                    onClick = { bandCount = count },
                    shape = SegmentedButtonDefaults.itemShape(idx, 2)
                ) {
                    Text("$count-Band")
                }
            }
        }

        // Visual Axial Resistor Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
        ) {
            val leadY = size.height / 2f
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(16f, leadY),
                end = Offset(size.width - 16f, leadY),
                strokeWidth = 8f
            )
            val bodyLeft = size.width * 0.16f
            val bodyWidth = size.width * 0.68f
            val bodyTop = size.height * 0.16f
            val bodyHeight = size.height * 0.68f
            val bodyColor = if (bandCount == 4) Color(0xFFE5C49F) else Color(0xFF81D4FA)
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyWidth, bodyHeight),
                cornerRadius = CornerRadius(24f, 24f)
            )
            val stripeWidth = bodyWidth * 0.065f
            val spacing = bodyWidth / (bandsForPreview.size + 1.5f)
            bandsForPreview.forEachIndexed { index, band ->
                val x = bodyLeft + spacing * (index + 0.8f) + if (index == bandsForPreview.lastIndex) spacing * 0.35f else 0f
                drawRect(
                    color = Color(band.colorHex),
                    topLeft = Offset(x, bodyTop),
                    size = Size(stripeWidth, bodyHeight)
                )
            }
        }

        ColorBandSelector("Band 1 (1st Digit)", ResistorColorCodeCalculator.firstDigitColors, band1) { band1 = it }
        ColorBandSelector("Band 2 (2nd Digit)", ResistorColorCodeCalculator.digitColors, band2) { band2 = it }
        if (bandCount == 5) {
            ColorBandSelector("Band 3 (3rd Digit)", ResistorColorCodeCalculator.digitColors, band3) { band3 = it }
        }
        ColorBandSelector("Multiplier", ResistorColorCodeCalculator.multiplierColors, multiplier) { multiplier = it }
        ColorBandSelector("Tolerance", ResistorColorCodeCalculator.toleranceColors, tolerance) { tolerance = it }

        val success = (calcResult as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = null,
            onReset = {
                band1 = ResistorColor.BROWN
                band2 = ResistorColor.BLACK
                band3 = ResistorColor.BLACK
                multiplier = ResistorColor.RED
                tolerance = ResistorColor.GOLD
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = bandsForPreview.mapIndexed { i, c ->
                        CalculationFieldItem("Band ${i + 1}", c.label, "")
                    }
                    val (rVal, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms)
                    val results = listOf(
                        CalculationFieldItem("Resistance", rVal, rUnit),
                        CalculationFieldItem("Tolerance", "±${NumberFormatter.formatGeneral(out.tolerancePercent)}", "%")
                    )
                    onSaveHistory(inputs, results, "$bandCount-band axial resistor")
                }
            }
        )

        if (success != null) {
            val (rVal, rUnit) = NumberFormatter.formatResistance(success.resistanceOhms)
            val (minVal, minUnit) = NumberFormatter.formatResistance(success.minOhms)
            val (maxVal, maxUnit) = NumberFormatter.formatResistance(success.maxOhms)
            ResultCard(
                title = "Decoded Resistor Value",
                formulaText = success.bandSummary,
                assumptionText = "Standard IEC 60062 color coding.",
                showFormulaInitially = showFormulaInitially
            ) {
                ResultMetricRow("Resistance", "$rVal $rUnit", "±${NumberFormatter.formatGeneral(success.tolerancePercent)}%", highlight = true)
                ResultMetricRow("Minimum Value", minVal, minUnit)
                ResultMetricRow("Maximum Value", maxVal, maxUnit)
            }
        }
    }
}

@Composable
private fun ColorBandSelector(
    label: String,
    options: List<ResistorColor>,
    selected: ResistorColor,
    onSelect: (ResistorColor) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label: ${selected.label}",
            style = MaterialTheme.typography.labelLarge
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(options) { color ->
                val isSelected = color == selected
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(color.colorHex))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onSelect(color) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (color == ResistorColor.WHITE || color == ResistorColor.YELLOW) Color.Black
                                    else Color.White
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmdResistorScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var code by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<SmdResistorOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Supports 3-digit (e.g. 472), 4-digit (e.g. 1002), and R-notation (e.g. 4R7, R22).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(
            label = "SMD Marking Code",
            value = code,
            onValueChange = { code = it },
            placeholder = "472, 1002, or 4R7",
            keyboardType = KeyboardType.Ascii,
            testTag = "smd_code_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = SmdResistorDecoder.decode(code) },
            onReset = { code = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val (rVal, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms)
                    onSaveHistory(
                        listOf(CalculationFieldItem("SMD Code", out.code, "")),
                        listOf(CalculationFieldItem("Resistance", rVal, rUnit)),
                        out.notationType
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid SMD Code", state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (rVal, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms)
                ResultCard(
                    title = out.notationType,
                    formulaText = out.breakdown,
                    assumptionText = "EIA-96 2-digit+letter alphanumeric codes are outside basic 3/4-digit and R-notation decoding.",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Resistance", rVal, rUnit, highlight = true)
                    ResultMetricRow("Exact Ohms", NumberFormatter.formatGeneral(out.resistanceOhms), "Ω")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun SiPrefixScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var rawValue by remember { mutableStateOf("") }
    var fromPrefix by remember { mutableStateOf(SiPrefix.MILLI) }
    var toPrefix by remember { mutableStateOf(SiPrefix.MICRO) }
    var resultState by remember { mutableStateOf<DomainResult<SiPrefixOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Scale engineering quantities cleanly between SI prefixes.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(
            label = "Input Value",
            value = rawValue,
            onValueChange = { rawValue = it },
            placeholder = "e.g. 4.7",
            unitLabel = fromPrefix.symbol.ifEmpty { "base" },
            testTag = "si_value_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("From Prefix", style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(fromPrefix, SiPrefix.entries, { it.label }, { fromPrefix = it })
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("To Prefix", style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(toPrefix, SiPrefix.entries, { it.label }, { toPrefix = it })
            }
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = SiPrefixCalculator.convert(rawValue, fromPrefix, toPrefix)
            },
            onReset = { rawValue = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("Input", NumberFormatter.formatGeneral(out.inputValue), out.fromPrefix.symbol.ifEmpty { "base" })),
                        listOf(CalculationFieldItem("Converted", NumberFormatter.formatGeneral(out.convertedValue), out.toPrefix.symbol.ifEmpty { "base" })),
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
                    title = "SI Prefix Conversion",
                    formulaText = "Scale factor = 10^(${out.fromPrefix.exponent} − ${out.toPrefix.exponent}) = 10^(${out.fromPrefix.exponent - out.toPrefix.exponent})",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(
                        label = "Converted (${out.toPrefix.label})",
                        value = NumberFormatter.formatGeneral(out.convertedValue),
                        unit = out.toPrefix.symbol.ifEmpty { "base" },
                        highlight = true
                    )
                    out.allPrefixes.forEach { (prefix, valScaled) ->
                        ResultMetricRow(
                            label = prefix.label,
                            value = NumberFormatter.formatGeneral(valScaled),
                            unit = prefix.symbol.ifEmpty { "base" }
                        )
                    }
                }
            }
            null -> Unit
        }
    }
}
