package com.example.navigationview.adapters

import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.navigationview.R
import com.example.navigationview.models.Noticia
import com.example.navigationview.utils.UrlUtils

class NoticiaAdapter(
    private val context: Context,
    private val dataSource: List<Noticia>
) : BaseAdapter() {

    private val inflater: LayoutInflater =
        context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    override fun getCount(): Int = dataSource.size
    override fun getItem(position: Int): Any = dataSource[position]
    override fun getItemId(position: Int): Long = dataSource[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val rowView = convertView ?: inflater.inflate(R.layout.item_noticia, parent, false)

        val txtCategoria = rowView.findViewById<TextView>(R.id.txtCategoria)
        val txtTitular = rowView.findViewById<TextView>(R.id.txtTitular)
        val imgPortada = rowView.findViewById<ImageView>(R.id.imgPortada)
        val txtFecha = rowView.findViewById<TextView>(R.id.txtFecha)
        val txtEnlace = rowView.findViewById<TextView>(R.id.txtEnlace)
        val btnEnlace = rowView.findViewById<View>(R.id.btnEnlaceNoticia)

        val noticia = getItem(position) as Noticia

        txtCategoria.text = noticia.categoria.orEmpty()
        txtTitular.text = noticia.titularTexto
        txtFecha.text = context.getString(R.string.fecha_publicacion, noticia.fecha_publicacion.orEmpty())

        val linkUrl = noticia.enlaceUrl
        txtEnlace.text = linkUrl
        txtEnlace.paintFlags = txtEnlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        Glide.with(context)
            .load(noticia.imagen.orEmpty())
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .into(imgPortada)

        val clickListener = View.OnClickListener {
            UrlUtils.abrirEnlace(context, noticia.enlaceUrl)
        }

        rowView.setOnClickListener(clickListener)
        btnEnlace?.setOnClickListener(clickListener)
        txtEnlace.setOnClickListener(clickListener)
        imgPortada.setOnClickListener(clickListener)

        return rowView
    }
}
