package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActsRegistry
import com.example.data.AiGenResult
import com.example.data.AppStorage
import com.example.data.BcsRegistry
import com.example.data.CloudSyncResult
import com.example.data.CloudSyncService
import com.example.data.GeminiMcqGenerator
import com.example.data.PdfExtractResult
import com.example.data.PdfExtractor
import com.example.data.QuestionBank
import com.example.data.QuestionDeduplicator
import com.example.data.questions.BcsSeedQuestions
import com.example.model.ActiveExamSession
import com.example.model.ActiveScreen
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AttemptQuestionRecord
import com.example.model.CloudSyncState
import com.example.model.DifficultyLevel
import com.example.model.ExamAttempt
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.ExamQuestionInstance
import com.example.model.ExamTrack
import com.example.model.McqQuestion
import com.example.model.ParsedMcqDraft
import com.example.model.ResultFilter
import com.example.model.ShortagePrompt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt

data class PrepUiState(
    val darkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val currentTab: AppTab = AppTab.HOME,
    val activeScreen: ActiveScreen = ActiveScreen.TABS,
    val activeTrack: ExamTrack = ExamTrack.BAR_COUNCIL,
    // Bar Council Track
    val allQuestions: List<McqQuestion> = QuestionBank.builtInQuestions,
    val seenQuestionIds: Set<String> = emptySet(),
    val seenFingerprints: Set<String> = emptySet(),
    val history: List<ExamAttempt> = emptyList(),
    // BCS Preliminary Track (10th–50th BCS, 10 BPSC Subjects)
    val bcsQuestions: List<McqQuestion> = BcsSeedQuestions.questions,
    val bcsSeenQuestionIds: Set<String> = emptySet(),
    val bcsSeenFingerprints: Set<String> = emptySet(),
    val bcsHistory: List<ExamAttempt> = emptyList(),
    val historyTrackFilter: ExamTrack = ExamTrack.BAR_COUNCIL,
    // Auto-Sync & AI Auto-Add
    val cloudSync: CloudSyncState = CloudSyncState(),
    val autoAddGenerating: Boolean = false,
    val autoAddStatusText: String = "",
    val autoAddCount: Int = 20,
    val autoAddTargetId: String = "ALL",
    val autoAddError: String? = null,
    val autoAddMissingKey: Boolean = false,
    // Exam Setup / Session
    val examConfig: ExamConfig = ExamConfig(),
    val shortagePrompt: ShortagePrompt? = null,
    val activeSession: ActiveExamSession? = null,
    val activeResult: ExamAttempt? = null,
    val resultFilter: ResultFilter = ResultFilter.ALL,
    val showSubmitConfirm: Boolean = false,
    val showNavigator: Boolean = false,
    // PDF Import & AI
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
    val bcsSyncedQuestionCount: Int get() = bcsQuestions.count { it.isCustom }
    val hasGeminiKey: Boolean get() = geminiApiKey.isNotBlank()

    fun questionsForTrack(track: ExamTrack): List<McqQuestion> =
        if (track == ExamTrack.BCS_PRELIM) bcsQuestions else allQuestions

    fun seenIdsForTrack(track: ExamTrack): Set<String> =
        if (track == ExamTrack.BCS_PRELIM) bcsSeenQuestionIds else seenQuestionIds

    fun seenFpsForTrack(track: ExamTrack): Set<String> =
        if (track == ExamTrack.BCS_PRELIM) bcsSeenFingerprints else seenFingerprints

    fun historyForTrack(track: ExamTrack): List<ExamAttempt> =
        if (track == ExamTrack.BCS_PRELIM) bcsHistory else history

    val activeQuestions: List<McqQuestion> get() = questionsForTrack(activeTrack)
    val activeSeenIds: Set<String> get() = seenIdsForTrack(activeTrack)
    val activeHistory: List<ExamAttempt> get() = historyForTrack(activeTrack)

    fun availableBcsBatches(): List<String> =
        bcsQuestions.map { it.bcsBatch }
            .filter { it.isNotBlank() && !it.equals("Starter Bank", ignoreCase = true) }
            .distinct()
            .sortedByDescending { label ->
                Regex("""\d+""").find(label)?.value?.toIntOrNull() ?: 0
            }

    fun unseenCountForUnit(unitId: String, track: ExamTrack = activeTrack): Int {
        val qs = questionsForTrack(track)
        val seen = seenIdsForTrack(track)
        return qs.count { it.actId == unitId && it.id !in seen }
    }

    fun totalCountForUnit(unitId: String, track: ExamTrack = activeTrack): Int =
        questionsForTrack(track).count { it.actId == unitId }

    fun unseenCountForAct(actId: String): Int = unseenCountForUnit(actId, ExamTrack.BAR_COUNCIL)
    fun totalCountForAct(actId: String): Int = totalCountForUnit(actId, ExamTrack.BAR_COUNCIL)

    fun topicsForUnit(unitId: String, track: ExamTrack = activeTrack): List<Pair<String, String>> =
        questionsForTrack(track)
            .filter { it.actId == unitId }
            .map { it.topicEn to it.topicBn }
            .distinctBy { it.first }

    fun unseenCountForTopic(unitId: String, topicEn: String, track: ExamTrack = activeTrack): Int {
        val seen = seenIdsForTrack(track)
        return questionsForTrack(track).count { it.actId == unitId && it.topicEn == topicEn && it.id !in seen }
    }

    fun totalCountForTopic(unitId: String, topicEn: String, track: ExamTrack = activeTrack): Int =
        questionsForTrack(track).count { it.actId == unitId && it.topicEn == topicEn }

    val totalUnseenCount: Int
        get() = activeQuestions.count { it.id !in activeSeenIds }

    val totalAttemptedCount: Int
        get() = activeQuestions.count { it.id in activeSeenIds }

    val averageScorePercent: Int
        get() = if (activeHistory.isEmpty()) 0 else activeHistory.map { it.percentage }.average().roundToInt()

    val barTotalUnseen: Int get() = allQuestions.count { it.id !in seenQuestionIds }
    val bcsTotalUnseen: Int get() = bcsQuestions.count { it.id !in bcsSeenQuestionIds }
}

class PrepViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AppStorage(application.applicationContext)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(PrepUiState())
    val uiState: StateFlow<PrepUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val dark = storage.loadDarkMode()
            val lang = storage.loadLanguage()
            val seen = storage.loadSeenQuestions()
            val seenFps = storage.loadSeenFingerprints()
            val apiKey = storage.loadGeminiApiKey()
            val (custom, history, lastPdf, bcsSaved, bcsSeen, bcsSeenFps, bcsHist, bcsLastSync) =
                withContext(Dispatchers.IO) {
                    LoadSnapshot(
                        custom = storage.loadCustomQuestions(),
                        history = storage.loadHistory(),
                        lastPdf = storage.loadLastPdfText(),
                        bcsSaved = storage.loadBcsQuestions(),
                        bcsSeen = storage.loadBcsSeenQuestions(),
                        bcsSeenFps = storage.loadBcsSeenFingerprints(),
                        bcsHist = storage.loadBcsHistory(),
                        bcsLastSync = storage.loadBcsLastSyncMillis()
                    )
                }

            val mergedBcs = mergeUniqueById(BcsSeedQuestions.questions, bcsSaved)
            _uiState.update {
                it.copy(
                    darkMode = dark,
                    language = lang,
                    seenQuestionIds = seen,
                    seenFingerprints = seenFps,
                    geminiApiKey = apiKey,
                    allQuestions = QuestionBank.builtInQuestions + custom,
                    history = history,
                    bcsQuestions = mergedBcs,
                    bcsSeenQuestionIds = bcsSeen,
                    bcsSeenFingerprints = bcsSeenFps,
                    bcsHistory = bcsHist,
                    pdfRawText = lastPdf,
                    cloudSync = it.cloudSync.copy(
                        totalSynced = bcsSaved.size,
                        lastSyncedAtMillis = bcsLastSync
                    )
                )
            }

            // First-launch silent auto-fetch when BCS synced bank is still empty
            if (bcsSaved.isEmpty()) {
                syncBcsCloudBank(silentIfOffline = true)
            }
        }
    }

    private data class LoadSnapshot(
        val custom: List<McqQuestion>,
        val history: List<ExamAttempt>,
        val lastPdf: String,
        val bcsSaved: List<McqQuestion>,
        val bcsSeen: Set<String>,
        val bcsSeenFps: Set<String>,
        val bcsHist: List<ExamAttempt>,
        val bcsLastSync: Long
    )

    private fun mergeUniqueById(base: List<McqQuestion>, extra: List<McqQuestion>): List<McqQuestion> {
        val seenIds = base.map { it.id }.toMutableSet()
        val out = base.toMutableList()
        extra.forEach { q ->
            if (seenIds.add(q.id)) out.add(q)
        }
        return out
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun clearAiError() {
        _uiState.update {
            it.copy(
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                autoAddError = null,
                autoAddMissingKey = false
            )
        }
    }

    fun openSettingsForApiKey() {
        _uiState.update {
            it.copy(
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                autoAddError = null,
                autoAddMissingKey = false,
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
                autoAddError = null,
                autoAddMissingKey = false,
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

    fun clearGeminiApiKey() = saveGeminiApiKey("")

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
        _uiState.update {
            it.copy(
                currentTab = tab,
                activeScreen = ActiveScreen.TABS,
                historyTrackFilter = if (tab == AppTab.HISTORY) it.activeTrack else it.historyTrackFilter
            )
        }
    }

    fun setHistoryTrackFilter(track: ExamTrack) {
        _uiState.update { it.copy(historyTrackFilter = track) }
    }

    fun selectTrack(track: ExamTrack) {
        if (_uiState.value.activeTrack == track) return
        val defaultUnit = if (track == ExamTrack.BCS_PRELIM) "bcs_bd_affairs" else "cpc_1908"
        _uiState.update { state ->
            state.copy(
                activeTrack = track,
                historyTrackFilter = track,
                autoAddTargetId = "ALL",
                autoAddError = null,
                autoAddMissingKey = false,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                examConfig = ExamConfig(
                    track = track,
                    mode = ExamMode.MULTI_ACT,
                    selectedActIds = if (track == ExamTrack.BCS_PRELIM) BcsRegistry.allSubjectIds else ActsRegistry.allActs.map { it.id }.toSet(),
                    selectedTopics = emptySet(),
                    selectedBcsBatches = emptySet(),
                    questionCount = if (track == ExamTrack.BCS_PRELIM) 50 else 20,
                    timerMinutes = if (track == ExamTrack.BCS_PRELIM) 30 else 15,
                    negativeMarking = true,
                    negativePenalty = track.defaultNegativePenalty,
                    useUnlimitedAi = false
                ),
                pdfTargetActId = if (track == ExamTrack.BAR_COUNCIL) state.pdfTargetActId else defaultUnit
            )
        }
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

    // ---- Cloud Auto-Sync (SangbitDas/bcs-console GitHub Dataset) ----

    fun syncBcsCloudBank(silentIfOffline: Boolean = false) {
        if (_uiState.value.cloudSync.isSyncing) return
        viewModelScope.launch {
            val isBn = _uiState.value.language.isBangla
            _uiState.update {
                it.copy(
                    cloudSync = it.cloudSync.copy(
                        isSyncing = true,
                        addedCount = 0,
                        errorMessage = null,
                        statusText = if (isBn) "১০ম–৫০তম বিসিএস প্রশ্ন সিঙ্ক হচ্ছে..."
                        else "Syncing 10th–50th BCS Questions..."
                    )
                )
            }

            val startState = _uiState.value
            val result = CloudSyncService.syncBcsFromGitHub(
                existingQuestions = startState.bcsQuestions,
                seenFingerprints = emptySet(),
                onProgress = { prog ->
                    _uiState.update { s ->
                        val bn = s.language.isBangla
                        s.copy(
                            cloudSync = s.cloudSync.copy(
                                isSyncing = true,
                                filesDone = prog.filesDone,
                                filesTotal = prog.filesTotal,
                                addedCount = prog.addedSoFar,
                                statusText = if (bn) {
                                    "১০ম–৫০তম বিসিএস সিঙ্ক হচ্ছে... ${prog.addedSoFar}টি যুক্ত (${prog.filesDone}/${prog.filesTotal})"
                                } else {
                                    "Syncing 10th–50th BCS Questions... ${prog.addedSoFar} added (${prog.filesDone}/${prog.filesTotal})"
                                }
                            )
                        )
                    }
                }
            )

            when (result) {
                is CloudSyncResult.Success -> {
                    val now = System.currentTimeMillis()
                    val currentCustom = _uiState.value.bcsQuestions.filter { it.isCustom }
                    val mergedCustom = mergeUniqueById(currentCustom, result.addedQuestions)
                    withContext(Dispatchers.IO) {
                        storage.saveBcsQuestions(mergedCustom)
                        storage.saveBcsLastSyncMillis(now)
                    }
                    val allMerged = mergeUniqueById(BcsSeedQuestions.questions, mergedCustom)
                    _uiState.update { s ->
                        val bn = s.language.isBangla
                        val doneMsg = if (result.addedQuestions.isNotEmpty()) {
                            if (bn) "সিঙ্ক সম্পন্ন! ${result.addedQuestions.size}টি নতুন বিসিএস প্রশ্ন যুক্ত হয়েছে।"
                            else "Sync complete! ${result.addedQuestions.size} new BCS questions added offline."
                        } else {
                            if (bn) "প্রশ্নব্যাংক হালনাগাদ আছে (${mergedCustom.size}টি সিঙ্ককৃত)।"
                            else "Question bank is up to date (${mergedCustom.size} synced)."
                        }
                        s.copy(
                            bcsQuestions = allMerged,
                            cloudSync = CloudSyncState(
                                isSyncing = false,
                                statusText = doneMsg,
                                addedCount = result.addedQuestions.size,
                                totalSynced = mergedCustom.size,
                                filesDone = result.filesFetched,
                                filesTotal = result.filesTotal,
                                lastSyncedAtMillis = now,
                                errorMessage = null
                            ),
                            statusMessage = if (!silentIfOffline || result.addedQuestions.isNotEmpty()) doneMsg else s.statusMessage
                        )
                    }
                }

                is CloudSyncResult.Error -> {
                    _uiState.update { s ->
                        s.copy(
                            cloudSync = s.cloudSync.copy(
                                isSyncing = false,
                                statusText = "",
                                errorMessage = if (silentIfOffline) null else result.message
                            ),
                            statusMessage = if (silentIfOffline) s.statusMessage else result.message
                        )
                    }
                }
            }
        }
    }

    // ---- AI Auto-Find & Auto-Add Engine (Bar Council & BCS) ----

    fun setAutoAddCount(count: Int) {
        _uiState.update { it.copy(autoAddCount = count.coerceIn(5, 50)) }
    }

    fun setAutoAddTargetId(targetId: String) {
        _uiState.update { it.copy(autoAddTargetId = targetId) }
    }

    fun autoFindAndAddQuestions(
        track: ExamTrack = _uiState.value.activeTrack,
        targetId: String = _uiState.value.autoAddTargetId,
        count: Int = _uiState.value.autoAddCount
    ) {
        val state = _uiState.value
        if (state.autoAddGenerating) return

        val targetIds = if (targetId == "ALL" || targetId.isBlank()) {
            if (track == ExamTrack.BCS_PRELIM) BcsRegistry.allSubjectIds
            else ActsRegistry.allActs.map { it.id }.toSet()
        } else {
            setOf(targetId)
        }

        val targetLabel = if (targetId == "ALL" || targetId.isBlank()) {
            if (state.language.isBangla) {
                if (track == ExamTrack.BCS_PRELIM) "সব ১০টি বিসিএস বিষয়" else "সব ৭টি মূল আইন"
            } else {
                if (track == ExamTrack.BCS_PRELIM) "All 10 BCS Subjects" else "All 7 Core Acts"
            }
        } else {
            val unit = BcsRegistry.findUnitAnywhere(targetId)
            if (state.language.isBangla) unit?.nameBn ?: targetId else unit?.shortCode ?: targetId
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    autoAddGenerating = true,
                    autoAddError = null,
                    autoAddMissingKey = false,
                    autoAddStatusText = if (it.language.isBangla) {
                        "$targetLabel থেকে ${count}টি নতুন প্রশ্ন খোঁজা ও যুক্ত করা হচ্ছে..."
                    } else {
                        "Finding & adding $count fresh $targetLabel questions..."
                    }
                )
            }

            val existing = state.questionsForTrack(track)
            val avoidSummaries = buildAvoidSummaries(existing, state.seenIdsForTrack(track), targetIds)
            val result = GeminiMcqGenerator.generateAutoAddQuestions(
                apiKey = state.geminiApiKey,
                track = track,
                targetIds = targetIds,
                topicOrSectionFocus = "",
                count = count,
                difficulty = DifficultyLevel.MIXED,
                language = state.language,
                avoidSummaries = avoidSummaries,
                onBatchProgress = { done, total ->
                    _uiState.update { s ->
                        s.copy(
                            autoAddStatusText = if (s.language.isBangla) {
                                "$targetLabel থেকে নতুন প্রশ্ন তৈরি হচ্ছে ($done/$total)..."
                            } else {
                                "Auto-adding fresh $targetLabel MCQs ($done/$total)..."
                            }
                        )
                    }
                }
            )

            when (result) {
                is AiGenResult.Success -> {
                    val freshState = _uiState.value
                    val uniqueNew = QuestionDeduplicator.filterUnique(
                        candidates = result.questions,
                        existingQuestions = freshState.questionsForTrack(track),
                        seenFingerprints = freshState.seenFpsForTrack(track)
                    )
                    if (uniqueNew.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                autoAddGenerating = false,
                                autoAddStatusText = "",
                                autoAddError = if (it.language.isBangla)
                                    "প্রাপ্ত প্রশ্নগুলো আগের প্রশ্নের সাথে মিলে গেছে। আবার চেষ্টা করুন।"
                                else "Incoming questions matched existing items. Try again for a fresh batch."
                            )
                        }
                        return@launch
                    }

                    if (track == ExamTrack.BCS_PRELIM) {
                        val existingCustom = freshState.bcsQuestions.filter { it.isCustom }
                        val mergedCustom = mergeUniqueById(existingCustom, uniqueNew)
                        withContext(Dispatchers.IO) {
                            storage.saveBcsQuestions(mergedCustom)
                        }
                        val allMerged = mergeUniqueById(BcsSeedQuestions.questions, mergedCustom)
                        _uiState.update {
                            it.copy(
                                bcsQuestions = allMerged,
                                cloudSync = it.cloudSync.copy(totalSynced = mergedCustom.size),
                                autoAddGenerating = false,
                                autoAddStatusText = "",
                                shortagePrompt = null,
                                statusMessage = if (it.language.isBangla)
                                    "${uniqueNew.size}টি নতুন বিসিএস প্রশ্ন স্বয়ংক্রিয়ভাবে যুক্ত ও সংরক্ষিত হয়েছে!"
                                else "Auto-added ${uniqueNew.size} unique BCS questions offline!"
                            )
                        }
                    } else {
                        persistCustomQuestions(uniqueNew, announce = false)
                        _uiState.update {
                            it.copy(
                                autoAddGenerating = false,
                                autoAddStatusText = "",
                                shortagePrompt = null,
                                statusMessage = if (it.language.isBangla)
                                    "${uniqueNew.size}টি নতুন বার কাউন্সিল প্রশ্ন যুক্ত ও সংরক্ষিত হয়েছে!"
                                else "Auto-added ${uniqueNew.size} unique Bar Council questions offline!"
                            )
                        }
                    }
                }

                is AiGenResult.Error -> {
                    _uiState.update {
                        it.copy(
                            autoAddGenerating = false,
                            autoAddStatusText = "",
                            autoAddError = result.message,
                            autoAddMissingKey = result.isMissingKey
                        )
                    }
                }
            }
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

    fun quickOpenActExam(unitId: String) {
        val track = _uiState.value.activeTrack
        _uiState.update {
            it.copy(
                currentTab = AppTab.EXAMS,
                activeScreen = ActiveScreen.TABS,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                examConfig = it.examConfig.copy(
                    track = track,
                    mode = ExamMode.FULL_ACT,
                    selectedActIds = setOf(unitId),
                    selectedTopics = emptySet(),
                    negativePenalty = track.defaultNegativePenalty
                )
            )
        }
    }

    fun quickStartFullMock() {
        val track = _uiState.value.activeTrack
        if (track == ExamTrack.BCS_PRELIM) {
            quickStartBcsOfficialMock()
        } else {
            val allIds = ActsRegistry.allActs.map { it.id }.toSet()
            val cfg = ExamConfig(
                track = ExamTrack.BAR_COUNCIL,
                mode = ExamMode.MULTI_ACT,
                selectedActIds = allIds,
                selectedTopics = emptySet(),
                questionCount = 50,
                useAllUnseen = false,
                timerMinutes = 30,
                noTimer = false,
                negativeMarking = true,
                negativePenalty = 0.25,
                useUnlimitedAi = false
            )
            _uiState.update { it.copy(examConfig = cfg) }
            tryStartExam(cfg)
        }
    }

    fun quickStartBcsOfficialMock() {
        val allIds = BcsRegistry.allSubjectIds
        val state = _uiState.value
        val unseenTotal = state.bcsQuestions.count { it.id !in state.bcsSeenQuestionIds }
        val cfg = ExamConfig(
            track = ExamTrack.BCS_PRELIM,
            mode = ExamMode.MULTI_ACT,
            selectedActIds = allIds,
            selectedTopics = emptySet(),
            selectedBcsBatches = emptySet(),
            questionCount = if (unseenTotal in 1..199) unseenTotal else 200,
            useAllUnseen = false,
            timerMinutes = 120,
            noTimer = false,
            negativeMarking = true,
            negativePenalty = 0.50,
            useUnlimitedAi = false
        )
        _uiState.update { it.copy(activeTrack = ExamTrack.BCS_PRELIM, examConfig = cfg) }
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
        if (state.aiGenerating || state.autoAddGenerating) return
        if (cfg.selectedActIds.isEmpty()) {
            _uiState.update {
                it.copy(
                    statusMessage = if (it.language.isBangla) {
                        if (cfg.track == ExamTrack.BCS_PRELIM) "অনুগ্রহ করে অন্তত একটি বিষয় নির্বাচন করুন।"
                        else "অনুগ্রহ করে অন্তত একটি আইন নির্বাচন করুন।"
                    } else {
                        if (cfg.track == ExamTrack.BCS_PRELIM) "Please select at least one subject."
                        else "Please select at least one Act."
                    }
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

        if (unseenPool.isEmpty() || (!cfg.useAllUnseen && unseenPool.size < requested)) {
            _uiState.update {
                it.copy(
                    shortagePrompt = ShortagePrompt(
                        requested = if (cfg.useAllUnseen) 1 else requested,
                        available = unseenPool.size,
                        actIds = cfg.selectedActIds,
                        track = cfg.track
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
        val unitLabel = if (cfg.selectedActIds.size == 1) {
            val unit = BcsRegistry.findUnitAnywhere(cfg.selectedActIds.first())
            if (state.language.isBangla) unit?.nameBn ?: "বিষয়" else unit?.shortCode ?: "Topic"
        } else {
            if (state.language.isBangla) "${cfg.selectedActIds.size}টি বিষয়" else "${cfg.selectedActIds.size} Units"
        }
        val loadingMsg = if (state.language.isBangla) {
            "$unitLabel থেকে ${count}টি নতুন AI প্রশ্ন তৈরি হচ্ছে..."
        } else {
            "Generating $count fresh $unitLabel questions..."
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
            val avoidSummaries = buildAvoidSummaries(
                state.questionsForTrack(cfg.track),
                state.seenIdsForTrack(cfg.track),
                cfg.selectedActIds
            )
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
                avoidSummaries = avoidSummaries,
                track = cfg.track
            )) {
                is AiGenResult.Success -> {
                    val freshState = _uiState.value
                    val uniqueNew = QuestionDeduplicator.filterUnique(
                        candidates = res.questions,
                        existingQuestions = freshState.questionsForTrack(cfg.track),
                        seenFingerprints = freshState.seenFpsForTrack(cfg.track)
                    )
                    if (uniqueNew.isEmpty()) {
                        _uiState.update {
                            it.copy(
                                aiGenerating = false,
                                aiLoadingText = "",
                                aiErrorMessage = if (it.language.isBangla)
                                    "উৎপাদিত প্রশ্নগুলো পূর্বের প্রশ্নের সাথে মিলে গেছে। ভিন্ন ধারা বা টপিক লিখে আবার চেষ্টা করুন।"
                                else "Generated questions matched existing ones. Try specifying a different focus or use the offline bank."
                            )
                        }
                        return@launch
                    }

                    if (cfg.track == ExamTrack.BCS_PRELIM) {
                        val existingCustom = freshState.bcsQuestions.filter { it.isCustom }
                        val mergedCustom = mergeUniqueById(existingCustom, uniqueNew)
                        withContext(Dispatchers.IO) { storage.saveBcsQuestions(mergedCustom) }
                        _uiState.update {
                            it.copy(
                                bcsQuestions = mergeUniqueById(BcsSeedQuestions.questions, mergedCustom),
                                cloudSync = it.cloudSync.copy(totalSynced = mergedCustom.size)
                            )
                        }
                    } else {
                        persistCustomQuestions(uniqueNew, announce = false)
                    }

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

    private fun buildAvoidSummaries(
        pool: List<McqQuestion>,
        seenIds: Set<String>,
        unitIds: Set<String>
    ): List<String> {
        return pool
            .filter { it.actId in unitIds }
            .sortedByDescending { it.id in seenIds || it.isCustom }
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
        resetSeenUnits(prompt.actIds, prompt.track)
        _uiState.update { it.copy(shortagePrompt = null) }
        tryStartExam(state.examConfig.copy(useUnlimitedAi = false))
    }

    private fun buildUnseenPool(state: PrepUiState, cfg: ExamConfig): List<McqQuestion> {
        val pool = state.questionsForTrack(cfg.track)
        val seen = state.seenIdsForTrack(cfg.track)
        return pool.filter { q ->
            val unitMatch = q.actId in cfg.selectedActIds
            val topicMatch = if (cfg.mode == ExamMode.TOPIC_WISE && cfg.selectedTopics.isNotEmpty()) {
                q.topicEn in cfg.selectedTopics
            } else true
            val batchMatch = if (cfg.track == ExamTrack.BCS_PRELIM && cfg.selectedBcsBatches.isNotEmpty()) {
                q.bcsBatch in cfg.selectedBcsBatches
            } else true
            val unseenMatch = q.id !in seen
            unitMatch && topicMatch && batchMatch && unseenMatch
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
            cfg.useUnlimitedAi && cfg.track == ExamTrack.BCS_PRELIM ->
                "Fresh AI BCS Exam (${selectedQuestions.size})" to "নতুন AI বিসিএস পরীক্ষা (${selectedQuestions.size})"
            cfg.useUnlimitedAi ->
                "Fresh AI Bare Act Exam (${selectedQuestions.size})" to "নতুন AI মূল আইন পরীক্ষা (${selectedQuestions.size})"
            cfg.track == ExamTrack.BCS_PRELIM && cfg.mode == ExamMode.MULTI_ACT && cfg.selectedActIds.size == BcsRegistry.allSubjects.size ->
                "BCS Prelim Mock (${selectedQuestions.size})" to "বিসিএস প্রিলি মক (${selectedQuestions.size})"
            cfg.track == ExamTrack.BCS_PRELIM -> {
                val subj = BcsRegistry.findById(cfg.selectedActIds.firstOrNull() ?: "")
                (subj?.nameEn ?: "BCS Practice") to (subj?.nameBn ?: "বিসিএস অনুশীলন")
            }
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
                    _uiState.update { it.copy(activeSession = session.copy(elapsedSeconds = newElapsed)) }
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
        if (session.currentIndex < session.questions.lastIndex) goToQuestion(session.currentIndex + 1)
    }

    fun prevQuestion() {
        val session = _uiState.value.activeSession ?: return
        if (session.currentIndex > 0) goToQuestion(session.currentIndex - 1)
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
        val track = session.config.track
        val penaltyPerWrong = session.config.negativePenalty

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
        val deducted = if (negEnabled) wrong * penaltyPerWrong else 0.0
        val finalScore = correct - deducted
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
            isRetakeWrongOnly = session.isRetakeWrongOnly,
            track = track,
            negativePenaltyPerWrong = penaltyPerWrong
        )

        if (track == ExamTrack.BCS_PRELIM) {
            val (updatedSeen, updatedFps) = if (session.isRetakeWrongOnly) {
                state.bcsSeenQuestionIds to state.bcsSeenFingerprints
            } else {
                val newSeen = state.bcsSeenQuestionIds + records.map { it.questionId }
                val newFps = state.bcsSeenFingerprints + records.map { QuestionDeduplicator.fingerprint(it.questionEn) }
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveBcsSeenQuestions(newSeen)
                    storage.saveBcsSeenFingerprints(newFps)
                }
                newSeen to newFps
            }
            val updatedHistory = listOf(attempt) + state.bcsHistory
            viewModelScope.launch(Dispatchers.IO) { storage.saveBcsHistory(updatedHistory) }
            _uiState.update {
                it.copy(
                    bcsSeenQuestionIds = updatedSeen,
                    bcsSeenFingerprints = updatedFps,
                    bcsHistory = updatedHistory,
                    activeSession = null,
                    activeResult = attempt,
                    resultFilter = ResultFilter.ALL,
                    activeScreen = ActiveScreen.EXAM_RESULT,
                    showSubmitConfirm = false,
                    showNavigator = false
                )
            }
        } else {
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
                explanationBn = rec.explanationBn,
                track = attempt.track
            )
        }
        if (wrongQuestions.isEmpty()) return
        val cfg = ExamConfig(
            track = attempt.track,
            mode = ExamMode.MULTI_ACT,
            selectedActIds = wrongQuestions.map { it.actId }.toSet(),
            questionCount = wrongQuestions.size,
            timerMinutes = wrongQuestions.size.coerceAtLeast(5),
            noTimer = true,
            negativeMarking = attempt.negativeMarkingEnabled,
            negativePenalty = attempt.negativePenaltyPerWrong
        )
        launchExamSession(wrongQuestions.shuffled(), cfg, isRetake = true)
    }

    fun deleteHistoryItem(attemptId: String, track: ExamTrack = _uiState.value.historyTrackFilter) {
        if (track == ExamTrack.BCS_PRELIM) {
            val updated = _uiState.value.bcsHistory.filterNot { it.id == attemptId }
            viewModelScope.launch(Dispatchers.IO) { storage.saveBcsHistory(updated) }
            _uiState.update { it.copy(bcsHistory = updated) }
        } else {
            val updated = _uiState.value.history.filterNot { it.id == attemptId }
            storage.saveHistory(updated)
            _uiState.update { it.copy(history = updated) }
        }
    }

    fun clearAllHistory(track: ExamTrack = _uiState.value.historyTrackFilter) {
        if (track == ExamTrack.BCS_PRELIM) {
            viewModelScope.launch(Dispatchers.IO) { storage.saveBcsHistory(emptyList()) }
            _uiState.update { it.copy(bcsHistory = emptyList()) }
        } else {
            storage.saveHistory(emptyList())
            _uiState.update { it.copy(history = emptyList()) }
        }
    }

    // ---- Reset Attempted Questions (Track-Scoped) ----

    private fun resetSeenUnits(unitIds: Set<String>, track: ExamTrack) {
        val state = _uiState.value
        val toRemoveQ = state.questionsForTrack(track).filter { it.actId in unitIds }
        val toRemoveIds = toRemoveQ.map { it.id }.toSet()
        val toRemoveFps = toRemoveQ.map { QuestionDeduplicator.fingerprint(it.questionEn) }.toSet()
        if (track == ExamTrack.BCS_PRELIM) {
            val updated = state.bcsSeenQuestionIds - toRemoveIds
            val updatedFps = state.bcsSeenFingerprints - toRemoveFps
            viewModelScope.launch(Dispatchers.IO) {
                storage.saveBcsSeenQuestions(updated)
                storage.saveBcsSeenFingerprints(updatedFps)
            }
            _uiState.update { it.copy(bcsSeenQuestionIds = updated, bcsSeenFingerprints = updatedFps) }
        } else {
            val updated = state.seenQuestionIds - toRemoveIds
            val updatedFps = state.seenFingerprints - toRemoveFps
            storage.saveSeenQuestions(updated)
            storage.saveSeenFingerprints(updatedFps)
            _uiState.update { it.copy(seenQuestionIds = updated, seenFingerprints = updatedFps) }
        }
    }

    fun resetSeenForAct(actId: String) {
        val track = if (actId in BcsRegistry.allSubjectIds) ExamTrack.BCS_PRELIM else ExamTrack.BAR_COUNCIL
        resetSeenUnits(setOf(actId), track)
        val unitName = BcsRegistry.findUnitAnywhere(actId)?.let {
            if (_uiState.value.language.isBangla) it.nameBn else it.shortCode
        } ?: actId
        _uiState.update {
            it.copy(
                statusMessage = if (it.language.isBangla) "$unitName-এর ইতিহাস রিসেট হয়েছে।"
                else "Attempted history reset for $unitName."
            )
        }
    }

    fun resetAllSeen(track: ExamTrack = _uiState.value.activeTrack) {
        if (track == ExamTrack.BCS_PRELIM) {
            viewModelScope.launch(Dispatchers.IO) {
                storage.saveBcsSeenQuestions(emptySet())
                storage.saveBcsSeenFingerprints(emptySet())
            }
            _uiState.update {
                it.copy(
                    bcsSeenQuestionIds = emptySet(),
                    bcsSeenFingerprints = emptySet(),
                    statusMessage = if (it.language.isBangla) "বিসিএসের সব সমাধানকৃত প্রশ্ন রিসেট হয়েছে।"
                    else "All BCS attempted questions have been reset."
                )
            }
        } else {
            storage.saveSeenQuestions(emptySet())
            storage.saveSeenFingerprints(emptySet())
            _uiState.update {
                it.copy(
                    seenQuestionIds = emptySet(),
                    seenFingerprints = emptySet(),
                    statusMessage = if (it.language.isBangla) "সব আইনের সমাধানকৃত প্রশ্ন রিসেট হয়েছে।"
                    else "All Bar Council attempted questions have been reset."
                )
            }
        }
    }

    // ---- JSON / CSV Import & Export ----

    fun importQuestionsFromJsonUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>().applicationContext
                val raw = context.contentResolver.openInputStream(uri)?.use {
                    it.bufferedReader(Charsets.UTF_8).readText()
                } ?: return@launch
                val track = _uiState.value.activeTrack
                val trimmed = raw.trim()
                val parsed = if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
                    storage.parseQuestionsJson(trimmed, markCustom = true, defaultTrack = track)
                } else {
                    storage.parseQuestionsCsv(trimmed, defaultTrack = track)
                }
                if (parsed.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            statusMessage = if (it.language.isBangla) "বৈধ কোনো প্রশ্ন পাওয়া যায়নি।"
                            else "No valid MCQs found in the selected file."
                        )
                    }
                    return@launch
                }
                val bcsIncoming = parsed.filter { it.track == ExamTrack.BCS_PRELIM }
                val barIncoming = parsed.filter { it.track == ExamTrack.BAR_COUNCIL }
                if (bcsIncoming.isNotEmpty()) {
                    val fresh = QuestionDeduplicator.filterUnique(
                        bcsIncoming,
                        _uiState.value.bcsQuestions,
                        emptySet()
                    )
                    val mergedCustom = mergeUniqueById(_uiState.value.bcsQuestions.filter { it.isCustom }, fresh)
                    withContext(Dispatchers.IO) { storage.saveBcsQuestions(mergedCustom) }
                    _uiState.update {
                        it.copy(
                            bcsQuestions = mergeUniqueById(BcsSeedQuestions.questions, mergedCustom),
                            cloudSync = it.cloudSync.copy(totalSynced = mergedCustom.size),
                            statusMessage = if (it.language.isBangla) "${fresh.size}টি নতুন বিসিএস প্রশ্ন যুক্ত হয়েছে!"
                            else "Imported ${fresh.size} unique BCS questions!"
                        )
                    }
                }
                if (barIncoming.isNotEmpty()) {
                    addCustomQuestions(barIncoming)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        statusMessage = if (it.language.isBangla) "ফাইল পড়তে ত্রুটি: ${e.localizedMessage}"
                        else "Invalid JSON/CSV format: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun exportAllQuestionsToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>().applicationContext
                val json = withContext(Dispatchers.IO) {
                    storage.exportQuestionsToJson(_uiState.value.activeQuestions)
                }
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
                _uiState.update { it.copy(statusMessage = "Export failed: ${e.localizedMessage}") }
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
            val avoidSummaries = buildAvoidSummaries(state.allQuestions, state.seenQuestionIds, setOf(state.pdfTargetActId))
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
                isCustom = true,
                track = ExamTrack.BAR_COUNCIL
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
