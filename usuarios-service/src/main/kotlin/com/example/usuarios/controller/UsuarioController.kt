package com.example.usuarios.controller

import com.example.usuarios.dto.CambioRolRequest
import com.example.usuarios.dto.PerfilRequest
import com.example.usuarios.dto.UsuarioResponse
import com.example.usuarios.model.Rol
import com.example.usuarios.service.UsuarioService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/usuarios")
class UsuarioController(private val service: UsuarioService) {

    @GetMapping
    fun listar(): List<UsuarioResponse> = service.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Int): UsuarioResponse = service.obtener(id)

    @GetMapping("/rol/{rol}")
    fun porRol(@PathVariable rol: Rol): List<UsuarioResponse> = service.porRol(rol)

    @PutMapping("/{id}")
    fun actualizarPerfil(@PathVariable id: Int, @Valid @RequestBody datos: PerfilRequest): UsuarioResponse =
        service.actualizarPerfil(id, datos)

    @PutMapping("/{id}/rol")
    fun cambiarRol(@PathVariable id: Int, @Valid @RequestBody datos: CambioRolRequest): UsuarioResponse =
        service.cambiarRol(id, datos.rol!!)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Int) = service.eliminar(id)
}
