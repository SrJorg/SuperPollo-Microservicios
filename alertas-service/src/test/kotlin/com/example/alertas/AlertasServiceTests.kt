package com.example.alertas

import com.example.alertas.dto.AccionRequest
import com.example.alertas.dto.AlertaRequest
import com.example.alertas.exception.RecursoNoEncontradoException
import com.example.alertas.model.Accion
import com.example.alertas.model.Alerta
import com.example.alertas.model.EstadoGalpon
import com.example.alertas.model.Rol
import com.example.alertas.model.TipoAccion
import com.example.alertas.model.TipoAlerta
import com.example.alertas.repository.AccionRepository
import com.example.alertas.repository.AlertaRepository
import com.example.alertas.service.AccionService
import com.example.alertas.service.AlertaService
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Pruebas unitarias de AccionService y AlertaService con repositorios simulados (MockK). */
class AlertasServiceTests {

    private val accionRepo = mockk<AccionRepository>()
    private val alertaRepo = mockk<AlertaRepository>()
    private val acciones = AccionService(accionRepo)
    private val alertas = AlertaService(alertaRepo)

    private fun accion(id: Long, fecha: Long) = Accion(id, 1, TipoAccion.REVISION, "ok", fecha, "Carlos", Rol.OPERARIO)
    private fun alerta(atendida: Long? = null) =
        Alerta("1-100-TEMPERATURA", 1, "Galpón 1", "1A", TipoAlerta.TEMPERATURA, "Temperatura fuera de rango", "35 °C", EstadoGalpon.CRITICO, 100, atendida)
    private val alertaRequest = AlertaRequest("1-100-TEMPERATURA", 1, "Galpón 1", "1A", TipoAlerta.TEMPERATURA,
        "Temperatura fuera de rango", "35 °C", EstadoGalpon.CRITICO, 100, null)

    @Test
    fun `acciones se listan de la mas nueva a la mas antigua`() {
        every { accionRepo.findAll() } returns listOf(accion(1, 10), accion(2, 30))
        every { accionRepo.findByIdGalpon(1) } returns listOf(accion(1, 10), accion(2, 30))
        assertEquals(listOf(2L, 1L), acciones.listar().map { it.id })
        assertEquals(listOf(2L, 1L), acciones.porGalpon(1).map { it.id })
    }

    @Test
    fun `registrar accion limpia el texto`() {
        every { accionRepo.save(any()) } answers { firstArg() }
        val a = acciones.registrar(AccionRequest(1, TipoAccion.VENTILACION, "  abrí cortinas ", 5, " Carlos ", Rol.OPERARIO))
        assertEquals("abrí cortinas", a.comentario)
        assertEquals("Carlos", a.autor)
    }

    @Test
    fun `editar y eliminar accion`() {
        val a = accion(5, 10)
        every { accionRepo.findById(5) } returns Optional.of(a)
        every { accionRepo.save(a) } returns a
        every { accionRepo.delete(a) } just runs
        assertEquals("nuevo", acciones.editarComentario(5, " nuevo ").comentario)
        acciones.eliminar(5)
        verify { accionRepo.delete(a) }
    }

    @Test
    fun `accion inexistente lanza 404`() {
        every { accionRepo.findById(9) } returns Optional.empty()
        assertThrows<RecursoNoEncontradoException> { acciones.obtener(9) }
    }

    @Test
    fun `crear alerta nueva`() {
        every { alertaRepo.findById("1-100-TEMPERATURA") } returns Optional.empty()
        every { alertaRepo.save(any()) } answers { firstArg() }
        assertEquals("1-100-TEMPERATURA", alertas.crear(alertaRequest).clave)
    }

    @Test
    fun `crear alerta que ya existe no pierde su estado atendida`() {
        every { alertaRepo.findById("1-100-TEMPERATURA") } returns Optional.of(alerta(atendida = 500))
        assertEquals(500L, alertas.crear(alertaRequest).atendidaEn)
        verify(exactly = 0) { alertaRepo.save(any()) }
    }

    @Test
    fun `marcar atendida solo pone la fecha la primera vez`() {
        val pendiente = alerta()
        every { alertaRepo.findById("1-100-TEMPERATURA") } returns Optional.of(pendiente)
        every { alertaRepo.save(pendiente) } returns pendiente
        val primera = alertas.marcarAtendida("1-100-TEMPERATURA").atendidaEn
        assertNotNull(primera)
        assertEquals(primera, alertas.marcarAtendida("1-100-TEMPERATURA").atendidaEn)
    }

    @Test
    fun `listar y eliminar alertas`() {
        val a = alerta()
        every { alertaRepo.findAll() } returns listOf(a)
        every { alertaRepo.findById("1-100-TEMPERATURA") } returns Optional.of(a)
        every { alertaRepo.delete(a) } just runs
        assertEquals(1, alertas.listar().size)
        alertas.eliminar("1-100-TEMPERATURA")
        verify { alertaRepo.delete(a) }
        every { alertaRepo.findById("x") } returns Optional.empty()
        assertThrows<RecursoNoEncontradoException> { alertas.obtener("x") }
    }
}
