package com.example.data.firebase

import com.example.data.model.ClaimDocument
import com.example.data.repository.DocumentRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseDocumentRepository : DocumentRepository {
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun uploadDocumentAsBase64(
        claimId: String,
        userId: String,
        documentType: String,
        fileName: String,
        mimeType: String,
        base64Data: String,
        fileSizeKb: Int
    ): Result<String> {
        return try {
            val docRef = firestore.collection("claim_documents").document()
            val newDoc = ClaimDocument(
                documentId = docRef.id,
                claimId = claimId,
                userId = userId,
                documentType = documentType,
                fileName = fileName,
                fileMimeType = mimeType,
                base64Data = base64Data,
                fileSizeKb = fileSizeKb,
                uploadedAt = System.currentTimeMillis()
            )
            docRef.set(newDoc).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getDocumentsByClaimId(claimId: String): Flow<List<ClaimDocument>> = callbackFlow {
        val listener = firestore.collection("claim_documents")
            .whereEqualTo("claimId", claimId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.toObjects(ClaimDocument::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateDocumentVerificationStatus(
        documentId: String,
        verificationStatus: String,
        note: String?
    ): Result<Unit> {
        return try {
            firestore.collection("claim_documents").document(documentId).update(
                mapOf(
                    "verificationStatus" to verificationStatus,
                    "note" to note
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDocument(documentId: String): Result<Unit> {
        return try {
            firestore.collection("claim_documents").document(documentId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
