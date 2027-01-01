package com.example.ui.screens

import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppIconType
import com.example.model.AppItem
import com.example.model.AuroraConfigsState
import com.example.model.ColorPaletteSeed
import com.example.model.ConfigAvatarPreset
import com.example.model.DeviceMode
import com.example.model.DrawerLayoutMode
import com.example.model.HomeScreenWidget
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.model.IconSize
import com.example.model.LauncherPreferences
import com.example.model.TabletFolderBackdrop
import com.example.model.TabletFolderSize
import com.example.model.ThemeMode
import com.example.model.UiAppearance
import com.example.ui.components.AppIconGraphic
import com.example.ui.components.LiveWallpaperCanvas
import com.example.ui.components.PurpleFailsafeCard
import com.example.ui.components.PurpleFailsafeDetailsDialog
import com.example.ui.components.RenderFailsafeMonitor
import com.example.ui.components.getIconShape
import com.example.ui.components.resolveTabletFolderBackdropStyle
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassChipBorder
import com.example.ui.theme.horizonGlassChipColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonScreenBackground
import com.example.ui.theme.horizonTranslucentBorderColor
import com.example.ui.theme.horizonTranslucentButtonColor
import com.example.ui.theme.horizonTranslucentInnerColor
import com.example.ui.theme.horizonTranslucentSurfaceColor
import com.example.ui.theme.isLauncherDarkTheme
import com.example.util.AppUpdateChecker
import com.example.util.ImportedIconPackState
import com.example.util.UpdateCheckResult
import com.example.util.WallpaperHelper
import kotlinx.coroutines.launch

private enum class SettingsCategory(
    val title: String,
    val keywords: String
) {
    AURORA_CONFIGS(
        title = "Aurora ConFigs",
        keywords = "aurora configs profile work gaming personal minimal switch picture name avatar setup export import share .config transfer"
    ),
    UI_APPEARANCE(
        title = "UI appearance",
        keywords = "ui appearance horizon aurora glass translucent classic buttons dock shelf smart search look style"
    ),
    WALLPAPER_STYLE(
        title = "Wallpaper & style",
        keywords = "wallpaper live wallpaper theme white black system custom color palette dynamic colors"
    ),
    ICONS_DRAWER(
        title = "Icons & app drawer",
        keywords = "aurora icons icon shape squircle circle flower star icon pack import zip apk folder size labels drawer layout grid list"
    ),
    TABLET_FOLDERS(
        title = "Tablet expanded folders",
        keywords = "tablet expanded folder shape backdrop material you frosted monet size preview"
    ),
    HOME_FEATURES(
        title = "Home, widgets & gestures",
        keywords = "smart search productivity shelf at a glance third party widgets haptic feedback home grid guides auto launch"
    ),
    DEVICE_LAYOUT(
        title = "Display & device mode",
        keywords = "device mode auto phone tablet layout edge swipe folder size"
    ),
    APPS_DEFAULT(
        title = "Apps & default home",
        keywords = "default launcher home app hidden apps app vault unhide"
    ),
    DIAGNOSTICS(
        title = "System diagnostics & failsafe",
        keywords = "purple render failsafe crash assistant gpu software fallback"
    ),
    ABOUT(
        title = "About Aurora Launcher",
        keywords = "about aurora launcher version build update download twilight live wallpaper pr2"
    )
}

