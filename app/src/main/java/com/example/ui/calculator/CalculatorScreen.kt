package com.example.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.KeypadShape
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    keypadShape: KeypadShape,
    hapticsEnabled: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onParenthesis: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onHistoryClick: (CalcHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHistory by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val exprScroll = rememberScrollState()

    LaunchedEffect(uiState.expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }

    fun triggerHaptic() {
        if (hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Display Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Display toolbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { showHistory = !showHistory },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("history_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = stringResource(R.string.cd_history_toggle),
                                tint = if (showHistory) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (uiState.expression.isNotEmpty() || uiState.livePreview.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    val copyText = uiState.livePreview.ifEmpty { uiState.expression }
                                    clipboard.setText(AnnotatedString(copyText))
                                    triggerHaptic()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("copy_result_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_result),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Collapsible Recent History Strip
                    AnimatedVisibility(
                        visible = showHistory,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.calc_history_title),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (uiState.history.isNotEmpty()) {
                                    TextButton(
                                        onClick = onClearHistory,
                                        modifier = Modifier.testTag("clear_history_button")
                                    ) {
                                        Text(stringResource(R.string.calc_history_clear))
                                    }
                                }
                            }
                            if (uiState.history.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.calc_history_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(uiState.history) { item ->
                                        Surface(
                                            onClick = {
                                                triggerHaptic()
                                                onHistoryClick(item)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 2.dp
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 8.dp
                                                )
                                            ) {
                                                Text(
                                                    text = item.expression,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "= ${item.result}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontFamily = SpaceGroteskFontFamily,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Expression & Live Preview
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        val displayLen = uiState.expression.length
                        val exprFontSize = when {
                            displayLen <= 9 -> 48.sp
                            displayLen <= 14 -> 38.sp
                            else -> 30.sp
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(exprScroll),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = uiState.expression.ifEmpty { "0" },
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = exprFontSize,
                                lineHeight = exprFontSize * 1.15f,
                                color = if (uiState.expression.isEmpty()) {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                modifier = Modifier.testTag("calculator_expression_display")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val statusText = uiState.errorMessage ?: uiState.livePreview
                        val statusColor = if (uiState.errorMessage != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }

                        Text(
                            text = statusText.ifEmpty { " " },
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (uiState.errorMessage != null) 16.sp else 26.sp,
                            color = statusColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("calculator_preview_display")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Responsive Keypad Grid
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.45f)
            ) {
                val buttonShape = when (keypadShape) {
                    KeypadShape.PILL -> CircleShape
                    KeypadShape.SQUIRCLE -> RoundedCornerShape(22.dp)
                    KeypadShape.CIRCLE -> CircleShape
                }
                val rowSpacing = 10.dp
                val colSpacing = 10.dp
                val cellHeight = ((maxHeight - rowSpacing * 4) / 5).coerceIn(54.dp, 86.dp)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(rowSpacing)
                ) {
                    // Row 1: AC, (), %, ÷
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(colSpacing)
                    ) {
                        CalcKey(
                            label = "AC",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_ac"),
                            onClick = { triggerHaptic(); onClear() }
                        )
                        CalcKey(
                            label = "( )",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_paren"),
                            onClick = { triggerHaptic(); onParenthesis() }
                        )
                        CalcKey(
                            label = "%",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_percent"),
                            onClick = { triggerHaptic(); onPercent() }
                        )
                        CalcKey(
                            label = "÷",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_div"),
                            onClick = { triggerHaptic(); onOperator("÷") }
                        )
                    }

                    // Row 2: 7 8 9 ×
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(colSpacing)
                    ) {
                        listOf("7", "8", "9").forEach { d ->
                            CalcKey(
                                label = d,
                                shape = buttonShape,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                                    .testTag("key_$d"),
                                onClick = { triggerHaptic(); onDigit(d) }
                            )
                        }
                        CalcKey(
                            label = "×",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_mul"),
                            onClick = { triggerHaptic(); onOperator("×") }
                        )
                    }

                    // Row 3: 4 5 6 −
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(colSpacing)
                    ) {
                        listOf("4", "5", "6").forEach { d ->
                            CalcKey(
                                label = d,
                                shape = buttonShape,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                                    .testTag("key_$d"),
                                onClick = { triggerHaptic(); onDigit(d) }
                            )
                        }
                        CalcKey(
                            label = "−",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_sub"),
                            onClick = { triggerHaptic(); onOperator("−") }
                        )
                    }

                    // Row 4: 1 2 3 +
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(colSpacing)
                    ) {
                        listOf("1", "2", "3").forEach { d ->
                            CalcKey(
                                label = d,
                                shape = buttonShape,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(cellHeight)
                                    .testTag("key_$d"),
                                onClick = { triggerHaptic(); onDigit(d) }
                            )
                        }
                        CalcKey(
                            label = "+",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_add"),
                            onClick = { triggerHaptic(); onOperator("+") }
                        )
                    }

                    // Row 5: 0 . ⌫ =
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(colSpacing)
                    ) {
                        CalcKey(
                            label = "0",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_0"),
                            onClick = { triggerHaptic(); onDigit("0") }
                        )
                        CalcKey(
                            label = ".",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_dot"),
                            onClick = { triggerHaptic(); onDecimal() }
                        )
                        Surface(
                            onClick = { triggerHaptic(); onBackspace() },
                            shape = buttonShape,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .minimumInteractiveComponentSize()
                                .testTag("key_backspace")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                    contentDescription = stringResource(R.string.cd_backspace),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        CalcKey(
                            label = "=",
                            shape = buttonShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .height(cellHeight)
                                .testTag("key_equals"),
                            onClick = { triggerHaptic(); onEquals() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (label == "( )" || label == "AC") 20.sp else 26.sp,
                maxLines = 1
            )
        }
    }
}
