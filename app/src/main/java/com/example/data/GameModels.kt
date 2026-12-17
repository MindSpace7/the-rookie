package com.example.data

import com.example.audio.MatchSoundCue
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GameState(
    val version: String = "2.0",
    val soundEnabled: Boolean = true,
    val player: PlayerProfile = PlayerProfile(),
    val date: GameDate = GameDate(),
    val resources: Resources = Resources(),
    val stats: Map<String, Int> = emptyMap(),
    val statExp: Map<String, Int> = emptyMap(),
    val pitches: List<PitchType> = emptyList(),
    val skills: List<OwnedSkill> = emptyList(),
    val equippedItems: Map<String, String?> = emptyMap(),
    val ownedItems: List<String> = emptyList(),
    val ownedFacilities: List<String> = emptyList(),
    val bonds: List<BondPerson> = emptyList(),
    val trophies: List<TrophyItem> = emptyList(),
    val claimedQuestIds: List<Int> = emptyList(),
    val bonusQuests: List<QuestDefinition> = emptyList(),
    val missions: List<MissionItem> = emptyList(),
    val seasonStats: PlayerSeasonStats = PlayerSeasonStats(),
    val careerStats: PlayerSeasonStats = PlayerSeasonStats(),
    val gameLogs: List<GameLogEntry> = emptyList(),
    val newsHeadline: String = "전국 고교야구 주말리그 개막 임박!",
    val newsArchive: List<NewsArticle> = emptyList(),
    val currentTrainings: List<TrainingOption> = emptyList(),
    val teamStandings: List<TeamStanding> = emptyList(),
    val draftedYear: Int? = null,
    val lastFaProcessedYear: Int? = null,
    val activeIntlEvent: String? = null,
    val activePostseasonStage: String? = null,
    val goldMedals: Int = 0,
    val hofScore: Int = 0,
    val titles: List<String> = emptyList(),
    val activeSlotId: String = "slot_default",
    val fans: Int = 0,
    val relationshipStatus: String = "싱글",
    val spouseName: String? = null,
    val facilityLevels: Map<String, Int> = mapOf(
        "batting" to 1,
        "pitching" to 1,
        "defense" to 1
    ),
    val discoveredSkillIds: List<String> = emptyList(),
    val partTimeJobs: List<PartTimeJob> = emptyList(),
    val isFuturesLeague: Boolean = false,
    val battingOrder: Int = 4,
    val rivalName: String = "김도윤",
    val rivalOvr: Int = 63,
    val investments: Map<String, Boolean> = emptyMap(),
    val mode: String = "PLAYER", // "PLAYER" | "MANAGER"
    val almaMater: String = "휘문고",
    val injuryWeeks: Int = 0,
    val slumpScore: Int = 0,
    val hofInducted: Boolean = false,
    val managerProspectName: String = "차세대 에이스",
    val managerProspectOvr: Int = 64,
    val weatherName: String = "맑음",
    val weatherIcon: String = "☀️",
    val venue: String = "구장 메인 그라운드",
    val activeBuffId: String? = "sharp_eye",
    val activeBuffMonthsLeft: Int = 1,
    val careerArchive: List<SeasonArchiveEntry> = emptyList(),
    val fanGoalLevel: Int = 1,
    // Per-training Lv.1~Lv.5 progression (3 completions -> level up)
    val trainingLevels: Map<String, Int> = emptyMap(),
    val trainingProgress: Map<String, Int> = emptyMap(),
    // v25~v27 features (Moshi default-safe)
    val sponsorMissionName: String = "넥스트스포츠 테크",
    val sponsorMissionClaimed: Boolean = false,
    val worldRankings: Map<String, Int> = mapOf(
        "일본" to 5420,
        "미국" to 5180,
        "한국" to 4890,
        "대만" to 4610
    ),
    val pitcherFatigue: Int = 0,
    val pitcherRestDays: Int = 4,
    val pitchingRole: String = "SP",
    val twoWayEnabled: Boolean = false,
    val pitchingAwards: List<String> = emptyList(),
    val teamChemistry: Int = 82,
    val rosterReinforcements: List<String> = listOf("케이시 켈린 (SP)", "오스틴 딘즈 (1B)", "특급 불펜 보강 완료"),
    val allStarFanVotes: Int = 485200,
    val allStarVoteRank: Int = 2,
    val allStarSelected: Boolean = false,
    val allStarDerbyResult: String = "미참가",
    val mentoringSessions: Int = 0,
    val agentClauseType: String = "기본 연봉 계약",
    val incentiveActive: Boolean = false,
    val optOutUnlocked: Boolean = false,
    val retiredNumberLabel: String? = null,
    // v28 features (Moshi default-safe)
    val careerLevel: Int = 1,
    val careerExp: Int = 0,
    val careerNextExp: Int = 3600,
    val publicOpinion: Int = 74,
    val clubTrust: Int = 78,
    val lastMediaHeadline: String = "개막 미디어데이 인터뷰 완료",
    val mediaInterviewCount: Int = 0,
    val rivalTeam: String = "두온 베어킹스",
    val derbyWins: Int = 1,
    val derbyStreak: Int = 1,
    val lastDerbyBonus: String = "더비 승리 팬 +220",
    val investmentLevels: Map<String, Int> = emptyMap(),
    // v28~v30 cumulative features (Moshi default-safe)
    val oneTimeMissionsClaimed: List<String> = emptyList(),
    val unlockedAchievementIds: List<String> = emptyList(),
    val frontOfficeActive: Boolean = false,
    val frontOfficeRoleTitle: String = "현역 선수 (미전환)",
    val clubBudgetMan: Long = 85000L,
    val ownedClubName: String = "",
    val stadiumLevel: Int = 1,
    val merchRevenueMan: Long = 4200L,
    val draftPickTokens: Int = 2,
    val farmProspects: List<String> = listOf("김서훈급 강속구 유망주 (S급)", "문동우급 1선발 유망주 (A급)"),
    val foRookiePicks: List<String> = emptyList(),
    val foForeignSignings: List<String> = emptyList(),
    val championshipsAsOwner: Int = 0,
    val postseasonStage: String = "와일드카드",
    val postseasonWins: Int = 0,
    val postseasonLosses: Int = 0,
    val postseasonChampionships: Int = 0,
    val postseasonMvp: String = "미정",
    val hofSpeechText: String = "명예의전당 헌액 판정 후 연설문이 자동 생성됩니다.",
    val careerMoments: List<String> = emptyList(),
    val salaryCapLimitMan: Long = 120000L,
    val currentPayrollMan: Long = 78000L,
    val protectedCount: Int = 20,
    val compPlayersReleased: List<String> = emptyList(),
    val lastFaCompLog: String = "샐러리캡 여유 42,000만 원 · 보호선수 20인 확정",
    val academyFounded: Boolean = false,
    val academyName: String = "",
    val academyLevel: Int = 1,
    val academyDisciples: List<AcademyDisciple> = emptyList(),
    val legends20Index: Int = 0,
    val selectedUniverseOrigin: String = "kr_hs",
    val yearStartStats: Map<String, Int> = emptyMap(),
    val yearlyStatHistory: List<YearlyStatSnapshot> = emptyList(),
    val pendingContract: PendingContractOffer? = null,
    val seasonCompletedYear: Int? = null
)

