package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.data.SkyThemePreset
import com.example.ui.theme.DayCloudBright
import com.example.ui.theme.DayCloudSoft
import com.example.ui.theme.DaySkyHorizon
import com.example.ui.theme.DaySkyMid
import com.example.ui.theme.DaySkyZenith
import com.example.ui.theme.DaySunGlow
import com.example.ui.theme.NightMoonGlow
import com.example.ui.theme.NightSkyHorizon
import com.example.ui.theme.NightSkyMid
import com.example.ui.theme.NightSkyZenith
import com.example.ui.theme.NightStarBlue
import com.example.ui.theme.NightStarGold
import com.example.ui.theme.NightStarWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val phaseOffset: Float,
    val twinkleSpeed: Float,
    val color: Color,
    val hasSparkle: Boolean
)

private data class CloudSpec(
    val startXFraction: Float,
    val yFraction: Float,
    val scale: Float,
    val alpha: Float,
    val driftSpeed: Float
)

private data class SkyRenderKey(
    val isDark: Boolean,
    val preset: SkyThemePreset,
    val amoledTrueBlack: Boolean
)

@Composable
fun SkyAtmosphereBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    skyPreset: SkyThemePreset = SkyThemePreset.CLASSIC,
    motionEnabled: Boolean = true,
    ambientGlowIntensity: Float = 0.72f,
    amoledTrueBlack: Boolean = false
) {
    val stars = remember { buildStarField() }
    val clouds = remember { buildCloudSpecs() }

    val cycle = if (motionEnabled && skyPreset != SkyThemePreset.MINIMAL_SOLID) {
        val infiniteTransition = rememberInfiniteTransition(label = "sky_atmosphere_motion")
        val value by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sky_phase"
        )
        value
    } else {
        0.85f
    }

    val targetKey = SkyRenderKey(isDark, skyPreset, amoledTrueBlack)
    Crossfade(
        targetState = targetKey,
        animationSpec = tween(durationMillis = if (motionEnabled) 460 else 0),
        label = "sky_atmosphere_crossfade",
        modifier = modifier.fillMaxSize()
    ) { key ->
        val crescentPath = remember { Path() }
        val outerCircle = remember { Path() }
        val innerCircle = remember { Path() }
        val auroraPath = remember { Path() }
        val rayPath = remember { Path() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSkyScene(
                preset = key.preset,
                isDark = key.isDark,
                amoledTrueBlack = key.amoledTrueBlack,
                phase = cycle,
                glow = ambientGlowIntensity.coerceIn(0f, 1f),
                stars = stars,
                clouds = clouds,
                crescentPath = crescentPath,
                outerCircle = outerCircle,
                innerCircle = innerCircle,
                auroraPath = auroraPath,
                rayPath = rayPath,
                isThumbnail = false
            )
        }
    }
}

@Composable
fun SkyAtmosphereThumbnail(
    preset: SkyThemePreset,
    isDark: Boolean,
    amoledTrueBlack: Boolean = false,
    ambientGlowIntensity: Float = 0.78f,
    modifier: Modifier = Modifier
) {
    val stars = remember { buildStarField().take(48) }
    val clouds = remember { buildCloudSpecs().take(3) }
    val crescentPath = remember { Path() }
    val outerCircle = remember { Path() }
    val innerCircle = remember { Path() }
    val auroraPath = remember { Path() }
    val rayPath = remember { Path() }

    Canvas(modifier = modifier) {
        drawSkyScene(
            preset = preset,
            isDark = isDark,
            amoledTrueBlack = amoledTrueBlack,
            phase = 1.1f,
            glow = ambientGlowIntensity.coerceIn(0f, 1f),
            stars = stars,
            clouds = clouds,
            crescentPath = crescentPath,
            outerCircle = outerCircle,
            innerCircle = innerCircle,
            auroraPath = auroraPath,
            rayPath = rayPath,
            isThumbnail = true
        )
    }
}

