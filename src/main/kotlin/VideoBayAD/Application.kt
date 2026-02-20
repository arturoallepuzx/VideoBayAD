package org.art.VideoBayAD

import io.ktor.server.application.*
import io.ktor.server.netty.EngineMain
import org.art.VideoBayAD.core.ConexionDB
import org.art.VideoBayAD.data.UsuariosDAO
import org.art.VideoBayAD.plugins.configureRouting
import org.art.VideoBayAD.plugins.configureSecurity
import org.art.VideoBayAD.plugins.configureSerialization
import java.time.LocalDate
import kotlin.String

fun main(args: Array<String>) {

    //Levantar Docker Compose
    try {
        println("Levantando base de datos con Docker Compose...")
        ProcessBuilder("docker", "compose", "up", "-d")
            .inheritIO()
            .start()
            .waitFor()
        println("Docker Compose iniciado correctamente.")

    } catch (e: Exception) {
        println("Error al iniciar Docker Compose: ${e.message}")
    }

    // Apagar Docker al cerrar la app
    Runtime.getRuntime().addShutdownHook(Thread {
        println("Apagando Docker Compose...")
        ProcessBuilder("docker", "compose", "down")
            .inheritIO()
            .start()
            .waitFor()
        println("Docker Compose detenido.")
    })

    println("Esperando a que MySQL arranque...")
    Thread.sleep(15000)

    // 1. MODELO: Inicializamos la base de datos primero
    println("Iniciando conexión con la base de datos...")
    ConexionDB.conectar()

    // 2. CONTROLADOR: Iniciamos el motor del servidor
    io.ktor.server.netty.EngineMain.main(args)
}

// Esta función es llamada automáticamente por EngineMain
fun Application.module() {
   // ConexionDB.conectar()
    configureSerialization() // Traducción JSON
    configureSecurity()      // INSTALACIÓN DEL GUARDIÁN (Auth y Sesiones)
    configureRouting()       // Definición de las rutas
}
