package com.reeloop.app.presentation.screens.perfil

import com.reeloop.app.domain.model.ResumenImpacto
import com.reeloop.app.domain.model.Usuario

data class PerfilUiState(
    val usuario: Usuario? = null,
    val resumen: ResumenImpacto = ResumenImpacto(),
    val qrTexto: String = "",
    val qrExpiraEn: Long = 0L,
    val qrError: String = "",
    val estaCargando: Boolean = true,
    val error: String? = null,
    val sesionCerrada: Boolean = false
)
