package com.halliSanthe.models

import android.os.Parcelable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class Product(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val sellerName: String = "",
    val sellerId: String = "",
    val sellerPhone: String = "",
    val village: String = "",
    val imageUrl: String = "",
    val stockCount: Int = 0,
    val isAvailable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {

    fun priceFormatted(): String = "₹${price.toInt()}"

    fun stockLabel(): String = when {
        !isAvailable -> "Out of Stock"
        stockCount <= 3 -> "${stockCount} Left"
        else -> "In Stock"
    }

    companion object {
        const val COLLECTION = "products"
        const val FIELD_CATEGORY = "category"
        const val FIELD_NAME = "name"
        const val FIELD_SELLER_ID = "sellerId"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_IS_AVAILABLE = "isAvailable"

        val CATEGORIES = listOf(
            "All", "Toys", "Textiles", "Pottery", "Jewellery", "Food", "Other"
        )

        val CATEGORY_EMOJIS = mapOf(
            "Toys" to "🪆",
            "Textiles" to "🧵",
            "Pottery" to "🏺",
            "Jewellery" to "📿",
            "Food" to "🍯",
            "Other" to "🎁"
        )
    }
}
