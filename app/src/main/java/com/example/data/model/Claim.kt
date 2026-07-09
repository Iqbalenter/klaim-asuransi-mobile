package com.example.data.model

data class Claim(
    val claimId: String = "",
    val claimNumber: String = "",
    val userId: String = "",
    val userName: String = "",
    val policyNumber: String = "",
    val claimType: String = "", // "Kesehatan", "Jiwa", atau "Kendaraan"
    val incidentDate: Long = 0L,
    val incidentLocation: String = "",
    val description: String = "",
    val estimatedAmount: Double = 0.0,
    val bankAccountInfo: String = "",
    val status: String = "Diajukan",
    val officerId: String? = null,
    val officerName: String? = null,
    val officerNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
