package org.umn.multimedianusantaraclinic.ui.screen.medicine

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
import org.umn.multimedianusantaraclinic.data.local.auth.MedicineCatalog
import org.umn.multimedianusantaraclinic.data.repository.ActivityRepository
import org.umn.multimedianusantaraclinic.data.repository.AuthRepository
import org.umn.multimedianusantaraclinic.data.repository.MedicineCartLine
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import kotlin.collections.emptyMap

enum class StockStatus {
    AVAILABLE, LIMITED, UNAVAILABLE
}

data class MedicineItem(
    val id: Int,
    val name: String,
    val price: String,
    val rawPrice: Int,
    val availableQuantity: Int,
    val imageUrl: String? = null,
    val imageRes: Int = R.drawable.paracetamol,
    val stockStatus: StockStatus = StockStatus.AVAILABLE,
    val composition: String = "",
    val indication: String = "",
    val category: String = "General",
    val isAddedToCart: Boolean = false,
    val quantity: Int = 0
)

sealed interface MedicineEvent {
    data class SearchQueryChanged(val query: String) : MedicineEvent
    data class AddToCart(val item: MedicineItem) : MedicineEvent
    data class RemoveFromCart(val item: MedicineItem) : MedicineEvent
    data class UpdateQuantity(val medicineId: Int, val delta: Int) : MedicineEvent
    data object DismissAddedDialog : MedicineEvent
    data class PickupNoteChanged(val note: String) : MedicineEvent
    data object RefreshCatalog : MedicineEvent
    data object SubmitOrder : MedicineEvent
    data object ConsumeOrderSubmission : MedicineEvent
    data class SaveMedicineItem(val item: MedicineCatalog) : MedicineEvent
    data class DeleteMedicineItem(val medicineId: Int) : MedicineEvent
}

data class MedicineUIState(
    val medicines: List<MedicineItem> = emptyList(),
    val isAdmin: Boolean = false,
    val searchQuery: String = "",
    val pickupNote: String = "",
    val recentlyAddedItem: MedicineItem? = null,
    val isLoadingCatalog: Boolean = false,
    val catalogError: String? = null,
    val isSubmittingOrder: Boolean = false,
    val orderSubmitted: Boolean = false,
    val orderError: String? = null,
    val onEvent: (MedicineEvent) -> Unit = {}
) {
    val filteredMedicines: List<MedicineItem>
        get() = if (searchQuery.isBlank()) {
            medicines
        } else {
            medicines.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }
        }

    val cartItems: List<MedicineItem>
        get() = medicines.filter { it.isAddedToCart && it.quantity > 0 }

    val totalPrice: Int
        get() = cartItems.sumOf { it.rawPrice * it.quantity }

    val formattedTotalPrice: String
        get() {
            val formatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))
            return "Rp${formatter.format(totalPrice)}"
        }

    val cartItemCount: Int
        get() = cartItems.sumOf { it.quantity }

    fun getMedicine(id: Int): MedicineItem? = medicines.find { it.id == id }
}

private data class MedicineTransientState(
    val searchQuery: String = "",
    val pickupNote: String = "",
    val recentlyAddedItem: MedicineItem? = null,
    val isLoadingCatalog: Boolean = false,
    val catalogError: String? = null,
    val isSubmittingOrder: Boolean = false,
    val orderSubmitted: Boolean = false,
    val orderError: String? = null
)

