package org.umn.multimedianusantaraclinic.ui.screen.auth

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import java.io.IOException
import java.nio.channels.UnresolvedAddressException
import javax.inject.Inject

@HiltViewModel
class SignUpVM @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUIState())
    val uiState: StateFlow<SignUpUIState> = _uiState.asStateFlow()

    fun signUp(email: String, password: String, confirmPassword: String) {
        val trimmedEmail = email.trim()

        val emailError = SignInValidator.email(email)
        val passwordError = SignInValidator.password(password)
        val confirmError = SignInValidator.confirm(password, confirmPassword)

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
                            info = "Registration success. Please check your email for confirmation."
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

    private fun Throwable.toReadableMessage(): String = when {
        this is IOException ||
                this.cause is IOException ||
                this is HttpRequestException ||
                this is UnresolvedAddressException ->
            "No internet. Please make sure you are connected and try again."

        this is RestException -> when {
            message?.contains("User already registered", ignoreCase = true) == true ->
                "Email already registered."
            message?.contains("Password should be at least", ignoreCase = true) == true ->
                "Password minimum of 8 characters."
            else -> "Failed registering account. Please try again later."
        }

        else -> "An error occurred. Please try again later"
    }
}