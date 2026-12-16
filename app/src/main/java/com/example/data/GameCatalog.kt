package com.example.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

object GameCatalog {

    val LEAGUES: List<LeagueDefinition> = listOf(
        LeagueDefinition(
            id = "HS_1",
            name = "고교 1학년 주말리그",
            tier = 1,
            country = "KR",
            salary = 0L,
            teams = listOf("덕상고", "휘문고", "신일고", "충암고", "배명고", "장충고", "서울고", "경기고")
        ),
        LeagueDefinition(
            id = "HS_2",
            name = "고교 2학년 황금사자기",
            tier = 1,
            country = "KR",
            salary = 0L,
            teams = listOf("덕상고", "북일고", "경남고", "광주일고", "유신고", "마산용마고", "강릉고", "인천고")
        ),
        LeagueDefinition(
            id = "HS_3",
            name = "고교 3학년 청룡기·드래프트",
            tier = 1,
            country = "KR",
            salary = 0L,
            teams = listOf("덕상고", "휘문고", "경북고", "부산고", "제물포고", "전주고", "세광고", "대구고")
        ),
        LeagueDefinition(
            id = "KBO_2",
            name = "KBO 퓨처스리그 (2군)",
            tier = 2,
            country = "KR",
            salary = 30_000_000L,
            teams = listOf("두산 베어즈", "LG 트윈즈", "SSG 랜더즈", "키움 히어로스", "KT 위즈스", "KIA 타이거스", "삼성 라이온스", "롯데 자이언스", "한화 이글즈", "NC 다이노즈")
        ),
        LeagueDefinition(
            id = "KBO_1",
            name = "KBO 리그 (1군)",
            tier = 3,
            country = "KR",
            salary = 85_000_000L,
            teams = listOf("두산 베어즈", "LG 트윈즈", "SSG 랜더즈", "키움 히어로스", "KT 위즈스", "KIA 타이거스", "삼성 라이온스", "롯데 자이언스", "한화 이글즈", "NC 다이노즈")
        ),
        LeagueDefinition(
            id = "NPB",
            name = "일본 프로야구 (NPB)",
            tier = 4,
            country = "JP",
            salary = 450_000_000L,
            teams = listOf(
                "요미우리 자이언스", "한신 타이건스", "요코하마 DeNA 베이스타스", "히로시마 카프스",
                "야쿠르트 스왈로스", "주니치 드래곤스", "소프트뱅크 호크즈", "니혼햄 파이터즈",
                "지바 롯데 마린즈", "라쿠텐 골든이글즈", "오릭스 버팔로스", "세이부 라이온스"
            )
        ),
        LeagueDefinition(
            id = "MLB_AAA",
            name = "MiLB 트리플A",
            tier = 4,
            country = "US",
            salary = 180_000_000L,
            teams = listOf("오클라호마시티", "스크랜턴", "더럼 불스", "리노 에이시스", "내슈빌 사운즈", "타코마 레이니어스")
        ),
        LeagueDefinition(
            id = "MLB",
            name = "메이저리그 (MLB)",
            tier = 5,
            country = "US",
            salary = 2_500_000_000L,
            teams = listOf(
                "LA 다저즈", "뉴욕 양키즈", "뉴욕 메츠스", "보스턴 레드삭즈", "애틀랜타 브레이브즈",
                "휴스턴 애스트로즈", "필라델피아 필리즈", "샌디에이고 파드리즈", "샌프란시스코 자이언스", "텍사스 레인저즈",
                "볼티모어 오리올즈", "시애틀 매리너즈", "시카고 컵즈", "세인트루이스 카디널즈", "토론토 블루제이즈",
                "탬파베이 레이스스", "클리블랜드 가디언즈", "미네소타 트윈즈", "디트로이트 타이거스", "캔자스시티 로열즈",
                "시카고 화이트삭즈", "LA 에인절즈", "오클랜드 애슬레틱즈", "애리조나 다이아몬드백즈", "콜로라도 로키즈",
                "밀워키 브루어즈", "신시내티 레즈스", "피츠버그 파이리츠스", "워싱턴 내셔널즈", "마이애미 말린즈"
            )
        )
    )

    val UNIV_LEAGUE_INFO = LeagueDefinition(
        id = "UNIV",
        name = "대학야구 U-리그",
        tier = 2,
        country = "KR",
        salary = 0L,
        teams = listOf(
            "연세대", "고려대", "성균관대", "한양대", "중앙대",
            "경희대", "동국대", "단국대", "영남대", "동의대"
        )
    )

    val HIGH_SCHOOL_ALL_TEAMS = listOf(
        "휘문고", "덕수고", "경기고", "서울고", "북일고", "광주제일고",
        "경북고", "부산고", "마산용마고", "인천고", "전주고", "유신고"
    )

    val BATTER_BATTING_STATS = listOf(
        StatDefinition("contact", "컨택"),
        StatDefinition("power", "파워"),
        StatDefinition("patience", "참을성"),
        StatDefinition("eye", "선구안"),
        StatDefinition("launchAngle", "타구각도"),
        StatDefinition("speed", "주력")
    )

    val BATTER_PASSIVE_STATS = listOf(
        StatDefinition("momentum", "기세"),
        StatDefinition("vsRHP", "우투대응"),
        StatDefinition("vsLHP", "좌투대응"),
        StatDefinition("clutch", "클러치"),
        StatDefinition("mental", "멘탈"),
        StatDefinition("stamina", "기초체력")
    )

    val BATTER_FIELDING_STATS = listOf(
        StatDefinition("reaction", "반응속도"),
        StatDefinition("range", "수비범위"),
        StatDefinition("handling", "볼핸들링"),
        StatDefinition("throwAcc", "송구정확도"),
        StatDefinition("arm", "어깨"),
        StatDefinition("teamwork", "팀워크")
    )

    val PITCHER_PITCHING_STATS = listOf(
        StatDefinition("velocity", "구속"),
        StatDefinition("control", "제구력"),
        StatDefinition("movement", "무브먼트"),
        StatDefinition("breaking", "브레이킹"),
        StatDefinition("pitchMix", "구종다양성"),
        StatDefinition("pitchCtrl", "구종제구"),
        StatDefinition("kRate", "삼진유도"),
        StatDefinition("gbRate", "땅볼유도"),
        StatDefinition("hrSuppress", "피홈런억제"),
        StatDefinition("hitSuppress", "피안타억제")
    )

    val PITCHER_PASSIVE_STATS = listOf(
        StatDefinition("pitchStamina", "투구체력"),
        StatDefinition("mental", "멘탈"),
        StatDefinition("vsLHB", "좌타대응"),
        StatDefinition("vsRHB", "우타대응"),
        StatDefinition("clutch", "클러치"),
        StatDefinition("stamina", "기초체력")
    )

    val ALL_STAT_DEFINITIONS: List<StatDefinition> = (
        BATTER_BATTING_STATS + BATTER_PASSIVE_STATS + BATTER_FIELDING_STATS +
            PITCHER_PITCHING_STATS + PITCHER_PASSIVE_STATS
        ).distinctBy { it.key }

    val FACILITIES_DB: List<FacilityDefinition> = listOf(
        FacilityDefinition("fac_01", "학교 실내 배팅케이지", 15_000L, 10, "타격/투구 기본", "야간 자율훈련 효율 상승 (경험치 +10%)"),
        FacilityDefinition("fac_02", "고급 피칭머신 (변화구형)", 40_000L, 15, "선구안/컨택/구종", "150km/h 및 변화구 대응 훈련 (경험치 +15%)"),
        FacilityDefinition("fac_03", "전신 웨이트 트레이닝 랙", 80_000L, 20, "파워/구속/체력", "근력 및 폭발력 강화 (경험치 +20%)"),
        FacilityDefinition("fac_04", "스피드 측정 레이더 건", 150_000L, 28, "구속/타구속도", "투구·타격 메커니즘 즉시 피드백 (경험치 +28%)"),
        FacilityDefinition("fac_05", "고속 카메라 폼 분석실", 300_000L, 35, "제구/타구각도", "초당 1000프레임 릴리스·스윙 궤적 교정 (경험치 +35%)"),
        FacilityDefinition("fac_06", "랩소도(Rapsodo) 트래킹 시스템", 650_000L, 45, "무브먼트/타구각도", "회전수·회전축 정밀 데이터 분석 (경험치 +45%)"),
        FacilityDefinition("fac_07", "산소 캡슐 고압 회복실", 1_400_000L, 58, "투구체력/기초체력", "세포 회복 및 피로 해소 가속 (경험치 +58%)"),
        FacilityDefinition("fac_08", "트랙맨(TrackMan) 프로 스튜디오", 3_200_000L, 75, "전 능력치", "프로 구단 표준 3D 레이더 정밀 분석 (경험치 +75%)"),
        FacilityDefinition("fac_09", "프라이빗 실내 돔 구장", 7_500_000L, 95, "전 능력치", "날씨에 구애받지 않는 실전 훈련 (경험치 +95%)"),
        FacilityDefinition("fac_10", "월드 클래스 야구 아카데미 본부", 18_000_000L, 125, "전 능력치", "최고급 개인 훈련 인프라 완성 (경험치 +125%)")
    )

