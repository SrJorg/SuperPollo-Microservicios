package com.example.usuarios.service

import com.example.usuarios.dto.LoginRequest
import com.example.usuarios.dto.RegistroRequest
import com.example.usuarios.dto.RestablecerRequest
import com.example.usuarios.dto.UsuarioResponse
import com.example.usuarios.exception.ConflictoException
import com.example.usuarios.exception.NoAutorizadoException
import com.example.usuarios.exception.SolicitudInvalidaException
import com.example.usuarios.model.Rol
import com.example.usuarios.model.Usuario
import com.example.usuarios.repository.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.SecureRandom

@Service
class AuthService(
    private val repository: UsuarioRepository,
    private val encoder: PasswordEncoder,
    @Value("\${superpollo.recuperacion.minutos:10}") private val minutosCodigo: Long
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val random = SecureRandom()

    fun login(datos: LoginRequest): UsuarioResponse {
        val usuario = repository.findByCorreoIgnoreCase(datos.correo!!.trim())
        if (usuario == null || !encoder.matches(datos.password, usuario.passwordHash)) {
            throw NoAutorizadoException("Correo o contraseña incorrectos")
        }
        return UsuarioResponse.de(usuario)
    }

    /** Todo usuario nuevo parte como Operario; solo un Administrador puede cambiarle el rol. */
    @Transactional
    fun registrar(datos: RegistroRequest): UsuarioResponse {
        val correo = datos.correo!!.trim().lowercase()
        if (repository.existsByCorreoIgnoreCase(correo)) {
            throw ConflictoException("El correo ya está registrado", mapOf("correo" to "El correo ya está registrado"))
        }
        val nuevo = Usuario(
            nombre = datos.nombre!!.trim(),
            correo = correo,
            telefono = datos.telefono!!.trim(),
            turno = datos.turno!!.trim(),
            rol = Rol.OPERARIO,
            passwordHash = encoder.encode(datos.password!!)!!
        )
        return UsuarioResponse.de(repository.save(nuevo))
    }

    /**
     * Genera un código de 6 dígitos. No hay servidor de correo: el código se muestra
     * en la consola del microservicio (simula el correo que recibiría el usuario).
     * La respuesta es la misma exista o no el correo, para no revelar qué correos están registrados.
     */
    @Transactional
    fun solicitarCodigo(correo: String) {
        val usuario = repository.findByCorreoIgnoreCase(correo.trim()) ?: return
        val codigo = (random.nextInt(900_000) + 100_000).toString()
        usuario.codigoRecuperacion = encoder.encode(codigo)
        usuario.codigoExpiraEn = System.currentTimeMillis() + minutosCodigo * 60_000
        repository.save(usuario)
        log.info("[CORREO SIMULADO] Código de recuperación para {}: {} (válido {} min)", usuario.correo, codigo, minutosCodigo)
    }

    @Transactional
    fun restablecer(datos: RestablecerRequest) {
        val usuario = repository.findByCorreoIgnoreCase(datos.correo!!.trim())
        val hash = usuario?.codigoRecuperacion
        val expira = usuario?.codigoExpiraEn ?: 0
        if (usuario == null || hash == null || expira < System.currentTimeMillis() || !encoder.matches(datos.codigo, hash)) {
            throw SolicitudInvalidaException("Código inválido o vencido", mapOf("codigo" to "Código inválido o vencido"))
        }
        usuario.passwordHash = encoder.encode(datos.nuevaPassword!!)!!
        usuario.codigoRecuperacion = null
        usuario.codigoExpiraEn = null
        repository.save(usuario)
    }
}
