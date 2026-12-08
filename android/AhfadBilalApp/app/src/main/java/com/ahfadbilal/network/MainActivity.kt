package com.ahfadbilal.network

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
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
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(5, 19, 48)
        window.navigationBarColor = Color.rgb(5, 19, 48)
        buildScreen()
        configureWebView()
        if (savedInstanceState == null) webView.loadUrl(portalUrl)
        else webView.restoreState(savedInstanceState)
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
        loading.addView(logo, LinearLayout.LayoutParams(190, 190))
        loading.addView(TextView(this).apply {
            text = "أحفاد بلال"
            textSize = 27f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 4)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        loading.addView(TextView(this).apply {
            text = "شبكة الإنترنت اللاسلكية"
            textSize = 15f
            setTextColor(Color.rgb(224, 184, 82))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 22)
        })
        progress = ProgressBar(this)
        loading.addView(progress, LinearLayout.LayoutParams(42, 42))
        loading.addView(TextView(this).apply {
            text = "جاري الاتصال بصفحة الشبكة..."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 0)
        })
        root.addView(loading, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    private fun configureWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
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
                loading.visibility = View.VISIBLE
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                loading.visibility = View.GONE
            }
            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                if (request?.isForMainFrame == true) {
                    loading.visibility = View.VISIBLE
                    Toast.makeText(this@MainActivity, "تعذر فتح صفحة الشبكة. تأكد من اتصالك بشبكة أحفاد بلال.", Toast.LENGTH_LONG).show()
                }
            }
        }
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
            webView.destroy()
        }
        super.onDestroy()
    }
}
