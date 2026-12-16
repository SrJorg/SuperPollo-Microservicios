package com.example.galpones_service.service

import com.example.galpones_service.dto.GalponRequest
import com.example.galpones_service.exception.ConflictoException
import com.example.galpones_service.exception.RecursoNoEncontradoException
import com.example.galpones_service.model.Galpon
import com.example.galpones_service.repository.GalponRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GalponService(private val repository: GalponRepository) {

    fun listar(): List<Galpon> = repository.findAll().sortedBy { it.idGalpon }

    fun obtener(id: Int): Galpon =
        repository.findById(id).orElseThrow { RecursoNoEncontradoException("Galpón", id) }

    @Transactional
    fun crear(datos: GalponRequest): Galpon {
        val nombre = datos.nomGalpon!!.trim()
        if (repository.existsByNomGalponIgnoreCase(nombre)) nombreRepetido()
        return repository.save(Galpon(nomGalpon = nombre, idSector = datos.idSector!!.trim(), edadAve = datos.edadAve!!))
    }

    @Transactional
    fun actualizar(id: Int, datos: GalponRequest): Galpon {
        val galpon = obtener(id)
        val nombre = datos.nomGalpon!!.trim()
        if (repository.existsByNomGalponIgnoreCaseAndIdGalponNot(nombre, id)) nombreRepetido()
        galpon.nomGalpon = nombre
        galpon.idSector = datos.idSector!!.trim()
        galpon.edadAve = datos.edadAve!!
        return repository.save(galpon)
    }

    @Transactional
    fun eliminar(id: Int) {
        repository.delete(obtener(id))
    }

    private fun nombreRepetido(): Nothing =
        throw ConflictoException("Ya existe un galpón con ese nombre", mapOf("nomGalpon" to "Ya existe un galpón con ese nombre"))
}
