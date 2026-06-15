package com.ytauto

import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.*
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var btnBack: ImageButton
    private lateinit var btnForward: ImageButton
    private lateinit var btnReload: ImageButton
    private lateinit var navBar: View

    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private lateinit var fullscreenContainer: FrameLayout

    private val prefs by lazy {
        getSharedPreferences("ytauto_prefs", Context.MODE_PRIVATE)
    }

    companion object {
        private const val HOME_URL = "https://www.youtube.com"
        private const val KEY_LAST_URL = "last_url"

        // User-agent do Chrome desktop para evitar bloqueio do YouTube
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/124.0.0.0 Safari/537.36"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fullscreenContainer = findViewById(R.id.fullscreen_container)
        webView           = findViewById(R.id.webview)
        btnBack           = findViewById(R.id.btn_back)
        btnForward        = findViewById(R.id.btn_forward)
        btnReload         = findViewById(R.id.btn_reload)
        navBar            = findViewById(R.id.nav_bar)

        setupWebView()
        setupNavButtons()

        val lastUrl = prefs.getString(KEY_LAST_URL, HOME_URL) ?: HOME_URL
        webView.loadUrl(lastUrl)
    }

    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled        = true
            domStorageEnabled        = true
            mediaPlaybackRequiresUserGesture = false
            userAgentString          = USER_AGENT
            loadWithOverviewMode     = true
            useWideViewPort          = true
            setSupportZoom(true)
            builtInZoomControls      = true
            displayZoomControls      = false
            mixedContentMode         = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                // Persiste última URL visitada
                prefs.edit().putString(KEY_LAST_URL, url).apply()
                updateNavButtons()
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                // Mantém tudo dentro do WebView
                view.loadUrl(request.url.toString())
                return true
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            // Tela cheia automática (para vídeos)
            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                if (customView != null) {
                    onHideCustomView()
                    return
                }
                customView         = view
                customViewCallback = callback
                fullscreenContainer.addView(view)
                fullscreenContainer.visibility = View.VISIBLE
                webView.visibility             = View.GONE
                navBar.visibility              = View.GONE
                window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                )
            }

            override fun onHideCustomView() {
                customView?.let {
                    fullscreenContainer.removeView(it)
                    customView = null
                }
                customViewCallback?.onCustomViewHidden()
                customViewCallback          = null
                fullscreenContainer.visibility = View.GONE
                webView.visibility             = View.VISIBLE
                navBar.visibility              = View.VISIBLE
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
            }

            override fun onPermissionRequest(request: PermissionRequest) {
                // Permite autoplay e acesso a mídia
                request.grant(request.resources)
            }
        }
    }

    private fun setupNavButtons() {
        btnBack.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
            else Toast.makeText(this, "Sem histórico", Toast.LENGTH_SHORT).show()
        }

        btnForward.setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }

        btnReload.setOnClickListener {
            webView.reload()
        }

        // Toque duplo na área de vídeo para esconder/mostrar barra
        navBar.setOnLongClickListener {
            navBar.visibility = View.GONE
            true
        }
    }

    private fun updateNavButtons() {
        btnBack.alpha    = if (webView.canGoBack()) 1f else 0.4f
        btnForward.alpha = if (webView.canGoForward()) 1f else 0.4f
    }

    // Botão físico de voltar navega no WebView
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (customView != null) {
                webView.webChromeClient?.onHideCustomView()
                return true
            }
            if (webView.canGoBack()) {
                webView.goBack()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
