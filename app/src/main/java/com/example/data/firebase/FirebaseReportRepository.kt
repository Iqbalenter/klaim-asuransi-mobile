package com.example.data.firebase

import com.example.data.model.Claim
import com.example.data.repository.ClaimRepository
import com.example.data.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FirebaseReportRepository(private val claimRepository: ClaimRepository) : ReportRepository {
    override fun getTotalClaims(): Flow<Int> {
        return claimRepository.getAllClaims().map { it.size }
    }

    override fun getTotalClaimsByStatus(): Flow<Map<String, Int>> {
        return claimRepository.getAllClaims().map { list ->
            list.groupBy { it.status }.mapValues { it.value.size }
        }
    }

    override fun getTotalClaimsByType(): Flow<Map<String, Int>> {
        return claimRepository.getAllClaims().map { list ->
            list.groupBy { it.claimType }.mapValues { it.value.size }
        }
    }

    override fun getRecentClaims(): Flow<List<Claim>> {
        return claimRepository.getAllClaims().map { list -> list.take(5) }
    }
}
