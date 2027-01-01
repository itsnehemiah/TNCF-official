package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.data.AdvancedThemeConfig
import com.example.data.ContrastMode
import com.example.data.CornerStyle
import com.example.data.CustomModUiEffect
import com.example.data.CustomThemePalette
import com.example.data.DreamsUiConfig
import com.example.data.LocalCustomModUiEffect
import com.example.data.LocalDreamsUiConfig
import com.example.data.LocalModLoaderProfile
import com.example.data.LocalThemeConfig
import com.example.data.ModLoaderProfile
import com.example.data.SurfaceStyle

private fun readableOnColor(background: Color): Color =
    if (background.luminance() > 0.48f) Color(0xFF10141B) else Color(0xFFFFFFFF)

private fun blendColor(a: Color, b: Color, fraction: Float): Color = Color(
    red = a.red + (b.red - a.red) * fraction,
    green = a.green + (b.green - a.green) * fraction,
    blue = a.blue + (b.blue - a.blue) * fraction,
    alpha = 1f
)

private fun buildTncfLightScheme(config: AdvancedThemeConfig): ColorScheme {
    val alpha = config.effectiveSurfaceAlpha(isDark = false)
    val highContrast = config.contrastMode == ContrastMode.HIGH
    val onInk = if (highContrast) Color(0xFF070C14) else SlateInk
    val mutedInk = if (highContrast) Color(0xFF212D3E) else Color(0xFF3E4E63)
    val outlineColor = when {
        highContrast -> SanctuaryNavy.copy(alpha = 0.62f)
        config.surfaceStyle == SurfaceStyle.OUTLINED -> SanctuaryNavy.copy(alpha = 0.34f)
        else -> Color(0xFFB3D3EC)
    }
    val outlineVar = when {
        highContrast -> SanctuaryNavy.copy(alpha = 0.40f)
        config.surfaceStyle == SurfaceStyle.OUTLINED -> SanctuaryNavy.copy(alpha = 0.24f)
        else -> Color(0xFFCDE3F5)
    }
    return lightColorScheme(
        primary = SanctuaryNavy,
        onPrimary = PureWhite,
        primaryContainer = ChapelSlate,
        onPrimaryContainer = PureWhite,
        secondary = BurnishedGold,
        onSecondary = PureWhite,
        secondaryContainer = SoftGoldContainer.copy(alpha = (alpha + 0.08f).coerceAtMost(1f)),
        onSecondaryContainer = Color(0xFF452E08),
        tertiary = CrimsonCross,
        onTertiary = PureWhite,
        tertiaryContainer = SoftRoseContainer.copy(alpha = (alpha + 0.08f).coerceAtMost(1f)),
        onTertiaryContainer = Color(0xFF47121A),
        background = DaySkyMid,
        onBackground = onInk,
        surface = PureWhite.copy(alpha = alpha),
        onSurface = onInk,
        surfaceVariant = Color(0xFFE5F2FC).copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
        onSurfaceVariant = mutedInk,
        surfaceContainerLowest = PureWhite.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
        surfaceContainerLow = Color(0xFFF0F8FF).copy(alpha = (alpha - 0.02f).coerceIn(0.45f, 1f)),
        surfaceContainer = PureWhite.copy(alpha = alpha),
        surfaceContainerHigh = Color(0xFFDDEEFB).copy(alpha = (alpha + 0.05f).coerceAtMost(1f)),
        outline = outlineColor,
        outlineVariant = outlineVar
    )
}

