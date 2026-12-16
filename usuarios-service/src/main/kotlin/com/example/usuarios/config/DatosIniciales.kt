package com.example.usuarios.config

import com.example.usuarios.model.Rol
import com.example.usuarios.model.Usuario
import com.example.usuarios.repository.UsuarioRepository
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component

/**
 * Usuarios de ejemplo (solo si la tabla está vacía). Todos usan la contraseña de demo
 * "Pollo1234", que está documentada en el README.
 */
@Component
class DatosIniciales(
    private val repository: UsuarioRepository,
    private val encoder: PasswordEncoder
) : CommandLineRunner {

    override fun run(vararg args: String) {
        if (repository.count() > 0L) return
        val clave = encoder.encode(PASSWORD_DEMO)!!
        fun u(nombre: String, correo: String, telefono: String, turno: String, rol: Rol) =
            Usuario(nombre = nombre, correo = correo, telefono = telefono, turno = turno, rol = rol, passwordHash = clave)
        repository.saveAll(
            listOf(
                u("Carlos Muñoz", "carlos.munoz@agropollo.cl", "+56912345671", "Mañana", Rol.OPERARIO),
                u("Daniela Soto", "daniela.soto@agropollo.cl", "+56912345672", "Tarde", Rol.OPERARIO),
                u("Felipe Rojas", "felipe.rojas@agropollo.cl", "+56912345673", "Noche", Rol.OPERARIO),
                u("Andrés Contreras", "andres.contreras@agropollo.cl", "+56912345674", "Mañana", Rol.SUPERVISOR),
                u("Camila Fuentes", "camila.fuentes@agropollo.cl", "+56912345675", "Tarde", Rol.SUPERVISOR),
                u("Rodrigo Morales", "rodrigo.morales@agropollo.cl", "+56912345676", "Mañana", Rol.JEFATURA),
                u("Valentina Díaz", "admin@agropollo.cl", "+56912345677", "Mañana", Rol.ADMINISTRADOR)
            )
        )
    }

    companion object {
        const val PASSWORD_DEMO = "Pollo1234"
    }
}
