package org.art.VideoBayAD.core

import org.art.VideoBayAD.data.TipoTransaccion
import org.art.VideoBayAD.data.TipoVideo
import org.art.VideoBayAD.data.Transacciones
import org.art.VideoBayAD.data.Usuarios
import org.art.VideoBayAD.data.Video
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.sql.DriverManager
import java.sql.SQLException
import java.time.LocalDate
import java.time.LocalDateTime

object ConexionDB {
    // Parámetros de conexión al servidor de base de datos
    private const val HOST = "localhost"
    private const val PORT = 3306
    private const val DATABASE = "VideoBay" // Nombre de nuestra BD
    private const val USER = "dam"
    private const val PASSWORD = "Dam2526"

    private val URL = "jdbc:mysql://$HOST:$PORT/$DATABASE?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid"

    // URL sin base de datos, para crearla si no existe
    private val URL_ROOT = "jdbc:mysql://$HOST:$PORT/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Madrid"

    // Propiedad para almacenar la instancia de la base de datos de Exposed
    lateinit var db: Database // LA INSTANCIA DE LA CONEXIÓN EXPOSED


    fun conectar() {
        try {
            // Conectamos al servidor sin seleccionar BD
            DriverManager.getConnection(URL_ROOT, USER, PASSWORD).use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS $DATABASE CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;")
                    println("Base de datos '$DATABASE' verificada/creada.")
                }
            }
            // Conexión a la base de datos creada
            db = Database.connect(
                url = URL,
                user = USER,
                password = PASSWORD
            )
            println("Conexión establecida con éxito en $HOST")
        } catch (e: Exception) {
            println("Error al conectar con la base de datos: ${e.message}")
        }

        transaction(db) {
            // Crear todas las tablas al mismo tiempo
            SchemaUtils.create(
                Usuarios, // Primero las independientes
                Video,    // Luego Video
                Transacciones // Finalmente las que dependen de las anteriores
            )
            println("Esquema de la base de datos verificado/creado correctamente.")

            // Insertar datos iniciales solo si la tabla está vacía
            if (Usuarios.selectAll().empty()) {

                Usuarios.insert {
                    it[nombre] = "Art"
                    it[mail] = "admin@videobay.com"
                    it[password] = "1234"
                    it[fechaNacimiento] = LocalDate.of(2003, 3, 3)
                }
                Usuarios.insert {
                    it[nombre] = "Laura"
                    it[mail] = "wife@videobay.com"
                    it[password] = "1234"
                    it[fechaNacimiento] = LocalDate.of(2002, 8, 8)
                }
                Usuarios.insert {
                    it[nombre] = "Atenea"
                    it[mail] = "atena@mail.com"
                    it[password] = "pass123"
                    it[fechaNacimiento] = LocalDate.of(2000, 5, 15)
                }

                println("Usuarios iniciales insertados.")
            }

            if (Video.selectAll().empty()) {

                Video.insert {
                    it[titulo] = "Mad God"
                    it[tipo] = TipoVideo.MOVIE
                    it[imdbCode] = "tt15090124"
                    it[videoUrl] = "https://vidsrc-embed.ru/embed/movie/tt15090124"
                    it[precioCompra] = 4.50
                    it[precioVenta] = 20.00
                    it[stock] = 2
                }
                Video.insert {
                    it[titulo] = "964 Pinocchio"
                    it[tipo] = TipoVideo.MOVIE
                    it[imdbCode] = "tt0225009"
                    it[videoUrl] = "https://vidsrc-embed.ru/embed/movie/tt0225009"
                    it[precioCompra] = 3.50
                    it[precioVenta] = 15.00
                    it[stock] = 3
                }
                Video.insert {
                    it[titulo] = "Ponyo"
                    it[tipo] = TipoVideo.MOVIE
                    it[imdbCode] = "tt0876563"
                    it[videoUrl] = "https://vidsrc-embed.ru/embed/movie/tt0876563"
                    it[precioCompra] = 3.50
                    it[precioVenta] = 12.00
                    it[stock] = 8
                }
                Video.insert {
                    it[titulo] = "Bloodborne"
                    it[tipo] = TipoVideo.VIDEOGAME
                    it[gameSerial] = "CUSA03173"
                    it[precioCompra] = 10.00
                    it[precioVenta] = 22.00
                    it[stock] = 9
                }
                println("Video iniciales insertados.")
            }

            if (Transacciones.selectAll().empty()) {

                Transacciones.insert {
                    it[idUsuario] = 1
                    it[idVideo] = 1
                    it[tipo] = TipoTransaccion.COMPRA
                    it[fecha] = LocalDate.now()
                    it[cantidad] = 1
                }

                Transacciones.insert {
                    it[idUsuario] = 1
                    it[idVideo] = 2
                    it[tipo] = TipoTransaccion.VENTA
                    it[fecha] = LocalDate.now()
                    it[cantidad] = 2
                }

                println("Transacciones iniciales insertadas.")
            }

        }

    }


}
