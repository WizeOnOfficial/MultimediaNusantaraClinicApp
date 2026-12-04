package org.umn.multimedianusantaraclinic.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.AuthRepository

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    data class Success(val email: String) : AuthState
    data class Error(val message: String) : AuthState
}

class AuthViewModel(private val repo:   AuthRepository = AuthRepository()) : ViewModel() {
    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state = _state.asStateFlow()

    fun signIn(email: String, password: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        _state.value = try {
            repo.signIn(email, password); AuthState.Success(email)
        } catch (e: Exception) {
            AuthState.Error(e.message ?: "Login failed")
        }
    }

    fun signUp(email: String, password: String, name: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        _state.value = try {
            repo.signUp(email, password, name); AuthState.Success(email)
        } catch (e: Exception) {
            AuthState.Error(e.message ?: "Sign up failed")
        }
    }

    fun resetState() { _state.value = AuthState.Idle }
}