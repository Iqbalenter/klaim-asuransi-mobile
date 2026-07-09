package com.example.data.mock

import com.example.data.model.User
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class FakeAuthRepository : AuthRepository {
    private val users = mutableListOf<User>(
        User(uid = "nasabah1", fullName = "Nasabah Satu", email = "nasabah1@example.com", phone = "08123456789", role = "nasabah"),
        User(uid = "nasabah2", fullName = "Nasabah Dua", email = "nasabah2@example.com", phone = "08123456780", role = "nasabah"),
        User(uid = "petugas1", fullName = "Petugas Satu", email = "petugas@example.com", phone = "08123456781", role = "petugas")
    )

    private val currentUser = MutableStateFlow<User?>(null)
    
    // Simulate passwords for mock
    private val mockPasswords = mutableMapOf(
        "nasabah1@example.com" to "123456",
        "nasabah2@example.com" to "123456",
        "petugas@example.com" to "123456"
    )

    override suspend fun login(email: String, password: String): Result<User> {
        val user = users.find { it.email == email }
        return if (user != null && mockPasswords[email] == password) {
            currentUser.value = user
            Result.success(user)
        } else {
            Result.failure(Exception("Email atau kata sandi tidak sesuai."))
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: String
    ): Result<User> {
        if (users.any { it.email == email }) {
            return Result.failure(Exception("Email sudah digunakan."))
        }
        val newUser = User(
            uid = UUID.randomUUID().toString(),
            fullName = fullName,
            email = email,
            phone = phone,
            role = role
        )
        users.add(newUser)
        mockPasswords[email] = password
        currentUser.value = newUser
        return Result.success(newUser)
    }

    override suspend fun logout() {
        currentUser.value = null
    }

    override fun getCurrentUser(): Flow<User?> = currentUser.asStateFlow()

    override suspend fun getCurrentUserRole(): String? {
        return currentUser.value?.role
    }
}
