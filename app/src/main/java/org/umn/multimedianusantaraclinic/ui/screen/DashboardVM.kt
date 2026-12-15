package org.umn.multimedianusantaraclinic.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityDetailsDao
import org.umn.multimedianusantaraclinic.data.local.auth.Auth
import org.umn.multimedianusantaraclinic.data.local.auth.AuthDao
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import org.umn.multimedianusantaraclinic.ui.screen.auth.SignUpUIState
import javax.inject.Inject

@HiltViewModel
class DashboardVM @Inject constructor(
    repo: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUIState> = repo.currentAuth
        .map { auth ->
            val isAdmin = auth?.email?.lowercase() == "admin@umn.ac.id" ||
                          auth?.role.equals("Admin", ignoreCase = true)

            val firstName = when {
                isAdmin -> "Admin"
                else -> auth?.name
                    ?.trim()
                    ?.split("\\s+".toRegex())
                    ?.firstOrNull { it.isNotBlank() }
                    ?: "Username"
            }

            DashboardUIState(
                firstName = firstName,
                isAdmin = isAdmin
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUIState()
        )
}