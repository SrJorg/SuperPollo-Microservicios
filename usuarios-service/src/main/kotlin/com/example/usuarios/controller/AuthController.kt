package com.example.usuarios.controller

import com.example.usuarios.dto.LoginRequest
import com.example.usuarios.dto.MensajeResponse
import com.example.usuarios.dto.RecuperarRequest
import com.example.usuarios.dto.RegistroRequest
import com.example.usuarios.dto.RestablecerRequest
import com.example.usuarios.dto.UsuarioResponse
import com.example.usuarios.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(private val service: AuthService) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody datos: LoginRequest): UsuarioResponse = service.login(datos)

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    fun registro(@Valid @RequestBody datos: RegistroRequest): UsuarioResponse = service.registrar(datos)

    @PostMapping("/recuperar")
    fun recuperar(@Valid @RequestBody datos: RecuperarRequest): MensajeResponse {
        service.solicitarCodigo(datos.correo!!)
        return MensajeResponse("Si el correo está registrado, se envió un código de recuperación")
    }

    @PostMapping("/restablecer")
    fun restablecer(@Valid @RequestBody datos: RestablecerRequest): MensajeResponse {
        service.restablecer(datos)
        return MensajeResponse("Contraseña actualizada")
    }
}
