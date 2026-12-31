package com.hkemtrentainment.cinthiasquestr.ui.gameboard.components

import com.hkemtrentainment.cinthiasquestr.R

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.hkemtrentainment.cinthiasquestr.ads.RewardedAdActionButton
import com.hkemtrentainment.cinthiasquestr.ui.components.ArcadeButtonStyle
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalDialogChrome
import com.hkemtrentainment.cinthiasquestr.ui.components.ChunkyArcadeButton
import com.hkemtrentainment.cinthiasquestr.ui.components.ForgedIronPanel
import com.hkemtrentainment.cinthiasquestr.ui.components.GoldCoinIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.MedievalPalette
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalParchmentCard
import com.hkemtrentainment.cinthiasquestr.ui.components.StreakFlameIcon
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaAnimatedPortrait
import com.hkemtrentainment.cinthiasquestr.data.ObjectiveType
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaState
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.LevelObjectiveProgress
import com.hkemtrentainment.cinthiasquestr.ui.theme.CinthiasQuestTheme

@Composable
fun OutOfMovesDialog(
    score: Int = 1400,
    targetScore: Int = 1600,
    coins: Int = 100,
    winStreak: Int = 0,
    objectives: List<LevelObjectiveProgress> = emptyList(),
    continueCoinCost: Int = 80,
    onWatchAdClick: () -> Unit,
    onContinueWithCoinsClick: () -> Unit = {},
    onRetryClick: () -> Unit = {},
    onQuitClick: () -> Unit
) {
    val totalObjTarget = objectives.sumOf { it.targetCount }
    val totalObjDone = objectives.sumOf { it.currentCount.coerceAtMost(it.targetCount) }
    val totalObjMissing = objectives.sumOf { it.remaining }
    val percentReached = if (totalObjTarget > 0) {
        ((totalObjDone * 100) / totalObjTarget).coerceIn(0, 99)
    } else if (targetScore > 0) {
        ((score * 100) / targetScore).coerceIn(0, 99)
    } else 0
    val missingSummaryText = if (objectives.isNotEmpty()) {
        val pending = objectives.filter { !it.isCompleted }.joinToString(" · ") { obj ->
            val label = when (obj.type) {
                ObjectiveType.BOX -> "cajas"
                ObjectiveType.GRASS -> "césped"
                ObjectiveType.GEM -> when (obj.pieceType) {
                    com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType.RED -> "rojas"
                    com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType.BLUE -> "azules"
                    com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType.GREEN -> "verdes"
                    com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType.YELLOW -> "amarillas"
                    com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType.PURPLE -> "violetas"
                    com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType.MAGENTA -> "rosas"
                    null -> "gemas"
                }
            }
            "${obj.remaining} $label"
        }
        if (pending.isNotEmpty()) "Faltan: $pending" else "Solo falta $totalObjMissing para ganar"
    } else {
        "Solo faltan ${maxOf(0, targetScore - score)} pts para ganar el nivel"
    }
    val animatedProgress by animateFloatAsState(
        targetValue = (percentReached / 100f).coerceIn(0.06f, 0.99f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "nearMissProgress"
    )
    val canAffordContinue = coins >= continueCoinCost

    Dialog(
        onDismissRequest = { /* Bloqueado para evitar cierres accidentales */ },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        RoyalDialogChrome(
            title = if (percentReached >= 75) "¡A UN PASO!" else "¡SIN MOVIMIENTOS!",
            subtitle = "Saldo disponible: $coins Monedas de Oro",
            iconRes = R.drawable.ic_royal_hourglass,
            headerTopColor = Color(0xFFFF6B6B),
            headerMidColor = Color(0xFFD62B2B),
            headerBottomColor = Color(0xFF8C1414),
            onDismiss = onQuitClick
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Panel Near-Miss con Retrato Animado de Cinthia (SAD) y Barra de Progreso
                ForgedIronPanel(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    trimColor = MedievalPalette.BrassFrame,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color(0xFF0D2E73),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, Color(0xFFEF5350)),
                                modifier = Modifier.size(78.dp)
                            ) {
                                CinthiaAnimatedPortrait(
                                    state = CinthiaState.SAD,
                                    warmRimGlow = true,
                                    contentDescription = "Cinthia Triste",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Completaste el $percentReached% del objetivo",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = missingSummaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedievalPalette.GoldBright
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(11.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF120C0F))
                                .border(1.dp, MedievalPalette.BrassFrame, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedProgress)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFFFFCA28), Color(0xFFFF5722))
                                        )
                                    )
                            )
                        }
                    }
                }

                // Aversión a la Pérdida (Loss Aversion): Alerta de Racha en Riesgo con Cinthia Preocupada (WORRIED)
                if (winStreak > 0) {
                    val lostRelics = winStreak.coerceIn(1, 3)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF1A2B5C),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, Color(0xFFFF7043))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CinthiaAnimatedPortrait(
                                state = CinthiaState.WORRIED,
                                contentDescription = "Cinthia Preocupada",
                                modifier = Modifier.size(34.dp)
                            )
                            StreakFlameIcon(size = 20.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "¡RACHA x$winStreak EN PELIGRO!",
                                    color = MedievalPalette.GoldBright,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Si te rindes perderás tus +$lostRelics Reliquias Iniciales gratis.",
                                    color = Color(0xFFFFCCBC),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // CTA 1: Anuncio bonificado claramente etiquetado y separado del estilo del juego
                RewardedAdActionButton(
                    rewardText = "Ver anuncio · +5 movimientos gratis",
                    subtitle = "Publicidad externa opcional para continuar esta partida",
                    onClick = onWatchAdClick
                )

                // CTA 2: Seguir con Monedas de Oro
                ChunkyArcadeButton(
                    onClick = onContinueWithCoinsClick,
                    enabled = canAffordContinue,
                    style = ArcadeButtonStyle.ROYAL_GOLD,
                    cornerRadius = 16.dp,
                    lipHeight = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GoldCoinIcon(size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "CONTINUAR (+5 MOVS POR $continueCoinCost ORO)",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }

                // CTA 3: Reintentar Nivel al Instante
                ChunkyArcadeButton(
                    onClick = onRetryClick,
                    style = ArcadeButtonStyle.IRON_SLATE,
                    cornerRadius = 14.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REINTENTAR NIVEL DESDE CERO",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                TextButton(
                    onClick = onQuitClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Volver al Mapa del Reino",
                        color = MedievalPalette.ParchmentTextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OutOfMovesDialogPreview() {
    CinthiasQuestTheme {
        OutOfMovesDialog(
            score = 1480,
            targetScore = 1600,
            coins = 200,
            winStreak = 2,
            onWatchAdClick = {},
            onQuitClick = {}
        )
    }
}
