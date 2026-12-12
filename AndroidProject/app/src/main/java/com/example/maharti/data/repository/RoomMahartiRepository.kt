package com.example.maharti.data.repository

import androidx.room.withTransaction
import com.example.maharti.data.local.PasswordResetEntity
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.concurrent.TimeUnit
import com.example.maharti.data.local.AvailabilityEntity
import com.example.maharti.data.local.AvailabilityDao
import com.example.maharti.data.local.CategoryDao
import com.example.maharti.data.local.CategoryEntity
import com.example.maharti.data.local.ExchangeRequestDao
import com.example.maharti.data.local.ExchangeRequestEntity
import com.example.maharti.data.local.MahartiDatabase
import com.example.maharti.data.local.RatingDao
import com.example.maharti.data.local.RatingEntity
import com.example.maharti.data.local.RequestStatus
import com.example.maharti.data.local.SessionSchedulingDao
import com.example.maharti.data.local.SessionSchedulingEntity
import com.example.maharti.data.local.SessionStatus
import com.example.maharti.data.local.SkillDao
import com.example.maharti.data.local.SkillEntity
import com.example.maharti.data.local.SkillType
import com.example.maharti.data.local.UserDao
import com.example.maharti.data.local.UserEntity
import com.example.maharti.data.local.UserSkillDao
import com.example.maharti.data.local.UserSkillEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime

class RoomMahartiRepository(
    private val database: MahartiDatabase,
    private val userDao: UserDao = database.userDao(),
    private val categoryDao: CategoryDao = database.categoryDao(),
    private val skillDao: SkillDao = database.skillDao(),
    private val userSkillDao: UserSkillDao = database.userSkillDao(),
    private val exchangeRequestDao: ExchangeRequestDao = database.exchangeRequestDao(),
    private val availabilityDao: AvailabilityDao = database.availabilityDao(),
    private val sessionSchedulingDao: SessionSchedulingDao = database.sessionSchedulingDao(),
    private val ratingDao: RatingDao = database.ratingDao()
) : MahartiRepository {

    override fun observeSearch(userId: Long): Flow<SearchSnapshot> = combine(
        categoryDao.observeAll(),
        userDao.observeAll(),
        userSkillDao.observeAllWithSkills(),
        ratingDao.observeSummaries()
    ) { categories, users, skills, ratings ->
        val skillsByUser = skills.groupBy { it.userId }
        val ratingsByUser = ratings.associateBy { it.userId }
        SearchSnapshot(
            categories = categories.map { CategoryOption(it.categoryID, it.categoryName) },
            offeredSkillIds = skillsByUser[userId].orEmpty()
                .filter { it.skillType == SkillType.TEACH }
                .mapTo(mutableSetOf()) { it.skillId },
            students = users.filter { it.userID != userId }.map { user ->
                SearchStudent(
                    id = user.userID,
                    name = user.fullName,
                    major = user.major,
                    skills = skillsByUser[user.userID].orEmpty().map {
                        ProfileSkillSelection(it.skillId, it.skillName, it.categoryId, it.skillType)
                    },
                    rating = ratingsByUser[user.userID]?.averageRating
                )
            }
        )
    }

    override suspend fun requestPasswordReset(email: String) {
        database.withTransaction {
            val user = userDao.getByEmail(email.trim().lowercase(Locale.ROOT))
                ?: return@withTransaction
            val now = System.currentTimeMillis()
            val resetDao = database.passwordResetDao()
            if (resetDao.getByUser(user.userID).any { it.usedAt == null && it.expiresAt > now }) {
                return@withTransaction
            }
            val randomBytes = ByteArray(32).also(SecureRandom()::nextBytes)
            val hash = MessageDigest.getInstance("SHA-256").digest(randomBytes)
            resetDao.insert(
                PasswordResetEntity(
                    userID = user.userID,
                    tokenHash = android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP),
                    expiresAt = now + TimeUnit.MINUTES.toMillis(15)
                )
            )
        }
    }

    override fun observeHome(userId: Long): Flow<HomeSnapshot> = combine(
        userDao.observeById(userId),
        categoryDao.observeAll(),
        userDao.observeAll(),
        userSkillDao.observeAllWithSkills(),
        ratingDao.observeSummaries()
    ) { currentUser, categories, users, allUserSkills, ratingRows ->
        val userSkills = allUserSkills.filter { it.userId == userId }
        val teachNames = userSkills.filter { it.skillType == SkillType.TEACH }.map { it.skillName }
        val learnNames = userSkills.filter { it.skillType == SkillType.LEARN }.map { it.skillName }
        val ratingsByUser = ratingRows.associateBy { it.userId }

        val recommendations = users
            .asSequence()
            .filter { it.userID != userId }
            .mapNotNull { candidate ->
                val candidateSkills = allUserSkills.filter { it.userId == candidate.userID }
                val candidateTeaches = candidateSkills
                    .filter { it.skillType == SkillType.TEACH }
                    .map { it.skillName }
                val candidateLearns = candidateSkills
                    .filter { it.skillType == SkillType.LEARN }
                    .map { it.skillName }
                val teachesMatch = candidateTeaches.firstOrNull { it in learnNames }
                val learnsMatch = candidateLearns.firstOrNull { it in teachNames }
                val matchCount = listOf(teachesMatch, learnsMatch).count { it != null }

                if (matchCount == 0) return@mapNotNull null
                val rating = ratingsByUser[candidate.userID]
                RecommendedStudent(
                    id = candidate.userID,
                    name = candidate.fullName,
                    major = candidate.major,
                    rating = rating?.averageRating,
                    reviewCount = rating?.reviewCount ?: 0,
                    teachesSkill = candidateTeaches.firstOrNull(),
                    learnsSkill = candidateLearns.firstOrNull(),
                    teachesMatch = teachesMatch,
                    learnsMatch = learnsMatch,
                    matchCount = matchCount
                )
            }
            .sortedWith(
                compareByDescending<RecommendedStudent> { it.matchCount }
                    .thenByDescending { it.rating ?: 0.0 }
                    .thenBy { it.name.lowercase() }
            )
            .take(5)
            .toList()

        HomeSnapshot(
            userName = currentUser?.fullName,
            categories = categories.map { CategoryOption(it.categoryID, it.categoryName) },
            teachSkills = teachNames,
            learnSkills = learnNames,
            recommendations = recommendations
        )
    }

    override fun observeBuildProfile(userId: Long): Flow<BuildProfileSnapshot> = combine(
        categoryDao.observeAll(),
        skillDao.observeCatalog(),
        userSkillDao.observeAllWithSkills()
    ) { categories, skills, allUserSkills ->
        BuildProfileSnapshot(
            categories = categories.map { CategoryOption(it.categoryID, it.categoryName) },
            skills = skills.map {
                SkillOption(
                    id = it.skillId,
                    name = it.skillName,
                    categoryId = it.categoryId,
                    categoryName = it.categoryName
                )
            },
            selectedSkills = allUserSkills
                .filter { it.userId == userId }
                .map { ProfileSkillSelection(it.skillId, it.skillName, it.categoryId, it.skillType) }
        )
    }

    override suspend fun saveProfile(userId: Long, skills: List<ProfileSkillSelection>) {
        database.withTransaction {
            val savedSkills = skills.map { selection ->
                val skillId = if (selection.skillId > 0L) {
                    selection.skillId
                } else {
                    val existingSkill = skillDao.getByName(selection.name)
                    when {
                        existingSkill == null -> skillDao.insert(
                            SkillEntity(
                                categoryID = selection.categoryId,
                                skillName = selection.name.trim()
                            )
                        )
                        existingSkill.categoryID == selection.categoryId -> existingSkill.skillID
                        else -> throw IllegalStateException("The skill already belongs to another category.")
                    }
                }
                UserSkillEntity(
                    userID = userId,
                    skillID = skillId,
                    skillType = selection.type
                )
            }
            userSkillDao.replaceForUser(userId, savedSkills)
        }
    }

    override suspend fun seedSampleDataIfNeeded() = withContext(Dispatchers.IO) {
        database.withTransaction {
            if (userDao.getById(MahartiDemoAccount.USER_ID) == null) {
                categoryDao.insertAll(
                    listOf(
                        CategoryEntity(1, "Office Tools"),
                        CategoryEntity(2, "Design"),
                        CategoryEntity(3, "Programming"),
                        CategoryEntity(4, "Languages"),
                        CategoryEntity(5, "Business")
                    )
                )
                userDao.insertAll(
                    listOf(
                        UserEntity(1, "Sara Alqahtani", "sara@iau.edu.sa", "Computer Science", availability = "Weekday evenings"),
                        UserEntity(2, "Layan Ahmed", "layan@iau.edu.sa", "Graphic Design", availability = "Weekends"),
                        UserEntity(3, "Maha Alshehri", "maha@iau.edu.sa", "Software Engineering", availability = "Afternoons"),
                        UserEntity(4, "Noura Alharbi", "noura@iau.edu.sa", "Business", availability = "Weekday evenings")
                    )
                )
                skillDao.insertAll(
                    listOf(
                        SkillEntity(1, 1, "PowerPoint"),
                        SkillEntity(2, 1, "Excel"),
                        SkillEntity(3, 2, "Logo Design"),
                        SkillEntity(4, 2, "Graphic Design"),
                        SkillEntity(5, 2, "Photography"),
                        SkillEntity(6, 2, "UI Design"),
                        SkillEntity(7, 3, "Python"),
                        SkillEntity(8, 3, "Kotlin"),
                        SkillEntity(9, 3, "Web Development"),
                        SkillEntity(10, 4, "English"),
                        SkillEntity(11, 4, "Arabic"),
                        SkillEntity(12, 5, "Marketing"),
                        SkillEntity(13, 5, "Public Speaking")
                    )
                )
                exchangeRequestDao.insertAll(
                    listOf(
                        ExchangeRequestEntity(
                            requestID = 1,
                            senderID = 1,
                            receiverID = 2,
                            skillOffer = "PowerPoint",
                            skillWant = "Logo Design",
                            status = RequestStatus.ACCEPTED,
                            createdAt = 1_790_000_000_000L
                        )
                    )
                )
                userSkillDao.insertAll(
                    listOf(
                        UserSkillEntity(1, 1, 1, SkillType.TEACH),
                        UserSkillEntity(2, 1, 2, SkillType.TEACH),
                        UserSkillEntity(3, 1, 3, SkillType.LEARN),
                        UserSkillEntity(4, 2, 3, SkillType.TEACH),
                        UserSkillEntity(5, 2, 1, SkillType.LEARN),
                        UserSkillEntity(6, 2, 4, SkillType.TEACH),
                        UserSkillEntity(7, 3, 7, SkillType.TEACH),
                        UserSkillEntity(8, 3, 2, SkillType.LEARN),
                        UserSkillEntity(9, 4, 5, SkillType.TEACH),
                        UserSkillEntity(10, 4, 10, SkillType.LEARN)
                    )
                )
                availabilityDao.insertAll(
                    listOf(
                        AvailabilityEntity(
                            availabilityID = 1,
                            userID = 2,
                            availableDate = LocalDate.of(2026, 10, 4),
                            startTime = LocalTime.of(16, 0),
                            endTime = LocalTime.of(17, 0)
                        )
                    )
                )
                sessionSchedulingDao.insertAll(
                    listOf(
                        SessionSchedulingEntity(
                            sessionID = 1,
                            requestID = 1,
                            availabilityID = 1,
                            sessionDate = LocalDate.of(2026, 10, 4),
                            startTime = LocalTime.of(16, 0),
                            endTime = LocalTime.of(17, 0),
                            status = SessionStatus.COMPLETED
                        )
                    )
                )
                ratingDao.insertAll(
                    listOf(
                        RatingEntity(
                            ratingID = 1,
                            requestID = 1,
                            reviewerID = 1,
                            reviewedUserID = 2,
                            ratingValue = 4.9,
                            reviewText = "Clear and helpful exchange."
                        )
                    )
                )
            }
        }
    }
}
