package com.example.maharti.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserEntity::class,
        SkillEntity::class,
        CategoryEntity::class,
        UserSkillEntity::class,
        ExchangeRequestEntity::class,
        AvailabilityEntity::class,
        SessionSchedulingEntity::class,
        RatingEntity::class,
        PasswordResetEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(MahartiConverters::class)
abstract class MahartiDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun skillDao(): SkillDao
    abstract fun categoryDao(): CategoryDao
    abstract fun userSkillDao(): UserSkillDao
    abstract fun exchangeRequestDao(): ExchangeRequestDao
    abstract fun availabilityDao(): AvailabilityDao
    abstract fun sessionSchedulingDao(): SessionSchedulingDao
    abstract fun ratingDao(): RatingDao
    abstract fun passwordResetDao(): PasswordResetDao

    companion object {
        private const val DATABASE_NAME = "maharti.db"

        @Volatile
        private var instance: MahartiDatabase? = null

        fun getInstance(context: Context): MahartiDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MahartiDatabase::class.java,
                DATABASE_NAME
            ).build().also { instance = it }
        }
    }
}
