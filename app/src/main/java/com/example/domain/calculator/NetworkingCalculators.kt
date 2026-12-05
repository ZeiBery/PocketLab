package com.example.domain.calculator

import com.example.core.localization.AppLocale
import com.example.core.localization.tr
import com.example.core.validation.DomainResult
import com.example.core.validation.InputValidator

// 1. IPv4 Subnet Calculator
data class Ipv4SubnetOutput(
    val ipAddress: String,
    val cidr: Int,
    val networkAddress: String,
    val broadcastAddress: String,
    val subnetMask: String,
    val wildcardMask: String,
    val firstHost: String,
    val lastHost: String,
    val totalAddresses: Long,
    val usableHosts: Long,
    val ipScopeNote: String,
    val specialCidrNote: String?
)

object Ipv4SubnetCalculator {
    fun calculate(
        ipRaw: String,
        cidrRaw: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<Ipv4SubnetOutput> {
        val octets = when (val r = InputValidator.parseIpv4Octets(ipRaw, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val cidr = when (val r = InputValidator.parseCidrPrefix(cidrRaw, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }

        val ipInt = octetsToUInt32(octets)
        val maskInt = cidrToMaskUInt32(cidr)
        val wildcardInt = maskInt.inv()
        val networkInt = ipInt and maskInt
        val broadcastInt = networkInt or wildcardInt

        val totalAddresses = 1L shl (32 - cidr)
        val usableHosts: Long
        val firstHost: String
        val lastHost: String
        val specialNote: String?

        when (cidr) {
            32 -> {
                usableHosts = 1L
                firstHost = uInt32ToString(networkInt)
                lastHost = uInt32ToString(networkInt)
                specialNote = tr(
                    locale,
                    "/32 adalah rute host tunggal (RFC host address): Network, Broadcast, dan Host merujuk ke satu alamat IP yang sama.",
                    "/32 is a single-host route (RFC host address): Network, Broadcast, and Usable Host all refer to the same single IP."
                )
            }
            31 -> {
                usableHosts = 2L
                firstHost = uInt32ToString(networkInt)
                lastHost = uInt32ToString(broadcastInt)
                specialNote = tr(
                    locale,
                    "Tautan Point-to-Point /31 (RFC 3021): Kedua alamat dapat digunakan untuk tautan antar-router tanpa alamat network/broadcast terpisah.",
                    "/31 Point-to-Point Link (RFC 3021): Both addresses are usable for router-to-router links with no separate network/broadcast address."
                )
            }
            else -> {
                usableHosts = (totalAddresses - 2L).coerceAtLeast(0L)
                firstHost = uInt32ToString(networkInt + 1L)
                lastHost = uInt32ToString(broadcastInt - 1L)
                specialNote = null
            }
        }

        val scopeNote = classifyIpScope(octets, locale)

        return DomainResult.Success(
            Ipv4SubnetOutput(
                ipAddress = octets.joinToString("."),
                cidr = cidr,
                networkAddress = uInt32ToString(networkInt),
                broadcastAddress = uInt32ToString(broadcastInt),
                subnetMask = uInt32ToString(maskInt),
                wildcardMask = uInt32ToString(wildcardInt),
                firstHost = firstHost,
                lastHost = lastHost,
                totalAddresses = totalAddresses,
                usableHosts = usableHosts,
                ipScopeNote = scopeNote,
                specialCidrNote = specialNote
            )
        )
    }

    fun octetsToUInt32(octets: IntArray): Long {
        return ((octets[0].toLong() shl 24) or
            (octets[1].toLong() shl 16) or
            (octets[2].toLong() shl 8) or
            octets[3].toLong()) and 0xFFFFFFFFL
    }

    fun cidrToMaskUInt32(cidr: Int): Long {
        if (cidr == 0) return 0L
        return (0xFFFFFFFFL shl (32 - cidr)) and 0xFFFFFFFFL
    }

    fun uInt32ToString(value: Long): String {
        val b0 = (value ushr 24) and 0xFF
        val b1 = (value ushr 16) and 0xFF
        val b2 = (value ushr 8) and 0xFF
        val b3 = value and 0xFF
        return "$b0.$b1.$b2.$b3"
    }

    private fun classifyIpScope(octets: IntArray, locale: AppLocale): String {
        val a = octets[0]
        val b = octets[1]
        return when {
            a == 10 -> tr(locale, "Privat (RFC 1918 Kelas A)", "Private (RFC 1918 Class A)")
            a == 172 && b in 16..31 -> tr(locale, "Privat (RFC 1918 Kelas B)", "Private (RFC 1918 Class B)")
            a == 192 && b == 168 -> tr(locale, "Privat (RFC 1918 Kelas C)", "Private (RFC 1918 Class C)")
            a == 127 -> "Loopback (127.0.0.0/8)"
            a == 169 && b == 254 -> "Link-Local / APIPA (169.254.0.0/16)"
            a in 224..239 -> tr(locale, "Multicast (Kelas D)", "Multicast (Class D)")
            a >= 240 -> tr(locale, "Cadangan / Eksperimental (Kelas E)", "Reserved / Experimental (Class E)")
            else -> tr(locale, "IPv4 Publik Routable", "Public Routable IPv4")
        }
    }
}

// 2. CIDR Converter (from /prefix or dotted mask)
data class CidrConversionOutput(
    val cidr: Int,
    val subnetMask: String,
    val wildcardMask: String,
    val binaryMask: String,
    val totalAddresses: Long,
    val usableHosts: Long
)

object CidrConverter {
    fun fromCidr(cidrRaw: String, locale: AppLocale = AppLocale.EN): DomainResult<CidrConversionOutput> {
        val cidr = when (val r = InputValidator.parseCidrPrefix(cidrRaw, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        return DomainResult.Success(buildFromCidr(cidr))
    }

    fun fromSubnetMask(maskRaw: String, locale: AppLocale = AppLocale.EN): DomainResult<CidrConversionOutput> {
        val octets = when (val r = InputValidator.parseIpv4Octets(maskRaw, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val maskInt = Ipv4SubnetCalculator.octetsToUInt32(octets)
        val binary32 = maskInt.toString(2).padStart(32, '0')
        if (!binary32.matches(Regex("^1*0*$"))) {
            return DomainResult.Error(
                tr(
                    locale,
                    "'$maskRaw' bukan subnet mask IPv4 yang berurutan (bit-1 harus diikuti bit-0 saja).",
                    "'$maskRaw' is not a contiguous IPv4 subnet mask (1-bits must be followed only by 0-bits)."
                )
            )
        }
        val cidr = binary32.count { it == '1' }
        return DomainResult.Success(buildFromCidr(cidr))
    }

    private fun buildFromCidr(cidr: Int): CidrConversionOutput {
        val mask = Ipv4SubnetCalculator.cidrToMaskUInt32(cidr)
        val wildcard = mask.inv() and 0xFFFFFFFFL
        val total = 1L shl (32 - cidr)
        val usable = when (cidr) {
            32 -> 1L
            31 -> 2L
            else -> (total - 2L).coerceAtLeast(0L)
        }
        val bin = mask.toString(2).padStart(32, '0').chunked(8).joinToString(".")
        return CidrConversionOutput(
            cidr = cidr,
            subnetMask = Ipv4SubnetCalculator.uInt32ToString(mask),
            wildcardMask = Ipv4SubnetCalculator.uInt32ToString(wildcard),
            binaryMask = bin,
            totalAddresses = total,
            usableHosts = usable
        )
    }
}

// 3. Binary Networking Helper
data class BinaryNetOctet(
    val decimal: Int,
    val binary: String,
    val hex: String
)

data class BinaryNetworkingOutput(
    val ipv4: String,
    val octets: List<BinaryNetOctet>,
    val fullBinary: String,
    val fullHex: String
)

object BinaryNetworkingHelper {
    fun analyzeIpv4(ipRaw: String, locale: AppLocale = AppLocale.EN): DomainResult<BinaryNetworkingOutput> {
        val octets = when (val r = InputValidator.parseIpv4Octets(ipRaw, locale)) {
            is DomainResult.Error -> return r
            is DomainResult.Success -> r.data
        }
        val analyzed = octets.map { value ->
            BinaryNetOctet(
                decimal = value,
                binary = value.toString(2).padStart(8, '0'),
                hex = value.toString(16).uppercase().padStart(2, '0')
            )
        }
        return DomainResult.Success(
            BinaryNetworkingOutput(
                ipv4 = octets.joinToString("."),
                octets = analyzed,
                fullBinary = analyzed.joinToString(".") { it.binary },
                fullHex = "0x" + analyzed.joinToString("") { it.hex }
            )
        )
    }
}
