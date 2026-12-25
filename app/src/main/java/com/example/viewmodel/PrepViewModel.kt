package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActsRegistry
import com.example.data.AiGenResult
import com.example.data.AiProviderRouter
import com.example.data.AiRawResult
import com.example.data.AmbientWeatherSnapshot
import com.example.data.ApiKeyTestResult
import com.example.data.ApkUpdatePhase
import com.example.data.ApkUpdateProgress
import com.example.data.AppStorage
import com.example.data.AppUpdateInfo
import com.example.data.AppVersion
import com.example.data.BcsRegistry
import com.example.data.CloudSyncResult
import com.example.data.CloudSyncService
import com.example.data.DailyGkFetchResult
import com.example.data.DailyGkService
import com.example.data.ExplainResult
import com.example.data.GeminiMcqGenerator
import com.example.data.InAppApkUpdater
import com.example.data.InstallLaunchResult
import com.example.data.LawAiResult
import com.example.data.LawAiService
import com.example.data.PdfExtractResult
import com.example.data.PdfExtractor
import com.example.data.QuestionBank
import com.example.data.QuestionDeduplicator
import com.example.data.UpdateCheckResult
import com.example.data.UpdateChecker
import com.example.data.WeatherLocationService
import com.example.data.bank.BankQuestionBank
import com.example.data.bank.BankRegistry
import com.example.data.jobs.MoreJobsRegistry
import com.example.data.police_si.PoliceSiQuestionBank
import com.example.data.police_si.PoliceSiRegistry
import com.example.data.questions.BcsSeedQuestions
import com.example.model.ActiveExamSession
import com.example.model.ActiveScreen
import com.example.model.AiProvider
import com.example.model.AiProviderConfig
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AttemptQuestionRecord
import com.example.model.BankCategory
import com.example.model.CloudSyncState
import com.example.model.CustomJobTrack
import com.example.model.DailyGkArticle
import com.example.model.DailyGkCategory
import com.example.model.DailyGkDayArchive
import com.example.model.DailyGkTab
import com.example.model.DifficultyLevel
import com.example.model.ExamAttempt
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.ExamQuestionInstance
import com.example.model.ExamTrack
import com.example.model.LawAct
import com.example.model.LawAiEntry
import com.example.model.LawAiFilter
import com.example.model.McqQuestion
import com.example.model.ParsedMcqDraft
import com.example.model.PerformanceMode
import com.example.model.ResultFilter
import com.example.model.ShortagePrompt
import com.example.model.ThemeMode
import com.example.model.containsBanglaScript
import com.example.model.isBoilerplateExplanation
import com.example.model.sanitizeSourceLabel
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
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val ambientWeather: AmbientWeatherSnapshot = AmbientWeatherSnapshot(),
    val ambientWeatherLoading: Boolean = false,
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
    // Bangladesh Bank Job Track (6 Core Subjects, 4 Bank Categories)
    val bankQuestions: List<McqQuestion> = BankQuestionBank.builtInQuestions,
    val bankSeenQuestionIds: Set<String> = emptySet(),
    val bankSeenFingerprints: Set<String> = emptySet(),
    val bankHistory: List<ExamAttempt> = emptyList(),
    // Bangladesh Police SI Track (5 Subjects, 110 Bilingual Starter MCQs)
    val policeSiQuestions: List<McqQuestion> = PoliceSiQuestionBank.starterQuestions,
    val policeSiSeenQuestionIds: Set<String> = emptySet(),
    val policeSiSeenFingerprints: Set<String> = emptySet(),
    val policeSiHistory: List<ExamAttempt> = emptyList(),
    // Extensible More Jobs Hub (5 Templates + User-Created Tracks)
    val customJobTracks: List<CustomJobTrack> = MoreJobsRegistry.templateTracks,
    val activeCustomJobId: String = MoreJobsRegistry.templateTracks.first().id,
    val customJobQuestions: List<McqQuestion> = emptyList(),
    val customJobSeenQuestionIds: Set<String> = emptySet(),
    val customJobSeenFingerprints: Set<String> = emptySet(),
    val customJobHistory: List<ExamAttempt> = emptyList(),
    val historyTrackFilter: ExamTrack = ExamTrack.BAR_COUNCIL,
    // Auto-Sync & AI Auto-Add
    val cloudSync: CloudSyncState = CloudSyncState(),
    val autoAddGenerating: Boolean = false,
    val autoAddStatusText: String = "",
    val autoAddCount: Int = 20,
    val autoAddTargetId: String = "ALL",
    val autoAddBankCategory: String = "ALL",
    val autoAddDifficulty: DifficultyLevel = DifficultyLevel.MIXED,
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
    val pdfTargetTrack: ExamTrack = ExamTrack.BAR_COUNCIL,
    val pdfTargetActId: String = "cpc_1908",
    val pdfTargetBankCategory: String = BankCategory.COMBINED_BANK.id,
    val geminiApiKey: String = "",
    val geminiModel: String = GeminiMcqGenerator.DEFAULT_MODEL,
    val aiProviderConfig: AiProviderConfig = AiProviderConfig(),
    val apiKeyTesting: Boolean = false,
    val apiKeyTestMessage: String? = null,
    val apiKeyTestSuccess: Boolean? = null,
    val performanceMode: PerformanceMode = PerformanceMode.AUTO,
    val detectedRefreshRateHz: Int = 60,
    val explainingQuestionIds: Set<String> = emptySet(),
    val explainAllInProgress: Boolean = false,
    val explainProgressDone: Int = 0,
    val explainProgressTotal: Int = 0,
    val aiGenerating: Boolean = false,
    val aiLoadingText: String = "",
    val aiErrorMessage: String? = null,
    val aiMissingKeyPrompt: Boolean = false,
    val bareActPasteText: String = "",
    val bareActAiCount: Int = 10,
    val bareActAiDifficulty: DifficultyLevel = DifficultyLevel.MIXED,
    val statusMessage: String? = null,
    val availableUpdate: AppUpdateInfo? = null,
    val checkingForUpdate: Boolean = false,
    val updateStatusMessage: String? = null,
    val updateProgress: ApkUpdateProgress = ApkUpdateProgress(),
    // BD Law AI Legal Research & Q&A
    val lawAiEntries: List<LawAiEntry> = emptyList(),
    val lawAiLoading: Boolean = false,
    val lawAiStatusText: String = "",
    val lawAiError: String? = null,
    val lawAiMissingKey: Boolean = false,
    val lawAiTranslatingIds: Set<String> = emptySet(),
    val lawAiGeneratingMcqIds: Set<String> = emptySet(),
    val lawAiSearchQuery: String = "",
    val lawAiFilter: LawAiFilter = LawAiFilter.ALL,
    // Daily GK & News (দৈনিক সাম্প্রতিক GK)
    val dailyGkArchives: List<DailyGkDayArchive> = emptyList(),
    val dailyGkLoading: Boolean = false,
    val dailyGkStatusText: String = "",
    val dailyGkError: String? = null,
    val dailyGkMissingKeyHint: Boolean = false,
    val dailyGkTab: DailyGkTab = DailyGkTab.TODAY,
    val dailyGkCategory: DailyGkCategory = DailyGkCategory.ALL,
    val dailyGkSearchQuery: String = "",
    val dailyGkSelectedArchiveDate: String? = null,
    // Study Streak, Prep Journey & Redesigned Dashboard Controls
    val studyStreakCount: Int = 0,
    val journeyDailyGkDone: Boolean = false,
    val journeyLawAiDone: Boolean = false,
    val journeyFullMockDone: Boolean = false,
    val studyModeActId: String? = null,
    val showAutoSyncSheet: Boolean = false,
    val showTrackSwitcherSheet: Boolean = false,
    val userDisplayName: String = ""
) {
    val todayGkDateKey: String get() = DailyGkService.todayDateKey()
    val todayGkArchive: DailyGkDayArchive?
        get() = dailyGkArchives.firstOrNull { it.dateKey == todayGkDateKey }
    val todayGkCount: Int get() = todayGkArchive?.articles?.size ?: 0
    val dailyGkTotalSavedCount: Int
        get() = dailyGkArchives.sumOf { d -> d.articles.count { it.isBookmarked } }
    val dailyGkBookmarkedArticles: List<DailyGkArticle>
        get() = dailyGkArchives.flatMap { d -> d.articles.filter { it.isBookmarked } }
    val customQuestionCount: Int get() = allQuestions.count { it.isCustom }
    val bcsSyncedQuestionCount: Int get() = bcsQuestions.count { it.isCustom }
    val bankCustomQuestionCount: Int get() = bankQuestions.count { it.isCustom }
    val policeSiCustomQuestionCount: Int get() = policeSiQuestions.count { it.isCustom }
    val hasGeminiKey: Boolean get() = aiProviderConfig.hasAnyKey
    val hasAnyAiKey: Boolean get() = aiProviderConfig.hasAnyKey
    val activeCustomJobTrack: CustomJobTrack
        get() = customJobTracks.firstOrNull { it.id == activeCustomJobId }
            ?: MoreJobsRegistry.templateTracks.first()

    fun questionsForTrack(track: ExamTrack): List<McqQuestion> = when (track) {
        ExamTrack.BAR_COUNCIL -> allQuestions
        ExamTrack.BCS_PRELIM -> bcsQuestions
        ExamTrack.BANK_JOB -> bankQuestions
        ExamTrack.POLICE_SI -> policeSiQuestions
        ExamTrack.CUSTOM_JOBS -> customJobQuestions
    }

    fun seenIdsForTrack(track: ExamTrack): Set<String> = when (track) {
        ExamTrack.BAR_COUNCIL -> seenQuestionIds
        ExamTrack.BCS_PRELIM -> bcsSeenQuestionIds
        ExamTrack.BANK_JOB -> bankSeenQuestionIds
        ExamTrack.POLICE_SI -> policeSiSeenQuestionIds
        ExamTrack.CUSTOM_JOBS -> customJobSeenQuestionIds
    }

    fun seenFpsForTrack(track: ExamTrack): Set<String> = when (track) {
        ExamTrack.BAR_COUNCIL -> seenFingerprints
        ExamTrack.BCS_PRELIM -> bcsSeenFingerprints
        ExamTrack.BANK_JOB -> bankSeenFingerprints
        ExamTrack.POLICE_SI -> policeSiSeenFingerprints
        ExamTrack.CUSTOM_JOBS -> customJobSeenFingerprints
    }

    fun historyForTrack(track: ExamTrack): List<ExamAttempt> = when (track) {
        ExamTrack.BAR_COUNCIL -> history
        ExamTrack.BCS_PRELIM -> bcsHistory
        ExamTrack.BANK_JOB -> bankHistory
        ExamTrack.POLICE_SI -> policeSiHistory
        ExamTrack.CUSTOM_JOBS -> customJobHistory
    }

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
    val bankTotalUnseen: Int get() = bankQuestions.count { it.id !in bankSeenQuestionIds }
    val policeSiTotalUnseen: Int get() = policeSiQuestions.count { it.id !in policeSiSeenQuestionIds }
    val customJobTotalUnseen: Int get() = customJobQuestions.count { it.id !in customJobSeenQuestionIds }
    val activeTotalUnseen: Int
        get() = when (activeTrack) {
            ExamTrack.BAR_COUNCIL -> barTotalUnseen
            ExamTrack.BCS_PRELIM -> bcsTotalUnseen
            ExamTrack.BANK_JOB -> bankTotalUnseen
            ExamTrack.POLICE_SI -> policeSiTotalUnseen
            ExamTrack.CUSTOM_JOBS -> customJobTotalUnseen
        }

    fun bankCategoryUnseenCount(categoryId: String): Int =
        bankQuestions.count { it.bankCategory == categoryId && it.id !in bankSeenQuestionIds }

    fun bankCategoryTotalCount(categoryId: String): Int =
        bankQuestions.count { it.bankCategory == categoryId }
}

class PrepViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = AppStorage(application.applicationContext)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(PrepUiState())
    val uiState: StateFlow<PrepUiState> = _uiState.asStateFlow()

    init {
        AiProviderRouter.onGeminiModelsDiscovered = { disc ->
            storage.saveDiscoveredGeminiModels(disc.models, disc.keyHash, disc.fetchedAtMillis)
            _uiState.update { st ->
                st.copy(
                    aiProviderConfig = st.aiProviderConfig.copy(
                        discoveredGeminiModels = disc.models,
                        discoveredGeminiKeyHash = disc.keyHash,
                        discoveredGeminiAtMillis = disc.fetchedAtMillis
                    )
                )
            }
        }
        GeminiMcqGenerator.activeConfigProvider = { _uiState.value.aiProviderConfig }

        viewModelScope.launch {
            val storedThemeMode = storage.loadThemeMode()
            val cachedWeather = storage.loadAmbientWeather() ?: AmbientWeatherSnapshot()
            val resolvedDark = resolveEffectiveDarkMode(storedThemeMode, cachedWeather, fallbackOsDark = null)
            val lang = storage.loadLanguage()
            val seen = storage.loadSeenQuestions()
            val seenFps = storage.loadSeenFingerprints()
            val providerCfg = storage.loadAiProviderConfig()
            val apiKey = providerCfg.geminiApiKey
            val model = providerCfg.geminiModel
            val perfMode = storage.loadPerformanceMode()
            val snapshot = withContext(Dispatchers.IO) {
                val userJobs = storage.loadCustomJobTracks()
                val allJobs = MoreJobsRegistry.allTracks(userJobs)
                val activeJobId = storage.loadActiveCustomJobId().takeIf { id -> allJobs.any { it.id == id } }
                    ?: allJobs.first().id
                val activeJob = allJobs.firstOrNull { it.id == activeJobId }
                LoadSnapshot(
                    custom = storage.loadCustomQuestions(),
                    history = storage.loadHistory(),
                    lastPdf = storage.loadLastPdfText(),
                    bcsSaved = storage.loadBcsQuestions(),
                    bcsSeen = storage.loadBcsSeenQuestions(),
                    bcsSeenFps = storage.loadBcsSeenFingerprints(),
                    bcsHist = storage.loadBcsHistory(),
                    bcsLastSync = storage.loadBcsLastSyncMillis(),
                    bankSaved = storage.loadBankQuestions(),
                    bankSeen = storage.loadBankSeenQuestions(),
                    bankSeenFps = storage.loadBankSeenFingerprints(),
                    bankHist = storage.loadBankHistory(),
                    policeSaved = storage.loadPoliceSiQuestions(),
                    policeSeen = storage.loadPoliceSiSeenQuestions(),
                    policeSeenFps = storage.loadPoliceSiSeenFingerprints(),
                    policeHist = storage.loadPoliceSiHistory(),
                    allJobs = allJobs,
                    activeJobId = activeJobId,
                    jobSaved = storage.loadCustomJobQuestions(activeJobId, activeJob),
                    jobSeen = storage.loadCustomJobSeenQuestions(activeJobId),
                    jobSeenFps = storage.loadCustomJobSeenFingerprints(activeJobId),
                    jobHist = storage.loadCustomJobHistory(activeJobId),
                    lawAiHistory = storage.loadLawAiHistory(),
                    dailyGkArchive = storage.loadDailyGkArchive()
                )
            }

            val savedStreak = storage.loadStudyStreakCount()
            val lastStudyDate = storage.loadLastStudyDateKey()
            val todayKeyForStreak = DailyGkService.todayDateKey()
            val yesterdayKeyForStreak = DailyGkService.todayDateKey(System.currentTimeMillis() - 86_400_000L)
            val activeStreak = if (lastStudyDate == todayKeyForStreak || lastStudyDate == yesterdayKeyForStreak) {
                savedStreak
            } else {
                0
            }
            val journeyGkDone = storage.loadJourneyDailyGkDate() == todayKeyForStreak
            val journeyLawDone = storage.loadJourneyLawAiDone()
            val journeyMockDone = storage.loadJourneyFullMockDone()
            val savedUserName = storage.loadUserDisplayName()

            val mergedBcs = mergeUniqueById(BcsSeedQuestions.questions, snapshot.bcsSaved)
            val mergedBank = mergeUniqueById(BankQuestionBank.builtInQuestions, snapshot.bankSaved)
            val mergedPolice = mergeUniqueById(PoliceSiQuestionBank.starterQuestions, snapshot.policeSaved)
            _uiState.update {
                it.copy(
                    darkMode = resolvedDark,
                    themeMode = storedThemeMode,
                    ambientWeather = cachedWeather,
                    language = lang,
                    seenQuestionIds = seen,
                    seenFingerprints = seenFps,
                    geminiApiKey = apiKey,
                    geminiModel = model,
                    aiProviderConfig = providerCfg,
                    performanceMode = perfMode,
                    allQuestions = QuestionBank.builtInQuestions + snapshot.custom,
                    history = snapshot.history,
                    bcsQuestions = mergedBcs,
                    bcsSeenQuestionIds = snapshot.bcsSeen,
                    bcsSeenFingerprints = snapshot.bcsSeenFps,
                    bcsHistory = snapshot.bcsHist,
                    bankQuestions = mergedBank,
                    bankSeenQuestionIds = snapshot.bankSeen,
                    bankSeenFingerprints = snapshot.bankSeenFps,
                    bankHistory = snapshot.bankHist,
                    policeSiQuestions = mergedPolice,
                    policeSiSeenQuestionIds = snapshot.policeSeen,
                    policeSiSeenFingerprints = snapshot.policeSeenFps,
                    policeSiHistory = snapshot.policeHist,
                    customJobTracks = snapshot.allJobs,
                    activeCustomJobId = snapshot.activeJobId,
                    customJobQuestions = snapshot.jobSaved,
                    customJobSeenQuestionIds = snapshot.jobSeen,
                    customJobSeenFingerprints = snapshot.jobSeenFps,
                    customJobHistory = snapshot.jobHist,
                    pdfRawText = snapshot.lastPdf,
                    cloudSync = it.cloudSync.copy(
                        totalSynced = snapshot.bcsSaved.size,
                        lastSyncedAtMillis = snapshot.bcsLastSync
                    ),
                    lawAiEntries = snapshot.lawAiHistory,
                    dailyGkArchives = snapshot.dailyGkArchive,
                    studyStreakCount = activeStreak,
                    journeyDailyGkDone = journeyGkDone,
                    journeyLawAiDone = journeyLawDone || snapshot.lawAiHistory.isNotEmpty(),
                    journeyFullMockDone = journeyMockDone,
                    userDisplayName = savedUserName
                )
            }

            // First-launch silent auto-fetch when BCS synced bank is still empty
            if (snapshot.bcsSaved.isEmpty()) {
                syncBcsCloudBank(silentIfOffline = true)
            }

            // Silent background check for newer GitHub Releases
            checkForAppUpdates(manual = false)

            // Silent once-per-day auto-fetch for Daily GK & News if today isn't cached yet
            val todayKey = DailyGkService.todayDateKey()
            val todayCached = snapshot.dailyGkArchive.firstOrNull { it.dateKey == todayKey }
            if (todayCached == null || todayCached.articles.isEmpty()) {
                refreshDailyGk(manual = false)
            }

            // Refresh live ambient weather & sunrise/sunset if cache is stale or missing
            if (!cachedWeather.isFresh) {
                refreshAmbientWeather(force = false)
            }
        }
    }

    private var lastSystemDarkFallback: Boolean? = null

    private fun resolveEffectiveDarkMode(
        mode: ThemeMode,
        weather: AmbientWeatherSnapshot,
        fallbackOsDark: Boolean? = lastSystemDarkFallback
    ): Boolean = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> {
            if (weather.isLive && weather.sunriseIso.isNotBlank() && weather.sunsetIso.isNotBlank()) {
                !weather.resolveIsDayNow()
            } else if (weather.isLive) {
                !weather.isDay
            } else {
                fallbackOsDark ?: !weather.resolveIsDayNow()
            }
        }
    }

    fun syncSystemDarkMode(systemIsDark: Boolean) {
        lastSystemDarkFallback = systemIsDark
        val st = _uiState.value
        if (st.themeMode == ThemeMode.AUTO) {
            val effective = resolveEffectiveDarkMode(ThemeMode.AUTO, st.ambientWeather, systemIsDark)
            if (effective != st.darkMode) {
                _uiState.update { it.copy(darkMode = effective) }
            }
        }
    }

    fun refreshAmbientWeather(force: Boolean = false) {
        val current = _uiState.value
        if (current.ambientWeatherLoading) return
        if (!force && current.ambientWeather.isFresh) return

        viewModelScope.launch {
            _uiState.update { it.copy(ambientWeatherLoading = true) }
            val updated = WeatherLocationService.fetchLiveWeather(
                context = getApplication(),
                fallback = current.ambientWeather
            )
            storage.saveAmbientWeather(updated)
            _uiState.update { st ->
                val effectiveDark = resolveEffectiveDarkMode(st.themeMode, updated)
                st.copy(
                    ambientWeather = updated,
                    ambientWeatherLoading = false,
                    darkMode = effectiveDark
                )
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
        val bcsLastSync: Long,
        val bankSaved: List<McqQuestion>,
        val bankSeen: Set<String>,
        val bankSeenFps: Set<String>,
        val bankHist: List<ExamAttempt>,
        val policeSaved: List<McqQuestion>,
        val policeSeen: Set<String>,
        val policeSeenFps: Set<String>,
        val policeHist: List<ExamAttempt>,
        val allJobs: List<CustomJobTrack>,
        val activeJobId: String,
        val jobSaved: List<McqQuestion>,
        val jobSeen: Set<String>,
        val jobSeenFps: Set<String>,
        val jobHist: List<ExamAttempt>,
        val lawAiHistory: List<LawAiEntry>,
        val dailyGkArchive: List<DailyGkDayArchive>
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

    fun checkForAppUpdates(manual: Boolean = true) {
        if (_uiState.value.checkingForUpdate) return
        viewModelScope.launch {
            if (manual) {
                _uiState.update {
                    it.copy(
                        checkingForUpdate = true,
                        updateStatusMessage = if (it.language.isBangla) {
                            "আপডেট খোঁজা হচ্ছে..."
                        } else {
                            "Checking for updates..."
                        }
                    )
                }
            }
            val dismissedTag = storage.loadDismissedReleaseTag()
            val dismissedPublishedAt = storage.loadDismissedReleasePublishedAt()
            val res = UpdateChecker.checkForUpdates(
                dismissedTag = dismissedTag,
                dismissedPublishedAt = dismissedPublishedAt,
                manualCheck = manual
            )
            when (res) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _uiState.update { state ->
                        val keepReady = state.updateProgress.isReadyToInstall &&
                            state.updateProgress.tagName == res.info.tagName
                        state.copy(
                            checkingForUpdate = false,
                            availableUpdate = res.info,
                            updateProgress = if (keepReady) state.updateProgress else ApkUpdateProgress(tagName = res.info.tagName),
                            updateStatusMessage = if (manual) {
                                if (state.language.isBangla) "নতুন আপডেট পাওয়া গেছে!"
                                else "New update available!"
                            } else state.updateStatusMessage
                        )
                    }
                }
                is UpdateCheckResult.UpToDate -> {
                    if (!manual && dismissedPublishedAt.isBlank() && res.latestInfo != null) {
                        storage.saveDismissedRelease(res.latestInfo.tagName, res.latestInfo.publishedAt)
                    }
                    _uiState.update {
                        it.copy(
                            checkingForUpdate = false,
                            updateStatusMessage = if (manual) {
                                if (it.language.isBangla) {
                                    "আপনি সর্বশেষ সংস্করণে (v${AppVersion.APP_VERSION}) আছেন।"
                                } else {
                                    "You're on the latest version (v${AppVersion.APP_VERSION})."
                                }
                            } else it.updateStatusMessage
                        )
                    }
                }
                is UpdateCheckResult.OfflineOrError -> {
                    _uiState.update {
                        it.copy(
                            checkingForUpdate = false,
                            updateStatusMessage = if (manual) res.message else it.updateStatusMessage
                        )
                    }
                }
            }
        }
    }

    fun startInAppUpdateDownload() {
        val info = _uiState.value.availableUpdate ?: return
        if (_uiState.value.updateProgress.isBusy) return
        val appContext = getApplication<Application>()
        InAppApkUpdater.downloadAndInstall(
            context = appContext,
            url = info.downloadUrl,
            tagName = info.tagName
        ) { progress ->
            _uiState.update { state ->
                // Ignore stale progress callbacks if user already switched to a different release
                if (state.availableUpdate != null && state.availableUpdate.tagName != progress.tagName && progress.tagName != null) {
                    state
                } else {
                    state.copy(updateProgress = progress)
                }
            }
        }
    }

    fun cancelInAppUpdateDownload() {
        InAppApkUpdater.cancelDownload()
        val tag = _uiState.value.availableUpdate?.tagName
        _uiState.update {
            it.copy(
                updateProgress = ApkUpdateProgress(
                    phase = ApkUpdatePhase.CANCELLED,
                    statusMessage = if (it.language.isBangla) "ডাউনলোড বাতিল করা হয়েছে।" else "Download cancelled.",
                    tagName = tag
                )
            )
        }
    }

    fun installDownloadedUpdate() {
        val appContext = getApplication<Application>()
        val currentProgress = _uiState.value.updateProgress
        val tag = _uiState.value.availableUpdate?.tagName ?: currentProgress.tagName
        when (val result = InAppApkUpdater.installDownloadedApk(appContext, currentProgress.apkFilePath)) {
            is InstallLaunchResult.Launched -> {
                _uiState.update {
                    it.copy(
                        updateProgress = it.updateProgress.copy(
                            phase = ApkUpdatePhase.INSTALLING,
                            percent = 100,
                            statusMessage = if (it.language.isBangla) {
                                "ইনস্টলার খোলা হয়েছে — আপডেট সম্পন্ন করতে Update ট্যাপ করুন।"
                            } else {
                                "Installer opened — tap Update to finish."
                            },
                            tagName = tag
                        )
                    )
                }
            }
            is InstallLaunchResult.NeedsPermission -> {
                _uiState.update {
                    it.copy(
                        updateProgress = it.updateProgress.copy(
                            phase = ApkUpdatePhase.NEEDS_PERMISSION,
                            percent = 100,
                            statusMessage = if (it.language.isBangla) {
                                "'Install unknown apps' চালু করুন, তারপর Install Update ট্যাপ করুন।"
                            } else {
                                result.message
                            },
                            tagName = tag
                        )
                    )
                }
            }
            is InstallLaunchResult.Failed -> {
                _uiState.update {
                    it.copy(
                        updateProgress = it.updateProgress.copy(
                            phase = ApkUpdatePhase.ERROR,
                            statusMessage = result.message,
                            tagName = tag
                        )
                    )
                }
            }
        }
    }

    fun refreshUpdateInstallPermission() {
        val state = _uiState.value
        val prog = state.updateProgress
        if (prog.phase == ApkUpdatePhase.NEEDS_PERMISSION &&
            InAppApkUpdater.canInstallPackages(getApplication<Application>())
        ) {
            _uiState.update {
                it.copy(
                    updateProgress = prog.copy(
                        phase = ApkUpdatePhase.READY,
                        percent = 100,
                        statusMessage = if (it.language.isBangla) {
                            "অনুমতি পাওয়া গেছে! এখনই ইনস্টল করতে ট্যাপ করুন।"
                        } else {
                            "Permission granted! Tap Install Update Now."
                        }
                    )
                )
            }
        }
    }

    fun dismissUpdateDialog() {
        val info = _uiState.value.availableUpdate ?: return
        if (_uiState.value.updateProgress.isBusy) {
            InAppApkUpdater.cancelDownload()
        }
        storage.saveDismissedRelease(info.tagName, info.publishedAt)
        _uiState.update {
            it.copy(
                availableUpdate = null,
                updateProgress = ApkUpdateProgress()
            )
        }
    }

    fun markUpdateAccepted() {
        val info = _uiState.value.availableUpdate
        if (info != null) {
            storage.saveDismissedRelease(info.tagName, info.publishedAt)
        }
        _uiState.update {
            it.copy(
                availableUpdate = null,
                updateProgress = ApkUpdateProgress()
            )
        }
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

    fun selectAiProvider(provider: AiProvider) {
        storage.saveAiProvider(provider)
        _uiState.update {
            it.copy(
                aiProviderConfig = it.aiProviderConfig.copy(activeProvider = provider),
                apiKeyTestMessage = null,
                apiKeyTestSuccess = null,
                aiErrorMessage = null,
                autoAddError = null,
                lawAiError = null
            )
        }
    }

    fun saveProviderApiKey(provider: AiProvider, key: String) {
        val trimmed = key.trim()
        when (provider) {
            AiProvider.GEMINI -> storage.saveGeminiApiKey(trimmed)
            AiProvider.GROQ -> storage.saveGroqApiKey(trimmed)
            AiProvider.OPENROUTER -> storage.saveOpenRouterApiKey(trimmed)
        }
        _uiState.update {
            val updatedCfg = when (provider) {
                AiProvider.GEMINI -> it.aiProviderConfig.copy(geminiApiKey = trimmed)
                AiProvider.GROQ -> it.aiProviderConfig.copy(groqApiKey = trimmed)
                AiProvider.OPENROUTER -> it.aiProviderConfig.copy(openRouterApiKey = trimmed)
            }
            it.copy(
                geminiApiKey = if (provider == AiProvider.GEMINI) trimmed else it.geminiApiKey,
                aiProviderConfig = updatedCfg,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                autoAddError = null,
                autoAddMissingKey = false,
                lawAiError = null,
                lawAiMissingKey = false,
                statusMessage = if (it.language.isBangla) {
                    if (trimmed.isNotEmpty()) "${provider.shortEn} API Key ডিভাইসে সংরক্ষিত হয়েছে।"
                    else "${provider.shortEn} API Key মুছে ফেলা হয়েছে।"
                } else {
                    if (trimmed.isNotEmpty()) "${provider.shortEn} API key saved locally on this device."
                    else "${provider.shortEn} API key removed."
                }
            )
        }
    }

    fun saveProviderModel(provider: AiProvider, model: String) {
        val normalized = AiProviderRouter.normalizeModelId(model, provider)
        when (provider) {
            AiProvider.GEMINI -> storage.saveGeminiModel(normalized)
            AiProvider.GROQ -> storage.saveGroqModel(normalized)
            AiProvider.OPENROUTER -> storage.saveOpenRouterModel(normalized)
        }
        _uiState.update {
            val updatedCfg = when (provider) {
                AiProvider.GEMINI -> it.aiProviderConfig.copy(geminiModel = normalized)
                AiProvider.GROQ -> it.aiProviderConfig.copy(groqModel = normalized)
                AiProvider.OPENROUTER -> it.aiProviderConfig.copy(openRouterModel = normalized)
            }
            it.copy(
                geminiModel = if (provider == AiProvider.GEMINI) normalized else it.geminiModel,
                aiProviderConfig = updatedCfg,
                aiErrorMessage = null,
                autoAddError = null,
                lawAiError = null,
                statusMessage = if (it.language.isBangla) {
                    "${provider.shortEn} মডেল সেট করা হয়েছে: $normalized"
                } else {
                    "${provider.shortEn} model set to: $normalized"
                }
            )
        }
    }

    fun testActiveProviderConnection(provider: AiProvider, draftKey: String, draftModel: String) {
        val state = _uiState.value
        val cfg = state.aiProviderConfig
        val keyToTest = draftKey.trim().ifBlank { cfg.keyFor(provider) }
        val modelToTest = draftModel.trim().ifBlank { cfg.modelFor(provider) }
        if (keyToTest.isEmpty()) {
            _uiState.update {
                it.copy(
                    apiKeyTesting = false,
                    apiKeyTestSuccess = false,
                    apiKeyTestMessage = if (it.language.isBangla) {
                        "প্রথমে একটি ${provider.shortEn} API Key লিখুন।"
                    } else {
                        "Enter a ${provider.shortEn} API key first."
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    apiKeyTesting = true,
                    apiKeyTestSuccess = null,
                    apiKeyTestMessage = if (it.language.isBangla) {
                        "${provider.shortEn} সংযোগ পরীক্ষা করা হচ্ছে..."
                    } else {
                        "Testing ${provider.shortEn} connection..."
                    }
                )
            }
            val result = AiProviderRouter.testConnection(
                provider = provider,
                apiKey = keyToTest,
                model = modelToTest,
                cachedGeminiModels = cfg.discoveredGeminiModels,
                cachedGeminiAtMillis = cfg.discoveredGeminiAtMillis,
                cachedGeminiKeyHash = cfg.discoveredGeminiKeyHash,
                onStatusUpdate = { msg ->
                    _uiState.update { it.copy(apiKeyTestMessage = msg) }
                }
            )
            when (result) {
                is AiRawResult.Ok -> {
                    _uiState.update {
                        it.copy(
                            apiKeyTesting = false,
                            apiKeyTestSuccess = true,
                            apiKeyTestMessage = if (it.language.isBangla) {
                                "সংযুক্ত! ${result.provider.shortEn} • ${result.modelUsed}"
                            } else {
                                "Connected: ${result.provider.labelEn} (${result.modelUsed})"
                            }
                        )
                    }
                }
                is AiRawResult.Fail -> {
                    _uiState.update {
                        it.copy(
                            apiKeyTesting = false,
                            apiKeyTestSuccess = false,
                            apiKeyTestMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun saveGeminiApiKey(key: String) = saveProviderApiKey(AiProvider.GEMINI, key)

    fun clearGeminiApiKey() = saveProviderApiKey(AiProvider.GEMINI, "")

    fun testGeminiApiKey(draftKey: String) =
        testActiveProviderConnection(AiProvider.GEMINI, draftKey, _uiState.value.geminiModel)

    fun saveGeminiModel(model: String) = saveProviderModel(AiProvider.GEMINI, model)

    fun setPerformanceMode(mode: PerformanceMode) {
        storage.savePerformanceMode(mode)
        _uiState.update {
            it.copy(
                performanceMode = mode,
                statusMessage = when (mode) {
                    PerformanceMode.AUTO -> if (it.language.isBangla) "পারফরম্যান্স মোড: অটো (Adaptive)" else "Performance mode: Auto (Adaptive)"
                    PerformanceMode.ULTRA_SMOOTH -> if (it.language.isBangla) "পারফরম্যান্স মোড: আল্ট্রা স্মুথ" else "Performance mode: Ultra Smooth"
                    PerformanceMode.BATTERY_SAVER -> if (it.language.isBangla) "পারফরম্যান্স মোড: ব্যাটারি সেভার" else "Performance mode: Battery Saver"
                }
            )
        }
    }

    fun setDetectedRefreshRate(hz: Int) {
        if (hz <= 0) return
        val clamped = hz.coerceIn(30, 240)
        _uiState.update {
            if (clamped > it.detectedRefreshRateHz || it.detectedRefreshRateHz == 60) {
                it.copy(detectedRefreshRateHz = clamped)
            } else {
                it
            }
        }
    }

    fun setThemeMode(mode: ThemeMode, showFeedback: Boolean = false) {
        storage.saveThemeMode(mode)
        val effectiveDark = resolveEffectiveDarkMode(mode, _uiState.value.ambientWeather)
        storage.saveDarkMode(effectiveDark)
        val isBn = _uiState.value.language == AppLanguage.BN
        val label = when (mode) {
            ThemeMode.AUTO -> if (isBn) "থিম: অটো (সূর্যোদয়/সূর্যাস্ত)" else "Theme: Auto (Sunrise/Sunset)"
            ThemeMode.LIGHT -> if (isBn) "থিম: লাইট মোড" else "Theme: Light"
            ThemeMode.DARK -> if (isBn) "থিম: ডার্ক মোড" else "Theme: Dark"
        }
        _uiState.update {
            it.copy(
                themeMode = mode,
                darkMode = effectiveDark,
                statusMessage = if (showFeedback) label else it.statusMessage
            )
        }
    }

    fun cycleThemeMode() {
        setThemeMode(_uiState.value.themeMode.next(), showFeedback = true)
    }

    fun toggleDarkMode() {
        cycleThemeMode()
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

    fun openMoreJobsHub() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.MORE_JOBS) }
    }

    fun selectCustomJobTrack(trackId: String) {
        val state = _uiState.value
        val job = state.customJobTracks.firstOrNull { it.id == trackId } ?: return
        storage.saveActiveCustomJobId(trackId)
        viewModelScope.launch {
            val (qs, seen, fps, hist) = withContext(Dispatchers.IO) {
                Quad(
                    storage.loadCustomJobQuestions(trackId, job),
                    storage.loadCustomJobSeenQuestions(trackId),
                    storage.loadCustomJobSeenFingerprints(trackId),
                    storage.loadCustomJobHistory(trackId)
                )
            }
            val unitIds = job.subjects.map { it.id }.toSet()
            _uiState.update { s ->
                s.copy(
                    activeCustomJobId = trackId,
                    activeTrack = ExamTrack.CUSTOM_JOBS,
                    activeScreen = ActiveScreen.TABS,
                    currentTab = AppTab.HOME,
                    historyTrackFilter = ExamTrack.CUSTOM_JOBS,
                    customJobQuestions = qs,
                    customJobSeenQuestionIds = seen,
                    customJobSeenFingerprints = fps,
                    customJobHistory = hist,
                    autoAddTargetId = "ALL",
                    autoAddError = null,
                    autoAddMissingKey = false,
                    examConfig = ExamConfig(
                        track = ExamTrack.CUSTOM_JOBS,
                        mode = ExamMode.MULTI_ACT,
                        selectedActIds = unitIds,
                        questionCount = minOf(job.defaultQuestions, qs.size.coerceAtLeast(20)),
                        timerMinutes = job.defaultTimerMins,
                        negativeMarking = job.negativePenalty > 0.0,
                        negativePenalty = job.negativePenalty
                    ),
                    pdfTargetTrack = ExamTrack.CUSTOM_JOBS,
                    pdfTargetActId = job.subjects.firstOrNull()?.id ?: "general",
                    statusMessage = if (s.language.isBangla) "${job.nameBn} ট্র্যাক সক্রিয় করা হয়েছে"
                    else "Switched to ${job.nameEn}"
                )
            }
        }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

    fun createCustomJobTrack(name: String, subjectsCsv: String, negativePenalty: Double) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val slug = cleanName.lowercase().replace(Regex("""[^a-z0-9]+"""), "_").trim('_').take(18).ifBlank { "exam" }
        val trackId = "user_${slug}_${UUID.randomUUID().toString().take(4)}"
        val rawSubjects = subjectsCsv.split(",", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { listOf("Bangla", "English", "Math", "General Knowledge") }
        val weight = (100 / rawSubjects.size).coerceAtLeast(5)
        val subjects = rawSubjects.mapIndexed { idx, sName ->
            LawAct(
                id = "${trackId}_s${idx + 1}",
                shortCode = sName.take(12),
                nameEn = sName,
                nameBn = sName,
                year = 0,
                marksWeight = weight
            )
        }
        val newTrack = CustomJobTrack(
            id = trackId,
            nameEn = cleanName,
            nameBn = cleanName,
            shortEn = cleanName.take(12),
            shortBn = cleanName.take(12),
            descriptionEn = "Custom Exam Track • ${subjects.size} Subjects",
            descriptionBn = "কাস্টম পরীক্ষার ট্র্যাক • ${subjects.size}টি বিষয়",
            subjects = subjects,
            defaultQuestions = 50,
            defaultTimerMins = 40,
            negativePenalty = negativePenalty,
            isTemplate = false
        )
        val updated = _uiState.value.customJobTracks + newTrack
        viewModelScope.launch(Dispatchers.IO) { storage.saveCustomJobTracks(updated) }
        _uiState.update { it.copy(customJobTracks = updated) }
        selectCustomJobTrack(trackId)
    }

    fun deleteCustomJobTrack(trackId: String) {
        val state = _uiState.value
        val target = state.customJobTracks.firstOrNull { it.id == trackId } ?: return
        if (target.isTemplate) return
        val updated = state.customJobTracks.filterNot { it.id == trackId }
        viewModelScope.launch(Dispatchers.IO) {
            storage.saveCustomJobTracks(updated)
            storage.deleteCustomJobFiles(trackId)
        }
        val nextActiveId = if (state.activeCustomJobId == trackId) updated.first().id else state.activeCustomJobId
        _uiState.update {
            it.copy(
                customJobTracks = updated,
                activeCustomJobId = nextActiveId,
                activeTrack = if (it.activeCustomJobId == trackId && it.activeTrack == ExamTrack.CUSTOM_JOBS) ExamTrack.BAR_COUNCIL else it.activeTrack,
                statusMessage = if (it.language.isBangla) "${target.nameBn} মুছে ফেলা হয়েছে"
                else "Deleted custom track: ${target.nameEn}"
            )
        }
    }

    fun customJobStats(trackId: String): Pair<Int, Int> {
        val qs = storage.loadCustomJobQuestions(trackId, _uiState.value.customJobTracks.firstOrNull { it.id == trackId })
        val seen = storage.loadCustomJobSeenQuestions(trackId)
        val unseen = qs.count { it.id !in seen }
        return qs.size to unseen
    }

    fun selectTrack(track: ExamTrack) {
        if (track == ExamTrack.CUSTOM_JOBS && _uiState.value.activeTrack != ExamTrack.CUSTOM_JOBS) {
            selectCustomJobTrack(_uiState.value.activeCustomJobId)
            return
        }
        if (_uiState.value.activeTrack == track) return
        val activeCustom = _uiState.value.activeCustomJobTrack
        val defaultUnitIds = when (track) {
            ExamTrack.BAR_COUNCIL -> ActsRegistry.allActs.map { it.id }.toSet()
            ExamTrack.BCS_PRELIM -> BcsRegistry.allSubjectIds
            ExamTrack.BANK_JOB -> BankRegistry.allSubjectIds
            ExamTrack.POLICE_SI -> PoliceSiRegistry.allSubjectIds
            ExamTrack.CUSTOM_JOBS -> activeCustom.subjects.map { it.id }.toSet()
        }
        val defaultQuestionCount = when (track) {
            ExamTrack.BAR_COUNCIL -> 20
            ExamTrack.BCS_PRELIM -> 50
            ExamTrack.BANK_JOB -> 100
            ExamTrack.POLICE_SI -> 100
            ExamTrack.CUSTOM_JOBS -> activeCustom.defaultQuestions
        }
        val defaultTimerMins = when (track) {
            ExamTrack.BAR_COUNCIL -> 15
            ExamTrack.BCS_PRELIM -> 30
            ExamTrack.BANK_JOB -> 60
            ExamTrack.POLICE_SI -> 60
            ExamTrack.CUSTOM_JOBS -> activeCustom.defaultTimerMins
        }
        val penalty = when (track) {
            ExamTrack.CUSTOM_JOBS -> activeCustom.negativePenalty
            else -> track.defaultNegativePenalty
        }
        _uiState.update { state ->
            state.copy(
                activeTrack = track,
                historyTrackFilter = track,
                autoAddTargetId = "ALL",
                autoAddBankCategory = "ALL",
                autoAddError = null,
                autoAddMissingKey = false,
                aiErrorMessage = null,
                aiMissingKeyPrompt = false,
                examConfig = ExamConfig(
                    track = track,
                    mode = ExamMode.MULTI_ACT,
                    selectedActIds = defaultUnitIds,
                    selectedTopics = emptySet(),
                    selectedBcsBatches = emptySet(),
                    selectedBankCategories = emptySet(),
                    questionCount = defaultQuestionCount,
                    timerMinutes = defaultTimerMins,
                    negativeMarking = penalty > 0.0,
                    negativePenalty = penalty,
                    useUnlimitedAi = false
                ),
                pdfTargetTrack = if (track == ExamTrack.BCS_PRELIM) state.pdfTargetTrack else track,
                pdfTargetActId = when (track) {
                    ExamTrack.BANK_JOB -> "bank_gk"
                    ExamTrack.POLICE_SI -> "psi_law"
                    ExamTrack.CUSTOM_JOBS -> activeCustom.subjects.firstOrNull()?.id ?: "general"
                    ExamTrack.BAR_COUNCIL -> if (state.pdfTargetActId in ActsRegistry.allActs.map { it.id }) state.pdfTargetActId else "cpc_1908"
                    ExamTrack.BCS_PRELIM -> state.pdfTargetActId
                }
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

    // ---- AI Auto-Find & Auto-Add Engine (Bar Council, BCS & Bank Job) ----

    fun setAutoAddCount(count: Int) {
        _uiState.update { it.copy(autoAddCount = count.coerceIn(5, 50)) }
    }

    fun setAutoAddTargetId(targetId: String) {
        _uiState.update { it.copy(autoAddTargetId = targetId) }
    }

    fun setAutoAddBankCategory(categoryId: String) {
        _uiState.update { it.copy(autoAddBankCategory = categoryId) }
    }

    fun setAutoAddDifficulty(difficulty: DifficultyLevel) {
        _uiState.update { it.copy(autoAddDifficulty = difficulty) }
    }

    fun autoFindAndAddQuestions(
        track: ExamTrack = _uiState.value.activeTrack,
        targetId: String = _uiState.value.autoAddTargetId,
        count: Int = _uiState.value.autoAddCount
    ) {
        val state = _uiState.value
        if (state.autoAddGenerating) return

        val targetIds = if (targetId == "ALL" || targetId.isBlank()) {
            when (track) {
                ExamTrack.BCS_PRELIM -> BcsRegistry.allSubjectIds
                ExamTrack.BANK_JOB -> BankRegistry.allSubjectIds
                ExamTrack.POLICE_SI -> PoliceSiRegistry.allSubjectIds
                ExamTrack.CUSTOM_JOBS -> state.activeCustomJobTrack.subjects.map { it.id }.toSet()
                ExamTrack.BAR_COUNCIL -> ActsRegistry.allActs.map { it.id }.toSet()
            }
        } else {
            setOf(targetId)
        }

        val targetLabel = if (targetId == "ALL" || targetId.isBlank()) {
            if (state.language.isBangla) {
                when (track) {
                    ExamTrack.BCS_PRELIM -> "সব ১০টি বিসিএস বিষয়"
                    ExamTrack.BANK_JOB -> "সব ৬টি ব্যাংক বিষয়"
                    ExamTrack.POLICE_SI -> "সব ৫টি পুলিশ এসআই বিষয়"
                    ExamTrack.CUSTOM_JOBS -> state.activeCustomJobTrack.shortBn
                    ExamTrack.BAR_COUNCIL -> "সব ৭টি মূল আইন"
                }
            } else {
                when (track) {
                    ExamTrack.BCS_PRELIM -> "All 10 BCS Subjects"
                    ExamTrack.BANK_JOB -> "All 6 Bank Subjects"
                    ExamTrack.POLICE_SI -> "All 5 Police SI Subjects"
                    ExamTrack.CUSTOM_JOBS -> state.activeCustomJobTrack.shortEn
                    ExamTrack.BAR_COUNCIL -> "All 7 Core Acts"
                }
            }
        } else {
            val unit = BcsRegistry.findUnitAnywhere(targetId, state.customJobTracks)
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
            val bankCat = if (track == ExamTrack.BANK_JOB) state.autoAddBankCategory else ""
            val customJob = if (track == ExamTrack.CUSTOM_JOBS) state.activeCustomJobTrack else null
            val result = GeminiMcqGenerator.generateAutoAddQuestions(
                apiKey = state.geminiApiKey,
                track = track,
                targetIds = targetIds,
                topicOrSectionFocus = "",
                count = count,
                difficulty = state.autoAddDifficulty,
                language = state.language,
                avoidSummaries = avoidSummaries,
                bankCategory = bankCat,
                customTrack = customJob,
                model = state.geminiModel,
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
                },
                onModelSwitch = { msg ->
                    _uiState.update { it.copy(autoAddStatusText = msg) }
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

                    when (track) {
                        ExamTrack.BCS_PRELIM -> {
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
                        }

                        ExamTrack.BANK_JOB -> {
                            persistBankQuestions(uniqueNew, announce = false)
                            _uiState.update {
                                it.copy(
                                    autoAddGenerating = false,
                                    autoAddStatusText = "",
                                    shortagePrompt = null,
                                    statusMessage = if (it.language.isBangla)
                                        "${uniqueNew.size}টি নতুন ব্যাংক জব প্রশ্ন যুক্ত ও সংরক্ষিত হয়েছে!"
                                    else "Auto-added ${uniqueNew.size} unique Bank Job questions offline!"
                                )
                            }
                        }

                        ExamTrack.POLICE_SI -> {
                            persistPoliceSiQuestions(uniqueNew, announce = false)
                            _uiState.update {
                                it.copy(
                                    autoAddGenerating = false,
                                    autoAddStatusText = "",
                                    shortagePrompt = null,
                                    statusMessage = if (it.language.isBangla)
                                        "${uniqueNew.size}টি নতুন পুলিশ এসআই প্রশ্ন যুক্ত ও সংরক্ষিত হয়েছে!"
                                    else "Auto-added ${uniqueNew.size} unique Police SI questions offline!"
                                )
                            }
                        }

                        ExamTrack.CUSTOM_JOBS -> {
                            persistCustomJobQuestions(freshState.activeCustomJobId, uniqueNew, announce = false)
                            _uiState.update {
                                it.copy(
                                    autoAddGenerating = false,
                                    autoAddStatusText = "",
                                    shortagePrompt = null,
                                    statusMessage = if (it.language.isBangla)
                                        "${uniqueNew.size}টি নতুন প্রশ্ন ${freshState.activeCustomJobTrack.shortBn}-এ যুক্ত হয়েছে!"
                                    else "Auto-added ${uniqueNew.size} unique MCQs to ${freshState.activeCustomJobTrack.shortEn}!"
                                )
                            }
                        }

                        ExamTrack.BAR_COUNCIL -> {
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
        when (_uiState.value.activeTrack) {
            ExamTrack.BCS_PRELIM -> quickStartBcsOfficialMock()
            ExamTrack.BANK_JOB -> quickStartBankOfficialMock()
            ExamTrack.POLICE_SI -> quickStartPoliceSiOfficialMock()
            ExamTrack.CUSTOM_JOBS -> {
                val job = _uiState.value.activeCustomJobTrack
                val unseen = _uiState.value.customJobTotalUnseen
                val cfg = ExamConfig(
                    track = ExamTrack.CUSTOM_JOBS,
                    mode = ExamMode.MULTI_ACT,
                    selectedActIds = job.subjects.map { it.id }.toSet(),
                    questionCount = if (unseen in 1 until job.defaultQuestions) unseen else job.defaultQuestions,
                    timerMinutes = job.defaultTimerMins,
                    negativeMarking = job.negativePenalty > 0.0,
                    negativePenalty = job.negativePenalty
                )
                _uiState.update { it.copy(examConfig = cfg) }
                tryStartExam(cfg)
            }
            ExamTrack.BAR_COUNCIL -> {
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
    }

    /**
     * Official 100-Mark / 60-Min Police SI Mock (toggleable -0.25 negative marking).
     */
    fun quickStartPoliceSiOfficialMock() {
        val state = _uiState.value
        val unseenPool = state.policeSiQuestions.filter { it.id !in state.policeSiSeenQuestionIds }
        val cfg = ExamConfig(
            track = ExamTrack.POLICE_SI,
            mode = ExamMode.MULTI_ACT,
            selectedActIds = PoliceSiRegistry.allSubjectIds,
            questionCount = 100,
            useAllUnseen = false,
            timerMinutes = 60,
            noTimer = false,
            negativeMarking = true,
            negativePenalty = 0.25,
            useUnlimitedAi = false
        )
        _uiState.update { it.copy(activeTrack = ExamTrack.POLICE_SI, examConfig = cfg) }

        if (unseenPool.isEmpty()) {
            _uiState.update {
                it.copy(
                    shortagePrompt = ShortagePrompt(
                        requested = 100,
                        available = 0,
                        actIds = PoliceSiRegistry.allSubjectIds,
                        track = ExamTrack.POLICE_SI
                    )
                )
            }
            return
        }

        val picked = mutableListOf<McqQuestion>()
        val usedIds = mutableSetOf<String>()
        val bySubject = unseenPool.groupBy { it.actId }
        PoliceSiRegistry.mockDistribution.forEach { (subjectId, quota) ->
            bySubject[subjectId].orEmpty().shuffled().take(quota).forEach { q ->
                if (usedIds.add(q.id)) picked.add(q)
            }
        }
        val targetSize = minOf(100, unseenPool.size)
        if (picked.size < targetSize) {
            unseenPool.filter { it.id !in usedIds }.shuffled().take(targetSize - picked.size).forEach {
                if (usedIds.add(it.id)) picked.add(it)
            }
        }
        launchExamSession(
            picked,
            cfg,
            isRetake = false,
            customTitle = "Official 100-Mark Police SI Mock" to "পূর্ণাঙ্গ ১০০-নম্বর পুলিশ এসআই মক"
        )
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

    /**
     * Official 100-Mark / 60-Minute Bank Job Mock (-0.25 negative marking).
     * Balanced distribution: Bangla 20, English 20, Math 20, GK & Banking 20, ICT 10, Analytical 10.
     * Falls back cleanly to remaining unseen items if one subject has fewer than its quota.
     */
    fun quickStartBankOfficialMock() {
        val state = _uiState.value
        val unseenPool = state.bankQuestions.filter { it.id !in state.bankSeenQuestionIds }
        val cfg = ExamConfig(
            track = ExamTrack.BANK_JOB,
            mode = ExamMode.MULTI_ACT,
            selectedActIds = BankRegistry.allSubjectIds,
            selectedTopics = emptySet(),
            selectedBankCategories = emptySet(),
            questionCount = 100,
            useAllUnseen = false,
            timerMinutes = 60,
            noTimer = false,
            negativeMarking = true,
            negativePenalty = 0.25,
            useUnlimitedAi = false
        )
        _uiState.update { it.copy(activeTrack = ExamTrack.BANK_JOB, examConfig = cfg) }

        if (unseenPool.isEmpty()) {
            _uiState.update {
                it.copy(
                    shortagePrompt = ShortagePrompt(
                        requested = 100,
                        available = 0,
                        actIds = BankRegistry.allSubjectIds,
                        track = ExamTrack.BANK_JOB
                    )
                )
            }
            return
        }

        val picked = mutableListOf<McqQuestion>()
        val usedIds = mutableSetOf<String>()
        val bySubject = unseenPool.groupBy { it.actId }
        BankRegistry.mockDistribution.forEach { (subjectId, quota) ->
            val candidates = bySubject[subjectId].orEmpty().shuffled().take(quota)
            candidates.forEach { q ->
                if (usedIds.add(q.id)) picked.add(q)
            }
        }
        val targetSize = minOf(100, unseenPool.size)
        if (picked.size < targetSize) {
            unseenPool.filter { it.id !in usedIds }.shuffled().take(targetSize - picked.size).forEach {
                if (usedIds.add(it.id)) picked.add(it)
            }
        }
        launchExamSession(picked, cfg, isRetake = false, customTitle = "Official 100-Mark Bank Mock" to "পূর্ণাঙ্গ ১০০-নম্বর ব্যাংক মক")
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
                        if (cfg.track == ExamTrack.BAR_COUNCIL) "অনুগ্রহ করে অন্তত একটি আইন নির্বাচন করুন।"
                        else "অনুগ্রহ করে অন্তত একটি বিষয় নির্বাচন করুন।"
                    } else {
                        if (cfg.track == ExamTrack.BAR_COUNCIL) "Please select at least one Act."
                        else "Please select at least one subject."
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
            val unit = BcsRegistry.findUnitAnywhere(cfg.selectedActIds.first(), state.customJobTracks)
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

            val bankCat = if (cfg.track == ExamTrack.BANK_JOB) {
                cfg.selectedBankCategories.firstOrNull() ?: state.autoAddBankCategory
            } else ""
            when (val res = GeminiMcqGenerator.generateFreshExamQuestions(
                apiKey = state.geminiApiKey,
                actIds = cfg.selectedActIds,
                topicOrSectionFocus = focus,
                count = count,
                difficulty = cfg.aiDifficulty,
                language = state.language,
                avoidSummaries = avoidSummaries,
                track = cfg.track,
                bankCategory = bankCat,
                customTrack = if (cfg.track == ExamTrack.CUSTOM_JOBS) state.activeCustomJobTrack else null,
                model = state.geminiModel,
                onModelSwitch = { msg ->
                    _uiState.update { it.copy(aiLoadingText = msg) }
                }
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

                    when (cfg.track) {
                        ExamTrack.BCS_PRELIM -> {
                            val existingCustom = freshState.bcsQuestions.filter { it.isCustom }
                            val mergedCustom = mergeUniqueById(existingCustom, uniqueNew)
                            withContext(Dispatchers.IO) { storage.saveBcsQuestions(mergedCustom) }
                            _uiState.update {
                                it.copy(
                                    bcsQuestions = mergeUniqueById(BcsSeedQuestions.questions, mergedCustom),
                                    cloudSync = it.cloudSync.copy(totalSynced = mergedCustom.size)
                                )
                            }
                        }
                        ExamTrack.BANK_JOB -> persistBankQuestions(uniqueNew, announce = false)
                        ExamTrack.POLICE_SI -> persistPoliceSiQuestions(uniqueNew, announce = false)
                        ExamTrack.CUSTOM_JOBS -> persistCustomJobQuestions(freshState.activeCustomJobId, uniqueNew, announce = false)
                        ExamTrack.BAR_COUNCIL -> persistCustomQuestions(uniqueNew, announce = false)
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
            val bankCatMatch = if (cfg.track == ExamTrack.BANK_JOB && cfg.selectedBankCategories.isNotEmpty()) {
                q.bankCategory in cfg.selectedBankCategories
            } else true
            val unseenMatch = q.id !in seen
            unitMatch && topicMatch && batchMatch && bankCatMatch && unseenMatch
        }
    }

    private fun launchExamSession(
        selectedQuestions: List<McqQuestion>,
        cfg: ExamConfig,
        isRetake: Boolean,
        customTitle: Pair<String, String>? = null
    ) {
        val instances = selectedQuestions.map { q ->
            ExamQuestionInstance(
                question = q,
                optionOrder = listOf(0, 1, 2, 3).shuffled(),
                lockedDisplayIndex = null
            )
        }
        val (titleEn, titleBn) = customTitle ?: when {
            isRetake -> "Retake Wrong Questions" to "ভুল প্রশ্নগুলোর পুনরায় পরীক্ষা"
            cfg.useUnlimitedAi && cfg.track == ExamTrack.BCS_PRELIM ->
                "Fresh AI BCS Exam (${selectedQuestions.size})" to "নতুন AI বিসিএস পরীক্ষা (${selectedQuestions.size})"
            cfg.useUnlimitedAi && cfg.track == ExamTrack.BANK_JOB ->
                "Fresh AI Bank Exam (${selectedQuestions.size})" to "নতুন AI ব্যাংক পরীক্ষা (${selectedQuestions.size})"
            cfg.useUnlimitedAi && cfg.track == ExamTrack.POLICE_SI ->
                "Fresh AI Police SI Exam (${selectedQuestions.size})" to "নতুন AI পুলিশ এসআই পরীক্ষা (${selectedQuestions.size})"
            cfg.useUnlimitedAi && cfg.track == ExamTrack.CUSTOM_JOBS ->
                "Fresh AI ${_uiState.value.activeCustomJobTrack.shortEn} Exam" to "নতুন AI ${_uiState.value.activeCustomJobTrack.shortBn} পরীক্ষা"
            cfg.useUnlimitedAi ->
                "Fresh AI Bare Act Exam (${selectedQuestions.size})" to "নতুন AI মূল আইন পরীক্ষা (${selectedQuestions.size})"
            cfg.track == ExamTrack.BCS_PRELIM && cfg.mode == ExamMode.MULTI_ACT && cfg.selectedActIds.size == BcsRegistry.allSubjects.size ->
                "BCS Prelim Mock (${selectedQuestions.size})" to "বিসিএস প্রিলি মক (${selectedQuestions.size})"
            cfg.track == ExamTrack.BCS_PRELIM -> {
                val subj = BcsRegistry.findById(cfg.selectedActIds.firstOrNull() ?: "")
                (subj?.nameEn ?: "BCS Practice") to (subj?.nameBn ?: "বিসিএস অনুশীলন")
            }
            cfg.track == ExamTrack.BANK_JOB && cfg.mode == ExamMode.MULTI_ACT && cfg.selectedActIds.size == BankRegistry.allSubjects.size ->
                "Bank Job Mock (${selectedQuestions.size})" to "ব্যাংক জব মক (${selectedQuestions.size})"
            cfg.track == ExamTrack.BANK_JOB -> {
                val subj = BankRegistry.findById(cfg.selectedActIds.firstOrNull() ?: "")
                (subj?.nameEn ?: "Bank Job Practice") to (subj?.nameBn ?: "ব্যাংক জব অনুশীলন")
            }
            cfg.track == ExamTrack.POLICE_SI && cfg.mode == ExamMode.MULTI_ACT && cfg.selectedActIds.size == PoliceSiRegistry.allSubjects.size ->
                "Police SI Mock (${selectedQuestions.size})" to "পুলিশ এসআই মক (${selectedQuestions.size})"
            cfg.track == ExamTrack.POLICE_SI -> {
                val subj = PoliceSiRegistry.findById(cfg.selectedActIds.firstOrNull() ?: "")
                (subj?.nameEn ?: "Police SI Practice") to (subj?.nameBn ?: "পুলিশ এসআই অনুশীলন")
            }
            cfg.track == ExamTrack.CUSTOM_JOBS -> {
                val job = _uiState.value.activeCustomJobTrack
                "${job.nameEn} (${selectedQuestions.size})" to "${job.nameBn} (${selectedQuestions.size})"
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
            val q = inst.question
            val richSource = buildSourceLabel(q)
            AttemptQuestionRecord(
                questionId = q.id,
                actId = q.actId,
                topicEn = q.topicEn,
                topicBn = q.topicBn,
                questionEn = q.questionEn,
                questionBn = q.questionBn,
                optionsEn = q.optionsEn,
                optionsBn = q.optionsBn,
                correctIndex = q.correctIndex,
                optionOrder = inst.optionOrder,
                lockedDisplayIndex = inst.lockedDisplayIndex,
                reference = q.reference,
                explanationEn = q.explanationEn,
                explanationBn = q.explanationBn,
                sourceLabel = richSource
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

        when (track) {
            ExamTrack.BCS_PRELIM -> {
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
            }

            ExamTrack.BANK_JOB -> {
                val (updatedSeen, updatedFps) = if (session.isRetakeWrongOnly) {
                    state.bankSeenQuestionIds to state.bankSeenFingerprints
                } else {
                    val newSeen = state.bankSeenQuestionIds + records.map { it.questionId }
                    val newFps = state.bankSeenFingerprints + records.map { QuestionDeduplicator.fingerprint(it.questionEn) }
                    viewModelScope.launch(Dispatchers.IO) {
                        storage.saveBankSeenQuestions(newSeen)
                        storage.saveBankSeenFingerprints(newFps)
                    }
                    newSeen to newFps
                }
                val updatedHistory = listOf(attempt) + state.bankHistory
                viewModelScope.launch(Dispatchers.IO) { storage.saveBankHistory(updatedHistory) }
                _uiState.update {
                    it.copy(
                        bankSeenQuestionIds = updatedSeen,
                        bankSeenFingerprints = updatedFps,
                        bankHistory = updatedHistory,
                        activeSession = null,
                        activeResult = attempt,
                        resultFilter = ResultFilter.ALL,
                        activeScreen = ActiveScreen.EXAM_RESULT,
                        showSubmitConfirm = false,
                        showNavigator = false
                    )
                }
            }

            ExamTrack.POLICE_SI -> {
                val (updatedSeen, updatedFps) = if (session.isRetakeWrongOnly) {
                    state.policeSiSeenQuestionIds to state.policeSiSeenFingerprints
                } else {
                    val newSeen = state.policeSiSeenQuestionIds + records.map { it.questionId }
                    val newFps = state.policeSiSeenFingerprints + records.map { QuestionDeduplicator.fingerprint(it.questionEn) }
                    viewModelScope.launch(Dispatchers.IO) {
                        storage.savePoliceSiSeenQuestions(newSeen)
                        storage.savePoliceSiSeenFingerprints(newFps)
                    }
                    newSeen to newFps
                }
                val updatedHistory = listOf(attempt) + state.policeSiHistory
                viewModelScope.launch(Dispatchers.IO) { storage.savePoliceSiHistory(updatedHistory) }
                _uiState.update {
                    it.copy(
                        policeSiSeenQuestionIds = updatedSeen,
                        policeSiSeenFingerprints = updatedFps,
                        policeSiHistory = updatedHistory,
                        activeSession = null,
                        activeResult = attempt,
                        resultFilter = ResultFilter.ALL,
                        activeScreen = ActiveScreen.EXAM_RESULT,
                        showSubmitConfirm = false,
                        showNavigator = false
                    )
                }
            }

            ExamTrack.CUSTOM_JOBS -> {
                val trackId = state.activeCustomJobId
                val (updatedSeen, updatedFps) = if (session.isRetakeWrongOnly) {
                    state.customJobSeenQuestionIds to state.customJobSeenFingerprints
                } else {
                    val newSeen = state.customJobSeenQuestionIds + records.map { it.questionId }
                    val newFps = state.customJobSeenFingerprints + records.map { QuestionDeduplicator.fingerprint(it.questionEn) }
                    viewModelScope.launch(Dispatchers.IO) {
                        storage.saveCustomJobSeenQuestions(trackId, newSeen)
                        storage.saveCustomJobSeenFingerprints(trackId, newFps)
                    }
                    newSeen to newFps
                }
                val updatedHistory = listOf(attempt) + state.customJobHistory
                viewModelScope.launch(Dispatchers.IO) { storage.saveCustomJobHistory(trackId, updatedHistory) }
                _uiState.update {
                    it.copy(
                        customJobSeenQuestionIds = updatedSeen,
                        customJobSeenFingerprints = updatedFps,
                        customJobHistory = updatedHistory,
                        activeSession = null,
                        activeResult = attempt,
                        resultFilter = ResultFilter.ALL,
                        activeScreen = ActiveScreen.EXAM_RESULT,
                        showSubmitConfirm = false,
                        showNavigator = false
                    )
                }
            }

            ExamTrack.BAR_COUNCIL -> {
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
        recordStudyActivity(
            isDailyGkQuiz = session.titleEn.startsWith("Daily GK Quiz", ignoreCase = true),
            isFullMock = !session.isRetakeWrongOnly && (
                records.size >= 10 ||
                    session.titleEn.contains("Mock", ignoreCase = true) ||
                    session.titleEn.contains("Full", ignoreCase = true)
                )
        )
    }

    private fun recordStudyActivity(isDailyGkQuiz: Boolean = false, isFullMock: Boolean = false) {
        val today = DailyGkService.todayDateKey()
        val yesterday = DailyGkService.todayDateKey(System.currentTimeMillis() - 86_400_000L)
        val lastDate = storage.loadLastStudyDateKey()
        val currentStreak = storage.loadStudyStreakCount()
        val newStreak = when (lastDate) {
            today -> currentStreak.coerceAtLeast(1)
            yesterday -> currentStreak + 1
            else -> 1
        }
        storage.saveStudyStreak(newStreak, today)
        if (isDailyGkQuiz) storage.saveJourneyDailyGkDate(today)
        if (isFullMock) storage.saveJourneyFullMockDone(true)

        _uiState.update {
            it.copy(
                studyStreakCount = newStreak,
                journeyDailyGkDone = it.journeyDailyGkDone || isDailyGkQuiz,
                journeyFullMockDone = it.journeyFullMockDone || isFullMock
            )
        }
    }

    fun saveUserDisplayName(rawName: String) {
        val cleaned = rawName.trim().take(40)
        storage.saveUserDisplayName(cleaned)
        val isBn = _uiState.value.language == AppLanguage.BN
        val message = if (cleaned.isNotEmpty()) {
            if (isBn) "নাম সংরক্ষিত হয়েছে: $cleaned" else "Name saved: $cleaned"
        } else {
            if (isBn) "কাস্টম নাম মুছে ফেলা হয়েছে" else "Custom name cleared"
        }
        _uiState.update { it.copy(userDisplayName = cleaned, statusMessage = message) }
    }

    fun openStudyMode(actId: String? = null) {
        _uiState.update {
            it.copy(
                studyModeActId = actId,
                activeScreen = ActiveScreen.STUDY_MODE
            )
        }
    }

    fun openPdfImportScreen() {
        _uiState.update {
            it.copy(activeScreen = ActiveScreen.PDF_IMPORT)
        }
    }

    fun setShowAutoSyncSheet(show: Boolean) {
        _uiState.update { it.copy(showAutoSyncSheet = show) }
    }

    fun setShowTrackSwitcherSheet(show: Boolean) {
        _uiState.update { it.copy(showTrackSwitcherSheet = show) }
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

    private fun buildSourceLabel(q: McqQuestion): String {
        val unit = BcsRegistry.findUnitAnywhere(q.actId, _uiState.value.customJobTracks)
        val raw = q.reference.trim().ifBlank { q.bcsBatch.trim() }.ifBlank { q.examTag.trim() }
        return sanitizeSourceLabel(
            raw = raw,
            subjectEn = unit?.shortCode ?: q.topicEn,
            subjectBn = unit?.shortCode ?: q.topicBn,
            preferBn = false,
            isBcsTrack = q.track == ExamTrack.BCS_PRELIM || q.actId.startsWith("bcs_")
        )
    }

    fun generateExplanationForRecord(record: AttemptQuestionRecord) {
        val state = _uiState.value
        val attempt = state.activeResult ?: return
        if (record.questionId in state.explainingQuestionIds) return
        if (!state.hasGeminiKey) {
            _uiState.update {
                it.copy(
                    statusMessage = if (it.language.isBangla) {
                        "ব্যাখ্যা তৈরি করতে Settings থেকে Gemini API Key যোগ করুন।"
                    } else {
                        "Add a Gemini API key in About & Settings to generate explanations."
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(explainingQuestionIds = it.explainingQuestionIds + record.questionId)
            }
            val result = explainSingleRecord(state, attempt, record)
            _uiState.update { it.copy(explainingQuestionIds = it.explainingQuestionIds - record.questionId) }
            if (result is ExplainResult.Error) {
                _uiState.update { it.copy(statusMessage = result.message) }
            }
        }
    }

    fun explainAllMissingInAttempt(attempt: ExamAttempt) {
        val state = _uiState.value
        if (state.explainAllInProgress) return
        val missing = attempt.records.filter { it.isMissingExplanation }
        if (missing.isEmpty()) return
        if (!state.hasGeminiKey) {
            _uiState.update {
                it.copy(
                    statusMessage = if (it.language.isBangla) {
                        "ব্যাখ্যা তৈরি করতে Settings থেকে Gemini API Key যোগ করুন।"
                    } else {
                        "Add a Gemini API key in About & Settings to generate explanations."
                    }
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    explainAllInProgress = true,
                    explainProgressDone = 0,
                    explainProgressTotal = missing.size,
                    statusMessage = if (it.language.isBangla) {
                        "${missing.size}টি প্রশ্নের ব্যাখ্যা তৈরি হচ্ছে..."
                    } else {
                        "Generating explanations for ${missing.size} questions..."
                    }
                )
            }
            var generated = 0
            for ((idx, rec) in missing.withIndex()) {
                val liveState = _uiState.value
                val liveAttempt = liveState.activeResult ?: break
                _uiState.update {
                    it.copy(
                        explainingQuestionIds = it.explainingQuestionIds + rec.questionId,
                        explainProgressDone = idx
                    )
                }
                val res = explainSingleRecord(liveState, liveAttempt, rec)
                _uiState.update {
                    it.copy(
                        explainingQuestionIds = it.explainingQuestionIds - rec.questionId,
                        explainProgressDone = idx + 1
                    )
                }
                if (res is ExplainResult.Success) {
                    generated++
                } else if (res is ExplainResult.Error && res.isMissingKey) {
                    break
                }
            }
            _uiState.update {
                it.copy(
                    explainAllInProgress = false,
                    explainProgressDone = 0,
                    explainProgressTotal = 0,
                    statusMessage = if (it.language.isBangla) {
                        "${generated}টি প্রশ্নের ব্যাখ্যা ও সূত্র স্থায়ীভাবে সংরক্ষিত হয়েছে।"
                    } else {
                        "Saved $generated generated explanations & sources offline."
                    }
                )
            }
        }
    }

    private suspend fun explainSingleRecord(
        state: PrepUiState,
        attempt: ExamAttempt,
        record: AttemptQuestionRecord
    ): ExplainResult {
        val respondInBangla = record.isQuestionBangla(state.language.isBangla)
        val qText = if (respondInBangla) record.questionBn.ifBlank { record.questionEn } else record.questionEn.ifBlank { record.questionBn }
        val opts = if (respondInBangla) record.optionsBn.ifEmpty { record.optionsEn } else record.optionsEn.ifEmpty { record.optionsBn }
        val unitName = BcsRegistry.findUnitAnywhere(record.actId, state.customJobTracks)?.nameEn ?: record.topicEn
        val res = GeminiMcqGenerator.explainQuestion(
            apiKey = state.geminiApiKey,
            model = state.geminiModel,
            questionText = qText,
            options = opts,
            correctIndex = record.correctIndex,
            selectedIndex = record.selectedOriginalIndex,
            existingReference = record.resolvedSource,
            subjectName = unitName,
            respondInBangla = respondInBangla,
            onModelSwitch = { msg ->
                _uiState.update { it.copy(statusMessage = msg) }
            }
        )
        if (res is ExplainResult.Success) {
            cacheExplanationPermanently(
                track = attempt.track,
                attemptId = attempt.id,
                questionId = record.questionId,
                source = res.source,
                explanation = res.explanation,
                isBangla = respondInBangla
            )
        }
        return res
    }

    private fun cacheExplanationPermanently(
        track: ExamTrack,
        attemptId: String,
        questionId: String,
        source: String,
        explanation: String,
        isBangla: Boolean
    ) {
        val patchRecord: (AttemptQuestionRecord) -> AttemptQuestionRecord = { rec ->
            if (rec.questionId != questionId) rec
            else {
                val cleanSrc = sanitizeSourceLabel(
                    raw = source.ifBlank { rec.sourceLabel.ifBlank { rec.reference } },
                    subjectEn = rec.topicEn,
                    subjectBn = rec.topicBn,
                    preferBn = isBangla,
                    isBcsTrack = track == ExamTrack.BCS_PRELIM
                )
                rec.copy(
                    reference = if (rec.reference.isBlank() || rec.reference.contains("canonical", ignoreCase = true) || rec.reference.contains(".json", ignoreCase = true)) cleanSrc else rec.reference,
                    sourceLabel = cleanSrc,
                    explanationEn = if (!isBangla || isBoilerplateExplanation(rec.explanationEn)) explanation else rec.explanationEn,
                    explanationBn = if (isBangla || isBoilerplateExplanation(rec.explanationBn)) explanation else rec.explanationBn
                )
            }
        }
        val patchQuestion: (McqQuestion) -> McqQuestion = { q ->
            if (q.id != questionId) q
            else {
                val cleanSrc = sanitizeSourceLabel(
                    raw = source.ifBlank { q.reference },
                    subjectEn = q.topicEn,
                    subjectBn = q.topicBn,
                    preferBn = isBangla,
                    isBcsTrack = track == ExamTrack.BCS_PRELIM
                )
                q.copy(
                    reference = if (q.reference.isBlank() || q.reference.contains("canonical", ignoreCase = true) || q.reference.contains(".json", ignoreCase = true)) cleanSrc else q.reference,
                    explanationEn = if (!isBangla || isBoilerplateExplanation(q.explanationEn)) explanation else q.explanationEn,
                    explanationBn = if (isBangla || isBoilerplateExplanation(q.explanationBn)) explanation else q.explanationBn
                )
            }
        }

        val state = _uiState.value
        val updatedActive = state.activeResult?.let { att ->
            if (att.id == attemptId) att.copy(records = att.records.map(patchRecord)) else att
        }

        when (track) {
            ExamTrack.BAR_COUNCIL -> {
                val updatedHistory = state.history.map { att ->
                    if (att.id == attemptId) att.copy(records = att.records.map(patchRecord)) else att
                }
                val updatedQs = state.allQuestions.map(patchQuestion)
                val customOnly = updatedQs.filter { it.isCustom }
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveHistory(updatedHistory)
                    if (customOnly.any { it.id == questionId }) storage.saveCustomQuestions(customOnly)
                }
                _uiState.update { it.copy(history = updatedHistory, allQuestions = updatedQs, activeResult = updatedActive) }
            }
            ExamTrack.BCS_PRELIM -> {
                val updatedHistory = state.bcsHistory.map { att ->
                    if (att.id == attemptId) att.copy(records = att.records.map(patchRecord)) else att
                }
                val updatedQs = state.bcsQuestions.map(patchQuestion)
                val savedOnly = updatedQs.filter { it.isCustom }
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveBcsHistory(updatedHistory)
                    storage.saveBcsQuestions(savedOnly)
                }
                _uiState.update { it.copy(bcsHistory = updatedHistory, bcsQuestions = updatedQs, activeResult = updatedActive) }
            }
            ExamTrack.BANK_JOB -> {
                val updatedHistory = state.bankHistory.map { att ->
                    if (att.id == attemptId) att.copy(records = att.records.map(patchRecord)) else att
                }
                val updatedQs = state.bankQuestions.map(patchQuestion)
                val savedOnly = updatedQs.filter { it.isCustom }
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveBankHistory(updatedHistory)
                    storage.saveBankQuestions(savedOnly)
                }
                _uiState.update { it.copy(bankHistory = updatedHistory, bankQuestions = updatedQs, activeResult = updatedActive) }
            }
            ExamTrack.POLICE_SI -> {
                val updatedHistory = state.policeSiHistory.map { att ->
                    if (att.id == attemptId) att.copy(records = att.records.map(patchRecord)) else att
                }
                val updatedQs = state.policeSiQuestions.map(patchQuestion)
                val savedOnly = updatedQs.filter { it.isCustom }
                viewModelScope.launch(Dispatchers.IO) {
                    storage.savePoliceSiHistory(updatedHistory)
                    storage.savePoliceSiQuestions(savedOnly)
                }
                _uiState.update { it.copy(policeSiHistory = updatedHistory, policeSiQuestions = updatedQs, activeResult = updatedActive) }
            }
            ExamTrack.CUSTOM_JOBS -> {
                val trackId = state.activeCustomJobId
                val updatedHistory = state.customJobHistory.map { att ->
                    if (att.id == attemptId) att.copy(records = att.records.map(patchRecord)) else att
                }
                val updatedQs = state.customJobQuestions.map(patchQuestion)
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveCustomJobHistory(trackId, updatedHistory)
                    storage.saveCustomJobQuestions(trackId, updatedQs)
                }
                _uiState.update { it.copy(customJobHistory = updatedHistory, customJobQuestions = updatedQs, activeResult = updatedActive) }
            }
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
        when (track) {
            ExamTrack.BCS_PRELIM -> {
                val updated = _uiState.value.bcsHistory.filterNot { it.id == attemptId }
                viewModelScope.launch(Dispatchers.IO) { storage.saveBcsHistory(updated) }
                _uiState.update { it.copy(bcsHistory = updated) }
            }
            ExamTrack.BANK_JOB -> {
                val updated = _uiState.value.bankHistory.filterNot { it.id == attemptId }
                viewModelScope.launch(Dispatchers.IO) { storage.saveBankHistory(updated) }
                _uiState.update { it.copy(bankHistory = updated) }
            }
            ExamTrack.POLICE_SI -> {
                val updated = _uiState.value.policeSiHistory.filterNot { it.id == attemptId }
                viewModelScope.launch(Dispatchers.IO) { storage.savePoliceSiHistory(updated) }
                _uiState.update { it.copy(policeSiHistory = updated) }
            }
            ExamTrack.CUSTOM_JOBS -> {
                val tid = _uiState.value.activeCustomJobId
                val updated = _uiState.value.customJobHistory.filterNot { it.id == attemptId }
                viewModelScope.launch(Dispatchers.IO) { storage.saveCustomJobHistory(tid, updated) }
                _uiState.update { it.copy(customJobHistory = updated) }
            }
            ExamTrack.BAR_COUNCIL -> {
                val updated = _uiState.value.history.filterNot { it.id == attemptId }
                storage.saveHistory(updated)
                _uiState.update { it.copy(history = updated) }
            }
        }
    }

    fun clearAllHistory(track: ExamTrack = _uiState.value.historyTrackFilter) {
        when (track) {
            ExamTrack.BCS_PRELIM -> {
                viewModelScope.launch(Dispatchers.IO) { storage.saveBcsHistory(emptyList()) }
                _uiState.update { it.copy(bcsHistory = emptyList()) }
            }
            ExamTrack.BANK_JOB -> {
                viewModelScope.launch(Dispatchers.IO) { storage.saveBankHistory(emptyList()) }
                _uiState.update { it.copy(bankHistory = emptyList()) }
            }
            ExamTrack.POLICE_SI -> {
                viewModelScope.launch(Dispatchers.IO) { storage.savePoliceSiHistory(emptyList()) }
                _uiState.update { it.copy(policeSiHistory = emptyList()) }
            }
            ExamTrack.CUSTOM_JOBS -> {
                val tid = _uiState.value.activeCustomJobId
                viewModelScope.launch(Dispatchers.IO) { storage.saveCustomJobHistory(tid, emptyList()) }
                _uiState.update { it.copy(customJobHistory = emptyList()) }
            }
            ExamTrack.BAR_COUNCIL -> {
                storage.saveHistory(emptyList())
                _uiState.update { it.copy(history = emptyList()) }
            }
        }
    }

    // ---- Reset Attempted Questions (Track-Scoped) ----

    private fun resetSeenUnits(unitIds: Set<String>, track: ExamTrack) {
        val state = _uiState.value
        val toRemoveQ = state.questionsForTrack(track).filter { it.actId in unitIds }
        val toRemoveIds = toRemoveQ.map { it.id }.toSet()
        val toRemoveFps = toRemoveQ.map { QuestionDeduplicator.fingerprint(it.questionEn) }.toSet()
        when (track) {
            ExamTrack.BCS_PRELIM -> {
                val updated = state.bcsSeenQuestionIds - toRemoveIds
                val updatedFps = state.bcsSeenFingerprints - toRemoveFps
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveBcsSeenQuestions(updated)
                    storage.saveBcsSeenFingerprints(updatedFps)
                }
                _uiState.update { it.copy(bcsSeenQuestionIds = updated, bcsSeenFingerprints = updatedFps) }
            }
            ExamTrack.BANK_JOB -> {
                val updated = state.bankSeenQuestionIds - toRemoveIds
                val updatedFps = state.bankSeenFingerprints - toRemoveFps
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveBankSeenQuestions(updated)
                    storage.saveBankSeenFingerprints(updatedFps)
                }
                _uiState.update { it.copy(bankSeenQuestionIds = updated, bankSeenFingerprints = updatedFps) }
            }
            ExamTrack.POLICE_SI -> {
                val updated = state.policeSiSeenQuestionIds - toRemoveIds
                val updatedFps = state.policeSiSeenFingerprints - toRemoveFps
                viewModelScope.launch(Dispatchers.IO) {
                    storage.savePoliceSiSeenQuestions(updated)
                    storage.savePoliceSiSeenFingerprints(updatedFps)
                }
                _uiState.update { it.copy(policeSiSeenQuestionIds = updated, policeSiSeenFingerprints = updatedFps) }
            }
            ExamTrack.CUSTOM_JOBS -> {
                val tid = state.activeCustomJobId
                val updated = state.customJobSeenQuestionIds - toRemoveIds
                val updatedFps = state.customJobSeenFingerprints - toRemoveFps
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveCustomJobSeenQuestions(tid, updated)
                    storage.saveCustomJobSeenFingerprints(tid, updatedFps)
                }
                _uiState.update { it.copy(customJobSeenQuestionIds = updated, customJobSeenFingerprints = updatedFps) }
            }
            ExamTrack.BAR_COUNCIL -> {
                val updated = state.seenQuestionIds - toRemoveIds
                val updatedFps = state.seenFingerprints - toRemoveFps
                storage.saveSeenQuestions(updated)
                storage.saveSeenFingerprints(updatedFps)
                _uiState.update { it.copy(seenQuestionIds = updated, seenFingerprints = updatedFps) }
            }
        }
    }

    fun resetSeenForAct(actId: String) {
        val state = _uiState.value
        val track = when {
            actId in BcsRegistry.allSubjectIds -> ExamTrack.BCS_PRELIM
            actId in BankRegistry.allSubjectIds -> ExamTrack.BANK_JOB
            actId in PoliceSiRegistry.allSubjectIds -> ExamTrack.POLICE_SI
            state.activeCustomJobTrack.subjects.any { it.id == actId } -> ExamTrack.CUSTOM_JOBS
            else -> ExamTrack.BAR_COUNCIL
        }
        resetSeenUnits(setOf(actId), track)
        val unitName = BcsRegistry.findUnitAnywhere(actId, state.customJobTracks)?.let {
            if (state.language.isBangla) it.nameBn else it.shortCode
        } ?: actId
        _uiState.update {
            it.copy(
                statusMessage = if (it.language.isBangla) "$unitName-এর ইতিহাস রিসেট হয়েছে।"
                else "Attempted history reset for $unitName."
            )
        }
    }

    fun resetAllSeen(track: ExamTrack = _uiState.value.activeTrack) {
        when (track) {
            ExamTrack.BCS_PRELIM -> {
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
            }
            ExamTrack.BANK_JOB -> {
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveBankSeenQuestions(emptySet())
                    storage.saveBankSeenFingerprints(emptySet())
                }
                _uiState.update {
                    it.copy(
                        bankSeenQuestionIds = emptySet(),
                        bankSeenFingerprints = emptySet(),
                        statusMessage = if (it.language.isBangla) "ব্যাংক জবের সব সমাধানকৃত প্রশ্ন রিসেট হয়েছে।"
                        else "All Bank Job attempted questions have been reset."
                    )
                }
            }
            ExamTrack.POLICE_SI -> {
                viewModelScope.launch(Dispatchers.IO) {
                    storage.savePoliceSiSeenQuestions(emptySet())
                    storage.savePoliceSiSeenFingerprints(emptySet())
                }
                _uiState.update {
                    it.copy(
                        policeSiSeenQuestionIds = emptySet(),
                        policeSiSeenFingerprints = emptySet(),
                        statusMessage = if (it.language.isBangla) "পুলিশ এসআইয়ের সব সমাধানকৃত প্রশ্ন রিসেট হয়েছে।"
                        else "All Police SI attempted questions have been reset."
                    )
                }
            }
            ExamTrack.CUSTOM_JOBS -> {
                val tid = _uiState.value.activeCustomJobId
                val job = _uiState.value.activeCustomJobTrack
                viewModelScope.launch(Dispatchers.IO) {
                    storage.saveCustomJobSeenQuestions(tid, emptySet())
                    storage.saveCustomJobSeenFingerprints(tid, emptySet())
                }
                _uiState.update {
                    it.copy(
                        customJobSeenQuestionIds = emptySet(),
                        customJobSeenFingerprints = emptySet(),
                        statusMessage = if (it.language.isBangla) "${job.shortBn}-এর সব সমাধানকৃত প্রশ্ন রিসেট হয়েছে।"
                        else "All attempted questions reset for ${job.shortEn}."
                    )
                }
            }
            ExamTrack.BAR_COUNCIL -> {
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
                val customTrack = if (track == ExamTrack.CUSTOM_JOBS) _uiState.value.activeCustomJobTrack else null
                val trimmed = raw.trim()
                val parsed = if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
                    storage.parseQuestionsJson(trimmed, markCustom = true, defaultTrack = track, customTrack = customTrack)
                } else {
                    storage.parseQuestionsCsv(trimmed, defaultTrack = track, customTrack = customTrack)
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
                val bankIncoming = parsed.filter { it.track == ExamTrack.BANK_JOB }
                val policeIncoming = parsed.filter { it.track == ExamTrack.POLICE_SI }
                val customIncoming = parsed.filter { it.track == ExamTrack.CUSTOM_JOBS }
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
                if (bankIncoming.isNotEmpty()) {
                    val fresh = QuestionDeduplicator.filterUnique(
                        bankIncoming,
                        _uiState.value.bankQuestions,
                        emptySet()
                    )
                    persistBankQuestions(fresh, announce = true)
                }
                if (policeIncoming.isNotEmpty()) {
                    val fresh = QuestionDeduplicator.filterUnique(
                        policeIncoming,
                        _uiState.value.policeSiQuestions,
                        emptySet()
                    )
                    persistPoliceSiQuestions(fresh, announce = true)
                }
                if (customIncoming.isNotEmpty()) {
                    val fresh = QuestionDeduplicator.filterUnique(
                        customIncoming,
                        _uiState.value.customJobQuestions,
                        emptySet()
                    )
                    persistCustomJobQuestions(_uiState.value.activeCustomJobId, fresh, announce = true)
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

    private suspend fun persistBankQuestions(newQuestions: List<McqQuestion>, announce: Boolean) {
        val state = _uiState.value
        val existingCustom = state.bankQuestions.filter { it.isCustom }
        val mergedCustom = mergeUniqueById(existingCustom, newQuestions)
        withContext(Dispatchers.IO) { storage.saveBankQuestions(mergedCustom) }
        val allMerged = mergeUniqueById(BankQuestionBank.builtInQuestions, mergedCustom)
        _uiState.update {
            it.copy(
                bankQuestions = allMerged,
                statusMessage = if (announce) {
                    if (it.language.isBangla) "${newQuestions.size}টি নতুন ব্যাংক জব প্রশ্ন যুক্ত হয়েছে!"
                    else "Imported ${newQuestions.size} unique Bank Job questions!"
                } else it.statusMessage
            )
        }
    }

    private suspend fun persistPoliceSiQuestions(newQuestions: List<McqQuestion>, announce: Boolean) {
        val state = _uiState.value
        val existingCustom = state.policeSiQuestions.filter { it.isCustom }
        val mergedCustom = mergeUniqueById(existingCustom, newQuestions)
        withContext(Dispatchers.IO) { storage.savePoliceSiQuestions(mergedCustom) }
        val allMerged = mergeUniqueById(PoliceSiQuestionBank.starterQuestions, mergedCustom)
        _uiState.update {
            it.copy(
                policeSiQuestions = allMerged,
                statusMessage = if (announce) {
                    if (it.language.isBangla) "${newQuestions.size}টি নতুন পুলিশ এসআই প্রশ্ন যুক্ত হয়েছে!"
                    else "Imported ${newQuestions.size} unique Police SI questions!"
                } else it.statusMessage
            )
        }
    }

    private suspend fun persistCustomJobQuestions(trackId: String, newQuestions: List<McqQuestion>, announce: Boolean) {
        val state = _uiState.value
        val merged = mergeUniqueById(state.customJobQuestions, newQuestions)
        withContext(Dispatchers.IO) { storage.saveCustomJobQuestions(trackId, merged) }
        _uiState.update {
            it.copy(
                customJobQuestions = merged,
                statusMessage = if (announce) {
                    if (it.language.isBangla) "${newQuestions.size}টি নতুন প্রশ্ন যুক্ত হয়েছে!"
                    else "Imported ${newQuestions.size} unique questions!"
                } else it.statusMessage
            )
        }
    }

    // ---- PDF Import, Smart Extractor & Bare Act / Bank / SI / Custom Job AI Generator ----

    fun setPdfTargetTrack(track: ExamTrack) {
        val safeTrack = if (track == ExamTrack.BCS_PRELIM) ExamTrack.BAR_COUNCIL else track
        val defaultUnit = when (safeTrack) {
            ExamTrack.BANK_JOB -> "bank_gk"
            ExamTrack.POLICE_SI -> "psi_law"
            ExamTrack.CUSTOM_JOBS -> _uiState.value.activeCustomJobTrack.subjects.firstOrNull()?.id ?: "general"
            else -> "cpc_1908"
        }
        _uiState.update { state ->
            state.copy(
                pdfTargetTrack = safeTrack,
                pdfTargetActId = defaultUnit,
                pdfDrafts = state.pdfDrafts.map { it.copy(actId = defaultUnit) }
            )
        }
    }

    fun setPdfTargetBankCategory(categoryId: String) {
        _uiState.update { it.copy(pdfTargetBankCategory = categoryId) }
    }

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
        val isBank = state.pdfTargetTrack == ExamTrack.BANK_JOB
        val sourceText = state.bareActPasteText.ifBlank { state.pdfRawText }.trim()
        if (sourceText.length < 25) {
            _uiState.update {
                it.copy(
                    aiErrorMessage = if (it.language.isBangla) {
                        if (isBank) "প্রথমে একটি ব্যাংক জব PDF আপলোড করুন অথবা টেক্সট পেস্ট করুন।"
                        else "প্রথমে একটি Bare Act PDF আপলোড করুন অথবা অন্তত একটি ধারার টেক্সট পেস্ট করুন।"
                    } else {
                        if (isBank) "Please upload a Bank Job PDF or paste question/study text first."
                        else "Please upload a Bare Act PDF or paste at least a short section text first."
                    }
                )
            }
            return
        }
        val targetTrack = state.pdfTargetTrack
        val unitName = BcsRegistry.findUnitAnywhere(state.pdfTargetActId, state.customJobTracks)?.let {
            if (state.language.isBangla) it.nameBn else it.shortCode
        } ?: state.pdfTargetActId
        val loadingMsg = if (state.language.isBangla) {
            "$unitName টেক্সট থেকে ${state.bareActAiCount}টি নতুন MCQ তৈরি হচ্ছে..."
        } else {
            "Generating ${state.bareActAiCount} MCQs from $unitName text..."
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
                state.questionsForTrack(targetTrack),
                state.seenIdsForTrack(targetTrack),
                setOf(state.pdfTargetActId)
            )
            val customJob = if (targetTrack == ExamTrack.CUSTOM_JOBS) state.activeCustomJobTrack else null
            when (val res = GeminiMcqGenerator.generateFromBareActText(
                apiKey = state.geminiApiKey,
                targetActId = state.pdfTargetActId,
                bareActExcerpt = sourceText,
                count = state.bareActAiCount,
                difficulty = state.bareActAiDifficulty,
                avoidSummaries = avoidSummaries,
                track = targetTrack,
                bankCategory = if (isBank) state.pdfTargetBankCategory else "",
                customTrack = customJob,
                model = state.geminiModel,
                onModelSwitch = { msg ->
                    _uiState.update { it.copy(aiLoadingText = msg) }
                }
            )) {
                is AiGenResult.Success -> {
                    val freshState = _uiState.value
                    val uniqueNew = QuestionDeduplicator.filterUnique(
                        candidates = res.questions,
                        existingQuestions = freshState.questionsForTrack(targetTrack),
                        seenFingerprints = freshState.seenFpsForTrack(targetTrack)
                    )
                    when (targetTrack) {
                        ExamTrack.BANK_JOB -> persistBankQuestions(uniqueNew, announce = false)
                        ExamTrack.POLICE_SI -> persistPoliceSiQuestions(uniqueNew, announce = false)
                        ExamTrack.CUSTOM_JOBS -> persistCustomJobQuestions(freshState.activeCustomJobId, uniqueNew, announce = false)
                        else -> persistCustomQuestions(uniqueNew, announce = false)
                    }
                    _uiState.update {
                        it.copy(
                            aiGenerating = false,
                            aiLoadingText = "",
                            statusMessage = if (it.language.isBangla) {
                                "PDF থেকে ${uniqueNew.size}টি নতুন অনন্য MCQ সংরক্ষিত হয়েছে!"
                            } else {
                                "Saved ${uniqueNew.size} unique MCQs generated from your PDF text!"
                            }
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
        val state = _uiState.value
        val selected = state.pdfDrafts.filter { it.selected }
        if (selected.isEmpty()) return
        val targetTrack = state.pdfTargetTrack
        val isBank = targetTrack == ExamTrack.BANK_JOB
        val converted = selected.map { d ->
            val actId = when (targetTrack) {
                ExamTrack.BANK_JOB -> if (d.actId in BankRegistry.allSubjectIds) d.actId else BankRegistry.classifySubject(d.topicEn, d.questionText)
                ExamTrack.POLICE_SI -> if (d.actId in PoliceSiRegistry.allSubjectIds) d.actId else PoliceSiRegistry.classifySubject(d.topicEn, d.questionText)
                ExamTrack.CUSTOM_JOBS -> {
                    val valid = state.activeCustomJobTrack.subjects.map { it.id }.toSet()
                    if (d.actId in valid) d.actId else state.activeCustomJobTrack.subjects.firstOrNull()?.id ?: "general"
                }
                else -> d.actId
            }
            McqQuestion(
                id = d.id,
                actId = actId,
                topicEn = d.topicEn.ifBlank { "PDF Imported" },
                topicBn = d.topicEn.ifBlank { "PDF ইমপোর্ট" },
                questionEn = d.questionText,
                questionBn = d.questionText,
                optionsEn = d.options,
                optionsBn = d.options,
                correctIndex = d.correctIndex.coerceIn(0, 3),
                reference = d.reference.ifBlank { "PDF Import" },
                explanationEn = d.explanation.takeUnless { isBoilerplateExplanation(it) }.orEmpty(),
                explanationBn = d.explanation.takeUnless { isBoilerplateExplanation(it) }.orEmpty(),
                isCustom = true,
                track = targetTrack,
                bankCategory = if (isBank) state.pdfTargetBankCategory else "",
                examTag = when (targetTrack) {
                    ExamTrack.BANK_JOB -> "PDF Import"
                    ExamTrack.POLICE_SI -> "Police SI"
                    ExamTrack.CUSTOM_JOBS -> state.activeCustomJobTrack.shortEn
                    else -> ""
                }
            )
        }
        when (targetTrack) {
            ExamTrack.BANK_JOB -> viewModelScope.launch {
                val unique = QuestionDeduplicator.filterUnique(converted, state.bankQuestions, emptySet())
                persistBankQuestions(unique, announce = true)
            }
            ExamTrack.POLICE_SI -> viewModelScope.launch {
                val unique = QuestionDeduplicator.filterUnique(converted, state.policeSiQuestions, emptySet())
                persistPoliceSiQuestions(unique, announce = true)
            }
            ExamTrack.CUSTOM_JOBS -> viewModelScope.launch {
                val unique = QuestionDeduplicator.filterUnique(converted, state.customJobQuestions, emptySet())
                persistCustomJobQuestions(state.activeCustomJobId, unique, announce = true)
            }
            else -> addCustomQuestions(converted)
        }
        _uiState.update { it.copy(pdfDrafts = it.pdfDrafts.filterNot { d -> d.selected }) }
    }

    // ---- BD Law AI (বাংলাদেশ আইন সহায়ক) ----

    fun openLawAi() {
        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.LAW_AI,
                lawAiError = null,
                lawAiMissingKey = false
            )
        }
    }

    fun setLawAiSearchQuery(query: String) {
        _uiState.update { it.copy(lawAiSearchQuery = query) }
    }

    fun setLawAiFilter(filter: LawAiFilter) {
        _uiState.update { it.copy(lawAiFilter = filter) }
    }

    fun clearLawAiError() {
        _uiState.update { it.copy(lawAiError = null, lawAiMissingKey = false) }
    }

    fun notifyMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun askLawAi(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty() || _uiState.value.lawAiLoading) return
        val isBnQuery = query.containsBanglaScript()
        val apiKey = _uiState.value.geminiApiKey
        val model = _uiState.value.geminiModel

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lawAiLoading = true,
                    lawAiError = null,
                    lawAiMissingKey = false,
                    lawAiFilter = LawAiFilter.ALL,
                    lawAiStatusText = if (isBnQuery) {
                        "বাংলাদেশের আইন ও মামলার নজির খোঁজা হচ্ছে..."
                    } else {
                        "Searching Bangladesh laws & case precedents..."
                    }
                )
            }
            val result = LawAiService.askLegalQuestion(
                apiKey = apiKey,
                selectedModel = model,
                query = query,
                onStatusUpdate = { status ->
                    _uiState.update { it.copy(lawAiStatusText = status) }
                }
            )
            when (result) {
                is LawAiResult.Success -> {
                    val entry = LawAiEntry(
                        id = "law_${UUID.randomUUID().toString().take(10)}",
                        query = query,
                        timestampMillis = System.currentTimeMillis(),
                        isBangla = isBnQuery,
                        answer = result.answer
                    )
                    val updated = listOf(entry) + _uiState.value.lawAiEntries
                    withContext(Dispatchers.IO) {
                        storage.saveLawAiHistory(updated)
                        storage.saveJourneyLawAiDone(true)
                    }
                    _uiState.update {
                        it.copy(
                            journeyLawAiDone = true,
                            lawAiEntries = updated,
                            lawAiLoading = false,
                            lawAiStatusText = "",
                            lawAiError = null
                        )
                    }
                }
                is LawAiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            lawAiLoading = false,
                            lawAiStatusText = "",
                            lawAiError = result.message,
                            lawAiMissingKey = result.isMissingKey
                        )
                    }
                }
            }
        }
    }

    fun translateLawAiEntry(entryId: String) {
        val current = _uiState.value.lawAiEntries.firstOrNull { it.id == entryId } ?: return
        // If already translated once, toggle instantly offline!
        if (current.translatedAnswer != null) {
            val toggled = _uiState.value.lawAiEntries.map {
                if (it.id == entryId) it.copy(showingTranslated = !it.showingTranslated) else it
            }
            viewModelScope.launch(Dispatchers.IO) { storage.saveLawAiHistory(toggled) }
            _uiState.update { it.copy(lawAiEntries = toggled) }
            return
        }
        if (entryId in _uiState.value.lawAiTranslatingIds) return
        val apiKey = _uiState.value.geminiApiKey
        val model = _uiState.value.geminiModel
        val targetBangla = !current.answer.isBangla

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lawAiTranslatingIds = it.lawAiTranslatingIds + entryId,
                    lawAiError = null
                )
            }
            val result = LawAiService.translateAnswer(
                apiKey = apiKey,
                selectedModel = model,
                source = current.answer,
                targetBangla = targetBangla
            )
            when (result) {
                is LawAiResult.Success -> {
                    val updated = _uiState.value.lawAiEntries.map {
                        if (it.id == entryId) {
                            it.copy(
                                translatedAnswer = result.answer,
                                showingTranslated = true
                            )
                        } else it
                    }
                    withContext(Dispatchers.IO) { storage.saveLawAiHistory(updated) }
                    _uiState.update {
                        it.copy(
                            lawAiEntries = updated,
                            lawAiTranslatingIds = it.lawAiTranslatingIds - entryId
                        )
                    }
                }
                is LawAiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            lawAiTranslatingIds = it.lawAiTranslatingIds - entryId,
                            lawAiError = result.message,
                            lawAiMissingKey = result.isMissingKey
                        )
                    }
                }
            }
        }
    }

    fun toggleLawAiBookmark(entryId: String) {
        val isBn = _uiState.value.language.isBangla
        var nowBookmarked = false
        val updated = _uiState.value.lawAiEntries.map {
            if (it.id == entryId) {
                nowBookmarked = !it.isBookmarked
                it.copy(isBookmarked = nowBookmarked)
            } else it
        }
        viewModelScope.launch(Dispatchers.IO) { storage.saveLawAiHistory(updated) }
        _uiState.update {
            it.copy(
                lawAiEntries = updated,
                statusMessage = if (nowBookmarked) {
                    if (isBn) "বুকমার্কে সংরক্ষিত হয়েছে (অফলাইনে পড়া যাবে)" else "Saved to offline bookmarks!"
                } else {
                    if (isBn) "বুকমার্ক থেকে সরানো হয়েছে" else "Removed from bookmarks."
                }
            )
        }
    }

    fun deleteLawAiEntry(entryId: String) {
        val updated = _uiState.value.lawAiEntries.filterNot { it.id == entryId }
        viewModelScope.launch(Dispatchers.IO) { storage.saveLawAiHistory(updated) }
        _uiState.update { it.copy(lawAiEntries = updated) }
    }

    fun clearLawAiHistory(bookmarksOnly: Boolean = false) {
        val updated = if (bookmarksOnly) {
            _uiState.value.lawAiEntries.filterNot { it.isBookmarked }
        } else {
            _uiState.value.lawAiEntries.filter { it.isBookmarked }
        }
        viewModelScope.launch(Dispatchers.IO) { storage.saveLawAiHistory(updated) }
        _uiState.update {
            it.copy(
                lawAiEntries = updated,
                statusMessage = if (bookmarksOnly) {
                    if (it.language.isBangla) "সব বুকমার্ক মুছে ফেলা হয়েছে" else "Cleared all bookmarks."
                } else {
                    if (it.language.isBangla) "অ-বুকমার্ক করা ইতিহাস মুছে ফেলা হয়েছে" else "Cleared non-bookmarked history."
                }
            )
        }
    }

    fun turnLawAiEntryIntoMcqs(entryId: String) {
        val entry = _uiState.value.lawAiEntries.firstOrNull { it.id == entryId } ?: return
        if (entryId in _uiState.value.lawAiGeneratingMcqIds) return
        val state = _uiState.value
        val isBn = state.language.isBangla

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    lawAiGeneratingMcqIds = it.lawAiGeneratingMcqIds + entryId,
                    lawAiError = null,
                    lawAiMissingKey = false
                )
            }
            val result = LawAiService.generateFiveBarCouncilMcqs(
                apiKey = state.geminiApiKey,
                selectedModel = state.geminiModel,
                topicQuery = entry.query,
                answerContext = entry.activeAnswer,
                language = if (entry.isBangla) AppLanguage.BN else AppLanguage.EN,
                existingQuestions = state.allQuestions
            )
            when (result) {
                is AiGenResult.Success -> {
                    val unique = QuestionDeduplicator.filterUnique(
                        candidates = result.questions,
                        existingQuestions = _uiState.value.allQuestions,
                        seenFingerprints = emptySet()
                    )
                    if (unique.isNotEmpty()) {
                        persistCustomQuestions(unique, announce = false)
                    }
                    val updatedEntries = _uiState.value.lawAiEntries.map {
                        if (it.id == entryId) it.copy(generatedMcqsCount = it.generatedMcqsCount + unique.size) else it
                    }
                    withContext(Dispatchers.IO) { storage.saveLawAiHistory(updatedEntries) }
                    _uiState.update {
                        it.copy(
                            lawAiEntries = updatedEntries,
                            lawAiGeneratingMcqIds = it.lawAiGeneratingMcqIds - entryId,
                            statusMessage = if (unique.isNotEmpty()) {
                                if (isBn) "${unique.size}টি নতুন MCQ বার কাউন্সিল প্রশ্নব্যাংকে যুক্ত হয়েছে!"
                                else "Added ${unique.size} non-repeating MCQs to Bar Council bank!"
                            } else {
                                if (isBn) "কোনো নতুন ইউনিক MCQ পাওয়া যায়নি।" else "Generated MCQs already exist in your bank."
                            }
                        )
                    }
                }
                is AiGenResult.Error -> {
                    _uiState.update {
                        it.copy(
                            lawAiGeneratingMcqIds = it.lawAiGeneratingMcqIds - entryId,
                            lawAiError = result.message,
                            lawAiMissingKey = result.isMissingKey
                        )
                    }
                }
            }
        }
    }

    // ---- Daily GK & News (দৈনিক সাম্প্রতিক GK) ----

    fun openDailyGk() {
        _uiState.update {
            it.copy(
                activeScreen = ActiveScreen.DAILY_GK,
                dailyGkError = null
            )
        }
        val today = _uiState.value.todayGkArchive
        if (today == null && !_uiState.value.dailyGkLoading) {
            refreshDailyGk(manual = false)
        }
    }

    fun setDailyGkTab(tab: DailyGkTab) {
        _uiState.update { it.copy(dailyGkTab = tab) }
    }

    fun setDailyGkCategory(category: DailyGkCategory) {
        _uiState.update { it.copy(dailyGkCategory = category) }
    }

    fun setDailyGkSearchQuery(query: String) {
        _uiState.update { it.copy(dailyGkSearchQuery = query) }
    }

    fun selectDailyGkArchiveDate(dateKey: String?) {
        _uiState.update { it.copy(dailyGkSelectedArchiveDate = dateKey) }
    }

    fun clearDailyGkError() {
        _uiState.update { it.copy(dailyGkError = null) }
    }

    fun refreshDailyGk(manual: Boolean = true) {
        if (_uiState.value.dailyGkLoading) return
        val cfg = _uiState.value.aiProviderConfig
        val dateKey = DailyGkService.todayDateKey()
        val isBn = _uiState.value.language.isBangla

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    dailyGkLoading = true,
                    dailyGkError = null,
                    dailyGkStatusText = if (isBn) {
                        "বাংলাদেশি সংবাদপত্র থেকে সর্বশেষ খবর আনা হচ্ছে..."
                    } else {
                        "Fetching headlines from Bangladeshi news portals..."
                    }
                )
            }
            when (val res = DailyGkService.fetchAndCurateTodayGk(
                config = cfg,
                existingDateKey = dateKey,
                onStatusUpdate = { status ->
                    _uiState.update { it.copy(dailyGkStatusText = status) }
                }
            )) {
                is DailyGkFetchResult.Success -> {
                    val currentArchives = _uiState.value.dailyGkArchives
                    val prevDay = currentArchives.firstOrNull { it.dateKey == dateKey }
                    // Preserve any bookmarks the user already saved for today's headlines
                    val prevBookmarkedUrls = prevDay?.articles
                        ?.filter { it.isBookmarked && it.sourceUrl.isNotBlank() }
                        ?.map { it.sourceUrl }
                        ?.toSet().orEmpty()
                    val prevBookmarkedTitles = prevDay?.articles
                        ?.filter { it.isBookmarked }
                        ?.map { it.headlineBn.trim().lowercase() }
                        ?.toSet().orEmpty()

                    val mergedArticles = res.archive.articles.map { a ->
                        val wasSaved = (a.sourceUrl.isNotBlank() && a.sourceUrl in prevBookmarkedUrls) ||
                            a.headlineBn.trim().lowercase() in prevBookmarkedTitles
                        if (wasSaved) a.copy(isBookmarked = true) else a
                    }
                    val finalDay = res.archive.copy(
                        articles = mergedArticles,
                        quizAddedToBank = if (res.archive.quizQuestions.isEmpty()) {
                            prevDay?.quizAddedToBank ?: false
                        } else false
                    )
                    val updatedList = (listOf(finalDay) + currentArchives.filterNot { it.dateKey == dateKey })
                        .sortedByDescending { it.dateKey }
                    withContext(Dispatchers.IO) { storage.saveDailyGkArchive(updatedList) }

                    _uiState.update {
                        it.copy(
                            dailyGkArchives = updatedList,
                            dailyGkLoading = false,
                            dailyGkStatusText = "",
                            dailyGkMissingKeyHint = res.missingAiKey || !finalDay.aiCurated,
                            dailyGkError = if (manual) res.aiFallbackWarning else null,
                            statusMessage = if (manual) {
                                if (finalDay.aiCurated) {
                                    if (isBn) "আজকের ${finalDay.articles.size}টি GK ও ${finalDay.quizQuestions.size}টি কুইজ আপডেট হয়েছে!"
                                    else "Updated ${finalDay.articles.size} GK cards & ${finalDay.quizQuestions.size} quiz MCQs!"
                                } else {
                                    if (isBn) "${finalDay.articles.size}টি সংবাদ শিরোনাম আনা হয়েছে।"
                                    else "Loaded ${finalDay.articles.size} news headlines."
                                }
                            } else it.statusMessage
                        )
                    }
                }
                is DailyGkFetchResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            dailyGkLoading = false,
                            dailyGkStatusText = "",
                            dailyGkError = if (manual) res.message else null
                        )
                    }
                }
            }
        }
    }

    fun toggleDailyGkBookmark(dateKey: String, articleId: String) {
        val updated = _uiState.value.dailyGkArchives.map { day ->
            if (day.dateKey != dateKey) day
            else day.copy(
                articles = day.articles.map { a ->
                    if (a.id == articleId) a.copy(isBookmarked = !a.isBookmarked) else a
                }
            )
        }
        _uiState.update { it.copy(dailyGkArchives = updated) }
        viewModelScope.launch(Dispatchers.IO) { storage.saveDailyGkArchive(updated) }
    }

    fun startDailyGkQuiz(dateKey: String) {
        val day = _uiState.value.dailyGkArchives.firstOrNull { it.dateKey == dateKey } ?: return
        if (day.quizQuestions.isEmpty()) {
            val isBn = _uiState.value.language.isBangla
            notifyMessage(
                if (isBn) "এই তারিখের কোনো কুইজ নেই।" else "No quiz available for this date."
            )
            return
        }
        val mcqs = day.quizQuestions.map { it.toMcqQuestion(ExamTrack.BCS_PRELIM) }
        val instances = mcqs.map { q ->
            val order = q.optionsEn.indices.toList().shuffled()
            ExamQuestionInstance(question = q, optionOrder = order)
        }
        val mins = (mcqs.size * 1).coerceIn(5, 20)
        val cfg = ExamConfig(
            track = ExamTrack.BCS_PRELIM,
            mode = ExamMode.MULTI_ACT,
            selectedActIds = setOf("bcs_bd_affairs", "bcs_intl_affairs"),
            questionCount = mcqs.size,
            timerMinutes = mins,
            noTimer = false,
            negativeMarking = true,
            negativePenalty = 0.25
        )
        val session = ActiveExamSession(
            sessionId = UUID.randomUUID().toString(),
            titleEn = "Daily GK Quiz ($dateKey)",
            titleBn = "দৈনিক GK কুইজ ($dateKey)",
            config = cfg,
            questions = instances,
            currentIndex = 0,
            remainingSeconds = mins * 60,
            elapsedSeconds = 0
        )
        _uiState.update {
            it.copy(
                activeSession = session,
                activeScreen = ActiveScreen.EXAM_RUN,
                showSubmitConfirm = false,
                showNavigator = false
            )
        }
        startTimer(noTimer = false)
    }

    fun addDailyGkQuizToBanks(dateKey: String) {
        val state = _uiState.value
        val isBn = state.language.isBangla
        val day = state.dailyGkArchives.firstOrNull { it.dateKey == dateKey } ?: return
        if (day.quizQuestions.isEmpty()) return

        viewModelScope.launch {
            val bcsConverted = day.quizQuestions.map { it.toMcqQuestion(ExamTrack.BCS_PRELIM) }
            val bankConverted = day.quizQuestions.map { it.toMcqQuestion(ExamTrack.BANK_JOB) }

            val uniqueBcs = QuestionDeduplicator.filterUnique(
                candidates = bcsConverted,
                existingQuestions = state.bcsQuestions,
                seenFingerprints = emptySet()
            )
            val uniqueBank = QuestionDeduplicator.filterUnique(
                candidates = bankConverted,
                existingQuestions = state.bankQuestions,
                seenFingerprints = emptySet()
            )

            if (uniqueBcs.isNotEmpty()) {
                val existingBcsCustom = state.bcsQuestions.filter { it.isCustom }
                val mergedBcsCustom = mergeUniqueById(existingBcsCustom, uniqueBcs)
                withContext(Dispatchers.IO) { storage.saveBcsQuestions(mergedBcsCustom) }
                val mergedAllBcs = mergeUniqueById(BcsSeedQuestions.questions, mergedBcsCustom)
                _uiState.update { it.copy(bcsQuestions = mergedAllBcs) }
            }
            if (uniqueBank.isNotEmpty()) {
                persistBankQuestions(uniqueBank, announce = false)
            }

            val updatedArchives = _uiState.value.dailyGkArchives.map {
                if (it.dateKey == dateKey) it.copy(quizAddedToBank = true) else it
            }
            withContext(Dispatchers.IO) { storage.saveDailyGkArchive(updatedArchives) }

            _uiState.update {
                it.copy(
                    dailyGkArchives = updatedArchives,
                    statusMessage = if (uniqueBcs.isNotEmpty() || uniqueBank.isNotEmpty()) {
                        if (isBn) {
                            "BCS-এ ${uniqueBcs.size}টি ও Bank প্রশ্নব্যাংকে ${uniqueBank.size}টি নতুন GK MCQ যুক্ত হয়েছে!"
                        } else {
                            "Added ${uniqueBcs.size} to BCS & ${uniqueBank.size} to Bank Question Bank!"
                        }
                    } else {
                        if (isBn) {
                            "এই কুইজের সব প্রশ্ন ইতিমধ্যেই BCS/Bank প্রশ্নব্যাংকে রয়েছে।"
                        } else {
                            "All questions from this quiz are already in your BCS/Bank banks."
                        }
                    }
                )
            }
        }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
