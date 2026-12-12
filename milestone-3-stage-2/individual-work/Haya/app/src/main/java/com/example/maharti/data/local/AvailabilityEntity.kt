package com.example.maharti.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "availability")
data class AvailabilityEntity(
    @PrimaryKey(autoGenerate = true) val availabilityId: Long = 0,
    val userId: Long,
    val availableDate: String,
    val startTime: String,
    val endTime: String
)
