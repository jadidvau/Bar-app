package com.example.data

import com.example.data.bank.BankRegistry
import com.example.data.police_si.PoliceSiRegistry
import com.example.model.AppLanguage
import com.example.model.BankCategory
import com.example.model.CustomJobTrack
import com.example.model.DifficultyLevel
import com.example.model.ExamTrack
import com.example.model.McqQuestion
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
import java.util.UUID

sealed class AiGenResult {
    data class Success(val questions: List<McqQuestion>) : AiGenResult()
    data class Error(val message: String, val isMissingKey: Boolean = false) : AiGenResult()
}

sealed class ExplainResult {
    data class Success(val source: String, val explanation: String) : ExplainResult()
    data class Error(val message: String, val isMissingKey: Boolean = false) : ExplainResult()
}

sealed class ApiKeyTestResult {
    data class Success(val modelUsed: String) : ApiKeyTestResult()
    data class Error(val message: String) : ApiKeyTestResult()
}

private sealed class RawGeminiResponse {
    data class Ok(val text: String, val modelUsed: String) : RawGeminiResponse()
    data class Fail(val message: String, val httpCode: Int = -1) : RawGeminiResponse()
}

object GeminiMcqGenerator {
    const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
    val PRESET_MODELS = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.5-flash",
        "gemini-3.5-pro"
    )

    fun normalizeModelId(raw: String): String {
        val cleaned = raw.trim().removePrefix("models/").trim()
        return cleaned.ifBlank { DEFAULT_MODEL }
    }

    fun buildFallbackChain(selectedModel: String): List<String> =
        listOf(
            normalizeModelId(selectedModel),
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash",
            "gemini-3.5-pro"
        ).distinct()

    private fun buildEndpoint(model: String): String =
        "https://generativelanguage.googleapis.com/v1beta/models/${normalizeModelId(model)}:generateContent"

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

    private suspend fun postWithFallback(
        apiKey: String,
        selectedModel: String,
        bodyJson: String,
        readTimeoutMs: Int,
        onModelSwitch: ((String) -> Unit)? = null
    ): RawGeminiResponse {
        val chain = buildFallbackChain(selectedModel)
        var lastFail = RawGeminiResponse.Fail("Network error contacting Gemini API.")
        for ((idx, candidateModel) in chain.withIndex()) {
            val resp = postSingleModel(apiKey, candidateModel, bodyJson, readTimeoutMs)
            when (resp) {
                is RawGeminiResponse.Ok -> return resp
                is RawGeminiResponse.Fail -> {
                    lastFail = resp
                    val hasNext = idx < chain.lastIndex
                    if (hasNext && isRetryableFallbackError(resp.httpCode, resp.message)) {
                        val nextModel = chain[idx + 1]
                        onModelSwitch?.invoke("Server busy — switching to backup model ($nextModel)...")
                        delay(1200L)
                        continue
                    }
                    return resp
                }
            }
        }
        return lastFail
    }

    private fun postSingleModel(
        apiKey: String,
        model: String,
        bodyJson: String,
        readTimeoutMs: Int
    ): RawGeminiResponse {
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
            } else {
                ""
            }
            if (code !in 200..299) {
                val errMsg = runCatching {
                    JSONObject(rawResp).getJSONObject("error").getString("message")
                }.getOrDefault("Gemini API error (HTTP $code)")
                return RawGeminiResponse.Fail(message = errMsg, httpCode = code)
            }
            val root = JSONObject(rawResp)
            val text = root.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
            RawGeminiResponse.Ok(text = text, modelUsed = model)
        } catch (e: Exception) {
            RawGeminiResponse.Fail(
                message = e.localizedMessage ?: "Network error contacting Gemini API. Check connection and API key.",
                httpCode = -1
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun testApiKey(
        apiKey: String,
        selectedModel: String = DEFAULT_MODEL,
        onModelSwitch: ((String) -> Unit)? = null
    ): ApiKeyTestResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext ApiKeyTestResult.Error("Please enter a Gemini API key first.")
        }
        val body = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "Reply with OK")))
            ))
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", 8)
                put("temperature", 0.0)
            })
        }
        when (val resp = postWithFallback(
            apiKey = cleanKey,
            selectedModel = selectedModel,
            bodyJson = body.toString(),
            readTimeoutMs = 20000,
            onModelSwitch = onModelSwitch
        )) {
            is RawGeminiResponse.Ok -> ApiKeyTestResult.Success(modelUsed = resp.modelUsed)
            is RawGeminiResponse.Fail -> ApiKeyTestResult.Error(resp.message)
        }
    }

    suspend fun generateAutoAddQuestions(
        apiKey: String,
        track: ExamTrack,
        targetIds: Set<String>,
        topicOrSectionFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        bankCategory: String = "",
        customTrack: CustomJobTrack? = null,
        model: String = DEFAULT_MODEL,
        onBatchProgress: ((Int, Int) -> Unit)? = null,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult = withContext(Dispatchers.IO) {
        val resolvedModel = normalizeModelId(model)
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext AiGenResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings to auto-find and add fresh questions.",
                isMissingKey = true
            )
        }
        val clampedTotal = count.coerceIn(5, 50)
        // Chunk large batches (e.g. 50 -> 25 + 25) so Gemini never truncates JSON
        val batchSizes = if (clampedTotal > 25) listOf(25, clampedTotal - 25) else listOf(clampedTotal)
        val collected = mutableListOf<McqQuestion>()
        val dynamicAvoid = avoidSummaries.toMutableList()
        var lastError: AiGenResult.Error? = null

        for ((batchIdx, batchCount) in batchSizes.withIndex()) {
            onBatchProgress?.invoke(collected.size, clampedTotal)
            val res = when (track) {
                ExamTrack.BCS_PRELIM -> generateBcsBatch(
                    cleanKey = cleanKey,
                    model = resolvedModel,
                    subjectIds = targetIds,
                    topicFocus = topicOrSectionFocus,
                    count = batchCount,
                    difficulty = difficulty,
                    language = language,
                    avoidSummaries = dynamicAvoid,
                    onModelSwitch = onModelSwitch
                )
                ExamTrack.BANK_JOB -> generateBankBatch(
                    cleanKey = cleanKey,
                    model = resolvedModel,
                    subjectIds = targetIds,
                    bankCategory = bankCategory,
                    topicFocus = topicOrSectionFocus,
                    count = batchCount,
                    difficulty = difficulty,
                    language = language,
                    avoidSummaries = dynamicAvoid,
                    onModelSwitch = onModelSwitch
                )
                ExamTrack.POLICE_SI -> generatePoliceSiBatch(
                    cleanKey = cleanKey,
                    model = resolvedModel,
                    subjectIds = targetIds,
                    topicFocus = topicOrSectionFocus,
                    count = batchCount,
                    difficulty = difficulty,
                    language = language,
                    avoidSummaries = dynamicAvoid,
                    onModelSwitch = onModelSwitch
                )
                ExamTrack.CUSTOM_JOBS -> generateCustomJobBatch(
                    cleanKey = cleanKey,
                    model = resolvedModel,
                    customTrack = customTrack,
                    subjectIds = targetIds,
                    topicFocus = topicOrSectionFocus,
                    count = batchCount,
                    difficulty = difficulty,
                    language = language,
                    avoidSummaries = dynamicAvoid,
                    onModelSwitch = onModelSwitch
                )
                ExamTrack.BAR_COUNCIL -> generateBarCouncilBatch(
                    cleanKey = cleanKey,
                    model = resolvedModel,
                    actIds = targetIds,
                    topicOrSectionFocus = topicOrSectionFocus,
                    count = batchCount,
                    difficulty = difficulty,
                    language = language,
                    avoidSummaries = dynamicAvoid,
                    onModelSwitch = onModelSwitch
                )
            }

            when (res) {
                is AiGenResult.Success -> {
                    collected.addAll(res.questions)
                    res.questions.forEach { q ->
                        dynamicAvoid.add(0, "${q.reference}: ${q.questionEn.take(80)}")
                    }
                    onBatchProgress?.invoke(collected.size, clampedTotal)
                }
                is AiGenResult.Error -> {
                    lastError = res
                    if (batchIdx == 0 && collected.isEmpty()) {
                        return@withContext res
                    }
                }
            }
        }

        if (collected.isEmpty()) {
            lastError ?: AiGenResult.Error("Gemini returned no valid questions. Please try again.")
        } else {
            AiGenResult.Success(collected)
        }
    }

    suspend fun generateFreshExamQuestions(
        apiKey: String,
        actIds: Set<String>,
        topicOrSectionFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        track: ExamTrack = ExamTrack.BAR_COUNCIL,
        bankCategory: String = "",
        customTrack: CustomJobTrack? = null,
        model: String = DEFAULT_MODEL,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult = generateAutoAddQuestions(
        apiKey = apiKey,
        track = track,
        targetIds = actIds,
        topicOrSectionFocus = topicOrSectionFocus,
        count = count.coerceIn(1, 30),
        difficulty = difficulty,
        language = language,
        avoidSummaries = avoidSummaries,
        bankCategory = bankCategory,
        customTrack = customTrack,
        model = model,
        onModelSwitch = onModelSwitch
    )

    private suspend fun generateBarCouncilBatch(
        cleanKey: String,
        model: String,
        actIds: Set<String>,
        topicOrSectionFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult {
        val validIds = if (actIds.isEmpty()) ActsRegistry.allActs.map { it.id }.toSet() else actIds
        val actNames = validIds.mapNotNull { id ->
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
Generate exactly $count BRAND-NEW, high-yield, legally accurate multiple-choice questions strictly grounded in the **Bangladeshi Bare Acts** (including Bangladesh amendments: Penal Code s.82 age 9 & s.57 life=30 yrs, Civil Courts Amendment 2021, CPC s.89A mediation / s.115 revision / O.VIII R.1 30-60 working days / O.IX R.9A, CrPC judicial-executive separation & s.167(5) 120 days, Evidence Amendment 2022 deleting s.155(4), SRA s.21A registered written sale contract, Limitation Act Art.113 1 year, Bar Council Order P.O. 46 of 1972).

Target Act(s): $actNames
Difficulty: ${difficulty.name}
Primary user language emphasis: ${if (language == AppLanguage.BN) "Bangla (with accurate English version too)" else "English (with accurate Bangla version too)"}
$focusLine
$avoidBlock

Return a JSON array of exactly $count objects. Every object MUST include:
- actId: exact matching ID from [$actNames]
- topicEn, topicBn
- questionEn, questionBn (clear, unambiguous legal MCQ)
- optionsEn: array of exactly 4 distinct plausible options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: exact Bangladeshi Act Section/Order/Rule/Article citation
- explanationEn, explanationBn: concise reasoning explaining BOTH why the right option is correct AND why the main distractors are wrong.
""".trimIndent()

        return callGeminiStructured(
            apiKey = cleanKey,
            model = model,
            prompt = prompt,
            fallbackActId = validIds.firstOrNull() ?: "cpc_1908",
            track = ExamTrack.BAR_COUNCIL,
            onModelSwitch = onModelSwitch
        )
    }

    private suspend fun generateBcsBatch(
        cleanKey: String,
        model: String,
        subjectIds: Set<String>,
        topicFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult {
        val validIds = if (subjectIds.isEmpty()) BcsRegistry.allSubjectIds else subjectIds
        val subjectNames = validIds.mapNotNull { id ->
            BcsRegistry.findById(id)?.let { "${it.id} (${it.nameEn})" }
        }.joinToString(", ")

        val avoidBlock = if (avoidSummaries.isNotEmpty()) {
            val sample = avoidSummaries.take(80).joinToString("\n- ")
            "\n\nCRITICAL — DO NOT repeat or paraphrase any of these existing BCS questions:\n- $sample"
        } else ""

        val focusLine = if (topicFocus.isNotBlank()) {
            "Focus strictly on: $topicFocus."
        } else {
            "Model authentic BPSC BCS Preliminary (10th–50th BCS standard) exam questions spanning high-yield concepts and recent Bangladesh/global affairs."
        }

        val prompt = """
You are a senior Bangladesh Public Service Commission (BPSC) BCS Preliminary exam setter.
Generate exactly $count BRAND-NEW, factually verified, bilingual multiple-choice questions for the **BCS Preliminary Examination (200-mark syllabus)**.

Target Subject(s): $subjectNames
Difficulty: ${difficulty.name}
Language emphasis: ${if (language == AppLanguage.BN) "Bangla primary (with accurate English version)" else "English primary (with accurate Bangla version)"}
$focusLine
$avoidBlock

Return a JSON array of exactly $count objects. Every object MUST include:
- actId: exact matching subject ID from [$subjectNames]
- topicEn, topicBn
- bcsBatch: e.g. "AI Model 2025" or "BCS Pattern"
- questionEn, questionBn (accurate, unambiguous MCQ)
- optionsEn: array of exactly 4 distinct plausible options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: concise source/subject tag (e.g., "45th BCS Preliminary • Constitution")
- explanationEn, explanationBn: clear detailed explanation explaining BOTH why the correct answer is right AND why the main distractors are wrong.
""".trimIndent()

        return callGeminiStructured(
            apiKey = cleanKey,
            model = model,
            prompt = prompt,
            fallbackActId = validIds.firstOrNull() ?: "bcs_bd_affairs",
            track = ExamTrack.BCS_PRELIM,
            onModelSwitch = onModelSwitch
        )
    }

    private suspend fun generateBankBatch(
        cleanKey: String,
        model: String,
        subjectIds: Set<String>,
        bankCategory: String,
        topicFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult {
        val validIds = if (subjectIds.isEmpty()) BankRegistry.allSubjectIds else subjectIds
        val subjectNames = validIds.mapNotNull { id ->
            BankRegistry.findById(id)?.let { "${it.id} (${it.nameEn})" }
        }.joinToString(", ")

        val categoryObj = if (bankCategory.isBlank() || bankCategory == "ALL") null else BankCategory.fromId(bankCategory)
        val categoryLabel = categoryObj?.labelEn
            ?: "Bangladesh Bank (AD/Officer/Cash), Combined Govt Banks (SO/Officer/Cash/IT), State-Owned Banks & Private Commercial Banks"
        val validCategoryIds = BankCategory.entries.joinToString(", ") { it.id }

        val avoidBlock = if (avoidSummaries.isNotEmpty()) {
            val sample = avoidSummaries.take(80).joinToString("\n- ")
            "\n\nCRITICAL — DO NOT repeat or paraphrase any of these existing Bank Job questions:\n- $sample"
        } else ""

        val focusLine = if (topicFocus.isNotBlank()) {
            "Focus strictly on: $topicFocus."
        } else {
            "Create authentic Bankers' Selection Committee (BSC) & Bangladesh Bank recruitment exam style MCQs. For Math/Quantitative Aptitude questions, verify arithmetic carefully and ALWAYS show clear step-by-step calculations in both explanationEn and explanationBn."
        }

        val prompt = """
You are a senior Bangladesh Bank & Bankers' Selection Committee (BSC) recruitment exam setter.
Generate exactly $count BRAND-NEW, factually accurate, high-yield multiple-choice questions for the **Bangladesh Bank Job Examination (100-mark syllabus)**.

Target Bank Category: $categoryLabel
Target Subject(s): $subjectNames
Difficulty: ${difficulty.name}
Language emphasis: ${if (language == AppLanguage.BN) "Bangla primary (keep English grammar/vocabulary items in natural English with Bangla meaning/explanation)" else "English primary (keep Bangla language/grammar items in natural Bangla with English context where helpful)"}
$focusLine
$avoidBlock

Return a JSON array of exactly $count objects. Every object MUST include:
- actId: exact matching subject ID from [$subjectNames]
- bankCategory: one of [$validCategoryIds]${categoryObj?.let { " (prefer ${it.id})" } ?: ""}
- examTag: concise exam label (e.g., "Bangladesh Bank AD Pattern", "Combined Bank SO Pattern", "State Bank Officer Pattern")
- topicEn, topicBn
- questionEn, questionBn (clear, unambiguous Bank Job MCQ; double-check all math answers!)
- optionsEn: array of exactly 4 distinct plausible options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: concise source/syllabus tag (e.g., "Bangladesh Bank AD • Monetary Policy")
- explanationEn, explanationBn: clear detailed explanation explaining why the right answer is correct and why the distractors are wrong (for Math/Analytical, include exact step-by-step calculations).
""".trimIndent()

        return callGeminiStructured(
            apiKey = cleanKey,
            model = model,
            prompt = prompt,
            fallbackActId = validIds.firstOrNull() ?: "bank_gk",
            track = ExamTrack.BANK_JOB,
            defaultBankCategory = categoryObj?.id ?: BankCategory.COMBINED_BANK.id,
            onModelSwitch = onModelSwitch
        )
    }

    private suspend fun generatePoliceSiBatch(
        cleanKey: String,
        model: String,
        subjectIds: Set<String>,
        topicFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult {
        val validIds = if (subjectIds.isEmpty()) PoliceSiRegistry.allSubjectIds else subjectIds
        val subjectNames = validIds.mapNotNull { id ->
            PoliceSiRegistry.findById(id)?.let { "${it.id} (${it.nameEn})" }
        }.joinToString(", ")

        val avoidBlock = if (avoidSummaries.isNotEmpty()) {
            val sample = avoidSummaries.take(80).joinToString("\n- ")
            "\n\nCRITICAL — DO NOT repeat or paraphrase any of these existing Police SI questions:\n- $sample"
        } else ""

        val focusLine = if (topicFocus.isNotBlank()) {
            "Focus strictly on: $topicFocus."
        } else {
            "Model authentic Bangladesh Police Sub-Inspector (SI) recruitment exam topics converted into sharp MCQ format, including Bangla, English, GK & Math, Psychology/IQ/Situational Judgment, and basic Police Law (CrPC, Penal Code, Evidence Act, Police Act 1861, PRB 1943)."
        }

        val prompt = """
You are a senior Bangladesh Police Sub-Inspector (SI) recruitment examiner.
Generate exactly $count BRAND-NEW, factually accurate, bilingual multiple-choice questions for the **Bangladesh Police SI Preparation Track**.

Target Subject(s): $subjectNames
Difficulty: ${difficulty.name}
Language emphasis: ${if (language == AppLanguage.BN) "Bangla primary (with accurate English version)" else "English primary (with accurate Bangla version)"}
$focusLine
$avoidBlock

Return a JSON array of exactly $count objects. Every object MUST include:
- actId: exact matching subject ID from [$subjectNames]
- examTag: "Police SI"
- topicEn, topicBn
- questionEn, questionBn (clear, unambiguous MCQ)
- optionsEn: array of exactly 4 distinct plausible options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: concise citation (e.g., "CrPC 1898, Section 154" or "Police SI • Psychology")
- explanationEn, explanationBn: clear detailed explanation explaining why the right option is correct and why the key distractors are wrong.
""".trimIndent()

        return callGeminiStructured(
            apiKey = cleanKey,
            model = model,
            prompt = prompt,
            fallbackActId = validIds.firstOrNull() ?: "psi_law",
            track = ExamTrack.POLICE_SI,
            onModelSwitch = onModelSwitch
        )
    }

    private suspend fun generateCustomJobBatch(
        cleanKey: String,
        model: String,
        customTrack: CustomJobTrack?,
        subjectIds: Set<String>,
        topicFocus: String,
        count: Int,
        difficulty: DifficultyLevel,
        language: AppLanguage,
        avoidSummaries: List<String>,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult {
        val trackTitle = customTrack?.nameEn ?: "Bangladesh Govt Job Exam"
        val allSubjs = customTrack?.subjects.orEmpty()
        val validIds = if (subjectIds.isEmpty()) allSubjs.map { it.id }.toSet() else subjectIds
        val subjectNames = allSubjs.filter { it.id in validIds }.joinToString(", ") { "${it.id} (${it.nameEn})" }
            .ifBlank { "general (General Syllabus)" }

        val avoidBlock = if (avoidSummaries.isNotEmpty()) {
            val sample = avoidSummaries.take(80).joinToString("\n- ")
            "\n\nCRITICAL — DO NOT repeat or paraphrase any of these existing questions:\n- $sample"
        } else ""

        val focusLine = if (topicFocus.isNotBlank()) "Focus strictly on: $topicFocus."
        else "Cover high-yield exam topics authentic to the Bangladesh **$trackTitle** exam syllabus."

        val prompt = """
You are a senior Bangladesh competitive exam question setter for **$trackTitle**.
Generate exactly $count BRAND-NEW, factually accurate, bilingual multiple-choice questions strictly tailored to **$trackTitle**.

Target Subject(s): $subjectNames
Difficulty: ${difficulty.name}
Language emphasis: ${if (language == AppLanguage.BN) "Bangla primary (with accurate English version)" else "English primary (with accurate Bangla version)"}
$focusLine
$avoidBlock

Return a JSON array of exactly $count objects. Every object MUST include:
- actId: exact matching subject ID from [$subjectNames]
- examTag: "$trackTitle"
- topicEn, topicBn
- questionEn, questionBn (clear, unambiguous MCQ)
- optionsEn: array of exactly 4 distinct plausible options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: concise citation/topic tag
- explanationEn, explanationBn: clear concise explanation.
""".trimIndent()

        return callGeminiStructured(
            apiKey = cleanKey,
            model = model,
            prompt = prompt,
            fallbackActId = validIds.firstOrNull() ?: allSubjs.firstOrNull()?.id ?: "general",
            track = ExamTrack.CUSTOM_JOBS,
            customTrack = customTrack,
            onModelSwitch = onModelSwitch
        )
    }

    suspend fun generateFromBareActText(
        apiKey: String,
        targetActId: String,
        bareActExcerpt: String,
        count: Int,
        difficulty: DifficultyLevel,
        avoidSummaries: List<String>,
        track: ExamTrack = ExamTrack.BAR_COUNCIL,
        bankCategory: String = "",
        customTrack: CustomJobTrack? = null,
        model: String = DEFAULT_MODEL,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext AiGenResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings first.",
                isMissingKey = true
            )
        }
        val isBank = track == ExamTrack.BANK_JOB
        val unitName = BcsRegistry.findUnitAnywhere(targetActId, listOfNotNull(customTrack))?.nameEn ?: targetActId
        val safeCount = count.coerceIn(1, 25)
        val trimmedText = bareActExcerpt.trim().take(18000)
        if (trimmedText.length < 25) {
            return@withContext AiGenResult.Error(
                if (isBank) "Please upload a Bank Job PDF or paste question/study text first."
                else "Please upload a PDF or paste at least a short study text excerpt first."
            )
        }
        val avoidLine = if (avoidSummaries.isNotEmpty()) {
            "\nAvoid repeating these existing items:\n- " + avoidSummaries.take(50).joinToString("\n- ")
        } else ""

        val bankCatId = if (isBank) BankRegistry.classifyCategory(bankCategory) else ""
        val prompt = if (isBank) {
            """
You are a senior Bangladesh Bank & Combined Bank exam question setter.
Read the following Bank Job study/question-bank excerpt for "$unitName" ($bankCatId) and generate exactly $safeCount fresh, accurate, non-duplicate MCQs directly from the text. For math items, include exact step-by-step calculations.
Difficulty: ${difficulty.name}
$avoidLine

EXCERPT:
\"\"\"
$trimmedText
\"\"\"

Return a JSON array of exactly $safeCount objects, each with:
- actId: "$targetActId"
- bankCategory: "$bankCatId"
- examTag: "Bank PDF Import"
- topicEn, topicBn
- questionEn, questionBn
- optionsEn: array of exactly 4 options
- optionsBn: array of exactly 4 matching Bangla options
- correctIndex: integer 0..3
- reference: concise source or topic tag from the text
- explanationEn, explanationBn: clear explanation (step-by-step math calculation where applicable).
""".trimIndent()
        } else {
            """
You are a senior Bangladeshi Bar Council Enrolment Exam question setter.
Read the following Bare Act text excerpt from "$unitName" and generate exactly $safeCount fresh, accurate, non-duplicate MCQs directly from the text.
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
        }

        callGeminiStructured(
            apiKey = cleanKey,
            model = model,
            prompt = prompt,
            fallbackActId = targetActId,
            track = track,
            defaultBankCategory = bankCatId,
            customTrack = customTrack,
            onModelSwitch = onModelSwitch
        )
    }

    private suspend fun callGeminiStructured(
        apiKey: String,
        model: String,
        prompt: String,
        fallbackActId: String,
        track: ExamTrack,
        defaultBankCategory: String = BankCategory.COMBINED_BANK.id,
        customTrack: CustomJobTrack? = null,
        onModelSwitch: ((String) -> Unit)? = null
    ): AiGenResult {
        return try {
            val itemSchema = JSONObject().apply {
                put("type", "OBJECT")
                put("properties", JSONObject().apply {
                    put("actId", JSONObject().put("type", "STRING"))
                    put("topicEn", JSONObject().put("type", "STRING"))
                    put("topicBn", JSONObject().put("type", "STRING"))
                    put("bcsBatch", JSONObject().put("type", "STRING"))
                    put("bankCategory", JSONObject().put("type", "STRING"))
                    put("examTag", JSONObject().put("type", "STRING"))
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

            val text = when (val resp = postWithFallback(
                apiKey = apiKey,
                selectedModel = model,
                bodyJson = body.toString(),
                readTimeoutMs = 70000,
                onModelSwitch = onModelSwitch
            )) {
                is RawGeminiResponse.Ok -> resp.text
                is RawGeminiResponse.Fail -> return AiGenResult.Error(resp.message)
            }

            val arr = parseJsonArrayLenient(text)
            val validIds = when (track) {
                ExamTrack.BCS_PRELIM -> BcsRegistry.allSubjectIds
                ExamTrack.BANK_JOB -> BankRegistry.allSubjectIds
                ExamTrack.POLICE_SI -> PoliceSiRegistry.allSubjectIds
                ExamTrack.CUSTOM_JOBS -> customTrack?.subjects?.map { it.id }?.toSet().orEmpty()
                ExamTrack.BAR_COUNCIL -> ActsRegistry.allActs.map { it.id }.toSet()
            }
            val out = mutableListOf<McqQuestion>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val optsEn = jsonArrayToList(o.optJSONArray("optionsEn"))
                val optsBn = jsonArrayToList(o.optJSONArray("optionsBn"))
                val qEn = o.optString("questionEn").trim()
                val qBn = o.optString("questionBn", qEn).trim()
                if (qEn.isEmpty() || optsEn.size != 4) continue
                val rawAct = o.optString("actId", fallbackActId).trim()
                val actId = when {
                    rawAct in validIds -> rawAct
                    track == ExamTrack.BCS_PRELIM -> BcsRegistry.classifySubject(rawAct, qEn)
                    track == ExamTrack.BANK_JOB -> BankRegistry.classifySubject(rawAct, qEn)
                    track == ExamTrack.POLICE_SI -> PoliceSiRegistry.classifySubject(rawAct, qEn)
                    else -> fallbackActId
                }
                val batchLabel = if (track == ExamTrack.BCS_PRELIM) {
                    o.optString("bcsBatch", "AI BCS Pattern").ifBlank { "AI BCS Pattern" }
                } else ""
                val bankCat = if (track == ExamTrack.BANK_JOB) {
                    val rawCat = o.optString("bankCategory", defaultBankCategory)
                    if (rawCat.isNotBlank()) BankRegistry.classifyCategory(rawCat) else defaultBankCategory
                } else ""
                val examTag = when (track) {
                    ExamTrack.BANK_JOB -> o.optString("examTag", "AI Bank Pattern").ifBlank { "AI Bank Pattern" }
                    ExamTrack.POLICE_SI -> o.optString("examTag", "Police SI").ifBlank { "Police SI" }
                    ExamTrack.CUSTOM_JOBS -> o.optString("examTag", customTrack?.shortEn ?: "Govt Job").ifBlank { customTrack?.shortEn ?: "Govt Job" }
                    else -> ""
                }
                val idPrefix = when (track) {
                    ExamTrack.BCS_PRELIM -> "ai_bcs_"
                    ExamTrack.BANK_JOB -> "ai_bank_"
                    ExamTrack.POLICE_SI -> "ai_psi_"
                    ExamTrack.CUSTOM_JOBS -> "ai_job_"
                    ExamTrack.BAR_COUNCIL -> "ai_"
                }
                val defaultTopicEn = when (track) {
                    ExamTrack.BCS_PRELIM -> "BCS AI"
                    ExamTrack.BANK_JOB -> "Bank Job AI"
                    ExamTrack.POLICE_SI -> "Police SI AI"
                    ExamTrack.CUSTOM_JOBS -> customTrack?.shortEn ?: "Govt Job AI"
                    ExamTrack.BAR_COUNCIL -> "Bare Act AI"
                }
                val defaultTopicBn = when (track) {
                    ExamTrack.BCS_PRELIM -> "বিসিএস AI"
                    ExamTrack.BANK_JOB -> "ব্যাংক জব AI"
                    ExamTrack.POLICE_SI -> "পুলিশ এসআই AI"
                    ExamTrack.CUSTOM_JOBS -> customTrack?.shortBn ?: "চাকরি প্রস্তুতি AI"
                    ExamTrack.BAR_COUNCIL -> "মূল আইন AI"
                }
                val defaultRef = when (track) {
                    ExamTrack.BCS_PRELIM -> "BCS Pattern"
                    ExamTrack.BANK_JOB -> "Bank Job Pattern"
                    ExamTrack.POLICE_SI -> "Police SI Pattern"
                    ExamTrack.CUSTOM_JOBS -> customTrack?.nameEn ?: "Govt Job Pattern"
                    ExamTrack.BAR_COUNCIL -> "Bare Act"
                }
                out.add(
                    McqQuestion(
                        id = "$idPrefix${UUID.randomUUID().toString().take(10)}",
                        actId = actId,
                        topicEn = o.optString("topicEn", defaultTopicEn).ifBlank { defaultTopicEn },
                        topicBn = o.optString("topicBn", defaultTopicBn).ifBlank { defaultTopicBn },
                        questionEn = qEn,
                        questionBn = qBn,
                        optionsEn = optsEn,
                        optionsBn = if (optsBn.size == 4) optsBn else optsEn,
                        correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                        reference = o.optString("reference", defaultRef).trim(),
                        explanationEn = o.optString("explanationEn", "").trim(),
                        explanationBn = o.optString("explanationBn", o.optString("explanationEn", "")).trim(),
                        isCustom = true,
                        track = track,
                        bcsBatch = batchLabel,
                        bankCategory = bankCat,
                        examTag = examTag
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
        }
    }

    suspend fun explainQuestion(
        apiKey: String,
        model: String = DEFAULT_MODEL,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        selectedIndex: Int?,
        existingReference: String,
        subjectName: String,
        respondInBangla: Boolean,
        onModelSwitch: ((String) -> Unit)? = null
    ): ExplainResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext ExplainResult.Error(
                message = "No Gemini API key configured. Add your key in About & Settings to generate explanations.",
                isMissingKey = true
            )
        }
        val optLines = options.mapIndexed { i, opt -> "${'A' + i}. $opt" }.joinToString("\n")
        val correctLetter = ('A' + correctIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0)))
        val correctText = options.getOrElse(correctIndex) { "" }
        val userChoiceNote = if (selectedIndex != null && selectedIndex != correctIndex && selectedIndex in options.indices) {
            val uLetter = 'A' + selectedIndex
            "The student selected WRONG option $uLetter (${options[selectedIndex]}). Explicitly explain why option $uLetter is wrong."
        } else if (selectedIndex == correctIndex) {
            "The student answered correctly. Reinforce why option $correctLetter is right and briefly note why the main distractors are incorrect."
        } else {
            "The student left this question unanswered. Explain clearly why option $correctLetter is right and briefly clarify key distractors."
        }

        val langRule = if (respondInBangla) {
            "CRITICAL LANGUAGE RULE: Write the entire explanation in clear, natural, exam-ready **Bangla**. Keep short statutory citations (e.g., CPC 1908, Section 11) accurate."
        } else {
            "CRITICAL LANGUAGE RULE: Write the entire explanation in clear, crisp, exam-ready **English**."
        }

        val prompt = """
You are an expert Bangladeshi competitive exam tutor (Bar Council, BCS Preliminary, Bank Job, Police SI).
Provide a thorough, concise explanation and accurate short source citation for the following MCQ.

Subject: $subjectName
Existing reference hint: ${existingReference.ifBlank { "None" }}
Question: $questionText
Options:
$optLines
Correct Option: $correctLetter ($correctText)
$userChoiceNote
$langRule

Return ONLY a JSON object with:
- source: concise real factual source citation (e.g., "CPC 1908, Section 11", "Penal Code 1860, s.300", "45th BCS Preliminary • ICT", "Bangladesh Bank AD"). NEVER return filenames like canonical_merged_file or .json.
- explanation: clear 3-5 sentence real conceptual explanation stating WHY the right option is correct (and if a wrong option was chosen, why it is incorrect). Do NOT write generic filler like "Collected from past year archive".
""".trimIndent()

        try {
            val body = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                ))
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.3)
                    put("responseMimeType", "application/json")
                    put("responseSchema", JSONObject().apply {
                        put("type", "OBJECT")
                        put("properties", JSONObject().apply {
                            put("source", JSONObject().put("type", "STRING"))
                            put("explanation", JSONObject().put("type", "STRING"))
                        })
                        put("required", JSONArray(listOf("source", "explanation")))
                    })
                })
            }
            val rawText = when (val resp = postWithFallback(
                apiKey = cleanKey,
                selectedModel = model,
                bodyJson = body.toString(),
                readTimeoutMs = 45000,
                onModelSwitch = onModelSwitch
            )) {
                is RawGeminiResponse.Ok -> resp.text
                is RawGeminiResponse.Fail -> return@withContext ExplainResult.Error(resp.message)
            }
            val text = rawText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val obj = JSONObject(text)
            val source = obj.optString("source", existingReference.ifBlank { subjectName }).trim()
            val explanation = obj.optString("explanation", "").trim()
            if (explanation.isBlank()) {
                ExplainResult.Error("Gemini returned an empty explanation. Please try again.")
            } else {
                ExplainResult.Success(source = source, explanation = explanation)
            }
        } catch (e: Exception) {
            ExplainResult.Error(e.localizedMessage ?: "Network error contacting Gemini API.")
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
