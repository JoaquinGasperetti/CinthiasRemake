package com.hkemtrentainment.cinthiasquestr.ui.mainmenu

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

    // Estado local para el globo de diálogo de Cinthia (aparece al tocarla)
    var showHeroBubble by remember { mutableStateOf(false) }
    var isHeroCheering by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.cinthiaDialogueIndex) {
        if (uiState.cinthiaDialogueIndex > 0) {
            isHeroCheering = true
            showHeroBubble = true
            delay(CinthiaState.CHEERING.frames.size * CinthiaState.CHEERING.frameDurationMs)
            isHeroCheering = false
            delay(2200L)
            showHeroBubble = false
        }
    }

    val heroState = if (isHeroCheering) CinthiaState.CHEERING else CinthiaState.IDLE
    val heroDialogues = remember(playerData.level, currentWorld.name, playerData.winStreak) {
        listOf(
            if (playerData.winStreak > 0) "¡Racha x${playerData.winStreak}! Bombas extra listas."
            else "¡${currentWorld.name} nos espera!",
            "¡Juntá 4 o 5 gemas para crear poderes!",
            "¡Mirá el Cofre de Estrellas!"
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "royalHomePulse")
    val playButtonPulse by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "playPulse"
    )
    val badgePulse by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgePulse"
    )

    val starChestProgress = (playerData.totalStars % 20).coerceIn(0, 20)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Fondo ilustrado soleado estilo Royal Match (sin filtro violeta oscuro)
        Image(
            painter = painterResource(id = R.drawable.bg_main_menu),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Sutil degradado superior e inferior solo para garantizar contraste de UI sin tapar el castillo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF0A2458).copy(alpha = 0.34f),
                        0.18f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color(0xFF0A1B3D).copy(alpha = 0.42f)
                    )
                )
        )

        // 2. Estructura vertical sin scroll (exacta de juego casual premium)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- BARRA SUPERIOR DE RECURSOS (Estrellas + Monedas + Corona/Rango) ---
            RoyalHomeTopBar(
                playerData = playerData,
                animatedCoins = animatedCoins,
                animatedStars = animatedStars,
                onOpenShop = {
                    soundManager.play(GameSound.TILE_SELECT)
                    adMobManager.recordUserAction()
                    viewModel.openShop()
                },
                onOpenGuide = {
                    soundManager.play(GameSound.TILE_SELECT)
                    viewModel.openModal(ActiveHubModal.TUTORIAL_GUIDE)
                }
            )

            // --- ESCENARIO CENTRAL (Título flotante + Cinthia en la plaza + Medallones laterales) ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Emblema de título real flotando sobre el cielo azul
                RoyalHomeTitleEmblem(
                    worldName = currentWorld.name,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                )

                // Medallones flotantes IZQUIERDA (Cofre Diario, Misiones, Racha)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RoyalSideMedallion(
                        label = if (playerData.canClaimDailyReward) "¡Regalo!" else "Día ${playerData.dailyLoginStreak}/7",
                        topColor = Color(0xFFB668FF),
                        bottomColor = Color(0xFF5D1D99),
                        badgeText = if (playerData.canClaimDailyReward) "!" else null,
                        pulseBadge = playerData.canClaimDailyReward,
                        badgeScale = badgePulse,
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openModal(ActiveHubModal.DAILY_CALENDAR)
                        }
                    ) {
                        TreasureChestIcon(
                            isOpen = playerData.canClaimDailyReward,
                            isRoyalGold = true,
                            size = 36.dp
                        )
                    }

                    RoyalSideMedallion(
                        label = "Misiones",
                        topColor = Color(0xFFFF9A42),
                        bottomColor = Color(0xFFC4420A),
                        badgeText = if (claimableQuestsCount > 0) "$claimableQuestsCount" else null,
                        pulseBadge = claimableQuestsCount > 0,
                        badgeScale = badgePulse,
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            adMobManager.recordUserAction()
                            viewModel.openModal(ActiveHubModal.QUESTS_SCROLL)
                        }
                    ) {
                        QuestScrollIcon(size = 34.dp)
                    }

                    RoyalSideMedallion(
                        label = "x${playerData.winStreak}",
                        topColor = Color(0xFFFF5E57),
                        bottomColor = Color(0xFFAD1616),
                        badgeText = null,
                        pulseBadge = false,
                        badgeScale = 1f,
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openModal(ActiveHubModal.STREAK_BLESSING)
                        }
                    ) {
                        StreakFlameIcon(size = 34.dp)
                    }
                }

                // Medallones flotantes DERECHA (Cofre de Estrellas, Mapa rápido, Guía)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RoyalSideMedallion(
                        label = if (playerData.canClaimStarChest) "¡Abrir!" else "$starChestProgress/20",
                        topColor = Color(0xFF42A5FF),
                        bottomColor = Color(0xFF1048A6),
                        badgeText = if (playerData.canClaimStarChest) "!" else null,
                        pulseBadge = playerData.canClaimStarChest,
                        badgeScale = badgePulse,
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            if (playerData.canClaimStarChest) viewModel.claimStarChest()
                            else viewModel.openModal(ActiveHubModal.QUESTS_SCROLL)
                        }
                    ) {
                        RoyalStarIcon(size = 34.dp)
                    }

                    RoyalSideMedallion(
                        label = "Tienda",
                        topColor = Color(0xFF39D98A),
                        bottomColor = Color(0xFF0A7A49),
                        badgeText = null,
                        pulseBadge = false,
                        badgeScale = 1f,
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            adMobManager.recordUserAction()
                            viewModel.openShop()
                        }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_royal_shop),
                            contentDescription = "Tienda",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    RoyalSideMedallion(
                        label = "Guía",
                        topColor = Color(0xFF56CCF2),
                        bottomColor = Color(0xFF1B5D9E),
                        badgeText = null,
                        pulseBadge = false,
                        badgeScale = 1f,
                        onClick = {
                            soundManager.play(GameSound.TILE_SELECT)
                            viewModel.openModal(ActiveHubModal.TUTORIAL_GUIDE)
                        }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_royal_guide),
                            contentDescription = "Guía",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                // Personaje Cinthia parada viva en la plaza del castillo (tappable)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                soundManager.play(GameSound.KNIGHT_CHEER_COMBO)
                                viewModel.cycleCinthiaDialogue()
                            }
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = showHeroBubble,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = Color(0xFFFFF8E7),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(2.5.dp, Color(0xFFD9961A)),
                            shadowElevation = 6.dp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = heroDialogues[uiState.cinthiaDialogueIndex % heroDialogues.size],
                                color = Color(0xFF4A2E0B),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Box(contentAlignment = Alignment.BottomCenter) {
                        // Sombra de contacto realista sobre la piedra del patio
                        Canvas(
                            modifier = Modifier
                                .size(width = 132.dp, height = 26.dp)
                                .offset(y = (-2).dp)
                        ) {
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF3B240E).copy(alpha = 0.42f),
                                        Color.Transparent
                                    )
                                ),
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                        }
                        CinthiaAnimatedPortrait(
                            state = heroState,
                            modifier = Modifier.size(198.dp)
                        )
                    }
                }
            }

            // --- BOTÓN PRINCIPAL 3D ESMERALDA "NIVEL X" (Clásico Royal Match) ---
            RoyalMainPlayButton(
                level = playerData.level,
                difficultyTag = when {
                    isBossLevel -> "JEFE"
                    isHardLevel -> "DIFÍCIL"
                    else -> null
                },
                scale = playButtonPulse,
                onClick = {
                    soundManager.play(GameSound.MATCH_SUCCESS_GEM)
                    adMobManager.recordUserAction()
                    if (playerData.hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onQuickPlayLevelClick(playerData.level)
                },
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // --- BARRA DE NAVEGACIÓN INFERIOR FLOTANTE (Tienda | Inicio | Mapa) ---
            RoyalBottomNavBar(
                onShopClick = {
                    soundManager.play(GameSound.TILE_SELECT)
                    adMobManager.recordUserAction()
                    viewModel.openShop()
                },
                onMapClick = {
                    soundManager.play(GameSound.TILE_SELECT)
                    adMobManager.recordUserAction()
                    onPlayClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Banner AdMob neutral compatible con política Familias
            AdMobBanner(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun RoyalHomeTopBar(
    playerData: PlayerData,
    animatedCoins: Int,
    animatedStars: Int,
    onOpenShop: () -> Unit,
    onOpenGuide: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Medallón de Corona / Nivel del jugador
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF4292FF), Color(0xFF1245A8)))
                )
                .border(
                    width = 3.dp,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFEE96), Color(0xFFD68D0E))),
                    shape = CircleShape
                )
                .clickable(onClick = onOpenGuide),
            contentAlignment = Alignment.Center
        ) {
            RoyalCrownIcon(size = 26.dp)
        }

        // Cápsulas de Estrellas y Monedas con brillo 3D
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Estrellas
            RoyalResourcePill(
                value = "$animatedStars",
                showPlus = false,
                onClick = onOpenGuide
            ) {
                RoyalStarIcon(size = 24.dp)
            }

            // Monedas + botón verde "+"
            RoyalResourcePill(
                value = "$animatedCoins",
                showPlus = true,
                onClick = onOpenShop
            ) {
                GoldCoinIcon(size = 24.dp)
            }
        }
    }
}

