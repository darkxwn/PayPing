package com.darkxwn.payping.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.FamilyShareCodec
import com.darkxwn.payping.domain.model.FamilySplitMode
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.ServiceLinkUtils
import com.darkxwn.payping.domain.model.SubscriptionForm
import com.darkxwn.payping.ui.components.CategoryBadgeAvatar
import com.darkxwn.payping.ui.components.CircularGlassIconButton
import com.darkxwn.payping.ui.components.ConfirmDonePaymentDialog
import com.darkxwn.payping.ui.components.PayPingSubmenuScreen
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.SnoozePaymentSheet
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.legibleCategoryAccentColor
import com.darkxwn.payping.ui.components.paymentTypeLabel
import com.darkxwn.payping.ui.components.periodDurationLabel
import com.darkxwn.payping.ui.components.recurrenceLabel
import com.darkxwn.payping.ui.components.remindDayChipLabel
import com.darkxwn.payping.ui.components.resolveInstalledAppLabel
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import com.darkxwn.payping.ui.components.subscriptionFormLabel
import kotlin.math.roundToLong
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderDetailScreen(
    reminderId: Long,
    liveReminder: PaymentReminder?,
    customCategories: List<PaymentCategory>,
    language: AppLanguage,
    liquidGlassLevel: LiquidGlassLevel,
    loadReminder: suspend (Long) -> PaymentReminder?,
    onEditClick: (Long) -> Unit,
    onCreateCopyClick: (Long) -> Unit = {},
    onToggleArchiveClick: (Long, Boolean) -> Unit = { _, _ -> },
    onDeleteClick: (Long) -> Unit = {},
    onMarkDoneClick: (Long, Long?, Int?, PeriodUnit?) -> Unit,
    onSnoozeClick: (Long, LocalDate) -> Unit = { _, _ -> },
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var loadedFallback by remember(reminderId) { mutableStateOf<PaymentReminder?>(null) }
    var isLoading by remember(reminderId) { mutableStateOf(liveReminder == null) }
    var showVariableDoneDialog by remember { mutableStateOf(false) }
    var showSnoozeSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isConfirmingDone by remember { mutableStateOf(false) }

    LaunchedEffect(isConfirmingDone) {
        if (isConfirmingDone) {
            delay(2_500L)
            isConfirmingDone = false
        }
    }

    LaunchedEffect(reminderId, liveReminder) {
        if (liveReminder == null) {
            loadedFallback = loadReminder(reminderId)
        } else {
            loadedFallback = liveReminder
        }
        isLoading = false
    }

    val reminder = liveReminder ?: loadedFallback
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }

    PayPingSubmenuScreen(
        title = stringResource(R.string.detail_screen_title),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        actions = {
            if (reminder != null) {
                var menuExpanded by remember { mutableStateOf(false) }
                Spacer(modifier = Modifier.width(8.dp))
                CircularGlassIconButton(
                    icon = Icons.Rounded.Edit,
                    liquidGlassLevel = liquidGlassLevel,
                    onClick = { onEditClick(reminder.id) },
                    contentDescription = stringResource(R.string.action_edit_payment)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box {
                    CircularGlassIconButton(
                        icon = Icons.Rounded.MoreVert,
                        liquidGlassLevel = liquidGlassLevel,
                        onClick = { menuExpanded = true },
                        contentDescription = stringResource(R.string.action_more_options)
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_create_from_existing)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onCreateCopyClick(reminder.id)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (reminder.isArchived) R.string.action_unarchive
                                        else R.string.action_archive
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (reminder.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleArchiveClick(reminder.id, !reminder.isArchived)
                                onNavigateBack()
                            }
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = 4.dp)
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
                            onClick = {
                                menuExpanded = false
                                showDeleteConfirm = true
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (reminder != null && !reminder.isArchived) {
                val doneContainerColor by animateColorAsState(
                    targetValue = if (isConfirmingDone) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    label = "detailDoneContainer"
                )
                val doneContentColor by animateColorAsState(
                    targetValue = if (isConfirmingDone) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    label = "detailDoneContent"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isConfirmingDone) {
                                isConfirmingDone = false
                                if (reminder.isVariableAmount || reminder.recurrence == RecurrenceType.PERIOD) {
                                    showVariableDoneDialog = true
                                } else {
                                    onMarkDoneClick(reminder.id, null, null, null)
                                    onNavigateBack()
                                }
                            } else {
                                isConfirmingDone = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = doneContainerColor,
                            contentColor = doneContentColor
                        ),
                        border = if (isConfirmingDone) {
                            null
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = if (isConfirmingDone) Icons.Rounded.DoneAll else Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (isConfirmingDone) R.string.action_confirm
                                else R.string.action_mark_done
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    FilledTonalIconButton(
                        onClick = {
                            isConfirmingDone = false
                            showSnoozeSheet = true
                        },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = stringResource(R.string.action_snooze),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    ) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            reminder == null -> {
                Text(
                    text = stringResource(R.string.detail_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }

            else -> {
                val category = CategoryCatalog.resolve(reminder.categoryUid, customCategories, langTag)
                val categoryColor = legibleCategoryAccentColor(category.colorArgb)
                val today = LocalDate.now()
                val isOverdue = reminder.dueDate.isBefore(today)
                val isToday = reminder.dueDate == today

                val amountText = when {
                    reminder.isVariableAmount && reminder.amountMinor == 0L ->
                        stringResource(R.string.amount_variable_tbd)
                    reminder.isVariableAmount ->
                        "≈ ${MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)}"
                    else ->
                        MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isOverdue -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                isToday -> MaterialTheme.colorScheme.surfaceContainerHigh
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PaymentBadgeAvatar(
                                    title = reminder.title,
                                    badgeIconKey = reminder.badgeIconKey,
                                    badgeText = reminder.badgeText,
                                    badgeColorArgb = reminder.badgeColorArgb,
                                    size = 44.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = reminder.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = amountText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOverdue) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    )
                                }
                            }

                            if (reminder.isArchived) {
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                                ) {
                                    Text(
                                        text = stringResource(R.string.badge_archived),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (reminder.isVariableAmount) {
                                Text(
                                    text = stringResource(R.string.field_variable_amount_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    DetailSectionLabel(text = stringResource(R.string.editor_card_classification))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Payments,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.field_payment_type_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = paymentTypeLabel(reminder.paymentType),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            val totalInstallments = reminder.installmentTotal
                            if (reminder.paymentType == PaymentType.INSTALLMENT && totalInstallments != null && totalInstallments >= 2) {
                                val paidInstallments = (reminder.installmentPaid ?: 0).coerceIn(0, totalInstallments)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.detail_installment_progress,
                                                paidInstallments,
                                                totalInstallments
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$paidInstallments/$totalInstallments",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { paidInstallments.toFloat() / totalInstallments.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(100.dp))
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (reminder.subscriptionForm == SubscriptionForm.FAMILY) {
                                            Icons.Rounded.Groups
                                        } else {
                                            Icons.Rounded.Person
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.field_subscription_form_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (reminder.subscriptionForm == SubscriptionForm.FAMILY) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest
                                    }
                                ) {
                                    Text(
                                        text = if (reminder.subscriptionForm == SubscriptionForm.FAMILY) {
                                            stringResource(
                                                R.string.subscription_form_family_badge,
                                                reminder.familyMemberCount.coerceIn(2, 20)
                                            )
                                        } else {
                                            subscriptionFormLabel(reminder.subscriptionForm)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (reminder.subscriptionForm == SubscriptionForm.FAMILY) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            if (reminder.subscriptionForm == SubscriptionForm.FAMILY && reminder.familyMembers.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.family_participants_label),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        reminder.familyMembers.forEachIndexed { idx, member ->
                                            val displayName = member.name.ifBlank {
                                                if (idx == 0) stringResource(R.string.family_member_me)
                                                else stringResource(R.string.family_member_default, idx + 1)
                                            }
                                            val shareText = if (reminder.familySplitMode == FamilySplitMode.PERCENT) {
                                                val pctStr = FamilyShareCodec.formatPercent(member.sharePercent)
                                                if (reminder.amountMinor > 0L) {
                                                    val computed = (reminder.amountMinor * member.sharePercent / 100.0).roundToLong()
                                                    "$pctStr · ${MoneyFormat.formatMinorAmount(computed, reminder.currencyCode)}"
                                                } else {
                                                    pctStr
                                                }
                                            } else {
                                                MoneyFormat.formatMinorAmount(member.shareMinor, reminder.currencyCode)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = displayName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = shareText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.field_category_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = Color(category.colorArgb).copy(alpha = 0.14f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CategoryBadgeAvatar(
                                            iconKey = category.iconKey,
                                            colorArgb = category.colorArgb,
                                            size = 18.dp
                                        )
                                        Text(
                                            text = category.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = categoryColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    DetailSectionLabel(text = stringResource(R.string.editor_card_schedule))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailInfoRow(
                                icon = Icons.Rounded.CalendarMonth,
                                label = stringResource(R.string.detail_next_payment),
                                value = formatLocalDate(reminder.dueDate, language),
                                valueColor = if (isOverdue) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                            DetailInfoRow(
                                icon = Icons.Rounded.Schedule,
                                label = stringResource(R.string.field_notify_time_label),
                                value = "%02d:%02d".format(
                                    Locale.US,
                                    reminder.notifyHour,
                                    reminder.notifyMinute
                                )
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                            DetailInfoRow(
                                icon = Icons.Rounded.Repeat,
                                label = stringResource(R.string.field_recurrence_label),
                                value = recurrenceLabel(reminder.recurrence)
                            )
                            if (reminder.recurrence == RecurrenceType.PERIOD) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                                DetailInfoRow(
                                    icon = Icons.Rounded.EventRepeat,
                                    label = stringResource(R.string.field_period_duration_label),
                                    value = periodDurationLabel(
                                        reminder.recurrenceIntervalCount,
                                        reminder.recurrenceIntervalUnit
                                    )
                                )
                            }
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsNone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.field_remind_before_label),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (reminder.remindDaysBefore.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.detail_reminders_none),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        reminder.remindDaysBefore.sorted().forEach { daysBefore ->
                                            Surface(
                                                shape = RoundedCornerShape(100.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                                            ) {
                                                Text(
                                                    text = remindDayChipLabel(daysBefore),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val legacyPkg = ServiceLinkUtils.extractPackageName(reminder.serviceLink)
                    val webLink = if (legacyPkg != null) "" else reminder.serviceLink.trim()
                    val boundPkg = reminder.linkedAppPackage.trim().ifEmpty { legacyPkg.orEmpty() }
                    val hasExtra = webLink.isNotEmpty() || boundPkg.isNotEmpty() || reminder.note.isNotBlank()
                    if (hasExtra) {
                        DetailSectionLabel(text = stringResource(R.string.editor_section_extra))
                    }

                    if (webLink.isNotEmpty() || boundPkg.isNotEmpty()) {
                        val appLabel = remember(boundPkg) {
                            boundPkg.takeIf { it.isNotEmpty() }?.let { resolveInstalledAppLabel(context, it) }
                        }
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (webLink.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(role = Role.Button) {
                                                val launched = runCatching {
                                                    val url = ServiceLinkUtils.normalizeWebUrl(webLink)
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    context.startActivity(intent)
                                                    true
                                                }.getOrDefault(false)
                                                if (!launched) {
                                                    Toast.makeText(
                                                        context,
                                                        context.getString(R.string.detail_open_failed),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Link,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.detail_link_open),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = webLink,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (webLink.isNotEmpty() && boundPkg.isNotEmpty()) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }

                                if (boundPkg.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(role = Role.Button) {
                                                val launched = runCatching {
                                                    val intent = context.packageManager
                                                        .getLaunchIntentForPackage(boundPkg)
                                                        ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                                    if (intent != null) {
                                                        context.startActivity(intent)
                                                        true
                                                    } else {
                                                        false
                                                    }
                                                }.getOrDefault(false)
                                                if (!launched) {
                                                    Toast.makeText(
                                                        context,
                                                        context.getString(R.string.detail_open_failed),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Apps,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (!appLabel.isNullOrBlank()) {
                                                    stringResource(R.string.detail_app_open_named, appLabel)
                                                } else {
                                                    stringResource(R.string.detail_app_open)
                                                },
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = boundPkg,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (reminder.note.isNotBlank()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_note_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = reminder.note,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val pendingVariable = reminder?.takeIf { showVariableDoneDialog }
    if (pendingVariable != null) {
        ConfirmDonePaymentDialog(
            reminder = pendingVariable,
            onDismiss = { showVariableDoneDialog = false },
            onConfirm = { amountMinor, periodCount, periodUnit ->
                showVariableDoneDialog = false
                onMarkDoneClick(pendingVariable.id, amountMinor, periodCount, periodUnit)
                onNavigateBack()
            }
        )
    }

    if (showSnoozeSheet && reminder != null) {
        SnoozePaymentSheet(
            reminder = reminder,
            language = language,
            onSnoozeToDate = { targetDate ->
                showSnoozeSheet = false
                onSnoozeClick(reminder.id, targetDate)
            },
            onDismiss = { showSnoozeSheet = false }
        )
    }

    if (showDeleteConfirm && reminder != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.dialog_delete_reminder_title)) },
            text = { Text(stringResource(R.string.dialog_delete_reminder_body, reminder.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteClick(reminder.id)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun DetailInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}
