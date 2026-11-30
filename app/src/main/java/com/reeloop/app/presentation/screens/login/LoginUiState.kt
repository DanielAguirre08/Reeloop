package com.reeloop.app.presentation.screens.login

data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val error: String = "",
    val estaCargando: Boolean = false,
    val sesionIniciada: Boolean = false
)
