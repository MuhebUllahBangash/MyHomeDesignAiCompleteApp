package com.myhome.aidesign.models

import android.net.Uri

enum class AiMode(val id: String, val displayName: String) {
    ROOM_DESIGN("room", "Room Design AI"),
    HOME_DESIGN("home", "Home Design AI"),
    FLOORING_DESIGN("flooring", "Floor Design AI"),
    WALL_DESIGN("wall", "Wall Design AI");

    companion object {
        fun fromId(id: String?): AiMode =
            entries.firstOrNull { it.id == id } ?: ROOM_DESIGN
    }
}

enum class LimitReason {
    USER_DAILY_LIMIT,
    GLOBAL_QUOTA_EXHAUSTED
}

data class LanguageOption(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val flagEmoji: String
)

data class AiGenerationRequest(
    val mode: AiMode,
    val sourceImageUri: Uri,
    val primaryOption: String,
    val style: String,
    val colorPreference: String,
    val customPrompt: String
)

sealed interface AiGenerationResult {
    data class Success(val generatedImageUri: Uri) : AiGenerationResult
    data class DailyLimitReached(val reason: LimitReason) : AiGenerationResult
    data class NotConfigured(val title: String, val message: String) : AiGenerationResult
    data class Error(val message: String) : AiGenerationResult
}