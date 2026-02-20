package org.art.VideoBayAD.plugins

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.art.VideoBayAD.routes.transaccionesRouting
import org.art.VideoBayAD.routes.usuarioRouting
import org.art.VideoBayAD.routes.videoRouting

fun Application.configureRouting() {
    routing {
        // Registramos las rutas de usuarios
        usuarioRouting()
        // Registramos las rutas de video
        videoRouting()
        // Registramos las rutas de transacciones
        transaccionesRouting()

    }
}
