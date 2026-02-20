package org.art.VideoBayAD.domain

import kotlinx.serialization.Serializable
import org.art.VideoBayAD.data.TipoTransaccion
import java.time.LocalDate
import java.time.LocalDateTime


@Serializable
data class TransaccionDTO(
    val idTransaccion: Int,
    val idUsuario: Int,
    val idVideo: Int,
    val tipo: TipoTransaccion,
    @Serializable(with = LocalDateSerializer::class) // Indicamos el traductor
    val fecha: LocalDate,
    val cantidad: Int
)
