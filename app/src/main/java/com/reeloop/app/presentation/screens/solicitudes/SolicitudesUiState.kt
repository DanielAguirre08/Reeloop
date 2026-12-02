package com.reeloop.app.presentation.screens.solicitudes

import com.reeloop.app.domain.model.Acuerdo

data class SolicitudesUiState(
    val recibidas: List<Acuerdo> = emptyList(),
    val enviadas: List<Acuerdo> = emptyList(),
    val pestana: String = RECIBIDAS,
    val estaCargando: Boolean = false,
    val idEnProceso: String = ""
) {
    companion object { const val RECIBIDAS = "Recibidas"; const val ENVIADAS = "Enviadas" }
}
