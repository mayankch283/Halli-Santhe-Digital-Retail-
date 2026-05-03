package com.halliSanthe.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.Query
import com.halliSanthe.models.Message
import com.halliSanthe.utils.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class MessageRepository {

    private val db = FirebaseFirestore.getInstance()
    private val messagesRef = db.collection(Message.COLLECTION)

    suspend fun sendMessage(message: Message): Resource<Unit> {
        return try {
            messagesRef.add(message).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to send message")
        }
    }

    fun getConversationMessages(
        userId: String,
        otherUserId: String,
        productId: String
    ): Flow<Resource<List<Message>>> = callbackFlow {
        trySend(Resource.Loading())

        val listener = messagesRef
            .whereEqualTo("productId", productId)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Failed to load messages"))
                    return@addSnapshotListener
                }
                val messages = snapshot?.toObjects(Message::class.java)
                    ?.filter { msg ->
                        (msg.senderId == userId && msg.receiverId == otherUserId) ||
                                (msg.senderId == otherUserId && msg.receiverId == userId)
                    } ?: emptyList()
                trySend(Resource.Success(messages))
            }

        awaitClose { listener.remove() }
    }

    fun getUserMessages(userId: String): Flow<Resource<List<Message>>> = callbackFlow {
        trySend(Resource.Loading())

        val listener = messagesRef
            .where(
                Filter.or(
                    Filter.equalTo("senderId", userId),
                    Filter.equalTo("receiverId", userId)
                )
            )
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Failed to load messages"))
                    return@addSnapshotListener
                }
                val messages = snapshot?.toObjects(Message::class.java) ?: emptyList()
                trySend(Resource.Success(messages))
            }

        awaitClose { listener.remove() }
    }
}
