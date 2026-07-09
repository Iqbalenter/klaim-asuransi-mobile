package com.example.data.repository

import com.example.data.model.ClaimDocument
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    suspend fun uploadDocumentAsBase64(
        claimId: String,
        userId: String,
        documentType: String,
        fileName: String,
        mimeType: String,
        base64Data: String,
        fileSizeKb: Int
    ): Result<String>
    
    fun getDocumentsByClaimId(claimId: String): Flow<List<ClaimDocument>>
    
    suspend fun updateDocumentVerificationStatus(
        documentId: String,
        verificationStatus: String,
        note: String?
    ): Result<Unit>
    
    suspend fun deleteDocument(documentId: String): Result<Unit>
}
