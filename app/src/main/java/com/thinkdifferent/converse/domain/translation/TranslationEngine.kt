package com.thinkdifferent.converse.domain.translation

import com.thinkdifferent.converse.domain.enum.Language

interface TranslationEngine : AutoCloseable {
    suspend fun prepare(source: Language, target: Language)

    suspend fun translate(text: String, source: Language, target: Language): String
}
