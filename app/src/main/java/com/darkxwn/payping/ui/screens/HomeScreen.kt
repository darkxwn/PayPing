package com.darkxwn.payping.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.ChartPeriod
import com.darkxwn.payping.domain.logic.DailyChartEntry
import com.darkxwn.payping.domain.logic.DailyChartSummary
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.logic.ReminderPlanner
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.HomeWidgetType
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.update.AppReleaseInfo
import com.darkxwn.payping.ui.MainUiState
import com.darkxwn.payping.ui.components.NotificationPermissionBanner
import com.darkxwn.payping.ui.components.PayPingSegmentedControl
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.SpentSummaryCards
import com.darkxwn.payping.ui.components.SummaryOverviewCards
import com.darkxwn.payping.ui.components.UpdateAvailableBanner
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.legibleCategoryAccentColor
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import kotlinx.coroutines.isActive
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: MainUiState,
    hasNotificationPermission: Boolean,
    availableUpdate: AppReleaseInfo? = null,
    onRequestNotificationPermission: () -> Unit,
    onOpenUpdateClick: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    onReminderClick: (Long) -> Unit,
    onHomeWidgetOrderChange: (List<HomeWidgetType>) -> Unit = {},
    onHomeWidgetsChange: (List<HomeWidgetType>, Set<HomeWidgetType>) -> Unit = { order, _ ->
        onHomeWidgetOrderChange(order)
    },
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val today = uiState.today
    val currentMonth = YearMonth.from(today)

    var visibleYear by rememberSaveable { mutableIntStateOf(currentMonth.year) }
    var visibleMonthValue by rememberSaveable { mutableIntStateOf(currentMonth.monthValue) }
    var selectedDateEpochDay by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }

    val visibleMonth = remember(visibleYear, visibleMonthValue) {
        YearMonth.of(visibleYear, visibleMonthValue)
    }
    val selectedDate = remember(selectedDateEpochDay) {
        LocalDate.ofEpochDay(selectedDateEpochDay)
    }

    val zone = remember { ZoneId.systemDefault() }
    val remindersByDate = remember(uiState.reminders) {
        uiState.reminders
            .sortedWith(compareBy<PaymentReminder>({ it.notifyHour }, { it.notifyMinute }, { it.title.lowercase() }))
            .groupBy { it.dueDate }
    }
    val historyByDate = remember(uiState.history) {
        uiState.history
            .sortedByDescending { it.paidAtEpochMillis }
            .groupBy { it.dueDate }
    }
    val selectedDayReminders = remember(remindersByDate, selectedDate) {
        remindersByDate[selectedDate].orEmpty()
    }
    val selectedDayHistory = remember(historyByDate, selectedDate) {
        historyByDate[selectedDate].orEmpty()
    }
    val spentSummary = remember(uiState.history, today, uiState.settings.defaultCurrencyCode) {
        ReminderPlanner.calculateSpentSummary(
            history = uiState.history,
            today = today,
            defaultCurrencyCode = uiState.settings.defaultCurrencyCode
        )
    }
    val upcomingListReminders = remember(uiState.reminders, today) {
        val threeDayHorizon = today.plusDays(2)
        uiState.reminders
            .filter { !it.dueDate.isAfter(threeDayHorizon) }
            .sortedWith(
                compareBy<PaymentReminder>(
                    { it.dueDate },
                    { it.notifyHour },
                    { it.notifyMinute },
                    { it.title.lowercase() }
                )
            )
    }

    val persistedOrder = remember(uiState.settings.homeWidgetOrder) {
        HomeWidgetType.normalizeOrder(uiState.settings.homeWidgetOrder)
    }
    val persistedHidden = uiState.settings.homeHiddenWidgets
    var isEditingWidgets by remember { mutableStateOf(false) }
    var workingOrder by remember(persistedOrder) { mutableStateOf(persistedOrder) }
    var workingHidden by remember(persistedHidden) { mutableStateOf(persistedHidden) }
    val activeWidgets = remember(workingOrder, workingHidden) {
        workingOrder.filterNot { it in workingHidden }
    }
    val availableWidgets = remember(workingHidden) {
        HomeWidgetType.DEFAULT_ORDER.filter { it in workingHidden }
    }
    var draggedWidget by remember { mutableStateOf<HomeWidgetType?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val widgetHeights = remember { mutableStateMapOf<HomeWidgetType, Float>() }
    var scrollViewportBounds by remember { mutableStateOf<Rect?>(null) }
    var activePointerRootY by remember { mutableFloatStateOf(Float.NaN) }
    val scrollState = rememberScrollState()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val spacingPx = remember(density) { with(density) { 12.dp.toPx() } }

    fun slotTop(index: Int, order: List<HomeWidgetType>): Float {
        var top = 0f
        for (i in 0 until index) {
            top += (widgetHeights[order[i]] ?: 0f) + spacingPx
        }
        return top
    }

    fun swapInFullOrder(first: HomeWidgetType, second: HomeWidgetType) {
        val full = workingOrder.toMutableList()
        val idxA = full.indexOf(first)
        val idxB = full.indexOf(second)
        if (idxA >= 0 && idxB >= 0) {
            full[idxA] = second
            full[idxB] = first
            workingOrder = full
        }
    }

    fun applyDragDelta(widget: HomeWidgetType, deltaY: Float) {
        dragOffsetY += deltaY
        var list = workingOrder.filterNot { it in workingHidden }
        var idx = list.indexOf(widget)
        if (idx < 0) return
        val myHeight = widgetHeights[widget] ?: return

        if (deltaY > 0f) {
            while (idx < list.lastIndex) {
                val nextWidget = list[idx + 1]
                val nextHeight = widgetHeights[nextWidget] ?: break
                val myBottom = slotTop(idx, list) + myHeight + dragOffsetY
                val nextCenter = slotTop(idx + 1, list) + nextHeight / 2f
                if (myBottom > nextCenter) {
                    swapInFullOrder(widget, nextWidget)
                    val updatedActive = list.toMutableList()
                    updatedActive[idx] = nextWidget
                    updatedActive[idx + 1] = widget
                    list = updatedActive
                    idx += 1
                    dragOffsetY -= (nextHeight + spacingPx)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } else {
                    break
                }
            }
        } else if (deltaY < 0f) {
            while (idx > 0) {
                val prevWidget = list[idx - 1]
                val prevHeight = widgetHeights[prevWidget] ?: break
                val myTop = slotTop(idx, list) + dragOffsetY
                val prevCenter = slotTop(idx - 1, list) + prevHeight / 2f
                if (myTop < prevCenter) {
                    swapInFullOrder(widget, prevWidget)
                    val updatedActive = list.toMutableList()
                    updatedActive[idx] = prevWidget
                    updatedActive[idx - 1] = widget
                    list = updatedActive
                    idx -= 1
                    dragOffsetY += (prevHeight + spacingPx)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } else {
                    break
                }
            }
        }

        val currentTop = slotTop(idx, list)
        var totalHeight = 0f
        for (i in list.indices) {
            totalHeight += (widgetHeights[list[i]] ?: 0f)
            if (i < list.lastIndex) totalHeight += spacingPx
        }
        val minOffset = -currentTop
        val maxOffset = (totalHeight - (currentTop + myHeight)).coerceAtLeast(minOffset)
        dragOffsetY = dragOffsetY.coerceIn(minOffset, maxOffset)
    }

    LaunchedEffect(draggedWidget) {
        val active = draggedWidget ?: return@LaunchedEffect
        val edgeZonePx = with(density) { 84.dp.toPx() }
        val minPxPerSec = with(density) { 140.dp.toPx() }
        val maxPxPerSec = with(density) { 360.dp.toPx() }
        var lastNanos = withFrameNanos { it }
        while (isActive && draggedWidget == active) {
            val nowNanos = withFrameNanos { it }
            val dtSec = (nowNanos - lastNanos).coerceIn(0L, 50_000_000L) / 1_000_000_000f
            lastNanos = nowNanos
            val bounds = scrollViewportBounds
            val ptrY = activePointerRootY
            if (bounds != null && !ptrY.isNaN() && dtSec > 0f) {
                val rawScroll = when {
                    ptrY < bounds.top + edgeZonePx && scrollState.value > 0 -> {
                        val factor = ((bounds.top + edgeZonePx - ptrY) / edgeZonePx).coerceIn(0f, 1f)
                        -(minPxPerSec + (maxPxPerSec - minPxPerSec) * factor) * dtSec
                    }
                    ptrY > bounds.bottom - edgeZonePx && scrollState.value < scrollState.maxValue -> {
                        val factor = ((ptrY - (bounds.bottom - edgeZonePx)) / edgeZonePx).coerceIn(0f, 1f)
                        (minPxPerSec + (maxPxPerSec - minPxPerSec) * factor) * dtSec
                    }
                    else -> 0f
                }
                if (rawScroll != 0f) {
                    val consumed = scrollState.scrollBy(rawScroll)
                    if (consumed != 0f) {
                        applyDragDelta(active, consumed)
                    }
                }
            }
        }
    }

    val commitAndExitEdit = {
        onHomeWidgetsChange(workingOrder, workingHidden)
        draggedWidget = null
        dragOffsetY = 0f
        activePointerRootY = Float.NaN
        isEditingWidgets = false
    }

    BackHandler(enabled = isEditingWidgets) {
        commitAndExitEdit()
    }

    val removeWidget: (HomeWidgetType) -> Unit = { widget ->
        val updatedHidden = workingHidden + widget
        workingHidden = updatedHidden
        if (draggedWidget == widget) {
            draggedWidget = null
            dragOffsetY = 0f
        }
        onHomeWidgetsChange(workingOrder, updatedHidden)
    }

    val addWidget: (HomeWidgetType) -> Unit = { widget ->
        val updatedHidden = workingHidden - widget
        val updatedOrder = workingOrder.filterNot { it == widget } + widget
        workingHidden = updatedHidden
        workingOrder = updatedOrder
        onHomeWidgetsChange(updatedOrder, updatedHidden)
    }

    @Composable
    fun renderWidgetContent(widgetType: HomeWidgetType) {
        when (widgetType) {
            HomeWidgetType.SUMMARY -> {
                SummaryOverviewCards(
                    summary = uiState.summary,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode
                )
            }
            HomeWidgetType.CALENDAR -> {
                PaymentCalendarCard(
                    visibleMonth = visibleMonth,
                    today = today,
                    selectedDate = selectedDate,
                    remindersByDate = remindersByDate,
                    historyByDate = historyByDate,
                    selectedDayReminders = selectedDayReminders,
                    selectedDayHistory = selectedDayHistory,
                    zone = zone,
                    language = uiState.settings.language,
                    onPreviousMonth = {
                        val prev = visibleMonth.minusMonths(1)
                        visibleYear = prev.year
                        visibleMonthValue = prev.monthValue
                    },
                    onNextMonth = {
                        val next = visibleMonth.plusMonths(1)
                        visibleYear = next.year
                        visibleMonthValue = next.monthValue
                    },
                    onJumpToToday = {
                        visibleYear = currentMonth.year
                        visibleMonthValue = currentMonth.monthValue
                        selectedDateEpochDay = today.toEpochDay()
                    },
                    onSelectDate = { date ->
                        selectedDateEpochDay = date.toEpochDay()
                    },
                    onReminderClick = onReminderClick
                )
            }
            HomeWidgetType.DAILY_CHART -> {
                DailyPaymentsChartCard(
                    reminders = uiState.reminders,
                    today = today,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode,
                    language = uiState.settings.language
                )
            }
            HomeWidgetType.PAST_DAILY_CHART -> {
                PastExpensesChartCard(
                    history = uiState.history,
                    today = today,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode,
                    language = uiState.settings.language
                )
            }
            HomeWidgetType.CATEGORY_CHART -> {
                CategoryExpensesChartCard(
                    reminders = uiState.reminders,
                    customCategories = uiState.customCategories,
                    today = today,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode,
                    language = uiState.settings.language
                )
            }
            HomeWidgetType.PAST_SUMMARY -> {
                SpentSummaryCards(
                    summary = spentSummary,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode
                )
            }
            HomeWidgetType.UPCOMING_LIST -> {
                UpcomingPaymentsWidgetCard(
                    reminders = upcomingListReminders,
                    today = today,
                    onReminderClick = onReminderClick
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (isEditingWidgets) R.string.home_edit_widgets_title else R.string.app_name
                        ),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (isEditingWidgets) {
                        FilledTonalIconButton(
                            onClick = commitAndExitEdit,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.home_edit_widgets_done)
                            )
                        }
                    } else {
                        IconButton(onClick = { isEditingWidgets = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.home_edit_widgets_action)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .onGloballyPositioned { coords ->
                    scrollViewportBounds = coords.boundsInRoot()
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 10.dp,
                        bottom = 24.dp + bottomBarClearance
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hasNotificationPermission && !isEditingWidgets) {
                    NotificationPermissionBanner(
                        onAllowClick = onRequestNotificationPermission
                    )
                }

                if (availableUpdate != null && !isEditingWidgets) {
                    UpdateAvailableBanner(
                        release = availableUpdate,
                        onOpenClick = onOpenUpdateClick,
                        onDismissClick = onDismissUpdateBanner
                    )
                }

                if (activeWidgets.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                if (isEditingWidgets) R.string.home_active_widgets_empty_edit
                                else R.string.home_active_widgets_empty
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp)
                        )
                    }
                } else {
                    activeWidgets.forEachIndexed { index, widgetType ->
                        key(widgetType) {
                            val isDragged = draggedWidget == widgetType
                            val isDimmedOther = draggedWidget != null && !isDragged

                            HomeReorderableWidgetSlot(
                                widgetType = widgetType,
                                wobbleIndex = index,
                                isEditingWidgets = isEditingWidgets,
                                isDragged = isDragged,
                                isDimmedOther = isDimmedOther,
                                dragOffsetY = if (isDragged) dragOffsetY else 0f,
                                onHeightChanged = { height ->
                                    widgetHeights[widgetType] = height
                                },
                                onEnterEditModeAndStartDrag = { pointerRootY ->
                                    isEditingWidgets = true
                                    draggedWidget = widgetType
                                    dragOffsetY = 0f
                                    activePointerRootY = pointerRootY
                                },
                                onDragDelta = { dy, pointerRootY ->
                                    activePointerRootY = pointerRootY
                                    applyDragDelta(widgetType, dy)
                                },
                                onFinishDrag = {
                                    if (draggedWidget == widgetType) {
                                        draggedWidget = null
                                        dragOffsetY = 0f
                                        activePointerRootY = Float.NaN
                                        onHomeWidgetsChange(workingOrder, workingHidden)
                                    }
                                },
                                onRemoveWidget = { removeWidget(widgetType) }
                            ) {
                                renderWidgetContent(widgetType)
                            }
                        }
                    }
                }

                if (isEditingWidgets && availableWidgets.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                    Text(
                        text = stringResource(R.string.home_available_widgets_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )

                    availableWidgets.chunked(2).forEach { rowWidgets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowWidgets.forEach { widgetType ->
                                key(widgetType) {
                                    val titleRes = when (widgetType) {
                                        HomeWidgetType.SUMMARY -> R.string.home_widget_summary
                                        HomeWidgetType.CALENDAR -> R.string.home_widget_calendar
                                        HomeWidgetType.DAILY_CHART -> R.string.home_widget_daily_chart
                                        HomeWidgetType.PAST_DAILY_CHART -> R.string.home_widget_past_daily_chart
                                        HomeWidgetType.CATEGORY_CHART -> R.string.home_widget_category_chart
                                        HomeWidgetType.PAST_SUMMARY -> R.string.home_widget_past_summary
                                        HomeWidgetType.UPCOMING_LIST -> R.string.home_widget_upcoming_list
                                    }
                                    AvailableWidgetPreviewCard(
                                        title = stringResource(titleRes),
                                        onAdd = { addWidget(widgetType) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        renderWidgetContent(widgetType)
                                    }
                                }
                            }
                            if (rowWidgets.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeReorderableWidgetSlot(
    widgetType: HomeWidgetType,
    wobbleIndex: Int,
    isEditingWidgets: Boolean,
    isDragged: Boolean,
    isDimmedOther: Boolean,
    dragOffsetY: Float,
    onHeightChanged: (Float) -> Unit,
    onEnterEditModeAndStartDrag: (pointerRootY: Float) -> Unit,
    onDragDelta: (dy: Float, pointerRootY: Float) -> Unit,
    onFinishDrag: () -> Unit,
    onRemoveWidget: () -> Unit,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val latestEnterAndStart by rememberUpdatedState(onEnterEditModeAndStartDrag)
    val latestOnDragDelta by rememberUpdatedState(onDragDelta)
    val latestOnFinishDrag by rememberUpdatedState(onFinishDrag)
    var slotCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val dragScale by animateFloatAsState(
        targetValue = when {
            isDragged -> 1.02f
            else -> 1f
        },
        label = "homeWidgetScale"
    )

    val density = LocalDensity.current
    val (wobbleRotation, floatXPx, floatYPx) = if (isEditingWidgets && !isDragged) {
        val infiniteTransition = rememberInfiniteTransition(label = "widgetFloat")
        val sineEasing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)
        val angle by infiniteTransition.animateFloat(
            initialValue = -0.35f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1650 + (wobbleIndex % 3) * 240,
                    easing = sineEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset((wobbleIndex * 390) % 1100)
            ),
            label = "widgetFloatAngle"
        )
        val driftYDp by infiniteTransition.animateFloat(
            initialValue = -3.4f,
            targetValue = 3.4f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1850 + (wobbleIndex % 3) * 270,
                    easing = sineEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset((wobbleIndex * 520) % 1400)
            ),
            label = "widgetFloatY"
        )
        val driftXDp by infiniteTransition.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 2350 + (wobbleIndex % 3) * 320,
                    easing = sineEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset((wobbleIndex * 670) % 1700)
            ),
            label = "widgetFloatX"
        )
        Triple(angle, with(density) { driftXDp.dp.toPx() }, with(density) { driftYDp.dp.toPx() })
    } else {
        Triple(0f, 0f, 0f)
    }

    val blockClicksSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragged) 2f else 0f)
            .onGloballyPositioned { coords ->
                slotCoords = coords
                onHeightChanged(coords.size.height.toFloat())
            }
            .graphicsLayer {
                translationX = if (isDragged) 0f else floatXPx
                translationY = if (isDragged) dragOffsetY else floatYPx
                scaleX = dragScale
                scaleY = dragScale
                rotationZ = wobbleRotation
                alpha = if (isDimmedOther) 0.72f else 1f
                shadowElevation = if (isDragged) 14f else 0f
            }
            .pointerInput(widgetType) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val downPos = down.position
                    var lastPos = downPos
                    val pointerId = down.id
                    val slop = viewConfiguration.touchSlop
                    val longPressTimeout = viewConfiguration.longPressTimeoutMillis

                    val cancelledBeforeTimeout = withTimeoutOrNull(longPressTimeout) {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == pointerId } ?: return@withTimeoutOrNull true
                            if (!change.pressed || event.changes.count { it.pressed } > 1) {
                                return@withTimeoutOrNull true
                            }
                            lastPos = change.position
                            if ((change.position - downPos).getDistance() > slop) {
                                return@withTimeoutOrNull true
                            }
                        }
                        @Suppress("UNREACHABLE_CODE")
                        false
                    }

                    if (cancelledBeforeTimeout != true) {
                        val startRootY = slotCoords?.localToRoot(lastPos)?.y ?: Float.NaN
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        latestEnterAndStart(startRootY)
                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                val dy = change.positionChange().y
                                val rootY = slotCoords?.localToRoot(change.position)?.y ?: Float.NaN
                                if (dy != 0f) {
                                    latestOnDragDelta(dy, rootY)
                                } else if (!rootY.isNaN()) {
                                    latestOnDragDelta(0f, rootY)
                                }
                                change.consume()
                            }
                        } finally {
                            latestOnFinishDrag()
                        }
                    }
                }
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
            if (isEditingWidgets) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = blockClicksSource,
                            indication = null,
                            onClick = {}
                        )
                )
            }
        }

        if (isEditingWidgets) {
            Surface(
                onClick = onRemoveWidget,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.error,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 6.dp, y = (-6).dp)
                    .size(28.dp)
                    .zIndex(3f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.home_widget_remove),
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AvailableWidgetPreviewCard(
    title: String,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val clickSource = remember { MutableInteractionSource() }
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    RoundedCornerShape(18.dp)
                )
                .clickable(role = Role.Button, onClick = onAdd)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 128.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clipToBounds()
            ) {
                ScaledWidgetPreview(
                    scale = 0.45f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    content()
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = clickSource,
                            indication = null,
                            onClick = onAdd
                        )
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        Surface(
            onClick = onAdd,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = (-6).dp)
                .size(28.dp)
                .zIndex(3f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.home_widget_add),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ScaledWidgetPreview(
    scale: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier.clipToBounds()
    ) { measurables, constraints ->
        val childWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth / scale).roundToInt().coerceAtLeast(1)
        } else {
            constraints.minWidth
        }
        val childConstraints = Constraints(
            minWidth = childWidth,
            maxWidth = childWidth,
            minHeight = 0,
            maxHeight = Constraints.Infinity
        )
        val placeable = measurables.first().measure(childConstraints)
        val scaledW = (placeable.width * scale).roundToInt()
        val scaledH = (placeable.height * scale).roundToInt()
        layout(scaledW, scaledH) {
            placeable.placeWithLayer(0, 0) {
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = scale
                scaleY = scale
            }
        }
    }
}

