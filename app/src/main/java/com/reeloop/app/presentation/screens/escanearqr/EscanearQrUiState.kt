package com.reeloop.app.presentation.screens.escanearqr

import com.reeloop.app.domain.model.Acuerdo

data class EscanearQrUiState(
    val pendientes: List<Acuerdo> = emptyList(),
    val idSeleccionado: String = "",
    val error: String = "",
    val estaCargando: Boolean = false,
    val cargaFinalizada: Boolean = false,
    val idEntregado: String = ""
)
