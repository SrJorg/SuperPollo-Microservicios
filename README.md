# SuperPollo – Microservicios (Spring Boot + Kotlin)

**Autor:** Jorge Garcia ([SrJorg](https://github.com/SrJorg)) · DSY1105 Evaluación Final Transversal

- App Android: https://github.com/SrJorg/SuperPollo-App
- Tablero Trello: https://trello.com/b/yuysfs6f/superpollo-eft

| Servicio | Puerto | Base de datos (MySQL) |
|---|---|---|
| usuarios-service | 8081 | `superpollo_usuarios` |
| galpones-service | 8082 | `superpollo_galpones` |
| alertas-service | 8083 | `superpollo_alertas` |

Arquitectura de cada servicio: `controller` → `service` → `repository` → `model`, con `dto` (datos de entrada
validados con `@Valid`) y `exception` (jerarquía `ApiException` + `GlobalExceptionHandler`).

## Cómo ejecutar
1. Iniciar **MySQL** desde XAMPP (usuario `root` sin contraseña, puerto 3306). Las bases se crean solas.
   - Si tu MySQL usa otra contraseña: variables de entorno `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`.
2. En cada carpeta: `gradlew.bat bootRun` (Windows) o abrir el proyecto en IntelliJ y ejecutar la clase `...Application`.
3. Los datos de ejemplo se cargan solo la primera vez (si las tablas están vacías).

## Pruebas y cobertura
`gradlew.bat test` en cada carpeta (usan H2 en memoria, no necesitan MySQL). Además de las pruebas de
controlador con MockMvc, cada servicio tiene pruebas unitarias de la capa `service` con **MockK**.
Al terminar se genera el reporte JaCoCo en `build/reports/jacoco/test/html/index.html`.

| Servicio | Pruebas | Cobertura total | Capa service |
|---|---|---|---|
| usuarios-service | 24 | 90 % | 98 % |
| galpones-service | 12 | 83 % | 100 % |
| alertas-service | 13 | 88 % | 100 % |

## Usuarios de demo (contraseña `Pollo1234`)
| Correo | Rol |
|---|---|
| carlos.munoz@agropollo.cl | Operario |
| andres.contreras@agropollo.cl | Supervisor |
| rodrigo.morales@agropollo.cl | Jefatura |
| admin@agropollo.cl | Administrador |

**Recuperar contraseña:** no hay servidor de correo. El código de 6 dígitos aparece en la consola de
`usuarios-service` como `[CORREO SIMULADO] Código de recuperación para ...` (válido 10 minutos).

## Endpoints
### usuarios-service (8081)
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/auth/login` | Inicio de sesión (correo, password) |
| POST | `/auth/registro` | Registro (queda como Operario) |
| POST | `/auth/recuperar` | Genera código de recuperación |
| POST | `/auth/restablecer` | Cambia la contraseña con el código |
| GET | `/usuarios` · `/usuarios/{id}` · `/usuarios/rol/{rol}` | Consultar usuarios |
| PUT | `/usuarios/{id}` | Editar perfil |
| PUT | `/usuarios/{id}/rol` | Cambiar rol (Administrador) |
| DELETE | `/usuarios/{id}` | Eliminar usuario (siempre queda al menos un administrador) |

### galpones-service (8082)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/galpones` · `/galpones/{id}` | Consultar |
| POST | `/galpones` | Crear |
| PUT | `/galpones/{id}` | Editar |
| DELETE | `/galpones/{id}` | Eliminar |

### alertas-service (8083)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/alertas` · `/alertas/{clave}` | Consultar alertas |
| POST | `/alertas` | Publicar alerta |
| PUT | `/alertas/{clave}/atendida` | Marcar como atendida |
| DELETE | `/alertas/{clave}` | Eliminar alerta |
| GET | `/acciones` · `/acciones/{id}` · `/acciones/galpon/{id}` | Consultar acciones |
| POST | `/acciones` | Registrar acción |
| PUT | `/acciones/{id}` | Editar comentario |
| DELETE | `/acciones/{id}` | Eliminar acción |

Errores: `400` con `{"mensaje": ..., "errores": {"campo": "mensaje"}}`, `401` login incorrecto,
`404` no existe, `409` dato duplicado.
