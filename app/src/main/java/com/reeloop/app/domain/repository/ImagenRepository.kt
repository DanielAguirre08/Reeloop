package com.reeloop.app.domain.repository

import com.reeloop.app.domain.model.ImagenSubida

interface ImagenRepository {
    suspend fun subir(usuarioId: String, nombreArchivo: String, contentType: String, bytes: ByteArray): Result<ImagenSubida>
}
