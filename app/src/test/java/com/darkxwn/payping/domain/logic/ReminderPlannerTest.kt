package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.QuietHoursBehavior
import com.darkxwn.payping.domain.model.RecurrenceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderPlannerTest {

    private val today = LocalDate.of(2026, 11, 25)

    private fun reminder(
        id: Long,
        title: String,
        amountMinor: Long,
        currency: String,
        dueDate: LocalDate,
        hour: Int = 10,
        minute: Int = 0
    ) = PaymentReminder(
        id = id,
        title = title,
        amountMinor = amountMinor,
        currencyCode = currency,
        dueDate = dueDate,
        notifyHour = hour,
        notifyMinute = minute,
        recurrence = RecurrenceType.MONTHLY,
        remindDaysBefore = listOf(0, 1, 3)
    )

    @Test
    fun groupReminders_partitionsAndSortsChronologically() {
        val items = listOf(
            reminder(1, "Later Rent", 50000_00, "RUB", LocalDate.of(2026, 12, 10)),
            reminder(2, "Upcoming Internet", 800_00, "RUB", LocalDate.of(2026, 11, 28)),
            reminder(3, "Today Late", 500_00, "RUB", today, hour = 18, minute = 0),
            reminder(4, "Today Early", 300_00, "RUB", today, hour = 9, minute = 0),
            reminder(5, "Overdue Sub", 199_00, "RUB", LocalDate.of(2026, 11, 23))
        )

        val grouped = ReminderPlanner.groupReminders(items, today)

        assertEquals(listOf(5L), grouped.overdue.map { it.id })
        assertEquals(listOf(4L, 3L), grouped.today.map { it.id })
        assertEquals(listOf(2L), grouped.upcoming.map { it.id })
        assertEquals(listOf(1L), grouped.later.map { it.id })
    }

    @Test
    fun calculateSummary_aggregates7DaysAndEndOfMonthPerCurrency() {
        val items = listOf(
            reminder(1, "Overdue", 1000_00, "RUB", LocalDate.of(2026, 11, 24)),
            reminder(2, "Today", 500_00, "RUB", LocalDate.of(2026, 11, 25)),
            reminder(3, "Day+4 USD", 20_00, "USD", LocalDate.of(2026, 11, 29)),
            reminder(4, "Day+6 (Dec 1)", 300_00, "RUB", LocalDate.of(2026, 12, 1)),
            reminder(5, "Day+8 (Dec 3)", 900_00, "RUB", LocalDate.of(2026, 12, 3))
        )

        val summary = ReminderPlanner.calculateSummary(items, today, defaultCurrencyCode = "RUB")

        // Next 7 days covers through Dec 1 (today..today+6) + overdue, excluding Dec 3.
        assertEquals(
            listOf(CurrencyTotal("RUB", 1800_00), CurrencyTotal("USD", 20_00)),
            summary.next7DaysTotals
        )
        // End of November covers Nov 24, Nov 25, Nov 29 (excluding Dec 1 and Dec 3).
        assertEquals(
            listOf(CurrencyTotal("RUB", 1500_00), CurrencyTotal("USD", 20_00)),
            summary.endOfMonthTotals
        )
        assertEquals(1, summary.overdueCount)
        assertEquals(listOf(CurrencyTotal("RUB", 1000_00)), summary.overdueTotals)
    }

    @Test
    fun calculateSummary_skipsZeroMinorVariableReminders() {
        val items = listOf(
            reminder(1, "Electricity", 0L, "RUB", today).copy(isVariableAmount = true),
            reminder(2, "Foreign variable", 0L, "USD", today).copy(isVariableAmount = true),
            reminder(3, "Internet", 800_00L, "RUB", today)
        )

        val summary = ReminderPlanner.calculateSummary(items, today, defaultCurrencyCode = "RUB")

        assertEquals(listOf(CurrencyTotal("RUB", 800_00L)), summary.next7DaysTotals)
        assertEquals(listOf(CurrencyTotal("RUB", 800_00L)), summary.endOfMonthTotals)
    }

    @Test
    fun computeFutureTriggers_skipsPastSlotsAndKeepsFutureOnes() {
        val zone = ZoneId.of("Europe/Moscow")
        val now = ZonedDateTime.of(2026, 11, 25, 11, 0, 0, 0, zone)
        val item = reminder(
            id = 42,
            title = "Phone",
            amountMinor = 650_00,
            currency = "RUB",
            dueDate = LocalDate.of(2026, 11, 26),
            hour = 10,
            minute = 0
        )

        val triggers = NotificationScheduleCalculator.computeFutureTriggers(item, now, zone)
        // daysBefore=3 -> Nov 23 10:00 (past)
        // daysBefore=1 -> Nov 25 10:00 (past vs 11:00)
        // daysBefore=0 -> Nov 26 10:00 (future)
        assertEquals(1, triggers.size)
        assertEquals(0, triggers.first().daysBefore)
    }

    @Test
    fun computeFutureTriggers_appliesQuietHoursAndOffset() {
        val zone = ZoneId.of("Europe/Moscow")
        val now = ZonedDateTime.of(2026, 11, 24, 9, 0, 0, 0, zone)
        val item = reminder(
            id = 7,
            title = "Rent",
            amountMinor = 30000_00,
            currency = "RUB",
            dueDate = LocalDate.of(2026, 11, 26),
            hour = 7,
            minute = 0
        ).copy(remindDaysBefore = listOf(0, 1))

        val afterPolicy = NotificationTimingPolicy(
            quietHoursEnabled = true,
            quietHoursStartHour = 22,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 8,
            quietHoursEndMinute = 30,
            quietHoursBehavior = QuietHoursBehavior.AFTER,
            quietHoursOffsetMinutes = 15
        )

        val triggers = NotificationScheduleCalculator.computeFutureTriggers(item, now, zone, afterPolicy)
        assertEquals(2, triggers.size)

        // daysBefore = 0 (Nov 26 07:00) falls inside 22:00..08:30 quiet hours -> 08:30 + 15m = 08:45
        assertEquals(
            ZonedDateTime.of(2026, 11, 26, 8, 45, 0, 0, zone).toInstant().toEpochMilli(),
            triggers[0].triggerAtEpochMillis
        )
        // daysBefore = 1 (Nov 25 07:00) falls inside quiet hours -> Nov 25 08:45 (not shifted to evening)
        assertEquals(
            ZonedDateTime.of(2026, 11, 25, 8, 45, 0, 0, zone).toInstant().toEpochMilli(),
            triggers[1].triggerAtEpochMillis
        )

        assertTrue(
            NotificationScheduleCalculator.isWithinQuietHours(
                ZonedDateTime.of(2026, 11, 25, 23, 0, 0, 0, zone),
                afterPolicy
            )
        )
        assertFalse(
            NotificationScheduleCalculator.isWithinQuietHours(
                ZonedDateTime.of(2026, 11, 26, 8, 30, 0, 0, zone),
                afterPolicy
            )
        )

        val beforeWithOffsetPolicy = NotificationTimingPolicy(
            quietHoursEnabled = true,
            quietHoursStartHour = 22,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 8,
            quietHoursEndMinute = 30,
            quietHoursBehavior = QuietHoursBehavior.BEFORE,
            quietHoursOffsetMinutes = 30
        )
        val beforeTriggers = NotificationScheduleCalculator.computeFutureTriggers(
            item,
            now,
            zone,
            beforeWithOffsetPolicy
        )
        assertEquals(2, beforeTriggers.size)
        // Nov 26 07:00 shifted 30 min before Nov 25 22:00 -> Nov 25 21:30
        assertEquals(
            ZonedDateTime.of(2026, 11, 25, 21, 30, 0, 0, zone).toInstant().toEpochMilli(),
            beforeTriggers[0].triggerAtEpochMillis
        )
    }

    @Test
    fun adjustForQuietHours_beforeBehavior_movesTriggerBeforeWindowStart() {
        val zone = ZoneId.of("Europe/Moscow")
        val overnightPolicy = NotificationTimingPolicy(
            quietHoursEnabled = true,
            quietHoursStartHour = 22,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 8,
            quietHoursEndMinute = 30,
            quietHoursBehavior = QuietHoursBehavior.BEFORE
        )
        // Morning time (after midnight, before 08:30) moves to previous evening 21:59
        val morningZdt = ZonedDateTime.of(2026, 11, 26, 7, 0, 0, 0, zone)
        val morningAdjusted = NotificationScheduleCalculator.adjustForQuietHours(morningZdt, overnightPolicy, zone)
        assertEquals(ZonedDateTime.of(2026, 11, 25, 21, 59, 0, 0, zone), morningAdjusted)
        assertFalse(NotificationScheduleCalculator.isWithinQuietHours(morningAdjusted, overnightPolicy))

        // Late-night time (23:15 on same night) moves to 21:59 same evening
        val nightZdt = ZonedDateTime.of(2026, 11, 25, 23, 15, 0, 0, zone)
        val nightAdjusted = NotificationScheduleCalculator.adjustForQuietHours(nightZdt, overnightPolicy, zone)
        assertEquals(ZonedDateTime.of(2026, 11, 25, 21, 59, 0, 0, zone), nightAdjusted)
        assertFalse(NotificationScheduleCalculator.isWithinQuietHours(nightAdjusted, overnightPolicy))

        // Daytime window (13:00..15:00) moves to 12:59 same day
        val daytimePolicy = NotificationTimingPolicy(
            quietHoursEnabled = true,
            quietHoursStartHour = 13,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 15,
            quietHoursEndMinute = 0,
            quietHoursBehavior = QuietHoursBehavior.BEFORE
        )
        val middayZdt = ZonedDateTime.of(2026, 11, 26, 14, 0, 0, 0, zone)
        val middayAdjusted = NotificationScheduleCalculator.adjustForQuietHours(middayZdt, daytimePolicy, zone)
        assertEquals(ZonedDateTime.of(2026, 11, 26, 12, 59, 0, 0, zone), middayAdjusted)
        assertFalse(NotificationScheduleCalculator.isWithinQuietHours(middayAdjusted, daytimePolicy))

        // computeFutureTriggers preserves BEFORE-adjusted trigger on the previous evening
        val now = ZonedDateTime.of(2026, 11, 25, 9, 0, 0, 0, zone)
        val item = reminder(
            id = 8,
            title = "Internet",
            amountMinor = 650_00,
            currency = "RUB",
            dueDate = LocalDate.of(2026, 11, 26),
            hour = 7,
            minute = 0
        ).copy(remindDaysBefore = listOf(0))
        val triggers = NotificationScheduleCalculator.computeFutureTriggers(item, now, zone, overnightPolicy)
        assertEquals(1, triggers.size)
        assertEquals(
            ZonedDateTime.of(2026, 11, 25, 21, 59, 0, 0, zone).toInstant().toEpochMilli(),
            triggers[0].triggerAtEpochMillis
        )
    }

    @Test
    fun buildDailyChart_projectsRecurringAndExcludesArchived() {
        val monthly = reminder(
            id = 1,
            title = "Rent",
            amountMinor = 1000_00,
            currency = "RUB",
            dueDate = LocalDate.of(2026, 11, 27)
        )
        val archived = reminder(
            id = 2,
            title = "Archived",
            amountMinor = 500_00,
            currency = "RUB",
            dueDate = LocalDate.of(2026, 11, 27)
        ).copy(isArchived = true)
        val once = reminder(
            id = 3,
            title = "Tax",
            amountMinor = 250_00,
            currency = "RUB",
            dueDate = LocalDate.of(2026, 11, 27)
        ).copy(recurrence = RecurrenceType.ONCE)

        val weekChart = ReminderPlanner.buildDailyChart(
            reminders = listOf(monthly, archived, once),
            today = today,
            period = ChartPeriod.WEEK,
            preferredCurrencyCode = "RUB"
        )
        assertEquals(7, weekChart.entries.size)
        assertEquals(1250_00L, weekChart.entries.first { it.date == LocalDate.of(2026, 11, 27) }.totalMinor)
        assertEquals(1250_00L, weekChart.totalMinor)

        val halfYearChart = ReminderPlanner.buildDailyChart(
            reminders = listOf(monthly, once),
            today = today,
            period = ChartPeriod.HALF_YEAR,
            preferredCurrencyCode = "RUB"
        )
        assertEquals(6 * 1000_00L + 250_00L, halfYearChart.totalMinor)
    }

    @Test
    fun buildPastDailyChart_aggregatesHistoryUpToToday() {
        val zone = ZoneId.of("Europe/Moscow")
        fun paidMillis(date: LocalDate): Long =
            date.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()

        val historyItems = listOf(
            PaymentHistory(
                id = 1,
                reminderId = 1,
                title = "Subscription",
                amountMinor = 399_00,
                currencyCode = "RUB",
                dueDate = today,
                paidAtEpochMillis = paidMillis(today)
            ),
            PaymentHistory(
                id = 2,
                reminderId = 2,
                title = "Internet",
                amountMinor = 700_00,
                currencyCode = "RUB",
                dueDate = today.minusDays(3),
                paidAtEpochMillis = paidMillis(today.minusDays(3))
            ),
            PaymentHistory(
                id = 3,
                reminderId = 3,
                title = "Old Rent",
                amountMinor = 25000_00,
                currencyCode = "RUB",
                dueDate = today.minusDays(20),
                paidAtEpochMillis = paidMillis(today.minusDays(20))
            ),
            PaymentHistory(
                id = 4,
                reminderId = 4,
                title = "Future anomaly",
                amountMinor = 999_00,
                currencyCode = "RUB",
                dueDate = today.plusDays(1),
                paidAtEpochMillis = paidMillis(today.plusDays(1))
            )
        )

        val weekChart = ReminderPlanner.buildPastDailyChart(
            history = historyItems,
            today = today,
            period = ChartPeriod.WEEK,
            preferredCurrencyCode = "RUB",
            zoneId = zone
        )
        assertEquals(7, weekChart.entries.size)
        assertEquals(today.minusDays(6), weekChart.entries.first().date)
        assertEquals(today, weekChart.entries.last().date)
        assertEquals(1099_00L, weekChart.totalMinor)
        assertEquals(399_00L, weekChart.entries.first { it.date == today }.totalMinor)
        assertEquals(700_00L, weekChart.entries.first { it.date == today.minusDays(3) }.totalMinor)

        val monthChart = ReminderPlanner.buildPastDailyChart(
            history = historyItems,
            today = today,
            period = ChartPeriod.MONTH,
            preferredCurrencyCode = "RUB",
            zoneId = zone
        )
        assertEquals(26099_00L, monthChart.totalMinor)
    }
}
