package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Foundation
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DropInputMode
import com.example.domain.HeightInputMode
import com.example.domain.PostCalculationInput
import com.example.domain.PostCalculationResult
import com.example.domain.PostLengthCalculator
import com.example.domain.SignShape
import com.example.domain.UnitInputStyle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDiagramColors
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SignHeightInputCard(
    input: PostCalculationInput,
    result: PostCalculationResult,
    unitStyle: UnitInputStyle,
    showAdvanced: Boolean,
    onHeightModeChange: (HeightInputMode) -> Unit,
    onMountingHeightChange: (Double) -> Unit,
    onTotalHeightChange: (Double) -> Unit,
    onSignHeightChange: (Double) -> Unit,
    onPlaqueHeightChange: (Double) -> Unit,
    onTopRecessChange: (Double) -> Unit,
    onSignShapeChange: (SignShape) -> Unit,
    onToggleAdvanced: () -> Unit,
    modifier: Modifier = Modifier
) {
    val diagramColors = LocalDiagramColors.current
    val colorScheme = MaterialTheme.colorScheme

    InputSectionCard(
        title = stringResource(R.string.section_height_title),
        badgeText = PostLengthCalculator.formatFeetInches(result.effectiveAboveRoadInches),
        icon = Icons.Filled.Height,
        accentColor = diagramColors.clearanceAccent,
        modifier = modifier.testTag("sign_height_card")
    ) {
        // Height Mode Switch
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN,
                onClick = { onHeightModeChange(HeightInputMode.CLEARANCE_PLUS_SIGN) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("mode_clearance_sign_button")
            ) {
                Text(
                    text = stringResource(R.string.mode_clearance_plus_sign),
                    maxLines = 1
                )
            }
            SegmentedButton(
                selected = input.heightInputMode == HeightInputMode.TOTAL_ABOVE_ROAD,
                onClick = { onHeightModeChange(HeightInputMode.TOTAL_ABOVE_ROAD) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("mode_total_height_button")
            ) {
                Text(
                    text = stringResource(R.string.mode_total_above_road),
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN) {
            // Mounting Clearance Input (Road Level -> Bottom of Sign)
            Text(
                text = stringResource(R.string.label_mounting_clearance),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Quick MUTCD clearance presets
            val clearancePresets = listOf(
                48.0 to "4' Low",
                60.0 to "5' Rural",
                72.0 to "6' Std",
                84.0 to "7' Urban",
                96.0 to "8' High"
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(clearancePresets) { (inches, label) ->
                    FilterChip(
                        selected = abs(input.mountingHeightInches - inches) < 0.05,
                        onClick = { onMountingHeightChange(inches) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("clearance_preset_${inches.toInt()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LengthFieldWithStepper(
                valueInches = input.mountingHeightInches,
                unitStyle = unitStyle,
                stepInches = 1.0,
                sliderRange = 24f..120f,
                accentColor = diagramColors.clearanceAccent,
                testTagPrefix = "mounting_height",
                onValueChange = onMountingHeightChange
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(12.dp))

            // Sign Panel Height
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_sign_panel_height),
                    style = MaterialTheme.typography.titleSmall,
                    color = colorScheme.onSurface
                )
                Text(
                    text = PostLengthCalculator.formatInches(input.signHeightInches),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            val signHeightPresets = listOf(18.0, 24.0, 30.0, 36.0, 48.0)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(signHeightPresets) { h ->
                    FilterChip(
                        selected = abs(input.signHeightInches - h) < 0.05,
                        onClick = { onSignHeightChange(h) },
                        label = { Text("${h.toInt()}\"") },
                        modifier = Modifier.testTag("sign_height_preset_${h.toInt()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            InchesStepperRow(
                valueInches = input.signHeightInches,
                stepInches = 1.0,
                maxInches = 96.0,
                label = "Sign Height (in)",
                testTagPrefix = "sign_height",
                onValueChange = onSignHeightChange
            )

            // Expandable Plaque & Top Recess
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onToggleAdvanced,
                modifier = Modifier.testTag("toggle_advanced_sign_button"),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = if (showAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                val extraLabel = if (input.plaqueHeightInches > 0.0 || input.topRecessInches > 0.0) {
                    "Plaque (+${PostLengthCalculator.formatInches(input.plaqueHeightInches)}) & Inset (-${PostLengthCalculator.formatInches(input.topRecessInches)})"
                } else {
                    "Add Supplemental Plaque or Top Inset"
                }
                Text(text = extraLabel, style = MaterialTheme.typography.labelMedium)
            }

            AnimatedVisibility(visible = showAdvanced) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InchesStepperRow(
                        valueInches = input.plaqueHeightInches,
                        stepInches = 2.0,
                        maxInches = 48.0,
                        label = stringResource(R.string.label_plaque_height) + " (in)",
                        testTagPrefix = "plaque_height",
                        onValueChange = onPlaqueHeightChange
                    )
                    InchesStepperRow(
                        valueInches = input.topRecessInches,
                        stepInches = 0.5,
                        maxInches = 24.0,
                        label = stringResource(R.string.label_top_recess) + " (in below sign top)",
                        testTagPrefix = "top_recess",
                        onValueChange = onTopRecessChange
                    )
                }
            }
        } else {
            // Total Height Above Road Direct Input
            Text(
                text = stringResource(R.string.label_total_height_above_road),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            val totalPresets = listOf(
                90.0 to "7' 6\"",
                108.0 to "9' 0\"",
                114.0 to "9' 6\"",
                120.0 to "10' 0\"",
                132.0 to "11' 0\""
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(totalPresets) { (inches, label) ->
                    FilterChip(
                        selected = abs(input.totalHeightAboveRoadInches - inches) < 0.05,
                        onClick = { onTotalHeightChange(inches) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LengthFieldWithStepper(
                valueInches = input.totalHeightAboveRoadInches,
                unitStyle = unitStyle,
                stepInches = 1.0,
                sliderRange = 48f..168f,
                accentColor = diagramColors.clearanceAccent,
                testTagPrefix = "total_above_road",
                onValueChange = onTotalHeightChange
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(10.dp))

        // Sign Type / Shape Selector for Diagram
        Text(
            text = "Sign Panel Type",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SignShape.entries.forEach { shape ->
                FilterChip(
                    selected = input.signShape == shape,
                    onClick = { onSignShapeChange(shape) },
                    label = { Text(shape.displayName) },
                    modifier = Modifier.testTag("sign_shape_${shape.name.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadDropInputCard(
    input: PostCalculationInput,
    result: PostCalculationResult,
    unitStyle: UnitInputStyle,
    onElevationDirectionChange: (com.example.domain.ElevationDirection) -> Unit,
    onDropModeChange: (DropInputMode) -> Unit,
    onRoadDropChange: (Double) -> Unit,
    onLateralOffsetChange: (Double) -> Unit,
    onSlopeRatioChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val diagramColors = LocalDiagramColors.current
    val colorScheme = MaterialTheme.colorScheme
    val isRaised = input.elevationDirection == com.example.domain.ElevationDirection.ABOVE_ROAD
    val badgeText = when {
        result.effectiveElevationOffsetInches < 0.05 -> "0\" level"
        isRaised -> "+${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)} rise"
        else -> "-${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)} drop"
    }

    InputSectionCard(
        title = stringResource(R.string.section_drop_title),
        badgeText = badgeText,
        icon = Icons.Filled.Terrain,
        accentColor = diagramColors.dropAccent,
        modifier = modifier.testTag("road_drop_card")
    ) {
        // Primary Direction Toggle: Surface Below Road (Drop) vs Above Road (Rise)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !isRaised,
                onClick = { onElevationDirectionChange(com.example.domain.ElevationDirection.BELOW_ROAD) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("elev_below_road_button")
            ) {
                Text(text = stringResource(R.string.mode_below_road), maxLines = 1)
            }
            SegmentedButton(
                selected = isRaised,
                onClick = { onElevationDirectionChange(com.example.domain.ElevationDirection.ABOVE_ROAD) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("elev_above_road_button")
            ) {
                Text(text = stringResource(R.string.mode_above_road), maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isRaised) {
            Text(
                text = "Sign bottom stays referenced to Road 0\" clearance — rise reduces post length.",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Measurement Method Toggle: Direct vs Offset & Slope
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = input.dropInputMode == DropInputMode.DIRECT_DROP,
                onClick = { onDropModeChange(DropInputMode.DIRECT_DROP) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("mode_direct_drop_button")
            ) {
                Text(text = stringResource(R.string.mode_direct_drop), maxLines = 1)
            }
            SegmentedButton(
                selected = input.dropInputMode == DropInputMode.SLOPE_GRADE,
                onClick = { onDropModeChange(DropInputMode.SLOPE_GRADE) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("mode_slope_helper_button")
            ) {
                Text(text = stringResource(R.string.mode_slope_helper), maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (input.dropInputMode == DropInputMode.DIRECT_DROP) {
            Text(
                text = if (isRaised) {
                    stringResource(R.string.label_road_rise)
                } else {
                    stringResource(R.string.label_road_drop)
                },
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            val dropPresets = listOf(
                0.0 to "0\" Level",
                6.0 to "6\"",
                12.0 to "12\" (1')",
                18.0 to "18\"",
                24.0 to "24\" (2')",
                36.0 to "36\" (3')"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dropPresets) { (inches, label) ->
                    FilterChip(
                        selected = abs(input.roadDropInches - inches) < 0.05,
                        onClick = { onRoadDropChange(inches) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("drop_preset_${inches.toInt()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LengthFieldWithStepper(
                valueInches = input.roadDropInches,
                unitStyle = unitStyle,
                stepInches = 1.0,
                sliderRange = 0f..60f,
                accentColor = diagramColors.dropAccent,
                testTagPrefix = "road_drop",
                onValueChange = onRoadDropChange
            )
        } else {
            Text(
                text = stringResource(R.string.label_lateral_offset) + " (${PostLengthCalculator.formatNumberClean(input.lateralOffsetFeet)} ft)",
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            InchesStepperRow(
                valueInches = input.lateralOffsetFeet,
                stepInches = 1.0,
                maxInches = 40.0,
                label = "Offset from Pavement Edge (ft)",
                testTagPrefix = "lateral_offset",
                onValueChange = onLateralOffsetChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.label_shoulder_slope),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            val slopeRatios = listOf(
                10.0 to "10:1 (10%)",
                6.0 to "6:1 (16.7%)",
                4.0 to "4:1 (25%)",
                3.0 to "3:1 (33%)",
                2.0 to "2:1 (50%)"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(slopeRatios) { (ratio, label) ->
                    FilterChip(
                        selected = abs(input.slopeRatioHorizontal - ratio) < 0.05,
                        onClick = { onSlopeRatioChange(ratio) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("slope_ratio_${ratio.toInt()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = colorScheme.secondaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRaised) "Calculated Vertical Rise" else "Calculated Vertical Drop",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "${PostLengthCalculator.formatFeetInches(result.effectiveElevationOffsetInches)} (${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)})",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.secondary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaseEmbedmentCard(
    input: PostCalculationInput,
    result: PostCalculationResult,
    onMountTypeChange: (com.example.domain.MountType) -> Unit,
    onToggleLock: () -> Unit,
    onBaseDepthChange: (Double) -> Unit,
    onResetToEightInches: () -> Unit,
    modifier: Modifier = Modifier
) {
    val diagramColors = LocalDiagramColors.current
    val colorScheme = MaterialTheme.colorScheme
    val isFlush = input.mountType == com.example.domain.MountType.FLUSH_MOUNT
    val isRaised = result.elevationDirection == com.example.domain.ElevationDirection.ABOVE_ROAD

    InputSectionCard(
        title = stringResource(R.string.section_base_title),
        badgeText = if (isFlush) "0\" flush mount" else "${PostLengthCalculator.formatInches(result.baseEmbedmentInches)} in base",
        icon = Icons.Filled.Foundation,
        accentColor = diagramColors.baseAccent,
        modifier = modifier.testTag("base_embedment_card")
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = !isFlush,
                onClick = { onMountTypeChange(com.example.domain.MountType.ANCHOR_BASE) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("mount_anchor_base_button")
            ) {
                Text(text = stringResource(R.string.mode_anchor_base), maxLines = 1)
            }
            SegmentedButton(
                selected = isFlush,
                onClick = { onMountTypeChange(com.example.domain.MountType.FLUSH_MOUNT) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("mount_flush_button")
            ) {
                Text(text = stringResource(R.string.mode_flush_mount), maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isFlush) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, diagramColors.baseAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        text = stringResource(R.string.label_flush_mount_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.label_flush_mount_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, diagramColors.baseAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (input.baseDepthLocked) {
                                stringResource(R.string.label_base_locked)
                            } else {
                                stringResource(R.string.label_base_unlocked)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = stringResource(R.string.label_base_embedment_standard),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!input.baseDepthLocked && abs(input.baseEmbedmentInches - 8.0) > 0.05) {
                            TextButton(
                                onClick = onResetToEightInches,
                                modifier = Modifier.testTag("reset_base_8in_button")
                            ) {
                                Text(text = stringResource(R.string.action_reset_base_8in))
                            }
                        }
                        IconButton(
                            onClick = onToggleLock,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("toggle_base_lock_button")
                        ) {
                            Icon(
                                imageVector = if (input.baseDepthLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = stringResource(R.string.cd_toggle_base_lock),
                                tint = diagramColors.baseAccent
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = !input.baseDepthLocked) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    InchesStepperRow(
                        valueInches = input.baseEmbedmentInches,
                        stepInches = 1.0,
                        maxInches = 48.0,
                        label = "Custom Base Embedment (in)",
                        testTagPrefix = "base_depth",
                        onValueChange = onBaseDepthChange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live equation summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val summaryLabel = when {
                isRaised -> "Post Above Surface + Mount"
                isFlush -> "Road Edge → Flush Mount"
                else -> "Road Edge → Bottom of Base"
            }
            Text(
                text = summaryLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant
            )
            val eq = if (isFlush) {
                if (isRaised) {
                    "${PostLengthCalculator.formatFeetInches(result.postLengthAboveMountSurfaceInches)} + 0\" = ${PostLengthCalculator.formatFeetInches(result.exactTotalInches)}"
                } else {
                    "${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)} drop + 0\" = ${PostLengthCalculator.formatInches(result.belowRoadTotalInches)}"
                }
            } else if (isRaised) {
                "${PostLengthCalculator.formatFeetInches(result.postLengthAboveMountSurfaceInches)} + ${PostLengthCalculator.formatInches(result.baseEmbedmentInches)} = ${PostLengthCalculator.formatFeetInches(result.exactTotalInches)}"
            } else {
                "${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)} drop + ${PostLengthCalculator.formatInches(result.baseEmbedmentInches)} base = ${PostLengthCalculator.formatInches(result.belowRoadTotalInches)}"
            }
            Text(
                text = eq,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = diagramColors.baseAccent
            )
        }
    }
}

@Composable
private fun InputSectionCard(
    title: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = accentColor.copy(alpha = 0.14f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.padding(6.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun LengthFieldWithStepper(
    valueInches: Double,
    unitStyle: UnitInputStyle,
    stepInches: Double,
    sliderRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    testTagPrefix: String,
    onValueChange: (Double) -> Unit
) {
    if (unitStyle == UnitInputStyle.FEET_INCHES) {
        val (feet, remInches) = PostLengthCalculator.splitFeetAndInches(valueInches)
        var feetText by remember { mutableStateOf(feet.toString()) }
        var inchesText by remember { mutableStateOf(PostLengthCalculator.formatNumberClean(remInches)) }

        LaunchedEffect(valueInches) {
            val (f, i) = PostLengthCalculator.splitFeetAndInches(valueInches)
            val parsedF = feetText.toIntOrNull()
            val parsedI = inchesText.toDoubleOrNull()
            val currentCombined = (parsedF ?: 0) * 12.0 + (parsedI ?: 0.0)
            if (abs(currentCombined - valueInches) > 0.05) {
                feetText = f.toString()
                inchesText = PostLengthCalculator.formatNumberClean(i)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = { onValueChange((valueInches - stepInches).coerceAtLeast(0.0)) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_minus_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = stringResource(R.string.cd_decrease_value)
                )
            }

            OutlinedTextField(
                value = feetText,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() }.take(2)
                    feetText = filtered
                    val fVal = filtered.toIntOrNull() ?: 0
                    val iVal = inchesText.toDoubleOrNull() ?: 0.0
                    onValueChange((fVal * 12.0 + iVal).coerceAtLeast(0.0))
                },
                label = { Text("Feet") },
                suffix = { Text("ft") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_feet_input")
            )

            OutlinedTextField(
                value = inchesText,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == '.' }.take(4)
                    inchesText = filtered
                    val fVal = feetText.toIntOrNull() ?: 0
                    val iVal = filtered.toDoubleOrNull() ?: 0.0
                    onValueChange((fVal * 12.0 + iVal).coerceAtLeast(0.0))
                },
                label = { Text("Inches") },
                suffix = { Text("in") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_inches_input")
            )

            FilledTonalIconButton(
                onClick = { onValueChange(valueInches + stepInches) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_plus_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_increase_value)
                )
            }
        }
    } else {
        InchesStepperRow(
            valueInches = valueInches,
            stepInches = stepInches,
            maxInches = 240.0,
            label = "Total Inches",
            testTagPrefix = testTagPrefix,
            onValueChange = onValueChange
        )
    }

    Spacer(modifier = Modifier.height(4.dp))
    Slider(
        value = valueInches.toFloat().coerceIn(sliderRange.start, sliderRange.endInclusive),
        onValueChange = { onValueChange(kotlin.math.round(it).toDouble()) },
        valueRange = sliderRange,
        colors = SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_slider")
    )
}

@Composable
private fun InchesStepperRow(
    valueInches: Double,
    stepInches: Double,
    maxInches: Double,
    label: String,
    testTagPrefix: String,
    onValueChange: (Double) -> Unit
) {
    var text by remember { mutableStateOf(PostLengthCalculator.formatNumberClean(valueInches)) }

    LaunchedEffect(valueInches) {
        val parsed = text.toDoubleOrNull()
        if (parsed == null || abs(parsed - valueInches) > 0.05) {
            text = PostLengthCalculator.formatNumberClean(valueInches)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilledTonalIconButton(
            onClick = { onValueChange((valueInches - stepInches).coerceAtLeast(0.0)) },
            modifier = Modifier
                .size(48.dp)
                .testTag("${testTagPrefix}_minus_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = stringResource(R.string.cd_decrease_value)
            )
        }

        OutlinedTextField(
            value = text,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() || it == '.' }.take(5)
                text = filtered
                filtered.toDoubleOrNull()?.let { parsed ->
                    onValueChange(parsed.coerceIn(0.0, maxInches))
                }
            },
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
            modifier = Modifier
                .weight(1f)
                .testTag("${testTagPrefix}_input")
        )

        FilledTonalIconButton(
            onClick = { onValueChange((valueInches + stepInches).coerceAtMost(maxInches)) },
            modifier = Modifier
                .size(48.dp)
                .testTag("${testTagPrefix}_plus_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_increase_value)
            )
        }
    }
}
