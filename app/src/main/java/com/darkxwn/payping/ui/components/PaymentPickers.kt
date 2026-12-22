package com.darkxwn.payping.ui.components

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.darkxwn.payping.R
import com.darkxwn.payping.domain.logic.MoneyFormat
import com.darkxwn.payping.domain.model.AppLanguage
import com.darkxwn.payping.domain.model.CategoryCatalog
import com.darkxwn.payping.domain.model.CurrencyOption
import com.darkxwn.payping.domain.model.PaymentCategory
import com.darkxwn.payping.domain.model.PaymentReminder
import com.darkxwn.payping.domain.model.PaymentType
import com.darkxwn.payping.domain.model.PeriodUnit
import com.darkxwn.payping.domain.model.RecurrenceType
import com.darkxwn.payping.domain.model.ReminderConstants
import com.darkxwn.payping.domain.model.ServiceBadgeCatalog
import com.darkxwn.payping.domain.model.SubscriptionForm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerSheet(
    selectedCategoryUid: String,
    customCategories: List<PaymentCategory>,
    language: AppLanguage,
    onSelectCategory: (PaymentCategory) -> Unit,
    onSaveNewCategory: (PaymentCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    val builtIn = remember(langTag) { CategoryCatalog.builtInCategories(langTag) }
    var showCreateDialog by remember { mutableStateOf(false) }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = stringResource(R.string.field_category_label),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item(key = "hdr_builtin") {
                    Text(
                        text = stringResource(R.string.categories_builtin_section),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }

                items(builtIn, key = { it.uid }) { category ->
                    CategorySheetRow(
                        category = category,
                        selected = category.uid == selectedCategoryUid,
                        onClick = {
                            onSelectCategory(category)
                            onDismiss()
                        }
                    )
                }

                item(key = "hdr_custom") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.categories_custom_section),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }

                items(customCategories, key = { it.uid }) { category ->
                    CategorySheetRow(
                        category = category,
                        selected = category.uid == selectedCategoryUid,
                        onClick = {
                            onSelectCategory(category)
                            onDismiss()
                        }
                    )
                }

                item(key = "create_category_btn") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_create_category),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CategoryEditorDialog(
            existingCategory = null,
            onDismiss = { showCreateDialog = false },
            onSave = { created ->
                showCreateDialog = false
                onSaveNewCategory(created)
                onSelectCategory(created)
                onDismiss()
            }
        )
    }
}

