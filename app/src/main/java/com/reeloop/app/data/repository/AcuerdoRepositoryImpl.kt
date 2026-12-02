package com.reeloop.app.data.repository

import com.reeloop.app.data.remote.api.AcuerdoApiService
import com.reeloop.app.data.remote.dto.*
import com.reeloop.app.domain.model.Acuerdo
import com.reeloop.app.domain.repository.AcuerdoRepository
import javax.inject.Inject

class AcuerdoRepositoryImpl @Inject constructor(private val api: AcuerdoApiService) : AcuerdoRepository {
    override suspend fun listar(usuarioId: String): Result<List<Acuerdo>> =
        llamar({ api.listar(usuarioId) }) { it.items.orEmpty().map(AcuerdoDto::toDomain) }

    override suspend fun crear(tipo: String, objetoSolicitadoId: String, objetoOfrecidoId: String?, usuarioId: String, usuarioNombre: String) =
        llamar({ api.crear(CrearAcuerdoRequestDto(tipo, objetoSolicitadoId, objetoOfrecidoId, usuarioId, usuarioNombre)) }) { it.toDomain() }

    override suspend fun aceptar(id: String, usuarioId: String) =
        llamar({ api.aceptar(id, UsuarioAccionRequestDto(usuarioId)) }) { it.toDomain() }

    override suspend fun rechazar(id: String, usuarioId: String) =
        llamar({ api.rechazar(id, UsuarioAccionRequestDto(usuarioId)) }) { it.toDomain() }

    override suspend fun confirmar(id: String, usuarioId: String, qrToken: String) =
        llamar({ api.confirmar(id, ConfirmarAcuerdoRequestDto(usuarioId, qrToken)) }) { it.toDomain() }
}
