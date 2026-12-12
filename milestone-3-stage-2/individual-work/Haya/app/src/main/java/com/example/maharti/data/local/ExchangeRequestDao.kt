package com.example.maharti.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchangeRequestDao {

    @Insert
    suspend fun insert(request: ExchangeRequestEntity): Long

    @Query("UPDATE exchange_request SET status = :status WHERE requestId = :requestId")
    suspend fun updateStatus(requestId: Long, status: RequestStatus)

    @Query("SELECT * FROM exchange_request WHERE requestId = :requestId")
    suspend fun getById(requestId: Long): ExchangeRequestEntity?

    @Query("SELECT * FROM exchange_request WHERE senderId = :userId ORDER BY createdAt DESC")
    fun getSentByUser(userId: Long): Flow<List<ExchangeRequestEntity>>

    @Query("SELECT * FROM exchange_request WHERE receiverId = :userId ORDER BY createdAt DESC")
    fun getReceivedByUser(userId: Long): Flow<List<ExchangeRequestEntity>>

    /** Latest request between two students that is not rejected and has no session yet. */
    @Query(
        """
        SELECT * FROM exchange_request
        WHERE senderId = :senderId AND receiverId = :receiverId
          AND status != 'REJECTED'
          AND requestId NOT IN (SELECT requestId FROM session_scheduling)
        ORDER BY createdAt DESC
        LIMIT 1
        """
    )
    fun observeActive(senderId: Long, receiverId: Long): Flow<ExchangeRequestEntity?>

    @Query(
        """
        SELECT COUNT(*) FROM exchange_request
        WHERE senderId = :senderId AND receiverId = :receiverId AND status = 'PENDING'
          AND skillWant = :skillWant AND skillOffer = :skillOffer
        """
    )
    suspend fun countPendingDuplicates(
        senderId: Long,
        receiverId: Long,
        skillWant: String,
        skillOffer: String
    ): Int
}
