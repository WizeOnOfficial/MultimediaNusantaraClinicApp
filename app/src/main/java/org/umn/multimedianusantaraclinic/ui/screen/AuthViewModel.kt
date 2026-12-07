package org.umn.multimedianusantaraclinic.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.AuthRepository
import org.umn.multimedianusantaraclinic.data.ProfileRepository
import org.umn.multimedianusantaraclinic.data.SetupStorage

sealed interface AuthState {
    object Idle : AuthState
    object Loading : AuthState
    data class Success(val email: String) : AuthState
    data class Error(val message: String) : AuthState
}

class AuthViewModel(private val repo:   AuthRepository = AuthRepository(),
                    private val profileRepo: ProfileRepository = ProfileRepository()
) : ViewModel() {
    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state = _state.asStateFlow()

    fun signIn(email: String, password: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        _state.value = try {
            repo.signIn(email, password)
            syncPendingSetup()
            AuthState.Success(email)
        } catch (e: Exception) {
            AuthState.Error(e.message ?: "Login failed")
        }
    }

    fun signUp(email: String, password: String, name: String) = viewModelScope.launch {
        _state.value = AuthState.Loading
        _state.value = try {
            repo.signUp(email, password, name)
            syncPendingSetup()
            AuthState.Success(email)
        } catch (e: Exception) {
            AuthState.Error(e.message ?: "Sign up failed")
        }
    }

    private suspend fun syncPendingSetup() {
        val draft = SetupStorage.load() ?: return
        try {
            profileRepo.saveSetup(draft)
            SetupStorage.clearDraft()
        } catch (e: Exception) { /* keep the draft and retry on the next login */ }
    }

    fun resetState() { _state.value = AuthState.Idle }
}