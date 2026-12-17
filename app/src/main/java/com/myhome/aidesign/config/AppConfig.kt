package com.myhome.aidesign.config

import com.myhome.aidesign.BuildConfig

object AppConfig {
    val aiApiBaseUrl: String
        get() = BuildConfig.AI_API_BASE_URL.trim().ifBlank { "https://my-home-ai-api.muheb-playstore.workers.dev" }
    val privacyPolicyUrl: String get() = BuildConfig.PRIVACY_POLICY_URL.trim()
    val termsUrl: String get() = BuildConfig.TERMS_URL.trim()
    val contactEmail: String get() = BuildConfig.CONTACT_EMAIL.trim()
    val playStoreId: String get() = BuildConfig.PLAY_STORE_ID.trim()

    fun isAiEndpointConfigured(): Boolean =
        aiApiBaseUrl.startsWith("https://", ignoreCase = true) ||
            aiApiBaseUrl.startsWith("http://", ignoreCase = true)
}