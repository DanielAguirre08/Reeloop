package com.reeloop.app.presentation.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.EliminarObjetoUseCase
import com.reeloop.app.domain.usecase.GetObjetoUseCase
import com.reeloop.app.domain.usecase.SolicitarObjetoUseCase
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
class DetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getObjetoUseCase: GetObjetoUseCase,
    private val solicitarObjetoUseCase: SolicitarObjetoUseCase,
    private val eliminarObjetoUseCase: EliminarObjetoUseCase,
    private val sesion: SesionRepository,
    private val eventBus: UiEventBus
) : ViewModel() {

    // El id llega por la ruta "detalle/{id}"
    private val objetoId: String = savedStateHandle.get<String>("id").orEmpty()

    private val _uiState = MutableStateFlow(DetalleUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }
            getObjetoUseCase(objetoId)
                .onSuccess { objeto -> guardarObjeto(objeto) }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    mostrarMensaje(error.message ?: "No se pudo cargar el objeto", SnackbarTipo.ERROR)
                }
        }
    }

    fun solicitar() {
        if (_uiState.value.enviando) return   // evita el doble toque
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            solicitarObjetoUseCase(objetoId)
                .onSuccess { objeto ->
                    guardarObjeto(objeto)
                    mostrarMensaje("Solicitud enviada a ${objeto.propietarioNombre}", SnackbarTipo.SUCCESS)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(enviando = false) }
                    mostrarMensaje(error.message ?: "No se pudo solicitar", SnackbarTipo.ERROR)
                }
        }
    }

    fun eliminar() {
        if (_uiState.value.enviando) return
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            eliminarObjetoUseCase(objetoId)
                .onSuccess {
                    mostrarMensaje("Publicación eliminada", SnackbarTipo.SUCCESS)
                    _uiState.update { it.copy(enviando = false, eliminado = true) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(enviando = false) }
                    mostrarMensaje(error.message ?: "No se pudo eliminar", SnackbarTipo.ERROR)
                }
        }
    }

    private fun guardarObjeto(objeto: Objeto) {
        val yo = sesion.usuario.value?.id.orEmpty()
        _uiState.update {
            it.copy(
                objeto = objeto,
                esMio = objeto.propietarioId == yo,
                estaCargando = false,
                enviando = false
            )
        }
    }

    private suspend fun mostrarMensaje(mensaje: String, tipo: SnackbarTipo) {
        eventBus.lanzarEvento(UiEvent.MostrarSnackbar(mensaje, tipo))
    }
}
