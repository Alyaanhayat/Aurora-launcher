package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CrashLogEntry
import com.example.ui.components.RenderFailsafeMonitor
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassButton
import com.example.ui.theme.horizonGlassButtonBorder
import com.example.ui.theme.horizonGlassButtonColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonScreenBackground
import com.example.ui.theme.horizonTranslucentBorderColor
import com.example.ui.theme.horizonTranslucentButtonColor
import com.example.ui.theme.horizonTranslucentInnerColor

@Composable
fun CrashAssistantScreen(
    isTabletLayout: Boolean = false,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    val crashHistory by RenderFailsafeMonitor.crashHistory.collectAsState()
    val softwareFallbackActive by RenderFailsafeMonitor.softwareFallbackActive.collectAsState()
    val simulatedTest by RenderFailsafeMonitor.simulatedTestMode.collectAsState()
    val colorScheme = MaterialTheme.colorScheme
    val isHorizonUi = LocalHorizonUiEnabled.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .horizonScreenBackground()
            .testTag("crash_assistant_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top App Bar styled to match Aurora Settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .heightIn(min = 52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .then(
                                if (isHorizonUi) Modifier.horizonGlassButton(CircleShape, emphasized = false)
                                else Modifier
                            )
                            .testTag("crash_assistant_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isHorizonUi) horizonTranslucentInnerColor(colorScheme)
                                else colorScheme.primary.copy(alpha = 0.16f)
                            )
                            .then(
                                if (isHorizonUi) {
                                    Modifier.border(
                                        1.dp,
                                        horizonTranslucentBorderColor(colorScheme, isHighlighted = true),
                                        CircleShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = "Crash Assistant",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Crash Assistant",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 21.sp
                            ),
                            color = colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Aurora Launcher Prerelease • ${crashHistory.size} saved crash log(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (crashHistory.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            RenderFailsafeMonitor.clearCrashHistory(context)
                            RenderFailsafeMonitor.clearActiveFaults(context)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .then(
                                if (isHorizonUi) Modifier.horizonGlassButton(CircleShape, emphasized = false)
                                else Modifier
                            )
                            .testTag("crash_assistant_clear_all")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear all logs",
                            tint = colorScheme.error
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .widthIn(max = if (isTabletLayout) 740.dp else Dp.Unspecified)
                    .padding(horizontal = 16.dp)
            ) {
                AndroidSettingsCategoryHeader(title = "Device & Renderer")
                Spacer(modifier = Modifier.height(4.dp))

                // Device Telemetry & Render Mode Card
                val deviceCardShape = RoundedCornerShape(24.dp)
                val deviceCardModifier = if (isHorizonUi) {
                    Modifier
                        .fillMaxWidth()
                        .horizonGlassSurface(
                            shape = deviceCardShape,
                            isHighlighted = softwareFallbackActive || simulatedTest
                        )
                } else {
                    Modifier
                        .fillMaxWidth()
                        .clip(deviceCardShape)
                        .background(settingsCardSurfaceColor())
                        .border(
                            width = 1.dp,
                            color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                            shape = deviceCardShape
                        )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = deviceCardModifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primary.copy(alpha = 0.14f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isHorizonUi -> horizonTranslucentButtonColor(
                                            colorScheme,
                                            emphasized = softwareFallbackActive
                                        )
                                        softwareFallbackActive -> colorScheme.tertiaryContainer
                                        else -> colorScheme.primaryContainer
                                    }
                                )
                                .then(
                                    if (isHorizonUi) {
                                        Modifier.border(
                                            1.dp,
                                            horizonTranslucentBorderColor(
                                                colorScheme,
                                                isHighlighted = softwareFallbackActive
                                            ),
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (softwareFallbackActive) "Software Render Mode" else "Hardware GPU",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = when {
                                    isHorizonUi -> colorScheme.onSurface
                                    softwareFallbackActive -> colorScheme.onTertiaryContainer
                                    else -> colorScheme.onPrimaryContainer
                                }
                            )
                        }
                    }

                    Text(
                        text = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • ABI: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                RenderFailsafeMonitor.setSimulatedTestMode(!simulatedTest)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = if (isHorizonUi) {
                                horizonGlassButtonColors(emphasized = simulatedTest)
                            } else if (simulatedTest) {
                                ButtonDefaults.filledTonalButtonColors(
                                    containerColor = colorScheme.primaryContainer,
                                    contentColor = colorScheme.onPrimaryContainer
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors(
                                    contentColor = colorScheme.primary
                                )
                            },
                            border = if (isHorizonUi) {
                                horizonGlassButtonBorder(emphasized = simulatedTest)
                            } else {
                                BorderStroke(
                                    width = 1.dp,
                                    color = if (simulatedTest) colorScheme.primary else colorScheme.outline
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("crash_assistant_test_trigger")
                        ) {
                            Text(
                                text = if (simulatedTest) "Stop Failsafe Test" else "Simulate Render Error",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                AndroidSettingsCategoryHeader(
                    title = if (crashHistory.isEmpty()) "Diagnostics Status" else "Recorded Crash & Render Logs"
                )
                Spacer(modifier = Modifier.height(4.dp))

                if (crashHistory.isEmpty()) {
                    val emptyCardShape = RoundedCornerShape(24.dp)
                    val emptyCardModifier = if (isHorizonUi) {
                        Modifier
                            .fillMaxWidth()
                            .horizonGlassSurface(shape = emptyCardShape)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .clip(emptyCardShape)
                            .background(settingsCardSurfaceColor())
                            .border(
                                width = 1.dp,
                                color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                                shape = emptyCardShape
                            )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = emptyCardModifier.padding(horizontal = 24.dp, vertical = 28.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "No crashes",
                                    tint = colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                text = "No crashes recorded",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Every UI render failure, graphics driver fault, or unexpected crash is automatically logged here with date, time, and device details so you can easily inspect or share it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("crash_assistant_log_list")
                    ) {
                        items(crashHistory, key = { it.id }) { entry ->
                            CrashLogCard(
                                entry = entry,
                                isHorizonUi = isHorizonUi,
                                onCopy = { RenderFailsafeMonitor.copyCrashEntryToClipboard(context, entry) },
                                onShare = { RenderFailsafeMonitor.shareCrashEntry(context, entry) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrashLogCard(
    entry: CrashLogEntry,
    isHorizonUi: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    val badgeBg = when {
        entry.wasFatalCrash -> colorScheme.errorContainer
        entry.isDriverIssue -> colorScheme.tertiaryContainer
        else -> colorScheme.primaryContainer
    }
    val badgeFg = when {
        entry.wasFatalCrash -> colorScheme.onErrorContainer
        entry.isDriverIssue -> colorScheme.onTertiaryContainer
        else -> colorScheme.onPrimaryContainer
    }

    val cardShape = RoundedCornerShape(24.dp)
    val cardModifier = if (isHorizonUi) {
        Modifier
            .fillMaxWidth()
            .horizonGlassSurface(
                shape = cardShape,
                isHighlighted = entry.wasFatalCrash
            )
    } else {
        Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(settingsCardSurfaceColor())
            .border(
                width = 1.dp,
                color = if (entry.wasFatalCrash) colorScheme.error.copy(alpha = 0.50f)
                else colorScheme.outlineVariant.copy(alpha = 0.45f),
                shape = cardShape
            )
    }

    val logContainerBg = if (isHorizonUi) {
        horizonTranslucentInnerColor(colorScheme)
    } else {
        settingsInnerSurfaceColor()
    }
    val logContainerBorder = if (isHorizonUi) {
        horizonTranslucentBorderColor(colorScheme)
    } else {
        colorScheme.outlineVariant.copy(alpha = 0.4f)
    }

    Column(
        modifier = cardModifier
            .clickable { expanded = !expanded }
            .padding(16.dp)
            .testTag("crash_log_card_${entry.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            entry.wasFatalCrash -> "CRASH"
                            entry.isDriverIssue -> "DRIVER FAULT"
                            else -> "UI FAILSAFE"
                        },
                        color = badgeFg,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                    )
                }
                Text(
                    text = entry.component,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = entry.reason,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            ),
            color = colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = "Date & Time",
                tint = colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = entry.dateTime,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.PhoneAndroid,
                contentDescription = "Device",
                tint = colorScheme.secondary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${entry.deviceName} • ${entry.androidVersion}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = colorScheme.onSurfaceVariant
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = "Hardware: ${entry.hardwareInfo}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant
                )
                if (entry.technicalLog.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(logContainerBg)
                            .border(1.dp, logContainerBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = entry.technicalLog,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onCopy,
                shape = RoundedCornerShape(14.dp),
                colors = if (isHorizonUi) {
                    horizonGlassButtonColors(emphasized = false)
                } else {
                    ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.primary)
                },
                border = if (isHorizonUi) {
                    horizonGlassButtonBorder(emphasized = false)
                } else {
                    BorderStroke(1.dp, colorScheme.outline)
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Copy Log",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                )
            }

            Button(
                onClick = onShare,
                shape = RoundedCornerShape(14.dp),
                colors = if (isHorizonUi) {
                    horizonGlassButtonColors(emphasized = true)
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                },
                border = if (isHorizonUi) {
                    horizonGlassButtonBorder(emphasized = true)
                } else {
                    null
                },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Share",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
