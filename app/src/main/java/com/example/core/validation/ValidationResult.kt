package com.example.core.validation

import com.example.core.localization.AppLocale
import com.example.core.localization.tr

sealed class DomainResult<out T> {
    data class Success<T>(val data: T) : DomainResult<T>()
    data class Error(val message: String, val fieldHint: String? = null) : DomainResult<Nothing>()
}

object InputValidator {

    fun parseFiniteDouble(
        raw: String,
        fieldLabel: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<Double> {
        val trimmed = raw.trim().replace(',', '.')
        if (trimmed.isEmpty()) {
            return DomainResult.Error(
                tr(locale, "$fieldLabel tidak boleh kosong.", "$fieldLabel cannot be empty."),
                fieldLabel
            )
        }
        val parsed = trimmed.toDoubleOrNull()
            ?: return DomainResult.Error(
                tr(locale, "Masukkan angka yang valid untuk $fieldLabel.", "Enter a valid number for $fieldLabel."),
                fieldLabel
            )
        if (!parsed.isFinite()) {
            return DomainResult.Error(
                tr(locale, "Nilai $fieldLabel di luar jangkauan numerik.", "$fieldLabel value is out of finite range."),
                fieldLabel
            )
        }
        return DomainResult.Success(parsed)
    }

    fun parseOptionalDouble(
        raw: String,
        fieldLabel: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<Double?> {
        val trimmed = raw.trim().replace(',', '.')
        if (trimmed.isEmpty()) return DomainResult.Success(null)
        val parsed = trimmed.toDoubleOrNull()
            ?: return DomainResult.Error(
                tr(locale, "Masukkan angka yang valid untuk $fieldLabel.", "Enter a valid number for $fieldLabel."),
                fieldLabel
            )
        if (!parsed.isFinite()) {
            return DomainResult.Error(
                tr(locale, "Nilai $fieldLabel di luar jangkauan numerik.", "$fieldLabel value is out of finite range."),
                fieldLabel
            )
        }
        return DomainResult.Success(parsed)
    }

    fun parseIpv4Octets(
        ip: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<IntArray> {
        val trimmed = ip.trim()
        if (trimmed.isEmpty()) {
            return DomainResult.Error(
                tr(locale, "Alamat IPv4 wajib diisi.", "IPv4 address is required.")
            )
        }
        val parts = trimmed.split('.')
        if (parts.size != 4) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Alamat IPv4 harus terdiri dari 4 oktet yang dipisahkan titik (mis. 192.168.1.10).",
                    "IPv4 address must contain 4 octets separated by dots (e.g. 192.168.1.10)."
                )
            )
        }
        val octets = IntArray(4)
        for (i in 0 until 4) {
            val part = parts[i]
            if (part.isEmpty() || part.any { !it.isDigit() }) {
                return DomainResult.Error(
                    tr(
                        locale,
                        "Oktet ${i + 1} ('$part') harus berupa angka 0 sampai 255.",
                        "Octet ${i + 1} ('$part') must be a number from 0 to 255."
                    )
                )
            }
            val num = part.toIntOrNull()
                ?: return DomainResult.Error(
                    tr(
                        locale,
                        "Oktet ${i + 1} ('$part') di luar rentang (0–255).",
                        "Octet ${i + 1} ('$part') is out of range (0–255)."
                    )
                )
            if (num !in 0..255) {
                return DomainResult.Error(
                    tr(
                        locale,
                        "Oktet ${i + 1} ($num) harus berada di antara 0 dan 255.",
                        "Octet ${i + 1} ($num) must be between 0 and 255."
                    )
                )
            }
            octets[i] = num
        }
        return DomainResult.Success(octets)
    }

    fun parseCidrPrefix(
        cidrRaw: String,
        locale: AppLocale = AppLocale.EN
    ): DomainResult<Int> {
        val cleaned = cidrRaw.trim().removePrefix("/")
        if (cleaned.isEmpty()) {
            return DomainResult.Error(
                tr(locale, "Prefix CIDR wajib diisi (0–32).", "CIDR prefix is required (0–32).")
            )
        }
        val prefix = cleaned.toIntOrNull()
            ?: return DomainResult.Error(
                tr(locale, "Prefix CIDR harus berupa bilangan bulat antara 0 dan 32.", "CIDR prefix must be an integer between 0 and 32.")
            )
        if (prefix !in 0..32) {
            return DomainResult.Error(
                tr(
                    locale,
                    "Prefix CIDR /$prefix tidak valid. Rentang IPv4 yang valid adalah /0 hingga /32.",
                    "CIDR prefix /$prefix is invalid. Valid IPv4 range is /0 to /32."
                )
            )
        }
        return DomainResult.Success(prefix)
    }
}
