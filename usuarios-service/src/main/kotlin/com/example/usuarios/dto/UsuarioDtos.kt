package com.example.usuarios.dto

import com.example.usuarios.model.Rol
import com.example.usuarios.model.Usuario
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

private const val REGEX_NOMBRE = "^[\\p{L} ]{3,40}$"
private const val REGEX_TELEFONO = "^(\\+?56)?[ -]?9[ -]?(\\d[ -]?){8}$"
private const val REGEX_PASSWORD = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$"
private const val MSG_PASSWORD = "Mínimo 8 caracteres, con letras y números"

/** Lo que se envía al cliente: sin contraseña ni código de recuperación. */
data class UsuarioResponse(
    val idUsuario: Int,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val turno: String,
    val rol: Rol
) {
    companion object {
        fun de(u: Usuario) = UsuarioResponse(u.idUsuario!!, u.nombre, u.correo, u.telefono, u.turno, u.rol)
    }
}

data class LoginRequest(
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "Ingresa un correo válido")
    val correo: String? = null,
    @field:NotBlank(message = "La contraseña es obligatoria")
    val password: String? = null
)

data class RegistroRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Pattern(regexp = REGEX_NOMBRE, message = "Entre 3 y 40 caracteres, solo letras y espacios")
    val nombre: String? = null,
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "Ingresa un correo válido")
    val correo: String? = null,
    @field:NotBlank(message = "El teléfono es obligatorio")
    @field:Pattern(regexp = REGEX_TELEFONO, message = "Formato válido: +56 9 1234 5678")
    val telefono: String? = null,
    @field:NotBlank(message = "Selecciona un turno")
    val turno: String? = null,
    @field:NotBlank(message = "La contraseña es obligatoria")
    @field:Pattern(regexp = REGEX_PASSWORD, message = MSG_PASSWORD)
    val password: String? = null
)

data class PerfilRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Pattern(regexp = REGEX_NOMBRE, message = "Entre 3 y 40 caracteres, solo letras y espacios")
    val nombre: String? = null,
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "Ingresa un correo válido")
    val correo: String? = null,
    @field:NotBlank(message = "El teléfono es obligatorio")
    @field:Pattern(regexp = REGEX_TELEFONO, message = "Formato válido: +56 9 1234 5678")
    val telefono: String? = null,
    @field:NotBlank(message = "Selecciona un turno")
    val turno: String? = null
)

data class CambioRolRequest(
    @field:NotNull(message = "Selecciona un rol")
    val rol: Rol? = null
)

data class RecuperarRequest(
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "Ingresa un correo válido")
    val correo: String? = null
)

data class RestablecerRequest(
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "Ingresa un correo válido")
    val correo: String? = null,
    @field:NotBlank(message = "El código es obligatorio")
    @field:Size(min = 6, max = 6, message = "El código tiene 6 dígitos")
    val codigo: String? = null,
    @field:NotBlank(message = "La contraseña es obligatoria")
    @field:Pattern(regexp = REGEX_PASSWORD, message = MSG_PASSWORD)
    val nuevaPassword: String? = null
)

data class MensajeResponse(val mensaje: String)
