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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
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
    val locale = LocalAppLocale.current
    var supplyV by remember { mutableStateOf("") }
    var forwardV by remember { mutableStateOf("2.0") }
    var currentMa by remember { mutableStateOf("20") }
    var resultState by remember { mutableStateOf<DomainResult<LedResistorOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Hitung resistor pembatas arus seri untuk satu LED.", "Calculate the series current-limiting resistor for a single LED."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(tr(locale, "Tegangan Sumber (Vs)", "Supply Voltage (Vs)"), supplyV, { supplyV = it }, tr(locale, "mis. 5", "e.g. 5"), "V", testTag = "led_vs_input")
        LabeledNumberField(tr(locale, "Tegangan Maju LED (Vf)", "LED Forward Voltage (Vf)"), forwardV, { forwardV = it }, tr(locale, "Merah ~2.0, Biru/Putih ~3.2", "Red ~2.0, Blue/White ~3.2"), "V", testTag = "led_vf_input")
        LabeledNumberField(tr(locale, "Arus LED Target (If)", "Target LED Current (If)"), currentMa, { currentMa = it }, tr(locale, "Umumnya 10–20", "Typical 10–20"), "mA", testTag = "led_if_input")

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = LedResistorCalculator.calculate(supplyV, forwardV, currentMa, locale)
            },
            onReset = {
                supplyV = ""; forwardV = "2.0"; currentMa = "20"; resultState = null
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val inputs = listOf(
                        CalculationFieldItem(tr(locale, "Tegangan Sumber (Vs)", "Supply Voltage (Vs)"), supplyV.trim(), "V"),
                        CalculationFieldItem(tr(locale, "Tegangan Maju (Vf)", "Forward Voltage (Vf)"), forwardV.trim(), "V"),
                        CalculationFieldItem(tr(locale, "Arus Target (If)", "Target Current (If)"), currentMa.trim(), "mA")
                    )
                    val (exactVal, exactUnit) = NumberFormatter.formatResistance(out.exactOhms, locale)
                    val (e24Val, e24Unit) = NumberFormatter.formatResistance(out.nearestE24Ohms, locale)
                    val results = listOf(
                        CalculationFieldItem(tr(locale, "Resistansi Tepat", "Exact Resistance"), exactVal, exactUnit),
                        CalculationFieldItem(tr(locale, "Standar E24 Terdekat", "Nearest E24 Standard"), e24Val, e24Unit),
                        CalculationFieldItem(tr(locale, "Arus Aktual", "Actual Current"), NumberFormatter.formatGeneral(out.actualCurrentMa, locale), "mA")
                    )
                    onSaveHistory(inputs, results, out.recommendedWattageRating)
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Masukan Tidak Valid", "Invalid Input"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (exactVal, exactUnit) = NumberFormatter.formatResistance(out.exactOhms, locale)
                val (e24Val, e24Unit) = NumberFormatter.formatResistance(out.nearestE24Ohms, locale)
                ResultCard(
                    title = tr(locale, "Resistor Pembatas LED", "LED Limiting Resistor"),
                    formulaText = "R = (Vs − Vf) / If",
                    assumptionText = tr(
                        locale,
                        "Rekomendasi rating: ${out.recommendedWattageRating}. Beri margin daya minimal 2× untuk keandalan jangka panjang.",
                        "Recommended rating: ${out.recommendedWattageRating}. Always derate resistor power by at least 2× for long-term reliability."
                    ),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Resistansi Tepat", "Exact Resistance"), exactVal, exactUnit)
                    ResultMetricRow(tr(locale, "Standar Terdekat (E24)", "Nearest Standard (E24)"), e24Val, e24Unit, highlight = true)
                    ResultMetricRow(tr(locale, "Arus LED Aktual (E24)", "Actual LED Current (E24)"), NumberFormatter.formatGeneral(out.actualCurrentMa, locale), "mA")
                    ResultMetricRow(tr(locale, "Disipasi Daya Resistor", "Resistor Power Dissipation"), NumberFormatter.formatGeneral(out.resistorPowerWatts * 1000.0, locale), "mW")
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
    val locale = LocalAppLocale.current
    var bandCount by remember { mutableIntStateOf(4) }
    var band1 by remember { mutableStateOf(ResistorColor.BROWN) }
    var band2 by remember { mutableStateOf(ResistorColor.BLACK) }
    var band3 by remember { mutableStateOf(ResistorColor.BLACK) }
    var multiplier by remember { mutableStateOf(ResistorColor.RED) }
    var tolerance by remember { mutableStateOf(ResistorColor.GOLD) }

    val calcResult = remember(bandCount, band1, band2, band3, multiplier, tolerance, locale) {
        if (bandCount == 4) {
            ResistorColorCodeCalculator.calculate4Band(band1, band2, multiplier, tolerance, locale)
        } else {
            ResistorColorCodeCalculator.calculate5Band(band1, band2, band3, multiplier, tolerance, locale)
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
                    Text(tr(locale, "$count-Pita", "$count-Band"))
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

        ColorBandSelector(tr(locale, "Pita 1 (Digit ke-1)", "Band 1 (1st Digit)"), ResistorColorCodeCalculator.firstDigitColors, band1) { band1 = it }
        ColorBandSelector(tr(locale, "Pita 2 (Digit ke-2)", "Band 2 (2nd Digit)"), ResistorColorCodeCalculator.digitColors, band2) { band2 = it }
        if (bandCount == 5) {
            ColorBandSelector(tr(locale, "Pita 3 (Digit ke-3)", "Band 3 (3rd Digit)"), ResistorColorCodeCalculator.digitColors, band3) { band3 = it }
        }
        ColorBandSelector(tr(locale, "Pengali", "Multiplier"), ResistorColorCodeCalculator.multiplierColors, multiplier) { multiplier = it }
        ColorBandSelector(tr(locale, "Toleransi", "Tolerance"), ResistorColorCodeCalculator.toleranceColors, tolerance) { tolerance = it }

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
                        CalculationFieldItem(tr(locale, "Pita ${i + 1}", "Band ${i + 1}"), c.label(locale), "")
                    }
                    val (rVal, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms, locale)
                    val results = listOf(
                        CalculationFieldItem(tr(locale, "Resistansi", "Resistance"), rVal, rUnit),
                        CalculationFieldItem(tr(locale, "Toleransi", "Tolerance"), "±${NumberFormatter.formatGeneral(out.tolerancePercent, locale)}", "%")
                    )
                    onSaveHistory(inputs, results, tr(locale, "Resistor aksial $bandCount-pita", "$bandCount-band axial resistor"))
                }
            }
        )

        if (success != null) {
            val (rVal, rUnit) = NumberFormatter.formatResistance(success.resistanceOhms, locale)
            val (minVal, minUnit) = NumberFormatter.formatResistance(success.minOhms, locale)
            val (maxVal, maxUnit) = NumberFormatter.formatResistance(success.maxOhms, locale)
            ResultCard(
                title = tr(locale, "Nilai Resistor Terdekode", "Decoded Resistor Value"),
                formulaText = success.bandSummary,
                assumptionText = tr(locale, "Kode warna standar IEC 60062.", "Standard IEC 60062 color coding."),
                showFormulaInitially = showFormulaInitially
            ) {
                ResultMetricRow(tr(locale, "Resistansi", "Resistance"), "$rVal $rUnit", "±${NumberFormatter.formatGeneral(success.tolerancePercent, locale)}%", highlight = true)
                ResultMetricRow(tr(locale, "Nilai Minimum", "Minimum Value"), minVal, minUnit)
                ResultMetricRow(tr(locale, "Nilai Maksimum", "Maximum Value"), maxVal, maxUnit)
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
    val locale = LocalAppLocale.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "$label: ${selected.label(locale)}",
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
    val locale = LocalAppLocale.current
    var code by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<SmdResistorOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(
                locale,
                "Mendukung kode 3-digit (mis. 472), 4-digit (mis. 1002), dan notasi R (mis. 4R7, R22).",
                "Supports 3-digit (e.g. 472), 4-digit (e.g. 1002), and R-notation (e.g. 4R7, R22)."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(
            label = tr(locale, "Kode Penandaan SMD", "SMD Marking Code"),
            value = code,
            onValueChange = { code = it },
            placeholder = tr(locale, "472, 1002, atau 4R7", "472, 1002, or 4R7"),
            keyboardType = KeyboardType.Ascii,
            testTag = "smd_code_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = SmdResistorDecoder.decode(code, locale) },
            onReset = { code = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val (rVal, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms, locale)
                    onSaveHistory(
                        listOf(CalculationFieldItem(tr(locale, "Kode SMD", "SMD Code"), out.code, "")),
                        listOf(CalculationFieldItem(tr(locale, "Resistansi", "Resistance"), rVal, rUnit)),
                        out.notationType
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Kode SMD Tidak Valid", "Invalid SMD Code"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                val (rVal, rUnit) = NumberFormatter.formatResistance(out.resistanceOhms, locale)
                ResultCard(
                    title = out.notationType,
                    formulaText = out.breakdown,
                    assumptionText = tr(
                        locale,
                        "Kode alfanumerik EIA-96 2-digit+huruf berada di luar dekode dasar 3/4-digit dan notasi-R.",
                        "EIA-96 2-digit+letter alphanumeric codes are outside basic 3/4-digit and R-notation decoding."
                    ),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Resistansi", "Resistance"), rVal, rUnit, highlight = true)
                    ResultMetricRow(tr(locale, "Nilai Ohm Tepat", "Exact Ohms"), NumberFormatter.formatGeneral(out.resistanceOhms, locale), "Ω")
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
    val locale = LocalAppLocale.current
    var rawValue by remember { mutableStateOf("") }
    var fromPrefix by remember { mutableStateOf(SiPrefix.MILLI) }
    var toPrefix by remember { mutableStateOf(SiPrefix.MICRO) }
    var resultState by remember { mutableStateOf<DomainResult<SiPrefixOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Konversi besaran teknik secara presisi antar prefiks SI.", "Scale engineering quantities cleanly between SI prefixes."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(
            label = tr(locale, "Nilai Masukan", "Input Value"),
            value = rawValue,
            onValueChange = { rawValue = it },
            placeholder = tr(locale, "mis. 4,7", "e.g. 4.7"),
            unitLabel = fromPrefix.symbol.ifEmpty { tr(locale, "dasar", "base") },
            testTag = "si_value_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(tr(locale, "Dari Prefiks", "From Prefix"), style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(fromPrefix, SiPrefix.entries, { it.label }, { fromPrefix = it })
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(tr(locale, "Ke Prefiks", "To Prefix"), style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(toPrefix, SiPrefix.entries, { it.label }, { toPrefix = it })
            }
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = SiPrefixCalculator.convert(rawValue, fromPrefix, toPrefix, locale)
            },
            onReset = { rawValue = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem(tr(locale, "Masukan", "Input"), NumberFormatter.formatGeneral(out.inputValue, locale), out.fromPrefix.symbol.ifEmpty { tr(locale, "dasar", "base") })),
                        listOf(CalculationFieldItem(tr(locale, "Terkonversi", "Converted"), NumberFormatter.formatGeneral(out.convertedValue, locale), out.toPrefix.symbol.ifEmpty { tr(locale, "dasar", "base") })),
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
                    title = tr(locale, "Konversi Prefiks SI", "SI Prefix Conversion"),
                    formulaText = "${tr(locale, "Faktor skala", "Scale factor")} = 10^(${out.fromPrefix.exponent} − ${out.toPrefix.exponent}) = 10^(${out.fromPrefix.exponent - out.toPrefix.exponent})",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(
                        label = tr(locale, "Hasil (${out.toPrefix.label})", "Converted (${out.toPrefix.label})"),
                        value = NumberFormatter.formatGeneral(out.convertedValue, locale),
                        unit = out.toPrefix.symbol.ifEmpty { tr(locale, "dasar", "base") },
                        highlight = true
                    )
                    out.allPrefixes.forEach { (prefix, valScaled) ->
                        ResultMetricRow(
                            label = prefix.label,
                            value = NumberFormatter.formatGeneral(valScaled, locale),
                            unit = prefix.symbol.ifEmpty { tr(locale, "dasar", "base") }
                        )
                    }
                }
            }
            null -> Unit
        }
    }
}
