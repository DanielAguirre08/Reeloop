package com.reeloop.app.data.repository

import com.reeloop.app.data.remote.api.QrApiService
import com.reeloop.app.data.remote.dto.QrTokenRequestDto
import com.reeloop.app.domain.model.QrDinamico
import com.reeloop.app.domain.repository.QrRepository
import javax.inject.Inject

class QrRepositoryImpl @Inject constructor(private val api: QrApiService) : QrRepository {
    override suspend fun obtener(usuarioId: String) =
        llamar({ api.crear(usuarioId, QrTokenRequestDto(usuarioId)) }) {
            QrDinamico(it.textoQr.orEmpty(), it.expiraEn ?: 0L)
        }
}
