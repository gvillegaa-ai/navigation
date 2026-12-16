package com.example.navigationview

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.fragment.app.Fragment

class DetalleFragment : Fragment(R.layout.fragment_detalle) {

    private var webView: WebView? = null
    private var progressBar: ProgressBar? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        webView = view.findViewById(R.id.webViewDetalle)
        progressBar = view.findViewById(R.id.pbDetalle)

        val url = arguments?.getString("url").orEmpty()

        webView?.settings?.javaScriptEnabled = true
        webView?.settings?.domStorageEnabled = true

        webView?.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar?.visibility = View.VISIBLE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar?.visibility = View.GONE
            }
        }

        if (url.isNotBlank()) {
            webView?.loadUrl(url)
        }
    }

    override fun onDestroyView() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null
        super.onDestroyView()
    }
}