    val CORE_FACILITIES: List<CoreFacilityDefinition> = listOf(
        CoreFacilityDefinition(
            key = "batting",
            name = "타격능력 훈련센터",
            stats = listOf("contact", "power"),
            desc = "고강도 타격 (HP -12 · 동기 +4 · 컨디 -2)",
            hpDelta = -12,
            motiDelta = 4,
            condDelta = -2
        ),
        CoreFacilityDefinition(
            key = "pitching",
            name = "투구능력 피칭랩",
            stats = listOf("velocity", "control"),
            desc = "전력 피칭 (HP -14 · 동기 +5 · 컨디 -3)",
            hpDelta = -14,
            motiDelta = 5,
            condDelta = -3
        ),
        CoreFacilityDefinition(
            key = "defense",
            name = "수비능력 패시브존",
            stats = listOf("range", "speed"),
            desc = "펑고·주루 (HP -10 · 동기 +3 · 컨디 -1)",
            hpDelta = -10,
            motiDelta = 3,
            condDelta = -1
        ),
        CoreFacilityDefinition(
            key = "recovery",
            name = "스포츠과학 리커버리",
            stats = listOf("control", "speed"),
            desc = "회복·멘탈 훈련 (HP +18 · 동기 +8 · 컨디 +12)",
            hpDelta = 18,
            motiDelta = 8,
            condDelta = 12
        )
    )

    val INITIAL_PART_TIME_JOBS: List<PartTimeJob> = listOf(
        PartTimeJob(
            id = "pt1",
            name = "야구장 배트보이·볼보이",
            level = 1,
            exp = 0,
            basePay = 12_000L,
            hpDelta = -10,
            motiDelta = 4,
            condDelta = -3,
            reqStat = "speed",
            desc = "주력 비례 고수익"
        ),
        PartTimeJob(
            id = "pt2",
            name = "유소년 야구교실 보조코치",
            level = 1,
            exp = 0,
            basePay = 20_000L,
            hpDelta = -14,
            motiDelta = 6,
            condDelta = -4,
            reqStat = "contact",
            desc = "컨택 비례 고수익"
        ),
        PartTimeJob(
            id = "pt3",
            name = "실내 스크린야구장 피칭매니저",
            level = 1,
            exp = 0,
            basePay = 25_000L,
            hpDelta = -12,
            motiDelta = 3,
            condDelta = -3,
            reqStat = "velocity",
            desc = "구속 비례 고수익"
        ),
        PartTimeJob(
            id = "pt4",
            name = "배트·글러브 수제 공방 어시스트",
            level = 1,
            exp = 0,
            basePay = 30_000L,
            hpDelta = -15,
            motiDelta = 5,
            condDelta = -2,
            reqStat = "range",
            desc = "수비범위 비례 고수익"
        ),
        PartTimeJob(
            id = "pt5",
            name = "야구 방송 전력분석 데이터 알바",
            level = 1,
            exp = 0,
            basePay = 38_000L,
            hpDelta = -8,
            motiDelta = 7,
            condDelta = -2,
            reqStat = "control",
            desc = "제구 비례 고수익"
        )
    )

    val FACILITIES_BY_ID: Map<String, FacilityDefinition> by lazy {
        FACILITIES_DB.associateBy { it.id }
    }

    val EQUIPMENT_SLOTS = listOf("배트", "글러브", "고글", "스파이크", "배팅글러브", "투수용품", "특수장비")

    val EQUIPMENT_DB: List<EquipmentDefinition> = listOf(
        EquipmentDefinition("eq_bat_1", "배트", "batter", "알루미늄 연습 배트", "C", 8_000L, mapOf("contact" to 2, "power" to 1)),
        EquipmentDefinition("eq_bat_2", "배트", "batter", "북미산 하드 메이플 배트", "B", 45_000L, mapOf("contact" to 4, "power" to 5, "launchAngle" to 3)),
        EquipmentDefinition("eq_bat_3", "배트", "batter", "커스텀 밸런스 애쉬 배트", "A", 180_000L, mapOf("contact" to 7, "power" to 8, "clutch" to 5)),
        EquipmentDefinition("eq_bat_4", "배트", "batter", "빅리거 시그니처 어뢰 배트", "S", 850_000L, mapOf("contact" to 11, "power" to 14, "launchAngle" to 8)),
        EquipmentDefinition("eq_bat_5", "배트", "batter", "전설의 골든 슬러거 배트", "SS", 4_200_000L, mapOf("contact" to 16, "power" to 20, "clutch" to 14)),

        EquipmentDefinition("eq_glv_1", "글러브", "all", "보급형 소가죽 글러브", "C", 10_000L, mapOf("handling" to 2, "control" to 2)),
        EquipmentDefinition("eq_glv_2", "글러브", "all", "일본산 킵레더 수제 글러브", "B", 55_000L, mapOf("handling" to 5, "range" to 4, "control" to 5, "movement" to 4)),
        EquipmentDefinition("eq_glv_3", "글러브", "all", "프로 오더 웹 커스텀 글러브", "A", 220_000L, mapOf("handling" to 8, "reaction" to 7, "pitchCtrl" to 8, "breaking" to 7)),
        EquipmentDefinition("eq_glv_4", "글러브", "all", "골드글러브 에디션 플래티넘", "S", 950_000L, mapOf("handling" to 13, "range" to 12, "control" to 13, "movement" to 11)),
        EquipmentDefinition("eq_glv_5", "글러브", "all", "마스터피스 장인 오더 글러브", "SS", 4_800_000L, mapOf("handling" to 18, "reaction" to 16, "control" to 18, "kRate" to 15)),

        EquipmentDefinition("eq_gog_1", "고글", "all", "기본 자외선 차단 스포츠 고글", "C", 7_000L, mapOf("eye" to 2, "reaction" to 2, "vsLHB" to 2)),
        EquipmentDefinition("eq_gog_2", "고글", "all", "편광 프리즘 렌즈 고글", "B", 40_000L, mapOf("eye" to 5, "patience" to 4, "pitchCtrl" to 4)),
        EquipmentDefinition("eq_gog_3", "고글", "all", "야간 조명 반사 억제 고글", "A", 160_000L, mapOf("eye" to 8, "vsRHP" to 7, "vsLHP" to 7, "hrSuppress" to 7)),
        EquipmentDefinition("eq_gog_4", "고글", "all", "초고대비 트래킹 프로 고글", "S", 780_000L, mapOf("eye" to 13, "contact" to 10, "control" to 12)),

        EquipmentDefinition("eq_spk_1", "스파이크", "all", "인조잔디용 포인트화", "C", 9_000L, mapOf("speed" to 2, "stamina" to 2, "pitchStamina" to 2)),
        EquipmentDefinition("eq_spk_2", "스파이크", "all", "경량 카본 징 스파이크", "B", 48_000L, mapOf("speed" to 5, "range" to 4, "velocity" to 4)),
        EquipmentDefinition("eq_spk_3", "스파이크", "all", "지면반력 극대화 프로 스파이크", "A", 200_000L, mapOf("speed" to 9, "power" to 6, "velocity" to 8, "pitchStamina" to 7)),
        EquipmentDefinition("eq_spk_4", "스파이크", "all", "에어쿠션 제로그래비티 스파이크", "S", 900_000L, mapOf("speed" to 14, "reaction" to 11, "velocity" to 13, "stamina" to 12)),

        EquipmentDefinition("eq_bgl_1", "배팅글러브", "batter", "양피 그립 배팅장갑", "B", 32_000L, mapOf("contact" to 4, "patience" to 4)),
        EquipmentDefinition("eq_bgl_2", "배팅글러브", "batter", "충격흡수 젤 프로 배팅장갑", "S", 650_000L, mapOf("power" to 11, "contact" to 10, "momentum" to 9)),

        EquipmentDefinition("eq_ros_1", "투수용품", "pitcher", "고점도 천연 송진 로진백", "B", 35_000L, mapOf("movement" to 5, "breaking" to 4)),
        EquipmentDefinition("eq_ros_2", "투수용품", "pitcher", "프로 투수 전용 암슬리브 & 로진", "S", 720_000L, mapOf("velocity" to 10, "pitchStamina" to 12, "movement" to 11)),

        EquipmentDefinition("eq_spc_1", "특수장비", "all", "자석 혈액순환 파워 목걸이", "A", 250_000L, mapOf("stamina" to 8, "mental" to 8, "clutch" to 7)),
        EquipmentDefinition("eq_spc_2", "특수장비", "all", "생체리듬 스마트 암밴드", "S", 1_100_000L, mapOf("mental" to 13, "clutch" to 12, "momentum" to 12)),
        EquipmentDefinition("eq_spc_3", "특수장비", "all", "명예의 전당 유산 링", "SS", 6_000_000L, mapOf("clutch" to 18, "mental" to 18, "power" to 14, "velocity" to 14))
    )

    val EQUIPMENT_BY_ID: Map<String, EquipmentDefinition> by lazy {
        EQUIPMENT_DB.associateBy { it.id }
    }

    private data class SkillCore(
        val name: String,
        val type: String,
        val icon: String,
        val stat: String,
        val desc: String
    )

