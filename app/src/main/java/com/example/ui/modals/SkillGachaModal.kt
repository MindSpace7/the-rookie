package com.example.ui.modals

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalog
import com.example.data.OwnedSkill
import com.example.ui.components.GradeBadge
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SkillCardArtCanvas
import com.example.ui.components.getSkillStatPillText
import com.example.ui.theme.*

@Composable
fun SkillGachaModal(
    money: Long,
    drawnCards: List<OwnedSkill>,
    onDraw: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xEB050608)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PREMIUM SKILL SCOUT", fontSize = 11.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                        Text("🎰 프리미엄 스킬카드 스카우트", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    SecondaryDarkButton(
                        text = "닫기",
                        modifier = Modifier.testTag("gacha_modal_close"),
                        onClick = onDismiss
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(10.dp))

                Surface(
                    color = BgCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "보유 자금: 🪙 ${GameCatalog.formatNumber(money)}원",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentGold,
                            fontFamily = JetBrainsMonoFamily
                        )
                        Text(
                            text = "1회 10,000 / 10회 95,000",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    color = Color(0xFF0A0D14),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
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
                                Text("🎰", fontSize = 36.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "아래 버튼을 눌러 신규 스킬카드를 스카우트하세요!",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "C급 80% · B급 10% · A급 7.9% · S급 1.0% · SS급 0.1%\n획득한 카드는 즉시 미장착 보관함에 저장됩니다.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 16.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    Text(
                                        text = "🎉 총 ${cards.size}장 스카우트 완료! (미장착 보관함에 저장됨)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AccentLime
                                    )
                                }
                                items(cards.chunked(2)) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { card ->
                                            val glowCol = when (card.grade) {
                                                "SS" -> GradeSS
                                                "S" -> GradeS
                                                "A" -> GradeA
                                                "B" -> GradeB
                                                else -> BorderColor
                                            }
                                            Surface(
                                                modifier = Modifier.weight(1f),
                                                color = BgCard,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(
                                                    width = if (card.grade == "SS" || card.grade == "S") 1.5.dp else 1.dp,
                                                    color = glowCol
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(6.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(34.dp)
                                                            .clip(RoundedCornerShape(7.dp))
                                                    ) {
                                                        SkillCardArtCanvas(grade = card.grade, iconType = card.icon)
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopStart)
                                                                .padding(3.dp)
                                                        ) {
                                                            GradeBadge(card.grade)
                                                        }
                                                        Surface(
                                                            color = Color(0xD10A0B0E),
                                                            shape = RoundedCornerShape(4.dp),
                                                            modifier = Modifier
                                                                .align(Alignment.BottomEnd)
                                                                .padding(3.dp)
                                                        ) {
                                                            Text(
                                                                text = getSkillStatPillText(card),
                                                                fontSize = 8.5.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = AccentLime,
                                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = card.name,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = card.condition,
                                                        fontSize = 9.5.sp,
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

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryDarkButton(
                        text = "🎲 1장 뽑기 (10,000)",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gacha_pull_1_button"),
                        onClick = { onDraw(1) }
                    )
                    PrimaryLimeButton(
                        text = "🔥 이어서 10장 뽑기 (95,000)",
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("gacha_pull_10_button"),
                        onClick = { onDraw(10) }
                    )
                }
            }
        }
    }
}
