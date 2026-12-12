package org.umn.multimedianusantaraclinic.ui.screen

sealed interface SettingsEvent {
    data class GeneralNotificationsToggled(val enabled: Boolean) : SettingsEvent
    data class DarkThemeToggled(val enabled: Boolean) : SettingsEvent
    data object OpenAboutDialog : SettingsEvent
    data object DismissAboutDialog : SettingsEvent
    data object RequestSignOut : SettingsEvent
    data object DismissSignOutDialog : SettingsEvent
    data object ConfirmSignOut : SettingsEvent
}

data class SettingsUIState(
    val generalNotificationsEnabled: Boolean = true,
    val isDarkTheme: Boolean = false,
    val showAboutDialog: Boolean = false,
    val showSignOutDialog: Boolean = false,
    val isSigningOut: Boolean = false,
    val isSignedOut: Boolean = false,
    val onEvent: (SettingsEvent) -> Unit = {}
)
