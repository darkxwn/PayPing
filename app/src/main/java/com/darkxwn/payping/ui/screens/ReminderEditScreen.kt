package com.darkxwn.payping.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.BuiltInCategory
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.CurrencyOption
import com.darkxwn.payping.domain.model.FamilyShareCodec
import com.darkxwn.payping.domain.model.FamilyShareMember
import com.darkxwn.payping.domain.model.FamilySplitMode
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentTemplateCatalog
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.ReminderConstants
import com.darkxwn.payping.domain.model.SubscriptionForm
import com.darkxwn.payping.ui.components.AppPackagePickerSheet
import com.darkxwn.payping.ui.components.CategoryBadgeAvatar
import com.darkxwn.payping.ui.components.CategoryPickerSheet
import com.darkxwn.payping.ui.components.CircularGlassIconButton
import com.darkxwn.payping.ui.components.CurrencyPickerSheet
import com.darkxwn.payping.ui.components.PayPingSegmentedControl
import com.darkxwn.payping.ui.components.PayPingSubmenuScreen
import com.darkxwn.payping.ui.components.PaymentBadgeAvatar
import com.darkxwn.payping.ui.components.PaymentTypePickerSheet
import com.darkxwn.payping.ui.components.PeriodDurationPickerSheet
import com.darkxwn.payping.ui.components.RecurrencePickerSheet
import com.darkxwn.payping.ui.components.RemindDaysPickerSheet
import com.darkxwn.payping.ui.components.ServiceBadgePickerSheet
import com.darkxwn.payping.ui.components.SubscriptionFormPickerSheet
import com.darkxwn.payping.ui.components.formatLocalDate
import com.darkxwn.payping.ui.components.paymentTypeLabel
import com.darkxwn.payping.ui.components.periodDurationLabel
import com.darkxwn.payping.ui.components.recurrenceLabel
import com.darkxwn.payping.ui.components.remindDayChipLabel
import com.darkxwn.payping.ui.components.resolveInstalledAppLabel
import com.darkxwn.payping.ui.components.resolveSystemLanguageTag
import com.darkxwn.payping.ui.components.subscriptionFormLabel
import kotlin.math.abs
import kotlin.math.roundToLong
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditScreen(
    reminderId: Long,
    defaultCurrencyCode: String,
    language: AppLanguage,
    loadReminder: suspend (Long) -> PaymentReminder?,
    onSave: (PaymentReminder) -> Unit,
    onDelete: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    templateId: String? = null,
    copyFromId: Long = -1L,
    onCreateFromThis: (Long) -> Unit = {},
    onToggleArchive: (Long, Boolean) -> Unit = { _, _ -> },
    liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.NONE,
    defaultNotifyHour: Int = ReminderConstants.DEFAULT_NOTIFY_HOUR,
    defaultNotifyMinute: Int = ReminderConstants.DEFAULT_NOTIFY_MINUTE,
    customCategories: List<PaymentCategory> = emptyList(),
    recentCurrencyCodes: List<String> = emptyList(),
    onSaveCategory: (PaymentCategory) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEditMode = reminderId > 0L
    val stateKey = "${reminderId}_${templateId.orEmpty()}_$copyFromId"
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }

    var loaded by rememberSaveable(stateKey) {
        mutableStateOf(!isEditMode && templateId == null && copyFromId <= 0L)
    }
    var reminderUid by rememberSaveable(stateKey) {
        mutableStateOf(UUID.randomUUID().toString())
    }
    var title by rememberSaveable(stateKey) { mutableStateOf("") }
    var amountInput by rememberSaveable(stateKey) { mutableStateOf("") }
    var currencyCode by rememberSaveable(stateKey) { mutableStateOf(defaultCurrencyCode) }
    var paymentTypeName by rememberSaveable(stateKey) { mutableStateOf(PaymentType.MANUAL.name) }
    var categoryUid by rememberSaveable(stateKey) { mutableStateOf(BuiltInCategory.OTHER.uid) }
    var badgeIconKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var badgeText by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var badgeColorArgb by rememberSaveable(stateKey) {
        mutableLongStateOf(BuiltInCategory.OTHER.colorArgb)
    }
    var hasCustomBadgeColor by rememberSaveable(stateKey) { mutableStateOf(false) }
    var isArchived by rememberSaveable(stateKey) { mutableStateOf(false) }
    var isVariableAmount by rememberSaveable(stateKey) { mutableStateOf(false) }
    var serviceLink by rememberSaveable(stateKey) { mutableStateOf("") }
    var linkedAppPackage by rememberSaveable(stateKey) { mutableStateOf("") }
    var dueDateEpochDay by rememberSaveable(stateKey) {
        mutableStateOf(LocalDate.now().toEpochDay())
    }
    var notifyHour by rememberSaveable(stateKey) {
        mutableIntStateOf(defaultNotifyHour.coerceIn(0, 23))
    }
    var notifyMinute by rememberSaveable(stateKey) {
        mutableIntStateOf(defaultNotifyMinute.coerceIn(0, 59))
    }
    var recurrenceName by rememberSaveable(stateKey) {
        mutableStateOf(RecurrenceType.MONTHLY.name)
    }
    var recurrenceIntervalCount by rememberSaveable(stateKey) {
        mutableIntStateOf(3)
    }
    var recurrenceIntervalUnitName by rememberSaveable(stateKey) {
        mutableStateOf(PeriodUnit.MONTHS.name)
    }
    var installmentTotalInput by rememberSaveable(stateKey) { mutableStateOf("6") }
    var installmentPaidInput by rememberSaveable(stateKey) { mutableStateOf("") }
    var subscriptionFormName by rememberSaveable(stateKey) { mutableStateOf(SubscriptionForm.PERSONAL.name) }
    var familyMemberCount by rememberSaveable(stateKey) { mutableIntStateOf(2) }
    var familySplitModeName by rememberSaveable(stateKey) { mutableStateOf(FamilySplitMode.AMOUNT.name) }
    var familyMembersJson by rememberSaveable(stateKey) { mutableStateOf("[]") }
    val familyShareInputs = remember(stateKey) { mutableStateMapOf<Int, String>() }
    var selectedDaysCsv by rememberSaveable(stateKey) {
        mutableStateOf(ReminderConstants.DEFAULT_REMIND_DAYS.joinToString(","))
    }
    var note by rememberSaveable(stateKey) { mutableStateOf("") }
    var createdAtMillis by rememberSaveable(stateKey) { mutableStateOf(0L) }

    var showTitleError by remember { mutableStateOf(false) }
    var showAmountError by remember { mutableStateOf(false) }
    var showInstallmentTotalError by remember { mutableStateOf(false) }
    var showInstallmentPaidError by remember { mutableStateOf(false) }
    var showDaysError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showPaymentTypePicker by remember { mutableStateOf(false) }
    var showSubscriptionFormPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showBadgePicker by remember { mutableStateOf(false) }
    var showRecurrencePicker by remember { mutableStateOf(false) }
    var showPeriodDurationPicker by remember { mutableStateOf(false) }
    var showRemindDaysPicker by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(reminderId, templateId, copyFromId) {
        if (!loaded) {
            if (isEditMode || copyFromId > 0L) {
                val sourceId = if (isEditMode) reminderId else copyFromId
                val existing = loadReminder(sourceId)
                if (existing != null) {
                    if (isEditMode) {
                        reminderUid = existing.uid
                        isArchived = existing.isArchived
                        installmentPaidInput = existing.installmentPaid?.takeIf { it > 0 }?.toString().orEmpty()
                        createdAtMillis = existing.createdAtEpochMillis
                    } else {
                        reminderUid = UUID.randomUUID().toString()
                        isArchived = false
                        installmentPaidInput = ""
                        createdAtMillis = 0L
                    }
                    title = existing.title
                    currencyCode = existing.currencyCode
                    amountInput = MoneyFormat.minorToEditableInput(existing.amountMinor, existing.currencyCode)
                    paymentTypeName = existing.paymentType.name
                    categoryUid = existing.categoryUid
                    badgeIconKey = existing.badgeIconKey
                    badgeText = existing.badgeText
                    badgeColorArgb = existing.badgeColorArgb
                    hasCustomBadgeColor = true
                    isVariableAmount = existing.isVariableAmount
                    serviceLink = existing.serviceLink
                    linkedAppPackage = existing.linkedAppPackage
                    dueDateEpochDay = existing.dueDate.toEpochDay()
                    notifyHour = existing.notifyHour
                    notifyMinute = existing.notifyMinute
                    recurrenceName = existing.recurrence.name
                    recurrenceIntervalCount = existing.recurrenceIntervalCount.coerceIn(1, 365)
                    recurrenceIntervalUnitName = existing.recurrenceIntervalUnit.name
                    installmentTotalInput = existing.installmentTotal?.takeIf { it >= 2 }?.toString() ?: "6"
                    subscriptionFormName = existing.subscriptionForm.name
                    familyMemberCount = existing.familyMemberCount.coerceIn(2, 20)
                    familySplitModeName = existing.familySplitMode.name
                    val resized = List(familyMemberCount) { idx ->
                        existing.familyMembers.getOrNull(idx) ?: FamilyShareMember()
                    }
                    familyMembersJson = FamilyShareCodec.encode(resized)
                    familyShareInputs.clear()
                    resized.forEachIndexed { idx, member ->
                        familyShareInputs[idx] = if (existing.familySplitMode == FamilySplitMode.PERCENT) {
                            if (member.sharePercent > 0.0) {
                                formatEditablePercent(member.sharePercent)
                            } else {
                                ""
                            }
                        } else {
                            if (member.shareMinor > 0L) {
                                MoneyFormat.minorToEditableInput(member.shareMinor, existing.currencyCode)
                            } else {
                                ""
                            }
                        }
                    }
                    selectedDaysCsv = existing.remindDaysBefore.joinToString(",")
                    note = existing.note
                }
            } else if (!templateId.isNullOrBlank()) {
                val tpl = PaymentTemplateCatalog.findById(context, templateId)
                if (tpl != null) {
                    title = tpl.localizedTitle(langTag)
                    currencyCode = tpl.currencyCode.ifBlank { defaultCurrencyCode }
                    amountInput = if (tpl.amountMinor > 0L) {
                        MoneyFormat.minorToEditableInput(tpl.amountMinor, currencyCode)
                    } else {
                        ""
                    }
                    paymentTypeName = tpl.resolvedPaymentType().name
                    categoryUid = tpl.categoryUid
                    badgeIconKey = tpl.badgeIconKey
                    badgeText = null
                    badgeColorArgb = tpl.badgeColorArgb
                    hasCustomBadgeColor = true
                    isVariableAmount = tpl.isVariableAmount
                    serviceLink = tpl.resolvedServiceLink()
                    linkedAppPackage = tpl.resolvedLinkedAppPackage()
                    recurrenceName = tpl.resolvedRecurrence().name
                    recurrenceIntervalCount = tpl.recurrenceIntervalCount.coerceIn(1, 365)
                    recurrenceIntervalUnitName = tpl.resolvedIntervalUnit().name
                    val days = tpl.remindDaysBefore.ifEmpty { ReminderConstants.DEFAULT_REMIND_DAYS }
                    selectedDaysCsv = days.joinToString(",")
                }
            }
            loaded = true
        }
    }

    val dueDate = LocalDate.ofEpochDay(dueDateEpochDay)
    val recurrence = RecurrenceType.valueOf(recurrenceName)
    val recurrenceIntervalUnit = PeriodUnit.valueOf(recurrenceIntervalUnitName)
    val paymentType = PaymentType.fromRaw(paymentTypeName)
    val subscriptionForm = SubscriptionForm.fromRaw(subscriptionFormName)
    val familySplitMode = FamilySplitMode.fromRaw(familySplitModeName)
    val familyMembers = remember(familyMembersJson, familyMemberCount) {
        val decoded = FamilyShareCodec.decode(familyMembersJson)
        List(familyMemberCount.coerceIn(2, 20)) { idx ->
            decoded.getOrNull(idx) ?: FamilyShareMember()
        }
    }

    fun updateFamilyMembers(updated: List<FamilyShareMember>) {
        familyMembersJson = FamilyShareCodec.encode(updated)
    }

    fun syncShareInputsFromMembers(members: List<FamilyShareMember>, mode: FamilySplitMode) {
        familyShareInputs.clear()
        members.forEachIndexed { idx, member ->
            familyShareInputs[idx] = if (mode == FamilySplitMode.PERCENT) {
                if (member.sharePercent > 0.0) formatEditablePercent(member.sharePercent) else ""
            } else {
                if (member.shareMinor > 0L) MoneyFormat.minorToEditableInput(member.shareMinor, currencyCode) else ""
            }
        }
    }

    fun splitEqually(mode: FamilySplitMode = familySplitMode, count: Int = familyMemberCount) {
        val baseList = List(count.coerceIn(2, 20)) { idx ->
            familyMembers.getOrNull(idx) ?: FamilyShareMember()
        }
        val updated = if (mode == FamilySplitMode.PERCENT) {
            val shares = FamilyShareCodec.splitEquallyByPercent(count)
            baseList.mapIndexed { idx, member ->
                member.copy(sharePercent = shares[idx])
            }
        } else {
            val totalMinor = MoneyFormat.parseAmountToMinor(
                raw = amountInput,
                currencyCode = currencyCode,
                allowZero = true
            ) ?: 0L
            val shares = FamilyShareCodec.splitEquallyByAmount(totalMinor, count)
            baseList.mapIndexed { idx, member ->
                member.copy(shareMinor = shares[idx])
            }
        }
        updateFamilyMembers(updated)
        syncShareInputsFromMembers(updated, mode)
    }

    val resolvedCategory = remember(categoryUid, customCategories, langTag) {
        CategoryCatalog.resolve(categoryUid, customCategories, langTag)
    }
    val selectedDays = remember(selectedDaysCsv) {
        selectedDaysCsv.split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it >= 0 }
            .distinct()
            .sorted()
    }

    fun attemptSave() {
        val trimmedTitle = title.trim()
        val parsedMinor = MoneyFormat.parseAmountToMinor(
            raw = amountInput,
            currencyCode = currencyCode,
            allowZero = isVariableAmount
        )
        val validDays = selectedDays.isNotEmpty()
        val isInstallment = paymentType == PaymentType.INSTALLMENT
        val parsedTotal = if (isInstallment) {
            installmentTotalInput.trim().toIntOrNull()?.takeIf { it >= 2 }
        } else {
            null
        }
        val parsedPaid = if (isInstallment) {
            val rawPaid = installmentPaidInput.trim()
            if (rawPaid.isEmpty()) 0 else rawPaid.toIntOrNull()
        } else {
            null
        }
        val validInstallmentTotal = !isInstallment || parsedTotal != null
        val validInstallmentPaid = !isInstallment || (
            parsedPaid != null && parsedPaid >= 0 && (parsedTotal == null || parsedPaid < parsedTotal)
        )

        showTitleError = trimmedTitle.isEmpty()
        showAmountError = parsedMinor == null
        showInstallmentTotalError = !validInstallmentTotal
        showInstallmentPaidError = !validInstallmentPaid
        showDaysError = !validDays

        if (trimmedTitle.isNotEmpty() && parsedMinor != null && validDays && validInstallmentTotal && validInstallmentPaid) {
            val resolvedFamilyMembers = if (subscriptionForm == SubscriptionForm.FAMILY) {
                List(familyMemberCount.coerceIn(2, 20)) { idx ->
                    val base = familyMembers.getOrNull(idx) ?: FamilyShareMember()
                    val rawShare = familyShareInputs[idx].orEmpty().trim()
                    if (familySplitMode == FamilySplitMode.PERCENT) {
                        val parsedPct = rawShare.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: base.sharePercent
                        base.copy(
                            name = base.name.trim(),
                            sharePercent = parsedPct
                        )
                    } else {
                        val parsedShareMinor = MoneyFormat.parseAmountToMinor(
                            raw = rawShare,
                            currencyCode = currencyCode,
                            allowZero = true
                        ) ?: base.shareMinor
                        base.copy(
                            name = base.name.trim(),
                            shareMinor = parsedShareMinor.coerceAtLeast(0L)
                        )
                    }
                }
            } else {
                emptyList()
            }
            onSave(
                PaymentReminder(
                    id = if (isEditMode) reminderId else 0L,
                    uid = reminderUid,
                    title = trimmedTitle,
                    amountMinor = parsedMinor,
                    currencyCode = currencyCode,
                    dueDate = dueDate,
                    notifyHour = notifyHour,
                    notifyMinute = notifyMinute,
                    recurrence = recurrence,
                    recurrenceIntervalCount = recurrenceIntervalCount.coerceIn(1, 365),
                    recurrenceIntervalUnit = recurrenceIntervalUnit,
                    remindDaysBefore = selectedDays.sorted(),
                    note = note.trim(),
                    paymentType = paymentType,
                    categoryUid = categoryUid,
                    badgeIconKey = badgeIconKey,
                    badgeText = badgeText,
                    badgeColorArgb = badgeColorArgb,
                    isArchived = isArchived,
                    isVariableAmount = isVariableAmount,
                    serviceLink = serviceLink.trim(),
                    linkedAppPackage = linkedAppPackage.trim(),
                    installmentPaid = if (isInstallment) parsedPaid else null,
                    installmentTotal = if (isInstallment) parsedTotal else null,
                    subscriptionForm = subscriptionForm,
                    familyMemberCount = familyMemberCount.coerceIn(2, 20),
                    familySplitMode = familySplitMode,
                    familyMembers = resolvedFamilyMembers,
                    anchorDayOfMonth = dueDate.dayOfMonth,
                    createdAtEpochMillis = createdAtMillis
                )
            )
        }
    }

    PayPingSubmenuScreen(
        title = stringResource(if (isEditMode) R.string.editor_title_edit else R.string.editor_title_new),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        actions = {
            if (isEditMode) {
                var menuExpanded by remember { mutableStateOf(false) }
                Spacer(modifier = Modifier.width(8.dp))
                CircularGlassIconButton(
                    icon = Icons.Rounded.Delete,
                    liquidGlassLevel = liquidGlassLevel,
                    onClick = { showDeleteConfirm = true },
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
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
                                onCreateFromThis(reminderId)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (isArchived) R.string.action_unarchive
                                        else R.string.action_archive
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleArchive(reminderId, !isArchived)
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Button(
                onClick = { attemptSave() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            EditorSectionHeader(text = stringResource(R.string.editor_section_main))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clickable(role = Role.Button) { showBadgePicker = true }
                ) {
                    PaymentBadgeAvatar(
                        title = title,
                        badgeIconKey = badgeIconKey,
                        badgeText = badgeText,
                        badgeColorArgb = badgeColorArgb,
                        size = 52.dp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .size(20.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.badge_picker_title),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (showTitleError) showTitleError = false
                    },
                    label = { Text(stringResource(R.string.field_title_label)) },
                    placeholder = { Text(stringResource(R.string.field_title_placeholder)) },
                    isError = showTitleError,
                    supportingText = if (showTitleError) {
                        { Text(stringResource(R.string.error_title_required)) }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it
                    if (showAmountError) showAmountError = false
                },
                label = {
                    Text(
                        stringResource(
                            if (isVariableAmount) R.string.field_amount_optional_label
                            else R.string.field_amount_label
                        )
                    )
                },
                placeholder = { Text(stringResource(R.string.field_amount_placeholder)) },
                trailingIcon = {
                    Surface(
                        onClick = { showCurrencyPicker = true },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CurrencyOption.symbolFor(currencyCode),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.currency_picker_title),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                isError = showAmountError,
                supportingText = if (showAmountError) {
                    { Text(stringResource(R.string.error_amount_invalid)) }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedCard(
                onClick = {
                    val next = !isVariableAmount
                    isVariableAmount = next
                    if (next && showAmountError && MoneyFormat.parseAmountToMinor(amountInput, currencyCode, allowZero = true) != null) {
                        showAmountError = false
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.field_variable_amount_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = stringResource(R.string.field_variable_amount_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = isVariableAmount,
                        onCheckedChange = { checked ->
                            isVariableAmount = checked
                            if (checked && showAmountError && MoneyFormat.parseAmountToMinor(amountInput, currencyCode, allowZero = true) != null) {
                                showAmountError = false
                            }
                        }
                    )
                }
            }

            // Card 1: Classification
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.editor_card_classification),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showPaymentTypePicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.field_payment_type_label),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (paymentType == PaymentType.INSTALLMENT) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            }
                        ) {
                            Text(
                                text = paymentTypeLabel(paymentType),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (paymentType == PaymentType.INSTALLMENT) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (paymentType == PaymentType.INSTALLMENT) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(3, 6, 12, 24).forEach { presetCount ->
                                    val isPresetSelected = installmentTotalInput.trim().toIntOrNull() == presetCount
                                    FilterChip(
                                        selected = isPresetSelected,
                                        onClick = {
                                            installmentTotalInput = presetCount.toString()
                                            showInstallmentTotalError = false
                                            val currentPaid = installmentPaidInput.trim().toIntOrNull() ?: 0
                                            if (currentPaid < presetCount) showInstallmentPaidError = false
                                        },
                                        label = { Text(presetCount.toString()) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                OutlinedTextField(
                                    value = installmentTotalInput,
                                    onValueChange = { raw ->
                                        installmentTotalInput = raw.filter { it.isDigit() }.take(3)
                                        showInstallmentTotalError = false
                                        showInstallmentPaidError = false
                                    },
                                    label = { Text(stringResource(R.string.field_installment_total_label)) },
                                    isError = showInstallmentTotalError,
                                    supportingText = if (showInstallmentTotalError) {
                                        { Text(stringResource(R.string.error_installment_total_invalid)) }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = installmentPaidInput,
                                    onValueChange = { raw ->
                                        installmentPaidInput = raw.filter { it.isDigit() }.take(3)
                                        showInstallmentPaidError = false
                                    },
                                    label = { Text(stringResource(R.string.field_installment_paid_label)) },
                                    placeholder = { Text("0") },
                                    isError = showInstallmentPaidError,
                                    supportingText = {
                                        Text(
                                            stringResource(
                                                if (showInstallmentPaidError) {
                                                    R.string.error_installment_paid_invalid
                                                } else {
                                                    R.string.field_installment_paid_hint
                                                }
                                            )
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showSubscriptionFormPicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.field_subscription_form_label),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (subscriptionForm == SubscriptionForm.FAMILY) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            }
                        ) {
                            Text(
                                text = if (subscriptionForm == SubscriptionForm.FAMILY) {
                                    stringResource(
                                        R.string.subscription_form_family_badge,
                                        familyMemberCount.coerceIn(2, 20)
                                    )
                                } else {
                                    subscriptionFormLabel(subscriptionForm)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (subscriptionForm == SubscriptionForm.FAMILY) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (subscriptionForm == SubscriptionForm.FAMILY) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.family_member_count_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            val nextCount = (familyMemberCount - 1).coerceIn(2, 20)
                                            if (nextCount != familyMemberCount) {
                                                familyMemberCount = nextCount
                                                val resized = familyMembers.take(nextCount)
                                                updateFamilyMembers(resized)
                                                familyShareInputs.remove(nextCount)
                                            }
                                        },
                                        enabled = familyMemberCount > 2,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = familyMemberCount.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FilledTonalIconButton(
                                        onClick = {
                                            val nextCount = (familyMemberCount + 1).coerceIn(2, 20)
                                            if (nextCount != familyMemberCount) {
                                                familyMemberCount = nextCount
                                                val resized = List(nextCount) { idx ->
                                                    familyMembers.getOrNull(idx) ?: FamilyShareMember()
                                                }
                                                updateFamilyMembers(resized)
                                            }
                                        },
                                        enabled = familyMemberCount < 20,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            PayPingSegmentedControl(
                                options = listOf(
                                    FamilySplitMode.AMOUNT to stringResource(R.string.family_split_amount),
                                    FamilySplitMode.PERCENT to stringResource(R.string.family_split_percent)
                                ),
                                selected = familySplitMode,
                                onSelect = { mode ->
                                    familySplitModeName = mode.name
                                    syncShareInputsFromMembers(familyMembers, mode)
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.family_participants_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(onClick = { splitEqually() }) {
                                    Text(stringResource(R.string.family_split_equally))
                                }
                            }

                            val currencySymbol = CurrencyOption.symbolFor(currencyCode)
                            familyMembers.forEachIndexed { idx, member ->
                                val shareRaw = familyShareInputs[idx] ?: ""
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = member.name,
                                        onValueChange = { updatedName ->
                                            val updated = familyMembers.toMutableList()
                                            updated[idx] = member.copy(name = updatedName)
                                            updateFamilyMembers(updated)
                                        },
                                        placeholder = {
                                            Text(
                                                if (idx == 0) stringResource(R.string.family_member_me)
                                                else stringResource(R.string.family_member_default, idx + 1)
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1.25f)
                                    )
                                    OutlinedTextField(
                                        value = shareRaw,
                                        onValueChange = { raw ->
                                            familyShareInputs[idx] = raw
                                            val updated = familyMembers.toMutableList()
                                            if (familySplitMode == FamilySplitMode.PERCENT) {
                                                val parsedPct = raw.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
                                                updated[idx] = member.copy(sharePercent = parsedPct)
                                            } else {
                                                val parsedMinor = MoneyFormat.parseAmountToMinor(
                                                    raw = raw,
                                                    currencyCode = currencyCode,
                                                    allowZero = true
                                                ) ?: 0L
                                                updated[idx] = member.copy(shareMinor = parsedMinor)
                                            }
                                            updateFamilyMembers(updated)
                                        },
                                        placeholder = { Text("0") },
                                        trailingIcon = {
                                            Text(
                                                text = if (familySplitMode == FamilySplitMode.PERCENT) "%" else currencySymbol,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(0.85f)
                                    )
                                }
                            }

                            if (familySplitMode == FamilySplitMode.PERCENT) {
                                val sumPct = familyMembers.sumOf { it.sharePercent }
                                val diffPct = 100.0 - sumPct
                                val isExact = abs(diffPct) < 0.05
                                Text(
                                    text = when {
                                        isExact -> stringResource(R.string.family_split_total_ok_pct)
                                        diffPct > 0 -> stringResource(
                                            R.string.family_split_remaining_pct,
                                            FamilyShareCodec.formatPercent(diffPct)
                                        )
                                        else -> stringResource(
                                            R.string.family_split_over_pct,
                                            FamilyShareCodec.formatPercent(-diffPct)
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isExact) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            } else {
                                val totalMinor = MoneyFormat.parseAmountToMinor(
                                    raw = amountInput,
                                    currencyCode = currencyCode,
                                    allowZero = true
                                ) ?: 0L
                                if (totalMinor > 0L) {
                                    val assignedMinor = familyMembers.sumOf { it.shareMinor }
                                    val diffMinor = totalMinor - assignedMinor
                                    val isExact = diffMinor == 0L
                                    Text(
                                        text = when {
                                            isExact -> stringResource(R.string.family_split_total_ok_amount)
                                            diffMinor > 0L -> stringResource(
                                                R.string.family_split_remaining_amount,
                                                MoneyFormat.formatMinorAmount(diffMinor, currencyCode)
                                            )
                                            else -> stringResource(
                                                R.string.family_split_over_amount,
                                                MoneyFormat.formatMinorAmount(-diffMinor, currencyCode)
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isExact) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showCategoryPicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryBadgeAvatar(
                            iconKey = resolvedCategory.iconKey,
                            colorArgb = resolvedCategory.colorArgb,
                            size = 34.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.field_category_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = resolvedCategory.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Card 2: Schedule
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.editor_card_schedule),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.weight(1.35f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                                        text = stringResource(R.string.field_due_date_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatLocalDate(dueDate, language),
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
                            modifier = Modifier.weight(0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                                        text = stringResource(R.string.field_notify_time_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "%02d:%02d".format(Locale.US, notifyHour, notifyMinute),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showRecurrencePicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.field_recurrence_label),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = recurrenceLabel(recurrence),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (recurrence == RecurrenceType.PERIOD) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { showPeriodDurationPicker = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventRepeat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.field_period_duration_label),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                            ) {
                                Text(
                                    text = periodDurationLabel(recurrenceIntervalCount, recurrenceIntervalUnit),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showRemindDaysPicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.field_remind_before_label),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (selectedDays.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.remind_none_label),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (showDaysError) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    selectedDays.forEach { days ->
                                        Surface(
                                            shape = RoundedCornerShape(100.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Text(
                                                text = remindDayChipLabel(days),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(
                                                    horizontal = 9.dp,
                                                    vertical = 3.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                            if (showDaysError) {
                                Text(
                                    text = stringResource(R.string.error_remind_days_required),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            EditorSectionHeader(
                text = stringResource(R.string.editor_section_extra),
                subtitle = stringResource(R.string.editor_section_extra_desc)
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = serviceLink,
                        onValueChange = { serviceLink = it },
                        label = { Text(stringResource(R.string.field_service_link_label)) },
                        placeholder = { Text(stringResource(R.string.field_service_link_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null
                            )
                        },
                        trailingIcon = if (serviceLink.isNotEmpty()) {
                            {
                                IconButton(onClick = { serviceLink = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_clear_link)
                                    )
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    val cleanPkg = linkedAppPackage.trim()
                    val appLabel = remember(cleanPkg) {
                        cleanPkg.takeIf { it.isNotEmpty() }?.let {
                            resolveInstalledAppLabel(context, it) ?: it
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showAppPicker = true }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.field_linked_app_label),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = appLabel ?: stringResource(R.string.field_linked_app_none),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (appLabel != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                fontWeight = if (appLabel != null) FontWeight.Medium else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (cleanPkg.isNotEmpty()) {
                            IconButton(
                                onClick = { linkedAppPackage = "" },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_clear_link),
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(stringResource(R.string.field_note_label)) },
                        placeholder = { Text(stringResource(R.string.field_note_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dueDateEpochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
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
            initialHour = notifyHour,
            initialMinute = notifyMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.dialog_select_time_title)) },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        notifyHour = timePickerState.hour
                        notifyMinute = timePickerState.minute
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

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.dialog_delete_reminder_title)) },
            text = { Text(stringResource(R.string.dialog_delete_reminder_body, title.ifBlank { "" })) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(reminderId)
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

    if (showCurrencyPicker) {
        CurrencyPickerSheet(
            selectedCurrencyCode = currencyCode,
            defaultCurrencyCode = defaultCurrencyCode,
            recentCurrencyCodes = recentCurrencyCodes,
            language = language,
            onSelectCurrency = { chosen ->
                currencyCode = chosen
                if (showAmountError && MoneyFormat.parseAmountToMinor(amountInput, chosen, allowZero = isVariableAmount) != null) {
                    showAmountError = false
                }
            },
            onDismiss = { showCurrencyPicker = false }
        )
    }

    if (showPaymentTypePicker) {
        PaymentTypePickerSheet(
            selectedPaymentType = paymentType,
            onSelect = { chosen ->
                paymentTypeName = chosen.name
                if (chosen == PaymentType.INSTALLMENT && recurrence == RecurrenceType.ONCE) {
                    recurrenceName = RecurrenceType.MONTHLY.name
                }
                if (chosen != PaymentType.INSTALLMENT) {
                    showInstallmentTotalError = false
                    showInstallmentPaidError = false
                }
            },
            onDismiss = { showPaymentTypePicker = false }
        )
    }

    if (showSubscriptionFormPicker) {
        SubscriptionFormPickerSheet(
            selectedForm = subscriptionForm,
            onSelect = { chosen ->
                subscriptionFormName = chosen.name
                if (chosen == SubscriptionForm.FAMILY && familyMembers.all { it.shareMinor == 0L && it.sharePercent == 0.0 }) {
                    splitEqually(mode = familySplitMode, count = familyMemberCount)
                }
            },
            onDismiss = { showSubscriptionFormPicker = false }
        )
    }

    if (showCategoryPicker) {
        CategoryPickerSheet(
            selectedCategoryUid = categoryUid,
            customCategories = customCategories,
            language = language,
            onSelectCategory = { picked ->
                categoryUid = picked.uid
                if (!hasCustomBadgeColor && badgeIconKey == null) {
                    badgeColorArgb = picked.colorArgb
                }
            },
            onSaveNewCategory = onSaveCategory,
            onDismiss = { showCategoryPicker = false }
        )
    }

    if (showBadgePicker) {
        ServiceBadgePickerSheet(
            titleForPreview = title,
            initialIconKey = badgeIconKey,
            initialText = badgeText,
            initialColorArgb = badgeColorArgb,
            language = language,
            onApply = { newIconKey, newText, newColorArgb ->
                badgeIconKey = newIconKey
                badgeText = newText
                badgeColorArgb = newColorArgb
                hasCustomBadgeColor = true
            },
            onDismiss = { showBadgePicker = false }
        )
    }

    if (showRecurrencePicker) {
        RecurrencePickerSheet(
            selectedRecurrence = recurrence,
            allowOnce = paymentType != PaymentType.INSTALLMENT,
            onSelect = { chosen ->
                val wasPeriod = recurrence == RecurrenceType.PERIOD
                recurrenceName = chosen.name
                if (chosen == RecurrenceType.PERIOD && !wasPeriod) {
                    showPeriodDurationPicker = true
                }
            },
            onDismiss = { showRecurrencePicker = false }
        )
    }

    if (showPeriodDurationPicker) {
        PeriodDurationPickerSheet(
            initialCount = recurrenceIntervalCount,
            initialUnit = recurrenceIntervalUnit,
            onConfirm = { newCount, newUnit ->
                recurrenceIntervalCount = newCount.coerceIn(1, 365)
                recurrenceIntervalUnitName = newUnit.name
            },
            onDismiss = { showPeriodDurationPicker = false }
        )
    }

    if (showRemindDaysPicker) {
        RemindDaysPickerSheet(
            selectedDays = selectedDays.toSet(),
            onConfirm = { newSet ->
                selectedDaysCsv = newSet.sorted().joinToString(",")
                if (newSet.isNotEmpty() && showDaysError) {
                    showDaysError = false
                }
            },
            onDismiss = { showRemindDaysPicker = false }
        )
    }

    if (showAppPicker) {
        AppPackagePickerSheet(
            onSelectApp = { pkg ->
                linkedAppPackage = pkg
            },
            onDismiss = { showAppPicker = false }
        )
    }
}

@Composable
private fun EditorSectionHeader(
    text: String,
    subtitle: String? = null
) {
    Column(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatEditablePercent(percent: Double): String {
    val rounded = (percent * 100.0).roundToLong() / 100.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toLong().toString()
    } else {
        "%.2f".format(Locale.US, rounded).trimEnd('0').trimEnd('.')
    }
}
