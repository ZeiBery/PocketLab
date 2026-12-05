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
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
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
    val locale = LocalAppLocale.current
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
                    Text("${tr(locale, "Sudut", "Angles")}: ${unit.label}")
                }
            }
        }

        OutlinedTextField(
            value = expression,
            onValueChange = { expression = it },
            label = { Text(tr(locale, "Ekspresi", "Expression")) },
            placeholder = { Text(tr(locale, "mis. 2 * sin(30) + √(16)", "e.g. 2 * sin(30) + √(16)")) },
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
                                        resultState = ScientificCalculator.evaluate(expression, angleUnit, locale)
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
            onCalculate = { resultState = ScientificCalculator.evaluate(expression, angleUnit, locale) },
            onReset = { expression = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("${tr(locale, "Ekspresi", "Expression")} (${out.angleUnit.label})", out.expression, "")),
                        listOf(CalculationFieldItem(tr(locale, "Hasil", "Result"), NumberFormatter.formatGeneral(out.result, locale), "")),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Kesalahan Evaluasi", "Evaluation Error"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Hasil Evaluasi (${out.angleUnit.label})", "Evaluated Result (${out.angleUnit.label})"),
                    formulaText = out.expression,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Hasil", "Result"), NumberFormatter.formatGeneral(out.result, locale), "", highlight = true)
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
    val locale = LocalAppLocale.current
    var rawInput by remember { mutableStateOf("") }
    var sourceBase by remember { mutableStateOf(NumberBase.DECIMAL) }
    var resultState by remember { mutableStateOf<DomainResult<BaseConversionOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Konversi bilangan bulat non-negatif antara Biner, Oktal, Desimal, dan Heksadesimal.", "Convert non-negative integers across Binary, Octal, Decimal, and Hexadecimal."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        UnitDropdownChip(
            selected = sourceBase,
            options = NumberBase.entries,
            labelProvider = { "${tr(locale, "Dari", "From")}: ${it.label(locale)}" },
            onSelected = { sourceBase = it },
            testTag = "base_source_selector"
        )
        LabeledNumberField(
            label = "${tr(locale, "Masukan", "Input")} (${sourceBase.label(locale)})",
            value = rawInput,
            onValueChange = { rawInput = it },
            placeholder = when (sourceBase) {
                NumberBase.BINARY -> tr(locale, "mis. 11111111", "e.g. 11111111")
                NumberBase.OCTAL -> tr(locale, "mis. 377", "e.g. 377")
                NumberBase.DECIMAL -> tr(locale, "mis. 255", "e.g. 255")
                NumberBase.HEX -> tr(locale, "mis. FF", "e.g. FF")
            },
            keyboardType = if (sourceBase == NumberBase.HEX) KeyboardType.Ascii else KeyboardType.Number,
            testTag = "base_value_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = BaseConverter.convert(rawInput, sourceBase, locale) },
            onReset = { rawInput = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem(sourceBase.label(locale), rawInput.trim(), "")),
                        listOf(
                            CalculationFieldItem(tr(locale, "Biner", "Binary"), out.binary, tr(locale, "basis 2", "base 2")),
                            CalculationFieldItem(tr(locale, "Oktal", "Octal"), out.octal, tr(locale, "basis 8", "base 8")),
                            CalculationFieldItem(tr(locale, "Desimal", "Decimal"), out.decimal, tr(locale, "basis 10", "base 10")),
                            CalculationFieldItem(tr(locale, "Heksadesimal", "Hexadecimal"), out.hex, tr(locale, "basis 16", "base 16"))
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Bilangan Tidak Valid", "Invalid Number"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Hasil Konversi Basis", "Base Conversion Results"),
                    formulaText = tr(locale, "Konversi radiks bilangan bulat 64-bit aman tanpa tanda", "64-bit unsigned-safe integer radix conversion"),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Desimal (10)", "Decimal (10)"), out.decimal, "", highlight = sourceBase != NumberBase.DECIMAL)
                    ResultMetricRow(tr(locale, "Heksadesimal (16)", "Hexadecimal (16)"), "0x${out.hex}", "", highlight = sourceBase != NumberBase.HEX)
                    ResultMetricRow(tr(locale, "Biner (2)", "Binary (2)"), out.binary, "", highlight = sourceBase != NumberBase.BINARY)
                    ResultMetricRow(tr(locale, "Oktal (8)", "Octal (8)"), "0o${out.octal}", "")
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
    val locale = LocalAppLocale.current
    var mode by remember { mutableStateOf(PercentageMode.PERCENT_OF) }
    var xRaw by remember { mutableStateOf("") }
    var yRaw by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<PercentageOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        UnitDropdownChip(
            selected = mode,
            options = PercentageMode.entries,
            labelProvider = { it.label(locale) },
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
            label = if (mode == PercentageMode.PERCENT_OF) tr(locale, "Persentase X (%)", "Percentage X (%)") else tr(locale, "Nilai X", "Value X"),
            value = xRaw,
            onValueChange = { xRaw = it },
            placeholder = tr(locale, "mis. 15", "e.g. 15"),
            testTag = "pct_x_input"
        )
        LabeledNumberField(
            label = tr(locale, "Nilai Y", "Value Y"),
            value = yRaw,
            onValueChange = { yRaw = it },
            placeholder = tr(locale, "mis. 200", "e.g. 200"),
            testTag = "pct_y_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = PercentageCalculator.calculate(mode, xRaw, yRaw, locale) },
            onReset = { xRaw = ""; yRaw = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val formatted = if (out.isPercentageResult) {
                        NumberFormatter.formatTwoDecimals(out.resultValue, locale = locale)
                    } else {
                        NumberFormatter.formatGeneral(out.resultValue, locale)
                    }
                    onSaveHistory(
                        listOf(
                            CalculationFieldItem("X", xRaw.trim(), if (mode == PercentageMode.PERCENT_OF) "%" else ""),
                            CalculationFieldItem("Y", yRaw.trim(), "")
                        ),
                        listOf(
                            CalculationFieldItem(out.mode.label(locale), formatted, if (out.isPercentageResult) "%" else "")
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
                val formatted = if (out.isPercentageResult) {
                    NumberFormatter.formatTwoDecimals(out.resultValue, locale = locale)
                } else {
                    NumberFormatter.formatGeneral(out.resultValue, locale)
                }
                ResultCard(
                    title = out.mode.label(locale),
                    formulaText = out.mode.formulaHint,
                    assumptionText = out.explanation,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Hasil", "Result"), formatted, if (out.isPercentageResult) "%" else "", highlight = true)
                }
            }
            null -> Unit
        }
    }
}
