package org.art.VideoBayAD.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Define la tabla 'video' en la base de datos.
 * Hereda de [Table] de Exposed.
 * Cada propiedad es una columna.
 */
object Video : Table("video") {

    // 1. ID_VIDEO: Clave Primaria, Auto-Incrementable (INT)
    val idVideo: Column<Int> = integer("id_video").autoIncrement()

    // 2. Título: (VARCHAR(150))
    val titulo: Column<String> = varchar("titulo", 150)

    // 3. Tipo: ENUM('MOVIE', 'VIDEOGAME')
    val tipo: Column<TipoVideo> = enumerationByName("tipo", 10, TipoVideo::class)

    // 4. IMDB Code: (VARCHAR(20)), único, nullable
    val imdbCode: Column<String?> = varchar("imdb_code", 20).nullable().uniqueIndex()

    // 5. Game Serial: (VARCHAR(50)), único, nullable
    val gameSerial: Column<String?> = varchar("game_serial", 50).nullable().uniqueIndex()

    // 6. Video URL: (VARCHAR(255)), nullable
    val videoUrl: Column<String?> = varchar("video_url", 255).nullable()

    // 7. Precio Compra: (DOUBLE)
    val precioCompra: Column<Double> = double("precio_compra")

    // 8. Precio Venta: (DOUBLE)
    val precioVenta: Column<Double> = double("precio_venta")

    // 9. Stock: (INT)
    val stock: Column<Int> = integer("stock").default(0)

    // 10. Definición explícita de la clave primaria
    override val primaryKey = PrimaryKey(idVideo)
}

/**
 * Enum que representa el tipo de video.
 */
enum class TipoVideo {
    MOVIE,
    VIDEOGAME
}
