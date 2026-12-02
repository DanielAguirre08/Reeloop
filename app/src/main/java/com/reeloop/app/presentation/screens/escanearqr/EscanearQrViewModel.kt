package com.reeloop.app.presentation.screens.escanearqr

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Acuerdo
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.ConfirmarAcuerdoUseCase
import com.reeloop.app.domain.usecase.GetAcuerdosUseCase
import com.reeloop.app.presentation.common.SnackbarTipo
import com.reeloop.app.presentation.event.UiEvent
import com.reeloop.app.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EscanearQrViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAcuerdos: GetAcuerdosUseCase,
    private val confirmarAcuerdo: ConfirmarAcuerdoUseCase,
    private val sesion: SesionRepository,
    private val eventos: UiEventBus
) : ViewModel() {
    private val idInicial = savedStateHandle.get<String>("id").orEmpty()
    private val _uiState = MutableStateFlow(EscanearQrUiState(idSeleccionado = idInicial))
    val uiState = _uiState.asStateFlow()

    init { cargarPendientes() }

    fun cargarPendientes() { viewModelScope.launch {
        _uiState.update { it.copy(estaCargando = true, error = "") }
        val usuarioId = sesion.usuario.value?.id.orEmpty()
        getAcuerdos().onSuccess { todos ->
            val pendientes = todos.filter { it.solicitanteId == usuarioId && it.estado == Acuerdo.ACEPTADO }
            val seleccion = when {
                pendientes.any { it.id == _uiState.value.idSeleccionado } -> _uiState.value.idSeleccionado
                pendientes.size == 1 -> pendientes.first().id
                else -> ""
            }
            _uiState.update { it.copy(pendientes = pendientes, idSeleccionado = seleccion, estaCargando = false, cargaFinalizada = true) }
        }.onFailure { error ->
            _uiState.update { it.copy(estaCargando = false, cargaFinalizada = true, error = error.message.orEmpty()) }
            mostrarError(error.message ?: "No se pudieron cargar los acuerdos")
        }
    } }

    fun seleccionarObjeto(id: String) = _uiState.update { it.copy(idSeleccionado = id, error = "") }

    fun onQrLeido(texto: String) {
        val id = _uiState.value.idSeleccionado
        if (id.isBlank()) { viewModelScope.launch { mostrarError("Selecciona el acuerdo que vas a confirmar") }; return }
        if (!texto.startsWith("reloop:user:")) { viewModelScope.launch { mostrarError("Ese QR no pertenece a ReLoop") }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, error = "") }
            confirmarAcuerdo(id, texto).onSuccess { acuerdo ->
                _uiState.update { it.copy(estaCargando = false, idEntregado = acuerdo.objetoSolicitadoId) }
                eventos.lanzarEvento(UiEvent.MostrarSnackbar("¡Entrega confirmada!", SnackbarTipo.SUCCESS))
            }.onFailure { error ->
                _uiState.update { it.copy(estaCargando = false, error = error.message.orEmpty()) }
                mostrarError(error.message ?: "No se pudo confirmar")
            }
        }
    }

    fun onEscaneoFallido() { viewModelScope.launch { mostrarError("No se pudo leer el código QR") } }
    fun consumirNavegacion() = _uiState.update { it.copy(idEntregado = "") }
    private suspend fun mostrarError(mensaje: String) = eventos.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.ERROR))
}
