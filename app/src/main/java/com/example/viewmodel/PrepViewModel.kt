package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActsRegistry
import com.example.data.AiGenResult
import com.example.data.AppStorage
import com.example.data.GeminiMcqGenerator
import com.example.data.PdfExtractResult
import com.example.data.PdfExtractor
import com.example.data.QuestionBank
import com.example.data.QuestionDeduplicator
import com.example.model.ActiveExamSession
import com.example.model.ActiveScreen
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AttemptQuestionRecord
import com.example.model.DifficultyLevel
import com.example.model.ExamAttempt
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.ExamQuestionInstance
import com.example.model.McqQuestion
import com.example.model.ParsedMcqDraft
import com.example.model.ResultFilter
import com.example.model.ShortagePrompt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

data class PrepUiState(
    val darkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val currentTab: AppTab = AppTab.HOME,
    val activeScreen: ActiveScreen = ActiveScreen.TABS,
    val allQuestions: List<McqQuestion> = QuestionBank.builtInQuestions,
    val seenQuestionIds: Set<String> = emptySet(),
    val seenFingerprints: Set<String> = emptySet(),
    val history: List<ExamAttempt> = emptyList(),
    val examConfig: ExamConfig = ExamConfig(),
    val shortagePrompt: ShortagePrompt? = null,
    val activeSession: ActiveExamSession? = null,
    val activeResult: ExamAttempt? = null,
    val resultFilter: ResultFilter = ResultFilter.ALL,
    val showSubmitConfirm: Boolean = false,
    val showNavigator: Boolean = false,
    val pdfExtracting: Boolean = false,
    val pdfFileName: String = "",
    val pdfRawText: String = "",
    val pdfScannedWarning: Boolean = false,
    val pdfDrafts: List<ParsedMcqDraft> = emptyList(),
    val pdfTargetActId: String = "cpc_1908",
    val geminiApiKey: String = "",
    val aiGenerating: Boolean = false,
    val aiLoadingText: String = "",
    val aiErrorMessage: String? = null,
    val aiMissingKeyPrompt: Boolean = false,
    val bareActPasteText: String = "",
    val bareActAiCount: Int = 10,
    val bareActAiDifficulty: DifficultyLevel = DifficultyLevel.MIXED,
    val statusMessage: String? = null
) {
    val customQuestionCount: Int get() = allQuestions.count { it.isCustom }
    val hasGeminiKey: Boolean get() = geminiApiKey.isNotBlank()

    fun unseenCountForAct(actId: String): Int =
        allQuestions.count { it.actId == actId && it.id !in seenQuestionIds }

    fun totalCountForAct(actId: String): Int =
        allQuestions.count { it.actId == actId }

    fun topicsForAct(actId: String): List<Pair<String, String>> =
        allQuestions.filter { it.actId == actId }
            .map { it.topicEn to it.topicBn }
            .distinctBy { it.first }

    fun unseenCountForTopic(actId: String, topicEn: String): Int =
        allQuestions.count { it.actId == actId && it.topicEn == topicEn && it.id !in seenQuestionIds }

    fun totalCountForTopic(actId: String, topicEn: String): Int =
        allQuestions.count { it.actId == actId && it.topicEn == topicEn }

    val totalUnseenCount: Int get() = allQuestions.count { it.id !in seenQuestionIds }
    val totalAttemptedCount: Int get() = allQuestions.count { it.id in seenQuestionIds }

    val averageScorePercent: Int
        get() = if (history.isEmpty()) 0 else history.map { it.percentage }.average().roundToInt()
}

class PrepViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AppStorage(application.applicationContext)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(PrepUiState())
    val uiState: StateFlow<PrepUiState> = _uiState.asStateFlow()

    init {
        val dark = storage.loadDarkMode()
        val lang = storage.loadLanguage()
        val seen = storage.loadSeenQuestions()
        val seenFps = storage.loadSeenFingerprints()
        val apiKey = storage.loadGeminiApiKey()
        val custom = storage.loadCustomQuestions()
        val history = storage.loadHistory()
        val lastPdf = storage.loadLastPdfText()
        _uiState.update {
            it.copy(
                darkMode = dark,
                language = lang,
                seenQuestionIds = seen,
                seenFingerprints = seenFps,
                geminiApiKey = apiKey,
                allQuestions = QuestionBank.builtInQuestions + custom,
                history = history,
                pdfRawText = lastPdf
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun clearAiError() {
        _uiState.update { it.copy(aiErrorMessage = null, aiMissingKeyPrompt = false) }
    }

    fun openSettingsForApiKey() {
        _uiState.update {
            it.copy(
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                currentTab = AppTab.ABOUT,
                activeScreen = ActiveScreen.TABS
            )
        }
    }

    fun saveGeminiApiKey(key: String) {
        val trimmed = key.trim()
        storage.saveGeminiApiKey(trimmed)
        _uiState.update {
            it.copy(
                geminiApiKey = trimmed,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                statusMessage = if (it.language.isBangla) {
                    if (trimmed.isNotEmpty()) "Gemini API Key ডিভাইসে সংরক্ষিত হয়েছে।"
                    else "Gemini API Key মুছে ফেলা হয়েছে।"
                } else {
                    if (trimmed.isNotEmpty()) "Gemini API key saved locally on this device."
                    else "Gemini API key removed."
                }
            )
        }
    }

    fun clearGeminiApiKey() {
        saveGeminiApiKey("")
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.darkMode
        storage.saveDarkMode(next)
        _uiState.update { it.copy(darkMode = next) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
        storage.saveLanguage(next)
        _uiState.update { it.copy(language = next) }
    }

    fun setLanguage(lang: AppLanguage) {
        storage.saveLanguage(lang)
        _uiState.update { it.copy(language = lang) }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, activeScreen = ActiveScreen.TABS) }
    }

    fun navigateBackToTabs() {
        stopTimer()
        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.TABS,
                activeSession = null,
                showSubmitConfirm = false,
                showNavigator = false
            )
        }
    }

    // ---- Exam Configuration ----

    fun updateExamConfig(transform: (ExamConfig) -> ExamConfig) {
        _uiState.update {
            it.copy(
                examConfig = transform(it.examConfig),
                aiErrorMessage = null,
                aiMissingKeyPrompt = false
            )
        }
    }

    fun quickOpenActExam(actId: String) {
        _uiState.update {
            it.copy(
                currentTab = AppTab.EXAMS,
                activeScreen = ActiveScreen.TABS,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                examConfig = it.examConfig.copy(
                    mode = ExamMode.FULL_ACT,
                    selectedActIds = setOf(actId),
                    selectedTopics = emptySet()
                )
            )
        }
    }

    fun quickStartFullMock() {
        val allIds = ActsRegistry.allActs.map { it.id }.toSet()
        val cfg = ExamConfig(
            mode = ExamMode.MULTI_ACT,
            selectedActIds = allIds,
            selectedTopics = emptySet(),
            questionCount = 50,
            useAllUnseen = false,
            timerMinutes = 30,
            noTimer = false,
            negativeMarking = true,
            useUnlimitedAi = false
        )
        _uiState.update { it.copy(examConfig = cfg) }
        tryStartExam(cfg)
    }

    fun startOfflineFallbackExam() {
        val cfg = _uiState.value.examConfig.copy(useUnlimitedAi = false)
        _uiState.update {
            it.copy(
                examConfig = cfg,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false
            )
        }
        tryStartExam(cfg)
    }

    fun tryStartExam(overrideConfig: ExamConfig? = null) {
        val state = _uiState.value
        val cfg = overrideConfig ?: state.examConfig
        if (state.aiGenerating) return
        if (cfg.selectedActIds.isEmpty()) {
            _uiState.update {
                it.copy(
                    statusMessage = if (it.language.isBangla) "অনুগ্রহ করে অন্তত একটি আইন নির্বাচন করুন।"
                    else "Please select at least one Act."
                )
            }
            return
        }

        if (cfg.useUnlimitedAi) {
            generateAndLaunchAiExam(cfg)
            return
        }

        val unseenPool = buildUnseenPool(state, cfg)
        val requested = if (cfg.useAllUnseen) unseenPool.size else cfg.questionCount.coerceAtLeast(1)

        if (unseenPool.isEmpty()) {
            _uiState.update {
                it.copy(
                    shortagePrompt = ShortagePrompt(
                        requested = if (cfg.useAllUnseen) 1 else requested,
                        available = 0,
                        actIds = cfg.selectedActIds
                    )
                )
            }
            return
        }

        if (!cfg.useAllUnseen && unseenPool.size < requested) {
            _uiState.update {
                it.copy(
                    shortagePrompt = ShortagePrompt(
                        requested = requested,
                        available = unseenPool.size,
                        actIds = cfg.selectedActIds
                    )
                )
            }
            return
        }

        launchExamSession(unseenPool.shuffled().take(requested), cfg, isRetake = false)
    }

    private fun generateAndLaunchAiExam(cfg: ExamConfig) {
        val state = _uiState.value
        val count = cfg.questionCount.coerceIn(1, 30)
        val actLabel = if (cfg.selectedActIds.size == 1) {
            val act = ActsRegistry.findById(cfg.selectedActIds.first())
            if (state.language.isBangla) act?.nameBn ?: "আইন" else act?.shortCode ?: "Law"
        } else {
            if (state.language.isBangla) "${cfg.selectedActIds.size}টি আইন" else "${cfg.selectedActIds.size} Acts"
        }
        val loadingMsg = if (state.language.isBangla) {
            "$actLabel থেকে ${count}টি নতুন AI প্রশ্ন তৈরি হচ্ছে..."
        } else {
            "Generating $count fresh $actLabel questions..."
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    aiGenerating = true,
                    aiLoadingText = loadingMsg,
                    aiErrorMessage = null,
                    aiMissingKeyPrompt = false
                )
            }
            val avoidSummaries = buildAvoidSummaries(state, cfg.selectedActIds)
            val focus = buildString {
                if (cfg.mode == ExamMode.TOPIC_WISE && cfg.selectedTopics.isNotEmpty()) {
                    append(cfg.selectedTopics.joinToString(", "))
                }
                if (cfg.aiSectionFocus.isNotBlank()) {
                    if (isNotEmpty()) append("; ")
                    append(cfg.aiSectionFocus.trim())
                }
            }

            when (val res = GeminiMcqGenerator.generateFreshExamQuestions(
                apiKey = state.geminiApiKey,
                actIds = cfg.selectedActIds,
                topicOrSectionFocus = focus,
                count = count,
                difficulty = cfg.aiDifficulty,
                language = state.language,
                avoidSummaries = avoidSummaries
            )) {
                is AiGenResult.Success -> {
                    val freshState = _uiState.value
                    val uniqueNew = QuestionDeduplicator.filterUnique(
                        candidates = res.questions,
                        existingQuestions = freshState.allQuestions,
                        seenFingerprints = freshState.seenFingerprints
                    )
                    if (uniqueNew.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                aiGenerating = false,
                                aiLoadingText = "",
                                aiErrorMessage = if (it.language.isBangla)
                                    "উৎপাদিত প্রশ্নগুলো পূর্বের প্রশ্নের সাথে মিলে গেছে। ভিন্ন ধারা বা টপিক লিখে আবার চেষ্টা করুন।"
                                else "Generated questions matched existing ones. Try specifying a different section/topic focus or use the offline bank."
                            )
                        }
                        return@launch
                    }

                    persistCustomQuestions(uniqueNew, announce = false)
                    _uiState.update {
                        it.copy(
                            aiGenerating = false,
                            aiLoadingText = "",
                            statusMessage = if (it.language.isBangla)
                                "${uniqueNew.size}টি নতুন অনন্য AI প্রশ্ন তৈরি ও প্রশ্নব্যাংকে সংরক্ষিত হয়েছে!"
                            else "Generated & saved ${uniqueNew.size} brand-new unique MCQs!"
                        )
                    }
                    launchExamSession(uniqueNew.shuffled(), cfg, isRetake = false)
                }

                is AiGenResult.Error -> {
                    _uiState.update {
                        it.copy(
                            aiGenerating = false,
                            aiLoadingText = "",
                            aiErrorMessage = res.message,
                            aiMissingKeyPrompt = res.isMissingKey
                        )
                    }
                }
            }
        }
    }

    private fun buildAvoidSummaries(state: PrepUiState, actIds: Set<String>): List<String> {
        return state.allQuestions
            .filter { it.actId in actIds }
            .sortedByDescending { it.id in state.seenQuestionIds || it.isCustom }
            .take(80)
            .map { q -> "${q.reference}: ${q.questionEn.take(90)}" }
    }

    fun dismissShortagePrompt() {
        _uiState.update { it.copy(shortagePrompt = null) }
    }

    fun takeRemainingUnseen() {
        val state = _uiState.value
        val cfg = state.examConfig
        val pool = buildUnseenPool(state, cfg)
        _uiState.update { it.copy(shortagePrompt = null) }
        if (pool.isNotEmpty()) {
            launchExamSession(pool.shuffled(), cfg, isRetake = false)
        }
    }

    fun resetActsAndStart() {
        val state = _uiState.value
        val prompt = state.shortagePrompt ?: return
        val clearedQuestions = state.allQuestions.filter { it.actId in prompt.actIds }
        val idsToClear = clearedQuestions.map { it.id }.toSet()
        val fpsToClear = clearedQuestions.map { QuestionDeduplicator.fingerprint(it.questionEn) }.toSet()
        val updatedSeen = state.seenQuestionIds - idsToClear
        val updatedFps = state.seenFingerprints - fpsToClear
        storage.saveSeenQuestions(updatedSeen)
        storage.saveSeenFingerprints(updatedFps)
        _uiState.update {
            it.copy(
                seenQuestionIds = updatedSeen,
                seenFingerprints = updatedFps,
                shortagePrompt = null
            )
        }
        tryStartExam(state.examConfig.copy(useUnlimitedAi = false))
    }

    private fun buildUnseenPool(state: PrepUiState, cfg: ExamConfig): List<McqQuestion> {
        return state.allQuestions.filter { q ->
            val actMatch = q.actId in cfg.selectedActIds
            val topicMatch = if (cfg.mode == ExamMode.TOPIC_WISE && cfg.selectedTopics.isNotEmpty()) {
                q.topicEn in cfg.selectedTopics
            } else true
            val unseenMatch = q.id !in state.seenQuestionIds
            actMatch && topicMatch && unseenMatch
        }
    }

    private fun launchExamSession(
        selectedQuestions: List<McqQuestion>,
        cfg: ExamConfig,
        isRetake: Boolean
    ) {
        val instances = selectedQuestions.map { q ->
            ExamQuestionInstance(
                question = q,
                optionOrder = listOf(0, 1, 2, 3).shuffled(),
                lockedDisplayIndex = null
            )
        }
        val (titleEn, titleBn) = when {
            isRetake -> "Retake Wrong Questions" to "ভুল প্রশ্নগুলোর পুনরায় পরীক্ষা"
            cfg.useUnlimitedAi -> "Fresh AI Bare Act Exam (${selectedQuestions.size})" to "নতুন AI মূল আইন পরীক্ষা (${selectedQuestions.size})"
            cfg.mode == ExamMode.MULTI_ACT && cfg.selectedActIds.size == ActsRegistry.allActs.size ->
                "Full 7-Law Mock Exam" to "পূর্ণাঙ্গ ৭-আইন মক পরীক্ষা"
            cfg.mode == ExamMode.MULTI_ACT ->
                "Multi-Act Exam (${cfg.selectedActIds.size} Acts)" to "মাল্টি-অ্যাক্ট পরীক্ষা (${cfg.selectedActIds.size}টি আইন)"
            cfg.mode == ExamMode.TOPIC_WISE -> {
                val act = ActsRegistry.findById(cfg.selectedActIds.firstOrNull() ?: "")
                val code = act?.shortCode ?: "Law"
                "$code Topic Exam" to "${act?.nameBn ?: "আইন"} — অধ্যায় ভিত্তিক"
            }
            else -> {
                val act = ActsRegistry.findById(cfg.selectedActIds.firstOrNull() ?: "")
                (act?.nameEn ?: "Full Act Exam") to (act?.nameBn ?: "সম্পূর্ণ আইন পরীক্ষা")
            }
        }
        val totalSecs = if (cfg.noTimer) 0 else cfg.timerMinutes.coerceAtLeast(1) * 60
        val session = ActiveExamSession(
            sessionId = UUID.randomUUID().toString(),
            titleEn = titleEn,
            titleBn = titleBn,
            config = cfg,
            questions = instances,
            currentIndex = 0,
            remainingSeconds = totalSecs,
            elapsedSeconds = 0,
            isRetakeWrongOnly = isRetake
        )
        _uiState.update {
            it.copy(
                activeSession = session,
                activeScreen = ActiveScreen.EXAM_RUN,
                showSubmitConfirm = false,
                showNavigator = false
            )
        }
        startTimer(noTimer = cfg.noTimer)
    }

    private fun startTimer(noTimer: Boolean) {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeSession ?: break
                val newElapsed = session.elapsedSeconds + 1
                if (noTimer) {
                    _uiState.update {
                        it.copy(activeSession = session.copy(elapsedSeconds = newElapsed))
                    }
                } else {
                    val newRem = (session.remainingSeconds - 1).coerceAtLeast(0)
                    _uiState.update {
                        it.copy(
                            activeSession = session.copy(
                                remainingSeconds = newRem,
                                elapsedSeconds = newElapsed
                            )
                        )
                    }
                    if (newRem <= 0) {
                        submitExam()
                        break
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    // ---- Strict One-Click Lock-In Rule ----

    fun lockOption(questionIndex: Int, displayOptionIndex: Int) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val target = session.questions.getOrNull(questionIndex) ?: return@update state
            // CRITICAL: Once locked, CANNOT change, undo, deselect, or remove!
            if (target.isLocked) return@update state
            val updatedQuestions = session.questions.toMutableList()
            updatedQuestions[questionIndex] = target.copy(lockedDisplayIndex = displayOptionIndex)
            state.copy(activeSession = session.copy(questions = updatedQuestions))
        }
    }

    fun goToQuestion(index: Int) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val safe = index.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
            state.copy(activeSession = session.copy(currentIndex = safe), showNavigator = false)
        }
    }

    fun nextQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.currentIndex < session.questions.lastIndex) {
            goToQuestion(session.currentIndex + 1)
        }
    }

    fun prevQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.currentIndex > 0) {
            goToQuestion(session.currentIndex - 1)
        }
    }

    fun setShowNavigator(show: Boolean) {
        _uiState.update { it.copy(showNavigator = show) }
    }

    fun setShowSubmitConfirm(show: Boolean) {
        _uiState.update { it.copy(showSubmitConfirm = show) }
    }

    fun submitExam() {
        stopTimer()
        val state = _uiState.value
        val session = state.activeSession ?: return

        val records = session.questions.map { inst ->
            AttemptQuestionRecord(
                questionId = inst.question.id,
                actId = inst.question.actId,
                topicEn = inst.question.topicEn,
                topicBn = inst.question.topicBn,
                questionEn = inst.question.questionEn,
                questionBn = inst.question.questionBn,
                optionsEn = inst.question.optionsEn,
                optionsBn = inst.question.optionsBn,
                correctIndex = inst.question.correctIndex,
                optionOrder = inst.optionOrder,
                lockedDisplayIndex = inst.lockedDisplayIndex,
                reference = inst.question.reference,
                explanationEn = inst.question.explanationEn,
                explanationBn = inst.question.explanationBn
            )
        }
        val correct = records.count { it.isCorrect }
        val wrong = records.count { it.isWrong }
        val unanswered = records.count { !it.isAnswered }
        val negEnabled = session.config.negativeMarking
        val deducted = if (negEnabled) wrong * 0.25 else 0.0
        val finalScore = (correct - deducted)
        val percentage = if (records.isEmpty()) 0.0
        else ((finalScore / records.size) * 100.0).coerceAtLeast(0.0)
        val attempt = ExamAttempt(
            id = session.sessionId,
            timestampMillis = System.currentTimeMillis(),
            titleEn = session.titleEn,
            titleBn = session.titleBn,
            mode = session.config.mode,
            totalQuestions = records.size,
            correctCount = correct,
            wrongCount = wrong,
            unansweredCount = unanswered,
            negativeMarkingEnabled = negEnabled,
            negativeMarksDeducted = deducted,
            finalScore = finalScore,
            percentage = percentage,
            passed = percentage >= 50.0,
            timeTakenSeconds = session.elapsedSeconds,
            records = records,
            isRetakeWrongOnly = session.isRetakeWrongOnly
        )

        // Record both question IDs and normalized SHA-256 text fingerprints (unless retake wrong-only mode)
        val (updatedSeen, updatedFps) = if (session.isRetakeWrongOnly) {
            state.seenQuestionIds to state.seenFingerprints
        } else {
            val newSeen = state.seenQuestionIds + records.map { it.questionId }
            val newFps = state.seenFingerprints + records.map { QuestionDeduplicator.fingerprint(it.questionEn) }
            storage.saveSeenQuestions(newSeen)
            storage.saveSeenFingerprints(newFps)
            newSeen to newFps
        }

        val updatedHistory = listOf(attempt) + state.history
        storage.saveHistory(updatedHistory)

        _uiState.update {
            it.copy(
                seenQuestionIds = updatedSeen,
                seenFingerprints = updatedFps,
                history = updatedHistory,
                activeSession = null,
                activeResult = attempt,
                resultFilter = ResultFilter.ALL,
                activeScreen = ActiveScreen.EXAM_RESULT,
                showSubmitConfirm = false,
                showNavigator = false
            )
        }
    }

    // ---- Results & History ----

    fun setResultFilter(filter: ResultFilter) {
        _uiState.update { it.copy(resultFilter = filter) }
    }

    fun openAttemptReview(attempt: ExamAttempt) {
        _uiState.update {
            it.copy(
                activeResult = attempt,
                resultFilter = ResultFilter.ALL,
                activeScreen = ActiveScreen.EXAM_RESULT
            )
        }
    }

    fun retakeWrongQuestions(attempt: ExamAttempt) {
        val wrongQuestions = attempt.records.filter { it.isWrong }.map { rec ->
            McqQuestion(
                id = rec.questionId,
                actId = rec.actId,
                topicEn = rec.topicEn,
                topicBn = rec.topicBn,
                questionEn = rec.questionEn,
                questionBn = rec.questionBn,
                optionsEn = rec.optionsEn,
                optionsBn = rec.optionsBn,
                correctIndex = rec.correctIndex,
                reference = rec.reference,
                explanationEn = rec.explanationEn,
                explanationBn = rec.explanationBn
            )
        }
        if (wrongQuestions.isEmpty()) return
        val cfg = ExamConfig(
            mode = ExamMode.MULTI_ACT,
            selectedActIds = wrongQuestions.map { it.actId }.toSet(),
            questionCount = wrongQuestions.size,
            timerMinutes = (wrongQuestions.size).coerceAtLeast(5),
            noTimer = true,
            negativeMarking = attempt.negativeMarkingEnabled
        )
        launchExamSession(wrongQuestions.shuffled(), cfg, isRetake = true)
    }

    fun deleteHistoryItem(attemptId: String) {
        val updated = _uiState.value.history.filterNot { it.id == attemptId }
        storage.saveHistory(updated)
        _uiState.update { it.copy(history = updated) }
    }

    fun clearAllHistory() {
        storage.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    // ---- Reset Attempted Questions ----

    fun resetSeenForAct(actId: String) {
        val state = _uiState.value
        val toRemoveQ = state.allQuestions.filter { it.actId == actId }
        val toRemoveIds = toRemoveQ.map { it.id }.toSet()
        val toRemoveFps = toRemoveQ.map { QuestionDeduplicator.fingerprint(it.questionEn) }.toSet()
        val updated = state.seenQuestionIds - toRemoveIds
        val updatedFps = state.seenFingerprints - toRemoveFps
        storage.saveSeenQuestions(updated)
        storage.saveSeenFingerprints(updatedFps)
        val actName = ActsRegistry.findById(actId)?.let {
            if (state.language.isBangla) it.nameBn else it.shortCode
        } ?: actId
        _uiState.update {
            it.copy(
                seenQuestionIds = updated,
                seenFingerprints = updatedFps,
                statusMessage = if (it.language.isBangla) "$actName-এর ইতিহাস রিসেট হয়েছে।"
                else "Attempted history reset for $actName."
            )
        }
    }

    fun resetAllSeen() {
        storage.saveSeenQuestions(emptySet())
        storage.saveSeenFingerprints(emptySet())
        _uiState.update {
            it.copy(
                seenQuestionIds = emptySet(),
                seenFingerprints = emptySet(),
                statusMessage = if (it.language.isBangla) "সব আইনের সমাধানকৃত প্রশ্ন রিসেট হয়েছে।"
                else "All attempted questions have been reset."
            )
        }
    }

    // ---- JSON Import / Export ----

    fun importQuestionsFromJsonUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>().applicationContext
                val raw = context.contentResolver.openInputStream(uri)?.use {
                    it.bufferedReader(Charsets.UTF_8).readText()
                } ?: return@launch
                val parsed = storage.parseQuestionsJson(raw, markCustom = true)
                if (parsed.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            statusMessage = if (it.language.isBangla) "বৈধ কোনো প্রশ্ন পাওয়া যায়নি।"
                            else "No valid MCQs found in the JSON file."
                        )
                    }
                    return@launch
                }
                addCustomQuestions(parsed)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        statusMessage = if (it.language.isBangla) "JSON পড়তে ত্রুটি: ${e.localizedMessage}"
                        else "Invalid JSON format: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun exportAllQuestionsToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>().applicationContext
                val json = storage.exportQuestionsToJson(_uiState.value.allQuestions)
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                }
                _uiState.update {
                    it.copy(
                        statusMessage = if (it.language.isBangla) "সফলভাবে প্রশ্নব্যাংক এক্সপোর্ট হয়েছে।"
                        else "Question bank exported successfully."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(statusMessage = "Export failed: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun addCustomQuestions(newQuestions: List<McqQuestion>) {
        persistCustomQuestions(newQuestions, announce = true)
    }

    private fun persistCustomQuestions(newQuestions: List<McqQuestion>, announce: Boolean) {
        val state = _uiState.value
        val existingIds = state.allQuestions.map { it.id }.toSet()
        val uniqueNew = newQuestions.filter { it.id !in existingIds }
        val existingCustom = state.allQuestions.filter { it.isCustom }
        val mergedCustom = existingCustom + uniqueNew
        storage.saveCustomQuestions(mergedCustom)
        _uiState.update {
            it.copy(
                allQuestions = QuestionBank.builtInQuestions + mergedCustom,
                statusMessage = if (announce) {
                    if (it.language.isBangla) "${uniqueNew.size}টি নতুন প্রশ্ন প্রশ্নব্যাংকে যুক্ত হয়েছে!"
                    else "Added ${uniqueNew.size} new MCQs to the bank!"
                } else it.statusMessage
            )
        }
    }

    // ---- PDF Import, Smart Extractor & Bare Act AI Generator ----

    fun setPdfTargetAct(actId: String) {
        _uiState.update { state ->
            state.copy(
                pdfTargetActId = actId,
                pdfDrafts = state.pdfDrafts.map { it.copy(actId = actId) }
            )
        }
    }

    fun setBareActPasteText(text: String) {
        _uiState.update { it.copy(bareActPasteText = text, aiErrorMessage = null, aiMissingKeyPrompt = false) }
    }

    fun setBareActAiCount(count: Int) {
        _uiState.update { it.copy(bareActAiCount = count.coerceIn(1, 25)) }
    }

    fun setBareActAiDifficulty(diff: DifficultyLevel) {
        _uiState.update { it.copy(bareActAiDifficulty = diff) }
    }

    fun useLoadedPdfTextForAi() {
        val pdfText = _uiState.value.pdfRawText
        if (pdfText.isNotBlank()) {
            _uiState.update {
                it.copy(
                    bareActPasteText = pdfText.take(18000),
                    aiErrorMessage = null,
                    aiMissingKeyPrompt = false
                )
            }
        }
    }

    fun generateMcqsFromBareAct() {
        val state = _uiState.value
        if (state.aiGenerating) return
        val sourceText = state.bareActPasteText.ifBlank { state.pdfRawText }.trim()
        if (sourceText.length < 25) {
            _uiState.update {
                it.copy(
                    aiErrorMessage = if (it.language.isBangla)
                        "প্রথমে একটি Bare Act PDF আপলোড করুন অথবা অন্তত একটি ধারার টেক্সট পেস্ট করুন।"
                    else "Please upload a Bare Act PDF or paste at least a short section text first."
                )
            }
            return
        }
        val actName = ActsRegistry.findById(state.pdfTargetActId)?.let {
            if (state.language.isBangla) it.nameBn else it.shortCode
        } ?: state.pdfTargetActId
        val loadingMsg = if (state.language.isBangla) {
            "$actName টেক্সট থেকে ${state.bareActAiCount}টি নতুন MCQ তৈরি হচ্ছে..."
        } else {
            "Generating ${state.bareActAiCount} MCQs from $actName text..."
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    aiGenerating = true,
                    aiLoadingText = loadingMsg,
                    aiErrorMessage = null,
                    aiMissingKeyPrompt = false
                )
            }
            val avoidSummaries = buildAvoidSummaries(state, setOf(state.pdfTargetActId))
            when (val res = GeminiMcqGenerator.generateFromBareActText(
                apiKey = state.geminiApiKey,
                targetActId = state.pdfTargetActId,
                bareActExcerpt = sourceText,
                count = state.bareActAiCount,
                difficulty = state.bareActAiDifficulty,
                avoidSummaries = avoidSummaries
            )) {
                is AiGenResult.Success -> {
                    val freshState = _uiState.value
                    val uniqueNew = QuestionDeduplicator.filterUnique(
                        candidates = res.questions,
                        existingQuestions = freshState.allQuestions,
                        seenFingerprints = freshState.seenFingerprints
                    )
                    persistCustomQuestions(uniqueNew, announce = false)
                    _uiState.update {
                        it.copy(
                            aiGenerating = false,
                            aiLoadingText = "",
                            statusMessage = if (it.language.isBangla)
                                "Bare Act থেকে ${uniqueNew.size}টি নতুন অনন্য MCQ প্রশ্নব্যাংকে সংরক্ষিত হয়েছে!"
                            else "Saved ${uniqueNew.size} unique MCQs generated from your Bare Act text!"
                        )
                    }
                }

                is AiGenResult.Error -> {
                    _uiState.update {
                        it.copy(
                            aiGenerating = false,
                            aiLoadingText = "",
                            aiErrorMessage = res.message,
                            aiMissingKeyPrompt = res.isMissingKey
                        )
                    }
                }
            }
        }
    }

    fun importPdfFromUri(uri: Uri, displayName: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    pdfExtracting = true,
                    pdfScannedWarning = false,
                    pdfFileName = displayName,
                    pdfDrafts = emptyList()
                )
            }
            val res = PdfExtractor.extractFromUri(
                context = getApplication<Application>().applicationContext,
                uri = uri,
                defaultActId = _uiState.value.pdfTargetActId,
                fileName = displayName
            )
            when (res) {
                is PdfExtractResult.Success -> {
                    storage.saveLastPdfText(res.rawText)
                    _uiState.update {
                        it.copy(
                            pdfExtracting = false,
                            pdfRawText = res.rawText,
                            bareActPasteText = res.rawText.take(18000),
                            pdfDrafts = res.drafts,
                            pdfScannedWarning = false,
                            statusMessage = if (it.language.isBangla)
                                "${res.drafts.size}টি MCQ শনাক্ত হয়েছে (স্টাডি রিডার বা AI জেনারেটর ব্যবহার করুন)"
                            else "Extracted ${res.drafts.size} MCQ draft(s). Text loaded for Reader & AI Generator."
                        )
                    }
                }
                is PdfExtractResult.ScannedOrEmpty -> {
                    _uiState.update {
                        it.copy(
                            pdfExtracting = false,
                            pdfScannedWarning = true,
                            pdfDrafts = emptyList()
                        )
                    }
                }
                is PdfExtractResult.Error -> {
                    _uiState.update {
                        it.copy(
                            pdfExtracting = false,
                            statusMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun toggleDraftSelected(draftId: String) {
        _uiState.update { state ->
            state.copy(
                pdfDrafts = state.pdfDrafts.map {
                    if (it.id == draftId) it.copy(selected = !it.selected) else it
                }
            )
        }
    }

    fun updateDraft(updated: ParsedMcqDraft) {
        _uiState.update { state ->
            state.copy(
                pdfDrafts = state.pdfDrafts.map { if (it.id == updated.id) updated else it }
            )
        }
    }

    fun saveSelectedPdfDrafts() {
        val selected = _uiState.value.pdfDrafts.filter { it.selected }
        if (selected.isEmpty()) return
        val converted = selected.map { d ->
            McqQuestion(
                id = d.id,
                actId = d.actId,
                topicEn = d.topicEn.ifBlank { "PDF Imported" },
                topicBn = d.topicEn.ifBlank { "PDF ইমপোর্ট" },
                questionEn = d.questionText,
                questionBn = d.questionText,
                optionsEn = d.options,
                optionsBn = d.options,
                correctIndex = d.correctIndex.coerceIn(0, 3),
                reference = d.reference.ifBlank { "PDF Import" },
                explanationEn = d.explanation.ifBlank { "Imported from PDF study material." },
                explanationBn = d.explanation.ifBlank { "PDF স্টাডি ম্যাটেরিয়াল থেকে সংগৃহীত।" },
                isCustom = true
            )
        }
        addCustomQuestions(converted)
        _uiState.update { it.copy(pdfDrafts = it.pdfDrafts.filterNot { d -> d.selected }) }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