@Composable
private fun RoyalResourcePill(
    value: String,
    showPlus: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .height(38.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        // Fondo cápsula azul marino con borde dorado
        Row(
            modifier = Modifier
                .padding(start = 10.dp)
                .height(32.dp)
                .shadow(5.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1D3E8A), Color(0xFF0E2154)))
                )
                .border(2.dp, Color(0xFFE7AE32), RoundedCornerShape(16.dp))
                .padding(start = 22.dp, end = if (showPlus) 6.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.65f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 2f
                    )
                )
            )
            if (showPlus) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF63F26D), Color(0xFF1CA82F)))
                        )
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Comprar monedas",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        // Ícono sobresaliendo a la izquierda
        Box(
            modifier = Modifier
                .size(34.dp)
                .shadow(4.dp, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
    }
}

@Composable
private fun RoyalHomeTitleEmblem(
    worldName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoyalCrownIcon(size = 38.dp)
        Text(
            modifier = Modifier.offset(y = (-4).dp),
            text = "CINTHIA'S QUEST",
            color = Color(0xFFFFEA8A),
            fontSize = 31.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif,
            letterSpacing = 1.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = Color(0xFF4A1F00),
                    offset = Offset(0f, 5f),
                    blurRadius = 4f
                )
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        // Cinta azul real con el nombre del mundo
        Box(
            modifier = Modifier
                .shadow(5.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1A5BD6), Color(0xFF2B7BFF), Color(0xFF1A5BD6))
                    )
                )
                .border(2.dp, Color(0xFFFFDF73), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 3.dp)
        ) {
            Text(
                text = worldName.uppercase(),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
        }
    }
}

