package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DocumentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Representasi dokumen yang sudah dipilih user tapi belum dikirim ke Firestore.
 * Disimpan sementara di memori hingga user menekan "Kirim Pengajuan Klaim".
 */
data class PendingDocument(
    val id: String = System.currentTimeMillis().toString(),
    val documentType: String,
    val fileName: String,
    val mimeType: String,
    val base64Data: String,
    val fileSizeKb: Int
)

class UploadDocumentViewModel(
    private val documentRepository: DocumentRepository,
    private val claimId: String
) : ViewModel() {

    // Daftar dokumen yang sudah dipilih user — disimpan sementara di memori (belum ke Firestore)
    private val _pendingDocuments = MutableStateFlow<List<PendingDocument>>(emptyList())
    val pendingDocuments: StateFlow<List<PendingDocument>> = _pendingDocuments.asStateFlow()

    // State loading saat proses submit semua dokumen ke Firestore
    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    // State sukses: true saat semua dokumen berhasil dikirim
    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /**
     * Tambah dokumen ke antrian lokal. Tidak ada koneksi ke Firestore di sini.
     */
    fun addPendingDocument(
        documentType: String,
        fileName: String,
        mimeType: String,
        base64Data: String,
        fileSizeKb: Int
    ) {
        val doc = PendingDocument(
            documentType = documentType,
            fileName = fileName,
            mimeType = mimeType,
            base64Data = base64Data,
            fileSizeKb = fileSizeKb
        )
        _pendingDocuments.value = _pendingDocuments.value + doc
    }

    /**
     * Hapus dokumen dari antrian lokal berdasarkan id-nya.
     */
    fun removePendingDocument(docId: String) {
        _pendingDocuments.value = _pendingDocuments.value.filter { it.id != docId }
    }

    /**
     * Upload semua dokumen yang ada di antrian lokal ke Firestore sekaligus.
     * Dipanggil saat user menekan tombol "Kirim Pengajuan Klaim".
     */
    fun submitAll(userId: String) {
        val docs = _pendingDocuments.value
        if (docs.isEmpty()) {
            _error.value = "Belum ada dokumen yang dipilih."
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            _error.value = null

            var hasError = false
            for (doc in docs) {
                val result = documentRepository.uploadDocumentAsBase64(
                    claimId = claimId,
                    userId = userId,
                    documentType = doc.documentType,
                    fileName = doc.fileName,
                    mimeType = doc.mimeType,
                    base64Data = doc.base64Data,
                    fileSizeKb = doc.fileSizeKb
                )
                if (result.isFailure) {
                    _error.value = "Gagal mengunggah \"${doc.fileName}\": ${result.exceptionOrNull()?.message}"
                    hasError = true
                    break
                }
            }

            _isSubmitting.value = false
            if (!hasError) {
                _submitSuccess.value = true
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
