package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // "Vegetables" or "Flowers"
    val price: Double,    // in ₹
    val unit: String,     // "kg", "bundle", "piece", etc.
    val inStock: Boolean = true,
    val iconName: String = "" // visual marker
)
