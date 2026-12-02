package com.reeloop.app.data.repository

import com.reeloop.app.data.remote.api.QrApiService
import com.reeloop.app.domain.model.QrUsuario
import com.reeloop.app.domain.repository.QrRepository
import javax.inject.Inject

class QrRepositoryImpl @Inject constructor(private val api: QrApiService) : QrRepository {
    override suspend fun obtener(usuarioId: String) =
        llamar({ api.obtener(usuarioId) }) {
            QrUsuario(it.textoQr.orEmpty())
        }
}
