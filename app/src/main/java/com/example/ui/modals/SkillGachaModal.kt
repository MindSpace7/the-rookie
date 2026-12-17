package com.example.ui.modals

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.OwnedSkill
import com.example.ui.components.FullScreenModalOverlay
import com.example.ui.components.GradeBadge
import com.example.ui.components.HudActionIcon3D
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SkillCardArtCanvas
import com.example.ui.components.SkillCardTooltipDialog
import com.example.ui.components.SkillTriggerBadge
import com.example.ui.components.Surface3D
import com.example.ui.components.getSkillStatPillText
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SkillGachaModal(
    money: Long,
    drawnCards: List<OwnedSkill>,
    onDraw: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var inspectedCard by remember { mutableStateOf<OwnedSkill?>(null) }
    val gachaInf = rememberInfiniteTransition(label = "gacha_stage_glow")
    val glowPulse by gachaInf.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(animation = tween(3600, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "gacha_pulse"
    )
    inspectedCard?.let { card ->
        SkillCardTooltipDialog(
            skill = card,
            isActivatedNow = false,
            onDismiss = { inspectedCard = null }
        )
    }
    FullScreenModalOverlay(backgroundColor = Color(0xF5050608)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PREMIUM SKILL SCOUT", fontSize = 10.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            HudActionIcon3D(kind = "diamond", tint = AccentGold, size = 16.dp)
                            Text("프리미엄 스킬카드 스카우트", fontSize = 15.5.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                    SecondaryDarkButton(
                        text = "닫기",
                        modifier = Modifier.testTag("gacha_modal_close"),
                        onClick = onDismiss
                    )
                }

                Spacer(Modifier.height(4.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(4.dp))

                Surface3D(
                    cornerRadius = 9.dp,
                    topColor = Color(0xFF1F2636),
                    bottomColor = Color(0xFF10141E),
                    borderColor = AccentGold.copy(alpha = 0.55f),
                    lipColor = Color(0xFF05070B),
                    lipDepth = 2.dp,
                    elevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HudActionIcon3D(kind = "coin", tint = AccentGold, size = 13.dp)
                            Text(
                                text = "보유 자금: ${GameCatalog.formatNumber(money)}원",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentGold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Text(
                            text = "1회 10,000 / 10회 95,000",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Surface3D(
                    cornerRadius = 13.dp,
                    topColor = Color(0xFF121928),
                    bottomColor = Color(0xFF070A11),
                    borderColor = Color(0xFF283752),
                    lipColor = Color(0xFF04060A),
                    lipDepth = 4.dp,
                    elevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width * (0.5f + 0.14f * cos(glowPulse))
                            val cy = size.height * (0.35f + 0.08f * sin(glowPulse))
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x28FACC15), Color(0x1438BDF8), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = size.width * 0.65f
                                ),
                                radius = size.width * 0.65f,
                                center = Offset(cx, cy)
                            )
                        }
                        AnimatedContent(
                            targetState = drawnCards,
                            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith fadeOut() },
                            label = "gacha_draw_anim"
                        ) { cards ->
                            if (cards.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    HudActionIcon3D(kind = "diamond", tint = AccentGold, size = 40.dp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "아래 버튼을 눌러 신규 스킬카드를 스카우트하세요!",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "브론즈 55% · 실버 26% · 골드 12.5% · 플래티넘 5% · 레전드 1.5%\n컴프야 V26 기반 스킬카드가 미장착 보관함에 저장됩니다.",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        lineHeight = 16.sp
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    item {
                                        Text(
                                            text = "총 ${cards.size}장 스카우트 완료 · 카드 터치 시 상세 효과 확인",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AccentLime
                                        )
                                    }
                                    items(cards.chunked(2)) { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            pair.forEach { card ->
                                                val displayGrade = GameCatalog.normalizeSkillGrade(card.grade)
                                                val cat = GameCatalog.resolveSkillTriggerCategory(card)
                                                val glowCol = when (displayGrade) {
                                                    "레전드" -> GradeSS
                                                    "플래티넘" -> GradeS
                                                    "골드" -> Color(0xFFF59E0B)
                                                    "실버" -> Color(0xFF94A3B8)
                                                    else -> BorderColor
                                                }
                                                val isHigh = displayGrade == "레전드" || displayGrade == "플래티넘"
                                                Surface3D(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize(),
                                                    cornerRadius = 9.dp,
                                                    topColor = if (isHigh) Color(0xFF282214) else Color(0xFF1D2230),
                                                    bottomColor = if (isHigh) Color(0xFF141108) else Color(0xFF0E121B),
                                                    borderColor = glowCol,
                                                    lipColor = Color(0xFF05070B),
                                                    lipDepth = if (isHigh) 3.dp else 2.dp,
                                                    elevation = if (isHigh) 6.dp else 3.dp,
                                                    glowColor = if (isHigh || displayGrade == "골드") glowCol else null,
                                                    metallicStitch = isHigh,
                                                    perspectiveTiltX = if (isHigh) -2.2f else 0f,
                                                    onClick = { inspectedCard = card }
                                                ) {
                                                    Column(modifier = Modifier.padding(4.dp)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(38.dp)
                                                                .clip(RoundedCornerShape(6.dp))
                                                        ) {
                                                            SkillCardArtCanvas(
                                                                grade = displayGrade,
                                                                iconType = card.icon,
                                                                motif = cat.motif
                                                            )
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopStart)
                                                                    .padding(2.dp)
                                                            ) {
                                                                GradeBadge(displayGrade)
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopEnd)
                                                                    .padding(2.dp)
                                                            ) {
                                                                SkillTriggerBadge(
                                                                    triggerLabel = cat.label,
                                                                    motif = cat.motif,
                                                                    compact = true
                                                                )
                                                            }
                                                            Surface3D(
                                                                cornerRadius = 4.dp,
                                                                topColor = Color(0xFF151C26),
                                                                bottomColor = Color(0xFF090C11),
                                                                borderColor = AccentLime.copy(alpha = 0.55f),
                                                                lipDepth = 1.dp,
                                                                elevation = 2.dp,
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .padding(2.dp)
                                                            ) {
                                                                Text(
                                                                    text = getSkillStatPillText(card),
                                                                    fontSize = 8.5.sp,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    color = AccentLime,
                                                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                                )
                                                            }
                                                        }
                                                        Spacer(Modifier.height(3.dp))
                                                        Text(
                                                            text = card.name,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color.White,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = card.condition,
                                                            fontSize = 9.sp,
                                                            color = TextSecondary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SecondaryDarkButton(
                        text = "1장 뽑기 (10,000)",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gacha_pull_1_button"),
                        onClick = { onDraw(1) }
                    )
                    PrimaryLimeButton(
                        text = "이어서 10장 뽑기 (95,000)",
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("gacha_pull_10_button"),
                        onClick = { onDraw(10) }
                    )
            }
        }
    }
}
