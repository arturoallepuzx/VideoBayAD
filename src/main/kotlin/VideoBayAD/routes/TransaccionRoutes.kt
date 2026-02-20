package org.art.VideoBayAD.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.art.VideoBayAD.domain.TransaccionDTO
import org.art.VideoBayAD.services.TransaccionesService

fun Route.transaccionesRouting() {

    val service = TransaccionesService

    route("/transacciones") {

        // RUTAS PÚBLICAS
        get {
            val lista = service.listarTransacciones()
            call.respond(lista)
        }

        get("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

            val transaccion = service.buscarPorId(id)
            if (transaccion != null) {
                call.respond(transaccion)
            } else {
                call.respondText("Transacción no encontrada", status = HttpStatusCode.NotFound)
            }
        }

        // RUTAS PROTEGIDAS
        authenticate("auth-session") {

            post {
                try {
                    val transaccion = call.receive<TransaccionDTO>()
                    val nuevoId = service.registrarTransaccion(transaccion)
                    when (nuevoId) {
                        -1 -> call.respond(HttpStatusCode.BadRequest, "Video no encontrado o cantidad inválida")
                        -2 -> call.respond(HttpStatusCode.Conflict, "No hay suficiente stock para la venta")
                        -3 -> call.respond(HttpStatusCode.BadRequest, "Usuario no encontrado")
                        else -> call.respond(HttpStatusCode.Created, nuevoId)
                    }
                } catch (e: Exception) {
                    call.respondText("Error en los datos: ${e.message}", status = HttpStatusCode.BadRequest)
                }
            }

            put("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val transaccionActualizada = call.receive<TransaccionDTO>()
                val filas = service.actualizarTransaccion(id, transaccionActualizada)

                if (filas > 0) call.respondText("Transacción actualizada correctamente")
                else call.respondText("No se pudo actualizar: Transacción no encontrada", status = HttpStatusCode.NotFound)
            }

            delete("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val eliminado = service.borrarTransaccion(id)
                if (eliminado > 0) call.respondText("Transacción eliminada", status = HttpStatusCode.OK)
                else call.respondText("Transacción no encontrada", status = HttpStatusCode.NotFound)
            }
        }
    }
}
