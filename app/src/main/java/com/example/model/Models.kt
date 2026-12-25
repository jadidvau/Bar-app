package com.example.model

enum class AppLanguage(val code: String) {
    EN("en"),
    BN("bn");

    val isBangla: Boolean get() = this == BN
}

enum class AppTab {
    HOME,
    BANK,
    EXAMS,
    HISTORY,
    ABOUT
}

enum class ActiveScreen {
    TABS,
    MORE_JOBS,
    LAW_AI,
    DAILY_GK,
    STUDY_MODE,
    PDF_IMPORT,
    EXAM_RUN,
    EXAM_RESULT
}

enum class ExamMode {
    TOPIC_WISE,
    FULL_ACT,
    MULTI_ACT
}

enum class DifficultyLevel {
    MIXED,
    EASY,
    MEDIUM,
    HARD
}

enum class PerformanceMode(val id: String) {
    AUTO("auto"),
    ULTRA_SMOOTH("ultra"),
    BATTERY_SAVER("battery");

    companion object {
        fun fromId(raw: String?): PerformanceMode =
            entries.firstOrNull { it.id == raw } ?: AUTO
    }
}

enum class ThemeMode(val id: String) {
    AUTO("auto"),
    LIGHT("light"),
    DARK("dark");

    fun next(): ThemeMode = when (this) {
        AUTO -> LIGHT
        LIGHT -> DARK
        DARK -> AUTO
    }

    companion object {
        fun fromId(raw: String?): ThemeMode =
            entries.firstOrNull { it.id == raw } ?: AUTO
    }
}

fun String.containsBanglaScript(): Boolean {
    if (isEmpty()) return false
    val bnCount = count { it in '\u0980'..'\u09FF' }
    return bnCount >= 2 || bnCount.toFloat() / length.coerceAtLeast(1) >= 0.15f
}

enum class ExamTrack(val defaultNegativePenalty: Double) {
    BAR_COUNCIL(0.25),
    BCS_PRELIM(0.50),
    BANK_JOB(0.25),
    POLICE_SI(0.25),
    CUSTOM_JOBS(0.25)
}

data class CustomJobTrack(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val shortEn: String,
    val shortBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val subjects: List<LawAct>,
    val defaultQuestions: Int = 100,
    val defaultTimerMins: Int = 60,
    val negativePenalty: Double = 0.25,
    val isTemplate: Boolean = true
)

enum class BankCategory(
    val id: String,
    val labelEn: String,
    val labelBn: String,
    val shortEn: String,
    val shortBn: String
) {
    BANGLADESH_BANK(
        id = "BANGLADESH_BANK",
        labelEn = "Bangladesh Bank (AD / Officer / Cash)",
        labelBn = "বাংলাদেশ ব্যাংক (AD / অফিসার / ক্যাশ)",
        shortEn = "BB",
        shortBn = "বাংলাদেশ ব্যাংক"
    ),
    COMBINED_BANK(
        id = "COMBINED_BANK",
        labelEn = "Combined Bank (SO / Officer / Cash / IT)",
        labelBn = "সমন্বিত ব্যাংক (SO / অফিসার / ক্যাশ / IT)",
        shortEn = "Combined",
        shortBn = "সমন্বিত"
    ),
    STATE_OWNED(
        id = "STATE_OWNED",
        labelEn = "State-Owned Banks (Sonali / Janata / Agrani / Rupali / BKB / RAKUB)",
        labelBn = "রাষ্ট্রায়ত্ত ব্যাংক (সোনালী/জনতা/অগ্রণী/রূপালী/BKB/RAKUB)",
        shortEn = "State Bank",
        shortBn = "রাষ্ট্রায়ত্ত"
    ),
    PRIVATE_BANK(
        id = "PRIVATE_BANK",
        labelEn = "Private Commercial Banks",
        labelBn = "বেসরকারি বাণিজ্যিক ব্যাংক",
        shortEn = "Private",
        shortBn = "বেসরকারি"
    );

    companion object {
        fun fromId(raw: String): BankCategory? {
            val clean = raw.trim().uppercase()
            return entries.firstOrNull {
                it.name == clean || it.id == clean
            } ?: when {
                clean.contains("BANGLADESH BANK") || clean == "BB" -> BANGLADESH_BANK
                clean.contains("COMBINED") -> COMBINED_BANK
                clean.contains("STATE") || clean.contains("SONALI") || clean.contains("JANATA") ||
                    clean.contains("AGRANI") || clean.contains("RUPALI") || clean.contains("BKB") ||
                    clean.contains("RAKUB") -> STATE_OWNED
                clean.contains("PRIVATE") -> PRIVATE_BANK
                else -> null
            }
        }
    }
}

