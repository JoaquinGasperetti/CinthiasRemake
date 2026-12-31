package com.hkemtrentainment.cinthiasquestr.ui.gameboard.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hkemtrentainment.cinthiasquestr.data.ObjectiveType
import com.hkemtrentainment.cinthiasquestr.ui.components.GoldCoinIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalStarIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.StreakFlameIcon
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.LevelObjectiveProgress
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalBlue
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalBlueBright
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalBlueDeep
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalBlueMidnight
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalCream
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalCreamInk
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalCrimson
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalEmerald
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalGold
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalGoldBright
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalGoldDeep

/**
 * HUD Superior estilo Royal Match:
 * - Panel izquierdo: Tarjeta crema "Objetivo" con fichas/obstáculos restantes y check verde al completar.
 * - Centro-derecha: Escudo de Movimientos en relieve (pulsa en rojo cuando quedan <= 5).
 * - Derecha: Botón circular dorado de Ajustes/Pausa.
 * - Franja inferior compacta: Barra de estrellas doradas + nivel/monedas/racha.
 */
@Composable
fun GameTopBar(
    score: Int,
    targetScore: Int,
    movesLeft: Int,
    level: Int,
    coins: Int,
    winStreak: Int = 0,
    objectives: List<LevelObjectiveProgress> = emptyList(),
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

    val isLowMoves = movesLeft in 1..5
    val pulseTransition = rememberInfiniteTransition(label = "lowMovesPulse")
    val movesScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isLowMoves) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "movesScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(RoyalBlueBright, RoyalBlue, RoyalBlueDeep)
                )
            )
            .border(
                width = 2.5.dp,
                brush = Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGoldDeep)),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Fila principal HUD: Objetivo | Movimientos | Ajustes
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Tarjeta Crema "Objetivo" (estilo Royal Match Target Card)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                color = RoyalCream,
                border = BorderStroke(2.5.dp, RoyalGold),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (objectives.isNotEmpty()) "OBJETIVO" else "PUNTOS · NV.$level",
                        color = RoyalBlueDeep,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )
                    if (objectives.isNotEmpty()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            objectives.take(3).forEach { obj ->
                                ObjectiveChip(obj = obj)
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$animatedScore",
                                color = RoyalCreamInk,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "/ $targetScore",
                                color = RoyalBlue,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // 2. Escudo de Movimientos (estilo Royal Match Moves Badge)
            Box(
                modifier = Modifier
                    .scale(movesScale)
                    .widthIn(min = 68.dp)
                    .height(64.dp)
                    .shadow(5.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            if (isLowMoves) listOf(Color(0xFFFF7043), RoyalCrimson, Color(0xFF9E1B1B))
                            else listOf(Color(0xFF2878F0), RoyalBlueDeep, RoyalBlueMidnight)
                        )
                    )
                    .border(2.5.dp, RoyalGoldBright, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MOVS",
                        color = if (isLowMoves) Color.White else RoyalGoldBright,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "$movesLeft",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp
                    )
                }
            }

            // 3. Botón Circular de Pausa / Ajustes
            IconButton(
                onClick = onPauseClick,
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGold, RoyalGoldDeep))
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Pausar partida",
                    tint = RoyalCreamInk,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Franja secundaria: Nivel + Monedas + Racha + Barra de 3 Estrellas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Nv. $level",
                color = RoyalGoldBright,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            GoldCoinIcon(size = 14.dp)
            Text(
                text = "$coins",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            if (winStreak > 0) {
                StreakFlameIcon(size = 14.dp)
                Text(
                    text = "x$winStreak",
                    color = Color(0xFFFFD180),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Barra de progreso hacia 3 estrellas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(RoyalBlueMidnight)
                    .border(1.dp, RoyalGold.copy(alpha = 0.65f), CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(RoyalGoldDeep, RoyalGoldBright, Color(0xFFFFF59D)))
                        )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { index ->
                    RoyalStarIcon(filled = index < stars, size = 15.dp)
                }
            }
        }
    }
}

@Composable
private fun ObjectiveChip(obj: LevelObjectiveProgress) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when (obj.type) {
            ObjectiveType.GEM -> {
                val res = obj.pieceType?.drawableResId
                if (res != null) {
                    Image(
                        painter = painterResource(id = res),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            ObjectiveType.GRASS -> {
                Canvas(modifier = Modifier.size(26.dp)) {
                    drawRoundRect(
                        color = Color(0xFF43A047),
                        topLeft = Offset(1f, 1f),
                        size = Size(size.width - 2f, size.height - 2f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFFA5D6A7),
                        topLeft = Offset(4f, 4f),
                        size = Size(size.width - 8f, size.height * 0.4f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFF1B5E20),
                        topLeft = Offset(1f, 1f),
                        size = Size(size.width - 2f, size.height - 2f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
            ObjectiveType.BOX -> {
                Canvas(modifier = Modifier.size(26.dp)) {
                    drawRoundRect(
                        color = Color(0xFFA1662F),
                        topLeft = Offset(1f, 1f),
                        size = Size(size.width - 2f, size.height - 2f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                    drawLine(
                        color = Color(0xFF5D3A1A),
                        start = Offset(3f, 3f),
                        end = Offset(size.width - 3f, size.height - 3f),
                        strokeWidth = 2.5f
                    )
                    drawLine(
                        color = Color(0xFF5D3A1A),
                        start = Offset(size.width - 3f, 3f),
                        end = Offset(3f, size.height - 3f),
                        strokeWidth = 2.5f
                    )
                    drawRoundRect(
                        color = Color(0xFF4E2A0C),
                        topLeft = Offset(1f, 1f),
                        size = Size(size.width - 2f, size.height - 2f),
                        cornerRadius = CornerRadius(5f, 5f),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
        }

        if (obj.remaining <= 0) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(RoyalEmerald),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completado",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else {
            Text(
                text = "${obj.remaining}",
                color = RoyalCreamInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
