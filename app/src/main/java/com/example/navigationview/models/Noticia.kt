package com.example.navigationview.models

import kotlinx.serialization.Serializable

@Serializable
data class Noticia(
    val id: Long = 0,
    val categoria: String? = "",
    val titulo: String? = "",
    val titular: String? = "",
    val imagen: String? = "",
    val fecha_publicacion: String? = "",
    val url: String? = "",
    val enlace: String? = ""
) {
    val titularTexto: String
        get() = if (!titular.isNullOrBlank()) titular else titulo.orEmpty()

    val enlaceUrl: String
        get() = if (!url.isNullOrBlank()) url else enlace.orEmpty()
}
