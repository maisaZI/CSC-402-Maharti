package com.example.maharti.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionSchedulingDao {

    @Query("SELECT * FROM session_scheduling WHERE requestId = :requestId")
    fun getByRequest(requestId: Long): Flow<List<SessionSchedulingEntity>>

    /** Throws if the slot is already booked (unique index on availabilityId). */
    @Insert
    suspend fun insert(session: SessionSchedulingEntity): Long

    @Update
    suspend fun update(session: SessionSchedulingEntity)

    @Query("DELETE FROM session_scheduling WHERE sessionId = :sessionId")
    suspend fun delete(sessionId: Long)
}
