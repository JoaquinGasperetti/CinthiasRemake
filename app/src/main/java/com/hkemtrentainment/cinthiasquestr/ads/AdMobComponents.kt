package com.hkemtrentainment.cinthiasquestr.ads

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.hkemtrentainment.cinthiasquestr.CinthiasQuestApp
import kotlinx.coroutines.delay

/**
 * Paleta neutral exclusiva para superficies publicitarias.
 * Se diferencia deliberadamente del estilo medieval/pergamino del juego para cumplir
 * los Google Play Families Ad Format Requirements ("Unclear ads/offers").
 */
private object AdSurfacePalette {
    val ContainerBg = Color(0xFF14171C)
    val CardBg = Color(0xFF1B2028)
    val BorderNeutral = Color(0xFF475569)
    val DividerNeutral = Color(0xFF334155)
    val BadgeBg = Color(0xFFF59E0B)
    val BadgeText = Color(0xFF111827)
    val ActionBg = Color(0xFF2563EB)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
}

/**
 * Etiqueta de alta legibilidad ("ANUNCIO" / "PUBLICIDAD") para distinguir cualquier
 * anuncio o botón de anuncio bonificado del contenido propio del juego.
 */
@Composable
fun AdDisclosureBadge(
    text: String = "ANUNCIO",
    modifier: Modifier = Modifier
) {
    Surface(
        color = AdSurfacePalette.BadgeBg,
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = AdSurfacePalette.BadgeText,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * Botón dedicado para anuncios bonificados (Rewarded / Rewarded Interstitial),
 * con estética neutral separada del estilo medieval del juego y etiqueta explícita
 * "ANUNCIO" para cumplir Google Play Families Ad Format Requirements.
 */
@Composable
fun RewardedAdActionButton(
    rewardText: String,
    modifier: Modifier = Modifier,
    badgeText: String = "ANUNCIO",
    subtitle: String = "Publicidad externa opcional · Mira un anuncio para obtener esta recompensa",
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xFFF5F8FF),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, Color(0xFF93B4F5)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B6CE6))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.OndemandVideo,
                    contentDescription = "Anuncio de video",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdDisclosureBadge(text = badgeText)
                    Text(
                        text = rewardText,
                        color = Color(0xFF102A63),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
                Text(
                    text = subtitle,
                    color = Color(0xFF4F6694),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

/**
 * Banner Adaptativo Anclado oficial de Google AdMob (`ca-app-pub-2266949018056491/2593606728`)
 * en un contenedor neutral y claramente etiquetado como "PUBLICIDAD" para separarlo
 * del contenido e interfaz del juego según Google Play Families Ad Format Requirements.
 */
@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    adUnitId: String = AdPacingPolicy.BANNER_AD_UNIT_ID
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val adWidthDp = configuration.screenWidthDp.coerceAtLeast(320)
    var isAdLoaded by remember { mutableStateOf(false) }

    // Siempre reservamos la altura del banner para que la UI no salte al cargar,
    // pero NO mostramos marco ni texto "PUBLICIDAD" mientras no haya un anuncio visible.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .then(
                if (isAdLoaded && !isPreview) {
                    Modifier.background(AdSurfacePalette.ContainerBg)
                } else {
                    Modifier
                }
            ),
        verticalArrangement = Arrangement.Bottom
    ) {
        if (isAdLoaded && !isPreview) {
            HorizontalDivider(
                thickness = 1.dp,
                color = AdSurfacePalette.DividerNeutral
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AdDisclosureBadge(text = "PUBLICIDAD")
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Anuncio externo",
                    color = AdSurfacePalette.TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        if (!isPreview) {
            val adMobManager = remember(context) {
                (context.applicationContext as? CinthiasQuestApp)?.adMobManager
            }

            val adView = remember(context, adUnitId, adWidthDp) {
                AdView(context).apply {
                    this.adUnitId = adUnitId
                    setAdSize(
                        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                            context,
                            adWidthDp
                        )
                    )
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            isAdLoaded = true
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            isAdLoaded = false
                        }

                    }
                    adMobManager?.buildAtpAdRequest()?.let { request ->
                        loadAd(request)
                    }
                }
            }

            DisposableEffect(adView) {
                onDispose {
                    adView.destroy()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Pantalla de introducción obligatoria para el formato **Intersticial Bonificado**
 * (`ca-app-pub-2266949018056491/3527414441`).
 *
 * Diseñada con estética neutral (sin pergamino ni personajes del juego) para distinguir
 * claramente la oferta publicitaria del contenido del juego, cumpliendo tanto la política
 * de Rewarded Interstitial de AdMob como Google Play Families Ad Format Requirements.
 */
@Composable
fun RewardedInterstitialIntroDialog(
    rewardCoins: Int = 60,
    title: String = "ANUNCIO CON RECOMPENSA",
    subtitle: String = "Mira un anuncio externo opcional para recibir monedas en el juego.",
    countdownSeconds: Int = 3,
    onStartAdNow: () -> Unit,
    onSkipAd: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(countdownSeconds.coerceAtLeast(1)) }
    var hasTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0 && !hasTriggered) {
            delay(1000L)
            secondsLeft--
        }
        if (!hasTriggered && secondsLeft <= 0) {
            hasTriggered = true
            onStartAdNow()
        }
    }

    val progressFraction by animateFloatAsState(
        targetValue = (secondsLeft.toFloat() / countdownSeconds.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 900, easing = LinearEasing),
        label = "introCountdownProgress"
    )

    Dialog(
        onDismissRequest = {
            if (!hasTriggered) {
                hasTriggered = true
                onSkipAd()
            }
        },
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            color = AdSurfacePalette.CardBg,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, AdSurfacePalette.BorderNeutral),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdDisclosureBadge(text = "PUBLICIDAD")
                    Text(
                        text = "ANUNCIO EXTERNO OPCIONAL",
                        color = AdSurfacePalette.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                }

                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = AdSurfacePalette.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AdSurfacePalette.TextSecondary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = AdSurfacePalette.ContainerBg,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AdSurfacePalette.DividerNeutral),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = AdSurfacePalette.CardBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AdSurfacePalette.BorderNeutral),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.OndemandVideo,
                                    contentDescription = "Anuncio",
                                    tint = AdSurfacePalette.BadgeBg,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RECOMPENSA POR VER EL ANUNCIO",
                                color = AdSurfacePalette.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "+$rewardCoins Monedas de Oro",
                                color = AdSurfacePalette.BadgeBg,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "El anuncio comienza en ${secondsLeft}s...",
                                color = AdSurfacePalette.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Barra de cuenta regresiva
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(AdSurfacePalette.ContainerBg)
                        .border(1.dp, AdSurfacePalette.DividerNeutral, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction)
                            .clip(CircleShape)
                            .background(AdSurfacePalette.BadgeBg)
                    )
                }

                Button(
                    onClick = {
                        if (!hasTriggered) {
                            hasTriggered = true
                            onStartAdNow()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdSurfacePalette.ActionBg,
                        contentColor = AdSurfacePalette.TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "VER ANUNCIO (+$rewardCoins ORO)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (!hasTriggered) {
                            hasTriggered = true
                            onSkipAd()
                        }
                    },
                    border = BorderStroke(1.dp, AdSurfacePalette.BorderNeutral),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = AdSurfacePalette.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "No, gracias · Continuar sin anuncio",
                        color = AdSurfacePalette.TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
