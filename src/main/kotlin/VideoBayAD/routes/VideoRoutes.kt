package org.art.VideoBayAD.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.authenticate
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.art.VideoBayAD.domain.VideoDTO
import org.art.VideoBayAD.services.VideoService

fun Route.videoRouting() {

    val service = VideoService

    route("/videos") {

        // RUTAS PÚBLICAS
        get {
            val lista = service.listarVideos()
            call.respond(lista)
        }

        get("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

            val video = service.buscarPorId(id)
            if (video != null) {
                call.respond(video)
            } else {
                call.respondText("Video no encontrado", status = HttpStatusCode.NotFound)
            }
        }

        // GET /videos/movie/{imdbCode} -> Redirige al enlace del video
        get("/movie/{imdbCode}") {
            val imdbCode = call.parameters["imdbCode"]
                ?: return@get call.respondText(
                    "IMDB Code no proporcionado",
                    status = HttpStatusCode.BadRequest
                )

            // Llamamos al servicio para obtener la película
            val pelicula: VideoDTO? = service.buscarPorImdb(imdbCode)

            if (pelicula != null) {
                if (!pelicula.videoUrl.isNullOrEmpty()) {
                    // Redirige directamente al enlace del video
                    call.respondRedirect(pelicula.videoUrl)
                } else {
                    // Si no hay enlace disponible, devuelve el JSON con info
                    call.respond(pelicula)
                }
            } else {
                call.respondText("Película no encontrada", status = HttpStatusCode.NotFound)
            }
        }


        // RUTAS PROTEGIDAS
        authenticate("auth-session") {

            post {
                try {
                    val video = call.receive<VideoDTO>()
                    val nuevoId = service.registrarVideo(video)
                    if (nuevoId != -1) call.respond(HttpStatusCode.Created, nuevoId)
                    else call.respond(HttpStatusCode.Conflict, "El IMDB o Game Serial ya existe")
                } catch (e: Exception) {
                    call.respondText("Error en los datos: ${e.message}", status = HttpStatusCode.BadRequest)
                }
            }

            put("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@put call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                try {
                    val videoActualizado = call.receive<VideoDTO>()
                    val filas = service.actualizarVideo(id, videoActualizado)

                    if (filas > 0) {
                        call.respondText("Video actualizado correctamente")
                    } else {
                        call.respondText("No se pudo actualizar: Video no encontrado", status = HttpStatusCode.NotFound)
                    }
                } catch (e: Exception) {
                    call.respondText("Error en los datos: ${e.message}", status = HttpStatusCode.BadRequest)
                }
            }

            delete("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respondText("ID no válido", status = HttpStatusCode.BadRequest)

                val eliminado = service.borrarVideo(id)
                if (eliminado > 0) call.respondText("Video eliminado", status = HttpStatusCode.OK)
                else call.respondText("Video no encontrado", status = HttpStatusCode.NotFound)
            }
        }
    }
}
