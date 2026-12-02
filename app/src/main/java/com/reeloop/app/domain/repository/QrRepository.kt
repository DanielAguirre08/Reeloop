package com.reeloop.app.domain.repository

import com.reeloop.app.domain.model.QrUsuario

interface QrRepository {
    suspend fun obtener(usuarioId: String): Result<QrUsuario>
}
