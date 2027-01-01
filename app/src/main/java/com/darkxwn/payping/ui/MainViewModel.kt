package com.darkxwn.payping.ui

import android.app.NotificationManager
import android.content.Context
import android.os.SystemClock
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darkxwn.payping.BuildConfig
import com.darkxwn.payping.PayPingApp
import com.darkxwn.payping.R
import com.darkxwn.payping.data.repository.ImportSummary
import com.darkxwn.payping.data.repository.MarkDoneResult
import com.darkxwn.payping.data.repository.ResetOptions
import com.darkxwn.payping.data.repository.SnoozeResult
import com.darkxwn.payping.data.repository.UndoPaymentResult
import com.darkxwn.payping.data.update.AppUpdateManager
import com.darkxwn.payping.domain.backup.ImportMode
import com.darkxwn.payping.domain.logic.GroupedReminders
import com.darkxwn.payping.domain.logic.ReminderPlanner
import com.darkxwn.payping.domain.logic.ReminderSummary
import com.darkxwn.payping.domain.model.AppFont
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.AppLockTimeout
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.domain.model.AppThemeMode
import com.darkxwn.payping.domain.model.BottomBarAnimationStyle
import com.darkxwn.payping.domain.model.BottomBarStyle
import com.darkxwn.payping.domain.model.HomeWidgetType
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.model.NotificationDoneActionMode
import com.darkxwn.payping.domain.model.PaletteStyle
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentHistory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.QuietHoursBehavior
import com.darkxwn.payping.domain.model.ScreenAnimationStyle
import com.darkxwn.payping.domain.update.AppReleaseInfo
import com.darkxwn.payping.domain.update.AppVersion
import com.darkxwn.payping.domain.update.ReleaseSelector
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class MainUiState(
    val today: LocalDate = LocalDate.now(),
    val settings: AppSettings = AppSettings(),
    val reminders: List<PaymentReminder> = emptyList(),
    val archivedReminders: List<PaymentReminder> = emptyList(),
    val groupedReminders: GroupedReminders = GroupedReminders(
        overdue = emptyList(),
        today = emptyList(),
        upcoming = emptyList(),
        later = emptyList()
    ),
    val summary: ReminderSummary = ReminderSummary(
        next7DaysTotals = emptyList(),
        endOfMonthTotals = emptyList(),
        overdueTotals = emptyList(),
        overdueCount = 0
    ),
    val history: List<PaymentHistory> = emptyList(),
    val customCategories: List<PaymentCategory> = emptyList(),
    val isSettingsLoaded: Boolean = false
)

sealed interface UiFeedbackEvent {
    data class MarkedDone(val result: MarkDoneResult) : UiFeedbackEvent
    data class Snoozed(val result: SnoozeResult) : UiFeedbackEvent
    data class HistoryUndone(val result: UndoPaymentResult) : UiFeedbackEvent
    data class Archived(val title: String, val archived: Boolean) : UiFeedbackEvent
    data object ExportSuccess : UiFeedbackEvent
    data object ExportError : UiFeedbackEvent
    data class ImportSuccess(val summary: ImportSummary) : UiFeedbackEvent
    data object ImportError : UiFeedbackEvent
    data object FullResetSuccess : UiFeedbackEvent
    data object SelectedResetSuccess : UiFeedbackEvent
}

data class UpdateUiState(
    val currentVersionName: String = BuildConfig.VERSION_NAME,
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val allReleases: List<AppReleaseInfo> = emptyList(),
    val availableReleases: List<AppReleaseInfo> = emptyList(),
    val selectedRelease: AppReleaseInfo? = null,
    val downloadedTagName: String? = null,
    val downloadedApkPath: String? = null,
    val isBannerDismissed: Boolean = false,
    val hasCompletedCheck: Boolean = false,
    val checkError: String? = null,
    val downloadError: String? = null
)

