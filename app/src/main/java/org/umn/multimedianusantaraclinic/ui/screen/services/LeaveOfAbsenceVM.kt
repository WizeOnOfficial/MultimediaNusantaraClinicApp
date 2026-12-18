package org.umn.multimedianusantaraclinic.ui.screen.services

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.components.ClassSection
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.coroutines.cancellation.CancellationException

data class LeaveOfAbsenceUIState(
    val absenceDateMillis: Long? = null,
    val formattedDate: String = "",
    val subjectName: String = "",
    val classSection: ClassSection = ClassSection.A,
    val availableClasses: List<ClassSection> = ClassSection.entries,
    val reason: String = "",
    val attachmentUri: Uri? = null,
    val attachmentName: String? = null,
    val attachmentMimeType: String? = null,
    val dateError: String? = null,
    val subjectError: String? = null,
    val reasonError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val onDateSelected: (Long?) -> Unit = {},
    val onSubjectChange: (String) -> Unit = {},
    val onClassSectionChange: (ClassSection) -> Unit = {},
    val onReasonChange: (String) -> Unit = {},
    val onAttachmentSelected: (Uri?, String?, String?) -> Unit = { _, _, _ -> },
    val onClearAttachment: () -> Unit = {},
    val onSubmitClick: () -> Unit = {}
)

@HiltViewModel
class LeaveOfAbsenceVM @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LeaveOfAbsenceUIState(
            onDateSelected = ::onDateSelected,
            onSubjectChange = ::onSubjectChange,
            onClassSectionChange = ::onClassSectionChange,
            onReasonChange = ::onReasonChange,
            onAttachmentSelected = ::onAttachmentSelected,
            onClearAttachment = ::clearAttachment,
            onSubmitClick = ::submitRequest
        )
    )
    val uiState: StateFlow<LeaveOfAbsenceUIState> = _uiState.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun onDateSelected(utcMillis: Long?) {
        if (utcMillis == null) return
        // MaterialDatePicker emits UTC midnight; convert to local start-of-day so WIB (UTC+7) never shifts a day
        val localDate = Instant.ofEpochMilli(utcMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        val localStartOfDayMillis = localDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        _uiState.update {
            it.copy(
                absenceDateMillis = localStartOfDayMillis,
                formattedDate = localDate.format(dateFormatter),
                dateError = null,
                submitError = null
            )
        }
    }

    fun onSubjectChange(value: String) {
        _uiState.update {
            it.copy(
                subjectName = value,
                subjectError = null,
                submitError = null
            )
        }
    }

    fun onClassSectionChange(section: ClassSection) {
        _uiState.update {
            it.copy(
                classSection = section,
                submitError = null
            )
        }
    }

    fun onReasonChange(value: String) {
        _uiState.update {
            it.copy(
                reason = value,
                reasonError = null,
                submitError = null
            )
        }
    }

    fun onAttachmentSelected(uri: Uri?, fileName: String?, mimeType: String?) {
        if (uri == null) return
        _uiState.update {
            it.copy(
                attachmentUri = uri,
                attachmentName = fileName?.ifBlank { "evidence_attachment" } ?: "evidence_attachment",
                attachmentMimeType = mimeType,
                submitError = null
            )
        }
    }

    fun clearAttachment() {
        _uiState.update {
            it.copy(
                attachmentUri = null,
                attachmentName = null,
                attachmentMimeType = null
            )
        }
    }

    fun submitRequest() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val dateError = if (state.absenceDateMillis == null) "Please select the date of class" else null
        val subjectError = if (state.subjectName.isBlank()) "Subject name is required" else null
        val reasonError = if (state.reason.isBlank()) "Reason for absence is required" else null

        if (dateError != null || subjectError != null || reasonError != null) {
            _uiState.update {
                it.copy(
                    dateError = dateError,
                    subjectError = subjectError,
                    reasonError = reasonError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            try {
                activityRepository.submitLeaveOfAbsence(
                    absenceDateMillis = state.absenceDateMillis!!,
                    subjectName = state.subjectName.trim(),
                    classSection = state.classSection,
                    description = state.reason.trim(),
                    attachmentUri = state.attachmentUri,
                    attachmentName = state.attachmentName,
                    attachmentMimeType = state.attachmentMimeType
                )
                _uiState.update { it.copy(isSubmitted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(submitError = e.message ?: "Failed to submit leave of absence.")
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