package com.example.galpones_service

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
class GalponControllerTests {

    @Autowired lateinit var context: WebApplicationContext
    lateinit var mvc: MockMvc

    @BeforeEach
    fun setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build()
    }

    private fun json(nombre: String, sector: String, edad: Int) =
        """{"nomGalpon":"$nombre","idSector":"$sector","edadAve":$edad}"""

    @Test
    fun listaLosGalponesIniciales() {
        mvc.perform(get("/galpones"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].nomGalpon").value("Galpón 1"))
    }

    @Test
    fun crudCompleto() {
        val respuesta = mvc.perform(
            post("/galpones").contentType(MediaType.APPLICATION_JSON).content(json("Galpón Test", "9Z", 10))
        ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.idGalpon").exists())
            .andReturn().response.contentAsString
        val id = Regex("\"idGalpon\":(\\d+)").find(respuesta)!!.groupValues[1]

        mvc.perform(put("/galpones/$id").contentType(MediaType.APPLICATION_JSON).content(json("Galpón Test", "9Z", 11)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.edadAve").value(11))

        mvc.perform(delete("/galpones/$id")).andExpect(status().isNoContent)
        mvc.perform(get("/galpones/$id")).andExpect(status().isNotFound)
    }

    @Test
    fun rechazaDatosInvalidosConErrorPorCampo() {
        mvc.perform(post("/galpones").contentType(MediaType.APPLICATION_JSON).content(json("", "1A", 99)))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.errores.nomGalpon").exists())
            .andExpect(jsonPath("$.errores.edadAve").value("La edad máxima es 42 días"))
    }

    @Test
    fun rechazaNombreRepetido() {
        mvc.perform(post("/galpones").contentType(MediaType.APPLICATION_JSON).content(json("galpón 1", "1A", 5)))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.errores.nomGalpon").exists())
    }
}
