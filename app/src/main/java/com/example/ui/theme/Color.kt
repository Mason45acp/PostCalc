package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Palette — Daylight Field (MUTCD Highway Green + Safety Amber + Blueprint Steel)
val HighwayGreenLight = Color(0xFF0B6E4F)
val OnHighwayGreenLight = Color(0xFFFFFFFF)
val HighwayGreenContainerLight = Color(0xFFCFF6E5)
val OnHighwayGreenContainerLight = Color(0xFF002116)

val SafetyAmberLight = Color(0xFFB45309)
val OnSafetyAmberLight = Color(0xFFFFFFFF)
val SafetyAmberContainerLight = Color(0xFFFEF0D1)
val OnSafetyAmberContainerLight = Color(0xFF341800)

val BlueprintSteelLight = Color(0xFF1D5B8C)
val OnBlueprintSteelLight = Color(0xFFFFFFFF)
val BlueprintSteelContainerLight = Color(0xFFD4E9FF)
val OnBlueprintSteelContainerLight = Color(0xFF001E36)

val FieldBackgroundLight = Color(0xFFF3F5F3)
val FieldSurfaceLight = Color(0xFFFFFFFF)
val FieldSurfaceVariantLight = Color(0xFFE6ECE8)
val FieldSurfaceContainerHighLight = Color(0xFFEDF2EE)
val FieldOnSurfaceLight = Color(0xFF131B18)
val FieldOnSurfaceVariantLight = Color(0xFF475750)
val FieldOutlineLight = Color(0xFFBCC7C1)
val FieldOutlineVariantLight = Color(0xFFD9E1DC)

val AlertRedLight = Color(0xFFBA1A1A)
val OnAlertRedLight = Color(0xFFFFFFFF)
val AlertRedContainerLight = Color(0xFFFFDAD6)
val OnAlertRedContainerLight = Color(0xFF410002)

// Dark Palette — Night Crew (Deep Asphalt + High-Vis Mint + Work-Zone Gold)
val HighwayGreenDark = Color(0xFF56DBA7)
val OnHighwayGreenDark = Color(0xFF003826)
val HighwayGreenContainerDark = Color(0xFF085139)
val OnHighwayGreenContainerDark = Color(0xFFCFF6E5)

val SafetyAmberDark = Color(0xFFFBBF24)
val OnSafetyAmberDark = Color(0xFF3F2300)
val SafetyAmberContainerDark = Color(0xFF5C3400)
val OnSafetyAmberContainerDark = Color(0xFFFFE0A3)

val BlueprintSteelDark = Color(0xFF7CC4FA)
val OnBlueprintSteelDark = Color(0xFF003355)
val BlueprintSteelContainerDark = Color(0xFF0F446B)
val OnBlueprintSteelContainerDark = Color(0xFFD4E9FF)

val FieldBackgroundDark = Color(0xFF0E1416)
val FieldSurfaceDark = Color(0xFF151E22)
val FieldSurfaceVariantDark = Color(0xFF212D32)
val FieldSurfaceContainerHighDark = Color(0xFF1D282D)
val FieldOnSurfaceDark = Color(0xFFEAF1EE)
val FieldOnSurfaceVariantDark = Color(0xFFA7B8B1)
val FieldOutlineDark = Color(0xFF44545A)
val FieldOutlineVariantDark = Color(0xFF29363C)

val AlertRedDark = Color(0xFFFFB4AB)
val OnAlertRedDark = Color(0xFF690005)
val AlertRedContainerDark = Color(0xFF93000A)
val OnAlertRedContainerDark = Color(0xFFFFDAD6)

@Immutable
data class DiagramColors(
    val canvasBackground: Color,
    val gridLine: Color,
    val roadAsphalt: Color,
    val roadStripe: Color,
    val roadDatumLine: Color,
    val soilTop: Color,
    val soilDeep: Color,
    val soilEdgeStroke: Color,
    val baseSleeveFill: Color,
    val baseSleeveStroke: Color,
    val baseAccent: Color,
    val postSteel: Color,
    val postEdge: Color,
    val postHole: Color,
    val clearanceAccent: Color,
    val dropAccent: Color,
    val signStopRed: Color,
    val signWarningAmber: Color,
    val signSchoolYellowGreen: Color,
    val signGuideGreen: Color,
    val signRegulatoryBg: Color,
    val signBorderDark: Color,
    val labelChipBg: Color,
    val labelTextPrimary: Color,
    val labelTextSecondary: Color
)

val LightDiagramColors = DiagramColors(
    canvasBackground = Color(0xFFF8FAF8),
    gridLine = Color(0xFFE3EAE5),
    roadAsphalt = Color(0xFF333D42),
    roadStripe = Color(0xFFF59E0B),
    roadDatumLine = Color(0xFF64748B),
    soilTop = Color(0xFFD6C7B2),
    soilDeep = Color(0xFFC2B096),
    soilEdgeStroke = Color(0xFF7D6B54),
    baseSleeveFill = Color(0xFFD4E9FF),
    baseSleeveStroke = Color(0xFF1D5B8C),
    baseAccent = Color(0xFF1D5B8C),
    postSteel = Color(0xFFE2E8F0),
    postEdge = Color(0xFF475569),
    postHole = Color(0xFF64748B),
    clearanceAccent = Color(0xFF0B6E4F),
    dropAccent = Color(0xFFD97706),
    signStopRed = Color(0xFFDC2626),
    signWarningAmber = Color(0xFFF59E0B),
    signSchoolYellowGreen = Color(0xFFCCFF00),
    signGuideGreen = Color(0xFF0B6E4F),
    signRegulatoryBg = Color(0xFFFFFFFF),
    signBorderDark = Color(0xFF1E293B),
    labelChipBg = Color(0xEEFFFFFF),
    labelTextPrimary = Color(0xFF0F172A),
    labelTextSecondary = Color(0xFF475569)
)

val DarkDiagramColors = DiagramColors(
    canvasBackground = Color(0xFF11191D),
    gridLine = Color(0xFF1E2B31),
    roadAsphalt = Color(0xFF28343B),
    roadStripe = Color(0xFFFBBF24),
    roadDatumLine = Color(0xFF94A3B8),
    soilTop = Color(0xFF3B3228),
    soilDeep = Color(0xFF2B241C),
    soilEdgeStroke = Color(0xFF8C7A64),
    baseSleeveFill = Color(0xFF133857),
    baseSleeveStroke = Color(0xFF7CC4FA),
    baseAccent = Color(0xFF7CC4FA),
    postSteel = Color(0xFFCBD5E1),
    postEdge = Color(0xFF64748B),
    postHole = Color(0xFF334155),
    clearanceAccent = Color(0xFF56DBA7),
    dropAccent = Color(0xFFFBBF24),
    signStopRed = Color(0xFFEF4444),
    signWarningAmber = Color(0xFFFBBF24),
    signSchoolYellowGreen = Color(0xFFD9F94D),
    signGuideGreen = Color(0xFF10B981),
    signRegulatoryBg = Color(0xFFF8FAFC),
    signBorderDark = Color(0xFF0F172A),
    labelChipBg = Color(0xE6182329),
    labelTextPrimary = Color(0xFFF1F5F9),
    labelTextSecondary = Color(0xFF94A3B8)
)

val LocalDiagramColors = staticCompositionLocalOf { LightDiagramColors }
