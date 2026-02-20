package org.art.VideoBayAD.data

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.Column
import org.jetbrains.exposed.sql.javatime.CurrentDate
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDate


/**
 * Define la tabla 'transacciones' en la base de datos.
 * Hereda de [Table] de Exposed.
 * Cada propiedad es una columna.
 */
object Transacciones : Table("transacciones") {

    // 1. ID_TRANSACCION: Clave Primaria, Auto-Incrementable (INT)
    val idTransaccion: Column<Int> = integer("id_transaccion").autoIncrement()

    // 2. ID_USUARIO: Clave foránea -> usuarios(id)
    val idUsuario: Column<Int> =
        integer("id_usuario").references(Usuarios.id, onDelete = org.jetbrains.exposed.sql.ReferenceOption.CASCADE)

    // 3. ID_VIDEO: Clave foránea -> video(id_video)
    val idVideo: Column<Int> =
        integer("id_video").references(Video.idVideo)

    // 4. Tipo: ENUM('COMPRA','VENTA')
    val tipo: Column<TipoTransaccion> = enumerationByName("tipo", 10, TipoTransaccion::class)

    // 5. Fecha: (DATETIME) DEFAULT CURRENT_TIMESTAMP
    val fecha: Column<LocalDate> = date("fecha").defaultExpression(CurrentDate)

    // 6. Cantidad: (INT) DEFAULT 1
    val cantidad: Column<Int> = integer("cantidad").default(1)

    // 7. Definición explícita de la clave primaria
    override val primaryKey = PrimaryKey(idTransaccion)
}

/**
 * Enum que representa el tipo de transacción.
 */
enum class TipoTransaccion {
    COMPRA,
    VENTA
}
