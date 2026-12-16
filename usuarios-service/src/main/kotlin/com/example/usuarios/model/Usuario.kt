package com.example.usuarios.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Usuario(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val idUsuario: Int? = null,
    var nombre: String,
    @Column(unique = true)
    var correo: String,
    var telefono: String,
    var turno: String,
    @Enumerated(EnumType.STRING)
    var rol: Rol,
    /** Contraseña cifrada con BCrypt. Nunca se envía al cliente. */
    var passwordHash: String = "",
    var codigoRecuperacion: String? = null,
    var codigoExpiraEn: Long? = null
)
