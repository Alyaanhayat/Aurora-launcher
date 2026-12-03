package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.model.IconPackStyle
import com.example.model.IconShape
import com.example.ui.components.AppIconGraphic
import com.example.ui.components.getIconShape
import com.example.ui.theme.LocalHorizonUiEnabled
import com.example.ui.theme.horizonGlassButton
import com.example.ui.theme.horizonGlassChipColors
import com.example.ui.theme.horizonGlassSurface
import com.example.ui.theme.horizonTranslucentBackdropColor
import com.example.ui.theme.horizonTranslucentBorderColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartSearchOverlay(
    apps: List<AppItem>,
    iconPackStyle: IconPackStyle,
    iconShape: IconShape = IconShape.SQUIRCLE,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val isHorizonUi = LocalHorizonUiEnabled.current
    val colorScheme = MaterialTheme.colorScheme
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Evaluate live math expression if any
    val mathResult = remember(searchQuery) {
        evaluateMathExpression(searchQuery)
    }

    val visibleApps = remember(apps) { apps.filter { !it.isHidden } }

    // Filter apps
    val filteredApps = remember(searchQuery, selectedCategory, visibleApps) {
        visibleApps.filter { app ->
            val matchesCategory = selectedCategory == null || app.category == selectedCategory
            val matchesQuery = if (searchQuery.isBlank()) {
                true
            } else {
                app.displayLabel.contains(searchQuery, ignoreCase = true) ||
                        app.packageName.contains(searchQuery, ignoreCase = true) ||
                        app.category.title.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesQuery
        }
    }

    val isDarkSurface = colorScheme.background.luminance() < 0.5f
    val backdropBrush: Brush = if (isHorizonUi) {
        SolidColor(
            horizonTranslucentBackdropColor(colorScheme)
                .copy(alpha = if (isDarkSurface) 0.36f else 0.44f)
        )
    } else {
        SolidColor(colorScheme.background)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("smart_search_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Search Input Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(44.dp)
                        .then(
                            if (isHorizonUi) Modifier.horizonGlassButton(shape = CircleShape, emphasized = false)
                            else Modifier
                        )
                        .testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (isHorizonUi) {
                                Modifier.horizonGlassSurface(
                                    shape = RoundedCornerShape(28.dp),
                                    alphaScale = 1.05f,
                                    isHighlighted = true
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search apps, shortcuts, or calculate...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                if (filteredApps.isNotEmpty()) {
                                    onAppClick(filteredApps.first())
                                }
                            }
                        ),
                        shape = RoundedCornerShape(28.dp),
                        colors = if (isHorizonUi) {
                            OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            )
                        } else {
                            val solidSearchFill = lerp(colorScheme.surface, colorScheme.surfaceVariant, 0.52f)
                            OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = solidSearchFill,
                                unfocusedContainerColor = solidSearchFill,
                                focusedBorderColor = colorScheme.primary,
                                unfocusedBorderColor = colorScheme.outlineVariant
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("smart_search_text_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Category Filter Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AppCategory.entries.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCategory = if (isSelected) null else cat
                        },
                        label = { Text(cat.title, fontSize = 12.sp) },
                        colors = if (isHorizonUi) {
                            horizonGlassChipColors()
                        } else {
                            FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colorScheme.primary,
                                selectedLabelColor = colorScheme.onPrimary,
                                containerColor = lerp(colorScheme.surface, colorScheme.surfaceVariant, 0.45f),
                                labelColor = colorScheme.onSurface
                            )
                        },
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isHorizonUi) {
                                horizonTranslucentBorderColor(colorScheme, isHighlighted = isSelected)
                            } else {
                                colorScheme.outlineVariant
                            }
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Live Calculator Result Card
            if (mathResult != null) {
                val calcShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .then(
                            if (isHorizonUi) {
                                Modifier.horizonGlassSurface(shape = calcShape, alphaScale = 1.1f, isHighlighted = true)
                            } else {
                                Modifier
                                    .clip(calcShape)
                                    .background(colorScheme.primaryContainer)
                                    .border(1.dp, colorScheme.outlineVariant, calcShape)
                            }
                        )
                        .testTag("search_calculator_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = "Calculator",
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = searchQuery,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "= $mathResult",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(mathResult))
                            },
                            modifier = if (isHorizonUi) {
                                Modifier.horizonGlassButton(shape = CircleShape, emphasized = false)
                            } else {
                                Modifier
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy result",
                                tint = colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Web Search Action Card if user is typing
            if (searchQuery.isNotBlank()) {
                val webShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .then(
                            if (isHorizonUi) {
                                Modifier.horizonGlassSurface(shape = webShape)
                            } else {
                                Modifier
                                    .clip(webShape)
                                    .background(lerp(colorScheme.surface, colorScheme.surfaceVariant, 0.45f))
                                    .border(1.dp, colorScheme.outlineVariant, webShape)
                            }
                        )
                        .clickable {
                            val webIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.google.com/search?q=${Uri.encode(searchQuery)}")
                            )
                            runCatching { context.startActivity(webIntent) }
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInBrowser,
                            contentDescription = "Search Web",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Search web for \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Results List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 8.dp)
            ) {
                if (filteredApps.isEmpty() && searchQuery.isNotBlank()) {
                    item(contentType = "empty") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp)
                        ) {
                            Text(
                                text = "No matching apps found",
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try searching Google above or adjust your keywords",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                } else {
                    items(filteredApps, key = { it.id }, contentType = { "search_app_row" }) { app ->
                        val rowShape = RoundedCornerShape(16.dp)
                        val rowModifier = if (isHorizonUi) {
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .horizonGlassSurface(shape = rowShape, alphaScale = 0.92f)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(rowShape)
                                .background(lerp(colorScheme.surface, colorScheme.surfaceVariant, 0.35f))
                                .border(
                                    width = 1.dp,
                                    color = colorScheme.outlineVariant,
                                    shape = rowShape
                                )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = rowModifier
                                .clickable { onAppClick(app) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("search_result_${app.packageName.replace('.', '_')}")
                        ) {
                            AppIconGraphic(
                                app = app,
                                style = iconPackStyle,
                                size = 42.dp,
                                shape = getIconShape(iconPackStyle, iconShape),
                                context = context
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "${app.category.title} • ${app.packageName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simple fast math expression evaluator for instant calculator in search
private fun evaluateMathExpression(query: String): String? {
    val clean = query.trim()
    if (!clean.matches(Regex("""^[\d\s+\-*/%.^()]+$""")) || clean.length < 3) return null

    // Check if contains at least one operator
    if (!clean.any { it in "+-*/%" }) return null

    return runCatching {
        val sanitized = clean.replace(" ", "")
        // Simple 2-operand or basic chain calculation
        when {
            "+" in sanitized -> {
                val parts = sanitized.split("+")
                val sum = parts.map { it.toDouble() }.sum()
                formatResult(sum)
            }
            "*" in sanitized -> {
                val parts = sanitized.split("*")
                val product = parts.map { it.toDouble() }.reduce { a, b -> a * b }
                formatResult(product)
            }
            "/" in sanitized -> {
                val parts = sanitized.split("/")
                val div = parts.map { it.toDouble() }.reduce { a, b -> a / b }
                formatResult(div)
            }
            "-" in sanitized && !sanitized.startsWith("-") -> {
                val parts = sanitized.split("-")
                val diff = parts.map { it.toDouble() }.reduce { a, b -> a - b }
                formatResult(diff)
            }
            else -> null
        }
    }.getOrNull()
}

private fun formatResult(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        "%.4f".format(value).trimEnd('0').trimEnd('.')
    }
}
