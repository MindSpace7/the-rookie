package com.example.ui.modals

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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ContractOffer
import com.example.data.GameCatalog
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SectionBox
import com.example.ui.theme.*
import kotlin.math.max

@Composable
fun CareerNegotiationModal(
    mode: String,
    offers: List<ContractOffer>,
    onNegotiateOffer: (
        offer: ContractOffer,
        contractYears: Int,
        requestedSalary: Long,
        selectedClauses: List<String>,
        agentExtraOption: Boolean
    ) -> Unit,
    onRejectOffer: (ContractOffer) -> Unit
) {
    if (offers.isEmpty()) return
    val isDraft = mode == "DRAFT"
    val title = if (isDraft) "KBO 신인 드래프트 & 해외 직행 오퍼" else "스토브리그 FA & 해외 리그 이적 협상"
    val sub = if (isDraft) {
        "고교 3년 활약을 바탕으로 프로 구단들의 지명 및 영입 제안이 도착했습니다. 구단과 조건을 직접 협상하세요."
    } else {
        "다년 계약 기간, 희망 연봉, 특별 조항을 선택해 구단 단장과 계약을 조율하세요."
    }

    var selectedOfferId by remember(offers) { mutableStateOf(offers.first().id) }
    val selectedOffer = offers.find { it.id == selectedOfferId } ?: offers.first()

    var contractYears by remember(selectedOffer.id, mode) { mutableIntStateOf(if (isDraft) 3 else 4) }
    var salaryInput by remember(selectedOffer.id) { mutableStateOf(selectedOffer.salary.toString()) }
    var selectedClauses by remember(selectedOffer.id) {
        mutableStateOf(
            setOf(GameCatalog.CONTRACT_CLAUSE_OPTIONS.first(), GameCatalog.CONTRACT_CLAUSE_OPTIONS[2])
        )
    }
    var agentExtraOpt by remember(selectedOffer.id) { mutableStateOf(false) }

    val requestedSalary = salaryInput.toLongOrNull()?.coerceAtLeast(0L) ?: selectedOffer.salary
    val salaryStep = max(1_000_000L, selectedOffer.salary / 10L)

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xEB050608)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(16.dp)
            ) {
                Text("CAREER NEGOTIATION", fontSize = 11.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text(sub, fontSize = 12.sp, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "※ 이적 및 계약 체결 시 선수 고유 능력치는 변동 없이 그대로 유지됩니다.",
                    fontSize = 11.sp,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(10.dp))

                // 1. Selectable Club Offer Cards with 3D Emblem Badges
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(offers, key = { it.id }) { off ->
                        val isSelected = off.id == selectedOffer.id
                        Surface(
                            modifier = Modifier
                                .width(196.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedOfferId = off.id },
                            color = if (isSelected) Color(0xFF1A2212) else BgCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) AccentLime else BorderColor)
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

                Spacer(Modifier.height(12.dp))

                // 2. Interactive Negotiation Controls
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionBox(borderColor = AccentLime) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClubLogoBadge(teamName = selectedOffer.team, size = 38.dp)
                            Column {
                                Text(selectedOffer.team, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Text("${selectedOffer.round} · 기본 제시 연봉 ${GameCatalog.formatNumber(selectedOffer.salary)}원", fontSize = 11.sp, color = TextSecondary)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text("계약 기간 (Contract Years)", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1, 3, 4, 6).forEach { yrs ->
                                SecondaryDarkButton(
                                    text = "${yrs}년",
                                    active = contractYears == yrs,
                                    modifier = Modifier.weight(1f).testTag("contract_year_$yrs"),
                                    onClick = { contractYears = yrs }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text("희망 연봉 조율 (샐러리캡 초과 시 단장 거절 가능)", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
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
                                }
                            )
                            OutlinedTextField(
                                value = salaryInput,
                                onValueChange = { raw ->
                                    if (raw.all { it.isDigit() } && raw.length <= 12) {
                                        salaryInput = raw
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
                                    salaryInput = (requestedSalary + salaryStep).toString()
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
                    }

                    SectionBox {
                        Text("세부 계약 옵션 조항", fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        GameCatalog.CONTRACT_CLAUSE_OPTIONS.forEach { clause ->
                            val checked = clause in selectedClauses
                            ClauseCheckRow(clause, checked) {
                                selectedClauses = if (checked) selectedClauses - clause else selectedClauses + clause
                            }
                        }
                        HorizontalDivider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))
                        ClauseCheckRow(
                            label = "[에이전트 협상] 샐러리캡 한도 & 계약금 +15% 상향",
                            checked = agentExtraOpt,
                            color = AccentGold
                        ) {
                            agentExtraOpt = !agentExtraOpt
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onRejectOffer(selectedOffer) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("negotiate_reject_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AccentRed),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFF281216),
                            contentColor = AccentRed
                        )
                    ) {
                        Text("❌ 오퍼 거절", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    PrimaryLimeButton(
                        text = "✅ ${contractYears}년 계약 수락",
                        modifier = Modifier.weight(1.35f).testTag("negotiate_submit_button"),
                        onClick = {
                            onNegotiateOffer(
                                selectedOffer,
                                contractYears,
                                requestedSalary,
                                selectedClauses.toList(),
                                agentExtraOpt
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClauseCheckRow(
    label: String,
    checked: Boolean,
    color: Color = Color.White,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = AccentLime, checkmarkColor = BgMain)
        )
        Text(label, fontSize = 12.sp, color = color)
    }
}
