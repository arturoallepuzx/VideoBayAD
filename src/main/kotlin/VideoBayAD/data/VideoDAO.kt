package org.art.VideoBayAD.data

import org.art.VideoBayAD.domain.VideoDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

object VideoDAO {

    private fun ResultRow.toVideoDTO() = VideoDTO(
        idVideo = this[Video.idVideo],
        titulo = this[Video.titulo],
        tipo = this[Video.tipo],
        imdbCode = this[Video.imdbCode],
        gameSerial = this[Video.gameSerial],
        videoUrl = this[Video.videoUrl],
        precioCompra = this[Video.precioCompra],
        precioVenta = this[Video.precioVenta],
        stock = this[Video.stock]
    )

    fun insertar(v: VideoDTO) = transaction {
        Video.insert {
            it[titulo] = v.titulo
            it[tipo] = v.tipo
            it[imdbCode] = v.imdbCode
            it[gameSerial] = v.gameSerial
            it[videoUrl] = v.videoUrl
            it[precioCompra] = v.precioCompra
            it[precioVenta] = v.precioVenta
            it[stock] = v.stock
        } get Video.idVideo
    }

    fun actualizar(id: Int, v: VideoDTO) = transaction {
        Video.update({ Video.idVideo eq id }) {
            it[titulo] = v.titulo
            it[tipo] = v.tipo
            it[imdbCode] = v.imdbCode
            it[gameSerial] = v.gameSerial
            it[videoUrl] = v.videoUrl
            it[precioCompra] = v.precioCompra
            it[precioVenta] = v.precioVenta
            it[stock] = v.stock
        }
    }

    fun seleccionarTodos() = transaction {
        Video.selectAll().map { it.toVideoDTO() }
    }

    fun seleccionarPorId(id: Int) = transaction {
        Video.selectAll().where { Video.idVideo eq id }
            .map { it.toVideoDTO() }
            .singleOrNull()
    }

    fun eliminar(id: Int) = transaction {
        Video.deleteWhere { Video.idVideo eq id }
    }
}
