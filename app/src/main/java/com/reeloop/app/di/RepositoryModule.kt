package com.reeloop.app.di

import com.reeloop.app.data.fake.FakeAuthRepository
import com.reeloop.app.data.fake.FakeObjetoRepository
import com.reeloop.app.data.local.SesionRepositoryImpl
import com.reeloop.app.data.repository.AuthRepositoryImpl
import com.reeloop.app.data.repository.ObjetoRepositoryImpl
import com.reeloop.app.data.repository.AcuerdoRepositoryImpl
import com.reeloop.app.data.repository.ImagenRepositoryImpl
import com.reeloop.app.data.repository.QrRepositoryImpl
import com.reeloop.app.domain.repository.AuthRepository
import com.reeloop.app.domain.repository.ObjetoRepository
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.repository.AcuerdoRepository
import com.reeloop.app.domain.repository.ImagenRepository
import com.reeloop.app.domain.repository.QrRepository
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    private const val USAR_NUBE = true

    @Provides @Singleton
    fun provideAuthRepository(remoto: Lazy<AuthRepositoryImpl>, fake: FakeAuthRepository): AuthRepository =
        if (USAR_NUBE) remoto.get() else fake

    @Provides @Singleton
    fun provideObjetoRepository(remoto: Lazy<ObjetoRepositoryImpl>, fake: FakeObjetoRepository): ObjetoRepository =
        if (USAR_NUBE) remoto.get() else fake

    @Provides @Singleton
    fun provideSesionRepository(impl: SesionRepositoryImpl): SesionRepository = impl

    @Provides @Singleton fun provideAcuerdoRepository(impl: AcuerdoRepositoryImpl): AcuerdoRepository = impl
    @Provides @Singleton fun provideQrRepository(impl: QrRepositoryImpl): QrRepository = impl
    @Provides @Singleton fun provideImagenRepository(impl: ImagenRepositoryImpl): ImagenRepository = impl
}
