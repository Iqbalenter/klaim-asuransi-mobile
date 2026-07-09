package com.example.data.model

data class ClaimDocument(
    val documentId: String = "",
    val claimId: String = "",
    val userId: String = "",
    val documentType: String = "",
    val fileName: String = "",
    val fileMimeType: String = "",
    val base64Data: String = "",
    val fileSizeKb: Int = 0,
    val verificationStatus: String = "Menunggu", // "Menunggu", "Valid", atau "Tidak Valid"
    val note: String? = null,
    val compressionInfo: String = "",
    val uploadedAt: Long = System.currentTimeMillis()
)