enum class ResultFilter {
    ALL,
    WRONG,
    CORRECT,
    UNANSWERED
}

data class LawAct(
    val id: String,
    val shortCode: String,
    val nameEn: String,
    val nameBn: String,
    val year: Int,
    val marksWeight: Int
)

data class McqQuestion(
    val id: String,
    val actId: String,
    val topicEn: String,
    val topicBn: String,
    val questionEn: String,
    val questionBn: String,
    val optionsEn: List<String>,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val reference: String,
    val explanationEn: String,
    val explanationBn: String,
    val isCustom: Boolean = false,
    val track: ExamTrack = ExamTrack.BAR_COUNCIL,
    val bcsBatch: String = "",
    val bankCategory: String = "",
    val examTag: String = ""
)

/**
 * Represents one question inside an active or completed exam with shuffled option order.
 * optionOrder[displayPos] gives the original index in McqQuestion.optionsEn/Bn.
 */
data class ExamQuestionInstance(
    val question: McqQuestion,
    val optionOrder: List<Int>,
    val lockedDisplayIndex: Int? = null
) {
    val isLocked: Boolean get() = lockedDisplayIndex != null
    val selectedOriginalIndex: Int? get() = lockedDisplayIndex?.let { optionOrder.getOrNull(it) }
    val isCorrect: Boolean get() = selectedOriginalIndex == question.correctIndex
    val isWrong: Boolean get() = lockedDisplayIndex != null && !isCorrect
    val correctDisplayIndex: Int get() = optionOrder.indexOf(question.correctIndex).coerceAtLeast(0)
}

data class ExamConfig(
    val track: ExamTrack = ExamTrack.BAR_COUNCIL,
    val mode: ExamMode = ExamMode.FULL_ACT,
    val selectedActIds: Set<String> = setOf("cpc_1908"),
    val selectedTopics: Set<String> = emptySet(),
    val selectedBcsBatches: Set<String> = emptySet(),
    val selectedBankCategories: Set<String> = emptySet(),
    val questionCount: Int = 20,
    val useAllUnseen: Boolean = false,
    val timerMinutes: Int = 15,
    val noTimer: Boolean = false,
    val negativeMarking: Boolean = true,
    val negativePenalty: Double = 0.25,
    val useUnlimitedAi: Boolean = false,
    val aiDifficulty: DifficultyLevel = DifficultyLevel.MIXED,
    val aiSectionFocus: String = ""
)

data class ActiveExamSession(
    val sessionId: String,
    val titleEn: String,
    val titleBn: String,
    val config: ExamConfig,
    val questions: List<ExamQuestionInstance>,
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val isRetakeWrongOnly: Boolean = false,
    val startedAtMillis: Long = System.currentTimeMillis()
) {
    val answeredCount: Int get() = questions.count { it.isLocked }
    val unansweredCount: Int get() = questions.size - answeredCount
}

