package org.art.VideoBayAD.domain

import kotlinx.serialization.Serializable
import org.art.VideoBayAD.data.TipoVideo

@Serializable
data class VideoDTO(
    val idVideo: Int,
    val titulo: String,
    val tipo: TipoVideo,
    val imdbCode: String? = null,
    val gameSerial: String? = null,
    val videoUrl: String? = null,
    val precioCompra: Double,
    val precioVenta: Double,
    var stock: Int
)
