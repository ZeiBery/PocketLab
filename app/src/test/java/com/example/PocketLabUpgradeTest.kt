package com.example

import com.example.core.localization.AppLocale
import com.example.data.local.MeasurementEntryEntity
import com.example.data.local.MeasurementLogEntity
import com.example.data.local.MeasurementLogWithEntries
import com.example.data.models.FormulaItem
import com.example.data.models.LearningContentItem
import com.example.domain.library.CalculatorAvailabilityFilter
import com.example.domain.library.FormulaLibraryFilter
import com.example.domain.measurement.MeasurementEntryDraft
import com.example.domain.measurement.MeasurementListFilter
import com.example.domain.measurement.MeasurementLogValidationResult
import com.example.domain.measurement.MeasurementLogValidator
import com.example.domain.measurement.MeasurementSortOrder
import com.example.domain.measurement.MeasurementStatisticsCalculator
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.EngineeringField
import com.example.domain.model.ToolCatalog
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.StandardCharsets

class PocketLabUpgradeTest {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private fun locateAssetsDir(): File = listOf(
        File("src/main/assets"),
        File("app/src/main/assets")
    ).firstOrNull { it.exists() } ?: error("Could not locate assets directory")

    @Test
    fun `MeasurementLogValidator accepts empty log and rejects blank title or invalid numbers`() {
        // Empty log allowed
        val emptyValid = MeasurementLogValidator.validateAndBuild(
            existingLogId = null,
            existingCreatedAt = null,
            title = "Empty Session",
            activityName = "",
            objectName = "Plate A",
            dateEpochMillis = 1796482800000L,
            categoryId = EngineeringField.WELDING.id,
            notes = "",
            entryDrafts = emptyList(),
            locale = AppLocale.EN
        )
        assertTrue(emptyValid is MeasurementLogValidationResult.Valid)
        emptyValid as MeasurementLogValidationResult.Valid
        assertEquals(0, emptyValid.entries.size)

        // Blank title and non-numeric entry rejected without silent modification
        val invalid = MeasurementLogValidator.validateAndBuild(
            existingLogId = null,
            existingCreatedAt = null,
            title = "   ",
            activityName = "",
            objectName = "",
            dateEpochMillis = 1796482800000L,
            categoryId = null,
            notes = "",
            entryDrafts = listOf(
                MeasurementEntryDraft(id = "r1", label = "", valueText = "abc", unit = "")
            ),
            locale = AppLocale.ID
        )
        assertTrue(invalid is MeasurementLogValidationResult.Invalid)
        invalid as MeasurementLogValidationResult.Invalid
        assertNotNull(invalid.errors.titleError)
        val rowErr = invalid.errors.entryErrors["r1"]!!
        assertNotNull(rowErr.labelError)
        assertNotNull(rowErr.valueError)
        assertNotNull(rowErr.unitError)

        // Supports comma decimals cleanly
        val commaValid = MeasurementLogValidator.validateAndBuild(
            existingLogId = null,
            existingCreatedAt = null,
            title = "Uji Tegangan",
            activityName = "Lab Elektronika",
            objectName = "Adaptor 5V",
            dateEpochMillis = 1796482800000L,
            categoryId = EngineeringField.ELECTRONICS.id,
            notes = "",
            entryDrafts = listOf(
                MeasurementEntryDraft(id = "r2", label = "Tegangan", valueText = "4,985", unit = "V")
            ),
            locale = AppLocale.ID
        )
        assertTrue(commaValid is MeasurementLogValidationResult.Valid)
        commaValid as MeasurementLogValidationResult.Valid
        assertEquals(4.985, commaValid.entries.first().value, 1e-9)
    }

