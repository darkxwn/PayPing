package com.darkxwn.payping.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentTemplateCatalog
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.SubscriptionForm
import com.darkxwn.payping.ui.MainUiState
import com.darkxwn.payping.ui.components.ConfirmDonePaymentDialog
import com.darkxwn.payping.ui.components.ConfirmSimpleDoneSheet
import com.darkxwn.payping.ui.components.PayPingModalBottomSheet
import com.darkxwn.payping.ui.components.PayPingSegmentedControl
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.RecurrenceAndDurationBadge
import com.darkxwn.payping.ui.components.SnoozePaymentSheet
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.legibleCategoryAccentColor
import com.darkxwn.payping.ui.components.paymentTypeLabel
import com.darkxwn.payping.ui.components.remindDayChipLabel
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import kotlinx.coroutines.delay
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    uiState: MainUiState,
    onAddClick: () -> Unit,
    onAddTemplateClick: (String) -> Unit = {},
    onEditClick: (Long) -> Unit,
    onMarkDoneClick: (Long, Long?, Int?, PeriodUnit?) -> Unit,
    onSnoozeClick: (Long, LocalDate) -> Unit = { _, _ -> },
    onUnarchiveClick: (Long) -> Unit = {},
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var variableDoneReminder by remember { mutableStateOf<PaymentReminder?>(null) }
    var simpleDoneReminder by remember { mutableStateOf<PaymentReminder?>(null) }
    var snoozeReminder by remember { mutableStateOf<PaymentReminder?>(null) }
    var confirmingDoneId by remember { mutableStateOf<Long?>(null) }
    var isCreateMenuExpanded by remember { mutableStateOf(false) }
    var showTemplatePickerSheet by remember { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }

    LaunchedEffect(confirmingDoneId) {
        if (confirmingDoneId != null) {
            delay(2_500L)
            confirmingDoneId = null
        }
    }

    fun handleDoneTap(reminder: PaymentReminder) {
        if (confirmingDoneId == reminder.id) {
            confirmingDoneId = null
            if (reminder.isVariableAmount || reminder.recurrence == RecurrenceType.PERIOD) {
                variableDoneReminder = reminder
            } else {
                onMarkDoneClick(reminder.id, null, null, null)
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
                        text = stringResource(R.string.nav_reminders),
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
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                label = "createFabRotation"
            )
            val manualProgress by animateFloatAsState(
                targetValue = if (isCreateMenuExpanded) 1f else 0f,
                animationSpec = if (isCreateMenuExpanded) {
                    tween(durationMillis = 340, easing = FastOutSlowInEasing)
                } else {
                    tween(durationMillis = 220, easing = FastOutLinearInEasing)
                },
                label = "fabManualProgress"
            )
            val templateProgress by animateFloatAsState(
                targetValue = if (isCreateMenuExpanded) 1f else 0f,
                animationSpec = if (isCreateMenuExpanded) {
                    tween(durationMillis = 360, delayMillis = 45, easing = FastOutSlowInEasing)
                } else {
                    tween(durationMillis = 210, easing = FastOutLinearInEasing)
                },
                label = "fabTemplateProgress"
            )
            val density = LocalDensity.current

            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier.padding(bottom = bottomBarClearance)
            ) {
                if (templateProgress > 0.01f) {
                    FabSpeedDialCapsule(
                        label = stringResource(R.string.create_from_template_title),
                        icon = Icons.AutoMirrored.Rounded.ListAlt,
                        progress = templateProgress,
                        targetOffsetY = (-126).dp,
                        density = density,
                        enabled = isCreateMenuExpanded,
                        onClick = {
                            isCreateMenuExpanded = false
                            showTemplatePickerSheet = true
                        }
                    )
                }
                if (manualProgress > 0.01f) {
                    FabSpeedDialCapsule(
                        label = stringResource(R.string.create_manual_title),
                        icon = Icons.Rounded.Edit,
                        progress = manualProgress,
                        targetOffsetY = (-68).dp,
                        density = density,
                        enabled = isCreateMenuExpanded,
                        onClick = {
                            isCreateMenuExpanded = false
                            onAddClick()
                        }
                    )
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
            if (uiState.archivedReminders.isNotEmpty() || showArchived) {
                item(key = "archive_toggle") {
                    val archiveTabs = listOf(
                        false to "${stringResource(R.string.reminders_tab_active)} (${uiState.reminders.size})",
                        true to "${stringResource(R.string.reminders_tab_archive)} (${uiState.archivedReminders.size})"
                    )
                    PayPingSegmentedControl(
                        options = archiveTabs,
                        selected = showArchived,
                        onSelect = { targetArchived ->
                            if (targetArchived) {
                                confirmingDoneId = null
                                isCreateMenuExpanded = false
                            }
                            showArchived = targetArchived
                        }
                    )
                }
            }

            if (showArchived) {
                if (uiState.archivedReminders.isEmpty()) {
                    item(key = "empty_archive_state") {
                        EmptyArchiveState()
                    }
                } else {
                    items(uiState.archivedReminders, key = { "archived_${it.id}" }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            customCategories = uiState.customCategories,
                            language = uiState.settings.language,
                            isOverdue = false,
                            isToday = false,
                            isConfirmingDone = false,
                            onCardClick = { onEditClick(reminder.id) },
                            onDoneClick = {},
                            onUnarchiveClick = { onUnarchiveClick(reminder.id) }
                        )
                    }
                }
            } else if (grouped.isEmpty) {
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
                            onDoneClick = { handleDoneTap(reminder) },
                            onSnoozeClick = {
                                confirmingDoneId = null
                                snoozeReminder = reminder
                            }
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
                            onDoneClick = { handleDoneTap(reminder) },
                            onSnoozeClick = {
                                confirmingDoneId = null
                                snoozeReminder = reminder
                            }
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
                            onDoneClick = { handleDoneTap(reminder) },
                            onSnoozeClick = {
                                confirmingDoneId = null
                                snoozeReminder = reminder
                            }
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
                            onDoneClick = { handleDoneTap(reminder) },
                            onSnoozeClick = {
                                confirmingDoneId = null
                                isCreateMenuExpanded = false
                                snoozeReminder = reminder
                            }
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
        ConfirmDonePaymentDialog(
            reminder = pending,
            onDismiss = { variableDoneReminder = null },
            onConfirm = { actualMinor, periodCount, periodUnit ->
                variableDoneReminder = null
                onMarkDoneClick(pending.id, actualMinor, periodCount, periodUnit)
            }
        )
    }

    simpleDoneReminder?.let { pending ->
        ConfirmSimpleDoneSheet(
            reminder = pending,
            language = uiState.settings.language,
            onDismiss = { simpleDoneReminder = null },
            onConfirm = {
                simpleDoneReminder = null
                onMarkDoneClick(pending.id, null, null, null)
            }
        )
    }

    snoozeReminder?.let { pending ->
        SnoozePaymentSheet(
            reminder = pending,
            language = uiState.settings.language,
            onSnoozeToDate = { targetDate ->
                snoozeReminder = null
                onSnoozeClick(pending.id, targetDate)
            },
            onDismiss = { snoozeReminder = null }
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
    onDoneClick: () -> Unit,
    onSnoozeClick: (() -> Unit)? = null,
    onUnarchiveClick: (() -> Unit)? = null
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

                        if (reminder.subscriptionForm == SubscriptionForm.FAMILY) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.subscription_form_family_badge,
                                        reminder.familyMemberCount.coerceIn(2, 20)
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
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
                            RecurrenceAndDurationBadge(
                                recurrence = reminder.recurrence,
                                intervalCount = reminder.recurrenceIntervalCount,
                                intervalUnit = reminder.recurrenceIntervalUnit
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

                if (onUnarchiveClick != null) {
                    FilledTonalButton(
                        onClick = onUnarchiveClick,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Unarchive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_unarchive),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                } else {
                    val leftBg by animateColorAsState(
                        targetValue = if (isConfirmingDone) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        },
                        animationSpec = tween(durationMillis = 180),
                        label = "splitDoneLeftBg"
                    )
                    val leftFg by animateColorAsState(
                        targetValue = if (isConfirmingDone) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        animationSpec = tween(durationMillis = 180),
                        label = "splitDoneLeftFg"
                    )
                    val expandProgress by animateFloatAsState(
                        targetValue = if (isConfirmingDone) 1f else 0f,
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                        label = "splitDoneExpand"
                    )
                    val hasSnooze = onSnoozeClick != null
                    val totalWidth = if (hasSnooze) 89.dp else 44.dp
                    val expandedWidth = if (hasSnooze) lerp(44.dp, totalWidth, expandProgress) else totalWidth

                    val endCorner = lerp(0.dp, 100.dp, expandProgress)
                    val leftShape = RoundedCornerShape(
                        topStart = 100.dp,
                        bottomStart = 100.dp,
                        topEnd = endCorner,
                        bottomEnd = endCorner
                    )

                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isConfirmingDone) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .width(totalWidth)
                                .height(38.dp)
                        ) {
                            if (hasSnooze) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .width(1.dp)
                                        .height(38.dp)
                                        .background(
                                            MaterialTheme.colorScheme.outlineVariant.copy(
                                                alpha = 0.55f * (1f - expandProgress)
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .width(44.dp)
                                        .height(38.dp)
                                        .clickable(enabled = !isConfirmingDone, onClick = onSnoozeClick!!),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = stringResource(R.string.action_snooze),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = (1f - expandProgress * 1.4f).coerceIn(0f, 1f)
                                        ),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .width(expandedWidth)
                                    .height(38.dp)
                                    .clip(leftShape)
                                    .background(leftBg)
                                    .clickable(onClick = onDoneClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isConfirmingDone) Icons.Rounded.DoneAll else Icons.Rounded.Check,
                                    contentDescription = stringResource(
                                        if (isConfirmingDone) R.string.action_confirm_done else R.string.action_mark_done
                                    ),
                                    tint = leftFg,
                                    modifier = Modifier.size(19.dp)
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
private fun EmptyArchiveState() {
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
                imageVector = Icons.Rounded.Archive,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.reminders_archive_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.reminders_archive_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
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
private fun FabSpeedDialCapsule(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    progress: Float,
    targetOffsetY: Dp,
    density: androidx.compose.ui.unit.Density,
    enabled: Boolean,
    onClick: () -> Unit
) {
    // Phase 1: capsule shoots upward from behind the '+' FAB.
    val flyT = (progress / 0.52f).coerceIn(0f, 1f)
    // Phase 2: circular icon capsule unfolds horizontally into the full labeled button.
    val unfoldT = ((progress - 0.36f) / 0.64f).coerceIn(0f, 1f)
    val labelAlpha = ((progress - 0.48f) / 0.52f).coerceIn(0f, 1f)
    val baseCapsuleSize = 48.dp
    val shiftYPx = with(density) { (targetOffsetY * flyT).toPx() }
    val scale = 0.45f + 0.55f * flyT

    var fullWidthPx by remember { mutableStateOf(0) }
    val fullWidthDp = with(density) { fullWidthPx.toDp() }.coerceAtLeast(baseCapsuleSize)
    val animatedWidthDp = lerp(baseCapsuleSize, fullWidthDp, unfoldT)

    // Hidden measurement pass once so horizontal unfolding uses the exact final button width.
    if (fullWidthPx == 0) {
        Box(
            modifier = Modifier
                .alpha(0f)
                .onSizeChanged { fullWidthPx = it.width }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .height(baseCapsuleSize)
                    .padding(horizontal = 16.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(100.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shadowElevation = (6.dp * flyT),
        modifier = Modifier
            .graphicsLayer {
                translationY = shiftYPx
                scaleX = scale
                scaleY = scale
                alpha = (progress * 1.9f).coerceIn(0f, 1f)
            }
            .height(baseCapsuleSize)
            .width(if (fullWidthPx > 0) animatedWidthDp else baseCapsuleSize)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (unfoldT < 0.15f) Arrangement.Center else Arrangement.Start,
            modifier = Modifier
                .height(baseCapsuleSize)
                .padding(horizontal = lerp(13.dp, 16.dp, unfoldT))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(22.dp)
            )
            if (unfoldT > 0.05f) {
                Spacer(modifier = Modifier.width(10.dp * unfoldT))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.alpha(labelAlpha)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplatePickerSheet(
    language: AppLanguage,
    onSelectTemplate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val templates = remember(context) { PaymentTemplateCatalog.loadFromResources(context) }
    var search by remember { mutableStateOf("") }
    val filtered = remember(templates, search) {
        templates.filter { it.matchesQuery(search) }
    }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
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
