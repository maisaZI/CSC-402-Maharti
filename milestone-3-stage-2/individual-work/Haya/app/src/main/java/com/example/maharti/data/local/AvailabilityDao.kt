package com.example.maharti.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AvailabilityDao {

    @Query("SELECT * FROM availability WHERE userId = :userId ORDER BY availabilityId")
    fun getByUser(userId: Long): Flow<List<AvailabilityEntity>>

    /** Slots of a student that no session uses yet. */
    @Query(
        """
        SELECT * FROM availability
        WHERE userId = :userId
          AND availabilityId NOT IN (SELECT availabilityId FROM session_scheduling)
        ORDER BY availabilityId
        """
    )
    fun observeFreeByUser(userId: Long): Flow<List<AvailabilityEntity>>

    @Query(
        """
        SELECT * FROM availability
        WHERE userId = :userId AND availableDate = :date AND startTime = :startTime
        LIMIT 1
        """
    )
    suspend fun findSlot(userId: Long, date: String, startTime: String): AvailabilityEntity?

    @Query("SELECT COUNT(*) FROM availability WHERE userId = :userId")
    suspend fun countByUser(userId: Long): Int

    @Insert
    suspend fun insert(availability: AvailabilityEntity): Long

    @Insert
    suspend fun insertAll(slots: List<AvailabilityEntity>)

    @Update
    suspend fun update(availability: AvailabilityEntity)

    @Query("DELETE FROM availability WHERE availabilityId = :availabilityId")
    suspend fun delete(availabilityId: Long)
}
