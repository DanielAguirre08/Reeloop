package com.reeloop.app.presentation.screens.inicio

import com.reeloop.app.domain.model.ResumenImpacto

data class InicioUiState(
    val nombre: String = "",
    val resumen: ResumenImpacto = ResumenImpacto(),
    val entregasPorConfirmar: Int = 0,
    val proximoPaso: String = "",
    val estaCargando: Boolean = true,
    val error: String? = null
)
