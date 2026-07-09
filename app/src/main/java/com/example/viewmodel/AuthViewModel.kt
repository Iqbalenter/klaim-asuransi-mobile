package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.User
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                _currentUser.value = user
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _error.value = "Email dan kata sandi wajib diisi"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.login(email, pass)
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Gagal masuk"
            }
            _isLoading.value = false
        }
    }

    fun register(fullName: String, email: String, phone: String, pass: String, confirmPass: String, role: String) {
        if (fullName.isBlank() || email.isBlank() || phone.isBlank() || pass.isBlank()) {
            _error.value = "Semua field wajib diisi"
            return
        }
        if (pass != confirmPass) {
            _error.value = "Konfirmasi kata sandi tidak sesuai"
            return
        }
        if (pass.length < 6) {
            _error.value = "Kata sandi minimal 6 karakter"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.register(fullName, email, phone, pass, role)
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message ?: "Gagal mendaftar"
            }
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
