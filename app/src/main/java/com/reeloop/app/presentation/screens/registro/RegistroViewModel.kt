package com.reeloop.app.presentation.screens.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.usecase.RegistrarUsuarioUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val registrarUsuario: RegistrarUsuarioUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiarNombre(nombre: String) {
        _uiState.update { it.copy(nombre = nombre, error = "") }
    }

    fun cambiarCorreo(correo: String) {
        _uiState.update { it.copy(correo = correo, error = "") }
    }

    fun cambiarClave(clave: String) {
        _uiState.update { it.copy(clave = clave, error = "") }
    }

    fun cambiarConfirmacion(confirmar: String) {
        _uiState.update { it.copy(confirmar = confirmar, error = "") }
    }

    fun aceptarTerminos(aceptaTerminos: Boolean) {
        _uiState.update { it.copy(aceptaTerminos = aceptaTerminos, error = "") }
    }

    fun registrar() {
        val estado = _uiState.value
        if (estado.estaCargando || estado.registrado) return

        val error = when {
            estado.clave != estado.confirmar -> "Las contraseñas no coinciden"
            !estado.aceptaTerminos -> "Debes aceptar los términos"
            else -> ""
        }
        if (error.isNotEmpty()) {
            _uiState.update { it.copy(error = error) }
            return
        }

        _uiState.update { it.copy(estaCargando = true, error = "") }
        viewModelScope.launch {
            registrarUsuario(estado.nombre, estado.correo, estado.clave)
                .onSuccess { _uiState.value = RegistroUiState(registrado = true) }
                .onFailure { causa ->
                    _uiState.update {
                        it.copy(
                            estaCargando = false,
                            error = causa.message ?: "No se pudo crear la cuenta"
                        )
                    }
                }
        }
    }
}
