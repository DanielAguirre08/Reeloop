package com.reeloop.app.di

import com.reeloop.app.data.remote.api.AuthApiService
import com.reeloop.app.data.remote.api.ObjetoApiService
import com.reeloop.app.data.remote.api.AcuerdoApiService
import com.reeloop.app.data.remote.api.ImagenApiService
import com.reeloop.app.data.remote.api.QrApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "https://n1k4tx8jp8.execute-api.us-east-1.amazonaws.com/"
    @Provides @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()

    @Provides @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides @Singleton
    fun provideObjetoApiService(retrofit: Retrofit): ObjetoApiService =
        retrofit.create(ObjetoApiService::class.java)

    @Provides @Singleton fun provideAcuerdoApiService(retrofit: Retrofit): AcuerdoApiService = retrofit.create(AcuerdoApiService::class.java)
    @Provides @Singleton fun provideQrApiService(retrofit: Retrofit): QrApiService = retrofit.create(QrApiService::class.java)
    @Provides @Singleton fun provideImagenApiService(retrofit: Retrofit): ImagenApiService = retrofit.create(ImagenApiService::class.java)
}
