package com.example.domain.calculator

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.core.units.NumberFormatter
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator
import kotlin.math.ceil
import kotlin.math.round

object WeldingTimeFormatter {
    fun formatMinutesAndSeconds(totalSeconds: Double, locale: AppLocale): String {
        if (!totalSeconds.isFinite() || totalSeconds < 0.0) {
            return tr(locale, "Tidak valid", "Invalid")
        }
        val roundedDouble = round(totalSeconds)
        if (!roundedDouble.isFinite() || roundedDouble > Long.MAX_VALUE.toDouble()) {
            return tr(locale, "Di luar batas", "Out of range")
        }
        val roundedTotal = roundedDouble.toLong().coerceAtLeast(0L)
        val minutes = roundedTotal / 60L
        val seconds = roundedTotal % 60L
        val formattedMinutes = NumberFormatter.formatInteger(minutes, locale)
        return if (locale == AppLocale.ID) {
            "$formattedMinutes menit $seconds detik"
        } else {
            "$formattedMinutes min $seconds s"
        }
    }
}

// Calculator A: Electrode & Welding Time Estimator
data class ElectrodeWeldingTimeOutput(
    val usableElectrodeLengthMm: Double,
    val totalWeldPathLengthMm: Double,
    val theoreticalElectrodeQuantity: Double,
    val physicalElectrodeQuantity: Long,
    val estimatedLeftoverLengthMm: Double,
    val hasUsableLeftover: Boolean,
    val estimatedActiveTimeSeconds: Double
) {
    companion object {
        const val DEFAULT_STUB_END_MM = 50.0
        const val LEFTOVER_THRESHOLD_MM = 0.1
    }
}

object ElectrodeWeldingTimeCalculator {

