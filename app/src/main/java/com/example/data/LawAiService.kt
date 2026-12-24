package com.example.data

import com.example.model.AppLanguage
import com.example.model.DifficultyLevel
import com.example.model.ExamTrack
import com.example.model.LawActRef
import com.example.model.LawAiAnswer
import com.example.model.LawCaseRef
import com.example.model.LawGroundingSource
import com.example.model.McqQuestion
import com.example.model.containsBanglaScript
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

sealed class LawAiResult {
    data class Success(val answer: LawAiAnswer) : LawAiResult()
    data class Error(val message: String, val isMissingKey: Boolean = false) : LawAiResult()
}

private sealed class GroundedHttpResponse {
    data class Ok(
        val text: String,
        val modelUsed: String,
        val usedGrounding: Boolean,
        val sources: List<LawGroundingSource>
    ) : GroundedHttpResponse()

    data class Fail(val message: String, val httpCode: Int = -1) : GroundedHttpResponse()
}

object LawAiService {

    private fun buildEndpoint(model: String): String =
        "https://generativelanguage.googleapis.com/v1beta/models/${GeminiMcqGenerator.normalizeModelId(model)}:generateContent"

    private fun isRetryableFallbackError(httpCode: Int, message: String): Boolean {
        if (httpCode == 503 || httpCode == 429 || httpCode == 404) return true
        val lower = message.lowercase()
        return lower.contains("high demand") ||
            lower.contains("overloaded") ||
            lower.contains("temporarily unavailable") ||
            lower.contains("not found") ||
            lower.contains("deprecated") ||
            lower.contains("resource exhausted") ||
            lower.contains("unavailable")
    }

    private fun isGroundingUnsupportedError(httpCode: Int, message: String): Boolean {
        val lower = message.lowercase()
        return httpCode == 400 && (
            lower.contains("google_search") ||
                lower.contains("search") ||
                lower.contains("tool") ||
                lower.contains("grounding") ||
                lower.contains("unsupported") ||
                lower.contains("not enabled") ||
                lower.contains("not supported")
            )
    }

    private fun buildSystemInstruction(respondInBangla: Boolean): String {
        val langRule = if (respondInBangla) {
            "CRITICAL LANGUAGE RULE: Write ALL explanatory text, summaries, case ratios, cross-references, and exam tips strictly in clear, authoritative, natural **Bangla**. Keep Act names/short citations accurate (e.g., দেওয়ানি কার্যবিধি, ১৯০৮ / CPC 1908, Section 11)."
        } else {
            "CRITICAL LANGUAGE RULE: Write ALL explanatory text, summaries, case ratios, cross-references, and exam tips strictly in clear, authoritative, crisp **English**."
        }
        return """
You are "BD Law AI" (বাংলাদেশ আইন সহায়ক), an expert Bangladeshi legal research assistant for Bar Council, BJS (Judicial Service), and law students.

STRICT RULES — ZERO HALLUCINATION POLICY:
1. Focus STRICTLY on **Bangladesh laws** (authoritative sources such as bdlaws.minlaw.gov.bd, the Constitution of the People's Republic of Bangladesh, and reported decisions of the Supreme Court of Bangladesh — Appellate Division & High Court Division). Do NOT cite Indian or UK law unless the user explicitly asks to compare.
2. **NEVER fabricate, guess, or invent fake case citations** (such as DLR, BLD, BLC, ADC volume or page numbers). Only include an exact citation number if you are completely certain it is genuine and verifiable. Otherwise, state the case name and/or settled legal principle clearly and write: "${if (respondInBangla) "সঠিক সাইটেশনের জন্য অফিসিয়াল ল রিপোর্ট / bdlaws.minlaw.gov.bd যাচাই করুন" else "verify exact citation from official law reports / bdlaws.minlaw.gov.bd"}".
3. Explicitly note if any statute or section has been amended, substituted, or repealed where applicable.
4. $langRule
5. Return ONLY a valid JSON object matching this exact structure (no markdown fences, no commentary outside JSON):
{
  "directAnswer": "Concise, accurate legal explanation directly answering the query (3-6 sentences).",
  "relevantActs": [
    { "actName": "Act Name", "year": "1908", "section": "Section 11", "rule": "Brief statutory rule" }
  ],
  "caseLaws": [
    { "caseName": "Case Name", "court": "Appellate Division / High Court Division", "citation": "Verified citation or verify-from-official-reports note", "ratio": "Principle laid down" }
  ],
  "crossReferences": [
    "Connected Act & Section with 1-line link explaining how it relates"
  ],
  "examTip": "High-yield Bar Council / BJS MCQ tip covering traps, limitation periods, punishment, or bailable/cognizable/compoundable status."
}
""".trimIndent()
    }

