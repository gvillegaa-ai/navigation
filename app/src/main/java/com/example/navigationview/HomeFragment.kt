package com.example.navigationview

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnAbrirMenu)?.setOnClickListener {
            (activity as? MainActivity)?.openDrawer()
        }
    }
}
