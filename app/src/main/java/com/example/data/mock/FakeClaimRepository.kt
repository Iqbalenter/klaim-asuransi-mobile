package com.example.data.mock

import com.example.data.model.Claim
import com.example.data.model.ClaimStatusHistory
import com.example.data.repository.ClaimRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeClaimRepository : ClaimRepository {
    private val claimsList = mutableListOf(
        Claim(claimId = "c1", claimNumber = "CLM-20231010-ABCD", userId = "nasabah1", userName = "Nasabah Satu", policyNumber = "POL-001", claimType = "Kesehatan", status = "Diajukan", incidentDate = System.currentTimeMillis() - 86400000, incidentLocation = "Jakarta", description = "Sakit Demam Berdarah", estimatedAmount = 5000000.0, bankAccountInfo = "BCA 1234567890"),
        Claim(claimId = "c2", claimNumber = "CLM-20231011-WXYZ", userId = "nasabah1", userName = "Nasabah Satu", policyNumber = "POL-002", claimType = "Kendaraan", status = "Dalam Verifikasi", incidentDate = System.currentTimeMillis() - 172800000, incidentLocation = "Bandung", description = "Kecelakaan ringan", estimatedAmount = 2500000.0, bankAccountInfo = "Mandiri 0987654321"),
        Claim(claimId = "c3", claimNumber = "CLM-20231012-QWER", userId = "nasabah2", userName = "Nasabah Dua", policyNumber = "POL-003", claimType = "Jiwa", status = "Butuh Perbaikan", incidentDate = System.currentTimeMillis() - 259200000, incidentLocation = "Surabaya", description = "Meninggal dunia", estimatedAmount = 50000000.0, bankAccountInfo = "BNI 1122334455"),
        Claim(claimId = "c4", claimNumber = "CLM-20231013-ASDF", userId = "nasabah1", userName = "Nasabah Satu", policyNumber = "POL-004", claimType = "Kendaraan", status = "Disetujui", incidentDate = System.currentTimeMillis() - 345600000, incidentLocation = "Semarang", description = "Kaca pecah", estimatedAmount = 1500000.0, bankAccountInfo = "BRI 5566778899"),
        Claim(claimId = "c5", claimNumber = "CLM-20231014-ZXCV", userId = "nasabah2", userName = "Nasabah Dua", policyNumber = "POL-005", claimType = "Kesehatan", status = "Ditolak", incidentDate = System.currentTimeMillis() - 432000000, incidentLocation = "Medan", description = "Rawat jalan biasa", estimatedAmount = 500000.0, bankAccountInfo = "BSI 9988776655")
    )
    
    private val historyList = mutableListOf<ClaimStatusHistory>()
    private val claimsFlow = MutableStateFlow(claimsList.toList())
    private val historyFlow = MutableStateFlow(historyList.toList())

    override suspend fun createClaim(claim: Claim): Result<String> {
        val newClaim = claim.copy(claimId = UUID.randomUUID().toString(), createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
        claimsList.add(newClaim)
        claimsFlow.value = claimsList.toList()
        return Result.success(newClaim.claimId)
    }

    override fun getClaimsByUserId(userId: String): Flow<List<Claim>> {
        return claimsFlow.map { list -> list.filter { it.userId == userId }.sortedByDescending { it.createdAt } }
    }

    override fun getAllClaims(): Flow<List<Claim>> {
        return claimsFlow.map { list -> list.sortedByDescending { it.createdAt } }
    }

    override fun getClaimById(claimId: String): Flow<Claim?> {
        return claimsFlow.map { list -> list.find { it.claimId == claimId } }
    }

    override suspend fun updateClaimStatus(
        claimId: String,
        newStatus: String,
        officerId: String,
        officerName: String,
        officerNote: String
    ): Result<Unit> {
        val index = claimsList.indexOfFirst { it.claimId == claimId }
        if (index != -1) {
            val updated = claimsList[index].copy(
                status = newStatus, 
                officerId = officerId, 
                officerName = officerName, 
                officerNote = officerNote, 
                updatedAt = System.currentTimeMillis()
            )
            claimsList[index] = updated
            claimsFlow.value = claimsList.toList()
            return Result.success(Unit)
        }
        return Result.failure(Exception("Claim not found"))
    }

    override fun getClaimsByStatus(status: String): Flow<List<Claim>> {
        return claimsFlow.map { list -> list.filter { it.status == status } }
    }

    override fun getClaimStatusHistory(claimId: String): Flow<List<ClaimStatusHistory>> {
        return historyFlow.map { list -> list.filter { it.claimId == claimId }.sortedByDescending { it.createdAt } }
    }

    override suspend fun addClaimStatusHistory(history: ClaimStatusHistory): Result<Unit> {
        val newHistory = history.copy(historyId = UUID.randomUUID().toString(), createdAt = System.currentTimeMillis())
        historyList.add(newHistory)
        historyFlow.value = historyList.toList()
        return Result.success(Unit)
    }
}
