package com.example.galpones_service

import com.example.galpones_service.dto.GalponRequest
import com.example.galpones_service.exception.ConflictoException
import com.example.galpones_service.exception.RecursoNoEncontradoException
import com.example.galpones_service.model.Galpon
import com.example.galpones_service.repository.GalponRepository
import com.example.galpones_service.service.GalponService
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Optional
import kotlin.test.assertEquals

/** Pruebas unitarias de la capa service, con el repositorio simulado (MockK). */
class GalponServiceTests {

    private val repo = mockk<GalponRepository>()
    private val service = GalponService(repo)
    private fun galpon(id: Int, nombre: String = "Galpón $id") = Galpon(id, nombre, "1A", 10)

    @Test
    fun `listar ordena por id`() {
        every { repo.findAll() } returns listOf(galpon(3), galpon(1))
        assertEquals(listOf(1, 3), service.listar().map { it.idGalpon })
    }

    @Test
    fun `obtener un galpon que no existe lanza 404`() {
        every { repo.findById(9) } returns Optional.empty()
        assertThrows<RecursoNoEncontradoException> { service.obtener(9) }
    }

    @Test
    fun `crear limpia espacios y guarda`() {
        every { repo.existsByNomGalponIgnoreCase("Galpón 7") } returns false
        every { repo.save(any()) } answers { firstArg() }
        val g = service.crear(GalponRequest("  Galpón 7 ", " 4A ", 3))
        assertEquals("Galpón 7", g.nomGalpon)
        assertEquals("4A", g.idSector)
    }

    @Test
    fun `crear con nombre repetido lanza 409`() {
        every { repo.existsByNomGalponIgnoreCase(any()) } returns true
        val e = assertThrows<ConflictoException> { service.crear(GalponRequest("Galpón 1", "1A", 1)) }
        assertEquals("Ya existe un galpón con ese nombre", e.errores["nomGalpon"])
    }

    @Test
    fun `actualizar cambia los datos`() {
        every { repo.findById(1) } returns Optional.of(galpon(1))
        every { repo.existsByNomGalponIgnoreCaseAndIdGalponNot("Nuevo", 1) } returns false
        every { repo.save(any()) } answers { firstArg() }
        val g = service.actualizar(1, GalponRequest("Nuevo", "2B", 20))
        assertEquals("Nuevo", g.nomGalpon)
        assertEquals(20, g.edadAve)
    }

    @Test
    fun `actualizar con nombre de otro galpon lanza 409`() {
        every { repo.findById(1) } returns Optional.of(galpon(1))
        every { repo.existsByNomGalponIgnoreCaseAndIdGalponNot("Galpón 2", 1) } returns true
        assertThrows<ConflictoException> { service.actualizar(1, GalponRequest("Galpón 2", "1A", 5)) }
    }

    @Test
    fun `eliminar borra el galpon`() {
        val g = galpon(1)
        every { repo.findById(1) } returns Optional.of(g)
        every { repo.delete(g) } just runs
        service.eliminar(1)
        verify { repo.delete(g) }
    }
}