private fun buildStarField(): List<StarSpec> {
    val rng = Random(20261220)
    return List(135) { index ->
        val rawY = rng.nextFloat()
        val yFraction = rawY * rawY * 0.92f + rawY * 0.08f
        val isBright = index < 14
        val isSparkle = index < 7
        val radiusDp = when {
            isSparkle -> 2.1f + rng.nextFloat() * 0.9f
            isBright -> 1.5f + rng.nextFloat() * 0.8f
            else -> 0.7f + rng.nextFloat() * 1.0f
        }
        val color = when (index % 7) {
            0, 1 -> NightStarBlue
            2 -> NightStarGold
            else -> NightStarWhite
        }
        StarSpec(
            xFraction = rng.nextFloat(),
            yFraction = yFraction,
            radiusDp = radiusDp,
            baseAlpha = if (isBright) 0.78f + rng.nextFloat() * 0.22f else 0.35f + rng.nextFloat() * 0.55f,
            phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
            twinkleSpeed = if (isSparkle) 1.4f + rng.nextFloat() * 0.8f else 0.8f + rng.nextFloat() * 1.8f,
            color = color,
            hasSparkle = isSparkle
        )
    }
}

private fun buildCloudSpecs(): List<CloudSpec> = listOf(
    CloudSpec(startXFraction = 0.14f, yFraction = 0.14f, scale = 1.05f, alpha = 0.72f, driftSpeed = 0.03f),
    CloudSpec(startXFraction = 0.62f, yFraction = 0.24f, scale = 0.82f, alpha = 0.58f, driftSpeed = -0.02f),
    CloudSpec(startXFraction = 0.30f, yFraction = 0.42f, scale = 1.25f, alpha = 0.42f, driftSpeed = 0.018f),
    CloudSpec(startXFraction = 0.84f, yFraction = 0.58f, scale = 0.92f, alpha = 0.36f, driftSpeed = -0.024f),
    CloudSpec(startXFraction = 0.18f, yFraction = 0.76f, scale = 1.38f, alpha = 0.46f, driftSpeed = 0.014f)
)

private fun DrawScope.drawSkyScene(
    preset: SkyThemePreset,
    isDark: Boolean,
    amoledTrueBlack: Boolean,
    phase: Float,
    glow: Float,
    stars: List<StarSpec>,
    clouds: List<CloudSpec>,
    crescentPath: Path,
    outerCircle: Path,
    innerCircle: Path,
    auroraPath: Path,
    rayPath: Path,
    isThumbnail: Boolean
) {
    when (preset) {
        SkyThemePreset.CLASSIC -> if (isDark) {
            drawClassicNight(amoledTrueBlack, phase, glow, stars, crescentPath, outerCircle, innerCircle, isThumbnail)
        } else {
            drawClassicDay(phase, glow, clouds, isThumbnail)
        }
        SkyThemePreset.GOLDEN_HOUR -> drawGoldenHour(isDark, amoledTrueBlack, phase, glow, clouds, rayPath, isThumbnail)
        SkyThemePreset.NORTHERN_LIGHTS -> drawNorthernLights(isDark, amoledTrueBlack, phase, glow, stars, auroraPath, isThumbnail)
        SkyThemePreset.SUNRISE_DAWN -> drawSunriseDawn(isDark, amoledTrueBlack, phase, glow, clouds, isThumbnail)
        SkyThemePreset.STAINED_GLASS -> drawStainedGlass(isDark, amoledTrueBlack, phase, glow, rayPath)
        SkyThemePreset.MINIMAL_SOLID -> drawMinimalSolid(isDark, amoledTrueBlack, glow)
    }
}

