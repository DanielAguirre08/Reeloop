package com.reeloop.app.data.remote.api

import com.reeloop.app.data.remote.dto.ApiResponseDto
import com.reeloop.app.data.remote.dto.QrUsuarioDto
import retrofit2.http.GET
import retrofit2.http.Path

interface QrApiService {
    @GET("usuarios/{id}/qr")
    suspend fun obtener(@Path("id") id: String): ApiResponseDto<QrUsuarioDto>
}
