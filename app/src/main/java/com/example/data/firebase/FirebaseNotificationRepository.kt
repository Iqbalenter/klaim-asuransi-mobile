package com.example.data.firebase

import com.example.data.model.NotificationItem
import com.example.data.repository.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseNotificationRepository : NotificationRepository {
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun createNotification(
        userId: String,
        claimId: String,
        title: String,
        message: String
    ): Result<Unit> {
        return try {
            val docRef = firestore.collection("notifications").document()
            val notif = NotificationItem(
                notificationId = docRef.id,
                userId = userId,
                claimId = claimId,
                title = title,
                message = message,
                createdAt = System.currentTimeMillis()
            )
            docRef.set(notif).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getNotificationsByUserId(userId: String): Flow<List<NotificationItem>> = callbackFlow {
        val listener = firestore.collection("notifications")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val notifs = snapshot.toObjects(NotificationItem::class.java)
                        .sortedByDescending { it.createdAt }
                    trySend(notifs)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun markNotificationAsRead(notificationId: String): Result<Unit> {
        return try {
            firestore.collection("notifications").document(notificationId).update("isRead", true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun countUnreadNotifications(userId: String): Flow<Int> = callbackFlow {
        val listener = firestore.collection("notifications")
            .whereEqualTo("userId", userId)
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.size())
                }
            }
        awaitClose { listener.remove() }
    }
}
