package com.example.alertas.model

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id

@Entity
class Alerta(
    /** Clave única "idGalpon-fechaHora-TIPO", la misma que genera la app. */
    @Id
    val clave: String,
    val idGalpon: Int,
    val nombreGalpon: String,
    val sector: String,
    @Enumerated(EnumType.STRING) val tipo: TipoAlerta,
    val titulo: String,
    val detalle: String,
    @Enumerated(EnumType.STRING) val severidad: EstadoGalpon,
    val fechaHora: Long,
    var atendidaEn: Long? = null
)
