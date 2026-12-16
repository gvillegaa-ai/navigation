package com.example.navigationview

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.navigationview.adapters.IssueAdapter
import com.example.navigationview.adapters.PublicacionAdapter
import com.example.navigationview.adapters.RevistaOjsAdapter
import com.example.navigationview.adapters.RevistaSupabaseAdapter
import com.example.navigationview.api.Api
import com.example.navigationview.data.SupabaseManager
import com.example.navigationview.models.Issue
import com.example.navigationview.models.Publicacion
import com.example.navigationview.models.Revista
import com.example.navigationview.models.RevistaSupabase
import com.google.android.material.tabs.TabLayout
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch

class RevistasFragment : Fragment(R.layout.fragment_revistas) {

    private var tabLayout: TabLayout? = null
    private var pbRevistas: ProgressBar? = null
    private var txtError: TextView? = null

    private var rvOjs: RecyclerView? = null
    private var lvSupabase: ListView? = null

    private var barBreadcrumb: View? = null
    private var btnVolver: TextView? = null
    private var txtTituloNivel: TextView? = null

    // OJS Level State: 0 = Journals, 1 = Issues, 2 = Publications
    private var ojsLevel = 0
    private var currentJournal: Revista? = null
    private var currentIssue: Issue? = null

    private val revistasOjs = mutableListOf<Revista>()
    private val issuesOjs = mutableListOf<Issue>()
    private val publicacionesOjs = mutableListOf<Publicacion>()

    private val revistasSupabase = mutableListOf<RevistaSupabase>()
    private var supabaseLoaded = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tabLayout = view.findViewById(R.id.tabLayoutRevistas)
        pbRevistas = view.findViewById(R.id.pbRevistas)
        txtError = view.findViewById(R.id.txtErrorRevistas)

        rvOjs = view.findViewById(R.id.rvOjs)
        lvSupabase = view.findViewById(R.id.lvRevistasSupabase)

        barBreadcrumb = view.findViewById(R.id.barBreadcrumb)
        btnVolver = view.findViewById(R.id.btnVolverOjs)
        txtTituloNivel = view.findViewById(R.id.txtTituloNivelOjs)

        rvOjs?.layoutManager = LinearLayoutManager(requireContext())

        val footerSupabase = LayoutInflater.from(requireContext()).inflate(R.layout.footer_uteq, lvSupabase, false)
        lvSupabase?.addFooterView(footerSupabase, null, false)

        tabLayout?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                if (tab?.position == 0) {
                    rvOjs?.visibility = View.VISIBLE
                    lvSupabase?.visibility = View.GONE
                    actualizarBarraBreadcrumb()
                    if (revistasOjs.isEmpty() && ojsLevel == 0) cargarJournalsOjs()
                } else {
                    rvOjs?.visibility = View.GONE
                    barBreadcrumb?.visibility = View.GONE
                    lvSupabase?.visibility = View.VISIBLE
                    if (!supabaseLoaded) cargarRevistasSupabase()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        btnVolver?.setOnClickListener {
            volverNivelAnteriorOjs()
        }

        txtError?.setOnClickListener {
            if (tabLayout?.selectedTabPosition == 0) {
                when (ojsLevel) {
                    0 -> cargarJournalsOjs()
                    1 -> currentJournal?.let { cargarIssuesOjs(it) }
                    2 -> currentIssue?.let { cargarPubsOjs(it) }
                }
            } else {
                cargarRevistasSupabase()
            }
        }

        cargarJournalsOjs()
    }

    private fun actualizarBarraBreadcrumb() {
        if (tabLayout?.selectedTabPosition != 0) {
            barBreadcrumb?.visibility = View.GONE
            return
        }

        when (ojsLevel) {
            0 -> {
                barBreadcrumb?.visibility = View.GONE
            }
            1 -> {
                barBreadcrumb?.visibility = View.VISIBLE
                txtTituloNivel?.text = currentJournal?.nombre ?: "Ediciones"
            }
            2 -> {
                barBreadcrumb?.visibility = View.VISIBLE
                txtTituloNivel?.text = currentIssue?.titulo ?: "Artículos"
            }
        }
    }

