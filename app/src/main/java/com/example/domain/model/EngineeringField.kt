package com.example.domain.model

import com.example.core.localization.AppLocale
import com.example.core.localization.tr

enum class EngineeringField(
    val id: String,
    val labelId: String,
    val labelEn: String
) {
    MATHEMATICS("mathematics", "Matematika", "Mathematics"),
    MECHANICAL("mechanical", "Teknik Mesin", "Mechanical"),
    WELDING("welding", "Pengelasan", "Welding"),
    ELECTRICAL("electrical", "Ketenagalistrikan", "Electrical"),
    ELECTRONICS("electronics", "Elektronika", "Electronics"),
    AUTOMOTIVE("automotive", "Otomotif", "Automotive"),
    NETWORKING("networking", "Jaringan", "Networking"),
    CONSTRUCTION("construction", "Konstruksi", "Construction"),
    HVAC("hvac", "HVAC", "HVAC"),
    DESIGN("design", "Desain Teknik", "Design"),
    LABORATORY("laboratory", "Laboratorium", "Laboratory"),
    OTHER("other", "Lainnya", "Other");

    fun label(locale: AppLocale): String = tr(locale, labelId, labelEn)

    companion object {
        fun fromId(id: String?): EngineeringField =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: OTHER
    }
}

enum class DifficultyLevel(
    val id: String,
    val labelId: String,
    val labelEn: String
) {
    BEGINNER("beginner", "Pemula", "Beginner"),
    INTERMEDIATE("intermediate", "Menengah", "Intermediate"),
    ADVANCED("advanced", "Lanjut", "Advanced");

    fun label(locale: AppLocale): String = tr(locale, labelId, labelEn)

    companion object {
        fun fromId(id: String?): DifficultyLevel =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: BEGINNER
    }
}
