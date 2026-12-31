package com.hkemtrentainment.cinthiasquestr.ui.mainmenu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.hkemtrentainment.cinthiasquestr.R
import com.hkemtrentainment.cinthiasquestr.ads.RewardedAdActionButton
import com.hkemtrentainment.cinthiasquestr.data.PlayerData
import com.hkemtrentainment.cinthiasquestr.data.PlayerRepository
import com.hkemtrentainment.cinthiasquestr.ui.components.BoosterCanvasIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.GoldCoinIcon
import com.hkemtrentainment.cinthiasquestr.ui.components.TreasureChestIcon
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.BoosterType

@Composable
fun ShopDialog(
    playerData: PlayerData,
    shopMessage: String?,
    onBuyBooster: (BoosterType) -> Unit,
    onBuyRoyalBundle: () -> Unit = {},
    onWatchAdForCoins: () -> Unit = {},
    onClaimBonusCoins: () -> Unit,
    onDismiss: () -> Unit
) {
    val animatedCoins by animateIntAsState(
        targetValue = playerData.coins,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "shopCoins"
    )
    val streakReward = PlayerRepository.computeDailyStreakReward(playerData.dailyLoginStreak)
    val canClaimToday = playerData.canClaimDailyReward
    val bundleCost = 290
    val canAffordBundle = playerData.coins >= bundleCost

    val pulseTransition = rememberInfiniteTransition(label = "shopOfferPulse")
    val offerPulse by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offerScale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Cuerpo principal redondeado crema/oro/azul real
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 34.dp)
                    .shadow(16.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFFCF2), Color(0xFFFFF1CE), Color(0xFFF6DEB0))
                        )
                    )
                    .border(
                        width = 4.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFFF0A0), Color(0xFFE09B12), Color(0xFFA86600))
                        ),
                        shape = RoundedCornerShape(30.dp)
                    )
                    .padding(bottom = 14.dp)
            ) {
                // Cabecera azul zafiro brillante
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3E8CFF), Color(0xFF1A57CC), Color(0xFF0F3585))
                            )
                        )
                        .padding(top = 40.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "TIENDA REAL",
                            color = Color(0xFFFFEC8C),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Black,
                            fontSize = 25.sp,
                            letterSpacing = 1.2.sp,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xFF081F54),
                                    offset = Offset(0f, 3f),
                                    blurRadius = 3f
                                )
                            )
                        )
                        // Pastilla de saldo de monedas
                        Row(
                            modifier = Modifier
                                .shadow(4.dp, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF0D2359))
                                .border(2.dp, Color(0xFFFFD859), RoundedCornerShape(18.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GoldCoinIcon(size = 20.dp)
                            Text(
                                text = "$animatedCoins",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // Contenido scrolleable
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Banner de confirmación / error
                    if (!shopMessage.isNullOrBlank()) {
                        Surface(
                            color = Color(0xFFE7F6EA),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, Color(0xFF2DC653)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = shopMessage,
                                color = Color(0xFF0F5E24),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    // --- OFERTA DESTACADA: PAQUETE REAL ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(if (canAffordBundle) offerPulse else 1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF6B39D9), Color(0xFF3E1B99), Color(0xFF24105E))
                                    )
                                )
                                .border(
                                    width = 3.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFFFFEE96), Color(0xFFE09F18))
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            // Reflejo blanco superior
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth(0.75f)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "PAQUETE REAL",
                                        color = Color(0xFFFFEB82),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        style = TextStyle(
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.55f),
                                                offset = Offset(0f, 2f),
                                                blurRadius = 2f
                                            )
                                        )
                                    )
                                    Text(
                                        text = "1 Martillo · 1 TNT · 1 Mezcla",
                                        color = Color(0xFFECE3FF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ShopMiniPedestal { BoosterCanvasIcon(type = BoosterType.HAMMER, size = 30.dp) }
                                        ShopMiniPedestal { BoosterCanvasIcon(type = BoosterType.DYNAMITE, size = 30.dp) }
                                        ShopMiniPedestal { BoosterCanvasIcon(type = BoosterType.SHUFFLE, size = 30.dp) }
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                ShopBuyPillButton(
                                    price = bundleCost,
                                    enabled = canAffordBundle,
                                    isGold = true,
                                    onClick = onBuyRoyalBundle
                                )
                            }
                        }

                        // Cinta roja "¡OFERTA!" inclinada
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-10).dp, y = (-8).dp)
                                .rotate(4f)
                                .shadow(4.dp, RoundedCornerShape(10.dp))
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFFFF4B4B), Color(0xFFD61A1A)))
                                )
                                .border(1.5.dp, Color(0xFFFFEE96), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "¡AHORRA 100!",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // --- ESTANTE DE BOOSTERS (3 TARJETAS 3D REDONDEADAS) ---
                    Text(
                        text = "POTENCIADORES",
                        color = Color(0xFF6B3E0A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoyalBoosterShelfCard(
                            name = "Martillo",
                            boosterType = BoosterType.HAMMER,
                            ownedCount = playerData.hammer,
                            price = BoosterType.HAMMER.priceCoins,
                            canAfford = playerData.coins >= BoosterType.HAMMER.priceCoins,
                            modifier = Modifier.weight(1f),
                            onBuy = { onBuyBooster(BoosterType.HAMMER) }
                        )
                        RoyalBoosterShelfCard(
                            name = "TNT",
                            boosterType = BoosterType.DYNAMITE,
                            ownedCount = playerData.dynamite,
                            price = BoosterType.DYNAMITE.priceCoins,
                            canAfford = playerData.coins >= BoosterType.DYNAMITE.priceCoins,
                            modifier = Modifier.weight(1f),
                            onBuy = { onBuyBooster(BoosterType.DYNAMITE) }
                        )
                        RoyalBoosterShelfCard(
                            name = "Mezcla",
                            boosterType = BoosterType.SHUFFLE,
                            ownedCount = playerData.shuffle,
                            price = BoosterType.SHUFFLE.priceCoins,
                            canAfford = playerData.coins >= BoosterType.SHUFFLE.priceCoins,
                            modifier = Modifier.weight(1f),
                            onBuy = { onBuyBooster(BoosterType.SHUFFLE) }
                        )
                    }

                    // --- SECCIÓN GRATIS (COFRE DIARIO + ANUNCIO REGULADO) ---
                    Text(
                        text = "TESORO GRATIS",
                        color = Color(0xFF6B3E0A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )

                    // Tarjeta Cofre Diario
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(5.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (canClaimToday) listOf(Color(0xFFFFF8E1), Color(0xFFFFE59E))
                                    else listOf(Color(0xFFF3ECE0), Color(0xFFE7DCCC))
                                )
                            )
                            .border(
                                width = 2.dp,
                                color = if (canClaimToday) Color(0xFFE09B12) else Color(0xFFCBBBA2),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            TreasureChestIcon(
                                isOpen = canClaimToday,
                                isRoyalGold = true,
                                size = 40.dp
                            )
                            Column {
                                Text(
                                    text = "Cofre Diario ${playerData.dailyLoginStreak}/7",
                                    color = Color(0xFF422200),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (canClaimToday) "+$streakReward monedas listas" else "Ya reclamado hoy",
                                    color = if (canClaimToday) Color(0xFF1A822E) else Color(0xFF7B6347),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .shadow(if (canClaimToday) 4.dp else 0.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (canClaimToday) {
                                        Brush.verticalGradient(listOf(Color(0xFF7AF263), Color(0xFF24B536)))
                                    } else {
                                        Brush.verticalGradient(listOf(Color(0xFFB5A999), Color(0xFF918577)))
                                    }
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (canClaimToday) Color(0xFFFFF1A8) else Color(0xFFD6CBBF),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(enabled = canClaimToday, onClick = onClaimBonusCoins)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (canClaimToday) "ABRIR" else "LISTO",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Anuncio bonificado AdMob claramente etiquetado (Política Familias Play Store)
                    RewardedAdActionButton(
                        rewardText = "Ver anuncio · +100 monedas gratis",
                        subtitle = "Publicidad externa opcional para obtener oro en la tienda",
                        onClick = onWatchAdForCoins
                    )
                }
            }

            // Medallón de Tienda Real 3D sobresaliendo arriba al centro
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(3f)
                    .size(72.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF4FA2FF), Color(0xFF1344A8)))
                    )
                    .border(
                        width = 3.5.dp,
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFF4B8), Color(0xFFD68E10))),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_royal_shop),
                    contentDescription = "Tienda Real",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(54.dp)
                )
            }

            // Botón rojo redondo "X" en la esquina superior derecha
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = 22.dp)
                    .zIndex(4f)
                    .size(40.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFD41E1E)))
                    )
                    .border(2.5.dp, Color.White, CircleShape)
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ShopMiniPedestal(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.5.dp, Color(0xFFFFE58A).copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun RoyalBoosterShelfCard(
    name: String,
    boosterType: BoosterType,
    ownedCount: Int,
    price: Int,
    canAfford: Boolean,
    modifier: Modifier = Modifier,
    onBuy: () -> Unit
) {
    Column(
        modifier = modifier
            .shadow(5.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF4DC)))
            )
            .border(2.dp, Color(0xFFE0A422), RoundedCornerShape(20.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF72B6FF).copy(alpha = 0.45f), Color(0xFF1A5BD6).copy(alpha = 0.14f))
                        )
                    )
            )
            BoosterCanvasIcon(type = boosterType, size = 48.dp)
            // Badge cantidad actual
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1647A8))
                    .border(1.5.dp, Color.White, RoundedCornerShape(10.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "x$ownedCount",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 10.sp
                )
            }
        }

        Text(
            text = name,
            color = Color(0xFF422200),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        ShopBuyPillButton(
            price = price,
            enabled = canAfford,
            isGold = false,
            onClick = onBuy,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ShopBuyPillButton(
    price: Int,
    enabled: Boolean,
    isGold: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = when {
        !enabled -> Brush.verticalGradient(listOf(Color(0xFFB5A999), Color(0xFF8C8175)))
        isGold -> Brush.verticalGradient(listOf(Color(0xFFFFEE7A), Color(0xFFF2A10D)))
        else -> Brush.verticalGradient(listOf(Color(0xFF7AF263), Color(0xFF24B536)))
    }
    val borderColor = when {
        !enabled -> Color(0xFFD6CBBF)
        isGold -> Color(0xFFFFF8CC)
        else -> Color(0xFFFFF1A8)
    }
    val textColor = if (isGold && enabled) Color(0xFF422200) else Color.White

    Row(
        modifier = modifier
            .shadow(if (enabled) 4.dp else 0.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        GoldCoinIcon(size = 16.dp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$price",
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
    }
}
