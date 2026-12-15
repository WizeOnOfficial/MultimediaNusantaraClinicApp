package org.umn.multimedianusantaraclinic.ui.screen.admin

sealed interface AccountDetailEvent {
    data class EmailChanged(val email: String) : AccountDetailEvent
    data class PasswordChanged(val password: String) : AccountDetailEvent
    data object SaveChanges : AccountDetailEvent
    data object DeleteAccount : AccountDetailEvent
    data object SnackbarDismissed : AccountDetailEvent
}

data class AccountDetailUIState(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val roleDisplay: String = "",
    val newEmailInput: String = "",
    val newPasswordInput: String = "",
    val isSaving: Boolean = false,
    val isDeleted: Boolean = false,
    val snackbarMessage: String? = null,
    val onEvent: (AccountDetailEvent) -> Unit = {}
)
