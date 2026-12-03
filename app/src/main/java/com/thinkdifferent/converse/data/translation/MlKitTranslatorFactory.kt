package com.thinkdifferent.converse.data.translation

import android.content.Context
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.thinkdifferent.converse.domain.enum.Language

class MlKitTranslatorFactory(context: Context) {
    private val applicationContext = context.applicationContext
    private val translators = mutableMapOf<Pair<Language, Language>, Translator>()
    private var activeLanguagePair: Set<Language>? = null

    @Synchronized
    fun get(source: Language, target: Language): Translator {
        require(source != target) { "Source and target languages must be different." }
        val requestedPair = setOf(source, target)
        if (activeLanguagePair != requestedPair) {
            closeTranslators()
            activeLanguagePair = requestedPair
        }
        return translators.getOrPut(source to target) {
            val sourceCode = TranslateLanguage.fromLanguageTag(source.code)
                ?: throw IllegalArgumentException(
                    "ML Kit does not support ${source.displayName}."
                )
            val targetCode = TranslateLanguage.fromLanguageTag(target.code)
                ?: throw IllegalArgumentException(
                    "ML Kit does not support ${target.displayName}."
                )
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceCode)
                .setTargetLanguage(targetCode)
                .build()
            Translation.getClient(options)
        }
    }

    @Synchronized
    fun closeAll() {
        closeTranslators()
        activeLanguagePair = null
    }

    private fun closeTranslators() {
        translators.values.forEach(Translator::close)
        translators.clear()
    }
}
