package com.example.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PostLengthCalculatorTest {

    @Test
    fun `standard urban sign with 12in drop and 8in base selects 12ft post`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 84.0, // 7' 0"
            signHeightInches = 30.0,     // 2' 6"
            roadDropInches = 12.0,       // 1' 0"
            baseEmbedmentInches = 8.0    // 8" into base
        )
        val result = PostLengthCalculator.calculate(input)

        // 84 + 30 + 12 + 8 = 134 inches (11' 2") -> recommends 12' (144") with 10" trim
        assertEquals(134.0, result.exactTotalInches, 0.001)
        assertEquals(20.0, result.belowRoadTotalInches, 0.001)
        assertEquals(12, result.recommendedStockFeet)
        assertEquals(10.0, result.trimExcessInches ?: -1.0, 0.001)
        assertFalse(result.exceedsMaxStock)
    }

    @Test
    fun `total height above road mode calculates exact length with 8in base`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.TOTAL_ABOVE_ROAD,
            totalHeightAboveRoadInches = 100.0,
            roadDropInches = 12.0,
            baseEmbedmentInches = 8.0
        )
        val result = PostLengthCalculator.calculate(input)

        // 100 + 12 + 8 = 120 inches = exactly 10 ft
        assertEquals(120.0, result.exactTotalInches, 0.001)
        assertEquals(10, result.recommendedStockFeet)
        assertEquals(0.0, result.trimExcessInches ?: -1.0, 0.001)
    }

    @Test
    fun `slope grade mode computes vertical drop from offset and ratio`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 60.0, // 5' rural
            signHeightInches = 30.0,
            dropInputMode = DropInputMode.SLOPE_GRADE,
            lateralOffsetFeet = 8.0,
            slopeRatioHorizontal = 4.0,  // 4:1 slope -> 2 ft (24") vertical drop
            baseEmbedmentInches = 8.0
        )
        val result = PostLengthCalculator.calculate(input)

        assertEquals(24.0, result.effectiveRoadDropInches, 0.001)
        // 60 + 30 + 24 + 8 = 122 inches -> recommends 11 ft (132") with 10" trim in standard stock
        assertEquals(122.0, result.exactTotalInches, 0.001)
        assertEquals(listOf(9, 10, 11, 12, 14, 16), result.stockOptions.map { it.lengthFeet })
        assertEquals(11, result.recommendedStockFeet)
        assertEquals(10.0, result.trimExcessInches ?: -1.0, 0.001)

        // Check 13' available when additional stock sizes are enabled (e.g. 150" -> 14' standard vs 13' extended)
        val longInput = input.copy(mountingHeightInches = 84.0, signHeightInches = 36.0)
        // 84 + 36 + 24 + 8 = 152 inches -> 14' default, 13' extended
        assertEquals(14, PostLengthCalculator.calculate(longInput).recommendedStockFeet)
        assertEquals(13, PostLengthCalculator.calculate(longInput.copy(includeOddStockLengths = true)).recommendedStockFeet)
    }

    @Test
    fun `exceeding max stock flags custom post required`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 120.0,
            signHeightInches = 48.0,
            roadDropInches = 36.0,
            baseEmbedmentInches = 8.0
        )
        val result = PostLengthCalculator.calculate(input)

        // 120 + 48 + 36 + 8 = 212" > 192" (16 ft)
        assertEquals(212.0, result.exactTotalInches, 0.001)
        assertTrue(result.exceedsMaxStock)
        assertNull(result.recommendedStockFeet)
    }

    @Test
    fun `raised surface above road with 8in anchor base subtracts rise and adds base`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 84.0, // 7' 0" above road
            signHeightInches = 30.0,     // 2' 6" sign -> 114" above road
            elevationDirection = ElevationDirection.ABOVE_ROAD,
            roadDropInches = 18.0,       // Base surface is 18" higher than road
            mountType = MountType.ANCHOR_BASE,
            baseEmbedmentInches = 8.0    // Still 8" into anchor base
        )
        val result = PostLengthCalculator.calculate(input)

        // Post above raised surface = 114 - 18 = 96"; + 8" base = 104" total -> recommends 9' (108") with 4" trim
        assertEquals(18.0, result.effectiveElevationOffsetInches, 0.001)
        assertEquals(-18.0, result.effectiveRoadDropInches, 0.001)
        assertEquals(96.0, result.postLengthAboveMountSurfaceInches, 0.001)
        assertEquals(66.0, result.clearanceAboveMountSurfaceInches, 0.001)
        assertEquals(8.0, result.baseEmbedmentInches, 0.001)
        assertEquals(104.0, result.exactTotalInches, 0.001)
        assertEquals(9, result.recommendedStockFeet)
        assertEquals(4.0, result.trimExcessInches ?: -1.0, 0.001)
    }

    @Test
    fun `raised surface with flush mount removes 8in base for 0in embedment`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,     // 114" above road
            elevationDirection = ElevationDirection.ABOVE_ROAD,
            roadDropInches = 18.0,       // 18" above road
            mountType = MountType.FLUSH_MOUNT,
            baseEmbedmentInches = 8.0    // Ignored when flush mounted
        )
        val result = PostLengthCalculator.calculate(input)

        // 114 - 18 + 0 = 96" (8' 0") -> recommends 9' (108") in standard stock (12" trim), or exact 8' in extended stock
        assertEquals(0.0, result.baseEmbedmentInches, 0.001)
        assertEquals(96.0, result.exactTotalInches, 0.001)
        assertEquals(9, result.recommendedStockFeet)
        assertEquals(12.0, result.trimExcessInches ?: -1.0, 0.001)

        val extended = PostLengthCalculator.calculate(input.copy(includeOddStockLengths = true))
        assertEquals(8, extended.recommendedStockFeet)
        assertEquals(0.0, extended.trimExcessInches ?: -1.0, 0.001)
    }

    @Test
    fun `dropped surface with flush mount adds drop and removes base depth`() {
        val input = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,     // 114" above road
            elevationDirection = ElevationDirection.BELOW_ROAD,
            roadDropInches = 12.0,       // 12" below road
            mountType = MountType.FLUSH_MOUNT,
            baseEmbedmentInches = 8.0    // Ignored when flush mounted
        )
        val result = PostLengthCalculator.calculate(input)

        // 114 + 12 + 0 = 126" (10' 6") -> recommends 11' (132") with 6" trim
        assertEquals(0.0, result.baseEmbedmentInches, 0.001)
        assertEquals(126.0, result.postLengthAboveMountSurfaceInches, 0.001)
        assertEquals(126.0, result.exactTotalInches, 0.001)
        assertEquals(11, result.recommendedStockFeet)
        assertEquals(6.0, result.trimExcessInches ?: -1.0, 0.001)
    }

    @Test
    fun `raised surface still enforces road to bottom of sign MUTCD clearance standards`() {
        // 7' (84") road-to-sign clearance on a 30" raised bank still meets urban 7' road clearance (no false surface warning)
        val urbanRaised = PostCalculationInput(
            heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
            mountingHeightInches = 84.0,
            signHeightInches = 30.0,
            elevationDirection = ElevationDirection.ABOVE_ROAD,
            roadDropInches = 30.0,
            mountType = MountType.ANCHOR_BASE
        )
        val urbanResult = PostLengthCalculator.calculate(urbanRaised)
        assertEquals(92.0, urbanResult.exactTotalInches, 0.001) // 84 + 30 - 30 + 8 = 92"
        assertNull(urbanResult.mutcdHint)

        // 5' (60") road-to-sign clearance on an 18" raised bank meets 5' rural min from road, prompts 7' urban standard
        val ruralRaised = urbanRaised.copy(mountingHeightInches = 60.0, roadDropInches = 18.0)
        val ruralResult = PostLengthCalculator.calculate(ruralRaised)
        assertTrue(ruralResult.mutcdHint?.contains("5' rural") == true)

        // 4' (48") road-to-sign clearance on a 12" raised bank warns it is below 5' MUTCD rural minimum
        val lowRaised = urbanRaised.copy(mountingHeightInches = 48.0, roadDropInches = 12.0)
        val lowResult = PostLengthCalculator.calculate(lowRaised)
        assertTrue(lowResult.mutcdHint?.contains("below 5' 0\"") == true)
    }

    @Test
    fun `formatting feet and inches handles whole and decimal inches`() {
        assertEquals("11' 2\"", PostLengthCalculator.formatFeetInches(134.0))
        assertEquals("10' 0\"", PostLengthCalculator.formatFeetInches(120.0))
        assertEquals("8\"", PostLengthCalculator.formatFeetInches(8.0))
        assertEquals("11' 2.5\"", PostLengthCalculator.formatFeetInches(134.5))
    }
}
