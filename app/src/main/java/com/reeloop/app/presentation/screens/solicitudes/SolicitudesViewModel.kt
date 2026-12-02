package com.reeloop.app.presentation.screens.solicitudes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Acuerdo
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.AceptarAcuerdoUseCase
import com.reeloop.app.domain.usecase.GetAcuerdosUseCase
import com.reeloop.app.domain.usecase.RechazarAcuerdoUseCase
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
class SolicitudesViewModel @Inject constructor(
    private val getAcuerdos: GetAcuerdosUseCase,
    private val aceptarAcuerdo: AceptarAcuerdoUseCase,
    private val rechazarAcuerdo: RechazarAcuerdoUseCase,
    private val sesion: SesionRepository,
    private val eventos: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(SolicitudesUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiarPestana(valor: String) = _uiState.update { it.copy(pestana = valor) }
    fun cargarSolicitudes() { viewModelScope.launch { cargar(true) } }
    fun aceptar(id: String) = ejecutar(id, "Solicitud aceptada") { aceptarAcuerdo(id) }
    fun rechazar(id: String) = ejecutar(id, "Solicitud rechazada") { rechazarAcuerdo(id) }

    private fun ejecutar(id: String, mensaje: String, accion: suspend () -> Result<Acuerdo>) {
        if (_uiState.value.idEnProceso.isNotBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(idEnProceso = id) }
            accion().onSuccess {
                eventos.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.SUCCESS))
                cargar(false)
            }.onFailure { throwable ->
                _uiState.update { it.copy(idEnProceso = "") }
                mostrarError(throwable.message ?: "No se pudo completar la acción")
            }
        }
    }

    private suspend fun cargar(mostrarCarga: Boolean) {
        if (mostrarCarga) _uiState.update { it.copy(estaCargando = true) }
        val usuarioId = sesion.usuario.value?.id.orEmpty()
        getAcuerdos().onSuccess { acuerdos ->
            val activos = setOf(Acuerdo.PENDIENTE, Acuerdo.ACEPTADO)
            _uiState.update { actual -> actual.copy(
                recibidas = acuerdos.filter { it.propietarioId == usuarioId && it.estado in activos }.sortedByDescending { it.fechaCreado },
                enviadas = acuerdos.filter { it.solicitanteId == usuarioId && it.estado in activos }.sortedByDescending { it.fechaCreado },
                estaCargando = false, idEnProceso = ""
            ) }
        }.onFailure { throwable ->
            _uiState.update { it.copy(estaCargando = false, idEnProceso = "") }
            mostrarError(throwable.message ?: "No se pudieron cargar las solicitudes")
        }
    }

    private suspend fun mostrarError(mensaje: String) = eventos.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.ERROR))
}
