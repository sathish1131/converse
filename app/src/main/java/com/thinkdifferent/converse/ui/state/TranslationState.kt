package com.thinkdifferent.converse.ui.state

data class TranslationState(
    val isPreparing: Boolean = false,
    val isTranslating: Boolean = false,
    val errorMessage: String? = null
) {
    val isBusy: Boolean
        get() = isPreparing || isTranslating
}
