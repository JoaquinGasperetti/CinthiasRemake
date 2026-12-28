package com.hkemtrentainment.cinthiasquestr.ui.mainmenu

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hkemtrentainment.cinthiasquestr.CinthiasQuestApp
import com.hkemtrentainment.cinthiasquestr.R
import com.hkemtrentainment.cinthiasquestr.ads.AdMobBanner
import com.hkemtrentainment.cinthiasquestr.ads.RewardedAdActionButton
import com.hkemtrentainment.cinthiasquestr.ads.findActivity
import com.hkemtrentainment.cinthiasquestr.audio.GameSound
import com.hkemtrentainment.cinthiasquestr.data.DailyQuest
import com.hkemtrentainment.cinthiasquestr.data.PlayerData
import com.hkemtrentainment.cinthiasquestr.data.PlayerRepository
import com.hkemtrentainment.cinthiasquestr.data.WorldRepository
import com.hkemtrentainment.cinthiasquestr.ui.components.ArcadeButtonStyle
import com.hkemtrentainment.cinthiasquestr.ui.components.BoosterCanvasIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.ChunkyArcadeButton
import com.hkemtrentainment.cinthiasquestr.ui.components.ForgedIronPanel
import com.hkemtrentainment.cinthiasquestr.ui.components.GoldCoinIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.KnightShieldIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.MedievalPalette
import com.hkemtrentainment.cinthiasquestr.ui.components.QuestScrollIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalCrownIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalParchmentCard
import com.hkemtrentainment.cinthiasquestr.ui.components.RoyalStarIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.SideDockActionButton
import com.hkemtrentainment.cinthiasquestr.ui.components.StreakFlameIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.TorchEmbersOverlay
import com.hkemtrentainment.cinthiasquestr.ui.components.TreasureChestIcon
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.BoosterType
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaAnimatedPortrait
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.CinthiaState
import com.hkemtrentainment.cinthiasquestr.ui.tutorial.TutorialDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun MainMenuScreen(
    onPlayClick: () -> Unit,
    onQuickPlayLevelClick: (Int) -> Unit = { _ -> onPlayClick() },
    viewModel: MainMenuViewModel = viewModel(
        factory = MainMenuViewModel.Factory(
            (LocalContext.current.applicationContext as CinthiasQuestApp).playerRepository
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val playerData = uiState.playerData
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as CinthiasQuestApp }
    val soundManager = app.soundManager
    val adMobManager = app.adMobManager
    val haptic = LocalHapticFeedback.current

    val animatedCoins by animateIntAsState(
        targetValue = playerData.coins,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "menuCoins"
    )
    val animatedStars by animateIntAsState(
        targetValue = playerData.totalStars,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "menuStars"
    )

    val currentWorld = remember(playerData.level) {
        WorldRepository.getWorldForLevel(playerData.level)
    }
    val isBossLevel = playerData.level % 5 == 0
    val isHardLevel = !isBossLevel && (playerData.level % 3 == 0)

    val activeQuests = remember(playerData) { playerData.getActiveDailyQuests() }
    val claimableQuestsCount = activeQuests.count { it.isCompleted && !it.isClaimed }
    val completedQuestsCount = activeQuests.count { it.isCompleted }

    val triggerRewardedCoinsAd: (Int, String) -> Unit = { rewardCoins, originLabel ->
        soundManager.play(GameSound.TILE_SELECT)
        adMobManager.showRewardedAd(
            activity = context.findActivity(),
            onUserEarnedReward = {
                soundManager.play(GameSound.AWARD_GOLD)
                if (playerData.hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                viewModel.grantRewardedAdCoins(rewardCoins, originLabel)
            },
            onAdUnavailable = {
                Toast.makeText(
                    context,
                    "Preparando anuncio de la Corona... intenta de nuevo en unos segundos.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // Diálogo de la Armería Real (Tienda)
    if (uiState.isShopOpen) {
        ShopDialog(
            playerData = playerData,
            shopMessage = uiState.shopMessage,
            onBuyBooster = { booster ->
                val canAfford = playerData.coins >= booster.priceCoins
                soundManager.play(if (canAfford) GameSound.MATCH_SUCCESS_GEM else GameSound.TILE_INVALID)
                if (playerData.hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                viewModel.buyBooster(booster)
            },
            onBuyRoyalBundle = {
                val canAfford = playerData.coins >= 290
                soundManager.play(if (canAfford) GameSound.AWARD_GOLD else GameSound.TILE_INVALID)
                if (playerData.hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                viewModel.buyRoyalBundle()
            },
            onWatchAdForCoins = {
                triggerRewardedCoinsAd(100, "Tesoro Real de la Armería")
            },
            onClaimBonusCoins = {
                if (playerData.canClaimDailyReward) {
                    soundManager.play(GameSound.AWARD_GOLD)
                    if (playerData.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                } else {
                    soundManager.play(GameSound.TILE_INVALID)
                }
                viewModel.claimFreeBonusCoins()
            },
            onDismiss = {
                soundManager.play(GameSound.TILE_DESELECT)
                viewModel.closeShop()
            }
        )
    }

    // Modales Live-Ops dedicados (7-Day Daily Calendar, Pergamino de Misiones, Bendición de Racha)
    when (uiState.activeModal) {
        ActiveHubModal.DAILY_CALENDAR -> {
            DailyStreakCalendarModal(
                playerData = playerData,
                bannerMessage = uiState.questBannerMessage,
                onClaimToday = {
                    if (playerData.canClaimDailyReward) {
                        soundManager.play(GameSound.AWARD_GOLD)
                        if (playerData.hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    } else {
                        soundManager.play(GameSound.TILE_INVALID)
                    }
                    viewModel.claimFreeBonusCoins()
                },
                onWatchBonusAd = {
                    triggerRewardedCoinsAd(80, "Cofre Extra Real")
                },
                onDismiss = {
                    soundManager.play(GameSound.TILE_DESELECT)
                    viewModel.closeModal()
                }
            )
        }
        ActiveHubModal.QUESTS_SCROLL -> {
            DailyQuestsScrollModal(
                quests = activeQuests,
                playerData = playerData,
                bannerMessage = uiState.questBannerMessage,
                onClaimQuest = { quest ->
                    soundManager.play(GameSound.MATCH_SUCCESS_GEM, rate = 1.18f)
                    if (playerData.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    viewModel.claimDailyQuest(quest)
                },
                onClaimStarChest = {
                    soundManager.play(GameSound.AWARD_GOLD)
                    if (playerData.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    viewModel.claimStarChest()
                },
                onWatchBonusAd = {
                    triggerRewardedCoinsAd(80, "Suministro de la Corona")
                },
                onDismiss = {
                    soundManager.play(GameSound.TILE_DESELECT)
                    viewModel.closeModal()
                }
            )
        }
        ActiveHubModal.STREAK_BLESSING -> {
            StreakBlessingModal(
                winStreak = playerData.winStreak,
                bestWinStreak = playerData.bestWinStreak,
                onPlayNow = {
                    soundManager.play(GameSound.TILE_SELECT)
                    adMobManager.recordUserAction()
                    viewModel.closeModal()
                    onQuickPlayLevelClick(playerData.level)
                },
                onDismiss = {
                    soundManager.play(GameSound.TILE_DESELECT)
                    viewModel.closeModal()
                }
            )
        }
        ActiveHubModal.TUTORIAL_GUIDE -> {
            TutorialDialog(
                onCompleteOrDismiss = {
                    soundManager.play(GameSound.TILE_DESELECT)
                    viewModel.completeAndCloseTutorial()
                }
            )
        }
        ActiveHubModal.NONE -> {}
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xFF29204D).copy(alpha = 0.75f),
                        Color(0xFF164D60).copy(alpha = 0.60f),
                        Color(0xFF272044).copy(alpha = 0.94f))
                )
            )
        )
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
        ) {
            HubTopHudBar(
                playerData = playerData,
                animatedCoins = animatedCoins,
                animatedStars = animatedStars,
                onOpenShop = {
                    soundManager.play(GameSound.TILE_SELECT)
                    adMobManager.recordUserAction()
                    viewModel.openShop()
                },
            )
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                HomePlayButton(
                    level = playerData.level,
                    worldName = currentWorld.name,
                    difficulty = if (isBossLevel) "Jefe" else if (isHardLevel) "Difícil" else null,
                    onClick = {
                        soundManager.play(GameSound.MATCH_SUCCESS_GEM)
                        adMobManager.recordUserAction()
                        if (playerData.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onQuickPlayLevelClick(playerData.level)
                    }
                )
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoyalTitleCrest(currentWorldName = currentWorld.name)
                InteractiveHeroShowcase(
                    level = playerData.level,
                    worldName = currentWorld.name,
                    winStreak = playerData.winStreak,
                    dialogueIndex = uiState.cinthiaDialogueIndex,
                    onHeroTap = {
                        soundManager.play(GameSound.KNIGHT_CHEER_COMBO)
                        viewModel.cycleCinthiaDialogue()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Explorar", color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeActionTile("Mapa", "Elegir nivel", Color(0xFF6750A4), Modifier.weight(1f),
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            adMobManager.recordUserAction()
                            onPlayClick()
                        }) { Icon(Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp)) }
                    HomeActionTile("Armería", "Comprar objetos", Color(0xFF087F8C), Modifier.weight(1f),
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            adMobManager.recordUserAction()
                            viewModel.openShop()
                        }) { Icon(Icons.Default.Store, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeActionTile("Misiones", "$completedQuestsCount de ${activeQuests.size} completadas",
                        Color(0xFFB04B32), Modifier.weight(1f),
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            adMobManager.recordUserAction()
                            viewModel.openModal(ActiveHubModal.QUESTS_SCROLL)
                        }) { QuestScrollIcon(size = 36.dp) }
                    HomeActionTile("Regalo diario", if (playerData.canClaimDailyReward) "Disponible" else "Día ${playerData.dailyLoginStreak}/7",
                        Color(0xFF8D4388), Modifier.weight(1f),
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openModal(ActiveHubModal.DAILY_CALENDAR)
                        }) { TreasureChestIcon(isOpen = playerData.canClaimDailyReward, isRoyalGold = false, size = 34.dp) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeActionTile("Racha", "Actual x${playerData.winStreak}", Color(0xFFB65323), Modifier.weight(1f),
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openModal(ActiveHubModal.STREAK_BLESSING)
                        }) { StreakFlameIcon(size = 34.dp) }
                    HomeActionTile("Guía", "Cómo jugar", Color(0xFF3068A1), Modifier.weight(1f),
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openModal(ActiveHubModal.TUTORIAL_GUIDE)
                        }) { Icon(Icons.AutoMirrored.Filled.Help, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp)) }
                }
                StarChestProgressStrip(playerData, uiState.questBannerMessage) {
                    soundManager.play(GameSound.TILE_SELECT)
                    if (playerData.canClaimStarChest) viewModel.claimStarChest()
                    else viewModel.openModal(ActiveHubModal.QUESTS_SCROLL)
                }
            }
            AdMobBanner(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun HomePlayButton(level: Int, worldName: String, difficulty: String?, onClick: () -> Unit) {
    ChunkyArcadeButton(
        onClick = onClick, style = ArcadeButtonStyle.EMERALD_PLAY,
        modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)
    ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(32.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text("Jugar nivel $level", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text(worldName + (difficulty?.let { " · $it" } ?: ""), color = Color.White,
                fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String, subtitle: String, color: Color, modifier: Modifier = Modifier,
    onClick: () -> Unit, icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.heightIn(min = 84.dp).clickable(onClick = onClick),
        color = color, shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.32f)),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                icon()
                Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
            }
            Text(subtitle, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun HubTopHudBar(
    playerData: PlayerData,
    animatedCoins: Int,
    animatedStars: Int,
    onOpenShop: () -> Unit
) {
    val rank = remember(playerData.totalStars) { playerData.getKnightRankInfo() }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            color = MedievalPalette.IronDark,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, MedievalPalette.GoldMid)
        ) {
            Row(Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KnightShieldIcon(rankTier = rank.tier, size = 28.dp)
                Column {
                    Text("Rango ${rank.tier}", color = MedievalPalette.GoldBright,
                        fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text(rank.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Surface(color = MedievalPalette.IronDark, shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, MedievalPalette.BrassFrame)) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                RoyalStarIcon(filled = true, size = 22.dp)
                Text("$animatedStars", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
        }
        Surface(onClick = onOpenShop, color = Color(0xFF086A50), shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, MedievalPalette.GoldMid)) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                GoldCoinIcon(size = 22.dp)
                Text("$animatedCoins +", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun RoyalTitleCrest(currentWorldName: String) {
    ForgedIronPanel(
        cornerRadius = 22.dp,
        trimColor = MedievalPalette.GoldMid,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(R.drawable.gem_red), contentDescription = null, modifier = Modifier.size(24.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CINTHIA'S QUEST", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Black,
                    fontSize = 21.sp, letterSpacing = 1.2.sp, color = MedievalPalette.GoldBright)
                Text("CRÓNICAS DE $currentWorldName".uppercase(), fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold, color = Color(0xFFD7CCC8))
            }
            Image(painterResource(R.drawable.gem_blue), contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun InteractiveHeroShowcase(
    level: Int,
    worldName: String,
    winStreak: Int,
    dialogueIndex: Int,
    onHeroTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isCheeringTap by remember { mutableStateOf(false) }
    LaunchedEffect(dialogueIndex) {
        if (dialogueIndex > 0) {
            isCheeringTap = true
            delay(CinthiaState.CHEERING.frames.size * CinthiaState.CHEERING.frameDurationMs)
            isCheeringTap = false
        }
    }

    val heroState = if (isCheeringTap) CinthiaState.CHEERING else CinthiaState.IDLE
    val dialogues = remember(level, worldName, winStreak) {
        listOf(
            if (winStreak > 0) "¡Racha x$winStreak activa! Empezaremos el Nivel $level con bombas extra."
            else "¡Las reliquias de $worldName nos esperan en el Nivel $level!",
            "¡Combina 4 o 5 gemas para forjar Rayos y Esferas Arcoíris!",
            "¡Reclama tus Misiones y el Cofre de Estrellas para abastecer la Armería!",
            "¡Toca el botón verde para entrar directo al Nivel $level!"
        )
    }

    Surface(
        modifier = modifier.clickable(onClick = onHeroTap),
        color = MedievalPalette.IronDark.copy(alpha = 0.88f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, MedievalPalette.GoldMid)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CinthiaAnimatedPortrait(state = heroState, modifier = Modifier.size(100.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Cinthia", color = MedievalPalette.GoldBright, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text(dialogues[dialogueIndex % dialogues.size], color = Color.White,
                    fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
                Text("Toca para ver otro consejo", color = Color(0xFF9EE7F0), fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun StarChestProgressStrip(
    playerData: PlayerData,
    bannerMessage: String?,
    onClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = playerData.starChestProgressFraction,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "starChestBar"
    )

    ForgedIronPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 16.dp,
        trimColor = if (playerData.canClaimStarChest) MedievalPalette.GoldBright else MedievalPalette.BrassFrame,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TreasureChestIcon(isOpen = playerData.canClaimStarChest, isRoyalGold = true, size = 34.dp)
                Column(Modifier.weight(1f)) {
                    Text("Cofre de estrellas", color = MedievalPalette.GoldBright,
                        fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Text(
                        if (playerData.canClaimStarChest) "Toca para abrir"
                        else bannerMessage ?: "Toca para ver las misiones",
                        color = Color.White, fontSize = 14.sp
                    )
                }
                Text(
                    if (playerData.canClaimStarChest) "Abrir"
                    else "${playerData.totalStars}/${playerData.nextStarChestTarget}",
                    color = MedievalPalette.GoldBright, fontSize = 16.sp, fontWeight = FontWeight.Black
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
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
                                listOf(Color(0xFFFFCA28), Color(0xFFFF8F00), Color(0xFF69F0AE))
                            )
                        )
                )
            }
        }
    }
}

// ============================================================================
// MODALES DE RETENCIÓN: CALENDARIO 7 DÍAS, PERGAMINO DE MISIONES Y RACHA REAL
// ============================================================================

@Composable
private fun DailyStreakCalendarModal(
    playerData: PlayerData,
    bannerMessage: String?,
    onClaimToday: () -> Unit,
    onWatchBonusAd: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeDay = playerData.dailyLoginStreak.coerceIn(1, 7)
    val todayReward = PlayerRepository.computeDailyStreakReward(activeDay)

    Dialog(onDismissRequest = onDismiss) {
        RoyalParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TreasureChestIcon(isOpen = playerData.canClaimDailyReward, isRoyalGold = true, size = 28.dp)
                    Column {
                        Text(
                            text = "TRIBUTO REAL DE 7 DÍAS",
                            color = MedievalPalette.ParchmentTextDark,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Entra cada día para multiplicar tu tesoro",
                            color = MedievalPalette.ParchmentTextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = MedievalPalette.ParchmentTextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Días 1 a 6 en cuadrícula 3x2
            for (rowIdx in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (colIdx in 1..3) {
                        val dayNum = rowIdx * 3 + colIdx
                        val reward = PlayerRepository.computeDailyStreakReward(dayNum)
                        val isPastClaimed = dayNum < activeDay || (dayNum == activeDay && !playerData.canClaimDailyReward)
                        val isCurrentClaimable = dayNum == activeDay && playerData.canClaimDailyReward

                        Surface(
                            modifier = Modifier.weight(1f),
                            color = when {
                                isCurrentClaimable -> Color(0xFFFFF3C4)
                                isPastClaimed -> Color(0xFFD7C4A5)
                                else -> Color(0xFFEADBC2)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isCurrentClaimable) 2.5.dp else 1.5.dp,
                                color = when {
                                    isCurrentClaimable -> Color(0xFFE65100)
                                    isPastClaimed -> Color(0xFF2E7D32)
                                    else -> MedievalPalette.BrassFrame
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "DÍA $dayNum",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MedievalPalette.ParchmentTextDark
                                )
                                GoldCoinIcon(size = 20.dp)
                                Text(
                                    text = if (isPastClaimed) "RECLAMADO" else "+$reward",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isPastClaimed) Color(0xFF2E7D32) else Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Gran Cofre Real del Día 7
            val day7Reward = PlayerRepository.computeDailyStreakReward(7)
            val isDay7Active = activeDay == 7 && playerData.canClaimDailyReward
            ForgedIronPanel(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp,
                trimColor = MedievalPalette.GoldBright,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TreasureChestIcon(isOpen = isDay7Active, isRoyalGold = true, size = 36.dp)
                        Column {
                            Text(
                                text = "DÍA 7 · GRAN ARCA DE LA CORONA",
                                color = MedievalPalette.GoldBright,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Recompensa máxima semanal: +$day7Reward Monedas de Oro",
                                color = Color(0xFFF6EAD4),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            if (bannerMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = bannerMessage,
                    color = Color(0xFF1B5E20),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            ChunkyArcadeButton(
                onClick = onClaimToday,
                enabled = playerData.canClaimDailyReward,
                style = if (playerData.canClaimDailyReward) ArcadeButtonStyle.EMERALD_PLAY else ArcadeButtonStyle.IRON_SLATE,
                modifier = Modifier.fillMaxWidth()
            ) {
                GoldCoinIcon(size = 20.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (playerData.canClaimDailyReward) {
                        "RECLAMAR DÍA $activeDay (+$todayReward MONEDAS)"
                    } else {
                        "COFRE DÍA $activeDay RECLAMADO · VUELVE MAÑANA"
                    },
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            RewardedAdActionButton(
                rewardText = "Ver anuncio · +80 monedas extra",
                subtitle = "Publicidad externa opcional para recibir oro adicional",
                onClick = onWatchBonusAd
            )
        }
    }
}

@Composable
private fun DailyQuestsScrollModal(
    quests: List<DailyQuest>,
    playerData: PlayerData,
    bannerMessage: String?,
    onClaimQuest: (DailyQuest) -> Unit,
    onClaimStarChest: () -> Unit,
    onWatchBonusAd: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        RoyalParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuestScrollIcon(size = 28.dp)
                    Column {
                        Text(
                            text = "ENCARGOS DE LA CORONA",
                            color = MedievalPalette.ParchmentTextDark,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "${quests.count { it.isClaimed }}/${quests.size} completados hoy",
                            color = MedievalPalette.ParchmentTextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = MedievalPalette.ParchmentTextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (bannerMessage != null) {
                Surface(
                    color = Color(0xFF1B5E20),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = bannerMessage,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quests.forEach { quest ->
                    Surface(
                        color = Color(0xFFFDF7EC),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (quest.isCompleted && !quest.isClaimed) 2.dp else 1.5.dp,
                            color = if (quest.isCompleted && !quest.isClaimed) Color(0xFFE65100) else MedievalPalette.BrassFrame
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = quest.title,
                                    color = MedievalPalette.ParchmentTextDark,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "${quest.description} (${minOf(quest.currentProgress, quest.targetProgress)}/${quest.targetProgress})",
                                    color = MedievalPalette.ParchmentTextMuted,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.92f)
                                        .height(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD7C4A5))
                                        .border(1.dp, MedievalPalette.InkOutline, CircleShape)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(quest.progressFraction)
                                            .clip(CircleShape)
                                            .background(
                                                if (quest.isCompleted) Color(0xFF2E7D32) else Color(0xFFF59E0B)
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            ChunkyArcadeButton(
                                onClick = { onClaimQuest(quest) },
                                enabled = quest.isCompleted && !quest.isClaimed,
                                style = when {
                                    quest.isClaimed -> ArcadeButtonStyle.IRON_SLATE
                                    quest.isCompleted -> ArcadeButtonStyle.EMERALD_PLAY
                                    else -> ArcadeButtonStyle.ROYAL_GOLD
                                },
                                cornerRadius = 12.dp,
                                lipHeight = 3.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                                modifier = Modifier.width(96.dp)
                            ) {
                                if (!quest.isClaimed) {
                                    GoldCoinIcon(size = 14.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = when {
                                        quest.isClaimed -> "HECHO"
                                        quest.isCompleted -> "COBRAR"
                                        else -> "+${quest.rewardCoins}"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sección de Cofre de Estrellas dentro del modal
            ForgedIronPanel(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp,
                trimColor = MedievalPalette.GoldMid,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        TreasureChestIcon(isOpen = playerData.canClaimStarChest, isRoyalGold = true, size = 30.dp)
                        Column {
                            Text(
                                text = "COFRE DE ESTRELLAS (${playerData.totalStars}/${playerData.nextStarChestTarget})",
                                color = MedievalPalette.GoldBright,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Contiene +220 Monedas y +1 Booster",
                                color = Color(0xFFD7CCC8),
                                fontSize = 14.sp
                            )
                        }
                    }
                    ChunkyArcadeButton(
                        onClick = onClaimStarChest,
                        enabled = playerData.canClaimStarChest,
                        style = ArcadeButtonStyle.EMERALD_PLAY,
                        cornerRadius = 10.dp,
                        lipHeight = 3.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.width(88.dp)
                    ) {
                        Text(
                            text = "ABRIR",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            RewardedAdActionButton(
                rewardText = "Ver anuncio · +80 monedas extra",
                subtitle = "Publicidad externa opcional para recibir oro adicional",
                onClick = onWatchBonusAd
            )
        }
    }
}

@Composable
private fun StreakBlessingModal(
    winStreak: Int,
    bestWinStreak: Int,
    onPlayNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeTier = winStreak.coerceIn(0, 3)

    Dialog(onDismissRequest = onDismiss) {
        RoyalParchmentCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StreakFlameIcon(size = 28.dp)
                    Column {
                        Text(
                            text = "GUARDIA REAL DE CINTHIA",
                            color = MedievalPalette.ParchmentTextDark,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Racha actual: x$winStreak · Récord: x$bestWinStreak",
                            color = MedievalPalette.ParchmentTextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = MedievalPalette.ParchmentTextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Gana niveles consecutivos sin rendirte para empezar cada partida con reliquias explosivas colocadas gratis en el tablero:",
                color = MedievalPalette.ParchmentTextDark,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            val tiers = listOf(
                Triple(1, "Racha x1 · Rayo de Línea", "Despliega 1 Rayo Lineal al inicio del nivel"),
                Triple(2, "Racha x2 · Bomba Real", "Despliega Rayo Lineal + Bomba Explosiva 3x3"),
                Triple(3, "Racha x3 · Bendición Suprema", "Despliega Rayo + Bomba + Esfera Arcoíris")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tiers.forEach { (tierNum, title, desc) ->
                    val unlocked = activeTier >= tierNum
                    Surface(
                        color = if (unlocked) Color(0xFFFFF3C4) else Color(0xFFEADBC2),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (unlocked) 2.dp else 1.dp,
                            color = if (unlocked) Color(0xFFE65100) else MedievalPalette.BrassFrame
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StreakFlameIcon(size = 22.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    color = MedievalPalette.ParchmentTextDark,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = desc,
                                    color = MedievalPalette.ParchmentTextMuted,
                                    fontSize = 14.sp
                                )
                            }
                            Surface(
                                color = if (unlocked) Color(0xFF2E7D32) else Color(0xFF5D4037),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (unlocked) "ACTIVA" else "x$tierNum",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ChunkyArcadeButton(
                onClick = onPlayNow,
                style = ArcadeButtonStyle.EMERALD_PLAY,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (winStreak > 0) "DEFENDER MI RACHA x$winStreak" else "COMENZAR RACHA AHORA",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }
    }
}
