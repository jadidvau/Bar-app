package com.example.data

import com.example.model.ExamTrack
import com.example.model.McqQuestion
import com.example.model.isBoilerplateExplanation
import com.example.model.sanitizeSourceLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class CloudSyncProgress(
    val filesDone: Int,
    val filesTotal: Int,
    val addedSoFar: Int,
    val currentFile: String
)

sealed class CloudSyncResult {
    data class Success(
        val addedQuestions: List<McqQuestion>,
        val filesFetched: Int,
        val filesTotal: Int,
        val skippedFiles: Int
    ) : CloudSyncResult()

    data class Error(
        val message: String,
        val partialAdded: List<McqQuestion> = emptyList()
    ) : CloudSyncResult()
}

object CloudSyncService {
    private const val REPO_RAW_BASE =
        "https://raw.githubusercontent.com/SangbitDas/bcs-console/main/"
    private const val MANIFEST_URL =
        "${REPO_RAW_BASE}dataset_manifest.json"
    private const val CONTENTS_API_URL =
        "https://api.github.com/repos/SangbitDas/bcs-console/contents/dataset"

    private const val USER_AGENT = "BD-Bar-Council-BCS-Prep-App"

    suspend fun syncBcsFromGitHub(
        existingQuestions: List<McqQuestion>,
        seenFingerprints: Set<String>,
        onProgress: (CloudSyncProgress) -> Unit
    ): CloudSyncResult = withContext(Dispatchers.IO) {
        val datasetUrls = resolveDatasetUrls()
        if (datasetUrls.isEmpty()) {
            return@withContext CloudSyncResult.Error(
                "Could not reach GitHub dataset index (offline or rate-limited). Your offline questions remain ready."
            )
        }

        val knownFps = seenFingerprints.toMutableSet()
        val existingIds = mutableSetOf<String>()
        existingQuestions.forEach { q ->
            existingIds.add(q.id)
            knownFps.add(QuestionDeduplicator.fingerprint(q.questionEn))
            if (q.questionBn != q.questionEn) {
                knownFps.add(QuestionDeduplicator.fingerprint(q.questionBn))
            }
        }

        val newlyAdded = mutableListOf<McqQuestion>()
        var fetchedCount = 0
        var skippedCount = 0
        val total = datasetUrls.size

        for ((index, entry) in datasetUrls.withIndex()) {
            val (fileName, downloadUrl) = entry
            onProgress(
                CloudSyncProgress(
                    filesDone = index,
                    filesTotal = total,
                    addedSoFar = newlyAdded.size,
                    currentFile = fileName
                )
            )
            val rawJson = httpGet(downloadUrl)
            if (rawJson == null) {
                skippedCount++
                continue
            }
            fetchedCount++
            val parsed = parseDatasetJson(rawJson, fileName)
            for (q in parsed) {
                if (q.id in existingIds) continue
                val fpEn = QuestionDeduplicator.fingerprint(q.questionEn)
                if (fpEn in knownFps) continue
                existingIds.add(q.id)
                knownFps.add(fpEn)
                if (q.questionBn != q.questionEn) {
                    knownFps.add(QuestionDeduplicator.fingerprint(q.questionBn))
                }
                newlyAdded.add(q)
            }
            onProgress(
                CloudSyncProgress(
                    filesDone = index + 1,
                    filesTotal = total,
                    addedSoFar = newlyAdded.size,
                    currentFile = fileName
                )
            )
        }

        if (fetchedCount == 0) {
            CloudSyncResult.Error(
                "Unable to download dataset files right now (offline or GitHub rate limit). Existing questions are intact."
            )
        } else {
            CloudSyncResult.Success(
                addedQuestions = newlyAdded,
                filesFetched = fetchedCount,
                filesTotal = total,
                skippedFiles = skippedCount
            )
        }
    }

