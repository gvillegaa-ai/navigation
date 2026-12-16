package com.example.navigationview

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.navigationview.utils.UrlUtils

class TikTokFragment : Fragment(R.layout.fragment_tiktok) {

    private var webView: WebView? = null
    private var progressBar: ProgressBar? = null
    private var txtError: TextView? = null
    private val tiktokUrl = "https://www.tiktok.com/@uteq.ec"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        webView = view.findViewById(R.id.webViewTiktok)
        progressBar = view.findViewById(R.id.pbTiktok)
        txtError = view.findViewById(R.id.txtErrorTiktok)

        val btnReload = view.findViewById<View>(R.id.btnReloadTiktok)
        val btnAbrirApp = view.findViewById<View>(R.id.btnAbrirAppTiktok)

        webView?.settings?.javaScriptEnabled = true
        webView?.settings?.domStorageEnabled = true

        webView?.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressBar?.visibility = View.VISIBLE
                txtError?.visibility = View.GONE
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBar?.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    progressBar?.visibility = View.GONE
                    txtError?.visibility = View.VISIBLE
                }
            }
        }

        btnReload?.setOnClickListener {
            txtError?.visibility = View.GONE
            webView?.loadUrl(tiktokUrl)
        }

        txtError?.setOnClickListener {
            txtError?.visibility = View.GONE
            webView?.loadUrl(tiktokUrl)
        }

        btnAbrirApp?.setOnClickListener {
            UrlUtils.abrirEnlace(requireContext(), tiktokUrl)
        }

        webView?.loadUrl(tiktokUrl)
    }

    override fun onDestroyView() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null
        super.onDestroyView()
    }
}
