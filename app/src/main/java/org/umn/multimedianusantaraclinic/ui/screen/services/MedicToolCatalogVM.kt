package org.umn.multimedianusantaraclinic.ui.screen.services

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.umn.multimedianusantaraclinic.data.local.auth.MedicToolCatalog
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import kotlin.coroutines.cancellation.CancellationException

data class MedicToolItem(
    val id: Int,
    val name: String,
    val description: String,
    val availableCount: Int,
    val icon: ImageVector = Icons.Default.HomeRepairService,
    val iconName: String = "HomeRepairService"
)

data class MedicToolCatalogUIState(
    val tools: List<MedicToolItem> = emptyList(),
    val isAdmin: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val onRefresh: () -> Unit = {}
)

@HiltViewModel
class MedicToolCatalogVM @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _syncState = MutableStateFlow(CatalogSyncState())

    val uiState: StateFlow<MedicToolCatalogUIState> = combine(
        activityRepository.observeMedicToolCatalog(),
        authRepository.currentAuth,
        _syncState
    ) { entities, auth, sync ->
        val isAdmin = auth?.email?.lowercase() == "admin@umn.ac.id" || auth?.role.equals("Admin", ignoreCase = true)
        val mappedTools = entities.map { entity ->
            MedicToolItem(
                id = entity.toolId,
                name = entity.toolName,
                description = entity.description,
                availableCount = entity.availableQuantity,
                icon = entity.iconName.toMedicToolIcon(),
                iconName = entity.iconName
            )
        }

        MedicToolCatalogUIState(
            tools = mappedTools,
            isAdmin = isAdmin,
            isRefreshing = sync.isRefreshing,
            errorMessage = sync.errorMessage,
            onRefresh = ::refreshCatalog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MedicToolCatalogUIState(
            isRefreshing = true,
            onRefresh = ::refreshCatalog
        )
    )

    init {
        refreshCatalog()
    }

    fun saveTool(tool: MedicToolCatalog) {
        viewModelScope.launch {
            try {
                activityRepository.saveMedicTool(tool)
            } catch (_: Exception) {}
        }
    }

    fun deleteTool(toolId: Int) {
        viewModelScope.launch {
            try {
                activityRepository.deleteMedicTool(toolId)
            } catch (_: Exception) {}
        }
    }

    private fun refreshCatalog() {
        if (_syncState.value.isRefreshing) return

        viewModelScope.launch {
            _syncState.update { it.copy(isRefreshing = true, errorMessage = null) }
            try {
                activityRepository.refreshMedicToolCatalog()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _syncState.update {
                    it.copy(errorMessage = e.message ?: "Unable to refresh catalog. Showing cached items.")
                }
            } finally {
                _syncState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private data class CatalogSyncState(
        val isRefreshing: Boolean = false,
        val errorMessage: String? = null
    )
}

fun String.toMedicToolIcon(): ImageVector = when (this) {
    "MedicalServices" -> Icons.Default.MedicalServices
    "Thermostat" -> Icons.Default.Thermostat
    "MonitorHeart" -> Icons.Default.MonitorHeart
    "LocalHospital" -> Icons.Default.LocalHospital
    "Air" -> Icons.Default.Air
    "Healing" -> Icons.Default.Healing
    else -> Icons.Default.HomeRepairService
}
