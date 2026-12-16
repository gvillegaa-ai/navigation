package com.example.navigationview.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.navigationview.R
import com.example.navigationview.models.Issue

class IssueAdapter(
    private val lista: List<Issue>,
    private val onItemClick: (Issue) -> Unit
) : RecyclerView.Adapter<IssueAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val meta: TextView = v.findViewById(R.id.meta)
        val titulo: TextView = v.findViewById(R.id.titulo)
        val fecha: TextView = v.findViewById(R.id.fecha)
        val doi: TextView = v.findViewById(R.id.doi)
        val portada: ImageView = v.findViewById(R.id.portada)
        val btnVerArticulos: View = v.findViewById(R.id.btnVerArticulos)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val v = LayoutInflater.from(p.context).inflate(R.layout.item_issue, p, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, i: Int) {
        val item = lista[i]
        val volNum = listOfNotNull(
            item.volumen.takeIf { it.isNotBlank() }?.let { "Vol. $it" },
            item.numero.takeIf { it.isNotBlank() }?.let { "Núm. $it" },
            item.anio.takeIf { it.isNotBlank() }?.let { "($it)" }
        ).joinToString(" ")

        h.meta.text = if (volNum.isNotBlank()) volNum else "Edición UTEQ"
        h.titulo.text = item.titulo
        h.fecha.text = if (item.fecha.isNotBlank()) "Publicado: ${item.fecha}" else ""
        h.doi.text = if (item.doi.isNotBlank()) "DOI: ${item.doi}" else ""
        h.doi.visibility = if (item.doi.isNotBlank()) View.VISIBLE else View.GONE

        Glide.with(h.itemView.context)
            .load(item.portada)
            .placeholder(R.drawable.ic_document)
            .error(R.drawable.ic_document)
            .into(h.portada)

        h.itemView.setOnClickListener { onItemClick(item) }
        h.btnVerArticulos.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = lista.size
}
