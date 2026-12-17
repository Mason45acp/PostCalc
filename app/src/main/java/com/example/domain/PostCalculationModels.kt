package com.example.domain

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

enum class HeightInputMode {
    CLEARANCE_PLUS_SIGN,
    TOTAL_ABOVE_ROAD
}

enum class DropInputMode {
    DIRECT_DROP,
    SLOPE_GRADE
}

enum class ElevationDirection(val label: String) {
    BELOW_ROAD("Below Road (Drop)"),
    ABOVE_ROAD("Above Road (Rise)")
}

enum class MountType(val label: String) {
    ANCHOR_BASE("Anchor Base (8\")"),
    FLUSH_MOUNT("Flush Mount (0\")")
}

enum class SignShape(val displayName: String) {
    OCTAGON_STOP("Stop"),
    DIAMOND_WARNING("Warning"),
    RECTANGLE_REGULATORY("Regulatory"),
    PENTAGON_SCHOOL("School"),
    GUIDE_STREET("Guide")
}

enum class UnitInputStyle(val label: String) {
    FEET_INCHES("Feet & Inches"),
    INCHES_ONLY("Total Inches")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Daylight"),
    DARK("Night Crew")
}

enum class StockFitStatus {
    TOO_SHORT,
    RECOMMENDED,
    OVERSIZED
}

data class StockPostOption(
    val lengthFeet: Int,
    val lengthInches: Double,
    val status: StockFitStatus,
    val deltaInches: Double // Positive = excess/trim, Negative = shortfall
)

data class PostCalculationInput(
    val heightInputMode: HeightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
    val mountingHeightInches: Double = 84.0, // 7 ft urban standard
    val totalHeightAboveRoadInches: Double = 114.0, // Used in TOTAL_ABOVE_ROAD mode
    val signHeightInches: Double = 30.0, // Standard 30" Stop/Warning
    val plaqueHeightInches: Double = 0.0, // Optional supplemental plaque
    val topRecessInches: Double = 0.0, // Optional recess below sign top
    val elevationDirection: ElevationDirection = ElevationDirection.BELOW_ROAD,
    val dropInputMode: DropInputMode = DropInputMode.DIRECT_DROP,
    val roadDropInches: Double = 12.0, // Magnitude of vertical offset from road edge (drop or rise)
    val lateralOffsetFeet: Double = 6.0, // Offset from pavement edge for slope mode
    val slopeRatioHorizontal: Double = 6.0, // e.g. 6.0 means 6:1 slope
    val mountType: MountType = MountType.ANCHOR_BASE,
    val baseEmbedmentInches: Double = STANDARD_BASE_EMBEDMENT_INCHES,
    val baseDepthLocked: Boolean = true,
    val signShape: SignShape = SignShape.DIAMOND_WARNING,
    val includeOddStockLengths: Boolean = false
) {
    companion object {
        const val STANDARD_BASE_EMBEDMENT_INCHES = 8.0
        val STANDARD_STOCK_FEET = listOf(9, 10, 11, 12, 14, 16)
        val ALL_STOCK_FEET = listOf(7, 8, 9, 10, 11, 12, 13, 14, 15, 16)
    }
}

data class PostCalculationResult(
    val effectiveMountingHeightInches: Double,
    val effectiveSignAssemblyInches: Double,
    val effectiveAboveRoadInches: Double,
    val elevationDirection: ElevationDirection,
    val effectiveElevationOffsetInches: Double, // Magnitude >= 0 (drop if BELOW_ROAD, rise if ABOVE_ROAD)
    val effectiveRoadDropInches: Double, // Signed: + for drop below road, - for rise above road
    val postLengthAboveMountSurfaceInches: Double, // Exposed post from mount surface up to post top
    val clearanceAboveMountSurfaceInches: Double, // Bottom of sign clearance above the mount surface
    val mountType: MountType,
    val baseEmbedmentInches: Double, // 0.0 if FLUSH_MOUNT, else anchor embedment depth
    val belowRoadTotalInches: Double, // Net post depth below road level (can be negative on high raised berm)
    val exactTotalInches: Double,
    val exactTotalFeet: Double,
    val recommendedStockFeet: Int?,
    val trimExcessInches: Double?,
    val stockOptions: List<StockPostOption>,
    val exceedsMaxStock: Boolean,
    val mutcdHint: String?
)

