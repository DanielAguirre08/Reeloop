package com.reeloop.app.presentation.screens.impacto

import com.reeloop.app.domain.model.ResumenImpacto

data class ImpactoUiState(
    val resumen: ResumenImpacto = ResumenImpacto(),
    val estaCargando: Boolean = true,
    val error: String? = null
)
