package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GameCatalog
import com.example.engine.BaseballEngine
import com.example.ui.components.MajorEventPopupDialog
import com.example.ui.components.ToastBanner
import com.example.ui.modals.AllStarFanVotePopupDialog
import com.example.ui.modals.CareerNegotiationModal
import com.example.ui.modals.CreatePlayerModal
import com.example.ui.modals.DeleteCharacterConfirmModal
import com.example.ui.modals.HallOfFameModal
import com.example.ui.modals.LeagueSchedulePopupDialog
import com.example.ui.modals.LeagueSystemModal
import com.example.ui.modals.MatchStartPopupDialog
import com.example.ui.modals.RetirementModal
import com.example.ui.modals.MatchSimulationModal
import com.example.ui.modals.NationalRankingPopupDialog
import com.example.ui.modals.NewsArchiveModal
import com.example.ui.modals.SkillGachaModal
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.MainTab
import com.example.viewmodel.RookieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TheRookieTheme {
                TheRookieApp()
            }
        }
    }
}

@Composable
fun TheRookieApp(viewModel: RookieViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = uiState.gameState
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.let { os ->
                viewModel.exportSave(os)
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.let { ins ->
                viewModel.importSave(ins)
            }
        }
    }

    BackHandler(enabled = uiState.matchSim != null) {
        if (uiState.matchSim?.finished == true) {
            viewModel.closeMatchModal()
        }
    }
    BackHandler(enabled = uiState.showRetirementModal) {
        if (uiState.retirementIsManual || uiState.retirementFinalized) {
            viewModel.closeRetirementModal()
        }
    }
    BackHandler(enabled = uiState.showGachaModal) {
        viewModel.closeGachaModal()
    }
    BackHandler(enabled = uiState.showHallOfFameModal) {
        viewModel.closeHallOfFameModal()
    }
    BackHandler(enabled = uiState.showNewsModal) {
        viewModel.closeNewsModal()
    }
    BackHandler(enabled = uiState.showFanVotePopup) {
        viewModel.closeFanVotePopup()
    }
    BackHandler(enabled = uiState.showLeagueModal) {
        viewModel.closeLeagueModal()
    }
    BackHandler(enabled = uiState.showNatRankPopup) {
        viewModel.closeNatRankPopup()
    }
    BackHandler(enabled = uiState.showDeleteConfirmModal) {
        viewModel.closeDeleteConfirmModal()
    }
    BackHandler(enabled = uiState.showCreateModal && !uiState.showDeleteConfirmModal && !uiState.isInitialSetup) {
        viewModel.closeCreateModal()
    }
    BackHandler(enabled = uiState.careerModalMode != null) {
        viewModel.closeCareerModal()
    }
    BackHandler(
        enabled = !uiState.showDeleteConfirmModal &&
            !uiState.showCreateModal &&
            !uiState.showNewsModal &&
            !uiState.showFanVotePopup &&
            !uiState.showLeagueModal &&
            !uiState.showNatRankPopup &&
            !uiState.showHallOfFameModal &&
            !uiState.showGachaModal &&
            !uiState.showRetirementModal &&
            uiState.activeTab != MainTab.HOME &&
            uiState.matchSim == null &&
            uiState.careerModalMode == null
    ) {
        viewModel.switchMainTab(MainTab.HOME)
    }

    if (!uiState.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMain),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AccentLime)
        }
        return
    }

    val hasClaimableGoal = remember(state.missions, state.trophies, state.careerStats, state.seasonStats, state.claimedQuestIds, state.bonusQuests, state.stats, state.player.leagueIdx, state.titles, state.hofScore, state.fans) {
        BaseballEngine.getGoalAlertStatus(state).any
    }

    val clubPalette = com.example.ui.components.rememberClubHudPalette(state)

    Box(modifier = Modifier.fillMaxSize().background(BgMain)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BgMain,
            contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            bottomBar = {
                RookieBottomNav(
                    activeTab = uiState.activeTab,
                    hasGoalBadge = hasClaimableGoal,
                    clubPalette = clubPalette,
                    onSelectTab = viewModel::switchMainTab
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                ) {
                    when (uiState.activeTab) {
                        MainTab.RECORDS -> RecordsScreen(
                            state = state,
                            subTab = uiState.recordSubTab,
                            recordScope = uiState.recordScope,
                            onSelectSubTab = viewModel::switchRecordSubTab,
                            onSelectScope = viewModel::setRecordScope,
                            onOpenLeagueModal = viewModel::openLeagueModal,
                            onOpenHallOfFame = viewModel::openHallOfFameModal,
                            standingsSubTab = uiState.standingsSubTab,
                            onSelectStandingsSubTab = viewModel::setStandingsSubTab,
                            onCycleLegend20 = viewModel::cycleLegend20Compare,
                            onGenerateHofSpeech = viewModel::generateHofInductionSpeech,
                            onOpenFanVotePopup = viewModel::openFanVotePopup,
                            onToast = viewModel::showToast
                        )
                        MainTab.GOALS -> GoalsScreen(
                            state = state,
                            subTab = uiState.goalSubTab,
                            questFilter = uiState.questFilter,
                            onSelectSubTab = viewModel::switchGoalSubTab,
                            onSelectQuestFilter = viewModel::setQuestFilter,
                            onRefreshMissions = viewModel::refreshMissions,
                            onClaimMission = viewModel::claimMission,
                            onCheckTrophy = viewModel::checkAndUnlockTrophy,
                            onAddBonusQuest = viewModel::generateRandomBonusQuest,
                            onClaimQuest = viewModel::claimQuest,
                            onClaimAllGoals = viewModel::claimAllGoals,
                            onClaimOneTimeMission = viewModel::claimOneTimeMission,
                            onUnlockHardcoreAchievement = viewModel::unlockHardcoreAchievement
                        )
                        MainTab.HOME -> HomeScreen(
                            state = state,
                            onTrainClick = viewModel::executeTraining,
                            onRecoverClick = viewModel::restAndRecover,
                            onMatchClick = viewModel::onMatchCardClick,
                            onRerollClick = viewModel::rerollTrainings,
                            onToggleSound = viewModel::toggleSound,
                            onOpenInfo = { viewModel.switchMainTab(MainTab.INFO) },
                            onOpenNews = viewModel::openNewsModal,
                            onOpenLeague = viewModel::openLeagueModal,
                            onOpenSchedule = viewModel::openLeagueSchedulePopup,
                            onOpenNatRank = viewModel::openNatRankPopup,
                            onOpenFanVote = viewModel::openFanVotePopup,
                            onToast = viewModel::showToast,
                            onRehabInjury = viewModel::rehabInjurySession,
                            autoTrainingEnabled = uiState.autoTrainingEnabled,
                            onToggleAutoTraining = viewModel::toggleAutoTraining
                        )
                        MainTab.INFO -> InfoScreen(
                            state = state,
                            subTab = uiState.infoSubTab,
                            skillSubMode = uiState.skillSubMode,
                            skillFilterGrade = uiState.skillFilterGrade,
                            selectedCombineUids = uiState.selectedCombineUids,
                            itemSubMode = uiState.itemSubMode,
                            onSelectSubTab = viewModel::switchInfoSubTab,
                            onSelectSkillMode = viewModel::setSkillSubMode,
                            onSelectSkillGrade = viewModel::setSkillFilterGrade,
                            onToggleEquipSkill = viewModel::toggleEquipSkill,
                            onDrawSkillCards = viewModel::drawSkillCards,
                            onOpenGachaModal = viewModel::openGachaModal,
                            onToggleCombine = viewModel::toggleSelectCombine,
                            onSelectAllCombine = viewModel::selectAllCombinableCards,
                            onClearCombine = viewModel::clearCombineSelection,
                            onExecuteCombine = viewModel::executeSkillCombine,
                            onSelectItemMode = viewModel::setItemSubMode,
                            onBuyEquipment = viewModel::buyEquipment,
                            onToggleEquipItem = viewModel::toggleEquipItem,
                            onBuyFacility = viewModel::buyFacility,
                            onRunFanEvent = viewModel::runFanEvent,
                            onRunMentoring = viewModel::runMentoringSession,
                            onToggleFuturesCallup = viewModel::toggleFuturesCallup,
                            onReinforceRoster = viewModel::reinforceRosterAndChemistry,
                            onNegotiateClause = viewModel::negotiateAgentClause,
                            onRestRotation = viewModel::restPitchingRotation,
                            onCyclePitchingRole = viewModel::cyclePitchingRole,
                            onToggleTwoWay = viewModel::toggleTwoWayMode,
                            onOpenNatRankPopup = viewModel::openNatRankPopup,
                            onUpgradeCoreFacility = viewModel::upgradeCoreFacility,
                            onRunCoreFacilityTraining = viewModel::runCoreFacilityTraining
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onOpenCreateModal = viewModel::openCreateModal,
                            onExportSave = { exportLauncher.launch("the_rookie_save_${state.player.name}.json") },
                            onImportSave = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            onToggleSound = viewModel::toggleSound,
                            onJumpToMatchDay = viewModel::jumpToMatchDay,
                            onOpenTestCareerModal = viewModel::openTestCareerModal,
                            onOpenHallOfFame = viewModel::openHallOfFameModal,
                            onOpenRetirementModal = { viewModel.openRetirementModal(isManual = true) },
                            onDeleteCharacterClick = viewModel::openDeleteConfirmModal,
                            onPlayPostseasonGame = viewModel::playPostseasonSeriesGame,
                            onActivateFrontOffice = viewModel::activateFrontOfficeCareer,
                            onRunFrontOfficeAction = viewModel::runFrontOfficeAction,
                            onRunStadiumAction = viewModel::runStadiumBusinessAction,
                            onRunFarmPickAction = viewModel::runFarmAndPickAction,
                            onExecuteFaCapAction = viewModel::executeFaCompAndSalaryCap,
                            onRunYouthAcademyAction = viewModel::runYouthAcademyAction,
                            onStartMultiUniverse = viewModel::startMultiUniverseCareer,
                            onPreviewSound = viewModel::previewSoundCue,
                            onOpenLeagueModal = viewModel::openLeagueModal
                        )
                    }
                }
            }
        }

        uiState.matchSim?.let { sim ->
            MatchSimulationModal(
                state = state,
                sim = sim,
                simSpeed = uiState.simSpeed,
                onToggleAutoPlay = viewModel::toggleMatchAutoPlay,
                onSetSpeed = viewModel::setSimSpeed,
                onSkipToEnd = viewModel::skipToEndMatch,
                onClose = viewModel::closeMatchModal,
                onManualPlay = viewModel::executeManualMatchPlay,
                onToggleSound = viewModel::toggleSound
            )
        }

        uiState.careerModalMode?.let { mode ->
            val transferStatus = remember(
                state.player.leagueIdx,
                state.player.gradeYear,
                state.seasonStats.games,
                state.date.daysToNextMatch
            ) {
                BaseballEngine.getTransferWindowStatus(state)
            }
            val effectiveOpen = transferStatus.isOpen || uiState.careerModalForceOpen
            val effectiveReason = if (uiState.careerModalForceOpen && !transferStatus.isOpen) {
                "🧪 테스트/공식 이벤트 모드: 협상 진행 가능"
            } else {
                transferStatus.reason
            }
            CareerNegotiationModal(
                state = state,
                mode = mode,
                offers = uiState.activeOffers,
                isTransferOpen = effectiveOpen,
                transferReason = effectiveReason,
                lastClauseProposal = uiState.lastClauseProposal,
                onProposeClauses = viewModel::proposeContractClauses,
                onClearClauseProposal = viewModel::clearClauseProposal,
                onNegotiateOffer = viewModel::negotiateContractOffer,
                onRejectOffer = viewModel::rejectContractOffer,
                onDismiss = viewModel::closeCareerModal
            )
        }

        if (uiState.showNewsModal) {
            NewsArchiveModal(
                newsArchive = state.newsArchive,
                onDismiss = viewModel::closeNewsModal
            )
        }

        if (uiState.showLeagueModal) {
            LeagueSystemModal(
                state = state,
                onMoveWorldLeague = viewModel::moveToWorldLeague,
                onDismiss = viewModel::closeLeagueModal
            )
        }

        if (uiState.showNatRankPopup) {
            NationalRankingPopupDialog(
                state = state,
                onDismiss = viewModel::closeNatRankPopup
            )
        }

        if (uiState.showCreateModal) {
            CreatePlayerModal(
                characterSlots = uiState.characterSlots,
                activeSlotId = state.activeSlotId,
                isInitialSetup = uiState.isInitialSetup,
                onSelectSlot = viewModel::switchCharacterSlot,
                onDismiss = viewModel::closeCreateModal,
                onCreatePlayer = viewModel::createNewPlayer,
                onDeleteCharacterClick = viewModel::openDeleteConfirmModal
            )
        }

        if (uiState.showHallOfFameModal) {
            HallOfFameModal(
                state = state,
                onSaveNow = viewModel::saveCurrentToSlot,
                onExportSave = { exportLauncher.launch("the_rookie_save_${state.player.name}.json") },
                onImportSave = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                onDismiss = viewModel::closeHallOfFameModal
            )
        }

        if (uiState.showGachaModal) {
            SkillGachaModal(
                money = state.resources.money,
                drawnCards = uiState.lastGachaDrawn,
                onDraw = viewModel::drawSkillCards,
                onDismiss = viewModel::closeGachaModal
            )
        }

        if (uiState.showRetirementModal) {
            RetirementModal(
                state = state,
                isManualReview = uiState.retirementIsManual,
                isFinalized = uiState.retirementFinalized,
                onNegotiateExtension = viewModel::negotiateContractExtension,
                onFinalizeRetirement = viewModel::finalizeRetirement,
                onStartManagerMode = viewModel::startManagerMode,
                onOpenNewPlayer = {
                    viewModel.closeRetirementModal()
                    viewModel.openCreateModal()
                },
                onStartMultiUniverse = viewModel::startMultiUniverseCareer,
                onDismiss = viewModel::closeRetirementModal
            )
        }

        // Top Floating Toast Banner (always above screens and full-screen overlays)
        ToastBanner(
            message = uiState.toastMessage,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .widthIn(max = 420.dp)
        )
    }

    if (uiState.showDeleteConfirmModal) {
        DeleteCharacterConfirmModal(
            playerName = state.player.name,
            onConfirm = viewModel::deleteCurrentCharacter,
            onDismiss = viewModel::closeDeleteConfirmModal
        )
    }

    if (uiState.showLeagueSchedulePopup) {
        LeagueSchedulePopupDialog(
            state = state,
            onOpenFullLeagueSystem = {
                viewModel.closeLeagueSchedulePopup()
                viewModel.openLeagueModal()
            },
            onStartMatchIfReady = viewModel::openMatchStartPopup,
            onDismiss = viewModel::closeLeagueSchedulePopup
        )
    }

    if (uiState.showMatchStartPopup) {
        MatchStartPopupDialog(
            state = state,
            onStartMatch = viewModel::confirmStartMatch,
            onDismiss = viewModel::closeMatchStartPopup
        )
    }

    if (uiState.showFanVotePopup) {
        AllStarFanVotePopupDialog(
            state = state,
            onDismiss = viewModel::closeFanVotePopup
        )
    }

    uiState.majorEventQueue.firstOrNull()?.let { alert ->
        MajorEventPopupDialog(
            alert = alert,
            remainingCount = (uiState.majorEventQueue.size - 1).coerceAtLeast(0),
            onDismiss = viewModel::dismissMajorEventAlert
        )
    }
}