data class FieldPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val code: String,
    val signShape: SignShape,
    val mountingHeightInches: Double,
    val signHeightInches: Double,
    val plaqueHeightInches: Double = 0.0,
    val defaultDropInches: Double = 12.0,
    val elevationDirection: ElevationDirection = ElevationDirection.BELOW_ROAD,
    val mountType: MountType = MountType.ANCHOR_BASE
)

object FieldPresets {
    val mutcdDefaults: List<FieldPreset> = listOf(
        FieldPreset(
            id = "urban_stop",
            title = "Urban STOP Sign",
            subtitle = "7' 0\" clearance + 30\" octagon panel",
            code = "R1-1 • 30\"",
            signShape = SignShape.OCTAGON_STOP,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,
            defaultDropInches = 6.0
        ),
        FieldPreset(
            id = "rural_warning",
            title = "Rural Curve / Warning",
            subtitle = "5' 0\" clearance + 30\" diamond panel",
            code = "W1-1 • 30\"",
            signShape = SignShape.DIAMOND_WARNING,
            mountingHeightInches = 60.0,
            signHeightInches = 30.0,
            defaultDropInches = 18.0
        ),
        FieldPreset(
            id = "stop_all_way",
            title = "STOP + ALL WAY Plaque",
            subtitle = "7' 0\" clearance + 30\" sign + 6\" plaque",
            code = "R1-1 + R1-3P",
            signShape = SignShape.OCTAGON_STOP,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,
            plaqueHeightInches = 6.0,
            defaultDropInches = 8.0
        ),
        FieldPreset(
            id = "speed_limit",
            title = "Speed Limit Regulatory",
            subtitle = "7' 0\" clearance + 30\" vertical rectangle",
            code = "R2-1 • 24\"×30\"",
            signShape = SignShape.RECTANGLE_REGULATORY,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,
            defaultDropInches = 12.0
        ),
        FieldPreset(
            id = "raised_curb_flush",
            title = "Raised Median Flush Mount",
            subtitle = "7' 0\" road clearance on 8\" raised curb, flush base plate",
            code = "Flush • +8\"",
            signShape = SignShape.RECTANGLE_REGULATORY,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,
            defaultDropInches = 8.0,
            elevationDirection = ElevationDirection.ABOVE_ROAD,
            mountType = MountType.FLUSH_MOUNT
        ),
        FieldPreset(
            id = "school_zone",
            title = "School Crossing Pentagon",
            subtitle = "7' 0\" clearance + 36\" pentagon + 12\" plaque",
            code = "S1-1 • 36\"",
            signShape = SignShape.PENTAGON_SCHOOL,
            mountingHeightInches = 84.0,
            signHeightInches = 36.0,
            plaqueHeightInches = 12.0,
            defaultDropInches = 10.0
        ),
        FieldPreset(
            id = "rural_stop_36",
            title = "Highway Multi-Lane STOP",
            subtitle = "5' 0\" rural clearance + 36\" octagon on ditch slope",
            code = "R1-1 • 36\"",
            signShape = SignShape.OCTAGON_STOP,
            mountingHeightInches = 60.0,
            signHeightInches = 36.0,
            defaultDropInches = 24.0
        )
    )
}

object PostLengthCalculator {

    private const val EPSILON = 1e-6

