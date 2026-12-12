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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.core.units.NumberFormatter
import com.example.core.validation.DomainResult
import com.example.data.models.CalculationFieldItem
import com.example.domain.calculator.ElectrodeWeldingTimeCalculator
import com.example.domain.calculator.ElectrodeWeldingTimeOutput
import com.example.domain.calculator.EstimatedWeldingTimeOutput
import com.example.domain.calculator.MeasuredTravelSpeedOutput
import com.example.domain.calculator.TravelSpeedMode
import com.example.domain.calculator.WeldingTimeFormatter
import com.example.domain.calculator.WeldingTravelSpeedCalculator
import com.example.ui.components.BannerTone
import com.example.ui.components.CalculatorActionBar
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner

@Composable
fun WeldingElectrodeTimeScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var initialLength by remember { mutableStateOf("") }
    var timePerElectrode by remember { mutableStateOf("") }
    var weldPathPerElectrode by remember { mutableStateOf("") }
    var fullWeldLength by remember { mutableStateOf("") }
    var numberOfLayers by remember { mutableStateOf("") }
    var stubEnd by remember { mutableStateOf("50") }

    var resultState by remember { mutableStateOf<DomainResult<ElectrodeWeldingTimeOutput>?>(null) }
    var hadPreviousResult by remember { mutableStateOf(false) }

    fun markInputsDirty() {
        if (resultState is DomainResult.Success) {
            hadPreviousResult = true
        }
        resultState = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(
                locale,
                "Perkirakan kebutuhan jumlah elektroda, sisa pakai elektroda, dan estimasi waktu aktif pengelasan berdasarkan masukan Anda.",
                "Estimate electrode quantity, usable leftover electrode length, and active welding time mathematically from your inputs."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LabeledNumberField(
            label = tr(locale, "Panjang awal elektroda (mm)", "Initial electrode length (mm)"),
            value = initialLength,
            onValueChange = { initialLength = it; markInputsDirty() },
            placeholder = tr(locale, "mis. 350", "e.g. 350"),
            unitLabel = "mm",
            testTag = "weld_initial_len_input"
        )

        LabeledNumberField(
            label = tr(locale, "Waktu habis per elektroda (s)", "Time consumed per electrode (s)"),
            value = timePerElectrode,
            onValueChange = { timePerElectrode = it; markInputsDirty() },
            placeholder = tr(locale, "mis. 60", "e.g. 60"),
            unitLabel = "s",
            testTag = "weld_time_per_elec_input"
        )

        LabeledNumberField(
            label = tr(locale, "Panjang jalur las per elektroda (mm)", "Weld path length per electrode (mm)"),
            value = weldPathPerElectrode,
            onValueChange = { weldPathPerElectrode = it; markInputsDirty() },
            placeholder = tr(locale, "mis. 120", "e.g. 120"),
            unitLabel = "mm",
            testTag = "weld_path_per_elec_input"
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField(
                label = tr(locale, "Panjang las penuh (mm)", "Full weld length (mm)"),
                value = fullWeldLength,
                onValueChange = { fullWeldLength = it; markInputsDirty() },
                placeholder = tr(locale, "mis. 1000", "e.g. 1000"),
                unitLabel = "mm",
                testTag = "weld_full_len_input",
                modifier = Modifier.weight(1.25f)
            )
            LabeledNumberField(
                label = tr(locale, "Jumlah layer", "Number of layers"),
                value = numberOfLayers,
                onValueChange = { numberOfLayers = it; markInputsDirty() },
                placeholder = tr(locale, "mis. 3", "e.g. 3"),
                unitLabel = "layer",
                keyboardType = KeyboardType.Number,
                testTag = "weld_layers_input",
                modifier = Modifier.weight(0.95f)
            )
        }

        LabeledNumberField(
            label = tr(locale, "Panjang stub end (mm)", "Stub end (mm)"),
            value = stubEnd,
            onValueChange = { stubEnd = it; markInputsDirty() },
            placeholder = "50",
            unitLabel = "mm",
            supportingText = tr(
                locale,
                "Opsional; default 50 mm jika dikosongkan. Tidak boleh negatif dan harus lebih kecil dari panjang awal elektroda.",
                "Optional; defaults to 50 mm if left blank. Must be 0 or greater and less than initial electrode length."
            ),
            testTag = "weld_stub_end_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                hadPreviousResult = false
                resultState = ElectrodeWeldingTimeCalculator.calculate(
                    initialElectrodeLengthRaw = initialLength,
                    timeConsumedPerElectrodeRaw = timePerElectrode,
                    weldPathLengthPerElectrodeRaw = weldPathPerElectrode,
                    fullWeldLengthRaw = fullWeldLength,
                    numberOfLayersRaw = numberOfLayers,
                    stubEndRaw = stubEnd,
                    locale = locale
                )
            },
            onReset = {
                initialLength = ""
                timePerElectrode = ""
                weldPathPerElectrode = ""
                fullWeldLength = ""
                numberOfLayers = ""
                stubEnd = "50"
                resultState = null
                hadPreviousResult = false
            },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    val effectiveStub = stubEnd.trim().ifEmpty { "50" }
                    val leftoverDisplay = if (out.hasUsableLeftover) {
                        NumberFormatter.formatTwoDecimals(out.estimatedLeftoverLengthMm, locale = locale)
                    } else {
                        tr(locale, "Tidak ada sisa / pas", "No leftover / exact")
                    }
                    val leftoverUnit = if (out.hasUsableLeftover) "mm" else ""
                    val readableTime = WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, locale)

                    onSaveHistory(
                        listOf(
                            CalculationFieldItem(tr(locale, "Panjang elektroda awal", "Initial electrode length"), initialLength.trim(), "mm"),
                            CalculationFieldItem(tr(locale, "Waktu per elektroda", "Time per electrode"), timePerElectrode.trim(), "s"),
                            CalculationFieldItem(tr(locale, "Jalur per elektroda", "Path per electrode"), weldPathPerElectrode.trim(), "mm"),
                            CalculationFieldItem(tr(locale, "Panjang las penuh", "Full weld length"), fullWeldLength.trim(), "mm"),
                            CalculationFieldItem(tr(locale, "Jumlah layer", "Number of layers"), numberOfLayers.trim(), "layer"),
                            CalculationFieldItem("Stub end", effectiveStub, "mm")
                        ),
                        listOf(
                            CalculationFieldItem(
                                tr(locale, "Total panjang jalur las", "Total weld path length"),
                                NumberFormatter.formatTwoDecimals(out.totalWeldPathLengthMm, locale = locale),
                                "mm"
                            ),
                            CalculationFieldItem(
                                tr(locale, "Elektroda teoritis", "Theoretical electrodes"),
                                NumberFormatter.formatTwoDecimals(out.theoreticalElectrodeQuantity, locale = locale),
                                ""
                            ),
                            CalculationFieldItem(
                                tr(locale, "Elektroda fisik disiapkan", "Physical electrodes to provide"),
                                NumberFormatter.formatInteger(out.physicalElectrodeQuantity, locale),
                                tr(locale, "buah", "pcs")
                            ),
                            CalculationFieldItem(
                                tr(locale, "Estimasi sisa pakai", "Estimated leftover"),
                                leftoverDisplay,
                                leftoverUnit
                            ),
                            CalculationFieldItem(
                                tr(locale, "Waktu aktif (detik)", "Active time (s)"),
                                NumberFormatter.formatTwoDecimals(out.estimatedActiveTimeSeconds, locale = locale),
                                "s"
                            ),
                            CalculationFieldItem(
                                tr(locale, "Waktu aktif (menit & detik)", "Active time (min & s)"),
                                readableTime,
                                ""
                            )
                        ),
                        tr(
                            locale,
                            "Estimasi matematis murni; sisa tidak memasukkan stub end dan waktu aktif belum mencakup jeda, persiapan, atau penggantian elektroda.",
                            "Purely mathematical estimate; leftover excludes stub end and active time excludes pauses, preparation, or electrode changes."
                        )
                    )
                }
            }
        )

        if (hadPreviousResult && resultState == null) {
            StatusBanner(
                tone = BannerTone.INFO,
                title = tr(locale, "Input Diubah", "Inputs Changed"),
                message = tr(
                    locale,
                    "Hasil sebelumnya disembunyikan agar tidak keliru. Tekan Hitung untuk memperbarui hasil.",
                    "Previous results were cleared so stale values are not shown. Tap Calculate to compute updated results."
                )
            )
        }

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(
                tone = BannerTone.ERROR,
                title = tr(locale, "Masukan Tidak Valid", "Invalid Input"),
                message = state.message
            )
            is DomainResult.Success -> {
                val out = state.data
                val leftoverFormatted = if (out.hasUsableLeftover) {
                    NumberFormatter.formatTwoDecimals(out.estimatedLeftoverLengthMm, locale = locale)
                } else {
                    tr(locale, "Tidak ada sisa / pas", "No leftover / exact")
                }
                val leftoverUnit = if (out.hasUsableLeftover) "mm" else ""
                val readableTime = WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, locale)

                ResultCard(
                    title = tr(locale, "Hasil Estimasi Elektroda & Waktu Las", "Electrode & Welding Time Results"),
                    formulaText = buildString {
                        append("usable = initial − stub_end\n")
                        append("total_path = full_length × layers\n")
                        append("N_theoretical = total_path / path_per_electrode\n")
                        append("N_physical = ceil(N_theoretical)\n")
                        append("leftover = (N_physical − N_theoretical) × usable\n")
                        append("t_active = N_theoretical × time_per_electrode")
                    },
                    assumptionText = tr(
                        locale,
                        "Sisa elektroda tidak memasukkan stub end karena sudah dikurangkan dari panjang pakai (ambang sisa > 0,1 mm). Waktu aktif adalah rasio matematis input dan tidak mencakup jeda, persiapan, penggantian elektroda, atau aktivitas non-pengelasan kecuali sudah termasuk dalam waktu per elektroda.",
                        "Leftover excludes stub end because it is already subtracted from usable electrode length (threshold > 0.1 mm). Active time is calculated from input ratios and excludes pauses, preparation, electrode changes, and non-welding time unless already included in user input."
                    ),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(
                        label = tr(locale, "Total panjang jalur las", "Total weld path length"),
                        value = NumberFormatter.formatTwoDecimals(out.totalWeldPathLengthMm, locale = locale),
                        unit = "mm"
                    )
                    ResultMetricRow(
                        label = tr(locale, "Jumlah elektroda teoritis", "Theoretical electrode quantity"),
                        value = NumberFormatter.formatTwoDecimals(out.theoreticalElectrodeQuantity, locale = locale),
                        unit = ""
                    )
                    ResultMetricRow(
                        label = tr(locale, "Jumlah elektroda fisik", "Physical electrode quantity"),
                        value = NumberFormatter.formatInteger(out.physicalElectrodeQuantity, locale),
                        unit = tr(locale, "elektroda", "electrodes"),
                        highlight = true
                    )
                    ResultMetricRow(
                        label = tr(locale, "Estimasi sisa pakai elektroda", "Estimated leftover length"),
                        value = leftoverFormatted,
                        unit = leftoverUnit
                    )
                    ResultMetricRow(
                        label = tr(locale, "Estimasi waktu aktif (detik)", "Estimated active welding time (s)"),
                        value = NumberFormatter.formatTwoDecimals(out.estimatedActiveTimeSeconds, locale = locale),
                        unit = "s"
                    )
                    ResultMetricRow(
                        label = tr(locale, "Estimasi waktu aktif", "Estimated active welding time"),
                        value = readableTime,
                        unit = "",
                        highlight = true
                    )
                }
            }
            null -> Unit
        }
    }
}

