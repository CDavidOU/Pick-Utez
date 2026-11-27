package mx.edu.utez.pickutez.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.edu.utez.pickutez.data.remote.dto.OrderDto
import mx.edu.utez.pickutez.data.repository.OrderRepository
import mx.edu.utez.pickutez.data.repository.OrderStatus

data class OrdersUiState(
    val orders: List<OrderDto> = emptyList(),
    val isRefreshing: Boolean = false
)

sealed interface OrdersEvent {
    data class ShowMessage(val message: String) : OrdersEvent
}

class OrdersViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<OrdersEvent>()
    val events: SharedFlow<OrdersEvent> = _events.asSharedFlow()

    init {
        refreshOrders()
    }

    fun refreshOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            orderRepository.getOrders()
                .onSuccess { list ->
                    _uiState.update { it.copy(orders = list.sortedByDescending { o -> o.id }) }
                }
                .onFailure { error ->
                    _events.emit(OrdersEvent.ShowMessage(error.message ?: "Error al cargar pedidos"))
                }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun toggleReady(order: OrderDto) {
        val newStatus = if (order.estado == OrderStatus.LISTO) OrderStatus.PENDIENTE else OrderStatus.LISTO
        viewModelScope.launch {
            orderRepository.updateStatus(order.id, newStatus)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(orders = state.orders.map {
                            if (it.id == order.id) it.copy(estado = newStatus) else it
                        })
                    }
                }
                .onFailure { _events.emit(OrdersEvent.ShowMessage(it.message ?: "Error")) }
        }
    }

    fun deleteOrder(orderId: Int) {
        viewModelScope.launch {
            orderRepository.deleteOrder(orderId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(orders = state.orders.filterNot { it.id == orderId })
                    }
                    _events.emit(OrdersEvent.ShowMessage("Pedido eliminado"))
                }
                .onFailure { _events.emit(OrdersEvent.ShowMessage(it.message ?: "Error")) }
        }
    }
}
