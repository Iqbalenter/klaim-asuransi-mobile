package com.example.data.mock

import com.example.data.model.ClaimDocument
import com.example.data.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeDocumentRepository : DocumentRepository {
    private val documentsList = mutableListOf(
        ClaimDocument(documentId = "d1", claimId = "c1", userId = "nasabah1", documentType = "KTP/Identitas", fileName = "ktp.jpg", fileMimeType = "image/jpeg", base64Data = "", fileSizeKb = 150, verificationStatus = "Menunggu"),
        ClaimDocument(documentId = "d2", claimId = "c1", userId = "nasabah1", documentType = "Dokumen Polis", fileName = "polis.pdf", fileMimeType = "application/pdf", base64Data = "", fileSizeKb = 300, verificationStatus = "Menunggu"),
        ClaimDocument(documentId = "d3", claimId = "c2", userId = "nasabah1", documentType = "Foto Kerusakan", fileName = "rusak.jpg", fileMimeType = "image/jpeg", base64Data = "", fileSizeKb = 450, verificationStatus = "Valid"),
        ClaimDocument(documentId = "d4", claimId = "c3", userId = "nasabah2", documentType = "Surat Kematian/Ahli Waris", fileName = "surat.pdf", fileMimeType = "application/pdf", base64Data = "", fileSizeKb = 200, verificationStatus = "Tidak Valid", note = "Dokumen kurang jelas")
    )
    
    private val documentsFlow = MutableStateFlow(documentsList.toList())

    override suspend fun uploadDocumentAsBase64(
        claimId: String,
        userId: String,
        documentType: String,
        fileName: String,
        mimeType: String,
        base64Data: String,
        fileSizeKb: Int
    ): Result<String> {
        val newDoc = ClaimDocument(
            documentId = UUID.randomUUID().toString(),
            claimId = claimId,
            userId = userId,
            documentType = documentType,
            fileName = fileName,
            fileMimeType = mimeType,
            base64Data = base64Data,
            fileSizeKb = fileSizeKb,
            uploadedAt = System.currentTimeMillis()
        )
        documentsList.add(newDoc)
        documentsFlow.value = documentsList.toList()
        return Result.success(newDoc.documentId)
    }

    override fun getDocumentsByClaimId(claimId: String): Flow<List<ClaimDocument>> {
        return documentsFlow.map { list -> list.filter { it.claimId == claimId } }
    }

    override suspend fun updateDocumentVerificationStatus(
        documentId: String,
        verificationStatus: String,
        note: String?
    ): Result<Unit> {
        val index = documentsList.indexOfFirst { it.documentId == documentId }
        if (index != -1) {
            documentsList[index] = documentsList[index].copy(verificationStatus = verificationStatus, note = note)
            documentsFlow.value = documentsList.toList()
            return Result.success(Unit)
        }
        return Result.failure(Exception("Document not found"))
    }

    override suspend fun deleteDocument(documentId: String): Result<Unit> {
        documentsList.removeAll { it.documentId == documentId }
        documentsFlow.value = documentsList.toList()
        return Result.success(Unit)
    }
}
