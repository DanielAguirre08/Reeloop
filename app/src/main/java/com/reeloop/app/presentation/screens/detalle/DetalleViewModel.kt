package com.reeloop.app.presentation.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.EliminarObjetoUseCase
import com.reeloop.app.domain.usecase.GetObjetoUseCase
import com.reeloop.app.domain.usecase.CrearAcuerdoUseCase
import com.reeloop.app.domain.usecase.GetObjetosUseCase
import com.reeloop.app.domain.model.Opciones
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
    private val getObjetosUseCase: GetObjetosUseCase,
    private val crearAcuerdoUseCase: CrearAcuerdoUseCase,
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
                .onSuccess { objeto ->
                    val yo = sesion.usuario.value?.id.orEmpty()
                    val mios = getObjetosUseCase().getOrDefault(emptyList()).filter {
                        it.propietarioId == yo && it.estado == Opciones.DISPONIBLE && it.id != objeto.id
                    }
                    guardarObjeto(objeto)
                    _uiState.update { it.copy(objetosParaIntercambio = mios) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    mostrarMensaje(error.message ?: "No se pudo cargar el objeto", SnackbarTipo.ERROR)
                }
        }
    }

    fun seleccionarObjetoOfrecido(id: String) = _uiState.update { it.copy(objetoOfrecidoId = id) }

    fun solicitar() {
        if (_uiState.value.enviando) return   // evita el doble toque
        val state = _uiState.value
        val objeto = state.objeto ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            crearAcuerdoUseCase(
                objetoSolicitadoId = objetoId,
                tipo = objeto.modalidad,
                objetoOfrecidoId = state.objetoOfrecidoId.ifBlank { null }
            )
                .onSuccess {
                    _uiState.update { actual -> actual.copy(enviando = false) }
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
