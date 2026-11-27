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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.edu.utez.pickutez.data.local.entity.ProductEntity
import mx.edu.utez.pickutez.data.repository.ProductRepository

data class MenuUiState(
    val products: List<ProductEntity> = emptyList(),
    val isRefreshing: Boolean = false
)

sealed interface MenuEvent {
    data class ShowMessage(val message: String) : MenuEvent
}

class MenuViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)

    private val _events = MutableSharedFlow<MenuEvent>()
    val events: SharedFlow<MenuEvent> = _events.asSharedFlow()

    val uiState: StateFlow<MenuUiState> = combine(
        productRepository.observeProducts(),
        _isRefreshing
    ) { products, refreshing ->
        MenuUiState(products = products, isRefreshing = refreshing)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MenuUiState())

    init {
        refreshProducts()
    }

    fun refreshProducts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            productRepository.refreshProductsFromRemote()
                .onFailure {
                    _events.emit(MenuEvent.ShowMessage("Modo sin conexión: mostrando caché local"))
                }
            _isRefreshing.value = false
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            productRepository.deleteProduct(productId)
            _events.emit(MenuEvent.ShowMessage("Producto eliminado"))
        }
    }
}
