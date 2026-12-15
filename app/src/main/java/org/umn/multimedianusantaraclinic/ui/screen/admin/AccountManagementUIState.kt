package org.umn.multimedianusantaraclinic.ui.screen.admin

data class AccountSummaryItem(
    val userId: String,
    val fullName: String,
    val email: String,
    val roleDisplay: String,
    val avatarModel: Any? = null
)

sealed interface AccountManagementEvent {
    data class SearchQueryChanged(val query: String) : AccountManagementEvent
    data class UpdateEmail(val userId: String, val newEmail: String) : AccountManagementEvent
    data class ChangePassword(val userId: String, val newPassword: String) : AccountManagementEvent
    data class DeleteAccount(val userId: String) : AccountManagementEvent
    data object ClearMessages : AccountManagementEvent
    data object Refresh : AccountManagementEvent
}

data class AccountManagementUIState(
    val accounts: List<AccountSummaryItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val onEvent: (AccountManagementEvent) -> Unit = {}
) {
    val filteredAccounts: List<AccountSummaryItem>
        get() = if (searchQuery.isBlank()) accounts
        else accounts.filter {
            it.fullName.contains(searchQuery, ignoreCase = true) ||
                    it.email.contains(searchQuery, ignoreCase = true) ||
                    it.roleDisplay.contains(searchQuery, ignoreCase = true)
        }
}
