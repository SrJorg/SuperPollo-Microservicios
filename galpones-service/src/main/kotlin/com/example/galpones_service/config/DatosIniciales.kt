package com.example.galpones_service.config

import com.example.galpones_service.model.Galpon
import com.example.galpones_service.repository.GalponRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

/** Carga los galpones de ejemplo solo si la tabla está vacía. */
@Component
class DatosIniciales(private val repository: GalponRepository) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (repository.count() == 0L) {
            repository.saveAll(
                listOf(
                    Galpon(nomGalpon = "Galpón 1", idSector = "1A", edadAve = 1),
                    Galpon(nomGalpon = "Galpón 2", idSector = "1B", edadAve = 5),
                    Galpon(nomGalpon = "Galpón 3", idSector = "2A", edadAve = 12),
                    Galpon(nomGalpon = "Galpón 4", idSector = "2B", edadAve = 20),
                    Galpon(nomGalpon = "Galpón 5", idSector = "3A", edadAve = 30),
                    Galpon(nomGalpon = "Galpón 6", idSector = "3B", edadAve = 40)
                )
            )
        }
    }
}
