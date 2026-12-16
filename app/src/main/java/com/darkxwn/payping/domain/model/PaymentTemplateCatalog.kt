package com.darkxwn.payping.domain.model

import android.content.Context
import com.darkxwn.payping.R
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
data class PaymentTemplate(
    val id: String,
    val titleRu: String,
    val titleEn: String,
    val subtitleRu: String = "",
    val subtitleEn: String = "",
    val amountMinor: Long = 0L,
    val currencyCode: String = CurrencyOption.RUB.code,
    val paymentType: String = PaymentType.MANUAL.name,
    val categoryUid: String = BuiltInCategory.OTHER.uid,
    val badgeIconKey: String? = null,
    val badgeColorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    val recurrence: String = RecurrenceType.MONTHLY.name,
    val recurrenceIntervalCount: Int = 1,
    val recurrenceIntervalUnit: String = PeriodUnit.MONTHS.name,
    val remindDaysBefore: List<Int> = ReminderConstants.DEFAULT_REMIND_DAYS,
    val isVariableAmount: Boolean = false,
    val serviceLink: String = "",
    val linkedAppPackage: String = ""
) {
    fun localizedTitle(languageTag: String): String =
        if (languageTag.equals("ru", ignoreCase = true)) titleRu else titleEn

    fun localizedSubtitle(languageTag: String): String =
        if (languageTag.equals("ru", ignoreCase = true)) subtitleRu else subtitleEn

    fun resolvedPaymentType(): PaymentType = PaymentType.fromRaw(paymentType)

    fun resolvedRecurrence(): RecurrenceType =
        RecurrenceType.entries.firstOrNull { it.name.equals(recurrence, ignoreCase = true) }
            ?: RecurrenceType.MONTHLY

    fun resolvedIntervalUnit(): PeriodUnit =
        PeriodUnit.entries.firstOrNull { it.name.equals(recurrenceIntervalUnit, ignoreCase = true) }
            ?: PeriodUnit.MONTHS

    fun resolvedServiceLink(): String =
        if (ServiceLinkUtils.isAppLink(serviceLink)) "" else serviceLink.trim()

    fun resolvedLinkedAppPackage(): String =
        linkedAppPackage.trim().ifEmpty { ServiceLinkUtils.extractPackageName(serviceLink).orEmpty() }

    fun matchesQuery(query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return titleRu.contains(q, ignoreCase = true) ||
            titleEn.contains(q, ignoreCase = true) ||
            subtitleRu.contains(q, ignoreCase = true) ||
            subtitleEn.contains(q, ignoreCase = true)
    }
}

object PaymentTemplateCatalog {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun parseJson(rawJson: String): List<PaymentTemplate> =
        json.decodeFromString(ListSerializer(PaymentTemplate.serializer()), rawJson)

    fun loadFromResources(context: Context): List<PaymentTemplate> = runCatching {
        context.resources.openRawResource(R.raw.payment_templates)
            .bufferedReader(Charsets.UTF_8)
            .use { parseJson(it.readText()) }
    }.getOrDefault(emptyList())

    fun findById(context: Context, templateId: String?): PaymentTemplate? {
        if (templateId.isNullOrBlank()) return null
        return loadFromResources(context).firstOrNull { it.id == templateId }
    }
}

object ServiceLinkUtils {
    const val APP_PREFIX = "app:"

    fun isAppLink(raw: String): Boolean =
        raw.trim().startsWith(APP_PREFIX, ignoreCase = true)

    fun extractPackageName(raw: String): String? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith(APP_PREFIX, ignoreCase = true)) return null
        return trimmed.substring(APP_PREFIX.length).trim().takeIf { it.isNotEmpty() }
    }

    fun encodeAppLink(packageName: String): String = "$APP_PREFIX${packageName.trim()}"

    fun normalizeWebUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || isAppLink(trimmed)) return trimmed
        return if ("://" in trimmed) trimmed else "https://$trimmed"
    }
}