private fun DrawScope.drawClassicNight(
    amoledTrueBlack: Boolean,
    phase: Float,
    glow: Float,
    stars: List<StarSpec>,
    crescentPath: Path,
    outerCircle: Path,
    innerCircle: Path,
    isThumbnail: Boolean
) {
    val w = size.width
    val h = size.height
    val densityScale = if (isThumbnail) density * 0.42f else density

    val top = if (amoledTrueBlack) Color(0xFF000000) else NightSkyZenith
    val mid = if (amoledTrueBlack) Color(0xFF030509) else NightSkyMid
    val bot = if (amoledTrueBlack) Color(0xFF0A101D) else NightSkyHorizon

    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(0.0f to top, 0.54f to mid, 1.0f to bot)
        )
    )

    if (glow > 0.02f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1F3B6E).copy(alpha = 0.28f * glow),
                    Color.Transparent
                ),
                center = Offset(w * 0.22f, h * 0.24f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.22f, h * 0.24f)
        )
    }

    val moonCenter = Offset(w * 0.80f, h * (if (isThumbnail) 0.24f else 0.13f))
    val moonRadius = (if (isThumbnail) 9f * density else 20f * density).coerceAtMost(w * 0.12f)
    if (glow > 0.02f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NightMoonGlow.copy(alpha = 0.28f * glow),
                    NightStarBlue.copy(alpha = 0.10f * glow),
                    Color.Transparent
                ),
                center = moonCenter,
                radius = moonRadius * 5.2f
            ),
            radius = moonRadius * 5.2f,
            center = moonCenter
        )
    }

    outerCircle.reset()
    innerCircle.reset()
    crescentPath.reset()
    outerCircle.addOval(Rect(moonCenter.x - moonRadius, moonCenter.y - moonRadius, moonCenter.x + moonRadius, moonCenter.y + moonRadius))
    val cutoutOffset = Offset(moonRadius * 0.42f, -moonRadius * 0.22f)
    val cutoutRadius = moonRadius * 0.86f
    innerCircle.addOval(
        Rect(
            moonCenter.x + cutoutOffset.x - cutoutRadius,
            moonCenter.y + cutoutOffset.y - cutoutRadius,
            moonCenter.x + cutoutOffset.x + cutoutRadius,
            moonCenter.y + cutoutOffset.y + cutoutRadius
        )
    )
    crescentPath.op(outerCircle, innerCircle, PathOperation.Difference)
    drawPath(path = crescentPath, color = NightMoonGlow.copy(alpha = 0.94f))

    drawStars(stars, phase, densityScale, glow, moonCenter, moonRadius * 2.1f)
}

private fun DrawScope.drawClassicDay(
    phase: Float,
    glow: Float,
    clouds: List<CloudSpec>,
    isThumbnail: Boolean
) {
    val w = size.width
    val h = size.height
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(0.0f to DaySkyZenith, 0.50f to DaySkyMid, 1.0f to DaySkyHorizon)
        )
    )
    val sunCenter = Offset(w * 0.82f, h * (if (isThumbnail) 0.22f else 0.11f))
    if (glow > 0.02f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    DaySunGlow.copy(alpha = 0.72f * glow),
                    DaySunGlow.copy(alpha = 0.24f * glow),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = sunCenter
        )
    }
    drawClouds(clouds, phase, DayCloudBright, DayCloudSoft, isThumbnail)
}

private fun DrawScope.drawGoldenHour(
    isDark: Boolean,
    amoledTrueBlack: Boolean,
    phase: Float,
    glow: Float,
    clouds: List<CloudSpec>,
    rayPath: Path,
    isThumbnail: Boolean
) {
    val w = size.width
    val h = size.height
    val colors = if (isDark) {
        arrayOf(
            0.0f to if (amoledTrueBlack) Color(0xFF000000) else Color(0xFF1A0E24),
            0.46f to Color(0xFF471F2E),
            0.80f to Color(0xFF8C3B2B),
            1.0f to Color(0xFFCC722C)
        )
    } else {
        arrayOf(
            0.0f to Color(0xFF5679B8),
            0.42f to Color(0xFFE08C6A),
            0.78f to Color(0xFFF6BE7A),
            1.0f to Color(0xFFFFECC4)
        )
    }
    drawRect(brush = Brush.verticalGradient(colorStops = colors))

    val sunCenter = Offset(w * 0.52f, h * (if (isThumbnail) 0.72f else 0.82f))
    if (glow > 0.02f) {
        // Warm solar halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF0C2).copy(alpha = (if (isDark) 0.62f else 0.82f) * glow),
                    Color(0xFFF59E3D).copy(alpha = 0.28f * glow),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = sunCenter
        )

        // Subtle animated sunbeam rays
        val rayAlpha = (if (isDark) 0.08f else 0.14f) * glow
        for (i in -2..2) {
            val angle = -PI.toFloat() / 2f + i * 0.32f + sin(phase + i) * 0.04f
            val spread = 0.085f
            val reach = maxOf(w, h) * 1.15f
            rayPath.reset()
            rayPath.moveTo(sunCenter.x, sunCenter.y)
            rayPath.lineTo(sunCenter.x + cos(angle - spread) * reach, sunCenter.y + sin(angle - spread) * reach)
            rayPath.lineTo(sunCenter.x + cos(angle + spread) * reach, sunCenter.y + sin(angle + spread) * reach)
            rayPath.close()
            drawPath(rayPath, color = Color(0xFFFFE7A8).copy(alpha = rayAlpha))
        }
    }

    drawClouds(
        clouds = clouds,
        phase = phase,
        topTint = if (isDark) Color(0xFFF5B17A) else Color(0xFFFFF1DC),
        underTint = if (isDark) Color(0xFF4A1F2B) else Color(0xFFDC8C6C),
        isThumbnail = isThumbnail
    )
}

