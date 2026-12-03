package com.example.ui.screens

import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AuroraConfigProfile
import com.example.model.AuroraConfigsState
import com.example.model.ColorPaletteSeed
import com.example.model.ConfigAvatarPreset
import com.example.model.DrawerLayoutMode
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.model.IconSize
import com.example.model.LauncherPreferences
import com.example.model.ThemeMode
import com.example.model.UiAppearance
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassButtonBorder
import com.example.ui.theme.horizonGlassButtonColors
import com.example.ui.theme.horizonGlassChipBorder
import com.example.ui.theme.horizonGlassChipColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonModalContainerColor
import com.example.ui.theme.horizonTranslucentBorderColor
import com.example.ui.theme.horizonTranslucentInnerColor
import com.example.ui.theme.horizonTranslucentSurfaceColor
import com.example.util.IconPackManager
import com.example.util.WallpaperHelper

private fun avatarPresetIcon(preset: ConfigAvatarPreset): ImageVector = when (preset) {
    ConfigAvatarPreset.PERSONAL -> Icons.Default.Person
    ConfigAvatarPreset.WORK -> Icons.Default.Work
    ConfigAvatarPreset.GAMING -> Icons.Default.SportsEsports
    ConfigAvatarPreset.MINIMAL -> Icons.Default.Spa
    ConfigAvatarPreset.CREATIVE -> Icons.Default.Brush
    ConfigAvatarPreset.NIGHT -> Icons.Default.DarkMode
    ConfigAvatarPreset.NATURE -> Icons.Default.Park
    ConfigAvatarPreset.FOCUS -> Icons.Default.Bolt
}

