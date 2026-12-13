package com.example.maharti.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM `User` WHERE userID = :userId LIMIT 1")
    suspend fun getById(userId: Long): UserEntity?

    @Query("SELECT * FROM `User` WHERE userID = :userId LIMIT 1")
    fun observeById(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM `User` WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM `User` ORDER BY fullName COLLATE NOCASE")
    fun observeAll(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(users: List<UserEntity>)

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM Category ORDER BY categoryName COLLATE NOCASE")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM Category ORDER BY categoryName COLLATE NOCASE")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM Category WHERE categoryID = :categoryId LIMIT 1")
    suspend fun getById(categoryId: Long): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>)
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM Skill ORDER BY skillName COLLATE NOCASE")
    suspend fun getAll(): List<SkillEntity>

    @Query("SELECT * FROM Skill ORDER BY skillName COLLATE NOCASE")
    fun observeAll(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM Skill WHERE skillName LIKE '%' || :query || '%' ORDER BY skillName COLLATE NOCASE")
    suspend fun search(query: String): List<SkillEntity>

    @Query("SELECT * FROM Skill WHERE skillName = :skillName COLLATE NOCASE LIMIT 1")
    suspend fun getByName(skillName: String): SkillEntity?

    @Query("SELECT * FROM Skill WHERE categoryID = :categoryId ORDER BY skillName COLLATE NOCASE")
    suspend fun getByCategory(categoryId: Long): List<SkillEntity>

    @Query("""
        SELECT Skill.skillID AS skillId,
               Skill.skillName AS skillName,
               Category.categoryID AS categoryId,
               Category.categoryName AS categoryName
        FROM Skill
        INNER JOIN Category ON Category.categoryID = Skill.categoryID
        ORDER BY Category.categoryName COLLATE NOCASE, Skill.skillName COLLATE NOCASE
    """)
    fun observeCatalog(): Flow<List<SkillCatalogRow>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(skill: SkillEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(skills: List<SkillEntity>)

    @Update
    suspend fun update(skill: SkillEntity)
}

@Dao
interface UserSkillDao {
    @Query("SELECT * FROM UserSkill WHERE userID = :userId ORDER BY userSkillID")
    suspend fun getByUser(userId: Long): List<UserSkillEntity>

    @Query("SELECT * FROM UserSkill WHERE userID = :userId ORDER BY userSkillID")
    fun observeByUser(userId: Long): Flow<List<UserSkillEntity>>

    @Query("""
        SELECT UserSkill.userID AS userId,
               UserSkill.skillID AS skillId,
               UserSkill.skillType AS skillType,
               Skill.skillName AS skillName,
               Category.categoryID AS categoryId,
               Category.categoryName AS categoryName
        FROM UserSkill
        INNER JOIN Skill ON Skill.skillID = UserSkill.skillID
        INNER JOIN Category ON Category.categoryID = Skill.categoryID
        ORDER BY UserSkill.userID, UserSkill.skillType, Skill.skillName COLLATE NOCASE
    """)
    fun observeAllWithSkills(): Flow<List<UserSkillCatalogRow>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(userSkill: UserSkillEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(userSkills: List<UserSkillEntity>)

    @Query("DELETE FROM UserSkill WHERE userID = :userId")
    suspend fun deleteForUser(userId: Long)

    @Delete
    suspend fun delete(userSkill: UserSkillEntity)

    @Transaction
    suspend fun replaceForUser(userId: Long, userSkills: List<UserSkillEntity>) {
        deleteForUser(userId)
        if (userSkills.isNotEmpty()) insertAll(userSkills)
    }
}

@Dao
interface ExchangeRequestDao {
    @Query("SELECT * FROM ExchangeRequest WHERE requestID = :requestId LIMIT 1")
    suspend fun getById(requestId: Long): ExchangeRequestEntity?

    @Query("SELECT * FROM ExchangeRequest ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExchangeRequestEntity>>

    @Query("""
        SELECT ExchangeRequest.requestID AS requestId,
               ExchangeRequest.senderID AS senderId,
               `User`.fullName AS senderName,
               `User`.major AS senderMajor,
               `User`.email AS senderEmail,
               ExchangeRequest.skillOffer AS skillOffer,
               ExchangeRequest.skillWant AS skillWant,
               ExchangeRequest.proposedSlots AS proposedSlots,
               ExchangeRequest.senderContactPreference AS senderContactPreference
        FROM ExchangeRequest
        INNER JOIN `User` ON `User`.userID = ExchangeRequest.senderID
        WHERE ExchangeRequest.receiverID = :userId
          AND ExchangeRequest.status = 'PENDING'
        ORDER BY ExchangeRequest.createdAt DESC
    """)
    fun observePendingReceived(userId: Long): Flow<List<PendingRequestRow>>

    @Query("SELECT * FROM ExchangeRequest WHERE senderID = :userId ORDER BY createdAt DESC")
    suspend fun getSentByUser(userId: Long): List<ExchangeRequestEntity>

    @Query("SELECT * FROM ExchangeRequest WHERE receiverID = :userId ORDER BY createdAt DESC")
    suspend fun getReceivedByUser(userId: Long): List<ExchangeRequestEntity>

    @Insert
    suspend fun insert(request: ExchangeRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(requests: List<ExchangeRequestEntity>)

    @Query("UPDATE ExchangeRequest SET status = :status WHERE requestID = :requestId")
    suspend fun updateStatus(requestId: Long, status: RequestStatus)

    @Query("""
        UPDATE ExchangeRequest
        SET status = :status,
            receiverPolicyAccepted = :receiverPolicyAccepted,
            receiverContactPreference = :receiverContactPreference,
            alternateScheduleComment = :alternateScheduleComment
        WHERE requestID = :requestId
    """)
    suspend fun updateAcceptance(
        requestId: Long,
        status: RequestStatus,
        receiverPolicyAccepted: Boolean,
        receiverContactPreference: String,
        alternateScheduleComment: String?
    )
}

@Dao
interface AvailabilityDao {
    @Query("SELECT * FROM Availability WHERE userID = :userId ORDER BY availableDate, startTime")
    suspend fun getByUser(userId: Long): List<AvailabilityEntity>

    @Query("SELECT * FROM Availability WHERE availabilityID = :availabilityId LIMIT 1")
    suspend fun getById(availabilityId: Long): AvailabilityEntity?

    @Insert
    suspend fun insert(availability: AvailabilityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(availability: List<AvailabilityEntity>)

    @Update
    suspend fun update(availability: AvailabilityEntity)

    @Query("DELETE FROM Availability WHERE availabilityID = :availabilityId")
    suspend fun delete(availabilityId: Long)
}

@Dao
interface SessionSchedulingDao {
    @Query("SELECT * FROM sessionScheduling WHERE requestID = :requestId ORDER BY sessionDate, startTime")
    suspend fun getByRequest(requestId: Long): List<SessionSchedulingEntity>

    @Query("SELECT * FROM sessionScheduling ORDER BY sessionDate, startTime")
    fun observeAll(): Flow<List<SessionSchedulingEntity>>

    @Insert
    suspend fun insert(session: SessionSchedulingEntity): Long

    @Query("DELETE FROM sessionScheduling WHERE requestID = :requestId")
    suspend fun deleteByRequest(requestId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(sessions: List<SessionSchedulingEntity>)

    @Update
    suspend fun update(session: SessionSchedulingEntity)

    @Query("DELETE FROM sessionScheduling WHERE sessionID = :sessionId")
    suspend fun delete(sessionId: Long)
}

@Dao
interface RatingDao {
    @Query("SELECT * FROM Rating ORDER BY ratingID DESC")
    fun observeAll(): Flow<List<RatingEntity>>
    @Query("SELECT * FROM Rating WHERE reviewedUserID = :userId ORDER BY ratingID DESC")
    suspend fun getByUser(userId: Long): List<RatingEntity>

    @Query("SELECT * FROM Rating WHERE requestID = :requestId ORDER BY ratingID DESC")
    suspend fun getByRequest(requestId: Long): List<RatingEntity>

    @Query("""
        SELECT reviewedUserID AS userId,
               AVG(ratingValue) AS averageRating,
               COUNT(DISTINCT CAST(requestID AS TEXT) || ':' || CAST(reviewerID AS TEXT)) AS reviewCount
        FROM Rating
        GROUP BY reviewedUserID
    """)
    fun observeSummaries(): Flow<List<RatingSummaryRow>>

    @Query("""
        SELECT Rating.requestID AS requestId,
               Rating.reviewerID AS reviewerId,
               `User`.fullName AS reviewerName,
               Rating.skillName AS skillName,
               Rating.ratingValue AS ratingValue,
               Rating.reviewText AS reviewText
        FROM Rating
        INNER JOIN `User` ON `User`.userID = Rating.reviewerID
        WHERE Rating.reviewedUserID = :userId
        ORDER BY Rating.ratingID DESC
    """)
    fun observeReviewsForUser(userId: Long): Flow<List<ProfileReviewRow>>

    @Query("SELECT * FROM Rating WHERE requestID = :requestId AND reviewerID = :reviewerId LIMIT 1")
    suspend fun getByRequestAndReviewer(requestId: Long, reviewerId: Long): RatingEntity?

    @Insert
    suspend fun insert(rating: RatingEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(ratings: List<RatingEntity>)
}

@Dao
interface PasswordResetDao {
    @Query("SELECT * FROM PasswordReset WHERE userID = :userId ORDER BY expiresAt DESC")
    suspend fun getByUser(userId: Long): List<PasswordResetEntity>

    @Insert
    suspend fun insert(reset: PasswordResetEntity): Long

    @Update
    suspend fun update(reset: PasswordResetEntity)
}

data class SkillCatalogRow(
    val skillId: Long,
    val skillName: String,
    val categoryId: Long,
    val categoryName: String
)

data class UserSkillCatalogRow(
    val userId: Long,
    val skillId: Long,
    val skillType: SkillType,
    val skillName: String,
    val categoryId: Long,
    val categoryName: String
)

data class RatingSummaryRow(
    val userId: Long,
    val averageRating: Double?,
    val reviewCount: Int
)

data class PendingRequestRow(
    val requestId: Long,
    val senderId: Long,
    val senderName: String,
    val senderMajor: String,
    val senderEmail: String,
    val skillOffer: String,
    val skillWant: String,
    val proposedSlots: String,
    val senderContactPreference: String
)

data class ProfileReviewRow(
    val requestId: Long,
    val reviewerId: Long,
    val reviewerName: String,
    val skillName: String,
    val ratingValue: Double,
    val reviewText: String?
)
