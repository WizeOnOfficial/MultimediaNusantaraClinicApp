package org.umn.multimedianusantaraclinic.ui.screen.services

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
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class AppointmentItem(
    val id: String,
    val title: String,
    val scheduleText: String,
    val diagnosis: String? = null,
    val status: ActivityStatus
)

data class MedicalAppointmentUIState(
    val appointments: List<AppointmentItem> = emptyList(),
    val showAddDialog: Boolean = false,
    val newTitle: String = "",
    val selectedDateMillis: Long? = null,
    val formattedDate: String = "",
    val formattedTime: String = "09:00",
    val titleError: String? = null,
    val dateError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val onOpenAddDialog: () -> Unit = {},
    val onDismissAddDialog: () -> Unit = {},
    val onTitleChange: (String) -> Unit = {},
    val onDateSelected: (Long?) -> Unit = {},
    val onTimeSelected: (Int, Int) -> Unit = { _, _ -> },
    val onSubmitAppointment: () -> Unit = {}
)

private data class AppointmentFormState(
    val showAddDialog: Boolean = false,
    val newTitle: String = "",
    val selectedDateMillis: Long? = null,
    val formattedDate: String = "",
    val formattedTime: String = "09:00",
    val titleError: String? = null,
    val dateError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false
)

@HiltViewModel
class MedicalAppointmentVM @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    private val _formState = MutableStateFlow(createDefaultFormState())

    val uiState: StateFlow<MedicalAppointmentUIState> = combine(
        activityRepository.observeCurrentUserActivitiesByType(ActivityType.MEDICAL_CHECKUP),
        _formState
    ) { activities, form ->
        val mappedAppointments = activities.map { item ->
            AppointmentItem(
                id = item.activity.id,
                title = item.medicalCheckup?.symptoms?.ifBlank { "Medical Checkup" }
                    ?: "Medical Checkup",
                scheduleText = item.activity.notes.orEmpty(),
                diagnosis = item.medicalCheckup?.diagnosis,
                status = item.activity.status
            )
        }

        MedicalAppointmentUIState(
            appointments = mappedAppointments,
            showAddDialog = form.showAddDialog,
            newTitle = form.newTitle,
            selectedDateMillis = form.selectedDateMillis,
            formattedDate = form.formattedDate,
            formattedTime = form.formattedTime,
            titleError = form.titleError,
            dateError = form.dateError,
            submitError = form.submitError,
            isSubmitting = form.isSubmitting,
            onOpenAddDialog = ::openAddDialog,
            onDismissAddDialog = ::dismissAddDialog,
            onTitleChange = ::onTitleChange,
            onDateSelected = ::onDateSelected,
            onTimeSelected = ::onTimeSelected,
            onSubmitAppointment = ::submitAppointment
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MedicalAppointmentUIState(
            onOpenAddDialog = ::openAddDialog,
            onDismissAddDialog = ::dismissAddDialog,
            onTitleChange = ::onTitleChange,
            onDateSelected = ::onDateSelected,
            onTimeSelected = ::onTimeSelected,
            onSubmitAppointment = ::submitAppointment
        )
    )

    private fun createDefaultFormState(showDialog: Boolean = false): AppointmentFormState {
        val today = LocalDate.now()
        val todayMillis = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return AppointmentFormState(
            showAddDialog = showDialog,
            selectedDateMillis = todayMillis,
            formattedDate = today.format(dateFormatter),
            formattedTime = "09:00"
        )
    }

    private fun openAddDialog() {
        _formState.value = createDefaultFormState(showDialog = true)
    }

    private fun dismissAddDialog() {
        if (_formState.value.isSubmitting) return
        _formState.update { it.copy(showAddDialog = false, submitError = null) }
    }

    private fun onTitleChange(value: String) {
        _formState.update {
            it.copy(newTitle = value, titleError = null, submitError = null)
        }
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

        _formState.update {
            it.copy(
                selectedDateMillis = localStartOfDayMillis,
                formattedDate = localDate.format(dateFormatter),
                dateError = null,
                submitError = null
            )
        }
    }

    private fun onTimeSelected(hour: Int, minute: Int) {
        val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
        _formState.update {
            it.copy(formattedTime = formatted, submitError = null)
        }
    }

    private fun submitAppointment() {
        val form = _formState.value
        if (form.isSubmitting) return

        val titleError = if (form.newTitle.isBlank()) "Please enter a title or symptoms" else null
        val dateError = if (form.selectedDateMillis == null) "Please select a date" else null

        if (titleError != null || dateError != null) {
            _formState.update {
                it.copy(titleError = titleError, dateError = dateError)
            }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, submitError = null) }
            try {
                activityRepository.submitMedicalCheckup(
                    titleOrSymptoms = form.newTitle,
                    appointmentDateMillis = form.selectedDateMillis!!,
                    appointmentTime = form.formattedTime
                )
                _formState.value = createDefaultFormState(showDialog = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _formState.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = e.message ?: "Failed to schedule appointment."
                    )
                }
            }
        }
    }
}