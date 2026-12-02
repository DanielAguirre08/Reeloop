package com.reeloop.app.presentation.screens.misobjetos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
class MisObjetosViewModel @Inject constructor(
    private val getObjetosUseCase: GetObjetosUseCase,
    private val sesion: SesionRepository,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(MisObjetosUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }
            getObjetosUseCase()
                .onSuccess { lista ->
                    val yo = sesion.usuario.value?.id.orEmpty()
                    // Solo los objetos que publiqué yo (ya vienen del más nuevo al más antiguo)
                    val mios = lista.filter { it.propietarioId == yo }
                    _uiState.update { it.copy(objetos = mios, estaCargando = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.lanzarEvento(
                        UiEvent.MostrarSnackbar(error.message ?: "No se pudo cargar", SnackbarTipo.ERROR)
                    )
                }
        }
    }
}
