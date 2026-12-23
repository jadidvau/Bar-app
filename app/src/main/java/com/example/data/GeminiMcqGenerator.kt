package com.example.data

import com.example.model.AppLanguage
import com.example.model.DifficultyLevel
import com.example.model.McqQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

sealed class AiGenResult {
    data class Success(val questions: List<McqQuestion>) : AiGenResult()
    data class Error(val message: String, val isMissingKey: Boolean = false) : AiGenResult()
}

object GeminiMcqGenerator {
    private const val MODEL_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    suspend fun generateFreshExamQuestions(
        apiKey: String,
        actIds: Set<String>,
        topicOrSectionFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>
    ): AiGenResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext AiGenResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings to generate unlimited fresh questions.",
                isMissingKey = true
            )
        }
        val safeCount = count.coerceIn(1, 30)
        val actNames = actIds.mapNotNull { id ->
            ActsRegistry.findById(id)?.let { "${it.id} (${it.nameEn})" }
        }.joinToString(", ")

        val avoidBlock = if (avoidSummaries.isNotEmpty()) {
            val sample = avoidSummaries.take(80).joinToString("\n- ")
            "\n\nCRITICAL — DO NOT repeat or paraphrase any of these previously asked questions/sections:\n- $sample"
        } else ""

        val focusLine = if (topicOrSectionFocus.isNotBlank()) {
            "Focus strictly on these topics/sections: $topicOrSectionFocus."
        } else {
            "Cover diverse, lesser-tested sections, Orders, Rules, Articles, exceptions, punishments, limitation periods, and classic illustrations."
        }

        val prompt = """
You are a senior Bangladeshi Bar Council Enrolment Exam examiner.
Generate exactly $safeCount BRAND-NEW, high-yield, legally accurate multiple-choice questions strictly grounded in the **Bangladeshi Bare Acts** (including Bangladesh amendments: Penal Code s.82 age 9 & s.57 life=30 yrs, Civil Courts Amendment 2021, CPC s.89A mediation / s.115 revision / O.VIII R.1 30-60 working days / O.IX R.9A, CrPC judicial-executive separation & s.167(5) 120 days, Evidence Amendment 2022 deleting s.155(4), SRA s.21A registered written sale contract, Limitation Act Art.113 1 year, Bar Council Order P.O. 46 of 1972).

Target Act(s): $actNames
Difficulty: ${difficulty.name}
Primary user language emphasis: ${if (language == AppLanguage.BN) "Bangla (with accurate English version too)" else "English (with accurate Bangla version too)"}
$focusLine
$avoidBlock

Return a JSON array of exactly $safeCount objects. Every object MUST include:
- actId: exact matching ID from [$actNames]
- topicEn, topicBn
- questionEn, questionBn (clear, unambiguous legal MCQ)
- optionsEn: array of exactly 4 distinct plausible options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: exact Bangladeshi Act Section/Order/Rule/Article citation
- explanationEn, explanationBn: concise reasoning explaining BOTH why the right option is correct AND why the main distractors are wrong.
""".trimIndent()

        callGeminiStructured(cleanKey, prompt, actIds.firstOrNull() ?: "cpc_1908")
    }

    suspend fun generateFromBareActText(
        apiKey: String,
        targetActId: String,
        bareActExcerpt: String,
        count: Int,
        difficulty: DifficultyLevel,
        avoidSummaries: List<String>
    ): AiGenResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext AiGenResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings first.",
                isMissingKey = true
            )
        }
        val actName = ActsRegistry.findById(targetActId)?.nameEn ?: targetActId
        val safeCount = count.coerceIn(1, 25)
        val trimmedText = bareActExcerpt.trim().take(18000)
        if (trimmedText.length < 25) {
            return@withContext AiGenResult.Error("Please upload a Bare Act PDF or paste at least a short section text first.")
        }
        val avoidLine = if (avoidSummaries.isNotEmpty()) {
            "\nAvoid repeating these existing items:\n- " + avoidSummaries.take(50).joinToString("\n- ")
        } else ""

        val prompt = """
You are a senior Bangladeshi Bar Council Enrolment Exam question setter.
Read the following Bare Act text excerpt from "$actName" and generate exactly $safeCount fresh, accurate, non-duplicate MCQs directly from the text.
Difficulty: ${difficulty.name}
$avoidLine

BARE ACT EXCERPT:
\"\"\"
$trimmedText
\"\"\"

Return a JSON array of exactly $safeCount objects, each with:
- actId: "$targetActId"
- topicEn, topicBn
- questionEn, questionBn
- optionsEn: array of exactly 4 options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: exact Section/Order/Rule/Article from the text
- explanationEn, explanationBn: clear legal reasoning explaining why the correct answer is right and why key distractors are wrong.
""".trimIndent()

        callGeminiStructured(cleanKey, prompt, targetActId)
    }

    private fun callGeminiStructured(
        apiKey: String,
        prompt: String,
        fallbackActId: String
    ): AiGenResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("$MODEL_ENDPOINT?key=$apiKey")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20000
                readTimeout = 60000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            val itemSchema = JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("actId", JSONObject().put("type", "STRING"))
                    put("topicEn", JSONObject().put("type", "STRING"))
                    put("topicBn", JSONObject().put("type", "STRING"))
                    put("questionEn", JSONObject().put("type", "STRING"))
                    put("questionBn", JSONObject().put("type", "STRING"))
                    put("optionsEn", JSONObject().put("type", "ARRAY").put("items", JSONObject().put("type", "STRING")))
                    put("optionsBn", JSONObject().put("type", "ARRAY").put("items", JSONObject().put("type", "STRING")))
                    put("correctIndex", JSONObject().put("type", "INTEGER"))
                    put("reference", JSONObject().put("type", "STRING"))
                    put("explanationEn", JSONObject().put("type", "STRING"))
                    put("explanationBn", JSONObject().put("type", "STRING"))
                })
                put(
                    "required",
                    JSONArray(
                        listOf(
                            "questionEn", "questionBn", "optionsEn", "optionsBn",
                            "correctIndex", "reference", "explanationEn", "explanationBn"
                        )
                    )
                )
            }

            val body = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                ))
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("responseMimeType", "application/json")
                    put("responseSchema", JSONObject().apply {
                        put("type", "ARRAY")
                        put("items", itemSchema)
                    })
                })
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val rawResp = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (code !in 200..299) {
                val errMsg = runCatching {
                    JSONObject(rawResp).getJSONObject("error").getString("message")
                }.getOrDefault("Gemini API error (HTTP $code)")
                return AiGenResult.Error(errMsg)
            }

            val root = JSONObject(rawResp)
            val text = root.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()

            val arr = parseJsonArrayLenient(text)
            val validActIds = ActsRegistry.allActs.map { it.id }.toSet()
            val out = mutableListOf<McqQuestion>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val optsEn = jsonArrayToList(o.optJSONArray("optionsEn"))
                val optsBn = jsonArrayToList(o.optJSONArray("optionsBn"))
                val qEn = o.optString("questionEn").trim()
                val qBn = o.optString("questionBn", qEn).trim()
                if (qEn.isEmpty() || optsEn.size != 4) continue
                val rawAct = o.optString("actId", fallbackActId).trim()
                val actId = if (rawAct in validActIds) rawAct else fallbackActId
                out.add(
                    McqQuestion(
                        id = "ai_${UUID.randomUUID().toString().take(10)}",
                        actId = actId,
                        topicEn = o.optString("topicEn", "Bare Act AI").ifBlank { "Bare Act AI" },
                        topicBn = o.optString("topicBn", "মূল আইন AI").ifBlank { "মূল আইন AI" },
                        questionEn = qEn,
                        questionBn = qBn,
                        optionsEn = optsEn,
                        optionsBn = if (optsBn.size == 4) optsBn else optsEn,
                        correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                        reference = o.optString("reference", "Bare Act").trim(),
                        explanationEn = o.optString("explanationEn", "").trim(),
                        explanationBn = o.optString("explanationBn", o.optString("explanationEn", "")).trim(),
                        isCustom = true
                    )
                )
            }
            if (out.isEmpty()) {
                AiGenResult.Error("Gemini returned an empty set. Please try again.")
            } else {
                AiGenResult.Success(out)
            }
        } catch (e: Exception) {
            AiGenResult.Error(e.localizedMessage ?: "Network error contacting Gemini API. Check connection and API key.")
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseJsonArrayLenient(raw: String): JSONArray {
        val cleaned = raw
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        return JSONArray(cleaned)
    }

    private fun jsonArrayToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { arr.optString(it, "").trim() }
    }
}
