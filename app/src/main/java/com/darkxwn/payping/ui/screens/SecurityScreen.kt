package com.darkxwn.payping.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.darkxwn.payping.R
import com.darkxwn.payping.data.repository.ResetOptions
import com.darkxwn.payping.domain.model.AppLockTimeout
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.ui.components.PayPingModalBottomSheet
import com.darkxwn.payping.ui.components.PayPingSegmentedControl
import com.darkxwn.payping.ui.components.PayPingSubmenuScreen
import com.darkxwn.payping.ui.security.AppLockHelper
import com.darkxwn.payping.ui.security.findFragmentActivity

@Composable
fun SecurityScreen(
    settings: AppSettings,
    onAppLockEnabledChange: (Boolean) -> Unit,
    onAppLockTimeoutChange: (AppLockTimeout) -> Unit,
    onHideNotificationAmountsChange: (Boolean) -> Unit,
    onFullReset: (ResetOptions) -> Unit,
    onShowMessage: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val unavailableMessage = stringResource(R.string.security_lock_unavailable)
    val promptTitle = stringResource(R.string.security_prompt_title)
    val promptEnableSubtitle = stringResource(R.string.security_prompt_enable_subtitle)
    val resetPromptTitle = stringResource(R.string.security_reset_auth_title)
    val resetPromptSubtitle = stringResource(R.string.security_reset_auth_subtitle)
    var resetConfirmStep by rememberSaveable { mutableIntStateOf(0) }

    fun toggleAppLock(enable: Boolean) {
        if (!enable) {
            onAppLockEnabledChange(false)
            return
        }
        if (!AppLockHelper.canUseDeviceLock(context)) {
            onShowMessage(unavailableMessage)
            return
        }
        val activity = context.findFragmentActivity()
        if (activity == null) {
            onShowMessage(unavailableMessage)
            return
        }
        AppLockHelper.authenticate(
            activity = activity,
            title = promptTitle,
            subtitle = promptEnableSubtitle,
            onSuccess = { onAppLockEnabledChange(true) },
            onCancelOrError = { err ->
                if (!err.isNullOrBlank()) {
                    onShowMessage(err)
                }
            }
        )
    }

    PayPingSubmenuScreen(
        title = stringResource(R.string.settings_security),
        liquidGlassLevel = settings.liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.security_section_lock),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SecuritySwitchRow(
                        icon = Icons.Rounded.Lock,
                        title = stringResource(R.string.security_lock_toggle_title),
                        subtitle = stringResource(R.string.security_lock_toggle_desc),
                        checked = settings.appLockEnabled,
                        onCheckedChange = ::toggleAppLock
                    )

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (settings.appLockEnabled) 1f else 0.42f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.security_lock_timeout_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )

                        val timeoutOptions = listOf(
                            AppLockTimeout.IMMEDIATE to R.string.security_timeout_immediate,
                            AppLockTimeout.ONE_MINUTE to R.string.security_timeout_1m,
                            AppLockTimeout.FIVE_MINUTES to R.string.security_timeout_5m,
                            AppLockTimeout.TEN_MINUTES to R.string.security_timeout_10m
                        )
                        PayPingSegmentedControl(
                            options = timeoutOptions.map { (timeout, labelRes) -> timeout to stringResource(labelRes) },
                            selected = settings.appLockTimeout,
                            onSelect = onAppLockTimeoutChange,
                            enabled = settings.appLockEnabled
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.security_section_privacy),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SecuritySwitchRow(
                        icon = Icons.Rounded.NotificationsOff,
                        title = stringResource(R.string.security_hide_notif_amounts_title),
                        subtitle = stringResource(R.string.security_hide_notif_amounts_desc),
                        checked = settings.hideNotificationAmounts,
                        onCheckedChange = onHideNotificationAmountsChange
                    )
                }
            }

            Text(
                text = stringResource(R.string.security_section_danger),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { resetConfirmStep = 1 }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.security_full_reset_title),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = stringResource(R.string.security_full_reset_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (resetConfirmStep in 1..2) {
        FullResetBottomSheet(
            step = resetConfirmStep,
            onStepChange = { resetConfirmStep = it },
            onDismiss = { resetConfirmStep = 0 },
            onConfirmed = { options ->
                resetConfirmStep = 0
                if (AppLockHelper.canUseDeviceLock(context)) {
                    val activity = context.findFragmentActivity()
                    if (activity == null) {
                        onShowMessage(unavailableMessage)
                    } else {
                        AppLockHelper.authenticate(
                            activity = activity,
                            title = resetPromptTitle,
                            subtitle = resetPromptSubtitle,
                            onSuccess = { onFullReset(options) },
                            onCancelOrError = { err ->
                                if (!err.isNullOrBlank()) {
                                    onShowMessage(err)
                                }
                            }
                        )
                    }
                } else {
                    onFullReset(options)
                }
            }
        )
    }
}

