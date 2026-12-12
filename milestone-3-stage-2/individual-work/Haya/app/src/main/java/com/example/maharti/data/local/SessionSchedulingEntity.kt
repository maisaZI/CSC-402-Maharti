package com.example.maharti.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A unique index on availabilityId lets the database itself block double booking of a slot. */
@Entity(
    tableName = "session_scheduling",
    foreignKeys = [
        ForeignKey(
            entity = ExchangeRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["requestId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AvailabilityEntity::class,
            parentColumns = ["availabilityId"],
            childColumns = ["availabilityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("requestId"), Index(value = ["availabilityId"], unique = true)]
)
data class SessionSchedulingEntity(
    @PrimaryKey(autoGenerate = true) val sessionId: Long = 0,
    val requestId: Long,
    val availabilityId: Long,
    val sessionDate: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val meetingLink: String? = null,
    val status: SessionStatus = SessionStatus.SCHEDULED
)
