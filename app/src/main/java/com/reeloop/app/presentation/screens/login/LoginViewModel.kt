package com.reeloop.app.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.usecase.IniciarSesionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val iniciarSesion: IniciarSesionUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiarCorreo(correo: String) {
        _uiState.update { it.copy(correo = correo, error = "") }
    }

    fun cambiarClave(clave: String) {
        _uiState.update { it.copy(clave = clave, error = "") }
    }

    fun entrar() {
        val estado = _uiState.value
        if (estado.estaCargando || estado.sesionIniciada) return

        _uiState.update { it.copy(estaCargando = true, error = "") }
        viewModelScope.launch {
            iniciarSesion(estado.correo, estado.clave)
                .onSuccess {
                    _uiState.update {
                        it.copy(clave = "", estaCargando = false, sesionIniciada = true)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            estaCargando = false,
                            error = error.message ?: "No se pudo iniciar sesión"
                        )
                    }
                }
        }
    }
}
