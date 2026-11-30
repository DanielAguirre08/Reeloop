package com.reeloop.app.presentation.screens.codigoqr

import com.reeloop.app.domain.model.Objeto

data class CodigoQrUiState(
    val objeto: Objeto? = null,
    val textoQr: String = "",
    val estaCargando: Boolean = false,
    val cargaFinalizada: Boolean = false
)
