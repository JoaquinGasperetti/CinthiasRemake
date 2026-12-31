package com.hkemtrentainment.cinthiasquestr.ui.gameboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hkemtrentainment.cinthiasquestr.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.UUID
import kotlin.math.sin

enum class GamePieceType(
    val drawableResId: Int,
    val lineBlasterResId: Int,
    val explosiveBombResId: Int,
    val particleColorHex: Long
) {
    RED(
        drawableResId = R.drawable.gem_red,
        lineBlasterResId = R.drawable.line_blaster_red,
        explosiveBombResId = R.drawable.bomb_red,
        particleColorHex = 0xFFFF5252
    ),
    BLUE(
        drawableResId = R.drawable.gem_blue,
        lineBlasterResId = R.drawable.line_blaster_blue,
        explosiveBombResId = R.drawable.bomb_blue,
        particleColorHex = 0xFF40C4FF
    ),
    GREEN(
        drawableResId = R.drawable.gem_green,
        lineBlasterResId = R.drawable.line_blaster_green,
        explosiveBombResId = R.drawable.bomb_green,
        particleColorHex = 0xFF69F0AE
    ),
    YELLOW(
        drawableResId = R.drawable.gem_yellow,
        lineBlasterResId = R.drawable.line_blaster_yellow,
        explosiveBombResId = R.drawable.bomb_yellow,
        particleColorHex = 0xFFFFD740
    ),
    PURPLE(
        drawableResId = R.drawable.gem_purple,
        lineBlasterResId = R.drawable.line_blaster_purple,
        explosiveBombResId = R.drawable.bomb_purple,
        particleColorHex = 0xFFE040FB
    ),
    MAGENTA(
        drawableResId = R.drawable.gem_magenta,
        lineBlasterResId = R.drawable.line_blaster_magenta,
        explosiveBombResId = R.drawable.bomb_magenta,
        particleColorHex = 0xFFFF4081
    )
}

enum class GamePiecePowerUp {
    NONE,
    LINE_BLASTER,   // Compatibilidad con reliquias existentes (cruz)
    ROCKET_H,       // Cohete Horizontal (4 en línea) -> limpia fila completa
    ROCKET_V,       // Cohete Vertical (4 en línea) -> limpia columna completa
    PROPELLER,      // Hélice (cuadrado 2x2) -> vuela a un objetivo estratégico
    EXPLOSIVE_BOMB, // TNT (5 en L/T) -> radio de 2 casillas (5x5)
    COLOR_BOMB      // Bola de Luz (5 en línea) -> limpia todo un color
}

enum class BoardObstacle {
    NONE,
    GRASS, // Césped real bajo la gema
    BOX    // Caja de madera bloqueando la celda (1 o 2 capas)
}

enum class BoosterType(val displayName: String, val priceCoins: Int) {
    HAMMER("Martillo", 100),
    ARROW("Flecha", 140),
    CANNON("Cañón", 140),
    SHUFFLE("Bufón", 120),
    DYNAMITE("Dinamita", 150)
}

/** Animation frames share the same padded canvas and foot position. */
enum class CinthiaState(
    val frames: List<Int>,
    val frameDurationMs: Long
) {
    IDLE(
        frames = listOf(
            R.drawable.cinthia_idle_01, R.drawable.cinthia_idle_02,
            R.drawable.cinthia_idle_03, R.drawable.cinthia_idle_04,
            R.drawable.cinthia_idle_05, R.drawable.cinthia_idle_06,
            R.drawable.cinthia_idle_07, R.drawable.cinthia_idle_08,
            R.drawable.cinthia_idle_09, R.drawable.cinthia_idle_10,
            R.drawable.cinthia_idle_11, R.drawable.cinthia_idle_12
        ),
        frameDurationMs = 115L
    ),
    CHEERING(
        frames = listOf(
            R.drawable.cinthia_cheering_01, R.drawable.cinthia_cheering_02,
            R.drawable.cinthia_cheering_03, R.drawable.cinthia_cheering_04,
            R.drawable.cinthia_cheering_05, R.drawable.cinthia_cheering_06,
            R.drawable.cinthia_cheering_07, R.drawable.cinthia_cheering_08,
            R.drawable.cinthia_cheering_09
        ),
        frameDurationMs = 95L
    ),
    WORRIED(
        frames = listOf(
            R.drawable.cinthia_worried_01, R.drawable.cinthia_worried_02,
            R.drawable.cinthia_worried_03, R.drawable.cinthia_worried_04,
            R.drawable.cinthia_worried_05, R.drawable.cinthia_worried_06,
            R.drawable.cinthia_worried_07, R.drawable.cinthia_worried_08,
            R.drawable.cinthia_worried_09, R.drawable.cinthia_worried_10
        ),
        frameDurationMs = 105L
    ),
    SAD(
        frames = listOf(
            R.drawable.cinthia_sad_01, R.drawable.cinthia_sad_02,
            R.drawable.cinthia_sad_03, R.drawable.cinthia_sad_04,
            R.drawable.cinthia_sad_05, R.drawable.cinthia_sad_06
        ),
        frameDurationMs = 135L
    )
}