@Composable
private fun FullResetBottomSheet(
    step: Int,
    onStepChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    onConfirmed: (ResetOptions) -> Unit
) {
    val confirmWord = stringResource(R.string.security_reset_confirm_word)
    var typedWord by remember { mutableStateOf("") }
    var options by remember { mutableStateOf(ResetOptions()) }
    val isWordMatched = typedWord.trim().equals(confirmWord, ignoreCase = true)

    PayPingModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Two-segment step progress indicator.
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(if (step == 1) 28.dp else 10.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (step == 1) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.42f)
                        )
                )
                Box(
                    modifier = Modifier
                        .width(if (step == 2) 28.dp else 10.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (step == 2) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(200)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(150)))
                },
                label = "fullResetStep"
            ) { currentStep ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (currentStep == 1) Icons.Rounded.DeleteForever else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (currentStep == 1) R.string.security_reset_step1_title
                                else R.string.security_reset_step2_title
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = when {
                                currentStep == 1 -> stringResource(R.string.security_reset_step1_subtitle)
                                options.isFullReset -> stringResource(R.string.security_reset_step2_body, confirmWord)
                                else -> stringResource(R.string.security_reset_step2_body_selected, confirmWord)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (currentStep == 1) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                ResetImpactRow(
                                    icon = Icons.Rounded.EventRepeat,
                                    text = stringResource(R.string.security_reset_item_reminders),
                                    checked = options.reminders,
                                    onToggle = { options = options.copy(reminders = !options.reminders) }
                                )
                                ResetImpactRow(
                                    icon = Icons.Rounded.History,
                                    text = stringResource(R.string.security_reset_item_history),
                                    checked = options.history,
                                    onToggle = { options = options.copy(history = !options.history) }
                                )
                                ResetImpactRow(
                                    icon = Icons.Rounded.Category,
                                    text = stringResource(R.string.security_reset_item_categories),
                                    checked = options.categories,
                                    onToggle = { options = options.copy(categories = !options.categories) }
                                )
                                ResetImpactRow(
                                    icon = Icons.Rounded.Settings,
                                    text = stringResource(R.string.security_reset_item_settings),
                                    checked = options.settings,
                                    onToggle = { options = options.copy(settings = !options.settings) }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.34f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.security_reset_backup_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.action_cancel),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = {
                                    typedWord = ""
                                    onStepChange(2)
                                },
                                enabled = options.hasAnySelected,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.security_reset_step1_confirm),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = typedWord,
                            onValueChange = { typedWord = it },
                            placeholder = { Text(confirmWord) },
                            singleLine = true,
                            isError = typedWord.isNotBlank() && !isWordMatched,
                            trailingIcon = if (isWordMatched) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else null,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onStepChange(1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.security_reset_back),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = { onConfirmed(options) },
                                enabled = isWordMatched && options.hasAnySelected,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = stringResource(
                                        if (options.isFullReset) R.string.security_reset_step2_confirm
                                        else R.string.security_reset_step2_confirm_selected
                                    ),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResetImpactRow(
    icon: ImageVector,
    text: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (checked) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.error,
                checkmarkColor = MaterialTheme.colorScheme.onError,
                uncheckedColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
private fun SecuritySwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun AppLockScreen(
    isWindowFocused: Boolean,
    onUnlocked: () -> Unit,
    onDeviceLockUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val promptTitle = stringResource(R.string.security_prompt_title)
    val promptSubtitle = stringResource(R.string.security_prompt_subtitle)
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var autoPrompted by rememberSaveable { mutableStateOf(false) }
    var isResumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun triggerAuth() {
        if (!AppLockHelper.canUseDeviceLock(context)) {
            onDeviceLockUnavailable()
            return
        }
        val activity = context.findFragmentActivity() ?: return
        errorMessage = null
        AppLockHelper.authenticate(
            activity = activity,
            title = promptTitle,
            subtitle = promptSubtitle,
            onSuccess = onUnlocked,
            onCancelOrError = { err ->
                errorMessage = err
            }
        )
    }

    val canAutoPrompt = isResumed && isWindowFocused
    LaunchedEffect(canAutoPrompt) {
        if (canAutoPrompt && !autoPrompted) {
            autoPrompted = true
            triggerAuth()
        }
    }

    BackHandler {
        context.findFragmentActivity()?.moveTaskToBack(true)
    }

    val blockThroughInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                interactionSource = blockThroughInteraction,
                indication = null,
                onClick = {}
            )
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = stringResource(R.string.security_lock_screen_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.security_lock_screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            errorMessage?.takeIf { it.isNotBlank() }?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(onClick = ::triggerAuth) {
                Text(
                    text = stringResource(R.string.security_action_unlock),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
