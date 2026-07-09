package com.example.utils

import com.example.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Utility untuk membuat akun demo (nasabah & petugas) secara manual ke Firebase.
 *
 * Alur untuk setiap akun:
 *   1. Buat akun di Firebase Authentication
 *   2. Simpan profil user ke Firestore collection "users"
 *   3. Sign out
 *
 * Karena Firebase Auth hanya bisa login satu akun pada satu waktu,
 * kedua akun dibuat secara berurutan, lalu session diakhiri.
 */
object DataSeeder {

    // ── Kredensial akun demo ───────────────────────────────────────────────
    val NASABAH_EMAIL    = "nasabah@klaim.com"
    val NASABAH_PASSWORD = "nasabah123"
    val NASABAH_NAME     = "Budi Santoso"
    val NASABAH_PHONE    = "08123456789"

    val PETUGAS_EMAIL    = "petugas@klaim.com"
    val PETUGAS_PASSWORD = "petugas123"
    val PETUGAS_NAME     = "Ahmad Hakim"
    val PETUGAS_PHONE    = "08198765432"
    // ──────────────────────────────────────────────────────────────────────

    private val auth      = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    data class SeedResult(
        val nasabahOk: Boolean,
        val nasabahMsg: String,
        val petugasOk: Boolean,
        val petugasMsg: String
    )

    /**
     * Buat kedua akun demo. Return [SeedResult] dengan status masing-masing.
     * Fungsi ini suspend — panggil dari coroutine / ViewModel.
     */
    suspend fun seedAll(): SeedResult {
        val (nasabahOk, nasabahMsg) = createAccount(
            fullName = NASABAH_NAME,
            email    = NASABAH_EMAIL,
            phone    = NASABAH_PHONE,
            password = NASABAH_PASSWORD,
            role     = "nasabah"
        )

        val (petugasOk, petugasMsg) = createAccount(
            fullName = PETUGAS_NAME,
            email    = PETUGAS_EMAIL,
            phone    = PETUGAS_PHONE,
            password = PETUGAS_PASSWORD,
            role     = "petugas"
        )

        // Pastikan tidak ada session yang tersisa setelah seeding
        auth.signOut()

        return SeedResult(nasabahOk, nasabahMsg, petugasOk, petugasMsg)
    }

    // ── Private helper ─────────────────────────────────────────────────────

    private suspend fun createAccount(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: String
    ): Pair<Boolean, String> {
        return try {
            // Langkah 1: Buat akun Firebase Auth
            val authResult = auth
                .createUserWithEmailAndPassword(email, password)
                .await()

            val uid = authResult.user?.uid
                ?: return Pair(false, "[$role] Gagal mendapatkan UID setelah buat akun")

            // Langkah 2: Simpan profil ke Firestore
            val user = User(
                uid       = uid,
                fullName  = fullName,
                email     = email,
                phone     = phone,
                role      = role,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            firestore.collection("users").document(uid).set(user).await()

            // Langkah 3: Sign out sebelum buat akun berikutnya
            auth.signOut()

            Pair(true, "[$role] Akun '$email' berhasil dibuat")
        } catch (e: Exception) {
            // Jika akun sudah ada, abaikan dan anggap sukses
            auth.signOut()
            if (e.message?.contains("email address is already in use") == true) {
                Pair(true, "[$role] Akun '$email' sudah ada — dilewati")
            } else {
                Pair(false, "[$role] Gagal: ${e.message}")
            }
        }
    }
}
