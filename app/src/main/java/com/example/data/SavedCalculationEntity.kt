package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_calculations")
data class SavedCalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val notes: String,
    val signShapeName: String,
    val heightInputModeName: String,
    val mountingHeightInches: Double,
    val signHeightInches: Double,
    val plaqueHeightInches: Double,
    val topRecessInches: Double,
    val roadDropInches: Double, // Magnitude of elevation offset
    val elevationDirectionName: String = "BELOW_ROAD",
    val mountTypeName: String = "ANCHOR_BASE",
    val baseEmbedmentInches: Double,
    val exactTotalInches: Double,
    val recommendedStockFeet: Int?,
    val trimExcessInches: Double?,
    val createdAtMillis: Long = System.currentTimeMillis()
)
