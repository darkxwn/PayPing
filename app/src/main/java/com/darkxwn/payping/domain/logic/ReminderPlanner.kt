package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentType
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

enum class ReminderBucket {
    OVERDUE,
    TODAY,
    UPCOMING,
    LATER
}

data class CurrencyTotal(
    val currencyCode: String,
    val totalMinor: Long
)

data class ReminderSummary(
    val next7DaysTotals: List<CurrencyTotal>,
    val endOfMonthTotals: List<CurrencyTotal>,
    val overdueTotals: List<CurrencyTotal>,
    val overdueCount: Int
)

data class SpentSummary(
    val last7DaysTotals: List<CurrencyTotal>,
    val thisMonthTotals: List<CurrencyTotal>
)

enum class ChartPeriod {
    WEEK,
    MONTH,
    HALF_YEAR,
    YEAR
}

data class DailyChartEntry(
    val date: LocalDate,
    val totalMinor: Long
)

data class DailyChartSummary(
    val currencyCode: String,
    val availableCurrencies: List<String>,
    val entries: List<DailyChartEntry>,
    val totalMinor: Long,
    val maxDailyMinor: Long
)

data class CategoryChartSlice(
    val categoryUid: String,
    val totalMinor: Long,
    val fraction: Float
)

data class CategoryChartSummary(
    val currencyCode: String,
    val availableCurrencies: List<String>,
    val slices: List<CategoryChartSlice>,
    val totalMinor: Long
)

enum class HistoryTimeBucket {
    THIS_WEEK,
    THIS_MONTH,
    OLDER
}

private data class ProjectedOccurrence(
    val date: LocalDate,
    val amountMinor: Long,
    val currencyCode: String,
    val categoryUid: String
)

data class GroupedReminders(
    val overdue: List<PaymentReminder>,
    val today: List<PaymentReminder>,
    val upcoming: List<PaymentReminder>,
    val later: List<PaymentReminder>
) {
    val isEmpty: Boolean
        get() = overdue.isEmpty() && today.isEmpty() && upcoming.isEmpty() && later.isEmpty()
}

object ReminderPlanner {
    private val chronologicalComparator = compareBy<PaymentReminder>(
        { it.dueDate },
        { it.notifyHour },
        { it.notifyMinute },
        { it.title.lowercase() }
    )

    fun classify(dueDate: LocalDate, today: LocalDate): ReminderBucket = when {
        dueDate.isBefore(today) -> ReminderBucket.OVERDUE
        dueDate.isEqual(today) -> ReminderBucket.TODAY
        !dueDate.isAfter(today.plusDays(7)) -> ReminderBucket.UPCOMING
        else -> ReminderBucket.LATER
    }

    fun groupReminders(
        reminders: List<PaymentReminder>,
        today: LocalDate
    ): GroupedReminders {
        val sorted = reminders.sortedWith(chronologicalComparator)
        val overdue = mutableListOf<PaymentReminder>()
        val todayList = mutableListOf<PaymentReminder>()
        val upcoming = mutableListOf<PaymentReminder>()
        val later = mutableListOf<PaymentReminder>()

        for (reminder in sorted) {
            when (classify(reminder.dueDate, today)) {
                ReminderBucket.OVERDUE -> overdue += reminder
                ReminderBucket.TODAY -> todayList += reminder
                ReminderBucket.UPCOMING -> upcoming += reminder
                ReminderBucket.LATER -> later += reminder
            }
        }

        return GroupedReminders(
            overdue = overdue,
            today = todayList,
            upcoming = upcoming,
            later = later
        )
    }

    /**
     * Aggregates unpaid amounts across currencies.
     * Unpaid overdue bills are included in both the 7-day and end-of-month required totals
     * so users see the full amount needed to cover obligations.
     */
    fun calculateSummary(
        reminders: List<PaymentReminder>,
        today: LocalDate,
        defaultCurrencyCode: String
    ): ReminderSummary {
        val sevenDayHorizon = today.plusDays(6)
        val monthEnd = YearMonth.from(today).atEndOfMonth()

        val overdueItems = reminders.filter { it.dueDate.isBefore(today) }
        val next7DaysItems = reminders.filter { !it.dueDate.isAfter(sevenDayHorizon) }
        val endOfMonthItems = reminders.filter { !it.dueDate.isAfter(monthEnd) }

        return ReminderSummary(
            next7DaysTotals = sumByCurrency(next7DaysItems, defaultCurrencyCode),
            endOfMonthTotals = sumByCurrency(endOfMonthItems, defaultCurrencyCode),
            overdueTotals = sumByCurrency(overdueItems, defaultCurrencyCode),
            overdueCount = overdueItems.size
        )
    }

    private fun sumByCurrency(
        items: List<PaymentReminder>,
        defaultCurrencyCode: String
    ): List<CurrencyTotal> {
        val nonZeroItems = items.filter { it.amountMinor > 0L }
        if (nonZeroItems.isEmpty()) return emptyList()
        return nonZeroItems
            .groupBy { it.currencyCode }
            .map { (currency, list) ->
                CurrencyTotal(
                    currencyCode = currency,
                    totalMinor = list.sumOf { it.amountMinor }
                )
            }
            .sortedWith(
                compareBy<CurrencyTotal> { !it.currencyCode.equals(defaultCurrencyCode, ignoreCase = true) }
                    .thenBy { it.currencyCode }
            )
    }

