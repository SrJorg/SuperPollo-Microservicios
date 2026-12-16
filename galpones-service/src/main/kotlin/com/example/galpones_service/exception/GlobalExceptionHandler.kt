package com.example.galpones_service.exception

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException

/** Respuesta de error común: mensaje general y, si aplica, un error por campo. */
data class ErrorResponse(
    val status: Int,
    val mensaje: String,
    val errores: Map<String, String> = emptyMap()
)

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun manejarApi(ex: ApiException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(ex.status)
            .body(ErrorResponse(ex.status.value(), ex.message ?: "Error", ex.errores))

    /** Errores de @Valid: un mensaje por cada campo inválido. */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun manejarValidacion(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val errores = ex.bindingResult.fieldErrors
            .groupBy { it.field }
            .mapValues { (_, lista) -> lista.first().defaultMessage ?: "Valor inválido" }
        return ResponseEntity.badRequest()
            .body(ErrorResponse(400, "Hay campos con errores", errores))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentTypeMismatchException::class)
    fun manejarFormato(ex: Exception): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(ErrorResponse(400, "Formato de la solicitud inválido"))

    @ExceptionHandler(NoResourceFoundException::class)
    fun manejarRutaInexistente(ex: NoResourceFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse(404, "Ruta no encontrada"))

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun manejarMetodo(ex: HttpRequestMethodNotSupportedException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(ErrorResponse(405, "Método no permitido"))

    @ExceptionHandler(Exception::class)
    fun manejarInesperado(ex: Exception): ResponseEntity<ErrorResponse> {
        log.error("Error inesperado", ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse(500, "Error interno del servidor"))
    }
}
