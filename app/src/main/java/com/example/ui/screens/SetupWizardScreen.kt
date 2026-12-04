package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppIconType
import com.example.model.AppItem
import com.example.model.AuroraConfigsState
import com.example.model.ColorPaletteSeed
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.model.LauncherPreferences
import com.example.model.ThemeMode
import com.example.model.UiAppearance
import com.example.ui.components.AppIconGraphic
import com.example.ui.components.getIconShape
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassButton
import com.example.ui.theme.horizonGlassButtonBorder
import com.example.ui.theme.horizonGlassButtonColors
import com.example.ui.theme.horizonGlassChipBorder
import com.example.ui.theme.horizonGlassChipColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonModalContainerColor
import com.example.ui.theme.horizonScreenBackground
import com.example.ui.theme.horizonTranslucentBorderColor
import com.example.ui.theme.horizonTranslucentInnerColor
import com.example.ui.theme.horizonTranslucentSurfaceColor

private const val TOTAL_SETUP_STEPS = 5

@Composable
fun SetupWizardScreen(
    preferences: LauncherPreferences,
    auroraConfigs: AuroraConfigsState = AuroraConfigsState(),
    previewApps: List<AppItem> = emptyList(),
    isDefaultLauncher: Boolean,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onImportAuroraConfigFromUri: (Uri) -> Unit,
    onCompleteSetup: () -> Unit
) {
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var showSetDefaultPrompt by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    val configPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportAuroraConfigFromUri(uri)
        }
    }

    BackHandler {
        if (currentStep > 0) {
            currentStep -= 1
        } else {
            onCompleteSetup()
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .horizonScreenBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("first_time_setup_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top progress & skip bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentStep > 0) {
                        IconButton(
                            onClick = { currentStep -= 1 },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .then(
                                    if (isHorizonUi) Modifier.horizonGlassButton(CircleShape, emphasized = false)
                                    else Modifier
                                )
                                .testTag("setup_top_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous step",
                                tint = scheme.onBackground
                            )
                        }
                    }
                    Text(
                        text = "Step ${currentStep + 1} of $TOTAL_SETUP_STEPS",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = onCompleteSetup,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("setup_skip_button")
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.primary
                    )
                }
            }

            // Segmented step progress bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 14.dp)
            ) {
                for (index in 0 until TOTAL_SETUP_STEPS) {
                    val active = index <= currentStep
                    val weightFill by animateFloatAsState(
                        targetValue = if (active) 1f else 0f,
                        label = "setup_step_fill_$index"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isHorizonUi) horizonTranslucentInnerColor(scheme)
                                else scheme.surfaceVariant
                            )
                    ) {
                        if (weightFill > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(weightFill)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(scheme.primary)
                            )
                        }
                    }
                }
            }

            // Step content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 4 } + fadeOut())
                        }
                    },
                    label = "setup_step_transition"
                ) { step ->
                    when (step) {
                        0 -> WelcomeSetupStep()
                        1 -> ImportConfigSetupStep(
                            auroraConfigs = auroraConfigs,
                            onImportConfigClick = {
                                configPickerLauncher.launch(arrayOf("*/*"))
                            }
                        )
                        2 -> AppearanceSetupStep(
                            preferences = preferences,
                            onUpdatePreferences = onUpdatePreferences
                        )
                        3 -> IconsAndWorkspaceStep(
                            preferences = preferences,
                            previewApps = previewApps,
                            onUpdatePreferences = onUpdatePreferences
                        )
                        else -> FinishSetupStep(
                            preferences = preferences,
                            isDefaultLauncher = isDefaultLauncher,
                            onSetDefaultLauncher = onSetDefaultLauncher
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep -= 1 },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isHorizonUi) horizonTranslucentBorderColor(scheme, isHighlighted = false)
                            else scheme.outlineVariant
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("setup_back_button")
                    ) {
                        Text("Back", fontWeight = FontWeight.SemiBold)
                    }
                }

                Button(
                    onClick = {
                        if (currentStep < TOTAL_SETUP_STEPS - 1) {
                            currentStep += 1
                        } else if (!isDefaultLauncher) {
                            showSetDefaultPrompt = true
                        } else {
                            onCompleteSetup()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = if (isHorizonUi) {
                        horizonGlassButtonColors(emphasized = true)
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    },
                    border = horizonGlassButtonBorder(emphasized = true),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag(
                            if (currentStep < TOTAL_SETUP_STEPS - 1) "setup_next_button"
                            else "setup_finish_button"
                        )
                ) {
                    Text(
                        text = when (currentStep) {
                            0 -> "Get Started"
                            1 -> "Continue without importing"
                            TOTAL_SETUP_STEPS - 1 -> "Finish & Launch"
                            else -> "Continue"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (currentStep < TOTAL_SETUP_STEPS - 1) {
                            Icons.AutoMirrored.Filled.ArrowForward
                        } else {
                            Icons.Default.Check
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showSetDefaultPrompt && !isDefaultLauncher) {
        AlertDialog(
            onDismissRequest = { showSetDefaultPrompt = false },
            containerColor = if (isHorizonUi) horizonModalContainerColor(scheme) else scheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = scheme.primary
                )
            },
            title = {
                Text(
                    text = "Set Aurora as your default launcher?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Setting Aurora Launcher Prerelease as your default home app ensures pressing the Home button or swiping home always brings you back here."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSetDefaultPrompt = false
                        onSetDefaultLauncher()
                    },
                    colors = if (isHorizonUi) {
                        horizonGlassButtonColors(emphasized = true)
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    border = horizonGlassButtonBorder(emphasized = true),
                    modifier = Modifier.testTag("setup_prompt_set_default_btn")
                ) {
                    Text("Set as Default", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSetDefaultPrompt = false
                        onCompleteSetup()
                    },
                    modifier = Modifier.testTag("setup_prompt_not_now_btn")
                ) {
                    Text("Not now")
                }
            }
        )
    }
}

@Composable
private fun WelcomeSetupStep() {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF000001))
                .border(1.5.dp, scheme.outlineVariant, RoundedCornerShape(28.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_aurora_icon),
                contentDescription = "Aurora Launcher Prerelease",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Welcome to Aurora Launcher Prerelease",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = scheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Let's personalize your home screen, visual style, and icons in just a few taps.",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        SetupFeatureCard(
            icon = Icons.Default.Palette,
            title = "Aurora UI & Horizon Glass",
            subtitle = "Switch anytime between crisp Material 3 solid surfaces and flat translucent Horizon glass."
        )
        Spacer(modifier = Modifier.height(10.dp))
        SetupFeatureCard(
            icon = Icons.Default.Style,
            title = "Aurora Icons & Adaptive Shapes",
            subtitle = "Minimalist monochrome icons tinted to your wallpaper or custom imported icon packs."
        )
        Spacer(modifier = Modifier.height(10.dp))
        SetupFeatureCard(
            icon = Icons.Default.Dashboard,
            title = "Aurora ConFigs Profiles",
            subtitle = "Save and switch Work, Gaming, and Personal setups or transfer them via .config files."
        )
    }
}

