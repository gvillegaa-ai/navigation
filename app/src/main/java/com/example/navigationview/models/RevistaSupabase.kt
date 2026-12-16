package com.example.navigationview.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class RevistaSupabase(
    val id: Long = 0,
    val titulo: String? = "",
    val imagen: String? = "",
    val anio: Int? = 0,
    val mes: JsonElement? = null,
    val url: String? = "",
    val enlace: String? = ""
) {
    val enlaceUrl: String
        get() = if (!url.isNullOrBlank()) url else enlace.orEmpty()

    val mesTexto: String
        get() = try {
            mes?.jsonPrimitive?.content ?: ""
        } catch (_: Exception) {
            mes?.toString() ?: ""
        }
}
