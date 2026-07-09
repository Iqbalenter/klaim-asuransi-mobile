package com.example.data.firebase

import com.example.data.model.User
import com.example.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository : AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Akun tidak ditemukan")
            val doc = firestore.collection("users").document(uid).get().await()
            val user = doc.toObject(User::class.java)
                ?: throw Exception("Data pengguna tidak ditemukan")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: String
    ): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Gagal membuat akun")

            val user = User(
                uid = uid,
                fullName = fullName,
                email = email,
                phone = phone,
                role = role,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Simpan profil ke Firestore. Snapshot listener di getCurrentUser()
            // akan otomatis mendeteksi dokumen baru ini dan mengarahkan ke dashboard.
            firestore.collection("users").document(uid).set(user).await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        auth.signOut()
    }

    /**
     * Mengembalikan Flow<User?> yang sepenuhnya reaktif menggunakan kombinasi:
     *   - FirebaseAuth.AuthStateListener  → mendeteksi login/logout
     *   - Firestore addSnapshotListener   → mendeteksi perubahan dokumen user
     *
     * Kenapa menggunakan snapshot listener dan bukan one-time get?
     *
     * Masalah lama (one-time get):
     *   Saat REGISTER, urutan kejadiannya:
     *     1. createUserWithEmailAndPassword() selesai → AuthStateListener langsung terpicu
     *     2. one-time get dijalankan → dokumen Firestore BELUM ADA saat itu
     *        (masih menunggu firestore.set() di fungsi register)
     *     3. emit null → currentUser tetap null → user stuck di halaman register
     *
     * Solusi (snapshot listener):
     *   Dengan snapshot listener, listener Firestore tetap aktif menunggu.
     *   Begitu dokumen user selesai dibuat oleh firestore.set(), listener ini
     *   langsung terpicu → emit User → app navigasi ke dashboard secara otomatis.
     */
    override fun getCurrentUser(): Flow<User?> = callbackFlow {
        var userDocListener: ListenerRegistration? = null

        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            // Hapus snapshot listener lama saat auth state berubah
            userDocListener?.remove()
            userDocListener = null

            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                // Pasang snapshot listener pada dokumen profil user.
                // Akan otomatis terpicu saat:
                //   - Pertama dipasang (baca langsung dari Firestore)
                //   - Dokumen baru dibuat (kasus register)
                //   - Dokumen diupdate (kasus edit profil)
                userDocListener = firestore.collection("users")
                    .document(firebaseUser.uid)
                    .addSnapshotListener { doc, error ->
                        if (error != null) {
                            // Error network atau permission — emit null agar tidak stuck
                            trySend(null)
                            return@addSnapshotListener
                        }
                        // Emit user jika dokumen ada, null jika dokumen belum ada
                        trySend(doc?.toObject(User::class.java))
                    }
            } else {
                // User belum login atau sudah logout
                trySend(null)
            }
        }

        auth.addAuthStateListener(authStateListener)

        // Bersihkan kedua listener saat Flow selesai (ViewModel di-clear)
        awaitClose {
            auth.removeAuthStateListener(authStateListener)
            userDocListener?.remove()
        }
    }

    override suspend fun getCurrentUserRole(): String? {
        val uid = auth.currentUser?.uid ?: return null
        val doc = firestore.collection("users").document(uid).get().await()
        return doc.getString("role")
    }
}
