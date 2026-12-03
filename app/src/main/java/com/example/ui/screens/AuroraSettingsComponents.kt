package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppItem
import com.example.model.ColorPaletteSeed
import com.example.model.DrawerLayoutMode
import com.example.model.IconPackStyle
import com.example.model.IconSize
import com.example.model.LauncherPreferences
import com.example.model.ThemeMode
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassButton
import com.example.ui.theme.horizonGlassButtonBorder
import com.example.ui.theme.horizonGlassButtonColors
import com.example.ui.theme.horizonGlassChipBorder
import com.example.ui.theme.horizonGlassChipColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonModalContainerColor
import com.example.ui.theme.horizonTranslucentBorderColor
import com.example.ui.theme.horizonTranslucentButtonColor
import com.example.ui.theme.horizonTranslucentInnerColor
import com.example.ui.theme.horizonTranslucentSurfaceColor
import com.example.util.IconPackManager
import com.example.util.ImportedIconPackState
import com.example.util.WallpaperHelper

@Composable
internal fun settingsCardSurfaceColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return lerp(scheme.surface, scheme.surfaceVariant, 0.45f)
}

@Composable
internal fun settingsInnerSurfaceColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return lerp(scheme.surfaceVariant, scheme.background, 0.25f)
}

@Composable
internal fun AndroidSettingsTopBar(
    title: String,
    subtitle: String? = null,
    showBack: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .heightIn(min = 52.dp)
    ) {
        if (showBack) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .then(
                        if (isHorizonUi) Modifier.horizonGlassButton(CircleShape, emphasized = false)
                        else Modifier
                    )
                    .testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = scheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (showBack) 21.sp else 25.sp
                ),
                color = scheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .then(
                    if (isHorizonUi) Modifier.horizonGlassButton(CircleShape, emphasized = false)
                    else Modifier
                )
                .testTag("close_settings_button")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Settings",
                tint = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun AndroidSettingsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val shape = RoundedCornerShape(28.dp)

    val containerMod = if (isHorizonUi) {
        Modifier.horizonGlassSurface(
            shape = shape,
            alphaScale = 1.04f,
            borderWidth = if (query.isNotBlank()) 1.5.dp else 1.dp,
            isHighlighted = query.isNotBlank()
        )
    } else {
        Modifier
            .clip(shape)
            .background(settingsCardSurfaceColor())
            .border(
                width = if (query.isNotBlank()) 1.5.dp else 1.dp,
                color = if (query.isNotBlank()) scheme.primary.copy(alpha = 0.65f) else scheme.outlineVariant.copy(alpha = 0.55f),
                shape = shape
            )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(containerMod)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("settings_search_input")
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search settings",
            tint = scheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.weight(1f)
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search settings",
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun AndroidSettingsCategoryHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp
        ),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
internal fun AndroidSettingsGroupCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val shape = RoundedCornerShape(cornerRadius)

    val boxMod = if (isHorizonUi) {
        modifier
            .fillMaxWidth()
            .horizonGlassSurface(shape = shape, alphaScale = 1.0f)
    } else {
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(settingsCardSurfaceColor())
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.45f), shape)
    }

    Column(
        modifier = boxMod,
        content = content
    )
}

@Composable
internal fun AndroidSettingsRowDivider(insetStart: Dp = 68.dp) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    HorizontalDivider(
        thickness = 1.dp,
        color = if (isHorizonUi) horizonTranslucentBorderColor(scheme).copy(alpha = 0.65f)
        else scheme.outlineVariant.copy(alpha = 0.4f),
        modifier = Modifier.padding(start = insetStart, end = 16.dp)
    )
}

@Composable
internal fun AndroidSettingsIconBadge(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    selected: Boolean = false,
    size: Dp = 40.dp
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val bgColor = when {
        isHorizonUi && selected -> horizonTranslucentButtonColor(scheme, emphasized = true)
        isHorizonUi -> horizonTranslucentInnerColor(scheme)
        selected -> scheme.primary
        else -> tint.copy(alpha = 0.16f)
    }
    val fgColor = when {
        isHorizonUi && selected -> scheme.onSurface
        selected -> scheme.onPrimary
        else -> tint
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (isHorizonUi) {
                    Modifier.border(
                        1.dp,
                        horizonTranslucentBorderColor(scheme, isHighlighted = selected),
                        CircleShape
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fgColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun AndroidSettingsNavRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    selected: Boolean = false,
    showChevron: Boolean = true,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val rowBg = when {
        selected && isHorizonUi -> horizonTranslucentSurfaceColor(scheme, isHighlighted = true)
        selected -> scheme.primaryContainer.copy(alpha = 0.65f)
        else -> Color.Transparent
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        AndroidSettingsIconBadge(
            icon = icon,
            tint = iconTint,
            selected = selected
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) {
                        scheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        scheme.onSurfaceVariant
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!badgeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(scheme.primary.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
            }
        }

        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
internal fun AndroidSettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    switchTag: String? = null,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            AndroidSettingsIconBadge(
                icon = icon,
                tint = iconTint,
                selected = false
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = scheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTag != null) Modifier.testTag(switchTag) else Modifier
        )
    }
}

@Composable
internal fun AndroidSettingsRadioRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            AndroidSettingsIconBadge(
                icon = icon,
                tint = iconTint,
                selected = selected
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = scheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = scheme.primary,
                unselectedColor = scheme.onSurfaceVariant
            )
        )
    }
}

