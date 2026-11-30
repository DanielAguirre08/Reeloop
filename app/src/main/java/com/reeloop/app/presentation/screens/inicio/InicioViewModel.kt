package com.reeloop.app.presentation.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.model.Objeto
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.domain.model.ResumenImpacto
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.CalcularImpactoUseCase
import com.reeloop.app.domain.usecase.GetObjetosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val getObjetos: GetObjetosUseCase,
    private val calcularImpacto: CalcularImpactoUseCase,
    private val sesion: SesionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState = _uiState.asStateFlow()
    private var carga: Job? = null

    fun cargar() {
        if (carga?.isActive == true) return
        val usuario = sesion.usuario.value
        if (usuario == null) {
            _uiState.value = InicioUiState(estaCargando = false, error = "Inicia sesión para continuar")
            return
        }
        val nombre = usuario.nombre.trim().takeWhile { !it.isWhitespace() }
        _uiState.value = InicioUiState(nombre = nombre)

        carga = viewModelScope.launch {
            getObjetos().onSuccess { objetos ->
                val resumen = calcularImpacto(objetos, usuario.id)
                val entregas = objetos.filter {
                    it.solicitanteId == usuario.id && it.estado == Opciones.ACEPTADO
                }
                _uiState.update {
                    it.copy(
                        resumen = resumen,
                        entregasPorConfirmar = entregas.size,
                        proximoPaso = calcularProximoPaso(resumen, entregas.firstOrNull()),
                        estaCargando = false
                    )
                }
            }.onFailure { causa ->
                _uiState.update {
                    it.copy(estaCargando = false, error = causa.message ?: "No se pudo cargar Inicio")
                }
            }
        }
    }

    private fun calcularProximoPaso(resumen: ResumenImpacto, entrega: Objeto?): String = when {
        resumen.solicitudesPendientes == 1 -> "Tienes 1 solicitud por responder."
        resumen.solicitudesPendientes > 1 -> "Tienes ${resumen.solicitudesPendientes} solicitudes por responder."
        entrega != null -> "Coordina la entrega de «${entrega.nombre}»."
        resumen.publicados == 0 -> "Publica tu primer objeto."
        else -> "Explora lo que publicó tu comunidad."
    }
}