    fun buildDailyChart(
        reminders: List<PaymentReminder>,
        today: LocalDate,
        period: ChartPeriod,
        preferredCurrencyCode: String
    ): DailyChartSummary {
        val endDate = periodEndDate(today, period)
        val occurrences = projectPeriodOccurrences(reminders, today, endDate)
        val availableCurrencies = availableCurrenciesSorted(occurrences, preferredCurrencyCode)
        val activeCurrency = resolveActiveCurrency(availableCurrencies, preferredCurrencyCode)

        val daySums = occurrences
            .filter { it.currencyCode.equals(activeCurrency, ignoreCase = true) }
            .groupBy { it.date }
            .mapValues { (_, list) -> list.sumOf { it.amountMinor } }

        val entries = buildList {
            var day = today
            while (!day.isAfter(endDate)) {
                add(DailyChartEntry(date = day, totalMinor = daySums[day] ?: 0L))
                day = day.plusDays(1)
            }
        }
        val totalMinor = entries.sumOf { it.totalMinor }
        val maxDailyMinor = entries.maxOfOrNull { it.totalMinor } ?: 0L

        return DailyChartSummary(
            currencyCode = activeCurrency,
            availableCurrencies = availableCurrencies,
            entries = entries,
            totalMinor = totalMinor,
            maxDailyMinor = maxDailyMinor
        )
    }

    fun calculateSpentSummary(
        history: List<PaymentHistory>,
        today: LocalDate,
        defaultCurrencyCode: String
    ): SpentSummary {
        val last7Start = today.minusDays(6)
        val monthStart = today.withDayOfMonth(1)

        fun aggregate(start: LocalDate): List<CurrencyTotal> = history
            .filter { item ->
                item.amountMinor > 0L &&
                    !item.dueDate.isBefore(start) &&
                    !item.dueDate.isAfter(today)
            }
            .groupBy { it.currencyCode }
            .map { (code, items) -> CurrencyTotal(code, items.sumOf { it.amountMinor }) }
            .sortedWith(
                compareBy<CurrencyTotal> { !it.currencyCode.equals(defaultCurrencyCode, ignoreCase = true) }
                    .thenBy { it.currencyCode }
            )

        return SpentSummary(
            last7DaysTotals = aggregate(last7Start),
            thisMonthTotals = aggregate(monthStart)
        )
    }

