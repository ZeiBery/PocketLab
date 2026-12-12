package com.example

import com.example.core.localization.AppLocale
import com.example.core.units.NumberFormatter
import com.example.core.validation.DomainResult
import com.example.domain.calculator.ElectrodeWeldingTimeCalculator
import com.example.domain.calculator.WeldingTimeFormatter
import com.example.domain.calculator.WeldingTravelSpeedCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PocketLabWeldingTest {

    @Test
    fun `electrode estimator exact specification example computes expected values`() {
        val res = ElectrodeWeldingTimeCalculator.calculate(
            initialElectrodeLengthRaw = "350",
            timeConsumedPerElectrodeRaw = "60",
            weldPathLengthPerElectrodeRaw = "120",
            fullWeldLengthRaw = "1000",
            numberOfLayersRaw = "3",
            stubEndRaw = "50",
            locale = AppLocale.EN
        ) as DomainResult.Success

        val out = res.data
        assertEquals(300.0, out.usableElectrodeLengthMm, 1e-9)
        assertEquals(3000.0, out.totalWeldPathLengthMm, 1e-9)
        assertEquals(25.0, out.theoreticalElectrodeQuantity, 1e-9)
        assertEquals(25L, out.physicalElectrodeQuantity)
        assertEquals(0.0, out.estimatedLeftoverLengthMm, 1e-9)
        assertFalse(out.hasUsableLeftover)
        assertEquals(1500.0, out.estimatedActiveTimeSeconds, 1e-9)
        assertEquals("25 min 0 s", WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, AppLocale.EN))
        assertEquals("25 menit 0 detik", WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, AppLocale.ID))
    }

    @Test
    fun `electrode estimator keeps full double precision before rounding display and uses ceiling`() {
        // 1000 / 120 = 8.333333... -> ceil = 9 -> (9 - 8.333333...) * 300 = 200.0 mm (NOT 201.0 mm)
        val res = ElectrodeWeldingTimeCalculator.calculate(
            initialElectrodeLengthRaw = "350",
            timeConsumedPerElectrodeRaw = "60",
            weldPathLengthPerElectrodeRaw = "120",
            fullWeldLengthRaw = "1000",
            numberOfLayersRaw = "1",
            stubEndRaw = "50",
            locale = AppLocale.ID
        ) as DomainResult.Success

        val out = res.data
        assertEquals(1000.0, out.totalWeldPathLengthMm, 1e-9)
        assertEquals(8.333333333333334, out.theoreticalElectrodeQuantity, 1e-12)
        assertEquals(9L, out.physicalElectrodeQuantity)
        assertEquals(200.0, out.estimatedLeftoverLengthMm, 1e-9)
        assertTrue(out.hasUsableLeftover)
        assertEquals("8,33", NumberFormatter.formatTwoDecimals(out.theoreticalElectrodeQuantity, locale = AppLocale.ID))
        assertEquals("200,00", NumberFormatter.formatTwoDecimals(out.estimatedLeftoverLengthMm, locale = AppLocale.ID))
        assertEquals(500.0, out.estimatedActiveTimeSeconds, 1e-9)
        assertEquals("8 menit 20 detik", WeldingTimeFormatter.formatMinutesAndSeconds(out.estimatedActiveTimeSeconds, AppLocale.ID))
    }

    @Test
    fun `electrode estimator stub end optional defaults to 50 and allows zero`() {
        val blankStub = ElectrodeWeldingTimeCalculator.calculate(
            initialElectrodeLengthRaw = "350",
            timeConsumedPerElectrodeRaw = "60",
            weldPathLengthPerElectrodeRaw = "150",
            fullWeldLengthRaw = "150",
            numberOfLayersRaw = "1",
            stubEndRaw = "",
            locale = AppLocale.EN
        ) as DomainResult.Success
        assertEquals(300.0, blankStub.data.usableElectrodeLengthMm, 1e-9)

        val zeroStub = ElectrodeWeldingTimeCalculator.calculate(
            initialElectrodeLengthRaw = "350",
            timeConsumedPerElectrodeRaw = "60",
            weldPathLengthPerElectrodeRaw = "200",
            fullWeldLengthRaw = "100",
            numberOfLayersRaw = "1",
            stubEndRaw = "0",
            locale = AppLocale.EN
        ) as DomainResult.Success
        assertEquals(350.0, zeroStub.data.usableElectrodeLengthMm, 1e-9)
        assertEquals(175.0, zeroStub.data.estimatedLeftoverLengthMm, 1e-9)
    }

    @Test
    fun `electrode estimator enforces 0_1 mm leftover threshold`() {
        // usable = 100.0 mm; total/perElec = 0.9995 -> ceil=1 -> leftover = 0.0005 * 100 = 0.05 mm <= 0.1
        val tinyLeftover = ElectrodeWeldingTimeCalculator.calculate(
            initialElectrodeLengthRaw = "150",
            timeConsumedPerElectrodeRaw = "60",
            weldPathLengthPerElectrodeRaw = "1000",
            fullWeldLengthRaw = "999.5",
            numberOfLayersRaw = "1",
            stubEndRaw = "50",
            locale = AppLocale.EN
        ) as DomainResult.Success
        assertEquals(0.05, tinyLeftover.data.estimatedLeftoverLengthMm, 1e-9)
        assertFalse(tinyLeftover.data.hasUsableLeftover)

        // usable = 100.0 mm; total/perElec = 0.998 -> ceil=1 -> leftover = 0.002 * 100 = 0.20 mm > 0.1
        val aboveThreshold = ElectrodeWeldingTimeCalculator.calculate(
            initialElectrodeLengthRaw = "150",
            timeConsumedPerElectrodeRaw = "60",
            weldPathLengthPerElectrodeRaw = "1000",
            fullWeldLengthRaw = "998",
            numberOfLayersRaw = "1",
            stubEndRaw = "50",
            locale = AppLocale.EN
        ) as DomainResult.Success
        assertEquals(0.20, aboveThreshold.data.estimatedLeftoverLengthMm, 1e-9)
        assertTrue(aboveThreshold.data.hasUsableLeftover)
    }

    @Test
    fun `electrode estimator rejects invalid boundaries, non-integers, NaN, and Infinity`() {
        // initial <= stubEnd
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("50", "60", "120", "1000", "1", "50", AppLocale.ID) is DomainResult.Error
        )
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("40", "60", "120", "1000", "1", "50", AppLocale.ID) is DomainResult.Error
        )
        // negative stub end
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "60", "120", "1000", "1", "-5", AppLocale.EN) is DomainResult.Error
        )
        // zero / negative required values
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "0", "120", "1000", "1", "50", AppLocale.EN) is DomainResult.Error
        )
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "60", "0", "1000", "1", "50", AppLocale.EN) is DomainResult.Error
        )
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "60", "120", "-10", "1", "50", AppLocale.EN) is DomainResult.Error
        )
        // invalid layers (0, decimal, non-numeric)
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "60", "120", "1000", "0", "50", AppLocale.EN) is DomainResult.Error
        )
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "60", "120", "1000", "2.5", "50", AppLocale.EN) is DomainResult.Error
        )
        // NaN / Infinity
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("NaN", "60", "120", "1000", "1", "50", AppLocale.EN) is DomainResult.Error
        )
        assertTrue(
            ElectrodeWeldingTimeCalculator.calculate("350", "Infinity", "120", "1000", "1", "50", AppLocale.EN) is DomainResult.Error
        )
    }

    @Test
    fun `travel speed calculator computes Mode A and Mode B accurately and handles comma decimals`() {
        val modeA = WeldingTravelSpeedCalculator.calculateMeasuredSpeed(
            measuredWeldPathLengthRaw = "150,5",
            activeArcOnDurationRaw = "50",
            locale = AppLocale.ID
        ) as DomainResult.Success
        assertEquals(3.01, modeA.data.travelSpeedMmPerSecond, 1e-9)
        assertEquals(180.6, modeA.data.travelSpeedMmPerMinute, 1e-9)
        assertEquals("3,01", NumberFormatter.formatTwoDecimals(modeA.data.travelSpeedMmPerSecond, locale = AppLocale.ID))
        assertEquals("180.60", NumberFormatter.formatTwoDecimals(modeA.data.travelSpeedMmPerMinute, locale = AppLocale.EN))

        val modeB = WeldingTravelSpeedCalculator.estimateActiveTime(
            totalWeldPathLengthRaw = "3000",
            travelSpeedMmPerMinuteRaw = "180",
            locale = AppLocale.EN
        ) as DomainResult.Success
        assertEquals(1000.0, modeB.data.estimatedActiveTimeSeconds, 1e-9)
        assertEquals("16 min 40 s", WeldingTimeFormatter.formatMinutesAndSeconds(modeB.data.estimatedActiveTimeSeconds, AppLocale.EN))
        assertEquals("16 menit 40 detik", WeldingTimeFormatter.formatMinutesAndSeconds(modeB.data.estimatedActiveTimeSeconds, AppLocale.ID))
    }

    @Test
    fun `travel speed calculator rejects non-positive, empty, NaN, Infinity and localizes error messages`() {
        val errId = WeldingTravelSpeedCalculator.calculateMeasuredSpeed("0", "50", AppLocale.ID) as DomainResult.Error
        val errEn = WeldingTravelSpeedCalculator.calculateMeasuredSpeed("0", "50", AppLocale.EN) as DomainResult.Error
        assertNotEquals(errId.message, errEn.message)
        assertTrue(errId.message.contains("harus lebih besar dari 0"))
        assertTrue(errEn.message.contains("must be greater than 0"))

        assertTrue(WeldingTravelSpeedCalculator.calculateMeasuredSpeed("150", "-5", AppLocale.EN) is DomainResult.Error)
        assertTrue(WeldingTravelSpeedCalculator.calculateMeasuredSpeed("", "50", AppLocale.EN) is DomainResult.Error)
        assertTrue(WeldingTravelSpeedCalculator.calculateMeasuredSpeed("NaN", "50", AppLocale.EN) is DomainResult.Error)

        assertTrue(WeldingTravelSpeedCalculator.estimateActiveTime("0", "180", AppLocale.ID) is DomainResult.Error)
        assertTrue(WeldingTravelSpeedCalculator.estimateActiveTime("1000", "0", AppLocale.ID) is DomainResult.Error)
        assertTrue(WeldingTravelSpeedCalculator.estimateActiveTime("1000", "Infinity", AppLocale.ID) is DomainResult.Error)
    }
}