    // 절차적 500종 스킬카드 (25 prefixes x 20 cores, 카테고리 아이콘 포함)
    val SKILL_CARDS_DB: List<SkillCardTemplate> by lazy {
        val prefixes = listOf(
            "불굴의", "냉철한", "폭발적인", "타고난", "집요한", "전광석화", "강철의", "황금빛", "승부사", "침착한",
            "야수같은", "정밀한", "무결점", "광속의", "철벽의", "지배자", "신성의", "노련한", "투혼의", "완벽한",
            "고수익", "알바왕", "스폰서", "인기스타", "대박"
        )
        val cores = listOf(
            SkillCore("직구 승부", "action", "fireball", "velocity", "직구 구속 및 구위 보너스"),
            SkillCore("칼날 제구", "action", "target", "control", "보더라인 투구 제구력 상승"),
            SkillCore("배럴 타구", "action", "bat_hit", "power", "정타 시 장타·홈런 확률 증가"),
            SkillCore("선구안 마스터", "action", "eye", "eye", "유인구 판별 및 출루율 증가"),
            SkillCore("클러치 히터", "action", "clutch", "clutch", "득점권 찬스 타격 능력 증폭"),
            SkillCore("위기 탈출", "action", "shield", "mental", "득점권 위기 투구 집중력 상승"),
            SkillCore("도루 스페셜", "action", "bolt", "speed", "도루 성공률 및 주루 센스 증가"),
            SkillCore("그물망 수비", "action", "glove", "range", "타구 판단 속도 및 수비 범위 확장"),
            SkillCore("마구 연마", "action", "curve", "breaking", "결정구 변화 각도 및 헛스윙 증가"),
            SkillCore("이닝 이터", "action", "heart", "pitchStamina", "투구수 증가 시 체력 저하 완화"),
            SkillCore("알바 수익 극대화", "income", "coin", "incomePct", "아르바이트 및 부수입 획득량 증가"),
            SkillCore("명성 스폰서십", "income", "crown", "fameIncomePct", "명성 등급 비례 경기 수당 증가"),
            SkillCore("연봉 협상가", "income", "contract", "salaryPct", "구단 연봉 및 승리 수당 보너스"),
            SkillCore("훈련 효율 극대화", "train", "up", "expPct", "모든 훈련 획득 경험치 보너스"),
            SkillCore("강철 회복력", "train", "heart", "hpSave", "훈련 및 경기 소모 HP 감소"),
            SkillCore("기세 몰이", "action", "flame", "momentum", "연속 안타/삼진 시 컨디션 상승"),
            SkillCore("좌완 킬러", "action", "target", "vsLHP", "좌완 상대 핵심 능력 보너스"),
            SkillCore("우완 킬러", "action", "target", "vsRHP", "우완 상대 핵심 능력 보너스"),
            SkillCore("땅볼 유도자", "action", "glove", "gbRate", "병살타 및 내야 땅볼 유도율 상승"),
            SkillCore("배트 컨트롤", "action", "bat_hit", "contact", "2스트라이크 컨택 및 파울 커트")
        )
        val grades = listOf("C" to 1.0, "B" to 2.0, "A" to 3.5, "S" to 6.0, "SS" to 10.0)
        val list = ArrayList<SkillCardTemplate>(500)
        var idCounter = 1
        for (p in prefixes.indices) {
            for (c in cores.indices) {
                val (g, mult) = grades[(p + c) % grades.size]
                val core = cores[c]
                val value = max(2, ((2 + ((p * 3 + c) % 4)) * mult).roundToInt())
                val cond = if (core.type == "income") {
                    "수익 +$value% 향상"
                } else {
                    "${core.desc} (+$value)"
                }
                list.add(
                    SkillCardTemplate(
                        id = "sk_${idCounter.toString().padStart(3, '0')}",
                        name = "${prefixes[p]} ${core.name}",
                        grade = g,
                        type = core.type,
                        stat = core.stat,
                        value = value,
                        condition = cond,
                        icon = core.icon
                    )
                )
                idCounter++
            }
        }
        list
    }

    val SKILL_BY_ID: Map<String, SkillCardTemplate> by lazy {
        SKILL_CARDS_DB.associateBy { it.id }
    }

    val INITIAL_BONDS: List<BondPerson> = listOf(
        BondPerson("b_coach", "김성군 감독", "감독", 15, 100, "출전 기회 & 훈련 경험치 +5%", status = "은사", romanceable = false),
        BondPerson("b_friend1", "강태양 (포수)", "학교 친구", 25, 100, "배터리 호흡 & 멘탈 경험치 +8%", status = "동료", romanceable = false),
        BondPerson("b_friend2", "박지훈 (유격수)", "학교 친구", 20, 100, "수비·주력 합동 훈련 경험치 +8%", status = "동료", romanceable = false),
        BondPerson("b_manager", "한서아 (아나운서/매니저)", "연애 가능", 45, 100, "호감 80% 연애 · 100% 결혼 (체력회복 +8)", status = "지인", romanceable = true),
        BondPerson("b_scout", "최진우 스카우터", "외부 인물", 5, 100, "드래프트 지명 순위·계약금 유리", status = "지인", romanceable = false),
        BondPerson("b_trainer", "윤채원 (스포츠 모델/코치)", "연애 가능", 40, 100, "호감 80% 연애 · 100% 결혼 (부상방지 +10%)", status = "지인", romanceable = true),
        BondPerson("b_agent", "제이슨 킴 (에이전트)", "외부 인물", 0, 100, "FA·해외 이적 계약금 협상력 +15%", status = "지인", romanceable = false),
        BondPerson("b_legend", "박찬우 (전설 선배)", "외부 인물", 5, 100, "S/SS급 스킬 발동 & 멘탈 +12%", status = "은사", romanceable = false)
    )

    val TROPHIES_DB: List<TrophyItem> = listOf(
        TrophyItem("tr_hs_win", "전국고교야구대회 우승", "고교 리그 시즌 1위 달성", 50, false),
        TrophyItem("tr_draft_1", "신인 드래프트 1라운드 지명", "고교 졸업 후 1라운드로 프로 입단", 80, false),
        TrophyItem("tr_kbo_rookie", "KBO 신인왕", "KBO 1군 데뷔 시즌 신인왕 수상", 120, false),
        TrophyItem("tr_kbo_mvp", "KBO 정규시즌 MVP", "KBO 리그 최고 선수 등극", 180, false),
        TrophyItem("tr_gold_glove", "골든글러브 수상 (3회)", "포지션별 최고 수비·타격상 3회 달성", 220, false),
        TrophyItem("tr_npb_champ", "일본 시리즈(NPB) 제패", "NPB 리그 진출 후 우승 달성", 280, false),
        TrophyItem("tr_mlb_allstar", "MLB 올스타 선정", "메이저리그 올스타전 출전", 360, false),
        TrophyItem("tr_mlb_mvp", "MLB MVP / 사이영상", "세계 최고 무대 메이저리그 MVP 또는 사이영상 수상", 500, false),
        TrophyItem("tr_ws_ring", "월드시리즈 챔피언 반지", "MLB 월드시리즈 우승 달성", 650, false),
        TrophyItem("tr_hof", "세계 야구 명예의 전당", "통산 누적 기록 레전드 기준 돌파", 1200, false)
    )

    private data class QuestTemplate(val key: String, val label: String, val unit: String, val step: Int)

    // 1,000개 퀘스트 절차적 생성기
    val QUESTS_DB: List<QuestDefinition> by lazy {
        val templates = listOf(
            QuestTemplate("hits", "통산 안타", "안타", 5),
            QuestTemplate("hr", "통산 홈런", "홈런", 2),
            QuestTemplate("sb", "통산 도루", "도루", 3),
            QuestTemplate("rbi", "통산 타점", "타점", 5),
            QuestTemplate("so", "통산 탈삼진", "삼진", 5),
            QuestTemplate("wins", "통산 선발/구원 승", "승", 1),
            QuestTemplate("games", "통산 경기 출장", "경기", 3),
            QuestTemplate("trains", "누적 훈련 완료", "회", 5),
            QuestTemplate("moneyEarned", "누적 수익 달성", "원", 50_000)
        )
        val list = ArrayList<QuestDefinition>(1000)
        var qId = 1
        while (list.size < 1000) {
            for (t in templates) {
                if (list.size >= 1000) break
                val tier = (list.size / templates.size) + 1
                val target = t.step * tier
                val expReward = 10 + tier * 3
                list.add(
                    QuestDefinition(
                        id = qId++,
                        title = "${t.label} ${formatNumber(target)}${t.unit} 달성",
                        statKey = t.key,
                        target = target,
                        exp = expReward,
                        cardReward = false
                    )
                )
            }
        }
        list
    }

    val BATTER_POSITIONS = listOf(
        "1B" to "1루수 (1B)",
        "2B" to "2루수 (2B)",
        "3B" to "3루수 (3B)",
        "SS" to "유격수 (SS)",
        "C" to "포수 (C)",
        "LF" to "좌익수 (LF)",
        "CF" to "중견수 (CF)",
        "RF" to "우익수 (RF)",
        "DH" to "지명타자 (DH)"
    )

