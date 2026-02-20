package org.art.VideoBayAD.services

import org.art.VideoBayAD.data.TipoVideo
import org.art.VideoBayAD.data.VideoDAO
import org.art.VideoBayAD.domain.VideoDTO

/**
 * Capa de Servicio: Lógica de negocio para los videos.
 */
object VideoService {

    /**
     * Obtiene todos los videos.
     */
    fun listarVideos(): List<VideoDTO> {
        return VideoDAO.seleccionarTodos()
    }

    /**
     * Busca un video por ID.
     */
    fun buscarPorId(id: Int): VideoDTO? {
        return VideoDAO.seleccionarPorId(id)
    }

    /**
     * Busca un video por ID.
     */
    fun buscarPorImdb(imdbCode: String): VideoDTO? {
        return VideoDAO.seleccionarTodos().firstOrNull {
            it.imdbCode == imdbCode && it.tipo == TipoVideo.MOVIE
        }
    }

    /**
     * Lógica para crear un video.
     * Aquí podríamos verificar si ya existe un IMDB o Game Serial antes de insertar.
     */
    fun registrarVideo(video: VideoDTO): Int {
        // Validación según tipo
        when (video.tipo) {
            TipoVideo.MOVIE -> {
                require(!video.imdbCode.isNullOrBlank()) { "Una película debe tener imdbCode" }
                require(video.gameSerial.isNullOrBlank()) { "Una película no puede tener gameSerial" }
            }
            TipoVideo.VIDEOGAME -> {
                require(!video.gameSerial.isNullOrBlank()) { "Un videojuego debe tener gameSerial" }
                require(video.imdbCode.isNullOrBlank()) { "Un videojuego no puede tener imdbCode" }
                require(video.videoUrl.isNullOrBlank()) { "Un videojuego no puede tener videoUrl" }
            }
        }

        val existe = VideoDAO.seleccionarTodos().any {
            (it.imdbCode != null && it.imdbCode == video.imdbCode) ||
                    (it.gameSerial != null && it.gameSerial == video.gameSerial)
        }
        if (existe) return -1

        return VideoDAO.insertar(video)
    }

    /**
     * Actualiza un video existente.
     */
    fun actualizarVideo(id: Int, video: VideoDTO): Int {
        // Validación según tipo
        when (video.tipo) {
            TipoVideo.MOVIE -> {
                require(!video.imdbCode.isNullOrBlank()) { "Una película debe tener imdbCode" }
                require(video.gameSerial.isNullOrBlank()) { "Una película no puede tener gameSerial" }
            }
            TipoVideo.VIDEOGAME -> {
                require(!video.gameSerial.isNullOrBlank()) { "Un videojuego debe tener gameSerial" }
                require(video.imdbCode.isNullOrBlank()) { "Un videojuego no puede tener imdbCode" }
                require(video.videoUrl.isNullOrBlank()) { "Un videojuego no puede tener videoUrl" }
            }
        }

        // Validación de duplicados (excluyendo el mismo registro que estamos actualizando)
        val existe = VideoDAO.seleccionarTodos().any {
            it.idVideo != id &&
                    ((it.imdbCode != null && it.imdbCode == video.imdbCode) ||
                            (it.gameSerial != null && it.gameSerial == video.gameSerial))
        }
        if (existe) throw IllegalArgumentException("Ya existe otro video con ese imdbCode o gameSerial")

        return VideoDAO.actualizar(id, video)
    }

    /**
     * Elimina un video.
     */
    fun borrarVideo(id: Int): Int {
        return VideoDAO.eliminar(id)
    }
}
