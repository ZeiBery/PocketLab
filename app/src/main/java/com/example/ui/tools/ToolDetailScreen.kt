package com.example.ui.tools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
import com.example.data.models.CalculationFieldItem
import com.example.data.repository.ReferenceContent
import com.example.domain.model.ToolCatalog
import com.example.ui.components.FavoriteToggleButton
import com.example.ui.components.PocketLabTopBar
import com.example.ui.tools.calculators.BaseConverterScreen
import com.example.ui.tools.calculators.BatteryRuntimeScreen
import com.example.ui.tools.calculators.BinaryNetworkingScreen
import com.example.ui.tools.calculators.CidrConverterScreen
import com.example.ui.tools.calculators.CommonPortsReferenceScreen
import com.example.ui.tools.calculators.ElectricalPowerScreen
import com.example.ui.tools.calculators.ElectricityCostScreen
import com.example.ui.tools.calculators.EnergyCalculatorScreen
import com.example.ui.tools.calculators.Ipv4SubnetScreen
import com.example.ui.tools.calculators.LedResistorScreen
import com.example.ui.tools.calculators.OhmsLawScreen
import com.example.ui.tools.calculators.OsiModelReferenceScreen
import com.example.ui.tools.calculators.PercentageCalculatorScreen
import com.example.ui.tools.calculators.ResistorColorCodeScreen
import com.example.ui.tools.calculators.ResistorNetworkScreen
import com.example.ui.tools.calculators.ScientificCalculatorScreen
import com.example.ui.tools.calculators.SiPrefixScreen
import com.example.ui.tools.calculators.SmdResistorScreen
import com.example.ui.tools.calculators.UnitConverterScreen
import com.example.ui.tools.calculators.VoltageDividerScreen
import com.example.ui.tools.calculators.VoltageDropScreen
import com.example.ui.tools.calculators.WeldingElectrodeTimeScreen
import com.example.ui.tools.calculators.WeldingTravelSpeedScreen

@Composable
fun ToolDetailScreen(
    toolId: String,
    isFavorite: Boolean,
    showFormulasExpanded: Boolean,
    referenceContent: ReferenceContent?,
    onToggleFavorite: () -> Unit,
    onSaveHistory: (String, String, List<CalculationFieldItem>, List<CalculationFieldItem>, String?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val locale = LocalAppLocale.current
    val descriptor = ToolCatalog.findById(toolId)

    Column(modifier = Modifier.fillMaxSize()) {
        PocketLabTopBar(
            title = descriptor?.title(locale) ?: tr(locale, "Alat", "Tool"),
            subtitle = descriptor?.category?.title(locale),
            onNavigateBack = onNavigateBack,
            actions = {
                FavoriteToggleButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite
                )
            }
        )

        val saveFn: (List<CalculationFieldItem>, List<CalculationFieldItem>, String?) -> Unit =
            { inputs, results, notes ->
                onSaveHistory(toolId, descriptor?.title(locale) ?: toolId, inputs, results, notes)
            }

        // Reference screens use LazyColumn internally, so don't wrap them in verticalScroll
        if (toolId == ToolCatalog.OSI_MODEL || toolId == ToolCatalog.COMMON_PORTS) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                ) {
                    when (toolId) {
                        ToolCatalog.OSI_MODEL -> OsiModelReferenceScreen(
                            layers = referenceContent?.osiLayers.orEmpty()
                        )
                        ToolCatalog.COMMON_PORTS -> CommonPortsReferenceScreen(
                            ports = referenceContent?.commonPorts.orEmpty()
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    when (toolId) {
                        ToolCatalog.OHMS_LAW -> OhmsLawScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.POWER -> ElectricalPowerScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.VOLTAGE_DIVIDER -> VoltageDividerScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.RESISTOR_NETWORK -> ResistorNetworkScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.LED_RESISTOR -> LedResistorScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.RESISTOR_COLOR -> ResistorColorCodeScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.SMD_RESISTOR -> SmdResistorScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.SI_PREFIX -> SiPrefixScreen(showFormulasExpanded, saveFn)

                        ToolCatalog.ENERGY -> EnergyCalculatorScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.ELECTRICITY_COST -> ElectricityCostScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.BATTERY_RUNTIME -> BatteryRuntimeScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.VOLTAGE_DROP -> VoltageDropScreen(showFormulasExpanded, saveFn)

                        ToolCatalog.SCIENTIFIC -> ScientificCalculatorScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.BASE_CONVERTER -> BaseConverterScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.PERCENTAGE -> PercentageCalculatorScreen(showFormulasExpanded, saveFn)

                        ToolCatalog.IPV4_SUBNET -> Ipv4SubnetScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.CIDR_CONVERTER -> CidrConverterScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.BINARY_NET -> BinaryNetworkingScreen(showFormulasExpanded, saveFn)

                        ToolCatalog.UNIT_CONVERTER -> UnitConverterScreen(showFormulasExpanded, saveFn)

                        ToolCatalog.WELDING_ELECTRODE_TIME -> WeldingElectrodeTimeScreen(showFormulasExpanded, saveFn)
                        ToolCatalog.WELDING_TRAVEL_SPEED -> WeldingTravelSpeedScreen(showFormulasExpanded, saveFn)

                        else -> Text(tr(locale, "ID alat tidak dikenal: $toolId", "Unknown tool ID: $toolId"))
                    }
                }
            }
        }
    }
}
