package com.darkxwn.payping.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.ChartPeriod
import com.darkxwn.payping.domain.logic.DailyChartEntry
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.logic.ReminderPlanner
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.update.AppReleaseInfo
import com.darkxwn.payping.ui.MainUiState
import com.darkxwn.payping.ui.components.NotificationPermissionBanner
import com.darkxwn.payping.ui.components.PayPingSegmentedControl
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.SummaryOverviewCards
import com.darkxwn.payping.ui.components.UpdateAvailableBanner
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.legibleCategoryAccentColor
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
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

    val remindersByDate = remember(uiState.reminders) {
        uiState.reminders
            .sortedWith(compareBy<PaymentReminder>({ it.notifyHour }, { it.notifyMinute }, { it.title.lowercase() }))
            .groupBy { it.dueDate }
    }
    val selectedDayReminders = remember(remindersByDate, selectedDate) {
        remindersByDate[selectedDate].orEmpty()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp + bottomBarClearance
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!hasNotificationPermission) {
                item(key = "permission_banner") {
                    NotificationPermissionBanner(
                        onAllowClick = onRequestNotificationPermission
                    )
                }
            }

            if (availableUpdate != null) {
                item(key = "update_banner") {
                    UpdateAvailableBanner(
                        release = availableUpdate,
                        onOpenClick = onOpenUpdateClick,
                        onDismissClick = onDismissUpdateBanner
                    )
                }
            }

            item(key = "summary_card") {
                SummaryOverviewCards(
                    summary = uiState.summary,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode
                )
            }

            item(key = "daily_chart_card") {
                DailyPaymentsChartCard(
                    reminders = uiState.reminders,
                    today = today,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode,
                    language = uiState.settings.language
                )
            }

            item(key = "category_chart_card") {
                CategoryExpensesChartCard(
                    reminders = uiState.reminders,
                    customCategories = uiState.customCategories,
                    today = today,
                    defaultCurrencyCode = uiState.settings.defaultCurrencyCode,
                    language = uiState.settings.language
                )
            }

            item(key = "calendar_card") {
                PaymentCalendarCard(
                    visibleMonth = visibleMonth,
                    today = today,
                    selectedDate = selectedDate,
                    remindersByDate = remindersByDate,
                    selectedDayReminders = selectedDayReminders,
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
    var selectedPeriodName by rememberSaveable { mutableStateOf(ChartPeriod.WEEK.name) }
    var preferredCurrency by rememberSaveable(defaultCurrencyCode) { mutableStateOf(defaultCurrencyCode) }
    var selectedEntryEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }

    val selectedPeriod = remember(selectedPeriodName) {
        ChartPeriod.entries.firstOrNull { it.name == selectedPeriodName } ?: ChartPeriod.WEEK
    }
    val chartSummary = remember(reminders, today, selectedPeriod, preferredCurrency) {
        ReminderPlanner.buildDailyChart(
            reminders = reminders,
            today = today,
            period = selectedPeriod,
            preferredCurrencyCode = preferredCurrency
        )
    }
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
                title = stringResource(R.string.home_chart_title),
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

            if (selectedEntry != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatLocalDate(selectedEntry.date, language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = MoneyFormat.formatMinorAmount(
                                selectedEntry.totalMinor,
                                chartSummary.currencyCode
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (chartSummary.maxDailyMinor <= 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.home_chart_empty),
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
                    LazyRow(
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
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (entry.totalMinor > 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(maxHeight * animatedFraction)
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
                        .height(110.dp),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(134.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 22.dp.toPx()
                            val selectedStrokePx = 26.dp.toPx()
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
                            modifier = Modifier.padding(horizontal = 24.dp)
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
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        resolvedSlices.forEach { (slice, category, color) ->
                            val isSelected = selectedCategoryUid == slice.categoryUid
                            val pct = (slice.fraction * 100f).roundToInt().coerceIn(0, 100)
                            Surface(
                                onClick = {
                                    selectedCategoryUid = if (isSelected) null else slice.categoryUid
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    color.copy(alpha = 0.14f)
                                } else {
                                    Color.Transparent
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun PaymentCalendarCard(
    visibleMonth: YearMonth,
    today: LocalDate,
    selectedDate: LocalDate,
    remindersByDate: Map<LocalDate, List<PaymentReminder>>,
    selectedDayReminders: List<PaymentReminder>,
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
                                val dotCount = dayReminders.size.coerceAtMost(3)
                                val hasOverdue = dayReminders.any { it.dueDate.isBefore(today) }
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
                        if (selectedDayReminders.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = selectedDayReminders.size.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (selectedDayReminders.isEmpty()) {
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
