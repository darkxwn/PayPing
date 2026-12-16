package com.darkxwn.payping.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.CurrencyTotal
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.logic.ReminderSummary
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.CurrencyOption
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentTemplateCatalog
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.update.AppReleaseInfo
import com.darkxwn.payping.ui.MainUiState
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.legibleCategoryAccentColor
import com.darkxwn.payping.ui.components.paymentTypeLabel
import com.darkxwn.payping.ui.components.recurrenceDisplayLabel
import com.darkxwn.payping.ui.components.remindDayChipLabel
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    uiState: MainUiState,
    hasNotificationPermission: Boolean,
    availableUpdate: AppReleaseInfo? = null,
    onRequestNotificationPermission: () -> Unit,
    onOpenUpdateClick: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    onAddClick: () -> Unit,
    onAddTemplateClick: (String) -> Unit = {},
    onEditClick: (Long) -> Unit,
    onMarkDoneClick: (Long, Long?) -> Unit,
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var variableDoneReminder by remember { mutableStateOf<PaymentReminder?>(null) }
    var confirmingDoneId by remember { mutableStateOf<Long?>(null) }
    var isCreateMenuExpanded by remember { mutableStateOf(false) }
    var showTemplatePickerSheet by remember { mutableStateOf(false) }

    LaunchedEffect(confirmingDoneId) {
        if (confirmingDoneId != null) {
            delay(2_500L)
            confirmingDoneId = null
        }
    }

    fun handleDoneTap(reminder: PaymentReminder) {
        if (confirmingDoneId == reminder.id) {
            confirmingDoneId = null
            if (reminder.isVariableAmount) {
                variableDoneReminder = reminder
            } else {
                onMarkDoneClick(reminder.id, null)
            }
        } else {
            confirmingDoneId = reminder.id
        }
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
        },
        floatingActionButton = {
            val fabRotation by animateFloatAsState(
                targetValue = if (isCreateMenuExpanded) 45f else 0f,
                label = "createFabRotation"
            )
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = bottomBarClearance)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedVisibility(
                        visible = isCreateMenuExpanded,
                        enter = expandHorizontally(
                            expandFrom = Alignment.End,
                            animationSpec = tween(durationMillis = 220, delayMillis = 40)
                        ) + fadeIn(animationSpec = tween(durationMillis = 180, delayMillis = 40)),
                        exit = shrinkHorizontally(
                            shrinkTowards = Alignment.End,
                            animationSpec = tween(durationMillis = 160)
                        ) + fadeOut(animationSpec = tween(durationMillis = 140))
                    ) {
                        FabSpeedDialItem(
                            label = stringResource(R.string.create_from_template_title),
                            icon = Icons.AutoMirrored.Rounded.ListAlt,
                            onClick = {
                                isCreateMenuExpanded = false
                                showTemplatePickerSheet = true
                            }
                        )
                    }
                    AnimatedVisibility(
                        visible = isCreateMenuExpanded,
                        enter = expandHorizontally(
                            expandFrom = Alignment.End,
                            animationSpec = tween(durationMillis = 200)
                        ) + fadeIn(animationSpec = tween(durationMillis = 160)),
                        exit = shrinkHorizontally(
                            shrinkTowards = Alignment.End,
                            animationSpec = tween(durationMillis = 160)
                        ) + fadeOut(animationSpec = tween(durationMillis = 140))
                    ) {
                        FabSpeedDialItem(
                            label = stringResource(R.string.create_manual_title),
                            icon = Icons.Rounded.Edit,
                            onClick = {
                                isCreateMenuExpanded = false
                                onAddClick()
                            }
                        )
                    }
                }

                FloatingActionButton(
                    onClick = { isCreateMenuExpanded = !isCreateMenuExpanded },
                    containerColor = if (isCreateMenuExpanded) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    contentColor = if (isCreateMenuExpanded) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(
                            if (isCreateMenuExpanded) R.string.action_cancel
                            else R.string.action_add_reminder
                        ),
                        modifier = Modifier.rotate(fabRotation)
                    )
                }
            }
        }
    ) { innerPadding ->
        val grouped = uiState.groupedReminders
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 96.dp + bottomBarClearance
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

            if (grouped.isEmpty) {
                item(key = "empty_state") {
                    EmptyRemindersState(onAddClick = { isCreateMenuExpanded = true })
                }
            } else {
                if (grouped.overdue.isNotEmpty()) {
                    item(key = "header_overdue") {
                        BucketSectionHeader(
                            title = stringResource(R.string.bucket_overdue),
                            count = grouped.overdue.size,
                            accentColor = MaterialTheme.colorScheme.error
                        )
                    }
                    items(grouped.overdue, key = { "overdue_${it.id}" }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            customCategories = uiState.customCategories,
                            language = uiState.settings.language,
                            isOverdue = true,
                            isToday = false,
                            isConfirmingDone = confirmingDoneId == reminder.id,
                            onCardClick = {
                                confirmingDoneId = null
                                onEditClick(reminder.id)
                            },
                            onDoneClick = { handleDoneTap(reminder) }
                        )
                    }
                }

                if (grouped.today.isNotEmpty()) {
                    item(key = "header_today") {
                        BucketSectionHeader(
                            title = stringResource(R.string.bucket_today),
                            count = grouped.today.size,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(grouped.today, key = { "today_${it.id}" }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            customCategories = uiState.customCategories,
                            language = uiState.settings.language,
                            isOverdue = false,
                            isToday = true,
                            isConfirmingDone = confirmingDoneId == reminder.id,
                            onCardClick = {
                                confirmingDoneId = null
                                onEditClick(reminder.id)
                            },
                            onDoneClick = { handleDoneTap(reminder) }
                        )
                    }
                }

                if (grouped.upcoming.isNotEmpty()) {
                    item(key = "header_upcoming") {
                        BucketSectionHeader(
                            title = stringResource(R.string.bucket_upcoming),
                            count = grouped.upcoming.size,
                            accentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(grouped.upcoming, key = { "upcoming_${it.id}" }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            customCategories = uiState.customCategories,
                            language = uiState.settings.language,
                            isOverdue = false,
                            isToday = false,
                            isConfirmingDone = confirmingDoneId == reminder.id,
                            onCardClick = {
                                confirmingDoneId = null
                                onEditClick(reminder.id)
                            },
                            onDoneClick = { handleDoneTap(reminder) }
                        )
                    }
                }

                if (grouped.later.isNotEmpty()) {
                    item(key = "header_later") {
                        BucketSectionHeader(
                            title = stringResource(R.string.bucket_later),
                            count = grouped.later.size,
                            accentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(grouped.later, key = { "later_${it.id}" }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            customCategories = uiState.customCategories,
                            language = uiState.settings.language,
                            isOverdue = false,
                            isToday = false,
                            isConfirmingDone = confirmingDoneId == reminder.id,
                            onCardClick = {
                                confirmingDoneId = null
                                isCreateMenuExpanded = false
                                onEditClick(reminder.id)
                            },
                            onDoneClick = { handleDoneTap(reminder) }
                        )
                    }
                }
            }
        }

            AnimatedVisibility(
                visible = isCreateMenuExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isCreateMenuExpanded = false
                        }
                )
            }
        }
    }

    variableDoneReminder?.let { pending ->
        VariableAmountDoneDialog(
            reminder = pending,
            onDismiss = { variableDoneReminder = null },
            onConfirmAmount = { actualMinor ->
                variableDoneReminder = null
                onMarkDoneClick(pending.id, actualMinor)
            }
        )
    }

    if (showTemplatePickerSheet) {
        TemplatePickerSheet(
            language = uiState.settings.language,
            onSelectTemplate = { templateId ->
                showTemplatePickerSheet = false
                onAddTemplateClick(templateId)
            },
            onDismiss = { showTemplatePickerSheet = false }
        )
    }
}

