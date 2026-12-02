package com.reeloop.app.presentation.screens.escanearqr

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.ConfirmarEntregaUseCase
import com.reeloop.app.domain.usecase.GetObjetosUseCase
import com.reeloop.app.presentation.common.SnackbarTipo
import com.reeloop.app.presentation.event.UiEvent
import com.reeloop.app.presentation.event.UiEventBus
import com.reeloop.app.util.CodigoQr
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EscanearQrViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getObjetosUseCase: GetObjetosUseCase,
    private val confirmarEntregaUseCase: ConfirmarEntregaUseCase,
    private val sesionRepository: SesionRepository,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val idInicial: String = savedStateHandle.get<String>("id").orEmpty()
    private val _uiState = MutableStateFlow(EscanearQrUiState(idSeleccionado = idInicial))
    val uiState = _uiState.asStateFlow()

    init {
        cargarPendientes()
    }

    fun cargarPendientes() {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, error = "") }
            val usuarioId = sesionRepository.usuario.value?.id.orEmpty()
            getObjetosUseCase()
                .onSuccess { objetos ->
                    val pendientes = objetos.filter {
                        it.solicitanteId == usuarioId && it.estado == Opciones.ACEPTADO
                    }.sortedByDescending { it.fechaSolicitado }
                    val seleccionActual = _uiState.value.idSeleccionado
                    val seleccion = when {
                        pendientes.any { it.id == seleccionActual } -> seleccionActual
                        pendientes.size == 1 -> pendientes.first().id
                        else -> ""
                    }
                    _uiState.update {
                        it.copy(
                            pendientes = pendientes,
                            idSeleccionado = seleccion,
                            estaCargando = false,
                            cargaFinalizada = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(estaCargando = false, cargaFinalizada = true, error = error.message.orEmpty())
                    }
                    mostrarError(error.message ?: "No se pudieron cargar las entregas")
                }
        }
    }

    fun seleccionarObjeto(id: String) {
        _uiState.update { it.copy(idSeleccionado = id, error = "") }
    }

    fun cambiarCodigo(valor: String) {
        _uiState.update {
            it.copy(codigo = valor.filter(Char::isDigit).take(6), error = "")
        }
    }

    fun confirmarSeleccionado() {
        val state = _uiState.value
        if (state.idSeleccionado.isBlank()) {
            viewModelScope.launch { mostrarError("Selecciona una entrega pendiente") }
            _uiState.update { it.copy(error = "Selecciona una entrega pendiente") }
            return
        }
        confirmar(state.idSeleccionado, state.codigo)
    }

    fun onQrLeido(texto: String) {
        val datos = CodigoQr.leer(texto)
        if (datos == null) {
            _uiState.update { it.copy(error = "Ese QR no es de ReLoop") }
            viewModelScope.launch { mostrarError("Ese QR no es de ReLoop") }
            return
        }
        _uiState.update { it.copy(idSeleccionado = datos.first, codigo = datos.second, error = "") }
        confirmar(datos.first, datos.second)
    }

    fun onEscaneoFallido() {
        viewModelScope.launch { mostrarError("No se pudo leer el código QR") }
    }

    fun consumirNavegacion() {
        _uiState.update { it.copy(idEntregado = "") }
    }

    private fun confirmar(id: String, codigo: String) {
        if (_uiState.value.estaCargando) return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true, error = "") }
            confirmarEntregaUseCase(id, codigo)
                .onSuccess {
                    _uiState.update {
                        it.copy(estaCargando = false, idEntregado = id, error = "")
                    }
                    eventBus.lanzarEvento(
                        UiEvent.MostrarSnackbar("¡Entrega confirmada!", SnackbarTipo.SUCCESS)
                    )
                }
                .onFailure { error ->
                    val mensaje = error.message ?: "No se pudo confirmar la entrega"
                    _uiState.update { it.copy(estaCargando = false, error = mensaje) }
                    mostrarError(mensaje)
                }
        }
    }

    private suspend fun mostrarError(mensaje: String) {
        eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.ERROR))
    }
}
