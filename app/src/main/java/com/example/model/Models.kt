package com.example.model

enum class AppLanguage(val code: String) {
    EN("en"),
    BN("bn");

    val isBangla: Boolean get() = this == BN
}

enum class AppTab {
    HOME,
    EXAMS,
    PDF_IMPORT,
    HISTORY,
    ABOUT
}

enum class ActiveScreen {
    TABS,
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

enum class ExamTrack(val defaultNegativePenalty: Double) {
    BAR_COUNCIL(0.25),
    BCS_PRELIM(0.50)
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
    val bcsBatch: String = ""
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
    val explanationBn: String
) {
    val isAnswered: Boolean get() = lockedDisplayIndex != null
    val selectedOriginalIndex: Int? get() = lockedDisplayIndex?.let { optionOrder.getOrNull(it) }
    val isCorrect: Boolean get() = selectedOriginalIndex == correctIndex
    val isWrong: Boolean get() = lockedDisplayIndex != null && !isCorrect
    val correctDisplayIndex: Int get() = optionOrder.indexOf(correctIndex).coerceAtLeast(0)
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
