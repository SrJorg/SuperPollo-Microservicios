package com.example.galpones_service.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id

@Entity
class Galpon(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val idGalpon: Int? = null,
    var nomGalpon: String,
    var idSector: String,
    var edadAve: Int
)
