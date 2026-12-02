package com.reeloop.app.data.remote.api

import com.reeloop.app.data.remote.dto.ApiResponseDto
import com.reeloop.app.data.remote.dto.PresignImagenDto
import com.reeloop.app.data.remote.dto.PresignImagenRequestDto
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url

interface ImagenApiService {
    @POST("imagenes/presign")
    suspend fun presign(@Body body: PresignImagenRequestDto): ApiResponseDto<PresignImagenDto>

    @PUT
    suspend fun subir(
        @Url url: String,
        @Header("Content-Type") contentType: String,
        @Body body: RequestBody
    ): Response<Unit>
}
