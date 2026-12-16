package com.example.alertas.service

import com.example.alertas.dto.AlertaRequest
import com.example.alertas.exception.RecursoNoEncontradoException
import com.example.alertas.model.Alerta
import com.example.alertas.repository.AlertaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AlertaService(private val repository: AlertaRepository) {

    fun listar(): List<Alerta> = repository.findAll().sortedByDescending { it.fechaHora }

    fun obtener(clave: String): Alerta =
        repository.findById(clave).orElseThrow { RecursoNoEncontradoException("Alerta", clave) }

    /** Si la alerta ya existe se devuelve tal cual, para no perder si ya estaba atendida. */
    @Transactional
    fun crear(datos: AlertaRequest): Alerta {
        repository.findById(datos.clave!!).orElse(null)?.let { return it }
        return repository.save(
            Alerta(
                clave = datos.clave,
                idGalpon = datos.idGalpon!!,
                nombreGalpon = datos.nombreGalpon!!,
                sector = datos.sector!!,
                tipo = datos.tipo!!,
                titulo = datos.titulo!!,
                detalle = datos.detalle.orEmpty(),
                severidad = datos.severidad!!,
                fechaHora = datos.fechaHora!!,
                atendidaEn = datos.atendidaEn
            )
        )
    }

    @Transactional
    fun marcarAtendida(clave: String): Alerta {
        val alerta = obtener(clave)
        if (alerta.atendidaEn == null) alerta.atendidaEn = System.currentTimeMillis()
        return repository.save(alerta)
    }

    @Transactional
    fun eliminar(clave: String) {
        repository.delete(obtener(clave))
    }
}
