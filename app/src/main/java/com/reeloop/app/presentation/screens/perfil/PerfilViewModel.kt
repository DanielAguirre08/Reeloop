package com.reeloop.app.presentation.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.CalcularImpactoUseCase
import com.reeloop.app.domain.usecase.CerrarSesionUseCase
import com.reeloop.app.domain.usecase.GetObjetosUseCase
import com.reeloop.app.domain.usecase.ObtenerQrUsuarioUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val getObjetos: GetObjetosUseCase,
    private val calcularImpacto: CalcularImpactoUseCase,
    private val obtenerQr: ObtenerQrUsuarioUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val sesion: SesionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PerfilUiState(usuario = sesion.usuario.value))
    val uiState = _uiState.asStateFlow()
    private var carga: Job? = null

    fun cargar() {
        if (carga?.isActive == true || _uiState.value.sesionCerrada) return
        val usuario = sesion.usuario.value
        if (usuario == null) {
            _uiState.value = PerfilUiState(estaCargando = false, error = "Inicia sesión para continuar")
            return
        }
        _uiState.update { actual ->
            PerfilUiState(
                usuario = usuario,
                qrTexto = actual.qrTexto,
                qrError = actual.qrError
            )
        }

        carga = viewModelScope.launch {
            if (_uiState.value.qrTexto.isBlank()) {
                obtenerQr().onSuccess { qr ->
                    _uiState.update { it.copy(qrTexto = qr.textoQr, qrError = "") }
                }.onFailure {
                    _uiState.update { estado -> estado.copy(qrError = "QR pendiente de habilitar en AWS") }
                }
            }
            getObjetos().onSuccess { objetos ->
                val resumen = calcularImpacto(objetos, usuario.id)
                _uiState.update { it.copy(resumen = resumen, estaCargando = false) }
            }.onFailure { causa ->
                _uiState.update {
                    it.copy(estaCargando = false, error = causa.message ?: "No se pudo cargar tu perfil")
                }
            }
        }
    }

    fun cerrarSesion() {
        carga?.cancel()
        cerrarSesionUseCase()
        _uiState.value = PerfilUiState(estaCargando = false, sesionCerrada = true)
    }
}