@Composable
fun LauncherSettingsDialog(
    preferences: LauncherPreferences,
    auroraConfigs: AuroraConfigsState = AuroraConfigsState(),
    hiddenApps: List<AppItem>,
    allApps: List<AppItem> = emptyList(),
    previewApps: List<AppItem> = emptyList(),
    importedIconPack: ImportedIconPackState = ImportedIconPackState(),
    isImportingIconPack: Boolean = false,
    isDefaultLauncher: Boolean,
    isTabletLayout: Boolean = false,
    onSetDefaultLauncher: () -> Unit,
    onImportIconPackFiles: (List<Uri>) -> Unit = {},
    onImportIconPackFolder: (Uri) -> Unit = {},
    onAssignAppIcon: (String, String?) -> Unit = { _, _ -> },
    onClearImportedIconPack: () -> Unit = {},
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onSwitchAuroraConfig: (String) -> Unit = {},
    onCreateAuroraConfig: (name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, copyFromCurrent: Boolean, pickedPhotoUri: Uri?) -> Unit = { _, _, _, _, _ -> },
    onUpdateAuroraConfigMeta: (profileId: String, name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, clearCustomPhoto: Boolean) -> Unit = { _, _, _, _, _ -> },
    onSetAuroraConfigPhoto: (profileId: String, uri: Uri) -> Unit = { _, _ -> },
    onUpdateAuroraConfigPrefs: (profileId: String, (LauncherPreferences) -> LauncherPreferences) -> Unit = { _, _ -> },
    onDuplicateAuroraConfig: (String) -> Unit = {},
    onDeleteAuroraConfig: (String) -> Unit = {},
    onGetSuggestedConfigFileName: (String) -> String = { "AuroraProfile.config" },
    onGetSuggestedBundleFileName: () -> String = { "AuroraConFigs_Bundle.config" },
    onShareAuroraConfigFile: (String) -> Unit = {},
    onShareAllAuroraConfigsBundle: () -> Unit = {},
    onSaveAuroraConfigToUri: (String, Uri) -> Unit = { _, _ -> },
    onSaveAllAuroraConfigsBundleToUri: (Uri) -> Unit = {},
    onImportAuroraConfigFromUri: (Uri) -> Unit = {},
    onUnhideApp: (AppItem) -> Unit,
    onOpenCrashAssistant: () -> Unit = {},
    onOpenSetup: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedPhoneCategory by remember { mutableStateOf<SettingsCategory?>(null) }
    var selectedTabletCategory by remember { mutableStateOf(SettingsCategory.UI_APPEARANCE) }
    var returnFromTabletFolders by remember { mutableStateOf(SettingsCategory.WALLPAPER_STYLE) }
    var searchQuery by remember { mutableStateOf("") }
    var showCustomThemeModal by remember { mutableStateOf(false) }
    var showIconPackModal by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImportIconPackFiles(uris)
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            onImportIconPackFolder(treeUri)
        }
    }

    val launchFileImport: () -> Unit = { filePickerLauncher.launch(arrayOf("*/*")) }
    val launchFolderImport: () -> Unit = { folderPickerLauncher.launch(null) }

    val activeDetailCategory = if (isTabletLayout) {
        selectedTabletCategory
    } else {
        selectedPhoneCategory?.takeUnless { it == SettingsCategory.TABLET_FOLDERS }
    }

    val selectCategory: (SettingsCategory) -> Unit = { category ->
        if (isTabletLayout) {
            selectedTabletCategory = category
        } else {
            selectedPhoneCategory = category
        }
    }

    val handleBack: () -> Unit = {
        when {
            searchQuery.isNotEmpty() && selectedPhoneCategory == null -> searchQuery = ""
            !isTabletLayout && selectedPhoneCategory == SettingsCategory.TABLET_FOLDERS -> {
                selectedPhoneCategory = returnFromTabletFolders
            }
            !isTabletLayout && selectedPhoneCategory != null -> {
                selectedPhoneCategory = null
            }
            else -> onDismiss()
        }
    }

    BackHandler(onBack = handleBack)

    val scheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .horizonScreenBackground()
            .testTag("launcher_settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            AndroidSettingsTopBar(
                title = if (!isTabletLayout && selectedPhoneCategory != null) {
                    selectedPhoneCategory!!.title
                } else {
                    "Settings"
                },
                subtitle = if (!isTabletLayout && selectedPhoneCategory != null) {
                    "Aurora Launcher"
                } else {
                    "Aurora Launcher • ${preferences.uiAppearance.label} • ${preferences.themeMode.label}"
                },
                showBack = !isTabletLayout && selectedPhoneCategory != null,
                onBack = handleBack,
                onClose = onDismiss
            )

            if (isTabletLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left Master Pane (Android Tablet Settings)
                    Column(
                        modifier = Modifier
                            .widthIn(min = 270.dp, max = 360.dp)
                            .weight(0.36f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 12.dp, top = 6.dp, bottom = 20.dp)
                    ) {
                        if (auroraConfigs.profiles.isNotEmpty()) {
                            AuroraConfigsSamsungHeaderCard(
                                configsState = auroraConfigs,
                                hapticEnabled = preferences.hapticFeedbackEnabled,
                                selected = selectedTabletCategory == SettingsCategory.AURORA_CONFIGS,
                                onOpenConfigsPage = { selectCategory(SettingsCategory.AURORA_CONFIGS) },
                                onQuickSwitchProfile = onSwitchAuroraConfig
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        AndroidSettingsSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SettingsCategoryList(
                            preferences = preferences,
                            auroraConfigs = auroraConfigs,
                            hiddenAppsCount = hiddenApps.size,
                            importedIconPack = importedIconPack,
                            isDefaultLauncher = isDefaultLauncher,
                            isTabletLayout = true,
                            searchQuery = searchQuery,
                            selectedCategory = selectedTabletCategory,
                            onSelectCategory = { cat ->
                                if (cat == SettingsCategory.TABLET_FOLDERS) {
                                    returnFromTabletFolders = selectedTabletCategory
                                }
                                selectCategory(cat)
                            }
                        )
                    }

                    VerticalDivider(
                        thickness = 1.dp,
                        color = if (isHorizonUi) horizonTranslucentBorderColor(scheme).copy(alpha = 0.65f)
                        else scheme.outlineVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxHeight()
                    )

                    // Right Detail Pane
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .weight(0.64f)
                            .fillMaxHeight()
                    ) {
                        AnimatedContent(
                            targetState = selectedTabletCategory,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tablet_settings_detail",
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                        ) { category ->
                            SettingsDetailContent(
                                category = category,
                                preferences = preferences,
                                auroraConfigs = auroraConfigs,
                                hiddenApps = hiddenApps,
                                previewApps = previewApps,
                                importedIconPack = importedIconPack,
                                isImportingIconPack = isImportingIconPack,
                                isDefaultLauncher = isDefaultLauncher,
                                isTabletLayout = isTabletLayout,
                                onUpdatePreferences = onUpdatePreferences,
                                onSwitchAuroraConfig = onSwitchAuroraConfig,
                                onCreateAuroraConfig = onCreateAuroraConfig,
                                onUpdateAuroraConfigMeta = onUpdateAuroraConfigMeta,
                                onSetAuroraConfigPhoto = onSetAuroraConfigPhoto,
                                onUpdateAuroraConfigPrefs = onUpdateAuroraConfigPrefs,
                                onDuplicateAuroraConfig = onDuplicateAuroraConfig,
                                onDeleteAuroraConfig = onDeleteAuroraConfig,
                                onGetSuggestedConfigFileName = onGetSuggestedConfigFileName,
                                onGetSuggestedBundleFileName = onGetSuggestedBundleFileName,
                                onShareAuroraConfigFile = onShareAuroraConfigFile,
                                onShareAllAuroraConfigsBundle = onShareAllAuroraConfigsBundle,
                                onSaveAuroraConfigToUri = onSaveAuroraConfigToUri,
                                onSaveAllAuroraConfigsBundleToUri = onSaveAllAuroraConfigsBundleToUri,
                                onImportAuroraConfigFromUri = onImportAuroraConfigFromUri,
                                onUnhideApp = onUnhideApp,
                                onSetDefaultLauncher = onSetDefaultLauncher,
                                onOpenCustomThemeModal = { showCustomThemeModal = true },
                                onOpenIconPackModal = { showIconPackModal = true },
                                onImportFromFiles = launchFileImport,
                                onImportFromFolder = launchFolderImport,
                                onOpenUiAppearance = { selectCategory(SettingsCategory.UI_APPEARANCE) },
                                onOpenWallpaperStyle = { selectCategory(SettingsCategory.WALLPAPER_STYLE) },
                                onOpenTabletFolders = {
                                    returnFromTabletFolders = category
                                    selectCategory(SettingsCategory.TABLET_FOLDERS)
                                },
                                onOpenCrashAssistant = onOpenCrashAssistant,
                                onOpenSetup = onOpenSetup
                            )
                        }
                    }
                }
            } else {
                // Phone Single-Pane Drill-down Navigation
                AnimatedContent(
                    targetState = activeDetailCategory,
                    transitionSpec = {
                        if (targetState != null && initialState == null) {
                            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 4 } + fadeOut())
                        } else if (targetState == null && initialState != null) {
                            (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 4 } + fadeOut())
                        } else {
                            fadeIn() togetherWith fadeOut()
                        }
                    },
                    label = "phone_settings_nav",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { category ->
                    if (category == null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            if (auroraConfigs.profiles.isNotEmpty()) {
                                AuroraConfigsSamsungHeaderCard(
                                    configsState = auroraConfigs,
                                    hapticEnabled = preferences.hapticFeedbackEnabled,
                                    selected = false,
                                    onOpenConfigsPage = { selectCategory(SettingsCategory.AURORA_CONFIGS) },
                                    onQuickSwitchProfile = onSwitchAuroraConfig
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                            AndroidSettingsSearchBar(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            SettingsCategoryList(
                                preferences = preferences,
                                auroraConfigs = auroraConfigs,
                                hiddenAppsCount = hiddenApps.size,
                                importedIconPack = importedIconPack,
                                isDefaultLauncher = isDefaultLauncher,
                                isTabletLayout = false,
                                searchQuery = searchQuery,
                                selectedCategory = null,
                                onSelectCategory = { chosen ->
                                    if (chosen == SettingsCategory.TABLET_FOLDERS) {
                                        returnFromTabletFolders = SettingsCategory.WALLPAPER_STYLE
                                    }
                                    selectCategory(chosen)
                                }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    } else {
                        SettingsDetailContent(
                            category = category,
                            preferences = preferences,
                            auroraConfigs = auroraConfigs,
                            hiddenApps = hiddenApps,
                            previewApps = previewApps,
                            importedIconPack = importedIconPack,
                            isImportingIconPack = isImportingIconPack,
                            isDefaultLauncher = isDefaultLauncher,
                            isTabletLayout = false,
                            onUpdatePreferences = onUpdatePreferences,
                            onSwitchAuroraConfig = onSwitchAuroraConfig,
                            onCreateAuroraConfig = onCreateAuroraConfig,
                            onUpdateAuroraConfigMeta = onUpdateAuroraConfigMeta,
                            onSetAuroraConfigPhoto = onSetAuroraConfigPhoto,
                            onUpdateAuroraConfigPrefs = onUpdateAuroraConfigPrefs,
                            onDuplicateAuroraConfig = onDuplicateAuroraConfig,
                            onDeleteAuroraConfig = onDeleteAuroraConfig,
                            onGetSuggestedConfigFileName = onGetSuggestedConfigFileName,
                            onGetSuggestedBundleFileName = onGetSuggestedBundleFileName,
                            onShareAuroraConfigFile = onShareAuroraConfigFile,
                            onShareAllAuroraConfigsBundle = onShareAllAuroraConfigsBundle,
                            onSaveAuroraConfigToUri = onSaveAuroraConfigToUri,
                            onSaveAllAuroraConfigsBundleToUri = onSaveAllAuroraConfigsBundleToUri,
                            onImportAuroraConfigFromUri = onImportAuroraConfigFromUri,
                            onUnhideApp = onUnhideApp,
                            onSetDefaultLauncher = onSetDefaultLauncher,
                            onOpenCustomThemeModal = { showCustomThemeModal = true },
                            onOpenIconPackModal = { showIconPackModal = true },
                            onImportFromFiles = launchFileImport,
                            onImportFromFolder = launchFolderImport,
                            onOpenUiAppearance = { selectCategory(SettingsCategory.UI_APPEARANCE) },
                            onOpenWallpaperStyle = { selectCategory(SettingsCategory.WALLPAPER_STYLE) },
                            onOpenTabletFolders = {
                                returnFromTabletFolders = category
                                selectCategory(SettingsCategory.TABLET_FOLDERS)
                            },
                            onOpenCrashAssistant = onOpenCrashAssistant,
                            onOpenSetup = onOpenSetup
                        )
                    }
                }
            }
        }
    }

    if (showCustomThemeModal) {
        AndroidCustomThemeModal(
            preferences = preferences,
            onUpdatePreferences = onUpdatePreferences,
            onDismiss = { showCustomThemeModal = false }
        )
    }

    if (showIconPackModal) {
        AndroidIconPackModal(
            preferences = preferences,
            hiddenApps = hiddenApps,
            allApps = allApps,
            importedIconPack = importedIconPack,
            onImportFilesClick = launchFileImport,
            onImportFolderClick = launchFolderImport,
            onAssignAppIcon = onAssignAppIcon,
            onClearImportedPack = onClearImportedIconPack,
            onUpdatePreferences = onUpdatePreferences,
            onUnhideApp = onUnhideApp,
            onDismiss = { showIconPackModal = false }
        )
    }
}

