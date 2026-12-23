package com.example.data

import android.content.Context
import com.example.model.AppLanguage
import com.example.model.AttemptQuestionRecord
import com.example.model.ExamAttempt
import com.example.model.ExamMode
import com.example.model.McqQuestion
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class AppStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("bar_council_prefs", Context.MODE_PRIVATE)
    private val customQuestionsFile = File(context.filesDir, "custom_questions.json")
    private val examHistoryFile = File(context.filesDir, "exam_history.json")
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

    fun loadGeminiApiKey(): String = prefs.getString("gemini_api_key", "") ?: ""
    fun saveGeminiApiKey(key: String) = prefs.edit().putString("gemini_api_key", key.trim()).apply()

    fun loadLastPdfText(): String = runCatching {
        if (lastPdfTextFile.exists()) lastPdfTextFile.readText(Charsets.UTF_8) else ""
    }.getOrDefault("")

    fun saveLastPdfText(text: String) {
        runCatching { lastPdfTextFile.writeText(text, Charsets.UTF_8) }
    }

    fun loadCustomQuestions(): List<McqQuestion> = runCatching {
        if (!customQuestionsFile.exists()) return emptyList()
        parseQuestionsJson(customQuestionsFile.readText(Charsets.UTF_8), markCustom = true)
    }.getOrDefault(emptyList())

    fun saveCustomQuestions(list: List<McqQuestion>) {
        runCatching {
            customQuestionsFile.writeText(exportQuestionsToJson(list), Charsets.UTF_8)
        }
    }

    fun loadHistory(): List<ExamAttempt> = runCatching {
        if (!examHistoryFile.exists()) return emptyList()
        val arr = JSONArray(examHistoryFile.readText(Charsets.UTF_8))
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
                        explanationBn = r.optString("explanationBn", r.optString("explanationEn", ""))
                    )
                )
            }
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
                    isRetakeWrongOnly = o.optBoolean("isRetakeWrongOnly", false)
                )
            )
        }
        out.sortedByDescending { it.timestampMillis }
    }.getOrDefault(emptyList())

    fun saveHistory(history: List<ExamAttempt>) {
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
                    recArr.put(ro)
                }
                o.put("records", recArr)
                arr.put(o)
            }
            examHistoryFile.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    fun exportQuestionsToJson(questions: List<McqQuestion>): String {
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
            arr.put(o)
        }
        return arr.toString(2)
    }

    fun parseQuestionsJson(rawJson: String, markCustom: Boolean = true): List<McqQuestion> {
        val trimmed = rawJson.trim()
        val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
        else JSONObject(trimmed).getJSONArray("questions")
        val validActIds = ActsRegistry.allActs.map { it.id }.toSet()
        val result = mutableListOf<McqQuestion>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val qEn = o.optString("questionEn", o.optString("question", "")).trim()
            val qBn = o.optString("questionBn", qEn).trim()
            val optsEnArr = o.optJSONArray("optionsEn") ?: o.optJSONArray("options") ?: continue
            val optsEn = jsonArrayToStrings(optsEnArr)
            if (optsEn.size != 4 || qEn.isEmpty()) continue
            val optsBn = o.optJSONArray("optionsBn")?.let { jsonArrayToStrings(it) }?.takeIf { it.size == 4 } ?: optsEn
            val actIdRaw = o.optString("actId", "cpc_1908")
            val actId = if (actIdRaw in validActIds) actIdRaw else "cpc_1908"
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
                    isCustom = markCustom
                )
            )
        }
        return result
    }

    private fun jsonArrayToStrings(arr: JSONArray): List<String> =
        (0 until arr.length()).map { arr.optString(it, "") }

    private fun jsonArrayToInts(arr: JSONArray): List<Int> =
        (0 until arr.length()).map { arr.optInt(it, it) }
}