@Composable
private fun ImportConfigSetupStep(
    auroraConfigs: AuroraConfigsState,
    onImportConfigClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "Import config",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onBackground
        )
        Text(
            text = "Have an Aurora .config file from another phone? Import it now to restore your theme, layout, and Aurora ConFigs profiles.",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        SetupCardContainer(
            highlighted = true,
            onClick = onImportConfigClick,
            modifier = Modifier.testTag("setup_import_config_card")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileOpen,
                            contentDescription = "Import .config file",
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Restore from .config file",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                        Text(
                            text = "Supports single profile or full Aurora ConFigs bundle exports",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onImportConfigClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isHorizonUi) {
                        horizonGlassButtonColors(emphasized = true)
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = scheme.primary,
                            contentColor = scheme.onPrimary
                        )
                    },
                    border = horizonGlassButtonBorder(emphasized = true),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("setup_import_config_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FileOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Choose .config File", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (auroraConfigs.profiles.isNotEmpty()) {
            SetupCardContainer {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Loaded Aurora ConFigs (${auroraConfigs.profiles.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = scheme.primary
                    )
                    auroraConfigs.profiles.take(4).forEach { profile ->
                        val isActive = profile.id == auroraConfigs.activeProfileId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = profile.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isActive) {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = scheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSetupStep(
    preferences: LauncherPreferences,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonSelected = preferences.uiAppearance == UiAppearance.HORIZON_UI

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "Choose your UI style",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onBackground
        )
        Text(
            text = "Pick how panels, dock, and overlays look across your launcher.",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        // UI Appearance Selector Cards
        UiAppearance.entries.forEach { appearance ->
            val selected = preferences.uiAppearance == appearance
            SetupCardContainer(
                highlighted = selected,
                onClick = { onUpdatePreferences { it.copy(uiAppearance = appearance) } },
                modifier = Modifier.testTag("setup_appearance_${appearance.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appearance.label,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = appearance.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = scheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // Theme Mode
        SetupCardContainer {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Theme Brightness",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = preferences.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdatePreferences { it.copy(themeMode = mode) } },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = setupChipColors(isHorizonSelected),
                            border = setupChipBorder(isHorizonSelected, selected)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Accent Palette",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ColorPaletteSeed.entries.forEach { seed ->
                        val selected = preferences.colorPaletteSeed == seed && !preferences.dynamicWallpaperColors
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdatePreferences {
                                    it.copy(
                                        colorPaletteSeed = seed,
                                        dynamicWallpaperColors = false
                                    )
                                }
                            },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(seed.primaryColor))
                                )
                            },
                            label = { Text(seed.label, fontSize = 12.sp) },
                            colors = setupChipColors(isHorizonSelected),
                            border = setupChipBorder(isHorizonSelected, selected)
                        )
                    }
                    val wallpaperDynamic = preferences.dynamicWallpaperColors
                    FilterChip(
                        selected = wallpaperDynamic,
                        onClick = {
                            onUpdatePreferences { it.copy(dynamicWallpaperColors = true) }
                        },
                        label = { Text("Wallpaper Dynamic", fontSize = 12.sp) },
                        colors = setupChipColors(isHorizonSelected),
                        border = setupChipBorder(isHorizonSelected, wallpaperDynamic)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconsAndWorkspaceStep(
    preferences: LauncherPreferences,
    previewApps: List<AppItem>,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    val fallbackSampleApps = remember {
        listOf(
            AppItem(
                id = "sample_phone",
                packageName = "com.sample.phone",
                label = "Phone",
                category = AppCategory.COMMUNICATION,
                iconColor = 0xFF1976D2,
                iconType = AppIconType.BUILTIN_CODE,
                iconGlyphName = "phone"
            ),
            AppItem(
                id = "sample_drive",
                packageName = "com.sample.drive",
                label = "Drive",
                category = AppCategory.PRODUCTIVITY,
                iconColor = 0xFF0F9D58,
                iconType = AppIconType.BUILTIN_CODE,
                iconGlyphName = "drive"
            ),
            AppItem(
                id = "sample_contacts",
                packageName = "com.sample.contacts",
                label = "Contacts",
                category = AppCategory.COMMUNICATION,
                iconColor = 0xFF0288D1,
                iconType = AppIconType.BUILTIN_CODE,
                iconGlyphName = "contacts"
            ),
            AppItem(
                id = "sample_youtube",
                packageName = "com.sample.youtube",
                label = "YouTube",
                category = AppCategory.MEDIA,
                iconColor = 0xFFFF0000,
                iconType = AppIconType.BUILTIN_CODE,
                iconGlyphName = "youtube"
            )
        )
    }
    val sampleApps = remember(previewApps) {
        if (previewApps.size >= 4) previewApps.take(4) else fallbackSampleApps
    }

    val selectablePacks = remember {
        IconPackStyle.entries.filter { it != IconPackStyle.IMPORTED_CUSTOM }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = "Icons & workspace",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onBackground
        )
        Text(
            text = "Preview your home icons and enable the tools you want at hand.",
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        // Live Icon Preview Card
        SetupCardContainer {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val shape = getIconShape(preferences.iconPackStyle, preferences.iconShape)
                    sampleApps.forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(64.dp)
                        ) {
                            AppIconGraphic(
                                app = app,
                                style = preferences.iconPackStyle,
                                size = 50.dp,
                                shape = shape,
                                context = context
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = app.displayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Icon Pack & Shape Selectors
        SetupCardContainer {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Icon Pack",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectablePacks.forEach { style ->
                        val selected = preferences.iconPackStyle == style
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdatePreferences { it.copy(iconPackStyle = style) } },
                            label = { Text(style.label, fontSize = 12.sp) },
                            colors = setupChipColors(isHorizonUi),
                            border = setupChipBorder(isHorizonUi, selected)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Icon Shape",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconShape.entries.forEach { shapeOption ->
                        val selected = preferences.iconShape == shapeOption
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdatePreferences { it.copy(iconShape = shapeOption) } },
                            label = { Text(shapeOption.label, fontSize = 12.sp) },
                            colors = setupChipColors(isHorizonUi),
                            border = setupChipBorder(isHorizonUi, selected)
                        )
                    }
                }
            }
        }

        // Workspace toggles
        SetupCardContainer {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SetupToggleRow(
                    icon = Icons.Default.Search,
                    title = "Smart Search",
                    subtitle = "Swipe down or tap search to find apps & calculate math",
                    checked = preferences.enableSmartSearch,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences { it.copy(enableSmartSearch = enabled) }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                SetupToggleRow(
                    icon = Icons.Default.Dashboard,
                    title = "Productivity Shelf",
                    subtitle = "Quick notes, tasks, habits & toggles beside your home screen",
                    checked = preferences.enableProductivityShelf,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences { it.copy(enableProductivityShelf = enabled) }
                    }
                )
            }
        }
    }
}

