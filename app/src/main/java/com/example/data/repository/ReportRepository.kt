package com.example.data.repository

import com.example.data.model.Claim
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun getTotalClaims(): Flow<Int>
    fun getTotalClaimsByStatus(): Flow<Map<String, Int>>
    fun getTotalClaimsByType(): Flow<Map<String, Int>>
    fun getRecentClaims(): Flow<List<Claim>>
}