@Composable
internal fun AndroidSettingsActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = true,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = if (isHorizonUi) {
            horizonGlassButtonColors(emphasized = emphasized)
        } else if (emphasized) {
            ButtonDefaults.buttonColors(
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary
            )
        } else {
            ButtonDefaults.filledTonalButtonColors(
                containerColor = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer
            )
        },
        border = horizonGlassButtonBorder(emphasized = emphasized),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun DashedUploadBox(
    subtitle: String,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val strokeColor = scheme.primary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isHorizonUi) {
                    Modifier.horizonGlassSurface(shape = RoundedCornerShape(18.dp), alphaScale = 0.9f)
                } else {
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(settingsInnerSurfaceColor().copy(alpha = 0.55f))
                }
            )
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(96.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                )
                drawRoundRect(
                    color = strokeColor,
                    style = stroke,
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
            }
            if (isLoading) {
                CircularProgressIndicator(
                    color = strokeColor,
                    strokeWidth = 3.5.dp,
                    modifier = Modifier.size(36.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.UploadFile,
                    contentDescription = "Import icon pack",
                    tint = strokeColor,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AndroidCustomThemeModal(
    preferences: LauncherPreferences,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val isHorizonUi = LocalHorizonUiEnabled.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isHorizonUi) horizonModalContainerColor(scheme) else scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurface,
        title = {
            Text(
                text = "Custom Palette & Wallpaper",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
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
                        val chipSelected = preferences.themeMode == mode
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onUpdatePreferences { it.copy(themeMode = mode) } },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Text(
                    text = "Accent Palette Seed",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorPaletteSeed.entries.forEach { seed ->
                        val selected = preferences.colorPaletteSeed == seed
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
                                    onUpdatePreferences { it.copy(colorPaletteSeed = seed) }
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
                    text = "Built-in & Live Wallpapers",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WallpaperHelper.presets.forEach { preset ->
                        val chipSelected = preferences.wallpaperThemeIndex == preset.index
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onUpdatePreferences { it.copy(wallpaperThemeIndex = preset.index) } },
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { WallpaperHelper.openLiveWallpaperChooser(context) },
                        shape = RoundedCornerShape(14.dp),
                        colors = horizonGlassButtonColors(emphasized = false),
                        border = horizonGlassButtonBorder(emphasized = false) ?: BorderStroke(1.dp, scheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Live Picker", fontSize = 12.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { WallpaperHelper.openSystemWallpaperChooser(context) },
                        shape = RoundedCornerShape(14.dp),
                        colors = horizonGlassButtonColors(emphasized = false),
                        border = horizonGlassButtonBorder(emphasized = false) ?: BorderStroke(1.dp, scheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wallpaper,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("System", fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AndroidIconPackModal(
    preferences: LauncherPreferences,
    hiddenApps: List<AppItem>,
    allApps: List<AppItem>,
    importedIconPack: ImportedIconPackState,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onAssignAppIcon: (String, String?) -> Unit,
    onClearImportedPack: () -> Unit,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onUnhideApp: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    var showMapperDialog by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isHorizonUi) horizonModalContainerColor(scheme) else scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurface,
        title = {
            Text(
                text = "Icon Pack & Layout",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Import Icon Pack",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isHorizonUi) horizonTranslucentInnerColor(scheme) else settingsInnerSurfaceColor())
                        .padding(12.dp)
                ) {
                    if (importedIconPack.totalIcons > 0) {
                        Text(
                            text = importedIconPack.packName ?: "Custom Pack",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${importedIconPack.totalIcons} icons loaded • ${importedIconPack.matchedCount} apps matched",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = { showMapperDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Assign Icons", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            TextButton(onClick = onClearImportedPack) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove imported icon pack",
                                    tint = scheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remove", color = scheme.error, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Text(
                            text = "Select a .zip, .apk, icon image(s), or an extracted icon folder.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onImportFilesClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pick File", fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onImportFolderClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pick Folder", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }

                Text(
                    text = "Icon Pack Style",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconPackStyle.entries.forEach { style ->
                        val selected = preferences.iconPackStyle == style
                        val subtitleText = if (style == IconPackStyle.IMPORTED_CUSTOM && importedIconPack.totalIcons == 0) {
                            "Tap to import .zip, .apk, or image icons from your files"
                        } else {
                            style.description
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isHorizonUi && selected -> horizonTranslucentSurfaceColor(scheme, isHighlighted = true)
                                        isHorizonUi -> horizonTranslucentInnerColor(scheme)
                                        selected -> scheme.primaryContainer
                                        else -> settingsInnerSurfaceColor()
                                    }
                                )
                                .clickable {
                                    if (style == IconPackStyle.IMPORTED_CUSTOM && importedIconPack.totalIcons == 0) {
                                        onImportFilesClick()
                                    } else {
                                        onUpdatePreferences { it.copy(iconPackStyle = style) }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected && !isHorizonUi) scheme.onPrimaryContainer else scheme.onSurface
                                )
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected && !isHorizonUi) scheme.onPrimaryContainer.copy(alpha = 0.8f) else scheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = scheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Icon Size",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconSize.entries.forEach { size ->
                        val chipSelected = preferences.iconSize == size
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onUpdatePreferences { it.copy(iconSize = size) } },
                            label = { Text(size.label, fontSize = 11.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isHorizonUi) horizonTranslucentInnerColor(scheme) else settingsInnerSurfaceColor())
                        .clickable {
                            onUpdatePreferences { it.copy(showAppLabels = !it.showAppLabels) }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Show App Labels",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Switch(
                        checked = preferences.showAppLabels,
                        onCheckedChange = { checked ->
                            onUpdatePreferences { it.copy(showAppLabels = checked) }
                        }
                    )
                }

                Text(
                    text = "Drawer Layout",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrawerLayoutMode.entries.forEach { mode ->
                        val chipSelected = preferences.drawerLayoutMode == mode
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onUpdatePreferences { it.copy(drawerLayoutMode = mode) } },
                            label = { Text(mode.label, fontSize = 11.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }

                if (hiddenApps.isNotEmpty()) {
                    Text(
                        text = "Hidden Apps (${hiddenApps.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = scheme.primary
                    )
                    hiddenApps.forEach { app ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isHorizonUi) horizonTranslucentInnerColor(scheme) else settingsInnerSurfaceColor())
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = app.displayLabel,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            IconButton(onClick = { onUnhideApp(app) }) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Unhide",
                                    tint = scheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    )

    if (showMapperDialog && importedIconPack.allIcons.isNotEmpty()) {
        AndroidManualIconAssignDialog(
            allApps = allApps,
            importedIconPack = importedIconPack,
            onAssignAppIcon = onAssignAppIcon,
            onDismiss = { showMapperDialog = false }
        )
    }
}

@Composable
internal fun AndroidManualIconAssignDialog(
    allApps: List<AppItem>,
    importedIconPack: ImportedIconPackState,
    onAssignAppIcon: (String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    var selectedApp by remember { mutableStateOf<AppItem?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isHorizonUi) horizonModalContainerColor(scheme) else scheme.surface,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurface,
        title = {
            Text(
                text = if (selectedApp == null) "Tap an App to Customize" else "Choose Icon for ${selectedApp!!.displayLabel}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            if (selectedApp == null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    allApps.forEach { app ->
                        val mappedPath = importedIconPack.packageToPath[app.packageName]
                        val mappedBmp = remember(mappedPath) {
                            mappedPath?.let { IconPackManager.decodeSampledBitmap(it, 96)?.asImageBitmap() }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(settingsInnerSurfaceColor())
                                .clickable { selectedApp = app }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (mappedPath != null) "Custom icon active" else "Default icon • Tap to assign",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            if (mappedBmp != null) {
                                Image(
                                    bitmap = mappedBmp,
                                    contentDescription = app.displayLabel,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                        }
                    }
                }
            } else {
                val targetApp = selectedApp!!
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            onAssignAppIcon(targetApp.packageName, null)
                            selectedApp = null
                        }
                    ) {
                        Text("Reset to Auto / Default", fontSize = 12.sp)
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                    ) {
                        items(importedIconPack.allIcons.take(200), key = { it.filePath }) { iconEntry ->
                            val bmp = remember(iconEntry.filePath) {
                                IconPackManager.decodeSampledBitmap(iconEntry.filePath, 128)?.asImageBitmap()
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(settingsInnerSurfaceColor())
                                    .clickable {
                                        onAssignAppIcon(targetApp.packageName, iconEntry.filePath)
                                        selectedApp = null
                                    }
                                    .padding(6.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = iconEntry.displayName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedApp != null) {
                TextButton(onClick = { selectedApp = null }) {
                    Text("Back", fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}