@Composable
private fun FinishSetupStep(
    preferences: LauncherPreferences,
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = if (isDefaultLauncher) "Aurora is your default launcher" else "Set Aurora as default launcher",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onBackground
        )
        Text(
            text = if (isDefaultLauncher) {
                "You're all set. Pressing Home will always open Aurora Launcher Prerelease."
            } else {
                "Would you like to make Aurora Launcher Prerelease your default home app so pressing Home always returns here?"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )

        SetupCardContainer(highlighted = true) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDefaultLauncher) scheme.primaryContainer
                                else scheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = if (isDefaultLauncher) Icons.Default.CheckCircle else Icons.Default.Home,
                            contentDescription = null,
                            tint = if (isDefaultLauncher) scheme.onPrimaryContainer else scheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDefaultLauncher) "Default Home App Active" else "Set as Default Launcher",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                        Text(
                            text = if (isDefaultLauncher) {
                                "Aurora Launcher Prerelease is configured as your system launcher."
                            } else {
                                "Tap below to choose Aurora Launcher Prerelease in Android's Home App prompt."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                if (!isDefaultLauncher) {
                    Button(
                        onClick = onSetDefaultLauncher,
                        shape = RoundedCornerShape(14.dp),
                        colors = if (isHorizonUi) {
                            horizonGlassButtonColors(emphasized = true)
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = scheme.primary,
                                contentColor = scheme.onPrimary
                            )
                        },
                        border = horizonGlassButtonBorder(emphasized = true),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("setup_set_default_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Set as Default Launcher", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        SetupCardContainer {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Your Configuration",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.primary
                )
                SetupSummaryRow("UI Appearance", preferences.uiAppearance.label)
                SetupSummaryRow("Theme", preferences.themeMode.label)
                SetupSummaryRow("Icon Pack", preferences.iconPackStyle.label)
                SetupSummaryRow("Icon Shape", preferences.iconShape.label)
                SetupSummaryRow(
                    "Workspace Tools",
                    buildList {
                        if (preferences.enableSmartSearch) add("Smart Search")
                        if (preferences.enableProductivityShelf) add("Productivity Shelf")
                    }.ifEmpty { listOf("Minimal Home Only") }.joinToString(" • ")
                )
            }
        }
    }
}