@HiltViewModel
class MedicineViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val rupiahFormatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

    private val _cartQuantities = MutableStateFlow<Map<Int, Int>>(emptyMap())
    private val _transient = MutableStateFlow(MedicineTransientState(isLoadingCatalog = true))

    val uiState: StateFlow<MedicineUIState> = combine(
        activityRepository.observeMedicineCatalog(),
        _cartQuantities,
        authRepository.currentAuth,
        _transient
    ) { catalogEntities, cartMap, auth, transient ->
        val isAdmin = auth?.email?.lowercase() == "admin@umn.ac.id" || auth?.role.equals("Admin", ignoreCase = true)
        val items = catalogEntities.map { entity ->
            val rawPriceInt = entity.price.toInt()
            val clampedQty = (cartMap[entity.medicineId] ?: 0)
                .coerceIn(0, entity.availableQuantity)

            MedicineItem(
                id = entity.medicineId,
                name = entity.medicineName,
                price = "Rp${rupiahFormatter.format(rawPriceInt)}",
                rawPrice = rawPriceInt,
                availableQuantity = entity.availableQuantity,
                imageUrl = entity.imageUrl,
                stockStatus = entity.availableQuantity.toStockStatus(),
                composition = entity.composition,
                indication = entity.indication,
                category = entity.category,
                isAddedToCart = clampedQty > 0,
                quantity = clampedQty
            )
        }

        MedicineUIState(
            medicines = items,
            isAdmin = isAdmin,
            searchQuery = transient.searchQuery,
            pickupNote = transient.pickupNote,
            recentlyAddedItem = transient.recentlyAddedItem,
            isLoadingCatalog = transient.isLoadingCatalog,
            catalogError = transient.catalogError,
            isSubmittingOrder = transient.isSubmittingOrder,
            orderSubmitted = transient.orderSubmitted,
            orderError = transient.orderError,
            onEvent = ::onEvent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MedicineUIState(
            isLoadingCatalog = true,
            onEvent = ::onEvent
        )
    )

    init {
        refreshCatalog()
    }

    private fun onEvent(event: MedicineEvent) {
        when (event) {
            is MedicineEvent.SearchQueryChanged -> {
                _transient.update { it.copy(searchQuery = event.query) }
            }
            is MedicineEvent.AddToCart -> addToCart(event.item)
            is MedicineEvent.RemoveFromCart -> {
                _cartQuantities.update { it - event.item.id }
            }
            is MedicineEvent.UpdateQuantity -> updateQuantity(event.medicineId, event.delta)
            MedicineEvent.DismissAddedDialog -> {
                _transient.update { it.copy(recentlyAddedItem = null) }
            }
            is MedicineEvent.PickupNoteChanged -> {
                _transient.update { it.copy(pickupNote = event.note, orderError = null) }
            }
            MedicineEvent.RefreshCatalog -> refreshCatalog()
            MedicineEvent.SubmitOrder -> submitOrder()
            MedicineEvent.ConsumeOrderSubmission -> {
                _transient.update { it.copy(orderSubmitted = false) }
            }
            is MedicineEvent.SaveMedicineItem -> {
                viewModelScope.launch {
                    try {
                        activityRepository.saveMedicine(event.item)
                    } catch (_: Exception) {}
                }
            }
            is MedicineEvent.DeleteMedicineItem -> {
                viewModelScope.launch {
                    try {
                        activityRepository.deleteMedicine(event.medicineId)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    private fun refreshCatalog() {
        viewModelScope.launch {
            _transient.update { it.copy(isLoadingCatalog = true, catalogError = null) }
            try {
                activityRepository.refreshMedicineCatalog()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _transient.update {
                    it.copy(catalogError = e.message ?: "Unable to refresh catalog. Showing cached items.")
                }
            } finally {
                _transient.update { it.copy(isLoadingCatalog = false) }
            }
        }
    }

    private fun addToCart(item: MedicineItem) {
        if (item.availableQuantity <= 0) return
        val currentQty = _cartQuantities.value[item.id] ?: 0
        if (currentQty == 0) {
            _cartQuantities.update { it + (item.id to 1) }
        }
    }

    private fun updateQuantity(medicineId: Int, delta: Int) {
        val maxAvailable = uiState.value.getMedicine(medicineId)?.availableQuantity ?: return
        _cartQuantities.update { currentMap ->
            val currentQty = currentMap[medicineId] ?: 0
            val newQty = (currentQty + delta).coerceIn(0, maxAvailable)
            if (newQty <= 0) currentMap - medicineId else currentMap + (medicineId to newQty)
        }
    }

    private fun submitOrder() {
        val state = uiState.value
        if (state.isSubmittingOrder) return

        if (state.cartItems.isEmpty()) {
            _transient.update { it.copy(orderError = "Your cart is empty.") }
            return
        }

        viewModelScope.launch {
            _transient.update { it.copy(isSubmittingOrder = true, orderError = null) }
            try {
                val lines = state.cartItems.map { item ->
                    MedicineCartLine(
                        medicineId = item.id,
                        imageUrl = item.imageUrl,
                        medicineName = item.name,
                        price = item.rawPrice.toDouble(),
                        orderQuantity = item.quantity
                    )
                }
                activityRepository.submitMedicineOrder(
                    cartLines = lines,
                    pickupNote = state.pickupNote
                )
                _cartQuantities.value = emptyMap()
                _transient.update {
                    it.copy(pickupNote = "", orderSubmitted = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _transient.update {
                    it.copy(orderError = e.message ?: "Failed to submit medicine order.")
                }
            } finally {
                _transient.update { it.copy(isSubmittingOrder = false) }
            }
        }
    }

    private fun Int.toStockStatus(): StockStatus = when {
        this <= 0 -> StockStatus.UNAVAILABLE
        this <= 5 -> StockStatus.LIMITED
        else -> StockStatus.AVAILABLE
    }
}
