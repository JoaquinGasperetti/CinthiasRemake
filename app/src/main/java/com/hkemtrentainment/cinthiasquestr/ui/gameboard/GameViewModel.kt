package com.hkemtrentainment.cinthiasquestr.ui.gameboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hkemtrentainment.cinthiasquestr.audio.GameSound
import com.hkemtrentainment.cinthiasquestr.audio.SoundManager
import com.hkemtrentainment.cinthiasquestr.data.BoardShape
import com.hkemtrentainment.cinthiasquestr.data.LevelConfig
import com.hkemtrentainment.cinthiasquestr.data.ObjectiveType
import com.hkemtrentainment.cinthiasquestr.data.PrePlacedObstacleType
import com.hkemtrentainment.cinthiasquestr.data.PlayerRepository
import com.hkemtrentainment.cinthiasquestr.data.WorldRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.ArrayDeque
import java.util.UUID
import kotlin.math.abs

enum class BoardState {
    IDLE, SWAPPING, RESOLVING, DROPPING, SHUFFLING, WAITING_FOR_BOOSTER_TARGET, BONUS_FINALE
}

/**
 * Texto flotante de puntuación y elogios ("+120", "¡INCREÍBLE! x3") que emerge sobre el tablero.
 */
data class FloatingScorePopup(
    val id: String = UUID.randomUUID().toString(),
    val row: Float,
    val col: Float,
    val pointsText: String,
    val calloutText: String? = null,
    val colorHex: Long = 0xFFFFD700,
    val scaleMultiplier: Float = 1.0f
)

/**
 * Evento de explosión de partículas, rayos de Line Blaster y ondas expansivas en el Canvas del tablero.
 */
data class ParticleBurstEvent(
    val id: String = UUID.randomUUID().toString(),
    val cellColors: Map<Pair<Int, Int>, Long>,
    val shockwaveCenters: List<Pair<Int, Int>> = emptyList(),
    val lineBlasterRows: Set<Int> = emptySet(),
    val lineBlasterCols: Set<Int> = emptySet(),
    val isColorBombMega: Boolean = false
)

data class LevelObjectiveProgress(
    val type: ObjectiveType,
    val targetCount: Int,
    val currentCount: Int,
    val pieceType: GamePieceType? = null
) {
    val remaining: Int get() = maxOf(0, targetCount - currentCount)
    val isCompleted: Boolean get() = currentCount >= targetCount
}

data class GameUIState(
    val grid: List<List<GamePiece>> = emptyList(),
    val obstacleGrid: List<List<BoardObstacle>> = List(8) { List(8) { BoardObstacle.NONE } },
    val obstacleLayerGrid: List<List<Int>> = List(8) { List(8) { 0 } },
    val objectives: List<LevelObjectiveProgress> = emptyList(),
    val boardShape: BoardShape = BoardShape.CLASSIC_SQUARE,
    val levelTitle: String = "",
    val score: Int = 0,
    val movesLeft: Int = 20,
    val hasMadeMove: Boolean = false,
    val boardState: BoardState = BoardState.IDLE,
    val isGameOver: Boolean = false,
    val isGameWon: Boolean = false,
    val targetScore: Int = 2000,
    val cinthiaState: CinthiaState = CinthiaState.IDLE,
    val cinthiaSpeech: String? = null,
    val lastMatchCombo: Int = 0,
    val matchParticles: Set<Pair<Int, Int>> = emptySet(),
    val hitFlashCells: Set<Pair<Int, Int>> = emptySet(),
    val selectedCell: Pair<Int, Int>? = null,
    val hintCells: Set<Pair<Int, Int>> = emptySet(),
    val invalidSwapCells: Set<Pair<Int, Int>> = emptySet(),
    val floatingPopups: List<FloatingScorePopup> = emptyList(),
    val boosterInventory: Map<BoosterType, Int> = emptyMap(),
    val activeBooster: BoosterType? = null,
    val coins: Int = 0,
    val level: Int = 1,
    val earnedStars: Int = 0,
    val earnedCoinsReward: Int = 0,
    val bonusMovesScore: Int = 0,
    val doubleCoinsClaimed: Boolean = false,
    val winStreak: Int = 0,
    val streakStarterCount: Int = 0,
    val streakBannerText: String? = null,
    val showTutorialDialog: Boolean = false,
    val tutorialCoachStep: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false
) {
    val progressToFirstStar: Float
        get() = if (targetScore > 0) (score.toFloat() / targetScore).coerceIn(0f, 1f) else 0f

    val progressToThreeStars: Float
        get() {
            val maxStarScore = (targetScore * 1.9f).coerceAtLeast(1f)
            return (score.toFloat() / maxStarScore).coerceIn(0f, 1f)
        }

    val currentLiveStars: Int
        get() = when {
            score >= (targetScore * 1.9).toInt() -> 3
            score >= (targetScore * 1.45).toInt() -> 2
            score >= targetScore -> 1
            else -> 0
        }

    val pointsNeededToWin: Int
        get() = maxOf(0, targetScore - score)

    val nearMissPercent: Int
        get() = if (targetScore > 0) ((score * 100) / targetScore).coerceIn(0, 99) else 0
}

sealed class GameEffect {
    data object SwipeHaptic : GameEffect()
    data object MatchHaptic : GameEffect()
    data object InvalidMoveHaptic : GameEffect()
    data class ComboHaptic(val intensity: Int = 2) : GameEffect()
    data class ScreenShake(val intensityPx: Float = 10f, val cycles: Int = 5) : GameEffect()
    data class SpawnParticles(val event: ParticleBurstEvent) : GameEffect()
    data class PlaySound(
        val sound: GameSound,
        val delayMs: Long = 0L,
        val rate: Float = 1.0f,
        val volume: Float = 1.0f
    ) : GameEffect()
}

enum class SwipeDirection {
    UP, DOWN, LEFT, RIGHT
}

