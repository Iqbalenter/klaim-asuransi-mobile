package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Claim
import com.example.data.repository.ClaimRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClaimHistoryViewModel(
    private val claimRepository: ClaimRepository,
    private val userId: String
) : ViewModel() {

    private val _allClaims = MutableStateFlow<List<Claim>>(emptyList())
    
    private val _filteredClaims = MutableStateFlow<List<Claim>>(emptyList())
    val claims: StateFlow<List<Claim>> = _filteredClaims.asStateFlow()

    private val _currentFilter = MutableStateFlow("Semua")
    val currentFilter: StateFlow<String> = _currentFilter.asStateFlow()

    init {
        viewModelScope.launch {
            claimRepository.getClaimsByUserId(userId).collect { claimsList ->
                _allClaims.value = claimsList
                applyFilter(_currentFilter.value)
            }
        }
    }

    fun applyFilter(status: String) {
        _currentFilter.value = status
        if (status == "Semua") {
            _filteredClaims.value = _allClaims.value
        } else {
            _filteredClaims.value = _allClaims.value.filter { it.status.equals(status, ignoreCase = true) }
        }
    }
}
