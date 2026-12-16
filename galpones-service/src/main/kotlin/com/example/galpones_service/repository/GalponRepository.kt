package com.example.galpones_service.repository

import com.example.galpones_service.model.Galpon
import org.springframework.data.jpa.repository.JpaRepository

interface GalponRepository : JpaRepository<Galpon, Int> {
    fun existsByNomGalponIgnoreCase(nomGalpon: String): Boolean
    fun existsByNomGalponIgnoreCaseAndIdGalponNot(nomGalpon: String, idGalpon: Int): Boolean
}
