package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val slotId: Int = 1,
    val activeCharacter: String,
    val danteJson: String,
    val rogerioJson: String,
    val vehicleJson: String,
    val inventoryJson: String,
    val collectedIds: String,
    val triggeredEncounters: String,
    val cash: Int,
    val timeOfDayHours: Float,
    val odometerKm: Float,
    val questStage: Int,
    val regionName: String,
    val updatedAtMillis: Long
)
