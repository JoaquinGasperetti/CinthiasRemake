package com.hkemtrentainment.cinthiasquestr.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.hkemtrentainment.cinthiasquestr.R
import com.hkemtrentainment.cinthiasquestr.ui.gameboard.BoosterType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Paleta cromática diegética extraída de los assets reales de Cinthia's Quest:
 * - Piedra y pizarra de mazmorra (`bg_game.png` / `ui_top_bar.png`)
 * - Pergamino envejecido (`board_frame.png`)
 * - Bronce antiguo, oro real y contornos de tinta negra (`cinthia_idle_01.png`)
 */
object MedievalPalette {
    // Paleta Royal Match: Azul Zafiro brillante, Oro pulido y Crema cálida
    val InkOutline = Color(0xFF0B2559)
    val DungeonAbyss = Color(0xFF0A245C)
    val IronDark = Color(0xFF0F357D)
    val IronSlate = Color(0xFF1B57C2)
    val IronHighlight = Color(0xFF3478F6)

    val BrassFrame = Color(0xFFE0A422)
    val BrassDark = Color(0xFF9C6606)
    val GoldBright = Color(0xFFFFE16B)
    val GoldMid = Color(0xFFF6B92A)
    val GoldDeep = Color(0xFFC27B08)

    val ParchmentLight = Color(0xFFFFFBF0)
    val ParchmentMid = Color(0xFFFFF3D4)
    val ParchmentDark = Color(0xFFF5DFAF)
    val ParchmentTextDark = Color(0xFF3B2412)
    val ParchmentTextMuted = Color(0xFF6B4A2E)

    val EmeraldTop = Color(0xFF4BE36E)
    val EmeraldBottom = Color(0xFF1FA845)
    val EmeraldLip = Color(0xFF0E6826)

    val CrimsonTop = Color(0xFFFF5F5F)
    val CrimsonBottom = Color(0xFFD62B2B)
    val CrimsonLip = Color(0xFF8A1414)

    val CobaltTop = Color(0xFF4DA3FF)
    val CobaltBottom = Color(0xFF1661D8)
    val CobaltLip = Color(0xFF0A3787)
}

enum class ArcadeButtonStyle(
    val topColor: Color,
    val bottomColor: Color,
    val lipColor: Color,
    val contentColor: Color,
    val borderColor: Color = MedievalPalette.InkOutline
) {
    EMERALD_PLAY(
        topColor = Color(0xFF7AF263),
        bottomColor = Color(0xFF27B837),
        lipColor = Color(0xFF0F6B1E),
        contentColor = Color.White,
        borderColor = Color(0xFFFFF1A8)
    ),
    ROYAL_GOLD(
        topColor = Color(0xFFFFEC7A),
        bottomColor = Color(0xFFF2A10D),
        lipColor = Color(0xFF9C5900),
        contentColor = Color(0xFF422200),
        borderColor = Color(0xFFFFF8CC)
    ),
    CRIMSON_ALERT(
        topColor = Color(0xFFFF6E6E),
        bottomColor = Color(0xFFD92626),
        lipColor = Color(0xFF801111),
        contentColor = Color.White,
        borderColor = Color(0xFFFFD1D1)
    ),
    IRON_SLATE(
        topColor = Color(0xFF4292FF),
        bottomColor = Color(0xFF1656C9),
        lipColor = Color(0xFF0A2E75),
        contentColor = Color.White,
        borderColor = Color(0xFFFFE58A)
    ),
    COBALT_MAGIC(
        topColor = Color(0xFF5CC8FF),
        bottomColor = Color(0xFF1B74E8),
        lipColor = Color(0xFF0B3F8F),
        contentColor = Color.White,
        borderColor = Color(0xFFCDEEFF)
    )
}

/**
 * Botón táctil 3D con bisel físico inferior, brillo especular superior y compresión real al presionar.
 * Sustituye los botones planos de Material 3 para lograr un acabado de juego móvil de alta retención.
 */
