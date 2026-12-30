package com.example.data

import java.util.Locale

data class AppLanguage(
    val code: String,
    val nativeName: String,
    val localizedName: String,
    val bcp47Tag: String,
) {
    fun matches(query: String): Boolean {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return true
        return nativeName.lowercase(Locale.ROOT).contains(q) ||
            localizedName.lowercase(Locale.ROOT).contains(q) ||
            code.lowercase(Locale.ROOT).contains(q)
    }
}

object WorldLanguages {

    private val pinnedCodes = listOf(
        "ro", "en", "es", "fr", "de", "it", "pt", "hu", "uk", "pl", "tr", "nl", "el",
        "ru", "ar", "zh", "ja", "ko", "hi", "bg", "cs", "sk", "sr", "hr", "sv", "no", "da", "fi",
    )

    val all: List<AppLanguage> by lazy {
        val roDisplayLocale = Locale.forLanguageTag("ro")
        val seen = mutableSetOf<String>()
        val collected = mutableListOf<AppLanguage>()

        // Always include pinned languages first with clean tags
        pinnedCodes.forEach { code ->
            val locale = Locale.forLanguageTag(code)
            if (seen.add(code)) {
                val native = locale.getDisplayLanguage(locale).replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(locale) else it.toString()
                }
                val localized = locale.getDisplayLanguage(roDisplayLocale).replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(roDisplayLocale) else it.toString()
                }
                collected.add(
                    AppLanguage(
                        code = code,
                        nativeName = native.ifBlank { code.uppercase(Locale.ROOT) },
                        localizedName = localized.ifBlank { native },
                        bcp47Tag = defaultTagFor(code),
                    )
                )
            }
        }

        // Add every other language available in the Android / ICU runtime (~180+ languages)
        val remaining = Locale.getAvailableLocales()
            .asSequence()
            .map { it.language.lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() && it.length in 2..3 && seen.add(it) }
            .map { code ->
                val locale = Locale.forLanguageTag(code)
                val native = locale.getDisplayLanguage(locale).replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(locale) else it.toString()
                }
                val localized = locale.getDisplayLanguage(roDisplayLocale).replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(roDisplayLocale) else it.toString()
                }
                AppLanguage(
                    code = code,
                    nativeName = native.ifBlank { code.uppercase(Locale.ROOT) },
                    localizedName = localized.ifBlank { native },
                    bcp47Tag = defaultTagFor(code),
                )
            }
            .filter { it.nativeName.length > 1 }
            .sortedBy { it.nativeName.lowercase(Locale.ROOT) }
            .toList()

        collected + remaining
    }

    fun fromCode(code: String?): AppLanguage {
        val clean = code?.trim()?.lowercase(Locale.ROOT)
        return all.firstOrNull { it.code == clean } ?: all.first()
    }

    private fun defaultTagFor(code: String): String = when (code) {
        "ro" -> "ro-RO"
        "en" -> "en-US"
        "es" -> "es-ES"
        "fr" -> "fr-FR"
        "de" -> "de-DE"
        "it" -> "it-IT"
        "pt" -> "pt-BR"
        "hu" -> "hu-HU"
        "uk" -> "uk-UA"
        "pl" -> "pl-PL"
        "tr" -> "tr-TR"
        "nl" -> "nl-NL"
        "el" -> "el-GR"
        "ru" -> "ru-RU"
        "ar" -> "ar-SA"
        "zh" -> "zh-CN"
        "ja" -> "ja-JP"
        "ko" -> "ko-KR"
        "hi" -> "hi-IN"
        "bg" -> "bg-BG"
        "cs" -> "cs-CZ"
        "sk" -> "sk-SK"
        "sr" -> "sr-RS"
        "hr" -> "hr-HR"
        "sv" -> "sv-SE"
        "no" -> "nb-NO"
        "da" -> "da-DK"
        "fi" -> "fi-FI"
        else -> code
    }
}