/** Displays complete frames. Gameplay frames share a 528x640 canvas and the same pixel scale. */
@Composable
fun CinthiaAnimatedPortrait(
    state: CinthiaState,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Cinthia",
    gameplayFraming: Boolean = false
) {
    val activeFrames = remember(state, gameplayFraming) {
        if (!gameplayFraming) state.frames else when (state) {
            CinthiaState.IDLE -> listOf(
                R.drawable.cinthia_game_idle_01, R.drawable.cinthia_game_idle_02,
                R.drawable.cinthia_game_idle_03, R.drawable.cinthia_game_idle_04,
                R.drawable.cinthia_game_idle_05, R.drawable.cinthia_game_idle_06,
                R.drawable.cinthia_game_idle_07, R.drawable.cinthia_game_idle_08,
                R.drawable.cinthia_game_idle_09, R.drawable.cinthia_game_idle_10,
                R.drawable.cinthia_game_idle_11, R.drawable.cinthia_game_idle_12
            )
            CinthiaState.WORRIED -> listOf(
                R.drawable.cinthia_game_worried_01, R.drawable.cinthia_game_worried_02,
                R.drawable.cinthia_game_worried_03, R.drawable.cinthia_game_worried_04,
                R.drawable.cinthia_game_worried_05, R.drawable.cinthia_game_worried_06,
                R.drawable.cinthia_game_worried_07, R.drawable.cinthia_game_worried_08,
                R.drawable.cinthia_game_worried_09, R.drawable.cinthia_game_worried_10
            )
            CinthiaState.SAD -> listOf(
                R.drawable.cinthia_game_sad_01, R.drawable.cinthia_game_sad_02,
                R.drawable.cinthia_game_sad_03, R.drawable.cinthia_game_sad_04,
                R.drawable.cinthia_game_sad_05, R.drawable.cinthia_game_sad_06
            )
            CinthiaState.CHEERING -> listOf(
                R.drawable.cinthia_game_cheering_01, R.drawable.cinthia_game_cheering_02,
                R.drawable.cinthia_game_cheering_03, R.drawable.cinthia_game_cheering_04,
                R.drawable.cinthia_game_cheering_05, R.drawable.cinthia_game_cheering_06,
                R.drawable.cinthia_game_cheering_07, R.drawable.cinthia_game_cheering_08,
                R.drawable.cinthia_game_cheering_09
            )
        }
    }
    var frameIndex by remember(state) { mutableIntStateOf(0) }

    LaunchedEffect(state, gameplayFraming) {
        frameIndex = 0
        if (activeFrames.size > 1) {
            while (isActive) {
                delay(state.frameDurationMs)
                frameIndex = (frameIndex + 1) % activeFrames.size
            }
        }
    }

    val currentDrawable = activeFrames[frameIndex.coerceIn(0, activeFrames.lastIndex)]

    Image(
        painter = painterResource(id = currentDrawable),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

data class GamePiece(
    val type: GamePieceType,
    val powerUp: GamePiecePowerUp = GamePiecePowerUp.NONE,
    val id: String = UUID.randomUUID().toString(),
    val isEmpty: Boolean = false,
    val isBlocked: Boolean = false
) {
    val activeDrawableResId: Int
        get() = when (powerUp) {
            GamePiecePowerUp.NONE -> type.drawableResId
            GamePiecePowerUp.LINE_BLASTER,
            GamePiecePowerUp.ROCKET_H,
            GamePiecePowerUp.ROCKET_V -> type.lineBlasterResId
            GamePiecePowerUp.PROPELLER -> type.drawableResId
            GamePiecePowerUp.EXPLOSIVE_BOMB -> type.explosiveBombResId
            GamePiecePowerUp.COLOR_BOMB -> R.drawable.color_bomb
        }
}

@Composable
fun GamePieceItem(
    piece: GamePiece,
    isMatched: Boolean,
    isSelected: Boolean = false,
    isHinted: Boolean = false,
    isInvalidShake: Boolean = false,
    isHitFlash: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (piece.isEmpty || piece.isBlocked) return

    val hasPowerUp = piece.powerUp != GamePiecePowerUp.NONE
    val baseVisualBoost = if (hasPowerUp) 1.10f else 1.06f

    // Squash & Stretch de entrada cuando se genera una nueva ficha
    val spawnSquash = remember(piece.id) { Animatable(0.72f) }
    LaunchedEffect(piece.id) {
        spawnSquash.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    // Escala al hacer match (se infla ligeramente en el Hit-Flash y luego colapsa con rebote)
    val matchScale by animateFloatAsState(
        targetValue = when {
            isHitFlash -> 1.26f
            isMatched -> 0f
            isSelected -> 1.15f
            else -> baseVisualBoost
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "matchScale"
    )

    // Sacudida rápida horizontal cuando un intercambio es inválido
    val invalidShakeProgress = remember { Animatable(0f) }
    LaunchedEffect(isInvalidShake) {
        if (isInvalidShake) {
            invalidShakeProgress.snapTo(0f)
            invalidShakeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 240, easing = LinearEasing)
            )
            invalidShakeProgress.snapTo(0f)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pieceJuiceTransition")

    // Pulso de Squash & Stretch para ficha seleccionada o sugerida (Idle Hint)
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsePhase"
    )

    val squashScaleX = when {
        isSelected -> 1f + 0.08f * pulsePhase
        isHinted -> 1f + 0.07f * pulsePhase
        else -> 1f + (1f - spawnSquash.value) * 0.35f
    }

    val squashScaleY = when {
        isSelected -> 1f + 0.08f * (1f - pulsePhase)
        isHinted -> 1f + 0.07f * (1f - pulsePhase)
        else -> spawnSquash.value
    }

    val hintOffsetY = if (isHinted) (-5f * pulsePhase) else 0f
    val shakeOffsetX = if (isInvalidShake) {
        sin(invalidShakeProgress.value * Math.PI.toFloat() * 4f) * 14f
    } else {
        0f
    }

    // Matriz de brillo blanco durante el Hit-Stop / Hit-Flash
    val hitFlashColorFilter = remember(isHitFlash, isHinted, pulsePhase) {
        if (isHitFlash) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.8f, 0f, 0f, 0f, 90f,
                        0f, 1.8f, 0f, 0f, 90f,
                        0f, 0f, 1.8f, 0f, 90f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        } else if (isHinted && pulsePhase > 0.5f) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.25f, 0f, 0f, 0f, 25f,
                        0f, 1.25f, 0f, 0f, 25f,
                        0f, 0f, 1.25f, 0f, 25f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        } else {
            null
        }
    }

    val gemAccentColor = remember(piece.type) { Color(piece.type.particleColorHex) }

    Box(
        modifier = modifier
            .padding(0.5.dp)
            .graphicsLayer {
                scaleX = matchScale * squashScaleX
                scaleY = matchScale * squashScaleY
                translationX = shakeOffsetX
                translationY = hintOffsetY
                rotationZ = if (isSelected) (pulsePhase - 0.5f) * 8f else 0f
            }
            .drawBehind {
                // Sombra de contacto + micro-halo cromático para máxima separación visual de la celda
                val r = size.minDimension * 0.44f
                drawCircle(
                    color = Color.Black.copy(alpha = 0.34f),
                    radius = r,
                    center = Offset(center.x, center.y + size.height * 0.04f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            gemAccentColor.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r * 1.08f
                    ),
                    radius = r * 1.08f,
                    center = center
                )
            }
            .then(
                when {
                    isSelected -> Modifier.border(2.5.dp, Color(0xFFFFD700), RoundedCornerShape(10.dp))
                    isHinted -> Modifier.border(
                        width = 2.dp,
                        color = Color(0xFF80D8FF).copy(alpha = 0.5f + 0.5f * pulsePhase),
                        shape = RoundedCornerShape(10.dp)
                    )
                    else -> Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (hasPowerUp || isSelected || isHinted) {
            PowerUpGlow(
                powerUp = piece.powerUp,
                glowColor = when {
                    isSelected -> Color(0xFFFFEA00)
                    isHinted -> Color(0xFF80D8FF)
                    piece.powerUp == GamePiecePowerUp.COLOR_BOMB -> Color(0xFFE040FB)
                    piece.powerUp == GamePiecePowerUp.LINE_BLASTER ||
                        piece.powerUp == GamePiecePowerUp.ROCKET_H ||
                        piece.powerUp == GamePiecePowerUp.ROCKET_V -> Color(0xFF40C4FF)
                    piece.powerUp == GamePiecePowerUp.PROPELLER -> Color(0xFF69F0AE)
                    else -> Color(0xFFFFD700)
                }
            )
        }

        Image(
            painter = painterResource(id = piece.activeDrawableResId),
            contentDescription = if (hasPowerUp) "${piece.type.name}_${piece.powerUp.name}" else piece.type.name,
            contentScale = ContentScale.Fit,
            colorFilter = hitFlashColorFilter,
            modifier = Modifier.fillMaxSize()
        )

        // Indicadores visuales Royal Match para Cohetes direccionales y Hélice 2x2
        when (piece.powerUp) {
            GamePiecePowerUp.ROCKET_H -> {
                RoyalRocketBadge(isHorizontal = true)
            }
            GamePiecePowerUp.ROCKET_V -> {
                RoyalRocketBadge(isHorizontal = false)
            }
            GamePiecePowerUp.PROPELLER -> {
                RoyalPropellerOverlay(accentColor = gemAccentColor)
            }
            else -> {}
        }
    }
}

/** Resplandor circular y pulsante detrás de las gemas con power-up, seleccionadas o sugeridas. */
@Composable
private fun PowerUpGlow(
    powerUp: GamePiecePowerUp = GamePiecePowerUp.NONE,
    glowColor: Color = Color(0xFFFFD700)
) {
    val transition = rememberInfiniteTransition(label = "powerUpGlow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val radius = size.minDimension / 1.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius
                )
                if (powerUp == GamePiecePowerUp.LINE_BLASTER) {
                    // Destellos direccionales en cruz para identificar el Line Blaster al instante
                    drawLine(
                        color = Color.White.copy(alpha = glowAlpha * 0.75f),
                        start = Offset(0f, center.y),
                        end = Offset(size.width, center.y),
                        strokeWidth = 2.5.dp.toPx()
                    )
                    drawLine(
                        color = Color.White.copy(alpha = glowAlpha * 0.75f),
                        start = Offset(center.x, 0f),
                        end = Offset(center.x, size.height),
                        strokeWidth = 2.5.dp.toPx()
                    )
                } else if (powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB || powerUp == GamePiecePowerUp.COLOR_BOMB) {
                    drawCircle(
                        color = glowColor.copy(alpha = glowAlpha * 0.8f),
                        radius = size.minDimension * 0.44f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
    )
}

@Composable
private fun RoyalRocketBadge(isHorizontal: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f
                if (isHorizontal) {
                    drawLine(
                        color = Color(0xFF0B2559),
                        start = Offset(w * 0.14f, cy),
                        end = Offset(w * 0.86f, cy),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFFEA00),
                        start = Offset(w * 0.16f, cy),
                        end = Offset(w * 0.84f, cy),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    val right = Path().apply {
                        moveTo(w * 0.94f, cy)
                        lineTo(w * 0.72f, cy - h * 0.18f)
                        lineTo(w * 0.72f, cy + h * 0.18f)
                        close()
                    }
                    val left = Path().apply {
                        moveTo(w * 0.06f, cy)
                        lineTo(w * 0.28f, cy - h * 0.18f)
                        lineTo(w * 0.28f, cy + h * 0.18f)
                        close()
                    }
                    drawPath(right, Color(0xFFFF5252))
                    drawPath(right, Color.White, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
                    drawPath(left, Color(0xFF40C4FF))
                    drawPath(left, Color.White, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
                } else {
                    drawLine(
                        color = Color(0xFF0B2559),
                        start = Offset(cx, h * 0.14f),
                        end = Offset(cx, h * 0.86f),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFFEA00),
                        start = Offset(cx, h * 0.16f),
                        end = Offset(cx, h * 0.84f),
                        strokeWidth = 3.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    val top = Path().apply {
                        moveTo(cx, h * 0.06f)
                        lineTo(cx - w * 0.18f, h * 0.28f)
                        lineTo(cx + w * 0.18f, h * 0.28f)
                        close()
                    }
                    val bot = Path().apply {
                        moveTo(cx, h * 0.94f)
                        lineTo(cx - w * 0.18f, h * 0.72f)
                        lineTo(cx + w * 0.18f, h * 0.72f)
                        close()
                    }
                    drawPath(top, Color(0xFFFF5252))
                    drawPath(top, Color.White, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
                    drawPath(bot, Color(0xFF40C4FF))
                    drawPath(bot, Color.White, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
                }
            }
    )
}

@Composable
private fun RoyalPropellerOverlay(accentColor: Color) {
    val transition = rememberInfiniteTransition(label = "propellerSpin")
    val spinDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinDeg"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val r = size.minDimension * 0.42f
                rotate(degrees = spinDeg, pivot = center) {
                    repeat(4) { i ->
                        rotate(degrees = i * 90f, pivot = center) {
                            drawOval(
                                color = Color.White.copy(alpha = 0.92f),
                                topLeft = Offset(center.x - r * 0.22f, center.y - r * 0.96f),
                                size = androidx.compose.ui.geometry.Size(r * 0.44f, r * 0.86f)
                            )
                            drawOval(
                                color = accentColor.copy(alpha = 0.95f),
                                topLeft = Offset(center.x - r * 0.15f, center.y - r * 0.88f),
                                size = androidx.compose.ui.geometry.Size(r * 0.30f, r * 0.72f)
                            )
                        }
                    }
                }
                drawCircle(color = Color(0xFF0B2559), radius = r * 0.26f, center = center)
                drawCircle(color = Color(0xFFFFE16B), radius = r * 0.18f, center = center)
            }
    )
}
