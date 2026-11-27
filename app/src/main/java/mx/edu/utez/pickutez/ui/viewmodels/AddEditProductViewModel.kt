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
import mx.edu.utez.pickutez.data.repository.ProductRepository

val PRODUCT_TYPES = listOf("Comida", "Bebida", "Snack")

data class AddEditProductUiState(
    val isEditMode: Boolean = false,
    val productId: Int? = null,
    val nombre: String = "",
    val tipo: String = PRODUCT_TYPES.first(),
    val descripcion: String = "",
    val precio: String = "",
    val localImagePath: String? = null,
    val remoteImageFilename: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

sealed interface AddEditProductEvent {
    data class SavedSuccess(val message: String) : AddEditProductEvent
}

class AddEditProductViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditProductUiState())
    val uiState: StateFlow<AddEditProductUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddEditProductEvent>()
    val events: SharedFlow<AddEditProductEvent> = _events.asSharedFlow()

    fun loadProductForEdit(productId: Int?) {
        if (productId == null || productId <= 0) return
        viewModelScope.launch {
            val existing = productRepository.getProductById(productId) ?: return@launch
            _uiState.update {
                it.copy(
                    isEditMode = true,
                    productId = existing.id,
                    nombre = existing.nombre,
                    tipo = existing.tipo,
                    descripcion = existing.descripcion,
                    precio = existing.precio.toString(),
                    localImagePath = existing.localImagePath,
                    remoteImageFilename = existing.imageFilename
                )
            }
        }
    }

    fun onNombreChange(value: String) = _uiState.update { it.copy(nombre = value, errorMessage = null) }
    fun onTipoChange(value: String) = _uiState.update { it.copy(tipo = value, errorMessage = null) }
    fun onDescripcionChange(value: String) = _uiState.update { it.copy(descripcion = value, errorMessage = null) }
    fun onPrecioChange(value: String) = _uiState.update { it.copy(precio = value, errorMessage = null) }

    fun onPhotoCaptured(filePath: String) {
        _uiState.update { it.copy(localImagePath = filePath) }
    }

    fun saveProduct() {
        val state = _uiState.value
        val precio = state.precio.replace(",", ".").toDoubleOrNull()
        if (state.nombre.isBlank() || state.descripcion.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El nombre y la descripción son obligatorios") }
            return
        }
        if (precio == null || precio <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Ingresa un precio válido") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            if (state.isEditMode && state.productId != null) {
                productRepository.updateProduct(
                    productId = state.productId,
                    nombre = state.nombre.trim(),
                    tipo = state.tipo,
                    descripcion = state.descripcion.trim(),
                    precio = precio
                )
                _uiState.update { it.copy(isSaving = false) }
                _events.emit(AddEditProductEvent.SavedSuccess("Producto actualizado"))
            } else {
                val result = productRepository.createProduct(
                    nombre = state.nombre.trim(),
                    tipo = state.tipo,
                    descripcion = state.descripcion.trim(),
                    precio = precio,
                    localImagePath = state.localImagePath
                )
                _uiState.update { it.copy(isSaving = false) }
                val synced = result.getOrDefault(false)
                val msg = if (synced) {
                    "Producto publicado en la nube"
                } else {
                    "Guardado sin conexión: se sincronizará automáticamente"
                }
                _events.emit(AddEditProductEvent.SavedSuccess(msg))
            }
        }
    }
}
