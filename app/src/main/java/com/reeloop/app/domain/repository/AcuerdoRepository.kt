package com.reeloop.app.domain.repository

import com.reeloop.app.domain.model.Acuerdo

interface AcuerdoRepository {
    suspend fun listar(usuarioId: String): Result<List<Acuerdo>>
    suspend fun crear(tipo: String, objetoSolicitadoId: String, objetoOfrecidoId: String?, usuarioId: String, usuarioNombre: String): Result<Acuerdo>
    suspend fun aceptar(id: String, usuarioId: String): Result<Acuerdo>
    suspend fun rechazar(id: String, usuarioId: String): Result<Acuerdo>
    suspend fun confirmar(id: String, usuarioId: String, qrToken: String): Result<Acuerdo>
}
