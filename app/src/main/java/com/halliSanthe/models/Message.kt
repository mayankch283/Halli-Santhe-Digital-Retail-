package com.halliSanthe.models

import android.os.Parcelable
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class Message(
    @DocumentId
    val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val productId: String = "",
    val productName: String = "",
    val message: String = "",
    val senderName: String = "",
    val receiverName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
) : Parcelable {
    companion object {
        const val COLLECTION = "messages"
    }
}

@Parcelize
data class Conversation(
    val otherUserId: String = "",
    val otherUserName: String = "",
    val productId: String = "",
    val productName: String = "",
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0
) : Parcelable
