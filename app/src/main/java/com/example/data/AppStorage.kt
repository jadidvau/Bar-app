package com.example.data

import android.content.Context
import com.example.data.bank.BankRegistry
import com.example.data.police_si.PoliceSiRegistry
import com.example.model.AppLanguage
import com.example.model.AttemptQuestionRecord
import com.example.model.BankCategory
import com.example.model.CustomJobTrack
import com.example.model.DailyGkArticle
import com.example.model.DailyGkCategory
import com.example.model.DailyGkDayArchive
import com.example.model.DailyGkImportance
import com.example.model.DailyGkQuizQuestion
import com.example.model.ExamAttempt
import com.example.model.ExamMode
import com.example.model.ExamTrack
import com.example.model.LawAct
import com.example.model.LawActRef
import com.example.model.LawAiAnswer
import com.example.model.LawAiEntry
import com.example.model.LawCaseRef
import com.example.model.LawGroundingSource
import com.example.model.McqQuestion
import com.example.model.PerformanceMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class AppStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("bar_council_prefs", Context.MODE_PRIVATE)
    private val customQuestionsFile = File(context.filesDir, "custom_questions.json")
    private val examHistoryFile = File(context.filesDir, "exam_history.json")
    private val bcsQuestionsFile = File(context.filesDir, "bcs_questions.json")
    private val bcsHistoryFile = File(context.filesDir, "bcs_history.json")
    private val bcsSeenIdsFile = File(context.filesDir, "bcs_seen_ids.txt")
    private val bcsSeenFpsFile = File(context.filesDir, "bcs_seen_fps.txt")
    private val bankQuestionsFile = File(context.filesDir, "bank_questions.json")
    private val bankHistoryFile = File(context.filesDir, "bank_history.json")
    private val bankSeenIdsFile = File(context.filesDir, "bank_seen_ids.txt")
    private val bankSeenFpsFile = File(context.filesDir, "bank_seen_fps.txt")
    private val policeSiQuestionsFile = File(context.filesDir, "police_si_questions.json")
    private val policeSiHistoryFile = File(context.filesDir, "police_si_history.json")
    private val policeSiSeenIdsFile = File(context.filesDir, "police_si_seen_ids.txt")
    private val policeSiSeenFpsFile = File(context.filesDir, "police_si_seen_fps.txt")
    private val customJobTracksFile = File(context.filesDir, "custom_job_tracks.json")
    private val lawAiHistoryFile = File(context.filesDir, "law_ai_history.json")
    private val dailyGkArchiveFile = File(context.filesDir, "daily_gk_archive.json")
    private val lastPdfTextFile = File(context.filesDir, "last_pdf_text.txt")

    fun loadDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)
    fun saveDarkMode(dark: Boolean) = prefs.edit().putBoolean("dark_mode", dark).apply()

    fun loadLanguage(): AppLanguage {
        val code = prefs.getString("app_language", AppLanguage.EN.code)
        return if (code == AppLanguage.BN.code) AppLanguage.BN else AppLanguage.EN
    }

    fun saveLanguage(lang: AppLanguage) = prefs.edit().putString("app_language", lang.code).apply()

    fun loadSeenQuestions(): Set<String> {
        return prefs.getStringSet("seen_questions", emptySet())?.toSet() ?: emptySet()
    }

    fun saveSeenQuestions(ids: Set<String>) {
        prefs.edit().putStringSet("seen_questions", ids.toSet()).apply()
    }

    fun loadSeenFingerprints(): Set<String> {
        return prefs.getStringSet("seen_fingerprints", emptySet())?.toSet() ?: emptySet()
    }

    fun saveSeenFingerprints(fps: Set<String>) {
        prefs.edit().putStringSet("seen_fingerprints", fps.toSet()).apply()
    }

    // Large-capacity file-backed sets for BCS track (handles 5,000+ entries smoothly)
    fun loadBcsSeenQuestions(): Set<String> = readLinesAsSet(bcsSeenIdsFile)
    fun saveBcsSeenQuestions(ids: Set<String>) = writeSetAsLines(bcsSeenIdsFile, ids)

    fun loadBcsSeenFingerprints(): Set<String> = readLinesAsSet(bcsSeenFpsFile)
    fun saveBcsSeenFingerprints(fps: Set<String>) = writeSetAsLines(bcsSeenFpsFile, fps)

    // Large-capacity file-backed sets for Bank Job track
    fun loadBankSeenQuestions(): Set<String> = readLinesAsSet(bankSeenIdsFile)
    fun saveBankSeenQuestions(ids: Set<String>) = writeSetAsLines(bankSeenIdsFile, ids)

    fun loadBankSeenFingerprints(): Set<String> = readLinesAsSet(bankSeenFpsFile)
    fun saveBankSeenFingerprints(fps: Set<String>) = writeSetAsLines(bankSeenFpsFile, fps)

    // Large-capacity file-backed sets for Police SI track
    fun loadPoliceSiSeenQuestions(): Set<String> = readLinesAsSet(policeSiSeenIdsFile)
    fun savePoliceSiSeenQuestions(ids: Set<String>) = writeSetAsLines(policeSiSeenIdsFile, ids)

    fun loadPoliceSiSeenFingerprints(): Set<String> = readLinesAsSet(policeSiSeenFpsFile)
    fun savePoliceSiSeenFingerprints(fps: Set<String>) = writeSetAsLines(policeSiSeenFpsFile, fps)

    // Per-custom-track isolated persistence under More Jobs Hub
    fun loadActiveCustomJobId(): String = prefs.getString("active_custom_job_id", "bjs_judge") ?: "bjs_judge"
    fun saveActiveCustomJobId(id: String) = prefs.edit().putString("active_custom_job_id", id).apply()

    private fun safeTrackKey(trackId: String): String =
        trackId.replace(Regex("""[^a-zA-Z0-9_-]"""), "_").ifBlank { "custom" }

    fun loadCustomJobSeenQuestions(trackId: String): Set<String> =
        readLinesAsSet(File(context.filesDir, "job_${safeTrackKey(trackId)}_seen_ids.txt"))

    fun saveCustomJobSeenQuestions(trackId: String, ids: Set<String>) =
        writeSetAsLines(File(context.filesDir, "job_${safeTrackKey(trackId)}_seen_ids.txt"), ids)

    fun loadCustomJobSeenFingerprints(trackId: String): Set<String> =
        readLinesAsSet(File(context.filesDir, "job_${safeTrackKey(trackId)}_seen_fps.txt"))

    fun saveCustomJobSeenFingerprints(trackId: String, fps: Set<String>) =
        writeSetAsLines(File(context.filesDir, "job_${safeTrackKey(trackId)}_seen_fps.txt"), fps)

    fun loadBcsLastSyncMillis(): Long = prefs.getLong("bcs_last_sync_millis", 0L)
    fun saveBcsLastSyncMillis(ts: Long) = prefs.edit().putLong("bcs_last_sync_millis", ts).apply()

    fun loadGeminiApiKey(): String = prefs.getString("gemini_api_key", "") ?: ""
    fun saveGeminiApiKey(key: String) = prefs.edit().putString("gemini_api_key", key.trim()).apply()

    fun loadGeminiModel(): String {
        val saved = prefs.getString("gemini_model", GeminiMcqGenerator.DEFAULT_MODEL)
            ?: GeminiMcqGenerator.DEFAULT_MODEL
        return GeminiMcqGenerator.normalizeModelId(saved)
    }

    fun saveGeminiModel(model: String) {
        val normalized = GeminiMcqGenerator.normalizeModelId(model)
        prefs.edit().putString("gemini_model", normalized).apply()
    }

    fun loadAiProvider(): com.example.model.AiProvider =
        com.example.model.AiProvider.fromId(prefs.getString("ai_provider", com.example.model.AiProvider.GEMINI.id))

    fun saveAiProvider(provider: com.example.model.AiProvider) =
        prefs.edit().putString("ai_provider", provider.id).apply()

    fun loadGroqApiKey(): String = prefs.getString("groq_api_key", "") ?: ""
    fun saveGroqApiKey(key: String) = prefs.edit().putString("groq_api_key", key.trim()).apply()

    fun loadGroqModel(): String =
        prefs.getString("groq_model", com.example.model.AiProvider.GROQ.defaultModel)
            ?.trim()?.ifBlank { com.example.model.AiProvider.GROQ.defaultModel }
            ?: com.example.model.AiProvider.GROQ.defaultModel

    fun saveGroqModel(model: String) =
        prefs.edit().putString("groq_model", model.trim().ifBlank { com.example.model.AiProvider.GROQ.defaultModel }).apply()

    fun loadOpenRouterApiKey(): String = prefs.getString("openrouter_api_key", "") ?: ""
    fun saveOpenRouterApiKey(key: String) = prefs.edit().putString("openrouter_api_key", key.trim()).apply()

    fun loadOpenRouterModel(): String =
        prefs.getString("openrouter_model", com.example.model.AiProvider.OPENROUTER.defaultModel)
            ?.trim()?.ifBlank { com.example.model.AiProvider.OPENROUTER.defaultModel }
            ?: com.example.model.AiProvider.OPENROUTER.defaultModel

    fun saveOpenRouterModel(model: String) =
        prefs.edit().putString("openrouter_model", model.trim().ifBlank { com.example.model.AiProvider.OPENROUTER.defaultModel }).apply()

    fun loadDiscoveredGeminiModels(): List<String> = runCatching {
        val raw = prefs.getString("gemini_discovered_models", "") ?: ""
        if (raw.isBlank()) return emptyList()
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotBlank() } }
    }.getOrDefault(emptyList())

    fun loadDiscoveredGeminiAtMillis(): Long = prefs.getLong("gemini_discovered_at_ms", 0L)
    fun loadDiscoveredGeminiKeyHash(): String = prefs.getString("gemini_discovered_key_hash", "") ?: ""

    fun saveDiscoveredGeminiModels(models: List<String>, keyHash: String, fetchedAtMillis: Long) {
        prefs.edit()
            .putString("gemini_discovered_models", JSONArray(models).toString())
            .putString("gemini_discovered_key_hash", keyHash)
            .putLong("gemini_discovered_at_ms", fetchedAtMillis)
            .apply()
    }

    fun loadAiProviderConfig(): com.example.model.AiProviderConfig =
        com.example.model.AiProviderConfig(
            activeProvider = loadAiProvider(),
            geminiApiKey = loadGeminiApiKey(),
            geminiModel = loadGeminiModel(),
            groqApiKey = loadGroqApiKey(),
            groqModel = loadGroqModel(),
            openRouterApiKey = loadOpenRouterApiKey(),
            openRouterModel = loadOpenRouterModel(),
            discoveredGeminiModels = loadDiscoveredGeminiModels(),
            discoveredGeminiAtMillis = loadDiscoveredGeminiAtMillis(),
            discoveredGeminiKeyHash = loadDiscoveredGeminiKeyHash()
        )

    fun loadPerformanceMode(): PerformanceMode =
        PerformanceMode.fromId(prefs.getString("performance_mode", PerformanceMode.AUTO.id))

    fun savePerformanceMode(mode: PerformanceMode) =
        prefs.edit().putString("performance_mode", mode.id).apply()

    fun loadDismissedReleaseTag(): String = prefs.getString("dismissed_release_tag", "") ?: ""
    fun loadDismissedReleasePublishedAt(): String = prefs.getString("dismissed_release_published_at", "") ?: ""
    fun saveDismissedRelease(tag: String, publishedAt: String) {
        prefs.edit()
            .putString("dismissed_release_tag", tag.trim())
            .putString("dismissed_release_published_at", publishedAt.trim())
            .apply()
    }

    fun loadLastPdfText(): String = runCatching {
        if (lastPdfTextFile.exists()) lastPdfTextFile.readText(Charsets.UTF_8) else ""
    }.getOrDefault("")

    fun saveLastPdfText(text: String) {
        runCatching { lastPdfTextFile.writeText(text, Charsets.UTF_8) }
    }

    fun loadCustomQuestions(): List<McqQuestion> = runCatching {
        if (!customQuestionsFile.exists()) return emptyList()
        parseQuestionsJson(customQuestionsFile.readText(Charsets.UTF_8), markCustom = true, defaultTrack = ExamTrack.BAR_COUNCIL)
    }.getOrDefault(emptyList())

    fun saveCustomQuestions(list: List<McqQuestion>) {
        runCatching {
            customQuestionsFile.writeText(exportQuestionsToJson(list), Charsets.UTF_8)
        }
    }

    fun loadBcsQuestions(): List<McqQuestion> = runCatching {
        if (!bcsQuestionsFile.exists()) return emptyList()
        parseQuestionsJson(bcsQuestionsFile.readText(Charsets.UTF_8), markCustom = true, defaultTrack = ExamTrack.BCS_PRELIM)
    }.getOrDefault(emptyList())

    fun saveBcsQuestions(list: List<McqQuestion>) {
        runCatching {
            // Compact JSON without pretty-print indentation for fast reads/writes at 5,000+ items
            bcsQuestionsFile.writeText(exportQuestionsToJson(list, pretty = false), Charsets.UTF_8)
        }
    }

    fun loadBankQuestions(): List<McqQuestion> = runCatching {
        if (!bankQuestionsFile.exists()) return emptyList()
        parseQuestionsJson(bankQuestionsFile.readText(Charsets.UTF_8), markCustom = true, defaultTrack = ExamTrack.BANK_JOB)
    }.getOrDefault(emptyList())

    fun saveBankQuestions(list: List<McqQuestion>) {
        runCatching {
            bankQuestionsFile.writeText(exportQuestionsToJson(list, pretty = false), Charsets.UTF_8)
        }
    }

    fun loadPoliceSiQuestions(): List<McqQuestion> = runCatching {
        if (!policeSiQuestionsFile.exists()) return emptyList()
        parseQuestionsJson(policeSiQuestionsFile.readText(Charsets.UTF_8), markCustom = true, defaultTrack = ExamTrack.POLICE_SI)
    }.getOrDefault(emptyList())

    fun savePoliceSiQuestions(list: List<McqQuestion>) {
        runCatching {
            policeSiQuestionsFile.writeText(exportQuestionsToJson(list, pretty = false), Charsets.UTF_8)
        }
    }

    fun loadCustomJobQuestions(trackId: String, customTrack: CustomJobTrack? = null): List<McqQuestion> = runCatching {
        val file = File(context.filesDir, "job_${safeTrackKey(trackId)}_questions.json")
        if (!file.exists()) return emptyList()
        parseQuestionsJson(
            rawJson = file.readText(Charsets.UTF_8),
            markCustom = true,
            defaultTrack = ExamTrack.CUSTOM_JOBS,
            customTrack = customTrack
        )
    }.getOrDefault(emptyList())

    fun saveCustomJobQuestions(trackId: String, list: List<McqQuestion>) {
        runCatching {
            val file = File(context.filesDir, "job_${safeTrackKey(trackId)}_questions.json")
            file.writeText(exportQuestionsToJson(list, pretty = false), Charsets.UTF_8)
        }
    }

    fun loadCustomJobTracks(): List<CustomJobTrack> = runCatching {
        if (!customJobTracksFile.exists()) return emptyList()
        val arr = JSONArray(customJobTracksFile.readText(Charsets.UTF_8))
        val out = mutableListOf<CustomJobTrack>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val subjArr = o.optJSONArray("subjects") ?: JSONArray()
            val subjects = mutableListOf<LawAct>()
            for (j in 0 until subjArr.length()) {
                val s = subjArr.optJSONObject(j) ?: continue
                subjects.add(
                    LawAct(
                        id = s.getString("id"),
                        shortCode = s.optString("shortCode", s.getString("nameEn").take(10)),
                        nameEn = s.getString("nameEn"),
                        nameBn = s.optString("nameBn", s.getString("nameEn")),
                        year = 0,
                        marksWeight = s.optInt("marksWeight", 20)
                    )
                )
            }
            if (subjects.isEmpty()) continue
            out.add(
                CustomJobTrack(
                    id = o.getString("id"),
                    nameEn = o.getString("nameEn"),
                    nameBn = o.optString("nameBn", o.getString("nameEn")),
                    shortEn = o.optString("shortEn", o.getString("nameEn").take(10)),
                    shortBn = o.optString("shortBn", o.optString("nameBn", o.getString("nameEn")).take(10)),
                    descriptionEn = o.optString("descriptionEn", "Custom Exam Track"),
                    descriptionBn = o.optString("descriptionBn", "কাস্টম পরীক্ষার ট্র্যাক"),
                    subjects = subjects,
                    defaultQuestions = o.optInt("defaultQuestions", 50),
                    defaultTimerMins = o.optInt("defaultTimerMins", 40),
                    negativePenalty = o.optDouble("negativePenalty", 0.25),
                    isTemplate = false
                )
            )
        }
        out
    }.getOrDefault(emptyList())

    fun saveCustomJobTracks(tracks: List<CustomJobTrack>) {
        runCatching {
            val arr = JSONArray()
            tracks.filter { !it.isTemplate }.forEach { t ->
                val o = JSONObject()
                o.put("id", t.id)
                o.put("nameEn", t.nameEn)
                o.put("nameBn", t.nameBn)
                o.put("shortEn", t.shortEn)
                o.put("shortBn", t.shortBn)
                o.put("descriptionEn", t.descriptionEn)
                o.put("descriptionBn", t.descriptionBn)
                o.put("defaultQuestions", t.defaultQuestions)
                o.put("defaultTimerMins", t.defaultTimerMins)
                o.put("negativePenalty", t.negativePenalty)
                val sa = JSONArray()
                t.subjects.forEach { s ->
                    sa.put(JSONObject().apply {
                        put("id", s.id)
                        put("shortCode", s.shortCode)
                        put("nameEn", s.nameEn)
                        put("nameBn", s.nameBn)
                        put("marksWeight", s.marksWeight)
                    })
                }
                o.put("subjects", sa)
                arr.put(o)
            }
            customJobTracksFile.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun deleteCustomJobFiles(trackId: String) {
        val k = safeTrackKey(trackId)
        runCatching { File(context.filesDir, "job_${k}_questions.json").delete() }
        runCatching { File(context.filesDir, "job_${k}_history.json").delete() }
        runCatching { File(context.filesDir, "job_${k}_seen_ids.txt").delete() }
        runCatching { File(context.filesDir, "job_${k}_seen_fps.txt").delete() }
    }

    fun loadHistory(): List<ExamAttempt> = loadHistoryFromFile(examHistoryFile, ExamTrack.BAR_COUNCIL)
    fun saveHistory(history: List<ExamAttempt>) = saveHistoryToFile(examHistoryFile, history)

    fun loadBcsHistory(): List<ExamAttempt> = loadHistoryFromFile(bcsHistoryFile, ExamTrack.BCS_PRELIM)
    fun saveBcsHistory(history: List<ExamAttempt>) = saveHistoryToFile(bcsHistoryFile, history)

    fun loadBankHistory(): List<ExamAttempt> = loadHistoryFromFile(bankHistoryFile, ExamTrack.BANK_JOB)
    fun saveBankHistory(history: List<ExamAttempt>) = saveHistoryToFile(bankHistoryFile, history)

    fun loadPoliceSiHistory(): List<ExamAttempt> = loadHistoryFromFile(policeSiHistoryFile, ExamTrack.POLICE_SI)
    fun savePoliceSiHistory(history: List<ExamAttempt>) = saveHistoryToFile(policeSiHistoryFile, history)

    fun loadCustomJobHistory(trackId: String): List<ExamAttempt> =
        loadHistoryFromFile(File(context.filesDir, "job_${safeTrackKey(trackId)}_history.json"), ExamTrack.CUSTOM_JOBS)

    fun saveCustomJobHistory(trackId: String, history: List<ExamAttempt>) =
        saveHistoryToFile(File(context.filesDir, "job_${safeTrackKey(trackId)}_history.json"), history)

    private fun loadHistoryFromFile(file: File, defaultTrack: ExamTrack): List<ExamAttempt> = runCatching {
        if (!file.exists()) return emptyList()
        val arr = JSONArray(file.readText(Charsets.UTF_8))
        val out = mutableListOf<ExamAttempt>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val recArr = o.optJSONArray("records") ?: JSONArray()
            val records = mutableListOf<AttemptQuestionRecord>()
            for (j in 0 until recArr.length()) {
                val r = recArr.getJSONObject(j)
                records.add(
                    AttemptQuestionRecord(
                        questionId = r.getString("questionId"),
                        actId = r.getString("actId"),
                        topicEn = r.optString("topicEn", "General"),
                        topicBn = r.optString("topicBn", "সাধারণ"),
                        questionEn = r.getString("questionEn"),
                        questionBn = r.optString("questionBn", r.getString("questionEn")),
                        optionsEn = jsonArrayToStrings(r.getJSONArray("optionsEn")),
                        optionsBn = jsonArrayToStrings(r.optJSONArray("optionsBn") ?: r.getJSONArray("optionsEn")),
                        correctIndex = r.getInt("correctIndex"),
                        optionOrder = jsonArrayToInts(r.optJSONArray("optionOrder") ?: JSONArray(listOf(0, 1, 2, 3))),
                        lockedDisplayIndex = if (r.isNull("lockedDisplayIndex")) null else r.getInt("lockedDisplayIndex"),
                        reference = r.optString("reference", ""),
                        explanationEn = r.optString("explanationEn", ""),
                        explanationBn = r.optString("explanationBn", r.optString("explanationEn", "")),
                        sourceLabel = r.optString("sourceLabel", r.optString("reference", ""))
                    )
                )
            }
            val track = runCatching {
                ExamTrack.valueOf(o.optString("track", defaultTrack.name))
            }.getOrDefault(defaultTrack)
            out.add(
                ExamAttempt(
                    id = o.getString("id"),
                    timestampMillis = o.getLong("timestampMillis"),
                    titleEn = o.getString("titleEn"),
                    titleBn = o.optString("titleBn", o.getString("titleEn")),
                    mode = runCatching { ExamMode.valueOf(o.optString("mode", "FULL_ACT")) }.getOrDefault(ExamMode.FULL_ACT),
                    totalQuestions = o.getInt("totalQuestions"),
                    correctCount = o.getInt("correctCount"),
                    wrongCount = o.getInt("wrongCount"),
                    unansweredCount = o.getInt("unansweredCount"),
                    negativeMarkingEnabled = o.optBoolean("negativeMarkingEnabled", false),
                    negativeMarksDeducted = o.optDouble("negativeMarksDeducted", 0.0),
                    finalScore = o.getDouble("finalScore"),
                    percentage = o.getDouble("percentage"),
                    passed = o.getBoolean("passed"),
                    timeTakenSeconds = o.optInt("timeTakenSeconds", 0),
                    records = records,
                    isRetakeWrongOnly = o.optBoolean("isRetakeWrongOnly", false),
                    track = track,
                    negativePenaltyPerWrong = o.optDouble("negativePenaltyPerWrong", track.defaultNegativePenalty)
                )
            )
        }
        out.sortedByDescending { it.timestampMillis }
    }.getOrDefault(emptyList())

    private fun saveHistoryToFile(file: File, history: List<ExamAttempt>) {
        runCatching {
            val arr = JSONArray()
            history.forEach { attempt ->
                val o = JSONObject()
                o.put("id", attempt.id)
                o.put("timestampMillis", attempt.timestampMillis)
                o.put("titleEn", attempt.titleEn)
                o.put("titleBn", attempt.titleBn)
                o.put("mode", attempt.mode.name)
                o.put("totalQuestions", attempt.totalQuestions)
                o.put("correctCount", attempt.correctCount)
                o.put("wrongCount", attempt.wrongCount)
                o.put("unansweredCount", attempt.unansweredCount)
                o.put("negativeMarkingEnabled", attempt.negativeMarkingEnabled)
                o.put("negativeMarksDeducted", attempt.negativeMarksDeducted)
                o.put("finalScore", attempt.finalScore)
                o.put("percentage", attempt.percentage)
                o.put("passed", attempt.passed)
                o.put("timeTakenSeconds", attempt.timeTakenSeconds)
                o.put("isRetakeWrongOnly", attempt.isRetakeWrongOnly)
                o.put("track", attempt.track.name)
                o.put("negativePenaltyPerWrong", attempt.negativePenaltyPerWrong)
                val recArr = JSONArray()
                attempt.records.forEach { r ->
                    val ro = JSONObject()
                    ro.put("questionId", r.questionId)
                    ro.put("actId", r.actId)
                    ro.put("topicEn", r.topicEn)
                    ro.put("topicBn", r.topicBn)
                    ro.put("questionEn", r.questionEn)
                    ro.put("questionBn", r.questionBn)
                    ro.put("optionsEn", JSONArray(r.optionsEn))
                    ro.put("optionsBn", JSONArray(r.optionsBn))
                    ro.put("correctIndex", r.correctIndex)
                    ro.put("optionOrder", JSONArray(r.optionOrder))
                    if (r.lockedDisplayIndex == null) ro.put("lockedDisplayIndex", JSONObject.NULL)
                    else ro.put("lockedDisplayIndex", r.lockedDisplayIndex)
                    ro.put("reference", r.reference)
                    ro.put("explanationEn", r.explanationEn)
                    ro.put("explanationBn", r.explanationBn)
                    if (r.sourceLabel.isNotBlank()) ro.put("sourceLabel", r.sourceLabel)
                    recArr.put(ro)
                }
                o.put("records", recArr)
                arr.put(o)
            }
            file.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun exportQuestionsToJson(questions: List<McqQuestion>, pretty: Boolean = true): String {
        val arr = JSONArray()
        questions.forEach { q ->
            val o = JSONObject()
            o.put("id", q.id)
            o.put("actId", q.actId)
            o.put("topicEn", q.topicEn)
            o.put("topicBn", q.topicBn)
            o.put("questionEn", q.questionEn)
            o.put("questionBn", q.questionBn)
            o.put("optionsEn", JSONArray(q.optionsEn))
            o.put("optionsBn", JSONArray(q.optionsBn))
            o.put("correctIndex", q.correctIndex)
            o.put("reference", q.reference)
            o.put("explanationEn", q.explanationEn)
            o.put("explanationBn", q.explanationBn)
            o.put("track", q.track.name)
            if (q.bcsBatch.isNotEmpty()) o.put("bcsBatch", q.bcsBatch)
            if (q.bankCategory.isNotEmpty()) o.put("bankCategory", q.bankCategory)
            if (q.examTag.isNotEmpty()) o.put("examTag", q.examTag)
            arr.put(o)
        }
        return if (pretty) arr.toString(2) else arr.toString()
    }

    fun parseQuestionsJson(
        rawJson: String,
        markCustom: Boolean = true,
        defaultTrack: ExamTrack = ExamTrack.BAR_COUNCIL,
        customTrack: CustomJobTrack? = null
    ): List<McqQuestion> {
        val trimmed = rawJson.trim()
        val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
        else {
            val obj = JSONObject(trimmed)
            obj.optJSONArray("questions")
                ?: obj.optJSONArray("data")
                ?: obj.optJSONArray("items")
                ?: JSONArray()
        }
        val validBarIds = ActsRegistry.allActs.map { it.id }.toSet()
        val validBcsIds = BcsRegistry.allSubjectIds
        val validBankIds = BankRegistry.allSubjectIds
        val validPoliceIds = PoliceSiRegistry.allSubjectIds
        val validCustomIds = customTrack?.subjects?.map { it.id }?.toSet().orEmpty()
        val result = mutableListOf<McqQuestion>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val qEn = o.optString("questionEn", o.optString("question", "")).trim()
            val qBn = o.optString("questionBn", qEn).trim()
            val optsEnArr = o.optJSONArray("optionsEn") ?: o.optJSONArray("options") ?: continue
            val optsEn = jsonArrayToStrings(optsEnArr)
            if (optsEn.size != 4 || qEn.isEmpty()) continue
            val optsBn = o.optJSONArray("optionsBn")?.let { jsonArrayToStrings(it) }?.takeIf { it.size == 4 } ?: optsEn
            val track = runCatching {
                ExamTrack.valueOf(o.optString("track", defaultTrack.name))
            }.getOrDefault(defaultTrack)
            val actIdRaw = o.optString("actId", o.optString("subject", ""))
            val actId = when (track) {
                ExamTrack.BCS_PRELIM -> if (actIdRaw in validBcsIds) actIdRaw else BcsRegistry.classifySubject(actIdRaw, qEn)
                ExamTrack.BANK_JOB -> if (actIdRaw in validBankIds) actIdRaw else BankRegistry.classifySubject(actIdRaw, qEn)
                ExamTrack.POLICE_SI -> if (actIdRaw in validPoliceIds) actIdRaw else PoliceSiRegistry.classifySubject(actIdRaw, qEn)
                ExamTrack.CUSTOM_JOBS -> if (actIdRaw in validCustomIds) actIdRaw else (customTrack?.subjects?.firstOrNull()?.id ?: actIdRaw.ifBlank { "general" })
                ExamTrack.BAR_COUNCIL -> if (actIdRaw in validBarIds) actIdRaw else "cpc_1908"
            }
            val rawBankCat = o.optString("bankCategory", o.optString("bank_category", "")).trim()
            val bankCat = if (track == ExamTrack.BANK_JOB) {
                if (rawBankCat.isNotEmpty()) BankRegistry.classifyCategory(rawBankCat) else BankCategory.COMBINED_BANK.id
            } else rawBankCat
            val id = o.optString("id", "").ifBlank { "custom_${System.currentTimeMillis()}_$i" }
            val expEn = o.optString("explanationEn", o.optString("explanation", "")).trim()
            val expBn = o.optString("explanationBn", expEn).trim()
            val topicEn = o.optString("topicEn", o.optString("topic", "Custom Imported")).trim()
            val topicBn = o.optString("topicBn", topicEn).trim()
            result.add(
                McqQuestion(
                    id = id,
                    actId = actId,
                    topicEn = topicEn,
                    topicBn = topicBn,
                    questionEn = qEn,
                    questionBn = qBn,
                    optionsEn = optsEn,
                    optionsBn = optsBn,
                    correctIndex = o.optInt("correctIndex", 0).coerceIn(0, 3),
                    reference = o.optString("reference", "Custom Import").trim(),
                    explanationEn = expEn,
                    explanationBn = expBn,
                    isCustom = markCustom,
                    track = track,
                    bcsBatch = o.optString("bcsBatch", o.optString("bcs_batch", "")).trim(),
                    bankCategory = bankCat,
                    examTag = o.optString("examTag", o.optString("exam_tag", "")).trim()
                )
            )
        }
        return result
    }

    /**
     * Parses simple CSV backup files with columns:
     * question, optionA, optionB, optionC, optionD, answer(0-3 or A-D), explanation, subject/actId, batch/reference
     */
    fun parseQuestionsCsv(
        rawCsv: String,
        defaultTrack: ExamTrack,
        customTrack: CustomJobTrack? = null
    ): List<McqQuestion> {
        val lines = rawCsv.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()
        val firstLower = lines.first().lowercase()
        val startIdx = if (firstLower.contains("question") && (firstLower.contains("option") || firstLower.contains("answer"))) 1 else 0
        val out = mutableListOf<McqQuestion>()
        val validBarIds = ActsRegistry.allActs.map { it.id }.toSet()

        for (i in startIdx until lines.size) {
            val cols = splitCsvLine(lines[i])
            if (cols.size < 6) continue
            val qText = cols[0].trim()
            val opts = listOf(cols[1].trim(), cols[2].trim(), cols[3].trim(), cols[4].trim())
            if (qText.isEmpty() || opts.any { it.isEmpty() }) continue
            val rawAns = cols[5].trim().lowercase()
            val correctIdx = when (rawAns) {
                "0", "a", "ক" -> 0
                "1", "b", "খ" -> 1
                "2", "c", "গ" -> 2
                "3", "d", "ঘ" -> 3
                "4" -> 3
                else -> rawAns.toIntOrNull()?.let { if (it in 1..4) it - 1 else it.coerceIn(0, 3) }
                    ?: opts.indexOfFirst { it.equals(rawAns, ignoreCase = true) }.coerceAtLeast(0)
            }
            val explanation = cols.getOrNull(6)?.trim().orEmpty()
            val rawUnit = cols.getOrNull(7)?.trim().orEmpty()
            val rawRefOrBatch = cols.getOrNull(8)?.trim().orEmpty()
            val rawExamTag = cols.getOrNull(9)?.trim().orEmpty()
            val actId = when (defaultTrack) {
                ExamTrack.BCS_PRELIM -> BcsRegistry.classifySubject(rawUnit, qText)
                ExamTrack.BANK_JOB -> BankRegistry.classifySubject(rawUnit, qText)
                ExamTrack.POLICE_SI -> PoliceSiRegistry.classifySubject(rawUnit, qText)
                ExamTrack.CUSTOM_JOBS -> {
                    val match = customTrack?.subjects?.firstOrNull {
                        it.id.equals(rawUnit, ignoreCase = true) || it.nameEn.contains(rawUnit, ignoreCase = true) && rawUnit.isNotBlank()
                    }
                    match?.id ?: customTrack?.subjects?.firstOrNull()?.id ?: "general"
                }
                ExamTrack.BAR_COUNCIL -> if (rawUnit in validBarIds) rawUnit else "cpc_1908"
            }
            val bankCat = if (defaultTrack == ExamTrack.BANK_JOB) {
                BankRegistry.classifyCategory(rawRefOrBatch)
            } else ""
            out.add(
                McqQuestion(
                    id = "csv_${QuestionDeduplicator.fingerprint(qText)}",
                    actId = actId,
                    topicEn = rawUnit.ifBlank { "CSV Import" },
                    topicBn = rawUnit.ifBlank { "CSV ইমপোর্ট" },
                    questionEn = qText,
                    questionBn = qText,
                    optionsEn = opts,
                    optionsBn = opts,
                    correctIndex = correctIdx,
                    reference = rawRefOrBatch.ifBlank { "CSV Import" },
                    explanationEn = explanation.takeUnless { it.length < 25 }.orEmpty(),
                    explanationBn = explanation.takeUnless { it.length < 25 }.orEmpty(),
                    isCustom = true,
                    track = defaultTrack,
                    bcsBatch = if (defaultTrack == ExamTrack.BCS_PRELIM) BcsRegistry.normalizeBatchLabel(rawRefOrBatch) else "",
                    bankCategory = bankCat,
                    examTag = if (defaultTrack == ExamTrack.BANK_JOB) rawExamTag.ifBlank { rawRefOrBatch } else ""
                )
            )
        }
        return out
    }

    private fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.setLength(0)
                }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }

    private fun readLinesAsSet(file: File): Set<String> = runCatching {
        if (!file.exists()) return emptySet()
        file.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }
    }.getOrDefault(emptySet())

    private fun writeSetAsLines(file: File, items: Set<String>) {
        runCatching {
            file.bufferedWriter(Charsets.UTF_8).use { writer ->
                items.forEach { line ->
                    writer.write(line)
                    writer.newLine()
                }
            }
        }
    }

    private fun jsonArrayToStrings(arr: JSONArray): List<String> =
        (0 until arr.length()).map { arr.optString(it, "") }

    private fun jsonArrayToInts(arr: JSONArray): List<Int> =
        (0 until arr.length()).map { arr.optInt(it, it) }

    fun loadLawAiHistory(): List<LawAiEntry> = runCatching {
        if (!lawAiHistoryFile.exists()) return emptyList()
        val arr = JSONArray(lawAiHistoryFile.readText(Charsets.UTF_8))
        val out = mutableListOf<LawAiEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val ansObj = o.optJSONObject("answer") ?: continue
            val translatedObj = o.optJSONObject("translatedAnswer")
            out.add(
                LawAiEntry(
                    id = o.optString("id", "lawai_$i"),
                    query = o.optString("query", ""),
                    timestampMillis = o.optLong("timestampMillis", 0L),
                    isBangla = o.optBoolean("isBangla", false),
                    answer = parseLawAiAnswer(ansObj),
                    translatedAnswer = translatedObj?.let { parseLawAiAnswer(it) },
                    showingTranslated = o.optBoolean("showingTranslated", false),
                    isBookmarked = o.optBoolean("isBookmarked", false),
                    generatedMcqsCount = o.optInt("generatedMcqsCount", 0)
                )
            )
        }
        out.sortedByDescending { it.timestampMillis }
    }.getOrDefault(emptyList())

    fun saveLawAiHistory(entries: List<LawAiEntry>) {
        runCatching {
            val arr = JSONArray()
            entries.take(200).forEach { e ->
                arr.put(JSONObject().apply {
                    put("id", e.id)
                    put("query", e.query)
                    put("timestampMillis", e.timestampMillis)
                    put("isBangla", e.isBangla)
                    put("answer", serializeLawAiAnswer(e.answer))
                    e.translatedAnswer?.let { put("translatedAnswer", serializeLawAiAnswer(it)) }
                    put("showingTranslated", e.showingTranslated)
                    put("isBookmarked", e.isBookmarked)
                    put("generatedMcqsCount", e.generatedMcqsCount)
                })
            }
            lawAiHistoryFile.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    private fun serializeLawAiAnswer(a: LawAiAnswer): JSONObject = JSONObject().apply {
        put("directAnswer", a.directAnswer)
        put("isBangla", a.isBangla)
        put("modelUsed", a.modelUsed)
        put("usedGrounding", a.usedGrounding)
        put("examTip", a.examTip)
        put("crossReferences", JSONArray(a.crossReferences))
        put("relevantActs", JSONArray().apply {
            a.relevantActs.forEach {
                put(JSONObject().apply {
                    put("actName", it.actName)
                    put("year", it.year)
                    put("section", it.section)
                    put("rule", it.rule)
                })
            }
        })
        put("caseLaws", JSONArray().apply {
            a.caseLaws.forEach {
                put(JSONObject().apply {
                    put("caseName", it.caseName)
                    put("court", it.court)
                    put("citation", it.citation)
                    put("ratio", it.ratio)
                })
            }
        })
        put("groundingSources", JSONArray().apply {
            a.groundingSources.forEach {
                put(JSONObject().apply {
                    put("title", it.title)
                    put("url", it.url)
                })
            }
        })
    }

    private fun parseLawAiAnswer(o: JSONObject): LawAiAnswer {
        val acts = mutableListOf<LawActRef>()
        val actsArr = o.optJSONArray("relevantActs") ?: JSONArray()
        for (i in 0 until actsArr.length()) {
            val a = actsArr.optJSONObject(i) ?: continue
            acts.add(
                LawActRef(
                    actName = a.optString("actName", ""),
                    year = a.optString("year", ""),
                    section = a.optString("section", ""),
                    rule = a.optString("rule", "")
                )
            )
        }
        val cases = mutableListOf<LawCaseRef>()
        val casesArr = o.optJSONArray("caseLaws") ?: JSONArray()
        for (i in 0 until casesArr.length()) {
            val c = casesArr.optJSONObject(i) ?: continue
            cases.add(
                LawCaseRef(
                    caseName = c.optString("caseName", ""),
                    court = c.optString("court", ""),
                    citation = c.optString("citation", ""),
                    ratio = c.optString("ratio", "")
                )
            )
        }
        val sources = mutableListOf<LawGroundingSource>()
        val srcArr = o.optJSONArray("groundingSources") ?: JSONArray()
        for (i in 0 until srcArr.length()) {
            val s = srcArr.optJSONObject(i) ?: continue
            val url = s.optString("url", "")
            if (url.isNotBlank()) {
                sources.add(LawGroundingSource(title = s.optString("title", url), url = url))
            }
        }
        return LawAiAnswer(
            directAnswer = o.optString("directAnswer", ""),
            relevantActs = acts,
            caseLaws = cases,
            crossReferences = o.optJSONArray("crossReferences")?.let { jsonArrayToStrings(it) } ?: emptyList(),
            examTip = o.optString("examTip", ""),
            groundingSources = sources,
            isBangla = o.optBoolean("isBangla", false),
            modelUsed = o.optString("modelUsed", ""),
            usedGrounding = o.optBoolean("usedGrounding", false)
        )
    }

    fun loadDailyGkArchive(): List<DailyGkDayArchive> = runCatching {
        if (!dailyGkArchiveFile.exists()) return emptyList()
        val arr = JSONArray(dailyGkArchiveFile.readText(Charsets.UTF_8))
        val out = mutableListOf<DailyGkDayArchive>()
        for (i in 0 until arr.length()) {
            val d = arr.optJSONObject(i) ?: continue
            val dateKey = d.optString("dateKey", "").trim()
            if (dateKey.isBlank()) continue
            val articlesArr = d.optJSONArray("articles") ?: JSONArray()
            val articles = mutableListOf<DailyGkArticle>()
            for (j in 0 until articlesArr.length()) {
                val a = articlesArr.optJSONObject(j) ?: continue
                val headline = a.optString("headlineBn", "").trim()
                if (headline.isBlank()) continue
                articles.add(
                    DailyGkArticle(
                        id = a.optString("id", "gk_${dateKey}_$j"),
                        dateKey = a.optString("dateKey", dateKey),
                        headlineBn = headline,
                        headlineEn = a.optString("headlineEn", ""),
                        summaryBn = a.optString("summaryBn", ""),
                        keyFactBn = a.optString("keyFactBn", ""),
                        category = DailyGkCategory.fromRaw(a.optString("category", "")),
                        importance = DailyGkImportance.fromRaw(a.optString("importance", "Medium")),
                        sourceName = a.optString("sourceName", "News Portal"),
                        sourceUrl = a.optString("sourceUrl", ""),
                        publishedAt = a.optString("publishedAt", dateKey),
                        isBookmarked = a.optBoolean("isBookmarked", false),
                        isAiCurated = a.optBoolean("isAiCurated", true)
                    )
                )
            }
            val quizArr = d.optJSONArray("quizQuestions") ?: JSONArray()
            val quiz = mutableListOf<DailyGkQuizQuestion>()
            for (j in 0 until quizArr.length()) {
                val q = quizArr.optJSONObject(j) ?: continue
                val qText = q.optString("questionBn", "").trim()
                val opts = q.optJSONArray("optionsBn")?.let { jsonArrayToStrings(it) } ?: emptyList()
                if (qText.isBlank() || opts.size < 4) continue
                quiz.add(
                    DailyGkQuizQuestion(
                        id = q.optString("id", "gkq_${dateKey}_$j"),
                        dateKey = q.optString("dateKey", dateKey),
                        questionBn = qText,
                        optionsBn = opts.take(4),
                        correctIndex = q.optInt("correctIndex", 0).coerceIn(0, 3),
                        explanationBn = q.optString("explanationBn", ""),
                        sourceName = q.optString("sourceName", "Daily GK"),
                        category = DailyGkCategory.fromRaw(q.optString("category", ""))
                    )
                )
            }
            out.add(
                DailyGkDayArchive(
                    dateKey = dateKey,
                    lastUpdatedMillis = d.optLong("lastUpdatedMillis", 0L),
                    articles = articles,
                    quizQuestions = quiz,
                    aiCurated = d.optBoolean("aiCurated", false),
                    modelUsed = d.optString("modelUsed", ""),
                    sourcesFetched = d.optJSONArray("sourcesFetched")?.let { jsonArrayToStrings(it) } ?: emptyList(),
                    quizAddedToBank = d.optBoolean("quizAddedToBank", false)
                )
            )
        }
        out.sortedByDescending { it.dateKey }
    }.getOrDefault(emptyList())

    fun saveDailyGkArchive(days: List<DailyGkDayArchive>) {
        runCatching {
            val arr = JSONArray()
            days.sortedByDescending { it.dateKey }.take(365).forEach { day ->
                arr.put(JSONObject().apply {
                    put("dateKey", day.dateKey)
                    put("lastUpdatedMillis", day.lastUpdatedMillis)
                    put("aiCurated", day.aiCurated)
                    put("modelUsed", day.modelUsed)
                    put("sourcesFetched", JSONArray(day.sourcesFetched))
                    put("quizAddedToBank", day.quizAddedToBank)
                    put("articles", JSONArray().apply {
                        day.articles.forEach { a ->
                            put(JSONObject().apply {
                                put("id", a.id)
                                put("dateKey", a.dateKey)
                                put("headlineBn", a.headlineBn)
                                put("headlineEn", a.headlineEn)
                                put("summaryBn", a.summaryBn)
                                put("keyFactBn", a.keyFactBn)
                                put("category", a.category.labelBn)
                                put("importance", a.importance.labelEn)
                                put("sourceName", a.sourceName)
                                put("sourceUrl", a.sourceUrl)
                                put("publishedAt", a.publishedAt)
                                put("isBookmarked", a.isBookmarked)
                                put("isAiCurated", a.isAiCurated)
                            })
                        }
                    })
                    put("quizQuestions", JSONArray().apply {
                        day.quizQuestions.forEach { q ->
                            put(JSONObject().apply {
                                put("id", q.id)
                                put("dateKey", q.dateKey)
                                put("questionBn", q.questionBn)
                                put("optionsBn", JSONArray(q.optionsBn))
                                put("correctIndex", q.correctIndex)
                                put("explanationBn", q.explanationBn)
                                put("sourceName", q.sourceName)
                                put("category", q.category.labelBn)
                            })
                        }
                    })
                })
            }
            dailyGkArchiveFile.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    // Real consecutive-day Study Streak & Prep Journey progress
    fun loadStudyStreakCount(): Int = prefs.getInt("study_streak_count", 0)
    fun loadLastStudyDateKey(): String = prefs.getString("last_study_date_key", "") ?: ""
    fun saveStudyStreak(count: Int, dateKey: String) {
        prefs.edit()
            .putInt("study_streak_count", count.coerceAtLeast(0))
            .putString("last_study_date_key", dateKey)
            .apply()
    }

    fun loadJourneyDailyGkDate(): String = prefs.getString("journey_daily_gk_date", "") ?: ""
    fun saveJourneyDailyGkDate(dateKey: String) =
        prefs.edit().putString("journey_daily_gk_date", dateKey).apply()

    fun loadJourneyLawAiDone(): Boolean = prefs.getBoolean("journey_law_ai_done", false)
    fun saveJourneyLawAiDone(done: Boolean) =
        prefs.edit().putBoolean("journey_law_ai_done", done).apply()

    fun loadJourneyFullMockDone(): Boolean = prefs.getBoolean("journey_full_mock_done", false)
    fun saveJourneyFullMockDone(done: Boolean) =
        prefs.edit().putBoolean("journey_full_mock_done", done).apply()

    // Optional user display name for Home greeting (empty = neutral app title)
    fun loadUserDisplayName(): String = prefs.getString("user_display_name", "")?.trim() ?: ""
    fun saveUserDisplayName(name: String) {
        prefs.edit().putString("user_display_name", name.trim()).apply()
    }

    // Auto / Light / Dark Theme Mode (defaults to AUTO)
    fun loadThemeMode(): com.example.model.ThemeMode =
        com.example.model.ThemeMode.fromId(prefs.getString("theme_mode", com.example.model.ThemeMode.AUTO.id))

    fun saveThemeMode(mode: com.example.model.ThemeMode) {
        prefs.edit().putString("theme_mode", mode.id).apply()
    }

    // 30-min cached Ambient Weather & Location snapshot
    fun loadAmbientWeather(): AmbientWeatherSnapshot? =
        AmbientWeatherSnapshot.fromJsonString(prefs.getString("ambient_weather_json", null))

    fun saveAmbientWeather(snapshot: AmbientWeatherSnapshot) {
        prefs.edit().putString("ambient_weather_json", snapshot.toJsonString()).apply()
    }
}