@Composable
private fun RookieBottomNav(
    activeTab: MainTab,
    hasGoalBadge: Boolean,
    clubPalette: com.example.ui.components.ClubHudPalette,
    onSelectTab: (MainTab) -> Unit
) {
    val navItems: List<Triple<MainTab, ImageVector, String>> = listOf(
        Triple(MainTab.RECORDS, Icons.AutoMirrored.Outlined.Assignment, "기록"),
        Triple(MainTab.GOALS, Icons.Outlined.TrackChanges, "목표"),
        Triple(MainTab.HOME, Icons.Outlined.Home, "홈"),
        Triple(MainTab.INFO, Icons.AutoMirrored.Outlined.ShowChart, "정보"),
        Triple(MainTab.SETTINGS, Icons.Outlined.Settings, "설정")
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, spotColor = Color.Black)
            .background(Brush.verticalGradient(listOf(clubPalette.surfaceTop, clubPalette.surfaceBottom)))
            .drawBehind {
                drawLine(
                    color = clubPalette.rimBright.copy(alpha = 0.28f),
                    start = Offset(0f, 1f),
                    end = Offset(size.width, 1f),
                    strokeWidth = 1.5f
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(60.dp)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { (tab, icon, label) ->
                    val selected = activeTab == tab
                    val tag = "nav_${tab.name.lowercase()}"
                    val keyShape = RoundedCornerShape(11.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .testTag(tag)
                            .graphicsLayer {
                                cameraDistance = 12f * density
                                translationY = if (selected) -3.dp.toPx() else 0f
                                rotationX = if (selected) 5f else 0f
                            }
                            .then(
                                if (selected) {
                                    Modifier
                                        .shadow(8.dp, keyShape, spotColor = AccentLime.copy(alpha = 0.55f))
                                        .drawBehind {
                                            drawRoundRect(
                                                color = Color(0xFF476407),
                                                topLeft = Offset(0f, 3.dp.toPx()),
                                                size = Size(size.width, size.height - 1.dp.toPx()),
                                                cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                                            )
                                        }
                                        .padding(bottom = 3.dp)
                                        .clip(keyShape)
                                        .background(Brush.verticalGradient(listOf(Color(0xFF324618), Color(0xFF151C0A))))
                                        .drawBehind {
                                            drawLine(
                                                color = AccentLime.copy(alpha = 0.65f),
                                                start = Offset(6.dp.toPx(), 1.5f),
                                                end = Offset(size.width - 6.dp.toPx(), 1.5f),
                                                strokeWidth = 2f
                                            )
                                        }
                                } else {
                                    Modifier
                                        .drawBehind {
                                            drawRoundRect(
                                                color = Color(0xFF05070B),
                                                topLeft = Offset(0f, 2.dp.toPx()),
                                                size = Size(size.width, size.height - 1.dp.toPx()),
                                                cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                                            )
                                        }
                                        .padding(bottom = 2.dp)
                                        .clip(keyShape)
                                        .background(Brush.verticalGradient(listOf(Color(0xFF1A202D), Color(0xFF0D1017))))
                                        .drawBehind {
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.12f),
                                                start = Offset(6.dp.toPx(), 1.2f),
                                                end = Offset(size.width - 6.dp.toPx(), 1.2f),
                                                strokeWidth = 1.2f
                                            )
                                        }
                                }
                            )
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) AccentLime else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                if (tab == MainTab.GOALS && hasGoalBadge) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(AccentRed)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (selected) AccentLime else TextSecondary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