    val PITCHER_POSITIONS = listOf(
        "우완 오버" to "우완 오버핸드 (SP)",
        "좌완 오버" to "좌완 오버핸드 (SP)",
        "우완 쓰리쿼터" to "우완 쓰리쿼터 (SP/RP)",
        "사이드암" to "우완 사이드암 (RP)",
        "언더핸드" to "언더핸드 잠수함 (RP)"
    )

    val SCHOOLS = listOf(
        "덕상고" to "덕상고 (서울)",
        "휘문고" to "휘문고 (서울)",
        "북일고" to "북일고 (충청)",
        "경남고" to "경남고 (부산)",
        "광주일고" to "광주일고 (전라)",
        "대구상원고" to "대구상원고 (경북)"
    )

    val TRAIT_ORIGINS = listOf(
        "balanced" to "야구부 막내 (밸런스형)",
        "power" to "거포 기대주 (파워/구속 특화)",
        "tech" to "천재 테크니션 (컨택/제구 특화)",
        "workhorse" to "강철 체력 (체력/멘탈 특화)"
    )

    val DETAILED_CONTRACT_CLAUSES: List<ContractClauseOption> = listOf(
        ContractClauseOption("ntc", "전 구단 트레이드 거부권 (NTC)", 25),
        ContractClauseOption("optout", "2년 후 옵트아웃 (FA 재자격)", 30),
        ContractClauseOption("incentive", "MVP / 타이틀 인센티브 보너스 (+30%)", 15),
        ContractClauseOption("starter", "주전 출장 보장 & 타순/로테이션 우선권", 20),
        ContractClauseOption("support", "전담 통역·트레이너 및 원정 특실 지원", 10)
    )

    val CONTRACT_CLAUSE_OPTIONS = DETAILED_CONTRACT_CLAUSES.map { it.label }

    val DEFAULT_NEWS_ARCHIVE = listOf(
        NewsArticle(
            category = "리그 개막",
            title = "전국 고교야구 주말리그 개막 임박!",
            body = "전국 고교 야구 주말리그가 일제히 개막합니다. 스카우트 팀장들이 현장을 찾아 1~3학년 유망주들의 투구폼과 타격 메커니즘을 집중 분석하고 있으며, 활약도에 따라 KBO 신인 드래프트 및 해외 진출 기회가 열립니다.",
            dateStr = "3/8"
        ),
        NewsArticle(
            category = "국제 이적",
            title = "KBO·NPB 출신 슈퍼스타들의 MLB 포스팅 열풍 지속",
            body = "국내외 프로 리그에서 뛰어난 성적과 OVR을 쌓은 선수들이 FA 시장과 포스팅 시스템을 통해 다년 대형 계약을 체결하고 있습니다.",
            dateStr = "시즌 리포트"
        )
    )

    val KOREAN_TOURNAMENTS: List<TournamentStageInfo> = listOf(
        TournamentStageInfo("HIGH", "고교야구 주말리그", "1~4경기", "권역별 예선 및 황금사자기·청룡기 출전권 확보"),
        TournamentStageInfo("HIGH", "청룡기·황금사자기 전국대회", "5~10경기", "전국 고교 토너먼트 (KBO 스카우트 집중 관찰)"),
        TournamentStageInfo("HIGH", "WBSC U-18 야구월드컵", "6경기~", "고교 최정상급 성적 시 청소년 국가대표 발탁!"),
        TournamentStageInfo("PRO", "아시아 프로야구 챔피언십 (APBC)", "만 24세 이하", "KBO·NPB·MLB 유망주 국가대항전"),
        TournamentStageInfo("PRO", "아시안게임 야구 대표팀", "프로 정규 8경기", "대한민국 야구 국가대표 소집 및 메달 도전"),
        TournamentStageInfo("PRO", "WBSC 프리미어12 & WBC", "프로 정규 16경기", "세계 최고 권위 야구 국제대회 및 명성 대폭 상승"),
        TournamentStageInfo("PRO", "KBO 포스트시즌 & 한국시리즈", "프로 정규 종료 후", "와일드카드·준플레이오프·플레이오프·한국시리즈 단기전!")
    )

    val RIVAL_NAMES: List<String> = listOf(
        "김도윤", "안우민", "문동우", "윤영찬", "장현준", "정우진"
    )

    val WEATHERS_DB: List<WeatherOption> = listOf(
        WeatherOption("맑음", "☀️", 0xFF1D4ED8L, 0xFF090D16L),
        WeatherOption("구름조금", "⛅", 0xFF2563EBL, 0xFF0F172AL),
        WeatherOption("선선한 바람", "🍃", 0xFF0F766EL, 0xFF090D16L),
        WeatherOption("노을빛 석양", "🌅", 0xFF9A3412L, 0xFF111827L),
        WeatherOption("야간 조명", "🌃", 0xFF1E1B4BL, 0xFF070A11L),
        WeatherOption("촉촉한 이슬비", "🌦️", 0xFF334155L, 0xFF090D16L)
    )

    val VENUES_DB: List<String> = listOf(
        "구장 메인 그라운드",
        "실내 타격·투구장",
        "불펜 마운드",
        "외야 워닝트랙",
        "원정 더그아웃"
    )

    val RANDOM_BUFFS_DB: List<RandomBuffDefinition> = listOf(
        RandomBuffDefinition("sharp_eye", "⚡ 타격감 상승 (컨택 +3)", "contact", 3),
        RandomBuffDefinition("heavy_bat", "💥 폭발적 스윙 (파워 +3)", "power", 3),
        RandomBuffDefinition("fireball", "🔥 구위 상승 (구속 +3)", "velocity", 3),
        RandomBuffDefinition("iron_glove", "🧤 집중 수비 (수비 +3)", "range", 3),
        RandomBuffDefinition("jet_legs", "💨 기동력 극대화 (주력 +3)", "speed", 3),
        RandomBuffDefinition("ice_mind", "🧠 평정심 유지 (멘탈 +3)", "mental", 3)
    )

    val RANDOM_BUFFS_BY_ID: Map<String, RandomBuffDefinition> by lazy {
        RANDOM_BUFFS_DB.associateBy { it.id }
    }

    val INVESTMENTS_DB: List<InvestmentDefinition> = listOf(
        InvestmentDefinition(
            key = "agent",
            name = "🤝 슈퍼 에이전트 선임",
            cost = 0L,
            reqOvr = 30,
            desc = "협상 수락 확률 및 연봉 한도 +(Lv×4%) 자동 상승",
            reqFans = 500,
            stepOvr = 3,
            stepFans = 1500,
            maxLevel = 20
        ),
        InvestmentDefinition(
            key = "center",
            name = "🏢 전담 트레이닝 센터",
            cost = 0L,
            reqOvr = 48,
            desc = "모든 훈련 효율(EXP) +(Lv×5%) 영구 자동 증가",
            reqFans = 300,
            stepOvr = 3,
            stepFans = 2000,
            maxLevel = 20
        ),
        InvestmentDefinition(
            key = "gear",
            name = "👟 글로벌 용품 스폰서",
            cost = 0L,
            reqOvr = 45,
            desc = "경기당 광고 수입 +(Lv×15,000원) 자동 증가",
            reqFans = 2000,
            stepOvr = 3,
            stepFans = 2500,
            maxLevel = 20
        ),
        InvestmentDefinition(
            key = "physio",
            name = "🩺 전담 메디컬 팀",
            cost = 0L,
            reqOvr = 45,
            desc = "휴식 시 체력(HP) 회복 +(Lv×2) & 부상 방지",
            reqFans = 200,
            stepOvr = 3,
            stepFans = 2000,
            maxLevel = 20
        )
    )

    val INTL_TOURNAMENT_SCHEDULES: List<IntlTournamentSchedule> = listOf(
        IntlTournamentSchedule(
            id = "WBC",
            name = "월드 베이스볼 클래식 (WBC)",
            shortName = "WBC",
            month = 3,
            cycleLabel = "매년 3월 (2026·2029~4년 주기)",
            eligibleLabel = "KBO / NPB / MLB",
            minOvr = 55,
            rewardMoney = 150_000L,
            rewardExp = 180,
            desc = "세계 최고 권위 야구 국가대항전"
        ),
        IntlTournamentSchedule(
            id = "OLYMPICS",
            name = "하계 올림픽 야구",
            shortName = "올림픽",
            month = 7,
            cycleLabel = "매년 7월 (2028~4년 주기)",
            eligibleLabel = "UNIV / KBO / NPB / MLB",
            minOvr = 52,
            rewardMoney = 140_000L,
            rewardExp = 160,
            desc = "올림픽 금메달과 전 국민적 명성 획득"
        ),
        IntlTournamentSchedule(
            id = "U18",
            name = "WBSC U-18 세계청소년야구선수권",
            shortName = "U-18",
            month = 9,
            cycleLabel = "매년 9월 개최",
            eligibleLabel = "HS (고교)",
            minOvr = 30,
            rewardMoney = 50_000L,
            rewardExp = 90,
            desc = "고교 최정상 유망주들이 겨루는 세계 무대"
        ),
        IntlTournamentSchedule(
            id = "ASIANGAMES",
            name = "아시안게임 야구",
            shortName = "아시안게임",
            month = 9,
            cycleLabel = "매년 9월 (2026~4년 주기)",
            eligibleLabel = "UNIV / KBO / NPB",
            minOvr = 48,
            rewardMoney = 120_000L,
            rewardExp = 140,
            desc = "아시아 정상 탈환과 대표팀 메달 도전"
        ),
        IntlTournamentSchedule(
            id = "PREMIER12",
            name = "WBSC 프리미어12",
            shortName = "프리미어12",
            month = 11,
            cycleLabel = "매년 11월 (2027~4년 주기)",
            eligibleLabel = "KBO / NPB / MLB",
            minOvr = 52,
            rewardMoney = 130_000L,
            rewardExp = 150,
            desc = "세계 랭킹 상위 12개국 최강자전"
        )
    )

