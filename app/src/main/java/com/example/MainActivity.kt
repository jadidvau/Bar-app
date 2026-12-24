package com.example

import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.stringsFor
import com.example.model.ActiveScreen
import com.example.model.AppTab
import com.example.model.PerformanceMode
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.AppTopBar
import com.example.ui.components.BrandedSplashOverlay
import com.example.ui.components.FloatingGlassBottomDock
import com.example.ui.components.LocalPerformanceMode
import com.example.ui.screens.AboutSettingsScreen
import com.example.ui.screens.ExamResultScreen
import com.example.ui.screens.ExamRunScreen
import com.example.ui.screens.ExamsConfigScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LawAiScreen
import com.example.ui.screens.MoreJobsHubScreen
import com.example.ui.screens.PdfImportScreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.example.data.AppUpdateInfo
import com.example.ui.components.GlassCard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.LocalTrackPalette
import com.example.ui.theme.BarCouncilTheme
import com.example.viewmodel.PrepViewModel
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private var currentPerfMode: PerformanceMode = PerformanceMode.AUTO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val maxHz = applyAdaptiveRefreshRate(currentPerfMode)
        setContent {
            val viewModel: PrepViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(maxHz) {
                if (maxHz > 0) viewModel.setDetectedRefreshRate(maxHz)
            }

            LaunchedEffect(state.performanceMode) {
                currentPerfMode = state.performanceMode
                val detected = applyAdaptiveRefreshRate(state.performanceMode)
                if (detected > 0) viewModel.setDetectedRefreshRate(detected)
            }

            // Lightweight live frame-rate delta probe (runs briefly on launch)
            LaunchedEffect(Unit) {
                runCatching {
                    val deltas = mutableListOf<Long>()
                    var prev = 0L
                    repeat(20) {
                        withFrameNanos { now ->
                            if (prev > 0L) {
                                val dt = now - prev
                                if (dt in 3_000_000L..40_000_000L) deltas.add(dt)
                            }
                            prev = now
                        }
                    }
                    if (deltas.size >= 5) {
                        val medianNs = deltas.sorted()[deltas.size / 2]
                        val hz = (1_000_000_000.0 / medianNs).roundToInt()
                        viewModel.setDetectedRefreshRate(hz)
                    }
                }
            }

            BarCouncilApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        applyAdaptiveRefreshRate(currentPerfMode)
    }

    /**
     * Automatically selects the highest supported Display.Mode refresh rate (e.g., 144Hz / 120Hz / 90Hz)
     * matching the current display resolution when in Auto or Ultra Smooth mode, or yields to the OS
     * in Battery Saver mode. Wrapped safely so it degrades cleanly across all Android versions.
     */
    private fun applyAdaptiveRefreshRate(mode: PerformanceMode): Int {
        return try {
            val dm = getSystemService(DisplayManager::class.java)
            val activeDisplay: Display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return 60
            val currentMode = activeDisplay.mode
            val supportedModes = activeDisplay.supportedModes
            val sameResModes = supportedModes.filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }.ifEmpty { supportedModes.toList() }

            val bestMode = sameResModes.maxByOrNull { it.refreshRate } ?: currentMode
            val maxHz = bestMode.refreshRate.roundToInt().coerceIn(30, 240)

            val params = window.attributes
            val targetModeId = if (mode == PerformanceMode.BATTERY_SAVER) 0 else bestMode.modeId
            if (params.preferredDisplayModeId != targetModeId) {
                params.preferredDisplayModeId = targetModeId
                window.attributes = params
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && mode != PerformanceMode.BATTERY_SAVER) {
                // Reinforce highest refresh rate smoothly on Android 11+
                val lp = window.attributes
                lp.preferredRefreshRate = bestMode.refreshRate
                window.attributes = lp
            }
            maxHz
        } catch (_: Throwable) {
            60
        }
    }
}