    private fun resolveDatasetUrls(): List<Pair<String, String>> {
        // 1) Try dataset_manifest.json directly via raw.githubusercontent.com (no API rate limit)
        val manifestRaw = httpGet(MANIFEST_URL)
        if (!manifestRaw.isNullOrBlank()) {
            val fromManifest = runCatching { parseManifestUrls(manifestRaw) }.getOrDefault(emptyList())
            if (fromManifest.isNotEmpty()) return fromManifest
        }

        // 2) Fallback to GitHub Contents API for dataset/
        val contentsRaw = httpGet(CONTENTS_API_URL, accept = "application/vnd.github+json")
        if (!contentsRaw.isNullOrBlank()) {
            val fromContents = runCatching { parseContentsApiUrls(contentsRaw) }.getOrDefault(emptyList())
            if (fromContents.isNotEmpty()) return fromContents
        }

        return emptyList()
    }

    private fun parseManifestUrls(raw: String): List<Pair<String, String>> {
        val trimmed = raw.trim()
        val out = linkedMapOf<String, String>()

        fun addPath(pathOrUrl: String, nameHint: String = "") {
            val clean = pathOrUrl.trim()
            if (clean.isEmpty() || !clean.contains(".json", ignoreCase = true)) return
            val fullUrl = when {
                clean.startsWith("http://") || clean.startsWith("https://") -> clean
                clean.startsWith("dataset/") -> "$REPO_RAW_BASE$clean"
                clean.startsWith("/") -> "$REPO_RAW_BASE${clean.trimStart('/')}"
                clean.contains("/") -> "$REPO_RAW_BASE$clean"
                else -> "${REPO_RAW_BASE}dataset/$clean"
            }
            val displayName = nameHint.ifBlank { fullUrl.substringAfterLast('/') }
            out[displayName] = fullUrl
        }

        fun inspectArray(arr: JSONArray) {
            for (i in 0 until arr.length()) {
                when (val item = arr.opt(i)) {
                    is String -> addPath(item)
                    is JSONObject -> {
                        val url = item.optString("url")
                            .ifBlank { item.optString("download_url") }
                            .ifBlank { item.optString("raw_url") }
                            .ifBlank { item.optString("path") }
                            .ifBlank { item.optString("file") }
                            .ifBlank { item.optString("filename") }
                            .ifBlank { item.optString("name") }
                        val name = item.optString("name").ifBlank { item.optString("file") }
                        addPath(url, name)
                    }
                }
            }
        }

        if (trimmed.startsWith("[")) {
            inspectArray(JSONArray(trimmed))
        } else if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            listOf("files", "datasets", "batches", "items", "entries", "exams").forEach { key ->
                root.optJSONArray(key)?.let { inspectArray(it) }
            }
            // Also check map-style manifests where values are paths/objects
            if (out.isEmpty()) {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    when (val v = root.opt(k)) {
                        is String -> addPath(v, k)
                        is JSONArray -> inspectArray(v)
                        is JSONObject -> {
                            val p = v.optString("path").ifBlank { v.optString("file") }.ifBlank { v.optString("url") }
                            addPath(p, k)
                        }
                    }
                }
            }
        }

        return out.entries.map { it.key to it.value }
    }

    private fun parseContentsApiUrls(raw: String): List<Pair<String, String>> {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[")) return emptyList()
        val arr = JSONArray(trimmed)
        val out = mutableListOf<Pair<String, String>>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val name = obj.optString("name")
            if (!name.endsWith(".json", ignoreCase = true)) continue
            val dl = obj.optString("download_url")
                .ifBlank { "${REPO_RAW_BASE}dataset/$name" }
            out.add(name to dl)
        }
        return out
    }

    fun parseDatasetJson(rawJson: String, fileName: String): List<McqQuestion> {
        return runCatching {
            val trimmed = rawJson.trim()
            val arr: JSONArray = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> {
                    val obj = JSONObject(trimmed)
                    obj.optJSONArray("questions")
                        ?: obj.optJSONArray("data")
                        ?: obj.optJSONArray("items")
                        ?: obj.optJSONArray("mcqs")
                        ?: obj.optJSONArray("results")
                        ?: return@runCatching emptyList()
                }
                else -> return@runCatching emptyList()
            }

            val fileBatch = BcsRegistry.normalizeBatchLabel("", fileName)
            val result = mutableListOf<McqQuestion>()

            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val qText = firstNonBlank(
                    o, "question", "question_text", "questionText", "questionBn", "questionEn", "stem", "q", "title"
                )
                if (qText.length < 3) continue
                val qEn = firstNonBlank(o, "questionEn", "question_en").ifBlank { qText }
                val qBn = firstNonBlank(o, "questionBn", "question_bn").ifBlank { qText }

                val optionsPair = extractOptions(o) ?: continue
                val (optsEn, optsBn) = optionsPair
                if (optsEn.size != 4) continue

                val correctIndex = extractCorrectIndex(o, optsEn, optsBn)
                val explanation = firstNonBlank(
                    o,
                    "explanation",
                    "explanation_bn",
                    "explanationBn",
                    "explanation_en",
                    "explanationEn",
                    "solution",
                    "details",
                    "desc",
                    "description",
                    "note",
                    "rationale",
                    "exp",
                    "reason",
                    "answer_explanation"
                ).takeUnless { isBoilerplateExplanation(it) }.orEmpty()
                val expEn = firstNonBlank(o, "explanationEn", "explanation_en", "rationale", "solution")
                    .takeUnless { isBoilerplateExplanation(it) }
                    .orEmpty()
                    .ifBlank { explanation }
                val expBn = firstNonBlank(o, "explanationBn", "explanation_bn", "details", "desc")
                    .takeUnless { isBoilerplateExplanation(it) }
                    .orEmpty()
                    .ifBlank { explanation }

                val rawSubject = firstNonBlank(o, "subject", "category", "topic", "topicEn", "subject_name", "section")
                val rawBatch = firstNonBlank(o, "bcs_batch", "bcsBatch", "batch", "exam", "exam_name", "year", "bcs")
                val normalizedBatch = BcsRegistry.normalizeBatchLabel(rawBatch, fileBatch)
                val subjectId = BcsRegistry.classifySubject(rawSubject, qText)
                val subjectMeta = BcsRegistry.findById(subjectId)
                val topicLabel = rawSubject.ifBlank { subjectMeta?.nameEn ?: "General" }
                val refLabel = sanitizeSourceLabel(
                    raw = listOf(normalizedBatch, subjectMeta?.shortCode ?: "")
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    subjectEn = subjectMeta?.shortCode ?: topicLabel,
                    subjectBn = subjectMeta?.shortCode ?: topicLabel,
                    preferBn = false,
                    isBcsTrack = true
                )

                val stableId = firstNonBlank(o, "id").takeIf { it.isNotBlank() }
                    ?.let { "bcs_gh_$it" }
                    ?: "bcs_gh_${QuestionDeduplicator.fingerprint(qText)}"

                result.add(
                    McqQuestion(
                        id = stableId,
                        actId = subjectId,
                        topicEn = topicLabel,
                        topicBn = firstNonBlank(o, "topicBn", "topic_bn").ifBlank { subjectMeta?.nameBn ?: topicLabel },
                        questionEn = qEn,
                        questionBn = qBn,
                        optionsEn = optsEn,
                        optionsBn = optsBn,
                        correctIndex = correctIndex.coerceIn(0, 3),
                        reference = refLabel,
                        explanationEn = expEn,
                        explanationBn = expBn,
                        isCustom = true,
                        track = ExamTrack.BCS_PRELIM,
                        bcsBatch = normalizedBatch
                    )
                )
            }
            result
        }.getOrDefault(emptyList())
    }

    private fun extractOptions(o: JSONObject): Pair<List<String>, List<String>>? {
        fun readOptionCollection(value: Any?): List<String>? = when (value) {
            is JSONArray -> {
                val list = (0 until value.length()).map { idx ->
                    val el = value.opt(idx)
                    when (el) {
                        is JSONObject -> firstNonBlank(el, "text", "label", "value", "option")
                        else -> value.optString(idx, "").trim()
                    }
                }.filter { it.isNotEmpty() }
                if (list.size == 4) list else null
            }
            is JSONObject -> {
                val a = firstNonBlank(value, "a", "A", "0", "1", "ক", "option_a")
                val b = firstNonBlank(value, "b", "B", "1", "2", "খ", "option_b")
                val c = firstNonBlank(value, "c", "C", "2", "3", "গ", "option_c")
                val d = firstNonBlank(value, "d", "D", "3", "4", "ঘ", "option_d")
                val list = listOf(a, b, c, d)
                if (list.all { it.isNotEmpty() }) list else null
            }
            else -> null
        }

        val optsEn = readOptionCollection(o.opt("optionsEn"))
            ?: readOptionCollection(o.opt("options"))
            ?: readOptionCollection(o.opt("choices"))
            ?: readOptionCollection(o.opt("answers"))
            ?: run {
                val a = firstNonBlank(o, "option_a", "optionA", "a", "A", "opt_a")
                val b = firstNonBlank(o, "option_b", "optionB", "b", "B", "opt_b")
                val c = firstNonBlank(o, "option_c", "optionC", "c", "C", "opt_c")
                val d = firstNonBlank(o, "option_d", "optionD", "d", "D", "opt_d")
                val list = listOf(a, b, c, d)
                if (list.all { it.isNotEmpty() }) list else null
            }
            ?: return null

        val optsBn = readOptionCollection(o.opt("optionsBn")) ?: optsEn
        return optsEn to optsBn
    }

    private fun extractCorrectIndex(o: JSONObject, optsEn: List<String>, optsBn: List<String>): Int {
        // Explicit numeric index field first
        for (key in listOf("correctIndex", "correct_index", "answer_index", "answerIndex")) {
            if (o.has(key) && !o.isNull(key)) {
                val n = o.optInt(key, -1)
                if (n in 0..3) return n
            }
        }

        val rawAns = firstNonBlank(o, "correct_answer", "correctAnswer", "answer", "ans", "correct", "right_answer")
        if (rawAns.isEmpty()) return 0

        val lower = rawAns.lowercase().trim()
        when (lower) {
            "0", "a", "(a)", "a)", "option_a", "ক", "(ক)", "ক)" -> return 0
            "1", "b", "(b)", "b)", "option_b", "খ", "(খ)", "খ)" -> return 1
            "2", "c", "(c)", "c)", "option_c", "গ", "(গ)", "গ)" -> return 2
            "3", "d", "(d)", "d)", "option_d", "ঘ", "(ঘ)", "ঘ)" -> return 3
            "4" -> return 3
        }
        // Check 1-based single digit
        lower.toIntOrNull()?.let { n ->
            if (n in 1..4) return n - 1
            if (n in 0..3) return n
        }
        // Match against option text
        val matchEn = optsEn.indexOfFirst { it.equals(rawAns, ignoreCase = true) }
        if (matchEn >= 0) return matchEn
        val matchBn = optsBn.indexOfFirst { it.equals(rawAns, ignoreCase = true) }
        if (matchBn >= 0) return matchBn
        // Fallback prefix match
        if (lower.startsWith("a.") || lower.startsWith("ক.")) return 0
        if (lower.startsWith("b.") || lower.startsWith("খ.")) return 1
        if (lower.startsWith("c.") || lower.startsWith("গ.")) return 2
        if (lower.startsWith("d.") || lower.startsWith("ঘ.")) return 3
        return 0
    }

    private fun firstNonBlank(o: JSONObject, vararg keys: String): String {
        for (k in keys) {
            if (o.has(k) && !o.isNull(k)) {
                val s = o.optString(k, "").trim()
                if (s.isNotEmpty() && !s.equals("null", ignoreCase = true)) return s
            }
        }
        return ""
    }

    private fun httpGet(urlString: String, accept: String = "application/json"): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 25000
                instanceFollowRedirects = true
                setRequestProperty("Accept", accept)
                setRequestProperty("User-Agent", USER_AGENT)
            }
            if (conn.responseCode in 200..299) {
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
