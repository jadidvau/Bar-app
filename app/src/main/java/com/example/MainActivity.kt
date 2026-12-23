package com.example

import android.os.Bundle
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.stringsFor
import com.example.model.ActiveScreen
import com.example.model.AppTab
import com.example.ui.components.AmbientTrackBackground
import com.example.ui.components.AppTopBar
import com.example.ui.components.BrandedSplashOverlay
import com.example.ui.components.FloatingGlassBottomDock
import com.example.ui.screens.AboutSettingsScreen
import com.example.ui.screens.ExamResultScreen
import com.example.ui.screens.ExamRunScreen
import com.example.ui.screens.ExamsConfigScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreJobsHubScreen
import com.example.ui.screens.PdfImportScreen
import com.example.ui.theme.BarCouncilTheme
import com.example.viewmodel.PrepViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PrepViewModel = viewModel()
            BarCouncilApp(viewModel = viewModel)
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
                                                    onSaveApiKey = viewModel::saveGeminiApiKey,
                                                    onClearApiKey = viewModel::clearGeminiApiKey,
                                                    onSaveGeminiModel = viewModel::saveGeminiModel,
                                                    onImportJson = viewModel::importQuestionsFromJsonUri,
                                                    onExportJson = viewModel::exportAllQuestionsToUri,
                                                    onResetAct = viewModel::resetSeenForAct,
                                                    onResetAll = { viewModel.resetAllSeen(state.activeTrack) }
                                                )
                                            }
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
        }
    }
}