    private val TEAM_BRAND_MAP = mapOf(
        // High School (12 realistic + legacy)
        "덕상고" to TeamBrand("🦅", 0xFF1E3A8AL, 0xFFEAB308L, "DS"),
        "덕수고" to TeamBrand("🦅", 0xFF7F1D1DL, 0xFFFBBF24L, "DS"),
        "휘문고" to TeamBrand("🐯", 0xFF1E3A8AL, 0xFFF8FAFCL, "W"),
        "경기고" to TeamBrand("🛡️", 0xFF064E3BL, 0xFFFFFFFFL, "KG"),
        "서울고" to TeamBrand("⚜️", 0xFF1E40AFL, 0xFFEF4444L, "S"),
        "북일고" to TeamBrand("🦊", 0xFFEA580CL, 0xFF111827L, "BI"),
        "광주제일고" to TeamBrand("🦁", 0xFF991B1BL, 0xFFFFFFFFL, "GJ"),
        "광주일고" to TeamBrand("🦁", 0xFFD97706L, 0xFFFDE68AL, "GJ"),
        "경북고" to TeamBrand("🔵", 0xFF1D4ED8L, 0xFFDBEAFEL, "KB"),
        "부산고" to TeamBrand("⚓", 0xFF0F172AL, 0xFF38BDF8L, "BS"),
        "마산용마고" to TeamBrand("🐉", 0xFFB91C1CL, 0xFFFDE047L, "YM"),
        "인천고" to TeamBrand("🌊", 0xFF0369A1L, 0xFFFFFFFFL, "IC"),
        "전주고" to TeamBrand("🍀", 0xFF15803DL, 0xFFFEF08AL, "JJ"),
        "유신고" to TeamBrand("⚡", 0xFF4338CAL, 0xFFFFFFFFL, "YS"),
        "경남고" to TeamBrand("🐉", 0xFF047857L, 0xFFA7F3D0L, "GN"),
        "대구상원고" to TeamBrand("🦅", 0xFF2563EBL, 0xFF93C5FDL, "SG"),
        "충암고" to TeamBrand("🐺", 0xFF475569L, 0xFFCBD5E1L, "CA"),
        "신일고" to TeamBrand("🔴", 0xFFDC2626L, 0xFFF8FAFCL, "SI"),
        "군산상인고" to TeamBrand("🌊", 0xFF991B1BL, 0xFFF8FAFCL, "GS"),
        "군산상일고" to TeamBrand("🌊", 0xFF991B1BL, 0xFFF8FAFCL, "GS"),
        "마산고" to TeamBrand("🐉", 0xFF0284C7L, 0xFFF8FAFCL, "MS"),
        // University (KR)
        "연세대" to TeamBrand("🦅", 0xFF1E3A8AL, 0xFFFFFFFFL, "Y"),
        "고려대" to TeamBrand("🐯", 0xFF881337L, 0xFFFFFFFFL, "K"),
        "성균관대" to TeamBrand("🌿", 0xFF14532DL, 0xFFFACC15L, "SK"),
        "한양대" to TeamBrand("🦁", 0xFF1D4ED8L, 0xFF93C5FDL, "HY"),
        "중앙대" to TeamBrand("🐉", 0xFF0284C7L, 0xFFEF4444L, "CA"),
        "경희대" to TeamBrand("🦁", 0xFF7F1D1DL, 0xFFD97706L, "KH"),
        "동국대" to TeamBrand("🐘", 0xFFC2410CL, 0xFFFFFFFFL, "DG"),
        "단국대" to TeamBrand("🐻", 0xFF1E40AFL, 0xFFCBD5E1L, "DK"),
        "영남대" to TeamBrand("🦅", 0xFF0369A1L, 0xFFFBBF24L, "YN"),
        "동의대" to TeamBrand("🐢", 0xFF0F766EL, 0xFFFFFFFFL, "DE"),
        "인하대" to TeamBrand("🌊", 0xFF0284C7L, 0xFFFFFFFFL, "IH"),
        // Japan HS & University
        "오사카토인고" to TeamBrand("🏯", 0xFF1E3A8AL, 0xFFF8FAFCL, "OT"),
        "센다이이쿠에이고" to TeamBrand("🦁", 0xFF1D4ED8L, 0xFFFACC15L, "SI"),
        "요코하마고" to TeamBrand("⚓", 0xFF0F172AL, 0xFF38BDF8L, "YH"),
        "주쿄대중경고" to TeamBrand("🛡️", 0xFF991B1BL, 0xFFF8FAFCL, "CK"),
        "고료고" to TeamBrand("🔥", 0xFFB91C1CL, 0xFFFFFFFFL, "KR"),
        "호세이대니고" to TeamBrand("🦊", 0xFFEA580CL, 0xFF1E3A8AL, "H2"),
        "와세다대" to TeamBrand("🌾", 0xFF7F1D1DL, 0xFFFFFFFFL, "W"),
        "게이오대" to TeamBrand("✒️", 0xFF1E3A8AL, 0xFFDC2626L, "KO"),
        "메이지대" to TeamBrand("🟣", 0xFF581C87L, 0xFFFFFFFFL, "MJ"),
        "도요대" to TeamBrand("🔵", 0xFF0369A1L, 0xFFFFFFFFL, "TY"),
        "아오야마가쿠인대" to TeamBrand("🌲", 0xFF166534L, 0xFFFFFFFFL, "AG"),
        "호세이대" to TeamBrand("🟧", 0xFFEA580CL, 0xFF1E3A8AL, "HS"),
        // US HS & NCAA D1
        "하버드-웨스트레이크" to TeamBrand("🐺", 0xFF991B1BL, 0xFFFFFFFFL, "HW"),
        "IMG 아카데미" to TeamBrand("⚡", 0xFF0284C7L, 0xFFFACC15L, "IMG"),
        "마터 데이 고교" to TeamBrand("🦁", 0xFFDC2626L, 0xFFFFFFFFL, "MD"),
        "J세라 고교" to TeamBrand("🛡️", 0xFF1E3A8AL, 0xFFFBBF24L, "JS"),
        "아메리칸 헤리티지" to TeamBrand("🦅", 0xFF111827L, 0xFFFACC15L, "AH"),
        "LSU 타이거스" to TeamBrand("🐯", 0xFF581C87L, 0xFFFACC15L, "LSU"),
        "웨이크 포레스트" to TeamBrand("🎩", 0xFF111827L, 0xFFD4AF37L, "WF"),
        "플로리다 게이터스" to TeamBrand("🐊", 0xFF0021A5L, 0xFFFA4616L, "UF"),
        "텍사스 롱혼스" to TeamBrand("🐂", 0xFFBF5700L, 0xFFFFFFFFL, "TEX"),
        "UCLA 브루인스" to TeamBrand("🐻", 0xFF2774AEL, 0xFFFFD100L, "UCLA"),
        "밴더빌트 코모도어스" to TeamBrand("⚓", 0xFF111827L, 0xFFCFAE70L, "VAN"),
        // KBO (10 - parodied suffixes)
        "두산 베어즈" to TeamBrand("🐻", 0xFF131230L, 0xFFED1C24L, "D"),
        "LG 트윈즈" to TeamBrand("👯", 0xFFC30452L, 0xFF111827L, "LG"),
        "SSG 랜더즈" to TeamBrand("🛸", 0xFFCE0E2DL, 0xFFFFB81CL, "SSG"),
        "키움 히어로스" to TeamBrand("🦸", 0xFF570514L, 0xFFB07F4AL, "KH"),
        "KT 위즈스" to TeamBrand("🧙", 0xFF111827L, 0xFFEB1C24L, "KT"),
        "KIA 타이거스" to TeamBrand("🐯", 0xFFEA0029L, 0xFF06141FL, "KIA"),
        "삼성 라이온스" to TeamBrand("🦁", 0xFF074CA1L, 0xFFC0C0C0L, "SS"),
        "롯데 자이언스" to TeamBrand("🕊️", 0xFF041E42L, 0xFFD00F31L, "G"),
        "한화 이글즈" to TeamBrand("🦅", 0xFFFF6600L, 0xFF111827L, "E"),
        "NC 다이노즈" to TeamBrand("🦖", 0xFF315288L, 0xFFC7A07AL, "NC"),
        // NPB (12 - parodied suffixes)
        "요미우리 자이언스" to TeamBrand("🧡", 0xFFF97316L, 0xFF111827L, "YG"),
        "한신 타이건스" to TeamBrand("🐯", 0xFFFACC15L, 0xFF111827L, "HT"),
        "요코하마 DeNA 베이스타스" to TeamBrand("⭐", 0xFF00529BL, 0xFFFFFFFFL, "B"),
        "히로시마 카프스" to TeamBrand("🎏", 0xFFE60012L, 0xFFFFFFFFL, "C"),
        "야쿠르트 스왈로스" to TeamBrand("🐧", 0xFF003366L, 0xFF98C000L, "YS"),
        "주니치 드래곤스" to TeamBrand("🐉", 0xFF003399L, 0xFFFFFFFFL, "CD"),
        "소프트뱅크 호크즈" to TeamBrand("🦅", 0xFFF5C700L, 0xFF111827L, "SH"),
        "니혼햄 파이터즈" to TeamBrand("🦊", 0xFF006298L, 0xFF111827L, "F"),
        "지바 롯데 마린즈" to TeamBrand("⚓", 0xFF111827L, 0xFFFFFFFFL, "M"),
        "라쿠텐 골든이글즈" to TeamBrand("🦅", 0xFF860010L, 0xFFD4AF37L, "E"),
        "오릭스 버팔로스" to TeamBrand("🐃", 0xFF000033L, 0xFFB4975AL, "Bs"),
        "세이부 라이온스" to TeamBrand("🦁", 0xFF002157L, 0xFFFFFFFFL, "L"),
        // MLB (30 - parodied suffixes)
        "LA 다저즈" to TeamBrand("💙", 0xFF005A9CL, 0xFFFFFFFFL, "LA"),
        "뉴욕 양키즈" to TeamBrand("🎩", 0xFF0C2340L, 0xFFC4CED4L, "NY"),
        "뉴욕 메츠스" to TeamBrand("🗽", 0xFF002D72L, 0xFFFF5910L, "NYM"),
        "보스턴 레드삭즈" to TeamBrand("🧦", 0xFFBD3039L, 0xFF0C2340L, "B"),
        "애틀랜타 브레이브즈" to TeamBrand("🪓", 0xFFCE1141L, 0xFF13274FL, "A"),
        "휴스턴 애스트로즈" to TeamBrand("⭐", 0xFF002D62L, 0xFFEB6E1FL, "H"),
        "필라델피아 필리즈" to TeamBrand("🔔", 0xFFE81828L, 0xFF002D72L, "P"),
        "샌디에이고 파드리즈" to TeamBrand("🤎", 0xFF2F241DL, 0xFFFFC425L, "SD"),
        "샌프란시스코 자이언스" to TeamBrand("🌉", 0xFFFD5A1EL, 0xFF27251FL, "SF"),
        "샌프란시스코" to TeamBrand("🌉", 0xFFFD5A1EL, 0xFF27251FL, "SF"),
        "텍사스 레인저즈" to TeamBrand("🤠", 0xFF003278L, 0xFFC0111FL, "T"),
        "볼티모어 오리올즈" to TeamBrand("🟠", 0xFFDF4601L, 0xFF111827L, "BAL"),
        "시애틀 매리너즈" to TeamBrand("🧭", 0xFF0C2C56L, 0xFF005C5CL, "SEA"),
        "시카고 컵즈" to TeamBrand("🐻", 0xFF0E3386L, 0xFFCC3433L, "CHC"),
        "세인트루이스 카디널즈" to TeamBrand("🐦", 0xFFC41E3AL, 0xFF0C2340L, "STL"),
        "토론토 블루제이즈" to TeamBrand("🍁", 0xFF134A8EL, 0xFF1D2D5CL, "TOR"),
        "탬파베이 레이스스" to TeamBrand("🌊", 0xFF092C5CL, 0xFF8FBCE6L, "TB"),
        "클리블랜드 가디언즈" to TeamBrand("🛡️", 0xFF00385DL, 0xFFE50022L, "CLE"),
        "미네소타 트윈즈" to TeamBrand("🤝", 0xFF002B5CL, 0xFFD31145L, "MIN"),
        "디트로이트 타이거스" to TeamBrand("🐯", 0xFF0C2340L, 0xFFFA4616L, "DET"),
        "캔자스시티 로열즈" to TeamBrand("👑", 0xFF004687L, 0xFFBD9B60L, "KC"),
        "시카고 화이트삭즈" to TeamBrand("⚫", 0xFF27251FL, 0xFFC4CED4L, "CWS"),
        "LA 에인절즈" to TeamBrand("😇", 0xFFBA0021L, 0xFF003263L, "LAA"),
        "오클랜드 애슬레틱즈" to TeamBrand("🐘", 0xFF003831L, 0xFFEFB21EL, "OAK"),
        "애리조나 다이아몬드백즈" to TeamBrand("🐍", 0xFFA71930L, 0xFFE3D4ADL, "ARI"),
        "콜로라도 로키즈" to TeamBrand("⛰️", 0xFF333366L, 0xFFC4CED4L, "COL"),
        "밀워키 브루어즈" to TeamBrand("🧤", 0xFF12284BL, 0xFFFFC52FL, "MIL"),
        "신시내티 레즈스" to TeamBrand("🔴", 0xFFC6011FL, 0xFF111827L, "CIN"),
        "피츠버그 파이리츠스" to TeamBrand("🏴‍☠️", 0xFF27251FL, 0xFFFDB827L, "PIT"),
        "워싱턴 내셔널즈" to TeamBrand("🏛️", 0xFFAB0003L, 0xFF14225AL, "WSH"),
        "마이애미 말린즈" to TeamBrand("🐟", 0xFF00A3E0L, 0xFFEF3340L, "MIA"),
        // National Teams
        "대한민국 대표팀" to TeamBrand("🇰🇷", 0xFF003478L, 0xFFC60C30L, "KOR"),
        "일본 대표팀" to TeamBrand("🇯🇵", 0xFF1E293BL, 0xFFDC2626L, "JPN"),
        "미국 대표팀" to TeamBrand("🇺🇸", 0xFF1D4ED8L, 0xFFDC2626L, "USA"),
        "대만 대표팀" to TeamBrand("🇹🇼", 0xFF002868L, 0xFFEF4444L, "TPE")
    )

