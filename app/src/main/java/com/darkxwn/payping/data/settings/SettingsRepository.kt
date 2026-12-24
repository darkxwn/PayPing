package com.darkxwn.payping.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.darkxwn.payping.domain.model.AnimationSpeedRange
import com.darkxwn.payping.domain.model.AppFont
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.AppLockTimeout
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.domain.model.AppThemeMode
import com.darkxwn.payping.domain.model.BaseAccentColor
import com.darkxwn.payping.domain.model.BottomBarAnimationStyle
import com.darkxwn.payping.domain.model.BottomBarStyle
import com.darkxwn.payping.domain.model.CurrencyCatalog
import com.darkxwn.payping.domain.model.CurrencyOption
import com.darkxwn.payping.domain.model.FontScaleRange
import com.darkxwn.payping.domain.model.HomeWidgetType
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.model.NotificationDoneActionMode
import com.darkxwn.payping.domain.model.PaletteStyle
import com.darkxwn.payping.domain.model.QuietHoursBehavior
import com.darkxwn.payping.domain.model.ReminderConstants
import com.darkxwn.payping.domain.model.ScreenAnimationStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "payping_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val USE_WALLPAPER_SEED_COLOR = booleanPreferencesKey("use_wallpaper_seed_color")
        val ACCENT_COLOR_ARGB = longPreferencesKey("accent_color_argb")
        val CUSTOM_ACCENT_COLORS = stringPreferencesKey("custom_accent_colors")
        val PALETTE_STYLE = stringPreferencesKey("palette_style")
        val APP_FONT = stringPreferencesKey("app_font")
        val USE_SYSTEM_FONT_SCALE = booleanPreferencesKey("use_system_font_scale")
        val FONT_SCALE_PERCENT = intPreferencesKey("font_scale_percent")
        val BOTTOM_BAR_STYLE = stringPreferencesKey("bottom_bar_style")
        val LIQUID_GLASS_LEVEL = stringPreferencesKey("liquid_glass_level")
        val SCREEN_ANIMATION_STYLE = stringPreferencesKey("screen_animation_style")
        val BOTTOM_BAR_ANIMATION_STYLE = stringPreferencesKey("bottom_bar_animation_style")
        val ANIMATION_SPEED_PERCENT = intPreferencesKey("animation_speed_percent")
        val DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
        val RECENT_CURRENCIES = stringPreferencesKey("recent_currencies")
        val NOTIFICATION_DONE_ACTION_MODE = stringPreferencesKey("notification_done_action_mode")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_TIMEOUT = stringPreferencesKey("app_lock_timeout")
        val HIDE_NOTIFICATION_AMOUNTS = booleanPreferencesKey("hide_notification_amounts")
        val INCLUDE_PRE_RELEASES = booleanPreferencesKey("include_pre_releases")
        val DEFAULT_NOTIFY_HOUR = intPreferencesKey("default_notify_hour")
        val DEFAULT_NOTIFY_MINUTE = intPreferencesKey("default_notify_minute")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START_HOUR = intPreferencesKey("quiet_hours_start_hour")
        val QUIET_HOURS_START_MINUTE = intPreferencesKey("quiet_hours_start_minute")
        val QUIET_HOURS_END_HOUR = intPreferencesKey("quiet_hours_end_hour")
        val QUIET_HOURS_END_MINUTE = intPreferencesKey("quiet_hours_end_minute")
        val QUIET_HOURS_BEHAVIOR = stringPreferencesKey("quiet_hours_behavior")
        val QUIET_HOURS_OFFSET_MINUTES = intPreferencesKey("quiet_hours_offset_minutes")
        val HOME_WIDGET_ORDER = stringPreferencesKey("home_widget_order")
        val HOME_HIDDEN_WIDGETS = stringPreferencesKey("home_hidden_widgets")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val language = AppLanguage.fromTag(prefs[Keys.LANGUAGE])
        val themeMode = enumOrDefault(prefs[Keys.THEME_MODE], AppThemeMode.SYSTEM)
        val pureBlack = prefs[Keys.PURE_BLACK] ?: false
        val useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: true
        val useWallpaperSeedColor = prefs[Keys.USE_WALLPAPER_SEED_COLOR] ?: false
        val accentColorArgb = prefs[Keys.ACCENT_COLOR_ARGB]?.let(BaseAccentColor::normalizeOpaqueArgb)
            ?: BaseAccentColor.DEFAULT_ARGB
        val customColors = decodeCustomColors(prefs[Keys.CUSTOM_ACCENT_COLORS])
        val paletteStyle = enumOrDefault(prefs[Keys.PALETTE_STYLE], PaletteStyle.VIBRANT)
        val appFont = enumOrDefault(prefs[Keys.APP_FONT], AppFont.SYSTEM)
        val useSystemFontScale = prefs[Keys.USE_SYSTEM_FONT_SCALE] ?: true
        val fontScalePercent = (prefs[Keys.FONT_SCALE_PERCENT] ?: 100).coerceIn(FontScaleRange.MIN_PERCENT, FontScaleRange.MAX_PERCENT)
        val bottomBarStyle = enumOrDefault(prefs[Keys.BOTTOM_BAR_STYLE], BottomBarStyle.PINNED)
        val liquidGlassLevel = enumOrDefault(prefs[Keys.LIQUID_GLASS_LEVEL], LiquidGlassLevel.NONE)
        val screenAnimationStyle = enumOrDefault(prefs[Keys.SCREEN_ANIMATION_STYLE], ScreenAnimationStyle.SLIDE)
        val bottomBarAnimationStyle = enumOrDefault(prefs[Keys.BOTTOM_BAR_ANIMATION_STYLE], BottomBarAnimationStyle.SLIDE)
        val animationSpeedPercent = AnimationSpeedRange.clamp(
            prefs[Keys.ANIMATION_SPEED_PERCENT] ?: AnimationSpeedRange.DEFAULT_PERCENT
        )
        val currency = CurrencyOption.fromCode(prefs[Keys.DEFAULT_CURRENCY]).code
        val recentCurrencies = decodeRecentCurrencies(prefs[Keys.RECENT_CURRENCIES])
        val notificationDoneActionMode = enumOrDefault(
            prefs[Keys.NOTIFICATION_DONE_ACTION_MODE],
            NotificationDoneActionMode.DUE_DAY_ONLY
        )
        val appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false
        val appLockTimeout = enumOrDefault(prefs[Keys.APP_LOCK_TIMEOUT], AppLockTimeout.IMMEDIATE)
        val hideNotificationAmounts = prefs[Keys.HIDE_NOTIFICATION_AMOUNTS] ?: false
        val includePreReleases = prefs[Keys.INCLUDE_PRE_RELEASES] ?: false
        val defaultNotifyHour = (prefs[Keys.DEFAULT_NOTIFY_HOUR] ?: ReminderConstants.DEFAULT_NOTIFY_HOUR).coerceIn(0, 23)
        val defaultNotifyMinute = (prefs[Keys.DEFAULT_NOTIFY_MINUTE] ?: ReminderConstants.DEFAULT_NOTIFY_MINUTE).coerceIn(0, 59)
        val quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: false
        val quietHoursStartHour = (prefs[Keys.QUIET_HOURS_START_HOUR] ?: 22).coerceIn(0, 23)
        val quietHoursStartMinute = (prefs[Keys.QUIET_HOURS_START_MINUTE] ?: 0).coerceIn(0, 59)
        val quietHoursEndHour = (prefs[Keys.QUIET_HOURS_END_HOUR] ?: 8).coerceIn(0, 23)
        val quietHoursEndMinute = (prefs[Keys.QUIET_HOURS_END_MINUTE] ?: 0).coerceIn(0, 59)
        val quietHoursBehavior = enumOrDefault(prefs[Keys.QUIET_HOURS_BEHAVIOR], QuietHoursBehavior.AFTER)
        val quietHoursOffsetMinutes = (prefs[Keys.QUIET_HOURS_OFFSET_MINUTES] ?: 0).coerceIn(0, 360)
        val homeWidgetOrder = HomeWidgetType.decode(prefs[Keys.HOME_WIDGET_ORDER])
        val homeHiddenWidgets = HomeWidgetType.decodeHiddenWithOptionalDefaults(
            rawOrder = prefs[Keys.HOME_WIDGET_ORDER],
            rawHidden = prefs[Keys.HOME_HIDDEN_WIDGETS]
        )

        AppSettings(
            language = language,
            themeMode = themeMode,
            pureBlack = pureBlack,
            useDynamicColor = useDynamicColor,
            useWallpaperSeedColor = useWallpaperSeedColor,
            accentColorArgb = accentColorArgb,
            customAccentColors = customColors,
            paletteStyle = paletteStyle,
            appFont = appFont,
            useSystemFontScale = useSystemFontScale,
            fontScalePercent = fontScalePercent,
            bottomBarStyle = bottomBarStyle,
            liquidGlassLevel = liquidGlassLevel,
            screenAnimationStyle = screenAnimationStyle,
            bottomBarAnimationStyle = bottomBarAnimationStyle,
            animationSpeedPercent = animationSpeedPercent,
            defaultCurrencyCode = currency,
            recentCurrencies = recentCurrencies,
            notificationDoneActionMode = notificationDoneActionMode,
            appLockEnabled = appLockEnabled,
            appLockTimeout = appLockTimeout,
            hideNotificationAmounts = hideNotificationAmounts,
            includePreReleases = includePreReleases,
            defaultNotifyHour = defaultNotifyHour,
            defaultNotifyMinute = defaultNotifyMinute,
            quietHoursEnabled = quietHoursEnabled,
            quietHoursStartHour = quietHoursStartHour,
            quietHoursStartMinute = quietHoursStartMinute,
            quietHoursEndHour = quietHoursEndHour,
            quietHoursEndMinute = quietHoursEndMinute,
            quietHoursBehavior = quietHoursBehavior,
            quietHoursOffsetMinutes = quietHoursOffsetMinutes,
            homeWidgetOrder = homeWidgetOrder,
            homeHiddenWidgets = homeHiddenWidgets
        )
    }

    suspend fun getCurrentSettings(): AppSettings = settings.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.tag ?: "system"
        }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun setPureBlack(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.PURE_BLACK] = enabled
        }
    }

    suspend fun selectAccentColor(argb: Long) {
        val normalized = BaseAccentColor.normalizeOpaqueArgb(argb)
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = false
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = false
            prefs[Keys.ACCENT_COLOR_ARGB] = normalized
        }
    }

    suspend fun selectWallpaperSeedColor() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = false
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = true
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setPaletteStyle(style: PaletteStyle) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.PALETTE_STYLE] = style.name
        }
    }

    suspend fun addCustomAccentColor(argb: Long) {
        val normalized = BaseAccentColor.normalizeOpaqueArgb(argb)
        context.settingsDataStore.edit { prefs ->
            val current = decodeCustomColors(prefs[Keys.CUSTOM_ACCENT_COLORS])
            val isBaseColor = BaseAccentColor.entries.any { it.argb == normalized }
            val updated = if (isBaseColor || normalized in current) current else current + normalized
            prefs[Keys.CUSTOM_ACCENT_COLORS] = encodeCustomColors(updated)
            prefs[Keys.USE_DYNAMIC_COLOR] = false
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = false
            prefs[Keys.ACCENT_COLOR_ARGB] = normalized
        }
    }

    suspend fun removeCustomAccentColor(argb: Long) {
        val normalized = BaseAccentColor.normalizeOpaqueArgb(argb)
        context.settingsDataStore.edit { prefs ->
            val current = decodeCustomColors(prefs[Keys.CUSTOM_ACCENT_COLORS])
            val updated = current.filterNot { it == normalized }
            prefs[Keys.CUSTOM_ACCENT_COLORS] = encodeCustomColors(updated)
            if (prefs[Keys.ACCENT_COLOR_ARGB] == normalized) {
                prefs[Keys.ACCENT_COLOR_ARGB] = BaseAccentColor.DEFAULT_ARGB
            }
        }
    }

    suspend fun setAppFont(font: AppFont) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.APP_FONT] = font.name
        }
    }

    suspend fun setUseSystemFontScale(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_SYSTEM_FONT_SCALE] = enabled
        }
    }

    suspend fun setFontScalePercent(percent: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE_PERCENT] = percent.coerceIn(FontScaleRange.MIN_PERCENT, FontScaleRange.MAX_PERCENT)
        }
    }

    suspend fun setBottomBarStyle(style: BottomBarStyle) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.BOTTOM_BAR_STYLE] = style.name
        }
    }

    suspend fun setLiquidGlassLevel(level: LiquidGlassLevel) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LIQUID_GLASS_LEVEL] = level.name
        }
    }

    suspend fun setScreenAnimationStyle(style: ScreenAnimationStyle) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SCREEN_ANIMATION_STYLE] = style.name
        }
    }

    suspend fun setBottomBarAnimationStyle(style: BottomBarAnimationStyle) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.BOTTOM_BAR_ANIMATION_STYLE] = style.name
        }
    }

    suspend fun setAnimationSpeedPercent(percent: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ANIMATION_SPEED_PERCENT] = AnimationSpeedRange.clamp(percent)
        }
    }

    suspend fun setDefaultCurrency(currencyCode: String) {
        val validCode = CurrencyOption.fromCode(currencyCode).code
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_CURRENCY] = validCode
        }
    }

    suspend fun setNotificationDoneActionMode(mode: NotificationDoneActionMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATION_DONE_ACTION_MODE] = mode.name
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setAppLockTimeout(timeout: AppLockTimeout) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_TIMEOUT] = timeout.name
        }
    }

    suspend fun setHideNotificationAmounts(hidden: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HIDE_NOTIFICATION_AMOUNTS] = hidden
        }
    }

    suspend fun setIncludePreReleases(include: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.INCLUDE_PRE_RELEASES] = include
        }
    }

    suspend fun setDefaultNotifyTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_NOTIFY_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.DEFAULT_NOTIFY_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_ENABLED] = enabled
        }
    }

    suspend fun setQuietHoursRange(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_START_HOUR] = startHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_START_MINUTE] = startMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_END_HOUR] = endHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_END_MINUTE] = endMinute.coerceIn(0, 59)
        }
    }

    suspend fun setQuietHoursBehavior(behavior: QuietHoursBehavior) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_BEHAVIOR] = behavior.name
        }
    }

    suspend fun setQuietHoursOffsetMinutes(minutes: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_OFFSET_MINUTES] = minutes.coerceIn(0, 360)
        }
    }

    suspend fun setHomeWidgetOrder(order: List<HomeWidgetType>) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HOME_WIDGET_ORDER] = HomeWidgetType.encode(order)
        }
    }

    suspend fun setHomeHiddenWidgets(hidden: Set<HomeWidgetType>) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HOME_HIDDEN_WIDGETS] = HomeWidgetType.encodeSet(hidden)
        }
    }

    suspend fun setHomeWidgets(order: List<HomeWidgetType>, hidden: Set<HomeWidgetType>) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HOME_WIDGET_ORDER] = HomeWidgetType.encode(order)
            prefs[Keys.HOME_HIDDEN_WIDGETS] = HomeWidgetType.encodeSet(hidden)
        }
    }

    suspend fun resetAllSettings() {
        context.settingsDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    suspend fun recordRecentCurrency(currencyCode: String) {
        val validCode = CurrencyOption.fromCode(currencyCode).code
        context.settingsDataStore.edit { prefs ->
            val current = decodeRecentCurrencies(prefs[Keys.RECENT_CURRENCIES])
            val updated = (listOf(validCode) + current.filterNot { it.equals(validCode, ignoreCase = true) })
                .take(3)
            prefs[Keys.RECENT_CURRENCIES] = updated.joinToString(",")
        }
    }

    suspend fun applyBackupSettings(imported: AppSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = imported.language.tag ?: "system"
            prefs[Keys.THEME_MODE] = imported.themeMode.name
            prefs[Keys.PURE_BLACK] = imported.pureBlack
            prefs[Keys.USE_DYNAMIC_COLOR] = imported.useDynamicColor
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = imported.useWallpaperSeedColor
            prefs[Keys.ACCENT_COLOR_ARGB] = BaseAccentColor.normalizeOpaqueArgb(imported.accentColorArgb)
            prefs[Keys.CUSTOM_ACCENT_COLORS] = encodeCustomColors(
                imported.customAccentColors.map(BaseAccentColor::normalizeOpaqueArgb).distinct()
            )
            prefs[Keys.PALETTE_STYLE] = imported.paletteStyle.name
            prefs[Keys.APP_FONT] = imported.appFont.name
            prefs[Keys.USE_SYSTEM_FONT_SCALE] = imported.useSystemFontScale
            prefs[Keys.FONT_SCALE_PERCENT] = imported.fontScalePercent.coerceIn(FontScaleRange.MIN_PERCENT, FontScaleRange.MAX_PERCENT)
            prefs[Keys.BOTTOM_BAR_STYLE] = imported.bottomBarStyle.name
            prefs[Keys.LIQUID_GLASS_LEVEL] = imported.liquidGlassLevel.name
            prefs[Keys.SCREEN_ANIMATION_STYLE] = imported.screenAnimationStyle.name
            prefs[Keys.BOTTOM_BAR_ANIMATION_STYLE] = imported.bottomBarAnimationStyle.name
            prefs[Keys.ANIMATION_SPEED_PERCENT] = AnimationSpeedRange.clamp(imported.animationSpeedPercent)
            prefs[Keys.DEFAULT_CURRENCY] = CurrencyOption.fromCode(imported.defaultCurrencyCode).code
            prefs[Keys.RECENT_CURRENCIES] = imported.recentCurrencies
                .filter(CurrencyCatalog::isSupported)
                .map { CurrencyOption.fromCode(it).code }
                .distinct()
                .take(3)
                .joinToString(",")
            prefs[Keys.NOTIFICATION_DONE_ACTION_MODE] = imported.notificationDoneActionMode.name
            prefs[Keys.APP_LOCK_ENABLED] = imported.appLockEnabled
            prefs[Keys.APP_LOCK_TIMEOUT] = imported.appLockTimeout.name
            prefs[Keys.HIDE_NOTIFICATION_AMOUNTS] = imported.hideNotificationAmounts
            prefs[Keys.INCLUDE_PRE_RELEASES] = imported.includePreReleases
            prefs[Keys.DEFAULT_NOTIFY_HOUR] = imported.defaultNotifyHour.coerceIn(0, 23)
            prefs[Keys.DEFAULT_NOTIFY_MINUTE] = imported.defaultNotifyMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_ENABLED] = imported.quietHoursEnabled
            prefs[Keys.QUIET_HOURS_START_HOUR] = imported.quietHoursStartHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_START_MINUTE] = imported.quietHoursStartMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_END_HOUR] = imported.quietHoursEndHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_END_MINUTE] = imported.quietHoursEndMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_BEHAVIOR] = imported.quietHoursBehavior.name
            prefs[Keys.QUIET_HOURS_OFFSET_MINUTES] = imported.quietHoursOffsetMinutes.coerceIn(0, 360)
            prefs[Keys.HOME_WIDGET_ORDER] = HomeWidgetType.encode(imported.homeWidgetOrder)
            prefs[Keys.HOME_HIDDEN_WIDGETS] = HomeWidgetType.encodeSet(imported.homeHiddenWidgets)
        }
    }

    private fun decodeRecentCurrencies(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(',')
            .map { it.trim().uppercase() }
            .filter(CurrencyCatalog::isSupported)
            .distinct()
            .take(3)
    }

    private fun decodeCustomColors(raw: String?): List<Long> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(',')
            .mapNotNull { token -> token.trim().toLongOrNull(16) }
            .map(BaseAccentColor::normalizeOpaqueArgb)
            .distinct()
    }

    private fun encodeCustomColors(colors: List<Long>): String =
        colors.joinToString(",") { (it and 0x00FFFFFFL).toString(16).padStart(6, '0') }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: default
    }
}
