package org.umn.multimedianusantaraclinic.ui.screen.activity

import androidx.lifecycle.SavedStateHandle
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
import org.umn.multimedianusantaraclinic.R
import org.umn.multimedianusantaraclinic.data.components.ActivityStatus
import org.umn.multimedianusantaraclinic.data.components.ActivityType
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityWithDetails
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import org.umn.multimedianusantaraclinic.ui.component.activity.DetailItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProductItem
import org.umn.multimedianusantaraclinic.ui.component.activity.ProgressStep
import org.umn.multimedianusantaraclinic.ui.screen.ActivityDetailContent
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.Red80
import org.umn.multimedianusantaraclinic.ui.theme.Yellow
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ActivityDetailsVM @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val activityRepository: ActivityRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val activityId: String = checkNotNull(savedStateHandle["activityId"])
    private val dateTimeFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    private val dateOnlyFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val rupiahFormatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

    private val _transient = MutableStateFlow(DetailsTransientState())
    private val _staffList = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    private val _isUpdating = MutableStateFlow(false)
    private val _resolvedAttachmentUrl = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            runCatching {
                activityRepository.syncPendingActivities()
            }
        }
        viewModelScope.launch {
            runCatching {
                _staffList.value = activityRepository.getStaffMembers().map { it.id to it.name.ifBlank { it.email } }
            }
        }
        viewModelScope.launch {
            activityRepository.observeActivityDetail(activityId).collect { relation ->
                val firstAttachment = relation?.attachments?.firstOrNull()
                if (firstAttachment != null) {
                    _resolvedAttachmentUrl.value = activityRepository.getAttachmentDownloadUrl(
                        remotePath = firstAttachment.remoteStoragePath,
                        localUri = firstAttachment.localUri
                    )
                }
            }
        }
    }

    val uiState: StateFlow<ActivityDetailsUIState> = combine(
        activityRepository.observeActivityDetail(activityId),
        authRepository.currentAuth,
        _transient,
        _staffList,
        _isUpdating
    ) { relation, currentAuth, transient, staffList, isUpdating ->
        val status = relation?.activity?.status
        val isAdmin = currentAuth?.role?.equals("Admin", ignoreCase = true) == true
        val cancellable = !isAdmin &&
            relation?.activity?.activityType != ActivityType.MISCONDUCT_REPORT &&
            (status == ActivityStatus.PENDING || status == ActivityStatus.ONGOING || status == ActivityStatus.APPROVED)
        val rejectionReason = if (status == ActivityStatus.REJECTED) relation?.activity?.notes else null

        ActivityDetailsUIState(
            detailData = relation?.toActivityDetailData(),
            activityType = relation?.activity?.activityType,
            isAdmin = isAdmin,
            staffList = staffList,
            rejectionReason = rejectionReason,
            canCancel = cancellable,
            showCancelConfirmDialog = transient.showCancelDialog,
            isCancelling = transient.isCancelling,
            isUpdating = isUpdating,
            errorMessage = transient.errorMessage,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ActivityDetailsUIState(onEvent = ::onEvent)
    )

    private fun onEvent(event: ActivityDetailsEvent) {
        when (event) {
            ActivityDetailsEvent.CancelRequestClicked -> {
                _transient.update { it.copy(showCancelDialog = true, errorMessage = null) }
            }
            ActivityDetailsEvent.DismissCancelDialog -> {
                _transient.update { it.copy(showCancelDialog = false) }
            }
            ActivityDetailsEvent.ConfirmCancelRequest -> confirmCancel()
            ActivityDetailsEvent.AdminAcceptClicked -> handleAdminAccept()
            is ActivityDetailsEvent.AdminRejectConfirmed -> handleAdminReject(event.reason)
            is ActivityDetailsEvent.AdminAssignStaff -> handleAdminAssignStaff(event.staffName, event.staffAvatarUri)
            ActivityDetailsEvent.AdminCompleteClicked -> handleAdminComplete()
        }
    }

    private fun handleAdminAccept() {
        val type = uiState.value.activityType ?: return
        val targetStatus = when (type) {
            ActivityType.WHEELCHAIR_REQUEST,
            ActivityType.MEDICAL_SERVICE_REQUEST,
            ActivityType.MEDICAL_TOOLS,
            ActivityType.MEDICAL_CHECKUP,
            ActivityType.LEAVE_OF_ABSENCE,
            ActivityType.MEDICINE_REQUEST -> ActivityStatus.APPROVED
            else -> return
        }
        runAdminAction {
            activityRepository.adminUpdateActivityStatus(activityId, targetStatus)
        }
    }

    private fun handleAdminReject(reason: String) {
        val type = uiState.value.activityType ?: return
        val restoreStock = type == ActivityType.MEDICAL_TOOLS
        runAdminAction {
            activityRepository.adminUpdateActivityStatus(
                activityId = activityId,
                newStatus = ActivityStatus.REJECTED,
                reasonNote = reason,
                restoreMedicToolStock = restoreStock
            )
        }
    }

    private fun handleAdminAssignStaff(staffName: String, staffAvatarUri: String?) {
        runAdminAction {
            activityRepository.adminAssignStaff(activityId, staffName, staffAvatarUri)
        }
    }

    private fun handleAdminComplete() {
        runAdminAction {
            activityRepository.adminUpdateActivityStatus(activityId, ActivityStatus.COMPLETED)
        }
    }

    private fun runAdminAction(block: suspend () -> Unit) {
        if (_isUpdating.value) return
        viewModelScope.launch {
            _isUpdating.value = true
            _transient.update { it.copy(errorMessage = null) }
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _transient.update { it.copy(errorMessage = e.message ?: "Failed to update request.") }
            } finally {
                _isUpdating.value = false
            }
        }
    }

    private fun confirmCancel() {
        if (_transient.value.isCancelling) return
        viewModelScope.launch {
            _transient.update { it.copy(isCancelling = true, showCancelDialog = false, errorMessage = null) }
            try {
                activityRepository.cancelActivity(activityId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _transient.update {
                    it.copy(errorMessage = e.message ?: "Failed to cancel request.")
                }
            } finally {
                _transient.update { it.copy(isCancelling = false) }
            }
        }
    }

    private fun ActivityWithDetails.toActivityDetailData(): ActivityDetailData {
        val profileTitle = when (activity.activityType) {
            ActivityType.MEDICAL_CHECKUP -> "Attending Doctor"
            ActivityType.MISCONDUCT_REPORT -> "Investigator"
            else -> "Assigned Clinic Staff"
        }

        val profileName = activity.responsibleUserName ?: "Pending Assignment"
        val profileId = activity.responsibleUserId?.let { "ID-$it" } ?: "Awaiting Staff"

        val content: ActivityDetailContent = when (activity.activityType) {
            ActivityType.MEDICINE_REQUEST -> {
                val totalFormatted = "Rp${rupiahFormatter.format((medicineOrderDetail?.totalPrice ?: 0.0).toInt())}"
                val products = medicineOrderItems.map { item ->
                    ProductItem(
                        name = item.medicineName,
                        quantity = item.orderQuantity,
                        price = "Rp${rupiahFormatter.format(item.price.toInt())}",
                        imageUrl = item.imageUrl
                    )
                }
                ActivityDetailContent.ProductDetails(
                    products = products,
                    totalPrice = totalFormatted
                )
            }
            else -> {
                val items = buildTextDetailItems()
                ActivityDetailContent.TextDetails(items = items)
            }
        }

        val firstAttachment = attachments.firstOrNull()
        val attachmentUrl = _resolvedAttachmentUrl.value
            ?: firstAttachment?.localUri?.takeIf { it.isNotBlank() }

        return ActivityDetailData(
            requestId = activity.id.take(8).uppercase(Locale.US),
            title = activity.activityType.label,
            date = dateTimeFormatter.format(Date(activity.createdAt)),
            status = activity.status,
            bannerResId = R.drawable.wheelchairbanner,
            bannerDescription = "${activity.activityType.label} Banner",
            bannerBgColor = Green80,
            profileTitle = profileTitle,
            profileName = profileName,
            profileId = profileId,
            profileResId = R.drawable.profilepictureplaceholder,
            detailContent = content,
            progressSteps = buildProgressSteps(activity.status),
            attachmentUrl = attachmentUrl,
            attachmentName = firstAttachment?.fileName
        )
    }

    private fun ActivityWithDetails.buildTextDetailItems(): List<DetailItem> {
        val list = mutableListOf<DetailItem>()

        wheelchairRequest?.let {
            list += DetailItem("Service Date", "${dateOnlyFormatter.format(Date(it.serviceDate))} at ${it.serviceTime}")
            list += DetailItem("Pick-up Location", it.pickupLocation)
            if (!it.destinationLocation.isNullOrBlank()) {
                list += DetailItem("Destination", it.destinationLocation)
            }
            list += DetailItem("Estimated Duration", it.estimatedDuration)
            list += DetailItem("Extra Assistance", it.extraAssistance.name)
        }

        leaveOfAbsence?.let {
            list += DetailItem("Absence Date", dateOnlyFormatter.format(Date(it.absenceDate)))
            list += DetailItem("Subject", "${it.subjectName} (Class ${it.classSection.name})")
            list += DetailItem("Reason", it.description)
        }

        medicalService?.let {
            list += DetailItem("Event Date & Time", "${dateOnlyFormatter.format(Date(it.eventDate))} at ${it.eventTime}")
            list += DetailItem("Location", it.eventLocation)
            list += DetailItem("Event Details", it.eventDetails)
        }

        medicalCheckup?.let {
            list += DetailItem("Symptoms / Reason", it.symptoms)
            if (!it.diagnosis.isNullOrBlank()) {
                list += DetailItem("Diagnosis", it.diagnosis)
            }
            if (!it.doctorNotes.isNullOrBlank()) {
                list += DetailItem("Doctor Notes", it.doctorNotes)
            }
        }

        misconductReport?.let {
            list += DetailItem("Misconduct Type", it.misconductType)
            list += DetailItem("Location", it.location)
            list += DetailItem("Incident Time", it.incidentTime)
            list += DetailItem("Description", it.description)
        }

        medicToolDetail?.let {
            list += DetailItem("Summary", activity.notes ?: "Medical Tool Borrow")
            list += DetailItem("Borrow Date & Pickup", "${dateOnlyFormatter.format(Date(it.borrowDate))} at ${it.pickupTime}")
            list += DetailItem("Quantity", "${it.amountNeeded} unit(s)")
            list += DetailItem("Duration", "${it.durationOfUse} day(s)")
            list += DetailItem("Organization", it.responsibleOrganisation)
        }

        if (attachments.isNotEmpty()) {
            list += DetailItem(
                "Attachments",
                attachments.joinToString("\n") { it.fileName }
            )
        }

        return list
    }

    private fun buildProgressSteps(status: ActivityStatus): List<ProgressStep> = when (status) {
        ActivityStatus.PENDING -> listOf(
            ProgressStep("Request submitted", Green40, true),
            ProgressStep("Awaiting clinic staff review", Yellow, false)
        )
        ActivityStatus.APPROVED, ActivityStatus.ONGOING -> listOf(
            ProgressStep("Request submitted", Green40, true),
            ProgressStep("Approved & in progress", Green40, true),
            ProgressStep("Awaiting completion", Yellow, false)
        )
        ActivityStatus.COMPLETED -> listOf(
            ProgressStep("Request submitted", Green40, true),
            ProgressStep("Approved by clinic staff", Green40, true),
            ProgressStep("Completed", Green40, true)
        )
        ActivityStatus.REJECTED -> listOf(
            ProgressStep("Request submitted", Green40, true),
            ProgressStep("Rejected by clinic administration", Red80, true)
        )
        ActivityStatus.CANCELLED -> listOf(
            ProgressStep("Request submitted", Green40, true),
            ProgressStep("Request cancelled", Red80, true)
        )
    }

    private data class DetailsTransientState(
        val showCancelDialog: Boolean = false,
        val isCancelling: Boolean = false,
        val errorMessage: String? = null
    )
}