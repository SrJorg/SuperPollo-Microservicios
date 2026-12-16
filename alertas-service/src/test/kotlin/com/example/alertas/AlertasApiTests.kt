package com.example.alertas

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
class AlertasApiTests {

    @Autowired lateinit var context: WebApplicationContext
    lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build()
    }

    private fun postJson(url: String, body: String) =
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))

    @Test
    fun crudDeAcciones() {
        val creada = postJson(
            "/acciones",
            """{"idGalpon":1,"tipo":"REVISION","comentario":"Todo ok","fechaHora":1700000000000,"autor":"Test","rol":"OPERARIO"}"""
        ).andExpect(status().isCreated).andReturn().response.contentAsString
        val id = Regex("\"id\":(\\d+)").find(creada)!!.groupValues[1]

        mvc.perform(put("/acciones/$id").contentType(MediaType.APPLICATION_JSON).content("""{"comentario":"Editado"}"""))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.comentario").value("Editado"))

        mvc.perform(delete("/acciones/$id")).andExpect(status().isNoContent)
        mvc.perform(get("/acciones/$id")).andExpect(status().isNotFound)
    }

    @Test
    fun accionInvalidaDevuelveErrorPorCampo() {
        postJson("/acciones", """{"idGalpon":0,"comentario":"x","fechaHora":1}""")
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errores.idGalpon").exists())
            .andExpect(jsonPath("$.errores.tipo").exists())
            .andExpect(jsonPath("$.errores.autor").exists())
    }

    @Test
    fun alertaSeCreaSeAtiendeYNoSePierdeAlRepublicar() {
        val body = """{"clave":"1-1700000000000-TEMPERATURA","idGalpon":1,"nombreGalpon":"Galpón 1","sector":"1A",
            "tipo":"TEMPERATURA","titulo":"Temperatura fuera de rango","detalle":"40 °C","severidad":"CRITICO","fechaHora":1700000000000}"""
        postJson("/alertas", body).andExpect(status().isCreated)
        mvc.perform(put("/alertas/1-1700000000000-TEMPERATURA/atendida"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.atendidaEn").isNumber)
        postJson("/alertas", body).andExpect(jsonPath("$.atendidaEn").isNumber)
    }

    @Test
    fun atenderAlertaInexistenteDevuelve404() {
        mvc.perform(put("/alertas/no-existe/atendida")).andExpect(status().isNotFound)
    }
}
