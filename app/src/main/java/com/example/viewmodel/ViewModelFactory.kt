package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.*

object ViewModelFactory {
    class AuthViewModelFactory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(authRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class NasabahDashboardViewModelFactory(private val claimRepository: ClaimRepository, private val userId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NasabahDashboardViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return NasabahDashboardViewModel(claimRepository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ClaimFormViewModelFactory(private val claimRepository: ClaimRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClaimFormViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ClaimFormViewModel(claimRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class UploadDocumentViewModelFactory(private val documentRepository: DocumentRepository, private val claimId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(UploadDocumentViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return UploadDocumentViewModel(documentRepository, claimId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ClaimHistoryViewModelFactory(private val claimRepository: ClaimRepository, private val userId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClaimHistoryViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ClaimHistoryViewModel(claimRepository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ClaimDetailViewModelFactory(
        private val claimRepository: ClaimRepository,
        private val documentRepository: DocumentRepository,
        private val claimId: String
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClaimDetailViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ClaimDetailViewModel(claimRepository, documentRepository, claimId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class NotificationViewModelFactory(private val notificationRepository: NotificationRepository, private val userId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return NotificationViewModel(notificationRepository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ProfileViewModelFactory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(authRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class PetugasDashboardViewModelFactory(private val claimRepository: ClaimRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PetugasDashboardViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return PetugasDashboardViewModel(claimRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ClaimVerificationViewModelFactory(
        private val claimRepository: ClaimRepository,
        private val documentRepository: DocumentRepository,
        private val notificationRepository: NotificationRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ClaimVerificationViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ClaimVerificationViewModel(claimRepository, documentRepository, notificationRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }

    class ReportViewModelFactory(private val reportRepository: ReportRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ReportViewModel(reportRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
