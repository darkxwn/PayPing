package com.darkxwn.payping.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties

data class PayPingDropdownOption<T>(
    val value: T,
    val label: String,
    val menuLabel: String = label,
    val fontFamily: FontFamily? = null
)

private val MorphExpandEasing = CubicBezierEasing(0.18f, 0f, 0f, 1f)

private class CapsuleMorphPositionProvider(
    private val marginPx: Int,
    private val shadowPadPx: Int,
    private val onDirectionResolved: (openUpward: Boolean) -> Unit
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val menuHeight = (popupContentSize.height - shadowPadPx * 2).coerceAtLeast(1)
        val spaceBelow = windowSize.height - anchorBounds.top - marginPx
        val spaceAbove = anchorBounds.bottom - marginPx
        val openUpward = spaceBelow < menuHeight && spaceAbove > spaceBelow
        onDirectionResolved(openUpward)

        val rawX = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.right - popupContentSize.width + shadowPadPx
        } else {
            anchorBounds.left - shadowPadPx
        }
        val x = rawX.coerceIn(
            marginPx - shadowPadPx,
            (windowSize.width - popupContentSize.width - marginPx + shadowPadPx).coerceAtLeast(marginPx - shadowPadPx)
        )
        val rawY = if (openUpward) {
            anchorBounds.bottom - popupContentSize.height + shadowPadPx
        } else {
            anchorBounds.top - shadowPadPx
        }
        val y = rawY.coerceIn(
            marginPx - shadowPadPx,
            (windowSize.height - popupContentSize.height - marginPx + shadowPadPx).coerceAtLeast(marginPx - shadowPadPx)
        )
        return IntOffset(x, y)
    }
}

