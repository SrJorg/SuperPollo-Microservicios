package com.example.alertas.service

import com.example.alertas.dto.AccionRequest
import com.example.alertas.exception.RecursoNoEncontradoException
import com.example.alertas.model.Accion
import com.example.alertas.repository.AccionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AccionService(private val repository: AccionRepository) {

    fun listar(): List<Accion> = repository.findAll().sortedByDescending { it.fechaHora }

    fun porGalpon(idGalpon: Int): List<Accion> = repository.findByIdGalpon(idGalpon).sortedByDescending { it.fechaHora }

    fun obtener(id: Long): Accion =
        repository.findById(id).orElseThrow { RecursoNoEncontradoException("Acción", id) }

    @Transactional
    fun registrar(datos: AccionRequest): Accion = repository.save(
        Accion(
            idGalpon = datos.idGalpon!!,
            tipo = datos.tipo!!,
            comentario = datos.comentario.orEmpty().trim(),
            fechaHora = datos.fechaHora!!,
            autor = datos.autor!!.trim(),
            rol = datos.rol
        )
    )

    @Transactional
    fun editarComentario(id: Long, comentario: String): Accion {
        val accion = obtener(id)
        accion.comentario = comentario.trim()
        return repository.save(accion)
    }

    @Transactional
    fun eliminar(id: Long) {
        repository.delete(obtener(id))
    }
}