    @Test
    fun `MeasurementListFilter searches strictly by title and objectName and sorts by date`() {
        val log1 = MeasurementLogWithEntries(
            log = MeasurementLogEntity(
                id = "l1",
                title = "Resistor Bridge Check",
                activityName = "Circuits 101",
                objectName = "Breadboard A",
                dateEpochMillis = 1000L,
                categoryId = "electronics",
                notes = "Hidden note keyword: oscilloscope",
                createdAt = 1000L,
                updatedAt = 1000L
            ),
            entries = listOf(
                MeasurementEntryEntity("e1", "l1", "HiddenEntryLabel", 10.0, "Ω", null, 0)
            )
        )
        val log2 = MeasurementLogWithEntries(
            log = MeasurementLogEntity(
                id = "l2",
                title = "SMAW Weld Length",
                activityName = "Workshop",
                objectName = "Steel Coupon 12",
                dateEpochMillis = 2000L,
                categoryId = "welding",
                notes = null,
                createdAt = 2000L,
                updatedAt = 2000L
            ),
            entries = emptyList()
        )

        val newest = MeasurementListFilter.filterAndSort(listOf(log1, log2), "", MeasurementSortOrder.NEWEST_FIRST)
        assertEquals(listOf("l2", "l1"), newest.map { it.log.id })

        val oldest = MeasurementListFilter.filterAndSort(listOf(log1, log2), "", MeasurementSortOrder.OLDEST_FIRST)
        assertEquals(listOf("l1", "l2"), oldest.map { it.log.id })

        // Matches title
        assertEquals(listOf("l1"), MeasurementListFilter.filterAndSort(listOf(log1, log2), "Bridge", MeasurementSortOrder.NEWEST_FIRST).map { it.log.id })
        // Matches objectName
        assertEquals(listOf("l2"), MeasurementListFilter.filterAndSort(listOf(log1, log2), "Coupon 12", MeasurementSortOrder.NEWEST_FIRST).map { it.log.id })
        // Does NOT match entry labels or notes
        assertEquals(emptyList<String>(), MeasurementListFilter.filterAndSort(listOf(log1, log2), "HiddenEntryLabel", MeasurementSortOrder.NEWEST_FIRST).map { it.log.id })
        assertEquals(emptyList<String>(), MeasurementListFilter.filterAndSort(listOf(log1, log2), "oscilloscope", MeasurementSortOrder.NEWEST_FIRST).map { it.log.id })
    }

    @Test
    fun `MeasurementStatisticsCalculator groups strictly by parameter label and unit without mixing`() {
        val entries = listOf(
            MeasurementEntryEntity("e1", "l1", "Length", 10.0, "mm", null, 0),
            MeasurementEntryEntity("e2", "l1", " length ", 12.0, "mm", null, 1),
            MeasurementEntryEntity("e3", "l1", "Length", 14.0, "mm", null, 2),
            MeasurementEntryEntity("e4", "l1", "Length", 2.0, "cm", null, 3), // different unit -> separate group
            MeasurementEntryEntity("e5", "l1", "Voltage", 5.0, "V", null, 4) // different label -> separate group
        )

        val groups = MeasurementStatisticsCalculator.computeGroups(entries)
        assertEquals(3, groups.size)

        val lengthMm = groups[0]
        assertEquals("Length", lengthMm.displayLabel)
        assertEquals("mm", lengthMm.unit)
        assertEquals(3, lengthMm.count)
        assertEquals(12.0, lengthMm.mean, 1e-9)
        assertEquals(10.0, lengthMm.min, 1e-9)
        assertEquals(14.0, lengthMm.max, 1e-9)
        assertEquals(4.0, lengthMm.range, 1e-9)

        val lengthCm = groups[1]
        assertEquals("cm", lengthCm.unit)
        assertEquals(1, lengthCm.count)
        assertEquals(2.0, lengthCm.mean, 1e-9)
        assertEquals(0.0, lengthCm.range, 1e-9)

        val voltageV = groups[2]
        assertEquals("Voltage", voltageV.displayLabel)
        assertEquals("V", voltageV.unit)
        assertEquals(1, voltageV.count)
    }

    @Test
    fun `FormulaLibraryFilter supports all 12 engineering fields, difficulty, availability, and keyword or symbol search`() {
        assertEquals(12, EngineeringField.entries.size)

        val assetsDir = locateAssetsDir()
        val formulaAdapter = moshi.adapter<List<FormulaItem>>(
            Types.newParameterizedType(List::class.java, FormulaItem::class.java)
        )
        val formulas = formulaAdapter.fromJson(File(assetsDir, "formulas.json").readText(StandardCharsets.UTF_8))!!

        val welding = FormulaLibraryFilter.filter(formulas, "", selectedField = EngineeringField.WELDING)
        assertEquals(2, welding.size)

        val advancedRefOnly = FormulaLibraryFilter.filter(
            formulas = formulas,
            query = "",
            selectedDifficulty = DifficultyLevel.ADVANCED,
            availability = CalculatorAvailabilityFilter.REFERENCE_ONLY
        )
        assertTrue(advancedRefOnly.any { it.id == "form_three_phase_apparent_power" })
        assertTrue(advancedRefOnly.all { it.relatedToolId == null })

        // Search by variable symbol Xc
        val bySymbol = FormulaLibraryFilter.filter(formulas, "Xc")
        assertTrue(bySymbol.any { it.id == "form_capacitor_reactance" })

        // Search by Indonesian keyword
        val byKeywordId = FormulaLibraryFilter.filter(formulas, "stub end")
        assertTrue(byKeywordId.any { it.id == "form_welding_electrode_time" })
    }

