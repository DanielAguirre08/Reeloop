package com.reeloop.app.presentation.screens.explorar

import com.reeloop.app.domain.model.Objeto

data class ExplorarUiState(
    val objetos: List<Objeto> = emptyList(),      // ya filtrados: disponibles y que no son míos
    val busqueda: String = "",
    val filtroModalidad: String = "Todos",
    val estaCargando: Boolean = false
)
