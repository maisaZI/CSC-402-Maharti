package com.example.maharti.data.repository

import androidx.room.withTransaction
import com.example.maharti.data.ExchangeTimeOption
import com.example.maharti.data.SessionChoice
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

    override fun observeUserProfile(userId: Long): Flow<UserProfileSnapshot?> = combine(
        userDao.observeById(userId),
        userSkillDao.observeAllWithSkills(),
        ratingDao.observeSummaries(),
        ratingDao.observeReviewsForUser(userId),
        exchangeRequestDao.observeAll()
    ) { user, allUserSkills, ratings, reviews, exchanges ->
        if (user == null) return@combine null
        val userSkills = allUserSkills.filter { it.userId == userId }
        val offered = userSkills.filter { it.skillType == SkillType.TEACH }.map { it.skillName }
        val learning = userSkills.filter { it.skillType == SkillType.LEARN }.map { it.skillName }
        val rating = ratings.find { it.userId == userId }

        val exchangesCount = exchanges.count { 
            (it.senderID == userId || it.receiverID == userId) && 
            it.status == RequestStatus.COMPLETED
        }

        val reviewItems = reviews.map { 
            ReviewItem(
                reviewerName = it.reviewerName,
                ratingValue = it.ratingValue,
                comment = it.reviewText.orEmpty(),
                skillName = it.skillName
            )
        }

        UserProfileSnapshot(
            name = user.fullName,
            major = user.major,
            rating = rating?.averageRating,
            reviewCount = rating?.reviewCount ?: 0,
            exchangesCount = exchangesCount,
            isVerified = user.isVerified,
            offeredSkills = offered,
            learningSkills = learning,
            reviews = reviewItems
        )
    }

    override fun observeReviewExchange(
        requestId: Long,
        currentUserId: Long
    ): Flow<ReviewExchangeSnapshot?> = combine(
        exchangeRequestDao.observeAll(),
        userDao.observeAll(),
        ratingDao.observeAll()
    ) { requests, users, ratings ->
        val request = requests.firstOrNull { it.requestID == requestId } ?: return@combine null
        val partnerId = when (currentUserId) {
            request.senderID -> request.receiverID
            request.receiverID -> request.senderID
            else -> return@combine null
        }
        val partner = users.firstOrNull { it.userID == partnerId } ?: return@combine null
        val partnerSkill = if (currentUserId == request.senderID) request.skillWant else request.skillOffer
        val otherSkill = if (currentUserId == request.senderID) request.skillOffer else request.skillWant
        ReviewExchangeSnapshot(
            requestId = request.requestID,
            partnerName = partner.fullName,
            partnerSkill = partnerSkill,
            otherSkill = otherSkill,
            hasAlreadyReviewed = ratings.any {
                it.requestID == requestId && it.reviewerID == currentUserId
            },
            isCompleted = request.status == RequestStatus.COMPLETED
        )
    }

    override suspend fun registerUser(fullName: String, email: String, major: String): Long = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        val existing = userDao.getByEmail(normalizedEmail)
        if (existing != null) {
            val updated = existing.copy(fullName = fullName.trim(), major = major.trim())
            userDao.update(updated)
            return@withContext existing.userID
        }
        val user = UserEntity(
            fullName = fullName.trim().ifBlank { "User" },
            email = normalizedEmail,
            major = major.trim().ifBlank { "General" },
            isVerified = true,
            availability = "Flexible"
        )
        userDao.insert(user)
    }

    override suspend fun findUserByEmail(email: String): Long? = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase(Locale.ROOT)
        userDao.getByEmail(normalizedEmail)?.userID
    }

    override fun observePendingRequests(userId: Long): Flow<List<com.example.maharti.data.local.PendingRequestRow>> =
        exchangeRequestDao.observePendingReceived(userId)

    override fun observeMyExchanges(userId: Long): Flow<List<ExchangeItem>> = combine(
        exchangeRequestDao.observeAll(),
        userDao.observeAll(),
        sessionSchedulingDao.observeAll(),
        ratingDao.observeAll()
    ) { requests, users, sessions, ratings ->
        val userMap = users.associateBy { it.userID }
        val sessionsByRequest = sessions.groupBy { it.requestID }
        requests.filter { request ->
            when (request.status) {
                RequestStatus.PENDING -> request.senderID == userId
                RequestStatus.ACCEPTED, RequestStatus.COMPLETED ->
                    request.senderID == userId || request.receiverID == userId
                RequestStatus.REJECTED -> false
            }
        }.map { req ->
            val isSender = req.senderID == userId
            val partnerId = if (req.senderID == userId) req.receiverID else req.senderID
            val partner = userMap[partnerId]
            val partnerName = partner?.fullName ?: "Campus Partner"
            val partnerEmail = partner?.email.orEmpty()
            val schedule = sessionsByRequest[req.requestID].orEmpty().firstOrNull()

            val (statusTab, desc) = when (req.status) {
                RequestStatus.PENDING -> "Pending" to "Exchange request awaiting response"
                RequestStatus.REJECTED -> "Declined" to "Exchange request declined"
                RequestStatus.ACCEPTED -> "Upcoming" to if (schedule == null) {
                    "Accepted • Choose a new time"
                } else {
                    "Accepted • ${schedule.sessionDate} at ${schedule.startTime}"
                }
                RequestStatus.COMPLETED -> "Completed" to "Exchange completed"
            }
            ExchangeItem(
                requestId = req.requestID,
                partnerName = partnerName,
                wantedSkill = if (isSender) req.skillWant else req.skillOffer,
                offeredSkill = if (isSender) req.skillOffer else req.skillWant,
                description = desc,
                status = statusTab,
                partnerEmail = partnerEmail,
                proposedSlots = decodeSlots(req.proposedSlots),
                scheduledDate = schedule?.sessionDate?.toString(),
                scheduledTime = schedule?.startTime?.toString(),
                alternateScheduleComment = req.alternateScheduleComment,
                contactPreference = "Sender: ${req.senderContactPreference}; receiver: ${req.receiverContactPreference}",
                alreadyReviewed = ratings.any { it.requestID == req.requestID && it.reviewerID == userId }
            )
        }
    }

    override suspend fun updateRequestStatus(requestId: Long, status: RequestStatus) = withContext(Dispatchers.IO) {
        exchangeRequestDao.updateStatus(requestId, status)
    }

    override suspend fun createExchangeRequest(
        senderId: Long,
        receiverId: Long,
        wantedSkill: String,
        offeredSkill: String,
        proposedSlots: List<ExchangeTimeOption>,
        senderContactPreference: String
    ): Long = withContext(Dispatchers.IO) {
        require(senderId != receiverId) { "You cannot request an exchange with yourself." }
        require(userDao.getById(senderId) != null) { "Your account could not be found." }
        require(userDao.getById(receiverId) != null) { "The selected student could not be found." }
        require(wantedSkill.isNotBlank() && offeredSkill.isNotBlank()) { "Choose both exchange skills." }
        require(proposedSlots.isNotEmpty()) { "Choose at least one available date and time." }

        exchangeRequestDao.insert(
            ExchangeRequestEntity(
                senderID = senderId,
                receiverID = receiverId,
                skillOffer = offeredSkill.trim(),
                skillWant = wantedSkill.trim(),
                status = RequestStatus.PENDING,
                proposedSlots = encodeSlots(proposedSlots),
                senderContactPreference = senderContactPreference.trim().ifBlank { "Email" },
                senderPolicyAccepted = true
            )
        )
    }

    override suspend fun acceptExchangeRequest(
        requestId: Long,
        receiverId: Long,
        agreedSlot: ExchangeTimeOption?,
        alternateScheduleComment: String,
        receiverContactPreference: String
    ) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val request = exchangeRequestDao.getById(requestId)
                ?: throw IllegalArgumentException("This exchange request no longer exists.")
            require(request.receiverID == receiverId) { "Only the recipient can accept this request." }
            require(request.status == RequestStatus.PENDING) { "This request has already been handled." }
            if (agreedSlot != null) {
                require(agreedSlot in decodeSlots(request.proposedSlots)) {
                    "Select one of the times proposed in the request."
                }
                val date = LocalDate.parse(agreedSlot.date)
                val start = LocalTime.parse(agreedSlot.time)
                val end = start.plusHours(1)
                val availabilityId = availabilityDao.insert(
                    AvailabilityEntity(
                        userID = request.receiverID,
                        availableDate = date,
                        startTime = start,
                        endTime = end
                    )
                )
                sessionSchedulingDao.insert(
                    SessionSchedulingEntity(
                        requestID = requestId,
                        availabilityID = availabilityId,
                        sessionDate = date,
                        startTime = start,
                        endTime = end,
                        location = "Online"
                    )
                )
            } else {
                require(alternateScheduleComment.isNotBlank()) {
                    "Explain why the proposed times do not work."
                }
            }
            exchangeRequestDao.updateAcceptance(
                requestId = requestId,
                status = RequestStatus.ACCEPTED,
                receiverPolicyAccepted = true,
                receiverContactPreference = receiverContactPreference.trim().ifBlank { "Email" },
                alternateScheduleComment = alternateScheduleComment.trim().takeIf { it.isNotBlank() }
            )
        }
    }

    override suspend fun rescheduleExchange(requestId: Long, choice: SessionChoice) = withContext(Dispatchers.IO) {
        database.withTransaction {
            val request = exchangeRequestDao.getById(requestId)
                ?: throw IllegalArgumentException("This exchange request no longer exists.")
            require(request.status == RequestStatus.ACCEPTED) { "Only upcoming exchanges can be rescheduled." }
            val date = LocalDate.parse(choice.date)
            val start = LocalTime.parse(choice.time)
            val end = start.plusHours(1)
            val previousSessions = sessionSchedulingDao.getByRequest(requestId)
            sessionSchedulingDao.deleteByRequest(requestId)
            previousSessions.forEach { availabilityDao.delete(it.availabilityID) }
            val availabilityId = availabilityDao.insert(
                AvailabilityEntity(
                    userID = request.receiverID,
                    availableDate = date,
                    startTime = start,
                    endTime = end
                )
            )
            sessionSchedulingDao.insert(
                SessionSchedulingEntity(
                    requestID = requestId,
                    availabilityID = availabilityId,
                    sessionDate = date,
                    startTime = start,
                    endTime = end,
                    location = choice.location
                )
            )
            exchangeRequestDao.updateAcceptance(
                requestId = requestId,
                status = RequestStatus.ACCEPTED,
                receiverPolicyAccepted = true,
                receiverContactPreference = request.receiverContactPreference,
                alternateScheduleComment = null
            )
        }
    }

    override suspend fun submitReview(
        requestId: Long,
        reviewerId: Long,
        rating: Int,
        comment: String
    ) = withContext(Dispatchers.IO) {
        require(rating in 1..5) { "Choose a rating from 1 to 5 stars." }
        database.withTransaction {
            val request = exchangeRequestDao.getById(requestId)
                ?: throw IllegalArgumentException("This exchange request no longer exists.")
            require(request.status == RequestStatus.COMPLETED) { "Complete the exchange before leaving a review." }
            val reviewedUserId = when (reviewerId) {
                request.senderID -> request.receiverID
                request.receiverID -> request.senderID
                else -> throw IllegalArgumentException("You are not part of this exchange.")
            }
            require(ratingDao.getByRequestAndReviewer(requestId, reviewerId) == null) {
                "You already reviewed this exchange."
            }
            val skillName = if (reviewerId == request.senderID) request.skillWant else request.skillOffer
            ratingDao.insert(
                RatingEntity(
                    requestID = requestId,
                    reviewerID = reviewerId,
                    reviewedUserID = reviewedUserId,
                    ratingValue = rating.toDouble(),
                    skillName = skillName,
                    reviewText = comment.trim().ifBlank { null }
                )
            )
        }
    }

    private fun encodeSlots(slots: List<ExchangeTimeOption>): String = slots
        .distinct()
        .joinToString("\n") { "${it.date}|${it.time}" }

    private fun decodeSlots(value: String): List<ExchangeTimeOption> = value
        .lineSequence()
        .mapNotNull { line ->
            val parts = line.split('|', limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                ExchangeTimeOption(parts[0], parts[1])
            } else null
        }
        .toList()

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
                            skillName = "Logo Design",
                            reviewText = "Clear and helpful exchange."
                        )
                    )
                )
            }
        }
    }
}
