package com.hkemtrentainment.cinthiasquestr.ui.gameboard.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hkemtrentainment.cinthiasquestr.data.ObjectiveType
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaAnimatedPortrait
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaState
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
 * HUD Superior fiel a Royal Match (3 bloques grandes, redondeados y simétricos):
 * - Izquierda: Tarjeta crema "Objetivo" con pestaña superior azul brillante y contadores grandes.
 * - Centro: Retrato animado de Cinthia dentro de un arco dorado estilo Rey Robert.
 * - Derecha: Tarjeta crema "Movs" con pestaña azul y número gigante (pulsa en rojo cuando <= 5).
 */
@Composable
fun GameTopBar(
    score: Int,
    targetScore: Int,
    movesLeft: Int,
    level: Int,
    coins: Int,
    winStreak: Int = 0,
    cinthiaState: CinthiaState = CinthiaState.IDLE,
    objectives: List<LevelObjectiveProgress> = emptyList(),
    onPauseClick: () -> Unit = {}
) {
    val animatedScore by animateIntAsState(score, label = "score")
    val maxScore = (targetScore * 1.9f).coerceAtLeast(1f)
    val progress by animateFloatAsState((score / maxScore).coerceIn(0f, 1f), label = "scoreProgress")

    val isLowMoves = movesLeft in 1..5
    val pulseTransition = rememberInfiniteTransition(label = "lowMovesPulse")
    val movesScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isLowMoves) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "movesScale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
            .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F66E5), Color(0xFF1348B5), RoyalBlueDeep)
                )
            )
            .border(
                width = 3.dp,
                brush = Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGoldDeep)),
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. TARJETA "OBJETIVO" (idéntica en forma y peso a Target de Royal Match)
            RoyalHudCard(
                headerTitle = "Objetivo",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (objectives.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        objectives.take(3).forEach { obj ->
                            RoyalObjectiveItem(obj = obj)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$animatedScore",
                            color = RoyalCreamInk,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "/ $targetScore",
                            color = RoyalBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // 2. ARCO CENTRAL CON CINTHIA (equivalente al Rey Robert de Royal Match)
            Box(
                modifier = Modifier
                    .width(108.dp)
                    .fillMaxHeight()
                    .shadow(8.dp, RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                    .clip(RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF4292FF), Color(0xFF1951BA), Color(0xFF0B2A6B))
                        )
                    )
                    .border(
                        width = 3.5.dp,
                        brush = Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGold, RoyalGoldDeep)),
                        shape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Resplandor radial suave detrás de Cinthia
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF7EC8FF).copy(alpha = 0.55f), Color.Transparent),
                                radius = 140f
                            )
                        )
                )
                CinthiaAnimatedPortrait(
                    state = cinthiaState,
                    gameplayFraming = true,
                    warmRimGlow = true,
                    contentDescription = "Cinthia",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 4.dp, start = 2.dp, end = 2.dp)
                )
            }

            // 3. TARJETA "MOVS" (idéntica en forma y peso a Moves de Royal Match)
            RoyalHudCard(
                headerTitle = "Movs",
                headerColorTop = if (isLowMoves) Color(0xFFFF7043) else Color(0xFF2D82FF),
                headerColorBottom = if (isLowMoves) RoyalCrimson else Color(0xFF1049B8),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$movesLeft",
                        style = TextStyle(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isLowMoves) RoyalCrimson else RoyalBlueMidnight,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.scale(movesScale)
                    )
                }
            }
        }

        // Franja fina dorada de progreso hacia 3 estrellas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .padding(horizontal = 6.dp)
                .clip(CircleShape)
                .background(RoyalBlueMidnight.copy(alpha = 0.75f))
                .border(1.2.dp, RoyalGold.copy(alpha = 0.75f), CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceAtLeast(0.03f))
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(listOf(RoyalGoldDeep, RoyalGoldBright, Color(0xFFFFF59D)))
                    )
            )
        }
    }
}

@Composable
private fun RoyalHudCard(
    headerTitle: String,
    modifier: Modifier = Modifier,
    headerColorTop: Color = Color(0xFF2D82FF),
    headerColorBottom: Color = Color(0xFF1049B8),
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(RoyalCream, Color(0xFFF3E2B8)))
            )
            .border(
                width = 3.dp,
                brush = Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGold, RoyalGoldDeep)),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        // Pestaña superior azul brillante redondeada
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(
                    Brush.verticalGradient(listOf(headerColorTop, headerColorBottom))
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = headerTitle,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.3.sp
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
private fun RoyalObjectiveItem(obj: LevelObjectiveProgress) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .padding(bottom = 4.dp, end = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            when (obj.type) {
                ObjectiveType.GEM -> {
                    obj.pieceType?.drawableResId?.let { res ->
                        Image(
                            painter = painterResource(id = res),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                ObjectiveType.GRASS -> {
                    Canvas(modifier = Modifier.size(34.dp)) {
                        drawRoundRect(
                            color = Color(0xFF3FA34D),
                            topLeft = Offset(1f, 1f),
                            size = Size(size.width - 2f, size.height - 2f),
                            cornerRadius = CornerRadius(9f, 9f)
                        )
                        drawRoundRect(
                            color = Color(0xFF8BE28B),
                            topLeft = Offset(5f, 5f),
                            size = Size(size.width - 10f, size.height * 0.35f),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = Color(0xFF1B5E20),
                            topLeft = Offset(1f, 1f),
                            size = Size(size.width - 2f, size.height - 2f),
                            cornerRadius = CornerRadius(9f, 9f),
                            style = Stroke(width = 3f)
                        )
                    }
                }
                ObjectiveType.BOX -> {
                    Canvas(modifier = Modifier.size(34.dp)) {
                        drawRoundRect(
                            color = Color(0xFFC68642),
                            topLeft = Offset(1f, 1f),
                            size = Size(size.width - 2f, size.height - 2f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRoundRect(
                            color = Color(0xFFE0A96D),
                            topLeft = Offset(5f, 5f),
                            size = Size(size.width - 10f, size.height - 10f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawLine(
                            color = Color(0xFF6B3F1A),
                            start = Offset(4f, 4f),
                            end = Offset(size.width - 4f, size.height - 4f),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = Color(0xFF6B3F1A),
                            start = Offset(size.width - 4f, 4f),
                            end = Offset(4f, size.height - 4f),
                            strokeWidth = 3f
                        )
                        drawRoundRect(
                            color = Color(0xFF4E2A0C),
                            topLeft = Offset(1f, 1f),
                            size = Size(size.width - 2f, size.height - 2f),
                            cornerRadius = CornerRadius(8f, 8f),
                            style = Stroke(width = 3f)
                        )
                    }
                }
            }
        }

        if (obj.remaining <= 0) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(RoyalEmerald)
                    .border(1.8.dp, Color.White, CircleShape),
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
            Box(
                modifier = Modifier
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(RoyalBlueDeep)
                    .border(1.5.dp, Color.White, CircleShape)
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${obj.remaining}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 13.sp
                )
            }
        }
    }
}