private fun buildTncfDarkScheme(config: AdvancedThemeConfig): ColorScheme {
    val alpha = config.effectiveSurfaceAlpha(isDark = true)
    val highContrast = config.contrastMode == ContrastMode.HIGH
    val amoled = config.amoledTrueBlack
    val baseBg = if (amoled) Color(0xFF000000) else NightSkyMid
    val baseSurface = if (amoled) Color(0xFF090B0F) else Color(0xFF0E1B33)
    val baseSurfaceVariant = if (amoled) Color(0xFF141820) else Color(0xFF172847)
    val onInk = if (highContrast) Color(0xFFFFFFFF) else SoftIvory
    val mutedInk = if (highContrast) Color(0xFFE0E6F0) else MutedIvory
    val outlineColor = when {
        highContrast -> LuminousGold.copy(alpha = 0.72f)
        config.surfaceStyle == SurfaceStyle.OUTLINED -> LuminousGold.copy(alpha = 0.36f)
        amoled -> Color(0xFF282E3A)
        else -> Color(0xFF314972)
    }
    val outlineVar = when {
        highContrast -> Color(0xFF6B7F9E)
        amoled -> Color(0xFF1F242E)
        else -> Color(0xFF24385B)
    }
    return darkColorScheme(
        primary = LuminousGold,
        onPrimary = NightSkyZenith,
        primaryContainer = if (amoled) Color(0xFF1C2029) else ChapelSlate,
        onPrimaryContainer = onInk,
        secondary = LuminousGold,
        onSecondary = NightSkyZenith,
        secondaryContainer = DarkGoldContainer.copy(alpha = (alpha + 0.08f).coerceAtMost(1f)),
        onSecondaryContainer = SoftGoldContainer,
        tertiary = WarmRosewood,
        onTertiary = Color(0xFF3A0D14),
        tertiaryContainer = DarkRoseContainer.copy(alpha = (alpha + 0.08f).coerceAtMost(1f)),
        onTertiaryContainer = SoftRoseContainer,
        background = baseBg,
        onBackground = onInk,
        surface = baseSurface.copy(alpha = alpha),
        onSurface = onInk,
        surfaceVariant = baseSurfaceVariant.copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
        onSurfaceVariant = mutedInk,
        surfaceContainerLow = (if (amoled) Color(0xFF040507) else Color(0xFF0A1427)).copy(alpha = (alpha - 0.04f).coerceIn(0.45f, 1f)),
        surfaceContainer = baseSurface.copy(alpha = alpha),
        surfaceContainerHigh = baseSurfaceVariant.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
        outline = outlineColor,
        outlineVariant = outlineVar
    )
}

