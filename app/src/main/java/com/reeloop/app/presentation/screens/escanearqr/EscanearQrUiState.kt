package com.reeloop.app.presentation.screens.escanearqr

import com.reeloop.app.domain.model.Objeto

data class EscanearQrUiState(
    val pendientes: List<Objeto> = emptyList(),
    val idSeleccionado: String = "",
    val codigo: String = "",
    val error: String = "",
    val estaCargando: Boolean = false,
    val cargaFinalizada: Boolean = false,
    val idEntregado: String = ""
)