@Composable
private fun RoyalSideMedallion(
    label: String,
    topColor: Color,
    bottomColor: Color,
    badgeText: String?,
    pulseBadge: Boolean,
    badgeScale: Float,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Sombra base 3D
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .offset(y = 3.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0B1C40).copy(alpha = 0.55f))
            )
            // Cuerpo glossy redondeado con borde dorado
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(7.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                    .border(
                        width = 3.dp,
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFF1A8), Color(0xFFD68E10))),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Brillo especular superior
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp)
                        .size(width = 34.dp, height = 14.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                )
                icon()
            }
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .scale(if (pulseBadge) badgeScale else 1f)
                        .size(22.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color(0xFFE52525))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 11.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        // Etiqueta compacta en pastilla oscura para legibilidad sobre el castillo
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0E2154).copy(alpha = 0.85f))
                .border(1.dp, Color(0xFFFFDC73).copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                .padding(horizontal = 7.dp, vertical = 1.dp)
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoyalMainPlayButton(
    level: Int,
    difficultyTag: String?,
    scale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.scale(scale),
        contentAlignment = Alignment.TopCenter
    ) {
        // Sombra profunda 3D estilo Royal Match
        Box(
            modifier = Modifier
                .width(236.dp)
                .height(74.dp)
                .offset(y = 6.dp)
                .clip(RoundedCornerShape(37.dp))
                .background(Color(0xFF0D591B))
        )
        // Botón verde esmeralda brillante
        Box(
            modifier = Modifier
                .width(236.dp)
                .height(72.dp)
                .shadow(10.dp, RoundedCornerShape(36.dp))
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF7AF263), Color(0xFF2EC43B), Color(0xFF1A8E28))
                    )
                )
                .border(
                    width = 4.dp,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF4B8), Color(0xFFE09F18))),
                    shape = RoundedCornerShape(36.dp)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            // Reflejo blanco superior redondeado
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .width(172.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.White.copy(alpha = 0.28f))
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Nivel $level",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF0B4F17),
                            offset = Offset(0f, 3f),
                            blurRadius = 3f
                        )
                    )
                )
                if (difficultyTag != null) {
                    Text(
                        text = difficultyTag,
                        color = Color(0xFFFFEB7A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RoyalBottomNavBar(
    onShopClick: () -> Unit,
    onMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(64.dp)
            .shadow(10.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF2855B8), Color(0xFF132D72)))
            )
            .border(
                width = 3.dp,
                brush = Brush.verticalGradient(listOf(Color(0xFFFFE98A), Color(0xFFC9820B))),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Tienda
        RoyalNavItem(
            label = "Tienda",
            isSelected = false,
            onClick = onShopClick
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_royal_shop),
                contentDescription = "Tienda",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(30.dp)
            )
        }

        // Inicio (Activo)
        RoyalNavItem(
            label = "Inicio",
            isSelected = true,
            onClick = {}
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_royal_home),
                contentDescription = "Inicio",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(32.dp)
            )
        }

        // Mapa
        RoyalNavItem(
            label = "Mapa",
            isSelected = false,
            onClick = onMapClick
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_royal_map),
                contentDescription = "Mapa",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun RoyalNavItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val containerModifier = if (isSelected) {
        Modifier
            .width(104.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF4FA2FF), Color(0xFF1E67E6)))
            )
            .border(2.dp, Color(0xFFFFE98A), RoundedCornerShape(24.dp))
    } else {
        Modifier
            .width(88.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Text(
                text = label,
                color = if (isSelected) Color.White else Color(0xFFD6E6FF),
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                lineHeight = 11.sp
            )
        }
    }
}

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
