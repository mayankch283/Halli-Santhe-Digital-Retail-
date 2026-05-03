package com.halliSanthe.models

import android.os.Parcelable
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    @DocumentId
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val village: String = "",
    val isSeller: Boolean = false,
    val profileImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    companion object {
        const val COLLECTION = "users"
    }
}
