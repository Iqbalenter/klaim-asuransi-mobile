package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Claim
import com.example.data.model.ClaimDocument
import com.example.data.model.ClaimStatusHistory
import com.example.data.repository.ClaimRepository
import com.example.data.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClaimDetailViewModel(
    private val claimRepository: ClaimRepository,
    private val documentRepository: DocumentRepository,
    private val claimId: String
) : ViewModel() {

    private val _claim = MutableStateFlow<Claim?>(null)
    val claim: StateFlow<Claim?> = _claim.asStateFlow()

    private val _documents = MutableStateFlow<List<ClaimDocument>>(emptyList())
    val documents: StateFlow<List<ClaimDocument>> = _documents.asStateFlow()

    private val _history = MutableStateFlow<List<ClaimStatusHistory>>(emptyList())
    val history: StateFlow<List<ClaimStatusHistory>> = _history.asStateFlow()

    init {
        viewModelScope.launch {
            launch {
                claimRepository.getClaimById(claimId).collect {
                    _claim.value = it
                }
            }
            launch {
                documentRepository.getDocumentsByClaimId(claimId).collect {
                    _documents.value = it
                }
            }
            launch {
                claimRepository.getClaimStatusHistory(claimId).collect {
                    _history.value = it
                }
            }
        }
    }
}
