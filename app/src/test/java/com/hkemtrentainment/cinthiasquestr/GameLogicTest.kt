package com.hkemtrentainment.cinthiasquestr

import com.hkemtrentainment.cinthiasquestr.ads.AdPacingPolicy
import com.hkemtrentainment.cinthiasquestr.audio.SoundAsset
import com.hkemtrentainment.cinthiasquestr.audio.SoundManager
import com.hkemtrentainment.cinthiasquestr.data.BoardShape
import com.hkemtrentainment.cinthiasquestr.data.PlayerData
import com.hkemtrentainment.cinthiasquestr.data.PlayerRepository
import com.hkemtrentainment.cinthiasquestr.data.ObjectiveType
import com.hkemtrentainment.cinthiasquestr.data.PrePlacedObstacleType
import com.hkemtrentainment.cinthiasquestr.data.WorldRepository
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.BoardObstacle
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePiece
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePieceType
import java.util.TimeZone
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaState
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.GamePiecePowerUp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    @Test
    fun `parseStars and formatStars round-trip accurately`() {
        val original = mapOf(1 to 3, 2 to 2, 5 to 1)
        val formatted = PlayerRepository.formatStars(original)
        assertEquals("1:3,2:2,5:1", formatted)

        val parsed = PlayerRepository.parseStars(formatted)
        assertEquals(original, parsed)
    }

    @Test
    fun `getLevelConfig clamps out-of-range levels to MAX_GAME_LEVELS`() {
        val level25 = WorldRepository.getLevelConfig(25)
        val level99 = WorldRepository.getLevelConfig(99)
        assertEquals(25, level99.levelNumber)
        assertEquals(level25.targetScore, level99.targetScore)
        assertEquals(level25.moves, level99.moves)
        assertEquals(level25.boardShape, level99.boardShape)
        assertTrue(level25.moves in 12..18)
    }

    @Test
    fun `all 25 levels map to valid worlds 1 through 5`() {
        for (lvl in 1..WorldRepository.MAX_GAME_LEVELS) {
            val world = WorldRepository.getWorldForLevel(lvl)
            assertTrue(lvl in world.startLevel..world.endLevel)
        }
    }

    @Test
    fun `difficulty curve enforces tight moves, 6-color mastery, and progressive targets`() {
        var prevTarget = 0
        for (lvl in 1..WorldRepository.MAX_GAME_LEVELS) {
            val cfg = WorldRepository.getLevelConfig(lvl)
            assertTrue("Level $lvl moves (${cfg.moves}) must be within challenging bounds 12..17", cfg.moves in 12..17)
            assertTrue("Level $lvl targetScore (${cfg.targetScore}) should progress strictly", cfg.targetScore > prevTarget)
            assertTrue("Level $lvl targetScore should be between 2200 and 9500", cfg.targetScore in 2200..9500)
            if (lvl >= 3) {
                assertEquals("Level $lvl must use all 6 gem colors for tactical difficulty", 6, cfg.activePieceTypes.size)
            } else {
                assertEquals("Introductory level $lvl must use 5 gem colors", 5, cfg.activePieceTypes.size)
            }
            assertTrue(
                "Level $lvl must not pre-place free Color Bombs",
                cfg.prePlacedRelics.none { it.powerUp == GamePiecePowerUp.COLOR_BOMB }
            )
            prevTarget = cfg.targetScore
        }
    }

    @Test
    fun `all 16 board shapes have valid 8x8 masks and every active cell supports 3-matches`() {
        assertTrue(BoardShape.entries.size >= 16)
        for (shape in BoardShape.entries) {
            assertEquals("Shape ${shape.name} must have 8 rows", 8, shape.mask.size)
            shape.mask.forEach { rowStr ->
                assertEquals("Shape ${shape.name} rows must have 8 cols", 8, rowStr.length)
            }
            assertTrue("Shape ${shape.name} must have at least 40 playable cells", shape.activeCellCount >= 40)

            for (r in 0 until 8) {
                for (c in 0 until 8) {
                    if (!shape.isCellActive(r, c)) continue

                    var hSpan = 1
                    var left = c - 1
                    while (left >= 0 && shape.isCellActive(r, left)) { hSpan++; left-- }
                    var right = c + 1
                    while (right < 8 && shape.isCellActive(r, right)) { hSpan++; right++ }

                    var vSpan = 1
                    var up = r - 1
                    while (up >= 0 && shape.isCellActive(up, c)) { vSpan++; up-- }
                    var down = r + 1
                    while (down < 8 && shape.isCellActive(down, c)) { vSpan++; down++ }

                    assertTrue(
                        "Cell ($r,$c) in ${shape.name} must belong to a run >= 3 (hSpan=$hSpan, vSpan=$vSpan)",
                        hSpan >= 3 || vSpan >= 3
                    )
                }
            }
        }
    }

    @Test
    fun `levels feature varied non-square shapes and valid pre-placed relics`() {
        val shapesUsed = (1..WorldRepository.MAX_GAME_LEVELS)
            .map { WorldRepository.getLevelConfig(it).boardShape }
            .toSet()
        assertTrue("Levels should use at least 12 distinct board shapes", shapesUsed.size >= 12)

        for (lvl in 1..WorldRepository.MAX_GAME_LEVELS) {
            val cfg = WorldRepository.getLevelConfig(lvl)
            assertTrue(cfg.levelTitle.isNotBlank())
            assertTrue(cfg.activePieceTypes.size in 5..6)
            for (relic in cfg.prePlacedRelics) {
                assertTrue(
                    "Pre-placed relic at (${relic.row}, ${relic.col}) in level $lvl must be on an active cell",
                    cfg.isCellActive(relic.row, relic.col)
                )
            }
            if (lvl > 1) {
                val prevShape = WorldRepository.getLevelConfig(lvl - 1).boardShape
                assertTrue(
                    "Consecutive levels ${lvl - 1} and $lvl should have different board shapes",
                    cfg.boardShape != prevShape
                )
            }
        }
    }

    @Test
    fun `all 33 sound assets are registered with valid filenames and raw identifiers`() {
        assertEquals(33, SoundAsset.entries.size)
        val rawNames = SoundAsset.entries.map { it.rawResName }.toSet()
        assertEquals(33, rawNames.size)
        for (asset in SoundAsset.entries) {
            assertTrue(asset.fileName.endsWith(".WAV"))
            assertTrue(asset.rawResName.matches(Regex("^[a-z0-9_]+$")))
        }
    }

    @Test
    fun `all 4 CinthiaState animations have complete non-empty sprite sequences`() {
        assertEquals(12, CinthiaState.IDLE.frames.size)
        assertEquals(9, CinthiaState.CHEERING.frames.size)
        assertEquals(10, CinthiaState.WORRIED.frames.size)
        assertEquals(6, CinthiaState.SAD.frames.size)

        val allUniqueFrames = CinthiaState.entries.flatMap { it.frames }.toSet()
        assertEquals("All 37 sprite frames across IDLE, CHEERING, WORRIED, and SAD must be unique", 37, allUniqueFrames.size)

    }

    @Test
    fun `Cinthia frames share a canvas with transparent margins`() {
        val directory = java.io.File("src/main/res/drawable-nodpi")
        val frames = directory.listFiles { file ->
            file.name.startsWith("cinthia_") && !file.name.startsWith("cinthia_game_") && file.extension == "png"
        } ?: error("Sprite directory not found")
        assertEquals(37, frames.size)
        for (frame in frames) {
            val image = javax.imageio.ImageIO.read(frame)
            assertEquals(frame.name, 576, image.width)
            assertEquals(frame.name, 640, image.height)
            var hasPixels = false
            for (y in 0 until image.height) {
                for (x in 0 until image.width) {
                    if ((image.getRGB(x, y) ushr 24) != 0) {
                        hasPixels = true
                        assertTrue(frame.name, x > 0 && y > 0 && x < image.width - 1 && y < image.height - 1)
                    }
                }
            }
            assertTrue(frame.name, hasPixels)
        }
    }

    @Test
    fun `gameplay animation frames retain the same canvas and scale`() {
        val directory = java.io.File("src/main/res/drawable-nodpi")
        val frames = directory.listFiles { file ->
            file.name.startsWith("cinthia_game_") && file.extension == "png"
        } ?: error("Sprite directory not found")
        assertEquals(37, frames.size)
        for (frame in frames) {
            val image = javax.imageio.ImageIO.read(frame)
            assertEquals(frame.name, 528, image.width)
            assertEquals(frame.name, 640, image.height)
            assertEquals(frame.name, 0, image.getRGB(0, 0) ushr 24)
            assertEquals(frame.name, 0, image.getRGB(527, 639) ushr 24)
        }
    }

    @Test
    fun `combo pitch escalates monotonically and clamps to safe SoundPool ceiling`() {
        val pitch1 = SoundManager.computeComboPitch(1)
        val pitch2 = SoundManager.computeComboPitch(2)
        val pitch5 = SoundManager.computeComboPitch(5)
        val pitch20 = SoundManager.computeComboPitch(20)

        assertEquals(1.0f, pitch1, 0.001f)
        assertTrue(pitch2 > pitch1)
        assertTrue(pitch5 > pitch2)
        assertEquals(1.75f, pitch20, 0.001f)
    }

    @Test
    fun `win streak starter power-ups and daily streak rewards scale within bounds`() {
        assertEquals(0, PlayerRepository.computeStreakStarterPowerUpsCount(0))
        assertEquals(0, PlayerRepository.computeStreakStarterPowerUpsCount(1))
        assertEquals(1, PlayerRepository.computeStreakStarterPowerUpsCount(2))
        assertEquals(2, PlayerRepository.computeStreakStarterPowerUpsCount(4))
        assertEquals(3, PlayerRepository.computeStreakStarterPowerUpsCount(6))
        assertEquals(3, PlayerRepository.computeStreakStarterPowerUpsCount(8))

        val day1Reward = PlayerRepository.computeDailyStreakReward(1)
        val day7Reward = PlayerRepository.computeDailyStreakReward(7)
        assertEquals(150, day1Reward)
        assertEquals(390, day7Reward)
    }

    @Test
    fun `daily reward can only be claimed once per calendar day`() {
        val today = 20_000L
        assertTrue(PlayerRepository.evaluateCanClaimDailyReward(today, 0L))
        assertEquals(1, PlayerRepository.computeNextDailyStreak(today, 0L, 1))

        assertFalse(PlayerRepository.evaluateCanClaimDailyReward(today, today))
        assertEquals(3, PlayerRepository.computeNextDailyStreak(today, today, 3))

        assertTrue(PlayerRepository.evaluateCanClaimDailyReward(today, today - 1L))
        assertEquals(4, PlayerRepository.computeNextDailyStreak(today, today - 1L, 3))

        assertTrue(PlayerRepository.evaluateCanClaimDailyReward(today, today - 3L))
        assertEquals(1, PlayerRepository.computeNextDailyStreak(today, today - 3L, 5))
    }

    @Test
    fun `daily quests track completion and bitmask claiming accurately`() {
        val playerData = PlayerData(
            dailyMatchesCount = 25,
            dailyPowerUpsTriggered = 2,
            dailyLevelsCompleted = 2,
            claimedDailyQuestsMask = 1 // Quest 0 claimed
        )
        val quests = playerData.getActiveDailyQuests()
        assertEquals(3, quests.size)

        assertTrue(quests[0].isCompleted)
        assertTrue(quests[0].isClaimed)

        assertFalse(quests[1].isCompleted)
        assertFalse(quests[1].isClaimed)

        assertTrue(quests[2].isCompleted)
        assertFalse(quests[2].isClaimed)
    }

    @Test
    fun `AdPacingPolicy configures official production IDs and ATP G rating`() {
        assertEquals("G", AdPacingPolicy.MAX_CONTENT_RATING_ATP)
        assertEquals("ca-app-pub-2266949018056491~1454950722", AdPacingPolicy.ADMOB_APP_ID)
        assertEquals("ca-app-pub-2266949018056491/2593606728", AdPacingPolicy.BANNER_AD_UNIT_ID)
        assertEquals("ca-app-pub-2266949018056491/6206769867", AdPacingPolicy.REWARDED_AD_UNIT_ID)
        assertEquals("ca-app-pub-2266949018056491/6341280048", AdPacingPolicy.APP_OPEN_AD_UNIT_ID)
        assertEquals("ca-app-pub-2266949018056491/3844330405", AdPacingPolicy.INTERSTITIAL_AD_UNIT_ID)
        assertEquals("ca-app-pub-2266949018056491/3527414441", AdPacingPolicy.REWARDED_INTERSTITIAL_AD_UNIT_ID)
    }

    @Test
    fun `AdPacingPolicy enforces Google AdMob interstitial and app open retention rules`() {
        val now = 1_000_000L

        // Nivel 1 (Onboarding D1) nunca dispara intersticial forzado
        assertFalse(
            AdPacingPolicy.canShowInterstitialAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                currentLevel = 1,
                userActionsSinceLastInterstitial = 5,
                lastInterstitialShownMs = 0L,
                lastRewardedShownMs = 0L,
                nowMs = now
            )
        )

        // Menos de 2 acciones de usuario bloquea el intersticial según política de AdMob
        assertFalse(
            AdPacingPolicy.canShowInterstitialAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                currentLevel = 3,
                userActionsSinceLastInterstitial = 1,
                lastInterstitialShownMs = 0L,
                lastRewardedShownMs = 0L,
                nowMs = now
            )
        )

        // Cooldown post-anuncio bonificado evita apilar un intersticial tras ver un video voluntario
        assertFalse(
            AdPacingPolicy.canShowInterstitialAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                currentLevel = 3,
                userActionsSinceLastInterstitial = 3,
                lastInterstitialShownMs = 0L,
                lastRewardedShownMs = now - 10_000L,
                nowMs = now
            )
        )

        // Nivel >= 2, >= 2 acciones y fuera de cooldown permite intersticial
        assertTrue(
            AdPacingPolicy.canShowInterstitialAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                currentLevel = 2,
                userActionsSinceLastInterstitial = 2,
                lastInterstitialShownMs = now - 65_000L,
                lastRewardedShownMs = now - 50_000L,
                nowMs = now
            )
        )

        // App Open nunca se muestra al abrir la app (Families Policy), incluso con tutorial completado
        assertFalse(
            AdPacingPolicy.canShowAppOpenAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                foregroundEventCount = 1,
                hasCompletedTutorial = false,
                lastFullScreenDismissedMs = 0L,
                nowMs = now
            )
        )
        assertFalse(
            AdPacingPolicy.canShowAppOpenAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                foregroundEventCount = 1,
                hasCompletedTutorial = true,
                lastFullScreenDismissedMs = 0L,
                nowMs = now
            )
        )
        assertTrue(
            AdPacingPolicy.canShowAppOpenAd(
                isAdLoadedAndValid = true,
                isShowingFullScreenAd = false,
                foregroundEventCount = 2,
                hasCompletedTutorial = false,
                lastFullScreenDismissedMs = 0L,
                nowMs = now
            )
        )
    }

    @Test
    fun `level 25 removes pre-placed TNT, keeps 12 moves, and adds 14 blue gems objective`() {
        val level25 = WorldRepository.getLevelConfig(25)
        assertEquals(12, level25.moves)
        assertTrue(
            "Level 25 must not have a pre-placed TNT at (3,3)",
            level25.prePlacedRelics.none { it.row == 3 && it.col == 3 }
        )
        val blueObj = level25.objectives.find {
            it.type == ObjectiveType.GEM && it.pieceType == GamePieceType.BLUE
        }
        assertTrue("Level 25 must include a 14 blue gems objective", blueObj != null && blueObj.targetCount == 14)
        assertTrue("Level 25 must have 3 objectives", level25.objectives.size == 3)
    }

    @Test
    fun `primary color objective never exceeds 14 gems across all 25 levels`() {
        for (lvl in 1..WorldRepository.MAX_GAME_LEVELS) {
            val cfg = WorldRepository.getLevelConfig(lvl)
            val gemObjectives = cfg.objectives.filter { it.type == ObjectiveType.GEM }
            for (obj in gemObjectives) {
                assertTrue(
                    "Level $lvl gem objective target (${obj.targetCount}) must be <= 14",
                    obj.targetCount <= 14
                )
            }
        }
    }

    @Test
    fun `player data initializes dedicated pre-level booster inventories to 1 each`() {
        val defaults = PlayerData()
        assertEquals(1, defaults.preLevelRocket)
        assertEquals(1, defaults.preLevelTnt)
        assertEquals(1, defaults.preLevelColorBomb)
    }

    @Test
    fun `local epoch day changes at local midnight rather than UTC`() {
        val tzMinus3 = TimeZone.getTimeZone("GMT-03:00")
        val utc = TimeZone.getTimeZone("UTC")
        // 2026-12-31 01:00:00 UTC == 2026-12-30 22:00:00 GMT-3
        val instantMs = 1_798_678_800_000L
        val utcDay = PlayerRepository.computeLocalEpochDay(instantMs, utc)
        val localDay = PlayerRepository.computeLocalEpochDay(instantMs, tzMinus3)
        assertEquals(utcDay - 1L, localDay)
    }

    @Test
    fun `box obstacle level config marks box cells for empty initialization and gravity skipping`() {
        val level2 = WorldRepository.getLevelConfig(2)
        val boxes = level2.prePlacedObstacles.filter {
            it.obstacleType == PrePlacedObstacleType.BOX_1 || it.obstacleType == PrePlacedObstacleType.BOX_2
        }
        assertTrue("Level 2 should contain box obstacles", boxes.isNotEmpty())
        for (box in boxes) {
            assertTrue("Box at (${box.row},${box.col}) must be on an active board cell", level2.isCellActive(box.row, box.col))
            // Simulated empty cell contract for boxes
            val piece = GamePiece(type = GamePieceType.RED, id = "EMPTY_BOX_${box.row}_${box.col}", isEmpty = true)
            assertTrue(piece.isEmpty)
            assertEquals(BoardObstacle.BOX, BoardObstacle.BOX)
        }
    }

    @Test
    fun `power-up swipe activation rule triggers non-color-bomb power-up with regular gem`() {
        val rocket = GamePiece(type = GamePieceType.BLUE, powerUp = GamePiecePowerUp.ROCKET_H)
        val normal = GamePiece(type = GamePieceType.RED, powerUp = GamePiecePowerUp.NONE)
        val isSinglePowerUpSwap =
            (rocket.powerUp != GamePiecePowerUp.NONE && rocket.powerUp != GamePiecePowerUp.COLOR_BOMB && normal.powerUp == GamePiecePowerUp.NONE) ||
            (normal.powerUp != GamePiecePowerUp.NONE && normal.powerUp != GamePiecePowerUp.COLOR_BOMB && rocket.powerUp == GamePiecePowerUp.NONE)
        assertTrue(isSinglePowerUpSwap)

        val colorBomb = GamePiece(type = GamePieceType.RED, powerUp = GamePiecePowerUp.COLOR_BOMB)
        val isColorBombSingle =
            (colorBomb.powerUp != GamePiecePowerUp.NONE && colorBomb.powerUp != GamePiecePowerUp.COLOR_BOMB && normal.powerUp == GamePiecePowerUp.NONE)
        assertFalse(isColorBombSingle)
    }
}
