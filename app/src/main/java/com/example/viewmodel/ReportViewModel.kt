package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReportViewModel(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _totalClaims = MutableStateFlow(0)
    val totalClaims: StateFlow<Int> = _totalClaims.asStateFlow()

    private val _statusMap = MutableStateFlow<Map<String, Int>>(emptyMap())
    val statusMap: StateFlow<Map<String, Int>> = _statusMap.asStateFlow()

    private val _typeMap = MutableStateFlow<Map<String, Int>>(emptyMap())
    val typeMap: StateFlow<Map<String, Int>> = _typeMap.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                reportRepository.getTotalClaims().collect { _totalClaims.value = it }
            }
            launch {
                reportRepository.getTotalClaimsByStatus().collect { _statusMap.value = it }
            }
            launch {
                reportRepository.getTotalClaimsByType().collect { _typeMap.value = it }
            }
        }
    }
}
