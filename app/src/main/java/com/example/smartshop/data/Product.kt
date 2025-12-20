package com.example.smartshop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) 
    val id: Int = 0,
    val name: String,
    val quantity: Int,
    val price: Double
) {
    // Empty constructor for Firebase Firestore compatibility
    constructor() : this(0, "", 0, 0.0)
    
    // Helper function to convert to map for Firestore
    fun toMap(): Map<String, Any> {
        return hashMapOf(
            "id" to id,
            "name" to name,
            "quantity" to quantity,
            "price" to price
        )
    }
}
