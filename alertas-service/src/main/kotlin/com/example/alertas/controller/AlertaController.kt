package com.example.alertas.controller

import com.example.alertas.dto.AlertaRequest
import com.example.alertas.model.Alerta
import com.example.alertas.service.AlertaService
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
@RequestMapping("/alertas")
class AlertaController(private val service: AlertaService) {

    @GetMapping
    fun listar(): List<Alerta> = service.listar()

    @GetMapping("/{clave}")
    fun obtener(@PathVariable clave: String): Alerta = service.obtener(clave)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@Valid @RequestBody datos: AlertaRequest): Alerta = service.crear(datos)

    @PutMapping("/{clave}/atendida")
    fun marcarAtendida(@PathVariable clave: String): Alerta = service.marcarAtendida(clave)

    @DeleteMapping("/{clave}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable clave: String) = service.eliminar(clave)
}
