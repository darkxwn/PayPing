package com.darkxwn.payping.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

data class PayPingDropdownOption<T>(
    val value: T,
    val label: String,
    val menuLabel: String = label,
    val fontFamily: FontFamily? = null
)

private class TopEndAnchorPositionProvider(
    private val marginPx: Int
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val rawX = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.right - popupContentSize.width
        } else {
            anchorBounds.left
        }
        val x = rawX.coerceIn(
            marginPx,
            (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
        )
        val rawY = anchorBounds.top
        val y = rawY.coerceIn(
            marginPx,
            (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
        )
        return IntOffset(x, y)
    }
}

/**
 * Displays the selected option inside a background-tinted capsule that smoothly morphs
 * into the full dropdown menu when tapped.
 */
@Composable
fun <T> PayPingDropdownCapsule(
    options: List<PayPingDropdownOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelOverride: String? = null,
    capsuleColor: Color = MaterialTheme.colorScheme.background,
    menuColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    compact: Boolean = false
) {
    val density = LocalDensity.current
    val marginPx = with(density) { 8.dp.roundToPx() }
    val positionProvider = remember(marginPx) { TopEndAnchorPositionProvider(marginPx) }

    val selectedOption = options.firstOrNull { it.value == selected }
    val activeLabel = labelOverride ?: selectedOption?.label.orEmpty()

    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    var keepPopupMounted by remember { mutableStateOf(false) }
    val morphProgress = remember { Animatable(0f) }

    LaunchedEffect(expanded) {
        if (expanded) {
            keepPopupMounted = true
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 240,
                    easing = FastOutSlowInEasing
                )
            )
        } else if (keepPopupMounted) {
            morphProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 175,
                    easing = FastOutLinearInEasing
                )
            )
            keepPopupMounted = false
        }
    }

    val progress = morphProgress.value

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = capsuleColor,
            modifier = Modifier
                .onSizeChanged { anchorSize = it }
                .alpha(if (keepPopupMounted) (1f - progress * 2.5f).coerceIn(0f, 1f) else 1f)
                .clip(RoundedCornerShape(50))
                .clickable(
                    enabled = enabled,
                    role = Role.DropdownList
                ) { onExpandedChange(true) }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    start = if (compact) 10.dp else 12.dp,
                    end = if (compact) 6.dp else 8.dp,
                    top = if (compact) 4.dp else 6.dp,
                    bottom = if (compact) 4.dp else 6.dp
                )
            ) {
                Text(
                    text = activeLabel,
                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    fontFamily = selectedOption?.fontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(if (compact) 2.dp else 4.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(if (compact) 16.dp else 18.dp)
                        .graphicsLayer { rotationZ = 180f * progress }
                )
            }
        }

        if (keepPopupMounted) {
            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = { onExpandedChange(false) },
                properties = PopupProperties(focusable = true)
            ) {
                val anchorW = with(density) { anchorSize.width.toDp() }.coerceAtLeast(72.dp)
                val anchorH = with(density) { anchorSize.height.toDp() }.coerceAtLeast(32.dp)
                val cornerDp = lerp(anchorH / 2f, 16.dp, progress)
                val bgColor = lerp(capsuleColor, menuColor, progress)
                val contentAlpha = ((progress - 0.14f) / 0.86f).coerceIn(0f, 1f)
                val scaleX = 1f - (1f - (anchorW.value / 180f).coerceIn(0.45f, 1f)) * (1f - progress) * 0.25f

                // Measure full natural menu dimensions and smoothly morph the container from capsule bounds.
                var measuredMenuSize by remember { mutableStateOf(IntSize.Zero) }
                val targetW = with(density) { measuredMenuSize.width.toDp() }
                val targetH = with(density) { measuredMenuSize.height.toDp() }
                val morphReady = measuredMenuSize.width > 0 && measuredMenuSize.height > 0

                val containerShape = RoundedCornerShape(cornerDp)
                val modifierSize = if (morphReady) {
                    Modifier.size(
                        width = lerp(anchorW, targetW, progress),
                        height = lerp(anchorH, targetH, progress)
                    )
                } else {
                    Modifier
                }

                Box(
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .graphicsLayer {
                            this.scaleX = if (morphReady) 1f else scaleX
                            shadowElevation = with(density) { (progress * 8.dp.toPx()) }
                            shape = containerShape
                            clip = true
                        }
                        .background(bgColor, containerShape)
                ) {
                    // Hidden layout pass holder guarantees exact target size on first frame.
                    Surface(
                        color = Color.Transparent,
                        shape = containerShape,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f * progress)
                        ),
                        modifier = modifierSize
                    ) {
                        Box(
                            modifier = Modifier
                                .wrapContentSize(align = Alignment.TopEnd, unbounded = true)
                                .graphicsLayer { alpha = contentAlpha }
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(IntrinsicSize.Max)
                                    .widthIn(min = anchorW.coerceAtLeast(156.dp), max = 280.dp)
                                    .onSizeChanged { newSize ->
                                        if (!morphReady || (newSize.width > 0 && newSize.height > 0)) {
                                            measuredMenuSize = newSize
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                options.forEach { option ->
                                    val isSelected = option.value == selected
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                } else {
                                                    Color.Transparent
                                                }
                                            )
                                            .clickable(role = Role.DropdownList) {
                                                onExpandedChange(false)
                                                onSelect(option.value)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option.menuLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            fontFamily = option.fontFamily,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isSelected) {
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
