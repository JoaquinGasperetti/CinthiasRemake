package com.hkemtrentainment.cinthiasquestr.ui.gameboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hkemtrentainment.cinthiasquestr.ui.components.GoldCoinIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.MedievalPalette
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalStarIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.StreakFlameIcon

@Composable
fun GameTopBar(
    score: Int,
    targetScore: Int,
    movesLeft: Int,
    level: Int,
    coins: Int,
    winStreak: Int = 0,
    onPauseClick: () -> Unit
) {
    val animatedScore by animateIntAsState(score, label = "score")
    val maxScore = (targetScore * 1.9f).coerceAtLeast(1f)
    val progress by animateFloatAsState((score / maxScore).coerceIn(0f, 1f), label = "scoreProgress")
    val stars = when {
        score >= (targetScore * 1.9).toInt() -> 3
        score >= (targetScore * 1.45).toInt() -> 2
        score >= targetScore -> 1
        else -> 0
    }
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(MedievalPalette.IronSlate, MedievalPalette.IronDark)))
            .statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Nivel $level", color = MedievalPalette.GoldBright, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    GoldCoinIcon(size = 16.dp)
                    Text("$coins", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (winStreak > 0) {
                        StreakFlameIcon(size = 16.dp)
                        Text("x$winStreak", color = Color(0xFFFFCC80), fontSize = 14.sp)
                    }
                }
                Text("Puntos: $animatedScore / $targetScore", color = Color.White,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Movs.", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("$movesLeft", color = if (movesLeft <= 5) Color(0xFFFF8A80) else Color.White,
                    fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            IconButton(
                onClick = onPauseClick,
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF514B78)).border(2.dp, MedievalPalette.GoldMid, RoundedCornerShape(14.dp))
            ) {
                Icon(Icons.Default.Pause, contentDescription = "Pausar partida", tint = Color.White,
                    modifier = Modifier.size(28.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.weight(1f).height(8.dp).clip(CircleShape).background(MedievalPalette.DungeonAbyss)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF26C6DA), Color(0xFFFFCA28)))))
            }
            repeat(3) { index -> RoyalStarIcon(filled = index < stars, size = 16.dp) }
        }
    }
}
