package com.reeloop.app.data.remote.dto

import com.reeloop.app.domain.model.Acuerdo

data class AcuerdoDto(
    val id: String?, val tipo: String?,
    val objetoSolicitadoId: String?, val objetoSolicitadoNombre: String?,
    val objetoOfrecidoId: String?, val objetoOfrecidoNombre: String?,
    val propietarioId: String?, val propietarioNombre: String?,
    val solicitanteId: String?, val solicitanteNombre: String?,
    val telefonoContacto: String?, val distrito: String?, val estado: String?,
    val fechaCreado: Long?, val fechaActualizado: Long?
) {
    fun toDomain() = Acuerdo(
        id.orEmpty(), tipo.orEmpty(), objetoSolicitadoId.orEmpty(), objetoSolicitadoNombre.orEmpty(),
        objetoOfrecidoId.orEmpty(), objetoOfrecidoNombre.orEmpty(), propietarioId.orEmpty(),
        propietarioNombre.orEmpty(), solicitanteId.orEmpty(), solicitanteNombre.orEmpty(),
        telefonoContacto.orEmpty(), distrito.orEmpty(), estado ?: Acuerdo.PENDIENTE,
        fechaCreado ?: 0L, fechaActualizado ?: 0L
    )
}

data class AcuerdosDataDto(val items: List<AcuerdoDto>?)
data class CrearAcuerdoRequestDto(
    val tipo: String,
    val objetoSolicitadoId: String,
    val objetoOfrecidoId: String?,
    val solicitanteId: String,
    val solicitanteNombre: String
)
data class UsuarioAccionRequestDto(val usuarioId: String)
data class ConfirmarAcuerdoRequestDto(val usuarioId: String, val qrToken: String)
data class QrTokenRequestDto(val usuarioId: String)
data class QrTokenDto(val textoQr: String?, val expiraEn: Long?)
data class PresignImagenRequestDto(
    val usuarioId: String,
    val nombreArchivo: String,
    val contentType: String,
    val tamanoBytes: Long
)
data class PresignImagenDto(val uploadUrl: String?, val imagenKey: String?, val imagenUrl: String?)
