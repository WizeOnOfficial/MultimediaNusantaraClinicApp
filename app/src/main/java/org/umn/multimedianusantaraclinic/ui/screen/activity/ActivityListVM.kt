package org.umn.multimedianusantaraclinic.ui.screen.activity

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.ReportProblem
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
import org.umn.multimedianusantaraclinic.data.local.auth.ActivityWithDetails
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import org.umn.multimedianusantaraclinic.ui.theme.Cyan40
import org.umn.multimedianusantaraclinic.ui.theme.Cyan80
import org.umn.multimedianusantaraclinic.ui.theme.Green40
import org.umn.multimedianusantaraclinic.ui.theme.Green80
import org.umn.multimedianusantaraclinic.ui.theme.Red40
import org.umn.multimedianusantaraclinic.ui.theme.Red80
import org.umn.multimedianusantaraclinic.ui.theme.Yellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

sealed interface ActivityListEvent {
    data class TabSelected(val tab: ActivityCategoryTab) : ActivityListEvent
    data class SearchChanged(val query: String) : ActivityListEvent
    data object Refresh : ActivityListEvent
}

@HiltViewModel
class ActivityListVM @Inject constructor(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    private val _selectedTab = MutableStateFlow(ActivityCategoryTab.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<ActivityListUIState> = combine(
        activityRepository.observeUserActivities(),
        _selectedTab,
        _searchQuery,
        _isRefreshing
    ) { rows, tab, query, refreshing ->
        ActivityListUIState(
            selectedTab = tab,
            searchQuery = query,
            activities = rows.map { it.toActivityItemData() },
            isRefreshing = refreshing,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ActivityListUIState(onEvent = ::onEvent)
    )

    init {
        refresh()
    }

    private fun onEvent(event: ActivityListEvent) {
        when (event) {
            is ActivityListEvent.TabSelected -> _selectedTab.value = event.tab
            is ActivityListEvent.SearchChanged -> _searchQuery.value = event.query
            ActivityListEvent.Refresh -> refresh()
        }
    }

    private fun refresh() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.update { true }
            try {
                activityRepository.refreshUserActivities()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Offline: continue displaying local Room rows
            } finally {
                _isRefreshing.update { false }
            }
        }
    }

    private fun ActivityWithDetails.toActivityItemData(): ActivityItemData {
        val statusBg = when (activity.status) {
            ActivityStatus.APPROVED, ActivityStatus.COMPLETED -> Green80
            ActivityStatus.PENDING, ActivityStatus.ONGOING -> Yellow.copy(alpha = 0.3f)
            ActivityStatus.REJECTED, ActivityStatus.CANCELLED -> Red80.copy(alpha = 0.3f)
        }

        val (category, title, icon, iconBg, iconTint) = when (activity.activityType) {
            ActivityType.MEDICAL_CHECKUP -> Tuple5(
                ActivityCategoryTab.SERVICES,
                medicalCheckup?.symptoms?.takeIf { it.isNotBlank() } ?: "Medical Checkup",
                Icons.Default.MedicalServices,
                Green80,
                Green40
            )
            ActivityType.MEDICAL_SERVICE_REQUEST -> Tuple5(
                ActivityCategoryTab.SERVICES,
                "Medical Service Request",
                Icons.Default.MedicalServices,
                Cyan80,
                Cyan40
            )
            ActivityType.WHEELCHAIR_REQUEST -> Tuple5(
                ActivityCategoryTab.REQUESTS,
                "Wheelchair Request",
                Icons.AutoMirrored.Filled.Accessible,
                Green80,
                Green40
            )
            ActivityType.LEAVE_OF_ABSENCE -> Tuple5(
                ActivityCategoryTab.REQUESTS,
                "Leave of Absence",
                Icons.AutoMirrored.Filled.Assignment,
                Green80,
                Green40
            )
            ActivityType.MEDICAL_TOOLS -> Tuple5(
                ActivityCategoryTab.REQUESTS,
                "Clinic Tools Request",
                Icons.Default.HomeRepairService,
                Cyan80,
                Cyan40
            )
            ActivityType.MEDICINE_REQUEST -> Tuple5(
                ActivityCategoryTab.REQUESTS,
                "Medicine Order",
                Icons.Default.LocalPharmacy,
                Green80,
                Green40
            )
            ActivityType.MISCONDUCT_REPORT -> Tuple5(
                ActivityCategoryTab.REPORTS,
                "Reporting Misconduct",
                Icons.Default.ReportProblem,
                Red80.copy(alpha = 0.3f),
                Red80
            )
        }

        return ActivityItemData(
            id = activity.id,
            title = title,
            category = category,
            subCategory = activity.activityType.label,
            description = activity.notes.orEmpty(),
            status = activity.status,
            statusBgColor = statusBg,
            lastUpdated = dateFormatter.format(Date(activity.updatedAt)),
            icon = icon,
            iconBgColor = iconBg,
            iconTint = iconTint
        )
    }

    private data class Tuple5<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E
    )
}