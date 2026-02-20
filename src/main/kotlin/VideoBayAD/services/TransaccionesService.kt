package org.art.VideoBayAD.services

import org.art.VideoBayAD.data.TipoTransaccion
import org.art.VideoBayAD.data.TransaccionesDAO
import org.art.VideoBayAD.data.UsuariosDAO
import org.art.VideoBayAD.data.VideoDAO
import org.art.VideoBayAD.domain.TransaccionDTO

/**
 * Capa de Servicio: Lógica de negocio para las transacciones.
 */
object TransaccionesService {

    /**
     * Obtiene todas las transacciones.
     */
    fun listarTransacciones(): List<TransaccionDTO> {
        return TransaccionesDAO.seleccionarTodos()
    }

    /**
     * Busca una transacción por ID.
     */
    fun buscarPorId(id: Int): TransaccionDTO? {
        return TransaccionesDAO.seleccionarPorId(id)
    }

    /**
     * Lógica para crear una transacción.
     * Aquí podríamos validar stock antes de insertar una compra.
     */
    fun registrarTransaccion(transaccion: TransaccionDTO): Int {
        if (transaccion.cantidad <= 0) return -1

        val video = VideoDAO.seleccionarPorId(transaccion.idVideo)
            ?: return -1
        val usuario = UsuariosDAO.seleccionarPorId(transaccion.idUsuario)
            ?: return -3

        when (transaccion.tipo) {
            TipoTransaccion.COMPRA -> {
                video.stock += transaccion.cantidad
                VideoDAO.actualizar(video.idVideo, video)
            }
            TipoTransaccion.VENTA -> {
                if (video.stock < transaccion.cantidad) return -2
                video.stock -= transaccion.cantidad
                VideoDAO.actualizar(video.idVideo, video)
            }
        }

        return TransaccionesDAO.insertar(transaccion)
    }

    /**
     * Actualiza una transacción existente.
     */
    fun actualizarTransaccion(id: Int, transaccion: TransaccionDTO): Int {
        return TransaccionesDAO.actualizar(id, transaccion)
    }

    /**
     * Elimina una transacción.
     */
    fun borrarTransaccion(id: Int): Int {
        return TransaccionesDAO.eliminar(id)
    }
}
