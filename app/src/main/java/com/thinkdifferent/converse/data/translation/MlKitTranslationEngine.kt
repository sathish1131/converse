package com.thinkdifferent.converse.data.translation

import android.content.Context
import com.google.android.gms.tasks.Task
import com.thinkdifferent.converse.domain.enum.Language
import com.thinkdifferent.converse.domain.translation.TranslationEngine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

class MlKitTranslationEngine(context: Context) : TranslationEngine {
    private val translatorFactory = MlKitTranslatorFactory(context)

    override suspend fun prepare(source: Language, target: Language) {
        require(source != target) { "Choose two different languages." }
        translatorFactory.get(source, target).downloadModelIfNeeded().await()
        translatorFactory.get(target, source).downloadModelIfNeeded().await()
    }

    override suspend fun translate(
        text: String,
        source: Language,
        target: Language
    ): String = translatorFactory.get(source, target).translate(text).await()

    override fun close() {
        translatorFactory.closeAll()
    }

    private suspend fun <T> Task<T>.await(): T =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                if (continuation.isActive) {
                    continuation.resume(result)
                }
            }
            addOnFailureListener { exception ->
                if (continuation.isActive) {
                    continuation.resumeWithException(exception)
                }
            }
            addOnCanceledListener {
                continuation.cancel()
            }
        }
}
