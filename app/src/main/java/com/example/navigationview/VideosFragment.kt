package com.example.navigationview

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.navigationview.adapters.VideoAdapter
import com.example.navigationview.data.SupabaseManager
import com.example.navigationview.models.VideoYoutube
import com.example.navigationview.utils.UrlUtils
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class VideosFragment : Fragment(R.layout.fragment_youtube) {

    private var pbVideos: ProgressBar? = null
    private var txtErrorVideos: TextView? = null
    private var lvVideos: ListView? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pbVideos = view.findViewById(R.id.pbVideos)
        txtErrorVideos = view.findViewById(R.id.txtErrorVideos)
        lvVideos = view.findViewById(R.id.lvVideos)

        val footer = LayoutInflater.from(requireContext()).inflate(R.layout.footer_uteq, lvVideos, false)
        lvVideos?.addFooterView(footer, null, false)

        txtErrorVideos?.setOnClickListener { cargarVideos() }

        cargarVideos()
    }

    private fun cargarVideos() {
        pbVideos?.visibility = View.VISIBLE
        txtErrorVideos?.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val videos = SupabaseManager.client
                    .from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(20)
                    }
                    .decodeList<VideoYoutube>()

                pbVideos?.visibility = View.GONE

                val context = context ?: return@launch
                val adapter = VideoAdapter(context, videos)
                lvVideos?.adapter = adapter

                lvVideos?.setOnItemClickListener { _, _, position, _ ->
                    if (position < videos.size) {
                        UrlUtils.abrirEnlace(context, videos[position].enlaceUrl)
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                pbVideos?.visibility = View.GONE
                txtErrorVideos?.visibility = View.VISIBLE
                if (isAdded) {
                    Toast.makeText(context, "Error al cargar videos: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
