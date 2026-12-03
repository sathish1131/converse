package com.thinkdifferent.converse.domain.enum

enum class Language(
    val displayName: String,
    val code: String
) {
    ENGLISH("English", "en"),
    HINDI("Hindi", "hi"),
    KANNADA("Kannada", "kn"),
    TELUGU("Telugu", "te"),
    TAMIL("Tamil", "ta")
}