package com.example.data.repository

import com.example.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    suspend fun createNotification(userId: String, claimId: String, title: String, message: String): Result<Unit>
    fun getNotificationsByUserId(userId: String): Flow<List<NotificationItem>>
    suspend fun markNotificationAsRead(notificationId: String): Result<Unit>
    fun countUnreadNotifications(userId: String): Flow<Int>
}
