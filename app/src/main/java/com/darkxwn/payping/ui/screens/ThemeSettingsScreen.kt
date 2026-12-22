package com.darkxwn.payping.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.model.AnimationSpeedRange
import com.darkxwn.payping.domain.model.AppFont
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.domain.model.AppThemeMode
import com.darkxwn.payping.domain.model.BaseAccentColor
import com.darkxwn.payping.domain.model.BottomBarAnimationStyle
import com.darkxwn.payping.domain.model.BottomBarStyle
import com.darkxwn.payping.domain.model.FontScaleRange
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.model.PaletteStyle
import com.darkxwn.payping.domain.model.ScreenAnimationStyle
import com.darkxwn.payping.ui.components.ColorPickerDialog
import com.darkxwn.payping.ui.components.PayPingSegmentedControl
import com.darkxwn.payping.ui.components.PayPingSubmenuScreen
import com.darkxwn.payping.ui.theme.fontFamilyFor
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeSettingsScreen(
    settings: AppSettings,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onUseDynamicColorChange: (Boolean) -> Unit,
    onSelectAccentColor: (Long) -> Unit,
    onAddCustomAccentColor: (Long) -> Unit,
    onRemoveCustomAccentColor: (Long) -> Unit,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
    onAppFontChange: (AppFont) -> Unit,
    onUseSystemFontScaleChange: (Boolean) -> Unit,
    onFontScalePercentChange: (Int) -> Unit,
    onBottomBarStyleChange: (BottomBarStyle) -> Unit,
    onLiquidGlassLevelChange: (LiquidGlassLevel) -> Unit,
    onScreenAnimationStyleChange: (ScreenAnimationStyle) -> Unit,
    onBottomBarAnimationStyleChange: (BottomBarAnimationStyle) -> Unit,
    onAnimationSpeedPercentChange: (Int) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorPicker by remember { mutableStateOf(false) }
    var fontMenuExpanded by remember { mutableStateOf(false) }

    PayPingSubmenuScreen(
        title = stringResource(R.string.settings_theme_screen_title),
        liquidGlassLevel = settings.liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExternalSectionTitle(stringResource(R.string.theme_section_appearance))
            ThemeOptionCard {
                val options = listOf(
                    AppThemeMode.SYSTEM to R.string.theme_auto,
                    AppThemeMode.LIGHT to R.string.theme_light,
                    AppThemeMode.DARK to R.string.theme_dark
                )
                PayPingSegmentedControl(
                    options = options.map { (mode, labelRes) -> mode to stringResource(labelRes) },
                    selected = settings.themeMode,
                    onSelect = onThemeModeChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_pure_black))
            ThemeOptionCard {
                val blackOptions = listOf(
                    false to R.string.theme_black_standard,
                    true to R.string.theme_black_pure
                )
                PayPingSegmentedControl(
                    options = blackOptions.map { (pureBlack, labelRes) -> pureBlack to stringResource(labelRes) },
                    selected = settings.pureBlack,
                    onSelect = onPureBlackChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_color))
            ThemeOptionCard {
                val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                val manualColorEnabled = !supportsDynamicColor || !settings.useDynamicColor

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (supportsDynamicColor) {
                        var sourceMenuExpanded by remember { mutableStateOf(false) }
                        val sourceOptions = listOf(
                            true to R.string.theme_color_source_wallpaper,
                            false to R.string.theme_color_source_custom
                        )
                        val activeSourceLabel = stringResource(
                            if (settings.useDynamicColor) {
                                R.string.theme_color_source_wallpaper
                            } else {
                                R.string.theme_color_source_custom
                            }
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable(role = Role.DropdownList) {
                                        sourceMenuExpanded = true
                                    }
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.theme_color_source_label),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Box {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = activeSourceLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = sourceMenuExpanded,
                                        onDismissRequest = { sourceMenuExpanded = false }
                                    ) {
                                        sourceOptions.forEach { (useWallpaper, labelRes) ->
                                            DropdownMenuItem(
                                                text = { Text(stringResource(labelRes)) },
                                                trailingIcon = if (settings.useDynamicColor == useWallpaper) {
                                                    {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                                onClick = {
                                                    sourceMenuExpanded = false
                                                    onUseDynamicColorChange(useWallpaper)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    }

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (manualColorEnabled) 1f else 0.38f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BaseAccentColor.entries.forEach { preset ->
                            AccentSwatchCircle(
                                argb = preset.argb,
                                selected = settings.accentColorArgb == preset.argb,
                                enabled = manualColorEnabled,
                                removable = false,
                                onSelect = { onSelectAccentColor(preset.argb) },
                                onRemove = {}
                            )
                        }

                        settings.customAccentColors.forEach { customArgb ->
                            AccentSwatchCircle(
                                argb = customArgb,
                                selected = settings.accentColorArgb == customArgb,
                                enabled = manualColorEnabled,
                                removable = true,
                                onSelect = { onSelectAccentColor(customArgb) },
                                onRemove = { onRemoveCustomAccentColor(customArgb) }
                            )
                        }

                        AddAccentSwatchButton(
                            enabled = manualColorEnabled,
                            onClick = { showColorPicker = true }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    var paletteMenuExpanded by remember { mutableStateOf(false) }
                    val paletteOptions = listOf(
                        PaletteStyle.VIBRANT to R.string.palette_style_vibrant,
                        PaletteStyle.TINTED to R.string.palette_style_tinted,
                        PaletteStyle.SOFT to R.string.palette_style_soft,
                        PaletteStyle.MONOCHROME to R.string.palette_style_monochrome
                    )
                    val activePaletteLabel = stringResource(
                        paletteOptions.first { it.first == settings.paletteStyle }.second
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (manualColorEnabled) 1f else 0.38f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable(enabled = manualColorEnabled, role = Role.DropdownList) {
                                    paletteMenuExpanded = true
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.theme_palette_style_label),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Box {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activePaletteLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = paletteMenuExpanded && manualColorEnabled,
                                    onDismissRequest = { paletteMenuExpanded = false }
                                ) {
                                    paletteOptions.forEach { (style, labelRes) ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(labelRes)) },
                                            trailingIcon = if (settings.paletteStyle == style) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                            onClick = {
                                                paletteMenuExpanded = false
                                                onPaletteStyleChange(style)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_font))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                val activeFontLabel = when (settings.appFont) {
                    AppFont.SYSTEM -> stringResource(R.string.font_system)
                    AppFont.ROBOTO -> stringResource(R.string.font_roboto)
                    AppFont.INTER -> stringResource(R.string.font_inter)
                    AppFont.NUNITO_SANS -> stringResource(R.string.font_nunito_sans)
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.DropdownList) {
                                fontMenuExpanded = true
                            }
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextFields,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = activeFontLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    DropdownMenu(
                        expanded = fontMenuExpanded,
                        onDismissRequest = { fontMenuExpanded = false }
                    ) {
                        val fontOptions = listOf(
                            AppFont.SYSTEM to R.string.font_system,
                            AppFont.ROBOTO to R.string.font_roboto,
                            AppFont.INTER to R.string.font_inter,
                            AppFont.NUNITO_SANS to R.string.font_nunito_sans
                        )
                        fontOptions.forEach { (option, labelRes) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(labelRes),
                                        fontFamily = fontFamilyFor(option)
                                    )
                                },
                                trailingIcon = if (settings.appFont == option) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                },
                                onClick = {
                                    fontMenuExpanded = false
                                    onAppFontChange(option)
                                }
                            )
                        }
                    }
                }
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_font_scale))
            ThemeOptionCard {
                val minScale = FontScaleRange.MIN_PERCENT.toFloat()
                val maxScale = FontScaleRange.MAX_PERCENT.toFloat()
                val stepSize = FontScaleRange.STEP_PERCENT
                val systemPercent = (LocalDensity.current.fontScale * 100f).roundToInt()
                var sliderPercent by remember(settings.fontScalePercent) {
                    mutableFloatStateOf(FontScaleRange.clamp(settings.fontScalePercent).toFloat())
                }
                val displayedPercent = if (settings.useSystemFontScale) {
                    systemPercent
                } else {
                    sliderPercent.roundToInt()
                }
                val scaleOptions = listOf(
                    true to R.string.font_scale_system,
                    false to R.string.font_scale_custom
                )

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PayPingSegmentedControl(
                        options = scaleOptions.map { (useSystem, labelRes) -> useSystem to stringResource(labelRes) },
                        selected = settings.useSystemFontScale,
                        onSelect = onUseSystemFontScaleChange
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.font_scale_size_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (settings.useSystemFontScale) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = "$displayedPercent%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (settings.useSystemFontScale) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }

                        Slider(
                            value = if (settings.useSystemFontScale) {
                                FontScaleRange.clamp(systemPercent).toFloat()
                            } else {
                                FontScaleRange.clamp(sliderPercent.roundToInt()).toFloat()
                            },
                            onValueChange = { raw ->
                                val snapped = FontScaleRange.clamp(
                                    ((raw - minScale) / stepSize).roundToInt() * stepSize + FontScaleRange.MIN_PERCENT
                                )
                                sliderPercent = snapped.toFloat()
                            },
                            onValueChangeFinished = {
                                val target = FontScaleRange.clamp(sliderPercent.roundToInt())
                                if (target != settings.fontScalePercent) {
                                    onFontScalePercentChange(target)
                                }
                            },
                            enabled = !settings.useSystemFontScale,
                            valueRange = minScale..maxScale,
                            steps = 7,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${FontScaleRange.MIN_PERCENT}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${FontScaleRange.MAX_PERCENT}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_bottom_bar))
            ThemeOptionCard {
                val barOptions = listOf(
                    BottomBarStyle.PINNED to R.string.theme_bar_pinned,
                    BottomBarStyle.FLOATING to R.string.theme_bar_floating
                )
                PayPingSegmentedControl(
                    options = barOptions.map { (style, labelRes) -> style to stringResource(labelRes) },
                    selected = settings.bottomBarStyle,
                    onSelect = onBottomBarStyleChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_liquid_glass))
            ThemeOptionCard {
                val glassOptions = listOf(
                    LiquidGlassLevel.NONE to R.string.theme_glass_none,
                    LiquidGlassLevel.STANDARD to R.string.theme_glass_standard,
                    LiquidGlassLevel.MAXIMUM to R.string.theme_glass_maximum
                )
                PayPingSegmentedControl(
                    options = glassOptions.map { (level, labelRes) -> level to stringResource(labelRes) },
                    selected = settings.liquidGlassLevel,
                    onSelect = onLiquidGlassLevelChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_animations))
            ThemeOptionCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val screenAnimOptions = listOf(
                        ScreenAnimationStyle.NONE to R.string.animation_style_none,
                        ScreenAnimationStyle.SLIDE to R.string.animation_style_slide,
                        ScreenAnimationStyle.FADE to R.string.animation_style_fade,
                        ScreenAnimationStyle.SPRING to R.string.animation_style_spring
                    )
                    ThemeDropdownRow(
                        label = stringResource(R.string.theme_screen_animation_label),
                        options = screenAnimOptions.map { (style, res) -> style to stringResource(res) },
                        selected = settings.screenAnimationStyle,
                        onSelect = onScreenAnimationStyleChange
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    val bottomBarAnimOptions = listOf(
                        BottomBarAnimationStyle.NONE to R.string.animation_style_none,
                        BottomBarAnimationStyle.SLIDE to R.string.animation_style_slide,
                        BottomBarAnimationStyle.FADE to R.string.animation_style_fade,
                        BottomBarAnimationStyle.SPRING to R.string.animation_style_spring
                    )
                    ThemeDropdownRow(
                        label = stringResource(R.string.theme_bottom_bar_animation_label),
                        options = bottomBarAnimOptions.map { (style, res) -> style to stringResource(res) },
                        selected = settings.bottomBarAnimationStyle,
                        onSelect = onBottomBarAnimationStyleChange
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    val speedEnabled = settings.screenAnimationStyle != ScreenAnimationStyle.NONE ||
                        settings.bottomBarAnimationStyle != BottomBarAnimationStyle.NONE
                    val minSpeed = AnimationSpeedRange.MIN_PERCENT.toFloat()
                    val maxSpeed = AnimationSpeedRange.MAX_PERCENT.toFloat()
                    val speedStep = AnimationSpeedRange.STEP_PERCENT
                    var speedSliderPercent by remember(settings.animationSpeedPercent) {
                        mutableFloatStateOf(AnimationSpeedRange.clamp(settings.animationSpeedPercent).toFloat())
                    }
                    val displayedSpeed = AnimationSpeedRange.formatMultiplier(speedSliderPercent.roundToInt())

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.theme_animation_speed_label),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = if (speedEnabled) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = displayedSpeed,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (speedEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        Slider(
                            value = AnimationSpeedRange.clamp(speedSliderPercent.roundToInt()).toFloat(),
                            onValueChange = { raw ->
                                val snapped = AnimationSpeedRange.clamp(
                                    ((raw - minSpeed) / speedStep).roundToInt() * speedStep + AnimationSpeedRange.MIN_PERCENT
                                )
                                speedSliderPercent = snapped.toFloat()
                            },
                            onValueChangeFinished = {
                                val target = AnimationSpeedRange.clamp(speedSliderPercent.roundToInt())
                                if (target != settings.animationSpeedPercent) {
                                    onAnimationSpeedPercentChange(target)
                                }
                            },
                            enabled = speedEnabled,
                            valueRange = minSpeed..maxSpeed,
                            steps = 5,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = AnimationSpeedRange.formatMultiplier(AnimationSpeedRange.MIN_PERCENT),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = AnimationSpeedRange.formatMultiplier(AnimationSpeedRange.MAX_PERCENT),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColorArgb = settings.accentColorArgb,
            onDismiss = { showColorPicker = false },
            onConfirm = { pickedArgb ->
                showColorPicker = false
                onAddCustomAccentColor(pickedArgb)
            }
        )
    }
}

@Composable
private fun ExternalSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun <T> ThemeDropdownRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val activeLabel = options.firstOrNull { it.first == selected }?.second.orEmpty()

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable(role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = activeLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { (option, optionLabel) ->
                        DropdownMenuItem(
                            text = { Text(optionLabel) },
                            trailingIcon = if (selected == option) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = {
                                expanded = false
                                onSelect(option)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun AccentSwatchCircle(
    argb: Long,
    selected: Boolean,
    enabled: Boolean,
    removable: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    val swatchColor = Color(argb)
    val checkTint = if (swatchColor.luminance() > 0.52f) Color(0xFF111413) else Color.White
    val ringColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent

    Box(modifier = Modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) ringColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .clickable(enabled = enabled, role = Role.Button, onClick = onSelect),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = checkTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (removable) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun AddAccentSwatchButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.color_picker_title),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}
