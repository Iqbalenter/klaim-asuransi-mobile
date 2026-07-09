package com.example.data.model

data class NotificationItem(
    val notificationId: String = "",
    val userId: String = "",
    val claimId: String = "",
    val title: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
