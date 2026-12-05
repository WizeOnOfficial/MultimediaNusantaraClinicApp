package org.umn.multimedianusantaraclinic.ui.screen.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.remote.toMessage
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class SignInVM @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUIState())
    val uiState: StateFlow<SignInUIState> = _uiState.asStateFlow()

    val currentUser: StateFlow<Auth?> = repo.currentAuth
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    fun signIn(email: String, password: String) {
        val emailError = SignInValidator.email(email)
        val passwordError = if (password.isEmpty()) "Password is required" else null
        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, error = null)
            }
            return
        }
        launchAuth { repo.signIn(email.trim(), password) }
    }

    fun signUp(email: String, password: String, confirm: String) {
        val emailError = SignInValidator.email(email)
        val passwordError = SignInValidator.password(password)
        val confirmError = SignInValidator.confirm(password, confirm)
        if (emailError != null || passwordError != null || confirmError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    error = null
                )
            }
            return
        }
        launchAuth {
            val hasSession = repo.signUp(email.trim(), password)
            if (!hasSession) {
                _uiState.update {
                    it.copy(info = "Account created. Check your email to confirm it, then sign in.")
                }
            }
        }
    }

    fun signOut() {
        launchAuth { repo.signOut() }
    }

    /** Called when the user edits a field, so an old error does not stay on screen. */
    fun clearMessages() {
        _uiState.update {
            it.copy(
                error = null, info = null,
                emailError = null, passwordError = null, confirmError = null
            )
        }
    }

    private fun launchAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, info = null) }
            try {
                block()
            } catch (e: CancellationException) {
                throw e // never swallow coroutine cancellation
            } catch (e: Exception) {
                // Log only the type: never log tokens, passwords, or full responses
                Log.w("AuthViewModel", "Auth call failed: ${e::class.simpleName}")
                _uiState.update { it.copy(error = e.toMessage()) }
            }
            _uiState.update { it.copy(loading = false) }
        }
    }
}