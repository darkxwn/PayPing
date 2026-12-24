package com.darkxwn.payping.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

enum class RecurrenceType {
    ONCE,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
    PERIOD
}

enum class PeriodUnit {
    DAYS,
    MONTHS,
    YEARS
}

enum class SubscriptionForm {
    PERSONAL,
    FAMILY;

    companion object {
        fun fromRaw(raw: String?): SubscriptionForm =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PERSONAL
    }
}

enum class FamilySplitMode {
    AMOUNT,
    PERCENT;

    companion object {
        fun fromRaw(raw: String?): FamilySplitMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: AMOUNT
    }
}

@Serializable
data class FamilyShareMember(
    val name: String = "",
    val shareMinor: Long = 0L,
    val sharePercent: Double = 0.0
)

object FamilyShareCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(members: List<FamilyShareMember>): String =
        runCatching { json.encodeToString(members) }.getOrDefault("[]")

    fun decode(raw: String?): List<FamilyShareMember> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<FamilyShareMember>>(raw) }
            .getOrDefault(emptyList())
    }

    fun splitEquallyByAmount(totalMinor: Long, count: Int): List<Long> {
        val safeCount = count.coerceAtLeast(1)
        val safeTotal = totalMinor.coerceAtLeast(0L)
        val base = safeTotal / safeCount
        val remainder = (safeTotal % safeCount).toInt()
        return List(safeCount) { idx ->
            base + if (idx < remainder) 1L else 0L
        }
    }

    fun splitEquallyByPercent(count: Int): List<Double> {
        val safeCount = count.coerceAtLeast(1)
        val totalBasisPoints = 10_000 // 100.00%
        val baseBp = totalBasisPoints / safeCount
        val remainderBp = totalBasisPoints % safeCount
        return List(safeCount) { idx ->
            (baseBp + if (idx < remainderBp) 1 else 0) / 100.0
        }
    }

    fun formatPercent(percent: Double): String {
        val rounded = (percent * 100.0).roundToLong() / 100.0
        return if (rounded % 1.0 == 0.0) {
            "${rounded.toLong()}%"
        } else {
            val formatted = "%.2f".format(Locale.US, rounded).trimEnd('0').trimEnd('.')
            "$formatted%"
        }
    }
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class BottomBarStyle {
    PINNED,
    FLOATING
}

enum class LiquidGlassLevel {
    NONE,
    STANDARD,
    MAXIMUM
}

enum class ScreenAnimationStyle {
    NONE,
    SLIDE,
    FADE,
    SPRING
}

enum class BottomBarAnimationStyle {
    NONE,
    SLIDE,
    FADE,
    SPRING
}

object AnimationSpeedRange {
    const val MIN_PERCENT = 50
    const val MAX_PERCENT = 200
    const val DEFAULT_PERCENT = 100
    const val STEP_PERCENT = 25

    fun clamp(percent: Int): Int = percent.coerceIn(MIN_PERCENT, MAX_PERCENT)

    fun factor(percent: Int): Float = clamp(percent) / 100f

    fun formatMultiplier(percent: Int): String {
        val clamped = clamp(percent)
        return when {
            clamped % 100 == 0 -> "${clamped / 100}.0×"
            clamped % 10 == 0 -> "${clamped / 100}.${(clamped % 100) / 10}×"
            else -> "${clamped / 100}.${(clamped % 100).toString().padStart(2, '0')}×"
        }
    }
}

enum class NotificationDoneActionMode {
    DUE_DAY_ONLY,
    ALWAYS,
    NEVER
}

enum class AppLockTimeout(val timeoutMillis: Long) {
    IMMEDIATE(0L),
    ONE_MINUTE(60_000L),
    FIVE_MINUTES(300_000L),
    TEN_MINUTES(600_000L)
}

enum class AppFont {
    SYSTEM,
    ROBOTO,
    INTER,
    NUNITO_SANS
}

enum class PaletteStyle {
    VIBRANT,
    TINTED,
    SOFT,
    MONOCHROME
}

enum class BaseAccentColor(val argb: Long) {
    MATERIAL(0xFF6750A4L),
    EMERALD(0xFF0E7C66L),
    OCEAN(0xFF1565C0L),
    INDIGO(0xFF4F46E5L),
    AMBER(0xFFB45309L),
    ROSE(0xFFBE185DL),
    GRAPHITE(0xFF455A64L);

