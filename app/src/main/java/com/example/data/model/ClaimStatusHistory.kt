package com.example.data.model

data class ClaimStatusHistory(
    val historyId: String = "",
    val claimId: String = "",
    val status: String = "",
    val note: String = "",
    val changedBy: String = "",
    val changedByName: String = "",
    val changedByRole: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