data class AttemptQuestionRecord(
    val questionId: String,
    val actId: String,
    val topicEn: String,
    val topicBn: String,
    val questionEn: String,
    val questionBn: String,
    val optionsEn: List<String>,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val optionOrder: List<Int>,
    val lockedDisplayIndex: Int?,
    val reference: String,
    val explanationEn: String,
    val explanationBn: String,
    val sourceLabel: String = ""
) {
    val isAnswered: Boolean get() = lockedDisplayIndex != null
    val selectedOriginalIndex: Int? get() = lockedDisplayIndex?.let { optionOrder.getOrNull(it) }
    val isCorrect: Boolean get() = selectedOriginalIndex == correctIndex
    val isWrong: Boolean get() = lockedDisplayIndex != null && !isCorrect
    val correctDisplayIndex: Int get() = optionOrder.indexOf(correctIndex).coerceAtLeast(0)
    val resolvedSource: String get() = sanitizeSourceLabel(sourceLabel.ifBlank { reference }, topicEn, topicBn, preferBn = false)

    val isMissingExplanation: Boolean
        get() = isBoilerplateExplanation(explanationEn) && isBoilerplateExplanation(explanationBn)

    fun isQuestionBangla(appLanguageIsBn: Boolean): Boolean {
        val enHasBn = questionEn.containsBanglaScript()
        val bnHasBn = questionBn.containsBanglaScript()
        return appLanguageIsBn || (enHasBn && bnHasBn) || (questionEn.isBlank() && bnHasBn)
    }

    fun displayExplanation(appLanguageIsBn: Boolean): String {
        val preferBn = isQuestionBangla(appLanguageIsBn)
        val cleanEn = explanationEn.trim().takeUnless { isBoilerplateExplanation(it) }.orEmpty()
        val cleanBn = explanationBn.trim().takeUnless { isBoilerplateExplanation(it) }.orEmpty()
        return if (preferBn) {
            cleanBn.ifBlank { cleanEn }
        } else {
            cleanEn.ifBlank { cleanBn }
        }
    }

    fun cleanSource(preferBn: Boolean, unitShortEn: String = "", unitShortBn: String = ""): String {
        val raw = sourceLabel.ifBlank { reference }
        val isBcs = actId.startsWith("bcs_") ||
            raw.contains("bcs", ignoreCase = true) ||
            raw.contains("canonical", ignoreCase = true)
        return sanitizeSourceLabel(
            raw = raw,
            subjectEn = unitShortEn.ifBlank { topicEn },
            subjectBn = unitShortBn.ifBlank { unitShortEn.ifBlank { topicBn } },
            preferBn = preferBn,
            isBcsTrack = isBcs
        )
    }
}

private val BOILERPLATE_EXPLANATION_PHRASES = listOf(
    "বিসিএস প্রিলিমিনারি বিগত বছরের প্রশ্নব্যাংক থেকে সংগৃহীত",
    "বিগত বছরের প্রশ্নব্যাংক থেকে সংগৃহীত",
    "প্রশ্নব্যাংক থেকে সংগৃহীত",
    "ফাইল থেকে সংগৃহীত",
    "ম্যাটেরিয়াল থেকে সংগৃহীত",
    "থেকে সংগৃহীত",
    "collected from",
    "verified from bcs",
    "past-year archive",
    "imported from csv",
    "imported from pdf",
    "no explanation",
    "explanation not available"
)

fun isBoilerplateExplanation(raw: String?): Boolean {
    val t = raw?.trim().orEmpty()
    if (t.length < 25) return true
    val lower = t.lowercase()
    if (lower in setOf("n/a", "none", "null", "na", "-", "—")) return true
    return BOILERPLATE_EXPLANATION_PHRASES.any { lower.contains(it) }
}

private val RAW_FILENAME_PATTERNS = listOf(
    "canonical_merged",
    "canonical",
    "merged_file",
    ".json",
    ".csv",
    ".txt",
    "dataset/",
    "all_questions",
    "bcs_gh_",
    "raw_file"
)