    companion object {
        const val DEFAULT_ARGB = 0xFF6750A4L

        fun normalizeOpaqueArgb(argb: Long): Long =
            0xFF000000L or (argb and 0x00FFFFFFL)

        fun formatHex(argb: Long): String =
            "#%06X".format(Locale.US, (argb and 0x00FFFFFFL))

        fun parseHex(raw: String): Long? {
            val clean = raw.trim().removePrefix("#")
            if (clean.length != 6) return null
            val rgb = clean.toLongOrNull(16) ?: return null
            return 0xFF000000L or rgb
        }
    }
}

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    RU("ru"),
    EN("en");

    fun resolvedLocaleTag(systemLanguageTag: String = Locale.getDefault().language): String {
        if (tag != null) return tag
        return if (systemLanguageTag.equals("ru", ignoreCase = true)) "ru" else "en"
    }

    companion object {
        fun fromTag(tag: String?): AppLanguage = when {
            tag.isNullOrBlank() || tag.equals("system", ignoreCase = true) -> SYSTEM
            tag.equals("ru", ignoreCase = true) -> RU
            tag.equals("en", ignoreCase = true) -> EN
            else -> SYSTEM
        }
    }
}

object ReminderConstants {
    val SUPPORTED_REMIND_DAYS = listOf(0, 1, 2, 3, 5, 7, 14)
    val DEFAULT_REMIND_DAYS = listOf(0, 1, 3)
    const val DEFAULT_NOTIFY_HOUR = 10
    const val DEFAULT_NOTIFY_MINUTE = 0
}

data class PaymentReminder(
    val id: Long = 0L,
    val uid: String = UUID.randomUUID().toString(),
    val title: String,
    val amountMinor: Long,
    val currencyCode: String,
    val dueDate: LocalDate,
    val notifyHour: Int,
    val notifyMinute: Int,
    val recurrence: RecurrenceType,
    val remindDaysBefore: List<Int>,
    val note: String = "",
    val paymentType: PaymentType = PaymentType.MANUAL,
    val categoryUid: String = BuiltInCategory.OTHER.uid,
    val badgeIconKey: String? = null,
    val badgeText: String? = null,
    val badgeColorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    val isArchived: Boolean = false,
    val isVariableAmount: Boolean = false,
    val serviceLink: String = "",
    val linkedAppPackage: String = "",
    val recurrenceIntervalCount: Int = 1,
    val recurrenceIntervalUnit: PeriodUnit = PeriodUnit.MONTHS,
    val installmentPaid: Int? = null,
    val installmentTotal: Int? = null,
    val subscriptionForm: SubscriptionForm = SubscriptionForm.PERSONAL,
    val familyMemberCount: Int = 2,
    val familySplitMode: FamilySplitMode = FamilySplitMode.AMOUNT,
    val familyMembers: List<FamilyShareMember> = emptyList(),
    val anchorDayOfMonth: Int = dueDate.dayOfMonth,
    val createdAtEpochMillis: Long = 0L,
    val updatedAtEpochMillis: Long = 0L
)

data class PaymentHistory(
    val id: Long = 0L,
    val uid: String = UUID.randomUUID().toString(),
    val reminderId: Long?,
    val reminderUid: String? = null,
    val title: String,
    val amountMinor: Long,
    val currencyCode: String,
    val dueDate: LocalDate,
    val paidAtEpochMillis: Long,
    val note: String = "",
    val recurrence: RecurrenceType = RecurrenceType.ONCE,
    val recurrenceIntervalCount: Int = 1,
    val recurrenceIntervalUnit: PeriodUnit = PeriodUnit.MONTHS,
    val paymentType: PaymentType = PaymentType.MANUAL,
    val categoryUid: String = BuiltInCategory.OTHER.uid,
    val badgeIconKey: String? = null,
    val badgeText: String? = null,
    val badgeColorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    val installmentPaid: Int? = null,
    val installmentTotal: Int? = null,
    val subscriptionForm: SubscriptionForm = SubscriptionForm.PERSONAL,
    val familyMemberCount: Int = 2,
    val familySplitMode: FamilySplitMode = FamilySplitMode.AMOUNT,
    val familyMembers: List<FamilyShareMember> = emptyList(),
    val previousDueDate: LocalDate? = null,
    val nextDueDateAfterPayment: LocalDate? = null,
    val rateToUsd: Double? = null
)

object FontScaleRange {
    const val MIN_PERCENT = 80
    const val MAX_PERCENT = 120
    const val STEP_PERCENT = 5

    fun clamp(percent: Int): Int = percent.coerceIn(MIN_PERCENT, MAX_PERCENT)
}

enum class QuietHoursBehavior {
    AFTER,
    BEFORE
}

