package com.example.utils

import com.example.data.firebase.FirebaseAuthRepository
import com.example.data.firebase.FirebaseClaimRepository
import com.example.data.firebase.FirebaseDocumentRepository
import com.example.data.firebase.FirebaseNotificationRepository
import com.example.data.firebase.FirebaseReportRepository

object DependencyProvider {
    // === PRODUCTION: Firebase ===
    // Untuk beralih kembali ke mode mock (testing tanpa internet),
    // ganti Firebase... dengan Fake... dan sesuaikan importnya.
    val authRepository = FirebaseAuthRepository()
    val claimRepository = FirebaseClaimRepository()
    val documentRepository = FirebaseDocumentRepository()
    val notificationRepository = FirebaseNotificationRepository()
    val reportRepository = FirebaseReportRepository(claimRepository)
}