    fun calculate(input: PostCalculationInput): PostCalculationResult {
        val effectiveBaseDepth = when (input.mountType) {
            MountType.ANCHOR_BASE -> input.baseEmbedmentInches.coerceIn(0.0, 48.0)
            MountType.FLUSH_MOUNT -> 0.0
        }

        val offsetMagnitude = when (input.dropInputMode) {
            DropInputMode.DIRECT_DROP -> input.roadDropInches.coerceIn(0.0, 144.0)
            DropInputMode.SLOPE_GRADE -> {
                val safeOffsetFt = input.lateralOffsetFeet.coerceIn(0.0, 40.0)
                val safeRatio = input.slopeRatioHorizontal.coerceAtLeast(1.0)
                // Slope H:1 means 1 ft vertical change for every H ft horizontal
                ((safeOffsetFt / safeRatio) * 12.0).coerceIn(0.0, 144.0)
            }
        }

        // Positive = drop below road (adds to post), Negative = rise above road (reduces post)
        val signedDrop = when (input.elevationDirection) {
            ElevationDirection.BELOW_ROAD -> offsetMagnitude
            ElevationDirection.ABOVE_ROAD -> -offsetMagnitude
        }

        val effectiveMounting: Double
        val effectiveSignAssembly: Double
        val effectiveAboveRoad: Double

        when (input.heightInputMode) {
            HeightInputMode.CLEARANCE_PLUS_SIGN -> {
                effectiveMounting = input.mountingHeightInches.coerceIn(0.0, 180.0)
                val rawSignTotal = input.signHeightInches.coerceIn(0.0, 96.0) +
                    input.plaqueHeightInches.coerceIn(0.0, 48.0)
                val safeRecess = input.topRecessInches.coerceIn(0.0, rawSignTotal)
                effectiveSignAssembly = rawSignTotal
                effectiveAboveRoad = (effectiveMounting + rawSignTotal - safeRecess).coerceAtLeast(0.0)
            }
            HeightInputMode.TOTAL_ABOVE_ROAD -> {
                effectiveAboveRoad = input.totalHeightAboveRoadInches.coerceIn(0.0, 240.0)
                effectiveSignAssembly = input.signHeightInches.coerceIn(0.0, effectiveAboveRoad)
                effectiveMounting = (effectiveAboveRoad - effectiveSignAssembly).coerceAtLeast(0.0)
            }
        }

        val postAboveMountSurface = (effectiveAboveRoad + signedDrop).coerceAtLeast(0.0)
        val clearanceAboveMountSurface = (effectiveMounting + signedDrop).coerceAtLeast(0.0)
        val belowRoadTotal = signedDrop + effectiveBaseDepth
        val exactTotalInches = (postAboveMountSurface + effectiveBaseDepth).coerceAtLeast(0.0)
        val exactTotalFeet = exactTotalInches / 12.0

        val stockList = if (input.includeOddStockLengths) {
            PostCalculationInput.ALL_STOCK_FEET
        } else {
            PostCalculationInput.STANDARD_STOCK_FEET
        }

        val recommendedFeet = stockList.firstOrNull { stockFt ->
            stockFt * 12.0 + EPSILON >= exactTotalInches
        }

        val trimExcess = recommendedFeet?.let { ft ->
            (ft * 12.0 - exactTotalInches).coerceAtLeast(0.0)
        }

        val options = stockList.map { ft ->
            val stockIn = ft * 12.0
            val delta = stockIn - exactTotalInches
            val status = when {
                ft == recommendedFeet -> StockFitStatus.RECOMMENDED
                delta < -EPSILON -> StockFitStatus.TOO_SHORT
                else -> StockFitStatus.OVERSIZED
            }
            StockPostOption(
                lengthFeet = ft,
                lengthInches = stockIn,
                status = status,
                deltaInches = delta
            )
        }

        val mutcdHint = when {
            recommendedFeet == null ->
                "Exceeds ${stockList.max()} ft standard stock — requires custom post or breakaway splice."
            input.elevationDirection == ElevationDirection.ABOVE_ROAD &&
                offsetMagnitude > 0.05 &&
                effectiveMounting - offsetMagnitude < 0.0 ->
                "Raised surface (${formatInches(offsetMagnitude)}) is higher than sign bottom (${formatFeetInches(effectiveMounting)}) — increase mounting height."
            input.elevationDirection == ElevationDirection.ABOVE_ROAD &&
                offsetMagnitude > 0.05 &&
                input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN &&
                clearanceAboveMountSurface < 60.0 ->
                "Sign bottom sits ${formatFeetInches(clearanceAboveMountSurface)} above the raised surface (check sidewalk/pedestrian clearance)."
            input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN && effectiveMounting < 60.0 ->
                "Mounting clearance is below 5' 0\" MUTCD rural minimum."
            input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN && effectiveMounting < 84.0 ->
                "Meets 5' rural min; urban/pedestrian areas require 7' 0\"."
            input.mountType == MountType.ANCHOR_BASE &&
                !input.baseDepthLocked &&
                abs(effectiveBaseDepth - PostCalculationInput.STANDARD_BASE_EMBEDMENT_INCHES) > 0.05 ->
                "Using custom ${formatInches(effectiveBaseDepth)} base depth (standard is 8\")."
            else -> null
        }

        return PostCalculationResult(
            effectiveMountingHeightInches = effectiveMounting,
            effectiveSignAssemblyInches = effectiveSignAssembly,
            effectiveAboveRoadInches = effectiveAboveRoad,
            elevationDirection = input.elevationDirection,
            effectiveElevationOffsetInches = offsetMagnitude,
            effectiveRoadDropInches = signedDrop,
            postLengthAboveMountSurfaceInches = postAboveMountSurface,
            clearanceAboveMountSurfaceInches = clearanceAboveMountSurface,
            mountType = input.mountType,
            baseEmbedmentInches = effectiveBaseDepth,
            belowRoadTotalInches = belowRoadTotal,
            exactTotalInches = exactTotalInches,
            exactTotalFeet = exactTotalFeet,
            recommendedStockFeet = recommendedFeet,
            trimExcessInches = trimExcess,
            stockOptions = options,
            exceedsMaxStock = recommendedFeet == null,
            mutcdHint = mutcdHint
        )
    }

