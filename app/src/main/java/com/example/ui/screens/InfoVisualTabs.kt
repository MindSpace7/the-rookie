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
    onToggleCombine: (String) -> Unit,
    onSelectAllCombine: () -> Unit,
    onClearCombine: () -> Unit,
    onExecuteCombine: () -> Unit
) {
    val equippedCount = state.skills.count { it.equipped }
    val incomePct = BaseballEngine.getIncomeMultiplierPct(state)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 20.dp),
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
                        Text("프리미엄 스킬카드 뽑기 (총 500종)", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "보유 자금: 🪙 ${GameCatalog.formatNumber(state.resources.money)}원",
                            fontSize = 12.sp,
                            color = AccentGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(color = Color(0xFF0E1015), shape = RoundedCornerShape(10.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("등급별 출현 확률 테이블", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "C급: 80.0% · B급: 10.0% · A급: 7.9% · S급: 1.0% · SS급: 0.1%\n(고수익 알바/명성 수익 향상 카드 포함)",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SecondaryDarkButton("1회 뽑기 (10,000원)", modifier = Modifier.weight(1f)) { onDraw(1) }
                            PrimaryLimeButton("10회 뽑기 (95,000원)", modifier = Modifier.weight(1f)) { onDraw(10) }
                        }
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
    onBuyFacility: (String) -> Unit
) {
    val role = state.player.role
    val totalFacExp = state.ownedFacilities.sumOf { fid ->
        GameCatalog.FACILITIES_DB.find { it.id == fid }?.bonusExp ?: 0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 20.dp),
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
    onInteractBond: (String) -> Unit
) {
    fun getBondRank(aff: Int): String = when {
        aff >= 80 -> "S급"
        aff >= 55 -> "A급"
        aff >= 30 -> "B급"
        else -> "C급"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "카드를 터치해 직접 교류하거나 훈련 중 [인연] 이벤트로 친밀도·동기부여를 높이세요.",
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        items(state.bonds.size) { idx ->
            val b = state.bonds[idx]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onInteractBond(b.id) },
                color = BgCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor)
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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text("[${b.role}]", fontSize = 10.sp, color = AccentCyan, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.width(4.dp))
                                Text(b.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            val isMatchLocked = state.date.daysToNextMatch <= 0
                            Surface(
                                color = if (isMatchLocked) Color(0xFF1F2430) else Color(0x26B4F51E),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (isMatchLocked) "경기우선 (${b.aff}%)" else "${getBondRank(b.aff)} (${b.aff}%) · 교류+",
                                    fontSize = 10.sp,
                                    color = if (isMatchLocked) TextSecondary else AccentLime,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(b.bonusDesc, fontSize = 11.sp, color = Color(0xFFD1D5DB), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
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
                                    .background(AccentCyan)
                            )
                        }
                    }
                }
            }
        }
    }
}
