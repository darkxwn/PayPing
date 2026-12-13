package com.darkxwn.payping.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.model.AppLockTimeout
import com.darkxwn.payping.domain.model.AppSettings
import com.darkxwn.payping.ui.components.PayPingSubmenuScreen
import com.darkxwn.payping.ui.security.AppLockHelper
import com.darkxwn.payping.ui.security.findFragmentActivity

@Composable
fun SecurityScreen(
    settings: AppSettings,
    onAppLockEnabledChange: (Boolean) -> Unit,
    onAppLockTimeoutChange: (AppLockTimeout) -> Unit,
    onHideNotificationAmountsChange: (Boolean) -> Unit,
    onHideRecentsPreviewChange: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val unavailableMessage = stringResource(R.string.security_lock_unavailable)
    val promptTitle = stringResource(R.string.security_prompt_title)
    val promptEnableSubtitle = stringResource(R.string.security_prompt_enable_subtitle)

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
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            timeoutOptions.forEachIndexed { index, (timeout, labelRes) ->
                                SegmentedButton(
                                    selected = settings.appLockTimeout == timeout,
                                    onClick = { onAppLockTimeoutChange(timeout) },
                                    enabled = settings.appLockEnabled,
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = timeoutOptions.size
                                    ),
                                    icon = {}
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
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

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    SecuritySwitchRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = stringResource(R.string.security_hide_recents_title),
                        subtitle = stringResource(R.string.security_hide_recents_desc),
                        checked = settings.hideRecentsPreview,
                        onCheckedChange = onHideRecentsPreviewChange
                    )
                }
            }
        }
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
    onUnlocked: () -> Unit,
    onDeviceLockUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val promptTitle = stringResource(R.string.security_prompt_title)
    val promptSubtitle = stringResource(R.string.security_prompt_subtitle)
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var autoPrompted by rememberSaveable { mutableStateOf(false) }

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

    LaunchedEffect(Unit) {
        if (!autoPrompted) {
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
