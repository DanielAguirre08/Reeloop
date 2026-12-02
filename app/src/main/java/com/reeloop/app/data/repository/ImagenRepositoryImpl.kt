package com.reeloop.app.data.repository

import com.reeloop.app.data.remote.api.ImagenApiService
import com.reeloop.app.data.remote.dto.PresignImagenRequestDto
import com.reeloop.app.domain.model.ImagenSubida
import com.reeloop.app.domain.repository.ImagenRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class ImagenRepositoryImpl @Inject constructor(private val api: ImagenApiService) : ImagenRepository {
    override suspend fun subir(usuarioId: String, nombreArchivo: String, contentType: String, bytes: ByteArray): Result<ImagenSubida> {
        val presign = llamar({
            api.presign(PresignImagenRequestDto(usuarioId, nombreArchivo, contentType, bytes.size.toLong()))
        }) { it }.getOrElse { return Result.failure(it) }
        val url = presign.uploadUrl.orEmpty()
        if (url.isBlank()) return Result.failure(Exception("AWS no devolvió una URL de carga"))
        return runCatching {
            val respuesta = api.subir(url, contentType, bytes.toRequestBody(contentType.toMediaType()))
            if (!respuesta.isSuccessful) error("No se pudo subir la imagen")
            ImagenSubida(presign.imagenKey.orEmpty(), presign.imagenUrl.orEmpty())
        }
    }
}