    private fun volverNivelAnteriorOjs() {
        if (ojsLevel == 2) {
            currentJournal?.let { cargarIssuesOjs(it) }
        } else if (ojsLevel == 1) {
            cargarJournalsOjs()
        }
    }

    private fun cargarJournalsOjs() {
        ojsLevel = 0
        currentJournal = null
        currentIssue = null
        actualizarBarraBreadcrumb()

        pbRevistas?.visibility = View.VISIBLE
        txtError?.visibility = View.GONE

        val context = context ?: return
        Api.cancelar(context, this)
        Api.get(context, this, "journals.php", { arr ->
            revistasOjs.clear()
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { revistasOjs.add(Revista.desde(it)) }
            }
            pbRevistas?.visibility = View.GONE

            val adapter = RevistaOjsAdapter(revistasOjs) { revista ->
                cargarIssuesOjs(revista)
            }
            rvOjs?.adapter = adapter

        }, { msg ->
            pbRevistas?.visibility = View.GONE
            txtError?.visibility = View.VISIBLE
            txtError?.text = "$msg · Tocar para reintentar"
        })
    }

    private fun cargarIssuesOjs(revista: Revista) {
        ojsLevel = 1
        currentJournal = revista
        currentIssue = null
        actualizarBarraBreadcrumb()

        pbRevistas?.visibility = View.VISIBLE
        txtError?.visibility = View.GONE

        val context = context ?: return
        Api.cancelar(context, this)
        Api.get(context, this, "issues.php?j_id=${Uri.encode(revista.id)}", { arr ->
            issuesOjs.clear()
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { issuesOjs.add(Issue.desde(it)) }
            }
            pbRevistas?.visibility = View.GONE

            val adapter = IssueAdapter(issuesOjs) { issue ->
                cargarPubsOjs(issue)
            }
            rvOjs?.adapter = adapter

        }, { msg ->
            pbRevistas?.visibility = View.GONE
            txtError?.visibility = View.VISIBLE
            txtError?.text = "$msg · Tocar para reintentar"
        })
    }

    private fun cargarPubsOjs(issue: Issue) {
        ojsLevel = 2
        currentIssue = issue
        actualizarBarraBreadcrumb()

        pbRevistas?.visibility = View.VISIBLE
        txtError?.visibility = View.GONE

        val context = context ?: return
        Api.cancelar(context, this)
        Api.get(context, this, "pubs.php?i_id=${Uri.encode(issue.id)}", { arr ->
            publicacionesOjs.clear()
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { publicacionesOjs.add(Publicacion.desde(it)) }
            }
            pbRevistas?.visibility = View.GONE

            val adapter = PublicacionAdapter(publicacionesOjs) { pub ->
                if (pub.html.isNotBlank()) {
                    val bundle = Bundle().apply {
                        putString("url", pub.html)
                    }
                    findNavController().navigate(R.id.detalleFragment, bundle)
                }
            }
            rvOjs?.adapter = adapter

        }, { msg ->
            pbRevistas?.visibility = View.GONE
            txtError?.visibility = View.VISIBLE
            txtError?.text = "$msg · Tocar para reintentar"
        })
    }

    private fun cargarRevistasSupabase() {
        pbRevistas?.visibility = View.VISIBLE
        txtError?.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val lista = SupabaseManager.client
                    .from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(20)
                    }
                    .decodeList<RevistaSupabase>()

                pbRevistas?.visibility = View.GONE
                supabaseLoaded = true
                revistasSupabase.clear()
                revistasSupabase.addAll(lista)

                val ctx = context ?: return@launch
                val adapter = RevistaSupabaseAdapter(ctx, revistasSupabase)
                lvSupabase?.adapter = adapter

            } catch (e: Exception) {
                e.printStackTrace()
                pbRevistas?.visibility = View.GONE
                txtError?.visibility = View.VISIBLE
                if (isAdded) {
                    Toast.makeText(context, "Error al cargar boletines: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        context?.let { Api.cancelar(it, this) }
        super.onDestroyView()
    }
}
