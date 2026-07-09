package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClaimDocument
import com.example.data.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UploadDocumentViewModel(
    private val documentRepository: DocumentRepository,
    private val claimId: String
) : ViewModel() {

    private val _documents = MutableStateFlow<List<ClaimDocument>>(emptyList())
    val documents: StateFlow<List<ClaimDocument>> = _documents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            documentRepository.getDocumentsByClaimId(claimId).collect { docs ->
                _documents.value = docs
            }
        }
    }

    fun uploadDocument(
        userId: String,
        documentType: String,
        fileName: String,
        mimeType: String,
        base64Data: String,
        fileSizeKb: Int
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = documentRepository.uploadDocumentAsBase64(
                claimId, userId, documentType, fileName, mimeType, base64Data, fileSizeKb
            )
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Gagal mengunggah dokumen"
            }
            _isLoading.value = false
        }
    }
    
    fun clearError() { _error.value = null }
}
