package com.darkxwn.payping.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

/**
 * Bottom sheet dialog where dragging/scrolling anywhere inside the content body
 * can never move or dismiss the sheet. Only swiping down on the top drag handle
 * bar, tapping the scrim outside, or pressing Back dismisses it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayPingModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val dismissThresholdPx = remember(density) { with(density) { 80.dp.toPx() } }
    val fallbackHeightPx = remember(density) { with(density) { 480.dp.toPx() } }
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var sheetHeightPx by remember { mutableFloatStateOf(fallbackHeightPx) }
    var isDismissing by remember { mutableStateOf(false) }

    val slideProgress = remember { Animatable(0f) } // 0 = hidden, 1 = fully shown
    val dragOffsetPx = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        slideProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.9f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    fun animateAndDismiss() {
        if (isDismissing) return
        isDismissing = true
        scope.launch {
            slideProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 180)
            )
            onDismissRequest()
        }
    }

    val scrimInteractionSource = remember { MutableInteractionSource() }
    val sheetBlockInteraction = remember { MutableInteractionSource() }
    val scrimColor = BottomSheetDefaults.ScrimColor

    Dialog(
        onDismissRequest = { animateAndDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimColor.copy(alpha = scrimColor.alpha * slideProgress.value.coerceIn(0f, 1f)))
                .clickable(
                    interactionSource = scrimInteractionSource,
                    indication = null,
                    onClick = { animateAndDismiss() }
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(top = statusTopPadding + 16.dp)
                    .onGloballyPositioned { coords ->
                        if (coords.size.height > 0) {
                            sheetHeightPx = coords.size.height.toFloat()
                        }
                    }
                    .graphicsLayer {
                        val baseSlide = (1f - slideProgress.value) * sheetHeightPx
                        translationY = (baseSlide + dragOffsetPx.value).coerceAtLeast(0f)
                    }
                    .clickable(
                        interactionSource = sheetBlockInteraction,
                        indication = null,
                        onClick = {}
                    ),
                shape = BottomSheetDefaults.ExpandedShape,
                color = BottomSheetDefaults.ContainerColor,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(bottom = navBottomPadding)
                ) {
                    // Only this top handle strip can drag the sheet down to dismiss.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(dismissThresholdPx) {
                                val velocityTracker = VelocityTracker()
                                detectVerticalDragGestures(
                                    onDragStart = {
                                        velocityTracker.resetTracking()
                                    },
                                    onVerticalDrag = { change, dragAmount ->
                                        change.consume()
                                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                                        val nextOffset = (dragOffsetPx.value + dragAmount).coerceAtLeast(0f)
                                        scope.launch { dragOffsetPx.snapTo(nextOffset) }
                                    },
                                    onDragCancel = {
                                        scope.launch {
                                            dragOffsetPx.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                            )
                                        }
                                    },
                                    onDragEnd = {
                                        val velocityY = velocityTracker.calculateVelocity().y
                                        if (dragOffsetPx.value > dismissThresholdPx || velocityY > 700f) {
                                            animateAndDismiss()
                                        } else {
                                            scope.launch {
                                                dragOffsetPx.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                                )
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        BottomSheetDefaults.DragHandle()
                    }

                    content()
                }
            }
        }
    }
}