private fun DrawScope.drawNorthernLights(
    isDark: Boolean,
    amoledTrueBlack: Boolean,
    phase: Float,
    glow: Float,
    stars: List<StarSpec>,
    auroraPath: Path,
    isThumbnail: Boolean
) {
    val w = size.width
    val h = size.height
    val densityScale = if (isThumbnail) density * 0.42f else density

    val colorStops = if (isDark) {
        arrayOf(
            0.0f to if (amoledTrueBlack) Color(0xFF000000) else Color(0xFF020814),
            0.52f to Color(0xFF051A2A),
            1.0f to Color(0xFF0B2E3C)
        )
    } else {
        arrayOf(
            0.0f to Color(0xFF396B93),
            0.50f to Color(0xFF5FA6AD),
            1.0f to Color(0xFFCFF2EE)
        )
    }
    drawRect(brush = Brush.verticalGradient(colorStops = colorStops))

    if (isDark) {
        drawStars(stars, phase, densityScale, glow, null, 0f)
    }

    if (glow > 0.02f) {
        // Draw 3 flowing layered aurora ribbons
        val ribbonSpecs = listOf(
            Triple(0.28f, if (isDark) Color(0xFF2EE6B8) else Color(0xFF5DF2CC), 0.24f),
            Triple(0.42f, if (isDark) Color(0xFF39B7F5) else Color(0xFF83D6FF), 0.20f),
            Triple(0.36f, if (isDark) Color(0xFF8C63FF) else Color(0xFFB39DFF), 0.16f)
        )
        ribbonSpecs.forEachIndexed { idx, (baseY, tint, baseAlpha) ->
            val amp = h * (if (isThumbnail) 0.10f else 0.055f)
            val bandHeight = h * (if (isThumbnail) 0.30f else 0.20f)
            val steps = 20
            auroraPath.reset()
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                val x = t * w
                val wave = sin(t * 4.5f + phase + idx * 1.9f) * amp + cos(t * 2.2f - phase * 0.7f + idx) * amp * 0.45f
                val y = baseY * h + wave
                if (s == 0) auroraPath.moveTo(x, y) else auroraPath.lineTo(x, y)
            }
            for (s in steps downTo 0) {
                val t = s.toFloat() / steps
                val x = t * w
                val wave = sin(t * 4.5f + phase + idx * 1.9f) * amp + cos(t * 2.2f - phase * 0.7f + idx) * amp * 0.45f
                val y = baseY * h + wave + bandHeight
                auroraPath.lineTo(x, y)
            }
            auroraPath.close()
            drawPath(
                path = auroraPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tint.copy(alpha = 0f),
                        tint.copy(alpha = baseAlpha * glow),
                        tint.copy(alpha = baseAlpha * 0.4f * glow),
                        tint.copy(alpha = 0f)
                    ),
                    startY = baseY * h - amp,
                    endY = baseY * h + bandHeight + amp
                )
            )
        }
    }
}

