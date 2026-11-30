package com.reeloop.app

import com.reeloop.app.data.fake.FakeObjetoRepository
import com.reeloop.app.domain.model.ResumenImpacto
import com.reeloop.app.domain.usecase.CalcularImpactoUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CalcularImpactoUseCaseTest {
    @Test
    fun elImpactoPersonalSeActualizaDespuesDeUnaEntrega() = runBlocking {
        val objetos = FakeObjetoRepository()
        val calcularImpacto = CalcularImpactoUseCase()
        val antes = objetos.getObjetos("u-ana").getOrThrow()
        assertEquals(
            ResumenImpacto(reutilizados = 1, donaciones = 1, kgEvitados = 0.2, publicados = 3, solicitudesPendientes = 1),
            calcularImpacto(antes, "u-ana")
        )

        objetos.entregar("o-audifonos", "731550", "u-ana").getOrThrow()
        val despues = objetos.getObjetos("u-ana").getOrThrow()
        val impacto = calcularImpacto(despues, "u-ana")
        assertEquals(2, impacto.reutilizados)
        assertEquals(1, impacto.donaciones)
        assertEquals(1, impacto.prestamos)
        assertEquals(0, impacto.intercambios)
        assertEquals(0.45, impacto.kgEvitados, 0.0001)
        assertEquals(ResumenImpacto(), calcularImpacto(despues, "u-sin-actividad"))
    }
}