@Composable
fun BarCouncilApp(viewModel: PrepViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    CompositionLocalProvider(LocalPerformanceMode provides state.performanceMode) {
    BarCouncilTheme(
        darkTheme = state.darkMode,
        isBangla = state.language.isBangla,
        activeTrack = state.activeTrack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = state.activeScreen,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "activeScreenTransition"
            ) { screen ->
                when (screen) {
                    ActiveScreen.EXAM_RUN -> {
                        val session = state.activeSession
                        if (session != null) {
                            ExamRunScreen(
                                session = session,
                                strings = strings,
                                showNavigator = state.showNavigator,
                                showSubmitConfirm = state.showSubmitConfirm,
                                onLockOption = viewModel::lockOption,
                                onPrev = viewModel::prevQuestion,
                                onNext = viewModel::nextQuestion,
                                onJumpTo = viewModel::goToQuestion,
                                onToggleNavigator = viewModel::setShowNavigator,
                                onToggleSubmitConfirm = viewModel::setShowSubmitConfirm,
                                onConfirmSubmit = viewModel::submitExam
                            )
                        } else {
                            LaunchedEffect(Unit) { viewModel.navigateBackToTabs() }
                        }
                    }

                    ActiveScreen.EXAM_RESULT -> {
                        val result = state.activeResult
                        if (result != null) {
                            ExamResultScreen(
                                attempt = result,
                                filter = state.resultFilter,
                                darkMode = state.darkMode,
                                strings = strings,
                                explainingIds = state.explainingQuestionIds,
                                explainAllInProgress = state.explainAllInProgress,
                                explainProgressDone = state.explainProgressDone,
                                explainProgressTotal = state.explainProgressTotal,
                                onGenerateExplanation = viewModel::generateExplanationForRecord,
                                onExplainAllMissing = { viewModel.explainAllMissingInAttempt(result) },
                                onSelectFilter = viewModel::setResultFilter,
                                onRetakeWrong = { viewModel.retakeWrongQuestions(result) },
                                onBack = viewModel::navigateBackToTabs
                            )
                        } else {
                            LaunchedEffect(Unit) { viewModel.navigateBackToTabs() }
                        }
                    }

                    ActiveScreen.MORE_JOBS -> {
                        MoreJobsHubScreen(
                            state = state,
                            statsForTrack = viewModel::customJobStats,
                            onSelectTrack = viewModel::selectCustomJobTrack,
                            onCreateTrack = viewModel::createCustomJobTrack,
                            onDeleteTrack = viewModel::deleteCustomJobTrack,
                            onBack = viewModel::navigateBackToTabs
                        )
                    }

                    ActiveScreen.LAW_AI -> {
                        LawAiScreen(
                            state = state,
                            strings = strings,
                            onAskQuery = viewModel::askLawAi,
                            onTranslateEntry = viewModel::translateLawAiEntry,
                            onToggleBookmark = viewModel::toggleLawAiBookmark,
                            onTurnIntoMcqs = viewModel::turnLawAiEntryIntoMcqs,
                            onDeleteEntry = viewModel::deleteLawAiEntry,
                            onClearHistory = viewModel::clearLawAiHistory,
                            onSetSearchQuery = viewModel::setLawAiSearchQuery,
                            onSetFilter = viewModel::setLawAiFilter,
                            onOpenSettingsForKey = viewModel::openSettingsForApiKey,
                            onClearError = viewModel::clearLawAiError,
                            onNotify = viewModel::notifyMessage,
                            onBack = viewModel::navigateBackToTabs
                        )
                    }

                    ActiveScreen.TABS -> {
                        AmbientTrackBackground {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Scaffold(
                                    modifier = Modifier.fillMaxSize(),
                                    containerColor = Color.Transparent,
                                    snackbarHost = {
                                        SnackbarHost(
                                            hostState = snackbarHostState,
                                            modifier = Modifier.padding(bottom = 86.dp)
                                        )
                                    },
                                    topBar = {
                                        AppTopBar(
                                            strings = strings,
                                            language = state.language,
                                            darkMode = state.darkMode,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onToggleDarkMode = viewModel::toggleDarkMode
                                        )
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(top = innerPadding.calculateTopPadding())
                                    ) {
                                        AnimatedContent(
                                            targetState = state.currentTab,
                                            transitionSpec = {
                                                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                                            },
                                            label = "tabTransition"
                                        ) { tab ->
                                            when (tab) {
                                                AppTab.HOME -> HomeScreen(
                                                    state = state,
                                                    strings = strings,
                                                    onSelectTrack = viewModel::selectTrack,
                                                    onOpenMoreJobs = viewModel::openMoreJobsHub,
                                                    onStartFullMock = viewModel::quickStartFullMock,
                                                    onOpenExamsTab = { viewModel.selectTab(AppTab.EXAMS) },
                                                    onOpenPdfTab = { viewModel.selectTab(AppTab.PDF_IMPORT) },
                                                    onSyncCloud = { viewModel.syncBcsCloudBank(silentIfOffline = false) },
                                                    onSetAutoAddCount = viewModel::setAutoAddCount,
                                                    onSetAutoAddTarget = viewModel::setAutoAddTargetId,
                                                    onSetAutoAddBankCategory = viewModel::setAutoAddBankCategory,
                                                    onSetAutoAddDifficulty = viewModel::setAutoAddDifficulty,
                                                    onAutoAddQuestions = { viewModel.autoFindAndAddQuestions() },
                                                    onOpenSettingsForKey = viewModel::openSettingsForApiKey,
                                                    onClearAiError = viewModel::clearAiError,
                                                    onOpenLawAi = viewModel::openLawAi,
                                                    onSelectAct = viewModel::quickOpenActExam
                                                )

                                                AppTab.EXAMS -> ExamsConfigScreen(
                                                    state = state,
                                                    strings = strings,
                                                    onSelectTrack = viewModel::selectTrack,
                                                    onOpenMoreJobs = viewModel::openMoreJobsHub,
                                                    onUpdateConfig = viewModel::updateExamConfig,
                                                    onStartExam = { viewModel.tryStartExam() },
                                                    onStartBcsOfficialMock = viewModel::quickStartBcsOfficialMock,
                                                    onStartBankOfficialMock = viewModel::quickStartBankOfficialMock,
                                                    onStartPoliceSiOfficialMock = viewModel::quickStartPoliceSiOfficialMock,
                                                    onStartOfflineFallback = viewModel::startOfflineFallbackExam,
                                                    onAutoAddQuestions = { viewModel.autoFindAndAddQuestions() },
                                                    onSetAutoAddCount = viewModel::setAutoAddCount,
                                                    onSetAutoAddBankCategory = viewModel::setAutoAddBankCategory,
                                                    onSetAutoAddDifficulty = viewModel::setAutoAddDifficulty,
                                                    onOpenSettingsForKey = viewModel::openSettingsForApiKey,
                                                    onClearAiError = viewModel::clearAiError,
                                                    onDismissShortage = viewModel::dismissShortagePrompt,
                                                    onTakeRemaining = viewModel::takeRemainingUnseen,
                                                    onResetAndStart = viewModel::resetActsAndStart
                                                )

                                                AppTab.PDF_IMPORT -> PdfImportScreen(
                                                    state = state,
                                                    strings = strings,
                                                    onPickPdf = viewModel::importPdfFromUri,
                                                    onSetTargetTrack = viewModel::setPdfTargetTrack,
                                                    onSetTargetBankCategory = viewModel::setPdfTargetBankCategory,
                                                    onSetTargetAct = viewModel::setPdfTargetAct,
                                                    onToggleDraft = viewModel::toggleDraftSelected,
                                                    onUpdateDraft = viewModel::updateDraft,
                                                    onSaveSelected = viewModel::saveSelectedPdfDrafts,
                                                    onSetPasteText = viewModel::setBareActPasteText,
                                                    onSetAiCount = viewModel::setBareActAiCount,
                                                    onSetAiDifficulty = viewModel::setBareActAiDifficulty,
                                                    onUseLoadedPdfText = viewModel::useLoadedPdfTextForAi,
                                                    onGenerateFromBareAct = viewModel::generateMcqsFromBareAct,
                                                    onOpenSettingsForKey = viewModel::openSettingsForApiKey,
                                                    onClearAiError = viewModel::clearAiError
                                                )

                                                AppTab.HISTORY -> HistoryScreen(
                                                    history = state.historyForTrack(state.historyTrackFilter),
                                                    selectedTrack = state.historyTrackFilter,
                                                    barCount = state.history.size,
                                                    bcsCount = state.bcsHistory.size,
                                                    bankCount = state.bankHistory.size,
                                                    policeSiCount = state.policeSiHistory.size,
                                                    customJobCount = state.customJobHistory.size,
                                                    customJobLabel = if (strings.isBn) state.activeCustomJobTrack.shortBn else state.activeCustomJobTrack.shortEn,
                                                    strings = strings,
                                                    onSelectTrack = viewModel::setHistoryTrackFilter,
                                                    onOpenAttempt = viewModel::openAttemptReview,
                                                    onDeleteAttempt = { id -> viewModel.deleteHistoryItem(id, state.historyTrackFilter) },
                                                    onClearAll = { viewModel.clearAllHistory(state.historyTrackFilter) }
                                                )

                                                AppTab.ABOUT -> AboutSettingsScreen(
                                                    state = state,
                                                    strings = strings,
                                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                                    onSetLanguage = viewModel::setLanguage,
                                                    onSetPerformanceMode = viewModel::setPerformanceMode,
                                                    onSaveApiKey = viewModel::saveGeminiApiKey,
                                                    onTestApiKey = viewModel::testGeminiApiKey,
                                                    onClearApiKey = viewModel::clearGeminiApiKey,
                                                    onSaveGeminiModel = viewModel::saveGeminiModel,
                                                    onImportJson = viewModel::importQuestionsFromJsonUri,
                                                    onExportJson = viewModel::exportAllQuestionsToUri,
                                                    onResetAct = viewModel::resetSeenForAct,
                                                    onResetAll = { viewModel.resetAllSeen(state.activeTrack) },
                                                    onCheckForUpdates = { viewModel.checkForAppUpdates(manual = true) },
                                                    onSelectAiProvider = viewModel::selectAiProvider,
                                                    onSaveProviderKey = viewModel::saveProviderApiKey,
                                                    onSaveProviderModel = viewModel::saveProviderModel,
                                                    onTestProviderConnection = viewModel::testActiveProviderConnection
                                                )
                                            }
                                        }
                                    }
                                }

                                // Floating Sparkle Button for instant BD Law AI access (keeps bottom dock uncluttered)
                                if (state.currentTab != AppTab.ABOUT) {
                                    val fabGold = if (state.darkMode) Color(0xFFE5B85B) else Color(0xFFB37D1E)
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (state.darkMode) Color(0xF010182B) else Color(0xFA0F2942),
                                        border = BorderStroke(1.2.dp, fabGold.copy(alpha = 0.78f)),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .windowInsetsPadding(WindowInsets.navigationBars)
                                            .padding(end = 16.dp, bottom = 88.dp)
                                            .shadow(
                                                elevation = 10.dp,
                                                shape = RoundedCornerShape(18.dp),
                                                ambientColor = fabGold.copy(alpha = 0.35f),
                                                spotColor = fabGold.copy(alpha = 0.35f)
                                            )
                                            .height(48.dp)
                                            .clickable(onClick = viewModel::openLawAi)
                                            .testTag("floating_law_ai_fab")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = "Open BD Law AI",
                                                tint = fabGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (strings.isBn) "আইন AI" else "Law AI",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                FloatingGlassBottomDock(
                                    currentTab = state.currentTab,
                                    strings = strings,
                                    onSelectTab = viewModel::selectTab,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }
                }
            }

            BrandedSplashOverlay(
                visible = showSplash,
                strings = strings,
                onFinished = { showSplash = false }
            )

            UpdateAvailableOverlay(
                updateInfo = if (showSplash) null else state.availableUpdate,
                isBn = state.language.isBangla,
                onDismiss = viewModel::dismissUpdateDialog,
                onAccept = viewModel::markUpdateAccepted
            )
        }
    }
    }
}

@Composable
private fun UpdateAvailableOverlay(
    updateInfo: AppUpdateInfo?,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onAccept: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalTrackPalette.current

    AnimatedVisibility(
        visible = updateInfo != null,
        enter = fadeIn(tween(220)) + scaleIn(tween(260), initialScale = 0.94f),
        exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.95f)
    ) {
        val info = updateInfo ?: return@AnimatedVisibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                borderColor = palette.accent.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("update_available_modal")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = palette.accentSoft,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "নতুন আপডেট পাওয়া গেছে" else "New Update Available",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = listOf(info.title, info.publishedAt.take(10))
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (palette.isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp, max = 180.dp)
                    ) {
                        Text(
                            text = info.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("update_later_button")
                        ) {
                            Text(if (isBn) "পরে" else "Later")
                        }
                        Button(
                            onClick = {
                                openExternalUrl(context, info.downloadUrl)
                                onAccept()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = Color(0xFF0A1220)
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("update_now_button")
                        ) {
                            Text(
                                text = if (isBn) "এখনই আপডেট করুন" else "Update Now",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
