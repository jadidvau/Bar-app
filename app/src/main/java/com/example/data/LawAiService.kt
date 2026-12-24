package com.example.data

import com.example.model.AiProvider
import com.example.model.AiProviderConfig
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
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

sealed class LawAiResult {
    data class Success(val answer: LawAiAnswer) : LawAiResult()
    data class Error(val message: String, val isMissingKey: Boolean = false) : LawAiResult()
}

object LawAiService {

    private fun resolveConfig(apiKey: String, selectedModel: String): AiProviderConfig {
        val provided = GeminiMcqGenerator.activeConfigProvider?.invoke()
        if (provided != null && provided.hasAnyKey) return provided
        return AiProviderConfig(
            activeProvider = AiProvider.GEMINI,
            geminiApiKey = apiKey.trim(),
            geminiModel = GeminiMcqGenerator.normalizeModelId(selectedModel)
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
        val cfg = resolveConfig(apiKey, selectedModel)
        val cleanQuery = query.trim()
        if (!cfg.hasAnyKey) {
            return@withContext LawAiResult.Error(
                message = "No AI API key configured. Add a free Gemini, Groq, or OpenRouter key in About & Settings to use BD Law AI.",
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

        when (val resp = AiProviderRouter.generate(
            config = cfg,
            systemPrompt = systemText,
            userPrompt = userPrompt,
            temperature = 0.25,
            maxOutputTokens = 4096,
            expectJson = true,
            jsonSchema = buildJsonResponseSchema(),
            tryGoogleGrounding = true,
            readTimeoutMs = 60000,
            onStatusUpdate = onStatusUpdate
        )) {
            is AiRawResult.Ok -> {
                val parsed = parseStructuredAnswer(
                    rawText = resp.text,
                    isBangla = respondInBangla,
                    modelUsed = "${resp.provider.shortEn} • ${resp.modelUsed}",
                    usedGrounding = resp.usedGrounding,
                    sources = resp.groundingSources
                )
                if (parsed.directAnswer.isBlank()) {
                    LawAiResult.Error("BD Law AI returned an empty response. Please try again.")
                } else {
                    LawAiResult.Success(parsed)
                }
            }
            is AiRawResult.Fail -> LawAiResult.Error(resp.message, isMissingKey = resp.isMissingKey)
        }
    }

    suspend fun translateAnswer(
        apiKey: String,
        selectedModel: String,
        source: LawAiAnswer,
        targetBangla: Boolean,
        onStatusUpdate: ((String) -> Unit)? = null
    ): LawAiResult = withContext(Dispatchers.IO) {
        val cfg = resolveConfig(apiKey, selectedModel)
        if (!cfg.hasAnyKey) {
            return@withContext LawAiResult.Error(
                message = "No AI API key configured. Add a free Gemini, Groq, or OpenRouter key in About & Settings.",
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
$sourceJson
""".trimIndent()

        when (val resp = AiProviderRouter.generate(
            config = cfg,
            systemPrompt = "You are a precise legal translator. Return ONLY a valid JSON object matching the source keys.",
            userPrompt = prompt,
            temperature = 0.2,
            maxOutputTokens = 4096,
            expectJson = true,
            jsonSchema = buildJsonResponseSchema(),
            tryGoogleGrounding = false,
            readTimeoutMs = 45000,
            onStatusUpdate = onStatusUpdate
        )) {
            is AiRawResult.Ok -> {
                val parsed = parseStructuredAnswer(
                    rawText = resp.text,
                    isBangla = targetBangla,
                    modelUsed = "${resp.provider.shortEn} • ${resp.modelUsed}",
                    usedGrounding = source.usedGrounding,
                    sources = source.groundingSources
                )
                if (parsed.directAnswer.isBlank()) {
                    LawAiResult.Error("Translation returned empty text. Please try again.")
                } else {
                    LawAiResult.Success(parsed)
                }
            }
            is AiRawResult.Fail -> LawAiResult.Error(resp.message, isMissingKey = resp.isMissingKey)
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
