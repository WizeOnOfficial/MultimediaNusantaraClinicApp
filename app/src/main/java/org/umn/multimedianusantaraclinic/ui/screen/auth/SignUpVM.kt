package org.umn.multimedianusantaraclinic.ui.screen.auth

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class SignUpVM @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUIState())
    val uiState: StateFlow<SignUpUIState> = _uiState.asStateFlow()

    fun signUp(email: String, password: String, confirmPassword: String) {
        val trimmedEmail = email.trim()

        val emailError = when {
            trimmedEmail.isEmpty() -> "Email tidak boleh kosong"
            !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Format email tidak valid"
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> "Password tidak boleh kosong"
            password.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }
        val confirmError = when {
            confirmPassword.isEmpty() -> "Konfirmasi password tidak boleh kosong"
            password != confirmPassword -> "Konfirmasi password tidak cocok"
            else -> null
        }

        if (emailError != null || passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                    error = null,
                    info = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loading = true,
                    error = null,
                    info = null,
                    emailError = null,
                    passwordError = null,
                    confirmPasswordError = null
                )
            }
            try {
                val hasSession = repo.signUp(
                    email = trimmedEmail,
                    password = password
                )
                if (hasSession) {
                    _uiState.update {
                        it.copy(
                            registeredEmail = trimmedEmail,
                            isSignUpComplete = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            info = "Registrasi berhasil! Cek email kamu untuk konfirmasi akun sebelum sign in."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("SignUpVM", "SignUp failed: ${e::class.simpleName}")
                _uiState.update { it.copy(error = e.toReadableMessage()) }
            } finally {
                _uiState.update { it.copy(loading = false) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update {
            it.copy(
                error = null,
                info = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null
            )
        }
    }

    fun consumeNavigation() {
        _uiState.update { it.copy(isSignUpComplete = false) }
    }

    private fun Throwable.toReadableMessage(): String = when (this) {
        is IOException -> "Tidak ada koneksi internet. Periksa jaringan kamu dan coba lagi."
        is RestException -> when {
            message?.contains("User already registered", ignoreCase = true) == true ->
                "Email sudah terdaftar."
            message?.contains("Password should be at least", ignoreCase = true) == true ->
                "Password minimal 8 karakter."
            else -> "Gagal mendaftarkan akun. Silakan coba lagi."
        }
        else -> "Terjadi kesalahan. Silakan coba lagi."
    }
}