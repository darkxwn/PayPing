package com.darkxwn.payping.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.darkxwn.payping.BuildConfig
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.model.LiquidGlassLevel
import com.darkxwn.payping.domain.update.AppVersion
import com.darkxwn.payping.ui.UpdateUiState
import com.darkxwn.payping.ui.components.PayPingSubmenuScreen
import java.util.Locale

private const val GITHUB_PROJECT_URL = "https://github.com/darkxwn/PayPing"
private const val GITHUB_AUTHOR_URL = "https://github.com/darkxwn"

@Composable
fun DisclaimerScreen(
    liquidGlassLevel: LiquidGlassLevel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    PayPingSubmenuScreen(
        title = stringResource(R.string.settings_disclaimer),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            DisclaimerSection(
                number = 1,
                title = stringResource(R.string.disclaimer_section_1_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_1_p1),
                    stringResource(R.string.disclaimer_section_1_p2)
                )
            )
            DisclaimerSection(
                number = 2,
                title = stringResource(R.string.disclaimer_section_2_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_2_p1),
                    stringResource(R.string.disclaimer_section_2_p2)
                )
            )
            DisclaimerSection(
                number = 3,
                title = stringResource(R.string.disclaimer_section_3_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_3_p1),
                    stringResource(R.string.disclaimer_section_3_p2)
                )
            )
            DisclaimerSection(
                number = 4,
                title = stringResource(R.string.disclaimer_section_4_title),
                paragraphs = listOf(
                    stringResource(R.string.disclaimer_section_4_p1)
                )
            )
        }
    }
}

