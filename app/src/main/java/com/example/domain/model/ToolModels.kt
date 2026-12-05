package com.example.domain.model

enum class ToolCategory(val id: String, val title: String, val subtitle: String) {
    ELECTRONICS("electronics", "Electronics", "Ohm's law, dividers, resistors, LED & SI prefixes"),
    ELECTRICAL("electrical", "Electrical", "Energy, cost, battery runtime & voltage drop"),
    MATHEMATICS("mathematics", "Mathematics", "Scientific calculator, bases & percentages"),
    NETWORKING("networking", "Networking", "IPv4 subnetting, CIDR, binary, OSI & ports"),
    CONVERTER("converter", "Unit Converter", "Length, mass, time, temperature, pressure & electrical")
}

data class ToolDescriptor(
    val id: String,
    val title: String,
    val shortDescription: String,
    val category: ToolCategory,
    val isReferenceOnly: Boolean = false,
    val keywords: List<String> = emptyList()
)

object ToolCatalog {
    const val OHMS_LAW = "calc_ohms_law"
    const val POWER = "calc_power"
    const val VOLTAGE_DIVIDER = "calc_voltage_divider"
    const val RESISTOR_NETWORK = "calc_resistor_network"
    const val LED_RESISTOR = "calc_led_resistor"
    const val RESISTOR_COLOR = "calc_resistor_color"
    const val SMD_RESISTOR = "calc_smd_resistor"
    const val SI_PREFIX = "calc_si_prefix"

    const val ENERGY = "calc_energy"
    const val ELECTRICITY_COST = "calc_electricity_cost"
    const val BATTERY_RUNTIME = "calc_battery_runtime"
    const val VOLTAGE_DROP = "calc_voltage_drop"

    const val SCIENTIFIC = "calc_scientific"
    const val BASE_CONVERTER = "calc_base_converter"
    const val PERCENTAGE = "calc_percentage"

    const val IPV4_SUBNET = "calc_ipv4_subnet"
    const val CIDR_CONVERTER = "calc_cidr_converter"
    const val BINARY_NET = "calc_binary_net_helper"
    const val OSI_MODEL = "ref_osi_model"
    const val COMMON_PORTS = "ref_common_ports"

    const val UNIT_CONVERTER = "calc_unit_converter"