private class MorphClipShape(
    private val leftPx: Float,
    private val topPx: Float,
    private val rightPx: Float,
    private val bottomPx: Float,
    private val radiusPx: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = Outline.Rounded(
        RoundRect(
            rect = Rect(left = leftPx, top = topPx, right = rightPx, bottom = bottomPx),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    )
}

/**
 * Displays the selected option inside a capsule matching its parent background that smoothly
 * morphs into a downward (or upward near bottom edge) menu using a fixed-size Popup to avoid
 * WindowManager resizing jitter.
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
    capsuleColor: Color = Color.Transparent,
    menuColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    compact: Boolean = false
) {
    val density = LocalDensity.current
    val marginPx = with(density) { 12.dp.roundToPx() }
    val shadowPadDp = 10.dp
    val shadowPadPx = with(density) { shadowPadDp.roundToPx() }

    val selectedOption = options.firstOrNull { it.value == selected }
    val activeLabel = labelOverride ?: selectedOption?.label.orEmpty()

    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    var keepPopupMounted by remember { mutableStateOf(false) }
    var openUpward by remember { mutableStateOf(false) }
    var measuredMenuSize by remember { mutableStateOf(IntSize.Zero) }
    val morphProgress = remember { Animatable(0f) }

    val positionProvider = remember(marginPx, shadowPadPx) {
        CapsuleMorphPositionProvider(
            marginPx = marginPx,
            shadowPadPx = shadowPadPx,
            onDirectionResolved = { upward ->
                if (openUpward != upward) {
                    openUpward = upward
                }
            }
        )
    }

    LaunchedEffect(expanded) {
        if (expanded) {
            keepPopupMounted = true
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 280,
                    easing = MorphExpandEasing
                )
            )
        } else if (keepPopupMounted) {
            morphProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = 190,
                    easing = FastOutLinearInEasing
                )
            )
            keepPopupMounted = false
            measuredMenuSize = IntSize.Zero
        }
    }

    val progress = morphProgress.value
    // Base capsule stays crisp with zero blank flash while the popup opens/closes.
    val baseCapsuleAlpha = if (keepPopupMounted) {
        ((0.45f - progress) / 0.30f).coerceIn(0f, 1f)
    } else {
        1f
    }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = capsuleColor,
            modifier = Modifier
                .onSizeChanged { anchorSize = it }
                .alpha(baseCapsuleAlpha)
                .clip(RoundedCornerShape(50))
                .clickable(
                    enabled = enabled,
                    role = Role.DropdownList
                ) { onExpandedChange(true) }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    start = if (compact) 12.dp else 16.dp,
                    end = if (compact) 8.dp else 12.dp,
                    top = if (compact) 6.dp else 10.dp,
                    bottom = if (compact) 6.dp else 10.dp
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
                Spacer(modifier = Modifier.width(if (compact) 3.dp else 5.dp))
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
            val outlineColor = MaterialTheme.colorScheme.outlineVariant
            val selectedBgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            val selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
            val normalTextColor = MaterialTheme.colorScheme.onSurface
            val checkTint = MaterialTheme.colorScheme.primary

            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = { onExpandedChange(false) },
                properties = PopupProperties(focusable = true)
            ) {
                val anchorWPx = anchorSize.width.toFloat().coerceAtLeast(with(density) { 88.dp.toPx() })
                val anchorHPx = anchorSize.height.toFloat().coerceAtLeast(with(density) { 40.dp.toPx() })
                val openRadiusPx = with(density) { 16.dp.toPx() }
                val closedRadiusPx = (anchorHPx / 2f).coerceAtLeast(with(density) { 22.dp.toPx() })
                val borderStrokePx = with(density) { 1.dp.toPx() }

                val menuWPx = measuredMenuSize.width.toFloat()
                val menuHPx = measuredMenuSize.height.toFloat()
                val ready = menuWPx > 0f && menuHPx > 0f

                val leftPx = if (ready) lerp((menuWPx - anchorWPx).coerceAtLeast(0f), 0f, progress) else 0f
                val topPx = if (ready && openUpward) lerp((menuHPx - anchorHPx).coerceAtLeast(0f), 0f, progress) else 0f
                val rightPx = if (ready) menuWPx else 0f
                val bottomPx = if (ready && !openUpward) lerp(anchorHPx, menuHPx, progress) else menuHPx
                val radiusPx = lerp(closedRadiusPx, openRadiusPx, progress)

                val bgAlpha = (progress * 1.6f).coerceIn(0f, 1f)
                val contentAlpha = if (ready) ((progress - 0.12f) / 0.65f).coerceIn(0f, 1f) else 0f
                val slideOffsetPx = with(density) { 6.dp.toPx() } * (1f - progress) * (if (openUpward) 1f else -1f)
                val shadowColor = Color.Black.copy(alpha = 0.18f * progress)

                val clipShape = MorphClipShape(
                    leftPx = leftPx,
                    topPx = topPx,
                    rightPx = rightPx,
                    bottomPx = bottomPx,
                    radiusPx = radiusPx
                )

                // Constant-size outer box inside the Popup prevents WindowManager resizing & text jitter.
                Box(
                    modifier = Modifier
                        .padding(shadowPadDp)
                        .drawBehind {
                            if (!ready) return@drawBehind
                            val rectW = (rightPx - leftPx).coerceAtLeast(0f)
                            val rectH = (bottomPx - topPx).coerceAtLeast(0f)
                            val corner = CornerRadius(radiusPx, radiusPx)

                            // Soft shadow painted purely in Compose so it expands cleanly with the capsule.
                            if (progress > 0.02f) {
                                val spread = 3.dp.toPx() * progress
                                val yDrop = 3.dp.toPx() * progress
                                drawRoundRect(
                                    color = shadowColor,
                                    topLeft = Offset(leftPx - spread * 0.4f, topPx + yDrop - spread * 0.3f),
                                    size = Size(rectW + spread * 0.8f, rectH + spread * 0.6f),
                                    cornerRadius = CornerRadius(radiusPx + spread * 0.4f, radiusPx + spread * 0.4f)
                                )
                            }

                            drawRoundRect(
                                color = menuColor.copy(alpha = bgAlpha),
                                topLeft = Offset(leftPx, topPx),
                                size = Size(rectW, rectH),
                                cornerRadius = corner
                            )
                            drawRoundRect(
                                color = outlineColor.copy(alpha = 0.38f * progress),
                                topLeft = Offset(leftPx, topPx),
                                size = Size(rectW, rectH),
                                cornerRadius = corner,
                                style = Stroke(width = borderStrokePx)
                            )
                        }
                        .graphicsLayer {
                            if (ready) {
                                shape = clipShape
                                clip = true
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .widthIn(min = with(density) { anchorWPx.toDp() }.coerceAtLeast(164.dp), max = 280.dp)
                            .onSizeChanged { newSize ->
                                if (measuredMenuSize == IntSize.Zero && newSize.width > 0 && newSize.height > 0) {
                                    measuredMenuSize = newSize
                                }
                            }
                            .graphicsLayer {
                                alpha = contentAlpha
                                translationY = slideOffsetPx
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
                                    .background(if (isSelected) selectedBgColor else Color.Transparent)
                                    .clickable(enabled = expanded, role = Role.DropdownList) {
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
                                    color = if (isSelected) selectedTextColor else normalTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = checkTint,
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