@Composable
private fun DisclaimerSection(
    number: Int,
    title: String,
    paragraphs: List<String>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        paragraphs.forEach { paragraph ->
            Text(
                text = paragraph,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    liquidGlassLevel: LiquidGlassLevel,
    updateState: UpdateUiState,
    includePreReleases: Boolean,
    onIncludePreReleasesChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onSelectUpdateRelease: (String) -> Unit,
    onDownloadOrInstallUpdate: () -> Unit,
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val appIconBitmap = remember(context) {
        runCatching {
            context.packageManager
                .getApplicationIcon(context.packageName)
                .toBitmap(width = 192, height = 192)
                .asImageBitmap()
        }.getOrNull()
    }

    val telegramStubMessage = stringResource(R.string.about_telegram_stub_message)

    PayPingSubmenuScreen(
        title = stringResource(R.string.settings_about),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (appIconBitmap != null) {
                Image(
                    bitmap = appIconBitmap,
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = stringResource(R.string.app_name),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            val isCurrentPreRelease = remember {
                AppVersion.parse(BuildConfig.VERSION_NAME)?.isPreRelease == true
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    if (isCurrentPreRelease) {
                        PreReleaseCapsule(compact = false)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.about_license_badge),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.about_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            AboutUpdateCard(
                updateState = updateState,
                includePreReleases = includePreReleases,
                onIncludePreReleasesChange = onIncludePreReleasesChange,
                onCheckUpdates = onCheckUpdates,
                onSelectRelease = onSelectUpdateRelease,
                onDownloadOrInstall = onDownloadOrInstallUpdate
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.about_section_more),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AboutExternalLinkRow(
                    icon = Icons.Rounded.Code,
                    title = stringResource(R.string.about_github),
                    onClick = {
                        runCatching { uriHandler.openUri(GITHUB_PROJECT_URL) }
                    }
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                AboutExternalLinkRow(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    title = stringResource(R.string.about_telegram),
                    onClick = { onShowMessage(telegramStubMessage) }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.about_section_author),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) {
                        runCatching { uriHandler.openUri(GITHUB_AUTHOR_URL) }
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.author_avatar),
                    contentDescription = stringResource(R.string.about_author_nick),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.about_author_nick),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "github.com/darkxwn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AboutExternalLinkRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun PreReleaseCapsule(compact: Boolean) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accent = Color(0xFFE08A3A)
    val bgColor = accent.copy(alpha = if (isDark) 0.20f else 0.16f)
    val textColor = if (isDark) Color(0xFFF2B880) else Color(0xFF9A5616)

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Text(
            text = "PRE",
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            color = textColor,
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 2.dp else 5.dp
            )
        )
    }
}

@Composable
private fun AboutUpdateCard(
    updateState: UpdateUiState,
    includePreReleases: Boolean,
    onIncludePreReleasesChange: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onSelectRelease: (String) -> Unit,
    onDownloadOrInstall: () -> Unit
) {
    val selected = updateState.selectedRelease
    val isError = updateState.checkError != null
    val isUpToDate = selected == null && !isError && !updateState.isChecking && updateState.hasCompletedCheck

    val statusTitle = when {
        updateState.isChecking -> stringResource(R.string.update_checking)
        selected != null -> stringResource(R.string.update_status_available)
        isError -> stringResource(R.string.update_status_error)
        isUpToDate -> stringResource(R.string.update_status_up_to_date)
        else -> stringResource(R.string.update_card_title)
    }
    val statusSubtitle = when {
        updateState.isChecking -> "v${updateState.currentVersionName}"
        selected != null -> selected.tagName
        isError -> updateState.checkError.orEmpty()
        isUpToDate -> "v${updateState.currentVersionName}"
        else -> stringResource(R.string.update_card_source)
    }
    val badgeContainerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val badgeContentColor = if (isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        updateState.isChecking -> CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = badgeContentColor
                        )
                        isError -> Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        selected != null -> Icon(
                            imageVector = Icons.Rounded.NewReleases,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        isUpToDate -> Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        else -> Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusTitle,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = statusSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                FilledTonalButton(
                    onClick = onCheckUpdates,
                    enabled = !updateState.isChecking && !updateState.isDownloading,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = stringResource(R.string.update_check_action_short),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Switch) {
                        onIncludePreReleasesChange(!includePreReleases)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.update_include_prereleases),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = includePreReleases,
                    onCheckedChange = onIncludePreReleasesChange
                )
            }

            AnimatedVisibility(
                visible = selected != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (selected != null) {
                    var versionMenuExpanded by remember { mutableStateOf(false) }
                    val isAlreadyDownloaded = updateState.downloadedTagName == selected.tagName &&
                        !updateState.downloadedApkPath.isNullOrBlank()

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = selected.tagName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (selected.isPreRelease) {
                                        PreReleaseCapsule(compact = true)
                                    }
                                }

                                if (updateState.availableReleases.size > 1) {
                                    Box {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable(
                                                    enabled = !updateState.isDownloading,
                                                    role = Role.DropdownList
                                                ) {
                                                    versionMenuExpanded = true
                                                }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.update_version_label),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Icon(
                                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = versionMenuExpanded,
                                            onDismissRequest = { versionMenuExpanded = false }
                                        ) {
                                            updateState.availableReleases.forEach { release ->
                                                val label = if (release.isPreRelease) {
                                                    "${release.tagName} (${stringResource(R.string.update_prerelease_badge)})"
                                                } else {
                                                    release.tagName
                                                }
                                                DropdownMenuItem(
                                                    text = { Text(label) },
                                                    trailingIcon = if (release.tagName == selected.tagName) {
                                                        {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    } else {
                                                        null
                                                    },
                                                    onClick = {
                                                        versionMenuExpanded = false
                                                        onSelectRelease(release.tagName)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val apkSizeMb = if (selected.apkAsset.sizeBytes > 0L) {
                                String.format(Locale.US, " • %.1f MB", selected.apkAsset.sizeBytes / (1024.0 * 1024.0))
                            } else {
                                ""
                            }
                            Text(
                                text = "${selected.apkAsset.name}$apkSizeMb",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (selected.releaseNotes.isNotBlank()) {
                                Text(
                                    text = selected.releaseNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (updateState.isDownloading) {
                                val total = updateState.totalBytes
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (total > 0L) {
                                        val fraction = (updateState.bytesDownloaded.toFloat() / total.toFloat())
                                            .coerceIn(0f, 1f)
                                        val percent = (fraction * 100f).toInt()
                                        LinearProgressIndicator(
                                            progress = { fraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                        Text(
                                            text = stringResource(R.string.update_downloading, percent),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                        Text(
                                            text = stringResource(R.string.update_downloading_indeterminate),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            updateState.downloadError?.let { errorText ->
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Button(
                                onClick = onDownloadOrInstall,
                                enabled = !updateState.isDownloading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(
                                        if (isAlreadyDownloaded) {
                                            R.string.update_install_ready
                                        } else {
                                            R.string.update_download_and_install
                                        }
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
