package com.darkxwn.payping

import android.os.Build
import android.os.Bundle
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
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkxwn.payping.notifications.NotificationHelper
import com.darkxwn.payping.ui.PayPingAppScreen
import com.darkxwn.payping.ui.PayPingViewModel
import com.darkxwn.payping.ui.screens.AppLockScreen
import com.darkxwn.payping.ui.theme.PayPingTheme
import com.darkxwn.payping.ui.theme.isPayPingDarkTheme
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

class MainActivity : AppCompatActivity() {

    private val viewModel: PayPingViewModel by viewModels {
        PayPingViewModel.Factory(application as PayPingApp)
    }

    private var hasNotificationPermission by mutableStateOf(true)
    private var canScheduleExactAlarms by mutableStateOf(true)
    private var isRecentsBlurActive by mutableStateOf(false)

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
            val shouldBlurPreview = settings.hideRecentsPreview && (isRecentsBlurActive || isLocked)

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
                        val recentsHazeState = rememberHazeState()
                        val blurModifier = if (shouldBlurPreview && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(
                                radius = 28.dp,
                                edgeTreatment = BlurredEdgeTreatment.Rectangle
                            )
                        } else {
                            Modifier
                        }
                        val sourceModifier = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                            Modifier.hazeSource(state = recentsHazeState)
                        } else {
                            Modifier
                        }

                        if (hasBeenUnlockedOnce || !isLocked) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(sourceModifier)
                                    .then(blurModifier)
                            ) {
                                PayPingAppScreen(
                                    viewModel = viewModel,
                                    hasNotificationPermission = hasNotificationPermission,
                                    canScheduleExactAlarms = canScheduleExactAlarms,
                                    onPermissionResult = { refreshSystemStates() }
                                )
                            }
                        }

                        if (shouldBlurPreview && !isLocked) {
                            val veilAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.14f else 0.72f
                            val fallbackAlpha = 0.90f
                            val bg = MaterialTheme.colorScheme.background
                            val overlayModifier = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                Modifier.hazeEffect(
                                    state = recentsHazeState,
                                    style = HazeStyle(
                                        backgroundColor = Color.Transparent,
                                        tints = listOf(HazeTint(bg.copy(alpha = veilAlpha))),
                                        blurRadius = 24.dp,
                                        fallbackTint = HazeTint(bg.copy(alpha = fallbackAlpha))
                                    )
                                )
                            } else {
                                Modifier.background(bg.copy(alpha = veilAlpha))
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(overlayModifier)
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

    override fun onTopResumedActivityChanged(isTopResumedActivity: Boolean) {
        super.onTopResumedActivityChanged(isTopResumedActivity)
        isRecentsBlurActive = !isTopResumedActivity
    }

    override fun onResume() {
        super.onResume()
        isRecentsBlurActive = false
        viewModel.refreshToday()
        refreshSystemStates()
    }

    override fun onPause() {
        isRecentsBlurActive = true
        super.onPause()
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