    val allTools: List<ToolDescriptor> = listOf(
        // Electronics
        ToolDescriptor(
            id = OHMS_LAW,
            title = "Ohm's Law Calculator",
            shortDescription = "Solve Voltage (V), Current (I), or Resistance (R) from any two values.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("ohm", "voltage", "current", "resistance", "v=ir")
        ),
        ToolDescriptor(
            id = POWER,
            title = "Electrical Power Calculator",
            shortDescription = "Calculate Power (P), V, I, and R using DC power relationships.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("watt", "power", "p=vi", "joule")
        ),
        ToolDescriptor(
            id = VOLTAGE_DIVIDER,
            title = "Voltage Divider",
            shortDescription = "Find output voltage, ratio, and current across R1 and R2.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("divider", "vout", "r1", "r2", "attenuation")
        ),
        ToolDescriptor(
            id = RESISTOR_NETWORK,
            title = "Resistor Series & Parallel",
            shortDescription = "Compute equivalent resistance for 2 to 10 series or parallel resistors.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("series", "parallel", "resistor", "equivalent")
        ),
        ToolDescriptor(
            id = LED_RESISTOR,
            title = "LED Resistor Calculator",
            shortDescription = "Determine series limiting resistor, nearest E24 value, and wattage.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("led", "diode", "forward voltage", "limiting resistor")
        ),
        ToolDescriptor(
            id = RESISTOR_COLOR,
            title = "Resistor Color Code",
            shortDescription = "Decode 4-band and 5-band axial resistor color stripes.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("color", "band", "4-band", "5-band", "tolerance")
        ),
        ToolDescriptor(
            id = SMD_RESISTOR,
            title = "SMD Resistor Decoder",
            shortDescription = "Decode 3-digit, 4-digit, and R-notation surface-mount codes.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("smd", "surface mount", "4r7", "103", "1002")
        ),
        ToolDescriptor(
            id = SI_PREFIX,
            title = "SI Prefix Tool",
            shortDescription = "Scale values across pico, nano, micro, milli, kilo, mega, and giga.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("prefix", "milli", "micro", "kilo", "mega", "engineering notation")
        ),

        // Electrical
        ToolDescriptor(
            id = ENERGY,
            title = "Energy Calculator",
            shortDescription = "Compute electrical energy in Wh, kWh, and Joules from power & time.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("energy", "kwh", "wh", "joules", "watt-hour")
        ),
        ToolDescriptor(
            id = ELECTRICITY_COST,
            title = "Electricity Cost Calculator",
            shortDescription = "Estimate daily and monthly electricity cost from power and tariff.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("cost", "tariff", "bill", "kwh", "electricity")
        ),
        ToolDescriptor(
            id = BATTERY_RUNTIME,
            title = "Battery Runtime Estimator",
            shortDescription = "Estimate battery operating time with configurable efficiency derating.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("battery", "mah", "ah", "runtime", "ups")
        ),
        ToolDescriptor(
            id = VOLTAGE_DROP,
            title = "Voltage Drop Calculator",
            shortDescription = "Estimate cable voltage drop for copper and aluminum conductors.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("voltage drop", "wire", "cable", "copper", "aluminum", "mm2")
        ),

        // Mathematics
        ToolDescriptor(
            id = SCIENTIFIC,
            title = "Scientific Calculator",
            shortDescription = "Evaluate expressions with trig, logs, powers, roots, and constants.",
            category = ToolCategory.MATHEMATICS,
            keywords = listOf("scientific", "sin", "cos", "log", "sqrt", "expression")
        ),
        ToolDescriptor(
            id = BASE_CONVERTER,
            title = "Number Base Converter",
            shortDescription = "Convert integers between Binary, Octal, Decimal, and Hexadecimal.",
            category = ToolCategory.MATHEMATICS,
            keywords = listOf("binary", "octal", "decimal", "hex", "radix")
        ),
        ToolDescriptor(
            id = PERCENTAGE,
            title = "Percentage Calculator",
            shortDescription = "Solve percentage of value, share ratio, and percentage change.",
            category = ToolCategory.MATHEMATICS,
            keywords = listOf("percent", "ratio", "change", "discount", "tolerance")
        ),

        // Networking
        ToolDescriptor(
            id = IPV4_SUBNET,
            title = "IPv4 Subnet Calculator",
            shortDescription = "Compute network, broadcast, mask, and host range including /31 & /32.",
            category = ToolCategory.NETWORKING,
            keywords = listOf("ipv4", "subnet", "cidr", "mask", "broadcast", "host")
        ),
        ToolDescriptor(
            id = CIDR_CONVERTER,
            title = "CIDR Converter",
            shortDescription = "Convert between CIDR prefix, subnet mask, wildcard, and host count.",
            category = ToolCategory.NETWORKING,
            keywords = listOf("cidr", "netmask", "wildcard", "prefix")
        ),
        ToolDescriptor(
            id = BINARY_NET,
            title = "Binary Networking Helper",
            shortDescription = "Inspect 32-bit binary and hex octets of any IPv4 address.",
            category = ToolCategory.NETWORKING,
            keywords = listOf("binary", "octet", "ipv4", "bit")
        ),
        ToolDescriptor(
            id = OSI_MODEL,
            title = "OSI Model Reference",
            shortDescription = "7-layer OSI architecture with PDUs, protocols, devices, and tips.",
            category = ToolCategory.NETWORKING,
            isReferenceOnly = true,
            keywords = listOf("osi", "layer", "tcp/ip", "pdu", "network model")
        ),
        ToolDescriptor(
            id = COMMON_PORTS,
            title = "Common Network Ports",
            shortDescription = "Offline directory of standard TCP and UDP ports and services.",
            category = ToolCategory.NETWORKING,
            isReferenceOnly = true,
            keywords = listOf("port", "tcp", "udp", "http", "ssh", "dns")
        ),

        // Unit Converter
        ToolDescriptor(
            id = UNIT_CONVERTER,
            title = "Unit Converter",
            shortDescription = "Convert Length, Mass, Time, Temperature, Pressure & Electrical units.",
            category = ToolCategory.CONVERTER,
            keywords = listOf("unit", "convert", "temperature", "celsius", "pressure", "length")
        )
    )

    fun findById(id: String): ToolDescriptor? = allTools.find { it.id == id }
    fun byCategory(category: ToolCategory): List<ToolDescriptor> = allTools.filter { it.category == category }
}