    fun formatFeetInches(totalInches: Double): String {
        val roundedTenths = (totalInches.coerceAtLeast(0.0) * 10.0).roundToInt() / 10.0
        val feet = floor(roundedTenths / 12.0).toInt()
        val remainingInches = roundedTenths - feet * 12.0
        if (remainingInches >= 11.95) {
            return "${feet + 1}' 0\""
        }
        val inchesStr = formatNumberClean(remainingInches)
        return if (feet > 0) "$feet' $inchesStr\"" else "$inchesStr\""
    }

    fun formatInches(inches: Double): String {
        return "${formatNumberClean(inches)}\""
    }

    fun formatSignedDeltaInches(deltaInches: Double): String {
        val absVal = abs(deltaInches)
        return when {
            absVal < 0.05 -> "Exact"
            deltaInches > 0 -> "+${formatNumberClean(absVal)}\""
            else -> "-${formatNumberClean(absVal)}\""
        }
    }

    fun formatNumberClean(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (abs(rounded - rounded.roundToInt()) < 0.05) {
            rounded.roundToInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", rounded)
        }
    }

    fun splitFeetAndInches(totalInches: Double): Pair<Int, Double> {
        val safe = totalInches.coerceAtLeast(0.0)
        val feet = floor(safe / 12.0).toInt()
        val inches = ((safe - feet * 12.0) * 10.0).roundToInt() / 10.0
        return if (inches >= 12.0) (feet + 1) to 0.0 else feet to inches
    }

    fun buildShareSummary(
        label: String,
        input: PostCalculationInput,
        result: PostCalculationResult
    ): String {
        val title = label.ifBlank { "Road Sign Post Spec" }
        val stockLine = result.recommendedStockFeet?.let { ft ->
            val trimText = result.trimExcessInches?.let { trim ->
                if (trim < 0.05) "Exact fit" else "Trim ${formatInches(trim)}"
            } ?: ""
            "$ft ft Stock Post ($trimText)"
        } ?: "Custom / Splice Required (> 16 ft)"

        val elevLine = when (result.elevationDirection) {
            ElevationDirection.BELOW_ROAD ->
                "Surface Below Road (Drop): +${formatInches(result.effectiveElevationOffsetInches)}"
            ElevationDirection.ABOVE_ROAD ->
                "Surface Above Road (Rise): -${formatInches(result.effectiveElevationOffsetInches)}"
        }

        val mountLine = when (result.mountType) {
            MountType.ANCHOR_BASE -> "Mount Type: Anchor Base (${formatInches(result.baseEmbedmentInches)} deep)"
            MountType.FLUSH_MOUNT -> "Mount Type: Flush Mount (0\" level with surface)"
        }

        return buildString {
            appendLine("=== $title ===")
            appendLine("Recommended Post: $stockLine")
            appendLine("Exact Length Needed: ${formatFeetInches(result.exactTotalInches)} (${formatInches(result.exactTotalInches)})")
            appendLine("---")
            if (input.heightInputMode == HeightInputMode.CLEARANCE_PLUS_SIGN) {
                appendLine("Mounting Clearance (from Road): ${formatFeetInches(result.effectiveMountingHeightInches)}")
                appendLine("Sign Assembly Height: ${formatInches(result.effectiveSignAssemblyInches)}")
            } else {
                appendLine("Total Above Road: ${formatFeetInches(result.effectiveAboveRoadInches)}")
            }
            appendLine(elevLine)
            appendLine(mountLine)
        }.trim()
    }
}
