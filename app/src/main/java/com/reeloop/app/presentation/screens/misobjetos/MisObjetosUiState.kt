package com.reeloop.app.presentation.screens.misobjetos

import com.reeloop.app.domain.model.Objeto

data class MisObjetosUiState(
    val objetos: List<Objeto> = emptyList(),   // propietarioId == yo
    val estaCargando: Boolean = false
)
