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
            teams = listOf("두온 베어킹스", "엘온 트윈스타", "에스온 랜더윙", "키온 히어로릭", "케이온 위자드", "카이온 타이건", "삼원 라이오너", "로텐 자이언터", "한온 이글릭", "엔온 다이노릭")
        ),
        LeagueDefinition(
            id = "KBO_1",
            name = "KBO 리그 (1군)",
            tier = 3,
            country = "KR",
            salary = 85_000_000L,
            teams = listOf("두온 베어킹스", "엘온 트윈스타", "에스온 랜더윙", "키온 히어로릭", "케이온 위자드", "카이온 타이건", "삼원 라이오너", "로텐 자이언터", "한온 이글릭", "엔온 다이노릭")
        ),
        LeagueDefinition(
            id = "NPB",
            name = "일본 프로야구 (NPB)",
            tier = 4,
            country = "JP",
            salary = 450_000_000L,
            teams = listOf(
                "요미리 자이언터", "한센 타이건", "요코하온 베이스타릭", "히로시온 카프리온",
                "야쿠론 스왈론", "주니온 드래고닉", "소프온 호크런", "니혼온 파이터릭",
                "지바 로텐 마리너", "라쿠온 골든이글릭", "오리온 버팔론", "세이본 라이오너"
            )
        ),
        LeagueDefinition(
            id = "MLB_AAA",
            name = "MiLB 트리플A",
            tier = 4,
            country = "US",
            salary = 180_000_000L,
            teams = listOf("오클라호마 도저릭", "스크랜턴 레일온", "더럼 불킹스", "리노 에이스런", "내슈빌 사운더", "타코마 레이니온")
        ),
        LeagueDefinition(
            id = "MLB",
            name = "메이저리그 (MLB)",
            tier = 5,
            country = "US",
            salary = 2_500_000_000L,
            teams = listOf(
                "LA 다저릭", "뉴욕 양키온", "뉴욕 메트릭", "보스턴 크림슨삭", "애틀랜타 브레이본",
                "휴스턴 애스트론", "필라델피아 필리언", "샌디에이고 파드론", "샌프란시스코 자이언터", "텍사스 레인전",
                "볼티모어 오리온", "시애틀 마리닉", "시카고 베어컵", "세인트루이스 카디논", "토론토 블루윙",
                "탬파베이 레이던", "클리블랜드 가디온", "미네소타 트윈스타", "디트로이트 타이건", "캔자스시티 로열온",
                "시카고 화이트삭온", "LA 에인절릭", "오클랜드 애슬레틱온", "애리조나 바이퍼백", "콜로라도 로키온",
                "밀워키 브루온", "신시내티 레드온", "피츠버그 파이리온", "워싱턴 내셔놀", "마이애미 말리온"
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
        FacilityDefinition("fac_10", "월드 클래스 야구 아카데미 본부", 18_000_000L, 125, "전 능력치", "최고급 개인 훈련 인프라 완성 (경험치 +125%)"),
        FacilityDefinition("fac_11", "3D 모션 캡처 바이오메카닉 랩", 26_000_000L, 140, "투구/타격 효율", "관절 토크·하체 회전 실시간 분석 (경험치 +140%)"),
        FacilityDefinition("fac_12", "VR 가상투수 실전 타격룸", 38_000_000L, 155, "선구안/컨택", "빅리그 에이스 투구 궤적 VR 대응 (경험치 +155%)"),
        FacilityDefinition("fac_13", "극저온 크라이오 회복 센터", 55_000_000L, 175, "체력/부상방지", "초저온 전신 피로 회복 시스템 (경험치 +175%)"),
        FacilityDefinition("fac_14", "에어터널 무브먼트 시뮬레이터", 78_000_000L, 195, "구종/무브먼트", "구종별 공기저항·회전 정밀 교정 (경험치 +195%)"),
        FacilityDefinition("fac_15", "스마트 포스플레이트 마운드", 110_000_000L, 220, "구속/파워", "지면반력 0.001초 단위 극대화 (경험치 +220%)"),
        FacilityDefinition("fac_16", "올인원 스포츠 데이터 센터", 155_000_000L, 245, "전 능력치", "전담 분석팀 상주 실시간 코칭 (경험치 +245%)"),
        FacilityDefinition("fac_17", "고지대 저산소 파워 챔버", 220_000_000L, 275, "지구력/구속", "심폐지구력 및 근섬유 강화 (경험치 +275%)"),
        FacilityDefinition("fac_18", "초대형 개인 멀티 콤플렉스", 320_000_000L, 310, "전 능력치", "실내·외야 통합 전용 캠프 (경험치 +310%)"),
        FacilityDefinition("fac_19", "프리미엄 메디컬 퍼포먼스 홀", 480_000_000L, 350, "전 능력치", "재활·멘탈·영양 완전 통합 케어 (경험치 +350%)"),
        FacilityDefinition("fac_20", "레전드 하이테크 베이스볼 돔", 700_000_000L, 400, "전 능력치", "세계 최고봉 개인 야구 연구소 (경험치 +400%)")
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

    val EQUIPMENT_SLOTS = listOf("배트", "글러브", "고글", "스파이크", "특수장비")

    val EQUIPMENT_DB: List<EquipmentDefinition> = listOf(
        // 1. 배트 (10종)
        EquipmentDefinition("eq_bat_1", "배트", "all", "알루미늄 연습 배트", "브론즈", 8_000L, mapOf("contact" to 2, "power" to 1)),
        EquipmentDefinition("eq_bat_6", "배트", "all", "경량 원목 트레이닝 배트", "브론즈", 14_000L, mapOf("contact" to 3, "control" to 2)),
        EquipmentDefinition("eq_bat_2", "배트", "all", "북미산 하드 메이플 배트", "실버", 45_000L, mapOf("contact" to 4, "power" to 5, "launchAngle" to 3)),
        EquipmentDefinition("eq_bat_7", "배트", "all", "웨이트 밸런스 펑고 배트", "실버", 72_000L, mapOf("power" to 6, "velocity" to 4, "stamina" to 3)),
        EquipmentDefinition("eq_bat_3", "배트", "all", "커스텀 밸런스 애쉬 배트", "골드", 180_000L, mapOf("contact" to 7, "power" to 8, "clutch" to 5)),
        EquipmentDefinition("eq_bat_8", "배트", "all", "카본 코어 플라이휠 배트", "골드", 290_000L, mapOf("launchAngle" to 8, "power" to 9, "movement" to 6)),
        EquipmentDefinition("eq_bat_4", "배트", "all", "빅리거 시그니처 어뢰 배트", "플래티넘", 850_000L, mapOf("contact" to 11, "power" to 14, "launchAngle" to 8)),
        EquipmentDefinition("eq_bat_9", "배트", "all", "프로 오더 콤포짓 배럴 배트", "플래티넘", 1_450_000L, mapOf("contact" to 13, "clutch" to 11, "kRate" to 8)),
        EquipmentDefinition("eq_bat_5", "배트", "all", "전설의 골든 슬러거 배트", "레전드", 4_200_000L, mapOf("contact" to 16, "power" to 20, "clutch" to 14)),
        EquipmentDefinition("eq_bat_10", "배트", "all", "마스터 에디션 다이아 배트", "레전드", 7_500_000L, mapOf("power" to 22, "contact" to 18, "velocity" to 12, "mental" to 12)),

        // 2. 글러브 (10종)
        EquipmentDefinition("eq_glv_1", "글러브", "all", "보급형 소가죽 글러브", "브론즈", 10_000L, mapOf("handling" to 2, "control" to 2)),
        EquipmentDefinition("eq_glv_6", "글러브", "all", "유소년 올라운드 글러브", "브론즈", 16_000L, mapOf("range" to 3, "reaction" to 2)),
        EquipmentDefinition("eq_glv_2", "글러브", "all", "일본산 킵레더 수제 글러브", "실버", 55_000L, mapOf("handling" to 5, "range" to 4, "control" to 5, "movement" to 4)),
        EquipmentDefinition("eq_glv_7", "글러브", "all", "딥포켓 내야/투수 글러브", "실버", 88_000L, mapOf("reaction" to 5, "breaking" to 5, "pitchCtrl" to 4)),
        EquipmentDefinition("eq_glv_3", "글러브", "all", "프로 오더 웹 커스텀 글러브", "골드", 220_000L, mapOf("handling" to 8, "reaction" to 7, "pitchCtrl" to 8, "breaking" to 7)),
        EquipmentDefinition("eq_glv_8", "글러브", "all", "장인 스티치 밸런스 글러브", "골드", 360_000L, mapOf("range" to 9, "handling" to 9, "control" to 9, "hrSuppress" to 6)),
        EquipmentDefinition("eq_glv_4", "글러브", "all", "골드글러브 에디션 플래티넘", "플래티넘", 950_000L, mapOf("handling" to 13, "range" to 12, "control" to 13, "movement" to 11)),
        EquipmentDefinition("eq_glv_9", "글러브", "all", "로열 킵 오더 프로 글러브", "플래티넘", 1_650_000L, mapOf("reaction" to 14, "breaking" to 13, "pitchCtrl" to 13, "handling" to 12)),
        EquipmentDefinition("eq_glv_5", "글러브", "all", "마스터피스 장인 오더 글러브", "레전드", 4_800_000L, mapOf("handling" to 18, "reaction" to 16, "control" to 18, "kRate" to 15)),
        EquipmentDefinition("eq_glv_10", "글러브", "all", "임모탈 크라운 수제 글러브", "레전드", 8_200_000L, mapOf("handling" to 21, "range" to 18, "control" to 20, "movement" to 17)),

        // 3. 고글 (10종)
        EquipmentDefinition("eq_gog_1", "고글", "all", "기본 자외선 차단 스포츠 고글", "브론즈", 7_000L, mapOf("eye" to 2, "reaction" to 2, "vsLHB" to 2)),
        EquipmentDefinition("eq_gog_5", "고글", "all", "안개 방지 클리어 렌즈 고글", "브론즈", 13_000L, mapOf("eye" to 3, "patience" to 2, "pitchCtrl" to 2)),
        EquipmentDefinition("eq_gog_2", "고글", "all", "편광 프리즘 렌즈 고글", "실버", 40_000L, mapOf("eye" to 5, "patience" to 4, "pitchCtrl" to 4)),
        EquipmentDefinition("eq_gog_6", "고글", "all", "고대비 주간 경기 전용 고글", "실버", 68_000L, mapOf("vsRHP" to 5, "vsLHP" to 5, "reaction" to 4)),
        EquipmentDefinition("eq_gog_3", "고글", "all", "야간 조명 반사 억제 고글", "골드", 160_000L, mapOf("eye" to 8, "vsRHP" to 7, "vsLHP" to 7, "hrSuppress" to 7)),
        EquipmentDefinition("eq_gog_7", "고글", "all", "와이드 앵글 미러 스포츠 고글", "골드", 260_000L, mapOf("eye" to 9, "patience" to 8, "control" to 8, "mental" to 6)),
        EquipmentDefinition("eq_gog_4", "고글", "all", "초고대비 트래킹 프로 고글", "플래티넘", 780_000L, mapOf("eye" to 13, "contact" to 10, "control" to 12)),
        EquipmentDefinition("eq_gog_8", "고글", "all", "AR 궤적 보정 티타늄 고글", "플래티넘", 1_350_000L, mapOf("eye" to 15, "patience" to 12, "kRate" to 12, "reaction" to 10)),
        EquipmentDefinition("eq_gog_9", "고글", "all", "호크아이 나노 프리즘 고글", "레전드", 3_900_000L, mapOf("eye" to 18, "contact" to 15, "control" to 16, "vsRHP" to 14)),
        EquipmentDefinition("eq_gog_10", "고글", "all", "올림피안 스펙트럼 비전 고글", "레전드", 7_200_000L, mapOf("eye" to 22, "patience" to 18, "kRate" to 17, "clutch" to 15)),

        // 4. 스파이크 (10종)
        EquipmentDefinition("eq_spk_1", "스파이크", "all", "인조잔디용 포인트화", "브론즈", 9_000L, mapOf("speed" to 2, "stamina" to 2, "pitchStamina" to 2)),
        EquipmentDefinition("eq_spk_5", "스파이크", "all", "베이직 미드컷 징 스파이크", "브론즈", 15_000L, mapOf("speed" to 3, "range" to 2, "velocity" to 2)),
        EquipmentDefinition("eq_spk_2", "스파이크", "all", "경량 카본 징 스파이크", "실버", 48_000L, mapOf("speed" to 5, "range" to 4, "velocity" to 4)),
        EquipmentDefinition("eq_spk_6", "스파이크", "all", "충격 분산 메모리폼 스파이크", "실버", 78_000L, mapOf("stamina" to 6, "pitchStamina" to 6, "mental" to 4)),
        EquipmentDefinition("eq_spk_3", "스파이크", "all", "지면반력 극대화 프로 스파이크", "골드", 200_000L, mapOf("speed" to 9, "power" to 6, "velocity" to 8, "pitchStamina" to 7)),
        EquipmentDefinition("eq_spk_7", "스파이크", "all", "토션 컨트롤 스프린트 스파이크", "골드", 320_000L, mapOf("speed" to 10, "range" to 8, "stamina" to 8, "movement" to 7)),
        EquipmentDefinition("eq_spk_4", "스파이크", "all", "에어쿠션 제로그래비티 스파이크", "플래티넘", 900_000L, mapOf("speed" to 14, "reaction" to 11, "velocity" to 13, "stamina" to 12)),
        EquipmentDefinition("eq_spk_8", "스파이크", "all", "티타늄 스터드 파이어 스파이크", "플래티넘", 1_550_000L, mapOf("velocity" to 15, "power" to 12, "pitchStamina" to 14, "speed" to 11)),
        EquipmentDefinition("eq_spk_9", "스파이크", "all", "마하 카본 리액터 스파이크", "레전드", 4_500_000L, mapOf("speed" to 19, "velocity" to 18, "stamina" to 16, "range" to 14)),
        EquipmentDefinition("eq_spk_10", "스파이크", "all", "슈퍼노바 아펙스 스파이크", "레전드", 7_900_000L, mapOf("speed" to 22, "velocity" to 21, "pitchStamina" to 18, "power" to 16)),

        // 5. 특수장비 (10종)
        EquipmentDefinition("eq_spc_4", "특수장비", "all", "탄력 스포츠 손목 아대", "브론즈", 6_500L, mapOf("stamina" to 2, "mental" to 2)),
        EquipmentDefinition("eq_spc_5", "특수장비", "all", "실리콘 밸런스 파워 밴드", "브론즈", 12_500L, mapOf("clutch" to 3, "momentum" to 2)),
        EquipmentDefinition("eq_spc_6", "특수장비", "all", "고점도 천연 송진 & 그립팩", "실버", 35_000L, mapOf("contact" to 4, "movement" to 5, "breaking" to 4)),
        EquipmentDefinition("eq_spc_7", "특수장비", "all", "프로 압박 리커버리 암슬리브", "실버", 62_000L, mapOf("pitchStamina" to 6, "stamina" to 5, "patience" to 4)),
        EquipmentDefinition("eq_spc_1", "특수장비", "all", "자석 혈액순환 파워 목걸이", "골드", 250_000L, mapOf("stamina" to 8, "mental" to 8, "clutch" to 7)),
        EquipmentDefinition("eq_spc_8", "특수장비", "all", "고농도 젤 충격흡수 가드 세트", "골드", 390_000L, mapOf("power" to 8, "velocity" to 8, "mental" to 9, "hrSuppress" to 7)),
        EquipmentDefinition("eq_spc_2", "특수장비", "all", "생체리듬 스마트 암밴드", "플래티넘", 1_100_000L, mapOf("mental" to 13, "clutch" to 12, "momentum" to 12)),
        EquipmentDefinition("eq_spc_9", "특수장비", "all", "신경반응 가속 프로 칩 밴드", "플래티넘", 1_850_000L, mapOf("reaction" to 13, "kRate" to 13, "clutch" to 13, "eye" to 11)),
        EquipmentDefinition("eq_spc_3", "특수장비", "all", "명예의 전당 유산 링", "레전드", 6_000_000L, mapOf("clutch" to 18, "mental" to 18, "power" to 14, "velocity" to 14)),
        EquipmentDefinition("eq_spc_10", "특수장비", "all", "불멸의 챔피언 시그넷 링", "레전드", 9_800_000L, mapOf("clutch" to 22, "mental" to 21, "momentum" to 19, "stamina" to 18))
    )

    val EQUIPMENT_BY_ID: Map<String, EquipmentDefinition> by lazy {
        EQUIPMENT_DB.associateBy { it.id }
    }

    val V26_SKILL_GRADES: List<String> = listOf("브론즈", "실버", "골드", "플래티넘", "레전드")

    fun normalizeSkillGrade(grade: String): String = when (grade) {
        "SS", "레전드" -> "레전드"
        "S", "플래티넘" -> "플래티넘"
        "A", "골드" -> "골드"
        "B", "실버" -> "실버"
        "C", "브론즈" -> "브론즈"
        else -> "브론즈"
    }

    enum class SkillTriggerCategory(
        val label: String,
        val motif: String,
        val badgeColorHex: Long
    ) {
        ALWAYS("상시", "diamond", 0xFF10B981L),
        SITUATION("상황", "bat", 0xFFF59E0BL),
        COURSE_PITCH("코스/구종", "seam", 0xFF38BDF8L),
        MATCHUP("상성", "shield", 0xFFE879F9L)
    }

    fun resolveSkillTriggerCategory(skill: OwnedSkill): SkillTriggerCategory {
        val name = skill.name
        val cond = skill.condition
        return when {
            skill.stat == "vsLHP" || skill.stat == "vsRHP" ||
                name.contains("우완킬러") || name.contains("좌완킬러") || name.contains("스위치") ->
                SkillTriggerCategory.MATCHUP
            skill.stat in listOf("breaking", "movement", "control", "gbRate") ||
                name.contains("팔색조") || name.contains("라이징") || name.contains("패스트볼") ||
                name.contains("그라운드볼러") || name.contains("패기") || name.contains("포지션") ->
                SkillTriggerCategory.COURSE_PITCH
            skill.stat in listOf("clutch", "kRate", "launchAngle", "power", "patience", "mental") ||
                name.contains("수호신") || name.contains("해결사") || name.contains("위압감") ||
                name.contains("대포") || name.contains("리드오프") || name.contains("저니맨") ||
                cond.contains("위기") || cond.contains("득점권") || cond.contains("접전") ->
                SkillTriggerCategory.SITUATION
            else -> SkillTriggerCategory.ALWAYS
        }
    }

    private data class SkillCore(
        val name: String,
        val type: String,
        val icon: String,
        val stat: String,
        val desc: String,
        val baseMax: Int
    )

    // 컴투스프로야구 V26 기반 스킬카드 DB (500종, 브론즈/실버/골드/플래티넘/레전드)
    val SKILL_CARDS_DB: List<SkillCardTemplate> by lazy {
        val prefixes = listOf(
            "V26", "시그니처", "임팩트", "국가대표", "골든글러브",
            "올스타", "프라임", "라이브", "포텐셜", "챔피언",
            "MVP", "클러치", "에이스", "히어로", "마스터",
            "슈퍼", "엘리트", "베테랑", "하이엔드", "파이널",
            "챌린저", "노련한", "특급", "강철", "완벽한"
        )
        val cores = listOf(
            // V26 타자 핵심 스킬
            SkillCore("핵심타자", "action", "bat_hit", "contact", "정확도·파워 및 장타 기대치 상승", 48),
            SkillCore("베테랑", "action", "crown", "eye", "모든 타격 능력치·선구안 향상", 36),
            SkillCore("위압감", "action", "flame", "power", "상대 투수 제구 압박 및 장타율 증가", 44),
            SkillCore("대포군단", "action", "fireball", "launchAngle", "홈런 및 배럴 타구 확률 상승", 46),
            SkillCore("스프레이 히터", "action", "bat_hit", "contact", "부채꼴 안타 생산 및 컨택 보정", 42),
            SkillCore("예지력", "action", "eye", "patience", "유인구 판별 및 볼넷 출루 확률 증가", 44),
            SkillCore("리드오프", "action", "bolt", "speed", "선두 타자 출루 및 주루 기동력 증가", 40),
            SkillCore("스위치 히터", "action", "target", "vsLHP", "좌·우완 투수 상대 약점 상쇄 보너스", 38),
            SkillCore("저니맨", "action", "shield", "mental", "원정·접전 상황 멘탈 집중력 강화", 34),
            SkillCore("베스트 포지션", "action", "glove", "range", "고유 수비 위치 판단력·범위 확장", 40),
            SkillCore("우완킬러", "action", "target", "vsRHP", "우완 투수 상대 타격 정확·장타 증가", 46),
            SkillCore("좌완킬러", "action", "target", "vsLHP", "좌완 투수 상대 타격 정확·장타 증가", 46),
            // V26 투수 핵심 스킬
            SkillCore("팔색조", "action", "curve", "breaking", "변화구 움직임·범타 생성 극대화", 48),
            SkillCore("슈퍼스타", "action", "crown", "velocity", "직구 구속·구위 및 경기 지배력 강화", 44),
            SkillCore("라이징 패스트볼", "action", "fireball", "movement", "상단 포심 수직 무브먼트·헛스윙 증가", 46),
            SkillCore("수호신", "action", "shield", "clutch", "세이브·위기 상황 구위 및 집중력 증가", 48),
            SkillCore("해결사", "action", "clutch", "kRate", "득점권 삼진 유도 및 실점 억제력 상승", 44),
            SkillCore("패기", "action", "flame", "control", "초반 이닝 보더라인 제구력 집중 상승", 42),
            SkillCore("도전정신", "action", "heart", "pitchStamina", "강타자 상대 체력 저하 완화 및 회복", 42),
            SkillCore("그라운드볼러", "action", "glove", "gbRate", "내야 땅볼·병살타 유도 확률 상승", 40)
        )
        // V26 5등급 수치 배율 (브론즈→실버→골드→플래티넘→레전드)
        val grades = listOf(
            "브론즈" to 0.14,
            "실버" to 0.28,
            "골드" to 0.45,
            "플래티넘" to 0.72,
            "레전드" to 1.00
        )
        val list = ArrayList<SkillCardTemplate>(500)
        var idCounter = 1
        for (p in prefixes.indices) {
            for (c in cores.indices) {
                val (g, mult) = grades[(p + c) % grades.size]
                val core = cores[c]
                val variance = -2 + ((p * 3 + c) % 5)
                val value = max(3, (core.baseMax * mult).roundToInt() + variance).coerceAtMost(48)
                val label = when {
                    p == 0 -> core.name
                    else -> "${prefixes[p]} ${core.name}"
                }
                val cond = "${core.desc} (+$value)"
                list.add(
                    SkillCardTemplate(
                        id = "sk_${idCounter.toString().padStart(3, '0')}",
                        name = label,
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
        "우완 오버" to "우완 오버 (SP)",
        "좌완 오버" to "좌완 오버 (SP)",
        "우완 쓰리쿼터" to "쓰리쿼터 (SP/RP)",
        "사이드암" to "사이드암 (RP)",
        "언더핸드" to "언더핸드 (RP)",
        "마무리투수" to "마무리투수 (CP)"
    )

    val RANDOM_PLAYER_NAMES = listOf(
        "강도현", "김태윤", "박서준", "이민재", "정우성", "최지훈", "한승우", "윤시우", "장현서", "조은찬",
        "서동하", "송재민", "배진우", "오유찬", "백승호", "신도윤", "류태양", "문지환", "허건우", "노준혁",
        "양재호", "홍성민", "임수현", "남궁민", "유시현", "안도겸", "권민준", "손예준", "전하준", "고시온"
    )

    val BATTING_THROWING_BATTER = listOf("우투우타", "우투 좌타", "좌투좌타", "좌투우타")
    val BATTING_THROWING_PITCHER = listOf("우투우타", "우투 좌타", "좌투좌타", "좌투우타")

    val PITCHER_TRAIT_POOL: List<RoleTraitDefinition> = listOf(
        RoleTraitDefinition("p_drk", "pitcher", "닥터K", "SS", "탈삼진 +5 · 구위 +3 · 제구 +1", mapOf("kRate" to 5, "movement" to 3, "control" to 1)),
        RoleTraitDefinition("p_velo", "pitcher", "구속상승", "SS", "구속 +5 · 무브먼트 +3 · 탈삼진 +1", mapOf("velocity" to 5, "movement" to 3, "kRate" to 1)),
        RoleTraitDefinition("p_eater", "pitcher", "이닝이터", "S", "투구체력 +5 · 기초체력 +3 · 제구 +1", mapOf("pitchStamina" to 5, "stamina" to 3, "control" to 1)),
        RoleTraitDefinition("p_heart", "pitcher", "강심장", "S", "멘탈 +5 · 클러치 +3 · 피장타억제 +1", mapOf("mental" to 5, "clutch" to 3, "hrSuppress" to 1)),
        RoleTraitDefinition("p_gb", "pitcher", "땅볼유도", "S", "땅볼유도 +5 · 구위 +2 · 피안타억제 +2", mapOf("gbRate" to 5, "movement" to 2, "hitSuppress" to 2)),
        RoleTraitDefinition("p_ctrl", "pitcher", "제구마스터", "S", "제구 +5 · 컨트롤 +3 · 멘탈 +1", mapOf("control" to 5, "pitchCtrl" to 3, "mental" to 1)),
        RoleTraitDefinition("p_break", "pitcher", "마구장인", "A", "구종 +4 · 구종조합 +3 · 탈삼진 +1", mapOf("breaking" to 4, "pitchMix" to 3, "kRate" to 1)),
        RoleTraitDefinition("p_suppress", "pitcher", "위기탈출", "A", "피안타억제 +4 · 피장타억제 +3 · 멘탈 +1", mapOf("hitSuppress" to 4, "hrSuppress" to 3, "mental" to 1)),
        RoleTraitDefinition("p_iron", "pitcher", "철완투수", "A", "투구체력 +4 · 회복력 +2 · 구속 +2", mapOf("pitchStamina" to 4, "stamina" to 2, "velocity" to 2)),
        RoleTraitDefinition("p_gamer", "pitcher", "승부사", "A", "클러치 +4 · 구속 +2 · 제구 +2", mapOf("clutch" to 4, "velocity" to 2, "control" to 2))
    )

    val BATTER_TRAIT_POOL: List<RoleTraitDefinition> = listOf(
        RoleTraitDefinition("b_slugger", "batter", "거포본능", "SS", "파워 +5 · 발사각 +3 · 클러치 +1", mapOf("power" to 5, "launchAngle" to 3, "clutch" to 1)),
        RoleTraitDefinition("b_clutch", "batter", "클러치히터", "SS", "클러치 +5 · 컨택 +3 · 멘탈 +1", mapOf("clutch" to 5, "contact" to 3, "mental" to 1)),
        RoleTraitDefinition("b_badball", "batter", "배드볼히터", "S", "컨택 +5 · 파워 +2 · 발사각 +2", mapOf("contact" to 5, "power" to 2, "launchAngle" to 2)),
        RoleTraitDefinition("b_steal", "batter", "도루왕", "S", "주력 +5 · 인내심 +2 · 선구안 +2", mapOf("speed" to 5, "patience" to 2, "eye" to 2)),
        RoleTraitDefinition("b_glove", "batter", "호수비", "S", "핸들링 +4 · 수비범위 +4 · 송구정확 +1", mapOf("handling" to 4, "range" to 4, "throwAcc" to 1)),
        RoleTraitDefinition("b_obp", "batter", "출루머신", "S", "선구안 +5 · 인내심 +3 · 컨택 +1", mapOf("eye" to 5, "patience" to 3, "contact" to 1)),
        RoleTraitDefinition("b_spray", "batter", "스프레이히터", "A", "컨택 +4 · 선구안 +2 · 주력 +2", mapOf("contact" to 4, "eye" to 2, "speed" to 2)),
        RoleTraitDefinition("b_cannon", "batter", "강견야수", "A", "송구파워 +4 · 송구정확 +3 · 수비범위 +1", mapOf("throwPow" to 4, "throwAcc" to 3, "range" to 1)),
        RoleTraitDefinition("b_focus", "batter", "강심장타자", "A", "멘탈 +4 · 클러치 +3 · 인내심 +1", mapOf("mental" to 4, "clutch" to 3, "patience" to 1)),
        RoleTraitDefinition("b_5tool", "batter", "만능야수", "A", "컨택 +2 · 파워 +2 · 주력 +2 · 수비범위 +2", mapOf("contact" to 2, "power" to 2, "speed" to 2, "range" to 2))
    )

    fun getTraitPoolForRole(role: String): List<RoleTraitDefinition> =
        if (role == "pitcher") PITCHER_TRAIT_POOL else BATTER_TRAIT_POOL

    fun findTraitById(id: String): RoleTraitDefinition? =
        (PITCHER_TRAIT_POOL + BATTER_TRAIT_POOL).firstOrNull { it.id == id }

    val SCHOOL_BONUSES: List<SchoolBonusDefinition> = listOf(
        SchoolBonusDefinition(
            school = "덕상고",
            archetype = "투수 명문고",
            effectLabel = "구속/제구 +2 · 훈련효율 +5%",
            statBonuses = mapOf("velocity" to 2, "control" to 2),
            trainingBonusPct = 5
        ),
        SchoolBonusDefinition(
            school = "휘문고",
            archetype = "타격 명문고",
            effectLabel = "컨택/파워 +2 · 훈련효율 +5%",
            statBonuses = mapOf("contact" to 2, "power" to 2),
            trainingBonusPct = 5
        ),
        SchoolBonusDefinition(
            school = "북일고",
            archetype = "체력·훈련 명문고",
            effectLabel = "기초/투구체력 +3 · 훈련효율 +8%",
            statBonuses = mapOf("stamina" to 3, "pitchStamina" to 3),
            trainingBonusPct = 8
        ),
        SchoolBonusDefinition(
            school = "경남고",
            archetype = "기동력·수비 명문고",
            effectLabel = "주력/수비범위 +2 · 훈련효율 +6%",
            statBonuses = mapOf("speed" to 2, "range" to 2),
            trainingBonusPct = 6
        ),
        SchoolBonusDefinition(
            school = "광주일고",
            archetype = "에이스·멘탈 명문고",
            effectLabel = "멘탈/클러치 +2 · 훈련효율 +6%",
            statBonuses = mapOf("mental" to 2, "clutch" to 2),
            trainingBonusPct = 6
        ),
        SchoolBonusDefinition(
            school = "대구상원고",
            archetype = "기본기·테크닉 명문고",
            effectLabel = "선구안/핸들링 +2 · 훈련효율 +6%",
            statBonuses = mapOf("eye" to 2, "handling" to 2),
            trainingBonusPct = 6
        )
    )

    fun getSchoolBonus(school: String): SchoolBonusDefinition =
        SCHOOL_BONUSES.firstOrNull { it.school == school } ?: SchoolBonusDefinition(
            school = school,
            archetype = "균형 명문고",
            effectLabel = "기초체력/멘탈 +1 · 훈련효율 +4%",
            statBonuses = mapOf("stamina" to 1, "mental" to 1),
            trainingBonusPct = 4
        )

    fun resolveBodyGrowthProfile(heightCm: Int, weightKg: Int, role: String): BodyGrowthProfile {
        val hM = (heightCm.coerceIn(160, 208)) / 100.0
        val bmi = weightKg.coerceIn(55, 130) / (hM * hM)
        val isPitcher = role == "pitcher"
        return when {
            (heightCm >= 186 && bmi >= 23.5) || bmi >= 26.2 -> {
                if (isPitcher) {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "장신·거구형",
                        growthStyle = "파워 피처",
                        bonusLabel = "구속 +3 · 구위 +2 · 체력 +1",
                        statBonuses = mapOf("velocity" to 3, "movement" to 2, "pitchStamina" to 1)
                    )
                } else {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "장신·거구형",
                        growthStyle = "거포 슬러거",
                        bonusLabel = "파워 +3 · 발사각 +2 · 클러치 +1",
                        statBonuses = mapOf("power" to 3, "launchAngle" to 2, "clutch" to 1)
                    )
                }
            }
            bmi < 21.6 || (heightCm <= 176 && weightKg <= 70) -> {
                if (isPitcher) {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "호리호리·경량형",
                        growthStyle = "기교파 투수",
                        bonusLabel = "제구 +3 · 변화구 +2 · 피안타억제 +1",
                        statBonuses = mapOf("control" to 3, "breaking" to 2, "hitSuppress" to 1)
                    )
                } else {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "호리호리·경량형",
                        growthStyle = "교타·주루형",
                        bonusLabel = "컨택 +2 · 주력 +3 · 수비범위 +1",
                        statBonuses = mapOf("contact" to 2, "speed" to 3, "range" to 1)
                    )
                }
            }
            bmi >= 24.4 -> {
                if (isPitcher) {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "단단·근육형",
                        growthStyle = "강속구·체력형",
                        bonusLabel = "투구체력 +3 · 구속 +2 · 멘탈 +1",
                        statBonuses = mapOf("pitchStamina" to 3, "velocity" to 2, "mental" to 1)
                    )
                } else {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "단단·근육형",
                        growthStyle = "중장거리 타자",
                        bonusLabel = "파워 +2 · 컨택 +2 · 체력 +2",
                        statBonuses = mapOf("power" to 2, "contact" to 2, "stamina" to 2)
                    )
                }
            }
            else -> {
                if (isPitcher) {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "균형 체형",
                        growthStyle = "올라운드 에이스",
                        bonusLabel = "구속/제구/구종/체력 +1",
                        statBonuses = mapOf("velocity" to 1, "control" to 1, "breaking" to 1, "pitchStamina" to 1)
                    )
                } else {
                    BodyGrowthProfile(
                        bmi = bmi,
                        bodyType = "균형 체형",
                        growthStyle = "5툴 밸런스형",
                        bonusLabel = "컨택/파워/주력/수비범위 +1",
                        statBonuses = mapOf("contact" to 1, "power" to 1, "speed" to 1, "range" to 1)
                    )
                }
            }
        }
    }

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
            stepOvr = 2,
            stepFans = 1500,
            maxLevel = 20
        ),
        InvestmentDefinition(
            key = "center",
            name = "🏢 전담 트레이닝 센터",
            cost = 0L,
            reqOvr = 42,
            desc = "모든 훈련 효율(EXP) +(Lv×5%) 영구 자동 증가",
            reqFans = 300,
            stepOvr = 2,
            stepFans = 2000,
            maxLevel = 20
        ),
        InvestmentDefinition(
            key = "gear",
            name = "👟 글로벌 용품 스폰서",
            cost = 0L,
            reqOvr = 40,
            desc = "경기당 광고 수입 +(Lv×15,000원) 자동 증가",
            reqFans = 2000,
            stepOvr = 2,
            stepFans = 2500,
            maxLevel = 20
        ),
        InvestmentDefinition(
            key = "physio",
            name = "🩺 전담 메디컬 팀",
            cost = 0L,
            reqOvr = 40,
            desc = "휴식 시 체력(HP) 회복 +(Lv×2) & 부상 방지",
            reqFans = 200,
            stepOvr = 2,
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
        // High School (KR)
        "덕상고" to TeamBrand("🦅", 0xFF1E3A8AL, 0xFFEAB308L, "DS", "power", "eagle", "DEOKSANG"),
        "덕수고" to TeamBrand("🦅", 0xFF7F1D1DL, 0xFFFBBF24L, "DS", "power", "eagle", "DEOKSU"),
        "휘문고" to TeamBrand("🐯", 0xFF1E3A8AL, 0xFFF8FAFCL, "WM", "defense", "tiger", "WHIMOON"),
        "경기고" to TeamBrand("🛡️", 0xFF064E3BL, 0xFFE2E8F0L, "KG", "defense", "shield", "KYUNGGI"),
        "서울고" to TeamBrand("⚜️", 0xFF1E40AFL, 0xFFEF4444L, "SH", "power", "star", "SEOUL"),
        "북일고" to TeamBrand("🦊", 0xFFEA580CL, 0xFF111827L, "BI", "power", "flame", "BUGIL"),
        "광주제일고" to TeamBrand("🦁", 0xFF991B1BL, 0xFFF8FAFCL, "GJ", "power", "lion", "GWANGJU"),
        "광주일고" to TeamBrand("🦁", 0xFFB45309L, 0xFFFDE68AL, "GJ", "power", "lion", "GWANGJU"),
        "경북고" to TeamBrand("🔵", 0xFF1D4ED8L, 0xFFDBEAFEL, "KB", "defense", "lion", "KYUNGBUK"),
        "부산고" to TeamBrand("⚓", 0xFF0F172AL, 0xFF38BDF8L, "BS", "defense", "anchor", "BUSAN"),
        "마산용마고" to TeamBrand("🐉", 0xFFB91C1CL, 0xFFFDE047L, "YM", "power", "dragon", "YONGMA"),
        "인천고" to TeamBrand("🌊", 0xFF0369A1L, 0xFFF8FAFCL, "IC", "speed", "wave", "INCHEON"),
        "전주고" to TeamBrand("🍀", 0xFF15803DL, 0xFFFEF08AL, "JJ", "speed", "shield", "JEONJU"),
        "유신고" to TeamBrand("⚡", 0xFF4338CAL, 0xFFFDE047L, "YS", "speed", "lightning", "YUSHIN"),
        "경남고" to TeamBrand("🐉", 0xFF047857L, 0xFFA7F3D0L, "GN", "defense", "dragon", "GYEONGNAM"),
        "대구상원고" to TeamBrand("🦅", 0xFF2563EBL, 0xFF93C5FDL, "SG", "speed", "eagle", "SANGWON"),
        "충암고" to TeamBrand("🐺", 0xFF475569L, 0xFFCBD5E1L, "CA", "defense", "wolf", "CHOONGAM"),
        "신일고" to TeamBrand("🔴", 0xFFDC2626L, 0xFFF8FAFCL, "SI", "power", "flame", "SHINIL"),
        "군산상인고" to TeamBrand("🌊", 0xFF991B1BL, 0xFFF8FAFCL, "GS", "power", "wave", "GUNSAN"),
        "군산상일고" to TeamBrand("🌊", 0xFF991B1BL, 0xFFF8FAFCL, "GS", "power", "wave", "GUNSAN"),
        "마산고" to TeamBrand("🐉", 0xFF0284C7L, 0xFFF8FAFCL, "MS", "speed", "dragon", "MASAN"),
        "장충고" to TeamBrand("🛡️", 0xFF1E3A8AL, 0xFF38BDF8L, "JC", "defense", "shield", "JANGCHUNG"),
        "배명고" to TeamBrand("🔥", 0xFFB91C1CL, 0xFFFACC15L, "BM", "power", "flame", "BAEMYUNG"),
        "강릉고" to TeamBrand("🦅", 0xFF0C4A6EL, 0xFFFACC15L, "GR", "defense", "eagle", "GANGNEUNG"),
        "제물포고" to TeamBrand("⚓", 0xFF1E3A8AL, 0xFF60A5FAL, "JP", "defense", "anchor", "JEMULPO"),
        "세광고" to TeamBrand("⚡", 0xFF0F766EL, 0xFFFBBF24L, "SK", "speed", "lightning", "SEGWANG"),
        "대구고" to TeamBrand("🦁", 0xFF1D4ED8L, 0xFFFDE047L, "DG", "power", "lion", "DAEGU"),
        // University (KR)
        "연세대" to TeamBrand("🦅", 0xFF1E3A8AL, 0xFFFFFFFFL, "Y", "defense", "eagle", "YONSEI"),
        "고려대" to TeamBrand("🐯", 0xFF881337L, 0xFFFDE68AL, "K", "power", "tiger", "KOREA U"),
        "성균관대" to TeamBrand("🌿", 0xFF14532DL, 0xFFFACC15L, "SK", "defense", "leaf", "SKKU"),
        "한양대" to TeamBrand("🦁", 0xFF1D4ED8L, 0xFF93C5FDL, "HY", "power", "lion", "HANYANG"),
        "중앙대" to TeamBrand("🐉", 0xFF0284C7L, 0xFFEF4444L, "CA", "speed", "dragon", "CHUNGANG"),
        "경희대" to TeamBrand("🦁", 0xFF7F1D1DL, 0xFFD97706L, "KH", "defense", "lion", "KYUNGHEE"),
        "동국대" to TeamBrand("🐘", 0xFFC2410CL, 0xFFFFFFFFL, "DG", "power", "shield", "DONGGUK"),
        "단국대" to TeamBrand("🐻", 0xFF1E40AFL, 0xFFCBD5E1L, "DK", "power", "bear", "DANKOOK"),
        "영남대" to TeamBrand("🦅", 0xFF0369A1L, 0xFFFBBF24L, "YN", "speed", "eagle", "YEUNGNAM"),
        "동의대" to TeamBrand("🐢", 0xFF0F766EL, 0xFFFFFFFFL, "DE", "defense", "shield", "DONG-EUI"),
        "인하대" to TeamBrand("🌊", 0xFF0284C7L, 0xFFFFFFFFL, "IH", "speed", "wave", "INHA"),
        // Japan HS & University
        "오사카토인고" to TeamBrand("🏯", 0xFF1E3A8AL, 0xFFF8FAFCL, "OT", "power", "star", "TOIN"),
        "센다이이쿠에이고" to TeamBrand("🦁", 0xFF1D4ED8L, 0xFFFACC15L, "SI", "speed", "lion", "IKUEI"),
        "요코하마고" to TeamBrand("⚓", 0xFF0F172AL, 0xFF38BDF8L, "YH", "defense", "anchor", "YOKOHAMA"),
        "주쿄대중경고" to TeamBrand("🛡️", 0xFF991B1BL, 0xFFF8FAFCL, "CK", "defense", "shield", "CHUKYO"),
        "고료고" to TeamBrand("🔥", 0xFFB91C1CL, 0xFFFFFFFFL, "KR", "power", "flame", "KORYO"),
        "호세이대니고" to TeamBrand("🦊", 0xFFEA580CL, 0xFF1E3A8AL, "H2", "speed", "flame", "HOSEI 2"),
        "와세다대" to TeamBrand("🌾", 0xFF7F1D1DL, 0xFFFFFFFFL, "W", "defense", "star", "WASEDA"),
        "게이오대" to TeamBrand("✒️", 0xFF1E3A8AL, 0xFFDC2626L, "KO", "speed", "shield", "KEIO"),
        "메이지대" to TeamBrand("🟣", 0xFF581C87L, 0xFFFFFFFFL, "MJ", "power", "crown", "MEIJI"),
        "도요대" to TeamBrand("🔵", 0xFF0369A1L, 0xFFFFFFFFL, "TY", "defense", "wave", "TOYO"),
        "아오야마가쿠인대" to TeamBrand("🌲", 0xFF166534L, 0xFFFFFFFFL, "AG", "speed", "leaf", "AOYAMA"),
        "호세이대" to TeamBrand("🟧", 0xFFEA580CL, 0xFF1E3A8AL, "HS", "power", "flame", "HOSEI"),
        // US HS & NCAA D1
        "하버드-웨스트레이크" to TeamBrand("🐺", 0xFF991B1BL, 0xFFFFFFFFL, "HW", "defense", "wolf", "WOLVERINES"),
        "IMG 아카데미" to TeamBrand("⚡", 0xFF0284C7L, 0xFFFACC15L, "IMG", "speed", "lightning", "ASCENDERS"),
        "마터 데이 고교" to TeamBrand("🦁", 0xFFDC2626L, 0xFFFFFFFFL, "MD", "power", "lion", "MONARCHS"),
        "J세라 고교" to TeamBrand("🛡️", 0xFF1E3A8AL, 0xFFFBBF24L, "JS", "defense", "shield", "LIONS"),
        "아메리칸 헤리티지" to TeamBrand("🦅", 0xFF111827L, 0xFFFACC15L, "AH", "speed", "eagle", "PATRIOTS"),
        "루이지애나 타이건" to TeamBrand("🐯", 0xFF581C87L, 0xFFFACC15L, "LSU", "power", "tiger", "TIGUN"),
        "웨이크 디컨릭" to TeamBrand("🎩", 0xFF111827L, 0xFFD4AF37L, "WF", "defense", "crown", "DEACONS"),
        "플로리다 게이터릭" to TeamBrand("🐊", 0xFF0021A5L, 0xFFFA4616L, "UF", "power", "dino", "GATORIC"),
        "텍사스 롱혼릭" to TeamBrand("🐂", 0xFFBF5700L, 0xFFFFFFFFL, "TEX", "power", "bull", "LONGHORN"),
        "LA 브루인릭" to TeamBrand("🐻", 0xFF2774AEL, 0xFFFFD100L, "UCLA", "speed", "bear", "BRUINIC"),
        "내슈빌 코모도릭" to TeamBrand("⚓", 0xFF111827L, 0xFFCFAE70L, "VAN", "defense", "anchor", "COMMODOR"),
        // KBO (10 - distinctly fictionalized club names & motifs)
        "두온 베어킹스" to TeamBrand("🐻", 0xFF1A1E44L, 0xFFEF4444L, "DB", "power", "bear", "BEARKINGS"),
        "엘온 트윈스타" to TeamBrand("⭐", 0xFFC30452L, 0xFFF8FAFCL, "LT", "speed", "twin", "TWINSTAR"),
        "에스온 랜더윙" to TeamBrand("🛸", 0xFFCE0E2DL, 0xFFFFB81CL, "SL", "power", "lander", "LANDERWING"),
        "키온 히어로릭" to TeamBrand("🛡️", 0xFF6B0F24L, 0xFFE6C27AL, "KH", "speed", "hero", "HEROIC"),
        "케이온 위자드" to TeamBrand("🧙", 0xFF111827L, 0xFFEF4444L, "KW", "defense", "wizard", "WIZARD"),
        "카이온 타이건" to TeamBrand("🐯", 0xFFD90429L, 0xFFF8FAFCL, "KAI", "power", "tiger", "TIGUN"),
        "삼원 라이오너" to TeamBrand("🦁", 0xFF074CA1L, 0xFFE2E8F0L, "SW", "defense", "lion", "LIONER"),
        "로텐 자이언터" to TeamBrand("⚓", 0xFF041E42L, 0xFFE11D48L, "RG", "power", "giant", "GIANTER"),
        "한온 이글릭" to TeamBrand("🦅", 0xFFFF6600L, 0xFF0F172AL, "HE", "speed", "eagle", "EAGLIC"),
        "엔온 다이노릭" to TeamBrand("🦖", 0xFF1D4E89L, 0xFFD4AF70L, "ND", "power", "dino", "DINORIC"),
        // NPB (12 - distinctly fictionalized club names & motifs)
        "요미리 자이언터" to TeamBrand("🔥", 0xFFEA580CL, 0xFF111827L, "YJ", "power", "giant", "GIANTER"),
        "한센 타이건" to TeamBrand("🐯", 0xFFEAB308L, 0xFF111827L, "HT", "power", "tiger", "TIGUN"),
        "요코하온 베이스타릭" to TeamBrand("⭐", 0xFF00529BL, 0xFF38BDF8L, "YB", "speed", "star", "BAYSTARIC"),
        "히로시온 카프리온" to TeamBrand("🔥", 0xFFE11D48L, 0xFFFFFFFFL, "HC", "speed", "flame", "CARPRION"),
        "야쿠론 스왈론" to TeamBrand("🦅", 0xFF003366L, 0xFF98C000L, "YS", "speed", "bird", "SWALLON"),
        "주니온 드래고닉" to TeamBrand("🐉", 0xFF003399L, 0xFFE2E8F0L, "CD", "defense", "dragon", "DRAGONIC"),
        "소프온 호크런" to TeamBrand("🦅", 0xFFF5C700L, 0xFF111827L, "SH", "power", "eagle", "HAWKRUN"),
        "니혼온 파이터릭" to TeamBrand("🦊", 0xFF006298L, 0xFF38BDF8L, "NF", "speed", "hero", "FIGHTERIC"),
        "지바 로텐 마리너" to TeamBrand("⚓", 0xFF1E293BL, 0xFFFFFFFFL, "CM", "defense", "anchor", "MARINER"),
        "라쿠온 골든이글릭" to TeamBrand("🦅", 0xFF860010L, 0xFFD4AF37L, "RE", "power", "eagle", "EAGLIC"),
        "오리온 버팔론" to TeamBrand("🐃", 0xFF0B1340L, 0xFFCFAE70L, "OB", "defense", "bull", "BUFFALON"),
        "세이본 라이오너" to TeamBrand("🦁", 0xFF002D72L, 0xFF93C5FDL, "SLB", "speed", "lion", "LIONER"),
        // MiLB AAA (6)
        "오클라호마 도저릭" to TeamBrand("⭐", 0xFF005A9CL, 0xFFFFFFFFL, "OKC", "power", "star", "DOZERIC"),
        "스크랜턴 레일온" to TeamBrand("⚡", 0xFF0C2340L, 0xFFEF4444L, "SWB", "defense", "rail", "RAILON"),
        "더럼 불킹스" to TeamBrand("🐂", 0xFF092C5CL, 0xFFF97316L, "DUR", "power", "bull", "BULLKINGS"),
        "리노 에이스런" to TeamBrand("🦅", 0xFF0F172AL, 0xFF38BDF8L, "RNO", "speed", "eagle", "ACERUN"),
        "내슈빌 사운더" to TeamBrand("⚡", 0xFF991B1BL, 0xFFFDE047L, "NAS", "speed", "lightning", "SOUNDER"),
        "타코마 레이니온" to TeamBrand("⛰️", 0xFF0C2C56L, 0xFF14B8A6L, "TAC", "defense", "mountain", "RAINION"),
        // MLB (30 - distinctly fictionalized club names & motifs)
        "LA 다저릭" to TeamBrand("💙", 0xFF005A9CL, 0xFFFFFFFFL, "LA", "defense", "star", "DODGERIC"),
        "뉴욕 양키온" to TeamBrand("👑", 0xFF0C2340L, 0xFFE2E8F0L, "NY", "power", "crown", "YANKION"),
        "뉴욕 메트릭" to TeamBrand("🔥", 0xFF002D72L, 0xFFFF5910L, "NYM", "defense", "flame", "METRIC"),
        "보스턴 크림슨삭" to TeamBrand("🔥", 0xFFBD3039L, 0xFF0C2340L, "BOS", "power", "flame", "CRIMSON"),
        "애틀랜타 브레이본" to TeamBrand("⚡", 0xFFCE1141L, 0xFF13274FL, "ATL", "power", "lightning", "BRAVEON"),
        "휴스턴 애스트론" to TeamBrand("⭐", 0xFF002D62L, 0xFFEB6E1FL, "HOU", "speed", "star", "ASTRON"),
        "필라델피아 필리언" to TeamBrand("🛡️", 0xFFE81828L, 0xFF002D72L, "PHI", "power", "shield", "PHILLION"),
        "샌디에이고 파드론" to TeamBrand("⚓", 0xFF2F241DL, 0xFFFFC425L, "SD", "defense", "anchor", "PADRON"),
        "샌프란시스코 자이언터" to TeamBrand("🔥", 0xFFEA580CL, 0xFF18181BL, "SF", "power", "giant", "GIANTER"),
        "샌프란시스코" to TeamBrand("🔥", 0xFFEA580CL, 0xFF18181BL, "SF", "power", "giant", "GIANTER"),
        "텍사스 레인전" to TeamBrand("⭐", 0xFF003278L, 0xFFC0111FL, "TEX", "power", "star", "RANGION"),
        "볼티모어 오리온" to TeamBrand("🐦", 0xFFDF4601L, 0xFF111827L, "BAL", "speed", "bird", "ORION"),
        "시애틀 마리닉" to TeamBrand("⚓", 0xFF0C2C56L, 0xFF0D9488L, "SEA", "defense", "anchor", "MARINIC"),
        "시카고 베어컵" to TeamBrand("🐻", 0xFF0E3386L, 0xFFDC2626L, "CHC", "defense", "bear", "BEARCUB"),
        "세인트루이스 카디논" to TeamBrand("🐦", 0xFFC41E3AL, 0xFF0C2340L, "STL", "defense", "bird", "CARDINON"),
        "토론토 블루윙" to TeamBrand("🍁", 0xFF134A8EL, 0xFF38BDF8L, "TOR", "speed", "lander", "BLUEWING"),
        "탬파베이 레이던" to TeamBrand("🌊", 0xFF092C5CL, 0xFF7DD3FCL, "TB", "speed", "ray", "RAYDON"),
        "클리블랜드 가디온" to TeamBrand("🛡️", 0xFF00385DL, 0xFFE50022L, "CLE", "defense", "hero", "GUARDION"),
        "미네소타 트윈스타" to TeamBrand("⭐", 0xFF002B5CL, 0xFFD31145L, "MIN", "power", "twin", "TWINSTAR"),
        "디트로이트 타이건" to TeamBrand("🐯", 0xFF0C2340L, 0xFFFA4616L, "DET", "defense", "tiger", "TIGUN"),
        "캔자스시티 로열온" to TeamBrand("👑", 0xFF004687L, 0xFFD4AF37L, "KC", "speed", "crown", "ROYALON"),
        "시카고 화이트삭온" to TeamBrand("⚡", 0xFF1F2937L, 0xFFE2E8F0L, "CWS", "defense", "lightning", "SOXON"),
        "LA 에인절릭" to TeamBrand("⭐", 0xFFBA0021L, 0xFF003263L, "LAA", "power", "lander", "ANGELIC"),
        "오클랜드 애슬레틱온" to TeamBrand("🐘", 0xFF065F46L, 0xFFEFB21EL, "OAK", "speed", "shield", "ATHLETIC"),
        "애리조나 바이퍼백" to TeamBrand("🐍", 0xFFA71930L, 0xFFE3D4ADL, "ARI", "speed", "snake", "VIPER"),
        "콜로라도 로키온" to TeamBrand("⛰️", 0xFF3B0764L, 0xFFCBD5E1L, "COL", "power", "mountain", "ROCKION"),
        "밀워키 브루온" to TeamBrand("🛡️", 0xFF12284BL, 0xFFFFC52FL, "MIL", "defense", "crown", "BREWON"),
        "신시내티 레드온" to TeamBrand("🔥", 0xFFC6011FL, 0xFF111827L, "CIN", "speed", "flame", "REDON"),
        "피츠버그 파이리온" to TeamBrand("⚓", 0xFF18181BL, 0xFFFDB827L, "PIT", "power", "pirate", "PIRION"),
        "워싱턴 내셔놀" to TeamBrand("🦅", 0xFFAB0003L, 0xFF14225AL, "WSH", "defense", "eagle", "NATIONOL"),
        "마이애미 말리온" to TeamBrand("🌊", 0xFF0284C7L, 0xFFEF3340L, "MIA", "speed", "marlin", "MARLION"),
        // National Teams (also backed by generated 3D metallic crest drawables)
        "대한민국 대표팀" to TeamBrand("🇰🇷", 0xFF003478L, 0xFFC60C30L, "KOR", "defense", "flag_kr", "KOREA"),
        "일본 대표팀" to TeamBrand("🇯🇵", 0xFF0F172AL, 0xFFDC2626L, "JPN", "defense", "flag_jp", "JAPAN"),
        "미국 대표팀" to TeamBrand("🇺🇸", 0xFF1D4ED8L, 0xFFDC2626L, "USA", "power", "flag_us", "TEAM USA"),
        "대만 대표팀" to TeamBrand("🇹🇼", 0xFF002868L, 0xFFEF4444L, "TPE", "speed", "flag_tw", "TAIPEI")
    )

    private val LEGACY_TEAM_ALIAS_MAP = mapOf(
        // KBO legacy real + v1 parody -> canonical
        "두산 베어스" to "두온 베어킹스",
        "두산 베어즈" to "두온 베어킹스",
        "두산 베어킹스" to "두온 베어킹스",
        "LG 트윈스" to "엘온 트윈스타",
        "LG 트윈즈" to "엘온 트윈스타",
        "LG 트윈스타" to "엘온 트윈스타",
        "SSG 랜더스" to "에스온 랜더윙",
        "SSG 랜더즈" to "에스온 랜더윙",
        "SSG 스카이랜더" to "에스온 랜더윙",
        "키움 히어로즈" to "키온 히어로릭",
        "키움 히어로스" to "키온 히어로릭",
        "키움 히어로릭" to "키온 히어로릭",
        "KT 위즈" to "케이온 위자드",
        "KT 위즈스" to "케이온 위자드",
        "KT 위자드" to "케이온 위자드",
        "KIA 타이거즈" to "카이온 타이건",
        "KIA 타이거스" to "카이온 타이건",
        "KIA 타이건" to "카이온 타이건",
        "삼성 라이온즈" to "삼원 라이오너",
        "삼성 라이온스" to "삼원 라이오너",
        "삼성 라이오너" to "삼원 라이오너",
        "롯데 자이언츠" to "로텐 자이언터",
        "롯데 자이언스" to "로텐 자이언터",
        "롯데 자이언터" to "로텐 자이언터",
        "한화 이글스" to "한온 이글릭",
        "한화 이글즈" to "한온 이글릭",
        "한화 이글릭" to "한온 이글릭",
        "NC 다이노스" to "엔온 다이노릭",
        "NC 다이노즈" to "엔온 다이노릭",
        "NC 다이노릭" to "엔온 다이노릭",
        // NPB legacy real + v1 parody -> canonical
        "요미우리 자이언츠" to "요미리 자이언터",
        "요미우리 자이언스" to "요미리 자이언터",
        "요미우리 자이언터" to "요미리 자이언터",
        "한신 타이거스" to "한센 타이건",
        "한신 타이거즈" to "한센 타이건",
        "한신 타이건스" to "한센 타이건",
        "한신 타이건" to "한센 타이건",
        "요코하마 DeNA 베이스타즈" to "요코하온 베이스타릭",
        "요코하마 DeNA 베이스타스" to "요코하온 베이스타릭",
        "요코하마 베이스타릭" to "요코하온 베이스타릭",
        "히로시마 카프" to "히로시온 카프리온",
        "히로시마 도요 카프" to "히로시온 카프리온",
        "히로시마 카프스" to "히로시온 카프리온",
        "히로시마 카프리온" to "히로시온 카프리온",
        "야쿠르트 스왈로즈" to "야쿠론 스왈론",
        "야쿠르트 스왈로스" to "야쿠론 스왈론",
        "야쿠르트 스왈론" to "야쿠론 스왈론",
        "주니치 드래곤즈" to "주니온 드래고닉",
        "주니치 드래곤스" to "주니온 드래고닉",
        "주니치 드래고닉" to "주니온 드래고닉",
        "소프트뱅크 호크스" to "소프온 호크런",
        "소프트뱅크 호크즈" to "소프온 호크런",
        "소프트뱅크 호크런" to "소프온 호크런",
        "니혼햄 파이터스" to "니혼온 파이터릭",
        "닛폰햄 파이터스" to "니혼온 파이터릭",
        "니혼햄 파이터즈" to "니혼온 파이터릭",
        "니혼햄 파이터릭" to "니혼온 파이터릭",
        "지바 롯데 마린스" to "지바 로텐 마리너",
        "치바 롯데 마린스" to "지바 로텐 마리너",
        "지바 롯데 마린즈" to "지바 로텐 마리너",
        "지바 롯데 마리너" to "지바 로텐 마리너",
        "라쿠텐 골든이글스" to "라쿠온 골든이글릭",
        "라쿠텐 골든이글즈" to "라쿠온 골든이글릭",
        "라쿠텐 골든이글릭" to "라쿠온 골든이글릭",
        "오릭스 버팔로즈" to "오리온 버팔론",
        "오릭스 버팔로스" to "오리온 버팔론",
        "오릭스 버팔론" to "오리온 버팔론",
        "세이부 라이온즈" to "세이본 라이오너",
        "세이부 라이온스" to "세이본 라이오너",
        "세이부 라이오너" to "세이본 라이오너",
        // NCAA & MiLB legacy
        "LSU 타이거스" to "루이지애나 타이건",
        "웨이크 포레스트" to "웨이크 디컨릭",
        "플로리다 게이터스" to "플로리다 게이터릭",
        "텍사스 롱혼스" to "텍사스 롱혼릭",
        "UCLA 브루인스" to "LA 브루인릭",
        "밴더빌트 코모도어스" to "내슈빌 코모도릭",
        "오클라호마시티" to "오클라호마 도저릭",
        "오클라호마 도저스" to "오클라호마 도저릭",
        "스크랜턴" to "스크랜턴 레일온",
        "더럼 불스" to "더럼 불킹스",
        "리노 에이시스" to "리노 에이스런",
        "내슈빌 사운즈" to "내슈빌 사운더",
        "타코마 레이니어스" to "타코마 레이니온",
        // MLB legacy real -> canonical
        "LA 다저스" to "LA 다저릭",
        "LA 다저즈" to "LA 다저릭",
        "뉴욕 양키스" to "뉴욕 양키온",
        "뉴욕 양키즈" to "뉴욕 양키온",
        "뉴욕 메츠" to "뉴욕 메트릭",
        "뉴욕 메츠스" to "뉴욕 메트릭",
        "보스턴 레드삭스" to "보스턴 크림슨삭",
        "보스턴 레드삭즈" to "보스턴 크림슨삭",
        "애틀랜타 브레이브스" to "애틀랜타 브레이본",
        "애틀랜타 브레이브즈" to "애틀랜타 브레이본",
        "휴스턴 애스트로스" to "휴스턴 애스트론",
        "휴스턴 애스트로즈" to "휴스턴 애스트론",
        "필라델피아 필리스" to "필라델피아 필리언",
        "필라델피아 필리즈" to "필라델피아 필리언",
        "샌디에이고 파드리스" to "샌디에이고 파드론",
        "샌디에이고 파드리즈" to "샌디에이고 파드론",
        "샌프란시스코 자이언츠" to "샌프란시스코 자이언터",
        "샌프란시스코 자이언스" to "샌프란시스코 자이언터",
        "텍사스 레인저스" to "텍사스 레인전",
        "텍사스 레인저즈" to "텍사스 레인전",
        "볼티모어 오리올스" to "볼티모어 오리온",
        "볼티모어 오리올즈" to "볼티모어 오리온",
        "시애틀 매리너스" to "시애틀 마리닉",
        "시애틀 매리너즈" to "시애틀 마리닉",
        "시카고 컵스" to "시카고 베어컵",
        "시카고 컵즈" to "시카고 베어컵",
        "세인트루이스 카디널스" to "세인트루이스 카디논",
        "세인트루이스 카디널즈" to "세인트루이스 카디논",
        "토론토 블루제이스" to "토론토 블루윙",
        "토론토 블루제이즈" to "토론토 블루윙",
        "탬파베이 레이스" to "탬파베이 레이던",
        "탬파베이 레이스스" to "탬파베이 레이던",
        "클리블랜드 가디언스" to "클리블랜드 가디온",
        "클리블랜드 가디언즈" to "클리블랜드 가디온",
        "미네소타 트윈스" to "미네소타 트윈스타",
        "미네소타 트윈즈" to "미네소타 트윈스타",
        "디트로이트 타이거즈" to "디트로이트 타이건",
        "디트로이트 타이거스" to "디트로이트 타이건",
        "캔자스시티 로열스" to "캔자스시티 로열온",
        "캔자스시티 로열즈" to "캔자스시티 로열온",
        "시카고 화이트삭스" to "시카고 화이트삭온",
        "시카고 화이트삭즈" to "시카고 화이트삭온",
        "LA 에인절스" to "LA 에인절릭",
        "LA 에인절즈" to "LA 에인절릭",
        "애슬레틱스" to "오클랜드 애슬레틱온",
        "오클랜드 애슬레틱즈" to "오클랜드 애슬레틱온",
        "애리조나 다이아몬드백스" to "애리조나 바이퍼백",
        "애리조나 다이아몬드백즈" to "애리조나 바이퍼백",
        "콜로라도 로키스" to "콜로라도 로키온",
        "콜로라도 로키즈" to "콜로라도 로키온",
        "밀워키 브루어스" to "밀워키 브루온",
        "밀워키 브루어즈" to "밀워키 브루온",
        "신시내티 레즈" to "신시내티 레드온",
        "신시내티 레즈스" to "신시내티 레드온",
        "피츠버그 파이리츠" to "피츠버그 파이리온",
        "피츠버그 파이리츠스" to "피츠버그 파이리온",
        "워싱턴 내셔널스" to "워싱턴 내셔놀",
        "워싱턴 내셔널즈" to "워싱턴 내셔놀",
        "마이애미 말린스" to "마이애미 말리온",
        "마이애미 말린즈" to "마이애미 말리온"
    )

    fun normalizeLegacyTeamName(teamName: String): String =
        LEGACY_TEAM_ALIAS_MAP[teamName] ?: teamName

    private fun buildExpandedKoreanBatterPool(): List<KoreanPoolPlayer> {
        val flagship = listOf(
            // C (포수)
            KoreanPoolPlayer("양의준", "KBO", "두온 베어킹스", 84, 0.875, 4.6, "C"),
            KoreanPoolPlayer("강민우", "KBO", "삼원 라이오너", 79, 0.802, 3.2, "C"),
            KoreanPoolPlayer("박동훈", "KBO", "엘온 트윈스타", 78, 0.790, 3.0, "C"),
            // 1B (1루수)
            KoreanPoolPlayer("나승윤", "KBO", "로텐 자이언터", 78, 0.818, 3.3, "1B"),
            KoreanPoolPlayer("박병훈", "KBO", "삼원 라이오너", 77, 0.805, 2.7, "1B"),
            KoreanPoolPlayer("오재윤", "KBO", "에스온 랜더윙", 74, 0.768, 2.2, "1B"),
            // 2B (2루수)
            KoreanPoolPlayer("김혜윤", "MLB", "LA 다저릭", 82, 0.798, 4.1, "2B"),
            KoreanPoolPlayer("박민훈", "KBO", "엔온 다이노릭", 79, 0.785, 3.4, "2B"),
            KoreanPoolPlayer("김선민", "KBO", "카이온 타이건", 76, 0.762, 2.8, "2B"),
            // 3B (3루수)
            KoreanPoolPlayer("김도윤", "KBO", "카이온 타이건", 86, 0.945, 5.2, "3B"),
            KoreanPoolPlayer("최정훈", "KBO", "에스온 랜더윙", 83, 0.892, 4.4, "3B"),
            KoreanPoolPlayer("노시훈", "KBO", "한온 이글릭", 80, 0.838, 3.6, "3B"),
            // SS (유격수)
            KoreanPoolPlayer("김하준", "MLB", "샌디에이고 파드론", 86, 0.812, 4.6, "SS"),
            KoreanPoolPlayer("오지훈", "KBO", "엘온 트윈스타", 78, 0.758, 3.0, "SS"),
            KoreanPoolPlayer("박찬우", "KBO", "카이온 타이건", 77, 0.745, 2.9, "SS"),
            // LF (좌익수)
            KoreanPoolPlayer("구자운", "KBO", "삼원 라이오너", 83, 0.896, 4.5, "LF"),
            KoreanPoolPlayer("김현준", "KBO", "엘온 트윈스타", 77, 0.782, 2.6, "LF"),
            KoreanPoolPlayer("문성민", "KBO", "엘온 트윈스타", 75, 0.755, 2.3, "LF"),
            // CF (중견수)
            KoreanPoolPlayer("이정훈", "MLB", "샌프란시스코 자이언터", 85, 0.835, 4.7, "CF"),
            KoreanPoolPlayer("정수민", "KBO", "두온 베어킹스", 78, 0.748, 3.1, "CF"),
            KoreanPoolPlayer("박해윤", "KBO", "엘온 트윈스타", 75, 0.720, 2.5, "CF"),
            // RF (우익수)
            KoreanPoolPlayer("나성훈", "KBO", "카이온 타이건", 81, 0.865, 3.9, "RF"),
            KoreanPoolPlayer("윤동훈", "KBO", "로텐 자이언터", 78, 0.808, 3.2, "RF"),
            KoreanPoolPlayer("최지윤", "KBO", "에스온 랜더윙", 75, 0.752, 2.4, "RF"),
            // DH (지명타자)
            KoreanPoolPlayer("강백훈", "KBO", "케이온 위자드", 82, 0.870, 3.7, "DH"),
            KoreanPoolPlayer("전준훈", "KBO", "로텐 자이언터", 79, 0.832, 3.0, "DH"),
            KoreanPoolPlayer("김재훈", "KBO", "두온 베어킹스", 76, 0.790, 2.4, "DH")
        )
        val kboClubs = listOf(
            "두온 베어킹스", "엘온 트윈스타", "에스온 랜더윙", "키온 히어로릭", "케이온 위자드",
            "카이온 타이건", "삼원 라이오너", "로텐 자이언터", "한온 이글릭", "엔온 다이노릭"
        )
        val surnames = listOf("김", "이", "박", "최", "정", "강", "조", "윤", "장", "임", "한", "오", "서", "신", "권", "황", "안", "송", "홍", "문")
        val givenByPos = mapOf(
            "C" to listOf("형준", "성우", "태곤", "준태", "기연", "재성", "도현", "건우", "민재", "시원", "우성", "현수", "승현", "동욱", "지완", "진영", "태양"),
            "1B" to listOf("지환", "의성", "보경", "성범", "혁준", "태훈", "재일", "경민", "석환", "진혁", "민혁", "승엽", "호준", "우진", "도영", "수빈", "찬호"),
            "2B" to listOf("지찬", "태진", "상수", "주원", "민석", "현종", "영빈", "재원", "시후", "성빈", "준서", "동현", "우석", "경수", "건희", "태현", "진성"),
            "3B" to listOf("휘집", "경원", "웅빈", "수안", "보성", "재현", "태윤", "승민", "동희", "지훈", "성훈", "우주", "현빈", "준호", "민우", "기훈", "찬영"),
            "SS" to listOf("주환", "성한", "영웅", "재호", "승호", "민성", "도현", "현우", "태경", "지석", "준영", "우현", "건호", "시훈", "진우", "경태", "동건"),
            "LF" to listOf("진성", "건창", "우성", "성규", "현수", "태완", "민기", "재훈", "준혁", "승원", "도훈", "시현", "경호", "지민", "우영", "찬희", "동우"),
            "CF" to listOf("창기", "승준", "호연", "성빈", "원석", "태성", "지웅", "민준", "현석", "도원", "준우", "경민", "시우", "재민", "건율", "우진", "동혁"),
            "RF" to listOf("성문", "은성", "재원", "태곤", "민호", "현수", "지혁", "승우", "도윤", "준기", "우성", "경준", "시환", "진호", "건우", "찬솔", "동욱"),
            "DH" to listOf("동원", "형우", "대호", "성훈", "진욱", "태산", "민규", "현준", "지환", "승민", "도겸", "준범", "우혁", "경진", "시원", "재욱", "찬혁")
        )
        val batterPositions = listOf("C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH")
        val result = flagship.toMutableList()
        val usedNames = flagship.map { it.name }.toMutableSet()
        batterPositions.forEachIndexed { pIdx, pos ->
            val countExisting = flagship.count { it.pos == pos }
            val need = (20 - countExisting).coerceAtLeast(0)
            val givens = givenByPos[pos].orEmpty()
            for (i in 0 until need) {
                var sIdx = (pIdx * 3 + i * 2) % surnames.size
                var candidateName = "${surnames[sIdx]}${givens[i % givens.size]}"
                while (candidateName in usedNames) {
                    sIdx = (sIdx + 1) % surnames.size
                    candidateName = "${surnames[sIdx]}${givens[i % givens.size]}"
                }
                usedNames.add(candidateName)
                val ovr = (76 - (i * 1.15)).toInt().coerceIn(56, 77)
                val ops = (0.768 - i * 0.0085).coerceIn(0.618, 0.785)
                val war = (2.4 - i * 0.125).coerceIn(0.2, 2.6)
                val club = kboClubs[(pIdx * 2 + i) % kboClubs.size]
                val league = if (i >= 12) "KBO 2군" else "KBO"
                result.add(KoreanPoolPlayer(candidateName, league, club, ovr, ops, war, pos))
            }
        }
        return result
    }

    private fun buildExpandedKoreanPitcherPool(): List<KoreanPoolPlayer> {
        val flagship = listOf(
            // SP (선발)
            KoreanPoolPlayer("안우민", "KBO", "키온 히어로릭", 86, 0.610, 5.1, "SP"),
            KoreanPoolPlayer("류현민", "KBO", "한온 이글릭", 84, 0.648, 4.3, "SP"),
            KoreanPoolPlayer("원태윤", "KBO", "삼원 라이오너", 82, 0.665, 4.1, "SP"),
            KoreanPoolPlayer("곽민", "KBO", "두온 베어킹스", 80, 0.680, 3.6, "SP"),
            KoreanPoolPlayer("문동우", "KBO", "한온 이글릭", 79, 0.688, 3.4, "SP"),
            KoreanPoolPlayer("고영훈", "KBO", "케이온 위자드", 78, 0.675, 3.2, "SP"),
            // RP (중계)
            KoreanPoolPlayer("박영훈", "KBO", "케이온 위자드", 81, 0.615, 3.1, "RP"),
            KoreanPoolPlayer("조병훈", "KBO", "에스온 랜더윙", 77, 0.645, 2.5, "RP"),
            KoreanPoolPlayer("김원준", "KBO", "로텐 자이언터", 76, 0.660, 2.3, "RP"),
            KoreanPoolPlayer("노경훈", "KBO", "에스온 랜더윙", 75, 0.672, 2.1, "RP"),
            // CP (마무리)
            KoreanPoolPlayer("김택윤", "KBO", "두온 베어킹스", 82, 0.598, 3.3, "CP"),
            KoreanPoolPlayer("정해윤", "KBO", "카이온 타이건", 79, 0.635, 2.7, "CP"),
            KoreanPoolPlayer("유영준", "KBO", "엘온 트윈스타", 77, 0.655, 2.2, "CP")
        )
        val kboClubs = listOf(
            "두온 베어킹스", "엘온 트윈스타", "에스온 랜더윙", "키온 히어로릭", "케이온 위자드",
            "카이온 타이건", "삼원 라이오너", "로텐 자이언터", "한온 이글릭", "엔온 다이노릭"
        )
        val surnames = listOf("김", "이", "박", "최", "정", "강", "조", "윤", "장", "임", "한", "오", "서", "신", "권", "황", "안", "송", "홍", "구")
        val givenByPos = mapOf(
            "SP" to listOf("광현", "의리", "현종", "세웅", "형준", "민우", "찬규", "승원", "시헌", "도현", "진호", "동주", "태인", "재학", "준영"),
            "RP" to listOf("진성", "승환", "명준", "상우", "강률", "대현", "민재", "우영", "건희", "태훈", "재윤", "도경", "현수", "성우", "지훈", "동원"),
            "CP" to listOf("서현", "원준", "석현", "재열", "성민", "태호", "현우", "도윤", "준서", "민기", "건우", "승우", "지환", "진욱", "우석", "경민", "시완")
        )
        val result = flagship.toMutableList()
        val usedNames = flagship.map { it.name }.toMutableSet()
        listOf("SP", "RP", "CP").forEachIndexed { pIdx, pos ->
            val countExisting = flagship.count { it.pos == pos }
            val need = (20 - countExisting).coerceAtLeast(0)
            val givens = givenByPos[pos].orEmpty()
            for (i in 0 until need) {
                var sIdx = (pIdx * 5 + i * 2) % surnames.size
                var candidateName = "${surnames[sIdx]}${givens[i % givens.size]}"
                while (candidateName in usedNames) {
                    sIdx = (sIdx + 1) % surnames.size
                    candidateName = "${surnames[sIdx]}${givens[i % givens.size]}"
                }
                usedNames.add(candidateName)
                val baseOvr = when (pos) {
                    "SP" -> 77
                    "RP" -> 75
                    else -> 76
                }
                val ovr = (baseOvr - (i * 1.15)).toInt().coerceIn(56, 77)
                // In pitcher pool, lower ops field maps to lower ERA via BaseballEngine
                val ops = (0.678 + i * 0.0082).coerceIn(0.660, 0.815)
                val war = when (pos) {
                    "SP" -> (3.1 - i * 0.16).coerceIn(0.4, 3.1)
                    else -> (2.0 - i * 0.105).coerceIn(0.2, 2.1)
                }
                val club = kboClubs[(pIdx * 3 + i) % kboClubs.size]
                val league = if (i >= 12) "KBO 2군" else "KBO"
                result.add(KoreanPoolPlayer(candidateName, league, club, ovr, ops, war, pos))
            }
        }
        return result
    }

    val KOREAN_BATTER_POOL: List<KoreanPoolPlayer> by lazy { buildExpandedKoreanBatterPool() }

    val KOREAN_PITCHER_POOL: List<KoreanPoolPlayer> by lazy { buildExpandedKoreanPitcherPool() }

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
                teams = listOf("루이지애나 타이건", "웨이크 디컨릭", "플로리다 게이터릭", "텍사스 롱혼릭", "LA 브루인릭", "내슈빌 코모도릭")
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

    val MILB_AA_TRACK = WorldLeagueTrackItem(
        id = "us_aa",
        country = "US",
        countryFlag = "🇺🇸",
        shortName = "MiLB AA",
        fullName = "MiLB 더블A",
        gradeLabel = "마이너리그 AA",
        gamesPerSeason = 138,
        scaleLabel = "더블A 정규시즌 138경기",
        reqOvr = 62,
        targetLeagueIdx = 6,
        teams = listOf("털사 드릴러스", "서머셋 패트리어츠", "몽고메리 비스킷츠", "아마릴로 소드푸들스", "빌록시 셔커스", "아칸소 트래블러스")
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
        if (p.worldLeagueId == "kr_2") return KBO_FUTURES_TRACK
        if (p.worldLeagueId == "us_aa") return MILB_AA_TRACK
        if (p.worldLeagueId == "us_aaa") return MILB_AAA_TRACK
        val byId = WORLD_LEAGUE_ROADMAP.find { it.id == p.worldLeagueId }
        if (byId != null && !(byId.id == "kr_hs" && p.leagueIdx >= 3)) {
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
        HardcoreAchievementDef("A_50HR", "단일 시즌 50홈런 거포", "시즌 홈런 50개 이상 돌파", "season_hr", 50, "50홈런 슬러거", 0, 320, role = "batter"),
        HardcoreAchievementDef("A_1000H", "통산 1,000안타 금자탑", "커리어 통산 1,000안타 돌파", "career_hits", 1000, "천안타 레전드", 0, 420, role = "batter"),
        HardcoreAchievementDef("A_3030", "30-30 클럽 가입", "시즌 30홈런 & 30도루 동시 달성", "hr_sb", 30, "30-30 호타준족", 0, 200, role = "batter"),
        HardcoreAchievementDef("A_4040", "40-40 클럽 가입", "시즌 40홈런 & 40도루 동시 달성", "hr_sb", 40, "40-40 레전드", 0, 350, role = "batter"),
        HardcoreAchievementDef("A_5050", "50-50 클럽 가입", "시즌 50홈런 & 50도루 최초 돌파", "hr_sb", 50, "50-50 전설의 개척자", 0, 600, role = "batter"),
        HardcoreAchievementDef("A_6060", "60-60 클럽 가입", "시즌 60홈런 & 60도루 불멸의 대기록", "hr_sb", 60, "60-60 야구의 신", 0, 1000, role = "batter"),
        HardcoreAchievementDef("A_NOHIT", "노히트노런 달성", "투수 등판 9이닝 무피안타 무실점", "nohit", 1, "언터처블 에이스", 0, 400, role = "pitcher"),
        HardcoreAchievementDef("A_PERFECT", "퍼펙트 게임 달성", "9이닝 무피안타·무사사구·무실점 완봉", "perfect", 1, "완벽주의 전설", 0, 800, role = "pitcher"),
        HardcoreAchievementDef("A_200K", "단일 시즌 200탈삼진", "시즌 탈삼진 200K 이상 돌파", "season_k", 200, "닥터 K 머신", 0, 320, role = "pitcher"),
        HardcoreAchievementDef("A_300K", "단일 시즌 300탈삼진", "시즌 탈삼진 300K 초인적 기록", "season_k", 300, "삼진의 신", 0, 560, role = "pitcher"),
        HardcoreAchievementDef("A_20WIN", "단일 시즌 20승 클럽", "시즌 20승 이상 달성", "season_wins", 20, "20승 에이스", 0, 350, role = "pitcher"),
        HardcoreAchievementDef("A_100W", "통산 100승 대기록", "커리어 통산 100승 달성", "career_wins", 100, "백승 영웅", 0, 480, role = "pitcher"),
        HardcoreAchievementDef("A_40SV", "수호신 40세이브·홀드", "시즌 세이브+홀드 40개 돌파", "season_sv_hld", 40, "철벽 마무리", 0, 300, role = "pitcher"),
        HardcoreAchievementDef("A_0ERA", "0점대 평균자책점 신화", "50이닝 이상 투구 ERA 0.99 이하", "era_sub1", 50, "무실점 마왕", 0, 600, role = "pitcher")
    )

    val LEGENDS_20_DB: List<Legend20Entry> = listOf(
        Legend20Entry("이승연 (KBO)", "KBO", "통산 467HR · 1,498RBI · 2,156H", "국민타자 · 삼원 영구결번 #36"),
        Legend20Entry("이종현 (KBO/NPB)", "KBO/NPB", "통산 1,797H · 510SB · 타율 .297", "바람의 아들 · 1994 .393 신화"),
        Legend20Entry("선동일 (KBO/NPB)", "KBO/NPB", "통산 146W · 132SV · ERA 1.20", "무등산 폭격기 · 0점대 ERA 3회"),
        Legend20Entry("박찬우 (MLB/KBO)", "MLB/KBO", "MLB 124W · 1,715SO · ERA 4.36", "코리안 특급 · 아시아 최다승"),
        Legend20Entry("추신우 (MLB/KBO)", "MLB/KBO", "MLB 218HR · 157SB · 1,671H", "출루 머신 · 아시아 최초 20-20 3회"),
        Legend20Entry("류현민 (KBO/MLB)", "KBO/MLB", "한미 통산 186W · 2,200+SO", "코리안 몬스터 · MLB ERA 1위"),
        Legend20Entry("양준현 (KBO)", "KBO", "통산 2,318H · 351HR · 1,389RBI", "양신 · 통산 OPS 1.000대 전설"),
        Legend20Entry("최정우 (KBO)", "KBO", "통산 495+HR · 1,560+RBI", "KBO 역대 통산 홈런 1위"),
        Legend20Entry("스즈키 이치마 (NPB/MLB)", "NPB/MLB", "미일 통산 4,367H · 타율 .322", "안타 제조기 · 10년 연속 200안타"),
        Legend20Entry("오카니 쇼진 (NPB/MLB)", "NPB/MLB", "50-50 클럽 · 투타 겸업 MVP 3회", "현대 야구 이도류 아이콘"),
        Legend20Entry("오 사다히로 (NPB)", "NPB", "통산 868HR · 2,170RBI · 2,786H", "세계 프로야구 최다 홈런"),
        Legend20Entry("다르비시 렌 (NPB/MLB)", "NPB/MLB", "미일 통산 200+W · 3,400+SO", "변화구 마스터 에이스"),
        Legend20Entry("마쓰이 히데오 (NPB/MLB)", "NPB/MLB", "미일 통산 507HR · WS MVP", "고질라 · 월드시리즈 MVP"),
        Legend20Entry("베이브 루즈 (MLB)", "MLB", "통산 714HR · 94W · OPS 1.164", "야구의 신 · 밤비노"),
        Legend20Entry("배리 본드 (MLB)", "MLB", "통산 762HR · 514SB · 2,935H", "MLB 단일시즌 73HR · 500-500"),
        Legend20Entry("행크 애런드 (MLB)", "MLB", "통산 755HR · 2,297RBI · 3,771H", "해머링 행크 · 통산 타점 1위"),
        Legend20Entry("윌리 메이드 (MLB)", "MLB", "통산 660HR · 3,283H · 골드글러브 12회", "더 캐치 · 파이브툴의 정석"),
        Legend20Entry("마이크 트라웃드 (MLB)", "MLB", "통산 378+HR · 212+SB · MVP 3회", "21세기 최고 중견수"),
        Legend20Entry("데릭 지턴 (MLB)", "MLB", "통산 3,465H · WS 우승 5회", "더 캡틴 · 양키온 영구결번 #2"),
        Legend20Entry("그렉 매덕슨 (MLB)", "MLB", "통산 355W · 3,371SO · ERA 3.16", "제구의 마법사 · 사이영상 4연패")
    )

    val MULTI_UNIVERSE_PRESETS: List<MultiUniversePreset> = listOf(
        MultiUniversePreset("kr_hs", "한국 고교 (전국 주말리그 · 30G)", "kr_hs"),
        MultiUniversePreset("kr_pro", "한국 KBO 1군 (10구단 · 144G)", "kr_pro"),
        MultiUniversePreset("jp_hs", "일본 고시엔 고교 (25G)", "jp_hs"),
        MultiUniversePreset("jp_pro", "일본 NPB 1군 (12구단 · 143G)", "jp_pro"),
        MultiUniversePreset("us_col", "미국 NCAA D1 대학 (56G)", "us_col"),
        MultiUniversePreset("us_pro", "미국 MLB 메이저리그 (30구단 · 162G)", "us_pro")
    )

    data class LeagueTournamentConfig(
        val trackId: String,
        val regularGames: Int,
        val offseasonStartMonth: Int,
        val topRankCut: Int,
        val stages: List<String>,
        val championshipStage: String,
        val milestoneHint: String,
        val seasonStartMonth: Int = 3,
        val postseasonMonth: Int = 10,
        val isTopTierChampionship: Boolean = false,
        val scheduleSummary: String = ""
    ) {
        fun stageForSeed(rank: Int): String = when (trackId) {
            "kr_pro" -> when {
                rank <= 1 -> "한국시리즈"
                rank == 2 -> "KBO 플레이오프"
                else -> "KBO 준플레이오프"
            }
            "jp_pro" -> if (rank <= 2) "클라이맥스 파이널" else "클라이맥스 퍼스트"
            "us_pro" -> if (rank <= 2) "MLB 디비전 시리즈" else "MLB 와일드카드"
            else -> stages.firstOrNull() ?: championshipStage
        }

        fun nextStageAfter(currentStage: String): String? {
            val idx = stages.indexOf(currentStage)
            return if (idx in 0 until stages.lastIndex) stages[idx + 1] else null
        }
    }

    private val TOURNAMENT_CONFIGS: Map<String, LeagueTournamentConfig> = listOf(
        LeagueTournamentConfig(
            trackId = "kr_hs",
            regularGames = 10,
            offseasonStartMonth = 9,
            topRankCut = 4,
            stages = listOf("전국고교 4강 준결승", "청룡기 전국고교 결승"),
            championshipStage = "청룡기 전국고교 결승",
            milestoneHint = "🎓 고3 정규·전국대회 종료 후 9월 신인 드래프트 개최 → 계약 시 다음 연도 정식 입단!",
            seasonStartMonth = 3,
            postseasonMonth = 8,
            isTopTierChampionship = false,
            scheduleSummary = "3~8월 주말리그·황금사자기 → 8월 청룡기 결승 → 9월 신인 드래프트"
        ),
        LeagueTournamentConfig(
            trackId = "kr_col",
            regularGames = 10,
            offseasonStartMonth = 10,
            topRankCut = 4,
            stages = listOf("대학 U-리그 4강 PO", "대학 U-리그 왕중왕전"),
            championshipStage = "대학 U-리그 왕중왕전",
            milestoneHint = "🎓 대학 U-리그 종료 후 10월 드래프트·프로 진출 협상 개방 → 다음 연도 입단 및 성적 반영!",
            seasonStartMonth = 3,
            postseasonMonth = 9,
            isTopTierChampionship = false,
            scheduleSummary = "3~9월 대학 U-리그 정규 → 9월 왕중왕전 → 10월 신인 드래프트"
        ),
        LeagueTournamentConfig(
            trackId = "kr_2",
            regularGames = 12,
            offseasonStartMonth = 11,
            topRankCut = 2,
            stages = listOf("퓨처스 챔피언십"),
            championshipStage = "퓨처스 챔피언십",
            milestoneHint = "🏟️ KBO 2군 시즌(12경기) 및 10월 퓨처스 챔피언십 종료 후 11월 스토브리그 개방!",
            seasonStartMonth = 4,
            postseasonMonth = 10,
            isTopTierChampionship = false,
            scheduleSummary = "4~9월 퓨처스 정규 → 10월 퓨처스 챔피언십 → 11월 스토브리그"
        ),
        LeagueTournamentConfig(
            trackId = "kr_pro",
            regularGames = 12,
            offseasonStartMonth = 11,
            topRankCut = 5,
            stages = listOf("KBO 준플레이오프", "KBO 플레이오프", "한국시리즈"),
            championshipStage = "한국시리즈",
            milestoneHint = "🏆 KBO 1군 상위 5강 시 10월 준PO→PO→한국시리즈 진행! 종료 후 11월 FA·이적 개방 (익년 입단)",
            seasonStartMonth = 3,
            postseasonMonth = 10,
            isTopTierChampionship = true,
            scheduleSummary = "3~9월 KBO 정규 → 10월 준PO·PO·한국시리즈 → 11월 FA/이적"
        ),
        LeagueTournamentConfig(
            trackId = "jp_hs",
            regularGames = 10,
            offseasonStartMonth = 10,
            topRankCut = 4,
            stages = listOf("고시엔 준결승", "고시엔 결승"),
            championshipStage = "고시엔 결승",
            milestoneHint = "⚾ 일본 지방예선·8월 고시엔 본선 종료 후 10월 NPB 드래프트 개방 → 다음 연도 입단!",
            seasonStartMonth = 4,
            postseasonMonth = 8,
            isTopTierChampionship = false,
            scheduleSummary = "4~7월 지방예선 → 8월 고시엔 결승 → 10월 NPB 드래프트"
        ),
        LeagueTournamentConfig(
            trackId = "jp_col",
            regularGames = 10,
            offseasonStartMonth = 10,
            topRankCut = 4,
            stages = listOf("전일본 대학 4강", "전일본 대학선수권 결승"),
            championshipStage = "전일본 대학선수권 결승",
            milestoneHint = "🎓 도쿄6대학 리그·전일본 선수권 종료 후 10월 NPB 드래프트 개방 → 다음 연도 입단!",
            seasonStartMonth = 4,
            postseasonMonth = 10,
            isTopTierChampionship = false,
            scheduleSummary = "4~9월 도쿄6대학 리그 → 10월 대학선수권 → 10월 NPB 드래프트"
        ),
        LeagueTournamentConfig(
            trackId = "jp_pro",
            regularGames = 12,
            offseasonStartMonth = 11,
            topRankCut = 6,
            stages = listOf("클라이맥스 퍼스트", "클라이맥스 파이널", "일본시리즈"),
            championshipStage = "일본시리즈",
            milestoneHint = "🏆 NPB 최상위 1군 상위권 시 10월 클라이맥스 시리즈→일본시리즈 진행! 종료 후 11월 스토브리그 개방",
            seasonStartMonth = 3,
            postseasonMonth = 10,
            isTopTierChampionship = true,
            scheduleSummary = "3~9월 NPB 정규 → 10월 클라이맥스·일본시리즈 → 11월 FA/이적"
        ),
        LeagueTournamentConfig(
            trackId = "us_hs",
            regularGames = 10,
            offseasonStartMonth = 7,
            topRankCut = 4,
            stages = listOf("리저널 결승", "전미 고교 내셔널 결승"),
            championshipStage = "전미 고교 내셔널 결승",
            milestoneHint = "🎓 미국 고교 봄 시즌(2~6월) 종료 후 7월 MLB 신인 드래프트 개방 (익년 합류)",
            seasonStartMonth = 2,
            postseasonMonth = 6,
            isTopTierChampionship = false,
            scheduleSummary = "2~5월 봄 바시티 정규 → 6월 내셔널 결승 → 7월 MLB 드래프트"
        ),
        LeagueTournamentConfig(
            trackId = "us_col",
            regularGames = 10,
            offseasonStartMonth = 7,
            topRankCut = 4,
            stages = listOf("NCAA 수퍼 리저널", "NCAA 전국 챔피언십"),
            championshipStage = "NCAA 전국 챔피언십",
            milestoneHint = "🎓 NCAA D1 토너먼트(6월) 종료 후 7월 MLB 드래프트 개방! (월드시리즈는 MLB 최상위 전용)",
            seasonStartMonth = 2,
            postseasonMonth = 6,
            isTopTierChampionship = false,
            scheduleSummary = "2~5월 NCAA 정규 → 6월 수퍼리저널·전국 챔피언십 → 7월 MLB 드래프트"
        ),
        LeagueTournamentConfig(
            trackId = "us_aa",
            regularGames = 12,
            offseasonStartMonth = 10,
            topRankCut = 4,
            stages = listOf("더블A 디비전 시리즈", "더블A 리그 챔피언십"),
            championshipStage = "더블A 리그 챔피언십",
            milestoneHint = "🏟️ 더블A 정규·포스트시즌 종료 후 10월 승격/FA 개방! (성적 우수 시 AAA→MLB 콜업)",
            seasonStartMonth = 4,
            postseasonMonth = 9,
            isTopTierChampionship = false,
            scheduleSummary = "4~9월 더블A 정규 → 9월 더블A 챔피언십 → 10월 승격/콜업"
        ),
        LeagueTournamentConfig(
            trackId = "us_aaa",
            regularGames = 12,
            offseasonStartMonth = 10,
            topRankCut = 4,
            stages = listOf("트리플A 리그 챔피언십", "트리플A 내셔널 챔피언십"),
            championshipStage = "트리플A 내셔널 챔피언십",
            milestoneHint = "🏟️ 트리플A 정규·9월 내셔널 챔피언십 종료 후 10월 스토브리그 개방! (월드시리즈는 MLB 최상위 전용)",
            seasonStartMonth = 4,
            postseasonMonth = 9,
            isTopTierChampionship = false,
            scheduleSummary = "4~9월 트리플A 정규 → 9월 내셔널 챔피언십 → 10월 FA/콜업"
        ),
        LeagueTournamentConfig(
            trackId = "us_pro",
            regularGames = 12,
            offseasonStartMonth = 11,
            topRankCut = 6,
            stages = listOf("MLB 와일드카드", "MLB 디비전 시리즈", "MLB 챔피언십 시리즈", "월드시리즈"),
            championshipStage = "월드시리즈",
            milestoneHint = "🏆 미국 최상위 MLB 상위 6강 시 10월 와일드카드→DS→LCS→월드시리즈! 종료 후 11월 FA 개방",
            seasonStartMonth = 3,
            postseasonMonth = 10,
            isTopTierChampionship = true,
            scheduleSummary = "3~9월 MLB 정규 → 10월 WC·DS·LCS·월드시리즈 → 11월 FA/이적"
        )
    ).associateBy { it.trackId }

    fun getLeagueTournamentConfig(trackId: String): LeagueTournamentConfig =
        TOURNAMENT_CONFIGS[trackId] ?: TOURNAMENT_CONFIGS.getValue("kr_pro")

    fun isWorldSeriesEligible(state: GameState): Boolean =
        resolveWorldLeagueTrack(state).id == "us_pro"

    fun isTopTierLeague(state: GameState): Boolean =
        getLeagueTournamentConfig(resolveWorldLeagueTrack(state).id).isTopTierChampionship

    fun resolveTeamCountry(teamName: String, fallbackCountry: String = "KR"): String {
        return when {
            teamName.contains("일본") -> "JP"
            teamName.contains("미국") -> "US"
            teamName.contains("대만") -> "TW"
            teamName.contains("대한민국") -> "KR"
            else -> {
                val trackHit = (WORLD_LEAGUE_ROADMAP + listOf(KBO_FUTURES_TRACK, MILB_AA_TRACK, MILB_AAA_TRACK))
                    .firstOrNull { tr -> tr.teams.any { it == teamName } }
                if (trackHit != null) return trackHit.country
                val leagueHit = LEAGUES.firstOrNull { lg -> lg.teams.any { it == teamName } }
                if (leagueHit != null) return leagueHit.country
                fallbackCountry
            }
        }
    }

    private val KR_SURNAMES = listOf("김", "이", "박", "최", "정", "강", "조", "윤", "장", "임", "한", "오", "서", "신", "권", "황", "안", "송", "류", "홍")
    private val KR_GIVEN_1 = listOf("도", "지", "민", "태", "현", "성", "준", "우", "재", "시", "영", "승", "경", "범", "진", "선", "원", "동", "주", "규")
    private val KR_GIVEN_2 = listOf("윤", "훈", "우", "현", "호", "진", "서", "원", "혁", "빈", "성", "석", "규", "환", "욱", "태", "영", "민", "수", "준")

    private val JP_SURNAMES = listOf(
        "사토", "스즈키", "다카하시", "다나카", "와타나베", "이토", "야마모토", "나카무라",
        "고바야시", "가토", "요시다", "야마다", "사사키", "야마구치", "마쓰모토", "이노우에",
        "기무라", "하야시", "시미즈", "야마자키", "모리", "아베", "이케다", "하시모토"
    )
    private val JP_GIVEN = listOf(
        "렌", "유토", "소타", "하루토", "쇼타", "유키", "고타", "다이스케",
        "료스케", "켄타", "가즈키", "다쿠야", "유다이", "세이야", "무네타카", "마사타카",
        "신노스케", "하야토", "코지", "리쿠", "소라", "슈토", "다이키", "게이타"
    )

    private val US_SURNAMES = listOf(
        "밀러", "잭슨", "스미스", "존슨", "윌리엄스", "브라운", "데이비스", "가르시아",
        "마르티네스", "로드리게스", "윌슨", "앤더슨", "토마스", "테일러", "무어", "마틴",
        "터너", "카터", "베넷", "콜린스", "에드워즈", "스튜어트", "머피", "로저스", "워커", "해리스"
    )
    private val US_GIVEN = listOf(
        "메이슨", "칼렙", "딜런", "로건", "헌터", "콜", "브라이스", "오스틴",
        "타일러", "블레이크", "놀란", "게릿", "코디", "제이콥", "잭", "루카스",
        "트레이", "코리", "바비", "거너", "라이더", "이선", "노아", "리암", "제이크", "맷"
    )

    private val TW_SURNAMES = listOf(
        "린", "천", "왕", "장", "리", "황", "우", "차이", "류", "양", "쉬", "정", "셰", "궈", "쩡", "주"
    )
    private val TW_GIVEN = listOf(
        "즈웨이", "제셴", "보룽", "위청", "자하오", "밍쉬안", "정위", "커량",
        "하오위", "쓰하오", "위안정", "지아쥔", "웨이청", "즈하오", "관위", "이청"
    )

    fun generateLocalizedPlayerName(country: String, seed: Int): String {
        val s = (seed and 0x7fffffff)
        return when (country.uppercase()) {
            "JP" -> {
                val sur = JP_SURNAMES[s % JP_SURNAMES.size]
                val giv = JP_GIVEN[(s / 13 + s / 7) % JP_GIVEN.size]
                "$sur $giv"
            }
            "US" -> {
                val giv = US_GIVEN[s % US_GIVEN.size]
                val sur = US_SURNAMES[(s / 17 + s / 5) % US_SURNAMES.size]
                "$giv $sur"
            }
            "TW" -> {
                val sur = TW_SURNAMES[s % TW_SURNAMES.size]
                val giv = TW_GIVEN[(s / 11 + s / 3) % TW_GIVEN.size]
                "$sur $giv"
            }
            else -> {
                val sur = KR_SURNAMES[s % KR_SURNAMES.size]
                val g1 = KR_GIVEN_1[(s / 7) % KR_GIVEN_1.size]
                val g2 = KR_GIVEN_2[(s / 13) % KR_GIVEN_2.size]
                "$sur$g1$g2"
            }
        }
    }

    fun formatNumber(value: Number): String =
        NumberFormat.getNumberInstance(Locale.KOREA).format(value)
}
