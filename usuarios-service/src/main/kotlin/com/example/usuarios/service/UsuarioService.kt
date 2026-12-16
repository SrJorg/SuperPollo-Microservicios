package com.example.usuarios.service

import com.example.usuarios.dto.PerfilRequest
import com.example.usuarios.dto.UsuarioResponse
import com.example.usuarios.exception.ConflictoException
import com.example.usuarios.exception.RecursoNoEncontradoException
import com.example.usuarios.exception.SolicitudInvalidaException
import com.example.usuarios.model.Rol
import com.example.usuarios.model.Usuario
import com.example.usuarios.repository.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UsuarioService(private val repository: UsuarioRepository) {

    fun listar(): List<UsuarioResponse> = repository.findAll().sortedBy { it.idUsuario }.map(UsuarioResponse::de)

    fun porRol(rol: Rol): List<UsuarioResponse> = repository.findByRol(rol).map(UsuarioResponse::de)

    fun obtener(id: Int): UsuarioResponse = UsuarioResponse.de(buscar(id))

    @Transactional
    fun actualizarPerfil(id: Int, datos: PerfilRequest): UsuarioResponse {
        val usuario = buscar(id)
        val correo = datos.correo!!.trim().lowercase()
        if (repository.existsByCorreoIgnoreCaseAndIdUsuarioNot(correo, id)) {
            throw ConflictoException("El correo ya está registrado", mapOf("correo" to "El correo ya está registrado"))
        }
        usuario.nombre = datos.nombre!!.trim()
        usuario.correo = correo
        usuario.telefono = datos.telefono!!.trim()
        usuario.turno = datos.turno!!.trim()
        return UsuarioResponse.de(repository.save(usuario))
    }

    @Transactional
    fun cambiarRol(id: Int, rol: Rol): UsuarioResponse {
        val usuario = buscar(id)
        if (usuario.rol == Rol.ADMINISTRADOR && rol != Rol.ADMINISTRADOR) verificarNoEsUltimoAdmin()
        usuario.rol = rol
        return UsuarioResponse.de(repository.save(usuario))
    }

    @Transactional
    fun eliminar(id: Int) {
        val usuario = buscar(id)
        if (usuario.rol == Rol.ADMINISTRADOR) verificarNoEsUltimoAdmin()
        repository.delete(usuario)
    }

    /** Siempre debe quedar al menos un administrador para poder gestionar el sistema. */
    private fun verificarNoEsUltimoAdmin() {
        if (repository.countByRol(Rol.ADMINISTRADOR) <= 1) {
            throw SolicitudInvalidaException("Debe quedar al menos un administrador")
        }
    }

    private fun buscar(id: Int): Usuario =
        repository.findById(id).orElseThrow { RecursoNoEncontradoException("Usuario", id) }
}