@Composable
private fun SettingsCategoryList(
    preferences: LauncherPreferences,
    auroraConfigs: AuroraConfigsState,
    hiddenAppsCount: Int,
    importedIconPack: ImportedIconPackState,
    isDefaultLauncher: Boolean,
    isTabletLayout: Boolean,
    searchQuery: String,
    selectedCategory: SettingsCategory?,
    onSelectCategory: (SettingsCategory) -> Unit
) {
    val context = LocalContext.current
    val activeWallpaper = WallpaperHelper.presetForIndex(preferences.wallpaperThemeIndex)
    val systemLiveLabel = remember(preferences.wallpaperThemeIndex) {
        if (preferences.wallpaperThemeIndex == 0) {
            WallpaperHelper.getActiveSystemLiveWallpaperLabel(context)
        } else {
            null
        }
    }
    val wallpaperSummary = buildString {
        append(preferences.themeMode.label)
        append(" • ")
        if (systemLiveLabel != null) {
            append("Live: $systemLiveLabel")
        } else {
            append(activeWallpaper.title)
        }
    }
    val iconsSummary = buildString {
        append(preferences.iconShape.label)
        append(" • ")
        if (preferences.iconPackStyle == IconPackStyle.IMPORTED_CUSTOM && importedIconPack.totalIcons > 0) {
            append(importedIconPack.packName ?: "Custom Pack")
        } else {
            append(preferences.iconPackStyle.label)
        }
    }
    val folderSummary = "${preferences.tabletFolderBackdrop.label} • ${preferences.tabletFolderSize.label}"
    val featuresSummary = listOfNotNull(
        if (preferences.enableSmartSearch) "Search" else null,
        if (preferences.enableProductivityShelf) "Shelf" else null,
        if (preferences.hapticFeedbackEnabled) "Haptics" else null
    ).joinToString(" • ").ifBlank { "All gestures disabled" }
    val deviceSummary = "${preferences.deviceMode.label} (${if (isTabletLayout) "Tablet active" else "Phone active"})"
    val appsSummary = buildString {
        append(if (isDefaultLauncher) "Default home active" else "Not set as default")
        if (hiddenAppsCount > 0) append(" • $hiddenAppsCount hidden")
    }

    val faults by RenderFailsafeMonitor.faults.collectAsState()
    val diagnosticsSummary = if (faults.isEmpty()) {
        "Renderer healthy • Crash Assistant ready"
    } else {
        "${faults.size} fault(s) recorded"
    }

    val normalizedQuery = searchQuery.trim().lowercase()

    data class CategoryEntry(
        val category: SettingsCategory,
        val subtitle: String,
        val icon: ImageVector,
        val tint: Color,
        val badge: String? = null,
        val testTag: String
    )

    val scheme = MaterialTheme.colorScheme
    val appearanceSummary = if (preferences.uiAppearance == UiAppearance.HORIZON_UI) {
        "Horizon • Flat translucent glass"
    } else {
        "Aurora UI • Classic Material 3 surfaces"
    }
    val allEntries = buildList {
        add(
            CategoryEntry(
                SettingsCategory.UI_APPEARANCE,
                appearanceSummary,
                Icons.Default.AutoAwesome,
                scheme.primary,
                if (preferences.uiAppearance == UiAppearance.HORIZON_UI) "Horizon" else "Aurora",
                "settings_menu_ui_appearance"
            )
        )
        add(
            CategoryEntry(
                SettingsCategory.WALLPAPER_STYLE,
                wallpaperSummary,
                Icons.Default.Palette,
                scheme.primary,
                if (activeWallpaper.isLive || systemLiveLabel != null) "Live" else null,
                "settings_menu_customisation"
            )
        )
        add(
            CategoryEntry(
                SettingsCategory.ICONS_DRAWER,
                iconsSummary,
                Icons.Default.Apps,
                scheme.secondary,
                null,
                "settings_menu_icons_drawer"
            )
        )
        if (isTabletLayout) {
            add(
                CategoryEntry(
                    SettingsCategory.TABLET_FOLDERS,
                    folderSummary,
                    Icons.Default.Folder,
                    scheme.tertiary,
                    null,
                    "settings_tablet_folders_btn"
                )
            )
        }
        add(
            CategoryEntry(
                SettingsCategory.HOME_FEATURES,
                featuresSummary,
                Icons.Default.Tune,
                scheme.primary,
                null,
                "settings_menu_features"
            )
        )
        add(
            CategoryEntry(
                SettingsCategory.DEVICE_LAYOUT,
                deviceSummary,
                Icons.Default.Devices,
                scheme.secondary,
                null,
                "settings_menu_device_mode"
            )
        )
        add(
            CategoryEntry(
                SettingsCategory.APPS_DEFAULT,
                appsSummary,
                Icons.Default.Home,
                scheme.primary,
                if (isDefaultLauncher) "Active" else null,
                "settings_menu_general"
            )
        )
        add(
            CategoryEntry(
                SettingsCategory.DIAGNOSTICS,
                diagnosticsSummary,
                Icons.Default.BugReport,
                if (faults.isNotEmpty()) scheme.error else scheme.tertiary,
                null,
                "settings_menu_diagnostics"
            )
        )
        add(
            CategoryEntry(
                SettingsCategory.ABOUT,
                "Aurora Launcher • Twilight",
                Icons.Default.Info,
                scheme.secondary,
                "PR2",
                "settings_menu_about"
            )
        )
    }

    if (normalizedQuery.isNotEmpty()) {
        val activeConfigName = auroraConfigs.activeProfile?.name ?: "Personal"
        val configsEntry = CategoryEntry(
            SettingsCategory.AURORA_CONFIGS,
            "Active: $activeConfigName • ${auroraConfigs.profiles.size} profile(s)",
            Icons.Default.AutoAwesome,
            scheme.primary,
            activeConfigName,
            "settings_menu_aurora_configs"
        )
        val profileNamesText = auroraConfigs.profiles.joinToString(" ") { "${it.name} ${it.subtitle}" }.lowercase()
        val searchableEntries = listOf(configsEntry) + allEntries
        val matches = searchableEntries.filter {
            it.category.title.lowercase().contains(normalizedQuery) ||
                it.category.keywords.lowercase().contains(normalizedQuery) ||
                it.subtitle.lowercase().contains(normalizedQuery) ||
                (it.category == SettingsCategory.AURORA_CONFIGS && profileNamesText.contains(normalizedQuery))
        }
        AndroidSettingsCategoryHeader("Search results (${matches.size})")
        if (matches.isEmpty()) {
            AndroidSettingsGroupCard {
                Text(
                    text = "No settings match \"$searchQuery\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            AndroidSettingsGroupCard {
                matches.forEachIndexed { idx, item ->
                    if (idx > 0) AndroidSettingsRowDivider()
                    AndroidSettingsNavRow(
                        title = item.category.title,
                        subtitle = item.subtitle,
                        icon = item.icon,
                        iconTint = item.tint,
                        selected = item.category == selectedCategory,
                        badgeText = item.badge,
                        onClick = { onSelectCategory(item.category) },
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        }
        return
    }

    val entriesByCategory = allEntries.associateBy { it.category }
    val personalizationEntries = listOfNotNull(
        entriesByCategory[SettingsCategory.UI_APPEARANCE],
        entriesByCategory[SettingsCategory.WALLPAPER_STYLE],
        entriesByCategory[SettingsCategory.ICONS_DRAWER],
        entriesByCategory[SettingsCategory.TABLET_FOLDERS]
    )
    val launcherLayoutEntries = listOfNotNull(
        entriesByCategory[SettingsCategory.HOME_FEATURES],
        entriesByCategory[SettingsCategory.DEVICE_LAYOUT]
    )
    val appsSystemEntries = listOfNotNull(
        entriesByCategory[SettingsCategory.APPS_DEFAULT],
        entriesByCategory[SettingsCategory.DIAGNOSTICS]
    )
    val aboutItem = entriesByCategory[SettingsCategory.ABOUT]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AndroidSettingsCategoryHeader("Personalization")
        AndroidSettingsGroupCard {
            personalizationEntries.forEachIndexed { idx, item ->
                if (idx > 0) AndroidSettingsRowDivider()
                AndroidSettingsNavRow(
                    title = item.category.title,
                    subtitle = item.subtitle,
                    icon = item.icon,
                    iconTint = item.tint,
                    selected = item.category == selectedCategory,
                    badgeText = item.badge,
                    onClick = { onSelectCategory(item.category) },
                    modifier = Modifier.testTag(item.testTag)
                )
            }
        }

        AndroidSettingsCategoryHeader("Launcher & Layout")
        AndroidSettingsGroupCard {
            launcherLayoutEntries.forEachIndexed { idx, item ->
                if (idx > 0) AndroidSettingsRowDivider()
                AndroidSettingsNavRow(
                    title = item.category.title,
                    subtitle = item.subtitle,
                    icon = item.icon,
                    iconTint = item.tint,
                    selected = item.category == selectedCategory,
                    badgeText = item.badge,
                    onClick = { onSelectCategory(item.category) },
                    modifier = Modifier.testTag(item.testTag)
                )
            }
        }

        AndroidSettingsCategoryHeader("Apps & System")
        AndroidSettingsGroupCard {
            appsSystemEntries.forEachIndexed { idx, item ->
                if (idx > 0) AndroidSettingsRowDivider()
                AndroidSettingsNavRow(
                    title = item.category.title,
                    subtitle = item.subtitle,
                    icon = item.icon,
                    iconTint = item.tint,
                    selected = item.category == selectedCategory,
                    badgeText = item.badge,
                    onClick = { onSelectCategory(item.category) },
                    modifier = Modifier.testTag(item.testTag)
                )
            }
        }

        if (aboutItem != null) {
            AndroidSettingsCategoryHeader("About")
            AndroidSettingsGroupCard {
                AndroidSettingsNavRow(
                    title = aboutItem.category.title,
                    subtitle = aboutItem.subtitle,
                    icon = aboutItem.icon,
                    iconTint = aboutItem.tint,
                    selected = aboutItem.category == selectedCategory,
                    badgeText = aboutItem.badge,
                    onClick = { onSelectCategory(aboutItem.category) },
                    modifier = Modifier.testTag(aboutItem.testTag)
                )
            }
        }
    }
}

@Composable
private fun SettingsDetailContent(
    category: SettingsCategory,
    preferences: LauncherPreferences,
    auroraConfigs: AuroraConfigsState,
    hiddenApps: List<AppItem>,
    previewApps: List<AppItem>,
    importedIconPack: ImportedIconPackState,
    isImportingIconPack: Boolean,
    isDefaultLauncher: Boolean,
    isTabletLayout: Boolean,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit,
    onSwitchAuroraConfig: (String) -> Unit,
    onCreateAuroraConfig: (name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, copyFromCurrent: Boolean, pickedPhotoUri: Uri?) -> Unit,
    onUpdateAuroraConfigMeta: (profileId: String, name: String, subtitle: String, avatarPreset: ConfigAvatarPreset, clearCustomPhoto: Boolean) -> Unit,
    onSetAuroraConfigPhoto: (profileId: String, uri: Uri) -> Unit,
    onUpdateAuroraConfigPrefs: (profileId: String, (LauncherPreferences) -> LauncherPreferences) -> Unit,
    onDuplicateAuroraConfig: (String) -> Unit,
    onDeleteAuroraConfig: (String) -> Unit,
    onGetSuggestedConfigFileName: (String) -> String,
    onGetSuggestedBundleFileName: () -> String,
    onShareAuroraConfigFile: (String) -> Unit,
    onShareAllAuroraConfigsBundle: () -> Unit,
    onSaveAuroraConfigToUri: (String, Uri) -> Unit,
    onSaveAllAuroraConfigsBundleToUri: (Uri) -> Unit,
    onImportAuroraConfigFromUri: (Uri) -> Unit,
    onUnhideApp: (AppItem) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenCustomThemeModal: () -> Unit,
    onOpenIconPackModal: () -> Unit,
    onImportFromFiles: () -> Unit,
    onImportFromFolder: () -> Unit,
    onOpenUiAppearance: () -> Unit,
    onOpenWallpaperStyle: () -> Unit,
    onOpenTabletFolders: () -> Unit,
    onOpenCrashAssistant: () -> Unit,
    onOpenSetup: () -> Unit
) {
    when (category) {
        SettingsCategory.AURORA_CONFIGS -> AuroraConfigsPage(
            configsState = auroraConfigs,
            hapticEnabled = preferences.hapticFeedbackEnabled,
            onSwitchProfile = onSwitchAuroraConfig,
            onCreateProfile = onCreateAuroraConfig,
            onUpdateProfileMeta = onUpdateAuroraConfigMeta,
            onSetProfilePhoto = onSetAuroraConfigPhoto,
            onUpdateProfilePreferences = onUpdateAuroraConfigPrefs,
            onDuplicateProfile = onDuplicateAuroraConfig,
            onDeleteProfile = onDeleteAuroraConfig,
            onGetSuggestedFileName = onGetSuggestedConfigFileName,
            onGetSuggestedBundleFileName = onGetSuggestedBundleFileName,
            onShareConfigFile = onShareAuroraConfigFile,
            onShareAllConfigsBundle = onShareAllAuroraConfigsBundle,
            onSaveConfigToUri = onSaveAuroraConfigToUri,
            onSaveBundleToUri = onSaveAllAuroraConfigsBundleToUri,
            onImportConfigUri = onImportAuroraConfigFromUri
        )

        SettingsCategory.UI_APPEARANCE -> UiAppearancePage(
            preferences = preferences,
            previewApps = previewApps,
            onSelectUiAppearance = { appearance ->
                onUpdatePreferences { it.copy(uiAppearance = appearance) }
            },
            onOpenWallpaperStyle = onOpenWallpaperStyle
        )

        SettingsCategory.WALLPAPER_STYLE -> WallpaperAndStylePage(
            preferences = preferences,
            previewApps = previewApps,
            isTabletLayout = isTabletLayout,
            onSelectThemeMode = { mode -> onUpdatePreferences { it.copy(themeMode = mode) } },
            onSelectWallpaper = { index -> onUpdatePreferences { it.copy(wallpaperThemeIndex = index) } },
            onSelectSeed = { seed -> onUpdatePreferences { it.copy(colorPaletteSeed = seed) } },
            onToggleDynamicColors = { enabled -> onUpdatePreferences { it.copy(dynamicWallpaperColors = enabled) } },
            onOpenCustomTheme = onOpenCustomThemeModal,
            onOpenUiAppearance = onOpenUiAppearance,
            onOpenTabletFolders = onOpenTabletFolders
        )

        SettingsCategory.ICONS_DRAWER -> IconsAndDrawerPage(
            preferences = preferences,
            previewApps = previewApps,
            importedIconPack = importedIconPack,
            isImportingIconPack = isImportingIconPack,
            onSelectIconShape = { shape -> onUpdatePreferences { it.copy(iconShape = shape) } },
            onSelectIconPackStyle = { style -> onUpdatePreferences { it.copy(iconPackStyle = style) } },
            onSelectIconSize = { size -> onUpdatePreferences { it.copy(iconSize = size) } },
            onSelectDrawerMode = { mode -> onUpdatePreferences { it.copy(drawerLayoutMode = mode) } },
            onToggleShowLabels = { show -> onUpdatePreferences { it.copy(showAppLabels = show) } },
            onImportFromFiles = onImportFromFiles,
            onImportFromFolder = onImportFromFolder,
            onOpenIconPackModal = onOpenIconPackModal
        )

        SettingsCategory.TABLET_FOLDERS -> TabletExpandedFoldersPage(
            preferences = preferences,
            previewApps = previewApps,
            onSelectFolderIconShape = { shape ->
                onUpdatePreferences { it.copy(tabletExpandedFolderIconShape = shape) }
            },
            onSelectFolderBackdrop = { backdrop ->
                onUpdatePreferences { it.copy(tabletFolderBackdrop = backdrop) }
            },
            onSelectTabletFolderSize = { size ->
                onUpdatePreferences { it.copy(tabletFolderSize = size) }
            }
        )

        SettingsCategory.HOME_FEATURES -> HomeAndFeaturesPage(
            preferences = preferences,
            onUpdatePreferences = onUpdatePreferences
        )

        SettingsCategory.DEVICE_LAYOUT -> DeviceModePage(
            preferences = preferences,
            isTabletLayout = isTabletLayout,
            onSelectDeviceMode = { mode -> onUpdatePreferences { it.copy(deviceMode = mode) } },
            onSelectTabletFolderSize = { size -> onUpdatePreferences { it.copy(tabletFolderSize = size) } },
            onOpenTabletFolderCustomisation = onOpenTabletFolders
        )

        SettingsCategory.APPS_DEFAULT -> AppsAndDefaultPage(
            hiddenApps = hiddenApps,
            isDefaultLauncher = isDefaultLauncher,
            onSetDefaultLauncher = onSetDefaultLauncher,
            onUnhideApp = onUnhideApp
        )

        SettingsCategory.DIAGNOSTICS -> DiagnosticsPage(
            onOpenCrashAssistant = onOpenCrashAssistant
        )

        SettingsCategory.ABOUT -> AboutPage(onOpenSetup = onOpenSetup)
    }
}

@Composable
private fun UiAppearancePage(
    preferences: LauncherPreferences,
    previewApps: List<AppItem>,
    onSelectUiAppearance: (UiAppearance) -> Unit,
    onOpenWallpaperStyle: () -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val isHorizonSelected = preferences.uiAppearance == UiAppearance.HORIZON_UI
    val isDark = isLauncherDarkTheme(preferences.themeMode)

    val fallbackPreviewApps = remember {
        listOf(
            AppItem("preview_settings", "com.aurora.launcher.settings", label = "Aurora", category = AppCategory.TOOLS, iconColor = 0xFF7C4DFF, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "settings"),
            AppItem("preview_phone", "preview.phone", label = "Phone", category = AppCategory.COMMUNICATION, iconColor = 0xFF1976D2, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "phone"),
            AppItem("preview_msg", "preview.msg", label = "Messages", category = AppCategory.COMMUNICATION, iconColor = 0xFF0288D1, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "message"),
            AppItem("preview_cam", "preview.cam", label = "Camera", category = AppCategory.MEDIA, iconColor = 0xFFEA4335, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "camera")
        )
    }
    val displayedPreviewApps = remember(previewApps) {
        if (previewApps.size >= 4) previewApps.take(4)
        else (previewApps + fallbackPreviewApps).distinctBy { it.packageName }.take(4)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsCategoryHeader("Live Interface Preview")
        AndroidSettingsGroupCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                if (WallpaperHelper.isLivePreset(preferences.wallpaperThemeIndex)) {
                    LiveWallpaperCanvas(
                        presetIndex = preferences.wallpaperThemeIndex,
                        isDark = isDark,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        scheme.primary.copy(alpha = 0.72f),
                                        scheme.secondaryContainer,
                                        scheme.tertiary.copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )
                }

                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    // Top mini widget & button strip preview
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isHorizonSelected) horizonTranslucentSurfaceColor(scheme, 1.0f)
                                    else scheme.surface.copy(alpha = 0.92f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isHorizonSelected) horizonTranslucentBorderColor(scheme, false) else scheme.outlineVariant,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (isHorizonSelected) "Horizon • Translucent Glass" else "Aurora UI • Solid Material 3",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isHorizonSelected) horizonTranslucentButtonColor(scheme, emphasized = true)
                                    else scheme.primary
                                )
                                .border(
                                    width = if (isHorizonSelected) 1.dp else 0.dp,
                                    color = if (isHorizonSelected) horizonTranslucentBorderColor(scheme, true) else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Action",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isHorizonSelected) scheme.onSurface else scheme.onPrimary
                            )
                        }
                    }

                    // Bottom mini dock preview
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (isHorizonSelected) horizonTranslucentSurfaceColor(scheme, 1.08f)
                                else scheme.surface.copy(alpha = 0.92f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isHorizonSelected) horizonTranslucentBorderColor(scheme, false) else scheme.outline.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        displayedPreviewApps.forEach { app ->
                            AppIconGraphic(
                                app = app,
                                style = preferences.iconPackStyle,
                                size = 38.dp,
                                shape = getIconShape(preferences.iconPackStyle, preferences.iconShape),
                                context = context
                            )
                        }
                    }
                }
            }
        }

        AndroidSettingsCategoryHeader("Choose UI Style")
        AndroidSettingsGroupCard {
            // Option 1: Classic Aurora UI
            val auroraSelected = preferences.uiAppearance == UiAppearance.AURORA_UI
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .background(if (auroraSelected) scheme.primary.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelectUiAppearance(UiAppearance.AURORA_UI) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("ui_appearance_AURORA_UI")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_aurora_icon),
                    contentDescription = "Aurora UI",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aurora UI",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (auroraSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 16.sp
                        ),
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Classic Aurora Material 3 solid surfaces for dock, buttons, shelf & search",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                RadioButton(
                    selected = auroraSelected,
                    onClick = { onSelectUiAppearance(UiAppearance.AURORA_UI) },
                    colors = RadioButtonDefaults.colors(selectedColor = scheme.primary)
                )
            }

            AndroidSettingsRowDivider(insetStart = 78.dp)

            // Option 2: Horizon Translucent Glass
            val horizonSelected = preferences.uiAppearance == UiAppearance.HORIZON_UI
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .background(if (horizonSelected) scheme.primary.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelectUiAppearance(UiAppearance.HORIZON_UI) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("ui_appearance_HORIZON_UI")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, scheme.outlineVariant, RoundedCornerShape(14.dp))
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_horizon_mark),
                        contentDescription = "Horizon",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_horizon_wordmark),
                                contentDescription = "Horizon UI logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.height(20.dp)
                            )
                        }
                        Text(
                            text = "Horizon",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (horizonSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = scheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Flat translucent glass on buttons, dock bar, productivity shelf & smart search — pairs cleanly with Light, Black & dynamic themes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                RadioButton(
                    selected = horizonSelected,
                    onClick = { onSelectUiAppearance(UiAppearance.HORIZON_UI) },
                    colors = RadioButtonDefaults.colors(selectedColor = scheme.primary)
                )
            }
        }

        AndroidSettingsCategoryHeader("Combine With Theme")
        AndroidSettingsGroupCard {
            AndroidSettingsNavRow(
                title = "Wallpaper & color theme",
                subtitle = "Current: ${preferences.themeMode.label} • Works with both Aurora UI & Horizon",
                icon = Icons.Default.Palette,
                onClick = onOpenWallpaperStyle,
                modifier = Modifier.testTag("ui_appearance_open_wallpaper_style")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WallpaperAndStylePage(
    preferences: LauncherPreferences,
    previewApps: List<AppItem>,
    isTabletLayout: Boolean,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectWallpaper: (Int) -> Unit,
    onSelectSeed: (ColorPaletteSeed) -> Unit,
    onToggleDynamicColors: (Boolean) -> Unit,
    onOpenCustomTheme: () -> Unit,
    onOpenUiAppearance: () -> Unit,
    onOpenTabletFolders: () -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val isDark = isLauncherDarkTheme(preferences.themeMode)
    val isHorizon = LocalHorizonUiEnabled.current
    val isLive = WallpaperHelper.isLivePreset(preferences.wallpaperThemeIndex)
    val systemLiveLabel = remember(preferences.wallpaperThemeIndex) {
        if (preferences.wallpaperThemeIndex == 0) {
            WallpaperHelper.getActiveSystemLiveWallpaperLabel(context)
        } else {
            null
        }
    }

    val fallbackPreviewApps = remember {
        listOf(
            AppItem("preview_settings", "com.aurora.launcher.settings", label = "Aurora", category = AppCategory.TOOLS, iconColor = 0xFF7C4DFF, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "settings"),
            AppItem("preview_phone", "preview.phone", label = "Phone", category = AppCategory.COMMUNICATION, iconColor = 0xFF1976D2, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "phone"),
            AppItem("preview_msg", "preview.msg", label = "Messages", category = AppCategory.COMMUNICATION, iconColor = 0xFF0288D1, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "message"),
            AppItem("preview_cam", "preview.cam", label = "Camera", category = AppCategory.MEDIA, iconColor = 0xFFEA4335, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "camera")
        )
    }
    val displayedPreviewApps = remember(previewApps) {
        if (previewApps.size >= 4) previewApps.take(4)
        else (previewApps + fallbackPreviewApps).distinctBy { it.packageName }.take(4)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Live Home Screen & Theme Preview Card
        AndroidSettingsGroupCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                when {
                    isLive -> {
                        LiveWallpaperCanvas(
                            presetIndex = preferences.wallpaperThemeIndex,
                            isDark = isDark,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    preferences.wallpaperThemeIndex == 1 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF091224), Color(0xFF132D58), Color(0xFF0F172A))
                                    )
                                )
                        )
                    }
                    preferences.wallpaperThemeIndex == 2 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1E0B38), Color(0xFF421978), Color(0xFF17082C))
                                    )
                                )
                        )
                    }
                    preferences.wallpaperThemeIndex == 3 -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF06231C), Color(0xFF0B4637), Color(0xFF071B16))
                                    )
                                )
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(scheme.primaryContainer, scheme.surfaceVariant)
                                    )
                                )
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${preferences.themeMode.label} • ${WallpaperHelper.presetForIndex(preferences.wallpaperThemeIndex).title}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isDark || isLive || preferences.wallpaperThemeIndex in 1..3) Color.White else scheme.onSurface
                        )
                        if (isLive || systemLiveLabel != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.22f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Mini Frosted / Adaptive Dock Preview
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isHorizon) {
                                    Modifier.horizonGlassSurface(RoundedCornerShape(22.dp), alphaScale = 1.0f)
                                } else {
                                    Modifier
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(scheme.surface.copy(alpha = 0.72f))
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        displayedPreviewApps.forEach { app ->
                            AppIconGraphic(
                                app = app,
                                style = preferences.iconPackStyle,
                                size = 40.dp,
                                shape = getIconShape(preferences.iconPackStyle, preferences.iconShape),
                                context = context
                            )
                        }
                    }
                }
            }
        }

        // Color & Brightness Theme Mode Selector
        AndroidSettingsCategoryHeader("Color & Brightness Theme")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ThemeSwatchTile(
                        label = "White",
                        isSelected = preferences.themeMode == ThemeMode.CLEAN_LIGHT,
                        onClick = { onSelectThemeMode(ThemeMode.CLEAN_LIGHT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_${ThemeMode.CLEAN_LIGHT.name}")
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.White))
                    }

                    ThemeSwatchTile(
                        label = "Black",
                        isSelected = preferences.themeMode == ThemeMode.AMOLED_BLACK,
                        onClick = { onSelectThemeMode(ThemeMode.AMOLED_BLACK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_${ThemeMode.AMOLED_BLACK.name}")
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                    }

                    ThemeSwatchTile(
                        label = "System",
                        isSelected = preferences.themeMode == ThemeMode.SYSTEM,
                        onClick = { onSelectThemeMode(ThemeMode.SYSTEM) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_${ThemeMode.SYSTEM.name}")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(color = Color.White)
                            val blackTriangle = Path().apply {
                                moveTo(size.width, 0f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(path = blackTriangle, color = Color.Black)
                        }
                    }

                    ThemeSwatchTile(
                        label = "Custom",
                        isSelected = preferences.themeMode == ThemeMode.MINIMAL_DARK,
                        onClick = onOpenCustomTheme,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_mode_CUSTOM")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF191C26))
                                .padding(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.sweepGradient(
                                            listOf(
                                                Color(0xFFFF3D57),
                                                Color(0xFFFFCA28),
                                                Color(0xFF66BB6A),
                                                Color(0xFF29B6F6),
                                                Color(0xFFAB47BC),
                                                Color(0xFFFF3D57)
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }
            }
            AndroidSettingsRowDivider()
            AndroidSettingsNavRow(
                title = "UI appearance",
                subtitle = if (preferences.uiAppearance == UiAppearance.HORIZON_UI) {
                    "Horizon • Flat translucent glass"
                } else {
                    "Aurora UI • Classic solid Material 3 surfaces"
                },
                icon = Icons.Default.AutoAwesome,
                badgeText = if (preferences.uiAppearance == UiAppearance.HORIZON_UI) "Horizon" else "Aurora",
                onClick = onOpenUiAppearance,
                modifier = Modifier.testTag("wallpaper_style_open_ui_appearance")
            )
        }

        // Live & Static Wallpapers
        AndroidSettingsCategoryHeader("Live & Static Wallpapers")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                if (systemLiveLabel != null) {
                    Text(
                        text = "Active Android live wallpaper: $systemLiveLabel",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.primary
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WallpaperHelper.presets.forEach { preset ->
                        val chipSelected = preferences.wallpaperThemeIndex == preset.index
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onSelectWallpaper(preset.index) },
                            leadingIcon = if (preset.isLive) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Live wallpaper",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Text(
                                    text = if (preset.isLive) "${preset.title} (Live)" else preset.title,
                                    fontSize = 12.sp
                                )
                            },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected),
                            modifier = Modifier.testTag("wallpaper_preset_${preset.index}")
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AndroidSettingsActionButton(
                        text = "Aurora Live Engine",
                        icon = Icons.Default.AutoAwesome,
                        onClick = { WallpaperHelper.applyAuroraSystemLiveWallpaper(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("set_aurora_live_wallpaper_btn")
                    )
                    AndroidSettingsActionButton(
                        text = "Live Picker",
                        icon = Icons.Default.Wallpaper,
                        emphasized = false,
                        onClick = { WallpaperHelper.openLiveWallpaperChooser(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_live_wallpaper_picker_btn")
                    )
                }

                AndroidSettingsActionButton(
                    text = "Change Android System Wallpaper",
                    icon = Icons.Default.Wallpaper,
                    emphasized = false,
                    onClick = { WallpaperHelper.openSystemWallpaperChooser(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_system_wallpaper_btn")
                )
            }
        }

        // Dynamic Wallpaper Colors & Manual Palette Seeds
        AndroidSettingsCategoryHeader("Color Palette & Material You")
        AndroidSettingsGroupCard {
            AndroidSettingsSwitchRow(
                title = "Wallpaper colours",
                subtitle = if (preferences.dynamicWallpaperColors) {
                    "Automatically adapts launcher & settings to active wallpaper"
                } else {
                    "Manual accent seed active (${preferences.colorPaletteSeed.label})"
                },
                checked = preferences.dynamicWallpaperColors,
                onCheckedChange = onToggleDynamicColors,
                icon = Icons.Default.ColorLens,
                switchTag = "wallpaper_colors_switch"
            )
            AndroidSettingsRowDivider()
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Accent Palette Seed",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorPaletteSeed.entries.forEach { seed ->
                        val selected = preferences.colorPaletteSeed == seed
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(seed.primaryColor))
                                .then(
                                    if (selected) Modifier.border(3.dp, scheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { onSelectSeed(seed) }
                                .testTag("palette_seed_${seed.name}")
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
            }
            if (isTabletLayout) {
                AndroidSettingsRowDivider()
                AndroidSettingsNavRow(
                    title = "Tablet expanded folders",
                    subtitle = "Customise folder icon mask & Material You backdrop",
                    icon = Icons.Default.Folder,
                    onClick = onOpenTabletFolders,
                    modifier = Modifier.testTag("settings_tablet_folders_detail_btn")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun ThemeSwatchTile(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    swatchContent: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) scheme.primary else scheme.outlineVariant,
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            swatchContent()
            if (isSelected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(scheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) scheme.primary else scheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconsAndDrawerPage(
    preferences: LauncherPreferences,
    previewApps: List<AppItem>,
    importedIconPack: ImportedIconPackState,
    isImportingIconPack: Boolean,
    onSelectIconShape: (IconShape) -> Unit,
    onSelectIconPackStyle: (IconPackStyle) -> Unit,
    onSelectIconSize: (IconSize) -> Unit,
    onSelectDrawerMode: (DrawerLayoutMode) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onImportFromFiles: () -> Unit,
    onImportFromFolder: () -> Unit,
    onOpenIconPackModal: () -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme

    val fallbackPreviewApps = remember {
        listOf(
            AppItem("preview_settings", "com.aurora.launcher.settings", label = "Aurora", category = AppCategory.TOOLS, iconColor = 0xFF7C4DFF, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "settings"),
            AppItem("preview_phone", "preview.phone", label = "Phone", category = AppCategory.COMMUNICATION, iconColor = 0xFF1976D2, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "phone"),
            AppItem("preview_msg", "preview.msg", label = "Messages", category = AppCategory.COMMUNICATION, iconColor = 0xFF0288D1, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "message"),
            AppItem("preview_cam", "preview.cam", label = "Camera", category = AppCategory.MEDIA, iconColor = 0xFFEA4335, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "camera")
        )
    }
    val displayedPreviewApps = remember(previewApps) {
        if (previewApps.size >= 4) previewApps.take(4)
        else (previewApps + fallbackPreviewApps).distinctBy { it.packageName }.take(4)
    }

    val importSubtitle = when {
        isImportingIconPack -> "Importing icon pack from files..."
        importedIconPack.totalIcons > 0 ->
            "${importedIconPack.packName ?: "Custom Pack"} (${importedIconPack.matchedCount}/${importedIconPack.totalIcons} matched)"
        else ->
            "Import .zip, .apk, or image icons from files"
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        val isHorizonUi = LocalHorizonUiEnabled.current
        AndroidSettingsCategoryHeader("Icon Preview & Shape")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isHorizonUi) horizonTranslucentInnerColor(scheme)
                            else settingsInnerSurfaceColor().copy(alpha = 0.65f)
                        )
                        .then(
                            if (isHorizonUi) {
                                Modifier.border(
                                    1.dp,
                                    horizonTranslucentBorderColor(scheme),
                                    RoundedCornerShape(18.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(vertical = 16.dp, horizontal = 8.dp)
                ) {
                    displayedPreviewApps.forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(64.dp)
                        ) {
                            AppIconGraphic(
                                app = app,
                                style = preferences.iconPackStyle,
                                size = preferences.iconSize.dpValue.dp,
                                shape = getIconShape(preferences.iconPackStyle, preferences.iconShape),
                                context = context
                            )
                            if (preferences.showAppLabels) {
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconShape.entries.forEach { shape ->
                        val isSelected = preferences.iconShape == shape
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isHorizonUi && isSelected -> horizonTranslucentSurfaceColor(scheme, isHighlighted = true)
                                        isHorizonUi -> horizonTranslucentInnerColor(scheme)
                                        isSelected -> scheme.primaryContainer
                                        else -> settingsInnerSurfaceColor().copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = when {
                                        isHorizonUi -> horizonTranslucentBorderColor(scheme, isHighlighted = isSelected)
                                        isSelected -> scheme.primary
                                        else -> scheme.outlineVariant.copy(alpha = 0.45f)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectIconShape(shape) }
                                .padding(vertical = 12.dp, horizontal = 6.dp)
                                .testTag("icon_shape_${shape.name}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(getIconShape(preferences.iconPackStyle, shape))
                                    .background(if (isSelected) scheme.primary else scheme.onSurfaceVariant)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = shape.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        AndroidSettingsCategoryHeader("Custom Icon Pack")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                DashedUploadBox(
                    subtitle = importSubtitle,
                    isLoading = isImportingIconPack,
                    onClick = onImportFromFiles,
                    modifier = Modifier.testTag("settings_icon_pack_box")
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AndroidSettingsActionButton(
                        text = "Pick folder",
                        icon = Icons.Default.FolderOpen,
                        emphasized = false,
                        onClick = onImportFromFolder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_icon_pack_folder_btn")
                    )
                    AndroidSettingsActionButton(
                        text = "Assign icons",
                        icon = Icons.Default.Apps,
                        onClick = onOpenIconPackModal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_icon_pack_styles_btn")
                    )
                }
            }

            IconPackStyle.entries.forEach { style ->
                AndroidSettingsRowDivider()
                val sub = if (style == IconPackStyle.IMPORTED_CUSTOM && importedIconPack.totalIcons == 0) {
                    "Tap to import .zip, .apk, or image icons"
                } else {
                    style.description
                }
                AndroidSettingsRadioRow(
                    title = style.label,
                    subtitle = sub,
                    selected = preferences.iconPackStyle == style,
                    onClick = {
                        if (style == IconPackStyle.IMPORTED_CUSTOM && importedIconPack.totalIcons == 0) {
                            onImportFromFiles()
                        } else {
                            onSelectIconPackStyle(style)
                        }
                    }
                )
            }
        }

        AndroidSettingsCategoryHeader("Icon Size & App Drawer")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Icon Size",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconSize.entries.forEach { size ->
                        val chipSelected = preferences.iconSize == size
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onSelectIconSize(size) },
                            label = { Text(size.label, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }
            }
            AndroidSettingsRowDivider()
            AndroidSettingsSwitchRow(
                title = "Show app labels",
                subtitle = "Display app titles under icons on Home and Drawer",
                checked = preferences.showAppLabels,
                onCheckedChange = onToggleShowLabels,
                icon = Icons.Default.Apps
            )
            AndroidSettingsRowDivider()
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "App Drawer Layout",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrawerLayoutMode.entries.forEach { mode ->
                        val chipSelected = preferences.drawerLayoutMode == mode
                        FilterChip(
                            selected = chipSelected,
                            onClick = { onSelectDrawerMode(mode) },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            colors = horizonGlassChipColors(),
                            border = horizonGlassChipBorder(chipSelected)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun TabletExpandedFoldersPage(
    preferences: LauncherPreferences,
    previewApps: List<AppItem>,
    onSelectFolderIconShape: (IconShape?) -> Unit,
    onSelectFolderBackdrop: (TabletFolderBackdrop) -> Unit,
    onSelectTabletFolderSize: (TabletFolderSize) -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val fallbackPreviewApps = remember {
        listOf(
            AppItem("preview_settings", "com.aurora.launcher.settings", label = "Aurora", category = AppCategory.TOOLS, iconColor = 0xFF7C4DFF, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "settings"),
            AppItem("preview_phone", "preview.phone", label = "Phone", category = AppCategory.COMMUNICATION, iconColor = 0xFF1976D2, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "phone"),
            AppItem("preview_msg", "preview.msg", label = "Messages", category = AppCategory.COMMUNICATION, iconColor = 0xFF0288D1, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "message"),
            AppItem("preview_cam", "preview.cam", label = "Camera", category = AppCategory.MEDIA, iconColor = 0xFFEA4335, iconType = AppIconType.BUILTIN_CODE, iconGlyphName = "camera")
        )
    }
    val displayedPreviewApps = remember(previewApps) {
        if (previewApps.size >= 4) previewApps.take(4)
        else (previewApps + fallbackPreviewApps).distinctBy { it.packageName }.take(4)
    }
    val effectivePreviewShape = preferences.tabletExpandedFolderIconShape ?: preferences.iconShape
    val backdropStyle = resolveTabletFolderBackdropStyle(
        backdrop = preferences.tabletFolderBackdrop,
        colorScheme = scheme
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsCategoryHeader("Live Folder Preview")
        AndroidSettingsGroupCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(backdropStyle.backgroundBrush)
                    .border(backdropStyle.borderWidth, backdropStyle.borderColor, RoundedCornerShape(22.dp))
                    .padding(16.dp)
                    .testTag("tablet_folder_live_preview")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = backdropStyle.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Productivity",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = backdropStyle.contentColor
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(backdropStyle.chipFillColor)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${preferences.tabletFolderBackdrop.label} • ${preferences.tabletExpandedFolderIconShape?.label ?: "Home (${preferences.iconShape.label})"}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = backdropStyle.accentColor
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        displayedPreviewApps.forEach { app ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(64.dp)
                            ) {
                                AppIconGraphic(
                                    app = app,
                                    style = preferences.iconPackStyle,
                                    size = 48.dp,
                                    shape = getIconShape(preferences.iconPackStyle, effectivePreviewShape),
                                    context = context
                                )
                                if (preferences.showAppLabels) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = app.displayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = backdropStyle.contentColor,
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

        AndroidSettingsCategoryHeader("Expanded Folder Icon Shape")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                val matchHomeSelected = preferences.tabletExpandedFolderIconShape == null
                AndroidSettingsActionButton(
                    text = "Match Home icons (${preferences.iconShape.label})",
                    emphasized = matchHomeSelected,
                    onClick = { onSelectFolderIconShape(null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tablet_folder_icon_shape_MATCH_HOME")
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val isHorizonUi = LocalHorizonUiEnabled.current
                    IconShape.entries.forEach { shape ->
                        val isSelected = preferences.tabletExpandedFolderIconShape == shape
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        isHorizonUi && isSelected -> horizonTranslucentSurfaceColor(scheme, isHighlighted = true)
                                        isHorizonUi -> horizonTranslucentInnerColor(scheme)
                                        isSelected -> scheme.primaryContainer
                                        else -> settingsInnerSurfaceColor().copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = when {
                                        isHorizonUi -> horizonTranslucentBorderColor(scheme, isHighlighted = isSelected)
                                        isSelected -> scheme.primary
                                        else -> scheme.outlineVariant.copy(alpha = 0.45f)
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onSelectFolderIconShape(shape) }
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                                .testTag("tablet_folder_icon_shape_${shape.name}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(getIconShape(preferences.iconPackStyle, shape))
                                    .background(if (isSelected) scheme.primary else scheme.onSurfaceVariant)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = shape.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        AndroidSettingsCategoryHeader("Material You Backdrop")
        AndroidSettingsGroupCard {
            TabletFolderBackdrop.entries.forEachIndexed { idx, backdropOption ->
                if (idx > 0) AndroidSettingsRowDivider()
                val isSelected = preferences.tabletFolderBackdrop == backdropOption
                val optionStyle = resolveTabletFolderBackdropStyle(backdropOption, scheme)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectFolderBackdrop(backdropOption) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("tablet_folder_backdrop_${backdropOption.name}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(optionStyle.backgroundBrush)
                            .border(optionStyle.borderWidth, optionStyle.borderColor, RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = optionStyle.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = backdropOption.label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = scheme.onSurface
                        )
                        Text(
                            text = backdropOption.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected",
                            tint = scheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        AndroidSettingsCategoryHeader("Tablet Folder Size")
        AndroidSettingsGroupCard {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                TabletFolderSize.entries.forEach { sizeOption ->
                    val selected = preferences.tabletFolderSize == sizeOption
                    AndroidSettingsActionButton(
                        text = sizeOption.label,
                        emphasized = selected,
                        onClick = { onSelectTabletFolderSize(sizeOption) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tablet_folders_page_size_${sizeOption.name}")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun HomeAndFeaturesPage(
    preferences: LauncherPreferences,
    onUpdatePreferences: ((LauncherPreferences) -> LauncherPreferences) -> Unit
) {
    val view = LocalView.current
    val isAtAGlanceEnabled = HomeScreenWidget.AT_A_GLANCE.id in preferences.enabledWidgets

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsCategoryHeader("Smart Surfaces & Widgets")
        AndroidSettingsGroupCard {
            AndroidSettingsSwitchRow(
                title = "Smart search",
                subtitle = "Swipe-down & dock search for apps, contacts, calculator & web",
                checked = preferences.enableSmartSearch,
                onCheckedChange = { enabled -> onUpdatePreferences { it.copy(enableSmartSearch = enabled) } },
                icon = Icons.Default.Search,
                switchTag = "feature_search_switch"
            )
            AndroidSettingsRowDivider()
            AndroidSettingsSwitchRow(
                title = "Productivity shelf",
                subtitle = "Left-side panel for notes, tasks, habits, toggles & media",
                checked = preferences.enableProductivityShelf,
                onCheckedChange = { enabled -> onUpdatePreferences { it.copy(enableProductivityShelf = enabled) } },
                icon = Icons.Default.ViewSidebar,
                switchTag = "feature_shelf_switch"
            )
            AndroidSettingsRowDivider()
            AndroidSettingsSwitchRow(
                title = "At a glance widget",
                subtitle = "Clock, date, battery & weather overview on home screen",
                checked = isAtAGlanceEnabled,
                onCheckedChange = { enabled ->
                    val updated = if (enabled) {
                        preferences.enabledWidgets + HomeScreenWidget.AT_A_GLANCE.id
                    } else {
                        preferences.enabledWidgets - HomeScreenWidget.AT_A_GLANCE.id
                    }
                    onUpdatePreferences { it.copy(enabledWidgets = updated) }
                },
                icon = Icons.Default.DashboardCustomize,
                switchTag = "feature_at_a_glance_switch"
            )
            AndroidSettingsRowDivider()
            AndroidSettingsSwitchRow(
                title = "Allow third-party widgets",
                subtitle = "Place & interactively resize Android system and app widgets on Home grid",
                checked = preferences.allowThirdPartyWidgets,
                onCheckedChange = { allowed -> onUpdatePreferences { it.copy(allowThirdPartyWidgets = allowed) } },
                icon = Icons.Default.Widgets,
                switchTag = "third_party_widgets_switch"
            )
        }

        AndroidSettingsCategoryHeader("Interaction & Feedback")
        AndroidSettingsGroupCard {
            AndroidSettingsSwitchRow(
                title = "Haptic feedback",
                subtitle = "Tactile vibration on long-press, drag & widget resize handles",
                checked = preferences.hapticFeedbackEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    }
                    onUpdatePreferences { it.copy(hapticFeedbackEnabled = enabled) }
                },
                icon = Icons.Default.Vibration,
                switchTag = "feature_haptic_switch"
            )
            AndroidSettingsRowDivider()
            AndroidSettingsSwitchRow(
                title = "Show home grid guides",
                subtitle = "Display cell outlines on the free-placement home screen grid",
                checked = preferences.showHomeGridGuides,
                onCheckedChange = { enabled -> onUpdatePreferences { it.copy(showHomeGridGuides = enabled) } },
                icon = Icons.Default.GridOn,
                switchTag = "feature_grid_guides_switch"
            )
            AndroidSettingsRowDivider()
            AndroidSettingsSwitchRow(
                title = "Auto-launch single search match",
                subtitle = "Open the app immediately when Smart Search narrows to one result",
                checked = preferences.autoLaunchSingleMatch,
                onCheckedChange = { enabled -> onUpdatePreferences { it.copy(autoLaunchSingleMatch = enabled) } },
                icon = Icons.Default.TouchApp,
                switchTag = "feature_auto_launch_switch"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DeviceModePage(
    preferences: LauncherPreferences,
    isTabletLayout: Boolean,
    onSelectDeviceMode: (DeviceMode) -> Unit,
    onSelectTabletFolderSize: (TabletFolderSize) -> Unit,
    onOpenTabletFolderCustomisation: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsCategoryHeader("Active Display Layout")
        AndroidSettingsGroupCard {
            AndroidSettingsNavRow(
                title = if (isTabletLayout) "Tablet layout active" else "Phone layout active",
                subtitle = "In Tablet mode, swipe up from the left or right edge for side App Drawers and expandable folders.",
                icon = if (isTabletLayout) Icons.Default.TabletAndroid else Icons.Default.PhoneAndroid,
                showChevron = false,
                onClick = {}
            )
            DeviceMode.entries.forEach { mode ->
                AndroidSettingsRowDivider()
                val iconVector = when (mode) {
                    DeviceMode.AUTO -> Icons.Default.Devices
                    DeviceMode.PHONE -> Icons.Default.PhoneAndroid
                    DeviceMode.TABLET -> Icons.Default.TabletAndroid
                }
                AndroidSettingsRadioRow(
                    title = mode.label,
                    subtitle = mode.description,
                    selected = preferences.deviceMode == mode,
                    icon = iconVector,
                    onClick = { onSelectDeviceMode(mode) },
                    modifier = Modifier.testTag("device_mode_${mode.name}")
                )
            }
        }

        if (isTabletLayout) {
            AndroidSettingsCategoryHeader("Tablet Folder Size & Styling")
            AndroidSettingsGroupCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    TabletFolderSize.entries.forEach { sizeOption ->
                        val selected = preferences.tabletFolderSize == sizeOption
                        AndroidSettingsActionButton(
                            text = "${sizeOption.label} (${sizeOption.tileSizeDp}dp)",
                            emphasized = selected,
                            onClick = { onSelectTabletFolderSize(sizeOption) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_tablet_folder_size_${sizeOption.name}")
                        )
                    }
                }
                AndroidSettingsRowDivider()
                AndroidSettingsNavRow(
                    title = "Customise shape & backdrop",
                    subtitle = "Configure Material You backdrops and custom icon shapes for expanded tablet folders",
                    icon = Icons.Default.Folder,
                    onClick = onOpenTabletFolderCustomisation,
                    modifier = Modifier.testTag("device_mode_tablet_folder_customise_btn")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun AppsAndDefaultPage(
    hiddenApps: List<AppItem>,
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onUnhideApp: (AppItem) -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsCategoryHeader("Default Home App")
        AndroidSettingsGroupCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_aurora_icon),
                    contentDescription = "Aurora Launcher Icon",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aurora Launcher",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isDefaultLauncher) {
                            "Currently set as your Android default Home launcher"
                        } else {
                            "Set Aurora Launcher as your system Home app to open on Home gesture"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                AndroidSettingsActionButton(
                    text = if (isDefaultLauncher) "Default Home Active" else "Set as default launcher",
                    icon = if (isDefaultLauncher) Icons.Default.CheckCircle else Icons.Default.Home,
                    emphasized = !isDefaultLauncher,
                    onClick = onSetDefaultLauncher,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_default_launcher_button")
                )
            }
        }

        AndroidSettingsCategoryHeader("Hidden Apps (${hiddenApps.size})")
        AndroidSettingsGroupCard {
            if (hiddenApps.isEmpty()) {
                Text(
                    text = "No hidden apps. Long-press any app icon to move it to your password-protected App Vault.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                hiddenApps.forEachIndexed { idx, app ->
                    if (idx > 0) AndroidSettingsRowDivider(insetStart = 16.dp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onUnhideApp(app) }) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Unhide ${app.displayLabel}",
                                tint = scheme.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun DiagnosticsPage(
    onOpenCrashAssistant: () -> Unit
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val faults by RenderFailsafeMonitor.faults.collectAsState()
    val simulatedTest by RenderFailsafeMonitor.simulatedTestMode.collectAsState()
    val softwareFallback by RenderFailsafeMonitor.softwareFallbackActive.collectAsState()
    var showFaultDialog by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsCategoryHeader("Purple Render Failsafe & Crash Assistant")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = if (faults.isEmpty()) {
                        "Renderer healthy (${if (softwareFallback) "Software mode" else "Hardware GPU"}). If a UI or driver component fails, it displays in purple and logs to Crash Assistant."
                    } else {
                        "${faults.size} render/driver issue(s) captured in Purple Failsafe mode."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )

                faults.firstOrNull()?.let { latest ->
                    PurpleFailsafeCard(
                        fault = latest,
                        onTapDetails = { showFaultDialog = true },
                        onOpenCrashAssistant = onOpenCrashAssistant
                    )
                }

                AndroidSettingsActionButton(
                    text = if (simulatedTest) "Stop failsafe test" else "Test purple failsafe",
                    icon = Icons.Default.BugReport,
                    emphasized = simulatedTest,
                    onClick = { RenderFailsafeMonitor.setSimulatedTestMode(!simulatedTest) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_purple_failsafe_button")
                )

                AndroidSettingsActionButton(
                    text = "Open Crash Assistant",
                    emphasized = true,
                    onClick = onOpenCrashAssistant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_crash_assistant_button")
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }

    if (showFaultDialog && faults.isNotEmpty()) {
        PurpleFailsafeDetailsDialog(
            faults = faults,
            softwareFallbackActive = softwareFallback,
            onClearAll = {
                RenderFailsafeMonitor.clearActiveFaults(context)
                showFaultDialog = false
            },
            onOpenCrashAssistant = onOpenCrashAssistant,
            onDismiss = { showFaultDialog = false }
        )
    }
}

@Composable
private fun AboutPage(onOpenSetup: () -> Unit = {}) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val currentVersion = BuildConfig.VERSION_NAME

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }

    val onCheckForUpdate: () -> Unit = {
        if (!isCheckingUpdate) {
            isCheckingUpdate = true
            updateResult = null
            coroutineScope.launch {
                val result = AppUpdateChecker.checkForUpdate(currentVersion)
                isCheckingUpdate = false
                updateResult = result
                if (result is UpdateCheckResult.UpdateAvailable) {
                    AppUpdateChecker.openDownloadUrl(context, result.downloadUrl)
                }
            }
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        AndroidSettingsGroupCard {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_aurora_icon),
                    contentDescription = "Aurora Launcher Icon",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Aurora Launcher",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Native Android Launcher • Material 3 & Horizon UI",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        }

        AndroidSettingsCategoryHeader("Update")
        AndroidSettingsGroupCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val result = updateResult
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                when (result) {
                                    is UpdateCheckResult.UpdateAvailable -> scheme.primaryContainer
                                    is UpdateCheckResult.UpToDate -> scheme.secondaryContainer
                                    is UpdateCheckResult.Error -> scheme.errorContainer
                                    null -> scheme.surfaceVariant
                                }
                            )
                    ) {
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = scheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = when (result) {
                                    is UpdateCheckResult.UpdateAvailable -> Icons.Default.Download
                                    is UpdateCheckResult.UpToDate -> Icons.Default.CheckCircle
                                    is UpdateCheckResult.Error -> Icons.Default.Info
                                    null -> Icons.Default.SystemUpdate
                                },
                                contentDescription = "Update status",
                                tint = when (result) {
                                    is UpdateCheckResult.UpdateAvailable -> scheme.onPrimaryContainer
                                    is UpdateCheckResult.UpToDate -> scheme.onSecondaryContainer
                                    is UpdateCheckResult.Error -> scheme.onErrorContainer
                                    null -> scheme.primary
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isCheckingUpdate -> "Checking for updates..."
                                result is UpdateCheckResult.UpdateAvailable -> "Update available (v${result.latestVersion})"
                                result is UpdateCheckResult.UpToDate -> "Launcher up to date"
                                result is UpdateCheckResult.Error -> "Couldn't check for updates"
                                else -> "Update"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface,
                            modifier = Modifier.testTag("about_update_status_text")
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when {
                                isCheckingUpdate -> "Contacting alyaanhayat.github.io/Twilight"
                                result is UpdateCheckResult.UpdateAvailable ->
                                    "A newer version is available than v$currentVersion. Opening download link in your browser."
                                result is UpdateCheckResult.UpToDate ->
                                    if (result.latestVersion != null) {
                                        "Current version v$currentVersion matches or is newer than v${result.latestVersion}."
                                    } else {
                                        "No newer version was found at alyaanhayat.github.io/Twilight."
                                    }
                                result is UpdateCheckResult.Error -> result.message
                                else -> "Check alyaanhayat.github.io/Twilight for a newer version than v$currentVersion."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                when (val result = updateResult) {
                    is UpdateCheckResult.UpdateAvailable -> {
                        AndroidSettingsActionButton(
                            text = "Download latest (v${result.latestVersion})",
                            icon = Icons.Default.Download,
                            emphasized = true,
                            onClick = { AppUpdateChecker.openDownloadUrl(context, result.downloadUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_download_update_btn")
                        )
                        AndroidSettingsActionButton(
                            text = "Check again",
                            icon = Icons.Default.SystemUpdate,
                            emphasized = false,
                            onClick = onCheckForUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_update_btn")
                        )
                    }
                    is UpdateCheckResult.Error -> {
                        AndroidSettingsActionButton(
                            text = "Update",
                            icon = Icons.Default.SystemUpdate,
                            emphasized = true,
                            enabled = !isCheckingUpdate,
                            onClick = onCheckForUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_update_btn")
                        )
                        AndroidSettingsActionButton(
                            text = "Open Twilight website",
                            icon = Icons.Default.Download,
                            emphasized = false,
                            onClick = { AppUpdateChecker.openDownloadUrl(context, AppUpdateChecker.UPDATE_SITE_URL) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_open_update_site_btn")
                        )
                    }
                    else -> {
                        AndroidSettingsActionButton(
                            text = if (isCheckingUpdate) "Checking..." else "Update",
                            icon = Icons.Default.SystemUpdate,
                            emphasized = true,
                            enabled = !isCheckingUpdate,
                            onClick = onCheckForUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_update_btn")
                        )
                    }
                }
            }
        }

        AndroidSettingsCategoryHeader("Software Information")
        AndroidSettingsGroupCard {
            AboutDetailRow("App Name", "Aurora Launcher")
            AndroidSettingsRowDivider(insetStart = 16.dp)
            AboutDetailRow("Version", "PR2 (v$currentVersion)")
            AndroidSettingsRowDivider(insetStart = 16.dp)
            AboutDetailRow("Theme Engine", "Material 3 Dynamic + Horizon Translucent Glass")
            AndroidSettingsRowDivider(insetStart = 16.dp)
            AboutDetailRow("Live Wallpapers", "Built-in Live Canvas + Android WallpaperService")
            AndroidSettingsRowDivider(insetStart = 16.dp)
            AboutDetailRow("Developer", "Twilight")
        }

        AndroidSettingsGroupCard {
            Box(modifier = Modifier.padding(16.dp)) {
                AndroidSettingsActionButton(
                    text = "Open first-time setup guide",
                    icon = Icons.Default.AutoAwesome,
                    onClick = onOpenSetup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_reopen_setup_btn")
                )
            }
        }

        Text(
            text = "© 2026 Twilight. All rights reserved.",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun AboutDetailRow(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant
        )
    }
}
