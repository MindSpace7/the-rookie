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
                val filtered = if (filterGrade == "ALL") state.skills else state.skills.filter { it.grade == filterGrade }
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
                val combinable = state.skills.filter { !it.equipped && it.grade != "SS" }
                val selectedCards = combinable.filter { it.uid in selectedCombineUids }
                val batches = selectedCards.size / 3
                val remainder = selectedCards.size % 3
                val canCombine = batches >= 1

                item {
                    SectionBox {
                        Text("🃏 스킬카드 일괄 조합 (3장 제한 해제)", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "• 장착하지 않은 비-SS 보유카드를 3장 단위로 무제한 선택해 일괄 합성할 수 있습니다.\n" +
                                "• 동일 등급 3장씩 우선 조합되며, 성공 시 1단계 상위 등급, 실패 시 동일 등급 카드가 획득됩니다.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryDarkButton(
                                text = "✨ 미장착 보유카드 전체 선택 (${combinable.size})",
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
                            Text(
                                text = "선택된 미장착 카드: ${selectedCards.size}장 → 총 ${batches}회 일괄 합성 (잔여 ${remainder}장 유지)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canCombine) AccentGold else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        PrimaryLimeButton(
                            text = if (canCombine) "⚡ 선택한 카드 한 번에 일괄 조합 (${batches}회)" else "미장착 카드 3장 이상을 선택하세요",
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
    onTrainCoreFacility: (String) -> Unit,
    onUpgradeCoreFacility: (String) -> Unit,
    onBuyInvestment: (String) -> Unit,
    onRunFanEvent: (String) -> Unit,
    onRunRomanceTraining: () -> Unit,
    onRunPartTimeJob: (String) -> Unit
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
                SecondaryDarkButton("훈련 시설 (20종)", active = mode == ItemSubMode.FACILITY, modifier = Modifier.weight(1f)) {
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
            // v9 핵심 4종 훈련시설 (리커버리 포함, Lv.1~5)
            item {
                SectionBox(borderColor = Color(0x55B4F51E)) {
                    Text("핵심 훈련시설 4종 (리커버리 포함 · Lv.1~5)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "시설별 HP·동기·컨디션 변동 및 실패율/대박 배수 적용 (리커버리는 고정 Lv.1)",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameCatalog.CORE_FACILITIES.forEach { fac ->
                            val isRecovery = fac.key == "recovery"
                            val lv = if (isRecovery) 1 else (state.facilityLevels[fac.key] ?: 1).coerceIn(1, 5)
                            val baseExp = if (isRecovery) 8 else BaseballEngine.getCoreFacilityBaseExp(lv)
                            val upCost = BaseballEngine.getCoreFacilityUpgradeCost(lv)
                            val statLabels = fac.stats.joinToString(", ") { GameCatalog.getStatKoreanName(it) }
                            Surface(
                                color = if (isRecovery) Color(0xFF10201A) else BgSub,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, if (isRecovery) Color(0x5522C55E) else BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(9.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isRecovery) "${fac.name} · 고정 Lv.1" else "${fac.name} · Lv.$lv",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isRecovery) Color(0xFF86EFAC) else Color.White
                                        )
                                        Text(
                                            text = "기본 EXP +$baseExp",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentLime,
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${fac.desc} ($statLabels)",
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        PrimaryLimeButton(
                                            text = if (isRecovery) "회복 훈련" else "훈련하기",
                                            modifier = Modifier.weight(1f).testTag("core_fac_train_${fac.key}"),
                                            onClick = { onTrainCoreFacility(fac.key) }
                                        )
                                        if (isRecovery) {
                                            Surface(
                                                color = Color(0xFF12231B),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Color(0x5522C55E)),
                                                modifier = Modifier.weight(0.75f).height(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "HP +${fac.hpDelta}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF86EFAC)
                                                    )
                                                }
                                            }
                                        } else {
                                            SecondaryDarkButton(
                                                text = if (lv >= 5) "최대 Lv.5" else "증축 ${GameCatalog.formatNumber(upCost)}원",
                                                enabled = lv < 5,
                                                modifier = Modifier.weight(1.1f).testTag("core_fac_upgrade_${fac.key}"),
                                                onClick = { onUpgradeCoreFacility(fac.key) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // v12 스폰서십 & 개인 자산 투자
            item {
                val playerOvr = remember(state.stats, state.equippedItems, state.skills, state.player.role) {
                    BaseballEngine.calculateOVR(state)
                }
                SectionBox(borderColor = Color(0x5538BDF8)) {
                    Text("💼 스폰서십 & 개인 자산 투자", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "에이전트·전담 센터·글로벌 스폰서·메디컬 팀을 영구 활성화합니다.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        GameCatalog.INVESTMENTS_DB.forEach { def ->
                            val owned = state.investments[def.key] == true
                            val meetsOvr = playerOvr >= def.reqOvr
                            val meetsCost = state.resources.money >= def.cost
                            val canBuy = !owned && meetsOvr && meetsCost
                            Surface(
                                color = if (owned) Color(0xFF0E1F29) else BgSub,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, if (owned) AccentCyan else BorderColor),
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
                                        Text(
                                            text = def.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (owned) AccentCyan else Color.White
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = def.desc,
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                        if (!owned && def.reqOvr > 0 && !meetsOvr) {
                                            Text(
                                                text = "필요 OVR ${def.reqOvr} (현재 $playerOvr)",
                                                fontSize = 9.5.sp,
                                                color = AccentGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (owned) {
                                        Surface(
                                            color = Color(0x3338BDF8),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, AccentCyan)
                                        ) {
                                            Text(
                                                text = "계약 완료",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AccentCyan,
                                                modifier = Modifier
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    .testTag("invest_${def.key}")
                                            )
                                        }
                                    } else {
                                        val label = if (def.cost <= 0L) "무료 체결" else "${GameCatalog.formatNumber(def.cost)}원"
                                        PrimaryLimeButton(
                                            text = label,
                                            enabled = canBuy,
                                            modifier = Modifier.testTag("invest_${def.key}"),
                                            onClick = { onBuyInvestment(def.key) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // v9 야구 관련 아르바이트 (직업 Lv & 능력치 비례 수익)
            item {
                val jobs = state.partTimeJobs.ifEmpty { GameCatalog.INITIAL_PART_TIME_JOBS }
                SectionBox(borderColor = Color(0x55EAB308)) {
                    Text("야구 관련 아르바이트 (직업 Lv & 능력치 비례 수익)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "관련 스탯·직업 레벨·수익 스킬카드가 높을수록 임금이 상승합니다. (경기일 잠금)",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        jobs.forEach { job ->
                            val pay = BaseballEngine.getPartTimePay(state, job)
                            val reqXp = job.level * 100
                            val statName = GameCatalog.getStatKoreanName(job.reqStat)
                            val isMatchLocked = state.date.daysToNextMatch <= 0
                            Surface(
                                color = BgSub,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, BorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 9.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = job.name,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Surface(
                                                color = Color(0x28EAB308),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "Lv.${job.level}",
                                                    fontSize = 9.sp,
                                                    color = AccentGold,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "수익 ${GameCatalog.formatNumber(pay)}원 · HP ${job.hpDelta} · $statName 비례 (${job.exp}/$reqXp XP)",
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                            fontFamily = JetBrainsMonoFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    SecondaryDarkButton(
                                        text = if (isMatchLocked) "잠금" else "근무",
                                        active = !isMatchLocked,
                                        modifier = Modifier.testTag("part_time_job_${job.id}"),
                                        onClick = { onRunPartTimeJob(job.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // v8 팬 이벤트 & 커플 동반 훈련
            item {
                SectionBox(borderColor = Color(0x55F472B6)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("팬 이벤트 & 특별 동반 훈련", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBCFE8))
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
                    Spacer(Modifier.height(6.dp))
                    val hasPartner = state.bonds.any { it.status == "연애중" || it.status == "결혼" }
                    SecondaryDarkButton(
                        text = if (hasPartner) "💑 커플 동반 훈련 (+25XP · 컨디션/동기 +20%)" else "💑 커플 동반 훈련 (연애중/결혼 필요)",
                        active = hasPartner,
                        modifier = Modifier.fillMaxWidth().testTag("romance_training_button"),
                        onClick = onRunRomanceTraining
                    )
                }
            }

            item {
                SectionBox {
                    Text("개인 훈련 시설 인프라 (총 20종)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "보유 시설: ${state.ownedFacilities.size} / 20종 · 누적 훈련 경험치 보너스: +$totalFacExp%",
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

@Composable
internal fun BondsSubContent(
    state: GameState,
    onInteractBond: (String) -> Unit,
    onRunRomanceTraining: () -> Unit
) {
    fun getBondRank(aff: Int): String = when {
        aff >= 80 -> "S급"
        aff >= 55 -> "A급"
        aff >= 30 -> "B급"
        else -> "C급"
    }
    val hasPartner = state.bonds.any { it.status == "연애중" || it.status == "결혼" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                color = if (hasPartner) Color(0x22FB7185) else Color(0xFF10131C),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (hasPartner) Color(0x88FB7185) else BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "💑 커플 동반 훈련 이벤트",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hasPartner) Color(0xFFFECDD3) else Color.White
                        )
                        Text(
                            text = if (hasPartner) "컨디션·동기 +20% · 주요 능력치 +25 XP" else "이성 인연 호감도 80% 연애 / 100% 결혼 달성 시 해금",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    SecondaryDarkButton(
                        text = "동반 훈련",
                        active = hasPartner,
                        onClick = onRunRomanceTraining
                    )
                }
            }
        }
        item {
            Text(
                text = "카드를 터치해 직접 교류하거나 훈련 중 [인연] 이벤트로 친밀도·동기부여를 높이세요.",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        items(state.bonds.size) { idx ->
            val b = state.bonds[idx]
            val isRomantic = b.status == "연애중" || b.status == "결혼"
            val statusColor = when (b.status) {
                "결혼" -> AccentGold
                "연애중" -> Color(0xFFFB7185)
                "은사" -> AccentCyan
                "동료" -> AccentLime
                else -> TextSecondary
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onInteractBond(b.id) },
                color = BgCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isRomantic) Color(0x88FB7185) else BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2937))
                    ) {
                        BondAvatarCanvas(index = idx)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = statusColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = if (b.romanceable && !isRomantic) "${b.status} ♥" else b.status,
                                        fontSize = 9.sp,
                                        color = statusColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                Text(
                                    text = b.name,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val isMatchLocked = state.date.daysToNextMatch <= 0
                            Surface(
                                color = if (isMatchLocked) Color(0xFF1F2430) else Color(0x26B4F51E),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (isMatchLocked) "경기우선 (${b.aff}%)" else "${getBondRank(b.aff)} (${b.aff}%) · 교류+",
                                    fontSize = 9.5.sp,
                                    color = if (isMatchLocked) TextSecondary else AccentLime,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("[${b.role}] ${b.bonusDesc}", fontSize = 10.5.sp, color = Color(0xFFD1D5DB), maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                    .fillMaxWidth((b.aff.toFloat() / b.maxAff.coerceAtLeast(1)).coerceIn(0f, 1f))
                                    .background(if (isRomantic) Color(0xFFFB7185) else AccentCyan)
                            )
                        }
                    }
                }
            }
        }
    }
}
