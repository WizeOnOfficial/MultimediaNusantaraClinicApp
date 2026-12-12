package org.umn.multimedianusantaraclinic.ui.screen

import android.net.Uri

sealed interface ProfileEvent {
    data object OpenPhotoDialog : ProfileEvent
    data object DismissPhotoDialog : ProfileEvent
    data object OpenCamera : ProfileEvent
    data object DismissCamera : ProfileEvent
    data class PhotoSelected(val savedUri: Uri) : ProfileEvent
    data object OpenEditDialog : ProfileEvent
    data object DismissEditDialog : ProfileEvent
    data class SaveProfileInfo(
        val phone: String,
        val allergiesInput: String,
        val conditionsInput: String
    ) : ProfileEvent
    data object SnackbarShown : ProfileEvent
}

data class ProfileUIState(
    val fullName: String = "",
    val roleDisplay: String = "",
    val email: String = "",
    val phone: String = "",
    val allergiesDisplay: String = "None",
    val conditionsDisplay: String = "None",
    val editableAllergies: String = "",
    val editableConditions: String = "",
    val avatarModel: Any? = null,
    val isSaving: Boolean = false,
    val showPhotoDialog: Boolean = false,
    val showCamera: Boolean = false,
    val showEditDialog: Boolean = false,
    val snackbarMessage: String? = null,
    val onEvent: (ProfileEvent) -> Unit = {}
)