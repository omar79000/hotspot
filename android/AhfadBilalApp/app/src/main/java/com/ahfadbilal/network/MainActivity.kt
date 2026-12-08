package com.ahfadbilal.network

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val portalUrl = "http://a.com"
    private lateinit var webView: WebView
    private lateinit var loading: LinearLayout
    private lateinit var refreshButton: TextView
    private var startY = 0f
    private var refreshing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(5, 19, 48)
        window.navigationBarColor = Color.rgb(5, 19, 48)
        buildScreen()
        configureWebView()

        // Always open the live portal on a fresh launch; restore only during
        // an Android configuration/process recreation.
        if (savedInstanceState != null && webView.restoreState(savedInstanceState) != null) {
            // Restored WebView state is kept to avoid an unnecessary second request.
        } else {
            webView.loadUrl(portalUrl)
        }
    }

    private fun buildScreen() {
        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(5, 19, 48)) }
        webView = WebView(this)
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))

        loading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 24, 28, 24)
            setBackgroundColor(Color.rgb(5, 19, 48))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ahfad_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        loading.addView(logo, LinearLayout.LayoutParams(150, 150))
        loading.addView(TextView(this).apply {
            text = "أحفاد بلال"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 4)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        loading.addView(TextView(this).apply {
            text = "جاري فتح صفحة الشبكة..."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        })
        val progress = ProgressBar(this)
        loading.addView(progress, LinearLayout.LayoutParams(36, 36).apply { topMargin = 18 })
        root.addView(loading, FrameLayout.LayoutParams(-1, -1))

        refreshButton = TextView(this).apply {
            text = "⟳ تحديث"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(18, 10, 18, 10)
            setBackgroundColor(Color.rgb(15, 47, 91))
            isClickable = true
            isFocusable = true
            setOnClickListener { refreshPortal() }
            elevation = 8f
        }
        val refreshParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        ).apply {
            topMargin = 12
            marginEnd = 12
        }
        root.addView(refreshButton, refreshParams)
        setContentView(root)
    }

    private fun configureWebView() {
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            builtInZoomControls = false
            displayZoomControls = false
            cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
        }
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                refreshing = true
                loading.visibility = View.VISIBLE
            }

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                // Show the page as soon as its first frame is ready instead of
                // waiting for every image and secondary resource to finish.
                loading.visibility = View.GONE
                refreshing = false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                refreshing = false
                if (view?.progress == 100) loading.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (request?.isForMainFrame == true) {
                    refreshing = false
                    loading.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        "تعذر الاتصال. اتصل بشبكة أحفاد بلال ثم اضغط تحديث.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // Pull down at the top of the page to reload it.
        webView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> startY = event.y
                MotionEvent.ACTION_UP -> {
                    val distance = event.y - startY
                    if (distance > 120f && !webView.canScrollVertically(-1) && !refreshing) {
                        refreshPortal()
                    }
                }
            }
            false
        }
    }

    private fun refreshPortal() {
        if (refreshing) return
        loading.visibility = View.VISIBLE
        webView.reload()
        // If the previous WebView has no page yet, load the portal directly.
        if (webView.url.isNullOrBlank()) webView.loadUrl(portalUrl)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.destroy()
        }
        super.onDestroy()
    }
}
