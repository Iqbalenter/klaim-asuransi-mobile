package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClaimStatusHistory
import com.example.data.repository.ClaimRepository
import com.example.data.repository.DocumentRepository
import com.example.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClaimVerificationViewModel(
    private val claimRepository: ClaimRepository,
    private val documentRepository: DocumentRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun updateDocumentStatus(documentId: String, status: String, note: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = documentRepository.updateDocumentVerificationStatus(documentId, status, note)
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Gagal memperbarui dokumen"
            }
            _isLoading.value = false
        }
    }

    fun updateClaimStatus(
        claimId: String, 
        userId: String,
        newStatus: String, 
        officerId: String, 
        officerName: String, 
        officerNote: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = claimRepository.updateClaimStatus(claimId, newStatus, officerId, officerName, officerNote)
            if (result.isSuccess) {
                claimRepository.addClaimStatusHistory(
                    ClaimStatusHistory(
                        claimId = claimId,
                        status = newStatus,
                        note = officerNote,
                        changedBy = officerId,
                        changedByName = officerName,
                        changedByRole = "petugas"
                    )
                )
                
                notificationRepository.createNotification(
                    userId = userId,
                    claimId = claimId,
                    title = "Status Klaim Berubah",
                    message = "Klaim Anda sekarang berstatus: $newStatus"
                )
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Gagal memperbarui status"
            }
            
            _isLoading.value = false
        }
    }
    
    fun clearError() { _error.value = null }
}
