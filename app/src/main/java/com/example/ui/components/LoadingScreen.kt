package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TncfContent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Authentic Mojang Studios palette (bright Mojang Red + crisp White)
private val MojangRed = Color(0xFFEF323D)
private val MojangDeepRed = Color(0xFFD91E2A)
private val MojangWhite = Color(0xFFFFFFFF)

private data class MojangThingSpec(
    val startAngleDeg: Float,
    val startRadiusFactor: Float,
    val sizeDp: Float,
    val spinDeg: Float,
    val isHollow: Boolean,
    val isCircle: Boolean,
    val delayFraction: Float
)

private val mojangThings = listOf(
    MojangThingSpec(-145f, 1.35f, 26f, -180f, isHollow = false, isCircle = false, delayFraction = 0.00f),
    MojangThingSpec(-40f, 1.45f, 22f, 270f, isHollow = true, isCircle = false, delayFraction = 0.06f),
    MojangThingSpec(35f, 1.30f, 28f, 180f, isHollow = false, isCircle = false, delayFraction = 0.04f),
    MojangThingSpec(140f, 1.40f, 20f, -270f, isHollow = true, isCircle = false, delayFraction = 0.10f),
    MojangThingSpec(-90f, 1.15f, 18f, 360f, isHollow = false, isCircle = true, delayFraction = 0.12f),
    MojangThingSpec(90f, 1.20f, 24f, -180f, isHollow = false, isCircle = false, delayFraction = 0.08f),
    MojangThingSpec(175f, 1.50f, 16f, 225f, isHollow = true, isCircle = false, delayFraction = 0.14f),
    MojangThingSpec(10f, 1.42f, 18f, -225f, isHollow = false, isCircle = true, delayFraction = 0.16f)
)

