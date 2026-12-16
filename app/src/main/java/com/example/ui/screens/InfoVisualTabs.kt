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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
    val equippedCount = state.skills.count { it.equipped }
    val incomePct = BaseballEngine.getIncomeMultiplierPct(state)
    val totalCatalogSize = GameCatalog.SKILL_CARDS_DB.size.coerceAtLeast(1)
    val discoveredCount = state.discoveredSkillIds.size.coerceAtMost(totalCatalogSize)
    val codexPct = (discoveredCount * 100) / totalCatalogSize

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("skills_lazy_column"),
        contentPadding = PaddingValues(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Surface(
                color = Color(0xFF0E131D),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, BorderColor),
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(BgTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((discoveredCount.toFloat() / totalCatalogSize).coerceIn(0f, 1f))
                                .background(AccentCyan)
                        )
                    }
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
                        listOf("ALL", "SS", "S", "A", "B", "C").forEach { g ->
                            val label = if (g == "ALL") "전체 (${state.skills.size})" else "${g}급"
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
                val gradeOrder = mapOf("SS" to 0, "S" to 1, "A" to 2, "B" to 3, "C" to 4)
                val baseSkills = if (filterGrade == "ALL") state.skills else state.skills.filter { it.grade == filterGrade }
                val filtered = baseSkills.sortedWith(
                    compareBy<OwnedSkill>(
                        { gradeOrder[it.grade] ?: 99 },
                        { !it.equipped },
                        { -it.value },
                        { it.id }
                    )
                )
                items(filtered.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { sk ->
                            SkillVisualCard(
                                skill = sk,
                                equipped = sk.equipped,
                                actionLabel = if (sk.equipped) "해제" else "장착",
                                isSecondaryAction = sk.equipped,
                                modifier = Modifier.weight(1f),
                                onAction = { onToggleEquip(sk.uid) }
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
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
                        Surface(color = Color(0xFF0E1015), shape = RoundedCornerShape(8.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("등급별 출현 확률 테이블", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "C급: 80.0% · B급: 10.0% · A급: 7.9% · S급: 1.0% · SS급: 0.1%\n(고수익 알바/명성 수익 향상 카드 포함)",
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
                val gradeOrder = mapOf("S" to 0, "A" to 1, "B" to 2, "C" to 3)
                val combinable = state.skills
                    .filter { !it.equipped && it.grade != "SS" }
                    .sortedWith(compareBy<OwnedSkill>({ gradeOrder[it.grade] ?: 99 }, { -it.value }, { it.id }))
                val selectedCards = combinable.filter { it.uid in selectedCombineUids }
                val gradeBatches = listOf("C", "B", "A", "S").mapNotNull { g ->
                    val cnt = selectedCards.count { it.grade == g }
                    if (cnt > 0) "${g}급 ${cnt / 3}회${if (cnt % 3 > 0) "(잔여 ${cnt % 3})" else ""}" else null
                }
                val batches = selectedCards.groupBy { it.grade }.values.sumOf { it.size / 3 }
                val remainder = selectedCards.size - (batches * 3)
                val canCombine = batches >= 1

                item {
                    SectionBox {
                        Text("🃏 스킬카드 동일 등급 일괄 조합", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "• 반드시 같은 등급(C·B·A·S) 카드 3장 단위로만 조합됩니다. (서로 다른 등급 합산 불가)\n" +
                                "• 성공 시 1단계 상위 등급, 실패 시 동일 등급 카드가 획득되며 잔여 카드는 유지됩니다.",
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
                        Surface(
                            color = Color(0xFF0E1015),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderColor),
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

                items(combinable.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { sk ->
                            val isSel = sk.uid in selectedCombineUids
                            SkillVisualCard(
                                skill = sk,
                                equipped = isSel,
                                topRightTag = if (isSel) "✔ 선택됨" else "선택",
                                actionLabel = if (isSel) "선택 해제" else "조합 선택",
                                isSecondaryAction = !isSel,
                                modifier = Modifier.weight(1f),
                                onAction = { onToggleCombine(sk.uid) }
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillVisualCard(
    skill: OwnedSkill,
    equipped: Boolean,
    topRightTag: String = if (equipped) "장착중" else "",
    actionLabel: String,
    isSecondaryAction: Boolean,
    modifier: Modifier = Modifier,
    onAction: () -> Unit
) {
    Surface(
        modifier = modifier,
        color = BgCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (equipped) AccentLime else BorderColor)
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                SkillCardArtCanvas(grade = skill.grade, iconType = skill.icon)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 3.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GradeBadge(skill.grade)
                    if (topRightTag.isNotEmpty()) {
                        Surface(color = Color(0xCC0A0B0E), shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = topRightTag,
                                fontSize = 8.5.sp,
                                color = AccentLime,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Surface(
                    color = Color(0xD10A0B0E),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, Color(0x4DB4F51E)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp)
                ) {
                    Text(
                        text = getSkillStatPillText(skill),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentLime,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Text(skill.name, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(skill.condition, fontSize = 9.5.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            if (isSecondaryAction) {
                SecondaryDarkButton(actionLabel, modifier = Modifier.fillMaxWidth(), onClick = onAction)
            } else {
                PrimaryLimeButton(actionLabel, modifier = Modifier.fillMaxWidth(), onClick = onAction)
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
    onRunFanEvent: (String) -> Unit
) {
    val role = state.player.role
    val totalFacExp = state.ownedFacilities.sumOf { fid ->
        GameCatalog.FACILITIES_BY_ID[fid]?.bonusExp ?: 0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("items_lazy_column"),
        contentPadding = PaddingValues(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryDarkButton("착용 장비", active = mode == ItemSubMode.EQUIP, modifier = Modifier.weight(1f)) {
                    onSelectMode(ItemSubMode.EQUIP)
                }
                SecondaryDarkButton("훈련 시설 (10종)", active = mode == ItemSubMode.FACILITY, modifier = Modifier.weight(1f)) {
                    onSelectMode(ItemSubMode.FACILITY)
                }
            }
        }

        if (mode == ItemSubMode.EQUIP) {
            item {
                Text(
                    text = "보유 자금: 🪙 ${GameCatalog.formatNumber(state.resources.money)}원 · 포지션(${if (role == "batter") "타자" else "투수"}) 전용 및 공용 장비",
                    fontSize = 11.sp,
                    color = AccentGold
                )
            }
            val roleEquip = GameCatalog.EQUIPMENT_DB.filter { it.role == "all" || it.role == role }
            items(roleEquip.chunked(2)) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { eq ->
                        val owned = eq.id in state.ownedItems
                        val equipped = state.equippedItems[eq.slot] == eq.id
                        val bonusStr = eq.bonus.entries.joinToString(", ") { (k, v) -> "${GameCatalog.getStatKoreanName(k)} +$v" }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = BgCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (equipped) AccentLime else BorderColor)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF0D0F14))
                                ) {
                                    EquipArtCanvas(slot = eq.slot, grade = eq.grade)
                                    Box(modifier = Modifier.align(Alignment.TopStart).padding(3.dp)) {
                                        GradeBadge(eq.grade)
                                    }
                                    Surface(
                                        color = Color(0xBF0A0B0E),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(3.dp)
                                    ) {
                                        Text(
                                            text = if (equipped) "장착중" else eq.slot,
                                            fontSize = 8.5.sp,
                                            color = if (equipped) AccentLime else TextSecondary,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(eq.name, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(bonusStr, fontSize = 9.5.sp, color = Color(0xFFD1D5DB), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                if (!owned) {
                                    PrimaryLimeButton("구매 🪙${GameCatalog.formatNumber(eq.price)}", modifier = Modifier.fillMaxWidth()) {
                                        onBuyEquipment(eq.id)
                                    }
                                } else if (equipped) {
                                    SecondaryDarkButton("장착 해제", modifier = Modifier.fillMaxWidth()) {
                                        onToggleEquipItem(eq.id)
                                    }
                                } else {
                                    PrimaryLimeButton("장착하기", modifier = Modifier.fillMaxWidth()) {
                                        onToggleEquipItem(eq.id)
                                    }
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            // 팬 인기도 & 오버롤(OVR)에 따라 자동 해금·업그레이드되는 스폰서십 & 개인 자산
            item {
                val playerOvr = remember(state.stats, state.equippedItems, state.skills, state.player.role) {
                    BaseballEngine.calculateOVR(state)
                }
                SectionBox(borderColor = Color(0x5538BDF8)) {
                    Text("💼 스폰서십 & 개인 자산 투자 (자동 승급)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "팬 인기도(${GameCatalog.formatNumber(state.fans)}명)와 OVR($playerOvr) 성장에 따라 단계(Lv.1~5)가 자동 해금·강화됩니다.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        GameCatalog.INVESTMENTS_DB.forEach { def ->
                            val lv = BaseballEngine.getInvestmentLevel(state, def.key)
                            val isMax = lv >= def.maxLevel
                            val unlocked = lv > 0
                            val nextOvr = def.reqOvr + lv * def.stepOvr
                            val nextFans = def.reqFans + lv * def.stepFans
                            Surface(
                                color = if (unlocked) Color(0xFF0E1F29) else BgSub,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, if (isMax) AccentGold else if (unlocked) AccentCyan else BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = def.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (unlocked) AccentCyan else Color.White
                                            )
                                            Surface(
                                                color = if (isMax) Color(0x33FACC15) else if (unlocked) Color(0x3338BDF8) else Color(0x18FFFFFF),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = if (unlocked) "Lv.$lv/${def.maxLevel}" else "미해금",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontFamily = NumericFontFamily,
                                                    color = if (isMax) AccentGold else if (unlocked) AccentCyan else TextSecondary,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = def.desc,
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = if (isMax) {
                                                "✨ 최고 등급 자동 승급 완료"
                                            } else {
                                                "다음 Lv.${lv + 1}: OVR $nextOvr+ & 팬 ${GameCatalog.formatNumber(nextFans)}명+"
                                            },
                                            fontSize = 9.5.sp,
                                            color = if (isMax) AccentGold else AccentLime,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = NumericFontFamily
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = if (isMax) Color(0x28FACC15) else if (unlocked) Color(0x3338BDF8) else Color(0x14FFFFFF),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (isMax) AccentGold else if (unlocked) AccentCyan else BorderColor)
                                    ) {
                                        Text(
                                            text = when {
                                                isMax -> "MAX"
                                                unlocked -> "Lv.$lv 적용중"
                                                else -> "조건 대기"
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = NumericFontFamily,
                                            color = if (isMax) AccentGold else if (unlocked) AccentCyan else TextSecondary,
                                            modifier = Modifier
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("invest_${def.key}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 팬 이벤트
            item {
                SectionBox(borderColor = Color(0x55F472B6)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("팬 이벤트", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBCFE8))
                        Text(
                            text = "💖 ${GameCatalog.formatNumber(state.fans)}명",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF472B6),
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SecondaryDarkButton(
                            text = "✍️ 팬사인회\n(2천↑·+15만)",
                            active = state.fans >= 2000,
                            modifier = Modifier.weight(1f).testTag("fan_event_signing"),
                            onClick = { onRunFanEvent("signing") }
                        )
                        SecondaryDarkButton(
                            text = "🎤 팬미팅\n(5천↑·+50만)",
                            active = state.fans >= 5000,
                            modifier = Modifier.weight(1f).testTag("fan_event_meeting"),
                            onClick = { onRunFanEvent("meeting") }
                        )
                    }
                }
            }

            item {
                SectionBox {
                    Text("개인 훈련 시설 인프라 (총 10종)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "보유 시설: ${state.ownedFacilities.size} / 10종 · 누적 훈련 경험치 보너스: +$totalFacExp%",
                        fontSize = 10.5.sp,
                        color = AccentLime,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            val indexedFacs = GameCatalog.FACILITIES_DB.mapIndexed { idx, fac -> idx to fac }
            items(indexedFacs.chunked(2)) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (idx, fac) ->
                        val owned = fac.id in state.ownedFacilities
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = BgCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (owned) Color(0x66B4F51E) else BorderColor)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF0D0F14))
                                ) {
                                    FacilityArtCanvas(index = idx)
                                    Surface(
                                        color = Color(0xBF0A0B0E),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.align(Alignment.TopStart).padding(3.dp)
                                    ) {
                                        Text(
                                            text = "#${idx + 1}",
                                            fontSize = 8.5.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    Surface(
                                        color = Color(0xD10A0B0E),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(3.dp)
                                    ) {
                                        Text(
                                            text = "EXP +${fac.bonusExp}%",
                                            fontSize = 8.5.sp,
                                            color = AccentLime,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(fac.name, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(fac.desc, fontSize = 9.5.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                if (owned) {
                                    SecondaryDarkButton("✔ 적용 중", active = true, enabled = false, modifier = Modifier.fillMaxWidth()) {}
                                } else {
                                    PrimaryLimeButton("구축 🪙${GameCatalog.formatNumber(fac.price)}", modifier = Modifier.fillMaxWidth()) {
                                        onBuyFacility(fac.id)
                                    }
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
