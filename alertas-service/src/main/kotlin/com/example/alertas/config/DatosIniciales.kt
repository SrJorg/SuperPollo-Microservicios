package com.example.alertas.config

import com.example.alertas.model.Accion
import com.example.alertas.model.Alerta
import com.example.alertas.model.EstadoGalpon
import com.example.alertas.model.Rol
import com.example.alertas.model.TipoAccion
import com.example.alertas.model.TipoAlerta
import com.example.alertas.repository.AccionRepository
import com.example.alertas.repository.AlertaRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component

/** Alertas y acciones de ejemplo (solo si las tablas están vacías). */
@Component
class DatosIniciales(
    private val alertas: AlertaRepository,
    private val acciones: AccionRepository
) : CommandLineRunner {

    override fun run(vararg args: String) {
        val ahora = System.currentTimeMillis()

        if (alertas.count() == 0L) {
            fun alerta(
                idGalpon: Int, sector: String, tipo: TipoAlerta, titulo: String, detalle: String,
                severidad: EstadoGalpon, haceMin: Long, atendidaHaceMin: Long? = null
            ): Alerta {
                val fecha = ahora - haceMin * 60_000
                return Alerta(
                    clave = "$idGalpon-$fecha-${tipo.name}",
                    idGalpon = idGalpon, nombreGalpon = "Galpón $idGalpon", sector = sector,
                    tipo = tipo, titulo = titulo, detalle = detalle, severidad = severidad,
                    fechaHora = fecha, atendidaEn = atendidaHaceMin?.let { ahora - it * 60_000 }
                )
            }
            alertas.saveAll(
                listOf(
                    alerta(2, "1B", TipoAlerta.TEMPERATURA, "Temperatura fuera de rango", "35 °C", EstadoGalpon.CRITICO, 12),
                    alerta(3, "2A", TipoAlerta.TEMPERATURA, "Temperatura fuera de rango", "31 °C", EstadoGalpon.ADVERTENCIA, 28),
                    alerta(3, "2A", TipoAlerta.HUMEDAD, "Humedad elevada", "68 %", EstadoGalpon.ADVERTENCIA, 28),
                    alerta(4, "2B", TipoAlerta.TEMPERATURA, "Temperatura fuera de rango", "20 °C", EstadoGalpon.CRITICO, 60),
                    alerta(4, "2B", TipoAlerta.HUMEDAD, "Humedad baja", "45 %", EstadoGalpon.ADVERTENCIA, 60),
                    alerta(5, "3A", TipoAlerta.TEMPERATURA, "Temperatura fuera de rango", "25 °C", EstadoGalpon.CRITICO, 62),
                    alerta(5, "3A", TipoAlerta.HUMEDAD, "Humedad elevada", "70 %", EstadoGalpon.ADVERTENCIA, 62, atendidaHaceMin = 40)
                )
            )
        }

        if (acciones.count() == 0L) {
            acciones.saveAll(
                listOf(
                    Accion(idGalpon = 2, tipo = TipoAccion.VENTILACION, comentario = "Ventilación óptima",
                        fechaHora = ahora - 5 * 60_000, autor = "Carlos Muñoz", rol = Rol.OPERARIO),
                    Accion(idGalpon = 2, tipo = TipoAccion.OTRA, comentario = "Se solicita más personal de apoyo.",
                        fechaHora = ahora - 2 * 60_000, autor = "Andrés Contreras", rol = Rol.SUPERVISOR),
                    Accion(idGalpon = 5, tipo = TipoAccion.REVISION, comentario = "Revisión de humedad: alerta atendida.",
                        fechaHora = ahora - 40 * 60_000, autor = "Felipe Rojas", rol = Rol.OPERARIO),
                    Accion(idGalpon = 4, tipo = TipoAccion.SENSORES, comentario = "Verificación de sensores sin novedades.",
                        fechaHora = ahora - 3 * 3_600_000, autor = "Daniela Soto", rol = Rol.OPERARIO)
                )
            )
        }
    }
}
