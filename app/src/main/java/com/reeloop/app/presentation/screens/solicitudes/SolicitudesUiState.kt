package com.reeloop.app.presentation.screens.solicitudes

import com.reeloop.app.domain.model.Objeto

data class SolicitudesUiState(
    val recibidas: List<Objeto> = emptyList(),
    val enviadas: List<Objeto> = emptyList(),
    val pestana: String = RECIBIDAS,
    val estaCargando: Boolean = false,
    val idEnProceso: String = ""
) {
    companion object {
        const val RECIBIDAS = "Recibidas"
        const val ENVIADAS = "Enviadas"
    }
}
