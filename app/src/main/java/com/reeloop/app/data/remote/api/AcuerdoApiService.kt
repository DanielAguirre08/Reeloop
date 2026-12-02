package com.reeloop.app.data.remote.api

import com.reeloop.app.data.remote.dto.*
import retrofit2.http.*

interface AcuerdoApiService {
    @GET("acuerdos")
    suspend fun listar(@Query("usuarioId") usuarioId: String): ApiResponseDto<AcuerdosDataDto>

    @POST("acuerdos")
    suspend fun crear(@Body body: CrearAcuerdoRequestDto): ApiResponseDto<AcuerdoDto>

    @POST("acuerdos/{id}/aceptar")
    suspend fun aceptar(@Path("id") id: String, @Body body: UsuarioAccionRequestDto): ApiResponseDto<AcuerdoDto>

    @POST("acuerdos/{id}/rechazar")
    suspend fun rechazar(@Path("id") id: String, @Body body: UsuarioAccionRequestDto): ApiResponseDto<AcuerdoDto>

    @POST("acuerdos/{id}/confirmar")
    suspend fun confirmar(@Path("id") id: String, @Body body: ConfirmarAcuerdoRequestDto): ApiResponseDto<AcuerdoDto>
}