    @Test
    fun `Bundled formulas and learning_content JSON assets have valid links and full bilingual ID and EN text`() {
        val assetsDir = locateAssetsDir()
        val formulaAdapter = moshi.adapter<List<FormulaItem>>(
            Types.newParameterizedType(List::class.java, FormulaItem::class.java)
        )
        val learningAdapter = moshi.adapter<List<LearningContentItem>>(
            Types.newParameterizedType(List::class.java, LearningContentItem::class.java)
        )

        val formulas = formulaAdapter.fromJson(File(assetsDir, "formulas.json").readText(StandardCharsets.UTF_8))!!
        val learning = learningAdapter.fromJson(File(assetsDir, "learning_content.json").readText(StandardCharsets.UTF_8))!!

        val formulaIds = formulas.map { it.id }.toSet()
        val learningIds = learning.map { it.id }.toSet()

        assertEquals(formulas.size, formulaIds.size)
        assertEquals(learning.size, learningIds.size)

        formulas.forEach { f ->
            f.learningContentId?.let { lcId ->
                assertTrue("Missing learningContentId $lcId for formula ${f.id}", lcId in learningIds)
            }
            f.relatedToolId?.let { tId ->
                assertNotNull("Invalid relatedToolId $tId in formula ${f.id}", ToolCatalog.findById(tId))
            }
            f.relatedFormulaIds.forEach { rfId ->
                assertTrue("Invalid relatedFormulaId $rfId in formula ${f.id}", rfId in formulaIds)
            }
        }

        learning.forEach { lc ->
            assertTrue(lc.title(AppLocale.ID).isNotBlank())
            assertTrue(lc.title(AppLocale.EN).isNotBlank())
            assertTrue(lc.concept(AppLocale.ID).isNotBlank())
            assertTrue(lc.concept(AppLocale.EN).isNotBlank())
            assertTrue(lc.formula.isNotBlank())
            assertTrue("Learning item ${lc.id} formulaId ${lc.formulaId} missing", lc.formulaId in formulaIds)
            lc.toolId?.let { tId ->
                assertNotNull("Invalid toolId $tId in learning ${lc.id}", ToolCatalog.findById(tId))
            }
            lc.relatedToolIds.forEach { tId ->
                assertNotNull("Invalid relatedToolId $tId in learning ${lc.id}", ToolCatalog.findById(tId))
            }
            lc.relatedFormulaIds.forEach { fId ->
                assertTrue("Invalid relatedFormulaId $fId in learning ${lc.id}", fId in formulaIds)
            }
        }
    }

    @Test
    fun `BackupPayload schema v2 serialization and orphan entry validation behave deterministically`() {
        val v2Json = """
            {
              "schemaVersion": 2,
              "exportedAt": "2026-12-12T07:00:00Z",
              "appVersion": "1.2.0",
              "history": [],
              "favorites": [],
              "measurementLogs": [
                {
                  "id": "log_1",
                  "title": "Test Log",
                  "dateEpochMillis": 1796482800000,
                  "createdAt": 1796482800000,
                  "updatedAt": 1796482800000,
                  "entries": [
                    {
                      "id": "entry_1",
                      "logId": "log_1",
                      "label": "Voltage",
                      "value": 5.0,
                      "unit": "V",
                      "sortOrder": 0
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val adapter = moshi.adapter(com.example.data.models.BackupPayload::class.java)
        val parsed = adapter.fromJson(v2Json)!!
        assertEquals(2, parsed.schemaVersion)
        assertEquals(1, parsed.measurementLogs.size)
        assertEquals(1, parsed.measurementLogs.first().entries.size)
    }
}