@Composable
private fun ChartHeaderAndPeriodSelector(
    title: String,
    totalMinor: Long,
    currencyCode: String,
    availableCurrencies: List<String>,
    selectedPeriod: ChartPeriod,
    onSelectPeriod: (ChartPeriod) -> Unit,
    onCycleCurrency: () -> Unit
) {
    val periodOptions = listOf(
        ChartPeriod.WEEK to stringResource(R.string.home_chart_period_week),
        ChartPeriod.MONTH to stringResource(R.string.home_chart_period_month),
        ChartPeriod.HALF_YEAR to stringResource(R.string.home_chart_period_half_year),
        ChartPeriod.YEAR to stringResource(R.string.home_chart_period_year)
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(
                        R.string.home_chart_total,
                        MoneyFormat.formatMinorAmount(totalMinor, currencyCode)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (availableCurrencies.size > 1) {
                Surface(
                    onClick = onCycleCurrency,
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = currencyCode,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        PayPingSegmentedControl(
            options = periodOptions,
            selected = selectedPeriod,
            onSelect = onSelectPeriod
        )
    }
}

@Composable
private fun DailyPaymentsChartCard(
    reminders: List<PaymentReminder>,
    today: LocalDate,
    defaultCurrencyCode: String,
    language: AppLanguage
) {
    DailyBarChartCard(
        title = stringResource(R.string.home_chart_title),
        emptyText = stringResource(R.string.home_chart_empty),
        defaultCurrencyCode = defaultCurrencyCode,
        language = language,
        periodSummaryLabel = { period ->
            when (period) {
                ChartPeriod.WEEK -> stringResource(R.string.home_upcoming_sum_week)
                ChartPeriod.MONTH -> stringResource(R.string.home_upcoming_sum_month)
                ChartPeriod.HALF_YEAR -> stringResource(R.string.home_upcoming_sum_half_year)
                ChartPeriod.YEAR -> stringResource(R.string.home_upcoming_sum_year)
            }
        },
        buildSummary = { period, preferredCurrency ->
            remember(reminders, today, period, preferredCurrency) {
                ReminderPlanner.buildDailyChart(
                    reminders = reminders,
                    today = today,
                    period = period,
                    preferredCurrencyCode = preferredCurrency
                )
            }
        }
    )
}

@Composable
private fun PastExpensesChartCard(
    history: List<PaymentHistory>,
    today: LocalDate,
    defaultCurrencyCode: String,
    language: AppLanguage
) {
    DailyBarChartCard(
        title = stringResource(R.string.home_past_chart_title),
        emptyText = stringResource(R.string.home_past_chart_empty),
        defaultCurrencyCode = defaultCurrencyCode,
        language = language,
        scrollToEnd = true,
        periodSummaryLabel = { period ->
            when (period) {
                ChartPeriod.WEEK -> stringResource(R.string.home_past_sum_week)
                ChartPeriod.MONTH -> stringResource(R.string.home_past_sum_month)
                ChartPeriod.HALF_YEAR -> stringResource(R.string.home_past_sum_half_year)
                ChartPeriod.YEAR -> stringResource(R.string.home_past_sum_year)
            }
        },
        buildSummary = { period, preferredCurrency ->
            remember(history, today, period, preferredCurrency) {
                ReminderPlanner.buildPastDailyChart(
                    history = history,
                    today = today,
                    period = period,
                    preferredCurrencyCode = preferredCurrency
                )
            }
        }
    )
}

@Composable
private fun DailyBarChartCard(
    title: String,
    emptyText: String,
    defaultCurrencyCode: String,
    language: AppLanguage,
    scrollToEnd: Boolean = false,
    periodSummaryLabel: @Composable (ChartPeriod) -> String,
    buildSummary: @Composable (period: ChartPeriod, preferredCurrency: String) -> DailyChartSummary
) {
    var selectedPeriodName by rememberSaveable { mutableStateOf(ChartPeriod.WEEK.name) }
    var preferredCurrency by rememberSaveable(defaultCurrencyCode) { mutableStateOf(defaultCurrencyCode) }
    var selectedEntryEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }

    val selectedPeriod = remember(selectedPeriodName) {
        ChartPeriod.entries.firstOrNull { it.name == selectedPeriodName } ?: ChartPeriod.WEEK
    }
    val chartSummary = buildSummary(selectedPeriod, preferredCurrency)
    val selectedEntry = remember(chartSummary.entries, selectedEntryEpochDay) {
        selectedEntryEpochDay?.let { epoch ->
            chartSummary.entries.firstOrNull { it.date.toEpochDay() == epoch }
        }
    }
    val shortDateFormatter = remember { DateTimeFormatter.ofPattern("d.MM") }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChartHeaderAndPeriodSelector(
                title = title,
                totalMinor = chartSummary.totalMinor,
                currencyCode = chartSummary.currencyCode,
                availableCurrencies = chartSummary.availableCurrencies,
                selectedPeriod = selectedPeriod,
                onSelectPeriod = { nextPeriod ->
                    selectedPeriodName = nextPeriod.name
                    selectedEntryEpochDay = null
                },
                onCycleCurrency = {
                    val idx = chartSummary.availableCurrencies.indexOfFirst {
                        it.equals(chartSummary.currencyCode, ignoreCase = true)
                    }
                    val nextIdx = (idx + 1) % chartSummary.availableCurrencies.size
                    preferredCurrency = chartSummary.availableCurrencies[nextIdx]
                }
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selectedEntry != null) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedEntry != null) {
                        Text(
                            text = formatLocalDate(selectedEntry.date, language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MoneyFormat.formatMinorAmount(
                                selectedEntry.totalMinor,
                                chartSummary.currencyCode
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false
                        )
                    } else {
                        Text(
                            text = periodSummaryLabel(selectedPeriod),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MoneyFormat.formatMinorAmount(
                                chartSummary.totalMinor,
                                chartSummary.currencyCode
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            if (chartSummary.maxDailyMinor <= 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val maxMinor = chartSummary.maxDailyMinor.coerceAtLeast(1L)
                if (selectedPeriod == ChartPeriod.WEEK) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chartSummary.entries.forEach { entry ->
                            DailyBarColumn(
                                entry = entry,
                                maxMinor = maxMinor,
                                isSelected = selectedEntryEpochDay == entry.date.toEpochDay(),
                                showLabel = true,
                                dateLabel = entry.date.format(shortDateFormatter),
                                onClick = {
                                    val epoch = entry.date.toEpochDay()
                                    selectedEntryEpochDay = if (selectedEntryEpochDay == epoch) null else epoch
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                } else {
                    val barSlotWidth = if (selectedPeriod == ChartPeriod.MONTH) 30.dp else 24.dp
                    val labelStep = if (selectedPeriod == ChartPeriod.MONTH) 5 else 7
                    val lazyRowState = rememberLazyListState()
                    LaunchedEffect(selectedPeriod, chartSummary.entries.size, scrollToEnd) {
                        if (scrollToEnd && chartSummary.entries.isNotEmpty()) {
                            lazyRowState.scrollToItem(chartSummary.entries.lastIndex)
                        }
                    }
                    LazyRow(
                        state = lazyRowState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (selectedPeriod == ChartPeriod.MONTH) 6.dp else 4.dp)
                    ) {
                        itemsIndexed(
                            items = chartSummary.entries,
                            key = { _, entry -> entry.date.toEpochDay() }
                        ) { index, entry ->
                            val showLabel = entry.totalMinor > 0L ||
                                entry.date.dayOfMonth == 1 ||
                                index % labelStep == 0
                            DailyBarColumn(
                                entry = entry,
                                maxMinor = maxMinor,
                                isSelected = selectedEntryEpochDay == entry.date.toEpochDay(),
                                showLabel = showLabel,
                                dateLabel = entry.date.format(shortDateFormatter),
                                onClick = {
                                    val epoch = entry.date.toEpochDay()
                                    selectedEntryEpochDay = if (selectedEntryEpochDay == epoch) null else epoch
                                },
                                modifier = Modifier
                                    .width(barSlotWidth)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyBarColumn(
    entry: DailyChartEntry,
    maxMinor: Long,
    isSelected: Boolean,
    showLabel: Boolean,
    dateLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetFraction = if (entry.totalMinor > 0L) {
        (entry.totalMinor.toFloat() / maxMinor.toFloat()).coerceIn(0.08f, 1f)
    } else {
        0f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        label = "barHeightFraction"
    )
    val barColor = when {
        isSelected -> MaterialTheme.colorScheme.tertiary
        entry.totalMinor > 0L -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (entry.totalMinor > 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .fillMaxHeight(animatedFraction)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(barColor)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
            modifier = Modifier.padding(top = 2.dp, bottom = 3.dp)
        )
        Text(
            text = if (showLabel) dateLabel else "",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected || entry.totalMinor > 0L) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CategoryExpensesChartCard(
    reminders: List<PaymentReminder>,
    customCategories: List<PaymentCategory>,
    today: LocalDate,
    defaultCurrencyCode: String,
    language: AppLanguage
) {
    var selectedPeriodName by rememberSaveable { mutableStateOf(ChartPeriod.MONTH.name) }
    var preferredCurrency by rememberSaveable(defaultCurrencyCode) { mutableStateOf(defaultCurrencyCode) }
    var selectedCategoryUid by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedPeriod = remember(selectedPeriodName) {
        ChartPeriod.entries.firstOrNull { it.name == selectedPeriodName } ?: ChartPeriod.MONTH
    }
    val chartSummary = remember(reminders, today, selectedPeriod, preferredCurrency) {
        ReminderPlanner.buildCategoryChart(
            reminders = reminders,
            today = today,
            period = selectedPeriod,
            preferredCurrencyCode = preferredCurrency
        )
    }
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val resolvedCategories = remember(chartSummary.slices, customCategories, langTag) {
        chartSummary.slices.map { slice ->
            slice to CategoryCatalog.resolve(slice.categoryUid, customCategories, langTag)
        }
    }
    val resolvedSlices = resolvedCategories.map { (slice, category) ->
        Triple(slice, category, legibleCategoryAccentColor(category.colorArgb))
    }
    val highlightedSlice = remember(resolvedSlices, selectedCategoryUid) {
        selectedCategoryUid?.let { uid -> resolvedSlices.firstOrNull { it.first.categoryUid == uid } }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ChartHeaderAndPeriodSelector(
                title = stringResource(R.string.home_category_chart_title),
                totalMinor = chartSummary.totalMinor,
                currencyCode = chartSummary.currencyCode,
                availableCurrencies = chartSummary.availableCurrencies,
                selectedPeriod = selectedPeriod,
                onSelectPeriod = { nextPeriod ->
                    selectedPeriodName = nextPeriod.name
                    selectedCategoryUid = null
                },
                onCycleCurrency = {
                    val idx = chartSummary.availableCurrencies.indexOfFirst {
                        it.equals(chartSummary.currencyCode, ignoreCase = true)
                    }
                    val nextIdx = (idx + 1) % chartSummary.availableCurrencies.size
                    preferredCurrency = chartSummary.availableCurrencies[nextIdx]
                    selectedCategoryUid = null
                }
            )

            if (resolvedSlices.isEmpty() || chartSummary.totalMinor <= 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(134.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.home_category_chart_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                val legendScrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 126.dp, max = 152.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(118.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 19.dp.toPx()
                            val selectedStrokePx = 23.dp.toPx()
                            val inset = selectedStrokePx / 2f
                            val arcSize = Size(size.width - selectedStrokePx, size.height - selectedStrokePx)
                            val topLeft = Offset(inset, inset)
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                            )

                            val gap = if (resolvedSlices.size > 1) 2.5f else 0f
                            var startAngle = -90f
                            resolvedSlices.forEach { (slice, _, color) ->
                                val rawSweep = 360f * slice.fraction
                                val sweep = (rawSweep - gap).coerceAtLeast(if (rawSweep > 0f) 1.5f else 0f)
                                val isHighlighted = selectedCategoryUid == slice.categoryUid
                                val alpha = if (selectedCategoryUid == null || isHighlighted) 1f else 0.35f
                                drawArc(
                                    color = color.copy(alpha = alpha),
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(
                                        width = if (isHighlighted) selectedStrokePx else strokePx,
                                        cap = StrokeCap.Butt
                                    )
                                )
                                startAngle += rawSweep
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            if (highlightedSlice != null) {
                                Text(
                                    text = "${(highlightedSlice.first.fraction * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = highlightedSlice.third
                                )
                                Text(
                                    text = MoneyFormat.formatMinorAmount(
                                        highlightedSlice.first.totalMinor,
                                        chartSummary.currencyCode
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = MoneyFormat.formatMinorAmount(
                                        chartSummary.totalMinor,
                                        chartSummary.currencyCode
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${resolvedSlices.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(max = 152.dp)
                            .verticalScroll(legendScrollState),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        resolvedSlices.forEach { (slice, category, color) ->
                            val isSelected = selectedCategoryUid == slice.categoryUid
                            val pct = (slice.fraction * 100f).roundToInt().coerceIn(0, 100)
                            val rowShape = RoundedCornerShape(8.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(
                                        if (isSelected) color.copy(alpha = 0.14f) else Color.Transparent
                                    )
                                    .clickable(role = Role.Button) {
                                        selectedCategoryUid = if (isSelected) null else slice.categoryUid
                                    }
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentCalendarCard(
    visibleMonth: YearMonth,
    today: LocalDate,
    selectedDate: LocalDate,
    remindersByDate: Map<LocalDate, List<PaymentReminder>>,
    historyByDate: Map<LocalDate, List<PaymentHistory>>,
    selectedDayReminders: List<PaymentReminder>,
    selectedDayHistory: List<PaymentHistory>,
    zone: ZoneId,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onReminderClick: (Long) -> Unit
) {
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val javaLocale = remember(langTag) { Locale.forLanguageTag(langTag) }
    val monthTitle = remember(visibleMonth, javaLocale) {
        val raw = visibleMonth.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", javaLocale))
        raw.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(javaLocale) else ch.toString()
        }
    }

    val firstDayOfWeek = remember(javaLocale) {
        WeekFields.of(javaLocale).firstDayOfWeek
    }
    val orderedWeekdays = remember(firstDayOfWeek) {
        (0 until 7).map { offset ->
            DayOfWeek.of(((firstDayOfWeek.value - 1 + offset) % 7) + 1)
        }
    }

    val dayCells = remember(visibleMonth, firstDayOfWeek) {
        val firstOfMonth = visibleMonth.atDay(1)
        val leadingEmpty = (firstOfMonth.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        val totalDays = visibleMonth.lengthOfMonth()
        val cells = MutableList<LocalDate?>(leadingEmpty) { null }
        for (day in 1..totalDays) {
            cells += visibleMonth.atDay(day)
        }
        val trailingEmpty = (7 - (cells.size % 7)) % 7
        repeat(trailingEmpty) { cells += null }
        cells.chunked(7)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                )
                if (visibleMonth != YearMonth.from(today) || selectedDate != today) {
                    Surface(
                        onClick = onJumpToToday,
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.home_calendar_today),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onPreviousMonth,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = null
                    )
                }
                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                orderedWeekdays.forEach { dayOfWeek ->
                    val label = dayOfWeek.getDisplayName(TextStyle.SHORT, javaLocale)
                        .trimEnd('.')
                        .replaceFirstChar { ch ->
                            if (ch.isLowerCase()) ch.titlecase(javaLocale) else ch.toString()
                        }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                dayCells.forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekRow.forEach { date ->
                            if (date == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                )
                            } else {
                                val dayReminders = remindersByDate[date].orEmpty()
                                val dayHistory = historyByDate[date].orEmpty()
                                val totalEvents = dayReminders.size + dayHistory.size
                                val dotCount = totalEvents.coerceAtMost(3)
                                val hasOverdue = dayReminders.any { it.dueDate.isBefore(today) }
                                val isOnlyHistory = dayReminders.isEmpty() && dayHistory.isNotEmpty()
                                val isToday = date == today
                                val isSelected = date == selectedDate

                                val cellBg = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    else -> Color.Transparent
                                }
                                val numberColor = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    isToday -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val dotColor = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    hasOverdue -> MaterialTheme.colorScheme.error
                                    isOnlyHistory -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                val cellShape = RoundedCornerShape(12.dp)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(cellShape)
                                        .background(cellBg)
                                        .then(
                                            if (isToday && !isSelected) {
                                                Modifier.border(
                                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                                    cellShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable(role = Role.Button) { onSelectDate(date) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || isToday || dotCount > 0) FontWeight.Bold else FontWeight.Medium,
                                        color = numberColor,
                                        modifier = Modifier.padding(bottom = if (dotCount > 0) 6.dp else 0.dp)
                                    )
                                    if (dotCount > 0) {
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 5.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            repeat(dotCount) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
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

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                R.string.home_day_payments_title,
                                formatLocalDate(selectedDate, language)
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val selectedTotalCount = selectedDayReminders.size + selectedDayHistory.size
                        if (selectedTotalCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = selectedTotalCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (selectedDayReminders.isEmpty() && selectedDayHistory.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_day_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedDayReminders.forEach { reminder ->
                                HomeDayPaymentCard(
                                    reminder = reminder,
                                    today = today,
                                    onClick = { onReminderClick(reminder.id) }
                                )
                            }
                            selectedDayHistory.forEach { historyItem ->
                                HomeDayHistoryCard(
                                    item = historyItem,
                                    zone = zone
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDayPaymentCard(
    reminder: PaymentReminder,
    today: LocalDate,
    onClick: () -> Unit
) {
    val isOverdue = reminder.dueDate.isBefore(today)
    val isToday = reminder.dueDate.isEqual(today)
    val daysDiff = ChronoUnit.DAYS.between(today, reminder.dueDate).toInt()

    val statusText = when {
        isOverdue -> stringResource(R.string.status_overdue)
        isToday -> stringResource(R.string.status_today)
        else -> stringResource(R.string.status_upcoming_days, daysDiff.coerceAtLeast(1))
    }
    val statusBg = when {
        isOverdue -> MaterialTheme.colorScheme.errorContainer
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val statusFg = when {
        isOverdue -> MaterialTheme.colorScheme.onErrorContainer
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val amountText = when {
        reminder.isVariableAmount && reminder.amountMinor == 0L ->
            stringResource(R.string.amount_variable_tbd)
        reminder.isVariableAmount ->
            "≈ ${MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)}"
        else ->
            MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)
    }

    Surface(
        onClick = onClick,
        color = if (isOverdue) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PaymentBadgeAvatar(
                title = reminder.title,
                badgeIconKey = reminder.badgeIconKey,
                badgeText = reminder.badgeText,
                badgeColorArgb = reminder.badgeColorArgb,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = statusBg
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusFg,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = MoneyFormat.formatTime(reminder.notifyHour, reminder.notifyMinute),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun UpcomingPaymentsWidgetCard(
    reminders: List<PaymentReminder>,
    today: LocalDate,
    onReminderClick: (Long) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.home_widget_upcoming_list),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (reminders.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = reminders.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (reminders.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_upcoming_list_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminders.forEach { reminder ->
                        HomeDayPaymentCard(
                            reminder = reminder,
                            today = today,
                            onClick = { onReminderClick(reminder.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDayHistoryCard(
    item: PaymentHistory,
    zone: ZoneId
) {
    val paidTime = remember(item.paidAtEpochMillis, zone) {
        Instant.ofEpochMilli(item.paidAtEpochMillis).atZone(zone).toLocalTime()
    }
    val amountText = MoneyFormat.formatMinorAmount(item.amountMinor, item.currencyCode)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PaymentBadgeAvatar(
                title = item.title,
                badgeIconKey = item.badgeIconKey,
                badgeText = item.badgeText,
                badgeColorArgb = item.badgeColorArgb,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = stringResource(R.string.home_calendar_paid_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = MoneyFormat.formatTime(paidTime.hour, paidTime.minute),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
