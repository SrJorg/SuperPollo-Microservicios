package com.example.alertas.controller

import com.example.alertas.dto.AccionRequest
import com.example.alertas.dto.ComentarioRequest
import com.example.alertas.model.Accion
import com.example.alertas.service.AccionService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/acciones")
class AccionController(private val service: AccionService) {

    @GetMapping
    fun listar(): List<Accion> = service.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): Accion = service.obtener(id)

    @GetMapping("/galpon/{id}")
    fun porGalpon(@PathVariable id: Int): List<Accion> = service.porGalpon(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun registrar(@Valid @RequestBody datos: AccionRequest): Accion = service.registrar(datos)

    @PutMapping("/{id}")
    fun editar(@PathVariable id: Long, @Valid @RequestBody datos: ComentarioRequest): Accion =
        service.editarComentario(id, datos.comentario!!)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Long) = service.eliminar(id)
}
