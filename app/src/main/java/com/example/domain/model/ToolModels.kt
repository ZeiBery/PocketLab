package com.example.domain.model

import com.example.core.localization.AppLocale
import com.example.core.localization.tr

enum class ToolCategory(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String
) {
    ELECTRONICS(
        "electronics",
        "Elektronika",
        "Electronics",
        "Hukum Ohm, pembagi tegangan, resistor, LED & prefiks SI",
        "Ohm's law, dividers, resistors, LED & SI prefixes"
    ),
    ELECTRICAL(
        "electrical",
        "Listrik",
        "Electrical",
        "Energi, biaya listrik, durasi baterai & jatuh tegangan",
        "Energy, cost, battery runtime & voltage drop"
    ),
    MATHEMATICS(
        "mathematics",
        "Matematika",
        "Mathematics",
        "Kalkulator ilmiah, konverter basis & persentase",
        "Scientific calculator, bases & percentages"
    ),
    NETWORKING(
        "networking",
        "Jaringan",
        "Networking",
        "Subnetting IPv4, CIDR, biner, model OSI & port",
        "IPv4 subnetting, CIDR, binary, OSI & ports"
    ),
    CONVERTER(
        "converter",
        "Konverter Satuan",
        "Unit Converter",
        "Panjang, massa, waktu, suhu, tekanan & besaran listrik",
        "Length, mass, time, temperature, pressure & electrical"
    ),
    WELDING(
        "welding",
        "Pengelasan",
        "Welding",
        "Estimator elektroda, waktu las & kecepatan gerak",
        "Electrode, welding time & travel speed"
    );

    fun title(locale: AppLocale): String = tr(locale, titleId, titleEn)
    fun subtitle(locale: AppLocale): String = tr(locale, subtitleId, subtitleEn)
}