@Composable
private fun CategorySheetRow(
    category: PaymentCategory,
    selected: Boolean,
    onClick: () -> Unit
) {
    val rowBg = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(rowBg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryBadgeAvatar(
            iconKey = category.iconKey,
            colorArgb = category.colorArgb,
            size = 36.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    existingCategory: PaymentCategory?,
    onDismiss: () -> Unit,
    onSave: (PaymentCategory) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    var name by remember(existingCategory) { mutableStateOf(existingCategory?.name ?: "") }
    var iconKey by remember(existingCategory) { mutableStateOf(existingCategory?.iconKey ?: "other") }
    var colorArgb by remember(existingCategory) {
        mutableLongStateOf(existingCategory?.colorArgb ?: CategoryCatalog.CATEGORY_COLORS.first())
    }
    var showNameError by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCustomColorPicker by remember { mutableStateOf(false) }

    val colorChoices = remember(colorArgb) {
        (CategoryCatalog.CATEGORY_COLORS + colorArgb).distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (existingCategory == null) R.string.dialog_category_create_title
                        else R.string.dialog_category_edit_title
                    ),
                    fontWeight = FontWeight.SemiBold
                )
                if (existingCategory != null && onDelete != null) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadgeAvatar(
                        iconKey = iconKey,
                        colorArgb = colorArgb,
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (showNameError && it.isNotBlank()) showNameError = false
                        },
                        label = { Text(stringResource(R.string.category_name_label)) },
                        singleLine = true,
                        isError = showNameError,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = stringResource(R.string.category_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 176.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryCatalog.CATEGORY_ICON_KEYS.chunked(6).forEach { rowKeys ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowKeys.forEach { key ->
                                    val isSelected = key == iconKey
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) Color(colorArgb).copy(alpha = 0.22f)
                                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                                )
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) Color(colorArgb) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                    shape = CircleShape
                                                )
                                                .clickable(role = Role.Button) { iconKey = key },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = categoryIconFor(key),
                                                contentDescription = null,
                                                tint = if (isSelected) legibleCategoryAccentColor(colorArgb) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                repeat(6 - rowKeys.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.category_color_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                val colorItems = colorChoices.map<Long, Long?> { it } + null
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colorItems.chunked(6).forEach { rowColors ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowColors.forEach { argb ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (argb != null) {
                                        ColorCircleOption(
                                            argb = argb,
                                            selected = colorArgb == argb,
                                            size = 36.dp,
                                            onClick = { colorArgb = argb }
                                        )
                                    } else {
                                        AddCustomColorOption(
                                            size = 36.dp,
                                            onClick = { showCustomColorPicker = true }
                                        )
                                    }
                                }
                            }
                            repeat(6 - rowColors.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        showNameError = true
                    } else {
                        val saved = (existingCategory ?: PaymentCategory(
                            uid = CategoryCatalog.newCustomUid(),
                            name = trimmed,
                            iconKey = iconKey,
                            colorArgb = colorArgb,
                            isBuiltIn = false
                        )).copy(
                            name = trimmed,
                            iconKey = iconKey,
                            colorArgb = colorArgb,
                            isBuiltIn = false
                        )
                        onSave(saved)
                    }
                }
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )

    if (showCustomColorPicker) {
        ColorPickerDialog(
            initialColorArgb = colorArgb,
            onDismiss = { showCustomColorPicker = false },
            onConfirm = { picked ->
                colorArgb = picked
                showCustomColorPicker = false
            },
            confirmTextRes = R.string.action_confirm
        )
    }

    if (showDeleteConfirm && existingCategory != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.dialog_delete_category_title)) },
            text = { Text(stringResource(R.string.dialog_delete_category_body, existingCategory.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingCategory.uid)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
private enum class BadgePickerMode {
    TEXT,
    ICON,
    SERVICE
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ServiceBadgePickerSheet(
    titleForPreview: String,
    initialIconKey: String?,
    initialText: String?,
    initialColorArgb: Long,
    language: AppLanguage,
    onApply: (badgeIconKey: String?, badgeText: String?, badgeColorArgb: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val langTag = remember(language) {
        language.resolvedLocaleTag(resolveSystemLanguageTag())
    }
    var mode by remember {
        mutableStateOf(
            when {
                ServiceBadgeCatalog.isStandardIconKey(initialIconKey) -> BadgePickerMode.ICON
                ServiceBadgeCatalog.findByKey(initialIconKey) != null -> BadgePickerMode.SERVICE
                else -> BadgePickerMode.TEXT
            }
        )
    }
    var selectedStdIconKey by remember {
        mutableStateOf(
            ServiceBadgeCatalog.standardIconKeyOrNull(initialIconKey)
                ?: CategoryCatalog.CATEGORY_ICON_KEYS.first()
        )
    }
    var selectedServiceKey by remember {
        mutableStateOf(
            ServiceBadgeCatalog.findByKey(initialIconKey)?.key
                ?: ServiceBadgeCatalog.presets.first().key
        )
    }
    var customText by remember { mutableStateOf(initialText ?: "") }
    var selectedColorArgb by remember { mutableLongStateOf(initialColorArgb) }
    var serviceSearch by remember { mutableStateOf("") }
    var showCustomColorPicker by remember { mutableStateOf(false) }

    val filteredPresets = remember(serviceSearch) {
        ServiceBadgeCatalog.presets.filter { it.matchesQuery(serviceSearch) }
    }

    val badgeColorChoices = remember(selectedColorArgb) {
        (CategoryCatalog.CATEGORY_COLORS + listOf(
            0xFF21A038L,
            0xFFFFDD2DL,
            0xFF229ED9L,
            0xFFFF5500L,
            0xFF1F2229L,
            selectedColorArgb
        )).distinct()
    }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val previewIconKey = when (mode) {
                    BadgePickerMode.TEXT -> null
                    BadgePickerMode.ICON -> ServiceBadgeCatalog.encodeStandardIconKey(selectedStdIconKey)
                    BadgePickerMode.SERVICE -> selectedServiceKey
                }
                PaymentBadgeAvatar(
                    title = titleForPreview.ifBlank { "PayPing" },
                    badgeIconKey = previewIconKey,
                    badgeText = if (mode == BadgePickerMode.TEXT) customText else null,
                    badgeColorArgb = selectedColorArgb,
                    size = 52.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = stringResource(R.string.badge_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }

            val modes = listOf(
                BadgePickerMode.TEXT to stringResource(R.string.badge_mode_text_short),
                BadgePickerMode.ICON to stringResource(R.string.badge_mode_icon_short),
                BadgePickerMode.SERVICE to stringResource(R.string.badge_mode_service_short)
            )
            PayPingSegmentedControl(
                options = modes,
                selected = mode,
                onSelect = { mode = it }
            )

            when (mode) {
                BadgePickerMode.TEXT -> {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { raw ->
                            customText = ServiceBadgeCatalog.takeCodePoints(raw, 2)
                        },
                        label = { Text(stringResource(R.string.badge_monogram_label)) },
                        placeholder = {
                            Text(
                                ServiceBadgeCatalog.deriveMonogram(
                                    titleForPreview.ifBlank { "PP" },
                                    null
                                )
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                BadgePickerMode.ICON -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CategoryCatalog.CATEGORY_ICON_KEYS, key = { it }) { iconKey ->
                            val isSelected = selectedStdIconKey == iconKey
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) {
                                            Color(selectedColorArgb)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        },
                                        shape = CircleShape
                                    )
                                    .clickable(role = Role.Button) { selectedStdIconKey = iconKey },
                                contentAlignment = Alignment.Center
                            ) {
                                val selectedTint = if (Color(selectedColorArgb).luminance() > 0.55f) {
                                    Color(0xFF111413)
                                } else {
                                    Color.White
                                }
                                Icon(
                                    imageVector = categoryIconFor(iconKey),
                                    contentDescription = null,
                                    tint = if (isSelected) selectedTint else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }

                BadgePickerMode.SERVICE -> {
                    OutlinedTextField(
                        value = serviceSearch,
                        onValueChange = { serviceSearch = it },
                        placeholder = { Text(stringResource(R.string.badge_service_search)) },
                        leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = if (serviceSearch.isNotEmpty()) {
                            {
                                IconButton(onClick = { serviceSearch = "" }) {
                                    Icon(imageVector = Icons.Rounded.Close, contentDescription = null)
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredPresets, key = { it.key }) { spec ->
                            val isSelected = selectedServiceKey == spec.key
                            Surface(
                                onClick = {
                                    selectedServiceKey = spec.key
                                    selectedColorArgb = spec.defaultColorArgb
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (isSelected) {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    PaymentBadgeAvatar(
                                        title = spec.localizedLabel(langTag),
                                        badgeIconKey = spec.key,
                                        badgeText = null,
                                        badgeColorArgb = spec.defaultColorArgb,
                                        size = 36.dp
                                    )
                                    Text(
                                        text = spec.localizedLabel(langTag),
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.badge_color_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    badgeColorChoices.forEach { argb ->
                        ColorCircleOption(
                            argb = argb,
                            selected = selectedColorArgb == argb,
                            onClick = { selectedColorArgb = argb }
                        )
                    }
                    AddCustomColorOption(onClick = { showCustomColorPicker = true })
                }
            }

            Button(
                onClick = {
                    when (mode) {
                        BadgePickerMode.TEXT -> onApply(
                            null,
                            customText.trim().takeIf { it.isNotEmpty() },
                            selectedColorArgb
                        )
                        BadgePickerMode.ICON -> onApply(
                            ServiceBadgeCatalog.encodeStandardIconKey(selectedStdIconKey),
                            null,
                            selectedColorArgb
                        )
                        BadgePickerMode.SERVICE -> onApply(selectedServiceKey, null, selectedColorArgb)
                    }
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.action_confirm),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showCustomColorPicker) {
        ColorPickerDialog(
            initialColorArgb = selectedColorArgb,
            onDismiss = { showCustomColorPicker = false },
            onConfirm = { picked ->
                selectedColorArgb = picked
                showCustomColorPicker = false
            },
            confirmTextRes = R.string.action_confirm
        )
    }
}

@Composable
private fun AddCustomColorOption(
    onClick: () -> Unit,
    size: Dp = 40.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.color_picker_title),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

@Composable
private fun ColorCircleOption(
    argb: Long,
    selected: Boolean,
    onClick: () -> Unit,
    size: Dp = 40.dp
) {
    val swatchColor = Color(argb)
    val checkTint = if (swatchColor.luminance() > 0.55f) Color(0xFF111413) else Color.White
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .padding(3.dp)
            .clip(CircleShape)
            .background(swatchColor)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = checkTint,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentTypePickerSheet(
    selectedPaymentType: PaymentType,
    onSelect: (PaymentType) -> Unit,
    onDismiss: () -> Unit
) {
    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.field_payment_type_label),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            PaymentType.entries.forEach { option ->
                val selected = option == selectedPaymentType
                val descRes = when (option) {
                    PaymentType.MANUAL -> R.string.payment_type_manual_desc
                    PaymentType.AUTO_DEBIT -> R.string.payment_type_auto_debit_desc
                    PaymentType.TRIAL -> R.string.payment_type_trial_desc
                    PaymentType.INSTALLMENT -> R.string.payment_type_installment_desc
                }
                Surface(
                    onClick = {
                        onSelect(option)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (selected) {
                        BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                    } else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = paymentTypeLabel(option),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        RadioButton(
                            selected = selected,
                            onClick = null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionFormPickerSheet(
    selectedForm: SubscriptionForm,
    onSelect: (SubscriptionForm) -> Unit,
    onDismiss: () -> Unit
) {
    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.field_subscription_form_label),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            SubscriptionForm.entries.forEach { option ->
                val selected = option == selectedForm
                val descRes = when (option) {
                    SubscriptionForm.PERSONAL -> R.string.subscription_form_personal_desc
                    SubscriptionForm.FAMILY -> R.string.subscription_form_family_desc
                }
                Surface(
                    onClick = {
                        onSelect(option)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (selected) {
                        BorderStroke(1.25.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                    } else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = subscriptionFormLabel(option),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        RadioButton(
                            selected = selected,
                            onClick = null
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurrencePickerSheet(
    selectedRecurrence: RecurrenceType,
    allowOnce: Boolean = true,
    onSelect: (RecurrenceType) -> Unit,
    onDismiss: () -> Unit
) {
    val options = remember(allowOnce) {
        if (allowOnce) RecurrenceType.entries else RecurrenceType.entries.filter { it != RecurrenceType.ONCE }
    }
    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.field_recurrence_label),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            options.forEach { option ->
                val selected = option == selectedRecurrence
                Surface(
                    onClick = {
                        onSelect(option)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = recurrenceLabel(option),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (option == RecurrenceType.PERIOD) {
                                Text(
                                    text = stringResource(R.string.recurrence_period_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        RadioButton(
                            selected = selected,
                            onClick = null
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodDurationPickerSheet(
    initialCount: Int,
    initialUnit: PeriodUnit,
    onConfirm: (count: Int, unit: PeriodUnit) -> Unit,
    onDismiss: () -> Unit
) {
    var countInput by remember(initialCount) {
        mutableStateOf(initialCount.coerceIn(1, 365).toString())
    }
    var selectedUnit by remember(initialUnit) { mutableStateOf(initialUnit) }
    val parsedCount = countInput.toIntOrNull()?.takeIf { it in 1..365 }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.period_picker_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            PeriodDurationSelector(
                countInput = countInput,
                onCountInputChange = { countInput = it },
                selectedUnit = selectedUnit,
                onSelectUnit = { selectedUnit = it },
                parsedCount = parsedCount
            )

            Button(
                onClick = {
                    val finalCount = parsedCount ?: 1
                    onConfirm(finalCount, selectedUnit)
                    onDismiss()
                },
                enabled = parsedCount != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.action_confirm),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PeriodDurationSelector(
    countInput: String,
    onCountInputChange: (String) -> Unit,
    selectedUnit: PeriodUnit,
    onSelectUnit: (PeriodUnit) -> Unit,
    parsedCount: Int?
) {
    var unitMenuExpanded by remember { mutableStateOf(false) }
    val presetRows = listOf(
        listOf(1 to PeriodUnit.MONTHS, 3 to PeriodUnit.MONTHS),
        listOf(6 to PeriodUnit.MONTHS, 1 to PeriodUnit.YEARS)
    )
    val unitLabelRes = when (selectedUnit) {
        PeriodUnit.DAYS -> R.string.period_unit_days
        PeriodUnit.MONTHS -> R.string.period_unit_months
        PeriodUnit.YEARS -> R.string.period_unit_years
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            presetRows.forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { (presetCount, presetUnit) ->
                        val isPresetSelected = parsedCount == presetCount && selectedUnit == presetUnit
                        Surface(
                            onClick = {
                                onCountInputChange(presetCount.toString())
                                onSelectUnit(presetUnit)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isPresetSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (isPresetSelected) 1.5.dp else 1.dp,
                                color = if (isPresetSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                }
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = periodDurationLabel(presetCount, presetUnit),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isPresetSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isPresetSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.period_custom_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = countInput,
                    onValueChange = { raw ->
                        onCountInputChange(raw.filter { it.isDigit() }.take(3))
                    },
                    label = { Text(stringResource(R.string.period_count_label)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = parsedCount == null,
                    modifier = Modifier.weight(0.85f)
                )

                Box(modifier = Modifier.weight(1.35f)) {
                    OutlinedTextField(
                        value = stringResource(unitLabelRes),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.field_period_duration_label)) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) { unitMenuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = unitMenuExpanded,
                        onDismissRequest = { unitMenuExpanded = false }
                    ) {
                        val units = listOf(
                            PeriodUnit.DAYS to R.string.period_unit_days,
                            PeriodUnit.MONTHS to R.string.period_unit_months,
                            PeriodUnit.YEARS to R.string.period_unit_years
                        )
                        units.forEach { (unit, labelResId) ->
                            DropdownMenuItem(
                                text = { Text(stringResource(labelResId)) },
                                trailingIcon = if (selectedUnit == unit) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else null,
                                onClick = {
                                    onSelectUnit(unit)
                                    unitMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDonePaymentDialog(
    reminder: PaymentReminder,
    onDismiss: () -> Unit,
    onConfirm: (amountMinor: Long, periodCount: Int?, periodUnit: PeriodUnit?) -> Unit
) {
    val isPeriodRecurrence = reminder.recurrence == RecurrenceType.PERIOD
    val currencySymbol = remember(reminder.currencyCode) {
        CurrencyOption.symbolFor(reminder.currencyCode)
    }
    var amountInput by remember(reminder.id) {
        mutableStateOf(
            if (reminder.amountMinor > 0L) {
                MoneyFormat.minorToEditableInput(reminder.amountMinor, reminder.currencyCode)
            } else {
                ""
            }
        )
    }
    var showAmountError by remember { mutableStateOf(false) }
    var countInput by remember(reminder.id) {
        mutableStateOf(reminder.recurrenceIntervalCount.coerceIn(1, 365).toString())
    }
    var selectedUnit by remember(reminder.id) { mutableStateOf(reminder.recurrenceIntervalUnit) }
    val parsedCount = countInput.toIntOrNull()?.takeIf { it in 1..365 }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PaymentBadgeAvatar(
                    title = reminder.title,
                    badgeIconKey = reminder.badgeIconKey,
                    badgeText = reminder.badgeText,
                    badgeColorArgb = reminder.badgeColorArgb,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (isPeriodRecurrence) R.string.dialog_complete_period_title
                            else R.string.dialog_variable_amount_title
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it
                    if (showAmountError) showAmountError = false
                },
                label = {
                    Text(
                        stringResource(
                            if (isPeriodRecurrence) R.string.dialog_complete_amount_label
                            else R.string.field_amount_label
                        )
                    )
                },
                placeholder = { Text(stringResource(R.string.field_amount_placeholder)) },
                trailingIcon = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = currencySymbol,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                },
                isError = showAmountError,
                supportingText = if (showAmountError) {
                    { Text(stringResource(R.string.error_amount_invalid)) }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (isPeriodRecurrence) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.dialog_complete_period_next_label),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PeriodDurationSelector(
                            countInput = countInput,
                            onCountInputChange = { countInput = it },
                            selectedUnit = selectedUnit,
                            onSelectUnit = { selectedUnit = it },
                            parsedCount = parsedCount
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val parsedAmount = MoneyFormat.parseAmountToMinor(
                            raw = amountInput,
                            currencyCode = reminder.currencyCode,
                            allowZero = false
                        )
                        if (parsedAmount == null || parsedAmount <= 0L) {
                            showAmountError = true
                        } else if (!isPeriodRecurrence || parsedCount != null) {
                            onConfirm(
                                parsedAmount,
                                if (isPeriodRecurrence) parsedCount else null,
                                if (isPeriodRecurrence) selectedUnit else null
                            )
                        }
                    },
                    enabled = !isPeriodRecurrence || parsedCount != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_mark_done),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindDaysPickerSheet(
    selectedDays: Set<Int>,
    onConfirm: (Set<Int>) -> Unit,
    onDismiss: () -> Unit
) {
    var currentSelection by remember(selectedDays) { mutableStateOf(selectedDays) }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.remind_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (currentSelection.isNotEmpty()) {
                    TextButton(onClick = { currentSelection = emptySet() }) {
                        Text(stringResource(R.string.action_clear_link))
                    }
                }
            }

            ReminderConstants.SUPPORTED_REMIND_DAYS.forEach { daysBefore ->
                val checked = daysBefore in currentSelection
                Surface(
                    onClick = {
                        currentSelection = if (checked) {
                            currentSelection - daysBefore
                        } else {
                            currentSelection + daysBefore
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (checked) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = remindDayFullLabel(daysBefore),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Checkbox(
                            checked = checked,
                            onCheckedChange = null
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    onConfirm(currentSelection)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.action_confirm),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private data class InstalledAppEntry(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?
)

fun resolveInstalledAppLabel(context: Context, packageName: String): String? = runCatching {
    val pm = context.packageManager
    val appInfo = pm.getApplicationInfo(packageName, 0)
    pm.getApplicationLabel(appInfo).toString()
}.getOrNull()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPackagePickerSheet(
    onSelectApp: (packageName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<InstalledAppEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            val seen = HashSet<String>()
            resolveInfos.mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName || !seen.add(pkg)) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                val bitmap = runCatching {
                    info.loadIcon(pm).toBitmap(width = 96, height = 96).asImageBitmap()
                }.getOrNull()
                InstalledAppEntry(packageName = pkg, label = label, icon = bitmap)
            }.sortedBy { it.label.lowercase() }
        }
        isLoading = false
    }

    val filtered = remember(apps, search) {
        val q = search.trim()
        if (q.isEmpty()) apps
        else apps.filter {
            it.label.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }

    PayPingModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.app_picker_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(stringResource(R.string.app_picker_search)) },
                leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (search.isNotEmpty()) {
                    {
                        IconButton(onClick = { search = "" }) {
                            Icon(imageVector = Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                filtered.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.app_picker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { item ->
                            Surface(
                                onClick = {
                                    onSelectApp(item.packageName)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (item.icon != null) {
                                        Image(
                                            bitmap = item.icon,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Apps,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmSimpleDoneSheet(
    reminder: PaymentReminder,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val amountText = MoneyFormat.formatMinorAmount(reminder.amountMinor, reminder.currencyCode)
    PayPingModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PaymentBadgeAvatar(
                    title = reminder.title,
                    badgeIconKey = reminder.badgeIconKey,
                    badgeText = reminder.badgeText,
                    badgeColorArgb = reminder.badgeColorArgb,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$amountText • ${formatLocalDate(reminder.dueDate, language)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_mark_done),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnoozePaymentSheet(
    reminder: PaymentReminder,
    language: AppLanguage,
    onSnoozeToDate: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val today = remember { LocalDate.now() }
    val baseDate = remember(reminder.dueDate, today) {
        if (reminder.dueDate.isBefore(today)) today else reminder.dueDate
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val quickOptions = remember(baseDate) {
        listOf(
            R.string.snooze_plus_1_day to baseDate.plusDays(1),
            R.string.snooze_plus_3_days to baseDate.plusDays(3),
            R.string.snooze_plus_7_days to baseDate.plusDays(7),
            R.string.snooze_plus_1_month to baseDate.plusMonths(1)
        )
    }

    PayPingModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.snooze_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = reminder.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))

            quickOptions.forEach { (labelRes, targetDate) ->
                Surface(
                    onClick = { onSnoozeToDate(targetDate) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Snooze,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = formatLocalDate(targetDate, language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Surface(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.snooze_pick_date),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val todayMillis = remember(today) {
            today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val initialMillis = remember(baseDate) {
            baseDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= todayMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        showDatePicker = false
                        if (selectedMillis != null) {
                            val pickedDate = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onSnoozeToDate(pickedDate)
                        }
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
