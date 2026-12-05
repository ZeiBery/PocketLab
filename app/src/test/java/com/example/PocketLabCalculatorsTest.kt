package com.example

import com.example.core.units.CurrentUnit
import com.example.core.units.NumberFormatter
import com.example.core.units.ResistanceUnit
import com.example.core.units.SiPrefix
import com.example.core.units.UnitCategory
import com.example.core.units.VoltageUnit
import com.example.core.validation.DomainResult
import com.example.domain.calculator.AngleUnit
import com.example.domain.calculator.BaseConverter
import com.example.domain.calculator.BatteryCapacityUnit
import com.example.domain.calculator.BatteryRuntimeCalculator
import com.example.domain.calculator.CidrConverter
import com.example.domain.calculator.ConductorMaterial
import com.example.domain.calculator.DurationUnit
import com.example.domain.calculator.ElectricalPowerCalculator
import com.example.domain.calculator.ElectricityCostCalculator
import com.example.domain.calculator.EnergyCalculator
import com.example.domain.calculator.Ipv4SubnetCalculator
import com.example.domain.calculator.LedResistorCalculator
import com.example.domain.calculator.LoadCurrentUnit
import com.example.domain.calculator.NumberBase
import com.example.domain.calculator.OhmsLawCalculator
import com.example.domain.calculator.PercentageCalculator
import com.example.domain.calculator.PercentageMode
import com.example.domain.calculator.ResistorColor
import com.example.domain.calculator.ResistorColorCodeCalculator
import com.example.domain.calculator.ResistorNetworkCalculator
import com.example.domain.calculator.ResistorNetworkMode
import com.example.domain.calculator.ScientificCalculator
import com.example.domain.calculator.SiPrefixCalculator
import com.example.domain.calculator.SmdResistorDecoder
import com.example.domain.calculator.UnitConverterCalculator
import com.example.domain.calculator.VoltageDividerCalculator
import com.example.domain.calculator.VoltageDropCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PocketLabCalculatorsTest {

    @Test
    fun `TC-ELC-001 Ohms law I=2A R=5ohm returns V=10V`() {
        val result = OhmsLawCalculator.calculate(
            voltageRaw = "",
            voltageUnit = VoltageUnit.VOLT,
            currentRaw = "2",
            currentUnit = CurrentUnit.AMP,
            resistanceRaw = "5",
            resistanceUnit = ResistanceUnit.OHM
        )
        assertTrue(result is DomainResult.Success)
        val data = (result as DomainResult.Success).data
        assertEquals(10.0, data.voltageVolts, 1e-9)
        assertEquals(20.0, data.powerWatts, 1e-9)
    }

    @Test
    fun `TC-ELC-002 incomplete Ohms law input returns validation error`() {
        val result = OhmsLawCalculator.calculate(
            voltageRaw = "12",
            voltageUnit = VoltageUnit.VOLT,
            currentRaw = "",
            currentUnit = CurrentUnit.AMP,
            resistanceRaw = "",
            resistanceUnit = ResistanceUnit.OHM
        )
        assertTrue(result is DomainResult.Error)
    }

    @Test
    fun `TC-ELC-003 division by zero in Ohms law is safely rejected`() {
        val result = OhmsLawCalculator.calculate(
            voltageRaw = "12",
            voltageUnit = VoltageUnit.VOLT,
            currentRaw = "",
            currentUnit = CurrentUnit.AMP,
            resistanceRaw = "0",
            resistanceUnit = ResistanceUnit.OHM
        )
        assertTrue(result is DomainResult.Error)
    }

    @Test
    fun `LED resistor and E24 nearest match`() {
        val res = LedResistorCalculator.calculate("5", "2.0", "20")
        assertTrue(res is DomainResult.Success)
        val data = (res as DomainResult.Success).data
        assertEquals(150.0, data.exactOhms, 1e-6)
        assertEquals(150.0, data.nearestE24Ohms, 1e-6)
    }

    @Test
    fun `Resistor color code 4-band and 5-band`() {
        val four = ResistorColorCodeCalculator.calculate4Band(
            ResistorColor.RED, ResistorColor.VIOLET, ResistorColor.ORANGE, ResistorColor.GOLD
        ) as DomainResult.Success
        assertEquals(27_000.0, four.data.resistanceOhms, 1e-6)
        assertEquals(5.0, four.data.tolerancePercent, 1e-6)

        val five = ResistorColorCodeCalculator.calculate5Band(
            ResistorColor.BROWN, ResistorColor.BLACK, ResistorColor.BLACK, ResistorColor.RED, ResistorColor.BROWN
        ) as DomainResult.Success
        assertEquals(10_000.0, five.data.resistanceOhms, 1e-6)
        assertEquals(1.0, five.data.tolerancePercent, 1e-6)
    }

    @Test
    fun `SMD resistor decoder 3-digit, 4-digit, and R-notation`() {
        val three = SmdResistorDecoder.decode("472") as DomainResult.Success
        assertEquals(4700.0, three.data.resistanceOhms, 1e-6)

        val four = SmdResistorDecoder.decode("1002") as DomainResult.Success
        assertEquals(10_000.0, four.data.resistanceOhms, 1e-6)

        val rNote = SmdResistorDecoder.decode("4R7") as DomainResult.Success
        assertEquals(4.7, rNote.data.resistanceOhms, 1e-6)

        val rLead = SmdResistorDecoder.decode("R22") as DomainResult.Success
        assertEquals(0.22, rLead.data.resistanceOhms, 1e-6)
    }

    @Test
    fun `Voltage divider and parallel resistors`() {
        val vd = VoltageDividerCalculator.calculate("10", "10", ResistanceUnit.KILOOHM, "10", ResistanceUnit.KILOOHM) as DomainResult.Success
        assertEquals(5.0, vd.data.vOutVolts, 1e-9)

        val parallel = ResistorNetworkCalculator.calculate(
            ResistorNetworkMode.PARALLEL,
            listOf("100" to ResistanceUnit.OHM, "100" to ResistanceUnit.OHM)
        ) as DomainResult.Success
        assertEquals(50.0, parallel.data.totalOhms, 1e-9)
    }

    @Test
    fun `Electrical power, SI prefix, energy, cost, battery, and voltage drop`() {
        val pwr = ElectricalPowerCalculator.calculate("", "12", "2", "") as DomainResult.Success
        assertEquals(24.0, pwr.data.powerWatts, 1e-9)

        val si = SiPrefixCalculator.convert("4.7", SiPrefix.KILO, SiPrefix.BASE) as DomainResult.Success
        assertEquals(4700.0, si.data.convertedValue, 1e-9)

        val energy = EnergyCalculator.calculate("100", com.example.core.units.PowerUnit.WATT, "10", DurationUnit.HOURS) as DomainResult.Success
        assertEquals(1.0, energy.data.kilowattHours, 1e-9)

        val cost = ElectricityCostCalculator.calculate("1000", "2", "30", "1.50", "USD") as DomainResult.Success
        assertEquals(60.0, cost.data.totalKwh, 1e-9)
        assertEquals(90.0, cost.data.estimatedCost, 1e-9)

        val bat = BatteryRuntimeCalculator.calculate("2000", BatteryCapacityUnit.MAH, "200", LoadCurrentUnit.MA, "85") as DomainResult.Success
        assertEquals(8.5, bat.data.estimatedHours, 1e-6)

        val drop = VoltageDropCalculator.calculate("12", "10", "10", "2.5", ConductorMaterial.COPPER) as DomainResult.Success
        assertTrue(drop.data.voltageDropVolts > 1.0)
    }

    @Test
    fun `TC-UNIT-001 length and offset temperature conversions`() {
        val km = UnitConverterCalculator.unitsByCategory[UnitCategory.LENGTH]!!.first { it.id == "len_km" }
        val m = UnitConverterCalculator.unitsByCategory[UnitCategory.LENGTH]!!.first { it.id == "len_m" }
        val lenRes = UnitConverterCalculator.convert("1", km, m) as DomainResult.Success
        assertEquals(1000.0, lenRes.data.outputValue, 1e-9)

        val c = UnitConverterCalculator.unitsByCategory[UnitCategory.TEMPERATURE]!!.first { it.id == "temp_c" }
        val f = UnitConverterCalculator.unitsByCategory[UnitCategory.TEMPERATURE]!!.first { it.id == "temp_f" }
        val tempRes = UnitConverterCalculator.convert("100", c, f) as DomainResult.Success
        assertEquals(212.0, tempRes.data.outputValue, 1e-9)

        val belowZero = UnitConverterCalculator.convert("-300", c, f)
        assertTrue(belowZero is DomainResult.Error)
    }

    @Test
    fun `TC-NET-001 and TC-NET-002 IPv4 and CIDR validation plus 31 and 32 edge cases`() {
        val badIp = Ipv4SubnetCalculator.calculate("192.168.300.1", "24")
        assertTrue(badIp is DomainResult.Error)

        val badCidr = Ipv4SubnetCalculator.calculate("192.168.1.1", "33")
        assertTrue(badCidr is DomainResult.Error)

        val slash24 = Ipv4SubnetCalculator.calculate("192.168.1.10", "24") as DomainResult.Success
        assertEquals("192.168.1.0", slash24.data.networkAddress)
        assertEquals("192.168.1.255", slash24.data.broadcastAddress)
        assertEquals(254L, slash24.data.usableHosts)

        val slash31 = Ipv4SubnetCalculator.calculate("10.0.0.0", "31") as DomainResult.Success
        assertEquals(2L, slash31.data.usableHosts)
        assertTrue(slash31.data.specialCidrNote != null)

        val slash32 = Ipv4SubnetCalculator.calculate("10.0.0.5", "32") as DomainResult.Success
        assertEquals(1L, slash32.data.usableHosts)
        assertTrue(slash32.data.specialCidrNote != null)

        val maskToCidr = CidrConverter.fromSubnetMask("255.255.255.0") as DomainResult.Success
        assertEquals(24, maskToCidr.data.cidr)
    }

    @Test
    fun `Scientific calculator, base converter, percentage, and number formatting`() {
        val sci = ScientificCalculator.evaluate("2 * sin(30) + sqrt(16)", AngleUnit.DEG) as DomainResult.Success
        assertEquals(5.0, sci.data.result, 1e-9)

        val divZero = ScientificCalculator.evaluate("10 / (5 - 5)", AngleUnit.DEG)
        assertTrue(divZero is DomainResult.Error)

        val base = BaseConverter.convert("FF", NumberBase.HEX) as DomainResult.Success
        assertEquals("255", base.data.decimal)
        assertEquals("1111 1111", base.data.binary)

        val pct = PercentageCalculator.calculate(PercentageMode.PERCENT_CHANGE, "100", "125") as DomainResult.Success
        assertEquals(25.0, pct.data.resultValue, 1e-9)

        assertEquals("10", NumberFormatter.formatGeneral(10.0000))
        assertEquals("3.1416", NumberFormatter.formatGeneral(3.14159))
        assertEquals("25.50", NumberFormatter.formatTwoDecimals(25.5))
    }
}
