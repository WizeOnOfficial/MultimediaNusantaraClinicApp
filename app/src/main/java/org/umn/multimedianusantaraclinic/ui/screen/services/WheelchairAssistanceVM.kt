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
import org.umn.multimedianusantaraclinic.data.components.ExtraAssistance
import org.umn.multimedianusantaraclinic.data.components.ServiceDuration
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

enum class WheelchairPurpose(val label: String) {
    BRINGING_TO_CLASS("Bringing to class"),
    EVENTS_COMPETITIONS("Participate in competitions/events"),
    TRANSPORT_VEHICLE("Bringing to transport vehicle"),
    OTHER("Other")
}

data class WheelchairAssistanceUIState(
    val serviceDateMillis: Long? = null,
    val formattedDate: String = "",
    val formattedTime: String = "",
    val pickupLocation: CampusLocation = CampusLocation.LOBBY_B,
    val destinationLocation: CampusLocation = CampusLocation.LECTURE_HALL,
    val availableLocations: List<CampusLocation> = CampusLocation.entries,
    val purpose: WheelchairPurpose = WheelchairPurpose.BRINGING_TO_CLASS,
    val availablePurposes: List<WheelchairPurpose> = WheelchairPurpose.entries,
    val estimatedDuration: ServiceDuration = ServiceDuration.THIRTY_MINS,
    val availableDurations: List<ServiceDuration> = ServiceDuration.entries,
    val extraAssistance: ExtraAssistance = ExtraAssistance.NO,
    val locationError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val onDateSelected: (Long?) -> Unit = {},
    val onTimeSelected: (Int, Int) -> Unit = { _, _ -> },
    val onPickupLocationChange: (CampusLocation) -> Unit = {},
    val onDestinationLocationChange: (CampusLocation) -> Unit = {},
    val onPurposeChange: (WheelchairPurpose) -> Unit = {},
    val onDurationChange: (ServiceDuration) -> Unit = {},
    val onExtraAssistanceToggle: (Boolean) -> Unit = {},
    val onSubmitClick: () -> Unit = {}
)

@HiltViewModel
class WheelchairAssistanceVM @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<WheelchairAssistanceUIState> = _uiState.asStateFlow()

    private fun createInitialState(): WheelchairAssistanceUIState {
        val today = LocalDate.now()
        val todayMillis = today
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        return WheelchairAssistanceUIState(
            serviceDateMillis = todayMillis,
            formattedDate = today.format(dateFormatter),
            formattedTime = LocalTime.now().format(timeFormatter),
            onDateSelected = ::onDateSelected,
            onTimeSelected = ::onTimeSelected,
            onPickupLocationChange = ::onPickupLocationChange,
            onDestinationLocationChange = ::onDestinationLocationChange,
            onPurposeChange = ::onPurposeChange,
            onDurationChange = ::onDurationChange,
            onExtraAssistanceToggle = ::onExtraAssistanceToggle,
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

        _uiState.update {
            it.copy(
                serviceDateMillis = localStartOfDayMillis,
                formattedDate = localDate.format(dateFormatter),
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

    private fun onPickupLocationChange(location: CampusLocation) {
        _uiState.update {
            it.copy(
                pickupLocation = location,
                locationError = null,
                submitError = null
            )
        }
    }

    private fun onDestinationLocationChange(location: CampusLocation) {
        _uiState.update {
            it.copy(
                destinationLocation = location,
                locationError = null,
                submitError = null
            )
        }
    }

    private fun onPurposeChange(purpose: WheelchairPurpose) {
        _uiState.update {
            it.copy(purpose = purpose, submitError = null)
        }
    }

    private fun onDurationChange(duration: ServiceDuration) {
        _uiState.update {
            it.copy(estimatedDuration = duration, submitError = null)
        }
    }

    private fun onExtraAssistanceToggle(needed: Boolean) {
        _uiState.update {
            it.copy(
                extraAssistance = if (needed) ExtraAssistance.YES else ExtraAssistance.NO,
                submitError = null
            )
        }
    }

    private fun submitRequest() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val dateMillis = state.serviceDateMillis
        if (dateMillis == null) {
            _uiState.update { it.copy(submitError = "Please select a valid date.") }
            return
        }

        if (state.pickupLocation == state.destinationLocation) {
            _uiState.update {
                it.copy(locationError = "Destination must be different from pick-up location.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            try {
                activityRepository.submitWheelchairRequest(
                    serviceDateMillis = dateMillis,
                    serviceTime = state.formattedTime,
                    pickupLocation = state.pickupLocation,
                    destinationLocation = state.destinationLocation,
                    purposeLabel = state.purpose.label,
                    estimatedDuration = state.estimatedDuration,
                    extraAssistance = state.extraAssistance
                )
                _uiState.update { it.copy(isSubmitted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(submitError = e.message ?: "Failed to submit wheelchair request.")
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