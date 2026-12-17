package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MatchSoundCue
import com.example.audio.SoundEngine
import com.example.data.*
import com.example.engine.BaseballEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.InputStream
import java.io.OutputStream

enum class MainTab { RECORDS, GOALS, HOME, INFO, SETTINGS }
enum class RecordSubTab { PERSONAL, GAMES, STANDINGS, AWARDS }
enum class GoalSubTab { MISSION, TROPHY, QUEST, MILESTONE }
enum class InfoSubTab { STATS, SKILLS, ITEMS }
enum class SkillSubMode { INVENTORY, GACHA, COMBINE }
enum class ItemSubMode { EQUIP, FACILITY }

data class RookieV1UiState(
    val isLoaded: Boolean = false,
    val gameState: GameState = BaseballEngine.createDefaultState(),
    val activeTab: MainTab = MainTab.HOME,
    val recordSubTab: RecordSubTab = RecordSubTab.PERSONAL,
    val goalSubTab: GoalSubTab = GoalSubTab.MISSION,
    val infoSubTab: InfoSubTab = InfoSubTab.STATS,
    val recordScope: String = "season",
    val standingsSubTab: String = "team",
    val questFilter: String = "active",
    val skillSubMode: SkillSubMode = SkillSubMode.INVENTORY,
    val skillFilterGrade: String = "ALL",
    val selectedCombineUids: List<String> = emptyList(),
    val itemSubMode: ItemSubMode = ItemSubMode.EQUIP,
    val matchSim: MatchSimState? = null,
    val simSpeed: Int = 1,
    val careerModalMode: String? = null, // "DRAFT" | "FA"
    val careerModalForceOpen: Boolean = false,
    val activeOffers: List<ContractOffer> = emptyList(),
    val lastClauseProposal: ClauseProposalResult? = null,
    val showCreateModal: Boolean = false,
    val isInitialSetup: Boolean = false,
    val showNewsModal: Boolean = false,
    val showLeagueModal: Boolean = false,
    val showHallOfFameModal: Boolean = false,
    val showGachaModal: Boolean = false,
    val showRetirementModal: Boolean = false,
    val showDeleteConfirmModal: Boolean = false,
    val showLeagueSchedulePopup: Boolean = false,
    val showMatchStartPopup: Boolean = false,
    val showFanVotePopup: Boolean = false,
    val showNatRankPopup: Boolean = false,
    val retirementIsManual: Boolean = false,
    val retirementFinalized: Boolean = false,
    val lastGachaDrawn: List<OwnedSkill> = emptyList(),
    val characterSlots: List<CharacterSlot> = emptyList(),
    val autoTrainingEnabled: Boolean = false,
    val majorEventQueue: List<MajorEventAlert> = emptyList(),
    val toastMessage: String? = null
)

class RookieViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SaveRepository(application.applicationContext)
    private val soundEngine = SoundEngine(enabled = true)
    private val _uiState = MutableStateFlow(RookieV1UiState())
    val uiState: StateFlow<RookieV1UiState> = _uiState.asStateFlow()

    private var matchTickerJob: Job? = null
    private var toastClearJob: Job? = null
    private var autoTrainJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = repository.loadGame()
            if (loaded != null) {
                soundEngine.enabled = loaded.soundEnabled
                val slots = repository.loadCharacterSlots(loaded)
                _uiState.update {
                    it.copy(
                        isLoaded = true,
                        gameState = loaded,
                        characterSlots = slots,
                        showCreateModal = false,
                        isInitialSetup = false
                    )
                }
            } else {
                val draftState = BaseballEngine.createDefaultState()
                soundEngine.enabled = draftState.soundEnabled
                _uiState.update {
                    it.copy(
                        isLoaded = true,
                        gameState = draftState,
                        characterSlots = emptyList(),
                        showCreateModal = true,
                        isInitialSetup = true
                    )
                }
            }
        }
    }

    override fun onCleared() {
        autoTrainJob?.cancel()
        matchTickerJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }

    fun toggleAutoTraining() {
        soundEngine.playClick()
        val currentlyOn = _uiState.value.autoTrainingEnabled
        if (currentlyOn) {
            stopAutoTraining(toast = "⏸️ 훈련 자동진행 모드를 중지했습니다.")
            return
        }
        val st = _uiState.value.gameState
        if (st.injuryWeeks > 0) {
            autoSkipRemainingRehab(st)
            return
        }
        if (st.date.daysToNextMatch <= 0) {
            showToast("🏟️ 경기 당일입니다! 경기를 먼저 완료하세요.")
            return
        }
        _uiState.update { it.copy(autoTrainingEnabled = true) }
        showToast("🤖 훈련 자동진행 모드 시작! 경기 전날 자동 회복 및 경기일(D-0)까지 랜덤 진행됩니다.")
        autoTrainJob?.cancel()
        autoTrainJob = viewModelScope.launch {
            while (true) {
                delay(420L)
                val ui = _uiState.value
                if (!ui.autoTrainingEnabled) break
                val g = ui.gameState
                if (g.date.daysToNextMatch <= 0 ||
                    g.injuryWeeks > 0 ||
                    ui.matchSim != null ||
                    ui.careerModalMode != null ||
                    ui.showRetirementModal ||
                    ui.showCreateModal ||
                    ui.showLeagueSchedulePopup ||
                    ui.showMatchStartPopup ||
                    ui.majorEventQueue.isNotEmpty()
                ) {
                    _uiState.update { it.copy(autoTrainingEnabled = false) }
                    if (g.date.daysToNextMatch <= 0) {
                        showToast("🏟️ 경기일(D-0)에 도달해 자동훈련을 종료했습니다!")
                    }
                    break
                }
                if (BaseballEngine.shouldAutoTrainRecover(g)) {
                    restAndRecover()
                } else {
                    val count = g.currentTrainings.size.coerceAtLeast(1)
                    val randomIdx = kotlin.random.Random.nextInt(count)
                    executeTraining(randomIdx)
                }
            }
        }
    }

    private fun stopAutoTraining(toast: String? = null) {
        autoTrainJob?.cancel()
        autoTrainJob = null
        if (_uiState.value.autoTrainingEnabled) {
            _uiState.update { it.copy(autoTrainingEnabled = false) }
        }
        if (toast != null) showToast(toast)
    }

    fun toggleSound() {
        val current = _uiState.value.gameState
        val nextEnabled = !current.soundEnabled
        soundEngine.enabled = nextEnabled
        if (nextEnabled) soundEngine.playClick()
        val next = current.copy(soundEnabled = nextEnabled)
        _uiState.update { it.copy(gameState = next) }
        showToast(if (nextEnabled) "사운드 효과가 켜졌습니다." else "사운드 효과가 음소거되었습니다.")
        persist(next)
    }

    fun switchMainTab(tab: MainTab) {
        soundEngine.playClick()
        if (tab != MainTab.HOME && _uiState.value.autoTrainingEnabled) {
            stopAutoTraining()
        }
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun switchRecordSubTab(sub: RecordSubTab) {
        soundEngine.playClick()
        _uiState.update { it.copy(recordSubTab = sub) }
    }

    fun switchGoalSubTab(sub: GoalSubTab) {
        soundEngine.playClick()
        _uiState.update { it.copy(goalSubTab = sub) }
    }

    fun switchInfoSubTab(sub: InfoSubTab) {
        soundEngine.playClick()
        _uiState.update { it.copy(infoSubTab = sub) }
    }

    fun setRecordScope(scope: String) {
        soundEngine.playClick()
        _uiState.update { it.copy(recordScope = scope) }
    }

    fun setStandingsSubTab(subTab: String) {
        soundEngine.playClick()
        _uiState.update { it.copy(standingsSubTab = subTab) }
    }

    fun setQuestFilter(filter: String) {
        soundEngine.playClick()
        _uiState.update { it.copy(questFilter = filter) }
    }

    fun setSkillSubMode(mode: SkillSubMode) {
        soundEngine.playClick()
        _uiState.update { it.copy(skillSubMode = mode, selectedCombineUids = emptyList()) }
    }

    fun setSkillFilterGrade(grade: String) {
        soundEngine.playClick()
        _uiState.update { it.copy(skillFilterGrade = grade) }
    }

    fun setItemSubMode(mode: ItemSubMode) {
        soundEngine.playClick()
        _uiState.update { it.copy(itemSubMode = mode) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
        toastClearJob?.cancel()
        toastClearJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { if (it.toastMessage == msg) it.copy(toastMessage = null) else it }
        }
    }

    fun executeTraining(index: Int) {
        val current = _uiState.value.gameState
        val outcome = BaseballEngine.executeTraining(current, index)
        val isHs = current.player.leagueIdx <= 2
        when (outcome.soundHint) {
            BaseballEngine.TrainingSoundHint.LEVEL_UP -> soundEngine.playLevelUp()
            BaseballEngine.TrainingSoundHint.BAT_CRACK -> soundEngine.playBatCrack(isHomeRun = false, isHighSchool = isHs)
            BaseballEngine.TrainingSoundHint.MITT_POP -> soundEngine.playMittPop()
            BaseballEngine.TrainingSoundHint.CLICK -> soundEngine.playClick()
        }
        applyCareerTriggersAndSave(current, outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
    }

    fun restAndRecover() {
        soundEngine.playClick()
        val current = _uiState.value.gameState
        val outcome = BaseballEngine.restAndRecover(current)
        applyCareerTriggersAndSave(current, outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
    }

    fun dismissMajorEventAlert() {
        soundEngine.playClick()
        val uiBefore = _uiState.value
        val dismissed = uiBefore.majorEventQueue.firstOrNull()
        val remaining = if (uiBefore.majorEventQueue.isNotEmpty()) uiBefore.majorEventQueue.drop(1) else emptyList()
        _uiState.update { it.copy(majorEventQueue = remaining) }
        if (dismissed != null && dismissed.id.endsWith("_inj") && uiBefore.gameState.injuryWeeks > 0) {
            autoSkipRemainingRehab(uiBefore.gameState)
        }
    }

    private fun autoSkipRemainingRehab(state: GameState) {
        if (state.injuryWeeks <= 0) return
        val outcome = BaseballEngine.skipInjuryRehabPeriod(state)
        soundEngine.playLevelUp()
        applyCareerTriggersAndSave(state, outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
    }

    fun rerollTrainings() {
        soundEngine.playClick()
        val (next, msg) = BaseballEngine.rerollTrainings(_uiState.value.gameState)
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun jumpToMatchDay() {
        soundEngine.playClick()
        val current = _uiState.value.gameState
        val next = current.copy(date = current.date.copy(daysToNextMatch = 0))
        _uiState.update { it.copy(gameState = next) }
        showToast("경기 당일로 이동했습니다! 홈 화면의 경기 카드를 눌러 출전하세요.")
        persist(next)
    }

    fun openCareerModal() {
        openCareerNegotiationInternal(forceOpen = false)
    }

    fun openTestCareerModal() {
        openCareerNegotiationInternal(forceOpen = true)
    }

    private fun openCareerNegotiationInternal(forceOpen: Boolean) {
        soundEngine.playLevelUp()
        val st = _uiState.value.gameState
        if (!forceOpen) {
            val window = BaseballEngine.getTransferWindowStatus(st)
            if (!window.isOpen) {
                showToast(window.reason)
                return
            }
        }
        val isDraft = BaseballEngine.isAmateurLeague(st)
        val offers = if (isDraft) {
            BaseballEngine.buildDraftOffers(st)
        } else {
            BaseballEngine.buildFreeAgentOffers(st)
        }
        _uiState.update {
            it.copy(
                careerModalMode = if (isDraft) "DRAFT" else "FA",
                careerModalForceOpen = forceOpen,
                activeOffers = offers,
                lastClauseProposal = null
            )
        }
    }

    private fun applyCareerTriggersAndSave(
        prevState: GameState,
        nextState: GameState,
        toast: String,
        triggerDraft: Boolean,
        triggerFA: Boolean
    ) {
        val transitionAlerts = collectMajorTransitionAlerts(prevState, nextState, toast)
        if (transitionAlerts.isNotEmpty()) soundEngine.playLevelUp()
        if (triggerDraft) {
            val offers = BaseballEngine.buildDraftOffers(nextState)
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    careerModalMode = "DRAFT",
                    careerModalForceOpen = true,
                    activeOffers = offers,
                    majorEventQueue = it.majorEventQueue + transitionAlerts
                )
            }
        } else if (triggerFA) {
            val offers = BaseballEngine.buildFreeAgentOffers(nextState)
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    careerModalMode = "FA",
                    careerModalForceOpen = true,
                    activeOffers = offers,
                    majorEventQueue = it.majorEventQueue + transitionAlerts
                )
            }
        } else if (nextState.mode == "PLAYER" && nextState.player.leagueIdx >= 3 && nextState.player.age >= 38 && nextState.date.month == 11 && nextState.date.day == 1) {
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    showRetirementModal = true,
                    retirementIsManual = false,
                    retirementFinalized = false,
                    majorEventQueue = it.majorEventQueue + transitionAlerts
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    majorEventQueue = it.majorEventQueue + transitionAlerts
                )
            }
        }
        showToast(toast)
        persist(nextState)
    }

    fun onMatchCardClick() {
        val st = _uiState.value.gameState
        if (st.injuryWeeks > 0) {
            soundEngine.playClick()
            showToast("🚑 부상 재활 기간(${st.injuryWeeks}주) 동안은 훈련 및 경기 출전이 제한됩니다.")
            return
        }
        soundEngine.playClick()
        if (st.date.daysToNextMatch > 0) {
            _uiState.update { it.copy(showLeagueSchedulePopup = true) }
        } else {
            _uiState.update { it.copy(showMatchStartPopup = true) }
        }
    }

    fun openLeagueSchedulePopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showLeagueSchedulePopup = true) }
    }

    fun closeLeagueSchedulePopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showLeagueSchedulePopup = false) }
    }

    fun openMatchStartPopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showLeagueSchedulePopup = false, showMatchStartPopup = true) }
    }

    fun closeMatchStartPopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showMatchStartPopup = false) }
    }

    fun confirmStartMatch() {
        val st = _uiState.value.gameState
        if (st.injuryWeeks > 0) {
            _uiState.update { it.copy(showMatchStartPopup = false) }
            showToast("🚑 부상 재활 중에는 경기에 출전할 수 없습니다.")
            return
        }
        if (st.date.daysToNextMatch > 0) {
            _uiState.update { it.copy(showMatchStartPopup = false, showLeagueSchedulePopup = true) }
            return
        }
        soundEngine.playCrowdCheer(0.6f)
        val initialSim = BaseballEngine.createInitialMatchSim(st)
        _uiState.update { it.copy(showMatchStartPopup = false, matchSim = initialSim) }
        startMatchLoop()
    }

    private fun startMatchLoop() {
        matchTickerJob?.cancel()
        matchTickerJob = viewModelScope.launch {
            while (true) {
                val speed = _uiState.value.simSpeed.coerceIn(1, 5)
                delay(750L / speed)
                val ui = _uiState.value
                val sim = ui.matchSim ?: break
                if (!sim.autoPlay) break
                if (sim.finished) {
                    finishLiveMatch(ui.gameState, sim)
                    break
                }
                val stepped = BaseballEngine.stepMatchSimulation(ui.gameState, sim)
                stepped.lastSoundCue?.let { cue ->
                    soundEngine.playMatchCue(cue, isHighSchool = ui.gameState.player.leagueIdx <= 2)
                }
                if (stepped.finished) {
                    finishLiveMatch(ui.gameState, stepped)
                    break
                } else {
                    _uiState.update { it.copy(matchSim = stepped) }
                }
            }
        }
    }

    fun stepSinglePitch() {
        val ui = _uiState.value
        val sim = ui.matchSim ?: return
        if (sim.finished) return
        matchTickerJob?.cancel()
        val pausedSim = if (sim.autoPlay) sim.copy(autoPlay = false) else sim
        val stepped = BaseballEngine.stepPitchSimulation(ui.gameState, pausedSim)
        stepped.lastSoundCue?.let { cue ->
            soundEngine.playMatchCue(cue, isHighSchool = ui.gameState.player.leagueIdx <= 2)
        }
        if (stepped.finished) {
            finishLiveMatch(ui.gameState, stepped)
        } else {
            _uiState.update { it.copy(matchSim = stepped) }
        }
    }

    fun stepSingleAtBat() {
        val ui = _uiState.value
        val sim = ui.matchSim ?: return
        if (sim.finished) return
        matchTickerJob?.cancel()
        val pausedSim = if (sim.autoPlay) sim.copy(autoPlay = false) else sim
        val stepped = BaseballEngine.stepMatchSimulation(ui.gameState, pausedSim)
        stepped.lastSoundCue?.let { cue ->
            soundEngine.playMatchCue(cue, isHighSchool = ui.gameState.player.leagueIdx <= 2)
        }
        if (stepped.finished) {
            finishLiveMatch(ui.gameState, stepped)
        } else {
            _uiState.update { it.copy(matchSim = stepped) }
        }
    }

    fun executeManualMatchPlay(mode: String) {
        val ui = _uiState.value
        val sim = ui.matchSim ?: return
        if (sim.finished) return
        matchTickerJob?.cancel()
        val boostedSim = sim.copy(autoPlay = false, manualBoost = mode)
        val stepped = BaseballEngine.stepPitchSimulation(ui.gameState, boostedSim)
        stepped.lastSoundCue?.let { cue ->
            soundEngine.playMatchCue(cue, isHighSchool = ui.gameState.player.leagueIdx <= 2)
        }
        if (stepped.finished) {
            finishLiveMatch(ui.gameState, stepped)
        } else {
            _uiState.update { it.copy(matchSim = stepped) }
        }
    }

    fun toggleMatchAutoPlay() {
        soundEngine.playClick()
        val sim = _uiState.value.matchSim ?: return
        if (sim.finished) return
        val nextAuto = !sim.autoPlay
        _uiState.update { it.copy(matchSim = sim.copy(autoPlay = nextAuto)) }
        if (nextAuto) {
            startMatchLoop()
        } else {
            matchTickerJob?.cancel()
        }
    }

    fun setSimSpeed(speed: Int) {
        soundEngine.playClick()
        val safeSpeed = speed.coerceIn(1, 5)
        val sim = _uiState.value.matchSim
        _uiState.update {
            it.copy(
                simSpeed = safeSpeed,
                matchSim = sim?.copy(autoPlay = true)
            )
        }
        if (sim != null && !sim.finished) {
            startMatchLoop()
        }
    }

    fun toggleSimSpeed() {
        soundEngine.playClick()
        val next = when (_uiState.value.simSpeed) {
            1 -> 2
            2 -> 5
            else -> 1
        }
        _uiState.update { it.copy(simSpeed = next) }
    }

    fun skipToEndMatch() {
        soundEngine.playClick()
        matchTickerJob?.cancel()
        val ui = _uiState.value
        var sim = ui.matchSim ?: return
        if (sim.finished) return
        var guard = 0
        while (!sim.finished && guard < 600) {
            sim = BaseballEngine.stepMatchSimulation(ui.gameState, sim)
            guard++
        }
        if (!sim.finished) sim = sim.copy(finished = true)
        finishLiveMatch(ui.gameState, sim)
    }

    private fun finishLiveMatch(state: GameState, finishedSim: MatchSimState) {
        val (updatedState, finalSim) = BaseballEngine.finalizeMatch(state, finishedSim)
        finalSim.lastSoundCue?.let { cue ->
            soundEngine.playMatchCue(cue, isHighSchool = state.player.leagueIdx <= 2)
        }
        val alerts = collectMajorTransitionAlerts(state, updatedState)
        _uiState.update {
            it.copy(
                gameState = updatedState,
                matchSim = finalSim,
                majorEventQueue = it.majorEventQueue + alerts
            )
        }
        persist(updatedState)
    }

    fun closeMatchModal() {
        soundEngine.playClick()
        matchTickerJob?.cancel()
        val ui = _uiState.value
        _uiState.update { it.copy(matchSim = null) }
        if (ui.gameState.injuryWeeks > 0 && ui.majorEventQueue.none { it.id.endsWith("_inj") }) {
            autoSkipRemainingRehab(ui.gameState)
        }
    }

    fun negotiateContractOffer(
        offer: ContractOffer,
        contractYears: Int,
        requestedSalary: Long,
        selectedClauses: List<String>,
        agentExtraOption: Boolean,
        incentiveTier: String = "std"
    ) {
        val ui = _uiState.value
        val isDraft = ui.careerModalMode == "DRAFT"
        val res = BaseballEngine.negotiateContractOffer(
            state = ui.gameState,
            offer = offer,
            contractYears = contractYears,
            requestedSalary = requestedSalary,
            selectedClauses = selectedClauses,
            agentExtraOption = agentExtraOption,
            isDraft = isDraft,
            incentiveTier = incentiveTier
        )
        if (res.accepted) {
            soundEngine.playLevelUp()
            val alerts = collectMajorTransitionAlerts(ui.gameState, res.state, res.message)
            _uiState.update {
                it.copy(
                    gameState = res.state,
                    careerModalMode = null,
                    activeOffers = emptyList(),
                    lastClauseProposal = null,
                    majorEventQueue = it.majorEventQueue + alerts
                )
            }
            showToast(res.message)
            persist(res.state)
        } else {
            soundEngine.playClick()
            showToast(res.message)
        }
    }

    fun proposeContractClauses(
        offer: ContractOffer,
        selectedClauses: List<String>,
        agentExtraOption: Boolean
    ): ClauseProposalResult {
        val ui = _uiState.value
        val result = BaseballEngine.evaluateClauseProposal(
            state = ui.gameState,
            offer = offer,
            selectedClauses = selectedClauses,
            agentExtraOption = agentExtraOption
        )
        if (result.fullyAccepted) {
            soundEngine.playLevelUp()
        } else {
            soundEngine.playClick()
        }
        val updatedOffers = if (!result.fullyAccepted && result.counterSalary > offer.salary) {
            ui.activeOffers.map { if (it.id == offer.id) it.copy(salary = result.counterSalary) else it }
        } else {
            ui.activeOffers
        }
        _uiState.update {
            it.copy(
                activeOffers = updatedOffers,
                lastClauseProposal = result
            )
        }
        showToast(
            if (result.fullyAccepted) "🎉 ${offer.team} 구단이 옵션을 전면 수용했습니다!"
            else "⚠️ 일부 옵션 조정 및 연봉 +5% 자동 역제안!"
        )
        return result
    }

    fun clearClauseProposal() {
        _uiState.update { it.copy(lastClauseProposal = null) }
    }

    fun closeCareerModal() {
        soundEngine.playClick()
        _uiState.update {
            it.copy(
                careerModalMode = null,
                careerModalForceOpen = false,
                activeOffers = emptyList(),
                lastClauseProposal = null
            )
        }
    }

    fun rejectContractOffer(offer: ContractOffer) {
        soundEngine.playClick()
        val ui = _uiState.value
        val remaining = ui.activeOffers.filterNot { it.id == offer.id }
        if (remaining.isNotEmpty()) {
            _uiState.update { it.copy(activeOffers = remaining) }
            showToast("${offer.team} 오퍼를 거절했습니다. 다른 구단 조건을 검토하세요.")
        } else {
            val isDraft = ui.careerModalMode == "DRAFT"
            val (next, msg) = BaseballEngine.rejectAllOffers(ui.gameState, listOf(offer.team), isDraft)
            _uiState.update {
                it.copy(gameState = next, careerModalMode = null, careerModalForceOpen = false, activeOffers = emptyList())
            }
            showToast(msg)
            persist(next)
        }
    }

    fun interactWithBond(bondId: String) {
        soundEngine.playClick()
        val (next, msg) = BaseballEngine.interactWithBond(_uiState.value.gameState, bondId)
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun acceptContractOffer(offer: ContractOffer, agentExtraOption: Boolean) {
        soundEngine.playLevelUp()
        val prev = _uiState.value.gameState
        val isDraft = _uiState.value.careerModalMode == "DRAFT"
        val (next, msg) = BaseballEngine.acceptContractOffer(
            prev,
            offer,
            agentExtraOption,
            isDraft = isDraft
        )
        val alerts = collectMajorTransitionAlerts(prev, next, msg)
        _uiState.update {
            it.copy(
                gameState = next,
                careerModalMode = null,
                activeOffers = emptyList(),
                majorEventQueue = it.majorEventQueue + alerts
            )
        }
        showToast(msg)
        persist(next)
    }

    fun refreshMissions() {
        soundEngine.playClick()
        val next = _uiState.value.gameState.copy(missions = BaseballEngine.generateMonthlyAndSeasonMissions())
        _uiState.update { it.copy(gameState = next) }
        showToast("새 미션이 갱신되었습니다!")
        persist(next)
    }

    fun claimMission(missionId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.claimMission(current, missionId)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun checkAndUnlockTrophy(trophyId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.checkAndUnlockTrophy(current, trophyId)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun claimQuest(quest: QuestDefinition) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.claimQuest(current, quest)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun claimAllGoals() {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.claimAllGoals(current)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun generateRandomBonusQuest() {
        soundEngine.playClick()
        val (next, msg) = BaseballEngine.generateRandomBonusQuest(_uiState.value.gameState)
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun toggleEquipSkill(uid: String) {
        soundEngine.playClick()
        val (next, err) = BaseballEngine.toggleEquipSkill(_uiState.value.gameState, uid)
        _uiState.update { it.copy(gameState = next) }
        if (err != null) showToast(err)
        persist(next)
    }

    fun drawSkillCards(count: Int) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.drawSkillCards(current, count)
        val newlyDrawn = if (next.skills.size > current.skills.size) {
            next.skills.subList(current.skills.size, next.skills.size)
        } else {
            emptyList()
        }
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update {
            it.copy(
                gameState = next,
                lastGachaDrawn = if (newlyDrawn.isNotEmpty()) newlyDrawn else it.lastGachaDrawn
            )
        }
        showToast(msg)
        persist(next)
    }

    fun openGachaModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showGachaModal = true) }
    }

    fun closeGachaModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showGachaModal = false) }
    }

    fun openCombineTabFromHome() {
        soundEngine.playClick()
        _uiState.update {
            it.copy(
                activeTab = MainTab.INFO,
                infoSubTab = InfoSubTab.SKILLS,
                skillSubMode = SkillSubMode.COMBINE,
                selectedCombineUids = emptyList()
            )
        }
    }

    fun toggleSelectCombine(uid: String) {
        soundEngine.playClick()
        val ui = _uiState.value
        val cur = ui.selectedCombineUids
        if (uid in cur) {
            _uiState.update { it.copy(selectedCombineUids = cur - uid) }
            return
        }
        val target = ui.gameState.skills.find { it.uid == uid } ?: return
        if (target.equipped || GameCatalog.normalizeSkillGrade(target.grade) == "레전드") {
            showToast("장착 중이거나 최고 등급(레전드) 카드는 조합할 수 없습니다.")
            return
        }
        _uiState.update { it.copy(selectedCombineUids = cur + uid) }
    }

    fun selectAllCombinableCards() {
        soundEngine.playClick()
        val combinable = _uiState.value.gameState.skills
            .filter { !it.equipped && GameCatalog.normalizeSkillGrade(it.grade) != "레전드" }
        val allIds = combinable.map { it.uid }
        _uiState.update { it.copy(selectedCombineUids = allIds) }
        if (allIds.isEmpty()) {
            showToast("조합 가능한 미장착 카드가 없습니다.")
        } else {
            val batches = combinable.groupBy { it.grade }.values.sumOf { it.size / 3 }
            showToast(
                if (batches > 0) {
                    "미장착 보유카드 ${allIds.size}장 선택 (동일 등급 ${batches}회 일괄 조합 가능)"
                } else {
                    "미장착 카드 ${allIds.size}장 선택 (같은 등급 3장 모이면 조합 가능)"
                }
            )
        }
    }

    fun clearCombineSelection() {
        soundEngine.playClick()
        _uiState.update { it.copy(selectedCombineUids = emptyList()) }
    }

    fun executeSkillCombine() {
        val ui = _uiState.value
        val (next, msg) = BaseballEngine.executeSkillCombine(ui.gameState, ui.selectedCombineUids)
        if (next != ui.gameState) soundEngine.playLevelUp() else soundEngine.playClick()
        val usedSet = (ui.gameState.skills.map { it.uid }.toSet() - next.skills.map { it.uid }.toSet())
        val remainingSelected = ui.selectedCombineUids.filter { it !in usedSet }
        _uiState.update { it.copy(gameState = next, selectedCombineUids = remainingSelected) }
        showToast(msg)
        persist(next)
    }

    fun buyEquipment(eqId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.buyEquipment(current, eqId)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun toggleEquipItem(eqId: String) {
        soundEngine.playClick()
        val next = BaseballEngine.toggleEquipItem(_uiState.value.gameState, eqId)
        _uiState.update { it.copy(gameState = next) }
        persist(next)
    }

    fun buyFacility(facId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.buyFacility(current, facId)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun upgradeCoreFacility(key: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.upgradeCoreFacility(current, key)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun buyInvestment(key: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.buyInvestment(current, key)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun runCoreFacilityTraining(key: String) {
        val current = _uiState.value.gameState
        val outcome = BaseballEngine.runCoreFacilityTraining(current, key)
        val isHs = current.player.leagueIdx <= 2
        when (outcome.soundHint) {
            BaseballEngine.TrainingSoundHint.LEVEL_UP -> soundEngine.playLevelUp()
            BaseballEngine.TrainingSoundHint.BAT_CRACK -> soundEngine.playBatCrack(isHomeRun = false, isHighSchool = isHs)
            BaseballEngine.TrainingSoundHint.MITT_POP -> soundEngine.playMittPop()
            BaseballEngine.TrainingSoundHint.CLICK -> soundEngine.playClick()
        }
        applyCareerTriggersAndSave(current, outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
    }

    fun runFanEvent(type: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.runFanEvent(current, type)
        if (next != current) soundEngine.playCrowdCheer(0.7f) else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun runRomanceTrainingEvent() {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.runRomanceTrainingEvent(current)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun runPartTimeJob(jobId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.runPartTimeJob(current, jobId)
        if (next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        persist(next)
    }

    fun openCreateModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showCreateModal = true, isInitialSetup = false) }
    }

    fun closeCreateModal() {
        if (_uiState.value.isInitialSetup) return
        soundEngine.playClick()
        _uiState.update { it.copy(showCreateModal = false) }
    }

    fun openNewsModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showNewsModal = true) }
    }

    fun closeNewsModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showNewsModal = false) }
    }

    fun openLeagueModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showLeagueModal = true) }
    }

    fun closeLeagueModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showLeagueModal = false) }
    }

    fun openNatRankPopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showNatRankPopup = true) }
    }

    fun closeNatRankPopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showNatRankPopup = false) }
    }

    fun moveToWorldLeague(trackId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.moveToWorldLeague(current, trackId)
        if (next != current) {
            soundEngine.playLevelUp()
            val alerts = collectMajorTransitionAlerts(current, next, msg)
            _uiState.update { it.copy(gameState = next, majorEventQueue = it.majorEventQueue + alerts) }
            showToast(msg)
            persist(next)
        } else {
            soundEngine.playClick()
            showToast(msg)
        }
    }

    fun openHallOfFameModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showHallOfFameModal = true) }
    }

    fun closeHallOfFameModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showHallOfFameModal = false) }
    }

    fun openFanVotePopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showFanVotePopup = true) }
    }

    fun closeFanVotePopup() {
        soundEngine.playClick()
        _uiState.update { it.copy(showFanVotePopup = false) }
    }

    fun previewSoundCue(cue: MatchSoundCue) {
        val state = _uiState.value.gameState
        if (!state.soundEnabled) {
            showToast("🔇 사운드가 음소거 상태입니다. 먼저 효과음을 켜주세요.")
            return
        }
        soundEngine.playMatchCue(cue, isHighSchool = state.player.leagueIdx <= 2)
    }

    fun openRetirementModal(isManual: Boolean = true) {
        soundEngine.playClick()
        _uiState.update {
            it.copy(
                showRetirementModal = true,
                retirementIsManual = isManual,
                retirementFinalized = false
            )
        }
    }

    fun closeRetirementModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showRetirementModal = false, retirementFinalized = false) }
    }

    fun negotiateContractExtension(option: String) {
        val current = _uiState.value.gameState
        val (next, accepted) = BaseballEngine.negotiateContractExtension(current, option)
        if (accepted) {
            soundEngine.playLevelUp()
            _uiState.update {
                it.copy(
                    gameState = next,
                    showRetirementModal = false,
                    retirementFinalized = false
                )
            }
            showToast("🔥 만 ${current.player.age}세 현역 연장 계약 체결! (팬 +15,000명)")
        } else {
            soundEngine.playClick()
            _uiState.update {
                it.copy(
                    gameState = next,
                    retirementFinalized = true
                )
            }
            showToast("💔 협상 결렬 · 명예의 전당 정산 심사로 이동합니다.")
        }
        persist(next)
    }

    fun finalizeRetirement() {
        val current = _uiState.value.gameState
        val archived = BaseballEngine.buildSeasonArchiveEntry(current)
        val nextArchive = if (archived != null) (current.careerArchive + archived).takeLast(30) else current.careerArchive
        val inducted = BaseballEngine.calcHofInductionScore(current) >= 300
        val next = current.copy(hofInducted = inducted, careerArchive = nextArchive)
        soundEngine.playLevelUp()
        _uiState.update {
            it.copy(
                gameState = next,
                retirementFinalized = true
            )
        }
        showToast(if (inducted) "👑 명예의 전당(HOF) 영구 헌액 확정!" else "🎖️ 위대한 현역 커리어 정산 완료!")
        persist(next)
    }

    fun openDeleteConfirmModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showDeleteConfirmModal = true) }
    }

    fun closeDeleteConfirmModal() {
        soundEngine.playClick()
        _uiState.update { it.copy(showDeleteConfirmModal = false) }
    }

    fun deleteCurrentCharacter() {
        val prev = _uiState.value.gameState
        val deletedSlotId = prev.activeSlotId
        val preservedSound = prev.soundEnabled
        val freshSlotId = "slot_${System.currentTimeMillis()}"
        val freshState = BaseballEngine.createDefaultState(slotId = freshSlotId).copy(soundEnabled = preservedSound)
        soundEngine.playClick()
        _uiState.update {
            it.copy(
                gameState = freshState,
                showDeleteConfirmModal = false,
                showCreateModal = true,
                matchSim = null,
                careerModalMode = null,
                selectedCombineUids = emptyList(),
                activeTab = MainTab.HOME
            )
        }
        showToast("🗑️ '${prev.player.name}' 캐릭터가 삭제되었습니다. 새 유망주를 생성하세요.")
        viewModelScope.launch {
            val remaining = repository.deleteSlotState(deletedSlotId)
            repository.saveGame(freshState)
            _uiState.update { it.copy(characterSlots = remaining) }
        }
    }

    fun requestTradeOrRelease() {
        val current = _uiState.value.gameState
        soundEngine.playClick()
        val window = BaseballEngine.getTransferWindowStatus(current)
        if (!window.isOpen) {
            showToast(window.reason)
            return
        }
        val isDraft = current.player.leagueIdx <= 2 || current.player.worldLeagueId in listOf("kr_hs", "kr_col", "jp_hs", "jp_col", "us_hs", "us_col")
        val offers = if (isDraft) {
            BaseballEngine.buildDraftOffers(current)
        } else {
            BaseballEngine.buildFreeAgentOffers(current)
        }
        _uiState.update {
            it.copy(
                careerModalMode = if (isDraft) "DRAFT" else "FA",
                careerModalForceOpen = true,
                activeOffers = offers,
                lastClauseProposal = null
            )
        }
        showToast(window.reason)
    }

    fun startManagerMode() {
        val current = _uiState.value.gameState
        val next = BaseballEngine.startManagerMode(current)
        soundEngine.playLevelUp()
        _uiState.update {
            it.copy(
                gameState = next,
                showRetirementModal = false,
                retirementFinalized = false,
                activeTab = MainTab.HOME
            )
        }
        showToast("👔 ${next.player.team} 구단주 겸 감독 부임 완료! 2회차를 시작합니다.")
        persist(next)
    }

    // ---- v25 ~ v27 신규 시스템 액션 ----

    private fun applyV25EngineAction(
        playLevelUp: Boolean = false,
        action: (GameState) -> Pair<GameState, String>
    ) {
        val current = _uiState.value.gameState
        val (next, msg) = action(current)
        if (playLevelUp && next != current) soundEngine.playLevelUp() else soundEngine.playClick()
        val alerts = if (next != current) collectMajorTransitionAlerts(current, next, msg) else emptyList()
        _uiState.update { it.copy(gameState = next, majorEventQueue = it.majorEventQueue + alerts) }
        showToast(msg)
        if (next != current) persist(next)
    }

    private fun collectMajorTransitionAlerts(
        prev: GameState,
        next: GameState,
        note: String? = null
    ): List<MajorEventAlert> {
        val list = mutableListOf<MajorEventAlert>()
        val baseId = "${System.currentTimeMillis()}_${next.date.year}_${next.date.month}_${next.date.day}"

        // 1. 국가대표 선발
        if (next.activeIntlEvent != null && next.activeIntlEvent != prev.activeIntlEvent) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_intl",
                    category = "국가대표 선발",
                    title = "🇰🇷 대한민국 야구 국가대표 발탁!",
                    message = "${next.player.name} 선수가 [${next.activeIntlEvent}] 대한민국 대표팀 최종 엔트리에 발탁되었습니다!\n다음 경기는 태극마크를 달고 국제대회로 치러집니다.",
                    emoji = "🇰🇷",
                    accentHex = 0xFF38BDF8L
                )
            )
        }

        // 2. 1군 등업 / 콜업 (고교·대학 제외)
        if (!BaseballEngine.isAmateurLeague(next) && prev.isFuturesLeague && !next.isFuturesLeague) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_callup",
                    category = "1군 등업 · 콜업",
                    title = "🚀 1군 정규 로스터 전격 등업!",
                    message = "${next.player.name} 선수가 ${next.player.team} 1군 정규 엔트리에 합류했습니다!\n(${if (next.player.role == "batter") "${next.battingOrder}번 타순 배치" else "1군 투수진 등록"})",
                    emoji = "🚀",
                    accentHex = 0xFFB4F51EL
                )
            )
        }

        // 3. 2군 강등 (고교·대학 제외)
        if (!BaseballEngine.isAmateurLeague(next) && !prev.isFuturesLeague && next.isFuturesLeague) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_demote",
                    category = "2군 강등 통보",
                    title = "📉 2군 퓨처스팀 강등 조정",
                    message = "최근 컨디션 및 성적 조정으로 ${next.player.team} 2군 퓨처스 로스터로 강등되었습니다.\n2군 경기에서 맹활약하거나 능력치를 높여 다시 1군에 복귀하세요!",
                    emoji = "📉",
                    accentHex = 0xFFFB7185L
                )
            )
        }

        // 4. 리그 이동 / 프로 계약 체결
        val trackChanged = prev.player.leagueIdx != next.player.leagueIdx || prev.player.worldLeagueId != next.player.worldLeagueId
        if (trackChanged && next.player.leagueIdx >= 3) {
            val trackName = GameCatalog.resolveWorldLeagueTrack(next).fullName
            list.add(
                MajorEventAlert(
                    id = "${baseId}_league",
                    category = "리그 승격 · 계약",
                    title = "✈️ ${next.player.team} (${trackName}) 합류!",
                    message = "${next.player.name} 선수가 ${trackName} 무대 [${next.player.team}] 구단과 계약을 확정하고 합류했습니다!",
                    emoji = "🏟️",
                    accentHex = 0xFF38BDF8L
                )
            )
        }

        // 5. 학년 진급
        if (next.player.gradeYear > prev.player.gradeYear) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_grade",
                    category = "진급 축하",
                    title = "🎓 고교 ${next.player.gradeYear}학년 진급!",
                    message = "새 시즌을 맞아 고교 ${next.player.gradeYear}학년으로 진급했습니다. 주전 에이스로 활약해 드래프트 평가를 높이세요!",
                    emoji = "🎓",
                    accentHex = 0xFF34D399L
                )
            )
        }

        // 6. 포스트시즌 진출 및 우승
        if (prev.activePostseasonStage == null && next.activePostseasonStage != null) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_ps_in",
                    category = "포스트시즌 진출",
                    title = "🔥 ${next.activePostseasonStage} 진출 확정!",
                    message = "${next.player.team}이(가) 정규 시즌을 돌파해 대망의 ${next.activePostseasonStage} 무대에 진출했습니다!",
                    emoji = "🔥",
                    accentHex = 0xFFFBBF24L
                )
            )
        }
        if (next.titles.size > prev.titles.size) {
            val latestTitle = next.titles.last()
            list.add(
                MajorEventAlert(
                    id = "${baseId}_champ",
                    category = "챔피언십 우승",
                    title = "🏆 $latestTitle 달성!",
                    message = "${next.player.team}과 ${next.player.name} 선수가 정상을 제패하며 위대한 우승 트로피를 들어 올렸습니다!",
                    emoji = "🏆",
                    accentHex = 0xFFFBBF24L
                )
            )
        }

        // 7. 타순 승격
        if (!prev.isFuturesLeague && !next.isFuturesLeague && next.player.role == "batter" && next.battingOrder < prev.battingOrder) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_order",
                    category = "타순 승격",
                    title = "📈 ${next.battingOrder}번 중심타선 승격!",
                    message = "최근 타격감을 인정받아 다음 경기부터 ${next.battingOrder}번 타순으로 전진 배치됩니다!",
                    emoji = "📈",
                    accentHex = 0xFF34D399L
                )
            )
        }

        // 8. 부상 발생 & 재활 완쾌
        if (prev.injuryWeeks == 0 && next.injuryWeeks > 0) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_inj",
                    category = "부상 경고",
                    title = "🚑 부상 발생 (${next.injuryWeeks}주 재활)",
                    message = "피로 누적으로 인해 ${next.injuryWeeks}주 진단 부상이 발생했습니다.\n재활 기간 동안 훈련이 중단되며, 확인 시 재활 기간을 자동으로 건너뛰어 다음 일정부터 복귀합니다.",
                    emoji = "🚑",
                    accentHex = 0xFFEF4444L
                )
            )
        } else if (prev.injuryWeeks > 0 && next.injuryWeeks == 0) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_recov",
                    category = "재활 완쾌",
                    title = "💪 부상 완쾌 · 그라운드 복귀!",
                    message = "${next.player.name} 선수가 부상을 털어내고 정상 컨디션으로 로스터에 복귀했습니다!",
                    emoji = "💪",
                    accentHex = 0xFF10B981L
                )
            )
        }

        // 9. 영구결번 / 공식 시상 / 올스타 선발 / 팬 마일스톤 / 에이징 커브
        if (prev.retiredNumberLabel == null && next.retiredNumberLabel != null) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_retired_num",
                    category = "구단 영구결번",
                    title = "👑 ${next.retiredNumberLabel} 영구결번 확정!",
                    message = "위대한 통산 성적과 팬들의 지지로 구단 역사에 길이 남을 영구결번 레전드로 공식 지정되었습니다!",
                    emoji = "👑",
                    accentHex = 0xFFFBBF24L
                )
            )
        }
        if (next.pitchingAwards.size > prev.pitchingAwards.size) {
            val latestAward = next.pitchingAwards.last()
            list.add(
                MajorEventAlert(
                    id = "${baseId}_award",
                    category = "공식 시즌 수상",
                    title = "🏅 [$latestAward] 수상 확정!",
                    message = "압도적인 시즌 성적과 팬투표 성원을 바탕으로 영예로운 개인 시상을 수상했습니다!",
                    emoji = "🏅",
                    accentHex = 0xFFFBBF24L
                )
            )
        }
        if (!prev.allStarSelected && next.allStarSelected) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_allstar",
                    category = "올스타전 선발",
                    title = "⭐ 올스타 베스트 라인업 발탁!",
                    message = "팬투표 상위권(${next.allStarVoteRank}위)에 오르며 리그 최고 인기 스타들이 모이는 올스타전에 선발되었습니다!",
                    emoji = "⭐",
                    accentHex = 0xFFFBBF24L
                )
            )
        }
        if (next.fanGoalLevel > prev.fanGoalLevel) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_fan",
                    category = "팬덤 마일스톤",
                    title = "📣 팬 목표 STAGE ${prev.fanGoalLevel} 달성!",
                    message = "팬덤 성장이 정점을 찍어 특별 스폰서 보너스와 동기부여 상승 보상을 획득했습니다!",
                    emoji = "📣",
                    accentHex = 0xFFFB7185L
                )
            )
        }
        // 특정 팬 수 돌파 시 홈 화면 팬 이벤트 팝업 발생
        val fanMilestones = listOf(2_000, 5_000, 10_000, 30_000, 100_000, 500_000, 1_000_000)
        val crossedMilestone = fanMilestones.lastOrNull { prev.fans < it && next.fans >= it }
        if (crossedMilestone != null) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_fan_ms_$crossedMilestone",
                    category = "팬 이벤트",
                    title = "💖 팬 ${GameCatalog.formatNumber(crossedMilestone)}명 돌파 기념 팬 이벤트!",
                    message = "응원해 주신 팬 여러분의 성원에 힘입어 특별 팬 사인회·미팅 이벤트가 성황리에 열렸습니다!",
                    emoji = "💖",
                    accentHex = 0xFFF472B6L
                )
            )
        }
        // 극악 확률 돌발 팬 이벤트 팝업
        val latestArticle = next.newsArchive.firstOrNull()
        val prevArticle = prev.newsArchive.firstOrNull()
        if (latestArticle != null && latestArticle.category == "돌발 팬이벤트" && latestArticle.title != prevArticle?.title) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_surprise_fan",
                    category = "돌발 팬이벤트",
                    title = latestArticle.title,
                    message = latestArticle.body,
                    emoji = "🎉",
                    accentHex = 0xFFF472B6L
                )
            )
        }
        if (next.player.age > prev.player.age && next.player.age >= 38 && note?.contains("에이징 커브") == true) {
            list.add(
                MajorEventAlert(
                    id = "${baseId}_aging",
                    category = "에이징 커브 안내",
                    title = "⏳ 만 ${next.player.age}세 베테랑 에이징 커브",
                    message = note,
                    emoji = "⏳",
                    accentHex = 0xFFFB923CL
                )
            )
        }
        return list
    }

    fun claimSponsorMission() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.claimSponsorMission(it) }

    fun restPitchingRotation() = applyV25EngineAction { BaseballEngine.restPitchingRotation(it) }

    fun toggleTwoWayMode() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.toggleTwoWayMode(it) }

    fun cyclePitchingRole() = applyV25EngineAction { BaseballEngine.cyclePitchingRole(it) }

    fun claimPitchingTitles() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.claimPitchingTitles(it) }

    fun toggleFuturesCallup() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.toggleFuturesCallup(it) }

    fun reinforceRosterAndChemistry() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.reinforceRosterAndChemistry(it) }

    fun runAllStarFanEvent() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.runAllStarFanEvent(it) }

    fun runMentoringSession() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.runMentoringSession(it) }

    fun negotiateAgentClause(mode: String) = applyV25EngineAction(playLevelUp = true) { BaseballEngine.negotiateAgentClause(it, mode) }

    fun designateRetiredNumber() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.designateRetiredNumber(it) }

    fun conductMediaInterview(stance: String) = applyV25EngineAction(playLevelUp = true) { BaseballEngine.conductMediaInterview(it, stance) }

    fun playRivalryDerby() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.playRivalryDerby(it) }

    fun rehabInjurySession() {
        val current = _uiState.value.gameState
        if (current.injuryWeeks > 0) {
            autoSkipRemainingRehab(current)
        } else {
            applyV25EngineAction(playLevelUp = true) { BaseballEngine.rehabInjurySession(it) }
        }
    }

    // ---- v28 ~ v30 신규 시스템 액션 ----

    fun claimOneTimeMission(missionId: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.claimOneTimeMission(it, missionId)
    }

    fun unlockHardcoreAchievement(achId: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.unlockHardcoreAchievement(it, achId)
    }

    fun activateFrontOfficeCareer(roleChoice: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.activateFrontOfficeCareer(it, roleChoice)
    }

    fun runFrontOfficeAction(actionType: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.runFrontOfficeAction(it, actionType)
    }

    fun runStadiumBusinessAction(bizType: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.runStadiumBusinessAction(it, bizType)
    }

    fun runFarmAndPickAction(action: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.runFarmAndPickAction(it, action)
    }

    fun playPostseasonSeriesGame() = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.playPostseasonSeriesGame(it)
    }

    fun generateHofInductionSpeech() = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.generateHofInductionSpeech(it)
    }

    fun executeFaCompAndSalaryCap(action: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.executeFaCompAndSalaryCap(it, action)
    }

    fun runYouthAcademyAction(action: String) = applyV25EngineAction(playLevelUp = true) {
        BaseballEngine.runYouthAcademyAction(it, action)
    }

    fun cycleLegend20Compare(step: Int) {
        soundEngine.playClick()
        val next = BaseballEngine.cycleLegend20Compare(_uiState.value.gameState, step)
        _uiState.update { it.copy(gameState = next) }
        persist(next)
    }

    fun startMultiUniverseCareer(originId: String) {
        stopAutoTraining()
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.startMultiUniverseCareer(current, originId)
        soundEngine.playLevelUp()
        _uiState.update {
            it.copy(
                gameState = next,
                showRetirementModal = false,
                retirementFinalized = false,
                activeTab = MainTab.HOME
            )
        }
        showToast(msg)
        persist(next)
    }

    fun saveCurrentToSlot() {
        val current = _uiState.value.gameState
        soundEngine.playLevelUp()
        viewModelScope.launch {
            repository.saveGame(current)
            val slots = repository.saveSlotState(current)
            _uiState.update { it.copy(characterSlots = slots) }
            showToast("✅ [${current.player.name}] 커리어 및 명예의 전당 기록이 저장되었습니다!")
        }
    }

    fun switchCharacterSlot(slotId: String) {
        val current = _uiState.value.gameState
        if (current.activeSlotId == slotId) {
            closeCreateModal()
            return
        }
        viewModelScope.launch {
            repository.saveSlotState(current)
            val target = repository.loadSlotState(slotId)
            if (target != null) {
                soundEngine.enabled = target.soundEnabled
                soundEngine.playLevelUp()
                repository.saveGame(target)
                val slots = repository.saveSlotState(target)
                _uiState.update {
                    it.copy(
                        gameState = target,
                        characterSlots = slots,
                        showCreateModal = false,
                        activeTab = MainTab.HOME,
                        selectedCombineUids = emptyList(),
                        matchSim = null,
                        careerModalMode = null
                    )
                }
                showToast("👤 ${target.player.name} (${target.player.team}) 슬롯으로 전환했습니다!")
            } else {
                soundEngine.playClick()
                showToast("해당 캐릭터 슬롯을 불러올 수 없습니다.")
            }
        }
    }

    fun createNewPlayer(
        name: String,
        role: String,
        pos: String,
        school: String,
        trait: String,
        jerseyNumber: Int = 7,
        initialStats: Map<String, Int>? = null,
        height: Int = 0,
        weight: Int = 0,
        battingThrowing: String = ""
    ) {
        val wasInitialSetup = _uiState.value.isInitialSetup
        val prev = _uiState.value.gameState
        val preservedSound = prev.soundEnabled
        val newSlotId = "slot_${System.currentTimeMillis()}"
        val safeJersey = jerseyNumber.coerceIn(1, 99)
        val next = BaseballEngine.createDefaultState(
            name = name,
            role = role,
            pos = pos,
            school = school,
            trait = trait,
            slotId = newSlotId,
            jerseyNumber = safeJersey,
            initialStats = initialStats,
            height = height,
            weight = weight,
            battingThrowing = battingThrowing
        ).copy(soundEnabled = preservedSound)
        soundEngine.enabled = preservedSound
        soundEngine.playLevelUp()
        _uiState.update {
            it.copy(
                gameState = next,
                showCreateModal = false,
                isInitialSetup = false,
                activeTab = MainTab.HOME,
                selectedCombineUids = emptyList(),
                matchSim = null,
                careerModalMode = null
            )
        }
        showToast("🎉 #${next.player.jerseyNumber} ${next.player.name} 생성 완료! [${next.almaMater} · ${next.player.traitName} · ${next.player.growthStyle}]")
        viewModelScope.launch {
            if (!wasInitialSetup) {
                repository.saveSlotState(prev)
            }
            repository.saveGame(next)
            val slots = repository.saveSlotState(next)
            _uiState.update { it.copy(characterSlots = slots) }
        }
    }

    fun exportSave(outputStream: OutputStream) {
        soundEngine.playClick()
        val state = _uiState.value.gameState
        viewModelScope.launch {
            val ok = repository.exportToStream(state, outputStream)
            showToast(if (ok) "세이브 파일이 저장되었습니다." else "세이브 내보내기에 실패했습니다.")
        }
    }

    fun importSave(inputStream: InputStream) {
        viewModelScope.launch {
            val loaded = repository.importFromStream(inputStream)
            if (loaded != null) {
                soundEngine.enabled = loaded.soundEnabled
                soundEngine.playLevelUp()
                val slots = repository.loadCharacterSlots(loaded)
                _uiState.update {
                    it.copy(
                        gameState = loaded,
                        characterSlots = slots,
                        activeTab = MainTab.HOME,
                        selectedCombineUids = emptyList(),
                        showHallOfFameModal = false
                    )
                }
                showToast("${loaded.player.name} 선수의 세이브 데이터를 불러왔습니다!")
            } else {
                soundEngine.playClick()
                showToast("올바르지 않은 세이브 파일입니다.")
            }
        }
    }

    private fun persist(state: GameState) {
        viewModelScope.launch {
            repository.saveGame(state)
            val slots = repository.saveSlotState(state)
            _uiState.update { it.copy(characterSlots = slots) }
        }
    }
}
