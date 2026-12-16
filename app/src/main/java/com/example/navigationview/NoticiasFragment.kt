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
import com.example.navigationview.adapters.NoticiaAdapter
import com.example.navigationview.data.SupabaseManager
import com.example.navigationview.models.Noticia
import com.example.navigationview.utils.UrlUtils
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class NoticiasFragment : Fragment(R.layout.fragment_noticias) {

    private var pbNoticias: ProgressBar? = null
    private var txtErrorNoticias: TextView? = null
    private var lvNoticias: ListView? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pbNoticias = view.findViewById(R.id.pbNoticias)
        txtErrorNoticias = view.findViewById(R.id.txtErrorNoticias)
        lvNoticias = view.findViewById(R.id.lvNoticias)

        val footer = LayoutInflater.from(requireContext()).inflate(R.layout.footer_uteq, lvNoticias, false)
        lvNoticias?.addFooterView(footer, null, false)

        txtErrorNoticias?.setOnClickListener { cargarNoticias() }

        cargarNoticias()
    }

    private fun cargarNoticias() {
        pbNoticias?.visibility = View.VISIBLE
        txtErrorNoticias?.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val noticias = SupabaseManager.client
                    .from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(20)
                    }
                    .decodeList<Noticia>()

                pbNoticias?.visibility = View.GONE

                val context = context ?: return@launch
                val adapter = NoticiaAdapter(context, noticias)
                lvNoticias?.adapter = adapter

                lvNoticias?.setOnItemClickListener { _, _, position, _ ->
                    if (position < noticias.size) {
                        UrlUtils.abrirEnlace(context, noticias[position].enlaceUrl)
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                pbNoticias?.visibility = View.GONE
                txtErrorNoticias?.visibility = View.VISIBLE
                if (isAdded) {
                    Toast.makeText(context, "Error al cargar noticias: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