@Composable
fun ChunkyArcadeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ArcadeButtonStyle = ArcadeButtonStyle.ROYAL_GOLD,
    enabled: Boolean = true,
    cornerRadius: Dp = 22.dp,
    lipHeight: Dp = 5.dp,
    badgeCount: Int = 0,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipHeight - 1.dp else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "buttonPressOffset"
    )

    val topCol = if (enabled) style.topColor else Color(0xFF6D6369)
    val botCol = if (enabled) style.bottomColor else Color(0xFF494146)
    val lipCol = if (enabled) style.lipColor else Color(0xFF282326)
    val txtCol = if (enabled) style.contentColor else Color(0xFFBDB3B8)

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        // Base 3D inferior (Labio / Sombra sólida)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = lipHeight)
                .clip(RoundedCornerShape(cornerRadius))
                .background(lipCol)
                .border(2.5.dp, style.borderColor, RoundedCornerShape(cornerRadius))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }

        // Cara frontal que desciende físicamente al tocar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(cornerRadius))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(topCol, botCol)
                    )
                )
                .border(2.5.dp, style.borderColor, RoundedCornerShape(cornerRadius))
        ) {
            // Reflejo especular superior estilo arcade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (enabled) 0.32f else 0.12f))
                    .align(Alignment.TopCenter)
            )

            CompositionLocalProvider(LocalContentColor provides txtCol) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 42.dp)
                        .padding(contentPadding),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }

        if (badgeCount > 0) {
            NotificationBadgeDot(
                text = "$badgeCount",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
            )
        }
    }
}

/**
 * Contenedor diegético de Pergamino Real con textura de `board_frame.png` y remaches de bronce en las esquinas.
 */
@Composable
fun RoyalParchmentCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    borderColor: Color = MedievalPalette.InkOutline,
    accentTrimColor: Color = MedievalPalette.GoldMid,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .shadow(14.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFCF2),
                        Color(0xFFFFF1CE),
                        Color(0xFFF6DEB0)
                    )
                )
            )
            .border(
                width = 4.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF0A0),
                        accentTrimColor,
                        Color(0xFFA86600)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Panel diegético de Hierro Forjado y Bronce (inspirado en `ui_top_bar.png`).
 */
@Composable
fun ForgedIronPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    trimColor: Color = MedievalPalette.GoldBright,
    borderWidth: Dp = 2.5.dp,
    showCornerRivets: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(8.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3E8CFF),
                        Color(0xFF1A57CC),
                        Color(0xFF0F3585)
                    )
                )
            )
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF4B8),
                        trimColor,
                        Color(0xFFC9820B)
                    )
                ),
                shape = shape
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Punto de notificación pulsante de alta visibilidad (Live-Ops Attention Hook).
 */
@Composable
fun NotificationBadgeDot(
    text: String = "!",
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "badgePulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(22.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFF5252), Color(0xFFB71C1C))
                )
            )
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Botón de acceso rápido lateral (Side Dock) estilo Royal Match / Brawl Stars,
 * con icono diegético, barra o etiqueta de progreso y globo de notificación.
 */
@Composable
fun SideDockActionButton(
    label: String,
    progressText: String,
    hasAlert: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val yOffset by animateDpAsState(
        targetValue = if (isPressed) 3.dp else 0.dp,
        animationSpec = tween(60),
        label = "dockPress"
    )

    Box(
        modifier = modifier
            .width(74.dp)
            .offset(y = yOffset)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MedievalPalette.IronHighlight,
                                MedievalPalette.IronDark
                            )
                        )
                    )
                    .border(2.5.dp, MedievalPalette.InkOutline, RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
                        .border(1.5.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                    content = iconContent
                )
            }

            // Pastilla inferior con estado/progreso
            Surface(
                modifier = Modifier.offset(y = (-7).dp),
                color = MedievalPalette.IronDark,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, accentColor)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label.uppercase(),
                        color = Color(0xFFF6EAD4),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = progressText,
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }

        if (hasAlert) {
            NotificationBadgeDot(
                text = "!",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-2).dp, y = (-4).dp)
            )
        }
    }
}

/**
 * Fondo de partículas de antorcha y brasas flotantes renderizadas en Canvas sobre la mazmorra.
 */
