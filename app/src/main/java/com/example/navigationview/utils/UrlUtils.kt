package com.example.navigationview.utils

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

object UrlUtils {
    fun abrirEnlace(context: Context, rawUrl: String?) {
        val url = rawUrl?.trim().orEmpty()
        if (url.isNotBlank()) {
            val fullUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
                "https://$url"
            } else {
                url
            }
            try {
                val intent = Intent(Intent.ACTION_VIEW, fullUrl.toUri())
                context.startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(context, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Enlace no disponible", Toast.LENGTH_SHORT).show()
        }
    }
}
