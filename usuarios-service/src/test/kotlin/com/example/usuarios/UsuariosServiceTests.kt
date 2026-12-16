package com.example.usuarios

import com.example.usuarios.dto.LoginRequest
import com.example.usuarios.dto.PerfilRequest
import com.example.usuarios.dto.RegistroRequest
import com.example.usuarios.dto.RestablecerRequest
import com.example.usuarios.exception.ConflictoException
import com.example.usuarios.exception.NoAutorizadoException
import com.example.usuarios.exception.RecursoNoEncontradoException
import com.example.usuarios.exception.SolicitudInvalidaException
import com.example.usuarios.model.Rol
import com.example.usuarios.model.Usuario
import com.example.usuarios.repository.UsuarioRepository
import com.example.usuarios.service.AuthService
import com.example.usuarios.service.UsuarioService
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Pruebas unitarias de AuthService y UsuarioService con el repositorio simulado (MockK). */
class UsuariosServiceTests {

    private val repo = mockk<UsuarioRepository>()
    private val encoder = BCryptPasswordEncoder(4) // costo bajo para que las pruebas sean rápidas
    private val auth = AuthService(repo, encoder, 10)
    private val usuarios = UsuarioService(repo)

    private fun usuario(id: Int = 1, rol: Rol = Rol.OPERARIO, clave: String = "Pollo1234") =
        Usuario(id, "Carlos Muñoz", "carlos@agropollo.cl", "+56912345671", "Mañana", rol, encoder.encode(clave)!!)

    @Test
    fun `login correcto no devuelve la contrasena`() {
        every { repo.findByCorreoIgnoreCase("carlos@agropollo.cl") } returns usuario()
        val r = auth.login(LoginRequest(" carlos@agropollo.cl ", "Pollo1234"))
        assertEquals(1, r.idUsuario)
        assertTrue(r.toString().contains("passwordHash").not())
    }

    @Test
    fun `login con clave mala o correo inexistente lanza 401`() {
        every { repo.findByCorreoIgnoreCase("carlos@agropollo.cl") } returns usuario()
        every { repo.findByCorreoIgnoreCase("nadie@x.cl") } returns null
        assertThrows<NoAutorizadoException> { auth.login(LoginRequest("carlos@agropollo.cl", "mala")) }
        assertThrows<NoAutorizadoException> { auth.login(LoginRequest("nadie@x.cl", "Pollo1234")) }
    }

    @Test
    fun `registro crea Operario con correo en minusculas y clave cifrada`() {
        every { repo.existsByCorreoIgnoreCase("ana@agropollo.cl") } returns false
        every { repo.save(any()) } answers { firstArg<Usuario>().let { Usuario(10, it.nombre, it.correo, it.telefono, it.turno, it.rol, it.passwordHash) } }
        val r = auth.registrar(RegistroRequest("Ana Pérez", "Ana@AgroPollo.cl", "+56911111111", "Tarde", "Clave1234"))
        assertEquals(Rol.OPERARIO, r.rol)
        assertEquals("ana@agropollo.cl", r.correo)
        verify { repo.save(match { encoder.matches("Clave1234", it.passwordHash) }) }
    }

    @Test
    fun `registro con correo repetido lanza 409`() {
        every { repo.existsByCorreoIgnoreCase(any()) } returns true
        assertThrows<ConflictoException> {
            auth.registrar(RegistroRequest("Ana Pérez", "carlos@agropollo.cl", "+56911111111", "Tarde", "Clave1234"))
        }
    }

    @Test
    fun `recuperar con correo inexistente no hace nada`() {
        every { repo.findByCorreoIgnoreCase("nadie@x.cl") } returns null
        auth.solicitarCodigo("nadie@x.cl")
        verify(exactly = 0) { repo.save(any()) }
    }

    @Test
    fun `recuperar guarda un codigo cifrado con vencimiento`() {
        val u = usuario()
        every { repo.findByCorreoIgnoreCase("carlos@agropollo.cl") } returns u
        every { repo.save(u) } returns u
        auth.solicitarCodigo("carlos@agropollo.cl")
        assertNotNull(u.codigoRecuperacion)
        assertTrue(u.codigoExpiraEn!! > System.currentTimeMillis())
    }

