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
import com.example.core.localization.LocalAppLocale
import com.example.core.localization.tr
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
    val locale = LocalAppLocale.current
    var ipAddress by remember { mutableStateOf("192.168.1.10") }
    var cidr by remember { mutableStateOf("24") }
    var resultState by remember { mutableStateOf<DomainResult<Ipv4SubnetOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Masukkan alamat IPv4 (4 oktet 0–255) dan prefix CIDR (0–32).", "Enter an IPv4 address (4 octets 0–255) and CIDR prefix (0–32)."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledNumberField(
                label = tr(locale, "Alamat IPv4", "IPv4 Address"),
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
            onCalculate = { resultState = Ipv4SubnetCalculator.calculate(ipAddress, cidr, locale) },
            onReset = { ipAddress = ""; cidr = "24"; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("IPv4 / CIDR", "${out.ipAddress}/${out.cidr}", "")),
                        listOf(
                            CalculationFieldItem(tr(locale, "Jaringan", "Network"), out.networkAddress, ""),
                            CalculationFieldItem("Broadcast", out.broadcastAddress, ""),
                            CalculationFieldItem("Subnet Mask", out.subnetMask, ""),
                            CalculationFieldItem(tr(locale, "Host Tersedia", "Usable Hosts"), NumberFormatter.formatInteger(out.usableHosts, locale), "hosts")
                        ),
                        out.specialCidrNote
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "IPv4 / CIDR Tidak Valid", "Invalid IPv4 / CIDR"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                if (out.specialCidrNote != null) {
                    StatusBanner(BannerTone.INFO, tr(locale, "Prefix Khusus /${out.cidr}", "Special Prefix /${out.cidr}"), out.specialCidrNote)
                }
                ResultCard(
                    title = tr(locale, "Rincian Subnet (/${out.cidr})", "Subnet Breakdown (/${out.cidr})"),
                    formulaText = "Hosts = 2^(32 − ${out.cidr}) − 2 (/0–/30)",
                    assumptionText = "${tr(locale, "Cakupan IP", "IP Scope")}: ${out.ipScopeNote}",
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Alamat Jaringan", "Network Address"), out.networkAddress, "/${out.cidr}", highlight = true)
                    ResultMetricRow(tr(locale, "Alamat Broadcast", "Broadcast Address"), out.broadcastAddress, "")
                    ResultMetricRow("Subnet Mask", out.subnetMask, "")
                    ResultMetricRow("Wildcard Mask", out.wildcardMask, "")
                    ResultMetricRow(tr(locale, "Rentang Host", "Host Range"), "${out.firstHost} – ${out.lastHost}", "")
                    ResultMetricRow(
                        tr(locale, "Host Dapat Dipakai", "Usable Hosts"),
                        NumberFormatter.formatInteger(out.usableHosts, locale),
                        tr(locale, "dari ${NumberFormatter.formatInteger(out.totalAddresses, locale)}", "of ${NumberFormatter.formatInteger(out.totalAddresses, locale)}")
                    )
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
    val locale = LocalAppLocale.current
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
                label = tr(locale, "Prefix CIDR (0–32)", "CIDR Prefix (0–32)"),
                value = cidrInput,
                onValueChange = { cidrInput = it },
                placeholder = tr(locale, "mis. 24", "e.g. 24"),
                unitLabel = "/",
                keyboardType = KeyboardType.Number,
                testTag = "cidr_prefix_input"
            )
        } else {
            LabeledNumberField(
                label = tr(locale, "Subnet Mask Desimal", "Dotted Subnet Mask"),
                value = maskInput,
                onValueChange = { maskInput = it },
                placeholder = tr(locale, "mis. 255.255.255.0", "e.g. 255.255.255.0"),
                keyboardType = KeyboardType.Uri,
                testTag = "cidr_mask_input"
            )
        }

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = {
                resultState = if (fromCidrMode) {
                    CidrConverter.fromCidr(cidrInput, locale)
                } else {
                    CidrConverter.fromSubnetMask(maskInput, locale)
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
                            CalculationFieldItem(tr(locale, "Host Tersedia", "Usable Hosts"), NumberFormatter.formatInteger(out.usableHosts, locale), "hosts")
                        ),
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
                    title = "CIDR /${out.cidr}",
                    formulaText = out.binaryMask,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Prefix CIDR", "CIDR Prefix"), "/${out.cidr}", "", highlight = true)
                    ResultMetricRow("Subnet Mask", out.subnetMask, "")
                    ResultMetricRow("Wildcard Mask", out.wildcardMask, "")
                    ResultMetricRow(tr(locale, "Total Alamat", "Total Addresses"), NumberFormatter.formatInteger(out.totalAddresses, locale), "")
                    ResultMetricRow(tr(locale, "Host Dapat Dipakai", "Usable Hosts"), NumberFormatter.formatInteger(out.usableHosts, locale), "")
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
    val locale = LocalAppLocale.current
    var ipInput by remember { mutableStateOf("192.168.10.1") }
    var resultState by remember { mutableStateOf<DomainResult<BinaryNetworkingOutput>?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tr(locale, "Periksa representasi biner 8-bit dan heksadesimal dari tiap oktet IPv4.", "Inspect the 8-bit binary and hexadecimal representation of each IPv4 octet."),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LabeledNumberField(
            label = tr(locale, "Alamat IPv4", "IPv4 Address"),
            value = ipInput,
            onValueChange = { ipInput = it },
            placeholder = tr(locale, "mis. 10.0.0.1", "e.g. 10.0.0.1"),
            keyboardType = KeyboardType.Uri,
            testTag = "binnet_ip_input"
        )

        val success = (resultState as? DomainResult.Success)?.data
        CalculatorActionBar(
            onCalculate = { resultState = BinaryNetworkingHelper.analyzeIpv4(ipInput, locale) },
            onReset = { ipInput = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("IPv4", out.ipv4, "")),
                        listOf(
                            CalculationFieldItem(tr(locale, "Biner (32-bit)", "Binary (32-bit)"), out.fullBinary, ""),
                            CalculationFieldItem(tr(locale, "Heksadesimal", "Hexadecimal"), out.fullHex, "")
                        ),
                        null
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "IPv4 Tidak Valid", "Invalid IPv4"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = tr(locale, "Rincian Biner IPv4 32-Bit", "32-Bit IPv4 Breakdown"),
                    formulaText = tr(locale, "Bobot bit per oktet: 128 · 64 · 32 · 16 · 8 · 4 · 2 · 1", "Bit weights per octet: 128 · 64 · 32 · 16 · 8 · 4 · 2 · 1"),
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(tr(locale, "Biner 32-bit", "32-bit Binary"), out.fullBinary, "", highlight = true)
                    ResultMetricRow(tr(locale, "Heksadesimal", "Hexadecimal"), out.fullHex, "")
                    out.octets.forEachIndexed { idx, octet ->
                        ResultMetricRow(
                            label = tr(locale, "Oktet ${idx + 1} (${octet.decimal})", "Octet ${idx + 1} (${octet.decimal})"),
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
    val locale = LocalAppLocale.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = tr(locale, "Model Referensi OSI 7-Lapisan (Lapisan 7 → Lapisan Fisik 1)", "7-Layer OSI Reference Model (Top Layer 7 → Physical Layer 1)"),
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
                            text = tr(locale, "Lapisan ${layer.layerNumber}: ${layer.name(locale)}", "Layer ${layer.layerNumber}: ${layer.name(locale)}"),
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
                    Text(text = layer.description(locale), style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${tr(locale, "Protokol", "Protocols")}: ${layer.protocols.joinToString(", ")}",
                        style = MonoFormulaStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${tr(locale, "Perangkat", "Devices")}: ${layer.devices(locale).joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${tr(locale, "Tips Pemecahan Masalah", "Troubleshoot")}: ${layer.troubleshootingTip(locale)}",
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
    val locale = LocalAppLocale.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(ports, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) ports
        else ports.filter {
            it.port.toString().contains(q) ||
                it.service.lowercase().contains(q) ||
                it.protocol.lowercase().contains(q) ||
                it.category_id.lowercase().contains(q) ||
                it.category_en.lowercase().contains(q) ||
                it.description_id.lowercase().contains(q) ||
                it.description_en.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(tr(locale, "Saring port, protokol, atau layanan", "Filter ports, protocols, or services")) },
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
                                    text = "${port.protocol} • ${port.category(locale)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = port.description(locale),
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
    val locale = LocalAppLocale.current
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
            labelProvider = { "${tr(locale, "Kategori", "Category")}: ${it.title(locale)}" },
            onSelected = {
                category = it
                resultState = null
            },
            testTag = "unit_category_selector"
        )

        LabeledNumberField(
            label = "${tr(locale, "Nilai yang Dikonversi", "Value to Convert")} (${fromUnit.name(locale)})",
            value = rawValue,
            onValueChange = { rawValue = it },
            placeholder = tr(locale, "mis. 1", "e.g. 1"),
            unitLabel = fromUnit.symbol,
            testTag = "unit_value_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tr(locale, "Dari Satuan", "From Unit"), style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(
                    selected = fromUnit,
                    options = availableUnits,
                    labelProvider = {
                        val sub = it.subGroup(locale)
                        if (sub.isNotEmpty()) "${it.symbol} ($sub)" else "${it.symbol} — ${it.name(locale)}"
                    },
                    onSelected = {
                        fromUnit = it
                        resultState = null
                    },
                    testTag = "unit_from_selector"
                )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(tr(locale, "Ke Satuan", "To Unit"), style = MaterialTheme.typography.labelSmall)
                UnitDropdownChip(
                    selected = toUnit,
                    options = compatibleTargets,
                    labelProvider = { "${it.symbol} — ${it.name(locale)}" },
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
            onCalculate = { resultState = UnitConverterCalculator.convert(rawValue, fromUnit, toUnit, locale) },
            onReset = { rawValue = ""; resultState = null },
            canSave = success != null,
            onSaveToHistory = {
                success?.let { out ->
                    onSaveHistory(
                        listOf(CalculationFieldItem("${tr(locale, "Dari", "From")} (${out.fromUnit.name(locale)})", NumberFormatter.formatGeneral(out.inputValue, locale), out.fromUnit.symbol)),
                        listOf(CalculationFieldItem("${tr(locale, "Ke", "To")} (${out.toUnit.name(locale)})", NumberFormatter.formatGeneral(out.outputValue, locale), out.toUnit.symbol)),
                        out.formulaHint
                    )
                }
            }
        )

        when (val state = resultState) {
            is DomainResult.Error -> StatusBanner(BannerTone.ERROR, tr(locale, "Konversi Tidak Valid", "Invalid Conversion"), state.message)
            is DomainResult.Success -> {
                val out = state.data
                ResultCard(
                    title = "${out.fromUnit.name(locale)} → ${out.toUnit.name(locale)}",
                    formulaText = out.formulaHint,
                    assumptionText = if (category == UnitCategory.TEMPERATURE) {
                        tr(
                            locale,
                            "Konversi suhu berbasis offset (batas bawah nol mutlak: -273,15 °C).",
                            "Offset-aware temperature conversion (absolute zero floor: -273.15 °C)."
                        )
                    } else null,
                    showFormulaInitially = showFormulaInitially
                ) {
                    ResultMetricRow(
                        label = "${tr(locale, "Nilai Terkonversi", "Converted Value")} (${out.toUnit.name(locale)})",
                        value = NumberFormatter.formatGeneral(out.outputValue, locale),
                        unit = out.toUnit.symbol,
                        highlight = true
                    )
                }
            }
            null -> Unit
        }
    }
}