@Composable
private fun NotificationPermissionBanner(
    onAllowClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.banner_notifications_disabled_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = stringResource(R.string.banner_notifications_disabled_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            TextButton(onClick = onAllowClick) {
                Text(
                    text = stringResource(R.string.action_allow),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun UpdateAvailableBanner(
    release: AppReleaseInfo,
    onOpenClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    Card(
        onClick = onOpenClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.update_banner_title, release.tagName),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (release.isPreRelease) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.update_prerelease_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.update_banner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
            TextButton(onClick = onOpenClick) {
                Text(
                    text = stringResource(R.string.update_banner_action),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(
                onClick = onDismissClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_cancel),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SummaryOverviewCards(
    summary: ReminderSummary,
    defaultCurrencyCode: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummarySplitCard(
                label = stringResource(R.string.summary_next_7_days),
                totals = summary.next7DaysTotals,
                defaultCurrencyCode = defaultCurrencyCode,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            SummarySplitCard(
                label = stringResource(R.string.summary_end_of_month),
                totals = summary.endOfMonthTotals,
                defaultCurrencyCode = defaultCurrencyCode,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        if (summary.overdueCount > 0) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
                )
            ) {
                Text(
                    text = stringResource(R.string.summary_includes_overdue, summary.overdueCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun SummarySplitCard(
    label: String,
    totals: List<CurrencyTotal>,
    defaultCurrencyCode: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        SummaryColumn(
            label = label,
            totals = totals,
            defaultCurrencyCode = defaultCurrencyCode,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        )
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    totals: List<CurrencyTotal>,
    defaultCurrencyCode: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (totals.isEmpty()) {
            Text(
                text = MoneyFormat.formatMinorAmount(0L, defaultCurrencyCode),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            totals.forEachIndexed { index, item ->
                Text(
                    text = MoneyFormat.formatMinorAmount(item.totalMinor, item.currencyCode),
                    style = if (index == 0) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun BucketSectionHeader(
    title: String,
    count: Int,
    accentColor: Color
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
            color = accentColor
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = accentColor
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderCard(
    reminder: PaymentReminder,
    customCategories: List<PaymentCategory>,
    language: AppLanguage,
    isOverdue: Boolean,
    isToday: Boolean,
    isConfirmingDone: Boolean,
    onCardClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    val containerColor = when {
        isOverdue -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        isToday -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val cardBorderColor by animateColorAsState(
        targetValue = if (isConfirmingDone) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "doneConfirmBorder"
    )
    val doneContainerColor by animateColorAsState(
        targetValue = if (isConfirmingDone) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        },
        label = "doneBtnContainer"
    )
    val doneContentColor by animateColorAsState(
        targetValue = if (isConfirmingDone) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "doneBtnContent"
    )
    val langTag = androidx.compose.runtime.remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val category = CategoryCatalog.resolve(reminder.categoryUid, customCategories, langTag)
    val categoryColor = legibleCategoryAccentColor(category.colorArgb)

    Card(
        onClick = onCardClick,
        border = if (isConfirmingDone) BorderStroke(1.5.dp, cardBorderColor) else null,
        colors = CardDefaults.cardColors(containerColor = containerColor)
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
                    title = reminder.title,
                    badgeIconKey = reminder.badgeIconKey,
                    badgeText = reminder.badgeText,
                    badgeColorArgb = reminder.badgeColorArgb,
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
                            text = reminder.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        val amountText = when {
                            reminder.isVariableAmount && reminder.amountMinor == 0L ->
                                stringResource(R.string.amount_variable_tbd)
                            reminder.isVariableAmount ->
                                "≈ ${MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)}"
                            else ->
                                MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)
                        }
                        Text(
                            text = amountText,
                            style = if (reminder.isVariableAmount && reminder.amountMinor == 0L) {
                                MaterialTheme.typography.labelLarge
                            } else {
                                MaterialTheme.typography.titleMedium
                            },
                            fontWeight = FontWeight.Bold,
                            color = if (isOverdue) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val typeBg = when (reminder.paymentType) {
                            PaymentType.TRIAL -> MaterialTheme.colorScheme.tertiaryContainer
                            PaymentType.AUTO_DEBIT -> MaterialTheme.colorScheme.secondaryContainer
                            PaymentType.INSTALLMENT -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                        val typeFg = when (reminder.paymentType) {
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
                                text = paymentTypeLabel(reminder.paymentType),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = typeFg,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        val totalInstallments = reminder.installmentTotal
                        if (reminder.paymentType == PaymentType.INSTALLMENT && totalInstallments != null && totalInstallments >= 2) {
                            val paidInstallments = (reminder.installmentPaid ?: 0).coerceIn(0, totalInstallments)
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "$paidInstallments/$totalInstallments",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false,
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

                    if (reminder.note.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CreditCard,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = reminder.note,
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
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MetaBadge(
                            icon = Icons.Rounded.Event,
                            text = formatLocalDate(reminder.dueDate, language),
                            tint = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        MetaBadge(
                            icon = Icons.Rounded.Schedule,
                            text = MoneyFormat.formatTime(reminder.notifyHour, reminder.notifyMinute),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (reminder.recurrence != RecurrenceType.ONCE) {
                            MetaBadge(
                                icon = Icons.Rounded.EventRepeat,
                                text = recurrenceDisplayLabel(
                                    recurrence = reminder.recurrence,
                                    intervalCount = reminder.recurrenceIntervalCount,
                                    intervalUnit = reminder.recurrenceIntervalUnit
                                ),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        reminder.remindDaysBefore.forEach { daysBefore ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = remindDayChipLabel(daysBefore),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                FilledTonalButton(
                    onClick = onDoneClick,
                    modifier = Modifier.animateContentSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = doneContainerColor,
                        contentColor = doneContentColor
                    )
                ) {
                    Icon(
                        imageVector = if (isConfirmingDone) Icons.Rounded.DoneAll else Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (isConfirmingDone) R.string.action_confirm_done else R.string.action_mark_done
                        ),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = tint
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = tint
        )
    }
}

@Composable
private fun EmptyRemindersState(onAddClick: () -> Unit) {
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Payments,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.empty_reminders_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.empty_reminders_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onAddClick) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.action_add_reminder))
            }
        }
    }
}

@Composable
private fun VariableAmountDoneDialog(
    reminder: PaymentReminder,
    onDismiss: () -> Unit,
    onConfirmAmount: (Long) -> Unit
) {
    var amountInput by remember(reminder.id) {
        mutableStateOf(MoneyFormat.minorToEditableInput(reminder.amountMinor, reminder.currencyCode))
    }
    var showError by remember { mutableStateOf(false) }
    val currencySymbol = CurrencyOption.symbolFor(reminder.currencyCode)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_variable_amount_title),
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = {
                        amountInput = it
                        if (showError) showError = false
                    },
                    label = { Text(stringResource(R.string.field_amount_label)) },
                    placeholder = { Text(stringResource(R.string.field_amount_placeholder)) },
                    trailingIcon = {
                        Text(
                            text = currencySymbol,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.error_amount_invalid)) }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = MoneyFormat.parseAmountToMinor(
                        raw = amountInput,
                        currencyCode = reminder.currencyCode,
                        allowZero = false
                    )
                    if (parsed != null) {
                        onConfirmAmount(parsed)
                    } else {
                        showError = true
                    }
                }
            ) {
                Text(stringResource(R.string.action_mark_done))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun FabSpeedDialItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        text = {
            Text(
                text = label,
                fontWeight = FontWeight.SemiBold
            )
        },
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplatePickerSheet(
    language: AppLanguage,
    onSelectTemplate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val templates = remember(context) { PaymentTemplateCatalog.loadFromResources(context) }
    var search by remember { mutableStateOf("") }
    val filtered = remember(templates, search) {
        templates.filter { it.matchesQuery(search) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.template_picker_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(stringResource(R.string.template_search_placeholder)) },
                leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (search.isNotEmpty()) {
                    {
                        IconButton(onClick = { search = "" }) {
                            Icon(imageVector = Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (filtered.isEmpty()) {
                Text(
                    text = stringResource(R.string.template_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { template ->
                        val title = template.localizedTitle(langTag)
                        val subtitle = template.localizedSubtitle(langTag)
                        val amountText = when {
                            template.isVariableAmount && template.amountMinor == 0L ->
                                stringResource(R.string.amount_variable_tbd)
                            template.amountMinor > 0L ->
                                MoneyFormat.formatMinorAmount(template.amountMinor, template.currencyCode)
                            else -> null
                        }
                        Surface(
                            onClick = { onSelectTemplate(template.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PaymentBadgeAvatar(
                                    title = title,
                                    badgeIconKey = template.badgeIconKey,
                                    badgeText = null,
                                    badgeColorArgb = template.badgeColorArgb,
                                    size = 40.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (subtitle.isNotBlank()) {
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (amountText != null) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = amountText,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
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
