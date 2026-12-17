package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.PostCalculationResult
import com.example.domain.PostLengthCalculator
import com.example.domain.StockFitStatus
import com.example.domain.StockPostOption
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDiagramColors

@Composable
fun ResultHeroCard(
    result: PostCalculationResult,
    activeLabel: String,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val diagramColors = LocalDiagramColors.current

    val heroGradient = if (result.exceedsMaxStock) {
        Brush.linearGradient(
            listOf(colorScheme.errorContainer, colorScheme.surface)
        )
    } else {
        Brush.linearGradient(
            listOf(
                colorScheme.primaryContainer.copy(alpha = 0.85f),
                colorScheme.surface
            )
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("result_hero_card"),
        shape = MaterialTheme.shapes.large,
        color = colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (result.exceedsMaxStock) colorScheme.error else colorScheme.primary.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
                .padding(16.dp)
        ) {
            // Top eyebrow row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (result.exceedsMaxStock) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (result.exceedsMaxStock) colorScheme.error else colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (result.exceedsMaxStock) {
                            stringResource(R.string.label_custom_post_needed)
                        } else {
                            stringResource(R.string.label_recommended_post)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.exceedsMaxStock) colorScheme.error else colorScheme.onPrimaryContainer
                    )
                }

                if (activeLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = activeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Recommended Stock Post + Exact Required Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = result.recommendedStockFeet?.let { "$it FT POST" } ?: "OVER 16 FT",
                        style = MaterialTheme.typography.displayMedium,
                        color = if (result.exceedsMaxStock) colorScheme.error else colorScheme.onSurface,
                        modifier = Modifier.testTag("recommended_post_text")
                    )
                    val trimSubtext = when {
                        result.exceedsMaxStock -> "Requires custom length or breakaway splice"
                        result.trimExcessInches != null && result.trimExcessInches < 0.05 ->
                            "Exact stock fit — no cutting needed"
                        result.trimExcessInches != null ->
                            "Trim ${PostLengthCalculator.formatInches(result.trimExcessInches)} excess from ${result.recommendedStockFeet}' stock"
                        else -> ""
                    }
                    Text(
                        text = trimSubtext,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Exact Length Precision Pill
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = stringResource(R.string.label_exact_length).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = PostLengthCalculator.formatFeetInches(result.exactTotalInches),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier.testTag("exact_length_text")
                        )
                        Text(
                            text = "${PostLengthCalculator.formatInches(result.exactTotalInches)} total",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Visual Proportional Breakdown Bar (Above Surface/Road | Drop | Base)
            val total = result.exactTotalInches.coerceAtLeast(1.0)
            val isRaised = result.elevationDirection == com.example.domain.ElevationDirection.ABOVE_ROAD
            val isFlush = result.mountType == com.example.domain.MountType.FLUSH_MOUNT

            val primaryPostInches = if (isRaised) {
                result.postLengthAboveMountSurfaceInches
            } else {
                result.effectiveAboveRoadInches
            }
            val aboveWeight = (primaryPostInches / total).toFloat().coerceAtLeast(0.05f)
            val dropWeight = if (!isRaised && result.effectiveElevationOffsetInches > 0.05) {
                (result.effectiveElevationOffsetInches / total).toFloat()
            } else 0f
            val baseWeight = if (!isFlush && result.baseEmbedmentInches > 0.05) {
                (result.baseEmbedmentInches / total).toFloat().coerceAtLeast(0.04f)
            } else 0f

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(colorScheme.surfaceVariant),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(aboveWeight)
                        .height(10.dp)
                        .background(diagramColors.clearanceAccent)
                )
                if (dropWeight > 0.005f) {
                    Box(
                        modifier = Modifier
                            .weight(dropWeight)
                            .height(10.dp)
                            .background(diagramColors.dropAccent)
                    )
                }
                if (baseWeight > 0.005f) {
                    Box(
                        modifier = Modifier
                            .weight(baseWeight)
                            .height(10.dp)
                            .background(diagramColors.baseAccent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3-part formula chips: Above Road ± Surface Offset + Base = Exact Required
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BreakdownMetric(
                    label = "Above Road",
                    value = PostLengthCalculator.formatFeetInches(result.effectiveAboveRoadInches),
                    accent = diagramColors.clearanceAccent
                )
                BreakdownMetric(
                    label = if (isRaised) "Surface Rise" else "Road Drop",
                    value = if (result.effectiveElevationOffsetInches < 0.05) {
                        "0\""
                    } else if (isRaised) {
                        "-${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)}"
                    } else {
                        "+${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)}"
                    },
                    accent = diagramColors.dropAccent
                )
                BreakdownMetric(
                    label = if (isFlush) "Flush Mount" else "Into Base",
                    value = if (isFlush) "0\"" else "+${PostLengthCalculator.formatInches(result.baseEmbedmentInches)}",
                    accent = diagramColors.baseAccent
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Truck Stock Comparison Strip
            Text(
                text = stringResource(R.string.label_stock_comparison).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(result.stockOptions, key = { it.lengthFeet }) { option ->
                    StockComparisonChip(option = option)
                }
            }

            // Optional MUTCD / Custom Base Note
            AnimatedVisibility(visible = result.mutcdHint != null) {
                result.mutcdHint?.let { hint ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = MaterialTheme.shapes.small,
                        color = colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Actions: Save to Offline Log + Share Spec
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_calculation_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Filled.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.action_save))
                }

                FilledTonalButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("share_calculation_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colorScheme.surface,
                        contentColor = colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.cd_share_entry),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.action_share))
                }
            }
        }
    }
}

@Composable
private fun BreakdownMetric(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}

@Composable
private fun StockComparisonChip(option: StockPostOption) {
    val colorScheme = MaterialTheme.colorScheme
    val (bg, border, titleColor, subColor) = when (option.status) {
        StockFitStatus.RECOMMENDED -> QuadColor(
            bg = colorScheme.primary,
            border = colorScheme.primary,
            title = colorScheme.onPrimary,
            sub = colorScheme.onPrimary.copy(alpha = 0.85f)
        )
        StockFitStatus.TOO_SHORT -> QuadColor(
            bg = colorScheme.surface.copy(alpha = 0.65f),
            border = colorScheme.outlineVariant,
            title = colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            sub = colorScheme.error.copy(alpha = 0.85f)
        )
        StockFitStatus.OVERSIZED -> QuadColor(
            bg = colorScheme.surface,
            border = colorScheme.outlineVariant,
            title = colorScheme.onSurface,
            sub = colorScheme.onSurfaceVariant
        )
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier.testTag("stock_chip_${option.lengthFeet}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${option.lengthFeet}'",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = titleColor
            )
            Text(
                text = PostLengthCalculator.formatSignedDeltaInches(option.deltaInches),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = subColor
            )
        }
    }
}

private data class QuadColor(
    val bg: androidx.compose.ui.graphics.Color,
    val border: androidx.compose.ui.graphics.Color,
    val title: androidx.compose.ui.graphics.Color,
    val sub: androidx.compose.ui.graphics.Color
)
