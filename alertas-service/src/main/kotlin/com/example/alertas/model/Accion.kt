package com.example.alertas.model

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Accion(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    val idGalpon: Int,
    @Enumerated(EnumType.STRING) val tipo: TipoAccion,
    var comentario: String,
    val fechaHora: Long,
    val autor: String,
    @Enumerated(EnumType.STRING) val rol: Rol? = null
)
