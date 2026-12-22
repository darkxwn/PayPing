package com.darkxwn.payping.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.SubscriptionForm
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

@Composable
fun paymentTypeLabel(paymentType: PaymentType): String = when (paymentType) {
    PaymentType.MANUAL -> stringResource(R.string.payment_type_manual)
    PaymentType.AUTO_DEBIT -> stringResource(R.string.payment_type_auto_debit)
    PaymentType.TRIAL -> stringResource(R.string.payment_type_trial)
    PaymentType.INSTALLMENT -> stringResource(R.string.payment_type_installment)
}

@Composable
fun subscriptionFormLabel(form: SubscriptionForm): String = when (form) {
    SubscriptionForm.PERSONAL -> stringResource(R.string.subscription_form_personal)
    SubscriptionForm.FAMILY -> stringResource(R.string.subscription_form_family)
}

@Composable
fun recurrenceLabel(recurrence: RecurrenceType): String = when (recurrence) {
    RecurrenceType.ONCE -> stringResource(R.string.recurrence_once)
    RecurrenceType.DAILY -> stringResource(R.string.recurrence_daily)
    RecurrenceType.WEEKLY -> stringResource(R.string.recurrence_weekly)
    RecurrenceType.MONTHLY -> stringResource(R.string.recurrence_monthly)
    RecurrenceType.YEARLY -> stringResource(R.string.recurrence_yearly)
    RecurrenceType.PERIOD -> stringResource(R.string.recurrence_period)
}

@Composable
fun periodDurationLabel(count: Int, unit: PeriodUnit): String {
    val safeCount = count.coerceAtLeast(1)
    return when (unit) {
        PeriodUnit.DAYS -> stringResource(R.string.period_display_days, safeCount)
        PeriodUnit.MONTHS -> stringResource(R.string.period_display_months, safeCount)
        PeriodUnit.YEARS -> if (safeCount == 1) {
            stringResource(R.string.period_display_year_one)
        } else {
            stringResource(R.string.period_display_years, safeCount)
        }
    }
}

@Composable
fun recurrenceDisplayLabel(
    recurrence: RecurrenceType,
    intervalCount: Int = 1,
    intervalUnit: PeriodUnit = PeriodUnit.MONTHS
): String = if (recurrence == RecurrenceType.PERIOD) {
    periodDurationLabel(intervalCount, intervalUnit)
} else {
    recurrenceLabel(recurrence)
}

@Composable
fun remindDayChipLabel(daysBefore: Int): String = if (daysBefore == 0) {
    stringResource(R.string.remind_chip_0)
} else {
    stringResource(R.string.remind_chip_n, daysBefore)
}

@Composable
fun remindDayFullLabel(daysBefore: Int): String = if (daysBefore == 0) {
    stringResource(R.string.remind_day_0)
} else {
    stringResource(R.string.remind_day_n, daysBefore)
}

private fun AppLanguage.toJavaLocale(): Locale =
    Locale(resolvedLocaleTag(resolveSystemLanguageTag()))

fun formatLocalDate(date: LocalDate, language: AppLanguage): String {
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(language.toJavaLocale())
    return date.format(formatter)
}

fun formatDateTimeMillis(epochMillis: Long, language: AppLanguage): String {
    val formatter = DateTimeFormatter
        .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(language.toJavaLocale())
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}
