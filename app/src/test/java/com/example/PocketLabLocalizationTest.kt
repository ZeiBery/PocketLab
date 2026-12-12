package com.example

import com.example.core.localization.AppLanguage
import com.example.core.localization.AppLocale
import com.example.core.localization.LocaleResolver
import com.example.core.localization.formatLocalizedTimestamp
import com.example.core.units.CurrentUnit
import com.example.core.units.NumberFormatter
import com.example.core.units.ResistanceUnit
import com.example.core.units.UnitCategory
import com.example.core.units.VoltageUnit
import com.example.core.validation.DomainResult
import com.example.domain.calculator.ConductorMaterial
import com.example.domain.calculator.Ipv4SubnetCalculator
import com.example.domain.calculator.LedResistorCalculator
import com.example.domain.calculator.OhmsLawCalculator
import com.example.domain.calculator.ResistorColor
import com.example.domain.calculator.UnitConverterCalculator
import com.example.domain.model.ToolCatalog
import com.example.domain.model.ToolCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class PocketLabLocalizationTest {

    @Test
    fun `TC-I18N-001 and TC-I18N-005 LocaleResolver handles SYSTEM, manual overrides, and ID fallback`() {
        assertEquals(AppLocale.ID, LocaleResolver.resolve(AppLanguage.INDONESIAN, Locale.ENGLISH))
        assertEquals(AppLocale.EN, LocaleResolver.resolve(AppLanguage.ENGLISH, Locale.forLanguageTag("id-ID")))

        assertEquals(AppLocale.EN, LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.ENGLISH))
        assertEquals(AppLocale.EN, LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.US))
        assertEquals(AppLocale.ID, LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.forLanguageTag("id-ID")))
        assertEquals(AppLocale.ID, LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.Builder().setLanguage("in").setRegion("ID").build()))

        // Unsupported locales must fall back to Bahasa Indonesia (BR-GEN-007)
        assertEquals(AppLocale.ID, LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.FRENCH))
        assertEquals(AppLocale.ID, LocaleResolver.resolve(AppLanguage.SYSTEM, Locale.JAPANESE))
    }

    @Test
    fun `TC-I18N-006 locale-sensitive formatting while preserving technical invariants`() {
        assertEquals("3,1416", NumberFormatter.formatGeneral(3.14159, AppLocale.ID))
        assertEquals("3.1416", NumberFormatter.formatGeneral(3.14159, AppLocale.EN))

        assertEquals("25,50", NumberFormatter.formatTwoDecimals(25.5, locale = AppLocale.ID))
        assertEquals("25.50", NumberFormatter.formatTwoDecimals(25.5, locale = AppLocale.EN))

        assertEquals("1.024", NumberFormatter.formatInteger(1024L, AppLocale.ID))
        assertEquals("1,024", NumberFormatter.formatInteger(1024L, AppLocale.EN))

        val (resId, unitId) = NumberFormatter.formatResistance(4700.0, AppLocale.ID)
        val (resEn, unitEn) = NumberFormatter.formatResistance(4700.0, AppLocale.EN)
        assertEquals("4,7", resId)
        assertEquals("4.7", resEn)
        assertEquals("kΩ", unitId)
        assertEquals("kΩ", unitEn)

        // Technical networking formats stay invariant
        val subId = (Ipv4SubnetCalculator.calculate("192.168.1.10", "24", AppLocale.ID) as DomainResult.Success).data
        val subEn = (Ipv4SubnetCalculator.calculate("192.168.1.10", "24", AppLocale.EN) as DomainResult.Success).data
        assertEquals(subId.networkAddress, subEn.networkAddress)
        assertEquals(subId.subnetMask, subEn.subnetMask)

        val tsId = formatLocalizedTimestamp(1796482800000L, AppLocale.ID)
        val tsEn = formatLocalizedTimestamp(1796482800000L, AppLocale.EN)
        assertTrue(tsId.isNotBlank() && tsEn.isNotBlank())
    }

    @Test
    fun `TC-I18N-002 and TC-I18N-003 validation errors and domain labels switch cleanly between ID and EN`() {
        val errId = OhmsLawCalculator.calculate(
            voltageRaw = "12",
            voltageUnit = VoltageUnit.VOLT,
            currentRaw = "",
            currentUnit = CurrentUnit.AMP,
            resistanceRaw = "0",
            resistanceUnit = ResistanceUnit.OHM,
            locale = AppLocale.ID
        ) as DomainResult.Error

        val errEn = OhmsLawCalculator.calculate(
            voltageRaw = "12",
            voltageUnit = VoltageUnit.VOLT,
            currentRaw = "",
            currentUnit = CurrentUnit.AMP,
            resistanceRaw = "0",
            resistanceUnit = ResistanceUnit.OHM,
            locale = AppLocale.EN
        ) as DomainResult.Error

        assertTrue(errId.message.contains("Resistansi", ignoreCase = true))
        assertTrue(errEn.message.contains("Resistance", ignoreCase = true))
        assertNotEquals(errId.message, errEn.message)

        val ledId = (LedResistorCalculator.calculate("5", "2.0", "20", AppLocale.ID) as DomainResult.Success).data
        val ledEn = (LedResistorCalculator.calculate("5", "2.0", "20", AppLocale.EN) as DomainResult.Success).data
        assertEquals(ledId.exactOhms, ledEn.exactOhms, 1e-9)
        assertTrue(ledId.recommendedWattageRating.contains("lebih tinggi"))
        assertTrue(ledEn.recommendedWattageRating.contains("or higher"))

        assertEquals("Merah", ResistorColor.RED.label(AppLocale.ID))
        assertEquals("Red", ResistorColor.RED.label(AppLocale.EN))
        assertEquals("Tembaga (Cu)", ConductorMaterial.COPPER.label(AppLocale.ID))
        assertEquals("Copper (Cu)", ConductorMaterial.COPPER.label(AppLocale.EN))
    }

    @Test
    fun `All ToolCategories, ToolDescriptors, and UnitDefs expose complete ID and EN labels`() {
        ToolCategory.entries.forEach { cat ->
            assertTrue(cat.title(AppLocale.ID).isNotBlank())
            assertTrue(cat.title(AppLocale.EN).isNotBlank())
            assertTrue(cat.subtitle(AppLocale.ID).isNotBlank())
            assertTrue(cat.subtitle(AppLocale.EN).isNotBlank())
        }

        assertEquals(23, ToolCatalog.allTools.size)
        ToolCatalog.allTools.forEach { tool ->
            assertTrue(tool.title(AppLocale.ID).isNotBlank())
            assertTrue(tool.title(AppLocale.EN).isNotBlank())
            assertTrue(tool.shortDescription(AppLocale.ID).isNotBlank())
            assertTrue(tool.shortDescription(AppLocale.EN).isNotBlank())
        }

        UnitCategory.entries.forEach { cat ->
            assertTrue(cat.title(AppLocale.ID).isNotBlank())
            assertTrue(cat.title(AppLocale.EN).isNotBlank())
            val units = UnitConverterCalculator.unitsByCategory[cat].orEmpty()
            assertTrue(units.isNotEmpty())
            units.forEach { u ->
                assertTrue(u.name(AppLocale.ID).isNotBlank())
                assertTrue(u.name(AppLocale.EN).isNotBlank())
            }
        }
    }
}