    private val LEGACY_TEAM_ALIAS_MAP = mapOf(
        "두산 베어스" to "두산 베어즈",
        "LG 트윈스" to "LG 트윈즈",
        "SSG 랜더스" to "SSG 랜더즈",
        "키움 히어로즈" to "키움 히어로스",
        "KT 위즈" to "KT 위즈스",
        "KIA 타이거즈" to "KIA 타이거스",
        "삼성 라이온즈" to "삼성 라이온스",
        "롯데 자이언츠" to "롯데 자이언스",
        "한화 이글스" to "한화 이글즈",
        "NC 다이노스" to "NC 다이노즈",
        "요미우리 자이언츠" to "요미우리 자이언스",
        "한신 타이거스" to "한신 타이건스",
        "한신 타이거즈" to "한신 타이건스",
        "요코하마 DeNA 베이스타즈" to "요코하마 DeNA 베이스타스",
        "히로시마 카프" to "히로시마 카프스",
        "히로시마 도요 카프" to "히로시마 카프스",
        "야쿠르트 스왈로즈" to "야쿠르트 스왈로스",
        "주니치 드래곤즈" to "주니치 드래곤스",
        "소프트뱅크 호크스" to "소프트뱅크 호크즈",
        "니혼햄 파이터스" to "니혼햄 파이터즈",
        "닛폰햄 파이터스" to "니혼햄 파이터즈",
        "지바 롯데 마린스" to "지바 롯데 마린즈",
        "치바 롯데 마린스" to "지바 롯데 마린즈",
        "라쿠텐 골든이글스" to "라쿠텐 골든이글즈",
        "오릭스 버팔로즈" to "오릭스 버팔로스",
        "세이부 라이온즈" to "세이부 라이온스",
        "LA 다저스" to "LA 다저즈",
        "뉴욕 양키스" to "뉴욕 양키즈",
        "뉴욕 메츠" to "뉴욕 메츠스",
        "보스턴 레드삭스" to "보스턴 레드삭즈",
        "애틀랜타 브레이브스" to "애틀랜타 브레이브즈",
        "휴스턴 애스트로스" to "휴스턴 애스트로즈",
        "필라델피아 필리스" to "필라델피아 필리즈",
        "샌디에이고 파드리스" to "샌디에이고 파드리즈",
        "샌프란시스코 자이언츠" to "샌프란시스코 자이언스",
        "텍사스 레인저스" to "텍사스 레인저즈",
        "볼티모어 오리올스" to "볼티모어 오리올즈",
        "시애틀 매리너스" to "시애틀 매리너즈",
        "시카고 컵스" to "시카고 컵즈",
        "세인트루이스 카디널스" to "세인트루이스 카디널즈",
        "토론토 블루제이스" to "토론토 블루제이즈",
        "탬파베이 레이스" to "탬파베이 레이스스",
        "클리블랜드 가디언스" to "클리블랜드 가디언즈",
        "미네소타 트윈스" to "미네소타 트윈즈",
        "디트로이트 타이거즈" to "디트로이트 타이거스",
        "캔자스시티 로열스" to "캔자스시티 로열즈",
        "시카고 화이트삭스" to "시카고 화이트삭즈",
        "LA 에인절스" to "LA 에인절즈",
        "애슬레틱스" to "오클랜드 애슬레틱즈",
        "애리조나 다이아몬드백스" to "애리조나 다이아몬드백즈",
        "콜로라도 로키스" to "콜로라도 로키즈",
        "밀워키 브루어스" to "밀워키 브루어즈",
        "신시내티 레즈" to "신시내티 레즈스",
        "피츠버그 파이리츠" to "피츠버그 파이리츠스",
        "워싱턴 내셔널스" to "워싱턴 내셔널즈",
        "마이애미 말린스" to "마이애미 말린즈"
    )

