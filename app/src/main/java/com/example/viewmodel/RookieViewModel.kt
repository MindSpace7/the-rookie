package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
enum class GoalSubTab { MISSION, TROPHY, QUEST }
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
    val showNewsModal: Boolean = false,
    val showLeagueModal: Boolean = false,
    val showHallOfFameModal: Boolean = false,
    val showGachaModal: Boolean = false,
    val showRetirementModal: Boolean = false,
    val showDeleteConfirmModal: Boolean = false,
    val retirementIsManual: Boolean = false,
    val retirementFinalized: Boolean = false,
    val lastGachaDrawn: List<OwnedSkill> = emptyList(),
    val characterSlots: List<CharacterSlot> = emptyList(),
    val autoTrainingEnabled: Boolean = false,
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
            val activeState = if (loaded != null) {
                soundEngine.enabled = loaded.soundEnabled
                loaded
            } else {
                val fresh = BaseballEngine.createDefaultState()
                soundEngine.enabled = fresh.soundEnabled
                repository.saveGame(fresh)
                fresh
            }
            val slots = repository.loadCharacterSlots(activeState)
            _uiState.update { it.copy(isLoaded = true, gameState = activeState, characterSlots = slots) }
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
        if (st.date.daysToNextMatch <= 0) {
            showToast("🏟️ 경기 당일입니다! 경기를 먼저 완료하세요.")
            return
        }
        _uiState.update { it.copy(autoTrainingEnabled = true) }
        showToast("🤖 훈련 자동진행 모드 시작! 경기일(D-0)까지 랜덤으로 자동 진행됩니다.")
        autoTrainJob?.cancel()
        autoTrainJob = viewModelScope.launch {
            while (true) {
                delay(420L)
                val ui = _uiState.value
                if (!ui.autoTrainingEnabled) break
                val g = ui.gameState
                if (g.date.daysToNextMatch <= 0 ||
                    ui.matchSim != null ||
                    ui.careerModalMode != null ||
                    ui.showRetirementModal ||
                    ui.showCreateModal
                ) {
                    _uiState.update { it.copy(autoTrainingEnabled = false) }
                    if (g.date.daysToNextMatch <= 0) {
                        showToast("🏟️ 경기일(D-0)에 도달해 자동훈련을 종료했습니다!")
                    }
                    break
                }
                if (g.resources.hp < 22) {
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
        applyCareerTriggersAndSave(outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
    }

    fun restAndRecover() {
        soundEngine.playClick()
        val current = _uiState.value.gameState
        val outcome = BaseballEngine.restAndRecover(current)
        applyCareerTriggersAndSave(outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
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
        val isDraft = st.player.leagueIdx <= 2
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
        nextState: GameState,
        toast: String,
        triggerDraft: Boolean,
        triggerFA: Boolean
    ) {
        if (triggerDraft) {
            val offers = BaseballEngine.buildDraftOffers(nextState)
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    careerModalMode = "DRAFT",
                    careerModalForceOpen = true,
                    activeOffers = offers
                )
            }
        } else if (triggerFA) {
            val offers = BaseballEngine.buildFreeAgentOffers(nextState)
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    careerModalMode = "FA",
                    careerModalForceOpen = true,
                    activeOffers = offers
                )
            }
        } else if (nextState.mode == "PLAYER" && nextState.player.leagueIdx >= 3 && nextState.player.age >= 38 && nextState.date.month == 11 && nextState.date.day == 1) {
            _uiState.update {
                it.copy(
                    gameState = nextState,
                    showRetirementModal = true,
                    retirementIsManual = false,
                    retirementFinalized = false
                )
            }
        } else {
            _uiState.update { it.copy(gameState = nextState) }
        }
        showToast(toast)
        persist(nextState)
    }

    fun onMatchCardClick() {
        val st = _uiState.value.gameState
        if (st.date.daysToNextMatch > 0) {
            soundEngine.playClick()
            showToast("다음 경기까지 D-${st.date.daysToNextMatch} 남았습니다. 훈련이나 휴식으로 날짜를 진행하세요.")
            return
        }
        soundEngine.playCrowdCheer(0.6f)
        val initialSim = BaseballEngine.createInitialMatchSim(st)
        _uiState.update { it.copy(matchSim = initialSim) }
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
        _uiState.update { it.copy(gameState = updatedState, matchSim = finalSim) }
        persist(updatedState)
    }

    fun closeMatchModal() {
        soundEngine.playClick()
        matchTickerJob?.cancel()
        _uiState.update { it.copy(matchSim = null) }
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
            _uiState.update {
                it.copy(
                    gameState = res.state,
                    careerModalMode = null,
                    activeOffers = emptyList(),
                    lastClauseProposal = null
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
        val isDraft = _uiState.value.careerModalMode == "DRAFT"
        val (next, msg) = BaseballEngine.acceptContractOffer(
            _uiState.value.gameState,
            offer,
            agentExtraOption,
            isDraft = isDraft
        )
        _uiState.update {
            it.copy(gameState = next, careerModalMode = null, activeOffers = emptyList())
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
        if (target.equipped || target.grade == "SS") {
            showToast("장착 중이거나 최고 등급(SS) 카드는 조합할 수 없습니다.")
            return
        }
        _uiState.update { it.copy(selectedCombineUids = cur + uid) }
    }

    fun selectAllCombinableCards() {
        soundEngine.playClick()
        val combinable = _uiState.value.gameState.skills
            .filter { !it.equipped && it.grade != "SS" }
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
        applyCareerTriggersAndSave(outcome.newState, outcome.toast, outcome.triggerDraft, outcome.triggerFA)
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
        _uiState.update { it.copy(showCreateModal = true) }
    }

    fun closeCreateModal() {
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

    fun moveToWorldLeague(trackId: String) {
        val current = _uiState.value.gameState
        val (next, msg) = BaseballEngine.moveToWorldLeague(current, trackId)
        if (next != current) {
            soundEngine.playLevelUp()
            _uiState.update { it.copy(gameState = next) }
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
        if (current.player.leagueIdx < 4) {
            showToast("고교/대학 아마추어 리그는 시즌 종료 후 드래프트를 통해 프로 이적이 진행됩니다.")
            return
        }
        val offers = BaseballEngine.buildFreeAgentOffers(current)
        _uiState.update {
            it.copy(
                careerModalMode = "FA",
                careerModalForceOpen = true,
                activeOffers = offers,
                lastClauseProposal = null
            )
        }
        showToast("🔄 구단 프런트에 트레이드 및 이적 시장 개방을 공식 요청했습니다!")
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
        _uiState.update { it.copy(gameState = next) }
        showToast(msg)
        if (next != current) persist(next)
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

    fun rehabInjurySession() = applyV25EngineAction(playLevelUp = true) { BaseballEngine.rehabInjurySession(it) }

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
        _uiState.update { it.copy(gameState = next) }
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
        initialStats: Map<String, Int>? = null
    ) {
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
            initialStats = initialStats
        ).copy(soundEnabled = preservedSound)
        soundEngine.enabled = preservedSound
        soundEngine.playLevelUp()
        _uiState.update {
            it.copy(
                gameState = next,
                showCreateModal = false,
                activeTab = MainTab.HOME,
                selectedCombineUids = emptyList(),
                matchSim = null,
                careerModalMode = null
            )
        }
        showToast("🎲 출신 고교 [${next.almaMater}] 배정 · #${next.player.jerseyNumber} ${next.player.name} 생성 완료! (팬 0명 시작)")
        viewModelScope.launch {
            repository.saveSlotState(prev)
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
