package com.darkxwn.payping.data.repository

import androidx.room.withTransaction
import com.darkxwn.payping.data.local.PayPingDatabase
import com.darkxwn.payping.data.local.PaymentHistoryEntity
import com.darkxwn.payping.data.local.toDomain
import com.darkxwn.payping.data.local.toEntity
import com.darkxwn.payping.data.settings.SettingsRepository
import com.darkxwn.payping.domain.backup.BackupSerializer
import com.darkxwn.payping.domain.backup.ImportMode
import com.darkxwn.payping.domain.logic.AlarmScheduler
import com.darkxwn.payping.domain.logic.RecurrenceCalculator
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.domain.model.BuiltInCategory
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.FamilyShareCodec
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.ReminderConstants
import com.darkxwn.payping.domain.model.SubscriptionForm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

data class MarkDoneResult(
    val title: String,
    val advancedToDate: LocalDate?
)

data class SnoozeResult(
    val title: String,
    val newDueDate: LocalDate
)

sealed interface UndoPaymentResult {
    data class Restored(val title: String, val restoredDueDate: LocalDate) : UndoPaymentResult
    data class BlockedByNewerPayment(val title: String) : UndoPaymentResult
    data object NotFound : UndoPaymentResult
}

data class ImportSummary(
    val importedRemindersCount: Int,
    val importedHistoryCount: Int,
    val importedSettings: AppSettings?
)

data class ResetOptions(
    val reminders: Boolean = true,
    val history: Boolean = true,
    val categories: Boolean = true,
    val settings: Boolean = true
) {
    val hasAnySelected: Boolean
        get() = reminders || history || categories || settings

    val isFullReset: Boolean
        get() = reminders && history && categories && settings
}

