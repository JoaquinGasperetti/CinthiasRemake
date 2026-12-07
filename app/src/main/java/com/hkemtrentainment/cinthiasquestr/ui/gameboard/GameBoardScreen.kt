package com.hkemtrentainment.cinthiasquestr.ui.gameboard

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
    onPauseClick: () -> Unit,
    onNextLevelClick: (Int) -> Unit = {},
    onWorldMapClick: () -> Unit = onPauseClick,
    viewModel: GameViewModel = viewModel(
        key = "game_level_$selectedLevel",
        factory = GameViewModel.Factory(
            playerRepository = (LocalContext.current.applicationContext as CinthiasQuestApp).playerRepository,
            selectedLevel = selectedLevel
        )
    )
) {
    val gameState by viewModel.gameState.collectAsState()
    var showPauseDialog by remember { mutableStateOf(false) }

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
        val currentDensity = LocalDensity.current
        val totalHeightPx = with(currentDensity) { totalHeight.toPx() }

        Image(
            painter = painterResource(id = R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Sprite de Cinthia ampliado de forma prominente sobre la cornisa real (26.5% de la altura
        // + zoom interno de 1.18x para compensar los márgenes transparentes del PNG)
        val cinthiaSizeDp = totalHeight * 0.265f
        val maxCinthiaWidth = totalWidth * 0.76f
        val finalCinthiaSize = minOf(cinthiaSizeDp, maxCinthiaWidth)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset {
                    IntOffset(
                        x = 0,
                        y = (totalHeightPx * 0.348f - with(currentDensity) { finalCinthiaSize.toPx() }).roundToInt()
                    )
                },
            contentAlignment = Alignment.TopCenter
        ) {
            CinthiaCharacter(
                state = gameState.cinthiaState,
                speechText = gameState.cinthiaSpeech,
                comboCount = gameState.lastMatchCombo,
                size = finalCinthiaSize
            )
        }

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
                        onBoosterClick = { viewModel.onBoosterSelected(it) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    AdMobBanner(modifier = Modifier.fillMaxWidth())
                }
            }
        ) { innerPadding ->
            val bottomBarTopHeight = totalHeight - innerPadding.calculateBottomPadding()

            Box(modifier = Modifier.fillMaxSize()) {
                val boardPadding = 4.dp
                val maxBoardWidth = totalWidth - boardPadding * 2
                val maxBoardHeight = totalHeight * 0.68f
                val minBoardTop = totalHeight * 0.340f
                val safeBottomLimit = bottomBarTopHeight - 4.dp
                val availableBoardHeight = (safeBottomLimit - minBoardTop).coerceAtLeast(240.dp)
                val boardSize = minOf(maxBoardWidth, maxBoardHeight, availableBoardHeight)

                // Centrar verticalmente el tablero en la franja disponible bajo la cornisa de Cinthia
                val preferredBoardTop = minBoardTop + (availableBoardHeight - boardSize) * 0.25f

                val boardInset = boardSize * 0.018f
                val cellSize = (boardSize - boardInset * 2f) / 8
                val cellSizePx = with(LocalDensity.current) { cellSize.toPx() }
                val isSelectingBoosterTarget = gameState.boardState == BoardState.WAITING_FOR_BOOSTER_TARGET
                val activeShape = gameState.boardShape

                // Insignia lateral izquierda: Forma del tablero (ubicada al costado de Cinthia sin taparla)
                Surface(
                    color = MedievalPalette.IronDark.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, worldConfig.primaryColor.copy(alpha = 0.9f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = innerPadding.calculateTopPadding() + 6.dp)
                        .zIndex(2.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        BoardShapeMiniBadge(
                            shape = activeShape,
                            accentColor = worldConfig.secondaryColor,
                            size = 13.dp
                        )
                        Text(
                            text = activeShape.displayName.uppercase(),
                            color = MedievalPalette.GoldBright,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Botón lateral derecho: Guía / Tutorial rápido ("? TUTORIAL")
                Surface(
                    color = MedievalPalette.IronDark.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, MedievalPalette.GoldBright),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 8.dp, top = innerPadding.calculateTopPadding() + 6.dp)
                        .zIndex(2.5f)
                        .clickable {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openTutorial()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(MedievalPalette.CobaltTop),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "?",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Text(
                            text = "GUÍA",
                            color = Color(0xFFF6EAD4),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Coach interactivo en vivo durante el Nivel 1 para guiar al jugador nuevo en sus primeros movimientos
                AnimatedVisibility(
                    visible = gameState.level == 1 && gameState.tutorialCoachStep in 1..3 && !gameState.isGameOver,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset {
                            IntOffset(
                                x = 0,
                                y = (preferredBoardTop - 30.dp).coerceAtLeast(innerPadding.calculateTopPadding() + 30.dp).roundToPx()
                            )
                        }
                        .zIndex(3.5f)
                ) {
                    val coachMessage = when (gameState.tutorialCoachStep) {
                        1 -> "👆 Paso 1: Desliza o toca las 2 gemas iluminadas para combinar 3 iguales"
                        2 -> "⚡ Paso 2: ¡Bien! Combina el Rayo o 4 gemas para arrasar filas enteras"
                        else -> "🌟 Paso 3: ¡Casi ganas! Los movimientos sobrantes te darán Puntos Bonus"
                    }
                    Surface(
                        color = MedievalPalette.IronDark.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, Color(0xFF80D8FF)),
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = coachMessage,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                // Banner celebratorio de Racha de Victorias al empezar el nivel
                AnimatedVisibility(
                    visible = gameState.streakBannerText != null,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = innerPadding.calculateTopPadding() + 32.dp)
                        .zIndex(5f)
                ) {
                    Surface(
                        color = MedievalPalette.IronDark,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(2.dp, MedievalPalette.GoldBright),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StreakFlameIcon(size = 16.dp)
                            Text(
                                text = gameState.streakBannerText ?: "",
                                color = MedievalPalette.GoldBright,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                if (isSelectingBoosterTarget) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1f)
                            .background(Color.Black.copy(alpha = 0.65f))
                            .clickable { viewModel.cancelActiveBooster() }
                    ) {
                        Surface(
                            color = MedievalPalette.IronDark,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 20.dp, start = 16.dp, end = 16.dp)
                                .border(2.dp, MedievalPalette.GoldBright, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "SELECCIONA UNA CASILLA PARA USAR ${gameState.activeBooster?.displayName?.uppercase() ?: ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MedievalPalette.GoldBright,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                                TextButton(onClick = { viewModel.cancelActiveBooster() }) {
                                    Text(
                                        text = "Cancelar Acción",
                                        color = Color(0xFFF6EAD4),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                var activeDragCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
                var dragOffsetX by remember { mutableFloatStateOf(0f) }
                var dragOffsetY by remember { mutableFloatStateOf(0f) }
                var isHorizontalDrag by remember { mutableStateOf<Boolean?>(null) }

                LaunchedEffect(gameState.boardState, gameState.isGameOver, gameState.isGameWon) {
                    if (gameState.boardState != BoardState.IDLE || gameState.isGameOver || gameState.isGameWon) {
                        activeDragCell = null
                        dragOffsetX = 0f
                        dragOffsetY = 0f
                        isHorizontalDrag = null
                    }
                }

                val animatedDragX by animateFloatAsState(
                    targetValue = dragOffsetX,
                    animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                    label = "dragX"
                )
                val animatedDragY by animateFloatAsState(
                    targetValue = dragOffsetY,
                    animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                    label = "dragY"
                )

                // Contenedor del Tablero Adaptativo con Silueta según BoardShape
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

                        // Pasada 2: Bisel metálico de bronce y acento del mundo alrededor de las celdas activas
                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!activeShape.isCellActive(r, c)) continue
                                val left = (c * totalW / 8f)
                                val top = (r * totalH / 8f)
                                val right = ((c + 1) * totalW / 8f)
                                val bottom = ((r + 1) * totalH / 8f)

                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            MedievalPalette.ParchmentDark,
                                            MedievalPalette.BrassFrame,
                                            worldConfig.primaryColor.copy(alpha = 0.85f)
                                        ),
                                        start = Offset(left, top),
                                        end = Offset(right, bottom)
                                    ),
                                    topLeft = Offset(left - midPad, top - midPad),
                                    size = Size((right - left) + midPad * 2f, (bottom - top) + midPad * 2f),
                                    cornerRadius = midCorner
                                )
                            }
                        }

                        // Pasada 3: Fondo de piedra y casillas individuales (con damero sutil para legibilidad)
                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!activeShape.isCellActive(r, c)) continue
                                val left = (c * totalW / 8f).roundToInt()
                                val top = (r * totalH / 8f).roundToInt()
                                val right = ((c + 1) * totalW / 8f).roundToInt()
                                val bottom = ((r + 1) * totalH / 8f).roundToInt()
                                val cellW = right - left
                                val cellH = bottom - top

                                drawRect(
                                    color = Color(0xFF3B2621),
                                    topLeft = Offset(left.toFloat(), top.toFloat()),
                                    size = Size(cellW.toFloat(), cellH.toFloat())
                                )

                                drawImage(
                                    image = boardCellBitmap,
                                    dstOffset = IntOffset(left, top),
                                    dstSize = IntSize(cellW, cellH)
                                )

                                if ((r + c) % 2 == 0) {
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.045f),
                                        topLeft = Offset(left.toFloat() + 1f, top.toFloat() + 1f),
                                        size = Size((cellW - 2).toFloat(), (cellH - 2).toFloat())
                                    )
                                } else {
                                    drawRect(
                                        color = Color.Black.copy(alpha = 0.06f),
                                        topLeft = Offset(left.toFloat() + 1f, top.toFloat() + 1f),
                                        size = Size((cellW - 2).toFloat(), (cellH - 2).toFloat())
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

                                val piece = gameState.grid.getOrNull(r)?.getOrNull(c)
                                if (piece != null && !piece.isEmpty && !piece.isBlocked) {
                                    val coord = r to c
                                    val isMatched = gameState.matchParticles.contains(coord)
                                    val isSelected = gameState.selectedCell == coord
                                    val isHinted = gameState.hintCells.contains(coord)
                                    val isInvalidShake = gameState.invalidSwapCells.contains(coord)
                                    val isHitFlash = gameState.hitFlashCells.contains(coord)

                                    key(piece.id) {
                                        val targetOffset = IntOffset(left, top)
                                        val animatedOffset by animateIntOffsetAsState(
                                            targetValue = targetOffset,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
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
                    runLevelTransitionWithAds {
                        viewModel.retryLevel()
                    }
                },
                onResumeClick = { showPauseDialog = false },
                onQuitClick = {
                    showPauseDialog = false
                    runLevelTransitionWithAds {
                        onWorldMapClick()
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
                                fontSize = 11.sp,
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
fun CinthiaCharacter(
    state: CinthiaState,
    speechText: String? = null,
    comboCount: Int = 0,
    size: Dp
) {
    val activeFrames = state.frames
    var frameIndex by remember(state) { mutableIntStateOf(0) }

    LaunchedEffect(state) {
        frameIndex = 0
        if (activeFrames.size > 1) {
            while (isActive) {
                delay(state.frameDurationMs)
                frameIndex = (frameIndex + 1) % activeFrames.size
            }
        }
    }

    val currentFrame = activeFrames[frameIndex.coerceIn(0, activeFrames.lastIndex)]

    val infiniteTransition = rememberInfiniteTransition(label = "cinthia_anim")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    CinthiaState.CHEERING -> 380
                    CinthiaState.WORRIED -> 420
                    CinthiaState.SAD -> 1100
                    CinthiaState.IDLE -> 950
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathPhase"
    )

    // Zoom de 1.18x sobre el sprite para eliminar el aire transparente del PNG y lucir a Cinthia grande y nítida.
    // En CHEERING el lienzo es 512x640 (1.25x de alto por los 128px superiores de la espada en alto),
    // por lo que aplicamos factor 1.25x y desplazamiento -0.125f en Y para mantener sus pies anclados al pedestal.
    val baseZoom = 1.18f
    val canvasScaleMultiplier = if (state.isTallCanvas) 1.25f else 1f
    val characterScaleX = baseZoom * canvasScaleMultiplier * (1f + 0.015f * (1f - breathPhase))
    val characterScaleY = baseZoom * canvasScaleMultiplier * (1f + 0.015f * breathPhase)

    val pedestalGlowColor = when (state) {
        CinthiaState.CHEERING -> Color(0xFFFFD54F).copy(alpha = 0.44f)
        CinthiaState.WORRIED -> Color(0xFFFF7043).copy(alpha = 0.36f)
        CinthiaState.SAD -> Color(0xFF90A4AE).copy(alpha = 0.24f)
        CinthiaState.IDLE -> Color(0xFFFFD54F).copy(alpha = 0.28f)
    }

    Box(contentAlignment = Alignment.TopCenter) {
        // Resplandor cálido de pedestal en la cornisa bajo los pies de Cinthia
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(size * 0.72f)
                .height(20.dp)
                .offset(y = 4.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            pedestalGlowColor,
                            Color.Transparent
                        )
                    )
                )
        )

        Image(
            painter = painterResource(id = currentFrame),
            contentDescription = "Cinthia (${state.name})",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = characterScaleX
                    scaleY = characterScaleY
                    if (state.isTallCanvas) {
                        translationY = -this.size.height * 0.125f * baseZoom
                    }
                }
        )

        val displayBubble = speechText ?: if (comboCount >= 2) "¡COMBO x$comboCount!" else null
        AnimatedVisibility(
            visible = displayBubble != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 20.dp, y = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(14.dp))
                    .background(MedievalPalette.ParchmentLight, RoundedCornerShape(14.dp))
                    .border(2.dp, MedievalPalette.InkOutline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = displayBubble ?: "",
                    color = MedievalPalette.ParchmentTextDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun BoosterBar(
    inventory: Map<BoosterType, Int>,
    activeBooster: BoosterType?,
    onBoosterClick: (BoosterType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp, horizontal = 24.dp),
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
            type = BoosterType.DYNAMITE,
            count = inventory[BoosterType.DYNAMITE] ?: 0,
            isActive = activeBooster == BoosterType.DYNAMITE,
            onClick = { onBoosterClick(BoosterType.DYNAMITE) }
        )
        BoosterItem(
            type = BoosterType.SHUFFLE,
            count = inventory[BoosterType.SHUFFLE] ?: 0,
            isActive = activeBooster == BoosterType.SHUFFLE,
            onClick = { onBoosterClick(BoosterType.SHUFFLE) }
        )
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
        targetValue = if (isActive) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "boosterScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .offset(y = 3.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MedievalPalette.InkOutline)
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(6.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isActive) {
                            Brush.verticalGradient(listOf(Color(0xFFFFE082), Color(0xFFFF8F00)))
                        } else {
                            Brush.verticalGradient(listOf(MedievalPalette.IronHighlight, MedievalPalette.IronDark))
                        }
                    )
                    .border(
                        width = 2.dp,
                        color = if (isActive) Color.White else MedievalPalette.BrassFrame,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                BoosterCanvasIcon(
                    type = type,
                    size = 26.dp
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 5.dp, y = (-4).dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (count > 0) Color(0xFFD32F2F) else Color(0xFF546E7A))
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$count",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Surface(
            color = MedievalPalette.IronDark.copy(alpha = 0.92f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, if (isActive) MedievalPalette.GoldBright else MedievalPalette.BrassFrame),
            modifier = Modifier.offset(y = (-3).dp)
        ) {
            Text(
                text = type.displayName.uppercase(),
                color = if (isActive) MedievalPalette.GoldBright else Color(0xFFF6EAD4),
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun AdMobPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(Color(0xFF120D10).copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "PUBLICIDAD · ANUNCIO BANNER",
            color = Color(0xFF7A685D),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }
}
