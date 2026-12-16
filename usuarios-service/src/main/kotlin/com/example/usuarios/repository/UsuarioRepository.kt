package com.example.usuarios.repository

import com.example.usuarios.model.Rol
import com.example.usuarios.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository

interface UsuarioRepository : JpaRepository<Usuario, Int> {
    fun findByRol(rol: Rol): List<Usuario>
    fun findByCorreoIgnoreCase(correo: String): Usuario?
    fun existsByCorreoIgnoreCase(correo: String): Boolean
    fun existsByCorreoIgnoreCaseAndIdUsuarioNot(correo: String, idUsuario: Int): Boolean
    fun countByRol(rol: Rol): Long
}