class PaymentRepository(
    private val database: PayPingDatabase,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AlarmScheduler
) {
    private val reminderDao = database.reminderDao()
    private val historyDao = database.historyDao()
    private val categoryDao = database.categoryDao()

    val reminders: Flow<List<PaymentReminder>> = reminderDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    val archivedReminders: Flow<List<PaymentReminder>> = reminderDao.observeArchived().map { entities ->
        entities.map { it.toDomain() }
    }

    val history: Flow<List<PaymentHistory>> = historyDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    val categories: Flow<List<PaymentCategory>> = categoryDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun getReminder(id: Long): PaymentReminder? =
        reminderDao.getById(id)?.toDomain()

    suspend fun upsertCategory(category: PaymentCategory) {
        if (BuiltInCategory.entries.any { it.uid == category.uid }) return
        val trimmedName = category.name.trim()
        if (trimmedName.isEmpty()) return
        val now = System.currentTimeMillis()
        val existing = if (category.uid.isNotBlank()) categoryDao.getByUid(category.uid) else null
        val sanitized = category.copy(
            uid = category.uid.ifBlank { CategoryCatalog.newCustomUid() },
            name = trimmedName,
            isBuiltIn = false,
            sortOrder = existing?.sortOrder ?: if (category.sortOrder > 0) category.sortOrder else 0,
            createdAtEpochMillis = existing?.createdAtEpochMillis
                ?: category.createdAtEpochMillis.takeIf { it > 0L }
                ?: now
        )
        categoryDao.insert(sanitized.toEntity())
    }

    suspend fun deleteCategory(uid: String) {
        if (BuiltInCategory.entries.any { it.uid == uid }) return
        database.withTransaction {
            reminderDao.reassignCategory(
                oldCategoryUid = uid,
                targetCategoryUid = BuiltInCategory.OTHER.uid
            )
            historyDao.reassignCategory(
                oldCategoryUid = uid,
                targetCategoryUid = BuiltInCategory.OTHER.uid
            )
            categoryDao.deleteByUid(uid)
        }
    }

    suspend fun upsertReminder(reminder: PaymentReminder): Long {
        val now = System.currentTimeMillis()
        return if (reminder.id <= 0L) {
            val entity = reminder.copy(
                uid = reminder.uid.ifBlank { UUID.randomUUID().toString() },
                createdAtEpochMillis = if (reminder.createdAtEpochMillis > 0L) reminder.createdAtEpochMillis else now,
                updatedAtEpochMillis = now
            ).toEntity()
            val newId = reminderDao.insert(entity)
            val saved = entity.copy(id = newId).toDomain()
            if (!saved.isArchived) {
                alarmScheduler.scheduleReminder(saved)
            }
            newId
        } else {
            val previous = reminderDao.getById(reminder.id)?.toDomain()
            if (previous != null) {
                alarmScheduler.cancelReminder(previous.id, previous.remindDaysBefore)
            }
            val updated = reminder.copy(
                uid = previous?.uid ?: reminder.uid.ifBlank { UUID.randomUUID().toString() },
                createdAtEpochMillis = previous?.createdAtEpochMillis ?: reminder.createdAtEpochMillis.takeIf { it > 0L } ?: now,
                updatedAtEpochMillis = now
            )
            database.withTransaction {
                reminderDao.update(updated.toEntity())
                if (previous == null || previous.categoryUid != updated.categoryUid) {
                    historyDao.updateCategoryForReminder(
                        reminderId = updated.id,
                        reminderUid = updated.uid,
                        categoryUid = updated.categoryUid
                    )
                }
            }
            if (!updated.isArchived) {
                alarmScheduler.scheduleReminder(updated)
            }
            updated.id
        }
    }

    suspend fun deleteReminder(id: Long) {
        val existing = reminderDao.getById(id)?.toDomain()
        alarmScheduler.cancelReminder(id, existing?.remindDaysBefore.orEmpty())
        reminderDao.deleteById(id)
    }

    suspend fun setReminderArchived(id: Long, archived: Boolean): String? {
        val entity = reminderDao.getById(id) ?: return null
        val domain = entity.toDomain()
        val updated = domain.copy(
            isArchived = archived,
            updatedAtEpochMillis = System.currentTimeMillis()
        )
        reminderDao.update(updated.toEntity())
        alarmScheduler.cancelReminder(updated.id, domain.remindDaysBefore)
        if (!archived) {
            alarmScheduler.scheduleReminder(updated)
        }
        return updated.title
    }

    suspend fun markReminderDone(
        id: Long,
        overrideAmountMinor: Long? = null,
        overridePeriodCount: Int? = null,
        overridePeriodUnit: PeriodUnit? = null
    ): MarkDoneResult? {
        val now = System.currentTimeMillis()
        var previousReminder: PaymentReminder? = null
        var updatedReminder: PaymentReminder? = null
        var nextDueDate: LocalDate? = null

        database.withTransaction {
            val entity = reminderDao.getById(id) ?: return@withTransaction
            val domain = entity.toDomain()
            previousReminder = domain
            val resolvedAmountMinor = overrideAmountMinor?.takeIf { it > 0L } ?: domain.amountMinor
            val effectiveIntervalCount = if (domain.recurrence == RecurrenceType.PERIOD) {
                overridePeriodCount?.takeIf { it in 1..365 } ?: domain.recurrenceIntervalCount
            } else {
                domain.recurrenceIntervalCount
            }
            val effectiveIntervalUnit = if (domain.recurrence == RecurrenceType.PERIOD) {
                overridePeriodUnit ?: domain.recurrenceIntervalUnit
            } else {
                domain.recurrenceIntervalUnit
            }
            val totalInstallments = domain.installmentTotal?.takeIf { it >= 2 }
            val isInstallment = domain.paymentType == PaymentType.INSTALLMENT && totalInstallments != null
            val nextInstallmentPaid = if (isInstallment) {
                val paidBefore = (domain.installmentPaid ?: 0).coerceIn(0, totalInstallments!! - 1)
                paidBefore + 1
            } else {
                null
            }
            val isFinalInstallment = isInstallment &&
                nextInstallmentPaid != null &&
                nextInstallmentPaid >= totalInstallments!!

            nextDueDate = if (isFinalInstallment) {
                null
            } else {
                RecurrenceCalculator.nextDueDate(
                    currentDueDate = domain.dueDate,
                    recurrence = domain.recurrence,
                    anchorDayOfMonth = domain.anchorDayOfMonth,
                    intervalCount = effectiveIntervalCount,
                    intervalUnit = effectiveIntervalUnit
                )
            }

            historyDao.insert(
                PaymentHistoryEntity(
                    uid = UUID.randomUUID().toString(),
                    reminderId = domain.id,
                    reminderUid = domain.uid,
                    title = domain.title,
                    amountMinor = resolvedAmountMinor,
                    currencyCode = domain.currencyCode,
                    dueDateEpochDay = domain.dueDate.toEpochDay(),
                    paidAtEpochMillis = now,
                    note = domain.note,
                    recurrence = domain.recurrence.name,
                    recurrenceIntervalCount = effectiveIntervalCount,
                    recurrenceIntervalUnit = effectiveIntervalUnit.name,
                    paymentType = domain.paymentType.name,
                    categoryUid = domain.categoryUid,
                    badgeIconKey = domain.badgeIconKey,
                    badgeText = domain.badgeText,
                    badgeColorArgb = domain.badgeColorArgb,
                    installmentPaid = nextInstallmentPaid,
                    installmentTotal = if (isInstallment) totalInstallments else null,
                    subscriptionForm = domain.subscriptionForm.name,
                    familyMemberCount = domain.familyMemberCount.coerceIn(2, 20),
                    familySplitMode = domain.familySplitMode.name,
                    familyMembersJson = if (domain.subscriptionForm == SubscriptionForm.FAMILY) {
                        FamilyShareCodec.encode(domain.familyMembers)
                    } else {
                        "[]"
                    },
                    previousDueDateEpochDay = domain.dueDate.toEpochDay(),
                    nextDueDateAfterPaymentEpochDay = nextDueDate?.toEpochDay()
                )
            )

            val targetDate = nextDueDate
            if (targetDate != null) {
                val updatedRecurringAmount = if (
                    !domain.isVariableAmount &&
                    domain.recurrence == RecurrenceType.PERIOD &&
                    overrideAmountMinor != null &&
                    overrideAmountMinor > 0L
                ) {
                    overrideAmountMinor
                } else {
                    domain.amountMinor
                }
                val advanced = domain.copy(
                    dueDate = targetDate,
                    amountMinor = updatedRecurringAmount,
                    recurrenceIntervalCount = effectiveIntervalCount,
                    recurrenceIntervalUnit = effectiveIntervalUnit,
                    installmentPaid = nextInstallmentPaid ?: domain.installmentPaid,
                    updatedAtEpochMillis = now
                )
                reminderDao.update(advanced.toEntity())
                updatedReminder = advanced
            } else {
                reminderDao.deleteById(domain.id)
            }
        }

        val completed = previousReminder ?: return null
        alarmScheduler.cancelReminder(completed.id, completed.remindDaysBefore)
        updatedReminder?.let { alarmScheduler.scheduleReminder(it) }

        return MarkDoneResult(
            title = completed.title,
            advancedToDate = nextDueDate
        )
    }

    suspend fun updateHistoryPaymentDetails(
        id: Long,
        amountMinor: Long,
        paidAtEpochMillis: Long
    ) {
        if (id <= 0L || amountMinor <= 0L || paidAtEpochMillis <= 0L) return
        if (paidAtEpochMillis > System.currentTimeMillis() + 60_000L) return
        historyDao.updatePaymentDetails(
            id = id,
            amountMinor = amountMinor,
            paidAtEpochMillis = paidAtEpochMillis
        )
    }

    suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun deleteHistoryItems(ids: Set<Long>) {
        if (ids.isEmpty()) return
        historyDao.deleteByIds(ids.toList())
    }

    suspend fun snoozeReminder(id: Long, newDueDate: LocalDate): SnoozeResult? {
        var oldRemindDays: List<Int> = emptyList()
        var updatedReminder: PaymentReminder? = null
        database.withTransaction {
            val entity = reminderDao.getById(id) ?: return@withTransaction
            val domain = entity.toDomain()
            oldRemindDays = domain.remindDaysBefore
            val updated = domain.copy(
                dueDate = newDueDate,
                updatedAtEpochMillis = System.currentTimeMillis()
            )
            reminderDao.update(updated.toEntity())
            updatedReminder = updated
        }
        val finalReminder = updatedReminder ?: return null
        alarmScheduler.cancelReminder(finalReminder.id, oldRemindDays)
        if (!finalReminder.isArchived) {
            alarmScheduler.scheduleReminder(finalReminder)
        }
        return SnoozeResult(
            title = finalReminder.title,
            newDueDate = newDueDate
        )
    }

    suspend fun undoHistoryPayment(historyId: Long): UndoPaymentResult {
        val now = System.currentTimeMillis()
        val settings = settingsRepository.getCurrentSettings()
        var outcome: UndoPaymentResult = UndoPaymentResult.NotFound
        var restoredReminderToSchedule: PaymentReminder? = null
        var previousRemindDaysToCancel: Pair<Long, List<Int>>? = null

        database.withTransaction {
            val historyEntity = historyDao.getById(historyId) ?: return@withTransaction
            val item = historyEntity.toDomain()
            val allHistory = historyDao.getAll().map { it.toDomain() }

            val samePaymentHistory = allHistory.filter { other ->
                other.id != item.id && when {
                    !item.reminderUid.isNullOrBlank() && !other.reminderUid.isNullOrBlank() ->
                        other.reminderUid == item.reminderUid
                    item.reminderId != null && other.reminderId != null ->
                        other.reminderId == item.reminderId
                    else -> false
                }
            }

            val hasNewerPayment = samePaymentHistory.any { other ->
                other.paidAtEpochMillis > item.paidAtEpochMillis ||
                    (other.paidAtEpochMillis == item.paidAtEpochMillis && other.id > item.id) ||
                    other.dueDate.isAfter(item.dueDate)
            }
            if (hasNewerPayment) {
                outcome = UndoPaymentResult.BlockedByNewerPayment(item.title)
                return@withTransaction
            }

            val restoredDueDate = item.previousDueDate ?: item.dueDate
            val existingEntity = item.reminderUid?.takeIf { it.isNotBlank() }?.let { reminderDao.getByUid(it) }
                ?: item.reminderId?.let { reminderDao.getById(it) }

            val finalReminder = if (existingEntity != null) {
                val existing = existingEntity.toDomain()
                previousRemindDaysToCancel = existing.id to existing.remindDaysBefore
                val restoredInstallmentPaid = if (
                    existing.paymentType == PaymentType.INSTALLMENT && existing.installmentPaid != null
                ) {
                    (existing.installmentPaid - 1).coerceAtLeast(0)
                } else {
                    existing.installmentPaid
                }
                val updated = existing.copy(
                    dueDate = restoredDueDate,
                    installmentPaid = restoredInstallmentPaid,
                    isArchived = false,
                    updatedAtEpochMillis = now
                )
                reminderDao.update(updated.toEntity())
                updated
            } else {
                val recreatedInstallmentPaid = if (item.paymentType == PaymentType.INSTALLMENT) {
                    item.installmentPaid?.let { (it - 1).coerceAtLeast(0) } ?: 0
                } else {
                    null
                }
                val recreated = PaymentReminder(
                    id = 0L,
                    uid = item.reminderUid?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
                    title = item.title,
                    amountMinor = item.amountMinor,
                    currencyCode = item.currencyCode,
                    dueDate = restoredDueDate,
                    notifyHour = settings.defaultNotifyHour,
                    notifyMinute = settings.defaultNotifyMinute,
                    recurrence = item.recurrence,
                    recurrenceIntervalCount = item.recurrenceIntervalCount,
                    recurrenceIntervalUnit = item.recurrenceIntervalUnit,
                    remindDaysBefore = ReminderConstants.DEFAULT_REMIND_DAYS,
                    note = item.note,
                    paymentType = item.paymentType,
                    categoryUid = item.categoryUid,
                    badgeIconKey = item.badgeIconKey,
                    badgeText = item.badgeText,
                    badgeColorArgb = item.badgeColorArgb,
                    isArchived = false,
                    installmentPaid = recreatedInstallmentPaid,
                    installmentTotal = item.installmentTotal,
                    subscriptionForm = item.subscriptionForm,
                    familyMemberCount = item.familyMemberCount,
                    familySplitMode = item.familySplitMode,
                    familyMembers = item.familyMembers,
                    anchorDayOfMonth = restoredDueDate.dayOfMonth,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
                val insertedId = reminderDao.insert(recreated.toEntity())
                recreated.copy(id = insertedId)
            }

            historyDao.deleteById(item.id)
            restoredReminderToSchedule = finalReminder
            outcome = UndoPaymentResult.Restored(
                title = finalReminder.title,
                restoredDueDate = restoredDueDate
            )
        }

        previousRemindDaysToCancel?.let { (oldId, oldDays) ->
            alarmScheduler.cancelReminder(oldId, oldDays)
        }
        restoredReminderToSchedule?.let { alarmScheduler.scheduleReminder(it) }
        return outcome
    }

    suspend fun clearHistory() {
        historyDao.deleteAll()
    }

    suspend fun fullReset(options: ResetOptions = ResetOptions()) {
        if (!options.hasAnySelected) return
        if (options.reminders) {
            val allReminders = reminderDao.getAllIncludingArchived().map { it.toDomain() }
            allReminders.forEach { reminder ->
                alarmScheduler.cancelReminder(reminder.id, reminder.remindDaysBefore)
            }
        }
        database.withTransaction {
            if (options.categories) {
                if (!options.reminders || !options.history) {
                    val builtInUids = BuiltInCategory.entries.mapTo(HashSet()) { it.uid }
                    categoryDao.getAll()
                        .map { it.uid }
                        .filterNot { it in builtInUids }
                        .forEach { uid ->
                            if (!options.reminders) {
                                reminderDao.reassignCategory(
                                    oldCategoryUid = uid,
                                    targetCategoryUid = BuiltInCategory.OTHER.uid
                                )
                            }
                            if (!options.history) {
                                historyDao.reassignCategory(
                                    oldCategoryUid = uid,
                                    targetCategoryUid = BuiltInCategory.OTHER.uid
                                )
                            }
                        }
                }
                categoryDao.deleteAll()
            }
            if (options.reminders) {
                reminderDao.deleteAll()
            }
            if (options.history) {
                historyDao.deleteAll()
            }
        }
        if (options.settings) {
            settingsRepository.resetAllSettings()
            if (!options.reminders) {
                rescheduleAllReminders()
            }
        }
    }

    suspend fun rescheduleAllReminders() {
        val all = reminderDao.getAll().map { it.toDomain() }
        all.forEach { reminder ->
            alarmScheduler.cancelReminder(reminder.id, reminder.remindDaysBefore)
            if (!reminder.isArchived) {
                alarmScheduler.scheduleReminder(reminder)
            }
        }
    }

    suspend fun exportBackupJson(): String {
        val currentReminders = reminderDao.getAllIncludingArchived().map { it.toDomain() }
        val currentHistory = historyDao.getAll().map { it.toDomain() }
        val currentCategories = categoryDao.getAll().map { it.toDomain() }
        val currentSettings = settingsRepository.getCurrentSettings()
        return BackupSerializer.encode(
            reminders = currentReminders,
            history = currentHistory,
            settings = currentSettings,
            categories = currentCategories
        )
    }

    suspend fun importBackupJson(rawJson: String, mode: ImportMode): Result<ImportSummary> {
        val decoded = BackupSerializer.decode(rawJson).getOrElse { error ->
            return Result.failure(error)
        }

        val now = System.currentTimeMillis()
        var insertedReminders = emptyList<PaymentReminder>()
        var insertedHistoryCount = 0
        val builtInUids = BuiltInCategory.entries.mapTo(HashSet()) { it.uid }

        when (mode) {
            ImportMode.REPLACE -> {
                val oldReminders = reminderDao.getAllIncludingArchived().map { it.toDomain() }
                oldReminders.forEach { old ->
                    alarmScheduler.cancelReminder(old.id, old.remindDaysBefore)
                }

                database.withTransaction {
                    categoryDao.deleteAll()
                    reminderDao.deleteAll()
                    historyDao.deleteAll()

                    val customCategories = decoded.categories
                        .filterNot { it.uid in builtInUids }
                        .map { it.toEntity() }
                    categoryDao.insertAll(customCategories)

                    val validCategoryUids = builtInUids + customCategories.map { it.uid }

                    val reminderEntities = decoded.reminders.map { reminder ->
                        reminder.copy(
                            id = 0L,
                            uid = reminder.uid.ifBlank { UUID.randomUUID().toString() },
                            categoryUid = reminder.categoryUid.takeIf { it in validCategoryUids } ?: BuiltInCategory.OTHER.uid,
                            createdAtEpochMillis = if (reminder.createdAtEpochMillis > 0L) reminder.createdAtEpochMillis else now,
                            updatedAtEpochMillis = now
                        ).toEntity()
                    }
                    val newIds = reminderDao.insertAll(reminderEntities)
                    insertedReminders = reminderEntities.zip(newIds).map { (entity, id) ->
                        entity.copy(id = id).toDomain()
                    }

                    val uidToNewId = insertedReminders.associate { it.uid to it.id }

                    val historyEntities = decoded.history.map { item ->
                        item.copy(
                            id = 0L,
                            uid = item.uid.ifBlank { UUID.randomUUID().toString() },
                            reminderId = item.reminderUid?.let(uidToNewId::get) ?: item.reminderId,
                            categoryUid = item.categoryUid.takeIf { it in validCategoryUids } ?: BuiltInCategory.OTHER.uid
                        ).toEntity()
                    }
                    historyDao.insertAll(historyEntities)
                    insertedHistoryCount = historyEntities.size
                }

                decoded.settings?.let { importedSettings ->
                    settingsRepository.applyBackupSettings(importedSettings)
                }
            }

            ImportMode.MERGE -> {
                database.withTransaction {
                    val existingCategories = categoryDao.getAll().mapTo(HashSet()) { it.uid }
                    val newCategories = decoded.categories
                        .filter { it.uid !in builtInUids && it.uid !in existingCategories }
                        .map { it.toEntity() }
                    categoryDao.insertAll(newCategories)

                    val validCategoryUids = builtInUids + existingCategories + newCategories.map { it.uid }

                    val existingUidToId = reminderDao.getAllIncludingArchived()
                        .associate { it.uid to it.id }
                        .toMutableMap()

                    val reminderEntities = decoded.reminders.map { reminder ->
                        val resolvedUid = reminder.uid.takeIf { it.isNotBlank() && !existingUidToId.containsKey(it) }
                            ?: UUID.randomUUID().toString()
                        reminder.copy(
                            id = 0L,
                            uid = resolvedUid,
                            categoryUid = reminder.categoryUid.takeIf { it in validCategoryUids } ?: BuiltInCategory.OTHER.uid,
                            createdAtEpochMillis = if (reminder.createdAtEpochMillis > 0L) reminder.createdAtEpochMillis else now,
                            updatedAtEpochMillis = now
                        ).toEntity()
                    }
                    val newIds = reminderDao.insertAll(reminderEntities)
                    insertedReminders = reminderEntities.zip(newIds).map { (entity, id) ->
                        entity.copy(id = id).toDomain()
                    }
                    insertedReminders.forEach { existingUidToId[it.uid] = it.id }

                    val existingKeys = historyDao.getAll().mapTo(HashSet()) { existing ->
                        HistoryDedupKey(
                            title = existing.title,
                            amountMinor = existing.amountMinor,
                            currencyCode = existing.currencyCode,
                            dueDateEpochDay = existing.dueDateEpochDay,
                            paidAtEpochMillis = existing.paidAtEpochMillis
                        )
                    }
                    val newHistoryEntities = decoded.history
                        .map { item ->
                            item.copy(
                                id = 0L,
                                uid = item.uid.ifBlank { UUID.randomUUID().toString() },
                                reminderId = item.reminderUid?.let(existingUidToId::get) ?: item.reminderId,
                                categoryUid = item.categoryUid.takeIf { it in validCategoryUids } ?: BuiltInCategory.OTHER.uid
                            ).toEntity()
                        }
                        .filter { candidate ->
                            existingKeys.add(
                                HistoryDedupKey(
                                    title = candidate.title,
                                    amountMinor = candidate.amountMinor,
                                    currencyCode = candidate.currencyCode,
                                    dueDateEpochDay = candidate.dueDateEpochDay,
                                    paidAtEpochMillis = candidate.paidAtEpochMillis
                                )
                            )
                        }
                    historyDao.insertAll(newHistoryEntities)
                    insertedHistoryCount = newHistoryEntities.size
                }
            }
        }

        insertedReminders.filterNot { it.isArchived }.forEach { alarmScheduler.scheduleReminder(it) }

        return Result.success(
            ImportSummary(
                importedRemindersCount = insertedReminders.size,
                importedHistoryCount = insertedHistoryCount,
                importedSettings = if (mode == ImportMode.REPLACE) decoded.settings else null
            )
        )
    }

    private data class HistoryDedupKey(
        val title: String,
        val amountMinor: Long,
        val currencyCode: String,
        val dueDateEpochDay: Long,
        val paidAtEpochMillis: Long
    )
}