@JsonClass(generateAdapter = true)
data class PendingContractOffer(
    val effectiveYear: Int,
    val leagueIdx: Int,
    val worldLeagueId: String,
    val team: String,
    val contractYears: Int,
    val salary: Long,
    val contractOptions: List<String> = emptyList(),
    val isFuturesLeague: Boolean = false,
    val battingOrder: Int = 4,
    val isDraft: Boolean = false,
    val bonus: Long = 0L
)

@JsonClass(generateAdapter = true)
data class CharacterSlot(
    val slotId: String,
    val name: String,
    val role: String,
    val pos: String,
    val team: String,
    val ovr: Int,
    val leagueName: String = "고교 1학년 주말리그",
    val jerseyNumber: Int = 7,
    val updatedAt: Long = 0L
)

@JsonClass(generateAdapter = true)
data class NewsArticle(
    val category: String,
    val title: String,
    val body: String,
    val dateStr: String = ""
)

@JsonClass(generateAdapter = true)
data class PlayerProfile(
    val name: String = "이제한",
    val role: String = "batter", // "batter" | "pitcher"
    val pos: String = "1B",
    val school: String = "덕상고",
    val team: String = "덕상고",
    val gradeYear: Int = 1,
    val age: Int = 17,
    val height: Int = 178,
    val weight: Int = 73,
    val fameRank: String = "야구부 막내",
    val famePoints: Int = 10,
    val academic: String = "F",
    val injuryRisk: String = "정상",
    val outlook: String = "기회가 오는 날에 나간다",
    val leagueIdx: Int = 0,
    val contractYears: Int = 3,
    val salary: Long = 0L,
    val contractOptions: List<String> = emptyList(),
    val jerseyNumber: Int = 7,
    val worldLeagueId: String = "kr_hs",
    val traitId: String = "balanced",
    val traitName: String = "밸런스 루키",
    val traitGrade: String = "A",
    val traitEffect: String = "전 능력치 균형 +1",
    val schoolBonusLabel: String = "기본 균형 훈련",
    val schoolTrainingBonusPct: Int = 0,
    val bodyType: String = "균형 체형",
    val growthStyle: String = "5툴 밸런스형",
    val growthStyleBonus: String = "전 능력치 균형 성장",
    val battingThrowing: String = "우투우타"
)

