package com.example.data.mock

import com.example.data.model.NotificationItem
import com.example.data.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeNotificationRepository : NotificationRepository {
    private val notificationsList = mutableListOf(
        NotificationItem(notificationId = "n1", userId = "nasabah1", claimId = "c2", title = "Status Klaim Berubah", message = "Klaim Anda CLM-20231011-WXYZ berubah menjadi Dalam Verifikasi", isRead = false),
        NotificationItem(notificationId = "n2", userId = "nasabah2", claimId = "c3", title = "Dokumen Perlu Diperbaiki", message = "Klaim Anda CLM-20231012-QWER Butuh Perbaikan", isRead = true),
        NotificationItem(notificationId = "n3", userId = "nasabah1", claimId = "c4", title = "Klaim Disetujui", message = "Klaim Anda CLM-20231013-ASDF telah Disetujui", isRead = false)
    )
    
    private val notificationsFlow = MutableStateFlow(notificationsList.toList())

    override suspend fun createNotification(
        userId: String,
        claimId: String,
        title: String,
        message: String
    ): Result<Unit> {
        val newNotif = NotificationItem(
            notificationId = UUID.randomUUID().toString(),
            userId = userId,
            claimId = claimId,
            title = title,
            message = message,
            createdAt = System.currentTimeMillis()
        )
        notificationsList.add(newNotif)
        notificationsFlow.value = notificationsList.toList()
        return Result.success(Unit)
    }

    override fun getNotificationsByUserId(userId: String): Flow<List<NotificationItem>> {
        return notificationsFlow.map { list -> list.filter { it.userId == userId }.sortedByDescending { it.createdAt } }
    }

    override suspend fun markNotificationAsRead(notificationId: String): Result<Unit> {
        val index = notificationsList.indexOfFirst { it.notificationId == notificationId }
        if (index != -1) {
            notificationsList[index] = notificationsList[index].copy(isRead = true)
            notificationsFlow.value = notificationsList.toList()
            return Result.success(Unit)
        }
        return Result.failure(Exception("Not found"))
    }

    override fun countUnreadNotifications(userId: String): Flow<Int> {
        return notificationsFlow.map { list -> list.count { it.userId == userId && !it.isRead } }
    }
}