private fun buildCustomColorScheme(
    palette: CustomThemePalette,
    darkTheme: Boolean,
    config: AdvancedThemeConfig
): ColorScheme {
    val alpha = config.effectiveSurfaceAlpha(isDark = darkTheme)
    val highContrast = config.contrastMode == ContrastMode.HIGH
    val rawPrimary = Color(palette.primaryHex)
    val rawSecondary = Color(palette.secondaryHex)
    val rawTertiary = Color(palette.tertiaryHex)

    return if (darkTheme) {
        val amoled = config.amoledTrueBlack
        val primary = rawSecondary
        val bg = if (amoled) Color(0xFF000000) else Color(palette.darkBackgroundHex)
        val surfaceSolid = if (amoled) {
            blendColor(Color(0xFF07080B), rawPrimary, 0.08f)
        } else {
            Color(palette.darkSurfaceHex)
        }
        val surfaceVariantSolid = blendColor(surfaceSolid, rawPrimary, 0.16f)
        val onInk = if (highContrast) Color(0xFFFFFFFF) else SoftIvory
        val mutedInk = if (highContrast) Color(0xFFE5EAF2) else MutedIvory
        val outlineColor = when {
            highContrast -> primary.copy(alpha = 0.78f)
            config.surfaceStyle == SurfaceStyle.OUTLINED -> primary.copy(alpha = 0.42f)
            else -> blendColor(surfaceVariantSolid, primary, 0.28f)
        }
        val outlineVar = when {
            highContrast -> blendColor(surfaceVariantSolid, Color.White, 0.28f)
            else -> blendColor(surfaceVariantSolid, primary, 0.16f)
        }
        darkColorScheme(
            primary = primary,
            onPrimary = readableOnColor(primary),
            primaryContainer = rawPrimary.copy(alpha = (alpha + 0.08f).coerceAtMost(1f)),
            onPrimaryContainer = readableOnColor(rawPrimary),
            secondary = primary,
            onSecondary = readableOnColor(primary),
            secondaryContainer = blendColor(surfaceSolid, primary, 0.28f).copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            onSecondaryContainer = SoftIvory,
            tertiary = rawTertiary,
            onTertiary = readableOnColor(rawTertiary),
            tertiaryContainer = rawTertiary.copy(alpha = 0.36f),
            onTertiaryContainer = SoftIvory,
            background = bg,
            onBackground = onInk,
            surface = surfaceSolid.copy(alpha = alpha),
            onSurface = onInk,
            surfaceVariant = surfaceVariantSolid.copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
            onSurfaceVariant = mutedInk,
            surfaceContainerLow = bg.copy(alpha = (alpha - 0.04f).coerceIn(0.45f, 1f)),
            surfaceContainer = surfaceSolid.copy(alpha = alpha),
            surfaceContainerHigh = surfaceVariantSolid.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            outline = outlineColor,
            outlineVariant = outlineVar
        )
    } else {
        val bg = Color(palette.lightBackgroundHex)
        val variantSolid = Color(palette.lightSurfaceVariantHex)
        val onInk = if (highContrast) Color(0xFF070A0F) else SlateInk
        val mutedInk = if (highContrast) Color(0xFF1F2A38) else Color(0xFF3E4E63)
        val outlineColor = when {
            highContrast -> rawPrimary.copy(alpha = 0.65f)
            config.surfaceStyle == SurfaceStyle.OUTLINED -> rawPrimary.copy(alpha = 0.38f)
            else -> blendColor(variantSolid, rawPrimary, 0.24f)
        }
        val outlineVar = when {
            highContrast -> rawPrimary.copy(alpha = 0.42f)
            else -> blendColor(variantSolid, rawPrimary, 0.14f)
        }
        lightColorScheme(
            primary = rawPrimary,
            onPrimary = readableOnColor(rawPrimary),
            primaryContainer = blendColor(PureWhite, rawPrimary, 0.14f).copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            onPrimaryContainer = onInk,
            secondary = rawSecondary,
            onSecondary = readableOnColor(rawSecondary),
            secondaryContainer = blendColor(PureWhite, rawSecondary, 0.18f).copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            onSecondaryContainer = onInk,
            tertiary = rawTertiary,
            onTertiary = readableOnColor(rawTertiary),
            tertiaryContainer = blendColor(PureWhite, rawTertiary, 0.16f).copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            onTertiaryContainer = onInk,
            background = bg,
            onBackground = onInk,
            surface = PureWhite.copy(alpha = alpha),
            onSurface = onInk,
            surfaceVariant = variantSolid.copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
            onSurfaceVariant = mutedInk,
            surfaceContainerLowest = PureWhite.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            surfaceContainerLow = bg.copy(alpha = (alpha - 0.02f).coerceIn(0.45f, 1f)),
            surfaceContainer = PureWhite.copy(alpha = alpha),
            surfaceContainerHigh = variantSolid.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            outline = outlineColor,
            outlineVariant = outlineVar
        )
    }
}

fun buildTncfShapes(cornerStyle: CornerStyle): Shapes = Shapes(
    extraSmall = RoundedCornerShape(cornerStyle.xs.dp),
    small = RoundedCornerShape(cornerStyle.sm.dp),
    medium = RoundedCornerShape(cornerStyle.md.dp),
    large = RoundedCornerShape(cornerStyle.lg.dp),
    extraLarge = RoundedCornerShape(cornerStyle.xl.dp)
)

val TncfShapes = buildTncfShapes(CornerStyle.SOFT)

