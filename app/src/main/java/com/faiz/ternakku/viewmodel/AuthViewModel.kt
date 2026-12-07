package com.faiz.ternakku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faiz.ternakku.data.local.TokenManager
import com.faiz.ternakku.data.model.LoginRequest
import com.faiz.ternakku.data.model.RegisterRequest
import com.faiz.ternakku.data.repository.AuthRepository
import com.faiz.ternakku.data.repository.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val message: String? = null) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val normalizedEmail = email.trim()
        when {
            normalizedEmail.isBlank() || password.isBlank() -> {
                _uiState.value = AuthUiState.Error("Email dan password wajib diisi")
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() -> {
                _uiState.value = AuthUiState.Error("Format email tidak valid")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                when (val result = withContext(Dispatchers.IO) {
                    authRepository.login(LoginRequest(normalizedEmail, password))
                }) {
                    is Result.Success -> {
                        tokenManager.saveToken(result.data.token)
                        tokenManager.saveUsername(result.data.user.username)
                        _uiState.value = AuthUiState.Success(result.data.message)
                    }
                    is Result.Error -> _uiState.value = AuthUiState.Error(result.message)
                    Result.Unauthorized -> _uiState.value =
                        AuthUiState.Error("Email atau password tidak valid")
                    Result.Loading -> _uiState.value = AuthUiState.Loading
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: IOException) {
                _uiState.value = AuthUiState.Error("Tidak dapat terhubung ke server")
            } catch (_: Exception) {
                _uiState.value = AuthUiState.Error("Terjadi kesalahan. Silakan coba lagi.")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val normalizedEmail = email.trim()
        when {
            username.length < 3 -> {
                _uiState.value = AuthUiState.Error("Username minimal 3 karakter")
                return
            }
            username.any { it.isWhitespace() } -> {
                _uiState.value = AuthUiState.Error("Username tidak boleh mengandung spasi")
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() -> {
                _uiState.value = AuthUiState.Error("Format email tidak valid")
                return
            }
            password.length < 8 -> {
                _uiState.value = AuthUiState.Error("Kata sandi minimal 8 karakter")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = withContext(Dispatchers.IO) { authRepository.register(
                RegisterRequest(username, normalizedEmail, password)
            ) }) {
                is Result.Success -> _uiState.value =
                    AuthUiState.Success("Registrasi berhasil, silakan login")
                is Result.Error -> _uiState.value = AuthUiState.Error(result.message)
                Result.Unauthorized -> _uiState.value = AuthUiState.Error("Akses tidak diizinkan")
                Result.Loading -> _uiState.value = AuthUiState.Loading
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
