package edu.iau.cshj.csc402.demo.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userID: Int = 0,

    val fullName: String,

    val email: String,

    val passwordHash: String,

    val major: String,

    val isVerified: Boolean = false,

    val availability: String? = null
)