data class RoleTraitDefinition(
    val id: String,
    val role: String, // "batter" | "pitcher"
    val name: String,
    val grade: String, // "SS" | "S" | "A"
    val effect: String,
    val statBonuses: Map<String, Int>
)

data class SchoolBonusDefinition(
    val school: String,
    val archetype: String,
    val effectLabel: String,
    val statBonuses: Map<String, Int>,
    val trainingBonusPct: Int
)

data class BodyGrowthProfile(
    val bmi: Double,
    val bodyType: String,
    val growthStyle: String,
    val bonusLabel: String,
    val statBonuses: Map<String, Int>
)

@JsonClass(generateAdapter = true)
data class GameDate(
    val year: Int = 2026,
    val month: Int = 3,
    val day: Int = 8,
    val dow: Int = 0,
    val timeSlot: String = "야간", // "주간" | "야간"
    val draftDday: Int = 926,
    val daysToNextMatch: Int = 7,
    val nextMatchDateStr: String = "3/15 · 2경기",
    val nextOpponent: String = "휘문고"
)

@JsonClass(generateAdapter = true)
data class Resources(
    val money: Long = 35000L,
    val dia: Int = 10,
    val hp: Int = 75,
    val maxHp: Int = 100,
    val motivation: Int = 100,
    val condition: Int = 99,
    val rerollLeft: Int = 2
)

@JsonClass(generateAdapter = true)
data class PitchType(
    val name: String,
    val tag: String,
    val grade: String,
    val mastery: Int
)

@JsonClass(generateAdapter = true)
data class OwnedSkill(
    val id: String,
    val name: String,
    val grade: String,
    val type: String, // "action" | "income" | "train"
    val stat: String,
    val value: Int,
    val condition: String,
    val uid: String,
    val icon: String = "bat_hit",
    val equipped: Boolean = false
)

@JsonClass(generateAdapter = true)
data class BondPerson(
    val id: String,
    val name: String,
    val role: String,
    val aff: Int,
    val maxAff: Int = 100,
    val bonusDesc: String,
    val status: String = "지인",
    val romanceable: Boolean = false
)

data class CoreFacilityDefinition(
    val key: String,
    val name: String,
    val stats: List<String>,
    val desc: String,
    val hpDelta: Int = -20,
    val motiDelta: Int = 4,
    val condDelta: Int = -3
)

@JsonClass(generateAdapter = true)
data class PartTimeJob(
    val id: String,
    val name: String,
    val level: Int = 1,
    val exp: Int = 0,
    val basePay: Long,
    val hpDelta: Int,
    val motiDelta: Int,
    val condDelta: Int,
    val reqStat: String,
    val desc: String
)

data class TransferWindowStatus(
    val isOpen: Boolean,
    val reason: String
)

data class FandomTierInfo(
    val tierName: String,
    val sponsorBonus: Long,
    val nextTarget: Int
)

data class ContractClauseOption(
    val id: String,
    val label: String,
    val difficultyPct: Int
)

data class ClauseProposalResult(
    val fullyAccepted: Boolean,
    val acceptedClauses: List<String>,
    val rejectedClauses: List<String>,
    val counterSalary: Long,
    val acceptProbPct: Int,
    val message: String
)

data class IntlTournamentSchedule(
    val id: String,
    val name: String,
    val shortName: String,
    val month: Int,
    val cycleLabel: String,
    val eligibleLabel: String,
    val minOvr: Int,
    val rewardMoney: Long,
    val rewardExp: Int,
    val desc: String
)

