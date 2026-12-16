package com.example.alertas.dto

import com.example.alertas.model.EstadoGalpon
import com.example.alertas.model.Rol
import com.example.alertas.model.TipoAccion
import com.example.alertas.model.TipoAlerta
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class AccionRequest(
    @field:NotNull(message = "El galpón es obligatorio")
    @field:Min(value = 1, message = "Galpón inválido")
    val idGalpon: Int? = null,
    @field:NotNull(message = "Selecciona una acción")
    val tipo: TipoAccion? = null,
    @field:Size(max = 200, message = "Máximo 200 caracteres")
    val comentario: String? = "",
    @field:NotNull(message = "La fecha es obligatoria")
    val fechaHora: Long? = null,
    @field:NotBlank(message = "El autor es obligatorio")
    val autor: String? = null,
    val rol: Rol? = null
)

data class ComentarioRequest(
    @field:NotNull(message = "El comentario es obligatorio")
    @field:Size(max = 200, message = "Máximo 200 caracteres")
    val comentario: String? = null
)

data class AlertaRequest(
    @field:NotBlank(message = "La clave es obligatoria")
    val clave: String? = null,
    @field:NotNull(message = "El galpón es obligatorio")
    @field:Min(value = 1, message = "Galpón inválido")
    val idGalpon: Int? = null,
    @field:NotBlank(message = "El nombre del galpón es obligatorio")
    val nombreGalpon: String? = null,
    @field:NotBlank(message = "El sector es obligatorio")
    val sector: String? = null,
    @field:NotNull(message = "El tipo es obligatorio")
    val tipo: TipoAlerta? = null,
    @field:NotBlank(message = "El título es obligatorio")
    val titulo: String? = null,
    val detalle: String? = "",
    @field:NotNull(message = "La severidad es obligatoria")
    val severidad: EstadoGalpon? = null,
    @field:NotNull(message = "La fecha es obligatoria")
    val fechaHora: Long? = null,
    val atendidaEn: Long? = null
)