@Composable
fun LoadingScreen(
    progress: Float,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
    startupId: String? = null,
    playIntroSound: Boolean = true
) {
    StartupIntroChimeEffect(enabled = playIntroSound)
    // Authentic Mojang Studios (Minecraft / Minecraft Dungeons) animation sequence:
    // 1. Tumbling white geometric "Mojang Things" bounce, flip, and converge into the center on bright Mojang Red
    // 2. White square emblem crest snaps in cleanly with a sharp Mojang bounce
    // 3. Emblem shifts into lockup as the bold white head title ("TNCF") wipes in cleanly
    // 4. Wide-tracked studio motto ("WE PREACH CHRIST THE CRUCIFIED") wipes into place below
    // 5. Crisp white pixel-clean loading bar fills at the bottom
    val thingsConverge = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.15f) }
    val emblemRotation = remember { Animatable(-90f) }
    val titleWipe = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    var showBottomBar by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        // Phase 1: Mojang Things swirl & snap into center
        launch {
            thingsConverge.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }
        delay(320L)
        // Phase 2: Square emblem pops & locks upright
        launch {
            emblemRotation.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        emblemScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        // Phase 3: Horizontal Mojang-style curtain wipe reveals the head title + studio motto
        titleWipe.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
        subtitleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mojang_ambient")
    val ambientFloat by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_squares"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing),
        label = "mojang_loading_bar"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MojangRed)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onContinueClick
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        val isWideTablet = maxWidth >= 680.dp
        val isCompactHeight = maxHeight < 580.dp
        val emblemSize = when {
            isCompactHeight -> 78.dp
            isWideTablet -> 108.dp
            else -> 92.dp
        }

        // Subtle Mojang Red square vignette + animated geometric "Mojang Things" converging into the emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle darker red edge vignette just like the Mojang Studios video bumper
            drawRect(
                color = MojangDeepRed.copy(alpha = 0.22f),
                size = size
            )
            drawCircle(
                color = MojangRed,
                radius = size.minDimension * 0.56f,
                center = Offset(size.width / 2f, size.height * 0.45f)
            )

            // Converging "Mojang Things" geometric white blocks
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val maxOrbit = size.minDimension * 0.42f
            val baseT = thingsConverge.value

            for (thing in mojangThings) {
                val localT = ((baseT - thing.delayFraction) / (1f - thing.delayFraction))
                    .coerceIn(0f, 1f)
                if (localT in 0.01f..0.98f) {
                    val eased = 1f - (1f - localT) * (1f - localT)
                    val radius = maxOrbit * thing.startRadiusFactor * (1f - eased)
                    val angleRad = (thing.startAngleDeg + eased * 45f) * (PI / 180.0)
                    val bounceOffset = sin(eased * PI).toFloat() * 18.dp.toPx()
                    val cx = center.x + (cos(angleRad) * radius).toFloat()
                    val cy = center.y + (sin(angleRad) * radius).toFloat() - bounceOffset
                    val boxPx = thing.sizeDp.dp.toPx() * (1f - eased * 0.35f)
                    val alpha = if (localT < 0.15f) localT / 0.15f else (1f - localT).coerceIn(0f, 1f) * 1.15f

                    rotate(degrees = thing.spinDeg * eased, pivot = Offset(cx, cy)) {
                        if (thing.isCircle) {
                            drawCircle(
                                color = MojangWhite.copy(alpha = alpha.coerceIn(0f, 0.95f)),
                                radius = boxPx * 0.45f,
                                center = Offset(cx, cy)
                            )
                        } else {
                            val topLeft = Offset(cx - boxPx / 2f, cy - boxPx / 2f)
                            val cr = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            if (thing.isHollow) {
                                drawRoundRect(
                                    color = MojangWhite.copy(alpha = alpha.coerceIn(0f, 0.95f)),
                                    topLeft = topLeft,
                                    size = Size(boxPx, boxPx),
                                    cornerRadius = cr,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            } else {
                                drawRoundRect(
                                    color = MojangWhite.copy(alpha = alpha.coerceIn(0f, 0.95f)),
                                    topLeft = topLeft,
                                    size = Size(boxPx, boxPx),
                                    cornerRadius = cr
                                )
                            }
                        }
                    }
                }
            }

            // Subtle ambient floating outline squares in corners (Minecraft Dungeons touch)
            val drift = sin(ambientFloat * 2f * PI).toFloat() * 6.dp.toPx()
            drawRoundRect(
                color = MojangWhite.copy(alpha = 0.08f),
                topLeft = Offset(size.width * 0.10f, size.height * 0.18f + drift),
                size = Size(18.dp.toPx(), 18.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            drawRoundRect(
                color = MojangWhite.copy(alpha = 0.08f),
                topLeft = Offset(size.width * 0.84f, size.height * 0.72f - drift),
                size = Size(22.dp.toPx(), 22.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Main Center Mojang Studios Lockup:
        // Emblem + Head Title ("TNCF") + Studio Subtitle ("WE PREACH CHRIST THE CRUCIFIED")
        if (isWideTablet) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                MojangCrestTile(
                    size = emblemSize,
                    scale = emblemScale.value,
                    rotation = emblemRotation.value
                )
                Spacer(modifier = Modifier.width(26.dp))
                MojangWordmarkBlock(
                    wipeFraction = titleWipe.value,
                    subtitleAlpha = subtitleAlpha.value,
                    isWideTablet = true,
                    alignStart = true
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MojangCrestTile(
                    size = emblemSize,
                    scale = emblemScale.value,
                    rotation = emblemRotation.value
                )
                Spacer(modifier = Modifier.height(if (isCompactHeight) 16.dp else 24.dp))
                MojangWordmarkBlock(
                    wipeFraction = titleWipe.value,
                    subtitleAlpha = subtitleAlpha.value,
                    isWideTablet = false,
                    alignStart = false
                )
            }
        }

        // Bottom crisp white Minecraft / Mojang loading progress bar
        AnimatedVisibility(
            visible = showBottomBar,
            enter = fadeIn(tween(260)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = if (isWideTablet) 420.dp else 300.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!startupId.isNullOrBlank()) {
                    Text(
                        text = "STARTUP ID: $startupId",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MojangWhite.copy(alpha = 0.78f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.0.sp
                        ),
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .testTag("loading_startup_id_text")
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .border(2.dp, MojangWhite, RoundedCornerShape(2.dp))
                        .padding(2.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                            .background(MojangWhite)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Loading…",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MojangWhite.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                    )
                    TextButton(
                        onClick = onContinueClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("loading_enter_button")
                    ) {
                        Text(
                            text = "Enter",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MojangWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MojangCrestTile(
    size: androidx.compose.ui.unit.Dp,
    scale: Float,
    rotation: Float
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .scale(scale)
            .rotate(rotation)
            .clip(RoundedCornerShape(16.dp))
            .background(MojangWhite)
            .padding(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_official_tncf_logo),
            contentDescription = "The Nottingham Christian Fellowship official logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .testTag("loading_logo_image")
        )
    }
}

@Composable
private fun MojangWordmarkBlock(
    wipeFraction: Float,
    subtitleAlpha: Float,
    isWideTablet: Boolean,
    alignStart: Boolean
) {
    val alignment = if (alignStart) Alignment.Start else Alignment.CenterHorizontally
    val textAlign = if (alignStart) TextAlign.Start else TextAlign.Center

    Column(
        horizontalAlignment = alignment,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Horizontal curtain wipe mimicking the Mojang Studios wordmark reveal (zero text reflow)
        Column(
            horizontalAlignment = alignment,
            modifier = Modifier
                .fillMaxWidth()
                .drawWithContent {
                    val revealRight = size.width * wipeFraction.coerceIn(0f, 1f)
                    if (revealRight > 0f) {
                        clipRect(right = revealRight) {
                            this@drawWithContent.drawContent()
                        }
                    }
                }
        ) {
            // HEAD TITLE (replaces "MOJANG")
            Text(
                text = TncfContent.SHORT_NAME,
                style = MaterialTheme.typography.displayMedium.copy(
                    color = MojangWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = if (isWideTablet) 58.sp else 50.sp,
                    letterSpacing = if (isWideTablet) 6.sp else 5.sp,
                    lineHeight = 56.sp
                ),
                textAlign = textAlign,
                maxLines = 1,
                modifier = Modifier.testTag("loading_short_name")
            )

            Spacer(modifier = Modifier.height(4.dp))

            // STUDIO SUBTITLE (replaces "STUDIOS")
            Text(
                text = "WE PREACH CHRIST THE CRUCIFIED",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MojangWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isWideTablet) 20.sp else 15.5.sp,
                    letterSpacing = if (isWideTablet) 4.2.sp else 2.8.sp
                ),
                textAlign = textAlign,
                maxLines = 2,
                modifier = Modifier.testTag("loading_motto_text")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Crisp full fellowship name + scripture reference subtle footnote
        Text(
            text = "${TncfContent.FULL_NAME.uppercase()}  ·  ${TncfContent.MOTTO_REFERENCE.uppercase()}",
            style = MaterialTheme.typography.labelSmall.copy(
                color = MojangWhite.copy(alpha = 0.84f),
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            ),
            textAlign = textAlign,
            modifier = Modifier.alpha(subtitleAlpha)
        )
    }
}

