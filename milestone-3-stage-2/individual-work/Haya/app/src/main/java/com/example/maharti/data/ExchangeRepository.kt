package com.example.maharti.data

import com.example.maharti.data.local.AvailabilityDao
import com.example.maharti.data.local.AvailabilityEntity
import com.example.maharti.data.local.ExchangeRequestDao
import com.example.maharti.data.local.ExchangeRequestEntity
import com.example.maharti.data.local.RequestStatus
import com.example.maharti.data.local.SessionSchedulingDao
import com.example.maharti.data.local.SessionSchedulingEntity
import kotlinx.coroutines.flow.Flow

class ExchangeRepository(
    private val exchangeRequestDao: ExchangeRequestDao,
    private val sessionSchedulingDao: SessionSchedulingDao,
    private val availabilityDao: AvailabilityDao
) {

    fun observeActiveRequest(senderId: Long, receiverId: Long): Flow<ExchangeRequestEntity?> =
        exchangeRequestDao.observeActive(senderId, receiverId)

    fun observeFreeSlots(userId: Long): Flow<List<AvailabilityEntity>> =
        availabilityDao.observeFreeByUser(userId)

    /** Business rules: both skills required, no request to yourself, no duplicate pending request. */
    suspend fun sendRequest(
        senderId: Long,
        receiverId: Long,
        skillWant: String,
        skillOffer: String
    ): Result<Long> = runCatching {
        require(senderId != receiverId)
        require(skillWant.isNotBlank() && skillOffer.isNotBlank())
        check(exchangeRequestDao.countPendingDuplicates(senderId, receiverId, skillWant, skillOffer) == 0)
        exchangeRequestDao.insert(
            ExchangeRequestEntity(
                senderId = senderId,
                receiverId = receiverId,
                skillOffer = skillOffer,
                skillWant = skillWant,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    /** Used by the receiver side (Accept / Decline). */
    suspend fun respondToRequest(requestId: Long, accepted: Boolean) {
        val status = if (accepted) RequestStatus.ACCEPTED else RequestStatus.REJECTED
        exchangeRequestDao.updateStatus(requestId, status)
    }

    /** Books the partner's slot only for an accepted request; a taken slot makes the insert fail. */
    suspend fun confirmSession(
        requestId: Long,
        partnerId: Long,
        date: String,
        time: String,
        location: String
    ): Result<Long> = runCatching {
        val request = exchangeRequestDao.getById(requestId)
        check(request != null && request.status == RequestStatus.ACCEPTED)
        val slot = checkNotNull(availabilityDao.findSlot(partnerId, date, time))
        sessionSchedulingDao.insert(
            SessionSchedulingEntity(
                requestId = requestId,
                availabilityId = slot.availabilityId,
                sessionDate = slot.availableDate,
                startTime = slot.startTime,
                endTime = slot.endTime,
                location = location
            )
        )
    }

    /** Seed data for development and the demo: three dates with three time slots each. */
    suspend fun seedDemoAvailability(userId: Long) {
        if (availabilityDao.countByUser(userId) > 0) return
        val dates = listOf("October 4, 2026", "October 5, 2026", "October 6, 2026")
        val times = listOf("4:00 PM" to "5:00 PM", "5:30 PM" to "6:30 PM", "7:00 PM" to "8:00 PM")
        availabilityDao.insertAll(
            dates.flatMap { date ->
                times.map { (start, end) ->
                    AvailabilityEntity(userId = userId, availableDate = date, startTime = start, endTime = end)
                }
            }
        )
    }
}