fun sanitizeSourceLabel(
    raw: String?,
    subjectEn: String = "",
    subjectBn: String = "",
    preferBn: Boolean = false,
    isBcsTrack: Boolean = false
): String {
    val cleaned = raw?.trim().orEmpty()
    val lower = cleaned.lowercase()
    val looksLikeFilename = RAW_FILENAME_PATTERNS.any { lower.contains(it) } ||
        (cleaned.count { it == '_' } >= 2 && !cleaned.contains(' ')) ||
        cleaned.equals("bcs archive", ignoreCase = true) ||
        cleaned.equals("general", ignoreCase = true) ||
        cleaned.isBlank()

    // Extract BCS batch number if present (e.g., 45th BCS)
    val bcsMatch = Regex("""\b([1-5]0|[1-4][0-9])(?:th|st|nd|rd)?\s*BCS\b""", RegexOption.IGNORE_CASE).find(cleaned)
        ?: Regex("""\b([1-5]0|[1-4][0-9])(?:th|st|nd|rd)\b""", RegexOption.IGNORE_CASE).find(cleaned)

    val subj = if (preferBn) {
        subjectBn.ifBlank { subjectEn }.trim()
    } else {
        subjectEn.ifBlank { subjectBn }.trim()
    }

    if (bcsMatch != null && (looksLikeFilename || lower.contains("canonical") || lower.contains(".json"))) {
        val batchNum = bcsMatch.groupValues[1]
        val batchLabel = if (preferBn) "${batchNum}তম বিসিএস" else "${batchNum}th BCS"
        return if (subj.isNotBlank()) "$batchLabel • $subj" else batchLabel
    }

    if (looksLikeFilename) {
        val prefix = when {
            isBcsTrack -> if (preferBn) "বিসিএস প্রিলিমিনারি" else "BCS Preliminary"
            else -> if (preferBn) "পরীক্ষার উৎস" else "Exam Archive"
        }
        return if (subj.isNotBlank()) "$prefix • $subj" else prefix
    }

    // Strip stray filename fragments even if mixed with valid text
    val stripped = cleaned
        .replace(Regex("""canonical_merged_file""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""\.json\b""", RegexOption.IGNORE_CASE), "")
        .replace(Regex("""^\s*[•\-|,]+\s*"""), "")
        .replace(Regex("""\s*[•\-|,]+\s*$"""), "")
        .trim()
    return stripped.ifBlank {
        val prefix = if (isBcsTrack) {
            if (preferBn) "বিসিএস প্রিলিমিনারি" else "BCS Preliminary"
        } else {
            if (preferBn) "পরীক্ষার উৎস" else "Exam Archive"
        }
        if (subj.isNotBlank()) "$prefix • $subj" else prefix
    }
}

data class ExamAttempt(
    val id: String,
    val timestampMillis: Long,
    val titleEn: String,
    val titleBn: String,
    val mode: ExamMode,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val unansweredCount: Int,
    val negativeMarkingEnabled: Boolean,
    val negativeMarksDeducted: Double,
    val finalScore: Double,
    val percentage: Double,
    val passed: Boolean,
    val timeTakenSeconds: Int,
    val records: List<AttemptQuestionRecord>,
    val isRetakeWrongOnly: Boolean = false,
    val track: ExamTrack = ExamTrack.BAR_COUNCIL,
    val negativePenaltyPerWrong: Double = 0.25
)

data class ParsedMcqDraft(
    val id: String,
    val actId: String,
    val topicEn: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val reference: String,
    val explanation: String,
    val selected: Boolean = true
)

data class ShortagePrompt(
    val requested: Int,
    val available: Int,
    val actIds: Set<String>,
    val track: ExamTrack = ExamTrack.BAR_COUNCIL
)

data class CloudSyncState(
    val isSyncing: Boolean = false,
    val statusText: String = "",
    val addedCount: Int = 0,
    val totalSynced: Int = 0,
    val filesDone: Int = 0,
    val filesTotal: Int = 0,
    val lastSyncedAtMillis: Long = 0L,
    val errorMessage: String? = null
)