    fun buildPastDailyChart(
        history: List<PaymentHistory>,
        today: LocalDate,
        period: ChartPeriod,
        preferredCurrencyCode: String,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DailyChartSummary {
        val startDate = pastPeriodStartDate(today, period)
        val filtered = history.mapNotNull { item ->
            if (item.amountMinor <= 0L) return@mapNotNull null
            val scheduledDate = item.dueDate
            if (scheduledDate.isBefore(startDate) || scheduledDate.isAfter(today)) {
                null
            } else {
                ProjectedOccurrence(
                    date = scheduledDate,
                    amountMinor = item.amountMinor,
                    currencyCode = item.currencyCode,
                    categoryUid = item.categoryUid
                )
            }
        }
        val availableCurrencies = availableCurrenciesSorted(filtered, preferredCurrencyCode)
        val activeCurrency = resolveActiveCurrency(availableCurrencies, preferredCurrencyCode)

        val daySums = filtered
            .filter { it.currencyCode.equals(activeCurrency, ignoreCase = true) }
            .groupBy { it.date }
            .mapValues { (_, list) -> list.sumOf { it.amountMinor } }

        val entries = buildList {
            var day = startDate
            while (!day.isAfter(today)) {
                add(DailyChartEntry(date = day, totalMinor = daySums[day] ?: 0L))
                day = day.plusDays(1)
            }
        }
        val totalMinor = entries.sumOf { it.totalMinor }
        val maxDailyMinor = entries.maxOfOrNull { it.totalMinor } ?: 0L

        return DailyChartSummary(
            currencyCode = activeCurrency,
            availableCurrencies = availableCurrencies,
            entries = entries,
            totalMinor = totalMinor,
            maxDailyMinor = maxDailyMinor
        )
    }

    fun buildCategoryChart(
        reminders: List<PaymentReminder>,
        today: LocalDate,
        period: ChartPeriod,
        preferredCurrencyCode: String
    ): CategoryChartSummary {
        val endDate = periodEndDate(today, period)
        val occurrences = projectPeriodOccurrences(reminders, today, endDate)
        val availableCurrencies = availableCurrenciesSorted(occurrences, preferredCurrencyCode)
        val activeCurrency = resolveActiveCurrency(availableCurrencies, preferredCurrencyCode)

        val byCategory = occurrences
            .filter { it.currencyCode.equals(activeCurrency, ignoreCase = true) }
            .groupBy { it.categoryUid }
            .map { (categoryUid, list) -> categoryUid to list.sumOf { it.amountMinor } }
            .sortedByDescending { it.second }

        val totalMinor = byCategory.sumOf { it.second }
        val safeTotal = totalMinor.coerceAtLeast(1L).toFloat()
        val slices = byCategory.map { (categoryUid, amount) ->
            CategoryChartSlice(
                categoryUid = categoryUid,
                totalMinor = amount,
                fraction = (amount.toFloat() / safeTotal).coerceIn(0f, 1f)
            )
        }

        return CategoryChartSummary(
            currencyCode = activeCurrency,
            availableCurrencies = availableCurrencies,
            slices = slices,
            totalMinor = totalMinor
        )
    }

    fun classifyHistoryTimeBucket(
        paidDate: LocalDate,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY
    ): HistoryTimeBucket {
        val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val monthStart = today.withDayOfMonth(1)
        return when {
            !paidDate.isBefore(weekStart) -> HistoryTimeBucket.THIS_WEEK
            !paidDate.isBefore(monthStart) -> HistoryTimeBucket.THIS_MONTH
            else -> HistoryTimeBucket.OLDER
        }
    }

    private fun periodEndDate(today: LocalDate, period: ChartPeriod): LocalDate = when (period) {
        ChartPeriod.WEEK -> today.plusDays(6)
        ChartPeriod.MONTH -> today.plusMonths(1).minusDays(1)
        ChartPeriod.HALF_YEAR -> today.plusMonths(6).minusDays(1)
        ChartPeriod.YEAR -> today.plusYears(1).minusDays(1)
    }

    private fun pastPeriodStartDate(today: LocalDate, period: ChartPeriod): LocalDate = when (period) {
        ChartPeriod.WEEK -> today.minusDays(6)
        ChartPeriod.MONTH -> today.minusMonths(1).plusDays(1)
        ChartPeriod.HALF_YEAR -> today.minusMonths(6).plusDays(1)
        ChartPeriod.YEAR -> today.minusYears(1).plusDays(1)
    }

    private fun availableCurrenciesSorted(
        occurrences: List<ProjectedOccurrence>,
        preferredCurrencyCode: String
    ): List<String> = occurrences
        .map { it.currencyCode }
        .distinct()
        .sortedWith(
            compareBy<String> { !it.equals(preferredCurrencyCode, ignoreCase = true) }
                .thenBy { it }
        )

    private fun resolveActiveCurrency(
        availableCurrencies: List<String>,
        preferredCurrencyCode: String
    ): String = availableCurrencies.firstOrNull {
        it.equals(preferredCurrencyCode, ignoreCase = true)
    } ?: availableCurrencies.firstOrNull() ?: preferredCurrencyCode

    private fun projectPeriodOccurrences(
        reminders: List<PaymentReminder>,
        today: LocalDate,
        endDate: LocalDate
    ): List<ProjectedOccurrence> {
        val result = mutableListOf<ProjectedOccurrence>()
        for (reminder in reminders) {
            if (reminder.isArchived || reminder.amountMinor <= 0L) continue
            val isInstallment = reminder.paymentType == PaymentType.INSTALLMENT &&
                reminder.installmentTotal != null &&
                reminder.installmentTotal >= 2
            var remaining = if (isInstallment) {
                (reminder.installmentTotal!! - (reminder.installmentPaid ?: 0)).coerceAtLeast(0)
            } else {
                Int.MAX_VALUE
            }
            if (remaining <= 0) continue

            var steps = 0
            val maxSteps = 400
            var cursor: LocalDate? = reminder.dueDate

            if (cursor != null && cursor.isBefore(today)) {
                result += ProjectedOccurrence(
                    date = today,
                    amountMinor = reminder.amountMinor,
                    currencyCode = reminder.currencyCode,
                    categoryUid = reminder.categoryUid
                )
                remaining--
                while (cursor != null && !cursor.isAfter(today) && steps++ < maxSteps) {
                    cursor = RecurrenceCalculator.nextDueDate(
                        currentDueDate = cursor,
                        recurrence = reminder.recurrence,
                        anchorDayOfMonth = reminder.anchorDayOfMonth,
                        intervalCount = reminder.recurrenceIntervalCount,
                        intervalUnit = reminder.recurrenceIntervalUnit
                    )
                }
            }

            while (cursor != null && !cursor.isAfter(endDate) && remaining > 0 && steps++ < maxSteps) {
                result += ProjectedOccurrence(
                    date = cursor,
                    amountMinor = reminder.amountMinor,
                    currencyCode = reminder.currencyCode,
                    categoryUid = reminder.categoryUid
                )
                remaining--
                cursor = RecurrenceCalculator.nextDueDate(
                    currentDueDate = cursor,
                    recurrence = reminder.recurrence,
                    anchorDayOfMonth = reminder.anchorDayOfMonth,
                    intervalCount = reminder.recurrenceIntervalCount,
                    intervalUnit = reminder.recurrenceIntervalUnit
                )
            }
        }
        return result
    }
}
