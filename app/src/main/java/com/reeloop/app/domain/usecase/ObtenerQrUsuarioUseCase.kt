package com.reeloop.app.domain.usecase

import com.reeloop.app.domain.repository.QrRepository
import com.reeloop.app.domain.repository.SesionRepository
import javax.inject.Inject

class ObtenerQrUsuarioUseCase @Inject constructor(
    private val repo: QrRepository,
    private val sesion: SesionRepository
) {
    suspend operator fun invoke() = sesion.usuarioActual().fold(
        onSuccess = { repo.obtener(it.id) },
        onFailure = { Result.failure(it) }
    )
}
