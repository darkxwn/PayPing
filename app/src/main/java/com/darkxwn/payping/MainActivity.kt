package com.darkxwn.payping

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkxwn.payping.notifications.NotificationHelper
import com.darkxwn.payping.ui.PayPingAppScreen
import com.darkxwn.payping.ui.PayPingViewModel
import com.darkxwn.payping.ui.screens.AppLockScreen
import com.darkxwn.payping.ui.theme.PayPingTheme
import com.darkxwn.payping.ui.theme.isPayPingDarkTheme

class MainActivity : AppCompatActivity() {

    private val viewModel: PayPingViewModel by viewModels {
        PayPingViewModel.Factory(application as PayPingApp)
    }

    private var hasNotificationPermission by mutableStateOf(true)
    private var canScheduleExactAlarms by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshSystemStates()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isAppUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()
            val settings = uiState.settings
            val useDark = isPayPingDarkTheme(settings.themeMode)
            val isLocked = uiState.isSettingsLoaded && settings.appLockEnabled && !isAppUnlocked
            val hideRecents = settings.hideRecentsPreview || isLocked

            DisposableEffect(useDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { useDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { useDark }
                )
                onDispose {}
            }

            DisposableEffect(hideRecents) {
                if (hideRecents) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                onDispose {}
            }

            PayPingTheme(
                themeMode = settings.themeMode,
                pureBlack = settings.pureBlack,
                useDynamicColor = settings.useDynamicColor,
                accentColorArgb = settings.accentColorArgb,
                paletteStyle = settings.paletteStyle,
                appFont = settings.appFont,
                useSystemFontScale = settings.useSystemFontScale,
                fontScalePercent = settings.fontScalePercent
            ) {
                var hasBeenUnlockedOnce by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(uiState.isSettingsLoaded, isLocked) {
                    if (uiState.isSettingsLoaded && !isLocked) {
                        hasBeenUnlockedOnce = true
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (!uiState.isSettingsLoaded) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                        )
                    } else {
                        if (hasBeenUnlockedOnce || !isLocked) {
                            PayPingAppScreen(
                                viewModel = viewModel,
                                hasNotificationPermission = hasNotificationPermission,
                                canScheduleExactAlarms = canScheduleExactAlarms,
                                onPermissionResult = { refreshSystemStates() }
                            )
                        }
                        if (isLocked) {
                            AppLockScreen(
                                onUnlocked = { viewModel.onAppUnlockSucceeded() },
                                onDeviceLockUnavailable = {
                                    viewModel.setAppLockEnabled(false)
                                    viewModel.onAppUnlockSucceeded()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForegrounded()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
        refreshSystemStates()
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            viewModel.onAppBackgrounded()
        }
        super.onStop()
    }

    private fun refreshSystemStates() {
        hasNotificationPermission = NotificationHelper.hasNotificationPermission(this)
        canScheduleExactAlarms = viewModel.canScheduleExactAlarms()
    }
}
