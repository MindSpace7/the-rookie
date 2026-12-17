package com.example.data

import android.content.Context
import com.example.engine.BaseballEngine
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream

class SaveRepository(private val context: Context) {

    private val ioMutex = Mutex()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(GameState::class.java).indent("  ")
    private val slotListType = Types.newParameterizedType(List::class.java, CharacterSlot::class.java)
    private val slotListAdapter = moshi.adapter<List<CharacterSlot>>(slotListType).indent("  ")

    private val saveFileV2: File
        get() = File(context.filesDir, "the_rookie_v2_save.json")

    private val saveFileV1: File
        get() = File(context.filesDir, "the_rookie_v1_save.json")

    private val slotsIndexFile: File
        get() = File(context.filesDir, "the_rookie_character_slots.json")

    private fun slotFile(slotId: String): File {
        val safeId = slotId.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
        return File(context.filesDir, "the_rookie_slot_$safeId.json")
    }

    suspend fun loadGame(): GameState? = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            try {
                val target = when {
                    saveFileV2.exists() -> saveFileV2
                    saveFileV1.exists() -> saveFileV1
                    else -> return@withLock null
                }
                val raw = target.readText(Charsets.UTF_8)
                val parsed = adapter.fromJson(raw)
                if (parsed != null && parsed.stats.isNotEmpty()) {
                    migrateToV2(parsed)
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun saveGame(state: GameState) = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            saveGameLocked(state)
        }
    }

    private fun saveGameLocked(state: GameState) {
        try {
            val json = adapter.toJson(state)
            writeAtomically(saveFileV2, json)
        } catch (_: Exception) {
        }
    }

    suspend fun loadCharacterSlots(activeFallback: GameState? = null): List<CharacterSlot> =
        withContext(Dispatchers.IO) {
            ioMutex.withLock {
                try {
                    if (slotsIndexFile.exists()) {
                        val raw = slotsIndexFile.readText(Charsets.UTF_8)
                        val parsed = slotListAdapter.fromJson(raw)
                        if (!parsed.isNullOrEmpty()) {
                            return@withLock parsed
                        }
                    }
                } catch (_: Exception) {
                }
                if (activeFallback != null) {
                    val initialSlot = buildSlotSummary(activeFallback)
                    writeSlotInternal(activeFallback)
                    saveSlotsIndexInternal(listOf(initialSlot))
                    listOf(initialSlot)
                } else {
                    emptyList()
                }
            }
        }

