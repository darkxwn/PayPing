package com.darkxwn.payping.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.HistoryTimeBucket
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.logic.ReminderPlanner
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.CurrencyOption
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.ui.components.CategoryBadgeAvatar
import com.darkxwn.payping.ui.components.PayPingModalBottomSheet
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.RecurrenceAndDurationBadge
import com.darkxwn.payping.ui.components.formatDateTimeMillis
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.legibleCategoryAccentColor
import com.darkxwn.payping.ui.components.paymentTypeLabel
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.temporal.WeekFields
import java.util.Locale

private enum class HistoryDateRangePreset {
    ALL,
    LAST_7_DAYS,
    LAST_30_DAYS,
    LAST_YEAR,
    CUSTOM
}

private data class HistoryPaymentOption(
    val key: String,
    val title: String,
    val badgeIconKey: String?,
    val badgeText: String?,
    val badgeColorArgb: Long,
    val count: Int
)

private data class HistoryCategoryOption(
    val category: PaymentCategory,
    val count: Int
)

private fun PaymentHistory.paymentFilterKey(): String =
    reminderUid?.takeIf { it.isNotBlank() } ?: title.trim().lowercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    history: List<PaymentHistory>,
    language: AppLanguage,
    onEditItem: (id: Long, amountMinor: Long, paidAtEpochMillis: Long) -> Unit = { _, _, _ -> },
    onUndoItem: (Long) -> Unit = {},
    onDeleteItem: (Long) -> Unit,
    onDeleteItems: (Set<Long>) -> Unit = {},
    customCategories: List<PaymentCategory> = emptyList(),
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var showMultiDeleteConfirm by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<PaymentHistory?>(null) }
    var itemToEdit by remember { mutableStateOf<PaymentHistory?>(null) }
    var pendingConfirm by remember { mutableStateOf<PendingHistoryEdit?>(null) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var contextMenuItemId by remember { mutableStateOf<Long?>(null) }
    var dateRangePresetName by rememberSaveable { mutableStateOf(HistoryDateRangePreset.ALL.name) }
    var customStartEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var customEndEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedPaymentKey by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedPaymentTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategoryUid by rememberSaveable { mutableStateOf<String?>(null) }
    var showDateFilterSheet by remember { mutableStateOf(false) }
    var showCategoryFilterSheet by remember { mutableStateOf(false) }
    var showPaymentFilterSheet by remember { mutableStateOf(false) }

    val dateRangePreset = remember(dateRangePresetName) {
        HistoryDateRangePreset.entries.firstOrNull { it.name == dateRangePresetName } ?: HistoryDateRangePreset.ALL
    }
    val zone = remember { ZoneId.systemDefault() }
    val today = LocalDate.now(zone)
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val firstDayOfWeek = remember(langTag) {
        WeekFields.of(Locale.forLanguageTag(langTag)).firstDayOfWeek
    }

    val filteredHistory = remember(
        history,
        customCategories,
        langTag,
        dateRangePreset,
        customStartEpochDay,
        customEndEpochDay,
        selectedCategoryUid,
        selectedPaymentKey,
        today,
        zone
    ) {
        val rangeStart: LocalDate? = when (dateRangePreset) {
            HistoryDateRangePreset.ALL -> null
            HistoryDateRangePreset.LAST_7_DAYS -> today.minusDays(6)
            HistoryDateRangePreset.LAST_30_DAYS -> today.minusDays(29)
            HistoryDateRangePreset.LAST_YEAR -> today.minusYears(1).plusDays(1)
            HistoryDateRangePreset.CUSTOM -> customStartEpochDay?.let { LocalDate.ofEpochDay(it) }
        }
        val rangeEnd: LocalDate? = when (dateRangePreset) {
            HistoryDateRangePreset.CUSTOM -> customEndEpochDay?.let { LocalDate.ofEpochDay(it) }
            else -> null
        }

        history.filter { item ->
            val paidDate = Instant.ofEpochMilli(item.paidAtEpochMillis).atZone(zone).toLocalDate()
            val matchesStart = rangeStart == null || !paidDate.isBefore(rangeStart)
            val matchesEnd = rangeEnd == null || !paidDate.isAfter(rangeEnd)
            val resolvedCatUid = CategoryCatalog.resolve(item.categoryUid, customCategories, langTag).uid
            val matchesCategory = selectedCategoryUid == null || resolvedCatUid == selectedCategoryUid
            val matchesPayment = selectedPaymentKey == null || item.paymentFilterKey() == selectedPaymentKey
            matchesStart && matchesEnd && matchesCategory && matchesPayment
        }
    }

    val groupedSections = remember(filteredHistory, today, firstDayOfWeek, zone) {
        val buckets = filteredHistory.groupBy { item ->
            val paidDate = Instant.ofEpochMilli(item.paidAtEpochMillis).atZone(zone).toLocalDate()
            ReminderPlanner.classifyHistoryTimeBucket(
                paidDate = paidDate,
                today = today,
                firstDayOfWeek = firstDayOfWeek
            )
        }
        listOf(
            Triple(HistoryTimeBucket.THIS_WEEK, R.string.history_group_this_week, buckets[HistoryTimeBucket.THIS_WEEK].orEmpty()),
            Triple(HistoryTimeBucket.THIS_MONTH, R.string.history_group_this_month, buckets[HistoryTimeBucket.THIS_MONTH].orEmpty()),
            Triple(HistoryTimeBucket.OLDER, R.string.history_group_older, buckets[HistoryTimeBucket.OLDER].orEmpty())
        ).filter { it.third.isNotEmpty() }
    }

    val categoryOptions = remember(history, customCategories, langTag) {
        history.groupBy { CategoryCatalog.resolve(it.categoryUid, customCategories, langTag).uid }
            .map { (catUid, entries) ->
                val resolved = CategoryCatalog.resolve(catUid, customCategories, langTag)
                HistoryCategoryOption(
                    category = resolved,
                    count = entries.size
                )
            }
            .sortedWith(compareByDescending<HistoryCategoryOption> { it.count }.thenBy { it.category.name.lowercase() })
    }

    val selectedCategoryName = remember(selectedCategoryUid, customCategories, langTag) {
        selectedCategoryUid?.let { uid ->
            CategoryCatalog.resolve(uid, customCategories, langTag).name
        }
    }

    val paymentOptions = remember(history) {
        history.groupBy { it.paymentFilterKey() }
            .map { (key, entries) ->
                val latest = entries.first()
                HistoryPaymentOption(
                    key = key,
                    title = latest.title,
                    badgeIconKey = latest.badgeIconKey,
                    badgeText = latest.badgeText,
                    badgeColorArgb = latest.badgeColorArgb,
                    count = entries.size
                )
            }
            .sortedWith(compareByDescending<HistoryPaymentOption> { it.count }.thenBy { it.title.lowercase() })
    }

    val isSelectionMode = selectedIds.isNotEmpty()
    LaunchedEffect(filteredHistory) {
        if (selectedIds.isNotEmpty()) {
            val validIds = filteredHistory.mapTo(mutableSetOf()) { it.id }
            val filtered = selectedIds.intersect(validIds)
            if (filtered != selectedIds) {
                selectedIds = filtered
            }
        }
    }
    BackHandler(enabled = isSelectionMode) {
        selectedIds = emptySet()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (isSelectionMode) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { selectedIds = emptySet() }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_cancel)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.history_selected_count, selectedIds.size),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                val allIds = filteredHistory.mapTo(mutableSetOf()) { it.id }
                                selectedIds = if (selectedIds.size == allIds.size) {
                                    emptySet()
                                } else {
                                    allIds
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelectAll,
                                contentDescription = stringResource(R.string.history_action_select_all)
                            )
                        }
                        IconButton(onClick = { showMultiDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.nav_history),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        }
    ) { innerPadding ->
        if (history.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(bottom = bottomBarClearance)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.empty_history_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.empty_history_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 16.dp + bottomBarClearance
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "history_filters") {
                    val periodLabel = when (dateRangePreset) {
                        HistoryDateRangePreset.ALL -> stringResource(R.string.history_filter_period_all)
                        HistoryDateRangePreset.LAST_7_DAYS -> stringResource(R.string.history_filter_period_7d)
                        HistoryDateRangePreset.LAST_30_DAYS -> stringResource(R.string.history_filter_period_30d)
                        HistoryDateRangePreset.LAST_YEAR -> stringResource(R.string.history_filter_period_year)
                        HistoryDateRangePreset.CUSTOM -> {
                            val startText = customStartEpochDay?.let {
                                formatLocalDate(LocalDate.ofEpochDay(it), language)
                            } ?: "…"
                            val endText = customEndEpochDay?.let {
                                formatLocalDate(LocalDate.ofEpochDay(it), language)
                            } ?: "…"
                            "$startText – $endText"
                        }
                    }
                    val hasPeriodFilter = dateRangePreset != HistoryDateRangePreset.ALL
                    val hasCategoryFilter = selectedCategoryUid != null
                    val hasPaymentFilter = selectedPaymentKey != null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = hasPeriodFilter,
                            onClick = { showDateFilterSheet = true },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            },
                            label = {
                                Text(
                                    text = periodLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = {
                                if (hasPeriodFilter) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = stringResource(R.string.history_filter_clear)
                                            ) {
                                                dateRangePresetName = HistoryDateRangePreset.ALL.name
                                                customStartEpochDay = null
                                                customEndEpochDay = null
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.history_filter_clear),
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                                    )
                                }
                            }
                        )

                        FilterChip(
                            selected = hasCategoryFilter,
                            onClick = { showCategoryFilterSheet = true },
                            modifier = Modifier.widthIn(max = 220.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Category,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            },
                            label = {
                                Text(
                                    text = selectedCategoryName
                                        ?: stringResource(R.string.history_filter_category_all),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = {
                                if (hasCategoryFilter) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = stringResource(R.string.history_filter_clear)
                                            ) {
                                                selectedCategoryUid = null
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.history_filter_clear),
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                                    )
                                }
                            }
                        )

                        FilterChip(
                            selected = hasPaymentFilter,
                            onClick = { showPaymentFilterSheet = true },
                            modifier = Modifier.widthIn(max = 220.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            },
                            label = {
                                Text(
                                    text = selectedPaymentTitle
                                        ?: stringResource(R.string.history_filter_payment_all),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            trailingIcon = {
                                if (hasPaymentFilter) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .clickable(
                                                role = Role.Button,
                                                onClickLabel = stringResource(R.string.history_filter_clear)
                                            ) {
                                                selectedPaymentKey = null
                                                selectedPaymentTitle = null
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.history_filter_clear),
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize)
                                    )
                                }
                            }
                        )
                    }
                }

                if (groupedSections.isEmpty()) {
                    item(key = "filtered_empty") {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.history_filter_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(R.string.history_filter_empty_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = {
                                        dateRangePresetName = HistoryDateRangePreset.ALL.name
                                        customStartEpochDay = null
                                        customEndEpochDay = null
                                        selectedCategoryUid = null
                                        selectedPaymentKey = null
                                        selectedPaymentTitle = null
                                    }
                                ) {
                                    Text(stringResource(R.string.history_filter_reset))
                                }
                            }
                        }
                    }
                } else {
                    groupedSections.forEach { (bucket, labelRes, bucketItems) ->
                        item(key = "header_${bucket.name}") {
                            HistoryBucketHeader(
                                title = stringResource(labelRes),
                                count = bucketItems.size
                            )
                        }
                        items(bucketItems, key = { it.id }) { item ->
                            val toggleSelection = {
                                selectedIds = if (item.id in selectedIds) {
                                    selectedIds - item.id
                                } else {
                                    selectedIds + item.id
                                }
                            }
                            HistoryCard(
                                item = item,
                                customCategories = customCategories,
                                language = language,
                                isSelectionMode = isSelectionMode,
                                isSelected = item.id in selectedIds,
                                isMenuExpanded = contextMenuItemId == item.id,
                                onCardClick = {
                                    if (isSelectionMode) {
                                        toggleSelection()
                                    }
                                },
                                onCardLongClick = {
                                    if (isSelectionMode) {
                                        toggleSelection()
                                    } else {
                                        contextMenuItemId = item.id
                                    }
                                },
                                onDismissMenu = { contextMenuItemId = null },
                                onEditClick = {
                                    contextMenuItemId = null
                                    itemToEdit = item
                                },
                                onUndoClick = {
                                    contextMenuItemId = null
                                    onUndoItem(item.id)
                                },
                                onFindAllClick = {
                                    contextMenuItemId = null
                                    selectedPaymentKey = item.paymentFilterKey()
                                    selectedPaymentTitle = item.title
                                },
                                onSelectClick = {
                                    contextMenuItemId = null
                                    selectedIds = setOf(item.id)
                                },
                                onDeleteClick = {
                                    contextMenuItemId = null
                                    itemToDelete = item
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMultiDeleteConfirm && selectedIds.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showMultiDeleteConfirm = false },
            title = { Text(stringResource(R.string.dialog_delete_history_multi_title)) },
            text = {
                Text(stringResource(R.string.dialog_delete_history_multi_body, selectedIds.size))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toDelete = selectedIds
                        showMultiDeleteConfirm = false
                        selectedIds = emptySet()
                        onDeleteItems(toDelete)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showMultiDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    itemToDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text(stringResource(R.string.dialog_delete_history_item_title)) },
            text = { Text(stringResource(R.string.dialog_delete_history_item_body, pending.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteItem(pending.id)
                        itemToDelete = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    itemToEdit?.let { editing ->
        HistoryEditDialog(
            item = editing,
            language = language,
            onDismiss = { itemToEdit = null },
            onRequestConfirm = { newAmountMinor, newPaidAtMillis ->
                pendingConfirm = PendingHistoryEdit(
                    item = editing,
                    newAmountMinor = newAmountMinor,
                    newPaidAtEpochMillis = newPaidAtMillis
                )
            }
        )
    }

    pendingConfirm?.let { confirm ->
        val oldAmountText = MoneyFormat.formatMinorAmount(confirm.item.amountMinor, confirm.item.currencyCode)
        val newAmountText = MoneyFormat.formatMinorAmount(confirm.newAmountMinor, confirm.item.currencyCode)
        val oldPaidText = formatDateTimeMillis(confirm.item.paidAtEpochMillis, language)
        val newPaidText = formatDateTimeMillis(confirm.newPaidAtEpochMillis, language)
        val amountChanged = confirm.item.amountMinor != confirm.newAmountMinor
        val paidChanged = confirm.item.paidAtEpochMillis != confirm.newPaidAtEpochMillis

        PayPingModalBottomSheet(onDismissRequest = { pendingConfirm = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaymentBadgeAvatar(
                        title = confirm.item.title,
                        badgeIconKey = confirm.item.badgeIconKey,
                        badgeText = confirm.item.badgeText,
                        badgeColorArgb = confirm.item.badgeColorArgb,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.history_edit_confirm_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = confirm.item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HistoryConfirmDiffRow(
                            label = stringResource(R.string.history_edit_confirm_amount_label),
                            oldValue = oldAmountText,
                            newValue = newAmountText,
                            changed = amountChanged
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        HistoryConfirmDiffRow(
                            label = stringResource(R.string.history_edit_confirm_date_label),
                            oldValue = oldPaidText,
                            newValue = newPaidText,
                            changed = paidChanged
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.history_edit_schedule_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { pendingConfirm = null },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(stringResource(R.string.action_cancel))
                    }
                    Button(
                        onClick = {
                            onEditItem(
                                confirm.item.id,
                                confirm.newAmountMinor,
                                confirm.newPaidAtEpochMillis
                            )
                            pendingConfirm = null
                            itemToEdit = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_confirm),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showDateFilterSheet) {
        HistoryDateFilterSheet(
            currentPreset = dateRangePreset,
            initialStartEpochDay = customStartEpochDay,
            initialEndEpochDay = customEndEpochDay,
            language = language,
            today = today,
            onApply = { preset, startDay, endDay ->
                dateRangePresetName = preset.name
                customStartEpochDay = startDay
                customEndEpochDay = endDay
                showDateFilterSheet = false
            },
            onDismiss = { showDateFilterSheet = false }
        )
    }

    if (showCategoryFilterSheet) {
        HistoryCategoryFilterSheet(
            options = categoryOptions,
            selectedCategoryUid = selectedCategoryUid,
            onSelect = { uid ->
                selectedCategoryUid = uid
                showCategoryFilterSheet = false
            },
            onDismiss = { showCategoryFilterSheet = false }
        )
    }

    if (showPaymentFilterSheet) {
        HistoryPaymentFilterSheet(
            options = paymentOptions,
            selectedKey = selectedPaymentKey,
            onSelect = { key, title ->
                selectedPaymentKey = key
                selectedPaymentTitle = title
                showPaymentFilterSheet = false
            },
            onDismiss = { showPaymentFilterSheet = false }
        )
    }
}

@Composable
private fun HistoryBucketHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryDateFilterSheet(
    currentPreset: HistoryDateRangePreset,
    initialStartEpochDay: Long?,
    initialEndEpochDay: Long?,
    language: AppLanguage,
    today: LocalDate,
    onApply: (HistoryDateRangePreset, Long?, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedPreset by remember(currentPreset) { mutableStateOf(currentPreset) }
    var startEpochDay by remember(initialStartEpochDay) {
        mutableStateOf(initialStartEpochDay ?: today.minusDays(29).toEpochDay())
    }
    var endEpochDay by remember(initialEndEpochDay) {
        mutableStateOf(initialEndEpochDay ?: today.toEpochDay())
    }
    var pickingStartDate by remember { mutableStateOf<Boolean?>(null) }

    val presets = listOf(
        HistoryDateRangePreset.ALL to stringResource(R.string.history_filter_period_all_short),
        HistoryDateRangePreset.LAST_7_DAYS to stringResource(R.string.history_filter_period_7d),
        HistoryDateRangePreset.LAST_30_DAYS to stringResource(R.string.history_filter_period_30d),
        HistoryDateRangePreset.LAST_YEAR to stringResource(R.string.history_filter_period_year)
    )

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.history_filter_period_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (preset, label) ->
                        val selected = selectedPreset == preset
                        Surface(
                            onClick = {
                                selectedPreset = preset
                                onApply(preset, null, null)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.history_filter_period_custom),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { pickingStartDate = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = stringResource(R.string.history_filter_from_date),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatLocalDate(LocalDate.ofEpochDay(startEpochDay), language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            onClick = { pickingStartDate = false },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = stringResource(R.string.history_filter_to_date),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatLocalDate(LocalDate.ofEpochDay(endEpochDay), language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val normalizedStart = minOf(startEpochDay, endEpochDay)
                            val normalizedEnd = maxOf(startEpochDay, endEpochDay)
                            onApply(HistoryDateRangePreset.CUSTOM, normalizedStart, normalizedEnd)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.action_confirm),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    pickingStartDate?.let { isStart ->
        val initialDay = if (isStart) startEpochDay else endEpochDay
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(initialDay)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                            selectedPreset = HistoryDateRangePreset.CUSTOM
                            if (isStart) {
                                startEpochDay = picked
                            } else {
                                endEpochDay = picked
                            }
                        }
                        pickingStartDate = null
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingStartDate = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryPaymentFilterSheet(
    options: List<HistoryPaymentOption>,
    selectedKey: String?,
    onSelect: (key: String?, title: String?) -> Unit,
    onDismiss: () -> Unit
) {
    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.history_filter_payment_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                onClick = { onSelect(null, null) },
                shape = RoundedCornerShape(14.dp),
                color = if (selectedKey == null) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.history_filter_payment_option_all),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (selectedKey == null) FontWeight.SemiBold else FontWeight.Medium
                    )
                    if (selectedKey == null) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(options, key = { it.key }) { option ->
                    val isSelected = selectedKey == option.key
                    Surface(
                        onClick = { onSelect(option.key, option.title) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PaymentBadgeAvatar(
                                title = option.title,
                                badgeIconKey = option.badgeIconKey,
                                badgeText = option.badgeText,
                                badgeColorArgb = option.badgeColorArgb,
                                size = 34.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = option.count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryCategoryFilterSheet(
    options: List<HistoryCategoryOption>,
    selectedCategoryUid: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    PayPingModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.history_filter_category_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                onClick = { onSelect(null) },
                shape = RoundedCornerShape(14.dp),
                color = if (selectedCategoryUid == null) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.history_filter_category_option_all),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (selectedCategoryUid == null) FontWeight.SemiBold else FontWeight.Medium
                    )
                    if (selectedCategoryUid == null) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(options, key = { it.category.uid }) { option ->
                    val isSelected = selectedCategoryUid == option.category.uid
                    Surface(
                        onClick = { onSelect(option.category.uid) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryBadgeAvatar(
                                iconKey = option.category.iconKey,
                                colorArgb = option.category.colorArgb,
                                size = 34.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option.category.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = option.count.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun HistoryCard(
    item: PaymentHistory,
    customCategories: List<PaymentCategory>,
    language: AppLanguage,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    isMenuExpanded: Boolean,
    onCardClick: () -> Unit,
    onCardLongClick: () -> Unit,
    onDismissMenu: () -> Unit,
    onEditClick: () -> Unit,
    onUndoClick: () -> Unit,
    onFindAllClick: () -> Unit,
    onSelectClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val category = CategoryCatalog.resolve(item.categoryUid, customCategories, langTag)
    val categoryColor = legibleCategoryAccentColor(category.colorArgb)
    val cardShape = CardDefaults.shape

    Box(modifier = Modifier.fillMaxWidth()) {
        Card(
            shape = cardShape,
            border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .combinedClickable(
                    onClick = onCardClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCardLongClick()
                    }
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                PaymentBadgeAvatar(
                    title = item.title,
                    badgeIconKey = item.badgeIconKey,
                    badgeText = item.badgeText,
                    badgeColorArgb = item.badgeColorArgb,
                    size = 40.dp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = MoneyFormat.formatMinorAmount(item.amountMinor, item.currencyCode),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val typeBg = when (item.paymentType) {
                            PaymentType.TRIAL -> MaterialTheme.colorScheme.tertiaryContainer
                            PaymentType.AUTO_DEBIT -> MaterialTheme.colorScheme.secondaryContainer
                            PaymentType.INSTALLMENT -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                        val typeFg = when (item.paymentType) {
                            PaymentType.TRIAL -> MaterialTheme.colorScheme.onTertiaryContainer
                            PaymentType.AUTO_DEBIT -> MaterialTheme.colorScheme.onSecondaryContainer
                            PaymentType.INSTALLMENT -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = typeBg
                        ) {
                            Text(
                                text = paymentTypeLabel(item.paymentType),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = typeFg,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        val totalInstallments = item.installmentTotal
                        if (item.paymentType == PaymentType.INSTALLMENT && totalInstallments != null && totalInstallments >= 2) {
                            val paidInstallments = (item.installmentPaid ?: 0).coerceIn(0, totalInstallments)
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "$paidInstallments/$totalInstallments",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = Color(category.colorArgb).copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = categoryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (item.note.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CreditCard,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = item.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HistoryMetaBadge(
                            icon = Icons.Rounded.Event,
                            text = stringResource(
                                R.string.history_due_date,
                                formatLocalDate(item.dueDate, language)
                            )
                        )
                        RecurrenceAndDurationBadge(
                            recurrence = item.recurrence,
                            intervalCount = item.recurrenceIntervalCount,
                            intervalUnit = item.recurrenceIntervalUnit
                        )
                    }
                    HistoryMetaBadge(
                        icon = Icons.Rounded.CheckCircle,
                        text = stringResource(
                            R.string.history_paid_at,
                            formatDateTimeMillis(item.paidAtEpochMillis, language)
                        )
                    )
                }

                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onCardClick() }
                    )
                }
            }
        }
    }

        DropdownMenu(
            expanded = isMenuExpanded,
            onDismissRequest = onDismissMenu
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_action_undo)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Undo, contentDescription = null)
                },
                onClick = onUndoClick
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_edit_payment)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Edit, contentDescription = null)
                },
                onClick = onEditClick
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_action_find_all)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                onClick = onFindAllClick
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.history_action_select)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null)
                },
                onClick = onSelectClick
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                onClick = onDeleteClick
            )
        }
    }
}

@Composable
private fun HistoryConfirmDiffRow(
    label: String,
    oldValue: String,
    newValue: String,
    changed: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (changed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = oldValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = "→",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = newValue,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        } else {
            Text(
                text = newValue,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HistoryMetaBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class PendingHistoryEdit(
    val item: PaymentHistory,
    val newAmountMinor: Long,
    val newPaidAtEpochMillis: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryEditDialog(
    item: PaymentHistory,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onRequestConfirm: (newAmountMinor: Long, newPaidAtEpochMillis: Long) -> Unit
) {
    val zone = remember { ZoneId.systemDefault() }
    val initialZdt = remember(item.id, item.paidAtEpochMillis) {
        Instant.ofEpochMilli(item.paidAtEpochMillis).atZone(zone)
    }
    val initialNormalizedMillis = remember(initialZdt) {
        initialZdt.withSecond(0).withNano(0).toInstant().toEpochMilli()
    }

    var amountInput by remember(item.id) {
        mutableStateOf(MoneyFormat.minorToEditableInput(item.amountMinor, item.currencyCode))
    }
    var pickedDateEpochDay by remember(item.id) {
        mutableLongStateOf(initialZdt.toLocalDate().toEpochDay())
    }
    var pickedHour by remember(item.id) { mutableIntStateOf(initialZdt.hour) }
    var pickedMinute by remember(item.id) { mutableIntStateOf(initialZdt.minute) }

    var showAmountError by remember { mutableStateOf(false) }
    var showFutureError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val pickedDate = LocalDate.ofEpochDay(pickedDateEpochDay)
    val currencySymbol = remember(item.currencyCode) {
        CurrencyOption.symbolFor(item.currencyCode)
    }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PaymentBadgeAvatar(
                    title = item.title,
                    badgeIconKey = item.badgeIconKey,
                    badgeText = item.badgeText,
                    badgeColorArgb = item.badgeColorArgb,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.history_edit_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it
                    showAmountError = false
                },
                label = { Text(stringResource(R.string.field_amount_label)) },
                placeholder = { Text(stringResource(R.string.field_amount_placeholder)) },
                trailingIcon = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = currencySymbol,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                },
                isError = showAmountError,
                supportingText = if (showAmountError) {
                    { Text(stringResource(R.string.error_amount_invalid)) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1.35f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Event,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.history_actual_date_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatLocalDate(pickedDate, language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { showTimePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(0.95f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.history_actual_time_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = MoneyFormat.formatTime(pickedHour, pickedMinute),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (showFutureError) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.history_edit_future_error),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.history_edit_schedule_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val parsedMinor = MoneyFormat.parseAmountToMinor(
                            raw = amountInput,
                            currencyCode = item.currencyCode,
                            allowZero = false
                        )
                        val candidateMillis = ZonedDateTime.of(
                            pickedDate,
                            LocalTime.of(pickedHour, pickedMinute),
                            zone
                        ).toInstant().toEpochMilli()
                        val isFuture = candidateMillis > System.currentTimeMillis()

                        showAmountError = parsedMinor == null
                        showFutureError = isFuture

                        if (parsedMinor != null && !isFuture) {
                            if (parsedMinor == item.amountMinor && candidateMillis == initialNormalizedMillis) {
                                onDismiss()
                            } else {
                                onRequestConfirm(parsedMinor, candidateMillis)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = pickedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Instant.ofEpochMilli(utcTimeMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                    return !date.isAfter(LocalDate.now())
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            pickedDateEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                            showFutureError = false
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = pickedHour,
            initialMinute = pickedMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.dialog_select_time_title)) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickedHour = timePickerState.hour
                        pickedMinute = timePickerState.minute
                        showFutureError = false
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
