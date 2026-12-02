package com.reeloop.app.presentation.screens.detalle

import com.reeloop.app.domain.model.Objeto

data class DetalleUiState(
    val objeto: Objeto? = null,
    val esMio: Boolean = false,          // propietarioId == yo
    val objetosParaIntercambio: List<Objeto> = emptyList(),
    val objetoOfrecidoId: String = "",
    val estaCargando: Boolean = false,
    val enviando: Boolean = false,       // hay una acción en curso (solicitar / eliminar)
    val eliminado: Boolean = false
)
