package com.reeloop.app.presentation.screens.pasaporte

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.usecase.GetObjetoUseCase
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
class PasaporteViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getObjetoUseCase: GetObjetoUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val objetoId: String = savedStateHandle.get<String>("id").orEmpty()
    private val _uiState = MutableStateFlow(PasaporteUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarObjeto()
    }

    fun cargarObjeto() {
        if (objetoId.isBlank()) {
            _uiState.update { it.copy(cargaFinalizada = true) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }
            getObjetoUseCase(objetoId)
                .onSuccess { objeto ->
                    _uiState.update {
                        it.copy(objeto = objeto, estaCargando = false, cargaFinalizada = true)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(objeto = null, estaCargando = false, cargaFinalizada = true)
                    }
                    eventBus.lanzarEvento(
                        UiEvent.MostrarSnackbar(
                            error.message ?: "No se pudo cargar el pasaporte",
                            SnackbarTipo.ERROR
                        )
                    )
                }
        }
    }
}