@Composable
private fun animateSchemeColors(target: ColorScheme, animate: Boolean): ColorScheme {
    if (!animate) return target
    val spec = tween<Color>(durationMillis = 320)
    val primary by animateColorAsState(target.primary, spec, label = "theme_primary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "theme_on_primary")
    val primaryContainer by animateColorAsState(target.primaryContainer, spec, label = "theme_primary_container")
    val secondary by animateColorAsState(target.secondary, spec, label = "theme_secondary")
    val onSecondary by animateColorAsState(target.onSecondary, spec, label = "theme_on_secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, spec, label = "theme_secondary_container")
    val tertiary by animateColorAsState(target.tertiary, spec, label = "theme_tertiary")
    val surface by animateColorAsState(target.surface, spec, label = "theme_surface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, spec, label = "theme_surface_variant")
    val background by animateColorAsState(target.background, spec, label = "theme_background")
    val outline by animateColorAsState(target.outline, spec, label = "theme_outline")
    val outlineVariant by animateColorAsState(target.outlineVariant, spec, label = "theme_outline_variant")
    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        tertiary = tertiary,
        surface = surface,
        surfaceVariant = surfaceVariant,
        background = background,
        outline = outline,
        outlineVariant = outlineVariant
    )
}

private fun applyModLoaderTuning(
    scheme: ColorScheme,
    loader: ModLoaderProfile,
    darkTheme: Boolean
): ColorScheme = when (loader) {
    // Fabric: Lite + High UI Clarity — crisp readable borders and clean contrast, zero bloat
    ModLoaderProfile.FABRIC -> scheme.copy(
        outline = scheme.outline.copy(alpha = (scheme.outline.alpha + 0.10f).coerceAtMost(0.92f)),
        outlineVariant = scheme.outlineVariant.copy(alpha = (scheme.outlineVariant.alpha + 0.08f).coerceAtMost(0.85f))
    )
    // Quilt: Medium — balanced tonal surface layering
    ModLoaderProfile.QUILT -> scheme
    // NeoForge: High — expressive rich border accent & crisp container distinction (still pure vector)
    ModLoaderProfile.NEOFORGE -> scheme.copy(
        outline = blendColor(scheme.outline, scheme.secondary, if (darkTheme) 0.34f else 0.24f),
        outlineVariant = blendColor(scheme.outlineVariant, scheme.primary, if (darkTheme) 0.22f else 0.16f)
    )
}

private fun applyCustomModUiTuning(
    scheme: ColorScheme,
    effect: CustomModUiEffect,
    darkTheme: Boolean
): ColorScheme {
    if (!effect.hasActiveOverride) return scheme
    var updated = scheme
    if (effect.highContrast) {
        updated = updated.copy(
            outline = updated.outline.copy(alpha = 0.88f),
            outlineVariant = updated.outlineVariant.copy(alpha = 0.65f),
            onSurface = if (darkTheme) Color.White else Color(0xFF070C14)
        )
    }
    effect.accentHex?.let { hex ->
        val tint = Color(hex)
        if (effect.applyToHeader || effect.applyToFab) {
            updated = updated.copy(primary = tint, onPrimary = readableOnColor(tint))
        }
        if (effect.applyToBadges) {
            updated = updated.copy(secondary = tint, onSecondary = readableOnColor(tint))
        }
        if (effect.applyToCards) {
            updated = updated.copy(
                outline = blendColor(updated.outline, tint, 0.42f),
                outlineVariant = blendColor(updated.outlineVariant, tint, 0.24f)
            )
        }
    }
    return updated
}

private fun buildDreamsUiColorScheme(
    dreamsUiConfig: DreamsUiConfig,
    darkTheme: Boolean,
    config: AdvancedThemeConfig
): ColorScheme {
    val style = dreamsUiConfig.accentStyle
    val alpha = config.effectiveSurfaceAlpha(isDark = darkTheme)
    return if (darkTheme) {
        val accent = Color(style.primaryDarkHex)
        val bg = if (config.amoledTrueBlack) Color(0xFF000000) else Color(style.darkBackgroundHex)
        val surface = Color(style.darkSurfaceHex)
        val variant = Color(style.darkSurfaceVariantHex)
        darkColorScheme(
            primary = accent,
            onPrimary = readableOnColor(accent),
            primaryContainer = blendColor(surface, accent, 0.20f),
            onPrimaryContainer = Color.White,
            secondary = accent,
            onSecondary = readableOnColor(accent),
            secondaryContainer = blendColor(surface, accent, 0.26f),
            onSecondaryContainer = Color.White,
            tertiary = accent,
            onTertiary = readableOnColor(accent),
            background = bg,
            onBackground = Color.White,
            surface = surface.copy(alpha = alpha),
            onSurface = Color.White,
            surfaceVariant = variant.copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
            onSurfaceVariant = Color(0xFFC8D6D1),
            surfaceContainerLow = bg.copy(alpha = (alpha - 0.04f).coerceIn(0.45f, 1f)),
            surfaceContainer = surface.copy(alpha = alpha),
            surfaceContainerHigh = variant.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            outline = accent.copy(alpha = 0.62f),
            outlineVariant = blendColor(variant, accent, 0.24f)
        )
    } else {
        val accent = Color(style.primaryLightHex)
        val bg = Color(style.lightBackgroundHex)
        val variant = Color(style.lightSurfaceVariantHex)
        lightColorScheme(
            primary = accent,
            onPrimary = readableOnColor(accent),
            primaryContainer = blendColor(PureWhite, accent, 0.16f),
            onPrimaryContainer = Color(0xFF081410),
            secondary = accent,
            onSecondary = readableOnColor(accent),
            secondaryContainer = variant,
            onSecondaryContainer = Color(0xFF081410),
            tertiary = accent,
            onTertiary = readableOnColor(accent),
            background = bg,
            onBackground = Color(0xFF081410),
            surface = PureWhite.copy(alpha = alpha),
            onSurface = Color(0xFF081410),
            surfaceVariant = variant.copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
            onSurfaceVariant = Color(0xFF284239),
            surfaceContainerLowest = PureWhite,
            surfaceContainerLow = bg,
            surfaceContainer = PureWhite.copy(alpha = alpha),
            surfaceContainerHigh = variant,
            outline = accent.copy(alpha = 0.55f),
            outlineVariant = blendColor(variant, accent, 0.22f)
        )
    }
}

@Composable
fun TncfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    largeReadingText: Boolean = false,
    customPalette: CustomThemePalette? = null,
    themeConfig: AdvancedThemeConfig = AdvancedThemeConfig(),
    modLoaderProfile: ModLoaderProfile = ModLoaderProfile.FABRIC,
    customModEffect: CustomModUiEffect = CustomModUiEffect(),
    dreamsUiConfig: DreamsUiConfig = DreamsUiConfig(),
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        dreamsUiConfig.enabled -> buildDreamsUiColorScheme(dreamsUiConfig, darkTheme, themeConfig)
        customPalette != null -> buildCustomColorScheme(customPalette, darkTheme, themeConfig)
        darkTheme -> buildTncfDarkScheme(themeConfig)
        else -> buildTncfLightScheme(themeConfig)
    }
    val loaderScheme = applyModLoaderTuning(baseScheme, modLoaderProfile, darkTheme)
    val rawScheme = applyCustomModUiTuning(loaderScheme, customModEffect, darkTheme)
    val shouldAnimate = themeConfig.motionEnabled &&
        modLoaderProfile != ModLoaderProfile.FABRIC &&
        !customModEffect.disableMotion
    val colorScheme = animateSchemeColors(rawScheme, animate = shouldAnimate)
    val effectiveScale = (themeConfig.fontScale * (customModEffect.textScaleMultiplier ?: 1f)).coerceIn(0.85f, 1.35f)
    val typography = buildTncfTypography(
        largeReadingText = largeReadingText,
        typographyStyle = themeConfig.typographyStyle,
        customFontScale = effectiveScale
    )
    val baseShapes = if (dreamsUiConfig.enabled) {
        Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(14.dp),
            large = RoundedCornerShape(18.dp),
            extraLarge = RoundedCornerShape(22.dp)
        )
    } else {
        buildTncfShapes(themeConfig.cornerStyle)
    }
    val shapes = customModEffect.cornerPreset?.let { preset ->
        Shapes(
            small = RoundedCornerShape((preset.mediumDp - 4).coerceAtLeast(4).dp),
            medium = RoundedCornerShape(preset.mediumDp.dp),
            large = RoundedCornerShape(preset.largeDp.dp),
            extraLarge = RoundedCornerShape((preset.largeDp + 4).dp)
        )
    } ?: baseShapes

    CompositionLocalProvider(
        LocalThemeConfig provides themeConfig,
        LocalModLoaderProfile provides modLoaderProfile,
        LocalCustomModUiEffect provides customModEffect,
        LocalDreamsUiConfig provides dreamsUiConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
