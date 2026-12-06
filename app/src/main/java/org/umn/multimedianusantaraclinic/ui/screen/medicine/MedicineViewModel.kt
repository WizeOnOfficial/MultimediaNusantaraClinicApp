package org.umn.multimedianusantaraclinic.ui.screen.medicine

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import org.umn.multimedianusantaraclinic.R

enum class StockStatus {
    AVAILABLE, LIMITED, UNAVAILABLE
}

data class MedicineItem(
    val id: String,
    val name: String,
    val price: String,
    val rawPrice: Int,
    val imageRes: Int = R.drawable.paracetamol,
    val stockStatus: StockStatus = StockStatus.AVAILABLE,
    val composition: String = "per 5ml: Mg(OH)2 200 mg, Al(OH)3 200 mg, Simetikon 20 mg",
    val indication: String = "Refluks esofagitis, Rasa panas pada ulu hati, rasa tidak enak pada perut, gastritis, esofagitis peptikum, & hernia hiatus, kembung (gas), pemeriksaan endoskopik.",
    val category: String = "Digestive",
    var isAddedToCart: Boolean = false,
    var quantity: Int = 0
)

@HiltViewModel
class MedicineViewModel @Inject constructor() : ViewModel() {
    private val _medicines = mutableStateListOf(
        MedicineItem(
            id = "med_1",
            name = "MYLANTA SUSPENSI 150ML (1 BOTOL) (per Botol)",
            price = "Rp54.406",
            rawPrice = 54406,
            stockStatus = StockStatus.AVAILABLE,
            isAddedToCart = true,
            quantity = 1
        ),
        MedicineItem(
            id = "med_2",
            name = "MYLANTA SUSPENSI 50ML (1 BOTOL) (per Botol)",
            price = "Rp20.253",
            rawPrice = 20253,
            stockStatus = StockStatus.AVAILABLE,
            isAddedToCart = true,
            quantity = 1
        ),
        MedicineItem(
            id = "med_3",
            name = "MYLANTA TABLET STRIP (1 STRIP ISI 10 TABLET) (per Strip)",
            price = "Rp10.922",
            rawPrice = 10922,
            stockStatus = StockStatus.AVAILABLE
        ),
        MedicineItem(
            id = "med_4",
            name = "PLANTACID FORTE SUSPENSI 100ML (1 BOTOL)",
            price = "Rp45.437",
            rawPrice = 45437,
            stockStatus = StockStatus.AVAILABLE
        ),
        MedicineItem(
            id = "med_5",
            name = "MYLANTA SUSPENSI 50ML (1 BOTOL) (per Botol)",
            price = "Rp20.253",
            rawPrice = 20253,
            stockStatus = StockStatus.LIMITED
        ),
        MedicineItem(
            id = "med_6",
            name = "MYLANTA SUSPENSI 50ML (1 BOTOL) (per Botol)",
            price = "Rp20.253",
            rawPrice = 20253,
            stockStatus = StockStatus.UNAVAILABLE
        )
    )

    val medicines: List<MedicineItem> get() = _medicines

    val searchQuery = mutableStateOf("")

    // Successfully added to cart dialog state
    val recentlyAddedItem = mutableStateOf<MedicineItem?>(null)

    fun getMedicine(id: String): MedicineItem? {
        return _medicines.find { it.id == id }
    }

    fun addToCart(item: MedicineItem) {
        val index = _medicines.indexOfFirst { it.id == item.id }
        if (index != -1) {
            val current = _medicines[index]
            if (!current.isAddedToCart) {
                _medicines[index] = current.copy(isAddedToCart = true, quantity = 1)
                recentlyAddedItem.value = _medicines[index]
            }
        }
    }

    fun removeFromCart(item: MedicineItem) {
        val index = _medicines.indexOfFirst { it.id == item.id }
        if (index != -1) {
            _medicines[index] = _medicines[index].copy(isAddedToCart = false, quantity = 0)
        }
    }

    fun updateQuantity(id: String, delta: Int) {
        val index = _medicines.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = _medicines[index]
            val newQty = (current.quantity + delta).coerceAtLeast(0)
            _medicines[index] = current.copy(
                quantity = newQty,
                isAddedToCart = newQty > 0
            )
        }
    }

    fun dismissAddedDialog() {
        recentlyAddedItem.value = null
    }

    val cartItems: List<MedicineItem>
        get() = _medicines.filter { it.isAddedToCart && it.quantity > 0 }

    val totalPrice: Int
        get() = cartItems.sumOf { it.rawPrice * it.quantity }

    val cartItemCount: Int
        get() = cartItems.sumOf { it.quantity }
}
