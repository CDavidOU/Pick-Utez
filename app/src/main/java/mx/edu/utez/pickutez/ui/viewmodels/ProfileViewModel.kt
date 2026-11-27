package mx.edu.utez.pickutez.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.edu.utez.pickutez.data.local.UserPreferencesRepository
import mx.edu.utez.pickutez.data.repository.AuthRepository
import mx.edu.utez.pickutez.data.repository.CartRepository

data class ProfileUiState(
    val matricula: String = "",
    val nombres: String = "",
    val apellidos: String = "",
    val correo: String = "",
    val telefono: String = "",
    val isSaving: Boolean = false
)

sealed interface ProfileEvent {
    data object LoggedOut : ProfileEvent
    data class ShowMessage(val message: String) : ProfileEvent
}

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val cartRepository: CartRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProfileEvent>()
    val events: SharedFlow<ProfileEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val session = preferencesRepository.userSessionFlow.first()
            val user = authRepository.getUser(session.matricula)
            _uiState.update {
                it.copy(
                    matricula = session.matricula,
                    nombres = session.nombres,
                    apellidos = session.apellidos,
                    correo = user?.correo ?: "",
                    telefono = user?.telefono ?: ""
                )
            }
        }
    }

    fun onNombresChange(value: String) = _uiState.update { it.copy(nombres = value) }
    fun onApellidosChange(value: String) = _uiState.update { it.copy(apellidos = value) }
    fun onCorreoChange(value: String) = _uiState.update { it.copy(correo = value) }
    fun onTelefonoChange(value: String) = _uiState.update { it.copy(telefono = value) }

    fun saveProfile() {
        val state = _uiState.value
        if (state.nombres.isBlank() || state.apellidos.isBlank()) {
            viewModelScope.launch { _events.emit(ProfileEvent.ShowMessage("Nombre y apellidos son obligatorios")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            authRepository.updateProfile(
                matricula = state.matricula,
                nombres = state.nombres.trim(),
                apellidos = state.apellidos.trim(),
                correo = state.correo.trim(),
                telefono = state.telefono.trim()
            )
            _uiState.update { it.copy(isSaving = false) }
            _events.emit(ProfileEvent.ShowMessage("Datos personales actualizados"))
        }
    }

    fun logout() {
        viewModelScope.launch {
            cartRepository.clear()
            authRepository.logout()
            _events.emit(ProfileEvent.LoggedOut)
        }
    }
}
