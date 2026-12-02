package com.reeloop.app.presentation.screens.publicar

import com.reeloop.app.domain.model.Opciones

data class PublicarUiState(
    val nombre: String = "",
    val descripcion: String = "",
    val categoria: String = Opciones.categorias.first(),
    val conservacion: String = Opciones.conservaciones[1],
    val peso: String = "",                 // texto tal como lo escribe el usuario
    val modalidad: String = Opciones.DONACION,
    val telefonoContacto: String = "",
    val distrito: String = Opciones.distritosLima.first(),
    val nombreImagen: String = "",
    val error: String = "",
    val estaCargando: Boolean = false,
    val publicado: Boolean = false
)
