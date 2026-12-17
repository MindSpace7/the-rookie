package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.engine.BaseballEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ItemSubMode
import com.example.viewmodel.SkillSubMode

@Composable
internal fun SkillsSubContent(
    state: GameState,
    mode: SkillSubMode,
    filterGrade: String,
    selectedCombineUids: List<String>,
    onSelectMode: (SkillSubMode) -> Unit,
    onSelectGrade: (String) -> Unit,
    onToggleEquip: (String) -> Unit,
    onDraw: (Int) -> Unit,
    onOpenGachaModal: () -> Unit,
    onToggleCombine: (String) -> Unit,
    onSelectAllCombine: () -> Unit,
    onClearCombine: () -> Unit,
    onExecuteCombine: () -> Unit
) {
    var inspectedSkill by remember { mutableStateOf<OwnedSkill?>(null) }
    val clubPalette = rememberClubHudPalette(state)
    val equippedCount = state.skills.count { it.equipped }
    val incomePct = BaseballEngine.getIncomeMultiplierPct(state)
    val totalCatalogSize = GameCatalog.SKILL_CARDS_DB.size.coerceAtLeast(1)
    val discoveredCount = state.discoveredSkillIds.size.coerceAtMost(totalCatalogSize)
    val codexPct = (discoveredCount * 100) / totalCatalogSize

    inspectedSkill?.let { target ->
        SkillCardTooltipDialog(skill = target, onDismiss = { inspectedSkill = null })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("skills_lazy_column"),
        contentPadding = PaddingValues(start = 4.dp, top = 4.dp, end = 4.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SecondaryDarkButton("보관함 (${state.skills.size})", active = mode == SkillSubMode.INVENTORY, modifier = Modifier.weight(1f)) {
                    onSelectMode(SkillSubMode.INVENTORY)
                }
                SecondaryDarkButton("카드 뽑기", active = mode == SkillSubMode.GACHA, modifier = Modifier.weight(1f)) {
                    onSelectMode(SkillSubMode.GACHA)
                }
                SecondaryDarkButton("카드 조합", active = mode == SkillSubMode.COMBINE, modifier = Modifier.weight(1f)) {
                    onSelectMode(SkillSubMode.COMBINE)
                }
            }
        }
        item {
            Surface3D(
                cornerRadius = 10.dp,
                topColor = Color(0xFF182030),
                bottomColor = Color(0xFF0C1018),
                borderColor = BorderColor,
                lipColor = Color(0xFF05070B),
                lipDepth = 3.dp,
                elevation = 4.dp,
                modifier = Modifier.fillMaxWidth().testTag("skill_codex_bar")
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "스킬카드 도감 수집률: $discoveredCount / $totalCatalogSize 종 ($codexPct%)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentCyan
                        )
                        Text(
                            text = "최대 4장 장착 가능",
                            fontSize = 10.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    ProgressBar3D(
                        progress = (discoveredCount.toFloat() / totalCatalogSize).coerceIn(0f, 1f),
                        fillColors = listOf(Color(0xFF0284C7), AccentCyan),
                        height = 6.dp,
                        cornerRadius = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        when (mode) {
            SkillSubMode.INVENTORY -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALL", "레전드", "플래티넘", "골드", "실버", "브론즈").forEach { g ->
                            val label = if (g == "ALL") "전체 (${state.skills.size})" else g
                            FilterChipPill(label, filterGrade == g) { onSelectGrade(g) }
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("장착 슬롯: $equippedCount / 4", fontSize = 11.sp, color = AccentLime, fontWeight = FontWeight.Bold)
                        Text("수익 향상 보너스: +$incomePct%", fontSize = 11.sp, color = AccentGold, fontWeight = FontWeight.Bold)
                    }
                }
                val gradeOrder = mapOf("레전드" to 0, "플래티넘" to 1, "골드" to 2, "실버" to 3, "브론즈" to 4)
                val baseSkills = if (filterGrade == "ALL") {
                    state.skills
                } else {
                    state.skills.filter { GameCatalog.normalizeSkillGrade(it.grade) == filterGrade }
                }
                val filtered = baseSkills.sortedWith(
                    compareBy<OwnedSkill>(
                        { !it.equipped },
                        { gradeOrder[GameCatalog.normalizeSkillGrade(it.grade)] ?: 99 },
                        { -it.value },
                        { it.id }
                    )
                )
                items(filtered.chunked(3)) { rowSkills ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowSkills.forEach { sk ->
                            SkillVisualCard(
                                skill = sk,
                                equipped = sk.equipped,
                                actionLabel = if (sk.equipped) "해제" else "장착",
                                isSecondaryAction = sk.equipped,
                                modifier = Modifier.weight(1f),
                                onInspect = { inspectedSkill = sk },
                                onAction = { onToggleEquip(sk.uid) }
                            )
                        }
                        repeat(3 - rowSkills.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            SkillSubMode.GACHA -> {
                item {
                    SectionBox {
                        Text("프리미엄 스킬카드 뽑기 (총 500종)", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "보유 자금: 🪙 ${GameCatalog.formatNumber(state.resources.money)}원",
                            fontSize = 11.5.sp,
                            color = AccentGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface3D(
                            cornerRadius = 10.dp,
                            topColor = Color(0xFF1A2232),
                            bottomColor = Color(0xFF0E131D),
                            borderColor = AccentSky.copy(alpha = 0.35f),
                            elevation = 4.dp,
                            lipDepth = 2.dp
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("컴프야 V26 스킬 등급별 출현 확률", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = AccentSky)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "브론즈 55% · 실버 26% · 골드 12.5% · 플래티넘 5.0% · 레전드 1.5%\n(핵심타자·베테랑·팔색조·라이징 패스트볼·수호신 등 V26 500종)",
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryDarkButton("1회 (10,000원)", modifier = Modifier.weight(1f)) { onDraw(1) }
                            PrimaryLimeButton("10회 (95,000원)", modifier = Modifier.weight(1f)) { onDraw(10) }
                        }
                        Spacer(Modifier.height(6.dp))
                        SecondaryDarkButton(
                            text = "🎰 스카우트 연출 창 열기",
                            modifier = Modifier.fillMaxWidth().testTag("open_gacha_modal_button"),
                            onClick = onOpenGachaModal
                        )
                    }
                }
            }

            SkillSubMode.COMBINE -> {
                val gradeOrder = mapOf("플래티넘" to 0, "골드" to 1, "실버" to 2, "브론즈" to 3)
                val combinable = state.skills
                    .filter { !it.equipped && GameCatalog.normalizeSkillGrade(it.grade) != "레전드" }
                    .sortedWith(compareBy<OwnedSkill>({ gradeOrder[GameCatalog.normalizeSkillGrade(it.grade)] ?: 99 }, { -it.value }, { it.id }))
                val selectedCards = combinable.filter { it.uid in selectedCombineUids }
                val gradeBatches = listOf("브론즈", "실버", "골드", "플래티넘").mapNotNull { g ->
                    val cnt = selectedCards.count { GameCatalog.normalizeSkillGrade(it.grade) == g }
                    if (cnt > 0) "$g ${cnt / 3}회${if (cnt % 3 > 0) "(잔여 ${cnt % 3})" else ""}" else null
                }
                val batches = selectedCards.groupBy { GameCatalog.normalizeSkillGrade(it.grade) }.values.sumOf { it.size / 3 }
                val remainder = selectedCards.size - (batches * 3)
                val canCombine = batches >= 1

                item {
                    SectionBox {
                        Text("🃏 V26 스킬카드 동일 등급 일괄 조합", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "• 반드시 같은 등급(브론즈·실버·골드·플래티넘) 카드 3장 단위로만 조합됩니다.\n" +
                                "• 성공 시 상위 등급(최대 레전드), 실패 시 동일 등급 카드가 획득되며 잔여 카드는 유지됩니다.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryDarkButton(
                                text = "✨ 조합 가능 전체 선택 (${combinable.size})",
                                modifier = Modifier
                                    .weight(1.45f)
                                    .testTag("select_all_combine_button"),
                                onClick = onSelectAllCombine
                            )
                            SecondaryDarkButton(
                                text = "선택 해제",
                                modifier = Modifier
                                    .weight(0.65f)
                                    .testTag("clear_combine_button"),
                                onClick = onClearCombine
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Surface3D(
                            cornerRadius = 10.dp,
                            topColor = if (canCombine) Color(0xFF231F14) else Color(0xFF181D27),
                            bottomColor = Color(0xFF0D1016),
                            borderColor = if (canCombine) AccentGold.copy(alpha = 0.55f) else BorderColor,
                            elevation = 4.dp,
                            lipDepth = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = "선택 ${selectedCards.size}장 → 동일 등급 ${batches}회 합성 (잔여 ${remainder}장 유지)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (canCombine) AccentGold else TextSecondary
                                )
                                if (gradeBatches.isNotEmpty()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = gradeBatches.joinToString(" · "),
                                        fontSize = 10.sp,
                                        color = AccentCyan,
                                        fontFamily = NumericFontFamily
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        PrimaryLimeButton(
                            text = if (canCombine) "⚡ 동일 등급 일괄 조합 (${batches}회)" else "동일 등급 미장착 카드 3장 이상 선택",
                            enabled = canCombine,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("execute_combine_button"),
                            onClick = onExecuteCombine
                        )
                    }
                }

                items(combinable.chunked(3)) { rowSkills ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowSkills.forEach { sk ->
                            val isSel = sk.uid in selectedCombineUids
                            SkillVisualCard(
                                skill = sk,
                                equipped = isSel,
                                topRightTag = if (isSel) "✔선택" else "선택",
                                actionLabel = if (isSel) "해제" else "선택",
                                isSecondaryAction = !isSel,
                                modifier = Modifier.weight(1f),
                                onInspect = { inspectedSkill = sk },
                                onAction = { onToggleCombine(sk.uid) }
                            )
                        }
                        repeat(3 - rowSkills.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private fun skillEmojiFor(iconType: String): String = when (iconType) {
    "fireball" -> "🔥"
    "target" -> "🎯"
    "bat_hit" -> "⚾"
    "eye" -> "👁️"
    "clutch" -> "⚡"
    "shield" -> "🛡️"
    "bolt" -> "💨"
    "glove" -> "🧤"
    "curve" -> "🌀"
    "heart" -> "❤️"
    "coin" -> "🪙"
    "crown" -> "👑"
    "contract" -> "📝"
    "up" -> "📈"
    "flame" -> "💥"
    else -> "⭐"
}

private fun equipEmojiFor(slot: String): String = when (slot) {
    "배트" -> "🏏"
    "글러브" -> "🧤"
    "고글" -> "🥽"
    "스파이크" -> "👟"
    "특수장비" -> "💍"
    else -> "⚾"
}

private fun facilityEmojiFor(index: Int): String {
    val emojis = listOf(
        "🏟️", "🤖", "🏋️", "📡", "🎥",
        "📊", "🫧", "🎯", "🏛️", "🏆",
        "🧬", "🥽", "❄️", "🌀", "⚡",
        "💻", "🏔️", "🏢", "🏥", "👑"
    )
    return emojis[index % emojis.size]
}

@Composable
private fun SkillVisualCard(
    skill: OwnedSkill,
    equipped: Boolean,
    topRightTag: String = if (equipped) "장착" else "",
    actionLabel: String,
    isSecondaryAction: Boolean,
    modifier: Modifier = Modifier,
    onInspect: () -> Unit = {},
    onAction: () -> Unit
) {
    val displayGrade = remember(skill.grade) { GameCatalog.normalizeSkillGrade(skill.grade) }
    val triggerCat = remember(skill) { GameCatalog.resolveSkillTriggerCategory(skill) }
    val gradeGlow = when (displayGrade) {
        "레전드" -> GradeSS
        "플래티넘" -> GradeS
        "골드" -> Color(0xFFF59E0B)
        else -> null
    }
    Surface3D(
        modifier = modifier,
        cornerRadius = 10.dp,
        topColor = if (equipped) Color(0xFF233015) else Color(0xFF1B2130),
        bottomColor = if (equipped) Color(0xFF111809) else Color(0xFF0D1018),
        borderColor = if (equipped) AccentLime else (gradeGlow?.copy(alpha = 0.65f) ?: BorderColor),
        lipColor = if (equipped) Color(0xFF476407) else Color(0xFF05070B),
        lipDepth = 2.5.dp,
        elevation = if (equipped || gradeGlow != null) 5.dp else 3.dp,
        glowColor = gradeGlow,
        metallicStitch = equipped || displayGrade == "레전드" || displayGrade == "플래티넘",
        perspectiveTiltX = if (equipped) -1.2f else -0.4f
    ) {
        Column(modifier = Modifier.padding(2.5.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 98.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .clickable(onClick = onInspect)
            ) {
                SkillCardArtCanvas(
                    grade = displayGrade,
                    iconType = skill.icon,
                    motif = triggerCat.motif,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 98.dp)
                        .background(Color(0x7406080D))
                        .padding(horizontal = 3.dp, vertical = 3.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (topRightTag.isNotEmpty()) Arrangement.SpaceBetween else Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GradeBadge(displayGrade)
                        if (topRightTag.isNotEmpty()) {
                            Surface3D(
                                cornerRadius = 4.dp,
                                topColor = Color(0xDD161C26),
                                bottomColor = Color(0xDD0A0C12),
                                borderColor = AccentLime.copy(alpha = 0.65f),
                                lipDepth = 1.dp,
                                elevation = 1.dp
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 1.5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = topRightTag,
                                        fontSize = 7.2.sp,
                                        color = AccentLime,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    SkillTriggerBadge(
                        triggerLabel = triggerCat.label,
                        motif = triggerCat.motif,
                        activeNow = equipped,
                        compact = true
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = skill.name,
                            fontSize = 9.5.sp,
                            lineHeight = 11.2.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = skill.condition,
                            fontSize = 7.4.sp,
                            lineHeight = 9.2.sp,
                            color = Color(0xFFE2E8F0),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Surface3D(
                        cornerRadius = 4.dp,
                        topColor = Color(0xE6151C26),
                        bottomColor = Color(0xE6090C11),
                        borderColor = Color(0x88B4F51E),
                        lipDepth = 1.dp,
                        elevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = getSkillStatPillText(skill),
                                fontSize = 7.6.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentLime,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(2.5.dp))
            Surface3D(
                onClick = onAction,
                cornerRadius = 7.dp,
                topColor = if (isSecondaryAction) Color(0xFF23293A) else Color(0xFFD6FF47),
                bottomColor = if (isSecondaryAction) Color(0xFF121620) else AccentLime,
                borderColor = if (isSecondaryAction) BorderColor else Color(0xFFECFF9E),
                lipColor = if (isSecondaryAction) Color(0xFF07090E) else Color(0xFF476407),
                lipDepth = 2.dp,
                elevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSecondaryAction) Color.White else BgMain,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun ItemsSubContent(
    state: GameState,
    mode: ItemSubMode,
    onSelectMode: (ItemSubMode) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onToggleEquipItem: (String) -> Unit,
    onBuyFacility: (String) -> Unit,
    onRunFanEvent: (String) -> Unit,
    onUpgradeCoreFacility: (String) -> Unit = {},
    onRunCoreFacilityTraining: (String) -> Unit = {}
) {
    val clubPalette = rememberClubHudPalette(state)
    val activeFac = remember(state.ownedFacilities) { BaseballEngine.getActiveFacility(state) }
    val activeFacExp = activeFac?.bonusExp ?: 0
    var selectedEquipSlot by remember { mutableStateOf(GameCatalog.EQUIPMENT_SLOTS.first()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("items_lazy_column"),
        contentPadding = PaddingValues(start = 4.dp, top = 4.dp, end = 4.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                SecondaryDarkButton("착용 장비", active = mode == ItemSubMode.EQUIP, modifier = Modifier.weight(1f)) {
                    onSelectMode(ItemSubMode.EQUIP)
                }
                SecondaryDarkButton("훈련 시설 (20종)", active = mode == ItemSubMode.FACILITY, modifier = Modifier.weight(1f)) {
                    onSelectMode(ItemSubMode.FACILITY)
                }
            }
        }

        if (mode == ItemSubMode.EQUIP) {
            // 5가지 부위별 탭 (한 줄에 착용 유무 바로 표시)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("equip_slot_tabs_row"),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    GameCatalog.EQUIPMENT_SLOTS.forEach { slotName ->
                        val isSelected = selectedEquipSlot == slotName
                        val isSlotEquipped = state.equippedItems[slotName] != null
                        Surface3D(
                            onClick = { selectedEquipSlot = slotName },
                            cornerRadius = 9.dp,
                            topColor = when {
                                isSelected -> Color(0xFF283A12)
                                isSlotEquipped -> Color(0xFF15292E)
                                else -> Color(0xFF1B202C)
                            },
                            bottomColor = when {
                                isSelected -> Color(0xFF152009)
                                isSlotEquipped -> Color(0xFF0C171B)
                                else -> Color(0xFF0E1118)
                            },
                            borderColor = when {
                                isSelected -> AccentLime
                                isSlotEquipped -> AccentCyan.copy(alpha = 0.7f)
                                else -> BorderColor
                            },
                            lipDepth = 2.dp,
                            elevation = if (isSelected) 4.dp else 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("equip_slot_tab_$slotName")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp, vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isSlotEquipped) "✔ $slotName" else slotName,
                                    fontSize = 9.5.sp,
                                    fontWeight = if (isSelected || isSlotEquipped) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = when {
                                        isSelected -> AccentLime
                                        isSlotEquipped -> AccentCyan
                                        else -> TextSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isSlotEquipped) "착용중" else "미착용",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSlotEquipped) AccentLime else TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            item {
                val eqIdInSlot = state.equippedItems[selectedEquipSlot]
                val eqObj = eqIdInSlot?.let { GameCatalog.EQUIPMENT_BY_ID[it] }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🪙 ${GameCatalog.formatNumber(state.resources.money)}원",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold
                    )
                    Text(
                        text = "$selectedEquipSlot: ${eqObj?.name ?: "미착용"} (10종)",
                        fontSize = 10.sp,
                        color = if (eqObj != null) AccentLime else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            val slotEquip = GameCatalog.EQUIPMENT_DB.filter { it.slot == selectedEquipSlot }
            items(slotEquip.chunked(3)) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rowItems.forEach { eq ->
                        val owned = eq.id in state.ownedItems
                        val equipped = state.equippedItems[eq.slot] == eq.id
                        val displayGrade = remember(eq.grade) { GameCatalog.normalizeSkillGrade(eq.grade) }
                        val bonusStr = eq.bonus.entries.joinToString(" · ") { (k, v) -> "${GameCatalog.getStatKoreanName(k)}+$v" }
                        val gradeGlow = when (displayGrade) {
                            "레전드" -> GradeSS
                            "플래티넘" -> GradeS
                            "골드" -> Color(0xFFF59E0B)
                            else -> null
                        }
                        Surface3D(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 10.dp,
                            topColor = if (equipped) Color(0xFF233015) else Color(0xFF1B2130),
                            bottomColor = if (equipped) Color(0xFF111809) else Color(0xFF0D1018),
                            borderColor = if (equipped) AccentLime else (gradeGlow?.copy(alpha = 0.6f) ?: BorderColor),
                            lipColor = if (equipped) Color(0xFF476407) else Color(0xFF05070B),
                            lipDepth = 2.5.dp,
                            elevation = if (equipped || gradeGlow != null) 5.dp else 3.dp,
                            glowColor = gradeGlow,
                            metallicStitch = equipped || displayGrade in listOf("레전드", "플래티넘")
                        ) {
                            Column(modifier = Modifier.padding(2.5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 88.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                ) {
                                    EquipArtCanvas(
                                        slot = eq.slot,
                                        grade = displayGrade,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 88.dp)
                                            .background(Color(0x6E06080D))
                                            .padding(horizontal = 3.dp, vertical = 3.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (equipped) Arrangement.SpaceBetween else Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            GradeBadge(displayGrade)
                                            if (equipped) {
                                                Surface3D(
                                                    cornerRadius = 4.dp,
                                                    topColor = Color(0xDD161C26),
                                                    bottomColor = Color(0xDD0A0C12),
                                                    borderColor = AccentLime.copy(alpha = 0.65f),
                                                    lipDepth = 1.dp,
                                                    elevation = 1.dp
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 1.5.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "장착",
                                                            fontSize = 7.2.sp,
                                                            color = AccentLime,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = eq.name,
                                            fontSize = 9.2.sp,
                                            lineHeight = 11.2.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                        )
                                        Text(
                                            text = bonusStr,
                                            fontSize = 7.4.sp,
                                            lineHeight = 9.2.sp,
                                            color = AccentLime,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.5.dp))
                                val isSecondary = owned && equipped
                                val btnLabel = when {
                                    !owned -> "🪙${GameCatalog.formatNumber(eq.price)}"
                                    equipped -> "해제"
                                    else -> "장착"
                                }
                                Surface3D(
                                    onClick = {
                                        if (!owned) onBuyEquipment(eq.id) else onToggleEquipItem(eq.id)
                                    },
                                    cornerRadius = 7.dp,
                                    topColor = if (isSecondary) Color(0xFF23293A) else Color(0xFFD6FF47),
                                    bottomColor = if (isSecondary) Color(0xFF121620) else AccentLime,
                                    borderColor = if (isSecondary) BorderColor else Color(0xFFECFF9E),
                                    lipColor = if (isSecondary) Color(0xFF07090E) else Color(0xFF476407),
                                    lipDepth = 2.dp,
                                    elevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = btnLabel,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSecondary) Color.White else BgMain,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        } else {
            // 1. 핵심 4대 훈련 콤플렉스 (배팅 케이지 / 피칭 랩 / 주루·수비 트랙 / 웨이트·리커버리) - 레벨별 3D 그래픽 & 즉시 훈련/증축
            item {
                SectionBox(borderColor = clubPalette.borderAccent.copy(alpha = 0.72f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            HudActionIcon3D(kind = "facility", tint = clubPalette.rimBright, size = 16.dp)
                            Text("구단 핵심 훈련 콤플렉스 (Lv.1~5)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                        Text(
                            text = "보너스 +$activeFacExp%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = NumericFontFamily,
                            color = AccentLime
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    GameCatalog.CORE_FACILITIES.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            pair.forEach { core ->
                                val isRecovery = core.key == "recovery"
                                val curLv = if (isRecovery) 1 else (state.facilityLevels[core.key] ?: 1).coerceIn(1, 5)
                                val baseExp = if (isRecovery) 2 else BaseballEngine.getCoreFacilityBaseExp(curLv)
                                val upCost = BaseballEngine.getCoreFacilityUpgradeCost(curLv)
                                val canUpgrade = !isRecovery && curLv < 5
                                Surface3D(
                                    cornerRadius = 10.dp,
                                    topColor = clubPalette.panelTop,
                                    bottomColor = clubPalette.panelBottom,
                                    borderColor = if (curLv >= 4) GradeSS else clubPalette.borderAccent.copy(alpha = 0.65f),
                                    lipColor = clubPalette.lipShadow,
                                    lipDepth = 2.5.dp,
                                    elevation = 4.dp,
                                    metallicStitch = curLv >= 4,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("core_facility_card_${core.key}")
                                ) {
                                    Column(modifier = Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(66.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                        ) {
                                            FacilityTierVisualCanvas(
                                                facilityKey = core.key,
                                                level = curLv,
                                                clubPalette = clubPalette,
                                                modifier = Modifier.matchParentSize()
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 5.dp, vertical = 4.dp),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface3D(
                                                        cornerRadius = 4.dp,
                                                        topColor = Color(0xDD101624),
                                                        bottomColor = Color(0xEE06090F),
                                                        borderColor = if (curLv >= 5) GradeSS else AccentLime,
                                                        lipDepth = 1.dp,
                                                        elevation = 2.dp
                                                    ) {
                                                        Text(
                                                            text = if (isRecovery) "기본" else "Lv.$curLv",
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Black,
                                                            fontFamily = NumericFontFamily,
                                                            color = if (curLv >= 5) GradeSS else AccentLime,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "EXP +$baseExp",
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontFamily = NumericFontFamily,
                                                        color = AccentCyan
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    core.stats.forEach { sk ->
                                                        StatIcon3D(statKey = sk, size = 12.dp)
                                                    }
                                                    Text(
                                                        text = core.name,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = core.stats.joinToString(" · ") { GameCatalog.getStatKoreanName(it) } +
                                                if (activeFacExp > 0) " (시설 +$activeFacExp%)" else "",
                                            fontSize = 7.8.sp,
                                            color = AccentGold,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Surface3D(
                                                onClick = { onRunCoreFacilityTraining(core.key) },
                                                cornerRadius = 6.dp,
                                                topColor = Color(0xFFD6FF47),
                                                bottomColor = AccentLime,
                                                borderColor = Color(0xFFECFF9E),
                                                lipColor = Color(0xFF476407),
                                                lipDepth = 1.5.dp,
                                                elevation = 2.dp,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("core_facility_train_${core.key}")
                                            ) {
                                                Box(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("훈련", fontSize = 8.8.sp, fontWeight = FontWeight.Black, color = BgMain)
                                                }
                                            }
                                            if (canUpgrade) {
                                                Surface3D(
                                                    onClick = { onUpgradeCoreFacility(core.key) },
                                                    cornerRadius = 6.dp,
                                                    topColor = Color(0xFF1F2A3F),
                                                    bottomColor = Color(0xFF0E1420),
                                                    borderColor = AccentCyan.copy(alpha = 0.7f),
                                                    lipColor = Color(0xFF05080E),
                                                    lipDepth = 1.5.dp,
                                                    elevation = 2.dp,
                                                    modifier = Modifier
                                                        .weight(1.25f)
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("core_facility_upgrade_${core.key}")
                                                ) {
                                                    Box(
                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "증축 ${upCost / 10000}만",
                                                            fontSize = 8.2.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = AccentCyan,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // 팬 인기도 & 오버롤(OVR)에 따라 최대 20단계까지 해금·강화되는 스폰서십 & 개인 자산
            item {
                val playerOvr = remember(state.stats, state.equippedItems, state.skills, state.player.role) {
                    BaseballEngine.calculateOVR(state)
                }
                SectionBox(borderColor = Color(0x5538BDF8)) {
                    Text("💼 스폰서십 & 개인 자산 투자", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = "팬 인기도(${GameCatalog.formatNumber(state.fans)}명)와 OVR($playerOvr) 성장에 따라 단계(Lv.1~20)가 자동 해금·강화됩니다.",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        lineHeight = 13.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        GameCatalog.INVESTMENTS_DB.forEach { def ->
                            val lv = BaseballEngine.getInvestmentLevel(state, def.key)
                            val isMax = lv >= def.maxLevel
                            val unlocked = lv > 0
                            val nextOvr = def.reqOvr + lv * def.stepOvr
                            val nextFans = def.reqFans + lv * def.stepFans
                            Surface3D(
                                cornerRadius = 9.dp,
                                topColor = if (unlocked) Color(0xFF142A38) else Color(0xFF1B202E),
                                bottomColor = if (unlocked) Color(0xFF0A141D) else Color(0xFF0D1018),
                                borderColor = if (isMax) AccentGold else if (unlocked) AccentCyan else BorderColor,
                                lipColor = Color(0xFF05070B),
                                lipDepth = 2.dp,
                                elevation = 3.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 7.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = def.name,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (unlocked) AccentCyan else Color.White,
                                                lineHeight = 14.sp
                                            )
                                            Surface3D(
                                                cornerRadius = 5.dp,
                                                topColor = if (isMax) Color(0xFF3E3112) else if (unlocked) Color(0xFF173145) else Color(0xFF202534),
                                                bottomColor = Color(0xFF0C1018),
                                                borderColor = if (isMax) AccentGold else if (unlocked) AccentCyan else BorderColor,
                                                lipDepth = 1.dp,
                                                elevation = 2.dp
                                            ) {
                                                Text(
                                                    text = if (unlocked) "Lv.$lv/${def.maxLevel}" else "미해금",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFamily = NumericFontFamily,
                                                    color = if (isMax) AccentGold else if (unlocked) AccentCyan else TextSecondary,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(1.dp))
                                        Text(
                                            text = def.desc,
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                            lineHeight = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(1.dp))
                                        Text(
                                            text = if (isMax) {
                                                "✨ 최고 등급(Lv.${def.maxLevel}) 강화 완료"
                                            } else {
                                                "다음 Lv.${lv + 1}: OVR $nextOvr+ & 팬 ${GameCatalog.formatNumber(nextFans)}명+"
                                            },
                                            fontSize = 9.sp,
                                            color = if (isMax) AccentGold else AccentLime,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = NumericFontFamily,
                                            lineHeight = 11.5.sp
                                        )
                                    }
                                    Spacer(Modifier.width(7.dp))
                                    Surface3D(
                                        cornerRadius = 7.dp,
                                        topColor = if (isMax) Color(0xFF3E3112) else if (unlocked) Color(0xFF173145) else Color(0xFF1F2432),
                                        bottomColor = Color(0xFF0B0E16),
                                        borderColor = if (isMax) AccentGold else if (unlocked) AccentCyan else BorderColor,
                                        lipDepth = 2.dp,
                                        elevation = 2.dp
                                    ) {
                                        Text(
                                            text = when {
                                                isMax -> "MAX"
                                                unlocked -> "Lv.$lv 적용중"
                                                else -> "조건 대기"
                                            },
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = NumericFontFamily,
                                            color = if (isMax) AccentGold else if (unlocked) AccentCyan else TextSecondary,
                                            modifier = Modifier
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                                .testTag("invest_${def.key}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionBox {
                    Text("개인 훈련 시설 인프라 (총 20종)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "보유 시설: ${state.ownedFacilities.size} / 20종 · 최고 등급 1개 적용: +$activeFacExp% (${activeFac?.name ?: "미보유"})",
                        fontSize = 10.sp,
                        color = AccentLime,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "※ 훈련 시설 경험치 보너스는 중복 적용되지 않으며 보유 중 최고 등급 1종만 적용됩니다.",
                        fontSize = 9.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            val indexedFacs = GameCatalog.FACILITIES_DB.mapIndexed { idx, fac -> idx to fac }
            items(indexedFacs.chunked(3)) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    rowItems.forEach { (idx, fac) ->
                        val owned = fac.id in state.ownedFacilities
                        val isActiveTop = activeFac?.id == fac.id
                        val tierGrade = when {
                            idx >= 16 -> "SS"
                            idx >= 11 -> "S"
                            idx >= 6 -> "A"
                            idx >= 3 -> "B"
                            else -> "C"
                        }
                        Surface3D(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 10.dp,
                            topColor = if (isActiveTop) Color(0xFF233015) else if (owned) Color(0xFF17272E) else Color(0xFF1B2130),
                            bottomColor = if (isActiveTop) Color(0xFF111809) else if (owned) Color(0xFF0C1519) else Color(0xFF0D1018),
                            borderColor = if (isActiveTop) AccentLime else if (owned) AccentCyan.copy(alpha = 0.55f) else BorderColor,
                            lipColor = if (isActiveTop) Color(0xFF476407) else Color(0xFF05070B),
                            lipDepth = 2.5.dp,
                            elevation = if (isActiveTop) 5.dp else 3.dp,
                            metallicStitch = isActiveTop
                        ) {
                            Column(modifier = Modifier.padding(2.5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(74.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                ) {
                                    FacilityArtCanvas(
                                        index = idx,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0x6E06080D))
                                            .padding(horizontal = 3.dp, vertical = 3.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface3D(
                                                cornerRadius = 4.dp,
                                                topColor = Color(0xE6192216),
                                                bottomColor = Color(0xE60A0D09),
                                                borderColor = AccentLime.copy(alpha = 0.55f),
                                                lipDepth = 1.dp,
                                                elevation = 1.dp
                                            ) {
                                                Text(
                                                    text = "+${fac.bonusExp}%",
                                                    fontSize = 7.8.sp,
                                                    color = AccentLime,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 1.dp)
                                                )
                                            }
                                            if (isActiveTop) {
                                                Surface3D(
                                                    cornerRadius = 4.dp,
                                                    topColor = Color(0xDD1A2D10),
                                                    bottomColor = Color(0xDD0B1506),
                                                    borderColor = AccentLime,
                                                    lipDepth = 1.dp,
                                                    elevation = 1.dp
                                                ) {
                                                    Text(
                                                        text = "적용",
                                                        fontSize = 7.5.sp,
                                                        color = AccentLime,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = fac.name,
                                            fontSize = 9.5.sp,
                                            lineHeight = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = fac.target,
                                            fontSize = 7.5.sp,
                                            color = Color(0xFFCBD5E1),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.5.dp))
                                val btnEnabled = !owned
                                val btnLabel = when {
                                    isActiveTop -> "적용중"
                                    owned -> "보유"
                                    else -> "🪙${GameCatalog.formatNumber(fac.price)}"
                                }
                                Surface3D(
                                    onClick = if (btnEnabled) { { onBuyFacility(fac.id) } } else null,
                                    cornerRadius = 7.dp,
                                    topColor = if (btnEnabled) Color(0xFFD6FF47) else Color(0xFF23293A),
                                    bottomColor = if (btnEnabled) AccentLime else Color(0xFF121620),
                                    borderColor = if (btnEnabled) Color(0xFFECFF9E) else if (isActiveTop) AccentLime.copy(alpha = 0.55f) else BorderColor,
                                    lipColor = if (btnEnabled) Color(0xFF476407) else Color(0xFF07090E),
                                    lipDepth = 2.dp,
                                    elevation = if (btnEnabled) 2.dp else 1.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = btnLabel,
                                            fontSize = 8.8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (btnEnabled) BgMain else if (isActiveTop) AccentLime else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
