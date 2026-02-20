package org.art.VideoBayAD.domain

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class UsuarioPublicDTO(
    val id: Int,
    val nombre: String,
    @Serializable(with = LocalDateSerializer::class) // Indicamos el traductor
    val fechaNacimiento: LocalDate
)
