package com.hkemtrentainment.cinthiasquestr.ui.worldmap.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.hkemtrentainment.cinthiasquestr.R
import com.hkemtrentainment.cinthiasquestr.ads.RewardedAdActionButton
import com.hkemtrentainment.cinthiasquestr.data.BoardShape
import com.hkemtrentainment.cinthiasquestr.data.ObjectiveType
import com.hkemtrentainment.cinthiasquestr.data.PlayerRepository
import com.hkemtrentainment.cinthiasquestr.data.WorldRepository
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalStarIcon
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePiecePowerUp
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalBlueDeep
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalCream
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalCreamInk
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalEmerald
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalGold
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalGoldBright
import com.hkemtrentainment.cinthiasquestr.ui.theme.RoyalGoldDeep

/**
 * Popup Pre-Nivel idéntico al de Royal Match:
 * - Cabecera azul arqueada con doble filete dorado y "Nivel X" gigante.
 * - Botón rojo circular "X" sobresaliendo en la esquina superior derecha.
 * - Tarjeta crema interna con Objetivos, Racha y 3 Pre-Level Boosters seleccionables.
 * - Botón verde esmeralda gigante 3D "JUGAR".
 */
@Composable
fun LevelDetailDialog(
    levelNumber: Int,
    starsEarned: Int,
    winStreak: Int = 0,
    hammerCount: Int = 1,
    dynamiteCount: Int = 1,
    shuffleCount: Int = 1,
    blessingAlreadyClaimed: Boolean = false,
    onRequestBlessingAd: () -> Unit = {},
    onPlayClick: (Int) -> Unit,
    onPlayWithBoosters: (Int, Set<GamePiecePowerUp>) -> Unit = { lvl, _ -> onPlayClick(lvl) },
    onDismiss: () -> Unit
) {
    val levelConfig = WorldRepository.getLevelConfig(levelNumber)
    val streakStarterCount = PlayerRepository.computeStreakStarterPowerUpsCount(winStreak)
    var selectedBoosters by remember { mutableStateOf(setOf<GamePiecePowerUp>()) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Cuerpo principal azul con doble borde dorado
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .shadow(16.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1F66E5), Color(0xFF1348B5), RoyalBlueDeep)
                        )
                    )
                    .border(
                        width = 4.dp,
                        brush = Brush.verticalGradient(listOf(RoyalGoldBright, RoyalGold, RoyalGoldDeep)),
                        shape = RoundedCornerShape(30.dp)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cabecera azul arqueada con filete dorado
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF398BFF), Color(0xFF1958CC))
                            )
                        )
                        .border(
                            width = 2.dp,
                            color = RoyalGoldBright,
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Nivel $levelNumber",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(3) { idx ->
                                RoyalStarIcon(
                                    filled = idx < starsEarned,
                                    size = if (idx == 1) 34.dp else 26.dp
                                )
                            }
                        }
                    }
                }

                // Tarjeta crema redondeada interior (exacta Royal Match)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = RoyalCream,
                        border = BorderStroke(3.dp, Color(0xFFE6C98C)),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Fila de Objetivo y Movimientos
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF3E4C2))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "OBJETIVO",
                                        color = RoyalBlueDeep,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        levelConfig.objectives.take(3).forEach { obj ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                when (obj.type) {
                                                    ObjectiveType.GEM -> obj.pieceType?.drawableResId?.let { res ->
                                                        Image(painterResource(res), null, Modifier.size(26.dp))
                                                    }
                                                    ObjectiveType.GRASS -> Canvas(Modifier.size(24.dp)) {
                                                        drawRoundRect(Color(0xFF43A047), cornerRadius = CornerRadius(6f, 6f))
                                                        drawRoundRect(Color(0xFF1B5E20), cornerRadius = CornerRadius(6f, 6f), style = Stroke(2.5f))
                                                    }
                                                    ObjectiveType.BOX -> Canvas(Modifier.size(24.dp)) {
                                                        drawRoundRect(Color(0xFFC68642), cornerRadius = CornerRadius(6f, 6f))
                                                        drawRoundRect(Color(0xFF4E2A0C), cornerRadius = CornerRadius(6f, 6f), style = Stroke(2.5f))
                                                    }
                                                }
                                                Text(
                                                    text = "${obj.targetCount}",
                                                    color = RoyalCreamInk,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(width = 2.dp, height = 34.dp)
                                        .background(Color(0xFFD5B77E))
                                )

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "MOVS",
                                        color = RoyalBlueDeep,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "${levelConfig.moves}",
                                        color = RoyalBlueDeep,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            // Barra de Racha (equivalente a Butler's Gift en Royal Match)
                            if (winStreak > 0) {
                                val fill = (streakStarterCount / 3f).coerceIn(0.15f, 1f)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFE7F0FF))
                                        .border(1.5.dp, Color(0xFF8AB4F8), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Racha x$winStreak",
                                        color = RoyalBlueDeep,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFCBD9F5))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fill)
                                                .height(12.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(listOf(Color(0xFF56E378), RoyalEmerald))
                                                )
                                        )
                                    }
                                    Text(
                                        text = "$streakStarterCount/3",
                                        color = RoyalBlueDeep,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Text(
                                text = "Elegir potenciadores:",
                                color = Color(0xFF1A438A),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )

                            // 3 BIG Chunky Royal Match Pre-Level Boosters (Cohete, TNT, Bola de Luz)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoyalPreLevelBoosterSlot(
                                    label = "Cohete",
                                    drawableRes = R.drawable.line_blaster_blue,
                                    count = hammerCount.coerceAtLeast(0),
                                    isSelected = GamePiecePowerUp.ROCKET_H in selectedBoosters,
                                    onClick = {
                                        if (hammerCount > 0) {
                                            selectedBoosters = if (GamePiecePowerUp.ROCKET_H in selectedBoosters) {
                                                selectedBoosters - GamePiecePowerUp.ROCKET_H
                                            } else {
                                                selectedBoosters + GamePiecePowerUp.ROCKET_H
                                            }
                                        }
                                    }
                                )
                                RoyalPreLevelBoosterSlot(
                                    label = "TNT",
                                    drawableRes = R.drawable.bomb_red,
                                    count = dynamiteCount.coerceAtLeast(0),
                                    isSelected = GamePiecePowerUp.EXPLOSIVE_BOMB in selectedBoosters,
                                    onClick = {
                                        if (dynamiteCount > 0) {
                                            selectedBoosters = if (GamePiecePowerUp.EXPLOSIVE_BOMB in selectedBoosters) {
                                                selectedBoosters - GamePiecePowerUp.EXPLOSIVE_BOMB
                                            } else {
                                                selectedBoosters + GamePiecePowerUp.EXPLOSIVE_BOMB
                                            }
                                        }
                                    }
                                )
                                RoyalPreLevelBoosterSlot(
                                    label = "Bola",
                                    drawableRes = R.drawable.color_bomb,
                                    count = shuffleCount.coerceAtLeast(0),
                                    isSelected = GamePiecePowerUp.COLOR_BOMB in selectedBoosters,
                                    onClick = {
                                        if (shuffleCount > 0) {
                                            selectedBoosters = if (GamePiecePowerUp.COLOR_BOMB in selectedBoosters) {
                                                selectedBoosters - GamePiecePowerUp.COLOR_BOMB
                                            } else {
                                                selectedBoosters + GamePiecePowerUp.COLOR_BOMB
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // BOTÓN GIGANTE VERDE 3D "JUGAR" (idéntico al Play de Royal Match)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .height(66.dp)
                            .clickable { onPlayWithBoosters(levelNumber, selectedBoosters) },
                        contentAlignment = Alignment.Center
                    ) {
                        // Labio inferior oscuro 3D
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .offset(y = 5.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF0E6826))
                        )
                        // Cuerpo verde brillante con brillo superior
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .shadow(6.dp, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF7AF24C), Color(0xFF39C926), Color(0xFF1F9A1A))
                                    )
                                )
                                .border(2.5.dp, Color(0xFFC8FF9E), RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JUGAR",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    // Anuncio recompensado compatible con Play Store Familias
                    if (!blessingAlreadyClaimed) {
                        RewardedAdActionButton(
                            rewardText = "Obtener monedas gratis antes de jugar",
                            onClick = onRequestBlessingAd,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Botón rojo circular "X" sobresaliendo arriba a la derecha (exacto Royal Match)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = 0.dp)
                    .zIndex(10f)
                    .size(44.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFFF6A6A), Color(0xFFE02020), Color(0xFF9C0E0E)))
                    )
                    .border(3.dp, Color.White, CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun RoyalPreLevelBoosterSlot(
    label: String,
    drawableRes: Int,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.09f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "preBoosterScale"
    )

    Box(
        modifier = Modifier
            .size(78.dp)
            .scale(scale)
            .clickable(enabled = count > 0, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Sombra 3D
        Box(
            modifier = Modifier
                .size(70.dp)
                .offset(y = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFB56E05))
        )
        // Tarjeta cuadrada dorada-naranja redondeada
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        if (isSelected) listOf(Color(0xFF8CFF66), Color(0xFF28B838))
                        else listOf(Color(0xFFFFEC85), Color(0xFFF6A623))
                    )
                )
                .border(
                    width = 3.dp,
                    color = if (isSelected) Color.White else Color(0xFFFFF6C2),
                    shape = RoundedCornerShape(18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = label,
                modifier = Modifier.size(48.dp)
            )
        }

        // Badge circular abajo a la derecha (check verde si está seleccionado, contador rojo si no)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(26.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(if (isSelected) RoyalEmerald else Color(0xFFE52525))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Seleccionado",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = "$count",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

@Composable
fun BoardShapePreviewGrid(
    shape: BoardShape,
    primaryColor: Color,
    size: Dp = 44.dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val gap = 1.dp.toPx()
        val cellW = (this.size.width - gap * 7f) / 8f
        val cellH = (this.size.height - gap * 7f) / 8f
        val corner = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (shape.isCellActive(r, c)) {
                    val x = c * (cellW + gap)
                    val y = r * (cellH + gap)
                    val isLight = (r + c) % 2 == 0
                    drawRoundRect(
                        color = if (isLight) primaryColor else primaryColor.copy(alpha = 0.72f),
                        topLeft = Offset(x, y),
                        size = Size(cellW, cellH),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.25f),
                        topLeft = Offset(x, y),
                        size = Size(cellW, cellH),
                        cornerRadius = corner,
                        style = Stroke(width = 0.5.dp.toPx())
                    )
                }
            }
        }
    }
}
