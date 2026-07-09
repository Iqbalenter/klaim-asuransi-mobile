package com.example.data.firebase

import com.example.data.model.Claim
import com.example.data.model.ClaimStatusHistory
import com.example.data.repository.ClaimRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseClaimRepository : ClaimRepository {
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun createClaim(claim: Claim): Result<String> {
        return try {
            val docRef = firestore.collection("claims").document()
            val newClaim = claim.copy(claimId = docRef.id, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
            docRef.set(newClaim).await()
            Result.success(newClaim.claimId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getClaimsByUserId(userId: String): Flow<List<Claim>> = callbackFlow {
        val listener = firestore.collection("claims")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val claims = snapshot.toObjects(Claim::class.java)
                        .sortedByDescending { it.createdAt }
                    trySend(claims)
                }
            }
        awaitClose { listener.remove() }
    }

    override fun getAllClaims(): Flow<List<Claim>> = callbackFlow {
        val listener = firestore.collection("claims")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val claims = snapshot.toObjects(Claim::class.java)
                        .sortedByDescending { it.createdAt }
                    trySend(claims)
                }
            }
        awaitClose { listener.remove() }
    }

    override fun getClaimById(claimId: String): Flow<Claim?> = callbackFlow {
        val listener = firestore.collection("claims").document(claimId)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.toObject(Claim::class.java))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateClaimStatus(
        claimId: String,
        newStatus: String,
        officerId: String,
        officerName: String,
        officerNote: String
    ): Result<Unit> {
        return try {
            firestore.collection("claims").document(claimId).update(
                mapOf(
                    "status" to newStatus,
                    "officerId" to officerId,
                    "officerName" to officerName,
                    "officerNote" to officerNote,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getClaimsByStatus(status: String): Flow<List<Claim>> = callbackFlow {
        val listener = firestore.collection("claims")
            .whereEqualTo("status", status)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Claim::class.java))
                }
            }
        awaitClose { listener.remove() }
    }

    override fun getClaimStatusHistory(claimId: String): Flow<List<ClaimStatusHistory>> = callbackFlow {
        val listener = firestore.collection("claim_status_history")
            .whereEqualTo("claimId", claimId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val history = snapshot.toObjects(ClaimStatusHistory::class.java)
                        .sortedByDescending { it.createdAt }
                    trySend(history)
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addClaimStatusHistory(history: ClaimStatusHistory): Result<Unit> {
        return try {
            val docRef = firestore.collection("claim_status_history").document()
            val newHistory = history.copy(historyId = docRef.id, createdAt = System.currentTimeMillis())
            docRef.set(newHistory).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
