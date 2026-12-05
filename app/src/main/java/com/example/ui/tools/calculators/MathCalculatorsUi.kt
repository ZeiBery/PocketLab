package com.example.ui.tools.calculators

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.units.NumberFormatter
import com.example.core.validation.DomainResult
import com.example.data.models.CalculationFieldItem
import com.example.domain.calculator.AngleUnit
import com.example.domain.calculator.BaseConversionOutput
import com.example.domain.calculator.BaseConverter
import com.example.domain.calculator.NumberBase
import com.example.domain.calculator.PercentageCalculator
import com.example.domain.calculator.PercentageMode
import com.example.domain.calculator.PercentageOutput
import com.example.domain.calculator.ScientificCalculator
import com.example.domain.calculator.ScientificOutput
import com.example.ui.components.BannerTone
import com.example.ui.components.CalculatorActionBar
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner
import com.example.ui.components.UnitDropdownChip
import com.example.ui.theme.MonoFormulaStyle

@Composable
fun ScientificCalculatorScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var expression by remember { mutableStateOf("") }
    var angleUnit by remember { mutableStateOf(AngleUnit.DEG) }
    var resultState by remember { mutableStateOf<DomainResult<ScientificOutput>?>(null) }

    val keypadRows = remember {
        listOf(
            listOf("sin(", "cos(", "tan(", "√(", "^"),
            listOf("log(", "ln(", "(", ")", "÷"),
            listOf("7", "8", "9", "×", "DEL"),
            listOf("4", "5", "6", "−", "π"),
            listOf("1", "2", "3", "+", "e"),
            listOf("0", ".", "%", "AC", "=")
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            AngleUnit.entries.forEachIndexed { idx, unit ->
                SegmentedButton(
                    selected = angleUnit == unit,
                    onClick = { angleUnit = unit },
                    shape = SegmentedButtonDefaults.itemShape(idx, AngleUnit.entries.size)
                ) {
                    Text("Angles: ${unit.label}")
                }
            }
        }

        OutlinedTextField(
            value = expression,
            onValueChange = { expression = it },
            label = { Text("Expression") },
            placeholder = { Text("e.g. 2 * sin(30) + √(16)") },
            textStyle = MonoFormulaStyle,
            singleLine = false,
            maxLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sci_expression_input")
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            keypadRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        val isEquals = key == "="
                        val isClear = key == "AC" || key == "DEL"
                        FilledTonalButton(
                            onClick = {
                                when (key) {
                                    "AC" -> {
                                        expression = ""
                                        resultState = null
                                    }
                                    "DEL" -> {
                                        if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                    }
                                    "=" -> {
                                        resultState = ScientificCalculator.evaluate(expression, angleUnit)
                                    }
                                    else -> expression += key
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            colors = when {
                                isEquals -> ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                                isClear -> ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                                else -> ButtonDefaults.filledTonalButtonColors()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(key, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = ScientificCalculator.evaluate(expression, angleUnit) },
            onReset = { expression = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("Expression (${out.angleUnit.label})", out.expression, "")),
                        listOf(CalculationFieldItem("Result", NumberFormatter.formatGeneral(out.result), "")),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Evaluation Error", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "Evaluated Result (${out.angleUnit.label})",
                    formulaText = out.expression,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Result", NumberFormatter.formatGeneral(out.result), "", highlight = true)
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun BaseConverterScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var rawInput by remember { mutableStateOf("") }
    var sourceBase by remember { mutableStateOf(NumberBase.DECIMAL) }
    var resultState by remember { mutableStateOf<DomainResult<BaseConversionOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Convert non-negative integers across Binary, Octal, Decimal, and Hexadecimal.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        UnitDropdownChip(
            selected = sourceBase,
            options = NumberBase.entries,
            labelProvider = { "From: ${it.label}" },
            onSelected = { sourceBase = it },
            testTag = "base_source_selector"
        )
        LabeledNumberField(
            label = "Input (${sourceBase.label})",
            value = rawInput,
            onValueChange = { rawInput = it },
            placeholder = when (sourceBase) {
                NumberBase.BINARY -> "e.g. 11111111"
                NumberBase.OCTAL -> "e.g. 377"
                NumberBase.DECIMAL -> "e.g. 255"
                NumberBase.HEX -> "e.g. FF"
            },
            keyboardType = if (sourceBase == NumberBase.HEX) KeyboardType.Ascii else KeyboardType.Number,
            testTag = "base_value_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = BaseConverter.convert(rawInput, sourceBase) },
            onReset = { rawInput = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem(sourceBase.label, rawInput.trim(), "")),
                        listOf(
                            CalculationFieldItem("Binary", out.binary, "base 2"),
                            CalculationFieldItem("Octal", out.octal, "base 8"),
                            CalculationFieldItem("Decimal", out.decimal, "base 10"),
                            CalculationFieldItem("Hexadecimal", out.hex, "base 16")
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Number", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "Base Conversion Results",
                    formulaText = "64-bit unsigned-safe integer radix conversion",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Decimal (10)", out.decimal, "", highlight = sourceBase != NumberBase.DECIMAL)
                    ResultMetricRow("Hexadecimal (16)", "0x${out.hex}", "", highlight = sourceBase != NumberBase.HEX)
                    ResultMetricRow("Binary (2)", out.binary, "", highlight = sourceBase != NumberBase.BINARY)
                    ResultMetricRow("Octal (8)", "0o${out.octal}", "")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun PercentageCalculatorScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var mode by remember { mutableStateOf(PercentageMode.PERCENT_OF) }
    var xRaw by remember { mutableStateOf("") }
    var yRaw by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<PercentageOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        UnitDropdownChip(
            selected = mode,
            options = PercentageMode.entries,
            labelProvider = { it.label },
            onSelected = {
                mode = it
                resultState = null
            },
            testTag = "pct_mode_selector"
        )
        Text(
            text = mode.formulaHint,
            style = MonoFormulaStyle,
            color = MaterialTheme.colorScheme.primary
        )
        LabeledNumberField(
            label = if (mode == PercentageMode.PERCENT_OF) "Percentage X (%)" else "Value X",
            value = xRaw,
            onValueChange = { xRaw = it },
            placeholder = "e.g. 15",
            testTag = "pct_x_input"
        )
        LabeledNumberField(
            label = "Value Y",
            value = yRaw,
            onValueChange = { yRaw = it },
            placeholder = "e.g. 200",
            testTag = "pct_y_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = PercentageCalculator.calculate(mode, xRaw, yRaw) },
            onReset = { xRaw = ""; yRaw = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val formatted = if (out.isPercentageResult) {
                        NumberFormatter.formatTwoDecimals(out.resultValue)
                    } else {
                        NumberFormatter.formatGeneral(out.resultValue)
                    }
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem("X", xRaw.trim(), if (mode == PercentageMode.PERCENT_OF) "%" else ""),
                            CalculationFieldItem("Y", yRaw.trim(), "")
                        ),
                        listOf(
                            CalculationFieldItem(out.mode.label, formatted, if (out.isPercentageResult) "%" else "")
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
                val formatted = if (out.isPercentageResult) {
                    NumberFormatter.formatTwoDecimals(out.resultValue)
                } else {
                    NumberFormatter.formatGeneral(out.resultValue)
                }
                ResultCard(
                    title = out.mode.label,
                    formulaText = out.mode.formulaHint,
                    assumptionText = out.explanation,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Result", formatted, if (out.isPercentageResult) "%" else "", highlight = true)
                }
            }
            null -> Unit
        }
    }
}