private sealed interface TravelSpeedResult {
    data class MeasuredSpeed(val output: MeasuredTravelSpeedOutput) : TravelSpeedResult
    data class EstimatedTime(val output: EstimatedWeldingTimeOutput) : TravelSpeedResult
}

@Composable
fun WeldingTravelSpeedScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    val locale = LocalAppLocale.current
    var mode by remember { mutableStateOf(TravelSpeedMode.MEASURE_SPEED) }

    // Mode A inputs
    var measuredPathLength by remember { mutableStateOf("") }
    var activeArcOnDuration by remember { mutableStateOf("") }

    // Mode B inputs
    var totalWeldPathLength by remember { mutableStateOf("") }
    var travelSpeedMmPerMin by remember { mutableStateOf("") }

    var resultState by remember { mutableStateOf<DomainResult<TravelSpeedResult>?>(null) }
    var hadPreviousResult by remember { mutableStateOf(false) }

    fun markInputsDirty() {
        if (resultState is DomainResult.Success) {
            hadPreviousResult = true
        }
        resultState = null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(
                locale,
                "Hitung kecepatan gerak pengelasan dari pengukuran, atau perkirakan waktu aktif dari panjang jalur total dan kecepatan.",
                "Calculate welding travel speed from measured data, or estimate active time from total weld path length and travel speed."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TravelSpeedMode.entries.forEachIndexed { idx, m ->
                SegmentedButton(
                    selected = mode == m,
                    onClick = {
                        if (mode != m) {
                            mode = m
                            resultState = null
                            hadPreviousResult = false
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(idx, TravelSpeedMode.entries.size),
                    modifier = Modifier.testTag(
                        if (m == TravelSpeedMode.MEASURE_SPEED) "weld_mode_speed" else "weld_mode_time"
                    )
                ) {
                    Text(
                        text = m.label(locale),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (mode == TravelSpeedMode.MEASURE_SPEED) {
            StatusBanner(
                tone = BannerTone.INFO,
                title = tr(locale, "Tentang Durasi Arc-On Aktif", "About Active Arc-On Duration"),
                message = tr(
                    locale,
                    "Durasi aktif hanya mencakup waktu busur menyala (arc-on) yang Anda masukkan. Jeda, penggantian elektroda, restart, dan persiapan tidak termasuk.",
                    "Active duration includes only user-entered arc-on time. Pauses, electrode changes, restarts, and preparation are excluded."
                )
            )
            LabeledNumberField(
                label = tr(locale, "Panjang jalur las terukur (mm)", "Measured weld path length (mm)"),
                value = measuredPathLength,
                onValueChange = { measuredPathLength = it; markInputsDirty() },
                placeholder = tr(locale, "mis. 150", "e.g. 150"),
                unitLabel = "mm",
                testTag = "weld_speed_len_input"
            )
            LabeledNumberField(
                label = tr(locale, "Durasi arc-on aktif (s)", "Active arc-on duration (s)"),
                value = activeArcOnDuration,
                onValueChange = { activeArcOnDuration = it; markInputsDirty() },
                placeholder = tr(locale, "mis. 50", "e.g. 50"),
                unitLabel = "s",
                testTag = "weld_speed_dur_input"
            )
        } else {
            StatusBanner(
                tone = BannerTone.INFO,
                title = tr(locale, "Cakupan Panjang Total & Waktu Aktif", "Total Path & Active Time Scope"),
                message = tr(
                    locale,
                    "Untuk pekerjaan multi-layer, masukkan panjang total yang sudah mencakup seluruh layer (Mode B tidak menambahkan jumlah layer secara otomatis). Hasil waktu belum mencakup jeda atau persiapan.",
                    "For multi-layer work, enter the total length across all layers (Mode B does not add layer count automatically). Estimated time excludes pauses and preparation."
                )
            )
            LabeledNumberField(
                label = tr(locale, "Panjang total jalur las (mm)", "Total weld path length (mm)"),
                value = totalWeldPathLength,
                onValueChange = { totalWeldPathLength = it; markInputsDirty() },
                placeholder = tr(locale, "mis. 3000", "e.g. 3000"),
                unitLabel = "mm",
                testTag = "weld_time_total_len_input"
            )
            LabeledNumberField(
                label = tr(locale, "Kecepatan gerak (mm/min)", "Travel speed (mm/min)"),
                value = travelSpeedMmPerMin,
                onValueChange = { travelSpeedMmPerMin = it; markInputsDirty() },
                placeholder = tr(locale, "mis. 180", "e.g. 180"),
                unitLabel = "mm/min",
                testTag = "weld_time_speed_input"
            )
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                hadPreviousResult = false
                resultState = if (mode == TravelSpeedMode.MEASURE_SPEED) {
                    when (val res = WeldingTravelSpeedCalculator.calculateMeasuredSpeed(measuredPathLength, activeArcOnDuration, locale)) {
                        is DomainResult.Error -> res
                        is DomainResult.Success -> DomainResult.Success(TravelSpeedResult.MeasuredSpeed(res.data))
                    }
                } else {
                    when (val res = WeldingTravelSpeedCalculator.estimateActiveTime(totalWeldPathLength, travelSpeedMmPerMin, locale)) {
                        is DomainResult.Error -> res
                        is DomainResult.Success -> DomainResult.Success(TravelSpeedResult.EstimatedTime(res.data))
                    }
                }
            },
            onReset = {
                if (mode == TravelSpeedMode.MEASURE_SPEED) {
                    measuredPathLength = ""
                    activeArcOnDuration = ""
                } else {
                    totalWeldPathLength = ""
                    travelSpeedMmPerMin = ""
                }
                resultState = null
                hadPreviousResult = false
            },
            canSave = success != null,
            onSaveToHistory = {
                when (success) {
                    is TravelSpeedResult.MeasuredSpeed -> {
                        val out = success.output
                        onSaveHistory(
                            listOf(
                                CalculationFieldItem(tr(locale, "Mode", "Mode"), mode.label(locale), ""),
                                CalculationFieldItem(tr(locale, "Panjang jalur terukur", "Measured weld path"), measuredPathLength.trim(), "mm"),
                                CalculationFieldItem(tr(locale, "Durasi arc-on aktif", "Active arc-on duration"), activeArcOnDuration.trim(), "s")
                            ),
                            listOf(
                                CalculationFieldItem(
                                    tr(locale, "Kecepatan gerak (mm/s)", "Travel speed (mm/s)"),
                                    NumberFormatter.formatTwoDecimals(out.travelSpeedMmPerSecond, locale = locale),
                                    "mm/s"
                                ),
                                CalculationFieldItem(
                                    tr(locale, "Kecepatan gerak (mm/min)", "Travel speed (mm/min)"),
                                    NumberFormatter.formatTwoDecimals(out.travelSpeedMmPerMinute, locale = locale),
                                    "mm/min"
                                )
                            ),
                            tr(
                                locale,
                                "Durasi aktif hanya mencakup waktu arc-on; jeda, penggantian elektroda, restart, dan persiapan tidak termasuk.",
                                "Active duration includes arc-on time only; pauses, electrode changes, restarts, and preparation are excluded."
                            )
                        )
                    }
                    is TravelSpeedResult.EstimatedTime -> {
                        val out = success.output
                        val readableTime = WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, locale)
                        onSaveHistory(
                            listOf(
                                CalculationFieldItem(tr(locale, "Mode", "Mode"), mode.label(locale), ""),
                                CalculationFieldItem(tr(locale, "Panjang total jalur las", "Total weld path length"), totalWeldPathLength.trim(), "mm"),
                                CalculationFieldItem(tr(locale, "Kecepatan gerak", "Travel speed"), travelSpeedMmPerMin.trim(), "mm/min")
                            ),
                            listOf(
                                CalculationFieldItem(
                                    tr(locale, "Estimasi waktu aktif (s)", "Estimated active time (s)"),
                                    NumberFormatter.formatTwoDecimals(out.estimatedActiveTimeSeconds, locale = locale),
                                    "s"
                                ),
                                CalculationFieldItem(
                                    tr(locale, "Estimasi waktu aktif", "Estimated active time"),
                                    readableTime,
                                    ""
                                )
                            ),
                            tr(
                                locale,
                                "Panjang total sudah mencakup seluruh layer. Hasil waktu merupakan estimasi arc-on aktif tanpa jeda atau persiapan.",
                                "Total length must include all layers. Estimated time represents active arc-on time without pauses or preparation."
                            )
                        )
                    }
                    null -> Unit
                }
            }
        )

        if (hadPreviousResult && resultState == null) {
            StatusBanner(
                tone = BannerTone.INFO,
                title = tr(locale, "Input Diubah", "Inputs Changed"),
                message = tr(
                    locale,
                    "Hasil sebelumnya disembunyikan agar tidak keliru. Tekan Hitung untuk memperbarui hasil.",
                    "Previous results were cleared so stale values are not shown. Tap Calculate to compute updated results."
                )
            )
        }

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(
                tone = BannerTone.ERROR,
                title = tr(locale, "Masukan Tidak Valid", "Invalid Input"),
                message = state.message
            )
            is DomainResult.Success -> {
                when (val payload = state.data) {
                    is TravelSpeedResult.MeasuredSpeed -> {
                        val out = payload.output
                        ResultCard(
                            title = tr(locale, "Hasil Kecepatan Gerak Terukur", "Measured Travel Speed Results"),
                            formulaText = "v(mm/s) = L(mm) / t(s)\nv(mm/min) = v(mm/s) × 60",
                            assumptionText = tr(
                                locale,
                                "Perhitungan matematis murni dari panjang dan durasi arc-on yang Anda masukkan. Jeda, penggantian elektroda, restart, dan persiapan tidak termasuk.",
                                "Purely mathematical calculation from your entered path length and arc-on duration. Pauses, electrode changes, restarts, and preparation are excluded."
                            ),
                            showFormulaInitially = showFormulaInitially
                        ) {
                            ResultMetricRow(
                                label = tr(locale, "Kecepatan gerak (mm/s)", "Travel speed (mm/s)"),
                                value = NumberFormatter.formatTwoDecimals(out.travelSpeedMmPerSecond, locale = locale),
                                unit = "mm/s",
                                highlight = true
                            )
                            ResultMetricRow(
                                label = tr(locale, "Kecepatan gerak (mm/min)", "Travel speed (mm/min)"),
                                value = NumberFormatter.formatTwoDecimals(out.travelSpeedMmPerMinute, locale = locale),
                                unit = "mm/min"
                            )
                        }
                    }
                    is TravelSpeedResult.EstimatedTime -> {
                        val out = payload.output
                        val readableTime = WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, locale)
                        ResultCard(
                            title = tr(locale, "Hasil Estimasi Waktu Aktif", "Estimated Active Welding Time"),
                            formulaText = "t_active(s) = (L_total(mm) / v(mm/min)) × 60",
                            assumptionText = tr(
                                locale,
                                "Perhitungan matematis murni; panjang total harus sudah mencakup semua layer. Jeda, penggantian elektroda, restart, dan persiapan tidak termasuk.",
                                "Purely mathematical calculation; total length must already include all layers. Pauses, electrode changes, restarts, and preparation are excluded."
                            ),
                            showFormulaInitially = showFormulaInitially
                        ) {
                            ResultMetricRow(
                                label = tr(locale, "Estimasi waktu aktif (detik)", "Estimated active welding time (s)"),
                                value = NumberFormatter.formatTwoDecimals(out.estimatedActiveTimeSeconds, locale = locale),
                                unit = "s"
                            )
                            ResultMetricRow(
                                label = tr(locale, "Estimasi waktu aktif", "Estimated active welding time"),
                                value = readableTime,
                                unit = "",
                                highlight = true
                            )
                        }
                    }
                }
            }
            null -> Unit
        }
    }
}