class GameViewModel(
    private val playerRepository: PlayerRepository,
    val selectedLevel: Int = 1,
    private val preLevelBoosters: Set<GamePiecePowerUp> = emptySet()
) : ViewModel() {
    private val safeLevel = selectedLevel.coerceIn(1, WorldRepository.MAX_GAME_LEVELS)
    private val levelConfig: LevelConfig = WorldRepository.getLevelConfig(safeLevel)

    private val _uiState = MutableStateFlow(GameUIState())
    val uiState: StateFlow<GameUIState> = _uiState.asStateFlow()

    val gameState: StateFlow<GameUIState> = uiState

    private val _effects = MutableSharedFlow<GameEffect>(extraBufferCapacity = 48)
    val effects: SharedFlow<GameEffect> = _effects.asSharedFlow()

    private val logicalGrid = MutableList(8) { r ->
        MutableList(8) { c ->
            if (levelConfig.isCellActive(r, c)) {
                GamePiece(type = randomType())
            } else {
                blockedPiece(r, c)
            }
        }
    }
    private val logicalObstacles = MutableList(8) { MutableList(8) { BoardObstacle.NONE } }
    private val logicalObstacleLayers = MutableList(8) { MutableList(8) { 0 } }
    private val objectiveProgressList = mutableListOf<LevelObjectiveProgress>()
    private var idleHintJob: Job? = null
    private var cheerHoldJob: Job? = null
    private var hasAppliedStreakBonusForSession = false
    private var hasConsumedPreLevelBoosters = false
    private var allowPreLevelBoostersOnInit = true
    private var hasCheckedInitialTutorial = false
    private var streakAtRiskOnLoss: Int = 0

    init {
        _uiState.update {
            it.copy(
                level = safeLevel,
                levelTitle = levelConfig.levelTitle,
                boardShape = levelConfig.boardShape,
                targetScore = levelConfig.targetScore,
                movesLeft = levelConfig.moves,
                tutorialCoachStep = if (safeLevel == 1) 1 else 0
            )
        }

        initializeBoard()

        // En el Nivel 1 resaltamos de inmediato la primera jugada sugerida para guiar al jugador nuevo
        if (safeLevel == 1) {
            val initialHint = findBestHintMove()
            if (initialHint != null) {
                _uiState.update {
                    it.copy(
                        hintCells = setOf(initialHint.first, initialHint.second),
                        cinthiaSpeech = "💡 ¡Desliza las gemas iluminadas!"
                    )
                }
            }
        }

        viewModelScope.launch {
            playerRepository.playerDataFlow.collect { playerData ->
                val shouldAutoOpenTutorial = !hasCheckedInitialTutorial &&
                    !playerData.hasCompletedTutorial &&
                    safeLevel == 1

                if (!hasCheckedInitialTutorial) {
                    hasCheckedInitialTutorial = true
                }

                _uiState.update {
                    it.copy(
                        boosterInventory = mapOf(
                            BoosterType.HAMMER to playerData.hammer,
                            BoosterType.DYNAMITE to playerData.dynamite,
                            BoosterType.SHUFFLE to playerData.shuffle,
                            BoosterType.ARROW to playerData.arrow,
                            BoosterType.CANNON to playerData.cannon
                        ),
                        coins = playerData.coins,
                        winStreak = if (it.isGameOver && !it.isGameWon && streakAtRiskOnLoss > 0) {
                            streakAtRiskOnLoss
                        } else {
                            playerData.winStreak
                        },
                        showTutorialDialog = if (shouldAutoOpenTutorial) true else it.showTutorialDialog,
                        soundEnabled = playerData.soundEnabled,
                        hapticsEnabled = playerData.hapticsEnabled,
                        reducedMotion = playerData.reducedMotion
                    )
                }

                if (!hasAppliedStreakBonusForSession) {
                    hasAppliedStreakBonusForSession = true
                    if (playerData.winStreak > 0 && _uiState.value.boardState == BoardState.IDLE && _uiState.value.score == 0) {
                        applyStreakStarterPowerUps(playerData.winStreak)
                    }
                }
            }
        }

        scheduleIdleHintTimer()
    }

    fun openTutorial() {
        _uiState.update { it.copy(showTutorialDialog = true) }
    }

    fun dismissTutorial() {
        _uiState.update { it.copy(showTutorialDialog = false) }
        viewModelScope.launch {
            playerRepository.markTutorialCompleted()
        }
        if (safeLevel == 1 && _uiState.value.score == 0) {
            val hintPair = findBestHintMove()
            if (hintPair != null) {
                _uiState.update {
                    it.copy(
                        hintCells = setOf(hintPair.first, hintPair.second),
                        cinthiaSpeech = "💡 ¡Combina las casillas brillantes!"
                    )
                }
            }
        }
    }

    internal fun isCellPlayable(r: Int, c: Int): Boolean {
        return r in 0..7 && c in 0..7 && levelConfig.isCellActive(r, c)
    }

    private fun blockedPiece(r: Int, c: Int): GamePiece = GamePiece(
        type = GamePieceType.RED,
        id = "BLOCKED_${r}_${c}",
        isEmpty = true,
        isBlocked = true
    )

    private fun initializeBoard() {
        // Inicializar obstáculos Royal Match (Césped Real y Cajas de Madera) ANTES de llenar gemas
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                logicalObstacles[r][c] = BoardObstacle.NONE
                logicalObstacleLayers[r][c] = 0
            }
        }
        for (obs in levelConfig.prePlacedObstacles) {
            if (isCellPlayable(obs.row, obs.col)) {
                when (obs.obstacleType) {
                    PrePlacedObstacleType.GRASS -> {
                        logicalObstacles[obs.row][obs.col] = BoardObstacle.GRASS
                        logicalObstacleLayers[obs.row][obs.col] = 1
                    }
                    PrePlacedObstacleType.BOX_1 -> {
                        logicalObstacles[obs.row][obs.col] = BoardObstacle.BOX
                        logicalObstacleLayers[obs.row][obs.col] = 1
                    }
                    PrePlacedObstacleType.BOX_2 -> {
                        logicalObstacles[obs.row][obs.col] = BoardObstacle.BOX
                        logicalObstacleLayers[obs.row][obs.col] = 2
                    }
                }
            }
        }

        // Llenar tablero dejando vacías las casillas con caja (no contienen gema)
        var attempts = 0
        do {
            attempts++
            for (r in 0 until 8) {
                for (c in 0 until 8) {
                    logicalGrid[r][c] = when {
                        !isCellPlayable(r, c) -> blockedPiece(r, c)
                        isBoxAt(r, c) -> GamePiece(type = GamePieceType.RED, id = "EMPTY_BOX_${r}_${c}", isEmpty = true)
                        else -> GamePiece(type = randomType())
                    }
                }
            }
        } while ((findMatches().isNotEmpty() || !hasPossibleMoves()) && attempts < 50)

        // Inicializar objetivos Royal Match
        objectiveProgressList.clear()
        for (obj in levelConfig.objectives) {
            objectiveProgressList.add(
                LevelObjectiveProgress(
                    type = obj.type,
                    targetCount = obj.targetCount,
                    currentCount = 0,
                    pieceType = obj.pieceType
                )
            )
        }

        // Colocar reliquias tácticas predefinidas del nivel en casillas activas sin cajas
        for (relic in levelConfig.prePlacedRelics) {
            if (isCellPlayable(relic.row, relic.col) && logicalObstacles[relic.row][relic.col] != BoardObstacle.BOX) {
                val base = logicalGrid[relic.row][relic.col]
                logicalGrid[relic.row][relic.col] = base.copy(
                    powerUp = relic.powerUp,
                    id = UUID.randomUUID().toString(),
                    isEmpty = false,
                    isBlocked = false
                )
            }
        }

        // Colocar Pre-Level Boosters seleccionados UNA sola vez al iniciar (nunca gratis en Reintentar)
        if (allowPreLevelBoostersOnInit && preLevelBoosters.isNotEmpty() && !hasConsumedPreLevelBoosters) {
            hasConsumedPreLevelBoosters = true
            allowPreLevelBoostersOnInit = false
            val toPlace = preLevelBoosters.toSet()
            viewModelScope.launch {
                val consumed = playerRepository.consumePreLevelBoosters(toPlace)
                if (consumed.isEmpty()) return@launch
                val candidates = mutableListOf<Pair<Int, Int>>()
                for (r in 0..7) for (c in 0..7) {
                    if (isCellPlayable(r, c) &&
                        !isBoxAt(r, c) &&
                        !logicalGrid[r][c].isEmpty &&
                        logicalGrid[r][c].powerUp == GamePiecePowerUp.NONE
                    ) candidates.add(r to c)
                }
                candidates.shuffle()
                consumed.forEachIndexed { idx, pUp ->
                    if (idx < candidates.size) {
                        val (r, c) = candidates[idx]
                        val actualPower = if (pUp == GamePiecePowerUp.LINE_BLASTER) GamePiecePowerUp.ROCKET_H else pUp
                        logicalGrid[r][c] = logicalGrid[r][c].copy(
                            powerUp = actualPower,
                            id = UUID.randomUUID().toString()
                        )
                    }
                }
                syncUI()
            }
        }

        syncUI()
    }

    /**
     * Recompensa la Racha de Victorias (Win Streak) colocando de 1 a 3 Power-Ups gratis en el tablero
     * al iniciar la partida, reforzando la retención mediante aversión a la pérdida (Loss Aversion).
     */
    private fun applyStreakStarterPowerUps(winStreak: Int) {
        val count = PlayerRepository.computeStreakStarterPowerUpsCount(winStreak)
        if (count <= 0) return

        val candidateCoords = mutableListOf<Pair<Int, Int>>()
        for (r in 0..7) {
            for (c in 0..7) {
                if (isCellPlayable(r, c) &&
                    !isBoxAt(r, c) &&
                    !logicalGrid[r][c].isEmpty &&
                    logicalGrid[r][c].powerUp == GamePiecePowerUp.NONE
                ) {
                    candidateCoords.add(r to c)
                }
            }
        }
        candidateCoords.shuffle()

        val powerUpProgression = listOf(
            GamePiecePowerUp.LINE_BLASTER,
            GamePiecePowerUp.EXPLOSIVE_BOMB,
            GamePiecePowerUp.LINE_BLASTER
        )

        val spawnedCoords = mutableMapOf<Pair<Int, Int>, Long>()
        for (i in 0 until minOf(count, candidateCoords.size)) {
            val (r, c) = candidateCoords[i]
            val powerUpType = powerUpProgression[i % powerUpProgression.size]
            val basePiece = logicalGrid[r][c]
            logicalGrid[r][c] = basePiece.copy(
                powerUp = powerUpType,
                id = UUID.randomUUID().toString()
            )
            spawnedCoords[r to c] = 0xFFFFD700L
        }

        syncUI()

        viewModelScope.launch {
            _effects.emit(GameEffect.PlaySound(GameSound.BOMB_POWER_RISE, rate = 1.1f))
            _effects.emit(
                GameEffect.SpawnParticles(
                    ParticleBurstEvent(
                        cellColors = spawnedCoords,
                        shockwaveCenters = spawnedCoords.keys.toList()
                    )
                )
            )
            _uiState.update {
                it.copy(
                    streakStarterCount = count,
                    cinthiaState = CinthiaState.CHEERING,
                    cinthiaSpeech = "🔥 ¡Racha x$winStreak! +$count Power-Up${if (count > 1) "s" else ""}",
                    streakBannerText = "🔥 RACHA DE VICTORIAS x$winStreak · +$count POWER-UP${if (count > 1) "S" else ""} INICIAL${if (count > 1) "ES" else ""}"
                )
            }
            delay(2600)
            _uiState.update {
                it.copy(
                    streakBannerText = null,
                    cinthiaSpeech = if (it.cinthiaSpeech?.startsWith("🔥 ¡Racha") == true) null else it.cinthiaSpeech,
                    cinthiaState = if (it.isGameWon) CinthiaState.CHEERING
                    else if (it.isGameOver) CinthiaState.SAD
                    else if (it.movesLeft <= 5) CinthiaState.WORRIED
                    else CinthiaState.IDLE
                )
            }
        }
    }

    private fun scheduleIdleHintTimer() {
        idleHintJob?.cancel()
        idleHintJob = viewModelScope.launch {
            delay(IDLE_HINT_DELAY_MS)
            val state = _uiState.value
            if (state.boardState == BoardState.IDLE && !state.isGameOver && !state.isGameWon) {
                val hintPair = findIdleHintMove()
                if (hintPair != null) {
                    _uiState.update {
                        it.copy(
                            hintCells = setOf(hintPair.first, hintPair.second),
                            cinthiaSpeech = "💡 ¡Prueba combinar aquí!"
                        )
                    }
                }
            }
        }
    }

    private fun clearInteractionOverlays() {
        idleHintJob?.cancel()
        if (_uiState.value.hintCells.isNotEmpty() || _uiState.value.selectedCell != null) {
            _uiState.update {
                it.copy(
                    hintCells = emptySet(),
                    selectedCell = null
                )
            }
        }
    }

    private fun randomType(): GamePieceType {
        val pool = levelConfig.activePieceTypes.ifEmpty { GamePieceType.entries }
        return pool.random()
    }

    private fun syncUI() {
        _uiState.update {
            it.copy(
                grid = logicalGrid.map { row -> row.toList() },
                obstacleGrid = logicalObstacles.map { row -> row.toList() },
                obstacleLayerGrid = logicalObstacleLayers.map { row -> row.toList() },
                objectives = objectiveProgressList.toList()
            )
        }
    }

    private fun isBoxAt(r: Int, c: Int): Boolean {
        return r in 0..7 && c in 0..7 && logicalObstacles[r][c] == BoardObstacle.BOX && logicalObstacleLayers[r][c] > 0
    }

    /**
     * Elige casillas estratégicas para la Hélice (Propeller) estilo Royal Match:
     * prioriza Cajas, luego Césped Real, luego gemas del color objetivo.
     */
    private fun pickStrategicPropellerTargets(count: Int, exclude: Set<Pair<Int, Int>>): List<Pair<Int, Int>> {
        val boxes = mutableListOf<Pair<Int, Int>>()
        val grass = mutableListOf<Pair<Int, Int>>()
        val targetGems = mutableListOf<Pair<Int, Int>>()
        val neededColors = objectiveProgressList
            .filter { it.type == ObjectiveType.GEM && !it.isCompleted && it.pieceType != null }
            .mapNotNull { it.pieceType }
            .toSet()
        val others = mutableListOf<Pair<Int, Int>>()

        for (r in 0..7) for (c in 0..7) {
            val coord = r to c
            if (!isCellPlayable(r, c) || coord in exclude) continue
            when {
                isBoxAt(r, c) -> boxes.add(coord)
                logicalObstacles[r][c] == BoardObstacle.GRASS && logicalObstacleLayers[r][c] > 0 -> grass.add(coord)
                logicalGrid[r][c].type in neededColors -> targetGems.add(coord)
                else -> others.add(coord)
            }
        }
        val pool = boxes.shuffled() + grass.shuffled() + targetGems.shuffled() + others.shuffled()
        return pool.take(count)
    }

    /**
     * Actualiza objetivos de gemas destruidas y obstáculos (Césped bajo gema y Cajas adyacentes o golpeadas).
     */
    private fun processDestructionForObjectivesAndObstacles(
        destroyedCoords: Set<Pair<Int, Int>>,
        directHitBoxes: Boolean = true
    ) {
        val damagedBoxesThisStep = mutableSetOf<Pair<Int, Int>>()
        for ((r, c) in destroyedCoords) {
            if (!isCellPlayable(r, c)) continue

            // 1. Contar gema destruida para objetivos de color
            val piece = logicalGrid[r][c]
            if (!piece.isEmpty && !isBoxAt(r, c)) {
                for (i in objectiveProgressList.indices) {
                    val obj = objectiveProgressList[i]
                    if (obj.type == ObjectiveType.GEM && obj.pieceType == piece.type && !obj.isCompleted) {
                        objectiveProgressList[i] = obj.copy(currentCount = (obj.currentCount + 1).coerceAtMost(obj.targetCount))
                    }
                }
            }

            // 2. Limpiar Césped Real debajo de la gema
            if (logicalObstacles[r][c] == BoardObstacle.GRASS && logicalObstacleLayers[r][c] > 0) {
                logicalObstacleLayers[r][c] = (logicalObstacleLayers[r][c] - 1).coerceAtLeast(0)
                if (logicalObstacleLayers[r][c] == 0) {
                    logicalObstacles[r][c] = BoardObstacle.NONE
                    for (i in objectiveProgressList.indices) {
                        val obj = objectiveProgressList[i]
                        if (obj.type == ObjectiveType.GRASS && !obj.isCompleted) {
                            objectiveProgressList[i] = obj.copy(currentCount = (obj.currentCount + 1).coerceAtMost(obj.targetCount))
                        }
                    }
                }
            }

            // 3. Daño directo a Caja (por Power-Up / Booster / Hélice)
            if (directHitBoxes && isBoxAt(r, c) && (r to c) !in damagedBoxesThisStep) {
                damagedBoxesThisStep.add(r to c)
            }

            // 4. Daño adyacente a Cajas (estilo Royal Match: 1 match junto a la caja le quita 1 capa)
            if (!isBoxAt(r, c)) {
                val adj = listOf((r - 1) to c, (r + 1) to c, r to (c - 1), r to (c + 1))
                for ((ar, ac) in adj) {
                    if (isBoxAt(ar, ac) && (ar to ac) !in damagedBoxesThisStep) {
                        damagedBoxesThisStep.add(ar to ac)
                    }
                }
            }
        }

        for ((br, bc) in damagedBoxesThisStep) {
            logicalObstacleLayers[br][bc] = (logicalObstacleLayers[br][bc] - 1).coerceAtLeast(0)
            if (logicalObstacleLayers[br][bc] == 0) {
                logicalObstacles[br][bc] = BoardObstacle.NONE
                for (i in objectiveProgressList.indices) {
                    val obj = objectiveProgressList[i]
                    if (obj.type == ObjectiveType.BOX && !obj.isCompleted) {
                        objectiveProgressList[i] = obj.copy(currentCount = (obj.currentCount + 1).coerceAtMost(obj.targetCount))
                    }
                }
            }
        }
    }

    fun onSwipe(row: Int, col: Int, direction: SwipeDirection) {
        val state = _uiState.value
        if (state.boardState != BoardState.IDLE || state.isGameOver || state.isGameWon) return
        if (!isCellPlayable(row, col)) return

        val targetRow = when (direction) {
            SwipeDirection.UP -> row - 1
            SwipeDirection.DOWN -> row + 1
            else -> row
        }
        val targetCol = when (direction) {
            SwipeDirection.LEFT -> col - 1
            SwipeDirection.RIGHT -> col + 1
            else -> col
        }

        if (!isCellPlayable(targetRow, targetCol)) return

        clearInteractionOverlays()
        viewModelScope.launch {
            processMove(row, col, targetRow, targetCol)
        }
    }

    private suspend fun processMove(r1: Int, c1: Int, r2: Int, c2: Int) {
        if (!isCellPlayable(r1, c1) || !isCellPlayable(r2, c2) ||
            isBoxAt(r1, c1) || isBoxAt(r2, c2) ||
            logicalGrid[r1][c1].isEmpty || logicalGrid[r2][c2].isEmpty
        ) {
            _uiState.update { it.copy(boardState = BoardState.IDLE) }
            return
        }

        _uiState.update {
            it.copy(
                boardState = BoardState.SWAPPING,
                selectedCell = null,
                hintCells = emptySet()
            )
        }
        _effects.emit(GameEffect.SwipeHaptic)

        // Intercambio lógico
        val temp = logicalGrid[r1][c1]
        logicalGrid[r1][c1] = logicalGrid[r2][c2]
        logicalGrid[r2][c2] = temp
        syncUI()

        delay(130) // Swap rápido y fluido estilo Royal Match

        val movedPiece = logicalGrid[r2][c2]
        val otherPiece = logicalGrid[r1][c1]

        // 1. Verificar si es un intercambio especial de COLOR_BOMB o combinación de 2 Power-Ups
        val specialSwapCoords = evaluateSpecialSwap(r1, c1, otherPiece, r2, c2, movedPiece)
        if (specialSwapCoords.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    movesLeft = maxOf(0, it.movesLeft - 1),
                    hasMadeMove = true,
                    boardState = BoardState.RESOLVING
                )
            }
            resolveMatches(
                initialMatches = listOf(specialSwapCoords),
                swapOrigin = r2 to c2,
                isSpecialSwap = true,
                preProcessedSpecialOrigins = setOf(r1 to c1, r2 to c2)
            )
            return
        }

        // 1b. Deslizar un potenciador contra una gema común: activarlo en la casilla destino y gastar 1 movimiento
        val isSinglePowerUpSwap =
            (movedPiece.powerUp != GamePiecePowerUp.NONE && movedPiece.powerUp != GamePiecePowerUp.COLOR_BOMB && otherPiece.powerUp == GamePiecePowerUp.NONE) ||
            (otherPiece.powerUp != GamePiecePowerUp.NONE && otherPiece.powerUp != GamePiecePowerUp.COLOR_BOMB && movedPiece.powerUp == GamePiecePowerUp.NONE)
        if (isSinglePowerUpSwap) {
            // Si el jugador deslizó el potenciador (ahora en r2,c2), se activa en r2,c2; si deslizó la gema, el potenciador quedó en r1,c1
            val activateCoord = if (movedPiece.powerUp != GamePiecePowerUp.NONE) (r2 to c2) else (r1 to c1)
            _uiState.update {
                it.copy(
                    movesLeft = maxOf(0, it.movesLeft - 1),
                    hasMadeMove = true,
                    boardState = BoardState.RESOLVING
                )
            }
            resolveMatches(
                initialMatches = listOf(setOf(activateCoord)),
                swapOrigin = r2 to c2,
                isSpecialSwap = true,
                preProcessedSpecialOrigins = emptySet()
            )
            return
        }

        // 2. Verificar matches normales de 3 o más piezas
        val matches = findMatches()
        if (matches.isEmpty()) {
            // Sonido y vibración de movimiento inválido + Shake en ambas fichas y reacción WORRIED
            cheerHoldJob?.cancel()
            _effects.emit(GameEffect.PlaySound(GameSound.TILE_INVALID))
            _effects.emit(GameEffect.InvalidMoveHaptic)
            _uiState.update {
                it.copy(
                    invalidSwapCells = setOf(r1 to c1, r2 to c2),
                    cinthiaState = CinthiaState.WORRIED
                )
            }

            // Deshacer swap si no hay combinación válida
            val tempBack = logicalGrid[r1][c1]
            logicalGrid[r1][c1] = logicalGrid[r2][c2]
            logicalGrid[r2][c2] = tempBack
            syncUI()
            delay(150)
            _uiState.update {
                it.copy(
                    boardState = BoardState.IDLE,
                    invalidSwapCells = emptySet(),
                    cinthiaState = if (it.movesLeft <= 5) CinthiaState.WORRIED else CinthiaState.IDLE
                )
            }
            scheduleIdleHintTimer()
        } else {
            _uiState.update {
                it.copy(
                    movesLeft = maxOf(0, it.movesLeft - 1),
                    hasMadeMove = true,
                    boardState = BoardState.RESOLVING
                )
            }
            resolveMatches(matches, swapOrigin = r2 to c2)
        }
    }

    /**
     * Evalúa si el jugador intercambió un COLOR_BOMB con cualquier ficha o dos Power-Ups entre sí,
     * filtrando siempre por las celdas activas de la forma del nivel.
     */
    private fun evaluateSpecialSwap(
        r1: Int,
        c1: Int,
        p1: GamePiece,
        r2: Int,
        c2: Int,
        p2: GamePiece
    ): Set<Pair<Int, Int>> {
        // Doble Color Bomb: limpia todas las celdas jugables del tablero
        if (p1.powerUp == GamePiecePowerUp.COLOR_BOMB && p2.powerUp == GamePiecePowerUp.COLOR_BOMB) {
            val allCoords = mutableSetOf<Pair<Int, Int>>()
            for (r in 0 until 8) {
                for (c in 0 until 8) {
                    if (isCellPlayable(r, c)) {
                        allCoords.add(r to c)
                    }
                }
            }
            return allCoords
        }

        // Un Color Bomb intercambiado con cualquier pieza: destruye todas las piezas del color de la otra ficha
        if (p1.powerUp == GamePiecePowerUp.COLOR_BOMB || p2.powerUp == GamePiecePowerUp.COLOR_BOMB) {
            val other = if (p1.powerUp == GamePiecePowerUp.COLOR_BOMB) p2 else p1
            val targetType = other.type
            val affected = mutableSetOf(r1 to c1, r2 to c2)
            for (r in 0 until 8) {
                for (c in 0 until 8) {
                    if (!isCellPlayable(r, c)) continue
                    val cellPiece = logicalGrid[r][c]
                    if (!isBoxAt(r, c) && !cellPiece.isEmpty && cellPiece.powerUp != GamePiecePowerUp.COLOR_BOMB && cellPiece.type == targetType) {
                        affected.add(r to c)
                        when (other.powerUp) {
                            GamePiecePowerUp.LINE_BLASTER -> {
                                logicalGrid[r][c] = cellPiece.copy(powerUp = GamePiecePowerUp.LINE_BLASTER)
                                for (i in 0 until 8) {
                                    if (isCellPlayable(r, i)) affected.add(r to i)
                                    if (isCellPlayable(i, c)) affected.add(i to c)
                                }
                            }
                            GamePiecePowerUp.ROCKET_H, GamePiecePowerUp.ROCKET_V -> {
                                val convertedRocket = if ((r + c) % 2 == 0) GamePiecePowerUp.ROCKET_H else GamePiecePowerUp.ROCKET_V
                                logicalGrid[r][c] = cellPiece.copy(powerUp = convertedRocket)
                                if (convertedRocket == GamePiecePowerUp.ROCKET_H) {
                                    for (i in 0 until 8) if (isCellPlayable(r, i)) affected.add(r to i)
                                } else {
                                    for (i in 0 until 8) if (isCellPlayable(i, c)) affected.add(i to c)
                                }
                            }
                            GamePiecePowerUp.PROPELLER -> {
                                logicalGrid[r][c] = cellPiece.copy(powerUp = GamePiecePowerUp.PROPELLER)
                                for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                                    if (isCellPlayable(r + dr, c + dc)) affected.add((r + dr) to (c + dc))
                                }
                                affected.addAll(pickStrategicPropellerTargets(1, affected))
                            }
                            GamePiecePowerUp.EXPLOSIVE_BOMB -> {
                                logicalGrid[r][c] = cellPiece.copy(powerUp = GamePiecePowerUp.EXPLOSIVE_BOMB)
                                for (dr in -1..1) {
                                    for (dc in -1..1) {
                                        if (isCellPlayable(r + dr, c + dc)) {
                                            affected.add((r + dr) to (c + dc))
                                        }
                                    }
                                }
                            }
                            else -> {}
                        }
                    }
                }
            }
            return affected
        }

        // Dos Explosive Bombs intercambiadas: Mega Explosión de 5x5 sobre celdas jugables
        if (p1.powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB && p2.powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB) {
            val affected = mutableSetOf<Pair<Int, Int>>()
            for (dr in -2..2) {
                for (dc in -2..2) {
                    val nr = r2 + dr
                    val nc = c2 + dc
                    if (isCellPlayable(nr, nc)) affected.add(nr to nc)
                }
            }
            return affected
        }

        // Line Blaster + Explosive Bomb: Super Cruz de 3 filas y 3 columnas sobre celdas jugables
        if ((p1.powerUp == GamePiecePowerUp.LINE_BLASTER && p2.powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB) ||
            (p1.powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB && p2.powerUp == GamePiecePowerUp.LINE_BLASTER)
        ) {
            val affected = mutableSetOf<Pair<Int, Int>>()
            for (d in -1..1) {
                val targetR = (r2 + d).coerceIn(0, 7)
                val targetC = (c2 + d).coerceIn(0, 7)
                for (i in 0 until 8) {
                    if (isCellPlayable(targetR, i)) affected.add(targetR to i)
                    if (isCellPlayable(i, targetC)) affected.add(i to targetC)
                }
            }
            return affected
        }

        val isRocket1 = p1.powerUp == GamePiecePowerUp.ROCKET_H || p1.powerUp == GamePiecePowerUp.ROCKET_V || p1.powerUp == GamePiecePowerUp.LINE_BLASTER
        val isRocket2 = p2.powerUp == GamePiecePowerUp.ROCKET_H || p2.powerUp == GamePiecePowerUp.ROCKET_V || p2.powerUp == GamePiecePowerUp.LINE_BLASTER
        val isProp1 = p1.powerUp == GamePiecePowerUp.PROPELLER
        val isProp2 = p2.powerUp == GamePiecePowerUp.PROPELLER
        val isTnt1 = p1.powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB
        val isTnt2 = p2.powerUp == GamePiecePowerUp.EXPLOSIVE_BOMB

        // Hélice + Hélice: crea 3 hélices que golpean 3 objetivos estratégicos
        if (isProp1 && isProp2) {
            val affected = mutableSetOf(r1 to c1, r2 to c2)
            for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                if (isCellPlayable(r2 + dr, c2 + dc)) affected.add((r2 + dr) to (c2 + dc))
            }
            affected.addAll(pickStrategicPropellerTargets(3, affected))
            return affected
        }

        // Hélice + Cohete: lleva un cohete a un objetivo estratégico y limpia su fila/columna
        if ((isProp1 && isRocket2) || (isProp2 && isRocket1)) {
            val affected = mutableSetOf(r1 to c1, r2 to c2)
            val target = pickStrategicPropellerTargets(1, affected).firstOrNull() ?: (r2 to c2)
            affected.add(target)
            for (i in 0 until 8) {
                if (isCellPlayable(target.first, i)) affected.add(target.first to i)
                if (isCellPlayable(i, target.second)) affected.add(i to target.second)
            }
            return affected
        }

        // Hélice + TNT: lleva el TNT a un objetivo estratégico y explota 5x5 allí
        if ((isProp1 && isTnt2) || (isProp2 && isTnt1)) {
            val affected = mutableSetOf(r1 to c1, r2 to c2)
            val target = pickStrategicPropellerTargets(1, affected).firstOrNull() ?: (r2 to c2)
            for (dr in -2..2) for (dc in -2..2) {
                val nr = target.first + dr
                val nc = target.second + dc
                if (isCellPlayable(nr, nc)) affected.add(nr to nc)
            }
            return affected
        }

        // Cohete + TNT (cualquier variante de cohete): Super Cruz de 3 filas y 3 columnas
        if ((isRocket1 && isTnt2) || (isRocket2 && isTnt1)) {
            val affected = mutableSetOf<Pair<Int, Int>>()
            for (d in -1..1) {
                val targetR = (r2 + d).coerceIn(0, 7)
                val targetC = (c2 + d).coerceIn(0, 7)
                for (i in 0 until 8) {
                    if (isCellPlayable(targetR, i)) affected.add(targetR to i)
                    if (isCellPlayable(i, targetC)) affected.add(i to targetC)
                }
            }
            return affected
        }

        // Cohete + Cohete: Cruz completa en (r2, c2)
        if (isRocket1 && isRocket2) {
            val affected = mutableSetOf(r1 to c1, r2 to c2)
            for (i in 0 until 8) {
                if (isCellPlayable(r2, i)) affected.add(r2 to i)
                if (isCellPlayable(i, c2)) affected.add(i to c2)
            }
            return affected
        }

        // Cualquier otro combo de 2 Power-Ups
        if (p1.powerUp != GamePiecePowerUp.NONE && p2.powerUp != GamePiecePowerUp.NONE) {
            return setOf(r1 to c1, r2 to c2)
        }

        return emptySet()
    }

    private data class ExpandedDestruction(
        val finalCoords: Set<Pair<Int, Int>>,
        val triggeredPowerUps: Set<GamePiecePowerUp>,
        val shockwaveCenters: List<Pair<Int, Int>>,
        val lineBlasterRows: Set<Int>,
        val lineBlasterCols: Set<Int>
    )

    private fun mostCommonBoardType(): GamePieceType {
        val counts = mutableMapOf<GamePieceType, Int>()
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (!isCellPlayable(r, c)) continue
                if (isBoxAt(r, c)) continue
                val p = logicalGrid[r][c]
                if (!p.isEmpty && p.powerUp != GamePiecePowerUp.COLOR_BOMB) {
                    counts[p.type] = (counts[p.type] ?: 0) + 1
                }
            }
        }
        return counts.maxByOrNull { it.value }?.key ?: randomType()
    }

    private fun expandWithPowerUps(
        seedCoords: Set<Pair<Int, Int>>,
        preProcessedCoords: Set<Pair<Int, Int>> = emptySet()
    ): ExpandedDestruction {
        val playableSeeds = seedCoords.filter { isCellPlayable(it.first, it.second) }.toSet()
        val finalDestructionSet = playableSeeds.toMutableSet()
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.addAll(playableSeeds)
        val processedPowerUps = preProcessedCoords.toMutableSet()
        val triggeredPowerUps = mutableSetOf<GamePiecePowerUp>()
        val shockwaveCenters = mutableListOf<Pair<Int, Int>>()
        val blasterRows = mutableSetOf<Int>()
        val blasterCols = mutableSetOf<Int>()

        // Registrar los power-ups que ya venían pre-procesados por un Special Swap
        for (coord in preProcessedCoords) {
            if (!isCellPlayable(coord.first, coord.second)) continue
            val p = logicalGrid[coord.first][coord.second]
            if (!p.isEmpty && p.powerUp != GamePiecePowerUp.NONE) {
                triggeredPowerUps.add(p.powerUp)
                shockwaveCenters.add(coord)
                if (p.powerUp == GamePiecePowerUp.LINE_BLASTER) {
                    blasterRows.add(coord.first)
                    blasterCols.add(coord.second)
                }
            }
        }

        while (queue.isNotEmpty()) {
            val coord = queue.poll() ?: continue
            if (!isCellPlayable(coord.first, coord.second)) continue
            val piece = logicalGrid[coord.first][coord.second]
            if (!piece.isEmpty && piece.powerUp != GamePiecePowerUp.NONE && coord !in processedPowerUps) {
                processedPowerUps.add(coord)
                triggeredPowerUps.add(piece.powerUp)
                shockwaveCenters.add(coord)

                when (piece.powerUp) {
                    GamePiecePowerUp.ROCKET_H -> {
                        blasterRows.add(coord.first)
                        for (i in 0 until 8) {
                            if (isCellPlayable(coord.first, i) && finalDestructionSet.add(coord.first to i)) {
                                queue.add(coord.first to i)
                            }
                        }
                    }
                    GamePiecePowerUp.ROCKET_V -> {
                        blasterCols.add(coord.second)
                        for (i in 0 until 8) {
                            if (isCellPlayable(i, coord.second) && finalDestructionSet.add(i to coord.second)) {
                                queue.add(i to coord.second)
                            }
                        }
                    }
                    GamePiecePowerUp.PROPELLER -> {
                        // Despegue: limpia las 4 casillas adyacentes + vuela a un objetivo estratégico
                        for ((dr, dc) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                            val nr = coord.first + dr
                            val nc = coord.second + dc
                            if (isCellPlayable(nr, nc) && finalDestructionSet.add(nr to nc)) queue.add(nr to nc)
                        }
                        val target = pickStrategicPropellerTargets(1, finalDestructionSet).firstOrNull()
                        if (target != null && finalDestructionSet.add(target)) {
                            queue.add(target)
                            shockwaveCenters.add(target)
                        }
                    }
                    GamePiecePowerUp.LINE_BLASTER -> {
                        blasterRows.add(coord.first)
                        blasterCols.add(coord.second)
                        for (i in 0 until 8) {
                            if (isCellPlayable(coord.first, i) && finalDestructionSet.add(coord.first to i)) {
                                queue.add(coord.first to i)
                            }
                            if (isCellPlayable(i, coord.second) && finalDestructionSet.add(i to coord.second)) {
                                queue.add(i to coord.second)
                            }
                        }
                    }
                    GamePiecePowerUp.EXPLOSIVE_BOMB -> {
                        // TNT estilo Royal Match: radio de 2 casillas (5x5)
                        for (dr in -2..2) {
                            for (dc in -2..2) {
                                val nr = coord.first + dr
                                val nc = coord.second + dc
                                if (isCellPlayable(nr, nc)) {
                                    if (finalDestructionSet.add(nr to nc)) queue.add(nr to nc)
                                }
                            }
                        }
                    }
                    GamePiecePowerUp.COLOR_BOMB -> {
                        val targetType = mostCommonBoardType()
                        for (r in 0 until 8) {
                            for (c in 0 until 8) {
                                if (!isCellPlayable(r, c)) continue
                                val cellPiece = logicalGrid[r][c]
                                if (!isBoxAt(r, c) && !cellPiece.isEmpty && cellPiece.powerUp != GamePiecePowerUp.COLOR_BOMB && cellPiece.type == targetType) {
                                    if (finalDestructionSet.add(r to c)) queue.add(r to c)
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
        return ExpandedDestruction(
            finalCoords = finalDestructionSet,
            triggeredPowerUps = triggeredPowerUps,
            shockwaveCenters = shockwaveCenters,
            lineBlasterRows = blasterRows,
            lineBlasterCols = blasterCols
        )
    }

    private suspend fun resolveMatches(
        initialMatches: List<Set<Pair<Int, Int>>>,
        swapOrigin: Pair<Int, Int>? = null,
        isSpecialSwap: Boolean = false,
        preProcessedSpecialOrigins: Set<Pair<Int, Int>> = emptySet()
    ) {
        var matches = initialMatches
        var combo = 0
        var totalMatchesThisTurn = 0
        var totalPowerUpsThisTurn = 0

        while (matches.isNotEmpty()) {
            combo++
            totalMatchesThisTurn += matches.size

            val allMatchedCoords = matches.flatten().toSet()
            val expansion = expandWithPowerUps(
                seedCoords = allMatchedCoords,
                preProcessedCoords = if (combo == 1 && isSpecialSwap) preProcessedSpecialOrigins else emptySet()
            )
            val finalDestructionSet = expansion.finalCoords
            val triggeredPowerUps = expansion.triggeredPowerUps
            val powerUpTriggered = triggeredPowerUps.isNotEmpty() || (isSpecialSwap && combo == 1)
            if (powerUpTriggered) {
                totalPowerUpsThisTurn += maxOf(1, triggeredPowerUps.size)
            }

            // Generar nuevos power-ups únicamente a partir de alineaciones normales de 4, 5 o L/T
            val powerUpsToSpawn = mutableListOf<Triple<Int, Int, GamePiecePowerUp>>()
            if (!(isSpecialSwap && combo == 1)) {
                val activeSwapOrigin = if (combo == 1) swapOrigin else null
                for (matchSet in matches) {
                    val powerUp = determinePowerUp(matchSet)
                    if (powerUp != GamePiecePowerUp.NONE) {
                        val spawnPos = if (activeSwapOrigin != null && activeSwapOrigin in matchSet) {
                            activeSwapOrigin
                        } else {
                            matchSet.first()
                        }
                        if (isCellPlayable(spawnPos.first, spawnPos.second)) {
                            powerUpsToSpawn.add(Triple(spawnPos.first, spawnPos.second, powerUp))
                        }
                    }
                }
            }

            val hasBigMatch = powerUpsToSpawn.isNotEmpty() || matches.any { it.size >= 4 } || (isSpecialSwap && combo == 1)
            val comboPitch = SoundManager.computeComboPitch(combo)

            // HIT-STOP (Micro-congelamiento de impacto de 45-70ms con destello blanco en impactos fuertes)
            if (powerUpTriggered || hasBigMatch || combo >= 2) {
                _uiState.update {
                    it.copy(
                        boardState = BoardState.RESOLVING,
                        hitFlashCells = finalDestructionSet
                    )
                }
                delay(if (powerUpTriggered || combo >= 3) 70L else 45L)
                _uiState.update { it.copy(hitFlashCells = emptySet()) }
            }

            // 1. Sonido de combinación con Escalada de Tono (Pitch Escalation)
            when {
                combo >= 2 -> _effects.emit(GameEffect.PlaySound(GameSound.MATCH_COMBO, rate = comboPitch))
                hasBigMatch -> _effects.emit(GameEffect.PlaySound(GameSound.MATCH_SUCCESS_GEM, rate = comboPitch))
                else -> _effects.emit(GameEffect.PlaySound(GameSound.MATCH_TRIPLE, rate = comboPitch))
            }

            // 2. Sonido de explosión de Bomba / Power-Up activado
            if (GamePiecePowerUp.COLOR_BOMB in triggeredPowerUps || (isSpecialSwap && combo == 1)) {
                _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE_RED))
            } else if (triggeredPowerUps.isNotEmpty()) {
                _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE))
            }

            // 3. Sonido de creación/carga de nuevo Power-Up
            if (powerUpsToSpawn.isNotEmpty()) {
                val spawnedTypes = powerUpsToSpawn.map { it.third }.toSet()
                if (GamePiecePowerUp.COLOR_BOMB in spawnedTypes || GamePiecePowerUp.EXPLOSIVE_BOMB in spawnedTypes) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_POWER_FULL, delayMs = 70L))
                } else if (GamePiecePowerUp.LINE_BLASTER in spawnedTypes) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_POWER_RISE, delayMs = 70L))
                }
            }

            // 4. Voz de celebración de Cinthia y burbuja reactiva
            val calloutLabel = computeComboCallout(combo, finalDestructionSet.size, powerUpTriggered)
            if (combo == 2 || (combo >= 4 && combo % 2 == 0) || (combo == 1 && powerUpTriggered)) {
                _effects.emit(GameEffect.PlaySound(GameSound.KNIGHT_CHEER_COMBO, delayMs = 110L))
            }

            // 5. Haptics y Screen Shake escalados según la magnitud del impacto
            if (powerUpTriggered || combo > 1) {
                _effects.emit(GameEffect.ComboHaptic(intensity = minOf(4, combo + (if (powerUpTriggered) 1 else 0))))
            } else {
                _effects.emit(GameEffect.MatchHaptic)
            }

            val shakeIntensity = when {
                GamePiecePowerUp.COLOR_BOMB in triggeredPowerUps || finalDestructionSet.size >= 12 -> 18f
                powerUpTriggered || combo >= 3 -> 12f
                combo == 2 || hasBigMatch -> 10.5f
                else -> 6.0f
            }
            val shakeCycles = if (powerUpTriggered || combo >= 3) 6 else 4
            _effects.emit(GameEffect.ScreenShake(intensityPx = shakeIntensity, cycles = shakeCycles))

            // 6. Emitir explosión de partículas con los colores reales de cada gema y ondas de choque
            val cellColorMap = finalDestructionSet.associateWith { (r, c) ->
                val piece = logicalGrid[r][c]
                if (piece.powerUp == GamePiecePowerUp.COLOR_BOMB) 0xFFFFD700L else piece.type.particleColorHex
            }
            _effects.emit(
                GameEffect.SpawnParticles(
                    ParticleBurstEvent(
                        cellColors = cellColorMap,
                        shockwaveCenters = expansion.shockwaveCenters,
                        lineBlasterRows = expansion.lineBlasterRows,
                        lineBlasterCols = expansion.lineBlasterCols,
                        isColorBombMega = GamePiecePowerUp.COLOR_BOMB in triggeredPowerUps || (isSpecialSwap && combo == 1)
                    )
                )
            )

            // 7. Calcular puntos con multiplicador de cascada amortiguado y escalado por nivel/geometría
            val comboMultiplier = (1.0f + (combo - 1) * 0.22f).coerceAtMost(1.88f)
            val levelProgressionScale = 1.0f + (safeLevel - 1) * 0.21f
            val geometryScale = (64f / levelConfig.boardShape.activeCellCount.coerceAtLeast(40)).coerceIn(1.0f, 1.32f)
            val totalScale = levelProgressionScale * geometryScale
            val rawGemPoints = finalDestructionSet.size * 14f * comboMultiplier
            val rawPowerUpBonus = (if (powerUpTriggered) 40f * maxOf(1, triggeredPowerUps.size) else 0f) +
                (powerUpsToSpawn.size * 30f)
            val points = ((rawGemPoints + rawPowerUpBonus) * totalScale).toInt().coerceAtLeast(15)

            val avgRow = if (finalDestructionSet.isNotEmpty()) {
                finalDestructionSet.map { it.first }.average().toFloat()
            } else 3.5f
            val avgCol = if (finalDestructionSet.isNotEmpty()) {
                finalDestructionSet.map { it.second }.average().toFloat()
            } else 3.5f
            val dominantColor = cellColorMap.values.firstOrNull() ?: 0xFFFFD700L

            val popup = FloatingScorePopup(
                row = avgRow.coerceIn(0.8f, 6.5f),
                col = avgCol.coerceIn(1.0f, 6.0f),
                pointsText = "+$points",
                calloutText = calloutLabel,
                colorHex = if (combo >= 2 || powerUpTriggered) 0xFFFFD700L else dominantColor,
                scaleMultiplier = (1.0f + (combo - 1) * 0.14f + (if (powerUpTriggered) 0.2f else 0f)).coerceAtMost(1.65f)
            )

            val powerUpPositions = powerUpsToSpawn.map { it.first to it.second }.toSet()
            val shrinkingParticles = finalDestructionSet - powerUpPositions

            _uiState.update { state ->
                val nextCoachStep = if (safeLevel == 1) {
                    when {
                        state.score + points >= state.targetScore * 0.7f -> 3
                        state.tutorialCoachStep == 1 -> 2
                        else -> state.tutorialCoachStep
                    }
                } else 0

                state.copy(
                    boardState = BoardState.RESOLVING,
                    score = state.score + points,
                    lastMatchCombo = combo,
                    matchParticles = shrinkingParticles,
                    floatingPopups = (state.floatingPopups + popup).takeLast(5),
                    tutorialCoachStep = nextCoachStep,
                    cinthiaState = if (combo >= 2 || powerUpTriggered || hasBigMatch) CinthiaState.CHEERING else state.cinthiaState,
                    cinthiaSpeech = calloutLabel ?: state.cinthiaSpeech
                )
            }

            viewModelScope.launch {
                delay(950)
                _uiState.update { state ->
                    state.copy(floatingPopups = state.floatingPopups.filterNot { it.id == popup.id })
                }
            }

            if (points >= 100) {
                viewModelScope.launch {
                    playerRepository.addCoins(points / 100)
                }
            }

            delay(115)
            _uiState.update { it.copy(matchParticles = emptySet()) }

            processDestructionForObjectivesAndObstacles(
                destroyedCoords = finalDestructionSet,
                directHitBoxes = powerUpTriggered || isSpecialSwap
            )

            for (coord in finalDestructionSet) {
                if (coord !in powerUpPositions && isCellPlayable(coord.first, coord.second) && !isBoxAt(coord.first, coord.second)) {
                    logicalGrid[coord.first][coord.second] = GamePiece(
                        type = randomType(),
                        id = "EMPTY_${UUID.randomUUID()}",
                        isEmpty = true
                    )
                }
            }

            for (p in powerUpsToSpawn) {
                if (isCellPlayable(p.first, p.second)) {
                    val basePiece = logicalGrid[p.first][p.second]
                    logicalGrid[p.first][p.second] = basePiece.copy(
                        powerUp = p.third,
                        id = UUID.randomUUID().toString(),
                        isEmpty = false,
                        isBlocked = false
                    )
                }
            }

            _uiState.update { it.copy(boardState = BoardState.DROPPING) }
            applyGravity()
            syncUI()
            // Sonido de caída / aterrizaje de gemas
            _effects.emit(GameEffect.PlaySound(GameSound.GEM_LAND, delayMs = 120L))
            delay(185)

            matches = findMatches()
        }

        // Registrar telemetría de misiones diarias
        viewModelScope.launch {
            playerRepository.recordMatchTelemetry(
                matchesMade = totalMatchesThisTurn,
                powerUpsTriggered = totalPowerUpsThisTurn
            )
        }

        if (!hasPossibleMoves()) {
            shuffleBoard()
        }

        checkGameOver()

        // Garantizar SIEMPRE que boardState regrese a IDLE al terminar la resolución,
        // incluso si el jugador perdió, para que al revivir pueda mover fichas de inmediato.
        val wasCheeringDuringTurn = _uiState.value.cinthiaState == CinthiaState.CHEERING
        _uiState.update { state ->
            val nextCinthiaState = when {
                state.isGameWon -> CinthiaState.CHEERING
                state.isGameOver -> CinthiaState.SAD
                wasCheeringDuringTurn && state.movesLeft > 2 -> CinthiaState.CHEERING
                state.movesLeft <= 5 -> CinthiaState.WORRIED
                else -> CinthiaState.IDLE
            }
            val nextSpeech = when {
                state.isGameWon || state.isGameOver -> state.cinthiaSpeech
                state.movesLeft == 1 -> "⚠️ ¡Último movimiento!"
                state.movesLeft in 2..3 && state.objectives.any { !it.isCompleted } -> {
                    val rem = state.objectives.sumOf { it.remaining }
                    if (rem <= 6) "🔥 ¡Faltan solo $rem objetivos!" else null
                }
                else -> null
            }
            state.copy(
                boardState = BoardState.IDLE,
                lastMatchCombo = 0,
                cinthiaState = nextCinthiaState,
                cinthiaSpeech = nextSpeech
            )
        }

        if (wasCheeringDuringTurn && !_uiState.value.isGameWon && !_uiState.value.isGameOver) {
            cheerHoldJob?.cancel()
            cheerHoldJob = viewModelScope.launch {
                delay(520L)
                _uiState.update { st ->
                    if (st.isGameWon || st.isGameOver || st.boardState != BoardState.IDLE) {
                        st
                    } else {
                        st.copy(
                            cinthiaState = if (st.movesLeft <= 5) CinthiaState.WORRIED else CinthiaState.IDLE
                        )
                    }
                }
            }
        }

        if (!_uiState.value.isGameOver && !_uiState.value.isGameWon) {
            scheduleIdleHintTimer()
        }
    }

    internal fun computeComboCallout(combo: Int, destroyedCount: Int, powerUpTriggered: Boolean): String? {
        return when {
            combo >= 5 || destroyedCount >= 16 -> "¡DIVINO! x$combo"
            combo == 4 || destroyedCount >= 12 -> "¡ÉPICO! x$combo"
            combo == 3 || (powerUpTriggered && destroyedCount >= 8) -> "¡INCREÍBLE!${if (combo >= 2) " x$combo" else ""}"
            combo == 2 -> "¡COMBO x2!"
            destroyedCount >= 5 -> "¡MAGNÍFICO!"
            destroyedCount == 4 -> "¡GENIAL!"
            else -> null
        }
    }

    /**
     * Verifica longitudes reales contiguas horizontales y verticales en `matchSet` para determinar
     * qué Power-Up debe generarse (evitando falsos positivos por coordenadas no contiguas).
     */
    internal fun determinePowerUp(matchSet: Set<Pair<Int, Int>>): GamePiecePowerUp {
        var maxHRun = 0
        val byRow = matchSet.groupBy { it.first }
        for ((_, cells) in byRow) {
            val sortedCols = cells.map { it.second }.sorted()
            var currentRun = 1
            for (i in 1 until sortedCols.size) {
                if (sortedCols[i] == sortedCols[i - 1] + 1) {
                    currentRun++
                    if (currentRun > maxHRun) maxHRun = currentRun
                } else {
                    currentRun = 1
                }
            }
            if (sortedCols.isNotEmpty() && maxHRun < 1) maxHRun = 1
        }

        var maxVRun = 0
        val byCol = matchSet.groupBy { it.second }
        for ((_, cells) in byCol) {
            val sortedRows = cells.map { it.first }.sorted()
            var currentRun = 1
            for (i in 1 until sortedRows.size) {
                if (sortedRows[i] == sortedRows[i - 1] + 1) {
                    currentRun++
                    if (currentRun > maxVRun) maxVRun = currentRun
                } else {
                    currentRun = 1
                }
            }
            if (sortedRows.isNotEmpty() && maxVRun < 1) maxVRun = 1
        }

        if (maxHRun >= 5 || maxVRun >= 5) return GamePiecePowerUp.COLOR_BOMB
        if (maxHRun >= 3 && maxVRun >= 3) return GamePiecePowerUp.EXPLOSIVE_BOMB
        if (maxHRun >= 4) return GamePiecePowerUp.ROCKET_H
        if (maxVRun >= 4) return GamePiecePowerUp.ROCKET_V
        // Cuadrado 2x2 estilo Royal Match -> Hélice (Propeller)
        if (matchSet.size == 4) {
            val rs = matchSet.map { it.first }.toSet()
            val cs = matchSet.map { it.second }.toSet()
            if (rs.size == 2 && cs.size == 2 &&
                rs.max() - rs.min() == 1 && cs.max() - cs.min() == 1
            ) {
                return GamePiecePowerUp.PROPELLER
            }
        }

        return GamePiecePowerUp.NONE
    }

    /**
     * Aplica gravedad vertical sobre las casillas activas de cada columna, permitiendo que las gemas
     * atraviesen fosos o puentes intermedios y preservando intactos los huecos de la forma del nivel.
     */
    /**
     * Filtra la generación de gemas nuevas en caída libre (Skyfall Anti-Cascade Dampening)
     * para evitar que caídas fortuitas regalen combinaciones automáticas masivas sin intervención del jugador.
     */
    private fun pickRefillType(targetRow: Int, col: Int, below1: GamePieceType?, below2: GamePieceType?): GamePieceType {
        val pool = levelConfig.activePieceTypes.ifEmpty { GamePieceType.entries }
        val initialPick = pool.random()
        val antiCascadeProb = (0.72f + safeLevel * 0.003f).coerceAtMost(0.82f)
        if (kotlin.random.Random.nextFloat() >= antiCascadeProb) {
            return initialPick
        }

        val forbiddenTypes = mutableSetOf<GamePieceType>()
        if (below1 != null && below1 == below2) {
            forbiddenTypes.add(below1)
        }
        if (col >= 2 && isCellPlayable(targetRow, col - 1) && isCellPlayable(targetRow, col - 2)) {
            val left1 = logicalGrid[targetRow][col - 1]
            val left2 = logicalGrid[targetRow][col - 2]
            if (!left1.isEmpty && !left2.isEmpty && left1.type == left2.type) {
                forbiddenTypes.add(left1.type)
            }
        }
        if (initialPick !in forbiddenTypes) return initialPick
        val filtered = pool.filter { it !in forbiddenTypes }
        return if (filtered.isNotEmpty()) filtered.random() else initialPick
    }

    internal fun applyGravity() {
        for (c in 0 until 8) {
            val fillableRowsDesc = (7 downTo 0).filter { r -> isCellPlayable(r, c) && !isBoxAt(r, c) }
            val survivingPieces = mutableListOf<GamePiece>()
            for (r in fillableRowsDesc) {
                val piece = logicalGrid[r][c]
                if (!piece.isEmpty && !piece.isBlocked && !piece.id.startsWith("EMPTY")) {
                    survivingPieces.add(piece)
                }
            }
            for (idx in fillableRowsDesc.indices) {
                val targetRow = fillableRowsDesc[idx]
                if (idx < survivingPieces.size) {
                    logicalGrid[targetRow][c] = survivingPieces[idx]
                } else {
                    val below1 = if (idx >= 1) logicalGrid[fillableRowsDesc[idx - 1]][c].type else null
                    val below2 = if (idx >= 2) logicalGrid[fillableRowsDesc[idx - 2]][c].type else null
                    val spawnedPiece = GamePiece(type = pickRefillType(targetRow, c, below1, below2))
                    survivingPieces.add(spawnedPiece)
                    logicalGrid[targetRow][c] = spawnedPiece
                }
            }
            for (r in 0 until 8) {
                when {
                    !isCellPlayable(r, c) -> logicalGrid[r][c] = blockedPiece(r, c)
                    isBoxAt(r, c) -> logicalGrid[r][c] = GamePiece(type = GamePieceType.RED, id = "EMPTY_BOX_${r}_${c}", isEmpty = true)
                }
            }
        }
    }

    internal fun findMatches(): List<Set<Pair<Int, Int>>> {
        val horizontalMatches = mutableListOf<Set<Pair<Int, Int>>>()
        for (r in 0 until 8) {
            var c = 0
            while (c < 8) {
                val startPiece = logicalGrid[r][c]
                if (!isCellPlayable(r, c) ||
                    startPiece.isEmpty ||
                    startPiece.isBlocked ||
                    startPiece.id.startsWith("EMPTY") ||
                    startPiece.powerUp == GamePiecePowerUp.COLOR_BOMB
                ) {
                    c++
                    continue
                }
                var count = 1
                while (c + count < 8 && isCellPlayable(r, c + count)) {
                    val nextPiece = logicalGrid[r][c + count]
                    if (!nextPiece.isEmpty &&
                        !nextPiece.isBlocked &&
                        !nextPiece.id.startsWith("EMPTY") &&
                        nextPiece.powerUp != GamePiecePowerUp.COLOR_BOMB &&
                        nextPiece.type == startPiece.type
                    ) {
                        count++
                    } else {
                        break
                    }
                }
                if (count >= 3) {
                    horizontalMatches.add((0 until count).map { r to (c + it) }.toSet())
                    c += count
                } else {
                    c++
                }
            }
        }

        val verticalMatches = mutableListOf<Set<Pair<Int, Int>>>()
        for (c in 0 until 8) {
            var r = 0
            while (r < 8) {
                val startPiece = logicalGrid[r][c]
                if (!isCellPlayable(r, c) ||
                    startPiece.isEmpty ||
                    startPiece.isBlocked ||
                    startPiece.id.startsWith("EMPTY") ||
                    startPiece.powerUp == GamePiecePowerUp.COLOR_BOMB
                ) {
                    r++
                    continue
                }
                var count = 1
                while (r + count < 8 && isCellPlayable(r + count, c)) {
                    val nextPiece = logicalGrid[r + count][c]
                    if (!nextPiece.isEmpty &&
                        !nextPiece.isBlocked &&
                        !nextPiece.id.startsWith("EMPTY") &&
                        nextPiece.powerUp != GamePiecePowerUp.COLOR_BOMB &&
                        nextPiece.type == startPiece.type
                    ) {
                        count++
                    } else {
                        break
                    }
                }
                if (count >= 3) {
                    verticalMatches.add((0 until count).map { (r + it) to c }.toSet())
                    r += count
                } else {
                    r++
                }
            }
        }

        val combined = mutableListOf<MutableSet<Pair<Int, Int>>>()
        val allLines = horizontalMatches + verticalMatches

        for (line in allLines) {
            var found = false
            for (set in combined) {
                if (line.any { it in set }) {
                    set.addAll(line)
                    found = true
                    break
                }
            }
            if (!found) combined.add(line.toMutableSet())
        }

        // Detectar cuadrados 2x2 estilo Royal Match para generar Hélices (Propellers)
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val coords = listOf(r to c, r to (c + 1), (r + 1) to c, (r + 1) to (c + 1))
                if (coords.any { !isCellPlayable(it.first, it.second) || isBoxAt(it.first, it.second) }) continue
                val pieces = coords.map { logicalGrid[it.first][it.second] }
                if (pieces.any { it.isEmpty || it.isBlocked || it.id.startsWith("EMPTY") || it.powerUp == GamePiecePowerUp.COLOR_BOMB }) continue
                val baseType = pieces[0].type
                if (pieces.all { it.type == baseType }) {
                    val sq = coords.toSet()
                    if (combined.none { existing -> sq.all { it in existing } }) {
                        combined.add(sq.toMutableSet())
                    }
                }
            }
        }

        return combined
    }

    private fun hasPossibleMoves(): Boolean {
        return findBestHintMove() != null
    }

    /**
     * En niveles avanzados (Nivel >= 3), la pista por inactividad sugiere una jugada básica de 3 gemas
     * en lugar de regalar siempre la combinación óptima de 4/5 gemas o Power-Ups.
     */
    private fun findIdleHintMove(): Pair<Pair<Int, Int>, Pair<Int, Int>>? {
        if (safeLevel <= 2) return findBestHintMove()
        var fallbackMove: Pair<Pair<Int, Int>, Pair<Int, Int>>? = null
        var bestBasicMove: Pair<Pair<Int, Int>, Pair<Int, Int>>? = null
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (!isCellPlayable(r, c)) continue
                val neighbors = listOfNotNull(
                    if (c + 1 < 8 && isCellPlayable(r, c + 1)) r to (c + 1) else null,
                    if (r + 1 < 8 && isCellPlayable(r + 1, c)) (r + 1) to c else null
                )
                for ((nr, nc) in neighbors) {
                    val weight = evaluateSwapWeight(r, c, nr, nc)
                    if (weight > 0) {
                        if (fallbackMove == null) fallbackMove = (r to c) to (nr to nc)
                        if (weight == 3) {
                            bestBasicMove = (r to c) to (nr to nc)
                            break
                        }
                    }
                }
                if (bestBasicMove != null) break
            }
            if (bestBasicMove != null) break
        }
        return bestBasicMove ?: fallbackMove
    }

    /**
     * Busca la mejor jugada disponible en el tablero para el sistema de Pistas Automáticas (Idle Hints),
     * priorizando combinaciones de 4+, combinaciones de Power-Ups o uso de Color Bomb.
     */
    internal fun findBestHintMove(): Pair<Pair<Int, Int>, Pair<Int, Int>>? {
        var bestMove: Pair<Pair<Int, Int>, Pair<Int, Int>>? = null
        var bestWeight = 0

        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (!isCellPlayable(r, c)) continue
                val neighbors = listOfNotNull(
                    if (c + 1 < 8 && isCellPlayable(r, c + 1)) r to (c + 1) else null,
                    if (r + 1 < 8 && isCellPlayable(r + 1, c)) (r + 1) to c else null
                )
                for ((nr, nc) in neighbors) {
                    val weight = evaluateSwapWeight(r, c, nr, nc)
                    if (weight > bestWeight) {
                        bestWeight = weight
                        bestMove = (r to c) to (nr to nc)
                    }
                }
            }
        }
        return bestMove
    }

    private fun evaluateSwapWeight(r1: Int, c1: Int, r2: Int, c2: Int): Int {
        if (!isCellPlayable(r1, c1) || !isCellPlayable(r2, c2)) return 0
        if (isBoxAt(r1, c1) || isBoxAt(r2, c2)) return 0
        val p1 = logicalGrid[r1][c1]
        val p2 = logicalGrid[r2][c2]
        if (p1.isEmpty || p2.isEmpty || p1.isBlocked || p2.isBlocked) return 0

        if (p1.powerUp == GamePiecePowerUp.COLOR_BOMB || p2.powerUp == GamePiecePowerUp.COLOR_BOMB) {
            return 100
        }
        if (p1.powerUp != GamePiecePowerUp.NONE && p2.powerUp != GamePiecePowerUp.NONE) {
            return 90
        }

        logicalGrid[r1][c1] = p2
        logicalGrid[r2][c2] = p1

        val matches = findMatches()
        val totalMatched = matches.sumOf { it.size }

        logicalGrid[r1][c1] = p1
        logicalGrid[r2][c2] = p2

        return totalMatched
    }

    private suspend fun shuffleBoard() {
        _uiState.update {
            it.copy(
                boardState = BoardState.SHUFFLING,
                cinthiaSpeech = "🔄 ¡Barajando gemas!"
            )
        }
        delay(420)

        val playableCoords = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until 8) {
            for (c in 0 until 8) {
                if (isCellPlayable(r, c) && !isBoxAt(r, c) && !logicalGrid[r][c].isEmpty) {
                    playableCoords.add(r to c)
                }
            }
        }

        var attempts = 0
        do {
            attempts++
            if (attempts <= 25) {
                val pieces = playableCoords.map { (r, c) -> logicalGrid[r][c] }.shuffled()
                for (i in playableCoords.indices) {
                    val (r, c) = playableCoords[i]
                    logicalGrid[r][c] = pieces[i]
                }
            } else {
                // Fallback seguro si los colores actuales no permiten jugada sin match inicial
                for ((r, c) in playableCoords) {
                    val existingPowerUp = logicalGrid[r][c].powerUp
                    logicalGrid[r][c] = GamePiece(
                        type = randomType(),
                        powerUp = existingPowerUp
                    )
                }
            }
        } while ((findMatches().isNotEmpty() || !hasPossibleMoves()) && attempts < 50)

        syncUI()
        _effects.emit(GameEffect.PlaySound(GameSound.GEM_LAND))
    }

    private suspend fun checkGameOver() {
        val currentState = _uiState.value
        val allObjectivesDone = objectiveProgressList.isNotEmpty() && objectiveProgressList.all { it.isCompleted }
        val wonByScoreFallback = objectiveProgressList.isEmpty() && currentState.score >= currentState.targetScore
        if ((allObjectivesDone || wonByScoreFallback) && !currentState.isGameWon) {
            idleHintJob?.cancel()

            val playableCoords = mutableListOf<Pair<Int, Int>>()
            for (r in 0 until 8) {
                for (c in 0 until 8) {
                    if (isCellPlayable(r, c)) playableCoords.add(r to c)
                }
            }

            // BONUS FINALE: Convertir movimientos restantes en puntos extra con celebración jugosa
            var bonusScore = 0
            val movesToConvert = _uiState.value.movesLeft
            if (movesToConvert > 0) {
                _uiState.update {
                    it.copy(
                        boardState = BoardState.BONUS_FINALE,
                        cinthiaState = CinthiaState.CHEERING,
                        cinthiaSpeech = "🎉 ¡BONUS DE MOVIMIENTOS!"
                    )
                }
                for (step in 1..movesToConvert) {
                    val stepPoints = (30 * (1.0f + (safeLevel - 1) * 0.12f)).toInt()
                    bonusScore += stepPoints
                    val pitch = (1.0f + step * 0.06f).coerceIn(1.0f, 1.85f)
                    _effects.emit(GameEffect.PlaySound(GameSound.MATCH_SUCCESS_GEM, rate = pitch, volume = 0.75f))
                    _effects.emit(GameEffect.SwipeHaptic)

                    val (randomRow, randomCol) = if (playableCoords.isNotEmpty()) {
                        playableCoords.random()
                    } else {
                        3 to 3
                    }
                    val popup = FloatingScorePopup(
                        row = randomRow.toFloat(),
                        col = randomCol.toFloat(),
                        pointsText = "+$stepPoints",
                        calloutText = if (step == 1) "¡BONUS!" else null,
                        colorHex = 0xFFFFD700L,
                        scaleMultiplier = 1.15f
                    )
                    _uiState.update { st ->
                        st.copy(
                            movesLeft = maxOf(0, st.movesLeft - 1),
                            score = st.score + stepPoints,
                            bonusMovesScore = bonusScore,
                            floatingPopups = (st.floatingPopups + popup).takeLast(5)
                        )
                    }
                    delay(110L)
                }
                delay(280L)
            }

            val finalState = _uiState.value
            val target = finalState.targetScore
            val score = finalState.score
            val stars = when {
                score >= (target * 1.9).toInt() -> 3
                score >= (target * 1.45).toInt() -> 2
                else -> 1
            }
            val streakBonusCoins = minOf(75, (finalState.winStreak + 1) * 15)
            val coinReward = 50 + stars * 25 + streakBonusCoins

            viewModelScope.launch {
                playerRepository.completeLevelAndUnlockNext(safeLevel, stars)
                playerRepository.addCoins(coinReward)
            }

            _uiState.update {
                it.copy(
                    isGameWon = true,
                    isGameOver = true,
                    boardState = BoardState.IDLE,
                    selectedCell = null,
                    hintCells = emptySet(),
                    tutorialCoachStep = 0,
                    cinthiaState = CinthiaState.CHEERING,
                    cinthiaSpeech = "👑 ¡Victoria Real!",
                    earnedStars = stars,
                    earnedCoinsReward = coinReward,
                    doubleCoinsClaimed = false,
                    winStreak = it.winStreak + 1
                )
            }

            // Secuencia de sonidos de Victoria, Público, Cinthia y Medalla (Bronce/Plata/Oro)
            viewModelScope.launch {
                _effects.emit(GameEffect.PlaySound(GameSound.GAME_WON))
                _effects.emit(GameEffect.PlaySound(GameSound.CROWD_VICTORY, delayMs = 250L))
                _effects.emit(GameEffect.PlaySound(GameSound.KNIGHT_CHEER_VICTORY, delayMs = 550L))
                val awardSound = when (stars) {
                    3 -> GameSound.AWARD_GOLD
                    2 -> GameSound.AWARD_SILVER
                    else -> GameSound.AWARD_BRONZE
                }
                _effects.emit(GameEffect.PlaySound(awardSound, delayMs = 950L))
            }
        } else if (currentState.movesLeft <= 0 && !currentState.isGameOver) {
            idleHintJob?.cancel()
            streakAtRiskOnLoss = currentState.winStreak
            if (streakAtRiskOnLoss > 0) {
                viewModelScope.launch {
                    playerRepository.resetWinStreak()
                }
            }
            _uiState.update {
                it.copy(
                    isGameOver = true,
                    boardState = BoardState.IDLE,
                    activeBooster = null,
                    selectedCell = null,
                    hintCells = emptySet(),
                    invalidSwapCells = emptySet(),
                    hitFlashCells = emptySet(),
                    matchParticles = emptySet(),
                    cinthiaState = CinthiaState.SAD,
                    cinthiaSpeech = "💔 ¡Estuvimos tan cerca!"
                )
            }
            // Secuencia de sonidos de Derrota y Público
            viewModelScope.launch {
                _effects.emit(GameEffect.PlaySound(GameSound.GAME_LOST))
                _effects.emit(GameEffect.PlaySound(GameSound.CROWD_DEFEAT, delayMs = 300L))
            }
        } else if (currentState.movesLeft in 1..5 && !currentState.isGameOver) {
            val wasAlreadyWorried = currentState.cinthiaState == CinthiaState.WORRIED
            _uiState.update { it.copy(cinthiaState = CinthiaState.WORRIED) }

            viewModelScope.launch {
                if (currentState.movesLeft == 1) {
                    _effects.emit(GameEffect.PlaySound(GameSound.TIMER_COUNT_FINAL))
                } else {
                    _effects.emit(GameEffect.PlaySound(GameSound.TIMER_COUNT))
                    if (!wasAlreadyWorried && currentState.movesLeft == 5) {
                        _effects.emit(GameEffect.PlaySound(GameSound.KNIGHT_CHEER_KEEP_GOING, delayMs = 250L))
                    }
                }
            }
        }
    }

    fun claimDoubleCoinsReward() {
        val state = _uiState.value
        if (!state.isGameWon || state.doubleCoinsClaimed || state.earnedCoinsReward <= 0) return

        _uiState.update { it.copy(doubleCoinsClaimed = true) }
        viewModelScope.launch {
            _effects.emit(GameEffect.PlaySound(GameSound.KNIGHT_CHEER_COMBO))
            playerRepository.addCoins(state.earnedCoinsReward)
        }
    }

    /**
     * Otorga el bono del Intersticial Bonificado durante transiciones entre niveles.
     */
    fun grantTransitionBlessingCoins(bonusCoins: Int = 60) {
        if (bonusCoins <= 0) return
        viewModelScope.launch {
            _effects.emit(GameEffect.PlaySound(GameSound.AWARD_GOLD))
            playerRepository.addCoins(bonusCoins)
        }
    }

    /**
     * Revive al jugador otorgando `+count` movimientos extra y desbloqueando inmediatamente
     * el tablero en `BoardState.IDLE` para que pueda seguir haciendo movimientos sin bloqueos.
     */
    fun addRewardMoves(count: Int) {
        if (count <= 0) return
        idleHintJob?.cancel()
        val restoredStreak = maxOf(_uiState.value.winStreak, streakAtRiskOnLoss)
        streakAtRiskOnLoss = 0

        _uiState.update {
            it.copy(
                movesLeft = maxOf(0, it.movesLeft) + count,
                isGameOver = false,
                isGameWon = false,
                boardState = BoardState.IDLE,
                activeBooster = null,
                selectedCell = null,
                hintCells = emptySet(),
                invalidSwapCells = emptySet(),
                hitFlashCells = emptySet(),
                matchParticles = emptySet(),
                lastMatchCombo = 0,
                winStreak = restoredStreak,
                cinthiaState = CinthiaState.CHEERING,
                cinthiaSpeech = "💪 ¡+$count movimientos extra!"
            )
        }
        viewModelScope.launch {
            if (restoredStreak > 0) {
                playerRepository.restoreWinStreak(restoredStreak)
            }
            _effects.emit(GameEffect.PlaySound(GameSound.KNIGHT_CHEER_KEEP_GOING))
            if (!hasPossibleMoves()) {
                shuffleBoard()
                _uiState.update { it.copy(boardState = BoardState.IDLE) }
            }
            scheduleIdleHintTimer()
        }
    }

    /**
     * Permite continuar con +5 movimientos usando monedas (80 🪙) cuando el jugador está en zona Near-Miss
     * y quiere salvar su Racha de Victorias.
     */
    fun continueWithCoins(cost: Int = 80, extraMoves: Int = 5) {
        viewModelScope.launch {
            val spent = playerRepository.spendCoins(cost)
            if (spent) {
                addRewardMoves(extraMoves)
            } else {
                _effects.emit(GameEffect.PlaySound(GameSound.TILE_INVALID))
                _effects.emit(GameEffect.InvalidMoveHaptic)
            }
        }
    }

    /**
     * Reinicia el nivel actual al instante sin obligar al jugador a volver al Mapa de Mundos.
     */
    fun breakWinStreakOnQuit() {
        streakAtRiskOnLoss = 0
        viewModelScope.launch {
            playerRepository.resetWinStreak()
            _uiState.update { it.copy(winStreak = 0, streakStarterCount = 0) }
        }
    }

    fun retryLevel() {
        idleHintJob?.cancel()
        streakAtRiskOnLoss = 0
        viewModelScope.launch {
            allowPreLevelBoostersOnInit = false
            playerRepository.resetWinStreak()
            initializeBoard()
            _uiState.update {
                it.copy(
                    score = 0,
                    movesLeft = levelConfig.moves,
                    hasMadeMove = false,
                    boardState = BoardState.IDLE,
                    isGameOver = false,
                    isGameWon = false,
                    cinthiaState = CinthiaState.IDLE,
                    cinthiaSpeech = "⚔️ ¡Nuevo intento!",
                    lastMatchCombo = 0,
                    matchParticles = emptySet(),
                    hitFlashCells = emptySet(),
                    selectedCell = null,
                    hintCells = emptySet(),
                    invalidSwapCells = emptySet(),
                    floatingPopups = emptyList(),
                    activeBooster = null,
                    earnedStars = 0,
                    earnedCoinsReward = 0,
                    bonusMovesScore = 0,
                    doubleCoinsClaimed = false,
                    winStreak = 0,
                    streakStarterCount = 0
                )
            }
            _effects.emit(GameEffect.PlaySound(GameSound.GEM_LAND))
            scheduleIdleHintTimer()
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { playerRepository.setSoundEnabled(enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { playerRepository.setHapticsEnabled(enabled) }
    }

    fun toggleReducedMotion(enabled: Boolean) {
        viewModelScope.launch { playerRepository.setReducedMotion(enabled) }
    }

    fun cancelActiveBooster() {
        if (_uiState.value.boardState == BoardState.WAITING_FOR_BOOSTER_TARGET) {
            _uiState.update {
                it.copy(
                    activeBooster = null,
                    boardState = BoardState.IDLE
                )
            }
            viewModelScope.launch {
                _effects.emit(GameEffect.PlaySound(GameSound.TILE_DESELECT))
                scheduleIdleHintTimer()
            }
        }
    }

    fun onBoosterSelected(type: BoosterType) {
        val currentState = _uiState.value
        if (currentState.boardState != BoardState.IDLE && currentState.boardState != BoardState.WAITING_FOR_BOOSTER_TARGET) return
        if (currentState.isGameOver || currentState.isGameWon) return

        clearInteractionOverlays()
        if (currentState.activeBooster == type) {
            cancelActiveBooster()
            return
        }

        val count = currentState.boosterInventory[type] ?: 0
        if (count > 0) {
            if (type == BoosterType.SHUFFLE) {
                viewModelScope.launch {
                    _effects.emit(GameEffect.PlaySound(GameSound.TILE_SELECT))
                    playerRepository.updateBoosterCount(BoosterType.SHUFFLE, -1)
                    shuffleBoard()
                    val matches = findMatches()
                    if (matches.isNotEmpty()) {
                        resolveMatches(matches)
                    } else {
                        _uiState.update { it.copy(boardState = BoardState.IDLE) }
                        scheduleIdleHintTimer()
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        activeBooster = type,
                        boardState = BoardState.WAITING_FOR_BOOSTER_TARGET
                    )
                }
                viewModelScope.launch {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_POWER_RISE))
                }
            }
        } else {
            viewModelScope.launch {
                _effects.emit(GameEffect.PlaySound(GameSound.TILE_INVALID))
                _effects.emit(GameEffect.InvalidMoveHaptic)
            }
        }
    }

    /**
     * Soporta tanto el uso de Boosters como el control Tap-to-Select / Tap-to-Swap
     * para maximizar la precisión y responsividad táctil (Real-Time Control de Steve Swink).
     */
    fun onPieceTapped(row: Int, col: Int) {
        if (!isCellPlayable(row, col)) return
        val state = _uiState.value
        if (state.isGameWon || state.isGameOver) return
        if (logicalGrid[row][col].isEmpty || logicalGrid[row][col].isBlocked) return

        // Caso 1: Aplicar Booster activo sobre la celda tocada
        if (state.boardState == BoardState.WAITING_FOR_BOOSTER_TARGET && state.activeBooster != null) {
            viewModelScope.launch {
                val booster = state.activeBooster
                _effects.emit(GameEffect.PlaySound(GameSound.TILE_SELECT))
                _uiState.update { it.copy(activeBooster = null, boardState = BoardState.RESOLVING) }

                val affected = mutableSetOf<Pair<Int, Int>>()
                when (booster) {
                    BoosterType.HAMMER -> {
                        if (isCellPlayable(row, col)) affected.add(row to col)
                    }
                    BoosterType.ARROW -> {
                        for (c in 0 until 8) {
                            if (isCellPlayable(row, c)) affected.add(row to c)
                        }
                    }
                    BoosterType.CANNON -> {
                        for (r in 0 until 8) {
                            if (isCellPlayable(r, col)) affected.add(r to col)
                        }
                    }
                    BoosterType.DYNAMITE -> {
                        for (r in (row - 1)..(row + 1)) {
                            for (c in (col - 1)..(col + 1)) {
                                if (isCellPlayable(r, c)) affected.add(r to c)
                            }
                        }
                    }
                    else -> {}
                }

                if (affected.isNotEmpty()) {
                    playerRepository.updateBoosterCount(booster, -1)
                    destroyPieces(affected, boosterUsed = booster)
                } else {
                    _uiState.update { it.copy(boardState = BoardState.IDLE) }
                    scheduleIdleHintTimer()
                }
            }
            return
        }

        // Caso 2: Tap-to-Select y Tap-to-Swap en estado IDLE
        if (state.boardState == BoardState.IDLE) {
            val currentSelected = state.selectedCell
            val tappedPiece = logicalGrid[row][col]
            // Estilo Royal Match: tocar directamente un Power-Up (salvo Bola de Luz) lo activa al instante
            if (currentSelected == null && !isBoxAt(row, col) &&
                tappedPiece.powerUp != GamePiecePowerUp.NONE &&
                tappedPiece.powerUp != GamePiecePowerUp.COLOR_BOMB
            ) {
                clearInteractionOverlays()
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            movesLeft = maxOf(0, it.movesLeft - 1),
                            boardState = BoardState.RESOLVING
                        )
                    }
                    resolveMatches(
                        initialMatches = listOf(setOf(row to col)),
                        swapOrigin = row to col
                    )
                }
                return
            }
            if (currentSelected == null) {
                _uiState.update {
                    it.copy(
                        selectedCell = row to col,
                        hintCells = emptySet()
                    )
                }
                viewModelScope.launch {
                    _effects.emit(GameEffect.PlaySound(GameSound.TILE_SELECT))
                    _effects.emit(GameEffect.SwipeHaptic)
                }
                scheduleIdleHintTimer()
            } else if (currentSelected == (row to col)) {
                _uiState.update { it.copy(selectedCell = null) }
                viewModelScope.launch {
                    _effects.emit(GameEffect.PlaySound(GameSound.TILE_DESELECT))
                }
                scheduleIdleHintTimer()
            } else {
                val manhattan = abs(currentSelected.first - row) + abs(currentSelected.second - col)
                if (manhattan == 1) {
                    clearInteractionOverlays()
                    viewModelScope.launch {
                        processMove(currentSelected.first, currentSelected.second, row, col)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            selectedCell = row to col,
                            hintCells = emptySet()
                        )
                    }
                    viewModelScope.launch {
                        _effects.emit(GameEffect.PlaySound(GameSound.TILE_SELECT))
                        _effects.emit(GameEffect.SwipeHaptic)
                    }
                    scheduleIdleHintTimer()
                }
            }
        }
    }

    private suspend fun destroyPieces(
        coords: Set<Pair<Int, Int>>,
        boosterUsed: BoosterType? = null
    ) {
        val expansion = expandWithPowerUps(coords)
        val finalDestructionSet = expansion.finalCoords
        val triggeredPowerUps = expansion.triggeredPowerUps
        val powerUpTriggered = triggeredPowerUps.isNotEmpty()

        // Hit-Stop y Flash de impacto en uso de Booster
        _uiState.update { it.copy(hitFlashCells = finalDestructionSet) }
        delay(65L)
        _uiState.update { it.copy(hitFlashCells = emptySet()) }

        when (boosterUsed) {
            BoosterType.HAMMER -> {
                _effects.emit(GameEffect.PlaySound(GameSound.MATCH_STONE))
                if (GamePiecePowerUp.COLOR_BOMB in triggeredPowerUps) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE_RED, delayMs = 80L))
                } else if (powerUpTriggered) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE, delayMs = 80L))
                }
            }
            BoosterType.DYNAMITE -> {
                if (GamePiecePowerUp.COLOR_BOMB in triggeredPowerUps) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE_RED))
                } else {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE))
                }
            }
            else -> {
                if (GamePiecePowerUp.COLOR_BOMB in triggeredPowerUps) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE_RED))
                } else if (powerUpTriggered) {
                    _effects.emit(GameEffect.PlaySound(GameSound.BOMB_EXPLODE))
                }
            }
        }

        if (powerUpTriggered || boosterUsed == BoosterType.DYNAMITE) {
            _effects.emit(GameEffect.ComboHaptic(intensity = 3))
        } else {
            _effects.emit(GameEffect.MatchHaptic)
        }
        _effects.emit(
            GameEffect.ScreenShake(
                intensityPx = if (boosterUsed == BoosterType.DYNAMITE || powerUpTriggered) 15f else 9f,
                cycles = 5
            )
        )

        val cellColorMap = finalDestructionSet.associateWith { (r, c) ->
            logicalGrid[r][c].type.particleColorHex
        }
        _effects.emit(
            GameEffect.SpawnParticles(
                ParticleBurstEvent(
                    cellColors = cellColorMap,
                    shockwaveCenters = expansion.shockwaveCenters + listOfNotNull(coords.firstOrNull()),
                    lineBlasterRows = expansion.lineBlasterRows,
                    lineBlasterCols = expansion.lineBlasterCols
                )
            )
        )

        val points = finalDestructionSet.size * 25 + (if (powerUpTriggered) 80 else 0)
        val center = coords.firstOrNull() ?: (3 to 3)
        val popup = FloatingScorePopup(
            row = center.first.toFloat(),
            col = center.second.toFloat(),
            pointsText = "+$points",
            calloutText = if (boosterUsed == BoosterType.DYNAMITE) "💥 ¡BOOM!" else "🔨 ¡GOLPE!",
            colorHex = 0xFFFFD700L,
            scaleMultiplier = 1.25f
        )

        _uiState.update {
            it.copy(
                score = it.score + points,
                matchParticles = finalDestructionSet,
                floatingPopups = (it.floatingPopups + popup).takeLast(5),
                cinthiaState = CinthiaState.CHEERING
            )
        }

        viewModelScope.launch {
            delay(950)
            _uiState.update { state ->
                state.copy(floatingPopups = state.floatingPopups.filterNot { it.id == popup.id })
            }
        }

        viewModelScope.launch {
            playerRepository.recordMatchTelemetry(matchesMade = 1, powerUpsTriggered = 1)
        }

        if (points >= 100) {
            viewModelScope.launch {
                playerRepository.addCoins(points / 100)
            }
        }

        delay(180)
        _uiState.update { it.copy(matchParticles = emptySet()) }

        processDestructionForObjectivesAndObstacles(finalDestructionSet, directHitBoxes = true)
        for (coord in finalDestructionSet) {
            if (isCellPlayable(coord.first, coord.second) && !isBoxAt(coord.first, coord.second)) {
                logicalGrid[coord.first][coord.second] = GamePiece(
                    type = randomType(),
                    id = "EMPTY_${UUID.randomUUID()}",
                    isEmpty = true
                )
            }
        }

        _uiState.update { it.copy(boardState = BoardState.DROPPING) }
        applyGravity()
        syncUI()
        _effects.emit(GameEffect.PlaySound(GameSound.GEM_LAND, delayMs = 120L))
        delay(270)

        val matches = findMatches()
        if (matches.isNotEmpty()) {
            resolveMatches(matches)
        } else {
            if (!hasPossibleMoves()) {
                shuffleBoard()
            }
            checkGameOver()
            _uiState.update { it.copy(boardState = BoardState.IDLE) }
            if (!_uiState.value.isGameOver && !_uiState.value.isGameWon) {
                cheerHoldJob?.cancel()
                cheerHoldJob = viewModelScope.launch {
                    delay(520L)
                    _uiState.update { st ->
                        if (st.isGameWon || st.isGameOver || st.boardState != BoardState.IDLE) {
                            st
                        } else {
                            st.copy(
                                cinthiaState = if (st.movesLeft <= 5) CinthiaState.WORRIED else CinthiaState.IDLE
                            )
                        }
                    }
                }
                scheduleIdleHintTimer()
            }
        }
    }

    companion object {
        private const val IDLE_HINT_DELAY_MS = 8000L
    }

    class Factory(
        private val playerRepository: PlayerRepository,
        private val selectedLevel: Int = 1,
        private val preLevelBoosters: Set<GamePiecePowerUp> = emptySet()
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return GameViewModel(playerRepository, selectedLevel, preLevelBoosters) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
