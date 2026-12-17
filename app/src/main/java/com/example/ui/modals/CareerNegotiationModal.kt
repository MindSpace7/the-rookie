package com.example.ui.modals

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClauseProposalResult
import com.example.data.ContractOffer
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.FullScreenModalOverlay
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SectionBox
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun CareerNegotiationModal(
    state: GameState = BaseballEngine.createDefaultState(),
    mode: String,
    offers: List<ContractOffer>,
    isTransferOpen: Boolean = true,
    transferReason: String = "",
    lastClauseProposal: ClauseProposalResult? = null,
    onProposeClauses: (
        offer: ContractOffer,
        selectedClauses: List<String>,
        agentExtraOption: Boolean
    ) -> ClauseProposalResult? = { _, _, _ -> null },
    onClearClauseProposal: () -> Unit = {},
    onNegotiateOffer: (
        offer: ContractOffer,
        contractYears: Int,
        requestedSalary: Long,
        selectedClauses: List<String>,
        agentExtraOption: Boolean,
        incentiveTier: String
    ) -> Unit,
    onRejectOffer: (ContractOffer) -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    if (offers.isEmpty()) return
    val isDraft = mode == "DRAFT"
    val title = if (isDraft) "KBO 신인 드래프트 & 해외 직행 오퍼" else "스토브리그 FA & 해외 리그 이적 협상"
    val sub = if (isDraft) {
        "계약 체결 시 현재 시즌 종료 후 다음 연도(year+1)부터 새 구단 일정과 성적이 시작됩니다. 영입 구단과 세부 조항을 선택하세요."
    } else {
        "계약 체결 시 현재 시즌 종료 후 다음 연도(year+1)부터 새 구단 일정과 성적이 시작됩니다. 계약 기간, 희망 연봉, 옵션을 협상하세요."
    }

    var selectedOfferId by remember(offers) { mutableStateOf(offers.first().id) }
    val selectedOffer = offers.find { it.id == selectedOfferId } ?: offers.first()

    var contractYears by remember(selectedOffer.id, mode) { mutableIntStateOf(if (isDraft) 3 else 4) }
    var salaryInput by remember(selectedOffer.id) { mutableStateOf(selectedOffer.salary.toString()) }
    var salaryAdjPct by remember(selectedOffer.id) { mutableFloatStateOf(0f) }
    var incentiveTier by remember(selectedOffer.id) { mutableStateOf("std") }
    var selectedClauses by remember(selectedOffer.id) {
        mutableStateOf(emptySet<String>())
    }
    var agentExtraOpt by remember(selectedOffer.id) { mutableStateOf(false) }

    // Keep salary input in sync if ViewModel updates offer salary from a counter-offer
    LaunchedEffect(selectedOffer.salary) {
        salaryInput = selectedOffer.salary.toString()
        salaryAdjPct = 0f
    }

    val requestedSalary = salaryInput.toLongOrNull()?.coerceAtLeast(0L) ?: selectedOffer.salary
    val salaryStep = max(1_000_000L, selectedOffer.salary / 10L)
    val preview = remember(
        state,
        selectedOffer,
        contractYears,
        requestedSalary,
        selectedClauses,
        agentExtraOpt,
        incentiveTier
    ) {
        BaseballEngine.calcNegotiationAcceptance(
            state = state,
            offer = selectedOffer,
            contractYears = contractYears,
            requestedSalary = requestedSalary,
            selectedClauses = selectedClauses.toList(),
            agentExtraOption = agentExtraOpt,
            incentiveTier = incentiveTier
        )
    }
    val targetProbColor = when {
        preview.acceptProbPct >= 65 -> Color(0xFF38BDF8)
        preview.acceptProbPct >= 40 -> Color(0xFFFBBF24)
        else -> Color(0xFFF43F5E)
    }
    val probColor by animateColorAsState(targetValue = targetProbColor, label = "gmProbColor")
    val probWidth by animateFloatAsState(targetValue = (preview.acceptProbPct / 100f).coerceIn(0.05f, 1f), label = "gmProbBar")

    FullScreenModalOverlay(backgroundColor = Color(0xF5070A10)) {
        Column(modifier = Modifier.fillMaxSize()) {
                // Sticky Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CAREER NEGOTIATION", fontSize = 10.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    onNegotiateOffer(
                                        selectedOffer,
                                        contractYears,
                                        requestedSalary,
                                        selectedClauses.toList(),
                                        agentExtraOpt,
                                        incentiveTier
                                    )
                                },
                                enabled = isTransferOpen,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentLime, contentColor = BgMain),
                                shape = RoundedCornerShape(7.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 34.dp).testTag("career_top_accept_button")
                            ) {
                                Text("✅ 수락", fontSize = 10.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onRejectOffer(selectedOffer) },
                                enabled = isTransferOpen,
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(1.dp, Color(0x88EF4444)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 34.dp).testTag("career_top_reject_button")
                            ) {
                                Text("❌ 거절", fontSize = 10.5.sp, color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            if (onDismiss != null) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(7.dp),
                                    border = BorderStroke(1.dp, BorderColor),
                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 34.dp).testTag("career_modal_close_button")
                                ) {
                                    Text("닫기", fontSize = 10.5.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(sub, fontSize = 11.5.sp, color = TextSecondary)
                    if (transferReason.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Surface3D(
                            cornerRadius = 9.dp,
                            topColor = if (isTransferOpen) Color(0xFF173824) else Color(0xFF3A161A),
                            bottomColor = if (isTransferOpen) Color(0xFF0A1D12) else Color(0xFF1F090C),
                            borderColor = if (isTransferOpen) Color(0xAA22C55E) else Color(0xAAEF4444),
                            lipDepth = 2.dp,
                            elevation = 3.dp,
                            modifier = Modifier.fillMaxWidth().testTag("transfer_window_banner")
                        ) {
                            Text(
                                text = transferReason,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isTransferOpen) Color(0xFF86EFAC) else Color(0xFFFCA5A5),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = BorderColor)

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 0. v16 Live GM Acceptance Probability Bar & Quote
                    Surface3D(
                        cornerRadius = 12.dp,
                        topColor = Color(0xFF142136),
                        bottomColor = Color(0xFF0A101C),
                        borderColor = probColor.copy(alpha = 0.7f),
                        lipColor = Color(0xFF04060A),
                        lipDepth = 3.dp,
                        elevation = 5.dp,
                        glowColor = probColor,
                        modifier = Modifier.fillMaxWidth().testTag("nego_prob_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🤝 단장(GM) 실시간 협상 수락 확률",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${preview.acceptProbPct}%",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = probColor,
                                    modifier = Modifier.testTag("nego_prob_text")
                                )
                            }
                            com.example.ui.components.ProgressBar3D(
                                progress = probWidth,
                                fillColors = listOf(probColor, probColor.copy(alpha = 0.7f)),
                                height = 8.dp,
                                cornerRadius = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = preview.gmQuote,
                                fontSize = 11.sp,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // 1. Selectable Club Offer Cards
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(offers, key = { it.id }) { off ->
                            val isSelected = off.id == selectedOffer.id
                            Surface3D(
                                cornerRadius = 13.dp,
                                topColor = if (isSelected) Color(0xFF243315) else Color(0xFF1D2230),
                                bottomColor = if (isSelected) Color(0xFF131C0B) else Color(0xFF0F121B),
                                borderColor = if (isSelected) AccentLime else BorderColor,
                                lipColor = if (isSelected) Color(0xFF476407) else Color(0xFF05070B),
                                lipDepth = if (isSelected) 4.dp else 3.dp,
                                elevation = if (isSelected) 7.dp else 4.dp,
                                glowColor = if (isSelected) AccentLime else null,
                                perspectiveTiltX = if (isSelected) -2f else 0f,
                                modifier = Modifier.width(196.dp),
                                onClick = {
                                    selectedOfferId = off.id
                                    onClearClauseProposal()
                                }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ClubLogoBadge(teamName = off.team, size = 34.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = GameCatalog.LEAGUES[off.leagueIdx].name,
                                                fontSize = 9.sp,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = off.team,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(off.round, fontSize = 10.sp, color = AccentGold, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(
                                        text = "연봉 ${GameCatalog.formatNumber(off.salary)}원",
                                        fontSize = 11.sp,
                                        color = Color(0xFFE5E7EB),
                                        fontFamily = JetBrainsMonoFamily
                                    )
                                    Text(
                                        text = "계약금 ${GameCatalog.formatNumber(off.bonus)}원",
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        fontFamily = JetBrainsMonoFamily
                                    )
                                }
                            }
                        }
                    }

                    // 2. Selected Offer Terms & Reject Action
                    SectionBox(borderColor = AccentLime) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ClubLogoBadge(teamName = selectedOffer.team, size = 38.dp)
                                Column {
                                    Text(selectedOffer.team, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                                    Text(
                                        text = "기본 제시 ${GameCatalog.formatNumber(selectedOffer.salary)}원",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    onClearClauseProposal()
                                    onRejectOffer(selectedOffer)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("negotiate_reject_button"),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AccentRed),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xFF281216),
                                    contentColor = AccentRed
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("오퍼 거절", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("계약 기간 (Contract Years)", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf(1, 2, 3, 4, 6).forEach { yrs ->
                                SecondaryDarkButton(
                                    text = "${yrs}년",
                                    active = contractYears == yrs,
                                    modifier = Modifier.weight(1f).testTag("contract_year_$yrs"),
                                    onClick = { contractYears = yrs }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("희망 연봉 조율 (-20% ~ +40%)", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            Text(
                                text = "상한 ${GameCatalog.formatNumber(preview.maxAcceptableSalary)}원",
                                fontSize = 10.sp,
                                color = AccentCyan,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Slider(
                            value = salaryAdjPct,
                            onValueChange = { rawPct ->
                                val snapped = ((rawPct / 5f).roundToInt() * 5).coerceIn(-20, 40)
                                salaryAdjPct = snapped.toFloat()
                                val nextSal = max(0L, (selectedOffer.salary * (1.0 + snapped / 100.0)).roundToLong())
                                salaryInput = nextSal.toString()
                            },
                            valueRange = -20f..40f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = AccentLime,
                                activeTrackColor = AccentLime,
                                inactiveTrackColor = Color(0xFF1F2636)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("salary_adjust_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SecondaryDarkButton(
                                text = "-10%",
                                modifier = Modifier.width(66.dp),
                                onClick = {
                                    val nextVal = max(0L, requestedSalary - salaryStep)
                                    salaryInput = nextVal.toString()
                                    if (selectedOffer.salary > 0L) {
                                        val pct = (((nextVal.toDouble() - selectedOffer.salary) / selectedOffer.salary) * 100.0)
                                        salaryAdjPct = pct.toFloat().coerceIn(-20f, 40f)
                                    }
                                }
                            )
                            OutlinedTextField(
                                value = salaryInput,
                                onValueChange = { raw ->
                                    if (raw.all { it.isDigit() } && raw.length <= 12) {
                                        salaryInput = raw
                                        val v = raw.toLongOrNull()
                                        if (v != null && selectedOffer.salary > 0L) {
                                            val pct = (((v.toDouble() - selectedOffer.salary) / selectedOffer.salary) * 100.0)
                                            salaryAdjPct = pct.toFloat().coerceIn(-20f, 40f)
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("salary_input_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFF0D0F14),
                                    unfocusedContainerColor = Color(0xFF0D0F14),
                                    focusedBorderColor = AccentLime,
                                    unfocusedBorderColor = BorderColor,
                                    focusedTextColor = AccentGold,
                                    unfocusedTextColor = AccentGold
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            SecondaryDarkButton(
                                text = "+10%",
                                modifier = Modifier.width(66.dp),
                                onClick = {
                                    val nextVal = requestedSalary + salaryStep
                                    salaryInput = nextVal.toString()
                                    if (selectedOffer.salary > 0L) {
                                        val pct = (((nextVal.toDouble() - selectedOffer.salary) / selectedOffer.salary) * 100.0)
                                        salaryAdjPct = pct.toFloat().coerceIn(-20f, 40f)
                                    }
                                }
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "요청 금액: ${GameCatalog.formatNumber(requestedSalary)}원 / 년 (총액 ${GameCatalog.formatNumber(requestedSalary * contractYears)}원)",
                            fontSize = 11.sp,
                            color = AccentLime,
                            fontFamily = JetBrainsMonoFamily
                        )

                        Spacer(Modifier.height(10.dp))
                        Text("성과급(인센티브) 조항 선택", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                Triple("low", "낮음 (+6%)", "incentive_low"),
                                Triple("std", "표준", "incentive_std"),
                                Triple("high", "고액 (-8%/보너스+15%)", "incentive_high")
                            ).forEach { (key, label, tag) ->
                                SecondaryDarkButton(
                                    text = label,
                                    active = incentiveTier == key,
                                    modifier = Modifier.weight(1f).testTag(tag),
                                    onClick = { incentiveTier = key }
                                )
                            }
                        }
                    }

                    // 3. v11 Detailed Clauses with Difficulty %
                    SectionBox {
                        Text("📑 선수 추가 세부 옵션 조항", fontSize = 12.5.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "하단 [옵션 포함 제안하기]로 구단 승인 여부를 먼저 확인하세요.",
                            fontSize = 10.5.sp,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        GameCatalog.DETAILED_CONTRACT_CLAUSES.forEach { clause ->
                            val checked = clause.label in selectedClauses
                            DetailedClauseRow(
                                label = clause.label,
                                subtitle = "구단 승인 난이도 +${clause.difficultyPct}%",
                                checked = checked,
                                onToggle = {
                                    selectedClauses = if (checked) selectedClauses - clause.label else selectedClauses + clause.label
                                }
                            )
                        }
                        HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))
                        DetailedClauseRow(
                            label = "[에이전트 협상] 샐러리캡 한도 & 계약금 +15% 상향",
                            subtitle = "구단 옵션 수용률 +10% 보정",
                            checked = agentExtraOpt,
                            color = AccentGold,
                            onToggle = { agentExtraOpt = !agentExtraOpt }
                        )
                    }

                    // 4. Club Counter-Offer Feedback Card
                    if (lastClauseProposal != null) {
                        val isAccepted = lastClauseProposal.fullyAccepted
                        val topCol = if (isAccepted) Color(0xFF133326) else Color(0xFF332610)
                        val botCol = if (isAccepted) Color(0xFF081812) else Color(0xFF181207)
                        val borderCol = if (isAccepted) Color(0xFF10B981) else AccentGold
                        val titleText = if (isAccepted) {
                            "🎉 ${selectedOffer.team} 프런트 전면 수용! (수용률 ${lastClauseProposal.acceptProbPct}%)"
                        } else {
                            "⚠️ 구단 일부 거부 및 자동 조율 역제안 (수용률 ${lastClauseProposal.acceptProbPct}%)"
                        }
                        Surface3D(
                            cornerRadius = 12.dp,
                            topColor = topCol,
                            bottomColor = botCol,
                            borderColor = borderCol,
                            lipDepth = 3.dp,
                            elevation = 5.dp,
                            glowColor = borderCol,
                            modifier = Modifier.fillMaxWidth().testTag("clause_proposal_result")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(titleText, fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = borderCol)
                                Spacer(Modifier.height(4.dp))
                                Text(lastClauseProposal.message, fontSize = 11.5.sp, color = Color(0xFFE5E7EB), lineHeight = 17.sp)
                            }
                        }
                    }
                }

                // Dedicated Sticky Footer (never obscured by bottom navigation or keyboard)
                HorizontalDivider(color = BorderColor)
                Surface3D(
                    cornerRadius = 0.dp,
                    topColor = Color(0xFF131926),
                    bottomColor = Color(0xFF090C13),
                    borderColor = BorderColor,
                    lipDepth = 0.dp,
                    elevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val res = onProposeClauses(selectedOffer, selectedClauses.toList(), agentExtraOpt)
                                if (res != null) {
                                    selectedClauses = res.acceptedClauses.toSet()
                                    salaryInput = res.counterSalary.toString()
                                }
                            },
                            enabled = isTransferOpen,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("negotiate_propose_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF172033),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "📋 옵션 제안하기",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        PrimaryLimeButton(
                            text = if (isTransferOpen) "✅ ${contractYears}년 계약 수락" else "🔒 기간 외 잠금",
                            enabled = isTransferOpen,
                            modifier = Modifier.weight(1.25f).testTag("negotiate_submit_button"),
                            onClick = {
                                onNegotiateOffer(
                                    selectedOffer,
                                    contractYears,
                                    requestedSalary,
                                    selectedClauses.toList(),
                                    agentExtraOpt,
                                    incentiveTier
                                )
                            }
                        )
                    }
                }
            }
        }
    }

@Composable
private fun DetailedClauseRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    color: Color = Color.White,
    onToggle: () -> Unit
) {
    Surface3D(
        cornerRadius = 9.dp,
        topColor = if (checked) Color(0xFF1E2914) else Color(0xFF141A27),
        bottomColor = if (checked) Color(0xFF0F150A) else Color(0xFF0A0D15),
        borderColor = if (checked) AccentLime.copy(alpha = 0.7f) else Color(0xFF232C40),
        lipDepth = 2.dp,
        elevation = if (checked) 4.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        onClick = onToggle
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = color)
                Text(subtitle, fontSize = 10.sp, color = TextSecondary)
            }
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = AccentLime, checkmarkColor = BgMain)
            )
        }
    }
}
