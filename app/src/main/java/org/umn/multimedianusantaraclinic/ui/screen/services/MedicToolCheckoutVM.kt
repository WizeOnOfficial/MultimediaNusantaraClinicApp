package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolCatalog
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

sealed interface CheckoutEvent {
    data class DateSelected(val utcMillis: Long?) : CheckoutEvent
    data class TimeSelected(val hour: Int, val minute: Int) : CheckoutEvent
    data class DurationChanged(val days: Int) : CheckoutEvent
    data class AmountChanged(val amount: Int) : CheckoutEvent
    data class OrganizationChanged(val value: String) : CheckoutEvent
    data object SubmitClicked : CheckoutEvent
}

data class MedicToolCheckoutUIState(
    val toolId: Int = 0,
    val toolName: String = "Loading...",
    val toolDescription: String = "",
    val availableQuantity: Int = 0,
    val toolIcon: ImageVector = Icons.Default.HomeRepairService,
    val isToolFound: Boolean = true,
    val borrowDateMillis: Long = System.currentTimeMillis(),
    val formattedTime: String = "",
    val durationDays: Int = 1,
    val amountNeeded: Int = 1,
    val organization: String = "",
    val durationError: String? = null,
    val amountError: String? = null,
    val organizationError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val onEvent: (CheckoutEvent) -> Unit = {}
) {
    val formattedDate: String
        get() = Instant.ofEpochMilli(borrowDateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()
}

private data class CheckoutFormState(
    val borrowDateMillis: Long,
    val formattedTime: String,
    val durationDays: Int = 1,
    val amountNeeded: Int = 1,
    val organization: String = "",
    val durationError: String? = null,
    val amountError: String? = null,
    val organizationError: String? = null,
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false
)
@HiltViewModel
class MedicToolCheckoutVM @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val toolId: Int = savedStateHandle.get<Int>("toolId")
        ?: savedStateHandle.get<String>("toolId")?.toIntOrNull()
        ?: -1

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    private val _formState = MutableStateFlow(createInitialFormState())
    private var latestCatalogItem: MedicToolCatalog? = null

    val uiState: StateFlow<MedicToolCheckoutUIState> = combine(
        if (toolId > 0) activityRepository.observeMedicToolById(toolId) else flowOf(null),
        _formState
    ) { tool, form ->
        latestCatalogItem = tool
        val available = tool?.availableQuantity ?: 0
        val clampedAmount = if (available > 0) {
            form.amountNeeded.coerceIn(1, available)
        } else {
            0
        }

        MedicToolCheckoutUIState(
            toolId = tool?.toolId ?: toolId,
            toolName = tool?.toolName ?: "Tool Not Found",
            toolDescription = tool?.description.orEmpty(),
            availableQuantity = available,
            toolIcon = tool?.iconName?.toMedicToolIcon() ?: Icons.Default.HomeRepairService,
            isToolFound = tool != null,
            borrowDateMillis = form.borrowDateMillis,
            formattedTime = form.formattedTime,
            durationDays = form.durationDays,
            amountNeeded = clampedAmount,
            organization = form.organization,
            durationError = form.durationError,
            amountError = form.amountError,
            organizationError = form.organizationError,
            submitError = form.submitError,
            isSubmitting = form.isSubmitting,
            isSubmitted = form.isSubmitted,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MedicToolCheckoutUIState(
            toolId = toolId,
            borrowDateMillis = _formState.value.borrowDateMillis,
            formattedTime = _formState.value.formattedTime,
            onEvent = ::onEvent
        )
    )

    private fun onEvent(event: CheckoutEvent) {
        when (event) {
            is CheckoutEvent.DateSelected -> onDateSelected(event.utcMillis)
            is CheckoutEvent.TimeSelected -> onTimeSelected(event.hour, event.minute)
            is CheckoutEvent.DurationChanged -> onDurationChange(event.days)
            is CheckoutEvent.AmountChanged -> onAmountChange(event.amount)
            is CheckoutEvent.OrganizationChanged -> onOrganizationChange(event.value)
            CheckoutEvent.SubmitClicked -> submitCheckout()
        }
    }

    private fun createInitialFormState(): CheckoutFormState {
        val today = LocalDate.now()
        val todayMillis = today
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        return CheckoutFormState(
            borrowDateMillis = todayMillis,
            formattedTime = LocalTime.now().format(timeFormatter)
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

        _formState.update {
            it.copy(
                borrowDateMillis = localStartOfDayMillis,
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

    private fun onDurationChange(days: Int) {
        val clampedDays = days.coerceIn(1, 3)
        _formState.update {
            it.copy(
                durationDays = clampedDays,
                durationError = null,
                submitError = null
            )
        }
    }

    private fun onAmountChange(amount: Int) {
        val maxAvailable = latestCatalogItem?.availableQuantity ?: 1
        if (maxAvailable <= 0) return

        val clampedAmount = amount.coerceIn(1, maxAvailable)
        _formState.update {
            it.copy(
                amountNeeded = clampedAmount,
                amountError = null,
                submitError = null
            )
        }
    }

    private fun onOrganizationChange(value: String) {
        _formState.update {
            it.copy(
                organization = value,
                organizationError = null,
                submitError = null
            )
        }
    }

    private fun submitCheckout() {
        val form = _formState.value
        val tool = latestCatalogItem
        if (form.isSubmitting) return

        if (tool == null) {
            _formState.update { it.copy(submitError = "Selected medical tool could not be found.") }
            return
        }

        val amountError = when {
            tool.availableQuantity <= 0 -> "This tool is currently out of stock."
            form.amountNeeded !in 1..tool.availableQuantity ->
                "Please select between 1 and ${tool.availableQuantity} units."
            else -> null
        }

        val durationError = if (form.durationDays !in 1..3) {
            "Borrow duration must be between 1 and 3 days."
        } else {
            null
        }

        val organizationError = if (form.organization.isBlank()) {
            "Responsible organization is required."
        } else {
            null
        }

        if (amountError != null || durationError != null || organizationError != null) {
            _formState.update {
                it.copy(
                    amountError = amountError,
                    durationError = durationError,
                    organizationError = organizationError
                )
            }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, submitError = null) }
            try {
                activityRepository.submitMedicToolRequest(
                    toolId = tool.toolId,
                    toolName = tool.toolName,
                    borrowDateMillis = form.borrowDateMillis,
                    pickupTime = form.formattedTime,
                    durationOfUse = form.durationDays,
                    amountNeeded = form.amountNeeded,
                    responsibleOrganisation = form.organization
                )
                _formState.update { it.copy(isSubmitted = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _formState.update {
                    it.copy(submitError = e.message ?: "Failed to submit tool checkout.")
                }
            } finally {
                _formState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    fun consumeSubmission() {
        _formState.update { it.copy(isSubmitted = false) }
    }
}