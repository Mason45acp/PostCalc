package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ElevationDirection
import com.example.domain.HeightInputMode
import com.example.domain.MountType
import com.example.domain.PostCalculationInput
import com.example.domain.PostCalculationResult
import com.example.domain.PostLengthCalculator
import com.example.domain.SignShape
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalDiagramColors
import kotlin.math.abs
import kotlin.math.max

@Composable
fun PostElevationDiagramCard(
    input: PostCalculationInput,
    result: PostCalculationResult,
    modifier: Modifier = Modifier
) {
    val diagramColors = LocalDiagramColors.current
    val textMeasurer = rememberTextMeasurer()
    val diagramCd = stringResource(R.string.cd_diagram)

    val isRaised = result.elevationDirection == ElevationDirection.ABOVE_ROAD &&
        result.effectiveElevationOffsetInches > 0.2
    val isFlushMount = result.mountType == MountType.FLUSH_MOUNT

    val animMounting by animateFloatAsState(
        targetValue = result.effectiveMountingHeightInches.toFloat().coerceAtLeast(0f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mounting_anim"
    )
    val animSign by animateFloatAsState(
        targetValue = if (input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN) {
            result.effectiveSignAssemblyInches.toFloat().coerceAtLeast(0f)
        } else {
            result.effectiveSignAssemblyInches.toFloat().coerceAtLeast(18f)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sign_anim"
    )
    // Signed offset: positive = drop below road, negative = rise above road
    val animSignedOffset by animateFloatAsState(
        targetValue = result.effectiveRoadDropInches.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "offset_anim"
    )
    val animBase by animateFloatAsState(
        targetValue = result.baseEmbedmentInches.toFloat().coerceAtLeast(0f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "base_anim"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("elevation_diagram_card"),
        shape = MaterialTheme.shapes.large,
        color = diagramColors.canvasBackground,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ELEVATION CROSS-SECTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = diagramColors.clearanceAccent, label = "Post")
                    LegendDot(
                        color = diagramColors.dropAccent,
                        label = if (isRaised) "Rise" else "Drop"
                    )
                    LegendDot(
                        color = diagramColors.baseAccent,
                        label = if (isFlushMount) "Flush" else "Base"
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .semantics { contentDescription = diagramCd }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle drafting grid
                    val gridStep = 22.dp.toPx()
                    var gx = gridStep
                    while (gx < w) {
                        drawLine(
                            color = diagramColors.gridLine,
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = 1f
                        )
                        gx += gridStep
                    }
                    var gy = gridStep
                    while (gy < h) {
                        drawLine(
                            color = diagramColors.gridLine,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f
                        )
                        gy += gridStep
                    }

                    val topMargin = 20.dp.toPx()
                    val bottomMargin = 24.dp.toPx()
                    val usableH = (h - topMargin - bottomMargin).coerceAtLeast(100f)

                    val signWeight = if (animSign > 0.5f) max(animSign, 24f) else 0f
                    val mountWeight = if (input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN) {
                        max(animMounting, 28f)
                    } else {
                        max(result.effectiveAboveRoadInches.toFloat() - signWeight, 28f)
                    }

                    val baseWeight = if (animBase > 0.2f) max(animBase * 2.0f, 22f) else 0f
                    val dropBelowWeight = if (animSignedOffset > 0.2f) max(animSignedOffset * 1.15f, 18f) else 0f
                    val riseAboveWeight = if (animSignedOffset < -0.2f) {
                        // Clamp visual rise so sign panel stays cleanly above ground visually
                        max(abs(animSignedOffset) * 1.1f, 18f).coerceAtMost(mountWeight * 0.72f)
                    } else 0f

                    // Vertical span from post top down to deepest point (either road slab or base bottom)
                    val belowRoadVisual = max(dropBelowWeight + baseWeight, 20f)
                    val totalWeight = (signWeight + mountWeight + belowRoadVisual).coerceAtLeast(60f)
                    val pxPerUnit = usableH / totalWeight

                    val signPx = signWeight * pxPerUnit
                    val mountPx = mountWeight * pxPerUnit
                    val basePx = baseWeight * pxPerUnit

                    val postTopY = topMargin
                    val signBottomY = postTopY + signPx
                    val roadY = signBottomY + mountPx
                    val groundAtPostY = when {
                        animSignedOffset > 0.2f -> roadY + dropBelowWeight * pxPerUnit
                        animSignedOffset < -0.2f -> (roadY - riseAboveWeight * pxPerUnit).coerceAtLeast(signBottomY + 12.dp.toPx())
                        else -> roadY
                    }
                    val postBottomY = if (isFlushMount) groundAtPostY else groundAtPostY + basePx

                    val roadEdgeX = w * 0.27f
                    val postX = w * 0.48f
                    val dimLineX = w * 0.66f
                    val postWidth = 10.dp.toPx()

                    // 1. Sloping Earth / Raised Bank or Dropped Shoulder polygon
                    val soilPath = Path().apply {
                        moveTo(0f, roadY + 14.dp.toPx())
                        lineTo(roadEdgeX, roadY + 2.dp.toPx())
                        lineTo(postX - 18.dp.toPx(), groundAtPostY)
                        lineTo(w, groundAtPostY)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = soilPath, color = diagramColors.soilTop)

                    // Deep earth band below lower of roadY or groundAtPostY
                    val deepSoilY = max(groundAtPostY, roadY) + 14.dp.toPx()
                    if (deepSoilY < h) {
                        drawRect(
                            color = diagramColors.soilDeep,
                            topLeft = Offset(0f, deepSoilY),
                            size = Size(w, (h - deepSoilY).coerceAtLeast(0f))
                        )
                    }

                    // Ground surface line along slope & flat mount pad
                    val groundEdgePath = Path().apply {
                        moveTo(roadEdgeX, roadY + 2.dp.toPx())
                        lineTo(postX - 18.dp.toPx(), groundAtPostY)
                        lineTo(w, groundAtPostY)
                    }
                    drawPath(
                        path = groundEdgePath,
                        color = diagramColors.soilEdgeStroke,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 2. Road Pavement Slab on the Left
                    val roadThickness = 15.dp.toPx()
                    drawRoundRect(
                        color = diagramColors.roadAsphalt,
                        topLeft = Offset(-6.dp.toPx(), roadY),
                        size = Size(roadEdgeX + 6.dp.toPx(), roadThickness),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawLine(
                        color = diagramColors.roadStripe,
                        start = Offset(8.dp.toPx(), roadY + roadThickness * 0.45f),
                        end = Offset(roadEdgeX - 16.dp.toPx(), roadY + roadThickness * 0.45f),
                        strokeWidth = 2.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    )

                    // 3. Dashed Road Elevation Datum Line (0" reference)
                    drawLine(
                        color = diagramColors.roadDatumLine,
                        start = Offset(roadEdgeX, roadY),
                        end = Offset(dimLineX + 6.dp.toPx(), roadY),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                    drawPillLabel(
                        textMeasurer = textMeasurer,
                        text = "ROAD 0\"",
                        centerLeft = Offset(6.dp.toPx(), roadY - 12.dp.toPx()),
                        bgColor = diagramColors.labelChipBg,
                        borderColor = diagramColors.roadDatumLine.copy(alpha = 0.45f),
                        textColor = diagramColors.labelTextSecondary
                    )

                    // 4. Mount Hardware: Anchor Base Sleeve (8") OR Flush Surface Plate (0")
                    if (!isFlushMount && basePx > 4f) {
                        val sleeveW = 24.dp.toPx()
                        val sleeveLeft = postX - sleeveW / 2f
                        drawRoundRect(
                            color = diagramColors.baseSleeveFill,
                            topLeft = Offset(sleeveLeft, groundAtPostY),
                            size = Size(sleeveW, basePx),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        val hatchStep = 7.dp.toPx()
                        var hy = groundAtPostY + 5.dp.toPx()
                        while (hy < postBottomY - 2.dp.toPx()) {
                            drawLine(
                                color = diagramColors.baseSleeveStroke.copy(alpha = 0.45f),
                                start = Offset(sleeveLeft + 2f, hy),
                                end = Offset(sleeveLeft + sleeveW - 2f, (hy - 5.dp.toPx()).coerceAtLeast(groundAtPostY)),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            hy += hatchStep
                        }
                        drawRoundRect(
                            color = diagramColors.baseSleeveStroke,
                            topLeft = Offset(sleeveLeft, groundAtPostY),
                            size = Size(sleeveW, basePx),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                        drawLine(
                            color = diagramColors.baseSleeveStroke,
                            start = Offset(sleeveLeft - 5.dp.toPx(), groundAtPostY),
                            end = Offset(sleeveLeft + sleeveW + 5.dp.toPx(), groundAtPostY),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    } else if (isFlushMount) {
                        // Crisp surface-mounted flush base plate sitting level on the ground surface
                        val plateW = 32.dp.toPx()
                        val plateH = 5.dp.toPx()
                        drawRoundRect(
                            color = diagramColors.baseSleeveFill,
                            topLeft = Offset(postX - plateW / 2f, groundAtPostY - plateH),
                            size = Size(plateW, plateH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                        drawRoundRect(
                            color = diagramColors.baseSleeveStroke,
                            topLeft = Offset(postX - plateW / 2f, groundAtPostY - plateH),
                            size = Size(plateW, plateH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        // Anchor bolt heads on left and right of flush plate
                        drawCircle(
                            color = diagramColors.baseSleeveStroke,
                            radius = 2.dp.toPx(),
                            center = Offset(postX - plateW * 0.34f, groundAtPostY - plateH - 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = diagramColors.baseSleeveStroke,
                            radius = 2.dp.toPx(),
                            center = Offset(postX + plateW * 0.34f, groundAtPostY - plateH - 1.5.dp.toPx())
                        )
                    }

                    // 5. Galvanized Perforated Steel Post (postTopY down to postBottomY)
                    val postLeft = postX - postWidth / 2f
                    val postHeight = (postBottomY - postTopY).coerceAtLeast(4f)
                    drawRect(
                        color = diagramColors.postSteel,
                        topLeft = Offset(postLeft, postTopY),
                        size = Size(postWidth, postHeight)
                    )
                    drawRect(
                        color = diagramColors.postEdge,
                        topLeft = Offset(postLeft, postTopY),
                        size = Size(postWidth, postHeight),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    val holeStep = 9.dp.toPx()
                    var holeY = postTopY + 6.dp.toPx()
                    while (holeY < postBottomY - 4.dp.toPx()) {
                        drawCircle(
                            color = diagramColors.postHole,
                            radius = 1.5.dp.toPx(),
                            center = Offset(postX, holeY)
                        )
                        holeY += holeStep
                    }

                    // 6. Road Sign Panel on top of post
                    if (signPx > 8f) {
                        val plaqueRatio = if (input.plaqueHeightInches > 0.0 && result.effectiveSignAssemblyInches > 0.0) {
                            (input.plaqueHeightInches / result.effectiveSignAssemblyInches).toFloat().coerceIn(0.15f, 0.4f)
                        } else 0f
                        val mainSignH = signPx * (1f - plaqueRatio)
                        val mainSignCenterY = postTopY + mainSignH / 2f

                        drawSignSilhouette(
                            shape = input.signShape,
                            center = Offset(postX, mainSignCenterY),
                            heightPx = mainSignH.coerceIn(24.dp.toPx(), 64.dp.toPx()),
                            colors = diagramColors
                        )

                        if (plaqueRatio > 0f) {
                            val plaqueH = (signPx * plaqueRatio).coerceAtLeast(10.dp.toPx())
                            val plaqueW = 36.dp.toPx()
                            val plaqueTop = postTopY + mainSignH + 2.dp.toPx()
                            drawRoundRect(
                                color = if (input.signShape == SignShape.OCTAGON_STOP) {
                                    diagramColors.signStopRed
                                } else {
                                    diagramColors.signWarningAmber
                                },
                                topLeft = Offset(postX - plaqueW / 2f, plaqueTop),
                                size = Size(plaqueW, (plaqueH - 2.dp.toPx()).coerceAtLeast(8.dp.toPx())),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(postX - plaqueW / 2f + 1.5.dp.toPx(), plaqueTop + 1.5.dp.toPx()),
                                size = Size(
                                    plaqueW - 3.dp.toPx(),
                                    (plaqueH - 5.dp.toPx()).coerceAtLeast(4.dp.toPx())
                                ),
                                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }

                    // 7. Right-Side Architectural Dimension Lines & Labels
                    val labelX = dimLineX + 8.dp.toPx()

                    if (input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN) {
                        if (result.effectiveSignAssemblyInches > 0.0) {
                            drawDimensionSpan(
                                x = dimLineX,
                                yStart = postTopY,
                                yEnd = signBottomY,
                                color = diagramColors.labelTextSecondary
                            )
                            drawPillLabel(
                                textMeasurer = textMeasurer,
                                text = "Sign ${PostLengthCalculator.formatInches(result.effectiveSignAssemblyInches)}",
                                centerLeft = Offset(labelX, (postTopY + signBottomY) / 2f),
                                bgColor = diagramColors.labelChipBg,
                                borderColor = diagramColors.labelTextSecondary.copy(alpha = 0.4f),
                                textColor = diagramColors.labelTextPrimary
                            )
                        }

                        // Clearance span from sign bottom down to ground (when raised) or road (when dropped)
                        val clearBottomY = if (isRaised) groundAtPostY else roadY
                        drawDimensionSpan(
                            x = dimLineX,
                            yStart = signBottomY,
                            yEnd = clearBottomY,
                            color = diagramColors.clearanceAccent
                        )
                        val clearLabel = if (isRaised) {
                            "Surf ${PostLengthCalculator.formatFeetInches(result.clearanceAboveMountSurfaceInches)}"
                        } else {
                            "Clear ${PostLengthCalculator.formatFeetInches(result.effectiveMountingHeightInches)}"
                        }
                        drawPillLabel(
                            textMeasurer = textMeasurer,
                            text = clearLabel,
                            centerLeft = Offset(labelX, (signBottomY + clearBottomY) / 2f),
                            bgColor = diagramColors.labelChipBg,
                            borderColor = diagramColors.clearanceAccent.copy(alpha = 0.65f),
                            textColor = diagramColors.clearanceAccent
                        )
                    } else {
                        val aboveBottomY = if (isRaised) groundAtPostY else roadY
                        drawDimensionSpan(
                            x = dimLineX,
                            yStart = postTopY,
                            yEnd = aboveBottomY,
                            color = diagramColors.clearanceAccent
                        )
                        val aboveText = if (isRaised) {
                            "Post ${PostLengthCalculator.formatFeetInches(result.postLengthAboveMountSurfaceInches)}"
                        } else {
                            "Above ${PostLengthCalculator.formatFeetInches(result.effectiveAboveRoadInches)}"
                        }
                        drawPillLabel(
                            textMeasurer = textMeasurer,
                            text = aboveText,
                            centerLeft = Offset(labelX, (postTopY + aboveBottomY) / 2f),
                            bgColor = diagramColors.labelChipBg,
                            borderColor = diagramColors.clearanceAccent.copy(alpha = 0.65f),
                            textColor = diagramColors.clearanceAccent
                        )
                    }

                    // Elevation Offset (Drop below road OR Rise above road)
                    when {
                        animSignedOffset > 0.2f -> {
                            drawDimensionSpan(
                                x = dimLineX,
                                yStart = roadY,
                                yEnd = groundAtPostY,
                                color = diagramColors.dropAccent
                            )
                            drawPillLabel(
                                textMeasurer = textMeasurer,
                                text = "Drop ${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)}",
                                centerLeft = Offset(labelX, (roadY + groundAtPostY) / 2f),
                                bgColor = diagramColors.labelChipBg,
                                borderColor = diagramColors.dropAccent.copy(alpha = 0.7f),
                                textColor = diagramColors.dropAccent
                            )
                        }
                        animSignedOffset < -0.2f -> {
                            drawDimensionSpan(
                                x = dimLineX,
                                yStart = groundAtPostY,
                                yEnd = roadY,
                                color = diagramColors.dropAccent
                            )
                            drawPillLabel(
                                textMeasurer = textMeasurer,
                                text = "Rise ${PostLengthCalculator.formatInches(result.effectiveElevationOffsetInches)}",
                                centerLeft = Offset(labelX, (groundAtPostY + roadY) / 2f),
                                bgColor = diagramColors.labelChipBg,
                                borderColor = diagramColors.dropAccent.copy(alpha = 0.7f),
                                textColor = diagramColors.dropAccent
                            )
                        }
                        else -> {
                            drawPillLabel(
                                textMeasurer = textMeasurer,
                                text = "Level 0\"",
                                centerLeft = Offset(labelX, roadY - 2.dp.toPx()),
                                bgColor = diagramColors.labelChipBg,
                                borderColor = diagramColors.dropAccent.copy(alpha = 0.5f),
                                textColor = diagramColors.dropAccent
                            )
                        }
                    }

                    // Mount / Base indicator
                    if (!isFlushMount && basePx > 4f) {
                        val baseDimX = if (isRaised) dimLineX - 12.dp.toPx() else dimLineX
                        drawDimensionSpan(
                            x = baseDimX,
                            yStart = groundAtPostY,
                            yEnd = postBottomY,
                            color = diagramColors.baseAccent
                        )
                        val baseLabelY = if (isRaised) {
                            max(postBottomY + 10.dp.toPx(), roadY + 14.dp.toPx())
                        } else {
                            (groundAtPostY + postBottomY) / 2f
                        }
                        drawPillLabel(
                            textMeasurer = textMeasurer,
                            text = "Base ${PostLengthCalculator.formatInches(result.baseEmbedmentInches)}",
                            centerLeft = Offset(labelX, baseLabelY),
                            bgColor = diagramColors.labelChipBg,
                            borderColor = diagramColors.baseAccent.copy(alpha = 0.75f),
                            textColor = diagramColors.baseAccent
                        )
                    } else if (isFlushMount) {
                        val flushLabelY = if (isRaised) {
                            roadY + 14.dp.toPx()
                        } else {
                            groundAtPostY + 14.dp.toPx()
                        }
                        drawPillLabel(
                            textMeasurer = textMeasurer,
                            text = "Flush 0\"",
                            centerLeft = Offset(labelX, flushLabelY),
                            bgColor = diagramColors.labelChipBg,
                            borderColor = diagramColors.baseAccent.copy(alpha = 0.75f),
                            textColor = diagramColors.baseAccent
                        )
                    }

                    // 8. Left-Side Total Exact Length Bracket (postTopY to postBottomY)
                    val totalBracketX = w * 0.14f
                    drawLine(
                        color = diagramColors.clearanceAccent.copy(alpha = 0.5f),
                        start = Offset(totalBracketX, postTopY),
                        end = Offset(postX - postWidth, postTopY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                    drawLine(
                        color = diagramColors.baseAccent.copy(alpha = 0.5f),
                        start = Offset(totalBracketX, postBottomY),
                        end = Offset(postX - 14.dp.toPx(), postBottomY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                    drawDimensionSpan(
                        x = totalBracketX,
                        yStart = postTopY,
                        yEnd = postBottomY,
                        color = diagramColors.labelTextPrimary.copy(alpha = 0.75f)
                    )
                    drawPillLabel(
                        textMeasurer = textMeasurer,
                        text = PostLengthCalculator.formatFeetInches(result.exactTotalInches),
                        centerLeft = Offset(6.dp.toPx(), postTopY + (roadY - postTopY) * 0.30f),
                        bgColor = diagramColors.labelChipBg,
                        borderColor = diagramColors.labelTextPrimary.copy(alpha = 0.5f),
                        textColor = diagramColors.labelTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun DrawScope.drawDimensionSpan(
    x: Float,
    yStart: Float,
    yEnd: Float,
    color: Color
) {
    val tick = 4.dp.toPx()
    val strokeW = 1.6.dp.toPx()
    drawLine(
        color = color,
        start = Offset(x, yStart + 2f),
        end = Offset(x, yEnd - 2f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(x - tick, yStart + 2f),
        end = Offset(x + tick, yStart + 2f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(x - tick, yEnd - 2f),
        end = Offset(x + tick, yEnd - 2f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawPillLabel(
    textMeasurer: TextMeasurer,
    text: String,
    centerLeft: Offset,
    bgColor: Color,
    borderColor: Color,
    textColor: Color
) {
    val style = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        color = textColor
    )
    val measured = textMeasurer.measure(text = text, style = style)
    val padH = 5.dp.toPx()
    val padV = 2.5.dp.toPx()
    val pillW = measured.size.width + padH * 2
    val pillH = measured.size.height + padV * 2

    val clampedX = centerLeft.x.coerceIn(2f, (size.width - pillW - 2f).coerceAtLeast(2f))
    val clampedY = (centerLeft.y - pillH / 2f).coerceIn(2f, (size.height - pillH - 2f).coerceAtLeast(2f))

    drawRoundRect(
        color = bgColor,
        topLeft = Offset(clampedX, clampedY),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(clampedX, clampedY),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(clampedX + padH, clampedY + padV)
    )
}

private fun DrawScope.drawSignSilhouette(
    shape: SignShape,
    center: Offset,
    heightPx: Float,
    colors: com.example.ui.theme.DiagramColors
) {
    val r = heightPx / 2f
    when (shape) {
        SignShape.OCTAGON_STOP -> {
            val cut = r * 0.42f
            val path = Path().apply {
                moveTo(center.x - cut, center.y - r)
                lineTo(center.x + cut, center.y - r)
                lineTo(center.x + r, center.y - cut)
                lineTo(center.x + r, center.y + cut)
                lineTo(center.x + cut, center.y + r)
                lineTo(center.x - cut, center.y + r)
                lineTo(center.x - r, center.y + cut)
                lineTo(center.x - r, center.y - cut)
                close()
            }
            drawPath(path, color = colors.signStopRed)
            drawPath(path, color = Color.White, style = Stroke(width = 2.dp.toPx()))
        }

        SignShape.DIAMOND_WARNING -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r, center.y)
                close()
            }
            drawPath(path, color = colors.signWarningAmber)
            drawPath(path, color = colors.signBorderDark, style = Stroke(width = 2.dp.toPx()))
        }

        SignShape.RECTANGLE_REGULATORY -> {
            val w = heightPx * 0.78f
            val topLeft = Offset(center.x - w / 2f, center.y - r)
            drawRoundRect(
                color = colors.signRegulatoryBg,
                topLeft = topLeft,
                size = Size(w, heightPx),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = colors.signBorderDark,
                topLeft = topLeft,
                size = Size(w, heightPx),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            drawLine(
                color = colors.signBorderDark.copy(alpha = 0.65f),
                start = Offset(center.x - w * 0.28f, center.y - r * 0.35f),
                end = Offset(center.x + w * 0.28f, center.y - r * 0.35f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = colors.signBorderDark,
                start = Offset(center.x - w * 0.22f, center.y + r * 0.2f),
                end = Offset(center.x + w * 0.22f, center.y + r * 0.2f),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        SignShape.PENTAGON_SCHOOL -> {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r * 0.92f, center.y - r * 0.15f)
                lineTo(center.x + r * 0.72f, center.y + r)
                lineTo(center.x - r * 0.72f, center.y + r)
                lineTo(center.x - r * 0.92f, center.y - r * 0.15f)
                close()
            }
            drawPath(path, color = colors.signSchoolYellowGreen)
            drawPath(path, color = colors.signBorderDark, style = Stroke(width = 2.dp.toPx()))
        }

        SignShape.GUIDE_STREET -> {
            val w = heightPx * 1.35f
            val h = heightPx * 0.68f
            val topLeft = Offset(center.x - w / 2f, center.y - h / 2f)
            drawRoundRect(
                color = colors.signGuideGreen,
                topLeft = topLeft,
                size = Size(w, h),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = Color.White,
                topLeft = topLeft,
                size = Size(w, h),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }
    }
}
