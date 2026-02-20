package org.art.VideoBayAD.services

import org.art.VideoBayAD.data.UsuariosDAO
import org.art.VideoBayAD.domain.UsuarioDTO
import org.art.VideoBayAD.domain.UsuarioPublicDTO
import java.time.LocalDate
import java.time.Period

/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object UsuariosService {

    /**
     * Obtiene todos los usuarios. Podría aplicar filtros o lógica adicional.
     */
    fun listarUsuarios(): List<UsuarioDTO> {
        return UsuariosDAO.seleccionarTodos()
    }

    /**
     * Obtiene todos los usuarios sin revelar contraseñas ni mails. Podría aplicar filtros o lógica adicional.
     */
    fun listarUsuariosPublic(): List<UsuarioPublicDTO> {
        return UsuariosDAO.seleccionarTodosPublic()
    }

    /**
     * Busca un usuario por ID.
     */
    fun buscarPorId(id: Int): UsuarioDTO? {
        return UsuariosDAO.seleccionarPorId(id)
    }

    /**
     * Busca un usuario por ID sin revelar contraseñas ni mails.
     */
    fun buscarPorIdPublic(id: Int): UsuarioPublicDTO? {
        return UsuariosDAO.seleccionarPorIdPublic(id)
    }

    /**
     * Valida las credenciales de un usuario.
     */
    fun buscarPorEmail(mail: String, pass: String): UsuarioDTO? {
        val usuario = UsuariosDAO.seleccionarPorEmail(mail)
        // Comparamos el email y la contraseña antes de dar el OK
        return if (usuario != null && usuario.password == pass) usuario else null
    }

    /**
     * Lógica para crear un usuario.
     * Aquí podríamos verificar si el email ya existe antes de insertar.
     */
    fun registrarUsuario(usuario: UsuarioDTO): Int {
        //Comprobar si el mail ya está en la lista
        val existe = UsuariosDAO.seleccionarTodos().any { it.mail == usuario.mail }
        if (existe) return -1

        // Validar mayoría de edad (18 años)
        val edad = Period.between(usuario.fechaNacimiento, LocalDate.now()).years
        if (edad < 18) return -2

        return UsuariosDAO.insertar(usuario)
    }

    /**
     * Actualiza un usuario existente.
     */
    fun actualizarUsuario(id: Int, usuario: UsuarioDTO): Int {

        val existe = UsuariosDAO.seleccionarTodos().any {
            it.id != id && it.mail == usuario.mail
        }
        if (existe) return -1

        val edad = Period.between(usuario.fechaNacimiento, LocalDate.now()).years
        if (edad < 18) return -2

        return UsuariosDAO.actualizar(id, usuario)
    }


    /**
     * Elimina un usuario.
     */
    fun borrarUsuario(id: Int): Int {
        return UsuariosDAO.eliminar(id)
    }
}