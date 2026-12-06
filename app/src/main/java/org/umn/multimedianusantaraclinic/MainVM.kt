package org.umn.multimedianusantaraclinic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import org.umn.multimedianusantaraclinic.data.repository.UserPreferencesRepository

sealed interface AppStartState {
    data object Loading : AppStartState
    data class Ready(val startDestination: String) : AppStartState
}

@HiltViewModel
class MainVM @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    authRepository: AuthRepository
) : ViewModel() {

    val startState: StateFlow<AppStartState> = combine(
        preferencesRepository.hasSeenIntro,
        authRepository.currentAuth
    ) { hasSeenIntro, currentAuth ->
        val destination = when {
            !hasSeenIntro -> Screen.Introduction.route // First launch -> Onboarding
            currentAuth != null -> Graph.Home.route    // Cached user -> Home
            else -> Graph.Auth.route
        }
        AppStartState.Ready(destination)
    }
        .take(1)
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppStartState.Loading
    )

    fun completeIntroduction() {
        viewModelScope.launch {
            preferencesRepository.setHasSeenIntro(true)
        }
    }
}