package com.reeloop.app.domain.model

data class Acuerdo(
    val id: String = "",
    val tipo: String = Opciones.DONACION,
    val objetoSolicitadoId: String = "",
    val objetoSolicitadoNombre: String = "",
    val objetoOfrecidoId: String = "",
    val objetoOfrecidoNombre: String = "",
    val propietarioId: String = "",
    val propietarioNombre: String = "",
    val solicitanteId: String = "",
    val solicitanteNombre: String = "",
    val telefonoContacto: String = "",
    val distrito: String = "",
    val estado: String = PENDIENTE,
    val fechaCreado: Long = 0L,
    val fechaActualizado: Long = 0L
) {
    companion object {
        const val PENDIENTE = "Pendiente"
        const val ACEPTADO = "Aceptado"
        const val RECHAZADO = "Rechazado"
        const val COMPLETADO = "Completado"
    }
}

data class QrDinamico(val textoQr: String, val expiraEn: Long)
data class ImagenSubida(val imagenKey: String, val imagenUrl: String)