    @Test
    fun `restablecer con codigo correcto cambia la clave`() {
        val u = usuario().apply {
            codigoRecuperacion = encoder.encode("123456")
            codigoExpiraEn = System.currentTimeMillis() + 60_000
        }
        every { repo.findByCorreoIgnoreCase("carlos@agropollo.cl") } returns u
        every { repo.save(u) } returns u
        auth.restablecer(RestablecerRequest("carlos@agropollo.cl", "123456", "Nueva1234"))
        assertTrue(encoder.matches("Nueva1234", u.passwordHash))
        assertNull(u.codigoRecuperacion)
    }

    @Test
    fun `restablecer con codigo malo o vencido lanza 400`() {
        val u = usuario().apply {
            codigoRecuperacion = encoder.encode("123456")
            codigoExpiraEn = System.currentTimeMillis() - 1
        }
        every { repo.findByCorreoIgnoreCase("carlos@agropollo.cl") } returns u
        assertThrows<SolicitudInvalidaException> { auth.restablecer(RestablecerRequest("carlos@agropollo.cl", "123456", "Nueva1234")) }
        u.codigoExpiraEn = System.currentTimeMillis() + 60_000
        assertThrows<SolicitudInvalidaException> { auth.restablecer(RestablecerRequest("carlos@agropollo.cl", "000000", "Nueva1234")) }
    }

    @Test
    fun `listar y filtrar por rol`() {
        every { repo.findAll() } returns listOf(usuario(2), usuario(1))
        every { repo.findByRol(Rol.SUPERVISOR) } returns listOf(usuario(3, Rol.SUPERVISOR))
        assertEquals(listOf(1, 2), usuarios.listar().map { it.idUsuario })
        assertEquals(Rol.SUPERVISOR, usuarios.porRol(Rol.SUPERVISOR).single().rol)
    }

    @Test
    fun `obtener usuario inexistente lanza 404`() {
        every { repo.findById(99) } returns Optional.empty()
        assertThrows<RecursoNoEncontradoException> { usuarios.obtener(99) }
    }

    @Test
    fun `actualizar perfil`() {
        val u = usuario()
        every { repo.findById(1) } returns Optional.of(u)
        every { repo.existsByCorreoIgnoreCaseAndIdUsuarioNot("nuevo@agropollo.cl", 1) } returns false
        every { repo.save(u) } returns u
        val r = usuarios.actualizarPerfil(1, PerfilRequest("Carlos Muñoz", "Nuevo@agropollo.cl", "+56922222222", "Noche"))
        assertEquals("nuevo@agropollo.cl", r.correo)
        assertEquals("Noche", r.turno)
    }

    @Test
    fun `actualizar perfil con correo de otro usuario lanza 409`() {
        every { repo.findById(1) } returns Optional.of(usuario())
        every { repo.existsByCorreoIgnoreCaseAndIdUsuarioNot(any(), 1) } returns true
        assertThrows<ConflictoException> {
            usuarios.actualizarPerfil(1, PerfilRequest("Carlos Muñoz", "otro@agropollo.cl", "+56922222222", "Noche"))
        }
    }

    @Test
    fun `cambiar rol`() {
        val u = usuario()
        every { repo.findById(1) } returns Optional.of(u)
        every { repo.save(u) } returns u
        assertEquals(Rol.JEFATURA, usuarios.cambiarRol(1, Rol.JEFATURA).rol)
    }

    @Test
    fun `no se puede degradar ni eliminar al ultimo administrador`() {
        val admin = usuario(7, Rol.ADMINISTRADOR)
        every { repo.findById(7) } returns Optional.of(admin)
        every { repo.countByRol(Rol.ADMINISTRADOR) } returns 1
        assertThrows<SolicitudInvalidaException> { usuarios.cambiarRol(7, Rol.OPERARIO) }
        assertThrows<SolicitudInvalidaException> { usuarios.eliminar(7) }
    }

    @Test
    fun `con dos administradores si se puede eliminar uno`() {
        val admin = usuario(7, Rol.ADMINISTRADOR)
        every { repo.findById(7) } returns Optional.of(admin)
        every { repo.countByRol(Rol.ADMINISTRADOR) } returns 2
        every { repo.delete(admin) } just runs
        usuarios.eliminar(7)
        verify { repo.delete(admin) }
    }
}
