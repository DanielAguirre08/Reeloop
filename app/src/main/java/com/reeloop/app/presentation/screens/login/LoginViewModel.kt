package com.reeloop.app.presentation.screens.login

import androidx.lifecycle.ViewModel
import com.reeloop.app.presentation.event.UiEvent
import com.reeloop.app.presentation.event.UiEventBus
import com.reeloop.app.presentation.common.SnackbarTipo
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
    private val iniciarSesion: IniciarSesionUseCase,
    private val eventBus: UiEventBus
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
                .onSuccess { usuario ->
                    _uiState.update {
                        it.copy(clave = "", estaCargando = false, sesionIniciada = true)
                    }
                    eventBus.lanzarEvento(
                        UiEvent.MostrarSnackbar("Bienvenido, ${usuario.nombre}", SnackbarTipo.SUCCESS)
                    )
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
