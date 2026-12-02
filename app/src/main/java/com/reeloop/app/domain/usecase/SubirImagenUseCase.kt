package com.reeloop.app.domain.usecase

import com.reeloop.app.domain.model.ImagenSubida
import com.reeloop.app.domain.repository.ImagenRepository
import com.reeloop.app.domain.repository.SesionRepository
import javax.inject.Inject

class SubirImagenUseCase @Inject constructor(private val repo: ImagenRepository, private val sesion: SesionRepository) {
    suspend operator fun invoke(nombre: String, contentType: String, bytes: ByteArray): Result<ImagenSubida> {
        val usuario = sesion.usuarioActual().getOrElse { return Result.failure(it) }
        if (contentType !in setOf("image/jpeg", "image/png", "image/webp")) return Result.failure(Exception("Usa una imagen JPG, PNG o WEBP"))
        if (bytes.isEmpty() || bytes.size > 5 * 1024 * 1024) return Result.failure(Exception("La imagen debe pesar como máximo 5 MB"))
        return repo.subir(usuario.id, nombre, contentType, bytes)
    }
}
