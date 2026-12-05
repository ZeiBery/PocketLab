package com.example.core.localization

import androidx.compose.runtime.staticCompositionLocalOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String?) {
    SYSTEM(null),
    INDONESIAN("id"),
    ENGLISH("en")
}

enum class AppLocale(val code: String) {
    ID("id"),
    EN("en");

    fun toJavaLocale(): Locale = when (this) {
        ID -> Locale.Builder().setLanguage("id").setRegion("ID").build()
        EN -> Locale.ENGLISH
    }
}

val LocalAppLocale = staticCompositionLocalOf { AppLocale.ID }

object LocaleResolver {
    /**
     * Resolves active AppLocale per BR-GEN-006 & BR-GEN-007:
     * 1. Manual user preference (ID or EN) overrides device locale.
     * 2. SYSTEM uses device locale if supported ('id'/'in' or 'en').
     * 3. Unsupported device locales fall back to Bahasa Indonesia (ID).
     */
    fun resolve(
        preference: AppLanguage,
        deviceLocale: Locale = Locale.getDefault()
    ): AppLocale {
        return when (preference) {
            AppLanguage.INDONESIAN -> AppLocale.ID
            AppLanguage.ENGLISH -> AppLocale.EN
            AppLanguage.SYSTEM -> {
                val lang = deviceLocale.language.lowercase(Locale.ROOT)
                when (lang) {
                    "en" -> AppLocale.EN
                    "id", "in" -> AppLocale.ID
                    else -> AppLocale.ID
                }
            }
        }
    }
}

fun tr(locale: AppLocale, id: String, en: String): String {
    return if (locale == AppLocale.ID) id else en
}

fun formatLocalizedTimestamp(epochMs: Long, locale: AppLocale): String {
    val pattern = if (locale == AppLocale.ID) "dd MMM yyyy, HH.mm" else "MMM dd, yyyy, HH:mm"
    val sdf = SimpleDateFormat(pattern, locale.toJavaLocale())
    return sdf.format(Date(epochMs))
}
