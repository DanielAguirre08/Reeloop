package com.reeloop.app.presentation.screens.pasaporte

import com.reeloop.app.domain.model.Objeto

data class PasaporteUiState(
    val objeto: Objeto? = null,
    val estaCargando: Boolean = false,
    val cargaFinalizada: Boolean = false
)
