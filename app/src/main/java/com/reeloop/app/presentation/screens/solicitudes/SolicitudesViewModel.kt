package com.reeloop.app.presentation.screens.solicitudes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.AceptarSolicitudUseCase
import com.reeloop.app.domain.usecase.GetObjetosUseCase
import com.reeloop.app.domain.usecase.RechazarSolicitudUseCase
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
    private val getObjetosUseCase: GetObjetosUseCase,
    private val aceptarSolicitudUseCase: AceptarSolicitudUseCase,
    private val rechazarSolicitudUseCase: RechazarSolicitudUseCase,
    private val sesionRepository: SesionRepository,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(SolicitudesUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiarPestana(pestana: String) {
        if (pestana == SolicitudesUiState.RECIBIDAS || pestana == SolicitudesUiState.ENVIADAS) {
            _uiState.update { it.copy(pestana = pestana) }
        }
    }

    fun cargarSolicitudes() {
        viewModelScope.launch { cargarInterno(mostrarCarga = true) }
    }

    fun aceptar(id: String) {
        ejecutarAccion(id, "Solicitud aceptada") { aceptarSolicitudUseCase(id) }
    }

    fun rechazar(id: String) {
        ejecutarAccion(id, "Solicitud rechazada") { rechazarSolicitudUseCase(id) }
    }

    private fun ejecutarAccion(
        id: String,
        mensajeExito: String,
        accion: suspend () -> Result<Objeto>
    ) {
        if (_uiState.value.idEnProceso.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(idEnProceso = id) }
            accion()
                .onSuccess {
                    eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensajeExito, SnackbarTipo.SUCCESS))
                    cargarInterno(mostrarCarga = false)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(idEnProceso = "") }
                    mostrarError(error)
                }
        }
    }

    private suspend fun cargarInterno(mostrarCarga: Boolean) {
        if (mostrarCarga) _uiState.update { it.copy(estaCargando = true) }
        val usuarioId = sesionRepository.usuario.value?.id.orEmpty()
        getObjetosUseCase()
            .onSuccess { objetos ->
                val activos = setOf(Opciones.SOLICITADO, Opciones.ACEPTADO)
                _uiState.update { actual ->
                    actual.copy(
                        recibidas = objetos.filtrarSolicitudes {
                            it.propietarioId == usuarioId && it.estado in activos
                        },
                        enviadas = objetos.filtrarSolicitudes {
                            it.solicitanteId == usuarioId && it.estado in activos
                        },
                        estaCargando = false,
                        idEnProceso = ""
                    )
                }
            }
            .onFailure { error ->
                _uiState.update { it.copy(estaCargando = false, idEnProceso = "") }
                mostrarError(error)
            }
    }

    private fun List<Objeto>.filtrarSolicitudes(
        condicion: (Objeto) -> Boolean
    ): List<Objeto> = filter(condicion).sortedByDescending { it.fechaSolicitado }

    private suspend fun mostrarError(error: Throwable) {
        eventBus.lanzarEvento(
            UiEvent.MostrarSnackbar(
                error.message ?: "No se pudieron cargar las solicitudes",
                SnackbarTipo.ERROR
            )
        )
    }
}
