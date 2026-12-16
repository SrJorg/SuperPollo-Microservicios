package com.example.usuarios

import com.example.usuarios.repository.UsuarioRepository
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext

@SpringBootTest
class UsuariosApiTests {

    @Autowired lateinit var context: WebApplicationContext
    @Autowired lateinit var repository: UsuarioRepository
    lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build()
    }

    private fun postJson(url: String, body: String) =
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))

    @Test
    fun loginCorrectoNoDevuelveLaContrasena() {
        postJson("/auth/login", """{"correo":"admin@agropollo.cl","password":"Pollo1234"}""")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
            .andExpect(jsonPath("$.passwordHash").doesNotExist())
    }

    @Test
    fun loginIncorrectoDevuelve401() {
        postJson("/auth/login", """{"correo":"admin@agropollo.cl","password":"otra1234"}""")
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun registroCreaOperarioYRechazaCorreoRepetido() {
        val body = """{"nombre":"Ana Pérez","correo":"ana@test.cl","telefono":"+56 9 8765 4321","turno":"Tarde","password":"Clave1234"}"""
        postJson("/auth/registro", body)
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.rol").value("OPERARIO"))
        postJson("/auth/registro", body)
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.errores.correo").exists())
        postJson("/auth/login", """{"correo":"ana@test.cl","password":"Clave1234"}""").andExpect(status().isOk)
    }

    @Test
    fun registroInvalidoDevuelveErrorPorCampo() {
        postJson("/auth/registro", """{"nombre":"A1","correo":"no-es-correo","telefono":"123","turno":"","password":"corta"}""")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errores.nombre").exists())
            .andExpect(jsonPath("$.errores.correo").exists())
            .andExpect(jsonPath("$.errores.telefono").exists())
            .andExpect(jsonPath("$.errores.turno").exists())
            .andExpect(jsonPath("$.errores.password").exists())
    }

    @Test
    fun recuperacionConCodigoIncorrectoFalla() {
        postJson("/auth/recuperar", """{"correo":"carlos.munoz@agropollo.cl"}""").andExpect(status().isOk)
        val usuario = repository.findByCorreoIgnoreCase("carlos.munoz@agropollo.cl")!!
        assertNotEquals(null, usuario.codigoRecuperacion)
        postJson("/auth/restablecer", """{"correo":"carlos.munoz@agropollo.cl","codigo":"000000","nuevaPassword":"Nueva1234"}""")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errores.codigo").exists())
    }

    @Test
    fun recuperarCorreoInexistenteRespondeIgual() {
        postJson("/auth/recuperar", """{"correo":"nadie@test.cl"}""").andExpect(status().isOk)
    }

    @Test
    fun perfilRolYEliminar() {
        val creado = postJson(
            "/auth/registro",
            """{"nombre":"Luis Vega","correo":"luis@test.cl","telefono":"912345678","turno":"Noche","password":"Clave1234"}"""
        ).andReturn().response.contentAsString
        val id = Regex("\"idUsuario\":(\\d+)").find(creado)!!.groupValues[1]

        mvc.perform(put("/usuarios/$id").contentType(MediaType.APPLICATION_JSON)
            .content("""{"nombre":"Luis Vega Soto","correo":"luis@test.cl","telefono":"912345678","turno":"Mañana"}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.turno").value("Mañana"))

        mvc.perform(put("/usuarios/$id/rol").contentType(MediaType.APPLICATION_JSON).content("""{"rol":"SUPERVISOR"}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.rol").value("SUPERVISOR"))

        mvc.perform(delete("/usuarios/$id")).andExpect(status().isNoContent)
        mvc.perform(get("/usuarios/$id")).andExpect(status().isNotFound)
    }

    @Test
    fun noSePuedeEliminarAlUnicoAdministrador() {
        val admin = repository.findByCorreoIgnoreCase("admin@agropollo.cl")!!
        mvc.perform(delete("/usuarios/${admin.idUsuario}")).andExpect(status().isBadRequest)
    }
}
