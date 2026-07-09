package com.cardcheck.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One scanned product card: a photo of a company's product list, tagged with
 * who sells it and who distributes it, plus the raw text ML Kit read off the photo.
 */
@Entity(tableName = "product_cards")
data class ProductCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val distributorName: String,
    val imagePath: String,
    val ocrText: String,
    val createdAt: Long = System.currentTimeMillis()
)
