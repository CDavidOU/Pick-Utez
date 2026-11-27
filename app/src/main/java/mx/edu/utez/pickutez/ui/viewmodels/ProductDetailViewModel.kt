package mx.edu.utez.pickutez.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.edu.utez.pickutez.data.local.entity.ProductEntity
import mx.edu.utez.pickutez.data.repository.CartRepository
import mx.edu.utez.pickutez.data.repository.ProductRepository

sealed interface ProductDetailEvent {
    data class AddedToCart(val message: String) : ProductDetailEvent
}

class ProductDetailViewModel(
    private val productId: Int,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    val product: StateFlow<ProductEntity?> = productRepository.observeProductById(productId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _events = MutableSharedFlow<ProductDetailEvent>()
    val events: SharedFlow<ProductDetailEvent> = _events.asSharedFlow()

    fun addToCart() {
        val current = product.value ?: return
        viewModelScope.launch {
            cartRepository.addProduct(current)
            _events.emit(ProductDetailEvent.AddedToCart("${current.nombre} agregado al carrito"))
        }
    }
}
