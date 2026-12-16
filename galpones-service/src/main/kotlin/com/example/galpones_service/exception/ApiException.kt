package com.example.galpones_service.exception

import org.springframework.http.HttpStatus

/** Excepción base de la API. Cada subclase define su código HTTP y GlobalExceptionHandler responde con él. */
abstract class ApiException(
    val status: HttpStatus,
    mensaje: String,
    val errores: Map<String, String> = emptyMap()
) : RuntimeException(mensaje)

class RecursoNoEncontradoException(recurso: String, id: Any) :
    ApiException(HttpStatus.NOT_FOUND, "$recurso $id no existe")

class ConflictoException(mensaje: String, errores: Map<String, String> = emptyMap()) :
    ApiException(HttpStatus.CONFLICT, mensaje, errores)

class NoAutorizadoException(mensaje: String) :
    ApiException(HttpStatus.UNAUTHORIZED, mensaje)

class SolicitudInvalidaException(mensaje: String, errores: Map<String, String> = emptyMap()) :
    ApiException(HttpStatus.BAD_REQUEST, mensaje, errores)
