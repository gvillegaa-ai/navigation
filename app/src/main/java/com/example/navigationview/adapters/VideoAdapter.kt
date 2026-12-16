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
import com.example.navigationview.models.VideoYoutube
import com.example.navigationview.utils.UrlUtils

class VideoAdapter(
    private val context: Context,
    private val dataSource: List<VideoYoutube>
) : BaseAdapter() {

    private val inflater: LayoutInflater =
        context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    override fun getCount(): Int = dataSource.size
    override fun getItem(position: Int): Any = dataSource[position]
    override fun getItemId(position: Int): Long = dataSource[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val rowView = convertView ?: inflater.inflate(R.layout.item_video, parent, false)

        val txtTitulo = rowView.findViewById<TextView>(R.id.txtTituloVideo)
        val imgPortada = rowView.findViewById<ImageView>(R.id.imgPortadaVideo)
        val txtFecha = rowView.findViewById<TextView>(R.id.txtFechaVideo)
        val txtEnlace = rowView.findViewById<TextView>(R.id.txtEnlaceVideo)
        val btnEnlace = rowView.findViewById<View>(R.id.btnEnlaceVideo)

        val video = getItem(position) as VideoYoutube

        txtTitulo.text = video.titulo.orEmpty()
        txtFecha.text = context.getString(R.string.fecha_publicacion, video.fecha_publicacion.orEmpty())

        val linkUrl = video.enlaceUrl
        txtEnlace.text = linkUrl
        txtEnlace.paintFlags = txtEnlace.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        Glide.with(context)
            .load(video.imagen.orEmpty())
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .into(imgPortada)

        val clickListener = View.OnClickListener {
            UrlUtils.abrirEnlace(context, video.enlaceUrl)
        }

        rowView.setOnClickListener(clickListener)
        btnEnlace?.setOnClickListener(clickListener)
        txtEnlace.setOnClickListener(clickListener)
        imgPortada.setOnClickListener(clickListener)

        return rowView
    }
}
