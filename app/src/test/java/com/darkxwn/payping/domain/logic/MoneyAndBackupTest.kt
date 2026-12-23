package com.darkxwn.payping.domain.logic

import com.darkxwn.payping.domain.backup.BackupSerializer
import com.darkxwn.payping.domain.model.AnimationSpeedRange
import com.darkxwn.payping.domain.model.AppFont
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.AppLockTimeout
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.domain.model.AppThemeMode
import com.darkxwn.payping.domain.model.BaseAccentColor
import com.darkxwn.payping.domain.model.BottomBarAnimationStyle
import com.darkxwn.payping.domain.model.BottomBarStyle
import com.darkxwn.payping.domain.model.BuiltInCategory
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.CurrencyCatalog
import com.darkxwn.payping.domain.model.FamilyShareCodec
import com.darkxwn.payping.domain.model.FamilyShareMember
import com.darkxwn.payping.domain.model.FamilySplitMode
import com.darkxwn.payping.domain.model.HomeWidgetType
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.model.NotificationDoneActionMode
import com.darkxwn.payping.domain.model.PaletteStyle
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.QuietHoursBehavior
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.ScreenAnimationStyle
import com.darkxwn.payping.domain.model.ServiceBadgeCatalog
import com.darkxwn.payping.domain.model.SubscriptionForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MoneyAndBackupTest {

    @Test
    fun moneyFormat_parsesAndFormatsCorrectly() {
        assertEquals(1500_00L, MoneyFormat.parseAmountToMinor("1 500"))
        assertEquals(1299_50L, MoneyFormat.parseAmountToMinor("1299,5"))
        assertEquals(99_05L, MoneyFormat.parseAmountToMinor("99.05"))
        assertNull(MoneyFormat.parseAmountToMinor("0"))
        assertNull(MoneyFormat.parseAmountToMinor("-10"))
        assertNull(MoneyFormat.parseAmountToMinor("12.345"))

        assertEquals("1 500 ₽", MoneyFormat.formatMinorAmount(1500_00L, "RUB"))
        assertEquals("1 299.50 $", MoneyFormat.formatMinorAmount(1299_50L, "USD"))
        assertEquals("1299.50", MoneyFormat.minorToEditableInput(1299_50L))
        assertEquals("1500", MoneyFormat.minorToEditableInput(1500_00L))

        // Zero-decimal currencies (JPY / KRW)
        assertEquals(1500L, MoneyFormat.parseAmountToMinor("1 500", "JPY"))
        assertNull(MoneyFormat.parseAmountToMinor("15.5", "JPY"))
        assertEquals("1 500 ¥", MoneyFormat.formatMinorAmount(1500L, "JPY"))
        assertEquals("1500", MoneyFormat.minorToEditableInput(1500L, "JPY"))
        assertEquals(0L, MoneyFormat.parseAmountToMinor("", "RUB", allowZero = true))
        assertEquals(0L, MoneyFormat.parseAmountToMinor("0", "RUB", allowZero = true))
        assertNull(MoneyFormat.parseAmountToMinor("-5", "RUB", allowZero = true))
        assertEquals("₺", CurrencyCatalog.fromCode("TRY").symbol)
        assertEquals("₾", CurrencyCatalog.fromCode("GEL").symbol)
    }

    @Test
    fun backupSerializer_roundTripPreservesData() {
        val customCategory = PaymentCategory(
            uid = "cat_custom_1",
            name = "Gaming",
            iconKey = "gaming",
            colorArgb = 0xFF6A1B9AL,
            isBuiltIn = false,
            sortOrder = 1,
            createdAtEpochMillis = 1795000000000L
        )
        val reminders = listOf(
            PaymentReminder(
                id = 7L,
                uid = "rem-rent-1",
                title = "Rent",
                amountMinor = 45000_00L,
                currencyCode = "RUB",
                dueDate = LocalDate.of(2026, 12, 1),
                notifyHour = 9,
                notifyMinute = 30,
                recurrence = RecurrenceType.MONTHLY,
                remindDaysBefore = listOf(0, 1, 3),
                note = "Sber *4321",
                paymentType = PaymentType.AUTO_DEBIT,
                categoryUid = customCategory.uid,
                badgeIconKey = "sber",
                badgeText = null,
                badgeColorArgb = 0xFF21A038L,
                anchorDayOfMonth = 1
            ),
            PaymentReminder(
                id = 8L,
                uid = "rem-util-1",
                title = "Utilities",
                amountMinor = 0L,
                currencyCode = "RUB",
                dueDate = LocalDate.of(2026, 12, 5),
                notifyHour = 10,
                notifyMinute = 0,
                recurrence = RecurrenceType.PERIOD,
                recurrenceIntervalCount = 6,
                recurrenceIntervalUnit = PeriodUnit.MONTHS,
                remindDaysBefore = listOf(0),
                isVariableAmount = true,
                serviceLink = "https://example.com/pay",
                linkedAppPackage = "com.example.app",
                paymentType = PaymentType.INSTALLMENT,
                installmentPaid = 3,
                installmentTotal = 5,
                subscriptionForm = SubscriptionForm.FAMILY,
                familyMemberCount = 3,
                familySplitMode = FamilySplitMode.PERCENT,
                familyMembers = listOf(
                    FamilyShareMember(name = "Я", sharePercent = 50.0),
                    FamilyShareMember(name = "Анна", sharePercent = 25.0),
                    FamilyShareMember(name = "Макс", sharePercent = 25.0)
                ),
                anchorDayOfMonth = 5
            )
        )
        val history = listOf(
            PaymentHistory(
                id = 3L,
                uid = "hist-rent-1",
                reminderId = 7L,
                reminderUid = "rem-rent-1",
                title = "Rent",
                amountMinor = 45000_00L,
                currencyCode = "RUB",
                dueDate = LocalDate.of(2026, 11, 1),
                paidAtEpochMillis = 1793520000000L,
                note = "Sber *4321",
                recurrence = RecurrenceType.MONTHLY,
                paymentType = PaymentType.INSTALLMENT,
                installmentPaid = 3,
                installmentTotal = 5,
                categoryUid = customCategory.uid,
                badgeIconKey = "sber",
                badgeText = null,
                badgeColorArgb = 0xFF21A038L,
                previousDueDate = LocalDate.of(2026, 11, 1),
                nextDueDateAfterPayment = LocalDate.of(2026, 12, 1)
            )
        )
        val settings = AppSettings(
            language = AppLanguage.SYSTEM,
            themeMode = AppThemeMode.DARK,
            pureBlack = true,
            useDynamicColor = false,
            accentColorArgb = 0xFF4F46E5L,
            customAccentColors = listOf(0xFF4F46E5L, 0xFF00BCD4L),
            paletteStyle = PaletteStyle.MONOCHROME,
            appFont = AppFont.NUNITO_SANS,
            useSystemFontScale = false,
            fontScalePercent = 120,
            bottomBarStyle = BottomBarStyle.FLOATING,
            liquidGlassLevel = LiquidGlassLevel.MAXIMUM,
            screenAnimationStyle = ScreenAnimationStyle.SPRING,
            bottomBarAnimationStyle = BottomBarAnimationStyle.FADE,
            animationSpeedPercent = 150,
            defaultCurrencyCode = "EUR",
            recentCurrencies = listOf("TRY", "USD", "RUB"),
            notificationDoneActionMode = NotificationDoneActionMode.ALWAYS,
            appLockEnabled = true,
            appLockTimeout = AppLockTimeout.FIVE_MINUTES,
            hideNotificationAmounts = true,
            includePreReleases = true,
            defaultNotifyHour = 18,
            defaultNotifyMinute = 45,
            quietHoursEnabled = true,
            quietHoursStartHour = 23,
            quietHoursStartMinute = 15,
            quietHoursEndHour = 7,
            quietHoursEndMinute = 30,
            quietHoursBehavior = QuietHoursBehavior.BEFORE,
            quietHoursOffsetMinutes = 45,
            homeWidgetOrder = listOf(
                HomeWidgetType.CALENDAR,
                HomeWidgetType.SUMMARY,
                HomeWidgetType.CATEGORY_CHART,
                HomeWidgetType.DAILY_CHART,
                HomeWidgetType.PAST_DAILY_CHART,
                HomeWidgetType.PAST_SUMMARY,
                HomeWidgetType.UPCOMING_LIST
            ),
            homeHiddenWidgets = setOf(HomeWidgetType.PAST_DAILY_CHART)
        )

        val encoded = BackupSerializer.encode(
            reminders = reminders,
            history = history,
            settings = settings,
            categories = listOf(customCategory),
            exportedAtEpochMillis = 1795600000000L
        )
        val decoded = BackupSerializer.decode(encoded).getOrThrow()

        assertEquals(settings, decoded.settings)
        assertEquals(1, decoded.categories.size)
        assertEquals(customCategory, decoded.categories[0])
        assertEquals(2, decoded.reminders.size)
        assertEquals("rem-rent-1", decoded.reminders[0].uid)
        assertEquals(PaymentType.AUTO_DEBIT, decoded.reminders[0].paymentType)
        assertEquals(customCategory.uid, decoded.reminders[0].categoryUid)
        assertEquals("sber", decoded.reminders[0].badgeIconKey)
        assertTrue(decoded.reminders[1].isVariableAmount)
        assertEquals(0L, decoded.reminders[1].amountMinor)
        assertEquals("https://example.com/pay", decoded.reminders[1].serviceLink)
        assertEquals("com.example.app", decoded.reminders[1].linkedAppPackage)
        assertEquals(RecurrenceType.PERIOD, decoded.reminders[1].recurrence)
        assertEquals(6, decoded.reminders[1].recurrenceIntervalCount)
        assertEquals(PeriodUnit.MONTHS, decoded.reminders[1].recurrenceIntervalUnit)
        assertEquals(PaymentType.INSTALLMENT, decoded.reminders[1].paymentType)
        assertEquals(3, decoded.reminders[1].installmentPaid)
        assertEquals(5, decoded.reminders[1].installmentTotal)
        assertEquals(SubscriptionForm.FAMILY, decoded.reminders[1].subscriptionForm)
        assertEquals(3, decoded.reminders[1].familyMemberCount)
        assertEquals(FamilySplitMode.PERCENT, decoded.reminders[1].familySplitMode)
        assertEquals(3, decoded.reminders[1].familyMembers.size)
        assertEquals("Анна", decoded.reminders[1].familyMembers[1].name)
        assertEquals(25.0, decoded.reminders[1].familyMembers[1].sharePercent, 0.001)
        assertEquals(1, decoded.history.size)
        assertEquals("rem-rent-1", decoded.history[0].reminderUid)
        assertEquals(PaymentType.INSTALLMENT, decoded.history[0].paymentType)
        assertEquals(3, decoded.history[0].installmentPaid)
        assertEquals(5, decoded.history[0].installmentTotal)
        assertEquals(LocalDate.of(2026, 12, 1), decoded.history[0].nextDueDateAfterPayment)
    }

    @Test
    fun badgesAndCategories_handleMonogramsEmojiAndFallback() {
        assertEquals("ЯП", ServiceBadgeCatalog.deriveMonogram("Яндекс Плюс", null))
        assertEquals("TE", ServiceBadgeCatalog.deriveMonogram("Telegram", null))
        assertEquals("🎬", ServiceBadgeCatalog.deriveMonogram("Cinema", "🎬"))
        assertEquals("🎬🎵", ServiceBadgeCatalog.deriveMonogram("Cinema", "🎬🎵🎮"))
        assertEquals("🎬К", ServiceBadgeCatalog.deriveMonogram("🎬 Кино", null))
        assertEquals(BuiltInCategory.SUBSCRIPTIONS.uid, CategoryCatalog.resolve("cat_subscriptions", emptyList(), "ru").uid)
        assertEquals(BuiltInCategory.OTHER.uid, CategoryCatalog.resolve("non_existent", emptyList(), "ru").uid)
    }

    @Test
    fun backupSerializer_decodesLegacySettingsDefaults() {
        val legacyJson = """
            {
              "schemaVersion": 1,
              "exportedAtEpochMillis": 1795600000000,
              "settings": {
                "language": "RU",
                "themeMode": "DARK",
                "defaultCurrencyCode": "USD"
              },
              "reminders": [],
              "history": []
            }
        """.trimIndent()

        val decoded = BackupSerializer.decode(legacyJson).getOrThrow()
        val settings = requireNotNull(decoded.settings)
        assertEquals(AppLanguage.RU, settings.language)
        assertEquals(AppThemeMode.DARK, settings.themeMode)
        assertEquals("USD", settings.defaultCurrencyCode)
        assertFalse(settings.pureBlack)
        assertTrue(settings.useDynamicColor)
        assertEquals(BaseAccentColor.DEFAULT_ARGB, settings.accentColorArgb)
        assertTrue(settings.customAccentColors.isEmpty())
        assertEquals(PaletteStyle.VIBRANT, settings.paletteStyle)
        assertEquals(NotificationDoneActionMode.DUE_DAY_ONLY, settings.notificationDoneActionMode)
        assertFalse(settings.appLockEnabled)
        assertEquals(AppLockTimeout.IMMEDIATE, settings.appLockTimeout)
        assertFalse(settings.hideNotificationAmounts)
        assertFalse(settings.includePreReleases)
        assertEquals(10, settings.defaultNotifyHour)
        assertEquals(0, settings.defaultNotifyMinute)
        assertFalse(settings.quietHoursEnabled)
        assertEquals(QuietHoursBehavior.AFTER, settings.quietHoursBehavior)
        assertEquals(0, settings.quietHoursOffsetMinutes)
        assertEquals(AppFont.SYSTEM, settings.appFont)
        assertEquals(BottomBarStyle.PINNED, settings.bottomBarStyle)
        assertEquals(LiquidGlassLevel.NONE, settings.liquidGlassLevel)
        assertEquals(ScreenAnimationStyle.SLIDE, settings.screenAnimationStyle)
        assertEquals(BottomBarAnimationStyle.SLIDE, settings.bottomBarAnimationStyle)
        assertEquals(AnimationSpeedRange.DEFAULT_PERCENT, settings.animationSpeedPercent)
        assertEquals("0.5×", AnimationSpeedRange.formatMultiplier(50))
        assertEquals("0.75×", AnimationSpeedRange.formatMultiplier(75))
        assertEquals("1.0×", AnimationSpeedRange.formatMultiplier(100))
        assertEquals("1.5×", AnimationSpeedRange.formatMultiplier(150))
        assertEquals("2.0×", AnimationSpeedRange.formatMultiplier(200))
        assertTrue(settings.useSystemFontScale)
        assertEquals(100, settings.fontScalePercent)
        assertEquals(HomeWidgetType.DEFAULT_ORDER, settings.homeWidgetOrder)
        assertEquals(HomeWidgetType.CALENDAR, settings.homeWidgetOrder[1])
    }

    @Test
    fun appLanguage_and_accentColorHelpers_workCorrectly() {
        assertEquals("ru", AppLanguage.SYSTEM.resolvedLocaleTag("ru"))
        assertEquals("en", AppLanguage.SYSTEM.resolvedLocaleTag("de"))
        assertEquals("ru", AppLanguage.RU.resolvedLocaleTag("en"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("system"))
        assertEquals(AppLanguage.EN, AppLanguage.fromTag("en"))

        assertEquals(0xFF4F46E5L, BaseAccentColor.parseHex("#4f46e5"))
        assertEquals(0xFF4F46E5L, BaseAccentColor.parseHex("4F46E5"))
        assertNull(BaseAccentColor.parseHex("bad"))
        assertEquals("#4F46E5", BaseAccentColor.formatHex(0x124F46E5L))
        assertEquals(AppFont.INTER, AppFont.valueOf("INTER"))
    }

    @Test
    fun backupSerializer_rejectsInvalidSchemaOrBlankTitle() {
        val badJson = """{"schemaVersion":99,"exportedAtEpochMillis":1,"reminders":[],"history":[]}"""
        assertTrue(BackupSerializer.decode(badJson).isFailure)

        val blankTitleJson = """
            {"schemaVersion":1,"exportedAtEpochMillis":1,"reminders":[
              {"title":"  ","amountMinor":100,"currencyCode":"RUB","dueDate":"2026-12-01","notifyHour":10,"notifyMinute":0,"recurrence":"ONCE"}
            ],"history":[]}
        """.trimIndent()
        assertTrue(BackupSerializer.decode(blankTitleJson).isFailure)
    }

    @Test
    fun homeWidgetOrder_normalizesAndEncodesCorrectly() {
        assertEquals(
            listOf(
                HomeWidgetType.SUMMARY,
                HomeWidgetType.CALENDAR,
                HomeWidgetType.DAILY_CHART,
                HomeWidgetType.PAST_DAILY_CHART,
                HomeWidgetType.CATEGORY_CHART,
                HomeWidgetType.PAST_SUMMARY,
                HomeWidgetType.UPCOMING_LIST
            ),
            HomeWidgetType.DEFAULT_ORDER
        )
        assertEquals(
            HomeWidgetType.DEFAULT_ORDER,
            HomeWidgetType.decode(null)
        )
        assertEquals(
            listOf(
                HomeWidgetType.CATEGORY_CHART,
                HomeWidgetType.SUMMARY,
                HomeWidgetType.CALENDAR,
                HomeWidgetType.DAILY_CHART,
                HomeWidgetType.PAST_DAILY_CHART,
                HomeWidgetType.PAST_SUMMARY,
                HomeWidgetType.UPCOMING_LIST
            ),
            HomeWidgetType.decode("CATEGORY_CHART,UNKNOWN,SUMMARY,CATEGORY_CHART")
        )
        assertEquals(
            setOf(HomeWidgetType.CALENDAR, HomeWidgetType.CATEGORY_CHART),
            HomeWidgetType.decodeSet("CALENDAR,UNKNOWN,CATEGORY_CHART")
        )
        assertEquals(
            setOf(HomeWidgetType.PAST_SUMMARY, HomeWidgetType.UPCOMING_LIST),
            HomeWidgetType.decodeHiddenWithOptionalDefaults(
                rawOrder = "SUMMARY,CALENDAR,DAILY_CHART,PAST_DAILY_CHART,CATEGORY_CHART",
                rawHidden = ""
            )
        )
    }

    @Test
    fun familyShareCodec_splitsEquallyAndRoundTrips() {
        val equalAmounts = FamilyShareCodec.splitEquallyByAmount(1000L, 3)
        assertEquals(listOf(334L, 333L, 333L), equalAmounts)
        assertEquals(1000L, equalAmounts.sum())

        val equalPercents = FamilyShareCodec.splitEquallyByPercent(3)
        assertEquals(100.0, equalPercents.sum(), 0.001)
        assertEquals("33.34%", FamilyShareCodec.formatPercent(equalPercents[0]))
        assertEquals("50%", FamilyShareCodec.formatPercent(50.0))

        val members = listOf(
            FamilyShareMember(name = "Alex", shareMinor = 500_00L, sharePercent = 50.0),
            FamilyShareMember(name = "Kate", shareMinor = 500_00L, sharePercent = 50.0)
        )
        val encoded = FamilyShareCodec.encode(members)
        assertEquals(members, FamilyShareCodec.decode(encoded))
    }
}
