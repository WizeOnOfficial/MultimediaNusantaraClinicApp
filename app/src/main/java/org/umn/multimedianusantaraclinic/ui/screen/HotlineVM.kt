package org.umn.multimedianusantaraclinic.ui.screen

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class HotlineViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(HotlineUIState())
    val uiState: StateFlow<HotlineUIState> = _uiState.asStateFlow()

    fun onShortClick() {
        _uiState.update {
            it.copy(errorMessage = "Press and hold the button to place an emergency call.")
        }
    }

    fun onLongClick() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                shouldStartBiometricAuth = true
            )
        }
    }

    fun onBiometricPromptStarted() {
        _uiState.update { it.copy(shouldStartBiometricAuth = false) }
    }

    fun onBiometricSuccess() {
        _uiState.update {
            it.copy(
                errorMessage = null,
                shouldLaunchDialer = true
            )
        }
    }

    fun onBiometricFailure(message: String) {
        _uiState.update {
            it.copy(
                errorMessage = message,
                shouldLaunchDialer = false
            )
        }
    }

    fun onDialerLaunched() {
        _uiState.update { it.copy(shouldLaunchDialer = false) }
    }
}