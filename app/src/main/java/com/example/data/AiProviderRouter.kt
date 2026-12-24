package com.example.data

import com.example.model.AiProvider
import com.example.model.AiProviderConfig
import com.example.model.LawGroundingSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

sealed class AiRawResult {
    data class Ok(
        val text: String,
        val provider: AiProvider,
        val modelUsed: String,
        val usedGrounding: Boolean = false,
        val groundingSources: List<LawGroundingSource> = emptyList()
    ) : AiRawResult()

    data class Fail(
        val message: String,
        val isMissingKey: Boolean = false
    ) : AiRawResult()
}

data class GeminiDiscoveryResult(
    val models: List<String>,
    val keyHash: String,
    val fetchedAtMillis: Long
)

object AiProviderRouter {
    private const val GROQ_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
    private const val OPENROUTER_ENDPOINT = "https://openrouter.ai/api/v1/chat/completions"
    private const val DISCOVERY_TTL_MS = 24L * 60L * 60L * 1000L

    // Thread-safe cache update callback registered once by PrepViewModel/AppStorage
    @Volatile
    var onGeminiModelsDiscovered: ((GeminiDiscoveryResult) -> Unit)? = null

    fun normalizeModelId(raw: String, provider: AiProvider = AiProvider.GEMINI): String {
        val cleaned = raw.trim().removePrefix("models/").trim()
        return cleaned.ifBlank { provider.defaultModel }
    }

    private fun keyHash(apiKey: String): String =
        apiKey.trim().hashCode().toString(16)

    private fun isRetryableError(httpCode: Int, message: String): Boolean {
        if (httpCode in setOf(503, 429, 404, 500, 502, 504)) return true
        val lower = message.lowercase()
        return lower.contains("high demand") ||
            lower.contains("overloaded") ||
            lower.contains("temporarily unavailable") ||
            lower.contains("not found") ||
            lower.contains("deprecated") ||
            lower.contains("no longer available") ||
            lower.contains("resource exhausted") ||
            lower.contains("rate limit") ||
            lower.contains("unavailable")
    }

    private fun isGroundingUnsupportedError(httpCode: Int, message: String): Boolean {
        val lower = message.lowercase()
        return (httpCode == 400 || httpCode == 403 || httpCode == 404) && (
            lower.contains("google_search") ||
                lower.contains("search") ||
                lower.contains("tool") ||
                lower.contains("grounding") ||
                lower.contains("unsupported") ||
                lower.contains("not enabled") ||
                lower.contains("not supported") ||
                lower.contains("unknown name")
            )
    }

