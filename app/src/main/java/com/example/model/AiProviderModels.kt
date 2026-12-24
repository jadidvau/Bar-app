package com.example.model

enum class AiProvider(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val shortEn: String,
    val defaultModel: String,
    val presetModels: List<String>,
    val keyHint: String
) {
    GEMINI(
        id = "gemini",
        labelEn = "Google Gemini",
        labelBn = "গুগল জেমিনি",
        shortEn = "Gemini",
        defaultModel = "auto",
        presetModels = listOf(
            "auto",
            "gemini-2.5-flash-lite",
            "gemini-2.5-flash",
            "gemini-2.0-flash"
        ),
        keyHint = "AIza..."
    ),
    GROQ(
        id = "groq",
        labelEn = "Groq (Free & Fast)",
        labelBn = "Groq (ফ্রি ও দ্রুত)",
        shortEn = "Groq",
        defaultModel = "llama-3.3-70b-versatile",
        presetModels = listOf(
            "llama-3.3-70b-versatile",
            "llama-3.1-8b-instant",
            "meta-llama/llama-4-scout-17b-16e-instruct",
            "qwen/qwen3-32b"
        ),
        keyHint = "gsk_..."
    ),
    OPENROUTER(
        id = "openrouter",
        labelEn = "OpenRouter (Free Models)",
        labelBn = "OpenRouter (ফ্রি মডেল)",
        shortEn = "OpenRouter",
        defaultModel = "meta-llama/llama-3.3-70b-instruct:free",
        presetModels = listOf(
            "meta-llama/llama-3.3-70b-instruct:free",
            "google/gemma-2-9b-it:free",
            "deepseek/deepseek-r1:free",
            "qwen/qwen-2.5-72b-instruct:free"
        ),
        keyHint = "sk-or-..."
    );

    companion object {
        fun fromId(raw: String?): AiProvider =
            entries.firstOrNull { it.id.equals(raw?.trim(), ignoreCase = true) } ?: GEMINI
    }
}

data class AiProviderConfig(
    val activeProvider: AiProvider = AiProvider.GEMINI,
    val geminiApiKey: String = "",
    val geminiModel: String = AiProvider.GEMINI.defaultModel,
    val groqApiKey: String = "",
    val groqModel: String = AiProvider.GROQ.defaultModel,
    val openRouterApiKey: String = "",
    val openRouterModel: String = AiProvider.OPENROUTER.defaultModel,
    val discoveredGeminiModels: List<String> = emptyList(),
    val discoveredGeminiAtMillis: Long = 0L,
    val discoveredGeminiKeyHash: String = ""
) {
    fun keyFor(provider: AiProvider): String = when (provider) {
        AiProvider.GEMINI -> geminiApiKey.trim()
        AiProvider.GROQ -> groqApiKey.trim()
        AiProvider.OPENROUTER -> openRouterApiKey.trim()
    }

    fun modelFor(provider: AiProvider): String = when (provider) {
        AiProvider.GEMINI -> geminiModel.trim().removePrefix("models/").ifBlank { AiProvider.GEMINI.defaultModel }
        AiProvider.GROQ -> groqModel.trim().ifBlank { AiProvider.GROQ.defaultModel }
        AiProvider.OPENROUTER -> openRouterModel.trim().ifBlank { AiProvider.OPENROUTER.defaultModel }
    }

    val activeKey: String get() = keyFor(activeProvider)
    val activeModel: String get() = modelFor(activeProvider)
    val hasActiveKey: Boolean get() = activeKey.isNotBlank()
    val hasAnyKey: Boolean
        get() = geminiApiKey.isNotBlank() || groqApiKey.isNotBlank() || openRouterApiKey.isNotBlank()

    fun orderedProvidersWithKeys(): List<AiProvider> {
        val all = listOf(activeProvider) + AiProvider.entries.filter { it != activeProvider }
        return all.filter { keyFor(it).isNotBlank() }
    }

    fun activeBadgeLabel(): String {
        val modelText = when {
            activeProvider == AiProvider.GEMINI && (activeModel.equals("auto", true) || activeModel.isBlank()) -> "Auto"
            else -> activeModel.substringAfterLast("/")
        }
        return "${activeProvider.shortEn} • $modelText"
    }
}
