package com.example.ui.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassButtonBorder
import com.example.ui.theme.horizonGlassButtonColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonTranslucentBorderColor
import com.example.ui.theme.horizonTranslucentInnerColor
import kotlinx.coroutines.delay

@Composable
fun ScreenTimeWidget(
    modifier: Modifier = Modifier
) {
    val isHorizonUi = LocalHorizonUiEnabled.current
    var focusTimerSeconds by remember { mutableIntStateOf(25 * 60) }
    var isFocusTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isFocusTimerRunning) {
        while (isFocusTimerRunning && focusTimerSeconds > 0) {
            delay(1000L)
            focusTimerSeconds -= 1
        }
        if (focusTimerSeconds == 0) {
            isFocusTimerRunning = false
        }
    }

    val minutes = focusTimerSeconds / 60
    val seconds = focusTimerSeconds % 60
    val formattedTime = "%02d:%02d".format(minutes, seconds)
    val scheme = MaterialTheme.colorScheme
    val cardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isHorizonUi) {
                    Modifier.horizonGlassSurface(shape = cardShape)
                } else {
                    Modifier
                        .clip(cardShape)
                        .background(scheme.surfaceVariant.copy(alpha = 0.62f))
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.30f), cardShape)
                }
            )
            .testTag("productivity_screentime_widget")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassBottom,
                            contentDescription = "Wellbeing",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Digital Wellbeing",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Goal: 4h / day",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Screen time stats bar
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "2h 35m",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "65% of daily limit",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.65f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = scheme.primary,
                trackColor = if (isHorizonUi) horizonTranslucentInnerColor(scheme) else scheme.surface
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Focus Mode Session
            val timerBoxShape = RoundedCornerShape(16.dp)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(timerBoxShape)
                    .background(
                        if (isHorizonUi) horizonTranslucentInnerColor(scheme)
                        else scheme.surface.copy(alpha = 0.52f)
                    )
                    .then(
                        if (isHorizonUi) {
                            Modifier.border(
                                1.dp,
                                horizonTranslucentBorderColor(scheme, false).copy(alpha = 0.35f),
                                timerBoxShape
                            )
                        } else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isFocusTimerRunning) "Focus Mode Active" else "25m Deep Work",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isFocusTimerRunning) {
                            isFocusTimerRunning = false
                            focusTimerSeconds = 25 * 60
                        } else {
                            isFocusTimerRunning = true
                        }
                    },
                    colors = if (isHorizonUi && !isFocusTimerRunning) {
                        horizonGlassButtonColors(emphasized = true)
                    } else {
                        ButtonDefaults.buttonColors(
                            containerColor = if (isFocusTimerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    },
                    border = if (isHorizonUi && !isFocusTimerRunning) horizonGlassButtonBorder(emphasized = true) else null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("focus_timer_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isFocusTimerRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isFocusTimerRunning) "Stop" else "Start",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isFocusTimerRunning) "End" else "Start")
                }
            }
        }
    }
}
