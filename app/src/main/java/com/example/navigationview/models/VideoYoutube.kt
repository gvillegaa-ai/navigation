package com.example.navigationview.models

import kotlinx.serialization.Serializable

@Serializable
data class VideoYoutube(
    val id: Long = 0,
    val titulo: String? = "",
    val imagen: String? = "",
    val fecha_publicacion: String? = "",
    val url: String? = "",
    val enlace: String? = ""
) {
    val enlaceUrl: String
        get() = if (!url.isNullOrBlank()) url else enlace.orEmpty()
}
