package org.umn.multimedianusantaraclinic.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import org.umn.multimedianusantaraclinic.data.repository.UserPreferencesRepository
import javax.inject.Inject

@HiltViewModel
class SettingsVM @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _transient = MutableStateFlow(SettingsTransientState())

    val uiState: StateFlow<SettingsUIState> = combine(
        userPreferencesRepository.generalNotificationsEnabled,
        userPreferencesRepository.isDarkTheme,
        _transient
    ) { generalNotifications, darkTheme, transient ->
        SettingsUIState(
            generalNotificationsEnabled = generalNotifications,
            isDarkTheme = darkTheme,
            showAboutDialog = transient.showAboutDialog,
            showSignOutDialog = transient.showSignOutDialog,
            isSigningOut = transient.isSigningOut,
            isSignedOut = transient.isSignedOut,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUIState(onEvent = ::onEvent)
    )

    private fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.GeneralNotificationsToggled -> {
                viewModelScope.launch {
                    userPreferencesRepository.setGeneralNotificationsEnabled(event.enabled)
                    val messaging = FirebaseMessaging.getInstance()
                    if (event.enabled) {
                        messaging.subscribeToTopic(TOPIC_GENERAL_ANNOUNCEMENTS)
                    } else {
                        messaging.unsubscribeFromTopic(TOPIC_GENERAL_ANNOUNCEMENTS)
                    }
                }
            }

            is SettingsEvent.DarkThemeToggled -> {
                viewModelScope.launch {
                    userPreferencesRepository.setDarkTheme(event.enabled)
                }
            }

            SettingsEvent.OpenAboutDialog -> {
                _transient.update { it.copy(showAboutDialog = true) }
            }

            SettingsEvent.DismissAboutDialog -> {
                _transient.update { it.copy(showAboutDialog = false) }
            }

            SettingsEvent.RequestSignOut -> {
                _transient.update { it.copy(showSignOutDialog = true) }
            }

            SettingsEvent.DismissSignOutDialog -> {
                _transient.update { it.copy(showSignOutDialog = false) }
            }

            SettingsEvent.ConfirmSignOut -> signOut()
        }
    }

    private fun signOut() {
        if (_transient.value.isSigningOut) return
        viewModelScope.launch {
            _transient.update { it.copy(isSigningOut = true, showSignOutDialog = false) }
            try {
                authRepository.signOut()
                _transient.update { it.copy(isSigningOut = false, isSignedOut = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _transient.update { it.copy(isSigningOut = false, isSignedOut = true) }
            }
        }
    }

    private data class SettingsTransientState(
        val showAboutDialog: Boolean = false,
        val showSignOutDialog: Boolean = false,
        val isSigningOut: Boolean = false,
        val isSignedOut: Boolean = false
    )

    companion object {
        const val TOPIC_GENERAL_ANNOUNCEMENTS = "general_announcements"
    }
}