enum class HomeWidgetType {
    SUMMARY,
    CALENDAR,
    DAILY_CHART,
    PAST_DAILY_CHART,
    CATEGORY_CHART,
    PAST_SUMMARY,
    UPCOMING_LIST;

    companion object {
        val DEFAULT_OPTIONAL: Set<HomeWidgetType> = setOf(
            PAST_SUMMARY,
            UPCOMING_LIST
        )

        val DEFAULT_ORDER: List<HomeWidgetType> = listOf(
            SUMMARY,
            CALENDAR,
            DAILY_CHART,
            PAST_DAILY_CHART,
            CATEGORY_CHART,
            PAST_SUMMARY,
            UPCOMING_LIST
        )

        fun normalizeOrder(order: List<HomeWidgetType>): List<HomeWidgetType> {
            val validDistinct = order.distinct()
            val missing = DEFAULT_ORDER.filterNot { it in validDistinct }
            return validDistinct + missing
        }

        fun encode(order: List<HomeWidgetType>): String =
            normalizeOrder(order).joinToString(",") { it.name }

        fun decode(raw: String?): List<HomeWidgetType> {
            if (raw.isNullOrBlank()) return DEFAULT_ORDER
            val parsed = raw.split(',')
                .mapNotNull { token ->
                    val trimmed = token.trim()
                    entries.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
                }
            return normalizeOrder(parsed)
        }

        fun encodeSet(hidden: Set<HomeWidgetType>): String =
            DEFAULT_ORDER.filter { it in hidden }.joinToString(",") { it.name }

        fun decodeSet(raw: String?): Set<HomeWidgetType> {
            if (raw.isNullOrBlank()) return emptySet()
            return raw.split(',')
                .mapNotNull { token ->
                    val trimmed = token.trim()
                    entries.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
                }
                .toSet()
        }

        fun decodeHiddenWithOptionalDefaults(
            rawOrder: String?,
            rawHidden: String?
        ): Set<HomeWidgetType> {
            val savedHidden = decodeSet(rawHidden)
            val presentInOrder = if (rawOrder.isNullOrBlank()) {
                emptySet()
            } else {
                rawOrder.split(',')
                    .mapNotNull { token ->
                        val trimmed = token.trim()
                        entries.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
                    }
                    .toSet()
            }
            val missingOptional = DEFAULT_OPTIONAL.filterNot { it in presentInOrder }.toSet()
            return savedHidden + missingOptional
        }
    }
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val useDynamicColor: Boolean = true,
    val useWallpaperSeedColor: Boolean = false,
    val accentColorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    val customAccentColors: List<Long> = emptyList(),
    val paletteStyle: PaletteStyle = PaletteStyle.VIBRANT,
    val appFont: AppFont = AppFont.SYSTEM,
    val useSystemFontScale: Boolean = true,
    val fontScalePercent: Int = 100,
    val bottomBarStyle: BottomBarStyle = BottomBarStyle.PINNED,
    val liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.NONE,
    val screenAnimationStyle: ScreenAnimationStyle = ScreenAnimationStyle.SLIDE,
    val bottomBarAnimationStyle: BottomBarAnimationStyle = BottomBarAnimationStyle.SLIDE,
    val animationSpeedPercent: Int = AnimationSpeedRange.DEFAULT_PERCENT,
    val defaultCurrencyCode: String = CurrencyOption.RUB.code,
    val recentCurrencies: List<String> = emptyList(),
    val notificationDoneActionMode: NotificationDoneActionMode = NotificationDoneActionMode.DUE_DAY_ONLY,
    val appLockEnabled: Boolean = false,
    val appLockTimeout: AppLockTimeout = AppLockTimeout.IMMEDIATE,
    val hideNotificationAmounts: Boolean = false,
    val includePreReleases: Boolean = false,
    val defaultNotifyHour: Int = ReminderConstants.DEFAULT_NOTIFY_HOUR,
    val defaultNotifyMinute: Int = ReminderConstants.DEFAULT_NOTIFY_MINUTE,
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 22,
    val quietHoursStartMinute: Int = 0,
    val quietHoursEndHour: Int = 8,
    val quietHoursEndMinute: Int = 0,
    val quietHoursBehavior: QuietHoursBehavior = QuietHoursBehavior.AFTER,
    val quietHoursOffsetMinutes: Int = 0,
    val homeWidgetOrder: List<HomeWidgetType> = HomeWidgetType.DEFAULT_ORDER,
    val homeHiddenWidgets: Set<HomeWidgetType> = HomeWidgetType.DEFAULT_OPTIONAL
)
