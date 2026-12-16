package com.example.alertas.repository

import com.example.alertas.model.Accion
import org.springframework.data.jpa.repository.JpaRepository

interface AccionRepository : JpaRepository<Accion, Long> {
    fun findByIdGalpon(idGalpon: Int): List<Accion>
}