    fun normalizeLegacyTeamName(teamName: String): String =
        LEGACY_TEAM_ALIAS_MAP[teamName] ?: teamName

    val KOREAN_BATTER_POOL: List<KoreanPoolPlayer> = listOf(
        KoreanPoolPlayer("김하준", "MLB", "샌디에이고 파드리즈", 86, 0.812, 4.6),
        KoreanPoolPlayer("김도윤", "KBO", "KIA 타이거스", 85, 0.945, 5.2),
        KoreanPoolPlayer("박찬우", "KBO", "KIA 타이거스", 78, 0.768, 3.1),
        KoreanPoolPlayer("오지훈", "KBO", "LG 트윈즈", 77, 0.754, 2.8),
        KoreanPoolPlayer("이재훈", "KBO", "삼성 라이온스", 75, 0.771, 2.5),
        KoreanPoolPlayer("김주완", "KBO", "NC 다이노즈", 73, 0.742, 2.1),
        KoreanPoolPlayer("양현준", "한국 고교", "덕수고", 62, 0.710, 1.1)
    )

    val KOREAN_PITCHER_POOL: List<KoreanPoolPlayer> = listOf(
        KoreanPoolPlayer("안우민", "KBO", "키움 히어로스", 85, 0.620, 4.9),
        KoreanPoolPlayer("류현민", "KBO", "한화 이글즈", 84, 0.650, 4.3),
        KoreanPoolPlayer("원태윤", "KBO", "삼성 라이온스", 82, 0.670, 4.1),
        KoreanPoolPlayer("곽민", "KBO", "두산 베어즈", 80, 0.680, 3.6),
        KoreanPoolPlayer("문동우", "KBO", "한화 이글즈", 78, 0.690, 3.2),
        KoreanPoolPlayer("박영훈", "KBO", "KT 위즈스", 77, 0.640, 2.9),
        KoreanPoolPlayer("정우진", "KBO", "한화 이글즈", 72, 0.710, 1.8),
        KoreanPoolPlayer("황준우", "한국 고교", "장충고", 63, 0.730, 1.2)
    )

    val WORLD_LEAGUE_ROADMAP: List<WorldLeagueTrackItem> by lazy {
        listOf(
            // KOREA
            WorldLeagueTrackItem(
                id = "kr_hs",
                country = "KR",
                countryFlag = "🇰🇷",
                shortName = "한국 고교리그",
                fullName = "한국 고교야구 주말리그 & 전국대회",
                gradeLabel = "고교 3학년",
                gamesPerSeason = 30,
                scaleLabel = "전국 100+ 고교 팀 규모 · 시즌 30경기",
                reqOvr = 0,
                targetLeagueIdx = 0,
                teams = listOf("덕상고", "군산상일고", "덕수고", "서울고", "경기고", "광주제일고", "경북고", "경남고", "북일고", "부산고", "충암고", "휘문고", "마산고")
            ),
            WorldLeagueTrackItem(
                id = "kr_col",
                country = "KR",
                countryFlag = "🇰🇷",
                shortName = "한국 대학리그",
                fullName = "한국 대학야구 U-리그",
                gradeLabel = "대학 선수",
                gamesPerSeason = 28,
                scaleLabel = "전국 대학야구부 규모 · 시즌 28경기",
                reqOvr = 64,
                targetLeagueIdx = 3,
                teams = listOf("연세대", "고려대", "성균관대", "한양대", "경희대", "동국대", "단국대", "인하대")
            ),
            WorldLeagueTrackItem(
                id = "kr_pro",
                country = "KR",
                countryFlag = "🇰🇷",
                shortName = "KBO 1군",
                fullName = "KBO 리그 (한국 프로야구 1군)",
                gradeLabel = "KBO 프로",
                gamesPerSeason = 144,
                scaleLabel = "10개 구단 체제 · 팀당 정규시즌 144경기",
                reqOvr = 72,
                targetLeagueIdx = 4,
                teams = LEAGUES[4].teams
            ),
            // JAPAN
            WorldLeagueTrackItem(
                id = "jp_hs",
                country = "JP",
                countryFlag = "🇯🇵",
                shortName = "일본 고교리그",
                fullName = "일본 고교야구 지방/고시엔 사이클",
                gradeLabel = "고교 야구부",
                gamesPerSeason = 25,
                scaleLabel = "전국 3,700+ 고교 야구부 규모 · 시즌 25경기",
                reqOvr = 62,
                targetLeagueIdx = 2,
                teams = listOf("오사카토인고", "센다이이쿠에이고", "요코하마고", "주쿄대중경고", "고료고", "호세이대니고")
            ),
            WorldLeagueTrackItem(
                id = "jp_col",
                country = "JP",
                countryFlag = "🇯🇵",
                shortName = "일본 대학리그",
                fullName = "일본 도쿄6대학 / 동도대학 리그",
                gradeLabel = "대학 야구부",
                gamesPerSeason = 26,
                scaleLabel = "도쿄6대학·연맹 규모 · 시즌 26경기",
                reqOvr = 68,
                targetLeagueIdx = 5,
                teams = listOf("와세다대", "게이오대", "메이지대", "도요대", "아오야마가쿠인대", "호세이대")
            ),
            WorldLeagueTrackItem(
                id = "jp_pro",
                country = "JP",
                countryFlag = "🇯🇵",
                shortName = "NPB 1군",
                fullName = "NPB 센트럴·퍼시픽 리그 (12구단)",
                gradeLabel = "NPB 1군",
                gamesPerSeason = 143,
                scaleLabel = "12개 구단 체제 · 팀당 정규시즌 143경기",
                reqOvr = 78,
                targetLeagueIdx = 5,
                teams = LEAGUES[5].teams
            ),
            // USA
            WorldLeagueTrackItem(
                id = "us_hs",
                country = "US",
                countryFlag = "🇺🇸",
                shortName = "미국 고교리그",
                fullName = "미국 NFHS 고교 바시티 야구",
                gradeLabel = "US High School",
                gamesPerSeason = 30,
                scaleLabel = "전미 16,000+ 고교 프로그램 규모 · 시즌 30경기",
                reqOvr = 65,
                targetLeagueIdx = 6,
                teams = listOf("하버드-웨스트레이크", "IMG 아카데미", "마터 데이 고교", "J세라 고교", "아메리칸 헤리티지")
            ),
            WorldLeagueTrackItem(
                id = "us_col",
                country = "US",
                countryFlag = "🇺🇸",
                shortName = "NCAA D1",
                fullName = "미국 NCAA Division I 대학야구",
                gradeLabel = "NCAA D1",
                gamesPerSeason = 56,
                scaleLabel = "300+ NCAA D1 대학 규모 · 정규시즌 56경기",
                reqOvr = 74,
                targetLeagueIdx = 6,
                teams = listOf("LSU 타이거스", "웨이크 포레스트", "플로리다 게이터스", "텍사스 롱혼스", "UCLA 브루인스", "밴더빌트 코모도어스")
            ),
            WorldLeagueTrackItem(
                id = "us_pro",
                country = "US",
                countryFlag = "🇺🇸",
                shortName = "MLB",
                fullName = "MLB 메이저리그 (AL/NL 30구단)",
                gradeLabel = "MLB 메이저리거",
                gamesPerSeason = 162,
                scaleLabel = "30개 구단 체제 · 팀당 정규시즌 162경기",
                reqOvr = 85,
                targetLeagueIdx = 7,
                teams = LEAGUES[7].teams
            )
        )
    }

    val KBO_FUTURES_TRACK = WorldLeagueTrackItem(
        id = "kr_2",
        country = "KR",
        countryFlag = "🇰🇷",
        shortName = "KBO 2군",
        fullName = "KBO 퓨처스리그 (2군)",
        gradeLabel = "KBO 2군",
        gamesPerSeason = 110,
        scaleLabel = "11개 구단 체제 · 퓨처스리그 110경기",
        reqOvr = 55,
        targetLeagueIdx = 3,
        teams = LEAGUES[3].teams
    )

    val MILB_AAA_TRACK = WorldLeagueTrackItem(
        id = "us_aaa",
        country = "US",
        countryFlag = "🇺🇸",
        shortName = "MiLB AAA",
        fullName = "MiLB 트리플A",
        gradeLabel = "마이너리그 AAA",
        gamesPerSeason = 150,
        scaleLabel = "트리플A 정규시즌 150경기",
        reqOvr = 70,
        targetLeagueIdx = 6,
        teams = LEAGUES[6].teams
    )

