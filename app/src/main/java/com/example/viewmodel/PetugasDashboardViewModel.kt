package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Claim
import com.example.data.repository.ClaimRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PetugasDashboardViewModel(
    private val claimRepository: ClaimRepository
) : ViewModel() {

    private val _allClaims = MutableStateFlow<List<Claim>>(emptyList())
    
    private val _filteredClaims = MutableStateFlow<List<Claim>>(emptyList())
    val claims: StateFlow<List<Claim>> = _filteredClaims.asStateFlow()

    private val _stats = MutableStateFlow(mapOf<String, Int>())
    val stats: StateFlow<Map<String, Int>> = _stats.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _currentFilter = MutableStateFlow("Semua")
    val currentFilter: StateFlow<String> = _currentFilter.asStateFlow()

    init {
        viewModelScope.launch {
            claimRepository.getAllClaims().collect { list ->
                _allClaims.value = list
                val statusMap = list.groupBy { it.status }.mapValues { it.value.size }
                _stats.value = statusMap
                applyFilterAndSearch()
            }
        }
    }

    fun applyFilter(status: String) {
        _currentFilter.value = status
        applyFilterAndSearch()
    }
    
    fun search(query: String) {
        _searchQuery.value = query
        applyFilterAndSearch()
    }
    
    private fun applyFilterAndSearch() {
        var result = _allClaims.value
        val status = _currentFilter.value
        val query = _searchQuery.value
        
        if (status != "Semua") {
            result = result.filter { it.status.equals(status, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            result = result.filter { 
                it.claimNumber.contains(query, ignoreCase = true) || 
                it.userName.contains(query, ignoreCase = true) 
            }
        }
        _filteredClaims.value = result
    }
}