    private fun buildJsonResponseSchema(): JSONObject = JSONObject().apply {
        put("type", "OBJECT")
        put("properties", JSONObject().apply {
            put("directAnswer", JSONObject().put("type", "STRING"))
            put("relevantActs", JSONObject().apply {
                put("type", "ARRAY")
                put("items", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("actName", JSONObject().put("type", "STRING"))
                        put("year", JSONObject().put("type", "STRING"))
                        put("section", JSONObject().put("type", "STRING"))
                        put("rule", JSONObject().put("type", "STRING"))
                    })
                    put("required", JSONArray(listOf("actName", "section", "rule")))
                })
            })
            put("caseLaws", JSONObject().apply {
                put("type", "ARRAY")
                put("items", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("caseName", JSONObject().put("type", "STRING"))
                        put("court", JSONObject().put("type", "STRING"))
                        put("citation", JSONObject().put("type", "STRING"))
                        put("ratio", JSONObject().put("type", "STRING"))
                    })
                    put("required", JSONArray(listOf("caseName", "ratio")))
                })
            })
            put("crossReferences", JSONObject().apply {
                put("type", "ARRAY")
                put("items", JSONObject().put("type", "STRING"))
            })
            put("examTip", JSONObject().put("type", "STRING"))
        })
        put("required", JSONArray(listOf("directAnswer", "relevantActs", "caseLaws", "crossReferences", "examTip")))
    }

    suspend fun askLegalQuestion(
        apiKey: String,
        selectedModel: String,
        query: String,
        onStatusUpdate: ((String) -> Unit)? = null
    ): LawAiResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        val cleanQuery = query.trim()
        if (cleanKey.isEmpty()) {
            return@withContext LawAiResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings to use BD Law AI.",
                isMissingKey = true
            )
        }
        if (cleanQuery.isEmpty()) {
            return@withContext LawAiResult.Error("Please enter a Bangladeshi law section or legal question.")
        }

        val respondInBangla = cleanQuery.containsBanglaScript()
        val systemText = buildSystemInstruction(respondInBangla)
        val userPrompt = """
User legal query (Bangladesh Law):
$cleanQuery

If Google Search grounding is available, prioritize official Bangladesh law sources such as site:bdlaws.minlaw.gov.bd and Supreme Court of Bangladesh decisions.
Remember: strictly match the query language (${if (respondInBangla) "Bangla" else "English"}), never fabricate DLR/BLD/BLC/ADC citations, and return ONLY the JSON object.
""".trimIndent()

        val groundedBody = JSONObject().apply {
            put("systemInstruction", JSONObject().put(
                "parts", JSONArray().put(JSONObject().put("text", systemText))
            ))
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            ))
            put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.25)
            })
        }.toString()

        val plainBody = JSONObject().apply {
            put("systemInstruction", JSONObject().put(
                "parts", JSONArray().put(JSONObject().put("text", systemText))
            ))
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            ))
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.25)
                put("responseMimeType", "application/json")
                put("responseSchema", buildJsonResponseSchema())
            })
        }.toString()

        val resp = postWithGroundingFallback(
            apiKey = cleanKey,
            selectedModel = selectedModel,
            groundedBodyJson = groundedBody,
            plainBodyJson = plainBody,
            tryGrounding = true,
            readTimeoutMs = 60000,
            onStatusUpdate = onStatusUpdate
        )

        when (resp) {
            is GroundedHttpResponse.Ok -> {
                val parsed = parseStructuredAnswer(
                    rawText = resp.text,
                    isBangla = respondInBangla,
                    modelUsed = resp.modelUsed,
                    usedGrounding = resp.usedGrounding,
                    sources = resp.sources
                )
                if (parsed.directAnswer.isBlank()) {
                    LawAiResult.Error("BD Law AI returned an empty response. Please try again.")
                } else {
                    LawAiResult.Success(parsed)
                }
            }
            is GroundedHttpResponse.Fail -> LawAiResult.Error(resp.message)
        }
    }

    suspend fun translateAnswer(
        apiKey: String,
        selectedModel: String,
        source: LawAiAnswer,
        targetBangla: Boolean,
        onStatusUpdate: ((String) -> Unit)? = null
    ): LawAiResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext LawAiResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings.",
                isMissingKey = true
            )
        }

        val targetLangName = if (targetBangla) "natural, clear legal Bangla" else "crisp, accurate legal English"
        val sourceJson = JSONObject().apply {
            put("directAnswer", source.directAnswer)
            put("relevantActs", JSONArray().apply {
                source.relevantActs.forEach {
                    put(JSONObject().apply {
                        put("actName", it.actName)
                        put("year", it.year)
                        put("section", it.section)
                        put("rule", it.rule)
                    })
                }
            })
            put("caseLaws", JSONArray().apply {
                source.caseLaws.forEach {
                    put(JSONObject().apply {
                        put("caseName", it.caseName)
                        put("court", it.court)
                        put("citation", it.citation)
                        put("ratio", it.ratio)
                    })
                }
            })
            put("crossReferences", JSONArray(source.crossReferences))
            put("examTip", source.examTip)
        }

        val prompt = """
Translate the following structured Bangladesh legal answer JSON accurately into $targetLangName.
Preserve every statutory number, year, case name, and citation strictly as given — DO NOT invent or alter any citation numbers.
Return ONLY valid JSON matching the exact same keys.

SOURCE JSON:
${sourceJson}
""".trimIndent()

        val plainBody = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            ))
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.2)
                put("responseMimeType", "application/json")
                put("responseSchema", buildJsonResponseSchema())
            })
        }.toString()

        when (val resp = postWithGroundingFallback(
            apiKey = cleanKey,
            selectedModel = selectedModel,
            groundedBodyJson = plainBody,
            plainBodyJson = plainBody,
            tryGrounding = false,
            readTimeoutMs = 45000,
            onStatusUpdate = onStatusUpdate
        )) {
            is GroundedHttpResponse.Ok -> {
                val parsed = parseStructuredAnswer(
                    rawText = resp.text,
                    isBangla = targetBangla,
                    modelUsed = resp.modelUsed,
                    usedGrounding = source.usedGrounding,
                    sources = source.groundingSources
                )
                if (parsed.directAnswer.isBlank()) {
                    LawAiResult.Error("Translation returned empty text. Please try again.")
                } else {
                    LawAiResult.Success(parsed)
                }
            }
            is GroundedHttpResponse.Fail -> LawAiResult.Error(resp.message)
        }
    }

    suspend fun generateFiveBarCouncilMcqs(
        apiKey: String,
        selectedModel: String,
        topicQuery: String,
        answerContext: LawAiAnswer,
        language: AppLanguage,
        existingQuestions: List<McqQuestion>,
        onStatusUpdate: ((String) -> Unit)? = null
    ): AiGenResult {
        val guessedActId = inferBarCouncilActId(topicQuery, answerContext)
        val avoid = existingQuestions
            .filter { it.actId == guessedActId }
            .takeLast(30)
            .map { it.questionEn.take(90) }
        val focusSummary = buildString {
            append("Bangladesh Law Topic: ").append(topicQuery.trim())
            if (answerContext.relevantActs.isNotEmpty()) {
                append(" | Key Sections: ")
                append(answerContext.relevantActs.take(4).joinToString(", ") {
                    listOf(it.actName, it.section).filter { s -> s.isNotBlank() }.joinToString(" ")
                })
            }
        }
        return GeminiMcqGenerator.generateAutoAddQuestions(
            apiKey = apiKey,
            track = ExamTrack.BAR_COUNCIL,
            targetIds = setOf(guessedActId),
            topicOrSectionFocus = focusSummary,
            count = 5,
            difficulty = DifficultyLevel.MEDIUM,
            language = language,
            avoidSummaries = avoid,
            model = selectedModel,
            onModelSwitch = onStatusUpdate
        )
    }

    fun inferBarCouncilActId(query: String, answer: LawAiAnswer): String {
        val combined = (
            query + " " + answer.relevantActs.joinToString(" ") { "${it.actName} ${it.section}" }
            ).lowercase()
        return when {
            combined.contains("cpc") || combined.contains("civil procedure") || combined.contains("দেওয়ানি") -> "cpc_1908"
            combined.contains("crpc") || combined.contains("criminal procedure") || combined.contains("ফৌজদারি") -> "crpc_1898"
            combined.contains("penal") || combined.contains("দণ্ডবিধি") || combined.contains("murder") || combined.contains("culpable homicide") -> "penal_1860"
            combined.contains("evidence") || combined.contains("সাক্ষ্য") -> "evidence_1872"
            combined.contains("specific relief") || combined.contains("sra") || combined.contains("সুনির্দিষ্ট") || combined.contains("declaratory") -> "sra_1877"
            combined.contains("limitation") || combined.contains("তামাদি") -> "limitation_1908"
            combined.contains("bar council") || combined.contains("বার কাউন্সিল") || combined.contains("advocate") -> "bar_1972"
            else -> "cpc_1908"
        }
    }

    private suspend fun postWithGroundingFallback(
        apiKey: String,
        selectedModel: String,
        groundedBodyJson: String,
        plainBodyJson: String,
        tryGrounding: Boolean,
        readTimeoutMs: Int,
        onStatusUpdate: ((String) -> Unit)? = null
    ): GroundedHttpResponse {
        val chain = GeminiMcqGenerator.buildFallbackChain(selectedModel)
        var lastFail = GroundedHttpResponse.Fail("Network error contacting Gemini API.")
        for ((idx, candidateModel) in chain.withIndex()) {
            var attempt = if (tryGrounding) {
                postSingleModel(
                    apiKey = apiKey,
                    model = candidateModel,
                    bodyJson = groundedBodyJson,
                    readTimeoutMs = readTimeoutMs,
                    usedGrounding = true
                )
            } else {
                postSingleModel(
                    apiKey = apiKey,
                    model = candidateModel,
                    bodyJson = plainBodyJson,
                    readTimeoutMs = readTimeoutMs,
                    usedGrounding = false
                )
            }

            // Graceful fallback to non-grounded structured JSON on the same model if search tool isn't supported
            if (tryGrounding && attempt is GroundedHttpResponse.Fail &&
                isGroundingUnsupportedError(attempt.httpCode, attempt.message)
            ) {
                onStatusUpdate?.invoke("Search grounding unavailable on $candidateModel — switching to standard legal mode...")
                attempt = postSingleModel(
                    apiKey = apiKey,
                    model = candidateModel,
                    bodyJson = plainBodyJson,
                    readTimeoutMs = readTimeoutMs,
                    usedGrounding = false
                )
            }

            when (attempt) {
                is GroundedHttpResponse.Ok -> return attempt
                is GroundedHttpResponse.Fail -> {
                    lastFail = attempt
                    val hasNext = idx < chain.lastIndex
                    if (hasNext && isRetryableFallbackError(attempt.httpCode, attempt.message)) {
                        val nextModel = chain[idx + 1]
                        onStatusUpdate?.invoke("Server busy — switching to backup model ($nextModel)...")
                        delay(1200L)
                        continue
                    }
                    // If grounding failed with a generic error on the last/only try, attempt plain once
                    if (tryGrounding && !hasNext) {
                        val fallbackPlain = postSingleModel(
                            apiKey = apiKey,
                            model = candidateModel,
                            bodyJson = plainBodyJson,
                            readTimeoutMs = readTimeoutMs,
                            usedGrounding = false
                        )
                        if (fallbackPlain is GroundedHttpResponse.Ok) return fallbackPlain
                    }
                    return attempt
                }
            }
        }
        return lastFail
    }

    private fun postSingleModel(
        apiKey: String,
        model: String,
        bodyJson: String,
        readTimeoutMs: Int,
        usedGrounding: Boolean
    ): GroundedHttpResponse {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("${buildEndpoint(model)}?key=$apiKey")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(bodyJson)
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val rawResp = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else ""
            if (code !in 200..299) {
                val errMsg = runCatching {
                    JSONObject(rawResp).getJSONObject("error").getString("message")
                }.getOrDefault("Gemini API error (HTTP $code)")
                return GroundedHttpResponse.Fail(message = errMsg, httpCode = code)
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
            val seenUrls = mutableSetOf<String>()
            val meta = candidate.optJSONObject("groundingMetadata")
            val chunks = meta?.optJSONArray("groundingChunks")
            if (chunks != null) {
                for (i in 0 until chunks.length()) {
                    val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                    val uri = web.optString("uri", "").trim()
                    if (uri.isNotBlank() && uri.startsWith("http") && seenUrls.add(uri)) {
                        val title = web.optString("title", "").trim().ifBlank {
                            uri.removePrefix("https://").removePrefix("http://").substringBefore("/")
                        }
                        sources.add(LawGroundingSource(title = title, url = uri))
                    }
                }
            }

            GroundedHttpResponse.Ok(
                text = textBuilder.toString().trim(),
                modelUsed = model,
                usedGrounding = usedGrounding && sources.isNotEmpty(),
                sources = sources
            )
        } catch (e: Exception) {
            GroundedHttpResponse.Fail(
                message = e.localizedMessage ?: "Network error contacting Gemini API. Check connection and API key.",
                httpCode = -1
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseStructuredAnswer(
        rawText: String,
        isBangla: Boolean,
        modelUsed: String,
        usedGrounding: Boolean,
        sources: List<LawGroundingSource>
    ): LawAiAnswer {
        val cleaned = rawText
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val jsonStr = extractFirstJsonObject(cleaned)
        return runCatching {
            val obj = JSONObject(jsonStr)
            val acts = mutableListOf<LawActRef>()
            val actsArr = obj.optJSONArray("relevantActs") ?: JSONArray()
            for (i in 0 until actsArr.length()) {
                val a = actsArr.optJSONObject(i) ?: continue
                val name = a.optString("actName", "").trim()
                val sec = a.optString("section", "").trim()
                val rule = a.optString("rule", "").trim()
                if (name.isNotBlank() || sec.isNotBlank() || rule.isNotBlank()) {
                    acts.add(
                        LawActRef(
                            actName = name,
                            year = a.optString("year", "").trim(),
                            section = sec,
                            rule = rule
                        )
                    )
                }
            }

            val cases = mutableListOf<LawCaseRef>()
            val casesArr = obj.optJSONArray("caseLaws") ?: JSONArray()
            for (i in 0 until casesArr.length()) {
                val c = casesArr.optJSONObject(i) ?: continue
                val cName = c.optString("caseName", "").trim()
                val ratio = c.optString("ratio", "").trim()
                if (cName.isNotBlank() || ratio.isNotBlank()) {
                    cases.add(
                        LawCaseRef(
                            caseName = cName,
                            court = c.optString("court", "").trim(),
                            citation = c.optString("citation", "").trim(),
                            ratio = ratio
                        )
                    )
                }
            }

            val cross = mutableListOf<String>()
            val crossArr = obj.optJSONArray("crossReferences") ?: JSONArray()
            for (i in 0 until crossArr.length()) {
                val item = crossArr.optString(i, "").trim()
                if (item.isNotBlank()) cross.add(item)
            }

            LawAiAnswer(
                directAnswer = obj.optString("directAnswer", "").trim(),
                relevantActs = acts,
                caseLaws = cases,
                crossReferences = cross,
                examTip = obj.optString("examTip", "").trim(),
                groundingSources = sources,
                isBangla = isBangla,
                modelUsed = modelUsed,
                usedGrounding = usedGrounding
            )
        }.getOrElse {
            LawAiAnswer(
                directAnswer = cleaned.replace("```", "").trim(),
                groundingSources = sources,
                isBangla = isBangla,
                modelUsed = modelUsed,
                usedGrounding = usedGrounding
            )
        }
    }

    private fun extractFirstJsonObject(text: String): String {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start >= 0 && end > start) text.substring(start, end + 1) else text
    }
}