    fun resolveWorldLeagueTrack(state: GameState): WorldLeagueTrackItem {
        val p = state.player
        val byId = WORLD_LEAGUE_ROADMAP.find { it.id == p.worldLeagueId }
        if (byId != null) {
            return if (byId.id == "kr_hs") {
                val grade = p.gradeYear.coerceIn(1, 3)
                byId.copy(gradeLabel = "고교 ${grade}학년")
            } else byId
        }
        return when (p.leagueIdx) {
            in 0..2 -> WORLD_LEAGUE_ROADMAP.first().copy(gradeLabel = "고교 ${p.gradeYear.coerceIn(1, 3)}학년")
            3 -> KBO_FUTURES_TRACK
            4 -> WORLD_LEAGUE_ROADMAP.first { it.id == "kr_pro" }
            5 -> WORLD_LEAGUE_ROADMAP.first { it.id == "jp_pro" }
            6 -> MILB_AAA_TRACK
            7 -> WORLD_LEAGUE_ROADMAP.first { it.id == "us_pro" }
            else -> WORLD_LEAGUE_ROADMAP.first()
        }
    }

    fun getTeamBrand(teamName: String): TeamBrand {
        val canonical = normalizeLegacyTeamName(teamName)
        return TEAM_BRAND_MAP[canonical]
            ?: TEAM_BRAND_MAP[teamName]
            ?: TeamBrand("⚾", 0xFF2563EBL, 0xFF94A3B8L, teamName.take(2).uppercase())
    }

    fun getStatKoreanName(key: String): String =
        ALL_STAT_DEFINITIONS.find { it.key == key }?.name ?: key

    val ONE_TIME_MISSIONS_DB: List<OneTimeMissionDef> = listOf(
        OneTimeMissionDef("M1", "시즌 첫 안타 기록", "h", 1, 0, 15),
        OneTimeMissionDef("M2", "시즌 첫 홈런 달성", "hr", 1, 0, 30),
        OneTimeMissionDef("M3", "누적 팬 15,000명 돌파", "fans", 15000, 0, 40),
        OneTimeMissionDef("M4", "투수 탈삼진 45K 돌파", "so", 45, 0, 25)
    )

    val HARDCORE_ACHIEVEMENTS_DB: List<HardcoreAchievementDef> = listOf(
        HardcoreAchievementDef("A_CYCLE", "사이클링 히트 (1회 달성)", "단일 경기 단타·2루타·3루타·홈런 달성", "cycle", 1, "히트 포 더 사이클", 0, 120, role = "batter"),
        HardcoreAchievementDef("A_200H", "단일 시즌 200안타 돌파", "시즌 안타 200개 이상 달성", "season_hits", 200, "200안타 안타왕", 0, 250, role = "batter"),
        HardcoreAchievementDef("A_3030", "30-30 클럽 가입", "시즌 30홈런 & 30도루 동시 달성", "hr_sb", 30, "30-30 호타준족", 0, 200, role = "batter"),
        HardcoreAchievementDef("A_4040", "40-40 클럽 가입", "시즌 40홈런 & 40도루 동시 달성", "hr_sb", 40, "40-40 레전드", 0, 350, role = "batter"),
        HardcoreAchievementDef("A_5050", "50-50 클럽 가입", "시즌 50홈런 & 50도루 최초 돌파", "hr_sb", 50, "50-50 전설의 개척자", 0, 600, role = "batter"),
        HardcoreAchievementDef("A_6060", "60-60 클럽 가입", "시즌 60홈런 & 60도루 불멸의 대기록", "hr_sb", 60, "60-60 야구의 신", 0, 1000, role = "batter"),
        HardcoreAchievementDef("A_NOHIT", "노히트노런 달성", "투수 등판 9이닝 무피안타 무실점", "nohit", 1, "언터처블 에이스", 0, 400, role = "pitcher"),
        HardcoreAchievementDef("A_PERFECT", "퍼펙트 게임 달성", "9이닝 무피안타·무사사구·무실점 완봉", "perfect", 1, "완벽주의 전설", 0, 800, role = "pitcher"),
        HardcoreAchievementDef("A_200K", "단일 시즌 200탈삼진", "시즌 탈삼진 200K 이상 돌파", "season_k", 200, "닥터 K 머신", 0, 320, role = "pitcher"),
        HardcoreAchievementDef("A_20WIN", "단일 시즌 20승 클럽", "시즌 20승 이상 달성", "season_wins", 20, "20승 에이스", 0, 350, role = "pitcher"),
        HardcoreAchievementDef("A_40SV", "수호신 40세이브·홀드", "시즌 세이브+홀드 40개 돌파", "season_sv_hld", 40, "철벽 마무리", 0, 300, role = "pitcher"),
        HardcoreAchievementDef("A_0ERA", "0점대 평균자책점 신화", "50이닝 이상 투구 ERA 0.99 이하", "era_sub1", 50, "무실점 마왕", 0, 600, role = "pitcher")
    )

    val LEGENDS_20_DB: List<Legend20Entry> = listOf(
        Legend20Entry("이승연 (KBO)", "KBO", "통산 467HR · 1,498RBI · 2,156H", "국민타자 · 삼성 영구결번 #36"),
        Legend20Entry("이종현 (KBO/NPB)", "KBO/NPB", "통산 1,797H · 510SB · 타율 .297", "바람의 아들 · 1994 .393 신화"),
        Legend20Entry("선동일 (KBO/NPB)", "KBO/NPB", "통산 146W · 132SV · ERA 1.20", "무등산 폭격기 · 0점대 ERA 3회"),
        Legend20Entry("박찬우 (MLB/KBO)", "MLB/KBO", "MLB 124W · 1,715SO · ERA 4.36", "코리안 특급 · 아시아 최다승"),
        Legend20Entry("추신우 (MLB/KBO)", "MLB/KBO", "MLB 218HR · 157SB · 1,671H", "출루 머신 · 아시아 최초 20-20 3회"),
        Legend20Entry("류현민 (KBO/MLB)", "KBO/MLB", "한미 통산 186W · 2,200+SO", "코리안 몬스터 · MLB ERA 1위"),
        Legend20Entry("양준현 (KBO)", "KBO", "통산 2,318H · 351HR · 1,389RBI", "양신 · 통산 OPS 1.000대 전설"),
        Legend20Entry("최정우 (KBO)", "KBO", "통산 495+HR · 1,560+RBI", "KBO 역대 통산 홈런 1위"),
        Legend20Entry("스즈키 이치마 (NPB/MLB)", "NPB/MLB", "미일 통산 4,367H · 타율 .322", "안타 제조기 · 10년 연속 200안타"),
        Legend20Entry("오타니 쇼진 (NPB/MLB)", "NPB/MLB", "50-50 클럽 · 투타 겸업 MVP 3회", "현대 야구 이도류 아이콘"),
        Legend20Entry("오 사다히로 (NPB)", "NPB", "통산 868HR · 2,170RBI · 2,786H", "세계 프로야구 최다 홈런"),
        Legend20Entry("다르빗슈 렌 (NPB/MLB)", "NPB/MLB", "미일 통산 200+W · 3,400+SO", "변화구 마스터 에이스"),
        Legend20Entry("마쓰이 히데오 (NPB/MLB)", "NPB/MLB", "미일 통산 507HR · WS MVP", "고질라 · 월드시리즈 MVP"),
        Legend20Entry("베이브 루즈 (MLB)", "MLB", "통산 714HR · 94W · OPS 1.164", "야구의 신 · 밤비노"),
        Legend20Entry("배리 본즈스 (MLB)", "MLB", "통산 762HR · 514SB · 2,935H", "MLB 단일시즌 73HR · 500-500"),
        Legend20Entry("행크 애런스 (MLB)", "MLB", "통산 755HR · 2,297RBI · 3,771H", "해머링 행크 · 통산 타점 1위"),
        Legend20Entry("윌리 메이스스 (MLB)", "MLB", "통산 660HR · 3,283H · 골드글러브 12회", "더 캐치 · 파이브툴의 정석"),
        Legend20Entry("마이크 트라우트 (MLB)", "MLB", "통산 378+HR · 212+SB · MVP 3회", "21세기 최고 중견수"),
        Legend20Entry("데릭 지터스 (MLB)", "MLB", "통산 3,465H · WS 우승 5회", "더 캡틴 · 양키즈 영구결번 #2"),
        Legend20Entry("그렉 매덕스스 (MLB)", "MLB", "통산 355W · 3,371SO · ERA 3.16", "제구의 마법사 · 사이영상 4연패")
    )

    val MULTI_UNIVERSE_PRESETS: List<MultiUniversePreset> = listOf(
        MultiUniversePreset("kr_hs", "한국 고교 (전국 주말리그 · 30G)", "kr_hs"),
        MultiUniversePreset("kr_pro", "한국 KBO 1군 (10구단 · 144G)", "kr_pro"),
        MultiUniversePreset("jp_hs", "일본 고시엔 고교 (25G)", "jp_hs"),
        MultiUniversePreset("jp_pro", "일본 NPB 1군 (12구단 · 143G)", "jp_pro"),
        MultiUniversePreset("us_col", "미국 NCAA D1 대학 (56G)", "us_col"),
        MultiUniversePreset("us_pro", "미국 MLB 메이저리그 (30구단 · 162G)", "us_pro")
    )

    fun formatNumber(value: Number): String =
        NumberFormat.getNumberInstance(Locale.KOREA).format(value)
}
