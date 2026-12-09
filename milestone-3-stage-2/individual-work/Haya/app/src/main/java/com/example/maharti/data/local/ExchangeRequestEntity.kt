package com.example.maharti.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exchange_request")
data class ExchangeRequestEntity(
    @PrimaryKey(autoGenerate = true) val requestId: Long = 0,
    val senderId: Long,
    val receiverId: Long,
    val skillOffer: String,
    val skillWant: String,
    val status: RequestStatus = RequestStatus.PENDING,
    val createdAt: Long
)
