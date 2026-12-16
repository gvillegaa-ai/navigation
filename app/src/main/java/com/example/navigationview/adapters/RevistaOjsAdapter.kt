package com.example.navigationview.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.navigationview.R
import com.example.navigationview.models.Revista

class RevistaOjsAdapter(
    private val lista: List<Revista>,
    private val onItemClick: (Revista) -> Unit
) : RecyclerView.Adapter<RevistaOjsAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val sigla: TextView = v.findViewById(R.id.sigla)
        val nombre: TextView = v.findViewById(R.id.nombre)
        val descripcion: TextView = v.findViewById(R.id.descripcion)
        val portada: ImageView = v.findViewById(R.id.portada)
        val btnVerEdiciones: View = v.findViewById(R.id.btnVerEdiciones)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val v = LayoutInflater.from(p.context).inflate(R.layout.item_revista_ojs, p, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, i: Int) {
        val r = lista[i]
        h.sigla.text = r.sigla.ifBlank { "UTEQ" }
        h.nombre.text = r.nombre
        h.descripcion.text = r.descripcion

        Glide.with(h.itemView.context)
            .load(r.portada)
            .placeholder(R.drawable.ic_book)
            .error(R.drawable.ic_book)
            .into(h.portada)

        h.itemView.setOnClickListener { onItemClick(r) }
        h.btnVerEdiciones.setOnClickListener { onItemClick(r) }
    }

    override fun getItemCount() = lista.size
}
