package com.thinkdifferent.converse.data.translation

import android.content.Context
import com.thinkdifferent.converse.domain.translation.TranslationEngine

object TranslationEngineFactory {
    fun create(context: Context): TranslationEngine =
        MlKitTranslationEngine(context.applicationContext)
}