@Composable
fun TorchEmbersOverlay(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "torchEmbers")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emberPhase"
    )
    val torchFlicker by infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "torchFlicker"
    )

    val seeds = remember {
        List(22) { idx ->
            val x = ((idx * 37) % 100) / 100f
            val yOffset = ((idx * 53) % 100) / 100f
            val speed = 0.6f + (idx % 5) * 0.2f
            val radius = 2.2f + (idx % 4) * 1.3f
            floatArrayOf(x, yOffset, speed, radius)
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Resplandor cálido de la antorcha en la pared superior izquierda (coincide con bg_game.png)
        val torchCenter = Offset(size.width * 0.365f, size.height * 0.135f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF9800).copy(alpha = 0.24f * torchFlicker),
                    Color(0xFFFF5722).copy(alpha = 0.08f * torchFlicker),
                    Color.Transparent
                ),
                center = torchCenter,
                radius = size.minDimension * 0.45f * torchFlicker
            ),
            radius = size.minDimension * 0.45f * torchFlicker,
            center = torchCenter
        )

        seeds.forEachIndexed { idx, seed ->
            val rawY = (seed[1] - phase * seed[2]) % 1f
            val normY = if (rawY < 0f) rawY + 1f else rawY
            val sway = sin((phase * 2f * PI + idx).toFloat()) * 14.dp.toPx()
            val px = seed[0] * size.width + sway
            val py = normY * size.height
            val alpha = (sin(normY * PI).toFloat()).coerceIn(0f, 1f) * 0.65f
            val color = if (idx % 3 == 0) Color(0xFFFFD54F) else Color(0xFFFF7043)

            drawCircle(
                color = color.copy(alpha = alpha),
                radius = seed[3].dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

// ============================================================================
// ICONOGRAFÍA VECTORIAL / CANVAS DIEGÉTICA (CERO EMOJIS UNICODE)
// ============================================================================

/**
 * Moneda de Oro Real dibujada en Canvas con bisel metálico y corona grabada.
 */
@Composable
fun GoldCoinIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_royal_coin),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Estrella Real facetada con borde de tinta y centro brillante.
 */
@Composable
fun RoyalStarIcon(
    filled: Boolean = true,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    val colorFilter = if (filled) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    Image(
        painter = painterResource(id = R.drawable.ic_royal_star),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        colorFilter = colorFilter,
        alpha = if (filled) 1f else 0.42f,
        modifier = modifier.size(size)
    )
}

private fun createStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
    val path = Path()
    val angleStep = (PI / 5.0).toFloat()
    var angle = (-PI / 2.0).toFloat()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + cos(angle) * r
        val y = cy + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
    return path
}

/**
 * Llama de Racha de Victorias (Win Streak Flame) dibujada en Canvas.
 */
@Composable
fun StreakFlameIcon(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_royal_flame),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Cofre del Tesoro Medieval dibujado en Canvas (para Racha Diaria y Cofre de Estrellas).
 */
@Composable
fun TreasureChestIcon(
    isOpen: Boolean = false,
    isRoyalGold: Boolean = false,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_royal_chest),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        alpha = if (isOpen) 1f else 0.94f,
        modifier = modifier.size(size)
    )
}

/**
 * Iconografía personalizada en Canvas para los 3 Boosters del juego:
 * - HAMMER: Martillo de Guerra Forjado (reemplaza Icons.Default.Build)
 * - DYNAMITE: Bomba Real con mecha encendida (reemplaza Icons.Default.Clear)
 * - SHUFFLE: Remolino Arcano de Gemas (reemplaza Icons.Default.Refresh)
 */
@Composable
fun BoosterCanvasIcon(
    type: BoosterType,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val iconRes = when (type) {
        BoosterType.HAMMER -> R.drawable.ic_booster_hammer
        BoosterType.ARROW -> R.drawable.ic_booster_arrow
        BoosterType.CANNON -> R.drawable.ic_booster_cannon
        BoosterType.SHUFFLE -> R.drawable.ic_booster_shuffle
        BoosterType.DYNAMITE -> R.drawable.ic_booster_dynamite
    }
    Image(
        painter = painterResource(id = iconRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

private fun DrawScope.drawWarHammer() {
    val w = size.width
    val h = size.height
    // Mango de madera diagonal
    drawLine(
        color = MedievalPalette.InkOutline,
        start = Offset(w * 0.22f, h * 0.82f),
        end = Offset(w * 0.68f, h * 0.34f),
        strokeWidth = w * 0.20f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF8D5524),
        start = Offset(w * 0.22f, h * 0.82f),
        end = Offset(w * 0.68f, h * 0.34f),
        strokeWidth = w * 0.12f,
        cap = StrokeCap.Round
    )
    // Cabeza del martillo de acero y oro
    val headPath = Path().apply {
        moveTo(w * 0.42f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.48f)
        lineTo(w * 0.72f, h * 0.64f)
        lineTo(w * 0.28f, h * 0.32f)
        close()
    }
    drawPath(
        path = headPath,
        color = MedievalPalette.InkOutline,
        style = Stroke(width = w * 0.10f, join = StrokeJoin.Round)
    )
    drawPath(
        path = headPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFECEFF1), Color(0xFF90A4AE), Color(0xFF546E7A))
        )
    )
    // Anillo dorado central
    drawCircle(
        color = Color(0xFFFFCA28),
        radius = w * 0.09f,
        center = Offset(w * 0.57f, h * 0.40f)
    )
}