private fun DrawScope.drawSunriseDawn(
    isDark: Boolean,
    amoledTrueBlack: Boolean,
    phase: Float,
    glow: Float,
    clouds: List<CloudSpec>,
    isThumbnail: Boolean
) {
    val w = size.width
    val h = size.height
    val stops = if (isDark) {
        arrayOf(
            0.0f to if (amoledTrueBlack) Color(0xFF000000) else Color(0xFF141126),
            0.48f to Color(0xFF3E2646),
            0.80f to Color(0xFF7D3B4F),
            1.0f to Color(0xFFBA6D6B)
        )
    } else {
        arrayOf(
            0.0f to Color(0xFF9399D6),
            0.40f to Color(0xFFE0A4C4),
            0.76f to Color(0xFFFCD0BA),
            1.0f to Color(0xFFFFF3E0)
        )
    }
    drawRect(brush = Brush.verticalGradient(colorStops = stops))

    if (glow > 0.02f) {
        val horizon = Offset(w * 0.36f, h * (if (isThumbnail) 0.78f else 0.85f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF5DE).copy(alpha = (if (isDark) 0.44f else 0.78f) * glow),
                    Color(0xFFF6A6B2).copy(alpha = 0.25f * glow),
                    Color.Transparent
                ),
                center = horizon,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = horizon
        )
    }
    drawClouds(
        clouds = clouds,
        phase = phase,
        topTint = if (isDark) Color(0xFFE6A5B8) else Color(0xFFFFF5F2),
        underTint = if (isDark) Color(0xFF3F233A) else Color(0xFFD89CB4),
        isThumbnail = isThumbnail
    )
}

private fun DrawScope.drawStainedGlass(
    isDark: Boolean,
    amoledTrueBlack: Boolean,
    phase: Float,
    glow: Float,
    rayPath: Path
) {
    val w = size.width
    val h = size.height
    val base = if (isDark) {
        arrayOf(
            0.0f to if (amoledTrueBlack) Color(0xFF000000) else Color(0xFF0B1224),
            0.50f to Color(0xFF172242),
            1.0f to Color(0xFF10192F)
        )
    } else {
        arrayOf(
            0.0f to Color(0xFFDBE7F8),
            0.50f to Color(0xFFF3ECF7),
            1.0f to Color(0xFFFCF4E6)
        )
    }
    drawRect(brush = Brush.verticalGradient(colorStops = base))

    if (glow > 0.02f) {
        val drift = sin(phase * 0.5f) * w * 0.03f
        val prismColors = listOf(
            Triple(Offset(w * 0.18f + drift, h * 0.18f), Color(0xFF2B6CB0), if (isDark) 0.30f else 0.20f),
            Triple(Offset(w * 0.82f - drift, h * 0.22f), Color(0xFFD99B26), if (isDark) 0.26f else 0.22f),
            Triple(Offset(w * 0.50f, h * 0.55f), Color(0xFF9B2C3E), if (isDark) 0.22f else 0.14f),
            Triple(Offset(w * 0.25f, h * 0.84f), Color(0xFF6B46C1), if (isDark) 0.22f else 0.14f)
        )
        prismColors.forEach { (center, color, alpha) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha * glow), Color.Transparent),
                    center = center,
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = center
            )
        }

        // Diagonal cathedral light shafts
        val shaftAlpha = (if (isDark) 0.07f else 0.16f) * glow
        for (i in 0..2) {
            val startX = w * (0.12f + i * 0.32f)
            rayPath.reset()
            rayPath.moveTo(startX, 0f)
            rayPath.lineTo(startX + w * 0.12f, 0f)
            rayPath.lineTo(startX + w * 0.42f, h)
            rayPath.lineTo(startX + w * 0.24f, h)
            rayPath.close()
            drawPath(
                path = rayPath,
                color = (if (i == 1) Color(0xFFFFE199) else Color(0xFFFFFFFF)).copy(alpha = shaftAlpha)
            )
        }
    }
}

