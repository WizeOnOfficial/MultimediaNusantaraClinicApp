package org.umn.multimedianusantaraclinic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import org.umn.multimedianusantaraclinic.data.repository.UserPreferencesRepository

sealed interface AppStartState {
    data object Loading : AppStartState
    data class Ready(
        val startDestination: String,
        val accountSetupEmail: String? = null
    ) : AppStartState
}

@HiltViewModel
class MainVM @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    authRepository: AuthRepository
) : ViewModel() {

    val startState: StateFlow<AppStartState> = combine(
        preferencesRepository.hasSeenIntro,
        authRepository.sessionState
    ) { hasSeenIntro, session ->
        when {
            session is AuthSessionState.Initializing -> AppStartState.Loading
            !hasSeenIntro -> AppStartState.Ready(Screen.Introduction.route)
            session is AuthSessionState.Authenticated -> AppStartState.Ready(Graph.Home.route)
            session is AuthSessionState.NeedsAccountSetup ->
                AppStartState.Ready(
                    startDestination = Graph.Auth.route,
                    accountSetupEmail = session.email
                )
            else -> AppStartState.Ready(Graph.Auth.route)
        }
    }
        .filter { it !is AppStartState.Loading }
        .take(1)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppStartState.Loading
        )

    val isSessionInvalidated: StateFlow<Boolean> = authRepository.sessionState
        .map { it is AuthSessionState.Unauthenticated }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val isDarkTheme: StateFlow<Boolean> = preferencesRepository.isDarkTheme
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun completeIntroduction() {
        viewModelScope.launch {
            preferencesRepository.setHasSeenIntro(true)
        }
    }
}