private fun DrawScope.drawRoyalBomb() {
    val w = size.width
    val h = size.height
    val bombCenter = Offset(w * 0.46f, h * 0.58f)
    val bombRadius = w * 0.32f

    // Mecha curva
    val fusePath = Path().apply {
        moveTo(w * 0.58f, h * 0.32f)
        quadraticTo(w * 0.72f, h * 0.14f, w * 0.84f, h * 0.22f)
    }
    drawPath(
        path = fusePath,
        color = Color(0xFFD7CCC8),
        style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
    )
    // Chispa brillante
    drawCircle(
        color = Color(0xFFFF5722),
        radius = w * 0.12f,
        center = Offset(w * 0.84f, h * 0.22f)
    )
    drawCircle(
        color = Color(0xFFFFF59D),
        radius = w * 0.06f,
        center = Offset(w * 0.84f, h * 0.22f)
    )

    // Esfera de bomba
    drawCircle(
        color = MedievalPalette.InkOutline,
        radius = bombRadius + w * 0.04f,
        center = bombCenter
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF546E7A), Color(0xFF263238), Color(0xFF11171A)),
            center = Offset(bombCenter.x - bombRadius * 0.3f, bombCenter.y - bombRadius * 0.3f),
            radius = bombRadius * 1.4f
        ),
        radius = bombRadius,
        center = bombCenter
    )
    // Banda dorada real
    drawCircle(
        color = Color(0xFFFFCA28),
        radius = bombRadius * 0.45f,
        center = bombCenter,
        style = Stroke(width = w * 0.06f)
    )
}

private fun DrawScope.drawArcaneShuffle() {
    val w = size.width
    val c = center
    val r = w * 0.32f

    drawArc(
        color = Color(0xFF4FC3F7),
        startAngle = 25f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2, r * 2),
        style = Stroke(width = w * 0.12f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFFFFCA28),
        startAngle = 205f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2, r * 2),
        style = Stroke(width = w * 0.12f, cap = StrokeCap.Round)
    )
    drawCircle(
        color = Color.White,
        radius = w * 0.11f,
        center = c
    )
}

/**
 * Escudo Real de Rango / Maestría dibujado en Canvas.
 */
@Composable
fun KnightShieldIcon(
    rankTier: Int = 1,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.88f, h * 0.20f)
            lineTo(w * 0.84f, h * 0.58f)
            quadraticTo(w * 0.76f, h * 0.84f, w * 0.5f, h * 0.95f)
            quadraticTo(w * 0.24f, h * 0.84f, w * 0.16f, h * 0.58f)
            lineTo(w * 0.12f, h * 0.20f)
            close()
        }
        val shieldColors = when (rankTier) {
            1 -> listOf(Color(0xFF8D6E63), Color(0xFF4E342E))
            2 -> listOf(Color(0xFF42A5F5), Color(0xFF1565C0))
            3 -> listOf(Color(0xFFAB47BC), Color(0xFF6A1B9A))
            4 -> listOf(Color(0xFFFFCA28), Color(0xFFE65100))
            else -> listOf(Color(0xFFFF5252), Color(0xFFB71C1C))
        }
        drawPath(
            path = shield,
            color = MedievalPalette.InkOutline,
            style = Stroke(width = w * 0.12f, join = StrokeJoin.Round)
        )
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(shieldColors)
        )
        drawPath(
            path = shield,
            color = Color(0xFFFFD54F),
            style = Stroke(width = w * 0.06f, join = StrokeJoin.Round)
        )
        // Estrella central del escudo
        val star = createStarPath(w * 0.5f, h * 0.48f, w * 0.22f, w * 0.10f)
        drawPath(path = star, color = Color(0xFFFFF59D))
    }
}

