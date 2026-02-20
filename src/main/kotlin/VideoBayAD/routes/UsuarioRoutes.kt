package org.art.VideoBayAD.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.clear
import io.ktor.server.sessions.sessions
import io.ktor.server.sessions.set
import org.art.VideoBayAD.domain.LoginRequest
import org.art.VideoBayAD.domain.UserSession
import org.art.VideoBayAD.domain.UsuarioDTO
import org.art.VideoBayAD.services.UsuariosService

fun Route.usuarioRouting() {

    // El controlador llama al Servicio, NUNCA directamente al DAO
    val service = UsuariosService

    // Bloque de Autenticación (Login/Logout)
    route("/auth") {
        post("/login") {

            // Recibimos solo Mail y Password usando el DTO específico
            val login = call.receive<LoginRequest>()
            val usuario = service.buscarPorEmail(login.mail, login.password)

            if (usuario != null) {
                call.sessions.set(UserSession(email = usuario.mail))
                call.respondText("Login exitoso. Bienvenido, ${usuario.nombre}")
            } else {
                call.respond(HttpStatusCode.Unauthorized, "Credenciales incorrectas")
            }
        }

        get("/logout") {
            call.sessions.clear<UserSession>()
            call.respondText("Sesión cerrada correctamente.")
        }
    }

    route("/usuarios") {

// RUTAS PÚBLICAS (GET): Cualquiera puede ver la lista
        // 1. GET: Obtener todos (Lectura)
        get {
            val lista = service.listarUsuariosPublic()
            call.respond(lista) // Ktor convierte automáticamente la lista a JSON
        }

        // 2. GET/{id}: Obtener uno específico (Lectura)
        get("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

            val usuario = service.buscarPorIdPublic(id)
            if (usuario != null) {
                call.respond(usuario)
            } else {
                call.respondText("Usuario no encontrado", status = HttpStatusCode.NotFound)
            }
        }

        // GET: Obtener todos (Lectura) con las contraseñas y mails a la vista (solo puesto para fácilidad de ver el trabajo)
        get ("/hacker") {
            val lista = service.listarUsuarios()
            call.respond(lista) // Ktor convierte automáticamente la lista a JSON
        }

// RUTAS PROTEGIDAS: Solo accesibles si hay sesión iniciada
        authenticate("auth-session") {

            // 3. POST: Crear nuevo (Escritura)
            post {
                try {
                    // Importante: El JSON debe coincidir con el DTO
                    val usuario = call.receive<UsuarioDTO>()
                    val nuevoId = service.registrarUsuario(usuario)

                    when (nuevoId) {
                        -1 -> call.respond(HttpStatusCode.Conflict, "El email ya existe")
                        -2 -> call.respond(HttpStatusCode.Forbidden, "Debe ser mayor de edad para registrarse")
                        else -> call.respondText("Usuario creado correctamente")
                    }
                } catch (e: Exception) {
                    call.respondText("Error en los datos: ${e.message}", status = HttpStatusCode.BadRequest)
                }
            }

            // 4. PUT/{id}: Actualizar (Modificación)
            put("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val usuarioActualizado = call.receive<UsuarioDTO>()
                val filas = service.actualizarUsuario(id, usuarioActualizado)

                when (filas) {
                    -1 -> call.respond(HttpStatusCode.Conflict, "El email ya existe")
                    -2 -> call.respond(HttpStatusCode.Forbidden, "El usuario debe ser mayor de edad")
                    0 -> call.respondText("No se pudo actualizar: Usuario no encontrado", status = HttpStatusCode.NotFound)
                    else -> call.respondText("Usuario actualizado correctamente")
                }
            }

            // 5. DELETE/{id}: Borrar (Eliminación)
            delete("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val eliminado = service.borrarUsuario(id)
                if (eliminado > 0) {
                    call.respondText("Usuario eliminado", status = HttpStatusCode.OK)
                } else {
                    call.respondText("Usuario no encontrado", status = HttpStatusCode.NotFound)
                }
            }
        }
    }
}