package com.example.galpones_service.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

/** Datos que se reciben para crear o editar un galpón. */
data class GalponRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(min = 3, max = 40, message = "Debe tener entre 3 y 40 caracteres")
    val nomGalpon: String? = null,

    @field:NotBlank(message = "El sector es obligatorio")
    @field:Size(max = 10, message = "Máximo 10 caracteres")
    val idSector: String? = null,

    @field:NotNull(message = "La edad de las aves es obligatoria")
    @field:Min(value = 1, message = "La edad mínima es 1 día")
    @field:Max(value = 42, message = "La edad máxima es 42 días")
    val edadAve: Int? = null
)
