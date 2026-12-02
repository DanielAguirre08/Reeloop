package com.reeloop.app.domain.repository

import com.reeloop.app.domain.model.QrDinamico

interface QrRepository {
    suspend fun obtener(usuarioId: String): Result<QrDinamico>
}
