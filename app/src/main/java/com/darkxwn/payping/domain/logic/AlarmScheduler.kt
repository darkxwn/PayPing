package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.model.PaymentReminder

interface AlarmScheduler {
    suspend fun scheduleReminder(reminder: PaymentReminder)
    fun scheduleExactTrigger(reminderId: Long, daysBefore: Int, triggerAtEpochMillis: Long)
    fun cancelReminder(reminderId: Long, extraDaysBefore: List<Int> = emptyList())
    fun canScheduleExactAlarms(): Boolean
}