    suspend fun saveSlotState(state: GameState): List<CharacterSlot> = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            saveSlotStateLocked(state)
        }
    }

    private fun saveSlotStateLocked(state: GameState): List<CharacterSlot> {
        val normalized = if (state.activeSlotId.isBlank()) {
            state.copy(activeSlotId = "slot_default")
        } else {
            state
        }
        writeSlotInternal(normalized)
        val summary = buildSlotSummary(normalized)
        val current = try {
            if (slotsIndexFile.exists()) {
                slotListAdapter.fromJson(slotsIndexFile.readText(Charsets.UTF_8)).orEmpty()
            } else emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val updated = (listOf(summary) + current.filterNot { it.slotId == summary.slotId })
            .sortedByDescending { it.updatedAt }
            .take(12)
        saveSlotsIndexInternal(updated)
        return updated
    }

    suspend fun loadSlotState(slotId: String): GameState? = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            try {
                val f = slotFile(slotId)
                if (!f.exists()) return@withLock null
                val parsed = adapter.fromJson(f.readText(Charsets.UTF_8))
                if (parsed != null && parsed.stats.isNotEmpty()) {
                    migrateToV2(parsed).copy(activeSlotId = slotId)
                } else null
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun deleteSlotState(slotId: String): List<CharacterSlot> = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            try {
                val f = slotFile(slotId)
                if (f.exists()) f.delete()
            } catch (_: Exception) {
            }
            val current = try {
                if (slotsIndexFile.exists()) {
                    slotListAdapter.fromJson(slotsIndexFile.readText(Charsets.UTF_8)).orEmpty()
                } else emptyList()
            } catch (_: Exception) {
                emptyList()
            }
            val updated = current.filterNot { it.slotId == slotId }
            saveSlotsIndexInternal(updated)
            updated
        }
    }

    private fun writeSlotInternal(state: GameState) {
        try {
            val f = slotFile(state.activeSlotId.ifBlank { "slot_default" })
            writeAtomically(f, adapter.toJson(state))
        } catch (_: Exception) {
        }
    }

    private fun saveSlotsIndexInternal(slots: List<CharacterSlot>) {
        try {
            writeAtomically(slotsIndexFile, slotListAdapter.toJson(slots))
        } catch (_: Exception) {
        }
    }

    private fun writeAtomically(target: File, content: String) {
        val tmp = File(context.filesDir, "${target.name}.tmp")
        tmp.writeText(content, Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            tmp.delete()
        }
    }

    private fun buildSlotSummary(state: GameState): CharacterSlot {
        val leagueName = GameCatalog.resolveWorldLeagueTrack(state).fullName
        return CharacterSlot(
            slotId = state.activeSlotId.ifBlank { "slot_default" },
            name = state.player.name,
            role = state.player.role,
            pos = state.player.pos,
            team = state.player.team,
            ovr = BaseballEngine.calculateOVR(state),
            leagueName = leagueName,
            jerseyNumber = state.player.jerseyNumber.coerceIn(1, 99),
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun exportToStream(state: GameState, outputStream: OutputStream): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val json = ioMutex.withLock { adapter.toJson(state) }
                outputStream.use { os ->
                    os.write(json.toByteArray(Charsets.UTF_8))
                }
                true
            } catch (_: Exception) {
                false
            }
        }

    suspend fun importFromStream(inputStream: InputStream): GameState? =
        withContext(Dispatchers.IO) {
            try {
                val raw = inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
                val parsed = adapter.fromJson(raw)
                if (parsed != null && parsed.stats.isNotEmpty()) {
                    val migrated = migrateToV2(parsed)
                    ioMutex.withLock {
                        saveGameLocked(migrated)
                        saveSlotStateLocked(migrated)
                    }
                    migrated
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        }

    companion object {
        fun migrateToV2(state: GameState): GameState {
            val skillById = GameCatalog.SKILL_BY_ID
            val upgradedSkills = state.skills.map { sk ->
                val refIcon = skillById[sk.id]?.icon ?: sk.icon
                if (sk.icon != refIcon) sk.copy(icon = refIcon) else sk
            }
            val standings = state.teamStandings.ifEmpty {
                BaseballEngine.buildInitialStandings(state.player.leagueIdx, state.player.team)
            }
            val trainings = state.currentTrainings.ifEmpty {
                BaseballEngine.generate4Trainings(state)
            }
            val archive = state.newsArchive.ifEmpty {
                GameCatalog.DEFAULT_NEWS_ARCHIVE
            }
            val defaultFacLevels = mapOf("batting" to 1, "pitching" to 1, "defense" to 1)
            val normalizedFacLevels = if (state.facilityLevels.isEmpty()) {
                defaultFacLevels
            } else {
                defaultFacLevels + state.facilityLevels.mapValues { (_, v) -> v.coerceIn(1, 5) }
            }
            val discoveredIds = if (state.discoveredSkillIds.isEmpty()) {
                upgradedSkills.map { it.id }.distinct()
            } else {
                (state.discoveredSkillIds + upgradedSkills.map { it.id }).distinct()
            }
            val refBonds = GameCatalog.INITIAL_BONDS.associateBy { it.id }
            val syncedBonds = if (state.bonds.isEmpty()) {
                GameCatalog.INITIAL_BONDS
            } else {
                state.bonds.map { bond ->
                    val ref = refBonds[bond.id]
                    val normalizedStatus = when {
                        bond.status == "결혼" || bond.status == "연애중" -> bond.status
                        bond.status.isBlank() || bond.status == "지인" -> ref?.status ?: "지인"
                        else -> bond.status
                    }
                    bond.copy(
                        status = normalizedStatus,
                        romanceable = bond.romanceable || (ref?.romanceable == true)
                    )
                }
            }
            val normalizedRelStatus = state.relationshipStatus.ifBlank { "싱글" }
            val normalizedFans = state.fans.coerceAtLeast(0)
            val normalizedJobs = state.partTimeJobs.ifEmpty { GameCatalog.INITIAL_PART_TIME_JOBS }
            val normalizedJersey = if (state.player.jerseyNumber in 1..99) state.player.jerseyNumber else 7
            val normalizedOrder = state.battingOrder.coerceIn(1, 9)
            val normalizedRivalName = when (state.rivalName) {
                "", "김도영" -> "김도윤"
                "안우진" -> "안우민"
                "문동주" -> "문동우"
                "윤영철" -> "윤영찬"
                "장현석" -> "장현준"
                "정우주" -> "정우진"
                else -> state.rivalName
            }
            val normalizedRivalOvr = if (state.rivalOvr <= 0) 63 else state.rivalOvr.coerceIn(1, 99)
            val normalizedInvestments = state.investments
            val normalizedMode = if (state.mode == "MANAGER") "MANAGER" else "PLAYER"
            val normalizedAlmaMater = state.almaMater.ifBlank { state.player.school.ifBlank { "휘문고" } }
            val normalizedProspectName = state.managerProspectName.ifBlank { "차세대 에이스" }
            val normalizedProspectOvr = if (state.managerProspectOvr <= 0) 64 else state.managerProspectOvr.coerceIn(1, 99)
            val normalizedWeatherName = state.weatherName.ifBlank { "맑음" }
            val normalizedWeatherIcon = state.weatherIcon.ifBlank { "☀️" }
            val normalizedVenue = state.venue.ifBlank { "구장 메인 그라운드" }
            val normalizedBuffId = if (state.activeBuffId != null && state.activeBuffId in GameCatalog.RANDOM_BUFFS_BY_ID) {
                state.activeBuffId
            } else {
                GameCatalog.RANDOM_BUFFS_DB.first().id
            }
            val safeLeagueIdx = if (state.player.leagueIdx in GameCatalog.LEAGUES.indices) state.player.leagueIdx else 4
            val rawSafeTeam = if (state.player.leagueIdx !in GameCatalog.LEAGUES.indices) {
                GameCatalog.LEAGUES[4].teams.first()
            } else {
                state.player.team
            }
            val safeTeam = GameCatalog.normalizeLegacyTeamName(rawSafeTeam)
            val normalizedWorldLeagueId = when {
                state.player.leagueIdx !in GameCatalog.LEAGUES.indices -> "kr_pro"
                state.player.worldLeagueId.isNotBlank() &&
                    (GameCatalog.WORLD_LEAGUE_ROADMAP.any { it.id == state.player.worldLeagueId } ||
                        state.player.worldLeagueId == "kr_2" ||
                        state.player.worldLeagueId == "us_aa" ||
                        state.player.worldLeagueId == "us_aaa") -> state.player.worldLeagueId
                safeLeagueIdx in 0..2 -> "kr_hs"
                safeLeagueIdx == 3 -> "kr_2"
                safeLeagueIdx == 4 -> "kr_pro"
                safeLeagueIdx == 5 -> "jp_pro"
                safeLeagueIdx == 6 -> "us_aaa"
                safeLeagueIdx == 7 -> "us_pro"
                else -> "kr_hs"
            }
            val normalizedBT = when (state.player.battingThrowing) {
                "우투양타", "우투좌타", "우투 좌타" -> "우투 좌타"
                "좌투좌타", "좌투우타", "우투우타" -> state.player.battingThrowing
                else -> "우투우타"
            }
            val defaultWorldRankings = mapOf("일본" to 5420, "미국" to 5180, "한국" to 4890, "대만" to 4610)
            val normalizedWorldRankings = if (state.worldRankings.isEmpty()) defaultWorldRankings else state.worldRankings
            val normalizedReinforcements = state.rosterReinforcements.ifEmpty {
                listOf("케이시 켈린 (SP)", "오스틴 딘즈 (1B)", "특급 불펜 보강 완료")
            }
            val normalizedOwnedFacilities = state.ownedFacilities
                .filter { it in GameCatalog.FACILITIES_BY_ID }
                .distinct()
            val migrated = state.copy(
                version = "2.0",
                player = state.player.copy(
                    leagueIdx = safeLeagueIdx,
                    team = safeTeam,
                    jerseyNumber = normalizedJersey,
                    worldLeagueId = normalizedWorldLeagueId,
                    battingThrowing = normalizedBT
                ),
                skills = upgradedSkills,
                ownedFacilities = normalizedOwnedFacilities,
                teamStandings = standings,
                currentTrainings = trainings,
                newsArchive = archive,
                activeSlotId = state.activeSlotId.ifBlank { "slot_default" },
                fans = normalizedFans,
                relationshipStatus = normalizedRelStatus,
                facilityLevels = normalizedFacLevels,
                discoveredSkillIds = discoveredIds,
                bonds = syncedBonds,
                partTimeJobs = normalizedJobs,
                battingOrder = normalizedOrder,
                rivalName = normalizedRivalName,
                rivalOvr = normalizedRivalOvr,
                investments = normalizedInvestments,
                mode = normalizedMode,
                almaMater = normalizedAlmaMater,
                isFuturesLeague = if (safeLeagueIdx <= 2 || normalizedWorldLeagueId in setOf("kr_hs", "kr_col", "jp_hs", "jp_col", "us_hs", "us_col")) false else state.isFuturesLeague,
                injuryWeeks = state.injuryWeeks.coerceAtLeast(0),
                slumpScore = state.slumpScore.coerceAtLeast(0),
                managerProspectName = normalizedProspectName,
                managerProspectOvr = normalizedProspectOvr,
                weatherName = normalizedWeatherName,
                weatherIcon = normalizedWeatherIcon,
                venue = normalizedVenue,
                activeBuffId = normalizedBuffId,
                activeBuffMonthsLeft = state.activeBuffMonthsLeft.coerceAtLeast(1),
                careerArchive = state.careerArchive,
                fanGoalLevel = state.fanGoalLevel.coerceAtLeast(1),
                trainingLevels = state.trainingLevels.mapValues { (_, v) -> v.coerceIn(1, 20) },
                trainingProgress = state.trainingProgress.mapValues { (_, v) -> v.coerceAtLeast(0) },
                sponsorMissionName = state.sponsorMissionName.ifBlank { "넥스트스포츠 테크" },
                worldRankings = normalizedWorldRankings,
                pitcherFatigue = state.pitcherFatigue.coerceIn(0, 100),
                pitcherRestDays = state.pitcherRestDays.coerceAtLeast(0),
                pitchingRole = state.pitchingRole.ifBlank { "SP" },
                teamChemistry = state.teamChemistry.coerceIn(40, 100),
                rosterReinforcements = normalizedReinforcements,
                allStarFanVotes = state.allStarFanVotes.coerceAtLeast(0),
                allStarVoteRank = state.allStarVoteRank.coerceAtLeast(1),
                allStarDerbyResult = state.allStarDerbyResult.ifBlank { "미참가" },
                mentoringSessions = state.mentoringSessions.coerceAtLeast(0),
                agentClauseType = state.agentClauseType.ifBlank { "기본 연봉 계약" },
                careerLevel = state.careerLevel.coerceAtLeast(1),
                careerExp = state.careerExp.coerceAtLeast(0),
                careerNextExp = state.careerNextExp.coerceAtLeast(3600),
                publicOpinion = state.publicOpinion.coerceIn(0, 100),
                clubTrust = state.clubTrust.coerceIn(0, 100),
                lastMediaHeadline = state.lastMediaHeadline.ifBlank { "개막 미디어데이 인터뷰 완료" },
                mediaInterviewCount = state.mediaInterviewCount.coerceAtLeast(0),
                rivalTeam = GameCatalog.normalizeLegacyTeamName(state.rivalTeam.ifBlank { "두온 베어킹스" }),
                derbyWins = state.derbyWins.coerceAtLeast(0),
                derbyStreak = state.derbyStreak.coerceAtLeast(0),
                lastDerbyBonus = state.lastDerbyBonus.ifBlank { "라이벌전 준비 완료" },
                investmentLevels = state.investmentLevels.mapValues { (_, v) -> v.coerceIn(0, 20) },
                frontOfficeRoleTitle = state.frontOfficeRoleTitle.ifBlank { "현역 선수 (미전환)" },
                ownedClubName = GameCatalog.normalizeLegacyTeamName(state.ownedClubName.ifBlank { safeTeam }),
                stadiumLevel = state.stadiumLevel.coerceIn(1, 5),
                merchRevenueMan = state.merchRevenueMan.coerceAtLeast(1000L),
                draftPickTokens = state.draftPickTokens.coerceAtLeast(0),
                farmProspects = state.farmProspects.ifEmpty {
                    listOf("김서훈급 강속구 유망주 (S급)", "문동우급 1선발 유망주 (A급)")
                },
                postseasonStage = state.postseasonStage.ifBlank { "와일드카드" },
                hofSpeechText = state.hofSpeechText.ifBlank { "명예의전당 헌액 판정 후 연설문이 자동 생성됩니다." },
                salaryCapLimitMan = state.salaryCapLimitMan.coerceAtLeast(60000L),
                currentPayrollMan = state.currentPayrollMan.coerceAtLeast(20000L),
                protectedCount = state.protectedCount.coerceIn(10, 30),
                lastFaCompLog = state.lastFaCompLog.ifBlank { "샐러리캡 여유 확보 · 보호선수 20인 확정" },
                academyName = state.academyName.ifBlank { "${state.player.name} 베이스볼 아카데미" },
                academyLevel = state.academyLevel.coerceIn(1, 5),
                academyDisciples = state.academyDisciples.ifEmpty {
                    listOf(AcademyDisciple("서준호 (18세 · 유격수)", "S급 제자", "드래프트 대기"))
                },
                legends20Index = if (GameCatalog.LEGENDS_20_DB.isNotEmpty()) {
                    ((state.legends20Index % GameCatalog.LEGENDS_20_DB.size) + GameCatalog.LEGENDS_20_DB.size) % GameCatalog.LEGENDS_20_DB.size
                } else 0,
                selectedUniverseOrigin = state.selectedUniverseOrigin.ifBlank { normalizedWorldLeagueId },
                yearStartStats = state.yearStartStats.ifEmpty { state.stats.toMap() },
                yearlyStatHistory = state.yearlyStatHistory
            )
            return BaseballEngine.syncAutoInvestments(migrated).first
        }
    }
}
