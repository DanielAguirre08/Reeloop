package com.reeloop.app

import com.reeloop.app.data.fake.FakeObjetoRepository
import com.reeloop.app.domain.model.Opciones
import com.reeloop.app.util.CodigoQr
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuloDFlowTest {

    @Test
    fun aceptarYConfirmarEntregaCompletaElFlujo() = runBlocking {
        val repository = FakeObjetoRepository()

        val aceptado = repository.aceptar("o-mochila", "u-ana").getOrThrow()
        assertEquals(Opciones.ACEPTADO, aceptado.estado)
        assertTrue(aceptado.codigoEntrega.matches(Regex("\\d{6}")))

        val visibleParaSolicitante =
            repository.getObjetoById("o-mochila", "u-carlos").getOrThrow()
        assertEquals("", visibleParaSolicitante.codigoEntrega)

        val codigoIncorrecto = repository.entregar("o-mochila", "000000", "u-carlos")
        assertTrue(codigoIncorrecto.isFailure)

        val entregado = repository.entregar(
            id = "o-mochila",
            codigo = aceptado.codigoEntrega,
            usuarioId = "u-carlos"
        ).getOrThrow()
        assertEquals(Opciones.ENTREGADO, entregado.estado)
        assertTrue(entregado.fechaEntregado > 0L)
    }

    @Test
    fun rechazarLiberaElObjetoYEliminaAlSolicitante() = runBlocking {
        val repository = FakeObjetoRepository()

        val rechazado = repository.rechazar("o-mochila", "u-ana").getOrThrow()

        assertEquals(Opciones.DISPONIBLE, rechazado.estado)
        assertEquals("", rechazado.solicitanteId)
        assertEquals("", rechazado.solicitanteNombre)
        assertEquals(0L, rechazado.fechaSolicitado)
    }

    @Test
    fun codigoQrSoloAceptaElFormatoDeReeloop() {
        val texto = CodigoQr.crear("o-regla", "482913")

        assertEquals("reloop:o-regla:482913", texto)
        assertEquals("o-regla" to "482913", CodigoQr.leer(texto))
        assertNull(CodigoQr.leer("qr-ajeno"))
        assertNull(CodigoQr.leer("reloop::482913"))
    }
}