/**
 * Pergamino de Misiones dibujado en Canvas.
 */
@Composable
fun QuestScrollIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_royal_scroll),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Corona de Jefe / Victoria dibujada en Canvas.
 */
@Composable
fun RoyalCrownIcon(modifier: Modifier = Modifier, size: Dp = 22.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_royal_crown),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

private fun DrawScope.drawRoyalArrow() {
    val w = size.width
    val h = size.height
    val midY = h * 0.5f
    // Cuerpo de flecha horizontal dorada/azul estilo Royal Match
    drawLine(
        color = Color(0xFF0B2559),
        start = Offset(w * 0.12f, midY),
        end = Offset(w * 0.88f, midY),
        strokeWidth = w * 0.20f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFFFD54F),
        start = Offset(w * 0.14f, midY),
        end = Offset(w * 0.86f, midY),
        strokeWidth = w * 0.12f,
        cap = StrokeCap.Round
    )
    // Punta derecha
    val rightTip = Path().apply {
        moveTo(w * 0.94f, midY)
        lineTo(w * 0.66f, h * 0.24f)
        lineTo(w * 0.66f, h * 0.76f)
        close()
    }
    drawPath(rightTip, Color(0xFFFF5252))
    drawPath(rightTip, Color(0xFF0B2559), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
    // Punta izquierda
    val leftTip = Path().apply {
        moveTo(w * 0.06f, midY)
        lineTo(w * 0.34f, h * 0.24f)
        lineTo(w * 0.34f, h * 0.76f)
        close()
    }
    drawPath(leftTip, Color(0xFF40C4FF))
    drawPath(leftTip, Color(0xFF0B2559), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
}

private fun DrawScope.drawRoyalCannon() {
    val w = size.width
    val h = size.height
    val midX = w * 0.5f
    // Flecha / Cañón vertical estilo Royal Match
    drawLine(
        color = Color(0xFF0B2559),
        start = Offset(midX, h * 0.12f),
        end = Offset(midX, h * 0.88f),
        strokeWidth = w * 0.20f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFFFD54F),
        start = Offset(midX, h * 0.14f),
        end = Offset(midX, h * 0.86f),
        strokeWidth = w * 0.12f,
        cap = StrokeCap.Round
    )
    val topTip = Path().apply {
        moveTo(midX, h * 0.06f)
        lineTo(w * 0.24f, h * 0.34f)
        lineTo(w * 0.76f, h * 0.34f)
        close()
    }
    drawPath(topTip, Color(0xFFFF5252))
    drawPath(topTip, Color(0xFF0B2559), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
    val botTip = Path().apply {
        moveTo(midX, h * 0.94f)
        lineTo(w * 0.24f, h * 0.66f)
        lineTo(w * 0.76f, h * 0.66f)
        close()
    }
    drawPath(botTip, Color(0xFF40C4FF))
    drawPath(botTip, Color(0xFF0B2559), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
}

/**
 * Marco maestro idéntico al diseño de la Tienda Real (ShopDialog):
 * cuerpo crema/oro biselado (30.dp), cabecera azul zafiro brillante,
 * medallón 3D circular sobresaliendo arriba y botón rojo "X" opcional.
 */
@Composable
fun RoyalDialogChrome(
    title: String,
    iconRes: Int,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerTopColor: Color = Color(0xFF3E8CFF),
    headerMidColor: Color = Color(0xFF1A57CC),
    headerBottomColor: Color = Color(0xFF0F3585),
    onDismiss: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(headerTopColor, headerMidColor, headerBottomColor)
                        )
                    )
                    .padding(top = 40.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = title,
                        color = Color(0xFFFFEC8C),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = 23.sp,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color(0xFF081F54),
                                offset = Offset(0f, 3f),
                                blurRadius = 3f
                            )
                        )
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = Color(0xFFE6F0FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            content()
        }

        // Medallón circular 3D sobresaliendo arriba al centro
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
                painter = painterResource(id = iconRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(52.dp)
            )
        }

        // Botón rojo redondo "X" en la esquina superior derecha
        if (onDismiss != null) {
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