@Composable
private fun SetupFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val scheme = MaterialTheme.colorScheme
    SetupCardContainer {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(scheme.primary.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SetupToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SetupSummaryRow(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SetupCardContainer(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current
    val shape = RoundedCornerShape(22.dp)

    val baseMod = if (isHorizonUi) {
        modifier.horizonGlassSurface(
            shape = shape,
            borderWidth = if (highlighted) 1.5.dp else 1.dp,
            isHighlighted = highlighted
        )
    } else {
        val fill = if (highlighted) {
            lerp(scheme.primaryContainer, scheme.surface, 0.35f)
        } else {
            lerp(scheme.surface, scheme.surfaceVariant, 0.45f)
        }
        val borderColor = if (highlighted) scheme.primary else scheme.outlineVariant
        modifier
            .clip(shape)
            .background(fill)
            .border(if (highlighted) 1.5.dp else 1.dp, borderColor, shape)
    }

    Box(
        modifier = baseMod
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        content()
    }
}

@Composable
private fun setupChipColors(isHorizon: Boolean) = if (isHorizon) {
    horizonGlassChipColors()
} else {
    val scheme = MaterialTheme.colorScheme
    FilterChipDefaults.filterChipColors(
        selectedContainerColor = scheme.primaryContainer,
        selectedLabelColor = scheme.onPrimaryContainer,
        selectedLeadingIconColor = scheme.onPrimaryContainer,
        containerColor = lerp(scheme.surfaceVariant, scheme.surface, 0.35f),
        labelColor = scheme.onSurface
    )
}

@Composable
private fun setupChipBorder(isHorizon: Boolean, selected: Boolean): BorderStroke? = if (isHorizon) {
    horizonGlassChipBorder(selected)
} else {
    FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = MaterialTheme.colorScheme.outlineVariant
    )
}
