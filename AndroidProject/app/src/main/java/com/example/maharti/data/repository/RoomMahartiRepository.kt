package com.example.maharti.data.repository

import androidx.room.withTransaction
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.LocalTime
import java.util.Locale
import kotlin.text.format
import kotlin.text.insert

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

    override fun observeReceiverProfile(studentId: Long): Flow<ReceiverProfileSnapshot?> = combine(
        userDao.observeById(studentId),
        userDao.observeAll(),
        userSkillDao.observeAllWithSkills(),
        availabilityDao.observeByUser(studentId),
        ratingDao.observeByUser(studentId)
    ) { student, allUsers, allUserSkills, availabilities, ratings ->
        if (student == null) return@combine null

        val usersById = allUsers.associateBy { it.userID }
        val studentSkills = allUserSkills.filter { it.userId == studentId }
        val teachSkills = studentSkills.filter { it.skillType == SkillType.TEACH }.map { it.skillName }
        val learnSkills = studentSkills.filter { it.skillType == SkillType.LEARN }.map { it.skillName }

        val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
        val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

        val slots = availabilities.map { slot ->
            AvailabilitySlotItem(
                id = slot.availabilityID,
                dateText = slot.availableDate.format(dateFormatter),
                timeRangeText = "${slot.startTime.format(timeFormatter)} - ${slot.endTime.format(timeFormatter)}"
            )
        }

        val reviewItems = ratings.map { rating ->
            StudentReviewItem(
                id = rating.ratingID,
                reviewerName = usersById[rating.reviewerID]?.fullName ?: "IAU Student",
                ratingValue = rating.ratingValue,
                reviewText = rating.reviewText
            )
        }

        val avgRating = if (ratings.isNotEmpty()) ratings.map { it.ratingValue }.average() else null

        ReceiverProfileSnapshot(
            studentId = student.userID,
            fullName = student.fullName,
            major = student.major,
            isVerified = student.isVerified,
            availabilitySummary = student.availability,
            averageRating = avgRating,
            reviewCount = ratings.size,
            teachSkills = teachSkills,
            learnSkills = learnSkills,
            availabilitySlots = slots,
            reviews = reviewItems
        )
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun observeReviewExchange(
        exchangeId: Long,
        reviewerId: Long
    ): Flow<ReviewExchangeSnapshot?> = combine(
        exchangeRequestDao.observeAllForUser(reviewerId),
        userDao.observeAll()
    ) { userRequests, allUsers ->
        val targetRequest = userRequests.firstOrNull { it.requestID == exchangeId }
            ?: userRequests.firstOrNull()
        targetRequest to allUsers.associateBy { it.userID }
    }.flatMapLatest { (request, usersById) ->
        if (request == null) {
            flowOf(null)
        } else {
            combine(
                sessionSchedulingDao.observeByRequest(request.requestID),
                ratingDao.observeByRequest(request.requestID)
            ) { sessions, ratings ->
                val isSender = request.senderID == reviewerId
                val partnerId = if (isSender) request.receiverID else request.senderID
                val partner = usersById[partnerId]

                val dateFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
                val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
                val sessionText = sessions.firstOrNull()?.let { session ->
                    "${session.sessionDate.format(dateFormatter)} · ${session.startTime.format(timeFormatter)}"
                }

                val existing = ratings.firstOrNull { it.reviewerID == reviewerId }?.let { rating ->
                    StudentReviewItem(
                        id = rating.ratingID,
                        reviewerName = usersById[reviewerId]?.fullName ?: "You",
                        ratingValue = rating.ratingValue,
                        reviewText = rating.reviewText
                    )
                }

                ReviewExchangeSnapshot(
                    requestId = request.requestID,
                    partnerId = partnerId,
                    partnerName = partner?.fullName ?: "Student Partner",
                    partnerMajor = partner?.major ?: "Computer Science",
                    skillOffered = if (isSender) request.skillOffer else request.skillWant,
                    skillLearned = if (isSender) request.skillWant else request.skillOffer,
                    sessionDateText = sessionText,
                    existingReview = existing
                )
            }
        }
    }

    override suspend fun submitReview(
        requestId: Long,
        reviewerId: Long,
        reviewedUserId: Long,
        ratingValue: Double,
        reviewText: String?
    ) {
        withContext(Dispatchers.IO) {
            ratingDao.insert(
                RatingEntity(
                    requestID = requestId,
                    reviewerID = reviewerId,
                    reviewedUserID = reviewedUserId,
                    ratingValue = ratingValue,
                    reviewText = reviewText?.trim()?.takeIf { it.isNotEmpty() }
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
