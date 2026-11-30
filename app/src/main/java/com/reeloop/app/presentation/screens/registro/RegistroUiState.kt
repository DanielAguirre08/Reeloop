package com.reeloop.app.presentation.screens.registro

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val confirmar: String = "",
    val aceptaTerminos: Boolean = false,
    val error: String = "",
    val estaCargando: Boolean = false,
    val registrado: Boolean = false
)
