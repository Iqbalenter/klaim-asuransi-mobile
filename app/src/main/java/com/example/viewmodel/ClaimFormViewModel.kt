package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Claim
import com.example.data.model.ClaimStatusHistory
import com.example.data.repository.ClaimRepository
import com.example.utils.ClaimNumberGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClaimFormViewModel(
    private val claimRepository: ClaimRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _createdClaimId = MutableStateFlow<String?>(null)
    val createdClaimId: StateFlow<String?> = _createdClaimId.asStateFlow()

    fun submitClaim(
        userId: String,
        userName: String,
        policyNumber: String,
        claimType: String,
        incidentDate: Long,
        incidentLocation: String,
        description: String,
        estimatedAmountStr: String,
        bankAccountInfo: String
    ) {
        val estimatedAmount = estimatedAmountStr.toDoubleOrNull()
        if (policyNumber.isBlank() || claimType.isBlank() || incidentDate == 0L || incidentLocation.isBlank() || description.length < 20 || estimatedAmount == null || bankAccountInfo.isBlank()) {
            _error.value = "Mohon lengkapi semua data dengan benar. Deskripsi minimal 20 karakter."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val claim = Claim(
                claimNumber = ClaimNumberGenerator.generateClaimNumber(),
                userId = userId,
                userName = userName,
                policyNumber = policyNumber,
                claimType = claimType,
                incidentDate = incidentDate,
                incidentLocation = incidentLocation,
                description = description,
                estimatedAmount = estimatedAmount,
                bankAccountInfo = bankAccountInfo,
                status = "Diajukan"
            )

            val result = claimRepository.createClaim(claim)
            result.onSuccess { claimId ->
                claimRepository.addClaimStatusHistory(
                    ClaimStatusHistory(
                        claimId = claimId,
                        status = "Diajukan",
                        note = "Klaim baru diajukan",
                        changedBy = userId,
                        changedByName = userName,
                        changedByRole = "nasabah"
                    )
                )
                _createdClaimId.value = claimId
            }.onFailure {
                _error.value = it.message ?: "Terjadi kesalahan saat mengajukan klaim"
            }
            
            _isLoading.value = false
        }
    }
    
    fun clearError() { _error.value = null }
}
