package org.art.VideoBayAD.data

import org.art.VideoBayAD.domain.TransaccionDTO
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

object TransaccionesDAO {

    private fun ResultRow.toTransaccionDTO() = TransaccionDTO(
        idTransaccion = this[Transacciones.idTransaccion],
        idUsuario = this[Transacciones.idUsuario],
        idVideo = this[Transacciones.idVideo],
        tipo = this[Transacciones.tipo],
        fecha = this[Transacciones.fecha],
        cantidad = this[Transacciones.cantidad]
    )

    fun insertar(t: TransaccionDTO) = transaction {
        Transacciones.insert {
            it[idUsuario] = t.idUsuario
            it[idVideo] = t.idVideo
            it[tipo] = t.tipo
            it[fecha] = t.fecha
            it[cantidad] = t.cantidad
        } get Transacciones.idTransaccion
    }

    fun actualizar(id: Int, t: TransaccionDTO) = transaction {
        Transacciones.update({ Transacciones.idTransaccion eq id }) {
            it[idUsuario] = t.idUsuario
            it[idVideo] = t.idVideo
            it[tipo] = t.tipo
            it[fecha] = t.fecha
            it[cantidad] = t.cantidad
        }
    }

    fun seleccionarTodos() = transaction {
        Transacciones.selectAll().map { it.toTransaccionDTO() }
    }

    fun seleccionarPorId(id: Int) = transaction {
        Transacciones.selectAll().where { Transacciones.idTransaccion eq id }
            .map { it.toTransaccionDTO() }
            .singleOrNull()
    }

    fun eliminar(id: Int) = transaction {
        Transacciones.deleteWhere { Transacciones.idTransaccion eq id }
    }
}
