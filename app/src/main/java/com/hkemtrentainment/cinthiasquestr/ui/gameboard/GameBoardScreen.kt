package com.hkemtrentainment.cinthiasquestr.ui.gameboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hkemtrentainment.cinthiasquestr.CinthiasQuestApp
import android.widget.Toast
import com.hkemtrentainment.cinthiasquestr.R
import com.hkemtrentainment.cinthiasquestr.ads.AdMobBanner
import com.hkemtrentainment.cinthiasquestr.ads.RewardedInterstitialIntroDialog
import com.hkemtrentainment.cinthiasquestr.ads.findActivity
import com.hkemtrentainment.cinthiasquestr.audio.GameSound
import com.hkemtrentainment.cinthiasquestr.data.BoardShape
import com.hkemtrentainment.cinthiasquestr.data.WorldRepository
import com.hkemtrentainment.cinthiasquestr.ui.components.BoosterCanvasIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.MedievalPalette
import com.hkemtrentainment.cinthiasquestr.ui.components.StreakFlameIcon
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.components.GameTopBar
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.components.OutOfMovesDialog
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.components.PauseDialog
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.components.VictoryDialog
import com.hkemtrentainment.cinthiasquestr.ui.tutorial.TutorialDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Partícula física individual renderizada a 60fps cuando estallan gemas o bombas.
 */
private class VisualParticle(
    var xNorm: Float,
    var yNorm: Float,
    var vxNorm: Float,
    var vyNorm: Float,
    val color: Color,
    val radiusDp: Float,
    var alpha: Float = 1f,
    val decayRate: Float = 1.9f
)

/**
 * Onda expansiva o rayo láser de Line Blaster en el Canvas de efectos.
 */
private class VisualShockwave(
    val centerRow: Float,
    val centerCol: Float,
    val color: Color,
    var progress: Float = 0f,
    val speed: Float = 2.6f,
    val isFullBoard: Boolean = false
)

private class VisualLaserBeam(
    val isRow: Boolean,
    val index: Int,
    var alpha: Float = 1f
)

