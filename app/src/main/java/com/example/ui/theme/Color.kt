package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// v1.0 Dark Lime Neon Palette
val BgMain = Color(0xFF0A0B0E)
val BgCard = Color(0xFF15171E)
val BgCardHover = Color(0xFF1E212B)
val BgSub = Color(0xFF101217)
val BgTrack = Color(0xFF222632)
val BorderColor = Color(0xFF242834)

val AccentLime = Color(0xFFB4F51E)
val AccentLimeDim = Color(0x26B4F51E)
val AccentCyan = Color(0xFF00D2FF)
val AccentGold = Color(0xFFFFC107)
val AccentRed = Color(0xFFFF4D4F)
val AccentPurple = Color(0xFFA855F7)

val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFF8E95A5)
val TextMuted = Color(0xFF525866)

val GradeC = Color(0xFF9CA3AF)
val GradeB = Color(0xFF34D399)
val GradeA = Color(0xFF38BDF8)
val GradeS = Color(0xFFC084FC)
val GradeSS = Color(0xFFFBBF24)

data class StatGradeBadge(
    val grade: String,
    val color: Color,
    val bgColor: Color
)

fun getSubdividedStatGrade(value: Int): StatGradeBadge {
    val v = value.coerceIn(0, 100)
    return when {
        v >= 97 -> StatGradeBadge("SS", Color(0xFFF472B6), Color(0x33EC4899))
        v >= 93 -> StatGradeBadge("S+", Color(0xFFFB7185), Color(0x30F43F5E))
        v >= 89 -> StatGradeBadge("S", Color(0xFFFBBF24), Color(0x30F59E0B))
        v >= 85 -> StatGradeBadge("S-", Color(0xFFFB923C), Color(0x2EF97316))
        v >= 80 -> StatGradeBadge("A+", Color(0xFFFACC15), Color(0x2CEAB308))
        v >= 75 -> StatGradeBadge("A", Color(0xFFB4F51E), Color(0x28B4F51E))
        v >= 70 -> StatGradeBadge("A-", Color(0xFF4ADE80), Color(0x2622C55E))
        v >= 63 -> StatGradeBadge("B+", Color(0xFF10B981), Color(0x2610B981))
        v >= 56 -> StatGradeBadge("B", Color(0xFF2DD4BF), Color(0x2614B8A6))
        v >= 49 -> StatGradeBadge("B-", Color(0xFF38BDF8), Color(0x260EA5E9))
        v >= 42 -> StatGradeBadge("C+", Color(0xFF60A5FA), Color(0x263B82F6))
        v >= 35 -> StatGradeBadge("C", Color(0xFF818CF8), Color(0x266366F1))
        v >= 28 -> StatGradeBadge("C-", Color(0xFFA78BFA), Color(0x268B5CF6))
        v >= 20 -> StatGradeBadge("D+", Color(0xFF94A3B8), Color(0x2464748B))
        else -> StatGradeBadge("D", Color(0xFF64748B), Color(0x24475569))
    }
}