@Composable
internal fun AuroraConfigAvatar(
    profileName: String,
    avatarPreset: ConfigAvatarPreset,
    customAvatarPath: String?,
    size: Dp,
    showEditBadge: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val bitmap = remember(customAvatarPath) {
        customAvatarPath?.let { path ->
            IconPackManager.decodeSampledBitmap(path, reqSizePx = 256)?.asImageBitmap()
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(avatarPreset.startColorHex),
                            Color(avatarPreset.endColorHex)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = scheme.outlineVariant.copy(alpha = 0.6f),
                    shape = CircleShape
                )
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "$profileName profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = avatarPresetIcon(avatarPreset),
                    contentDescription = "$profileName avatar",
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.52f)
                )
            }
        }

        if (showEditBadge) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
                    .border(2.dp, settingsCardSurfaceColor(), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change profile picture",
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
internal fun AuroraConfigsSamsungHeaderCard(
    configsState: AuroraConfigsState,
    hapticEnabled: Boolean,
    selected: Boolean = false,
    onOpenConfigsPage: () -> Unit,
    onQuickSwitchProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val view = LocalView.current
    val active = configsState.activeProfile ?: return
    val shape = RoundedCornerShape(26.dp)

    Column(
        modifier = if (isHorizonUi) {
            modifier
                .fillMaxWidth()
                .horizonGlassSurface(
                    shape = shape,
                    alphaScale = 1.02f,
                    borderWidth = if (selected) 1.5.dp else 1.dp,
                    isHighlighted = selected
                )
                .testTag("aurora_configs_header_card")
        } else {
            modifier
                .fillMaxWidth()
                .clip(shape)
                .background(settingsCardSurfaceColor())
                .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) scheme.primary else scheme.outlineVariant.copy(alpha = 0.5f),
                    shape = shape
                )
                .testTag("aurora_configs_header_card")
        }
    ) {
        // Samsung One UI Account-style Top Profile Identity Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onOpenConfigsPage)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            AuroraConfigAvatar(
                profileName = active.name,
                avatarPreset = active.avatarPreset,
                customAvatarPath = active.customAvatarPath,
                size = 56.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = active.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(scheme.primaryContainer)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ConFigs",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = scheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Aurora ConFigs • ${active.preferences.uiAppearance.label} • ${active.preferences.themeMode.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (active.subtitle.isNotBlank()) {
                    Text(
                        text = active.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open Aurora ConFigs",
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = scheme.outlineVariant.copy(alpha = 0.35f),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        // Instant 1-tap profile switcher strip right at the top of Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            configsState.profiles.forEach { profile ->
                val isActive = profile.id == active.id
                val chipShape = RoundedCornerShape(20.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .clip(chipShape)
                        .background(
                            when {
                                isHorizonUi && isActive -> horizonTranslucentSurfaceColor(scheme, isHighlighted = true)
                                isHorizonUi -> horizonTranslucentInnerColor(scheme)
                                isActive -> scheme.primaryContainer
                                else -> settingsInnerSurfaceColor()
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = when {
                                isHorizonUi -> horizonTranslucentBorderColor(scheme, isHighlighted = isActive)
                                isActive -> scheme.primary.copy(alpha = 0.7f)
                                else -> scheme.outlineVariant.copy(alpha = 0.45f)
                            },
                            shape = chipShape
                        )
                        .clickable {
                            if (!isActive) {
                                if (hapticEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                                onQuickSwitchProfile(profile.id)
                            }
                        }
                        .padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp)
                        .testTag("aurora_config_quick_chip_${profile.id}")
                ) {
                    AuroraConfigAvatar(
                        profileName = profile.name,
                        avatarPreset = profile.avatarPreset,
                        customAvatarPath = profile.customAvatarPath,
                        size = 24.dp
                    )
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isActive && !isHorizonUi) scheme.onPrimaryContainer else scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Active",
                            tint = scheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isHorizonUi) horizonTranslucentInnerColor(scheme) else settingsInnerSurfaceColor())
                    .border(
                        width = 1.dp,
                        color = if (isHorizonUi) horizonTranslucentBorderColor(scheme)
                        else scheme.outlineVariant.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(onClick = onOpenConfigsPage)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Customize ConFigs",
                    tint = scheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Customize",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AuroraConfigsPage(
    configsState: AuroraConfigsState,
    hapticEnabled: Boolean,
    onSwitchProfile: (String) -> Unit,
    onCreateProfile: (name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, copyFromCurrent: Boolean, pickedPhotoUri: Uri?) -> Unit,
    onUpdateProfileMeta: (profileId: String, name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, clearCustomPhoto: Boolean) -> Unit,
    onSetProfilePhoto: (profileId: String, uri: Uri) -> Unit,
    onUpdateProfilePreferences: (profileId: String, (LauncherPreferences) -> LauncherPreferences) -> Unit,
    onDuplicateProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onGetSuggestedFileName: (String) -> String,
    onGetSuggestedBundleFileName: () -> String,
    onShareConfigFile: (String) -> Unit,
    onShareAllConfigsBundle: () -> Unit,
    onSaveConfigToUri: (String, Uri) -> Unit,
    onSaveBundleToUri: (Uri) -> Unit,
    onImportConfigUri: (Uri) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val view = LocalView.current
    val active = configsState.activeProfile ?: return
    val activePrefs = active.preferences

    var editingProfile by remember { mutableStateOf<AuroraConfigProfile?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingExportProfileId by remember { mutableStateOf<String?>(null) }

    val activePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSetProfilePhoto(active.id, uri)
        }
    }

    val exportSingleConfigLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val targetId = pendingExportProfileId
        pendingExportProfileId = null
        if (uri != null && targetId != null) {
            onSaveConfigToUri(targetId, uri)
        }
    }

    val exportBundleConfigLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            onSaveBundleToUri(uri)
        }
    }

    val importConfigLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportConfigUri(uri)
        }
    }

    val launchSaveProfileConfig: (String) -> Unit = { profileId ->
        pendingExportProfileId = profileId
        exportSingleConfigLauncher.launch(onGetSuggestedFileName(profileId))
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Active Profile Hero Card (Samsung Account Banner style)
        AndroidSettingsCategoryHeader("Active ConFig Profile")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                activePhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("active_config_avatar_button")
                    ) {
                        AuroraConfigAvatar(
                            profileName = active.name,
                            avatarPreset = active.avatarPreset,
                            customAvatarPath = active.customAvatarPath,
                            size = 72.dp,
                            showEditBadge = true
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = active.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (active.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = active.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val activeWallpaper = WallpaperHelper.presetForIndex(activePrefs.wallpaperThemeIndex)
                        Text(
                            text = "${activePrefs.uiAppearance.label} • ${activePrefs.themeMode.label} • ${activeWallpaper.title}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AndroidSettingsActionButton(
                        text = "Edit Name & Picture",
                        icon = Icons.Default.Edit,
                        emphasized = true,
                        onClick = { editingProfile = active },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_active_config_btn")
                    )
                    AndroidSettingsActionButton(
                        text = "Photo",
                        icon = Icons.Default.PhotoLibrary,
                        emphasized = false,
                        onClick = {
                            activePhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }

        // Switch / Manage Profiles List
        AndroidSettingsCategoryHeader("Switch ConFig Profile")
        AndroidSettingsGroupCard {
            configsState.profiles.forEachIndexed { idx, profile ->
                if (idx > 0) AndroidSettingsRowDivider(insetStart = 76.dp)
                val isActive = profile.id == active.id
                val wpTitle = WallpaperHelper.presetForIndex(profile.preferences.wallpaperThemeIndex).title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .background(
                            if (isActive) scheme.primaryContainer.copy(alpha = 0.48f) else Color.Transparent
                        )
                        .clickable {
                            if (!isActive) {
                                if (hapticEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                                onSwitchProfile(profile.id)
                            }
                        }
                        .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)
                        .testTag("aurora_config_row_${profile.id}")
                ) {
                    AuroraConfigAvatar(
                        profileName = profile.name,
                        avatarPreset = profile.avatarPreset,
                        customAvatarPath = profile.customAvatarPath,
                        size = 46.dp
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(scheme.primary.copy(alpha = 0.16f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Active",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = scheme.primary
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${profile.preferences.themeMode.label} • ${profile.preferences.uiAppearance.label} • $wpTitle",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = { editingProfile = profile },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_config_btn_${profile.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Customize ${profile.name}",
                            tint = scheme.onSurfaceVariant
                        )
                    }

                    RadioButton(
                        selected = isActive,
                        onClick = {
                            if (!isActive) {
                                if (hapticEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                                onSwitchProfile(profile.id)
                            }
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = scheme.primary,
                            unselectedColor = scheme.onSurfaceVariant
                        )
                    )
                }
            }

            AndroidSettingsRowDivider(insetStart = 16.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { showCreateDialog = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("create_new_config_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Create New ConFig Profile",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
            }
        }

        // Portable .config File Transfer Between Phones
        AndroidSettingsCategoryHeader("Transfer Between Phones (.config)")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Portable .config File",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(scheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = ".config",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onPrimaryContainer
                        )
                    }
                }

                Text(
                    text = "Export or send ${active.name} as a self-contained .config file (including profile picture, theme, icons & layout) to use on another phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AndroidSettingsActionButton(
                        text = "Share .config",
                        icon = Icons.Default.Share,
                        emphasized = true,
                        onClick = { onShareConfigFile(active.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_active_config_btn")
                    )
                    AndroidSettingsActionButton(
                        text = "Save .config",
                        icon = Icons.Default.Download,
                        emphasized = false,
                        onClick = { launchSaveProfileConfig(active.id) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_active_config_btn")
                    )
                }

                val isHorizonUi = LocalHorizonUiEnabled.current
                OutlinedButton(
                    onClick = { importConfigLauncher.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(16.dp),
                    colors = horizonGlassButtonColors(emphasized = false),
                    border = horizonGlassButtonBorder(emphasized = true)
                        ?: BorderStroke(1.dp, scheme.primary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("import_config_file_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.FileOpen,
                        contentDescription = null,
                        tint = if (isHorizonUi) scheme.onSurface else scheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Import .config File",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isHorizonUi) scheme.onSurface else scheme.primary
                    )
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = if (isHorizonUi) horizonTranslucentBorderColor(scheme).copy(alpha = 0.65f)
                    else scheme.outlineVariant.copy(alpha = 0.35f)
                )

                Text(
                    text = "Transfer All ${configsState.profiles.size} ConFigs Together",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onShareAllConfigsBundle,
                        shape = RoundedCornerShape(14.dp),
                        colors = horizonGlassButtonColors(emphasized = false),
                        border = horizonGlassButtonBorder(emphasized = false)
                            ?: BorderStroke(1.dp, scheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("share_all_configs_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share All .config", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { exportBundleConfigLauncher.launch(onGetSuggestedBundleFileName()) },
                        shape = RoundedCornerShape(14.dp),
                        colors = horizonGlassButtonColors(emphasized = false),
                        border = horizonGlassButtonBorder(emphasized = false)
                            ?: BorderStroke(1.dp, scheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("save_all_configs_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save All .config", fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }

        // Customize Active ConFig Look Directly Here
        AndroidSettingsCategoryHeader("Customize \"${active.name}\" Look")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Any visual changes you make here (or anywhere in Settings) are saved automatically to ${active.name}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )

                Text(
                    text = "UI Style",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UiAppearance.entries.forEach { appearance ->
                        val chipSelected = activePrefs.uiAppearance == appearance
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) { it.copy(uiAppearance = appearance) }
                            },
                            label = { Text(appearance.label, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Text(
                    text = "Theme Mode",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val chipSelected = activePrefs.themeMode == mode
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) { it.copy(themeMode = mode) }
                            },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Text(
                    text = "Accent Color Palette",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorPaletteSeed.entries.forEach { seed ->
                        val selected = activePrefs.colorPaletteSeed == seed
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(seed.primaryColor))
                                .then(
                                    if (selected) Modifier.border(3.dp, scheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable {
                                    onUpdateProfilePreferences(active.id) { it.copy(colorPaletteSeed = seed) }
                                }
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = seed.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Wallpaper & Live Wallpaper",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WallpaperHelper.presets.forEach { preset ->
                        val chipSelected = activePrefs.wallpaperThemeIndex == preset.index
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) {
                                    it.copy(wallpaperThemeIndex = preset.index)
                                }
                            },
                            leadingIcon = if (preset.isLive) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = { Text(preset.title, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Text(
                    text = "Icon Shape & Size",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconShape.entries.forEach { shape ->
                        val chipSelected = activePrefs.iconShape == shape
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) { it.copy(iconShape = shape) }
                            },
                            label = { Text(shape.label, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconSize.entries.forEach { iconSz ->
                        val chipSelected = activePrefs.iconSize == iconSz
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) { it.copy(iconSize = iconSz) }
                            },
                            label = { Text(iconSz.label, fontSize = 11.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Text(
                    text = "Icon Pack Style",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconPackStyle.entries.forEach { pack ->
                        val chipSelected = activePrefs.iconPackStyle == pack
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) { it.copy(iconPackStyle = pack) }
                            },
                            label = { Text(pack.label, fontSize = 11.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Text(
                    text = "App Drawer Layout",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrawerLayoutMode.entries.forEach { mode ->
                        val chipSelected = activePrefs.drawerLayoutMode == mode
                        FilterChip(
                            selected = chipSelected,
                            onClick = {
                                onUpdateProfilePreferences(active.id) { it.copy(drawerLayoutMode = mode) }
                            },
                            label = { Text(mode.label, fontSize = 11.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }
            }

            AndroidSettingsRowDivider(insetStart = 16.dp)
            AndroidSettingsSwitchRow(
                title = "Show App Labels",
                subtitle = "Hide labels for minimal focus profiles",
                checked = activePrefs.showAppLabels,
                onCheckedChange = { checked ->
                    onUpdateProfilePreferences(active.id) { it.copy(showAppLabels = checked) }
                }
            )
            AndroidSettingsRowDivider(insetStart = 16.dp)
            AndroidSettingsSwitchRow(
                title = "Productivity Shelf",
                subtitle = "Show left quick widgets panel in this ConFig",
                checked = activePrefs.enableProductivityShelf,
                onCheckedChange = { checked ->
                    onUpdateProfilePreferences(active.id) { it.copy(enableProductivityShelf = checked) }
                }
            )
            AndroidSettingsRowDivider(insetStart = 16.dp)
            AndroidSettingsSwitchRow(
                title = "Smart Search",
                subtitle = "Include instant search bar access in this ConFig",
                checked = activePrefs.enableSmartSearch,
                onCheckedChange = { checked ->
                    onUpdateProfilePreferences(active.id) { it.copy(enableSmartSearch = checked) }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    editingProfile?.let { target ->
        // Always reflect latest profile data from configsState
        val liveTarget = configsState.profiles.firstOrNull { it.id == target.id }
        if (liveTarget != null) {
            AuroraConfigEditorDialog(
                profile = liveTarget,
                canDelete = configsState.profiles.size > 1,
                onSaveMeta = { name, subtitle, preset, clearCustomPhoto ->
                    onUpdateProfileMeta(liveTarget.id, name, subtitle, preset, clearCustomPhoto)
                    editingProfile = null
                },
                onPickPhoto = { uri ->
                    onSetProfilePhoto(liveTarget.id, uri)
                },
                onDuplicate = {
                    onDuplicateProfile(liveTarget.id)
                    editingProfile = null
                },
                onShareConfig = {
                    onShareConfigFile(liveTarget.id)
                },
                onSaveConfigFile = {
                    launchSaveProfileConfig(liveTarget.id)
                },
                onDelete = {
                    onDeleteProfile(liveTarget.id)
                    editingProfile = null
                },
                onDismiss = { editingProfile = null }
            )
        }
    }

    if (showCreateDialog) {
        AuroraConfigCreateDialog(
            onCreate = { name, subtitle, preset, copyCurrent, photoUri ->
                onCreateProfile(name, subtitle, preset, copyCurrent, photoUri)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuroraConfigEditorDialog(
    profile: AuroraConfigProfile,
    canDelete: Boolean,
    onSaveMeta: (name: String, subtitle: String, preset: ConfigAvatarPreset, clearCustomPhoto: Boolean) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onDuplicate: () -> Unit,
    onShareConfig: () -> Unit,
    onSaveConfigFile: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var subtitle by remember(profile.id) { mutableStateOf(profile.subtitle) }
    var selectedPreset by remember(profile.id) { mutableStateOf(profile.avatarPreset) }
    var clearPhoto by remember(profile.id) { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            clearPhoto = false
            onPickPhoto(uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isHorizonUi) horizonModalContainerColor(scheme) else scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurface,
        title = {
            Text(
                text = "Customize ConFig Profile",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AuroraConfigAvatar(
                        profileName = name.ifBlank { profile.name },
                        avatarPreset = selectedPreset,
                        customAvatarPath = if (clearPhoto) null else profile.customAvatarPath,
                        size = 64.dp
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, scheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose Photo", fontSize = 12.sp)
                        }
                        if (!clearPhoto && profile.customAvatarPath != null) {
                            TextButton(
                                onClick = { clearPhoto = true },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Text("Use Preset Badge Instead", fontSize = 12.sp, color = scheme.error)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    placeholder = { Text("e.g., Work, Gaming, Weekend") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("config_name_input")
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Description / Tagline") },
                    placeholder = { Text("Short note for this setup") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("config_subtitle_input")
                )

                Text(
                    text = "Avatar Badge Picture",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ConfigAvatarPreset.entries.forEach { preset ->
                        val isSelected = selectedPreset == preset
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedPreset = preset
                                    clearPhoto = true
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(preset.startColorHex),
                                                Color(preset.endColorHex)
                                            )
                                        )
                                    )
                                    .then(
                                        if (isSelected) Modifier.border(2.5.dp, scheme.onSurface, CircleShape)
                                        else Modifier
                                    )
                            ) {
                                Icon(
                                    imageVector = avatarPresetIcon(preset),
                                    contentDescription = preset.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) scheme.primary else scheme.onSurfaceVariant,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onShareConfig,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share .config", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSaveConfigFile,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save .config", fontSize = 12.sp, maxLines = 1)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDuplicate,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Duplicate", fontSize = 12.sp)
                    }
                    if (canDelete) {
                        OutlinedButton(
                            onClick = onDelete,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, scheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = scheme.error,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete", fontSize = 12.sp, color = scheme.error)
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveMeta(name, subtitle, selectedPreset, clearPhoto) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary
                ),
                modifier = Modifier.testTag("save_config_meta_btn")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AuroraConfigCreateDialog(
    onCreate: (name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, copyFromCurrent: Boolean, pickedPhotoUri: Uri?) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf(ConfigAvatarPreset.CREATIVE) }
    var copyFromCurrent by remember { mutableStateOf(true) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isHorizonUi) horizonModalContainerColor(scheme) else scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurface,
        title = {
            Text(
                text = "New ConFig Profile",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(selectedPreset.startColorHex),
                                        Color(selectedPreset.endColorHex)
                                    )
                                )
                            )
                    ) {
                        Icon(
                            imageVector = if (pickedPhotoUri != null) Icons.Default.CheckCircle else avatarPresetIcon(selectedPreset),
                            contentDescription = selectedPreset.label,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, scheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (pickedPhotoUri != null) "Photo Selected" else "Pick Profile Photo",
                            fontSize = 12.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    placeholder = { Text("e.g., Study, Travel, Weekend") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_config_name_input")
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Tagline (optional)") },
                    placeholder = { Text("Custom launcher look") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Avatar Badge",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConfigAvatarPreset.entries.forEach { preset ->
                        val isSelected = selectedPreset == preset
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(preset.startColorHex),
                                            Color(preset.endColorHex)
                                        )
                                    )
                                )
                                .then(
                                    if (isSelected) Modifier.border(2.5.dp, scheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable {
                                    selectedPreset = preset
                                    pickedPhotoUri = null
                                }
                        ) {
                            Icon(
                                imageVector = avatarPresetIcon(preset),
                                contentDescription = preset.label,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isHorizonUi) horizonTranslucentInnerColor(scheme) else settingsInnerSurfaceColor())
                        .clickable { copyFromCurrent = !copyFromCurrent }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Start from current look",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = if (copyFromCurrent) "Copies current theme, icons & wallpaper" else "Starts from clean default Aurora look",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = copyFromCurrent,
                        onCheckedChange = { copyFromCurrent = it }
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        name.trim().ifBlank { "Custom ConFig" },
                        subtitle.trim(),
                        selectedPreset,
                        copyFromCurrent,
                        pickedPhotoUri
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary
                ),
                modifier = Modifier.testTag("confirm_create_config_btn")
            ) {
                Text("Create & Switch", fontWeight = FontWeight.Bold)
            }
        }
    )
}
