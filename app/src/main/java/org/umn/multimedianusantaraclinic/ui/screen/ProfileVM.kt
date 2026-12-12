package org.umn.multimedianusantaraclinic.ui.screen

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import javax.inject.Inject

@HiltViewModel
class ProfileVM @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _transient = MutableStateFlow(ProfileTransientState())

    val uiState: StateFlow<ProfileUIState> = combine(
        authRepository.observeCurrentUserProfile(),
        _transient
    ) { profile, transient ->
        val auth = profile?.auth
        val studentInfo = profile?.studentInfo
        val allergyNames = profile?.allergy?.allergy.orEmpty()
        val conditionNames = profile?.healthCondition?.healthCondition.orEmpty()

        val roleLabel = when {
            auth == null -> ""
            auth.role.equals("Staff", ignoreCase = true) -> "Staff"
            !studentInfo?.major.isNullOrBlank() -> "${studentInfo.major} Student"
            else -> auth.role
        }

        val avatarModel = auth?.pendingAvatarUri?.takeIf { it.isNotBlank() }
            ?: auth?.avatarUrl?.takeIf { it.isNotBlank() }

        ProfileUIState(
            fullName = auth?.name.orEmpty(),
            roleDisplay = roleLabel,
            email = auth?.email.orEmpty(),
            phone = auth?.phone.orEmpty(),
            allergiesDisplay = allergyNames.joinToString(", ").ifBlank { "None" },
            conditionsDisplay = conditionNames.joinToString(", ").ifBlank { "None" },
            editableAllergies = allergyNames.joinToString(", "),
            editableConditions = conditionNames.joinToString(", "),
            avatarModel = avatarModel,
            isSaving = transient.isSaving,
            showPhotoDialog = transient.showPhotoDialog,
            showCamera = transient.showCamera,
            showEditDialog = transient.showEditDialog,
            snackbarMessage = transient.snackbarMessage,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUIState(onEvent = ::onEvent)
    )

    init {
        viewModelScope.launch {
            runCatching { authRepository.refreshCurrentProfile() }
        }
    }
    private fun onEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.OpenPhotoDialog -> {
                _transient.update { it.copy(showPhotoDialog = true) }
            }
            ProfileEvent.DismissPhotoDialog -> {
                _transient.update { it.copy(showPhotoDialog = false) }
            }
            ProfileEvent.OpenCamera -> {
                _transient.update { it.copy(showPhotoDialog = false, showCamera = true) }
            }
            ProfileEvent.DismissCamera -> {
                _transient.update { it.copy(showCamera = false) }
            }
            is ProfileEvent.PhotoSelected -> saveAvatar(event.savedUri)
            ProfileEvent.OpenEditDialog -> {
                _transient.update { it.copy(showEditDialog = true) }
            }
            ProfileEvent.DismissEditDialog -> {
                _transient.update { it.copy(showEditDialog = false) }
            }
            is ProfileEvent.SaveProfileInfo -> saveProfileInfo(
                phone = event.phone,
                allergiesInput = event.allergiesInput,
                conditionsInput = event.conditionsInput
            )
            ProfileEvent.SnackbarShown -> {
                _transient.update { it.copy(snackbarMessage = null) }
            }
        }
    }

    private fun saveAvatar(savedUri: Uri) {
        if (_transient.value.isSaving) return
        viewModelScope.launch {
            _transient.update {
                it.copy(isSaving = true, showPhotoDialog = false, showCamera = false)
            }
            try {
                authRepository.updateAvatarLocallyAndScheduleSync(savedUri.toString())
                _transient.update {
                    it.copy(snackbarMessage = "Profile picture updated")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _transient.update {
                    it.copy(snackbarMessage = e.message ?: "Failed to update profile picture")
                }
            } finally {
                _transient.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun saveProfileInfo(
        phone: String,
        allergiesInput: String,
        conditionsInput: String
    ) {
        if (_transient.value.isSaving) return
        val trimmedPhone = phone.trim()
        if (trimmedPhone.isBlank()) {
            _transient.update { it.copy(snackbarMessage = "Phone number cannot be empty") }
            return
        }

        val parsedAllergies = allergiesInput
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("None", ignoreCase = true) }
            .distinctBy { it.lowercase() }

        val parsedConditions = conditionsInput
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.equals("None", ignoreCase = true) }
            .distinctBy { it.lowercase() }

        viewModelScope.launch {
            _transient.update { it.copy(isSaving = true, showEditDialog = false) }
            try {
                authRepository.updateMedicalAndContactLocallyAndScheduleSync(
                    phone = trimmedPhone,
                    allergyNames = parsedAllergies,
                    conditionNames = parsedConditions
                )
                _transient.update {
                    it.copy(snackbarMessage = "Medical information updated successfully")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _transient.update {
                    it.copy(snackbarMessage = e.message ?: "Failed to update medical information")
                }
            } finally {
                _transient.update { it.copy(isSaving = false) }
            }
        }
    }

    private data class ProfileTransientState(
        val isSaving: Boolean = false,
        val showPhotoDialog: Boolean = false,
        val showCamera: Boolean = false,
        val showEditDialog: Boolean = false,
        val snackbarMessage: String? = null
    )
}