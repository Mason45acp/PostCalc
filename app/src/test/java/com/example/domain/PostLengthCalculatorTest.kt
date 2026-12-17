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
        // 60 + 30 + 24 + 8 = 122 inches -> needs 12 ft (even stock) or 11 ft (odd stock)
        assertEquals(122.0, result.exactTotalInches, 0.001)
        assertEquals(12, result.recommendedStockFeet)

        val oddResult = PostLengthCalculator.calculate(input.copy(includeOddStockLengths = true))
        assertEquals(11, oddResult.recommendedStockFeet)
        assertEquals(10.0, oddResult.trimExcessInches ?: -1.0, 0.001)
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
    fun `formatting feet and inches handles whole and decimal inches`() {
        assertEquals("11' 2\"", PostLengthCalculator.formatFeetInches(134.0))
        assertEquals("10' 0\"", PostLengthCalculator.formatFeetInches(120.0))
        assertEquals("8\"", PostLengthCalculator.formatFeetInches(8.0))
        assertEquals("11' 2.5\"", PostLengthCalculator.formatFeetInches(134.5))
    }
}
