package com.example.ui.bmi

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BmiNormalColor
import com.example.ui.theme.BmiObeseColor
import com.example.ui.theme.BmiOverweightColor
import com.example.ui.theme.BmiUnderweightColor
import com.example.ui.theme.SpaceGroteskFontFamily
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BmiScreen(
    uiState: BmiUiState,
    hapticsEnabled: Boolean,
    onUnitSystemChange: (BmiUnitSystem) -> Unit,
    onWeightKgChange: (Float) -> Unit,
    onHeightCmChange: (Float) -> Unit,
    onWeightLbsChange: (Float) -> Unit,
    onHeightFeetChange: (Int) -> Unit,
    onHeightInchesChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    fun tapHaptic() {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val categoryColor by animateColorAsState(
        targetValue = when (uiState.category) {
            BmiCategory.UNDERWEIGHT -> BmiUnderweightColor
            BmiCategory.NORMAL -> BmiNormalColor
            BmiCategory.OVERWEIGHT -> BmiOverweightColor
            BmiCategory.OBESE -> BmiObeseColor
        },
        label = "bmiColor"
    )

    val categoryLabel = when (uiState.category) {
        BmiCategory.UNDERWEIGHT -> stringResource(R.string.bmi_category_underweight)
        BmiCategory.NORMAL -> stringResource(R.string.bmi_category_normal)
        BmiCategory.OVERWEIGHT -> stringResource(R.string.bmi_category_overweight)
        BmiCategory.OBESE -> stringResource(R.string.bmi_category_obese)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Metric / Imperial Toggle
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = uiState.unitSystem == BmiUnitSystem.METRIC,
                    onClick = { tapHaptic(); onUnitSystemChange(BmiUnitSystem.METRIC) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("bmi_unit_metric")
                ) {
                    Text(stringResource(R.string.bmi_metric))
                }
                SegmentedButton(
                    selected = uiState.unitSystem == BmiUnitSystem.IMPERIAL,
                    onClick = { tapHaptic(); onUnitSystemChange(BmiUnitSystem.IMPERIAL) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("bmi_unit_imperial")
                ) {
                    Text(stringResource(R.string.bmi_imperial))
                }
            }

            // BMI Arc Gauge Result Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BmiGaugeArc(
                        bmiValue = uiState.bmiValue,
                        indicatorColor = categoryColor,
                        categoryLabel = categoryLabel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.bmi_healthy_range),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = uiState.healthyWeightRangeText,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("bmi_healthy_range_text")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category Legend Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BmiLegendChip("< 18.5", BmiUnderweightColor)
                        BmiLegendChip("18.5–24.9", BmiNormalColor)
                        BmiLegendChip("25–29.9", BmiOverweightColor)
                        BmiLegendChip("≥ 30", BmiObeseColor)
                    }
                }
            }

            // Weight Input Card
            if (uiState.unitSystem == BmiUnitSystem.METRIC) {
                SliderStepperCard(
                    title = stringResource(R.string.bmi_weight_kg),
                    valueText = "${uiState.weightKg.roundToInt()} kg",
                    value = uiState.weightKg,
                    valueRange = 30f..200f,
                    onValueChange = onWeightKgChange,
                    onDecrement = {
                        tapHaptic()
                        onWeightKgChange(uiState.weightKg - 1f)
                    },
                    onIncrement = {
                        tapHaptic()
                        onWeightKgChange(uiState.weightKg + 1f)
                    },
                    testTagPrefix = "bmi_weight"
                )

                SliderStepperCard(
                    title = stringResource(R.string.bmi_height_cm),
                    valueText = "${uiState.heightCm.roundToInt()} cm",
                    value = uiState.heightCm,
                    valueRange = 120f..230f,
                    onValueChange = onHeightCmChange,
                    onDecrement = {
                        tapHaptic()
                        onHeightCmChange(uiState.heightCm - 1f)
                    },
                    onIncrement = {
                        tapHaptic()
                        onHeightCmChange(uiState.heightCm + 1f)
                    },
                    testTagPrefix = "bmi_height"
                )
            } else {
                SliderStepperCard(
                    title = stringResource(R.string.bmi_weight_lbs),
                    valueText = "${uiState.weightLbs.roundToInt()} lbs",
                    value = uiState.weightLbs,
                    valueRange = 66f..440f,
                    onValueChange = onWeightLbsChange,
                    onDecrement = {
                        tapHaptic()
                        onWeightLbsChange(uiState.weightLbs - 1f)
                    },
                    onIncrement = {
                        tapHaptic()
                        onWeightLbsChange(uiState.weightLbs + 1f)
                    },
                    testTagPrefix = "bmi_weight_lbs"
                )

                // Feet & Inches Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactStepper(
                            label = stringResource(R.string.bmi_height_ft),
                            valueText = "${uiState.heightFeet} ft",
                            onDecrement = {
                                tapHaptic()
                                onHeightFeetChange(uiState.heightFeet - 1)
                            },
                            onIncrement = {
                                tapHaptic()
                                onHeightFeetChange(uiState.heightFeet + 1)
                            },
                            modifier = Modifier.weight(1f),
                            testTagPrefix = "bmi_feet"
                        )
                        CompactStepper(
                            label = stringResource(R.string.bmi_height_in),
                            valueText = "${uiState.heightInches} in",
                            onDecrement = {
                                tapHaptic()
                                onHeightInchesChange(uiState.heightInches - 1)
                            },
                            onIncrement = {
                                tapHaptic()
                                onHeightInchesChange(uiState.heightInches + 1)
                            },
                            modifier = Modifier.weight(1f),
                            testTagPrefix = "bmi_inches"
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.bmi_note_disclaimer),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun BmiGaugeArc(
    bmiValue: Float,
    indicatorColor: Color,
    categoryLabel: String,
    modifier: Modifier = Modifier
) {
    val minBmi = 12f
    val maxBmi = 40f
    val normalized = ((bmiValue - minBmi) / (maxBmi - minBmi)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = normalized,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bmiGaugeProgress"
    )
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHigh

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val diameter = minOf(size.width * 0.78f, size.height * 1.45f) - strokeWidth
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = strokeWidth / 2f + 8.dp.toPx()
            )
            val arcSize = Size(diameter, diameter)
            val startAngle = 170f
            val totalSweep = 200f

            // Background subtle track
            drawArc(
                color = trackBg,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 4 proportional zone arcs along [12 .. 40]
            val span = maxBmi - minBmi
            val zones = listOf(
                Triple(12f, 18.5f, BmiUnderweightColor),
                Triple(18.5f, 25.0f, BmiNormalColor),
                Triple(25.0f, 30.0f, BmiOverweightColor),
                Triple(30.0f, 40.0f, BmiObeseColor)
            )
            zones.forEach { (from, to, color) ->
                val segStart = startAngle + ((from - minBmi) / span) * totalSweep
                val segSweep = ((to - from) / span) * totalSweep - 2.5f
                drawArc(
                    color = color.copy(alpha = 0.85f),
                    startAngle = segStart,
                    sweepAngle = segSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth * 0.72f, cap = StrokeCap.Round)
                )
            }

            // Indicator Thumb along arc
            val angleDeg = startAngle + animatedProgress * totalSweep
            val angleRad = angleDeg * (PI / 180.0)
            val radius = diameter / 2f
            val center = Offset(topLeft.x + radius, topLeft.y + radius)
            val thumbCenter = Offset(
                x = center.x + (radius * cos(angleRad)).toFloat(),
                y = center.y + (radius * sin(angleRad)).toFloat()
            )

            drawCircle(
                color = Color.White,
                radius = strokeWidth * 0.62f,
                center = thumbCenter
            )
            drawCircle(
                color = indicatorColor,
                radius = strokeWidth * 0.42f,
                center = thumbCenter
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 42.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.1f", bmiValue),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("bmi_score_text")
            )
            Surface(
                shape = CircleShape,
                color = indicatorColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = categoryLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = indicatorColor,
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                        .testTag("bmi_category_text")
                )
            }
        }
    }
}

@Composable
private fun BmiLegendChip(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SliderStepperCard(
    title: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = valueText,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("${testTagPrefix}_value")
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${testTagPrefix}_minus")
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Decrease $title")
                    }
                    FilledTonalIconButton(
                        onClick = onIncrement,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("${testTagPrefix}_plus")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Increase $title")
                    }
                }
            }

            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTagPrefix}_slider")
            )
        }
    }
}

@Composable
private fun CompactStepper(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valueText,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            modifier = Modifier.testTag("${testTagPrefix}_value")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_minus")
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = "Decrease $label")
            }
            FilledTonalIconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_plus")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Increase $label")
            }
        }
    }
}
