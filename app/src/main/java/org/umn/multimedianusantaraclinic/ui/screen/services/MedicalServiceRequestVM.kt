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
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class MedicalServiceRequestUIState(
    val eventDateMillis: Long? = null,
    val formattedDate: String = "",
    val formattedTime: String = "08:00",
    val selectedLocation: CampusLocation = CampusLocation.SPORTS_HALL,
    val availableLocations: List<CampusLocation> = CampusLocation.entries,
    val reason: String = "",
    val dateError: String? = null,
    val reasonError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val onDateSelected: (Long?) -> Unit = {},
    val onTimeSelected: (Int, Int) -> Unit = { _, _ -> },
    val onLocationChange: (CampusLocation) -> Unit = {},
    val onReasonChange: (String) -> Unit = {},
    val onSubmitClick: () -> Unit = {}
)

@HiltViewModel
class MedicalServiceRequestVM @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MedicalServiceRequestUIState> = _uiState.asStateFlow()

    private fun createInitialState(): MedicalServiceRequestUIState {
        val defaultEventDate = LocalDate.now().plusDays(7)
        val defaultMillis = defaultEventDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        return MedicalServiceRequestUIState(
            eventDateMillis = defaultMillis,
            formattedDate = defaultEventDate.format(dateFormatter),
            formattedTime = "08:00",
            selectedLocation = CampusLocation.SPORTS_HALL,
            onDateSelected = ::onDateSelected,
            onTimeSelected = ::onTimeSelected,
            onLocationChange = ::onLocationChange,
            onReasonChange = ::onReasonChange,
            onSubmitClick = ::submitRequest
        )
    }

    private fun onDateSelected(utcMillis: Long?) {
        if (utcMillis == null) return
        val localDate = Instant.ofEpochMilli(utcMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        val localStartOfDayMillis = localDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val minAllowedDate = LocalDate.now().plusDays(7)
        val dateError = if (localDate.isBefore(minAllowedDate)) {
            "Event date must be at least 7 days from today."
        } else {
            null
        }

        _uiState.update {
            it.copy(
                eventDateMillis = localStartOfDayMillis,
                formattedDate = localDate.format(dateFormatter),
                dateError = dateError,
                submitError = null
            )
        }
    }

    private fun onTimeSelected(hour: Int, minute: Int) {
        val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
        _uiState.update {
            it.copy(formattedTime = formatted, submitError = null)
        }
    }

    private fun onLocationChange(location: CampusLocation) {
        _uiState.update {
            it.copy(selectedLocation = location, submitError = null)
        }
    }

    private fun onReasonChange(value: String) {
        _uiState.update {
            it.copy(reason = value, reasonError = null, submitError = null)
        }
    }

    private fun submitRequest() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val minAllowedDate = LocalDate.now().plusDays(7)
        val selectedLocalDate = state.eventDateMillis?.let { millis ->
            Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
        }

        val dateError = when {
            selectedLocalDate == null -> "Please select the date of the event."
            selectedLocalDate.isBefore(minAllowedDate) ->
                "Event date must be at least 7 days from today."
            else -> null
        }

        val reasonError = if (state.reason.isBlank()) {
            "Please enter the event details or reason."
        } else {
            null
        }

        if (dateError != null || reasonError != null) {
            _uiState.update {
                it.copy(dateError = dateError, reasonError = reasonError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            try {
                activityRepository.submitMedicalService(
                    eventDateMillis = state.eventDateMillis!!,
                    eventTime = state.formattedTime,
                    eventLocation = state.selectedLocation,
                    eventDetails = state.reason
                )
                _uiState.update { it.copy(isSubmitted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(submitError = e.message ?: "Failed to submit medical service request.")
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