data class InvestmentDefinition(
    val key: String,
    val name: String,
    val cost: Long,
    val reqOvr: Int,
    val desc: String,
    val reqFans: Int = 0,
    val stepOvr: Int = 8,
    val stepFans: Int = 2000,
    val maxLevel: Int = 5
)

data class WeatherOption(
    val name: String,
    val icon: String,
    val skyTopHex: Long,
    val skyBottomHex: Long
)

data class RandomBuffDefinition(
    val id: String,
    val label: String,
    val statKey: String,
    val delta: Int
)

data class SubStats(
    val exitVelo: Int,
    val eyeDiscipline: Int,
    val fastballVelo: Int,
    val breakingBall: Int,
    val rangeFactor: Int,
    val armStrength: Int,
    val stealSense: Int,
    val clutchFocus: Int
)

data class KoreanPoolPlayer(
    val name: String,
    val league: String,
    val team: String,
    val ovr: Int,
    val ops: Double,
    val war: Double,
    val pos: String = ""
)

data class NationalRankingEntry(
    val rank: Int,
    val name: String,
    val league: String,
    val team: String,
    val ovr: Int,
    val ops: Double,
    val war: Double,
    val score: Double,
    val isMe: Boolean,
    val pos: String = "",
    val statSummary: String = "",
    val isPitcher: Boolean = false,
    val statCol1: String = "",
    val statCol2: String = "",
    val statCol3: String = ""
)

data class WorldLeagueTrackItem(
    val id: String,
    val country: String,
    val countryFlag: String,
    val shortName: String,
    val fullName: String,
    val gradeLabel: String,
    val gamesPerSeason: Int,
    val scaleLabel: String,
    val reqOvr: Int,
    val targetLeagueIdx: Int,
    val teams: List<String>
)

