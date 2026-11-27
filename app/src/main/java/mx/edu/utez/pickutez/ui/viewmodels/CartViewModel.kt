package mx.edu.utez.pickutez.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.edu.utez.pickutez.data.local.UserPreferencesRepository
import mx.edu.utez.pickutez.data.local.entity.CartItemEntity
import mx.edu.utez.pickutez.data.repository.CartRepository
import mx.edu.utez.pickutez.data.repository.OrderRepository

data class CartUiState(
    val items: List<CartItemEntity> = emptyList(),
    val total: Double = 0.0,
    val isProcessing: Boolean = false,
    val errorMessage: String? = null
)

sealed interface CartEvent {
    data class OrderPlaced(val message: String) : CartEvent
}

class CartViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _isProcessing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<CartEvent>()
    val events: SharedFlow<CartEvent> = _events.asSharedFlow()

    val uiState: StateFlow<CartUiState> = combine(
        cartRepository.observeCart(),
        _isProcessing,
        _errorMessage
    ) { items, processing, error ->
        CartUiState(
            items = items,
            total = items.sumOf { it.precio * it.cantidad },
            isProcessing = processing,
            errorMessage = error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartUiState())

    fun increase(item: CartItemEntity) {
        viewModelScope.launch { cartRepository.changeQuantity(item.productId, item.cantidad + 1) }
    }

    fun decrease(item: CartItemEntity) {
        viewModelScope.launch { cartRepository.changeQuantity(item.productId, item.cantidad - 1) }
    }

    fun remove(item: CartItemEntity) {
        viewModelScope.launch { cartRepository.removeItem(item.productId) }
    }

    /** metodoPago: PaymentMethod.EFECTIVO o PaymentMethod.TARJETA */
    fun checkout(metodoPago: String) {
        val items = uiState.value.items
        if (items.isEmpty()) {
            _errorMessage.value = "Tu carrito está vacío"
            return
        }
        viewModelScope.launch {
            _isProcessing.value = true
            _errorMessage.value = null
            val session = preferencesRepository.userSessionFlow.first()
            orderRepository.createOrder(session.matricula, metodoPago, items)
                .onSuccess { order ->
                    cartRepository.clear()
                    _events.emit(CartEvent.OrderPlaced("Pedido #${order.id} enviado a la cafetería"))
                }
                .onFailure { error ->
                    _errorMessage.value = error.message
                }
            _isProcessing.value = false
        }
    }
}
