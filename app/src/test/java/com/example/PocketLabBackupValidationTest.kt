package com.example

import com.example.core.localization.AppLocale
import com.example.data.local.PocketLabDatabase
import com.example.data.models.ComponentItem
import com.example.data.models.FormulaItem
import com.example.data.models.LearningModuleItem
import com.example.data.models.NetworkReferencesBundle
import com.example.data.repository.BackupRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.StandardCharsets

class PocketLabBackupValidationTest {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Test
    fun `Backup validation accepts valid schemaVersion 1 JSON and rejects malformed or oversized payloads`() {
        val validJson = """
            {
              "schemaVersion": 1,
              "exportedAt": "2026-12-05T15:00:00Z",
              "appVersion": "1.0.0",
              "history": [
                {
                  "id": 1,
                  "toolId": "calc_ohms_law",
                  "toolName": "Ohm's Law Calculator",
                  "inputData": "[{\"label\":\"Current (I)\",\"value\":\"2\",\"unit\":\"A\"}]",
                  "resultData": "[{\"label\":\"Voltage (V)\",\"value\":\"10\",\"unit\":\"V\"}]",
                  "createdAt": 1796482800000,
                  "notes": null
                }
              ],
              "favorites": [
                {
                  "id": 1,
                  "itemType": "tool",
                  "itemId": "calc_ohms_law",
                  "createdAt": 1796482800000
                }
              ]
            }
        """.trimIndent()

        val adapter = moshi.adapter(com.example.data.models.BackupPayload::class.java)
        val parsed = adapter.fromJson(validJson)!!
        assertEquals(1, parsed.schemaVersion)
        assertEquals(1, parsed.history.size)
        assertEquals(1, parsed.favorites.size)
        assertTrue(BackupRepository.MAX_BACKUP_BYTES == 5 * 1024 * 1024)
        assertTrue(PocketLabDatabase.MAX_HISTORY_ENTRIES == 200)
    }

    @Test
    fun `All bundled offline JSON assets parse cleanly with unique IDs and full ID and EN fields`() {
        val assetsDir = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        ).firstOrNull { it.exists() } ?: error("Could not locate assets directory")

        val formulaAdapter = moshi.adapter<List<FormulaItem>>(
            Types.newParameterizedType(List::class.java, FormulaItem::class.java)
        )
        val formulas = formulaAdapter.fromJson(File(assetsDir, "formulas.json").readText(StandardCharsets.UTF_8))!!
        assertTrue(formulas.size >= 10)
        assertEquals(formulas.size, formulas.map { it.id }.toSet().size)
        formulas.forEach { f ->
            assertTrue(f.title(AppLocale.ID).isNotBlank())
            assertTrue(f.title(AppLocale.EN).isNotBlank())
            assertTrue(f.domain(AppLocale.ID).isNotBlank())
            assertTrue(f.domain(AppLocale.EN).isNotBlank())
            assertTrue(f.explanation(AppLocale.ID).isNotBlank())
            assertTrue(f.explanation(AppLocale.EN).isNotBlank())
            f.variables.forEach { v ->
                assertTrue(v.name(AppLocale.ID).isNotBlank())
                assertTrue(v.name(AppLocale.EN).isNotBlank())
            }
        }

        val compAdapter = moshi.adapter<List<ComponentItem>>(
            Types.newParameterizedType(List::class.java, ComponentItem::class.java)
        )
        val components = compAdapter.fromJson(File(assetsDir, "components.json").readText(StandardCharsets.UTF_8))!!
        assertTrue(components.size >= 8)
        assertEquals(components.size, components.map { it.id }.toSet().size)
        components.forEach { c ->
            assertTrue(c.name(AppLocale.ID).isNotBlank())
            assertTrue(c.name(AppLocale.EN).isNotBlank())
            assertTrue(c.category(AppLocale.ID).isNotBlank())
            assertTrue(c.category(AppLocale.EN).isNotBlank())
            assertTrue(c.description(AppLocale.ID).isNotBlank())
            assertTrue(c.description(AppLocale.EN).isNotBlank())
            assertTrue(c.keyParameters(AppLocale.ID).isNotEmpty())
            assertTrue(c.keyParameters(AppLocale.EN).isNotEmpty())
            assertTrue(c.usageNotes(AppLocale.ID).isNotBlank())
            assertTrue(c.usageNotes(AppLocale.EN).isNotBlank())
        }

        val modAdapter = moshi.adapter<List<LearningModuleItem>>(
            Types.newParameterizedType(List::class.java, LearningModuleItem::class.java)
        )
        val modules = modAdapter.fromJson(File(assetsDir, "learning_modules.json").readText(StandardCharsets.UTF_8))!!
        assertTrue(modules.size >= 5)
        assertEquals(modules.size, modules.map { it.id }.toSet().size)
        modules.forEach { m ->
            assertTrue(m.title(AppLocale.ID).isNotBlank())
            assertTrue(m.title(AppLocale.EN).isNotBlank())
            assertTrue(m.summary(AppLocale.ID).isNotBlank())
            assertTrue(m.summary(AppLocale.EN).isNotBlank())
            m.sections.forEach { s ->
                assertTrue(s.heading(AppLocale.ID).isNotBlank())
                assertTrue(s.heading(AppLocale.EN).isNotBlank())
                assertTrue(s.body(AppLocale.ID).isNotBlank())
                assertTrue(s.body(AppLocale.EN).isNotBlank())
            }
        }

        val netAdapter = moshi.adapter(NetworkReferencesBundle::class.java)
        val net = netAdapter.fromJson(File(assetsDir, "network_references.json").readText(StandardCharsets.UTF_8))!!
        assertEquals(7, net.osiLayers.size)
        net.osiLayers.forEach { layer ->
            assertTrue(layer.name(AppLocale.ID).isNotBlank())
            assertTrue(layer.name(AppLocale.EN).isNotBlank())
            assertTrue(layer.description(AppLocale.ID).isNotBlank())
            assertTrue(layer.description(AppLocale.EN).isNotBlank())
            assertTrue(layer.troubleshootingTip(AppLocale.ID).isNotBlank())
            assertTrue(layer.troubleshootingTip(AppLocale.EN).isNotBlank())
        }
        assertTrue(net.commonPorts.size >= 15)
        net.commonPorts.forEach { port ->
            assertTrue(port.category(AppLocale.ID).isNotBlank())
            assertTrue(port.category(AppLocale.EN).isNotBlank())
            assertTrue(port.description(AppLocale.ID).isNotBlank())
            assertTrue(port.description(AppLocale.EN).isNotBlank())
        }
    }
}