@JsonClass(generateAdapter = true)
data class TrophyItem(
    val id: String,
    val name: String,
    val desc: String,
    val exp: Int,
    val unlocked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class MissionItem(
    val id: String,
    val type: String,
    val title: String,
    val key: String,
    val target: Int,
    val current: Int = 0,
    val exp: Int,
    val card: Boolean = false,
    val claimed: Boolean = false
)

@JsonClass(generateAdapter = true)
data class QuestDefinition(
    val id: Int,
    val title: String,
    val statKey: String,
    val target: Int,
    val exp: Int,
    val cardReward: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PlayerSeasonStats(
    val games: Int = 0,
    val pa: Int = 0,
    val ab: Int = 0,
    val hits: Int = 0,
    val doubles: Int = 0,
    val triples: Int = 0,
    val hr: Int = 0,
    val rbi: Int = 0,
    val runs: Int = 0,
    val bb: Int = 0,
    val soBat: Int = 0,
    val sb: Int = 0,
    val sf: Int = 0,
    // 투수 기록
    val wins: Int = 0,
    val losses: Int = 0,
    val saves: Int = 0,
    val holds: Int = 0,
    val ipOuts: Int = 0,
    val ha: Int = 0,
    val hra: Int = 0,
    val er: Int = 0,
    val runsAllowed: Int = 0,
    val bbPit: Int = 0,
    val hbpPit: Int = 0,
    val soPit: Int = 0,
    val pitchesThrown: Int = 0,
    // 누적 메타
    val trains: Int = 0,
    val moneyEarned: Long = 0L
)

@JsonClass(generateAdapter = true)
data class GameLogEntry(
    val date: String,
    val opponent: String,
    val result: String,
    val summary: String
)

@JsonClass(generateAdapter = true)
data class SeasonArchiveEntry(
    val year: Int,
    val age: Int,
    val leagueName: String,
    val teamName: String,
    val games: Int,
    val avg: String,
    val hits: Int,
    val hr: Int,
    val rbi: Int,
    val era: String
)

@JsonClass(generateAdapter = true)
data class YearlyStatSnapshot(
    val year: Int = 2026,
    val gains: Map<String, Int> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class TrainingOption(
    val title: String,
    val desc: String,
    val stats: List<String> = emptyList(),
    val hpDelta: Int = 0,
    val mot: Int = 0,
    val cond: Int = 0,
    val lv: Int = 1,
    val prog: Int = 0,
    val reqXp: Int = 100,
    val money: Long = 0L,
    val isEvent: Boolean = false,
    val bondId: String? = null
)

@JsonClass(generateAdapter = true)
data class TeamStanding(
    val teamName: String,
    val wins: Int = 0,
    val losses: Int = 0
)

data class LeagueBatterLeader(
    val rank: Int,
    val name: String,
    val team: String,
    val pos: String,
    val avg: String,
    val hr: Int,
    val rbi: Int,
    val ops: String,
    val isMe: Boolean = false,
    val ab: Int = 0,
    val hits: Int = 0,
    val runs: Int = 0,
    val sb: Int = 0,
    val wrcPlus: Int = 100,
    val war: Double = 0.0
)

data class LeaguePitcherLeader(
    val rank: Int,
    val name: String,
    val team: String,
    val role: String,
    val wins: Int,
    val losses: Int,
    val era: String,
    val so: Int,
    val isMe: Boolean = false,
    val ip: String = "0.0",
    val whip: String = "1.20",
    val saves: Int = 0,
    val holds: Int = 0,
    val runsAllowed: Int = 0,
    val saGu: Int = 0,
    val k9: String = "7.5",
    val war: Double = 0.0
)

data class DraftProspectEntry(
    val rank: Int,
    val name: String,
    val team: String,
    val pos: String,
    val ovr: Int,
    val roundLabel: String,
    val score: Double,
    val isMe: Boolean = false,
    val projectedGrade: String = "B",
    val statSummary: String = "",
    val isPitcher: Boolean = false,
    val statCol1: String = "",
    val statCol2: String = "",
    val statCol3: String = ""
)

@JsonClass(generateAdapter = true)
data class AcademyDisciple(
    val name: String,
    val grade: String,
    val status: String
)

data class OneTimeMissionDef(
    val id: String,
    val title: String,
    val reqType: String,
    val reqVal: Int,
    val rewardExp: Int,
    val rewardFans: Int
)

data class HardcoreAchievementDef(
    val id: String,
    val title: String,
    val desc: String,
    val reqType: String,
    val reqVal: Int,
    val titleBadge: String,
    val rewardExp: Int,
    val rewardFans: Int,
    val role: String = "all"
)

data class AllStarFanVoteEntry(
    val rank: Int,
    val name: String,
    val team: String,
    val pos: String,
    val votes: Int,
    val ovr: Int,
    val isMe: Boolean = false
)

data class Legend20Entry(
    val name: String,
    val league: String,
    val stats: String,
    val note: String
)

data class MultiUniversePreset(
    val id: String,
    val label: String,
    val leagueTrackId: String
)

data class LeagueDefinition(
    val id: String,
    val name: String,
    val tier: Int,
    val country: String,
    val salary: Long,
    val teams: List<String>
)

data class StatDefinition(
    val key: String,
    val name: String
)

data class FacilityDefinition(
    val id: String,
    val name: String,
    val price: Long,
    val bonusExp: Int,
    val target: String,
    val desc: String
)

data class EquipmentDefinition(
    val id: String,
    val slot: String,
    val role: String, // "batter" | "pitcher" | "all"
    val name: String,
    val grade: String,
    val price: Long,
    val bonus: Map<String, Int>
)

data class SkillCardTemplate(
    val id: String,
    val name: String,
    val grade: String,
    val type: String,
    val stat: String,
    val value: Int,
    val condition: String,
    val icon: String = "bat_hit"
)

data class RadarAxis(
    val label: String,
    val value: Int
)

data class TeamBrand(
    val icon: String,
    val accentHex: Long,
    val secondaryHex: Long = 0xFF0F172AL,
    val code: String = "PRO",
    val style: String = "defense", // "power" | "speed" | "defense"
    val motif: String = "shield",
    val bannerText: String = ""
)

data class TournamentStageInfo(
    val stage: String,
    val name: String,
    val period: String,
    val desc: String
)

data class ContractOffer(
    val id: String,
    val leagueIdx: Int,
    val team: String,
    val round: String,
    val bonus: Long,
    val salary: Long,
    val options: List<String>,
    val emblem: String = "⚾",
    val accentHex: Long = 0xFF2563EBL,
    val secondaryHex: Long = 0xFF0F172AL,
    val clubCode: String = "PRO"
)

data class HeroMatchState(
    val pitches: Int = 0,
    val stamina: Float = 100f,
    val condition: Int = 99,
    val so: Int = 0,
    val bb: Int = 0,
    val ha: Int = 0,
    val hra: Int = 0,
    val er: Int = 0,
    val ipOuts: Int = 0,
    val pa: Int = 0,
    val ab: Int = 0,
    val hits: Int = 0,
    val doubles: Int = 0,
    val triples: Int = 0,
    val hr: Int = 0,
    val rbi: Int = 0,
    val walks: Int = 0,
    val soBat: Int = 0,
    val sb: Int = 0,
    val cs: Int = 0,
    val lastResult: String = "대기 중"
)

data class MatchPlayLog(
    val text: String,
    val kind: String = "" // "" | "hero-event" | "score-event"
)

data class LineupPlayer(
    val pos: String,
    val name: String,
    val yr: String,
    val avg: Double,
    val lastTag: String = "0-0",
    val isHero: Boolean = false,
    val todayAb: Int = 0,
    val todayHits: Int = 0
)

data class PlateHistoryPill(
    val label: String,
    val type: String = "" // "" | "hr" | "hit" | "bb" | "out"
)

data class MatchSimState(
    val inning: Int = 1,
    val isBottom: Boolean = false,
    val balls: Int = 0,
    val strikes: Int = 0,
    val outs: Int = 0,
    val bases: List<Boolean> = listOf(false, false, false),
    val myScore: Int = 0,
    val oppScore: Int = 0,
    val myHits: Int = 0,
    val oppHits: Int = 0,
    val myErrors: Int = 0,
    val oppErrors: Int = 0,
    val myWalks: Int = 0,
    val oppWalks: Int = 0,
    val awayInnings: List<Int> = List(9) { 0 },
    val homeInnings: List<Int> = List(9) { 0 },
    val awayLineup: List<LineupPlayer> = emptyList(),
    val homeLineup: List<LineupPlayer> = emptyList(),
    val awayBatterIdx: Int = 0,
    val homeBatterIdx: Int = 0,
    val recentPills: List<PlateHistoryPill> = emptyList(),
    val myTodayBadges: List<PlateHistoryPill> = emptyList(),
    val lastPlayBanner: String = "경기 준비 완료",
    val autoPlay: Boolean = true,
    val finished: Boolean = false,
    val hero: HeroMatchState = HeroMatchState(),
    val myTeam: String = "",
    val oppTeam: String = "",
    val myTeamOvr: Int = 50,
    val oppTeamOvr: Int = 50,
    val leagueName: String = "",
    val oppPitcherName: String = "상대 에이스",
    val oppPitcherVel: Int = 62,
    val oppPitcherCtrl: Int = 60,
    val oppPitcherEra: String = "3.10",
    val myPitcherName: String = "선발 에이스",
    val myPitcherEra: String = "3.40",
    val myStaffOuts: Int = 0,
    val myStaffPitches: Int = 0,
    val myStaffSo: Int = 0,
    val oppPitcherOuts: Int = 0,
    val oppPitcherPitches: Int = 0,
    val oppPitcherSo: Int = 0,
    val batterLog: String = "타석 준비 완료: 노림수를 설정하고 투구를 기다립니다.",
    val pitcherLog: String = "투구 분석: 포심 패스트볼과 변화구 위주 배합",
    val lastPitchType: String = "포심",
    val lastPitchCourse: String = "한가운데",
    val lastPitchZoneIdx: Int = 4,
    val lastPitchSpeedKmh: Int = 144,
    val ballAnimActive: Boolean = false,
    val ballAnimType: String = "hit", // "pitch" | "hit" | "triple" | "hr" | "strike" | "out"
    val lastSoundCue: MatchSoundCue? = null,
    val logs: List<MatchPlayLog> = emptyList(),
    val summaryStr: String = "",
    val expGained: Int = 0,
    val raisedStats: List<String> = emptyList(),
    val matchPay: Long = 0L,
    val manualBoost: String? = null, // "power" | "contact" | "fastball" | "slider"
    val postMatchInterviewMsg: String? = null,
    val activeTriggeredSkills: List<TriggeredSkillInfo> = emptyList()
)

data class TriggeredSkillInfo(
    val uid: String,
    val id: String,
    val name: String,
    val grade: String,
    val triggerLabel: String, // "상시" | "상황" | "코스/구종" | "상성"
    val motif: String,        // "diamond" | "bat" | "seam" | "shield"
    val icon: String,
    val effectText: String,
    val condition: String,
    val isActivatedNow: Boolean = false
)

data class MajorEventAlert(
    val id: String,
    val category: String,
    val title: String,
    val message: String,
    val emoji: String = "📢",
    val accentHex: Long = 0xFFB4F51EL
)


