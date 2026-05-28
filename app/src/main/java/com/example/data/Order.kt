package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val deliverySlot: String,
    val paymentMethod: String = "Cash/UPI on Delivery",
    val orderTimestamp: Long = System.currentTimeMillis(),
    val status: String = "Pending" // "Pending", "Delivered", "Cancelled"
)
