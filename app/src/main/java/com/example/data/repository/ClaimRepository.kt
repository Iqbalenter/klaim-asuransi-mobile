package com.example.data.repository

import com.example.data.model.Claim
import com.example.data.model.ClaimStatusHistory
import kotlinx.coroutines.flow.Flow

interface ClaimRepository {
    suspend fun createClaim(claim: Claim): Result<String>
    fun getClaimsByUserId(userId: String): Flow<List<Claim>>
    fun getAllClaims(): Flow<List<Claim>>
    fun getClaimById(claimId: String): Flow<Claim?>
    suspend fun updateClaimStatus(claimId: String, newStatus: String, officerId: String, officerName: String, officerNote: String): Result<Unit>
    fun getClaimsByStatus(status: String): Flow<List<Claim>>
    fun getClaimStatusHistory(claimId: String): Flow<List<ClaimStatusHistory>>
    suspend fun addClaimStatusHistory(history: ClaimStatusHistory): Result<Unit>
}
