package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.QuietHoursBehavior
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class ScheduledTrigger(
    val reminderId: Long,
    val daysBefore: Int,
    val triggerAtEpochMillis: Long
)

data class NotificationTimingPolicy(
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 22,
    val quietHoursStartMinute: Int = 0,
    val quietHoursEndHour: Int = 8,
    val quietHoursEndMinute: Int = 0,
    val quietHoursBehavior: QuietHoursBehavior = QuietHoursBehavior.AFTER,
    val quietHoursOffsetMinutes: Int = 0
)

fun AppSettings.toNotificationTimingPolicy(): NotificationTimingPolicy = NotificationTimingPolicy(
    quietHoursEnabled = quietHoursEnabled,
    quietHoursStartHour = quietHoursStartHour,
    quietHoursStartMinute = quietHoursStartMinute,
    quietHoursEndHour = quietHoursEndHour,
    quietHoursEndMinute = quietHoursEndMinute,
    quietHoursBehavior = quietHoursBehavior,
    quietHoursOffsetMinutes = quietHoursOffsetMinutes
)

object NotificationScheduleCalculator {

    fun computeFutureTriggers(
        reminder: PaymentReminder,
        now: ZonedDateTime,
        zoneId: ZoneId,
        policy: NotificationTimingPolicy = NotificationTimingPolicy()
    ): List<ScheduledTrigger> {
        if (reminder.id <= 0L) return emptyList()
        val defaultTime = LocalTime.of(
            reminder.notifyHour.coerceIn(0, 23),
            reminder.notifyMinute.coerceIn(0, 59)
        )
        return reminder.remindDaysBefore
            .filter { it >= 0 }
            .distinct()
            .sorted()
            .mapNotNull { daysBefore ->
                val triggerDate = reminder.dueDate.minusDays(daysBefore.toLong())
                val rawZdt = ZonedDateTime.of(triggerDate, defaultTime, zoneId)
                val adjustedZdt = adjustForQuietHours(rawZdt, policy, zoneId)
                if (adjustedZdt.isAfter(now)) {
                    ScheduledTrigger(
                        reminderId = reminder.id,
                        daysBefore = daysBefore,
                        triggerAtEpochMillis = adjustedZdt.toInstant().toEpochMilli()
                    )
                } else {
                    null
                }
            }
    }

    fun isWithinQuietHours(
        zdt: ZonedDateTime,
        policy: NotificationTimingPolicy
    ): Boolean {
        if (!policy.quietHoursEnabled) return false
        val start = LocalTime.of(
            policy.quietHoursStartHour.coerceIn(0, 23),
            policy.quietHoursStartMinute.coerceIn(0, 59)
        )
        val end = LocalTime.of(
            policy.quietHoursEndHour.coerceIn(0, 23),
            policy.quietHoursEndMinute.coerceIn(0, 59)
        )
        if (start == end) return false
        val time = zdt.toLocalTime()
        return if (start.isAfter(end)) {
            !time.isBefore(start) || time.isBefore(end)
        } else {
            !time.isBefore(start) && time.isBefore(end)
        }
    }

    fun adjustForQuietHours(
        zdt: ZonedDateTime,
        policy: NotificationTimingPolicy,
        zoneId: ZoneId
    ): ZonedDateTime {
        if (!isWithinQuietHours(zdt, policy)) return zdt
        val start = LocalTime.of(
            policy.quietHoursStartHour.coerceIn(0, 23),
            policy.quietHoursStartMinute.coerceIn(0, 59)
        )
        val end = LocalTime.of(
            policy.quietHoursEndHour.coerceIn(0, 23),
            policy.quietHoursEndMinute.coerceIn(0, 59)
        )
        val time = zdt.toLocalTime()
        val offset = policy.quietHoursOffsetMinutes.coerceIn(0, 360)
        return if (policy.quietHoursBehavior == QuietHoursBehavior.BEFORE) {
            val startDate = if (start.isAfter(end) && time.isBefore(end)) {
                zdt.toLocalDate().minusDays(1)
            } else {
                zdt.toLocalDate()
            }
            val shiftMinutes = if (offset == 0) 1L else offset.toLong()
            ZonedDateTime.of(startDate, start, zoneId).minusMinutes(shiftMinutes)
        } else {
            val endDate = if (start.isAfter(end) && !time.isBefore(start)) {
                zdt.toLocalDate().plusDays(1)
            } else {
                zdt.toLocalDate()
            }
            ZonedDateTime.of(endDate, end, zoneId).plusMinutes(offset.toLong())
        }
    }

    fun previewAdjustedTime(
        quietHoursStartHour: Int,
        quietHoursStartMinute: Int,
        quietHoursEndHour: Int,
        quietHoursEndMinute: Int,
        behavior: QuietHoursBehavior,
        offsetMinutes: Int
    ): LocalTime {
        val clampedOffset = offsetMinutes.coerceIn(0, 360)
        return if (behavior == QuietHoursBehavior.BEFORE) {
            val start = LocalTime.of(
                quietHoursStartHour.coerceIn(0, 23),
                quietHoursStartMinute.coerceIn(0, 59)
            )
            val shift = if (clampedOffset == 0) 1L else clampedOffset.toLong()
            start.minusMinutes(shift)
        } else {
            val end = LocalTime.of(
                quietHoursEndHour.coerceIn(0, 23),
                quietHoursEndMinute.coerceIn(0, 59)
            )
            end.plusMinutes(clampedOffset.toLong())
        }
    }
}
