package org.umn.multimedianusantaraclinic.ui.screen.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class AccountDetailVM @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId: String = savedStateHandle.get<String>("userId").orEmpty()

    private val _uiState = MutableStateFlow(AccountDetailUIState(userId = userId, onEvent = ::onEvent))
    val uiState: StateFlow<AccountDetailUIState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            val profile = authRepository.getUserProfileById(userId)
            if (profile != null) {
                val auth = profile.auth
                val studentInfo = profile.studentInfo
                val roleLabel = when {
                    auth.role.equals("Staff", ignoreCase = true) -> "Staff"
                    !studentInfo?.major.isNullOrBlank() -> "${studentInfo.major} Student"
                    else -> auth.role.ifBlank { "User" }
                }

                _uiState.update {
                    it.copy(
                        fullName = auth.name,
                        email = auth.email,
                        newEmailInput = auth.email,
                        roleDisplay = roleLabel
                    )
                }
            }
        }
    }

    private fun onEvent(event: AccountDetailEvent) {
        when (event) {
            is AccountDetailEvent.EmailChanged -> _uiState.update { it.copy(newEmailInput = event.email) }
            is AccountDetailEvent.PasswordChanged -> _uiState.update { it.copy(newPasswordInput = event.password) }
            AccountDetailEvent.SaveChanges -> saveChanges()
            AccountDetailEvent.DeleteAccount -> deleteAccount()
            AccountDetailEvent.SnackbarDismissed -> _uiState.update { it.copy(snackbarMessage = null) }
        }
    }

    private fun saveChanges() {
        val state = _uiState.value
        if (state.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                if (state.newEmailInput.isNotBlank() && state.newEmailInput != state.email) {
                    authRepository.updateAccountInfo(userId, state.newEmailInput)
                }
                _uiState.update {
                    it.copy(
                        email = state.newEmailInput,
                        isSaving = false,
                        snackbarMessage = "Account updated successfully"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        snackbarMessage = e.message ?: "Failed to update account"
                    )
                }
            }
        }
    }

    private fun deleteAccount() {
        viewModelScope.launch {
            try {
                authRepository.deleteAccount(userId)
                _uiState.update { it.copy(isDeleted = true, snackbarMessage = "Account deleted successfully") }
            } catch (e: Exception) {
                _uiState.update { it.copy(snackbarMessage = e.message ?: "Failed to delete account") }
            }
        }
    }
}
