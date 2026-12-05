package com.example.core.validation

sealed class DomainResult<out T> {
    data class Success<T>(val data: T) : DomainResult<T>()
    data class Error(val message: String, val fieldHint: String? = null) : DomainResult<Nothing>()
}

object InputValidator {

    fun parseFiniteDouble(raw: String, fieldLabel: String): DomainResult<Double> {
        val trimmed = raw.trim().replace(',', '.')
        if (trimmed.isEmpty()) {
            return DomainResult.Error("$fieldLabel cannot be empty.", fieldLabel)
        }
        val parsed = trimmed.toDoubleOrNull()
            ?: return DomainResult.Error("Enter a valid number for $fieldLabel.", fieldLabel)
        if (!parsed.isFinite()) {
            return DomainResult.Error("$fieldLabel value is out of finite range.", fieldLabel)
        }
        return DomainResult.Success(parsed)
    }

    fun parseOptionalDouble(raw: String, fieldLabel: String): DomainResult<Double?> {
        val trimmed = raw.trim().replace(',', '.')
        if (trimmed.isEmpty()) return DomainResult.Success(null)
        val parsed = trimmed.toDoubleOrNull()
            ?: return DomainResult.Error("Enter a valid number for $fieldLabel.", fieldLabel)
        if (!parsed.isFinite()) {
            return DomainResult.Error("$fieldLabel value is out of finite range.", fieldLabel)
        }
        return DomainResult.Success(parsed)
    }

    fun requirePositive(value: Double, fieldLabel: String): DomainResult<Double> {
        return if (value <= 0.0) {
            DomainResult.Error("$fieldLabel must be greater than zero.", fieldLabel)
        } else {
            DomainResult.Success(value)
        }
    }

    fun requireNonNegative(value: Double, fieldLabel: String): DomainResult<Double> {
        return if (value < 0.0) {
            DomainResult.Error("$fieldLabel cannot be negative.", fieldLabel)
        } else {
            DomainResult.Success(value)
        }
    }

    fun parseIpv4Octets(ip: String): DomainResult<IntArray> {
        val trimmed = ip.trim()
        if (trimmed.isEmpty()) {
            return DomainResult.Error("IPv4 address is required.")
        }
        val parts = trimmed.split('.')
        if (parts.size != 4) {
            return DomainResult.Error("IPv4 address must contain 4 octets separated by dots (e.g. 192.168.1.10).")
        }
        val octets = IntArray(4)
        for (i in 0 until 4) {
            val part = parts[i]
            if (part.isEmpty() || part.any { !it.isDigit() }) {
                return DomainResult.Error("Octet ${i + 1} ('$part') must be a number from 0 to 255.")
            }
            val num = part.toIntOrNull()
                ?: return DomainResult.Error("Octet ${i + 1} ('$part') is out of range (0–255).")
            if (num !in 0..255) {
                return DomainResult.Error("Octet ${i + 1} ($num) must be between 0 and 255.")
            }
            octets[i] = num
        }
        return DomainResult.Success(octets)
    }

    fun parseCidrPrefix(cidrRaw: String): DomainResult<Int> {
        val cleaned = cidrRaw.trim().removePrefix("/")
        if (cleaned.isEmpty()) {
            return DomainResult.Error("CIDR prefix is required (0–32).")
        }
        val prefix = cleaned.toIntOrNull()
            ?: return DomainResult.Error("CIDR prefix must be an integer between 0 and 32.")
        if (prefix !in 0..32) {
            return DomainResult.Error("CIDR prefix /$prefix is invalid. Valid IPv4 range is /0 to /32.")
        }
        return DomainResult.Success(prefix)
    }
}
