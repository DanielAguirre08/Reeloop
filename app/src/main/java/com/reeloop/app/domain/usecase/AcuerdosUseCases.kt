package com.reeloop.app.domain.usecase

import com.reeloop.app.domain.model.Acuerdo
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.domain.repository.AcuerdoRepository
import com.reeloop.app.domain.repository.SesionRepository
import javax.inject.Inject

class GetAcuerdosUseCase @Inject constructor(private val repo: AcuerdoRepository, private val sesion: SesionRepository) {
    suspend operator fun invoke(): Result<List<Acuerdo>> {
        val usuario = sesion.usuarioActual().getOrElse { return Result.failure(it) }
        return repo.listar(usuario.id)
    }
}

class CrearAcuerdoUseCase @Inject constructor(private val repo: AcuerdoRepository, private val sesion: SesionRepository) {
    suspend operator fun invoke(objetoSolicitadoId: String, tipo: String, objetoOfrecidoId: String?): Result<Acuerdo> {
        val usuario = sesion.usuarioActual().getOrElse { return Result.failure(it) }
        if (tipo !in Opciones.modalidades) return Result.failure(Exception("Modalidad no válida"))
        if (tipo == Opciones.INTERCAMBIO && objetoOfrecidoId.isNullOrBlank()) {
            return Result.failure(Exception("Selecciona uno de tus objetos para el intercambio"))
        }
        return repo.crear(tipo, objetoSolicitadoId, objetoOfrecidoId, usuario.id, usuario.nombre)
    }
}

class AceptarAcuerdoUseCase @Inject constructor(private val repo: AcuerdoRepository, private val sesion: SesionRepository) {
    suspend operator fun invoke(id: String): Result<Acuerdo> {
        val usuario = sesion.usuarioActual().getOrElse { return Result.failure(it) }
        return repo.aceptar(id, usuario.id)
    }
}

class RechazarAcuerdoUseCase @Inject constructor(private val repo: AcuerdoRepository, private val sesion: SesionRepository) {
    suspend operator fun invoke(id: String): Result<Acuerdo> {
        val usuario = sesion.usuarioActual().getOrElse { return Result.failure(it) }
        return repo.rechazar(id, usuario.id)
    }
}

class ConfirmarAcuerdoUseCase @Inject constructor(private val repo: AcuerdoRepository, private val sesion: SesionRepository) {
    suspend operator fun invoke(id: String, qrToken: String): Result<Acuerdo> {
        val usuario = sesion.usuarioActual().getOrElse { return Result.failure(it) }
        if (!qrToken.startsWith("reloop:user:")) return Result.failure(Exception("Ese QR no pertenece a ReLoop"))
        return repo.confirmar(id, usuario.id, qrToken)
    }
}
