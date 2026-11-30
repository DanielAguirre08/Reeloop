package com.reeloop.app

import com.reeloop.app.data.fake.FakeAuthRepository
import com.reeloop.app.domain.model.Usuario
import com.reeloop.app.domain.repository.SesionRepository
import com.reeloop.app.domain.usecase.CerrarSesionUseCase
import com.reeloop.app.domain.usecase.IniciarSesionUseCase
import com.reeloop.app.domain.usecase.RegistrarUsuarioUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IniciarSesionUseCaseTest {
    @Test
    fun soloGuardaSesionConCredencialesValidas() = runBlocking {
        val sesion = SesionDePrueba()
        val iniciarSesion = IniciarSesionUseCase(FakeAuthRepository(), sesion)

        val correoInvalido = iniciarSesion("ana", "123456")
        assertEquals("Ingresa un correo válido", correoInvalido.exceptionOrNull()?.message)
        assertNull(sesion.usuario.value)

        val claveIncorrecta = iniciarSesion("ana@correo.com", "incorrecta")
        assertEquals("Correo o contraseña incorrectos", claveIncorrecta.exceptionOrNull()?.message)
        assertNull(sesion.usuario.value)

        val usuario = iniciarSesion(" ANA@CORREO.COM ", "123456").getOrThrow()
        assertEquals("u-ana", usuario.id)
        assertEquals(usuario, sesion.usuario.value)
    }

    @Test
    fun registrarCerrarSesionYEntrarConLaCuentaNueva() = runBlocking {
        val cuentas = FakeAuthRepository()
        val sesion = SesionDePrueba()
        val registrar = RegistrarUsuarioUseCase(cuentas, sesion)

        val repetido = registrar("Ana Torres", " ANA@CORREO.COM ", "123456")
        assertEquals("Ya existe una cuenta con ese correo", repetido.exceptionOrNull()?.message)
        assertNull(sesion.usuario.value)

        val usuario = registrar(" Elena Vera ", " ELENA@CORREO.COM ", "654321").getOrThrow()
        assertEquals("Elena Vera", usuario.nombre)
        assertEquals("elena@correo.com", usuario.correo)
        assertEquals(usuario, sesion.usuario.value)

        CerrarSesionUseCase(sesion)()
        assertNull(sesion.usuario.value)

        val iniciarSesion = IniciarSesionUseCase(cuentas, sesion)
        assertEquals(usuario, iniciarSesion(usuario.correo, "654321").getOrThrow())
        assertEquals(usuario, sesion.usuario.value)
    }

    private class SesionDePrueba : SesionRepository {
        private val actual = MutableStateFlow<Usuario?>(null)
        override val usuario = actual.asStateFlow()

        override fun guardar(usuario: Usuario) {
            actual.value = usuario
        }

        override fun cerrar() {
            actual.value = null
        }
    }
}