data class ToolDescriptor(
    val id: String,
    val titleId: String,
    val titleEn: String,
    val shortDescriptionId: String,
    val shortDescriptionEn: String,
    val category: ToolCategory,
    val isReferenceOnly: Boolean = false,
    val keywords: List<String> = emptyList()
) {
    fun title(locale: AppLocale): String = tr(locale, titleId, titleEn)
    fun shortDescription(locale: AppLocale): String = tr(locale, shortDescriptionId, shortDescriptionEn)
}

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

    const val WELDING_ELECTRODE_TIME = "calc_welding_electrode_time"
    const val WELDING_TRAVEL_SPEED = "calc_welding_travel_speed"

    val allTools: List<ToolDescriptor> = listOf(
        ToolDescriptor(
            id = OHMS_LAW,
            titleId = "Kalkulator Hukum Ohm",
            titleEn = "Ohm's Law Calculator",
            shortDescriptionId = "Hitung Tegangan (V), Arus (I), atau Resistansi (R) dari dua nilai diketahui.",
            shortDescriptionEn = "Solve Voltage (V), Current (I), or Resistance (R) from any two values.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("ohm", "hukum ohm", "voltage", "tegangan", "current", "arus", "resistance", "hambatan", "v=ir")
        ),
        ToolDescriptor(
            id = POWER,
            titleId = "Kalkulator Daya Listrik",
            titleEn = "Electrical Power Calculator",
            shortDescriptionId = "Hitung Daya (P), V, I, dan R menggunakan relasi daya DC.",
            shortDescriptionEn = "Calculate Power (P), V, I, and R using DC power relationships.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("watt", "daya", "power", "p=vi", "joule")
        ),
        ToolDescriptor(
            id = VOLTAGE_DIVIDER,
            titleId = "Pembagi Tegangan",
            titleEn = "Voltage Divider",
            shortDescriptionId = "Hitung tegangan keluaran, rasio, dan arus pada R1 serta R2.",
            shortDescriptionEn = "Find output voltage, ratio, and current across R1 and R2.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("divider", "pembagi tegangan", "vout", "r1", "r2")
        ),
        ToolDescriptor(
            id = RESISTOR_NETWORK,
            titleId = "Resistor Seri & Paralel",
            titleEn = "Resistor Series & Parallel",
            shortDescriptionId = "Hitung resistansi ekuivalen untuk 2 hingga 10 resistor seri atau paralel.",
            shortDescriptionEn = "Compute equivalent resistance for 2 to 10 series or parallel resistors.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("seri", "series", "paralel", "parallel", "resistor", "ekuivalen")
        ),
        ToolDescriptor(
            id = LED_RESISTOR,
            titleId = "Kalkulator Resistor LED",
            titleEn = "LED Resistor Calculator",
            shortDescriptionId = "Tentukan resistor pembatas LED, nilai standar E24 terdekat, dan rating watt.",
            shortDescriptionEn = "Determine series limiting resistor, nearest E24 value, and wattage.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("led", "dioda", "diode", "forward voltage", "resistor pembatas")
        ),
        ToolDescriptor(
            id = RESISTOR_COLOR,
            titleId = "Kode Warna Resistor",
            titleEn = "Resistor Color Code",
            shortDescriptionId = "Dekode pita warna resistor aksial 4-band dan 5-band.",
            shortDescriptionEn = "Decode 4-band and 5-band axial resistor color stripes.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("warna", "color", "band", "4-band", "5-band", "toleransi")
        ),
        ToolDescriptor(
            id = SMD_RESISTOR,
            titleId = "Dekoder Resistor SMD",
            titleEn = "SMD Resistor Decoder",
            shortDescriptionId = "Dekode kode SMD 3-digit, 4-digit, dan notasi desimal R.",
            shortDescriptionEn = "Decode 3-digit, 4-digit, and R-notation surface-mount codes.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("smd", "surface mount", "4r7", "103", "1002")
        ),
        ToolDescriptor(
            id = SI_PREFIX,
            titleId = "Alat Prefiks SI",
            titleEn = "SI Prefix Tool",
            shortDescriptionId = "Konversi nilai antar prefiks pico, nano, micro, milli, kilo, mega, dan giga.",
            shortDescriptionEn = "Scale values across pico, nano, micro, milli, kilo, mega, and giga.",
            category = ToolCategory.ELECTRONICS,
            keywords = listOf("prefiks", "prefix", "milli", "micro", "kilo", "mega")
        ),
        ToolDescriptor(
            id = ENERGY,
            titleId = "Kalkulator Energi Listrik",
            titleEn = "Energy Calculator",
            shortDescriptionId = "Hitung energi listrik dalam Wh, kWh, dan Joule dari daya & durasi.",
            shortDescriptionEn = "Compute electrical energy in Wh, kWh, and Joules from power & time.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("energi", "energy", "kwh", "wh", "joules")
        ),
        ToolDescriptor(
            id = ELECTRICITY_COST,
            titleId = "Estimasi Biaya Listrik",
            titleEn = "Electricity Cost Calculator",
            shortDescriptionId = "Perkirakan biaya listrik harian dan bulanan dari daya dan tarif.",
            shortDescriptionEn = "Estimate daily and monthly electricity cost from power and tariff.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("biaya", "cost", "tarif", "tariff", "tagihan", "kwh")
        ),
        ToolDescriptor(
            id = BATTERY_RUNTIME,
            titleId = "Estimator Durasi Baterai",
            titleEn = "Battery Runtime Estimator",
            shortDescriptionId = "Perkirakan lama pakai baterai dengan faktor efisiensi yang dapat diatur.",
            shortDescriptionEn = "Estimate battery operating time with configurable efficiency derating.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("baterai", "battery", "mah", "ah", "runtime", "ups")
        ),
        ToolDescriptor(
            id = VOLTAGE_DROP,
            titleId = "Kalkulator Jatuh Tegangan",
            titleEn = "Voltage Drop Calculator",
            shortDescriptionId = "Perkirakan jatuh tegangan kabel untuk konduktor tembaga dan aluminium.",
            shortDescriptionEn = "Estimate cable voltage drop for copper and aluminum conductors.",
            category = ToolCategory.ELECTRICAL,
            keywords = listOf("jatuh tegangan", "voltage drop", "kabel", "wire", "tembaga", "copper", "mm2")
        ),
        ToolDescriptor(
            id = SCIENTIFIC,
            titleId = "Kalkulator Ilmiah",
            titleEn = "Scientific Calculator",
            shortDescriptionId = "Evaluasi ekspresi dengan trigonometri, logaritma, pangkat, akar, dan konstanta.",
            shortDescriptionEn = "Evaluate expressions with trig, logs, powers, roots, and constants.",
            category = ToolCategory.MATHEMATICS,
            keywords = listOf("ilmiah", "scientific", "sin", "cos", "log", "sqrt", "ekspresi")
        ),
        ToolDescriptor(
            id = BASE_CONVERTER,
            titleId = "Konverter Basis Bilangan",
            titleEn = "Number Base Converter",
            shortDescriptionId = "Konversi bilangan bulat antara Biner, Oktal, Desimal, dan Heksadesimal.",
            shortDescriptionEn = "Convert integers between Binary, Octal, Decimal, and Hexadecimal.",
            category = ToolCategory.MATHEMATICS,
            keywords = listOf("biner", "binary", "oktal", "octal", "desimal", "decimal", "hex")
        ),
        ToolDescriptor(
            id = PERCENTAGE,
            titleId = "Kalkulator Persentase",
            titleEn = "Percentage Calculator",
            shortDescriptionId = "Hitung persen dari nilai, rasio persentase, dan persentase perubahan.",
            shortDescriptionEn = "Solve percentage of value, share ratio, and percentage change.",
            category = ToolCategory.MATHEMATICS,
            keywords = listOf("persen", "percent", "rasio", "perubahan", "toleransi")
        ),
        ToolDescriptor(
            id = IPV4_SUBNET,
            titleId = "Kalkulator Subnet IPv4",
            titleEn = "IPv4 Subnet Calculator",
            shortDescriptionId = "Hitung network, broadcast, mask, dan rentang host termasuk /31 & /32.",
            shortDescriptionEn = "Compute network, broadcast, mask, and host range including /31 & /32.",
            category = ToolCategory.NETWORKING,
            keywords = listOf("ipv4", "subnet", "cidr", "mask", "broadcast", "host")
        ),
        ToolDescriptor(
            id = CIDR_CONVERTER,
            titleId = "Konverter CIDR",
            titleEn = "CIDR Converter",
            shortDescriptionId = "Konversi antara prefix CIDR, subnet mask, wildcard, dan jumlah host.",
            shortDescriptionEn = "Convert between CIDR prefix, subnet mask, wildcard, and host count.",
            category = ToolCategory.NETWORKING,
            keywords = listOf("cidr", "netmask", "wildcard", "prefix")
        ),
        ToolDescriptor(
            id = BINARY_NET,
            titleId = "Pembantu Jaringan Biner",
            titleEn = "Binary Networking Helper",
            shortDescriptionId = "Periksa oktet biner 32-bit dan heksadesimal dari alamat IPv4.",
            shortDescriptionEn = "Inspect 32-bit binary and hex octets of any IPv4 address.",
            category = ToolCategory.NETWORKING,
            keywords = listOf("biner", "binary", "oktet", "octet", "ipv4", "bit")
        ),
        ToolDescriptor(
            id = OSI_MODEL,
            titleId = "Referensi Model OSI",
            titleEn = "OSI Model Reference",
            shortDescriptionId = "Arsitektur 7-layer OSI lengkap dengan PDU, protokol, perangkat, dan tips.",
            shortDescriptionEn = "7-layer OSI architecture with PDUs, protocols, devices, and tips.",
            category = ToolCategory.NETWORKING,
            isReferenceOnly = true,
            keywords = listOf("osi", "layer", "tcp/ip", "pdu", "model jaringan")
        ),
        ToolDescriptor(
            id = COMMON_PORTS,
            titleId = "Referensi Port Jaringan Umum",
            titleEn = "Common Network Ports",
            shortDescriptionId = "Direktori offline port TCP dan UDP standar beserta layanannya.",
            shortDescriptionEn = "Offline directory of standard TCP and UDP ports and services.",
            category = ToolCategory.NETWORKING,
            isReferenceOnly = true,
            keywords = listOf("port", "tcp", "udp", "http", "ssh", "dns")
        ),
        ToolDescriptor(
            id = UNIT_CONVERTER,
            titleId = "Konverter Satuan",
            titleEn = "Unit Converter",
            shortDescriptionId = "Konversi Panjang, Massa, Waktu, Suhu, Tekanan & Besaran Listrik.",
            shortDescriptionEn = "Convert Length, Mass, Time, Temperature, Pressure & Electrical units.",
            category = ToolCategory.CONVERTER,
            keywords = listOf("satuan", "unit", "konversi", "suhu", "celcius", "tekanan", "panjang")
        ),
        ToolDescriptor(
            id = WELDING_ELECTRODE_TIME,
            titleId = "Estimator Elektroda & Waktu Las",
            titleEn = "Electrode & Welding Time Estimator",
            shortDescriptionId = "Perkirakan kebutuhan elektroda, sisa pakai, dan waktu aktif pengelasan.",
            shortDescriptionEn = "Estimate electrode quantity, usable leftover, and active welding time.",
            category = ToolCategory.WELDING,
            keywords = listOf("las", "pengelasan", "welding", "elektroda", "electrode", "stub end", "layer", "waktu las")
        ),
        ToolDescriptor(
            id = WELDING_TRAVEL_SPEED,
            titleId = "Kalkulator Kecepatan Gerak Las",
            titleEn = "Welding Travel Speed Calculator",
            shortDescriptionId = "Hitung kecepatan gerak (mm/s & mm/min) atau perkirakan waktu aktif pengelasan.",
            shortDescriptionEn = "Calculate travel speed (mm/s & mm/min) or estimate active welding time.",
            category = ToolCategory.WELDING,
            keywords = listOf("las", "pengelasan", "welding", "travel speed", "kecepatan gerak", "arc-on", "mm/min", "mm/s")
        )
    )

    fun findById(id: String): ToolDescriptor? = allTools.find { it.id == id }
    fun byCategory(category: ToolCategory): List<ToolDescriptor> = allTools.filter { it.category == category }
}
