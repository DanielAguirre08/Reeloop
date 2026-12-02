package com.reeloop.app.data.remote.api

import com.reeloop.app.data.remote.dto.ApiResponseDto
import com.reeloop.app.data.remote.dto.QrTokenDto
import com.reeloop.app.data.remote.dto.QrTokenRequestDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface QrApiService {
    @POST("usuarios/{id}/qr-token")
    suspend fun crear(@Path("id") id: String, @Body body: QrTokenRequestDto): ApiResponseDto<QrTokenDto>
}
