package org.umn.multimedianusantaraclinic.ui.screen.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.UserProfile
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class AccountManagementVM @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _profiles = MutableStateFlow<List<UserProfile>>(emptyList())
    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _successMessage = MutableStateFlow<String?>(null)

    init {
        loadAccounts()
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val supabaseUsers = authRepository.getAllUsersFromSupabase()
                if (supabaseUsers.isNotEmpty()) {
                    _profiles.value = supabaseUsers
                } else {
                    val localUsers = authRepository.observeAllUserProfiles().first()
                    _profiles.value = localUsers
                }
            } catch (_: Exception) {
                val localUsers = authRepository.observeAllUserProfiles().first()
                _profiles.value = localUsers
            } finally {
                _isLoading.value = false
            }
        }
    }

    val uiState: StateFlow<AccountManagementUIState> = combine(
        _profiles,
        _searchQuery,
        _isLoading,
        _errorMessage,
        _successMessage
    ) { profiles, query, isLoading, errorMessage, successMessage ->
        val summaries = profiles.map { profile ->
            val auth = profile.auth
            val studentInfo = profile.studentInfo

            val roleLabel = when {
                auth.role.equals("Staff", ignoreCase = true) -> "Staff"
                !studentInfo?.major.isNullOrBlank() -> "${studentInfo.major} Student"
                else -> auth.role.ifBlank { "User" }
            }

            val avatar = auth.pendingAvatarUri?.takeIf { it.isNotBlank() }
                ?: auth.avatarUrl?.takeIf { it.isNotBlank() }

            AccountSummaryItem(
                userId = auth.id,
                fullName = auth.name.ifBlank { "Unnamed User" },
                email = auth.email,
                roleDisplay = roleLabel,
                avatarModel = avatar
            )
        }

        AccountManagementUIState(
            accounts = summaries,
            searchQuery = query,
            isLoading = isLoading,
            errorMessage = errorMessage,
            successMessage = successMessage,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccountManagementUIState(onEvent = ::onEvent)
    )

    private fun onEvent(event: AccountManagementEvent) {
        when (event) {
            is AccountManagementEvent.SearchQueryChanged -> {
                _searchQuery.value = event.query
            }
            is AccountManagementEvent.UpdateEmail -> {
                viewModelScope.launch {
                    _isLoading.value = true
                    _errorMessage.value = null
                    try {
                        authRepository.updateAccountInfo(event.userId, event.newEmail)
                        _successMessage.value = "Email updated successfully"
                        loadAccounts()
                    } catch (e: Exception) {
                        _errorMessage.value = e.message ?: "Failed to update email"
                        _isLoading.value = false
                    }
                }
            }
            is AccountManagementEvent.ChangePassword -> {
                viewModelScope.launch {
                    _isLoading.value = true
                    _errorMessage.value = null
                    try {
                        authRepository.updateAccountPassword(event.userId, event.newPassword)
                        _successMessage.value = "Password updated successfully"
                    } catch (e: Exception) {
                        _errorMessage.value = e.message ?: "Failed to update password"
                    } finally {
                        _isLoading.value = false
                    }
                }
            }
            is AccountManagementEvent.DeleteAccount -> {
                viewModelScope.launch {
                    _isLoading.value = true
                    _errorMessage.value = null
                    try {
                        authRepository.deleteAccount(event.userId)
                        _profiles.value = _profiles.value.filterNot { it.auth.id == event.userId }
                        _successMessage.value = "Account deleted successfully"
                    } catch (e: Exception) {
                        _errorMessage.value = e.message ?: "Failed to delete account"
                    } finally {
                        _isLoading.value = false
                    }
                }
            }
            is AccountManagementEvent.ClearMessages -> {
                _errorMessage.value = null
                _successMessage.value = null
            }
            is AccountManagementEvent.Refresh -> {
                loadAccounts()
            }
        }
    }
}