class PayPingViewModel(
    private val app: PayPingApp
) : ViewModel() {

    private val paymentRepository = app.container.paymentRepository
    private val settingsRepository = app.container.settingsRepository
    private val alarmScheduler = app.container.alarmScheduler

    private val todayFlow = MutableStateFlow(LocalDate.now())

    private val _events = MutableSharedFlow<UiFeedbackEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private val _isAppUnlocked = MutableStateFlow(false)
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private var hasAutoCheckedUpdates = false
    private var backgroundedAtElapsedMillis: Long? = null
    private var suppressNextBackgroundLock = false

    init {
        startMidnightTicker()
    }

    private fun startMidnightTicker() {
        viewModelScope.launch {
            while (isActive) {
                val zone = ZoneId.systemDefault()
                val now = ZonedDateTime.now(zone)
                val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(zone)
                val millisUntilMidnight = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
                delay(millisUntilMidnight + 250L)
                refreshToday()
            }
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        todayFlow,
        settingsRepository.settings.onEach { loadedSettings ->
            if (!loadedSettings.appLockEnabled) {
                _isAppUnlocked.value = true
            }
            applyReleaseFilter(_updateState.value.allReleases, loadedSettings.includePreReleases)
        },
        combine(paymentRepository.reminders, paymentRepository.archivedReminders) { active, archived ->
            active to archived
        },
        paymentRepository.history,
        paymentRepository.categories
    ) { today, settings, (reminders, archivedReminders), history, categories ->
        MainUiState(
            today = today,
            settings = settings,
            reminders = reminders,
            archivedReminders = archivedReminders,
            groupedReminders = ReminderPlanner.groupReminders(reminders, today),
            summary = ReminderPlanner.calculateSummary(
                reminders = reminders,
                today = today,
                defaultCurrencyCode = settings.defaultCurrencyCode
            ),
            history = history,
            customCategories = categories,
            isSettingsLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun suppressNextLock() {
        suppressNextBackgroundLock = true
    }

    fun onAppUnlockSucceeded() {
        _isAppUnlocked.value = true
    }

    fun onAppBackgrounded() {
        if (suppressNextBackgroundLock) {
            suppressNextBackgroundLock = false
            backgroundedAtElapsedMillis = null
            return
        }
        backgroundedAtElapsedMillis = SystemClock.elapsedRealtime()
    }

    fun onAppForegrounded() {
        val bgAt = backgroundedAtElapsedMillis ?: return
        backgroundedAtElapsedMillis = null
        val current = uiState.value
        if (!current.isSettingsLoaded || !current.settings.appLockEnabled) return
        val elapsed = SystemClock.elapsedRealtime() - bgAt
        if (elapsed >= current.settings.appLockTimeout.timeoutMillis) {
            _isAppUnlocked.value = false
        }
    }

    fun refreshToday() {
        val current = LocalDate.now()
        if (todayFlow.value != current) {
            todayFlow.value = current
        }
    }

    fun canScheduleExactAlarms(): Boolean = alarmScheduler.canScheduleExactAlarms()

    fun markDone(
        reminderId: Long,
        overrideAmountMinor: Long? = null,
        overridePeriodCount: Int? = null,
        overridePeriodUnit: PeriodUnit? = null
    ) {
        viewModelScope.launch {
            val result = paymentRepository.markReminderDone(
                id = reminderId,
                overrideAmountMinor = overrideAmountMinor,
                overridePeriodCount = overridePeriodCount,
                overridePeriodUnit = overridePeriodUnit
            )
            if (result != null) {
                _events.emit(UiFeedbackEvent.MarkedDone(result))
            }
        }
    }

    suspend fun loadReminder(id: Long): PaymentReminder? =
        paymentRepository.getReminder(id)

    fun saveReminder(reminder: PaymentReminder, onSaved: () -> Unit) {
        viewModelScope.launch {
            paymentRepository.upsertReminder(reminder)
            settingsRepository.recordRecentCurrency(reminder.currencyCode)
            onSaved()
        }
    }

    fun saveCategory(category: PaymentCategory) {
        viewModelScope.launch {
            paymentRepository.upsertCategory(category)
        }
    }

    fun deleteCategory(uid: String) {
        viewModelScope.launch {
            paymentRepository.deleteCategory(uid)
        }
    }

    fun deleteReminder(id: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            paymentRepository.deleteReminder(id)
            onDeleted()
        }
    }

    fun setReminderArchived(id: Long, archived: Boolean, onCompleted: () -> Unit = {}) {
        viewModelScope.launch {
            val title = paymentRepository.setReminderArchived(id, archived)
            if (title != null) {
                _events.emit(UiFeedbackEvent.Archived(title, archived))
            }
            onCompleted()
        }
    }

    fun updateHistoryItem(id: Long, amountMinor: Long, paidAtEpochMillis: Long) {
        viewModelScope.launch {
            paymentRepository.updateHistoryPaymentDetails(
                id = id,
                amountMinor = amountMinor,
                paidAtEpochMillis = paidAtEpochMillis
            )
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            paymentRepository.deleteHistoryItem(id)
        }
    }

    fun deleteHistoryItems(ids: Set<Long>) {
        viewModelScope.launch {
            paymentRepository.deleteHistoryItems(ids)
        }
    }

    fun snoozeReminder(id: Long, newDueDate: LocalDate) {
        viewModelScope.launch {
            val result = paymentRepository.snoozeReminder(id, newDueDate)
            if (result != null) {
                _events.emit(UiFeedbackEvent.Snoozed(result))
            }
        }
    }

    fun undoHistoryItem(historyId: Long) {
        viewModelScope.launch {
            val result = paymentRepository.undoHistoryPayment(historyId)
            if (result != UndoPaymentResult.NotFound) {
                _events.emit(UiFeedbackEvent.HistoryUndone(result))
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            paymentRepository.clearHistory()
        }
    }

    fun performFullReset(
        options: ResetOptions = ResetOptions(),
        onCompleted: () -> Unit = {}
    ) {
        if (!options.hasAnySelected) return
        viewModelScope.launch {
            paymentRepository.fullReset(options)
            if (options.reminders) {
                (app.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.cancelAll()
            }
            if (options.settings) {
                _isAppUnlocked.value = true
            }
            _events.emit(
                if (options.isFullReset) UiFeedbackEvent.FullResetSuccess
                else UiFeedbackEvent.SelectedResetSuccess
            )
            onCompleted()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
            AppCompatDelegate.setApplicationLocales(language.toLocaleListCompat())
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setPureBlack(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPureBlack(enabled)
        }
    }

    fun selectAccentColor(argb: Long) {
        viewModelScope.launch {
            settingsRepository.selectAccentColor(argb)
        }
    }

    fun selectWallpaperSeedColor() {
        viewModelScope.launch {
            settingsRepository.selectWallpaperSeedColor()
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setUseDynamicColor(enabled)
        }
    }

    fun setPaletteStyle(style: PaletteStyle) {
        viewModelScope.launch {
            settingsRepository.setPaletteStyle(style)
        }
    }

    fun addCustomAccentColor(argb: Long) {
        viewModelScope.launch {
            settingsRepository.addCustomAccentColor(argb)
        }
    }

    fun removeCustomAccentColor(argb: Long) {
        viewModelScope.launch {
            settingsRepository.removeCustomAccentColor(argb)
        }
    }

    fun setAppFont(font: AppFont) {
        viewModelScope.launch {
            settingsRepository.setAppFont(font)
        }
    }

    fun setUseSystemFontScale(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setUseSystemFontScale(enabled)
        }
    }

    fun setFontScalePercent(percent: Int) {
        viewModelScope.launch {
            settingsRepository.setFontScalePercent(percent)
        }
    }

    fun setBottomBarStyle(style: BottomBarStyle) {
        viewModelScope.launch {
            settingsRepository.setBottomBarStyle(style)
        }
    }

    fun setLiquidGlassLevel(level: LiquidGlassLevel) {
        viewModelScope.launch {
            settingsRepository.setLiquidGlassLevel(level)
        }
    }

    fun setScreenAnimationStyle(style: ScreenAnimationStyle) {
        viewModelScope.launch {
            settingsRepository.setScreenAnimationStyle(style)
        }
    }

    fun setBottomBarAnimationStyle(style: BottomBarAnimationStyle) {
        viewModelScope.launch {
            settingsRepository.setBottomBarAnimationStyle(style)
        }
    }

    fun setAnimationSpeedPercent(percent: Int) {
        viewModelScope.launch {
            settingsRepository.setAnimationSpeedPercent(percent)
        }
    }

    fun setDefaultCurrency(currencyCode: String) {
        viewModelScope.launch {
            settingsRepository.setDefaultCurrency(currencyCode)
        }
    }

    fun setNotificationDoneActionMode(mode: NotificationDoneActionMode) {
        viewModelScope.launch {
            settingsRepository.setNotificationDoneActionMode(mode)
        }
    }

    fun setDefaultNotifyTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setDefaultNotifyTime(hour, minute)
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursEnabled(enabled)
            paymentRepository.rescheduleAllReminders()
        }
    }

    fun setQuietHoursRange(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursRange(startHour, startMinute, endHour, endMinute)
            paymentRepository.rescheduleAllReminders()
        }
    }

    fun setQuietHoursBehavior(behavior: QuietHoursBehavior) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursBehavior(behavior)
            paymentRepository.rescheduleAllReminders()
        }
    }

    fun setQuietHoursOffsetMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursOffsetMinutes(minutes)
            paymentRepository.rescheduleAllReminders()
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        if (enabled) {
            _isAppUnlocked.value = true
        }
        viewModelScope.launch {
            settingsRepository.setAppLockEnabled(enabled)
        }
    }

    fun setAppLockTimeout(timeout: AppLockTimeout) {
        viewModelScope.launch {
            settingsRepository.setAppLockTimeout(timeout)
        }
    }

    fun setHideNotificationAmounts(hidden: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHideNotificationAmounts(hidden)
        }
    }

    fun setHomeWidgetOrder(order: List<HomeWidgetType>) {
        viewModelScope.launch {
            settingsRepository.setHomeWidgetOrder(order)
        }
    }

    fun setHomeWidgets(order: List<HomeWidgetType>, hidden: Set<HomeWidgetType>) {
        viewModelScope.launch {
            settingsRepository.setHomeWidgets(order, hidden)
        }
    }

    fun setIncludePreReleases(include: Boolean) {
        applyReleaseFilter(_updateState.value.allReleases, include, resetDismiss = true)
        viewModelScope.launch {
            settingsRepository.setIncludePreReleases(include)
        }
        if (_updateState.value.allReleases.isEmpty()) {
            checkForUpdates(manual = true)
        }
    }

    fun checkForUpdatesIfNeeded() {
        if (hasAutoCheckedUpdates) return
        hasAutoCheckedUpdates = true
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean = true) {
        if (_updateState.value.isChecking) return
        viewModelScope.launch {
            _updateState.update {
                it.copy(
                    isChecking = true,
                    hasCompletedCheck = if (manual) false else it.hasCompletedCheck,
                    checkError = null
                )
            }
            AppUpdateManager.fetchReleases()
                .onSuccess { releases ->
                    val includePre = uiState.value.settings.includePreReleases
                    val filtered = filterNewer(releases, includePre)
                    _updateState.update { state ->
                        val keptSelection = state.selectedRelease?.let { prev ->
                            filtered.firstOrNull { it.tagName == prev.tagName }
                        } ?: filtered.firstOrNull()
                        state.copy(
                            isChecking = false,
                            allReleases = releases,
                            availableReleases = filtered,
                            selectedRelease = keptSelection,
                            hasCompletedCheck = true,
                            checkError = null,
                            isBannerDismissed = if (manual) false else state.isBannerDismissed
                        )
                    }
                }
                .onFailure {
                    _updateState.update { state ->
                        state.copy(
                            isChecking = false,
                            checkError = if (manual) {
                                app.getString(R.string.update_check_failed)
                            } else {
                                state.checkError
                            }
                        )
                    }
                }
        }
    }

    fun selectUpdateRelease(tagName: String) {
        _updateState.update { state ->
            val match = state.availableReleases.firstOrNull { it.tagName == tagName } ?: return@update state
            state.copy(
                selectedRelease = match,
                downloadError = null
            )
        }
    }

    fun dismissUpdateBanner() {
        _updateState.update { it.copy(isBannerDismissed = true) }
    }

    fun downloadOrInstallUpdate(
        context: Context,
        onShowMessage: (String) -> Unit
    ) {
        val state = _updateState.value
        val target = state.selectedRelease ?: return
        if (state.isDownloading) return

        val readyApk = state.downloadedApkPath
            ?.takeIf { state.downloadedTagName == target.tagName }
            ?.let(::File)
            ?.takeIf { it.exists() && it.length() > 0L }

        if (readyApk != null) {
            installDownloadedApk(context, readyApk, onShowMessage)
            return
        }

        viewModelScope.launch {
            _updateState.update {
                it.copy(
                    isDownloading = true,
                    bytesDownloaded = 0L,
                    totalBytes = target.apkAsset.sizeBytes,
                    downloadError = null
                )
            }
            AppUpdateManager.downloadApk(
                context = context,
                release = target,
                onProgress = { downloaded, total ->
                    _updateState.update { current ->
                        current.copy(
                            bytesDownloaded = downloaded,
                            totalBytes = total
                        )
                    }
                }
            ).onSuccess { apkFile ->
                _updateState.update { current ->
                    current.copy(
                        isDownloading = false,
                        downloadedTagName = target.tagName,
                        downloadedApkPath = apkFile.absolutePath,
                        downloadError = null
                    )
                }
                installDownloadedApk(context, apkFile, onShowMessage)
            }.onFailure { err ->
                _updateState.update { current ->
                    current.copy(
                        isDownloading = false,
                        downloadError = err.message ?: context.getString(R.string.update_download_failed)
                    )
                }
            }
        }
    }

    private fun installDownloadedApk(
        context: Context,
        apkFile: File,
        onShowMessage: (String) -> Unit
    ) {
        suppressNextLock()
        if (!AppUpdateManager.canInstallPackages(context)) {
            onShowMessage(context.getString(R.string.update_install_permission_hint))
            AppUpdateManager.openInstallPermissionSettings(context)
            return
        }
        AppUpdateManager.launchApkInstaller(context, apkFile).onFailure {
            onShowMessage(context.getString(R.string.update_install_open_error))
        }
    }

    private fun applyReleaseFilter(
        releases: List<AppReleaseInfo>,
        includePreReleases: Boolean,
        resetDismiss: Boolean = false
    ) {
        if (releases.isEmpty()) return
        val filtered = filterNewer(releases, includePreReleases)
        _updateState.update { state ->
            val keptSelection = state.selectedRelease?.let { prev ->
                filtered.firstOrNull { it.tagName == prev.tagName }
            } ?: filtered.firstOrNull()
            state.copy(
                availableReleases = filtered,
                selectedRelease = keptSelection,
                isBannerDismissed = if (resetDismiss) false else state.isBannerDismissed
            )
        }
    }

    private fun filterNewer(
        releases: List<AppReleaseInfo>,
        includePreReleases: Boolean
    ): List<AppReleaseInfo> {
        val currentVersion = AppVersion.parse(BuildConfig.VERSION_NAME) ?: return emptyList()
        return ReleaseSelector.filterNewerReleases(
            releases = releases,
            currentVersion = currentVersion,
            includePreReleases = includePreReleases
        )
    }

    suspend fun buildExportBackupJson(): String =
        paymentRepository.exportBackupJson()

    fun notifyExportSuccess() {
        viewModelScope.launch {
            _events.emit(UiFeedbackEvent.ExportSuccess)
        }
    }

    fun notifyExportError() {
        viewModelScope.launch {
            _events.emit(UiFeedbackEvent.ExportError)
        }
    }

    fun importBackupJson(rawJson: String, mode: ImportMode) {
        viewModelScope.launch {
            paymentRepository.importBackupJson(rawJson, mode)
                .onSuccess { summary ->
                    summary.importedSettings?.let { imported ->
                        _isAppUnlocked.value = true
                        AppCompatDelegate.setApplicationLocales(
                            imported.language.toLocaleListCompat()
                        )
                    }
                    _events.emit(UiFeedbackEvent.ImportSuccess(summary))
                }
                .onFailure {
                    _events.emit(UiFeedbackEvent.ImportError)
                }
        }
    }

    class Factory(private val app: PayPingApp) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PayPingViewModel(app) as T
        }
    }
}

private fun AppLanguage.toLocaleListCompat(): LocaleListCompat =
    tag?.let(LocaleListCompat::forLanguageTags) ?: LocaleListCompat.getEmptyLocaleList()
