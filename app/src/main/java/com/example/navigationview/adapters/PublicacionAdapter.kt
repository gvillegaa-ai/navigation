package com.example.navigationview.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.navigationview.R
import com.example.navigationview.documents.Enlaces
import com.example.navigationview.models.Publicacion

class PublicacionAdapter(
    private val lista: List<Publicacion>,
    private val onHtmlClick: (Publicacion) -> Unit
) : RecyclerView.Adapter<PublicacionAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val seccion: TextView = v.findViewById(R.id.seccion)
        val titulo: TextView = v.findViewById(R.id.titulo)
        val autores: TextView = v.findViewById(R.id.autores)
        val fecha: TextView = v.findViewById(R.id.fecha)
        val doi: TextView = v.findViewById(R.id.doi)
        val btnPdf: Button = v.findViewById(R.id.pdf)
        val btnHtml: Button = v.findViewById(R.id.html)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val v = LayoutInflater.from(p.context).inflate(R.layout.item_pub, p, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, i: Int) {
        val p = lista[i]
        h.seccion.text = p.seccion.ifBlank { "Artículo" }
        h.titulo.text = p.titulo
        h.autores.text = if (p.autores.isNotBlank()) "Autores: ${p.autores}" else ""
        h.fecha.text = if (p.fecha.isNotBlank()) "Publicado: ${p.fecha}" else ""
        h.doi.text = if (p.doi.isNotBlank()) "DOI: ${p.doi}" else ""
        h.doi.visibility = if (p.doi.isNotBlank()) View.VISIBLE else View.GONE

        // PDF Button
        if (p.pdf.isNotBlank()) {
            h.btnPdf.visibility = View.VISIBLE
            h.btnPdf.setOnClickListener { Enlaces.descargar(h.itemView.context, p.pdf) }
        } else {
            h.btnPdf.visibility = View.GONE
        }

        // HTML Button
        if (p.html.isNotBlank()) {
            h.btnHtml.visibility = View.VISIBLE
            h.btnHtml.setOnClickListener { onHtmlClick(p) }
        } else {
            h.btnHtml.visibility = View.GONE
        }
    }

    override fun getItemCount() = lista.size
}