    fun calculate(
        initialElectrodeLengthRaw: String,
        timeConsumedPerElectrodeRaw: String,
        weldPathLengthPerElectrodeRaw: String,
        fullWeldLengthRaw: String,
        numberOfLayersRaw: String,
        stubEndRaw: String = "",
        locale: AppLocale = AppLocale.ID
    ): DomainResult<ElectrodeWeldingTimeOutput> {
        val initialLengthLabel = tr(locale, "Panjang awal elektroda (mm)", "Initial electrode length (mm)")
        val timePerElectrodeLabel = tr(locale, "Waktu habis per elektroda (s)", "Time consumed per electrode (s)")
        val weldPathPerElectrodeLabel = tr(locale, "Panjang jalur las per elektroda (mm)", "Weld path length per electrode (mm)")
        val fullWeldLengthLabel = tr(locale, "Panjang jalur las penuh (mm)", "Full weld length (mm)")
        val layersLabel = tr(locale, "Jumlah layer", "Number of layers")
        val stubEndLabel = tr(locale, "Panjang stub end (mm)", "Stub end length (mm)")

        val initialLength = when (val r = InputValidator.parseFiniteDouble(initialElectrodeLengthRaw, initialLengthLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val timePerElectrode = when (val r = InputValidator.parseFiniteDouble(timeConsumedPerElectrodeRaw, timePerElectrodeLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val weldPathPerElectrode = when (val r = InputValidator.parseFiniteDouble(weldPathLengthPerElectrodeRaw, weldPathPerElectrodeLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val fullWeldLength = when (val r = InputValidator.parseFiniteDouble(fullWeldLengthRaw, fullWeldLengthLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        val layersTrimmed = numberOfLayersRaw.trim()
        if (layersTrimmed.isEmpty()) {
            return DomainResult.Error(
                tr(locale, "$layersLabel tidak boleh kosong.", "$layersLabel cannot be empty."),
                layersLabel
            )
        }
        val layers = layersTrimmed.toIntOrNull()
            ?: return DomainResult.Error(
                tr(locale, "$layersLabel harus berupa bilangan bulat valid.", "$layersLabel must be a valid whole integer."),
                layersLabel
            )

        val parsedStubEnd = when (val r = InputValidator.parseOptionalDouble(stubEndRaw, stubEndLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data ?: ElectrodeWeldingTimeOutput.DEFAULT_STUB_END_MM
        }

        if (parsedStubEnd < 0.0) {
            return DomainResult.Error(
                tr(locale, "$stubEndLabel tidak boleh bernilai negatif.", "$stubEndLabel cannot be negative."),
                stubEndLabel
            )
        }
        if (initialLength <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$initialLengthLabel harus lebih besar dari 0.", "$initialLengthLabel must be greater than 0."),
                initialLengthLabel
            )
        }
        if (initialLength <= parsedStubEnd) {
            return DomainResult.Error(
                tr(
                    locale,
                    "$initialLengthLabel harus lebih besar daripada $stubEndLabel.",
                    "$initialLengthLabel must be greater than $stubEndLabel."
                ),
                initialLengthLabel
            )
        }
        if (timePerElectrode <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$timePerElectrodeLabel harus lebih besar dari 0.", "$timePerElectrodeLabel must be greater than 0."),
                timePerElectrodeLabel
            )
        }
        if (weldPathPerElectrode <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$weldPathPerElectrodeLabel harus lebih besar dari 0.", "$weldPathPerElectrodeLabel must be greater than 0."),
                weldPathPerElectrodeLabel
            )
        }
        if (fullWeldLength <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$fullWeldLengthLabel harus lebih besar dari 0.", "$fullWeldLengthLabel must be greater than 0."),
                fullWeldLengthLabel
            )
        }
        if (layers < 1) {
            return DomainResult.Error(
                tr(locale, "$layersLabel minimal bernilai 1.", "$layersLabel must be at least 1."),
                layersLabel
            )
        }

        val usableElectrodeLength = initialLength - parsedStubEnd
        val totalWeldPathLength = fullWeldLength * layers.toDouble()
        val theoreticalElectrodeQuantity = totalWeldPathLength / weldPathPerElectrode
        val physicalElectrodeDouble = ceil(theoreticalElectrodeQuantity)

        if (!usableElectrodeLength.isFinite() ||
            !totalWeldPathLength.isFinite() ||
            !theoreticalElectrodeQuantity.isFinite() ||
            !physicalElectrodeDouble.isFinite() ||
            physicalElectrodeDouble > Long.MAX_VALUE.toDouble()
        ) {
            return DomainResult.Error(
                tr(locale, "Hasil perhitungan melebihi batas numerik.", "Calculated result exceeds finite range.")
            )
        }

        val physicalElectrodeQuantity = physicalElectrodeDouble.toLong()
        val leftoverProportion = (physicalElectrodeDouble - theoreticalElectrodeQuantity).coerceAtLeast(0.0)
        val estimatedLeftoverLength = leftoverProportion * usableElectrodeLength
        val estimatedActiveTimeSeconds = theoreticalElectrodeQuantity * timePerElectrode

        if (!estimatedLeftoverLength.isFinite() || !estimatedActiveTimeSeconds.isFinite()) {
            return DomainResult.Error(
                tr(locale, "Hasil perhitungan melebihi batas numerik.", "Calculated result exceeds finite range.")
            )
        }

        return DomainResult.Success(
            ElectrodeWeldingTimeOutput(
                usableElectrodeLengthMm = usableElectrodeLength,
                totalWeldPathLengthMm = totalWeldPathLength,
                theoreticalElectrodeQuantity = theoreticalElectrodeQuantity,
                physicalElectrodeQuantity = physicalElectrodeQuantity,
                estimatedLeftoverLengthMm = estimatedLeftoverLength,
                hasUsableLeftover = estimatedLeftoverLength > ElectrodeWeldingTimeOutput.LEFTOVER_THRESHOLD_MM,
                estimatedActiveTimeSeconds = estimatedActiveTimeSeconds
            )
        )
    }
}

// Calculator B: Welding Travel Speed Calculator
enum class TravelSpeedMode(val labelId: String, val labelEn: String) {
    MEASURE_SPEED("Mode A: Hitung Kecepatan", "Mode A: Travel Speed"),
    ESTIMATE_TIME("Mode B: Estimasi Waktu", "Mode B: Active Time");

    fun label(locale: AppLocale = AppLocale.ID): String = tr(locale, labelId, labelEn)
}

data class MeasuredTravelSpeedOutput(
    val travelSpeedMmPerSecond: Double,
    val travelSpeedMmPerMinute: Double
)

data class EstimatedWeldingTimeOutput(
    val estimatedActiveTimeSeconds: Double
)

object WeldingTravelSpeedCalculator {

    fun calculateMeasuredSpeed(
        measuredWeldPathLengthRaw: String,
        activeArcOnDurationRaw: String,
        locale: AppLocale = AppLocale.ID
    ): DomainResult<MeasuredTravelSpeedOutput> {
        val lengthLabel = tr(locale, "Panjang jalur las terukur (mm)", "Measured weld path length (mm)")
        val durationLabel = tr(locale, "Durasi arc-on aktif (s)", "Active arc-on duration (s)")

        val pathLength = when (val r = InputValidator.parseFiniteDouble(measuredWeldPathLengthRaw, lengthLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val durationSeconds = when (val r = InputValidator.parseFiniteDouble(activeArcOnDurationRaw, durationLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (pathLength <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$lengthLabel harus lebih besar dari 0.", "$lengthLabel must be greater than 0."),
                lengthLabel
            )
        }
        if (durationSeconds <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$durationLabel harus lebih besar dari 0.", "$durationLabel must be greater than 0."),
                durationLabel
            )
        }

        val speedMmPerSec = pathLength / durationSeconds
        val speedMmPerMin = speedMmPerSec * 60.0

        if (!speedMmPerSec.isFinite() || !speedMmPerMin.isFinite()) {
            return DomainResult.Error(
                tr(locale, "Hasil kecepatan melebihi batas numerik.", "Calculated speed exceeds finite range.")
            )
        }

        return DomainResult.Success(
            MeasuredTravelSpeedOutput(
                travelSpeedMmPerSecond = speedMmPerSec,
                travelSpeedMmPerMinute = speedMmPerMin
            )
        )
    }

    fun estimateActiveTime(
        totalWeldPathLengthRaw: String,
        travelSpeedMmPerMinuteRaw: String,
        locale: AppLocale = AppLocale.ID
    ): DomainResult<EstimatedWeldingTimeOutput> {
        val totalLengthLabel = tr(locale, "Panjang total jalur las (mm)", "Total weld path length (mm)")
        val speedLabel = tr(locale, "Kecepatan gerak (mm/min)", "Travel speed (mm/min)")

        val totalLength = when (val r = InputValidator.parseFiniteDouble(totalWeldPathLengthRaw, totalLengthLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val speedMmPerMin = when (val r = InputValidator.parseFiniteDouble(travelSpeedMmPerMinuteRaw, speedLabel, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        if (totalLength <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$totalLengthLabel harus lebih besar dari 0.", "$totalLengthLabel must be greater than 0."),
                totalLengthLabel
            )
        }
        if (speedMmPerMin <= 0.0) {
            return DomainResult.Error(
                tr(locale, "$speedLabel harus lebih besar dari 0.", "$speedLabel must be greater than 0."),
                speedLabel
            )
        }

        val activeTimeSeconds = (totalLength / speedMmPerMin) * 60.0
        if (!activeTimeSeconds.isFinite()) {
            return DomainResult.Error(
                tr(locale, "Estimasi waktu melebihi batas numerik.", "Estimated time exceeds finite range.")
            )
        }

        return DomainResult.Success(
            EstimatedWeldingTimeOutput(
                estimatedActiveTimeSeconds = activeTimeSeconds
            )
        )
    }
}