    /**
     * Dynamically fetches available generateContent models from Gemini v1beta ListModels API.
     * Reuses 24h cached results for the same API key unless forceRefresh=true.
     */
    suspend fun discoverGeminiModels(
        apiKey: String,
        cachedModels: List<String> = emptyList(),
        cachedAtMillis: Long = 0L,
        cachedKeyHash: String = "",
        forceRefresh: Boolean = false
    ): List<String> = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) return@withContext emptyList()
        val hash = keyHash(cleanKey)
        val cacheValid = !forceRefresh &&
            cachedModels.isNotEmpty() &&
            cachedKeyHash == hash &&
            (System.currentTimeMillis() - cachedAtMillis) < DISCOVERY_TTL_MS
        if (cacheValid) return@withContext cachedModels

        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$cleanKey")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 15000
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext cachedModels
            }
            val raw = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val arr = JSONObject(raw).optJSONArray("models") ?: JSONArray()
            val live = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
                var supportsGenerate = false
                for (j in 0 until methods.length()) {
                    if (methods.optString(j) == "generateContent") {
                        supportsGenerate = true
                        break
                    }
                }
                if (!supportsGenerate) continue
                val name = obj.optString("name", "").removePrefix("models/").trim()
                if (name.isBlank() || !isTextChatGeminiModel(name)) continue
                live.add(name)
            }
            val sorted = sortGeminiModels(live.distinct())
            if (sorted.isNotEmpty()) {
                onGeminiModelsDiscovered?.invoke(
                    GeminiDiscoveryResult(
                        models = sorted,
                        keyHash = hash,
                        fetchedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            sorted
        } catch (_: Exception) {
            cachedModels
        } finally {
            conn?.disconnect()
        }
    }

    private fun isTextChatGeminiModel(name: String): Boolean {
        val lower = name.lowercase()
        if (!lower.startsWith("gemini")) return false
        val excluded = listOf(
            "embedding", "aqa", "imagen", "veo", "tts", "audio",
            "live", "whisper", "robotics", "computer-use", "banana"
        )
        return excluded.none { lower.contains(it) }
    }

    private fun sortGeminiModels(models: List<String>): List<String> {
        return models.sortedWith(compareBy<String>(
            // Prefer non-experimental stable releases first
            { m ->
                val l = m.lowercase()
                when {
                    l.contains("exp") || l.contains("preview") -> 1
                    else -> 0
                }
            },
            // Prefer flash-lite -> flash -> pro -> other
            { m ->
                val l = m.lowercase()
                when {
                    l.contains("flash-lite") -> 0
                    l.contains("flash") -> 1
                    l.contains("pro") -> 2
                    else -> 3
                }
            },
            // Prefer higher major/minor version descending
            { m ->
                val match = Regex("""gemini-(\d+)(?:\.(\d+))?""").find(m.lowercase())
                val major = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                val minor = match?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
                -(major * 100 + minor)
            },
            { it }
        ))
    }

    private fun buildLiveGeminiChain(selectedModel: String, liveModels: List<String>): List<String> {
        val cleanSelected = selectedModel.trim().removePrefix("models/")
        val out = mutableListOf<String>()
        if (cleanSelected.isNotBlank() && !cleanSelected.equals("auto", ignoreCase = true)) {
            // Only prioritize selectedModel if it exists in the live list (or if discovery failed completely)
            if (liveModels.isEmpty() || liveModels.any { it.equals(cleanSelected, ignoreCase = true) }) {
                out.add(cleanSelected)
            }
        }
        out.addAll(liveModels)
        if (out.isEmpty()) {
            // Ultra-safe last-resort defaults only if ListModels itself was unreachable offline
            out.addAll(listOf("gemini-2.5-flash-lite", "gemini-2.5-flash", "gemini-2.0-flash"))
        }
        return out.distinct().take(6)
    }

    /**
     * Unified generation call across active provider with dynamic Gemini ListModels auto-discovery,
     * optional Google Search grounding (with automatic no-tool retry), and automatic cross-provider failover.
     */
    suspend fun generate(
        config: AiProviderConfig,
        systemPrompt: String? = null,
        userPrompt: String,
        temperature: Double = 0.4,
        maxOutputTokens: Int = 4096,
        expectJson: Boolean = false,
        jsonSchema: JSONObject? = null,
        tryGoogleGrounding: Boolean = false,
        readTimeoutMs: Int = 60000,
        onStatusUpdate: ((String) -> Unit)? = null
    ): AiRawResult = withContext(Dispatchers.IO) {
        val providers = config.orderedProvidersWithKeys()
        if (providers.isEmpty()) {
            return@withContext AiRawResult.Fail(
                message = "No AI API key configured. Add a free Gemini, Groq, or OpenRouter key in About & Settings.",
                isMissingKey = true
            )
        }

        val failures = mutableListOf<String>()
        for ((pIdx, provider) in providers.withIndex()) {
            if (pIdx > 0) {
                onStatusUpdate?.invoke("Switching backup provider to ${provider.shortEn}...")
            }
            val result = when (provider) {
                AiProvider.GEMINI -> callGeminiWithDiscovery(
                    config = config,
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    temperature = temperature,
                    maxOutputTokens = maxOutputTokens,
                    expectJson = expectJson,
                    jsonSchema = jsonSchema,
                    tryGoogleGrounding = tryGoogleGrounding,
                    readTimeoutMs = readTimeoutMs,
                    onStatusUpdate = onStatusUpdate
                )
                AiProvider.GROQ -> callOpenAiCompatible(
                    provider = AiProvider.GROQ,
                    endpoint = GROQ_ENDPOINT,
                    apiKey = config.groqApiKey.trim(),
                    model = config.modelFor(AiProvider.GROQ),
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    temperature = temperature,
                    maxTokens = maxOutputTokens,
                    expectJson = expectJson,
                    readTimeoutMs = readTimeoutMs,
                    onStatusUpdate = onStatusUpdate
                )
                AiProvider.OPENROUTER -> callOpenAiCompatible(
                    provider = AiProvider.OPENROUTER,
                    endpoint = OPENROUTER_ENDPOINT,
                    apiKey = config.openRouterApiKey.trim(),
                    model = config.modelFor(AiProvider.OPENROUTER),
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                    temperature = temperature,
                    maxTokens = maxOutputTokens,
                    expectJson = expectJson,
                    readTimeoutMs = readTimeoutMs,
                    onStatusUpdate = onStatusUpdate
                )
            }
            when (result) {
                is AiRawResult.Ok -> return@withContext result
                is AiRawResult.Fail -> failures.add("${provider.shortEn}: ${result.message}")
            }
        }
        AiRawResult.Fail(failures.joinToString(" | ").ifBlank { "All configured AI providers failed. Please try again." })
    }

    /**
     * Tests connectivity for a specific provider (and optional unsaved draft key/model).
     */
    suspend fun testConnection(
        provider: AiProvider,
        apiKey: String,
        model: String,
        cachedGeminiModels: List<String> = emptyList(),
        cachedGeminiAtMillis: Long = 0L,
        cachedGeminiKeyHash: String = "",
        onStatusUpdate: ((String) -> Unit)? = null
    ): AiRawResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext AiRawResult.Fail("Please enter a ${provider.shortEn} API key first.", isMissingKey = true)
        }
        val testCfg = when (provider) {
            AiProvider.GEMINI -> {
                onStatusUpdate?.invoke("Discovering live Gemini models...")
                val live = discoverGeminiModels(
                    apiKey = cleanKey,
                    cachedModels = cachedGeminiModels,
                    cachedAtMillis = cachedGeminiAtMillis,
                    cachedKeyHash = cachedGeminiKeyHash,
                    forceRefresh = true
                )
                AiProviderConfig(
                    activeProvider = AiProvider.GEMINI,
                    geminiApiKey = cleanKey,
                    geminiModel = model.ifBlank { "auto" },
                    discoveredGeminiModels = live,
                    discoveredGeminiAtMillis = System.currentTimeMillis(),
                    discoveredGeminiKeyHash = keyHash(cleanKey)
                )
            }
            AiProvider.GROQ -> AiProviderConfig(
                activeProvider = AiProvider.GROQ,
                groqApiKey = cleanKey,
                groqModel = model.ifBlank { AiProvider.GROQ.defaultModel }
            )
            AiProvider.OPENROUTER -> AiProviderConfig(
                activeProvider = AiProvider.OPENROUTER,
                openRouterApiKey = cleanKey,
                openRouterModel = model.ifBlank { AiProvider.OPENROUTER.defaultModel }
            )
        }
        // Test ONLY the requested provider (no silent cross-provider fallback during Test Connection)
        when (provider) {
            AiProvider.GEMINI -> callGeminiWithDiscovery(
                config = testCfg,
                systemPrompt = null,
                userPrompt = "Reply with OK",
                temperature = 0.0,
                maxOutputTokens = 16,
                expectJson = false,
                jsonSchema = null,
                tryGoogleGrounding = false,
                readTimeoutMs = 20000,
                onStatusUpdate = onStatusUpdate
            )
            AiProvider.GROQ -> callOpenAiCompatible(
                provider = AiProvider.GROQ,
                endpoint = GROQ_ENDPOINT,
                apiKey = cleanKey,
                model = testCfg.modelFor(AiProvider.GROQ),
                systemPrompt = null,
                userPrompt = "Reply with OK",
                temperature = 0.0,
                maxTokens = 16,
                expectJson = false,
                readTimeoutMs = 20000,
                onStatusUpdate = onStatusUpdate
            )
            AiProvider.OPENROUTER -> callOpenAiCompatible(
                provider = AiProvider.OPENROUTER,
                endpoint = OPENROUTER_ENDPOINT,
                apiKey = cleanKey,
                model = testCfg.modelFor(AiProvider.OPENROUTER),
                systemPrompt = null,
                userPrompt = "Reply with OK",
                temperature = 0.0,
                maxTokens = 16,
                expectJson = false,
                readTimeoutMs = 25000,
                onStatusUpdate = onStatusUpdate
            )
        }
    }

    private suspend fun callGeminiWithDiscovery(
        config: AiProviderConfig,
        systemPrompt: String?,
        userPrompt: String,
        temperature: Double,
        maxOutputTokens: Int,
        expectJson: Boolean,
        jsonSchema: JSONObject?,
        tryGoogleGrounding: Boolean,
        readTimeoutMs: Int,
        onStatusUpdate: ((String) -> Unit)?
    ): AiRawResult {
        val cleanKey = config.geminiApiKey.trim()
        val liveModels = discoverGeminiModels(
            apiKey = cleanKey,
            cachedModels = config.discoveredGeminiModels,
            cachedAtMillis = config.discoveredGeminiAtMillis,
            cachedKeyHash = config.discoveredGeminiKeyHash,
            forceRefresh = false
        )
        val candidates = buildLiveGeminiChain(config.geminiModel, liveModels)
        var lastError = "Unable to reach Google Gemini API."

        val plainBody = JSONObject().apply {
            if (!systemPrompt.isNullOrBlank()) {
                put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            }
            put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))))
            put("generationConfig", JSONObject().apply {
                put("temperature", temperature)
                put("maxOutputTokens", maxOutputTokens)
                if (expectJson) {
                    put("responseMimeType", "application/json")
                    if (jsonSchema != null) put("responseSchema", jsonSchema)
                }
            })
        }.toString()

        val groundedBody = if (tryGoogleGrounding) {
            JSONObject().apply {
                if (!systemPrompt.isNullOrBlank()) {
                    put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
                }
                put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))))
                put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
                put("generationConfig", JSONObject().apply {
                    put("temperature", temperature)
                    put("maxOutputTokens", maxOutputTokens)
                })
            }.toString()
        } else plainBody

        for ((idx, model) in candidates.withIndex()) {
            var res = postGeminiSingle(cleanKey, model, if (tryGoogleGrounding) groundedBody else plainBody, readTimeoutMs, tryGoogleGrounding)
            // Always retry same model WITHOUT google_search tool if grounding failed/unsupported
            if (tryGoogleGrounding && res is HttpCallResult.Fail &&
                (isGroundingUnsupportedError(res.code, res.message) || res.code == 400)
            ) {
                onStatusUpdate?.invoke("Search grounding unavailable on $model — answering directly...")
                res = postGeminiSingle(cleanKey, model, plainBody, readTimeoutMs, usedGrounding = false)
            }
            when (res) {
                is HttpCallResult.Ok -> return AiRawResult.Ok(
                    text = res.text,
                    provider = AiProvider.GEMINI,
                    modelUsed = model,
                    usedGrounding = res.usedGrounding && res.sources.isNotEmpty(),
                    groundingSources = res.sources
                )
                is HttpCallResult.Fail -> {
                    lastError = res.message
                    val hasNext = idx < candidates.lastIndex
                    if (hasNext && isRetryableError(res.code, res.message)) {
                        onStatusUpdate?.invoke("Gemini busy ($model) — trying ${candidates[idx + 1]}...")
                        delay(900L)
                        continue
                    }
                    // If grounding failed with an unexpected error on the final model, try plain once
                    if (tryGoogleGrounding && !hasNext) {
                        val plainRetry = postGeminiSingle(cleanKey, model, plainBody, readTimeoutMs, usedGrounding = false)
                        if (plainRetry is HttpCallResult.Ok) {
                            return AiRawResult.Ok(
                                text = plainRetry.text,
                                provider = AiProvider.GEMINI,
                                modelUsed = model,
                                usedGrounding = false
                            )
                        }
                    }
                    return AiRawResult.Fail(res.message)
                }
            }
        }
        return AiRawResult.Fail(lastError)
    }

    private fun postGeminiSingle(
        apiKey: String,
        model: String,
        bodyJson: String,
        readTimeoutMs: Int,
        usedGrounding: Boolean
    ): HttpCallResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/${model.removePrefix("models/")}:generateContent?key=$apiKey")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(bodyJson)
                it.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val rawResp = if (stream != null) BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() } else ""
            if (code !in 200..299) {
                val msg = runCatching {
                    JSONObject(rawResp).getJSONObject("error").getString("message")
                }.getOrDefault("Gemini API error (HTTP $code)")
                return HttpCallResult.Fail(code, msg)
            }
            val root = JSONObject(rawResp)
            val candidate = root.getJSONArray("candidates").getJSONObject(0)
            val parts = candidate.getJSONObject("content").optJSONArray("parts") ?: JSONArray()
            val textBuilder = StringBuilder()
            for (i in 0 until parts.length()) {
                val t = parts.optJSONObject(i)?.optString("text", "").orEmpty()
                if (t.isNotBlank()) textBuilder.append(t)
            }
            val sources = mutableListOf<LawGroundingSource>()
            val seen = mutableSetOf<String>()
            val chunks = candidate.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
            if (chunks != null) {
                for (i in 0 until chunks.length()) {
                    val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                    val uri = web.optString("uri", "").trim()
                    if (uri.startsWith("http") && seen.add(uri)) {
                        val title = web.optString("title", "").trim().ifBlank {
                            uri.removePrefix("https://").removePrefix("http://").substringBefore("/")
                        }
                        sources.add(LawGroundingSource(title = title, url = uri))
                    }
                }
            }
            HttpCallResult.Ok(textBuilder.toString().trim(), usedGrounding, sources)
        } catch (e: Exception) {
            HttpCallResult.Fail(-1, e.localizedMessage ?: "Network error contacting Gemini API.")
        } finally {
            conn?.disconnect()
        }
    }

    private suspend fun callOpenAiCompatible(
        provider: AiProvider,
        endpoint: String,
        apiKey: String,
        model: String,
        systemPrompt: String?,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        expectJson: Boolean,
        readTimeoutMs: Int,
        onStatusUpdate: ((String) -> Unit)?
    ): AiRawResult {
        val candidates = (listOf(model.trim()) + provider.presetModels)
            .filter { it.isNotBlank() }
            .distinct()
            .take(4)
        var lastError = "Unable to reach ${provider.shortEn} API."

        for ((idx, candidateModel) in candidates.withIndex()) {
            var res = postOpenAiSingle(endpoint, provider, apiKey, candidateModel, systemPrompt, userPrompt, temperature, maxTokens, expectJson, readTimeoutMs)
            // Some free OpenRouter models reject response_format: json_object
            if (expectJson && res is HttpCallResult.Fail && res.code == 400) {
                res = postOpenAiSingle(endpoint, provider, apiKey, candidateModel, systemPrompt, userPrompt, temperature, maxTokens, false, readTimeoutMs)
            }
            when (res) {
                is HttpCallResult.Ok -> return AiRawResult.Ok(
                    text = res.text,
                    provider = provider,
                    modelUsed = candidateModel,
                    usedGrounding = false
                )
                is HttpCallResult.Fail -> {
                    lastError = res.message
                    val hasNext = idx < candidates.lastIndex
                    if (hasNext && isRetryableError(res.code, res.message)) {
                        onStatusUpdate?.invoke("${provider.shortEn} busy — trying ${candidates[idx + 1]}...")
                        delay(800L)
                        continue
                    }
                    return AiRawResult.Fail(res.message)
                }
            }
        }
        return AiRawResult.Fail(lastError)
    }

    private fun postOpenAiSingle(
        endpoint: String,
        provider: AiProvider,
        apiKey: String,
        model: String,
        systemPrompt: String?,
        userPrompt: String,
        temperature: Double,
        maxTokens: Int,
        useJsonObjectFormat: Boolean,
        readTimeoutMs: Int
    ): HttpCallResult {
        var conn: HttpURLConnection? = null
        return try {
            val messages = JSONArray().apply {
                if (!systemPrompt.isNullOrBlank()) {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                }
                put(JSONObject().put("role", "user").put("content", userPrompt))
            }
            val body = JSONObject().apply {
                put("model", model)
                put("messages", messages)
                put("temperature", temperature)
                put("max_tokens", maxTokens)
                if (useJsonObjectFormat) {
                    put("response_format", JSONObject().put("type", "json_object"))
                }
            }.toString()

            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Authorization", "Bearer $apiKey")
                if (provider == AiProvider.OPENROUTER) {
                    setRequestProperty("HTTP-Referer", "https://jadidmollikiub.netlify.app/")
                    setRequestProperty("X-Title", "BD Bar Council & Job Prep")
                }
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(body)
                it.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val rawResp = if (stream != null) BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() } else ""
            if (code !in 200..299) {
                val msg = runCatching {
                    JSONObject(rawResp).getJSONObject("error").getString("message")
                }.getOrDefault("${provider.shortEn} API error (HTTP $code)")
                return HttpCallResult.Fail(code, msg)
            }
            val content = JSONObject(rawResp)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .optString("content", "")
                .trim()
            if (content.isBlank()) {
                return HttpCallResult.Fail(500, "${provider.shortEn} returned an empty response.")
            }
            HttpCallResult.Ok(content, usedGrounding = false, sources = emptyList())
        } catch (e: Exception) {
            HttpCallResult.Fail(-1, e.localizedMessage ?: "Network error contacting ${provider.shortEn} API.")
        } finally {
            conn?.disconnect()
        }
    }

    private sealed class HttpCallResult {
        data class Ok(val text: String, val usedGrounding: Boolean, val sources: List<LawGroundingSource>) : HttpCallResult()
        data class Fail(val code: Int, val message: String) : HttpCallResult()
    }
}
