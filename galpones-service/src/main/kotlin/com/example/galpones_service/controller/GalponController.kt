package com.example.galpones_service.controller

import com.example.galpones_service.dto.GalponRequest
import com.example.galpones_service.model.Galpon
import com.example.galpones_service.service.GalponService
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
@RequestMapping("/galpones")
class GalponController(private val service: GalponService) {

    @GetMapping
    fun listar(): List<Galpon> = service.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Int): Galpon = service.obtener(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@Valid @RequestBody datos: GalponRequest): Galpon = service.crear(datos)

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Int, @Valid @RequestBody datos: GalponRequest): Galpon =
        service.actualizar(id, datos)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Int) = service.eliminar(id)
}