private fun DrawScope.drawMinimalSolid(
    isDark: Boolean,
    amoledTrueBlack: Boolean,
    glow: Float
) {
    val bg = when {
        isDark && amoledTrueBlack -> Color(0xFF000000)
        isDark -> Color(0xFF0E1218)
        else -> Color(0xFFF6F7F9)
    }
    drawRect(color = bg)
    if (glow > 0.05f && !amoledTrueBlack) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isDark) Color(0xFF28344B) else Color(0xFFFFFFFF)).copy(alpha = 0.32f * glow),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, 0f),
                radius = size.width * 0.85f
            ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.5f, 0f)
        )
    }
}

private fun DrawScope.drawStars(
    stars: List<StarSpec>,
    phase: Float,
    densityScale: Float,
    glow: Float,
    excludeCenter: Offset?,
    excludeRadius: Float
) {
    val w = size.width
    val h = size.height
    stars.forEach { star ->
        val sx = star.xFraction * w
        val sy = star.yFraction * h
        if (excludeCenter != null) {
            val dx = sx - excludeCenter.x
            val dy = sy - excludeCenter.y
            if (dx * dx + dy * dy < excludeRadius * excludeRadius) return@forEach
        }
        val pulse = 0.5f + 0.5f * sin(phase * star.twinkleSpeed + star.phaseOffset)
        val verticalFade = (1f - (star.yFraction * 0.42f)).coerceIn(0.45f, 1f)
        val alpha = (star.baseAlpha * (0.45f + 0.55f * pulse) * verticalFade).coerceIn(0.12f, 1f)
        val r = star.radiusDp * densityScale

        if (star.hasSparkle && glow > 0.05f) {
            val glowRadius = r * (3.2f + pulse * 1.4f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(star.color.copy(alpha = alpha * 0.48f * glow), Color.Transparent),
                    center = Offset(sx, sy),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(sx, sy)
            )
            val arm = r * (3.0f + 1.1f * pulse)
            val strokeW = (0.9f * densityScale).coerceAtLeast(1f)
            drawLine(star.color.copy(alpha = alpha * 0.85f), Offset(sx - arm, sy), Offset(sx + arm, sy), strokeW, StrokeCap.Round)
            drawLine(star.color.copy(alpha = alpha * 0.85f), Offset(sx, sy - arm), Offset(sx, sy + arm), strokeW, StrokeCap.Round)
        }
        drawCircle(color = star.color.copy(alpha = alpha), radius = r, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawClouds(
    clouds: List<CloudSpec>,
    phase: Float,
    topTint: Color,
    underTint: Color,
    isThumbnail: Boolean
) {
    val w = size.width
    val h = size.height
    val densityScale = if (isThumbnail) density * 0.36f else density
    clouds.forEach { cloud ->
        val driftOffset = cos(phase + cloud.startXFraction * 6f) * (cloud.driftSpeed * w)
        val cx = cloud.startXFraction * w + driftOffset
        val cy = cloud.yFraction * h
        val baseR = 26f * cloud.scale * densityScale

        val softColor = underTint.copy(alpha = cloud.alpha * 0.68f)
        drawCircle(color = softColor, radius = baseR * 0.95f, center = Offset(cx - baseR * 1.15f, cy + baseR * 0.22f))
        drawCircle(color = softColor, radius = baseR * 1.12f, center = Offset(cx, cy + baseR * 0.24f))
        drawCircle(color = softColor, radius = baseR * 0.90f, center = Offset(cx + baseR * 1.20f, cy + baseR * 0.26f))

        val topColor = topTint.copy(alpha = cloud.alpha)
        drawCircle(color = topColor, radius = baseR * 0.86f, center = Offset(cx - baseR * 1.12f, cy + baseR * 0.04f))
        drawCircle(color = topColor, radius = baseR * 1.16f, center = Offset(cx - baseR * 0.24f, cy - baseR * 0.22f))
        drawCircle(color = topColor, radius = baseR * 1.02f, center = Offset(cx + baseR * 0.66f, cy - baseR * 0.08f))
        drawCircle(color = topColor, radius = baseR * 0.80f, center = Offset(cx + baseR * 1.32f, cy + baseR * 0.08f))
    }
}
