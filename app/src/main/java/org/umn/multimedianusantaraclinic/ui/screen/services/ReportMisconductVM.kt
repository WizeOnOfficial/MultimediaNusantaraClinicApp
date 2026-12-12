package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.components.CampusLocation
import org.umn.multimedianusantaraclinic.data.components.MisconductType
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class ReportMisconductUIState(
    val selectedType: MisconductType = MisconductType.BULLYING_HARASSMENT,
    val availableTypes: List<MisconductType> = MisconductType.entries,
    val selectedLocation: CampusLocation = CampusLocation.LOBBY_C,
    val availableLocations: List<CampusLocation> = CampusLocation.entries,
    val formattedTime: String = "",
    val description: String = "",
    val descriptionError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val onTypeChange: (MisconductType) -> Unit = {},
    val onLocationChange: (CampusLocation) -> Unit = {},
    val onTimeSelected: (Int, Int) -> Unit = { _, _ -> },
    val onDescriptionChange: (String) -> Unit = {},
    val onSubmitClick: () -> Unit = {}
)

@HiltViewModel
class ReportMisconductVM @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    private val _uiState = MutableStateFlow(
        ReportMisconductUIState(
            formattedTime = LocalTime.now().format(timeFormatter),
            onTypeChange = ::onTypeChange,
            onLocationChange = ::onLocationChange,
            onTimeSelected = ::onTimeSelected,
            onDescriptionChange = ::onDescriptionChange,
            onSubmitClick = ::submitReport
        )
    )
    val uiState: StateFlow<ReportMisconductUIState> = _uiState.asStateFlow()

    private fun onTypeChange(type: MisconductType) {
        _uiState.update {
            it.copy(selectedType = type, submitError = null)
        }
    }

    private fun onLocationChange(location: CampusLocation) {
        _uiState.update {
            it.copy(selectedLocation = location, submitError = null)
        }
    }

    private fun onTimeSelected(hour: Int, minute: Int) {
        val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
        _uiState.update {
            it.copy(formattedTime = formatted, submitError = null)
        }
    }

    private fun onDescriptionChange(value: String) {
        _uiState.update {
            it.copy(description = value, descriptionError = null, submitError = null)
        }
    }

    private fun submitReport() {
        val state = _uiState.value
        if (state.isSubmitting) return

        if (state.description.isBlank()) {
            _uiState.update {
                it.copy(descriptionError = "Please describe what happened")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            try {
                activityRepository.submitMisconductReport(
                    misconductType = state.selectedType,
                    location = state.selectedLocation,
                    incidentTime = state.formattedTime,
                    description = state.description
                )
                _uiState.update { it.copy(isSubmitted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(submitError = e.message ?: "Failed to submit misconduct report.")
                }
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun consumeSubmission() {
        _uiState.update { it.copy(isSubmitted = false) }
    }
}