package com.thinkdifferent.converse.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.thinkdifferent.converse.data.translation.TranslationEngineFactory
import com.thinkdifferent.converse.domain.enum.Language
import com.thinkdifferent.converse.domain.translation.TranslationEngine
import com.thinkdifferent.converse.ui.state.TranslationState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TranslationViewModel(application: Application) : AndroidViewModel(application) {
    private val engine: TranslationEngine = TranslationEngineFactory.create(application)
    private val operationMutex = Mutex()
    private var preparedPair: Set<Language>? = null
    private val _state = MutableStateFlow(TranslationState())
    val state = _state.asStateFlow()

    suspend fun prepare(source: Language, target: Language): Boolean =
        operationMutex.withLock {
            if (source == target) {
                _state.value = TranslationState(
                    errorMessage = "Choose two different languages."
                )
                return@withLock false
            }
            val pair = setOf(source, target)
            if (pair == preparedPair) {
                _state.value = TranslationState()
                return@withLock true
            }

            preparedPair = null
            _state.value = TranslationState(isPreparing = true)
            try {
                engine.prepare(source, target)
                preparedPair = pair
                _state.value = TranslationState()
                true
            } catch (exception: CancellationException) {
                _state.value = TranslationState()
                throw exception
            } catch (exception: Exception) {
                _state.value = TranslationState(
                    errorMessage = exception.localizedMessage
                        ?: "Could not download language models. Check your connection and try again."
                )
                false
            }
        }

    suspend fun translate(
        text: String,
        source: Language,
        target: Language
    ): String? = operationMutex.withLock {
        if (source == target) {
            _state.value = TranslationState(
                errorMessage = "Choose two different languages."
            )
            return@withLock null
        }

        val pair = setOf(source, target)
        try {
            if (pair != preparedPair) {
                preparedPair = null
                _state.value = TranslationState(isPreparing = true)
                engine.prepare(source, target)
                preparedPair = pair
            }
            _state.value = TranslationState(isTranslating = true)
            engine.translate(text, source, target).also {
                _state.value = TranslationState()
            }
        } catch (exception: CancellationException) {
            _state.value = TranslationState()
            throw exception
        } catch (exception: Exception) {
            _state.value = TranslationState(
                errorMessage = exception.localizedMessage
                    ?: "Translation failed. Please try again."
            )
            null
        }
    }

    override fun onCleared() {
        engine.close()
        super.onCleared()
    }
}
