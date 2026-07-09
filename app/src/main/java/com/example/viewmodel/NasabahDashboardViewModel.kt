package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Claim
import com.example.data.repository.ClaimRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NasabahDashboardViewModel(
    private val claimRepository: ClaimRepository,
    private val userId: String
) : ViewModel() {

    private val _recentClaims = MutableStateFlow<List<Claim>>(emptyList())
    val recentClaims: StateFlow<List<Claim>> = _recentClaims.asStateFlow()

    private val _stats = MutableStateFlow(mapOf<String, Int>())
    val stats: StateFlow<Map<String, Int>> = _stats.asStateFlow()

    init {
        viewModelScope.launch {
            claimRepository.getClaimsByUserId(userId).collect { claims ->
                _recentClaims.value = claims.take(5)
                val statusMap = claims.groupBy { it.status }.mapValues { it.value.size }
                _stats.value = statusMap
            }
        }
    }
}
