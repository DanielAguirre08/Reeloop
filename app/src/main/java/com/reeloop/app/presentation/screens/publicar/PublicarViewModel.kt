package com.reeloop.app.presentation.screens.publicar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.usecase.PublicarObjetoUseCase
import com.reeloop.app.presentation.common.SnackbarTipo
import com.reeloop.app.presentation.event.UiEvent
import com.reeloop.app.presentation.event.UiEventBus
import com.reeloop.app.util.Validacion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublicarViewModel @Inject constructor(
    private val publicarObjetoUseCase: PublicarObjetoUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublicarUiState())
    val uiState = _uiState.asStateFlow()

    // Campos de texto: al escribir se borra el error anterior.
    fun onNombreChange(valor: String) = _uiState.update { it.copy(nombre = valor, error = "") }
    fun onDescripcionChange(valor: String) = _uiState.update { it.copy(descripcion = valor, error = "") }
    fun onPesoChange(valor: String) = _uiState.update { it.copy(peso = valor, error = "") }
    fun onTelefonoChange(valor: String) = _uiState.update {
        it.copy(telefonoContacto = valor.filter(Char::isDigit).take(9), error = "")
    }

    // Selectores y chips.
    fun onCategoriaChange(valor: String) = _uiState.update { it.copy(categoria = valor) }
    fun onConservacionChange(valor: String) = _uiState.update { it.copy(conservacion = valor) }
    fun onModalidadChange(valor: String) = _uiState.update { it.copy(modalidad = valor) }
    fun onDistritoChange(valor: String) = _uiState.update { it.copy(distrito = valor) }

    fun publicar() {
        val s = _uiState.value
        if (s.estaCargando || s.publicado) return     // evita el doble toque

        _uiState.update { it.copy(estaCargando = true, error = "") }
        viewModelScope.launch {
            publicarObjetoUseCase(
                nombre = s.nombre,
                descripcion = s.descripcion,
                categoria = s.categoria,
                conservacion = s.conservacion,
                peso = Validacion.pesoDesdeTexto(s.peso),
                modalidad = s.modalidad,
                telefonoContacto = s.telefonoContacto,
                distrito = s.distrito
            )
                .onSuccess {
                    _uiState.update { it.copy(estaCargando = false, publicado = true) }
                    eventBus.lanzarEvento(
                        UiEvent.MostrarSnackbar("¡Publicación creada!", SnackbarTipo.SUCCESS)
                    )
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(estaCargando = false, error = error.message ?: "No se pudo publicar")
                    }
                }
        }
    }
}
