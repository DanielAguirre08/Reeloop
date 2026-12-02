package com.reeloop.app.presentation.screens.explorar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.GetObjetosUseCase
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
class ExplorarViewModel @Inject constructor(
    private val getObjetosUseCase: GetObjetosUseCase,
    private val sesion: SesionRepository,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExplorarUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }
            getObjetosUseCase()
                .onSuccess { lista ->
                    val yo = sesion.usuario.value?.id.orEmpty()
                    // Solo lo que se puede pedir: disponible y que no sea mío.
                    val visibles = lista.filter {
                        it.estado == Opciones.DISPONIBLE &&
                            it.propietarioId != yo &&
                            it.modalidad in Opciones.modalidades
                    }
                    _uiState.update { it.copy(objetos = visibles, estaCargando = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(
                        UiEvent.MostrarSnackbar(error.message ?: "No se pudo cargar", SnackbarTipo.ERROR)
                    )
                }
        }
    }

    fun onBusquedaChange(valor: String) = _uiState.update { it.copy(busqueda = valor) }
    fun onFiltroModalidad(valor: String) = _uiState.update { it.copy(filtroModalidad = valor) }
}