@Composable
fun GameBoardScreen(
    selectedLevel: Int = 1,
    preLevelBoosters: Set<GamePiecePowerUp> = emptySet(),
    onPauseClick: () -> Unit,
    onNextLevelClick: (Int) -> Unit = {},
    onWorldMapClick: () -> Unit = onPauseClick,
    viewModel: GameViewModel = viewModel(
        key = "game_level_${selectedLevel}_${preLevelBoosters.joinToString("_") { it.name }}",
        factory = GameViewModel.Factory(
            playerRepository = (LocalContext.current.applicationContext as CinthiasQuestApp).playerRepository,
            selectedLevel = selectedLevel,
            preLevelBoosters = preLevelBoosters
        )
    )
) {
    val gameState by viewModel.gameState.collectAsState()
    var showPauseDialog by remember { mutableStateOf(false) }
    var pendingQuitAction by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = !gameState.isGameWon && !gameState.isGameOver && !showPauseDialog) {
        viewModel.cancelActiveBooster()
        showPauseDialog = true
    }

    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as CinthiasQuestApp }
    val soundManager = app.soundManager
    val adMobManager = app.adMobManager
    var pendingTransitionBlessingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val haptic = LocalHapticFeedback.current
    val shakeOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val coroutineScope = rememberCoroutineScope()

    val activeParticles = remember { mutableStateListOf<VisualParticle>() }
    val activeShockwaves = remember { mutableStateListOf<VisualShockwave>() }
    val activeLaserBeams = remember { mutableStateListOf<VisualLaserBeam>() }
    var frameTickNanos by remember { mutableLongStateOf(0L) }

    val worldConfig = remember(gameState.level) {
        WorldRepository.getWorldForLevel(gameState.level)
    }

    LaunchedEffect(
        activeParticles.size,
        activeShockwaves.size,
        activeLaserBeams.size
    ) {
        if (activeParticles.isEmpty() && activeShockwaves.isEmpty() && activeLaserBeams.isEmpty()) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive && (activeParticles.isNotEmpty() || activeShockwaves.isNotEmpty() || activeLaserBeams.isNotEmpty())) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            frameTickNanos = now

            val pIter = activeParticles.listIterator()
            while (pIter.hasNext()) {
                val p = pIter.next()
                p.xNorm += p.vxNorm * dt
                p.yNorm += p.vyNorm * dt
                p.vyNorm += 1.45f * dt
                p.alpha -= p.decayRate * dt
                if (p.alpha <= 0f) {
                    pIter.remove()
                }
            }

            val sIter = activeShockwaves.listIterator()
            while (sIter.hasNext()) {
                val sw = sIter.next()
                sw.progress += sw.speed * dt
                if (sw.progress >= 1f) {
                    sIter.remove()
                }
            }

            val lIter = activeLaserBeams.listIterator()
            while (lIter.hasNext()) {
                val lb = lIter.next()
                lb.alpha -= 3.2f * dt
                if (lb.alpha <= 0f) {
                    lIter.remove()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is GameEffect.SwipeHaptic -> {
                    if (viewModel.gameState.value.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
                is GameEffect.MatchHaptic -> {
                    if (viewModel.gameState.value.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }
                is GameEffect.InvalidMoveHaptic -> {
                    if (viewModel.gameState.value.hapticsEnabled) {
                        coroutineScope.launch {
                            repeat(2) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                delay(45)
                            }
                        }
                    }
                }
                is GameEffect.ComboHaptic -> {
                    if (viewModel.gameState.value.hapticsEnabled) {
                        coroutineScope.launch {
                            repeat(effect.intensity.coerceIn(2, 4)) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                delay(55)
                            }
                        }
                    }
                }
                is GameEffect.ScreenShake -> {
                    if (!viewModel.gameState.value.reducedMotion) {
                        coroutineScope.launch {
                            val maxPx = effect.intensityPx.roundToInt().coerceAtLeast(2)
                            repeat(effect.cycles) { idx ->
                                val decay = 1f - (idx.toFloat() / (effect.cycles + 1))
                                val randomOffset = Offset(
                                    x = Random.nextInt(-maxPx, maxPx + 1) * decay,
                                    y = Random.nextInt(-maxPx, maxPx + 1) * decay
                                )
                                shakeOffset.animateTo(randomOffset, tween(38))
                            }
                            shakeOffset.animateTo(Offset.Zero, spring())
                        }
                    }
                }
                is GameEffect.SpawnParticles -> {
                    val event = effect.event
                    event.cellColors.forEach { (coord, colorHex) ->
                        val baseX = (coord.second + 0.5f) / 8f
                        val baseY = (coord.first + 0.5f) / 8f
                        val baseColor = Color(colorHex)
                        val countPerCell = if (event.isColorBombMega) 10 else 7
                        repeat(countPerCell) {
                            val angle = Random.nextFloat() * (Math.PI.toFloat() * 2f)
                            val speed = 0.22f + Random.nextFloat() * 0.55f
                            activeParticles.add(
                                VisualParticle(
                                    xNorm = baseX + (Random.nextFloat() - 0.5f) * 0.04f,
                                    yNorm = baseY + (Random.nextFloat() - 0.5f) * 0.04f,
                                    vxNorm = cos(angle) * speed,
                                    vyNorm = sin(angle) * speed - 0.25f,
                                    color = if (it % 3 == 0) Color.White else baseColor,
                                    radiusDp = 3.2f + Random.nextFloat() * 3.8f,
                                    decayRate = 1.6f + Random.nextFloat() * 0.8f
                                )
                            )
                        }
                    }
                    event.shockwaveCenters.forEach { (r, c) ->
                        activeShockwaves.add(
                            VisualShockwave(
                                centerRow = r + 0.5f,
                                centerCol = c + 0.5f,
                                color = Color(0xFFFFD700),
                                isFullBoard = event.isColorBombMega
                            )
                        )
                    }
                    event.lineBlasterRows.forEach { r ->
                        activeLaserBeams.add(VisualLaserBeam(isRow = true, index = r))
                    }
                    event.lineBlasterCols.forEach { c ->
                        activeLaserBeams.add(VisualLaserBeam(isRow = false, index = c))
                    }
                }
                is GameEffect.PlaySound -> {
                    if (effect.delayMs > 0L) {
                        coroutineScope.launch {
                            delay(effect.delayMs)
                            soundManager.play(
                                sound = effect.sound,
                                volume = effect.volume,
                                rate = effect.rate
                            )
                        }
                    } else {
                        soundManager.play(
                            sound = effect.sound,
                            volume = effect.volume,
                            rate = effect.rate
                        )
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val totalWidth = maxWidth
        val totalHeight = maxHeight

        val currentWorldBgRes = remember(selectedLevel) {
            when (WorldRepository.getWorldForLevel(selectedLevel).id) {
                1 -> R.drawable.bg_world_1_forest
                2 -> R.drawable.bg_world_2_desert
                3 -> R.drawable.bg_world_3_crystal
                4 -> R.drawable.bg_world_4_candy
                5 -> R.drawable.bg_world_5_volcano
                else -> R.drawable.bg_game
            }
        }
        Image(
            painter = painterResource(id = currentWorldBgRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                GameTopBar(
                    score = gameState.score,
                    targetScore = gameState.targetScore,
                    movesLeft = gameState.movesLeft,
                    level = gameState.level,
                    coins = gameState.coins,
                    winStreak = gameState.winStreak,
                    cinthiaState = gameState.cinthiaState,
                    objectives = gameState.objectives,
                    onPauseClick = {
                        viewModel.cancelActiveBooster()
                        showPauseDialog = true
                    }
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BoosterBar(
                        inventory = gameState.boosterInventory,
                        activeBooster = gameState.activeBooster,
                        onBoosterClick = { viewModel.onBoosterSelected(it) },
                        onSettingsClick = {
                            viewModel.cancelActiveBooster()
                            showPauseDialog = true
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    AdMobBanner(modifier = Modifier.fillMaxWidth())
                }
            }
        ) { innerPadding ->
            val bottomBarTopHeight = totalHeight - innerPadding.calculateBottomPadding()

            Box(modifier = Modifier.fillMaxSize()) {
                val boardPadding = 6.dp
                val maxBoardWidth = totalWidth - boardPadding * 2
                val maxBoardHeight = totalHeight * 0.72f
                val minBoardTop = innerPadding.calculateTopPadding() + 8.dp
                val safeBottomLimit = bottomBarTopHeight - 6.dp
                val availableBoardHeight = (safeBottomLimit - minBoardTop).coerceAtLeast(1.dp)
                val boardSize = minOf(maxBoardWidth, maxBoardHeight, availableBoardHeight)

                // Centrar el tablero grande en el espacio disponible (exactamente como Royal Match)
                val preferredBoardTop = minBoardTop + (availableBoardHeight - boardSize) * 0.45f

                val boardInset = boardSize * 0.018f
                val cellSize = (boardSize - boardInset * 2f) / 8
                val cellSizePx = with(LocalDensity.current) { cellSize.toPx() }
                val isSelectingBoosterTarget = gameState.boardState == BoardState.WAITING_FOR_BOOSTER_TARGET
                val activeShape = gameState.boardShape

                val coachMessage = if (gameState.level == 1 && !gameState.isGameOver) {
                    when (gameState.tutorialCoachStep) {
                        1 -> "Desliza o toca las gemas iluminadas para combinar 3 iguales."
                        2 -> "Combina el Rayo o 4 gemas para limpiar una fila."
                        3 -> "Los movimientos sobrantes dan puntos extra."
                        else -> null
                    }
                } else null
                /* Cinthia ahora vive dentro del arco dorado del HUD superior (estilo Royal Match) */
                var activeDragCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
                var dragOffsetX by remember { mutableFloatStateOf(0f) }
                var dragOffsetY by remember { mutableFloatStateOf(0f) }
                var isHorizontalDrag by remember { mutableStateOf<Boolean?>(null) }

                val animatedDragX by animateFloatAsState(
                    targetValue = dragOffsetX,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessHigh
                    ),
                    label = "dragX"
                )
                val animatedDragY by animateFloatAsState(
                    targetValue = dragOffsetY,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessHigh
                    ),
                    label = "dragY"
                )
                Box(
                    modifier = Modifier
                        .size(boardSize)
                        .align(Alignment.TopCenter)
                        .offset {
                            IntOffset(
                                x = 0,
                                y = preferredBoardTop.roundToPx()
                            )
                        }
                        .zIndex(2f)
                        .graphicsLayer {
                            translationX = shakeOffset.value.x
                            translationY = shakeOffset.value.y
                        }
                        .then(
                            if (isSelectingBoosterTarget) {
                                Modifier.border(3.dp, MedievalPalette.GoldBright, RoundedCornerShape(16.dp))
                            } else Modifier
                        )
                ) {
                    val boardCellBitmap = ImageBitmap.imageResource(id = R.drawable.board_cell)

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(boardInset)
                    ) {
                        val totalW = size.width
                        val totalH = size.height
                        val outerPad = 5.5.dp.toPx()
                        val midPad = 3.2.dp.toPx()
                        val outerCorner = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                        val midCorner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

                        // Pasada 1: Sombra y contorno exterior de tinta negra siguiendo la silueta del nivel
                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!activeShape.isCellActive(r, c)) continue
                                val left = (c * totalW / 8f)
                                val top = (r * totalH / 8f)
                                val right = ((c + 1) * totalW / 8f)
                                val bottom = ((r + 1) * totalH / 8f)

                                drawRoundRect(
                                    color = MedievalPalette.InkOutline.copy(alpha = 0.92f),
                                    topLeft = Offset(left - outerPad, top - outerPad),
                                    size = Size((right - left) + outerPad * 2f, (bottom - top) + outerPad * 2f),
                                    cornerRadius = outerCorner
                                )
                            }
                        }

                        // Pasada 2: Bisel dorado pulido estilo Royal Match
                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!activeShape.isCellActive(r, c)) continue
                                val left = (c * totalW / 8f)
                                val top = (r * totalH / 8f)
                                val right = ((c + 1) * totalW / 8f)
                                val bottom = ((r + 1) * totalH / 8f)

                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFFFFE16B),
                                            Color(0xFFE5A01D),
                                            Color(0xFF9C6606)
                                        ),
                                        startY = top - midPad,
                                        endY = bottom + midPad
                                    ),
                                    topLeft = Offset(left - midPad, top - midPad),
                                    size = Size((right - left) + midPad * 2f, (bottom - top) + midPad * 2f),
                                    cornerRadius = midCorner
                                )
                            }
                        }

                        // Pasada 3: Damero limpio azul/crema estilo Royal Match + capa de Césped Real
                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!activeShape.isCellActive(r, c)) continue
                                val left = (c * totalW / 8f).roundToInt()
                                val top = (r * totalH / 8f).roundToInt()
                                val right = ((c + 1) * totalW / 8f).roundToInt()
                                val bottom = ((r + 1) * totalH / 8f).roundToInt()
                                val cellW = right - left
                                val cellH = bottom - top
                                val obs = gameState.obstacleGrid.getOrNull(r)?.getOrNull(c) ?: BoardObstacle.NONE
                                val obsLayers = gameState.obstacleLayerGrid.getOrNull(r)?.getOrNull(c) ?: 0

                                val cellColor = if ((r + c) % 2 == 0) Color(0xFFAEBDF5) else Color(0xFF98ABEE)
                                drawRoundRect(
                                    color = cellColor,
                                    topLeft = Offset(left.toFloat() + 0.5f, top.toFloat() + 0.5f),
                                    size = Size((cellW - 1).toFloat(), (cellH - 1).toFloat()),
                                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                )

                                // Obstáculo CÉSPED REAL (bajo la gema)
                                if (obs == BoardObstacle.GRASS && obsLayers > 0) {
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            listOf(Color(0xFF66BB6A), Color(0xFF2E7D32))
                                        ),
                                        topLeft = Offset(left.toFloat() + 2f, top.toFloat() + 2f),
                                        size = Size((cellW - 4).toFloat(), (cellH - 4).toFloat()),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = Color(0xFFA5D6A7).copy(alpha = 0.7f),
                                        topLeft = Offset(left.toFloat() + 4f, top.toFloat() + 4f),
                                        size = Size((cellW - 8).toFloat(), (cellH - 8).toFloat() * 0.35f),
                                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = Color(0xFF1B5E20),
                                        topLeft = Offset(left.toFloat() + 2f, top.toFloat() + 2f),
                                        size = Size((cellW - 4).toFloat(), (cellH - 4).toFloat()),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(boardInset)
                            .pointerInput(selectedLevel, activeShape) {
                                detectTapGestures { tapOffset ->
                                    if (size.width <= 0 || size.height <= 0) return@detectTapGestures
                                    val c = ((tapOffset.x / size.width) * 8f).toInt().coerceIn(0, 7)
                                    val r = ((tapOffset.y / size.height) * 8f).toInt().coerceIn(0, 7)
                                    if (activeShape.isCellActive(r, c)) {
                                        viewModel.onPieceTapped(r, c)
                                    }
                                }
                            }
                            .pointerInput(selectedLevel, cellSizePx, activeShape) {
                                detectDragGestures(
                                    onDragStart = { startOffset ->
                                        if (size.width <= 0 || size.height <= 0) return@detectDragGestures
                                        val liveState = viewModel.gameState.value
                                        if (liveState.boardState == BoardState.IDLE && !liveState.isGameOver && !liveState.isGameWon) {
                                            val c = ((startOffset.x / size.width) * 8f).toInt().coerceIn(0, 7)
                                            val r = ((startOffset.y / size.height) * 8f).toInt().coerceIn(0, 7)
                                            if (activeShape.isCellActive(r, c)) {
                                                soundManager.play(GameSound.TILE_SELECT)
                                                activeDragCell = r to c
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                                isHorizontalDrag = null
                                            } else {
                                                activeDragCell = null
                                            }
                                        } else {
                                            activeDragCell = null
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val currentCell = activeDragCell ?: return@detectDragGestures
                                        val liveState = viewModel.gameState.value
                                        if (liveState.boardState != BoardState.IDLE || liveState.isGameOver || liveState.isGameWon) {
                                            activeDragCell = null
                                            dragOffsetX = 0f
                                            dragOffsetY = 0f
                                            isHorizontalDrag = null
                                            return@detectDragGestures
                                        }
                                        val newX = dragOffsetX + dragAmount.x
                                        val newY = dragOffsetY + dragAmount.y

                                        if (isHorizontalDrag == null) {
                                            if (abs(newX) > 6f || abs(newY) > 6f) {
                                                isHorizontalDrag = abs(newX) >= abs(newY)
                                            }
                                        }

                                        if (isHorizontalDrag == true) {
                                            val maxRight = if (activeShape.isCellActive(currentCell.first, currentCell.second + 1)) cellSizePx else 0f
                                            val maxLeft = if (activeShape.isCellActive(currentCell.first, currentCell.second - 1)) -cellSizePx else 0f
                                            dragOffsetX = newX.coerceIn(maxLeft, maxRight)
                                            dragOffsetY = 0f
                                        } else if (isHorizontalDrag == false) {
                                            val maxDown = if (activeShape.isCellActive(currentCell.first + 1, currentCell.second)) cellSizePx else 0f
                                            val maxUp = if (activeShape.isCellActive(currentCell.first - 1, currentCell.second)) -cellSizePx else 0f
                                            dragOffsetX = 0f
                                            dragOffsetY = newY.coerceIn(maxUp, maxDown)
                                        }
                                    },
                                    onDragEnd = {
                                        val currentCell = activeDragCell
                                        if (currentCell != null) {
                                            val (r, c) = currentCell
                                            val threshold = cellSizePx * 0.24f
                                            val finalIsHorizontal = isHorizontalDrag
                                            var didSwipe = false

                                            activeDragCell = null
                                            isHorizontalDrag = null

                                            if (finalIsHorizontal == true) {
                                                if (abs(dragOffsetX) > threshold) {
                                                    didSwipe = true
                                                    if (dragOffsetX > 0) {
                                                        viewModel.onSwipe(r, c, SwipeDirection.RIGHT)
                                                    } else {
                                                        viewModel.onSwipe(r, c, SwipeDirection.LEFT)
                                                    }
                                                }
                                            } else if (finalIsHorizontal == false) {
                                                if (abs(dragOffsetY) > threshold) {
                                                    didSwipe = true
                                                    if (dragOffsetY > 0) {
                                                        viewModel.onSwipe(r, c, SwipeDirection.DOWN)
                                                    } else {
                                                        viewModel.onSwipe(r, c, SwipeDirection.UP)
                                                    }
                                                }
                                            }

                                            if (!didSwipe && viewModel.gameState.value.boardState == BoardState.IDLE) {
                                                soundManager.play(GameSound.TILE_DESELECT)
                                            }

                                            dragOffsetX = 0f
                                            dragOffsetY = 0f
                                        }
                                    },
                                    onDragCancel = {
                                        if (activeDragCell != null && viewModel.gameState.value.boardState == BoardState.IDLE) {
                                            soundManager.play(GameSound.TILE_DESELECT)
                                        }
                                        activeDragCell = null
                                        isHorizontalDrag = null
                                        dragOffsetX = 0f
                                        dragOffsetY = 0f
                                    }
                                )
                            }
                    ) {
                        val totalW = with(LocalDensity.current) { (boardSize - boardInset * 2f).toPx() }
                        val totalH = totalW

                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!activeShape.isCellActive(r, c)) continue

                                val left = (c * totalW / 8f).roundToInt()
                                val top = (r * totalH / 8f).roundToInt()
                                val right = ((c + 1) * totalW / 8f).roundToInt()
                                val bottom = ((r + 1) * totalH / 8f).roundToInt()
                                val cellWidth = with(LocalDensity.current) { (right - left).toDp() }
                                val cellHeight = with(LocalDensity.current) { (bottom - top).toDp() }

                                val obs = gameState.obstacleGrid.getOrNull(r)?.getOrNull(c) ?: BoardObstacle.NONE
                                val obsLayers = gameState.obstacleLayerGrid.getOrNull(r)?.getOrNull(c) ?: 0
                                if (obs == BoardObstacle.BOX && obsLayers > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset { IntOffset(left, top) }
                                            .size(cellWidth, cellHeight)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    if (obsLayers >= 2) listOf(Color(0xFF8D5524), Color(0xFF5C3317))
                                                    else listOf(Color(0xFFC68642), Color(0xFF8D5524))
                                                )
                                            )
                                            .border(2.dp, Color(0xFF3E2723), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                            drawLine(Color(0xFF5C3317), Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = 3.dp.toPx())
                                            drawLine(Color(0xFF5C3317), Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = 3.dp.toPx())
                                            drawRect(Color(0xFF4E2A0C), style = Stroke(width = 2.dp.toPx()))
                                        }
                                        if (obsLayers >= 2) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF3E2723))
                                                    .border(1.dp, Color(0xFFFFE16B), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("$obsLayers", color = Color(0xFFFFE16B), fontSize = 11.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }
                                    continue
                                }

                                val piece = gameState.grid.getOrNull(r)?.getOrNull(c)
                                if (piece != null && !piece.isEmpty && !piece.isBlocked) {
                                    val coord = r to c
                                    val isMatched = gameState.matchParticles.contains(coord)
                                    val isSelected = gameState.selectedCell == coord
                                    val isHinted = gameState.hintCells.contains(coord)
                                    val isInvalidShake = gameState.invalidSwapCells.contains(coord)
                                    val isHitFlash = gameState.hitFlashCells.contains(coord)

                                    key(piece.id, boardSize) {
                                        val targetOffset = IntOffset(left, top)
                                        val animatedOffset by animateIntOffsetAsState(
                                            targetValue = targetOffset,
                                            animationSpec = spring(
                                                dampingRatio = 0.48f,
                                                stiffness = 480f
                                            ),
                                            label = "pieceOffset"
                                        )

                                        val (dragR, dragC) = activeDragCell ?: (-1 to -1)
                                        val isCurrentDragged = (dragR == r && dragC == c)

                                        val currentDragX: Float
                                        val currentDragY: Float

                                        if (isCurrentDragged) {
                                            currentDragX = animatedDragX
                                            currentDragY = animatedDragY
                                        } else if (activeDragCell != null) {
                                            if (isHorizontalDrag == true && dragR == r) {
                                                if (animatedDragX > 0 && c == dragC + 1) {
                                                    currentDragX = -animatedDragX
                                                    currentDragY = 0f
                                                } else if (animatedDragX < 0 && c == dragC - 1) {
                                                    currentDragX = -animatedDragX
                                                    currentDragY = 0f
                                                } else {
                                                    currentDragX = 0f
                                                    currentDragY = 0f
                                                }
                                            } else if (isHorizontalDrag == false && dragC == c) {
                                                if (animatedDragY > 0 && r == dragR + 1) {
                                                    currentDragX = 0f
                                                    currentDragY = -animatedDragY
                                                } else if (animatedDragY < 0 && r == dragR - 1) {
                                                    currentDragX = 0f
                                                    currentDragY = -animatedDragY
                                                } else {
                                                    currentDragX = 0f
                                                    currentDragY = 0f
                                                }
                                            } else {
                                                currentDragX = 0f
                                                currentDragY = 0f
                                            }
                                        } else {
                                            currentDragX = 0f
                                            currentDragY = 0f
                                        }

                                        val renderOffset = IntOffset(
                                            x = animatedOffset.x + currentDragX.roundToInt(),
                                            y = animatedOffset.y + currentDragY.roundToInt()
                                        )

                                        GamePieceItem(
                                            piece = piece,
                                            isMatched = isMatched,
                                            isSelected = isSelected,
                                            isHinted = isHinted,
                                            isInvalidShake = isInvalidShake,
                                            isHitFlash = isHitFlash,
                                            modifier = Modifier
                                                .offset { renderOffset }
                                                .size(cellWidth, cellHeight)
                                        )
                                    }
                                }
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(3f)
                        ) {
                            val tick = frameTickNanos
                            if (tick >= 0L) {
                                val w = size.width
                                val h = size.height

                                activeLaserBeams.forEach { beam ->
                                    val a = beam.alpha.coerceIn(0f, 1f)
                                    if (beam.isRow) {
                                        val cy = (beam.index + 0.5f) * (h / 8f)
                                        val beamH = (h / 8f) * 0.55f * a
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color(0xFF80D8FF).copy(alpha = a * 0.85f),
                                                    Color.White.copy(alpha = a),
                                                    Color(0xFF80D8FF).copy(alpha = a * 0.85f),
                                                    Color.Transparent
                                                ),
                                                startY = cy - beamH,
                                                endY = cy + beamH
                                            ),
                                            topLeft = Offset(0f, cy - beamH),
                                            size = Size(w, beamH * 2f)
                                        )
                                    } else {
                                        val cx = (beam.index + 0.5f) * (w / 8f)
                                        val beamW = (w / 8f) * 0.55f * a
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color(0xFF80D8FF).copy(alpha = a * 0.85f),
                                                    Color.White.copy(alpha = a),
                                                    Color(0xFF80D8FF).copy(alpha = a * 0.85f),
                                                    Color.Transparent
                                                ),
                                                startX = cx - beamW,
                                                endX = cx + beamW
                                            ),
                                            topLeft = Offset(cx - beamW, 0f),
                                            size = Size(beamW * 2f, h)
                                        )
                                    }
                                }

                                activeShockwaves.forEach { sw ->
                                    val p = sw.progress.coerceIn(0f, 1f)
                                    val cx = (sw.centerCol / 8f) * w
                                    val cy = (sw.centerRow / 8f) * h
                                    val maxR = if (sw.isFullBoard) w * 0.75f else w * 0.28f
                                    val currentRadius = maxR * p
                                    val alpha = (1f - p).coerceIn(0f, 1f)
                                    drawCircle(
                                        color = sw.color.copy(alpha = alpha * 0.85f),
                                        radius = currentRadius,
                                        center = Offset(cx, cy),
                                        style = Stroke(width = (8.dp.toPx() * (1f - p * 0.6f)).coerceAtLeast(2f))
                                    )
                                }

                                activeParticles.forEach { pt ->
                                    val a = pt.alpha.coerceIn(0f, 1f)
                                    val px = pt.xNorm * w
                                    val py = pt.yNorm * h
                                    val rPx = pt.radiusDp.dp.toPx() * (0.5f + 0.5f * a)
                                    drawCircle(
                                        color = pt.color.copy(alpha = a),
                                        radius = rPx,
                                        center = Offset(px, py)
                                    )
                                }
                            }
                        }

                        FloatingPopupsOverlay(
                            popups = gameState.floatingPopups,
                            boardInnerSizePx = totalW
                        )
                    }
                }
            }
        }

        if (gameState.showTutorialDialog) {
            TutorialDialog(
                onCompleteOrDismiss = {
                    soundManager.play(GameSound.TILE_SELECT)
                    viewModel.dismissTutorial()
                }
            )
        }

        // Función de transición inteligente: intenta mostrar un Intersticial si cumple cooldown/políticas;
        // si el Intersticial está en cooldown pero hay un Intersticial Bonificado listo, ofrece el diálogo
        // introductorio con opción de saltar y bono de +60 Monedas de Oro.
        val runLevelTransitionWithAds: (() -> Unit) -> Unit = { destinationAction ->
            val activity = context.findActivity()
            val shownInterstitial = adMobManager.showInterstitialIfEligible(
                activity = activity,
                currentLevel = gameState.level,
                onAdDismissed = {
                    destinationAction()
                }
            )
            if (!shownInterstitial) {
                if (!gameState.doubleCoinsClaimed &&
                    adMobManager.canOfferTransitionRewardedInterstitial(gameState.level)
                ) {
                    pendingTransitionBlessingAction = destinationAction
                } else {
                    destinationAction()
                }
            }
        }

        pendingTransitionBlessingAction?.let { continuation ->
            RewardedInterstitialIntroDialog(
                rewardCoins = 60,
                title = "ANUNCIO CON RECOMPENSA",
                subtitle = "Mira un anuncio externo opcional para recibir +60 monedas antes de continuar.",
                onStartAdNow = {
                    val nextAction = continuation
                    pendingTransitionBlessingAction = null
                    adMobManager.showRewardedInterstitialAd(
                        activity = context.findActivity(),
                        onUserEarnedReward = {
                            viewModel.grantTransitionBlessingCoins(60)
                        },
                        onAdUnavailable = {
                            nextAction()
                        },
                        onDismissed = {
                            nextAction()
                        }
                    )
                },
                onSkipAd = {
                    val nextAction = continuation
                    pendingTransitionBlessingAction = null
                    nextAction()
                }
            )
        }

        if (gameState.isGameWon) {
            VictoryDialog(
                score = gameState.score,
                stars = gameState.earnedStars,
                earnedCoins = gameState.earnedCoinsReward,
                bonusMovesScore = gameState.bonusMovesScore,
                winStreak = gameState.winStreak,
                doubleCoinsClaimed = gameState.doubleCoinsClaimed,
                hasNextLevel = gameState.level < WorldRepository.MAX_GAME_LEVELS,
                onWatchAdClick = {
                    adMobManager.showRewardedAd(
                        activity = context.findActivity(),
                        onUserEarnedReward = {
                            viewModel.claimDoubleCoinsReward()
                        },
                        onAdUnavailable = {
                            Toast.makeText(
                                context,
                                "Preparando video de la Corona... intenta de nuevo en unos segundos.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                },
                onNextLevelClick = {
                    runLevelTransitionWithAds {
                        onNextLevelClick(gameState.level + 1)
                    }
                },
                onWorldMapClick = {
                    runLevelTransitionWithAds {
                        onWorldMapClick()
                    }
                }
            )
        } else if (gameState.isGameOver) {
            OutOfMovesDialog(
                score = gameState.score,
                targetScore = gameState.targetScore,
                coins = gameState.coins,
                winStreak = gameState.winStreak,
                objectives = gameState.objectives,
                onWatchAdClick = {
                    adMobManager.showRewardedAd(
                        activity = context.findActivity(),
                        onUserEarnedReward = {
                            viewModel.addRewardMoves(5)
                        },
                        onAdUnavailable = {
                            Toast.makeText(
                                context,
                                "Preparando video de rescate... intenta de nuevo en unos segundos.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                },
                onContinueWithCoinsClick = { viewModel.continueWithCoins(cost = 80, extraMoves = 5) },
                onRetryClick = {
                    runLevelTransitionWithAds {
                        viewModel.retryLevel()
                    }
                },
                onQuitClick = {
                    runLevelTransitionWithAds {
                        onWorldMapClick()
                    }
                }
            )
        }

        if (showPauseDialog) {
            PauseDialog(
                soundEnabled = gameState.soundEnabled,
                hapticsEnabled = gameState.hapticsEnabled,
                reducedMotion = gameState.reducedMotion,
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleHaptics = { viewModel.toggleHaptics(it) },
                onToggleReducedMotion = { viewModel.toggleReducedMotion(it) },
                onOpenTutorialClick = { viewModel.openTutorial() },
                onRestartClick = {
                    if (gameState.hasMadeMove) {
                        pendingQuitAction = "RESTART"
                    } else {
                        showPauseDialog = false
                        runLevelTransitionWithAds {
                            viewModel.retryLevel()
                        }
                    }
                },
                onResumeClick = { showPauseDialog = false },
                onQuitClick = {
                    if (gameState.hasMadeMove) {
                        pendingQuitAction = "QUIT"
                    } else {
                        showPauseDialog = false
                        runLevelTransitionWithAds {
                            onWorldMapClick()
                        }
                    }
                }
            )
        }

        if (pendingQuitAction != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { pendingQuitAction = null },
                title = {
                    Text(
                        text = if (pendingQuitAction == "RESTART") "¿Reiniciar nivel?" else "¿Salir al mapa?",
                        fontWeight = FontWeight.Black
                    )
                },
                text = {
                    Text(
                        text = "Ya hiciste al menos una jugada. Si salís o reiniciás ahora, se perderá tu racha de victorias actual."
                    )
                },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            val action = pendingQuitAction
                            pendingQuitAction = null
                            showPauseDialog = false
                            viewModel.breakWinStreakOnQuit()
                            runLevelTransitionWithAds {
                                if (action == "RESTART") {
                                    viewModel.retryLevel()
                                } else {
                                    onWorldMapClick()
                                }
                            }
                        }
                    ) {
                        Text("Sí, continuar", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { pendingQuitAction = null }) {
                        Text("Seguir jugando", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

/**
 * Icono matricial en miniatura que dibuja la silueta 8x8 de la forma del tablero.
 */
@Composable
fun BoardShapeMiniBadge(
    shape: BoardShape,
    accentColor: Color = MedievalPalette.GoldBright,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val cellW = this.size.width / 8f
        val cellH = this.size.height / 8f
        val pad = cellW * 0.08f
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (shape.isCellActive(r, c)) {
                    drawRect(
                        color = accentColor,
                        topLeft = Offset(c * cellW + pad, r * cellH + pad),
                        size = Size(cellW - pad * 2f, cellH - pad * 2f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingPopupsOverlay(
    popups: List<FloatingScorePopup>,
    boardInnerSizePx: Float
) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(4f)
    ) {
        popups.forEach { popup ->
            key(popup.id) {
                val animProgress = remember { Animatable(0f) }
                LaunchedEffect(popup.id) {
                    animProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
                    )
                }

                val p = animProgress.value
                val floatUpPx = with(density) { (42.dp * p).toPx() }
                val xPx = ((popup.col / 8f) * boardInnerSizePx).roundToInt()
                val yPx = (((popup.row / 8f) * boardInnerSizePx) - floatUpPx).roundToInt()
                val alpha = (1f - (p - 0.55f).coerceAtLeast(0f) / 0.45f).coerceIn(0f, 1f)
                val popScale = if (p < 0.2f) {
                    (0.6f + (p / 0.2f) * 0.55f) * popup.scaleMultiplier
                } else {
                    (1.15f - (p - 0.2f) * 0.2f) * popup.scaleMultiplier
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset { IntOffset(xPx - 48, yPx - 20) }
                        .graphicsLayer {
                            scaleX = popScale
                            scaleY = popScale
                            this.alpha = alpha
                        }
                ) {
                    if (popup.calloutText != null) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MedievalPalette.IronDark.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(1.5.dp, MedievalPalette.GoldBright, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = popup.calloutText,
                                color = MedievalPalette.GoldBright,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Text(
                        text = popup.pointsText,
                        color = Color(popup.colorHex),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun BoosterBar(
    inventory: Map<BoosterType, Int>,
    activeBooster: BoosterType?,
    onBoosterClick: (BoosterType) -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoosterItem(
            type = BoosterType.HAMMER,
            count = inventory[BoosterType.HAMMER] ?: 0,
            isActive = activeBooster == BoosterType.HAMMER,
            onClick = { onBoosterClick(BoosterType.HAMMER) }
        )
        BoosterItem(
            type = BoosterType.ARROW,
            count = inventory[BoosterType.ARROW] ?: 0,
            isActive = activeBooster == BoosterType.ARROW,
            onClick = { onBoosterClick(BoosterType.ARROW) }
        )
        BoosterItem(
            type = BoosterType.CANNON,
            count = inventory[BoosterType.CANNON] ?: 0,
            isActive = activeBooster == BoosterType.CANNON,
            onClick = { onBoosterClick(BoosterType.CANNON) }
        )
        BoosterItem(
            type = BoosterType.SHUFFLE,
            count = inventory[BoosterType.SHUFFLE] ?: 0,
            isActive = activeBooster == BoosterType.SHUFFLE,
            onClick = { onBoosterClick(BoosterType.SHUFFLE) }
        )

        // 5to botón circular: Ajustes / Pausa (exactamente como en Royal Match)
        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(7.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF4292FF), Color(0xFF1557C9), Color(0xFF0A2F7A))
                    )
                )
                .border(
                    width = 3.5.dp,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFE97D), Color(0xFFD99518))),
                    shape = CircleShape
                )
                .clickable(onClick = onSettingsClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_royal_settings),
                contentDescription = "Ajustes",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}

@Composable
fun BoosterItem(
    type: BoosterType,
    count: Int,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.16f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "boosterScale"
    )

    Box(
        modifier = Modifier
            .size(64.dp)
            .scale(scale)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Sombra 3D inferior estilo Royal Match
        Box(
            modifier = Modifier
                .size(60.dp)
                .offset(y = 3.dp)
                .clip(CircleShape)
                .background(Color(0xFF0B2559).copy(alpha = 0.7f))
        )

        // Botón circular dorado/azul o naranja brillante si está activo
        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (isActive) {
                        Brush.verticalGradient(listOf(Color(0xFFFFF08A), Color(0xFFFFA000)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF4292FF), Color(0xFF1557C9), Color(0xFF0A2F7A)))
                    }
                )
                .border(
                    width = 3.5.dp,
                    brush = Brush.verticalGradient(
                        if (isActive) listOf(Color.White, Color(0xFFFFD54F))
                        else listOf(Color(0xFFFFE97D), Color(0xFFD99518))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            BoosterCanvasIcon(type = type, size = 44.dp)
        }

        // Badge rojo redondo de cantidad (exacto Royal Match)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(24.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(if (count > 0) Color(0xFFE52525) else Color(0xFF2DC653))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (count > 0) "$count" else "+",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 12.sp
            )
        }
    }
}
