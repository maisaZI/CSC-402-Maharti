package com.example.maharti.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExchangeRequestEntity::class,
        AvailabilityEntity::class,
        SessionSchedulingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MahartiDatabase : RoomDatabase() {

    abstract fun exchangeRequestDao(): ExchangeRequestDao
    abstract fun availabilityDao(): AvailabilityDao
    abstract fun sessionSchedulingDao(): SessionSchedulingDao

    companion object {
        @Volatile
        private var instance: MahartiDatabase? = null

        fun getInstance(context: Context): MahartiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MahartiDatabase::class.java,
                    "maharti.db"
                ).build().also { instance = it }
            }
    }
}
