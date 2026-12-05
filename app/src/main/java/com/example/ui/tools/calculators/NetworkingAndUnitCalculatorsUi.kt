package com.example.ui.tools.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.units.NumberFormatter
import com.example.core.units.UnitCategory
import com.example.core.validation.DomainResult
import com.example.data.models.CalculationFieldItem
import com.example.data.models.NetworkPortItem
import com.example.data.models.OsiLayerItem
import com.example.domain.calculator.BinaryNetworkingHelper
import com.example.domain.calculator.BinaryNetworkingOutput
import com.example.domain.calculator.CidrConversionOutput
import com.example.domain.calculator.CidrConverter
import com.example.domain.calculator.Ipv4SubnetCalculator
import com.example.domain.calculator.Ipv4SubnetOutput
import com.example.domain.calculator.UnitConversionOutput
import com.example.domain.calculator.UnitConverterCalculator
import com.example.ui.components.BannerTone
import com.example.ui.components.CalculatorActionBar
import com.example.ui.components.LabeledNumberField
import com.example.ui.components.ResultCard
import com.example.ui.components.ResultMetricRow
import com.example.ui.components.StatusBanner
import com.example.ui.components.UnitDropdownChip
import com.example.ui.theme.MonoFormulaStyle

@Composable
fun Ipv4SubnetScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var ipAddress by remember { mutableStateOf("192.168.1.10") }
    var cidr by remember { mutableStateOf("24") }
    var resultState by remember { mutableStateOf<DomainResult<Ipv4SubnetOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Enter an IPv4 address (4 octets 0–255) and CIDR prefix (0–32).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField(
                label = "IPv4 Address",
                value = ipAddress,
                onValueChange = { ipAddress = it },
                placeholder = "192.168.1.10",
                keyboardType = KeyboardType.Uri,
                testTag = "subnet_ip_input",
                modifier = Modifier.weight(1f)
            )
            LabeledNumberField(
                label = "CIDR",
                value = cidr,
                onValueChange = { cidr = it },
                placeholder = "24",
                unitLabel = "/",
                keyboardType = KeyboardType.Number,
                testTag = "subnet_cidr_input",
                modifier = Modifier.weight(0.42f)
            )
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = Ipv4SubnetCalculator.calculate(ipAddress, cidr) },
            onReset = { ipAddress = ""; cidr = "24"; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("IPv4 / CIDR", "${out.ipAddress}/${out.cidr}", "")),
                        listOf(
                            CalculationFieldItem("Network", out.networkAddress, ""),
                            CalculationFieldItem("Broadcast", out.broadcastAddress, ""),
                            CalculationFieldItem("Subnet Mask", out.subnetMask, ""),
                            CalculationFieldItem("Usable Hosts", out.usableHosts.toString(), "hosts")
                        ),
                        out.specialCidrNote
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid IPv4 / CIDR", state.message)
            is DomainResult.Success -> {
                val out = state.data
                if (out.specialCidrNote != null) {
                    StatusBanner(BannerTone.INFO, "Special Prefix /${out.cidr}", out.specialCidrNote)
                }
                ResultCard(
                    title = "Subnet Breakdown (/${out.cidr})",
                    formulaText = "Hosts = 2^(32 − ${out.cidr}) − 2 (for /0–/30)",
                    assumptionText = "IP Scope: ${out.ipScopeNote}",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("Network Address", out.networkAddress, "/${out.cidr}", highlight = true)
                    ResultMetricRow("Broadcast Address", out.broadcastAddress, "")
                    ResultMetricRow("Subnet Mask", out.subnetMask, "")
                    ResultMetricRow("Wildcard Mask", out.wildcardMask, "")
                    ResultMetricRow("Host Range", "${out.firstHost} – ${out.lastHost}", "")
                    ResultMetricRow("Usable Hosts", out.usableHosts.toString(), "of ${out.totalAddresses}")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun CidrConverterScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var fromCidrMode by remember { mutableStateOf(true) }
    var cidrInput by remember { mutableStateOf("24") }
    var maskInput by remember { mutableStateOf("255.255.255.0") }
    var resultState by remember { mutableStateOf<DomainResult<CidrConversionOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(true to "CIDR → Mask", false to "Mask → CIDR").forEachIndexed { idx, (isCidr, label) ->
                SegmentedButton(
                    selected = fromCidrMode == isCidr,
                    onClick = { fromCidrMode = isCidr; resultState = null },
                    shape = SegmentedButtonDefaults.itemShape(idx, 2)
                ) {
                    Text(label)
                }
            }
        }

        if (fromCidrMode) {
            LabeledNumberField(
                label = "CIDR Prefix (0–32)",
                value = cidrInput,
                onValueChange = { cidrInput = it },
                placeholder = "e.g. 24",
                unitLabel = "/",
                keyboardType = KeyboardType.Number,
                testTag = "cidr_prefix_input"
            )
        } else {
            LabeledNumberField(
                label = "Dotted Subnet Mask",
                value = maskInput,
                onValueChange = { maskInput = it },
                placeholder = "e.g. 255.255.255.0",
                keyboardType = KeyboardType.Uri,
                testTag = "cidr_mask_input"
            )
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = if (fromCidrMode) {
                    CidrConverter.fromCidr(cidrInput)
                } else {
                    CidrConverter.fromSubnetMask(maskInput)
                }
            },
            onReset = { cidrInput = "24"; maskInput = "255.255.255.0"; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem(if (fromCidrMode) "CIDR" else "Subnet Mask", if (fromCidrMode) "/${out.cidr}" else out.subnetMask, "")),
                        listOf(
                            CalculationFieldItem("CIDR", "/${out.cidr}", ""),
                            CalculationFieldItem("Subnet Mask", out.subnetMask, ""),
                            CalculationFieldItem("Usable Hosts", out.usableHosts.toString(), "hosts")
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Input", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "CIDR /${out.cidr}",
                    formulaText = out.binaryMask,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("CIDR Prefix", "/${out.cidr}", "", highlight = true)
                    ResultMetricRow("Subnet Mask", out.subnetMask, "")
                    ResultMetricRow("Wildcard Mask", out.wildcardMask, "")
                    ResultMetricRow("Total Addresses", out.totalAddresses.toString(), "")
                    ResultMetricRow("Usable Hosts", out.usableHosts.toString(), "")
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun BinaryNetworkingScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var ipInput by remember { mutableStateOf("192.168.10.1") }
    var resultState by remember { mutableStateOf<DomainResult<BinaryNetworkingOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Inspect the 8-bit binary and hexadecimal representation of each IPv4 octet.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(
            label = "IPv4 Address",
            value = ipInput,
            onValueChange = { ipInput = it },
            placeholder = "e.g. 10.0.0.1",
            keyboardType = KeyboardType.Uri,
            testTag = "binnet_ip_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = BinaryNetworkingHelper.analyzeIpv4(ipInput) },
            onReset = { ipInput = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("IPv4", out.ipv4, "")),
                        listOf(
                            CalculationFieldItem("Binary (32-bit)", out.fullBinary, ""),
                            CalculationFieldItem("Hexadecimal", out.fullHex, "")
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid IPv4", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "32-Bit IPv4 Breakdown",
                    formulaText = "Bit weights per octet: 128 · 64 · 32 · 16 · 8 · 4 · 2 · 1",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow("32-bit Binary", out.fullBinary, "", highlight = true)
                    ResultMetricRow("Hexadecimal", out.fullHex, "")
                    out.octets.forEachIndexed { idx, octet ->
                        ResultMetricRow(
                            label = "Octet ${idx + 1} (${octet.decimal})",
                            value = octet.binary,
                            unit = "0x${octet.hex}"
                        )
                    }
                }
            }
            null -> Unit
        }
    }
}

@Composable
fun OsiModelReferenceScreen(layers: List<OsiLayerItem>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "7-Layer OSI Reference Model (Top Layer 7 → Physical Layer 1)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(layers, key = { it.id }) { layer ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Layer ${layer.layerNumber}: ${layer.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Text(
                                text = "PDU: ${layer.pdu}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(text = layer.description, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Protocols: ${layer.protocols.joinToString(", ")}",
                        style = MonoFormulaStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Devices: ${layer.devices.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Troubleshoot: ${layer.troubleshootingTip}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
fun CommonPortsReferenceScreen(ports: List<NetworkPortItem>) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(ports, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) ports
        else ports.filter {
            it.port.toString().contains(q) ||
                it.service.lowercase().contains(q) ||
                it.protocol.lowercase().contains(q) ||
                it.category.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Filter ports, protocols, or services") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("ports_search_input")
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { port ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${port.port}",
                                style = MonoFormulaStyle.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(port.service, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${port.protocol} • ${port.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = port.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UnitConverterScreen(
    showFormulaInitially: Boolean,
    onSaveHistory: SaveHistoryCallback
) {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    val availableUnits = remember(category) { UnitConverterCalculator.unitsByCategory[category].orEmpty() }
    var fromUnit by remember(category) { mutableStateOf(availableUnits.first()) }
    val compatibleTargets = remember(fromUnit) { UnitConverterCalculator.compatibleTargets(fromUnit) }
    var toUnit by remember(fromUnit) {
        mutableStateOf(compatibleTargets.getOrElse(1) { compatibleTargets.first() })
    }
    var rawValue by remember { mutableStateOf("") }
    var resultState by remember { mutableStateOf<DomainResult<UnitConversionOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        UnitDropdownChip(
            selected = category,
            options = UnitCategory.entries,
            labelProvider = { "Category: ${it.title}" },
            onSelected = {
                category = it
                resultState = null
            },
            testTag = "unit_category_selector"
        )

        LabeledNumberField(
            label = "Value to Convert (${fromUnit.name})",
            value = rawValue,
            onValueChange = { rawValue = it },
            placeholder = "e.g. 1",
            unitLabel = fromUnit.symbol,
            testTag = "unit_value_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("From Unit", style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(
                    selected = fromUnit,
                    options = availableUnits,
                    labelProvider = {
                        if (it.subGroup.isNotEmpty()) "${it.symbol} (${it.subGroup})" else "${it.symbol} — ${it.name}"
                    },
                    onSelected = {
                        fromUnit = it
                        resultState = null
                    },
                    testTag = "unit_from_selector"
                )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("To Unit", style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(
                    selected = toUnit,
                    options = compatibleTargets,
                    labelProvider = { "${it.symbol} — ${it.name}" },
                    onSelected = {
                        toUnit = it
                        resultState = null
                    },
                    testTag = "unit_to_selector"
                )
            }
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = UnitConverterCalculator.convert(rawValue, fromUnit, toUnit) },
            onReset = { rawValue = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("From (${out.fromUnit.name})", NumberFormatter.formatGeneral(out.inputValue), out.fromUnit.symbol)),
                        listOf(CalculationFieldItem("To (${out.toUnit.name})", NumberFormatter.formatGeneral(out.outputValue), out.toUnit.symbol)),
                        out.formulaHint
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, "Invalid Conversion", state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "${out.fromUnit.name} → ${out.toUnit.name}",
                    formulaText = out.formulaHint,
                    assumptionText = if (category == UnitCategory.TEMPERATURE) "Offset-aware temperature conversion (absolute zero floor: -273.15 °C)." else null,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(
                        label = "Converted Value (${out.toUnit.name})",
                        value = NumberFormatter.formatGeneral(out.outputValue),
                        unit = out.toUnit.symbol,
                        highlight = true
                    )
                }
            }
            null -> Unit
        }
    }
}
