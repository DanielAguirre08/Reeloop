package com.reeloop.app.presentation.screens.impacto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.CalcularImpactoUseCase
import com.reeloop.app.domain.usecase.GetObjetosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ImpactoViewModel @Inject constructor(
    private val getObjetos: GetObjetosUseCase,
    private val calcularImpacto: CalcularImpactoUseCase,
    private val sesion: SesionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ImpactoUiState())
    val uiState = _uiState.asStateFlow()
    private var carga: Job? = null

    fun cargar() {
        if (carga?.isActive == true) return
        val usuarioId = sesion.usuario.value?.id
        if (usuarioId == null) {
            _uiState.value = ImpactoUiState(estaCargando = false, error = "Inicia sesión para continuar")
            return
        }
        _uiState.value = ImpactoUiState()

        carga = viewModelScope.launch {
            _uiState.value = getObjetos().fold(
                onSuccess = { objetos ->
                    ImpactoUiState(resumen = calcularImpacto(objetos, usuarioId), estaCargando = false)
                },
                onFailure = { causa ->
                    ImpactoUiState(
                        estaCargando = false,
                        error = causa.message ?: "No se pudo cargar tu EcoImpacto"
                    )
                }
            )
        }
    }
}
