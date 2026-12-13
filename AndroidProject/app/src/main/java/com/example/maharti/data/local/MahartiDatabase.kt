package com.example.maharti.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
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
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE ExchangeRequest ADD COLUMN proposedSlots TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE ExchangeRequest ADD COLUMN senderContactPreference TEXT NOT NULL DEFAULT 'Email'")
                database.execSQL("ALTER TABLE ExchangeRequest ADD COLUMN receiverContactPreference TEXT NOT NULL DEFAULT 'Email'")
                database.execSQL("ALTER TABLE ExchangeRequest ADD COLUMN senderPolicyAccepted INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE ExchangeRequest ADD COLUMN receiverPolicyAccepted INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE ExchangeRequest ADD COLUMN alternateScheduleComment TEXT")
                database.execSQL("ALTER TABLE Rating ADD COLUMN skillName TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
