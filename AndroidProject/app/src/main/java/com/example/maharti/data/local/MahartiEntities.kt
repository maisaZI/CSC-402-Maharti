package com.example.maharti.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "User",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val userID: Long = 0,
    val fullName: String,
    val email: String,
    val major: String,
    val isVerified: Boolean = true,
    val availability: String = ""
)

@Entity(
    tableName = "Category",
    indices = [Index(value = ["categoryName"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val categoryID: Long = 0,
    val categoryName: String
)

@Entity(
    tableName = "Skill",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["categoryID"],
            childColumns = ["categoryID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["categoryID"]), Index(value = ["skillName"], unique = true)]
)
data class SkillEntity(
    @PrimaryKey(autoGenerate = true) val skillID: Long = 0,
    val categoryID: Long,
    val skillName: String
)

@Entity(
    tableName = "UserSkill",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["userID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SkillEntity::class,
            parentColumns = ["skillID"],
            childColumns = ["skillID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userID"]),
        Index(value = ["skillID"]),
        Index(value = ["userID", "skillID", "skillType"], unique = true)
    ]
)
data class UserSkillEntity(
    @PrimaryKey(autoGenerate = true) val userSkillID: Long = 0,
    val userID: Long,
    val skillID: Long,
    val skillType: SkillType
)

@Entity(
    tableName = "ExchangeRequest",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["senderID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["receiverID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["senderID"]), Index(value = ["receiverID"])]
)
data class ExchangeRequestEntity(
    @PrimaryKey(autoGenerate = true) val requestID: Long = 0,
    val senderID: Long,
    val receiverID: Long,
    val skillOffer: String,
    val skillWant: String,
    val status: RequestStatus = RequestStatus.PENDING,
    val proposedSlots: String = "",
    val senderContactPreference: String = "Email",
    val receiverContactPreference: String = "Email",
    val senderPolicyAccepted: Boolean = false,
    val receiverPolicyAccepted: Boolean = false,
    val alternateScheduleComment: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "Availability",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["userID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userID"])]
)
data class AvailabilityEntity(
    @PrimaryKey(autoGenerate = true) val availabilityID: Long = 0,
    val userID: Long,
    val availableDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime
)

@Entity(
    tableName = "sessionScheduling",
    foreignKeys = [
        ForeignKey(
            entity = ExchangeRequestEntity::class,
            parentColumns = ["requestID"],
            childColumns = ["requestID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AvailabilityEntity::class,
            parentColumns = ["availabilityID"],
            childColumns = ["availabilityID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["requestID"]), Index(value = ["availabilityID"])]
)
data class SessionSchedulingEntity(
    @PrimaryKey(autoGenerate = true) val sessionID: Long = 0,
    val requestID: Long,
    val availabilityID: Long,
    val sessionDate: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val location: String? = null,
    val meetingLink: String? = null,
    val status: SessionStatus = SessionStatus.SCHEDULED
)

@Entity(
    tableName = "Rating",
    foreignKeys = [
        ForeignKey(
            entity = ExchangeRequestEntity::class,
            parentColumns = ["requestID"],
            childColumns = ["requestID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["reviewerID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["reviewedUserID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["requestID"]),
        Index(value = ["reviewerID"]),
        Index(value = ["reviewedUserID"])
    ]
)
data class RatingEntity(
    @PrimaryKey(autoGenerate = true) val ratingID: Long = 0,
    val requestID: Long,
    val reviewerID: Long,
    val reviewedUserID: Long,
    val ratingValue: Double,
    val skillName: String = "",
    val reviewText: String? = null
)

@Entity(
    tableName = "PasswordReset",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userID"],
            childColumns = ["userID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userID"])]
)
data class PasswordResetEntity(
    @PrimaryKey(autoGenerate = true) val resetID: Long = 0,
    val userID: Long,
    val tokenHash: String,
    val expiresAt: Long,
    val usedAt: Long? = null
)

enum class SkillType { TEACH, LEARN }
enum class RequestStatus { PENDING, ACCEPTED, REJECTED, COMPLETED }
enum class SessionStatus { SCHEDULED, COMPLETED, CANCELLED }
